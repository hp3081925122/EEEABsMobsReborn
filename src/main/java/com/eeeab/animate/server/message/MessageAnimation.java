package com.eeeab.animate.server.message;

import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.animate.server.animation.Animation;
import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/**
 * 动画数据包
 */
public record MessageAnimation(int entityID, int animationsIndex) implements CustomPacketPayload {
    public static final Type<MessageAnimation> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "animation"));
    public static final StreamCodec<FriendlyByteBuf, MessageAnimation> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeVarInt(msg.entityID);
                buf.writeVarInt(msg.animationsIndex);
            },
            buf -> new MessageAnimation(buf.readVarInt(), buf.readVarInt())
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageAnimation message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Level level = context.player().level();
            Entity entity = level.getEntity(message.entityID);
            if (entity instanceof AnimatedEntity animatedEntity) {
                // 可堆叠则由客户端单独计算结束时间并停止动画
                animatedEntity.getAnimationState(AnimatedEntity.NO_ANIMATION).stop();
                if (message.animationsIndex == -1) {
                    animatedEntity.setAnimation(AnimatedEntity.NO_ANIMATION);
                } else {
                    Animation animation = animatedEntity.getAnimations()[message.animationsIndex];
                    animatedEntity.getAnimationState(animation).start(entity.tickCount);
                    animatedEntity.setAnimation(animation);
                }
                animatedEntity.setAnimationTick(0);
            }
        });
    }
}
