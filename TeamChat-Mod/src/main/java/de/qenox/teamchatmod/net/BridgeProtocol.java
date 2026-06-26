package de.qenox.teamchatmod.net;

import net.minecraft.util.Identifier;

public final class BridgeProtocol {

    public static final int PROTOCOL_VERSION = 1;

    public static final Identifier CHAT = Identifier.of("teamchat", "chat");
    public static final Identifier HELLO = Identifier.of("teamchat", "hello");

    private BridgeProtocol() {
    }
}
