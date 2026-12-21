# PackFinder

**A modpack helper mod.** Loads every resource pack and datapack in the instance's `resourcepacks/` and `datapacks/` folders, so packs can stay where the CurseForge app installs them.

Forge 1.20.1 mod by soldierdonkey2.

## What it does

- Every zip or folder pack in `resourcepacks/` and `datapacks/` is always enabled, in every world.
- Priority among those packs is fixed by the order files, not by `options.txt` or the world.

## Requirements

- Minecraft **1.20.1**
- Forge **47.x** or newer 1.20.1 builds

## Configuration

`config/packfinder/resourcepack_order.json` and `config/packfinder/datapack_order.json` (both optional):

```json
{ "loadOrder": ["lowest priority.zip", "highest priority"] }
```

Entries are file or folder names. `*` (any run of characters) and `?` (one character) match several, which keeps a list working when an update renames a zip: `"FreshAnimations_*.zip"`. A pattern takes the matching packs in alphabetical order, except those an exact name lists elsewhere: an exact name always wins. Packs that aren't listed load alphabetically, below the listed ones. Changes apply on F3+T or `/reload`.

By default every pack from these folders loads above all other packs (vanilla, mods' own packs, a world's datapacks). To put some of them lower, add an **anchor**: an entry `@<pack id>` naming a pack PackFinder doesn't own. The packs listed before an anchor load directly below that pack. Packs after the last anchor, and unlisted ones, still go on top.

```json
{ "loadOrder": ["low.zip", "@mod:somemod", "mid", "@fabric", "top.zip"] }
```

Here `low.zip` loads just below the `mod:somemod` pack, `mid` just below `fabric`, and `top.zip` above everything. Anchors are exact pack IDs, without wildcards. Datapack IDs are what `/datapack list` prints, without the `(built-in)` or `(world)` note. If an anchor names no pack, the log warns and lists the available IDs, and the packs before it move on to the next anchor.

To see the result, add `"logOrder": true`. Whenever the order changes, the log then lists every selected pack with its ID, lowest priority first, marks PackFinder's own, and names the packs that are available but not selected. That is the easiest way to find resource pack IDs for anchors.

To leave a pack alone, list its file or folder name (wildcards allowed) under `exclude`. Use it for packs that another mod writes into the folder at launch:

```json
{ "loadOrder": ["low.zip"], "exclude": ["Quark Programmer Art.zip"] }
```

An excluded resource pack is still offered by the game's Resource Packs screen, switched off, as it would be without PackFinder. An excluded datapack doesn't load. A name that is in both `loadOrder` and `exclude` stays excluded, with a warning.

To hide some of a pack's files without editing it, add `filter`. It maps a file or folder name of a pack (wildcards allowed) to paths inside that pack:

```json
{
  "filter": {
    "FreshAnimations_*.zip": ["assets/minecraft/optifine/cem/spider*"],
    "SomeDatapack.zip": ["data/somepack/recipes/**"]
  }
}
```

The game acts as if the pack didn't have those files, so it takes them from the packs below, or from vanilla or the mod. In a path, `*` and `?` stay within one folder, `**` crosses folders, and `**/` also matches no folder at all. Only whole files can be hidden, not entries inside them, and `pack.mcmeta` is never hidden. A texture's animation file is separate, so hide `name.png*` to drop both. `filter` only applies to packs PackFinder loads, not to excluded ones. This differs from the `filter` section of `pack.mcmeta`, which hides files of the packs below.

PackFinder works alongside Paxi, so packs can move from Paxi's folders one at a time; anchors can name Paxi's packs.

## For developers

### Building

Requires JDK 17 (or 21 to run Gradle 8.8).

```
./gradlew build
```

The reobfuscated jar is written to `build/libs/` and copied into the instance's `mods/` folder, replacing any older `packfinder-*.jar`.

### Publishing to CurseForge

```
CURSEFORGE_TOKEN=your-token ./gradlew publishCurseForge
```

Set `curseforge_project_id` in `gradle.properties` first and bump `mod_version`. **Never commit the API token.** Release notes come from `CHANGELOG.md`.

## Credits and license

Made by **soldierdonkey2**. License: **[MIT](LICENSE)**.
