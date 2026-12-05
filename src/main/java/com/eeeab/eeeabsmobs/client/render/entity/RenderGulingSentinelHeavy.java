package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.util.ModelPartUtils;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelGulingSentinelHeavy;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.layer.LayerBreath;
import com.eeeab.eeeabsmobs.client.render.layer.LayerGlow;
import com.eeeab.eeeabsmobs.server.entity.mob.relicron.EntityGulingSentinelHeavy;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderGulingSentinelHeavy extends MobRenderer<EntityGulingSentinelHeavy, ModelGulingSentinelHeavy> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/heavy/guling_sentinel_heavy.png");
    private static final ResourceLocation GLOW_LAYER = ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/heavy/guling_sentinel_heavy_glow.png");
    private static final ResourceLocation HOT_LAYER = ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/guling/heavy/guling_sentinel_heavy_hot.png");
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
                return RenderType.entityTranslucentEmissive(this.location);
            }
        });
    }

    @Override
    protected float getFlipDegrees(EntityGulingSentinelHeavy entity) {
        // 禁用死亡倒地翻转
        return 0;
    }

    @Override
    public ResourceLocation getTextureLocation(EntityGulingSentinelHeavy sentinelHeavy) {
        return TEXTURE;
    }

    @Override
    public void render(EntityGulingSentinelHeavy entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
        if (!entity.hotControlled.isStop() && entity.hand != null && entity.hand.length >= 2) {
            entity.hand[0] = ModelPartUtils.getWorldPosition(entity, entity.yBodyRot, this.model.root(), LEFT_FINGER);
            entity.hand[1] = ModelPartUtils.getWorldPosition(entity, entity.yBodyRot, this.model.root(), RIGHT_FINGER);
        }
    }
}
