package com.github.bigenergy.glassential.blocks.entity;

import com.github.bigenergy.glassential.blocks.ColorableGlass;
import com.github.bigenergy.glassential.init.GlassentialBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
     * Applies a whole brush configuration with a single block update. Painting is
     * server-authoritative: clients only ever receive the result.
     */
    public void applySettings(GlassSettings newSettings) {
        this.settings = newSettings;
        setChanged();
        if (level == null || level.isClientSide()) {
            return;
        }
        BlockState current = getBlockState();
        BlockState wanted = ColorableGlass.withSettings(current, newSettings);
        if (wanted != current) {
            // Light emission, light blocking and invisibility live in the block state.
            level.setBlock(worldPosition, wanted, Block.UPDATE_ALL);
        }
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public void clientRefresh() {
        if (level != null && level.isClientSide()) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        settings.save(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        settings = GlassSettings.load(input);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        super.handleUpdateTag(input);
        clientRefresh();
    }

    @Override
    public void onDataPacket(Connection connection, ValueInput input) {
        super.onDataPacket(connection, input);
        clientRefresh();
    }
}
