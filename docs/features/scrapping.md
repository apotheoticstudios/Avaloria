# scrapping

Armor scrapping in the core mod: armor plus its tier's hammer in a crafting grid gives an `avaloria:scrap_bundle` holding up to 75% of the armor's material cost, scaled by its durability left. It is always worth less than crafting the armor. The core mod also removes armorer villagers, so traded armor can't be scrapped at a profit.

## Files

- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/scrapping/Scrapping.java`: registers the item `avaloria:scrap_bundle`, the recipe serializer `avaloria:scrapping` and the feature's listeners (called from `Avaloria`'s constructor).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/scrapping/ScrappingRecipe.java`: the special crafting recipe and its JSON/network serializer: matching, the return, hammer wear.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/scrapping/ScrapCosts.java`: material costs from the loaded crafting and Foundry recipes, and the break-even check.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/scrapping/ScrapBundleItem.java`: the bundle: tooltip and unpacking.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/scrapping/ScrapWarnings.java`: recomputes costs on server start and `/reload`, tells operators about armor with several recipes.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/scrapping/ScrapTooltips.java`: "Scrap uses left: N/M" on hammers that can't take damage.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/compat/jei/ScrappingJei.java`: JEI module, see [jei-compat](jei-compat.md).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/compat/jei/AvaloriaJeiPlugin.java`: lists `ScrappingJei` in `MODULES`.
- `mod-src/avaloria/src/main/resources/assets/avaloria/models/item/scrap_bundle.json`: bundle model (vanilla bundle texture).
- `mod-src/avaloria/src/main/resources/assets/avaloria/lang/en_us.json`: item name, tooltip and chat strings.
- `datapacks/avaloria_core/data/avaloria/recipes/scrapping.json`: the tuning (`avaloria:scrapping` recipe).
- `datapacks/avaloria_core/data/avaloria/tags/items/scrappable/`: one item tag per tier (`avaloria:scrappable/<tier>`), generated.
- `python/scrapping/generate_scrappable_tags.py`: writes those tags from `armor_sets` and `setTier` in `kubejs/server_scripts/armor.js`.
- `kubejs/server_scripts/armor.js`, `kubejs/server_scripts/armor_helper.js`: the armor recipes the costs come from, and each set's tier (see [kubejs](kubejs.md)).
- `config/ftbquests/quests/chapters/armor.snbt`: the "Avalorian Armor" quest (`2329E479C665EC92`) explains scrapping.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/scrapping/ArmorerRemoval.java`: turns armorer villagers into unemployed ones when they join a level.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/Avaloria.java`: calls `Scrapping.register`.
- `datapacks/avaloria_core/README.md`, `datapacks/avaloria_core/CHANGELOG.md`: pack notes (Scrapping section).
- `datapacks/avaloria_core/data/minecraft/tags/point_of_interest_type/acquirable_job_site.json`: removes `minecraft:armorer` from `#minecraft:acquirable_job_site`.
- `mods/avaloria-1.0.0.jar`: built jar.

## How it works

### Scrapping

**Tuning.** `datapacks/avaloria_core/data/avaloria/recipes/scrapping.json` is a recipe of type `avaloria:scrapping` (a special crafting recipe, `isSpecial`, so it is not in the recipe book). Being a recipe, it syncs to clients with the other recipes, so JEI and tooltips use the server's values. Fields: see Config below. A tier whose hammer item doesn't exist is dropped with a `[Scrapping] ... unknown item` warning.

**Costs (`ScrapCosts`).** For every item in the tier tags, the mod looks for its recipes among the loaded `minecraft:crafting` recipes and the `monsterexpansion:foundry` ones (found by registry ID, no compile dependency), skipping special recipes. Then:

- no recipe: logged (`has no crafting or foundry recipe`), not scrappable;
- several recipes: logged with their IDs, not scrappable, and operators get a chat message (after the recompute and when they join, while it lasts);
- a recipe that makes more than one: logged, not scrappable;
- otherwise each non-empty ingredient counts one of its item (shaped and Foundry recipes pad their grids with empty ingredients, which are skipped). An ingredient that lists several items uses the `tag_fallbacks` item of the tag that holds all of them; with no such fallback the item is logged and not scrappable. Comparing item lists rather than reading `Ingredient#toJson` works on clients too, where synced ingredients are item lists rather than tags.

