# boss-balance-rebalance

Use the core mod to remove surprise damage immunities and damage caps from bosses, and to put boss health and damage on one progression curve.

- **Feature:** `boss-balance` (new; create `docs/features/boss-balance.md`)
- **Added:** 2026-11-28
- **Progress:** 8/9 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-11-29. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| What counts as a gotcha | Remove immunities to damage players can deal (fire, lava, explosions, arrows, potions, lightning and the like), random dodges, hidden invulnerable windows and dropped hits. Keep immunities that stop terrain deaths (in wall, cramming, drowning, fall) and visible mechanics with counterplay (Skyvern segments, Hermit King hiding, End Dragon crystals, Leivekilth ice). |
| Azazel death scene | The first Azazel's hold at 1 health from 5% stays: it is his visible death scene. |
| Health and damage source | One core mod JSON per boss in `datapacks/avaloria_core/`: health, armor, armor toughness and per-attack damage values, for every boss. No single damage multiplier. An attack that isn't listed keeps the mod's value. Where possible, the core mod takes priority over the `netherman` and `saintsdragons` configs. |
| Attack matching | JSON rules match boss damage on the boss, the projectile or summon, the damage type and the original amount. Mixins name only the attacks that rules can't tell apart. Netherman and Saints Dragons attacks with config values use those names. Unmatched boss damage is logged. |
| Config priority | For `netherman` and `saintsdragons` bosses, the JSON can list per-attack damage values that override the config values for that boss entity. A listed value wins; an unlisted attack keeps the config value. The shared config is not rewritten. |
| Tamed dragons | Boss tuning and the immunity, dodge and invulnerability removals apply only to wild dragons. A tamed dragon behaves as the mod intends. |
| Timed invulnerability | Guards stay invulnerable: the Azazel shield stun, True Azazel's guard states (`11`, `12`, `22`) and phase change (`70`), and the Varasuchus tail-guard parry. Attacks become hittable: True Azazel's jump attack (`13`), Raevyx ground rend and the Ignivorus ultimate. Azazel intro, mercy and death scenes stay invulnerable. |
| Armor | The core mod JSON also sets armor and armor toughness. It wins over the mod configs; a field left out keeps the mod's value. Leivekilth ice and Monster Expansion body-part multipliers stay. |
| Targets | Start from the draft curve under Stat targets, then tune from play. |
| Weaker attacks | Start by scaling all of a boss's attacks by the same ratio as its strongest hit. |
| Beast variants | Normal and rare Luminous variants share their stage's health, armor and strongest hit. |
| Monster Expansion dropped hits | Keep the queue that holds hits during attacks, and apply every queued hit: remove the 2-tick check in `applyQueuedDamage`. |
| Azazel shield stun heal | Removed: the shield stun no longer restores 20 health. |
| Monster Expansion effects | Large monsters accept harmful effects (`MobEffectCategory.HARMFUL`) from any source; other effects stay blocked. |
| Monster Expansion ×10 attacks | Skrythe's Seismic Roar and Leivekilth's Supercool Detonation get their own listed damage values in the boss JSON; the stage's strongest hit is set from the ordinary top attacks. |
| Self-applied Resistance | Resistance at amplifier 4 or higher counts as invulnerability: Astralis's 1-in-10 Resistance XI is removed; the Blot's Resistance V while emerging stays (intro). Resistance II–III buffs (Terrorflora, Astralis, Scarlant Queen) stay as visible defences. |
| Taming stun | The wild-dragon taming-stun health threshold scales by the same ratio as the dragon's retuned health. |
| Boss heals | Kept: Mummy lifesteal and Thunderbird lightning healing (visible, with counterplay). |
| Reload | `/reload` also updates bosses that already exist, keeping their health percentage. |
| Own lava and fire | Both Azazel forms and Ignivorus stay immune to lava and hot-floor damage (their own earthquake lava and fire); fire a player causes still burns them. |
| Ignivorus ultimate | Its own listed value, draft 40, like the Monster Expansion ×10 attacks. |
| Volitans and Raevyx scaling | Scale from the strongest ordinary melee attack; burrow and dive impact get their own listed values. |
| Test probe | A dev-only `/bossbalance probe` command in the core mod that prints a boss's applied stats and logs matched attack rules. |

## Stat targets

Draft starting values, not play-tested. Strongest hit is damage before the player's armor (20 is a full health bar); a boss's other attacks scale by the same ratio. Normal and rare Luminous variants use the same row. The Blot is the stage 1 boss, following [ftb-quests-group-ink-arena](ftb-quests-group-ink-arena.md), and the Ink Titan is its miniboss.

