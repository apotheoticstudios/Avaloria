# resource-packs

Third-party resource packs shipped with the instance. The CurseForge app installs them in `resourcepacks/`, and [fetch](fetch.md) downloads them there, but [Paxi](paxi.md) loads the copies in `config/paxi/resourcepacks/`. [packfinder](packfinder.md) is installed and would load `resourcepacks/`, but its order file excludes every pack that Paxi also has, which is all of them for now. The [packfinder migration](../todo/packfinder-migrate-from-paxi.md) switches over. The in-house pack is `config/paxi/resourcepacks/avaloria_compat` ([paxi](paxi.md)).

## Files

- `resourcepacks/`: the CurseForge-installed packs (untracked, listed in `mods.json`)
- `config/paxi/resourcepacks/`: the packs that load (tracked, Git LFS)
- `config/packfinder/resourcepack_order.json`: excludes the `resourcepacks/` copies of Paxi's packs
- `config/paxi/resourcepack_load_order.json`: priority order
- `.gitattributes`: line ending rules; jars and zips use Git LFS

## How it works

Zips in `resourcepacks/` are not tracked in git: [fetch](fetch.md) lists them in `mods.json` and downloads them. The copies in `config/paxi/resourcepacks/` are tracked, because fetch doesn't cover that folder.

## Config / tunables

None. Priority is set in the order file (see [paxi](paxi.md)).

## Changes

- 2026-12-20: packfinder installed; its order file excludes the 30 zips in `resourcepacks/`, so Paxi's copies still decide what loads.
- 2026-11-28: Created from the modpack template. The 30 zips in `resourcepacks/` were untracked and listed in `mods.json` (13 CurseForge, 13 Modrinth, 4 manual).

## Gotchas

- A player's `options.txt` (untracked) may still name a removed pack.
- After adding, updating or removing a pack, run `./fetch.sh --generate`.
- Updating a pack in the CurseForge app changes only `resourcepacks/`, and the new file name isn't in packfinder's `exclude` list, so it loads on top of Paxi's old copy. Either copy the new zip into `config/paxi/resourcepacks/` (deleting the old one) and add the new name to `exclude`, or remove the old Paxi copy. The two folders are out of step now ([paxi](paxi.md#gotchas)).
- A pack is enabled as soon as it is in `config/paxi/resourcepacks/`. Add it to the order file if its priority matters.
- Check a pack's license on each site before setting it to `repo` in `mods.json`.
