# item-stats

Item attribute values (armor, toughness, knockback resistance, attack damage and speed) set per item with The Config of Alexandria, so armor and weapons follow one ladder per tier of `SYSTEM_CONFIG` in `kubejs/server_scripts/armor.js`.

## Files

- `mods/the_config_of_alexandria-1.2.12-1.20.1.jar`: The Config of Alexandria 1.2.12 (CurseForge project 1744424; fetched via `mods.json`, see [fetch](fetch.md)). Needs Forge 47.4.10+; Curios and JEI optional.
- `config/the_config_of_alexandria/items/`: one file per mod namespace, one entry per registered item (`disabled`, `display_name`, `apotheosis_tag`, `tags`, `attributes`). Our stat edits live here.
- `config/the_config_of_alexandria/entities/`: one entry per mob type. Untouched (boss tuning is in [boss-balance](../todo/boss-balance-rebalance.md)).
- `config/the_config_of_alexandria/settings/dev_team.json`: players who get Alexandria's chat notices (`soldierdonkey`).
- `config/the_config_of_alexandria/.cache/`: what Alexandria generated (`generated_defaults.json`, `generated_mob_attributes.json`, `item_classification_defaults.json`). Shipped, see below.
- `python/item-stats/apply_targets.py`: patches the `attributes` blocks in `items/*.json` from `targets.json` (text patch, keeps the generated style and every other line); `--only armor|weapons`, `--check`.
- `python/item-stats/targets.json`: the stat targets: armor tier rows, KB cap, weapon tier rows, tier weapons and hand-placed weapons, `_note` texts.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/itemstats/TrimEffectsGuard.java`: true while a server exists without its overworld.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/mixin/itemstats/TrimEffectsMixin.java`: `@Pseudo` mixin into `tfar.functionalarmortrim.TrimEffects.attributes`, skips it then (see Gotchas).
- `mod-src/avaloria/src/main/resources/avaloria.mixins.json`: lists `itemstats.TrimEffectsMixin`.
- `mods/avaloria-1.0.0.jar`: built jar.
- `.gitignore`: ignores the mod-written `README.md`, `ATTRIBUTES.md` and `TAGS.md` in that folder; `backups/` is already ignored by the global `backups/` line.

## How it works

Alexandria writes an entry for every registered item on the first world start, and adds entries for new items at later starts. Existing entries only change through `/alexandria regenerate` (attributes) and `/alexandria regenerate tags` (tag lists, Apotheosis types, `TAGS.md`). The baseline was generated on 2026-12-20 after `/reload` (KubeJS changes no item attributes: only `durability_fix.js` and `potion_stacking.js` touch items), then `regenerate` and `regenerate tags`.

- **Replace semantics.** An `attributes` list that differs from the game's defaults replaces the item's default modifiers entirely. Every line an item should keep (speed malus, reach, stealth, Defense, …) must stay in the list. Untouched lists follow the game, also after mod updates.
- **`tags`.** Filled by `regenerate tags` with every item tag the item has. An untouched list follows datapack changes; an edited list replaces the item's memberships. We don't edit tags.
- **`.cache/`** records what was generated; Alexandria compares against it to tell our edits from mod-default changes. Commit it together with the `items/` it belongs to.
- **Applying.** Alexandria reads the files at server start and on `/alexandria reload`. Worn and held items update without re-equipping.
- **Generator.** `python3 python/item-stats/apply_targets.py` (game closed, or run `/alexandria reload` after). Armor: every item in the `avaloria:scrappable/<tier>` tags gets its tier row by the slot of its existing lines; KB = max(tier value, min(current, 0.15)); toughness and KB lines are added where the target is above 0. Items without a `generic.armor` line (Monster Expansion) get only KB and a `_note`. Weapons: `tier_items` follow the tier rows (mace = sword + 1 at 1.0, spear = sword at 1.0), `placed` items get their own damage and speed; an unchanged speed keeps its stored amount. Only `armor`, `armor_toughness`, `knockback_resistance`, `attack_damage` and `attack_speed` amounts change. `--check` prints what would change and exits 1 if anything would.
- **Commands** (permission 2, or a `dev_team.json` player): `/alexandria reload`, `/alexandria verify` (re-reads every default and counts matching, edited, outdated and unreadable entries), `/alexandria inspect [item]`, `/alexandria regenerate [tags]`, `/alexandria keep`. After a mod update: `/alexandria regenerate`, then `/alexandria reload` lists edited entries whose defaults changed.

## Stat targets

Approved by the user on 2026-12-20 (todo Decisions). The numbers live in [`python/item-stats/targets.json`](../../python/item-stats/targets.json), the single source; this section is the reference and the reasoning. Damage and speed are **tooltip** values: Alexandria's `amount` is tooltip − 1 for `attack_damage` and tooltip − 4 for `attack_speed` (a 10 / 1.6 sword is `9.0` / `-2.4`). Armor, toughness and knockback resistance (KB) are per piece.

### Tiers

| Tier (armor.js) | Worn at stage | Helmet | Chest | Legs | Boots | Set total | Toughness /pc | KB /pc | Sword dmg / spd | Axe dmg / spd |
|---|---|---|---|---|---|---|---|---|---|---|
| LEATHER | 1 minor (Ink Titan) | 1 | 3 | 2 | 1 | 7 | 0 | 0 | — (use WOOD) | — |
| WOOD | 1 | 1 | 3 | 3 | 1 | 8 | 0 | 0 | 4 / 1.6 | 7 / 0.8 |
| STONE | 1 (Blot) | 2 | 4 | 3 | 1 | 10 | 0 | 0.05 | 5 / 1.6 | 8 / 0.8 |
| BONE | 1–2 | 2 | 5 | 4 | 2 | 13 | 0 | 0 | 5.5 / 1.6 | 8.5 / 0.9 |
| IRON | 2 (Guzzler, Skyvern) | 2 | 6 | 5 | 2 | 15 | 0 | 0 | 6 / 1.6 | 9 / 0.9 |
| GOLD | 3 (Act I Luminous, Volitans) | 3 | 6 | 5 | 3 | 17 | 0.5 | 0 | 7 / 1.6 | 10 / 0.9 |
| DIAMOND | 4 (Raevyx, Varasuchus) | 3 | 8 | 6 | 3 | 20 | 2 | 0 | 8 / 1.6 | 11 / 1.0 |
| NETHERITE | 5–7 (Ignathos, Foolish bosses, Astralis) | 3 | 8 | 6 | 3 | 20 | 3 | 0.1 | 10 / 1.6 | 13 / 1.0 |
| STELLAR | 8–11 (Rakoth/Skrythe/Leivekilth, Azazel, Ender Dragon, Ignivorus) | 4 | 9 | 7 | 4 | 24 | 4 | 0.15 | 13 / 1.6 | 17 / 1.0 |

