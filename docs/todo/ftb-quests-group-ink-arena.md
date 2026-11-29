# ftb-quests-group-ink-arena

Put all Ink Arena quests together. The arena is one fight (the Ink Horde, ending in the Blot), but the quest book places the Blot an act and a half after the Ink Titan.

- **Feature:** `ftb-quests` (no doc yet; create `docs/features/ftb-quests.md`)
- **Added:** 2026-11-28
- **Progress:** 0/5 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Where the group lives.** Recommended: Act I, in the order find arena, Ink Titan, Blot, with the Ink Membrane quest branching from the Ink Titan. Alternative: its own chapter.
- **What unlocks ambushes.** Recommended: keep the Ink Titan (this matches the `prereq` for `opposing_force:guzzler` in `boss_filter.js`). Alternative: require the Blot.
- **What unlocks Act III.** `31301B881C4337EB`, `532D91FBFE0D64E6` and `16CD578BDF31BC4B` depend on the Blot quest. Recommended: point them at the Ignathos quest `6B278F815CFC604B`, which keeps the current order.
- **Stellar Hollow lock.** `blot_thing.js` blocks `foolish:stellar_hollow` until the Blot is dead. Once the Blot is an early fight this rarely triggers. Recommended: keep it.
- **Difficulty.** This makes the Blot an early-game fight. Recommended: tune it under [boss-balance-rebalance](boss-balance-rebalance.md).

## Steps

- [ ] Move quest `629A2B4DE686BF86` (Blot) next to the Ink Titan quest and set its dependency.
- [ ] Rewire the quests that depended on it.
- [ ] Reword the four Ink Arena quests (the Blot text says "Return to the ink arena").
- [ ] Test the chain in game, both on a fresh world and with the Blot already complete.
- [ ] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `config/ftbquests/quests/chapters/prologue.snbt`
- `config/ftbquests/quests/chapters/act_1.snbt`, `act_2.snbt`, `act_iii.snbt`
- `kubejs/server_scripts/boss_progression/blot_thing.js`
- `docs/features/ftb-quests.md`

## Notes

- 2026-11-28: Ink Arena quests today: find the arena `689400837A10EB1D` (prologue, linked into Act I), Ink Titan `47E8009EB42D5D94` (Act I), Ink Membrane `6F6891222288503F` (Act I), Blot `629A2B4DE686BF86` (Act II, after Ignathos).
- 2026-11-28: Breaking the soul heart starts a 104-kill event that spawns Ink Titans in waves and the Blot at the end.
- 2026-11-28: Related bug: `blot_thing.js` sets `killed_blot` only on the player who lands the kill, so teammates stay locked out of the Stellar Hollow. The mod grants the advancement `theinkarena:blot_defeated` to credited players, which would be a better check.
