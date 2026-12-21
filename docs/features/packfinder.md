# packfinder

Own mod (`packfinder`) that keeps every pack in `resourcepacks/` and `datapacks/` enabled, in a fixed priority order. Third-party packs can stay where the CurseForge app installs them.

It loads the in-house packs (`datapacks/avaloria_compat`, `resourcepacks/avaloria_compat`, see [compat](compat.md)) and every third-party pack in `resourcepacks/` and `datapacks/`, in the order Paxi, the pack loader it replaced, used to load them. `publish.sh` skips this mod: upstream publishes it.

## Files

- `mod-src/packfinder/src/main/java/io/github/soldierdonkey2/packfinder/PackFinder.java`: mod entry point, adds the pack sources on `AddPackFindersEvent`.
- `mod-src/packfinder/src/main/java/io/github/soldierdonkey2/packfinder/FolderPacks.java`: lists one folder, reads its order file, sorts its packs, logs the order (`logOrder`).
- `mod-src/packfinder/src/main/java/io/github/soldierdonkey2/packfinder/OrderFile.java`: parses an order file (`loadOrder`, `exclude`, `logOrder`, `filter`).
- `mod-src/packfinder/src/main/java/io/github/soldierdonkey2/packfinder/Placement.java`: places own packs below `@<pack id>` anchors or on top.
- `mod-src/packfinder/src/main/java/io/github/soldierdonkey2/packfinder/Glob.java`: `*` / `?` file-name wildcards for `loadOrder` and `exclude`.
- `mod-src/packfinder/src/main/java/io/github/soldierdonkey2/packfinder/PathGlob.java`: `*` / `**` path wildcards for `filter`.
- `mod-src/packfinder/src/main/java/io/github/soldierdonkey2/packfinder/PackFilter.java`, `mod-src/packfinder/src/main/java/io/github/soldierdonkey2/packfinder/FilteredPackResources.java`: hide the files a `filter` entry names inside a pack.
- `mod-src/packfinder/src/main/java/io/github/soldierdonkey2/packfinder/mixin/PackRepositoryMixin.java`: applies the order to the selected packs.
- `mod-src/packfinder/src/test/java/io/github/soldierdonkey2/packfinder/`: JUnit tests for the globs, order file and placement (run by `./gradlew build`).
- `mod-src/packfinder/src/main/resources/packfinder.mixins.json`, `mod-src/packfinder/build.gradle`, `mod-src/packfinder/settings.gradle`, `mod-src/packfinder/gradle.properties`: build and mixin setup.
- `mod-src/packfinder/README.md`, `mod-src/packfinder/CHANGELOG.md`, `mod-src/packfinder/LICENSE`, `mod-src/packfinder/.gitignore`: upstream files, kept as they are.
- `config/packfinder/resourcepack_order.json`: `loadOrder` of every resource pack (Paxi's old alphabetical order, `avaloria_compat` on top), `logOrder` (no `exclude`).
- `datapacks/`, `resourcepacks/`: the folders it loads. Their packs belong to [compat](compat.md), [resource-packs](resource-packs.md) and the third-party datapack `datapacks/dont-unzip-more-armor-trims-datapack.zip` ([data-map](../data-map.md)).
- `mods/packfinder-1.4.0.jar`: built jar, tracked in git (`!mods/packfinder-*.jar` in `.gitignore`, a `repo` entry in `mods.json`).
- `publish.sh`: `SKIP_MODS` lists packfinder.

## How it works

On `AddPackFindersEvent` the mod adds one `RepositorySource` per pack type: `resourcepacks/` for client resources, `datapacks/` for server data (created if missing). It finds zip and folder packs with vanilla's `FolderRepositorySource.discoverPacks` and builds each as a required pack. Packs named in `exclude` are skipped; packs matched by `filter` are wrapped so the listed files are hidden.

| Pack type | Pack ID | Why |
| --- | --- | --- |
| Resource pack | `file/<name>` | Same ID as vanilla's own entry. Sources added by mods run after vanilla's and replace it, so the pack is listed once and can't be disabled. |
| Datapack | `<name>` | No clash with a world's own `file/` datapacks. |

`PackRepositoryMixin` runs after `PackRepository.reload`, `setSelected`, `addPack` and `removePack`, and moves these packs into place in order-file order, whatever order `options.txt` or the world saved: above all other selected packs, or directly below an anchor pack. Hooking those methods (not `rebuildSelected`) keeps the order even when another mod replaces the selection step (upstream did this for Paxi).

The resource pack `loadOrder` uses wildcards for names that carry a version (`FreshAnimations_v*.zip`), so a CurseForge update that renames the zip keeps its place. No two datapacks share a path, so there is no `datapack_order.json`.

## Config / tunables

Both files are optional. Full syntax: `mod-src/packfinder/README.md`.

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `loadOrder` | `config/packfinder/resourcepack_order.json` | `[]` | File or folder names (wildcards `*`, `?`), lowest priority first. Unlisted packs load alphabetically below the listed ones. An `@<pack id>` entry is an anchor: the packs listed before it load directly below that pack. |
| `exclude` | same | `[]` | Names (wildcards allowed) packfinder leaves alone. Excluded resource packs stay optional; excluded datapacks don't load. |
| `filter` | same | `{}` | Pack name (wildcards allowed) → paths inside the pack to hide (`*` within a folder, `**` across folders). `pack.mcmeta` is never hidden. |
| `logOrder` | same | `false` | Logs the resulting order, with pack IDs, whenever it changes. |
| (all of the above) | `config/packfinder/datapack_order.json` | file absent | Same, for `datapacks/`. |

Edits apply on F3+T (resource packs) or `/reload` (datapacks).

## Changes

- 2026-11-28: Source copied from the modpack template. Jar not installed: Paxi stays the loader for now.
- 2026-12-20: Build against Forge 47.4.15 (was 47.4.10), matching the instance and the other mods. Build file only: the jar in `mods/` was not rebuilt and no load test was run.
- 2026-12-20: Source updated from 1.0.0 to upstream release 1.4.0 (`cb4494e` in `soldierdonkey/packfinder`), with `forge_version=47.4.15` kept. Adds anchors (1.1.0), `exclude` (1.2.0), wildcards, `logOrder` and ordering with Paxi installed (1.3.0), and `filter` (1.4.0); license is now MIT. Tested: `./gradlew build -x copyJarToMods` with JDK 21 passed, unit tests included (4m 40s), producing `build/libs/packfinder-1.4.0.jar`. The jar was not copied into `mods/` and no load test was run, because the mod is still not installed.
- 2026-12-20: Installed `mods/packfinder-1.4.0.jar` next to Paxi, without order files. Headless test (`./run-pack.sh --headless --until 'Sound engine started'`, no world: `saves/` is empty) passed, main menu in 31 s. Log: `[PackFinder] Found 30 packs in .../resourcepacks`; the resource manager now lists Paxi's 33 packs and then the 30 `file/` packs from `resourcepacks/` on top. ERROR lines went from 714 to 1414, all extra ones duplicate `[citresewn] CIT Warning: Unknown enchantment` lines from the second copy of Enchanting Reimagined; other errors unchanged (63 → 62). None of the `resourcepacks/` zips touch the paths `avaloria_compat` overrides or filters. Datapack side (`datapacks/`, absent) not exercised: no world to join.
- 2026-12-20: Added `config/packfinder/resourcepack_order.json` excluding all 30 zips in `resourcepacks/`. Each is a copy of a Paxi pack: same name, a newer version (`Fantasy Ores++ v8`/`v7`, `FreshAnimations_v1.11.2`/`v1.10.4`, `Bibliophilia 1.17`/`1.16.1`, Immersive Interfaces 0.8.3/0.8.2), another variant (`Grimdark-VoidPurple-Glint`/`ShockGold`), or a renamed copy (`fresh_waystones.zip` = `waystones_1.20.1_update_5.zip`, same author and files). Headless test (no world) passed in 26 s: `[PackFinder] Found 0 packs ...; excluded: ...`, the resource manager lists the same 39 packs as before packfinder, ERROR lines 713 (714 before packfinder).

- 2026-12-20: Took over from Paxi ([migration](../todo/packfinder-migrate-from-paxi.md)). Moved `avaloria_compat` to `datapacks/` and `resourcepacks/` ([compat](compat.md)), the armor trim datapack to `datapacks/dont-unzip-more-armor-trims-datapack.zip` (the identical unzipped copy dropped) and the `[No Glow Version] More Armor Trim Materials` folder to `resourcepacks/` (its zip dropped: it nests the pack one folder down, so it never loaded). Deleted Paxi's 30 older copies of the `resourcepacks/` zips, and moved `Os' Colorful Grasses (Short).zip`, which only Paxi had, to `resourcepacks/` (`modrinth` in `mods.json`). `resourcepack_order.json` now carries Paxi's alphabetical order over to the new file names, with `avaloria_compat` moved to the top. Immersive Interfaces stays at 0.8.2 (`§6Immersive§8_§6Interfaces§8.zip`, `modrinth` in `mods.json`) and the CurseForge-installed 0.8.3 (`6Immersive8_6Interfaces8.zip`) is excluded: its core shaders need `#version 460`, which macOS OpenGL 4.1 can't compile, and the game crashed at the end of the loading screen (`could not reload shaders`, `Invalid shaders/core/position_tex.json`). Headless test with `./run-pack.sh --headless --world "New World"`: pass, joined after 39 s. `[PackFinder] Found 33 packs in .../resourcepacks` and `Found 2 packs in .../datapacks`; the logged order matches the order file. `/datapack list` ends with `[avaloria_compat], [dont-unzip-more-armor-trims-datapack.zip]`. ERROR lines 765 vs 715 with Paxi: the 50 extra are `[citresewn] CIT Warning: Unknown enchantment` lines. One expected warning: `Missing data pack dont-unzip-more-armor-trims-datapack` (the world's old Paxi ID). Resource packs not yet checked in a running client.
- 2026-12-20: Paxi removed (by the user, in the CurseForge app; dropped from `mods.json`) and its leftover `config/paxi/` order files deleted. packfinder is now the only pack loader. Headless test with `./run-pack.sh --headless --world "New World" --run "datapack list"`: pass, joined after 125 s; `[PackFinder] Found 33 packs in .../resourcepacks; excluded: 6Immersive8_6Interfaces8.zip`, `Found 3 packs in .../datapacks`; `/datapack list` ends with `[avaloria_compat], [avaloria_core], [dont-unzip-more-armor-trims-datapack.zip]`; 764 ERROR lines (765 with Paxi installed), none from packfinder.
- 2026-12-20: Dropped the `exclude` for Immersive Interfaces 0.8.3 and deleted its leftover zip `resourcepacks/6Immersive8_6Interfaces8.zip`: the CurseForge app tracks 0.8.2 (`§6Immersive§8_§6Interfaces§8.zip`, in `minecraftinstance.json`). `./fetch.sh --generate` dropped the 0.8.3 entry from `mods.json`; the 0.8.2 entry stays `modrinth` (the CurseForge file disallows third-party downloads) and now carries the app's `projectId` 1087342 and `fileId` 7937133. Headless test with `./run-pack.sh --headless --world "New World"`: pass, joined after 213 s (244 s load), no shader errors; `[PackFinder] Found 33 packs in .../resourcepacks` with no `excluded:` list, `§6Immersive§8_§6Interfaces§8.zip` at 32; 765 ERROR lines.
- 2026-12-21: In-game test passed (checked by the user): every resource pack is listed in F3+T in the right order with `avaloria_compat` on top, and the compat filters still hide the broken models. Closed the todo `docs/todo/packfinder-migrate-from-paxi.md`.

## Gotchas

- Immersive Interfaces 0.8.3 and later crash macOS clients (GLSL 460 shaders). The CurseForge app tracks 0.8.2 (`§6Immersive§8_§6Interfaces§8.zip`); don't update it there until a version with `#version 150` shaders comes out. If a newer zip appears in `resourcepacks/`, delete it or list it in `exclude`.
- Any pack a player drops into `resourcepacks/` or `datapacks/` is forced on unless `exclude` names it. One that needs a missing mod can crash the game at load.
- A pack update that renames its file drops it to the unlisted group (lowest priority) unless a wildcard entry matches it. The log warns `[PackFinder] ... lists <name>, which is not a pack`.
- `./gradlew build` copies the jar into `mods/`, replacing `mods/packfinder-*.jar`. Run `./fetch.sh --generate` after a version bump.
- Upstream is `https://github.com/soldierdonkey/packfinder` (a submodule in Winterheart and modpack-template). Avaloria keeps a plain copy: to update, copy a release commit over `mod-src/packfinder/` and set `forge_version` back to the instance's Forge.
