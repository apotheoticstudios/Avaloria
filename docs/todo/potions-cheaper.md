# potions-cheaper

Make potions cheaper and explain how to make them earlier in the quest book.

- **Feature:** `potions` (new; create `docs/features/potions.md`)
- **Added:** 2026-11-28
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Fermenting cost.** Recommended: 1 nether wart per potion (shapeless) instead of 2. Alternative: one wart ferments a whole stack.
- **Upgrade cost.** Recommended: Strong uses a gold ingot instead of a diamond, Mighty a diamond instead of netherite scrap, and the netherite scrap catalysts become diamonds. Alternative: keep materials and give 2 potions per upgrade.
- **Fermenting before the Nether.** Nether wart blocks all potions until the Nether, more so with [nether-gate-progression](nether-gate-progression.md). Recommended: accept a second overworld ferment ingredient. Alternative: add an overworld source of nether wart.
- **Offhand effect.** Holding a fermented potion in the offhand grants its effect without drinking it. Is that intended? Recommended: remove the free effect and keep the duration growth.
- **Where the logic lives.** Recommended: edit `potions.js` in place (existing script). Alternative: port potions to the core mod as part of this work.

## Steps

- [ ] Apply the new costs.
- [ ] Add JEI information pages that explain raw, upgrade, splash, lingering and ferment.
- [ ] Move the potion quest `431C8B0D36ED21B0` from Act II to Act I or the prologue, and split it into short steps with the crafting layout.
- [ ] Update `kubejs/POTION_RECIPES.txt` to match.
- [ ] `/reload`, craft one potion of each stage in game; headless smoke test.
- [ ] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `kubejs/server_scripts/potions.js`, `kubejs/POTION_RECIPES.txt`
- `config/ftbquests/quests/chapters/act_2.snbt`, `act_1.snbt`, `prologue.snbt`
- `docs/features/potions.md`, `docs/features/kubejs.md`

## Notes

- 2026-11-28: Current costs. Brewing stands are disabled.
  - Raw Tier I: 6 water bottles, 1 catalyst and 1 tuning item give 6.
  - Strong: 2 identical Tier I and 1 diamond give 1.
  - Mighty: 2 identical Strong and 1 netherite scrap give 1 (4 Tier I, 2 diamonds and 1 scrap in total).
  - Splash: blast furnace. Lingering: smoker.
  - Ferment: smithing table with 2 nether wart per potion.
