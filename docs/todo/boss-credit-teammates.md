# boss-credit-teammates

Credit teammates for every boss kill. Most progression is recorded only for the player who lands the killing blow, and quest kill tasks only for that player's team, so players who helped fall behind. Needs [boss-progression-port-to-core](boss-progression-port-to-core.md) first.

- **Feature:** `boss-credit` (new; create `docs/features/boss-credit.md`)
- **Added:** 2026-11-29
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-11-29. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Who gets credit | Every player who damaged that boss, the same rule as for the Blot and Ignathos. |
| Logic location | The core mod takes over damage tracking, credit and ambush progression. Moving all of `boss_filter.js` and `beast_summoning.js` into the core mod is a separate todo, [boss-progression-port-to-core](boss-progression-port-to-core.md), which includes the ambush stage list as a datapack. |
| Order | The port lands first. This todo then changes credit in the core mod only. |
| Which kills count | Every boss progression looks at: ambush bosses, Luminous beasts and bosses that unlock something else. The list is in a datapack in `config/paxi/datapacks/avaloria_core/`. |
| Storage | A hidden advancement per listed boss (`avaloria:beat_<boss>`; the Blot keeps `theinkarena:blot_defeated`). Players who died or disconnected before the boss died still get it, from a pending list if offline. |
| What counts as damage | Any damage from the player, their projectiles and summons, tamed pets or dragon mounts. This also earns `theinkarena:blot_defeated`. |
| No damager | A summoned Luminous beast that dies without any player damaging it credits its summoner. |
| Old records | Converted to advancements by [boss-progression-port-to-core](boss-progression-port-to-core.md), except Ignathos, as decided in [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md). This todo has nothing to import. |
| Quest book | Boss kill tasks become advancement tasks for the credit advancements, so every damager's quest team completes them. Every boss with a quest kill task is on the boss list. |

## Steps

- [ ] List every place that credits one player for a boss kill and record it in the feature doc.
- [ ] Core mod: track every player who damages a listed boss, counting projectiles, summons, pets and mounts, and, when it dies, grant its hidden advancement, holding it in a pending list for offline players. Add the boss list datapack, reusing the advancement files the port created. Also grant `theinkarena:blot_defeated` for pet and mount damage, and credit the summoner when a summoned beast had no damager.
- [ ] After [boss-progression-port-to-core](boss-progression-port-to-core.md), use the credit for ambush prerequisites and Luminous beast unlocks in the core mod, and switch the quest book's boss kill tasks to advancement tasks.
- [ ] Use the same system for the unlocks in other todos that have landed: [Ink Arena](ftb-quests-group-ink-arena.md), [True Azazel](ftb-quests-azazel-true-form.md) and the [Nether gate](nether-gate-progression.md).
- [ ] Test with two players: killer and helper (on one quest team and on two), a teammate who didn't fight, damage through a pet or mount, a player who dies or disconnects mid-fight, and an existing world. Headless smoke test.
- [ ] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `config/paxi/datapacks/avaloria_core/`
- `config/ftbquests/quests/chapters/`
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
