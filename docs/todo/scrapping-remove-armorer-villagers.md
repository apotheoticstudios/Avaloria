# scrapping-remove-armorer-villagers

Remove armorer villagers, so cheap armor trades can't be scrapped for materials at a profit. Goes with [scrapping-rebalance](scrapping-rebalance.md).

- **Feature:** `scrapping` (new; create `docs/features/scrapping.md` if it doesn't exist)
- **Added:** 2026-11-28
- **Progress:** 0/5 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Existing armorers.** Villagers that already have the job keep it, including cured zombie armorers. Recommended: the core mod makes them unemployed when they load. Alternative: leave them, since only new worlds matter.
- **Other armor sellers.** Leatherworkers sell leather armor, and mods may add professions or trades. Recommended: leave leather, and check the mods for trades that sell scrappable armor.

## Steps

- [ ] In `config/paxi/datapacks/avaloria_core/` (create it if no earlier todo has), remove `minecraft:armorer` from the point of interest type tag `minecraft:acquirable_job_site`. Confirm that 1.20.1 villagers take jobs from this tag and that Forge's `remove` list works on it; otherwise do it in the core mod.
- [ ] Handle villagers that are already armorers.
- [ ] Check that no quest or mod depends on armorer trades, and list any other seller of scrappable armor.
- [ ] Test: a villager next to a blast furnace stays unemployed, the blast furnace still works (including splash potions), a new village has no armorers, and a cured zombie armorer. Headless smoke test.
- [ ] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `config/paxi/datapacks/avaloria_core/data/minecraft/tags/point_of_interest_type/acquirable_job_site.json`
- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar` (only if the core mod is needed)
- `docs/features/scrapping.md`

## Notes

- 2026-11-28: In vanilla, armorers sell diamond armor, and curing discounts can make it very cheap. Not checked against this pack's trade changes or tested in game.
- 2026-11-28: [villager-qol-trading-and-transport](villager-qol-trading-and-transport.md) makes rerolling and discounts easier to get.
