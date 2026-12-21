# paxi

Third-party mod [Paxi](https://www.curseforge.com/minecraft/mc-mods/paxi) (`mods/Paxi-1.20-Forge-4.0.jar`, needs YUNG's API) loads every datapack in `config/paxi/datapacks/` into every world and every resource pack in `config/paxi/resourcepacks/` on every client. Until the [packfinder migration](../todo/packfinder-migrate-from-paxi.md), these two folders stand in for the template's `datapacks/` and `resourcepacks/<pack_id>_*`.

## Files

- `config/paxi/datapack_load_order.json`: datapack priority (`loadOrder`, empty).
- `config/paxi/resourcepack_load_order.json`: resource pack priority (`loadOrder`, empty).
- `config/paxi/datapacks/avaloria_compat/`: in-house datapack. Compatibility fixes: structure `.nbt` overrides for `epic` and `grim_kingdoms`, stronghold template pools for `stellaris` and `fokastudio`, `opposing_force` advancements, and a `filter` in `pack.mcmeta` that hides two broken `legionary` files.
- `config/paxi/resourcepacks/avaloria_compat/`: in-house resource pack. Client asset fixes for `goblins` and `simplybows`, and a `filter` in `pack.mcmeta` that hides broken `small_end_features` and `serene_shrubbery` models.
- `config/paxi/datapacks/dont-unzip-more-armor-trims-datapack/` and `.zip`: third-party datapack (More Armor Trim Materials, `lenny` namespace).
- `config/paxi/resourcepacks/*.zip`, `config/paxi/resourcepacks/[No Glow Version] More Armor Trim Materials/`: third-party resource packs, tracked in git through Git LFS.

## How it works

Paxi reads both folders at startup and on `/reload` (datapacks) or F3+T (resource packs). Every pack in them is forced on; players can't disable them. With an empty `loadOrder`, Paxi's own default order applies. The folder paths are fixed in Paxi and can't be configured.

Datapacks in Paxi load above the mod jars' own data, so `avaloria_compat` overrides mod files by using the same `data/<namespace>/<path>` ([data-map](../data-map.md)). KubeJS's `kubejs/data/` is a separate data source ([kubejs](kubejs.md)).

`config/paxi/` is not covered by [fetch](fetch.md): its zips stay tracked in git.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `loadOrder` | `config/paxi/datapack_load_order.json` | `[]` | Datapack file or folder names, in load order |
| `loadOrder` | `config/paxi/resourcepack_load_order.json` | `[]` | Resource pack file or folder names, in load order |

## Changes

- 2026-11-28: Documented when the repo moved to the modpack template layout. Paxi stays the pack loader for now; packfinder's source is in `mod-src/packfinder/` but its jar is not installed.
- 2026-12-20: packfinder installed next to Paxi; see [packfinder](packfinder.md#changes).

## Gotchas

- **Two copies of most third-party resource packs.** The CurseForge app installs and updates packs in `resourcepacks/` (listed in `mods.json`), but Paxi only loads the copies in `config/paxi/resourcepacks/`, and those are older versions (e.g. `FreshAnimations_v1.10.4.zip` in Paxi vs `FreshAnimations_v1.11.2_1.20.zip` in `resourcepacks/`). An update made in the app has no effect until the zip is also copied into `config/paxi/resourcepacks/`, unless its new file name is missing from packfinder's `exclude` list, in which case both load. The packfinder migration removes the duplication.
- `[No Glow Version] More Armor Trim Materials` is in `config/paxi/resourcepacks/` both as a zip and as an unzipped folder, so it loads twice.
- [packfinder](packfinder.md) is installed alongside Paxi. `config/packfinder/resourcepack_order.json` excludes the `resourcepacks/` copies of Paxi's packs so they don't load twice.