Rules behind the rows:
- **Vanilla is the anchor.** LEATHER, IRON, DIAMOND and NETHERITE armor keep their vanilla values, as do the iron sword and iron axe. WOOD, STONE and BONE sit in between, in armor.js order (LEATHER < WOOD < STONE < BONE < IRON). GOLD sits between IRON and DIAMOND because armor.js puts it there and the GOLD sets cost iron blocks, hearts of the sea and electric alloy. STELLAR sits above NETHERITE.
- **Swords:** +1 damage per tier up to DIAMOND, +2 to NETHERITE, +3 to STELLAR. Speed stays at 1.6.
- **Axes:** damage is the sword's + 3 (WOOD to IRON), + 3 (GOLD to DIAMOND), + 3 (NETHERITE) and + 4 (STELLAR). Speed is 0.8 (WOOD, STONE), 0.9 (BONE to GOLD) or 1.0 (DIAMOND and up). Axes hit harder per swing but do less damage per second than the tier's sword.
- **Other tier weapons** keep Monster Expansion's offsets: mace = tier sword + 1 at speed 1.0; spear = tier sword at speed 1.0, with its +1 reach kept. Vanilla, ME, Opposing Force (bone, lapis = IRON, emerald = DIAMOND), Ogres (IRON) and Saints Dragons Worldroot (DIAMOND, inferred) weapons follow their tier row.
- **Knockback resistance:** target = max(tier value, min(current, 0.15)). Set flavour is kept up to 0.15 per piece, so no set reaches full knockback immunity (blunt armor is 0.9 per piece today).
- **Other attribute lines are kept unchanged**, for example Stone's −10 % speed and +5 % gravity, Deepwoven's speed and stealth, Recon Knight's +10 % speed, Emerald's experience gain and Slug Baron's summon bonuses.

### Check against the boss curve

From `docs/todo/boss-balance-rebalance.md` (Stat targets). "Taken" is the stage's strongest hit after a full set of the expected tier, using vanilla `CombatRules` (armor counts up to 20, i.e. 80 %), with no enchantments. "TTK" is seconds to kill the boss with the expected tier's sword at full charge, against the boss's target armor (toughness 0), with no crits or enchantments. It is only a relative measure.

| Stage | Boss | HP | Boss armor | Strongest hit | Expected tier | Taken now | Taken at target | Hits to die (20 HP) | TTK now (s) | TTK at target (s) |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 minor | Ink Titan | 60 | 2 | 6 | LEATHER | 5.0 | 5.0 | 4.0 | 10 | 10 |
| 1 | Blot | 100 | 2 | 8 | STONE | 5.4 | 6.1 | 3.3 | 13 | 13 |
| 2 | Guzzler, Skyvern | 150 | 4 | 10 | IRON | 6.0 | 6.0 | 3.3 | 16 | 16 |
| 3 | Volitans | 250 | 6 | 12 | GOLD | 9.6 | 6.1 | 3.3 | 47 | 25 |
| 4 | Raevyx, Varasuchus | 350 | 8 | 14 | DIAMOND | 4.8 | 4.8 | 4.2 | 38 | 33 |
| 5 | Ignathos | 450 | 8 | 16 | NETHERITE | 5.2 | 5.2 | 3.8 | 42 | 32 |
| 6 | Foolish bosses | 600 | 10 | 18 | NETHERITE | 6.2 | 6.2 | 3.2 | 62 | 47 |
| 7 | Astralis | 800 | 12 | 20 | NETHERITE | 7.2 | 7.2 | 2.8 | 92 | 69 |
| 8 | Rakoth, Skrythe, Leivekilth | 1000 | 12 | 22 | STELLAR | 4.4 | 4.4 | 4.5 | 69 | 62 |
| 9 | Azazel | 1200 | 12 | 24 | STELLAR | 4.8 | 4.8 | 4.2 | 82 | 74 |
| 11 | Ignivorus | 1500 | 14 | 26 | STELLAR | 5.2 | 5.5 | 3.6 | 115 | 103 |

"Now" uses each tier's vanilla or current values (stone 12, bone 15, gold 11, stellar 33 / 3.5 toughness), with the vanilla golden sword (4) at stage 3.

The target keeps "hits to die" at roughly 3–4.5 on every stage. Stage 7 (Astralis on NETHERITE, 2.8) is the low point; boss-drop sets (Keepsteel, Ignathos) fill it. Accepted (Decisions, 2026-12-20).

### Expected tier per stage

From the quest book order (`prologue` → `act_1` → `act_2` → `act_iii` → `act_iv` → `act_v` → `epilogue`), the ambush prerequisites in `docs/features/boss-progression.md`, and where the recipe materials in `armor.js` come from:
- **Stages 1–2:** leather, logs, cobblestone and bones are available from the start. Iron is common in the overworld. The Bone set needs `opposing_force:heavy_bone` and `foolish:elongated_bone` (mob drops, inferred early).
- **Stage 3:** the GOLD sets need gold plus iron blocks (Centurion), a heart of the sea (Bret Clothes), a totem (Maskerade) or electric alloy (Recon Knight). They are overworld materials, a step above plain iron.
- **Stage 4:** diamond. Emerald needs the foundry, which is crafted from planks, logs and an iron ingot, so it is early.
- **Stage 5:** the Nether opens after Raevyx or Varasuchus (dimension lock). Every NETHERITE set needs netherite scrap or ingots, or boss materials: Ignathos (stage 5), Keepsteel from the End Knight (stage 6 minor), Blunt from `foolish:blunt_metal_ingot` (Act III infernal factory chests), and Rakoth, Skrythe and Leivekilth (stage 8). Rhyza is a natural spawn with 500 HP and no stage (inferred around stage 5).
- **Stage 8:** STELLAR needs 16 `foolish:star_shard` per set (tertiary in the foundry layout). Astralis (stage 7) drops them. `foolish:stellar_ore` also generates in the Hollow biomes, but rarely (`rarity_filter` 1/100), so inferred: STELLAR is practical from stage 8.

