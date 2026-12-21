package io.github.soldierdonkey2.avaloria.scrapping;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.soldierdonkey2.avaloria.Avaloria;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.server.ServerLifecycleHooks;

/**
 * {@code avaloria:scrapping}: armor plus its tier's hammer in a crafting grid gives an
 * {@code avaloria:scrap_bundle} holding part of the armor's material cost. All tuning comes from the
 * recipe JSON (datapacks/avaloria_core/data/avaloria/recipes/scrapping.json) and syncs to clients
 * with the recipe. See docs/features/scrapping.md.
 */
public class ScrappingRecipe extends CustomRecipe {
    /** Hammer wear below one durability point, carried to the next scrap (damageable hammers). */
    static final String WEAR_TAG = "avaloria:scrap_wear";
    /** Uses spent, for hammers that can't take damage. */
    static final String USES_TAG = "avaloria:scrap_uses";

    /** One tier: the armor in {@code items} is scrapped with {@code hammer}. hammerUses 0 = default. */
    public record Tier(TagKey<Item> items, Item hammer, int hammerUses) {}

    private final double rate;
    private final int hammerUses;
    private final Map<TagKey<Item>, Item> tagFallbacks;
    private final List<Tier> tiers;
    private volatile ScrapCosts costs;

    public ScrappingRecipe(ResourceLocation id, double rate, int hammerUses, Map<TagKey<Item>, Item> tagFallbacks,
            List<Tier> tiers) {
        super(id, CraftingBookCategory.EQUIPMENT);
        this.rate = rate;
        this.hammerUses = hammerUses;
        this.tagFallbacks = Collections.unmodifiableMap(tagFallbacks);
        this.tiers = List.copyOf(tiers);
    }

    public double rate() {
        return rate;
    }

    public Map<TagKey<Item>, Item> tagFallbacks() {
        return tagFallbacks;
    }

    public List<Tier> tiers() {
        return tiers;
    }

    public Tier tierOf(ItemStack stack) {
        for (Tier tier : tiers) {
            if (stack.is(tier.items())) {
                return tier;
            }
        }
        return null;
    }

    public int usesOf(Tier tier) {
        return tier.hammerUses() > 0 ? tier.hammerUses() : hammerUses;
    }

    /** Material costs, computed on first use from the given recipes (the ones this recipe was loaded with). */
    public ScrapCosts costs(RecipeManager recipes, RegistryAccess access, boolean log) {
        ScrapCosts c = costs;
        if (c == null) {
            c = ScrapCosts.compute(this, recipes, access, log);
            costs = c;
        }
        return c;
    }

    /** Recomputes and logs the costs (server: on start and after /reload). */
    public ScrapCosts recompute(RecipeManager recipes, RegistryAccess access) {
        ScrapCosts c = ScrapCosts.compute(this, recipes, access, true);
        costs = c;
        return c;
    }

