# boss-balance-rebalance

Use the core mod to remove surprise damage immunities and damage caps from bosses, and to put boss health and damage on one progression curve.

- **Feature:** `boss-balance` (new; create `docs/features/boss-balance.md`)
- **Added:** 2026-11-28
- **Progress:** 0/9 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

- **What counts as a gotcha.** Recommended: remove damage-type immunities against player-usable damage (fire, lava, explosions, arrows, potions, lightning), random dodges, hidden invulnerable windows and dropped hits. Keep immunities that stop a boss dying to terrain (in wall, cramming, drowning, fall) and visible mechanics with counterplay (Skyvern segments, Hermit King hiding, End Dragon crystals, Leivekilth ice).
- **Health and damage targets.** Needs a value per progression stage. Recommended: draft a stage table from the current values below and tune from play.
- **Where health and damage are set.** Recommended: one core mod JSON per boss (health, outgoing damage multiplier). Alternative: health in Alexandria's `entities/` files ([item-stats-alexandria](item-stats-alexandria.md)). The core mod is recommended because much boss damage is hardcoded or in mod configs, so attributes alone don't control it.

## Steps

- [ ] Finish the audit below for every boss in the questline and ambush list, including event handlers and rare variants, and record it in the feature doc.
- [ ] Add mixin support to the core mod. An override that returns `false` from `hurt` never reaches Forge's damage events.
- [ ] Remove the chosen damage-type immunities.
- [ ] Remove the chosen dodges and invulnerable windows (saintsdragons, both Azazel forms, Monster Expansion).
- [ ] Fix Monster Expansion's dropped hits (see Notes).
- [ ] Core mod boss tuning JSON in `config/paxi/datapacks/avaloria_core/`, applied on spawn, reloadable with `/reload`.
- [ ] Scale outgoing boss damage by source entity, including projectiles and summoned attack entities.
- [ ] Test each boss in a running game from a temporary probe (boss bars from `boss_filter.js` and `beast_summoning.js` read max health at spawn).
- [ ] Headless smoke test; update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `config/paxi/datapacks/avaloria_core/`
- `config/netherman-common.toml`, `config/saintsdragons/server/attributes.toml`
- `kubejs/server_scripts/boss_progression/`
- `docs/features/boss-balance.md`

## Notes

2026-11-28: First audit, from decompiled jars. Health is the base value in code or config. Not checked in game.

| Boss | Health | Immunities, dodges and limits found |
| --- | --- | --- |
| `theinkarena:ink_titan` | 60 | in fire, thrown potions, effect clouds |
| `theinkarena:blot` | 300 | in fire, explosion, thrown potions, effect clouds |
| `opposing_force:guzzler` | 100 | none found |
| `opposing_force:skyvern` | 20 on the head (verify) | in wall, cactus, drowning, fall; segments forward damage to the head |
| `saintsdragons:volitans` | 160 | random evade; pufferfish; magic while poisoned |
| `saintsdragons:raevyx` | 180 | lightning, fall; dodge invulnerability frames; reactive dodge; invulnerable during ground rend |
| `saintsdragons:varasuchus` | 200 | tail-guard parry; half drowning damage |
| `saintsdragons:ignivorus` | 1350 | in fire, on fire, lava, hot floor; invulnerable during its ultimate |
| Luminous beasts | 210–360 | vary. Soul Furnace: in fire, arrows, explosion. Scarecrow: in fire, fall, explosion. Woodland Witch Doctor: arrows, potions, wither. Basalt Executioner, Albino Moth: in fire. Hermit King: invulnerable while hiding. Others not yet checked |
| `monsterexpansion:ignathos` | 500 | Monster Expansion rules below |
| `monsterexpansion:rakoth`, `monsterexpansion:skrythe` | 750 | Monster Expansion rules below |
| `monsterexpansion:leivekilth` | 1000 | rules below, plus ×0.9 damage per unbroken ice part (×0.59 with all five) |
| `foolish:scarlant_queen` | 260 | none found |
| `foolish:thunderbird` | 340 | in fire, fall, lightning, explosion |
| `foolish:pyre` | 350 | in fire, fall, explosion |
| `foolish:varmint_king` (verify class) | 375 | in fire, fall |
| `foolish:terrorflora` | 400 | cactus |
| `foolish:thrasher` | 400 | fall, drowning |
| `foolish:timewelder` | 400 | none found |
| `foolish:sacilic_abomination` | 400 | explosion |
| `foolish:end_knight` | 200 | in fire, dragon breath |
| `foolish:astralis` | 600 | in fire, fall, drowning, lightning, explosion, dragon breath |
| `netherman:azazel` | 1200 (config) | in wall, falling block, cramming; invulnerable in attack states 2 and 7–10; shield stun every few hits; held at 1 health from 5% |
| `netherman:azazel_human` | 1000 (config) | 25% dodge; invulnerable in boss states 11, 12, 13, 22, 70 |
| `bbv:the_ender_dragon` | 1000 | in fire, fall, cactus, drowning, lightning, explosions, trident, anvil, dragon breath, wither, potions, effect clouds |

- 2026-11-28: Monster Expansion large monsters ignore cactus damage and ignore projectiles while stuck. While one is attacking, incoming hits are cancelled and queued (`LargeMonsterUninterruptibleEvents`); `applyQueuedDamage` then applies only the first, because the rest fall within 2 ticks and are discarded. This acts as a damage cap.
- 2026-11-28: No explicit per-hit damage cap was found in any boss.
