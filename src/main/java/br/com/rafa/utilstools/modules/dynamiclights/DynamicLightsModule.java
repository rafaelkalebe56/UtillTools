package br.com.rafa.utilstools.modules.dynamiclights;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Client-only dynamic light sources. No blocks are placed or changed and no packets are sent.
 *
 * Moving sources have two snapshots:
 * - a per-tick interpolated snapshot for entity models, so their light follows movement at render FPS;
 * - a throttled, eased snapshot for chunk geometry, so nearby section meshes are not rebuilt every tick.
 *
 * Both snapshots are immutable when published and are safe to read from chunk-builder threads.
 */
public final class DynamicLightsModule {
    private static final double SOURCE_SCAN_DISTANCE_SQUARED = 24.0D * 24.0D;

    // Chunk meshes bake light into vertices. Rebuild them at most about 10 times per second.
    private static final long WORLD_REBUILD_INTERVAL_NANOS = 100_000_000L;
    // Require a meaningful sub-block movement before rebuilding world geometry.
    private static final double WORLD_REBUILD_MOVEMENT_THRESHOLD_SQUARED = 0.01D; // 0.10 blocks
    // Ease chunk-baked light toward the latest source position to avoid visible snapping.
    private static final double WORLD_POSITION_SMOOTHING = 0.68D;

    private static volatile Map<SectionKey, List<LightSource>> spatialLights = Map.of();
    private static volatile List<LightSource> liveEntityLights = List.of();

    /** Raw source positions from the previous client tick, used for render-frame interpolation. */
    private static Map<Integer, LightSource> previousTickSources = Map.of();
    /** Last eased source positions published to chunk geometry. */
    private static Map<Integer, LightSource> previousWorldSources = Map.of();
    private static ClientLevel previousLevel;
    private static long lastWorldPublishNanos;

    private DynamicLightsModule() { }

    public static void initialize() {
        spatialLights = Map.of();
        liveEntityLights = List.of();
        previousTickSources = Map.of();
        previousWorldSources = Map.of();
        previousLevel = null;
        lastWorldPublishNanos = 0L;
    }

    /**
     * Called once at END_CLIENT_TICK. Source discovery stays at 20 TPS; entity-light positions
     * are interpolated at render time, while terrain section rebuilds are throttled to 10 Hz.
     */
    public static void tick(Minecraft client) {
        ClientLevel level = client.level;
        if (level == null || client.player == null || client.gameRenderer == null) {
            if (previousLevel != null) {
                previousLevel = null;
                previousTickSources = Map.of();
                previousWorldSources = Map.of();
                liveEntityLights = List.of();
                spatialLights = Map.of();
                lastWorldPublishNanos = 0L;
            }
            return;
        }

        if (previousLevel != level) {
            previousLevel = level;
            previousTickSources = Map.of();
            previousWorldSources = Map.of();
            liveEntityLights = List.of();
            spatialLights = Map.of();
            lastWorldPublishNanos = 0L;
        }

        Vec3 camera = client.gameRenderer.getMainCamera().position();
        Map<Integer, LightSource> currentTick = new HashMap<>();
        for (Entity entity : level.entitiesForRendering()) {
            collectEntitySource(level, entity, camera, currentTick);
        }
        // The detached Freecam camera can cause vanilla's visible-entity pass to omit the local player.
        collectEntitySource(level, client.player, camera, currentTick);

        // Keep a previous/current position pair for every source. Entity renderers use the
        // same partial tick as the rendered entity, making light move smoothly between game ticks.
        List<LightSource> interpolated = new ArrayList<>(currentTick.size());
        for (Map.Entry<Integer, LightSource> entry : currentTick.entrySet()) {
            LightSource current = entry.getValue();
            LightSource previous = previousTickSources.get(entry.getKey());
            double previousX = previous == null ? current.x : previous.x;
            double previousY = previous == null ? current.y : previous.y;
            double previousZ = previous == null ? current.z : previous.z;
            interpolated.add(current.withPrevious(previousX, previousY, previousZ));
        }
        liveEntityLights = List.copyOf(interpolated);
        // currentTick is no longer mutated, so it can become the next tick's read-only baseline
        // without allocating a second map copy.
        previousTickSources = currentTick;

        long now = System.nanoTime();
        boolean structuralChange = hasStructuralChange(currentTick, previousWorldSources);
        boolean meaningfulMovement = hasMeaningfulMovement(currentTick, previousWorldSources);
        if (!structuralChange) {
            if (!meaningfulMovement || now - lastWorldPublishNanos < WORLD_REBUILD_INTERVAL_NANOS) {
                return;
            }
        }

        Map<Integer, LightSource> easedWorldSources = easeWorldSources(currentTick, previousWorldSources);
        if (sameWorldSnapshot(easedWorldSources, previousWorldSources)) return;

        Map<SectionKey, List<LightSource>> newSpatial = buildSpatialIndex(easedWorldSources.values());
        Set<SectionKey> dirtySections = new HashSet<>();
        collectChangedSections(dirtySections, previousWorldSources, easedWorldSources);

        previousWorldSources = Map.copyOf(easedWorldSources);
        spatialLights = newSpatial;
        lastWorldPublishNanos = now;

        // Only sections intersecting old/new light ranges are marked dirty; no global rebuild.
        if (client.levelRenderer != null) {
            for (SectionKey section : dirtySections) {
                client.levelRenderer.setSectionDirty(section.x, section.y, section.z);
            }
        }
    }

