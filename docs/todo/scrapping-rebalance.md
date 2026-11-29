# scrapping-rebalance

Move armor scrapping from KubeJS into the core mod and make it always return less than the item cost to make.

- **Feature:** `scrapping` (new; create `docs/features/scrapping.md`)
- **Added:** 2026-11-28
- **Progress:** 0/9 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-11-28. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Mechanic | One-shot: scrapping consumes the armor and returns a share of its material cost, scaled by remaining durability. No partial-durability use and no random roll. |
| Material costs | The core mod reads each scrappable item's loaded crafting or `monsterexpansion:foundry` recipe on reload and counts its ingredients. Tag ingredients return a fallback item listed in the datapack. |
| Delivery | Crafting recipe: armor plus its tier hammer gives a scrap bundle item (`avaloria:` ID). Its tooltip lists the exact return before the player takes it, and it unpacks into those materials. |
| Looted armor | Every listed armor piece is scrappable at the same rate, wherever it came from. The armorer trade route is closed by [scrapping-remove-armorer-villagers](scrapping-remove-armorer-villagers.md). |
| Return rate | `0.75`, set in the datapack. |
| Rounding | Each material returns `cost × remaining durability fraction × rate`, rounded to the nearest whole number, with exact halves rounding down. It never exceeds the material's cost. A material used once, such as a gem or totem, comes back above 2/3 durability. |
| Unpacking | The bundle unpacks automatically when it enters the inventory. |
| Hammer cost | 1 hammer use per material returned. Total uses per hammer are configurable in `config/paxi/datapacks/avaloria_core/` and default to `32`. |
| Hammer uses | Shared durability bar: each material returned costs `max durability / total uses` durability. The core mod stores the leftover fraction on the hammer. |
| Low hammer | If fewer uses are left than materials returned, the player gets the full return and the hammer breaks. |
| Nothing to return | If every material rounds to `0`, the recipe gives no result. |
| Several recipes | A listed item with more than one recipe is not scrappable. On reload the core mod logs it and sends a chat message to operators, and again to each operator who joins while the problem remains. |
| No recipe | A listed item with no loaded recipe is not scrappable. Logged only. |
| Anvil repair block | Removed, not ported: anvil material repair is allowed again. |
| Old scrap boxes | Unopened `kubejs:custom_scrap_box` items are left to vanish. No conversion code. |

## Steps

- [ ] Create the datapack `config/paxi/datapacks/avaloria_core/` (if no earlier todo has) with the scrapping tuning: rate (`0.75`), total uses per hammer (default `32`), and item to hammer mapping (today `SYSTEM_CONFIG.tiers` and `armor_sets` in `kubejs/server_scripts/armor.js`).
- [ ] Core mod: one-shot scrapping recipe and bundle item (`avaloria:` IDs). It consumes the armor and returns `cost × remaining durability fraction × rate` of each material, rounded to nearest with halves down. Each material returned costs 1 hammer use (`max durability / total uses` durability, with the fraction stored on the hammer). The bundle tooltip lists the exact return, and the bundle unpacks automatically in the inventory. A hammer with too few uses left still gives the full return and breaks. No result if nothing would be returned.
- [ ] Core mod: derive material costs from loaded recipes with `Recipe#getIngredients()`, with a datapack fallback item for each tag ingredient (today `scrapRewardOverrides`), including `#minecraft:saplings`. Items with more than one recipe are not scrappable; log them and send operators a chat message on reload and when they join. Items with no recipe are not scrappable and only logged.
- [ ] Remove the anvil material-repair block in `kubejs/startup_scripts/scrapping.js` without porting it, and confirm anvil material repair works.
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
- 2026-11-28: Mechanic: chose one-shot over a repeatable roll with fixed math (free repairs would still farm materials) and repeatable scrapping with a lifetime use limit (needs per-item data and extra edge cases). One-shot stays net-negative however the item was repaired.
- 2026-11-28: Material costs: chose reading the loaded recipes over hand-written or script-generated JSON, because costs then can't drift from what players craft. Crafting and foundry recipes both implement `getIngredients()`, so no compile dependency on `monsterexpansion` is needed.
- 2026-11-28: `scrapRewardOverrides` has no entry for `#minecraft:saplings` (secondary material of `wald_knight`), so that reward is probably broken today. Not tested in game.
- 2026-11-28: Delivery: chose a crafting recipe with a scrap bundle over a new scrapping block (most work, new station to teach) and use in hand (easy accidents, clashes with hammer right-click actions). It keeps what players know and previews the return.
- 2026-11-28: Looted armor: chose one rate for all listed armor over crafted-only or a lower looted rate, which both need crafted pieces to be marked. The armorer trade route is handled by removing armorers.
- 2026-11-28: Hammer uses: chose a shared durability bar over a separate scrap counter (two limits on one item) and changing maximum durability (also changes tool life and needs a mixin). It gives exact, configurable uses with one bar.
- 2026-11-28: Rounding changed from round down to nearest, so single gems and totems can be recovered. Halves round down because rounding 1.5 up would return the whole cost of 32 boots recipes (2 + 2 materials) at full durability. A script over the 222 pieces in `armor.js` found that, with halves down, each returns less than it cost.
