# mod-configs

Settings for third-party mods.

## Files

- `config/`: mod settings
- `defaultconfigs/`: server config defaults copied into new worlds
- `config/packfinder/`: resource pack order ([packfinder](packfinder.md))
- `config/the_config_of_alexandria/`: per-item attribute values ([item-stats](item-stats.md))

## How it works

Each mod reads its own files from `config/`.

Only settings are tracked. Files that mods write out themselves (docs, examples, translations, themes, editor and session state) are ignored in [.gitignore](../../.gitignore) under `Config: runtime-only paths` and `Config: written by mods`, and the mods recreate what they need on launch. When a mod is removed, delete its config in the same commit.

## Config / tunables

One row per setting changed from the mod's default.

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `ignivorusSpawningEnabled`, `varasuchusSpawningEnabled` = `false` | `config/saintsdragons/server/spawning.toml` | `true` | No Ignivorus or Varasuchus roosts ([structure-limits](structure-limits.md)) |

## Changes

- 2026-11-28: Created from the modpack template. Avaloria's existing ignore lines were merged into `.gitignore`. `config/fancymenu/ui_themes/` and `config/fancymenu/layout_editor/` stay tracked (custom menus), unlike the template.

## Gotchas

None known.
