package io.github.soldierdonkey2.avaloria.scrapping;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraft.ChatFormatting;

/**
 * Server side: recomputes (and logs) the scrapping costs on start and after /reload, and tells
 * operators about armor that has several recipes and so can't be scrapped.
 */
final class ScrapWarnings {
    private ScrapWarnings() {}

    /** Armor item ID → recipe count, from the last recompute. */
    private static volatile Map<String, Integer> ambiguous = Map.of();

    static void onServerStarted(ServerStartedEvent event) {
        recompute(event.getServer());
    }

    static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) { // null = /reload, sent to everyone
            recompute(event.getPlayerList().getServer());
        }
    }

    static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            tell(player);
        }
    }

    private static void recompute(MinecraftServer server) {
        Map<String, Integer> found = new LinkedHashMap<>();
        for (var recipe : server.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (recipe instanceof ScrappingRecipe scrapping) {
                scrapping.recompute(server.getRecipeManager(), server.registryAccess()).ambiguous()
                        .forEach((item, ids) -> found.put(BuiltInRegistries.ITEM.getKey(item).toString(), ids.size()));
            }
        }
        ambiguous = Map.copyOf(found);
        server.getPlayerList().getPlayers().forEach(ScrapWarnings::tell);
    }

    private static void tell(ServerPlayer player) {
        Map<String, Integer> items = ambiguous;
        if (items.isEmpty() || !player.hasPermissions(2)) {
            return;
        }
        String list = items.entrySet().stream().map(e -> e.getKey() + " (" + e.getValue() + ")")
                .collect(Collectors.joining(", "));
        player.sendSystemMessage(Component.translatable("chat.avaloria.scrapping.ambiguous", items.size(), list)
                .withStyle(ChatFormatting.YELLOW));
    }
}
