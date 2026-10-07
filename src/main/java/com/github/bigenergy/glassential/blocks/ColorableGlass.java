package com.github.bigenergy.glassential.blocks;

import com.github.bigenergy.glassential.blocks.entity.ColorableGlassBlockEntity;
import com.github.bigenergy.glassential.blocks.entity.GlassSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Behaviour shared by every block the Glassential Brush can paint: the cubes, panes,
 * stairs, slabs, doors and trapdoors. Each of those blocks extends a different vanilla
 * class, so the common parts live here instead of in a base class.
 *
 * <p>The block entity holds the settings; the parts the game reads without a level
 * (light emission, light blocking, render shape) are mirrored into these block state
 * properties. All blocks share the same property instances, because properties
 * compare by identity.</p>
 */
public final class ColorableGlass {

    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    public static final BooleanProperty DARK = BooleanProperty.create("dark");
    public static final BooleanProperty INVISIBLE = BooleanProperty.create("invisible");

    /** Upper bound on how many blocks one "whole panel" brush click may paint. */
    public static final int MAX_PANEL_SIZE = 1024;

    private ColorableGlass() {
    }

    public static void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, DARK, INVISIBLE);
    }

    public static BlockState withDefaults(BlockState state) {
        return state.setValue(LIT, false).setValue(DARK, false).setValue(INVISIBLE, false);
    }

    public static int lightLevel(BlockState state) {
        return state.getValue(LIT) ? 15 : 0;
    }

    public static boolean blocksLight(BlockState state) {
        return state.getValue(DARK);
    }

    public static RenderShape renderShape(BlockState state) {
        return state.getValue(INVISIBLE) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    /**
     * Neighbouring blocks of the same kind hide the face between them, unless the
     * neighbour is invisible: then that face is the only thing closing the block off.
     */
    public static boolean hidesFace(BlockState state, BlockState adjacent) {
        return adjacent.is(state.getBlock()) && !adjacent.getValue(INVISIBLE);
    }

    /** Mirrors the settings that live in the block state. */
    public static BlockState withSettings(BlockState state, GlassSettings settings) {
        if (!state.hasProperty(LIT)) {
            return state;
        }
        return state
                .setValue(LIT, settings.light() == GlassSettings.LightMode.LIGHT)
                .setValue(DARK, settings.light() == GlassSettings.LightMode.DARK)
                .setValue(INVISIBLE, settings.invisible());
    }

    /** Comparator output: the redstone strength set with the brush. */
    public static int analogSignal(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ColorableGlassBlockEntity glass ? glass.getSettings().redstone() : 0;
    }

    /** The block's normal shape, or nothing for entities the pass-through filter lets in. */
    public static VoxelShape collisionShape(VoxelShape solid, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entityContext
                && level.getBlockEntity(pos) instanceof ColorableGlassBlockEntity glass
                && glass.getSettings().pass().lets(entityContext.getEntity())) {
            return Shapes.empty();
        }
        return solid;
    }

    /**
     * Paints the clicked block, or with {@code wholePanel} every block of the same kind
     * connected to it by faces, up to {@link #MAX_PANEL_SIZE}. A door is two blocks, so
     * the other half of every painted door half is painted as well.
     *
     * @return how many blocks were painted
     */
    public static int paint(Level level, BlockPos origin, GlassSettings settings, boolean wholePanel) {
        Block block = level.getBlockState(origin).getBlock();
        Set<BlockPos> targets = new LinkedHashSet<>();

        if (wholePanel) {
            ArrayDeque<BlockPos> queue = new ArrayDeque<>();
            Set<BlockPos> visited = new HashSet<>();
            queue.add(origin.immutable());
            visited.add(origin.immutable());
            while (!queue.isEmpty() && targets.size() < MAX_PANEL_SIZE) {
                BlockPos pos = queue.poll();
                if (!level.isLoaded(pos) || !level.getBlockState(pos).is(block)) {
                    continue;
                }
                targets.add(pos);
                for (Direction direction : Direction.values()) {
                    BlockPos next = pos.relative(direction);
                    if (visited.add(next)) {
                        queue.add(next);
                    }
                }
            }
        } else {
            targets.add(origin.immutable());
        }

        for (BlockPos pos : new ArrayList<>(targets)) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof DoorBlock && state.hasProperty(DoorBlock.HALF)) {
                BlockPos other = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
                if (level.getBlockState(other).is(block)) {
                    targets.add(other);
                }
            }
        }

        int painted = 0;
        for (BlockPos pos : targets) {
            if (level.getBlockEntity(pos) instanceof ColorableGlassBlockEntity glass) {
                glass.applySettings(settings);
                painted++;
            }
        }
        return painted;
    }
}
