# item-stats-tools-curios-boss-drops

The second item-stats pass: the items the first pass ([item-stats](../features/item-stats.md), armor and weapons on the `SYSTEM_CONFIG` ladder) left at their mod values on purpose.

- **Feature:** `item-stats` ([doc](../features/item-stats.md))
- **Added:** 2026-12-21
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

## Steps

- [ ] Off-ladder boss armor: place `netherman:azazel_*`, `saintsdragons:blood_tempest_*`, `saintsdragons:dragonlord_*`, `saintsdragons:draconian_*` and the single Foolish and Luminous pieces (`swamp_beast_chestplate`, `enderskates_boots`, `scarlet_crown_helmet`, `shellmet_helmet`, `pumpkin_helmet_helmet`, …) on the ladder by stage, like the boss weapons (current values in the feature doc, "Numbers that don't live in plain attributes").
- [ ] Weapons left at mod values: `tmg:scythe` (10 / 2.0, source not traced), `opposing_force:blade_of_the_mountain`, `vile_boulder`, `sawblade`, `umber_dagger`, `tomahawk`, `foolish:sandbone_saber_sword`, `immortal_artillery_melee`, `mutilator_sword`, `leaf_fan`, `starburger`, the staves, `foolish:timewelder_spear`, `nether_spear`, `theinkarena:soul_brush`, `legionary:cudgel`, `minecraft:trident`, `luminous_nether:gold_cultist_axe`, the `goblins:` weapons, the `farmersdelight:` knives and skillet.
- [ ] Tools (pickaxes, shovels, hoes, and the tier tools' attack values) per tier.
- [ ] Curios and other accessory attributes.
- [ ] Decide whether Monster Expansion's hardcoded armor Defense needs a core mod mixin to become tunable (only if Leivekilth or Skrythe armor proves too strong in play).
- [ ] Add the targets to `python/item-stats/targets.json`, run `apply_targets.py`, `/alexandria reload` and `verify`; update feature doc, feature map and CHANGELOG.md.

## Files

- `python/item-stats/targets.json`, `python/item-stats/apply_targets.py`
- `config/the_config_of_alexandria/items/`
- `docs/features/item-stats.md`

## Notes

- 2026-12-21: Split off from `item-stats-alexandria` (its Scope decision: armor and weapons first; tools, Curios and boss drops later). Inferred: a follow-up todo keeps the deferred scope visible once the first todo closes (mirrors the todo workflow in `docs/todo/README.md`).
