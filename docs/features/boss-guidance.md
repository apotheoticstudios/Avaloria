# boss-guidance

Core mod: after a boss stage is done, an on-screen title, a sound and a chat line tell the player what to do next. Invisible FTB Quests command rewards on the boss quests run `/avaloria guidance {p} <id>`; the popup data is in `data/<ns>/boss_guidance/`.

## Files

- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossguidance/BossGuidance.java`: the `/avaloria guidance` command, the delay, the checks (`once`, requirements, ending guard), the popup and the data loader.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossguidance/Guidance.java`: one popup and its codec.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/data/Requirements.java`: the shared `requires` / `requires_any` record each popup embeds (see [boss-progression](boss-progression.md#requirements-core-mod)).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/bossprogression/TickScheduler.java`: runs the delayed check.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/Avaloria.java`: calls `BossGuidance.register()`.
- `datapacks/avaloria_core/data/avaloria/boss_guidance/*.json`: the 14 popups (table below).
- `config/ftbquests/quests/chapters/act_1.snbt`, `act_2.snbt`, `act_iii.snbt`, `act_iv.snbt`, `act_v.snbt`, `epilogue.snbt`: one guidance reward on each contributing quest (table below).
- `kubejs/server_scripts/boss_progression/ending.js`: not changed; sets the `fantasiaEndingCreditsPending` flag and the ritual levitation the guard reads.
- `mods/avaloria-1.0.0.jar`: built jar.

## How it works

1. **Reward.** Each contributing boss quest has one reward:
   ```
   rewards: [{
   	auto: "invisible"
   	command: "/avaloria guidance {p} avaloria:<id>"
   	elevate_perms: true
   	id: "<reward id>"
   	silent: true
   	team_reward: false
   	type: "command"
   }]
   ```
   `team_reward: false` means every member of the quest team claims it for themselves, and `auto: "invisible"` claims it automatically, without a toast, when the quest completes for that player (or on their next login). `elevate_perms` runs it at permission level 2 (the `avaloria` root needs 2), `silent` hides the "queued" feedback, `{p}` is the claiming player's name.
2. **Command.** `/avaloria guidance <player> <id>` looks up the popup and schedules a check `delay_ticks` later (default 80, so the title doesn't cover the death animation) through `TickScheduler`. It logs `[BossGuidance] Queued <id> for <player> in 80 ticks`. An unknown ID fails with "Unknown boss guidance <id>".
3. **Checks at fire time**, in this order; a failed check logs `[BossGuidance] <id> skipped for <player>: <reason>` and doesn't mark it seen:
   - `already seen`: with `once` (default true), the ID is already in the player's seen list.
   - `requirements not met`: the shared requirements, checked on **this** player's advancements (per player, like ambushes and dimension locks). So the same reward can sit on every contributing quest (9 beasts, 2 dragons, 8 Hollow bosses): only the quest that completes the stage shows it. A teammate who never damaged the boss lacks its `beat_*` record and sees nothing from that reward.
   - `ending in progress`: the Ignivorus ritual (ending.js gives hidden Levitation II: amplifier 1, not visible) or the credits are pending (`fantasiaEndingCreditsPending` in KubeJS persistent data, saved under the entity NBT key `KubeJSPersistentData`; read with `saveWithoutId`).
   Checking after the delay means boss credit given on login (`BossCredit` pending credit) has landed before the check, whichever login handler runs first.
4. **Popup.** Title (gold), subtitle (yellow), fade 10/70/20 ticks (as dimension locks), the sound at the player (`playNotifySound`, master volume), and a chat line: the bold title plus `chat` (or the subtitle if `chat` is missing). Logs `[BossGuidance] Showed <id> to <player>: <title> / <subtitle>`.
5. **Once.** Shown IDs go in the string list `avaloria:boss_guidance_seen` in `ForgeData.PlayerPersisted`, which Forge copies across death. Check with `/data get entity <player> ForgeData.PlayerPersisted`.

Commands (permission 2):
- `/avaloria guidance <player> <id>`: the normal path (what the rewards run).
- `/avaloria guidance <player> <id> force`: shows it now, skipping the delay, requirements, `once` and the ending guard; doesn't mark it seen. For testing.
- `/avaloria guidance <player> reset`: clears the player's seen list.

The command is registered on a second `Commands.literal("avaloria")`, which Brigadier merges into the root from `BossCommands` (`/avaloria ambush`).

No popup for: the Ink Titan (the Blot follows in the same fight), Ignivorus and the heart quest (the ending), and the optional quests (Soul Furnace, Warped Mushlin King, Leivekilth, Azazel's Mask). Leivekilth unlocks nothing.

### Stages

All popups use the defaults: `delay_ticks` 80, `once` true, sound `minecraft:ui.toast.challenge_complete`.

| Guidance (`avaloria:`) | Contributing quests (reward ID) | Requirements | Title | Subtitle | Chat |
| --- | --- | --- | --- | --- | --- |
| `blot` | Blot `629A2B4DE686BF86` (`7BD19BE65C3D111F`) | `theinkarena:blot_defeated` | The Ink Horde Falls | Use an Ink Membrane in a swamp: the Guzzler hunts | Right-click an Ink Membrane for Bad Omen, then wait in a swamp, mangrove swamp or river, away from your base. The Guzzler will find you. |
| `guzzler` | Guzzler `5AAFD59DF249101E` (`7849726415FFECA8`) | `avaloria:beat_guzzler` | The Guzzler Is Dead | Carry Bad Omen into a jungle: Skyvern circles above | Use an Ink Membrane for Bad Omen in a jungle or the tropics, in a clearing with open sky. Skyvern dives from above the canopy. |
| `skyvern` | Skyvern `02F4E0B9F92B8F2F` (`6DEAF28B54FFCC5A`) | `avaloria:beat_skyvern` | The Skies Are Clear | Light a Beast Pit: defeat 1 of 9 Luminous beasts | Place a Beast Pit in a beast's biome, light it and use that beast's bait on it (see the quest book). Any 1 of the 9 Luminous beasts opens the way to Volitans. |
| `luminous_beast` | Coral Sea Viper `7E9ACEFFDF18C895` (`0C79FBC0F3015B5D`), Cherry Tree Ent `341FB2AA40A43E79` (`6EB668E59E6363EF`), Golden Hermit King `784DDDB43A0ADEDE` (`649188C29C03B942`), Bogged Bone Stalker `02A09C529A75E481` (`0EFBEF8DDB9383CA`), Arid Yeti `33FD7B81A3BEB00A` (`5D5DF119C11520F6`), Frigid Gator `5146B7A5107490F4` (`43A8D52CB42AB67D`), Red Mummy `3D7F697DF377EC93` (`1E0C9951FF8C5EAB`), Wind Phoenix `21A3DCB4BBD6168B` (`49F011C8EFD51509`), Albino Moth `322B4ADC6DD34797` (`121D023866F91CB4`) | `avaloria:beat_skyvern` + 1 of the 9 `beat_<beast>` (as `ambushes/volitans.json`) | A Beast Falls | Volitans now stalks the coasts under Bad Omen | With Bad Omen, Volitans can find you on beaches, at sea, on rivers and in swamps. |
| `volitans` | Volitans `6EA6A2BBB9187EDF` (`3A1CC37755C226C7`) | `avaloria:beat_volitans` | Volitans Is Slain | In the flower meadows, defeat Raevyx or Varasuchus | Use an Ink Membrane for Bad Omen in a meadow, flower forest, cherry grove or sunflower plains. Defeating either dragon opens the Nether for you. |
| `nether_dragon` | Raevyx `253C7CD0AE3C4E35` (`513BBAEFC0227F16`), Varasuchus `00551D267A9B3AA4` (`7419BE177817071D`) | 1 of `beat_raevyx`, `beat_varasuchus` (as the Nether lock) | The Nether Opens | Defeat the Scarecrow and the Basalt Executioner | You may enter the Nether. Summon the Scarecrow at a Beast Pit in a temperate forest or plains (rotten flesh, Nether Quartz in the off hand) and the Basalt Executioner in the basalt deltas (magma cream, Nether Quartz). Beating both wakes Ignathos. |
| `nether_beasts` | Basalt Executioner `658B41B78CD6D4CA` (`1F830BCE0E0F40AC`), Scarecrow `43C201CFFB2A94E2` (`171A31E7FB73AFA4`) | `beat_the_scarecrow` + `beat_basalt_executioner` + 1 of the 2 dragons (as `ambushes/ignathos.json`) | Ignathos Awakens | Bring Bad Omen to the arid wildlands | Use an Ink Membrane for Bad Omen in the badlands, a savanna or an oasis. Ignathos will come. |
| `ignathos` | Ignathos `6B278F815CFC604B` (`45A225C755141B2A`) | `avaloria:beat_ignathos` | The Stars Call | Find a Stellar Portal and an Explorer's House | The Stellar Hollow is open to you. Find a Stellar Portal, and light it with the Stellar Lighter from an Explorer's House. |
| `stellar_hollow` | the 8 Hollow boss quests: Scarlant Queen `4A25DF0E981BD44B` (`00DA6F0C31BA6173`), Pyre `3B9455F4ECA20EC1` (`2A077C6596764080`), Timewelder `6543D03D918B53B1` (`6696E590093D846C`), Varmint King `7FC1289C2C064E45` (`69743F0F1C34D958`), Thrasher `2C0C8DFBA101642C` (`38787CB35253F818`), Sacilic Abomination `6F78131C7BCD2180` (`2D69E0E5BF83E1BE`), Thunderbird `057E86F909F16B49` (`730C6B76254B3084`), Terrorflora `10C805861BF4B108` (`4524053F3BEBE57E`) | all 8 `beat_<boss>` | The Starforge Awaits | Forge the Stellar Catalyst and face Astralis | Bring a proof from each of the 8 Stellar Hollow regions to the Starforge, forge the Stellar Catalyst, and face Astralis. |
| `astralis` | Astralis `1EA046F5540281D0` (`7BABD0044C44A854`) | `avaloria:beat_astralis` | The Tyrant Has Fallen | Rakoth hunts the wildlands, Skrythe the peaks | With Bad Omen, Rakoth finds you in the arid wildlands and Skrythe on the mountain peaks. Defeat both to face Azazel. |
| `rakoth_skrythe` | Rakoth `6A9FD62C54B153E8` (`402DD987833F91B9`), Skrythe `626A672E61E386F0` (`5E560FD03E3BD77C`) | `beat_rakoth` + `beat_skrythe` | Azazel Waits | Find his temple in the Nether | Find Azazel's temple in the Nether, or call him yourself: surround a Blackstone Socle with 4 gold blocks on its sides and 4 ancient debris on its corners. |
| `azazel` | Azazel `1E1E6B87BFCF546F` (`6B61A4EE74BFA04C`) | `avaloria:beat_azazel` | His Throne Lies Below | Find the maze and bring him his mask | Take the Azazel Mask from his barrel. His true form waits on a throne in a maze deep under the Overworld (y -45 to -10). Use the mask on him, and refuse his offer. |
| `true_azazel` | The True Azazel `633629B4A103C30A` (`3E063B5C5F1D917C`) | `avaloria:beat_azazel_human` | The Way Is Open | Craft 12 Eyes of Ender and find the stronghold | Craft 12 Eyes of Ender and follow them to the stronghold. The End portal waits. |
| `ender_dragon` | Ender Dragon `31720F6CD67AF884` (`16BB29D0E80BAD3A`) | `avaloria:beat_the_ender_dragon` | One Beast Remains | Pit on the bedrock altar, holding the dragon egg | In the End, place a Beast Pit on the bedrock altar (bedrock 1 and 2 blocks below it) and right-click it holding the dragon egg. Ignivorus descends. |

The `stellar_hollow` popup needs the 8 kills, not the 8 Starforge proofs (`avaloria:starforge/<boss>`), so it sits on the boss quests.

## Config / tunables

Fields of `datapacks/avaloria_core/data/avaloria/boss_guidance/<id>.json` (re-read on `/reload`; a file that fails to parse is skipped with `[BossGuidance] Skipping <id>: ...`; an unknown sound logs a warning; the log says `[BossGuidance] Loaded N boss guidance entries`):

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `title` | `boss_guidance/<id>.json` | required | Title text (gold) |
| `subtitle` | `boss_guidance/<id>.json` | required | Subtitle text (yellow) |
| `chat` | `boss_guidance/<id>.json` | the subtitle | Chat line after the bold title |
| `sound` | `boss_guidance/<id>.json` | `minecraft:ui.toast.challenge_complete` | Sound event played to the player |
| `delay_ticks` | `boss_guidance/<id>.json` | 80 (0–1200) | Ticks between the reward claim and the check |
| `once` | `boss_guidance/<id>.json` | true | Show at most once per player |
| `requires` / `requires_any` | `boss_guidance/<id>.json` | none | Shared requirements, checked on the player |

## Changes

- 2026-12-20: Created ([todo](../todo/boss-guidance-title-popups.md)): the command, 14 popups and 32 invisible rewards. Tested headless with `--keep-running`/`--send` in `New World` (joined after 149 s; `[BossGuidance] Loaded 14 boss guidance entries`, also after `/reload`; no `Skipping` or sound warnings; 1018 ERROR lines, none from the change). Results:
  - Existing world burst: on join FTB Quests claimed 8 rewards; 80 ticks later `rakoth_skrythe`, `azazel` and `true_azazel` showed (chat lines in the log), the second `rakoth_skrythe` logged `already seen`, `skyvern`, `guzzler` and `stellar_hollow` logged `requirements not met` (the test player lacks those records).
  - `force`: showed `guzzler` at once without the record. Unknown ID: failure message.
  - Without `avaloria:beat_guzzler`: `requirements not met`; with it: `Showed`; again: `already seen`; `reset` emptied the list.
  - Delay: queued between game time 28343 and 28364, fired between 28416 and 28437 (80 ticks).
  - `requires_any`: `luminous_beast` with Skyvern and none of the 9 beasts skipped; with `beat_red_mummy` it showed.
  - Ending guard: `effect give Developer minecraft:levitation 30 1 true` → `ending in progress`; with `fantasiaEndingCreditsPending` set in KubeJS persistent data (temporary KubeJS command, `/data get entity Developer KubeJSPersistentData` showed `{fantasiaEndingCreditsPending: 1b}`) → `ending in progress`; flag removed → `Showed`.
  - Through FTB Quests: `/ftbquests change_progress Developer reset|complete 7E9ACEFFDF18C895` (Coral Sea Viper) queued and showed `luminous_beast`; the same for the Cherry Tree Ent logged `already seen`. Re-granting `avaloria:beat_guzzler` after resetting the Guzzler quest completed it (once its Ink Membrane dependency was complete) and showed `guzzler`.
  - Not tested: the look on screen and the sound, a two-player team, the real ending (in game).
- 2026-12-21: In-game test passed (checked by the user): every stage's title popup shows once per player, also for a two-player team, and none show during the ending. Closed the todo `docs/todo/boss-guidance-title-popups.md`.

## Gotchas

- A player who logs out during the 80 ticks loses that popup: the reward is already claimed. The next contributing quest of a split stage can still show it.
- Popups queued on the same tick (the login burst on existing worlds, accepted) overwrite each other's titles; the last one stays on screen. Chat keeps all of them.
- A teammate who didn't damage the boss never gets that stage's popup (their reward is used up). Intended: the gates are per player too.
- The ending guard's levitation signature (amplifier 1, hidden) also matches a hidden Levitation II from another source, e.g. a fermented potion in the offhand. That only skips a popup.
- `KubeJSPersistentData` is KubeJS's NBT key (KubeJS 2001.6.5). If a KubeJS update renames it, only the credits-pending half of the guard stops working.
- `/ftbquests change_progress ... reset` doesn't clear the seen list; use `/avaloria guidance <player> reset` too.
