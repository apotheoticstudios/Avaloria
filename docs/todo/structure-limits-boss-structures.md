# structure-limits-boss-structures

Stop Foolish boss structures generating in the overworld, and remove the empty dragon nests.

- **Feature:** `structure-limits` (new; create `docs/features/structure-limits.md`)
- **Added:** 2026-11-28
- **Progress:** 0/7 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Which Foolish structures count.** Recommended: the eight quest bosses' structures (`foolish:scarlant_colony`, `ashen_temple`, `archaic_library`, `abandoned_bunker`, `kappa_kolosseum`, `sacilite_palace`, `thunder_tower`, `plateau_garden`) plus any other structure holding one of those bosses (check `foolish:sacilic_den`). Decide separately on minor arenas such as `rattling_arena` and `wendigo_ritual`.
- **Which dragon structures go.** Recommended: remove `saintsdragons:ignivorus_roost` and `saintsdragons:varasuchus_roost`; keep `ivy_house` (dragon merchant) and `draconian_nucleus`.

## Steps

- [ ] Core mod: block listed structures in listed dimensions, from a JSON list in `config/paxi/datapacks/avaloria_core/`.
- [ ] Remove the `foolish:ashen_temple` and `foolish:kappa_kolosseum` biome overrides from `config/structurify.json`.
- [ ] Set `ignivorusSpawningEnabled` and `varasuchusSpawningEnabled` to `false` in `config/saintsdragons/server/spawning.toml`. Confirm the Varasuchus ambush and the Ignivorus ritual still spawn their dragons.
- [ ] Check that no recipe or quest needs loot or blocks found only in a removed nest.
- [ ] On a new world, `/locate` each of the eight structures in `foolish:stellar_hollow` (present) and `minecraft:overworld` (absent), and each nest (absent). Check that Explorer's Compass does not hang searching for a blocked one.
- [ ] Headless smoke test.
- [ ] Update feature doc, feature map, docs index, structure-biome-compat doc and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `config/paxi/datapacks/avaloria_core/`
- `config/structurify.json`, `config/saintsdragons/server/spawning.toml`
- `kubejs/data/saintsdragons/tags/worldgen/biome/`
- `docs/features/structure-limits.md`

## Notes

- 2026-11-28: Cause of overworld spawns: `config/biome_replacer.properties` puts Stellar Hollow biomes in the overworld (`windswept_hills` to `storm_jungle`, birch forests to `overgrowth` and `sacilite_bloom`, deserts and badlands to `sands_of_time`, `forest` to `scarlet_fields`), so their structures follow. The biomes are shared with the Stellar Hollow, so a biome tag cannot separate the two; the limit has to be by dimension.
- 2026-11-28: `config/structurify.json` replaces the biome lists of Ashen Temple (mountains) and Kappa Kolosseum (swamps). Their own biomes are not in those tags, so they probably don't generate in the Stellar Hollow at all today. Verify.
- 2026-11-28: Likely cause of empty nests: `boss_filter.js` cancels Varasuchus and Ignivorus spawns that the pack didn't start, including the ones placed with the structure.
- 2026-11-28: Rejected: removing the Biome Replacer rules, which would change overworld terrain.
- 2026-11-28: Chunks already generated keep their structures.
