package com.eeeab.eeeabsmobs.client.render.layer;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.server.entity.mob.GlowEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * 生物发光图层
 *
 * @param <T> 实体
 * @param <M> 实体模型
 * @see GlowEntity
 */
public class LayerGlow<T extends LivingEntity & GlowEntity, M extends EntityModel<EEEABLivingRenderState<T>>> extends RenderLayer<EEEABLivingRenderState<T>, M> {
    protected final Identifier location;
    protected final ConditionPredicate<T> predicate;
    protected final GlowAmountSupplier<T> supplier;
    protected final boolean overlayTexture;

    public LayerGlow(RenderLayerParent<EEEABLivingRenderState<T>, M> renderLayerParent, Identifier location) {
        this(renderLayerParent, location, GlowEntity::isGlow, (entity, partialTicks) -> 1, false);
    }

    public LayerGlow(RenderLayerParent<EEEABLivingRenderState<T>, M> renderLayerParent, Identifier location, float brightness) {
        this(renderLayerParent, location, GlowEntity::isGlow, (entity, partialTicks) -> brightness, false);
    }

    public LayerGlow(RenderLayerParent<EEEABLivingRenderState<T>, M> renderLayerParent, Identifier location, float brightness, ConditionPredicate<T> predicate) {
        this(renderLayerParent, location, predicate, (entity, partialTicks) -> brightness, false);
    }

    public LayerGlow(RenderLayerParent<EEEABLivingRenderState<T>, M> renderLayerParent, Identifier location, GlowAmountSupplier<T> supplier) {
        this(renderLayerParent, location, GlowEntity::isGlow, supplier, false);
    }

    public LayerGlow(RenderLayerParent<EEEABLivingRenderState<T>, M> renderLayerParent, Identifier location, ConditionPredicate<T> predicate, GlowAmountSupplier<T> supplier) {
        this(renderLayerParent, location, predicate, supplier, false);
    }

    public LayerGlow(RenderLayerParent<EEEABLivingRenderState<T>, M> renderLayerParent, Identifier location, ConditionPredicate<T> predicate, GlowAmountSupplier<T> supplier, boolean overlayTexture) {
        super(renderLayerParent);
        this.location = location;
        this.predicate = predicate;
        this.overlayTexture = overlayTexture;
        this.supplier = supplier;
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int packedLightIn, EEEABLivingRenderState<T> state, float netHeadYaw, float headPitch) {
        T entity = state.entity;
        if (entity != null && predicate.test(entity)) {
            float brightness = this.supplier.get(entity, state.partialTick);
            if (brightness > 0.001F) {
                RenderType renderType = getRenderType(entity);
                float alpha = (renderType == ModRenderType.getAdditiveEyes(this.location)) ? 1.0F : brightness;
                this.submitLayer(state, entity, stack, collector, renderType, packedLightIn, brightness, brightness, brightness, alpha);
            }
        }
    }

    protected void submitLayer(EEEABLivingRenderState<T> state, T entity, PoseStack stack, SubmitNodeCollector collector, RenderType renderType, int packedLightIn, float r, float g, float b, float alpha) {
        int overlay = overlayTexture ? LivingEntityRenderer.getOverlayCoords(state, 0F) : OverlayTexture.NO_OVERLAY;
        int color = ARGB.colorFromFloat(
                Mth.clamp(alpha, 0F, 1F),
                Mth.clamp(r, 0F, 1F),
                Mth.clamp(g, 0F, 1F),
                Mth.clamp(b, 0F, 1F)
        );
        collector.order(1).submitModel(this.getParentModel(), state, stack, renderType, packedLightIn, overlay, color, null, state.outlineColor, null);
    }

    /**
     * 获取渲染图层的类型
     *
     * @param entity 实体
     * @return 渲染类型
     */
    protected RenderType getRenderType(T entity) {
        return ModRenderType.getAdditiveEyes(this.location);
    }

    @FunctionalInterface
    public interface ConditionPredicate<T> {
        /**
         * 渲染发光图层条件
         */
        boolean test(T t);
    }

    @FunctionalInterface
    public interface GlowAmountSupplier<T> {
        /**
         * 渲染亮度提供
         */
        float get(T t, float partialTicks);
    }
}
