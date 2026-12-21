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
- **Readers** of the credit (unchanged): `AmbushManager.check` (`requires`), `SpawnFilter` (Luminous unlocks), [dimension-locks](dimension-locks.md) (`beat_ignathos`), and quest advancement tasks ([ftb-quests](ftb-quests.md)).

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `direct_awards` | `datapacks/avaloria_core/data/avaloria/boss_credit.json` | `{"theinkarena:blot": ["theinkarena:blot_defeated"]}` | Entity type → advancements granted outright to every credited player; also makes the type tracked |

## Changes

- 2026-12-20: Created (step 2 of [boss-credit-teammates](../todo/boss-credit-teammates.md), built for [ftb-quests-group-ink-arena](../todo/ftb-quests-group-ink-arena.md) so `avaloria:beat_ignathos` goes to every damager). Replaces `KillRecords.onLivingDeath` (killer only, or the online summoner); tamed bosses no longer credit their killer. Tested headless with `--keep-running` and `--send` (`New World`): pass, joined after 112 s, `Loaded avaloria:boss_credit.json`. Ignathos hit by `/damage ... 1 minecraft:player_attack by Developer` got `ForgeData.AvaloriaDamagers` = Developer's UUID; `/kill` (no attacker) then granted `beat_ignathos` (`credited 1 players (0 pending)`). A wolf with `Owner:[I;1,2,3,4]` (an offline UUID) hitting an Arid Yeti recorded that UUID; `/kill` credited nobody online and logged `(1 pending)`, and `avaloria_boss_credit.dat` held it after quitting. A wolf owned by Developer hitting an Arid Yeti granted Developer `beat_arid_yeti`. An Arid Yeti with ForgeData `IsBeastSummon`/`SummonerUUID` (Developer) killed by `/kill` credited the summoner. An Ignathos given `Owner` = Developer and killed by `/damage ... 9999 ... by Developer` granted nothing. A Blot hit by Developer's wolf and `/kill`ed granted `theinkarena:blot_defeated` (`direct_awards`). Pending flush, by probe: with the game closed, Developer's UUID with `theinkarena:blot` and `monsterexpansion:ignathos` was written into `avaloria_boss_credit.dat`; on the next login the log showed `Gave 2 pending boss credits to Developer`, both advancements were held, the Stellar Hollow `tp` worked, and the entry was gone from the file. 764 ERROR lines, none from the change. Ignathos refused `/damage` from a wolf ("Target is invulnerable"), so pet damage was tested on the Arid Yeti and the Blot. Not tested headlessly: real fights, two players, projectiles, mounts, Skyvern parts.

## Gotchas

- Damage without an attacking entity can't be attributed: saintsdragons' `dragonBreath()`, fire, lava, fall, magic without a source. Such a kill still credits the damager list.
- A boss's parts (Ignathos, Skyvern) are assumed to forward hits to the parent's `hurt`, which fires the events on the parent. Read from Ignathos's code; Skyvern untested.
- The Ink Arena mod also awards `theinkarena:blot_defeated` itself, 120 ticks after the Blot dies, to players in that level who hit it directly, and drops their Soul Cores. The core mod's award comes first and adds pets, mounts and offline players; it gives no Soul Core.
- An owner UUID that isn't a player (a mod mob that owns another) would sit in pending credit forever. Harmless, but the file can grow.
