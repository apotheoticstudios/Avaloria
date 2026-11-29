# ftb-quests-miniboss-counts

Make it clear how many minibosses each stage needs, and make the quest book and the ambush script agree. Do this before [boss-guidance-title-popups](boss-guidance-title-popups.md).

- **Feature:** `ftb-quests` (no doc yet; create `docs/features/ftb-quests.md`)
- **Added:** 2026-11-28
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Act I beasts.** The book requires one of nine beasts before Volitans; the ambush script requires only Skyvern. Recommended: make the script require any one beast too. Alternative: mark the beasts optional.
- **Side beasts.** Soul Furnace and Warped Mushlin King unlock nothing. Recommended: keep them and mark them optional.
- **Act III proof items.** The Starforge accepts one stone or weapon per region, but each quest asks for one specific stone. Recommended: let each quest accept any item the Starforge accepts.
- **Leivekilth.** It is in the ambush list (after `foolish:end_knight`) with no quest. Recommended: add optional End Knight and Leivekilth quests.
- **Counts.** Recommended: keep the current counts listed in Notes.

## Steps

- [ ] Confirm the counts per stage.
- [ ] Update dependencies, minimum dependency counts and optional flags in the chapters.
- [ ] Change the `prereq` rules in `boss_filter.js` to match.
- [ ] Reword each affected quest to state the number ("Defeat 1 of 9") in its subtitle or first line.
- [ ] Test the chain in game, including an ambush after exactly the minimum kills.
- [ ] Update feature docs and CHANGELOG.md.

## Files

- `config/ftbquests/quests/chapters/act_1.snbt`, `act_2.snbt`, `act_iii.snbt`, `act_iv.snbt`
- `kubejs/server_scripts/boss_progression/boss_filter.js`
- `docs/features/ftb-quests.md`, `docs/features/kubejs.md`

## Notes

2026-11-28: Current requirements.

| Stage | Quest book | Ambush script |
| --- | --- | --- |
| Before Volitans | 1 of 9 Luminous beasts (quest `6EA6A2BBB9187EDF`, `one_completed`) | Skyvern only |
| Before the Nether quest | Raevyx or Varasuchus; the quest text says neither is required, while its dependencies require one | same pair share a stage |
| Before Ignathos | Scarecrow and Basalt Executioner | both |
| Optional, not marked | Soul Furnace, Warped Mushlin King | none |
| Act III, before Astralis | all 8 Stellar Hollow bosses (the Starforge needs one item per region) | n/a |
| Act IV, before Azazel | Rakoth and Skrythe | both unlock after Astralis |
