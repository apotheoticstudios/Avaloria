# Avaloria

Development instance of the **Avaloria** modpack. TODO: one sentence on what the pack is. Minecraft 1.20.1, Forge 47.4.15. Changes: [CHANGELOG.md](CHANGELOG.md).

## Repository layout

| Path | What it is |
| --- | --- |
| `mod-src/` | Source for our own Forge mods: `avaloria` (core), and `packfinder` (not installed yet: [todo](docs/todo/packfinder-migrate-from-paxi.md)). New mods start from `mod-src/_template/new-mod.sh`. Built jars go to `mods/`. |
| `config/`, `defaultconfigs/` | Mod configs, and server config defaults copied into new worlds. |
| `config/paxi/datapacks/`, `config/paxi/resourcepacks/` | Every pack here is always loaded, by [Paxi](docs/features/paxi.md) (priority in `config/paxi/*_load_order.json`). Custom data lives in `config/paxi/datapacks/avaloria_*`. These stand in for the template's `datapacks/` and `resourcepacks/avaloria_*` until the [packfinder migration](docs/todo/packfinder-migrate-from-paxi.md). |
| `kubejs/` | Scripts and data from before the template layout ([kubejs](docs/features/kubejs.md)). |
| `shaderpacks/` | Shader packs shipped with the pack (tracked, not fetched). |
| `python/` | Helper and generator scripts, one folder per area (`publish/`, `worldgen/`). See [docs/feature-map.md](docs/feature-map.md) for what each belongs to. |
| `tools/` | Rust apps (`fetch`, `run_pack`). |
| `run-pack.sh` | Launch the instance from the shell, headless smoke tests, commands in the running world. See [docs/features/run-pack.md](docs/features/run-pack.md). |
| `fetch.sh`, `mods.json` | Mod and resource pack manifest, and the script that downloads and verifies `mods/` and `resourcepacks/` from it. See [docs/features/fetch.md](docs/features/fetch.md). |
| `publish.sh` | Build and upload our mods and packs to CurseForge. See [docs/features/mod-publishing.md](docs/features/mod-publishing.md). |
| `mods/`, `resourcepacks/` | Shipped binaries. In `mods/`, only our own and a few third-party jars are tracked; the rest are fetched. The zips in `resourcepacks/` are fetched but not loaded: Paxi loads its own copies ([paxi](docs/features/paxi.md#gotchas)). |
| `docs/` | Contributor/backend docs. See [docs/README.md](docs/README.md). |
| `CHANGELOG.md` | Release notes, newest first. |
| `THIRD_PARTY_NOTICES.md` | Licenses of the third-party jars tracked in git. |

For a full map of every custom file and the feature it belongs to, see **[docs/feature-map.md](docs/feature-map.md)**.

Not tracked (see [.gitignore](.gitignore)): worlds, logs, crash dumps, launcher state, build output.

## Getting started

1. Clone the repo into a CurseForge instance folder (the repo root is the instance root).
2. Run `./fetch.sh` to download the mods and resource packs (needs [Rust](https://rustup.rs); it walks you through the few manual downloads). Run it again after a pull that changes `mods.json`.
3. Launch the instance with Forge 47.4.15 on Minecraft 1.20.1.
4. Edit configs, datapacks or resource packs (in `config/paxi/`), then reload (`/reload` for datapacks, F3+T for resource packs) and test. Mod code changes need a rebuild (below) and a restart.

Building one of our own mods (needs JDK 17 or 21; the jar is copied into `mods/`):

```sh
cd mod-src/<mod_id> && ./gradlew build
```

Build and publish our mods and packs to CurseForge: `./publish.sh` (see [docs/features/mod-publishing.md](docs/features/mod-publishing.md)).

## Workflow

- We commit directly to `main`; branches and PRs are optional.
- Pull before starting and before pushing. Never force-push shared work.
- Tell the team before changing shared configs, mod lists, or assets someone else is editing.
- Before marking work done: launch the instance, check the feature, and check for new errors.

Contributors (people and agents): read [AGENTS.md](AGENTS.md) for the documentation and commit rules.
