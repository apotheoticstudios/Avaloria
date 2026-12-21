# core

The core mod (`avaloria`). Shared code that the other Avaloria mods build on goes in the mod; data and tuning it reads go in a datapack in `datapacks/` ([packfinder](packfinder.md)). It also hosts run-pack's single-player command listener.

## Files

- `mod-src/avaloria/`: the mod (Java, Gradle, own README/CHANGELOG). Scaffolded from [mod-template](mod-template.md).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/Avaloria.java`: `@Mod` entry point. On the client, registers `DevRcon`'s server start/stop listeners.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/remote/`: run-pack's command listener (`DevRcon`, `RconListener`). See [run-pack](run-pack.md#on-demand-commands).
- `mods/avaloria-1.0.0.jar`: built jar (tracked; `repo` in `mods.json`).

## How it works

Forge loads the mod from `mods/`. The constructor logs `avaloria loaded`. On a client it also registers the dev command listener, which stays off unless run-pack set `AVALORIA_RCON` ([run-pack](run-pack.md)).

The template's starter datapack `datapacks/avaloria_core` doesn't exist yet; the first todo that needs core mod data creates it next to `datapacks/avaloria_compat` ([compat](compat.md)). New IDs go in the `avaloria` namespace (`data/avaloria/...`). Overrides of another mod's files use that mod's namespace and path ([data-map](../data-map.md)).

When the core mod grows, list each package here and give each separate behaviour its own feature doc.

## Config / tunables

None yet.

## Changes

- 2026-11-28: Created from the modpack template and built (`mods/avaloria-1.0.0.jar`, JDK 21). Headless load test without a world (`./run-pack.sh --headless --until 'Sound engine started'`, no saves exist): pass, ready after 26 s, `avaloria loaded` logged, 713 ERROR lines vs 756 in the previous launch, none from `avaloria`. The world join and the command listener are not tested yet.

## Gotchas

- The command listener uses client-only classes. Keep its registration inside the `Dist.CLIENT` check, or a dedicated server crashes on load.
- Build with JDK 17 or 21 (`cd mod-src/avaloria && ./gradlew build`). The build copies the jar into `mods/`.
