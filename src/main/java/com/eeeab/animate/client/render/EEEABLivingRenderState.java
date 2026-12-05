package com.eeeab.animate.client.render;

import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

/**
 * 生物实体通用渲染状态（继承 ArmedEntityRenderState 以天然兼容原版手持物品渲染层）
 */
public class EEEABLivingRenderState<E extends LivingEntity> extends ArmedEntityRenderState implements EntityHolderRenderState<E> {
    public E entity;

    @Override
    public E getEntity() {
        return this.entity;
    }

    @Override
    public float getPartialTick() {
        return this.partialTick;
    }
}
