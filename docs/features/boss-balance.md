# boss-balance

The core mod removes surprise damage immunities, random dodges and dropped hits from bosses, and sets every boss's health, armor and per-attack damage from one JSON file per boss in `datapacks/avaloria_core/data/avaloria/boss_tuning/`. Plan and decisions: [todo/boss-balance-rebalance.md](../todo/boss-balance-rebalance.md).

## Files

- `docs/features/boss-balance.md` — this doc (audit below)

## How it works

Not built yet. The audit below is the input for the tuning files and mixins.

## Audit

From decompiled jars (2026-12-20); not yet checked in game except where Changes says so. "Removed" and "kept" follow the Decisions in the todo. Health / armor / strongest hit: mod value → tuned value. A boss's other attacks scale by the ratio of its strongest ordinary hit, unless a row gives them their own value.

### Ink Arena

| Boss | Health | Armor | Strongest hit | Attacks (type, amount, source) | Defences |
| --- | --- | --- | --- | --- | --- |
| `theinkarena:ink_titan` | 60 → 60 | 6 → 2 | 8 → 6 | melee `mob_attack` 8 (attribute); summons `titan_splotch` (3) on hurt | removed: in fire, thrown potions, effect clouds |
| `theinkarena:blot` | 300 → 100 | 10 → 2 | 9 → 8 | shockwave `indirect_magic` 6; melee `mob_attack` 9 + `indirect_magic` 5; `blot_tendril` `mob_attack` 8; `bloterupt` `indirect_magic` 5; touch `generic` 1; summons `titan_splotch` | removed: in fire, explosion, thrown potions, effect clouds. Kept: no fall damage; Resistance V for 5 s while emerging (intro) |

### Opposing Force

| Boss | Health | Armor | Strongest hit | Attacks | Defences |
| --- | --- | --- | --- | --- | --- |
| `opposing_force:guzzler` | 100 → 150 | 0 → 4 | 5 → 10 | slam `mob_attack` = attribute; summons `fire_slime` (3) | removed: type `fireImmune` (player fire burns it). Kept: lava and hot floor |
| `opposing_force:skyvern` | 6×segments+10 (130–148) → 150 | 0 → 4 | 9 → 10 | charge `mob_attack` = attribute | kept: segments ignore in wall, cactus, drowning, fall and forward damage to the head. Max health resets and heals on every load (mod behaviour); tuning re-applies after it |

### Saints Dragons (wild adults only; tamed dragons keep the mod's values)

| Boss | Health | Armor | Strongest hit | Attacks (config key) | Defences |
| --- | --- | --- | --- | --- | --- |
| `saintsdragons:volitans` | 160 → 250 | 6 → 6 | horn_gore 15 → 12 (r 0.8) | bite 12, claw 11, horn_gore 15, roar 10/7, burrow 30 (own value 12), ultimate 24 (hardcoded), breath 1.8/1.4 per tick, `volitans_poison_ball` 12, `volitans_spine`; dash 16 (ridden only) | removed: 35% reactive evade, magic while poisoned, Poison immunity. Kept: pufferfish, no fall damage. Taming stun 60 → 94 |
| `saintsdragons:raevyx` | 180 → 350 | 8 → 8 | bite 15 → 14 (r 0.93) | bite 15, horn_gore 15, lightning_beam 35 (per-tick drain), ground rend 5/10, dive impact 8–40 (own value, at most 14), roar 5, `raevyx_lightning_chain` 10, dash 10 | removed: dodge i-frames, 35% reactive dodge, invulnerable during ground rend, lightning. Kept: fall. Taming stun 60 → 117 |
| `saintsdragons:varasuchus` | 200 → 350 | 8 → 8 | bite_phase2 25 → 14 (r 0.56) | bite_phase1 15, bite_phase2 25, claw_attack 8, tail_attack 7, horn_gore 8/15.8, slash barrage 15 (hardcoded), tailguard_parry 10, dash_tail_swipe 10, dash_claw 15 | kept: tail-guard parry, half drowning damage. No taming stun |
| `saintsdragons:ignivorus` | 1350 → 1500 | 8 → 14 | fireball 70 → 26 (r 0.37); ultimate 200 → own value 40 | bite 50, body_slam 40, wing_swipe 15, stomp 18, magma_pillar 18, fireball 70 (`explosion`), fire_breath 80 per pulse (/10 or /20), ultimate 200 (`ignivorus_nova`), leap_slam 50, bulldoze 10 | removed: in fire, on fire, invulnerable during ultimate. Kept: lava and hot floor (its own magma); parts forward to the parent. Taming stun 100 → 111 |

### Luminous Beasts / Luminous Nether

Luminous Beasts specials deal the ATTACK_DAMAGE attribute (or a fraction of it) as a custom damage type with no entity, through `queueServerWork`; tuning the attribute tunes them. Luminous Nether hardcodes amounts. Normal and rare variants share a row.

