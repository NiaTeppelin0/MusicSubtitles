package com.example.yandexmusichud.hud;

import com.example.yandexmusichud.local.LocalMusicPlayer;
import com.example.yandexmusichud.network.SyncClockEstimator;
import com.example.yandexmusichud.network.TrackState;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_11908;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_437;
import org.lwjgl.glfw.GLFW;

public class MusicSyncScreen extends class_437 {
    private static final Pattern NON_ALNUM_PATTERN = Pattern.compile("[^A-Z0-9]");
    private final class_437 parent;
    private int selectedTab = 0;
    private boolean lastKnownInRoom = false;
    private boolean lastKnownIsHost = false;
    private boolean lastKnownPluginState = false;
    private int lastKnownRoomsSignature = 0;
    private int lastKnownMembersSignature = 0;
    private ModernTextFieldWidget roomInputField;
    private ModernTextFieldWidget createPasswordField;
    private ModernTextFieldWidget joinPasswordField;
    private String draftCreatePwd = "";
    private String draftRoomCode = "";
    private String draftJoinPwd = "";
    private int draftFocusField = 0;
    private final List<AmbientParticle> bgParticles = new ArrayList<>();
    private final Random random = new Random();
    private boolean particlesInit = false;
    private boolean requestedRoomsOnOpen = false;
    private String statusFeedback = "";
    private int statusFeedbackColor = 0xFFFFFFFF;
    private long statusFeedbackTime = 0L;
    private long lastCacheStatsCheckMs = 0L;
    private String cachedCacheStatsLine = "§7Кэш: §f0 файлов (0.0 МБ)";

    public MusicSyncScreen(class_437 parent) {
        super((class_2561)class_2561.method_43470("Синхронизация музыки"));
        this.parent = parent;
    }

    private void initParticles(int w, int h) {
        if (this.particlesInit) {
            return;
        }
        this.particlesInit = true;
        String[] symbols = new String[]{"\u266a", "\u266b", "\u2726", "\u2736", "\u25cf"};
        int[] colors = new int[]{0x00F5D4, 0x7B2CBF, 0x00BBF9, 0xFEE440, 0xF15BB5};
        for (int i = 0; i < 30; i++) {
            float x = this.random.nextFloat() * (float)w;
            float y = this.random.nextFloat() * (float)h;
            float vx = (this.random.nextFloat() - 0.5f) * 0.45f;
            float vy = -0.2f - this.random.nextFloat() * 0.45f;
            float size = 0.4f + this.random.nextFloat() * 0.6f;
            int col = colors[this.random.nextInt(colors.length)];
            String sym = symbols[this.random.nextInt(symbols.length)];
            this.bgParticles.add(new AmbientParticle(x, y, vx, vy, size, col, sym));
        }
    }

    public void refreshUI() {
        this.method_25426();
    }