| Stage | Bosses | Health | Armor | Strongest hit |
| --- | --- | --- | --- | --- |
| 1 minor | Ink Titan | 60 | 2 | 6 |
| 1 | Blot | 100 | 2 | 8 |
| 2 | Guzzler, Skyvern | 150 | 4 | 10 |
| 3 minor | Act I Luminous beasts | 150 | 4 | 10 |
| 3 | Volitans | 250 | 6 | 12 |
| 4 | Raevyx, Varasuchus | 350 | 8 | 14 |
| 5 minor | Nether beasts and Scarecrow | 250 | 8 | 14 |
| 5 | Ignathos | 450 | 8 | 16 |
| 6 | Foolish bosses before Astralis, except the End Knight | 600 | 10 | 18 |
| 6 minor | `foolish:end_knight` | 400 | 10 | 16 |
| 7 | Astralis | 800 | 12 | 20 |
| 8 | Rakoth, Skrythe, Leivekilth | 1000 | 12 | 22 |
| 9 | Azazel, True Azazel | 1200 | 12 | 24 |
| 10 | Ender Dragon | 1300 | 12 | 24 |
| 11 | Ignivorus | 1500 | 14 | 26 |

## Steps

- [x] Finish the audit below for every boss in the questline and ambush list, including event handlers and rare variants. Record it in the feature doc, with each attack and any attacks that match rules can't tell apart.
- [x] Add mixin support to the core mod. An override that returns `false` from `hurt` never reaches Forge's damage events.
- [x] Remove immunities to player-dealt damage types (wild dragons only for `saintsdragons`). Keep terrain protections.
- [x] Remove random dodges and the attack invulnerability listed under Timed invulnerability (wild `saintsdragons`, both Azazel forms, Monster Expansion). Keep guards, other visible mechanics with counterplay and the Azazel scenes. Remove the Azazel shield stun heal.
- [x] Mixin Monster Expansion's `applyQueuedDamage` so every queued hit applies, and remove its projectile immunity while stuck.
- [x] Core mod boss tuning JSON in `datapacks/avaloria_core/`, with health, armor, armor toughness and per-attack damage, applied on spawn. `/reload` re-reads it and updates existing bosses, keeping their health percentage. Start from Stat targets. For `netherman` and wild `saintsdragons` bosses, support per-attack damage values that override `config/netherman-common.toml` and `config/saintsdragons/server/attributes.toml` where possible.
- [x] Apply per-attack damage for every boss, including projectiles and summoned attack entities: match rules on damage events, mixins only where two attacks can't be told apart, and a log line for unmatched boss damage.
- [ ] Test each boss in a running game with `/bossbalance probe on` (logs every boss hit, matched rule and unmatched attack to `logs/latest.log`) and retune `datapacks/avaloria_core/data/avaloria/boss_tuning/` from play. Done headless: stats of every file, `/damage` rule checks, 20 s AI fights (see the feature doc's Changes). Needs a player in game:
  - fight each boss once; check the `[BossBalance] unmatched` lines and add rules for them (expected: Luminous Beasts specials not driven by the attribute, witch doctor spells, Thunderbird shock charge and storm mine, Scarlant capsule, Timewelder shots, Varmint radium charge, Ignivorus flames and bulldoze, Raevyx dive impact and dash);
  - Azazel: the shield stun no longer heals 20; True Azazel: the jump attack (state 13) takes hits, guards 11, 12, 22 and 70 still block, no 25% dodge;
  - Raevyx ground rend and the Ignivorus ultimate take hits; the Varasuchus tail guard still parries;
  - Monster Expansion: two hits in the same tick while Rakoth attacks both apply; arrows hit Skrythe stuck in a hole for 6+ s; Seismic Roar and Supercool Detonation deal 40 (`rule: … SEISMIC_ROAR`);
  - taming: a wild Volitans is stunned at about 94 health; after taming its max health is 160;
  - Ignathos turned tempered keeps 450 health / 5.33 attack;
  - the Thunderbird still heals from its own lightning and isn't hurt by it; Astralis isn't hurt by its own explosion.
  - boss bars read the tuned max health.
- [x] Headless smoke test; update feature doc, feature map, docs index and CHANGELOG.md.

## Files

- `mod-src/avaloria/`, `mods/avaloria-1.0.0.jar`
- `datapacks/avaloria_core/`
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

- 2026-11-28: Monster Expansion large monsters ignore cactus damage and ignore projectiles while stuck. While one is attacking, incoming hits are cancelled and queued (`LargeMonsterUninterruptibleEvents`); `applyQueuedDamage` then applies only the first, because the rest fall within 2 ticks and are discarded. This acts as a damage cap (limited in effect; see the 2026-11-29 note).
- 2026-11-28: No explicit per-hit damage cap was found in any boss.
- 2026-11-29: Gotchas: chose removing hidden and random defences over removing every defence (loses signature mechanics and allows terrain deaths), removing only randomness and caps (potions, fire and explosives would still silently fail), and turning immunities into resistance (another hidden value to tune).
- 2026-11-29: Health and damage source: chose a core mod JSON per boss over splitting tuning between mod configs and the core mod, and over Alexandria `entities/` files (attributes don't control hardcoded damage). The core mod is to take priority over the `netherman` and `saintsdragons` configs where possible.
- 2026-11-29: Config priority: chose per-attack values in the core JSON over ignoring both configs and applying a multiplier, and over multiplying on top of the configs. It gives control of single attacks with clear priority. How easily the two mods' values can be overridden was not checked.
- 2026-11-29: Tamed dragons: chose wild dragons only over tuning every dragon of the species, and over stats for all with defences removed only from wild ones. The goal is fair boss fights, not changed pets.
- 2026-11-29: Timed invulnerability: chose keeping guards and removing attack immunity over removing every timed window and over keeping every animated one. A guard pose tells the player to wait; immunity during an attack does not.
- 2026-11-29: Targets: chose adopting a draft curve now over fixing only outliers (curve stays uneven) and waiting for the item stats rebalance (blocks the work). The values live in reloadable files that are cheap to retune.
- 2026-11-29: Further reading of `AbstractLargeMonster`: `hurt` still calls vanilla `hurt`, so the normal hit cooldown applies before a hit is queued. The extra loss is limited to hits landing within a tick of each other, such as a stronger follow-up or damage that ignores the cooldown. Not tested in game.
- 2026-11-29: Dropped hits: chose applying every queued hit over removing the queue, which keeps attacks uninterruptible.
- 2026-11-29: Damage tuning: chose per-attack values for every boss over adding a single multiplier for `netherman` and `saintsdragons` bosses. More work, but finer control.
- 2026-11-29: Attack matching: chose rules plus a few mixins over rules alone (identical attacks can't be separated) and a mixin for every attack (very large and fragile). The mods contain about 550 damage calls, including those of non-boss mobs.
- 2026-11-29: Blot stats changed from stage 3 to between stages 1 and 2, because it is now required before the Guzzler.
- 2026-11-29: The Ink Titan became a miniboss (60 health, 2 armor, hit 6) and the Blot took the stage 1 values (100 health, 2 armor, hit 8).
- 2026-12-20: Monster Expansion effects: chose harmful effects from any source over only player-sourced harmful effects (needs an `addEffect` hook, unclear cloud sources) and allowing every effect (buffs could help the boss).
- 2026-12-20: Answers to the implementation planner's questions; the plan itself is in the orchestrator scratchpad (`plans/boss-balance-rebalance.md`), including a self-damage guard (a boss ignores its own damage, sourceless explosions and non-player lightning).
- 2026-12-21: Step 2 (mixin support) was already done by the core mod for structure-limits (`avaloria.mixins.json`, see `docs/features/core.md` "Mixins"); ticked without further work.
- 2026-12-21: Inferred: every tuned boss whose entity type is `fireImmune` (most of them: see the feature doc's Removed immunities) loses that flag but keeps lava and hot-floor immunity, and lava doesn't set it alight. Fire a player causes burns it. Mirrors the "Own lava and fire" decision for the Azazels and Ignivorus, which the plan's fire-immunity list left out for the Monster Expansion and Luminous Nether bosses.
- 2026-12-21: Inferred: every projectile or summon `scale` rule whose base amount wasn't measured has a `max` of its stage's strongest hit, after the probe measured Terrorflora's pollen at 16 instead of the assumed 5 (it would have hit for 48). Mirrors the dive-impact cap decision.
- 2026-12-21: Inferred: tamed Monster Expansion monsters are not tuned either (any `TamableAnimal.isTame()`), like tamed dragons.
- 2026-12-21: Inferred: Volitans's ultimate (24, hardcoded) scales by the ordinary-melee ratio (0.8 → 19.2), like the other Volitans attacks; only burrow (12) and Raevyx's dive impact (at most 14) get their own values, as decided.
