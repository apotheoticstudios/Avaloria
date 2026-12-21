package io.github.soldierdonkey2.avaloria.compat.jei;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.saksolm.monsterexpansion.block.ModBlocks;
import net.saksolm.monsterexpansion.recipe.jei.FoundryJeiPlugin;
import net.saksolm.monsterexpansion.screen.FoundryMenu;

/**
 * JEI "+" button and catalyst for Monster Expansion's 5x5 Foundry ({@code monsterexpansion:foundry}).
 * Monster Expansion's own plugin registers the category and recipes but neither of these.
 * Loaded only when {@code monsterexpansion} is present (see {@link AvaloriaJeiPlugin}).
 */
final class FoundryTransfer implements JeiModule {
    // FoundryMenu slots: 0-24 the grid (row-major, same order as the JEI category), 25 the result,
    // 26-61 the player inventory (27 main, then 9 hotbar).
    private static final int GRID_START = 0;
    private static final int GRID_SIZE = 25;
    private static final int INVENTORY_START = 26;
    private static final int INVENTORY_SIZE = 36;

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(FoundryMenu.class, ModBlocks.FOUNDRY_MENU.get(),
                FoundryJeiPlugin.FOUNDRY_TYPE, GRID_START, GRID_SIZE, INVENTORY_START, INVENTORY_SIZE);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ModBlocks.FOUNDRY.get(), FoundryJeiPlugin.FOUNDRY_TYPE);
    }
}
