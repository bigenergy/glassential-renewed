package com.github.bigenergy.glassential.items;

import com.github.bigenergy.glassential.blocks.ColorableGlass;
import com.github.bigenergy.glassential.blocks.entity.ColorableGlassBlockEntity;
import com.github.bigenergy.glassential.blocks.entity.GlassSettings;
import com.github.bigenergy.glassential.network.GlassPainterPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GlassPainterItem extends Item {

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
        return tag(stack).getBoolean(WHOLE_PANEL);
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
        BlockPos pos = context.getClickedPos();

        // Shift + right-click = eyedropper: copy the block's color (and, from colorable
        // glass, all of its settings) into the brush.
        if (player != null && player.isShiftKeyDown()) {
            if (level.isClientSide) {
                copyFromBlock(level, pos, context.getItemInHand(), player);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!(level.getBlockEntity(pos) instanceof ColorableGlassBlockEntity)) {
            return InteractionResult.PASS;
        }

        ItemStack stack = context.getItemInHand();
        if (!isConfigured(stack)) {
            return InteractionResult.PASS;
        }

        // Both sides agree on whether this click paints, but only the server writes.
        // A client that edits its own copy of the block entity shows the colour to the
        // player holding the brush and to nobody else, because nothing ever reaches
        // the server to be broadcast.
        if (!level.isClientSide) {
            ColorableGlass.paint(level, pos, settings(stack), wholePanel(stack));
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * Copies a block into the brush. From colorable glass that is every setting;
     * from anything else only its color, through this cascade:
     *   1. {@code BlockColors} tint handler (grass, leaves, water — vanilla + modded).
     *   2. {@code MapColor} fallback (works for virtually every block).
     */
    @OnlyIn(Dist.CLIENT)
    private void copyFromBlock(Level level, BlockPos pos, ItemStack stack, Player player) {
        BlockState state = level.getBlockState(pos);
        BlockEntity be = level.getBlockEntity(pos);
        boolean wholePanel = wholePanel(stack);

        // 0. Our own Colorable Glass — copy the exact RGB and all other settings.
        if (be instanceof ColorableGlassBlockEntity colorable) {
            GlassSettings copied = colorable.getSettings();
            PacketDistributor.sendToServer(new GlassPainterPacket(copied, wholePanel));
            player.displayClientMessage(
                Component.translatable("message.glassential.brush.copy_all_success",
                        String.format("#%06X", copied.color()))
                    .withStyle(ChatFormatting.GREEN),
                true
            );
            return;
        }

        int color = -1;

        // 1. BlockColors tint (vanilla + any mod that registers handlers).
        int tint = Minecraft.getInstance().getBlockColors().getColor(state, level, pos, 0);
        if (tint != -1) {
            color = tint & 0xFFFFFF;
        }

        // 2. MapColor fallback.
        if (color == -1) {
            MapColor mc = state.getMapColor(level, pos);
            if (mc != null && mc != MapColor.NONE) {
                color = mc.col & 0xFFFFFF;
            }
        }

        if (color == -1) {
            player.displayClientMessage(
                Component.translatable("message.glassential.brush.copy_failed")
                    .withStyle(ChatFormatting.RED),
                true
            );
            return;
        }

        // Any other block: take its color, keep the rest of the brush settings.
        PacketDistributor.sendToServer(new GlassPainterPacket(settings(stack).withColor(color), wholePanel));

        String hex = String.format("#%06X", color & 0xFFFFFF);
        player.displayClientMessage(
            Component.translatable("message.glassential.brush.copy_success", hex)
                .withStyle(ChatFormatting.GREEN),
            true
        );
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Don't open the picker when sneaking — that combo is reserved for eyedropper / useOn.
        if (player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }

        if (level.isClientSide) {
            openPainterScreen(stack);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @OnlyIn(Dist.CLIENT)
    private void openPainterScreen(ItemStack stack) {
        Minecraft.getInstance().setScreen(
            new com.github.bigenergy.glassential.client.gui.GlassPainterScreen(settings(stack), wholePanel(stack))
        );
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);

        if (isConfigured(stack)) {
            GlassSettings settings = settings(stack);
            String hexColor = String.format("#%06X", settings.color());
            tooltipComponents.add(Component.translatable("tooltip.glassential.painter.color", hexColor).withStyle(ChatFormatting.GRAY));

            if (settings.light() == GlassSettings.LightMode.LIGHT) {
                tooltipComponents.add(Component.translatable("tooltip.glassential.painter.emit_light").withStyle(ChatFormatting.YELLOW));
            } else if (settings.light() == GlassSettings.LightMode.DARK) {
                tooltipComponents.add(Component.translatable("tooltip.glassential.painter.blocks_light").withStyle(ChatFormatting.DARK_GRAY));
            }
            if (settings.redstone() > 0) {
                tooltipComponents.add(Component.translatable("tooltip.glassential.painter.redstone", settings.redstone()).withStyle(ChatFormatting.RED));
            }
            if (settings.pass() != GlassSettings.PassMode.NONE) {
                tooltipComponents.add(Component.translatable("tooltip.glassential.painter.pass",
                        Component.translatable("gui.glassential.pass." + settings.pass().serializedName())).withStyle(ChatFormatting.AQUA));
            }
            if (settings.invisible()) {
                tooltipComponents.add(Component.translatable("tooltip.glassential.painter.invisible").withStyle(ChatFormatting.WHITE));
            }
            if (wholePanel(stack)) {
                tooltipComponents.add(Component.translatable("tooltip.glassential.painter.whole_panel").withStyle(ChatFormatting.GOLD));
            }
        } else {
            tooltipComponents.add(Component.translatable("tooltip.glassential.painter.usage").withStyle(ChatFormatting.GRAY));
        }

        tooltipComponents.add(Component.translatable("tooltip.glassential.painter.eyedropper").withStyle(ChatFormatting.DARK_GRAY));
    }
}
