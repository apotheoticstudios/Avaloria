# packfinder-migrate-from-paxi

Replace Paxi with our own packfinder mod, so the in-house packs live in the template's `datapacks/` and `resourcepacks/` folders and third-party resource packs are loaded straight from `resourcepacks/`. That removes the second, out-of-date copy of each resource pack in `config/paxi/resourcepacks/` (see [paxi](../features/paxi.md#gotchas)).

- **Feature:** `packfinder` ([doc](../features/packfinder.md))
- **Added:** 2026-11-28
- **Progress:** 0/11 (keep in sync with the row in [../TODO.md](../TODO.md))

## Steps

- [ ] Check that the packs in `resourcepacks/` (the CurseForge-updated versions) are the ones to ship, and that the older copies in `config/paxi/resourcepacks/` hold nothing that isn't also in `resourcepacks/` (e.g. `Os' Colorful Grasses (Short).zip` is only in Paxi's folder).
- [ ] Move `config/paxi/datapacks/avaloria_compat/` to `datapacks/avaloria_compat/` and `config/paxi/resourcepacks/avaloria_compat/` to `resourcepacks/avaloria_compat/` (`git mv`).
- [ ] Move the third-party datapack `dont-unzip-more-armor-trims-datapack` to `datapacks/`; pick zip or folder, not both. Do the same for the `[No Glow Version] More Armor Trim Materials` resource pack.
- [ ] Write `config/packfinder/resourcepack_order.json` (and `datapack_order.json` if any packs share paths), carrying over any priorities that matter from the Paxi setup.
- [ ] Build packfinder (`cd mod-src/packfinder && ./gradlew build`), remove `packfinder` from `SKIP_MODS` in `publish.sh`, and add `!mods/packfinder-*.jar` back to `.gitignore`.
- [ ] Remove Paxi (`mods/Paxi-1.20-Forge-4.0.jar`) in the CurseForge app, and YUNG's API if no other mod needs it. Delete `config/paxi/`.
- [ ] `./fetch.sh --generate` and commit `mods.json` (adds `packfinder-1.4.0.jar` as `repo`, drops Paxi).
- [ ] Point `python/worldgen/generate_structure_biome_compat.py` at `datapacks/` instead of `config/paxi/datapacks/`.
- [ ] Headless smoke test (`./run-pack.sh --headless --world "<save>"`): `[PackFinder]` lines in `logs/latest.log`, no missing-pack warnings, the compat datapack overrides apply (`/datapack list`).
- [ ] Test in a running client: resource packs listed and in order (F3+T), the compat resource pack filters still hide the broken models.
- [ ] Update docs: delete `docs/features/paxi.md` and its index row, update packfinder.md, resource-packs.md, core.md, data-map.md, feature-map.md, README.md, AGENTS.md ("Where things go"), `publish.sh` (`DP`/`RP`), and the CHANGELOG.

## Files

- `config/paxi/`
- `datapacks/`, `resourcepacks/`
- `config/packfinder/resourcepack_order.json`
- `mod-src/packfinder/`, `mods/packfinder-1.4.0.jar`
- `mods.json`, `.gitignore`, `publish.sh`
- `python/worldgen/generate_structure_biome_compat.py`
- `docs/features/paxi.md`, `docs/features/packfinder.md`, `docs/features/resource-packs.md`, `docs/features/core.md`, `docs/data-map.md`, `docs/feature-map.md`, `docs/README.md`, `README.md`, `AGENTS.md`

## Notes

- 2026-11-28: The repo moved to the modpack template layout with Paxi kept as the loader. packfinder's source came from the template, but its jar was left out of `mods/` and out of `publish.sh`, because it would load alongside Paxi and force on the unused zips in `resourcepacks/`.
- 2026-12-20: packfinder 1.4.0 installed next to Paxi ahead of the rest of these steps: jar in `mods/`, `!mods/packfinder-*.jar` in `.gitignore`, `repo` entry in `mods.json`. It stays in `SKIP_MODS` in `publish.sh`, because upstream publishes it. `config/packfinder/resourcepack_order.json` excludes all 30 `resourcepacks/` zips as duplicates of Paxi's packs; drop those entries when Paxi's copies go.
- 2026-11-28: Paxi loads the compat packs above mod data. packfinder puts its packs above all other selected packs too, so overrides should keep working, but check the KubeJS data (`kubejs/data/`) against `avaloria_compat` for shared paths.
