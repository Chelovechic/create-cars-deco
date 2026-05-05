package com.carsdeco.mod.content;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CopycatCarDoorBlock extends AbstractAnimatedCopycatTrapdoorBlock {
    public CopycatCarDoorBlock(Properties properties, BlockSetType type) {
        super(properties, type);
    }

    @Override
    public InteractionResult use(BlockState state,
                                 Level level,
                                 BlockPos pos,
                                 Player player,
                                 InteractionHand hand,
                                 BlockHitResult hit) {
        if (hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()) {
            BlockState updatedState = state.cycle(HALF);
            if (!level.isClientSide) {
                level.setBlock(pos, updatedState, UPDATE_CLIENTS);
                if (updatedState.getValue(WATERLOGGED)) {
                    level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return super.use(state, level, pos, player, hand, hit);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getDoorShape(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getDoorShape(state);
    }

    public static Direction getClosedDirection(BlockState state) {
        return state.getValue(FACING);
    }

    public static boolean usesEastHinge(BlockState state) {
        return state.getValue(HALF) == Half.TOP;
    }

    public static Direction getCurrentDirection(BlockState state) {
        Direction closedDirection = getClosedDirection(state);
        if (!state.getValue(OPEN)) {
            return closedDirection;
        }

        return usesEastHinge(state) ? closedDirection.getClockWise() : closedDirection.getCounterClockWise();
    }

    private static VoxelShape getDoorShape(BlockState state) {
        Direction direction = getCurrentDirection(state);
        return switch (direction) {
            case NORTH -> NORTH_OPEN_AABB;
            case SOUTH -> SOUTH_OPEN_AABB;
            case WEST -> WEST_OPEN_AABB;
            case EAST -> EAST_OPEN_AABB;
            default -> SOUTH_OPEN_AABB;
        };
    }
}
