# ftb-quests-miniboss-counts

Make it clear how many minibosses each stage needs, and make the quest book and the ambush script agree. Do this before [boss-guidance-title-popups](boss-guidance-title-popups.md).

- **Feature:** `ftb-quests` (no doc yet; create `docs/features/ftb-quests.md`)
- **Added:** 2026-11-28
- **Progress:** 6/7 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-12-20. Change them here if the plan changes. Ambush gates now live in `datapacks/avaloria_core/data/avaloria/ambushes/*.json` (the port removed `boss_filter.js`).

| Topic | Decision |
| --- | --- |
| Act I beasts | The Volitans ambush also needs 1 of the 9 Act I Luminous beasts: add an optional `requires_any` (`{"count": 1, "of": [...]}`) to the `Ambush` codec and `AmbushManager`, used in `volitans.json` with the nine `avaloria:beat_<beast>` advancements. Quest `6EA6A2BBB9187EDF` uses `min_required_dependencies: 1`. |
| Nether gate | Keep 1 of 2 dragons: `ignathos.json` gets `requires_any` over `avaloria:beat_raevyx` and `avaloria:beat_varasuchus` (count 1); the Nether quest `432874174B22DA10` subtitle says "Requires 1 of 2 dragons: Raevyx or Varasuchus." |
| Side beasts | Soul Furnace `4B8C3A106EF06E5D` and Warped Mushlin King `426100535F0325FF` stay, with `optional: true` and "Optional: unlocks nothing." |
| Act III proof items | Datapack only: 8 item tags `avaloria:starforge/<region>` listing what the Starforge accepts per slot (`StarforgeItemFilteringProcedure`), 8 hidden advancements (`minecraft:inventory_changed` with the tag), and the 8 item tasks become advancement tasks with the stone as icon. The quest text also says the boss weapons and charms count. |
| Leivekilth | `leivekilth.json` requires `avaloria:beat_astralis` at stage 6 (End Knight is unreachable because BBV redirects the End). Add an optional Act IV quest after Astralis `1EA046F5540281D0`, with the cold_waters biome list and "Optional: not needed for Azazel." No End Knight quest. |
| Starforge names | Inferred: tags and advancements are named after the boss, `avaloria:starforge/<boss path>` (`scarlant_queen`, `timewelder`, `pyre`, `sacilic_abomination`, `thunderbird`, `thrasher`, `terrorflora`, `varmint_king`), not the Hollow biome, because `abandoned_bunker` spans two biomes (mirrors the `avaloria:beat_<boss>` kill records). Task IDs are kept, so completed item tasks stay complete. |
| Optional text | Inferred: "Optional: unlocks nothing." is the last description line; subtitles keep their flavour text (mirrors the beast quests' description layout in `act_1.snbt`). |
| Counts | Keep: Volitans 1 of 9 beasts, Nether 1 of 2 dragons, Ignathos 2 of 2 beasts, Starforge 8 of 8, Azazel 2 of 2. |
## Steps

- [x] Confirm the counts per stage.
- [x] Update dependencies, minimum dependency counts and optional flags in the chapters; add the optional Leivekilth quest; turn the 8 Act III proof item tasks into advancement tasks on `avaloria:starforge/<boss>`.
- [x] Change the ambush prerequisites to match: shared `Requirements` record with `requires_any` in the core mod, used in `volitans.json`, `ignathos.json` and `leivekilth.json` (was `boss_filter.js`).
- [x] Reword each affected quest to state the number ("Defeat 1 of 9") in its subtitle or first line.
- [x] Test an ambush after exactly the minimum kills (headless, `/avaloria ambush Developer now`).
- [ ] In game: walk the quest chain (the "N of M" text, optional markers, the Leivekilth quest's place in Act IV) and the full Starforge flow with a boss weapon instead of the stone.
- [x] Update feature docs and CHANGELOG.md.

## Files

- `config/ftbquests/quests/chapters/act_1.snbt`, `act_2.snbt`, `act_iii.snbt`, `act_iv.snbt`
- `config/ftbquests/quests/chapters/act_v.snbt` (Azazel text)
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/data/Requirements.java`, `Ambush.java`, `../AmbushManager.java`
- `datapacks/avaloria_core/data/avaloria/ambushes/volitans.json`, `ignathos.json`, `leivekilth.json`
- `datapacks/avaloria_core/data/avaloria/tags/items/starforge/*.json`, `advancements/starforge/*.json`
- `docs/features/ftb-quests.md`, `docs/features/boss-progression.md`

## Notes

- 2026-12-20: Done except the in-game walk-through (step 6). Commits: `boss-progression: shared Requirements record ...` and `ftb-quests: state stage counts ...`. Headless results in [boss-progression](../features/boss-progression.md#changes) and [ftb-quests](../features/ftb-quests.md#changes).

2026-11-28: Current requirements.

| Stage | Quest book | Ambush script |
| --- | --- | --- |
| Before Volitans | 1 of 9 Luminous beasts (quest `6EA6A2BBB9187EDF`, `one_completed`) | Skyvern only |
| Before the Nether quest | Raevyx or Varasuchus; the quest text says neither is required, while its dependencies require one | same pair share a stage |
| Before Ignathos | Scarecrow and Basalt Executioner | both |
| Optional, not marked | Soul Furnace, Warped Mushlin King | none |
| Act III, before Astralis | all 8 Stellar Hollow bosses (the Starforge needs one item per region) | n/a |
| Act IV, before Azazel | Rakoth and Skrythe | both unlock after Astralis |
- 2026-12-20: Act III proof items: chose datapack tags plus advancement tasks over keeping stone-only tasks with a text note (quest and Starforge still disagree) and installing FTB Filter System (new mod, support unverified). The text also explains that weapons count.
- 2026-12-20: Leivekilth: chose unlocking after Astralis with an optional quest over optional End Knight and Leivekilth quests (both uncompletable while End Knight is unreachable) and making the vanilla End reachable (out of scope). End Knight being unreachable is inferred from code; confirm in game.
- 2026-12-20: An OR advancement for "1 of N" was rejected: `KillRecords.hasKilled` indexes every criterion per entity, so it would mark every beast as killed.