    /** Returns dynamic block light at a block center (0..15), safe for chunk-worker threads. */
    public static int getDynamicLightLevel(BlockPos pos) {
        Map<SectionKey, List<LightSource>> snapshot = spatialLights;
        if (snapshot.isEmpty()) return 0;

        List<LightSource> candidates = snapshot.get(new SectionKey(
                Math.floorDiv(pos.getX(), 16),
                Math.floorDiv(pos.getY(), 16),
                Math.floorDiv(pos.getZ(), 16)
        ));
        if (candidates == null || candidates.isEmpty()) return 0;

        return getMaximumLightAt(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                candidates, 1.0F, false);
    }

    /**
     * Returns dynamic light at a rendered entity position. This uses per-tick source positions
     * interpolated with the renderer's partial tick, and therefore does not require chunk rebuilds.
     */
    public static int getDynamicLightLevel(double x, double y, double z, float partialTick) {
        List<LightSource> snapshot = liveEntityLights;
        if (snapshot.isEmpty()) return 0;
        return getMaximumLightAt(x, y, z, snapshot, partialTick, true);
    }

    /** Combines dynamic block light with vanilla's packed block/sky lightmap value. */
    public static int applyToPackedLight(BlockPos pos, int packedLight) {
        return applyDynamicComponent(packedLight, getDynamicLightLevel(pos));
    }

    /** Applies smooth, partial-tick dynamic light to a rendered entity. */
    public static int applyToPackedLight(double x, double y, double z, float partialTick, int packedLight) {
        return applyDynamicComponent(packedLight, getDynamicLightLevel(x, y, z, partialTick));
    }

    private static int applyDynamicComponent(int packedLight, int dynamic) {
        if (dynamic <= 0) return packedLight;
        int currentBlockLight = (packedLight >>> 4) & 15;
        if (dynamic <= currentBlockLight) return packedLight;
        // Keep sky light untouched and replace only the packed block-light component.
        return (packedLight & 0xFFF00000) | (dynamic << 4);
    }

    /** Called when the client shuts down or leaves a world. */
    public static void clear(Minecraft client) {
        if (client != null && client.levelRenderer != null) {
            Set<SectionKey> dirty = new HashSet<>();
            for (LightSource source : previousWorldSources.values()) addAffectedSections(dirty, source);
            for (SectionKey section : dirty) {
                client.levelRenderer.setSectionDirty(section.x, section.y, section.z);
            }
        }
        spatialLights = Map.of();
        liveEntityLights = List.of();
        previousTickSources = Map.of();
        previousWorldSources = Map.of();
        previousLevel = null;
        lastWorldPublishNanos = 0L;
    }

