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
    public double hudPositionX = 0.98;
    public double hudPositionY = 0.02;
    public int configDockSide = 0;
    public boolean cleanSettingsUi = true;
    public String activeProfileName = "\u041e\u0441\u043d\u043e\u0432\u043d\u043e\u0439";
    public int configBackgroundColor = 0x0A0D14;
    public String anchor = "TOP_RIGHT";
    public float hudScale = 1.0f;
    public int hudBackgroundColor = 0x0A0D14;
    public float hudBackgroundAlpha = 0.88f;
    public int cornerRadius = 10;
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
    public String subtitlesMode = "WORLD_3D";
    public float subtitlesScale = 1.0f;
    public float subtitlesDistance = 2.8f;
    public int subtitlesColor = -1;
    public boolean subtitlesBgEnabled = false;
    public boolean subtitlesSeeThrough = false;
    public int subtitlesBgColor = 0x11111E;
    public float subtitlesBgAlpha = 0.6f;
    public int subtitlesBgRadius = 4;
    public boolean subtitlesTextShadow = true;
    public int subtitlesOffsetMs = 0;
    public boolean subtitlesVisibleInF1 = true;
    public String subtitlesAnimation = "KARAOKE_BOUNCE";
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
    public int subtitlesEmphasisColor = 0x38BDF8;
    public String subtitlesEmphasisStyle = "UNDERLINE_BOLD";
    public boolean subtitlesDropReactionEnabled = true;
    public int subtitlesDropColor = 0xFF2E63;
    public float subtitlesDropSensitivity = 0.55f;
    public String subtitlesDropStyle = "PULSE_SHAKE";
    public boolean showIntroSplash = true;
    public String hudSize = "LARGE";
    public boolean showEqualizer = true;
    public boolean beatBounce = true;
    public boolean hudMiniKaraoke = true;
    public double sub2DPositionX = 0.5;
    public double sub2DPositionY = 0.82;
    public float localMusicVolume = 0.8f;
    public boolean localMusicShuffle = false;
    public boolean localMusicRepeat = false;
    public boolean sprintWordsEnabled = true;
    public float sprintWordsDistance = 3.5f;
    public float sprintWordsHeight = 0.0f;
    public float sprintWordsSpread = 0.35f;
    public int sprintWordsChunkSize = 2;
    public int sprintWordsTrailLength = 5;
    public boolean showHelpInspector = true;
    public int radialLastSelectedIndex = 0;
    public boolean smartDuckingEnabled = true;
    public boolean audioAnalysisEnabled = true;
    public boolean liveSubtitlesEnabled = true;
    public boolean liveWordByWord = true;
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
    public int twitchToastDurationSeconds = 5;
    public String twitchToastPosition = "TOP";
    public boolean twitchAutoCommandEnabled = false;
    public boolean playerNametagBadge = true;
    public boolean showOwnNametagBadge = true;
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
    public String musicSourcePreset = "ALL";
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
                    HudConfig.INSTANCE.anchor = "TOP_RIGHT";
                }
                if (HudConfig.INSTANCE.activeProfileName == null || HudConfig.INSTANCE.activeProfileName.isBlank()) {
                    HudConfig.INSTANCE.activeProfileName = SettingsProfileManager.DEFAULT_PROFILE_NAME;
                }
                if (HudConfig.INSTANCE.hudBackgroundColor == 1710638 && HudConfig.INSTANCE.cornerRadius == 0) {
                    HudConfig.INSTANCE.hudBackgroundColor = 0x0A0D14;
                    HudConfig.INSTANCE.hudBackgroundAlpha = 0.88f;
                    HudConfig.INSTANCE.cornerRadius = 10;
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
                    HudConfig.INSTANCE.subtitlesEmphasisStyle = "UNDERLINE_BOLD";
                }
                if (HudConfig.INSTANCE.subtitlesDropStyle == null || HudConfig.INSTANCE.subtitlesDropStyle.isBlank()) {
                    HudConfig.INSTANCE.subtitlesDropStyle = "PULSE_SHAKE";
                }
                if (Float.isNaN(HudConfig.INSTANCE.subtitlesDropSensitivity) || Float.isInfinite(HudConfig.INSTANCE.subtitlesDropSensitivity) || HudConfig.INSTANCE.subtitlesDropSensitivity <= 0.0f) {
                    HudConfig.INSTANCE.subtitlesDropSensitivity = 0.55f;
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
        this.hudStyle = "MINIMAL_DARK";
        this.hudPositionX = 0.98;
        this.hudPositionY = 0.02;
        this.anchor = "TOP_RIGHT";
        this.configBackgroundColor = 0x0A0D14;
        this.hudScale = 1.0f;
        this.hudBackgroundColor = 0x0A0D14;
        this.hudBackgroundAlpha = 0.88f;
        this.cornerRadius = 10;
        this.showProgressBar = true;
        this.progressBarColor = -13312;
        this.progressBarHeight = 2;
        this.hudDisplayType = "ALWAYS";
        this.popupDurationSeconds = 6;
        this.autoAdaptLayout = true;
        this.customBackgroundFile = "";
        this.customBackgroundAlpha = 1.0f;
        this.pollIntervalMs = 300;
        this.subtitlesEnabled = true;
        this.subtitlesMode = "WORLD_3D";
        this.subtitlesScale = 1.0f;
        this.subtitlesDistance = 2.8f;
        this.subtitlesColor = -1;
        this.subtitlesBgEnabled = false;
        this.subtitlesSeeThrough = false;
        this.subtitlesBgColor = 0x11111E;
        this.subtitlesBgAlpha = 0.6f;
        this.subtitlesBgRadius = 4;
        this.subtitlesTextShadow = true;
        this.subtitlesOffsetMs = 0;
        this.subtitlesFont = "minecraft:default";
        this.subtitlesEmphasisEnabled = true;
        this.subtitlesEmphasisColor = 0x38BDF8;
        this.subtitlesEmphasisStyle = "UNDERLINE_BOLD";
        this.subtitlesDropReactionEnabled = true;
        this.subtitlesDropColor = 0xFF2E63;
        this.subtitlesDropSensitivity = 0.55f;
        this.subtitlesDropStyle = "PULSE_SHAKE";
        this.hudSize = "LARGE";
        this.showEqualizer = true;
        this.beatBounce = true;
        this.hudMiniKaraoke = true;
        this.sub2DPositionX = 0.5;
        this.sub2DPositionY = 0.82;
        this.sprintWordsEnabled = true;
        this.sprintWordsDistance = 3.5f;
        this.sprintWordsHeight = 0.0f;
        this.sprintWordsSpread = 0.35f;
        this.sprintWordsChunkSize = 2;
        this.sprintWordsTrailLength = 5;
        this.radialLastSelectedIndex = 0;
        this.smartDuckingEnabled = true;
    }
}