### Armor per set (56 sets, 222 pieces)

Every piece of a set has the same toughness and KB, so there is one row per set. 141 of 222 entries change. "Flags" marks outliers: a set armor change of 4 or more, a toughness change of 1 or more, or KB capped.

| Tier | Set | Pcs | Armor now (H/C/L/B) | Tough now | KB now | Armor target | Tough target | KB target | Flags | Other lines kept |
|---|---|---|---|---|---|---|---|---|---|---|
| leather | `armoroftheages:japanese_light_armor` | 4 | 1/3/2/1 | 0 | 0 | 1/3/2/1 | 0 | 0 |  |  |
| leather | `lowlands_clothing:bret_corsair_armor` | 4 | 3/7/6/3 | 0.4 | 0 | 1/3/2/1 | 0 | 0 | armor 19->7 |  |
| leather | `lowlands_clothing:executorarmor` | 4 | 2/5/4/2 | 0 | 0 | 1/3/2/1 | 0 | 0 | armor 13->7 |  |
| leather | `lowlands_clothing:gamekeeper_attires` | 4 | 1/3/2/1 | 0 | 0 | 1/3/2/1 | 0 | 0 |  |  |
| leather | `lowlands_clothing:gatesentry_armor` | 4 | 2/4/3/2 | 0.5 | 0.2 | 1/3/2/1 | 0 | 0.15 | armor 11->7; KB 0.2/pc capped |  |
| leather | `lowlands_clothing:guard_captain_armor` | 4 | 2/5/4/2 | 0.1 | 0.2 | 1/3/2/1 | 0 | 0.15 | armor 13->7; KB 0.2/pc capped |  |
| leather | `lowlands_clothing:highlandslongkilt` | 3 | 1/3/1 | 0 | 0 | 1/3/1 | 0 | 0 |  |  |
| leather | `lowlands_clothing:mountainmenclothes` | 4 | 1/3/2/1 | 0.1 | 0 | 1/3/2/1 | 0 | 0 |  |  |
| leather | `lowlands_clothing:penitent_rags` | 4 | 1/1/1/1 | 0 | 0 | 1/3/2/1 | 0 | 0 |  |  |
| leather | `lowlands_clothing:plague_doctor_suit` | 4 | 2/4/3/2 | 0 | 0 | 1/3/2/1 | 0 | 0 | armor 11->7 |  |
| leather | `lowlands_clothing:ratcatcherrobes` | 4 | 1/3/2/1 | 0 | 0 | 1/3/2/1 | 0 | 0 |  |  |
| leather | `lowlands_clothing:swampland_folks_attires` | 3 | 1/3/2 | 0 | 0 | 1/3/2 | 0 | 0 |  |  |
| leather | `minecraft:leather` | 4 | 1/3/2/1 | 0 | 0 | 1/3/2/1 | 0 | 0 |  |  |
| leather | `ogres:ogre_armor` | 4 | 2/5/6/2 | 0.4 | 0.5 | 1/3/2/1 | 0 | 0.15 | armor 15->7; KB 0.5/pc capped |  |
| leather | `opposing_force:deepwoven` | 4 | 2/5/4/1 | 0 | 0 | 1/3/2/1 | 0 | 0 | armor 12->7 | movement_speed:0.05 ×base, opposing_force:stealth:0.15 |
| wood | `opposing_force:wooden` | 4 | 1/3/2/1 | 0 | 0 | 1/3/3/1 | 0 | 0 |  |  |
| stone | `opposing_force:stone` | 4 | 2/5/4/1 | 0 | 0.15 | 2/4/3/1 | 0 | 0.15 |  | forge:entity_gravity:0.05 ×total, movement_speed:-0.1 ×base |
| bone | `opposing_force:bone` | 4 | 2/6/5/2 | 0 | 0 | 2/5/4/2 | 0 | 0 |  |  |
| iron | `armoroftheages:iron_plate_armor` | 4 | 2/6/5/2 | 0 | 0 | 2/6/5/2 | 0 | 0 |  |  |
| iron | `armoroftheages:o_yoroi_armor` | 4 | 2/6/5/2 | 0 | 0 | 2/6/5/2 | 0 | 0 |  |  |
| iron | `foolish:coccinium_armor` | 4 | 2/5/2/2 | 0.9 | 0 | 2/6/5/2 | 0 | 0 | armor 11->15 |  |
| iron | `lowlands_clothing:axolotl_armor` | 4 | 2/5/4/2 | 0.1 | 0.1 | 2/6/5/2 | 0 | 0.1 |  |  |
| iron | `lowlands_clothing:furnacemasteramor` | 4 | 3/6/5/3 | 2 | 0.6 | 2/6/5/2 | 0 | 0.15 | toughness 2->0; KB 0.6/pc capped |  |
| iron | `lowlands_clothing:mercenary_swordman` | 4 | 2/4/3/2 | 0.2 | 0.2 | 2/6/5/2 | 0 | 0.15 | armor 11->15; KB 0.2/pc capped |  |
| iron | `lowlands_clothing:norsian_armor` | 4 | 3/6/5/3 | 0.2 | 0 | 2/6/5/2 | 0 | 0 |  |  |
| iron | `lowlands_clothing:wald_knight_armor` | 4 | 2/6/5/2 | 0.1 | 0.1 | 2/6/5/2 | 0 | 0.1 |  |  |
| iron | `lowlands_clothing:wingedcavaleryarmor` | 4 | 3/6/5/3 | 0.1 | 0.5 | 2/6/5/2 | 0 | 0.15 | KB 0.5/pc capped |  |
| iron | `minecraft:chainmail` | 4 | 2/5/4/1 | 0 | 0 | 2/6/5/2 | 0 | 0 |  |  |
| iron | `minecraft:iron` | 4 | 2/6/5/2 | 0 | 0 | 2/6/5/2 | 0 | 0 |  |  |
| gold | `armoroftheages:centurion_armor` | 4 | 2/6/5/2 | 0 | 0 | 3/6/5/3 | 0.5 | 0 |  |  |
| gold | `lowlands_clothing:bret_clothes` | 4 | 1/2/2/1 | 0 | 0 | 3/6/5/3 | 0.5 | 0 | armor 6->17 |  |
| gold | `lowlands_clothing:depth_scaphander` | 4 | 3/6/5/3 | 2 | 0.6 | 3/6/5/3 | 0.5 | 0.15 | toughness 2->0.5; KB 0.6/pc capped |  |
| gold | `lowlands_clothing:maskerade_armor` | 4 | 1/3/2/1 | 0 | 0 | 3/6/5/3 | 0.5 | 0 | armor 7->17 |  |
| gold | `minecraft:golden` | 4 | 2/5/3/1 | 0 | 0 | 3/6/5/3 | 0.5 | 0 | armor 11->17 |  |
| gold | `opposing_force:recon_knight` | 4 | 3/8/6/3 | 0 | 0 | 3/6/5/3 | 0.5 | 0 |  | movement_speed:0.1 ×base |
| diamond | `armoroftheages:pharaoh_armor` | 4 | 3/8/6/3 | 2 | 0 | 3/8/6/3 | 2 | 0 |  |  |
| diamond | `minecraft:diamond` | 4 | 3/8/6/3 | 2 | 0 | 3/8/6/3 | 2 | 0 |  |  |
| diamond | `opposing_force:emerald` | 4 | 3/8/6/3 | 2 | 0 | 3/8/6/3 | 2 | 0 |  | opposing_force:experience_gain:0.25 ×base |
| netherite | `armoroftheages:anubis_armor` | 4 | 3/8/6/3 | 3 | 0.1 | 3/8/6/3 | 3 | 0.1 |  |  |
| netherite | `armoroftheages:exalted_aurum_armor` | 4 | 3/8/6/3 | 3 | 0.1 | 3/8/6/3 | 3 | 0.1 |  |  |
| netherite | `armoroftheages:holy_armor` | 4 | 3/8/6/3 | 3 | 0.1 | 3/8/6/3 | 3 | 0.1 |  |  |
| netherite | `armoroftheages:quetzalcoatl_armor` | 4 | 3/8/6/3 | 3 | 0.1 | 3/8/6/3 | 3 | 0.1 |  |  |
| netherite | `armoroftheages:raijin_armor` | 4 | 3/8/6/3 | 3 | 0.1 | 3/8/6/3 | 3 | 0.1 |  |  |
| netherite | `foolish:blunt_armor` | 4 | 3/9/3/3 | 1.4 | 0.9 | 3/8/6/3 | 3 | 0.15 | toughness 1.4->3; KB 0.9/pc capped |  |
| netherite | `foolish:keepsteel` | 4 | 4/8/7/4 | 2.5 | 0.08 | 3/8/6/3 | 3 | 0.1 |  |  |
| netherite | `lowlands_clothing:netherborn_pirate` | 4 | 4/8/7/4 | 2.5 | 0 | 3/8/6/3 | 3 | 0.1 |  |  |
| netherite | `lowlands_clothing:siege_armor` | 4 | 3/6/5/3 | 1 | 0.2 | 3/8/6/3 | 3 | 0.15 | toughness 1->3; KB 0.2/pc capped |  |
| netherite | `lowlands_clothing:snowtigerarmor` | 4 | 3/7/6/3 | 3 | 0.6 | 3/8/6/3 | 3 | 0.15 | KB 0.6/pc capped |  |
| netherite | `minecraft:netherite` | 4 | 3/8/6/3 | 3 | 0.1 | 3/8/6/3 | 3 | 0.1 |  |  |
| netherite | `monsterexpansion:ignathos` | 4 | 0/0/0/0 | 0 | 0.05 | 0/0/0/0 | 0 | 0.1 |  | monsterexpansion:defense:3.0, monsterexpansion:defense:4.0, monsterexpansion:defense:5.0 |
| netherite | `monsterexpansion:leivekilth` | 4 | 0/0/0/0 | 0 | 0.2 | 0/0/0/0 | 0 | 0.15 | KB 0.2/pc capped | monsterexpansion:defense:12.0, monsterexpansion:defense:16.0, monsterexpansion:defense:8.0, monsterexpansion:defense:9.0 |
| netherite | `monsterexpansion:rakoth` | 4 | 0/0/0/0 | 0 | 0.05 | 0/0/0/0 | 0 | 0.1 |  | monsterexpansion:defense:10.0, monsterexpansion:defense:13.0, monsterexpansion:defense:6.0 |
| netherite | `monsterexpansion:rhyza` | 4 | 0/0/0/0 | 0 | 0.001 | 0/0/0/0 | 0 | 0.1 |  | monsterexpansion:defense:10.0, monsterexpansion:defense:4.0, monsterexpansion:defense:7.0 |
| netherite | `monsterexpansion:skrythe` | 4 | 0/0/0/0 | 0 | 0.05 | 0/0/0/0 | 0 | 0.1 |  | monsterexpansion:defense:10.0, monsterexpansion:defense:13.0, monsterexpansion:defense:6.0 |
| netherite | `opposing_force:slug_baron` | 4 | 3/8/6/3 | 1 | 0 | 3/8/6/3 | 3 | 0.1 | toughness 1->3 | opposing_force:summon_damage:0.15 ×base, opposing_force:summon_duration:0.1 ×base |
| stellar | `foolish:stellar_armor` | 4 | 6/12/10/5 | 3.5 | 0 | 4/9/7/4 | 4 | 0.15 | armor 33->24 |  |

