# boss-guidance-title-popups

After a boss dies, show an on-screen title that tells the player what to do next. Needs the counts from [ftb-quests-miniboss-counts](ftb-quests-miniboss-counts.md) first.

- **Feature:** `boss-guidance` (new; create `docs/features/boss-guidance.md`)
- **Added:** 2026-11-28
- **Progress:** 5/6 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-12-20. Change them here if the plan changes. Research facts for implementing: `four-todos-brief` in the orchestrator scratchpad (summarised in Notes where needed).

| Topic | Decision |
| --- | --- |
| Trigger | Auto-claimed, invisible FTB Quests command rewards (`elevate_perms:true`, `team_reward:false`) that run a new core mod command `/avaloria guidance <player> <id>`. It reads `datapacks/avaloria_core/data/avaloria/boss_guidance/<id>.json`: title, subtitle, chat copy, sound, `delay_ticks`, the shared `requires`/`requires_any`, and `once` (stored on the player). Delay through the core mod `TickScheduler`. |
| Who sees it | Every online member of the quest team (a non-team reward is claimed by each member). |
| Partial stages | The popup shows only once its stage's requirements are met, once per player, so the same reward can sit on every contributing quest (9 beasts, 2 dragons, ...). |
| Existing worlds | Accept the burst of popups for finished stages on first login. |
| Delay | Inferred: 80 ticks. |
| Endings | Inferred: no popup on the Ignivorus or heart quests; the command skips players with `fantasiaEndingCreditsPending` or the ritual's levitation. |
| Requirement check | Per player: a teammate who never damaged the boss sees no popup. |
| Ink Titan | No popup. |
| Act III stage | Inferred: the `stellar_hollow` popup needs the 8 Hollow boss kills (`beat_<boss>`), not the 8 Starforge proofs, and its rewards sit on the 8 boss quests (mirrors the kill-record rewards on every other stage). |
| Ignathos stage | Inferred: `nether_beasts` also needs 1 of the 2 dragons (mirrors `datapacks/avaloria_core/data/avaloria/ambushes/ignathos.json`). |
| Sound | Inferred: `minecraft:ui.toast.challenge_complete` for every popup (vanilla "challenge complete" sound; no precedent in the pack). |
| Optional quests | Inferred: no popup for the Soul Furnace, Warped Mushlin King, Leivekilth and Azazel's Mask quests (they unlock nothing). |
| Test commands | Inferred: `/avaloria guidance <player> <id> force` (show now, skip checks) and `/avaloria guidance <player> reset` (clear the seen list), mirroring `/avaloria ambush <player> [now]` in `BossCommands.java`. |

## Steps

- [x] Write the title and subtitle for every boss stage (a table in the feature doc).
- [x] Implement the chosen trigger, with a delay so the title doesn't cover the death animation.
- [x] Add sound and a chat copy of the instruction, so it can be re-read.
- [x] Handle the endings: no popup over the Ignivorus heart ritual or credits (`ending.js`).
- [ ] Test every stage in game, including a two-player team.
- [x] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `config/ftbquests/quests/chapters/act_1.snbt`, `act_2.snbt`, `act_iii.snbt`, `act_iv.snbt`, `act_v.snbt`, `epilogue.snbt`
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossguidance/`
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/Avaloria.java`
- `datapacks/avaloria_core/data/avaloria/boss_guidance/`
- `docs/features/boss-guidance.md`

## Notes

- 2026-11-28: The first Azazel and the True Azazel are discarded after their death scenes. See [ftb-quests-azazel-true-form](ftb-quests-azazel-true-form.md).
- 2026-12-20: Trigger: chose quest rewards calling a core mod command over plain `/title` rewards (no delay, no once, no ending guard) and a death listener (ignores quest order; Azazel forms fire no death event).
- 2026-12-20: Draft titles per stage are in the orchestrator brief; the implementing agent copies them into the feature doc table for review.
- 2026-12-20: Recommended answers accepted by the user.
- 2026-12-20: Implemented: 14 popups, 32 rewards (table in [boss-guidance](../features/boss-guidance.md#stages)), tested headless (see its Changes). Left: step 5, in game: how the title, subtitle, colours and sound look; every stage once in a playthrough or creative test world; a two-player team (both fought: both see it; one didn't: nothing for them); the Ignivorus ritual and credits show nothing; `once` survives death.
