package com.github.bigenergy.glassential.client;

import com.github.bigenergy.glassential.Glassential;
import com.github.bigenergy.glassential.client.renderer.OneWayGlassBlockEntityRenderer;
import com.github.bigenergy.glassential.init.GlassentialBlockEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

/**
 * Client entry point. Since 26.4 block entity renderers are entries of a client-only
 * registry, keyed by the name of their block entity type, instead of being handed to
 * {@code EntityRenderersEvent.RegisterRenderers}.
 */
@Mod(value = Glassential.MODID, dist = Dist.CLIENT)
public final class GlassentialClient {
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
            DependentDeferredRegister.createBlockEntityRenderers(Glassential.MODID);

    static {
        BLOCK_ENTITY_RENDERERS.registerRenderer(GlassentialBlockEntities.ONE_WAY_GLASS, OneWayGlassBlockEntityRenderer::new);
    }

    public GlassentialClient(IEventBus modEventBus) {
        BLOCK_ENTITY_RENDERERS.register(modEventBus);
    }
}
