package com.github.bigenergy.glassential.blocks.entity;

import com.github.bigenergy.glassential.blocks.ColorableGlass;
import com.github.bigenergy.glassential.init.GlassentialBlockEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ColorableGlassBlockEntity extends BlockEntity {

    private GlassSettings settings = GlassSettings.DEFAULT;

    public ColorableGlassBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(GlassentialBlockEntities.COLORABLE_GLASS.get(), pPos, pBlockState);
    }

    public GlassSettings getSettings() {
        return settings;
    }

    public int getColor() {
        return settings.color();
    }

    public void setColor(int color) {
        applySettings(settings.withColor(color));
    }

    /**
     * Applies a whole brush configuration with a single block update. Painting has to
     * stay server-authoritative, or the colour exists solely on the painter's client and
     * no other player is ever told about it.
     */
    public void applySettings(GlassSettings newSettings) {
        GlassSettings old = this.settings;
        this.settings = newSettings;
        setChanged();

        if (level == null || level.isClientSide) {
            return;
        }

        BlockState current = getBlockState();
        BlockState wanted = ColorableGlass.withSettings(current, newSettings);
        if (wanted != current) {
            // Light emission, light blocking and invisibility live in the block state.
            level.setBlock(worldPosition, wanted, Block.UPDATE_ALL);
        } else if (old.light() != newSettings.light()) {
            // Blocks painted before the lit property was kept in sync glow through the
            // block entity alone, so the state may not change when their light does.
            level.getChunkSource().getLightEngine().checkBlock(worldPosition);
        }
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag pTag, HolderLookup.@NotNull Provider pRegistries) {
        super.saveAdditional(pTag, pRegistries);
        settings.save(pTag);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag pTag, HolderLookup.@NotNull Provider pRegistries) {
        super.loadAdditional(pTag, pRegistries);
        settings = GlassSettings.load(pTag);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider pRegistries) {
        CompoundTag tag = super.getUpdateTag(pRegistries);
        settings.save(tag);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
        super.onDataPacket(net, pkt, lookupProvider);
        handleUpdateTag(pkt.getTag(), lookupProvider);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookupProvider) {
        super.handleUpdateTag(tag, lookupProvider);
        if (tag.contains("Color")) {
            settings = GlassSettings.load(tag);
            if (level != null && level.isClientSide) {
                // Mark chunk for rebuild
                var mc = Minecraft.getInstance();
                if (mc != null && mc.levelRenderer != null) {
                    mc.levelRenderer.setBlocksDirty(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                                                     worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
                }
            }
        }
    }
}
