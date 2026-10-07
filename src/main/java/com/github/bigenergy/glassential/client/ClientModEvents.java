package com.github.bigenergy.glassential.client;

import com.github.bigenergy.glassential.Glassential;
import com.github.bigenergy.glassential.blocks.entity.ColorableGlassBlockEntity;
import com.github.bigenergy.glassential.blocks.entity.OneWayGlassBlockEntity;
import com.github.bigenergy.glassential.client.model.OneWayModelGeometry;
import com.github.bigenergy.glassential.init.GlassentialBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.List;
import java.util.function.Supplier;

@EventBusSubscriber(modid = Glassential.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    /** Every block painted with the Glassential Brush. */
    private static final List<Supplier<Block>> COLORABLE_BLOCKS = List.of(
            GlassentialBlocks.COLORABLE_GLASS, GlassentialBlocks.COLORABLE_STAINED_GLASS,
            GlassentialBlocks.COLORABLE_GLASS_PANE, GlassentialBlocks.COLORABLE_STAINED_GLASS_PANE,
            GlassentialBlocks.COLORABLE_GLASS_STAIRS, GlassentialBlocks.COLORABLE_STAINED_GLASS_STAIRS,
            GlassentialBlocks.COLORABLE_GLASS_SLAB, GlassentialBlocks.COLORABLE_STAINED_GLASS_SLAB,
            GlassentialBlocks.COLORABLE_GLASS_DOOR, GlassentialBlocks.COLORABLE_STAINED_GLASS_DOOR,
            GlassentialBlocks.COLORABLE_GLASS_TRAPDOOR, GlassentialBlocks.COLORABLE_STAINED_GLASS_TRAPDOOR);

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {

        event.enqueueWork(() -> {
            // One Way and Tinted One Way use cutout so weather (snow/rain/clouds) renders
            // correctly through them. Their JSON models set render_type=cutout too.
            ItemBlockRenderTypes.setRenderLayer(GlassentialBlocks.ONE_WAY_GLASS.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GlassentialBlocks.TINTED_ONE_WAY_GLASS.get(), RenderType.cutout());
            // Smart Glass renders on a different layer per state: the clear model is
            // cutout so weather still shows through it, the frosted model is translucent
            // so light bleeds through the frost. Fusion reads render_type off each model,
            // so this block-level entry is only the fallback and has to list both.
            ItemBlockRenderTypes.setRenderLayer(GlassentialBlocks.SMART_GLASS.get(),
                    ChunkRenderTypeSet.of(RenderType.cutout(), RenderType.translucent()));
            // Clear Fluid and Colorable need real alpha blending (semi-transparent /
            // dynamic RGB tint), so they stay on translucent — weather won't render
            // through them but that's an acceptable trade for the visual.
            ItemBlockRenderTypes.setRenderLayer(GlassentialBlocks.CLEAR_FLUID_GLASS.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GlassentialBlocks.CLEAR_FLUID_FAKE_GLASS.get(), RenderType.translucent());
            for (Supplier<Block> colorable : COLORABLE_BLOCKS) {
                ItemBlockRenderTypes.setRenderLayer(colorable.get(), RenderType.translucent());
            }

            BlockColors bc = Minecraft.getInstance().getBlockColors();

            // reentrancy guard
            final ThreadLocal<Boolean> REENTRANT = ThreadLocal.withInitial(() -> false);

            bc.register((state, level, pos, tintIndex) -> {
                if (level == null || pos == null) return -1;

                if (Boolean.TRUE.equals(REENTRANT.get())) return -1;

                var be = level.getBlockEntity(pos);
                if (be instanceof OneWayGlassBlockEntity ow) {
                    BlockState mimic = ow.getMimic();

                    if (mimic == null || mimic.isAir()) return -1;
                    if (mimic.getBlock() == state.getBlock()) return -1;

                    try {
                        REENTRANT.set(true);
                        return bc.getColor(mimic, level, pos, tintIndex);
                    } finally {
                        REENTRANT.set(false);
                    }
                }
                return -1;
            }, GlassentialBlocks.ONE_WAY_GLASS.get(), GlassentialBlocks.TINTED_ONE_WAY_GLASS.get());

            // Every block that carries a ColorableGlassBlockEntity takes its tint from it
            bc.register((state, level, pos, tintIndex) -> {
                if (level == null || pos == null) return 0xFFFFFF;

                var be = level.getBlockEntity(pos);
                if (be instanceof ColorableGlassBlockEntity colorable) {
                    return colorable.getColor();
                }
                return 0xFFFFFF;
            }, COLORABLE_BLOCKS.stream().map(Supplier::get).toArray(Block[]::new));
        });
    }


    @SubscribeEvent
    public static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders e) {
        e.register(ResourceLocation.fromNamespaceAndPath(Glassential.MODID, "one_way_loader"), new OneWayModelGeometry.Loader());
    }
}
