package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.render.FlatTextureRenderer;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityCrimsonCrack;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class RenderCrimsonCrack extends FlatTextureRenderer<EntityCrimsonCrack, EEEABEntityRenderState<EntityCrimsonCrack>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/crimson_crack.png");
    private static final float TEXTURE_WIDTH = 256;
    private static final float TEXTURE_HEIGHT = 32;

    public RenderCrimsonCrack(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected boolean affectedByCulling(EntityCrimsonCrack entity) {
        return false;
    }

    @Override
    public EEEABEntityRenderState<EntityCrimsonCrack> createRenderState() {
        return new EEEABEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EntityCrimsonCrack entity, EEEABEntityRenderState<EntityCrimsonCrack> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
    }

    @Override
    public void submit(EEEABEntityRenderState<EntityCrimsonCrack> state, PoseStack matrixStackIn, SubmitNodeCollector collector, CameraRenderState camera) {
        EntityCrimsonCrack crack = state.entity;
        if (crack == null) return;
        float alpha = crack.displayControlled.getAnimationFraction();
        float minU = 32F / TEXTURE_WIDTH * crack.getPhase();
        float minV = 0;
        float maxU = minU + 32F / TEXTURE_WIDTH;
        float maxV = minV + 32F / TEXTURE_HEIGHT;
        int packedLight = state.lightCoords;
        matrixStackIn.pushPose();
        matrixStackIn.mulPose(camera.orientation);
        // 保持面向镜头，避免水平镜像翻转
        matrixStackIn.scale(1.5F, -1.5F, 1.5F);
        collector.submitCustomGeometry(matrixStackIn, ModRenderType.getGlowingEffect(TEXTURE),
                (pose, consumer) -> renderFlatQuad(pose, consumer, packedLight, alpha, minU, minV, maxU, maxV, 1F, Quad.XY));
        matrixStackIn.popPose();
    }
}
