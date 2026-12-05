package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.eeeab.animate.client.util.ModelPartUtils;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelGulingSentinelHeavy;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.layer.LayerBreath;
import com.eeeab.eeeabsmobs.client.render.layer.LayerGlow;
import com.eeeab.eeeabsmobs.server.entity.mob.relicron.EntityGulingSentinelHeavy;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class RenderGulingSentinelHeavy extends ModMobRenderer<EntityGulingSentinelHeavy, ModelGulingSentinelHeavy> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/heavy/guling_sentinel_heavy.png");
    private static final Identifier GLOW_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/heavy/guling_sentinel_heavy_glow.png");
    private static final Identifier HOT_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/heavy/guling_sentinel_heavy_hot.png");
    private static final String[] RIGHT_FINGER = new String[]{"upper", "body", "rightArm", "rightHand", "finger1"};
    private static final String[] LEFT_FINGER = new String[]{"upper", "body", "leftArm", "leftHand", "finger4"};

    public RenderGulingSentinelHeavy(EntityRendererProvider.Context context) {
        super(context, new ModelGulingSentinelHeavy(context.bakeLayer(ModModelLayer.GULING_SENTINEL_HEAVY)), 1.2F);
        this.addLayer(new LayerBreath<>(this, GLOW_LAYER, 0.05F,
                e -> e.isGlow() && e.getAnimation() != EntityGulingSentinelHeavy.ACTIVE_ANIMATION && e.getAnimation() != EntityGulingSentinelHeavy.ELECTROMAGNETIC_ANIMATION,
                0.075F));
        this.addLayer(new LayerGlow<>(this, GLOW_LAYER, (entity, partialTicks) -> {
            float timer = entity.glowControlled.getPrevTimer();
            if (entity.getAnimation() == EntityGulingSentinelHeavy.ELECTROMAGNETIC_ANIMATION) {
                timer += entity.electromagneticConControlled.getTimer();
            }
            return Math.min(timer * 0.05F, 1F);
        }));
        this.addLayer(new LayerGlow<>(this, HOT_LAYER, (entity, partialTicks) -> entity.hotControlled.getAnimationFraction(partialTicks)) {
            @Override
            protected RenderType getRenderType(EntityGulingSentinelHeavy entity) {
                return RenderTypes.entityTranslucentEmissive(this.location);
            }
        });
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(EEEABLivingRenderState<EntityGulingSentinelHeavy> state) {
        return TEXTURE;
    }

    @Override
    public void submit(EEEABLivingRenderState<EntityGulingSentinelHeavy> state, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, matrixStack, collector, camera);
        EntityGulingSentinelHeavy entity = state.entity;
        if (entity != null && !entity.hotControlled.isStop() && entity.hand != null && entity.hand.length >= 2) {
            this.model.setupAnim(state);
            entity.hand[0] = ModelPartUtils.getWorldPosition(entity, entity.yBodyRot, this.model.root(), LEFT_FINGER);
            entity.hand[1] = ModelPartUtils.getWorldPosition(entity, entity.yBodyRot, this.model.root(), RIGHT_FINGER);
        }
    }
}
