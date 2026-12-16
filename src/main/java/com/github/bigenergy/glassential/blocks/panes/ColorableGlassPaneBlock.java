package com.github.bigenergy.glassential.blocks.panes;

import com.github.bigenergy.glassential.blocks.ColorableGlass;
import com.github.bigenergy.glassential.init.GlassentialBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;
import com.github.bigenergy.glassential.blocks.GlassTooltip;

/**
 * Pane variant of ColorableGlassBlock. Same per-block color and settings — just shaped
 * like a pane. Shares ColorableGlassBlockEntity with the cube variants, so the Glass
 * Painter Brush works on it identically.
 */
public class ColorableGlassPaneBlock extends IronBarsBlock implements EntityBlock, GlassTooltip {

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
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return ColorableGlass.renderShape(state);
    }

    @Override
    protected int getLightDampening(BlockState state) {
        return ColorableGlass.blocksLight(state) ? 15 : super.getLightDampening(state);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return !ColorableGlass.blocksLight(state) && super.propagatesSkylightDown(state);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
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

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.glassential.colorable").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.glassential.pane_frameless").withStyle(ChatFormatting.GRAY));
    }
}
