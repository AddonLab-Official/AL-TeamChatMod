package de.qenox.teamchatmod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("teamchatmod");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static ModConfig instance;
    private static Path path;

    public enum DisplayMode {
        OVERLAY,
        BOTH,
        CHAT
    }

    public enum PositionMode {
        ANCHORED,
        FREE
    }

    public enum Anchor {
        TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT;

        public boolean isRight() {
            return this == TOP_RIGHT || this == BOTTOM_RIGHT;
        }

        public boolean isBottom() {
            return this == BOTTOM_LEFT || this == BOTTOM_RIGHT;
        }
    }

    public enum Align {
        LEFT, CENTER, RIGHT
    }

    public DisplayMode mode = DisplayMode.OVERLAY;

    public PositionMode positionMode = PositionMode.ANCHORED;
    public Anchor anchor = Anchor.TOP_RIGHT;
    public Align align = Align.CENTER;
    public int marginX = 4;
    public int marginY = 4;
    public int freeXPercent = 50;
    public int freeYPercent = 50;

    public int maxLines = 10;
    public int displaySeconds = 8;
    public int scalePercent = 100;
    public int maxWidthPercent = 60;

    public boolean backgroundEnabled = true;
    public int backgroundOpacityPercent = 50;
    public int backgroundColor = 0x000000;
    public int textColor = 0xFFFFFF;
    public int nameColor = 0x55FFFF;
    public String separator = ": ";
    public int separatorColor = 0xAAAAAA;
    public String chatPrefix = "[Team] ";
    public boolean textRainbow = false;
    public boolean textShadow = true;

    public static ModConfig get() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        path = FabricLoader.getInstance().getConfigDir().resolve("teamchatmod.json");
        ModConfig loaded = null;
        try {
            if (Files.exists(path)) {
                loaded = GSON.fromJson(Files.readString(path), ModConfig.class);
            }
        } catch (Exception e) {
            LOGGER.warn("[TeamChat] Could not read {}, using defaults: {}", path, e.getMessage());
        }
        instance = (loaded != null) ? loaded : new ModConfig();
        instance.clamp();
    }

    public void save() {
        clamp();
        try {
            if (path == null) {
                path = FabricLoader.getInstance().getConfigDir().resolve("teamchatmod.json");
            }
            Files.writeString(path, GSON.toJson(this));
        } catch (Exception e) {
            LOGGER.warn("[TeamChat] Could not save config: {}", e.getMessage());
        }
    }

    public void clamp() {
        if (mode == null) {
            mode = DisplayMode.OVERLAY;
        }
        if (positionMode == null) {
            positionMode = PositionMode.ANCHORED;
        }
        if (anchor == null) {
            anchor = Anchor.TOP_RIGHT;
        }
        if (align == null) {
            align = Align.CENTER;
        }
        marginX = clamp(marginX, 0, 400);
        marginY = clamp(marginY, 0, 400);
        freeXPercent = clamp(freeXPercent, 0, 100);
        freeYPercent = clamp(freeYPercent, 0, 100);
        maxLines = clamp(maxLines, 1, 30);
        displaySeconds = clamp(displaySeconds, 1, 60);
        scalePercent = clamp(scalePercent, 20, 200);
        maxWidthPercent = clamp(maxWidthPercent, 20, 100);
        backgroundOpacityPercent = clamp(backgroundOpacityPercent, 0, 100);
        backgroundColor = clamp(backgroundColor, 0x000000, 0xFFFFFF);
        textColor = clamp(textColor, 0x000000, 0xFFFFFF);
        nameColor = clamp(nameColor, 0x000000, 0xFFFFFF);
        separatorColor = clamp(separatorColor, 0x000000, 0xFFFFFF);
        if (separator == null) {
            separator = ": ";
        }
        if (chatPrefix == null) {
            chatPrefix = "";
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