Notes on the armor delta:
- **Monster Expansion sets (Ignathos, Rhyza, Rakoth, Skrythe, Leivekilth)** don't use vanilla armor (`MonsterArmorItem.getAttributeModifiers` strips armor and toughness). They use a hardcoded per-piece `defenseValue`; see [below](#numbers-that-dont-live-in-plain-attributes). This plan changes only their KB, and their entries must keep the `monsterexpansion:defense` lines so the tooltip still shows. Left as its own system this pass (Decisions).
- **The big cuts** are the leather-tier Lowlands sets with near-iron or near-diamond stats (Bret Corsair 19 → 7, Ogre 15 → 7, Executor and Guard Captain 13 → 7) and Stellar (33 → 24).
- **The big raises** are the GOLD-tier cosmetic sets (Maskerade 7 → 17, Bret Clothes 6 → 17) and vanilla gold (11 → 17), as GOLD sits between IRON and DIAMOND (Decisions).
- `lowlands_clothing:highlandslongkilt` has no leggings and `swampland_folks_attires` has no boots (armor.js `sub`); only their existing pieces get values.

### Weapons

**Tier swords and axes** (rows of 1a; "=" means unchanged):

| Tier | Item: now → target (dmg / spd) |
|---|---|
| WOOD | `minecraft:wooden_sword` 4/1.6 =; `minecraft:wooden_axe` 7/0.8 =; `monsterexpansion:wooden_mace` 5/1 =; `monsterexpansion:wooden_spear` 4/1 = |
| STONE | `minecraft:stone_sword` 5/1.6 =; `minecraft:stone_axe` 9/0.8 → **8**/0.8; `monsterexpansion:stone_mace` 6/1 =; `monsterexpansion:stone_spear` 5/1 = |
| BONE | `opposing_force:bone_sword` 5 → **5.5**/1.6; `opposing_force:bone_axe` 8 → **8.5**/0.9 |
| IRON | `minecraft:iron_sword` 6/1.6 =; `minecraft:iron_axe` 9/0.9 =; `monsterexpansion:iron_mace` 7/1 =; `monsterexpansion:iron_spear` 6/1 =; `opposing_force:lapis_sword` 6/1.6 =; `opposing_force:lapis_axe` 8 → **9**/0.9; `ogres:ogre_sword` 6/2.0 → **5**/2.0 (fast-weapon rule); `ogres:ogre_axe` 9/1.0 = |
| GOLD | `minecraft:golden_sword` 4 → **7**/1.6; `minecraft:golden_axe` 7/1.0 → **10/0.9**; `monsterexpansion:golden_mace` 5 → **8**/1; `monsterexpansion:golden_spear` 4 → **7**/1 |
| DIAMOND | `minecraft:diamond_sword` 7 → **8**/1.6; `minecraft:diamond_axe` 9 → **11**/1.0; `monsterexpansion:diamond_mace` 8 → **9**/1; `monsterexpansion:diamond_spear` 7 → **8**/1; `opposing_force:emerald_sword` 7 → **8**; `opposing_force:emerald_axe` 9 → **11**; `saintsdragons:worldroot_sword` 7.8 → **8**/1.6; `saintsdragons:worldroot_axe` 9.8 → **11**/1.0; `foolish:sacilite_sword` 6 → **8**/1.6; `foolish:sacilite_axe` 8 → **11**/1.0 |
| NETHERITE | `minecraft:netherite_sword` 8 → **10**/1.6; `minecraft:netherite_axe` 10 → **13**/1.0; `monsterexpansion:netherite_mace` 9 → **11**/1; `monsterexpansion:netherite_spear` 8 → **10**/1 |
| STELLAR | `foolish:stellar_sword` 12 → **13**/1.6; `foolish:stellar_axe` 14 → **17**/1.0 |

