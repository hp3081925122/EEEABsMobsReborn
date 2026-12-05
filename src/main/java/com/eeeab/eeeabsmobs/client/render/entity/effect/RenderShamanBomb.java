package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.render.FlatTextureRenderer;
import com.eeeab.eeeabsmobs.server.entity.effect.projectile.EntityShamanBomb;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class RenderShamanBomb extends FlatTextureRenderer<EntityShamanBomb, EEEABEntityRenderState<EntityShamanBomb>> {
    private static final Identifier N_TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/shaman_bomb.png");
    private static final Identifier D_TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/shaman_bomb_dangerous.png");
    private static final float SCALE = 2.0F;
    private final RandomSource random = RandomSource.create();

    public RenderShamanBomb(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EEEABEntityRenderState<EntityShamanBomb> createRenderState() {
        return new EEEABEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EntityShamanBomb entity, EEEABEntityRenderState<EntityShamanBomb> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
    }

    @Override
    protected int getBlockLightLevel(EntityShamanBomb entity, BlockPos pos) {
        return 15;
    }

    @Override
    public Vec3 getRenderOffset(EEEABEntityRenderState<EntityShamanBomb> state) {
        double d0 = 0.005D;
        return new Vec3(this.random.nextGaussian() * d0, 0.0D, this.random.nextGaussian() * d0);
    }

    public Identifier getTextureLocation(EntityShamanBomb entity) {
        return entity.isDangerous() ? D_TEXTURE : N_TEXTURE;
    }

    @Override
    public void submit(EEEABEntityRenderState<EntityShamanBomb> state, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        EntityShamanBomb entity = state.entity;
        if (entity == null) return;
        matrixStack.pushPose();
        float fraction = entity.scaleControlled.getAnimationFraction(state.partialTick);
        float scale = SCALE * fraction;
        matrixStack.scale(scale, scale, scale);
        matrixStack.translate(0F, 0.5F - 0.5F * fraction, 0F);
        matrixStack.mulPose(camera.orientation);
        int packedLight = state.lightCoords;
        collector.submitCustomGeometry(matrixStack, RenderTypes.entityCutout(this.getTextureLocation(entity)),
                (pose, consumer) -> renderFlatQuad(pose, consumer, packedLight, 1F, 0F, 0F, 1F, 1F, 1F, Quad.XY));
        matrixStack.popPose();
    }

    @Override
    protected void drawVertex(Matrix4f matrix, Matrix3f normals, VertexConsumer vertexBuilder, float offsetX, float offsetY, float offsetZ, float textureX, float textureY, float alpha, int packedLightIn) {
        offsetX = offsetX < 0 ? 0 : offsetX;
        offsetY = offsetY < 0 ? 0 : offsetY;
        org.joml.Vector3f normal = normals.transform(new org.joml.Vector3f(0F, 1F, 0F));
        vertexBuilder.addVertex(matrix, offsetX - 0.5F, offsetY - 0.25F, offsetZ)
                .setColor(1F, 1F, 1F, alpha)
                .setUv(textureX, textureY)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLightIn)
                .setNormal(normal.x(), normal.y(), normal.z());
    }
}
