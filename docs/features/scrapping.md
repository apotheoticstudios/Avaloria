# scrapping

Armor scrapping, and the rules that keep it from being farmed. Today scrapping itself still runs in KubeJS (`kubejs/startup_scripts/scrapping.js`, `kubejs/server_scripts/armor_helper.js`, see [kubejs](kubejs.md)); the [scrapping-rebalance](../todo/scrapping-rebalance.md) todo moves it into the core mod. The core mod already removes armorer villagers, so traded armor can't be scrapped at a profit.

## Files

- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/scrapping/Scrapping.java`: registers the feature's listeners (called from `Avaloria`'s constructor).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/scrapping/ArmorerRemoval.java`: turns armorer villagers into unemployed ones when they join a level.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/Avaloria.java`: calls `Scrapping.register`.
- `datapacks/avaloria_core/README.md`, `datapacks/avaloria_core/CHANGELOG.md`: pack notes (Scrapping section).
- `datapacks/avaloria_core/data/minecraft/tags/point_of_interest_type/acquirable_job_site.json`: removes `minecraft:armorer` from `#minecraft:acquirable_job_site`.
- `mods/avaloria-1.0.0.jar`: built jar.

## How it works

### No armorers

Two parts:

1. **No new armorers.** Unemployed villagers look for a job site among the point of interest types in `#minecraft:acquirable_job_site` (`VillagerProfession.NONE`'s `acquirableJobSite`). The datapack tag removes `minecraft:armorer` (the blast furnace POI) with Forge's `remove` list. `remove` only drops entries added by packs loaded *before* it; `avaloria_core` is placed above every mod's data by [packfinder](packfinder.md) (`/datapack list` ends with `[avaloria_compat], [avaloria_core], ...`), and no mod jar ships this tag. Blast furnaces themselves are unchanged.
2. **No existing armorers.** `ArmorerRemoval` listens to `EntityJoinLevelEvent` (server side, every join: spawned, summoned, loaded from disk, placed by a structure, cured from a zombie). For a `Villager` whose profession is `minecraft:armorer` it:
   - sets the profession to `minecraft:none` and the level to 1 (`setVillagerData`, which also drops the offers),
   - clears the offers (`setOffers(new MerchantOffers())`) and xp (`setVillagerXp(0)`),
   - erases the `job_site` and `potential_job_site` memories (not `releasePoi`, which touches the POI manager while the chunk may still be loading),
   - rebuilds the brain (`refreshBrain`). Without this the villager keeps the armorer's job behaviours, which look for blast furnaces directly and ignore the tag, and it takes the job back within a minute.
   - logs `[Scrapping] armorer <uuid> at <pos> made unemployed` (INFO).

A blast furnace an armorer had claimed stays marked as taken in the POI manager; no profession can use it anyway.

Other armor sellers stay open on purpose (see [the todo's decision](../todo/scrapping-remove-armorer-villagers.md) until it closes, then the Changes entry below): leatherworkers (leather armor), Ivy (`data/saintsdragons/ivy_trades/default.json`, iron pieces or a diamond chestplate for dragon eggs) and the Cult of Azazel netherite trader (`data/netherman/loot_tables/gameplay/trader_netherite.json`, diamond pieces). No quest, script or config in the repo refers to armorers or their trades.

## Config / tunables

None.

## Changes

- 2026-12-20: Armorers removed ([todo](../todo/scrapping-remove-armorer-villagers.md)): POI tag `remove` plus the join-time conversion. Headless test with `./run-pack.sh --headless --world "New World" --keep-running` and `--send` (joined after 144 s, then 114 s; 764 ERROR lines, same as before, none from `avaloria`): `/datapack list` has `[avaloria_core]` after every `mod:` pack; `/summon` of a level 3 armorer with an offer and 50 xp gives `{profession: "minecraft:none", level: 1}`, no `Offers`, `Xp` 0, and the log line. Next to a blast furnace for 2 minutes of daytime ticks, the converted villager and a fresh unemployed one both stayed unemployed with empty brain memories. A first build without `refreshBrain` failed this: the converted villager became an armorer again. Control: an unemployed villager in range of a smoker became a butcher, so job acquisition itself ran.

## Gotchas

- The conversion runs on every join, so an armorer can't come back from any source, but a mod that sets a villager's profession to armorer *after* it joined (no such mod known) would keep it until the next chunk reload.
- If a mod or pack loaded above `avaloria_core` adds `minecraft:armorer` to `#minecraft:acquirable_job_site` again, new villagers can take the job; the join-time conversion then only catches them after a reload.