**Boss-drop and special weapons, placed by hand.** Rule: keep each weapon's own speed, then set damage so that damage × speed matches a sword-equivalent damage `SD` for the stage where the weapon becomes usable (the stage after its source boss, plus about 1 as a reward). Target damage = SD × 1.6 × k / speed, rounded to 0.5. k is 1.0 for speed 1.4–2.0, 0.85 for 0.8–1.4, 0.7 below 0.8, and 0.9 above 2.0, because slow weapons get a damage-per-second discount for their burst and very fast ones a small one. SD per usable stage: 2 → 7, 3 → 8 (GOLD + 1), 5 → 11, 6 → 10–11, 7 → 11, 8 → 14, 9 → 14.5, 10 → 15, endgame → 16. Act III world-material weapons sit at NETHERITE (SD 10). **Outlier** = damage per second now differs from target by more than 30 %.

| Item | Source | Usable from stage | Now dmg / spd | Target dmg / spd | DPS now → target | Notes |
|---|---|---|---|---|---|---|
| `theinkarena:soul_slasher` | Ink Titan / Blot materials (stage 1) | 2 | 8 / 1.2 | 8 / 1.2 | 9.6 → 9.6 |  |
| `opposing_force:trembling_slammer` | Guzzler scales (stage 2) | 3 | 8 / 1 | 11 / 1 | 8.0 → 11.0 | KB +2 kept |
| `opposing_force:spark_blade` | electric alloy (GOLD tier, inferred) | 3 | 7 / 1.2 | 8 / 1.2 | 8.4 → 9.6 |  |
| `opposing_force:laser_blade` | Dicer lens (Dicers spawn after the Nether opens) | 5 | 8 / 1.6 | 9 / 1.6 | 12.8 → 14.4 | apply to all 17 colour variants |
| `saintsdragons:blood_tempest_katana` | Raevyx wingtalon (stage 4) | 5 | 9 / 3 | 5.5 / 3 | 27.0 → 16.5 **outlier** | ×3 vs Raevyx, ability ×2.65, crit +0.8 stay in toml |
| `monsterexpansion:charcraw` | Ignathos (stage 5) | 6 | 9 / 0.5 | 24.5 / 0.5 | 4.5 → 12.2 **outlier** | +12 FIRE elemental vs ME monsters (weapon_data) |
| `monsterexpansion:duskrend` | Rhyza (natural spawn, 500 HP; stage ~5, inferred) | 6 | 7 / 3 | 5.5 / 3 | 21.0 → 16.5 |  |
| `foolish:scarlet_saber` | Scarlant sentinel blade (Act III mob, inferred) | 6 | 5 / 1 | 13.5 / 1 | 5.0 → 13.5 **outlier** |  |
| `foolish:scarlant_broadsword` | Act III (source not found, inferred) | 6 | 9 / 0.9 | 15 / 0.9 | 8.1 → 13.5 **outlier** |  |
| `foolish:blazing_pitchfork` | Pyre: white_hot_pearl (stage 6) | 7 | 7 / 1 | 15 / 1 | 7.0 → 15.0 **outlier** |  |
| `foolish:hands_of_time_greatsword` | Timewelder: chronos_solitaire (stage 6) | 7 | 12 / 0.8 | 18.5 / 0.8 | 9.6 → 14.8 **outlier** |  |
| `foolish:waste_scythe` | Varmint King: radium_crystal (stage 6) | 7 | 6 / 2 | 9 / 2 | 12.0 → 18.0 **outlier** |  |
| `foolish:battle_fan` | Thrasher: mire_jewel (stage 6) | 7 | 7 / 2 | 9 / 2 | 14.0 → 18.0 |  |
| `foolish:sacilite_hammer` | Sacilic Abomination: sacilic_heart (stage 6) | 7 | 14 / 0.7 | 17.5 / 0.7 | 9.8 → 12.2 |  |
| `foolish:charged_gauntlet` | Thunderbird: thunder_core (stage 6) | 7 | 7.8 / 1.4 | 12.5 / 1.4 | 10.9 → 17.5 **outlier** |  |
| `foolish:florasabre_rapier` | Terrorflora: flora_gem (stage 6) | 7 | 4 / 3 | 5.5 / 3 | 12.0 → 16.5 |  |
| `foolish:keepsteel_greatsword` | End Knight: keepsteel_ingot (stage 6 minor) | 7 | 36 / 0.3 | 41 / 0.3 | 10.8 → 12.3 | Slowness while held stays |
| `foolish:astral_edge_sword` | Astralis: star_shard (stage 7) | 8 | 12 / 1.6 | 14 / 1.6 | 19.2 → 22.4 |  |
| `foolish:starsplitter_spear` | Astralis: star_shard (stage 7) | 8 | 17 / 1 | 19 / 1 | 17.0 → 19.0 |  |
| `foolish:meteordrive_hammer` | Astralis: star_shard (stage 7) | 8 | 23 / 0.7 | 22.5 / 0.7 | 16.1 → 15.7 | limited uses (scrapping) |
| `monsterexpansion:horn_of_the_shattercry` | Skrythe (stage 8) | 9 | 9 / 1 | 19.5 / 1 | 9.0 → 19.5 **outlier** |  |
| `monsterexpansion:rimescourge` | Leivekilth (stage 8) | 9 | 15 / 0.5 | 32.5 / 0.5 | 7.5 → 16.2 **outlier** | +15 ICE elemental vs ME monsters (weapon_data) |
| `monsterexpansion:spire_shell_bulwark` | Rakoth (stage 8) | 9 | 8 / 1 | 19.5 / 1 | 8.0 → 19.5 **outlier** | KB res 0.2 in hand kept |
| `netherman:azazel_spear` | Azazel (stage 9) | 10 | 12 / 1.6 | 15 / 1.6 | 19.2 → 24.0 |  |
| `netherman:azazel_scythe` | Azazel (stage 9) | 10 | 20 / 1 | 20.5 / 1 | 20.0 → 20.5 |  |
| `saintsdragons:dragonlord_sword` | Ignivorus (stage 11) | end | 13 / 1.4 | 18.5 / 1.4 | 18.2 → 25.9 | ×5 vs Ignivorus, ability 18+4/pillar stay in toml |
| `foolish:infernal_alloy_sword` | infernal factory chests (Act III) | 6 | 7 / 1.5 | 10.5 / 1.5 | 10.5 → 15.8 **outlier** |  |
| `foolish:infernal_alloy_axe` | infernal factory chests (Act III) | 6 | 6 / 2 | 8 / 2 | 12.0 → 16.0 | stays a fast axe (Decisions) |
| `foolish:ultrafist` | infernal alloy block (Act III) | 6 | 7 / 1 | 13.5 / 1 | 7.0 → 13.5 **outlier** |  |
| `foolish:thunderstone_sword` | diamond sword + thunderstone (Act III) | 6 | 7 / 1.6 | 10 / 1.6 | 11.2 → 16.0 |  |
| `foolish:parasitic_stinger` | Act III mob drop (inferred) | 6 | 7 / 1.6 | 10 / 1.6 | 11.2 → 16.0 |  |
| `foolish:hyper_stinger` | parasitic stinger + gelatinous hive | 6 | 10 / 1.6 | 10.5 / 1.6 | 16.0 → 16.8 |  |
| `foolish:burn_stinger` | parasitic stinger + scorched hive | 6 | 10 / 1.6 | 10.5 / 1.6 | 16.0 → 16.8 |  |
| `foolish:triple_threat` | all three stingers | 7 | 16 / 1.6 | 11 / 1.6 | 25.6 → 17.6 **outlier** |  |
| `foolish:witherfork_trident` | netherite scrap + hellshard | 6 | 5 / 2.5 | 6 / 2.5 | 12.5 → 15.0 |  |
| `foolish:brandbladedagger` | brander horn (ashen chests, Act III) | 6 | 5 / 2.3 | 6.5 / 2.3 | 11.5 → 14.9 |  |
| `foolish:boneweaver_sword` | source not found (Act III, inferred) | 6 | 6.5 / 1.8 | 9 / 1.8 | 11.7 → 16.2 |  |
| `foolish:petal_whip` | source not found (Act III, inferred) | 6 | 6 / 1.6 | 10 / 1.6 | 9.6 → 16.0 **outlier** |  |
| `foolish:sacilite_sword` | blooming sacilite (Hollow ore) → DIAMOND tier | 6 | 6 / 1.6 | 8 / 1.6 | 9.6 → 12.8 |  |
| `foolish:sacilite_axe` | blooming sacilite (Hollow ore) → DIAMOND axe | 6 | 8 / 1 | 11 / 1 | 8.0 → 11.0 | DIAMOND axe |
| `foolish:wooden_club` | planks → WOOD tier | 1 | 4.5 / 0.9 | 6 / 0.9 | 4.0 → 5.4 |  |
| `saintsdragons:worldroot_sword` | raw worldroot ore → DIAMOND tier (inferred) | 4 | 7.8 / 1.6 | 8 / 1.6 | 12.5 → 12.8 | ×1.5 vs dragons stays in toml |
| `saintsdragons:worldroot_axe` | raw worldroot ore → DIAMOND axe | 4 | 9.8 / 1 | 11 / 1 | 9.8 → 11.0 |  |

