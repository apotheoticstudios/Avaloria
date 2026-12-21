package io.github.soldierdonkey2.avaloria.scrapping;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/**
 * "Scrap uses left: N/M" on a scrapping hammer that can't take damage (today the STELLAR tier's
 * {@code foolish:meteordrive_hammer}); its uses are counted in NBT instead of durability.
 */
final class ScrapTooltips {
    private ScrapTooltips() {}

    static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || stack.isDamageableItem() || event.getEntity() == null) {
            return;
        }
        var recipes = event.getEntity().level().getRecipeManager();
        for (var recipe : recipes.getAllRecipesFor(RecipeType.CRAFTING)) {
            if (!(recipe instanceof ScrappingRecipe scrapping)) {
                continue;
            }
            for (ScrappingRecipe.Tier tier : scrapping.tiers()) {
                if (stack.is(tier.hammer())) {
                    int uses = scrapping.usesOf(tier);
                    int used = stack.getTag() == null ? 0 : stack.getTag().getInt(ScrappingRecipe.USES_TAG);
                    event.getToolTip().add(Component.translatable("tooltip.avaloria.scrap_uses_left",
                            Math.max(0, uses - used), uses).withStyle(ChatFormatting.GRAY));
                    return;
                }
            }
        }
    }
}
