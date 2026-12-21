package io.github.soldierdonkey2.avaloria.villagerqol;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * {@code avaloria:villager}: a picked-up villager. Item NBT {@code {Villager:{...}}} holds the
 * villager's saved data minus UUID and position (see {@link VillagerPickup}). Right-click a block to
 * set it down with a fresh UUID. Fire-resistant, and never despawns as a dropped item.
 */
public class VillagerItem extends Item {
    static final String ENTITY = "Villager";

    public VillagerItem(Properties properties) {
        super(properties);
    }

    public static ItemStack of(CompoundTag entityData) {
        ItemStack stack = new ItemStack(VillagerQol.VILLAGER.get());
        stack.getOrCreateTag().put(ENTITY, entityData);
        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!(ctx.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }
        return place(level, ctx.getClickedPos(), ctx.getClickedFace(), ctx.getPlayer(), ctx.getItemInHand());
    }

    /** Server side. Public so a test probe can call it. */
    public static InteractionResult place(ServerLevel level, BlockPos clicked, Direction face,
                                          @Nullable Player player, ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(ENTITY, Tag.TAG_COMPOUND)) {
            return InteractionResult.FAIL; // from /give or JEI: no villager inside
        }
        // Like SpawnEggItem: into the clicked block if it has no collision (grass), else next to it.
        BlockPos pos = level.getBlockState(clicked).getCollisionShape(level, clicked).isEmpty()
                ? clicked : clicked.relative(face);
        Villager villager = EntityType.VILLAGER.create(level);
        if (villager == null) {
            return InteractionResult.FAIL;
        }
        villager.load(tag.getCompound(ENTITY)); // no UUID in the data: keeps its fresh random one
        float yaw = player != null ? Mth.wrapDegrees(player.getYRot() + 180F) : 0F;
        villager.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0F);
        villager.setYHeadRot(yaw);
        villager.setYBodyRot(yaw);
        if (!level.noCollision(villager)) {
            if (player != null) {
                player.displayClientMessage(Component.translatable("message.avaloria.villager.blocked"), true);
            }
            return InteractionResult.FAIL;
        }
        level.addFreshEntity(villager);
        level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
        villager.playSound(SoundEvents.VILLAGER_YES, 1.0F, 1.0F);
        stack.shrink(1); // also in creative: it is this villager, not a spawn egg
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.addAll(tooltip(stack));
    }

    /** The tooltip lines. Public so a test probe can log them. */
    public static List<Component> tooltip(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(ENTITY, Tag.TAG_COMPOUND)) {
            return List.of(Component.translatable("tooltip.avaloria.villager.empty").withStyle(ChatFormatting.DARK_GRAY));
        }
        CompoundTag data = tag.getCompound(ENTITY);
        List<Component> lines = new ArrayList<>();
        if (data.contains("CustomName", Tag.TAG_STRING)) {
            MutableComponent name = Component.Serializer.fromJson(data.getString("CustomName"));
            if (name != null) {
                lines.add(name.withStyle(ChatFormatting.WHITE));
            }
        }
        CompoundTag villagerData = data.getCompound("VillagerData");
        ResourceLocation profession = ResourceLocation.tryParse(villagerData.getString("profession"));
        int villagerLevel = Mth.clamp(villagerData.getInt("level"), 1, 5);
        // Same key scheme as Villager.getTypeName(): "none" reads "Villager", "nitwit" "Nitwit".
        Component professionName = profession == null
                ? Component.translatable("entity.minecraft.villager")
                : Component.translatable("entity.minecraft.villager."
                        + ("minecraft".equals(profession.getNamespace()) ? "" : profession.getNamespace() + ".")
                        + profession.getPath());
        lines.add(Component.translatable("tooltip.avaloria.villager.profession", professionName,
                Component.translatable("merchant.level." + villagerLevel)).withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("tooltip.avaloria.villager.place").withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    /** Never despawns when dropped. */
    @Override
    public int getEntityLifespan(ItemStack stack, Level level) {
        return Integer.MAX_VALUE;
    }
}
