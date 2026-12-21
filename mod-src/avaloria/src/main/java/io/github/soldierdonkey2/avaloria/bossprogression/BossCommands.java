package io.github.soldierdonkey2.avaloria.bossprogression;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;

/** `/avaloria ambush <player> [now]`: forces an ambush check (testing). */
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
    }

    private static int ambush(CommandSourceStack source, ServerPlayer player, boolean now) throws CommandSyntaxException {
        String result = AmbushManager.check(player, now);
        source.sendSuccess(() -> Component.literal(result), true);
        return result.startsWith("Ambush started") ? 1 : 0;
    }
}
