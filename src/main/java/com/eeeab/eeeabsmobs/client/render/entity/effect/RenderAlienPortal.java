package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.render.FlatTextureRenderer;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityAlienPortal;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class RenderAlienPortal extends FlatTextureRenderer<EntityAlienPortal, EEEABEntityRenderState<EntityAlienPortal>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/alien_portal.png");
    private static final float TEXTURE_WIDTH = 320;
    private static final float TEXTURE_HEIGHT = 64;
    private static final float SIZE = 1.9F;

    public RenderAlienPortal(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected boolean affectedByCulling(EntityAlienPortal entity) {
        return false;
    }

    @Override
    public EEEABEntityRenderState<EntityAlienPortal> createRenderState() {
        return new EEEABEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EntityAlienPortal entity, EEEABEntityRenderState<EntityAlienPortal> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
    }

    @Override
    public void submit(EEEABEntityRenderState<EntityAlienPortal> state, PoseStack matrixStackIn, SubmitNodeCollector collector, CameraRenderState camera) {
        EntityAlienPortal portal = state.entity;
        if (portal == null) return;
        float minU = 64F / TEXTURE_WIDTH * portal.getPhase();
        float minV = 0;
        float maxU = minU + 64F / TEXTURE_WIDTH;
        float maxV = minV + 64F / TEXTURE_HEIGHT;
        int packedLight = state.lightCoords;
        matrixStackIn.pushPose();
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(90.0F - portal.getYRot()));
        matrixStackIn.translate(0.0, 0.001F, 0.0);
        matrixStackIn.scale(-SIZE, -SIZE, -SIZE);
        collector.submitCustomGeometry(matrixStackIn, ModRenderType.getGlowingEffect(TEXTURE),
                (pose, consumer) -> renderFlatQuad(pose, consumer, packedLight, 1F, minU, minV, maxU, maxV, SIZE, Quad.XZ));
        matrixStackIn.popPose();
    }
}
