package com.example.yandexmusichud.hud;

import com.example.yandexmusichud.YandexMusicHudMod;
import com.example.yandexmusichud.audio.AudioDropDetector;
import com.example.yandexmusichud.config.HudConfig;
import com.example.yandexmusichud.config.SettingsProfileManager;
import com.example.yandexmusichud.hud.ColorWheelWidget;
import com.example.yandexmusichud.hud.DonationAlertsSettingsScreen;
import com.example.yandexmusichud.hud.FavoritesScreen;
import com.example.yandexmusichud.hud.FontSelectorScreen;
import com.example.yandexmusichud.hud.KeybindSetupScreen;
import com.example.yandexmusichud.hud.LocalMusicScreen;
import com.example.yandexmusichud.lyrics.CustomFontManager;
import com.example.yandexmusichud.lyrics.LyricLine;
import com.example.yandexmusichud.lyrics.LyricsRenderer;
import com.example.yandexmusichud.hud.ModernButtonWidget;
import com.example.yandexmusichud.hud.ModernSliderWidget;
import com.example.yandexmusichud.hud.ModernTextFieldWidget;
import com.example.yandexmusichud.hud.MusicHudRenderer;
import com.example.yandexmusichud.hud.NiaAuthorScreen;
import com.example.yandexmusichud.hud.SystemDiagnosticsScreen;
import com.example.yandexmusichud.hud.TwitchSettingsScreen;
import com.example.yandexmusichud.network.NowPlayingClient;
import com.example.yandexmusichud.network.TrackState;
import com.example.yandexmusichud.stats.SessionStatsManager;
import com.example.yandexmusichud.texture.CustomBackgroundManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.class_10799;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_437;
import net.minecraft.class_6880;
import org.lwjgl.glfw.GLFW;

public class HudEditScreen
extends class_437 {
    private static final class_2960 TWITCH_ICON = class_2960.method_60655("yandexmusichud", "textures/gui/twitch_icon.png");
    private static final class_2960 MOD_ICON = class_2960.method_60655("yandexmusichud", "textures/gui/mod_icon.png");
    private static final class_2960 SCREEN_CRACK_TEXTURE = class_2960.method_60655("yandexmusichud", "textures/gui/screen_crack.png");
    private static final class_2960 ICON_HUD = class_2960.method_60655("yandexmusichud", "textures/gui/radial/icon_hud.png");
    private static final class_2960 ICON_SUBTITLES = class_2960.method_60655("yandexmusichud", "textures/gui/radial/icon_subtitles.png");
    private static final class_2960 ICON_SETTINGS = class_2960.method_60655("yandexmusichud", "textures/gui/radial/icon_settings.png");
    private static final class_2960 ICON_FAVORITE = class_2960.method_60655("yandexmusichud", "textures/gui/radial/icon_favorite.png");
    private static final class_2960 ICON_LIBRARY = class_2960.method_60655("yandexmusichud", "textures/gui/radial/icon_library.png");
    private static final String[] DOCK_ICONS = new String[]{"::", "1", "2", "3", "4", "5", "6", "Вкл", "Изб", "Клв", "Тест", "Tw", "DA", "X"};
    private static final String[] DOCK_TOOLTIPS = new String[]{"Вытащить в окно", "Виджет HUD", "Субтитры", "Цветовая палитра", "Сессия и плеер", "Профили", "Инструменты", "Включение мода", "Избранное", "Горячие клавиши", "Диагностика", "Twitch стрим", "DonationAlerts", "Закрыть (ESC)"};
    private boolean dragging = false;
    private int dragOffsetX;
    private int dragOffsetY;
    private boolean dragging2DSub = false;
    private int dragSubOffsetX;
    private int dragSubOffsetY;
    private boolean draggingConfig = false;
    private int dragConfigOffsetX;
    private int dragConfigOffsetY;
    private int dockSide = 0;
    private int dockX = 0;
    private int dockY = 50;
    private int dockW = 34;
    private int dockH = 236;
    private boolean flyoutOpen = true;
    private boolean draggingDock = false;
    private int dragDockStartX = 0;
    private int dragDockStartY = 0;
    private final float[] dockIconScale = new float[14];
    private final List<ScreenCrackImpact> screenCrackImpacts = new ArrayList<ScreenCrackImpact>();
    private int subPreviewW = 180;
    private int subPreviewH = 26;
    private int hudX;
    private int hudY;
    private int hudWidth;
    private int hudHeight;
    private int panelX = -1;
    private int panelY = -1;
    private int panelWidth = 332;
    private int panelHeight = 246;
    private int currentTab = 0;
    private float tabIndicatorX = -1.0f;
    private float tabIndicatorW = -1.0f;
    private long tabSwitchStartTime = 0L;
    private long screenOpenTimestamp = 0L;
    private long lastFrameTime = 0L;
    private int paletteTarget = 0;
    private ColorWheelWidget paletteColorWheel;
    private List<String> availablePngBackgrounds = List.of();
    private String feedbackToast = null;
    private long feedbackToastTime = 0L;
    private int feedbackColor = 58879;
    private boolean alertSoundPlayed = false;
    private final List<EasterEggParticle> easterEggParticles = new ArrayList<EasterEggParticle>();
    private final List<CursorSparkle> cursorSparkles = new ArrayList<CursorSparkle>();
    private int niaEasterEggClicks = 0;
    private long lastNiaClickTime = 0L;
    private final List<HelpEntry> helpEntries = new ArrayList<HelpEntry>();
    private final class_437 parent;
    private long lastRenderMs = 0L;
    private float screenShake = 0.0f;
    private float curTiltX = 0.0f;
    private float curTiltY = 0.0f;
    private int lastMouseX = -1;
    private int lastMouseY = -1;
    private int sparkleTimer = 0;
    private long dockImpactTime = 0L;
    private int dockImpactSide = 0;
    private String activeDropdownId = null;
    private int activeDropdownX = 0;
    private int activeDropdownY = 0;
    private int activeDropdownW = 0;
    private int activeDropdownH = 0;
    private int activeDropdownBtnY = 0;
    private int activeDropdownScroll = 0;
    private int activeDropdownMaxVisible = 8;
    private List<DropdownItem> activeDropdownItems = new ArrayList<DropdownItem>();
    private Consumer<String> activeDropdownCallback = null;
    private Supplier<String> activeDropdownSelectedKey = null;
    private record CleanCard(int relY, int height, String title, String subtitle) {
    }
    private record CleanScrollWidget(class_339 widget, int relY, boolean baseActive) {
    }
    private record CleanScrollHelpEntry(int x, int relY, int w, int h, String title, String description, String recommendation) {
    }
    private final List<class_339> cleanFixedWidgets = new ArrayList<class_339>();
    private final List<CleanScrollWidget> cleanScrollWidgets = new ArrayList<CleanScrollWidget>();
    private final List<CleanCard> cleanCards = new ArrayList<CleanCard>();
    private final List<CleanScrollHelpEntry> cleanScrollHelpEntries = new ArrayList<CleanScrollHelpEntry>();
    private int cleanSidebarW = 104;
    private int cleanHeaderH = 26;
    private int cleanFooterH = 17;
    private float cleanScrollY = 0.0f;
    private float cleanScrollTargetY = 0.0f;
    private int cleanContentHeight = 0;
    private int cleanMaxScroll = 0;
    private int cleanWheelRelY = -1;
    private int cleanColorPreviewRelY = -1;
    private int cleanColorPreviewX = 0;
    private int cleanColorPreviewW = 0;
    private int cleanSessionCardRelY = -1;
    private int cleanBadgePreviewRelY = -1;
    private int cleanBadgePreviewRelX = 0;
    private int cleanBadgePreviewW = 0;
    private int cleanActiveProfileBannerRelY = -1;
    private int cleanActiveProfileBannerX = 0;
    private int cleanActiveProfileBannerW = 0;
    private float cleanNavIndicatorY = -1.0f;
    private long cleanTabSwitchTime = 0L;
    private boolean draggingCleanScrollbar = false;
    private int cleanScrollbarTrackY = 0;
    private int cleanScrollbarTrackH = 1;
    private ModernTextFieldWidget cleanProfileNameField = null;
    private String cleanProfileNameDraft = "";
    private record ClassicScrollWidget(class_339 widget, int relY, boolean baseActive) {
    }
    private record ClassicScrollHelpEntry(int x, int relY, int w, int h, String title, String description, String recommendation) {
    }
    private final List<class_339> classicFixedWidgets = new ArrayList<class_339>();
    private final List<ClassicScrollWidget> classicScrollWidgets = new ArrayList<ClassicScrollWidget>();
    private final List<ClassicScrollHelpEntry> classicScrollHelpEntries = new ArrayList<ClassicScrollHelpEntry>();
    private float classicScrollY = 0.0f;
    private float classicScrollTargetY = 0.0f;
    private int classicContentHeight = 0;
    private int classicMaxScroll = 0;
    private int classicWheelRelY = -1;
    private int classicColorPreviewRelY = -1;
    private int classicColorPreviewX = 0;
    private int classicColorPreviewW = 0;
    private int classicSessionCardRelY = -1;
    private int classicBadgePreviewRelY = -1;
    private int classicBadgePreviewRelX = 0;
    private int classicBadgePreviewW = 0;
    private int classicActiveProfileBannerRelY = -1;
    private int classicActiveProfileBannerX = 0;
    private int classicActiveProfileBannerW = 0;
    private boolean draggingClassicScrollbar = false;
    private int classicScrollbarTrackY = 0;
    private int classicScrollbarTrackH = 1;
    private boolean hudPositionDirty = false;

    public static class DropdownItem {
        public final String key;
        public final String label;
        public final String hint;

        public DropdownItem(String key, String label, String hint) {
            this.key = key;
            this.label = label;
            this.hint = hint;
        }
    }

    private static final String[][] ANIMATION_OPTIONS = new String[][]{
        {"KARAOKE_BOUNCE", "Караоке", ""},
        {"KARAOKE_LINE", "Караоке стр.", ""},
        {"WAVE_FLOAT", "Волна", ""},
        {"ELASTIC_POP", "Пружина", ""},
        {"PULSE_GLOW", "Пульс", ""},
        {"SLIDE_FADE", "Слайд", ""},
        {"CLASSIC", "Классика", ""},
        {"MISIDE_FALL", "MiSide", ""},
        {"EXPLOSION", "Взрыв", ""},
        {"KARAOKE_SHAKE", "Тряска + Глитч", ""},
        {"BLUR_FOCUS", "Размытие", ""}
    };

    private static final String[][] MODE_OPTIONS = new String[][]{
        {"WORLD_3D", "3D в мире", ""},
        {"WORLD_FOLLOW", "За игроком", ""},
        {"WORLD_BLOCK", "На блоке", ""},
        {"HUD_BOTTOM", "2D экран", ""},
        {"KARAOKE", "Караоке 2 стр.", ""},
        {"SCREEN_RANDOM", "2D разброс", ""},
        {"CHAT", "В чате", ""},
        {"OFF", "ВЫКЛ", ""}
    };

    private static final String[][] TRAIL_OPTIONS = new String[][]{
        {"1", "1 слово", ""},
        {"2", "2 слова", ""},
        {"3", "3 слова", ""},
        {"4", "4 слова", ""},
        {"5", "5 слов", ""},
        {"6", "6 слов", ""},
        {"7", "7 слов", ""},
        {"8", "8 слов", ""}
    };

    private static final String[][] HUD_STYLE_OPTIONS = new String[][]{
        {"MINIMAL_DARK", "Тёмный минимал", ""},
        {"GLASS_AMBIENT", "Стекло + Амбиент", ""},
        {"VINYL_DECK", "Винил-дека", ""},
        {"DYNAMIC_ISLAND", "Остров (Капсула)", ""}
    };

    private static class ScreenCrackImpact {
        final int originX;
        final int originY;
        final int side;
        final long startTime;
        final long durationMs = 3800L;

        ScreenCrackImpact(int originX, int originY, int side) {
            this.originX = originX;
            this.originY = originY;
            this.side = side;
            this.startTime = System.currentTimeMillis();
        }
    }

    public HudEditScreen() {
        this(null);
    }

    public HudEditScreen(class_437 parent) {
        super((class_2561)class_2561.method_43470("Настройки"));
        this.parent = parent;
        for (int i = 0; i < this.dockIconScale.length; ++i) {
            this.dockIconScale[i] = 1.0f;
        }
    }

    public void playSound(class_3414 sound, float pitch, float volume) {
        try {
            if (this.field_22787 != null && this.field_22787.method_1483() != null) {
                this.field_22787.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)sound, (float)pitch, (float)volume));
            }
        }
        catch (Exception ignored) {
        }
    }

    public void playSound(class_6880<class_3414> sound, float pitch, float volume) {
        if (sound != null && sound.comp_349() != null) {
            this.playSound((class_3414)sound.comp_349(), pitch, volume);
        }
    }

    private void triggerScreenCrack(int edgeX, int edgeY, int side) {
        this.screenCrackImpacts.add(new ScreenCrackImpact(edgeX, edgeY, side));
    }

    private void renderScreenCracks(class_332 context) {
        if (this.screenCrackImpacts.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        int crackSize = Math.max(220, Math.min(340, this.field_22790 - 20));
        for (int i = this.screenCrackImpacts.size() - 1; i >= 0; --i) {
            ScreenCrackImpact impact = this.screenCrackImpacts.get(i);
            long elapsed = now - impact.startTime;
            if (elapsed > impact.durationMs) {
                this.screenCrackImpacts.remove(i);
                continue;
            }
            float alpha;
            if (elapsed < 1600L) {
                alpha = 1.0f;
            } else {
                float healProgress = (float)(elapsed - 1600L) / (float)(impact.durationMs - 1600L);
                alpha = 1.0f - healProgress;
            }
            if (alpha <= 0.01f) continue;

            float grow;
            if (elapsed < 120L) {
                float gt = (float)elapsed / 120.0f;
                grow = (float)Math.sin(gt * Math.PI * 0.5);
            } else {
                grow = 1.0f;
            }

            if (elapsed < 180L) {
                float flashT = (float)elapsed / 180.0f;
                float flashAlpha = (1.0f - flashT) * alpha;
                int flashCol = (int)(flashAlpha * 200.0f) << 24 | 0xFFFFFF;
                int craterW = (int)(12.0f * (1.0f - flashT * 0.5f));
                int craterH = (int)(28.0f * (1.0f - flashT * 0.5f));
                int craterX = impact.side == 1 ? impact.originX : impact.originX - craterW;
                MusicHudRenderer.renderRoundedRect(context, craterX, impact.originY - craterH / 2, craterW, craterH, 5, flashCol);
            }

            int colorARGB = (int)(alpha * 255.0f) << 24 | 0xFFFFFF;

            context.method_51448().pushMatrix();
            context.method_51448().translate((float)impact.originX, (float)impact.originY);
            context.method_51448().scale(grow, grow);
            if (impact.side == 1) {
                context.method_25293(class_10799.field_56883, SCREEN_CRACK_TEXTURE, 0, -crackSize / 2, 0.0f, 0.0f, crackSize, crackSize, 512, 512, 512, 512, colorARGB);
            } else {
                context.method_25293(class_10799.field_56883, SCREEN_CRACK_TEXTURE, -crackSize, -crackSize / 2, 512.0f, 0.0f, crackSize, crackSize, -512, 512, 512, 512, colorARGB);
            }
            context.method_51448().popMatrix();
        }
    }

    private void dockTo(int side) {
        this.dockSide = side;
        HudConfig.INSTANCE.configDockSide = side;
        HudConfig.save();
        this.dockH = Math.min(236, this.field_22790 - 16);
        this.dockW = 34;
        if (this.dockSide == 1) {
            this.dockX = 0;
        } else {
            this.dockX = this.field_22789 - this.dockW;
        }
        this.dockY = Math.max(8, Math.min(this.panelY, this.field_22790 - this.dockH - 8));
        this.panelWidth = Math.min(304, this.field_22789 - this.dockW - 16);
        this.panelHeight = this.dockH;
        if (this.dockSide == 1) {
            this.panelX = this.dockW + 6;
        } else {
            this.panelX = this.dockX - this.panelWidth - 6;
        }
        this.panelY = this.dockY;
        this.flyoutOpen = true;
        this.draggingConfig = false;
        this.draggingDock = false;
        this.dockImpactTime = System.currentTimeMillis();
        this.dockImpactSide = side;
        this.screenShake = 0.0f;
        this.playSound(class_3417.field_15081, 1.0f, 1.0f);
        this.playSound(class_3417.field_15081, 1.25f, 0.8f);
        this.playSound(class_3417.field_14583, 0.95f, 0.9f);
        this.playSound(class_3417.field_14627, 1.2f, 0.85f);
        this.playSound((class_6880<class_3414>)class_3417.field_14725, 0.8f, 0.8f);
        int impactY = this.dockY + this.dockH / 2;
        this.triggerScreenCrack(this.dockSide == 1 ? 0 : this.field_22789, impactY, this.dockSide);
        this.initColorWheels();
        this.buildTabWidgets();
    }

    private void undockToFloating(int mouseX, int mouseY) {
        this.dockSide = 0;
        HudConfig.INSTANCE.configDockSide = 0;
        HudConfig.save();
        this.panelWidth = Math.min(344, this.field_22789 - 24);
        this.panelHeight = Math.min(246, this.field_22790 - 28);
        if (mouseX >= 0 && mouseY >= 0) {
            this.panelX = mouseX - this.panelWidth / 2;
            this.panelY = mouseY - 14;
        } else {
            this.panelX = (this.field_22789 - this.panelWidth) / 2;
            this.panelY = (this.field_22790 - this.panelHeight) / 2;
        }
        this.panelX = Math.max(10, Math.min(this.panelX, this.field_22789 - this.panelWidth - 10));
        this.panelY = Math.max(10, Math.min(this.panelY, this.field_22790 - this.panelHeight - 10));
        this.draggingDock = false;
        this.screenShake = 0.0f;
        this.playSound((class_6880<class_3414>)class_3417.field_15015, 1.35f, 0.8f);
        this.triggerFeedback("§bОкно откреплено", 58879);
        this.initColorWheels();
        this.closeDropdown();
        this.buildTabWidgets();
    }

    private int getDockIconColor(int i) {
        return switch (i) {
            case 0 -> -6710887;
            case 1 -> this.currentTab == 0 && this.flyoutOpen ? -16718337 : -1;
            case 2 -> this.currentTab == 1 && this.flyoutOpen ? -16718337 : -1;
            case 3 -> this.currentTab == 2 && this.flyoutOpen ? -16718337 : -1;
            case 4 -> this.currentTab == 3 && this.flyoutOpen ? -16718337 : -1;
            case 5 -> this.currentTab == 4 && this.flyoutOpen ? -16718337 : -1;
            case 6 -> this.currentTab == 5 && this.flyoutOpen ? -16718337 : -1;
            case 7 -> HudConfig.INSTANCE.enabled ? -16711936 : -65536;
            case 8 -> -13312;
            case 9 -> -256;
            case 10 -> -16718337;
            case 11 -> -7256833;
            case 12 -> 0xFA7218;
            case 13 -> -65536;
            default -> -1;
        };
    }

    public static final String CLEAN_BRAND_LINE1 = "Music";
    public static final String CLEAN_BRAND_LINE2 = "Subtitles";
    public static final String CLEAN_IDLE_FOOTER_HINT = "HUD и 2D-текст можно перетаскивать";

    public static String formatCleanFooterText(String title, String description) {
        if (description != null && !description.isBlank()) {
            return description.trim();
        }
        if (title != null && !title.isBlank()) {
            return title.trim();
        }
        return "";
    }

    private static String formatTrackCount(int count) {
        int abs = Math.abs(count);
        int mod10 = abs % 10;
        int mod100 = abs % 100;
        String word = (mod10 == 1 && mod100 != 11) ? "трек" : ((mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) ? "трека" : "треков");
        return count + " " + word;
    }

    public static int[] computeCleanWindowRect(int screenW, int screenH) {
        int availW = Math.max(300, screenW - 28);
        int availH = Math.max(190, screenH - 28);
        int capW = Math.min(392, Math.max(316, Math.round((float)screenW * 0.78f)));
        int capH = Math.min(244, Math.max(194, Math.round((float)screenH * 0.78f)));
        int winW = Math.min(availW, capW);
        int winH = Math.min(availH, capH);
        int sidebarW = winW >= 360 ? 104 : 92;
        int headerH = 26;
        int footerH = 17;
        int winX = Math.max(8, (screenW - winW) / 2);
        int winY = Math.max(8, (screenH - winH) / 2);
        return new int[]{winX, winY, winW, winH, sidebarW, headerH, footerH};
    }

    private boolean isCleanUi() {
        return HudConfig.INSTANCE.cleanSettingsUi;
    }

    private void toggleSettingsUiStyle() {
        HudConfig.INSTANCE.cleanSettingsUi = !HudConfig.INSTANCE.cleanSettingsUi;
        HudConfig.save();
        this.panelX = -1;
        this.panelY = -1;
        this.cleanScrollY = 0.0f;
        this.cleanScrollTargetY = 0.0f;
        this.cleanNavIndicatorY = -1.0f;
        this.classicScrollY = 0.0f;
        this.classicScrollTargetY = 0.0f;
        this.tabIndicatorX = -1.0f;
        this.tabIndicatorW = -1.0f;
        this.closeDropdown();
        this.method_25426();
        this.triggerFeedback(HudConfig.INSTANCE.cleanSettingsUi ? "Интерфейс: Новый" : "Интерфейс: Классический", 0x38BDF8);
    }

    private String getTabHeaderTitle() {
        if (!this.isCleanUi()) {
            return switch (this.currentTab) {
                case 0 -> "\u00a7fВиджет HUD";
                case 1 -> "\u00a7fСубтитры";
                case 2 -> "\u00a7fЦветовая палитра";
                case 3 -> "\u00a7fСессия и плеер";
                case 4 -> "\u00a7fПрофили";
                case 5 -> "\u00a7fИнструменты";
                default -> "\u00a7fНастройки";
            };
        }
        return switch (this.currentTab) {
            case 0 -> "Виджет HUD";
            case 1 -> "Субтитры";
            case 2 -> "Палитра";
            case 3 -> "Плеер и звук";
            case 4 -> "Профили";
            case 5 -> "Инструменты";
            default -> "Настройки";
        };
    }

    private String getTabHeaderSubtitle() {
        return switch (this.currentTab) {
            case 0 -> "Стиль, макет и геометрия карточки";
            case 1 -> "Режимы показа, 1 слово и синхронизация";
            case 2 -> "Цвета окна, HUD и субтитров";
            case 3 -> "Сессия, приглушение, бейджи и плеер";
            case 4 -> "Пресеты, создание профилей и обмен кодами";
            case 5 -> "Дополнительные экраны, интеграции и сброс";
            default -> "";
        };
    }

    private void refreshHudPreviewCoords() {
        this.recalculateHudDimensions();
        if (!this.hudPositionDirty) {
            this.hudX = HudConfig.INSTANCE.getAbsoluteX(this.field_22789, this.hudWidth);
            this.hudY = HudConfig.INSTANCE.getAbsoluteY(this.field_22790, this.hudHeight);
        }
        this.hudX = Math.max(0, Math.min(this.hudX, this.field_22789 - this.hudWidth));
        this.hudY = Math.max(0, Math.min(this.hudY, this.field_22790 - this.hudHeight));
    }

    protected void method_25426() {
        super.method_25426();
        this.screenOpenTimestamp = System.currentTimeMillis();
        this.refreshBackgroundList();
        this.hudPositionDirty = false;
        this.refreshHudPreviewCoords();
        if (this.isCleanUi()) {
            int[] rect = HudEditScreen.computeCleanWindowRect(this.field_22789, this.field_22790);
            this.cleanSidebarW = rect[4];
            this.cleanHeaderH = rect[5];
            this.cleanFooterH = rect[6];
            this.panelWidth = rect[2];
            this.panelHeight = rect[3];
            this.dockSide = 0;
            if (this.panelX < 0 || this.panelY < 0 || this.panelX + this.panelWidth > this.field_22789 || this.panelY + this.panelHeight > this.field_22790) {
                this.panelX = rect[0];
                this.panelY = rect[1];
            }
            this.buildCleanWidgets();
            return;
        }
        this.dockSide = HudConfig.INSTANCE.configDockSide;
        this.dockW = 34;
        this.dockH = Math.min(236, this.field_22790 - 16);
        this.dockY = (this.field_22790 - this.dockH) / 2;
        if (this.dockSide == 1) {
            this.dockX = 0;
            this.panelWidth = Math.min(304, this.field_22789 - this.dockW - 16);
            this.panelHeight = this.dockH;
            this.panelX = this.dockW + 6;
            this.panelY = this.dockY;
        } else if (this.dockSide == 2) {
            this.dockX = this.field_22789 - this.dockW;
            this.panelWidth = Math.min(304, this.field_22789 - this.dockW - 16);
            this.panelHeight = this.dockH;
            this.panelX = this.dockX - this.panelWidth - 6;
            this.panelY = this.dockY;
        } else {
            this.panelWidth = Math.min(344, this.field_22789 - 24);
            this.panelHeight = Math.min(246, this.field_22790 - 28);
            if (this.panelX < 0 || this.panelY < 0 || this.panelX + this.panelWidth > this.field_22789 || this.panelY + this.panelHeight > this.field_22790) {
                this.panelX = (this.field_22789 - this.panelWidth) / 2;
                this.panelY = (this.field_22790 - this.panelHeight) / 2;
            }
        }
        this.initColorWheels();
        this.buildTabWidgets();
    }

    private void initColorWheels() {
        int contentX = this.panelX + 10;
        int viewY = this.panelY + (this.dockSide != 0 ? 24 : 46);
        int scrollInt = Math.round(this.classicScrollY);
        int wheelSize = this.dockSide != 0 ? 68 : 76;
        int initialRgb = this.getCurrentTargetColor();
        int wheelY = this.classicWheelRelY >= 0 ? (viewY + this.classicWheelRelY - scrollInt) : (viewY + 42);
        this.paletteColorWheel = new ColorWheelWidget(contentX + 2, wheelY, wheelSize, initialRgb, rgb -> {
            this.setCurrentTargetColor((int)rgb);
        });
    }

    private int getCurrentTargetColor() {
        return switch (this.paletteTarget) {
            case 0 -> HudConfig.INSTANCE.configBackgroundColor;
            case 1 -> HudConfig.INSTANCE.hudBackgroundColor;
            case 2 -> HudConfig.INSTANCE.progressBarColor;
            case 3 -> HudConfig.INSTANCE.subtitlesColor;
            case 4 -> HudConfig.INSTANCE.subtitlesBgColor;
            case 5 -> HudConfig.INSTANCE.subtitlesActiveColor;
            case 6 -> HudConfig.INSTANCE.subtitlesEmphasisColor;
            case 7 -> HudConfig.INSTANCE.subtitlesDropColor;
            default -> 0xFFFFFF;
        };
    }

    private void setCurrentTargetColor(int rgb) {
        switch (this.paletteTarget) {
            case 0 -> HudConfig.INSTANCE.configBackgroundColor = rgb;
            case 1 -> HudConfig.INSTANCE.hudBackgroundColor = rgb;
            case 2 -> HudConfig.INSTANCE.progressBarColor = rgb;
            case 3 -> HudConfig.INSTANCE.subtitlesColor = rgb;
            case 4 -> HudConfig.INSTANCE.subtitlesBgColor = rgb;
            case 5 -> HudConfig.INSTANCE.subtitlesActiveColor = rgb;
            case 6 -> HudConfig.INSTANCE.subtitlesEmphasisColor = rgb;
            case 7 -> HudConfig.INSTANCE.subtitlesDropColor = rgb;
        }
    }

    private void refreshBackgroundList() {
        this.availablePngBackgrounds = CustomBackgroundManager.INSTANCE.getAvailableBackgrounds();
    }

    private void recalculateHudDimensions() {
        float scale = class_3532.method_15363(HudConfig.INSTANCE.hudScale, 0.2f, 4.0f);
        this.hudWidth = (int)((float)HudConfig.INSTANCE.getHudBaseWidth() * scale);
        this.hudHeight = (int)((float)HudConfig.INSTANCE.getHudBaseHeight() * scale);
    }

    private void registerHelp(int x, int y, int w, int h, String title, String desc, String rec) {
        this.helpEntries.add(new HelpEntry(x, y, w, h, title, desc, rec));
    }

    private void buildTabWidgets() {
        if (this.isCleanUi()) {
            this.buildCleanWidgets();
            return;
        }
        this.method_37067();
        this.helpEntries.clear();
        this.classicFixedWidgets.clear();
        this.classicScrollWidgets.clear();
        this.classicScrollHelpEntries.clear();
        this.classicWheelRelY = -1;
        this.classicColorPreviewRelY = -1;
        this.classicSessionCardRelY = -1;
        this.classicBadgePreviewRelY = -1;
        this.classicActiveProfileBannerRelY = -1;
        this.cleanProfileNameField = null;

        int headerBtnY = this.panelY + (this.dockSide != 0 ? 4 : 6);
        if (this.dockSide != 0) {
            if (!this.flyoutOpen) {
                this.classicContentHeight = 0;
                this.classicMaxScroll = 0;
                this.classicScrollbarTrackH = 0;
                return;
            }
            int closeFlyoutW = 16;
            int closeFlyoutH = 14;
            int closeFlyoutX = this.panelX + this.panelWidth - closeFlyoutW - 6;
            ModernButtonWidget collapseBtn = new ModernButtonWidget(closeFlyoutX, headerBtnY, closeFlyoutW, closeFlyoutH, (class_2561)class_2561.method_43470(this.dockSide == 1 ? "◀" : "▶"), b -> {
                this.flyoutOpen = false;
                this.screenShake = 0.6f;
                this.playSound(class_3417.field_14709, 1.3f, 0.7f);
                this.buildTabWidgets();
            });
            collapseBtn.setCustomBgColor(0xDD283448);
            this.addClassicFixed(collapseBtn, closeFlyoutX, headerBtnY, closeFlyoutW, closeFlyoutH, "Спрятать панель", "Сворачивает конфигурацию обратно в боковое меню.", "Нажмите на иконку в боковом меню, чтобы снова открыть.");
            int undockFlyoutW = 16;
            int undockFlyoutX = closeFlyoutX - undockFlyoutW - 4;
            ModernButtonWidget undockBtn = new ModernButtonWidget(undockFlyoutX, headerBtnY, undockFlyoutW, closeFlyoutH, (class_2561)class_2561.method_43470("⤢"), b -> {
                this.undockToFloating(-1, -1);
            });
            undockBtn.setCustomBgColor(0xDD283448);
            this.addClassicFixed(undockBtn, undockFlyoutX, headerBtnY, undockFlyoutW, closeFlyoutH, "Вытащить в окно", "Открепляет меню от боковой стороны экрана.", "Превращает в свободное перемещаемое окно.");
            int styleFlyoutW = 16;
            int styleFlyoutX = undockFlyoutX - styleFlyoutW - 4;
            ModernButtonWidget styleFlyoutBtn = new ModernButtonWidget(styleFlyoutX, headerBtnY, styleFlyoutW, closeFlyoutH, (class_2561)class_2561.method_43470("§b★"), b -> {
                this.toggleSettingsUiStyle();
            });
            styleFlyoutBtn.setCustomBgColor(0xDD1A2D42);
            this.addClassicFixed(styleFlyoutBtn, styleFlyoutX, headerBtnY, styleFlyoutW, closeFlyoutH, "Новый интерфейс", "Переключает настройки на современный аккуратный вид с боковым меню.", "Вернуться к классике можно в любой момент.");
        } else {
            int closeBtnW = 16;
            int closeBtnH = 15;
            int closeBtnX = this.panelX + this.panelWidth - closeBtnW - 8;
            ModernButtonWidget closeBtn = new ModernButtonWidget(closeBtnX, headerBtnY, closeBtnW, closeBtnH, (class_2561)class_2561.method_43470("X"), b -> {
                this.method_25419();
            });
            closeBtn.setCustomBgColor(0xDD442228);
            this.addClassicFixed(closeBtn, closeBtnX, headerBtnY, closeBtnW, closeBtnH, "Закрыть", "Закрывает меню настроек (ESC).", "Все параметры сохраняются мгновенно.");
            int masterW = 34;
            int masterX = closeBtnX - masterW - 3;
            ModernButtonWidget masterBtn = new ModernButtonWidget(masterX, headerBtnY, masterW, closeBtnH, (class_2561)class_2561.method_43470(HudConfig.INSTANCE.enabled ? "§aВКЛ" : "§cВЫКЛ"), b -> {
                HudConfig.INSTANCE.enabled = !HudConfig.INSTANCE.enabled;
                this.screenShake = 1.2f;
                b.method_25355((class_2561)class_2561.method_43470(HudConfig.INSTANCE.enabled ? "§aВКЛ" : "§cВЫКЛ"));
                b.setCustomBgColor(HudConfig.INSTANCE.enabled ? -585408992 : -578093056);
                HudConfig.save();
                this.triggerFeedback(HudConfig.INSTANCE.enabled ? "§aМод включен" : "§cМод выключен", HudConfig.INSTANCE.enabled ? 58879 : 0xFF5F56);
            });
            masterBtn.setCustomBgColor(HudConfig.INSTANCE.enabled ? -585408992 : -578093056);
            this.addClassicFixed(masterBtn, masterX, headerBtnY, masterW, closeBtnH, "Главный статус", "Полное включение или отключение интерфейса мода.", "ВКЛ для работы карточки и субтитров.");
            int favBtnW = 16;
            int favBtnX = masterX - favBtnW - 3;
            ModernButtonWidget favBtn = new ModernButtonWidget(favBtnX, headerBtnY, favBtnW, closeBtnH, (class_2561)class_2561.method_43470(""), b -> {
                if (this.field_22787 != null) {
                    this.field_22787.method_1507((class_437)new FavoritesScreen(this));
                }
            });
            favBtn.setIconTexture(ICON_FAVORITE, 10);
            favBtn.setCustomBgColor(0xDD283448);
            this.addClassicFixed(favBtn, favBtnX, headerBtnY, favBtnW, closeBtnH, "Избранное", "Список сохранённых любимых треков.", "Нажмите для открытия каталога песен.");
            int keyBtnW = 16;
            int keyBtnX = favBtnX - keyBtnW - 3;
            ModernButtonWidget keyBtn = new ModernButtonWidget(keyBtnX, headerBtnY, keyBtnW, closeBtnH, (class_2561)class_2561.method_43470("§e⌨"), b -> {
                if (this.field_22787 != null) {
                    this.field_22787.method_1507((class_437)new KeybindSetupScreen(this));
                }
            });
            keyBtn.setCustomBgColor(0xDD283448);
            this.addClassicFixed(keyBtn, keyBtnX, headerBtnY, keyBtnW, closeBtnH, "Горячие клавиши", "Экран настройки кнопок переключения треков.", "Управляйте музыкой с клавиатуры во время игры.");
            int diagBtnW = 16;
            int diagBtnX = keyBtnX - diagBtnW - 3;
            ModernButtonWidget diagBtn = new ModernButtonWidget(diagBtnX, headerBtnY, diagBtnW, closeBtnH, (class_2561)class_2561.method_43470("§b⚡"), b -> {
                if (this.field_22787 != null) {
                    this.field_22787.method_1507((class_437)new SystemDiagnosticsScreen(this, new KeybindSetupScreen(this)));
                }
            });
            diagBtn.setCustomBgColor(0xDD283448);
            this.addClassicFixed(diagBtn, diagBtnX, headerBtnY, diagBtnW, closeBtnH, "Диагностика", "Проверка связи со службой Windows Media и плеером.", "Нажмите для отчёта о работе субтитров.");
            int twitchBtnW = 16;
            int twitchBtnX = diagBtnX - twitchBtnW - 3;
            ModernButtonWidget twitchBtn = new ModernButtonWidget(twitchBtnX, headerBtnY, twitchBtnW, closeBtnH, (class_2561)class_2561.method_43470(""), b -> {
                if (this.field_22787 != null) {
                    this.field_22787.method_1507((class_437)new TwitchSettingsScreen(this));
                }
            });
            twitchBtn.setIconTexture(TWITCH_ICON, 10);
            twitchBtn.setCustomBgColor(HudConfig.INSTANCE.twitchEnabled ? 0xDD9146FF : 0xDD283448);
            this.addClassicFixed(twitchBtn, twitchBtnX, headerBtnY, twitchBtnW, closeBtnH, "Twitch интеграция", "Настройка стрима, плашек сабов и наград канала.", "Нажмите для открытия настроек Twitch.");
            int daBtnW = 18;
            int daBtnX = twitchBtnX - daBtnW - 3;
            ModernButtonWidget daBtn = new ModernButtonWidget(daBtnX, headerBtnY, daBtnW, closeBtnH, (class_2561)class_2561.method_43470(HudConfig.INSTANCE.daEnabled ? "§fDA" : "§6DA"), b -> {
                if (this.field_22787 != null) {
                    this.field_22787.method_1507((class_437)new DonationAlertsSettingsScreen(this));
                }
            });
            daBtn.setCustomBgColor(HudConfig.INSTANCE.daEnabled ? 0xDDFA7218 : 0xDD283448);
            this.addClassicFixed(daBtn, daBtnX, headerBtnY, daBtnW, closeBtnH, "DonationAlerts", "Подключение DonationAlerts и вывод донатов в HUD.", "Нажмите для настройки токена и фильтров.");
            int newUiBtnW = 34;
            int newUiBtnX = daBtnX - newUiBtnW - 3;
            ModernButtonWidget newUiBtn = new ModernButtonWidget(newUiBtnX, headerBtnY, newUiBtnW, closeBtnH, (class_2561)class_2561.method_43470("§bНовый"), b -> {
                this.toggleSettingsUiStyle();
            });
            newUiBtn.setCustomBgColor(0xDD1A2D42);
            this.addClassicFixed(newUiBtn, newUiBtnX, headerBtnY, newUiBtnW, closeBtnH, "Новый интерфейс", "Переключает настройки на современный аккуратный вид с боковым меню.", "Вернуться обратно к классике можно одной кнопкой.");
            this.registerHelp(this.panelX + 8, this.panelY + 4, Math.max(20, newUiBtnX - (this.panelX + 8) - 2), 18, "Перемещение панели", "Зажмите ЛКМ за шапку и перетащите меню.", "Свободно перемещается по экрану.");

            String[] tabLabels = new String[]{"Виджет", "Текст", "Цвет", "Сессия", "Профили", "Ещё"};
            String[] tabTitles = new String[]{"Вкладка «Виджет»", "Вкладка «Текст»", "Вкладка «Цвета»", "Вкладка «Сессия»", "Вкладка «Профили»", "Вкладка «Ещё»"};
            String[] tabDescs = new String[]{
                "Внешний вид, макет, мини-текст и размер карточки трека.",
                "Отображение субтитров, акценты, дроп, 3D и STT.",
                "Выбор палитры фона, текста, акцентов и дропа.",
                "Музыкальная статистика, приглушение, бейджи и плеер.",
                "Переключение, создание, копирование и импорт профилей.",
                "Разделы, DonationAlerts, заставка при запуске и сброс."
            };
            String[] tabRecs = new String[]{
                "Основные параметры визитки плеера.",
                "Выбор режима, анимаций и важных слов.",
                "Круг и пресеты для точного подбора цвета.",
                "Управление сессией и совместными комнатами.",
                "Быстрый обмен пресетами без токенов.",
                "Быстрый доступ ко всем экранам и заставке."
            };
            int tabY = this.panelY + 25;
            int tabH = 18;
            int tabsTotalW = this.panelWidth - 16;
            int tabGap = 2;
            int tabW = (tabsTotalW - tabGap * (tabLabels.length - 1)) / tabLabels.length;
            for (int ti = 0; ti < tabLabels.length; ++ti) {
                final int tabIdx = ti;
                int tx = this.panelX + 8 + ti * (tabW + tabGap);
                int tw = ti == tabLabels.length - 1 ? (tabsTotalW - ti * (tabW + tabGap)) : tabW;
                ModernButtonWidget tabBtn = new ModernButtonWidget(tx, tabY, tw, tabH, (class_2561)class_2561.method_43470(tabLabels[ti]), b -> {
                    if (this.currentTab != tabIdx) {
                        this.closeDropdown();
                        this.currentTab = tabIdx;
                        this.classicScrollY = 0.0f;
                        this.classicScrollTargetY = 0.0f;
                        this.screenShake = 0.0f;
                        this.tabSwitchStartTime = System.currentTimeMillis();
                        if (tabIdx == 2 && this.paletteColorWheel != null) {
                            this.paletteColorWheel.setColorFromRgb(this.getCurrentTargetColor());
                        }
                        this.buildTabWidgets();
                        this.triggerFeedback("Вкладка: §b" + tabLabels[tabIdx], 58879);
                    }
                });
                tabBtn.setPrimary(this.currentTab == ti);
                this.addClassicFixed(tabBtn, tx, tabY, tw, tabH, tabTitles[ti], tabDescs[ti], tabRecs[ti]);
            }
        }

        int viewY = this.panelY + (this.dockSide != 0 ? 24 : 46);
        int viewH = this.panelHeight - (this.dockSide != 0 ? 28 : 50);
        int innerX = this.panelX + (this.dockSide != 0 ? 8 : 10);
        int innerW = this.panelWidth - (this.dockSide != 0 ? 20 : 24) - 6;
        int ry = 2;
        ry = switch (this.currentTab) {
            case 0 -> this.buildClassicTab0(ry, viewY, innerX, innerW);
            case 1 -> this.buildClassicTab1(ry, viewY, innerX, innerW);
            case 2 -> this.buildClassicTab2(ry, viewY, innerX, innerW);
            case 3 -> this.buildClassicTab3(ry, viewY, innerX, innerW);
            case 4 -> this.buildClassicTab4Profiles(ry, viewY, innerX, innerW);
            default -> this.buildClassicTab5(ry, viewY, innerX, innerW);
        };
        this.classicContentHeight = ry + 4;
        this.classicMaxScroll = Math.max(0, this.classicContentHeight - viewH);
        this.classicScrollTargetY = Math.max(0.0f, Math.min((float)this.classicMaxScroll, this.classicScrollTargetY));
        this.classicScrollY = Math.max(0.0f, Math.min((float)this.classicMaxScroll, this.classicScrollY));
        this.syncClassicScrollPositions();
    }

    private void addClassicFixed(class_339 w, int x, int y, int width, int height, String title, String desc, String rec) {
        this.classicFixedWidgets.add(w);
        this.method_37063(w);
        if (title != null) {
            this.registerHelp(x, y, width, height, title, desc, rec != null ? rec : "");
        }
    }

    private void addClassicScroll(class_339 w, int relY, String title, String desc, String rec) {
        this.classicScrollWidgets.add(new ClassicScrollWidget(w, relY, w.field_22763));
        this.method_37063(w);
        if (title != null) {
            this.classicScrollHelpEntries.add(new ClassicScrollHelpEntry(w.method_46426(), relY, w.method_25368(), w.method_25364(), title, desc, rec != null ? rec : ""));
        }
    }

    private void syncClassicScrollPositions() {
        int viewY = this.panelY + (this.dockSide != 0 ? 24 : 46);
        int viewH = this.panelHeight - (this.dockSide != 0 ? 28 : 50);
        int scrollInt = Math.round(this.classicScrollY);
        for (ClassicScrollWidget entry : this.classicScrollWidgets) {
            class_339 w = entry.widget();
            int wy = viewY + entry.relY() - scrollInt;
            w.method_46419(wy);
            boolean visible = wy + w.method_25364() > viewY && wy < viewY + viewH;
            w.field_22764 = visible;
            w.field_22763 = visible && entry.baseActive();
        }
        if (this.currentTab == 2 && this.classicWheelRelY >= 0 && this.paletteColorWheel != null && !this.paletteColorWheel.isDragging()) {
            int desiredWheelY = viewY + this.classicWheelRelY - scrollInt;
            if (desiredWheelY != this.paletteColorWheel.y) {
                this.paletteColorWheel = new ColorWheelWidget(this.paletteColorWheel.x, desiredWheelY, this.paletteColorWheel.size, this.getCurrentTargetColor(), rgb -> {
                    this.setCurrentTargetColor((int)rgb);
                });
            }
        }
    }

    private boolean isInClassicPanelOrDock(int mx, int my) {
        if (this.dockSide != 0 && mx >= this.dockX && mx <= this.dockX + this.dockW && my >= this.dockY && my <= this.dockY + this.dockH) {
            return true;
        }
        return (this.dockSide == 0 || this.flyoutOpen) && mx >= this.panelX && mx <= this.panelX + this.panelWidth && my >= this.panelY && my <= this.panelY + this.panelHeight;
    }

    private boolean isInClassicViewport(int mx, int my) {
        if (this.dockSide != 0 && !this.flyoutOpen) {
            return false;
        }
        int viewX = this.panelX + 6;
        int viewY = this.panelY + (this.dockSide != 0 ? 24 : 46);
        int viewW = this.panelWidth - 12;
        int viewH = this.panelHeight - (this.dockSide != 0 ? 28 : 50);
        return mx >= viewX && mx <= viewX + viewW && my >= viewY && my <= viewY + viewH;
    }

    private int buildClassicTab0(int ry, int viewY, int innerX, int innerW) {
        int colW = (innerW - 4) / 2;
        int col2X = innerX + colW + 4;
        int col2W = innerW - colW - 4;

        SettingsProfileManager.SettingsProfile actProf = SettingsProfileManager.getActiveProfile();
        String profArrow = (this.activeDropdownId != null && "PROFILE".equals(this.activeDropdownId)) ? " §b▲" : " §7▼";
        ModernButtonWidget btnProfQuick = new ModernButtonWidget(innerX, viewY + ry, innerW, 18, (class_2561)class_2561.method_43470("Профиль: §e" + actProf.name + profArrow), b -> {
            this.openProfileDropdown(b.method_46426(), b.method_46427(), b.method_25368());
        });
        btnProfQuick.setAlignLeft(true).setAccentDotColor(actProf.accentColor);
        this.addClassicScroll(btnProfQuick, ry, "Быстрый профиль", SettingsProfileManager.buildProfileSummary(actProf), "Быстрое переключение профилей настроек.");

        ry += 21;
        String styleArrow = (this.activeDropdownId != null && "HUD_STYLE".equals(this.activeDropdownId)) ? " §b▲" : " §7▼";
        ModernButtonWidget btnStyle = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Стиль: §b" + this.getHudStyleName() + styleArrow), b -> {
            this.openStyleDropdown(b.method_46426(), b.method_46427(), b.method_25368());
        });
        this.addClassicScroll(btnStyle, ry, "Стиль карточки HUD", "Выбор дизайна карточки плеера из 4 пресетов.", "Тёмный минимал, Стекло + Амбиент, Винил-дека или Остров.");

        boolean isLarge = "LARGE".equalsIgnoreCase(HudConfig.INSTANCE.hudSize);
        ModernButtonWidget btnSize = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Размер: " + (isLarge ? "§bБольшой" : "§7Компакт")), b -> {
            HudConfig.INSTANCE.hudSize = "LARGE".equalsIgnoreCase(HudConfig.INSTANCE.hudSize) ? "COMPACT" : "LARGE";
            this.refreshHudPreviewCoords();
            HudConfig.save();
            this.screenShake = 0.8f;
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnSize, ry, "Размер карточки", "Переключение между большим и компактным видом.", "Большой с винилом или аккуратный Компакт.");

        ry += 21;
        boolean isPopup = "POPUP".equalsIgnoreCase(HudConfig.INSTANCE.hudDisplayType);
        ModernButtonWidget btnPopup = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Показ: " + (isPopup ? "§bВсплыв." : "§aВсегда")), b -> {
            HudConfig.INSTANCE.hudDisplayType = "POPUP".equalsIgnoreCase(HudConfig.INSTANCE.hudDisplayType) ? "ALWAYS" : "POPUP";
            HudConfig.save();
            this.screenShake = 0.8f;
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnPopup, ry, "Показ карточки", "Всплывает при смене трека или видна всегда.", "Всплывающий не загромождает экран.");

        ModernButtonWidget btnMiniKaraoke = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Мини-текст: " + (HudConfig.INSTANCE.hudMiniKaraoke ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.hudMiniKaraoke = !HudConfig.INSTANCE.hudMiniKaraoke;
            HudConfig.save();
            this.screenShake = 0.5f;
            this.triggerFeedback("§bМини-текст в HUD: " + (HudConfig.INSTANCE.hudMiniKaraoke ? "§aВКЛ" : "§cВЫКЛ"), HudConfig.INSTANCE.hudMiniKaraoke ? 0x10B981 : 0xFF5F56);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnMiniKaraoke, ry, "Мини-текст в карточке", "Показывает живую караоке-строку прямо внутри виджета трека.", "Удобно следить за словами с первого взгляда.");

        ry += 21;
        int folderW = 20;
        int bgW = innerW - folderW - 4;
        String currentBgName = HudConfig.INSTANCE.customBackgroundFile.isEmpty() ? "Сплошной" : HudConfig.INSTANCE.customBackgroundFile;
        String bgArrow = (this.activeDropdownId != null && "BG_FILE".equals(this.activeDropdownId)) ? " §b▲" : " §7▼";
        ModernButtonWidget btnBg = new ModernButtonWidget(innerX, viewY + ry, bgW, 18, (class_2561)class_2561.method_43470("Фон: " + currentBgName + bgArrow), b -> {
            this.openBgDropdown(b.method_46426(), b.method_46427(), b.method_25368() + 24);
        });
        this.addClassicScroll(btnBg, ry, "Картинка фона (.PNG / .JPG)", "Выбор текстуры фона из выпадающего списка.", "Сплошной цвет или картинки из папки backgrounds.");

        ModernButtonWidget btnFolder = new ModernButtonWidget(innerX + bgW + 4, viewY + ry, folderW, 18, (class_2561)class_2561.method_43470("📁"), b -> {
            CustomBackgroundManager.INSTANCE.openBackgroundsFolder();
            this.refreshBackgroundList();
            this.triggerFeedback("§a📁 Папка фонов открыта", 58879);
        });
        btnFolder.setCustomBgColor(0xDD182232);
        this.addClassicScroll(btnFolder, ry, "Папка фонов", "Открывает папку backgrounds в Проводнике.", "Добавляйте картинки прямо во время игры.");

        ry += 21;
        ModernButtonWidget btnEq = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Эквалайзер: " + (HudConfig.INSTANCE.showEqualizer ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.showEqualizer = !HudConfig.INSTANCE.showEqualizer;
            HudConfig.save();
            this.screenShake = 0.8f;
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnEq, ry, "Эквалайзер", "Столбики на карточке, скачущие под музыку.", "ВКЛ для живого вида плеера.");

        ModernButtonWidget btnBeat = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Бит-пульс: " + (HudConfig.INSTANCE.beatBounce ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.beatBounce = !HudConfig.INSTANCE.beatBounce;
            HudConfig.save();
            this.screenShake = 0.0f;
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnBeat, ry, "Бит-пульс", "Мягкая пульсация карточки и меню в такт басам.", "Создаёт эффект живой музыки.");

        ry += 21;
        ModernButtonWidget btnBar = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Полоса: " + (HudConfig.INSTANCE.showProgressBar ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.showProgressBar = !HudConfig.INSTANCE.showProgressBar;
            HudConfig.save();
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnBar, ry, "Полоса времени", "Линия прогресса трека внизу карточки.", "Показывает, сколько времени прошло.");

        ModernButtonWidget btnAuto = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Отражение: " + (HudConfig.INSTANCE.autoAdaptLayout ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.autoAdaptLayout = !HudConfig.INSTANCE.autoAdaptLayout;
            HudConfig.save();
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnAuto, ry, "Отражение макета", "Меняет обложку и текст местами у левого края.", "Обложка всегда ближе к краю экрана.");

        ry += 21;
        if (!HudConfig.INSTANCE.customBackgroundFile.isEmpty()) {
            ModernSliderWidget sCustomAlpha = new ModernSliderWidget(innerX, viewY + ry, innerW, 16, "Фон карт.: ", HudConfig.INSTANCE.customBackgroundAlpha, val -> String.format(Locale.ROOT, "%d%%", (int)(val * 100.0)), val -> {
                HudConfig.INSTANCE.customBackgroundAlpha = val.floatValue();
            }).setOnRelease(HudConfig::save);
            this.addClassicScroll(sCustomAlpha, ry, "Прозрачность картинки", "Плотность картинки фона от 0 до 100%.", "Позволяет сделать текстуру полупрозрачной.");
            ry += 19;
        }
        ModernSliderWidget sAlpha = new ModernSliderWidget(innerX, viewY + ry, innerW, 16, "Прозрачность: ", HudConfig.INSTANCE.hudBackgroundAlpha, val -> String.format(Locale.ROOT, "%d%%", (int)(val * 100.0)), val -> {
            HudConfig.INSTANCE.hudBackgroundAlpha = val.floatValue();
        }).setOnRelease(HudConfig::save);
        this.addClassicScroll(sAlpha, ry, "Прозрачность", "Плотность фона карточки от 0 до 100%.", "80% - 90% дают глубокий матовый оникс.");

        ry += 19;
        ModernSliderWidget sRad = new ModernSliderWidget(innerX, viewY + ry, innerW, 16, "Скругление: ", (double)HudConfig.INSTANCE.cornerRadius / 20.0, val -> String.format(Locale.ROOT, "%d px", (int)Math.round(val * 20.0)), val -> {
            HudConfig.INSTANCE.cornerRadius = (int)Math.round(val * 20.0);
        }).setOnRelease(HudConfig::save);
        this.addClassicScroll(sRad, ry, "Скругление углов", "Плавность углов карточки от 0 до 20 пикселей.", "10 - 14 px выглядит наиболее аккуратно.");

        ry += 19;
        int resetBtnW = 54;
        int scaleSliderW = innerW - resetBtnW - 4;
        double initialScaleNorm = ((double)HudConfig.INSTANCE.hudScale - 0.2) / 3.8;
        ModernSliderWidget sScale = new ModernSliderWidget(innerX, viewY + ry, scaleSliderW, 16, "Масштаб HUD: ", initialScaleNorm, val -> String.format(Locale.ROOT, "%.2fx", 0.2 + val * 3.8), val -> {
            float newScale = (float)(0.2 + val * 3.8);
            HudConfig.INSTANCE.hudScale = (float)Math.round(newScale * 20.0f) / 20.0f;
            this.refreshHudPreviewCoords();
        }).setOnRelease(HudConfig::save);
        this.addClassicScroll(sScale, ry, "Масштаб", "Размер карточки на экране (от 0.2x до 4.0x).", "1.0x - 1.1x оптимально для игры.");

        ModernButtonWidget btnReset = new ModernButtonWidget(innerX + scaleSliderW + 4, viewY + ry, resetBtnW, 16, (class_2561)class_2561.method_43470("§7Сброс"), b -> {
            this.hudPositionDirty = false;
            HudConfig.INSTANCE.resetToDefault();
            this.refreshHudPreviewCoords();
            this.initColorWheels();
            HudConfig.save();
            this.screenShake = 1.2f;
            this.buildTabWidgets();
            this.triggerFeedback("§bНастройки HUD сброшены", 0x38BDF8);
        });
        this.addClassicScroll(btnReset, ry, "Сброс вида", "Возврат стиля, размера, масштаба и позиции по умолчанию.", "Поможет, если карточка сместилась.");
        return ry + 18;
    }

    private int buildClassicTab1(int ry, int viewY, int innerX, int innerW) {
        int colW = (innerW - 4) / 2;
        int col2X = innerX + colW + 4;
        int col2W = innerW - colW - 4;

        String modeArrow = (this.activeDropdownId != null && "SUB_MODE".equals(this.activeDropdownId)) ? " §b▲" : " §7▼";
        ModernButtonWidget btnMode = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Режим: " + this.getSubtitlesModeName() + modeArrow), b -> {
            this.openSubModeDropdown(b.method_46426(), b.method_46427(), b.method_25368());
        });
        this.addClassicScroll(btnMode, ry, "Режим субтитров", "Выбор режима отображения из выпадающего списка.", "2D экран, За игроком, 3D в мире или ВЫКЛ.");

        String animArrow = (this.activeDropdownId != null && "ANIMATION".equals(this.activeDropdownId)) ? " §b▲" : " §7▼";
        ModernButtonWidget btnAnim = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Эффект: §b" + this.getAnimationName() + animArrow), b -> {
            this.openAnimDropdown(b.method_46426(), b.method_46427(), b.method_25368());
        });
        this.addClassicScroll(btnAnim, ry, "Анимация слов", "Выбор эффекта появления и движения слов.", "Караоке, Тряска + Глитч, Волна и MiSide.");

        ry += 21;
        ModernButtonWidget btnOneWord = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("По 1 слову: " + (HudConfig.INSTANCE.subtitlesOneWordMode ? "§aВКЛ" : "§7ВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesOneWordMode = !HudConfig.INSTANCE.subtitlesOneWordMode;
            HudConfig.save();
            this.triggerFeedback("§d✦ Разбивка по 1 слову: " + (HudConfig.INSTANCE.subtitlesOneWordMode ? "§aВКЛ" : "§cВЫКЛ"), 58879);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnOneWord, ry, "По 1 слову", "Показывать субтитры строго по одному слову во всех режимах.", "Подходит для динамичных треков.");

        boolean is3DAny = "WORLD_3D".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesMode) || "WORLD_FOLLOW".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesMode) || "WORLD_BLOCK".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesMode) || "WORLD_SURFACE".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesMode);
        if (is3DAny) {
            ModernButtonWidget btnTest3D = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("§b✦ Тест 3D"), b -> {
                if (YandexMusicHudMod.INSTANCE != null && YandexMusicHudMod.INSTANCE.getLyricsManager() != null) {
                    YandexMusicHudMod.INSTANCE.getLyricsManager().spawnTestBubble();
                }
                this.triggerFeedback("§b✦ Тестовые 3D субтитры запущены!", 58879);
            });
            this.addClassicScroll(btnTest3D, ry, "Тест 3D субтитров", "Создаёт тестовую 3D-строку на 15 секунд перед игроком.", "Удобно настроить дистанцию и размер прямо в игре.");
        } else {
            ModernButtonWidget btnReset2D = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("По центру 2D"), b -> {
                HudConfig.INSTANCE.sub2DPositionX = 0.5;
                HudConfig.INSTANCE.sub2DPositionY = 0.8462962962962963;
                HudConfig.save();
                this.triggerFeedback("2D субтитры сброшены по центру", 58879);
            });
            this.addClassicScroll(btnReset2D, ry, "По центру", "Возвращает 2D-субтитры в нижний центр экрана.", "Стандартное положение 2D текста.");
        }

        ry += 21;
        ModernButtonWidget btnEditor = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("§bРедактор текста"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new LyricEditorScreen(this));
            }
        });
        btnEditor.setCustomBgColor(0xDD1B3348);
        this.addClassicScroll(btnEditor, ry, "Редактор субтитров", "Все строки и тайминги трека с тегами акцентов.", "Позволяет править текст и персональный стиль песни.");

        ModernButtonWidget btnFont = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("§eВыбор шрифта"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new FontSelectorScreen(this, HudConfig.INSTANCE.subtitlesFont, string -> {
                    HudConfig.INSTANCE.subtitlesFont = string;
                    HudConfig.save();
                    this.buildTabWidgets();
                }));
            }
        });
        btnFont.setCustomBgColor(0xDD283448);
        this.addClassicScroll(btnFont, ry, "Выбор шрифта", "Выбор шрифта субтитров с предпросмотром.", "Поддерживаются встроенные и системные шрифты.");

        ry += 21;
        ModernButtonWidget btnBgText = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Фон текста: " + (HudConfig.INSTANCE.subtitlesBgEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesBgEnabled = !HudConfig.INSTANCE.subtitlesBgEnabled;
            HudConfig.save();
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnBgText, ry, "Подложка текста", "Тёмный фон за словами для лучшей читаемости.", "Буквы не теряются на светлом фоне.");

        ModernButtonWidget btnShadow = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Тень текста: " + (HudConfig.INSTANCE.subtitlesTextShadow ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesTextShadow = !HudConfig.INSTANCE.subtitlesTextShadow;
            HudConfig.save();
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnShadow, ry, "Тень букв", "Контурная тень под текстом.", "Делает текст чётким и читаемым.");

        ry += 21;
        ModernButtonWidget btnF1 = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("В F1: " + (HudConfig.INSTANCE.subtitlesVisibleInF1 ? "§aВКЛ" : "§7ВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesVisibleInF1 = !HudConfig.INSTANCE.subtitlesVisibleInF1;
            HudConfig.save();
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnF1, ry, "Показ при F1", "Оставляет субтитры при скрытом интерфейсе.", "Удобно для красивых скриншотов и видео.");

        ModernButtonWidget btnOccl = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("За мобами: " + (HudConfig.INSTANCE.subtitlesSeeThrough ? "§eСквозь" : "§aСкрывать")), b -> {
            HudConfig.INSTANCE.subtitlesSeeThrough = !HudConfig.INSTANCE.subtitlesSeeThrough;
            HudConfig.save();
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnOccl, ry, "Перекрытие мобами", "Прятать 3D-субтитры за мобами и игроками.", "Сквозь делает текст видимым через стены.");

        ry += 21;
        ModernButtonWidget btnEmpToggle = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Важные слова: " + (HudConfig.INSTANCE.subtitlesEmphasisEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesEmphasisEnabled = !HudConfig.INSTANCE.subtitlesEmphasisEnabled;
            HudConfig.save();
            this.triggerFeedback("Важные слова: " + (HudConfig.INSTANCE.subtitlesEmphasisEnabled ? "§aВКЛ" : "§cВЫКЛ"), HudConfig.INSTANCE.subtitlesEmphasisColor);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnEmpToggle, ry, "Важные слова", "Автовыделение хуков, припева и ударных слов трека.", "Цвет и стиль настраиваются отдельно.");

        ModernButtonWidget btnDropToggle = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Дроп по звуку: " + (HudConfig.INSTANCE.subtitlesDropReactionEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesDropReactionEnabled = !HudConfig.INSTANCE.subtitlesDropReactionEnabled;
            if (!HudConfig.INSTANCE.subtitlesDropReactionEnabled) {
                AudioDropDetector.INSTANCE.reset();
            }
            HudConfig.save();
            this.triggerFeedback("Дроп по звуку: " + (HudConfig.INSTANCE.subtitlesDropReactionEnabled ? "§aВКЛ" : "§cВЫКЛ"), HudConfig.INSTANCE.subtitlesDropColor);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnDropToggle, ry, "Дроп по звуку", "Реакция субтитров на резкий скачок баса и энергии.", "Подчёркивает биты и кульминацию трека.");

        ry += 21;
        ModernButtonWidget btnEmpStyle = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Слова: §e" + this.getEmphasisStyleName()), b -> {
            this.cycleEmphasisStyle();
            this.triggerFeedback("Стиль слов: " + this.getEmphasisStyleName(), HudConfig.INSTANCE.subtitlesEmphasisColor);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnEmpStyle, ry, "Стиль важных слов", "Линия + жирный, увеличение, неон-свечение или подпись.", "Переключает стиль выделения важных слов.");

        ModernButtonWidget btnDropStyle = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Дроп: §d" + this.getDropStyleName()), b -> {
            this.cycleDropStyle();
            this.triggerFeedback("Эффект дропа: " + this.getDropStyleName(), HudConfig.INSTANCE.subtitlesDropColor);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnDropStyle, ry, "Эффект дропа", "Удар + тряска, цветное свечение или глитч-дроп.", "Определяет визуальный эффект во время бас-дропа.");

        ry += 21;
        int dropTestW = 72;
        int dropSensW = innerW - dropTestW - 4;
        double dropSensNorm = ((double)HudConfig.INSTANCE.subtitlesDropSensitivity - 0.10) / 0.90;
        ModernSliderWidget sDropSens = new ModernSliderWidget(innerX, viewY + ry, dropSensW, 17, "Чувств. дропа: ", Math.max(0.0, Math.min(1.0, dropSensNorm)), val -> String.format(Locale.ROOT, "%d%%", (int)Math.round((0.10 + val * 0.90) * 100.0)), val -> {
            HudConfig.INSTANCE.subtitlesDropSensitivity = (float)(0.10 + val * 0.90);
        }).setOnRelease(HudConfig::save);
        this.addClassicScroll(sDropSens, ry, "Чувствительность дропа", "Порог срабатывания по суббасу.", "70% оптимально для большинства треков.");

        ModernButtonWidget btnTestDrop = new ModernButtonWidget(innerX + dropSensW + 4, viewY + ry, dropTestW, 17, (class_2561)class_2561.method_43470("§dТест дропа"), b -> {
            AudioDropDetector.INSTANCE.triggerTestDrop(2400L);
            if (YandexMusicHudMod.INSTANCE != null && YandexMusicHudMod.INSTANCE.getLyricsManager() != null && YandexMusicHudMod.INSTANCE.getLyricsManager().getActiveBubbles().isEmpty()) {
                YandexMusicHudMod.INSTANCE.getLyricsManager().spawnTestBubble();
            }
            this.triggerFeedback("§dТест дропа запущен", HudConfig.INSTANCE.subtitlesDropColor);
        });
        this.addClassicScroll(btnTestDrop, ry, "Тест дропа", "Имитирует бас-дроп на 2.4 секунды для проверки эффекта.", "Заодно спавнит тестовую фразу при необходимости.");

        ry += 20;
        boolean is3DWorld = "WORLD_3D".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesMode);
        if (is3DWorld) {
            String sprintLabel = !HudConfig.INSTANCE.sprintWordsEnabled ? "§7ВЫКЛ" : (HudConfig.INSTANCE.sprintWordsChunkSize == 1 ? "§a1 сл." : "§b2 сл.");
            ModernButtonWidget btnSprint = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("При беге: " + sprintLabel), b -> {
                if (!HudConfig.INSTANCE.sprintWordsEnabled) {
                    HudConfig.INSTANCE.sprintWordsEnabled = true;
                    HudConfig.INSTANCE.sprintWordsChunkSize = 1;
                } else if (HudConfig.INSTANCE.sprintWordsChunkSize == 1) {
                    HudConfig.INSTANCE.sprintWordsChunkSize = 2;
                } else {
                    HudConfig.INSTANCE.sprintWordsEnabled = false;
                }
                HudConfig.save();
                this.buildTabWidgets();
            });
            this.addClassicScroll(btnSprint, ry, "Слова при беге", "Показ слов короткими порциями во время спринта.", "ВЫКЛ -> 1 сл. -> 2 сл.");

            String trailArrow = (this.activeDropdownId != null && "TRAIL".equals(this.activeDropdownId)) ? " §e▲" : " §7▼";
            ModernButtonWidget btnTrail = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Шлейф: §e" + HudConfig.INSTANCE.sprintWordsTrailLength + trailArrow), b -> {
                this.openTrailDropdown(b.method_46426(), b.method_46427(), b.method_25368());
            });
            this.addClassicScroll(btnTrail, ry, "Шлейф слов", "Количество парящих слов позади игрока (1-8).", "4-8 слов создают красивый след.");
            ry += 21;
        }
        double subScaleNorm = ((double)HudConfig.INSTANCE.subtitlesScale - 0.5) / 2.5;
        ModernSliderWidget sSubScale = new ModernSliderWidget(innerX, viewY + ry, colW, 17, "Текст: ", Math.max(0.0, Math.min(1.0, subScaleNorm)), val -> String.format(Locale.ROOT, "%.1fx", 0.5 + val * 2.5), val -> {
            HudConfig.INSTANCE.subtitlesScale = (float)(0.5 + val * 2.5);
        }).setOnRelease(HudConfig::save);
        this.addClassicScroll(sSubScale, ry, "Размер текста", "Масштаб шрифта субтитров от 0.5x до 3.0x.", "Подбирайте под ваш размер интерфейса.");

        double subDistNorm = ((double)HudConfig.INSTANCE.subtitlesDistance - 2.0) / 10.0;
        ModernSliderWidget sDist = new ModernSliderWidget(col2X, viewY + ry, col2W, 17, "Дальность: ", Math.max(0.0, Math.min(1.0, subDistNorm)), val -> String.format(Locale.ROOT, "%.1f бл.", 2.0 + val * 10.0), val -> {
            HudConfig.INSTANCE.subtitlesDistance = (float)(2.0 + val * 10.0);
        }).setOnRelease(HudConfig::save);
        this.addClassicScroll(sDist, ry, "Дистанция 3D", "Расстояние от глаз игрока до субтитров.", "4.5 - 12 блоков для комфортного обзора.");

        ry += 20;
        if (is3DWorld) {
            double sprintDistNorm = ((double)HudConfig.INSTANCE.sprintWordsDistance - 1.5) / 10.5;
            ModernSliderWidget sSprintDist = new ModernSliderWidget(innerX, viewY + ry, colW, 17, "Дист. бега: ", Math.max(0.0, Math.min(1.0, sprintDistNorm)), val -> String.format(Locale.ROOT, "%.1f бл.", 1.5 + val * 10.5), val -> {
                HudConfig.INSTANCE.sprintWordsDistance = (float)(1.5 + val * 10.5);
            }).setOnRelease(HudConfig::save);
            this.addClassicScroll(sSprintDist, ry, "Дистанция при беге", "Расстояние до слов во время спринта.", "3.0 - 12.0 блоков перед глазами.");

            double sprintHeightNorm = ((double)HudConfig.INSTANCE.sprintWordsHeight + 1.0) / 2.0;
            ModernSliderWidget sSprintHeight = new ModernSliderWidget(col2X, viewY + ry, col2W, 17, "Высота бега: ", Math.max(0.0, Math.min(1.0, sprintHeightNorm)), val -> String.format(Locale.ROOT, "%+.1f бл.", -1.0 + val * 2.0), val -> {
                HudConfig.INSTANCE.sprintWordsHeight = (float)(-1.0 + val * 2.0);
            }).setOnRelease(HudConfig::save);
            this.addClassicScroll(sSprintHeight, ry, "Высота при беге", "Смещение слов выше или ниже уровня глаз.", "0.0 блоков держит слова по центру.");
            ry += 20;
        }
        double initialOffsetNorm = ((double)HudConfig.INSTANCE.subtitlesOffsetMs + 4000.0) / 8000.0;
        int syncSliderW = innerW - 88;
        ModernSliderWidget sSync = new ModernSliderWidget(innerX, viewY + ry, syncSliderW, 16, "Сдвиг: ", Math.max(0.0, Math.min(1.0, initialOffsetNorm)), val -> String.format(Locale.ROOT, "%+.1f с", -4.0 + val * 8.0), val -> {
            HudConfig.INSTANCE.subtitlesOffsetMs = (int)Math.round((-4.0 + val * 8.0) * 1000.0);
        }).setOnRelease(HudConfig::save);
        this.addClassicScroll(sSync, ry, "Синхронизация", "Сдвиг времени субтитров от -4 до +4 секунд.", "Для Bluetooth-наушников поставьте +0.5 сек.");

        ModernButtonWidget bM = new ModernButtonWidget(innerX + syncSliderW + 3, viewY + ry, 27, 16, (class_2561)class_2561.method_43470("-0.5"), b -> {
            HudConfig.INSTANCE.subtitlesOffsetMs = Math.max(-4000, HudConfig.INSTANCE.subtitlesOffsetMs - 500);
            HudConfig.save();
            this.buildTabWidgets();
        });
        this.addClassicScroll(bM, ry, "Раньше на 0.5с", "Показывает слова чуть раньше звука.", "Если субтитры отстают от музыки.");

        ModernButtonWidget bZ = new ModernButtonWidget(innerX + syncSliderW + 32, viewY + ry, 24, 16, (class_2561)class_2561.method_43470("0с"), b -> {
            HudConfig.INSTANCE.subtitlesOffsetMs = 0;
            HudConfig.save();
            this.buildTabWidgets();
        });
        this.addClassicScroll(bZ, ry, "Сброс сдвига", "Возвращает сдвиг времени на 0 секунд.", "Стандарт для колонок и проводных наушников.");

        ModernButtonWidget bP = new ModernButtonWidget(innerX + syncSliderW + 58, viewY + ry, innerW - (syncSliderW + 58), 16, (class_2561)class_2561.method_43470("+0.5"), b -> {
            HudConfig.INSTANCE.subtitlesOffsetMs = Math.min(4000, HudConfig.INSTANCE.subtitlesOffsetMs + 500);
            HudConfig.save();
            this.buildTabWidgets();
        });
        this.addClassicScroll(bP, ry, "Позже на 0.5с", "Показывает слова чуть позже звука.", "Удобно для беспроводных наушников.");

        ry += 19;
        ModernButtonWidget btnReloadLyrics = new ModernButtonWidget(innerX, viewY + ry, innerW, 18, (class_2561)class_2561.method_43470("§b↻ Обновить текст трека"), b -> {
            if (YandexMusicHudMod.INSTANCE != null && YandexMusicHudMod.INSTANCE.getLyricsManager() != null) {
                YandexMusicHudMod.INSTANCE.getLyricsManager().reloadCurrentTrack();
            }
            this.triggerFeedback("§bИщу текст трека заново...", 0x38BDF8);
        });
        this.addClassicScroll(btnReloadLyrics, ry, "Обновить текст трека", "Принудительно запрашивает субтитры заново по всем источникам.", "Поможет при обрыве сети или смене трека.");

        ry += 21;
        ModernButtonWidget btnLiveStt = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Речь STT: " + (HudConfig.INSTANCE.liveSubtitlesEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.liveSubtitlesEnabled = !HudConfig.INSTANCE.liveSubtitlesEnabled;
            HudConfig.save();
            if (YandexMusicHudMod.INSTANCE != null && YandexMusicHudMod.INSTANCE.getLyricsManager() != null) {
                YandexMusicHudMod.INSTANCE.getLyricsManager().onLiveSubtitlesToggled(HudConfig.INSTANCE.liveSubtitlesEnabled);
            }
            this.triggerFeedback(HudConfig.INSTANCE.liveSubtitlesEnabled ? "§aРаспознавание речи: ВКЛ" : "§cРаспознавание речи: ВЫКЛ", HudConfig.INSTANCE.liveSubtitlesEnabled ? 0x10B981 : 0xFF5F56);
            this.buildTabWidgets();
        });
        btnLiveStt.setCustomBgColor(HudConfig.INSTANCE.liveSubtitlesEnabled ? -585408992 : -578093056);
        this.addClassicScroll(btnLiveStt, ry, "Распознавание речи", "Включает или полностью отключает живое распознавание (STT).", "Отключите, если не хотите субтитры без готового текста.");

        ModernButtonWidget btnLiveWord = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Live по словам: " + (HudConfig.INSTANCE.liveWordByWord ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.liveWordByWord = !HudConfig.INSTANCE.liveWordByWord;
            HudConfig.save();
            this.triggerFeedback(HudConfig.INSTANCE.liveWordByWord ? "§aПоказ по словам (Live): ВКЛ" : "§7Показ фразами (Live)", 58879);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnLiveWord, ry, "По словам в реальном времени", "Выводит каждое распознанное слово по очереди в реальном времени.", "При ВЫКЛ показывает целую фразу.");

        ry += 21;
        String curEngine = HudConfig.INSTANCE.liveSttEngine != null ? HudConfig.INSTANCE.liveSttEngine.toUpperCase(Locale.ROOT) : "AUTO";
        ModernButtonWidget btnLiveEngine = new ModernButtonWidget(innerX, viewY + ry, innerW, 18, (class_2561)class_2561.method_43470("Движок STT: §f" + ModernButtonWidget.stripSectionCodes(HudEditScreen.formatEngineLabel(curEngine).replace("ИИ:", "").trim())), b -> {
            String c = HudConfig.INSTANCE.liveSttEngine != null ? HudConfig.INSTANCE.liveSttEngine.toUpperCase(Locale.ROOT) : "AUTO";
            String next = "AUTO".equals(c) ? "WHISPER" : ("WHISPER".equals(c) ? "GOOGLE" : "AUTO");
            if ("GOOGLE".equals(next) && !com.example.yandexmusichud.lyrics.LiveAudioSubtitleGenerator.hasGoogleSpeechKey()) {
                next = "AUTO";
                this.triggerFeedback("\u00a7eДля Google STT нужен googleSpeechApiKey в конфиге; активен Whisper", 0xF59E0B);
            } else {
                this.triggerFeedback("\u00a7bДвижок распознавания: \u00a7f" + next, 58879);
            }
            HudConfig.INSTANCE.liveSttEngine = next;
            HudConfig.save();
            if ("GOOGLE".equals(next) && YandexMusicHudMod.INSTANCE != null && YandexMusicHudMod.INSTANCE.getLyricsManager() != null) {
                YandexMusicHudMod.INSTANCE.getLyricsManager().onLiveSubtitlesToggled(HudConfig.INSTANCE.liveSubtitlesEnabled);
            }
            this.buildTabWidgets();
        });
        btnLiveEngine.setCustomBgColor(0xDD223044);
        this.addClassicScroll(btnLiveEngine, ry, "Движок STT", "Whisper: локально без ключей; Google: ваш googleSpeechApiKey.", "Автовыбор приоритетно использует локальный Whisper.");
        return ry + 20;
    }

    private int buildClassicTab2(int ry, int viewY, int innerX, int innerW) {
        int gapPal = 3;
        int pillW = (innerW - gapPal * 3) / 4;
        String[] targetNames = new String[]{"Конфиг", "Фон HUD", "Полоса", "Текст", "Подложка", "Караоке", "Слова", "Дроп"};
        for (int i = 0; i < 8; ++i) {
            final int tIdx = i;
            int row = i / 4;
            int col = i % 4;
            int bx = innerX + col * (pillW + gapPal);
            int byRel = ry + row * 18;
            int bw = col == 3 ? (innerW - (pillW + gapPal) * 3) : pillW;
            ModernButtonWidget btn = new ModernButtonWidget(bx, viewY + byRel, bw, 16, (class_2561)class_2561.method_43470(targetNames[i]), b -> {
                this.paletteTarget = tIdx;
                this.screenShake = 0.0f;
                if (this.paletteColorWheel != null) {
                    this.paletteColorWheel.setColorFromRgb(this.getCurrentTargetColor());
                }
                this.buildTabWidgets();
            });
            btn.setPrimary(this.paletteTarget == tIdx);
            this.addClassicScroll(btn, byRel, null, null, null);
        }
        ry += 38;
        int wheelS = this.dockSide != 0 ? 68 : 76;
        this.classicWheelRelY = ry + 2;
        this.paletteColorWheel = new ColorWheelWidget(innerX + 2, viewY + this.classicWheelRelY - Math.round(this.classicScrollY), wheelS, this.getCurrentTargetColor(), rgb -> {
            this.setCurrentTargetColor((int)rgb);
        });

        int rightX = innerX + wheelS + 10;
        int rightW = innerW - wheelS - 10;
        this.classicColorPreviewRelY = ry;
        this.classicColorPreviewX = rightX;
        this.classicColorPreviewW = rightW;

        int brRelY = ry + 24;
        double curBr = this.paletteColorWheel != null ? (double)this.paletteColorWheel.getBrightness() : 1.0;
        ModernSliderWidget sliderBr = new ModernSliderWidget(rightX, viewY + brRelY, rightW, 17, "Яркость: ", curBr, val -> Math.round(val * 100.0) + "%", val -> {
            if (this.paletteColorWheel != null) {
                this.paletteColorWheel.setBrightness(val.floatValue());
                this.setCurrentTargetColor(this.paletteColorWheel.getRgb());
            }
        }).setOnRelease(HudConfig::save);
        this.addClassicScroll(sliderBr, brRelY, "Яркость цвета", "Регулирует яркость выбранного элемента.", "Значение сохраняется сразу при отпускании.");

        int presetRelY = ry + 45;
        int[] presetRgbs = new int[]{0x38BDF8, 0x10B981, 0xA855F7, 0xF59E0B, 0xF43F5E, 0xF8FAFC};
        String[] presetNames = new String[]{"Неон", "Изумруд", "Аметист", "Золото", "Рубин", "Белый"};
        int presetGap = 3;
        int presetW = Math.max(14, (rightW - presetGap * 5) / 6);
        int curTargetRgb = this.getCurrentTargetColor() & 0xFFFFFF;
        for (int pi = 0; pi < presetRgbs.length; ++pi) {
            final int presetRgb = presetRgbs[pi];
            final String presetName = presetNames[pi];
            boolean isCurPreset = curTargetRgb == presetRgb;
            String swatchMark = isCurPreset ? (presetRgb == 0xF8FAFC || presetRgb == 0xF59E0B ? "§0✓" : "§f✓") : "";
            int px = rightX + pi * (presetW + presetGap);
            int pw = pi == 5 ? Math.max(14, rightX + rightW - px) : presetW;
            ModernButtonWidget btnPreset = new ModernButtonWidget(px, viewY + presetRelY, pw, 16, (class_2561)class_2561.method_43470(swatchMark), b -> {
                this.setCurrentTargetColor(presetRgb);
                if (this.paletteColorWheel != null) {
                    this.paletteColorWheel.setColorFromRgb(presetRgb);
                }
                HudConfig.save();
                String hexStr = Integer.toHexString(0x1000000 | (presetRgb & 0xFFFFFF)).substring(1).toUpperCase(Locale.ROOT);
                this.triggerFeedback("§bПресет «" + presetName + "»: §e#" + hexStr, presetRgb);
                this.screenShake = 0.4f;
                this.buildTabWidgets();
            });
            btnPreset.setSwatchStyle(true).setCustomBgColor(0xFF000000 | presetRgb);
            this.addClassicScroll(btnPreset, presetRelY, "Пресет: " + presetName, "Быстрая установка оттенка для выбранного элемента.", "Нажмите, чтобы применить цвет и обновить круг.");
        }

        int resetRelY = ry + 64;
        ModernButtonWidget btnResetCol = new ModernButtonWidget(rightX, viewY + resetRelY, rightW, 17, (class_2561)class_2561.method_43470("Сбросить цвет"), b -> {
            switch (this.paletteTarget) {
                case 0 -> HudConfig.INSTANCE.configBackgroundColor = 0x0A0D14;
                case 1 -> HudConfig.INSTANCE.hudBackgroundColor = 0x0A0D14;
                case 2 -> HudConfig.INSTANCE.progressBarColor = -13312;
                case 3 -> HudConfig.INSTANCE.subtitlesColor = -1;
                case 4 -> HudConfig.INSTANCE.subtitlesBgColor = 0x11111E;
                case 5 -> HudConfig.INSTANCE.subtitlesActiveColor = -10496;
                case 6 -> HudConfig.INSTANCE.subtitlesEmphasisColor = 0xF5BC00;
                case 7 -> HudConfig.INSTANCE.subtitlesDropColor = 0xFF2E63;
            }
            this.initColorWheels();
            HudConfig.save();
            this.screenShake = 1.0f;
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnResetCol, resetRelY, "Сбросить цвет", "Возвращает цвет выбранного элемента к стандартному.", "Работает только для активной цели палитры.");
        return Math.max(this.classicWheelRelY + wheelS, resetRelY + 19) + 2;
    }

    private int buildClassicTab3(int ry, int viewY, int innerX, int innerW) {
        int colW = (innerW - 4) / 2;
        int col2X = innerX + colW + 4;
        int col2W = innerW - colW - 4;

        this.classicSessionCardRelY = ry;
        int shareW = 62;
        ModernButtonWidget btnShare = new ModernButtonWidget(innerX + innerW - shareW, viewY + ry + 8, shareW, 18, (class_2561)class_2561.method_43470("§bВ чат"), b -> {
            boolean sent = SessionStatsManager.INSTANCE.shareStatsToChat();
            if (sent) {
                this.triggerFeedback("§aСтатистика отправлена в чат!", 65416);
            } else {
                this.triggerFeedback("§cОтправка доступна только в мире!", 0xFF5555);
            }
        });
        btnShare.setCustomBgColor(0xDD007AFF);
        this.addClassicScroll(btnShare, ry + 8, "Поделиться в чат", "Отправляет статистику сессии в игровой чат.", "Покажите друзьям, сколько треков вы прослушали.");

        ry += 37;
        ModernButtonWidget btnDucking = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Приглушение: " + (HudConfig.INSTANCE.smartDuckingEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.smartDuckingEnabled = !HudConfig.INSTANCE.smartDuckingEnabled;
            HudConfig.save();
            this.triggerFeedback(HudConfig.INSTANCE.smartDuckingEnabled ? "§aПриглушение музыки: ВКЛ" : "§cПриглушение музыки: ВЫКЛ", 58879);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnDucking, ry, "Умное приглушение", "Приглушает музыку во время разговора в Simple Voice Chat.", "Помогает чётко слышать голос тиммейтов.");

        ModernButtonWidget btnAudioAnalysis = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Анализ звука: " + (HudConfig.INSTANCE.audioAnalysisEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.audioAnalysisEnabled = !HudConfig.INSTANCE.audioAnalysisEnabled;
            HudConfig.save();
            this.triggerFeedback(HudConfig.INSTANCE.audioAnalysisEnabled ? "§aАнализ звука: ВКЛ" : "§cАнализ звука: ВЫКЛ", 58879);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnAudioAnalysis, ry, "Анализ звука", "Запись короткого фрагмента звука для выравнивания текста без таймкодов.", "Выключите, если не хотите захват системного звука.");

        ry += 21;
        ModernButtonWidget btnPulseSync = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("PulseSync: " + (HudConfig.INSTANCE.pulseSyncIntegration ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.pulseSyncIntegration = !HudConfig.INSTANCE.pulseSyncIntegration;
            HudConfig.save();
            this.triggerFeedback(HudConfig.INSTANCE.pulseSyncIntegration ? "§aPulseSync интеграция: ВКЛ" : "§cPulseSync интеграция: ВЫКЛ", 58879);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnPulseSync, ry, "PulseSync интеграция", "Прямой перехват Яндекс Музыки через PulseSync.", "Идеальные тайминги без задержек SMTC.");

        ModernButtonWidget btnSafeMode = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Стрим-поток: " + (HudConfig.INSTANCE.safeMode ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.safeMode = !HudConfig.INSTANCE.safeMode;
            HudConfig.save();
            this.triggerFeedback(HudConfig.INSTANCE.safeMode ? "§aБезопасный режим: ВКЛ" : "§cБезопасный режим: ВЫКЛ", 58879);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnSafeMode, ry, "Стрим-поток", "Автоматический фоновый поиск трека по названию и авто-стриминг.", "Позволяет слушать совместную музыку в комнате.");

        ry += 22;
        this.classicBadgePreviewRelY = ry;
        this.classicBadgePreviewRelX = innerX;
        this.classicBadgePreviewW = innerW;
        ry += 29;

        ModernButtonWidget btnNametagBadge = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Над головой: " + (HudConfig.INSTANCE.playerNametagBadge ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            boolean next = !HudConfig.INSTANCE.playerNametagBadge;
            HudConfig.INSTANCE.playerNametagBadge = next;
            HudConfig.INSTANCE.showOwnNametagBadge = next;
            HudConfig.save();
            this.triggerFeedback(next ? "§aОформление над головой: ВКЛ" : "§cОформление над головой: ВЫКЛ", 58879);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnNametagBadge, ry, "Оформление над головой", "Включает или убирает компактный бейдж мода над головой игроков.", "Выключите, если хотите скрыть плашку над головой.");

        ModernButtonWidget btnTabBadge = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("В табе: " + (HudConfig.INSTANCE.tabBadgeEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.tabBadgeEnabled = !HudConfig.INSTANCE.tabBadgeEnabled;
            HudConfig.save();
            this.triggerFeedback(HudConfig.INSTANCE.tabBadgeEnabled ? "§aИконка мода в табе: ВКЛ" : "§cИконка в табе: ВЫКЛ", 58879);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnTabBadge, ry, "Иконка мода в табе", "Отображает цветную иконку мода перед ником в списке игроков (Tab).", "Совместимо с плагинами таба и серверами.");

        ry += 21;
        ModernButtonWidget btnLocalMusic = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("§bЛокальный плеер"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new LocalMusicScreen(this));
            }
        });
        btnLocalMusic.setCustomBgColor(0xDD00A3C4);
        this.addClassicScroll(btnLocalMusic, ry, "Локальный плеер", "Встроенный плеер локальных аудиофайлов (.mp3, .wav).", "Играйте музыку прямо из игры без браузера.");

        ModernButtonWidget btnYmSettings = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("§6Яндекс Музыка API"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new YandexMusicSettingsScreen(this));
            }
        });
        btnYmSettings.setCustomBgColor(-585419960);
        this.addClassicScroll(btnYmSettings, ry, "Яндекс Музыка API", "Настройка токена Яндекс, PulseSync и подключения.", "Позволяет получать тексты и управлять музыкой напрямую.");

        ry += 21;
        boolean inRoom = PlayerBadgeManager.INSTANCE.isInRoom();
        String roomText = inRoom ? ("§e♫ Комната: " + PlayerBadgeManager.INSTANCE.getCurrentRoom()) : "§b♫ Слушать вместе";
        ModernButtonWidget btnSyncRoom = new ModernButtonWidget(innerX, viewY + ry, innerW, 18, (class_2561)class_2561.method_43470(roomText), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new MusicSyncScreen(this));
            }
        });
        btnSyncRoom.setCustomBgColor(inRoom ? 0xDD9333EA : 0xDD0D9488);
        this.addClassicScroll(btnSyncRoom, ry, "Слушать вместе", "Открыть меню совместного прослушивания (Music Sync).", "Создание комнаты, подключение друзей и синхронизация.");
        return ry + 20;
    }

    private int buildClassicTab4Profiles(int ry, int viewY, int innerX, int innerW) {
        int colW = (innerW - 4) / 2;
        int col2X = innerX + colW + 4;
        int col2W = innerW - colW - 4;

        SettingsProfileManager.SettingsProfile active = SettingsProfileManager.getActiveProfile();
        boolean isDefault = SettingsProfileManager.DEFAULT_PROFILE_NAME.equalsIgnoreCase(active.name);

        this.classicActiveProfileBannerRelY = ry;
        this.classicActiveProfileBannerX = innerX;
        this.classicActiveProfileBannerW = innerW;
        ry += 29;

        ModernButtonWidget btnSaveProf = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Сохранить"), b -> {
            SettingsProfileManager.syncActiveProfileFromConfig();
            this.triggerFeedback("Сохранено в «" + active.name + "»", active.accentColor);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnSaveProf, ry, "Сохранить", "Перезапишет активный профиль «" + active.name + "» текущими настройками.", "Быстро фиксирует все изменения.");

        ModernButtonWidget btnDupProf = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Дублировать"), b -> {
            SettingsProfileManager.SettingsProfile dup = SettingsProfileManager.duplicateProfile(active.name);
            this.refreshAfterProfileChange();
            this.triggerFeedback("Создана копия: " + dup.name, dup.accentColor);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnDupProf, ry, "Дублировать", "Создаёт копию выбранного профиля.", "Удобно для экспериментов со стилем.");

        ry += 21;
        ModernButtonWidget btnExport = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Копировать код"), b -> {
            String code = SettingsProfileManager.exportProfileCode(active.name);
            try {
                class_310 mc = class_310.method_1551();
                if (mc != null && mc.method_22683() != null) {
                    GLFW.glfwSetClipboardString(mc.method_22683().method_4490(), code);
                }
                if (mc != null && mc.field_1774 != null) {
                    mc.field_1774.method_1455(code);
                }
            } catch (Throwable ignored) {
            }
            this.triggerFeedback("Код профиля скопирован", active.accentColor);
        });
        this.addClassicScroll(btnExport, ry, "Экспорт", "Копирует код профиля MSPROF1 без токенов и ключей.", "Безопасно делитесь настройками с друзьями.");

        ModernButtonWidget btnImport = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Импорт из буфера"), b -> {
            String clip = "";
            try {
                class_310 mc = class_310.method_1551();
                if (mc != null && mc.method_22683() != null) {
                    String rawClip = GLFW.glfwGetClipboardString(mc.method_22683().method_4490());
                    if (rawClip != null) {
                        clip = rawClip;
                    }
                }
            } catch (Throwable ignored) {
            }
            SettingsProfileManager.SettingsProfile imp = SettingsProfileManager.importProfileCode(clip, this.cleanProfileNameDraft);
            if (imp != null) {
                this.cleanProfileNameDraft = "";
                this.refreshAfterProfileChange();
                this.triggerFeedback("Импортирован: " + imp.name, imp.accentColor);
                this.buildTabWidgets();
            } else {
                this.triggerFeedback("В буфере нет кода профиля", 0xF43F5E);
            }
        });
        this.addClassicScroll(btnImport, ry, "Импорт", "Создаёт и включает профиль из кода в буфере обмена.", "Если задано имя ниже, использует его.");

        ry += 22;
        ModernTextFieldWidget nameField = new ModernTextFieldWidget(this.field_22793, innerX, viewY + ry, innerW, 18, (class_2561)class_2561.method_43470("Имя профиля"));
        nameField.setPlaceholder("Название профиля...");
        nameField.method_1880(24);
        nameField.method_1852(this.cleanProfileNameDraft);
        nameField.method_1863(s -> {
            this.cleanProfileNameDraft = s;
        });
        this.cleanProfileNameField = nameField;
        this.addClassicScroll(nameField, ry, "Имя профиля", "Введите имя для нового или переименованного профиля.", "До 24 символов.");

        ry += 21;
        ModernButtonWidget btnCreate = new ModernButtonWidget(innerX, viewY + ry, colW, 18, (class_2561)class_2561.method_43470("Создать"), b -> {
            SettingsProfileManager.SettingsProfile created = SettingsProfileManager.createProfile(this.cleanProfileNameDraft);
            this.cleanProfileNameDraft = "";
            this.triggerFeedback("Создан профиль: " + created.name, created.accentColor);
            this.buildTabWidgets();
        });
        btnCreate.setPrimary(true);
        this.addClassicScroll(btnCreate, ry, "Создать профиль", "Создаёт новый профиль с текущими настройками.", "Появится в списке профилей ниже.");

        ModernButtonWidget btnRename = new ModernButtonWidget(col2X, viewY + ry, col2W, 18, (class_2561)class_2561.method_43470("Переименовать"), b -> {
            if (SettingsProfileManager.renameProfile(active.name, this.cleanProfileNameDraft)) {
                String renamed = SettingsProfileManager.getActiveProfile().name;
                this.cleanProfileNameDraft = "";
                this.triggerFeedback("Переименован в: " + renamed, active.accentColor);
                this.buildTabWidgets();
            } else {
                this.triggerFeedback("Введите уникальное имя", 0xF59E0B);
            }
        });
        btnRename.field_22763 = !isDefault;
        this.addClassicScroll(btnRename, ry, "Переименовать", isDefault ? "Профиль «Основной» нельзя переименовать." : "Меняет имя активного профиля на введённое выше.", "Для переименования выберите свой профиль.");

        ry += 22;
        List<SettingsProfileManager.SettingsProfile> all = SettingsProfileManager.listProfiles();
        for (SettingsProfileManager.SettingsProfile p : all) {
            boolean isActive = p.name.equalsIgnoreCase(active.name);
            boolean canDelete = !SettingsProfileManager.DEFAULT_PROFILE_NAME.equalsIgnoreCase(p.name) && all.size() > 1;
            int delW = 19;
            int rowBtnW = canDelete ? (innerW - delW - 4) : innerW;
            String rowLabel = isActive ? (p.name + "  • Активен") : p.name;
            ModernButtonWidget btnProf = new ModernButtonWidget(innerX, viewY + ry, rowBtnW, 18, (class_2561)class_2561.method_43470(rowLabel), b -> {
                if (!isActive && SettingsProfileManager.switchProfile(p.name)) {
                    this.refreshAfterProfileChange();
                    this.triggerFeedback("Профиль: " + p.name, p.accentColor);
                    this.buildTabWidgets();
                }
            });
            btnProf.setAlignLeft(true).setAccentDotColor(p.accentColor).setPrimary(isActive);
            this.addClassicScroll(btnProf, ry, "Профиль: " + p.name, SettingsProfileManager.buildProfileSummary(p), isActive ? "Текущий активный профиль." : "Нажмите для переключения.");

            if (canDelete) {
                ModernButtonWidget btnDel = new ModernButtonWidget(innerX + rowBtnW + 4, viewY + ry, delW, 18, (class_2561)class_2561.method_43470("×"), b -> {
                    if (SettingsProfileManager.deleteProfile(p.name)) {
                        this.refreshAfterProfileChange();
                        this.triggerFeedback("Профиль «" + p.name + "» удалён", 0xF43F5E);
                        this.buildTabWidgets();
                    }
                });
                btnDel.setDestructiveStyle(true);
                this.addClassicScroll(btnDel, ry, "Удалить", "Удаляет профиль «" + p.name + "».", "Действие нельзя отменить.");
            }
            ry += 21;
        }
        return ry;
    }

    private int buildClassicTab5(int ry, int viewY, int innerX, int innerW) {
        int colW = (innerW - 4) / 2;
        int col2X = innerX + colW + 4;
        int col2W = innerW - colW - 4;

        ModernButtonWidget btnFav = new ModernButtonWidget(innerX, viewY + ry, colW, 19, (class_2561)class_2561.method_43470("Избранное"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new FavoritesScreen(this));
            }
        });
        btnFav.setSidebarIconId(11);
        this.addClassicScroll(btnFav, ry, "Избранное", "Каталог сохранённых любимых треков.", "Открыть список избранного.");

        ModernButtonWidget btnKeys = new ModernButtonWidget(col2X, viewY + ry, col2W, 19, (class_2561)class_2561.method_43470("Горячие клавиши"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new KeybindSetupScreen(this));
            }
        });
        btnKeys.setSidebarIconId(12);
        this.addClassicScroll(btnKeys, ry, "Горячие клавиши", "Экран настройки кнопок управления музыкой.", "Удобное переключение треков в игре.");

        ry += 22;
        ModernButtonWidget btnDiag = new ModernButtonWidget(innerX, viewY + ry, colW, 19, (class_2561)class_2561.method_43470("Диагностика"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new SystemDiagnosticsScreen(this, new KeybindSetupScreen(this)));
            }
        });
        btnDiag.setSidebarIconId(13);
        this.addClassicScroll(btnDiag, ry, "Диагностика", "Проверит плеер, Whisper и источники текстов.", "Поможет быстро найти причину проблемы.");

        ModernButtonWidget btnTwitch = new ModernButtonWidget(col2X, viewY + ry, col2W, 19, (class_2561)class_2561.method_43470("Twitch"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new TwitchSettingsScreen(this));
            }
        });
        if (HudConfig.INSTANCE.twitchEnabled) {
            btnTwitch.setCustomBgColor(0xDD9146FF);
        }
        this.addClassicScroll(btnTwitch, ry, "Twitch интеграция", "Канал Twitch, награды баллов и алерты на экране.", "Настройка интеграции для стримеров.");

        ry += 22;
        ModernButtonWidget btnDa = new ModernButtonWidget(innerX, viewY + ry, colW, 19, (class_2561)class_2561.method_43470("DonationAlerts"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new DonationAlertsSettingsScreen(this));
            }
        });
        if (HudConfig.INSTANCE.daEnabled) {
            btnDa.setCustomBgColor(0xDDFA7218);
        }
        this.addClassicScroll(btnDa, ry, "DonationAlerts", "Подключение DonationAlerts и алерты донатов в HUD.", "Вывод сообщений и суммы донатов на экран.");

        ModernButtonWidget btnAuthor = new ModernButtonWidget(col2X, viewY + ry, col2W, 19, (class_2561)class_2561.method_43470("О моде и авторе"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new NiaAuthorScreen(this));
            }
        });
        this.addClassicScroll(btnAuthor, ry, "О моде и авторе", "Информация о версии 2.8.1 и авторе Music Subtitles.", "Показывает ссылки и описание проекта.");

        ry += 22;
        ModernButtonWidget btnSplashToggle = new ModernButtonWidget(innerX, viewY + ry, colW, 19, (class_2561)class_2561.method_43470("Заставка: " + (HudConfig.INSTANCE.showIntroSplash ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.showIntroSplash = !HudConfig.INSTANCE.showIntroSplash;
            HudConfig.save();
            this.triggerFeedback("Заставка при запуске: " + (HudConfig.INSTANCE.showIntroSplash ? "§aВКЛ" : "§cВЫКЛ"), HudConfig.INSTANCE.showIntroSplash ? 0x10B981 : 0xF43F5E);
            this.buildTabWidgets();
        });
        this.addClassicScroll(btnSplashToggle, ry, "Заставка при запуске", "Показывать красивую заставку при запуске игры.", "Выключите для мгновенного входа в меню.");

        ModernButtonWidget btnWatchIntro = new ModernButtonWidget(col2X, viewY + ry, col2W, 19, (class_2561)class_2561.method_43470("Смотреть интро"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new IntroScreen(this));
            }
        });
        this.addClassicScroll(btnWatchIntro, ry, "Смотреть интро", "Запускает стартовую анимацию и обучение прямо сейчас.", "Позволяет пересмотреть заставку в любой момент.");

        ry += 22;
        ModernButtonWidget btnSwitchNew = new ModernButtonWidget(innerX, viewY + ry, colW, 19, (class_2561)class_2561.method_43470("§bНовый интерфейс"), b -> {
            this.toggleSettingsUiStyle();
        });
        btnSwitchNew.setCustomBgColor(0xDD1A2D42);
        this.addClassicScroll(btnSwitchNew, ry, "Новый интерфейс", "Переключает панель на современный вид с карточками и боковым меню.", "Можно переключать в любой момент.");

        ModernButtonWidget btnResetAll = new ModernButtonWidget(col2X, viewY + ry, col2W, 19, (class_2561)class_2561.method_43470("Сбросить HUD"), b -> {
            this.hudPositionDirty = false;
            HudConfig.INSTANCE.resetToDefault();
            this.refreshHudPreviewCoords();
            this.initColorWheels();
            HudConfig.save();
            this.buildTabWidgets();
            this.triggerFeedback("Настройки HUD сброшены", 0x38BDF8);
        });
        btnResetAll.setDestructiveStyle(true);
        this.addClassicScroll(btnResetAll, ry, "Сброс HUD", "Возвращает стиль, цвета и позицию HUD к стандартным.", "Осторожно: сбрасывает внешний вид HUD.");
        return ry + 21;
    }

    private void addCleanFixed(class_339 w, int x, int y, int width, int height, String title, String desc, String rec) {
        this.cleanFixedWidgets.add(w);
        this.method_37063(w);
        if (title != null) {
            this.registerHelp(x, y, width, height, title, desc, rec);
        }
    }

    private void addCleanScroll(class_339 w, int relY, String title, String desc, String rec) {
        this.cleanScrollWidgets.add(new CleanScrollWidget(w, relY, w.field_22763));
        this.method_37063(w);
        if (title != null) {
            this.cleanScrollHelpEntries.add(new CleanScrollHelpEntry(w.method_46426(), relY, w.method_25368(), w.method_25364(), title, desc, rec));
        }
    }

    private void openStyleDropdown(int x, int y, int w) {
        List<DropdownItem> items = new ArrayList<DropdownItem>();
        for (String[] opt : HUD_STYLE_OPTIONS) {
            items.add(new DropdownItem(opt[0], opt[1], opt[2]));
        }
        this.openDropdown("HUD_STYLE", x, y, Math.max(w, 148), items, () -> {
            String cur = HudConfig.INSTANCE.hudStyle;
            return cur != null ? cur : "MINIMAL_DARK";
        }, chosenKey -> {
            HudConfig.INSTANCE.hudStyle = chosenKey;
            this.hudPositionDirty = false;
            this.refreshHudPreviewCoords();
            HudConfig.save();
            this.screenShake = 0.5f;
            this.triggerFeedback(this.isCleanUi() ? ("Стиль HUD: " + this.getHudStyleName()) : ("§b✦ Стиль HUD: §f" + this.getHudStyleName()), 0x38BDF8);
            this.buildTabWidgets();
        });
        this.buildTabWidgets();
    }

    private void openBgDropdown(int x, int y, int w) {
        this.refreshBackgroundList();
        List<DropdownItem> items = new ArrayList<DropdownItem>();
        items.add(new DropdownItem("", "Сплошной", "Цвет"));
        for (String file : this.availablePngBackgrounds) {
            items.add(new DropdownItem(file, file, "Файл"));
        }
        this.openDropdown("BG_FILE", x, y, Math.max(w, 130), items, () -> HudConfig.INSTANCE.customBackgroundFile, chosenKey -> {
            HudConfig.INSTANCE.customBackgroundFile = chosenKey;
            HudConfig.save();
            CustomBackgroundManager.INSTANCE.reload();
            String name = chosenKey.isEmpty() ? "Сплошной" : chosenKey;
            this.screenShake = 0.5f;
            this.triggerFeedback(this.isCleanUi() ? ("Фон HUD: " + name) : ("§b✦ Фон HUD: §e" + name), 58879);
            this.buildTabWidgets();
        });
        this.buildTabWidgets();
    }

    private void openSubModeDropdown(int x, int y, int w) {
        List<DropdownItem> items = new ArrayList<DropdownItem>();
        for (String[] opt : MODE_OPTIONS) {
            items.add(new DropdownItem(opt[0], opt[1], opt[2]));
        }
        this.openDropdown("SUB_MODE", x, y, w, items, () -> {
            if (!HudConfig.INSTANCE.subtitlesEnabled) {
                return "OFF";
            }
            return HudConfig.INSTANCE.subtitlesMode;
        }, chosenKey -> {
            if ("OFF".equalsIgnoreCase(chosenKey)) {
                HudConfig.INSTANCE.subtitlesEnabled = false;
            } else {
                HudConfig.INSTANCE.subtitlesEnabled = true;
                HudConfig.INSTANCE.subtitlesMode = chosenKey;
            }
            HudConfig.save();
            this.screenShake = 0.5f;
            this.triggerFeedback(this.isCleanUi() ? ("Режим: " + ModernButtonWidget.stripSectionCodes(this.getSubtitlesModeName())) : ("§b✦ Режим: §f" + this.getSubtitlesModeName()), 58879);
            this.buildTabWidgets();
        });
        this.buildTabWidgets();
    }

    private void openAnimDropdown(int x, int y, int w) {
        List<DropdownItem> items = new ArrayList<DropdownItem>();
        for (String[] opt : ANIMATION_OPTIONS) {
            items.add(new DropdownItem(opt[0], opt[1], opt[2]));
        }
        this.openDropdown("ANIMATION", x, y, w, items, () -> {
            String cur = HudConfig.INSTANCE.subtitlesAnimation;
            return cur != null ? cur : "KARAOKE_BOUNCE";
        }, chosenKey -> {
            HudConfig.INSTANCE.subtitlesAnimation = chosenKey;
            HudConfig.save();
            this.screenShake = 0.5f;
            this.triggerFeedback(this.isCleanUi() ? ("Эффект: " + this.getAnimationName()) : ("§b✦ Анимация: §f" + this.getAnimationName()), 58879);
            this.buildTabWidgets();
        });
        this.buildTabWidgets();
    }

    private void openTrailDropdown(int x, int y, int w) {
        List<DropdownItem> items = new ArrayList<DropdownItem>();
        for (String[] opt : TRAIL_OPTIONS) {
            items.add(new DropdownItem(opt[0], opt[1], opt[2]));
        }
        this.openDropdown("TRAIL", x, y, Math.max(w, 96), items, () -> String.valueOf(HudConfig.INSTANCE.sprintWordsTrailLength), chosenKey -> {
            try {
                HudConfig.INSTANCE.sprintWordsTrailLength = Integer.parseInt(chosenKey);
            } catch (Exception ignored) {
            }
            HudConfig.save();
            this.screenShake = 0.5f;
            this.triggerFeedback(this.isCleanUi() ? ("Шлейф: " + HudConfig.INSTANCE.sprintWordsTrailLength + " сл.") : ("§e✦ Длина шлейфа: §f" + HudConfig.INSTANCE.sprintWordsTrailLength + " сл."), 58879);
            this.buildTabWidgets();
        });
        this.buildTabWidgets();
    }

    private void openProfileDropdown(int x, int y, int w) {
        List<DropdownItem> items = new ArrayList<DropdownItem>();
        for (SettingsProfileManager.SettingsProfile p : SettingsProfileManager.listProfiles()) {
            items.add(new DropdownItem(p.name, p.name, SettingsProfileManager.buildProfileSummary(p)));
        }
        this.openDropdown("PROFILE", x, y, Math.max(w, 156), items, () -> SettingsProfileManager.getActiveProfile().name, chosenKey -> {
            if (SettingsProfileManager.switchProfile(chosenKey)) {
                this.refreshAfterProfileChange();
                this.triggerFeedback("Профиль: " + chosenKey, SettingsProfileManager.getActiveProfile().accentColor);
                this.buildTabWidgets();
            }
        });
        this.buildTabWidgets();
    }

    private boolean isInCleanWindow(int mx, int my) {
        return mx >= this.panelX && mx <= this.panelX + this.panelWidth && my >= this.panelY && my <= this.panelY + this.panelHeight;
    }

    private boolean isInCleanViewport(int mx, int my) {
        int viewX = this.panelX + this.cleanSidebarW + 1;
        int viewY = this.panelY + this.cleanHeaderH + 1;
        int viewW = this.panelWidth - this.cleanSidebarW - 2;
        int viewH = this.panelHeight - this.cleanHeaderH - this.cleanFooterH - 2;
        return mx >= viewX && mx <= viewX + viewW && my >= viewY && my <= viewY + viewH;
    }

    private void buildCleanWidgets() {
        this.method_37067();
        this.helpEntries.clear();
        this.cleanFixedWidgets.clear();
        this.cleanScrollWidgets.clear();
        this.cleanCards.clear();
        this.cleanScrollHelpEntries.clear();
        this.cleanWheelRelY = -1;
        this.cleanColorPreviewRelY = -1;
        this.cleanSessionCardRelY = -1;
        this.cleanBadgePreviewRelY = -1;
        this.cleanActiveProfileBannerRelY = -1;
        this.cleanProfileNameField = null;

        SettingsProfileManager.SettingsProfile actProf = SettingsProfileManager.getActiveProfile();
        boolean isProfOpen = "PROFILE".equals(this.activeDropdownId);
        int navX = this.panelX + 5;
        int navW = this.cleanSidebarW - 10;
        int profY = this.panelY + 30;
        ModernButtonWidget btnProfQuick = new ModernButtonWidget(navX, profY, navW, 18, (class_2561)class_2561.method_43470(actProf.name + (isProfOpen ? " \u25b2" : " \u25bc")), b -> {
            this.openProfileDropdown(b.method_46426(), b.method_46427(), b.method_25368());
        });
        btnProfQuick.setFlatStyle(true).setAlignLeft(true).setAccentDotColor(actProf.accentColor);
        this.addCleanFixed(btnProfQuick, navX, profY, navW, 18, "Профиль", SettingsProfileManager.buildProfileSummary(actProf), null);

        String[] navLabels = new String[]{"Виджет HUD", "Субтитры", "Палитра", "Плеер и звук", "Профили", "Инструменты"};
        int navStartY = this.panelY + 55;
        int navH = this.panelHeight >= 230 ? 18 : 16;
        int navStep = this.panelHeight >= 230 ? 20 : 17;
        for (int i = 0; i < navLabels.length; ++i) {
            final int tabIdx = i;
            int navY = navStartY + i * navStep;
            ModernButtonWidget navBtn = new ModernButtonWidget(navX, navY, navW, navH, (class_2561)class_2561.method_43470(navLabels[i]), b -> {
                if (this.currentTab != tabIdx) {
                    this.closeDropdown();
                    this.currentTab = tabIdx;
                    this.cleanScrollY = 0.0f;
                    this.cleanScrollTargetY = 0.0f;
                    this.cleanTabSwitchTime = System.currentTimeMillis();
                    if (tabIdx == 2 && this.paletteColorWheel != null) {
                        this.paletteColorWheel.setColorFromRgb(this.getCurrentTargetColor());
                    }
                    this.buildCleanWidgets();
                }
            });
            navBtn.setFlatStyle(true).setAlignLeft(true).setSidebarIconId(i).setPrimary(this.currentTab == i);
            this.addCleanFixed(navBtn, navX, navY, navW, navH, null, null, null);
        }

        int switchY = this.panelY + this.panelHeight - 22;
        ModernButtonWidget btnClassic = new ModernButtonWidget(navX, switchY, navW, 17, (class_2561)class_2561.method_43470("Классика UI"), b -> {
            this.toggleSettingsUiStyle();
        });
        btnClassic.setFlatStyle(true);
        this.addCleanFixed(btnClassic, navX, switchY, navW, 17, "Классика", "Переключит на старую панель", null);

        int hBtnY = this.panelY + 5;
        int closeX = this.panelX + this.panelWidth - 24;
        ModernButtonWidget closeBtn = new ModernButtonWidget(closeX, hBtnY, 18, 16, (class_2561)class_2561.method_43470("×"), b -> {
            this.method_25419();
        });
        closeBtn.setFlatStyle(true);
        this.addCleanFixed(closeBtn, closeX, hBtnY, 18, 16, null, null, null);

        int masterW = 46;
        int masterX = closeX - masterW - 4;
        ModernButtonWidget masterBtn = new ModernButtonWidget(masterX, hBtnY, masterW, 16, (class_2561)class_2561.method_43470(HudConfig.INSTANCE.enabled ? "§a● ВКЛ" : "§c○ ВЫКЛ"), b -> {
            HudConfig.INSTANCE.enabled = !HudConfig.INSTANCE.enabled;
            HudConfig.save();
            b.method_25355((class_2561)class_2561.method_43470(HudConfig.INSTANCE.enabled ? "§a● ВКЛ" : "§c○ ВЫКЛ"));
            b.setCustomBgColor(HudConfig.INSTANCE.enabled ? 0xEE10B981 : 0xEEF43F5E);
            this.triggerFeedback(HudConfig.INSTANCE.enabled ? "§aМод включен" : "§cМод выключен", HudConfig.INSTANCE.enabled ? 58879 : 0xFF5F56);
        });
        masterBtn.setCustomBgColor(HudConfig.INSTANCE.enabled ? 0xEE10B981 : 0xEEF43F5E);
        this.addCleanFixed(masterBtn, masterX, hBtnY, masterW, 16, "Статус", "Полностью включает или скрывает мод", null);

        int viewX = this.panelX + this.cleanSidebarW + 1;
        int viewY = this.panelY + this.cleanHeaderH + 1;
        int viewW = this.panelWidth - this.cleanSidebarW - 2;
        int viewH = this.panelHeight - this.cleanHeaderH - this.cleanFooterH - 2;

        this.registerHelp(this.panelX, this.panelY, this.cleanSidebarW, this.cleanHeaderH, "Music Subtitles", "Music Subtitles v2.8.1, автор мода", null);

        int cardX = viewX + 7;
        int cardW = viewW - 14;
        int innerX = cardX + 6;
        int innerW = cardW - 12;
        int ry = 6;

        ry = switch (this.currentTab) {
            case 0 -> this.buildCleanTab0(ry, viewY, innerX, innerW);
            case 1 -> this.buildCleanTab1(ry, viewY, innerX, innerW);
            case 2 -> this.buildCleanTab2(ry, viewY, innerX, innerW);
            case 3 -> this.buildCleanTab3(ry, viewY, innerX, innerW);
            case 4 -> this.buildCleanTab4Profiles(ry, viewY, innerX, innerW);
            default -> this.buildCleanTab5(ry, viewY, innerX, innerW);
        };

        this.cleanContentHeight = ry + 4;
        this.cleanMaxScroll = Math.max(0, this.cleanContentHeight - viewH);
        this.cleanScrollTargetY = Math.max(0.0f, Math.min((float)this.cleanMaxScroll, this.cleanScrollTargetY));
        this.cleanScrollY = Math.max(0.0f, Math.min((float)this.cleanMaxScroll, this.cleanScrollY));
        this.syncCleanScrollPositions();
    }

    private int buildCleanTab0(int ry, int viewY, int innerX, int innerW) {
        int colW = (innerW - 5) / 2;
        int col2X = innerX + colW + 5;
        int col2W = innerW - colW - 5;

        int c0 = ry;
        int rY = c0 + 18;
        String styleArrow = (this.activeDropdownId != null && "HUD_STYLE".equals(this.activeDropdownId)) ? " \u25b2" : " \u25bc";
        ModernButtonWidget btnStyle = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Стиль: " + this.getHudStyleName() + styleArrow), b -> {
            this.openStyleDropdown(b.method_46426(), b.method_46427(), b.method_25368());
        });
        this.addCleanScroll(btnStyle, rY, null, null, null);

        boolean isLarge = "LARGE".equalsIgnoreCase(HudConfig.INSTANCE.hudSize);
        ModernButtonWidget btnSize = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Размер: " + (isLarge ? "Большой" : "Компакт")), b -> {
            HudConfig.INSTANCE.hudSize = "LARGE".equalsIgnoreCase(HudConfig.INSTANCE.hudSize) ? "COMPACT" : "LARGE";
            this.refreshHudPreviewCoords();
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnSize, rY, null, null, null);

        rY += 21;
        boolean isPopup = "POPUP".equalsIgnoreCase(HudConfig.INSTANCE.hudDisplayType);
        ModernButtonWidget btnPopup = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Показ: " + (isPopup ? "Всплыв." : "Всегда")), b -> {
            HudConfig.INSTANCE.hudDisplayType = "POPUP".equalsIgnoreCase(HudConfig.INSTANCE.hudDisplayType) ? "ALWAYS" : "POPUP";
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnPopup, rY, "Показ", "Всплывает только при смене трека", null);

        ModernButtonWidget btnMiniKaraoke = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Мини-текст: " + (HudConfig.INSTANCE.hudMiniKaraoke ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.hudMiniKaraoke = !HudConfig.INSTANCE.hudMiniKaraoke;
            HudConfig.save();
            this.triggerFeedback("Мини-текст: " + (HudConfig.INSTANCE.hudMiniKaraoke ? "§aВКЛ" : "§cВЫКЛ"), HudConfig.INSTANCE.hudMiniKaraoke ? 0x10B981 : 0xFF5F56);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnMiniKaraoke, rY, "Мини-текст", "Строка песни прямо в карточке HUD", null);

        rY += 21;
        int folderW = 20;
        int bgW = innerW - folderW - 4;
        String currentBgName = HudConfig.INSTANCE.customBackgroundFile.isEmpty() ? "Сплошной" : HudConfig.INSTANCE.customBackgroundFile;
        String bgArrow = (this.activeDropdownId != null && "BG_FILE".equals(this.activeDropdownId)) ? " \u25b2" : " \u25bc";
        ModernButtonWidget btnBg = new ModernButtonWidget(innerX, viewY + rY, bgW, 18, (class_2561)class_2561.method_43470("Фон: " + currentBgName + bgArrow), b -> {
            this.openBgDropdown(b.method_46426(), b.method_46427(), b.method_25368() + 24);
        });
        this.addCleanScroll(btnBg, rY, "Фон", "Цвет или своя картинка из папки", null);

        ModernButtonWidget btnFolder = new ModernButtonWidget(innerX + bgW + 4, viewY + rY, folderW, 18, (class_2561)class_2561.method_43470(""), b -> {
            CustomBackgroundManager.INSTANCE.openBackgroundsFolder();
            this.refreshBackgroundList();
            this.triggerFeedback("Папка фонов открыта", 0x38BDF8);
        });
        btnFolder.setSidebarIconId(10);
        this.addCleanScroll(btnFolder, rY, "Папка фонов", "Открывает папку backgrounds", null);

        rY += 18;
        int cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Внешний вид", ""));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        ModernButtonWidget btnEq = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Эквалайзер: " + (HudConfig.INSTANCE.showEqualizer ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.showEqualizer = !HudConfig.INSTANCE.showEqualizer;
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnEq, rY, null, null, null);

        ModernButtonWidget btnBeat = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Бит-пульс: " + (HudConfig.INSTANCE.beatBounce ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.beatBounce = !HudConfig.INSTANCE.beatBounce;
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnBeat, rY, "Бит-пульс", "Обложка пульсирует в такт музыке", null);

        rY += 21;
        ModernButtonWidget btnBar = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Прогресс: " + (HudConfig.INSTANCE.showProgressBar ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.showProgressBar = !HudConfig.INSTANCE.showProgressBar;
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnBar, rY, null, null, null);

        ModernButtonWidget btnAuto = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Отражение: " + (HudConfig.INSTANCE.autoAdaptLayout ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.autoAdaptLayout = !HudConfig.INSTANCE.autoAdaptLayout;
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnAuto, rY, "Отражение", "Зеркалит карточку у краёв экрана", null);

        rY += 18;
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Элементы карточки", ""));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        if (!HudConfig.INSTANCE.customBackgroundFile.isEmpty()) {
            ModernSliderWidget sCustomAlpha = new ModernSliderWidget(innerX, viewY + rY, innerW, 20, "Плотность фона: ", HudConfig.INSTANCE.customBackgroundAlpha, val -> String.format(Locale.ROOT, "%d%%", (int)(val * 100.0)), val -> {
                HudConfig.INSTANCE.customBackgroundAlpha = val.floatValue();
            }).setOnRelease(HudConfig::save);
            this.addCleanScroll(sCustomAlpha, rY, null, null, null);
            rY += 23;
        }
        ModernSliderWidget sAlpha = new ModernSliderWidget(innerX, viewY + rY, innerW, 20, "Прозрачность фона: ", HudConfig.INSTANCE.hudBackgroundAlpha, val -> String.format(Locale.ROOT, "%d%%", (int)(val * 100.0)), val -> {
            HudConfig.INSTANCE.hudBackgroundAlpha = val.floatValue();
        }).setOnRelease(HudConfig::save);
        this.addCleanScroll(sAlpha, rY, null, null, null);

        rY += 23;
        ModernSliderWidget sRad = new ModernSliderWidget(innerX, viewY + rY, innerW, 20, "Скругление углов: ", (double)HudConfig.INSTANCE.cornerRadius / 20.0, val -> String.format(Locale.ROOT, "%d px", (int)Math.round(val * 20.0)), val -> {
            HudConfig.INSTANCE.cornerRadius = (int)Math.round(val * 20.0);
        }).setOnRelease(HudConfig::save);
        this.addCleanScroll(sRad, rY, null, null, null);

        rY += 23;
        int resetW = 48;
        int scaleW = innerW - resetW - 5;
        double initialScaleNorm = ((double)HudConfig.INSTANCE.hudScale - 0.2) / 3.8;
        ModernSliderWidget sScale = new ModernSliderWidget(innerX, viewY + rY, scaleW, 20, "Масштаб HUD: ", initialScaleNorm, val -> String.format(Locale.ROOT, "%.2fx", 0.2 + val * 3.8), val -> {
            float newScale = (float)(0.2 + val * 3.8);
            HudConfig.INSTANCE.hudScale = (float)Math.round(newScale * 20.0f) / 20.0f;
            this.refreshHudPreviewCoords();
        }).setOnRelease(HudConfig::save);
        this.addCleanScroll(sScale, rY, null, null, null);

        ModernButtonWidget btnReset = new ModernButtonWidget(innerX + scaleW + 5, viewY + rY, resetW, 20, (class_2561)class_2561.method_43470("Сброс"), b -> {
            this.hudPositionDirty = false;
            HudConfig.INSTANCE.resetToDefault();
            this.refreshHudPreviewCoords();
            HudConfig.save();
            this.buildCleanWidgets();
            this.triggerFeedback("Настройки HUD сброшены", 0x38BDF8);
        });
        this.addCleanScroll(btnReset, rY, "Сброс", "Вернёт стандартный вид и позицию HUD", null);

        rY += 20;
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Размер и прозрачность", ""));
        return c0 + cardH + 6;
    }

    private int buildCleanTab1(int ry, int viewY, int innerX, int innerW) {
        int colW = (innerW - 5) / 2;
        int col2X = innerX + colW + 5;
        int col2W = innerW - colW - 5;

        int c0 = ry;
        int rY = c0 + 18;
        String modeArrow = (this.activeDropdownId != null && "SUB_MODE".equals(this.activeDropdownId)) ? " \u25b2" : " \u25bc";
        ModernButtonWidget btnMode = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Режим: " + this.getSubtitlesModeName() + modeArrow), b -> {
            this.openSubModeDropdown(b.method_46426(), b.method_46427(), b.method_25368());
        });
        this.addCleanScroll(btnMode, rY, null, null, null);

        String animArrow = (this.activeDropdownId != null && "ANIMATION".equals(this.activeDropdownId)) ? " \u25b2" : " \u25bc";
        ModernButtonWidget btnAnim = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Эффект: " + this.getAnimationName() + animArrow), b -> {
            this.openAnimDropdown(b.method_46426(), b.method_46427(), b.method_25368());
        });
        this.addCleanScroll(btnAnim, rY, null, null, null);

        rY += 21;
        ModernButtonWidget btnOneWord = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("По 1 слову: " + (HudConfig.INSTANCE.subtitlesOneWordMode ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesOneWordMode = !HudConfig.INSTANCE.subtitlesOneWordMode;
            HudConfig.save();
            this.triggerFeedback("По 1 слову: " + (HudConfig.INSTANCE.subtitlesOneWordMode ? "§aВКЛ" : "§cВЫКЛ"), 0x38BDF8);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnOneWord, rY, null, null, null);

        boolean is3DAny = "WORLD_3D".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesMode) || "WORLD_FOLLOW".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesMode) || "WORLD_BLOCK".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesMode) || "WORLD_SURFACE".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesMode);
        if (is3DAny) {
            ModernButtonWidget btnTest3D = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Тест 3D"), b -> {
                if (YandexMusicHudMod.INSTANCE != null && YandexMusicHudMod.INSTANCE.getLyricsManager() != null) {
                    YandexMusicHudMod.INSTANCE.getLyricsManager().spawnTestBubble();
                }
                this.triggerFeedback("Тест 3D запущен", 0x38BDF8);
            });
            this.addCleanScroll(btnTest3D, rY, "Тест 3D", "Появится фраза в мире на 15 секунд", null);
        } else {
            ModernButtonWidget btnReset2D = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("По центру 2D"), b -> {
                HudConfig.INSTANCE.sub2DPositionX = 0.5;
                HudConfig.INSTANCE.sub2DPositionY = 0.8462962962962963;
                HudConfig.save();
                this.triggerFeedback("2D-текст возвращён в центр", 0x38BDF8);
            });
            this.addCleanScroll(btnReset2D, rY, "Сброс 2D", "Вернёт 2D-текст в нижний центр", null);
        }

        rY += 21;
        ModernButtonWidget btnEditor = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Редактор текста"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new LyricEditorScreen(this));
            }
        });
        this.addCleanScroll(btnEditor, rY, null, null, null);

        ModernButtonWidget btnFont = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Выбор шрифта"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new FontSelectorScreen(this, HudConfig.INSTANCE.subtitlesFont, string -> {
                    HudConfig.INSTANCE.subtitlesFont = string;
                    HudConfig.save();
                    this.buildCleanWidgets();
                }));
            }
        });
        this.addCleanScroll(btnFont, rY, null, null, null);

        rY += 18;
        int cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Режим и стиль", ModernButtonWidget.stripSectionCodes(this.getSubtitlesModeName())));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        ModernButtonWidget btnBgText = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Фон текста: " + (HudConfig.INSTANCE.subtitlesBgEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesBgEnabled = !HudConfig.INSTANCE.subtitlesBgEnabled;
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnBgText, rY, null, null, null);

        ModernButtonWidget btnShadow = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Тень текста: " + (HudConfig.INSTANCE.subtitlesTextShadow ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesTextShadow = !HudConfig.INSTANCE.subtitlesTextShadow;
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnShadow, rY, null, null, null);

        rY += 21;
        ModernButtonWidget btnF1 = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("В F1: " + (HudConfig.INSTANCE.subtitlesVisibleInF1 ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesVisibleInF1 = !HudConfig.INSTANCE.subtitlesVisibleInF1;
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnF1, rY, "В F1", "Текст останется, даже если скрыть HUD", null);

        ModernButtonWidget btnOccl = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("За мобами: " + (HudConfig.INSTANCE.subtitlesSeeThrough ? "Сквозь" : "Скрывать")), b -> {
            HudConfig.INSTANCE.subtitlesSeeThrough = !HudConfig.INSTANCE.subtitlesSeeThrough;
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnOccl, rY, "За мобами", "Показ 3D-текста сквозь блоки и мобов", null);

        rY += 18;
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Отображение", ""));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        ModernButtonWidget btnEmpToggle = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Важные слова: " + (HudConfig.INSTANCE.subtitlesEmphasisEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesEmphasisEnabled = !HudConfig.INSTANCE.subtitlesEmphasisEnabled;
            HudConfig.save();
            this.triggerFeedback("Важные слова: " + (HudConfig.INSTANCE.subtitlesEmphasisEnabled ? "§aВКЛ" : "§cВЫКЛ"), HudConfig.INSTANCE.subtitlesEmphasisColor);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnEmpToggle, rY, "Важные слова", "Автовыделение хуков, припева и ударных слов", null);

        ModernButtonWidget btnDropToggle = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Дроп по звуку: " + (HudConfig.INSTANCE.subtitlesDropReactionEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.subtitlesDropReactionEnabled = !HudConfig.INSTANCE.subtitlesDropReactionEnabled;
            if (!HudConfig.INSTANCE.subtitlesDropReactionEnabled) {
                AudioDropDetector.INSTANCE.reset();
            }
            HudConfig.save();
            this.triggerFeedback("Дроп по звуку: " + (HudConfig.INSTANCE.subtitlesDropReactionEnabled ? "§aВКЛ" : "§cВЫКЛ"), HudConfig.INSTANCE.subtitlesDropColor);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnDropToggle, rY, "Дроп по звуку", "Реакция субтитров на резкий скачок баса и энергии", null);

        rY += 21;
        ModernButtonWidget btnEmpStyle = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Слова: " + this.getEmphasisStyleName()), b -> {
            this.cycleEmphasisStyle();
            this.triggerFeedback("Стиль слов: " + this.getEmphasisStyleName(), HudConfig.INSTANCE.subtitlesEmphasisColor);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnEmpStyle, rY, "Стиль слов", "Линия, жирный шрифт, свечение или увеличение", null);

        ModernButtonWidget btnDropStyle = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Дроп: " + this.getDropStyleName()), b -> {
            this.cycleDropStyle();
            this.triggerFeedback("Эффект дропа: " + this.getDropStyleName(), HudConfig.INSTANCE.subtitlesDropColor);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnDropStyle, rY, "Эффект дропа", "Удар и тряска, цветное свечение или глитч-дроп", null);

        rY += 21;
        int dropTestBtnW = 72;
        int dropSensW = innerW - dropTestBtnW - 5;
        double dropSensNorm = ((double)HudConfig.INSTANCE.subtitlesDropSensitivity - 0.10) / 0.90;
        ModernSliderWidget sDropSens = new ModernSliderWidget(innerX, viewY + rY, dropSensW, 20, "Чувств. дропа: ", Math.max(0.0, Math.min(1.0, dropSensNorm)), val -> String.format(Locale.ROOT, "%d%%", (int)Math.round((0.10 + val * 0.90) * 100.0)), val -> {
            HudConfig.INSTANCE.subtitlesDropSensitivity = (float)(0.10 + val * 0.90);
        }).setOnRelease(HudConfig::save);
        this.addCleanScroll(sDropSens, rY, "Чувствительность дропа", "Порог срабатывания по суббасу", null);

        ModernButtonWidget btnTestDrop = new ModernButtonWidget(innerX + dropSensW + 5, viewY + rY, dropTestBtnW, 20, (class_2561)class_2561.method_43470("Тест дропа"), b -> {
            AudioDropDetector.INSTANCE.triggerTestDrop(2400L);
            if (YandexMusicHudMod.INSTANCE != null && YandexMusicHudMod.INSTANCE.getLyricsManager() != null && YandexMusicHudMod.INSTANCE.getLyricsManager().getActiveBubbles().isEmpty()) {
                YandexMusicHudMod.INSTANCE.getLyricsManager().spawnTestBubble();
            }
            this.triggerFeedback("Тест дропа запущен", HudConfig.INSTANCE.subtitlesDropColor);
        });
        this.addCleanScroll(btnTestDrop, rY, "Тест дропа", "Имитирует бас-дроп на 2.4 секунды", null);

        rY += 20;
        cardH = (rY - c0) + 6;
        String empDropMeta = HudConfig.INSTANCE.subtitlesEmphasisEnabled && HudConfig.INSTANCE.subtitlesDropReactionEnabled
            ? "Слова + Дроп"
            : (HudConfig.INSTANCE.subtitlesEmphasisEnabled ? "Слова" : (HudConfig.INSTANCE.subtitlesDropReactionEnabled ? "Дроп" : "Выкл."));
        this.cleanCards.add(new CleanCard(c0, cardH, "Акценты и дроп", empDropMeta));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        boolean is3DWorld = "WORLD_3D".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesMode);
        if (is3DWorld) {
            String sprintLabel = !HudConfig.INSTANCE.sprintWordsEnabled ? "Откл." : (HudConfig.INSTANCE.sprintWordsChunkSize == 1 ? "1 сл." : "2 сл.");
            ModernButtonWidget btnSprint = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("При беге: " + sprintLabel), b -> {
                if (!HudConfig.INSTANCE.sprintWordsEnabled) {
                    HudConfig.INSTANCE.sprintWordsEnabled = true;
                    HudConfig.INSTANCE.sprintWordsChunkSize = 1;
                } else if (HudConfig.INSTANCE.sprintWordsChunkSize == 1) {
                    HudConfig.INSTANCE.sprintWordsChunkSize = 2;
                } else {
                    HudConfig.INSTANCE.sprintWordsEnabled = false;
                }
                HudConfig.save();
                this.buildCleanWidgets();
            });
            this.addCleanScroll(btnSprint, rY, "При беге", "Короткие фразы по 1-2 слова на бегу", null);

            String trailArrow = (this.activeDropdownId != null && "TRAIL".equals(this.activeDropdownId)) ? " \u25b2" : " \u25bc";
            ModernButtonWidget btnTrail = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Шлейф: " + HudConfig.INSTANCE.sprintWordsTrailLength + trailArrow), b -> {
                this.openTrailDropdown(b.method_46426(), b.method_46427(), b.method_25368());
            });
            this.addCleanScroll(btnTrail, rY, "Шлейф", "Сколько слов тянется следом (1-8)", null);
            rY += 21;
        }
        double subScaleNorm = ((double)HudConfig.INSTANCE.subtitlesScale - 0.5) / 2.5;
        ModernSliderWidget sSubScale = new ModernSliderWidget(innerX, viewY + rY, colW, 20, "Масштаб: ", Math.max(0.0, Math.min(1.0, subScaleNorm)), val -> String.format(Locale.ROOT, "%.1fx", 0.5 + val * 2.5), val -> {
            HudConfig.INSTANCE.subtitlesScale = (float)(0.5 + val * 2.5);
        }).setOnRelease(HudConfig::save);
        this.addCleanScroll(sSubScale, rY, null, null, null);

        double subDistNorm = ((double)HudConfig.INSTANCE.subtitlesDistance - 2.0) / 10.0;
        ModernSliderWidget sDist = new ModernSliderWidget(col2X, viewY + rY, col2W, 20, "Дальность: ", Math.max(0.0, Math.min(1.0, subDistNorm)), val -> String.format(Locale.ROOT, "%.1f бл.", 2.0 + val * 10.0), val -> {
            HudConfig.INSTANCE.subtitlesDistance = (float)(2.0 + val * 10.0);
        }).setOnRelease(HudConfig::save);
        this.addCleanScroll(sDist, rY, "Дальность", "Как далеко висит 3D-текст", null);

        if (is3DWorld) {
            rY += 23;
            double sprintDistNorm = ((double)HudConfig.INSTANCE.sprintWordsDistance - 1.5) / 10.5;
            ModernSliderWidget sSprintDist = new ModernSliderWidget(innerX, viewY + rY, colW, 20, "Дист. бега: ", Math.max(0.0, Math.min(1.0, sprintDistNorm)), val -> String.format(Locale.ROOT, "%.1f бл.", 1.5 + val * 10.5), val -> {
                HudConfig.INSTANCE.sprintWordsDistance = (float)(1.5 + val * 10.5);
            }).setOnRelease(HudConfig::save);
            this.addCleanScroll(sSprintDist, rY, null, null, null);

            double sprintHeightNorm = ((double)HudConfig.INSTANCE.sprintWordsHeight + 1.0) / 2.0;
            ModernSliderWidget sSprintHeight = new ModernSliderWidget(col2X, viewY + rY, col2W, 20, "Высота бега: ", Math.max(0.0, Math.min(1.0, sprintHeightNorm)), val -> String.format(Locale.ROOT, "%+.1f бл.", -1.0 + val * 2.0), val -> {
                HudConfig.INSTANCE.sprintWordsHeight = (float)(-1.0 + val * 2.0);
            }).setOnRelease(HudConfig::save);
            this.addCleanScroll(sSprintHeight, rY, null, null, null);
        }

        rY += 20;
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Размер и дистанция", ""));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        double initialOffsetNorm = ((double)HudConfig.INSTANCE.subtitlesOffsetMs + 4000.0) / 8000.0;
        int syncSliderW = innerW - 83;
        ModernSliderWidget sSync = new ModernSliderWidget(innerX, viewY + rY, syncSliderW, 20, "Сдвиг: ", Math.max(0.0, Math.min(1.0, initialOffsetNorm)), val -> String.format(Locale.ROOT, "%+.1f с", -4.0 + val * 8.0), val -> {
            HudConfig.INSTANCE.subtitlesOffsetMs = (int)Math.round((-4.0 + val * 8.0) * 1000.0);
        }).setOnRelease(HudConfig::save);
        this.addCleanScroll(sSync, rY, "Сдвиг", "Сдвиг для Bluetooth или задержки звука", null);

        ModernButtonWidget bM = new ModernButtonWidget(innerX + syncSliderW + 3, viewY + rY, 26, 20, (class_2561)class_2561.method_43470("-0.5"), b -> {
            HudConfig.INSTANCE.subtitlesOffsetMs = Math.max(-4000, HudConfig.INSTANCE.subtitlesOffsetMs - 500);
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(bM, rY, null, null, null);

        ModernButtonWidget bZ = new ModernButtonWidget(innerX + syncSliderW + 31, viewY + rY, 22, 20, (class_2561)class_2561.method_43470("0с"), b -> {
            HudConfig.INSTANCE.subtitlesOffsetMs = 0;
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(bZ, rY, null, null, null);

        ModernButtonWidget bP = new ModernButtonWidget(innerX + syncSliderW + 55, viewY + rY, 28, 20, (class_2561)class_2561.method_43470("+0.5"), b -> {
            HudConfig.INSTANCE.subtitlesOffsetMs = Math.min(4000, HudConfig.INSTANCE.subtitlesOffsetMs + 500);
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(bP, rY, null, null, null);

        rY += 23;
        ModernButtonWidget btnReloadLyrics = new ModernButtonWidget(innerX, viewY + rY, innerW, 18, (class_2561)class_2561.method_43470("Обновить текст трека"), b -> {
            if (YandexMusicHudMod.INSTANCE != null && YandexMusicHudMod.INSTANCE.getLyricsManager() != null) {
                YandexMusicHudMod.INSTANCE.getLyricsManager().reloadCurrentTrack();
            }
            this.triggerFeedback("Ищу текст заново...", 0x38BDF8);
        });
        btnReloadLyrics.setSidebarIconId(14);
        this.addCleanScroll(btnReloadLyrics, rY, null, null, null);

        rY += 18;
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Синхронизация", String.format(Locale.ROOT, "%+.1f с", (double)HudConfig.INSTANCE.subtitlesOffsetMs / 1000.0)));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        ModernButtonWidget btnLiveStt = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Речь STT: " + (HudConfig.INSTANCE.liveSubtitlesEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.liveSubtitlesEnabled = !HudConfig.INSTANCE.liveSubtitlesEnabled;
            HudConfig.save();
            if (YandexMusicHudMod.INSTANCE != null && YandexMusicHudMod.INSTANCE.getLyricsManager() != null) {
                YandexMusicHudMod.INSTANCE.getLyricsManager().onLiveSubtitlesToggled(HudConfig.INSTANCE.liveSubtitlesEnabled);
            }
            this.triggerFeedback("Речь STT: " + (HudConfig.INSTANCE.liveSubtitlesEnabled ? "§aВКЛ" : "§cВЫКЛ"), HudConfig.INSTANCE.liveSubtitlesEnabled ? 0x10B981 : 0xFF5F56);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnLiveStt, rY, "Речь STT", "Распознаёт речь, если нет текста", null);

        ModernButtonWidget btnLiveWord = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Live по словам: " + (HudConfig.INSTANCE.liveWordByWord ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.liveWordByWord = !HudConfig.INSTANCE.liveWordByWord;
            HudConfig.save();
            this.triggerFeedback(HudConfig.INSTANCE.liveWordByWord ? "Live по словам: ВКЛ" : "Live фразами", 0x38BDF8);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnLiveWord, rY, "Live по словам", "По одному слову, а не всей фразой", null);

        rY += 21;
        String curEngine = HudConfig.INSTANCE.liveSttEngine != null ? HudConfig.INSTANCE.liveSttEngine.toUpperCase(Locale.ROOT) : "AUTO";
        ModernButtonWidget btnLiveEngine = new ModernButtonWidget(innerX, viewY + rY, innerW, 18, (class_2561)class_2561.method_43470("Движок STT: " + ModernButtonWidget.stripSectionCodes(HudEditScreen.formatEngineLabel(curEngine).replace("ИИ:", "").trim())), b -> {
            String c = HudConfig.INSTANCE.liveSttEngine != null ? HudConfig.INSTANCE.liveSttEngine.toUpperCase(Locale.ROOT) : "AUTO";
            String next = "AUTO".equals(c) ? "WHISPER" : ("WHISPER".equals(c) ? "GOOGLE" : "AUTO");
            if ("GOOGLE".equals(next) && !com.example.yandexmusichud.lyrics.LiveAudioSubtitleGenerator.hasGoogleSpeechKey()) {
                next = "AUTO";
                this.triggerFeedback("Google STT: нужен API-ключ в конфиге", 0xF59E0B);
            } else {
                this.triggerFeedback("Движок STT: " + next, 0x38BDF8);
            }
            HudConfig.INSTANCE.liveSttEngine = next;
            HudConfig.save();
            if ("GOOGLE".equals(next) && YandexMusicHudMod.INSTANCE != null && YandexMusicHudMod.INSTANCE.getLyricsManager() != null) {
                YandexMusicHudMod.INSTANCE.getLyricsManager().onLiveSubtitlesToggled(HudConfig.INSTANCE.liveSubtitlesEnabled);
            }
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnLiveEngine, rY, "Движок STT", "Whisper офлайн, Google по API-ключу", null);

        rY += 18;
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Распознавание речи", HudConfig.INSTANCE.liveSubtitlesEnabled ? "Активно" : ""));
        return c0 + cardH + 6;
    }

    private int buildCleanTab2(int ry, int viewY, int innerX, int innerW) {
        String[] targetNames = new String[]{"Окно", "Фон HUD", "Полоса", "Текст", "Фон текста", "Караоке", "Важные слова", "Цвет дропа"};
        int c0 = ry;
        int rY = c0 + 18;
        int gap = 4;
        int c3W = (innerW - gap * 2) / 3;
        for (int i = 0; i < 6; ++i) {
            final int tIdx = i;
            int row = i / 3;
            int col = i % 3;
            int bx = innerX + col * (c3W + gap);
            int byRel = rY + row * 21;
            int bw = col == 2 ? (innerW - (c3W + gap) * 2) : c3W;
            ModernButtonWidget btnTarget = new ModernButtonWidget(bx, viewY + byRel, bw, 18, (class_2561)class_2561.method_43470(targetNames[i]), b -> {
                this.paletteTarget = tIdx;
                if (this.paletteColorWheel != null) {
                    this.paletteColorWheel.setColorFromRgb(this.getCurrentTargetColor());
                }
                this.buildCleanWidgets();
            });
            btnTarget.setPrimary(this.paletteTarget == tIdx);
            this.addCleanScroll(btnTarget, byRel, null, null, null);
        }
        int c2W = (innerW - gap) / 2;
        for (int i = 6; i < 8; ++i) {
            final int tIdx = i;
            int col = i - 6;
            int bx = innerX + col * (c2W + gap);
            int byRel = rY + 42;
            int bw = col == 1 ? (innerW - (c2W + gap)) : c2W;
            ModernButtonWidget btnTarget = new ModernButtonWidget(bx, viewY + byRel, bw, 18, (class_2561)class_2561.method_43470(targetNames[i]), b -> {
                this.paletteTarget = tIdx;
                if (this.paletteColorWheel != null) {
                    this.paletteColorWheel.setColorFromRgb(this.getCurrentTargetColor());
                }
                this.buildCleanWidgets();
            });
            btnTarget.setPrimary(this.paletteTarget == tIdx);
            this.addCleanScroll(btnTarget, byRel, null, null, null);
        }
        rY += 42 + 18;
        int cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Элемент", ""));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        int wheelSize = Math.min(76, Math.max(64, innerW / 3));
        this.cleanWheelRelY = rY + 2;
        this.paletteColorWheel = new ColorWheelWidget(innerX + 2, viewY + this.cleanWheelRelY, wheelSize, this.getCurrentTargetColor(), rgb -> {
            this.setCurrentTargetColor((int)rgb);
        });

        int rightX = innerX + wheelSize + 10;
        int rightW = innerW - wheelSize - 10;
        this.cleanColorPreviewRelY = rY;
        this.cleanColorPreviewX = rightX;
        this.cleanColorPreviewW = rightW;

        int sliderRelY = rY + 24;
        double curBr = this.paletteColorWheel != null ? (double)this.paletteColorWheel.getBrightness() : 1.0;
        ModernSliderWidget sliderBr = new ModernSliderWidget(rightX, viewY + sliderRelY, rightW, 20, "Яркость: ", curBr, val -> Math.round(val * 100.0) + "%", val -> {
            if (this.paletteColorWheel != null) {
                this.paletteColorWheel.setBrightness(val.floatValue());
                this.setCurrentTargetColor(this.paletteColorWheel.getRgb());
            }
        });
        sliderBr.setOnRelease(HudConfig::save);
        this.addCleanScroll(sliderBr, sliderRelY, null, null, null);

        int swatchRelY = rY + 47;
        int[] presetRgbs = new int[]{0x38BDF8, 0x10B981, 0xA855F7, 0xF59E0B, 0xF43F5E, 0xF8FAFC};
        String[] presetNames = new String[]{"Неон", "Изумруд", "Аметист", "Золото", "Рубин", "Белый"};
        int presetGap = 3;
        int presetW = Math.max(14, (rightW - presetGap * 5) / 6);
        int curTargetRgb = this.getCurrentTargetColor() & 0xFFFFFF;
        for (int pi = 0; pi < presetRgbs.length; ++pi) {
            final int presetRgb = presetRgbs[pi];
            final String presetName = presetNames[pi];
            boolean isCurPreset = curTargetRgb == presetRgb;
            String swatchMark = isCurPreset ? (presetRgb == 0xF8FAFC || presetRgb == 0xF59E0B ? "§0✓" : "§f✓") : "";
            int px = rightX + pi * (presetW + presetGap);
            int pw = pi == 5 ? Math.max(14, rightX + rightW - px) : presetW;
            ModernButtonWidget btnPreset = new ModernButtonWidget(px, viewY + swatchRelY, pw, 16, (class_2561)class_2561.method_43470(swatchMark), b -> {
                this.setCurrentTargetColor(presetRgb);
                if (this.paletteColorWheel != null) {
                    this.paletteColorWheel.setColorFromRgb(presetRgb);
                }
                HudConfig.save();
                String hexStr = Integer.toHexString(0x1000000 | (presetRgb & 0xFFFFFF)).substring(1).toUpperCase(java.util.Locale.ROOT);
                this.triggerFeedback("Пресет «" + presetName + "»: #" + hexStr, presetRgb);
                this.buildCleanWidgets();
            });
            btnPreset.setSwatchStyle(true).setCustomBgColor(0xFF000000 | presetRgb);
            this.addCleanScroll(btnPreset, swatchRelY, "Пресет", presetName, null);
        }

        int resetRelY = rY + 66;
        ModernButtonWidget btnResetCol = new ModernButtonWidget(rightX, viewY + resetRelY, rightW, 18, (class_2561)class_2561.method_43470("Сбросить цвет"), b -> {
            switch (this.paletteTarget) {
                case 0 -> HudConfig.INSTANCE.configBackgroundColor = 0x0A0D14;
                case 1 -> HudConfig.INSTANCE.hudBackgroundColor = 0x0A0D14;
                case 2 -> HudConfig.INSTANCE.progressBarColor = -13312;
                case 3 -> HudConfig.INSTANCE.subtitlesColor = -1;
                case 4 -> HudConfig.INSTANCE.subtitlesBgColor = 0x11111E;
                case 5 -> HudConfig.INSTANCE.subtitlesActiveColor = -10496;
                case 6 -> HudConfig.INSTANCE.subtitlesEmphasisColor = 0xF5BC00;
                case 7 -> HudConfig.INSTANCE.subtitlesDropColor = 0xFF2E63;
            }
            if (this.paletteColorWheel != null) {
                this.paletteColorWheel.setColorFromRgb(this.getCurrentTargetColor());
            }
            HudConfig.save();
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnResetCol, resetRelY, null, null, null);

        int contentBottom = Math.max(this.cleanWheelRelY + wheelSize, resetRelY + 18);
        cardH = (contentBottom - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Цвет и яркость", String.format(Locale.ROOT, "#%06X", this.getCurrentTargetColor() & 0xFFFFFF)));
        return c0 + cardH + 6;
    }

    private int buildCleanTab3(int ry, int viewY, int innerX, int innerW) {
        int colW = (innerW - 5) / 2;
        int col2X = innerX + colW + 5;
        int col2W = innerW - colW - 5;

        int c0 = ry;
        int rY = c0 + 18;
        this.cleanSessionCardRelY = rY;
        int shareW = 54;
        ModernButtonWidget btnShare = new ModernButtonWidget(innerX + innerW - shareW, viewY + rY + 8, shareW, 18, (class_2561)class_2561.method_43470("В чат"), b -> {
            boolean sent = SessionStatsManager.INSTANCE.shareStatsToChat();
            if (sent) {
                this.triggerFeedback("Статистика в чате", 0x10B981);
            } else {
                this.triggerFeedback("Работает только в мире", 0xF43F5E);
            }
        });
        btnShare.setPrimary(true);
        this.addCleanScroll(btnShare, rY + 8, "В чат", "Напишет статистику сессии в чат", null);
        rY += 34;
        int cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Статистика сессии", HudEditScreen.formatTrackCount(SessionStatsManager.INSTANCE.getTotalTracksPlayed())));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        ModernButtonWidget btnDucking = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Приглушение: " + (HudConfig.INSTANCE.smartDuckingEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.smartDuckingEnabled = !HudConfig.INSTANCE.smartDuckingEnabled;
            HudConfig.save();
            this.triggerFeedback("Приглушение музыки: " + (HudConfig.INSTANCE.smartDuckingEnabled ? "§aВКЛ" : "§cВЫКЛ"), 0x38BDF8);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnDucking, rY, "Приглушение", "Тише музыка, когда говорят в Voice Chat", null);

        ModernButtonWidget btnAudioAnalysis = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Анализ звука: " + (HudConfig.INSTANCE.audioAnalysisEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.audioAnalysisEnabled = !HudConfig.INSTANCE.audioAnalysisEnabled;
            HudConfig.save();
            this.triggerFeedback("Анализ звука: " + (HudConfig.INSTANCE.audioAnalysisEnabled ? "§aВКЛ" : "§cВЫКЛ"), 0x38BDF8);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnAudioAnalysis, rY, "Анализ звука", "Подгоняет тайминги по звуку системы", null);

        rY += 21;
        ModernButtonWidget btnPulseSync = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("PulseSync: " + (HudConfig.INSTANCE.pulseSyncIntegration ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.pulseSyncIntegration = !HudConfig.INSTANCE.pulseSyncIntegration;
            HudConfig.save();
            this.triggerFeedback("PulseSync интеграция: " + (HudConfig.INSTANCE.pulseSyncIntegration ? "§aВКЛ" : "§cВЫКЛ"), 0x38BDF8);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnPulseSync, rY, "PulseSync", "Тайминги напрямую из Яндекс Музыки", null);

        ModernButtonWidget btnSafeMode = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Стрим-поток: " + (HudConfig.INSTANCE.safeMode ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.safeMode = !HudConfig.INSTANCE.safeMode;
            HudConfig.save();
            this.triggerFeedback("Стрим-поток: " + (HudConfig.INSTANCE.safeMode ? "§aВКЛ" : "§cВЫКЛ"), 0x38BDF8);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnSafeMode, rY, "Стрим-поток", "Подгружать треки друзьям в комнате", null);

        rY += 18;
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Звук и синхронизация", ""));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        this.cleanBadgePreviewRelY = rY;
        this.cleanBadgePreviewRelX = innerX;
        this.cleanBadgePreviewW = innerW;
        rY += 29;

        ModernButtonWidget btnNametagBadge = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Над головой: " + (HudConfig.INSTANCE.playerNametagBadge ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            boolean next = !HudConfig.INSTANCE.playerNametagBadge;
            HudConfig.INSTANCE.playerNametagBadge = next;
            HudConfig.INSTANCE.showOwnNametagBadge = next;
            HudConfig.save();
            this.triggerFeedback("Бейдж над головой: " + (next ? "§aВКЛ" : "§cВЫКЛ"), 0x38BDF8);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnNametagBadge, rY, null, null, null);

        ModernButtonWidget btnTabBadge = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("В табе: " + (HudConfig.INSTANCE.tabBadgeEnabled ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.tabBadgeEnabled = !HudConfig.INSTANCE.tabBadgeEnabled;
            HudConfig.save();
            this.triggerFeedback("Значок в табе: " + (HudConfig.INSTANCE.tabBadgeEnabled ? "§aВКЛ" : "§cВЫКЛ"), 0x38BDF8);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnTabBadge, rY, "В табе", "Значок мода у ника в Tab", null);

        rY += 18;
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Бейджи игрока", ""));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        ModernButtonWidget btnLocalMusic = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Локальный плеер"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new LocalMusicScreen(this));
            }
        });
        this.addCleanScroll(btnLocalMusic, rY, "Локальный плеер", "Свои треки .mp3 и .wav без браузера", null);

        ModernButtonWidget btnYmSettings = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Яндекс Музыка API"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new YandexMusicSettingsScreen(this));
            }
        });
        this.addCleanScroll(btnYmSettings, rY, "Яндекс Музыка", "Токен Яндекс Музыки для текстов", null);

        rY += 21;
        boolean inRoom = PlayerBadgeManager.INSTANCE.isInRoom();
        String roomText = inRoom ? ("Комната: " + PlayerBadgeManager.INSTANCE.getCurrentRoom()) : "Слушать вместе";
        ModernButtonWidget btnSyncRoom = new ModernButtonWidget(innerX, viewY + rY, innerW, 18, (class_2561)class_2561.method_43470(roomText), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new MusicSyncScreen(this));
            }
        });
        if (inRoom) {
            btnSyncRoom.setCustomBgColor(0xDD9333EA);
        }
        this.addCleanScroll(btnSyncRoom, rY, "Комната", "Общая комната для музыки с друзьями", null);

        rY += 18;
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Плеер и сервисы", ""));
        return c0 + cardH + 6;
    }

    private void refreshAfterProfileChange() {
        this.hudPositionDirty = false;
        this.refreshHudPreviewCoords();
        if (this.paletteColorWheel != null) {
            this.paletteColorWheel.setColorFromRgb(this.getCurrentTargetColor());
        }
    }

    private int buildCleanTab4Profiles(int ry, int viewY, int innerX, int innerW) {
        int colW = (innerW - 5) / 2;
        int col2X = innerX + colW + 5;
        int col2W = innerW - colW - 5;

        SettingsProfileManager.SettingsProfile active = SettingsProfileManager.getActiveProfile();
        boolean isDefault = SettingsProfileManager.DEFAULT_PROFILE_NAME.equalsIgnoreCase(active.name);

        int c0 = ry;
        int rY = c0 + 18;
        this.cleanActiveProfileBannerRelY = rY;
        this.cleanActiveProfileBannerX = innerX;
        this.cleanActiveProfileBannerW = innerW;
        rY += 29;

        ModernButtonWidget btnSaveProf = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Сохранить"), b -> {
            SettingsProfileManager.syncActiveProfileFromConfig();
            this.triggerFeedback("Сохранено в «" + active.name + "»", active.accentColor);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnSaveProf, rY, "Сохранить", "Перезапишет «" + active.name + "»", null);

        ModernButtonWidget btnDupProf = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Дублировать"), b -> {
            SettingsProfileManager.SettingsProfile dup = SettingsProfileManager.duplicateProfile(active.name);
            this.refreshAfterProfileChange();
            this.triggerFeedback("Создана копия: " + dup.name, dup.accentColor);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnDupProf, rY, null, null, null);

        rY += 21;
        ModernButtonWidget btnExport = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Копировать код"), b -> {
            String code = SettingsProfileManager.exportProfileCode(active.name);
            try {
                class_310 mc = class_310.method_1551();
                if (mc != null && mc.method_22683() != null) {
                    GLFW.glfwSetClipboardString(mc.method_22683().method_4490(), code);
                }
                if (mc != null && mc.field_1774 != null) {
                    mc.field_1774.method_1455(code);
                }
            } catch (Throwable ignored) {
            }
            this.triggerFeedback("Код профиля скопирован", active.accentColor);
        });
        this.addCleanScroll(btnExport, rY, "Экспорт", "Код MSPROF1 без токенов и ключей", null);

        ModernButtonWidget btnImport = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Импорт из буфера"), b -> {
            String clip = "";
            try {
                class_310 mc = class_310.method_1551();
                if (mc != null && mc.method_22683() != null) {
                    String rawClip = GLFW.glfwGetClipboardString(mc.method_22683().method_4490());
                    if (rawClip != null) {
                        clip = rawClip;
                    }
                }
            } catch (Throwable ignored) {
            }
            SettingsProfileManager.SettingsProfile imp = SettingsProfileManager.importProfileCode(clip, this.cleanProfileNameDraft);
            if (imp != null) {
                this.cleanProfileNameDraft = "";
                this.refreshAfterProfileChange();
                this.triggerFeedback("Импортирован: " + imp.name, imp.accentColor);
                this.buildCleanWidgets();
            } else {
                this.triggerFeedback("В буфере нет кода профиля", 0xF43F5E);
            }
        });
        this.addCleanScroll(btnImport, rY, "Импорт", "Создаст профиль из кода в буфере", null);

        rY += 18;
        int cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Активный профиль", isDefault ? "Базовый" : "Свой"));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        ModernTextFieldWidget nameField = new ModernTextFieldWidget(this.field_22793, innerX, viewY + rY, innerW, 18, (class_2561)class_2561.method_43470("Имя профиля"));
        nameField.setPlaceholder("Название профиля...");
        nameField.method_1880(24);
        nameField.method_1852(this.cleanProfileNameDraft);
        nameField.method_1863(s -> {
            this.cleanProfileNameDraft = s;
        });
        this.cleanProfileNameField = nameField;
        this.addCleanScroll(nameField, rY, null, null, null);

        rY += 21;
        ModernButtonWidget btnCreate = new ModernButtonWidget(innerX, viewY + rY, colW, 18, (class_2561)class_2561.method_43470("Создать"), b -> {
            SettingsProfileManager.SettingsProfile created = SettingsProfileManager.createProfile(this.cleanProfileNameDraft);
            this.cleanProfileNameDraft = "";
            this.triggerFeedback("Создан профиль: " + created.name, created.accentColor);
            this.buildCleanWidgets();
        });
        btnCreate.setPrimary(true);
        this.addCleanScroll(btnCreate, rY, null, null, null);

        ModernButtonWidget btnRename = new ModernButtonWidget(col2X, viewY + rY, col2W, 18, (class_2561)class_2561.method_43470("Переименовать"), b -> {
            if (SettingsProfileManager.renameProfile(active.name, this.cleanProfileNameDraft)) {
                String renamed = SettingsProfileManager.getActiveProfile().name;
                this.cleanProfileNameDraft = "";
                this.triggerFeedback("Переименован в: " + renamed, active.accentColor);
                this.buildCleanWidgets();
            } else {
                this.triggerFeedback("Введите уникальное имя", 0xF59E0B);
            }
        });
        btnRename.field_22763 = !isDefault;
        this.addCleanScroll(btnRename, rY, isDefault ? "Переименовать" : null, isDefault ? "«Основной» нельзя переименовать" : null, null);

        rY += 18;
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Имя профиля", ""));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        List<SettingsProfileManager.SettingsProfile> all = SettingsProfileManager.listProfiles();
        for (SettingsProfileManager.SettingsProfile p : all) {
            boolean isActive = p.name.equalsIgnoreCase(active.name);
            boolean canDelete = !SettingsProfileManager.DEFAULT_PROFILE_NAME.equalsIgnoreCase(p.name) && all.size() > 1;
            int delW = 19;
            int rowBtnW = canDelete ? (innerW - delW - 4) : innerW;
            String rowLabel = isActive ? (p.name + "  • Активен") : p.name;
            ModernButtonWidget btnProf = new ModernButtonWidget(innerX, viewY + rY, rowBtnW, 19, (class_2561)class_2561.method_43470(rowLabel), b -> {
                if (!isActive && SettingsProfileManager.switchProfile(p.name)) {
                    this.refreshAfterProfileChange();
                    this.triggerFeedback("Профиль: " + p.name, p.accentColor);
                    this.buildCleanWidgets();
                }
            });
            btnProf.setAlignLeft(true).setAccentDotColor(p.accentColor).setPrimary(isActive);
            this.addCleanScroll(btnProf, rY, "Профиль", SettingsProfileManager.buildProfileSummary(p), null);

            if (canDelete) {
                ModernButtonWidget btnDel = new ModernButtonWidget(innerX + rowBtnW + 4, viewY + rY, delW, 19, (class_2561)class_2561.method_43470("×"), b -> {
                    if (SettingsProfileManager.deleteProfile(p.name)) {
                        this.refreshAfterProfileChange();
                        this.triggerFeedback("Профиль «" + p.name + "» удалён", 0xF43F5E);
                        this.buildCleanWidgets();
                    }
                });
                btnDel.setDestructiveStyle(true);
                this.addCleanScroll(btnDel, rY, "Удалить", "Удалить «" + p.name + "»", null);
            }
            rY += 22;
        }
        if (!all.isEmpty()) {
            rY -= 3;
        }
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Все профили", all.size() + " шт."));
        return c0 + cardH + 6;
    }

    private int buildCleanTab5(int ry, int viewY, int innerX, int innerW) {
        int colW = (innerW - 5) / 2;
        int col2X = innerX + colW + 5;
        int col2W = innerW - colW - 5;

        int c0 = ry;
        int rY = c0 + 18;
        ModernButtonWidget btnFav = new ModernButtonWidget(innerX, viewY + rY, colW, 20, (class_2561)class_2561.method_43470("Избранное"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new FavoritesScreen(this));
            }
        });
        btnFav.setSidebarIconId(11);
        this.addCleanScroll(btnFav, rY, null, null, null);

        ModernButtonWidget btnKeys = new ModernButtonWidget(col2X, viewY + rY, col2W, 20, (class_2561)class_2561.method_43470("Горячие клавиши"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new KeybindSetupScreen(this));
            }
        });
        btnKeys.setSidebarIconId(12);
        this.addCleanScroll(btnKeys, rY, null, null, null);

        rY += 23;
        ModernButtonWidget btnDiag = new ModernButtonWidget(innerX, viewY + rY, colW, 20, (class_2561)class_2561.method_43470("Диагностика"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new SystemDiagnosticsScreen(this, new KeybindSetupScreen(this)));
            }
        });
        btnDiag.setSidebarIconId(13);
        this.addCleanScroll(btnDiag, rY, "Диагностика", "Проверит плеер, Whisper и поиск текста", null);

        ModernButtonWidget btnTwitch = new ModernButtonWidget(col2X, viewY + rY, col2W, 20, (class_2561)class_2561.method_43470("Twitch"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new TwitchSettingsScreen(this));
            }
        });
        if (HudConfig.INSTANCE.twitchEnabled) {
            btnTwitch.setCustomBgColor(0xDD9146FF);
        }
        this.addCleanScroll(btnTwitch, rY, "Twitch", "Канал Twitch и алерты на экране", null);

        rY += 23;
        ModernButtonWidget btnDa = new ModernButtonWidget(innerX, viewY + rY, colW, 20, (class_2561)class_2561.method_43470("DonationAlerts"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new DonationAlertsSettingsScreen(this));
            }
        });
        if (HudConfig.INSTANCE.daEnabled) {
            btnDa.setCustomBgColor(0xDDFA7218);
        }
        this.addCleanScroll(btnDa, rY, "DonationAlerts", "Алерты донатов в HUD", null);

        ModernButtonWidget btnAuthor = new ModernButtonWidget(col2X, viewY + rY, col2W, 20, (class_2561)class_2561.method_43470("О моде и авторе"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new NiaAuthorScreen(this));
            }
        });
        this.addCleanScroll(btnAuthor, rY, null, null, null);

        rY += 20;
        int cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Разделы и интеграции", ""));
        ry = c0 + cardH + 6;

        c0 = ry;
        rY = c0 + 18;
        ModernButtonWidget btnSplashToggle = new ModernButtonWidget(innerX, viewY + rY, colW, 19, (class_2561)class_2561.method_43470("Заставка: " + (HudConfig.INSTANCE.showIntroSplash ? "§aВКЛ" : "§cВЫКЛ")), b -> {
            HudConfig.INSTANCE.showIntroSplash = !HudConfig.INSTANCE.showIntroSplash;
            HudConfig.save();
            this.triggerFeedback("Заставка при запуске: " + (HudConfig.INSTANCE.showIntroSplash ? "§aВКЛ" : "§cВЫКЛ"), HudConfig.INSTANCE.showIntroSplash ? 0x10B981 : 0xF43F5E);
            this.buildCleanWidgets();
        });
        this.addCleanScroll(btnSplashToggle, rY, "Заставка при запуске", "Показывать красивую заставку при запуске игры", null);

        ModernButtonWidget btnWatchIntro = new ModernButtonWidget(col2X, viewY + rY, col2W, 19, (class_2561)class_2561.method_43470("Смотреть интро"), b -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new IntroScreen(this));
            }
        });
        this.addCleanScroll(btnWatchIntro, rY, "Смотреть интро", "Запускает стартовую анимацию прямо сейчас", null);

        rY += 22;
        ModernButtonWidget btnSwitchClassic = new ModernButtonWidget(innerX, viewY + rY, colW, 19, (class_2561)class_2561.method_43470("Классический UI"), b -> {
            this.toggleSettingsUiStyle();
        });
        this.addCleanScroll(btnSwitchClassic, rY, null, null, null);

        ModernButtonWidget btnResetAll = new ModernButtonWidget(col2X, viewY + rY, col2W, 19, (class_2561)class_2561.method_43470("Сбросить HUD"), b -> {
            this.hudPositionDirty = false;
            HudConfig.INSTANCE.resetToDefault();
            this.refreshHudPreviewCoords();
            HudConfig.save();
            this.buildCleanWidgets();
            this.triggerFeedback("Настройки HUD сброшены", 0x38BDF8);
        });
        btnResetAll.setDestructiveStyle(true);
        this.addCleanScroll(btnResetAll, rY, "Сброс HUD", "Вернёт стандартный вид и позицию HUD", null);

        rY += 19;
        cardH = (rY - c0) + 6;
        this.cleanCards.add(new CleanCard(c0, cardH, "Запуск и окно", ""));
        return c0 + cardH + 6;
    }

    private void syncCleanScrollPositions() {
        int viewY = this.panelY + this.cleanHeaderH + 1;
        int viewH = this.panelHeight - this.cleanHeaderH - this.cleanFooterH - 2;
        int scrollInt = Math.round(this.cleanScrollY);
        for (CleanScrollWidget entry : this.cleanScrollWidgets) {
            class_339 w = entry.widget();
            int wy = viewY + entry.relY() - scrollInt;
            w.method_46419(wy);
            boolean visible = wy + w.method_25364() > viewY && wy < viewY + viewH;
            w.field_22764 = visible;
            w.field_22763 = visible && entry.baseActive();
        }
        if (this.currentTab == 2 && this.cleanWheelRelY >= 0 && this.paletteColorWheel != null && !this.paletteColorWheel.isDragging()) {
            int desiredWheelY = viewY + this.cleanWheelRelY - scrollInt;
            if (desiredWheelY != this.paletteColorWheel.y) {
                this.paletteColorWheel = new ColorWheelWidget(this.paletteColorWheel.x, desiredWheelY, this.paletteColorWheel.size, this.getCurrentTargetColor(), rgb -> {
                    this.setCurrentTargetColor((int)rgb);
                });
            }
        }
    }

    private void openDropdown(String id, int btnX, int btnY, int btnW, List<DropdownItem> items, Supplier<String> selectedSupplier, Consumer<String> onSelect) {
        if (id != null && id.equals(this.activeDropdownId)) {
            this.closeDropdown();
            return;
        }
        this.activeDropdownId = id;
        this.activeDropdownX = btnX;
        this.activeDropdownBtnY = btnY;
        boolean hasPreviewBadge = "HUD_STYLE".equals(id) || "SUB_MODE".equals(id) || "ANIMATION".equals(id);
        this.activeDropdownW = hasPreviewBadge ? Math.max(btnW, 174) : btnW;
        this.activeDropdownItems = new ArrayList<DropdownItem>(items);
        this.activeDropdownSelectedKey = selectedSupplier;
        this.activeDropdownCallback = onSelect;
        this.activeDropdownScroll = 0;
        int count = this.activeDropdownItems.size();
        int rowH = this.isCleanUi() ? 16 : 18;
        int maxVis = Math.min(count, Math.max(4, Math.min(8, (this.field_22790 - 40) / rowH)));
        this.activeDropdownMaxVisible = maxVis;
        int btnH = this.isCleanUi() ? 18 : 19;
        int dropH = maxVis * rowH + 6;
        this.activeDropdownH = dropH;
        if (btnY + btnH + dropH > this.field_22790 - 8) {
            this.activeDropdownY = Math.max(6, btnY - dropH - 2);
        } else {
            this.activeDropdownY = btnY + btnH + 2;
        }
        this.activeDropdownX = Math.max(4, Math.min(this.activeDropdownX, this.field_22789 - this.activeDropdownW - 6));
        this.playSound(class_3417.field_14709, 1.2f, 0.8f);
    }

    private void closeDropdown() {
        this.activeDropdownId = null;
        this.activeDropdownItems.clear();
        this.activeDropdownCallback = null;
        this.activeDropdownSelectedKey = null;
        this.activeDropdownScroll = 0;
    }

    private String getHudStyleName() {
        String s = HudConfig.INSTANCE.hudStyle;
        if (s == null) {
            return "Тёмный мин.";
        }
        return switch (s.toUpperCase(java.util.Locale.ROOT)) {
            case "GLASS_AMBIENT" -> "Стекло";
            case "VINYL_DECK" -> "Винил-дека";
            case "DYNAMIC_ISLAND" -> "Остров";
            default -> "Тёмный мин.";
        };
    }

    private String getAnimationName() {
        String a = HudConfig.INSTANCE.subtitlesAnimation;
        if (a == null) {
            return "Караоке";
        }
        return switch (a.toUpperCase(java.util.Locale.ROOT)) {
            case "KARAOKE_LINE" -> "Караоке стр.";
            case "WAVE_FLOAT" -> "Волна";
            case "ELASTIC_POP" -> "Пружина";
            case "PULSE_GLOW" -> "Пульс";
            case "SLIDE_FADE" -> "Слайд";
            case "CLASSIC" -> "Классика";
            case "MISIDE_FALL", "MISIDE" -> "MiSide";
            case "EXPLOSION" -> "Взрыв";
            case "KARAOKE_SHAKE" -> "Тряска + Глитч";
            case "BLUR_FOCUS" -> "Размытие";
            default -> "Караоке";
        };
    }

    private String getEmphasisStyleName() {
        String s = HudConfig.INSTANCE.subtitlesEmphasisStyle;
        if (s == null) {
            return "Линия + жирный";
        }
        return switch (s.toUpperCase(Locale.ROOT)) {
            case "UNDERLINE" -> "Подчёркивание";
            case "BOLD_GLOW" -> "Жирный + свет";
            case "SCALE_POP" -> "Крупнее";
            default -> "Линия + жирный";
        };
    }

    private void cycleEmphasisStyle() {
        String s = HudConfig.INSTANCE.subtitlesEmphasisStyle;
        if (s == null) {
            s = "UNDERLINE_BOLD";
        }
        HudConfig.INSTANCE.subtitlesEmphasisStyle = switch (s.toUpperCase(Locale.ROOT)) {
            case "UNDERLINE_BOLD" -> "UNDERLINE";
            case "UNDERLINE" -> "BOLD_GLOW";
            case "BOLD_GLOW" -> "SCALE_POP";
            default -> "UNDERLINE_BOLD";
        };
        HudConfig.save();
    }

    private String getDropStyleName() {
        String s = HudConfig.INSTANCE.subtitlesDropStyle;
        if (s == null) {
            return "Удар + тряска";
        }
        return switch (s.toUpperCase(Locale.ROOT)) {
            case "COLOR_GLOW" -> "Цвет + линия";
            case "GLITCH_IMPACT" -> "Глитч-дроп";
            default -> "Удар + тряска";
        };
    }

    private void cycleDropStyle() {
        String s = HudConfig.INSTANCE.subtitlesDropStyle;
        if (s == null) {
            s = "PULSE_SHAKE";
        }
        HudConfig.INSTANCE.subtitlesDropStyle = switch (s.toUpperCase(Locale.ROOT)) {
            case "PULSE_SHAKE" -> "COLOR_GLOW";
            case "COLOR_GLOW" -> "GLITCH_IMPACT";
            default -> "PULSE_SHAKE";
        };
        HudConfig.save();
    }

    private void cycleAnimationMode() {
        String a = HudConfig.INSTANCE.subtitlesAnimation;
        if (a == null) {
            a = "KARAOKE_BOUNCE";
        }
        HudConfig.INSTANCE.subtitlesAnimation = switch (a.toUpperCase(java.util.Locale.ROOT)) {
            case "KARAOKE_BOUNCE" -> "KARAOKE_LINE";
            case "KARAOKE_LINE" -> "WAVE_FLOAT";
            case "WAVE_FLOAT" -> "ELASTIC_POP";
            case "ELASTIC_POP" -> "PULSE_GLOW";
            case "PULSE_GLOW" -> "SLIDE_FADE";
            case "SLIDE_FADE" -> "CLASSIC";
            case "CLASSIC" -> "MISIDE_FALL";
            case "MISIDE_FALL", "MISIDE" -> "EXPLOSION";
            case "EXPLOSION" -> "KARAOKE_SHAKE";
            case "KARAOKE_SHAKE" -> "BLUR_FOCUS";
            case "BLUR_FOCUS" -> "KARAOKE_BOUNCE";
            default -> "KARAOKE_BOUNCE";
        };
        HudConfig.save();
    }

    private String getSubtitlesModeName() {
        if (!HudConfig.INSTANCE.subtitlesEnabled) {
            return "§cВЫКЛ";
        }
        return switch (HudConfig.INSTANCE.subtitlesMode) {
            case "WORLD_3D" -> "3D в мире";
            case "WORLD_FOLLOW" -> "За игроком";
            case "WORLD_BLOCK", "WORLD_SURFACE" -> "На блоке";
            case "HUD_BOTTOM" -> "2D экран";
            case "KARAOKE" -> "Караоке 2 стр.";
            case "SCREEN_RANDOM" -> "2D разброс";
            case "CHAT" -> "В чате";
            default -> "3D в мире";
        };
    }

    private void cycleSubtitlesMode() {
        if (!HudConfig.INSTANCE.subtitlesEnabled) {
            HudConfig.INSTANCE.subtitlesEnabled = true;
            HudConfig.INSTANCE.subtitlesMode = "WORLD_3D";
        } else {
            switch (HudConfig.INSTANCE.subtitlesMode) {
                case "WORLD_3D" -> HudConfig.INSTANCE.subtitlesMode = "WORLD_FOLLOW";
                case "WORLD_FOLLOW" -> HudConfig.INSTANCE.subtitlesMode = "WORLD_BLOCK";
                case "WORLD_BLOCK", "WORLD_SURFACE" -> HudConfig.INSTANCE.subtitlesMode = "HUD_BOTTOM";
                case "HUD_BOTTOM" -> HudConfig.INSTANCE.subtitlesMode = "KARAOKE";
                case "KARAOKE" -> HudConfig.INSTANCE.subtitlesMode = "SCREEN_RANDOM";
                case "SCREEN_RANDOM" -> HudConfig.INSTANCE.subtitlesMode = "CHAT";
                case "CHAT" -> {
                    HudConfig.INSTANCE.subtitlesEnabled = false;
                    HudConfig.INSTANCE.subtitlesMode = "WORLD_3D";
                }
                default -> HudConfig.INSTANCE.subtitlesMode = "WORLD_3D";
            }
        }
    }

    private static boolean is2DSubtitleMode() {
        String m = HudConfig.INSTANCE.subtitlesMode;
        return HudConfig.INSTANCE.subtitlesEnabled
            && !"WORLD_3D".equalsIgnoreCase(m)
            && !"WORLD_FOLLOW".equalsIgnoreCase(m)
            && !"WORLD_BLOCK".equalsIgnoreCase(m)
            && !"WORLD_SURFACE".equalsIgnoreCase(m)
            && !"3D_HEAD".equalsIgnoreCase(m)
            && !"CHAT".equalsIgnoreCase(m)
            && !"OFF".equalsIgnoreCase(m);
    }

    private void cyclePngBackground() {
        this.refreshBackgroundList();
        if (this.availablePngBackgrounds.isEmpty()) {
            HudConfig.INSTANCE.customBackgroundFile = "";
            return;
        }
        int curIdx = -1;
        for (int i = 0; i < this.availablePngBackgrounds.size(); ++i) {
            if (!this.availablePngBackgrounds.get(i).equalsIgnoreCase(HudConfig.INSTANCE.customBackgroundFile)) continue;
            curIdx = i;
            break;
        }
        HudConfig.INSTANCE.customBackgroundFile = curIdx == -1 ? this.availablePngBackgrounds.get(0) : (curIdx + 1 < this.availablePngBackgrounds.size() ? this.availablePngBackgrounds.get(curIdx + 1) : "");
        CustomBackgroundManager.INSTANCE.reload();
    }

    private List<String> wrapText(String text, int maxWidth) {
        ArrayList<String> result = new ArrayList<String>();
        if (text == null || text.isBlank()) {
            return result;
        }
        String[] words = text.split(" ");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            if (current.isEmpty()) {
                current.append(word);
                continue;
            }
            if (this.field_22793.method_1727(String.valueOf(current) + " " + word) <= maxWidth) {
                current.append(" ").append(word);
                continue;
            }
            result.add(current.toString());
            current = new StringBuilder(word);
        }
        if (!current.isEmpty()) {
            result.add(current.toString());
        }
        return result;
    }

    private void spawnCursorSparkle(int mx, int my) {
        Random r = new Random();
        float angle = (float)((double)r.nextFloat() * Math.PI * 2.0);
        float spd = 0.4f + r.nextFloat() * 1.5f;
        float vx = (float)Math.cos(angle) * spd;
        float vy = (float)Math.sin(angle) * spd - 0.2f;
        String sym = switch (r.nextInt(5)) {
            case 0 -> "✦";
            case 1 -> "·";
            case 2 -> "✧";
            case 3 -> "♪";
            default -> "♥";
        };
        int col = switch (r.nextInt(5)) {
            case 0 -> -16718337;
            case 1 -> -10496;
            case 2 -> -49023;
            case 3 -> -2080517;
            default -> -1;
        };
        this.cursorSparkles.add(new CursorSparkle(mx, my, vx, vy, col, sym, 16 + r.nextInt(12)));
    }

    private void renderCleanUi(class_332 context, int mouseX, int mouseY, float delta, TrackState ts, boolean isPlaying, long nowMs, float dtSec) {
        class_310 mc = class_310.method_1551();
        if (this.draggingConfig) {
            long handle = mc.method_22683().method_4490();
            int mouseState = GLFW.glfwGetMouseButton(handle, 0);
            if (mouseState != 1) {
                this.draggingConfig = false;
            } else {
                int newX = mouseX - this.dragConfigOffsetX;
                int newY = mouseY - this.dragConfigOffsetY;
                newX = Math.max(0, Math.min(newX, this.field_22789 - this.panelWidth));
                newY = Math.max(0, Math.min(newY, this.field_22790 - this.panelHeight));
                if (newX != this.panelX || newY != this.panelY) {
                    this.panelX = newX;
                    this.panelY = newY;
                    this.buildCleanWidgets();
                }
            }
        }
        if (this.dragging) {
            long handle = mc.method_22683().method_4490();
            int mouseState = GLFW.glfwGetMouseButton(handle, 0);
            if (mouseState != 1) {
                this.dragging = false;
                HudConfig.INSTANCE.setFromAbsolute(this.hudX, this.hudY, this.field_22789, this.field_22790, this.hudWidth, this.hudHeight);
                this.hudPositionDirty = false;
                HudConfig.save();
            } else {
                this.hudPositionDirty = true;
                this.hudX = mouseX - this.dragOffsetX;
                this.hudY = mouseY - this.dragOffsetY;
                this.hudX = Math.max(0, Math.min(this.hudX, this.field_22789 - this.hudWidth));
                this.hudY = Math.max(0, Math.min(this.hudY, this.field_22790 - this.hudHeight));
                int snapThreshold = 15;
                if (this.hudX < snapThreshold) {
                    this.hudX = 0;
                }
                if (this.field_22789 - (this.hudX + this.hudWidth) < snapThreshold) {
                    this.hudX = this.field_22789 - this.hudWidth;
                }
                if (this.hudY < snapThreshold) {
                    this.hudY = 0;
                }
                if (this.field_22790 - (this.hudY + this.hudHeight) < snapThreshold) {
                    this.hudY = this.field_22790 - this.hudHeight;
                }
            }
        }
        boolean is2DBottom = HudEditScreen.is2DSubtitleMode();
        if (this.dragging2DSub && is2DBottom) {
            long handle = mc.method_22683().method_4490();
            int mouseState = GLFW.glfwGetMouseButton(handle, 0);
            if (mouseState != 1) {
                this.dragging2DSub = false;
                HudConfig.save();
            } else {
                int newCenterX = mouseX - this.dragSubOffsetX;
                int newCenterY = mouseY - this.dragSubOffsetY;
                if (Math.abs(newCenterX - this.field_22789 / 2) < 16) {
                    newCenterX = this.field_22789 / 2;
                }
                HudConfig.INSTANCE.sub2DPositionX = class_3532.method_15350((double)newCenterX / (double)this.field_22789, 0.05, 0.95);
                HudConfig.INSTANCE.sub2DPositionY = class_3532.method_15350((double)newCenterY / (double)this.field_22790, 0.05, 0.95);
            }
        }
        if (this.dragging2DSub && is2DBottom) {
            this.renderLiveSubtitlePreview(context, mouseX, mouseY);
            return;
        }

        context.method_25294(0, 0, this.field_22789, this.field_22790, 0x5205080F);

        boolean inWindow = this.isInCleanWindow(mouseX, mouseY);
        int bgPreviewMouseX = inWindow ? -1000 : mouseX;
        int bgPreviewMouseY = inWindow ? -1000 : mouseY;
        if (!this.dragging) {
            this.renderLiveHudPreview(context, bgPreviewMouseX, bgPreviewMouseY);
        }
        if (is2DBottom) {
            this.renderLiveSubtitlePreview(context, bgPreviewMouseX, bgPreviewMouseY);
        }

        this.cleanScrollTargetY = Math.max(0.0f, Math.min((float)this.cleanMaxScroll, this.cleanScrollTargetY));
        this.cleanScrollY += (this.cleanScrollTargetY - this.cleanScrollY) * Math.min(1.0f, dtSec * 18.0f);
        if (Math.abs(this.cleanScrollTargetY - this.cleanScrollY) < 0.25f) {
            this.cleanScrollY = this.cleanScrollTargetY;
        }
        this.syncCleanScrollPositions();

        float openProg = Math.min(1.0f, (float)(nowMs - this.screenOpenTimestamp) / 120.0f);
        float openEase = 1.0f - (1.0f - openProg) * (1.0f - openProg) * (1.0f - openProg);
        float openScale = 0.98f + 0.02f * openEase;
        int px = this.panelX;
        int py = this.panelY;
        int pw = this.panelWidth;
        int ph = this.panelHeight;
        int sbW = this.cleanSidebarW;
        int hdrH = this.cleanHeaderH;
        int ftrH = this.cleanFooterH;
        int viewX = px + sbW + 1;
        int viewY = py + hdrH + 1;
        int viewW = pw - sbW - 2;
        int viewH = ph - hdrH - ftrH - 2;

        context.method_51448().pushMatrix();
        if (openProg < 1.0f) {
            float midX = (float)px + (float)pw * 0.5f;
            float midY = (float)py + (float)ph * 0.5f;
            context.method_51448().translate(midX, midY);
            context.method_51448().scale(openScale, openScale);
            context.method_51448().translate(-midX, -midY);
        }

        MusicHudRenderer.renderRoundedRect(context, px - 2, py + 2, pw + 4, ph + 4, 10, 0x55000000);
        int customBgRgb = HudConfig.INSTANCE.configBackgroundColor & 0xFFFFFF;
        int bodyBg = customBgRgb == 0x0A0D14 ? 0xF40D1118 : (0xF4000000 | customBgRgb);
        MusicHudRenderer.renderRoundedRect(context, px, py, pw, ph, 8, bodyBg);
        MusicHudRenderer.renderRoundedRect(context, px + 1, py + 1, sbW - 1, ph - 2, 7, 0xF6090C12);
        context.method_25294(px + sbW - 4, py + 1, px + sbW, py + ph - 1, 0xF6090C12);

        context.method_25294(px + sbW, py + 1, px + sbW + 1, py + ph - 1, 0x2894A3B8);
        context.method_25294(viewX, py + hdrH, px + pw - 1, py + hdrH + 1, 0x2894A3B8);
        context.method_25294(viewX, py + ph - ftrH - 1, px + pw - 1, py + ph - ftrH, 0x2894A3B8);
        MusicHudRenderer.renderRoundedBorder(context, px, py, pw, ph, 8, 0x44334155, 0x331E293B);
        context.method_25294(px + 10, py + 1, px + pw - 10, py + 2, 0x10FFFFFF);

        boolean brandHover = !this.dragging && !this.dragging2DSub && !this.draggingConfig
            && this.activeDropdownId == null
            && mouseX >= px && mouseX < px + sbW && mouseY >= py && mouseY < py + hdrH;
        if (brandHover) {
            MusicHudRenderer.renderRoundedRect(context, px + 4, py + 3, sbW - 8, hdrH - 5, 5, 0x261E293B);
        }
        int iconX = px + 6;
        int iconY = py + 5;
        MusicHudRenderer.renderRoundedRect(context, iconX, iconY, 16, 16, 4, 0xCC141B29);
        MusicHudRenderer.renderRoundedBorder(context, iconX, iconY, 16, 16, 4, 0x3838BDF8, 0x2238BDF8);
        try {
            context.method_25291(class_10799.field_56883, MOD_ICON, iconX + 2, iconY + 2, 0.0f, 0.0f, 12, 12, 12, 12, 0xFFFFFFFF);
        } catch (Throwable ignored) {
            MusicHudRenderer.renderRoundedRect(context, iconX + 2, iconY + 2, 12, 12, 2, 0xFF38BDF8);
            context.method_51433(this.field_22793, "♪", iconX + 5, iconY + 4, -1, false);
        }
        context.method_51433(this.field_22793, CLEAN_BRAND_LINE1, px + 26, py + 5, brandHover ? 0xFFFFFFFF : 0xFFF8FAFC, false);
        context.method_51433(this.field_22793, CLEAN_BRAND_LINE2, px + 26, py + 14, brandHover ? 0xFF38BDF8 : 0xFFCBD5E1, false);
        context.method_25294(px + 7, py + 51, px + sbW - 7, py + 52, 0x2094A3B8);

        context.method_51433(this.field_22793, this.getTabHeaderTitle(), viewX + 10, py + 9, 0xFFF8FAFC, false);

        int navStartY = py + 55;
        int navH = ph >= 230 ? 18 : 16;
        int navStep = ph >= 230 ? 20 : 17;
        float targetNavY = (float)(navStartY + Math.max(0, Math.min(5, this.currentTab)) * navStep);
        if (this.cleanNavIndicatorY < 0.0f || Math.abs(this.cleanNavIndicatorY - targetNavY) > 160.0f) {
            this.cleanNavIndicatorY = targetNavY;
        } else {
            this.cleanNavIndicatorY += (targetNavY - this.cleanNavIndicatorY) * Math.min(1.0f, dtSec * 20.0f);
        }
        MusicHudRenderer.renderRoundedRect(context, px + 5, Math.round(this.cleanNavIndicatorY), sbW - 10, navH, 5, 0x1838BDF8);

        int effFixedMouseX = this.activeDropdownId != null ? -1 : mouseX;
        int effFixedMouseY = this.activeDropdownId != null ? -1 : mouseY;
        for (class_339 w : this.cleanFixedWidgets) {
            w.method_25394(context, effFixedMouseX, effFixedMouseY, delta);
        }

        if (ph >= 225) {
            int dotCol = isPlaying ? 0xFF10B981 : 0xFF475569;
            MusicHudRenderer.renderRoundedRect(context, px + 8, py + ph - 33, 4, 4, 2, dotCol);
            String npTitle = (ts != null && ts.title() != null && !ts.title().isBlank()) ? ts.title() : "Нет трека";
            String npTrim = this.trimCleanLine(npTitle, Math.max(20, sbW - 20));
            context.method_51433(this.field_22793, npTrim, px + 15, py + ph - 35, isPlaying ? 0xFF94A3B8 : 0xFF475569, false);
        }

        int scrollInt = Math.round(this.cleanScrollY);
        int cardX = viewX + 7;
        int cardW = viewW - 14;
        boolean inViewport = this.activeDropdownId == null && this.isInCleanViewport(mouseX, mouseY);
        int effScrollMouseX = inViewport ? mouseX : -1;
        int effScrollMouseY = inViewport ? mouseY : -1;

        long tabAge = nowMs - this.cleanTabSwitchTime;
        float tabSettle = 0.0f;
        if (tabAge >= 0L && tabAge < 100L) {
            float tp = (float)tabAge / 100.0f;
            float ease = 1.0f - (1.0f - tp) * (1.0f - tp) * (1.0f - tp);
            tabSettle = (1.0f - ease) * 3.0f;
        }

        context.method_44379(viewX, viewY, viewX + viewW, viewY + viewH);
        context.method_51448().pushMatrix();
        if (tabSettle > 0.01f) {
            context.method_51448().translate(0.0f, tabSettle);
        }
        for (CleanCard card : this.cleanCards) {
            int cy = viewY + card.relY() - scrollInt;
            if (cy + card.height() < viewY - 2 || cy > viewY + viewH + 2) continue;
            MusicHudRenderer.renderRoundedRect(context, cardX, cy, cardW, card.height(), 6, 0xCE121722);
            MusicHudRenderer.renderRoundedBorder(context, cardX, cy, cardW, card.height(), 6, 0x2894A3B8, 0x1E1E293B);
            context.method_25294(cardX + 6, cy + 14, cardX + cardW - 6, cy + 15, 0x14FFFFFF);
            int titleW = this.field_22793.method_1727(card.title());
            context.method_51433(this.field_22793, card.title(), cardX + 6, cy + 4, 0xFFE2E8F0, false);
            if (card.subtitle() != null && !card.subtitle().isEmpty()) {
                String cleanSub = ModernButtonWidget.stripSectionCodes(card.subtitle());
                int maxSubW = Math.max(18, cardW - 20 - titleW);
                String trimmedSub = this.trimCleanLine(cleanSub, maxSubW);
                int subW = this.field_22793.method_1727(trimmedSub);
                if (!trimmedSub.isEmpty() && titleW + subW + 20 <= cardW) {
                    context.method_51433(this.field_22793, trimmedSub, cardX + cardW - 6 - subW, cy + 4, 0xFF64748B, false);
                }
            }
        }
        if (this.currentTab == 2) {
            if (this.paletteColorWheel != null) {
                this.paletteColorWheel.render(context, effScrollMouseX, effScrollMouseY);
            }
            if (this.cleanColorPreviewRelY >= 0) {
                this.renderColorPreviewCard(context, this.cleanColorPreviewX, viewY + this.cleanColorPreviewRelY - scrollInt, this.cleanColorPreviewW, 21, this.getCurrentTargetColor());
            }
        } else if (this.currentTab == 3) {
            if (this.cleanSessionCardRelY >= 0) {
                this.renderCleanSessionStats(context, cardX + 6, viewY + this.cleanSessionCardRelY - scrollInt, cardW - 72, isPlaying);
            }
            if (this.cleanBadgePreviewRelY >= 0) {
                int badgeBoxY = viewY + this.cleanBadgePreviewRelY - scrollInt;
                MusicHudRenderer.renderRoundedRect(context, this.cleanBadgePreviewRelX, badgeBoxY, this.cleanBadgePreviewW, 26, 5, 0x880D1118);
                MusicHudRenderer.renderRoundedBorder(context, this.cleanBadgePreviewRelX, badgeBoxY, this.cleanBadgePreviewW, 26, 5, 0x33334155, 0x221E293B);
                this.renderNametagBadgePreview(context, this.cleanBadgePreviewRelX + 4, badgeBoxY + 12, this.cleanBadgePreviewW - 8);
            }
        } else if (this.currentTab == 4 && this.cleanActiveProfileBannerRelY >= 0) {
            SettingsProfileManager.SettingsProfile actProf = SettingsProfileManager.getActiveProfile();
            int banX = this.cleanActiveProfileBannerX;
            int banW = this.cleanActiveProfileBannerW;
            int banY = viewY + this.cleanActiveProfileBannerRelY - scrollInt;
            int dotRgb = actProf.accentColor & 0xFFFFFF;
            MusicHudRenderer.renderRoundedRect(context, banX, banY, banW, 26, 5, 0xCC0C111B);
            MusicHudRenderer.renderRoundedBorder(context, banX, banY, banW, 26, 5, 0x44000000 | dotRgb, 0x22000000 | dotRgb);
            MusicHudRenderer.renderRoundedRect(context, banX + 7, banY + 10, 6, 6, 3, 0xFF000000 | dotRgb);
            MusicHudRenderer.renderRoundedBorder(context, banX + 7, banY + 10, 6, 6, 3, 0x66FFFFFF, 0x33FFFFFF);
            String profName = this.trimCleanLine(actProf.name, Math.max(40, banW - 24));
            context.method_51433(this.field_22793, profName, banX + 18, banY + 4, 0xFFF8FAFC, false);
            String profSum = this.trimCleanLine(SettingsProfileManager.buildProfileSummary(actProf), Math.max(40, banW - 24));
            context.method_51433(this.field_22793, profSum, banX + 18, banY + 14, 0xFF94A3B8, false);
        }
        for (CleanScrollWidget entry : this.cleanScrollWidgets) {
            class_339 w = entry.widget();
            if (w.field_22764) {
                w.method_25394(context, effScrollMouseX, effScrollMouseY, delta);
            }
        }
        context.method_51448().popMatrix();
        context.method_44380();

        if (this.cleanMaxScroll > 0 && this.cleanContentHeight > 0) {
            int sbX = viewX + viewW - 4;
            int trackY = viewY + 4;
            int trackH = Math.max(12, viewH - 8);
            this.cleanScrollbarTrackY = trackY;
            this.cleanScrollbarTrackH = trackH;
            context.method_25294(sbX, trackY, sbX + 2, trackY + trackH, 0x281E293B);
            int thumbH = Math.max(16, Math.round((float)trackH * ((float)viewH / (float)this.cleanContentHeight)));
            thumbH = Math.min(trackH, thumbH);
            float frac = class_3532.method_15363(this.cleanScrollY / (float)this.cleanMaxScroll, 0.0f, 1.0f);
            int thumbY = trackY + Math.round((float)(trackH - thumbH) * frac);
            boolean sbHover = this.activeDropdownId == null && mouseX >= sbX - 3 && mouseX <= sbX + 5 && mouseY >= trackY && mouseY <= trackY + trackH;
            int thumbW = (this.draggingCleanScrollbar || sbHover) ? 3 : 2;
            MusicHudRenderer.renderRoundedRect(context, sbX, thumbY, thumbW, thumbH, 1, (this.draggingCleanScrollbar || sbHover) ? 0xEE38BDF8 : 0x7738BDF8);
        } else {
            this.cleanScrollbarTrackH = 0;
        }

        this.renderCleanFooterHelp(context, mouseX, mouseY, viewX, py + ph - ftrH, viewW, ftrH, viewY, viewH, scrollInt);
        context.method_51448().popMatrix();

        if (this.dragging) {
            this.renderLiveHudPreview(context, mouseX, mouseY);
        }
        if (this.activeDropdownId != null) {
            this.renderActiveDropdown(context, mouseX, mouseY);
        }
        if (CustomBackgroundManager.INSTANCE.isAlertActive()) {
            this.renderInvalidBackgroundAlertModal(context, mouseX, mouseY);
        }
        this.renderFeedbackToast(context);
    }

    private void renderCleanSessionStats(class_332 context, int sx, int sy, int sw, boolean isPlaying) {
        String timeStr = SessionStatsManager.INSTANCE.getFormattedListeningTime();
        int tracksCount = SessionStatsManager.INSTANCE.getTotalTracksPlayed();
        int dotCol = isPlaying ? 0xFF10B981 : 0xFF64748B;
        context.method_51433(this.field_22793, "●", sx, sy + 1, dotCol, false);
        context.method_51433(this.field_22793, timeStr + "  •  " + HudEditScreen.formatTrackCount(tracksCount), sx + 9, sy + 1, 0xFFE2E8F0, false);
        String topArtist = this.trimCleanLine(String.valueOf(SessionStatsManager.INSTANCE.getTopArtist()), Math.max(40, sw - 52));
        String topTrack = this.trimCleanLine(String.valueOf(SessionStatsManager.INSTANCE.getTopTrack()), Math.max(40, sw - 46));
        context.method_51433(this.field_22793, "Артист: " + topArtist, sx, sy + 12, 0xFF94A3B8, false);
        context.method_51433(this.field_22793, "Трек: " + topTrack, sx, sy + 23, 0xFFCBD5E1, false);
    }

    private void renderCleanFooterHelp(class_332 context, int mouseX, int mouseY, int footerX, int footerY, int footerW, int footerH, int viewY, int viewH, int scrollInt) {
        String helpTitle = null;
        String helpDesc = null;
        if (this.activeDropdownId == null) {
            for (HelpEntry entry : this.helpEntries) {
                if (mouseX >= entry.x && mouseX <= entry.x + entry.w && mouseY >= entry.y && mouseY <= entry.y + entry.h) {
                    helpTitle = entry.title;
                    helpDesc = entry.description;
                    break;
                }
            }
            if (helpTitle == null && this.isInCleanViewport(mouseX, mouseY)) {
                for (CleanScrollHelpEntry entry : this.cleanScrollHelpEntries) {
                    int ey = viewY + entry.relY() - scrollInt;
                    int clippedTop = Math.max(viewY, ey);
                    int clippedBot = Math.min(viewY + viewH, ey + entry.h());
                    if (clippedBot > clippedTop && mouseX >= entry.x() && mouseX <= entry.x() + entry.w() && mouseY >= clippedTop && mouseY <= clippedBot) {
                        helpTitle = entry.title();
                        helpDesc = entry.description();
                        break;
                    }
                }
            }
        }
        int textY = footerY + Math.max(3, (footerH - 8) / 2);
        String hintText = HudEditScreen.formatCleanFooterText(helpTitle, helpDesc);
        if (!hintText.isEmpty()) {
            MusicHudRenderer.renderRoundedRect(context, footerX + 7, textY + 2, 3, 3, 1, 0xFF38BDF8);
            int maxW = Math.max(60, footerW - 21);
            String fitted = this.trimCleanLine(hintText, maxW);
            context.method_51433(this.field_22793, fitted, footerX + 14, textY, 0xFFCBD5E1, false);
        } else {
            int maxW = Math.max(60, footerW - 14);
            String fitted = this.trimCleanLine(CLEAN_IDLE_FOOTER_HINT, maxW);
            context.method_51433(this.field_22793, fitted, footerX + 7, textY, 0xFF64748B, false);
        }
    }

    private String trimCleanLine(String text, int maxW) {
        if (text == null || this.field_22793.method_1727(text) <= maxW) {
            return text != null ? text : "";
        }
        String ell = "...";
        int ellW = this.field_22793.method_1727(ell);
        if (maxW <= ellW) {
            return "";
        }
        return this.field_22793.method_27523(text, maxW - ellW) + ell;
    }

    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        class_310 mc = class_310.method_1551();
        long nowMs = System.currentTimeMillis();
        float dtSec = this.lastRenderMs > 0L ? Math.min(0.1f, Math.max(0.001f, (float)(nowMs - this.lastRenderMs) / 1000.0f)) : 0.016f;
        this.lastRenderMs = nowMs;
        TrackState ts = NowPlayingClient.INSTANCE != null ? NowPlayingClient.INSTANCE.getState() : null;
        boolean isPlaying = ts != null && ts.isActive() && !"stopped".equalsIgnoreCase(ts.status()) && !"paused".equalsIgnoreCase(ts.status());
        if (this.isCleanUi()) {
            this.renderCleanUi(context, mouseX, mouseY, delta, ts, isPlaying, nowMs, dtSec);
            return;
        }
        float beatPhase = isPlaying ? (float)((double)(ts.getInterpolatedPositionMs() % 500L) / 500.0) : (float)((double)(nowMs % 600L) / 600.0);
        float beatEnergy = isPlaying ? (float)Math.pow(Math.max(0.0, 1.0 - (double)beatPhase * 1.8), 2.2) : (float)Math.sin((double)nowMs * 0.005) * 0.2f + 0.2f;
        if (isPlaying && HudConfig.INSTANCE.beatBounce && beatEnergy > 0.65f) {
            this.screenShake = Math.max(this.screenShake, beatEnergy * 1.8f);
        }
        this.screenShake *= (float)Math.pow(0.86, dtSec * 60.0f);
        float shakeX = (float)Math.sin((double)nowMs * 0.055) * this.screenShake;
        float shakeY = (float)Math.cos((double)nowMs * 0.075) * this.screenShake;
        float slamBounceX = 0.0f;
        long impactAge = nowMs - this.dockImpactTime;
        if (impactAge < 340L && this.dockSide != 0) {
            float t = (float)impactAge / 340.0f;
            float dampedSine = (float)(Math.sin(t * Math.PI * 3.2) * Math.exp(-t * 4.8));
            slamBounceX = (this.dockImpactSide == 1 ? 1.0f : -1.0f) * dampedSine * 15.0f;
        }
        float targetTiltX = class_3532.method_15363((float)(mouseX - this.field_22789 / 2) / ((float)this.field_22789 / 2.0f), -1.0f, 1.0f);
        float targetTiltY = class_3532.method_15363((float)(mouseY - this.field_22790 / 2) / ((float)this.field_22790 / 2.0f), -1.0f, 1.0f);
        float tiltLerp = Math.min(1.0f, dtSec * 7.5f);
        this.curTiltX += (targetTiltX - this.curTiltX) * tiltLerp;
        this.curTiltY += (targetTiltY - this.curTiltY) * tiltLerp;
        if (Math.abs(mouseX - this.lastMouseX) > 2 || Math.abs(mouseY - this.lastMouseY) > 2) {
            if (++this.sparkleTimer % 3 == 0) {
                this.spawnCursorSparkle(mouseX, mouseY);
            }
            this.lastMouseX = mouseX;
            this.lastMouseY = mouseY;
        }
        if (this.draggingConfig) {
            long handle = mc.method_22683().method_4490();
            int mouseState = GLFW.glfwGetMouseButton(handle, 0);
            if (mouseState != 1) {
                this.draggingConfig = false;
            } else {
                int newX = mouseX - this.dragConfigOffsetX;
                int newY = mouseY - this.dragConfigOffsetY;
                newX = Math.max(0, Math.min(newX, this.field_22789 - this.panelWidth));
                newY = Math.max(0, Math.min(newY, this.field_22790 - this.panelHeight));
                if (newX != this.panelX || newY != this.panelY) {
                    this.panelX = newX;
                    this.panelY = newY;
                    this.initColorWheels();
                    this.buildTabWidgets();
                }
            }
        }
        if (this.dragging) {
            long handle = mc.method_22683().method_4490();
            int mouseState = GLFW.glfwGetMouseButton(handle, 0);
            if (mouseState != 1) {
                this.dragging = false;
                HudConfig.INSTANCE.setFromAbsolute(this.hudX, this.hudY, this.field_22789, this.field_22790, this.hudWidth, this.hudHeight);
                this.hudPositionDirty = false;
                HudConfig.save();
            } else {
                this.hudPositionDirty = true;
                this.hudX = mouseX - this.dragOffsetX;
                this.hudY = mouseY - this.dragOffsetY;
                this.hudX = Math.max(0, Math.min(this.hudX, this.field_22789 - this.hudWidth));
                this.hudY = Math.max(0, Math.min(this.hudY, this.field_22790 - this.hudHeight));
                int snapThreshold = 15;
                if (this.hudX < snapThreshold) {
                    this.hudX = 0;
                }
                if (this.field_22789 - (this.hudX + this.hudWidth) < snapThreshold) {
                    this.hudX = this.field_22789 - this.hudWidth;
                }
                if (this.hudY < snapThreshold) {
                    this.hudY = 0;
                }
                if (this.field_22790 - (this.hudY + this.hudHeight) < snapThreshold) {
                    this.hudY = this.field_22790 - this.hudHeight;
                }
            }
        }
        boolean is2DBottom = HudEditScreen.is2DSubtitleMode();
        if (this.dragging2DSub && is2DBottom) {
            long handle = mc.method_22683().method_4490();
            int mouseState = GLFW.glfwGetMouseButton(handle, 0);
            if (mouseState != 1) {
                this.dragging2DSub = false;
                HudConfig.save();
            } else {
                int newCenterX = mouseX - this.dragSubOffsetX;
                int newCenterY = mouseY - this.dragSubOffsetY;
                if (Math.abs(newCenterX - this.field_22789 / 2) < 16) {
                    newCenterX = this.field_22789 / 2;
                }
                HudConfig.INSTANCE.sub2DPositionX = class_3532.method_15350((double)newCenterX / (double)this.field_22789, 0.05, 0.95);
                HudConfig.INSTANCE.sub2DPositionY = class_3532.method_15350((double)newCenterY / (double)this.field_22790, 0.05, 0.95);
            }
        }
        if (this.dragging2DSub && is2DBottom) {
            this.renderLiveSubtitlePreview(context, mouseX, mouseY);
            return;
        }
        if (!this.draggingClassicScrollbar && Math.abs(this.classicScrollY - this.classicScrollTargetY) > 0.2f) {
            this.classicScrollY += (this.classicScrollTargetY - this.classicScrollY) * Math.min(1.0f, dtSec * 18.0f);
            this.syncClassicScrollPositions();
        } else if (Math.abs(this.classicScrollY - this.classicScrollTargetY) > 0.01f) {
            this.classicScrollY = this.classicScrollTargetY;
            this.syncClassicScrollPositions();
        }
        context.method_25296(0, 0, this.field_22789, 42, 0x3324A1DE, 0);
        context.method_25296(0, this.field_22790 - 46, this.field_22789, this.field_22790, 0, 0x66060A12);
        boolean inClassicUi = this.isInClassicPanelOrDock(mouseX, mouseY);
        int bgPreviewMouseX = inClassicUi ? -1000 : mouseX;
        int bgPreviewMouseY = inClassicUi ? -1000 : mouseY;
        if (!this.dragging) {
            this.renderLiveHudPreview(context, bgPreviewMouseX, bgPreviewMouseY);
        }
        if (is2DBottom) {
            this.renderLiveSubtitlePreview(context, bgPreviewMouseX, bgPreviewMouseY);
        }
        float openProg = Math.min(1.0f, (float)(nowMs - this.screenOpenTimestamp) / 160.0f);
        float openEase = (float)(1.0 - Math.pow(1.0 - openProg, 3.0));
        float openScale = 0.96f + 0.04f * openEase;
        float screenMidX = (float)this.field_22789 * 0.5f;
        float screenMidY = (float)this.field_22790 * 0.5f;
        context.method_51448().pushMatrix();
        context.method_51448().translate(screenMidX, screenMidY);
        context.method_51448().scale(openScale, openScale);
        context.method_51448().translate(-screenMidX, -screenMidY);
        context.method_51448().translate(shakeX + slamBounceX, shakeY);
        if (this.draggingConfig && this.dockSide == 0) {
            int previewDockH = Math.min(236, this.field_22790 - 16);
            if (this.panelX <= 32) {
                MusicHudRenderer.renderRoundedRect(context, 0, 0, 4, this.field_22790, 0, 0xEE00E5FF);
                MusicHudRenderer.renderRoundedRect(context, 0, Math.max(8, this.panelY), 34, previewDockH, 7, 0x4400E5FF);
            } else if (this.panelX + this.panelWidth >= this.field_22789 - 32) {
                MusicHudRenderer.renderRoundedRect(context, this.field_22789 - 4, 0, 4, this.field_22790, 0, 0xEE00E5FF);
                MusicHudRenderer.renderRoundedRect(context, this.field_22789 - 34, Math.max(8, this.panelY), 34, previewDockH, 7, 0x4400E5FF);
            }
        }
        int shadowOffX = (int)(-this.curTiltX * 7.0f);
        int shadowOffY = (int)(6.0f - this.curTiltY * 5.0f);
        int curPanelX = this.panelX;
        int curPanelY = this.panelY;
        int hoveredDockIcon = -1;
        float dt = this.lastFrameTime > 0L ? Math.min(0.1f, (float)(nowMs - this.lastFrameTime) / 1000.0f) : 0.016f;
        this.lastFrameTime = nowMs;
        int slotCount = DOCK_ICONS.length;
        int slotH = Math.max(13, Math.min(16, (this.dockH - 6) / slotCount));
        int startSlotY = this.dockY + (this.dockH - slotCount * slotH) / 2;
        if (this.dockSide != 0) {
            boolean inDockX = mouseX >= this.dockX && mouseX <= this.dockX + this.dockW;
            boolean inDockY = mouseY >= this.dockY && mouseY <= this.dockY + this.dockH;
            for (int i = 0; i < slotCount; ++i) {
                int iconCenterY = startSlotY + i * slotH + slotH / 2;
                float target = 1.0f;
                if (inDockX && inDockY) {
                    float dist = Math.abs(mouseY - iconCenterY);
                    if (dist < 9.0f) {
                        target = 1.32f;
                        hoveredDockIcon = i;
                    } else if (dist < 20.0f) {
                        target = 1.0f + (20.0f - dist) / 11.0f * 0.2f;
                    }
                }
                this.dockIconScale[i] += (target - this.dockIconScale[i]) * Math.min(1.0f, dt * 22.0f);
            }
            MusicHudRenderer.renderRoundedRect(context, this.dockX - 1, this.dockY - 1, this.dockW + 2, this.dockH + 2, 9, 0x38000000);
            int dockBg = 0xF4000000 | (HudConfig.INSTANCE.configBackgroundColor & 0xFFFFFF);
            MusicHudRenderer.renderRoundedRect(context, this.dockX, this.dockY, this.dockW, this.dockH, 8, dockBg);
            MusicHudRenderer.renderRoundedBorder(context, this.dockX, this.dockY, this.dockW, this.dockH, 8, 0x66475569, 0x441E293B);
            context.method_25294(this.dockX + 6, this.dockY, this.dockX + this.dockW - 6, this.dockY + 1, 0x4494A3B8);
            for (int i = 0; i < slotCount; ++i) {
                int iconCenterY = startSlotY + i * slotH + slotH / 2;
                int iconCenterX = this.dockX + this.dockW / 2;
                if (i == 1 || i == 7 || i == 13) {
                    int divY = startSlotY + i * slotH;
                    context.method_25294(this.dockX + 6, divY, this.dockX + this.dockW - 6, divY + 1, 0x33475569);
                }
                float s = this.dockIconScale[i];
                boolean isActiveTabIcon = this.flyoutOpen && i >= 1 && i <= 6 && (i - 1) == this.currentTab;
                if (isActiveTabIcon) {
                    MusicHudRenderer.renderRoundedRect(context, iconCenterX - 13, iconCenterY - 7, 26, 14, 4, 0x88132032);
                    MusicHudRenderer.renderRoundedBorder(context, iconCenterX - 13, iconCenterY - 7, 26, 14, 4, 0x9938BDF8, 0x44334155);
                    int sideBarX = this.dockSide == 1 ? this.dockX + 1 : this.dockX + this.dockW - 3;
                    MusicHudRenderer.renderRoundedRect(context, sideBarX, iconCenterY - 5, 2, 10, 1, 0xFF38BDF8);
                } else if (s > 1.08f) {
                    int auraAlpha = (int)((s - 1.0f) / 0.32f * 55.0f);
                    MusicHudRenderer.renderRoundedRect(context, iconCenterX - 12, iconCenterY - 7, 24, 14, 4, auraAlpha << 24 | 0x38BDF8);
                }
                int col = this.getDockIconColor(i);
                context.method_51448().pushMatrix();
                context.method_51448().translate((float)iconCenterX, (float)iconCenterY);
                context.method_51448().scale(s, s);
                context.method_51448().translate((float)(-iconCenterX), (float)(-iconCenterY));
                this.renderDockIcon(context, i, iconCenterX, iconCenterY, col, isActiveTabIcon);
                context.method_51448().popMatrix();
            }
            if (this.flyoutOpen) {
                MusicHudRenderer.renderRoundedRect(context, curPanelX - 2, curPanelY - 2, this.panelWidth + 4, this.panelHeight + 4, 12, 0x44000000);
                int panelBg = 0xF4000000 | (HudConfig.INSTANCE.configBackgroundColor & 0xFFFFFF);
                MusicHudRenderer.renderRoundedRect(context, curPanelX, curPanelY, this.panelWidth, this.panelHeight, 10, panelBg);
                MusicHudRenderer.renderRoundedRect(context, curPanelX + 2, curPanelY + 2, this.panelWidth - 4, 20, 8, 0xCC06080D);
                context.method_25294(curPanelX + 8, curPanelY + 21, curPanelX + this.panelWidth - 8, curPanelY + 22, 0x33334155);
                MusicHudRenderer.renderRoundedBorder(context, curPanelX, curPanelY, this.panelWidth, this.panelHeight, 10, 0x66475569, 0x441E293B);
                context.method_25294(curPanelX + 14, curPanelY, curPanelX + this.panelWidth - 14, curPanelY + 1, 0x5594A3B8);
                String headerTitle = this.getTabHeaderTitle();
                context.method_51433(this.field_22793, headerTitle, curPanelX + 10, curPanelY + 7, -1, true);
            }
        } else {
            MusicHudRenderer.renderRoundedRect(context, this.panelX + shadowOffX, this.panelY + shadowOffY, this.panelWidth, this.panelHeight, 14, 0x66000000);
            int glowPulse = (int)(22.0f + (isPlaying ? beatEnergy * 24.0f : (float)Math.sin((double)nowMs * 0.003) * 8.0f));
            MusicHudRenderer.renderRoundedRect(context, curPanelX - 1, curPanelY - 1, this.panelWidth + 2, this.panelHeight + 2, 13, glowPulse << 24 | 0x38BDF8);
            int floatBg = 0xF4000000 | (HudConfig.INSTANCE.configBackgroundColor & 0xFFFFFF);
            MusicHudRenderer.renderRoundedRect(context, curPanelX, curPanelY, this.panelWidth, this.panelHeight, 12, floatBg);
            MusicHudRenderer.renderRoundedRect(context, curPanelX + 2, curPanelY + 2, this.panelWidth - 4, 22, 10, 0xCC06080D);
            context.method_25294(curPanelX + 8, curPanelY + 23, curPanelX + this.panelWidth - 8, curPanelY + 24, 0x33334155);
            MusicHudRenderer.renderRoundedBorder(context, curPanelX, curPanelY, this.panelWidth, this.panelHeight, 12, 0x66475569, 0x441E293B);
            context.method_25294(curPanelX + 18, curPanelY, curPanelX + this.panelWidth - 18, curPanelY + 1, 0x5594A3B8);
            boolean hoverGrip = mouseX >= curPanelX && mouseX < curPanelX + this.panelWidth - 216 && mouseY >= curPanelY && mouseY <= curPanelY + 24;
            String titleStr = (hoverGrip ? "§b:: " : "§8:: ") + this.getTabHeaderTitle();
            context.method_51433(this.field_22793, titleStr, curPanelX + 10, curPanelY + 8, -1, true);
            int tabY = curPanelY + 25;
            int tabH = 18;
            int tabsTotalW = this.panelWidth - 16;
            int tabGap = 2;
            int tabCount = 6;
            int baseTabW = (tabsTotalW - tabGap * (tabCount - 1)) / tabCount;
            int activeIdx = Math.max(0, Math.min(tabCount - 1, this.currentTab));
            float targetTabX = curPanelX + 8 + activeIdx * (baseTabW + tabGap);
            float targetTabW = activeIdx == tabCount - 1 ? (tabsTotalW - activeIdx * (baseTabW + tabGap)) : baseTabW;
            if (this.tabIndicatorX < 0.0f) {
                this.tabIndicatorX = targetTabX;
                this.tabIndicatorW = targetTabW;
            } else {
                this.tabIndicatorX += (targetTabX - this.tabIndicatorX) * Math.min(1.0f, dt * 18.0f);
                this.tabIndicatorW += (targetTabW - this.tabIndicatorW) * Math.min(1.0f, dt * 18.0f);
            }
            MusicHudRenderer.renderRoundedRect(context, curPanelX + 7, tabY - 1, this.panelWidth - 14, tabH + 2, 6, 0xDD06080D);
            MusicHudRenderer.renderRoundedBorder(context, curPanelX + 7, tabY - 1, this.panelWidth - 14, tabH + 2, 6, 0x38334155, 0x221E293B);
            int indX = (int)this.tabIndicatorX;
            int indW = (int)this.tabIndicatorW;
            MusicHudRenderer.renderRoundedRect(context, indX, tabY, indW, tabH, 5, 0x88132032);
            MusicHudRenderer.renderRoundedBorder(context, indX, tabY, indW, tabH, 5, 0xAA38BDF8, 0x55334155);
            context.method_25294(indX + 6, tabY + tabH - 2, indX + indW - 6, tabY + tabH - 1, 0xFF38BDF8);
        }
        if (this.dockSide == 0 || this.flyoutOpen) {
            int effFixedMouseX = this.activeDropdownId != null ? -1 : mouseX;
            int effFixedMouseY = this.activeDropdownId != null ? -1 : mouseY;
            for (class_339 w : this.classicFixedWidgets) {
                w.method_25394(context, effFixedMouseX, effFixedMouseY, delta);
            }

            long tabAge = nowMs - this.tabSwitchStartTime;
            float tabSlideY = 0.0f;
            if (this.tabSwitchStartTime > 0L && tabAge >= 0L && tabAge < 180L) {
                float tp = (float)tabAge / 180.0f;
                float tabEase = 1.0f - (1.0f - tp) * (1.0f - tp) * (1.0f - tp);
                tabSlideY = (1.0f - tabEase) * 4.5f;
                int washAlpha = (int)((1.0f - tabEase) * 26.0f);
                int wy = curPanelY + (this.dockSide != 0 ? 22 : 44);
                MusicHudRenderer.renderRoundedRect(context, curPanelX + 6, wy, this.panelWidth - 12, this.panelHeight - (wy - curPanelY) - 6, 6, washAlpha << 24 | 0x38BDF8);
            }

            int viewX = curPanelX + 6;
            int viewY = curPanelY + (this.dockSide != 0 ? 24 : 46);
            int viewW = this.panelWidth - 12;
            int viewH = this.panelHeight - (this.dockSide != 0 ? 28 : 50);
            int scrollInt = Math.round(this.classicScrollY);
            boolean inVp = this.activeDropdownId == null && this.isInClassicViewport(mouseX, mouseY);
            int effScrollMouseX = inVp ? mouseX : -1;
            int effScrollMouseY = inVp ? mouseY : -1;

            context.method_44379(viewX, viewY, viewX + viewW, viewY + viewH);
            context.method_51448().pushMatrix();
            if (tabSlideY > 0.05f) {
                context.method_51448().translate(0.0f, tabSlideY);
            }
            if (this.currentTab == 2) {
                if (this.paletteColorWheel != null) {
                    this.paletteColorWheel.render(context, effScrollMouseX, effScrollMouseY);
                }
                if (this.classicColorPreviewRelY >= 0) {
                    this.renderColorPreviewCard(context, this.classicColorPreviewX, viewY + this.classicColorPreviewRelY - scrollInt, this.classicColorPreviewW, 21, this.getCurrentTargetColor());
                }
            } else if (this.currentTab == 3) {
                int innerX = curPanelX + (this.dockSide != 0 ? 8 : 10);
                int innerW = this.panelWidth - (this.dockSide != 0 ? 20 : 24) - 6;
                if (this.classicSessionCardRelY >= 0) {
                    int sy = viewY + this.classicSessionCardRelY - scrollInt;
                    MusicHudRenderer.renderRoundedRect(context, innerX, sy, innerW, 34, 6, 0xCC0C111B);
                    MusicHudRenderer.renderRoundedBorder(context, innerX, sy, innerW, 34, 6, 0x4438BDF8, 0x221E293B);
                    this.renderCleanSessionStats(context, innerX + 6, sy + 2, innerW - 72, isPlaying);
                }
                if (this.classicBadgePreviewRelY >= 0) {
                    int badgeBoxY = viewY + this.classicBadgePreviewRelY - scrollInt;
                    MusicHudRenderer.renderRoundedRect(context, this.classicBadgePreviewRelX, badgeBoxY, this.classicBadgePreviewW, 26, 5, 0x880D1118);
                    MusicHudRenderer.renderRoundedBorder(context, this.classicBadgePreviewRelX, badgeBoxY, this.classicBadgePreviewW, 26, 5, 0x33334155, 0x221E293B);
                    this.renderNametagBadgePreview(context, this.classicBadgePreviewRelX + 4, badgeBoxY + 12, this.classicBadgePreviewW - 8);
                }
            } else if (this.currentTab == 4 && this.classicActiveProfileBannerRelY >= 0) {
                SettingsProfileManager.SettingsProfile actProf = SettingsProfileManager.getActiveProfile();
                int banX = this.classicActiveProfileBannerX;
                int banW = this.classicActiveProfileBannerW;
                int banY = viewY + this.classicActiveProfileBannerRelY - scrollInt;
                int dotRgb = actProf.accentColor & 0xFFFFFF;
                MusicHudRenderer.renderRoundedRect(context, banX, banY, banW, 26, 5, 0xCC0C111B);
                MusicHudRenderer.renderRoundedBorder(context, banX, banY, banW, 26, 5, 0x44000000 | dotRgb, 0x22000000 | dotRgb);
                MusicHudRenderer.renderRoundedRect(context, banX + 7, banY + 10, 6, 6, 3, 0xFF000000 | dotRgb);
                MusicHudRenderer.renderRoundedBorder(context, banX + 7, banY + 10, 6, 6, 3, 0x66FFFFFF, 0x33FFFFFF);
                String profName = this.trimCleanLine(actProf.name, Math.max(40, banW - 24));
                context.method_51433(this.field_22793, profName, banX + 18, banY + 4, 0xFFF8FAFC, false);
                String profSum = this.trimCleanLine(SettingsProfileManager.buildProfileSummary(actProf), Math.max(40, banW - 24));
                context.method_51433(this.field_22793, profSum, banX + 18, banY + 14, 0xFF94A3B8, false);
            }
            for (ClassicScrollWidget entry : this.classicScrollWidgets) {
                class_339 w = entry.widget();
                if (w.field_22764) {
                    w.method_25394(context, effScrollMouseX, effScrollMouseY, delta);
                }
            }
            context.method_51448().popMatrix();
            context.method_44380();

            if (this.classicMaxScroll > 0 && this.classicContentHeight > 0) {
                int sbX = viewX + viewW - 4;
                int trackY = viewY + 4;
                int trackH = Math.max(12, viewH - 8);
                this.classicScrollbarTrackY = trackY;
                this.classicScrollbarTrackH = trackH;
                context.method_25294(sbX, trackY, sbX + 2, trackY + trackH, 0x281E293B);
                int thumbH = Math.max(16, Math.round((float)trackH * ((float)viewH / (float)this.classicContentHeight)));
                thumbH = Math.min(trackH, thumbH);
                float frac = class_3532.method_15363(this.classicScrollY / (float)this.classicMaxScroll, 0.0f, 1.0f);
                int thumbY = trackY + Math.round((float)(trackH - thumbH) * frac);
                boolean sbHover = this.activeDropdownId == null && mouseX >= sbX - 4 && mouseX <= sbX + 5 && mouseY >= trackY && mouseY <= trackY + trackH;
                int thumbW = (this.draggingClassicScrollbar || sbHover) ? 3 : 2;
                MusicHudRenderer.renderRoundedRect(context, sbX, thumbY, thumbW, thumbH, 1, (this.draggingClassicScrollbar || sbHover) ? 0xEE38BDF8 : 0x7738BDF8);
            } else {
                this.classicScrollbarTrackH = 0;
            }
        }
        for (int i = this.cursorSparkles.size() - 1; i >= 0; --i) {
            CursorSparkle sp = this.cursorSparkles.get(i);
            if (!sp.update()) {
                this.cursorSparkles.remove(i);
                continue;
            }
            float alpha = 1.0f - (float)sp.age / (float)sp.maxLife;
            int col = (int)(alpha * 240.0f) << 24 | sp.color & 0xFFFFFF;
            context.method_51433(this.field_22793, sp.symbol, (int)sp.x, (int)sp.y, col, true);
        }
        for (int i = this.easterEggParticles.size() - 1; i >= 0; --i) {
            EasterEggParticle ep = this.easterEggParticles.get(i);
            if (!ep.update()) {
                this.easterEggParticles.remove(i);
                continue;
            }
            float alpha = 1.0f - (float)ep.age / (float)ep.maxLife;
            int col = (int)(alpha * 255.0f) << 24 | ep.color & 0xFFFFFF;
            context.method_51433(this.field_22793, ep.symbol, (int)ep.x, (int)ep.y, col, true);
        }
        this.renderScreenCracks(context);
        if (this.activeDropdownId != null) {
            this.renderActiveDropdown(context, mouseX, mouseY);
        }
        this.renderFloatingTooltip(context, mouseX, mouseY);
        if (this.dockSide != 0 && hoveredDockIcon >= 0 && hoveredDockIcon < DOCK_TOOLTIPS.length && this.dockIconScale[hoveredDockIcon] >= 1.15f) {
            String tip = DOCK_TOOLTIPS[hoveredDockIcon];
            if (hoveredDockIcon == 7) {
                tip = HudConfig.INSTANCE.enabled ? "§aМод: ВКЛ" : "§cМод: ВЫКЛ";
            }
            int tipW = this.field_22793.method_1727(tip) + 14;
            int tipH = 18;
            int tipX = this.dockSide == 1 ? this.dockX + this.dockW + 6 : this.dockX - tipW - 6;
            int tipY = startSlotY + hoveredDockIcon * slotH + slotH / 2 - tipH / 2;
            tipY = Math.max(6, Math.min(tipY, this.field_22790 - tipH - 6));

            MusicHudRenderer.renderRoundedRect(context, tipX - 2, tipY - 2, tipW + 4, tipH + 4, 6, 0xAA000000);
            MusicHudRenderer.renderRoundedRect(context, tipX, tipY, tipW, tipH, 5, 0xFF0D1117);
            MusicHudRenderer.renderRoundedBorder(context, tipX, tipY, tipW, tipH, 5, 0xFF38BDF8, 0xFF1E293B);
            context.method_25294(tipX + 6, tipY, tipX + tipW - 6, tipY + 1, 0xFF38BDF8);
            context.method_51433(this.field_22793, tip, tipX + 7, tipY + 5, -1, true);
        }
        this.renderModBrandHeader(context, mouseX, mouseY, nowMs);
        context.method_51448().popMatrix();
        if (this.dragging) {
            this.renderLiveHudPreview(context, mouseX, mouseY);
        }
        if (CustomBackgroundManager.INSTANCE.isAlertActive()) {
            this.renderInvalidBackgroundAlertModal(context, mouseX, mouseY);
        }
        this.renderFeedbackToast(context);
    }

    private void renderColorPreviewCard(class_332 context, int cardX, int cardY, int cardW, int cardH, int curColor) {
        MusicHudRenderer.renderRoundedRect(context, cardX, cardY, cardW, cardH, 5, 0xEE0C0F17);
        MusicHudRenderer.renderRoundedBorder(context, cardX, cardY, cardW, cardH, 5, 0x55475569, 0x331E293B);

        int swatchSize = 18;
        int swatchX = cardX + 4;
        int swatchY = cardY + 2;

        MusicHudRenderer.renderRoundedRect(context, swatchX - 1, swatchY - 1, swatchSize + 2, swatchSize + 2, 4, 0x66FFFFFF);
        MusicHudRenderer.renderRoundedRect(context, swatchX, swatchY, swatchSize, swatchSize, 3, 0xFF000000 | (curColor & 0xFFFFFF));
        MusicHudRenderer.renderRoundedBorder(context, swatchX, swatchY, swatchSize, swatchSize, 3, 0xAAFFFFFF, 0x55000000);

        int textX = swatchX + swatchSize + 6;
        int r = curColor >> 16 & 0xFF;
        int g = curColor >> 8 & 0xFF;
        int b = curColor & 0xFF;

        String hexStr = Integer.toHexString(0x1000000 | (curColor & 0xFFFFFF)).substring(1).toUpperCase(java.util.Locale.ROOT);
        context.method_51433(this.field_22793, "§7HEX: §e#" + hexStr, textX, cardY + 2, -1, false);
        context.method_51433(this.field_22793, "§c" + r + " §a" + g + " §b" + b, textX, cardY + 12, -1, false);
    }

    private void renderSessionStatsCard(class_332 context, int cardX, int cardY, int cardW, int cardH, boolean isPlaying, long nowMs) {
        MusicHudRenderer.renderRoundedRect(context, cardX - 1, cardY - 1, cardW + 2, cardH + 2, 8, 0x44000000);
        MusicHudRenderer.renderRoundedRect(context, cardX, cardY, cardW, cardH, 7, 0xEE0B0E17);
        MusicHudRenderer.renderRoundedBorder(context, cardX, cardY, cardW, cardH, 7, 0x5538BDF8, 0x331E293B);
        context.method_25294(cardX + 8, cardY, cardX + cardW - 8, cardY + 1, 0x5538BDF8);

        int dotCol = isPlaying ? 0xFF10B981 : 0xFF64748B;
        if (isPlaying) {
            float pulse = (float)Math.sin((double)nowMs * 0.005) * 0.5f + 0.5f;
            int pulseAlpha = (int)(100.0f + pulse * 155.0f);
            dotCol = pulseAlpha << 24 | 0x10B981;
        }
        context.method_51433(this.field_22793, "●", cardX + 7, cardY + 6, dotCol, false);
        context.method_51433(this.field_22793, "§b♫ Сессия", cardX + 17, cardY + 6, -1, true);

        int curY = cardY + 20;
        String timeStr = SessionStatsManager.INSTANCE.getFormattedListeningTime();
        int chipW = cardW - 12;
        MusicHudRenderer.renderRoundedRect(context, cardX + 6, curY, chipW, 16, 4, 0x66111827);
        MusicHudRenderer.renderRoundedBorder(context, cardX + 6, curY, chipW, 16, 4, 0x3338BDF8, 0x221E293B);
        context.method_51433(this.field_22793, "§7⏱ §a" + timeStr, cardX + 10, curY + 4, -1, false);

        curY += 19;
        int tracksCount = SessionStatsManager.INSTANCE.getTotalTracksPlayed();
        MusicHudRenderer.renderRoundedRect(context, cardX + 6, curY, chipW, 16, 4, 0x66111827);
        MusicHudRenderer.renderRoundedBorder(context, cardX + 6, curY, chipW, 16, 4, 0x3338BDF8, 0x221E293B);
        context.method_51433(this.field_22793, "§7♫ §b" + tracksCount + " треков", cardX + 10, curY + 4, -1, false);

        curY += 21;
        context.method_25294(cardX + 8, curY, cardX + cardW - 8, curY + 1, 0x3338BDF8);
        curY += 4;

        context.method_51433(this.field_22793, "§8★ Топ артист:", cardX + 7, curY, -1, false);
        curY += 10;
        String topArtist = String.valueOf(SessionStatsManager.INSTANCE.getTopArtist());
        if (this.field_22793.method_1727(topArtist) > chipW) {
            topArtist = this.field_22793.method_27523(topArtist, chipW - 8) + "..";
        }
        context.method_51433(this.field_22793, "§d" + topArtist, cardX + 7, curY, -1, false);

        curY += 13;
        context.method_51433(this.field_22793, "§8♪ Топ трек:", cardX + 7, curY, -1, false);
        curY += 10;
        String topTrack = String.valueOf(SessionStatsManager.INSTANCE.getTopTrack());
        if (this.field_22793.method_1727(topTrack) > chipW) {
            topTrack = this.field_22793.method_27523(topTrack, chipW - 8) + "..";
        }
        context.method_51433(this.field_22793, "§f" + topTrack, cardX + 7, curY, -1, false);

        if (cardH >= 132) {
            int botY = cardY + cardH - 18;
            int botBg = isPlaying ? 0xCC0D221D : 0xCC111622;
            int botBorder = isPlaying ? 0x8810B981 : 0x44334155;
            MusicHudRenderer.renderRoundedRect(context, cardX + 5, botY, cardW - 10, 14, 4, botBg);
            MusicHudRenderer.renderRoundedBorder(context, cardX + 5, botY, cardW - 10, 14, 4, botBorder, botBorder);

            if (isPlaying) {
                int eqX = cardX + 8;
                int eqBaseY = botY + 10;
                for (int b = 0; b < 5; ++b) {
                    float wave = (float)Math.sin((double)nowMs * 0.009 + (double)b * 1.1) * 0.5f + 0.5f;
                    int barH = (int)(2.0f + wave * 7.0f);
                    MusicHudRenderer.renderRoundedRect(context, eqX + b * 4, eqBaseY - barH, 2, barH, 1, 0xFF10B981);
                }
                context.method_51433(this.field_22793, "§aВ эфире", cardX + 32, botY + 3, -1, false);
            } else {
                context.method_27534(this.field_22793, (class_2561)class_2561.method_43470("§8На паузе"), cardX + cardW / 2, botY + 3, -1);
            }
        }
    }

    private void renderNametagBadgePreview(class_332 context, int bx, int by, int maxW) {
        class_310 mc = this.field_22787;
        class_2561 playerText = mc != null && mc.field_1724 != null ? mc.field_1724.method_5477() : class_2561.method_43470("Player");
        boolean enabled = HudConfig.INSTANCE.playerNametagBadge;
        int nameW = this.field_22793.method_27525(playerText);
        int iconSize = 7;
        int padLeft = 3;
        int gap = 2;
        int padRight = 4;
        int badgeW = padLeft + iconSize + gap + nameW + padRight;
        int badgeH = 11;
        int drawX = bx + Math.max(0, (maxW - badgeW) / 2);
        int drawY = by + 1;

        context.method_51433(this.field_22793, enabled ? "§8Над головой: §aВКЛ" : "§8Над головой: §cВЫКЛ", bx + 2, drawY - 10, -1, false);

        int bgCol = enabled ? 0xCC0E111D : 0x550E111D;
        int accentCol = enabled ? 0xEE00E5CC : 0x55475569;
        int rimCol = enabled ? 0x5538BDF8 : 0x33334155;
        int textCol = enabled ? 0xFFFFFFFF : 0xFF64748B;
        int iconTint = enabled ? -1 : 0x66FFFFFF;

        context.method_25294(drawX, drawY, drawX + badgeW, drawY + badgeH, bgCol);
        context.method_25294(drawX, drawY, drawX + 2, drawY + badgeH, accentCol);
        context.method_25294(drawX, drawY, drawX + badgeW, drawY + 1, rimCol);
        context.method_25294(drawX, drawY + badgeH - 1, drawX + badgeW, drawY + badgeH, rimCol);

        context.method_25291(class_10799.field_56883, PlayerBadgeManager.MOD_ICON, drawX + padLeft, drawY + 2, 0.0f, 0.0f, iconSize, iconSize, iconSize, iconSize, iconTint);
        context.method_27535(this.field_22793, playerText, drawX + padLeft + iconSize + gap, drawY + 2, textCol);
    }

    private void renderModBrandHeader(class_332 context, int mouseX, int mouseY, long nowMs) {
        if (this.dragging || this.dragging2DSub || this.draggingConfig || this.draggingDock) {
            return;
        }
        int brandX = 4;
        int brandY = 4;
        int brandW = 168;
        int brandH = 34;
        boolean hovered = mouseX >= brandX && mouseX <= brandX + brandW && mouseY >= brandY && mouseY <= brandY + brandH;

        float pulse = (float)Math.sin((double)nowMs * 0.0035) * 0.5f + 0.5f;
        int glowAlpha = (int)(25.0f + pulse * 30.0f);
        if (hovered) {
            glowAlpha = Math.min(255, glowAlpha + 55);
        }
        MusicHudRenderer.renderRoundedRect(context, brandX - 2, brandY - 2, brandW + 4, brandH + 4, 8, glowAlpha << 24 | 0x38BDF8);
        MusicHudRenderer.renderRoundedRect(context, brandX, brandY, brandW, brandH, 7, 0xF20A0E17);
        MusicHudRenderer.renderRoundedBorder(context, brandX, brandY, brandW, brandH, 7, hovered ? 0xEE38BDF8 : 0x7738BDF8, hovered ? 0xAA9333EA : 0x44475569);
        context.method_25294(brandX + 8, brandY, brandX + brandW - 8, brandY + 1, hovered ? 0xAA38BDF8 : 0x5594A3B8);

        int iconX = brandX + 5;
        int iconY = brandY + 5;
        MusicHudRenderer.renderRoundedRect(context, iconX - 1, iconY - 1, 26, 26, 5, 0x3338BDF8);
        MusicHudRenderer.renderRoundedBorder(context, iconX - 1, iconY - 1, 26, 26, 5, 0x6638BDF8, 0x33475569);
        try {
            context.method_25291(class_10799.field_56883, MOD_ICON, iconX, iconY, 0.0f, 0.0f, 24, 24, 24, 24, 0xFFFFFFFF);
        } catch (Throwable ignored) {
            MusicHudRenderer.renderRoundedRect(context, iconX, iconY, 24, 24, 4, 0xFF38BDF8);
            context.method_51433(this.field_22793, "♫", iconX + 8, iconY + 7, -1, true);
        }

        int textX = brandX + 35;
        context.method_51433(this.field_22793, "§bMusic §fSubtitles", textX, brandY + 6, -1, true);
        if (hovered) {
            context.method_51433(this.field_22793, "§8Версия: §e2.8.1 §d[Автор ↗]", textX, brandY + 19, -1, false);
        } else {
            context.method_51433(this.field_22793, "§8Версия: §e2.8.1", textX, brandY + 19, -1, false);
        }
    }

    private void renderFloatingTooltip(class_332 context, int mouseX, int mouseY) {
        if (this.activeDropdownId != null) {
            return;
        }
        HelpEntry hovered = null;
        for (HelpEntry entry : this.helpEntries) {
            if (mouseX < entry.x || mouseX > entry.x + entry.w || mouseY < entry.y || mouseY > entry.y + entry.h) continue;
            hovered = entry;
            break;
        }
        if (hovered == null && !this.isCleanUi() && this.isInClassicViewport(mouseX, mouseY)) {
            int viewY = this.panelY + (this.dockSide != 0 ? 24 : 46);
            int viewH = this.panelHeight - (this.dockSide != 0 ? 28 : 50);
            int scrollInt = Math.round(this.classicScrollY);
            for (ClassicScrollHelpEntry entry : this.classicScrollHelpEntries) {
                int ey = viewY + entry.relY() - scrollInt;
                int clippedTop = Math.max(viewY, ey);
                int clippedBot = Math.min(viewY + viewH, ey + entry.h());
                if (clippedBot > clippedTop && mouseX >= entry.x() && mouseX <= entry.x() + entry.w() && mouseY >= clippedTop && mouseY <= clippedBot) {
                    hovered = new HelpEntry(entry.x(), ey, entry.w(), entry.h(), entry.title(), entry.description(), entry.recommendation());
                    break;
                }
            }
        }
        if (hovered == null) {
            return;
        }
        int maxW = 206;
        List<String> descLines = this.wrapText(hovered.description, maxW - 16);
        List<String> recLines = this.wrapText(hovered.recommendation, maxW - 16);
        int totalH = 24 + descLines.size() * 10 + 6 + recLines.size() * 10 + 8;
        int tipX = mouseX + 12;
        int tipY = mouseY + 12;
        if (tipX + maxW > this.field_22789 - 6) {
            tipX = mouseX - maxW - 8;
        }
        tipX = Math.max(6, Math.min(tipX, this.field_22789 - maxW - 6));
        if (tipY + totalH > this.field_22790 - 6) {
            tipY = this.field_22790 - totalH - 6;
        }
        tipY = Math.max(6, Math.min(tipY, this.field_22790 - totalH - 6));

        MusicHudRenderer.renderRoundedRect(context, tipX - 2, tipY - 2, maxW + 4, totalH + 4, 8, 0x88000000);
        MusicHudRenderer.renderRoundedRect(context, tipX, tipY, maxW, totalH, 6, 0xFF0A0D14);
        MusicHudRenderer.renderRoundedRect(context, tipX + 2, tipY + 2, maxW - 4, 16, 4, 0xCC06080D);
        MusicHudRenderer.renderRoundedBorder(context, tipX, tipY, maxW, totalH, 6, 0xFF38BDF8, 0x44334155);
        context.method_25294(tipX + 10, tipY, tipX + maxW - 10, tipY + 1, 0xFF38BDF8);
        int curY = tipY + 6;
        context.method_51433(this.field_22793, "§b" + hovered.title, tipX + 8, curY, -1, true);
        curY += 15;
        for (String line : descLines) {
            context.method_51433(this.field_22793, "§f" + line, tipX + 8, curY, -1, false);
            curY += 10;
        }
        curY += 4;
        for (String line : recLines) {
            context.method_51433(this.field_22793, "§a" + line, tipX + 8, curY, -1, false);
            curY += 10;
        }
    }

    private void renderActiveDropdown(class_332 context, int mouseX, int mouseY) {
        if (this.activeDropdownId == null || this.activeDropdownItems.isEmpty()) {
            return;
        }
        int dropX = this.activeDropdownX;
        int dropY = this.activeDropdownY;
        int dropW = this.activeDropdownW;
        int dropH = this.activeDropdownH;

        boolean cleanMode = this.isCleanUi();
        MusicHudRenderer.renderRoundedRect(context, dropX - 2, dropY - 2, dropW + 4, dropH + 4, 8, 0x66000000);
        MusicHudRenderer.renderRoundedRect(context, dropX, dropY, dropW, dropH, 6, cleanMode ? 0xFA121723 : 0xF80A0D14);
        MusicHudRenderer.renderRoundedBorder(context, dropX, dropY, dropW, dropH, 6, cleanMode ? 0x4494A3B8 : 0x9938BDF8, cleanMode ? 0x331E293B : 0x55334155);
        context.method_25294(dropX + 8, dropY, dropX + dropW - 8, dropY + 1, cleanMode ? 0x0CFFFFFF : 0x5594A3B8);

        String curSelectedKey = this.activeDropdownSelectedKey != null ? this.activeDropdownSelectedKey.get() : null;
        int startIdx = this.activeDropdownScroll;
        int endIdx = Math.min(this.activeDropdownItems.size(), startIdx + this.activeDropdownMaxVisible);
        long nowMs = System.currentTimeMillis();
        boolean hasBadge = "HUD_STYLE".equals(this.activeDropdownId) || "SUB_MODE".equals(this.activeDropdownId) || "ANIMATION".equals(this.activeDropdownId);
        boolean isProfileDrop = "PROFILE".equals(this.activeDropdownId);

        int rowH = cleanMode ? 16 : 18;
        DropdownItem hoveredItem = null;
        int hoveredItemY = 0;
        for (int i = startIdx; i < endIdx; ++i) {
            DropdownItem item = this.activeDropdownItems.get(i);
            int rowIdx = i - startIdx;
            int itemX = dropX + 3;
            int itemY = dropY + 3 + rowIdx * rowH;
            int itemW = dropW - 6;
            int itemH = rowH;

            boolean isHovered = mouseX >= itemX && mouseX <= itemX + itemW && mouseY >= itemY && mouseY <= itemY + itemH;
            if (isHovered) {
                hoveredItem = item;
                hoveredItemY = itemY;
            }
            boolean isSelected = false;
            if (curSelectedKey != null) {
                if ("ANIMATION".equals(this.activeDropdownId)) {
                    isSelected = item.key.equalsIgnoreCase(curSelectedKey) || (item.key.equals("MISIDE_FALL") && "MISIDE".equalsIgnoreCase(curSelectedKey));
                } else {
                    isSelected = item.key.equalsIgnoreCase(curSelectedKey);
                }
            }

            if (cleanMode) {
                if (isSelected) {
                    MusicHudRenderer.renderRoundedRect(context, itemX, itemY, itemW, itemH, 4, isHovered ? 0xDD1A3756 : 0xCC162E48);
                    MusicHudRenderer.renderRoundedBorder(context, itemX, itemY, itemW, itemH, 4, 0x6638BDF8, 0x4438BDF8);
                } else if (isHovered) {
                    MusicHudRenderer.renderRoundedRect(context, itemX, itemY, itemW, itemH, 4, 0xBB1E283A);
                    MusicHudRenderer.renderRoundedBorder(context, itemX, itemY, itemW, itemH, 4, 0x3894A3B8, 0x2494A3B8);
                }
            } else {
                if (isSelected) {
                    MusicHudRenderer.renderRoundedRect(context, itemX, itemY, itemW, itemH, 4, isHovered ? 0xDD112A28 : 0xCC0C2020);
                    MusicHudRenderer.renderRoundedBorder(context, itemX, itemY, itemW, itemH, 4, 0xEE10B981, 0x7738BDF8);
                    MusicHudRenderer.renderRoundedRect(context, itemX + 2, itemY + 4, 2, itemH - 8, 1, 0xFF10B981);
                } else if (isHovered) {
                    MusicHudRenderer.renderRoundedRect(context, itemX, itemY, itemW, itemH, 4, 0xDD132032);
                    MusicHudRenderer.renderRoundedBorder(context, itemX, itemY, itemW, itemH, 4, 0xAA38BDF8, 0x55334155);
                }
            }

            if (hasBadge) {
                this.renderDropdownPreviewBadge(context, this.activeDropdownId, item.key, itemX + itemW - 24, itemY + (cleanMode ? 2 : 3), 20, 12, isSelected, isHovered, nowMs);
            }

            int labelX = itemX + 8;
            int maxLblW = Math.max(24, hasBadge ? itemW - 34 : itemW - 14);
            if (isProfileDrop) {
                SettingsProfileManager.SettingsProfile profItem = SettingsProfileManager.findProfile(item.key);
                if (profItem != null) {
                    int dotRgb = profItem.accentColor & 0xFFFFFF;
                    MusicHudRenderer.renderRoundedRect(context, itemX + 7, itemY + 5, 6, 6, 3, 0xFF000000 | dotRgb);
                    MusicHudRenderer.renderRoundedBorder(context, itemX + 7, itemY + 5, 6, 6, 3, 0x55FFFFFF, 0x33FFFFFF);
                    labelX = itemX + 17;
                    maxLblW = Math.max(24, maxLblW - 10);
                }
            }
            String drawLabel = this.field_22793.method_1727(item.label) > maxLblW ? this.field_22793.method_27523(item.label, maxLblW) : item.label;
            int textColor = cleanMode
                ? (isSelected ? 0xFF7DD3FC : (isHovered ? 0xFFF8FAFC : 0xFFCBD5E1))
                : (isSelected ? 0xFF34D399 : (isHovered ? 0xFFF8FAFC : 0xFFCBD5E1));
            context.method_51433(this.field_22793, drawLabel, labelX, itemY + (cleanMode ? 4 : 5), textColor, false);
        }
        if (this.activeDropdownItems.size() > this.activeDropdownMaxVisible) {
            int scrollbarH = Math.max(12, dropH * this.activeDropdownMaxVisible / this.activeDropdownItems.size());
            int maxScroll = this.activeDropdownItems.size() - this.activeDropdownMaxVisible;
            int scrollbarY = dropY + 3 + (dropH - 6 - scrollbarH) * this.activeDropdownScroll / maxScroll;
            MusicHudRenderer.renderRoundedRect(context, dropX + dropW - 4, scrollbarY, 2, scrollbarH, 1, 0x8838BDF8);
        }
        if (hoveredItem != null && ("HUD_STYLE".equals(this.activeDropdownId) || "ANIMATION".equals(this.activeDropdownId) || "SUB_MODE".equals(this.activeDropdownId))) {
            this.renderDropdownHoverPreview(context, hoveredItem, dropX, dropY, dropW, hoveredItemY, nowMs);
        }
    }

    private static String[] getSubModePreviewDesc(String key) {
        if (key == null) {
            key = "";
        }
        String k = key.toUpperCase(Locale.ROOT);
        if (k.contains("FOLLOW")) {
            return new String[]{"§b🏃 Следует за игроком", "§73D-текст плавно летит за камерой"};
        }
        if (k.contains("3D")) {
            return new String[]{"§b☁ Парит в воздухе", "§7Объёмный 3D текст возле источника"};
        }
        if (k.contains("BLOCK")) {
            return new String[]{"§a▦ Проекция на блоки", "§7Субтитры ложатся на пол"};
        }
        if (k.contains("KARAOKE")) {
            return new String[]{"§d♫ Двухстрочное караоке", "§7Текущая строчка + следующая ниже"};
        }
        if (k.contains("BOTTOM")) {
            return new String[]{"§e📺 Нижняя панель", "§7Классическая 2D строка внизу экрана"};
        }
        if (k.contains("RANDOM")) {
            return new String[]{"§d✨ Разброс по экрану", "§7Динамическое появление слов в разных точках"};
        }
        if (k.contains("CHAT")) {
            return new String[]{"§f💬 В игровой чат", "§7Отправка строк субтитров в чат"};
        }
        return new String[]{"§c✕ Отключено", "§7Субтитры полностью скрыты"};
    }

    private void renderDropdownHoverPreview(class_332 context, DropdownItem item, int dropX, int dropY, int dropW, int itemY, long nowMs) {
        int cardW = 168;
        if ("SUB_MODE".equals(this.activeDropdownId)) {
            String title = "§a✦ Режим: §f" + item.label;
            String[] desc = getSubModePreviewDesc(item.key);
            int maxTextW = Math.max(this.field_22793.method_1727(title), Math.max(this.field_22793.method_1727(desc[0]), this.field_22793.method_1727(desc[1])));
            cardW = Math.max(cardW, maxTextW + 24);
        }
        int cardH = "HUD_STYLE".equals(this.activeDropdownId) ? 62 : ("SUB_MODE".equals(this.activeDropdownId) ? 52 : 46);
        int cardX = dropX + dropW + 6;
        if (cardX + cardW > this.field_22789 - 6) {
            cardX = dropX - cardW - 6;
        }
        if (cardX < 6) {
            cardX = 6;
        }
        int cardY = Math.max(6, Math.min(this.field_22790 - cardH - 6, itemY - 6));

        MusicHudRenderer.renderRoundedRect(context, cardX - 2, cardY - 2, cardW + 4, cardH + 4, 8, 0x66000000);
        MusicHudRenderer.renderRoundedRect(context, cardX, cardY, cardW, cardH, 6, 0xF60A0E17);
        MusicHudRenderer.renderRoundedBorder(context, cardX, cardY, cardW, cardH, 6, 0xAA38BDF8, 0x55334155);
        context.method_25294(cardX + 6, cardY, cardX + cardW - 6, cardY + 1, 0x5594A3B8);

        if ("HUD_STYLE".equals(this.activeDropdownId)) {
            context.method_51433(this.field_22793, "§b✦ Стиль: §f" + item.label, cardX + 8, cardY + 6, -1, true);
            int prevW = 86;
            int prevH = 28;
            int prevX = cardX + 8;
            int prevY = cardY + 22;
            if (item.key.contains("ISLAND")) {
                MusicHudRenderer.renderRoundedRect(context, prevX, prevY + 2, prevW, prevH - 4, (prevH - 4) / 2, 0xFF0D0F18);
                MusicHudRenderer.renderRoundedBorder(context, prevX, prevY + 2, prevW, prevH - 4, (prevH - 4) / 2, 0xAA38BDF8, 0x55334155);
                context.method_51433(this.field_22793, "§bılı §fОстров", prevX + 10, prevY + 7, -1, false);
            } else if (item.key.contains("VINYL")) {
                MusicHudRenderer.renderRoundedRect(context, prevX, prevY, prevW, prevH, 4, 0xEE111827);
                MusicHudRenderer.renderRoundedBorder(context, prevX, prevY, prevW, prevH, 4, 0xAA38BDF8, 0x55334155);
                MusicHudRenderer.renderRoundedRect(context, prevX + 4, prevY + 4, 20, 20, 10, 0xFF0A0A0A);
                MusicHudRenderer.renderRoundedBorder(context, prevX + 4, prevY + 4, 20, 20, 10, 0xFFF59E0B, 0xFF38BDF8);
                context.method_51433(this.field_22793, "§6♪ §fВинил", prevX + 28, prevY + 10, -1, false);
            } else if (item.key.contains("GLASS")) {
                MusicHudRenderer.renderRoundedRect(context, prevX, prevY, prevW, prevH, 5, 0x881E293B);
                MusicHudRenderer.renderRoundedBorder(context, prevX, prevY, prevW, prevH, 5, 0xCC38BDF8, 0x889333EA);
                context.method_51433(this.field_22793, "§d✦ §fСтекло", prevX + 8, prevY + 10, -1, false);
            } else {
                MusicHudRenderer.renderRoundedRect(context, prevX, prevY, prevW, prevH, 4, 0xEE090D16);
                MusicHudRenderer.renderRoundedBorder(context, prevX, prevY, prevW, prevH, 4, 0xAA38BDF8, 0x55334155);
                context.method_51433(this.field_22793, "§b■ §fТёмный", prevX + 8, prevY + 10, -1, false);
            }
            context.method_51433(this.field_22793, "§aЖивой вид", cardX + prevW + 14, cardY + 24, -1, false);
            context.method_51433(this.field_22793, "§7на экране", cardX + prevW + 14, cardY + 36, -1, false);
        } else if ("ANIMATION".equals(this.activeDropdownId)) {
            context.method_51433(this.field_22793, "§d✦ Анимация: §f" + item.label, cardX + 8, cardY + 6, -1, true);
            String sample = "Музыка §e♪";
            int baseAnimY = cardY + 24;
            if (item.key.contains("LINE")) {
                String plain = "Музыка ♪";
                float p = (float)(nowMs % 1400L) / 1400.0f;
                int split = Math.max(0, Math.min(plain.length(), (int)(p * (plain.length() + 1))));
                String filled = plain.substring(0, split);
                String rest = plain.substring(split);
                int fw = this.field_22793.method_1727(filled);
                context.method_51433(this.field_22793, filled, cardX + 12, baseAnimY, 0xFFFFD166, true);
                context.method_51433(this.field_22793, rest, cardX + 12 + fw, baseAnimY, 0xFF64748B, true);
                context.method_25294(cardX + 12, baseAnimY + 10, cardX + 12 + Math.max(2, fw), baseAnimY + 11, 0xFFFFD166);
            } else if (item.key.contains("EXPLOSION")) {
                float p = (float)(nowMs % 1400L) / 1400.0f;
                String plain = "Музыка";
                int cx = cardX + 16;
                for (int ci = 0; ci < plain.length(); ci++) {
                    float spread = p < 0.45f ? 0.0f : (p - 0.45f) / 0.55f;
                    int ox = Math.round(((ci - 2.5f) * 8.0f) * spread);
                    int oy = Math.round((-10.0f * spread + 16.0f * spread * spread) + ((ci & 1) == 0 ? -2.0f : 2.0f) * spread);
                    int col = p < 0.45f ? 0xFFFFFFFF : (spread < 0.35f ? 0xFFFFF7C2 : 0xFFFF5555);
                    context.method_51433(this.field_22793, String.valueOf(plain.charAt(ci)), cx + ox, baseAnimY + oy, col, true);
                    cx += this.field_22793.method_1727(String.valueOf(plain.charAt(ci)));
                }
            } else if (item.key.contains("SHAKE")) {
                long tick = nowMs / 70L;
                int jx = (int)(((tick * 37L) % 5L) - 2L);
                int jy = (int)(((tick * 73L) % 5L) - 2L);
                context.method_51433(this.field_22793, "Музыка", cardX + 11 - jx, baseAnimY + jy, 0x55FF0000, false);
                context.method_51433(this.field_22793, "Музыка", cardX + 13 + jx, baseAnimY + jy, 0x5500A9FF, false);
                context.method_51433(this.field_22793, sample, cardX + 12 + jx, baseAnimY + jy, -1, true);
                context.method_25294(cardX + 12 + jx, baseAnimY + 10 + jy, cardX + 46 + jx, baseAnimY + 11 + jy, 0xFF00E5FF);
            } else if (item.key.contains("BLUR")) {
                float p = (float)Math.sin((double)nowMs * 0.005) * 0.5f + 0.5f;
                int spread = Math.round(p * 2.5f);
                if (spread > 0) {
                    context.method_51433(this.field_22793, sample, cardX + 12 - spread, baseAnimY, 0x55FFFFFF, false);
                    context.method_51433(this.field_22793, sample, cardX + 12 + spread, baseAnimY, 0x55FFFFFF, false);
                }
                context.method_51433(this.field_22793, sample, cardX + 12, baseAnimY, -1, true);
            } else if (item.key.contains("BOUNCE")) {
                float bounce = (float)Math.abs(Math.sin((double)nowMs * 0.008)) * 6.0f;
                context.method_51433(this.field_22793, sample, cardX + 12, baseAnimY - (int)bounce, -1, true);
            } else if (item.key.contains("WAVE")) {
                String plain = "Музыка ♪";
                int curX = cardX + 12;
                for (int ci = 0; ci < plain.length(); ci++) {
                    char c = plain.charAt(ci);
                    float waveY = (float)Math.sin((double)nowMs * 0.007 + (double)ci * 0.8) * 4.0f;
                    context.method_51433(this.field_22793, String.valueOf(c), curX, baseAnimY + (int)waveY, ci == plain.length() - 1 ? 0xFFFDE047 : 0xFFFFFFFF, true);
                    curX += this.field_22793.method_1727(String.valueOf(c));
                }
            } else if (item.key.contains("POP")) {
                float s = 1.0f + (float)Math.sin((double)nowMs * 0.009) * 0.18f;
                context.method_51448().pushMatrix();
                context.method_51448().translate((float)(cardX + 36), (float)(baseAnimY + 4));
                context.method_51448().scale(s, s);
                context.method_51433(this.field_22793, sample, -24, -4, -1, true);
                context.method_51448().popMatrix();
            } else if (item.key.contains("PULSE")) {
                float p = (float)Math.sin((double)nowMs * 0.005) * 0.35f + 0.65f;
                int alpha = (int)(p * 255.0f);
                context.method_51433(this.field_22793, sample, cardX + 12, baseAnimY, alpha << 24 | 0x38BDF8, true);
            } else if (item.key.contains("SLIDE")) {
                int slide = (int)(((nowMs % 1500L) / 1500.0) * 32.0) - 16;
                context.method_51433(this.field_22793, sample, cardX + 16 + slide, baseAnimY, -1, true);
            } else if (item.key.contains("MISIDE")) {
                float fall = (float)((nowMs % 1200L) / 1200.0) * 6.0f;
                context.method_51433(this.field_22793, sample, cardX + 12, baseAnimY + (int)fall, -1, true);
            } else {
                context.method_51433(this.field_22793, sample, cardX + 12, baseAnimY, -1, true);
            }
        } else if ("SUB_MODE".equals(this.activeDropdownId)) {
            context.method_51433(this.field_22793, "§a✦ Режим: §f" + item.label, cardX + 8, cardY + 6, -1, true);
            String[] desc = getSubModePreviewDesc(item.key);
            context.method_51433(this.field_22793, desc[0], cardX + 10, cardY + 22, -1, false);
            context.method_51433(this.field_22793, desc[1], cardX + 10, cardY + 35, -1, false);
        }
    }

    private void renderDockIcon(class_332 context, int index, int cx, int cy, int col, boolean active) {
        int tint = 0xFF000000 | (col & 0xFFFFFF);
        switch (index) {
            case 0 -> {
                int dotCol = 0xCC64748B;
                for (int ry = -4; ry <= 4; ry += 4) {
                    context.method_25294(cx - 3, cy + ry - 1, cx - 1, cy + ry + 1, dotCol);
                    context.method_25294(cx + 1, cy + ry - 1, cx + 3, cy + ry + 1, dotCol);
                }
            }
            case 1 -> {
                try {
                    context.method_25291(class_10799.field_56883, ICON_HUD, cx - 5, cy - 5, 0.0f, 0.0f, 10, 10, 10, 10, tint);
                } catch (Throwable t) {
                    MusicHudRenderer.renderRoundedRect(context, cx - 5, cy - 4, 10, 8, 2, tint);
                }
            }
            case 2 -> {
                try {
                    context.method_25291(class_10799.field_56883, ICON_SUBTITLES, cx - 5, cy - 5, 0.0f, 0.0f, 10, 10, 10, 10, tint);
                } catch (Throwable t) {
                    MusicHudRenderer.renderRoundedRect(context, cx - 5, cy - 3, 10, 6, 2, tint);
                }
            }
            case 3 -> {
                MusicHudRenderer.renderRoundedRect(context, cx - 5, cy - 4, 5, 5, 2, 0xEE38BDF8);
                MusicHudRenderer.renderRoundedRect(context, cx, cy - 4, 5, 5, 2, 0xEEF43F5E);
                MusicHudRenderer.renderRoundedRect(context, cx - 3, cy, 6, 5, 2, 0xEE10B981);
                if (active) {
                    MusicHudRenderer.renderRoundedBorder(context, cx - 6, cy - 5, 12, 11, 3, 0xFFFFFFFF);
                }
            }
            case 4 -> {
                try {
                    context.method_25291(class_10799.field_56883, ICON_LIBRARY, cx - 5, cy - 5, 0.0f, 0.0f, 10, 10, 10, 10, tint);
                } catch (Throwable t) {
                    MusicHudRenderer.renderRoundedRect(context, cx - 4, cy - 4, 8, 8, 2, tint);
                }
            }
            case 5 -> {
                MusicHudRenderer.renderRoundedRect(context, cx - 5, cy - 4, 10, 8, 2, 0xEE1E293B);
                MusicHudRenderer.renderRoundedBorder(context, cx - 5, cy - 4, 10, 8, 2, active ? 0xCC38BDF8 : 0x6694A3B8);
                MusicHudRenderer.renderRoundedRect(context, cx - 3, cy - 1, 3, 3, 1, 0xFF38BDF8);
                context.method_25294(cx + 1, cy - 1, cx + 4, cy, 0xFFE2E8F0);
            }
            case 6 -> {
                try {
                    context.method_25291(class_10799.field_56883, ICON_SETTINGS, cx - 5, cy - 5, 0.0f, 0.0f, 10, 10, 10, 10, tint);
                } catch (Throwable t) {
                    MusicHudRenderer.renderRoundedRect(context, cx - 4, cy - 4, 8, 8, 3, tint);
                }
            }
            case 7 -> {
                boolean en = HudConfig.INSTANCE.enabled;
                int pBg = en ? 0xEE10B981 : 0xEE334155;
                MusicHudRenderer.renderRoundedRect(context, cx - 6, cy - 3, 12, 7, 3, pBg);
                int kx = en ? cx + 1 : cx - 5;
                MusicHudRenderer.renderRoundedRect(context, kx, cy - 2, 4, 5, 2, 0xFFFFFFFF);
            }
            case 8 -> {
                try {
                    context.method_25291(class_10799.field_56883, ICON_FAVORITE, cx - 5, cy - 5, 0.0f, 0.0f, 10, 10, 10, 10, 0xFFFBBF24);
                } catch (Throwable t) {
                    context.method_27534(this.field_22793, (class_2561)class_2561.method_43470("★"), cx, cy - 4, 0xFFFBBF24);
                }
            }
            case 9 -> {
                MusicHudRenderer.renderRoundedRect(context, cx - 6, cy - 4, 12, 9, 2, 0xEE1E293B);
                MusicHudRenderer.renderRoundedBorder(context, cx - 6, cy - 4, 12, 9, 2, 0xCCFBBF24);
                for (int kx = -4; kx <= 2; kx += 3) {
                    context.method_25294(cx + kx, cy - 2, cx + kx + 2, cy, 0xFFF8FAFC);
                }
                context.method_25294(cx - 3, cy + 1, cx + 3, cy + 3, 0xFFFBBF24);
            }
            case 10 -> {
                MusicHudRenderer.renderRoundedRect(context, cx - 5, cy - 4, 10, 8, 2, 0xEE0F1E2E);
                MusicHudRenderer.renderRoundedBorder(context, cx - 5, cy - 4, 10, 8, 2, 0xAA38BDF8);
                context.method_25294(cx - 3, cy, cx - 2, cy + 2, 0xFF38BDF8);
                context.method_25294(cx - 1, cy - 2, cx, cy + 2, 0xFF34D399);
                context.method_25294(cx + 1, cy - 1, cx + 3, cy + 2, 0xFF38BDF8);
            }
            case 11 -> {
                try {
                    context.method_25291(class_10799.field_56883, TWITCH_ICON, cx - 5, cy - 5, 0.0f, 0.0f, 10, 10, 10, 10, 0xFFFFFFFF);
                } catch (Throwable t) {
                    MusicHudRenderer.renderRoundedRect(context, cx - 4, cy - 4, 8, 8, 2, 0xFF9146FF);
                }
            }
            case 12 -> {
                MusicHudRenderer.renderRoundedRect(context, cx - 5, cy - 4, 10, 8, 2, HudConfig.INSTANCE.daEnabled ? 0xDDFA7218 : 0xDD334155);
                MusicHudRenderer.renderRoundedBorder(context, cx - 5, cy - 4, 10, 8, 2, HudConfig.INSTANCE.daEnabled ? 0xFFFBBF24 : 0x6694A3B8);
                context.method_25294(cx - 3, cy - 1, cx + 3, cy + 1, 0xFFFFFFFF);
            }
            case 13 -> {
                MusicHudRenderer.renderRoundedRect(context, cx - 5, cy - 5, 10, 10, 3, 0x55F43F5E);
                MusicHudRenderer.renderRoundedBorder(context, cx - 5, cy - 5, 10, 10, 3, 0xCCF43F5E);
                context.method_27534(this.field_22793, (class_2561)class_2561.method_43470("✕"), cx, cy - 4, 0xFFFCA5A5);
            }
        }
    }

    private void renderDropdownPreviewBadge(class_332 context, String dropdownId, String key, int bx, int by, int bw, int bh, boolean isSelected, boolean isHovered, long nowMs) {
        MusicHudRenderer.renderRoundedRect(context, bx, by, bw, bh, 3, 0xEE06080D);
        int borderCol = isSelected ? 0xAA10B981 : (isHovered ? 0xAA38BDF8 : 0x55334155);
        MusicHudRenderer.renderRoundedBorder(context, bx, by, bw, bh, 3, borderCol, borderCol);
        String k = key != null ? key.toUpperCase(java.util.Locale.ROOT) : "";
        if ("HUD_STYLE".equals(dropdownId)) {
            switch (k) {
                case "MINIMAL_DARK" -> {
                    context.method_25294(bx + 2, by + 2, bx + 3, by + bh - 2, 0xFF38BDF8);
                    MusicHudRenderer.renderRoundedRect(context, bx + 4, by + 3, 5, 6, 1, 0xFF1E293B);
                    context.method_25294(bx + 10, by + 4, bx + bw - 3, by + 5, 0xFFF8FAFC);
                    context.method_25294(bx + 10, by + 7, bx + bw - 5, by + 8, 0xFF64748B);
                }
                case "GLASS_AMBIENT" -> {
                    MusicHudRenderer.renderHorizontalAmbientGlow(context, bx + 1, by + 1, bw - 2, bh - 2, 2, 0x38BDF8, 140, bw - 3, false);
                    MusicHudRenderer.renderRoundedRect(context, bx + 3, by + 3, 5, 6, 1, 0xFF38BDF8);
                    context.method_25294(bx + 9, by + 4, bx + bw - 3, by + 5, 0xFFFFFFFF);
                }
                case "VINYL_DECK" -> {
                    MusicHudRenderer.renderRoundedRect(context, bx + 7, by + 2, 8, 8, 4, 0xFF1E293B);
                    MusicHudRenderer.renderRoundedRect(context, bx + 9, by + 4, 4, 4, 2, 0xFF38BDF8);
                    MusicHudRenderer.renderRoundedRect(context, bx + 3, by + 2, 7, 8, 1, 0xFF0F172A);
                    MusicHudRenderer.renderRoundedBorder(context, bx + 3, by + 2, 7, 8, 1, 0x8894A3B8);
                }
                case "DYNAMIC_ISLAND" -> {
                    MusicHudRenderer.renderRoundedRect(context, bx + 2, by + 3, bw - 4, bh - 6, (bh - 6) / 2, 0xFF0F172A);
                    MusicHudRenderer.renderRoundedBorder(context, bx + 2, by + 3, bw - 4, bh - 6, (bh - 6) / 2, 0xAA38BDF8);
                    MusicHudRenderer.renderRoundedRect(context, bx + 4, by + 4, 4, 4, 2, 0xFF38BDF8);
                    context.method_25294(bx + bw - 6, by + 4, bx + bw - 5, by + 8, 0xFF38BDF8);
                }
            }
        } else if ("ANIMATION".equals(dropdownId)) {
            float t = (float)(nowMs % 1000L) / 1000.0f;
            switch (k) {
                case "KARAOKE_BOUNCE" -> {
                    int lift = (int)(Math.sin(t * Math.PI) * 3.0);
                    context.method_25294(bx + 4, by + 6, bx + 7, by + 9, 0xFF64748B);
                    context.method_25294(bx + 9, by + 6 - lift, bx + 12, by + 9 - lift, 0xFF38BDF8);
                    context.method_25294(bx + 14, by + 6, bx + 17, by + 9, 0xFF64748B);
                }
                case "WAVE_FLOAT" -> {
                    for (int d = 0; d < 3; ++d) {
                        int wy = by + 5 + (int)Math.round(Math.sin((double)nowMs * 0.008 + d * 1.2) * 2.0);
                        context.method_25294(bx + 4 + d * 5, wy, bx + 7 + d * 5, wy + 2, 0xFF38BDF8);
                    }
                }
                case "ELASTIC_POP" -> {
                    int pw = 8 + (int)Math.round(Math.sin(t * Math.PI * 2.0) * 3.0);
                    MusicHudRenderer.renderRoundedRect(context, bx + (bw - pw) / 2, by + 3, pw, 6, 2, 0xFF10B981);
                }
                case "PULSE_GLOW" -> {
                    MusicHudRenderer.renderRoundedRect(context, bx + 5, by + 2, 10, 8, 4, 0x5538BDF8);
                    MusicHudRenderer.renderRoundedRect(context, bx + 7, by + 4, 6, 4, 2, 0xFFFFFFFF);
                }
                case "SLIDE_FADE" -> {
                    int sx = bx + 3 + (int)(t * 6.0f);
                    MusicHudRenderer.renderRoundedRect(context, sx, by + 4, 8, 4, 1, 0xFF38BDF8);
                }
                case "MISIDE_FALL", "MISIDE" -> {
                    int fallY = by + 2 + (int)(t * 6.0f);
                    context.method_25294(bx + 4, by + 3, bx + 7, by + 6, 0xFFF43F5E);
                    context.method_25294(bx + 9, fallY, bx + 12, fallY + 3, 0xFFEC4899);
                    context.method_25294(bx + 14, by + 7, bx + 17, by + 10, 0xFFF43F5E);
                }
                case "KARAOKE_LINE" -> {
                    int fillW = Math.max(2, (int)(t * 14.0f));
                    context.method_25294(bx + 3, by + 4, bx + 17, by + 6, 0xFF334155);
                    context.method_25294(bx + 3, by + 4, bx + 3 + fillW, by + 6, 0xFFFFD166);
                    context.method_25294(bx + 3, by + 8, bx + 3 + fillW, by + 9, 0xFF38BDF8);
                }
                case "EXPLOSION" -> {
                    int d = 1 + (int)(t * 4.0f);
                    context.method_25294(bx + 9, by + 5, bx + 11, by + 7, 0xFFFDE047);
                    context.method_25294(bx + 9 - d, by + 5 - d / 2, bx + 11 - d, by + 7 - d / 2, 0xFFFF6B35);
                    context.method_25294(bx + 9 + d, by + 5 + d / 2, bx + 11 + d, by + 7 + d / 2, 0xFFF43F5E);
                    context.method_25294(bx + 9 + d / 2, by + 5 - d, bx + 11 + d / 2, by + 7 - d, 0xFFFF9F1C);
                }
                case "KARAOKE_SHAKE" -> {
                    int j = ((int)(nowMs / 80L) & 1) == 0 ? -1 : 1;
                    context.method_25294(bx + 4, by + 4 + j, bx + 8, by + 7 + j, 0xFFFF00FF);
                    context.method_25294(bx + 10, by + 4 - j, bx + 16, by + 7 - j, 0xFF00E5FF);
                    context.method_25294(bx + 4, by + 8, bx + 16, by + 9, 0xFF38BDF8);
                }
                case "BLUR_FOCUS" -> {
                    MusicHudRenderer.renderRoundedRect(context, bx + 3, by + 3, 14, 6, 2, 0x4438BDF8);
                    MusicHudRenderer.renderRoundedRect(context, bx + 5, by + 4, 10, 4, 1, 0xFFE2E8F0);
                }
                default -> {
                    context.method_25294(bx + 5, by + 5, bx + bw - 5, by + 7, 0xFFE2E8F0);
                }
            }
        } else if ("SUB_MODE".equals(dropdownId)) {
            switch (k) {
                case "WORLD_3D" -> {
                    MusicHudRenderer.renderRoundedBorder(context, bx + 4, by + 2, 9, 6, 1, 0x8864748B);
                    MusicHudRenderer.renderRoundedRect(context, bx + 7, by + 4, 9, 6, 1, 0xCC38BDF8);
                }
                case "WORLD_FOLLOW" -> {
                    MusicHudRenderer.renderRoundedRect(context, bx + 4, by + 5, 4, 5, 1, 0xFF38BDF8);
                    MusicHudRenderer.renderRoundedRect(context, bx + 9, by + 3, 8, 5, 1, 0xFFE2E8F0);
                    context.method_25294(bx + 10, by + 9, bx + 16, by + 10, 0xAA00F5D4);
                }
                case "WORLD_BLOCK" -> {
                    MusicHudRenderer.renderRoundedRect(context, bx + 4, by + 6, 12, 4, 1, 0xFF334155);
                    context.method_25294(bx + 5, by + 4, bx + 15, by + 6, 0xFF10B981);
                }
                case "HUD_BOTTOM" -> {
                    context.method_25294(bx + 4, by + bh - 4, bx + bw - 4, by + bh - 2, 0xFF38BDF8);
                }
                case "KARAOKE" -> {
                    context.method_25294(bx + 3, by + 4, bx + bw - 3, by + 6, 0xFFFFD166);
                    context.method_25294(bx + 5, by + 8, bx + bw - 5, by + 9, 0xAA94A3B8);
                }
                case "SCREEN_RANDOM" -> {
                    context.method_25294(bx + 3, by + 3, bx + 7, by + 5, 0xFF38BDF8);
                    context.method_25294(bx + 11, by + 7, bx + 16, by + 9, 0xFF10B981);
                    context.method_25294(bx + 6, by + 8, bx + 9, by + 10, 0xFFFBBF24);
                }
                case "CHAT" -> {
                    MusicHudRenderer.renderRoundedRect(context, bx + 3, by + 3, 10, 6, 2, 0xFF38BDF8);
                    context.method_25294(bx + 4, by + 9, bx + 6, by + 10, 0xFF38BDF8);
                }
                case "OFF" -> {
                    MusicHudRenderer.renderRoundedRect(context, bx + 6, by + 3, 8, 6, 2, 0xCCF43F5E);
                }
            }
        }
    }

    private void renderLiveHudPreview(class_332 context, int mouseX, int mouseY) {
        boolean isHovered = mouseX >= this.hudX && mouseX <= this.hudX + this.hudWidth && mouseY >= this.hudY && mouseY <= this.hudY + this.hudHeight;
        int borderColor = this.dragging ? -13312 : (isHovered ? -301931009 : 0x44FFFFFF);
        float scale = class_3532.method_15363(HudConfig.INSTANCE.hudScale, 0.2f, 4.0f);
        int baseW = HudConfig.INSTANCE.getHudBaseWidth();
        int baseH = HudConfig.INSTANCE.getHudBaseHeight();
        int r = "DYNAMIC_ISLAND".equalsIgnoreCase(HudConfig.INSTANCE.hudStyle) ? baseH / 2 : class_3532.method_15340(HudConfig.INSTANCE.cornerRadius, 0, 20);
        MusicHudRenderer.renderRoundedBorder(context, this.hudX - 2, this.hudY - 2, this.hudWidth + 4, this.hudHeight + 4, Math.min(28, (int)((float)r * scale) + 2), borderColor, borderColor);
        context.method_51448().pushMatrix();
        context.method_51448().translate((float)this.hudX, (float)this.hudY);
        context.method_51448().scale(scale, scale);
        boolean mirror = HudConfig.INSTANCE.autoAdaptLayout && this.hudX < this.field_22789 / 2;
        MusicHudRenderer.renderStylePreview(context, this.field_22793, baseW, baseH, mirror);
        if (HudConfig.INSTANCE.subtitlesEnabled) {
            String fullText = "§e⚠ §fСубтитры не сходятся §c✕";
            int textW = this.field_22793.method_1727(fullText);
            int btnW = textW + 14;
            int btnH = 15;
            int btnX = mirror ? 4 : baseW - 4 - btnW;
            int btnY = baseH + 4;
            MusicHudRenderer.renderRoundedRect(context, btnX, btnY, btnW, btnH, 5, 0xCC120A0E);
            MusicHudRenderer.renderRoundedBorder(context, btnX, btnY, btnW, btnH, 5, 0xFFEE5253, 0xFFEE5253);
            int textStartX = btnX + (btnW - textW) / 2;
            int textStartY = btnY + (btnH - 9) / 2;
            context.method_51433(this.field_22793, fullText, textStartX, textStartY, -1, true);
        }
        context.method_51448().popMatrix();
    }

    private void renderLiveSubtitlePreview(class_332 context, int mouseX, int mouseY) {
        boolean isHovered;
        String previewText = "Предпросмотр субтитров песни ♪";
        String font = HudConfig.INSTANCE.subtitlesFont;
        boolean isCustom = CustomFontManager.isCustomFont(font);
        boolean isDefaultFont = !isCustom && (font == null || font.isEmpty() || "default".equalsIgnoreCase(font) || "minecraft:default".equalsIgnoreCase(font) || "minecraft".equalsIgnoreCase(font));
        boolean isRuneFont = !isCustom && (font != null && (font.contains("alt") || font.contains("illager")));

        String fontName = font != null ? font.trim() : "default";
        int textW = 0;
        int textH = 9;
        for (int i = 0; i < previewText.length(); ++i) {
            char c = previewText.charAt(i);
            if (isCustom) {
                CustomFontManager.CustomGlyph g = CustomFontManager.getGlyph(font, c);
                textW += (g != null ? Math.max(1, Math.round(g.advance)) : 6);
            } else if (isDefaultFont) {
                textW += this.field_22793.method_1727(LyricsRenderer.singleCharString(c));
            } else {
                String renderStr = isRuneFont ? LyricsRenderer.transliterateForRune(c) : LyricsRenderer.singleCharString(c);
                if (renderStr.isEmpty()) renderStr = " ";
                net.minecraft.class_5250 charComp = LyricsRenderer.getCachedStyledChar(fontName, renderStr);
                textW += this.field_22793.method_27525(charComp);
            }
        }
        float subScale = class_3532.method_15363(HudConfig.INSTANCE.subtitlesScale, 0.5f, 3.0f);
        boolean isKaraoke = "KARAOKE".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesMode);
        String nextPreview = "Следующая строчка караоке ♪";
        int nextTextW = isKaraoke ? Math.round((float)this.field_22793.method_1727(nextPreview) * 0.80f) : 0;
        int effectiveW = Math.max(textW, nextTextW);
        int effectiveH = isKaraoke ? (textH + 14) : textH;
        int subCenterX = (int)((double)this.field_22789 * HudConfig.INSTANCE.sub2DPositionX);
        int subCenterY = (int)((double)this.field_22790 * HudConfig.INSTANCE.sub2DPositionY);
        int padX = 10;
        int padY = 6;
        int boxW = (int)((float)(effectiveW + padX * 2) * subScale);
        int boxH = (int)((float)(effectiveH + padY * 2) * subScale);
        int boxX = subCenterX - boxW / 2;
        int boxY = subCenterY - boxH / 2;
        this.subPreviewW = boxW;
        this.subPreviewH = boxH;
        boolean bl = isHovered = mouseX >= boxX && mouseX <= boxX + boxW && mouseY >= boxY && mouseY <= boxY + boxH;
        int borderColor = this.dragging2DSub ? -22016 : (isHovered ? -1442809089 : 1140882175);
        MusicHudRenderer.renderRoundedBorder(context, boxX - 2, boxY - 2, boxW + 4, boxH + 4, 6, borderColor, borderColor);
        if (this.dragging2DSub) {
            boolean isCentered = Math.abs(subCenterX - this.field_22789 / 2) < 2;
            int px = (int)(HudConfig.INSTANCE.sub2DPositionX * 100.0);
            int py = (int)(HudConfig.INSTANCE.sub2DPositionY * 100.0);
            String coordText = (isCentered ? "§a✦ По центру §7(X: " : "§e✦ X: ") + px + "%, Y: " + py + "%";
            context.method_27534(this.field_22793, (class_2561)class_2561.method_43470(coordText), subCenterX, Math.max(16, boxY - 14), -1);
        }
        context.method_51448().pushMatrix();
        long subNow = System.currentTimeMillis();
        float breathY = (float)Math.sin((double)subNow / 520.0) * 1.8f;
        float driftX = (float)Math.cos((double)subNow / 840.0) * 1.0f;
        context.method_51448().translate((float)subCenterX + driftX, (float)subCenterY + breathY);
        context.method_51448().scale(subScale, subScale);
        int startX = -textW / 2;
        int startY = -effectiveH / 2;
        if (HudConfig.INSTANCE.subtitlesBgEnabled) {
            int bgAlpha = (int)(HudConfig.INSTANCE.subtitlesBgAlpha * 255.0f);
            int bgColor = bgAlpha << 24 | HudConfig.INSTANCE.subtitlesBgColor & 0xFFFFFF;
            MusicHudRenderer.renderRoundedRect(context, -effectiveW / 2 - padX, startY - padY, effectiveW + padX * 2, effectiveH + padY * 2, HudConfig.INSTANCE.subtitlesBgRadius, bgColor);
        }
        int textColor = 0xFF000000 | HudConfig.INSTANCE.subtitlesColor & 0xFFFFFF;
        int curDrawX = startX;
        for (int i = 0; i < previewText.length(); ++i) {
            char c = previewText.charAt(i);
            int charW;
            CustomFontManager.CustomGlyph g = isCustom ? CustomFontManager.getGlyph(font, c) : null;
            net.minecraft.class_5250 charComp = null;
            String renderStr = isRuneFont ? LyricsRenderer.transliterateForRune(c) : LyricsRenderer.singleCharString(c);
            if (renderStr.isEmpty()) renderStr = " ";

            if (isCustom) {
                charW = g != null ? Math.max(1, Math.round(g.advance)) : 6;
            } else if (isDefaultFont) {
                charW = this.field_22793.method_1727(renderStr);
            } else {
                charComp = LyricsRenderer.getCachedStyledChar(fontName, renderStr);
                charW = this.field_22793.method_27525(charComp);
            }

            if (HudConfig.INSTANCE.subtitlesTextShadow) {
                int shadowColor = 0x9005060A;
                if (isCustom && g != null) {
                    CustomFontManager.drawGlyph2D(context, g, curDrawX + 1, startY + 1, shadowColor);
                } else if (isDefaultFont) {
                    context.method_51433(this.field_22793, renderStr, curDrawX + 1, startY + 1, shadowColor, false);
                } else if (charComp != null) {
                    context.method_51439(this.field_22793, charComp, curDrawX + 1, startY + 1, shadowColor, false);
                }
            }

            if (isCustom && g != null) {
                CustomFontManager.drawGlyph2D(context, g, curDrawX, startY, textColor);
            } else if (isDefaultFont) {
                context.method_51433(this.field_22793, renderStr, curDrawX, startY, textColor, false);
            } else if (charComp != null) {
                context.method_51439(this.field_22793, charComp, curDrawX, startY, textColor, false);
            }
            curDrawX += charW;
        }
        if (isKaraoke) {
            int nextRawW = this.field_22793.method_1727(nextPreview);
            context.method_51448().pushMatrix();
            context.method_51448().translate(0.0f, (float)(startY + textH + 5));
            context.method_51448().scale(0.80f, 0.80f);
            context.method_51433(this.field_22793, nextPreview, -nextRawW / 2, 0, 0x8894A3B8, HudConfig.INSTANCE.subtitlesTextShadow);
            context.method_51448().popMatrix();
        }
        context.method_51448().popMatrix();
    }

    private void triggerNiaEasterEgg(int originX, int originY) {
        String msg;
        ++this.niaEasterEggClicks;
        this.lastNiaClickTime = System.currentTimeMillis();
        this.screenShake = 3.2f;
        Random r = new Random();
        int count = this.niaEasterEggClicks % 10 == 0 ? 80 : 36;
        for (int i = 0; i < count; ++i) {
            float angle = (float)((double)r.nextFloat() * Math.PI * 2.0);
            float speed = 1.8f + r.nextFloat() * (this.niaEasterEggClicks % 10 == 0 ? 6.5f : 4.2f);
            float vx = (float)Math.cos(angle) * speed;
            float vy = (float)Math.sin(angle) * speed - 1.6f;
            String sym = switch (r.nextInt(6)) {
                case 0 -> "❤";
                case 1 -> "✦";
                case 2 -> "🌸";
                case 3 -> "★";
                case 4 -> "♪";
                default -> "♫";
            };
            int col = switch (r.nextInt(6)) {
                case 0 -> -49023;
                case 1 -> -10496;
                case 2 -> -16718337;
                case 3 -> -2080517;
                case 4 -> -32597;
                default -> -16711809;
            };
            int life = 35 + r.nextInt(35);
            this.easterEggParticles.add(new EasterEggParticle(originX, originY, vx, vy, col, sym, life));
        }
        try {
            if (this.field_22787 != null && this.field_22787.method_1483() != null) {
                float pitch = 1.0f + (float)(this.niaEasterEggClicks % 8) * 0.12f;
                this.field_22787.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)((class_3414)class_3417.field_14793.comp_349()), pitch, 0.9f));
            }
        }
        catch (Exception ignored) {
        }
        if (this.niaEasterEggClicks % 10 == 0) {
            msg = "§6✨ МАКСИМАЛЬНАЯ СИЛА ВДОХНОВЕНИЯ НИИ! 🌸👑❤";
        } else {
            msg = switch (this.niaEasterEggClicks % 5) {
                case 1 -> "§d❤ Автор мода: Ния (Nia_Teppelin_0) ✦";
                case 2 -> "§b✦ «Музыка должна звучать красиво» — Ния ♫";
                case 3 -> "§e🌸 Секретный режим Нии активирован! ✨";
                case 4 -> "§d👑 Спасибо за то, что ты делаешь, Ния! ❤";
                default -> "§a✦ Заряд вдохновения Нии: §e" + this.niaEasterEggClicks * 100 + "% §d❤";
            };
        }
        this.triggerFeedback(msg, this.niaEasterEggClicks % 10 == 0 ? -10496 : 16728193);
    }

    public boolean method_25402(class_11909 click, boolean bl) {
        int mx = (int)click.comp_4798();
        int my = (int)click.comp_4799();
        if (CustomBackgroundManager.INSTANCE.isAlertActive()) {
            this.handleAlertModalClick(mx, my);
            return true;
        }
        if (this.activeDropdownId != null) {
            if (mx >= this.activeDropdownX && mx <= this.activeDropdownX + this.activeDropdownW &&
                my >= this.activeDropdownY && my <= this.activeDropdownY + this.activeDropdownH) {
                int relY = my - (this.activeDropdownY + 3);
                int rowH = this.isCleanUi() ? 16 : 18;
                if (relY >= 0 && relY < this.activeDropdownMaxVisible * rowH) {
                    int rowIdx = relY / rowH;
                    int actualIdx = this.activeDropdownScroll + rowIdx;
                    if (actualIdx >= 0 && actualIdx < this.activeDropdownItems.size()) {
                        DropdownItem chosen = this.activeDropdownItems.get(actualIdx);
                        Consumer<String> cb = this.activeDropdownCallback;
                        this.closeDropdown();
                        this.playSound(class_3417.field_14709, 1.25f, 0.8f);
                        if (cb != null) {
                            cb.accept(chosen.key);
                        }
                    }
                }
                return true;
            }
            int ddBtnH = this.isCleanUi() ? 18 : 19;
            if (mx >= this.activeDropdownX && mx <= this.activeDropdownX + this.activeDropdownW &&
                my >= this.activeDropdownBtnY && my <= this.activeDropdownBtnY + ddBtnH + 1) {
                this.closeDropdown();
                this.playSound(class_3417.field_14709, 1.0f, 0.8f);
                this.buildTabWidgets();
                return true;
            }
            this.closeDropdown();
            this.buildTabWidgets();
            return true;
        }
        if (this.isCleanUi()) {
            int px = this.panelX;
            int py = this.panelY;
            int sbW = this.cleanSidebarW;
            int hdrH = this.cleanHeaderH;
            if (!this.dragging && !this.dragging2DSub && !this.draggingConfig
                && mx >= px && mx < px + sbW && my >= py && my < py + hdrH) {
                if (this.field_22787 != null) {
                    this.playSound(class_3417.field_14709, 1.2f, 0.8f);
                    this.field_22787.method_1507((class_437)new NiaAuthorScreen(this));
                    return true;
                }
            }
            int viewX = px + sbW + 1;
            int viewW = this.panelWidth - sbW - 2;
            int headerDragRight = px + this.panelWidth - 76;
            if (mx >= viewX && mx < headerDragRight && my >= py && my <= py + hdrH) {
                this.draggingConfig = true;
                this.dragConfigOffsetX = mx - px;
                this.dragConfigOffsetY = my - py;
                return true;
            }
            if (this.cleanMaxScroll > 0 && this.cleanScrollbarTrackH > 0
                && mx >= viewX + viewW - 8 && mx <= viewX + viewW
                && my >= this.cleanScrollbarTrackY && my <= this.cleanScrollbarTrackY + this.cleanScrollbarTrackH) {
                this.draggingCleanScrollbar = true;
                float frac = class_3532.method_15363((float)(my - this.cleanScrollbarTrackY) / (float)Math.max(1, this.cleanScrollbarTrackH), 0.0f, 1.0f);
                this.cleanScrollTargetY = frac * (float)this.cleanMaxScroll;
                this.cleanScrollY = this.cleanScrollTargetY;
                this.syncCleanScrollPositions();
                return true;
            }
            if (this.currentTab == 2 && this.paletteColorWheel != null && this.isInCleanViewport(mx, my) && this.paletteColorWheel.mouseClicked(mx, my)) {
                return true;
            }
            boolean inVp = this.isInCleanViewport(mx, my);
            if (!inVp) {
                for (CleanScrollWidget entry : this.cleanScrollWidgets) {
                    entry.widget().field_22763 = false;
                }
            }
            boolean widgetHandled = super.method_25402(click, bl);
            if (this.isCleanUi()) {
                this.syncCleanScrollPositions();
            }
            if (widgetHandled) {
                return true;
            }
            if (this.cleanProfileNameField != null && this.cleanProfileNameField.method_25370()) {
                this.cleanProfileNameField.method_25365(false);
                this.method_25395(null);
            }
            if (this.isInCleanWindow(mx, my)) {
                return true;
            }
            if (mx >= this.hudX && mx <= this.hudX + this.hudWidth && my >= this.hudY && my <= this.hudY + this.hudHeight) {
                this.dragging = true;
                this.hudPositionDirty = true;
                this.dragOffsetX = mx - this.hudX;
                this.dragOffsetY = my - this.hudY;
                return true;
            }
            if (HudEditScreen.is2DSubtitleMode()) {
                int subCenterX = (int)((double)this.field_22789 * HudConfig.INSTANCE.sub2DPositionX);
                int subCenterY = (int)((double)this.field_22790 * HudConfig.INSTANCE.sub2DPositionY);
                int boxX = subCenterX - this.subPreviewW / 2;
                int boxY = subCenterY - this.subPreviewH / 2;
                if (mx >= boxX && mx <= boxX + this.subPreviewW && my >= boxY && my <= boxY + this.subPreviewH) {
                    this.dragging2DSub = true;
                    this.dragSubOffsetX = mx - subCenterX;
                    this.dragSubOffsetY = my - subCenterY;
                    return true;
                }
            }
            return false;
        }
        if (!this.dragging && !this.dragging2DSub && !this.draggingConfig && !this.draggingDock) {
            int brandX = 4;
            int brandY = 4;
            int brandW = 168;
            int brandH = 34;
            if (mx >= brandX && mx <= brandX + brandW && my >= brandY && my <= brandY + brandH) {
                if (this.field_22787 != null) {
                    this.playSound(class_3417.field_14709, 1.2f, 0.8f);
                    this.field_22787.method_1507((class_437)new NiaAuthorScreen(this));
                    return true;
                }
            }
        }
        if (this.dockSide != 0) {
            if (mx >= this.dockX && mx <= this.dockX + this.dockW && my >= this.dockY && my <= this.dockY + this.dockH) {
                int slotH = Math.max(13, Math.min(16, (this.dockH - 6) / DOCK_ICONS.length));
                int startSlotY = this.dockY + (this.dockH - DOCK_ICONS.length * slotH) / 2;
                if (my < startSlotY) {
                    this.draggingDock = true;
                    this.dragDockStartX = mx;
                    this.dragDockStartY = my;
                    return true;
                }
                if (my >= startSlotY + DOCK_ICONS.length * slotH) {
                    return true;
                }
                int iconIdx = (my - startSlotY) / slotH;
                if (iconIdx == 0) {
                    this.draggingDock = true;
                    this.dragDockStartX = mx;
                    this.dragDockStartY = my;
                    return true;
                } else if (iconIdx >= 1 && iconIdx <= 6) {
                    int targetTab = iconIdx - 1;
                    if (this.currentTab == targetTab && this.flyoutOpen) {
                        this.flyoutOpen = false;
                    } else {
                        if (this.currentTab != targetTab) {
                            this.classicScrollY = 0.0f;
                            this.classicScrollTargetY = 0.0f;
                        }
                        this.currentTab = targetTab;
                        this.flyoutOpen = true;
                    }
                    this.screenShake = 0.0f;
                    this.tabSwitchStartTime = System.currentTimeMillis();
                    if (targetTab == 2 && this.paletteColorWheel != null) {
                        this.paletteColorWheel.setColorFromRgb(this.getCurrentTargetColor());
                    }
                    this.playSound(class_3417.field_14709, 1.2f, 0.8f);
                    this.buildTabWidgets();
                    return true;
                } else if (iconIdx == 7) {
                    HudConfig.INSTANCE.enabled = !HudConfig.INSTANCE.enabled;
                    this.screenShake = 0.0f;
                    this.playSound((class_6880<class_3414>)(HudConfig.INSTANCE.enabled ? class_3417.field_15015 : class_3417.field_14624), 1.2f, 0.8f);
                    HudConfig.save();
                    this.triggerFeedback(HudConfig.INSTANCE.enabled ? "§aМод включен" : "§cМод выключен", HudConfig.INSTANCE.enabled ? 58879 : 0xFF5F56);
                    this.buildTabWidgets();
                    return true;
                } else if (iconIdx == 8) {
                    if (this.field_22787 != null) {
                        this.field_22787.method_1507((class_437)new FavoritesScreen(this));
                    }
                    return true;
                } else if (iconIdx == 9) {
                    if (this.field_22787 != null) {
                        this.field_22787.method_1507((class_437)new KeybindSetupScreen(this));
                    }
                    return true;
                } else if (iconIdx == 10) {
                    if (this.field_22787 != null) {
                        this.field_22787.method_1507((class_437)new SystemDiagnosticsScreen(this, new KeybindSetupScreen(this)));
                    }
                    return true;
                } else if (iconIdx == 11) {
                    if (this.field_22787 != null) {
                        this.field_22787.method_1507((class_437)new TwitchSettingsScreen(this));
                    }
                    return true;
                } else if (iconIdx == 12) {
                    if (this.field_22787 != null) {
                        this.field_22787.method_1507((class_437)new DonationAlertsSettingsScreen(this));
                    }
                    return true;
                } else if (iconIdx == 13) {
                    this.method_25419();
                    return true;
                }
            }
            if (this.flyoutOpen) {
                int flyoutHeaderH = 22;
                int buttonsLeftLimit = this.panelX + this.panelWidth - 64;
                if (mx >= this.panelX && mx < buttonsLeftLimit && my >= this.panelY && my <= this.panelY + flyoutHeaderH) {
                    this.draggingConfig = true;
                    this.dragConfigOffsetX = mx - this.panelX;
                    this.dragConfigOffsetY = my - this.panelY;
                    return true;
                }
            }
        }
        if (this.dockSide == 0) {
            int headerH = 24;
            int buttonsLeftLimit = this.panelX + this.panelWidth - 216;
            if (mx >= this.panelX && mx < buttonsLeftLimit && my >= this.panelY && my <= this.panelY + headerH) {
                this.draggingConfig = true;
                this.dragConfigOffsetX = mx - this.panelX;
                this.dragConfigOffsetY = my - this.panelY;
                return true;
            }
        }
        if (this.dockSide == 0 || this.flyoutOpen) {
            int viewX = this.panelX + 6;
            int viewW = this.panelWidth - 12;
            if (this.classicMaxScroll > 0 && this.classicScrollbarTrackH > 0
                && mx >= viewX + viewW - 8 && mx <= viewX + viewW
                && my >= this.classicScrollbarTrackY && my <= this.classicScrollbarTrackY + this.classicScrollbarTrackH) {
                this.draggingClassicScrollbar = true;
                float frac = class_3532.method_15363((float)(my - this.classicScrollbarTrackY) / (float)Math.max(1, this.classicScrollbarTrackH), 0.0f, 1.0f);
                this.classicScrollTargetY = frac * (float)this.classicMaxScroll;
                this.classicScrollY = this.classicScrollTargetY;
                this.syncClassicScrollPositions();
                return true;
            }
        }
        if (this.currentTab == 2 && this.paletteColorWheel != null && (this.dockSide == 0 || this.flyoutOpen) && this.isInClassicViewport(mx, my) && this.paletteColorWheel.mouseClicked(mx, my)) {
            return true;
        }
        boolean inClassicVp = this.isInClassicViewport(mx, my);
        if (!inClassicVp) {
            for (ClassicScrollWidget entry : this.classicScrollWidgets) {
                entry.widget().field_22763 = false;
            }
        }
        boolean classicWidgetHandled = super.method_25402(click, bl);
        if (!this.isCleanUi()) {
            this.syncClassicScrollPositions();
        }
        if (classicWidgetHandled) {
            return true;
        }
        if (this.cleanProfileNameField != null && this.cleanProfileNameField.method_25370()) {
            this.cleanProfileNameField.method_25365(false);
            this.method_25395(null);
        }
        if (this.isInClassicPanelOrDock(mx, my)) {
            return true;
        }
        if (mx >= this.hudX && mx <= this.hudX + this.hudWidth && my >= this.hudY && my <= this.hudY + this.hudHeight) {
            this.dragging = true;
            this.hudPositionDirty = true;
            this.dragOffsetX = mx - this.hudX;
            this.dragOffsetY = my - this.hudY;
            return true;
        }
        boolean is2DSub = HudEditScreen.is2DSubtitleMode();
        if (is2DSub) {
            int subCenterX = (int)((double)this.field_22789 * HudConfig.INSTANCE.sub2DPositionX);
            int subCenterY = (int)((double)this.field_22790 * HudConfig.INSTANCE.sub2DPositionY);
            int boxX = subCenterX - this.subPreviewW / 2;
            int boxY = subCenterY - this.subPreviewH / 2;
            if (mx >= boxX && mx <= boxX + this.subPreviewW && my >= boxY && my <= boxY + this.subPreviewH) {
                this.dragging2DSub = true;
                this.dragSubOffsetX = mx - subCenterX;
                this.dragSubOffsetY = my - subCenterY;
                return true;
            }
        }
        return false;
    }

    public boolean method_25403(class_11909 click, double deltaX, double deltaY) {
        int mx = (int)click.comp_4798();
        int my = (int)click.comp_4799();
        if (this.isCleanUi() && this.draggingCleanScrollbar && this.cleanMaxScroll > 0) {
            float frac = class_3532.method_15363((float)(my - this.cleanScrollbarTrackY) / (float)Math.max(1, this.cleanScrollbarTrackH), 0.0f, 1.0f);
            this.cleanScrollTargetY = frac * (float)this.cleanMaxScroll;
            this.cleanScrollY = this.cleanScrollTargetY;
            this.syncCleanScrollPositions();
            return true;
        }
        if (!this.isCleanUi() && this.draggingClassicScrollbar && this.classicMaxScroll > 0) {
            float frac = class_3532.method_15363((float)(my - this.classicScrollbarTrackY) / (float)Math.max(1, this.classicScrollbarTrackH), 0.0f, 1.0f);
            this.classicScrollTargetY = frac * (float)this.classicMaxScroll;
            this.classicScrollY = this.classicScrollTargetY;
            this.syncClassicScrollPositions();
            return true;
        }
        if (this.draggingDock) {
            if (this.dockSide == 1 && mx > 38) {
                this.undockToFloating(mx, my);
                this.draggingConfig = true;
                this.dragConfigOffsetX = this.panelWidth / 2;
                this.dragConfigOffsetY = 14;
                return true;
            } else if (this.dockSide == 2 && mx < this.field_22789 - 38) {
                this.undockToFloating(mx, my);
                this.draggingConfig = true;
                this.dragConfigOffsetX = this.panelWidth / 2;
                this.dragConfigOffsetY = 14;
                return true;
            }
            return true;
        }
        if (this.draggingConfig) {
            if (this.dockSide != 0) {
                if (this.dockSide == 1 && mx > this.dockW + 55) {
                    this.undockToFloating(mx, my);
                    this.dragConfigOffsetX = this.panelWidth / 2;
                    this.dragConfigOffsetY = 14;
                    return true;
                } else if (this.dockSide == 2 && mx < this.field_22789 - this.dockW - 55) {
                    this.undockToFloating(mx, my);
                    this.dragConfigOffsetX = this.panelWidth / 2;
                    this.dragConfigOffsetY = 14;
                    return true;
                }
            } else {
                int newX = mx - this.dragConfigOffsetX;
                int newY = my - this.dragConfigOffsetY;
                newX = Math.max(0, Math.min(newX, this.field_22789 - this.panelWidth));
                newY = Math.max(0, Math.min(newY, this.field_22790 - this.panelHeight));
                if (newX != this.panelX || newY != this.panelY) {
                    this.panelX = newX;
                    this.panelY = newY;
                    if (!this.isCleanUi()) {
                        this.initColorWheels();
                    }
                    this.buildTabWidgets();
                }
                return true;
            }
        }
        if (this.currentTab == 2 && this.paletteColorWheel != null && (this.isCleanUi() || this.dockSide == 0 || this.flyoutOpen) && this.paletteColorWheel.mouseDragged(mx, my)) {
            return true;
        }
        if (this.dragging) {
            this.hudPositionDirty = true;
            this.hudX = mx - this.dragOffsetX;
            this.hudY = my - this.dragOffsetY;
            this.hudX = Math.max(0, Math.min(this.hudX, this.field_22789 - this.hudWidth));
            this.hudY = Math.max(0, Math.min(this.hudY, this.field_22790 - this.hudHeight));
            int snapThreshold = 15;
            if (this.hudX < snapThreshold) {
                this.hudX = 0;
            }
            if (this.field_22789 - (this.hudX + this.hudWidth) < snapThreshold) {
                this.hudX = this.field_22789 - this.hudWidth;
            }
            if (this.hudY < snapThreshold) {
                this.hudY = 0;
            }
            if (this.field_22790 - (this.hudY + this.hudHeight) < snapThreshold) {
                this.hudY = this.field_22790 - this.hudHeight;
            }
            return true;
        }
        boolean is2DBottom = HudEditScreen.is2DSubtitleMode();
        if (this.dragging2DSub && is2DBottom) {
            int newCenterX = mx - this.dragSubOffsetX;
            int newCenterY = my - this.dragSubOffsetY;
            if (Math.abs(newCenterX - this.field_22789 / 2) < 16) {
                newCenterX = this.field_22789 / 2;
            }
            HudConfig.INSTANCE.sub2DPositionX = class_3532.method_15350((double)newCenterX / (double)this.field_22789, 0.05, 0.95);
            HudConfig.INSTANCE.sub2DPositionY = class_3532.method_15350((double)newCenterY / (double)this.field_22790, 0.05, 0.95);
            return true;
        }
        return super.method_25403(click, deltaX, deltaY);
    }

    public boolean method_25406(class_11909 click) {
        if (this.draggingCleanScrollbar) {
            this.draggingCleanScrollbar = false;
            return true;
        }
        if (this.draggingClassicScrollbar) {
            this.draggingClassicScrollbar = false;
            return true;
        }
        if (this.draggingDock) {
            this.draggingDock = false;
            return true;
        }
        if (this.draggingConfig) {
            this.draggingConfig = false;
            if (!this.isCleanUi() && this.dockSide == 0) {
                if (this.panelX <= 28) {
                    this.dockTo(1);
                    return true;
                } else if (this.panelX + this.panelWidth >= this.field_22789 - 28) {
                    this.dockTo(2);
                    return true;
                }
            }
            return true;
        }
        if (this.currentTab == 2 && this.paletteColorWheel != null) {
            boolean wasWheelDragging = this.paletteColorWheel.isDragging();
            this.paletteColorWheel.mouseReleased();
            if (wasWheelDragging) {
                HudConfig.save();
            }
        }
        if (this.dragging) {
            this.dragging = false;
            HudConfig.INSTANCE.setFromAbsolute(this.hudX, this.hudY, this.field_22789, this.field_22790, this.hudWidth, this.hudHeight);
            this.hudPositionDirty = false;
            HudConfig.save();
            return true;
        }
        if (this.dragging2DSub) {
            this.dragging2DSub = false;
            HudConfig.save();
            return true;
        }
        return super.method_25406(click);
    }

    public boolean method_25421() {
        return false;
    }

    public void method_25419() {
        this.closeDropdown();
        if (this.hudPositionDirty) {
            HudConfig.INSTANCE.setFromAbsolute(this.hudX, this.hudY, this.field_22789, this.field_22790, this.hudWidth, this.hudHeight);
            this.hudPositionDirty = false;
        }
        HudConfig.save();
        if (this.field_22787 != null) {
            this.field_22787.method_1507(this.parent);
        } else {
            super.method_25419();
        }
    }

    public boolean method_25404(class_11908 input) {
        if (input.comp_4795() == 256 && this.activeDropdownId != null) {
            this.closeDropdown();
            this.buildTabWidgets();
            return true;
        }
        if (input.comp_4795() == 256 && this.cleanProfileNameField != null && this.cleanProfileNameField.method_25370()) {
            this.cleanProfileNameField.method_25365(false);
            this.method_25395(null);
            return true;
        }
        return super.method_25404(input);
    }

    public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.activeDropdownId != null) {
            int mx = (int)mouseX;
            int my = (int)mouseY;
            if (mx >= this.activeDropdownX && mx <= this.activeDropdownX + this.activeDropdownW &&
                my >= this.activeDropdownY && my <= this.activeDropdownY + this.activeDropdownH) {
                int maxScroll = Math.max(0, this.activeDropdownItems.size() - this.activeDropdownMaxVisible);
                if (maxScroll > 0) {
                    if (verticalAmount > 0) {
                        this.activeDropdownScroll = Math.max(0, this.activeDropdownScroll - 1);
                    } else if (verticalAmount < 0) {
                        this.activeDropdownScroll = Math.min(maxScroll, this.activeDropdownScroll + 1);
                    }
                }
            }
            return true;
        }
        if (this.isCleanUi() && this.cleanMaxScroll > 0 && verticalAmount != 0.0 && this.isInCleanViewport((int)mouseX, (int)mouseY)) {
            this.cleanScrollTargetY = Math.max(0.0f, Math.min((float)this.cleanMaxScroll, this.cleanScrollTargetY - (float)verticalAmount * 28.0f));
            return true;
        }
        if (!this.isCleanUi() && this.classicMaxScroll > 0 && verticalAmount != 0.0 && this.isInClassicViewport((int)mouseX, (int)mouseY)) {
            this.classicScrollTargetY = Math.max(0.0f, Math.min((float)this.classicMaxScroll, this.classicScrollTargetY - (float)verticalAmount * 28.0f));
            return true;
        }
        return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private void triggerFeedback(String message, int color) {
        this.feedbackToast = message;
        this.feedbackToastTime = System.currentTimeMillis();
        this.feedbackColor = color;
    }

    private void renderFeedbackToast(class_332 context) {
        float alpha;
        if (this.feedbackToast == null) {
            return;
        }
        long elapsed = System.currentTimeMillis() - this.feedbackToastTime;
        if (elapsed > 1800L) {
            this.feedbackToast = null;
            return;
        }
        int animYOffset = 0;
        if (elapsed < 200L) {
            alpha = (float)elapsed / 200.0f;
            animYOffset = (int)((1.0f - alpha) * 6.0f);
        } else {
            alpha = elapsed > 1400L ? 1.0f - (float)(elapsed - 1400L) / 400.0f : 1.0f;
        }
        alpha = class_3532.method_15363(alpha, 0.0f, 1.0f);
        int a255 = (int)(alpha * 255.0f);
        if (a255 <= 0) {
            return;
        }
        boolean clean = this.isCleanUi();
        String toastText = clean ? this.trimCleanLine(this.feedbackToast, Math.max(60, this.panelWidth - 40)) : this.feedbackToast;
        int toastW = this.field_22793.method_1727(toastText) + 26;
        int toastH = 18;
        int toastX = this.panelX + (this.panelWidth - toastW) / 2;
        if (clean) {
            toastX = Math.max(this.panelX + 6, Math.min(toastX, this.panelX + this.panelWidth - toastW - 6));
        }
        int toastY = this.panelY + this.panelHeight - toastH - 8 + animYOffset;
        int bgCol = (int)(alpha * 240.0f) << 24 | 0x12141E;
        int borderCol = (int)(alpha * 220.0f) << 24 | this.feedbackColor & 0xFFFFFF;
        MusicHudRenderer.renderRoundedRect(context, toastX, toastY, toastW, toastH, 7, bgCol);
        MusicHudRenderer.renderRoundedBorder(context, toastX, toastY, toastW, toastH, 7, borderCol, borderCol);
        int dotCol = (int)(alpha * 255.0f) << 24 | this.feedbackColor & 0xFFFFFF;
        MusicHudRenderer.renderRoundedRect(context, toastX + 7, toastY + 6, 6, 6, 3, dotCol);
        context.method_51433(this.field_22793, toastText, toastX + 18, toastY + 5, -1, !clean);
    }

    private void renderInvalidBackgroundAlertModal(class_332 context, int mouseX, int mouseY) {
        if (!CustomBackgroundManager.INSTANCE.isAlertActive()) {
            return;
        }
        if (!this.alertSoundPlayed) {
            this.alertSoundPlayed = true;
            try {
                if (this.field_22787 != null && this.field_22787.method_1483() != null) {
                    this.field_22787.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)((class_3414)class_3417.field_14624.comp_349()), 0.6f, 0.9f));
                }
            }
            catch (Exception ignored) {
            }
        }
        context.method_25294(0, 0, this.field_22789, this.field_22790, -2013265920);
        int modalW = Math.min(420, this.field_22789 - 24);
        int modalH = 185;
        int modalX = (this.field_22789 - modalW) / 2;
        int modalY = (this.field_22790 - modalH) / 2;
        MusicHudRenderer.renderRoundedRect(context, modalX, modalY, modalW, modalH, 12, -267119074);
        MusicHudRenderer.renderRoundedBorder(context, modalX, modalY, modalW, modalH, 12, -56781, -1996536764);
        context.method_51433(this.field_22793, "§c§l[!] Ошибка чтения файла", modalX + 16, modalY + 14, -1, true);
        context.method_51433(this.field_22793, "§fВ папке §eyandexmusichud/backgrounds §fнайден повреждённый файл", modalX + 16, modalY + 28, -1118482, false);
        CustomBackgroundManager.InvalidFileEntry inv = CustomBackgroundManager.INSTANCE.getFirstInvalidFile();
        String fName = inv != null ? inv.fileName() : "неизвестный файл";
        String reason = inv != null ? inv.reason() : "Формат не поддерживается!";
        int cardW = modalW - 32;
        int cardH = 48;
        int cardY = modalY + 44;
        MusicHudRenderer.renderRoundedRect(context, modalX + 16, cardY, cardW, cardH, 6, 1157571123);
        MusicHudRenderer.renderRoundedBorder(context, modalX + 16, cardY, cardW, cardH, 6, -1996545485, 0x44FF4444);
        context.method_51433(this.field_22793, "§e• Файл: §f" + fName, modalX + 22, cardY + 6, -1, false);
        List<String> wrapped = this.wrapText(reason, cardW - 16);
        for (int i = 0; i < Math.min(2, wrapped.size()); ++i) {
            context.method_51433(this.field_22793, "§c" + wrapped.get(i), modalX + 22, cardY + 19 + i * 11, -1, false);
        }
        context.method_51433(this.field_22793, "§a✔ Поддерживаются форматы: .PNG, .JPG, .JPEG, .BMP", modalX + 16, modalY + 101, -11141291, false);
        boolean canConvert = inv != null && inv.canAutoConvert();
        int btnCount = canConvert ? 3 : 2;
        int gap = 6;
        int btnW = (cardW - gap * (btnCount - 1)) / btnCount;
        int btnY = modalY + 122;
        int btnH = 22;
        int curBtnX = modalX + 16;
        boolean hoverF = mouseX >= curBtnX && mouseX <= curBtnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH;
        MusicHudRenderer.renderRoundedRect(context, curBtnX, btnY, btnW, btnH, 5, hoverF ? 0xFF3B4C66 : 0xDD283448);
        MusicHudRenderer.renderRoundedBorder(context, curBtnX, btnY, btnW, btnH, 5, hoverF ? 0xCC80D8FF : 0x5580D8FF, hoverF ? 0xCC80D8FF : 0x5580D8FF);
        context.method_27534(this.field_22793, (class_2561)class_2561.method_43470("Папка фонов"), curBtnX + btnW / 2, btnY + 7, -1);
        curBtnX += btnW + gap;
        if (canConvert) {
            boolean hoverC = mouseX >= curBtnX && mouseX <= curBtnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH;
            MusicHudRenderer.renderRoundedRect(context, curBtnX, btnY, btnW, btnH, 5, hoverC ? 0xFF00B4D8 : 0xDD008DA8);
            MusicHudRenderer.renderRoundedBorder(context, curBtnX, btnY, btnW, btnH, 5, hoverC ? 0xFFFFFFFF : 0xAA00E5FF, hoverC ? 0xFFFFFFFF : 0xAA00E5FF);
            context.method_27534(this.field_22793, (class_2561)class_2561.method_43470("В формат .PNG"), curBtnX + btnW / 2, btnY + 7, -1);
            curBtnX += btnW + gap;
        }
        boolean hoverR = mouseX >= curBtnX && mouseX <= curBtnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH;
        MusicHudRenderer.renderRoundedRect(context, curBtnX, btnY, btnW, btnH, 5, hoverR ? 0xFF28A745 : 0xDD1E7E34);
        MusicHudRenderer.renderRoundedBorder(context, curBtnX, btnY, btnW, btnH, 5, hoverR ? 0xFF80FF80 : 0xAA80FF80, hoverR ? 0xFF80FF80 : 0xAA80FF80);
        context.method_27534(this.field_22793, (class_2561)class_2561.method_43470("Проверить"), curBtnX + btnW / 2, btnY + 7, -1);
        int closeX = modalX + modalW - 24;
        int closeY = modalY + 10;
        boolean hoverClose = mouseX >= closeX - 4 && mouseX <= closeX + 18 && mouseY >= closeY - 2 && mouseY <= closeY + 16;
        context.method_51433(this.field_22793, hoverClose ? "§c§l[X]" : "§7[X]", closeX, closeY, -1, true);
    }

    private boolean handleAlertModalClick(int mx, int my) {
        if (!CustomBackgroundManager.INSTANCE.isAlertActive()) {
            return false;
        }
        int modalW = Math.min(420, this.field_22789 - 24);
        int modalH = 185;
        int modalX = (this.field_22789 - modalW) / 2;
        int modalY = (this.field_22790 - modalH) / 2;
        if (mx < modalX || mx > modalX + modalW || my < modalY || my > modalY + modalH) {
            CustomBackgroundManager.INSTANCE.dismissAlert();
            this.triggerFeedback("§7Предупреждение скрыто", 0xAAAAAA);
            return true;
        }
        int closeX = modalX + modalW - 24;
        int closeY = modalY + 10;
        if (mx >= closeX - 4 && mx <= closeX + 18 && my >= closeY - 2 && my <= closeY + 16) {
            CustomBackgroundManager.INSTANCE.dismissAlert();
            this.triggerFeedback("§7Предупреждение скрыто", 0xAAAAAA);
            return true;
        }
        CustomBackgroundManager.InvalidFileEntry inv = CustomBackgroundManager.INSTANCE.getFirstInvalidFile();
        boolean canConvert = inv != null && inv.canAutoConvert();
        int cardW = modalW - 32;
        int btnCount = canConvert ? 3 : 2;
        int gap = 6;
        int btnW = (cardW - gap * (btnCount - 1)) / btnCount;
        int btnY = modalY + 122;
        int btnH = 22;
        int curBtnX = modalX + 16;
        if (mx >= curBtnX && mx <= curBtnX + btnW && my >= btnY && my <= btnY + btnH) {
            CustomBackgroundManager.INSTANCE.openBackgroundsFolder();
            this.triggerFeedback("§a📁 Открыта папка backgrounds", 58879);
            return true;
        }
        curBtnX += btnW + gap;
        if (canConvert) {
            if (mx >= curBtnX && mx <= curBtnX + btnW && my >= btnY && my <= btnY + btnH) {
                if (inv != null) {
                    boolean ok = CustomBackgroundManager.INSTANCE.autoConvertFile(inv.fileName());
                    if (ok) {
                        this.refreshBackgroundList();
                        this.buildTabWidgets();
                        this.triggerFeedback("§a✔ Файл успешно конвертирован в PNG!", 58879);
                    } else {
                        this.triggerFeedback("§cОшибка конвертации файла", 0xFF5F56);
                    }
                }
                return true;
            }
            curBtnX += btnW + gap;
        }
        if (mx >= curBtnX && mx <= curBtnX + btnW && my >= btnY && my <= btnY + btnH) {
            CustomBackgroundManager.INSTANCE.scanBackgrounds();
            this.refreshBackgroundList();
            this.buildTabWidgets();
            if (CustomBackgroundManager.INSTANCE.hasInvalidFiles()) {
                this.triggerFeedback("§c⚠ Ошибки всё ещё не устранены!", 0xFF5F56);
            } else {
                this.triggerFeedback("§a✔ Все файлы проверены: ошибок нет!", 58879);
            }
            return true;
        }
        return mx >= modalX && mx <= modalX + modalW && my >= modalY && my <= modalY + modalH;
    }

    public record HelpEntry(int x, int y, int w, int h, String title, String description, String recommendation) {
    }

    private static class CursorSparkle {
        float x;
        float y;
        float vx;
        float vy;
        int color;
        String symbol;
        int age = 0;
        int maxLife;

        CursorSparkle(float x, float y, float vx, float vy, int color, String symbol, int maxLife) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.color = color;
            this.symbol = symbol;
            this.maxLife = maxLife;
        }

        boolean update() {
            this.x += this.vx;
            this.y += this.vy;
            this.vx *= 0.94f;
            this.vy *= 0.94f;
            return ++this.age < this.maxLife;
        }
    }

    private static class EasterEggParticle {
        float x;
        float y;
        float vx;
        float vy;
        int color;
        String symbol;
        int age = 0;
        int maxLife;

        EasterEggParticle(float x, float y, float vx, float vy, int color, String symbol, int maxLife) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.color = color;
            this.symbol = symbol;
            this.maxLife = maxLife;
        }

        boolean update() {
            this.x += this.vx;
            this.y += this.vy;
            this.vx *= 0.98f;
            this.vy *= 0.96f;
            return ++this.age < this.maxLife;
        }
    }

    private static String formatEngineLabel(String engine) {
        if ("WHISPER".equalsIgnoreCase(engine)) {
            return "ИИ: §eWhisper";
        }
        if ("GOOGLE".equalsIgnoreCase(engine)) {
            return "ИИ: §7Google";
        }
        return "ИИ: §bАвто";
    }
}
