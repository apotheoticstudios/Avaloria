# fetch

`./fetch.sh` fills `mods/` and `resourcepacks/` from the tracked manifest `mods.json` and verifies every third-party file by SHA-1. `./fetch.sh --generate` rewrites the manifest. Only the `repo` files are tracked in git; `.gitignore` ignores every other jar in `mods/` and zip in `resourcepacks/`.

## Files

- `THIRD_PARTY_NOTICES.md`: license notice for the third-party jars tracked in git.
- `.gitignore`: ignores `mods/*.jar` and `resourcepacks/*.zip`, with a `!` line for each `repo` file (own mods by pattern).
- `fetch.sh`: wrapper. Builds the tool with cargo and sets `FETCH_GAME_DIR` to the instance root.
- `mods.json`: the manifest, one entry per shipped jar (`mods`) and resource pack zip (`resourcepacks`).
- `tools/fetch/Cargo.toml`, `tools/fetch/Cargo.lock`: Rust crate.
- `tools/fetch/src/main.rs`: options.
- `tools/fetch/src/manifest.rs`: manifest format, validation, hashing.
- `tools/fetch/src/generate.rs`: `--generate`.
- `tools/fetch/src/fetch.rs`: fetching, `--check`, manual download watching.

## How it works

```
./fetch.sh              # download missing mods and resource packs, and verify
./fetch.sh --check      # report drift, change nothing, exit 1 if out of sync
./fetch.sh --generate   # after adding, updating or removing a mod or resource pack
```

Run `./fetch.sh` after cloning, and after any pull that changes `mods.json`. After changing mods or resource packs in the CurseForge app, run `--generate`, read the `+`/`~`/`-` lines and commit `mods.json`.

Both lists work the same way. For resource packs:

- Only `.zip` files directly in `resourcepacks/` are listed.
- Folders in `resourcepacks/` and everything in `datapacks/` aren't covered: they stay tracked in git.
- [packfinder](packfinder.md) loads every listed pack; add a new one to its `loadOrder` if its priority matters.

### Sources

| `source` | Where the file comes from | Set by `--generate` when |
| --- | --- | --- |
| `curseforge` | CurseForge CDN `url` | the launcher data matches the jar and `allowModDistribution` is not false |
| `modrinth` | Modrinth CDN `url` | not `curseforge`, and Modrinth knows the SHA-1 |
| `manual` | the user's browser, from `page` | the author opted out on CurseForge and Modrinth doesn't have the file |
| `repo` | git | the file is `<mod-src folder>-<version>.jar`, or the entry was already `repo` |

To keep any other file in git, set its entry to `{"file": "...", "source": "repo"}`; regeneration preserves it. Also add `!mods/<file>` or `!resourcepacks/<file>` to `.gitignore`; `--generate` warns about a `repo` file that is still ignored. Only do this when the jar's license allows redistribution. [THIRD_PARTY_NOTICES.md](../../THIRD_PARTY_NOTICES.md) carries the license notice; add or remove a row there when a third-party `repo` file changes.

### Generate

Reads the jars in `mods/`, the zips in `resourcepacks/` and `minecraftinstance.json` (untracked, written by the CurseForge app). An existing entry with the same file name and SHA-1 is kept as it is, so a clone whose launcher data is incomplete doesn't lose sources. Files that `.gitignore` names individually (`mods/<name>.jar`) are left out. A file with no source stops the run without writing. The Modrinth lookup (`/v2/version_files`) sends only SHA-1 hashes.

### Fetch

1. Files with the right size and SHA-1 are skipped and copied into the cache (`~/.cache/avaloria-mods/<sha1>.jar` or `.zip`, or `FETCH_CACHE`).
2. Missing or differing jars come from the cache, else are downloaded (8 at a time, 3 attempts) and verified before they replace anything.
3. Manual entries: the tool lists the pages, offers to open them, then checks `--downloads` (default `~/Downloads`) and the target folders every second for a `.jar` or `.zip` with a matching size and SHA-1. The file name doesn't matter. Without a terminal, or with `--no-wait`, it lists them and exits 1.
4. `repo` entries are only checked for presence, because local rebuilds change their bytes.

A differing file, or one that is no longer listed but matches what the tool recorded in `.cache/fetch/installed.json`, is moved to `.cache/fetch/replaced/` (packs under `replaced/resourcepacks/`). Other unlisted files only produce a warning.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `--downloads <dir>` | command line | `~/Downloads` | Folder watched for manual downloads |
| `--no-open` | command line | off | Don't offer to open pages |
| `--no-wait` | command line | off | Don't watch for manual downloads |
| `FETCH_CACHE` | environment | `~/.cache/avaloria-mods` | Download cache |

## Changes

- 2026-12-20: `--generate` added two jars the user installed in the CurseForge app: `trade-cycling-forge-1.20.1-1.0.7.jar` ([villager-qol](villager-qol.md)) and `the_config_of_alexandria-1.2.12-1.20.1.jar` (item-stats todo). Both `curseforge`; 237 jars now.
- 2026-12-20: `--generate` after the [packfinder migration](packfinder.md#changes) added two Modrinth packs that the CurseForge app doesn't track: `Os' Colorful Grasses (Short).zip` and `§6Immersive§8_§6Interfaces§8.zip` (Immersive Interfaces 0.8.2). 32 resource packs now. `config/paxi/` no longer holds packs.
- 2026-11-28: Created from the modpack template. `--generate` ran on this instance: 235 jars (216 CurseForge, 15 Modrinth, 2 manual, 2 repo) and 30 resource packs. The 233 fetched jars and 30 zips were untracked (they stay on disk). `Life Steal Enchant 1.0.0 - 1.20.1.jar` has no public download and stays in git as `repo` ([THIRD_PARTY_NOTICES.md](../../THIRD_PARTY_NOTICES.md)). Not yet tested: a full fetch into an empty `mods/`.

## Gotchas

- A new own mod whose id doesn't start with `avaloria` needs its own `!mods/<id>-*.jar` line in `.gitignore`.
- Nothing runs this automatically (not `run-pack.sh`, not a git hook, not the CurseForge app).
- The first removal of an old jar needs a previous fetch run on that machine; before that it is only reported as unlisted.
- Shader packs are not covered.
- Windows is untested, and the wrapper needs a bash shell.
