package com.carsdeco.mod.content;

import com.carsdeco.mod.registry.ModBlockEntities;
import com.copycatsplus.copycats.content.copycat.trapdoor.CopycatTrapdoorBlock;
import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public class CopycatHatchBlock extends CopycatTrapdoorBlock {
    private static final int MAX_LINKED_HATCHES = 6;

    public CopycatHatchBlock(Properties properties, BlockSetType type) {
        super(properties, type);
    }

    @Override
    public InteractionResult use(BlockState state,
                                 Level level,
                                 BlockPos pos,
                                 Player player,
                                 InteractionHand hand,
                                 BlockHitResult hit) {
        boolean wasOpen = state.getValue(OPEN);
        InteractionResult result = super.use(state, level, pos, player, hand, hit);

        if (!level.isClientSide && hand == InteractionHand.MAIN_HAND && result.consumesAction()) {
            BlockState updatedState = level.getBlockState(pos);
            if (updatedState.getBlock() == this && updatedState.getValue(OPEN) != wasOpen) {
                Set<BlockPos> linkedHatches = collectLinkedHatches(level, pos, updatedState);
                syncLinkedHatches(level, linkedHatches, updatedState, updatedState.getValue(OPEN));
            }
        }

        return result;
    }

    @Override
    public void neighborChanged(BlockState state,
                                Level level,
                                BlockPos pos,
                                Block block,
                                BlockPos fromPos,
                                boolean isMoving) {
        boolean wasOpen = state.getValue(OPEN);
        boolean wasPowered = state.getValue(POWERED);
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);

        if (level.isClientSide) {
            return;
        }

        BlockState updatedState = level.getBlockState(pos);
        if (updatedState.getBlock() == this
                && (updatedState.getValue(OPEN) != wasOpen || updatedState.getValue(POWERED) != wasPowered)) {
            Set<BlockPos> linkedHatches = collectLinkedHatches(level, pos, updatedState);
            boolean targetOpen = updatedState.getValue(OPEN) || hasPoweredLinkedHatch(level, linkedHatches);
            syncLinkedHatches(level, linkedHatches, updatedState, targetOpen);
        }
    }

    private void syncLinkedHatches(Level level, Set<BlockPos> linkedHatches, BlockState originState, boolean targetOpen) {
        for (BlockPos connectedPos : linkedHatches) {
            BlockState connectedState = level.getBlockState(connectedPos);
            if (!isLinkedHatch(originState, connectedState) || connectedState.getValue(OPEN) == targetOpen) {
                continue;
            }

            level.setBlock(connectedPos, connectedState.setValue(OPEN, targetOpen), Block.UPDATE_CLIENTS);
            if (connectedState.getValue(WATERLOGGED)) {
                level.scheduleTick(connectedPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            }
        }
    }

    private Set<BlockPos> collectLinkedHatches(Level level, BlockPos originPos, BlockState originState) {
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();

        BlockPos immutableOrigin = originPos.immutable();
        visited.add(immutableOrigin);
        queue.add(immutableOrigin);

        while (!queue.isEmpty() && visited.size() < MAX_LINKED_HATCHES) {
            BlockPos currentPos = queue.removeFirst();

            for (Direction direction : Direction.values()) {
                BlockPos nextPos = currentPos.relative(direction);
                if (visited.contains(nextPos)) {
                    continue;
                }

                BlockState nextState = level.getBlockState(nextPos);
                if (!isLinkedHatch(originState, nextState)) {
                    continue;
                }

                BlockPos immutableNext = nextPos.immutable();
                visited.add(immutableNext);
                queue.addLast(immutableNext);

                if (visited.size() >= MAX_LINKED_HATCHES) {
                    break;
                }
            }
        }

        return visited;
    }

    private boolean hasPoweredLinkedHatch(Level level, Set<BlockPos> linkedHatches) {
        for (BlockPos connectedPos : linkedHatches) {
            if (level.hasNeighborSignal(connectedPos)) {
                return true;
            }
        }

        return false;
    }

    private boolean isLinkedHatch(BlockState originState, BlockState candidateState) {
        return candidateState.getBlock() == this
                && candidateState.getValue(FACING) == originState.getValue(FACING)
                && candidateState.getValue(HALF) == originState.getValue(HALF);
    }

    @Override
    public Class<CCCopycatBlockEntity> getBlockEntityClass() {
        return CCCopycatBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CarsDecoCopycatBlockEntity> getBlockEntityType() {
        return ModBlockEntities.HATCH.get();
    }
}
