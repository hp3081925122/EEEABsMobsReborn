package com.eeeab.animate.client.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

/**
 * 非生物/特效实体通用渲染状态
 */
public class EEEABEntityRenderState<E extends Entity> extends EntityRenderState implements EntityHolderRenderState<E> {
    public E entity;
    public float yRot;
    public float xRot;

    @Override
    public E getEntity() {
        return this.entity;
    }

    @Override
    public float getPartialTick() {
        return this.partialTick;
    }
}
