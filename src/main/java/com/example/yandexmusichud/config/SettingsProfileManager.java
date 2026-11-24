package com.example.yandexmusichud.config;

import com.example.yandexmusichud.texture.CustomBackgroundManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;

public class SettingsProfileManager {
    public static final String DEFAULT_PROFILE_NAME = "\u041e\u0441\u043d\u043e\u0432\u043d\u043e\u0439";
    private static final String EXPORT_PREFIX = "MSPROF1:";
    private static final int[] ACCENT_CYCLE = new int[]{0x38BDF8, 0x10B981, 0xA855F7, 0xF59E0B, 0xEC4899, 0x14B8A6};
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Gson COMPACT_GSON = new GsonBuilder().create();
    private static Path pathOverride = null;
    private static Path cachedDefaultPath = null;
    private static ProfilesStore store = new ProfilesStore();
    private static boolean loaded = false;
    private static boolean applyingProfile = false;

    public static class ProfileSnapshot {
        public boolean enabled = true;
        public String hudStyle = "MINIMAL_DARK";
        public double hudPositionX = 0.8958333333333334;
        public double hudPositionY = 0.11481481481481481;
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
        public String hudSize = "COMPACT";
        public boolean showEqualizer = false;
        public boolean beatBounce = false;
        public boolean hudMiniKaraoke = true;
        public double sub2DPositionX = 0.5;
        public double sub2DPositionY = 0.8462962962962963;
        public boolean sprintWordsEnabled = false;
        public float sprintWordsDistance = 12.0f;
        public float sprintWordsHeight = 0.0f;
        public float sprintWordsSpread = 0.35f;
        public int sprintWordsChunkSize = 2;
        public int sprintWordsTrailLength = 8;
        public boolean showHelpInspector = true;
        public boolean smartDuckingEnabled = false;
        public boolean audioAnalysisEnabled = false;
        public boolean liveSubtitlesEnabled = false;
        public boolean liveWordByWord = false;
        public boolean playerNametagBadge = false;
        public boolean showOwnNametagBadge = false;
        public boolean tabBadgeEnabled = true;

        public static ProfileSnapshot captureFrom(HudConfig cfg) {
            ProfileSnapshot s = new ProfileSnapshot();
            if (cfg == null) {
                return s;
            }
            s.enabled = cfg.enabled;
            s.hudStyle = cfg.hudStyle;
            s.hudPositionX = cfg.hudPositionX;
            s.hudPositionY = cfg.hudPositionY;
            s.configBackgroundColor = cfg.configBackgroundColor;
            s.anchor = cfg.anchor;
            s.hudScale = cfg.hudScale;
            s.hudBackgroundColor = cfg.hudBackgroundColor;
            s.hudBackgroundAlpha = cfg.hudBackgroundAlpha;
            s.cornerRadius = cfg.cornerRadius;
            s.showProgressBar = cfg.showProgressBar;
            s.progressBarColor = cfg.progressBarColor;
            s.progressBarHeight = cfg.progressBarHeight;
            s.hudDisplayType = cfg.hudDisplayType;
            s.popupDurationSeconds = cfg.popupDurationSeconds;
            s.autoAdaptLayout = cfg.autoAdaptLayout;
            s.customBackgroundFile = cfg.customBackgroundFile != null ? cfg.customBackgroundFile : "";
            s.customBackgroundAlpha = cfg.customBackgroundAlpha;
            s.pollIntervalMs = cfg.pollIntervalMs;
            s.hideDelaySeconds = cfg.hideDelaySeconds;
            s.subtitlesEnabled = cfg.subtitlesEnabled;
            s.subtitlesMode = cfg.subtitlesMode;
            s.subtitlesScale = cfg.subtitlesScale;
            s.subtitlesDistance = cfg.subtitlesDistance;
            s.subtitlesColor = cfg.subtitlesColor;
            s.subtitlesBgEnabled = cfg.subtitlesBgEnabled;
            s.subtitlesSeeThrough = cfg.subtitlesSeeThrough;
            s.subtitlesBgColor = cfg.subtitlesBgColor;
            s.subtitlesBgAlpha = cfg.subtitlesBgAlpha;
            s.subtitlesBgRadius = cfg.subtitlesBgRadius;
            s.subtitlesTextShadow = cfg.subtitlesTextShadow;
            s.subtitlesOffsetMs = cfg.subtitlesOffsetMs;
            s.subtitlesVisibleInF1 = cfg.subtitlesVisibleInF1;
            s.subtitlesAnimation = cfg.subtitlesAnimation;
            s.subtitlesOneWordMode = cfg.subtitlesOneWordMode;
            s.subtitlesActiveColor = cfg.subtitlesActiveColor;
            s.subtitlesFont = cfg.subtitlesFont;
            s.subtitlesShakeSpeed = cfg.subtitlesShakeSpeed;
            s.subtitlesShakeAmount = cfg.subtitlesShakeAmount;
            s.subtitlesWordMaxRotation = cfg.subtitlesWordMaxRotation;
            s.subtitlesWordRotationIntervalMs = cfg.subtitlesWordRotationIntervalMs;
            s.subtitlesActiveShakeMultiplier = cfg.subtitlesActiveShakeMultiplier;
            s.subtitlesUnderlineEnabled = cfg.subtitlesUnderlineEnabled;
            s.subtitlesUnderlineColor = cfg.subtitlesUnderlineColor;
            s.subtitlesUnderlineThickness = cfg.subtitlesUnderlineThickness;
            s.subtitlesGlitchEnabled = cfg.subtitlesGlitchEnabled;
            s.subtitlesGlitchEveryMs = cfg.subtitlesGlitchEveryMs;
            s.subtitlesGlitchDurationMs = cfg.subtitlesGlitchDurationMs;
            s.subtitlesGlitchStrength = cfg.subtitlesGlitchStrength;
            s.subtitlesGlitchColor = cfg.subtitlesGlitchColor;
            s.subtitlesChromaEnabled = cfg.subtitlesChromaEnabled;
            s.subtitlesChromaStrength = cfg.subtitlesChromaStrength;
            s.subtitlesBlurStrength = cfg.subtitlesBlurStrength;
            s.subtitlesEmphasisEnabled = cfg.subtitlesEmphasisEnabled;
            s.subtitlesEmphasisColor = cfg.subtitlesEmphasisColor;
            s.subtitlesEmphasisStyle = cfg.subtitlesEmphasisStyle;
            s.subtitlesDropReactionEnabled = cfg.subtitlesDropReactionEnabled;
            s.subtitlesDropColor = cfg.subtitlesDropColor;
            s.subtitlesDropSensitivity = cfg.subtitlesDropSensitivity;
            s.subtitlesDropStyle = cfg.subtitlesDropStyle;
            s.hudSize = cfg.hudSize;
            s.showEqualizer = cfg.showEqualizer;
            s.beatBounce = cfg.beatBounce;
            s.hudMiniKaraoke = cfg.hudMiniKaraoke;
            s.sub2DPositionX = cfg.sub2DPositionX;
            s.sub2DPositionY = cfg.sub2DPositionY;
            s.sprintWordsEnabled = cfg.sprintWordsEnabled;
            s.sprintWordsDistance = cfg.sprintWordsDistance;
            s.sprintWordsHeight = cfg.sprintWordsHeight;
            s.sprintWordsSpread = cfg.sprintWordsSpread;
            s.sprintWordsChunkSize = cfg.sprintWordsChunkSize;
            s.sprintWordsTrailLength = cfg.sprintWordsTrailLength;
            s.showHelpInspector = cfg.showHelpInspector;
            s.smartDuckingEnabled = cfg.smartDuckingEnabled;
            s.audioAnalysisEnabled = cfg.audioAnalysisEnabled;
            s.liveSubtitlesEnabled = cfg.liveSubtitlesEnabled;
            s.liveWordByWord = cfg.liveWordByWord;
            s.playerNametagBadge = cfg.playerNametagBadge;
            s.showOwnNametagBadge = cfg.showOwnNametagBadge;
            s.tabBadgeEnabled = cfg.tabBadgeEnabled;
            s.sanitize();
            return s;
        }

