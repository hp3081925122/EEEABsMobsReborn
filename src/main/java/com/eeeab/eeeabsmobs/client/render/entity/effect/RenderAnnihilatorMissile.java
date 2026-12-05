package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.effect.ModelAnnihilatorMissile;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.server.entity.effect.projectile.EntityAnnihilatorMissile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class RenderAnnihilatorMissile extends EntityRenderer<EntityAnnihilatorMissile, EEEABEntityRenderState<EntityAnnihilatorMissile>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/annihilator_missile.png");
    private final ModelAnnihilatorMissile model;

    public RenderAnnihilatorMissile(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ModelAnnihilatorMissile(context.bakeLayer(ModModelLayer.ANNIHILATOR_MISSILE));
    }

    @Override
    public EEEABEntityRenderState<EntityAnnihilatorMissile> createRenderState() {
        return new EEEABEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EntityAnnihilatorMissile entity, EEEABEntityRenderState<EntityAnnihilatorMissile> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        state.yRot = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        state.xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
    }

    @Override
    protected int getBlockLightLevel(EntityAnnihilatorMissile entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(EEEABEntityRenderState<EntityAnnihilatorMissile> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        collector.submitModel(this.model, state, poseStack, this.model.renderType(TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor, null);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
