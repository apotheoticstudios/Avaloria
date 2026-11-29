# jei-compat-foundry-transfer

Add JEI's recipe transfer ("+") button to Monster Expansion's 5x5 Foundry.

- **Feature:** `jei-compat` (new; create `docs/features/jei-compat.md`)
- **Added:** 2026-11-28
- **Progress:** 0/4 (keep in sync with the row in [../TODO.md](../TODO.md))

## Steps

- [ ] Add JEI and `monsterexpansion` as compile dependencies in `mod-src/avaloria/build.gradle`.
- [ ] Add a client `@JeiPlugin` (`avaloria:jei`) that registers a transfer handler for `FoundryMenu` and `monsterexpansion:foundry` (recipe slots 0–24, inventory slots 26–61), and the Foundry block as the recipe catalyst. Load it only when both mods are present.
- [ ] Test in game: "+" and shift-"+" on an `avaloria:from_foundry_*` recipe and on a stock recipe, with missing ingredients, and with items already in the grid. Headless smoke test.
- [ ] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `docs/features/jei-compat.md`, `docs/features/core.md`

## Notes

- 2026-11-28: Monster Expansion's `FoundryJeiPlugin` registers the category, recipes and a click area, but no transfer handler or catalyst. `FoundryMenu` has the 25 grid slots first, then the result (25), then the player inventory.
- 2026-11-28: Assumed "autocomplete" means the "+" transfer button.
