# boss-balance

The core mod removes surprise damage immunities, random dodges and dropped hits from bosses, and sets every boss's health, armor and per-attack damage from one JSON file per boss in `datapacks/avaloria_core/data/avaloria/boss_tuning/`. Plan and decisions: [todo/boss-balance-rebalance.md](../todo/boss-balance-rebalance.md).

## Files

- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossbalance/BossBalance.java` — registers the listeners (from `Avaloria`'s constructor)
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossbalance/BossDefences.java` — removed damage types, tuned-boss check, self-hazard guard, lava rule
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossbalance/BossProbe.java` — dev command `/bossbalance probe`
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossbalance/StatApplier.java` — applies base attributes on join, `/reload` and after mod resets
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossbalance/compat/SaintsDragonsCompat.java` — Saints Dragons hooks (stats after config, taming, taming stun)
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossbalance/BossStates.java` — a boss's current attack state, for rules and the probe
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossbalance/Attribution.java` — finds the boss behind a damage source
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossbalance/DamageTuner.java` — matches attack rules and scales the damage; unmatched log
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossbalance/compat/MonsterExpansionCompat.java`, `NethermanCompat.java` — attack states
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossbalance/data/` — `BossTuning`, `AttackRule` (codecs), `BossTuningData` (loader)
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/mixin/bossbalance/` — boss mixins (listed under How it works)
- `mod-src/avaloria/src/main/resources/avaloria.mixins.json` — lists the mixins as `bossbalance.<Class>`
- `mod-src/avaloria/build.gradle`, `mod-src/avaloria/gradle.properties`, `mod-src/avaloria/src/main/resources/META-INF/mods.toml` — compile-only Saints Dragons, Cult of Azazel, GeckoLib and Architectury jars from `mods/`; optional dependencies `saintsdragons`, `netherman`
- `datapacks/avaloria_core/data/avaloria/boss_tuning/` — one file per boss (normal and rare variants share one)
- `mods/avaloria-1.0.0.jar`
- `datapacks/avaloria_core/README.md`, `datapacks/avaloria_core/CHANGELOG.md` — the pack's file list and changelog
- `docs/features/boss-balance.md` — this doc (audit below)

## How it works

### Tuning files

`BossTuningData` loads `data/<ns>/boss_tuning/*.json` on every (re)load and indexes them by entity type. A file lists `entities` (required). An unknown ID from a loaded mod is logged as `[BossBalance] Unknown entity <id> in boss_tuning <file>`; IDs of mods that aren't installed are skipped quietly. The load logs `[BossBalance] Loaded N boss_tuning files for M entities`.

A **tuned boss** (`BossDefences.tuning`) is a living entity whose type has a file, that isn't a baby and isn't tamed (`TamableAnimal.isTame()`). Tamed dragons and tamed Monster Expansion monsters are therefore never tuned and keep the mod's behaviour.

### Stats

`StatApplier.apply` sets the base value of `MAX_HEALTH`, `ARMOR`, `ARMOR_TOUGHNESS` and `ATTACK_DAMAGE` for each field the file has (a field left out keeps the mod's value; modifiers such as Raevyx's supercharge stay on top) and keeps the boss's health percentage:
- a boss joining a level for the first time (not loaded from disk, never tuned) starts at full health;
- otherwise the fraction is health / the max we last applied (persistent-data key `avaloria_tuned_max`), so a mod that resets the max on load (Saints Dragons, Azazel's config) doesn't change it;
- except when the mod has just healed the boss to its own max (Skyvern on every load, Ignathos tempering): then full;
- Azazel at 5% or less (his death scene) is left alone, because his `setHealth` would restart it.

It runs:
- on `EntityJoinLevelEvent` (low priority, after [boss-progression](boss-progression.md)'s spawn filter), after spawn setup and after loading: this covers Skyvern's segment reset, Azazel's config reset in `finalizeSpawn` and beast pit summons;
- on `/reload` for every loaded boss (`Re-applied boss_tuning to N loaded bosses`);
- after Saints Dragons' `applyConfiguredHealthAndArmor` (`DragonEntityMixin`, TAIL) for a dragon in a level (growing up, breeding) or being loaded after we tuned it;
- after Ignathos turns tempered (`IgnathosEntityMixin`, TAIL on `onBecomeTempered`, which resets it to 550 / 13).

Taming a dragon (`DragonEntityMixin`, TAIL on `tame`) restores the configured health and armor (`getConfiguredDragonAttributes()`) at the same percentage. A wild dragon's taming stun (`getTamingThreshold`, RETURN in `VolitansMixin`, `RaevyxMixin`, `IgnivorusMixin`) scales by tuned health / configured health, capped at max health: Volitans 60 → 93.75, Raevyx 60 → 116.7, Ignivorus 100 → 111.1.

[boss-progression](boss-progression.md)'s boss bars read `getMaxHealth()` every 10 ticks, so they follow.

### Attack damage

A file's `attacks` is a list of rules. **Match** fields, all optional and combined with AND (a rule with none matches every hit from the boss):

| Field | Matches |
| --- | --- |
| `entities` | only these of the file's entities (normal and rare variants with different hardcoded amounts) |
| `ability` | the boss's state when the hit lands (`BossStates`): Saints Dragons ability name (`volitans_bite`), Monster Expansion ability enum name (`SEISMIC_ROAR`), netherman state number (`"12"`: Azazel's `ATTACK_STATE`, True Azazel's `BOSS_STATE`) |
| `direct` | entity type of `source.getDirectEntity()`: a projectile or summon |
| `type` | damage type ID (`minecraft:mob_attack`) or tag (`#minecraft:is_explosion`) |
| `amount` | the raw amount (before a player's difficulty scaling), within ±0.01 |
| `no_entity` | `true`: only hits with neither attacker nor direct entity |

**Result**: `damage` (the target value; factor = damage / base, where base is the Saints Dragons species config value of `config_key` when given — `abilityDamage(key)`, so the mod's hunger, supercharge and armour-pen multipliers stay — else `base`, else `amount`, else the raw amount, i.e. an absolute replacement), or `scale` (the factor itself). `max` caps the result (Raevyx dive impact: at most 14). `name` is for the log and this doc. The first matching rule wins, so specific rules go first. A hit no rule matches keeps the mod's value. The drafts follow the decision that a boss's other attacks scale by its strongest ordinary hit's ratio; the ×10 Monster Expansion attacks, the Ignivorus ultimate, Volitans burrow and Raevyx dive impact have their own values.

Flow (`DamageTuner`):
1. `LivingAttackEvent` (lowest priority, uncancelled; for players it is posted from `Player.hurt` with the raw amount): `Attribution.find` gets the boss, the first matching rule gives the factor, stored for this `DamageSource` instance.
2. `LivingHurtEvent` (high priority): the amount (already difficulty-scaled for players) is multiplied by the stored factor. Easy/hard mode ratios are kept. Pending factors are cleared every server tick.

`Attribution.find`, in order:
1. the attacker (`getEntity()`) is a tuned boss;
2. the direct entity is;
3. the direct entity's owner is (`Projectile`, `TraceableEntity`, `OwnableEntity`);
4. the attacker's or direct entity's type is named in some rule's `direct` (titan splotch, blot tendril, fire slime): the nearest tuned boss within 32 blocks of the victim whose file has such a rule; only `direct` rules can match;
5. no entity at all, and some `no_entity` rule's `type` matches: the nearest tuned boss within 32 blocks whose file has one; only `no_entity` rules can match.

A boss's plain melee (`doHurtTarget`) already uses the tuned `ATTACK_DAMAGE`, so it needs no rule. Boss damage no rule matches is logged once per distinct attack (until `/reload`): `[BossBalance] unmatched: boss=<id> ability=<state> direct=<id> type=<id> amount=<raw>`, except plain `mob_attack` melee from a file that sets `attack_damage`.

### Removed immunities

Mixins in `mixin/bossbalance/` (all `@Pseudo`, `remap = false` with SRG names for the other mods' classes):

| Mixin | Target | Change |
| --- | --- | --- |
| `McreatorBossHurtMixin` | `hurt` (`m_6469_`) of the Ink Arena, Foolish, Luminous Beasts, Luminous Nether and bbv bosses in the audit | Redirects `source.is(ResourceKey)` to `BossDefences.checkType`: the types in `BossDefences.REMOVED` (in fire, on fire, lava, hot floor, explosion, player explosion, lightning, dragon breath, wither, wither skull, trident, anvil, magic, indirect magic) never match, kept ones (fall, drowning, cactus) still do. Redirects `getDirectEntity()` to null for thrown potions, effect clouds and arrows, which these methods only use for immunity checks. The mods' own hurt procedures still run. |
| `EntityFireMixin` | vanilla `Entity.fireImmune`, `Entity.lavaHurt` | A tuned boss whose type is fire immune isn't any more. Bosses that keep lava immunity (below) aren't hurt or set alight by lava. |
| `BbvDragonMixin` | bbv `TheEnderDragonEntity` `fireImmune`, `ignoreExplosion` | Both false while tuned. |
| `VolitansMixin` | Volitans `hurt`, `canBeAffected` | Wild only: takes magic damage while poisoned, accepts Poison, no 35% reactive evade (`tryReactiveHitEvade`). |
| `RaevyxMixin` | Raevyx `hurt` | Wild only: lightning hurts it; no dodge i-frames (`dodgeIFramesTicks` reads 0), no invulnerability during ground rend, no 35% reactive dodge (`tryReactiveHitDodge`). Fall stays off. |
| `IgnivorusMixin` | Ignivorus `hurt` | Wild only: in fire and on fire hurt it, lava and hot floor still don't; the ultimate is hittable (`isAbilityActive` in `hurt` reads false). |
| `AzazelEntityMixin` | netherman `AzazelEntity.startDefenseStun` | The shield stun no longer heals 20. The stun itself (state 2), the scenes (7–10) and the hold at 1 health from 5% stay. |
| `AzazelHumanEntityMixin` | netherman `AzazelHumanEntity` `hurt` | The jump attack (boss state 13) is hittable (`@ModifyConstant` on the one `13` in `hurt`) and the 25% dodge is gone (the one `0.25f`). Guard (11, 12, 22), phase change (70), intro and death states stay invulnerable. |
| `LargeMonsterMixin` | Monster Expansion `AbstractLargeMonster` `canBeAffected`, `applyQueuedDamage`, `isInvulnerableTo` | Harmful effects (`MobEffectCategory.HARMFUL`) apply from any source; other effects stay blocked. Hits cancelled and queued while the monster attacks (`LargeMonsterUninterruptibleEvents`) are all applied afterwards, in order, through `actuallyHurt` (the read of `lastHurtTick` returns `tickCount - 2`, so the check that dropped hits within 2 ticks always passes); the queue itself stays, so attacks are still uninterruptible. Projectiles hit a monster stuck for more than 6 s (`isStuckForLongerThan` reads false). Cactus stays. |

`BossDefences.onLivingAttack` (`LivingAttackEvent`, high priority) then refuses, for a tuned boss:
- **its own damage** (`source.getEntity()` is the boss: its fireballs, explosions it owns, its lightning);
- **ownerless explosions** (`explode(null, …)`: Astralis, the Phoenix fireball, beds and anchors);
- **lightning no player caused**: a bolt counts as player-caused when `EntityStruckByLightningEvent` saw it with a `getCause()` (a channeling trident) that tick, or when the source's entity is a player. The Thunderbird's own bolts and its lightning heal are untouched;
- **lava and hot floor** for bosses that keep lava immunity: every tuned boss whose entity type is fire immune (Ink Titan, Blot, Guzzler, Pyre, Thunderbird, Varmint King, End Knight, Astralis, both Azazels, bbv's dragon, the four Monster Expansion bosses, and the Luminous executioners, furnaces, Headsman, Scarecrow, phoenixes and moths) and Ignivorus. Fire a player causes (fire aspect, flame, flint and steel) still burns them.

`BossDefences.onEffectApplicable` (`MobEffectEvent.Applicable`) refuses Resistance at amplifier 4 or more (80%+ reduction, i.e. invulnerability) on a tuned boss unless its file sets `allow_full_resistance` (the Blot, for Resistance V while it emerges). This removes Astralis's 1-in-10 Resistance XI; the Resistance II–III buffs of Terrorflora, Astralis and the Scarlant Queen stay.

A player's TNT (owned by the igniter), creepers, end crystals and channeling tridents still hurt bosses.

### Probe

`/bossbalance probe` (permission 2) prints the nearest boss within 64 blocks that has a tuning file: file, whether it is tuned, health / max, base armor, toughness and attack damage (current value in brackets when modifiers change it), and its attack state. `/bossbalance probe on` logs every hurt event a boss deals or takes (`[BossBalance] hit: victim=… type=… attacker=… direct=… state=… amount=…`, final amount after all handlers) and every matched rule (`[BossBalance] rule: boss=… rule='…' raw=… factor=…`); `off` stops it. Use it with the unmatched log to retune from play.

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

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `entities` | `boss_tuning/<boss>.json` | required | Entity IDs the file covers |
| `health`, `armor`, `armor_toughness`, `attack_damage` | same | mod value | Base attributes, applied on join and `/reload` (health percentage kept). Luminous Beasts and Monster Expansion attacks derive from `attack_damage` |
| `attacks[]` | same | none | Per-attack damage rules (see Attack damage) |
| `allow_full_resistance` | same | false | Allows self-applied Resistance IV or more (Blot intro) |

## Changes

- 2026-12-21 — Headless smoke test from a cold start (todo step 9): pass, joined `saves/New World` after 34 s, `avaloria loaded`, `Loaded 39 boss_tuning files for 58 entities`, no `Unknown entity` warnings, no mixin errors, 765 ERROR lines (765 before this feature), none from the core mod. Data docs: `docs/data-map.md`, `datapacks/avaloria_core/README.md` and `CHANGELOG.md`.
- 2026-12-21 — Probe fights (todo step 8, partial). Headless with AI on, `/bossbalance probe on`, the survival player under Resistance V in a cleared arena, each boss summoned 10 blocks away for 20 s: Volitans bit (`volitans_bite` raw 12 → ×0.8), clawed (11 → ×0.8) and gored (15 → ×0.8) through the `config_key` rules; Skrythe hit with RUSH, ROAR and FRONT_BITE (attribute-driven, no rule needed); Astralis's `foolish:starblade` hit for raw 5 (×2); Terrorflora's `foolish:pollen_shoot` hit for raw **16**, not the 5 the audit assumed, so its rule became scale 1.125 (→ 18) and every projectile `scale` rule whose base wasn't measured got a `max` of its stage's strongest hit. Raevyx, Varasuchus, Ignathos, True Azazel, Azazel, Pyre, Thunderbird, Scarlant Queen, Timewelder, Varmint King, Ink Titan and Guzzler landed no hit on the player in 20 s. No server errors. The remaining per-boss checks are listed in the todo.
- 2026-12-21 — Per-attack damage rules for every boss (todo step 7). Headless (joined after 37 s, no `Unknown entity` or `Unknown direct entity` warnings, so every rule ID exists), player in survival without armor, `/damage @p …`: Blot `mob_attack` 9 → 12 taken on Hard and 8 on Normal (rule 9 → 8, difficulty kept); 8 `in_fire` with no source next to Azazel → 24 (midas, nearest-boss); 5 `magic` with no source next to Azazel → 15 (laser); 6 `magic` by Azazel → 27 on Hard (fangs 18); 8 `moth_damage` with no source next to a Luminous Moth → 10; 7 `magic` by Rakoth → unchanged (10.5 on Hard) and one `[BossBalance] unmatched: boss=monsterexpansion:rakoth ability=NONE …` line. Ability rules (Saints Dragons, Monster Expansion, Azazel states) need the bosses' AI: in-game check (todo step 8).
- 2026-12-21 — Health, armor and attack damage from the tuning files, from the Stat targets curve (todo step 6; per-attack values follow in step 7). Headless (`saves/New World`): every file's first or last entity summoned and probed with `/bossbalance probe` shows the file's health (at full), armor and attack damage, e.g. Ink Titan 60/2/6, Skrythe 1000/12/7.33, Azazel 1200/12, Ignivorus 1500/14, bbv dragon 1300/12. `/reload` with Skrythe set to 900 took a 700/1000 Skrythe to 630/900 and back. A tamed Volitans (summoned with `Owner`) stays at 160. After quitting and reloading the world: Azazel 800/1200 and Skrythe 700/1000 kept; a wild Raevyx at 250/350 kept 250 (a first version healed it to full because Saints Dragons clamps health to its configured max while loading; the dragon mixin now re-applies during load). Taming stun and Ignathos tempering need the game: in-game check.
- 2026-12-21 — Monster Expansion: every queued hit applies, projectiles hit stuck monsters (todo step 5). Headless (joined after 35 s, no mixin errors): an arrow-type `/damage` hurts Skrythe, cactus is still refused. Queued hits need an attacking monster and stuck projectiles a trapped one: in-game check (todo step 8). Queued hits go through `actuallyHurt`, so `LivingDamageEvent` and [boss-credit](boss-credit.md) see each one.
- 2026-12-21 — Random dodges and attack invulnerability removed (todo step 4). Headless test (joined after 35 s, no mixin errors): 8 of 8 `/damage … 5 minecraft:player_attack by @p` hits landed on a wild Volitans and on a wild Raevyx. `/effect give` Resistance: amplifier 10 and 4 refused on Astralis, 2 applied; 4 applied on the Blot (`allow_full_resistance`). The Azazel shield-stun heal, True Azazel's jump attack, Raevyx's ground rend and the Ignivorus ultimate need the bosses' AI and are left for the in-game check (todo step 8).
- 2026-12-21 — Immunities to player damage removed (todo step 3). Headless test in `saves/New World` (`--keep-running`/`--send`): joined after 34 s, `Loaded 39 boss_tuning files for 58 entities`, no mixin errors. `/damage <boss> 10 <type> by @p` (after 1.2 s, past the hurt cooldown): explosion and in fire now hurt the Pyre, Astralis, Blot, Soul Furnace (Luminous Nether), bbv dragon, Rakoth, Ignivorus and Guzzler; on fire hurts the Blot; lightning hurts Astralis and Raevyx; magic hurts a poisoned Volitans. Still refused: fall (Pyre, Raevyx), lava (Soul Furnace, Rakoth, Ignivorus, Guzzler), hot floor and everything else on True Azazel (his intro state lasts while `NoAI`, so he could not be tested headless), explosion without `by` on Astralis, lightning without `by` on the Thunderbird. Effects: Poison applies to Rakoth and Volitans, Speed is refused on Rakoth. `/bossbalance probe on` showed that the slow health loss of summoned dragons was `in_wall` (summoned into terrain), not from the change.
- 2026-12-21 — Audit recorded from decompiled jars (todo step 1). Not checked in game.
- 2026-12-21: In-game test passed (checked by the user): every boss fought with `/bossbalance probe on`; the attacks that used to bypass hits now take them (Azazel's shield stun, True Azazel's jump, Raevyx's ground rend, the Ignivorus ultimate), queued Monster Expansion hits in one tick all apply, arrows hit stuck monsters, the taming stun triggers on a wild Volitans and boss bars show the tuned max health. Witch doctor spell damage stays capped at 10 and Thunderbird melee at 5.1. Closed the todo `docs/todo/boss-balance-rebalance.md`.

## Gotchas

- Don't `/kill` or teleport away the bbv Ender Dragon while testing: its queued attacks (`Justincase4Procedure`) then look up an entity that is gone and crash the server tick (a bbv bug). In `saves/New World` a dragon left in the void at the old spawn crashes the server whenever that area ticks, so the test player was moved to 3000, 3000 and nothing there may be forceloaded.
- `/summon` with NBT skips `finalizeSpawn`, so [boss-progression](boss-progression.md)'s spawn filter removes ambush, ritual and rare bosses summoned that way. Add `ForgeData:{allow_boss_spawn:1b}` to the NBT when testing.
- A boss summoned into terrain loses health to `in_wall` unless its mod blocks it; `/bossbalance probe on` shows such hits.
- Fire blocks a boss makes itself (Pyre, Ignivorus breath) can burn it: only its own damage, ownerless explosions, unowned lightning, and lava and hot floor for the lava-immune bosses are refused.

- Nearest-boss attribution (32 blocks) can misattribute: unrelated no-entity damage of the same type and amount near a boss (Instant Damage is `magic` 6/12, Azazel's laser 5), beds and anchors near the Phoenix or Astralis (their explosion rules have no amount, so those blasts are scaled down too), and naturally spawned fire slimes or titan splotches fighting near a live Guzzler or Ink Titan. Delayed Luminous Beasts and bbv hits after the boss died, or victims more than 32 blocks away, stay unscaled.
- Rules rely on `LivingAttackEvent` and `LivingHurtEvent` getting the same `DamageSource` instance (vanilla `hurt` → `actuallyHurt`). A mod that swaps the source in between leaves that hit unscaled.
- Monster Expansion part-break and enrage thresholds are computed from the mod's health at construction, so retuned bosses break parts at the old absolute values.