Costs are computed on the server at `ServerStartedEvent` and after `/reload` (`OnDatapackSyncEvent` with no player), and lazily on clients (JEI, the crafting preview). Each server compute logs `[Scrapping] avaloria:scrapping: material costs for <n> of <m> scrappable items (<a> with several recipes, <b> without a recipe, <c> skipped, <d> at or above break-even)`. The **break-even check** logs `[Scrapping] break-even: <item> returns X of Y materials at full durability` for any item whose full-durability return is not below its cost; it should log nothing.

**The recipe (`ScrappingRecipe`).** Matches exactly two items: an item from a tier tag and that tier's hammer, with a non-empty return.

- Return: for each material, `cost × durability left × rate` rounded to the nearest whole number with exact halves down (`ceil(x − 0.5)`), never more than the cost. Durability left is `(max − damage) / max`, or 1 for armor that can't take damage (the stellar set). Nothing returned = no result.
- Result: `avaloria:scrap_bundle` with NBT `Source` (the scrapped item) and `Contents` (the stacks). The armor is consumed.
- Hammer wear (`getRemainingItems`): `n` materials returned cost `n` uses. A damageable hammer takes `n × max durability / uses` damage via `setDamageValue` (Unbreaking does not apply); the part below one point is kept in the hammer's NBT `avaloria:scrap_wear` and added next time. A hammer that can't take damage counts uses in NBT `avaloria:scrap_uses`. Either way, a hammer with too few uses left still gives the full return and breaks (item break sound). `uses` is the tier's `hammer_uses`, else the top-level one.

**The bundle (`ScrapBundleItem`).** Stacks to 1. Its tooltip lists the source and each material. When it ticks in a player's inventory (server side) it removes itself, gives each material (`ItemHandlerHelper.giveItemToPlayer`, dropping what doesn't fit) and plays `block.anvil.use`. A bundle with no `Contents` (e.g. from `/give`) is left alone.

**Hammer tooltip (`ScrapTooltips`).** On an item that can't take damage and is a tier hammer, `ItemTooltipEvent` adds "Scrap uses left: N/M" (lang key `tooltip.avaloria.scrap_uses_left`). If the tooltip already has a line whose plain text is "Never breaks", the uses line replaces it in place. On `foolish:meteordrive_hammer` that line is a hardcoded `Component.literal("§bNever breaks")` in Foolish's `MeteordriveItem#appendHoverText` (foolish 1.2.2), so a lang override can't change it. Other items with that line (e.g. `foolish:starsplitter_spear`) are not hammers and keep it.

**JEI (`ScrappingJei`).** Adds one display-only shapeless recipe per scrappable item to JEI's crafting category, ID `avaloria:jei/scrapping/<ns>/<path>`: the armor and its hammer giving the bundle at full durability. Logs `[Scrapping] JEI: <n> scrapping recipes`.

**What was removed.** `kubejs/startup_scripts/scrapping.js` (the `kubejs:custom_scrap_box` item and the anvil repair block, which is not ported, so anvil material repair works again), and in `armor_helper.js` `registerScrapRecipes`, its `materialCosts` bookkeeping and the `PlayerEvents.inventoryChanged` unpack listener. Unopened `kubejs:custom_scrap_box` items vanish (the world logs `Unidentified mapping ... kubejs:custom_scrap_box` once).

**Adding armor.** Add the set to `armor_sets` in `armor.js` with `setTier`, then run `python3 python/scrapping/generate_scrappable_tags.py` and commit the tags. If its recipe uses a tag, add a `tag_fallbacks` entry.

### No armorers

Two parts:

