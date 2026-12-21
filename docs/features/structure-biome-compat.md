# structure-biome-compat

Generator that keeps structures spawning after Biome Replacer swaps biomes: for every structure that accepts a replaced biome, it makes the replacement biome eligible too.

## Files

- `python/worldgen/generate_structure_biome_compat.py`: the generator.
- `kubejs/structure_biome_compat_manifest.json`: its output manifest; `generated_files` lists every file it wrote.
- `kubejs/data/*/tags/worldgen/biome/`, `kubejs/data/*/worldgen/structure/`: generated files (only those listed in the manifest).

## How it works

```
python3 python/worldgen/generate_structure_biome_compat.py
```

Run from anywhere; the instance root defaults to two folders above the script. It reads the active Biome Replacer rules, vanilla 1.20.1 data (downloaded from Mojang's version manifest), every jar in `mods/` and the zips in `datapacks/`. Structures that use a biome tag get a small additive tag file (`"replace": false`). Structures that hard-code biome IDs get a full structure override whose only change is pointing at a generated `kubejs:biome_replacer_structure_compat/...` tag. It first deletes the files the previous manifest lists, so output is deterministic.

`SKIPPED_STRUCTURES` names structures the generator leaves alone because the pack turns them off: `saintsdragons:ignivorus_roost` and `saintsdragons:varasuchus_roost` ([structure-limits](structure-limits.md)). The Foolish boss structures still get their tags; [structure-limits](structure-limits.md) keeps them out of the overworld by dimension instead.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `--instance` | command line | repo root | Instance folder to read and write |

## Changes

- 2026-12-20: Added `SKIPPED_STRUCTURES` (the two saintsdragons roosts, turned off by [structure-limits](structure-limits.md)). Deleted `kubejs/data/saintsdragons/tags/worldgen/biome/has_igni_roost.json` and removed it, its `tag_additions` entry and the `saintsdragons:ignivorus_roost` `structure_additions` entry from the manifest by hand (counts adjusted), matching what the skip list makes the generator write. The generator was not rerun (it downloads vanilla data and would pick up unrelated mod changes).

- 2026-12-20: Reads datapack zips from `datapacks/` instead of `config/paxi/datapacks/` ([packfinder migration](packfinder.md#changes)). Checked that `resource_archives()` lists `datapacks/dont-unzip-more-armor-trims-datapack.zip` after the mod jars; the generator was not rerun.
- 2026-11-28: Moved from `tools/` to `python/worldgen/` (template layout: Python in `python/<area>/`, Rust in `tools/`). The default instance root now goes up two folders instead of one. Not rerun after the move.

## Gotchas

- Rerun after adding or removing a structure mod, or after changing Biome Replacer's rules.
- Datapack folders in `datapacks/` (as opposed to zips) are not scanned.
