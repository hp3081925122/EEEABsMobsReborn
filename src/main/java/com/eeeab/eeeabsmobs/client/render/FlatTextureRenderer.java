package com.eeeab.eeeabsmobs.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 通用渲染平面四边形渲染器
 *
 * @author EEEAB
 */
public abstract class FlatTextureRenderer<T extends Entity, S extends EntityRenderState> extends EntityRenderer<T, S> {

    protected FlatTextureRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    protected enum Quad {
        XY, XZ, YZ
    }

    protected void drawVertex(Matrix4f matrix, Matrix3f normals, VertexConsumer vertexBuilder, float offsetX, float offsetY, float offsetZ, float textureX, float textureY, float alpha, int packedLightIn) {
        Vector3f normal = normals.transform(new Vector3f(0F, 1F, 0F));
        vertexBuilder.addVertex(matrix, offsetX, offsetY, offsetZ)
                .setColor(1F, 1F, 1F, alpha)
                .setUv(textureX, textureY)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLightIn)
                .setNormal(normal.x(), normal.y(), normal.z());
    }

    protected void renderFlatQuad(PoseStack.Pose pose, VertexConsumer builder, int packedLightIn, float alpha, float minU, float minV, float maxU, float maxV, float size, @NotNull Quad quadType) {
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        switch (quadType) {
            case XZ -> {
                drawVertex(matrix4f, matrix3f, builder, -size, 0, -size, minU, minV, alpha, packedLightIn);
                drawVertex(matrix4f, matrix3f, builder, -size, 0, size, minU, maxV, alpha, packedLightIn);
                drawVertex(matrix4f, matrix3f, builder, size, 0, size, maxU, maxV, alpha, packedLightIn);
                drawVertex(matrix4f, matrix3f, builder, size, 0, -size, maxU, minV, alpha, packedLightIn);
            }
            case XY -> {
                drawVertex(matrix4f, matrix3f, builder, -size, -size, 0, minU, minV, alpha, packedLightIn);
                drawVertex(matrix4f, matrix3f, builder, -size, size, 0, minU, maxV, alpha, packedLightIn);
                drawVertex(matrix4f, matrix3f, builder, size, size, 0, maxU, maxV, alpha, packedLightIn);
                drawVertex(matrix4f, matrix3f, builder, size, -size, 0, maxU, minV, alpha, packedLightIn);
            }
            case YZ -> {
                drawVertex(matrix4f, matrix3f, builder, 0, -size, -size, minU, minV, alpha, packedLightIn);
                drawVertex(matrix4f, matrix3f, builder, 0, -size, size, minU, maxV, alpha, packedLightIn);
                drawVertex(matrix4f, matrix3f, builder, 0, size, size, maxU, maxV, alpha, packedLightIn);
                drawVertex(matrix4f, matrix3f, builder, 0, size, -size, maxU, minV, alpha, packedLightIn);
            }
        }
    }

    protected void renderFlatQuad(PoseStack matrixStackIn, VertexConsumer builder, int packedLightIn, float alpha, float minU, float minV, float maxU, float maxV, float size, @NotNull Quad quadType) {
        renderFlatQuad(matrixStackIn.last(), builder, packedLightIn, alpha, minU, minV, maxU, maxV, size, quadType);
    }
}
