package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.world.entity.Mob;

/**
 * 模组生物渲染器通用基类（统一提取 EEEABLivingRenderState 与 ArmedEntityRenderState）
 */
public abstract class ModMobRenderer<T extends Mob, M extends EntityModel<EEEABLivingRenderState<T>>> extends MobRenderer<T, EEEABLivingRenderState<T>, M> {
    protected ModMobRenderer(EntityRendererProvider.Context context, M model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Override
    public EEEABLivingRenderState<T> createRenderState() {
        return new EEEABLivingRenderState<>();
    }

    @Override
    public void extractRenderState(T entity, EEEABLivingRenderState<T> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTick);
    }
}
