package com.example.yandexmusichud.hud;

import com.example.yandexmusichud.local.LocalMusicPlayer;
import com.example.yandexmusichud.network.NowPlayingClient;
import com.example.yandexmusichud.network.SyncClockEstimator;
import com.example.yandexmusichud.network.TrackState;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_437;
import org.lwjgl.glfw.GLFW;

public class MusicSyncScreen extends class_437 {
    private static final int SCRIM_BG = 0x5205080F;
    private static final int SHADOW_BG = 0x58000000;
    private static final int CANVAS_BG = 0xF40D1118;
    private static final int RAIL_BG = 0xF6090C12;
    private static final int CARD_BG = 0xCE121722;
    private static final int ROW_BG = 0xAA0E131D;
    private static final int ROW_HOVER_BG = 0xDD162030;
    private static final int WINDOW_BORDER = 0x38334155;
    private static final int HAIRLINE = 0x22334155;
    private static final int CARD_BORDER = 0x28334155;
    private static final int CARD_SHINE = 0x10FFFFFF;
    private static final int TEXT_PRIMARY = 0xFFF8FAFC;
    private static final int TEXT_LABEL = 0xFFE2E8F0;
    private static final int TEXT_MUTED = 0xFF94A3B8;
    private static final int TEXT_DIM = 0xFF64748B;
    private static final int SKY_CYAN = 0xFF38BDF8;
    private static final int SKY_LIGHT = 0xFF7DD3FC;
    private static final int EMERALD = 0xFF10B981;
    private static final int AMBER = 0xFFF59E0B;
    private static final int ROSE = 0xFFF43F5E;

    private final class_437 parent;
    private int selectedTab = 0;
    private boolean lastKnownInRoom = false;
    private boolean lastKnownIsHost = false;
    private boolean lastKnownPluginState = false;
    private boolean lastKnownRelayState = false;
    private boolean lastKnownRelayConnecting = false;
    private int lastKnownRoomsSignature = 0;
    private int lastKnownMembersSignature = 0;
    private long openedAtMs = 0L;
    private boolean requestedRoomsOnOpen = false;

    private ModernTextFieldWidget roomInputField;
    private ModernTextFieldWidget joinPasswordField;
    private ModernTextFieldWidget createPasswordField;
    private String draftRoomCode = "";
    private String draftJoinPwd = "";
    private String draftCreatePwd = "";
    private int draftFocusField = 0;
    private boolean normalizingCode = false;
    private PlayerBadgeManager.RoomTransport preferredJoinTransport = PlayerBadgeManager.RoomTransport.NONE;
    private String preferredJoinCode = "";

    private float roomsScrollY = 0.0f;
    private float membersScrollY = 0.0f;
    private int statusPillX = 0;
    private int statusPillY = 0;
    private int statusPillW = 0;
    private int statusPillH = 0;
    private int headerTitleMaxX = 0;

    private long lastCacheStatsCheckMs = 0L;
    private String cachedCacheStatsText = "0 файл., 0.0 МБ";

    public MusicSyncScreen(class_437 parent) {
        super((class_2561)class_2561.method_43470("Слушать вместе"));
        this.parent = parent;
        this.openedAtMs = System.currentTimeMillis();
    }

    public void refreshUI() {
        this.method_25426();
    }

    private int[] computeWindowBounds() {
        int winW = Math.min(380, Math.max(304, this.field_22789 - 24));
        int winH = Math.min(242, Math.max(198, this.field_22790 - 24));
        int winX = (this.field_22789 - winW) / 2;
        int winY = (this.field_22790 - winH) / 2;
        return new int[]{winX, winY, winW, winH};
    }

    private int computeRoomsSignature(List<PlayerBadgeManager.PublicRoomInfo> rooms) {
        int hash = rooms.size();
        for (PlayerBadgeManager.PublicRoomInfo r : rooms) {
            hash = 31 * hash + r.code().hashCode() + r.membersCount();
            hash = 31 * hash + (r.fromPlugin() ? 7 : 3);
            hash = 31 * hash + (r.trackTitle() != null ? r.trackTitle().hashCode() : 0);
        }
        return hash;
    }

    private int computeMembersSignature(List<PlayerBadgeManager.RoomMember> members) {
        int hash = members != null ? members.size() : 0;
        if (members != null) {
            for (PlayerBadgeManager.RoomMember m : members) {
                hash = 31 * hash + (m.uuid() != null ? m.uuid().hashCode() : 0);
                hash = 31 * hash + (m.name() != null ? m.name().hashCode() : 0);
                hash = 31 * hash + (m.isHost() ? 1 : 0);
            }
        }
        return hash;
    }

    @Override
    protected void method_25426() {
        if (this.createPasswordField != null) {
            this.draftCreatePwd = this.createPasswordField.method_1882();
        }
        if (this.roomInputField != null) {
            this.draftRoomCode = this.roomInputField.method_1882();
        }
        if (this.joinPasswordField != null) {
            this.draftJoinPwd = this.joinPasswordField.method_1882();
        }
        if (this.createPasswordField != null && this.createPasswordField.method_25370()) {
            this.draftFocusField = 1;
        } else if (this.roomInputField != null && this.roomInputField.method_25370()) {
            this.draftFocusField = 2;
        } else if (this.joinPasswordField != null && this.joinPasswordField.method_25370()) {
            this.draftFocusField = 3;
        } else {
            this.draftFocusField = 0;
        }
        this.method_37067();
        super.method_25426();

        if (!this.requestedRoomsOnOpen) {
            this.requestedRoomsOnOpen = true;
            PlayerBadgeManager.INSTANCE.requestServerRooms();
        }
        this.lastKnownInRoom = PlayerBadgeManager.INSTANCE.isInRoom();
        this.lastKnownIsHost = PlayerBadgeManager.INSTANCE.isRoomHost();
        this.lastKnownPluginState = PlayerBadgeManager.INSTANCE.isPluginAvailable();
        this.lastKnownRelayState = PlayerBadgeManager.INSTANCE.isRelayConnected();
        this.lastKnownRelayConnecting = PlayerBadgeManager.INSTANCE.isRelayConnecting();
        this.lastKnownRoomsSignature = this.computeRoomsSignature(PlayerBadgeManager.INSTANCE.getPublicRooms());
        this.lastKnownMembersSignature = this.computeMembersSignature(PlayerBadgeManager.INSTANCE.getRoomMembers());

        int[] b = this.computeWindowBounds();
        int winX = b[0];
        int winY = b[1];
        int winW = b[2];
        int winH = b[3];

        String promptCode = PlayerBadgeManager.INSTANCE.consumePasswordPromptRoomCode();
        if (promptCode != null && !promptCode.isEmpty() && !this.lastKnownInRoom) {
            this.draftRoomCode = promptCode;
            this.draftFocusField = 3;
        }

        int closeW = 18;
        int closeX = winX + winW - 8 - closeW;
        ModernButtonWidget closeBtn = new ModernButtonWidget(closeX, winY + 5, closeW, 16, (class_2561)class_2561.method_43470("\u00d7"), btn -> {
            this.playClickSound();
            this.closeScreen();
        });
        closeBtn.setFlatStyle(true);
        this.method_37063(closeBtn);

        int[] statusMeta = this.measureStatusPill();
        int pillW = statusMeta[0];
        int tabGap = 4;
        int tabRoomsW = 54;
        int tabNetW = 40;
        int tabsRightX = closeX - 6 - pillW - 6;
        int tabNetX = tabsRightX - tabNetW;
        int tabRoomsX = tabNetX - tabGap - tabRoomsW;
        this.headerTitleMaxX = tabRoomsX - 6;

        this.statusPillX = closeX - 6 - pillW;
        this.statusPillY = winY + 5;
        this.statusPillW = pillW;
        this.statusPillH = 16;

        ModernButtonWidget roomsTabBtn = new ModernButtonWidget(tabRoomsX, winY + 5, tabRoomsW, 16, (class_2561)class_2561.method_43470("Комнаты"), btn -> {
            if (this.selectedTab != 0) {
                this.selectedTab = 0;
                this.playClickSound();
                this.method_25426();
            }
        });
        roomsTabBtn.setPrimary(this.selectedTab == 0);
        roomsTabBtn.setFlatStyle(this.selectedTab != 0);
        this.method_37063(roomsTabBtn);

        ModernButtonWidget netTabBtn = new ModernButtonWidget(tabNetX, winY + 5, tabNetW, 16, (class_2561)class_2561.method_43470("Сеть"), btn -> {
            if (this.selectedTab != 1) {
                this.selectedTab = 1;
                this.playClickSound();
                this.method_25426();
            }
        });
        netTabBtn.setPrimary(this.selectedTab == 1);
        netTabBtn.setFlatStyle(this.selectedTab != 1);
        this.method_37063(netTabBtn);

        if (this.selectedTab == 0) {
            this.initRoomsTab(winX, winY, winW, winH);
        } else {
            this.roomInputField = null;
            this.joinPasswordField = null;
            this.createPasswordField = null;
            this.initNetworkTab(winX, winY, winW, winH);
        }
    }

