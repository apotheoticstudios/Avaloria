# Avaloria Core

Data for the Avaloria core mod (`avaloria`): what the mod reads, as datapack JSON. Requires the core mod; without it the files do nothing. Edit, then `/reload`.

## Boss progression

Under `data/avaloria/` ([docs](../../docs/features/boss-progression.md)):

- `ambushes/<name>.json`: one Bad Omen ambush boss each: `boss`, `biome` (ID or `#tag`), `requires` (advancement IDs), `stage`, `color` (boss bar colour), `placement` (`ground` or `above_canopy`).
- `beast_summons/<name>.json`: one beast pit summon each: `entity`, `bait` (main hand), optional `catalyst` (off hand), `biome`, `radius`, `in_water`, `padding`.
- `boss_restrictions.json`: `banned` and `ritual_only` bosses, Luminous `variants` (`rare` and its `normal` variants) and `variant_unlock_range`.
- `ambush_settings.json`: `check_interval_ticks`, `warning_seconds`, `bad_omen_ticks`, `boss_bar_range`, `newest_stage_chance`.
- `advancements/beat_<boss>.json`: hidden kill records, criterion `avaloria:boss_killed` with the `entity` it records.

## Scrapping

[docs](../../docs/features/scrapping.md):

- `data/minecraft/tags/point_of_interest_type/acquirable_job_site.json`: removes `minecraft:armorer`, so villagers no longer take blast furnaces as a job site.

Minecraft 1.20.1 (pack format 15).
