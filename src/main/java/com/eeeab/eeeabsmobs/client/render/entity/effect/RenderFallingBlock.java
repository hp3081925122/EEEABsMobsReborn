package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.eeeabsmobs.server.entity.effect.EntityFallingBlock;
import com.eeeab.eeeabsmobs.server.handler.ModConfigHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.RenderShape;
import org.joml.Quaternionf;

public class RenderFallingBlock extends EntityRenderer<EntityFallingBlock, RenderFallingBlock.FallingBlockState> {
    public RenderFallingBlock(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public FallingBlockState createRenderState() {
        return new FallingBlockState();
    }

    @Override
    public void extractRenderState(EntityFallingBlock entity, FallingBlockState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        BlockPos pos = BlockPos.containing(entity.getX(), entity.getBoundingBox().maxY, entity.getZ());
        state.movingBlockRenderState.randomSeedPos = entity.blockPosition();
        state.movingBlockRenderState.blockPos = pos;
        state.movingBlockRenderState.blockState = entity.getBlockState();
        if (entity.level() instanceof ClientLevel clientLevel) {
            state.movingBlockRenderState.biome = clientLevel.getBiome(pos);
            state.movingBlockRenderState.cardinalLighting = clientLevel.cardinalLighting();
            state.movingBlockRenderState.lightEngine = clientLevel.getLightEngine();
        }
        state.mode = entity.getMode();
        state.interpAnimY = Mth.lerp(partialTick, entity.prevAnimY, entity.animY);
        state.quaternion.set(entity.getQuaternionf());
    }

    @Override
    public void submit(FallingBlockState state, PoseStack matrixStackIn, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!ModConfigHandler.CLIENT.enableFallingBlockRender.get()) return;
        if (state.movingBlockRenderState.blockState.getRenderShape() == RenderShape.INVISIBLE) return;
        matrixStackIn.pushPose();
        if (state.mode == EntityFallingBlock.FallingMoveType.OVERALL_MOVE) {
            matrixStackIn.translate(-0.5f, 0, -0.5f);
        } else {
            matrixStackIn.translate(0, 0.5f, 0);
            matrixStackIn.translate(0, state.interpAnimY, 0);
            if (state.mode == EntityFallingBlock.FallingMoveType.SIMULATE_RUPTURE) {
                matrixStackIn.mulPose(state.quaternion);
            }
            matrixStackIn.translate(0, -1, 0);
            matrixStackIn.translate(-0.5f, -0.5f, -0.5f);
        }
        collector.submitMovingBlock(matrixStackIn, state.movingBlockRenderState, state.outlineColor);
        matrixStackIn.popPose();
    }

    public static class FallingBlockState extends EntityRenderState {
        public final MovingBlockRenderState movingBlockRenderState = new MovingBlockRenderState();
        public EntityFallingBlock.FallingMoveType mode = EntityFallingBlock.FallingMoveType.OVERALL_MOVE;
        public float interpAnimY;
        public final Quaternionf quaternion = new Quaternionf();
    }
}
