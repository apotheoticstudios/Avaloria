# Changelog

## 1.4.0 - Filters

Minecraft 1.20.1, Forge 47+.

### Added
- `filter` in the order files: hide files inside resource packs and datapacks without editing them. It maps pack names (wildcards allowed) to paths inside the pack, where `*` stays in one folder and `**` crosses folders. The game then takes those files from the packs below.
- A warning when a `filter` entry matches no pack.

## 1.3.0 - Wildcards, order log, Paxi

Minecraft 1.20.1, Forge 47+.

### Added
- Wildcards (`*`, `?`) in `loadOrder` and `exclude` entries, for zips whose names change with each update. An exact name wins over a pattern.
- `"logOrder": true` in an order file logs the resulting order with every pack's ID whenever it changes.

### Fixed
- The order is now applied with Paxi installed too. Paxi replaced the pack-selection step that PackFinder hooked into, so PackFinder's order was skipped; PackFinder now orders the selection after it is set.

## 1.2.0 - Exclude

Minecraft 1.20.1, Forge 47+.

### Added
- `exclude` in the order files: file or folder names PackFinder leaves alone. Excluded resource packs stay optional in the Resource Packs screen; excluded datapacks don't load. For packs that mods write into `resourcepacks/` at launch.

### Changed
- An order file may leave out `loadOrder` (for example one with only `exclude`).

## 1.1.0 - Anchors

Minecraft 1.20.1, Forge 47+.

### Added
- Anchors in the order files: an `@<pack id>` entry places the packs listed before it directly below that pack, so they can load among vanilla's, mods' and a world's packs instead of above all of them. Files without anchors work as before.
- A warning, with the list of available pack IDs, when an anchor names no pack.

## 1.0.0 - First release

Minecraft 1.20.1, Forge 47+.

### Added
- Loads every pack in `resourcepacks/` and `datapacks/` as an always-enabled pack, ordered by `config/packfinder/`.
