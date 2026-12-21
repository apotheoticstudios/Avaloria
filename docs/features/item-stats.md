# item-stats

Item attribute values (armor, toughness, knockback resistance, attack damage and speed) set per item with The Config of Alexandria, so armor and weapons follow one ladder per tier of `SYSTEM_CONFIG` in `kubejs/server_scripts/armor.js`.

## Files

- `mods/the_config_of_alexandria-1.2.12-1.20.1.jar`: The Config of Alexandria 1.2.12 (CurseForge project 1744424; fetched via `mods.json`, see [fetch](fetch.md)). Needs Forge 47.4.10+; Curios and JEI optional.
- `config/the_config_of_alexandria/items/`: one file per mod namespace, one entry per registered item (`disabled`, `display_name`, `apotheosis_tag`, `tags`, `attributes`). Our stat edits live here.
- `config/the_config_of_alexandria/entities/`: one entry per mob type. Untouched (boss tuning is in [boss-balance](../todo/boss-balance-rebalance.md)).
- `config/the_config_of_alexandria/settings/dev_team.json`: players who get Alexandria's chat notices (`soldierdonkey`).
- `config/the_config_of_alexandria/.cache/`: what Alexandria generated (`generated_defaults.json`, `generated_mob_attributes.json`, `item_classification_defaults.json`). Shipped, see below.
- `.gitignore`: ignores the mod-written `README.md`, `ATTRIBUTES.md` and `TAGS.md` in that folder; `backups/` is already ignored by the global `backups/` line.

## How it works

Alexandria writes an entry for every registered item on the first world start, and adds entries for new items at later starts. Existing entries only change through `/alexandria regenerate` (attributes) and `/alexandria regenerate tags` (tag lists, Apotheosis types, `TAGS.md`). The baseline was generated on 2026-12-20 after `/reload` (KubeJS changes no item attributes: only `durability_fix.js` and `potion_stacking.js` touch items), then `regenerate` and `regenerate tags`.

- **Replace semantics.** An `attributes` list that differs from the game's defaults replaces the item's default modifiers entirely. Every line an item should keep (speed malus, reach, stealth, Defense, …) must stay in the list. Untouched lists follow the game, also after mod updates.
- **`tags`.** Filled by `regenerate tags` with every item tag the item has. An untouched list follows datapack changes; an edited list replaces the item's memberships. We don't edit tags.
- **`.cache/`** records what was generated; Alexandria compares against it to tell our edits from mod-default changes. Commit it together with the `items/` it belongs to.
- **Applying.** Alexandria reads the files at server start and on `/alexandria reload`. Worn and held items update without re-equipping.
- **Commands** (permission 2, or a `dev_team.json` player): `/alexandria reload`, `/alexandria verify` (re-reads every default and counts matching, edited, outdated and unreadable entries), `/alexandria inspect [item]`, `/alexandria regenerate [tags]`, `/alexandria keep`. After a mod update: `/alexandria regenerate`, then `/alexandria reload` lists edited entries whose defaults changed.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `players` = `["soldierdonkey"]` | `config/the_config_of_alexandria/settings/dev_team.json` | `[]` | Alexandria's chat notices and command replies go to this player; grants no permissions |

## Changes

- 2026-12-20: Created (todo `item-stats-alexandria`, steps 1–3). The mod was added to `mods.json` in `2482bef`. Generated files tracked as an unedited baseline (`/reload`, `/alexandria regenerate`: nothing to add; `/alexandria regenerate tags`: 5541 items). `/alexandria verify`: 5541 entries match the game's defaults, 0 edited.

## Gotchas

- **`functionalarmortrim` errors at server start.** Alexandria compiles its data once at `ServerAboutToStartEvent`, before any level exists. Reading an armor item's default modifiers fires `ItemAttributeModifierEvent`, and Functional Armor Trim's `TrimEffects.attributes` reads `getWorld().isClientSide` on a null overworld, so each of ~259 armor items logs an `Exception caught during firing event: Cannot read field "f_46443_"` ERROR plus Alexandria's `Could not read the default attributes of <item>` WARN. Harmless: Alexandria clears its defaults cache and recompiles at `ServerStartedEvent`, when the overworld exists, and `/alexandria verify` then reports 0 unreadable. Trim effects only read the level when an item's modifiers are computed, which works once the world is loaded.
