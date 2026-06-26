package de.qenox.teamchatmod.net;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import org.jetbrains.annotations.NotNull;

public record ChatPayload(byte[] data) implements CustomPayload {

    public static final CustomPayload.Id<ChatPayload> ID = new CustomPayload.Id<>(BridgeProtocol.CHAT);

    public static final PacketCodec<RegistryByteBuf, ChatPayload> CODEC = PacketCodec.of(
            (ChatPayload value, RegistryByteBuf buf) -> buf.writeBytes(value.data()),
            (RegistryByteBuf buf) -> {
                byte[] bytes = new byte[buf.readableBytes()];
                buf.readBytes(bytes);
                return new ChatPayload(bytes);
            });

    @Override
    public @NotNull Id<? extends CustomPayload> getId() {
        return ID;
    }
}
