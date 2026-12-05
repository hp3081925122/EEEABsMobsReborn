package com.eeeab.eeeabsmobs.client.render.entity;

import com.eeeab.animate.client.render.EEEABLivingRenderState;
import com.eeeab.animate.client.util.ModelPartUtils;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.entity.ModelRelicRipper;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.client.render.layer.LayerGlow;
import com.eeeab.eeeabsmobs.server.entity.mob.relicron.EntityRelicRipper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class RenderRelicRipper extends ModMobRenderer<EntityRelicRipper, ModelRelicRipper> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/relic_ripper.png");
    private static final Identifier GLOW_LAYER = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/relic_ripper_glow.png");
    private static final String[] SAW = new String[]{"upper", "rightArm", "rightArmJoint", "rightHand", "sawJoint", "saw"};

    public RenderRelicRipper(EntityRendererProvider.Context context) {
        super(context, new ModelRelicRipper(context.bakeLayer(ModModelLayer.RELIC_RIPPER)), 1.4F);
        this.addLayer(new LayerGlow<>(this, GLOW_LAYER, e -> !e.glowControlled.isStop(),
                (entity, partialTicks) -> entity.glowControlled.getAnimationFraction(partialTicks)));
    }

    @Override
    protected void scale(EEEABLivingRenderState<EntityRelicRipper> state, PoseStack matrixStack) {
        matrixStack.scale(0.95F, 0.95F, 0.95F);
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(EEEABLivingRenderState<EntityRelicRipper> state) {
        return TEXTURE;
    }

    @Override
    public void submit(EEEABLivingRenderState<EntityRelicRipper> state, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, matrixStack, collector, camera);
        EntityRelicRipper entity = state.entity;
        if (entity != null && !entity.isNoAnimation()) {
            this.model.setupAnim(state);
            entity.saw = ModelPartUtils.getWorldPosition(entity, entity.yBodyRot, this.model.root(), SAW);
        }
    }
}
