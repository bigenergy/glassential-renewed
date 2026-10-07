package com.github.bigenergy.glassential.network;

import com.github.bigenergy.glassential.blocks.entity.GlassSettings;
import com.github.bigenergy.glassential.items.GlassPainterItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client → server: store a brush configuration on the brush the player is holding. */
public record GlassPainterPacket(GlassSettings settings, boolean wholePanel) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<GlassPainterPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("glassential", "glass_painter"));

    public static final StreamCodec<ByteBuf, GlassPainterPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                GlassSettings s = packet.settings;
                buf.writeInt(s.color());
                buf.writeByte(s.light().ordinal());
                buf.writeByte(s.redstone());
                buf.writeByte(s.pass().ordinal());
                buf.writeBoolean(s.invisible());
                buf.writeBoolean(packet.wholePanel);
            },
            buf -> new GlassPainterPacket(
                    new GlassSettings(
                            buf.readInt(),
                            GlassSettings.LightMode.byOrdinal(buf.readByte()),
                            buf.readByte(),
                            GlassSettings.PassMode.byOrdinal(buf.readByte()),
                            buf.readBoolean()),
                    buf.readBoolean()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(GlassPainterPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof GlassPainterItem)) {
                stack = player.getOffhandItem();
            }
            if (stack.getItem() instanceof GlassPainterItem) {
                GlassPainterItem.store(stack, packet.settings, packet.wholePanel);
            }
        });
    }
}
