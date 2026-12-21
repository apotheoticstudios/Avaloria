# item-stats-alexandria

Rebalance item stats with The Config of Alexandria, our own item and mob config mod already used in Soulrend.

- **Feature:** `item-stats` (new; create `docs/features/item-stats.md`)
- **Added:** 2026-11-28
- **Progress:** 6/8 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-12-20. Change them here if the plan changes. Research facts for implementing: `four-todos-brief` in the orchestrator scratchpad (summarised in Notes where needed).

| Topic | Decision |
| --- | --- |
| Scope | Armor and weapons first. Tools, Curios and boss drops later. |
| Stat targets | The agent drafts a target table per tier of `SYSTEM_CONFIG` in `kubejs/server_scripts/armor.js` (armor and toughness per piece, weapon damage and speed), placing boss drop weapons on the ladder by hand, and stops for the user's review before applying any stats. |
| Disabling items | Inferred: out of scope. |
| Mob entries | Inferred: leave `entities/` untouched (boss tuning is in the core mod, [boss-balance-rebalance](boss-balance-rebalance.md)). |
| Target table | Approved by the user on 2026-12-20: the draft tier table, the boss-curve check, the per-set armor deltas and the weapon placements in the planning brief (copy them into `docs/features/item-stats.md` as the reference). |
| Gold position | GOLD sits between IRON and DIAMOND, as in `armor.js`: gold armor 11 → 17, golden sword 4 → 7. |
| Knockback resistance | Keep each set's value, capped at 0.15 per piece (max of tier value and capped current). |
| Monster Expansion armor | Left as its own Defense system this pass (no vanilla armor added); record its numbers in the doc. A core mod mixin making it tunable is a possible follow-up if Leivekilth or Skrythe armor proves too strong. |
| Off-ladder boss armor | Azazel, Blood Tempest, Dragonlord, Draconian and single Foolish or Luminous pieces wait for the later boss-drops pass. |
| Special weapons | Keep each weapon's attack speed and match damage per second; `foolish:infernal_alloy_axe` stays fast (8 / 2.0). |
| Netherite at Astralis | Accept the 2.8-hit low point; boss sets and enchantments cover it. |
| dev_team.json | The user's Minecraft name: `soldierdonkey`. |

## Steps

- [x] Add The Config of Alexandria (CurseForge project `1744424`) in the CurseForge app, latest 1.20.1 file. Run `./fetch.sh --generate` and commit `mods.json`.
- [x] Generate the files: launch a world, `/reload` (so KubeJS changes are in effect), `/alexandria regenerate`, `/alexandria regenerate tags`.
- [x] Decide what git tracks under `config/the_config_of_alexandria/`: `items/`, `entities/`, `settings/` and `.cache/` (its README says to ship `.cache/`); ignore `backups/`. Fill in `settings/dev_team.json`.
- [x] Write the stat target table in the feature doc.
- [x] Apply armor stats.
- [x] Apply weapon stats (tools, Curios and boss drops: later pass, per Scope).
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
- 2026-12-20: Scope: chose armor and weapons on the `SYSTEM_CONFIG` ladder over everything at once and over armor only matched to the boss curve.
- 2026-12-20: The user approved the draft target table and the recommended answers to the planner's seven questions.
