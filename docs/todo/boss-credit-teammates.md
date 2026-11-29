# boss-credit-teammates

Credit teammates for every boss kill. Outside the quest book, most progression is recorded only for the player who lands the killing blow, so teammates fall behind.

- **Feature:** `boss-credit` (new; create `docs/features/boss-credit.md`)
- **Added:** 2026-11-29
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Who gets credit.** Recommended: every player who damaged that boss, the rule already chosen for the Blot and Ignathos in [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md). Alternatives: every member of the killer's FTB team, including absent ones; or both groups.
- **Where the logic lives.** Recommended: one core mod system that records credit per player and boss, which the ambush scripts read. Alternative: extend each script in place.
- **Which kills count.** Recommended: every ambush boss, Luminous beast and boss that another unlock depends on. Alternative: ambush prerequisites only.
- **Old records.** Recommended: keep reading the existing script records, so nobody loses progress.

## Steps

- [ ] List every place that credits one player for a boss kill and record it in the feature doc.
- [ ] Core mod: track who earns credit for each boss and save it per player, including players who are offline or dead when it dies, as the chosen rule requires.
- [ ] Use the credit for ambush prerequisites (`boss_filter.js`) and Luminous beast unlocks (`beast_summoning.js`).
- [ ] Use the same system for the unlocks in other todos that have landed: [Ink Arena](ftb-quests-group-ink-arena.md), [True Azazel](ftb-quests-azazel-true-form.md) and the [Nether gate](nether-gate-progression.md).
- [ ] Test with two players: killer and helper, a teammate who didn't fight, and a player who dies or disconnects mid-fight. Headless smoke test.
- [ ] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `kubejs/server_scripts/boss_progression/boss_filter.js`, `beast_summoning.js`
- `docs/features/boss-credit.md`

## Notes

- 2026-11-29: `boss_filter.js` records `grid_prereq_killed_<uuid>_<entity>` only for the player who lands the kill. For example, only the Guzzler's killer unlocks Skyvern.
- 2026-11-29: `beast_summoning.js` records `beasts_killed` for the killing player, or for the summoner when the killer isn't a player. `isLuminousUnlocked` allows a natural spawn if any nearby player has the record.
- 2026-11-29: FTB Quests kill tasks already count for the whole quest team, so the quest book can show progress that the ambush system doesn't.
- 2026-11-29: Related plans use different rules: Ink Arena credits everyone who damaged the boss, True Azazel proposes nearby players, and the Nether gate proposes the whole team. Settle them together.
- 2026-11-29: Found by reading the scripts; not tested in game.
