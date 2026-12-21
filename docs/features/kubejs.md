# kubejs

KubeJS scripts and data that predate the template layout: recipes, armor and potion tuning, boss progression, worldgen tags and biome modifiers. Under the template rules, new logic goes in the core mod ([core](core.md)) and new data in a datapack in `datapacks/` ([packfinder](packfinder.md)); this folder is kept as-is until its contents are moved.

## Files

- `kubejs/startup_scripts/potion_stacking.js`: makes potions stackable.
- `kubejs/server_scripts/armor.js`, `kubejs/server_scripts/armor_helper.js`: armor recipes (`armor_sets`, crafting and Foundry) and each set's scrapping tier (`SYSTEM_CONFIG.tiers`, read by `python/scrapping/generate_scrappable_tags.py`). Scrapping itself is in the core mod ([scrapping](scrapping.md)).
- `kubejs/server_scripts/potions.js`, `kubejs/POTION_RECIPES.txt`: potion recipes (`POTION_CONFIG`) and their list.
- `kubejs/server_scripts/misc_recipes.js`, `kubejs/server_scripts/MultiMachineRecipe.js`: recipe additions and changes.
- `kubejs/server_scripts/durability_fix.js`: durability handling on entity death.
- `kubejs/server_scripts/boss_progression/`: boss crafting, the Blot lock and the ending (`blot_thing.js`, `boss_crafting.js`, `ending.js`). The boss filter, ambushes and beast summoning moved to the core mod ([boss-progression](boss-progression.md)).
- `kubejs/client_scripts/RemoveCratesJEI.js`: hides items from JEI. `kubejs/client_scripts/example.js`: KubeJS's example.
- `kubejs/config/`: KubeJS settings.
- `kubejs/assets/minecraft/textures/models/armor/`: leather armor texture overrides.
- `kubejs/data/`: datapack data. Biome modifiers (`kubejs/data/kubejs/forge/biome_modifier/`), spawn biome tags (`kubejs/data/kubejs/tags/worldgen/biome/`), structure biome tags for several mods, placed features for `goblins`, `kobolds`, `ogres`, `trolls`, `foolish` structures, `grim_kingdoms` structure set and pool, `stellarity` functions, Curios slots. Some of the tag files are generated ([structure-biome-compat](structure-biome-compat.md)).
- `kubejs/README.txt`: KubeJS's own folder guide.

## How it works

Startup scripts run once at game load; server scripts on every `/reload`; client scripts on F3+T. `kubejs/data/` and `kubejs/assets/` load as a datapack and a resource pack. Details per script are not documented yet.

## Config / tunables

The tunables are constants at the top of the scripts (`SYSTEM_CONFIG` in `armor.js`, `POTION_CONFIG` in `potions.js`).

## Changes

- 2026-12-20: Scrapping moved to the core mod ([scrapping](scrapping.md)): deleted `startup_scripts/scrapping.js` (scrap box item, anvil repair block), and `registerScrapRecipes`, the `materialCosts` bookkeeping and the unpack listener from `armor_helper.js`; the tier `hammer` fields left `armor.js` (now in `datapacks/avaloria_core/data/avaloria/recipes/scrapping.json`).
- 2026-12-20: `armor.js` used two item IDs that don't exist, `lowlands_clothing:axolotl_iron` (real: `axolotliron`) and `lowlands_clothing:treated_leather` (real: `treatedleather`). KubeJS turned them into empty ingredients, so the axolotl, gatesentry, plague doctor and swampland folks recipes needed fewer items (the axolotl helmet just one flowering azalea). Fixed the IDs. Found by the scrapping break-even check ([scrapping](scrapping.md)), which flagged the axolotl and gatesentry helmets; after the fix it flags nothing. Checked all 91 item IDs in `armor.js` against the live registry (`/clear @p <id> 0` through run-pack `--send`): only `philipsruins:broken_bone` (bone chestplate gem, mod not installed) is still unknown, left as is. Tested with `/reload` in a headless game (`./run-pack.sh --headless --world "New World" --keep-running`): no KubeJS errors.
- 2026-11-28: Documented when the repo moved to the modpack template layout. No files changed.

## Gotchas

- Startup script changes need a restart; `/kubejs reload_startup_scripts` is unreliable.
- Files listed in `kubejs/structure_biome_compat_manifest.json` are generated. Edit the generator instead ([structure-biome-compat](structure-biome-compat.md)).
