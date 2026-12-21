# ftb-quests-azazel-true-form

Add The True Azazel (`netherman:azazel_human`) to the questline.

- **Feature:** `ftb-quests` (no doc yet; create `docs/features/ftb-quests.md`)
- **Added:** 2026-11-28
- **Progress:** 4/6 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-12-20. Change them here if the plan changes. Research facts for implementing: `four-todos-brief` in the orchestrator scratchpad (summarised in Notes where needed).

| Topic | Decision |
| --- | --- |
| Required or optional | Required, between the Azazel quest `1E1E6B87BFCF546F` and the Eyes of Ender quest `56685780E084C557`, as an advancement task on `avaloria:beat_azazel_human`. Every maze has its own True Azazel and mask, so beating him early also counts. |
| The cult choice | The quest text warns the player to refuse. If they join, the fight after the cult quota (same death scene) also counts. No mixin; the free armor set from joining stays. |
| Credit hook | Inferred: on `EntityLeaveLevelEvent` for `netherman:azazel_human` with removal reason `DISCARDED` and `BossState` 100 or 101, call `BossCredit.creditDamagers` (everyone who damaged him; the join path discards in state 3 and is excluded). Replaces the plan's "nearby players". Built as `DeathSceneCredit`, which reads the state from the entity's public static `BOSS_STATE` accessor by reflection instead of saving NBT, so the same hook also covers the first Azazel (`ATTACK_STATE`, not saved to NBT). |
| Lost mask or empty throne | Inferred: the quest text points to other mazes (each has a mask) and the craftable `netherman:nether_spawner` route (first Azazel's barrel has a mask), and warns that a worn mask breaks after saving the player 3 times. |
| Mask quest | The "offer the mask" quest is optional and off the main chain, so a player who beat him early (and used the mask) is not blocked. |
| Azazel quest credit | Inferred: the first Azazel quest's `netherman:kill_azazel` task (granted on picking up the manipulator staff) is reviewed here; convert it to `avaloria:beat_azazel` via `BossCredit` if that works headlessly. Result: `netherman:azazel` fires no `LivingDeathEvent` either (held at 1 health below 5 %, death scene `ATTACK_STATE` 9, then `discard()`), but the discard hook works for it headlessly, so the task became an advancement task on `avaloria:beat_azazel`. |

## Steps

- [ ] Confirm in game that every temple's maze has the throne (`maze_lpart2`), and that the mask from the first fight starts the dialogue.
- [x] Core mod: grant `avaloria:beat_azazel_human` (and `avaloria:beat_azazel`) to everyone who damaged him when his death scene ends (`DeathSceneCredit`). He fires no normal death event, so a kill task cannot count him.
- [x] Add the quest(s): find the throne, offer `netherman:azazel_trophy`, defeat him. Set dependencies.
- [x] Reword the first Azazel quest to point at the mask in the reward barrel.
- [ ] Test the fight path and the cult path in game. Fight: mask → dialogue → fight → death scene → barrel; check `[BossCredit] netherman:azazel_human died` in the log, the quest completing for every damager's team, and that a second player who hit him once is credited. Cult: join → sent home with the armor barrel, no credit; for the quota fight, `/summon netherman:azazel_human ~3 ~ ~ {BossState:110}` next to the player stands in for `QuotaManager`'s spawn; beating it credits. First Azazel: a real fight credits `beat_azazel`; handing him a weapon when he demands it (spared) credits nobody. Check the Act V column and the optional mask quest beside it in the book.
- [x] Update feature docs, feature map, docs index and CHANGELOG.md.

## Files

- `config/ftbquests/quests/chapters/act_v.snbt`
- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `docs/features/ftb-quests.md`, `docs/features/core.md`

## Notes

- 2026-11-28: Flow, from the decompiled `cultofazazelforge-1.1.4.12.jar`:
  - The first Azazel is summoned by building the altar around `netherman:nether_spawner`. His barrel holds `netherman:manipulator_stick`, `netherman:azazel_trophy` (the mask) and a `netherman:nether_spawner`.
  - The True Azazel sits headless on a throne in the maze. Using the mask on him starts the dialogue, then a choice: join or fight.
  - At 0 health he is held at 1, plays a death scene, leaves a barrel (`netherman:chests/azazel_human_barrel`, includes `netherman:azazel_spear` and armor) and is discarded.
- 2026-11-28: The advancement `netherman:kill_azazel`, used by the current quest, triggers on picking up the manipulator stick.
- 2026-11-28: His dodge and invulnerable states are covered by [boss-balance-rebalance](boss-balance-rebalance.md).
- 2026-12-20: Cult choice: chose a warning plus counting the quota fight over blocking the join with a mixin on the mod's network handler and over removing the free armor from the join barrel.
- 2026-12-20: `maze_lpart2.nbt` holds the boss and a barrel with the mask; `netherman:enter_maze` (location trigger) can be the "find the throne" task. Its note names the wrong item ID (`azazel_mask`).
- 2026-12-20: Recommended answer accepted by the user.
- 2026-12-20: Inferred: the hook is `bossprogression/DeathSceneCredit.java` (not `TrueAzazelCredit`), documented in `docs/features/boss-credit.md`, not `core.md` (mirrors `BossCredit.java` and its doc).
- 2026-12-20: Inferred: the mask quest depends on The Maze and nothing depends on it; the fight quest depends only on The Maze (mirrors the optional Leivekilth/Soul Furnace quests in `act_iv.snbt`/`act_2.snbt`: optional, off the chain).
- 2026-12-20: Inferred: the Azazel quest also warns "When he demands your weapon, keep it": handing one over spares him (`ATTACK_STATE` 6 → 7 → 8, discarded with no barrel), which gives neither the staff nor the mask, and no credit.
- 2026-12-20: Inferred: task titles "Defeat The Divine Chariot Azazel" / "Defeat The True Azazel" (the entities' lang names), icons `netherman:azazel_spawn_egg` and `netherman:azazel_trophy` (the True Azazel has no spawn egg) (mirrors the boss tasks in `act_iv.snbt`).
- 2026-12-20: Headless entity ticking: the hidden client didn't tick entities near the player until the chunks were `/forceload`ed. With that, the death scenes ran to the end headlessly.
