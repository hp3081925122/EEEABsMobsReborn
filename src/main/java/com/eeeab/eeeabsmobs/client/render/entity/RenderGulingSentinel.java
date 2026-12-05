package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelGulingSentinel;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.layer.LayerCrackiness;
import com.eeeab.eeeabsmobs.client.render.layer.LayerGlow;
import com.eeeab.eeeabsmobs.server.entity.mob.CrackinessEntity;
import com.eeeab.eeeabsmobs.server.entity.mob.relicron.EntityGulingSentinel;
import com.google.common.collect.ImmutableMap;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class RenderGulingSentinel extends MobRenderer<EntityGulingSentinel, ModelGulingSentinel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/guling_sentinel.png");
    private static final ResourceLocation GLOW_LAYER = ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/guling_sentinel_eyes.png");
    private static final Map<CrackinessEntity.CrackinessType, ResourceLocation> RESOURCE_LOCATION_MAP = ImmutableMap.of(
            CrackinessEntity.CrackinessType.HIGH, ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/guling_sentinel_high.png"),
            CrackinessEntity.CrackinessType.MEDIUM, ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/guling_sentinel_medium.png"),
            CrackinessEntity.CrackinessType.LOW, ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/guling_sentinel_low.png")
    );

    public RenderGulingSentinel(EntityRendererProvider.Context context) {
        super(context, new ModelGulingSentinel(context.bakeLayer(ModModelLayer.GULING_SENTINEL)), 0.8F);
        this.addLayer(new LayerGlow<>(this, GLOW_LAYER));
        this.addLayer(new LayerCrackiness<>(this, RESOURCE_LOCATION_MAP));
    }

    @Override
    protected float getFlipDegrees(EntityGulingSentinel entity) {
        // 禁用死亡倒地翻转
        return 0;
    }

    @Override
    public ResourceLocation getTextureLocation(EntityGulingSentinel entity) {
        return TEXTURE;
    }
}
