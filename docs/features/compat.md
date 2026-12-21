# compat

The in-house compatibility packs `avaloria_compat`: a datapack that fixes third-party mods' data and a resource pack that fixes their client assets. [packfinder](packfinder.md) loads both on top of every other pack, so their files override the mods' own.

## Files

- `datapacks/avaloria_compat/pack.mcmeta`: pack metadata, and a `filter` that hides two broken `legionary` files (`remolders/advancement/adventure/kill_(a_mob|all_mobs).json`, and the `golden_cupric_lantern` recipe, recipe advancement and block loot table).
- `datapacks/avaloria_compat/data/epic/structures/`, `datapacks/avaloria_compat/data/grim_kingdoms/structures/`: structure `.nbt` overrides.
- `datapacks/avaloria_compat/data/stellaris/worldgen/template_pool/stronghold/`, `datapacks/avaloria_compat/data/fokastudio/worldgen/template_pool/end/stronghold/`: stronghold template pool overrides.
- `datapacks/avaloria_compat/data/opposing_force/advancements/`: `tame_slug.json` and `warden_challenge.json` overrides.
- `resourcepacks/avaloria_compat/pack.mcmeta`: pack metadata, and a `filter` that hides broken `small_end_features` and `serene_shrubbery` models.
- `resourcepacks/avaloria_compat/assets/goblins/sounds.json`, `resourcepacks/avaloria_compat/assets/simplybows/textures/item/blossom_bow/blossom_bow.png.mcmeta`: client asset fixes.

## How it works

Each override uses the same `data/<namespace>/<path>` or `assets/<namespace>/<path>` as the mod file it replaces ([data-map](../data-map.md)). The `filter` block in each `pack.mcmeta` is vanilla's: it hides matching files of every pack below, here the mod jars' own packs.

packfinder places both packs above all other packs: the datapack as `avaloria_compat` above the mod jars' data, the resource pack as `file/avaloria_compat` last in `config/packfinder/resourcepack_order.json`. No third-party resource pack in `resourcepacks/` touches the namespaces the resource pack overrides or filters, and no file in `kubejs/data/` has a path the datapack also has.

## Config / tunables

None.

## Changes

- 2026-12-20: Moved from `config/paxi/datapacks/avaloria_compat/` and `config/paxi/resourcepacks/avaloria_compat/` (loaded by Paxi) to `datapacks/avaloria_compat/` and `resourcepacks/avaloria_compat/` (loaded by packfinder), unchanged. The resource pack moved from the middle of Paxi's alphabetical order to the top. Headless test with `New World`: `/datapack list` ends with `[avaloria_compat], [dont-unzip-more-armor-trims-datapack.zip]`, and `/recipe give Developer legionary:golden_cupric_lantern` answers `Unknown recipe`, so the datapack filter applies. The resource pack fixes were not checked in a running client.

## Gotchas

- `filter` blocks only hide files of packs *below*. Keep both packs on top (the resource pack last in packfinder's `loadOrder`).
- The datapack ID `avaloria_compat` is the one Paxi (the pack loader before packfinder) gave it, so older worlds keep it without a warning.
