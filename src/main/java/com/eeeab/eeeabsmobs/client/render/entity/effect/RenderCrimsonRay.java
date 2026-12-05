package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.render.FlatTextureRenderer;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityCrimsonRay;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class RenderCrimsonRay extends RenderAbsBeam<EntityCrimsonRay> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/crimson_ray.png");
    private static final float TEXTURE_WIDTH = 256;
    private static final float TEXTURE_HEIGHT = 32;
    private static final float START_RADIUS = 1.2f;
    private static final float BEAM_RADIUS = 0.8f;

    public RenderCrimsonRay(EntityRendererProvider.Context mgr) {
        super(mgr, START_RADIUS, BEAM_RADIUS);
    }

    @Override
    public Identifier getTextureLocation(EntityCrimsonRay entity) {
        return TEXTURE;
    }

    @Override
    protected void renderFlatQuad(int frame, PoseStack matrixStackIn, VertexConsumer builder, int packedLightIn, boolean faceCamera) {
        float minU = 0 + 16F / TEXTURE_WIDTH * frame;
        float minV = 0;
        float maxU = minU + 16F / TEXTURE_WIDTH;
        float maxV = minV + 16F / TEXTURE_HEIGHT;
        float SIZE = START_RADIUS;

        PoseStack.Pose matrix$stack$entry = matrixStackIn.last();
        Matrix4f matrix4f = matrix$stack$entry.pose();
        Matrix3f matrix3f = matrix$stack$entry.normal();
        if (faceCamera) {
            drawVertex(matrix4f, matrix3f, builder, -SIZE, -SIZE, 0, minU, minV, packedLightIn);
            drawVertex(matrix4f, matrix3f, builder, -SIZE, SIZE, 0, minU, maxV, packedLightIn);
            drawVertex(matrix4f, matrix3f, builder, SIZE, SIZE, 0, maxU, maxV, packedLightIn);
            drawVertex(matrix4f, matrix3f, builder, SIZE, -SIZE, 0, maxU, minV, packedLightIn);
        } else {
            drawVertex(matrix4f, matrix3f, builder, -SIZE, 0, -SIZE, minU, minV, packedLightIn);
            drawVertex(matrix4f, matrix3f, builder, -SIZE, 0, SIZE, minU, maxV, packedLightIn);
            drawVertex(matrix4f, matrix3f, builder, SIZE, 0, SIZE, maxU, maxV, packedLightIn);
            drawVertex(matrix4f, matrix3f, builder, SIZE, 0, -SIZE, maxU, minV, packedLightIn);
        }
    }

    @Override
    protected void renderStart(EntityCrimsonRay ray, int frame, PoseStack matrixStackIn, VertexConsumer builder, float delta, int packedLightIn, Quaternionf camOrientation) {
        matrixStackIn.pushPose();
        float speed = (ray.tickCount + delta) * 3F;
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(90.0F - ray.getYRot() + speed));
        matrixStackIn.translate(0.0, 0.001F, 0.0);
        renderFlatQuad(frame, matrixStackIn, builder, packedLightIn, false);
        matrixStackIn.popPose();
    }

    @Override
    protected void renderEnd(EntityCrimsonRay ray, int frame, Direction side, PoseStack matrixStackIn, VertexConsumer builder, float delta, int packedLightIn, Quaternionf camOrientation) {
        matrixStackIn.pushPose();
        matrixStackIn.mulPose(camOrientation);
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F));
        matrixStackIn.translate(0, 0.1F, 0);
        renderFlatQuad(frame, matrixStackIn, builder, packedLightIn, true);
        matrixStackIn.popPose();
        // 判断有没有接触方块
        if (side == null) {
            return;
        }
        matrixStackIn.pushPose();
        Quaternionf rotation = side.getRotation();
        rotation.mul(Axis.XP.rotationDegrees(90F));
        matrixStackIn.mulPose(rotation);
        matrixStackIn.translate(0, 0, -0.01F);
        renderFlatQuad(frame, matrixStackIn, builder, packedLightIn, true);
        matrixStackIn.popPose();
    }

    public static class RenderPreAttack extends FlatTextureRenderer<EntityCrimsonRay.PreAttack, EEEABEntityRenderState<EntityCrimsonRay.PreAttack>> {
        private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/crimson_ray_pre.png");
        private static final float TEXTURE_WIDTH = 256;
        private static final float TEXTURE_HEIGHT = 32;
        private static final float SIZE = 1.2F;

        public RenderPreAttack(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected boolean affectedByCulling(EntityCrimsonRay.PreAttack entity) {
            return false;
        }

        @Override
        public EEEABEntityRenderState<EntityCrimsonRay.PreAttack> createRenderState() {
            return new EEEABEntityRenderState<>();
        }

        @Override
        public void extractRenderState(EntityCrimsonRay.PreAttack entity, EEEABEntityRenderState<EntityCrimsonRay.PreAttack> state, float partialTick) {
            super.extractRenderState(entity, state, partialTick);
            state.entity = entity;
        }

        @Override
        public void submit(EEEABEntityRenderState<EntityCrimsonRay.PreAttack> state, PoseStack matrixStackIn, SubmitNodeCollector collector, CameraRenderState camera) {
            EntityCrimsonRay.PreAttack entity = state.entity;
            if (entity == null) return;
            float minU = 32F / TEXTURE_WIDTH * entity.getPhase();
            float minV = 0;
            float maxU = minU + 32F / TEXTURE_WIDTH;
            float maxV = minV + 32F / TEXTURE_HEIGHT;
            int packedLight = state.lightCoords;
            matrixStackIn.pushPose();
            matrixStackIn.mulPose(Axis.YP.rotationDegrees(90.0F - entity.getYRot()));
            matrixStackIn.translate(0.0, 0.001F, 0.0);
            matrixStackIn.scale(-SIZE, -SIZE, -SIZE);
            collector.submitCustomGeometry(matrixStackIn, ModRenderType.getGlowingEffect(TEXTURE),
                    (pose, consumer) -> renderFlatQuad(pose, consumer, packedLight, 1F, minU, minV, maxU, maxV, SIZE, Quad.XZ));
            matrixStackIn.popPose();
        }
    }

    @Override
    protected void drawVertex(Matrix4f matrix, Matrix3f normals, VertexConsumer vertexBuilder, float offsetX, float offsetY, float offsetZ, float textureX, float textureY, int packedLightIn) {
        org.joml.Vector3f normal = normals.transform(new org.joml.Vector3f(1F, 0F, 1F));
        vertexBuilder.addVertex(matrix, offsetX, offsetY, offsetZ).setColor(1F, 1F, 1F, 1F).setUv(textureX, textureY).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLightIn).setNormal(normal.x(), normal.y(), normal.z());
    }
}