    private static int getMaximumLightAt(double x, double y, double z, List<LightSource> candidates,
                                         float partialTick, boolean interpolateSources) {
        float alpha = Math.max(0.0F, Math.min(1.0F, partialTick));
        int maximum = 0;
        for (LightSource source : candidates) {
            double sourceX = interpolateSources ? lerp(source.previousX, source.x, alpha) : source.x;
            double sourceY = interpolateSources ? lerp(source.previousY, source.y, alpha) : source.y;
            double sourceZ = interpolateSources ? lerp(source.previousZ, source.z, alpha) : source.z;
            double dx = x - sourceX;
            double dy = y - sourceY;
            double dz = z - sourceZ;
            double distanceSquared = dx * dx + dy * dy + dz * dz;
            double radiusSquared = (double) source.luminance * source.luminance;
            if (distanceSquared >= radiusSquared) continue;

            int level = (int) Math.floor(source.luminance - Math.sqrt(distanceSquared));
            if (level > maximum) maximum = level;
            if (maximum == 15) return 15;
        }
        return maximum;
    }

    private static void collectEntitySource(ClientLevel level, Entity entity, Vec3 camera,
                                             Map<Integer, LightSource> result) {
        if (entity == null || entity.isRemoved()) return;

        Vec3 sourcePosition = sourcePosition(entity);
        double dx = sourcePosition.x - camera.x;
        double dy = sourcePosition.y - camera.y;
        double dz = sourcePosition.z - camera.z;
        if (dx * dx + dy * dy + dz * dz > SOURCE_SCAN_DISTANCE_SQUARED) return;

        int luminance = getEntityLuminance(entity);
        if (luminance <= 0) return;

        BlockPos fluidPos = BlockPos.containing(sourcePosition.x, sourcePosition.y, sourcePosition.z);
        if (level.getFluidState(fluidPos).is(FluidTags.WATER)) luminance /= 2;
        if (luminance <= 0) return;

        result.put(entity.getId(), new LightSource(
                entity.getId(), sourcePosition.x, sourcePosition.y, sourcePosition.z,
                sourcePosition.x, sourcePosition.y, sourcePosition.z, luminance
        ));
    }

    private static Vec3 sourcePosition(Entity entity) {
        if (entity instanceof ItemEntity) {
            return new Vec3(entity.getX(), entity.getY() + 0.15D, entity.getZ());
        }
        double heightOffset = entity instanceof LivingEntity
                ? entity.getBbHeight() * 0.72D
                : entity.getBbHeight() * 0.50D;
        return new Vec3(entity.getX(), entity.getY() + heightOffset, entity.getZ());
    }

    private static int getEntityLuminance(Entity entity) {
        int luminance;
        String entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();

        // Explicit entity rules. Entities not listed here do not glow merely because their texture does.
        luminance = switch (entityId) {
            case "minecraft:end_crystal" -> 5;
            case "minecraft:fireball", "minecraft:small_fireball", "minecraft:dragon_fireball" -> 3;
            case "minecraft:blaze" -> 2;
            case "minecraft:glow_squid" -> 5;
            case "minecraft:spectral_arrow" -> 1;
            case "minecraft:tnt" -> 3;
            default -> 0;
        };

        if (entity instanceof Creeper creeper && creeper.getSwellDir() > 0) {
            luminance = Math.max(luminance, 5);
        }
        if (entity instanceof Player && entity.isOnFire()) {
            luminance = Math.max(luminance, 5);
        }
        if (entity instanceof ItemEntity itemEntity) {
            luminance = Math.max(luminance, getItemLuminance(itemEntity.getItem()));
        }
        if (entity instanceof LivingEntity living) {
            // Only hands are checked. Armor/equipment slots are deliberately excluded.
            luminance = Math.max(luminance, getItemLuminance(living.getItemBySlot(EquipmentSlot.MAINHAND)));
            luminance = Math.max(luminance, getItemLuminance(living.getItemBySlot(EquipmentSlot.OFFHAND)));
        }
        return Math.min(15, luminance);
    }

    private static int getItemLuminance(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return 0;

        String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        int custom = getCustomItemLuminance(itemId);
        if (custom >= 0) return custom;
        if (isExcludedId(itemId)) return 0;

        if (stack.getItem() instanceof BlockItem blockItem) {
            String blockId = BuiltInRegistries.BLOCK.getKey(blockItem.getBlock()).toString();
            if (isExcludedId(blockId)) return 0;
            BlockState defaultState = blockItem.getBlock().defaultBlockState();
            return Math.max(0, Math.min(15, defaultState.getLightEmission()));
        }
        return 0;
    }

