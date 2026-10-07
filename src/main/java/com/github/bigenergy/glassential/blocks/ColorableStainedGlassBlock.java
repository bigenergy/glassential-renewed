package com.github.bigenergy.glassential.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;
import org.jetbrains.annotations.NotNull;

/** Same block as {@link ColorableGlassBlock}; only the model (a stained glass base) differs. */
public class ColorableStainedGlassBlock extends ColorableGlassBlock {

    public static final MapCodec<ColorableStainedGlassBlock> CODEC = simpleCodec(ColorableStainedGlassBlock::new);

    public ColorableStainedGlassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
