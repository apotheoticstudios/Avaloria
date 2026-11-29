# nether-gate-progression

Lock the Nether until the player reaches the right point in progression. The method is not decided yet.

- **Feature:** `nether-gate` (new; create `docs/features/nether-gate.md`)
- **Added:** 2026-11-28
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Unlock condition.** Recommended: defeat Raevyx or Varasuchus, which the Nether quest `432874174B22DA10` already depends on. Alternatives: Volitans (earlier), or the Blot after [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md) (much earlier).
- **Method.**
  - Recommended: the core mod cancels travel to `minecraft:the_nether` for locked players and shows why. It covers existing and ruined portals.
  - Block portal ignition: simple, but any lit portal bypasses it.
  - Gate flint and steel or obsidian recipes: loot and ruined portals bypass it.
- **Per player or per team.** Recommended: one team member's kill unlocks the whole team.
- **Potions and other Nether materials.** Locking later delays nether wart and blaze powder. Settle together with [potions-cheaper](potions-cheaper.md).

## Steps

- [ ] Decide the condition and method.
- [ ] Core mod: grant an unlock advancement (`avaloria:nether_unlocked`) from a condition defined in `config/paxi/datapacks/avaloria_core/`.
- [ ] Core mod: block travel without it, with a title that says what to do. Never block leaving the Nether.
- [ ] Reword the Nether quest and the quests leading to it.
- [ ] Test portals, ruined portals, waystones, teammates, non-player entities, and a player already in the Nether. Confirm cross-dimension teleports go through Forge's travel event.
- [ ] Headless smoke test; update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `config/paxi/datapacks/avaloria_core/`
- `config/ftbquests/quests/chapters/act_2.snbt`
- `docs/features/nether-gate.md`

## Notes

- 2026-11-28: Today nothing blocks the Nether. The quest text says the two dragons are not required first.
