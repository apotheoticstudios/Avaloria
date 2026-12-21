# boss-credit-teammates

Credit teammates for every boss kill. Most progression is recorded only for the player who lands the killing blow, and quest kill tasks only for that player's team, so players who helped fall behind. Needs [boss-progression-port-to-core](boss-progression-port-to-core.md) first.

- **Feature:** `boss-credit` (new; create `docs/features/boss-credit.md`)
- **Added:** 2026-11-29
- **Progress:** 6/7 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-11-29. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Who gets credit | Every player who damaged that boss, the same rule as for the Blot and Ignathos. |
| Logic location | The core mod takes over damage tracking, credit and ambush progression. Moving all of `boss_filter.js` and `beast_summoning.js` into the core mod is a separate todo, [boss-progression-port-to-core](boss-progression-port-to-core.md), which includes the ambush stage list as a datapack. |
| Order | The port lands first. This todo then changes credit in the core mod only. |
| Which kills count | Every boss progression looks at: ambush bosses, Luminous beasts and bosses that unlock something else. The list is in a datapack in `datapacks/avaloria_core/`. |
| Storage | A hidden advancement per listed boss (`avaloria:beat_<boss>`; the Blot keeps `theinkarena:blot_defeated`). Players who died or disconnected before the boss died still get it, from a pending list if offline. |
| What counts as damage | Any damage from the player, their projectiles and summons, tamed pets or dragon mounts. This also earns `theinkarena:blot_defeated`. |
| No damager | A summoned Luminous beast that dies without any player damaging it credits its summoner. |
| Old records | Converted to advancements by [boss-progression-port-to-core](boss-progression-port-to-core.md), except Ignathos, as decided in [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md). This todo has nothing to import. |
| Quest book | Boss kill tasks become advancement tasks for the credit advancements, so every damager's quest team completes them. Every boss with a quest kill task is on the boss list. |

## Steps

