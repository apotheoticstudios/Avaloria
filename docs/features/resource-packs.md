# resource-packs

Third-party resource packs shipped with the instance. The CurseForge app installs them in `resourcepacks/`, and [fetch](fetch.md) downloads them there, and [packfinder](packfinder.md) loads them from there. [Paxi](paxi.md) also loads its older copies in `config/paxi/resourcepacks/`, below them, until the [packfinder migration](../todo/packfinder-migrate-from-paxi.md). The in-house pack is `config/paxi/resourcepacks/avaloria_compat` ([paxi](paxi.md)).

## Files

- `resourcepacks/`: the CurseForge-installed packs (untracked, listed in `mods.json`)
- `config/paxi/resourcepacks/`: Paxi's copies, loaded below `resourcepacks/` (tracked, Git LFS)
- `config/paxi/resourcepack_load_order.json`: priority order
- `.gitattributes`: line ending rules; jars and zips use Git LFS

## How it works

Zips in `resourcepacks/` are not tracked in git: [fetch](fetch.md) lists them in `mods.json` and downloads them. The copies in `config/paxi/resourcepacks/` are tracked, because fetch doesn't cover that folder.

## Config / tunables

None. Priority is set in the order file (see [paxi](paxi.md)).

## Changes

- 2026-12-20: packfinder installed: the zips in `resourcepacks/` now load, above Paxi's copies.
- 2026-11-28: Created from the modpack template. The 30 zips in `resourcepacks/` were untracked and listed in `mods.json` (13 CurseForge, 13 Modrinth, 4 manual).

## Gotchas

- A player's `options.txt` (untracked) may still name a removed pack.
- After adding, updating or removing a pack, run `./fetch.sh --generate`.
- Most packs are in both folders and load twice; the `resourcepacks/` copy is on top and wins. Updating a pack in the CurseForge app now takes effect, but the old copy in `config/paxi/resourcepacks/` still loads underneath ([paxi](paxi.md#gotchas)).
- A pack is enabled as soon as it is in `config/paxi/resourcepacks/`. Add it to the order file if its priority matters.
- Check a pack's license on each site before setting it to `repo` in `mods.json`.
