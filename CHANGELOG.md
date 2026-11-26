# Changelog

## 1.0.2+1.21.11

- Fixed blank GUI content panel: replaced `Stack`-based glass panels (`Glass.panel`, `Glass.card`, `Glass.well`) with `Box`-based panels so that layout constraints propagate correctly from the sized container down to the `Column` and `Flexible` content widgets. Previously, `Stack` sized to its content instead of respecting tight constraints, causing `Flexible(content)` to receive zero height and leaving the main content panel empty. Increased minimum panel size from 372x220 to 520x460.

## 1.0.1+1.21.11

- Fixed Android/Zalith Launcher startup crash caused by bundled `owo-sentinel`: its static initializer launches a Swing/GTK window which is unsupported on Android. `owo-sentinel` is no longer bundled into the mod JAR; `owo-lib` (GUI, networking, endec) is preserved.

## 1.0.0+1.21.11

- Rebranded Visible (mod id `visible_id`), based on Show Me Your Skin by enjarai (MIT).
- Migrated to Minecraft 1.21.11, Fabric Loader 0.19.5, Fabric API 0.141.6+1.21.11.
- New Crystal Glass interface: frosted translucent panels, thin accent-tinted borders, native background blur, responsive layout.
- Full-spectrum color picker: 2D saturation/brightness field, hue bar, hex input, RGB sliders, presets, reset, persistent accent color.
- New keybind "Open Visible GUI" (default V) in the new "Visible" keybind category; configurable in Minecraft Controls.
- All original features preserved: per-piece armor/trim/glint visibility, elytra, shield, hat, nametag, combat handling, per-player synced and local overrides, global toggle, Mod Menu integration.
- Replaced the cicada config dependency with plain Gson (corrupted configs now fall back to defaults instead of crashing).
- Fixed a potential crash in `ModConfig.getOverride` and exposed combat cooldown / fade-out settings in the GUI.
