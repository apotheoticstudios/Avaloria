# nether-gate

A [dimension lock](dimension-locks.md) on `minecraft:the_nether`: a player can enter the Nether only after being credited for Raevyx or Varasuchus (1 of 2). Leaving the Nether is never blocked; creative and spectator players are exempt.

## Files

- `datapacks/avaloria_core/data/avaloria/dimension_locks/the_nether.json`: the lock.
- `config/ftbquests/quests/chapters/act_2.snbt`: the Nether quest `432874174B22DA10` explains the gate.
- The check itself is the shared dimension-locks code: `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/dimensionlocks/DimensionLocks.java`, `mods/avaloria-1.0.0.jar` (see [dimension-locks](dimension-locks.md)).

## How it works

- **Lock.** `the_nether.json` has `dimension: minecraft:the_nether` and `requires_any: {count: 1, of: [avaloria:beat_raevyx, avaloria:beat_varasuchus]}` (the shared `Requirements` record, see [boss-progression](boss-progression.md#requirements-core-mod)). Refused players get the title "The Nether is sealed" and "Defeat Raevyx or Varasuchus first: damage one before it dies." (title, subtitle, one chat line, throttled to one per 60 ticks).
- **Per player.** `avaloria:beat_raevyx` / `avaloria:beat_varasuchus` are kill records granted by [boss-credit](boss-credit.md) to every player who damaged the dragon (offline players on next login). A teammate who didn't fight stays locked out; the quest text and the message say so. No separate unlock advancement: the planned `avaloria:nether_unlocked` was dropped because the lock reads the kill records directly.
- **What it covers.** Anything that fires Forge's `EntityTravelToDimensionEvent`: player-built and ruined portals (`changeDimension`), `/tp` and `/execute in ... run tp`, Waystones warps (inferred; sharestones and warp plates link across dimensions). A player riding a mount is checked too. Not covered: respawning at a Nether bed/anchor (no event; only reachable by someone already let in) and players already in the Nether on an existing world.
- **Quests.** Raevyx `253C7CD0AE3C4E35` and Varasuchus `00551D267A9B3AA4` say "Defeat 1 of 2: Raevyx or Varasuchus. Either one opens the Nether."; the Nether quest `432874174B22DA10` (`min_required_dependencies: 1`, subtitle "Requires 1 of 2 dragons: Raevyx or Varasuchus.") explains that each player needs their own kill ([ftb-quests](ftb-quests.md)).

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `requires_any` / `title` / `message` | `datapacks/avaloria_core/data/avaloria/dimension_locks/the_nether.json` | 1 of `avaloria:beat_raevyx`, `avaloria:beat_varasuchus` / "The Nether is sealed" / "Defeat Raevyx or Varasuchus first: damage one before it dies." | Who may enter and what refused players see. Re-read on `/reload`. |

## Changes

- 2026-12-20: Created (todo `nether-gate-progression`, finished and removed): the Nether lock, the creative/spectator exemption and `requires_any` in [dimension-locks](dimension-locks.md), and the Nether quest description. Tested headless with `--keep-running`/`--send` (`New World`): pass, joined in 36 s; log `[DimensionLocks] Loaded 2 dimension locks: [foolish:stellar_hollow, minecraft:the_nether]`. Survival without either kill record: `/execute in minecraft:the_nether run tp Developer 0 70 0` left the player in `minecraft:overworld`, one chat line `The Nether is sealed Defeat Raevyx or Varasuchus first: ...`. After `/advancement grant Developer only avaloria:beat_varasuchus`: reached `minecraft:the_nether`. After revoking it, `tp` back to the overworld worked. Creative without either record: reached the Nether. Portal walk-in: a `minecraft:nether_portal` block on obsidian with the player standing in it did nothing even with the record granted, because the hidden client sends no movement packets, so portals can't be tested headlessly. 1019 ERROR lines, none from the change. Not tested: real and ruined portals, Waystones and sharestones, a teammate who didn't fight, how the title looks.

## Gotchas

- Opposing Force `postNether = true` keeps `opposing_force:dicer` from spawning until any player has entered the Nether, so the gate also delays Dicers until someone beats Raevyx or Varasuchus.
- Existing worlds: dragon kills the old KubeJS scripts recorded are imported as kill records (`KubeJsRecordMigration`, [boss-progression](boss-progression.md)). A player with no recorded Raevyx or Varasuchus kill is locked out until they damage one that dies. Players already in the Nether stay there and can leave freely.
- Nether wart and other Nether items wait behind the gate; fermenting has an overworld path (brown mushrooms, [potions-cheaper](../todo/potions-cheaper.md)).
- When `/tp` is refused, the command still reports success (see [dimension-locks](dimension-locks.md#gotchas)).
