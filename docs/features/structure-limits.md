# structure-limits

Keeps the eight Foolish boss structures in the Stellar Hollow only, and turns off saintsdragons' Ignivorus and Varasuchus roosts everywhere. The structures are removed from a dimension's structure sets when its level is built, so they neither generate there nor show up in `/locate` or Explorer's Compass.

## Files

- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/structurelimits/StructureLimits.java`: reads the list and filters a level's structure sets.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/mixin/ServerLevelMixin.java`: calls `StructureLimits.apply` from the `ServerLevel` constructor (redirect of `ChunkGeneratorStructureState.ensureStructuresGenerated()`).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/mixin/ChunkGeneratorStructureStateAccessor.java`: setter for the final `possibleStructureSets` field.
- `mod-src/avaloria/src/main/resources/avaloria.mixins.json`: lists both mixins (the core mod's Mixin setup is in [core](core.md#mixins)).
- `mods/avaloria-1.0.0.jar`: built jar.
- `datapacks/avaloria_core/data/avaloria/structure_limits.json`: the allowlist.
- `config/saintsdragons/server/spawning.toml`: `ignivorusSpawningEnabled` and `varasuchusSpawningEnabled`.
- `config/structurify.json`: no longer whitelists extra biomes for `foolish:ashen_temple` and `foolish:kappa_kolosseum`, and no longer has spacing entries for the two roost sets.
- `python/worldgen/generate_structure_biome_compat.py`: `SKIPPED_STRUCTURES` skips the two roosts ([structure-biome-compat](structure-biome-compat.md)).
- `kubejs/structure_biome_compat_manifest.json`: no longer lists `kubejs/data/saintsdragons/tags/worldgen/biome/has_igni_roost.json` (deleted).

## How it works

**Why a dimension limit.** `config/biome_replacer.properties` swaps several overworld biomes for Stellar Hollow ones (`windswept_hills` → `foolish:storm_jungle`, birch forests → `foolish:overgrowth` and `foolish:sacilite_bloom`, deserts and badlands → `foolish:sands_of_time`, `forest` → `foolish:scarlet_fields`). Each Foolish structure has its own one-entry structure set with the same ID and generates in its Hollow biome, so these structures followed their biomes into the overworld. The biomes are shared with the Hollow, so a biome tag can't separate the two; the limit is by dimension.

**The list.** `data/avaloria/structure_limits.json` maps a structure ID to the only dimensions it may generate in:

```json
{"only_in": {"foolish:thunder_tower": ["foolish:stellar_hollow"], ...}}
```

It lists the eight quest-boss structures, each `only_in` `foolish:stellar_hollow`: `foolish:scarlant_colony` (Scarlant Queen), `foolish:plateau_garden` (Terrorflora), `foolish:sacilite_palace` (Sacilic Abomination), `foolish:archaic_library` (Timewelder), `foolish:thunder_tower` (Thunderbird), `foolish:ashen_temple` (Pyre), `foolish:kappa_kolosseum` (Thrasher), `foolish:abandoned_bunker` (Varmint King). No other structure holds those bosses. Never list the overworld-native ones: `foolish:stellar_portal_structure`, `foolish:explorers_house` (quest `532D91FBFE0D64E6`), `foolish:explorers_house_aspen`, `foolish:giant_hive`, `foolish:wendigo_ritual`, `foolish:glacial_fortress`. Minor Hollow structures (`foolish:sacilic_den`, `foolish:rattling_arena`, ...) are left alone.

**The hook.** The `ServerLevel` constructor builds the chunk map, whose `ChunkGeneratorStructureState` holds `possibleStructureSets` (every structure set whose biomes the dimension's biome source can produce), then calls `ensureStructuresGenerated()` to compute placements from that list. `ServerLevelMixin` redirects that call: `StructureLimits.apply(server, dimension, state)` first reads `avaloria:structure_limits.json` from the server's datapacks (`server.getResourceManager()`; the top pack wins; missing or broken means no limits), then:

- a set whose structures are all blocked in this dimension is dropped;
- a set with blocked and allowed structures is rebuilt without the blocked ones (`Holder.direct(new StructureSet(kept, placement))`; none of the current entries need this);
- the filtered list replaces `possibleStructureSets` through the accessor.

Worldgen (`ChunkGenerator.createStructures`), `/locate` and Explorer's Compass all read placements from that state (`getPlacementsForStructure`), so they agree. A structure with no placements is reported not found at once, without a search.

**When it applies.** Datapacks are loaded before the server builds its levels (on world load and on world creation), so the file is in place when the overworld is built. It is read only then: changing it needs a restart (single player: leave and rejoin the world), not `/reload`, and only affects chunks generated afterwards. Structures already generated stay.

**Logging.** When the overworld is built: `[StructureLimits] Loaded 8 structure limits from avaloria:structure_limits.json`, plus a warning naming any listed structure ID the registry doesn't have. Per dimension that loses something: `[StructureLimits] minecraft:overworld: removed 5 structure sets [...]`. Only five appear for the overworld because vanilla already leaves out sets with no biome there (`foolish:abandoned_bunker`, and `foolish:ashen_temple` / `foolish:kappa_kolosseum` now that Structurify no longer whitelists overworld biomes for them).

**Dragon roosts.** saintsdragons' own toggles `ignivorusSpawningEnabled = false` and `varasuchusSpawningEnabled = false` remove `saintsdragons:igni_roost_set` and `saintsdragons:varasuchus_roost` from every dimension (its `ChunkGeneratorStructureStateMixin`) and stop the dragons placed with them. The roosts used to stand empty, because the [boss-progression](boss-progression.md) spawn filter cancels dragons the pack didn't spawn. The ambush (`AmbushManager`) and the Ignivorus ritual (`BeastPit.cinematicSpawn`) spawn through `ManagedSpawner` (`EntityType.create`, `finalizeSpawn`, `addFreshEntity`), which the toggles don't touch. `saintsdragons:ivy_house` and `draconian_nucleus` stay. The roosts held no containers; their only block items are `saintsdragons:ignivorus_incubator_block`, which is craftable, and nothing in quests or recipes needs them.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `only_in` | `datapacks/avaloria_core/data/avaloria/structure_limits.json` | eight `foolish:` boss structures → `foolish:stellar_hollow` | Structure ID → dimensions it may generate in; all others drop it. Restart to apply. |
| `ignivorusSpawningEnabled` | `config/saintsdragons/server/spawning.toml` | `false` (mod default `true`) | Ignivorus roosts and their dragons. Restart to apply. |
| `varasuchusSpawningEnabled` | `config/saintsdragons/server/spawning.toml` | `false` (mod default `true`) | Varasuchus roosts and their dragons. Restart to apply. |

## Changes

- 2026-12-20: Ignivorus and Varasuchus roosts turned off (`ignivorusSpawningEnabled`, `varasuchusSpawningEnabled` = `false`); the Structurify biome overrides for `foolish:ashen_temple` and `foolish:kappa_kolosseum` and the two roost spacing entries removed; `has_igni_roost.json` deleted and the structure-biome-compat generator skips the roosts. Same headless run: `saintsdragons:ignivorus_roost` and `saintsdragons:varasuchus_roost` not found in the overworld or the Hollow; `foolish:ashen_temple` and `foolish:kappa_kolosseum` still found in the Hollow. With the toggle off, `/avaloria ambush Developer now` in `minecraft:flower_forest` (with `avaloria:beat_volitans` and `avaloria:beat_raevyx` granted, revoked afterwards) spawned a Varasuchus (200 health, still there after 4 s). The Ignivorus ritual uses the same `ManagedSpawner` path (checked by code reading, not run). Checked that the roosts hold nothing a quest or recipe needs (their structure files contain only roost blocks, the dragon and the craftable `saintsdragons:ignivorus_incubator_block`; `saintsdragons:ignivorus_heart` comes from the ritual dragon's loot).
- 2026-12-20: Created: the eight Foolish boss structures are limited to `foolish:stellar_hollow` (the core mod's first mixins). Headless test in `saves/New World` (an existing world; `/locate` predicts positions from placements, so it reflects what new chunks get): pass, joined after 35 s. Log: `Loaded 8 structure limits`, `minecraft:overworld: removed 5 structure sets [foolish:archaic_library, foolish:plateau_garden, foolish:sacilite_palace, foolish:scarlant_colony, foolish:thunder_tower]`, no errors from `avaloria`. `/locate structure` for each of the eight: not found in the overworld, found in `foolish:stellar_hollow` (via `execute in`). Still found in the overworld: `foolish:wendigo_ritual`, `foolish:explorers_house`, `foolish:stellar_portal_structure`, `foolish:sacilic_den`, `saintsdragons:ivy_house`. A first try with `@Inject` at the `INVOKE` failed the launch (Forge's Mixin 0.8.5 refuses non-RETURN injects in constructors), hence the redirect. Explorer's Compass 1.4.0, checked in its bytecode (not in game): `SearchWorkerManager.createWorkers` makes one worker per placement from `getPlacementsForStructure`, and with none `start()` returns false and the item calls `setNotFound` at once, so it cannot hang.

## Gotchas

- Changes to `structure_limits.json` need a restart, and only affect new chunks.
- The redirect of `ensureStructuresGenerated()` in `ServerLevel.<init>` would clash with another mod redirecting the same call (none in the pack today). It is a `@Redirect` because Forge's Mixin 0.8.5 allows `@Inject` in a constructor only at RETURN.
- Listing an overworld-native structure would remove it from the overworld for good (for new chunks); `foolish:explorers_house` is needed by a quest.
- Explorer's Compass and `/locate` say "not found" for a limited structure outside its dimensions; that's expected.
