# paxi

Third-party mod [Paxi](https://www.curseforge.com/minecraft/mc-mods/paxi) (`mods/Paxi-1.20-Forge-4.0.jar`, needs YUNG's API). It loads every datapack in `config/paxi/datapacks/` and every resource pack in `config/paxi/resourcepacks/`. Since the [packfinder migration](../todo/packfinder-migrate-from-paxi.md) both folders are empty and [packfinder](packfinder.md) loads the packs: Paxi is still installed but loads nothing, until it is removed in the CurseForge app.

## Files

- `config/paxi/datapack_load_order.json`, `config/paxi/resourcepack_load_order.json`: Paxi's order files (`loadOrder`, empty). Kept so Paxi doesn't rewrite them as untracked files while it is installed; deleted with the mod.

## How it works

Paxi creates `config/paxi/datapacks/` and `config/paxi/resourcepacks/` at launch if they are missing. Git doesn't track the empty folders. Nothing in them means Paxi adds no packs, so no pack loads twice.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `loadOrder` | `config/paxi/datapack_load_order.json` | `[]` | Datapack file or folder names, in load order |
| `loadOrder` | `config/paxi/resourcepack_load_order.json` | `[]` | Resource pack file or folder names, in load order |

## Changes

- 2026-11-28: Documented when the repo moved to the modpack template layout. Paxi stays the pack loader for now; packfinder's source is in `mod-src/packfinder/` but its jar is not installed.
- 2026-12-20: packfinder installed next to Paxi; see [packfinder](packfinder.md#changes).
- 2026-12-20: All packs moved out of `config/paxi/` ([packfinder](packfinder.md#changes)). With an empty `loadOrder`, Paxi had loaded its packs in alphabetical file-name order; that order is carried over to `config/packfinder/resourcepack_order.json`.

## Gotchas

- A pack put into `config/paxi/` loads as long as Paxi is installed, and twice if it is also in `resourcepacks/` or `datapacks/`. Don't use these folders.