        public void applyTo(HudConfig cfg) {
            if (cfg == null) {
                return;
            }
            this.sanitize();
            cfg.enabled = this.enabled;
            cfg.hudStyle = this.hudStyle;
            cfg.hudPositionX = this.hudPositionX;
            cfg.hudPositionY = this.hudPositionY;
            cfg.configBackgroundColor = this.configBackgroundColor;
            cfg.anchor = this.anchor;
            cfg.hudScale = this.hudScale;
            cfg.hudBackgroundColor = this.hudBackgroundColor;
            cfg.hudBackgroundAlpha = this.hudBackgroundAlpha;
            cfg.cornerRadius = this.cornerRadius;
            cfg.showProgressBar = this.showProgressBar;
            cfg.progressBarColor = this.progressBarColor;
            cfg.progressBarHeight = this.progressBarHeight;
            cfg.hudDisplayType = this.hudDisplayType;
            cfg.popupDurationSeconds = this.popupDurationSeconds;
            cfg.autoAdaptLayout = this.autoAdaptLayout;
            cfg.customBackgroundFile = this.customBackgroundFile != null ? this.customBackgroundFile : "";
            cfg.customBackgroundAlpha = this.customBackgroundAlpha;
            cfg.pollIntervalMs = this.pollIntervalMs;
            cfg.hideDelaySeconds = this.hideDelaySeconds;
            cfg.subtitlesEnabled = this.subtitlesEnabled;
            cfg.subtitlesMode = this.subtitlesMode;
            cfg.subtitlesScale = this.subtitlesScale;
            cfg.subtitlesDistance = this.subtitlesDistance;
            cfg.subtitlesColor = this.subtitlesColor;
            cfg.subtitlesBgEnabled = this.subtitlesBgEnabled;
            cfg.subtitlesSeeThrough = this.subtitlesSeeThrough;
            cfg.subtitlesBgColor = this.subtitlesBgColor;
            cfg.subtitlesBgAlpha = this.subtitlesBgAlpha;
            cfg.subtitlesBgRadius = this.subtitlesBgRadius;
            cfg.subtitlesTextShadow = this.subtitlesTextShadow;
            cfg.subtitlesOffsetMs = this.subtitlesOffsetMs;
            cfg.subtitlesVisibleInF1 = this.subtitlesVisibleInF1;
            cfg.subtitlesAnimation = this.subtitlesAnimation;
            cfg.subtitlesOneWordMode = this.subtitlesOneWordMode;
            cfg.subtitlesActiveColor = this.subtitlesActiveColor;
            cfg.subtitlesFont = this.subtitlesFont;
            cfg.subtitlesShakeSpeed = this.subtitlesShakeSpeed;
            cfg.subtitlesShakeAmount = this.subtitlesShakeAmount;
            cfg.subtitlesWordMaxRotation = this.subtitlesWordMaxRotation;
            cfg.subtitlesWordRotationIntervalMs = this.subtitlesWordRotationIntervalMs;
            cfg.subtitlesActiveShakeMultiplier = this.subtitlesActiveShakeMultiplier;
            cfg.subtitlesUnderlineEnabled = this.subtitlesUnderlineEnabled;
            cfg.subtitlesUnderlineColor = this.subtitlesUnderlineColor;
            cfg.subtitlesUnderlineThickness = this.subtitlesUnderlineThickness;
            cfg.subtitlesGlitchEnabled = this.subtitlesGlitchEnabled;
            cfg.subtitlesGlitchEveryMs = this.subtitlesGlitchEveryMs;
            cfg.subtitlesGlitchDurationMs = this.subtitlesGlitchDurationMs;
            cfg.subtitlesGlitchStrength = this.subtitlesGlitchStrength;
            cfg.subtitlesGlitchColor = this.subtitlesGlitchColor;
            cfg.subtitlesChromaEnabled = this.subtitlesChromaEnabled;
            cfg.subtitlesChromaStrength = this.subtitlesChromaStrength;
            cfg.subtitlesBlurStrength = this.subtitlesBlurStrength;
            cfg.subtitlesEmphasisEnabled = this.subtitlesEmphasisEnabled;
            cfg.subtitlesEmphasisColor = this.subtitlesEmphasisColor;
            cfg.subtitlesEmphasisStyle = this.subtitlesEmphasisStyle;
            cfg.subtitlesDropReactionEnabled = this.subtitlesDropReactionEnabled;
            cfg.subtitlesDropColor = this.subtitlesDropColor;
            cfg.subtitlesDropSensitivity = this.subtitlesDropSensitivity;
            cfg.subtitlesDropStyle = this.subtitlesDropStyle;
            cfg.hudSize = this.hudSize;
            cfg.showEqualizer = this.showEqualizer;
            cfg.beatBounce = this.beatBounce;
            cfg.hudMiniKaraoke = this.hudMiniKaraoke;
            cfg.sub2DPositionX = this.sub2DPositionX;
            cfg.sub2DPositionY = this.sub2DPositionY;
            cfg.sprintWordsEnabled = this.sprintWordsEnabled;
            cfg.sprintWordsDistance = this.sprintWordsDistance;
            cfg.sprintWordsHeight = this.sprintWordsHeight;
            cfg.sprintWordsSpread = this.sprintWordsSpread;
            cfg.sprintWordsChunkSize = this.sprintWordsChunkSize;
            cfg.sprintWordsTrailLength = this.sprintWordsTrailLength;
            cfg.showHelpInspector = this.showHelpInspector;
            cfg.smartDuckingEnabled = this.smartDuckingEnabled;
            cfg.audioAnalysisEnabled = this.audioAnalysisEnabled;
            cfg.liveSubtitlesEnabled = this.liveSubtitlesEnabled;
            cfg.liveWordByWord = this.liveWordByWord;
            cfg.playerNametagBadge = this.playerNametagBadge;
            cfg.showOwnNametagBadge = this.showOwnNametagBadge;
            cfg.tabBadgeEnabled = this.tabBadgeEnabled;
        }

