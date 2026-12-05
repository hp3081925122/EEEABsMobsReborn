package com.eeeab.eeeabsmobs.server.message;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.ability.AbilityHandler;
import com.eeeab.eeeabsmobs.server.capability.AbilityCapability;
import com.eeeab.eeeabsmobs.server.handler.CapabilityHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record PlayerUseAbilityMessage(int index) implements CustomPacketPayload {
    public static final Type<PlayerUseAbilityMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "player_use_ability"));
    public static final StreamCodec<FriendlyByteBuf, PlayerUseAbilityMessage> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> buf.writeVarInt(msg.index),
            buf -> new PlayerUseAbilityMessage(buf.readVarInt())
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final PlayerUseAbilityMessage message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                AbilityCapability.IAbilityCapability abilityCapability = CapabilityHandler.getCapability(player, CapabilityHandler.ABILITY_CAPABILITY);
                if (abilityCapability != null) {
                    var types = abilityCapability.getAbilityTypeByEntity(player);
                    if (message.index >= 0 && message.index < types.length) {
                        AbilityHandler.INSTANCE.sendAbilityMessage(player, types[message.index]);
                    }
                }
            }
        });
    }
}
