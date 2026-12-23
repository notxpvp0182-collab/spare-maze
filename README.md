# Spare Maze (Minecraft 1.21.11, Fabric)

**Developer:** Ahmed · **Java:** 21 · **Requires:** Fabric Loader, Fabric API · **Optional:** Mod Menu

## Features
Open the GUI from Mod Menu or with the client commands `/sm`, `/sp` or `/sparemaze`.

- **Mace Switching:** Sword/Axe/Spear -> Mace with configurable switch and restore timing.
- **Stun Slam:** axe shield break followed by a mace hit (the former "Instant Slam").
- **Spear Lunge:** configurable spear/slot selection, vanilla-condition checks, timing.
- **Pearl Catching:** unchanged behaviour, now with its own keybind row.
- **Targeting:** detection range (default 3 blocks), separate maximum range, optional clamp to the server-granted
  reach, automatic selection, entity-type filters (players, hostile, passive), priority (closest, lowest health,
  closest to crosshair), rotation behaviour, line of sight, require-target.
- **Keybinds:** set inside the Spare Maze GUI (keyboard or mouse), conflicts show in red, saved to disk.
  They are not registered in Minecraft's Controls screen and never touch vanilla or other mods' bindings.

Targets are measured to the target's hitbox, the same way the server validates melee reach. The mod never assumes
more reach than the player's entity interaction range unless "Limit To Server Reach" is turned off.

Settings live in the hidden folder `.minecraft/.Spare Maze/` (`config.json`, `keybinds.json`, `modules.json`,
`settings.json`). Missing files are recreated; a corrupt file is moved to `*.bak` and defaults are used.
Settings from older Spare Maze versions are imported on first launch.

## Build
```bash
./gradlew build
```
Output: `build/libs/SpareMaze-<version>.jar`.

## Releases
`.github/workflows/build.yml` builds on every push and pull request. To publish a release, either push a tag
`v<mod_version>` (for example `v3.0.0`, matching `mod_version` in `gradle.properties`), publish a release in the GitHub
UI, or run the workflow manually. The JAR is attached to that release; re-running replaces the asset instead of duplicating it.