    /** -1 means there is no explicit override; 0..15 are UtilsTools-specific values. */
    private static int getCustomItemLuminance(String itemId) {
        return switch (itemId) {
            case "minecraft:torch" -> 15;
            case "minecraft:copper_torch" -> 8;
            case "minecraft:soul_torch" -> 7;
            case "minecraft:redstone_torch" -> 2;
            case "minecraft:lantern" -> 15;
            case "minecraft:soul_lantern" -> 10;
            case "minecraft:ochre_froglight", "minecraft:verdant_froglight",
                    "minecraft:pearlescent_froglight" -> 7;
            case "minecraft:jack_o_lantern" -> 5;
            case "minecraft:end_rod" -> 9;
            case "minecraft:lava_bucket" -> 8;
            case "minecraft:magma_block" -> 2;
            case "minecraft:redstone" -> 2;
            default -> isCandleItem(itemId) ? 3 : -1;
        };
    }

    private static boolean isCandleItem(String itemId) {
        if (!itemId.startsWith("minecraft:")) return false;
        String path = itemId.substring("minecraft:".length());
        return path.equals("candle") || (path.endsWith("_candle") && !path.endsWith("_candle_cake"));
    }

    private static boolean isExcludedId(String id) {
        String path = id.substring(id.indexOf(':') + 1);
        return path.contains("amethyst")
                || path.contains("sculk")
                || path.contains("mushroom")
                || path.contains("banner")
                || path.contains("spawner")
                || path.contains("chest")
                || path.contains("barrel")
                || path.contains("vault")
                || path.equals("dragon_egg")
                || path.equals("end_portal_frame")
                || path.equals("light")
                || path.contains("command_block")
                || path.equals("structure_block")
                || path.equals("structure_void")
                || path.equals("jigsaw");
    }

    private static boolean hasStructuralChange(Map<Integer, LightSource> current,
                                               Map<Integer, LightSource> published) {
        if (current.size() != published.size()) return true;
        for (Map.Entry<Integer, LightSource> entry : current.entrySet()) {
            LightSource old = published.get(entry.getKey());
            if (old == null || old.luminance != entry.getValue().luminance) return true;
        }
        return false;
    }

    private static boolean hasMeaningfulMovement(Map<Integer, LightSource> current,
                                                 Map<Integer, LightSource> published) {
        for (Map.Entry<Integer, LightSource> entry : current.entrySet()) {
            LightSource old = published.get(entry.getKey());
            if (old == null) continue;
            LightSource now = entry.getValue();
            double dx = now.x - old.x;
            double dy = now.y - old.y;
            double dz = now.z - old.z;
            if (dx * dx + dy * dy + dz * dz >= WORLD_REBUILD_MOVEMENT_THRESHOLD_SQUARED) return true;
        }
        return false;
    }

    private static Map<Integer, LightSource> easeWorldSources(Map<Integer, LightSource> current,
                                                               Map<Integer, LightSource> previous) {
        Map<Integer, LightSource> eased = new HashMap<>(current.size());
        for (Map.Entry<Integer, LightSource> entry : current.entrySet()) {
            LightSource source = entry.getValue();
            LightSource old = previous.get(entry.getKey());
            double x = source.x;
            double y = source.y;
            double z = source.z;
            if (old != null && old.luminance == source.luminance) {
                x = lerp(old.x, source.x, WORLD_POSITION_SMOOTHING);
                y = lerp(old.y, source.y, WORLD_POSITION_SMOOTHING);
                z = lerp(old.z, source.z, WORLD_POSITION_SMOOTHING);
            }
            eased.put(entry.getKey(), new LightSource(source.entityId, x, y, z, x, y, z, source.luminance));
        }
        return eased;
    }

    private static boolean sameWorldSnapshot(Map<Integer, LightSource> first,
                                             Map<Integer, LightSource> second) {
        if (first.size() != second.size()) return false;
        for (Map.Entry<Integer, LightSource> entry : first.entrySet()) {
            LightSource other = second.get(entry.getKey());
            if (other == null || !sameWorldSource(entry.getValue(), other)) return false;
        }
        return true;
    }

    private static boolean sameWorldSource(LightSource first, LightSource second) {
        return first.luminance == second.luminance
                && Double.compare(first.x, second.x) == 0
                && Double.compare(first.y, second.y) == 0
                && Double.compare(first.z, second.z) == 0;
    }

