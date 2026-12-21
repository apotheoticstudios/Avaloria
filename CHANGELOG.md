# Changelog

Newest first. One line per player-visible change, starting with the feature name ([AGENTS.md](AGENTS.md) rule 6).

## Avaloria (unreleased)

### Features:

- villager-qol: an optional "Villager Tips" quest in the prologue explains villager pickup, trade rerolling and zombie villager persistence.
- villager-qol: sneak and right-click an adult villager with an empty hand to pick it up as an item, then right-click a block to set it down. It keeps its profession, level, trades, prices and cure discounts, and forgets its bed and workstation. The item doesn't burn or despawn. Sneak-right-click no longer opens trades.
- villager-qol: zombie villagers made from villagers, and those placed in abandoned villages and other structures, never despawn (also after they pick up an item). Naturally spawned ones still do.
- villager-qol: new mod Trade Cycling (`trade-cycling-forge-1.20.1-1.0.7.jar`): a villager you haven't traded with yet can reroll its offers with the arrow button in its trade screen (or the C key).
- potions: JEI has information pages on crafted potions and on Nether Wart and Brown Mushroom explaining raw potions, upgrades, splash and lingering conversions and fermenting.
- boss-guidance: after each boss stage, a title (with a sound and a copy in chat) tells you what to do next: where the next boss hunts, which beasts to summon, where to go. Each popup shows once per player, only once you've beaten what that stage needs, and never during the ending. On an existing world, the popups for stages you already finished show once on your first login.
- jei-compat: the Monster Expansion Foundry gets JEI's "+" button, which fills the 5x5 grid from your inventory (shift-click for a full stack), and the Foundry is listed as the workstation for its recipes.

### Fixes:

