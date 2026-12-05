package com.eeeab.eeeabsmobs.server.message;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.capability.AbilityCapability;
import com.eeeab.eeeabsmobs.server.handler.CapabilityHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record UseAbilityMessage(int entityID, int index) implements CustomPacketPayload {
    public static final Type<UseAbilityMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "use_ability"));
    public static final StreamCodec<FriendlyByteBuf, UseAbilityMessage> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeVarInt(msg.entityID);
                buf.writeVarInt(msg.index);
            },
            buf -> new UseAbilityMessage(buf.readVarInt(), buf.readVarInt())
    );

    public UseAbilityMessage(LivingEntity entity, int index) {
        this(entity.getId(), index);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final UseAbilityMessage message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Level level = context.player().level();
            Entity entity = level.getEntity(message.entityID);
            if (entity instanceof LivingEntity livingEntity) {
                AbilityCapability.IAbilityCapability livingCapability = CapabilityHandler.getCapability(livingEntity, CapabilityHandler.ABILITY_CAPABILITY);
                if (livingCapability != null) {
                    var types = livingCapability.getAbilityTypeByEntity(livingEntity);
                    if (message.index >= 0 && message.index < types.length) {
                        livingCapability.onActive(livingEntity, types[message.index]);
                    }
                }
            }
        });
    }
}
