# boss-progression-port-to-core

Move `boss_filter.js` and `beast_summoning.js` into the core mod and delete both scripts, so boss spawning, ambushes and beast summoning live in one place. Goes with [boss-credit-teammates](boss-credit-teammates.md).

- **Feature:** `boss-progression` (new; create `docs/features/boss-progression.md`)
- **Added:** 2026-11-29
- **Progress:** 0/8 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-11-29. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Order | The port lands before other changes to these scripts. [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md), [ftb-quests-miniboss-counts](ftb-quests-miniboss-counts.md) and [structure-limits-boss-structures](structure-limits-boss-structures.md) make their changes in the core mod afterwards. |
| Behaviour | Move today's behaviour unchanged, except for rare beast spawning (below). Bugs found on the way are noted in the feature doc and fixed separately. |
| Rare beast spawns | Rare Luminous variants (the rare side of `LUMINOUS_PAIRS`) never spawn naturally. The beast pit summons them, and spawn eggs and `/summon` always work. Rare beasts already in a world are left alone. The unlock check then applies only to normal variants. |
| Datapack layout | Under `config/paxi/datapacks/avaloria_core/data/avaloria/`: one file per entry in `ambushes/` and `beast_summons/`, plus `boss_restrictions.json` for banned, ritual-only and variant bosses, and `ambush_settings.json` for the check cooldown, warning time, Bad Omen length, boss bar range and newest-boss preference, re-read on `/reload`. |
| Kill records | Stored as hidden advancements `avaloria:beat_<boss>` for every boss progression looks at, still granted only to the player the scripts credit today. One advancement per Luminous beast serves both its ambush prerequisite and its natural spawn unlock. [boss-credit-teammates](boss-credit-teammates.md) later changes who receives them. |
| Old records | On join, the port turns the old KubeJS records into those advancements. Ignathos is skipped, as decided in [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md). |

## Steps

- [ ] Record what both scripts do in the feature doc: spawn filter, banned and ritual-only bosses, Luminous unlock check, ambush selection, countdown and boss bars, Ink Membrane, beast pit summoning, the Ignivorus ritual and `/checkbiometags`.
- [ ] Core mod: define the datapack JSON under `config/paxi/datapacks/avaloria_core/data/avaloria/`: `ambushes/`, `beast_summons/`, `boss_restrictions.json` and `ambush_settings.json`.
- [ ] Core mod: port the spawn filter and custom boss spawning (today `global.spawnCustomBoss`). Block every natural spawn of rare Luminous variants, and always allow their spawn eggs and `/summon`.
- [ ] Core mod: store ambush and beast kill records as hidden advancements, and port selection, countdown, boss bars and the Ink Membrane.
- [ ] Core mod: port beast pit summoning, the Ignivorus ritual and `/checkbiometags`.
- [ ] Keep existing worlds working: on join, turn `grid_prereq_killed_*` and `beasts_killed` from the server's KubeJS data into advancements (not Ignathos), and keep bosses already summoned working.
- [ ] Delete both scripts and check that `ending.js` and `boss_crafting.js` still work.
- [ ] Test every summon and ambush in game, and that rare beasts don't spawn naturally but eggs and `/summon` work; headless smoke test; update feature docs, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `config/paxi/datapacks/avaloria_core/`
- `kubejs/server_scripts/boss_progression/boss_filter.js`, `beast_summoning.js` (delete)
- `docs/features/boss-progression.md`, `docs/features/kubejs.md`

## Notes

- 2026-11-29: Split from [boss-credit-teammates](boss-credit-teammates.md), where moving both scripts into the core mod was chosen.
- 2026-11-29: Other todos change these scripts: [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md), [ftb-quests-miniboss-counts](ftb-quests-miniboss-counts.md), [structure-limits-boss-structures](structure-limits-boss-structures.md) and [boss-balance-rebalance](boss-balance-rebalance.md). The first three land after this port, and their script steps then apply to the core mod and its datapack. Boss balance only relies on the scripts' boss bars.
- 2026-11-29: Order: chose porting first with unchanged behaviour over including decided changes (harder to verify, work from several todos mixed) and porting last (code written twice).
- 2026-11-29: Datapack layout: chose one file per entry over one file per list (overrides replace the whole list, todos conflict) and one shared file per boss (ties the port to formats that don't exist yet).
- 2026-11-29: Kill records: chose advancements now over reading the KubeJS data (lasting dependency, migrated later anyway) and a new core mod table (temporary format, two migrations).
- 2026-11-29: Rare beasts no longer spawning naturally is a deliberate change made during the port. It also makes the two Luminous kill checks safe to merge into one advancement.
