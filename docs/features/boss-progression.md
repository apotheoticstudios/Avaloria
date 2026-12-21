# boss-progression

Controls how bosses enter the world: blocks their natural spawns, starts Bad Omen ambushes for the next boss in the progression, summons Luminous beasts from a beast pit, and runs the Ignivorus ritual. Lives in the core mod (`avaloria`) and its datapack `datapacks/avaloria_core/`; ported from the KubeJS scripts `boss_filter.js` and `beast_summoning.js` ([todo](../todo/boss-progression-port-to-core.md)).

## Files

- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/BossProgression.java`: registers the listeners below (called from the core mod's constructor).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/data/`: datapack records and loaders (`BossData`, `Ambush`, `BeastSummon`, `BossRestrictions`, `AmbushSettings`, `BiomeRule`, `Requirements`).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/BossKilledTrigger.java`: advancement criterion `avaloria:boss_killed`.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/KillRecords.java`: the kill record trigger and record lookups. Who gets credit: `BossCredit.java` ([boss-credit](boss-credit.md)).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/SpawnFilter.java`: the spawn filter.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/ManagedSpawner.java`: spawns a boss past the filter (was `global.spawnCustomBoss`).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/AmbushManager.java`: ambush check, countdown and spawn; Ink Membrane.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/BossBars.java`: boss health bars.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/TickScheduler.java`: delayed tasks (countdowns).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/BeastPit.java`: beast pit summons, the Ignivorus ritual, the position search and the summon cinematic.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/BossCommands.java`: `/avaloria ambush <player> [now]` and `/checkbiometags`.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/KubeJsRecordMigration.java`: imports the old KubeJS kill records.
- `datapacks/avaloria_core/data/avaloria/ambushes/*.json`, `beast_summons/*.json`, `boss_restrictions.json`, `ambush_settings.json`: the lists and numbers below.
- `datapacks/avaloria_core/data/avaloria/advancements/beat_*.json`: hidden kill record advancements.
- `datapacks/avaloria_core/pack.mcmeta`, `pack.properties`, `README.md`, `CHANGELOG.md`: the pack.

## How it works

The sections below were written from the two scripts (now deleted) and say where the core mod differs; message strings are exact. The port keeps the behaviour unchanged except where a section says otherwise. Every listener is registered in `BossProgression.register`.

### Data (core mod)

`BossData` registers five reload listeners (`AddReloadListenerEvent`), so `/reload` re-reads everything:

