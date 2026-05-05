package com.carsdeco.mod.content;

import com.carsdeco.mod.registry.ModBlockEntities;
import com.copycatsplus.copycats.content.copycat.trapdoor.CopycatTrapdoorBlock;
import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntityTicker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;

import javax.annotation.Nullable;

public abstract class AbstractAnimatedCopycatTrapdoorBlock extends CopycatTrapdoorBlock {
    protected AbstractAnimatedCopycatTrapdoorBlock(Properties properties, BlockSetType type) {
        super(properties, type);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<CCCopycatBlockEntity> getBlockEntityClass() {
        return (Class<CCCopycatBlockEntity>) (Class<?>) CarsDecoAnimatedCopycatBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CarsDecoAnimatedCopycatBlockEntity> getBlockEntityType() {
        return ModBlockEntities.ANIMATED_COPYCAT.get();
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <S extends BlockEntity> BlockEntityTicker<S> getTicker(Level level, BlockState state, BlockEntityType<S> type) {
        if (type == ModBlockEntities.ANIMATED_COPYCAT.get()) {
            return (BlockEntityTicker<S>) new SmartBlockEntityTicker<CarsDecoAnimatedCopycatBlockEntity>();
        }
        return null;
    }
}