        public void sanitize() {
            if (this.hudStyle == null || this.hudStyle.isBlank()) this.hudStyle = "MINIMAL_DARK";
            if (this.anchor == null || this.anchor.isBlank()) this.anchor = "CUSTOM";
            if (this.hudDisplayType == null || this.hudDisplayType.isBlank()) this.hudDisplayType = "ALWAYS";
            if (this.customBackgroundFile == null) this.customBackgroundFile = "";
            if (this.subtitlesMode == null || this.subtitlesMode.isBlank()) this.subtitlesMode = "WORLD_FOLLOW";
            if (this.subtitlesAnimation == null || this.subtitlesAnimation.isBlank()) this.subtitlesAnimation = "KARAOKE_SHAKE";
            if (this.subtitlesFont == null || this.subtitlesFont.isBlank()) this.subtitlesFont = "minecraft:default";
            if (this.hudSize == null || this.hudSize.isBlank()) this.hudSize = "COMPACT";
            if (Double.isNaN(this.hudPositionX) || Double.isInfinite(this.hudPositionX)) this.hudPositionX = 0.8958333333333334;
            if (Double.isNaN(this.hudPositionY) || Double.isInfinite(this.hudPositionY)) this.hudPositionY = 0.11481481481481481;
            this.hudPositionX = Math.max(0.0, Math.min(1.0, this.hudPositionX));
            this.hudPositionY = Math.max(0.0, Math.min(1.0, this.hudPositionY));
            if (Float.isNaN(this.hudScale) || Float.isInfinite(this.hudScale)) this.hudScale = 1.0f;
            this.hudScale = Math.max(0.2f, Math.min(4.0f, this.hudScale));
            if (Float.isNaN(this.hudBackgroundAlpha)) this.hudBackgroundAlpha = 0.87222224f;
            this.hudBackgroundAlpha = Math.max(0.0f, Math.min(1.0f, this.hudBackgroundAlpha));
            if (Float.isNaN(this.customBackgroundAlpha)) this.customBackgroundAlpha = 1.0f;
            this.customBackgroundAlpha = Math.max(0.0f, Math.min(1.0f, this.customBackgroundAlpha));
            this.cornerRadius = Math.max(0, Math.min(20, this.cornerRadius));
            if (Float.isNaN(this.subtitlesScale) || Float.isInfinite(this.subtitlesScale)) this.subtitlesScale = 2.2516448f;
            this.subtitlesScale = Math.max(0.5f, Math.min(3.0f, this.subtitlesScale));
            if (Float.isNaN(this.subtitlesDistance) || Float.isInfinite(this.subtitlesDistance)) this.subtitlesDistance = 12.0f;
            this.subtitlesDistance = Math.max(1.5f, Math.min(12.0f, this.subtitlesDistance));
            if (Float.isNaN(this.subtitlesBgAlpha)) this.subtitlesBgAlpha = 0.6f;
            this.subtitlesBgAlpha = Math.max(0.0f, Math.min(1.0f, this.subtitlesBgAlpha));
            this.subtitlesOffsetMs = Math.max(-4000, Math.min(4000, this.subtitlesOffsetMs));
            if (Double.isNaN(this.sub2DPositionX) || Double.isInfinite(this.sub2DPositionX)) this.sub2DPositionX = 0.5;
            if (Double.isNaN(this.sub2DPositionY) || Double.isInfinite(this.sub2DPositionY)) this.sub2DPositionY = 0.8462962962962963;
            this.sub2DPositionX = Math.max(0.05, Math.min(0.95, this.sub2DPositionX));
            this.sub2DPositionY = Math.max(0.05, Math.min(0.95, this.sub2DPositionY));
            if (Float.isNaN(this.subtitlesShakeSpeed) || this.subtitlesShakeSpeed < 0.0f) this.subtitlesShakeSpeed = 0.65f;
            if (Float.isNaN(this.subtitlesShakeAmount) || this.subtitlesShakeAmount <= 0.0f) this.subtitlesShakeAmount = 2.5f;
            if (Float.isNaN(this.subtitlesWordMaxRotation) || this.subtitlesWordMaxRotation < 0.0f) this.subtitlesWordMaxRotation = 9.0f;
            if (this.subtitlesWordRotationIntervalMs <= 0) this.subtitlesWordRotationIntervalMs = 1600;
            if (Float.isNaN(this.subtitlesActiveShakeMultiplier) || this.subtitlesActiveShakeMultiplier <= 0.0f) this.subtitlesActiveShakeMultiplier = 2.6f;
            if (Float.isNaN(this.subtitlesUnderlineThickness) || this.subtitlesUnderlineThickness <= 0.0f) this.subtitlesUnderlineThickness = 1.5f;
            if (this.subtitlesGlitchEveryMs <= 0) this.subtitlesGlitchEveryMs = 3500;
            if (this.subtitlesGlitchDurationMs <= 0) this.subtitlesGlitchDurationMs = 140;
            if (Float.isNaN(this.subtitlesGlitchStrength) || this.subtitlesGlitchStrength <= 0.0f) this.subtitlesGlitchStrength = 2.0f;
            if (Float.isNaN(this.subtitlesChromaStrength) || this.subtitlesChromaStrength <= 0.0f) this.subtitlesChromaStrength = 2.0f;
            if (Float.isNaN(this.subtitlesBlurStrength) || this.subtitlesBlurStrength <= 0.0f) this.subtitlesBlurStrength = 1.0f;
            if (this.subtitlesEmphasisStyle == null || this.subtitlesEmphasisStyle.isBlank()) this.subtitlesEmphasisStyle = "SCALE_POP";
            if (this.subtitlesDropStyle == null || this.subtitlesDropStyle.isBlank()) this.subtitlesDropStyle = "COLOR_GLOW";
            if (Float.isNaN(this.subtitlesDropSensitivity) || Float.isInfinite(this.subtitlesDropSensitivity) || this.subtitlesDropSensitivity <= 0.0f) this.subtitlesDropSensitivity = 0.70428574f;
            this.subtitlesDropSensitivity = Math.max(0.10f, Math.min(1.0f, this.subtitlesDropSensitivity));
            this.sprintWordsChunkSize = Math.max(1, Math.min(2, this.sprintWordsChunkSize));
            this.sprintWordsTrailLength = Math.max(1, Math.min(8, this.sprintWordsTrailLength));
        }

