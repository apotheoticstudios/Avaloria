# Feature map

Every file and folder in this repo that is **custom to Avaloria**: written or edited by the team, rather than shipped unchanged by a mod. Third-party mod jars and the insides of resource packs are left out on purpose.

Each feature name below (kebab-case) is the name to use for its doc (`docs/features/<feature-name>.md`), its CHANGELOG entries and its commit prefix. See [AGENTS.md](../AGENTS.md).

Paths are repo-relative. `DP/` = `datapacks/`, `RP/` = `resourcepacks/` (both loaded by [packfinder](features/packfinder.md)). New logic goes in the Avaloria mods (`mod-src/`), data in `DP/`. Older logic and data are in `kubejs/`. For what each pack and data folder *does* and its file format, see [data-map.md](data-map.md).

---

## Our own mods

| Feature | Source in repo | Jar | Hooked from |
| --- | --- | --- | --- |
| core | `mod-src/avaloria/` (Java, Gradle, own README/CHANGELOG; Mixin config `src/main/resources/avaloria.mixins.json`, mixins in `.../mixin/`). Shared code and run-pack's command listener (`remote/`). Other mods and datapacks build on it. | `mods/avaloria-1.0.0.jar` | none (loaded by Forge) |
| mod-template | `mod-src/_template/` (placeholders + `new-mod.sh`; scaffolds a mod, `--dev` for a dev-only one). Not a mod itself, no jar. | none | none |
| packfinder | `mod-src/packfinder/` (Java). Loads every pack in `resourcepacks/` and `datapacks/`, ordered by `config/packfinder/resourcepack_order.json`. | `mods/packfinder-1.4.0.jar` | none (loaded by Forge) |
| mod-publishing | `publish.sh` (builds and uploads every `mod-src/` mod and in-house pack with a `curseforge_project_id`), `python/publish/` (zips packs), `pack.properties`, `README.md` and `CHANGELOG.md` in each published `avaloria_*` pack (none yet). Not a mod, no jar. | none | `curseforge_project_id` in `mod-src/<mod>/gradle.properties` and `<pack>/pack.properties` |

## Mechanics

| Feature | Path | What it does |
| --- | --- | --- |
| compat | `DP/avaloria_compat/` | Compatibility fixes for third-party mods' data: structure `.nbt` and template pool overrides, advancements, a `pack.mcmeta` filter. |
| compat | `RP/avaloria_compat/` | Client asset fixes, and a `pack.mcmeta` filter that hides broken models. |
| kubejs | `kubejs/startup_scripts/`, `kubejs/server_scripts/`, `kubejs/client_scripts/` | Potion stacking, armor recipes and tiers, potion and misc recipes, durability, boss crafting and the ending (`boss_progression/`), JEI hiding. |
| potions | `kubejs/server_scripts/potions.js`, `kubejs/startup_scripts/potion_stacking.js`, `kubejs/POTION_RECIPES.txt`, `DP/avaloria_core/data/avaloria/tags/items/potion_ferments.json`, `mod-src/avaloria/.../compat/jei/PotionInfoJei.java` (JEI pages, text in the core mod `en_us.json`) | Crafted potions: raw recipe, smithing upgrades (gold, diamond), splash/lingering conversions, whole-stack fermenting with `#avaloria:potion_ferments`, offhand growth; JEI info pages. |
| kubejs | `kubejs/data/`, `kubejs/assets/` | Biome modifiers, spawn and structure biome tags, placed features, structure sets, `stellarity` functions, Curios slots; leather armor textures. |
| boss-progression | `mod-src/avaloria/.../bossprogression/` (Java, in the core mod), `DP/avaloria_core/` (pack files `pack.mcmeta`, `pack.properties`, `README.md`, `CHANGELOG.md`; data in `data/avaloria/`) | Boss spawn filter, managed spawner, kill record advancements, Bad Omen ambushes, boss bars, Ink Membrane, beast pit summons, Ignivorus ritual, `/checkbiometags`, `/avaloria ambush`, data loaders. |
| dimension-locks | `mod-src/avaloria/.../dimensionlocks/` (Java, in the core mod), `DP/avaloria_core/data/avaloria/dimension_locks/` | Refuses travel into a dimension without given advancements (shared `Requirements`; creative/spectator exempt). Stellar Hollow: `avaloria:beat_ignathos`; the Nether: nether-gate. |
| boss-guidance | `mod-src/avaloria/.../bossguidance/` (Java, in the core mod), `DP/avaloria_core/data/avaloria/boss_guidance/`, guidance rewards in `config/ftbquests/quests/chapters/` | After a boss stage, a title, sound and chat line say what to do next (`/avaloria guidance`, run by invisible quest rewards; once per player, per-player requirements, skipped during the ending). |
| nether-gate | `DP/avaloria_core/data/avaloria/dimension_locks/the_nether.json`, Nether quest `432874174B22DA10` in `config/ftbquests/quests/chapters/act_2.snbt` | Dimension lock: the Nether needs 1 of `avaloria:beat_raevyx` / `avaloria:beat_varasuchus`, per player. |
| boss-credit | `mod-src/avaloria/.../bossprogression/BossCredit.java`, `PendingCredit.java`, `DeathSceneCredit.java`, `data/BossCreditSettings.java` (Java, in the core mod), `DP/avaloria_core/data/avaloria/boss_credit.json`, boss tasks in `config/ftbquests/quests/chapters/` | Credits every player who damaged a tracked boss (pets, mounts, projectiles; offline players on login) with its kill record and `direct_awards`; also when the two Azazels end their death scenes. |
| boss-balance | `mod-src/avaloria/.../bossbalance/`, `.../mixin/bossbalance/` (Java, in the core mod), `DP/avaloria_core/data/avaloria/boss_tuning/` | Boss immunities, dodges and dropped hits removed; boss health, armor and per-attack damage on one curve; `/bossbalance probe`. In-game checks open: [todo](todo/boss-balance-rebalance.md). |
| scrapping | `mod-src/avaloria/.../scrapping/` and `.../compat/jei/ScrappingJei.java` (Java, in the core mod), `DP/avaloria_core/data/avaloria/recipes/scrapping.json`, `DP/avaloria_core/data/avaloria/tags/items/scrappable/`, `DP/avaloria_core/data/minecraft/tags/point_of_interest_type/acquirable_job_site.json`, `python/scrapping/generate_scrappable_tags.py` | Armor + hammer → scrap bundle worth less than the armor cost (`avaloria:scrapping`, `avaloria:scrap_bundle`), JEI display; removes armorer villagers. |
| jei-compat | `mod-src/avaloria/.../compat/jei/` (Java, in the core mod) | JEI plugin `avaloria:jei` with one module per feature; the Foundry module adds the "+" transfer button and catalyst to Monster Expansion's 5x5 Foundry; also scrapping recipes and potion info pages. |
| structure-limits | `mod-src/avaloria/.../structurelimits/`, `.../mixin/ServerLevelMixin.java`, `.../mixin/ChunkGeneratorStructureStateAccessor.java` (Java, in the core mod), `DP/avaloria_core/data/avaloria/structure_limits.json`, `config/saintsdragons/server/spawning.toml` (`ignivorusSpawningEnabled`, `varasuchusSpawningEnabled`), `config/structurify.json` | Keeps the eight Foolish boss structures in `foolish:stellar_hollow` only (`only_in` allowlist, applied when each level is built); turns off the Ignivorus and Varasuchus roosts. |
| structure-biome-compat | `python/worldgen/generate_structure_biome_compat.py`, `kubejs/structure_biome_compat_manifest.json` | Generates biome tags and structure overrides in `kubejs/data/` so structures follow Biome Replacer's swaps. |
| villager-qol | `mod-src/avaloria/.../villagerqol/` (Java, in the core mod), `config/trade_cycling-client.toml`, `mods/trade-cycling-forge-1.20.1-1.0.7.jar` (via `mods.json`) | Villager pickup and placing (`avaloria:villager`), persistent converted and structure zombie villagers; Trade Cycling rerolls the offers of villagers nobody has traded with. |
| ftb-quests | `config/ftbquests/quests/`, `defaultconfigs/ftbquests/`, `defaultconfigs/ftblibrary/`, `defaultconfigs/ftbxmodcompat/`, `DP/avaloria_core/data/avaloria/{tags/items,advancements}/starforge/` | Quest book; Starforge proof tags and advancements. |

