# resource-packs

Third-party resource packs shipped with the instance. The CurseForge app installs them in `resourcepacks/`, [fetch](fetch.md) downloads them there, and [packfinder](packfinder.md) loads every pack in that folder, always on, in the order set in `config/packfinder/resourcepack_order.json`. The in-house pack `resourcepacks/avaloria_compat` belongs to [compat](compat.md).

## Files

- `resourcepacks/*.zip`: the third-party packs (untracked, listed in `mods.json`)
- `resourcepacks/[No Glow Version] More Armor Trim Materials/`: third-party pack kept as a folder (tracked), the client side of the armor trim datapack ([data-map](../data-map.md))
- `config/packfinder/resourcepack_order.json`: priority order and exclusions ([packfinder](packfinder.md#config--tunables))
- `.gitattributes`: line ending rules; jars and zips use Git LFS

## How it works

Zips in `resourcepacks/` are not tracked in git: fetch lists them in `mods.json` (`curseforge`, `modrinth` or `manual`) and downloads them. Folders in `resourcepacks/` are tracked.

One zip is not installed by the CurseForge app, only listed in `mods.json` from Modrinth: `Os' Colorful Grasses (Short).zip`. Immersive Interfaces stays at 0.8.2 (`§6Immersive§8_§6Interfaces§8.zip`): the app tracks it, but `mods.json` downloads it from Modrinth because the CurseForge file disallows third-party downloads. 0.8.3 and later crash macOS ([packfinder](packfinder.md#gotchas)).

## Config / tunables

None here. Priority and exclusions: [packfinder](packfinder.md#config--tunables).

## Changes

- 2026-12-20: packfinder installed; its order file excludes the 30 zips in `resourcepacks/`, so Paxi's copies still decide what loads.
- 2026-12-20: packfinder loads `resourcepacks/` instead of Paxi loading `config/paxi/resourcepacks/`. The game now uses the CurseForge-updated versions: Bibliophilia 1.17 (was 1.16.1), Fantasy Ores++ v8 (v7), Fresh Animations 1.11.2 (1.10.4), Crimson Gui 1.0.0 with 130 more files, the newer Immersive Interfaces add-ons (Modded, Farmer's Delight, JEI, Sophisticated) and Eating Animations More Compat, Fresh Waystones (same pack as `waystones_1.20.1_update_5.zip`), and the Grimdark glint in VoidPurple instead of ShockGold. Immersive Interfaces itself stays at 0.8.2. `Os' Colorful Grasses (Short).zip` moved from Paxi's folder to `resourcepacks/`. Headless test: see [packfinder](packfinder.md#changes).
- 2026-12-20: Deleted the leftover Immersive Interfaces 0.8.3 zip (`6Immersive8_6Interfaces8.zip`); the CurseForge app tracks 0.8.2, which is what loads. 31 zips in `mods.json`.
- 2026-11-28: Created from the modpack template. The 30 zips in `resourcepacks/` were untracked and listed in `mods.json` (13 CurseForge, 13 Modrinth, 4 manual).

## Gotchas

- A player's `options.txt` (untracked) may still name a removed pack.
- After adding, updating or removing a pack, run `./fetch.sh --generate`, and add the pack to `loadOrder` if its priority matters (unlisted packs load below the listed ones).
- An update in the CurseForge app that renames a zip keeps its place only if a wildcard in `loadOrder` matches the new name.
- Check a pack's license on each site before setting it to `repo` in `mods.json`.
