# villager-qol-trading-and-transport

Add villager quality of life: trade rerolling, easier transport, and zombie villagers that don't despawn.

- **Feature:** `villager-qol` (new; create `docs/features/villager-qol.md`)
- **Added:** 2026-11-28
- **Progress:** 4/5 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-12-20. Change them here if the plan changes. Research facts for implementing: `four-todos-brief` in the orchestrator scratchpad (summarised in Notes where needed).

| Topic | Decision |
| --- | --- |
| Rerolling | Trade Cycling (`mods/trade-cycling-forge-1.20.1-1.0.7.jar`, added by the user in the CurseForge app). Run `./fetch.sh --generate` and commit `mods.json`. |
| Transport | A minimal in-house core mod feature: pick up a villager as an item and place it back, nothing else (no farms, breeders or trader blocks). The item keeps the villager's full data (profession, level, trades, gossip). No other mod for transport. |
| Which zombie villagers persist | Those converted from villagers and those placed by village generation. Naturally spawned ones still despawn. |
| Structure zombie villagers | Any zombie villager placed by a structure template (Forge spawn type STRUCTURE), including modded villages and ruins, persists; also guarded with `MobSpawnEvent.AllowDespawn` because `letmedespawn` resets the persistence flag. |
| Villager item | Fire-resistant and never despawns when dropped. |
| JEI | No JEI entry for the villager item. |

## Steps

- [x] Check the chosen mods have a current Forge 1.20.1 file and license that suit the pack. Add them in the CurseForge app, run `./fetch.sh --generate`, commit `mods.json`.
- [x] Configure them; remove unwanted recipes in `datapacks/avaloria_core/` and hide them from JEI.
- [x] Core mod: mark a zombie villager persistent when a villager converts (`LivingConversionEvent.Post`). Confirm vanilla 1.20.1 despawn rules first, and that `letmedespawn` respects the flag.
- [x] Test rerolling, pickup and placement, conversion, walking far away and returning, and curing. Headless smoke test.
- [ ] Add a short quest or tip; update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `mods.json`, `config/` (new mod configs)
- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `datapacks/avaloria_core/`
- `docs/features/villager-qol.md`

## Notes

- 2026-11-28: A web search found 1.20.1 Forge builds of Easy Villagers and Trade Cycling listed on Modrinth. No 1.20.1 file was confirmed for Carry On. No files were downloaded.
- 2026-12-20: Mods: chose Trade Cycling plus an in-house pickup over Easy Villagers (rerolling only in its trader block, unused blocks) and Carry On (pack-wide carrying, no confirmed 1.20.1 file).
- 2026-12-20: Recommended answers accepted by the user.
- 2026-12-20: Trade Cycling has only a client config (`cycle_trades_button_location`) and no recipes, items or data, so step 2 had nothing to remove or hide. `config/trade_cycling-client.toml` is tracked like the other `*-client.toml` files. `--generate` also listed The Config of Alexandria; both went into one `fetch:` commit.
- 2026-12-20: Core mod `villagerqol/` done and tested headless with a temporary probe (results in the feature doc's Changes). letmedespawn does not respect `PersistenceRequired` (it resets it on item pickup); the `AllowDespawn` DENY backstop restores it, seen on a real server tick. Still for the user in game: the Trade Cycling button and key, real right-click pickup and placing, walking far away and returning, curing a kept zombie villager, the item in lava.
