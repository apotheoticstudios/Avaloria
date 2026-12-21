# jei-compat

The core mod's JEI plugin (`avaloria:jei`) and its feature modules. The first module adds JEI's recipe transfer ("+") button and the Foundry catalyst to Monster Expansion's 5x5 Foundry (`monsterexpansion:foundry`).

## Files

- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/compat/jei/AvaloriaJeiPlugin.java`: the `@JeiPlugin` (`avaloria:jei`). Holds the module list and passes each JEI hook on to the loaded modules.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/compat/jei/JeiModule.java`: interface for one feature's JEI part, with no-op defaults for each hook.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/compat/jei/FoundryTransfer.java`: Foundry transfer handler and catalyst. The only class that touches Monster Expansion.
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/compat/jei/ScrappingJei.java`: scrapping recipes in the crafting category, needs no other mod; see [scrapping](scrapping.md#scrapping).
- `mod-src/avaloria/src/main/java/io/github/soldierdonkey2/avaloria/compat/jei/PotionInfoJei.java`: JEI information pages on the pack's crafted potions and ferment items, needs no other mod; see [potions](potions.md#jei-information-pages).
- `mod-src/avaloria/build.gradle`, `mod-src/avaloria/gradle.properties`: `compileOnly` JEI API (`mezz.jei:jei-1.20.1-common-api` and `-forge-api`, `jei_version`, from `https://maven.blamejared.com`) and Monster Expansion (`blank:monsterexpansion-1.20.1:v0.7.6` from a `flatDir` on `../../mods`, through `fg.deobf` because the jar is SRG-named).
- `mod-src/avaloria/src/main/resources/META-INF/mods.toml`: optional (`mandatory=false`) dependencies on `jei` and `monsterexpansion`.
- `mods/avaloria-1.0.0.jar`: built jar.

## How it works

JEI finds `AvaloriaJeiPlugin` by its `@JeiPlugin` annotation, so it only loads when JEI is installed, and only on the client. Its constructor walks `MODULES`: each entry names the mod it needs (or `null`) and a factory. A module is created only when `ModList.get().isLoaded(<mod>)`, so a module class that references another mod's classes never loads without that mod. The constructor logs `avaloria:jei: <n> module(s): [...]`. Each JEI hook (`registerCategories`, `registerRecipes`, `registerRecipeCatalysts`, `registerRecipeTransferHandlers`, `registerGuiHandlers`) is forwarded to every loaded module.

To add a module: write a class in `compat/jei/` that implements `JeiModule`, and add a `ModuleEntry` for it in `AvaloriaJeiPlugin.MODULES` (use a lambda factory, not a method reference, if the class touches an optional mod).

### Foundry module (`FoundryTransfer`, needs `monsterexpansion`)

Monster Expansion's own plugin (`monsterexpansion:jei_plugin`) registers the `monsterexpansion:foundry` category, its recipes and a click area on `FoundryScreen`, but no transfer handler and no catalyst. `FoundryTransfer` adds:

- a basic transfer handler: `FoundryMenu`, menu type `ModBlocks.FOUNDRY_MENU` (`monsterexpansion:foundry_menu`), JEI recipe type `FoundryJeiPlugin.FOUNDRY_TYPE`, recipe slots 0–24, inventory slots 26–61. `FoundryMenu` adds the 25 grid slots row-major (the same order as the JEI category's slots, which are padded to 25 with empty ingredients), then the result slot (25), then the 27 main inventory and 9 hotbar slots. JEI moves the items server-side, which needs JEI on the server (it is in the pack).
- the Foundry block (`monsterexpansion:foundry`) as the category's catalyst, so "Show uses" on the Foundry lists its recipes.

This covers stock Foundry recipes and the KubeJS ones (`avaloria:from_foundry_*`), since both are `monsterexpansion:foundry` recipes.

### Scrapping module (`ScrappingJei`, no mod needed)

Adds one display-only shapeless recipe per scrappable armor piece to `RecipeTypes.CRAFTING`. Details in [scrapping](scrapping.md#scrapping).

### Potion info module (`PotionInfoJei`, no mod needed)

Adds JEI information pages (`addItemStackInfo`) to the exact raw and fermented potion stacks the potion recipes produce, and to the ferment items. Details in [potions](potions.md#jei-information-pages).

## Config / tunables

None.

## Changes

- 2026-12-20: Added the `PotionInfoJei` module ([potions](potions.md)). Headless: `avaloria:jei: 3 module(s): [FoundryTransfer, ScrappingJei, PotionInfoJei]`, `[Potions] JEI: info pages on 576 potion stacks`.
- 2026-12-20: Created the plugin and the Foundry module ([todo](../todo/jei-compat-foundry-transfer.md)). `./gradlew build` (JDK 17) passed. Headless test with `./run-pack.sh --headless --world "New World"`: pass, joined after 128 s; log has `avaloria:jei: 1 module(s): [FoundryTransfer]` and `Starting JEI took 1.218 seconds`, no errors from `avaloria`, JEI or the plugin; 764 ERROR lines, the same as before the change. The "+" button itself was not clicked (needs a running client).

- 2026-12-20: Added the scrapping module ([scrapping](scrapping.md)); the log now reads `avaloria:jei: 2 module(s): [FoundryTransfer, ScrappingJei]`.
- 2026-12-21: In-game test passed (checked by the user): JEI's "+" and shift-"+" fill the Monster Expansion Foundry, and the scrapping and potion pages show. Closed the todo `docs/todo/jei-compat-foundry-transfer.md`.

## Gotchas

- Monster Expansion classes (`net.saksolm.monsterexpansion.*`) may only be referenced from a module created behind `ModList.isLoaded("monsterexpansion")`. The plugin class itself must stay free of them.
- The slot numbers in `FoundryTransfer` come from `FoundryMenu`'s constructor in Monster Expansion 0.7.6. Recheck them when the mod updates.
- `fg.deobf` of the Monster Expansion jar needs the exact file name in `mods/`: bump `monsterexpansion_version` in `gradle.properties` when the CurseForge app updates the mod, or the build fails to resolve it.
