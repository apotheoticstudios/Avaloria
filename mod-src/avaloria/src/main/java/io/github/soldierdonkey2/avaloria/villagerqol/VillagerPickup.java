package io.github.soldierdonkey2.avaloria.villagerqol;

import io.github.soldierdonkey2.avaloria.Avaloria;
import java.util.List;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * Sneak + right-click an adult villager with an empty main hand: it becomes an
 * {@code avaloria:villager} item holding all its data except UUID and position.
 */
public final class VillagerPickup {
    private VillagerPickup() {}

    /** Bed, workstation and meeting point: freed and forgotten on pickup. */
    private static final List<MemoryModuleType<GlobalPos>> POIS = List.of(MemoryModuleType.HOME,
            MemoryModuleType.JOB_SITE, MemoryModuleType.POTENTIAL_JOB_SITE, MemoryModuleType.MEETING_POINT);

    /** Entity data that belongs to this one entity and place, not to the villager. */
    private static final List<String> STRIPPED =
            List.of("UUID", "Pos", "Motion", "Rotation", "Passengers", "Leash", "FallDistance", "OnGround");

    /** Fires on both sides; both cancel so the trade screen doesn't open. The server does the pickup. */
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || !player.isSecondaryUseActive()
                || !player.getMainHandItem().isEmpty() || player.isSpectator()
                || !(event.getTarget() instanceof Villager villager) || villager.getType() != EntityType.VILLAGER
                || villager.isBaby()) {
            return; // babies keep vanilla's head shake; wandering traders aren't Villager
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide()));
        if (player instanceof ServerPlayer serverPlayer) {
            pickUp(serverPlayer, villager);
        }
    }

    /** Server only. Public so a test probe can call it. */
    public static boolean pickUp(ServerPlayer player, Villager villager) {
        if (!player.mayBuild()) {
            return false; // adventure mode
        }
        if (!villager.isAlive() || villager.isTrading() || villager.isSleeping()) {
            player.displayClientMessage(Component.translatable("message.avaloria.villager.busy"), true);
            return false;
        }
        for (MemoryModuleType<GlobalPos> poi : POIS) {
            villager.releasePoi(poi);
            villager.getBrain().eraseMemory(poi); // the saved Brain would bring them back otherwise
        }
        villager.stopRiding();
        villager.ejectPassengers();
        if (villager.isLeashed()) {
            villager.dropLeash(true, !player.getAbilities().instabuild);
        }
        CompoundTag data = villager.saveWithoutId(new CompoundTag());
        STRIPPED.forEach(data::remove);
        player.setItemInHand(InteractionHand.MAIN_HAND, VillagerItem.of(data));
        villager.playSound(SoundEvents.VILLAGER_AMBIENT, 1.0F, 1.0F);
        Avaloria.LOGGER.info("[VillagerQoL] {} picked up villager {} at {}", player.getGameProfile().getName(),
                villager.getUUID(), villager.blockPosition());
        villager.discard();
        return true;
    }
}
