# UtilsTools 1.2.0 - Dynamic Lights Audit

## Summary

Added the Dynamic Lights module to the 1.1.9 source baseline. The module is client-side and does not place temporary light blocks, mutate world block states, or send block-update packets to the server.

## Implemented sources

### Hand-held and dropped items

- Main hand and off hand are checked.
- Dropped `ItemEntity` stacks are checked.
- Any `LivingEntity` can emit from its main-hand/off-hand item stacks; armor/equipment slots are not checked.
- For survival-obtainable `BlockItem`s, the default block state's native light emission is used. This also gives compatibility with luminous `BlockItem`s added by other mods when their default state emits light.
- Explicit UtilsTools overrides cover items whose held form needs custom lighting or a different level.
- Item states that are inactive by default do not get an invented held light unless explicitly listed. This keeps unlit lamps/bulbs and other activation-dependent items dark in hand.

Custom item levels:

| Item | Level |
|---|---:|
| Torch | 15 |
| Copper Torch | 8 |
| Soul Torch | 7 |
| Redstone Torch | 2 |
| Lantern | 15 |
| Soul Lantern | 10 |
| Ochre, Verdant, Pearlescent Froglight | 7 |
| Jack o'Lantern | 5 |
| End Rod | 9 |
| Lava Bucket | 8 |
| Magma Block | 2 |
| Redstone Dust | 2 |
| All vanilla candle colors | 3 |

Other `BlockItem`s use the native default-state emission level, capped to 0..15. For example, ordinary luminous survival blocks such as glowstone, sea lantern, shroomlight, copper lantern, conduit and enchanting table are detected through their registered block state rather than a duplicated hard-coded list.

Redstone Ore is intentionally not a held-item override: the item is the inactive default state. An activated Redstone Ore block in the world continues to emit its native Minecraft light level 4. Redstone Dust, separately, has the requested custom held-item level 2.

### Entity sources

| Entity/state | Level |
|---|---:|
| End Crystal | 5 |
| Fireball, Small Fireball, Dragon Fireball | 3 |
| Blaze | 2 |
| Glow Squid | 5 |
| Creeper while swelling/fuse is advancing | 5 |
| Spectral Arrow | 1 |
| Primed TNT | 3 |
| Player on fire | 5 |

Entities may also emit from an eligible item held in their main or off hand. The entity source and held-item source are combined using the greater intensity.

### Water

If the source position itself is in water, the intensity is halved by integer division (rounding down). Examples: 15 becomes 7; 8 becomes 4; 5 becomes 2; 1 becomes 0.

### Explicit exclusions

The following do not generate their own dynamic light: all amethyst sizes, sculk, mushrooms, banners, spawners, chests/ender chests, barrels, vaults, Dragon Egg, End Portal Frame, Glow Item Frame, fireworks, Wither Skulls, Allays, Shulker Bullets, Magma Cubes, and armor/equipment slots. Creative-only utility blocks/items such as command blocks, Light blocks, structure blocks, structure voids and jigsaws are excluded.

An otherwise excluded entity can still emit from an eligible item in its hand; the entity itself remains non-luminous.

## Rendering and update architecture

- `DynamicLightsModule.tick()` collects sources at the end of each client tick.
- Sources are limited to a 24-block camera radius and indexed by chunk-section coordinates.
- A volatile immutable spatial snapshot is used by chunk builder/render worker threads; no mutable entity/world collection is accessed by the light query.
- `DynamicLightLevelMixin` adds the computed level to the packed light returned by both `LevelRenderer.getLightColor` overloads, preserving sky light and only raising block light.
- `DynamicLightEntityMixin` applies the same calculation to `EntityRenderer.getPackedLightCoords`, so entity models receive nearby dynamic light too.
- Affected sections are marked dirty only when a source moves to another block, changes intensity, appears or disappears.
- Dynamic level falls off by one level per block of Euclidean distance; the strongest nearby source wins.
- No light blocks are placed, no block states are changed, and no packets are sent to the server.

## Change scope versus 1.1.9

- Modified: `UtilsToolsClient.java` for module initialization, client tick updates and shutdown cleanup.
- Added: `modules/dynamiclights/DynamicLightsModule.java`.
- Added: `mixin/DynamicLightLevelMixin.java`.
- Added: `mixin/DynamicLightEntityMixin.java`.
- Modified: `utilstools.mixins.json` to register the two new client mixins.
- Modified: `fabric.mod.json` description, version metadata, build script and README.
- Added: this Dynamic Lights specification and audit report.
- No texture/resource assets changed relative to 1.1.9.
- No config schema or example-config values changed.
- No new external dependencies were added.

## Static verification performed

- 5 `.json` files parsed successfully (including the example config).
- 13 `.mcmeta` files parsed successfully.
- 619 PNG files passed image verification.
- 18 client mixins are registered in `utilstools.mixins.json`.
- Resource comparison against the 1.1.9 baseline found only the intended `fabric.mod.json` and `utilstools.mixins.json` edits; all images, language files and resource metadata remain unchanged.
- Source comparison found only the client initializer edit plus the three Dynamic Lights Java files (two new mixins and one module).
- ZIP integrity checked after packaging.

## Not verified in this container

A full Gradle build and in-game tests were not possible here: the available runtime is OpenJDK 21.0.12, Gradle is not installed, and this project uses a Java 25 Gradle toolchain. The source is prepared for the user's JDK 25 / Gradle 9.9.1 environment, but compilation must be confirmed there.

Sodium/Iris compatibility and runtime behavior (including exact light propagation visuals, snow, water, entity brightness and chunk-rebuild cost) still require an in-game test. The code uses vanilla `LevelRenderer` and `EntityRenderer` hooks.
