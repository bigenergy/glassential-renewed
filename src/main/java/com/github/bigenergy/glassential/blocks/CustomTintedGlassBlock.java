package com.github.bigenergy.glassential.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.TintedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;

public class CustomTintedGlassBlock extends TintedGlassBlock implements GlassTooltip {

    private final String tooltip;

    public CustomTintedGlassBlock(Properties p_309186_, String tooltip) {
        super(p_309186_);
        this.tooltip = tooltip;
    }

    @Override
    protected void tick(BlockState pState, ServerLevel level, BlockPos pos, RandomSource pRandom) {
        if (level.getBlockState(pos.above()).is(Blocks.WATER)) {
            level.setBlock(pos.above(),
                    Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN, true),
                    3
            );
        }
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState pState, LevelReader pLevel, ScheduledTickAccess pScheduledTickAccess,
                                              BlockPos pCurrentPos, Direction pFacing, BlockPos pFacingPos,
                                              BlockState pFacingState, RandomSource pRandom) {
        if (pFacing == Direction.UP && pFacingState.is(Blocks.WATER)) {
            pScheduledTickAccess.scheduleTick(pCurrentPos, this, 20);
        }

        return super.updateShape(pState, pLevel, pScheduledTickAccess, pCurrentPos, pFacing, pFacingPos, pFacingState, pRandom);
    }

    @Override
    public void stepOn(Level pLevel, BlockPos pPos, BlockState pState, Entity pEntity) {
        if (!pEntity.isSteppingCarefully() && pEntity instanceof LivingEntity) {
            pEntity.hurt(pLevel.damageSources().hotFloor(), 1.0F);
        }

        super.stepOn(pLevel, pPos, pState, pEntity);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(this.tooltip).withStyle(ChatFormatting.GRAY));
    }
}
