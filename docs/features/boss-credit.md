# boss-credit

Core mod: when a tracked boss dies, every player who damaged it is credited, not only the killer. Credit is the boss's kill record advancement (`avaloria:beat_*`) plus any `direct_awards` advancement (the Blot's `theinkarena:blot_defeated`). Players who were offline get it when they next log in. Part of the boss progression code (`bossprogression/`); plan in [boss-credit-teammates](../todo/boss-credit-teammates.md).

## Files

- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/BossCredit.java`: damage tracking, the damager resolver, crediting on death and on login.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/PendingCredit.java`: `SavedData` for offline players' credit.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/data/BossCreditSettings.java`: `boss_credit.json` codec.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/data/BossData.java`: loads `boss_credit.json`.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/KillRecords.java`: `credit` (fires `avaloria:boss_killed`) and `recordedTypes` (the tracked kill record types).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/BossProgression.java`: registers the listeners.
- `datapacks/avaloria_core/data/avaloria/boss_credit.json`: `direct_awards`.
- `datapacks/avaloria_core/data/avaloria/advancements/beat_*.json`: the kill records ([boss-progression](boss-progression.md#kill-records-core-mod)).
- `config/ftbquests/quests/chapters/act_1.snbt`, `act_2.snbt`, `act_iii.snbt`, `act_iv.snbt`, `epilogue.snbt`: boss quest tasks are advancement tasks on the kill records ([ftb-quests](ftb-quests.md)).
- `mods/avaloria-1.0.0.jar`: built jar.

## How it works

- **Tracked bosses.** Every entity type named by a kill record advancement (an `avaloria:boss_killed` criterion, any namespace) plus every key of `direct_awards`. Adding a `beat_*` file tracks a new boss; no code change.
- **Recording damage.** On `LivingDamageEvent` (server side, amount > 0) for a tracked, untamed boss, the damager is resolved to a player UUID and added once to the boss's ForgeData list `AvaloriaDamagers` (int-array UUIDs). It is saved with the boss, so it survives unloads and restarts, and a player who dies or logs out mid-fight stays on it.
- **Resolver** (`BossCredit.resolve`, at most 4 steps, starting from the source's entity, else its direct entity):
  1. a player (a Forge `FakePlayer` counts as nobody);
  2. an `OwnableEntity` with an owner (tamed wolves and cats, horses, saintsdragons dragons, Monster Expansion's tamed bosses, Foolish's tamed mobs): its owner, or the owner's UUID if the owner isn't loaded;
  3. a mount controlled by a player: that player;
  4. a `TraceableEntity` (projectiles, evoker fangs, primed TNT): its owner, then repeat.
- **On death** (`LivingDeathEvent`): the killer is resolved the same way and added. Then `creditDamagers` credits the damager list plus the resolved `getKillCredit()`. If that set is empty and the boss is a beast pit summon (`IsBeastSummon`), its `SummonerUUID` is credited. Each credited player who is online gets `KillRecords.credit` (completing every `beat_*` for that type) and every remaining criterion of the type's `direct_awards`; an offline one goes to `PendingCredit`. The list is then cleared. Log: `[BossCredit] <type> died: credited N players (M pending)`.
- **Tamed bosses** (an `OwnableEntity` with an owner, e.g. a tamed Ignathos) record no damage and credit nobody.
- **Pending credit.** `PendingCredit` is overworld `SavedData`, file `<world>/data/avaloria_boss_credit.dat`: `pending` → `{<uuid>: [entity type, ...]}`. On `PlayerLoggedInEvent` the player's entries are taken and awarded as above (current `beat_*` files and `direct_awards`). Log: `[BossCredit] Gave N pending boss credits to <name>: [...]`.
- **API.** `BossCredit.creditDamagers(LivingEntity)` credits a tracked boss that leaves without a death event (for a later True Azazel transformation).
- **Readers** of the credit: `AmbushManager.check` (`requires`, through `KillRecords.hasAdvancement`, and "not yet beaten" through `KillRecords.hasKilled`), `SpawnFilter.variantUnlocked` (Luminous unlocks, `KillRecords.hasKilled` on the rare variant), [dimension-locks](dimension-locks.md) (`beat_ignathos`), and every boss task in the quest book ([ftb-quests](ftb-quests.md)). All of them read the advancements, so they follow the shared credit with no code of their own.
- **Quest book.** Every boss task is an advancement task on its kill record (`avaloria:beat_*`), or on `theinkarena:blot_defeated` for the Blot, so it completes for the quest team of every credited player. An advancement task completes as soon as its quest becomes available if the player already holds the advancement, so a boss beaten early counts later. The only kill task left is the prologue's 3 zombies (`5403865941F9DB96`).

### Credit sites

Every place that credits a boss kill (step 1 of the todo), and what credits it now:

| Site | Credited before | Now |
| --- | --- | --- |
| `kubejs/server_scripts/boss_progression/boss_filter.js` `grid_prereq_killed_<uuid>_<entity>` (ambush prerequisites) | killer only | Deleted by the port; `beat_*` via `BossCredit` |
| `kubejs/server_scripts/boss_progression/beast_summoning.js` `beasts_killed` (Luminous unlocks) | killer, else the summoner | Deleted by the port; `beat_*` via `BossCredit` (summoner if nobody damaged it) |
| `KillRecords.onLivingDeath` (the port's first version) | killer, else the online summoner | Replaced by `BossCredit.onLivingDeath` |
| FTB Quests kill tasks (`type: "kill"`) | the killer's quest team | Advancement tasks on `beat_*` (2026-12-20); prologue zombies left as a kill task |
| The Ink Arena mod's `BlotCredit` flag → `theinkarena:blot_defeated` | players in the level who hit the Blot directly (projectiles count) | Kept; `direct_awards` adds pets, mounts and offline players |
| `kubejs/server_scripts/boss_progression/blot_thing.js` `killed_blot` (Stellar Lighter) | killer | Deleted; [dimension-locks](dimension-locks.md) checks `beat_ignathos` |
| `KubeJsRecordMigration` | per player, from old records | Import only, unchanged |

Not progression, left as they are: the Ink Arena mod's Soul Core drop (direct hitters only), `kubejs/server_scripts/durability_fix.js` (repairs the killer's gear on any kill), Ignivorus's single `saintsdragons:ignivorus_heart` drop (`ending.js`), and Azazel's quest task `netherman:kill_azazel`, which is really "picked up the `netherman:manipulator_stick`" from the reward barrel (True Azazel is handled in [ftb-quests-azazel-true-form](../todo/ftb-quests-azazel-true-form.md)).

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `direct_awards` | `datapacks/avaloria_core/data/avaloria/boss_credit.json` | `{"theinkarena:blot": ["theinkarena:blot_defeated"]}` | Entity type → advancements granted outright to every credited player; also makes the type tracked |

## Changes

- 2026-12-20: Step 1 and step 3 of [boss-credit-teammates](../todo/boss-credit-teammates.md): the credit sites are listed above. Added 10 kill records, so they are tracked and credited: the 8 Act III Foolish bosses (`beat_scarlant_queen`, `beat_pyre`, `beat_timewelder`, `beat_varmint_king`, `beat_thrasher`, `beat_sacilic_abomination`, `beat_thunderbird`, `beat_terrorflora`), `beat_ignivorus` and `beat_the_ender_dragon` (`bbv:the_ender_dragon`). All 33 boss kill tasks became advancement tasks with the same task IDs, an explicit `title` ("Defeat ...") and a spawn egg `icon` ([ftb-quests](ftb-quests.md)). Tested headless in `New World` (`--keep-running`/`--send`, joined after 83, 132 and 42 s; 1017 ERROR lines, none from the change, no FTB Quests errors): a `/summon`ed Ignivorus took `/damage ... 5000 minecraft:player_attack by Developer` down to its 100-health taming stun, a second hit killed it and logged `[BossCredit] saintsdragons:ignivorus died: credited 1 players (0 pending)`, granting `beat_ignivorus`; `bbv:the_ender_dragon` died to one hit with `bbv:the_ender_dragon died: credited 1 players`, so both fire `LivingDeathEvent` and use advancement tasks; `foolish:pyre` the same. Existing progress: before the edit the Guzzler (`5AAFD59DF249101E`) and Scarlant Queen (`4A25DF0E981BD44B`) quests were completed with `/ftbquests change_progress`; after it the team file `saves/New World/ftbquests/<uuid>.snbt` lost no entry and both stayed complete. `/advancement grant ... avaloria:beat_skyvern` completed the converted Skyvern task `41E137467D2E9BB3` and its quest. With `beat_pyre` already held, completing the Pyre quest's dependency `6DE934BCB5F6101A` completed the Pyre quest in the same tick. Every task `icon` was checked with `/clear Developer <id> 0` (`theinkarena:ink_titan_spawn_egg` doesn't exist; the Ink Titan uses `theinkarena:natural_ink_titan_spawn_egg`). Not tested headlessly: two players, a teammate who didn't fight, a real fight with a pet or mount.
- 2026-12-20: Created (step 2 of [boss-credit-teammates](../todo/boss-credit-teammates.md), built for [ftb-quests-group-ink-arena](../todo/ftb-quests-group-ink-arena.md) so `avaloria:beat_ignathos` goes to every damager). Replaces `KillRecords.onLivingDeath` (killer only, or the online summoner); tamed bosses no longer credit their killer. Tested headless with `--keep-running` and `--send` (`New World`): pass, joined after 112 s, `Loaded avaloria:boss_credit.json`. Ignathos hit by `/damage ... 1 minecraft:player_attack by Developer` got `ForgeData.AvaloriaDamagers` = Developer's UUID; `/kill` (no attacker) then granted `beat_ignathos` (`credited 1 players (0 pending)`). A wolf with `Owner:[I;1,2,3,4]` (an offline UUID) hitting an Arid Yeti recorded that UUID; `/kill` credited nobody online and logged `(1 pending)`, and `avaloria_boss_credit.dat` held it after quitting. A wolf owned by Developer hitting an Arid Yeti granted Developer `beat_arid_yeti`. An Arid Yeti with ForgeData `IsBeastSummon`/`SummonerUUID` (Developer) killed by `/kill` credited the summoner. An Ignathos given `Owner` = Developer and killed by `/damage ... 9999 ... by Developer` granted nothing. A Blot hit by Developer's wolf and `/kill`ed granted `theinkarena:blot_defeated` (`direct_awards`). Pending flush, by probe: with the game closed, Developer's UUID with `theinkarena:blot` and `monsterexpansion:ignathos` was written into `avaloria_boss_credit.dat`; on the next login the log showed `Gave 2 pending boss credits to Developer`, both advancements were held, the Stellar Hollow `tp` worked, and the entry was gone from the file. 764 ERROR lines, none from the change. Ignathos refused `/damage` from a wolf ("Target is invulnerable"), so pet damage was tested on the Arid Yeti and the Blot. Not tested headlessly: real fights, two players, projectiles, mounts, Skyvern parts.

## Gotchas

- Damage without an attacking entity can't be attributed: saintsdragons' `dragonBreath()`, fire, lava, fall, magic without a source. Such a kill still credits the damager list.
- A boss's parts (Ignathos, Skyvern) are assumed to forward hits to the parent's `hurt`, which fires the events on the parent. Read from Ignathos's code; Skyvern untested.
- The Ink Arena mod also awards `theinkarena:blot_defeated` itself, 120 ticks after the Blot dies, to players in that level who hit it directly, and drops their Soul Cores. The core mod's award comes first and adds pets, mounts and offline players; it gives no Soul Core.
- Ignivorus stops at its taming-stun health (100) on the first big hit; only the next hit kills it. Credit counts every hit, so this changes nothing.
- An owner UUID that isn't a player (a mod mob that owns another) would sit in pending credit forever. Harmless, but the file can grow.
