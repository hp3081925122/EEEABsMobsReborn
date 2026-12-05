package com.eeeab.eeeabsmobs.client.render.block;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.block.SlidingDoorModel;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.server.block.BlockSlidingDoor;
import com.eeeab.eeeabsmobs.server.entity.block.EntitySlidingDoorBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RenderSlidingDoor implements BlockEntityRenderer<EntitySlidingDoorBlock, RenderSlidingDoor.SlidingDoorRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/block/sliding_door.png");
    private static final Identifier UNLOCK_TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/block/sliding_door_unlock.png");
    private final SlidingDoorModel model;

    public RenderSlidingDoor(BlockEntityRendererProvider.Context context) {
        model = new SlidingDoorModel(context.bakeLayer(ModModelLayer.SLIDING_DOOR));
    }

    @Override
    public SlidingDoorRenderState createRenderState() {
        return new SlidingDoorRenderState();
    }

    @Override
    public void extractRenderState(EntitySlidingDoorBlock blockEntity, SlidingDoorRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        state.be = blockEntity;
        state.doorState = blockEntity.getBlockState();
        state.partialTick = partialTicks;
    }

    @Override
    public AABB getRenderBoundingBox(EntitySlidingDoorBlock be) {
        AABB aabb = new AABB(be.getBlockPos());
        Direction facing = be.facing != null ? be.facing : Direction.NORTH;
        aabb = aabb.expandTowards(new Vec3(facing.getClockWise().step()));
        aabb = aabb.expandTowards(new Vec3(facing.getCounterClockWise().step()));
        return aabb.expandTowards(0, 3, 0);
    }

    @Override
    public void submit(SlidingDoorRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        BlockState blockState = state.doorState;
        EntitySlidingDoorBlock be = state.be;
        if (be == null || !(blockState.getBlock() instanceof BlockSlidingDoor)) return;
        if (blockState.getValue(BlockSlidingDoor.PART) == BlockSlidingDoor.Part.CENTER && blockState.getValue(BlockSlidingDoor.Y_OFFSET) == 0) {
            poseStack.pushPose();
            Direction facing = blockState.getValue(BlockSlidingDoor.FACING);
            boolean locked = blockState.getValue(BlockSlidingDoor.LOCKED);
            if (!(facing == Direction.UP || facing == Direction.DOWN)) {
                poseStack.translate(0.5F, 1.501F, 0.5F);
            }
            poseStack.mulPose(facing.getRotation());
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            int lightCoords = state.lightCoords;
            float partialTick = state.partialTick;
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(locked ? TEXTURE : UNLOCK_TEXTURE), (pose, consumer) -> {
                PoseStack localStack = new PoseStack();
                localStack.last().pose().set(pose.pose());
                localStack.last().normal().set(pose.normal());
                this.model.animate(be, partialTick);
                this.model.renderToBuffer(localStack, consumer, lightCoords, OverlayTexture.NO_OVERLAY, -1);
            });
            poseStack.popPose();
        }
    }

    public static class SlidingDoorRenderState extends BlockEntityRenderState {
        public EntitySlidingDoorBlock be;
        public BlockState doorState;
        public float partialTick;
    }
}
