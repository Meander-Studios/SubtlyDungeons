package net.meander.subtlyd.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class DyeCauldronBlockEntity extends BlockEntity {
    private static final String COLOR_TAG = "Color";
    private int color = -1;

    public DyeCauldronBlockEntity(final BlockPos pos, final BlockState state) {
        super(BlockEntityTypesSD.DYE_CAULDRON, pos, state);
    }

    public int getColor() {
        return color;
    }

    public void setColor(final int color) {
        this.color = color;
        setChanged();

        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);

        int previousColor = color;
        color = input.getIntOr(COLOR_TAG, -1);

        if (previousColor != color && level != null && level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, Blocks.AIR.defaultBlockState(), getBlockState(), Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putInt(COLOR_TAG, color);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveWithFullMetadata(registries);
    }
}