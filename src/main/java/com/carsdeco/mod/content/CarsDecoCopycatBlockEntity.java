package com.carsdeco.mod.content;

import com.carsdeco.mod.registry.ModBlockEntities;
import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class CarsDecoCopycatBlockEntity extends CCCopycatBlockEntity {
    public CarsDecoCopycatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HATCH.get(), pos, state);
    }
}
