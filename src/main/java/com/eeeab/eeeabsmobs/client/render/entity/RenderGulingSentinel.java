package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelGulingSentinel;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.layer.LayerCrackiness;
import com.eeeab.eeeabsmobs.client.render.layer.LayerGlow;
import com.eeeab.eeeabsmobs.server.entity.mob.CrackinessEntity;
import com.eeeab.eeeabsmobs.server.entity.mob.relicron.EntityGulingSentinel;
import com.google.common.collect.ImmutableMap;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

import java.util.Map;

public class RenderGulingSentinel extends ModMobRenderer<EntityGulingSentinel, ModelGulingSentinel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/guling_sentinel.png");
    private static final Identifier GLOW_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/guling_sentinel_eyes.png");
    private static final Map<CrackinessEntity.CrackinessType, Identifier> RESOURCE_LOCATION_MAP = ImmutableMap.of(
            CrackinessEntity.CrackinessType.HIGH, Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/guling_sentinel_high.png"),
            CrackinessEntity.CrackinessType.MEDIUM, Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/guling_sentinel_medium.png"),
            CrackinessEntity.CrackinessType.LOW, Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/guling_sentinel_low.png")
    );

    public RenderGulingSentinel(EntityRendererProvider.Context context) {
        super(context, new ModelGulingSentinel(context.bakeLayer(ModModelLayer.GULING_SENTINEL)), 0.8F);
        this.addLayer(new LayerGlow<>(this, GLOW_LAYER));
        this.addLayer(new LayerCrackiness<>(this, RESOURCE_LOCATION_MAP));
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(EEEABLivingRenderState<EntityGulingSentinel> state) {
        return TEXTURE;
    }
}
