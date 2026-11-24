package com.example.yandexmusichud.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.loader.api.FabricLoader;

public class HudConfig {
    public static HudConfig INSTANCE = new HudConfig();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path cachedConfigPath = null;

    private static Path getConfigPath() {
        if (cachedConfigPath == null) {
            try {
                FabricLoader loader = FabricLoader.getInstance();
                if (loader != null && loader.getConfigDir() != null) {
                    cachedConfigPath = loader.getConfigDir().resolve("yandexmusichud.json");
                }
            } catch (Throwable ignored) {
            }
            if (cachedConfigPath == null) {
                cachedConfigPath = Path.of("config", "yandexmusichud.json");
            }
        }
        return cachedConfigPath;
    }
    public boolean enabled = true;
    public String hudStyle = "MINIMAL_DARK";
    public double hudPositionX = 0.8958333333333334;
    public double hudPositionY = 0.11481481481481481;
    public int configDockSide = 0;
    public boolean cleanSettingsUi = true;
    public String activeProfileName = "\u041e\u0441\u043d\u043e\u0432\u043d\u043e\u0439";
    public int configBackgroundColor = 0x0A0D14;
    public String anchor = "CUSTOM";
    public float hudScale = 1.0f;
    public int hudBackgroundColor = 0x0A0D14;
    public float hudBackgroundAlpha = 0.87222224f;
    public int cornerRadius = 0;
    public boolean showProgressBar = true;
    public int progressBarColor = -13312;
    public int progressBarHeight = 2;
    public String hudDisplayType = "ALWAYS";
    public int popupDurationSeconds = 6;
    public boolean autoAdaptLayout = true;
    public String customBackgroundFile = "";
    public float customBackgroundAlpha = 1.0f;
    public int pollIntervalMs = 300;
    public int hideDelaySeconds = 5;
    public int helperPort = 0;
    public boolean pulseSyncIntegration = true;
    public int pulseSyncPort = 2007;
    public boolean subtitlesEnabled = true;
    public String subtitlesMode = "WORLD_FOLLOW";
    public float subtitlesScale = 2.2516448f;
    public float subtitlesDistance = 12.0f;
    public int subtitlesColor = -1;
    public boolean subtitlesBgEnabled = false;
    public boolean subtitlesSeeThrough = true;
    public int subtitlesBgColor = 0x11111E;
    public float subtitlesBgAlpha = 0.6f;
    public int subtitlesBgRadius = 4;
    public boolean subtitlesTextShadow = true;
    public int subtitlesOffsetMs = 0;
    public boolean subtitlesVisibleInF1 = true;
    public String subtitlesAnimation = "KARAOKE_SHAKE";
    public boolean subtitlesOneWordMode = false;
    public int subtitlesActiveColor = -10496;
    public String subtitlesFont = "minecraft:default";
    public float subtitlesShakeSpeed = 0.65f;
    public float subtitlesShakeAmount = 2.5f;
    public float subtitlesWordMaxRotation = 9.0f;
    public int subtitlesWordRotationIntervalMs = 1600;
    public float subtitlesActiveShakeMultiplier = 2.6f;
    public boolean subtitlesUnderlineEnabled = true;
    public int subtitlesUnderlineColor = 0x00E5FF;
    public float subtitlesUnderlineThickness = 1.5f;
    public boolean subtitlesGlitchEnabled = true;
    public int subtitlesGlitchEveryMs = 3500;
    public int subtitlesGlitchDurationMs = 140;
    public float subtitlesGlitchStrength = 2.0f;
    public int subtitlesGlitchColor = 0xFF00FF;
    public boolean subtitlesChromaEnabled = true;
    public float subtitlesChromaStrength = 2.0f;
    public float subtitlesBlurStrength = 1.0f;
    public boolean subtitlesEmphasisEnabled = true;
    public int subtitlesEmphasisColor = 0xF5BC00;
    public String subtitlesEmphasisStyle = "SCALE_POP";
    public boolean subtitlesDropReactionEnabled = true;
    public int subtitlesDropColor = 0xFF2E63;
    public float subtitlesDropSensitivity = 0.70428574f;
    public String subtitlesDropStyle = "COLOR_GLOW";
    public boolean showIntroSplash = true;
    public String hudSize = "COMPACT";
    public boolean showEqualizer = false;
    public boolean beatBounce = false;
    public boolean hudMiniKaraoke = true;
    public double sub2DPositionX = 0.5;
    public double sub2DPositionY = 0.8462962962962963;
    public float localMusicVolume = 0.42948717f;
    public boolean localMusicShuffle = false;
    public boolean localMusicRepeat = false;
    public boolean sprintWordsEnabled = false;
    public float sprintWordsDistance = 12.0f;
    public float sprintWordsHeight = 0.0f;
    public float sprintWordsSpread = 0.35f;
    public int sprintWordsChunkSize = 2;
    public int sprintWordsTrailLength = 8;
    public boolean showHelpInspector = true;
    public int radialLastSelectedIndex = 0;
    public boolean smartDuckingEnabled = false;
    public boolean audioAnalysisEnabled = false;
    public boolean liveSubtitlesEnabled = false;
    public boolean liveWordByWord = false;
    public String liveSttEngine = "AUTO";
    public String googleSpeechApiKey = "";
    public String yandexMusicToken = "";
    public String yandexSignKey = "";
    public boolean twitchEnabled = false;
    public String twitchChannel = "";
    public boolean twitchShowSubs = true;
    public boolean twitchShowRewards = true;
    public boolean twitchShowBits = true;
    public boolean twitchPlaySound = true;
    public int twitchToastDurationSeconds = 8;
    public String twitchToastPosition = "TOP";
    public boolean twitchAutoCommandEnabled = false;
    public boolean playerNametagBadge = false;
    public boolean showOwnNametagBadge = false;
    public boolean tabBadgeEnabled = true;
    public String relayServerUrl = "ws://5.83.140.251:25766";
    public boolean relayServerEnabled = true;
    public boolean safeMode = true;
    public String twitchAutoCommand = "/stream live";
    public boolean daEnabled = true;
    public String daToken = "";
    public boolean daAlertsInHud = true;
    public boolean daSoundEnabled = true;
    public int daMinAmountAlert = 0;
    public boolean hasSeenTutorial = false;
    public boolean initialSetupCompleted = false;
    public String musicSourcePreset = "YANDEX";
    public boolean promptYandexMusicOnStartup = true;
    public String lastSeenChangelogVersion = "";
    public Map<String, Integer> trackOffsets = new ConcurrentHashMap<String, Integer>();
    public Map<String, String> trackStyles = new ConcurrentHashMap<String, String>();
    public transient int hudWidth = 260;
    public transient int hudHeight = 74;

