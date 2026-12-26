# Dynamic Lights (UtilsTools 1.2.1)

Dynamic Lights is a client-side lighting overlay for Minecraft Java 1.21.11. It does not place temporary light blocks, modify block states, send block-update packets, or change server-side lighting, redstone, or mob spawning.

## Sources and intensities

### Items in hands and dropped item entities

The same rules are used for the main hand, off hand, and dropped item entities. Living mobs also emit light from luminous items in either hand. Armor and other equipment slots are intentionally ignored.

| Item | Level |
|---|---:|
| Torch | 15 |
| Copper Torch | 8 |
| Soul Torch | 7 |
| Redstone Torch | 2 |
| Lantern | 15 |
| Soul Lantern | 10 |
| Glowstone | 15 (vanilla block emission) |
| Sea Lantern | 15 (vanilla block emission) |
| Shroomlight | 15 (vanilla block emission) |
| Ochre, Verdant, Pearlescent Froglight | 7 |
| Jack o'Lantern | 5 |
| End Rod | 9 |
| Lava Bucket | 8 |
| Magma Block | 2 |
| Redstone Dust | 2 |
| All candle colors | 3 (UtilsTools override) |

Other survival-obtainable `BlockItem`s use the emission level of their default block state. This also gives basic support to luminous block items added by other mods, provided their block's default state has a nonzero light emission.

Blocks/items which only emit while switched on or in a special placed state are not given a custom held-item light. For example, an unlit Redstone Lamp or Copper Bulb stays dark in the hand. An active Redstone Ore block continues to use Minecraft's native world lighting; the unlit ore item does not glow in the hand.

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

Any eligible living entity can additionally emit light from luminous items in its main hand or off hand. The entity's own intrinsic source and its held item are combined by taking the greater intensity.

## Water attenuation

When the source position is submerged in water, its intensity is halved using integer division (rounding down). Examples: 15 becomes 7, 8 becomes 4, 5 becomes 2, and 1 becomes 0.

## Explicit exclusions

The following never emit a dynamic source by themselves: all amethyst sizes, all sculk, mushrooms, banners, spawners, chests/ender chests, barrels, vaults, Dragon Egg, End Portal Frame, Glow Item Frame, fireworks, Wither Skulls, Allays, Shulker Bullets, Magma Cubes, and armor/equipment slots. Other creative-only utility blocks such as command blocks, Light blocks, structure blocks, structure voids, and jigsaws are excluded as well.

An excluded entity may still carry an eligible luminous item in a hand; in that case only the held item contributes a light source.

## Implementation notes

- Source discovery runs once per client tick and is limited to a 24-block camera radius.
- Source positions retain sub-block precision rather than snapping to integer block coordinates.
- Entity-model light uses previous/current source positions interpolated with the renderer partial tick, so held and dropped lights follow movement smoothly at render FPS without per-frame entity scans.
- Terrain light is published through immutable spatial snapshots for chunk-builder threads.
- Terrain snapshots ease toward moving sources (68% of the remaining distance per publish). Movement-only publications are capped at one per 100 ms (up to 10 Hz); appearance, disappearance, and intensity changes apply immediately.
- A movement-only terrain publish is requested only after a source moves at least 0.10 blocks, subject to the 100 ms cap; source appearance, disappearance, or intensity changes apply immediately.
- Only render sections whose 16×16×16 bounds intersect the old/new light sphere are indexed or marked dirty; corner sections outside the sphere are skipped, and no global chunk rebuild is requested.
- Dynamic block light is added to the packed light returned by `LevelRenderer.getLightColor`.
- Entity model light is adjusted through `EntityRenderer.getPackedLightCoords` using the entity render position and the same partial tick as vanilla.
- Light falls off by one level per block of Euclidean distance, with the strongest nearby source winning.
- Entity source interpolation is read from an immutable per-tick snapshot; the chunk-builder snapshot is rebuilt at most 10 times per second. No server packets are sent by this module.

## Compatibility note

The vanilla `LevelRenderer` and `EntityRenderer` hooks are implemented. Compatibility with Sodium or other alternate rendering pipelines still requires an in-game test; this source package has not been compiled in the current environment.
