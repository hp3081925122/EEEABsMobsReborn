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

import java.util.Arrays;
import java.util.stream.Stream;

/**
 * 停止动画数据包
 */
public record MessageStopAnimation(int entityID, boolean onlyStopOverlapAnimation) implements CustomPacketPayload {
    public static final Type<MessageStopAnimation> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "stop_animation"));
    public static final StreamCodec<FriendlyByteBuf, MessageStopAnimation> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeVarInt(msg.entityID);
                buf.writeBoolean(msg.onlyStopOverlapAnimation);
            },
            buf -> new MessageStopAnimation(buf.readVarInt(), buf.readBoolean())
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageStopAnimation message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Level level = context.player().level();
            Entity entity = level.getEntity(message.entityID);
            if (entity instanceof AnimatedEntity animationEntity && animationEntity.getAnimations() != null) {
                Stream<Animation> stream = Arrays.stream(animationEntity.getAnimations());
                if (!message.onlyStopOverlapAnimation) {
                    animationEntity.getAnimationState(AnimatedEntity.NO_ANIMATION).stop();
                }
                stream.filter(Animation::isOverlap).forEach(a -> animationEntity.getAnimationState(a).stop());
            }
        });
    }
}
