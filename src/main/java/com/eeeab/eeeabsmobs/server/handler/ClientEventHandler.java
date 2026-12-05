package com.eeeab.eeeabsmobs.server.handler;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.ClientProxy;
import com.eeeab.eeeabsmobs.client.gui.BossBarConfig;
import com.eeeab.eeeabsmobs.client.gui.BossBarHandler;
import com.eeeab.eeeabsmobs.client.gui.BossBarRegistry;
import com.eeeab.eeeabsmobs.client.gui.TipNotificationHandler;
import com.eeeab.eeeabsmobs.client.sound.BossMusicPlayer;
import com.eeeab.eeeabsmobs.server.capability.FrenzyCapability;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityCameraShake;
import com.eeeab.eeeabsmobs.server.init.EffectInit;
import com.eeeab.eeeabsmobs.server.init.ItemInit;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

// 客户端事件处理器
public class ClientEventHandler {
    private static final Identifier FRENZY_OUTLINE_LOCATION = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/misc/frenzy_outline.png");

    @SubscribeEvent
    public void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        ClientProxy.LIGHTNING_RENDER.submit(partialTick, poseStack, event.getSubmitNodeCollector());
        poseStack.popPose();
    }

    // 改变玩家相机角度
    @SubscribeEvent
    public void onSetupCamera(ViewportEvent.ComputeCameraAngles event) {
        Player player = Minecraft.getInstance().player;
        float delta = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        if (player != null) {
            float ticksExistedDelta = player.tickCount + delta;
            if (ModConfigHandler.CLIENT.enableCameraShake.get() && !Minecraft.getInstance().isPaused()) {
                float shakeAmplitude = 0;
                for (EntityCameraShake cameraShake : player.level().getEntitiesOfClass(EntityCameraShake.class, player.getBoundingBox().inflate(20, 20, 20))) {
                    if (cameraShake.distanceTo(player) < cameraShake.getRadius()) {
                        shakeAmplitude += cameraShake.getShakeAmount(player, delta);
                    }
                }
                if (shakeAmplitude > 1.0f) shakeAmplitude = 1.0f;
                if (player.hasEffect(EffectInit.STUN_EFFECT)) shakeAmplitude = 0.01f;
                event.setPitch((float) (event.getPitch() + shakeAmplitude * Math.cos(ticksExistedDelta * 3 + 2) * 25));
                event.setYaw((float) (event.getYaw() + shakeAmplitude * Math.cos(ticksExistedDelta * 5 + 1) * 25));
                event.setRoll((float) (event.getRoll() + shakeAmplitude * Math.cos(ticksExistedDelta * 4) * 25));
            }
        }
    }

    @SubscribeEvent
    public void onRenderGuiOverlay(RenderGuiLayerEvent.Post event) {
        if (event.getName().equals(VanillaGuiLayers.CAMERA_OVERLAYS)) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                FrenzyCapability.IFrenzyCapability capability = CapabilityHandler.getCapability(player, CapabilityHandler.FRENZY_CAPABILITY);
                if (capability != null && capability.flag()) {
                    Window res = Minecraft.getInstance().getWindow();
                    event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, FRENZY_OUTLINE_LOCATION,
                            0, 0, 0.0F, 0.0F,
                            res.getGuiScaledWidth(), res.getGuiScaledHeight(),
                            res.getGuiScaledWidth(), res.getGuiScaledHeight());
                }
            }
        }
        if (event.getName().equals(VanillaGuiLayers.TAB_LIST)) {
            TipNotificationHandler.renderOverlay(event.getGuiGraphics(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
        }
    }

    // 渲染刻
    @SubscribeEvent
    public void onRenderTick(ClientTickEvent.Post event) {
        TipNotificationHandler.clientTick();
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) return;
        FirstPersonHandsAndItemsRenderState handState = event.getPlayerState().firstPersonHandsAndItems;
        if (handState == null) return;
        SubmitNodeCollector submitNodeCollector = event.getSubmitNodeCollector();
        PoseStack poseStack = event.getPoseStack();
        int packedLight = event.getPackedLight();
        ItemStack useItem = player.getUseItem();
        if (useItem.is(ItemInit.GUARDIAN_CORE.get()) && useItem.is(player.getItemInHand(event.getHand()).getItem())) {
            event.setCanceled(true);
            renderChargedGuardianCore(handState, poseStack, submitNodeCollector, packedLight, player, event.getHand());
        }
    }

    private static void renderChargedGuardianCore(FirstPersonHandsAndItemsRenderState handState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                                  int combinedLight, Player player, InteractionHand hand) {
        boolean isMainHand = hand == InteractionHand.MAIN_HAND;
        HumanoidArm arm = isMainHand ? player.getMainArm() : player.getMainArm().getOpposite();
        boolean rightHand = arm == HumanoidArm.RIGHT;
        int direction = rightHand ? 1 : -1;
        poseStack.pushPose();
        poseStack.translate(direction * 0.5F, -0.52F, -0.72F);
        poseStack.translate(direction * -0.5F, 0F, 0.1F);
        poseStack.rotate(Axis.YP.rotationDegrees(45F));
        (isMainHand ? handState.mainHandRenderState : handState.offHandRenderState)
                .submit(poseStack, submitNodeCollector, combinedLight, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRenderBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        if (!ModConfigHandler.CLIENT.enableCustomBossBars.get()) return;
        Identifier bossRegistryName = ClientProxy.BOSS_BAR_REGISTRY_NAMES.getOrDefault(event.getBossEvent().getId(), null);
        if (bossRegistryName == null) return;
        BossBarConfig config = BossBarRegistry.getBarForEntity(bossRegistryName);
        event.setCanceled(true);
        BossBarHandler.renderBossBar(event, config);
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel().isClientSide()) {
            BossMusicPlayer.tick();
        }
    }
}