        public ProfileSnapshot copy() {
            String json = COMPACT_GSON.toJson(this);
            ProfileSnapshot clone = COMPACT_GSON.fromJson(json, ProfileSnapshot.class);
            if (clone == null) {
                clone = new ProfileSnapshot();
            }
            clone.sanitize();
            return clone;
        }
    }

    public static class SettingsProfile {
        public String name = DEFAULT_PROFILE_NAME;
        public int accentColor = 0x38BDF8;
        public boolean builtIn = false;
        public long updatedAtMs = 0L;
        public ProfileSnapshot settings = new ProfileSnapshot();
    }

    private static class ProfilesStore {
        public int schemaVersion = 1;
        public List<SettingsProfile> profiles = new ArrayList<SettingsProfile>();
    }

    private static Path getProfilesPath() {
        if (pathOverride != null) {
            return pathOverride;
        }
        if (cachedDefaultPath == null) {
            try {
                FabricLoader loader = FabricLoader.getInstance();
                if (loader != null && loader.getConfigDir() != null) {
                    cachedDefaultPath = loader.getConfigDir().resolve("yandexmusichud_profiles.json");
                }
            } catch (Throwable ignored) {
            }
            if (cachedDefaultPath == null) {
                cachedDefaultPath = Path.of("config", "yandexmusichud_profiles.json");
            }
        }
        return cachedDefaultPath;
    }

