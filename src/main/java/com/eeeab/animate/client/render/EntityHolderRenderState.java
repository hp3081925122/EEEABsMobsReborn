package com.eeeab.animate.client.render;

import net.minecraft.world.entity.Entity;

/**
 * 携带当前帧实体引用与插值帧率的通用渲染状态接口
 */
public interface EntityHolderRenderState<E extends Entity> {
    E getEntity();

    float getPartialTick();
}
