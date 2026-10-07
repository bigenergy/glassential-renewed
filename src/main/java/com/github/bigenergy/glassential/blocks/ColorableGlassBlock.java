package com.github.bigenergy.glassential.blocks;

import com.github.bigenergy.glassential.blocks.entity.ColorableGlassBlockEntity;
import com.github.bigenergy.glassential.blocks.entity.GlassSettings;
import com.github.bigenergy.glassential.init.GlassentialBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ColorableGlassBlock extends BaseEntityBlock {

    public static final MapCodec<ColorableGlassBlock> CODEC = simpleCodec(ColorableGlassBlock::new);
    public static final BooleanProperty LIT = ColorableGlass.LIT;

    public ColorableGlassBlock(Properties properties) {
        super(properties.lightLevel(ColorableGlass::lightLevel));
        this.registerDefaultState(ColorableGlass.withDefaults(this.stateDefinition.any()));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        ColorableGlass.addProperties(pBuilder);
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState pState) {
        return ColorableGlass.renderShape(pState);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        tooltipComponents.add(Component.translatable("tooltip.glassential.colorable").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public float getShadeBrightness(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return 1.0F;
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        // Blocks painted before the lit property was kept in sync still glow.
        if (level.getBlockEntity(pos) instanceof ColorableGlassBlockEntity colorable
                && colorable.getSettings().light() == GlassSettings.LightMode.LIGHT) {
            return 15;
        }
        return super.getLightEmission(state, level, pos);
    }

    @Override
    public int getLightBlock(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        // A glowing block also blocks incoming light so it emits properly; "blocks light" mode
        // turns it into a light wall. Otherwise glass doesn't block light.
        return pState.getValue(LIT) || ColorableGlass.blocksLight(pState) ? 15 : 0;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState pState) {
        return false;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState pState) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState pState, Level pLevel, BlockPos pPos) {
        return ColorableGlass.analogSignal(pLevel, pPos);
    }

    @Override
    public @NotNull BlockState updateShape(BlockState pState, Direction pDirection, BlockState pNeighborState, LevelAccessor pLevel,
                                           BlockPos pPos, BlockPos pNeighborPos) {
        if (pLevel instanceof Level level) {
            level.updateNeighborsAt(pPos, this);
        }
        return super.updateShape(pState, pDirection, pNeighborState, pLevel, pPos, pNeighborPos);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState pState, BlockGetter pReader, BlockPos pPos) {
        // Same rule as getLightBlock: skylight stops at glowing and light-blocking glass.
        return !pState.getValue(LIT) && !ColorableGlass.blocksLight(pState);
    }

    @Override
    public boolean skipRendering(BlockState pState, BlockState pAdjacentBlockState, Direction pDirection) {
        return ColorableGlass.hidesFace(pState, pAdjacentBlockState) || super.skipRendering(pState, pAdjacentBlockState, pDirection);
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return ColorableGlass.collisionShape(super.getCollisionShape(pState, pLevel, pPos, pContext), pLevel, pPos, pContext);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return GlassentialBlockEntities.COLORABLE_GLASS.get().create(pPos, pState);
    }
}
