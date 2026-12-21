package io.github.soldierdonkey2.avaloria.compat.jei;

import io.github.soldierdonkey2.avaloria.Avaloria;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * JEI information pages for the pack's crafted potions (kubejs/server_scripts/potions.js): raw,
 * upgrade, splash, lingering and ferment. JEI keys potions by their effect list, so the pages attach
 * to the exact recipe outputs read from the client recipe manager; the ferment page also attaches to
 * {@code #avaloria:potion_ferments}. See docs/features/potions.md.
 */
final class PotionInfoJei implements JeiModule {
    private static final TagKey<Item> FERMENTS =
            ItemTags.create(new ResourceLocation(Avaloria.MOD_ID, "potion_ferments"));
    /** Set on every pack potion by potions.js. */
    private static final String MARKER = "CustomPotionEffectStrId";

    enum Page {
        RAW(3), UPGRADE(4), SPLASH(2), LINGERING(2), FERMENT(4);

        final int lines;

        Page(int lines) {
            this.lines = lines;
        }

        /** One component per paragraph: {@code jei.avaloria.potion.<page>.<n>}. */
        Component[] text() {
            Component[] out = new Component[lines];
            String base = "jei.avaloria.potion." + name().toLowerCase(Locale.ROOT) + ".";
            for (int i = 0; i < lines; i++) {
                out[i] = Component.translatable(base + (i + 1));
            }
            return out;
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        RecipeManager recipes = level.getRecipeManager();
        var access = level.registryAccess();

        List<ItemStack> seen = new ArrayList<>();
        Map<Page, List<ItemStack>> pages = new EnumMap<>(Page.class);
        for (RecipeType<?> type : List.of(RecipeType.CRAFTING, RecipeType.SMITHING,
                RecipeType.BLASTING, RecipeType.SMOKING)) {
            for (Recipe<?> recipe : allOf(recipes, type)) {
                ItemStack out = recipe.getResultItem(access);
                if (!isPackPotion(out) || containsSame(seen, out)) {
                    continue;
                }
                ItemStack one = out.copyWithCount(1);
                seen.add(one);
                for (Page page : pagesFor(one)) {
                    pages.computeIfAbsent(page, p -> new ArrayList<>()).add(one);
                }
            }
        }
        BuiltInRegistries.ITEM.getTagOrEmpty(FERMENTS).forEach(h ->
                pages.computeIfAbsent(Page.FERMENT, p -> new ArrayList<>()).add(new ItemStack(h.value())));

        pages.forEach((page, stacks) -> registration.addItemStackInfo(stacks, page.text()));
        Avaloria.LOGGER.info("[Potions] JEI: info pages on {} potion stacks ({})", seen.size(),
                pages.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue().size()).toList());
    }

    @SuppressWarnings("unchecked")
    private static <C extends Container, T extends Recipe<C>> List<T> allOf(RecipeManager recipes, RecipeType<?> type) {
        return recipes.getAllRecipesFor((RecipeType<T>) type);
    }

    static boolean isPackPotion(ItemStack s) {
        return (s.is(Items.POTION) || s.is(Items.SPLASH_POTION) || s.is(Items.LINGERING_POTION))
                && s.hasTag() && s.getTag().contains(MARKER);
    }

    /** Fermented: FERMENT only. Raw: Tier I drinkable → RAW; tier ≥ 2 → UPGRADE; splash → SPLASH; lingering → LINGERING. */
    static List<Page> pagesFor(ItemStack s) {
        CompoundTag tag = s.getTag();
        // getInt reads any numeric tag type (old potions hold IsFermenting as int or double).
        if (tag.getInt("IsFermenting") != 0) {
            return List.of(Page.FERMENT);
        }
        int tier = Math.max(1, tag.getInt("PotionTier"));
        List<Page> out = new ArrayList<>();
        if (s.is(Items.POTION) && tier == 1) {
            out.add(Page.RAW);
        }
        if (tier >= 2) {
            out.add(Page.UPGRADE);
        }
        if (s.is(Items.SPLASH_POTION)) {
            out.add(Page.SPLASH);
        }
        if (s.is(Items.LINGERING_POTION)) {
            out.add(Page.LINGERING);
        }
        return out;
    }

    static boolean containsSame(List<ItemStack> list, ItemStack s) {
        for (ItemStack o : list) {
            if (ItemStack.isSameItemSameTags(o, s)) {
                return true;
            }
        }
        return false;
    }
}
