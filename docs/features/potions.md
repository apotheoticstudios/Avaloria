# potions

Potions are crafted, not brewed. A KubeJS script generates the recipes for every effect in `POTION_CONFIG`: raw potions at a crafting table, upgrades at a smithing table, splash and lingering conversions in a blast furnace and smoker, and fermenting at a crafting table. Only fermented potions can be drunk or thrown.

## Files

- `kubejs/server_scripts/potions.js` — `POTION_CONFIG`, recipe generation, the raw-potion use block, the ferment ingredient action, offhand growth, the brewing stand block
- `kubejs/startup_scripts/potion_stacking.js` — makes potions stack to 16
- `kubejs/POTION_RECIPES.txt` — reference list of every recipe (keep in step with the script)
- `datapacks/avaloria_core/data/avaloria/tags/items/potion_ferments.json` — `avaloria:potion_ferments` (Nether Wart, Brown Mushroom)
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/compat/jei/PotionInfoJei.java` — JEI information pages ([jei-compat](jei-compat.md) module)
- `mod-src/avaloria/src/main/resources/assets/avaloria/lang/en_us.json` — page text, `jei.avaloria.potion.<page>.<n>`
- `config/ftbquests/quests/chapters/act_1.snbt` — optional potion quest branch under the Ink Titan ([ftb-quests](ftb-quests.md#potion-branch-act-i))

## How it works

### Recipe pipeline

For each effect in `POTION_CONFIG` (32 effects), `ServerEvents.recipes` adds:

1. **Raw Tier I** (shaped): 6 water bottles (`W`), the effect catalyst `tier` (`C`, top middle) and the tuning item `tuning` (`T`, bottom middle) → 6 raw potions.
2. **Splash / lingering** (blasting / smoking, 100 ticks, 0.1 xp): raw potion → raw splash, raw splash → raw lingering, per tier.
3. **Upgrades** (smithing, per item type): 2 identical raw Tier I + `minecraft:gold_ingot` → Strong (Tier II); 2 identical raw Strong + `minecraft:diamond` → Mighty (Tier III). The template and addition are the same raw potion, matched with `strongNBT()`.
4. **Ferment** (shapeless crafting, per item type and tier, 288 recipes, ids `avaloria:potions/ferment/<item>/<effect ns>/<effect path>/<tier>`): a stack of one raw potion (1–16) + 1 item from `#avaloria:potion_ferments` → the whole stack fermented.

Brewing stands can't be crafted (`event.remove({ output: 'minecraft:brewing_stand' })`) and right-clicking one is cancelled.

### Whole-stack fermenting

Crafting normally consumes one item per slot. The ferment recipe uses two KubeJS hooks:

- `modifyResult` sets the result count to the size of the raw potion stack in the grid (`grid.find(rawPotion)`).
- `customIngredientAction(type, 'avaloria:ferment_whole_stack')` runs on the potion slot when the result is taken. Vanilla `ResultSlot.onTake` and FastWorkbench's `CraftResultSlotExt.onTake` call `getRemainingItems` (which runs the action) before `removeItem(slot, 1)`; the action shrinks the live slot stack to 1, so that removal empties it, and returns no remainder. The ferment item slot loses only 1 as usual.

The action is registered with `Ingredient.registerCustomIngredientAction` **inside** `ServerEvents.recipes`: KubeJS runs the server scripts, then clears its action map, then posts the recipe event, so a top-level registration would be wiped on every load.

A fermented potion doesn't match any ferment recipe (the raw ingredient is `strongNBT`), and upgrades and conversions accept only raw potions, so fermenting locks the potion.

### JEI information pages

