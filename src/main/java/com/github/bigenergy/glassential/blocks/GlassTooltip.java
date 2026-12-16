package com.github.bigenergy.glassential.blocks;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Tooltip lines shown on a block's item.
 *
 * <p>{@code Block#appendHoverText} is gone since 1.21.5, so blocks implement this
 * instead and {@link com.github.bigenergy.glassential.client.GlassTooltipHandler} adds the lines to the item
 * tooltip. The signature is the one the 1.21.1 branch overrides, so tooltip code
 * carries over between branches unchanged.
 */
public interface GlassTooltip {
    void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag);
}
