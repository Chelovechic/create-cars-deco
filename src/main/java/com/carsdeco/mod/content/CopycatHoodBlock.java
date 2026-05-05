package com.carsdeco.mod.content;

import com.carsdeco.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class CopycatHoodBlock extends AbstractAnimatedCopycatTrapdoorBlock {
    public static final int MAX_HOOD_BLOCKS = 9;
    public static final float OPEN_ANGLE_DEGREES = 70.0f;
    private static final double OPEN_ANGLE_RADIANS = Math.toRadians(-OPEN_ANGLE_DEGREES);
    private static final float OPEN_SHAPE_PROGRESS = 0.999f;
    private static final double SHAPE_EPSILON = 1.0E-4D;
    private static final double OPEN_SHAPE_PADDING = 1.0D / 16.0D;
    private static final int HELPER_SCAN_HORIZONTAL = MAX_HOOD_BLOCKS + 1;
    private static final int HELPER_SCAN_VERTICAL = MAX_HOOD_BLOCKS + 2;
    private static final Map<OpenShapeKey, VoxelShape> OPEN_SHAPE_CACHE = new ConcurrentHashMap<>();
    private static final Map<CollisionCellKey, VoxelShape> OPEN_COLLISION_CACHE = new ConcurrentHashMap<>();
    private final boolean baseBlock;

    public CopycatHoodBlock(Properties properties, BlockSetType type, boolean baseBlock) {
        super(properties, type);
        this.baseBlock = baseBlock;
    }

    public boolean isBaseBlock() {
        return baseBlock;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getAnimatedHoodShape(level, pos, state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        float progress = getAnimationProgress(level, pos, state);
        if (progress <= SHAPE_EPSILON || progress < OPEN_SHAPE_PROGRESS) {
            return getClosedHoodShape(state);
        }

        BlockPos basePos = findBasePosition(level, pos, state);
        return getOpenCollisionCellShape(level, basePos, level.getBlockState(basePos), pos);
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
            if (updatedState.getBlock() instanceof CopycatHoodBlock && updatedState.getValue(OPEN) != wasOpen) {
                Set<BlockPos> hoodComponent = collectHoodComponent(level, pos, updatedState);
                if (hasBaseBlock(level, hoodComponent)) {
                    syncHoodComponent(level, hoodComponent, updatedState, updatedState.getValue(OPEN));
                    BlockPos basePos = findBasePosition(level, pos, updatedState);
                    refreshCollisionHelpers(level, basePos, level.getBlockState(basePos));
                }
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
        if (!(updatedState.getBlock() instanceof CopycatHoodBlock)) {
            return;
        }

        if (updatedState.getValue(OPEN) != wasOpen || updatedState.getValue(POWERED) != wasPowered) {
            Set<BlockPos> hoodComponent = collectHoodComponent(level, pos, updatedState);
            if (hasBaseBlock(level, hoodComponent)) {
                boolean targetOpen = updatedState.getValue(OPEN) || hasPoweredBlock(level, hoodComponent);
                syncHoodComponent(level, hoodComponent, updatedState, targetOpen);
                BlockPos basePos = findBasePosition(level, pos, updatedState);
                refreshCollisionHelpers(level, basePos, level.getBlockState(basePos));
            }
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        BlockPos basePos = null;

        if (!level.isClientSide && state.getBlock() != newState.getBlock()) {
            basePos = findBasePosition(level, pos, state);
            clearCollisionHelpers(level, basePos);
        }

        super.onRemove(state, level, pos, newState, isMoving);

        if (!level.isClientSide && basePos != null) {
            BlockState baseState = level.getBlockState(basePos);
            if (baseState.getBlock() instanceof CopycatHoodBlock) {
                refreshCollisionHelpers(level, basePos, baseState);
            }
        }
    }

    public static BlockPos findBasePosition(BlockGetter level, BlockPos pos, BlockState state) {
        BlockPos currentPos = pos;
        BlockPos basePos = null;
        Direction backwards = state.getValue(FACING).getOpposite();

        for (int i = 0; i < MAX_HOOD_BLOCKS; i++) {
            BlockState currentState = level.getBlockState(currentPos);
            if (!isLinkedHood(state, currentState)) {
                break;
            }

            if (currentState.getBlock() instanceof CopycatHoodBlock hoodBlock && hoodBlock.isBaseBlock()) {
                basePos = currentPos.immutable();
            }

            currentPos = currentPos.relative(backwards);
        }

        return basePos != null ? basePos : pos;
    }

    public static int distanceToBase(BlockGetter level, BlockPos pos, BlockState state) {
        BlockPos basePos = findBasePosition(level, pos, state);
        Direction forwards = state.getValue(FACING);
        BlockPos currentPos = basePos;

        for (int distance = 0; distance < MAX_HOOD_BLOCKS; distance++) {
            if (currentPos.equals(pos)) {
                return distance;
            }
            currentPos = currentPos.relative(forwards);
        }

        return 0;
    }

    public static float getAnimationProgress(BlockGetter level, BlockPos pos, BlockState state) {
        return getAnimationProgress(level, pos, state, 1.0f);
    }

    public static float getAnimationProgress(BlockGetter level, BlockPos pos, BlockState state, float partialTicks) {
        BlockPos basePos = findBasePosition(level, pos, state);
        if (level.getBlockEntity(basePos) instanceof CarsDecoAnimatedCopycatBlockEntity baseBe) {
            return baseBe.animation().getValue(partialTicks);
        }

        if (level.getBlockEntity(pos) instanceof CarsDecoAnimatedCopycatBlockEntity be) {
            return be.animation().getValue(partialTicks);
        }

        return state.getValue(OPEN) ? 1.0f : 0.0f;
    }

    public static float getFacingRotationDegrees(Direction facing) {
        return -facing.toYRot();
    }

    public static double getPivotY(BlockState state) {
        return state.getValue(HALF) == Half.TOP ? 13.0D / 16.0D : 3.0D / 16.0D;
    }

    public static VoxelShape getOpenCollisionCellShape(BlockGetter level, BlockPos basePos, BlockState baseState, BlockPos cellPos) {
        if (!(baseState.getBlock() instanceof CopycatHoodBlock hoodBlock) || !hoodBlock.isBaseBlock() || !baseState.getValue(OPEN)) {
            return Shapes.empty();
        }

        if (getAnimationProgress(level, basePos, baseState) < OPEN_SHAPE_PROGRESS) {
            return Shapes.empty();
        }

        int hoodLength = getHoodLength(level, basePos, baseState);
        if (hoodLength <= 0) {
            return Shapes.empty();
        }

        CollisionCellKey key = new CollisionCellKey(
                baseState.getValue(FACING),
                baseState.getValue(HALF),
                hoodLength,
                cellPos.getX() - basePos.getX(),
                cellPos.getY() - basePos.getY(),
                cellPos.getZ() - basePos.getZ()
        );
        return OPEN_COLLISION_CACHE.computeIfAbsent(key, CopycatHoodBlock::buildOpenCollisionCellShape);
    }

    public static void refreshCollisionHelpers(Level level, BlockPos basePos, BlockState baseState) {
        clearCollisionHelpers(level, basePos);

        if (!(baseState.getBlock() instanceof CopycatHoodBlock hoodBlock) || !hoodBlock.isBaseBlock() || !baseState.getValue(OPEN)) {
            return;
        }

        int hoodLength = getHoodLength(level, basePos, baseState);
        if (hoodLength <= 0) {
            return;
        }

        Set<BlockPos> hoodBlocks = getHoodPositions(basePos, baseState, hoodLength);
        for (BlockPos helperPos : collectOpenCollisionCells(basePos, baseState, hoodLength)) {
            if (hoodBlocks.contains(helperPos)) {
                continue;
            }

            BlockState existingState = level.getBlockState(helperPos);
            if (existingState.getBlock() == ModBlocks.HOOD_COLLISION.get()) {
                if (level.getBlockEntity(helperPos) instanceof HoodCollisionBlockEntity helperBe) {
                    helperBe.setOwnerBasePos(basePos);
                }
                continue;
            }

            if (!existingState.isAir()) {
                continue;
            }

            if (level.setBlock(helperPos, ModBlocks.HOOD_COLLISION.get().defaultBlockState(), Block.UPDATE_ALL)
                    && level.getBlockEntity(helperPos) instanceof HoodCollisionBlockEntity helperBe) {
                helperBe.setOwnerBasePos(basePos);
            }
        }
    }

    private static void clearCollisionHelpers(Level level, BlockPos basePos) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int x = -HELPER_SCAN_HORIZONTAL; x <= HELPER_SCAN_HORIZONTAL; x++) {
            for (int y = -1; y <= HELPER_SCAN_VERTICAL; y++) {
                for (int z = -HELPER_SCAN_HORIZONTAL; z <= HELPER_SCAN_HORIZONTAL; z++) {
                    cursor.set(basePos.getX() + x, basePos.getY() + y, basePos.getZ() + z);
                    if (level.getBlockState(cursor).getBlock() != ModBlocks.HOOD_COLLISION.get()) {
                        continue;
                    }

                    if (level.getBlockEntity(cursor) instanceof HoodCollisionBlockEntity helperBe
                            && basePos.equals(helperBe.getOwnerBasePos())) {
                        level.removeBlock(cursor, false);
                    }
                }
            }
        }
    }

    private void syncHoodComponent(Level level, Set<BlockPos> hoodComponent, BlockState originState, boolean targetOpen) {
        for (BlockPos connectedPos : hoodComponent) {
            BlockState connectedState = level.getBlockState(connectedPos);
            if (!isLinkedHood(originState, connectedState) || connectedState.getValue(OPEN) == targetOpen) {
                continue;
            }

            level.setBlock(connectedPos, connectedState.setValue(OPEN, targetOpen), Block.UPDATE_CLIENTS);
            if (connectedState.getValue(WATERLOGGED)) {
                level.scheduleTick(connectedPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            }
        }
    }

    private Set<BlockPos> collectHoodComponent(Level level, BlockPos originPos, BlockState originState) {
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();

        BlockPos immutableOrigin = originPos.immutable();
        visited.add(immutableOrigin);
        queue.add(immutableOrigin);

        while (!queue.isEmpty() && visited.size() < MAX_HOOD_BLOCKS) {
            BlockPos currentPos = queue.removeFirst();

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos nextPos = currentPos.relative(direction);
                if (visited.contains(nextPos)) {
                    continue;
                }

                BlockState nextState = level.getBlockState(nextPos);
                if (!isLinkedHood(originState, nextState)) {
                    continue;
                }

                BlockPos immutableNext = nextPos.immutable();
                visited.add(immutableNext);
                queue.addLast(immutableNext);

                if (visited.size() >= MAX_HOOD_BLOCKS) {
                    break;
                }
            }
        }

        return visited;
    }

    private boolean hasBaseBlock(Level level, Set<BlockPos> hoodComponent) {
        for (BlockPos hoodPos : hoodComponent) {
            BlockState hoodState = level.getBlockState(hoodPos);
            if (hoodState.getBlock() instanceof CopycatHoodBlock hoodBlock && hoodBlock.isBaseBlock()) {
                return true;
            }
        }

        return false;
    }

    private boolean hasPoweredBlock(Level level, Set<BlockPos> hoodComponent) {
        for (BlockPos hoodPos : hoodComponent) {
            if (level.hasNeighborSignal(hoodPos)) {
                return true;
            }
        }

        return false;
    }

    private static int getHoodLength(BlockGetter level, BlockPos basePos, BlockState baseState) {
        Direction forwards = baseState.getValue(FACING);
        BlockPos currentPos = basePos;
        int length = 0;

        for (int i = 0; i < MAX_HOOD_BLOCKS; i++) {
            if (!isLinkedHood(baseState, level.getBlockState(currentPos))) {
                break;
            }

            length++;
            currentPos = currentPos.relative(forwards);
        }

        return length;
    }

    private static Set<BlockPos> getHoodPositions(BlockPos basePos, BlockState baseState, int hoodLength) {
        Set<BlockPos> positions = new HashSet<>();
        Direction forwards = baseState.getValue(FACING);

        for (int index = 0; index < hoodLength; index++) {
            positions.add(basePos.relative(forwards, index).immutable());
        }

        return positions;
    }

    private static Set<BlockPos> collectOpenCollisionCells(BlockPos basePos, BlockState baseState, int hoodLength) {
        Set<BlockPos> cells = new HashSet<>();

        for (int segmentIndex = 0; segmentIndex < hoodLength; segmentIndex++) {
            AABB worldBounds = getWorldSegmentBounds(basePos, baseState, segmentIndex).inflate(OPEN_SHAPE_PADDING);
            int minX = (int) Math.floor(worldBounds.minX);
            int minY = (int) Math.floor(worldBounds.minY);
            int minZ = (int) Math.floor(worldBounds.minZ);
            int maxX = (int) Math.floor(worldBounds.maxX - SHAPE_EPSILON);
            int maxY = (int) Math.floor(worldBounds.maxY - SHAPE_EPSILON);
            int maxZ = (int) Math.floor(worldBounds.maxZ - SHAPE_EPSILON);

            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        AABB cellBounds = new AABB(x, y, z, x + 1.0D, y + 1.0D, z + 1.0D);
                        if (worldBounds.intersects(cellBounds)) {
                            cells.add(new BlockPos(x, y, z));
                        }
                    }
                }
            }
        }

        return cells;
    }

    private static boolean isLinkedHood(BlockState originState, BlockState candidateState) {
        return candidateState.getBlock() instanceof CopycatHoodBlock
                && candidateState.getValue(FACING) == originState.getValue(FACING)
                && candidateState.getValue(HALF) == originState.getValue(HALF);
    }

    private static VoxelShape getAnimatedHoodShape(BlockGetter level, BlockPos pos, BlockState state) {
        float progress = getAnimationProgress(level, pos, state);
        if (progress <= SHAPE_EPSILON) {
            return getClosedHoodShape(state);
        }

        if (progress < OPEN_SHAPE_PROGRESS) {
            return getClosedHoodShape(state);
        }

        return getOpenSegmentShape(state, distanceToBase(level, pos, state));
    }

    private static VoxelShape getOpenSegmentShape(BlockState state, int segmentIndex) {
        OpenShapeKey key = new OpenShapeKey(state.getValue(FACING), state.getValue(HALF), segmentIndex);
        return OPEN_SHAPE_CACHE.computeIfAbsent(key, CopycatHoodBlock::buildOpenSegmentShape);
    }

    private static VoxelShape buildOpenSegmentShape(OpenShapeKey key) {
        double minY = key.half() == Half.TOP ? 13.0D / 16.0D : 0.0D;
        double maxY = minY + 3.0D / 16.0D;
        BlockState state = defaultStateForShape(key.facing(), key.half());
        AABB bounds = getSegmentBounds(state, key.segmentIndex(), OPEN_ANGLE_RADIANS, minY, maxY).inflate(OPEN_SHAPE_PADDING);
        if (bounds.getXsize() < SHAPE_EPSILON || bounds.getYsize() < SHAPE_EPSILON || bounds.getZsize() < SHAPE_EPSILON) {
            return getClosedHoodShape(state);
        }

        return Shapes.create(bounds);
    }

    private static VoxelShape buildOpenCollisionCellShape(CollisionCellKey key) {
        BlockState state = defaultStateForShape(key.facing(), key.half());
        AABB cellBounds = new AABB(key.relativeX(), key.relativeY(), key.relativeZ(),
                key.relativeX() + 1.0D, key.relativeY() + 1.0D, key.relativeZ() + 1.0D);
        VoxelShape shape = Shapes.empty();

        for (int segmentIndex = 0; segmentIndex < key.hoodLength(); segmentIndex++) {
            AABB worldBounds = getBaseSegmentBounds(state, segmentIndex, OPEN_ANGLE_RADIANS).inflate(OPEN_SHAPE_PADDING);
            if (!worldBounds.intersects(cellBounds)) {
                continue;
            }

            AABB localBounds = worldBounds.intersect(cellBounds).move(-key.relativeX(), -key.relativeY(), -key.relativeZ());
            if (localBounds.getXsize() < SHAPE_EPSILON || localBounds.getYsize() < SHAPE_EPSILON || localBounds.getZsize() < SHAPE_EPSILON) {
                continue;
            }

            shape = Shapes.or(shape, Shapes.create(localBounds));
        }

        return shape.optimize();
    }

    private static AABB getWorldSegmentBounds(BlockPos basePos, BlockState baseState, int segmentIndex) {
        return getBaseSegmentBounds(baseState, segmentIndex, OPEN_ANGLE_RADIANS)
                .move(basePos.getX(), basePos.getY(), basePos.getZ());
    }

    private static AABB getBaseSegmentBounds(BlockState state, int segmentIndex, double angleRadians) {
        double minY = state.getValue(HALF) == Half.TOP ? 13.0D / 16.0D : 0.0D;
        double maxY = minY + 3.0D / 16.0D;
        double minX = Double.POSITIVE_INFINITY;
        double minYOut = Double.POSITIVE_INFINITY;
        double minZOut = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxYOut = Double.NEGATIVE_INFINITY;
        double maxZOut = Double.NEGATIVE_INFINITY;

        for (double x : new double[]{0.0D, 1.0D}) {
            for (double y : new double[]{minY, maxY}) {
                for (double z : new double[]{0.0D, 1.0D}) {
                    Vec3 point = transformBaseHoodPoint(state, segmentIndex, angleRadians, x, y, z);
                    minX = Math.min(minX, point.x);
                    minYOut = Math.min(minYOut, point.y);
                    minZOut = Math.min(minZOut, point.z);
                    maxX = Math.max(maxX, point.x);
                    maxYOut = Math.max(maxYOut, point.y);
                    maxZOut = Math.max(maxZOut, point.z);
                }
            }
        }

        return new AABB(minX, minYOut, minZOut, maxX, maxYOut, maxZOut);
    }

    private static AABB getSegmentBounds(BlockState state,
                                         int segmentIndex,
                                         double angleRadians,
                                         double minY,
                                         double maxY) {
        double minX = Double.POSITIVE_INFINITY;
        double minYOut = Double.POSITIVE_INFINITY;
        double minZOut = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxYOut = Double.NEGATIVE_INFINITY;
        double maxZOut = Double.NEGATIVE_INFINITY;

        for (double x : new double[]{0.0D, 1.0D}) {
            for (double y : new double[]{minY, maxY}) {
                for (double z : new double[]{0.0D, 1.0D}) {
                    Vec3 point = transformHoodPoint(state, segmentIndex, angleRadians, x, y, z);
                    minX = Math.min(minX, point.x);
                    minYOut = Math.min(minYOut, point.y);
                    minZOut = Math.min(minZOut, point.z);
                    maxX = Math.max(maxX, point.x);
                    maxYOut = Math.max(maxYOut, point.y);
                    maxZOut = Math.max(maxZOut, point.z);
                }
            }
        }

        return new AABB(minX, minYOut, minZOut, maxX, maxYOut, maxZOut);
    }

    private static Vec3 transformBaseHoodPoint(BlockState state,
                                               int segmentIndex,
                                               double angleRadians,
                                               double x,
                                               double y,
                                               double z) {
        double pivotY = getPivotY(state);
        double cos = Math.cos(angleRadians);
        double sin = Math.sin(angleRadians);
        double hoodZ = z + segmentIndex;
        double relativeY = y - pivotY;
        double rotatedY = relativeY * cos - hoodZ * sin + pivotY;
        double rotatedZ = relativeY * sin + hoodZ * cos;

        double centeredX = x - 0.5D;
        double centeredZ = rotatedZ - 0.5D;
        double yaw = Math.toRadians(getFacingRotationDegrees(state.getValue(FACING)));
        double cosYaw = Math.cos(yaw);
        double sinYaw = Math.sin(yaw);

        double worldX = centeredX * cosYaw + centeredZ * sinYaw + 0.5D;
        double worldZ = -centeredX * sinYaw + centeredZ * cosYaw + 0.5D;
        return new Vec3(worldX, rotatedY, worldZ);
    }

    private static Vec3 transformHoodPoint(BlockState state,
                                           int segmentIndex,
                                           double angleRadians,
                                           double x,
                                           double y,
                                           double z) {
        Vec3 point = transformBaseHoodPoint(state, segmentIndex, angleRadians, x, y, z);
        Direction forwards = state.getValue(FACING);
        return point.subtract(forwards.getStepX() * segmentIndex, 0.0D, forwards.getStepZ() * segmentIndex);
    }

    private static VoxelShape getClosedHoodShape(BlockState state) {
        return state.getValue(HALF) == Half.TOP ? TOP_AABB : BOTTOM_AABB;
    }

    private static BlockState defaultStateForShape(Direction facing, Half half) {
        return net.minecraft.world.level.block.Blocks.OAK_TRAPDOOR.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(HALF, half)
                .setValue(OPEN, false)
                .setValue(POWERED, false)
                .setValue(WATERLOGGED, false);
    }

    private record OpenShapeKey(Direction facing, Half half, int segmentIndex) {
    }

    private record CollisionCellKey(Direction facing, Half half, int hoodLength, int relativeX, int relativeY, int relativeZ) {
    }
}
