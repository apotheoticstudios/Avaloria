# scrapping-remove-armorer-villagers

Remove armorer villagers, so cheap armor trades can't be scrapped for materials at a profit. Goes with [scrapping-rebalance](scrapping-rebalance.md).

- **Feature:** `scrapping` (new; create `docs/features/scrapping.md` if it doesn't exist)
- **Added:** 2026-11-28
- **Progress:** 0/5 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-11-29. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Existing armorers | The core mod makes any armorer villager unemployed and clears its trades when it loads. This covers existing worlds, prebuilt structure armorers and cured zombie armorers. |
| Other armor sellers | Left as they are: leatherworkers, Ivy (`data/saintsdragons/ivy_trades/default.json`) and the Cult of Azazel netherite trader (`data/netherman/loot_tables/gameplay/trader_netherite.json`). Only armorers are removed. |

## Steps

- [ ] In `config/paxi/datapacks/avaloria_core/` (create it if no earlier todo has), remove `minecraft:armorer` from the point of interest type tag `minecraft:acquirable_job_site`. Confirm that 1.20.1 villagers take jobs from this tag and that Forge's `remove` list works on it; otherwise do it in the core mod.
- [ ] Core mod: when a villager with profession `minecraft:armorer` loads, set it to `minecraft:none` and clear its trades.
- [ ] Check that no quest or mod depends on armorer trades, and record the armor sellers left open in the feature doc.
- [ ] Test: a villager next to a blast furnace stays unemployed, the blast furnace still works (including splash potions), a new village has no armorers, prebuilt armorers in `ocean_lily_pad_village` and `epic` structures, a cured zombie armorer, and an existing world. Headless smoke test.
- [ ] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `config/paxi/datapacks/avaloria_core/data/minecraft/tags/point_of_interest_type/acquirable_job_site.json`
- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `docs/features/scrapping.md`

## Notes

- 2026-11-28: In vanilla, armorers sell diamond armor, and curing discounts can make it very cheap. Not checked against this pack's trade changes or tested in game.
- 2026-11-28: [villager-qol-trading-and-transport](villager-qol-trading-and-transport.md) makes rerolling and discounts easier to get.
- 2026-11-29: Some structures place villagers that are already armorers, selling iron armor: `data/ocean_lily_pad_village/structures/forgev2.nbt`, `forgev3.nbt`, `oceanlillypad_forge.nbt`, and `data/epic/structures/epic_dungeon/sand_dungeon/large_sand_rooms/large_sand_room22.nbt`. Found in the mod jars; not seen in game.
- 2026-11-29: Existing armorers: chose making them unemployed over leaving them (prebuilt and cured armorers would keep selling armor) and keeping the job with no trades (leaves villagers that can never trade).
- 2026-11-29: Armor sellers found besides armorers: leatherworkers (leather); Ivy, for a Cindervane egg (iron pieces among several possible rewards) or a Varasuchus egg (diamond chestplate); and the Cult of Azazel netherite trader (diamond pieces, 4 of 35 loot weight; price not checked). Traders defined only in mod code were not checked.
- 2026-11-29: Other armor sellers: chose removing armorers only over also overriding the Ivy and cult trader data, or removing every route including leatherworker trades. The remaining routes need dragon eggs or a random reward, or give only leather, so none is a clear cheap loop. Whether dragon eggs are renewable was not checked.
