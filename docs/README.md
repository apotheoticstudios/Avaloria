# Contributor docs

Backend/feature docs for contributors and agents. Not a player guide. Rules: [AGENTS.md](../AGENTS.md). New docs start from [_template.md](_template.md).

- **[feature-map.md](feature-map.md):** every custom file and folder in the repo, grouped by feature. Start here to find where something lives.
- **[data-map.md](data-map.md):** what each datapack and data folder does and its format (overrides vs new content).
- **`features/<feature-name>.md`:** one deep-dive doc per feature.
- **`audits/`:** research notes and analyses that are not tied to one feature's doc.
- **[TODO.md](TODO.md):** open multi-step work, with date added and progress. Each todo's plan lives in `todo/`; workflow in [todo/README.md](todo/README.md).

## Feature index

One row per feature. Name = doc filename = CHANGELOG/commit prefix. Paths and details are in [feature-map.md](feature-map.md).

| Feature | Doc | Main path |
| --- | --- | --- |
| core | [features/core.md](features/core.md) | `mod-src/avaloria/` (includes Beyond Bosses 2 server compatibility) |
| mod-template | [features/mod-template.md](features/mod-template.md) | `mod-src/_template/` |
| compat | [features/compat.md](features/compat.md) | `datapacks/avaloria_compat/`, `resourcepacks/avaloria_compat/` |
| packfinder | [features/packfinder.md](features/packfinder.md) | `mod-src/packfinder/`, `mods/packfinder-1.4.0.jar`, `config/packfinder/` |
| kubejs | [features/kubejs.md](features/kubejs.md) | `kubejs/` |
| potions | [features/potions.md](features/potions.md) | `kubejs/server_scripts/potions.js`, `datapacks/avaloria_core/data/avaloria/tags/items/potion_ferments.json` |
| boss-progression | [features/boss-progression.md](features/boss-progression.md) | `mod-src/avaloria/.../bossprogression/`, `datapacks/avaloria_core/` |
| boss-credit | [features/boss-credit.md](features/boss-credit.md) | `mod-src/avaloria/.../bossprogression/BossCredit.java`, `datapacks/avaloria_core/data/avaloria/boss_credit.json` |
| boss-balance | [features/boss-balance.md](features/boss-balance.md) | `mod-src/avaloria/.../bossbalance/`, `datapacks/avaloria_core/data/avaloria/boss_tuning/` |
| dimension-locks | [features/dimension-locks.md](features/dimension-locks.md) | `mod-src/avaloria/.../dimensionlocks/`, `datapacks/avaloria_core/data/avaloria/dimension_locks/` |
| boss-guidance | [features/boss-guidance.md](features/boss-guidance.md) | `mod-src/avaloria/.../bossguidance/`, `datapacks/avaloria_core/data/avaloria/boss_guidance/` |
| nether-gate | [features/nether-gate.md](features/nether-gate.md) | `datapacks/avaloria_core/data/avaloria/dimension_locks/the_nether.json` |
| scrapping | [features/scrapping.md](features/scrapping.md) | `mod-src/avaloria/.../scrapping/`, `datapacks/avaloria_core/data/avaloria/recipes/scrapping.json` |
| jei-compat | [features/jei-compat.md](features/jei-compat.md) | `mod-src/avaloria/.../compat/jei/` |
| structure-limits | [features/structure-limits.md](features/structure-limits.md) | `mod-src/avaloria/.../structurelimits/`, `datapacks/avaloria_core/data/avaloria/structure_limits.json` |
| villager-qol | [features/villager-qol.md](features/villager-qol.md) | `mod-src/avaloria/.../villagerqol/`, `config/trade_cycling-client.toml` |
| structure-biome-compat | [features/structure-biome-compat.md](features/structure-biome-compat.md) | `python/worldgen/` |
| ftb-quests | [features/ftb-quests.md](features/ftb-quests.md) | `config/ftbquests/`, `defaultconfigs/ftbquests/` |
| main-menu | _todo_ | `config/fancymenu/`, `config/drippyloadingscreen/` |
| shaderpacks | _todo_ | `shaderpacks/` |
| curseforge-export | _todo_ | `user-prefs.json` |
| mod-publishing | [features/mod-publishing.md](features/mod-publishing.md) | `publish.sh`, `python/publish/`, `*/pack.properties` |
| item-stats | [features/item-stats.md](features/item-stats.md) | `config/the_config_of_alexandria/items/` |
| fetch | [features/fetch.md](features/fetch.md) | `fetch.sh`, `mods.json`, `tools/fetch/` |
| run-pack | [features/run-pack.md](features/run-pack.md) | `run-pack.sh`, `tools/run_pack/`, `mod-src/avaloria/.../remote/` |
| resource-packs | [features/resource-packs.md](features/resource-packs.md) | `resourcepacks/` |
| mod-configs | [features/mod-configs.md](features/mod-configs.md) | `config/` |
| agent-commands | [features/agent-commands.md](features/agent-commands.md) | `.claude/commands/` |

Rows marked _todo_ have no feature doc yet. Write the doc the next time you touch that feature, and replace _todo_ with a link.
