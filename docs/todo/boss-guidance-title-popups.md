# boss-guidance-title-popups

After a boss dies, show an on-screen title that tells the player what to do next. Needs the counts from [ftb-quests-miniboss-counts](ftb-quests-miniboss-counts.md) first.

- **Feature:** `boss-guidance` (new; create `docs/features/boss-guidance.md`)
- **Added:** 2026-11-28
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Trigger.** Recommended: an auto-claimed FTB Quests command reward on each boss quest that runs `/title`. It follows team progress and quest order, needs no code, and also covers fights that fire no death event (both Azazel forms). Alternative: a core mod death listener with a JSON list, which also fires for kills made out of order.
- **Who sees it.** Recommended: every member of the quest team.
- **Partial stages.** When more kills are needed (for example one of two), recommended: say how many are left through the next quest's text and show the popup only when the stage completes.
- **Existing worlds.** Auto-claimed rewards on already completed quests all fire at once. Recommended: accept it, since there is no release to protect yet; otherwise decide how to skip them.

## Steps

- [ ] Write the title and subtitle for every boss stage (a table in the feature doc).
- [ ] Implement the chosen trigger, with a delay so the title doesn't cover the death animation.
- [ ] Add sound and a chat copy of the instruction, so it can be re-read.
- [ ] Handle the endings: no popup over the Ignivorus heart ritual or credits (`ending.js`).
- [ ] Test every stage in game, including a two-player team.
- [ ] Update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `config/ftbquests/quests/chapters/`
- `mod-src/avaloria/` (only if the death listener is chosen)
- `docs/features/boss-guidance.md`

## Notes

- 2026-11-28: The first Azazel and the True Azazel are discarded after their death scenes. See [ftb-quests-azazel-true-form](ftb-quests-azazel-true-form.md).
