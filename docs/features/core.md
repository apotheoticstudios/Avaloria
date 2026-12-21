# core

The core mod (`avaloria`). Shared code that the other Avaloria mods build on goes in the mod; data and tuning it reads go in a datapack in `datapacks/` ([packfinder](packfinder.md)). It also hosts run-pack's single-player command listener.

## Files

- `mod-src/avaloria/`: the mod (Java, Gradle, own README/CHANGELOG). Scaffolded from [mod-template](mod-template.md).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/Avaloria.java`: `@Mod` entry point. On the client, registers `DevRcon`'s server start/stop listeners.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/remote/`: run-pack's command listener (`DevRcon`, `RconListener`). See [run-pack](run-pack.md#on-demand-commands).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/`: boss progression, see [boss-progression](boss-progression.md). Registered from the constructor (`BossProgression.register`).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/scrapping/`: scrapping (recipe, scrap bundle, costs) and armorer removal, see [scrapping](scrapping.md). Registered from the constructor (`Scrapping.register`).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/dimensionlocks/`: dimension locks, see [dimension-locks](dimension-locks.md). Registered from the constructor (`DimensionLocks.register`).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossguidance/`: boss guidance popups, see [boss-guidance](boss-guidance.md). Registered from the constructor (`BossGuidance.register`).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/villagerqol/`: villager pickup (`avaloria:villager`) and persistent zombie villagers, see [villager-qol](villager-qol.md). Registered from the constructor (`VillagerQol.register`).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/compat/jei/`: the JEI plugin `avaloria:jei`, see [jei-compat](jei-compat.md). Found by JEI, not registered from the constructor.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossbalance/`: boss balance, see [boss-balance](boss-balance.md). Registered from the constructor (`BossBalance.register`).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/structurelimits/`: structure limits, see [structure-limits](structure-limits.md). Called from `mixin/ServerLevelMixin`.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/mixin/`: all of the core mod's mixins (see [Mixins](#mixins)).
- `mod-src/avaloria/src/main/resources/avaloria.mixins.json`: the Mixin config listing them.
- `mod-src/avaloria/settings.gradle`: plugin repositories (Forge, Sponge) and the MixinGradle plugin mapping.
- `mod-src/avaloria/build.gradle`, `mod-src/avaloria/gradle.properties`, `mod-src/avaloria/src/main/resources/META-INF/mods.toml`: build and optional dependencies (JEI and Monster Expansion, compile-only, for [jei-compat](jei-compat.md); Saints Dragons, Cult of Azazel, GeckoLib and Architectury, compile-only, for [boss-balance](boss-balance.md)).
- `datapacks/avaloria_core/`: the core mod's datapack (data in `data/avaloria/`), with `pack.properties`, `README.md` and `CHANGELOG.md` for [mod-publishing](mod-publishing.md).
- `mods/avaloria-1.0.0.jar`: built jar (tracked; `repo` in `mods.json`).

## How it works

Forge loads the mod from `mods/`. The constructor registers [boss-progression](boss-progression.md) and logs `avaloria loaded`. On a client it also registers the dev command listener, which stays off unless run-pack set `AVALORIA_RCON` ([run-pack](run-pack.md)).

The core mod's data lives in `datapacks/avaloria_core/`, next to `datapacks/avaloria_compat` ([compat](compat.md)). New IDs go in the `avaloria` namespace (`data/avaloria/...`). Overrides of another mod's files use that mod's namespace and path ([data-map](../data-map.md)).

### Mixins

Set up like [packfinder](packfinder.md)'s:

- `settings.gradle` adds the Sponge repository and maps the plugin ID `org.spongepowered.mixin` to `org.spongepowered:mixingradle`.
- `build.gradle` applies `id 'org.spongepowered.mixin' version '0.7.+'`, adds `annotationProcessor 'org.spongepowered:mixin:0.8.5:processor'`, and has a `mixin { add sourceSets.main, "${mod_id}.refmap.json"; config "${mod_id}.mixins.json" }` block. That block writes `MixinConfigs: avaloria.mixins.json` into the jar manifest and generates `avaloria.refmap.json`, which maps official names to SRG names for the production jar.
- `src/main/resources/avaloria.mixins.json`: package `io.github.soldierdonkey2.avaloria.mixin`, `defaultRequire: 1` (a mixin whose target is missing fails the launch instead of silently doing nothing). Common mixins go in `mixins`, client-only ones in `client`, dedicated-server-only ones in `server`.

Adding a mixin: put the class in the `mixin` package (a subpackage per feature is fine, listed as `sub.ClassName`), add it to `avaloria.mixins.json`, prefix handler and accessor names with `avaloria$`, and keep the logic in the feature's own package (the mixin just calls it). Forge ships Mixin 0.8.5 without MixinExtras, so don't use `@WrapOperation` and friends; in a constructor `@Inject` only works at `RETURN` (use `@Redirect` or `@ModifyArg` elsewhere). For a mixin into another mod's class, compile against the jar (`compileOnly fg.deobf(...)` as for Monster Expansion), use `@Mixin(targets = "...", remap = false)` (or `@Pseudo` if the mod is optional) and `remap = false` on members that aren't Minecraft names, so the annotation processor doesn't look for mappings that don't exist.

Current mixins: `ServerLevelMixin` and `ChunkGeneratorStructureStateAccessor` ([structure-limits](structure-limits.md)); `itemstats.TrimEffectsMixin`, a `@Pseudo` mixin into Functional Armor Trim ([item-stats](item-stats.md)); `bossbalance.*`, boss mixins ([boss-balance](boss-balance.md)).

When the core mod grows, list each package here and give each separate behaviour its own feature doc.

## Config / tunables

None yet.

## Changes

- 2026-12-20: Mixin setup copied from packfinder (MixinGradle 0.7, Mixin 0.8.5 annotation processor, `avaloria.mixins.json`, package `io.github.soldierdonkey2.avaloria.mixin`); first mixins are [structure-limits](structure-limits.md)'s. Build passes; the jar manifest has `MixinConfigs: avaloria.mixins.json` and the refmap maps `possibleStructureSets` to `f_254708_` and `ensureStructuresGenerated` to `m_254958_`. Headless test in `saves/New World`: pass, joined after 35 s, both mixins applied (see structure-limits).
- 2026-11-28: Created from the modpack template and built (`mods/avaloria-1.0.0.jar`, JDK 21). Headless load test without a world (`./run-pack.sh --headless --until 'Sound engine started'`, no saves exist): pass, ready after 26 s, `avaloria loaded` logged, 713 ERROR lines vs 756 in the previous launch, none from `avaloria`. The world join and the command listener are not tested yet.

## Gotchas

- A broken mixin (bad target, wrong descriptor) fails the launch with `Mixin apply failed avaloria.mixins.json:...` in `logs/latest.log`; check there first.
- The command listener uses client-only classes. Keep its registration inside the `Dist.CLIENT` check, or a dedicated server crashes on load.
- Build with JDK 17 or 21 (Gradle 8.8 fails on JDK 22+ with `Unsupported class file major version`; set `JAVA_HOME` to `~/.gradle/jdks/eclipse_adoptium-17-aarch64-os_x/jdk-17.0.20+8/Contents/Home` if the default JDK is newer) (`cd mod-src/avaloria && ./gradlew build`). The build copies the jar into `mods/`.
