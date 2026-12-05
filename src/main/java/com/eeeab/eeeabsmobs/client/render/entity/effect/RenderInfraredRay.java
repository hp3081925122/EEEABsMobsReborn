package com.eeeab.eeeabsmobs.client.render.entity.effect;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityInfraredRay;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class RenderInfraredRay extends RenderAbsBeam<EntityInfraredRay> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/infrared_ray.png");
    private static final Identifier FLASH_TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/effect/infrared_ray_flash.png");

    public RenderInfraredRay(EntityRendererProvider.Context mgr) {
        super(mgr, 0.15F, 0.15F);
    }

    @Override
    public Identifier getTextureLocation(EntityInfraredRay entity) {
        return entity.isBlinking() ? FLASH_TEXTURE : TEXTURE;
    }

    @Override
    protected void renderEnd(EntityInfraredRay entity, int frame, Direction side, PoseStack matrixStackIn, VertexConsumer builder, float delta, int packedLightIn, Quaternionf camOrientation) {
        super.renderEnd(entity, frame, null, matrixStackIn, builder, delta, packedLightIn, camOrientation);
    }

    @Override
    protected void drawVertex(Matrix4f matrix, Matrix3f normals, VertexConsumer vertexBuilder, float offsetX, float offsetY, float offsetZ, float textureX, float textureY, int packedLightIn) {
        org.joml.Vector3f normal = normals.transform(new org.joml.Vector3f(0.0F, 1.0F, 0.0F));
        vertexBuilder.addVertex(matrix, offsetX, offsetY, offsetZ).setColor(1F, 1F, 1F, 0.75F).setUv(textureX, textureY).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLightIn).setNormal(normal.x(), normal.y(), normal.z());
    }
}
