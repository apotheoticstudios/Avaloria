package io.github.soldierdonkey2.avaloria.scrapping;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * {@code avaloria:scrap_bundle}: the result of scrapping. NBT {@code Source} (the scrapped item) and
 * {@code Contents} (item stacks). The tooltip lists the contents; it unpacks itself as soon as it
 * ticks in a player's inventory. See docs/features/scrapping.md.
 */
public class ScrapBundleItem extends Item {
    private static final String SOURCE = "Source";
    private static final String CONTENTS = "Contents";

    public ScrapBundleItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(ItemStack source, List<ItemStack> contents) {
        ItemStack bundle = new ItemStack(Scrapping.SCRAP_BUNDLE.get());
        CompoundTag tag = bundle.getOrCreateTag();
        tag.put(SOURCE, source.copyWithCount(1).save(new CompoundTag()));
        ListTag list = new ListTag();
        for (ItemStack stack : contents) {
            list.add(stack.save(new CompoundTag()));
        }
        tag.put(CONTENTS, list);
        return bundle;
    }

    public static List<ItemStack> contents(ItemStack bundle) {
        List<ItemStack> out = new ArrayList<>();
        CompoundTag tag = bundle.getTag();
        if (tag != null) {
            for (Tag entry : tag.getList(CONTENTS, Tag.TAG_COMPOUND)) {
                ItemStack stack = ItemStack.of((CompoundTag) entry);
                if (!stack.isEmpty()) {
                    out.add(stack);
                }
            }
        }
        return out;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide() || !(entity instanceof Player player)) {
            return;
        }
        List<ItemStack> contents = contents(stack);
        if (contents.isEmpty()) {
            return; // e.g. a /give'n bundle: nothing to unpack, leave it alone
        }
        stack.shrink(1); // frees the slot before the materials go in
        for (ItemStack material : contents) {
            ItemHandlerHelper.giveItemToPlayer(player, material);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.6F, 1.2F);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(SOURCE, Tag.TAG_COMPOUND)) {
            ItemStack source = ItemStack.of(tag.getCompound(SOURCE));
            lines.add(Component.translatable("tooltip.avaloria.scrap_bundle.source", source.getHoverName())
                    .withStyle(ChatFormatting.GRAY));
        }
        List<ItemStack> contents = contents(stack);
        if (contents.isEmpty()) {
            lines.add(Component.translatable("tooltip.avaloria.scrap_bundle.empty").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        for (ItemStack material : contents) {
            lines.add(Component.translatable("tooltip.avaloria.scrap_bundle.entry", material.getCount(),
                    material.getHoverName()).withStyle(ChatFormatting.GOLD));
        }
        lines.add(Component.translatable("tooltip.avaloria.scrap_bundle.unpack").withStyle(ChatFormatting.DARK_GRAY));
    }
}
