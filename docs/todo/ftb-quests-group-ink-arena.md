# ftb-quests-group-ink-arena

Put all Ink Arena quests together. The arena is one fight (the Ink Horde, ending in the Blot), but the quest book places the Blot an act and a half after the Ink Titan. This also moves the Stellar Hollow lock from the Blot to Ignathos.

- **Feature:** `ftb-quests` (no doc yet; create `docs/features/ftb-quests.md`)
- **Added:** 2026-11-28
- **Progress:** 4/5 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-11-29. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Ambush unlock | The Blot: the Guzzler ambush (`datapacks/avaloria_core/data/avaloria/ambushes/guzzler.json`) requires `theinkarena:blot_defeated`, and the Ink Membrane quest `6F6891222288503F` depends on the Blot quest `629A2B4DE686BF86`. |
| Blot credit | Every player with the advancement `theinkarena:blot_defeated` (given to players who hurt the Blot) counts as having beaten it for the ambush prerequisite, instead of only the killer. |
| Failed attempts | Test dying, leaving and restarting during the Ink Horde. Add a core mod reset only if the arena can end up unfinishable. |
| Act III unlock | `31301B881C4337EB`, `532D91FBFE0D64E6` and `16CD578BDF31BC4B` depend on the Ignathos quest `6B278F815CFC604B` instead of the Blot quest. |
| Difficulty | On the curve in [boss-balance-rebalance](boss-balance-rebalance.md), where both are tuned: the Blot is the stage 1 boss (100 health, 2 armor, strongest hit 8) and the Ink Titan is a miniboss (60 health, 2 armor, strongest hit 6). |
| Location | Act I, in a row: find the arena, Ink Titan, Blot, then Ink Membrane, leading into the Guzzler. |
| Existing worlds | Players who beat only the Ink Titan lose ambush access until they beat the Blot. No migration. |
| Stellar Hollow lock | The core mod cancels travel into the `foolish:stellar_hollow` dimension for players who haven't beaten Ignathos, and says why. `blot_thing.js` and its Stellar Lighter lock are deleted. |
| Ignathos credit | Every player who damaged an Ignathos is credited when it dies: the core mod grants the hidden advancement `avaloria:beat_ignathos`. Kills from before this change aren't imported; those players must fight again. |
| Blocked message | A title plus a chat copy that names Ignathos. |

## Steps

- [x] Quest book: move quest `629A2B4DE686BF86` (Blot) after the Ink Titan quest and make it depend on `47E8009EB42D5D94`; make the Ink Membrane quest depend on the Blot and the three Act III quests on Ignathos; reword the four Ink Arena quests (the Blot text says "Return to the ink arena") and the Guzzler quest, which says ambushes start after the Ink Titan.
- [x] In `datapacks/avaloria_core/data/avaloria/ambushes/guzzler.json` (was `boss_filter.js`, now ported to the core mod), set `requires` to `theinkarena:blot_defeated`, so every player with that advancement counts.
- [x] Core mod: cancel travel into `foolish:stellar_hollow` (`EntityTravelToDimensionEvent`) without the hidden advancement `avaloria:beat_ignathos`, showing a title and a chat copy that name Ignathos. Grant it to every player who damaged an Ignathos when it dies. Never block leaving. Delete `blot_thing.js`.
- [ ] Test the chain in game, both on a fresh world and with the Blot already complete, and with two players. Test dying, leaving and restarting during the Ink Horde; if it can end up unfinishable, add a reset in the core mod. Test the Stellar Hollow lock through a portal lit by another player, and Ignathos credit with two players.
- [x] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `config/ftbquests/quests/chapters/prologue.snbt`
- `config/ftbquests/quests/chapters/act_1.snbt`, `act_2.snbt`, `act_iii.snbt`
- `kubejs/server_scripts/boss_progression/blot_thing.js` (delete)
- `datapacks/avaloria_core/data/avaloria/ambushes/guzzler.json`
- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `docs/features/ftb-quests.md`

## Notes