    public static synchronized void setProfilesPathOverride(Path path) {
        pathOverride = path;
        loaded = false;
        store = new ProfilesStore();
    }

    private static void ensureLoaded() {
        if (!loaded) {
            SettingsProfileManager.load();
        }
    }

    public static synchronized void load() {
        Path pPath = SettingsProfileManager.getProfilesPath();
        boolean fileExisted = Files.exists(pPath, new LinkOption[0]);
        ProfilesStore loadedStore = null;
        if (fileExisted) {
            try {
                String json = Files.readString(pPath, StandardCharsets.UTF_8);
                loadedStore = GSON.fromJson(json, ProfilesStore.class);
            } catch (Exception ignored) {
            }
        }
        boolean hadExistingFile = fileExisted && loadedStore != null;
        if (loadedStore == null) {
            loadedStore = new ProfilesStore();
        }
        if (loadedStore.profiles == null) {
            loadedStore.profiles = new ArrayList<SettingsProfile>();
        }
        ArrayList<SettingsProfile> cleaned = new ArrayList<SettingsProfile>();
        for (SettingsProfile sp : loadedStore.profiles) {
            if (sp == null || sp.name == null || sp.name.isBlank()) continue;
            sp.name = SettingsProfileManager.sanitizeName(sp.name);
            if (sp.name.isEmpty()) continue;
            if (sp.settings == null) {
                sp.settings = new ProfileSnapshot();
            } else {
                sp.settings.sanitize();
            }
            if ((sp.accentColor & 0xFFFFFF) == 0) {
                sp.accentColor = 0x38BDF8;
            }
            sp.accentColor &= 0xFFFFFF;
            cleaned.add(sp);
        }
        loadedStore.profiles = cleaned;
        store = loadedStore;
        SettingsProfileManager.seedStarterProfilesIfEmpty(hadExistingFile);
        loaded = true;
        SettingsProfile active = SettingsProfileManager.getActiveProfileLocked();
        if (HudConfig.INSTANCE != null) {
            HudConfig.INSTANCE.activeProfileName = active.name;
            active.settings = ProfileSnapshot.captureFrom(HudConfig.INSTANCE);
            active.updatedAtMs = System.currentTimeMillis();
        }
        SettingsProfileManager.save();
    }

