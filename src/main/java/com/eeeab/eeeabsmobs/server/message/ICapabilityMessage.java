package com.eeeab.eeeabsmobs.server.message;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.capability.GeneralCapability;
import com.eeeab.eeeabsmobs.server.handler.CapabilityHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public record ICapabilityMessage(int entityID, int capIndex, boolean flag) implements CustomPacketPayload {
    public static final Type<ICapabilityMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "capability"));
    public static final StreamCodec<FriendlyByteBuf, ICapabilityMessage> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeVarInt(msg.entityID);
                buf.writeVarInt(msg.capIndex);
                buf.writeBoolean(msg.flag);
            },
            buf -> new ICapabilityMessage(buf.readVarInt(), buf.readVarInt(), buf.readBoolean())
    );

    public ICapabilityMessage(LivingEntity entity, boolean flag, Supplier<? extends AttachmentType<?>> capability) {
        this(entity.getId(), ArrayUtils.indexOf(CapabilityHandler.CAPABILITIES, capability), flag);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final ICapabilityMessage message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Level level = context.player().level();
            Entity entity = level.getEntity(message.entityID);
            if (entity instanceof LivingEntity livingEntity
                    && message.capIndex >= 0
                    && message.capIndex < CapabilityHandler.CAPABILITIES.length) {
                Supplier<? extends AttachmentType<?>> cap = CapabilityHandler.CAPABILITIES[message.capIndex];
                if (CapabilityHandler.getCapability(livingEntity, cap) instanceof GeneralCapability iCapability) {
                    if (message.flag) iCapability.onStart(livingEntity);
                    else iCapability.onEnd(livingEntity);
                }
            }
        });
    }
}
