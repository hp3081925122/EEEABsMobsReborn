package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.effect.ModelGuardianBlade;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityGuardianBlade;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public class RenderGuardianBlade extends EntityRenderer<EntityGuardianBlade, EEEABEntityRenderState<EntityGuardianBlade>> {
    private final ModelGuardianBlade model;
    private static final Identifier[] TEXTURES = new Identifier[6];

    public RenderGuardianBlade(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ModelGuardianBlade(context.bakeLayer(ModModelLayer.GUARDIAN_BLADE));
        for (int i = 0; i < TEXTURES.length; i++) {
            TEXTURES[i] = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/guardian_blade/index_" + (i + 1) + ".png");
        }
    }

    @Override
    public EEEABEntityRenderState<EntityGuardianBlade> createRenderState() {
        return new EEEABEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EntityGuardianBlade entity, EEEABEntityRenderState<EntityGuardianBlade> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
    }

    @Override
    public void submit(EEEABEntityRenderState<EntityGuardianBlade> state, PoseStack pPoseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        EntityGuardianBlade entity = state.entity;
        if (entity == null) return;
        pPoseStack.pushPose();
        pPoseStack.translate(0F, 1.5F, 0F);
        pPoseStack.scale(0.65F, -1.0F, -0.65F);
        float animationProgress = Math.min(entity.controlled.getAnimationFraction(state.partialTick) + 0.1F, 1F);
        float f = animationProgress > 0.5 ? 1.0F - (animationProgress - 0.5F) * 2.0F : 1.0F;
        pPoseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot()));
        float clamped = Mth.clamp(f, 0.0F, 1.0F);
        int color = ARGB.colorFromFloat(clamped, clamped, clamped, clamped);
        collector.submitModel(
                this.model,
                state,
                pPoseStack,
                ModRenderType.getGlowingCutOutEffect(getTextureLocation(entity)),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                color,
                null,
                state.outlineColor,
                null
        );
        pPoseStack.popPose();
        super.submit(state, pPoseStack, collector, camera);
    }

    public Identifier getTextureLocation(EntityGuardianBlade entity) {
        return TEXTURES[Mth.clamp((int) (entity.tickCount * 0.5 % TEXTURES.length), 0, TEXTURES.length - 1)];
    }

    @Override
    protected int getBlockLightLevel(EntityGuardianBlade entity, BlockPos pos) {
        return 15;
    }
}
