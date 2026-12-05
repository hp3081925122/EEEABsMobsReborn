package com.eeeab.eeeabsmobs.server.message;

import com.eeeab.animate.server.message.MessageAnimation;
import com.eeeab.animate.server.message.MessagePlayAnimation;
import com.eeeab.animate.server.message.MessageStopAnimation;
import com.eeeab.eeeabsmobs.EEEABMobs;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * 模组自定义网络载荷注册中心
 */
public final class ModNetwork {
    public static final String PROTOCOL_VERSION = "1.0";

    private ModNetwork() {
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(EEEABMobs.MOD_ID).versioned(PROTOCOL_VERSION);

        // 服务端 -> 客户端
        registrar.playToClient(ICapabilityMessage.TYPE, ICapabilityMessage.STREAM_CODEC, ICapabilityMessage::handle);
        registrar.playToClient(UseAbilityMessage.TYPE, UseAbilityMessage.STREAM_CODEC, UseAbilityMessage::handle);
        registrar.playToClient(UpdateBossBarMessage.TYPE, UpdateBossBarMessage.STREAM_CODEC, UpdateBossBarMessage::handle);
        registrar.playToClient(PopupNotificationMessage.TYPE, PopupNotificationMessage.STREAM_CODEC, PopupNotificationMessage::handle);
        registrar.playToClient(MessageAnimation.TYPE, MessageAnimation.STREAM_CODEC, MessageAnimation::handle);
        registrar.playToClient(MessageStopAnimation.TYPE, MessageStopAnimation.STREAM_CODEC, MessageStopAnimation::handle);

        // 客户端 -> 服务端
        registrar.playToServer(PlayerUseAbilityMessage.TYPE, PlayerUseAbilityMessage.STREAM_CODEC, PlayerUseAbilityMessage::handle);
        registrar.playToServer(MessagePlayAnimation.TYPE, MessagePlayAnimation.STREAM_CODEC, MessagePlayAnimation::handle);
    }
}
