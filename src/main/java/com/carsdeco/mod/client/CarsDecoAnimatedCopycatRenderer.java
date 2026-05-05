package com.carsdeco.mod.client;

import com.carsdeco.mod.content.CarsDecoAnimatedCopycatBlockEntity;
import com.carsdeco.mod.content.CopycatCarDoorBlock;
import com.carsdeco.mod.content.CopycatHoodBlock;
import com.carsdeco.mod.registry.ModBlocks;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.IKineticCopycatBlockRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;

public class CarsDecoAnimatedCopycatRenderer extends SafeBlockEntityRenderer<CarsDecoAnimatedCopycatBlockEntity> implements IKineticCopycatBlockRenderer {
    private static final float HOOD_OPEN_ANGLE = 70.0f;
    private static final float DOOR_OPEN_ANGLE = 90.0f;

    public CarsDecoAnimatedCopycatRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected void renderSafe(CarsDecoAnimatedCopycatBlockEntity be,
                              float partialTicks,
                              PoseStack ms,
                              MultiBufferSource buffer,
                              int light,
                              int overlay) {
        BlockState state = be.getBlockState();
        VertexConsumer vb = buffer.getBuffer(RenderType.translucentMovingBlock());

        if (state.getBlock() == ModBlocks.CAR_DOOR.get()) {
            renderCarDoor(be, state, partialTicks, ms, vb, light);
            return;
        }

        if (state.getBlock() instanceof CopycatHoodBlock) {
            renderHood(be, state, partialTicks, ms, vb, light);
        }
    }

    private void renderCarDoor(CarsDecoAnimatedCopycatBlockEntity be,
                               BlockState state,
                               float partialTicks,
                               PoseStack ms,
                               VertexConsumer vb,
                               int light) {
        Direction closedDirection = CopycatCarDoorBlock.getClosedDirection(state);
        boolean eastHinge = CopycatCarDoorBlock.usesEastHinge(state);
        float progress = be.animation().getValue(partialTicks);
        SuperByteBuffer model = getRotatedModel(CarsDecoPartialModels.CAR_DOOR, be);

        ms.pushPose();
        ms.translate(0.5, 0.0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-closedDirection.toYRot()));
        ms.translate(-0.5, 0.0, -0.5);
        if (progress > 0.0f) {
            float hingeX = eastHinge ? 1.0f : 0.0f;
            float hingeZ = 3.0f / 32.0f;
            float openDirection = eastHinge ? 1.0f : -1.0f;
            ms.translate(hingeX, 0.0f, hingeZ);
            ms.mulPose(Axis.YP.rotationDegrees(openDirection * progress * DOOR_OPEN_ANGLE));
            ms.translate(-hingeX, 0.0f, -hingeZ);
        }
        model.light(light).renderInto(ms, vb);
        ms.popPose();
    }

    private void renderHood(CarsDecoAnimatedCopycatBlockEntity be,
                            BlockState state,
                            float partialTicks,
                            PoseStack ms,
                            VertexConsumer vb,
                            int light) {
        if (be.getLevel() == null) {
            return;
        }

        Direction facing = state.getValue(TrapDoorBlock.FACING);
        int distanceToBase = CopycatHoodBlock.distanceToBase(be.getLevel(), be.getBlockPos(), state);
        float progress = CopycatHoodBlock.getAnimationProgress(be.getLevel(), be.getBlockPos(), state, partialTicks);
        double pivotY = CopycatHoodBlock.getPivotY(state);
        SuperByteBuffer model = getRotatedModel(CarsDecoPartialModels.HOOD, be);

        ms.pushPose();
        ms.translate(0.5, 0.0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(CopycatHoodBlock.getFacingRotationDegrees(facing)));
        ms.translate(-0.5, 0.0, -0.5);
        ms.translate(0.5, pivotY, -distanceToBase);
        ms.mulPose(Axis.XP.rotationDegrees(-progress * HOOD_OPEN_ANGLE));
        ms.translate(-0.5, -pivotY, distanceToBase);
        model.light(light).renderInto(ms, vb);
        ms.popPose();
    }
}