    private void initRoomsTab(int winX, int winY, int winW, int winH) {
        int pad = 8;
        int innerW = winW - pad * 2;
        boolean inRoom = PlayerBadgeManager.INSTANCE.isInRoom();
        if (inRoom) {
            this.roomInputField = null;
            this.joinPasswordField = null;
            this.createPasswordField = null;

            int topCardY = winY + 32;
            int rightCursor = winX + winW - pad - 8;
            int btnY = topCardY + 7;

            int leaveW = 46;
            rightCursor -= leaveW;
            ModernButtonWidget leaveBtn = new ModernButtonWidget(rightCursor, btnY, leaveW, 16, (class_2561)class_2561.method_43470("Выйти"), btn -> {
                this.playClickSound();
                PlayerBadgeManager.INSTANCE.leaveRoom();
            });
            leaveBtn.setDestructiveStyle(true);
            this.method_37063(leaveBtn);

            if (!PlayerBadgeManager.INSTANCE.isRoomHost()) {
                rightCursor -= 4;
                int resyncW = 48;
                rightCursor -= resyncW;
                ModernButtonWidget resyncBtn = new ModernButtonWidget(rightCursor, btnY, resyncW, 16, (class_2561)class_2561.method_43470("Синхр."), btn -> {
                    this.playClickSound();
                    PlayerBadgeManager.INSTANCE.requestResync();
                    TrackState st = PlayerBadgeManager.INSTANCE.getSyncedTrack();
                    if (st != null && st.isActive()) {
                        LocalMusicPlayer.getInstance().syncToTrack(st, true);
                        PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.INFO, "Синхронизация обновлена");
                    } else {
                        PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.INFO, "Ожидаем трек от хоста");
                    }
                });
                this.method_37063(resyncBtn);
            }