    private int computeRoomsSignature(List<PlayerBadgeManager.PublicRoomInfo> rooms) {
        int hash = rooms.size();
        for (PlayerBadgeManager.PublicRoomInfo r : rooms) {
            hash = 31 * hash + r.code().hashCode() + r.membersCount();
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
        this.lastKnownRoomsSignature = this.computeRoomsSignature(PlayerBadgeManager.INSTANCE.getPublicRooms());
        this.lastKnownMembersSignature = this.computeMembersSignature(PlayerBadgeManager.INSTANCE.getRoomMembers());

        int w = this.field_22789;
        int h = this.field_22790;
        this.initParticles(w, h);

        int cardW = Math.min(w - 32, 438);
        int cardH = Math.min(258, h - 20);
        int cardX = (w - cardW) / 2;
        int cardY = Math.max(10, (h - cardH) / 2);

        int tabBtnW = (cardW - 40) / 2;
        ModernButtonWidget membersTabBtn = new ModernButtonWidget(cardX + 16, cardY + 36, tabBtnW, 20, (class_2561)class_2561.method_43470("👥 Комната"), btn -> {
            this.selectedTab = 0;
            this.playClickSound();
            this.method_25426();
        });
        membersTabBtn.setPrimary(this.selectedTab == 0);
        this.method_37063(membersTabBtn);

        ModernButtonWidget diagTabBtn = new ModernButtonWidget(cardX + 16 + tabBtnW + 8, cardY + 36, tabBtnW, 20, (class_2561)class_2561.method_43470("📊 Диагностика"), btn -> {
            this.selectedTab = 1;
            this.playClickSound();
            this.method_25426();
        });
        diagTabBtn.setPrimary(this.selectedTab == 1);
        this.method_37063(diagTabBtn);

        if (this.selectedTab == 0) {
            this.initMembersTab(cardX, cardY, cardW, cardH);
        } else {
            this.initDiagTab(cardX, cardY, cardW, cardH);
        }

        ModernButtonWidget backBtn = new ModernButtonWidget(cardX + 16, cardY + cardH - 25, 72, 18, (class_2561)class_2561.method_43470("← Назад"), btn -> {
            this.playClickSound();
            this.closeScreen();
        });
        this.method_37063(backBtn);
    }

    private void initMembersTab(int cardX, int cardY, int cardW, int cardH) {
        boolean inRoom = PlayerBadgeManager.INSTANCE.isInRoom();
        if (inRoom) {
            this.createPasswordField = null;
            this.roomInputField = null;
            this.joinPasswordField = null;
            String roomCode = PlayerBadgeManager.INSTANCE.getCurrentRoom();
            boolean isHost = PlayerBadgeManager.INSTANCE.isRoomHost();
            ModernButtonWidget copyBtn = new ModernButtonWidget(cardX + cardW - 162, cardY + 60, 72, 18, (class_2561)class_2561.method_43470("📋 Код"), btn -> {
                this.playClickSound();
                if (roomCode != null) {
                    GLFW.glfwSetClipboardString(class_310.method_1551().method_22683().method_4490(), roomCode);
                    this.setFeedback("§aКод скопирован", 0xFF00F5D4);
                }
            });
            this.method_37063(copyBtn);

            ModernButtonWidget leaveBtn = new ModernButtonWidget(cardX + cardW - 86, cardY + 60, 70, 18, (class_2561)class_2561.method_43470("Выйти"), btn -> {
                this.playClickSound();
                PlayerBadgeManager.INSTANCE.leaveRoom();
                this.setFeedback("§7Вы вышли из комнаты", 0xFFAAAAAA);
                this.method_25426();
            });
            leaveBtn.setCustomBgColor(0xCC771111);
            this.method_37063(leaveBtn);

            if (isHost) {
                List<PlayerBadgeManager.RoomMember> members = PlayerBadgeManager.INSTANCE.getRoomMembers();
                int listY = cardY + 114;
                int maxItems = Math.min(members.size(), 5);
                for (int i = 0; i < maxItems; i++) {
                    PlayerBadgeManager.RoomMember m = members.get(i);
                    if (!m.isHost()) {
                        int btnY = listY + i * 20 + 1;
                        int banX = cardX + cardW - 52;
                        int kickX = cardX + cardW - 86;
                        int crownX = cardX + cardW - 108;
                        ModernButtonWidget hostBtn = new ModernButtonWidget(crownX, btnY, 19, 16, (class_2561)class_2561.method_43470("👑"), btn -> {
                            this.playClickSound();
                            String id = (m.uuid() != null && !m.uuid().isEmpty()) ? m.uuid() : m.name();
                            PlayerBadgeManager.INSTANCE.transferHost(id);
                            this.setFeedback("§eХост передан: " + m.name(), 0xFFFFAA00);
                            this.method_25426();
                        });
                        hostBtn.setCustomBgColor(0xCC284266);
                        this.method_37063(hostBtn);

                        ModernButtonWidget kickBtn = new ModernButtonWidget(kickX, btnY, 31, 16, (class_2561)class_2561.method_43470("Кик"), btn -> {
                            this.playClickSound();
                            String id = (m.uuid() != null && !m.uuid().isEmpty()) ? m.uuid() : m.name();
                            PlayerBadgeManager.INSTANCE.kickPlayer(id);
                            this.setFeedback("§cИсключен: " + m.name(), 0xFFFF5555);
                            this.method_25426();
                        });
                        kickBtn.setCustomBgColor(0xCC663300);
                        this.method_37063(kickBtn);

                        ModernButtonWidget banBtn = new ModernButtonWidget(banX, btnY, 32, 16, (class_2561)class_2561.method_43470("Бан"), btn -> {
                            this.playClickSound();
                            String id = (m.uuid() != null && !m.uuid().isEmpty()) ? m.uuid() : m.name();
                            PlayerBadgeManager.INSTANCE.banPlayer(id);
                            this.setFeedback("§4Заблокирован: " + m.name(), 0xFFFF2222);
                            this.method_25426();
                        });
                        banBtn.setCustomBgColor(0xCC771111);
                        this.method_37063(banBtn);
                    }
                }
            }
        } else {
            List<PlayerBadgeManager.PublicRoomInfo> publicRooms = PlayerBadgeManager.INSTANCE.getPublicRooms();
            boolean showProx = PlayerBadgeManager.INSTANCE.isServerProximityEnabled();
            boolean hasBottomStrip = !publicRooms.isEmpty() || showProx;

            int innerW = cardW - 32;
            int colGap = 8;
            int colW = (innerW - colGap) / 2;
            int bottomReserve = hasBottomStrip ? 52 : 32;
            int colH = cardH - 62 - bottomReserve;

            int col1X = cardX + 16;
            int col1Y = cardY + 62;

            this.createPasswordField = new ModernTextFieldWidget(this.field_22793, col1X + 10, col1Y + 46, colW - 20, 18, (class_2561)class_2561.method_43470("Пароль"));
            this.createPasswordField.method_1880(32);
            this.createPasswordField.setPlaceholder("Без пароля");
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

            ModernButtonWidget createBtn = new ModernButtonWidget(col1X + 10, col1Y + colH - 24, colW - 20, 18, (class_2561)class_2561.method_43470("Создать комнату"), btn -> {
                this.playClickSound();
                String pwd = (this.createPasswordField != null) ? this.createPasswordField.method_1882().trim() : null;
                this.draftCreatePwd = "";
                PlayerBadgeManager.INSTANCE.createRoom(pwd);
                this.setFeedback("§eСоздание комнаты...", 0xFFFFAA00);
                this.method_25426();
            });
            createBtn.setPrimary(true);
            this.method_37063(createBtn);

            int col2X = col1X + colW + colGap;
            int col2Y = col1Y;

            int codeW = colW - 20 - 46;
            this.roomInputField = new ModernTextFieldWidget(this.field_22793, col2X + 10, col2Y + 46, codeW, 18, (class_2561)class_2561.method_43470("Код"));
            this.roomInputField.method_1880(5);
            this.roomInputField.setPlaceholder("КОД");
            if (!this.draftRoomCode.isEmpty()) {
                this.roomInputField.method_1852(this.draftRoomCode);
            }
            this.roomInputField.method_1863(val -> {
                this.draftRoomCode = val;
            });
            this.method_37063(this.roomInputField);
            if (this.draftFocusField == 2) {
                this.roomInputField.method_25365(true);
                this.method_25395(this.roomInputField);
            }

            ModernButtonWidget pasteBtn = new ModernButtonWidget(col2X + 10 + codeW + 4, col2Y + 46, 42, 18, (class_2561)class_2561.method_43470("Встав."), btn -> {
                this.playClickSound();
                String cb = GLFW.glfwGetClipboardString(class_310.method_1551().method_22683().method_4490());
                if (cb != null) {
                    String clean = NON_ALNUM_PATTERN.matcher(cb.trim().toUpperCase(Locale.ROOT)).replaceAll("");
                    if (clean.length() > 5) {
                        clean = clean.substring(0, 5);
                    }
                    this.roomInputField.method_1852(clean);
                }
            });
            this.method_37063(pasteBtn);

            this.joinPasswordField = new ModernTextFieldWidget(this.field_22793, col2X + 10, col2Y + 80, colW - 20, 18, (class_2561)class_2561.method_43470("Пароль"));
            this.joinPasswordField.method_1880(32);
            this.joinPasswordField.setPlaceholder("Пароль (если есть)");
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

            ModernButtonWidget joinBtn = new ModernButtonWidget(col2X + 10, col2Y + colH - 24, colW - 20, 18, (class_2561)class_2561.method_43470("Подключиться"), btn -> {
                this.playClickSound();
                String code = this.roomInputField.method_1882().trim().toUpperCase(Locale.ROOT);
                String pwd = this.joinPasswordField.method_1882().trim();
                if (!code.isEmpty()) {
                    PlayerBadgeManager.INSTANCE.joinRoom(code, pwd.isEmpty() ? null : pwd);
                    this.setFeedback("§eВход в " + code + "...", 0xFFFFAA00);
                    this.method_25426();
                }
            });
            this.method_37063(joinBtn);

            if (hasBottomStrip) {
                int stripY = cardY + cardH - 46;
                int rightCursor = cardX + cardW - 16;
                if (showProx) {
                    boolean active = PlayerBadgeManager.INSTANCE.isProximityBroadcast() || PlayerBadgeManager.INSTANCE.isProximityListen();
                    String proxLabel = active ? "🔊 Рядом: Вкл" : "🔊 Рядом: Выкл";
                    int pW = 94;
                    rightCursor -= pW;
                    ModernButtonWidget proxBtn = new ModernButtonWidget(rightCursor, stripY, pW, 16, (class_2561)class_2561.method_43470(proxLabel), btn -> {
                        this.playClickSound();
                        boolean next = !(PlayerBadgeManager.INSTANCE.isProximityBroadcast() || PlayerBadgeManager.INSTANCE.isProximityListen());
                        PlayerBadgeManager.INSTANCE.setProximityMode(next, next);
                        this.setFeedback(next ? "§a3D звук рядом включен" : "§73D звук рядом выключен", next ? 0xFF00F5D4 : 0xFFAAAAAA);
                        this.method_25426();
                    });
                    if (active) {
                        proxBtn.setPrimary(true);
                    }
                    this.method_37063(proxBtn);
                    rightCursor -= 6;
                }
                int chipX = cardX + 16;
                int maxRooms = Math.min(publicRooms.size(), 2);
                for (int i = 0; i < maxRooms; i++) {
                    PlayerBadgeManager.PublicRoomInfo pr = publicRooms.get(i);
                    String label = (pr.isRadio() ? "📻 " : "▶ ") + pr.code() + (pr.hasPassword() ? " 🔒" : "") + " (" + pr.membersCount() + ")";
                    int chipW = Math.min(138, Math.max(78, this.field_22793.method_1727(label) + 14));
                    if (chipX + chipW > rightCursor) {
                        break;
                    }
                    ModernButtonWidget roomBtn = new ModernButtonWidget(chipX, stripY, chipW, 16, (class_2561)class_2561.method_43470(label), btn -> {
                        this.playClickSound();
                        if (pr.hasPassword()) {
                            if (this.roomInputField != null) {
                                this.roomInputField.method_1852(pr.code());
                            }
                            this.setFeedback("§eВведите пароль для " + pr.code(), 0xFFFFAA00);
                        } else {
                            PlayerBadgeManager.INSTANCE.joinRoom(pr.code(), null);
                            this.setFeedback("§eВход в " + pr.code() + "...", 0xFFFFAA00);
                        }
                    });
                    this.method_37063(roomBtn);
                    chipX += chipW + 5;
                }
            }
        }
    }

    private void initDiagTab(int cardX, int cardY, int cardW, int cardH) {
        ModernButtonWidget resyncBtn = new ModernButtonWidget(cardX + cardW - 178, cardY + cardH - 25, 82, 18, (class_2561)class_2561.method_43470("⚡ Синхрон."), btn -> {
            this.playClickSound();
            PlayerBadgeManager.INSTANCE.requestResync();
            TrackState st = PlayerBadgeManager.INSTANCE.getSyncedTrack();
            if (st != null && st.isActive()) {
                LocalMusicPlayer.getInstance().syncToTrack(st, true);
                this.setFeedback("§aЗапрос отправлен", 0xFF00F5D4);
            } else {
                this.setFeedback("§7Нет активного трека", 0xFFAAAAAA);
            }
        });
        this.method_37063(resyncBtn);

        ModernButtonWidget clearCacheBtn = new ModernButtonWidget(cardX + cardW - 90, cardY + cardH - 25, 74, 18, (class_2561)class_2561.method_43470("Очистить"), btn -> {
            this.playClickSound();
            this.clearTrackCache();
            this.setFeedback("§aКэш очищен", 0xFF00F5D4);
        });
        this.method_37063(clearCacheBtn);
    }

    private void setFeedback(String msg, int color) {
        this.statusFeedback = msg;
        this.statusFeedbackColor = color;
        this.statusFeedbackTime = System.currentTimeMillis();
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

    private String getCacheStatsLine() {
        long now = System.currentTimeMillis();
        if (now - this.lastCacheStatsCheckMs < 1500L) {
            return this.cachedCacheStatsLine;
        }
        this.lastCacheStatsCheckMs = now;
        long[] cStats = this.getCacheStats();
        double mb = (double)cStats[1] / (1024.0 * 1024.0);
        this.cachedCacheStatsLine = String.format(Locale.ROOT, "§7Кэш потоков: §f%d файлов (%.1f МБ)", cStats[0], mb);
        return this.cachedCacheStatsLine;
    }

    private long[] getCacheStats() {
        long count = 0L;
        long totalBytes = 0L;
        try {
            Path cacheDir = FabricLoader.getInstance().getConfigDir().resolve("yandexmusichud").resolve("cache");
            if (Files.exists(cacheDir)) {
                File[] files = cacheDir.toFile().listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (f.isFile()) {
                            count++;
                            totalBytes += f.length();
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return new long[]{count, totalBytes};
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
        return super.method_25404(input);
    }

    @Override
    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        int w = this.field_22789;
        int h = this.field_22790;
        context.method_25294(0, 0, w, h, 0xCC090C12);

        float dt60 = Math.min(3.0f, delta);
        for (AmbientParticle p : this.bgParticles) {
            p.update(w, h, dt60);
            int a = (int)(p.alpha * 120.0f);
            if (a > 3) {
                context.method_51433(this.field_22793, p.symbol, (int)p.x, (int)p.y, a << 24 | (p.color & 0xFFFFFF), false);
            }
        }

        class_327 f = this.field_22793;
        int cardW = Math.min(w - 32, 438);
        int cardH = Math.min(258, h - 20);
        int cardX = (w - cardW) / 2;
        int cardY = Math.max(10, (h - cardH) / 2);

        MusicHudRenderer.renderRoundedRect(context, cardX, cardY, cardW, cardH, 8, 0xEE121624);
        MusicHudRenderer.renderRoundedBorder(context, cardX, cardY, cardW, cardH, 8, 0xFF00F5D4, 0x5500F5D4);

        context.method_51433(f, "§b♫ СОВМЕСТНОЕ ПРОСЛУШИВАНИЕ", cardX + 16, cardY + 11, -1, true);
        context.method_51433(f, "§7Слушайте музыку вместе с друзьями в реальном времени", cardX + 16, cardY + 22, 0xFF888899, false);

        PlayerBadgeManager.SyncTransportMode mode = PlayerBadgeManager.INSTANCE.getTransportMode();
        int ping = PlayerBadgeManager.INSTANCE.getRelayPingMs();
        String badgeText;
        int badgeColor;
        if (mode == PlayerBadgeManager.SyncTransportMode.PLUGIN) {
            badgeText = "Плагин · " + ping + " мс";
            badgeColor = 0xFF00F5D4;
        } else if (mode == PlayerBadgeManager.SyncTransportMode.RUST_RELAY) {
            badgeText = "Rust v2 · " + ping + " мс";
            badgeColor = 0xFF38BDF8;
        } else {
            badgeText = "Нет связи";
            badgeColor = 0xFFFF6B6B;
        }
        int badgeW = f.method_1727(badgeText) + 12;
        int badgeX = cardX + cardW - 16 - badgeW;
        MusicHudRenderer.renderRoundedRect(context, badgeX, cardY + 10, badgeW, 14, 4, 0x33000000 | (badgeColor & 0x00FFFFFF));
        MusicHudRenderer.renderRoundedBorder(context, badgeX, cardY + 10, badgeW, 14, 4, badgeColor, badgeColor);
        context.method_51433(f, badgeText, badgeX + 6, cardY + 13, badgeColor, false);

        boolean curInRoom = PlayerBadgeManager.INSTANCE.isInRoom();
        boolean curIsHost = PlayerBadgeManager.INSTANCE.isRoomHost();
        boolean curPlugin = PlayerBadgeManager.INSTANCE.isPluginAvailable();
        int curRoomsSig = this.computeRoomsSignature(PlayerBadgeManager.INSTANCE.getPublicRooms());
        int curMembersSig = this.computeMembersSignature(PlayerBadgeManager.INSTANCE.getRoomMembers());
        if (curInRoom != this.lastKnownInRoom || curPlugin != this.lastKnownPluginState || (!curInRoom && curRoomsSig != this.lastKnownRoomsSignature) || (curInRoom && (curIsHost != this.lastKnownIsHost || curMembersSig != this.lastKnownMembersSignature))) {
            this.lastKnownInRoom = curInRoom;
            this.lastKnownIsHost = curIsHost;
            this.lastKnownPluginState = curPlugin;
            this.lastKnownRoomsSignature = curRoomsSig;
            this.lastKnownMembersSignature = curMembersSig;
            this.method_25426();
            return;
        }

        if (this.selectedTab == 0) {
            this.renderMembersTab(context, f, cardX, cardY, cardW, cardH);
        } else {
            this.renderDiagTab(context, f, cardX, cardY, cardW, cardH);
        }

        if (!this.statusFeedback.isEmpty() && System.currentTimeMillis() - this.statusFeedbackTime < 4000L) {
            context.method_51433(f, this.statusFeedback, cardX + 94, cardY + cardH - 20, this.statusFeedbackColor, true);
        }

        super.method_25394(context, mouseX, mouseY, delta);
    }

    private void renderMembersTab(class_332 context, class_327 f, int cardX, int cardY, int cardW, int cardH) {
        boolean inRoom = PlayerBadgeManager.INSTANCE.isInRoom();
        if (inRoom) {
            String roomCode = PlayerBadgeManager.INSTANCE.getCurrentRoom();
            boolean isHost = PlayerBadgeManager.INSTANCE.isRoomHost();
            String hostName = isHost ? "Вы (Хост)" : PlayerBadgeManager.INSTANCE.getRoomHostName();
            String pwdLabel = PlayerBadgeManager.INSTANCE.isRoomRadio()
                    ? " §6[Радио]"
                    : (PlayerBadgeManager.INSTANCE.roomHasPassword() ? " §6[Пароль]" : " §7[Открытая]");

            context.method_51433(f, "§fКомната: §e§l" + roomCode + pwdLabel, cardX + 16, cardY + 63, -1, true);
            context.method_51433(f, "§7Организатор: §b" + hostName, cardX + 16, cardY + 77, 0xFFCCCCCC, false);
            String roleText = isHost ? "§6👑 Вы ведете эфир" : "§b🎧 Синхронизация с хостом";
            int roleW = f.method_1727(roleText);
            context.method_51433(f, roleText, cardX + cardW - 16 - roleW, cardY + 77, -1, false);

            List<PlayerBadgeManager.RoomMember> members = PlayerBadgeManager.INSTANCE.getRoomMembers();
            int listY = cardY + 98;
            context.method_51433(f, "§aУчастники (" + members.size() + "):", cardX + 16, listY, 0xFF00F5D4, false);

            int startItemY = cardY + 114;
            int maxItems = Math.min(members.size(), 5);
            for (int i = 0; i < maxItems; i++) {
                PlayerBadgeManager.RoomMember m = members.get(i);
                int itemY = startItemY + i * 20;
                int rowBg = (i % 2 == 0) ? 0x22FFFFFF : 0x11FFFFFF;
                MusicHudRenderer.renderRoundedRect(context, cardX + 16, itemY, cardW - 32, 18, 4, rowBg);
                MusicHudRenderer.renderRoundedBorder(context, cardX + 16, itemY, cardW - 32, 18, 4, 0x3300F5D4, 0x1100F5D4);
                String badge = m.isHost() ? "§6👑 Хост" : "§b🎧 Слушатель";
                context.method_51433(f, badge, cardX + 22, itemY + 5, -1, false);
                context.method_51433(f, "§f" + f.method_27523(m.name(), 115), cardX + 95, itemY + 5, -1, false);
                int ping = m.pingMs() > 0 ? m.pingMs() : PlayerBadgeManager.INSTANCE.getRelayPingMs();
                String telemetryStr = m.isHost()
                        ? ("§7" + ping + " мс")
                        : ("§7" + ping + " мс · ±" + Math.abs(m.driftMs()) + " мс");
                int teleW = f.method_1727(telemetryStr);
                if (isHost && !m.isHost()) {
                    int teleX = cardX + cardW - 114 - teleW;
                    context.method_51433(f, telemetryStr, teleX, itemY + 5, 0xFFAAAAAA, false);
                } else {
                    String onlineStr = "§a● В сети";
                    int onlineW = f.method_1727(onlineStr);
                    int onlineX = cardX + cardW - 22 - onlineW;
                    int teleX = onlineX - 8 - teleW;
                    context.method_51433(f, telemetryStr, teleX, itemY + 5, 0xFFAAAAAA, false);
                    context.method_51433(f, onlineStr, onlineX, itemY + 5, 0xFF00F5D4, false);
                }
            }
            if (members.isEmpty()) {
                context.method_51433(f, "§8Ожидание подключения друзей. Код: §e" + roomCode, cardX + 22, startItemY + 5, 0xFF777788, false);
            }
        } else {
            List<PlayerBadgeManager.PublicRoomInfo> publicRooms = PlayerBadgeManager.INSTANCE.getPublicRooms();
            boolean showProx = PlayerBadgeManager.INSTANCE.isServerProximityEnabled();
            int bottomReserve = (!publicRooms.isEmpty() || showProx) ? 52 : 32;

            int innerW = cardW - 32;
            int colGap = 8;
            int colW = (innerW - colGap) / 2;
            int colH = cardH - 62 - bottomReserve;

            int col1X = cardX + 16;
            int col1Y = cardY + 62;
            MusicHudRenderer.renderRoundedRect(context, col1X, col1Y, colW, colH, 6, 0x440E1424);
            MusicHudRenderer.renderRoundedBorder(context, col1X, col1Y, colW, colH, 6, 0x5500F5D4, 0x2200F5D4);
            context.method_51433(f, "§eСоздать сессию", col1X + 10, col1Y + 8, -1, true);
            context.method_51433(f, "§7Вы станете хостом", col1X + 10, col1Y + 20, 0xFF888899, false);
            context.method_51433(f, "§fПароль (необязательно):", col1X + 10, col1Y + 34, -1, false);
            if (colH >= 136) {
                context.method_51433(f, "§8Слушатели получат ваш трек", col1X + 10, col1Y + 72, 0xFF777788, false);
                context.method_51433(f, "§8и таймкод в реальном времени", col1X + 10, col1Y + 83, 0xFF777788, false);
            }

            int col2X = col1X + colW + colGap;
            int col2Y = col1Y;
            MusicHudRenderer.renderRoundedRect(context, col2X, col2Y, colW, colH, 6, 0x440E1424);
            MusicHudRenderer.renderRoundedBorder(context, col2X, col2Y, colW, colH, 6, 0x5500F5D4, 0x2200F5D4);
            context.method_51433(f, "§bПодключиться", col2X + 10, col2Y + 8, -1, true);
            context.method_51433(f, "§7Войти в комнату друга", col2X + 10, col2Y + 20, 0xFF888899, false);
            context.method_51433(f, "§fКод комнаты:", col2X + 10, col2Y + 34, -1, false);
            context.method_51433(f, "§fПароль:", col2X + 10, col2Y + 69, -1, false);
        }
    }

    private void renderDiagTab(class_332 context, class_327 f, int cardX, int cardY, int cardW, int cardH) {
        String statusText = LocalMusicPlayer.getInstance().getSyncStatusText();
        int statusColor = LocalMusicPlayer.getInstance().getSyncStatusColor();
        long drift = LocalMusicPlayer.getInstance().getLastCalculatedDriftMs();
        int ping = PlayerBadgeManager.INSTANCE.getRelayPingMs();
        SyncClockEstimator clk = PlayerBadgeManager.INSTANCE.getClockEstimator();

        MusicHudRenderer.renderRoundedRect(context, cardX + 16, cardY + 62, cardW - 32, 22, 5, 0x33000000 | (statusColor & 0x00FFFFFF));
        MusicHudRenderer.renderRoundedBorder(context, cardX + 16, cardY + 62, cardW - 32, 22, 5, statusColor, statusColor);
        context.method_51433(f, "§fСтатус: " + statusText, cardX + 24, cardY + 69, statusColor, true);

        int rowY = cardY + 90;
        int step = 14;

        TrackState track = PlayerBadgeManager.INSTANCE.getSyncedTrack();
        String trackName = (track != null && track.isActive()) ? (track.artist() + " - " + track.title()) : "Нет активного потока";
        context.method_51433(f, "§7Трек: §f" + f.method_27523(trackName, cardW - 95), cardX + 16, rowY, -1, false);

        rowY += step;
        String trLabel = PlayerBadgeManager.INSTANCE.getTransportDisplayName();
        String trDetail = PlayerBadgeManager.INSTANCE.isPluginAvailable() ? " §8(yandexmusichud:sync)" : " §8(WebSocket NTP)";
        context.method_51433(f, "§7Транспорт: §b" + trLabel + trDetail, cardX + 16, rowY, -1, false);

        rowY += step;
        String driftSign = drift > 0 ? "+" : "";
        context.method_51433(f, "§7Дрифт: §e" + driftSign + drift + " мс §8| §7Скорость: §a1.0x (оригинал)", cardX + 16, rowY, -1, false);

        rowY += step;
        String ntpStr = clk.isLocked()
                ? String.format(Locale.ROOT, "§a%d мс §8| §7джиттер §e%d мс §8| §7сдвиг часов §f%d мс", ping, clk.getJitterMs(), clk.getClockOffsetMs())
                : ("§eОценка (" + ping + " мс)");
        context.method_51433(f, "§7Пинг и NTP: " + ntpStr, cardX + 16, rowY, -1, false);

        rowY += step;
        context.method_51433(f, "§7Источник аудио: §f" + LocalMusicPlayer.getInstance().getStreamSourceInfo(), cardX + 16, rowY, -1, false);

        rowY += step;
        String proxStr = PlayerBadgeManager.INSTANCE.isProximityListeningActive()
                ? String.format(Locale.ROOT, "§aОт %s (%.1f м, громк. %d%%)", PlayerBadgeManager.INSTANCE.getProximityHostName(), PlayerBadgeManager.INSTANCE.getProximityDistanceBlocks(), Math.round(PlayerBadgeManager.INSTANCE.getProximityVolumeMultiplier() * 100.0f))
                : (PlayerBadgeManager.INSTANCE.isServerProximityEnabled() ? "§7Доступно на сервере" : "§8Не поддерживается или выкл");
        context.method_51433(f, "§73D звук рядом: " + proxStr, cardX + 16, rowY, -1, false);

        rowY += step;
        context.method_51433(f, "§7Движок: §3PCM 1.0x (без искажений) §8| " + this.getCacheStatsLine(), cardX + 16, rowY, -1, false);
    }

    private static class AmbientParticle {
        float x;
        float y;
        float vx;
        float vy;
        float alpha;
        int color;
        String symbol;

        AmbientParticle(float x, float y, float vx, float vy, float alpha, int color, String symbol) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.alpha = alpha;
            this.color = color;
            this.symbol = symbol;
        }

        void update(int w, int h, float dt60) {
            this.x += this.vx * dt60;
            this.y += this.vy * dt60;
            if (this.y < -10.0f) {
                this.y = h + 10;
            }
            if (this.x < -10.0f) {
                this.x = w + 10;
            }
            if (this.x > (float)(w + 10)) {
                this.x = -10.0f;
            }
        }
    }
}