- `data/<ns>/ambushes/<name>.json`, one ambush boss each: `boss`, `biome`, `requires` and `requires_any` (see [Requirements](#requirements-core-mod)), `stage`, `color` (a boss bar colour), `placement` (`ground` default, or `above_canopy` for Skyvern).
- `data/<ns>/beast_summons/<name>.json`, one beast pit summon each: `entity`, `bait`, optional `catalyst`, `biome`, `radius`, `in_water`, `padding`.
- `data/avaloria/boss_restrictions.json`: `banned`, `ritual_only`, `variants` (`{"rare": ..., "normal": [...]}`, the Luminous pairs) and `variant_unlock_range` (`horizontal` 128, `vertical` 64).
- `data/avaloria/ambush_settings.json`: see Config.
- `data/avaloria/boss_credit.json`: `direct_awards`, see [boss-credit](boss-credit.md).

Biome rules are an ID or, with `#`, a tag (`BiomeRule`). Entries that fail to parse are skipped with a warning naming the file; a missing single file falls back to defaults. The ambush boss list is the set of `boss` fields.

### Requirements (core mod)

`bossprogression/data/Requirements` is the one record for "which advancements does a player need", shared by every data file that gates something on progress. Ambushes and [dimension-locks](dimension-locks.md) use it; boss guidance is meant to reuse it ([boss-guidance-title-popups](../todo/boss-guidance-title-popups.md)) rather than add its own. Two optional fields, inlined into the owning JSON object:

```json
"requires": ["avaloria:beat_skyvern"],
"requires_any": {"count": 1, "of": ["avaloria:beat_red_mummy", "avaloria:beat_arid_yeti"]}
```

- `requires`: advancement IDs the player must all have (default none).
- `requires_any`: at least `count` (default 1) of the IDs in `of`. A `count` below 1 or above the list size fails to parse, and the file is skipped with a warning.
- Both must hold; with neither field everyone passes. A file with only `requires` reads as before.

Java: `Requirements.MAP_CODEC` (inline into another `RecordCodecBuilder` with `.forGetter(...)`), `Requirements.CODEC` (standalone object), `test(ServerPlayer)` (both fields hold), `anyMet(ServerPlayer)` (holds any listed ID; the ambush check's early exit), `all()`, `isEmpty()`. Lookups go through `KillRecords.hasAdvancement`, so any advancement works, not only kill records.

"N of M" is a count over separate advancements on purpose: one advancement with OR criteria would break `KillRecords.hasKilled`, which indexes every `avaloria:boss_killed` criterion per entity and so would mark every listed boss as killed.

### Kill records (core mod)

Hidden advancements `avaloria:beat_<entity path>` (no `display`, so no toast and not in the advancement screen), one per boss that progression looks at: every ambush boss and prerequisite (`ink_titan`, `astralis`, `end_knight`, ...) every rare Luminous variant, and every other boss with a quest task (the 8 Act III Foolish bosses, `saintsdragons:ignivorus`, `bbv:the_ender_dragon`, `netherman:azazel`, `netherman:azazel_human`), 38 in all. The two Azazels never die; [boss-credit](boss-credit.md#death-scenes) credits them when their death scene ends. Each has one criterion `killed` of type `avaloria:boss_killed` with an `entity` field; that field, not the file name, says which entity it records, because some paths repeat across mods (`luminous_beasts:basalt_executioner` vs `luminous_nether:basalt_executioner`).

Who is credited is decided by [boss-credit](boss-credit.md): every player who damaged the boss (through pets, mounts and projectiles too), offline ones on their next login; for a beast pit summon nobody damaged, its summoner (`SummonerUUID`). `KillRecords.credit` fires the trigger, which then completes every kill record advancement for that entity type. One advancement per rare beast serves both its ambush prerequisite and its natural spawn unlock. Lookups: `hasKilled(player, entity)` (any record for that type) and `hasAdvancement(player, id)`. Records can be fixed with `/advancement grant|revoke <player> only avaloria:beat_<boss>`.

### Old KubeJS records (core mod)

`KubeJsRecordMigration` reads `<world>/kubejs_persistent_data.nbt` at server start. When a player logs in without the `PlayerPersisted` ForgeData flag `avaloria_kubejs_records_migrated`, each `grid_prereq_killed_<uuid>_<entity>` and `beasts_killed.<uuid>.<entity>` of theirs fires the kill record trigger (Ignathos skipped, see [ftb-quests-group-ink-arena](../todo/ftb-quests-group-ink-arena.md)), then the flag is set, so a revoked advancement stays revoked. Records of entities without an advancement are ignored.

### Boss lists

- **Banned** (never spawn unless spawned by the managed spawner): `bbv:the_ender_dragonoverworld`, `theinkarena:natural_ink_titan`.
- **Ritual-only:** `saintsdragons:ignivorus`.
- **Ambush bosses** (the "grid"), with biome rule, prerequisite kills, stage and bar colour:

| Boss | Biome | Requires | Stage | Colour |
| --- | --- | --- | --- | --- |
| `opposing_force:guzzler` | `#kubejs:wildlife_spawns/wetlands` | `theinkarena:blot_defeated` (the Blot) | 1 | green |
| `opposing_force:skyvern` | `#kubejs:wildlife_spawns/jungles_tropics` | `opposing_force:guzzler` | 2 | blue |
| `saintsdragons:volitans` | `#kubejs:wildlife_spawns/volitans` | `opposing_force:skyvern` and 1 of the 9 Act I Luminous beasts (`requires_any`: `coral_sea_viper`, `cherry_tree_ent`, `golden_hermit_king`, `bogged_bone_stalker`, `arid_yeti`, `frigid_gator`, `red_mummy`, `wind_phoenix`, `albino_moth`) | 3 | blue |
| `saintsdragons:raevyx` | `#kubejs:wildlife_spawns/flower_meadows` | `saintsdragons:volitans` | 4 | red |
| `saintsdragons:varasuchus` | `#kubejs:wildlife_spawns/flower_meadows` | `saintsdragons:volitans` | 4 | purple |
| `monsterexpansion:ignathos` | `#kubejs:wildlife_spawns/arid_wildlands` | `luminous_beasts:the_scarecrow`, `luminous_nether:basalt_executioner`, and 1 of `saintsdragons:raevyx` / `saintsdragons:varasuchus` (`requires_any`) | 5 | red |
| `monsterexpansion:rakoth` | `#kubejs:wildlife_spawns/arid_wildlands` | `foolish:astralis` | 6 | yellow |
| `monsterexpansion:skrythe` | `#kubejs:wildlife_spawns/mountain_peaks` | `foolish:astralis` | 6 | white |
| `monsterexpansion:leivekilth` | `#kubejs:wildlife_spawns/cold_waters` | `foolish:astralis` | 6 | blue |

- **Luminous pairs** (normal → rare): `tree_ent` → `cherry_tree_ent`, `hermit_king` → `golden_hermit_king`, `mummy` → `red_mummy`, `sea_viper` → `coral_sea_viper`, `yeti` → `arid_yeti`, `vile_gator` → `frigid_gator`, `bone_stalker` → `bogged_bone_stalker`, `horseless_headsman` → `the_scarecrow`, `witch_doctor` → `woodland_witch_doctor`, `phoenix` → `wind_phoenix`, `crimson_mushlin_king` → `warped_mushlin_king`, `luminous_moth` → `albino_moth` (all `luminous_beasts:`); `luminous_beasts:piglin_executioner`, `luminous_beasts:basalt_executioner`, `luminous_nether:piglin_executioner` → `luminous_nether:basalt_executioner`; `luminous_beasts:the_furnace`, `luminous_beasts:soul_furnace`, `luminous_nether:the_furnace` → `luminous_nether:soul_furnace`.

### Spawn filter

Core mod: `SpawnFilter`. The lists come from `boss_restrictions.json` and the ambush files. Changed in the port: rare Luminous variants never spawn naturally and always get the egg/command bypass; only normal variants keep the unlock check, against the rare variant's kill record (`KillRecords.hasKilled`). Entities loaded from disk are never filtered (the script also filtered those). Script behaviour:

1. On Forge `MobSpawnEvent.FinalizeSpawn` (KubeJS `checkSpawn`), only for ambush and ritual-only bosses: a `SPAWN_EGG` or `COMMAND` spawn gets ForgeData `allow_boss_spawn=true`; any other spawn type is cancelled.
2. On `EntityJoinLevelEvent` (KubeJS `spawned`, which also sees entities loaded from disk): entities with `allow_boss_spawn` pass. Banned, ritual-only and ambush bosses are cancelled. A Luminous type (either side of a pair) is cancelled unless a player within ±128 x, ±64 y, ±128 z has killed its rare variant (`beasts_killed[uuid][rare]`, where `rare` is the pair's rare side, or the type itself).
3. Luminous types never get the egg/command bypass, so their spawn eggs are blocked until unlocked.

### Managed spawner

Core mod: `ManagedSpawner.spawn` (same steps). Script: `global.spawnCustomBoss(level, id, x, y, z)`: creates the entity, positions it, sets `allow_boss_spawn`, calls `Mob.finalizeSpawn(level, difficulty, EVENT, null, null)` directly (no Forge event; Skyvern builds its body parts there), then `addFreshEntity`. Returns the entity, or null on any failure.

### Kill records

Stored in the server's KubeJS persistent data (`<world>/kubejs_persistent_data.nbt`, gzip NBT):

- `grid_prereq_killed_<player uuid>_<entity id>`: set when a player (`source.getEntity()`) kills any entity.
- `beasts_killed.<player uuid>.<entity id>`: kill count for beast pit summons (`IsBeastSummon`), keyed by `BeastMobId`. Credited to the killing player, or to the summoner (`SummonerUUID`, if online) when the killer isn't a player.

### Ambushes

Core mod: `AmbushManager`, same steps and messages, with the numbers from `ambush_settings.json` and the prerequisites as advancement IDs (`requires`, `requires_any`; checked by `Requirements.test`). A player with none of the IDs named in any ambush gets `No ambush: no prerequisite kill records`. "Hasn't killed" means no kill record for the boss's entity type. The countdown runs on `TickScheduler`. `/avaloria ambush <player>` (permission 2) runs the check for one player at once and says why nothing happened; `now` skips the countdown. Script behaviour:

1. Every 2400 server ticks, each player who is alive, not a spectator and has `minecraft:bad_omen` is checked.
2. A boss qualifies when the player has every prerequisite kill and the biome at the player matches (exact ID, or a tag when the rule starts with `#`). Core mod: and enough of `requires_any`.
3. Candidates are the qualifying bosses the player hasn't killed, or all qualifying bosses when there are none. The highest stage among them is chosen; with chance 0.10 the lower stages are chosen instead (if any). Then one boss is picked at random.
4. Placement: the player's block centre at the player's Y. Skyvern: `y = min(maxBuildHeight - 8, max(canopy + 12, playerY + 24))`, canopy from the `MOTION_BLOCKING` heightmap. If `y < canopy + 4` (only when the ceiling cuts it off), yellow chat `Skyvern needs room above the canopy. Move to a lower clearing and try again.` and Bad Omen is kept.
5. Countdown: a boss bar `INCOMING: <PATH IN CAPS, _ as spaces>` in the boss's colour, full at 5, shown to that player only, and red chat `Something ancient stirs in the area... Spawning in 5 seconds!`. Every 20 ticks it aborts silently (bar removed) if the player is offline, dead, a spectator, lost Bad Omen, changed dimension, or is more than 64 blocks away horizontally from the target. Otherwise the bar counts down with yellow chat `Spawning in N...`.
6. At 0 the boss is spawned by the managed spawner. On success: Bad Omen removed, visual-only lightning, `entity.wither.spawn` (hostile, volume 1, pitch 1) to players within 64, ForgeData `IsGridAmbushBoss`, `GridBossBarId` (`grid_bar_<uuid with _>`), `GridBossBarColor`, `GridBossBarName`, and a health bar (boss colour, progress style). On failure: yellow `The ambush failed to start. Bad Omen is still active.`
7. Core mod: bars are `ServerBossEvent`s kept by `BossBars`, keyed by entity UUID and not saved. A boss loaded from disk with `IsGridAmbushBoss` gets its bar back from `GridBossBarName` and `GridBossBarColor`; a bar is dropped when its boss dies, is removed or unloads. Every 10 server ticks each bar shows `ceil(health) / ceil(max health)` to players in the same dimension within `boss_bar_range`. At server start the old `/bossbar` bars `grid_bar_*` and `ambush_warn_*` are deleted. Script: bar upkeep every 10 level ticks, each tagged boss's bar shows its health and is shown to players within 64 blocks (3D). The bar is removed when the boss dies or is removed. Bars are vanilla `/bossbar` custom bars, saved in `level.dat`.

### Ink Membrane

Core mod: `AmbushManager.onRightClickItem` (`PlayerInteractEvent.RightClickItem`, server side), unchanged, Bad Omen length from `bad_omen_ticks`. Right-clicking `theinkarena:ink_membrane`: with Bad Omen already active, yellow `Bad Omen is already active. Save this membrane for the next ambush.` Otherwise Bad Omen for 7200 ticks (amplifier 0, visible), one membrane used up (not in creative), `entity.evoker.prepare_wololo` (volume 1, pitch 0.6, played through `Player.playSound`, so other players hear it), dark red `The membrane dissolves... A terrible curse settles over you.` The click always succeeds.

### Beast pit

Core mod: `BeastPit` (`PlayerInteractEvent.RightClickBlock`, server side), same steps and messages; the summons come from `beast_summons/`, the Ignivorus ritual is hardcoded. The cinematic schedules its lightning on `TickScheduler`, and the beast's bar is a `BossBars` bar (red, 60 blocks, `BossBars.BEAST_BAR_RANGE`), re-attached from `IsBeastSummon`/`BeastMobId` when the beast loads from disk. At server start the old `/bossbar` bars `beast_bar_*` are deleted. Kill credit for summons is in [boss-credit](boss-credit.md) (damagers, else the summoner). In the data the scarecrow's biome is written `#kubejs:wildlife_spawns/temperate_forests`: the script also accepted it without `#`, which no other entry relied on. Script behaviour:

Right-clicking `luminous_beasts:beast_pit` with the main hand. All messages go to the action bar.

1. **Ignivorus ritual:** in `bbv:endnew`, holding `minecraft:dragon_egg`, with bedrock 1 and 2 blocks below the pit. Ignivorus spawns 20 blocks above the pit (block centre) through the cinematic below. Failure: `§cIgnivorus could not be summoned. Your ritual items were not consumed.§r`. Success: one dragon egg cleared (not in creative), pit set to air, `§6The skies tear open... Ignivorus descends!§r`. Without the pillar it falls through to the normal summons.
2. **Summons:** the first entry whose bait (main hand), optional catalyst (off hand) and biome at the pit match. The biome check accepts an exact ID or a tag with that name, with or without `#`.
   - Known bait, no match: `This bait cannot summon a beast here. Check the required biome and offhand catalyst.` Other items: not handled.
   - No position found: `No suitable space nearby to summon the beast!`
   - Spawn failure: `§cThe beast could not enter this world. Your bait and pit were not consumed.§r`
   - Success: one bait and one catalyst cleared from anywhere in the inventory (not in creative), pit set to air, `§6Something ancient stirs... prepare yourself!§r`.
3. **Position search:** 40 tries at `dx, dz = floor((r - 0.5) * 2 * radius)`, `dy = floor((r - 0.5) * radius)`. On land the block must be `minecraft:air`; in water `minecraft:water` (waterlogged blocks fail). Then every block in x, z ∈ [−padding, padding], y ∈ [0, padding] must be air (or water). Returns the block centre.
4. **Cinematic:** managed spawner, ForgeData `IsBeastSummon`, `BeastMobId`, `SummonerUUID`, `allow_boss_spawn`, full health; effects (no particles) instant health 1 tick amp 255, glowing 10 s, regeneration, resistance and weakness 5 s amp 255; `weather thunder`; real lightning at ticks 0, 20, 40, 60, 80, 95 within ±2 blocks; at tick 95, if alive, a red progress bar named after the entity path, shown to players within 60 blocks and updated every 10 ticks, removed on death.

The 14 summons (entity ← bait [+ catalyst] in biome, radius, padding):

| Entity | Bait | Catalyst | Biome | Radius | Water | Padding |
| --- | --- | --- | --- | --- | --- | --- |
| `luminous_nether:soul_furnace` | `cooked_beef` | `quartz` | `minecraft:soul_sand_valley` | 8 | no | 1 |
| `luminous_beasts:the_scarecrow` | `rotten_flesh` | `quartz` | `kubejs:wildlife_spawns/temperate_forests` (tag) | 10 | no | 1 |
| `luminous_beasts:woodland_witch_doctor` | `chicken` | | `#kubejs:wildlife_spawns/temperate_forests` | 10 | no | 1 |
| `luminous_beasts:red_mummy` | `mutton` | | `#kubejs:wildlife_spawns/arid_wildlands` | 8 | no | 1 |
| `luminous_beasts:cherry_tree_ent` | `apple` | | `minecraft:cherry_grove` | 12 | no | 2 |
| `luminous_beasts:golden_hermit_king` | `rabbit` | | `#kubejs:wildlife_spawns/coasts` | 6 | no | 1 |
| `luminous_beasts:coral_sea_viper` | `tropical_fish` | | `#kubejs:wildlife_spawns/oceans` | 15 | yes | 2 |
| `luminous_beasts:arid_yeti` | `porkchop` | | `#kubejs:wildlife_spawns/arid_wildlands` | 12 | no | 2 |
| `luminous_beasts:frigid_gator` | `cod` | | `#kubejs:wildlife_spawns/oceans` | 10 | yes | 1 |
| `luminous_beasts:wind_phoenix` | `feather` | | `#kubejs:wildlife_spawns/taiga_dark` | 16 | no | 3 |
| `luminous_beasts:bogged_bone_stalker` | `bone` | | `#kubejs:wildlife_spawns/wetlands` | 8 | no | 1 |
| `luminous_nether:basalt_executioner` | `magma_cream` | `quartz` | `minecraft:basalt_deltas` | 8 | no | 2 |
| `luminous_beasts:warped_mushlin_king` | `warped_fungus` | `quartz` | `minecraft:warped_forest` | 10 | no | 2 |
| `luminous_beasts:albino_moth` | `spider_eye` | | `#kubejs:wildlife_spawns/taiga_dark` | 12 | no | 1 |

Items are `minecraft:`.

### `/checkbiometags`

Core mod: `BossCommands`. Fixed in the port: `id` takes a resource location (with suggestions) and lists the tags. Script behaviour: permission 2, players only. `current` lists the tags of the biome at the player; `id <biome>` those of a named biome. Chat: `§b--- Tags for Biome: [<id>] ---§r`, then `§e#<tag>§r` per tag, or `§7No tags found on this biome.§r`; unknown ID: `§cCould not find biome registry for ID: <id>§r`.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `check_interval_ticks` | `datapacks/avaloria_core/data/avaloria/ambush_settings.json` | 2400 | Ticks between ambush checks (script: `AMBUSH_CHECK_COOLDOWN`) |
| `warning_seconds` | same | 5 | Countdown length (`WARNING_COUNTDOWN_TIME`) |
| `bad_omen_ticks` | same | 7200 | Bad Omen from the Ink Membrane (`AMBUSH_OMEN_DURATION`) |
| `boss_bar_range` | same | 64 | Ambush bar range and countdown abort distance (`BOSSBAR_DESPAWN_DISTANCE`) |
| `newest_stage_chance` | same | 0.9 | Chance to pick the highest stage (`LATEST_UNLOCKED_BOSS_CHANCE`) |
| `variant_unlock_range` | `.../boss_restrictions.json` | 128 / 64 | Distance to a player with the rare variant's record |

The beast bar range (60) and the ritual (dimension `bbv:endnew`, height 20) are constants in `BossBars` and `BeastPit`.

## Changes

- 2026-12-20: Shared [Requirements](#requirements-core-mod) record with `requires_any` (`{"count", "of"}`), used by ambushes ([todo](../todo/ftb-quests-miniboss-counts.md)). Volitans also needs 1 of the 9 Act I Luminous beasts, Ignathos also needs 1 of Raevyx/Varasuchus, and Leivekilth unlocks after Astralis at stage 6 (it required the End Knight, which can't be reached because BBV redirects the End). Tested headless (`--keep-running`/`--send`, joined after 36 and 49 s; `Loaded 9 ambushes`, nothing skipped; 1017 ERROR lines at join, none from the change). With Bad Omen and every advancement revoked: `beat_skyvern` alone in `minecraft:deep_ocean` gave `No ambush: no unlocked boss matches biome`, adding `beat_red_mummy` started a Volitans; scarecrow and basalt executioner alone in `/fillbiome`d `eroded_badlands` gave no ambush, adding `beat_varasuchus` started an Ignathos; `beat_astralis` alone in `cold_ocean` started a Leivekilth. The test world's player had been saved dead (Health 0); its `level.dat` Health was set to 20 first.
- 2026-12-20: 10 more kill records for the quest book's bosses: `beat_scarlant_queen`, `beat_pyre`, `beat_timewelder`, `beat_varmint_king`, `beat_thrasher`, `beat_sacilic_abomination`, `beat_thunderbird`, `beat_terrorflora`, `beat_ignivorus`, `beat_the_ender_dragon` ([boss-credit](boss-credit.md#changes)).
- 2026-12-20: The Guzzler ambush (`ambushes/guzzler.json`) requires `theinkarena:blot_defeated` instead of `avaloria:beat_ink_titan`, so the whole Ink Arena, ending with the Blot, unlocks ambushes ([ftb-quests-group-ink-arena](../todo/ftb-quests-group-ink-arena.md)). Tested headless: `Loaded 9 ambushes`, nothing skipped.
- 2026-12-20: Core mod: beast pit summons, the Ignivorus ritual, beast bars and `/checkbiometags`; `beast_summoning.js` deleted, so the port is complete. `ending.js`, `boss_crafting.js` and `blot_thing.js` don't use either script (no `spawnCustomBoss`, no shared ForgeData); KubeJS logs `Loaded 9/9 KubeJS server scripts ... with 0 errors`. Tested headless: pass, joined after 117 s, 764 ERROR lines, none from the change. `execute as Developer run checkbiometags current` and `id minecraft:swamp` printed the swamp's tags (including `#kubejs:wildlife_spawns/wetlands`), `id minecraft:nope` the not-found message; a `/summon`ed Arid Yeti killed by `/damage ... by Developer` granted `beat_arid_yeti`. The beast pit and ritual need a right-click and were not tested headlessly.
- 2026-12-20: Core mod: ambushes, ambush boss bars and the Ink Membrane; `boss_filter.js` deleted (`global.spawnCustomBoss` moved to `beast_summoning.js` for the beast pit; the script's `grid_prereq_killed_*` writes are gone, the advancements replace them). Tested headless with `--keep-running` and `--send` (the hidden client kept the server ticking): pass, joined after 48 s. With Bad Omen, `beat_ink_titan` and the biome around the player set to `minecraft:swamp` (`/fillbiome`): `/avaloria ambush Developer now` spawned a Guzzler with ForgeData `IsGridAmbushBoss`, `GridBossBarId`, `GridBossBarColor: "green"`, `GridBossBarName: "GUZZLER"` and removed Bad Omen; `/avaloria ambush Developer` spawned one after the 5 s countdown; the timed 2400-tick check spawned a third without a command. Before that, the command reported no Bad Omen, then no matching biome. Killing one with `/damage ... by Developer` granted `beat_guzzler`. 805 ERROR lines after 3 minutes running, the extra ones `Hanging entity at invalid position` from chunk generation. Not tested headless: the Ink Membrane (needs a right-click), how the bars and chat look, and the countdown abort.
- 2026-12-20: Core mod: spawn filter and managed spawner; removed from `boss_filter.js` (the script keeps `global.spawnCustomBoss` for its ambushes and the beast pit). Rare Luminous variants no longer spawn naturally; their eggs and `/summon` always work. Tested headless: pass, joined after 58 s. `/summon` counted with `execute if entity`: `luminous_beasts:yeti` with `{}` and without NBT blocked, allowed after `/advancement grant ... avaloria:beat_arid_yeti`; `opposing_force:guzzler` blocked with `{}`, allowed without; `luminous_beasts:arid_yeti` blocked with `{}`, allowed without (`Allowed luminous_beasts:arid_yeti from COMMAND`). Natural spawns need ticking and weren't tested. 764 ERROR lines.
- 2026-12-20: Core mod: datapack `datapacks/avaloria_core/` (9 ambushes, 14 beast summons, restrictions, settings, 26 kill record advancements), loaders, criterion `avaloria:boss_killed`, kill credit and the migration of old KubeJS records. The scripts still run everything else and keep writing their own records. Tested headless (`./run-pack.sh --headless --world "New World"`): pass, joined after 160 s, log shows `Loaded 9 ambushes`, `Loaded 14 beast_summons` and both single files; with a fake `kubejs_persistent_data.nbt` (Guzzler and Ignathos grid records, a scarecrow `beasts_killed` entry) the player got `avaloria:beat_guzzler` and `avaloria:beat_the_scarecrow` but not `beat_ignathos`; `/summon` a Skyvern plus `/damage ... by Developer` granted `avaloria:beat_skyvern`. 764 ERROR lines, none from the change.
- 2026-12-20: Recorded what `boss_filter.js` and `beast_summoning.js` do, before porting them to the core mod. Read from code; not run.
- 2026-12-21: In-game test passed (checked by the user): the ambush countdown, boss bars and Skyvern placement, every beast pit summon, the Ignivorus ritual and the locked Nether and Stellar Hollow portals, Waystones and sharestones work. Closed the todo `docs/todo/boss-progression-port-to-core.md`.

## Gotchas

Bugs found while reading the scripts (ported unchanged unless noted, to be fixed separately):

- `/summon <boss> ~ ~ ~ {nbt}` skips `FinalizeSpawn`, so it gets no bypass: ambush, ritual-only and rare Luminous bosses summoned with NBT are blocked. `/summon` still prints `Summoned new ...`, because vanilla ignores the failed add.
- Normal Luminous variants' spawn eggs and `/summon` are blocked until the rare variant is unlocked (rare variants' are allowed since the port).
- The beast pit's "block below must be solid" check reads properties KubeJS's block wrapper doesn't have, so it never rejects anything: land summons can pick a spot in mid-air.
- The playsound at cinematic tick 95 uses the invalid source `host`, so it never plays. The port leaves it out.
- `/checkbiometags id` took a plain string (an unquoted `:` failed to parse) and looked up a `Biome`, not a holder, so it always reported no tags. Fixed in the port.
- The Ink Membrane's sound goes through `Player.playSound`, which skips the player who used it.
- `luminous_beasts:basalt_executioner` and `luminous_beasts:soul_furnace` exist as separate entities from their `luminous_nether:` namesakes. The pairs treat them as normal variants.
- `kubejs:` biome tags used by the ambush and summon rules still come from `kubejs/data/kubejs/tags/worldgen/biome/wildlife_spawns/`. If KubeJS goes, move them first.
- The ForgeData keys (`allow_boss_spawn`, `IsGridAmbushBoss`, `GridBossBar*`, `IsBeastSummon`, `BeastMobId`, `SummonerUUID`) are the scripts' names, kept so bosses summoned before the port keep working. `GridBossBarId` is still written but nothing reads it.
- The headless client doesn't pause with this setup: `--keep-running` plus `--send` let the 2400-tick check and countdowns run.