    private static boolean seedStarterProfilesIfEmpty(boolean hadExistingFile) {
        boolean changed = false;
        if (SettingsProfileManager.findProfileLocked(DEFAULT_PROFILE_NAME) == null) {
            SettingsProfile mainP = new SettingsProfile();
            mainP.name = DEFAULT_PROFILE_NAME;
            mainP.accentColor = 0x38BDF8;
            mainP.builtIn = true;
            mainP.updatedAtMs = System.currentTimeMillis();
            mainP.settings = ProfileSnapshot.captureFrom(HudConfig.INSTANCE);
            store.profiles.add(0, mainP);
            changed = true;
        }
        if (!hadExistingFile && store.profiles.size() <= 1) {
            ProfileSnapshot karaoke = new ProfileSnapshot();
            karaoke.hudStyle = "DYNAMIC_ISLAND";
            karaoke.hudSize = "COMPACT";
            karaoke.cornerRadius = 10;
            karaoke.subtitlesEnabled = true;
            karaoke.subtitlesMode = "KARAOKE";
            karaoke.subtitlesScale = 1.0f;
            karaoke.subtitlesDistance = 2.8f;
            karaoke.subtitlesAnimation = "KARAOKE_BOUNCE";
            karaoke.subtitlesOneWordMode = false;
            karaoke.subtitlesBgEnabled = true;
            karaoke.subtitlesActiveColor = 0xFFFFD700;
            karaoke.showEqualizer = true;
            karaoke.sub2DPositionX = 0.5;
            karaoke.sub2DPositionY = 0.84;
            SettingsProfile pKaraoke = new SettingsProfile();
            pKaraoke.name = "\u041a\u0430\u0440\u0430\u043e\u043a\u0435 2D";
            pKaraoke.accentColor = 0xF59E0B;
            pKaraoke.builtIn = true;
            pKaraoke.updatedAtMs = System.currentTimeMillis();
            pKaraoke.settings = karaoke;
            if (SettingsProfileManager.findProfileLocked(pKaraoke.name) == null) {
                store.profiles.add(pKaraoke);
                changed = true;
            }

            ProfileSnapshot oneWord = new ProfileSnapshot();
            oneWord.hudStyle = "MINIMAL_DARK";
            oneWord.hudSize = "LARGE";
            oneWord.cornerRadius = 10;
            oneWord.subtitlesEnabled = true;
            oneWord.subtitlesMode = "WORLD_FOLLOW";
            oneWord.subtitlesScale = 1.0f;
            oneWord.subtitlesDistance = 2.8f;
            oneWord.subtitlesOneWordMode = true;
            oneWord.subtitlesAnimation = "ELASTIC_POP";
            oneWord.subtitlesActiveColor = 0xFF38BDF8;
            oneWord.showEqualizer = true;
            oneWord.beatBounce = true;
            SettingsProfile pOneWord = new SettingsProfile();
            pOneWord.name = "\u041f\u043e 1 \u0441\u043b\u043e\u0432\u0443 (3D)";
            pOneWord.accentColor = 0xA855F7;
            pOneWord.builtIn = true;
            pOneWord.updatedAtMs = System.currentTimeMillis();
            pOneWord.settings = oneWord;
            if (SettingsProfileManager.findProfileLocked(pOneWord.name) == null) {
                store.profiles.add(pOneWord);
                changed = true;
            }

            ProfileSnapshot stream = new ProfileSnapshot();
            stream.hudStyle = "GLASS_AMBIENT";
            stream.hudSize = "COMPACT";
            stream.cornerRadius = 10;
            stream.subtitlesEnabled = true;
            stream.subtitlesMode = "HUD_BOTTOM";
            stream.subtitlesAnimation = "SLIDE_FADE";
            stream.subtitlesScale = 0.9f;
            stream.subtitlesDistance = 2.8f;
            stream.hudMiniKaraoke = false;
            stream.showEqualizer = false;
            stream.hudBackgroundAlpha = 0.72f;
            SettingsProfile pStream = new SettingsProfile();
            pStream.name = "\u041c\u0438\u043d\u0438\u043c\u0430\u043b / \u0421\u0442\u0440\u0438\u043c";
            pStream.accentColor = 0x10B981;
            pStream.builtIn = true;
            pStream.updatedAtMs = System.currentTimeMillis();
            pStream.settings = stream;
            if (SettingsProfileManager.findProfileLocked(pStream.name) == null) {
                store.profiles.add(pStream);
                changed = true;
            }
        }
        return changed;
    }

