package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelAbsImmortalSkeleton;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.layer.LayerGlow;
import com.eeeab.eeeabsmobs.client.render.layer.LayerVariantHolder;
import com.eeeab.eeeabsmobs.server.entity.mob.immortal.EntityAbsImmortalSkeleton;
import com.eeeab.eeeabsmobs.server.entity.mob.immortal.EntityAbsImmortalSkeleton.ClassType;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

import java.util.Map;

public class RenderAbsImmortalSkeleton extends ModMobRenderer<EntityAbsImmortalSkeleton, ModelAbsImmortalSkeleton> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_skeleton.png");
    private static final Identifier GLOW_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_skeleton_eyes.png");
    private static final Map<ClassType, Identifier> RESOURCE_LOCATION_MAP = ImmutableMap.of(
            ClassType.ARCHER, Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_skeleton/archer.png"),
            ClassType.KNIGHT, Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_skeleton/knight.png"),
            ClassType.MAGE, Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_skeleton/mage.png"),
            ClassType.WARRIOR, Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_skeleton/warrior.png")
    );

    public RenderAbsImmortalSkeleton(EntityRendererProvider.Context context) {
        super(context, new ModelAbsImmortalSkeleton(context.bakeLayer(ModModelLayer.IMMORTAL_SKELETON)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this));
        this.addLayer(new LayerGlow<>(this, GLOW_LAYER));
        this.addLayer(new LayerVariantHolder<>(this, RESOURCE_LOCATION_MAP, EntityAbsImmortalSkeleton::getVariant));
    }

    @Override
    protected void scale(EEEABLivingRenderState<EntityAbsImmortalSkeleton> state, PoseStack poseStack) {
        if (state.entity != null) {
            float scale = state.entity.getVariant().scale;
            poseStack.scale(scale, scale, scale);
        }
    }

    @Override
    public Identifier getTextureLocation(EEEABLivingRenderState<EntityAbsImmortalSkeleton> state) {
        return TEXTURE;
    }
}
