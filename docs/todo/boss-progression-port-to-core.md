# boss-progression-port-to-core

Move `boss_filter.js` and `beast_summoning.js` into the core mod and delete both scripts, so boss spawning, ambushes and beast summoning live in one place. Goes with [boss-credit-teammates](boss-credit-teammates.md).

- **Feature:** `boss-progression` (new; create `docs/features/boss-progression.md`)
- **Added:** 2026-11-29
- **Progress:** 0/8 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Behaviour.** Recommended: port what the scripts do today, plus changes already decided in other todos. Fix other bugs separately.

## Steps

- [ ] Record what both scripts do in the feature doc: spawn filter, banned and ritual-only bosses, Luminous unlock check, ambush selection, countdown and boss bars, Ink Membrane, beast pit summoning, the Ignivorus ritual and `/checkbiometags`.
- [ ] Core mod: define the ambush stage list, restricted bosses and beast summon list as datapack JSON in `config/paxi/datapacks/avaloria_core/`.
- [ ] Core mod: port the spawn filter and custom boss spawning (today `global.spawnCustomBoss`).
- [ ] Core mod: port ambush kill records, selection, countdown, boss bars and the Ink Membrane.
- [ ] Core mod: port beast pit summoning, the Ignivorus ritual and `/checkbiometags`.
- [ ] Keep existing worlds' records (`grid_prereq_killed_*` and `beasts_killed` in the server's KubeJS data), including bosses already summoned.
- [ ] Delete both scripts and check that `ending.js` and `boss_crafting.js` still work.
- [ ] Test every summon and ambush in game; headless smoke test; update feature docs, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `config/paxi/datapacks/avaloria_core/`
- `kubejs/server_scripts/boss_progression/boss_filter.js`, `beast_summoning.js` (delete)
- `docs/features/boss-progression.md`, `docs/features/kubejs.md`

## Notes

- 2026-11-29: Split from [boss-credit-teammates](boss-credit-teammates.md), where moving both scripts into the core mod was chosen.
- 2026-11-29: Other todos change these scripts: [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md), [ftb-quests-miniboss-counts](ftb-quests-miniboss-counts.md), [structure-limits-boss-structures](structure-limits-boss-structures.md) and [boss-balance-rebalance](boss-balance-rebalance.md). Whichever lands second must follow the first.