    private static void collectChangedSections(Set<SectionKey> sections,
                                               Map<Integer, LightSource> previous,
                                               Map<Integer, LightSource> current) {
        for (Map.Entry<Integer, LightSource> entry : previous.entrySet()) {
            LightSource replacement = current.get(entry.getKey());
            if (replacement == null || !sameWorldSource(entry.getValue(), replacement)) {
                addAffectedSections(sections, entry.getValue());
                if (replacement != null) addAffectedSections(sections, replacement);
            }
        }
        for (Map.Entry<Integer, LightSource> entry : current.entrySet()) {
            if (!previous.containsKey(entry.getKey())) addAffectedSections(sections, entry.getValue());
        }
    }

    private static Map<SectionKey, List<LightSource>> buildSpatialIndex(Iterable<LightSource> sources) {
        Map<SectionKey, List<LightSource>> mutable = new HashMap<>();
        for (LightSource source : sources) {
            int radius = source.luminance;
            int minSectionX = sectionCoordinate(source.x - radius);
            int maxSectionX = sectionCoordinate(source.x + radius);
            int minSectionY = sectionCoordinate(source.y - radius);
            int maxSectionY = sectionCoordinate(source.y + radius);
            int minSectionZ = sectionCoordinate(source.z - radius);
            int maxSectionZ = sectionCoordinate(source.z + radius);

            for (int sx = minSectionX; sx <= maxSectionX; sx++) {
                for (int sy = minSectionY; sy <= maxSectionY; sy++) {
                    for (int sz = minSectionZ; sz <= maxSectionZ; sz++) {
                        if (intersectsLightSphere(source, sx, sy, sz)) {
                            mutable.computeIfAbsent(new SectionKey(sx, sy, sz), ignored -> new ArrayList<>())
                                    .add(source);
                        }
                    }
                }
            }
        }

        Map<SectionKey, List<LightSource>> immutable = new HashMap<>(mutable.size());
        for (Map.Entry<SectionKey, List<LightSource>> entry : mutable.entrySet()) {
            immutable.put(entry.getKey(), List.copyOf(entry.getValue()));
        }
        return Map.copyOf(immutable);
    }

    private static int sectionCoordinate(double coordinate) {
        return Math.floorDiv((int) Math.floor(coordinate), 16);
    }

    private static void addAffectedSections(Set<SectionKey> sections, LightSource source) {
        int radius = source.luminance;
        int minX = sectionCoordinate(source.x - radius);
        int maxX = sectionCoordinate(source.x + radius);
        int minY = sectionCoordinate(source.y - radius);
        int maxY = sectionCoordinate(source.y + radius);
        int minZ = sectionCoordinate(source.z - radius);
        int maxZ = sectionCoordinate(source.z + radius);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (intersectsLightSphere(source, x, y, z)) {
                        sections.add(new SectionKey(x, y, z));
                    }
                }
            }
        }
    }

    /** Avoids indexing/rebuilding corner sections which do not intersect the source's light sphere. */
    private static boolean intersectsLightSphere(LightSource source, int sectionX, int sectionY, int sectionZ) {
        double minX = sectionX * 16.0D;
        double minY = sectionY * 16.0D;
        double minZ = sectionZ * 16.0D;
        double dx = source.x < minX ? minX - source.x : (source.x > minX + 16.0D ? source.x - (minX + 16.0D) : 0.0D);
        double dy = source.y < minY ? minY - source.y : (source.y > minY + 16.0D ? source.y - (minY + 16.0D) : 0.0D);
        double dz = source.z < minZ ? minZ - source.z : (source.z > minZ + 16.0D ? source.z - (minZ + 16.0D) : 0.0D);
        double radius = source.luminance;
        return dx * dx + dy * dy + dz * dz <= radius * radius;
    }

    private static double lerp(double start, double end, double alpha) {
        return start + (end - start) * alpha;
    }

    private record LightSource(int entityId, double x, double y, double z,
                               double previousX, double previousY, double previousZ,
                               int luminance) {
        private LightSource withPrevious(double x, double y, double z) {
            return new LightSource(entityId, this.x, this.y, this.z, x, y, z, luminance);
        }
    }

    private record SectionKey(int x, int y, int z) { }
}
