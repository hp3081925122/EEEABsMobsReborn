package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelMagicGolem;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.server.entity.mob.immortal.EntityMagicGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

public class RenderMagicGolem extends ModMobRenderer<EntityMagicGolem, ModelMagicGolem> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_golem.png");

    public RenderMagicGolem(EntityRendererProvider.Context context) {
        super(context, new ModelMagicGolem(context.bakeLayer(ModModelLayer.MAGIC_GOLEM)), 0.3f);
        this.addLayer(new ItemInHandLayer<>(this));
    }

    @Override
    protected void scale(EEEABLivingRenderState<EntityMagicGolem> state, PoseStack poseStack) {
        poseStack.scale(0.8F, 0.8F, 0.8F);
    }

    @Override
    public Identifier getTextureLocation(EEEABLivingRenderState<EntityMagicGolem> state) {
        return TEXTURE;
    }
}
