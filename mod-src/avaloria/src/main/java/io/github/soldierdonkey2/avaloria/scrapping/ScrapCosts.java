package io.github.soldierdonkey2.avaloria.scrapping;

import io.github.soldierdonkey2.avaloria.Avaloria;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Material costs of the scrappable armor, read from the loaded crafting and
 * {@code monsterexpansion:foundry} recipes (found by registry ID, so no compile dependency).
 *
 * @param costs     armor item → one stack per material, count = how many the recipe uses
 * @param ambiguous armor item → its recipe IDs, for items with more than one recipe (not scrappable)
 */
public record ScrapCosts(Map<Item, List<ItemStack>> costs, Map<Item, List<ResourceLocation>> ambiguous) {
    static final ScrapCosts EMPTY = new ScrapCosts(Map.of(), Map.of());
    private static final ResourceLocation FOUNDRY = new ResourceLocation("monsterexpansion", "foundry");

    static ScrapCosts compute(ScrappingRecipe config, RecipeManager recipes, RegistryAccess access, boolean log) {
        // Scrappable items, in tier order.
        Map<Item, ScrappingRecipe.Tier> scrappable = new LinkedHashMap<>();
        for (ScrappingRecipe.Tier tier : config.tiers()) {
            for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tier.items())) {
                ScrappingRecipe.Tier old = scrappable.putIfAbsent(holder.value(), tier);
                if (old != null && old != tier && log) {
                    Avaloria.LOGGER.warn("[Scrapping] {} is in {} and {}; using {}", key(holder.value()),
                            old.items().location(), tier.items().location(), old.items().location());
                }
            }
        }

        RecipeType<?> foundry = BuiltInRegistries.RECIPE_TYPE.get(FOUNDRY);
        Map<Item, List<Recipe<?>>> byResult = new LinkedHashMap<>();
        for (Recipe<?> recipe : recipes.getRecipes()) {
            if (recipe.getType() != RecipeType.CRAFTING && (foundry == null || recipe.getType() != foundry)) {
                continue;
            }
            if (recipe.isSpecial()) {
                continue;
            }
            ItemStack result;
            try {
                result = recipe.getResultItem(access);
            } catch (RuntimeException e) {
                continue;
            }
            if (!result.isEmpty() && scrappable.containsKey(result.getItem())) {
                byResult.computeIfAbsent(result.getItem(), k -> new ArrayList<>()).add(recipe);
            }
        }

        Map<Item, List<ItemStack>> costs = new LinkedHashMap<>();
        Map<Item, List<ResourceLocation>> ambiguous = new LinkedHashMap<>();
        int noRecipe = 0;
        int skipped = 0;
        for (Item item : scrappable.keySet()) {
            List<Recipe<?>> found = byResult.get(item);
            if (found == null) {
                noRecipe++;
                if (log) {
                    Avaloria.LOGGER.warn("[Scrapping] {} has no crafting or foundry recipe; not scrappable", key(item));
                }
                continue;
            }
            if (found.size() > 1) {
                List<ResourceLocation> ids = found.stream().map(Recipe::getId).toList();
                ambiguous.put(item, ids);
                if (log) {
                    Avaloria.LOGGER.warn("[Scrapping] {} has {} recipes {}; not scrappable", key(item), ids.size(), ids);
                }
                continue;
            }
            Recipe<?> recipe = found.get(0);
            int made = recipe.getResultItem(access).getCount();
            if (made != 1) {
                skipped++;
                if (log) {
                    Avaloria.LOGGER.warn("[Scrapping] {}: recipe {} makes {}; not scrappable", key(item), recipe.getId(), made);
                }
                continue;
            }
            Map<Item, ItemStack> materials = new LinkedHashMap<>();
            String problem = null;
            for (Ingredient ingredient : recipe.getIngredients()) {
                if (ingredient.isEmpty()) {
                    continue; // shaped and foundry recipes pad their grid with EMPTY
                }
                ItemStack material = material(ingredient, config);
                if (material == null) {
                    problem = Arrays.stream(ingredient.getItems()).map(s -> key(s.getItem()).toString()).toList().toString();
                    break;
                }
                materials.merge(material.getItem(), material,
                        (a, b) -> a.copyWithCount(a.getCount() + 1));
            }
            if (problem != null || materials.isEmpty()) {
                skipped++;
                if (log) {
                    Avaloria.LOGGER.warn("[Scrapping] {}: recipe {} has an ingredient with no single item or tag fallback {}; not scrappable",
                            key(item), recipe.getId(), problem);
                }
                continue;
            }
            costs.put(item, List.copyOf(materials.values()));
        }

        ScrapCosts result = new ScrapCosts(Map.copyOf(costs), Map.copyOf(ambiguous));
        if (log) {
            int breakEven = 0;
            for (var entry : costs.entrySet()) {
                int cost = entry.getValue().stream().mapToInt(ItemStack::getCount).sum();
                int back = config.returnFor(new ItemStack(entry.getKey()), result).stream().mapToInt(ItemStack::getCount).sum();
                if (back >= cost) {
                    breakEven++;
                    Avaloria.LOGGER.warn("[Scrapping] break-even: {} returns {} of {} materials at full durability",
                            key(entry.getKey()), back, cost);
                }
            }
            Avaloria.LOGGER.info("[Scrapping] {}: material costs for {} of {} scrappable items ({} with several recipes, "
                            + "{} without a recipe, {} skipped, {} at or above break-even)",
                    config.getId(), costs.size(), scrappable.size(), ambiguous.size(), noRecipe, skipped, breakEven);
        }
        return result;
    }

    /**
     * The item one ingredient stands for: its only item, or the tag fallback whose tag holds all of
     * its items (works on clients too, where synced ingredients are item lists, not tags).
     */
    private static ItemStack material(Ingredient ingredient, ScrappingRecipe config) {
        ItemStack[] items = ingredient.getItems();
        if (items.length == 0) {
            return null;
        }
        if (Arrays.stream(items).allMatch(s -> s.getItem() == items[0].getItem())) {
            return items[0].copyWithCount(1);
        }
        for (Map.Entry<TagKey<Item>, Item> fallback : config.tagFallbacks().entrySet()) {
            TagKey<Item> tag = fallback.getKey();
            if (Arrays.stream(items).allMatch(s -> s.is(tag))) {
                return new ItemStack(fallback.getValue());
            }
        }
        return null;
    }

    private static ResourceLocation key(Item item) {
        return BuiltInRegistries.ITEM.getKey(item);
    }
}
