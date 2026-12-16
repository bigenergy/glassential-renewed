package com.github.bigenergy.glassential.client;

import com.github.bigenergy.glassential.Glassential;
import com.github.bigenergy.glassential.blocks.GlassTooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

/** Adds the {@link GlassTooltip} lines of a block to its item's tooltip. */
@EventBusSubscriber(modid = Glassential.MODID, value = Dist.CLIENT)
public final class GlassTooltipHandler {
    private GlassTooltipHandler() {}

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!(event.getItemStack().getItem() instanceof BlockItem item)
                || !(item.getBlock() instanceof GlassTooltip block)) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        block.appendHoverText(event.getItemStack(), event.getContext(), lines, event.getFlags());
        // Right under the item name, where Item#appendHoverText lines go, and above the
        // advanced (F3+H) lines.
        List<Component> tooltip = event.getToolTip();
        tooltip.addAll(Math.min(1, tooltip.size()), lines);
    }
}