Also:
- `foolish:hand_of_time_sword` (4/2.0) is the other form of `hands_of_time_greatsword` (inferred). Scale it by the same ratio: 4 → 6/2.0.
- The 16 coloured `opposing_force:*_laser_blade` variants and `rainbow_laser_blade` get the same values as `laser_blade`.
- Left at mod values this pass, flagged for the later tools and boss-drops pass:
  - `tmg:scythe` 10/2.0 (20 DPS, the source wasn't traced: an outlier);
  - `opposing_force:blade_of_the_mountain` 12/0.6, `vile_boulder` 8/0.8, `sawblade`, `umber_dagger`, `tomahawk` (thrown);
  - `foolish:sandbone_saber_sword` 4/1.6 (Turmoil drop), `immortal_artillery_melee`, `mutilator_sword`, `leaf_fan`, `starburger` (8/1.6 on a food-themed epilogue item);
  - staves (`scarlet_scepter_staff`, `thunder_caduceus`, `staff_of_storms`, `opposing_force:inferno_staff`, `vile_staff`, `tmg:evoker_staff`), `foolish:timewelder_spear`, `foolish:nether_spear`;
  - `theinkarena:soul_brush`, `legionary:cudgel` (+5 sprinting damage), `minecraft:trident`, `luminous_nether:gold_cultist_axe`, the `goblins:` weapons, the `farmersdelight:` knives and skillet;
  - `foolish:stick_of_disposal` (99999 damage; creative tab only).
- Luminous Beasts and Luminous Nether add no weapons with attack attributes (`luminous_beasts:sea_viper_fang` has none).

### Numbers that don't live in plain attributes

Alexandria can't change these. They are listed for the whole picture.

- **Monster Expansion `Defense` (armor).** In `DefenseReduction.apply`, damage × (30 / (30 + D))², where D = the sum of each worn `MonsterArmorItem`'s hardcoded `defenseValue` plus the wearer's `monsterexpansion:defense` attribute. It is applied through a `setHealth` redirect in `actuallyHurt`, so it reduces **all** damage, including fall, fire and magic. Inferred: players don't have the `monsterexpansion:defense` attribute (no `EntityAttributeModificationEvent` in the mod), so the tooltip's Defense lines do nothing on players and only the hardcoded values count. Editing them in Alexandria has no effect. Full-set D and the reduction that gives:

  | Set | D | Damage taken |
  |---|---|---|
  | Ignathos | 15 | 44 % |
  | Rhyza | 25 | 30 % |
  | Rakoth, Skrythe | 35 | 21 % |
  | Leivekilth | 45 | 16 % |

  For comparison, NETHERITE takes 33 % of a 16 hit and 38 % of a 22 hit; STELLAR at target takes 20 %. Checked in game: see Changes.
- **Monster Expansion Protection cap:** while any ME armor piece is worn, or when hit by a large ME monster, `Protection` counts as level 1 at most (`ProtectionEnchantmentMixin`).
- **Monster Expansion set bonuses** (`*SetBonusEvents`): Skrythe gives a fall shockwave; Ignathos gives ×1.3 raw and ×1.5 elemental damage near a target (inferred from `IgnathosSetBonusEvents`); Leivekilth has a hurt reaction; Rhyza cloaks below 25 % health; Rakoth has its own.
- **Monster Expansion `weapon_data`** (datapack `data/monsterexpansion/weapon_data/*.json`): `rimescourge` ICE 15 and `charcraw` FIRE 12 elemental damage; weapon types SLASHING, BLUNT and PIERCING feed ME body-part multipliers. These are datapack values; leave them for now.
- **Saints Dragons** (`config/saintsdragons/server/tools_and_armor.toml`):
  - `worldrootDragonDamageMultiplier` 1.5, `bloodTempestRaevyxDamageMultiplier` 3.0, `bloodTempestKatanaAbilityDamageMultiplier` 2.65, `bloodTempestKatanaCriticalDamageBonus` 0.8, `dragonlordIgnivorusDamageMultiplier` 5.0;
  - the dragonlord sword ability (18 base + 4 per pillar), the dragonlord landing (20) and lava fissure (10), and the Blood Tempest dodge;
  - the toml also holds those items' attack damage and speed and the Blood Tempest and Dragonlord armor values. **Once an item's Alexandria list is edited, its toml attack values stop mattering.** Each edited Saints Dragons entry has a `_note` saying so.
- **Foolish:** `keepsteel_greatsword` applies Slowness while held; Coccinium armor applies `foolish:offender`; Stellar boots have a tick effect; `meteordrive_hammer` has limited uses (scrapping feature).
- **Off-ladder armor** (not in the 56 `armor_sets`; left for the later boss-drops pass). Values are armor H/C/L/B, then toughness per piece:

  | Set | Armor | Toughness | Other |
  |---|---|---|---|
  | `netherman:azazel_*` | 3/8/6/3 | 5 | |
  | `saintsdragons:blood_tempest_*` | 4/9/7/4 | 4 | |
  | `saintsdragons:dragonlord_*` | 5/10/8/5 | 5 | +10–15 % max health, fire and blast resistance |
  | `saintsdragons:draconian_*` | 3/7/5/3 | 1 | |

  Also single Foolish and Luminous pieces (`swamp_beast_chestplate`, `enderskates_boots`, `scarlet_crown_helmet`, `shellmet_helmet`, `pumpkin_helmet_helmet`, …).

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `players` = `["soldierdonkey"]` | `config/the_config_of_alexandria/settings/dev_team.json` | `[]` | Alexandria's chat notices and command replies go to this player; grants no permissions |

## Changes

- 2026-12-20: Created (todo `item-stats-alexandria`, steps 1–3). The mod was added to `mods.json` in `2482bef`. Generated files tracked as an unedited baseline (`/reload`, `/alexandria regenerate`: nothing to add; `/alexandria regenerate tags`: 5541 items). `/alexandria verify`: 5541 entries match the game's defaults, 0 edited.
- 2026-12-20: Stat target table (step 4), as approved: [Stat targets](#stat-targets) and `python/item-stats/targets.json`. No stats applied yet.
- 2026-12-20: Armor on the tier ladder (step 5): 141 of the 222 tiered pieces changed (`apply_targets.py --only armor`). `/alexandria reload`: 141 attribute overrides, no problems; `/alexandria verify`: 5400 match, 141 edited, nothing outdated or unreadable. `/attribute` on the player (full sets): leather 7, wood 8, stone 10 (KB 0.6), bone 13, iron 15, gold 17 / toughness 2, diamond 20 / 8, netherite 20 / 12 / KB 0.4, stellar 24 / 16 / KB 0.6, Bret Corsair 7, Blunt 20 / 12 / KB 0.6, Deepwoven 7, Highlands kilt (3 pieces) 5. `/damage <skeleton> 22 minecraft:mob_attack` from 20 HP: full stellar leaves 15.6, full netherite 11.73 (as the curve check says). Monster Expansion: players have no `monsterexpansion:defense` attribute (`/attribute` says so), and full Skrythe takes 2.13 of a 10 hit (only the hardcoded Defense 35 counts), confirming the inference below. A full Skrythe set gives KB 1.0: `SkrytheSetBonusEvents` adds its own modifier on top of the 0.1 per piece. Headless test: see the weapons entry.
- 2026-12-20: Weapons on the tier ladder (step 6, weapons only; tools, Curios and boss drops are a later pass per the Scope decision): 81 entries changed (`apply_targets.py --only weapons`), 95 weapon targets in all. `/alexandria reload`: 222 attribute overrides; `/alexandria verify`: 5319 match, 222 edited. `/attribute` while holding (damage / speed / reach): wooden sword 4 / 1.6, stone axe 8 / 0.8, bone sword 5.5 / 1.6, iron axe 9 / 0.9, golden sword 7 / 1.6, golden axe 10 / 0.9, diamond sword 8 / 1.6, diamond spear 8 / 1.0 / reach 4, netherite axe 13 / 1.0, netherite mace 11 / 1.0, stellar sword 13 / 1.6, stellar axe 17 / 1.0, Blood Tempest katana 5.5 / 3.0 / reach 5 (kept), charcraw 24.5 / 0.5, rimescourge 32.5 / 0.5, Keepsteel greatsword 41 / 0.3, infernal alloy axe 8 / 2.0, rainbow laser blade 9 / 1.6, emerald sword 8 / 1.6.
- 2026-12-21: `TrimEffectsMixin` in the core mod stops the ~259 `f_46443_` ERRORs at server start (see Gotchas). Headless test (`./run-pack.sh --headless --world "New World"`): pass, joined after 33 s, `avaloria loaded`, ERROR lines 1018 → 765, no `f_46443_` from `functionalarmortrim` (6 left from Sophisticated Backpacks), `Loaded item configs: 5541 entries from 46 files: … 222 attribute override(s)`; `/alexandria verify` 5319 match, 222 edited. A diamond-trimmed golden chestplate still gets the trim's +2 armor and +1 max health.
- 2026-12-21: Todo `item-stats-alexandria` closed (all 8 steps). Outcome: Alexandria installed and its files tracked, the approved target table applied to 141 armor pieces and 81 weapons (222 edited entries), `/alexandria reload` and `verify` clean, headless test passed. Not checked yet: tooltips in game (needs a player). The deferred scope (tools, Curios, off-ladder boss armor, leftover weapons, Monster Expansion Defense) moved to [item-stats-tools-curios-boss-drops](../todo/item-stats-tools-curios-boss-drops.md).

## Gotchas

- **Replace semantics.** A line missing from an edited list removes that attribute from the item. Edit the amounts through `targets.json` and the generator, or keep every line by hand.
- **Saints Dragons toml.** For the items with a `_note` (katana, Dragonlord sword, Worldroot sword and axe) the attack damage and speed in `config/saintsdragons/server/tools_and_armor.toml` no longer apply; the multipliers and abilities there still do.
- **Mob gear.** Mobs wearing vanilla gold armor (zombified piglins, zombies) get the GOLD values (17 armor, 2 toughness for a full set).
- **Monster Expansion set bonuses** sit outside attributes: a full Skrythe set has KB 1.0 whatever its pieces say.

- **`functionalarmortrim` errors at server start (fixed).** Alexandria compiles its data once at `ServerAboutToStartEvent`, before any level exists. Reading an armor item's default modifiers fires `ItemAttributeModifierEvent`, and Functional Armor Trim's `TrimEffects.attributes` reads `getWorld().isClientSide` on the still-null overworld, so each of ~259 armor items logged an `Exception caught during firing event: Cannot read field "f_46443_"` ERROR plus Alexandria's `Could not read the default attributes of <item>` WARN. It was harmless (Alexandria clears its defaults cache and recompiles at `ServerStartedEvent`, and `/alexandria verify` then reported 0 unreadable; a default stack has no trim, so the listener adds nothing anyway). The core mod's `TrimEffectsMixin` now skips the listener while a server exists without an overworld (`TrimEffectsGuard.serverLevelMissing`). Six Sophisticated Backpacks backpacks still log the same WARN for a different reason (their Curios capability needs a level); same transient, harmless effect.
- **Armor trims add on top.** Functional Armor Trim (`config/functionalarmortrim.json`) adds attributes per trim material, e.g. diamond and netherite trims +2 armor and +1 max health per piece. They are outside the ladder and still apply to edited items (checked: a diamond-trimmed golden chestplate gives 6 + 2 armor).
