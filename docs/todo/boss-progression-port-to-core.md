# boss-progression-port-to-core

Move `boss_filter.js` and `beast_summoning.js` into the core mod and delete both scripts, so boss spawning, ambushes and beast summoning live in one place. Goes with [boss-credit-teammates](boss-credit-teammates.md).

- **Feature:** `boss-progression` (new; create `docs/features/boss-progression.md`)
- **Added:** 2026-11-29
- **Progress:** 8/9 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-11-29. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Order | The port lands before other changes to these scripts. [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md), [ftb-quests-miniboss-counts](ftb-quests-miniboss-counts.md) and [structure-limits-boss-structures](structure-limits-boss-structures.md) make their changes in the core mod afterwards. |
| Behaviour | Move today's behaviour unchanged, except for rare beast spawning (below). Bugs found on the way are noted in the feature doc and fixed separately. |
| Rare beast spawns | Rare Luminous variants (the rare side of `LUMINOUS_PAIRS`) never spawn naturally. The beast pit summons them, and spawn eggs and `/summon` always work. Rare beasts already in a world are left alone. The unlock check then applies only to normal variants. |
| Datapack layout | Under `datapacks/avaloria_core/data/avaloria/`: one file per entry in `ambushes/` and `beast_summons/`, plus `boss_restrictions.json` for banned, ritual-only and variant bosses, and `ambush_settings.json` for the check cooldown, warning time, Bad Omen length, boss bar range and newest-boss preference, re-read on `/reload`. |
| Kill records | Stored as hidden advancements `avaloria:beat_<boss>` for every boss progression looks at, still granted only to the player the scripts credit today. One advancement per Luminous beast serves both its ambush prerequisite and its natural spawn unlock. [boss-credit-teammates](boss-credit-teammates.md) later changes who receives them. |
| Old records | On join, the port turns the old KubeJS records into those advancements. Ignathos is skipped, as decided in [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md). |
| Record IDs | Inferred: ambush prerequisites and kill records are advancement IDs named `avaloria:beat_<entity path>`. Which entity an advancement records is set in the advancement itself, by a criterion `avaloria:boss_killed` with an `entity` field, not derived from the name, because `luminous_beasts:basalt_executioner`, `luminous_beasts:soul_furnace` and `luminous_nether:warped_mushlin_king` share paths with recorded beasts (research brief recommendation 1). |
| Spawn bypass | Inferred: `SPAWN_EGG` and `COMMAND` spawns get the bypass, as in `boss_filter.js`; it now also covers rare Luminous variants (eggs and `/summon` always work). Normal variants keep the unlock check (recommendation 2). |
| Loaded entities | Inferred: the spawn filter skips entities loaded from disk, for every type (recommendation 3). |
| Executioner and furnace | Inferred: `luminous_beasts:basalt_executioner` and `luminous_beasts:soul_furnace` stay normal variants, as in `LUMINOUS_PAIRS` (recommendation 4). |
| Ignivorus ritual | Inferred: hardcoded in the beast pit code, not datapack data (recommendation 5). |
| Boss bars | Inferred: Forge-side `ServerBossEvent` bars instead of `/bossbar` custom bars; leftover `grid_bar_*`, `beast_bar_*` and `ambush_warn_*` custom bars are removed at server start (recommendation 6). |
| Bugs | Inferred: bugs are ported unchanged and listed in the feature doc, except `/checkbiometags id`, which now takes a resource location and finds the tags (recommendation 7). |
| Messages | Inferred: literal strings with the exact current text, no lang keys (recommendation 8). |
| Migration marker | Inferred: a flag in the player's `PlayerPersisted` ForgeData, so a revoked advancement stays revoked (recommendation 9). |
| Beast bar range | Inferred: the 60-block beast bar range stays a constant (recommendation 10). |
| Debug command | Inferred: `/avaloria ambush <player> [now]` (permission 2) forces an ambush check for testing; `now` skips the countdown (recommendation 11). |
| Ignathos migration | Inferred: Ignathos records are skipped by the migration, as decided (recommendation 12). |
| Biome rule syntax | Inferred: one rule format for ambushes and summons (`#` = tag, else ID); the scarecrow's `kubejs:wildlife_spawns/temperate_forests` became `#kubejs:...`, the same match as the script's tag-or-ID check (mirrors `boss_filter.js`). |
| Pack files | Inferred: `datapacks/avaloria_core/pack.properties` with `pack_name=Avaloria Core`, `pack_version=1.0.0` and an empty `curseforge_project_id` (mirrors `docs/features/mod-publishing.md`). |

