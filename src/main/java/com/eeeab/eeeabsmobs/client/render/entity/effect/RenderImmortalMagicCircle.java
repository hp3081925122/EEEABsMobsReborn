package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.render.FlatTextureRenderer;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityImmortalMagicCircle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class RenderImmortalMagicCircle extends FlatTextureRenderer<EntityImmortalMagicCircle, EEEABEntityRenderState<EntityImmortalMagicCircle>> {
    private static final Identifier NONE_TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/immortal_magic_circle/none.png");
    private static final Identifier SPEED_TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/immortal_magic_circle/speed.png");
    private static final Identifier POWER_TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/immortal_magic_circle/power.png");
    private static final Identifier HARMFUL_TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/immortal_magic_circle/harmful.png");
    private static final Identifier BENEFICIAL_TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/immortal_magic_circle/beneficial.png");

    public RenderImmortalMagicCircle(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EEEABEntityRenderState<EntityImmortalMagicCircle> createRenderState() {
        return new EEEABEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EntityImmortalMagicCircle entity, EEEABEntityRenderState<EntityImmortalMagicCircle> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
    }

    public Identifier getTextureLocation(EntityImmortalMagicCircle entity) {
        return switch (entity.getMagicCircleType()) {
            case SPEED -> SPEED_TEXTURE;
            case POWER -> POWER_TEXTURE;
            case HARMFUL -> HARMFUL_TEXTURE;
            case BENEFICIAL -> BENEFICIAL_TEXTURE;
            default -> NONE_TEXTURE;
        };
    }

    @Override
    public void submit(EEEABEntityRenderState<EntityImmortalMagicCircle> state, PoseStack matrixStackIn, SubmitNodeCollector collector, CameraRenderState camera) {
        EntityImmortalMagicCircle entity = state.entity;
        if (entity == null) return;
        float delta = state.partialTick;
        float speed = (entity.tickCount + delta) * entity.getSpeed();
        float scale = entity.NO ? entity.getScale() * entity.processController.getAnimationFraction(delta) : entity.getScale();
        float alpha = entity.NO ? 1F : entity.processController.getAnimationFraction(delta);
        int packedLight = state.lightCoords;
        matrixStackIn.pushPose();
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(-entity.getYaw() + 180F + speed));
        matrixStackIn.translate(0.0, 0.001F, 0.0);
        matrixStackIn.scale(-scale, -scale, -scale);
        collector.submitCustomGeometry(matrixStackIn, ModRenderType.getGlowingEffect(getTextureLocation(entity)),
                (pose, consumer) -> renderFlatQuad(pose, consumer, packedLight, alpha, 0F, 0F, 1F, 1F, 1F, Quad.XZ));
        matrixStackIn.popPose();
    }
}