`PotionInfoJei` (a module of the core mod's JEI plugin) adds JEI info pages. JEI tells potions apart by their effect list (`PotionSubtypeInterpreter`: potion name plus each `MobEffectInstance`, duration and amplifier included), so each raw tier, fermented tier and item type is its own JEI ingredient and plain `new ItemStack(Items.POTION)` would match none. The module therefore reads the outputs of every crafting, smithing, blasting and smoking recipe from the client recipe manager, keeps the ones with `CustomPotionEffectStrId` (deduplicated by item and NBT), and attaches:

| Page | Stacks |
| --- | --- |
| RAW | raw Tier I `minecraft:potion` |
| UPGRADE | raw Tier II and III |
| SPLASH / LINGERING | raw splash / lingering potions |
| FERMENT | fermented potions (only this page) and the items in `#avaloria:potion_ferments` |

Each page is a list of `Component.translatable("jei.avaloria.potion.<page>.<n>")`, one per paragraph. It logs `[Potions] JEI: info pages on <n> potion stacks (...)`. A fermented potion whose duration grew in the offhand has a different JEI key and shows no page.

### Quests

An optional Act I branch after the Ink Titan walks through raw potions, splash and lingering, upgrades and fermenting, with the crafting layouts. Details and IDs in [ftb-quests](ftb-quests.md#potion-branch-act-i).

### NBT keys

Every pack potion carries:

| Key | Meaning |
| --- | --- |
| `CustomPotionEffectStrId` | Effect id, e.g. `minecraft:speed`. Marks a pack potion. |
| `PotionTier` | 1, 2 or 3. |
| `CustomPotionEffects`, `CustomPotionColor`, `display` | Vanilla effect list (raw: 20-tick placeholder), colour, name and lore. |
| `IsFermenting` | Set on fermented potions. `1b` (byte) from 2026-12-20; older ones hold another numeric type. The script only tests truthiness; the Act I ferment quest matches `{IsFermenting:1b}`. |
| `IsInstantPotion` | 1 for Healing, Saturation and Harming. |
| `OffhandTicks` | Ticks held in the offhand, 0–6000 (see Offhand growth). |
| `BaseDuration`, `CurrentDuration` | Ticks: `baseDuration` × 20 × tier multiplier (1, 1.333, 2); current = stored duration after offhand growth. |

### Offhand growth

`PlayerEvents.tick` calls `growOffhandPotion(player, 20)` once a second. If the offhand holds a fermented, non-instant pack potion, its `OffhandTicks` rises by 20, capped at `OFFHAND_GROWTH_TICKS`, and `applyOffhandGrowth` rewrites `CurrentDuration`, `CustomPotionEffects` (what vanilla applies on drinking or throwing) and the lore to `BaseDuration × min(2, 1 + OffhandTicks / 6000)`. Once a stack is at the cap it isn't rewritten again (no re-equip bob). Holding a potion gives no effect.

Progress is stored per stack, so swapping potions can't carry growth over and a grown potion keeps its growth. Stacks grown before the cap (up to ×13, from the old per-player timer) are clamped to ×2: when held, or on right-click (`ItemEvents.rightClicked` runs before `Item.use`). The old per-player key `potionOffhandTicks` in persistent data is removed on the next tick.

Numbers written from JS land as doubles (`PotionTier:1.0d`); vanilla reads them with `getInt`, and the script reads them with `nbtNum`.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `POTION_CONFIG.<effect>.tier` / `.tuning` | `kubejs/server_scripts/potions.js` | per effect | Raw recipe catalyst and tuning item |
| `POTION_CONFIG.<effect>.baseDuration` | `kubejs/server_scripts/potions.js` | 180 s | Tier I duration in seconds |
| `OFFHAND_GROWTH_TICKS` | `kubejs/server_scripts/potions.js` | 6000 | Offhand ticks to reach the cap |
| `OFFHAND_MAX_MULTIPLIER` | `kubejs/server_scripts/potions.js` | 2.0 | Duration cap as a multiple of `BaseDuration` |
| `avaloria:potion_ferments` | `datapacks/avaloria_core/data/avaloria/tags/items/potion_ferments.json` | wart, brown mushroom | Items that ferment a stack |

## Changes

- 2026-12-20 — Cheaper potions ([potions-cheaper](../todo/potions-cheaper.md)): Strong takes a gold ingot (was a diamond), Mighty a diamond (was netherite scrap), and the Paralysis, Harming, Decay and Creeping Shadow catalysts are diamonds (were netherite scrap). Fermenting moved from the smithing table (2 wart per potion) to a shapeless crafting recipe: a stack + 1 Nether Wart or Brown Mushroom ferments the whole stack. Fermented potions now store `IsFermenting:1b`. Tested headless (`./run-pack.sh --headless --world "New World" --keep-running`, joined after 86 s): `Loaded 9/9 KubeJS server scripts ... with 0 errors`, `Added 936 recipes, removed 224 recipes ... 0 failed recipes`; `/recipe give Developer avaloria:potions/ferment/splash_potion/minecraft/speed/2` unlocked it. A temporary probe command drove `avaloria:potions/ferment/potion/minecraft/speed/1` on a `TransientCraftingContainer` (16 raw Speed + 5 brown mushroom): `matches=true`, result `16x` with `IsFermenting:1b` (tag type 1), `getRemainingItems` empty, after the per-slot `removeItem` the potion slot was empty and the mushroom stack 4; a stack of 5 gave 5; a fermented potion + mushroom didn't match. Crafting through the GUI is not tested.

- 2026-12-20 — Offhand: holding a fermented potion no longer gives its effect (it did, for splash and lingering potions too), and growth stops at ×2 after 5 minutes (it was uncapped, ×13 after an hour). Progress moved from a per-player timer to `OffhandTicks` on each stack; over-grown stacks are clamped when held or used. The tick body is `growOffhandPotion` so it can be driven directly. Tested headless: the hidden client doesn't tick the player (`player.age` stayed 1, so `PlayerEvents.tick` never fires there); a temporary probe command called `growOffhandPotion` on a fermented Speed potion in the offhand: 1 step → `OffhandTicks` 20, duration 3612; 401 steps → 6000 and 7200 (lore 6:00), no active effects; a stack set to 13× was clamped to 7200. In-game holding is not tested.
- 2026-12-20 — JEI information pages for raw, upgrade, splash, lingering and ferment (`PotionInfoJei`). `./gradlew build` (JDK 17) passed. Tested headless (`./run-pack.sh --headless --world "New World" --keep-running`, joined after 76 s): `avaloria:jei: 3 module(s): [FoundryTransfer, ScrappingJei, PotionInfoJei]` and `[Potions] JEI: info pages on 576 potion stacks ([RAW=32, UPGRADE=192, SPLASH=96, LINGERING=96, FERMENT=290])`, no errors from the module. The pages themselves were not looked at (needs a visible client).
- 2026-12-20 — Quests: the Act II quest `431C8B0D36ED21B0` (wart and water bottles, offhand text) became an optional four-quest Act I branch after the Ink Titan; the Fermentation task matches `{IsFermenting:1b}`, verified headless (see [ftb-quests](ftb-quests.md) Changes).
- 2026-12-21: In-game test passed (checked by the user): each potion stage crafts, whole stacks ferment in the crafting table and the 2×2 grid, offhand growth stops at ×2, and the Act I potion branch quests complete. Closed the todo `docs/todo/potions-cheaper.md`.

## Gotchas

- clientcrafting assembles the 2×2 inventory grid result on the client, where the `modifyResult` callback doesn't run, so the grid may briefly show ×1 while the server gives ×N (display only). FastWorkbench sends the server's result for the crafting table.
- Other containers that call `getRemainingItems` (autocrafters) also run the action; the cost stays one ferment item per stack.
- Potions fermented before 2026-12-20 may not stack with new ones (`IsFermenting` type differs).
