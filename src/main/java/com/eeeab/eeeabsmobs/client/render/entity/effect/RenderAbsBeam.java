package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.animate.client.render.EEEABEntityRenderState;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityAbsBeam;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

// 基于自: https://github.com/BobMowzie/MowziesMobs/blob/master/src/main/java/com/bobmowzie/mowziesmobs/client/render/entity/RenderSolarBeam.java
public abstract class RenderAbsBeam<T extends EntityAbsBeam> extends EntityRenderer<T, EEEABEntityRenderState<T>> {
    private static final float TEXTURE_WIDTH = 256;
    private static final float TEXTURE_HEIGHT = 32;
    protected float quadRadius;
    protected float beamRadius;

    public RenderAbsBeam(EntityRendererProvider.Context mgr, float quadRadius, float beamRadius) {
        super(mgr);
        this.quadRadius = quadRadius;
        this.beamRadius = beamRadius;
    }

    @Override
    protected boolean affectedByCulling(T entity) {
        return false;
    }

    @Override
    public EEEABEntityRenderState<T> createRenderState() {
        return new EEEABEntityRenderState<>();
    }

    @Override
    public void extractRenderState(T entity, EEEABEntityRenderState<T> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
    }

    public abstract Identifier getTextureLocation(T entity);

    @Override
    public void submit(EEEABEntityRenderState<T> state, PoseStack matrixStackIn, SubmitNodeCollector collector, CameraRenderState camera) {
        T laser = state.entity;
        if (laser == null || !laser.isAccumulating()) return;
        float delta = state.partialTick;
        int packedLightIn = state.lightCoords;
        double collidePosX = laser.prevCollidePosX + (laser.collidePosX - laser.prevCollidePosX) * delta;
        double collidePosY = laser.prevCollidePosY + (laser.collidePosY - laser.prevCollidePosY) * delta;
        double collidePosZ = laser.prevCollidePosZ + (laser.collidePosZ - laser.prevCollidePosZ) * delta;
        double posX = laser.xo + (laser.getX() - laser.xo) * delta;
        double posY = laser.yo + (laser.getY() - laser.yo) * delta;
        double posZ = laser.zo + (laser.getZ() - laser.zo) * delta;
        float yaw = laser.preYaw + (laser.yaw - laser.preYaw) * delta;
        float pitch = laser.prePitch + (laser.pitch - laser.prePitch) * delta;
        // 计算两点坐标+碰撞检测得出激光长度
        float length = (float) Math.sqrt(Math.pow(collidePosX - posX, 2) + Math.pow(collidePosY - posY, 2) + Math.pow(collidePosZ - posZ, 2));
        int frame = Mth.floor((laser.displayControlled.getTimer() - 1 + delta) * 2);
        if (frame < 0) {
            frame = 6;
        }
        int finalFrame = frame;
        float camXRot = camera.xRot;
        Quaternionf camOrientation = new Quaternionf(camera.orientation);
        double dx = collidePosX - posX;
        double dy = collidePosY - posY;
        double dz = collidePosZ - posZ;
        Direction hitSide = laser.blockSide;
        float curQuadRadius = this.quadRadius;
        float curBeamRadius = this.beamRadius;

        collector.submitCustomGeometry(matrixStackIn, ModRenderType.getGlowingEffect(getTextureLocation(laser)), (pose, vertexBuilder) -> {
            float savedQuad = this.quadRadius;
            float savedBeam = this.beamRadius;
            this.quadRadius = curQuadRadius;
            this.beamRadius = curBeamRadius;

            PoseStack localStack = new PoseStack();
            localStack.last().pose().set(pose.pose());
            localStack.last().normal().set(pose.normal());

            renderStart(laser, finalFrame, localStack, vertexBuilder, delta, packedLightIn, camOrientation);
            renderBeam(length, 180f / (float) Math.PI * yaw, 180f / (float) Math.PI * pitch, finalFrame, localStack, vertexBuilder, packedLightIn, camXRot);
            localStack.pushPose();
            localStack.translate(dx, dy, dz);
            renderEnd(laser, finalFrame, hitSide, localStack, vertexBuilder, delta, packedLightIn, camOrientation);
            localStack.popPose();

            this.quadRadius = savedQuad;
            this.beamRadius = savedBeam;
        });
    }

    // 渲染四边形平面
    protected void renderFlatQuad(int frame, PoseStack matrixStackIn, VertexConsumer builder, int packedLightIn, boolean inGround) {
        float minU = 0 + 16F / TEXTURE_WIDTH * frame;
        float minV = 0;
        float maxU = minU + 16F / TEXTURE_WIDTH;
        float maxV = minV + 16F / TEXTURE_HEIGHT;
        float size = this.quadRadius + (inGround ? 0.2F : 0);
        drawVertex(size, matrixStackIn, builder, packedLightIn, size, -size, minU, minV, maxV, maxU);
    }

