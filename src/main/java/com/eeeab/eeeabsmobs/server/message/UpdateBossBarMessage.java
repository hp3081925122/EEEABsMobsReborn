package com.eeeab.eeeabsmobs.server.message;

import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public record UpdateBossBarMessage(UUID bossID, boolean remove, @Nullable Identifier registryName) implements CustomPacketPayload {
    public static final Type<UpdateBossBarMessage> TYPE = new Type<>(Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "update_boss_bar"));
    public static final StreamCodec<FriendlyByteBuf, UpdateBossBarMessage> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeUUID(msg.bossID);
                buf.writeBoolean(msg.remove);
                if (!msg.remove && msg.registryName != null) {
                    buf.writeIdentifier(msg.registryName);
                }
            },
            buf -> {
                UUID id = buf.readUUID();
                boolean remove = buf.readBoolean();
                Identifier name = remove ? null : buf.readIdentifier();
                return new UpdateBossBarMessage(id, remove, name);
            }
    );

    public UpdateBossBarMessage(UUID bossID, @Nullable LivingEntity entity) {
        this(bossID, entity == null, entity != null ? BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()) : null);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final UpdateBossBarMessage message, final IPayloadContext context) {
        context.enqueueWork(() -> EEEABMobs.PROXY.updateBossBar(message.bossID, message.remove ? null : message.registryName));
    }
}
