package com.eeeab.animate.server.message;

import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.animate.server.handler.AnimationHandler;
import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/**
 * 客户端发起播放动画数据包
 */
public record MessagePlayAnimation(int entityID, int animationsIndex) implements CustomPacketPayload {
    public static final Type<MessagePlayAnimation> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "play_animation"));
    public static final StreamCodec<FriendlyByteBuf, MessagePlayAnimation> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeVarInt(msg.entityID);
                buf.writeVarInt(msg.animationsIndex);
            },
            buf -> new MessagePlayAnimation(buf.readVarInt(), buf.readVarInt())
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Entity & AnimatedEntity> void handle(final MessagePlayAnimation message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sender) {
                Level level = sender.level();
                Entity raw = level.getEntity(message.entityID);
                if (raw instanceof AnimatedEntity && message.animationsIndex != -1) {
                    T entity = (T) raw;
                    AnimationHandler.INSTANCE.sendAnimationMessage(entity, entity.getAnimations()[message.animationsIndex]);
                }
            }
        });
    }
}
