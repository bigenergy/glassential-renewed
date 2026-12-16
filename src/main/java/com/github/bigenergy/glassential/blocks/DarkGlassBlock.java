package com.github.bigenergy.glassential.blocks;

import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;

public class DarkGlassBlock extends TransparentBlock implements GlassTooltip {

	public DarkGlassBlock(Properties properties) {
		super(properties);
	}

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.glassential.dark").withStyle(ChatFormatting.GRAY));
    }
}
