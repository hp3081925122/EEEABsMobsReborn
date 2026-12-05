package com.eeeab.eeeabsmobs.server.message;

import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record PopupNotificationMessage(Identifier id, int level) implements CustomPacketPayload {
    public static final Type<PopupNotificationMessage> TYPE = new Type<>(Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "popup_notification"));
    public static final StreamCodec<FriendlyByteBuf, PopupNotificationMessage> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeIdentifier(msg.id);
                buf.writeInt(msg.level);
            },
            buf -> new PopupNotificationMessage(buf.readIdentifier(), buf.readInt())
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final PopupNotificationMessage msg, final IPayloadContext ctx) {
        ctx.enqueueWork(() -> EEEABMobs.PROXY.showPopupNotification(msg.id, msg.level));
    }
}