| Boss (normal / rare) | Health | Armor | Strongest hit | Attacks | Defences |
| --- | --- | --- | --- | --- | --- |
| `tree_ent` / `cherry_tree_ent` | 180, 240 → 150 | 4 → 4 | 12, 15 → 10 | `tree_ent_damage` (also `gilded_ent`) | none |
| `hermit_king` / `golden_hermit_king` | 170, 210 → 150 | 15 → 4 | 10, 12 → 10 | `hermit_king_damage` | kept: invulnerable while hiding |
| `mummy` / `red_mummy` | 170, 225 → 150 | 5 → 4 | 12, 14 → 10 | melee + poison, blindness, nausea | kept: heals 10 per hit landed |
| `sea_viper` / `coral_sea_viper` | 190, 225 → 150 | 5 → 4 | 12, 11 → 10 | melee; `viper_damage` 3 / 5 | none |
| `yeti` / `arid_yeti` | 190, 240 → 150 | 5 → 4 | 12, 15 → 10 | `yeti_damage` attack and attack/4; snowball `freeze` 2; dirt ball `generic` 2 | none |
| `vile_gator` / `frigid_gator` | 190, 225 → 150 | 7 → 4 | 10, 12 → 10 | `vile_gator_damage` | kept: drowning |
| `bone_stalker` / `bogged_bone_stalker` | 190, 225 → 150 | 5 → 4 | 9, 11 → 10 | `stalker_damage`; summons shadows | none |
| `witch_doctor` / `woodland_witch_doctor` | 190, 250 → 150 | 0 → 4 | spells (arrow-like, base 2 / 4) | `spell` / `green_spell` | removed: wither, wither skull, arrows, potions, clouds. Kept: invisibility |
| `phoenix` / `wind_phoenix` | 200, 250 → 150 | 6 → 4 | 15 → 10 | fireball → `explode(null, 2)` | removed: in fire. Kept: no fall damage |
| `luminous_moth` / `albino_moth` | 200, 250 → 150 | 6 → 4 | 8 / 14 → 10 | `moth_damage` 8 (normal), 14 and 10 (rare), no entity | removed: in fire. Kept: no fall damage |
| `luminous_beasts:` and `luminous_nether:` `piglin_executioner` / `basalt_executioner` | 225, 270 → 250 | 6 → 8 | 14–16 → 14 | `executioner_damage`; Luminous Nether 14+4 / 16+6, retaliation 10 | removed: in fire; Luminous Nether piglin also arrows, lightning; Luminous Nether type `fireImmune`. Kept: fall, drowning; lava and hot floor for the Luminous Nether pair |
| `the_furnace` / `soul_furnace` (both mods) | 300, 360 → 250 | 4 → 8 | 16–18 → 14 | `furnace_damage`; Luminous Nether 18+6 / 18+8; summons embers | removed: in fire, explosion, arrows; Luminous Nether type `fireImmune`. Kept: lava and hot floor for the Luminous Nether pair |
| `horseless_headsman` / `the_scarecrow` | 300, 340 → 250 | 0 → 8 | 16, 18 → 14 | `executioner_damage`; retaliation = attribute; minions | removed: in fire, explosion. Kept: fall |
| `crimson_mushlin_king` / `warped_mushlin_king` | 240, 280 → 250 | 2 → 8 | 8, 10 → 14 | melee; projectiles when hurt (`infection_damage` 2 per tick) | none |

### Monster Expansion

All hits go through `applyDamageToTarget` as `mob_attack` from the boss: amount = ATTACK_DAMAGE × the attack's multiplier.

| Boss | Health | Armor | Strongest hit | Notes |
| --- | --- | --- | --- | --- |
| `monsterexpansion:ignathos` | 500 → 450 | 5 → 8 | 18 → 16 (attribute 6 → 5.33) | multipliers 1.5–3.0; tempered: 550 / 13 (re-tuned) |
| `monsterexpansion:rakoth` | 750 → 1000 | 5 → 12 | 60 → 22 (15 → 5.5) | multipliers up to 4.0 |
| `monsterexpansion:skrythe` | 750 → 1000 | 5 → 12 | 45 → 22 (15 → 7.33) | Seismic Roar ×10 = 150 → own value 40 |
| `monsterexpansion:leivekilth` | 1000 → 1000 | 5 → 12 | 80 → 22 (20 → 5.5) | Supercool Detonation ×10 = 200 → own value 40 |

Defences:
- Removed:
  - every effect was blocked; harmful effects now apply;
  - projectiles were ignored while stuck for more than 6 s;
  - the queue that holds hits during an attack dropped hits within 2 ticks; now every queued hit applies;
  - type `fireImmune` (all four): player fire burns them.
- Kept:
  - cactus;
  - lava and hot floor;
  - the queue itself;
  - body-part multipliers;
  - Leivekilth ice (×0.9 per unbroken part).
- The random projectile dodge in `isInvulnerableTo` is dead code (`nextInt(3) == 3`).

### Foolish