    public int getHudBaseWidth() {
        if ("DYNAMIC_ISLAND".equalsIgnoreCase(this.hudStyle)) {
            return "LARGE".equalsIgnoreCase(this.hudSize) ? 256 : 196;
        }
        return "LARGE".equalsIgnoreCase(this.hudSize) ? 260 : 200;
    }

    public int getHudBaseHeight() {
        if ("DYNAMIC_ISLAND".equalsIgnoreCase(this.hudStyle)) {
            return "LARGE".equalsIgnoreCase(this.hudSize) ? 54 : 44;
        }
        return "LARGE".equalsIgnoreCase(this.hudSize) ? 74 : 62;
    }

    public static void load() {
        Path cfgPath = HudConfig.getConfigPath();
        if (Files.exists(cfgPath, new LinkOption[0])) {
            try {
                String json = Files.readString(cfgPath);
                INSTANCE = (HudConfig)GSON.fromJson(json, HudConfig.class);
                if (INSTANCE == null) {
                    INSTANCE = new HudConfig();
                }
                if (HudConfig.INSTANCE.hudStyle == null || HudConfig.INSTANCE.hudStyle.isEmpty()) {
                    HudConfig.INSTANCE.hudStyle = "MINIMAL_DARK";
                }
                if (HudConfig.INSTANCE.anchor == null || HudConfig.INSTANCE.anchor.isEmpty()) {
                    HudConfig.INSTANCE.anchor = "CUSTOM";
                }
                if (HudConfig.INSTANCE.hudDisplayType == null || HudConfig.INSTANCE.hudDisplayType.isBlank()) {
                    HudConfig.INSTANCE.hudDisplayType = "ALWAYS";
                }
                if (HudConfig.INSTANCE.customBackgroundFile == null) {
                    HudConfig.INSTANCE.customBackgroundFile = "";
                }
                if (HudConfig.INSTANCE.subtitlesMode == null || HudConfig.INSTANCE.subtitlesMode.isBlank()) {
                    HudConfig.INSTANCE.subtitlesMode = "WORLD_FOLLOW";
                }
                if (HudConfig.INSTANCE.subtitlesAnimation == null || HudConfig.INSTANCE.subtitlesAnimation.isBlank()) {
                    HudConfig.INSTANCE.subtitlesAnimation = "KARAOKE_SHAKE";
                }
                if (HudConfig.INSTANCE.subtitlesFont == null || HudConfig.INSTANCE.subtitlesFont.isBlank()) {
                    HudConfig.INSTANCE.subtitlesFont = "minecraft:default";
                }
                if (HudConfig.INSTANCE.hudSize == null || HudConfig.INSTANCE.hudSize.isBlank()) {
                    HudConfig.INSTANCE.hudSize = "COMPACT";
                }
                if (HudConfig.INSTANCE.twitchChannel == null) {
                    HudConfig.INSTANCE.twitchChannel = "";
                }
                if (HudConfig.INSTANCE.twitchToastPosition == null || HudConfig.INSTANCE.twitchToastPosition.isBlank()) {
                    HudConfig.INSTANCE.twitchToastPosition = "TOP";
                }
                if (HudConfig.INSTANCE.relayServerUrl == null || HudConfig.INSTANCE.relayServerUrl.isBlank()) {
                    HudConfig.INSTANCE.relayServerUrl = "ws://5.83.140.251:25766";
                }
                if (HudConfig.INSTANCE.twitchAutoCommand == null || HudConfig.INSTANCE.twitchAutoCommand.isBlank()) {
                    HudConfig.INSTANCE.twitchAutoCommand = "/stream live";
                }
                if (HudConfig.INSTANCE.daToken == null) {
                    HudConfig.INSTANCE.daToken = "";
                }
                if (HudConfig.INSTANCE.musicSourcePreset == null || HudConfig.INSTANCE.musicSourcePreset.isBlank()) {
                    HudConfig.INSTANCE.musicSourcePreset = "YANDEX";
                }
                if (HudConfig.INSTANCE.lastSeenChangelogVersion == null) {
                    HudConfig.INSTANCE.lastSeenChangelogVersion = "";
                }
                if (Double.isNaN(HudConfig.INSTANCE.hudPositionX) || Double.isInfinite(HudConfig.INSTANCE.hudPositionX)) {
                    HudConfig.INSTANCE.hudPositionX = 0.8958333333333334;
                }
                if (Double.isNaN(HudConfig.INSTANCE.hudPositionY) || Double.isInfinite(HudConfig.INSTANCE.hudPositionY)) {
                    HudConfig.INSTANCE.hudPositionY = 0.11481481481481481;
                }
                if (Double.isNaN(HudConfig.INSTANCE.sub2DPositionX) || Double.isInfinite(HudConfig.INSTANCE.sub2DPositionX)) {
                    HudConfig.INSTANCE.sub2DPositionX = 0.5;
                }
                if (Double.isNaN(HudConfig.INSTANCE.sub2DPositionY) || Double.isInfinite(HudConfig.INSTANCE.sub2DPositionY)) {
                    HudConfig.INSTANCE.sub2DPositionY = 0.8462962962962963;
                }
                if (Float.isNaN(HudConfig.INSTANCE.localMusicVolume) || Float.isInfinite(HudConfig.INSTANCE.localMusicVolume)) {
                    HudConfig.INSTANCE.localMusicVolume = 0.42948717f;
                }
                HudConfig.INSTANCE.localMusicVolume = Math.max(0.0f, Math.min(1.0f, HudConfig.INSTANCE.localMusicVolume));
                if (HudConfig.INSTANCE.activeProfileName == null || HudConfig.INSTANCE.activeProfileName.isBlank()) {
                    HudConfig.INSTANCE.activeProfileName = SettingsProfileManager.DEFAULT_PROFILE_NAME;
                }
                if (HudConfig.INSTANCE.hudBackgroundColor == 1710638 && HudConfig.INSTANCE.cornerRadius == 0) {
                    HudConfig.INSTANCE.hudBackgroundColor = 0x0A0D14;
                    HudConfig.INSTANCE.hudBackgroundAlpha = 0.87222224f;
                    HudConfig.INSTANCE.cornerRadius = 0;
                }
                if (HudConfig.INSTANCE.configBackgroundColor == 0x0D0F18) {
                    HudConfig.INSTANCE.configBackgroundColor = 0x0A0D14;
                }
                Map<String, Integer> loadedOffsets = HudConfig.INSTANCE.trackOffsets;
                HudConfig.INSTANCE.trackOffsets = new ConcurrentHashMap<String, Integer>();
                if (loadedOffsets != null) {
                    for (Map.Entry<String, Integer> entry : loadedOffsets.entrySet()) {
                        if (entry.getKey() != null && entry.getValue() != null) {
                            HudConfig.INSTANCE.trackOffsets.put(entry.getKey(), entry.getValue());
                        }
                    }
                }
                Map<String, String> loadedStyles = HudConfig.INSTANCE.trackStyles;
                HudConfig.INSTANCE.trackStyles = new ConcurrentHashMap<String, String>();
                if (loadedStyles != null) {
                    for (Map.Entry<String, String> entry : loadedStyles.entrySet()) {
                        if (entry.getKey() != null && entry.getValue() != null) {
                            HudConfig.INSTANCE.trackStyles.put(entry.getKey(), entry.getValue());
                        }
                    }
                }
                if (HudConfig.INSTANCE.yandexMusicToken != null) {
                    HudConfig.INSTANCE.yandexMusicToken = com.example.yandexmusichud.hud.YandexMusicSettingsScreen.sanitizeToken(HudConfig.INSTANCE.yandexMusicToken);
                } else {
                    HudConfig.INSTANCE.yandexMusicToken = "";
                }
                if (HudConfig.INSTANCE.yandexSignKey == null) {
                    HudConfig.INSTANCE.yandexSignKey = "";
                }
                if (HudConfig.INSTANCE.liveSttEngine == null || HudConfig.INSTANCE.liveSttEngine.isEmpty()) {
                    HudConfig.INSTANCE.liveSttEngine = "AUTO";
                }
                if (HudConfig.INSTANCE.googleSpeechApiKey == null) {
                    HudConfig.INSTANCE.googleSpeechApiKey = "";
                }
                if ("GOOGLE".equalsIgnoreCase(HudConfig.INSTANCE.liveSttEngine) && HudConfig.INSTANCE.googleSpeechApiKey.isBlank()) {
                    HudConfig.INSTANCE.liveSttEngine = "AUTO";
                }
                if (Float.isNaN(HudConfig.INSTANCE.subtitlesShakeSpeed) || HudConfig.INSTANCE.subtitlesShakeSpeed < 0.0f) {
                    HudConfig.INSTANCE.subtitlesShakeSpeed = 0.65f;
                }
                if (Float.isNaN(HudConfig.INSTANCE.subtitlesShakeAmount) || HudConfig.INSTANCE.subtitlesShakeAmount <= 0.0f) {
                    HudConfig.INSTANCE.subtitlesShakeAmount = 2.5f;
                }
                if (Float.isNaN(HudConfig.INSTANCE.subtitlesWordMaxRotation) || HudConfig.INSTANCE.subtitlesWordMaxRotation < 0.0f) {
                    HudConfig.INSTANCE.subtitlesWordMaxRotation = 9.0f;
                }
                if (HudConfig.INSTANCE.subtitlesWordRotationIntervalMs <= 0) {
                    HudConfig.INSTANCE.subtitlesWordRotationIntervalMs = 1600;
                }
                if (Float.isNaN(HudConfig.INSTANCE.subtitlesActiveShakeMultiplier) || HudConfig.INSTANCE.subtitlesActiveShakeMultiplier <= 0.0f) {
                    HudConfig.INSTANCE.subtitlesActiveShakeMultiplier = 2.6f;
                }
                if (Float.isNaN(HudConfig.INSTANCE.subtitlesUnderlineThickness) || HudConfig.INSTANCE.subtitlesUnderlineThickness <= 0.0f) {
                    HudConfig.INSTANCE.subtitlesUnderlineThickness = 1.5f;
                }
                if (HudConfig.INSTANCE.subtitlesGlitchEveryMs <= 0) {
                    HudConfig.INSTANCE.subtitlesGlitchEveryMs = 3500;
                }
                if (HudConfig.INSTANCE.subtitlesGlitchDurationMs <= 0) {
                    HudConfig.INSTANCE.subtitlesGlitchDurationMs = 140;
                }
                if (Float.isNaN(HudConfig.INSTANCE.subtitlesGlitchStrength) || HudConfig.INSTANCE.subtitlesGlitchStrength <= 0.0f) {
                    HudConfig.INSTANCE.subtitlesGlitchStrength = 2.0f;
                }
                if (Float.isNaN(HudConfig.INSTANCE.subtitlesChromaStrength) || HudConfig.INSTANCE.subtitlesChromaStrength <= 0.0f) {
                    HudConfig.INSTANCE.subtitlesChromaStrength = 2.0f;
                }
                if (Float.isNaN(HudConfig.INSTANCE.subtitlesBlurStrength) || HudConfig.INSTANCE.subtitlesBlurStrength <= 0.0f) {
                    HudConfig.INSTANCE.subtitlesBlurStrength = 1.0f;
                }
                if (HudConfig.INSTANCE.subtitlesEmphasisStyle == null || HudConfig.INSTANCE.subtitlesEmphasisStyle.isBlank()) {
                    HudConfig.INSTANCE.subtitlesEmphasisStyle = "SCALE_POP";
                }
                if (HudConfig.INSTANCE.subtitlesDropStyle == null || HudConfig.INSTANCE.subtitlesDropStyle.isBlank()) {
                    HudConfig.INSTANCE.subtitlesDropStyle = "COLOR_GLOW";
                }
                if (Float.isNaN(HudConfig.INSTANCE.subtitlesDropSensitivity) || Float.isInfinite(HudConfig.INSTANCE.subtitlesDropSensitivity) || HudConfig.INSTANCE.subtitlesDropSensitivity <= 0.0f) {
                    HudConfig.INSTANCE.subtitlesDropSensitivity = 0.70428574f;
                }
                HudConfig.INSTANCE.subtitlesDropSensitivity = Math.max(0.10f, Math.min(1.0f, HudConfig.INSTANCE.subtitlesDropSensitivity));
            }
            catch (Exception e) {
                try {
                    Path backupPath = cfgPath.resolveSibling("yandexmusichud.json.broken-" + System.currentTimeMillis());
                    Files.copy(cfgPath, backupPath, StandardCopyOption.REPLACE_EXISTING);
                }
                catch (Exception ignored) {
                }
                INSTANCE = new HudConfig();
            }
        }
        HudConfig.save();
        SettingsProfileManager.load();
    }

