# packfinder

Own mod (`packfinder`) that keeps every pack in `resourcepacks/` and `datapacks/` enabled, in a fixed priority order. Third-party packs can stay where the CurseForge app installs them.

**Not installed.** Avaloria still loads packs with [Paxi](paxi.md). The source is here for the [migration](../todo/packfinder-migrate-from-paxi.md); the jar, `config/packfinder/` and the `.gitignore` line are added then. `publish.sh` skips this mod until then.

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
- `config/packfinder/resourcepack_order.json`: resource pack priority (not created yet).
- `mods/packfinder-1.4.0.jar`: built jar (not installed yet).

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

## Gotchas

- Any pack a player drops into `resourcepacks/` or `datapacks/` is forced on unless `exclude` names it. One that needs a missing mod can crash the game at load.
- A pack update that renames its file drops it to the unlisted group unless a wildcard entry matches it. The log warns `[PackFinder] ... lists <name>, which is not a pack`.
- `./gradlew build` copies the jar into `mods/`, which installs the mod. Until the migration, build with `-x copyJarToMods`.
- Upstream is `https://github.com/soldierdonkey/packfinder` (a submodule in Winterheart and modpack-template). Avaloria keeps a plain copy: to update, copy a release commit over `mod-src/packfinder/` and set `forge_version` back to the instance's Forge.
