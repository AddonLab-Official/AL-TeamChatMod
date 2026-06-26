package de.qenox.teamchatmod.net;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import org.jetbrains.annotations.NotNull;

public record HelloPayload(int version) implements CustomPayload {

    public static final CustomPayload.Id<HelloPayload> ID = new CustomPayload.Id<>(BridgeProtocol.HELLO);

    public static final PacketCodec<RegistryByteBuf, HelloPayload> CODEC = PacketCodec.of(
            (HelloPayload value, RegistryByteBuf buf) -> buf.writeInt(value.version()),
            (RegistryByteBuf buf) -> new HelloPayload(buf.readInt()));

    @Override
    public @NotNull Id<? extends CustomPayload> getId() {
        return ID;
    }
}
