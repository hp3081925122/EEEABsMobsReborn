package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelTester;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.layer.LayerOuter;
import com.eeeab.eeeabsmobs.server.entity.mob.EntityTester;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class RenderTester extends ModMobRenderer<EntityTester, ModelTester> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/tester.png");
    private static final Identifier LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/tester_plains.png");

    public RenderTester(EntityRendererProvider.Context context) {
        super(context, new ModelTester(context.bakeLayer(ModModelLayer.TESTER)), 0.3F);
        this.addLayer(new LayerOuter<>(this, LAYER));
    }

    @Override
    public Identifier getTextureLocation(EEEABLivingRenderState<EntityTester> state) {
        return TEXTURE;
    }

    @Override
    protected boolean shouldShowName(EntityTester entity, double distanceToCameraSq) {
        return distanceToCameraSq < 4096.0;
    }

    @Override
    protected @Nullable Component getNameTag(EntityTester entity) {
        return entity.getDamage();
    }
}
