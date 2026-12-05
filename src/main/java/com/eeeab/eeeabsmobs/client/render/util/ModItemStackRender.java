package com.eeeab.eeeabsmobs.client.render.util;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.model.item.ModelBusterGauntlet;
import com.eeeab.eeeabsmobs.client.model.item.ModelGuardianBattleaxe;
import com.eeeab.eeeabsmobs.client.model.item.ModelTheNetherworldKatana;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/**
 * 26.1.2 3D 自定义手持物品渲染器（基于 SpecialModelRenderer 管线完整保留冥界太刀、守卫者战斧与爆裂护手动画渲染）
 */
public final class ModItemStackRender {
    public static final Identifier BUSTER_GAUNTLET_ID = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "buster_gauntlet");
    public static final Identifier GUARDIAN_AXE_ID = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "guardian_axe");
    public static final Identifier NETHERWORLD_KATANA_ID = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "netherworld_katana");

    private static final Identifier BUSTER_GAUNTLET_TEX = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/item/buster_gauntlet.png");
    private static final Identifier THE_GUARDIAN_BATTLEAXE_TEX = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/nameless_guardian.png");
    private static final Identifier THE_NETHERWORLD_KATANA_TEX = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/entity/immortal_netherworld_katana.png");

    private ModItemStackRender() {
    }

    public static void registerSpecialRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(BUSTER_GAUNTLET_ID, BusterGauntletSpecialRenderer.Unbaked.MAP_CODEC);
        event.register(GUARDIAN_AXE_ID, GuardianAxeSpecialRenderer.Unbaked.MAP_CODEC);
        event.register(NETHERWORLD_KATANA_ID, NetherworldKatanaSpecialRenderer.Unbaked.MAP_CODEC);
    }

    /**
     * 冥界太刀 3D 特殊渲染器
     */
    public static final class NetherworldKatanaSpecialRenderer implements NoDataSpecialModelRenderer {
        private final ModelTheNetherworldKatana model;

        public NetherworldKatanaSpecialRenderer(ModelTheNetherworldKatana model) {
            this.model = model;
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
            poseStack.pushPose();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.scale(0.5F, -0.5F, -0.5F);
            RenderType baseType = RenderTypes.armorCutoutNoCull(THE_NETHERWORLD_KATANA_TEX);
            collector.order(0).submitModelPart(
                    this.model.root(),
                    poseStack,
                    baseType,
                    lightCoords,
                    overlayCoords,
                    null,
                    -1,
                    null,
                    outlineColor
            );
            if (hasFoil) {
                collector.order(1).submitModelPart(
                        this.model.root(),
                        poseStack,
                        RenderTypes.entityGlint(),
                        lightCoords,
                        overlayCoords,
                        null,
                        -1,
                        null,
                        outlineColor
                );
            }
            poseStack.popPose();
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            PoseStack poseStack = new PoseStack();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.scale(0.5F, -0.5F, -0.5F);
            this.model.root().getExtentsForGui(poseStack, output);
        }

        public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked {
            public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

            @Override
            public MapCodec<Unbaked> type() {
                return MAP_CODEC;
            }

            @Override
            public NetherworldKatanaSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
                return new NetherworldKatanaSpecialRenderer(new ModelTheNetherworldKatana(context.entityModelSet().bakeLayer(ModModelLayer.THE_NETHERWORLD_KATANA)));
            }
        }
    }

    /**
     * 守卫者战斧 3D 特殊渲染器
     */
    public static final class GuardianAxeSpecialRenderer implements NoDataSpecialModelRenderer {
        private final ModelGuardianBattleaxe model;

        public GuardianAxeSpecialRenderer(ModelGuardianBattleaxe model) {
            this.model = model;
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
            poseStack.pushPose();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.scale(0.5F, -0.5F, -0.5F);
            RenderType baseType = RenderTypes.armorCutoutNoCull(THE_GUARDIAN_BATTLEAXE_TEX);
            collector.order(0).submitModelPart(
                    this.model.root(),
                    poseStack,
                    baseType,
                    lightCoords,
                    overlayCoords,
                    null,
                    -1,
                    null,
                    outlineColor
            );
            if (hasFoil) {
                collector.order(1).submitModelPart(
                        this.model.root(),
                        poseStack,
                        RenderTypes.entityGlint(),
                        lightCoords,
                        overlayCoords,
                        null,
                        -1,
                        null,
                        outlineColor
                );
            }
            poseStack.popPose();
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            PoseStack poseStack = new PoseStack();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.scale(0.5F, -0.5F, -0.5F);
            this.model.root().getExtentsForGui(poseStack, output);
        }

        public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked {
            public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

            @Override
            public MapCodec<Unbaked> type() {
                return MAP_CODEC;
            }

            @Override
            public GuardianAxeSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
                return new GuardianAxeSpecialRenderer(new ModelGuardianBattleaxe(context.entityModelSet().bakeLayer(ModModelLayer.THE_GUARDIAN_BATTLEAXE)));
            }
        }
    }

    /**
     * 爆裂护手 3D 动态骨骼动画渲染器
     */
    public static final class BusterGauntletSpecialRenderer implements SpecialModelRenderer<ItemStack> {
        private final ModelBusterGauntlet model;

        public BusterGauntletSpecialRenderer(ModelBusterGauntlet model) {
            this.model = model;
        }

        @Override
        public @Nullable ItemStack extractArgument(ItemStack stack) {
            return stack;
        }

        @Override
        public void submit(@Nullable ItemStack itemStack, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
            float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
            float ageInTicks = Minecraft.getInstance().player == null ? 0F : Minecraft.getInstance().player.tickCount + partialTick;
            RenderType baseType = RenderTypes.armorCutoutNoCull(BUSTER_GAUNTLET_TEX);

            poseStack.pushPose();
            poseStack.translate(0.5F, 1.0F, 0.5F);
            poseStack.scale(-1F, -1F, 1F);

            collector.order(0).submitCustomGeometry(poseStack, baseType, (pose, consumer) -> {
                PoseStack localStack = new PoseStack();
                localStack.last().pose().set(pose.pose());
                localStack.last().normal().set(pose.normal());
                if (itemStack != null) {
                    this.model.setupAnim(itemStack, ageInTicks);
                } else {
                    this.model.resetToDefaultPose();
                }
                this.model.renderToBuffer(localStack, consumer, lightCoords, overlayCoords, -1);
            });
            if (hasFoil) {
                collector.order(1).submitCustomGeometry(poseStack, RenderTypes.entityGlint(), (pose, consumer) -> {
                    PoseStack localStack = new PoseStack();
                    localStack.last().pose().set(pose.pose());
                    localStack.last().normal().set(pose.normal());
                    if (itemStack != null) {
                        this.model.setupAnim(itemStack, ageInTicks);
                    } else {
                        this.model.resetToDefaultPose();
                    }
                    this.model.renderToBuffer(localStack, consumer, lightCoords, overlayCoords, -1);
                });
            }
            poseStack.popPose();
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            PoseStack poseStack = new PoseStack();
            poseStack.translate(0.5F, 1.0F, 0.5F);
            poseStack.scale(-1F, -1F, 1F);
            this.model.resetToDefaultPose();
            this.model.root().getExtentsForGui(poseStack, output);
        }

        public record Unbaked() implements SpecialModelRenderer.Unbaked<ItemStack> {
            public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

            @Override
            public MapCodec<Unbaked> type() {
                return MAP_CODEC;
            }

            @Override
            public BusterGauntletSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
                return new BusterGauntletSpecialRenderer(new ModelBusterGauntlet(context.entityModelSet().bakeLayer(ModModelLayer.BUSTER_GAUNTLET)));
            }
        }
    }
}
