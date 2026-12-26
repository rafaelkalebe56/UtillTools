# UtilsTools 1.2.1 - Dynamic Lights Smoothness Audit

## Change objective

Improve the movement smoothness of Dynamic Lights attached to moving players, mobs, and dropped items without turning chunk-section rebuilds into a per-frame operation.

## Implementation changes

### 1. Smooth entity-model illumination

- `DynamicLightEntityMixin` now uses the entity's interpolated render position (`Entity.getPosition(partialTick)`).
- `DynamicLightsModule` publishes an immutable source list every client tick with previous/current source coordinates.
- Entity-model light queries interpolate both the rendered entity position and each light source using the same `partialTick`.
- This makes held-item and dropped-item illumination move smoothly at render rate without scanning the world or allocating source collections each frame.

### 2. Throttled and eased terrain illumination

- Light-source positions now use `double` coordinates, preserving movement within a block.
- Terrain spatial snapshots ease 68% toward the latest source position on each publication.
- Movement-only terrain publication is capped at one update per 100 ms (maximum 10 Hz); source appearance, disappearance, and intensity changes are applied immediately.
- A moving source must move at least 0.10 blocks from the last terrain snapshot before a movement-only rebuild is requested.
- Appearance, disappearance, dimension/world changes, and intensity changes still update immediately.
- Only 16×16×16 sections intersecting the old/new light sphere are indexed and marked dirty; corner sections outside the sphere are skipped.
- Spatial snapshots remain immutable and safe for chunk-builder threads.

## Performance safeguards

- Source discovery remains once per client tick, not once per rendered frame.
- Movement-triggered world-light spatial index rebuilds are capped at 10 times per second; source additions/removals and intensity changes are handled immediately.
- Per-frame entity-light interpolation reads a prebuilt immutable list; it does not scan entities or rebuild maps.
- No full-world rebuild is requested.
- No temporary light blocks are placed, no block states are modified, and no server packets are sent.
- Stationary sources do not trigger periodic terrain rebuilds.

## Files changed from 1.2.0

- `src/main/java/br/com/rafa/utilstools/modules/dynamiclights/DynamicLightsModule.java`
- `src/main/java/br/com/rafa/utilstools/mixin/DynamicLightEntityMixin.java`
- `gradle.properties` (version 1.2.1)
- `build.bat` (version and output JAR name)
- `README.md`
- `DYNAMIC-LIGHTS.md`
- This audit report

## Preserved

- All configuration files and defaults.
- Mixin registration list and all other mixins.
- All existing textures/assets and Dark GUI resources.
- Freecam, Coordinates/Direction HUD, Shulker Preview, Mob Focus, Potion Timer, and other modules.
- Dynamic Light intensity values, source categories, water attenuation, and exclusions.

## Static checks

- 4 resource JSON files parsed successfully.
- 13 `.mcmeta` files parsed successfully.
- All 619 PNG resources are byte-identical to 1.2.0.
- Existing mixin registration is unchanged; `DynamicLightEntityMixin` remains registered.
- Delimiter/syntax-balance sanity checks passed for both modified Java files.
- Version metadata, build script output name, and documentation consistently reference 1.2.1.
- ZIP integrity test passed after packaging.
- Gradle compilation was not run in this environment. It provides Java 21 and no Gradle installation, while this project requires JDK 25.

## Runtime test checklist

- Walk and sprint while holding a torch in either hand.
- Switch the light source between main hand and off hand.
- Drop a luminous item and observe its model and surrounding terrain.
- Walk around a stationary dropped item to check that its light remains stable.
- Test multiple moving light sources.
- Confirm stationary sources do not cause repeated chunk rebuilds.
- Test water attenuation and confirm all existing source intensities/exclusions remain unchanged.
- Test with Sodium/Iris if those renderers are used.
