package com.eeeab.animate.client.model;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import java.util.function.Function;

/**
 * 非生物/特效骨骼动画模型基类（使用 EEEABEntityRenderState）
 */
public abstract class ModEntityModel<E extends Entity> extends ModHierarchicalModel<E, EEEABEntityRenderState<E>> {
    protected ModEntityModel(ModelPart root) {
        super(root);
    }

    protected ModEntityModel(ModelPart root, Function<Identifier, RenderType> renderType) {
        super(root, renderType);
    }
}