- [x] List every place that credits one player for a boss kill and record it in the feature doc ([Credit sites](../features/boss-credit.md#credit-sites)).
- [x] Core mod: track every player who damages a listed boss, counting projectiles, summons, pets and mounts, and, when it dies, grant its hidden advancement, holding it in a pending list for offline players. Add the boss list datapack, reusing the advancement files the port created. Also grant `theinkarena:blot_defeated` for pet and mount damage, and credit the summoner when a summoned beast had no damager.
- [x] After [boss-progression-port-to-core](boss-progression-port-to-core.md), use the credit for ambush prerequisites and Luminous beast unlocks in the core mod, and switch the quest book's boss kill tasks to advancement tasks.
  - Ambushes and Luminous unlocks needed no change: `AmbushManager.check` and `SpawnFilter.variantUnlocked` read the kill record advancements (`KillRecords.hasAdvancement`/`hasKilled`) that `BossCredit` grants.
  - Added the 10 missing `beat_*` files and converted all 33 boss kill tasks (same task IDs); the prologue zombies stay a kill task.
- [x] Use the same system for the unlocks in other todos that have landed: [Ink Arena](ftb-quests-group-ink-arena.md) (Stellar Hollow lock on `beat_ignathos`, Blot via `direct_awards`). [True Azazel](ftb-quests-azazel-true-form.md) hasn't landed; its Decisions already say to credit through `BossCredit`, so that work is its own. The Nether gate has since landed on the kill records ([nether-gate](../features/nether-gate.md)).
- [x] Headless smoke test, and an existing world: quest progress made before the kill-task conversion survives it (see [boss-credit](../features/boss-credit.md#changes)).
- [ ] Test with two players: killer and helper (on one quest team and on two), a teammate who didn't fight, damage through a pet or mount in a real fight, a player who dies or disconnects mid-fight. Needs two real players in game.
- [x] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `datapacks/avaloria_core/`
- `config/ftbquests/quests/chapters/`
- `datapacks/avaloria_core/data/avaloria/advancements/beat_*.json`
- `docs/features/boss-credit.md`

## Notes

- 2026-11-29: `boss_filter.js` records `grid_prereq_killed_<uuid>_<entity>` only for the player who lands the kill. For example, only the Guzzler's killer unlocks Skyvern.
- 2026-11-29: `beast_summoning.js` records `beasts_killed` for the killing player, or for the summoner when the killer isn't a player. `isLuminousUnlocked` allows a natural spawn if any nearby player has the record.
- 2026-11-29: FTB Quests kill tasks already count for the whole quest team, so the quest book can show progress that the ambush system doesn't.
- 2026-11-29: Related plans use different rules: Ink Arena credits everyone who damaged the boss, True Azazel proposes nearby players, and the Nether gate proposes the whole team. Settle them together.
- 2026-11-29: Found by reading the scripts; not tested in game.
- 2026-11-29: Who gets credit: chose everyone who damaged the boss over the killer's FTB team (progress without fighting, outside helpers get nothing) and fighters plus their teams (one hit unlocks a whole team).
- 2026-11-29: Logic location: chose moving ambush progression into the core mod over a core mod tracker read by the scripts (progression split in two) and extending each script (new logic in scripts). A bigger job, but all progression ends up in one place.
- 2026-11-29: Port scope: chose moving both scripts over porting only the progression logic (selection and spawning would be split) and only `boss_filter.js`. The port is its own todo.
- 2026-11-29: Order: chose porting first over crediting first through a temporary link to the scripts, and doing both together (one large change that's harder to debug).
- 2026-11-29: Which kills count: chose every boss progression looks at over ambush prerequisites only (leaves beast unlocks and ambush preference on the old rule) and every boss in the pack.
- 2026-11-29: Storage: chose a hidden advancement per boss over a core mod world data table (needs its own commands) and data on each player (hard to read offline). It matches `avaloria:beat_ignathos` and can be fixed with `/advancement`.
- 2026-11-29: Advancement tasks complete once their quest is available if the player already holds the advancement, so a boss beaten early should count later. Not tested; check it against [ftb-quests-miniboss-counts](ftb-quests-miniboss-counts.md) and [boss-guidance-title-popups](boss-guidance-title-popups.md).
- 2026-11-29: The port now stores kills as advancements and converts old records, so those parts moved to [boss-progression-port-to-core](boss-progression-port-to-core.md).
- 2026-12-20: Step 2 done ahead of step 1, in [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md), so Ignathos credit needs no special code. `BossCredit` and `PendingCredit` in `bossprogression/`, `boss_credit.json` in `datapacks/avaloria_core/data/avaloria/`; tested headless ([boss-credit](../features/boss-credit.md#changes)). Left for the next agent: step 1 (list credit sites), the missing `beat_*` files and the kill-task conversion (step 3), steps 4–6.
- 2026-12-20: Inferred: the tracked boss list is every entity type with a kill record advancement plus the `direct_awards` keys, so adding a `beat_*` file tracks a boss (mirrors `KillRecords`'s advancement index in `bossprogression/KillRecords.java`).
- 2026-12-20: Inferred: damagers are stored on the boss as ForgeData `AvaloriaDamagers` (int-array UUIDs), so they survive unloads (mirrors the ForgeData keys `IsBeastSummon`/`SummonerUUID` in `KillRecords`).
- 2026-12-20: Inferred: resolver chain, max 4 steps: player (not a `FakePlayer`), `OwnableEntity` owner (UUID if the owner is offline), player controlling a mount, `TraceableEntity` owner (mirrors the research brief's damage-path findings).
- 2026-12-20: Inferred: credited set = damagers + the resolved killer + the resolved `getKillCredit()`; only if that is empty does a beast pit summon credit its `SummonerUUID`, online or not (mirrors `beast_summoning.js`'s summoner fallback, now in `KillRecords.creditedPlayer`, removed).
- 2026-12-20: Inferred: the Blot keeps `theinkarena:blot_defeated` through a `direct_awards` map in `data/avaloria/boss_credit.json` (`{"theinkarena:blot": ["theinkarena:blot_defeated"]}`), granting every remaining criterion (mirrors the single-file loaders in `bossprogression/data/BossData.java`).
- 2026-12-20: Inferred: pending credit is overworld `SavedData` `avaloria_boss_credit` (UUID → entity types), applied on `PlayerLoggedInEvent` with the current `beat_*` files and `direct_awards` (mirrors `KubeJsRecordMigration.onPlayerLoggedIn`).
- 2026-12-20: Inferred: a tamed boss (an `OwnableEntity` with an owner) records no damage and credits nobody, not even its killer.
- 2026-12-20: Inferred: `BossCredit.creditDamagers(LivingEntity)` is public, for bosses removed without a death event (True Azazel).
- 2026-12-20: `saintsdragons:ignivorus` and `bbv:the_ender_dragon` both fire `LivingDeathEvent` (killed headlessly with `/damage ... by Developer`), so their epilogue quests use advancement tasks too.
- 2026-12-20: Inferred: converted task titles are "Defeat <name>", with "the" for creature names (the Guzzler, the Coral Sea Viper, the Scarlant Queen) and without for proper names (Skyvern, Volitans, Ignathos, Pyre, Terrorflora); the Ink Titan keeps "Fell the TITAN" and the Ender Dragon reads "Slay the Ender Dragon" (mirrors the Blot task's "Defeat the Blot" in `act_1.snbt` and the epilogue quest titles).
- 2026-12-20: Inferred: task icons are the boss's spawn egg (`<entity>_spawn_egg`; the Ink Titan's is `theinkarena:natural_ink_titan_spawn_egg`) (mirrors the Azazel quest's `icon: "netherman:azazel_spawn_egg"` in `act_v.snbt`).
- 2026-12-20: Advancement tasks complete when their quest becomes available if the player already holds the advancement: tested headless (Pyre quest completed the moment its dependency did). This answers the 2026-11-29 note for [ftb-quests-miniboss-counts](ftb-quests-miniboss-counts.md) and [boss-guidance-title-popups](boss-guidance-title-popups.md).
- 2026-12-20: Azazel's quest task `netherman:kill_azazel` is granted for picking up the `netherman:manipulator_stick`, not for the kill, so it goes to whoever takes a staff. Left as is (listed in the feature doc's credit sites).
