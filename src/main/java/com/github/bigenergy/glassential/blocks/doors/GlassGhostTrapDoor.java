package com.github.bigenergy.glassential.blocks.doors;

import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;
import com.github.bigenergy.glassential.blocks.GlassTooltip;

public class GlassGhostTrapDoor extends TrapDoorBlock implements GlassTooltip {
    public GlassGhostTrapDoor(Properties properties, BlockSetType blockSetType) {
        super(blockSetType, properties.noCollision());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.glassential.ghostly").withStyle(ChatFormatting.GRAY));
    }
}
