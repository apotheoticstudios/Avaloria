# ftb-quests

The quest book (FTB Quests): chapters in SNBT, one file per chapter, with all quest text inline. Quests gate nothing by themselves; progression locks live in the core mod ([boss-progression](boss-progression.md)), and the quest text explains them.

## Files

- `config/ftbquests/quests/data.snbt`: book settings.
- `config/ftbquests/quests/chapter_groups.snbt`: chapter groups.
- `config/ftbquests/quests/chapters/*.snbt`: one chapter each (`prologue`, `act_1`, `act_2`, `act_iii`, `act_iv`, `act_v`, `epilogue`, `armor`, `tools`, `weapons`).
- `defaultconfigs/ftbquests/client-config.snbt`, `defaultconfigs/ftblibrary/ftblibrary-client.snbt`, `defaultconfigs/ftbxmodcompat/ftbxmodcompat.snbt`: client and compat defaults.

## How it works

### File format

- Each quest is a compound in its chapter's `quests: [...]`, keys in alphabetical order, tabs for indentation, numbers with type suffixes (`x: 2.0d`, `value: 1L`, `entity_vis_size: 1.0f`). Quest and task IDs are 16-digit hex strings.
- `dependencies: ["<quest id>"]` (all required unless `dependency_requirement: "one_completed"`). Dependencies can cross chapters.
- `quest_links: [{id, linked_quest, x, y}]` shows a quest from another chapter.
- `images: [...]` are decorations; an image with `entity_vis_enabled: true` renders an entity.
- Text (`title`, `subtitle`, `description`) is inline, with `&` colour codes. There is no `lang/` folder.
- Kill tasks (`type: "kill"`) credit the killer's quest team. Advancement tasks (`type: "advancement"`, `advancement`, `criterion: ""`) complete for anyone holding the advancement, so they follow the core mod's shared credit ([boss-credit](boss-credit.md)).
- Every boss task is an advancement task on the boss's kill record `avaloria:beat_*` (the Blot: `theinkarena:blot_defeated`), with an explicit `title` ("Defeat ...") and spawn egg `icon`, because the kill records have no display. The only kill task is the prologue's 3 zombies (`5403865941F9DB96`). A new boss quest needs a `beat_*` file first ([boss-progression](boss-progression.md#kill-records-core-mod)).

### Ink Arena chain (Act I)

One row in `act_1.snbt`: the link to "Find the INK ARENA" (`689400837A10EB1D`, prologue, linked by `49387BF2ADC9FE26` at x -3.5) → Ink Titan (`47E8009EB42D5D94`, x -2.0) → the Blot (`629A2B4DE686BF86`, x 0.0, gear, size 2) → Ink Membrane (`6F6891222288503F`, x 2.0) → Guzzler (`5AAFD59DF249101E`). The Blot quest's task `504EB9B65FD0D5E7` is an advancement task on `theinkarena:blot_defeated`. The Guzzler ambush requires the same advancement (`datapacks/avaloria_core/data/avaloria/ambushes/guzzler.json`).

### Stellar Hollow (Act III)

`31301B881C4337EB` (find the Stellar Portal), `532D91FBFE0D64E6` (Explorer's House) and `16CD578BDF31BC4B` (light the portal) depend on the Ignathos quest `6B278F815CFC604B` (Act II). Entering the Hollow is checked per player by the core mod against `avaloria:beat_ignathos` ([dimension-locks](dimension-locks.md)); the quest text in `16CD578BDF31BC4B` and `6B278F815CFC604B` says so.

## Config / tunables

None.

## Changes

- 2026-12-20: The 33 boss kill tasks (Acts I–IV and the epilogue) became advancement tasks on the `avaloria:beat_*` kill records, keeping their task IDs, so every player credited by [boss-credit](boss-credit.md) completes them for their team ([todo](../todo/boss-credit-teammates.md)). Dropped `entity`, `value` and the `entity_vis_*` fields; added `title` and `icon` (spawn eggs; the Ink Titan's is `theinkarena:natural_ink_titan_spawn_egg`; its title stays "Fell the TITAN"). Existing progress survives: quests completed before the edit stayed complete. Tested headless, see [boss-credit](boss-credit.md#changes).
- 2026-12-20: Ink Arena grouped in Act I ([todo](../todo/ftb-quests-group-ink-arena.md)): the Blot quest moved from Act II (after Ignathos) to after the Ink Titan, with an advancement task on `theinkarena:blot_defeated` instead of a kill task (same task ID); the Ink Titan, its image and the arena link moved 2.5 left to make room; the Act II Blot entity image was removed. The Ink Membrane depends on the Blot; the three Act III Stellar Hollow quests depend on Ignathos. Reworded the arena (new description), Ink Titan, Blot, Ink Membrane, Guzzler, Ignathos and portal-lighting quests. The Guzzler ambush now requires `theinkarena:blot_defeated` (was `avaloria:beat_ink_titan`). Tested headless (`./run-pack.sh --headless --world "New World"`): pass, joined after 97 s, no FTB Quests errors in `logs/latest.log`, `Loaded 9 ambushes` with no skipped file, 764 ERROR lines (765 before).

## Gotchas

- The FTB Quests editor rewrites the chapter files when it saves. Edit them by hand only while no game is running, or the editor overwrites the edit.
- Advancement tasks from hidden advancements (no `display`) show no icon or title; set `title` and `icon` on the task.
