# jei-compat-foundry-transfer

Add JEI's recipe transfer ("+") button to Monster Expansion's 5x5 Foundry.

- **Feature:** `jei-compat` (new; create `docs/features/jei-compat.md`)
- **Added:** 2026-11-28
- **Progress:** 4/5 (keep in sync with the row in [../TODO.md](../TODO.md))

## Steps

- [x] Add JEI and `monsterexpansion` as compile dependencies in `mod-src/avaloria/build.gradle`.
- [x] Add a client `@JeiPlugin` (`avaloria:jei`) that registers a transfer handler for `FoundryMenu` and `monsterexpansion:foundry` (recipe slots 0–24, inventory slots 26–61), and the Foundry block as the recipe catalyst. Load it only when both mods are present.
- [x] Build and headless smoke test.
- [ ] **User:** test in game: "+" and shift-"+" on an `avaloria:from_foundry_*` recipe and on a stock recipe, with missing ingredients, and with items already in the grid. Steps in Notes (2026-12-20, in-game checklist).
- [x] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/compat/jei/`
- `mod-src/avaloria/build.gradle`, `mod-src/avaloria/gradle.properties`, `mod-src/avaloria/src/main/resources/META-INF/mods.toml`
- `docs/features/jei-compat.md`, `docs/features/core.md`, `docs/feature-map.md`, `docs/README.md`, `CHANGELOG.md`

## Notes

- 2026-11-28: Monster Expansion's `FoundryJeiPlugin` registers the category, recipes and a click area, but no transfer handler or catalyst. `FoundryMenu` has the 25 grid slots first, then the result (25), then the player inventory.
- 2026-11-28: Assumed "autocomplete" means the "+" transfer button.
- 2026-12-20: Steps 1, 2, 4 and the build/headless half of step 3 done; see [jei-compat](../features/jei-compat.md#changes). Headless join passed (128 s), log has `avaloria:jei: 1 module(s): [FoundryTransfer]`, no errors from `avaloria` or JEI. Only the in-game click test is left.
- 2026-12-20: Inferred: the plugin is generic, `compat/jei/AvaloriaJeiPlugin` forwarding JEI's hooks to one `JeiModule` class per feature, each created only when its required mod is loaded, so `scrapping-rebalance` adds its category as another module (mirrors the per-feature packages in `mod-src/avaloria/.../bossprogression/`).
- 2026-12-20: Inferred: Monster Expansion is compiled against the jar in `mods/` through `flatDir` + `fg.deobf` instead of CurseMaven, so the build uses exactly the installed version (mirrors the `mods/` hint in `mod-src/avaloria/build.gradle`).
- 2026-12-20: Inferred: `mods.toml` lists `jei` and `monsterexpansion` as optional with `ordering="NONE"`, so the mod load order (and the order of mod data) doesn't change (mirrors the commented dependency block in the same file).
- 2026-12-20: In-game checklist (needs a running client, in a creative or cheat-enabled world):
  1. Place a `monsterexpansion:foundry` and open it.
  2. Open JEI (`R` on any Foundry output, or click the Foundry's arrow). Pick a stock Foundry recipe and an `avaloria:from_foundry_*` one (any armor set with `withFoundry` in `kubejs/server_scripts/armor.js`).
  3. With all ingredients in the inventory: "+" fills one craft in the right 5x5 layout and the result slot shows the output; shift-"+" fills as many as fit (up to a stack per slot).
  4. With an ingredient missing: the "+" button is red, and hovering lists the missing items.
  5. With other items already in the grid: "+" moves them back to the inventory first, then fills the recipe.
  6. Take the result and check the grid is consumed normally. Also check the Foundry appears as the catalyst on the left of the Foundry category.
  Known risk: the result slot might not refresh after JEI fills the grid; `FoundryMenu.slotsChanged` should update it.
