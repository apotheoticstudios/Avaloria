# potions-cheaper

Make potions cheaper and explain how to make them earlier in the quest book.

- **Feature:** `potions` (new; create `docs/features/potions.md`)
- **Added:** 2026-11-28
- **Progress:** 6/7 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-12-20. Change them here if the plan changes. Research facts for implementing: `four-todos-brief` in the orchestrator scratchpad (summarised in Notes where needed).

| Topic | Decision |
| --- | --- |
| Fermenting cost | One ferment item ferments a whole stack: a new crafting recipe (potion stack + 1 ferment item) replaces the smithing ferment. Check how the recipe handles stacks of up to 16 (`potion_stacking.js`) and say in the quest how it works. |
| Upgrade cost | Strong uses a gold ingot instead of a diamond, Mighty a diamond instead of netherite scrap, and the netherite-scrap catalysts become diamonds. |
| Fermenting before the Nether | Item tag `avaloria:potion_ferments` = `minecraft:nether_wart` + `minecraft:brown_mushroom`; every ferment recipe accepts the tag. |
| Offhand effect | Remove the free effect. Keep duration growth while a fermented potion is held in the offhand, capped at ×2 (5 minutes); the timer resets when the held potion changes. |
| Where the logic lives | Inferred: edit `kubejs/server_scripts/potions.js` in place (existing script); the JEI information pages are a `PotionInfoJei` module in the core mod JEI plugin (`compat/jei/`), text in the core mod `en_us.json` (repo rule: new logic in the mod). |
| Potion quest | Optional Act I branch after the Ink Titan quest `47E8009EB42D5D94`: Raw potion → Splash/Lingering → Strong → Ferment, each with its crafting layout. Replaces quest `431C8B0D36ED21B0` (Act II) and drops its offhand text. |
| Offhand timer | Growth progress is stored on each potion stack (`OffhandTicks`), capped at ×2; stacks grown past ×2 before the cap are clamped when used. |
| Ferment quest task | Weak NBT match on `{IsFermenting:1b}` (the script stores it as a byte). |

## Steps

- [x] Apply the new costs.
- [x] Add JEI information pages that explain raw, upgrade, splash, lingering and ferment.
- [x] Move the potion quest `431C8B0D36ED21B0` from Act II to Act I or the prologue, and split it into short steps with the crafting layout.
- [x] Update `kubejs/POTION_RECIPES.txt` to match.
- [x] Headless smoke test: `/reload`, recipes, ferment probe, offhand probe, JEI log line, quest load and ferment task.
- [ ] In game: craft one potion of each stage through the GUI (whole-stack ferment in a crafting table and the 2×2 grid, shift-click, full inventory), hold a fermented potion in the offhand (no effect, lore grows to ×2 and stops, swap keeps per-stack growth), look at the JEI pages (U/R on a raw potion, a fermented one, nether wart), and check that crafting a raw potion completes Raw Potions while water bottles don't.
- [x] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `kubejs/server_scripts/potions.js`, `kubejs/POTION_RECIPES.txt`
- `config/ftbquests/quests/chapters/act_2.snbt`, `act_1.snbt`, `prologue.snbt`
- `docs/features/potions.md`, `docs/features/kubejs.md`, `docs/features/jei-compat.md`, `docs/features/ftb-quests.md`
- `datapacks/avaloria_core/data/avaloria/tags/items/potion_ferments.json`
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/compat/jei/PotionInfoJei.java`, `mod-src/avaloria/src/main/resources/assets/avaloria/lang/en_us.json`

## Notes

- 2026-11-28: Current costs. Brewing stands are disabled.
  - Raw Tier I: 6 water bottles, 1 catalyst and 1 tuning item give 6.
  - Strong: 2 identical Tier I and 1 diamond give 1.
  - Mighty: 2 identical Strong and 1 netherite scrap give 1 (4 Tier I, 2 diamonds and 1 scrap in total).
  - Splash: blast furnace. Lingering: smoker.
  - Ferment: smithing table with 2 nether wart per potion.
- 2026-12-20: Fermenting before the Nether: chose brown mushroom as a second ferment ingredient over a one-off quest reward of wart and soul sand, and over keeping fermenting Nether-only.
- 2026-12-20: Offhand: found that the growth was uncapped (13× after an hour), saved onto the stack, and that the free effect applied to splash and lingering potions too.
- 2026-12-20: Recommended answers accepted by the user.
- 2026-12-20: Implemented in `potions.js`, `PotionInfoJei` and the Act I quests ([potions](../features/potions.md)). The hidden headless client doesn't tick the player, so `PlayerEvents.tick` never fires headlessly; the offhand logic was driven through `growOffhandPotion` from a temporary probe command instead. Only the in-game step is left.
