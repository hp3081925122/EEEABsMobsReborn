package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.eeeab.animate.client.util.ModelPartUtils;
import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.animate.server.animation.Animation;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelRealmWarden;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.client.render.layer.LayerGlow;
import com.eeeab.eeeabsmobs.server.entity.mob.relicron.EntityRealmWarden;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class RenderRealmWarden extends ModMobRenderer<EntityRealmWarden, ModelRealmWarden> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/realm_warden.png");
    private static final Identifier GLOW_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/realm_warden_glow.png");
    private static final Identifier FLAME_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/realm_warden_exhaust.png");
    private static final String[] LEFT_GLOVE = new String[]{"upper", "leftArm", "leftArmUnder", "leftGlove", "lGloveJoint"};
    private static final String[] RIGHT_GLOVE = new String[]{"upper", "rightArm", "rightArmUnder", "rightGlove", "rGloveJoint"};
    private static final String[] LEFT_BLADE = new String[]{"upper", "mainBooster", "axe_back", "leftSocket", "leftBlade"};
    private static final String[] RIGHT_BLADE = new String[]{"upper", "mainBooster", "axe_back", "rightSocket", "rightBlade"};

    public RenderRealmWarden(EntityRendererProvider.Context context) {
        super(context, new ModelRealmWarden(context.bakeLayer(ModModelLayer.REALM_WARDEN)), 2F);
        this.addLayer(new LayerGlow<>(this, GLOW_LAYER, e -> !e.glowControlled.isStop(),
                (entity, partialTicks) -> entity.glowControlled.getAnimationFraction(partialTicks)));
        this.addLayer(new LayerGlow<>(this, FLAME_LAYER) {
            @Override
            protected RenderType getRenderType(EntityRealmWarden entity) {
                return ModRenderType.getGlowingTranslucentEffect(location);
            }

            @Override
            protected void submitLayer(EEEABLivingRenderState<EntityRealmWarden> state, EntityRealmWarden entity, PoseStack stack, SubmitNodeCollector collector, RenderType renderType, int packedLightIn, float r, float g, float b, float alpha) {
                super.submitLayer(state, entity, stack, collector, renderType, packedLightIn, r, g, b, 0.4F);
            }
        });
    }

    @Override
    protected void scale(EEEABLivingRenderState<EntityRealmWarden> state, PoseStack matrixStack) {
        matrixStack.scale(1.1F, 1.1F, 1.1F);
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(EEEABLivingRenderState<EntityRealmWarden> state) {
        return TEXTURE;
    }

    @Override
    protected @Nullable RenderType getRenderType(EEEABLivingRenderState<EntityRealmWarden> state, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing) {
        EntityRealmWarden entity = state.entity;
        if (entity != null && !entity.alphaControlled.isStop()) {
            return RenderTypes.entityTranslucentCullItemTarget(TEXTURE);
        }
        return super.getRenderType(state, isBodyVisible, forceTransparent, appearGlowing);
    }

    @Override
    protected int getModelTint(EEEABLivingRenderState<EntityRealmWarden> state) {
        EntityRealmWarden entity = state.entity;
        if (entity != null && !entity.alphaControlled.isStop()) {
            float alpha = Mth.clamp(1 - entity.alphaControlled.getAnimationProgressSinSqrt(state.partialTick), 0.0F, 1.0F);
            return ARGB.colorFromFloat(alpha, alpha, alpha, alpha);
        }
        return super.getModelTint(state);
    }

    @Override
    protected boolean shouldRenderLayers(EEEABLivingRenderState<EntityRealmWarden> state) {
        EntityRealmWarden entity = state.entity;
        if (entity != null && !entity.alphaControlled.isStop()) {
            return false;
        }
        return super.shouldRenderLayers(state);
    }

    @Override
    public void submit(EEEABLivingRenderState<EntityRealmWarden> state, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        EntityRealmWarden entity = state.entity;
        if (entity != null && !entity.alphaControlled.isStop()) {
            state.hasRedOverlay = false;
        }
        super.submit(state, matrixStack, collector, camera);
        if (entity != null) {
            Animation animation = entity.getAnimation();
            if (animation != AnimatedEntity.NO_ANIMATION) {
                this.model.setupAnim(state);
                ModelPart root = this.model.root();
                String[] lParts = LEFT_GLOVE;
                String[] rParts = RIGHT_GLOVE;
                if (animation == EntityRealmWarden.BACKSTEP_LANDING_ANIMATION) {
                    rParts = RIGHT_BLADE;
                    lParts = LEFT_BLADE;
                }
                entity.modelParts[0] = ModelPartUtils.getWorldPosition(entity, entity.getYRot(), root, lParts);
                entity.modelParts[1] = ModelPartUtils.getWorldPosition(entity, entity.getYRot(), root, rParts);
            }
        }
    }
}
