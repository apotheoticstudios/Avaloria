# python/

Helper and generator scripts, one folder per area (`python/<area>/`). Run them from the instance root. Each script belongs to a feature: list it in that feature doc's **Files** section and in [../docs/feature-map.md](../docs/feature-map.md).

- `item-stats/`: `apply_targets.py` and `targets.json`, the item stat targets written into The Config of Alexandria's files ([item-stats](../docs/features/item-stats.md)).
- `publish/`: the shared Gradle project `publish.sh` uses to zip and upload in-house packs ([mod-publishing](../docs/features/mod-publishing.md)).
- `scrapping/`: `generate_scrappable_tags.py`, the `avaloria:scrappable/<tier>` item tags from `kubejs/server_scripts/armor.js` ([scrapping](../docs/features/scrapping.md)).
- `worldgen/`: `generate_structure_biome_compat.py`, structure biome tags for Biome Replacer ([structure-biome-compat](../docs/features/structure-biome-compat.md)).