- boss-balance: hits landing on a Monster Expansion monster (Ignathos, Rakoth, Skrythe, Leivekilth) during its attacks are no longer lost when several land close together; all of them apply once the attack ends. Arrows and other projectiles hit these monsters even when they have been stuck for a while.
- scrapping: the Bone Chestplate recipe no longer has an empty centre slot (it asked for an item from a mod that isn't installed); it takes Heavy Bone there instead.
- kubejs: the Axolotl, Gatesentry, Plague Doctor and Swampland Folks armor recipes now ask for Axolotl Iron and Treated Leather; a typo had left those slots empty, so the pieces were far too cheap (the Axolotl helmet took one Flowering Azalea).
- boss-progression: `/checkbiometags id <biome>` accepts IDs like `minecraft:swamp` and lists their tags; it used to fail or report no tags.

### Changed:

- boss-balance: Volitans, Raevyx and True Azazel no longer dodge hits at random; Raevyx's ground rend, the Ignivorus ultimate and True Azazel's jump attack can be hit; Astralis no longer randomly becomes immune (Resistance XI); Azazel's shield no longer heals him. Guards, Azazel's scenes and the Varasuchus tail guard are unchanged, as are tamed dragons.
- boss-balance: bosses no longer ignore fire, explosions, lightning, arrows, potions, wither and dragon's breath from players, and Monster Expansion bosses accept harmful potion effects. Fall, drowning, cactus and suffocation protections stay; bosses that were fire immune (and Ignivorus) still ignore lava and magma floors, and bosses don't hurt themselves with their own explosions and lightning. Tamed dragons are unchanged.
- item-stats: armor follows one ladder per tier (leather 7 → wood 8 → stone 10 → bone 13 → iron 15 → gold 17 → diamond 20 → netherite 20 → stellar 24 armor for a full set, plus toughness from gold up). Modded sets now match their tier: Bret Corsair, Ogre, Executor and Guard Captain armor drop to leather values, gold armor and the gold-tier sets (Centurion, Bret Clothes, Maskerade, Recon Knight) rise to 17 with 0.5 toughness per piece, Stellar drops from 33 to 24 armor and gains knockback resistance. No piece gives more than 15 % knockback resistance (Blunt, Ogre, Furnacemaster and Depth Scaphander sets were knockback-immune). Other bonuses (speed, stealth, experience) are unchanged. Uses the new mod The Config of Alexandria (`the_config_of_alexandria-1.2.12-1.20.1.jar`).
- item-stats: weapons follow the same ladder: swords deal 4 (wood) → 5 → 5.5 (bone) → 6 (iron) → 7 (gold) → 8 (diamond) → 10 (netherite) → 13 (stellar), axes 3–4 more at a slower swing; maces and spears follow their tier's sword. Gold swords and axes hit like a tier above iron. Boss and special weapons keep their swing speed and are set by when you can get them: the Blood Tempest katana drops from 9 to 5.5 damage and Triple Threat from 16 to 11, while Charcraw (24.5), Rimescourge (32.5), Horn of the Shattercry and Spire Shell Bulwark (19.5) and most Act III boss weapons hit much harder. Ability damage and boss multipliers are unchanged.
- potions: the potion quest moved from Act II to an optional Act I branch after the Ink Titan: Raw Potions, Splash and Lingering, Stronger Potions and Fermentation, each showing how to craft that stage.
- potions: holding a fermented potion in your offhand no longer gives its effect. Its stored duration still grows, up to double after 5 minutes, then stops; each potion keeps its own growth. Potions grown past double are cut back to double.
- potions: Strong upgrades take a Gold Ingot and Mighty upgrades a Diamond (were a Diamond and Netherite Scrap); the Paralysis, Harming, Decay and Creeping Shadow recipes take a Diamond instead of Netherite Scrap.
- potions: fermenting moved to the crafting table: a stack of raw potions (up to 16) plus one Nether Wart or Brown Mushroom ferments the whole stack (was 2 Nether Wart per potion at a smithing table), so you can ferment before reaching the Nether.
- ftb-quests: The True Azazel is now part of Act V, between Azazel and the Eyes of Ender: find the maze under the Overworld, then defeat him. An optional quest explains his mask and where to find another. Beating him before the quest unlocks counts. The Azazel quest now completes for everyone who damaged him (it used to need the Staff of Manipulation picked up) and warns against sparing him.
- boss-credit: The Divine Chariot Azazel and The True Azazel now credit everyone who damaged them when their death scene ends (they never truly die). Joining the True Azazel's cult, or sparing the first Azazel, credits nobody.
- nether-gate: the Nether only lets in players who have beaten Raevyx or Varasuchus (dealt damage before it died); others get a message naming the dragons and stay put. A teammate's kill doesn't count. Leaving the Nether always works. Opposing Force Dicers, which wait for the first Nether visit, come later as a result.
- dimension-locks: creative and spectator players are never blocked from a locked dimension (the Stellar Hollow and the Nether).
- structure-limits: the eight Foolish boss structures (Scarlant Colony, Plateau Garden, Sacilite Palace, Archaic Library, Thunder Tower, Ashen Temple, Kappa Kolosseum, Abandoned Bunker) no longer generate in the overworld, only in the Stellar Hollow; `/locate` and the Explorer's Compass find them only there. Applies to newly generated chunks; ones already in your world stay.
- ftb-quests: quests say how many bosses each stage needs ("1 of 9", "1 of 2", "2 of 2"); the Soul Furnace and Warped Mushlin King are marked optional; a new optional Leivekilth quest follows Astralis in Act IV. The eight Starforge quests in Act III also accept the region's boss weapons and charm, not only the Stellar Stone.
- boss-progression: Volitans ambushes also need 1 of the 9 Act I Luminous beasts beaten, and Ignathos ambushes also need Raevyx or Varasuchus, matching the quest book. Leivekilth ambushes unlock after Astralis (they needed the unreachable End Knight).
- kubejs: holding or using a Stellar Lighter before beating the Blot no longer cancels the action or gives Darkness and Inked; the Stellar Hollow's entry check (Ignathos) replaces it.
- ftb-quests: every boss quest in Acts I–IV and the epilogue completes for everyone who damaged the boss (and their quest team), not only the killer's team. A boss you beat before its quest unlocks counts as soon as it does. Existing quest progress is kept.
- boss-credit: everyone who damages a boss gets credit when it dies, not only the killer: hits from your pets, tamed dragons, mounts and arrows count, and players who died or logged out mid-fight get it on their next login. This covers ambush unlocks, Luminous beast unlocks, the Stellar Hollow (Ignathos) and the Blot's advancement. A summoned beast nobody hurt still credits its summoner. A tamed boss gives no credit.
- dimension-locks: the Stellar Hollow only lets in players who have beaten an Ignathos (`avaloria:beat_ignathos`); others get a message naming Ignathos and stay put. Leaving the Hollow always works. Players already in Act III must fight an Ignathos again to re-enter.
- ftb-quests: the Blot quest moved from Act II to Act I, right after the Ink Titan: the Ink Arena is one fight, ending with the Blot. It completes for everyone who earns the Blot's advancement. The Ink Membrane quest now follows the Blot, and the Act III Stellar Hollow quests follow Ignathos instead.
- boss-progression: Guzzler ambushes need the Blot beaten (`theinkarena:blot_defeated`) instead of the Ink Titan. Players who only beat the Ink Titan must beat the Blot first.
- scrapping: scrapping armor now gives an Equipment Scrap bundle whose tooltip lists exactly what you get back: up to three quarters of each material the armor cost, less the more damaged it is. It opens by itself in your inventory. Each material returned costs the hammer one use (32 per hammer); a hammer that runs out still gives the full return, then breaks. The Meteordrive hammer shows "Scrap uses left" in place of "Never breaks". JEI lists each armor piece's scrapping recipe. Unopened old scrap boxes disappear.
- scrapping: anvils can repair armor and tools with leather, planks, cobblestone, iron, gold, diamonds and netherite again.
- boss-progression: rare Luminous beasts (Cherry Tree Ent, Arid Yeti, The Scarecrow and the other beast pit summons) no longer spawn naturally; the beast pit summons them. Their spawn eggs and `/summon` now always work. Boss spawn rules moved from KubeJS into the core mod.
- packfinder: new mod `packfinder` 1.4.0 (`mods/packfinder-1.4.0.jar`) loads the resource packs from `resourcepacks/` and the datapacks from `datapacks/`, replacing Paxi's `config/paxi/` folders. Pack priority is unchanged, except that `avaloria_compat` now loads on top.
- resource-packs: the newer CurseForge versions now load: Bibliophilia 1.17, Fantasy Ores++ v8, Fresh Animations 1.11.2, an updated Crimson Gui, newer Immersive Interfaces add-ons and Eating Animations More Compat. Immersive Interfaces itself stays at 0.8.2, because 0.8.3 crashes on macOS.
- resource-packs: the Grimdark enchantment glint is VoidPurple instead of ShockGold.
- core: new core mod `avaloria` (`mods/avaloria-1.0.0.jar`). It only logs on load and hosts the dev command listener; no gameplay change.

### Removed:

- structure-limits: Ignivorus and Varasuchus roosts no longer generate anywhere (they were always empty). The Varasuchus ambush and the Ignivorus ritual still summon their dragons. Roosts already in your world stay.
- scrapping: armorer villagers are gone. Villagers no longer take blast furnaces as a job site, and any existing armorer (in your world, in a structure, or cured from a zombie) becomes unemployed and loses its trades.
- packfinder: Paxi (`Paxi-1.20-Forge-4.0.jar`) is no longer part of the pack; packfinder loads all datapacks and resource packs. YUNG's API stays (YUNG's Bridges needs it).
