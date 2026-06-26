package de.qenox.teamchatmod.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import de.qenox.teamchatmod.config.ModConfig;
import de.qenox.teamchatmod.gui.OverlaySettingsScreen;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

public final class TeamChatClientCommand {

    private TeamChatClientCommand() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            LiteralCommandNode<FabricClientCommandSource> root = dispatcher.register(
                    ClientCommandManager.literal("teamchatmod")
                            .then(ClientCommandManager.literal("mode")
                                    .then(ClientCommandManager.literal("overlay")
                                            .executes(c -> setMode(c.getSource(), ModConfig.DisplayMode.OVERLAY)))
                                    .then(ClientCommandManager.literal("both")
                                            .executes(c -> setMode(c.getSource(), ModConfig.DisplayMode.BOTH)))
                                    .then(ClientCommandManager.literal("chat")
                                            .executes(c -> setMode(c.getSource(), ModConfig.DisplayMode.CHAT))))
                            .then(ClientCommandManager.literal("anchor")
                                    .then(ClientCommandManager.literal("topleft")
                                            .executes(c -> setAnchor(c.getSource(), ModConfig.Anchor.TOP_LEFT)))
                                    .then(ClientCommandManager.literal("topright")
                                            .executes(c -> setAnchor(c.getSource(), ModConfig.Anchor.TOP_RIGHT)))
                                    .then(ClientCommandManager.literal("bottomleft")
                                            .executes(c -> setAnchor(c.getSource(), ModConfig.Anchor.BOTTOM_LEFT)))
                                    .then(ClientCommandManager.literal("bottomright")
                                            .executes(c -> setAnchor(c.getSource(), ModConfig.Anchor.BOTTOM_RIGHT))))
                            .then(ClientCommandManager.literal("align")
                                    .then(ClientCommandManager.literal("left")
                                            .executes(c -> setAlign(c.getSource(), ModConfig.Align.LEFT)))
                                    .then(ClientCommandManager.literal("center")
                                            .executes(c -> setAlign(c.getSource(), ModConfig.Align.CENTER)))
                                    .then(ClientCommandManager.literal("right")
                                            .executes(c -> setAlign(c.getSource(), ModConfig.Align.RIGHT))))
                            .then(ClientCommandManager.literal("position")
                                    .then(ClientCommandManager.literal("anchored").executes(c -> {
                                        ModConfig.get().positionMode = ModConfig.PositionMode.ANCHORED;
                                        return saved(c.getSource(), "position mode");
                                    }))
                                    .then(ClientCommandManager.literal("free").executes(c -> {
                                        ModConfig.get().positionMode = ModConfig.PositionMode.FREE;
                                        return saved(c.getSource(), "position mode");
                                    }))
                                    .then(ClientCommandManager.literal("center").executes(c -> {
                                        ModConfig cfg = ModConfig.get();
                                        cfg.positionMode = ModConfig.PositionMode.FREE;
                                        cfg.freeXPercent = 50;
                                        cfg.freeYPercent = 50;
                                        return saved(c.getSource(), "position");
                                    })))
                            .then(ClientCommandManager.literal("background")
                                    .then(ClientCommandManager.literal("on").executes(c -> setBackground(c.getSource(), true)))
                                    .then(ClientCommandManager.literal("off").executes(c -> setBackground(c.getSource(), false))))
                            .then(ClientCommandManager.literal("opacity")
                                    .then(ClientCommandManager.argument("percent", IntegerArgumentType.integer(0, 100))
                                            .executes(c -> {
                                                ModConfig.get().backgroundOpacityPercent = IntegerArgumentType.getInteger(c, "percent");
                                                return saved(c.getSource(), "background opacity");
                                            })))
                            .then(ClientCommandManager.literal("scale")
                                    .then(ClientCommandManager.argument("percent", IntegerArgumentType.integer(20, 200))
                                            .executes(c -> {
                                                ModConfig.get().scalePercent = IntegerArgumentType.getInteger(c, "percent");
                                                return saved(c.getSource(), "scale");
                                            })))
                            .then(ClientCommandManager.literal("time")
                                    .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(1, 60))
                                            .executes(c -> {
                                                ModConfig.get().displaySeconds = IntegerArgumentType.getInteger(c, "seconds");
                                                return saved(c.getSource(), "display time");
                                            })))
                            .then(ClientCommandManager.literal("lines")
                                    .then(ClientCommandManager.argument("count", IntegerArgumentType.integer(1, 30))
                                            .executes(c -> {
                                                ModConfig.get().maxLines = IntegerArgumentType.getInteger(c, "count");
                                                return saved(c.getSource(), "max lines");
                                            })))
                            .then(ClientCommandManager.literal("width")
                                    .then(ClientCommandManager.argument("percent", IntegerArgumentType.integer(20, 100))
                                            .executes(c -> {
                                                ModConfig.get().maxWidthPercent = IntegerArgumentType.getInteger(c, "percent");
                                                return saved(c.getSource(), "max width");
                                            })))
                            .then(ClientCommandManager.literal("shadow")
                                    .then(ClientCommandManager.literal("on").executes(c -> setShadow(c.getSource(), true)))
                                    .then(ClientCommandManager.literal("off").executes(c -> setShadow(c.getSource(), false))))
                            .then(ClientCommandManager.literal("rainbow")
                                    .then(ClientCommandManager.literal("on").executes(c -> setRainbow(c.getSource(), true)))
                                    .then(ClientCommandManager.literal("off").executes(c -> setRainbow(c.getSource(), false))))
                            .then(ClientCommandManager.literal("chatprefix")
                                    .executes(c -> {
                                        ModConfig.get().chatPrefix = "";
                                        return saved(c.getSource(), "chat prefix (cleared)");
                                    })
                                    .then(ClientCommandManager.argument("text", StringArgumentType.greedyString())
                                            .executes(c -> {
                                                String t = StringArgumentType.getString(c, "text");
                                                ModConfig.get().chatPrefix = t.endsWith(" ") ? t : t + " ";
                                                return saved(c.getSource(), "chat prefix");
                                            })))
                            .then(ClientCommandManager.literal("textcolor")
                                    .then(ClientCommandManager.argument("hex", StringArgumentType.word())
                                            .executes(c -> setColor(c.getSource(), StringArgumentType.getString(c, "hex"), true))))
                            .then(ClientCommandManager.literal("bgcolor")
                                    .then(ClientCommandManager.argument("hex", StringArgumentType.word())
                                            .executes(c -> setColor(c.getSource(), StringArgumentType.getString(c, "hex"), false))))
                            .then(ClientCommandManager.literal("namecolor")
                                    .then(ClientCommandManager.argument("hex", StringArgumentType.word())
                                            .executes(c -> setNameColor(c.getSource(), StringArgumentType.getString(c, "hex")))))
                            .then(ClientCommandManager.literal("sepcolor")
                                    .then(ClientCommandManager.argument("hex", StringArgumentType.word())
                                            .executes(c -> setSepColor(c.getSource(), StringArgumentType.getString(c, "hex")))))
                            .then(ClientCommandManager.literal("config").executes(c -> {
                                c.getSource().getClient().execute(() ->
                                        c.getSource().getClient().setScreen(new OverlaySettingsScreen(null)));
                                return 1;
                            }))
                            .then(ClientCommandManager.literal("reload").executes(c -> {
                                ModConfig.load();
                                feedback(c.getSource(), "Reloaded settings from disk.");
                                return 1;
                            }))
                            .executes(c -> {
                                showStatus(c.getSource());
                                return 1;
                            }));

            dispatcher.register(ClientCommandManager.literal("tcmod").redirect(root));
        });
    }

    private static int setMode(FabricClientCommandSource source, ModConfig.DisplayMode mode) {
        ModConfig.get().mode = mode;
        return saved(source, "display mode");
    }

    private static int setAnchor(FabricClientCommandSource source, ModConfig.Anchor anchor) {
        ModConfig.get().anchor = anchor;
        return saved(source, "anchor");
    }

    private static int setAlign(FabricClientCommandSource source, ModConfig.Align align) {
        ModConfig.get().align = align;
        return saved(source, "alignment");
    }

    private static int setShadow(FabricClientCommandSource source, boolean on) {
        ModConfig.get().textShadow = on;
        return saved(source, "text shadow");
    }

    private static int setRainbow(FabricClientCommandSource source, boolean on) {
        ModConfig.get().textRainbow = on;
        return saved(source, "rainbow text");
    }

    private static int setBackground(FabricClientCommandSource source, boolean on) {
        ModConfig.get().backgroundEnabled = on;
        return saved(source, "background");
    }

    private static int setColor(FabricClientCommandSource source, String hex, boolean text) {
        Integer rgb = parseHex(hex);
        if (rgb == null) {
            feedback(source, "Invalid colour '" + hex + "'. Use a hex value like #FFAA00.");
            return 0;
        }
        if (text) {
            ModConfig.get().textColor = rgb;
            ModConfig.get().textRainbow = false;
        } else {
            ModConfig.get().backgroundColor = rgb;
        }
        return saved(source, text ? "text colour" : "background colour");
    }

    private static int setNameColor(FabricClientCommandSource source, String hex) {
        Integer rgb = parseHex(hex);
        if (rgb == null) {
            feedback(source, "Invalid colour '" + hex + "'. Use a hex value like #55FFFF.");
            return 0;
        }
        ModConfig.get().nameColor = rgb;
        return saved(source, "name colour");
    }

    private static int setSepColor(FabricClientCommandSource source, String hex) {
        Integer rgb = parseHex(hex);
        if (rgb == null) {
            feedback(source, "Invalid colour '" + hex + "'. Use a hex value like #AAAAAA.");
            return 0;
        }
        ModConfig.get().separatorColor = rgb;
        return saved(source, "separator colour");
    }

    private static Integer parseHex(String hex) {
        String s = hex.startsWith("#") ? hex.substring(1) : hex;
        try {
            return Integer.parseInt(s, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static int saved(FabricClientCommandSource source, String what) {
        ModConfig.get().save();
        feedback(source, "Updated " + what + ".");
        return 1;
    }

    private static void showStatus(FabricClientCommandSource source) {
        ModConfig c = ModConfig.get();
        feedback(source, "TeamChat — mode: " + c.mode + ", position: " + c.positionMode
                + " (" + c.anchor + "/" + c.align + "), opacity: " + c.backgroundOpacityPercent
                + "%, scale: " + c.scalePercent + "%, time: " + c.displaySeconds + "s, lines: " + c.maxLines
                + ". Use /teamchatmod config for the menu.");
    }

    private static void feedback(FabricClientCommandSource source, String message) {
        source.sendFeedback(Text.literal("[TeamChat] " + message));
    }
}
