package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.eeeab.animate.client.util.ModelPartUtils;
import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.animate.server.animation.Animation;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelRelicAnnihilator;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.client.render.layer.LayerGlow;
import com.eeeab.eeeabsmobs.client.render.util.EntityAfterImageHelper;
import com.eeeab.eeeabsmobs.server.entity.mob.relicron.EntityRelicAnnihilator;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class RenderRelicAnnihilator extends ModMobRenderer<EntityRelicAnnihilator, ModelRelicAnnihilator> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/relic_annihilator.png");
    private static final Identifier EYE_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/relic_annihilator_eye.png");
    private static final Identifier GLOW_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/relic_annihilator_glow.png");
    private static final Identifier FLAME_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/relic_annihilator_exhaust.png");
    private static final String[] MUZZLE = new String[]{"upper", "leftArm", "leftHand", "muzzle"};
    private final EntityAfterImageHelper<EntityRelicAnnihilator> afterImageHelper;

    public RenderRelicAnnihilator(EntityRendererProvider.Context context) {
        super(context, new ModelRelicAnnihilator(context.bakeLayer(ModModelLayer.RELIC_ANNIHILATOR)), 1.3F);
        this.addLayer(new LayerGlow<>(this, EYE_LAYER, entity -> entity.isGlow() && !entity.isBlinded(), (entity, partialTicks) -> entity.glowControlled.getAnimationFraction(partialTicks)));
        this.addLayer(new LayerGlow<>(this, GLOW_LAYER, entity -> !entity.glowControlled.isStop(), (annihilator, partialTicks) -> annihilator.glowControlled.getAnimationFraction(partialTicks)));
        this.addLayer(new LayerGlow<>(this, FLAME_LAYER) {
            @Override
            protected RenderType getRenderType(EntityRelicAnnihilator entity) {
                return ModRenderType.getGlowingTranslucentEffect(location);
            }

            @Override
            protected void submitLayer(EEEABLivingRenderState<EntityRelicAnnihilator> state, EntityRelicAnnihilator entity, PoseStack stack, SubmitNodeCollector collector, RenderType renderType, int packedLightIn, float r, float g, float b, float alpha) {
                super.submitLayer(state, entity, stack, collector, renderType, packedLightIn, r, g, b, 0.4F);
            }
        });
        afterImageHelper = new EntityAfterImageHelper<>(model.root().getAllParts(), model.root(), 5, 1, 4);
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(EEEABLivingRenderState<EntityRelicAnnihilator> state) {
        return TEXTURE;
    }

    @Override
    public void submit(EEEABLivingRenderState<EntityRelicAnnihilator> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        EntityRelicAnnihilator entity = state.entity;
        if (entity != null) {
            Animation animation = entity.getAnimation();
            if (animation != AnimatedEntity.NO_ANIMATION) {
                this.model.setupAnim(state);
                ModelPart root = this.model.root();
                entity.muzzle = ModelPartUtils.getWorldPosition(entity, entity.getYRot(), root, MUZZLE);
                boolean afterImage = animation == EntityRelicAnnihilator.BACKDASH_ANIMATION;
                if (animation == EntityRelicAnnihilator.STAB_ANIMATION) {
                    int tick = entity.getAnimationTick();
                    afterImage = tick >= 24 && tick < 29;
                }
                if (afterImage) afterImageHelper.recordIfNeeded(entity, entity.level().getGameTime());
            }
            afterImageHelper.submitAfterImages(entity, poseStack, collector, state.lightCoords, state.partialTick, entity.level().getGameTime(), e -> TEXTURE);
        }
    }
}
