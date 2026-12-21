package io.github.soldierdonkey2.avaloria.villagerqol;

import io.github.soldierdonkey2.avaloria.Avaloria;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Villager QoL: picking villagers up as {@code avaloria:villager} and setting them down again, and
 * zombie villagers that don't despawn. Trade rerolling comes from the Trade Cycling mod.
 * See docs/features/villager-qol.md.
 */
public final class VillagerQol {
    private VillagerQol() {}

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Avaloria.MOD_ID);

    public static final RegistryObject<Item> VILLAGER =
            ITEMS.register("villager", () -> new VillagerItem(new Item.Properties().stacksTo(1).fireResistant()));

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);

        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener(VillagerPickup::onEntityInteract);
        bus.addListener(ZombieVillagerPersistence::onConvert);
        bus.addListener(ZombieVillagerPersistence::onJoinLevel);
        bus.addListener(ZombieVillagerPersistence::onAllowDespawn);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            // Client only: item colours are a client registry.
            modBus.addListener(VillagerQolClient::onRegisterItemColors);
        }
    }
}