## Configs and tooling

| Feature | Path | What it does |
| --- | --- | --- |
| fetch | `fetch.sh`, `mods.json`, `tools/fetch/` (Rust), `THIRD_PARTY_NOTICES.md` | Downloads and verifies `mods/` and `resourcepacks/` from the manifest; `--generate` rewrites it. |
| resource-packs | `RP/*.zip`, `RP/[No Glow Version] More Armor Trim Materials/` | Third-party resource packs: fetched into `RP/` and loaded from there by packfinder. |
| packfinder | `config/packfinder/resourcepack_order.json` | Resource pack priority and exclusions. |
| mod-configs | `config/`, `defaultconfigs/` | Mod settings. |
| item-stats | `config/the_config_of_alexandria/` (`items/`, `entities/`, `settings/dev_team.json`, `.cache/`), `mods/the_config_of_alexandria-1.2.12-1.20.1.jar` (via `mods.json`), `python/item-stats/` (`targets.json`, `apply_targets.py`), `mod-src/avaloria/.../itemstats/` and `.../mixin/itemstats/TrimEffectsMixin.java` (Java, in the core mod) | Per-item attribute values (armor, toughness, knockback resistance, weapon damage and speed) with The Config of Alexandria. |
| main-menu | `config/fancymenu/`, `config/drippyloadingscreen/` | Title screen and loading screen. _todo_ doc. |
| shaderpacks | `shaderpacks/` | Shader packs and their settings. _todo_ doc. |
| curseforge-export | `user-prefs.json` | The CurseForge app's export file selection, used to build releases. |
| run-pack | `run-pack.sh`, `tools/run_pack/` (Rust), `mod-src/avaloria/.../remote/` (listener) | Launches the client from the shell (offline), runs `--headless` smoke tests (AGENTS.md rule 7), and runs commands in its single-player world (`--send`/`--console`/`--run`). |
| agent-commands | `.claude/commands/`, `.claude/settings.json`, `AGENTS.md`, `CLAUDE.md` | Contributor rules and Claude Code slash commands (`/resolve`). |

## Research notes

None yet. Notes go in [audits/](audits/), one line each here.
