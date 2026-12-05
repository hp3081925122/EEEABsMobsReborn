package com.eeeab.eeeabsmobs.client.render.layer;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.function.Function;

/**
 * 生物变种图层
 *
 * @param <V> 变种标记
 * @param <T> 实体
 * @param <M> 实体模型
 */
public class LayerVariantHolder<V, T extends LivingEntity, M extends EntityModel<EEEABLivingRenderState<T>>> extends RenderLayer<EEEABLivingRenderState<T>, M> {
    private final Map<V, Identifier> locationMap;
    private final Function<T, V> variantGetter;

    public LayerVariantHolder(RenderLayerParent<EEEABLivingRenderState<T>, M> renderer, Map<V, Identifier> locationMap, Function<T, V> variantGetter) {
        super(renderer);
        this.locationMap = locationMap;
        this.variantGetter = variantGetter;
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int packedLightIn, EEEABLivingRenderState<T> state, float netHeadYaw, float headPitch) {
        T entity = state.entity;
        if (entity != null && !state.isInvisible) {
            Identifier resourcelocation = locationMap.get(variantGetter.apply(entity));
            if (resourcelocation == null) {
                return;
            }
            collector.order(1).submitModel(
                    this.getParentModel(),
                    state,
                    stack,
                    this.getRenderType(resourcelocation),
                    packedLightIn,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                    -1,
                    null,
                    state.outlineColor,
                    null
            );
        }
    }

    protected RenderType getRenderType(Identifier location) {
        return RenderTypes.entityTranslucent(location);
    }
}
