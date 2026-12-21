# villager-qol

Villager quality of life. The Trade Cycling mod rerolls the offers of a villager nobody has traded with. The core mod adds villager pickup (sneak + right-click with an empty hand gives an `avaloria:villager` item, right-click a block to set it down), and keeps zombie villagers that were converted from villagers or placed by structures from despawning.

## Files

- `mods/trade-cycling-forge-1.20.1-1.0.7.jar`: Trade Cycling 1.20.1-1.0.7 (Max Henkel, CurseForge project 570431, "All rights reserved"; fetched from the CurseForge CDN via `mods.json`, see [fetch](fetch.md)).
- `config/trade_cycling-client.toml`: Trade Cycling's only config (client): `cycle_trades_button_location`, left at `TOP_LEFT`.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/villagerqol/VillagerQol.java`: registers `avaloria:villager` and the listeners (called from `Avaloria`'s constructor).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/villagerqol/VillagerPickup.java`: the sneak + right-click handler and `pickUp`.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/villagerqol/VillagerItem.java`: the `avaloria:villager` item: placing, tooltip, never despawns.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/villagerqol/VillagerQolClient.java`: item tint (client only).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/villagerqol/ZombieVillagerPersistence.java`: persistent converted and structure zombie villagers.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/Avaloria.java`: calls `VillagerQol.register`.
- `mod-src/avaloria/src/main/resources/assets/avaloria/models/item/villager.json`: item model (vanilla spawn egg template).
- `mod-src/avaloria/src/main/resources/assets/avaloria/lang/en_us.json`: item name, tooltip and action bar strings (`*.avaloria.villager*`).
- `config/ftbquests/quests/chapters/prologue.snbt`: optional "Villager Tips" quest `45469CEF0B157972` (checkmark task `3CEDE21789C291B7`), after "Set up a quick base!" (`5FADC4BCE1607375`), at x 0, y -4.
- `mods/avaloria-1.0.0.jar`: built jar.

## How it works

### Trade rerolling (Trade Cycling)

Trade Cycling adds an arrow button to the trade screen (and the key `key.trade_cycling.cycle_trades`, default `C`, which works only while a trade screen is open). It sends `trade_cycling:cycle_trades`; the server clears the villager's offers (`setOffers(null)`, regenerated from its current profession on the next `getOffers()`) and resends them. The client enables the button only for a villager with a profession, `Xp` 0 (never traded) and no offer selected. Wandering traders can't be cycled (not a `Villager`). No server config, data or items. Armorers can't appear ([scrapping](scrapping.md#no-armorers)), and cycling can't create armorer trades.

### Pickup and placing (`VillagerPickup`, `VillagerItem`)

**Pickup.** `PlayerInteractEvent.EntityInteract`, both sides, main hand only: sneaking (`isSecondaryUseActive`), empty main hand, not spectator, target of type exactly `minecraft:villager`, adult. Both sides cancel (so the trade screen doesn't open); the server runs `pickUp`:

- refuses in adventure mode (`mayBuild`), and refuses a dead, trading or sleeping villager with the action bar message `message.avaloria.villager.busy`;
- releases and erases its `home`, `job_site`, `potential_job_site` and `meeting_point` memories (`releasePoi` frees the bed and workstation for other villagers; erasing stops the saved `Brain` from bringing them back);
- dismounts it, ejects passengers, drops its leash;
- saves it with `saveWithoutId`, removes `UUID`, `Pos`, `Motion`, `Rotation`, `Passengers`, `Leash`, `FallDistance`, `OnGround`, puts the rest under item NBT `Villager` in the player's main hand, and discards the entity. Logs `[VillagerQoL] <player> picked up villager <uuid> at <pos>`.

Everything else survives unchanged: `VillagerData` (type, profession, level), `Offers` (uses, demand), `Gossips` (cure discounts are `major_positive`/`minor_positive` gossips about the curing player), `Xp`, restock data, `Inventory`, `Health`, effects, `CustomName`, `ForgeData`/`ForgeCaps`. Nothing is regenerated, so moving a villager can't reroll or reset it, and since `Xp` stays above 0 Trade Cycling still refuses traded villagers. Prices are recomputed from the kept gossips when trading opens, as for any villager.

**Placing.** `useOn` on a block (server side, `VillagerItem.place`): the villager goes into the clicked block if it has no collision shape (grass), else next to the clicked face (like spawn eggs). It is created fresh (new random UUID), loaded from the NBT, faces the player, and is refused with `message.avaloria.villager.blocked` if it would collide. Then `addFreshEntity`, the `entity_place` game event, a `villager.yes` sound, and the stack shrinks (also in creative). An item without `Villager` NBT (from `/give` or JEI) does nothing; its tooltip says "Empty".

**The item.** `avaloria:villager`, stacks to 1, fire-resistant, `getEntityLifespan` = `Integer.MAX_VALUE` (never despawns when dropped). Not in a creative tab and no JEI entry. Model `minecraft:item/template_spawn_egg`, tinted with the villager spawn egg colours by `VillagerQolClient`. Tooltip: custom name (if any), then "<profession> · <level>" (`tooltip.avaloria.villager.profession` from vanilla `entity.minecraft.villager.<profession>` and `merchant.level.<n>` keys), then the "Right-click a block" hint.

### Persistent zombie villagers (`ZombieVillagerPersistence`)

Vanilla 1.20.1: `ZombieVillager.removeWhenFarAway` is false for converting ones and ones with `Xp` > 0, so converted traded villagers already stay; converted never-traded ones despawn. The vanilla abandoned village templates (`village/*/zombie/villagers/*.nbt`) carry `PersistenceRequired: 1b`. But **letmedespawn 1.5.0 resets the flag**: its mixin at the end of `Mob.setItemSlotAndDropWhenKilled` (item pickup) sets `persistenceRequired` to false for any unnamed mob not in `config/letmedespawn.json`'s `mobNames`. So a zombie villager that picks up an item becomes despawnable.

The rule: a zombie villager persists if it carries `ForgeData.AvaloriaKeep: 1b`, or its Forge spawn type (`Mob.getSpawnType()`, saved as NBT `forge:spawn_type`) is `CONVERSION` or `STRUCTURE`. `STRUCTURE` covers every structure template that finalizes its entities: vanilla abandoned villages, modded villages and ruins. Natural, spawner, reinforcement and summoned zombie villagers (no or other spawn types) still despawn.

- `LivingConversionEvent.Post` (villager → zombie villager, e.g. vanilla `Zombie.killedEntity` on Normal/Hard): sets `AvaloriaKeep` and `PersistenceRequired`.
- `EntityJoinLevelEvent` (server): marks structure-placed ones when they load from the proto-chunk, and existing ones with those spawn types.
- `MobSpawnEvent.AllowDespawn`: Forge fires it from `Mob.checkDespawn` only while the mob isn't persistent, which is exactly after letmedespawn's reset. For a matching zombie villager it returns `DENY` and sets `PersistenceRequired` again.

Curing still works: `convertTo(VILLAGER)` copies `PersistenceRequired` to the villager, which is harmless. Persistent mobs don't count toward the monster mob cap.

## Config / tunables

None. Trade Cycling's client config is at its default.

## Changes

- 2026-12-20: Optional "Villager Tips" quest in the prologue explains pickup, rerolling and zombie villager persistence (todo step 5). The todo `villager-qol-trading-and-transport` is closed. Tested headless (`New World`, joined after 37 s): the chapter loaded; `/ftbquests reload` re-saved every chapter file (only formatting changes, reverted) and replaced the planned task ID `9CFCD3E6CA46B698` with `3CEDE21789C291B7`, because FTB Quests IDs must be positive longs (first hex digit 0–7). Not tested: completing the quest in game.
- 2026-12-20: Core mod `villagerqol/`: villager pickup and placing (`avaloria:villager`), persistent converted and structure zombie villagers (todo steps 3–4). Tested headless (`./run-pack.sh --headless --world "New World" --keep-running` and `--send`, joined after 37–75 s; `avaloria loaded`; 1018 ERROR lines, the same as with Trade Cycling alone, none from this change). A temporary probe command (removed before committing; the hidden client can't right-click) tested: the real `EntityInteract` handler on a sneaking Developer with an empty hand and a librarian "Bob" (level 3, `Xp:50`, one offer with `uses:3, demand:4`, a `major_positive` gossip) was cancelled, and the main hand held `avaloria:villager` with that data and no `UUID`/`Pos`/`Motion`, the villager gone; tooltip lines "Bob", "Librarian · Journeyman", "Right-click a block to set it down"; `place` on a free block returned `CONSUME`, emptied the hand, and the new villager had the same `VillagerData`, `Xp`, `Offers`, `Gossips` and name with a different UUID and empty `Brain.memories`; placing into a wall returned `FAIL` and kept the item; a `/give`n empty item returned `FAIL`, tooltip "Empty"; a baby villager was not cancelled (`PASS`); a villager with a trading player was refused. Zombie villagers, on Hard with forceloaded chunks: `Zombie.killedEntity` on a villager gave a zombie villager with `ForgeData.AvaloriaKeep:1b`, `PersistenceRequired:1b`, `forge:spawn_type:"CONVERSION"`, `Xp:0`; calling `setItemSlotAndDropWhenKilled` with a stick (letmedespawn's hook) left `PersistenceRequired` false, and by the next command a server tick's `checkDespawn` had set it back to 1b (`AllowDespawn` DENY); `/place jigsaw minecraft:village/plains/zombie/villagers minecraft:bottom 1` placed a zombie villager with spawn type `STRUCTURE` and `AvaloriaKeep:1b`; `canEntityDespawn` gave `DENY` for `STRUCTURE`/`CONVERSION` ones and `DEFAULT` for a `/summon`ed one (spawn type null). After quitting and relaunching, the marks and spawn types were still there. Not tested headlessly (needs a player in game): the Trade Cycling button and key, real right-clicks, walking far away and returning, curing, the item in lava or left on the ground.
- 2026-12-20: Created (todo `villager-qol-trading-and-transport`, steps 1–2). Trade Cycling 1.20.1-1.0.7 added to `mods.json` (in the `fetch:` commit with The Config of Alexandria) and its client config tracked; nothing to configure, no recipes or items to hide. Tested headless (`./run-pack.sh --headless --world "New World"`, joined after 75 s): `Successfully loaded Mixin Connector [de.maxhenkel.tradecycling.MixinConnector]`, `trade_cycling 1.20.1-1.0.7` listed, no `trade_cycling` errors. ERROR lines rose from 764 to 1018: the extra ~253 are `Cannot read field "f_46443_"` from `functionalarmortrim`'s `TrimEffects.attributes`, called by The Config of Alexandria's `AttributeDefaults` at server start, not from Trade Cycling. The button and key are not tested (need a player in game).

## Gotchas

- `/ftbquests reload` re-saves every chapter file. Revert unrelated rewrites before committing.
- Sneak + right-click on an adult villager with an empty hand no longer opens trades (vanilla didn't check sneaking).
- A villager with a profession but `Xp` 0 can lose its profession if it finds no workstation after being placed (vanilla `ResetProfession`, same as breaking its workstation), and its offers then reroll. That's the never-traded case Trade Cycling already lets you reroll.
- `specialPrice` on offers is transient in vanilla (reset when trading stops), so it is not meaningful in the item NBT.
- The item is the villager: losing it (void, cactus, explosions, `/clear`) loses the villager. Creative pick-block copies it (and so the villager); placed copies get fresh UUIDs. It is not a spawn egg: no dispenser behaviour.
- Peaceful difficulty still removes all zombie villagers (vanilla `shouldDespawnInPeaceful`).
- Zombie villagers from before Forge saved `forge:spawn_type`, or placed by mods without `finalizeSpawn`, have no spawn type: they keep their template `PersistenceRequired` until letmedespawn resets it.
- Trade Cycling's key `C` shows a conflict in Controls with three other mods' keys (toolbar, Sophisticated Backpacks, Monster Expansion); they never fire together, because Trade Cycling's only works in the trade screen.
- Trade Cycling's server check is weaker than its client's: it refuses only when the villager has `Xp` > 0 **and** an offer is selected. A modified client could reroll a traded villager. Vanilla clients can't.
