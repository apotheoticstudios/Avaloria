# packfinder-migrate-from-paxi

Replace Paxi with our own packfinder mod, so the in-house packs live in the template's `datapacks/` and `resourcepacks/` folders and third-party resource packs are loaded straight from `resourcepacks/`. That removes the second, out-of-date copy of each resource pack in `config/paxi/resourcepacks/`.

- **Feature:** `packfinder` ([doc](../features/packfinder.md))
- **Added:** 2026-11-28
- **Progress:** 10/11 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-12-20. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Immersive Interfaces version | Ship 0.8.2. The CurseForge app already lists `§6Immersive§8_§6Interfaces§8.zip` (0.8.2) as installed, so drop the orphan 0.8.3 zip `resourcepacks/6Immersive8_6Interfaces8.zip` and its packfinder `exclude`, and re-run `./fetch.sh --generate` so `mods.json` takes the app's entry. |
| Grimdark glint colour | VoidPurple (what the app installed). |

## Steps

- [x] Check that the packs in `resourcepacks/` (the CurseForge-updated versions) are the ones to ship, and that the older copies in `config/paxi/resourcepacks/` hold nothing that isn't also in `resourcepacks/` (e.g. `Os' Colorful Grasses (Short).zip` is only in Paxi's folder).
- [x] Move `config/paxi/datapacks/avaloria_compat/` to `datapacks/avaloria_compat/` and `config/paxi/resourcepacks/avaloria_compat/` to `resourcepacks/avaloria_compat/` (`git mv`).
- [x] Move the third-party datapack `dont-unzip-more-armor-trims-datapack` to `datapacks/`; pick zip or folder, not both. Do the same for the `[No Glow Version] More Armor Trim Materials` resource pack.
- [x] Write `config/packfinder/resourcepack_order.json` (and `datapack_order.json` if any packs share paths), carrying over any priorities that matter from the Paxi setup.
- [x] Build packfinder and track its jar (`mods/packfinder-1.4.0.jar`, `!mods/packfinder-*.jar` in `.gitignore`). Done 2026-12-20; packfinder stays in `SKIP_MODS` in `publish.sh` because upstream publishes it.
- [x] **User:** remove Paxi (`mods/Paxi-1.20-Forge-4.0.jar`) in the CurseForge app. Keep YUNG's API (`YungsBridges` needs it). Then delete `config/paxi/` (only the two empty order files are left). Paxi removed by the user and `config/paxi/` deleted 2026-12-20.
- [x] `./fetch.sh --generate` and commit `mods.json` (adds `packfinder-1.4.0.jar` as `repo`, drops Paxi).
- [x] Point `python/worldgen/generate_structure_biome_compat.py` at `datapacks/` instead of `config/paxi/datapacks/`.
- [x] Headless smoke test (`./run-pack.sh --headless --world "<save>"`): `[PackFinder]` lines in `logs/latest.log`, no missing-pack warnings, the compat datapack overrides apply (`/datapack list`).
- [ ] Test in a running client: resource packs listed and in order (F3+T), the compat resource pack filters still hide the broken models.
- [x] Update docs: delete `docs/features/paxi.md` and its index and feature map rows, update packfinder.md, resource-packs.md, core.md, data-map.md, feature-map.md, README.md, AGENTS.md ("Where things go"), `publish.sh` (`DP`/`RP`), and the CHANGELOG. Everything but the paxi.md deletion and the `config/paxi/` mentions done 2026-12-20; those done after Paxi's removal, 2026-12-20.

## Files

- `config/paxi/`
- `datapacks/`, `resourcepacks/`
- `config/packfinder/resourcepack_order.json`
- `docs/features/compat.md`
- `mod-src/packfinder/`, `mods/packfinder-1.4.0.jar`
- `mods.json`, `.gitignore`, `publish.sh`
- `python/worldgen/generate_structure_biome_compat.py`
- `docs/features/paxi.md`, `docs/features/packfinder.md`, `docs/features/resource-packs.md`, `docs/features/core.md`, `docs/data-map.md`, `docs/feature-map.md`, `docs/README.md`, `README.md`, `AGENTS.md`

## Notes

- 2026-11-28: The repo moved to the modpack template layout with Paxi kept as the loader. packfinder's source came from the template, but its jar was left out of `mods/` and out of `publish.sh`, because it would load alongside Paxi and force on the unused zips in `resourcepacks/`.
- 2026-12-20: packfinder 1.4.0 installed next to Paxi ahead of the rest of these steps: jar in `mods/`, `!mods/packfinder-*.jar` in `.gitignore`, `repo` entry in `mods.json`. It stays in `SKIP_MODS` in `publish.sh`, because upstream publishes it. `config/packfinder/resourcepack_order.json` excludes all 30 `resourcepacks/` zips as duplicates of Paxi's packs; drop those entries when Paxi's copies go.
- 2026-11-28: Paxi loads the compat packs above mod data. packfinder puts its packs above all other selected packs too, so overrides should keep working, but check the KubeJS data (`kubejs/data/`) against `avaloria_compat` for shared paths.
- 2026-12-20: Step 1. Compared every zip in `config/paxi/resourcepacks/` with `resourcepacks/`: 18 identical, 11 older versions or renamed copies of a `resourcepacks/` zip, one other variant (Grimdark ShockGold vs VoidPurple glint, same files). The newer versions drop only files their authors moved or retired (Fresh Animations' old CEM folders, four Immersive Interfaces Modded/JEI textures). Only in Paxi's folder: `Os' Colorful Grasses (Short).zip` (moved to `resourcepacks/`, found on Modrinth by `./fetch.sh --generate`), `[No Glow Version] More Armor Trim Materials` (zip and folder) and `avaloria_compat`.
- 2026-12-20: Immersive Interfaces 0.8.3 (`resourcepacks/6Immersive8_6Interfaces8.zip`, CurseForge-installed) crashes the game on macOS at the end of the loading screen: its core shaders moved to `#version 460`, above macOS's OpenGL 4.1. The earlier packfinder tests stopped at `Sound engine started`, before shaders compile, so they missed it. Kept 0.8.2 (Paxi's copy, now `resourcepacks/§6Immersive§8_§6Interfaces§8.zip`, `modrinth` in `mods.json`) and excluded 0.8.3. See Open questions.
- 2026-12-20: Inferred: ship the `resourcepacks/` versions of every pack (newer, and the ones the CurseForge app tracks), including the VoidPurple Grimdark glint that replaces ShockGold (mirrors the CurseForge app's install in `resourcepacks/` and `mods.json`).
- 2026-12-20: Inferred: keep Paxi's effective order. With an empty `loadOrder` Paxi loaded its packs in alphabetical file-name order (`Reloading ResourceManager` line in the Paxi-only log), so `resourcepack_order.json` lists the new file names in the old names' order, with wildcards for versioned names (mirrors `config/paxi/resourcepack_load_order.json` and Paxi's log).
- 2026-12-20: Inferred: `avaloria_compat` loads last (top) instead of in the middle; no third-party pack touches its namespaces, and its `filter` must sit above the mod packs (mirrors `docs/features/packfinder.md`: packfinder packs on top).
- 2026-12-20: Inferred: armor trim datapack as the zip (`dont-unzip` is the author's instruction; zip and folder were identical), armor trim resource pack as the folder (its zip nests the pack one folder down and never loaded). Mirrors what Paxi actually loaded.
- 2026-12-20: Inferred: no `datapack_order.json`. `datapacks/avaloria_compat` and the armor trim datapack share no path, and no `kubejs/data/` file shares a path with `avaloria_compat` (the KubeJS data shares the `epic` and `grim_kingdoms` namespaces, but not files).
- 2026-12-20: Inferred: the compat packs get their own feature `compat` (`docs/features/compat.md`), named after the pack's area (mirrors the `avaloria_<area>` naming in AGENTS.md), so they don't stay under `paxi`.
- 2026-12-20: Works before and after Paxi's removal: Paxi recreates `config/paxi/datapacks/` and `config/paxi/resourcepacks/` empty at launch and loads nothing from them, so no pack loads twice. The two empty order files stay tracked until Paxi is removed, so Paxi doesn't recreate them as untracked files.

- 2026-12-20: Steps 6, 7 and 11 after the user removed Paxi: `config/paxi/` and `docs/features/paxi.md` deleted, Paxi dropped from `mods.json`, the remaining current-state Paxi mentions reworded (dated Changes entries, `CHANGELOG.md` history and the upstream `mod-src/packfinder/` files left as they are). `user-prefs.json` (the CurseForge app's export selection) still lists `config/paxi` paths; left alone, since the app writes it. Headless test with `New World`: pass, joined after 125 s, no `Paxi` lines, `/datapack list` ends with `[avaloria_compat], [avaloria_core], [dont-unzip-more-armor-trims-datapack.zip]`, 764 ERROR lines (765 before), 710 of them `citresewn`. Only step 10 (running client) is left.
- 2026-12-20: Immersive Interfaces: the user reports the CurseForge app shows 0.8.2 installed; `minecraftinstance.json` tracks `§6Immersive§8_§6Interfaces§8.zip`. The 0.8.3 zip is left over and goes.
- 2026-12-20: Done: deleted `resourcepacks/6Immersive8_6Interfaces8.zip`, dropped its `exclude`, and `./fetch.sh --generate` removed its `mods.json` entry. The 0.8.2 entry stays `modrinth` (the CurseForge file has `allowModDistribution: false`) but now carries the app's project and file IDs. Headless test passed with no shader crash ([packfinder](../features/packfinder.md#changes)). Only step 10 (running client) is left.
