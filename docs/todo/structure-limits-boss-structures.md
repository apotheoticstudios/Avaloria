# structure-limits-boss-structures

Stop Foolish boss structures generating in the overworld, and remove the empty dragon nests.

- **Feature:** `structure-limits` (new; create `docs/features/structure-limits.md`)
- **Added:** 2026-11-28
- **Progress:** 1/7 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-12-20. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Which Foolish structures | Only the eight quest-boss structures, allowed only in `foolish:stellar_hollow`: `foolish:scarlant_colony`, `plateau_garden`, `sacilite_palace`, `archaic_library`, `thunder_tower`, `ashen_temple`, `kappa_kolosseum`, `abandoned_bunker`. No other structure holds those bosses; minor ones (`sacilic_den`, `rattling_arena`, ...) stay. Never list overworld-native ones (`wendigo_ritual`, `explorers_house`, `stellar_portal_structure`, ...). |
| Dragon nests | Set `ignivorusSpawningEnabled` and `varasuchusSpawningEnabled` to `false` (removes both roosts everywhere, Stellar Hollow included). Delete `kubejs/data/saintsdragons/tags/worldgen/biome/has_igni_roost.json` and the two roost entries in `config/structurify.json`. Keep `ivy_house` and `draconian_nucleus`. The ambush and ritual still spawn their dragons through `ManagedSpawner`. |
| Hook | Inferred: filter `ChunkGeneratorStructureState.possibleStructureSets` per dimension from a `ServerLevel.<init>` mixin, using an allowlist in `datapacks/avaloria_core/data/avaloria/structure_limits.json` (`only_in`). `/locate` and Explorer's Compass then report not found. Changes need a restart (mirrors saintsdragons' `ChunkGeneratorStructureStateMixin`). |
| Reading the list | Inferred: read `avaloria:structure_limits.json` from `server.getResourceManager()` when each level is built, not through a reload listener, so `/reload` can't suggest it applied (mirrors `BossData.SingleFileLoader`: top pack wins, missing or broken = no limits). |
| Hook point | Inferred: `@Redirect` of the `ensureStructuresGenerated()` call in `ServerLevel.<init>` instead of `@Inject`, because Forge's Mixin 0.8.5 refuses non-RETURN injects in constructors (found in the headless test). |
## Steps

- [x] Core mod: block listed structures in listed dimensions, from a JSON list in `datapacks/avaloria_core/`.
- [ ] Remove the `foolish:ashen_temple` and `foolish:kappa_kolosseum` biome overrides from `config/structurify.json`.
- [ ] Set `ignivorusSpawningEnabled` and `varasuchusSpawningEnabled` to `false` in `config/saintsdragons/server/spawning.toml`. Confirm the Varasuchus ambush and the Ignivorus ritual still spawn their dragons.
- [ ] Check that no recipe or quest needs loot or blocks found only in a removed nest.
- [ ] On a new world, `/locate` each of the eight structures in `foolish:stellar_hollow` (present) and `minecraft:overworld` (absent), and each nest (absent). Check that Explorer's Compass does not hang searching for a blocked one.
- [ ] Headless smoke test.
- [ ] Update feature doc, feature map, docs index, structure-biome-compat doc and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `datapacks/avaloria_core/`
- `config/structurify.json`, `config/saintsdragons/server/spawning.toml`
- `kubejs/data/saintsdragons/tags/worldgen/biome/`
- `docs/features/structure-limits.md`

## Notes

- 2026-11-28: Cause of overworld spawns: `config/biome_replacer.properties` puts Stellar Hollow biomes in the overworld (`windswept_hills` to `storm_jungle`, birch forests to `overgrowth` and `sacilite_bloom`, deserts and badlands to `sands_of_time`, `forest` to `scarlet_fields`), so their structures follow. The biomes are shared with the Stellar Hollow, so a biome tag cannot separate the two; the limit has to be by dimension.
- 2026-11-28: `config/structurify.json` replaces the biome lists of Ashen Temple (mountains) and Kappa Kolosseum (swamps). Their own biomes are not in those tags, so they probably don't generate in the Stellar Hollow at all today. Verify.
- 2026-11-28: Likely cause of empty nests: `boss_filter.js` cancels Varasuchus and Ignivorus spawns that the pack didn't start, including the ones placed with the structure.
- 2026-11-28: Rejected: removing the Biome Replacer rules, which would change overworld terrain.
- 2026-11-28: Chunks already generated keep their structures.
- 2026-12-20: Correction: Structurify adds `whitelisted_biomes` to the default biomes, so Ashen Temple and Kappa Kolosseum do generate in the Stellar Hollow; the overrides only add overworld spots.
- 2026-12-20: Which structures: chose the eight boss structures over all Hollow-biome Foolish structures (more thematic, less overworld variety).
- 2026-12-20: Nests: chose the saintsdragons spawning toggles over blocking the roosts only in the overworld through the core mod list.
