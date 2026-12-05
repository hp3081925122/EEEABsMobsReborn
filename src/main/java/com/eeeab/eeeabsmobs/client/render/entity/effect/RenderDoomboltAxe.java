package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.effect.ModelDoomboltAxe;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.server.entity.effect.projectile.EntityThrownDoomboltAxe;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;

public class RenderDoomboltAxe extends EntityRenderer<EntityThrownDoomboltAxe, EEEABEntityRenderState<EntityThrownDoomboltAxe>> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/item/doombolt_battleaxe.png");
    private final ModelDoomboltAxe model;

    public RenderDoomboltAxe(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.model = new ModelDoomboltAxe(pContext.bakeLayer(ModModelLayer.DOOMBOLT_AXE));
    }

    @Override
    public EEEABEntityRenderState<EntityThrownDoomboltAxe> createRenderState() {
        return new EEEABEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EntityThrownDoomboltAxe entity, EEEABEntityRenderState<EntityThrownDoomboltAxe> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        state.yRot = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        state.xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
    }

    @Override
    public void submit(EEEABEntityRenderState<EntityThrownDoomboltAxe> state, PoseStack pMatrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        pMatrixStack.pushPose();
        pMatrixStack.mulPose(Axis.YP.rotationDegrees(state.yRot - 90.0F));
        pMatrixStack.mulPose(Axis.ZP.rotationDegrees(state.xRot + 90.0F));
        collector.order(0).submitModel(this.model, Unit.INSTANCE, pMatrixStack, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        if (state.entity != null && state.entity.isFoil()) {
            collector.order(1).submitModel(
                    this.model,
                    Unit.INSTANCE,
                    pMatrixStack,
                    ItemFeatureRenderer.getFoilRenderType(this.model.renderType(TEXTURE), false),
                    state.lightCoords,
                    OverlayTexture.NO_OVERLAY,
                    state.outlineColor,
                    null
            );
        }
        pMatrixStack.popPose();
        super.submit(state, pMatrixStack, collector, camera);
    }
}
