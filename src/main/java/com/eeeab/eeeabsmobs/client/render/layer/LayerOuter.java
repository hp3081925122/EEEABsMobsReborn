package com.eeeab.eeeabsmobs.client.render.layer;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * 生物模型外图层
 *
 * @param <T> 实体
 * @param <M> 实体模型
 */
public class LayerOuter<T extends LivingEntity, M extends EntityModel<EEEABLivingRenderState<T>>> extends RenderLayer<EEEABLivingRenderState<T>, M> {
    protected final Identifier resourceLocation;
    protected final OuterPredicate<T> predicate;
    protected final boolean overlayTexture;

    public LayerOuter(RenderLayerParent<EEEABLivingRenderState<T>, M> parent, Identifier resourceLocation) {
        this(parent, resourceLocation, true, t -> true);
    }

    public LayerOuter(RenderLayerParent<EEEABLivingRenderState<T>, M> parent, Identifier resourceLocation, boolean overlayTexture) {
        this(parent, resourceLocation, overlayTexture, t -> true);
    }

    public LayerOuter(RenderLayerParent<EEEABLivingRenderState<T>, M> parent, Identifier resourceLocation, boolean overlayTexture, OuterPredicate<T> predicate) {
        super(parent);
        this.resourceLocation = resourceLocation;
        this.overlayTexture = overlayTexture;
        this.predicate = predicate;
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int packedLightIn, EEEABLivingRenderState<T> state, float netHeadYaw, float headPitch) {
        T entity = state.entity;
        if (entity != null && predicate.outer(entity)) {
            int overlay = shouldUseOverlay(entity) ? LivingEntityRenderer.getOverlayCoords(state, 0F) : OverlayTexture.NO_OVERLAY;
            float alpha = Mth.clamp(getAlpha(entity, state.partialTick), 0F, 1F);
            int color = ARGB.colorFromFloat(alpha, alpha, alpha, alpha);
            collector.order(1).submitModel(getParentModel(), state, stack, RenderTypes.entityTranslucent(resourceLocation), packedLightIn, overlay, color, null, state.outlineColor, null);
        }
    }

    /**
     * 是否使用受击红闪覆盖层
     */
    protected boolean shouldUseOverlay(T entity) {
        return this.overlayTexture;
    }

    /**
     * 获取渲染图层透明度
     *
     * @param entity 实体
     * @return 透明度
     */
    protected float getAlpha(T entity, float partialTicks) {
        return 1F;
    }

    @FunctionalInterface
    public interface OuterPredicate<T> {
        /**
         * 渲染外图层条件
         */
        boolean outer(T t);
    }
}