    public static synchronized void save() {
        try {
            Path pPath = SettingsProfileManager.getProfilesPath();
            if (pPath.getParent() != null) {
                Files.createDirectories(pPath.getParent(), new FileAttribute[0]);
            }
            Path tmpPath = pPath.resolveSibling(pPath.getFileName().toString() + ".tmp");
            Files.writeString(tmpPath, (CharSequence)GSON.toJson(store), StandardCharsets.UTF_8, new OpenOption[0]);
            try {
                Files.move(tmpPath, pPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (Exception moveEx) {
                Files.move(tmpPath, pPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception ignored) {
        }
    }

    public static synchronized List<SettingsProfile> listProfiles() {
        SettingsProfileManager.ensureLoaded();
        return new ArrayList<SettingsProfile>(store.profiles);
    }

    private static SettingsProfile findProfileLocked(String name) {
        if (name == null || name.isBlank() || store.profiles == null) {
            return null;
        }
        String needle = name.trim();
        for (SettingsProfile sp : store.profiles) {
            if (sp != null && sp.name != null && sp.name.equalsIgnoreCase(needle)) {
                return sp;
            }
        }
        return null;
    }

    public static synchronized SettingsProfile findProfile(String name) {
        SettingsProfileManager.ensureLoaded();
        return SettingsProfileManager.findProfileLocked(name);
    }

    private static SettingsProfile getActiveProfileLocked() {
        String activeName = HudConfig.INSTANCE != null ? HudConfig.INSTANCE.activeProfileName : DEFAULT_PROFILE_NAME;
        SettingsProfile found = SettingsProfileManager.findProfileLocked(activeName);
        if (found != null) {
            return found;
        }
        found = SettingsProfileManager.findProfileLocked(DEFAULT_PROFILE_NAME);
        if (found != null) {
            return found;
        }
        if (!store.profiles.isEmpty()) {
            return store.profiles.get(0);
        }
        SettingsProfileManager.seedStarterProfilesIfEmpty(false);
        return store.profiles.get(0);
    }

    public static synchronized SettingsProfile getActiveProfile() {
        SettingsProfileManager.ensureLoaded();
        return SettingsProfileManager.getActiveProfileLocked();
    }

    public static synchronized void syncActiveProfileFromConfig() {
        if (!loaded || applyingProfile || HudConfig.INSTANCE == null) {
            return;
        }
        SettingsProfile active = SettingsProfileManager.getActiveProfileLocked();
        active.settings = ProfileSnapshot.captureFrom(HudConfig.INSTANCE);
        active.updatedAtMs = System.currentTimeMillis();
        SettingsProfileManager.save();
    }

    public static synchronized boolean switchProfile(String targetName) {
        SettingsProfileManager.ensureLoaded();
        SettingsProfile target = SettingsProfileManager.findProfileLocked(targetName);
        if (target == null || HudConfig.INSTANCE == null) {
            return false;
        }
        SettingsProfile current = SettingsProfileManager.getActiveProfileLocked();
        if (current != target) {
            current.settings = ProfileSnapshot.captureFrom(HudConfig.INSTANCE);
            current.updatedAtMs = System.currentTimeMillis();
        }
        applyingProfile = true;
        try {
            target.settings.applyTo(HudConfig.INSTANCE);
            HudConfig.INSTANCE.activeProfileName = target.name;
            target.updatedAtMs = System.currentTimeMillis();
            SettingsProfileManager.save();
            HudConfig.save();
            try {
                CustomBackgroundManager.INSTANCE.reload();
            } catch (Throwable ignored) {
            }
        } finally {
            applyingProfile = false;
        }
        return true;
    }

    public static synchronized SettingsProfile createProfile(String requestedName) {
        SettingsProfileManager.ensureLoaded();
        String uniqueName = SettingsProfileManager.makeUniqueName(requestedName, "\u041f\u0440\u043e\u0444\u0438\u043b\u044c");
        SettingsProfile current = SettingsProfileManager.getActiveProfileLocked();
        if (HudConfig.INSTANCE != null) {
            current.settings = ProfileSnapshot.captureFrom(HudConfig.INSTANCE);
            current.updatedAtMs = System.currentTimeMillis();
        }
        SettingsProfile created = new SettingsProfile();
        created.name = uniqueName;
        created.accentColor = ACCENT_CYCLE[store.profiles.size() % ACCENT_CYCLE.length];
        created.builtIn = false;
        created.updatedAtMs = System.currentTimeMillis();
        created.settings = ProfileSnapshot.captureFrom(HudConfig.INSTANCE);
        store.profiles.add(created);
        applyingProfile = true;
        try {
            if (HudConfig.INSTANCE != null) {
                HudConfig.INSTANCE.activeProfileName = created.name;
            }
            SettingsProfileManager.save();
            HudConfig.save();
        } finally {
            applyingProfile = false;
        }
        return created;
    }

    public static synchronized SettingsProfile duplicateProfile(String sourceName) {
        SettingsProfileManager.ensureLoaded();
        SettingsProfile src = SettingsProfileManager.findProfileLocked(sourceName);
        if (src == null) {
            src = SettingsProfileManager.getActiveProfileLocked();
        }
        if (src == SettingsProfileManager.getActiveProfileLocked() && HudConfig.INSTANCE != null) {
            src.settings = ProfileSnapshot.captureFrom(HudConfig.INSTANCE);
            src.updatedAtMs = System.currentTimeMillis();
        }
        String uniqueName = SettingsProfileManager.makeUniqueName(src.name + " 2", "\u041a\u043e\u043f\u0438\u044f");
        SettingsProfile copy = new SettingsProfile();
        copy.name = uniqueName;
        copy.accentColor = ACCENT_CYCLE[store.profiles.size() % ACCENT_CYCLE.length];
        copy.builtIn = false;
        copy.updatedAtMs = System.currentTimeMillis();
        copy.settings = src.settings.copy();
        store.profiles.add(copy);
        SettingsProfileManager.switchProfile(copy.name);
        return copy;
    }

    public static synchronized boolean renameProfile(String oldName, String newName) {
        SettingsProfileManager.ensureLoaded();
        SettingsProfile target = SettingsProfileManager.findProfileLocked(oldName);
        if (target == null || DEFAULT_PROFILE_NAME.equalsIgnoreCase(target.name)) {
            return false;
        }
        String cleanNew = SettingsProfileManager.sanitizeName(newName);
        if (cleanNew.isEmpty()) {
            return false;
        }
        SettingsProfile conflict = SettingsProfileManager.findProfileLocked(cleanNew);
        if (conflict != null && conflict != target) {
            return false;
        }
        boolean wasActive = SettingsProfileManager.getActiveProfileLocked() == target;
        target.name = cleanNew;
        target.updatedAtMs = System.currentTimeMillis();
        applyingProfile = true;
        try {
            if (wasActive && HudConfig.INSTANCE != null) {
                HudConfig.INSTANCE.activeProfileName = cleanNew;
                HudConfig.save();
            }
            SettingsProfileManager.save();
        } finally {
            applyingProfile = false;
        }
        return true;
    }

    public static synchronized boolean deleteProfile(String name) {
        SettingsProfileManager.ensureLoaded();
        SettingsProfile target = SettingsProfileManager.findProfileLocked(name);
        if (target == null || DEFAULT_PROFILE_NAME.equalsIgnoreCase(target.name) || store.profiles.size() <= 1) {
            return false;
        }
        boolean wasActive = SettingsProfileManager.getActiveProfileLocked() == target;
        store.profiles.remove(target);
        if (wasActive) {
            SettingsProfile fallback = SettingsProfileManager.findProfileLocked(DEFAULT_PROFILE_NAME);
            if (fallback == null) {
                fallback = store.profiles.get(0);
            }
            applyingProfile = true;
            try {
                fallback.settings.applyTo(HudConfig.INSTANCE);
                if (HudConfig.INSTANCE != null) {
                    HudConfig.INSTANCE.activeProfileName = fallback.name;
                }
                HudConfig.save();
                try {
                    CustomBackgroundManager.INSTANCE.reload();
                } catch (Throwable ignored) {
                }
            } finally {
                applyingProfile = false;
            }
        }
        SettingsProfileManager.save();
        return true;
    }

    public static synchronized String exportProfileCode(String name) {
        SettingsProfileManager.ensureLoaded();
        SettingsProfile target = SettingsProfileManager.findProfileLocked(name);
        if (target == null) {
            target = SettingsProfileManager.getActiveProfileLocked();
        }
        if (target == SettingsProfileManager.getActiveProfileLocked() && HudConfig.INSTANCE != null) {
            target.settings = ProfileSnapshot.captureFrom(HudConfig.INSTANCE);
            target.updatedAtMs = System.currentTimeMillis();
            SettingsProfileManager.save();
        }
        String json = COMPACT_GSON.toJson(target.settings);
        String b64 = Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        return EXPORT_PREFIX + b64;
    }

    public static synchronized SettingsProfile importProfileCode(String rawCode, String optionalName) {
        SettingsProfileManager.ensureLoaded();
        if (rawCode == null) {
            return null;
        }
        String trimmed = rawCode.trim();
        if (!trimmed.startsWith(EXPORT_PREFIX)) {
            return null;
        }
        String payload = trimmed.substring(EXPORT_PREFIX.length()).trim();
        if (payload.isEmpty()) {
            return null;
        }
        ProfileSnapshot decoded;
        try {
            byte[] bytes = Base64.getUrlDecoder().decode(payload);
            String json = new String(bytes, StandardCharsets.UTF_8);
            decoded = COMPACT_GSON.fromJson(json, ProfileSnapshot.class);
        } catch (Exception e) {
            return null;
        }
        if (decoded == null) {
            return null;
        }
        decoded.sanitize();
        if (HudConfig.INSTANCE != null) {
            SettingsProfile current = SettingsProfileManager.getActiveProfileLocked();
            current.settings = ProfileSnapshot.captureFrom(HudConfig.INSTANCE);
            current.updatedAtMs = System.currentTimeMillis();
        }
        String name = SettingsProfileManager.makeUniqueName(optionalName, "\u0418\u043c\u043f\u043e\u0440\u0442");
        SettingsProfile imported = new SettingsProfile();
        imported.name = name;
        imported.accentColor = ACCENT_CYCLE[store.profiles.size() % ACCENT_CYCLE.length];
        imported.builtIn = false;
        imported.updatedAtMs = System.currentTimeMillis();
        imported.settings = decoded;
        store.profiles.add(imported);
        SettingsProfileManager.switchProfile(imported.name);
        return imported;
    }

    public static String buildProfileSummary(SettingsProfile profile) {
        if (profile == null || profile.settings == null) {
            return "";
        }
        ProfileSnapshot s = profile.settings;
        String modeStr;
        if (!s.subtitlesEnabled) {
            modeStr = "\u0421\u0443\u0431\u0442. \u0432\u044b\u043a\u043b";
        } else {
            String m = s.subtitlesMode != null ? s.subtitlesMode.toUpperCase(Locale.ROOT) : "WORLD_FOLLOW";
            modeStr = switch (m) {
                case "KARAOKE" -> "\u041a\u0430\u0440\u0430\u043e\u043a\u0435 2D";
                case "WORLD_FOLLOW" -> "\u0417\u0430 \u0438\u0433\u0440\u043e\u043a\u043e\u043c";
                case "WORLD_BLOCK", "WORLD_SURFACE" -> "\u041d\u0430 \u0431\u043b\u043e\u043a\u0435";
                case "HUD_BOTTOM" -> "2D \u044d\u043a\u0440\u0430\u043d";
                case "SCREEN_RANDOM" -> "2D \u0440\u0430\u0437\u0431\u0440\u043e\u0441";
                case "CHAT" -> "\u0412 \u0447\u0430\u0442\u0435";
                default -> "3D \u0432 \u043c\u0438\u0440\u0435";
            };
        }
        String second = s.subtitlesOneWordMode
            ? "\u041f\u043e 1 \u0441\u043b\u043e\u0432\u0443"
            : ("COMPACT".equalsIgnoreCase(s.hudSize) ? "\u041a\u043e\u043c\u043f\u0430\u043a\u0442 HUD" : "\u0411\u043e\u043b\u044c\u0448\u043e\u0439 HUD");
        return modeStr + " \u2022 " + second;
    }

    private static String sanitizeName(String raw) {
        if (raw == null) {
            return "";
        }
        String cleaned = raw.replace('\r', ' ').replace('\n', ' ').trim();
        if (cleaned.length() > 24) {
            cleaned = cleaned.substring(0, 24).trim();
        }
        return cleaned;
    }

    private static String makeUniqueName(String requested, String fallbackBase) {
        String base = SettingsProfileManager.sanitizeName(requested);
        if (base.isEmpty()) {
            base = fallbackBase;
        }
        if (SettingsProfileManager.findProfileLocked(base) == null) {
            return base;
        }
        for (int idx = 2; idx < 200; ++idx) {
            String suffix = " " + idx;
            String head = base.length() + suffix.length() > 24 ? base.substring(0, Math.max(1, 24 - suffix.length())).trim() : base;
            String candidate = head + suffix;
            if (SettingsProfileManager.findProfileLocked(candidate) == null) {
                return candidate;
            }
        }
        return base.substring(0, Math.min(18, base.length())) + "_" + (System.currentTimeMillis() % 1000L);
    }
}
