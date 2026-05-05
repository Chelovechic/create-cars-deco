package com.carsdeco.mod.content;

import com.carsdeco.mod.registry.ModBlockEntities;
import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

public class CarsDecoAnimatedCopycatBlockEntity extends CCCopycatBlockEntity {
    private final LerpedFloat animation;

    public CarsDecoAnimatedCopycatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANIMATED_COPYCAT.get(), pos, state);
        this.animation = LerpedFloat.linear().startWithValue(isOpen(state) ? 1 : 0);
    }

    @Override
    public void tick() {
        super.tick();
        animation.chase(isOpen(getBlockState()) ? 1 : 0, 0.2f, Chaser.LINEAR);
        animation.tickChaser();
    }

    public LerpedFloat animation() {
        return animation;
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return super.createRenderBoundingBox().inflate(9);
    }

    private static boolean isOpen(BlockState state) {
        return state.hasProperty(BlockStateProperties.OPEN) && state.getValue(BlockStateProperties.OPEN);
    }
}