| Boss | Health | Armor | Strongest hit | Attacks | Defences |
| --- | --- | --- | --- | --- | --- |
| `foolish:scarlant_queen` | 260 → 600 | 10 → 10 | 5 → 18 | melee 5; capsule arrow (5); summons | kept: Resistance II while attacking |
| `foolish:thunderbird` | 340 → 600 | 6 → 10 | 14 → 18 | tick `mob_attack` 14; shock_charge, storm_mine, thunder arrow; spawns 10–16 lightning bolts around itself | removed: in fire, lightning (player-caused), explosion. Kept: fall; heals from lightning |
| `foolish:pyre` | 350 → 600 | 14 → 10 | 10 → 18 | AOE 10; `incinerator_fire` arrow 2 | removed: in fire, explosion. Kept: fall |
| `foolish:varmint_king` (`VarmintKing2Entity`) | 375 → 600 | 10 → 10 | 7 → 18 | melee 7; radium_charge 4; summons varmints | removed: in fire. Kept: fall |
| `foolish:terrorflora` | 400 → 600 | 6 → 10 | 6 → 18 | pollen, seedbomb 5; vines | kept: cactus; Resistance III for 7 s while attacking |
| `foolish:thrasher` | 400 → 600 | 8 → 10 | 10 → 18 | AOE 4/8/8; `vice_grip_damage` 2; `thrasher_tail_slap` 10 | kept: fall, drowning |
| `foolish:timewelder` | 400 → 600 | 16 → 10 | 7 → 18 | timewarp shots ×4 (5); time_vortex | none |
| `foolish:sacilic_abomination` | 400 → 600 | 10 → 10 | 10 → 18 | AOE 5; `bass_drop` 10 and 5; roar 4 | removed: explosion |
| `foolish:end_knight` | 200 → 400 | 14 → 10 | 19 → 16 | AOE 19; slowness swing | removed: in fire, dragon breath |
| `foolish:astralis` | 600 → 800 | 16 → 12 | 10 → 20 | tick 10; `explode(null, 10)`; starblade, starbomb, stardust | removed: in fire, lightning, explosion, dragon breath; the 1-in-10 Resistance XI for 3 s. Kept: fall, drowning; Resistance II during attacks |

### Cult of Azazel (netherman)

| Boss | Health | Armor | Strongest hit | Attacks | Defences |
| --- | --- | --- | --- | --- | --- |
| `netherman:azazel` | 800 code / 1200 config → 1200 | 0 → 12 | 8 → 24 | launch 8 (state 12), pull 5 (11), wind 5 (1), wheel 4 (3), midas `in_fire` 8 no entity (13), fangs `magic` 6, laser `magic` 5 no entity; summons statues and guardians | removed: type `fireImmune` (player fire burns him), the 20 heal on shield stun. Kept: lava and hot floor; in wall, falling block, cramming; scenes (states 7–10); shield stun (state 2); hold at 1 health from 5% (death scene) |
| `netherman:azazel_human` | 1000 → 1200 | 0 → 12 | charge 30 → 24 | stomp 25, scythe 15 / 25, spear 20, push 10, pull 20, charge 30 (hardcoded), splash `mob_projectile` 20, spike projectile 10 + wither, spike entity `magic` 10 no entity, earthquake places lava | removed: type `fireImmune` (player fire burns him), 25% dodge, invulnerable in state 13 (jump). Kept: lava and hot floor (his earthquake lava); states 11, 12, 22 (guard), 70 (phase change), below 5 (intro), 100/101/110/111 (death); hold at 1 health then death scene |

### bbv

| Boss | Health | Armor | Strongest hit | Attacks | Defences |
| --- | --- | --- | --- | --- | --- |
| `bbv:the_ender_dragon` | 1000 → 1300 | 0.4 → 12 | 40 → 24 | `Justincase4Procedure` (about 74 delayed lambdas): `mob_attack` 20/30/40 and `generic` 5, all with no entity | removed: in fire, lightning, explosion, player explosion, trident, anvil, dragon breath, wither, wither skull, thrown potions, effect clouds, `fireImmune`, `ignoreExplosion`. Kept: fall, cactus, drowning. Not checked: crystal shield, fireballs |

Left out on purpose: `theinkarena:natural_ink_titan` and `bbv:the_ender_dragonoverworld` (both banned in `boss_restrictions.json`).

### Attacks rules can't tell apart

None need a mixin:
- netherman states and saintsdragons and Monster Expansion abilities separate same-amount attacks (Azazel pull and wind, both 5).
- The no-entity attacks are attributed to the nearest boss (see How it works) and told apart by amount.
- Raevyx's dive impact and dash have no ability; one rule scales both and caps the result at 14.

## Config / tunables

None yet.

## Changes

- 2026-12-21 — Audit recorded from decompiled jars (todo step 1). Not checked in game.

## Gotchas

- Monster Expansion part-break and enrage thresholds are computed from the mod's health at construction, so retuned bosses break parts at the old absolute values.
