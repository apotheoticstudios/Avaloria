# packfinder

Own mod (`packfinder`) that keeps every pack in `resourcepacks/` and `datapacks/` enabled, in a fixed priority order. Third-party packs can stay where the CurseForge app installs them.

**Installed alongside [Paxi](paxi.md).** Both load packs until the [migration](../todo/packfinder-migrate-from-paxi.md) removes Paxi: Paxi loads `config/paxi/resourcepacks/` and `config/paxi/datapacks/`, packfinder loads `resourcepacks/` and `datapacks/` on top of them. Every pack now in `resourcepacks/` is a copy of one in Paxi's folder, so `config/packfinder/resourcepack_order.json` excludes all 30 by name and packfinder loads none of them; a pack added there later loads. `publish.sh` skips this mod: upstream publishes it.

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
- `config/packfinder/resourcepack_order.json`: `exclude` list of the 30 zips in `resourcepacks/` that Paxi also loads from `config/paxi/resourcepacks/`.
- `mods/packfinder-1.4.0.jar`: built jar, tracked in git (`!mods/packfinder-*.jar` in `.gitignore`, a `repo` entry in `mods.json`).
- `publish.sh`: `SKIP_MODS` lists packfinder.

## How it works

On `AddPackFindersEvent` the mod adds one `RepositorySource` per pack type: `resourcepacks/` for client resources, `datapacks/` for server data (created if missing). It finds zip and folder packs with vanilla's `FolderRepositorySource.discoverPacks` and builds each as a required pack. Packs named in `exclude` are skipped; packs matched by `filter` are wrapped so the listed files are hidden.

| Pack type | Pack ID | Why |
| --- | --- | --- |
| Resource pack | `file/<name>` | Same ID as vanilla's own entry. Sources added by mods run after vanilla's and replace it, so the pack is listed once and can't be disabled. |
| Datapack | `<name>` | No clash with a world's own `file/` datapacks. |

`PackRepositoryMixin` runs after `PackRepository.reload`, `setSelected`, `addPack` and `removePack`, and moves these packs into place in order-file order, whatever order `options.txt` or the world saved: above all other selected packs, or directly below an anchor pack. Hooking those methods (not `rebuildSelected`) keeps the order when Paxi is installed, since Paxi replaces the selection step.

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

## Gotchas

- Any pack a player drops into `resourcepacks/` or `datapacks/` is forced on unless `exclude` names it. One that needs a missing mod can crash the game at load.
- A pack update that renames its file drops it to the unlisted group unless a wildcard entry matches it. The log warns `[PackFinder] ... lists <name>, which is not a pack`.
- While Paxi is installed, a pack in both `resourcepacks/` and `config/paxi/resourcepacks/` loads twice unless the `resourcepacks/` copy is in `exclude`. The `resourcepacks/` copy is on top and wins. After the CurseForge app updates a pack (new file name), its new zip is no longer excluded: add the new name, or copy the zip into Paxi's folder and keep excluding it.
- `./gradlew build` copies the jar into `mods/`, replacing `mods/packfinder-*.jar`. Run `./fetch.sh --generate` after a version bump.
- Upstream is `https://github.com/soldierdonkey/packfinder` (a submodule in Winterheart and modpack-template). Avaloria keeps a plain copy: to update, copy a release commit over `mod-src/packfinder/` and set `forge_version` back to the instance's Forge.
