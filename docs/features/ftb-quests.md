# ftb-quests

The quest book (FTB Quests): chapters in SNBT, one file per chapter, with all quest text inline. Quests gate nothing by themselves; progression locks live in the core mod ([boss-progression](boss-progression.md)), and the quest text explains them.

## Files

- `config/ftbquests/quests/data.snbt`: book settings.
- `config/ftbquests/quests/chapter_groups.snbt`: chapter groups.
- `config/ftbquests/quests/chapters/*.snbt`: one chapter each (`prologue`, `act_1`, `act_2`, `act_iii`, `act_iv`, `act_v`, `epilogue`, `armor`, `tools`, `weapons`). The boss quests' guidance rewards belong to [boss-guidance](boss-guidance.md).
- `datapacks/avaloria_core/data/avaloria/tags/items/starforge/<boss>.json`, `datapacks/avaloria_core/data/avaloria/advancements/starforge/<boss>.json`: the Act III proof items (below).
- `defaultconfigs/ftbquests/client-config.snbt`, `defaultconfigs/ftblibrary/ftblibrary-client.snbt`, `defaultconfigs/ftbxmodcompat/ftbxmodcompat.snbt`: client and compat defaults.

## How it works

### File format

- Each quest is a compound in its chapter's `quests: [...]`, keys in alphabetical order, tabs for indentation, numbers with type suffixes (`x: 2.0d`, `value: 1L`, `entity_vis_size: 1.0f`). Quest and task IDs are 16-digit hex strings.
- `dependencies: ["<quest id>"]` (all required unless `dependency_requirement: "one_completed"`). `min_required_dependencies: N` (N > 0) overrides `dependency_requirement`: any N of them. Dependencies can cross chapters.
- `optional: true` leaves a quest out of chapter completion.
- `quest_links: [{id, linked_quest, x, y}]` shows a quest from another chapter.
- `images: [...]` are decorations; an image with `entity_vis_enabled: true` renders an entity.
- Text (`title`, `subtitle`, `description`) is inline, with `&` colour codes. There is no `lang/` folder.
- Kill tasks (`type: "kill"`) credit the killer's quest team. Advancement tasks (`type: "advancement"`, `advancement`, `criterion: ""`) complete for anyone holding the advancement, so they follow the core mod's shared credit ([boss-credit](boss-credit.md)).
- Every quest that finishes a boss stage carries one invisible command reward that runs `/avaloria guidance {p} avaloria:<id>` (the next-step popup). The list and the reward IDs are in [boss-guidance](boss-guidance.md#stages); a new boss quest that finishes a stage needs one too.
- Every boss task is an advancement task on the boss's kill record `avaloria:beat_*` (the Blot: `theinkarena:blot_defeated`), with an explicit `title` ("Defeat ...") and spawn egg `icon`, because the kill records have no display. The only kill task is the prologue's 3 zombies (`5403865941F9DB96`). A new boss quest needs a `beat_*` file first ([boss-progression](boss-progression.md#kill-records-core-mod)).

### Ink Arena chain (Act I)

One row in `act_1.snbt`: the link to "Find the INK ARENA" (`689400837A10EB1D`, prologue, linked by `49387BF2ADC9FE26` at x -3.5) → Ink Titan (`47E8009EB42D5D94`, x -2.0) → the Blot (`629A2B4DE686BF86`, x 0.0, gear, size 2) → Ink Membrane (`6F6891222288503F`, x 2.0) → Guzzler (`5AAFD59DF249101E`). The Blot quest's task `504EB9B65FD0D5E7` is an advancement task on `theinkarena:blot_defeated`. The Guzzler ambush requires the same advancement (`datapacks/avaloria_core/data/avaloria/ambushes/guzzler.json`).

### Potion branch (Act I)

Optional column under the Ink Titan (`47E8009EB42D5D94`) at x -2.0, explaining [potions](potions.md) with each crafting layout: Raw Potions `704640B253291AF3` (y 2.5; task `1FE52AD01FDBE9BD`, `minecraft:potion` with `only_from_crafting: true` so water bottles don't count) → Splash and Lingering `4CFD5C715836CF74` (y 4.5; task `446E048313BF40C2`, any `minecraft:splash_potion`) → Stronger Potions `6923261A0CB5D3E1` (y 6.5; checkmark `761BF161DB533F08`, since smithing fires no crafting event and the tier is only in NBT) → Fermentation `21FA2468DF3CA101` (y 8.5; task `64E766B27060B650`, `minecraft:potion` with `match_nbt: true`, `weak_nbt_match: true` on `{IsFermenting:1b}`). It replaces the Act II quest `431C8B0D36ED21B0` ("Potions have been reworked!", 16 wart + 6 water bottles), which nothing depended on.

### Stellar Hollow (Act III)

`31301B881C4337EB` (find the Stellar Portal), `532D91FBFE0D64E6` (Explorer's House) and `16CD578BDF31BC4B` (light the portal) depend on the Ignathos quest `6B278F815CFC604B` (Act II). Entering the Hollow is checked per player by the core mod against `avaloria:beat_ignathos` ([dimension-locks](dimension-locks.md)); the quest text in `16CD578BDF31BC4B` and `6B278F815CFC604B` says so.

### Stage counts

How many bosses each stage needs. The quest book and the ambush data ([boss-progression](boss-progression.md#boss-lists)) agree, and the quest text states the number.

| Stage | Needs | Quest book | Ambush data |
| --- | --- | --- | --- |
| Volitans `6EA6A2BBB9187EDF` | Skyvern and 1 of 9 Act I Luminous beasts | `min_required_dependencies: 1` over the 9 beast quests; each beast's last line "Defeat any 1 of these 9 beasts to unlock Volitans." | `volitans.json` `requires_any` count 1 |
| Nether `432874174B22DA10` | 1 of 2 dragons | `min_required_dependencies: 1` over Raevyx `253C7CD0AE3C4E35` / Varasuchus `00551D267A9B3AA4`; subtitle "Requires 1 of 2 dragons: Raevyx or Varasuchus." | `ignathos.json` `requires_any` count 1; Nether lock `the_nether.json` ([nether-gate](nether-gate.md)) |
| Ignathos `6B278F815CFC604B` | 2 of 2 beasts: Scarecrow, Basalt Executioner | all dependencies | `requires` both |
| Starforge `04FE087760785A67`, `153A350527377CD5` | 8 of 8 proofs | all 8 proof quests | n/a |
| Azazel `1E1E6B87BFCF546F` (Act V) | 2 of 2: Rakoth, Skrythe | all dependencies; first line "Requires 2 of 2: Rakoth and Skrythe." | n/a (not an ambush) |

Optional (`optional: true`, last line "Optional: unlocks nothing." or "Optional: not needed for Azazel."): Soul Furnace `4B8C3A106EF06E5D`, Warped Mushlin King `426100535F0325FF`, Leivekilth `59A590CA19F97D87` (Act IV, after Astralis `1EA046F5540281D0`, task `3C1E5A27D0B94F62` on `avaloria:beat_leivekilth`, biomes from `#kubejs:wildlife_spawns/cold_waters`). There is no End Knight quest: the End Knight spawns only in `minecraft:the_end`, which BBV redirects to `bbv:endnew`.

### Azazel chain (Act V)

One column at x 3.0 in `act_v.snbt`:

| Quest | ID | y | Task | Depends on |
| --- | --- | --- | --- | --- |
| Azazel (The Divine Chariot) | `1E1E6B87BFCF546F` | 0.0 (size 3) | `583DD16C2E24486E` on `avaloria:beat_azazel` | Rakoth, Skrythe |
| The Maze | `67C12059A763E2D2` | 2.5 | `136008BB2E08A956` on `netherman:enter_maze` | Azazel |
| &4The True Azazel | `633629B4A103C30A` | 4.25 (size 2) | `733BDB370EA5287B` on `avaloria:beat_azazel_human` | The Maze |
| Eyes of Ender | `56685780E084C557` | 6.0 | 12 `minecraft:ender_eye` | The True Azazel |
| Stronghold, The End? | `5311E7F9F2571F11`, `4A5E106AD9462698` | 7.5, 9.0 | | |

Beside it: Azazel's Mask `49168D6CBB9B6DA3` (x 4.75, y 3.25, `optional: true`, item task `7C8036D5A3A8B521` on `netherman:azazel_trophy`, depends on The Maze). It explains the mask, where to get another (every maze's throne barrel, or the first Azazel's barrel via a Blackstone Socle altar) and that a worn mask breaks after saving its wearer 3 times. Nothing depends on it, so a player who beat the True Azazel early (and used their mask) isn't blocked. Both Azazels are credited through their death scenes ([boss-credit](boss-credit.md#death-scenes)). The Azazel quest warns against handing him a weapon (he leaves without a barrel), and the True Azazel quest warns against joining his cult; the fight after the cult quota also counts.

### Starforge proofs (Act III)

The Starforge takes, per boss region, the Stellar Stone, the boss weapons or the charm (`foolish` `StarforgeItemFilteringProcedure`). Item tasks can't take a tag (no item-filter mod), so each of the 8 proof quests has one advancement task on a hidden advancement `avaloria:starforge/<boss>` (`minecraft:inventory_changed` with item tag `#avaloria:starforge/<boss>`), with the stone as `icon` and the accepted items in its `title`. Task IDs are the old item tasks', so completed quests stay complete.

| Quest | Tag / advancement | Items (`foolish:`) |
| --- | --- | --- |
| `00DB52C2AEB54047` | `scarlant_queen` | `scarlet_talisman`, `scarlet_scepter_staff`, `scarlet_crown_helmet` |
| `6AF1F2CDE1D215EE` | `timewelder` | `chronos_solitaire`, `timewelder_spear`, `hand_of_time_sword`, `hands_of_time_greatsword` |
| `684439622ED920FA` | `pyre` | `white_hot_pearl`, `blazing_pitchfork`, `incinerator_2` |
| `1DD2E6ABF827CFB6` | `sacilic_abomination` | `sacilic_heart`, `sacilite_hammer`, `sacilite_charm` |
| `148262083B77AF0C` | `thunderbird` | `thunder_core`, `thunder_caduceus`, `charged_gauntlet` |
| `5D724EF120503F9A` | `thrasher` | `mire_jewel`, `battle_fan`, `thrashing_apparatus` |
| `16C83E03A9003529` | `terrorflora` | `flora_gem`, `florasabre_rapier`, `enriched_florin_seed` |
| `03F97FC0ED60130C` | `varmint_king` | `radium_crystal`, `waste_scythe`, `corrosion_cannon` |

The lists are the procedure's slots 0–7 in `foolish-1.2.2.jar`; check them again when Foolish updates. The Stellar Hollow quest `3B06890258D9B8CC` opens with "Bring 8 of 8 proofs to the Starforge: ...".

## Config / tunables

None.

## Changes

- 2026-12-20: Potion branch in Act I ([potions](potions.md)): four optional quests under the Ink Titan; removed `431C8B0D36ED21B0` from Act II. Tested headless (`--keep-running`/`--send`, no FTB Quests errors in `logs/latest.log`): `/ftbquests change_progress Developer reset 704640B253291AF3` found the new quest; after `complete 6923261A0CB5D3E1`, `/give` of a `minecraft:potion` with `IsFermenting:1b` completed Fermentation (`21FA2468DF3CA101` in the team file after quitting). Not tested: `only_from_crafting` on Raw Potions with FastWorkbench, and the quest book's look.
- 2026-12-20: Added the 32 invisible [boss-guidance](boss-guidance.md) rewards to the boss quests in Acts I–V and the epilogue (tested there).
- 2026-12-20: The True Azazel in Act V (todo `ftb-quests-azazel-true-form`): new quests The Maze, Azazel's Mask (optional) and The True Azazel between Azazel and the Eyes of Ender (layout [above](#azazel-chain-act-v)); the Eyes of Ender, stronghold, End quests and the three portal-frame images moved down 3.5. The Azazel quest's task `583DD16C2E24486E` is now an advancement task on `avaloria:beat_azazel` (was `netherman:kill_azazel`, which fires on picking up the Staff of Manipulation), with a title and spawn egg icon; its text points to the mask and warns against sparing him. Tested headless in `New World` (joined after 44 s, no FTB Quests errors in `logs/latest.log`): with `beat_rakoth`, `beat_skrythe`, `beat_azazel`, `beat_azazel_human` and `netherman:enter_maze` held and the Rakoth and Skrythe quests completed with `/ftbquests change_progress`, the team file listed `583DD16C2E24486E`, `136008BB2E08A956`, `633629B4A103C30A` and `733BDB370EA5287B` as completed; the mask quest and the Eyes of Ender stayed open. Not tested: the book's look, the real fights and the cult path (in game).
- 2026-12-20: Stage counts and Starforge proofs (todo `ftb-quests-miniboss-counts`): `min_required_dependencies: 1` on Volitans and the Nether (was `dependency_requirement: "one_completed"`), `optional: true` on the Soul Furnace and Warped Mushlin King, "N of M" wording on Volitans, the 9 Act I beasts, Raevyx, Varasuchus, the Nether, Ignathos, the Stellar Hollow and Azazel; new optional Leivekilth quest in Act IV; the 8 Act III proof item tasks became advancement tasks on `avaloria:starforge/<boss>`, which also count the boss weapons and charms. Tested headless (`--keep-running`/`--send`, joined after 49 s, no FTB Quests errors in `logs/latest.log`): `/give Developer foolish:waste_scythe`, `flora_gem`, `hands_of_time_greatsword` and (on its own) `enriched_florin_seed` granted `starforge/varmint_king`, `terrorflora`, `timewelder` and `terrorflora`; `pyre` stayed ungranted. A `/give` that only grew an existing stack after a revoke did not re-grant. Not tested: the quest book's look and the full Starforge flow (in game).
- 2026-12-20: The 33 boss kill tasks (Acts I–IV and the epilogue) became advancement tasks on the `avaloria:beat_*` kill records, keeping their task IDs, so every player credited by [boss-credit](boss-credit.md) completes them for their team (todo `boss-credit-teammates`). Dropped `entity`, `value` and the `entity_vis_*` fields; added `title` and `icon` (spawn eggs; the Ink Titan's is `theinkarena:natural_ink_titan_spawn_egg`; its title stays "Fell the TITAN"). Existing progress survives: quests completed before the edit stayed complete. Tested headless, see [boss-credit](boss-credit.md#changes).
- 2026-12-20: Ink Arena grouped in Act I (todo `ftb-quests-group-ink-arena`): the Blot quest moved from Act II (after Ignathos) to after the Ink Titan, with an advancement task on `theinkarena:blot_defeated` instead of a kill task (same task ID); the Ink Titan, its image and the arena link moved 2.5 left to make room; the Act II Blot entity image was removed. The Ink Membrane depends on the Blot; the three Act III Stellar Hollow quests depend on Ignathos. Reworded the arena (new description), Ink Titan, Blot, Ink Membrane, Guzzler, Ignathos and portal-lighting quests. The Guzzler ambush now requires `theinkarena:blot_defeated` (was `avaloria:beat_ink_titan`). Tested headless (`./run-pack.sh --headless --world "New World"`): pass, joined after 97 s, no FTB Quests errors in `logs/latest.log`, `Loaded 9 ambushes` with no skipped file, 764 ERROR lines (765 before).
- 2026-12-21: In-game test passed (checked by the user): the Ink Arena chain ends with the Blot, and the Stellar Hollow lock and Ignathos credit work with two players. Closed the todo `docs/todo/ftb-quests-group-ink-arena.md`.
- 2026-12-21: In-game test passed (checked by the user): the True Azazel maze, mask, dialogue, fight and death-scene credit work, as does the cult path, and the Act V quests are laid out right. Closed the todo `docs/todo/ftb-quests-azazel-true-form.md`.
- 2026-12-21: In-game test passed (checked by the user): the "N of M" quest text, optional markers and the Leivekilth quest in Act IV read right, and the Starforge proofs accept a boss weapon. Closed the todo `docs/todo/ftb-quests-miniboss-counts.md`.
- 2026-12-21: Act I: moved Splash and Lingering, Stronger Potions and Fermentation up in the potion branch (layout only), edited in game by the user. Saving from the in-game editor also rewrote Act III's `foolish:stellar_hollow` task and reward and Act V's `netherman:azazel_spear` icon into the long item form (`Count`, `tag: {Damage: 0}`) and reordered some keys; no behaviour change.

## Gotchas

- Quest, task and reward IDs are 16 hex digits that must fit a positive long: the first digit is 0–7. FTB Quests replaces any other ID with a new one when it loads the file (found with the [villager-qol](villager-qol.md) quest).
- `minecraft:inventory_changed` only looks at the stack that changed, so a proof already in the inventory before the advancement existed counts only once it moves (picked up again, moved, or a new one added). The quest text tells players to drop it and pick it up. Seen headlessly: a `/give` that only grew an existing stack did not grant it.
- The FTB Quests editor rewrites the chapter files when it saves. Edit them by hand only while no game is running, or the editor overwrites the edit.
- Advancement tasks from hidden advancements (no `display`) show no icon or title; set `title` and `icon` on the task.