    public static synchronized void save() {
        try {
            if (INSTANCE != null && INSTANCE.yandexMusicToken != null) {
                INSTANCE.yandexMusicToken = com.example.yandexmusichud.hud.YandexMusicSettingsScreen.sanitizeToken(INSTANCE.yandexMusicToken);
            }
            Path cfgPath = HudConfig.getConfigPath();
            Files.createDirectories(cfgPath.getParent(), new FileAttribute[0]);
            Path tmpPath = cfgPath.resolveSibling("yandexmusichud.json.tmp");
            Files.writeString(tmpPath, (CharSequence)GSON.toJson((Object)INSTANCE), new OpenOption[0]);
            try {
                Files.move(tmpPath, cfgPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (Exception moveEx) {
                Files.move(tmpPath, cfgPath, StandardCopyOption.REPLACE_EXISTING);
            }
            SettingsProfileManager.syncActiveProfileFromConfig();
        }
        catch (IOException iOException) {

        }
    }

    public void setTrackStyle(String artist, String title, int color, int activeColor, String mode, float scale) {
        this.setTrackStyle(artist, title, color, activeColor, mode, scale, "minecraft:default");
    }

    private static String buildTrackKey(String artist, String title) {
        return (artist + "___" + title).toLowerCase(Locale.ROOT);
    }

    public void setTrackStyle(String artist, String title, int color, int activeColor, String mode, float scale, String font) {
        if (this.trackStyles == null) {
            this.trackStyles = new ConcurrentHashMap<String, String>();
        }
        if (artist == null || title == null) {
            return;
        }
        String key = HudConfig.buildTrackKey(artist, title);
        String safeFont = (font != null && !font.isEmpty() && !"minecraft".equalsIgnoreCase(font.trim())) ? font.trim() : "minecraft:default";
        this.trackStyles.put(key, color + ":" + activeColor + ":" + mode + ":" + scale + ":" + safeFont);
    }

    public String getTrackFont(String artist, String title, String defaultVal) {
        if (this.trackStyles == null || this.trackStyles.isEmpty() || artist == null || title == null) {
            return defaultVal;
        }
        String key = HudConfig.buildTrackKey(artist, title);
        String val = this.trackStyles.get(key);
        if (val != null) {
            String[] parts = val.split(":", 5);
            if (parts.length >= 5) {
                String f = parts[4].trim();
                if ("minecraft".equalsIgnoreCase(f) || f.isEmpty()) {
                    return "minecraft:default";
                }
                return f;
            }
        }
        return defaultVal;
    }

    public int getTrackColor(String artist, String title, int defaultVal) {
        if (this.trackStyles == null || this.trackStyles.isEmpty() || artist == null || title == null) {
            return defaultVal;
        }
        String key = HudConfig.buildTrackKey(artist, title);
        String val = this.trackStyles.get(key);
        if (val != null) {
            String[] parts = val.split(":");
            if (parts.length >= 1) {
                try {
                    return Integer.parseInt(parts[0]);
                } catch (Exception ignored) {}
            }
        }
        return defaultVal;
    }

    public int getTrackActiveColor(String artist, String title, int defaultVal) {
        if (this.trackStyles == null || this.trackStyles.isEmpty() || artist == null || title == null) {
            return defaultVal;
        }
        String key = HudConfig.buildTrackKey(artist, title);
        String val = this.trackStyles.get(key);
        if (val != null) {
            String[] parts = val.split(":");
            if (parts.length >= 2) {
                try {
                    return Integer.parseInt(parts[1]);
                } catch (Exception ignored) {}
            }
        }
        return defaultVal;
    }

    public String getTrackMode(String artist, String title, String defaultVal) {
        if (this.trackStyles == null || this.trackStyles.isEmpty() || artist == null || title == null) {
            return defaultVal;
        }
        String key = HudConfig.buildTrackKey(artist, title);
        String val = this.trackStyles.get(key);
        if (val != null) {
            String[] parts = val.split(":");
            if (parts.length >= 3 && !parts[2].equalsIgnoreCase("DEFAULT")) {
                return parts[2];
            }
        }
        return defaultVal;
    }

    public float getTrackScale(String artist, String title, float defaultVal) {
        if (this.trackStyles == null || this.trackStyles.isEmpty() || artist == null || title == null) {
            return defaultVal;
        }
        String key = HudConfig.buildTrackKey(artist, title);
        String val = this.trackStyles.get(key);
        if (val != null) {
            String[] parts = val.split(":");
            if (parts.length >= 4) {
                try {
                    return Float.parseFloat(parts[3]);
                } catch (Exception ignored) {}
            }
        }
        return defaultVal;
    }

    public int getTrackSyncOffset(String artist, String title) {
        if (this.trackOffsets == null || this.trackOffsets.isEmpty() || artist == null || title == null) {
            return 0;
        }
        String key = HudConfig.buildTrackKey(artist, title);
        Integer offset = this.trackOffsets.get(key);
        return offset != null ? offset : 0;
    }

    public void setTrackSyncOffset(String artist, String title, int offsetMs) {
        if (this.trackOffsets == null) {
            this.trackOffsets = new ConcurrentHashMap<String, Integer>();
        }
        if (artist == null || title == null) {
            return;
        }
        String key = HudConfig.buildTrackKey(artist, title);
        if (offsetMs == 0) {
            this.trackOffsets.remove(key);
        } else {
            this.trackOffsets.put(key, offsetMs);
        }
        HudConfig.save();
    }


    public int getAbsoluteX(int screenWidth, int widgetWidth) {
        String safeAnchor = this.anchor != null ? this.anchor : "CUSTOM";
        return switch (safeAnchor) {
            case "TOP_RIGHT", "BOTTOM_RIGHT" -> (int)((double)screenWidth * this.hudPositionX) - widgetWidth;
            case "TOP_LEFT", "BOTTOM_LEFT" -> (int)((double)screenWidth * this.hudPositionX);
            default -> (int)((double)screenWidth * this.hudPositionX) - widgetWidth / 2;
        };
    }

    public int getAbsoluteY(int screenHeight, int widgetHeight) {
        String safeAnchor = this.anchor != null ? this.anchor : "CUSTOM";
        return switch (safeAnchor) {
            case "BOTTOM_LEFT", "BOTTOM_RIGHT" -> (int)((double)screenHeight * this.hudPositionY) - widgetHeight;
            case "TOP_LEFT", "TOP_RIGHT" -> (int)((double)screenHeight * this.hudPositionY);
            default -> (int)((double)screenHeight * this.hudPositionY) - widgetHeight / 2;
        };
    }

    public void setFromAbsolute(int x, int y, int screenWidth, int screenHeight, int widgetWidth, int widgetHeight) {
        int snapThreshold = 15;
        boolean nearLeft = x < snapThreshold;
        boolean nearRight = screenWidth - (x + widgetWidth) < snapThreshold;
        boolean nearTop = y < snapThreshold;
        boolean nearBottom = screenHeight - (y + widgetHeight) < snapThreshold;
        boolean bl = nearBottom;
        if (nearRight && nearTop) {
            this.anchor = "TOP_RIGHT";
            this.hudPositionX = (double)(x + widgetWidth) / (double)screenWidth;
            this.hudPositionY = (double)y / (double)screenHeight;
        } else if (nearLeft && nearTop) {
            this.anchor = "TOP_LEFT";
            this.hudPositionX = (double)x / (double)screenWidth;
            this.hudPositionY = (double)y / (double)screenHeight;
        } else if (nearRight && nearBottom) {
            this.anchor = "BOTTOM_RIGHT";
            this.hudPositionX = (double)(x + widgetWidth) / (double)screenWidth;
            this.hudPositionY = (double)(y + widgetHeight) / (double)screenHeight;
        } else if (nearLeft && nearBottom) {
            this.anchor = "BOTTOM_LEFT";
            this.hudPositionX = (double)x / (double)screenWidth;
            this.hudPositionY = (double)(y + widgetHeight) / (double)screenHeight;
        } else {
            this.anchor = "CUSTOM";
            this.hudPositionX = (double)(x + widgetWidth / 2) / (double)screenWidth;
            this.hudPositionY = (double)(y + widgetHeight / 2) / (double)screenHeight;
        }
    }

    public void resetToDefault() {
        this.enabled = true;
        this.hudStyle = "MINIMAL_DARK";
        this.hudPositionX = 0.8958333333333334;
        this.hudPositionY = 0.11481481481481481;
        this.configDockSide = 0;
        this.anchor = "CUSTOM";
        this.configBackgroundColor = 0x0A0D14;
        this.hudScale = 1.0f;
        this.hudBackgroundColor = 0x0A0D14;
        this.hudBackgroundAlpha = 0.87222224f;
        this.cornerRadius = 0;
        this.showProgressBar = true;
        this.progressBarColor = -13312;
        this.progressBarHeight = 2;
        this.hudDisplayType = "ALWAYS";
        this.popupDurationSeconds = 6;
        this.autoAdaptLayout = true;
        this.customBackgroundFile = "";
        this.customBackgroundAlpha = 1.0f;
        this.pollIntervalMs = 300;
        this.hideDelaySeconds = 5;
        this.subtitlesEnabled = true;
        this.subtitlesMode = "WORLD_FOLLOW";
        this.subtitlesScale = 2.2516448f;
        this.subtitlesDistance = 12.0f;
        this.subtitlesColor = -1;
        this.subtitlesBgEnabled = false;
        this.subtitlesSeeThrough = true;
        this.subtitlesBgColor = 0x11111E;
        this.subtitlesBgAlpha = 0.6f;
        this.subtitlesBgRadius = 4;
        this.subtitlesTextShadow = true;
        this.subtitlesOffsetMs = 0;
        this.subtitlesVisibleInF1 = true;
        this.subtitlesAnimation = "KARAOKE_SHAKE";
        this.subtitlesOneWordMode = false;
        this.subtitlesActiveColor = -10496;
        this.subtitlesFont = "minecraft:default";
        this.subtitlesEmphasisEnabled = true;
        this.subtitlesEmphasisColor = 0xF5BC00;
        this.subtitlesEmphasisStyle = "SCALE_POP";
        this.subtitlesDropReactionEnabled = true;
        this.subtitlesDropColor = 0xFF2E63;
        this.subtitlesDropSensitivity = 0.70428574f;
        this.subtitlesDropStyle = "COLOR_GLOW";
        this.hudSize = "COMPACT";
        this.showEqualizer = false;
        this.beatBounce = false;
        this.hudMiniKaraoke = true;
        this.sub2DPositionX = 0.5;
        this.sub2DPositionY = 0.8462962962962963;
        this.localMusicVolume = 0.42948717f;
        this.sprintWordsEnabled = false;
        this.sprintWordsDistance = 12.0f;
        this.sprintWordsHeight = 0.0f;
        this.sprintWordsSpread = 0.35f;
        this.sprintWordsChunkSize = 2;
        this.sprintWordsTrailLength = 8;
        this.radialLastSelectedIndex = 0;
        this.smartDuckingEnabled = false;
        this.audioAnalysisEnabled = false;
        this.liveSubtitlesEnabled = false;
        this.liveWordByWord = false;
        this.twitchToastDurationSeconds = 8;
        this.playerNametagBadge = false;
        this.showOwnNametagBadge = false;
        this.tabBadgeEnabled = true;
        this.musicSourcePreset = "YANDEX";
    }
}

