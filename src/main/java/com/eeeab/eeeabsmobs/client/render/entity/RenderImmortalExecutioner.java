package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.eeeab.animate.client.util.ModelPartUtils;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelImmortalExecutioner;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.server.entity.mob.immortal.EntityImmortalExecutioner;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class RenderImmortalExecutioner extends ModMobRenderer<EntityImmortalExecutioner, ModelImmortalExecutioner> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_executioner.png");
    private static final String[] FIRE = new String[]{"upper", "body", "fire"};

    public RenderImmortalExecutioner(EntityRendererProvider.Context context) {
        super(context, new ModelImmortalExecutioner(context.bakeLayer(ModModelLayer.IMMORTAL_EXECUTIONER)), 0.75F);
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    protected void scale(EEEABLivingRenderState<EntityImmortalExecutioner> state, PoseStack poseStack) {
        poseStack.scale(1F, 1F, 1F);
    }

    @Override
    public Identifier getTextureLocation(EEEABLivingRenderState<EntityImmortalExecutioner> state) {
        return TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(EntityImmortalExecutioner entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(EEEABLivingRenderState<EntityImmortalExecutioner> state, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, matrixStack, collector, camera);
        EntityImmortalExecutioner entity = state.entity;
        if (entity != null && entity.fire != null && entity.fire.length > 0) {
            this.model.setupAnim(state);
            entity.fire[0] = ModelPartUtils.getWorldPosition(entity, entity.yBodyRot, this.model.root(), FIRE);
        }
    }
}
