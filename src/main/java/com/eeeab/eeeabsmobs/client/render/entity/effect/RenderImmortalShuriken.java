package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.effect.ModelImmortalShuriken;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.server.entity.effect.projectile.EntityImmortalShuriken;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class RenderImmortalShuriken extends EntityRenderer<EntityImmortalShuriken, EEEABEntityRenderState<EntityImmortalShuriken>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/immortal_shuriken.png");
    private final ModelImmortalShuriken model;

    public RenderImmortalShuriken(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ModelImmortalShuriken(context.bakeLayer(ModModelLayer.IMMORTAL_SHURIKEN));
    }

    @Override
    public EEEABEntityRenderState<EntityImmortalShuriken> createRenderState() {
        return new EEEABEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EntityImmortalShuriken entity, EEEABEntityRenderState<EntityImmortalShuriken> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        state.yRot = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        state.xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
    }

    @Override
    public void submit(EEEABEntityRenderState<EntityImmortalShuriken> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0F, 0.93875F, 0F);
        poseStack.scale(-0.5F, -0.5F, 0.5F);
        collector.submitModel(
                this.model,
                state,
                poseStack,
                ModRenderType.getGlowingCutOutEffect(TEXTURE, false),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                -1,
                null,
                state.outlineColor,
                null
        );
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
