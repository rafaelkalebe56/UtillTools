# Dark GUI 1.21.11 assets in UtilsTools 1.1.9

Source: user-provided `Dark_GUI_1_21_11.zip`.

## Replacement

- The prior embedded GUI resource tree (`assets/minecraft`) and old `assets/realms` GUI assets were removed completely before importing the supplied pack's asset tree.
- All 606 files under the source pack's `assets/` directory were imported, including Minecraft GUI sprites, legacy GUI art still shipped by that pack, shader assets, and compatibility namespaces such as Adorn, Biome Makeover, Vinery, and Farmer's Delight.
- Source `pack.mcmeta`: `pack_format: 75`, `min_format: [75, 0]`, `max_format: [96, 0]`.
- Source `pack.png` was installed as `assets/utilstools/textures/darkguis/pack.png`.
- The new `widget/button.png` and `widget/button_highlighted.png` are pixel-identical to the normal and hover button sprites previously approved in-game, so the requested button appearance is preserved.
- 28 Creative Inventory tab sprites were copied from the new pack into the `utilstools` namespace because `CreativeInventoryScreenMixin` continues to point its four vanilla tab arrays at mod-owned sprite IDs. The new pack is the source for all copies.
- Shulker Preview's 176×76 panel was recropped from the updated `assets/minecraft/textures/gui/container/shulker_box.png`.
- The UtilsTools custom crosshair sprite was retained because it is a mod feature, not part of the superseded DarkGUIs pack.
- UtilsTools icon and language files were preserved.

## Removed old assets

- The entire previous `assets/minecraft` resource tree was replaced by the new pack's `assets/minecraft` tree.
- The old `assets/realms` resource tree was removed because the supplied 1.21.11 pack does not contain a corresponding Realms namespace.
- Old generated UtilsTools Creative tab sprites and Shulker panel were replaced with assets extracted from the new pack.

No user settings or configuration keys were added.
