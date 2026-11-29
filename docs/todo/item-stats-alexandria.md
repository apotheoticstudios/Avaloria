# item-stats-alexandria

Rebalance item stats with The Config of Alexandria, our own item and mob config mod already used in Soulrend.

- **Feature:** `item-stats` (new; create `docs/features/item-stats.md`)
- **Added:** 2026-11-28
- **Progress:** 0/8 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **Scope.** Armor, weapons, tools, Curios items, boss drops. Recommended: armor and weapons first.
- **Stat targets.** Needs a target per tier. Recommended: use the tiers in `SYSTEM_CONFIG` (`kubejs/server_scripts/armor.js`) as the ladder, so crafting cost and stats agree.
- **Disabling items.** Alexandria can also hide and disable items. Recommended: out of scope here.
- **Mob entries.** Recommended: leave `entities/` untouched unless [boss-balance-rebalance](boss-balance-rebalance.md) chooses Alexandria for boss health.

## Steps

- [ ] Add The Config of Alexandria (CurseForge project `1744424`) in the CurseForge app, latest 1.20.1 file. Run `./fetch.sh --generate` and commit `mods.json`.
- [ ] Generate the files: launch a world, `/reload` (so KubeJS changes are in effect), `/alexandria regenerate`, `/alexandria regenerate tags`.
- [ ] Decide what git tracks under `config/the_config_of_alexandria/`: `items/`, `entities/`, `settings/` and `.cache/` (its README says to ship `.cache/`); ignore `backups/`. Fill in `settings/dev_team.json`.
- [ ] Write the stat target table in the feature doc.
- [ ] Apply armor stats.
- [ ] Apply weapon, tool and Curios stats.
- [ ] `/alexandria reload` and `/alexandria verify`; check tooltips in game; headless smoke test.
- [ ] Update feature doc, feature map, docs index, mod-configs doc and CHANGELOG.md.

## Files

- `config/the_config_of_alexandria/`
- `mods.json`, `.gitignore`
- `docs/features/item-stats.md`, `docs/features/mod-configs.md`

## Notes

- 2026-11-28: Soulrend-Development ships `the_config_of_alexandria-1.2.12-1.20.1.jar`. It needs Forge 47.4.10 or later (we use 47.4.15); Curios and JEI are optional.
- 2026-11-28: An edited `attributes` list replaces the item's default attributes. Edited values stay when mods update; untouched entries follow the game.
- 2026-11-28: Attributes don't cover everything. Some abilities have their own numbers, for example the damage multipliers in `config/saintsdragons/server/tools_and_armor.toml`.