1. **No new armorers.** Unemployed villagers look for a job site among the point of interest types in `#minecraft:acquirable_job_site` (`VillagerProfession.NONE`'s `acquirableJobSite`). The datapack tag removes `minecraft:armorer` (the blast furnace POI) with Forge's `remove` list. `remove` only drops entries added by packs loaded *before* it; `avaloria_core` is placed above every mod's data by [packfinder](packfinder.md) (`/datapack list` ends with `[avaloria_compat], [avaloria_core], ...`), and no mod jar ships this tag. Blast furnaces themselves are unchanged.
2. **No existing armorers.** `ArmorerRemoval` listens to `EntityJoinLevelEvent` (server side, every join: spawned, summoned, loaded from disk, placed by a structure, cured from a zombie). For a `Villager` whose profession is `minecraft:armorer` it:
   - sets the profession to `minecraft:none` and the level to 1 (`setVillagerData`, which also drops the offers),
   - clears the offers (`setOffers(new MerchantOffers())`) and xp (`setVillagerXp(0)`),
   - erases the `job_site` and `potential_job_site` memories (not `releasePoi`, which touches the POI manager while the chunk may still be loading),
   - rebuilds the brain (`refreshBrain`). Without this the villager keeps the armorer's job behaviours, which look for blast furnaces directly and ignore the tag, and it takes the job back within a minute.
   - logs `[Scrapping] armorer <uuid> at <pos> made unemployed` (INFO).

A blast furnace an armorer had claimed stays marked as taken in the POI manager; no profession can use it anyway.

Other armor sellers stay open on purpose (see [the todo's decision](../todo/scrapping-remove-armorer-villagers.md) until it closes, then the Changes entry below): leatherworkers (leather armor), Ivy (`data/saintsdragons/ivy_trades/default.json`, iron pieces or a diamond chestplate for dragon eggs) and the Cult of Azazel netherite trader (`data/netherman/loot_tables/gameplay/trader_netherite.json`, diamond pieces). No quest, script or config in the repo refers to armorers or their trades.

## Config / tunables

All in `datapacks/avaloria_core/data/avaloria/recipes/scrapping.json`; `/reload` applies them.

| Key | Default | Effect |
| --- | --- | --- |
| `rate` | `0.75` | Share of each material's cost returned at full durability. |
| `hammer_uses` | `32` | Materials a hammer can return over its life. |
| `tag_fallbacks` | 4 entries | Tag → item returned for a tag ingredient: `minecraft:logs_that_burn` → `oak_log`, `minecraft:stone_tool_materials` → `cobblestone`, `bloomingnature:small_flower` → `dandelion`, `minecraft:saplings` → `oak_sapling`. |
| `tiers[].items` | | Item tag of the tier's armor (`avaloria:scrappable/<tier>`). |
| `tiers[].hammer` | | The tier's hammer. |
| `tiers[].hammer_uses` | absent | Optional override of `hammer_uses` for this tier. |

Tiers and hammers (max durability): leather `minecraft:wooden_axe` (59), wood `minecraft:wooden_hoe` (59), stone `minecraft:stone_pickaxe` (131), bone `opposing_force:sawblade`, iron `lowlands_clothing:blacksmith_hammer` (25), gold `minecraft:golden_hoe` (32), diamond `farmersdelight:diamond_knife` (1561), netherite `minecraft:netherite_hoe` (2031), stellar `foolish:meteordrive_hammer` (can't take damage: counted in NBT).

## Changes

- 2026-12-20: Scrapping moved from KubeJS to the core mod and made net-negative ([todo](../todo/scrapping-rebalance.md)). Headless tests with `./run-pack.sh --headless --world "New World"` (`--keep-running`/`--send`, joined after 47–102 s; 764 ERROR lines as before, plus 2 on the first load for the removed `kubejs:custom_scrap_box`): costs for 222 of 222 items, none ambiguous, none without a recipe, 0 at or above break-even (2 before the `armor.js` ID fix, see [kubejs](kubejs.md)); `/reload` recomputes; JEI shows 222 scrapping recipes and `avaloria:jei: 2 module(s): [FoundryTransfer, ScrappingJei]`. A temporary probe command (removed before committing) ran the recipe through `RecipeManager#getRecipeFor`, `assemble` and `getRemainingItems` with the player's held items: a new iron chestplate + blacksmith hammer gave 6 iron ingots (cost 8), the hammer went to 4/25 damage with 0.6875 wear stored, and the bundle unpacked itself into the inventory; a diamond chestplate at half durability gave 3 diamonds; one at 500/528 damage matched nothing; leather boots with the wrong hammer matched nothing; the meteordrive hammer counted 14, then 28 uses and broke on the third piece with the full return; tooltips read "Scrap uses left: 18/32" and "Scrapped from Stellar Chestplate", "4 × Netherite Scrap", .... Not tested: crafting through the crafting table GUI, the anvil, the operator chat message (nothing ambiguous).
- 2026-12-20: The bone chestplate (`opposing_force:bone_chestplate`) recipe drops the gem `philipsruins:broken_bone` (mod not installed, so the centre slot was an empty ingredient); the main material `opposing_force:heavy_bone` fills it (`kubejs/server_scripts/armor.js`). `generate_scrappable_tags.py` rerun: tags unchanged. The meteordrive hammer's "Never breaks" line is replaced by "Scrap uses left: N/M" (`ScrapTooltips`). Headless test (`New World`, `--keep-running`/`--send`): pass, joined after 123 s, 1017 ERROR lines (more chunk-generation noise than before, none from the change); `[Scrapping] avaloria:scrapping: material costs for 222 of 222 scrappable items (0 with several recipes, 0 without a recipe, 0 skipped, 0 at or above break-even)`, JEI 222 scrapping recipes. A temporary client command (removed before committing) printed `getTooltipLines` of the held item: the meteordrive hammer read "Meteordrive", "Scrap uses left: 32/32", then its two ability lines (27/32 with `avaloria:scrap_uses: 5`); `foolish:starsplitter_spear` still read "Never breaks".
- 2026-12-20: Armorers removed ([todo](../todo/scrapping-remove-armorer-villagers.md)): POI tag `remove` plus the join-time conversion. Headless test with `./run-pack.sh --headless --world "New World" --keep-running` and `--send` (joined after 144 s, then 114 s; 764 ERROR lines, same as before, none from `avaloria`): `/datapack list` has `[avaloria_core]` after every `mod:` pack; `/summon` of a level 3 armorer with an offer and 50 xp gives `{profession: "minecraft:none", level: 1}`, no `Offers`, `Xp` 0, and the log line. Next to a blast furnace for 2 minutes of daytime ticks, the converted villager and a fresh unemployed one both stayed unemployed with empty brain memories. A first build without `refreshBrain` failed this: the converted villager became an armorer again. Control: an unemployed villager in range of a smoker became a butcher, so job acquisition itself ran.
- 2026-12-21: In-game test passed (checked by the user): scrapping at a crafting table returns a bundle whose tooltip shows the return and which unpacks itself, hammers wear down and break, the Stellar hammer shows its scrap uses left, and anvils repair with ingots and other materials again. Closed the todo `docs/todo/scrapping-rebalance.md`.
- 2026-12-21: In-game test passed (checked by the user): no armorers appear in new villages, prebuilt structure villages or from cured zombie villagers, and the blast furnace still smelts and makes splash potions. Closed the todo `docs/todo/scrapping-remove-armorer-villagers.md`.

## Gotchas

- `foolish:meteordrive_hammer` never breaks in combat, but scrapping uses it up after `hammer_uses` materials (the user's choice, see the todo). Its "Never breaks" line is replaced by "Scrap uses left", matched by text: if Foolish rewords that line, both show.
- Hammers are ordinary tools (hoes, axes, a knife), so using one for scrapping wears it as a tool too, and vice versa. Enchantments on the scrapped armor are lost.
- In single player without cheats the host is not an operator and never sees the "several recipes" chat warning; it is in the log.
- An armor recipe with an item ID that doesn't exist becomes an empty ingredient in KubeJS and is silently skipped by the cost count (that is how the `axolotliron`/`treatedleather` typos showed up, as break-even hits). `philipsruins:broken_bone` (bone chestplate gem) was such an ID until it was dropped from the recipe.
- Only crafting and Foundry recipes count. Armor made another way (smithing, loot) is costed from its crafting or Foundry recipe, or not scrappable.

- The conversion runs on every join, so an armorer can't come back from any source, but a mod that sets a villager's profession to armorer *after* it joined (no such mod known) would keep it until the next chunk reload.
- If a mod or pack loaded above `avaloria_core` adds `minecraft:armorer` to `#minecraft:acquirable_job_site` again, new villagers can take the job; the join-time conversion then only catches them after a reload.
