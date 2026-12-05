package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.effect.ModelBloodBall;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.server.entity.effect.projectile.EntityBloodBall;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class RendererBloodBall extends EntityRenderer<EntityBloodBall, EEEABEntityRenderState<EntityBloodBall>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/blood_ball.png");
    private final ModelBloodBall model;

    public RendererBloodBall(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ModelBloodBall(context.bakeLayer(ModModelLayer.BLOOD_BALL));
    }

    @Override
    public EEEABEntityRenderState<EntityBloodBall> createRenderState() {
        return new EEEABEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EntityBloodBall entity, EEEABEntityRenderState<EntityBloodBall> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        state.yRot = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
    }

    @Override
    public void submit(EEEABEntityRenderState<EntityBloodBall> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        EntityBloodBall entity = state.entity;
        if (entity == null) return;
        float partialTick = state.partialTick;
        float scale = 2F + entity.getPower() * 0.1F;
        float progress = entity.scaleControlled.getAnimationFraction(partialTick);
        float f = ((float) entity.tickCount + partialTick) * Mth.clamp(2F * progress, 0.1F, 1F);
        int packedLight = state.lightCoords;
        float yRot = state.yRot;

        poseStack.pushPose();
        poseStack.translate(0, 0.5F, 0);
        poseStack.scale(scale * progress, scale * progress, scale * progress);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(TEXTURE), (pose, vertexConsumer) -> {
            PoseStack localStack = new PoseStack();
            localStack.last().pose().set(pose.pose());
            localStack.last().normal().set(pose.normal());
            this.model.setupAnim(entity, 0, 0, 0, yRot, f);
            localStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(f * 0.1F) * 180.0F));
            this.model.ball_3.render(localStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
            localStack.mulPose(Axis.YP.rotationDegrees(Mth.sin(f * 0.1F) * 180.0F));
            this.model.ball_2.render(localStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
            localStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(f * 0.1F) * 180.0F));
            this.model.ball_1.render(localStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