            rightCursor -= 4;
            int copyW = 40;
            rightCursor -= copyW;
            String roomCode = PlayerBadgeManager.INSTANCE.getCurrentRoom();
            ModernButtonWidget copyBtn = new ModernButtonWidget(rightCursor, btnY, copyW, 16, (class_2561)class_2561.method_43470("Код"), btn -> {
                this.playClickSound();
                if (roomCode != null && !roomCode.isEmpty()) {
                    GLFW.glfwSetClipboardString(class_310.method_1551().method_22683().method_4490(), roomCode);
                    PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.SUCCESS, "Код скопирован: " + roomCode);
                }
            });
            this.method_37063(copyBtn);
            return;
        }

        int gap = 6;
        int leftW = Math.round((float)(innerW - gap) * 0.56f);
        int rightW = innerW - gap - leftW;
        int topCardY = winY + 32;
        int leftX = winX + pad;
        int rightX = leftX + leftW + gap;

        int joinBtnW = 54;
        int joinFieldW = leftW - 16 - 4 - joinBtnW;
        this.roomInputField = new ModernTextFieldWidget(this.field_22793, leftX + 8, topCardY + 21, joinFieldW, 18, (class_2561)class_2561.method_43470("Код"));
        this.roomInputField.method_1880(16);
        this.roomInputField.setPlaceholder("Код комнаты");
        if (!this.draftRoomCode.isEmpty()) {
            this.roomInputField.method_1852(this.draftRoomCode);
        }
        this.roomInputField.method_1863(val -> {
            if (this.normalizingCode) {
                return;
            }
            String norm = PlayerBadgeManager.normalizeRoomCodeInput(val);
            if (!norm.equals(val)) {
                this.normalizingCode = true;
                this.roomInputField.method_1852(norm);
                this.normalizingCode = false;
            }
            this.draftRoomCode = norm;
            if (!norm.equals(this.preferredJoinCode)) {
                this.preferredJoinTransport = PlayerBadgeManager.RoomTransport.NONE;
            }
        });
        this.method_37063(this.roomInputField);
        if (this.draftFocusField == 2) {
            this.roomInputField.method_25365(true);
            this.method_25395(this.roomInputField);
        }

        ModernButtonWidget pasteBtn = new ModernButtonWidget(leftX + 8 + joinFieldW + 4, topCardY + 21, joinBtnW, 18, (class_2561)class_2561.method_43470("Вставить"), btn -> {
            this.playClickSound();
            String cb = GLFW.glfwGetClipboardString(class_310.method_1551().method_22683().method_4490());
            String[] parsed = PlayerBadgeManager.extractJoinFromClipboard(cb);
            if (parsed == null) {
                PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.WARN, "В буфере нет кода комнаты");
                return;
            }
            this.preferredJoinTransport = PlayerBadgeManager.RoomTransport.NONE;
            this.preferredJoinCode = parsed[0];
            this.draftRoomCode = parsed[0];
            this.normalizingCode = true;
            this.roomInputField.method_1852(parsed[0]);
            this.normalizingCode = false;
            if (parsed[1] != null && !parsed[1].isEmpty() && this.joinPasswordField != null) {
                this.draftJoinPwd = parsed[1];
                this.joinPasswordField.method_1852(parsed[1]);
                PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.SUCCESS, "Код и пароль вставлены");
            } else {
                PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.SUCCESS, "Вставлен код " + parsed[0]);
            }
        });
        this.method_37063(pasteBtn);

        this.joinPasswordField = new ModernTextFieldWidget(this.field_22793, leftX + 8, topCardY + 45, joinFieldW, 18, (class_2561)class_2561.method_43470("Пароль"));
        this.joinPasswordField.method_1880(32);
        this.joinPasswordField.setPlaceholder("Пароль, если есть");
        if (!this.draftJoinPwd.isEmpty()) {
            this.joinPasswordField.method_1852(this.draftJoinPwd);
        }
        this.joinPasswordField.method_1863(val -> {
            this.draftJoinPwd = val;
        });
        this.method_37063(this.joinPasswordField);
        if (this.draftFocusField == 3) {
            this.joinPasswordField.method_25365(true);
            this.method_25395(this.joinPasswordField);
        }

        ModernButtonWidget joinBtn = new ModernButtonWidget(leftX + 8 + joinFieldW + 4, topCardY + 45, joinBtnW, 18, (class_2561)class_2561.method_43470("Войти"), btn -> {
            this.submitJoin();
        });
        joinBtn.setPrimary(true);
        this.method_37063(joinBtn);

        int createInnerW = rightW - 16;
        this.createPasswordField = new ModernTextFieldWidget(this.field_22793, rightX + 8, topCardY + 21, createInnerW, 18, (class_2561)class_2561.method_43470("Пароль"));
        this.createPasswordField.method_1880(32);
        this.createPasswordField.setPlaceholder("Пароль (необязательно)");
        if (!this.draftCreatePwd.isEmpty()) {
            this.createPasswordField.method_1852(this.draftCreatePwd);
        }
        this.createPasswordField.method_1863(val -> {
            this.draftCreatePwd = val;
        });
        this.method_37063(this.createPasswordField);
        if (this.draftFocusField == 1) {
            this.createPasswordField.method_25365(true);
            this.method_25395(this.createPasswordField);
        }

        boolean radioAllowed = PlayerBadgeManager.INSTANCE.isPluginRadioAllowed();
        if (radioAllowed) {
            int radioW = 44;
            int createW = createInnerW - radioW - 4;
            ModernButtonWidget createBtn = new ModernButtonWidget(rightX + 8, topCardY + 45, createW, 18, (class_2561)class_2561.method_43470("Создать"), btn -> {
                this.submitCreate(false);
            });
            createBtn.setPrimary(true);
            this.method_37063(createBtn);

            ModernButtonWidget radioBtn = new ModernButtonWidget(rightX + 8 + createW + 4, topCardY + 45, radioW, 18, (class_2561)class_2561.method_43470("Радио"), btn -> {
                this.submitCreate(true);
            });
            this.method_37063(radioBtn);
        } else {
            ModernButtonWidget createBtn = new ModernButtonWidget(rightX + 8, topCardY + 45, createInnerW, 18, (class_2561)class_2561.method_43470("Создать комнату"), btn -> {
                this.submitCreate(false);
            });
            createBtn.setPrimary(true);
            this.method_37063(createBtn);
        }

        int listCardY = winY + 112;
        ModernButtonWidget refreshBtn = new ModernButtonWidget(winX + winW - pad - 62, listCardY + 5, 56, 14, (class_2561)class_2561.method_43470("Обновить"), btn -> {
            this.playClickSound();
            PlayerBadgeManager.INSTANCE.requestServerRooms();
            PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.INFO, "Список комнат обновлён");
        });
        refreshBtn.setFlatStyle(true);
        this.method_37063(refreshBtn);
    }

    private void initNetworkTab(int winX, int winY, int winW, int winH) {
        int pad = 8;
        int cardX = winX + pad;
        int cardW = winW - pad * 2;
        int c1Y = winY + 32;
        int c1BtnY = c1Y + 69;

        int recW = 96;
        int prefW = cardW - 16 - 6 - recW;
        boolean preferRelay = PlayerBadgeManager.INSTANCE.isPreferRelayForCreate();
        String prefLabel = "Новые комнаты: " + (preferRelay ? "Облако" : "Сервер");
        ModernButtonWidget prefBtn = new ModernButtonWidget(cardX + 8, c1BtnY, prefW, 17, (class_2561)class_2561.method_43470(prefLabel), btn -> {
            this.playClickSound();
            boolean next = !PlayerBadgeManager.INSTANCE.isPreferRelayForCreate();
            PlayerBadgeManager.INSTANCE.setPreferRelayForCreate(next);
            PlayerBadgeManager.INSTANCE.setUiFeedback(
                    PlayerBadgeManager.UiFeedbackLevel.INFO,
                    next ? "Облачные комнаты видны игрокам на старых версиях" : "Новые комнаты создаются на сервере"
            );
            this.method_25426();
        });
        this.method_37063(prefBtn);

        ModernButtonWidget reconnectBtn = new ModernButtonWidget(cardX + 8 + prefW + 6, c1BtnY, recW, 17, (class_2561)class_2561.method_43470("Переподкл."), btn -> {
            this.playClickSound();
            PlayerBadgeManager.INSTANCE.forceReconnect();
        });
        reconnectBtn.setPrimary(true);
        this.method_37063(reconnectBtn);

        int c2Y = winY + 130;
        int c2H = (winY + winH - 24) - c2Y;
        int c2RowY = c2Y + Math.max(36, c2H - 24);
        boolean proxAvail = PlayerBadgeManager.INSTANCE.isServerProximityEnabled();
        boolean proxActive = PlayerBadgeManager.INSTANCE.isProximityBroadcast() || PlayerBadgeManager.INSTANCE.isProximityListen();

        int diagW = 78;
        int clearW = 84;
        int proxW = cardW - 16 - diagW - clearW - 12;

        String proxLabel = !proxAvail
                ? "Звук рядом: нет"
                : (proxActive ? "Звук рядом: Вкл" : "Звук рядом: Выкл");
        ModernButtonWidget proxBtn = new ModernButtonWidget(cardX + 8, c2RowY, proxW, 17, (class_2561)class_2561.method_43470(proxLabel), btn -> {
            this.playClickSound();
            boolean next = !(PlayerBadgeManager.INSTANCE.isProximityBroadcast() || PlayerBadgeManager.INSTANCE.isProximityListen());
            PlayerBadgeManager.INSTANCE.setProximityMode(next, next);
            PlayerBadgeManager.INSTANCE.setUiFeedback(
                    PlayerBadgeManager.UiFeedbackLevel.INFO,
                    next ? "3D звук рядом включён" : "3D звук рядом выключен"
            );
            this.method_25426();
        });
        proxBtn.field_22763 = proxAvail;
        if (proxAvail && proxActive) {
            proxBtn.setPrimary(true);
        }
        this.method_37063(proxBtn);

        ModernButtonWidget clearBtn = new ModernButtonWidget(cardX + 8 + proxW + 6, c2RowY, clearW, 17, (class_2561)class_2561.method_43470("Очистить кэш"), btn -> {
            this.playClickSound();
            this.clearTrackCache();
            PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.SUCCESS, "Кэш треков очищен");
        });
        this.method_37063(clearBtn);

        ModernButtonWidget diagBtn = new ModernButtonWidget(cardX + 8 + proxW + 6 + clearW + 6, c2RowY, diagW, 17, (class_2561)class_2561.method_43470("Диагностика"), btn -> {
            this.playClickSound();
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new SystemDiagnosticsScreen(this, null));
            }
        });
        this.method_37063(diagBtn);
    }

    private void submitJoin() {
        this.playClickSound();
        String rawCode = this.roomInputField != null ? this.roomInputField.method_1882() : this.draftRoomCode;
        String cleanCode = PlayerBadgeManager.normalizeRoomCodeInput(rawCode);
        String pwd = this.joinPasswordField != null ? this.joinPasswordField.method_1882().trim() : this.draftJoinPwd.trim();
        if (cleanCode.isEmpty()) {
            PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.WARN, "Введите код комнаты");
            return;
        }
        PlayerBadgeManager.RoomTransport target = cleanCode.equals(this.preferredJoinCode)
                ? this.preferredJoinTransport
                : PlayerBadgeManager.RoomTransport.NONE;
        PlayerBadgeManager.INSTANCE.joinRoomOnTransport(cleanCode, pwd.isEmpty() ? null : pwd, target);
    }

    private void submitCreate(boolean isRadio) {
        this.playClickSound();
        String pwd = this.createPasswordField != null ? this.createPasswordField.method_1882().trim() : this.draftCreatePwd.trim();
        this.draftCreatePwd = "";
        if (this.createPasswordField != null) {
            this.createPasswordField.method_1852("");
        }
        PlayerBadgeManager.INSTANCE.createRoom(pwd.isEmpty() ? null : pwd, isRadio);
    }

    private void clearTrackCache() {
        try {
            Path cacheDir = FabricLoader.getInstance().getConfigDir().resolve("yandexmusichud").resolve("cache");
            if (Files.exists(cacheDir)) {
                File[] files = cacheDir.toFile().listFiles();
                if (files != null) {
                    for (File f : files) {
                        f.delete();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        this.lastCacheStatsCheckMs = 0L;
    }

    private String getCacheStatsText() {
        long now = System.currentTimeMillis();
        if (now - this.lastCacheStatsCheckMs < 1500L) {
            return this.cachedCacheStatsText;
        }
        this.lastCacheStatsCheckMs = now;
        long count = 0L;
        long bytes = 0L;
        try {
            Path cacheDir = FabricLoader.getInstance().getConfigDir().resolve("yandexmusichud").resolve("cache");
            if (Files.exists(cacheDir)) {
                File[] files = cacheDir.toFile().listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (f.isFile()) {
                            count++;
                            bytes += f.length();
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        double mb = (double)bytes / (1024.0 * 1024.0);
        this.cachedCacheStatsText = String.format(Locale.ROOT, "%d файл., %.1f МБ", count, mb);
        return this.cachedCacheStatsText;
    }

    private void playClickSound() {
        try {
            if (this.field_22787 != null && this.field_22787.method_1483() != null) {
                this.field_22787.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)class_3417.field_15234, 1.0f, 0.8f));
            }
        } catch (Throwable ignored) {
        }
    }

    private void closeScreen() {
        if (this.field_22787 != null) {
            this.field_22787.method_1507(this.parent);
        }
    }

    @Override
    public boolean method_25404(class_11908 input) {
        int keyCode = input.comp_4795();
        if (keyCode == 256) {
            this.closeScreen();
            return true;
        }
        if ((keyCode == 257 || keyCode == 335) && this.selectedTab == 0 && !PlayerBadgeManager.INSTANCE.isInRoom()) {
            if ((this.roomInputField != null && this.roomInputField.method_25370())
                    || (this.joinPasswordField != null && this.joinPasswordField.method_25370())) {
                this.submitJoin();
                return true;
            }
            if (this.createPasswordField != null && this.createPasswordField.method_25370()) {
                this.submitCreate(false);
                return true;
            }
        }
        return super.method_25404(input);
    }

    @Override
    public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.selectedTab == 0) {
            int[] b = this.computeWindowBounds();
            int winX = b[0];
            int winY = b[1];
            int winW = b[2];
            int winH = b[3];
            int vpX = winX + 14;
            int vpY = winY + 132;
            int vpW = winW - 28;
            int vpH = (winY + winH - 28) - vpY;
            if (mouseX >= vpX && mouseX <= vpX + vpW && mouseY >= vpY && mouseY <= vpY + vpH && vpH > 0) {
                if (PlayerBadgeManager.INSTANCE.isInRoom()) {
                    int totalH = PlayerBadgeManager.INSTANCE.getRoomMembers().size() * 22;
                    int maxScroll = Math.max(0, totalH - vpH);
                    this.membersScrollY = class_3532.method_15363(this.membersScrollY - (float)verticalAmount * 16.0f, 0.0f, (float)maxScroll);
                    return true;
                } else {
                    int totalH = PlayerBadgeManager.INSTANCE.getPublicRooms().size() * 24;
                    int maxScroll = Math.max(0, totalH - vpH);
                    this.roomsScrollY = class_3532.method_15363(this.roomsScrollY - (float)verticalAmount * 16.0f, 0.0f, (float)maxScroll);
                    return true;
                }
            }
        }
        return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean method_25402(class_11909 click, boolean bl) {
        if (click.comp_4800() != null && click.comp_4800().comp_4801() == 0) {
            double mx = click.comp_4798();
            double my = click.comp_4799();
            if (mx >= this.statusPillX && mx <= this.statusPillX + this.statusPillW
                    && my >= this.statusPillY && my <= this.statusPillY + this.statusPillH) {
                this.playClickSound();
                PlayerBadgeManager.INSTANCE.forceReconnect();
                return true;
            }
            if (this.selectedTab == 0) {
                int[] b = this.computeWindowBounds();
                int winX = b[0];
                int winY = b[1];
                int winW = b[2];
                int winH = b[3];
                int vpX = winX + 14;
                int vpY = winY + 132;
                int vpW = winW - 28;
                int vpH = (winY + winH - 28) - vpY;
                if (mx >= vpX && mx <= vpX + vpW && my >= vpY && my <= vpY + vpH) {
                    if (PlayerBadgeManager.INSTANCE.isInRoom()) {
                        if (this.handleMemberRowClick(mx, my, vpX, vpY, vpW)) {
                            return true;
                        }
                    } else {
                        if (this.handlePublicRoomRowClick(mx, my, vpX, vpY, vpW)) {
                            return true;
                        }
                    }
                }
            }
        }
        return super.method_25402(click, bl);
    }

    private boolean handlePublicRoomRowClick(double mx, double my, int vpX, int vpY, int vpW) {
        List<PlayerBadgeManager.PublicRoomInfo> rooms = PlayerBadgeManager.INSTANCE.getPublicRooms();
        int scroll = Math.round(this.roomsScrollY);
        int relY = (int)my - vpY + scroll;
        if (relY < 0) {
            return false;
        }
        int idx = relY / 24;
        if (idx < 0 || idx >= rooms.size()) {
            return false;
        }
        int inRowY = relY - idx * 24;
        if (inRowY > 22) {
            return false;
        }
        PlayerBadgeManager.PublicRoomInfo pr = rooms.get(idx);
        this.playClickSound();
        PlayerBadgeManager.RoomTransport target = pr.fromPlugin()
                ? PlayerBadgeManager.RoomTransport.PLUGIN
                : PlayerBadgeManager.RoomTransport.RELAY;
        if (pr.hasPassword()) {
            this.preferredJoinCode = pr.code();
            this.preferredJoinTransport = target;
            this.draftRoomCode = pr.code();
            if (this.roomInputField != null) {
                this.normalizingCode = true;
                this.roomInputField.method_1852(pr.code());
                this.normalizingCode = false;
                this.roomInputField.method_25365(false);
            }
            if (this.joinPasswordField != null) {
                this.joinPasswordField.method_25365(true);
                this.method_25395(this.joinPasswordField);
            }
            PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.INFO, "Введите пароль для комнаты " + pr.code());
        } else {
            PlayerBadgeManager.INSTANCE.joinRoomOnTransport(pr.code(), null, target);
        }
        return true;
    }

    private boolean handleMemberRowClick(double mx, double my, int vpX, int vpY, int vpW) {
        if (!PlayerBadgeManager.INSTANCE.isRoomHost()) {
            return false;
        }
        List<PlayerBadgeManager.RoomMember> members = PlayerBadgeManager.INSTANCE.getRoomMembers();
        int scroll = Math.round(this.membersScrollY);
        int relY = (int)my - vpY + scroll;
        if (relY < 0) {
            return false;
        }
        int idx = relY / 22;
        if (idx < 0 || idx >= members.size()) {
            return false;
        }
        PlayerBadgeManager.RoomMember m = members.get(idx);
        if (m.isHost()) {
            return false;
        }
        String localName = this.field_22787 != null && this.field_22787.field_1724 != null
                ? this.field_22787.field_1724.method_5477().getString()
                : "";
        if (!localName.isEmpty() && localName.equalsIgnoreCase(m.name())) {
            return false;
        }
        int rowX = vpX;
        int rowW = vpW - 6;
        int banX = rowX + rowW - 30;
        int kickX = banX - 30;
        int hostX = kickX - 34;
        String id = (m.uuid() != null && !m.uuid().isEmpty()) ? m.uuid() : m.name();
        if (mx >= hostX && mx <= hostX + 31) {
            this.playClickSound();
            PlayerBadgeManager.INSTANCE.transferHost(id);
            PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.INFO, "Права переданы: " + m.name());
            return true;
        }
        if (mx >= kickX && mx <= kickX + 27) {
            this.playClickSound();
            PlayerBadgeManager.INSTANCE.kickPlayer(id);
            PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.WARN, "Исключён: " + m.name());
            return true;
        }
        if (mx >= banX && mx <= banX + 28) {
            this.playClickSound();
            PlayerBadgeManager.INSTANCE.banPlayer(id);
            PlayerBadgeManager.INSTANCE.setUiFeedback(PlayerBadgeManager.UiFeedbackLevel.ERROR, "Заблокирован: " + m.name());
            return true;
        }
        return false;
    }

    private int[] measureStatusPill() {
        class_327 f = this.field_22793;
        boolean hasPlugin = PlayerBadgeManager.INSTANCE.isPluginAvailable();
        boolean hasRelay = PlayerBadgeManager.INSTANCE.isRelayConnected();
        boolean connecting = PlayerBadgeManager.INSTANCE.isRelayConnecting();
        PlayerBadgeManager.RoomTransport roomTr = PlayerBadgeManager.INSTANCE.getActiveRoomTransport();
        String label;
        int dotCol;
        if (roomTr == PlayerBadgeManager.RoomTransport.RELAY && hasRelay) {
            label = "Облако · " + PlayerBadgeManager.INSTANCE.getCloudPingMs() + " мс";
            dotCol = EMERALD;
        } else if (hasPlugin) {
            int p = PlayerBadgeManager.INSTANCE.getPluginPingMs();
            label = p > 0 ? ("Сервер · " + p + " мс") : "Сервер";
            dotCol = EMERALD;
        } else if (hasRelay) {
            int p = PlayerBadgeManager.INSTANCE.getCloudPingMs();
            label = p > 0 ? ("Облако · " + p + " мс") : "Облако";
            dotCol = EMERALD;
        } else if (connecting) {
            label = "Подключение…";
            dotCol = AMBER;
        } else {
            label = "Нет связи";
            dotCol = ROSE;
        }
        int tw = f != null ? f.method_1727(label) : 48;
        int pw = Math.min(82, tw + 14);
        return new int[]{pw, dotCol};
    }

    private String getStatusPillText() {
        boolean hasPlugin = PlayerBadgeManager.INSTANCE.isPluginAvailable();
        boolean hasRelay = PlayerBadgeManager.INSTANCE.isRelayConnected();
        boolean connecting = PlayerBadgeManager.INSTANCE.isRelayConnecting();
        PlayerBadgeManager.RoomTransport roomTr = PlayerBadgeManager.INSTANCE.getActiveRoomTransport();
        if (roomTr == PlayerBadgeManager.RoomTransport.RELAY && hasRelay) {
            return "Облако · " + PlayerBadgeManager.INSTANCE.getCloudPingMs() + " мс";
        }
        if (hasPlugin) {
            int p = PlayerBadgeManager.INSTANCE.getPluginPingMs();
            return p > 0 ? ("Сервер · " + p + " мс") : "Сервер";
        }
        if (hasRelay) {
            int p = PlayerBadgeManager.INSTANCE.getCloudPingMs();
            return p > 0 ? ("Облако · " + p + " мс") : "Облако";
        }
        if (connecting) {
            return "Подключение…";
        }
        return "Нет связи";
    }

    @Override
    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        int w = this.field_22789;
        int h = this.field_22790;
        context.method_25294(0, 0, w, h, SCRIM_BG);

        boolean curInRoom = PlayerBadgeManager.INSTANCE.isInRoom();
        boolean curIsHost = PlayerBadgeManager.INSTANCE.isRoomHost();
        boolean curPlugin = PlayerBadgeManager.INSTANCE.isPluginAvailable();
        boolean curRelay = PlayerBadgeManager.INSTANCE.isRelayConnected();
        boolean curConn = PlayerBadgeManager.INSTANCE.isRelayConnecting();
        int curRoomsSig = this.computeRoomsSignature(PlayerBadgeManager.INSTANCE.getPublicRooms());
        int curMembersSig = this.computeMembersSignature(PlayerBadgeManager.INSTANCE.getRoomMembers());
        String promptCode = PlayerBadgeManager.INSTANCE.consumePasswordPromptRoomCode();
        if (promptCode != null && !promptCode.isEmpty() && !curInRoom && this.roomInputField != null) {
            this.draftRoomCode = promptCode;
            this.normalizingCode = true;
            this.roomInputField.method_1852(promptCode);
            this.normalizingCode = false;
            this.roomInputField.method_25365(false);
            if (this.joinPasswordField != null) {
                this.joinPasswordField.method_25365(true);
                this.method_25395(this.joinPasswordField);
            }
        }
        if (curInRoom != this.lastKnownInRoom
                || curPlugin != this.lastKnownPluginState
                || curRelay != this.lastKnownRelayState
                || curConn != this.lastKnownRelayConnecting
                || (!curInRoom && curRoomsSig != this.lastKnownRoomsSignature)
                || (curInRoom && (curIsHost != this.lastKnownIsHost || curMembersSig != this.lastKnownMembersSignature))) {
            this.method_25426();
            curInRoom = PlayerBadgeManager.INSTANCE.isInRoom();
        }

        int[] b = this.computeWindowBounds();
        int winX = b[0];
        int winY = b[1];
        int winW = b[2];
        int winH = b[3];

        long age = System.currentTimeMillis() - this.openedAtMs;
        float openT = age < 120L ? 1.0f - (float)Math.pow(1.0 - (double)age / 120.0, 3.0) : 1.0f;
        float openScale = 0.98f + 0.02f * openT;

        context.method_51448().pushMatrix();
        if (openScale < 0.999f) {
            float cx = (float)winX + (float)winW * 0.5f;
            float cy = (float)winY + (float)winH * 0.5f;
            context.method_51448().translate(cx, cy);
            context.method_51448().scale(openScale, openScale);
            context.method_51448().translate(-cx, -cy);
        }

        MusicHudRenderer.renderRoundedRect(context, winX - 2, winY - 2, winW + 4, winH + 4, 9, SHADOW_BG);
        MusicHudRenderer.renderRoundedRect(context, winX, winY, winW, winH, 7, CANVAS_BG);

        MusicHudRenderer.renderRoundedRect(context, winX, winY, winW, 26, 7, RAIL_BG);
        context.method_25294(winX + 1, winY + 25, winX + winW - 1, winY + 26, HAIRLINE);

        int footerY = winY + winH - 18;
        MusicHudRenderer.renderRoundedRect(context, winX, footerY, winW, 18, 7, RAIL_BG);
        context.method_25294(winX + 1, footerY, winX + winW - 1, footerY + 1, HAIRLINE);

        MusicHudRenderer.renderRoundedBorder(context, winX, winY, winW, winH, 7, WINDOW_BORDER, WINDOW_BORDER);

        this.renderHeader(context, winX, winY, mouseX, mouseY);
        if (this.selectedTab == 0) {
            if (curInRoom) {
                this.renderActiveRoomTab(context, winX, winY, winW, winH, mouseX, mouseY);
            } else {
                this.renderLobbyTab(context, winX, winY, winW, winH, mouseX, mouseY);
            }
        } else {
            this.renderNetworkTab(context, winX, winY, winW, winH);
        }
        this.renderFooter(context, winX, winY, winW, winH);

        super.method_25394(context, mouseX, mouseY, delta);
        context.method_51448().popMatrix();
    }

    private void renderHeader(class_332 context, int winX, int winY, int mouseX, int mouseY) {
        class_327 f = this.field_22793;
        int ix = winX + 9;
        int iy = winY + 8;
        context.method_25294(ix, iy + 5, ix + 2, iy + 10, SKY_CYAN);
        context.method_25294(ix + 3, iy + 2, ix + 5, iy + 10, SKY_LIGHT);
        context.method_25294(ix + 6, iy + 4, ix + 8, iy + 10, SKY_CYAN);
        context.method_25294(ix + 9, iy + 1, ix + 11, iy + 10, SKY_LIGHT);

        String titleTxt = "Слушать вместе";
        int maxTitleW = Math.max(36, this.headerTitleMaxX - (winX + 24));
        if (f.method_1727(titleTxt) > maxTitleW) {
            titleTxt = f.method_27523(titleTxt, Math.max(24, maxTitleW - 5)) + "\u2026";
        }
        context.method_51433(f, titleTxt, winX + 24, winY + 9, TEXT_PRIMARY, false);

        int[] meta = this.measureStatusPill();
        int dotCol = meta[1];
        boolean hovered = mouseX >= this.statusPillX && mouseX <= this.statusPillX + this.statusPillW
                && mouseY >= this.statusPillY && mouseY <= this.statusPillY + this.statusPillH;
        int pillBg = hovered ? 0xEE182132 : 0xCC111722;
        int pillBdr = hovered ? 0x6638BDF8 : (0x44000000 | (dotCol & 0xFFFFFF));
        MusicHudRenderer.renderRoundedRect(context, this.statusPillX, this.statusPillY, this.statusPillW, this.statusPillH, 4, pillBg);
        MusicHudRenderer.renderRoundedBorder(context, this.statusPillX, this.statusPillY, this.statusPillW, this.statusPillH, 4, pillBdr, pillBdr);
        MusicHudRenderer.renderRoundedRect(context, this.statusPillX + 5, this.statusPillY + 6, 4, 4, 2, dotCol);
        String txt = this.getStatusPillText();
        int maxTxtW = Math.max(20, this.statusPillW - 14);
        if (f.method_1727(txt) > maxTxtW) {
            txt = f.method_27523(txt, Math.max(10, maxTxtW - 5)) + "\u2026";
        }
        context.method_51433(f, txt, this.statusPillX + 12, this.statusPillY + 4, TEXT_LABEL, false);
    }

    private void drawCard(class_332 context, int x, int y, int w, int h) {
        MusicHudRenderer.renderRoundedRect(context, x, y, w, h, 6, CARD_BG);
        if (w > 16) {
            context.method_25294(x + 6, y + 1, x + w - 6, y + 2, CARD_SHINE);
        }
        MusicHudRenderer.renderRoundedBorder(context, x, y, w, h, 6, CARD_BORDER, CARD_BORDER);
    }

    private void drawLockIcon(class_332 context, int x, int y, int color) {
        context.method_25294(x + 1, y, x + 4, y + 1, color);
        context.method_25294(x + 1, y + 1, x + 2, y + 3, color);
        context.method_25294(x + 3, y + 1, x + 4, y + 3, color);
        context.method_25294(x, y + 3, x + 5, y + 7, color);
    }

    private void renderLobbyTab(class_332 context, int winX, int winY, int winW, int winH, int mouseX, int mouseY) {
        class_327 f = this.field_22793;
        int pad = 8;
        int gap = 6;
        int innerW = winW - pad * 2;
        int leftW = Math.round((float)(innerW - gap) * 0.56f);
        int rightW = innerW - gap - leftW;
        int topY = winY + 32;
        int topH = 74;
        int leftX = winX + pad;
        int rightX = leftX + leftW + gap;

        this.drawCard(context, leftX, topY, leftW, topH);
        context.method_51433(f, "Войти по коду", leftX + 8, topY + 7, TEXT_LABEL, false);

        this.drawCard(context, rightX, topY, rightW, topH);
        context.method_51433(f, "Своя комната", rightX + 8, topY + 7, TEXT_LABEL, false);
        String chanHint = (PlayerBadgeManager.INSTANCE.isPreferRelayForCreate() || !PlayerBadgeManager.INSTANCE.isPluginAvailable())
                ? "облако"
                : "сервер";
        int hintW = f.method_1727(chanHint);
        context.method_51433(f, chanHint, rightX + rightW - 8 - hintW, topY + 7, TEXT_DIM, false);

        int listY = winY + 112;
        int listH = (winY + winH - 24) - listY;
        this.drawCard(context, leftX, listY, innerW, listH);

        List<PlayerBadgeManager.PublicRoomInfo> rooms = PlayerBadgeManager.INSTANCE.getPublicRooms();
        String roomsHeader = "Открытые комнаты";
        context.method_51433(f, roomsHeader, leftX + 8, listY + 7, TEXT_LABEL, false);
        int hdrW = f.method_1727(roomsHeader);
        String countText = String.valueOf(rooms.size());
        int cntW = f.method_1727(countText) + 8;
        int cntX = leftX + 12 + hdrW;
        MusicHudRenderer.renderRoundedRect(context, cntX, listY + 6, cntW, 11, 3, 0xCC1E293B);
        context.method_51433(f, countText, cntX + 4, listY + 7, TEXT_MUTED, false);

        int vpX = leftX + 6;
        int vpY = listY + 20;
        int vpW = innerW - 12;
        int vpH = listH - 24;
        if (vpH <= 6) {
            return;
        }

        if (rooms.isEmpty()) {
            String emptyMsg = "Открытых комнат пока нет";
            context.method_27534(f, (class_2561)class_2561.method_43470(emptyMsg), vpX + vpW / 2, vpY + (vpH - 8) / 2, TEXT_DIM);
            return;
        }

        int totalH = rooms.size() * 24;
        int maxScroll = Math.max(0, totalH - vpH);
        this.roomsScrollY = class_3532.method_15363(this.roomsScrollY, 0.0f, (float)maxScroll);
        int scroll = Math.round(this.roomsScrollY);
        int rowW = maxScroll > 0 ? vpW - 5 : vpW;

        context.method_44379(vpX, vpY, vpX + vpW, vpY + vpH);
        for (int i = 0; i < rooms.size(); i++) {
            int rowY = vpY + i * 24 - scroll;
            if (rowY + 22 < vpY || rowY > vpY + vpH) {
                continue;
            }
            PlayerBadgeManager.PublicRoomInfo pr = rooms.get(i);
            boolean hov = mouseX >= vpX && mouseX <= vpX + rowW && mouseY >= Math.max(vpY, rowY) && mouseY <= Math.min(vpY + vpH, rowY + 22);
            MusicHudRenderer.renderRoundedRect(context, vpX, rowY, rowW, 22, 4, hov ? ROW_HOVER_BG : ROW_BG);
            MusicHudRenderer.renderRoundedBorder(context, vpX, rowY, rowW, 22, 4, hov ? 0x5538BDF8 : 0x22334155, hov ? 0x3338BDF8 : 0x22334155);

            String codeStr = pr.isRadio() ? "РАДИО" : pr.code();
            int codeCol = pr.isRadio() ? AMBER : SKY_CYAN;
            int codeW = f.method_1727(codeStr) + 8;
            MusicHudRenderer.renderRoundedRect(context, vpX + 4, rowY + 4, codeW, 14, 3, 0x22000000 | (codeCol & 0xFFFFFF));
            context.method_51433(f, codeStr, vpX + 8, rowY + 7, codeCol, false);

            int curX = vpX + 4 + codeW + 5;
            if (pr.hasPassword()) {
                this.drawLockIcon(context, curX, rowY + 7, AMBER);
                curX += 8;
            }

            int joinPillW = 42;
            int joinPillX = vpX + rowW - joinPillW - 4;
            MusicHudRenderer.renderRoundedRect(context, joinPillX, rowY + 4, joinPillW, 14, 3, hov ? 0xEE1D4168 : 0xDD162940);
            MusicHudRenderer.renderRoundedBorder(context, joinPillX, rowY + 4, joinPillW, 14, 3, hov ? 0xAA38BDF8 : 0x4438BDF8, hov ? 0xAA38BDF8 : 0x4438BDF8);
            context.method_27534(f, (class_2561)class_2561.method_43470("Войти"), joinPillX + joinPillW / 2, rowY + 7, TEXT_PRIMARY);

            String srcWord = pr.isRadio() ? "радио" : (pr.fromPlugin() ? "сервер" : "облако");
            String meta = pr.membersCount() + " чел. · " + srcWord;
            int metaW = f.method_1727(meta);
            int metaX = joinPillX - 6 - metaW;
            context.method_51433(f, meta, metaX, rowY + 7, TEXT_DIM, false);

            int textMaxW = Math.max(30, metaX - curX - 6);
            String titlePart = "";
            if (pr.trackTitle() != null && !pr.trackTitle().isBlank()) {
                titlePart = (pr.trackArtist() != null && !pr.trackArtist().isBlank())
                        ? (pr.trackArtist() + " · " + pr.trackTitle())
                        : pr.trackTitle();
            }
            String hostAndTrack = titlePart.isEmpty() ? pr.hostName() : (pr.hostName() + "  " + titlePart);
            if (f.method_1727(hostAndTrack) > textMaxW) {
                hostAndTrack = f.method_27523(hostAndTrack, Math.max(12, textMaxW - 5)) + "\u2026";
            }
            int hostW = Math.min(textMaxW, f.method_1727(pr.hostName()));
            String hostDraw = f.method_1727(pr.hostName()) > textMaxW
                    ? f.method_27523(pr.hostName(), Math.max(10, textMaxW - 5)) + "\u2026"
                    : pr.hostName();
            context.method_51433(f, hostDraw, curX, rowY + 7, TEXT_PRIMARY, false);
            if (!titlePart.isEmpty() && hostW + 8 < textMaxW) {
                int remW = textMaxW - hostW - 6;
                String clippedTrack = f.method_1727(titlePart) > remW
                        ? f.method_27523(titlePart, Math.max(8, remW - 5)) + "\u2026"
                        : titlePart;
                context.method_51433(f, clippedTrack, curX + hostW + 6, rowY + 7, SKY_LIGHT, false);
            }
        }
        context.method_44380();

        if (maxScroll > 0) {
            this.renderScrollbar(context, vpX + vpW - 2, vpY + 1, vpH - 2, this.roomsScrollY, (float)maxScroll, totalH, vpH);
        }
    }

    private void renderActiveRoomTab(class_332 context, int winX, int winY, int winW, int winH, int mouseX, int mouseY) {
        class_327 f = this.field_22793;
        int pad = 8;
        int innerW = winW - pad * 2;
        int cardX = winX + pad;
        int topY = winY + 32;
        int topH = 74;

        this.drawCard(context, cardX, topY, innerW, topH);

        String roomCode = PlayerBadgeManager.INSTANCE.getCurrentRoom();
        boolean isHost = PlayerBadgeManager.INSTANCE.isRoomHost();
        boolean isRadio = PlayerBadgeManager.INSTANCE.isRoomRadio();
        String roomLabel = isRadio ? "Радио сервера" : ("Комната " + roomCode);
        context.method_51433(f, roomLabel, cardX + 8, topY + 6, TEXT_PRIMARY, false);

        String roleLine;
        int roleCol;
        if (PlayerBadgeManager.INSTANCE.isHostReconnecting()) {
            roleLine = "Ждём хоста (" + PlayerBadgeManager.INSTANCE.getHostReconnectGraceSec() + " с)";
            roleCol = AMBER;
        } else if (isHost) {
            roleLine = "Вы ведёте";
            roleCol = SKY_CYAN;
        } else {
            roleLine = "Ведёт " + PlayerBadgeManager.INSTANCE.getRoomHostName();
            roleCol = TEXT_MUTED;
        }
        String srcSuffix = PlayerBadgeManager.INSTANCE.getActiveRoomTransport() == PlayerBadgeManager.RoomTransport.RELAY
                ? " · облако"
                : " · сервер";
        context.method_51433(f, roleLine + srcSuffix, cardX + 8, topY + 17, roleCol, false);

        context.method_25294(cardX + 8, topY + 29, cardX + innerW - 8, topY + 30, HAIRLINE);

        TrackState track = isHost
                ? (NowPlayingClient.INSTANCE != null ? NowPlayingClient.INSTANCE.getState() : null)
                : PlayerBadgeManager.INSTANCE.getSyncedTrack();
        if (track != null && track.isActive()) {
            String mainTrack = track.artist() != null && !track.artist().isBlank()
                    ? (track.artist() + " · " + track.title())
                    : track.title();
            int maxTW = innerW - 16;
            if (f.method_1727(mainTrack) > maxTW) {
                mainTrack = f.method_27523(mainTrack, Math.max(12, maxTW - 5)) + "\u2026";
            }
            context.method_51433(f, mainTrack, cardX + 8, topY + 35, TEXT_PRIMARY, false);

            long posMs = isHost ? track.getInterpolatedPositionMs() : PlayerBadgeManager.INSTANCE.computeSyncedTargetPosMs(track);
            long durMs = Math.max(0L, track.durationMs());
            float frac = durMs > 0L ? Math.max(0.0f, Math.min(1.0f, (float)posMs / (float)durMs)) : 0.0f;

            int barX = cardX + 8;
            int barY = topY + 48;
            int barW = innerW - 16;
            MusicHudRenderer.renderRoundedRect(context, barX, barY, barW, 3, 1, 0xFF1E293B);
            if (frac > 0.0f) {
                int fillW = Math.max(3, Math.round((float)barW * frac));
                MusicHudRenderer.renderRoundedRect(context, barX, barY, fillW, 3, 1, track.isPlaying() ? SKY_CYAN : TEXT_DIM);
            }

            String timeStr = formatMmSs(posMs) + (durMs > 0L ? (" / " + formatMmSs(durMs)) : "");
            context.method_51433(f, timeStr, barX, topY + 56, TEXT_MUTED, false);

            String syncRight = isHost
                    ? ("Слушателей: " + Math.max(0, PlayerBadgeManager.INSTANCE.getRoomMembers().size() - 1))
                    : LocalMusicPlayer.getInstance().getSyncStatusText();
            int syncCol = isHost ? EMERALD : LocalMusicPlayer.getInstance().getSyncStatusColor();
            int srW = f.method_1727(syncRight);
            context.method_51433(f, syncRight, cardX + innerW - 8 - srW, topY + 56, syncCol, false);
        } else {
            String idleMsg = isHost ? "Включите музыку в плеере, чтобы транслировать её" : "Хост пока ничего не включил";
            if (f.method_1727(idleMsg) > innerW - 16) {
                idleMsg = f.method_27523(idleMsg, Math.max(12, innerW - 22)) + "\u2026";
            }
            context.method_51433(f, idleMsg, cardX + 8, topY + 42, TEXT_DIM, false);
        }

        int listY = winY + 112;
        int listH = (winY + winH - 24) - listY;
        this.drawCard(context, cardX, listY, innerW, listH);

        List<PlayerBadgeManager.RoomMember> members = PlayerBadgeManager.INSTANCE.getRoomMembers();
        context.method_51433(f, "Участники · " + members.size(), cardX + 8, listY + 7, TEXT_LABEL, false);

        int vpX = cardX + 6;
        int vpY = listY + 20;
        int vpW = innerW - 12;
        int vpH = listH - 24;
        if (vpH <= 6) {
            return;
        }
        if (members.isEmpty()) {
            String waitMsg = "Поделитесь кодом " + roomCode + " с друзьями";
            context.method_27534(f, (class_2561)class_2561.method_43470(waitMsg), vpX + vpW / 2, vpY + (vpH - 8) / 2, TEXT_DIM);
            return;
        }

        int totalH = members.size() * 22;
        int maxScroll = Math.max(0, totalH - vpH);
        this.membersScrollY = class_3532.method_15363(this.membersScrollY, 0.0f, (float)maxScroll);
        int scroll = Math.round(this.membersScrollY);
        int rowW = vpW - 6;

        String localName = this.field_22787 != null && this.field_22787.field_1724 != null
                ? this.field_22787.field_1724.method_5477().getString()
                : "";

        context.method_44379(vpX, vpY, vpX + vpW, vpY + vpH);
        for (int i = 0; i < members.size(); i++) {
            int rowY = vpY + i * 22 - scroll;
            if (rowY + 20 < vpY || rowY > vpY + vpH) {
                continue;
            }
            PlayerBadgeManager.RoomMember m = members.get(i);
            boolean hov = mouseX >= vpX && mouseX <= vpX + rowW && mouseY >= Math.max(vpY, rowY) && mouseY <= Math.min(vpY + vpH, rowY + 20);
            MusicHudRenderer.renderRoundedRect(context, vpX, rowY, rowW, 20, 4, hov ? ROW_HOVER_BG : ROW_BG);

            int dotCol = m.isHost() ? AMBER : EMERALD;
            MusicHudRenderer.renderRoundedRect(context, vpX + 6, rowY + 8, 4, 4, 2, dotCol);

            boolean isSelf = !localName.isEmpty() && localName.equalsIgnoreCase(m.name());
            String roleSuffix = m.isHost() ? " · хост" : (isSelf ? " · вы" : "");
            int pingVal = m.pingMs() > 0 ? m.pingMs() : (isSelf ? PlayerBadgeManager.INSTANCE.getRelayPingMs() : 0);
            String pingStr = pingVal > 0 ? (pingVal + " мс") : "";

            int controlsRightX = vpX + rowW - 6;
            boolean showModActions = isHost && !m.isHost() && !isSelf;
            if (showModActions) {
                int banX = vpX + rowW - 30;
                int kickX = banX - 30;
                int hostX = kickX - 34;
                this.drawMiniActionPill(context, f, hostX, rowY + 3, 31, 14, "Хост", SKY_CYAN, mouseX, mouseY);
                this.drawMiniActionPill(context, f, kickX, rowY + 3, 27, 14, "Кик", AMBER, mouseX, mouseY);
                this.drawMiniActionPill(context, f, banX, rowY + 3, 28, 14, "Бан", ROSE, mouseX, mouseY);
                controlsRightX = hostX - 6;
            }

            if (!pingStr.isEmpty()) {
                int pw = f.method_1727(pingStr);
                context.method_51433(f, pingStr, controlsRightX - pw, rowY + 6, TEXT_DIM, false);
                controlsRightX -= pw + 8;
            }

            int maxNameW = Math.max(30, controlsRightX - (vpX + 15));
            String fullLabel = m.name() + roleSuffix;
            if (f.method_1727(fullLabel) > maxNameW) {
                fullLabel = f.method_27523(fullLabel, Math.max(10, maxNameW - 5)) + "\u2026";
            }
            context.method_51433(f, fullLabel, vpX + 15, rowY + 6, m.isHost() ? TEXT_PRIMARY : TEXT_LABEL, false);
        }
        context.method_44380();

        if (maxScroll > 0) {
            this.renderScrollbar(context, vpX + vpW - 2, vpY + 1, vpH - 2, this.membersScrollY, (float)maxScroll, totalH, vpH);
        }
    }

    private void drawMiniActionPill(class_332 context, class_327 f, int x, int y, int w, int h, String label, int accentCol, int mouseX, int mouseY) {
        boolean hov = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        int bg = hov ? (0x55000000 | (accentCol & 0xFFFFFF)) : 0xCC151D2B;
        int bdr = hov ? accentCol : (0x44000000 | (accentCol & 0xFFFFFF));
        MusicHudRenderer.renderRoundedRect(context, x, y, w, h, 3, bg);
        MusicHudRenderer.renderRoundedBorder(context, x, y, w, h, 3, bdr, bdr);
        context.method_27534(f, (class_2561)class_2561.method_43470(label), x + w / 2, y + 3, hov ? TEXT_PRIMARY : TEXT_LABEL);
    }

    private void renderNetworkTab(class_332 context, int winX, int winY, int winW, int winH) {
        class_327 f = this.field_22793;
        int pad = 8;
        int cardX = winX + pad;
        int cardW = winW - pad * 2;

        int c1Y = winY + 32;
        int c1H = 92;
        this.drawCard(context, cardX, c1Y, cardW, c1H);
        context.method_51433(f, "Соединение", cardX + 8, c1Y + 7, TEXT_LABEL, false);

        SyncClockEstimator clk = PlayerBadgeManager.INSTANCE.getClockEstimator();
        int ping = PlayerBadgeManager.INSTANCE.getRelayPingMs();
        long drift = LocalMusicPlayer.getInstance().getLastCalculatedDriftMs();
        String pingVal = clk.isLocked()
                ? (ping + " мс · разброс " + clk.getJitterMs() + " мс")
                : (ping > 0 ? (ping + " мс") : "ожидание");
        String driftVal = (drift > 0L ? "+" : "") + drift + " мс";

        this.renderKeyValRow(context, f, cardX + 8, c1Y + 21, cardW - 16, "Канал", PlayerBadgeManager.INSTANCE.getTransportDisplayName(), SKY_LIGHT);
        this.renderKeyValRow(context, f, cardX + 8, c1Y + 33, cardW - 16, "Задержка", pingVal, TEXT_PRIMARY);
        this.renderKeyValRow(context, f, cardX + 8, c1Y + 45, cardW - 16, "Звук", LocalMusicPlayer.getInstance().getStreamSourceInfo(), TEXT_PRIMARY);
        this.renderKeyValRow(context, f, cardX + 8, c1Y + 57, cardW - 16, "Точность", driftVal, Math.abs(drift) > 350L ? AMBER : EMERALD);

        int c2Y = winY + 130;
        int c2H = (winY + winH - 24) - c2Y;
        this.drawCard(context, cardX, c2Y, cardW, c2H);
        context.method_51433(f, "Звук рядом и кэш", cardX + 8, c2Y + 7, TEXT_LABEL, false);
        this.renderKeyValRow(context, f, cardX + 8, c2Y + 21, cardW - 16, "Кэш треков", this.getCacheStatsText(), TEXT_PRIMARY);
        if (PlayerBadgeManager.INSTANCE.isProximityListeningActive()) {
            String proxWho = String.format(
                    Locale.ROOT,
                    "%s (%.1f м)",
                    PlayerBadgeManager.INSTANCE.getProximityHostName(),
                    PlayerBadgeManager.INSTANCE.getProximityDistanceBlocks()
            );
            this.renderKeyValRow(context, f, cardX + 8, c2Y + 33, cardW - 16, "Рядом играет", proxWho, EMERALD);
        }
    }

    private void renderKeyValRow(class_332 context, class_327 f, int x, int y, int w, String key, String val, int valColor) {
        context.method_51433(f, key, x, y, TEXT_MUTED, false);
        String drawVal = val != null ? val : "";
        int maxValW = Math.max(40, w - f.method_1727(key) - 10);
        if (f.method_1727(drawVal) > maxValW) {
            drawVal = f.method_27523(drawVal, Math.max(12, maxValW - 5)) + "\u2026";
        }
        int vw = f.method_1727(drawVal);
        context.method_51433(f, drawVal, x + w - vw, y, valColor, false);
    }

    private void renderScrollbar(class_332 context, int sbX, int trackY, int trackH, float scrollY, float maxScroll, int totalH, int vpH) {
        context.method_25294(sbX, trackY, sbX + 2, trackY + trackH, 0x281E293B);
        int thumbH = Math.max(14, Math.min(trackH, Math.round((float)trackH * ((float)vpH / (float)Math.max(1, totalH)))));
        float frac = maxScroll > 0.0f ? class_3532.method_15363(scrollY / maxScroll, 0.0f, 1.0f) : 0.0f;
        int thumbY = trackY + Math.round((float)(trackH - thumbH) * frac);
        MusicHudRenderer.renderRoundedRect(context, sbX, thumbY, 2, thumbH, 1, 0x8838BDF8);
    }

    private void renderFooter(class_332 context, int winX, int winY, int winW, int winH) {
        class_327 f = this.field_22793;
        int footerTextY = winY + winH - 13;
        String hint = "Enter: вход · Esc: закрыть";
        int hintW = f.method_1727(hint);
        context.method_51433(f, hint, winX + winW - 8 - hintW, footerTextY, TEXT_DIM, false);

        String fbMsg = PlayerBadgeManager.INSTANCE.getUiFeedbackMessage();
        long fbAge = System.currentTimeMillis() - PlayerBadgeManager.INSTANCE.getUiFeedbackTimeMs();
        String leftText;
        int leftCol;
        if (fbMsg != null && !fbMsg.isEmpty() && fbAge >= 0L && fbAge < 7000L) {
            leftText = fbMsg;
            leftCol = switch (PlayerBadgeManager.INSTANCE.getUiFeedbackLevel()) {
                case SUCCESS -> 0xFF6EE7B7;
                case INFO -> SKY_LIGHT;
                case WARN -> 0xFFFCD34D;
                case ERROR -> 0xFFFDA4AF;
                case NONE -> TEXT_MUTED;
            };
        } else {
            leftText = "С модом в сети: " + PlayerBadgeManager.INSTANCE.getModUsersCount();
            if (PlayerBadgeManager.INSTANCE.isProximityListeningActive()) {
                leftText += " · Рядом: " + PlayerBadgeManager.INSTANCE.getProximityHostName();
            }
            leftCol = TEXT_MUTED;
        }
        int maxLeftW = Math.max(40, (winX + winW - 8 - hintW - 10) - (winX + 8));
        if (f.method_1727(leftText) > maxLeftW) {
            leftText = f.method_27523(leftText, Math.max(12, maxLeftW - 5)) + "\u2026";
        }
        context.method_51433(f, leftText, winX + 8, footerTextY, leftCol, false);
    }

    private static String formatMmSs(long ms) {
        long sec = Math.max(0L, ms / 1000L);
        return String.format(Locale.ROOT, "%d:%02d", sec / 60L, sec % 60L);
    }
}
