package com.eeeab.eeeabsmobs.server.integration.curios.render;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.server.integration.curios.model.ModelSoulSummoningNecklace;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class RenderSoulSummoningNecklace implements ICurioRenderer {
    private final ModelSoulSummoningNecklace model;
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/armor/soul_summoning_necklace.png");

    public RenderSoulSummoningNecklace() {
        this.model = new ModelSoulSummoningNecklace(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayer.SOUL_SUMMONING_NECKLACE));
    }

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack,
            SlotContext slotContext,
            PoseStack matrixStack,
            SubmitNodeCollector submitNodeCollector,
            int light,
            S renderState,
            RenderLayerParent<S, M> renderLayerParent,
            EntityRendererProvider.Context context,
            float yRotation,
            float xRotation
    ) {
        RenderType renderType = RenderTypes.armorCutoutNoCull(TEXTURE);
        if (renderState instanceof HumanoidRenderState humanoidState) {
            submitNodeCollector.order(0).submitModel(
                    this.model,
                    humanoidState,
                    matrixStack,
                    renderType,
                    light,
                    OverlayTexture.NO_OVERLAY,
                    -1,
                    null,
                    renderState.outlineColor,
                    null
            );
            if (stack.hasFoil()) {
                submitNodeCollector.order(1).submitModel(
                        this.model,
                        humanoidState,
                        matrixStack,
                        RenderTypes.entityGlint(),
                        light,
                        OverlayTexture.NO_OVERLAY,
                        -1,
                        null,
                        renderState.outlineColor,
                        null
                );
            }
        } else {
            ICurioRenderer.setupHumanoidAnimations(this.model, renderState);
            submitNodeCollector.order(0).submitModelPart(
                    this.model.root(),
                    matrixStack,
                    renderType,
                    light,
                    OverlayTexture.NO_OVERLAY,
                    null,
                    -1,
                    null,
                    renderState.outlineColor
            );
            if (stack.hasFoil()) {
                submitNodeCollector.order(1).submitModelPart(
                        this.model.root(),
                        matrixStack,
                        RenderTypes.entityGlint(),
                        light,
                        OverlayTexture.NO_OVERLAY,
                        null,
                        -1,
                        null,
                        renderState.outlineColor
                );
            }
        }
    }
}
