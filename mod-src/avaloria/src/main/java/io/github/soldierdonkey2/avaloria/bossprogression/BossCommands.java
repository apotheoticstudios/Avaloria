package io.github.soldierdonkey2.avaloria.bossprogression;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;

/**
 * `/avaloria ambush <player> [now]`: forces an ambush check (testing).
 * `/checkbiometags current|id <biome>`: lists a biome's tags.
 */
public final class BossCommands {
    private BossCommands() {}

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("avaloria")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("ambush")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> ambush(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), false))
                                .then(Commands.literal("now")
                                        .executes(ctx -> ambush(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), true))))));
        registerCheckBiomeTags(dispatcher);
    }

    private static void registerCheckBiomeTags(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("checkbiometags")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("current").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayer();
                    if (player == null) return 0;
                    Holder<Biome> biome = player.level().getBiome(player.blockPosition());
                    dumpTags(player, biome, biome.unwrapKey().map(k -> k.location().toString()).orElse("unknown"));
                    return 1;
                }))
                .then(Commands.literal("id").then(Commands.argument("biome", ResourceLocationArgument.id())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggestResource(
                                ctx.getSource().registryAccess().registryOrThrow(Registries.BIOME).keySet(), builder))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayer();
                            if (player == null) return 0;
                            ResourceLocation id = ResourceLocationArgument.getId(ctx, "biome");
                            var biome = ctx.getSource().registryAccess().registryOrThrow(Registries.BIOME)
                                    .getHolder(ResourceKey.create(Registries.BIOME, id));
                            if (biome.isEmpty()) {
                                player.sendSystemMessage(Component.literal("§cCould not find biome registry for ID: " + id + "§r"));
                                return 0;
                            }
                            dumpTags(player, biome.get(), id.toString());
                            return 1;
                        }))));
    }

    private static void dumpTags(ServerPlayer player, Holder<Biome> biome, String name) {
        player.sendSystemMessage(Component.literal("§b--- Tags for Biome: [" + name + "] ---§r"));
        List<String> tags = biome.tags().map(tag -> "#" + tag.location()).toList();
        if (tags.isEmpty()) {
            player.sendSystemMessage(Component.literal("§7No tags found on this biome.§r"));
        } else {
            tags.forEach(tag -> player.sendSystemMessage(Component.literal("§e" + tag + "§r")));
        }
    }

    private static int ambush(CommandSourceStack source, ServerPlayer player, boolean now) throws CommandSyntaxException {
        String result = AmbushManager.check(player, now);
        source.sendSuccess(() -> Component.literal(result), true);
        return result.startsWith("Ambush started") ? 1 : 0;
    }
}