- 2026-11-28: Ink Arena quests today: find the arena `689400837A10EB1D` (prologue, linked into Act I), Ink Titan `47E8009EB42D5D94` (Act I), Ink Membrane `6F6891222288503F` (Act I), Blot `629A2B4DE686BF86` (Act II, after Ignathos).
- 2026-11-28: Breaking the soul heart starts a 104-kill event that spawns Ink Titans in waves and the Blot at the end.
- 2026-11-28: Related bug: `blot_thing.js` sets `killed_blot` only on the player who lands the kill, so teammates stay locked out of the Stellar Hollow. The mod grants the advancement `theinkarena:blot_defeated` to credited players, which would be a better check.
- 2026-11-29: Ambush unlock: chose the Blot over keeping the Ink Titan, so the whole arena is one mandatory milestone.
- 2026-11-29: The ambush script records a prerequisite kill only for the player who lands it (`grid_prereq_killed_<uuid>_<boss>`). The only code found that ends the Ink Horde event (`IsEventActive`) is the Blot dying. Read from code; not tested.
- 2026-11-29: Blot credit: chose everyone who damaged the Blot over the killer's whole FTB team (needs core mod code and misses non-team helpers) and only the killer (teammates stay locked out).
- 2026-11-29: Failed attempts: chose testing first over always adding a reset (code for an unconfirmed problem, risk of discarding progress) and an operator command (single-player users need cheats).
- 2026-11-29: The Hollow portal (`StellarHollowPortalBlock`) moves entities with `changeDimension`, so Forge's `EntityTravelToDimensionEvent` should apply. Read from code; not tested.
- 2026-11-29: Stellar Hollow lock: the Blot is now beaten too early to guard it. Chose Ignathos over adding an Ignathos material to the lighter recipe (lit portals stay open) and Raevyx or Varasuchus (opens before Act III).
- 2026-11-29: Lock method: chose blocking travel in the core mod over keeping the lighter lock (lit portals stay open) and doing both (two checks that could disagree).
- 2026-11-29: Ignathos credit: chose everyone who damaged it, matching the Blot rule, over the team's quest completion (teammates get in without fighting) and only the killer (teammates stranded).
- 2026-11-29: Difficulty changed: the Blot moved to the stage 1 values and the Ink Titan became a miniboss.
- 2026-12-20: Inferred: Act I layout option A: the arena link moves to x -3.5, the Ink Titan and its image to x -2.0, the Blot to 0.0 (gear, size 2), the Ink Membrane stays at 2.0 (mirrors the existing row in `act_1.snbt`). The Act II Blot entity image (`entity_vis_size` 10) is removed rather than moved, since Act I has no room for it beside the Ink Titan image.
- 2026-12-20: Inferred: the Blot quest's task `504EB9B65FD0D5E7` becomes an advancement task on `theinkarena:blot_defeated` (same task ID, title "Defeat the Blot"), so it completes for every credited player rather than the killer's team (mirrors the advancement task in `act_v.snbt`, quest `1E1E6B87BFCF546F`).
- 2026-12-20: Inferred: quest wording from the research brief, in the chapters' style (`&` colour codes, short lines): arena "Break the Soul Heart inside to start the Ink Horde...", Ink Titan "Only found during the Ink Horde. Keep fighting: the Blot comes last.", Blot "The final boss of the Ink Horde... Everyone who damages it gets credit." (subtitle "Finish what you've started."), Membrane "Beating the Blot gives access to the AMBUSH system!", Guzzler "After defeating the Blot...", Ignathos and `16CD578BDF31BC4B` explain the per-player Stellar Hollow lock.
- 2026-12-20: Inferred: the Guzzler ambush requires the advancement `theinkarena:blot_defeated` directly (`AmbushManager.check` uses `KillRecords.hasAdvancement`, which takes any advancement ID), not a new `avaloria:beat_blot`.
- 2026-12-20: Steps 1 and 2 done. Headless test: pass, joined after 97 s, no FTB Quests errors, `Loaded 9 ambushes`, 764 ERROR lines.
- 2026-12-20: Inferred: the lock is data-driven, `data/avaloria/dimension_locks/<name>.json` with `{dimension, requires: [advancement ids], title, message}`, read by `DimensionLocks` in the core mod (`mod-src/avaloria/.../dimensionlocks/`), so the Nether gate can reuse it (mirrors the `ambushes/` loader in `bossprogression/data/BossData.java`). Own feature `dimension-locks`.
- 2026-12-20: Inferred: refusal feedback is throttled to one title + chat copy per player per 60 ticks, with no push back out of the portal, because the portal re-fires the event every 10 ticks (mirrors the portal behaviour found in the research). Travel out is never checked.
- 2026-12-20: Inferred: no creative/operator bypass; operators grant `avaloria:beat_ignathos` instead (mirrors the kill records, which are fixed with `/advancement`).
- 2026-12-20: Inferred: Ignathos credit uses the general `BossCredit` damage tracker (boss-credit step 2, built here), so `beat_ignathos` needs no Ignathos-specific code (mirrors the research brief's orchestrator decision).
- 2026-12-20: Step 3, lock part, done and tested headless (see [dimension-locks](../features/dimension-locks.md#changes)).
- 2026-12-20: Ignathos credit via the general tracker landed ([boss-credit](../features/boss-credit.md)): every player who damaged an Ignathos gets `avaloria:beat_ignathos`, offline ones on login. Tested headless.
- 2026-12-20: Step 3 done: `blot_thing.js` deleted (KubeJS now loads 8/8 scripts, 0 errors). `user-prefs.json` still lists it; left alone, since the CurseForge app writes it.
- 2026-12-20: Step 4, what headless testing covered: the lock (`/tp` with and without `beat_ignathos`, leaving without it), Ignathos credit by `/damage ... by Developer`, pet damage, pending credit (probe) and the Blot's `direct_awards` ([dimension-locks](../features/dimension-locks.md#changes), [boss-credit](../features/boss-credit.md#changes)). Still needs a player in game: the full Ink Horde ending in the Blot (fresh world and with the Blot already complete); dying, leaving and restarting during the horde; walking into a Stellar Hollow portal lit by another player while locked (title, no spam, no stuck state); Ignathos credit and the lock with two players; how the quest book looks (Act I row, Blot advancement task icon).
- 2026-12-20: Step 5 done: docs `ftb-quests`, `dimension-locks`, `boss-credit` created, feature map, index and CHANGELOG updated in each commit. Only step 4 (in-game tests) is left.
