# nether-gate-progression

Lock the Nether until the player reaches the right point in progression. The method is not decided yet.

- **Feature:** `nether-gate` (new; create `docs/features/nether-gate.md`)
- **Added:** 2026-11-28
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-12-20. Change them here if the plan changes. Research facts for implementing: `four-todos-brief` in the orchestrator scratchpad (summarised in Notes where needed).

| Topic | Decision |
| --- | --- |
| Unlock condition | Defeat Raevyx or Varasuchus (1 of 2), matching quest `432874174B22DA10` (see [ftb-quests-miniboss-counts](ftb-quests-miniboss-counts.md)). |
| Method | Inferred: reuse the data-driven dimension lock built by [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md): `datapacks/avaloria_core/data/avaloria/dimension_locks/the_nether.json` with a shared requirements record (`requires` all-of plus `requires_any {count, of}`, also used by `Ambush`). The separate `avaloria:nether_unlocked` advancement is dropped as redundant. Covers portals, ruined portals, `/tp` and Waystones (all fire `EntityTravelToDimensionEvent`; test sharestones). Never blocks leaving. |
| Per player or per team | Per player: every player credited for Raevyx or Varasuchus by `BossCredit` (everyone who damaged it). The blocked message tells teammates who did not fight why. |
| Exemptions | Inferred: creative and spectator players are not blocked. |
| Potions | Settled in [potions-cheaper](potions-cheaper.md): brown mushrooms ferment potions in the overworld, so the gate does not block fermenting. |

## Steps

- [ ] Decide the condition and method.
- [ ] Core mod: grant an unlock advancement (`avaloria:nether_unlocked`) from a condition defined in `datapacks/avaloria_core/`.
- [ ] Core mod: block travel without it, with a title that says what to do. Never block leaving the Nether.
- [ ] Reword the Nether quest and the quests leading to it.
- [ ] Test portals, ruined portals, waystones, teammates, non-player entities, and a player already in the Nether. Confirm cross-dimension teleports go through Forge's travel event.
- [ ] Headless smoke test; update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `datapacks/avaloria_core/`
- `config/ftbquests/quests/chapters/act_2.snbt`
- `docs/features/nether-gate.md`

## Notes

- 2026-11-28: Today nothing blocks the Nether. The quest text says the two dragons are not required first.
- 2026-12-20: Per player: chose per player over the whole FTB team (needs FTB Teams code and a team flag); same rule as the Stellar Hollow lock.
- 2026-12-20: Side effect: Opposing Force `postNether = true` keeps `opposing_force:dicer` from spawning until any player enters the Nether, so the gate delays Dicers.