    // 渲染激光起始位置
    protected void renderStart(T entity, int frame, PoseStack matrixStackIn, VertexConsumer builder, float delta, int packedLightIn, Quaternionf camOrientation) {
        matrixStackIn.pushPose();
        matrixStackIn.mulPose(camOrientation);
        // 补偿高版本 cameraOrientation 绕 Y 轴 180 度变化，保持一致的朝向
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F));
        renderFlatQuad(frame, matrixStackIn, builder, packedLightIn, false);
        matrixStackIn.popPose();
    }

    // 渲染激光后半部分
    protected void renderEnd(T entity, int frame, Direction side, PoseStack matrixStackIn, VertexConsumer builder, float delta, int packedLightIn, Quaternionf camOrientation) {
        matrixStackIn.pushPose();
        matrixStackIn.mulPose(camOrientation);
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F));
        renderFlatQuad(frame, matrixStackIn, builder, packedLightIn, false);
        matrixStackIn.popPose();
        // 判断有没有接触地面
        if (side == null) {
            return;
        }
        // 渲染激光照射在地面的纹理
        matrixStackIn.pushPose();
        Quaternionf rotation = side.getRotation();
        rotation.mul(Axis.XP.rotationDegrees(90F));
        matrixStackIn.mulPose(rotation);
        matrixStackIn.translate(0, 0, -0.01f);
        renderFlatQuad(frame, matrixStackIn, builder, packedLightIn, true);
        matrixStackIn.popPose();
    }

    // 渲染光束
    protected void renderBeam(float length, float yaw, float pitch, int frame, PoseStack matrixStackIn, VertexConsumer builder, int packedLightIn, float camXRot) {
        matrixStackIn.pushPose();
        // 旋转角度
        matrixStackIn.mulPose(Axis.XP.rotationDegrees(90F));
        matrixStackIn.mulPose(Axis.ZP.rotationDegrees(yaw - 90F));
        matrixStackIn.mulPose(Axis.XP.rotationDegrees(-pitch));

        // 绘制四片交叉射线
        matrixStackIn.pushPose();
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(camXRot + 90F));
        drawBeam(length, frame, matrixStackIn, builder, packedLightIn);
        matrixStackIn.popPose();

        matrixStackIn.pushPose();
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(-camXRot - 90F));
        drawBeam(length, frame, matrixStackIn, builder, packedLightIn);
        matrixStackIn.popPose();

        matrixStackIn.pushPose();
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(-camXRot + 180F));
        drawBeam(length, frame, matrixStackIn, builder, packedLightIn);
        matrixStackIn.popPose();

        matrixStackIn.pushPose();
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(-camXRot - 180F));
        drawBeam(length, frame, matrixStackIn, builder, packedLightIn);
        matrixStackIn.popPose();

        matrixStackIn.popPose();
    }

    // 绘制光束
    protected void drawBeam(float length, int frame, PoseStack matrixStackIn, VertexConsumer builder, int packedLightIn) {
        float minU = 0;
        // 通过控制帧数，渲染二维 UV 的对应行
        float minV = 16 / TEXTURE_HEIGHT + 1 / TEXTURE_HEIGHT * frame;
        float maxU = minU + 20 / TEXTURE_WIDTH;
        float maxV = minV + 1 / TEXTURE_HEIGHT;
        float offset = 0;
        drawVertex(length, matrixStackIn, builder, packedLightIn, this.beamRadius, offset, minU, minV, maxV, maxU);
    }

    protected void drawVertex(float length, PoseStack matrixStackIn, VertexConsumer builder, int packedLightIn, float size, float offset, float minU, float minV, float maxV, float maxU) {
        PoseStack.Pose matrix$stack$entry = matrixStackIn.last();
        Matrix4f matrix4f = matrix$stack$entry.pose();
        Matrix3f matrix3f = matrix$stack$entry.normal();
        drawVertex(matrix4f, matrix3f, builder, -size, offset, 0, minU, minV, packedLightIn);
        drawVertex(matrix4f, matrix3f, builder, -size, length, 0, minU, maxV, packedLightIn);
        drawVertex(matrix4f, matrix3f, builder, size, length, 0, maxU, maxV, packedLightIn);
        drawVertex(matrix4f, matrix3f, builder, size, offset, 0, maxU, minV, packedLightIn);
    }

    protected void drawVertex(Matrix4f matrix, Matrix3f normals, VertexConsumer vertexBuilder, float offsetX, float offsetY, float offsetZ, float textureX, float textureY, int packedLightIn) {
        org.joml.Vector3f normal = normals.transform(new org.joml.Vector3f(0.0F, 1.0F, 0.0F));
        vertexBuilder.addVertex(matrix, offsetX, offsetY, offsetZ).setColor(1F, 1F, 1F, 1F).setUv(textureX, textureY).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLightIn).setNormal(normal.x(), normal.y(), normal.z());
    }
}
