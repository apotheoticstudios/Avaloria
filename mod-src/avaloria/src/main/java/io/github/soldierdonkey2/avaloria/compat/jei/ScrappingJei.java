package io.github.soldierdonkey2.avaloria.compat.jei;

import io.github.soldierdonkey2.avaloria.Avaloria;
import io.github.soldierdonkey2.avaloria.scrapping.ScrapBundleItem;
import io.github.soldierdonkey2.avaloria.scrapping.ScrapCosts;
import io.github.soldierdonkey2.avaloria.scrapping.ScrappingRecipe;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * Shows scrapping in JEI's crafting category: one display-only shapeless recipe per scrappable
 * item ({@code avaloria:jei/scrapping/<ns>/<path>}), armor + hammer → the bundle it gives at full
 * durability. See docs/features/scrapping.md.
 */
final class ScrappingJei implements JeiModule {
    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        var recipes = level.getRecipeManager();
        List<CraftingRecipe> shown = new ArrayList<>();
        for (CraftingRecipe recipe : recipes.getAllRecipesFor(RecipeType.CRAFTING)) {
            if (!(recipe instanceof ScrappingRecipe scrapping)) {
                continue;
            }
            ScrapCosts costs = scrapping.costs(recipes, level.registryAccess(), false);
            for (var item : costs.costs().keySet()) {
                ItemStack armor = new ItemStack(item);
                ScrappingRecipe.Tier tier = scrapping.tierOf(armor);
                List<ItemStack> back = scrapping.returnFor(armor, costs);
                if (tier == null || back.isEmpty()) {
                    continue;
                }
                ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
                shown.add(new ShapelessRecipe(
                        new ResourceLocation(Avaloria.MOD_ID, "jei/scrapping/" + key.getNamespace() + "/" + key.getPath()),
                        "avaloria.scrapping", CraftingBookCategory.EQUIPMENT, ScrapBundleItem.create(armor, back),
                        NonNullList.of(Ingredient.EMPTY, Ingredient.of(item), Ingredient.of(tier.hammer()))));
            }
        }
        registration.addRecipes(RecipeTypes.CRAFTING, shown);
        Avaloria.LOGGER.info("[Scrapping] JEI: {} scrapping recipes", shown.size());
    }
}
