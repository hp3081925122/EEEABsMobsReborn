package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.effect.ModelPulsedGrenade;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.server.entity.effect.projectile.EntityPulsedGrenade;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class RenderPulsedGrenade extends EntityRenderer<EntityPulsedGrenade, EEEABEntityRenderState<EntityPulsedGrenade>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/pulsed_grenade.png");
    private final ModelPulsedGrenade model;

    public RenderPulsedGrenade(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ModelPulsedGrenade(context.bakeLayer(ModModelLayer.PULSED_GRENADE));
    }

    @Override
    public EEEABEntityRenderState<EntityPulsedGrenade> createRenderState() {
        return new EEEABEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EntityPulsedGrenade entity, EEEABEntityRenderState<EntityPulsedGrenade> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        state.yRot = entity.getViewYRot(partialTick);
        state.xRot = ((float) entity.tickCount + partialTick) * Math.min(30, entity.tickCount * 2);
    }

    @Override
    public void submit(EEEABEntityRenderState<EntityPulsedGrenade> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.translate(0F, 0.5F, 0F);
        collector.submitModel(this.model, state, poseStack, ModRenderType.getGlowingEffect(TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor, null);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
