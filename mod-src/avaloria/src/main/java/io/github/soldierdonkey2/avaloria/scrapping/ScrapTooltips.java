package io.github.soldierdonkey2.avaloria.scrapping;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/**
 * "Scrap uses left: N/M" on a scrapping hammer that can't take damage (today the STELLAR tier's
 * {@code foolish:meteordrive_hammer}); its uses are counted in NBT instead of durability.
 * The line replaces the hammer's own "Never breaks" line (a hardcoded literal in Foolish's
 * {@code MeteordriveItem#appendHoverText}, so no lang key to override), since scrapping uses it up.
 */
final class ScrapTooltips {
    /** Plain text of the line the hammer's own tooltip adds; replaced by the uses line. */
    private static final String NEVER_BREAKS = "Never breaks";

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
                    Component line = Component.translatable("tooltip.avaloria.scrap_uses_left",
                            Math.max(0, uses - used), uses).withStyle(ChatFormatting.GRAY);
                    var tooltip = event.getToolTip();
                    for (int i = 0; i < tooltip.size(); i++) {
                        if (NEVER_BREAKS.equals(ChatFormatting.stripFormatting(tooltip.get(i).getString()))) {
                            tooltip.set(i, line);
                            return;
                        }
                    }
                    tooltip.add(line);
                    return;
                }
            }
        }
    }
}
