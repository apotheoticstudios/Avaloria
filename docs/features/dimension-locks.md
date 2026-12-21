# dimension-locks

Core mod: refuses travel into a locked dimension for players who lack the lock's advancements, and tells them why. Travel out is never checked. Creative and spectator players are never blocked. The locks are data (`data/<ns>/dimension_locks/`); today one locks the Stellar Hollow behind Ignathos.

## Files

- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/dimensionlocks/DimensionLocks.java`: listeners, the check, the message throttle and the data loader.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/dimensionlocks/DimensionLock.java`: one lock and its codec.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/data/Requirements.java`: the shared `requires` / `requires_any` record a lock embeds (also used by ambushes; see [boss-progression](boss-progression.md)).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/Avaloria.java`: calls `DimensionLocks.register()`.
- `datapacks/avaloria_core/data/avaloria/dimension_locks/stellar_hollow.json`: `foolish:stellar_hollow` requires `avaloria:beat_ignathos`.
- `mods/avaloria-1.0.0.jar`: built jar.

## How it works

- **Data.** Each `data/<ns>/dimension_locks/<name>.json` holds `dimension` (a dimension ID), the shared requirements (`requires`: advancement IDs, all needed; `requires_any`: optional `{"count": N, "of": [...]}`, at least N of these; both optional, both must hold), `title` and `message` (plain strings). A lock with neither requirement field lets everyone in and logs `[DimensionLocks] ... locks nothing`. Re-read on `/reload`. Files are applied in file-ID order, so for two locks on one dimension the later file wins. A file that fails to parse is skipped with a `[DimensionLocks] Skipping` warning; the log lists the loaded dimensions (`[DimensionLocks] Loaded N dimension locks: [...]`).
- **Check.** On Forge's `EntityTravelToDimensionEvent` (server side), if the target dimension has a lock, every player in the travelling entity and its passengers (`getSelfAndPassengers`, so a player riding a mount is checked too) must meet the requirements, unless they are in creative or spectator mode (`isCreative()` / `isSpectator()`, checked for every lock). If any doesn't, the event is cancelled: nobody in that vehicle travels. The Stellar Hollow portal (`changeDimension`), `/tp` and `/execute in ... run tp` across dimensions, and Waystones all fire this event. The current dimension is never looked at, so leaving a locked dimension always works.
- **Feedback.** The refused player gets a title (`title`, dark purple), a subtitle (`message`, red) and a chat line with both. At most one per 60 server ticks per player (`FEEDBACK_COOLDOWN_TICKS`), because a portal re-fires the event every 10 ticks while the player stands in it. There is no push back out of the portal.
- **Stellar Hollow.** `avaloria:beat_ignathos` is the kill record from [boss-progression](boss-progression.md#kill-records-core-mod): every player who damaged an Ignathos gets it when it dies, offline ones on their next login ([boss-credit](boss-credit.md)). The check is per player: a team's completed quest doesn't let a teammate in. Revoke or grant it with `/advancement revoke|grant <player> only avaloria:beat_ignathos`.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `dimension` / `requires` / `requires_any` / `title` / `message` | `datapacks/avaloria_core/data/avaloria/dimension_locks/stellar_hollow.json` | `foolish:stellar_hollow` / `avaloria:beat_ignathos` / "The Stellar Hollow is sealed" / "Damage an Ignathos before it dies to enter." | The Stellar Hollow lock |
| `FEEDBACK_COOLDOWN_TICKS` | `DimensionLocks.java` | 60 | Ticks between two refusal messages to one player |

## Changes

- 2026-12-20: Locks embed the shared `Requirements` record (`requires` plus the new `requires_any`; existing files parse unchanged) and exempt creative and spectator players, for every lock including the Stellar Hollow; done for the Nether lock ([nether-gate](nether-gate.md)). Tested headless with `--keep-running`/`--send` (`New World`): log `[DimensionLocks] Loaded 2 dimension locks: [foolish:stellar_hollow, minecraft:the_nether]`; in spectator mode without `avaloria:beat_ignathos`, `/execute in foolish:stellar_hollow run tp` reached the Hollow; the survival and creative Nether checks are in the nether-gate doc. No ERROR lines from the change.
- 2026-12-20: Created ([ftb-quests-group-ink-arena](../todo/ftb-quests-group-ink-arena.md)) with the Stellar Hollow lock on `avaloria:beat_ignathos`, to replace the Stellar Lighter lock in `kubejs/server_scripts/boss_progression/blot_thing.js` (since deleted). Tested headless with `--keep-running` and `--send` (`New World`, survival): pass, joined in about 3 min; log `[DimensionLocks] Loaded 1 dimension locks: [foolish:stellar_hollow]`. Without the advancement, `/execute in foolish:stellar_hollow run tp Developer 0 100 0` left the player in `minecraft:overworld` and sent one chat copy (`The Stellar Hollow is sealed` + message); a second try 2 s (about 40 ticks) later sent none, a third 94 ticks later sent one. With `/advancement grant ... avaloria:beat_ignathos` the same `tp` reached `foolish:stellar_hollow`; after revoking it, `tp` to the overworld and the Nether from inside the Hollow worked. 765 ERROR lines, none from the change. Not tested headlessly: the portal walk-in, how the title looks, Waystones, a player on a mount.

## Gotchas

- A player who sets a bed or respawn anchor inside a locked dimension and dies there respawns inside without an event. Only affects players who were already let in (or got in before the lock).
- When `/tp` is refused, the command still reports success (the cancel happens inside `changeDimension`).
- An advancement ID in `requires` that doesn't exist counts as missing, so the lock never opens. Check the log for typos after editing.
- Existing worlds: players who reached Act III before this lock don't have `avaloria:beat_ignathos` (old Ignathos kills weren't imported) and can't re-enter the Hollow until they damage an Ignathos that dies.
