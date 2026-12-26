package br.com.rafa.utilstools;

import br.com.rafa.utilstools.config.UtilsConfig;
import br.com.rafa.utilstools.modules.armor.ArmorHud;
import br.com.rafa.utilstools.modules.brightness.BrightnessModule;
import br.com.rafa.utilstools.modules.chat.ChatModule;
import br.com.rafa.utilstools.modules.fps.FpsHud;
import br.com.rafa.utilstools.modules.freecam.FreecamModule;
import br.com.rafa.utilstools.modules.dynamiclights.DynamicLightsModule;
import br.com.rafa.utilstools.modules.coordinates.CoordinatesHud;
import br.com.rafa.utilstools.modules.hotbar.HotbarAnimationModule;
import br.com.rafa.utilstools.modules.potions.PotionTimerHud;
import br.com.rafa.utilstools.modules.mobfocus.MobFocusHud;
import br.com.rafa.utilstools.modules.scoreboard.ScoreboardModule;
import br.com.rafa.utilstools.modules.shulkerpreview.ShulkerPreviewModule;
import br.com.rafa.utilstools.modules.sprint.SprintModule;
import br.com.rafa.utilstools.modules.zoom.ZoomModule;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class UtilsToolsClient implements ClientModInitializer {
    public static final String MOD_ID = "utilstools";
    public static KeyMapping zoomKey;
    public static KeyMapping brightnessKey;
    public static KeyMapping coordinatesHudKey;
    public static KeyMapping freecamKey;

    @Override
    public void onInitializeClient() {
        UtilsConfig.load();
        registerKeys();
        ShulkerPreviewModule.initialize();
        DynamicLightsModule.initialize();

        ArmorHud.initialize();
        FpsHud.initialize();
        HotbarAnimationModule.initialize();
        ZoomModule.initialize();

        // The detached Freecam camera can aim at entities that the real player cannot
        // reach (including the local player/camera anchor). Reject only those invalid
        // attacks before a packet is sent; valid attacks within the real player's attack
        // range continue through vanilla unchanged.
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            Minecraft client = Minecraft.getInstance();
            if (player == client.player && level == client.level && FreecamModule.isActive()) {
                if (entity == player || entity == FreecamModule.getCameraAnchor()
                        || !player.isWithinAttackRange(entity.getBoundingBox(), 0.0D)) {
                    return InteractionResult.FAIL;
                }
            }
            if (player == client.player && level == client.level && !player.isSpectator()) {
                MobFocusHud.onEntityAttack(client, entity);
            }
            return InteractionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "armor_hud"), ArmorHud::render);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "fps_counter"), FpsHud::render);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "coordinates_hud"), CoordinatesHud::render);
        HudElementRegistry.attachElementAfter(VanillaHudElements.STATUS_EFFECTS,
                Identifier.fromNamespaceAndPath(MOD_ID, "potion_effect_timers"), PotionTimerHud::render);
        // Render Mob Focus through the regular HUD layer, anchored to the target's
        // projected head position. This avoids the world-render command queue entirely.
        HudElementRegistry.attachElementAfter(VanillaHudElements.BOSS_BAR,
                Identifier.fromNamespaceAndPath(MOD_ID, "mob_focus_hud"), MobFocusHud::renderHud);

        // The vanilla crosshair sprite is replaced by a tiny 5-pixel plus in our resources.
        // Vanilla still draws the attack-cooldown indicator and keeps all original visibility rules.
        // During Freecam, keep the screen clean without hiding the player's health,
        // armor, hunger, hotbar or other useful HUD elements.
        HudElementRegistry.replaceElement(VanillaHudElements.INFO_BAR, vanilla -> (graphics, deltaTracker) -> {
            if (!FreecamModule.isActive()) vanilla.render(graphics, deltaTracker);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.EXPERIENCE_LEVEL, vanilla -> (graphics, deltaTracker) -> {
            if (!FreecamModule.isActive()) vanilla.render(graphics, deltaTracker);
        });

        HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, vanilla -> (graphics, deltaTracker) -> {
            if (FreecamModule.isActive() || !ScoreboardModule.shouldRender()) return;
            float scale = ScoreboardModule.scale();
            graphics.pose().pushMatrix();
            // O vanilla usa right = guiWidth - 1; compensa a escala por esse limite exato.
            graphics.pose().translate((graphics.guiWidth() - 1.0F) * (1.0F - scale), 0.0F);
            graphics.pose().scale(scale, scale);
            vanilla.render(graphics, deltaTracker);
            graphics.pose().popMatrix();
        });

        // Options are guaranteed to be initialized by the time CLIENT_STARTED fires.
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            BrightnessModule.initialize(client);
            ChatModule.initialize(client);
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ChatModule.restore(client);
            BrightnessModule.restore(client);
            FreecamModule.stop(client);
            DynamicLightsModule.clear(client);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (brightnessKey.consumeClick()) BrightnessModule.toggle(client);
            while (coordinatesHudKey.consumeClick()) CoordinatesHud.toggle();
            while (freecamKey.consumeClick()) {
                if (client.screen == null) FreecamModule.toggle(client);
            }
            FreecamModule.tick(client);
            DynamicLightsModule.tick(client);
            CoordinatesHud.tick(client);
            SprintModule.tick(client);
            ArmorHud.tick(client);
            FpsHud.tick(client);
            HotbarAnimationModule.tick(client);
            PotionTimerHud.tick(client);
            MobFocusHud.tick(client);
        });
    }

    private static void registerKeys() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.utilstools.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category
        ));
        brightnessKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.utilstools.brightness", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category
        ));
        coordinatesHudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.utilstools.coordinates_hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category
        ));
        freecamKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.utilstools.freecam", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F4, category
        ));
    }

}