## Steps

- [x] Record what both scripts do in the feature doc: spawn filter, banned and ritual-only bosses, Luminous unlock check, ambush selection, countdown and boss bars, Ink Membrane, beast pit summoning, the Ignivorus ritual and `/checkbiometags`.
- [x] Core mod: define the datapack JSON under `datapacks/avaloria_core/data/avaloria/`: `ambushes/`, `beast_summons/`, `boss_restrictions.json` and `ambush_settings.json`.
- [x] Core mod: port the spawn filter and custom boss spawning (today `global.spawnCustomBoss`). Block every natural spawn of rare Luminous variants, and always allow their spawn eggs and `/summon`.
- [x] Core mod: store ambush and beast kill records as hidden advancements, and port selection, countdown, boss bars and the Ink Membrane.
- [x] Core mod: port beast pit summoning, the Ignivorus ritual and `/checkbiometags`.
- [x] Keep existing worlds working: on join, turn `grid_prereq_killed_*` and `beasts_killed` from the server's KubeJS data into advancements (not Ignathos), and keep bosses already summoned working.
- [x] Delete both scripts and check that `ending.js` and `boss_crafting.js` still work.
- [x] Headless smoke test; update feature docs, feature map, docs index and CHANGELOG.md.
- [ ] Test every summon and ambush in game, and that rare beasts don't spawn naturally but eggs and `/summon` work (needs a player; checklist in Notes).

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `datapacks/avaloria_core/`
- `kubejs/server_scripts/boss_progression/boss_filter.js`, `beast_summoning.js` (delete)
- `docs/features/boss-progression.md`, `docs/features/kubejs.md`

## Notes

- 2026-12-20: In-game checklist for the last step (not possible headless, which can't right-click or look at the screen): (1) Ink Membrane: right-click gives Bad Omen, uses one membrane, shows the dark red message; again with Bad Omen shows the yellow one. (2) Ambush: the INCOMING bar counts down with chat, then the boss appears with lightning, the wither sound and a coloured health bar that follows its health and hides past 64 blocks; walking more than 64 blocks away or drinking milk during the countdown cancels it silently. (3) Skyvern ambush under a jungle canopy. (4) Every beast pit summon (bait, catalyst, biome, messages, bait and pit used up, lightning, red bar at about 5 s) and a wrong bait/biome/catalyst. (5) Ignivorus ritual in `bbv:endnew` on two bedrock. (6) A summoned beast killed by its own fall or another mob credits the summoner (`/advancement` shows `avaloria:beat_<beast>`). (7) Rare Luminous beasts don't appear naturally; their spawn eggs work; a normal variant spawns near a player with the rare's record. (8) Load a world with a boss summoned before the port: its bar comes back, no stale `/bossbar list` entries.

- 2026-12-20: Kill records and the migration landed with the datapack step, because the spawn filter (next step) needs them. Step 6's import is done; "keep bosses already summoned working" lands with the boss bars and the beast pit.

- 2026-11-29: Split from [boss-credit-teammates](boss-credit-teammates.md), where moving both scripts into the core mod was chosen.
- 2026-11-29: Other todos change these scripts: [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md), [ftb-quests-miniboss-counts](ftb-quests-miniboss-counts.md), [structure-limits-boss-structures](structure-limits-boss-structures.md) and [boss-balance-rebalance](boss-balance-rebalance.md). The first three land after this port, and their script steps then apply to the core mod and its datapack. Boss balance only relies on the scripts' boss bars.
- 2026-11-29: Order: chose porting first with unchanged behaviour over including decided changes (harder to verify, work from several todos mixed) and porting last (code written twice).
- 2026-11-29: Datapack layout: chose one file per entry over one file per list (overrides replace the whole list, todos conflict) and one shared file per boss (ties the port to formats that don't exist yet).
- 2026-11-29: Kill records: chose advancements now over reading the KubeJS data (lasting dependency, migrated later anyway) and a new core mod table (temporary format, two migrations).
- 2026-11-29: Rare beasts no longer spawning naturally is a deliberate change made during the port. It also makes the two Luminous kill checks safe to merge into one advancement.
