package io.github.soldierdonkey2.avaloria.scrapping;

import io.github.soldierdonkey2.avaloria.Avaloria;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Scrapping: the {@code avaloria:scrapping} recipe and {@code avaloria:scrap_bundle} item, and the
 * armorer removal that keeps traded armor from being scrapped. See docs/features/scrapping.md.
 */
public final class Scrapping {
    private Scrapping() {}

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Avaloria.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Avaloria.MOD_ID);

    public static final RegistryObject<Item> SCRAP_BUNDLE =
            ITEMS.register("scrap_bundle", () -> new ScrapBundleItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<RecipeSerializer<ScrappingRecipe>> SCRAPPING_SERIALIZER =
            SERIALIZERS.register("scrapping", ScrappingRecipe.Serializer::new);

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        SERIALIZERS.register(modBus);

        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener(ArmorerRemoval::onJoinLevel);
        bus.addListener(ScrapWarnings::onServerStarted);
        bus.addListener(ScrapWarnings::onDatapackSync);
        bus.addListener(ScrapWarnings::onPlayerLoggedIn);
        bus.addListener(ScrapTooltips::onItemTooltip);
    }
}
