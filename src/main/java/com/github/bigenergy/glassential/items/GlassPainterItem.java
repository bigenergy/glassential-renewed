package com.github.bigenergy.glassential.items;

import com.github.bigenergy.glassential.blocks.ColorableGlass;
import com.github.bigenergy.glassential.blocks.entity.ColorableGlassBlockEntity;
import com.github.bigenergy.glassential.blocks.entity.GlassSettings;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class GlassPainterItem extends Item {

    /**
     * Client-side hook: opens the painter screen. Wired up in ClientModEvents.
     * On dedicated server this stays as a no-op.
     */
    public static Consumer<ItemStack> OPEN_SCREEN = stack -> {};

    /**
     * Client-side hook: runs the eyedropper and dispatches the packet.
     * Wired up in ClientModEvents. On dedicated server this stays as a no-op.
     * All references to client-only classes (Minecraft, BlockColors, ClientPacketDistributor)
     * live inside that lambda, so this class itself has no client classes baked into its bytecode.
     */
    public static Consumer<UseOnContext> EYEDROPPER = ctx -> {};

    private static final String WHOLE_PANEL = "Area";

    public GlassPainterItem(Properties properties) {
        super(properties);
    }

    /** The settings stored on a brush; {@link GlassSettings#DEFAULT} for one never configured. */
    public static GlassSettings settings(ItemStack stack) {
        return GlassSettings.load(tag(stack));
    }

    /** A brush only paints once it has been configured (or has copied a color). */
    public static boolean isConfigured(ItemStack stack) {
        return tag(stack).contains("Color");
    }

    public static boolean wholePanel(ItemStack stack) {
        return tag(stack).getBooleanOr(WHOLE_PANEL, false);
    }

    public static void store(ItemStack stack, GlassSettings settings, boolean wholePanel) {
        CompoundTag tag = tag(stack);
        settings.save(tag);
        tag.putBoolean(WHOLE_PANEL, wholePanel);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    private static CompoundTag tag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();

        // Shift + right-click = eyedropper: copy the block's color (and, from colorable
        // glass, all of its settings) into the brush.
        if (player != null && player.isShiftKeyDown()) {
            if (level.isClientSide()) {
                EYEDROPPER.accept(context);
            }
            return InteractionResult.SUCCESS;
        }

        if (level.getBlockEntity(context.getClickedPos()) instanceof ColorableGlassBlockEntity) {
            // Always consume the interaction on colorable glass so the configuration screen
            // does not open (use() is the fallback when useOn returns PASS). Only the server
            // paints; clients receive the result.
            ItemStack stack = context.getItemInHand();
            if (!level.isClientSide() && isConfigured(stack)) {
                ColorableGlass.paint(level, context.getClickedPos(), settings(stack), wholePanel(stack));
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public @NotNull InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Don't open the picker when sneaking — reserved for eyedropper / useOn.
        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) {
            OPEN_SCREEN.accept(stack);
        }

        return InteractionResult.SUCCESS;
    }
}
