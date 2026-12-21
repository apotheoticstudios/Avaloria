package io.github.soldierdonkey2.avaloria.compat.jei;

import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;

/**
 * One feature's part of {@link AvaloriaJeiPlugin}. Override only the hooks the feature needs; the
 * plugin calls them in the order JEI calls its own plugin hooks.
 */
public interface JeiModule {
    default void registerCategories(IRecipeCategoryRegistration registration) {}

    default void registerRecipes(IRecipeRegistration registration) {}

    default void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {}

    default void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {}

    default void registerGuiHandlers(IGuiHandlerRegistration registration) {}
}