    private ScrapCosts cachedCosts(RegistryAccess access) {
        ScrapCosts c = costs;
        if (c == null) {
            var server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) {
                return ScrapCosts.EMPTY;
            }
            c = costs(server.getRecipeManager(), access, true);
        }
        return c;
    }

    /** Rounds to the nearest whole number, exact halves down. */
    static int roundHalfDown(double x) {
        return (int) Math.ceil(x - 0.5 - 1e-9);
    }

    /** What scrapping {@code armor} returns now: each material's cost × durability left × rate. */
    public List<ItemStack> returnFor(ItemStack armor, ScrapCosts costs) {
        List<ItemStack> materials = costs.costs().get(armor.getItem());
        if (materials == null) {
            return List.of();
        }
        double left = 1.0;
        if (armor.isDamageableItem()) {
            int max = armor.getMaxDamage();
            left = (double) (max - armor.getDamageValue()) / max;
        }
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack material : materials) {
            int cost = material.getCount();
            int back = Math.min(cost, roundHalfDown(cost * left * rate));
            if (back > 0) {
                out.add(material.copyWithCount(back));
            }
        }
        return out;
    }

    private record Pair(int armorSlot, int hammerSlot, Tier tier) {}

    private Pair find(CraftingContainer inv) {
        int a = -1;
        int b = -1;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (!inv.getItem(i).isEmpty()) {
                if (a < 0) {
                    a = i;
                } else if (b < 0) {
                    b = i;
                } else {
                    return null;
                }
            }
        }
        if (b < 0) {
            return null;
        }
        Tier tier = tierOf(inv.getItem(a));
        if (tier != null && inv.getItem(b).is(tier.hammer())) {
            return new Pair(a, b, tier);
        }
        tier = tierOf(inv.getItem(b));
        if (tier != null && inv.getItem(a).is(tier.hammer())) {
            return new Pair(b, a, tier);
        }
        return null;
    }

    @Override
    public boolean matches(CraftingContainer inv, Level level) {
        Pair pair = find(inv);
        if (pair == null) {
            return false;
        }
        ScrapCosts c = costs(level.getRecipeManager(), level.registryAccess(), !level.isClientSide());
        return !returnFor(inv.getItem(pair.armorSlot()), c).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer inv, RegistryAccess access) {
        Pair pair = find(inv);
        if (pair == null) {
            return ItemStack.EMPTY;
        }
        ItemStack armor = inv.getItem(pair.armorSlot());
        List<ItemStack> back = returnFor(armor, cachedCosts(access));
        return back.isEmpty() ? ItemStack.EMPTY : ScrapBundleItem.create(armor, back);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer inv) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(inv.getContainerSize(), ItemStack.EMPTY);
        Pair pair = find(inv);
        if (pair == null) {
            return remaining;
        }
        RegistryAccess access = RegistryAccess.EMPTY;
        int returned = 0;
        for (ItemStack s : returnFor(inv.getItem(pair.armorSlot()), cachedCosts(access))) {
            returned += s.getCount();
        }
        ItemStack hammer = wear(inv.getItem(pair.hammerSlot()), returned, usesOf(pair.tier()));
        if (hammer.isEmpty()) {
            Player player = ForgeHooks.getCraftingPlayer();
            if (player != null && !player.level().isClientSide()) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS,
                        0.8F, 0.9F);
            }
        }
        remaining.set(pair.hammerSlot(), hammer);
        return remaining;
    }

    /**
     * The hammer after {@code n} uses out of {@code uses}, or EMPTY if that breaks it. A damageable
     * hammer takes {@code n × max durability / uses} damage, the fraction kept in {@link #WEAR_TAG};
     * Unbreaking does not apply. Other hammers count uses in {@link #USES_TAG}.
     */
    static ItemStack wear(ItemStack hammer, int n, int uses) {
        ItemStack out = hammer.copyWithCount(1);
        var tag = out.getOrCreateTag();
        if (out.isDamageableItem()) {
            int max = out.getMaxDamage();
            double wear = (double) n * max / uses + tag.getDouble(WEAR_TAG);
            int whole = (int) Math.floor(wear + 1e-9);
            int damage = out.getDamageValue() + whole;
            if (damage >= max) {
                return ItemStack.EMPTY;
            }
            out.setDamageValue(damage);
            double fraction = wear - whole;
            if (fraction > 1e-9) {
                out.getOrCreateTag().putDouble(WEAR_TAG, fraction);
            } else {
                out.getOrCreateTag().remove(WEAR_TAG);
            }
        } else {
            int used = tag.getInt(USES_TAG) + n;
            if (used >= uses) {
                return ItemStack.EMPTY;
            }
            tag.putInt(USES_TAG, used);
        }
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Scrapping.SCRAPPING_SERIALIZER.get();
    }

    public static class Serializer implements RecipeSerializer<ScrappingRecipe> {
        private static Item item(ResourceLocation recipe, String id) {
            ResourceLocation rl = new ResourceLocation(id);
            if (!BuiltInRegistries.ITEM.containsKey(rl)) {
                Avaloria.LOGGER.warn("[Scrapping] {}: unknown item {}, entry ignored", recipe, id);
                return null;
            }
            return BuiltInRegistries.ITEM.get(rl);
        }

        @Override
        public ScrappingRecipe fromJson(ResourceLocation id, JsonObject json) {
            double rate = GsonHelper.getAsDouble(json, "rate");
            int uses = GsonHelper.getAsInt(json, "hammer_uses");
            Map<TagKey<Item>, Item> fallbacks = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> e : GsonHelper.getAsJsonObject(json, "tag_fallbacks", new JsonObject())
                    .entrySet()) {
                Item fallback = item(id, GsonHelper.convertToString(e.getValue(), e.getKey()));
                if (fallback != null) {
                    fallbacks.put(TagKey.create(Registries.ITEM, new ResourceLocation(e.getKey())), fallback);
                }
            }
            List<Tier> tiers = new ArrayList<>();
            for (JsonElement el : GsonHelper.getAsJsonArray(json, "tiers")) {
                JsonObject t = GsonHelper.convertToJsonObject(el, "tier");
                Item hammer = item(id, GsonHelper.getAsString(t, "hammer"));
                if (hammer != null) {
                    tiers.add(new Tier(TagKey.create(Registries.ITEM, new ResourceLocation(GsonHelper.getAsString(t, "items"))),
                            hammer, GsonHelper.getAsInt(t, "hammer_uses", 0)));
                }
            }
            if (rate <= 0 || uses <= 0) {
                throw new IllegalArgumentException("rate and hammer_uses must be positive");
            }
            return new ScrappingRecipe(id, rate, uses, fallbacks, tiers);
        }

        @Override
        public ScrappingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            double rate = buf.readDouble();
            int uses = buf.readVarInt();
            Map<TagKey<Item>, Item> fallbacks = new LinkedHashMap<>();
            int n = buf.readVarInt();
            for (int i = 0; i < n; i++) {
                fallbacks.put(TagKey.create(Registries.ITEM, buf.readResourceLocation()),
                        BuiltInRegistries.ITEM.get(buf.readResourceLocation()));
            }
            List<Tier> tiers = new ArrayList<>();
            n = buf.readVarInt();
            for (int i = 0; i < n; i++) {
                tiers.add(new Tier(TagKey.create(Registries.ITEM, buf.readResourceLocation()),
                        BuiltInRegistries.ITEM.get(buf.readResourceLocation()), buf.readVarInt()));
            }
            return new ScrappingRecipe(id, rate, uses, fallbacks, tiers);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, ScrappingRecipe recipe) {
            buf.writeDouble(recipe.rate);
            buf.writeVarInt(recipe.hammerUses);
            buf.writeVarInt(recipe.tagFallbacks.size());
            recipe.tagFallbacks.forEach((tag, fallback) -> {
                buf.writeResourceLocation(tag.location());
                buf.writeResourceLocation(BuiltInRegistries.ITEM.getKey(fallback));
            });
            buf.writeVarInt(recipe.tiers.size());
            for (Tier tier : recipe.tiers) {
                buf.writeResourceLocation(tier.items().location());
                buf.writeResourceLocation(BuiltInRegistries.ITEM.getKey(tier.hammer()));
                buf.writeVarInt(tier.hammerUses());
            }
        }
    }
}
