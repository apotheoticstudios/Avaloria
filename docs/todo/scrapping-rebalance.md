# scrapping-rebalance

Move armor scrapping from KubeJS into the core mod and make it always return less than the item cost to make.

- **Feature:** `scrapping` (new; create `docs/features/scrapping.md`)
- **Added:** 2026-11-28
- **Progress:** 0/9 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Mechanic.** Recommended: one-shot. The item is consumed and returns `floor(cost × remaining durability fraction × rate)` of each material. Alternative: keep the partial-durability random roll and only fix the math. One-shot is recommended because partial use lets repairs farm materials.
- **Return rate.** Recommended: `0.5`, read from the datapack.
- **Delivery.** A crafting recipe has one output. Recommended: keep a scrap bundle item that unpacks into the exact materials. Alternative: a new scrapping block with several output slots.
- **Where material costs come from.** Recommended: the mod reads each item's loaded crafting or foundry recipe on reload. Alternative: a hand-written or generated JSON per item. Reading recipes cannot drift from `armor.js`.
- **Looted armor.** Should armor that was found or dropped be scrappable? Recommended: yes, at the same rate. It is a material source, but not a loop.

## Steps

- [ ] Create the datapack `config/paxi/datapacks/avaloria_core/` (if no earlier todo has) with the scrapping tuning: rate, and item to hammer mapping (today `SYSTEM_CONFIG.tiers` and `armor_sets` in `kubejs/server_scripts/armor.js`).
- [ ] Core mod: scrapping recipe and bundle item (`avaloria:` IDs), consuming hammer durability.
- [ ] Core mod: derive material costs from loaded recipes, with a fallback item for tag ingredients (today `scrapRewardOverrides`).
- [ ] Move the anvil material-repair block from `kubejs/startup_scripts/scrapping.js` into the core mod.
- [ ] Delete `scrapping.js`, `registerScrapRecipes` and the `PlayerEvents.inventoryChanged` unpack listener in `armor_helper.js`.
- [ ] Add a check that logs any scrappable item whose maximum return is not below its cost, and confirm it logs nothing. Test craft, damage, repair and scrap in game.
- [ ] Show scrapping in JEI (same plugin as [jei-compat-foundry-transfer](jei-compat-foundry-transfer.md)).
- [ ] Reword the scrapping quest text in `config/ftbquests/quests/chapters/armor.snbt`.
- [ ] Headless smoke test; update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `config/paxi/datapacks/avaloria_core/`
- `kubejs/startup_scripts/scrapping.js`, `kubejs/server_scripts/armor_helper.js`, `kubejs/server_scripts/armor.js`
- `config/ftbquests/quests/chapters/armor.snbt`
- `docs/features/scrapping.md`, `docs/features/kubejs.md`

## Notes

- 2026-11-28: Current behaviour (`armor_helper.js`): armor plus the tier hammer gives `kubejs:custom_scrap_box`. Each use costs `1/N` of the armor's durability (N = material count) and 1 hammer durability. Unpacking gives at most one item, with chance `count/(N+1)` per material.
- 2026-11-28: It can be net-positive today:
  - Boots cost is overcounted. `baseCounts[3]` says 4 main material but the pattern uses 2, so 6 are counted for a recipe that uses 4. Diamond boots return about 5.1 diamonds on average.
  - Durability is renewable (`durability_fix.js` repairs 10 per kill, plus mending), so one item can be scrapped again and again.
  - Rounding of the per-use damage can add a use, which brings other pieces up to break-even.
- 2026-11-28: Found by reading the scripts; not reproduced in game.
- 2026-11-28: Removing `kubejs:custom_scrap_box` deletes any unopened boxes in existing worlds.
