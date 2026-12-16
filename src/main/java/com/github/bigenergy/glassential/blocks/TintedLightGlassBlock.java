package com.github.bigenergy.glassential.blocks;

import net.minecraft.world.level.block.TintedGlassBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;

public class TintedLightGlassBlock extends TintedGlassBlock implements GlassTooltip {

    public TintedLightGlassBlock(Properties settings) {
        super(settings.lightLevel((b) -> 15));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.glassential.light").withStyle(ChatFormatting.GRAY));
    }
}
