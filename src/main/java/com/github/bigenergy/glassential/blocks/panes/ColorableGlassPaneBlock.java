package com.github.bigenergy.glassential.blocks.panes;

import com.github.bigenergy.glassential.blocks.ColorableGlass;
import com.github.bigenergy.glassential.blocks.entity.ColorableGlassBlockEntity;
import com.github.bigenergy.glassential.blocks.entity.GlassSettings;
import com.github.bigenergy.glassential.init.GlassentialBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.IronBarsBlock;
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

/**
 * Pane variant of ColorableGlassBlock. Same per-block dynamic color, light, redstone
 * and pass-through settings — just shaped like a pane. Shares ColorableGlassBlockEntity
 * with the cube variants, so the Glass Painter Brush works on it identically.
 */
public class ColorableGlassPaneBlock extends IronBarsBlock implements EntityBlock {

    public static final BooleanProperty LIT = ColorableGlass.LIT;

    public ColorableGlassPaneBlock(Properties properties) {
        super(properties.lightLevel(ColorableGlass::lightLevel));
        this.registerDefaultState(ColorableGlass.withDefaults(this.stateDefinition.any()
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(WATERLOGGED, false)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        ColorableGlass.addProperties(builder);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.glassential.colorable").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.glassential.pane_frameless").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return ColorableGlass.renderShape(state);
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        // Panes painted before the lit property was kept in sync still glow.
        if (level.getBlockEntity(pos) instanceof ColorableGlassBlockEntity colorable
                && colorable.getSettings().light() == GlassSettings.LightMode.LIGHT) {
            return 15;
        }
        return super.getLightEmission(state, level, pos);
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return ColorableGlass.blocksLight(state) ? 15 : super.getLightBlock(state, level, pos);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return !ColorableGlass.blocksLight(state) && super.propagatesSkylightDown(state, level, pos);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return ColorableGlass.analogSignal(level, pos);
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacent, Direction direction) {
        // An invisible neighbour no longer covers the joint, so this pane has to draw it.
        if (adjacent.is(this) && adjacent.getValue(ColorableGlass.INVISIBLE)) {
            return false;
        }
        return super.skipRendering(state, adjacent, direction);
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return ColorableGlass.collisionShape(super.getCollisionShape(state, level, pos, context), level, pos, context);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return GlassentialBlockEntities.COLORABLE_GLASS.get().create(pos, state);
    }
}
