package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.eeeab.animate.client.util.ModelPartUtils;
import com.eeeab.animate.server.animation.Animation;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelImmortal;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.client.render.layer.LayerGlow;
import com.eeeab.eeeabsmobs.client.render.layer.LayerOuter;
import com.eeeab.eeeabsmobs.server.entity.mob.immortal.EntityImmortalBoss;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RenderImmortal extends ModMobRenderer<EntityImmortalBoss, ModelImmortal> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal.png");
    private static final Identifier GLOW_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_eyes.png");
    private static final Identifier CORE_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_core.png");
    private static final Identifier NETHERWORLD_KATANA = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_netherworld_katana.png");
    private static final String[] RIGHT_FIST = new String[]{"upper", "body", "rightArm", "rightArmUnder", "rightFist"};
    private static final String[] LEFT_FIST = new String[]{"upper", "body", "leftArm", "leftArmUnder", "leftFist"};

    public RenderImmortal(EntityRendererProvider.Context context) {
        super(context, new ModelImmortal(context.bakeLayer(ModModelLayer.IMMORTAL)), 2F);
        this.addLayer(new LayerGlow<>(this, GLOW_LAYER, e -> e.isGlow() && !e.isInvisible(),
                (entity, partialTicks) -> entity.glowControlled.getAnimationFraction(partialTicks)) {
            @Override
            protected RenderType getRenderType(EntityImmortalBoss entity) {
                return RenderTypes.entityTranslucentEmissive(this.location);
            }
        });
        this.addLayer(new LayerOuter<>(this, CORE_LAYER, true, e -> !e.isInvisible()) {
            @Override
            protected boolean shouldUseOverlay(EntityImmortalBoss entity) {
                return entity.getAnimation() != EntityImmortalBoss.UNLEASH_ENERGY_ANIMATION && entity.hurtControlled.isStop();
            }

            @Override
            protected float getAlpha(EntityImmortalBoss entity, float partialTicks) {
                return 1F - entity.alphaControlled.getAnimationFraction(partialTicks);
            }
        });
        LayerOuter.OuterPredicate<EntityImmortalBoss> predicate1 = e -> e.isHoldKatana() && !e.isInvisible();
        this.addLayer(new LayerOuter<>(this, NETHERWORLD_KATANA, true, predicate1) {
            @Override
            protected float getAlpha(EntityImmortalBoss entity, float partialTicks) {
                return 1F - entity.alphaControlled.getAnimationFraction(partialTicks);
            }
        });
    }

    @Override
    protected void scale(EEEABLivingRenderState<EntityImmortalBoss> state, PoseStack matrixStack) {
        matrixStack.scale(0.8525F, 0.8525F, 0.8525F);
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    protected float getShadowRadius(EEEABLivingRenderState<EntityImmortalBoss> state) {
        EntityImmortalBoss entity = state.entity;
        if (entity != null && !entity.alphaControlled.isStop()) {
            float alpha = Mth.clamp(1F - entity.alphaControlled.getAnimationFraction(state.partialTick), 0.0F, 1.0F);
            return super.getShadowRadius(state) * alpha;
        }
        return super.getShadowRadius(state);
    }

    @Override
    protected @Nullable RenderType getRenderType(EEEABLivingRenderState<EntityImmortalBoss> state, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing) {
        EntityImmortalBoss entity = state.entity;
        if (entity != null) {
            if (!entity.alphaControlled.isStop()) {
                return ModRenderType.getGlowingCutOutEffect(getTextureLocation(state), true);
            } else if (!entity.hurtControlled.isStop()) {
                return RenderTypes.entityTranslucent(getTextureLocation(state));
            }
        }
        return super.getRenderType(state, isBodyVisible, forceTransparent, appearGlowing);
    }

    @Override
    protected int getModelTint(EEEABLivingRenderState<EntityImmortalBoss> state) {
        EntityImmortalBoss entity = state.entity;
        if (entity != null) {
            if (!entity.alphaControlled.isStop()) {
                float alpha = Mth.clamp(1F - entity.alphaControlled.getAnimationFraction(state.partialTick), 0.0F, 1.0F);
                return ARGB.colorFromFloat(alpha, alpha, alpha, alpha);
            } else if (!entity.hurtControlled.isStop()) {
                float alpha = Mth.clamp(1F - entity.hurtControlled.getAnimationFraction(state.partialTick) * 0.85F, 0.0F, 1.0F);
                return ARGB.colorFromFloat(alpha, alpha, alpha, alpha);
            }
        }
        return super.getModelTint(state);
    }

    @Override
    public void submit(EEEABLivingRenderState<EntityImmortalBoss> state, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        EntityImmortalBoss entity = state.entity;
        if (entity != null && !entity.hurtControlled.isStop() && entity.alphaControlled.isStop()) {
            // 保留原版受击半透明闪隐时关闭红色受击覆盖层
            state.hasRedOverlay = false;
        }
        super.submit(state, matrixStack, collector, camera);
        if (entity != null) {
            Animation animation = entity.getAnimation();
            if (animation == EntityImmortalBoss.SHORYUKEN_ANIMATION || animation == EntityImmortalBoss.ATTRACT_ANIMATION || animation == EntityImmortalBoss.PUNCH_RIGHT_ANIMATION
                    || animation == EntityImmortalBoss.SMASH_GROUND_ANIMATION1 || animation == EntityImmortalBoss.SMASH_GROUND_ANIMATION2 || animation == EntityImmortalBoss.SMASH_GROUND_ANIMATION3
                    || animation == EntityImmortalBoss.PUNCH_LEFT_ANIMATION || animation == EntityImmortalBoss.POUNCE_SMASH_ANIMATION || animation == EntityImmortalBoss.POUNCE_PICK_ANIMATION
                    || animation == EntityImmortalBoss.HARDPUNCH_LEFT_ANIMATION || animation == EntityImmortalBoss.HARDPUNCH_RIGHT_ANIMATION) {
                this.model.setupAnim(state);
                entity.hand[0] = ModelPartUtils.getWorldPosition(entity, entity.yBodyRot, this.model.root(), LEFT_FIST);
                entity.hand[1] = ModelPartUtils.getWorldPosition(entity, entity.yBodyRot, this.model.root(), RIGHT_FIST);
            }
        }
    }

    @Override
    public Vec3 getRenderOffset(EEEABLivingRenderState<EntityImmortalBoss> state) {
        EntityImmortalBoss entity = state.entity;
        if (entity != null) {
            RandomSource random = entity.getRandom();
            if (entity.getAnimation() == EntityImmortalBoss.TELEPORT_ANIMATION && entity.getAnimationTick() > 10) {
                double d0 = 0.05D;
                return new Vec3(random.nextGaussian() * d0, 0.0D, random.nextGaussian() * d0);
            } else if (!entity.hurtControlled.isStop()) {
                double d0 = entity.hurtControlled.getAnimationFraction(state.partialTick) * 0.1D;
                return new Vec3(random.nextGaussian() * d0, 0.0D, random.nextGaussian() * d0);
            }
        }
        return super.getRenderOffset(state);
    }

    @Override
    public Identifier getTextureLocation(EEEABLivingRenderState<EntityImmortalBoss> state) {
        return TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(EntityImmortalBoss entity, BlockPos pos) {
        return (int) Math.max(15 * entity.glowControlled.getAnimationFraction(), super.getBlockLightLevel(entity, pos));
    }
}
