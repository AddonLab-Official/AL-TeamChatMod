package de.qenox.teamchatmod;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import de.qenox.teamchatmod.command.TeamChatClientCommand;
import de.qenox.teamchatmod.config.ModConfig;
import de.qenox.teamchatmod.hud.OverlayHud;
import de.qenox.teamchatmod.net.BridgeProtocol;
import de.qenox.teamchatmod.net.ChatPayload;
import de.qenox.teamchatmod.net.HelloPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.registry.RegistryOps;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.text.TextColor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;

public final class TeamChatModClient implements ClientModInitializer {

    public static final String MOD_ID = "teamchatmod";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private final OverlayHud overlay = new OverlayHud();

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        PayloadTypeRegistry.playS2C().register(ChatPayload.ID, ChatPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(HelloPayload.ID, HelloPayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(ChatPayload.ID, (payload, context) ->
                handleChat(payload, context.client()));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (ClientPlayNetworking.canSend(HelloPayload.ID)) {
                ClientPlayNetworking.send(new HelloPayload(BridgeProtocol.PROTOCOL_VERSION));
                LOGGER.info("[TeamChat] Handshake sent (protocol v{}).", BridgeProtocol.PROTOCOL_VERSION);
            } else {
                LOGGER.info("[TeamChat] Server does not expose the TeamChat channel — running without overlay.");
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
                overlay.render(drawContext, MinecraftClient.getInstance()));

        TeamChatClientCommand.register();

        LOGGER.info("[TeamChat] Client mod initialised.");
    }

    private void handleChat(ChatPayload payload, MinecraftClient client) {
        int version;
        String sender;
        String messageJson;
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(payload.data()))) {
            version = in.readInt();
            sender = in.readUTF();
            messageJson = in.readUTF();
        } catch (Exception e) {
            LOGGER.warn("[TeamChat] Failed to parse incoming message: {}", e.getMessage());
            return;
        }

        client.execute(() -> {
            Text body = parseBody(messageJson, client);
            ModConfig cfg = ModConfig.get();

            MutableText line = Text.empty()
                    .append(Text.literal(sender).styled(s -> s.withColor(TextColor.fromRgb(cfg.nameColor & 0xFFFFFF))))
                    .append(Text.literal(cfg.separator).styled(s -> s.withColor(TextColor.fromRgb(cfg.separatorColor & 0xFFFFFF))))
                    .append(body);

            ModConfig.DisplayMode mode = cfg.mode;
            if (mode != ModConfig.DisplayMode.CHAT) {
                overlay.add(line);
            }
            if (mode != ModConfig.DisplayMode.OVERLAY && client.inGameHud != null) {

                Text chatLine = cfg.chatPrefix.isEmpty()
                        ? line
                        : Text.empty().append(Text.literal(cfg.chatPrefix)).append(line);
                client.inGameHud.getChatHud().addMessage(chatLine);
            }
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("[TeamChat] <- v{} {}: {}", version, sender, body.getString());
            }
        });
    }

    private static Text parseBody(String json, MinecraftClient client) {
        ClientPlayNetworkHandler handler = client.getNetworkHandler();
        if (handler != null) {
            try {
                JsonElement element = JsonParser.parseString(json);
                RegistryOps<JsonElement> ops = handler.getRegistryManager().getOps(JsonOps.INSTANCE);
                return TextCodecs.CODEC.parse(ops, element).result().orElseGet(() -> Text.literal(json));
            } catch (Exception ignored) {

            }
        }
        return Text.literal(json);
    }
}
