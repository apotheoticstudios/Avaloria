# ftb-quests-azazel-true-form

Add The True Azazel (`netherman:azazel_human`) to the questline.

- **Feature:** `ftb-quests` (no doc yet; create `docs/features/ftb-quests.md`)
- **Added:** 2026-11-28
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Required or optional.** Recommended: required, between the Azazel quest `1E1E6B87BFCF546F` and the Eyes of Ender quest `56685780E084C557`. Alternative: an optional side quest.
- **The cult choice.** After the dialogue the player can join him instead of fighting. He is then removed, and returns only after the cult's final quota. Recommended: the quest text warns the player to refuse, and the quota fight also counts. Alternative: block the join option in the core mod.
- **Lost mask or empty throne.** Recommended: tell players the mod's other routes (another temple, craft `netherman:nether_spawner`) after checking each one works.

## Steps

- [ ] Confirm in game that every temple's maze has the throne (`maze_lpart2`), and that the mask from the first fight starts the dialogue.
- [ ] Core mod: grant an advancement (`avaloria:kill_true_azazel`) to nearby players when he is defeated. He fires no normal death event, so a kill task cannot count him.
- [ ] Add the quest(s): find the throne, offer `netherman:azazel_trophy`, defeat him. Set dependencies.
- [ ] Reword the first Azazel quest to point at the mask in the reward barrel.
- [ ] Test the fight path and the cult path in game.
- [ ] Update feature docs, feature map, docs index and CHANGELOG.md.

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
