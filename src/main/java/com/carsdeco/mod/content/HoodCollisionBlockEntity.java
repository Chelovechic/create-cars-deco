package com.carsdeco.mod.content;

import com.carsdeco.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class HoodCollisionBlockEntity extends BlockEntity {
    private static final String OWNER_BASE = "OwnerBase";
    @Nullable
    private BlockPos ownerBasePos;

    public HoodCollisionBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HOOD_COLLISION.get(), pos, state);
    }

    public void setOwnerBasePos(BlockPos ownerBasePos) {
        this.ownerBasePos = ownerBasePos.immutable();
        setChanged();

        if (level != null) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }
    }

    @Nullable
    public BlockPos getOwnerBasePos() {
        return ownerBasePos;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (ownerBasePos != null) {
            tag.putLong(OWNER_BASE, ownerBasePos.asLong());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ownerBasePos = tag.contains(OWNER_BASE) ? BlockPos.of(tag.getLong(OWNER_BASE)) : null;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
