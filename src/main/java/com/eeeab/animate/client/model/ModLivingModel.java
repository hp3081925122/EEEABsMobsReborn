package com.eeeab.animate.client.model;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Function;

/**
 * 生物骨骼动画模型基类（使用 EEEABLivingRenderState）
 */
public abstract class ModLivingModel<E extends LivingEntity> extends ModHierarchicalModel<E, EEEABLivingRenderState<E>> {
    protected ModLivingModel(ModelPart root) {
        super(root);
    }

    protected ModLivingModel(ModelPart root, Function<Identifier, RenderType> renderType) {
        super(root, renderType);
    }
}
