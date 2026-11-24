package com.example.yandexmusichud.hud;

import com.example.yandexmusichud.YandexMusicHudMod;
import com.example.yandexmusichud.config.HudConfig;
import com.example.yandexmusichud.local.LocalMusicPlayer;
import com.example.yandexmusichud.network.MusicSyncPacketCodec;
import com.example.yandexmusichud.network.MusicSyncPacketCodec.*;
import com.example.yandexmusichud.network.MusicSyncPayload;
import com.example.yandexmusichud.network.NowPlayingClient;
import com.example.yandexmusichud.network.SyncClockEstimator;
import com.example.yandexmusichud.network.TrackState;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.class_12249;
import net.minecraft.class_10799;
import net.minecraft.class_1657;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_320;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_640;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public class PlayerBadgeManager {
    public static final PlayerBadgeManager INSTANCE = new PlayerBadgeManager();
    public static final class_2960 MOD_ICON = class_2960.method_60655("yandexmusichud", "textures/gui/mod_icon.png");
    private static final Pattern SECTION_CODE_PATTERN = Pattern.compile("§.");
    private static final Pattern URL_STRIP_PATTERN = Pattern.compile("(?i)(?:https?|wss?):\u002F\u002F\\S+");
    private static final Pattern JOIN_CMD_PATTERN = Pattern.compile("(?i)\u002F(?:musicsync|sync)\\s+join\\s+([^\\s]+)(?:\\s+([^\\s]+))?");
    private static final Pattern STRICT_CODE_PATTERN = Pattern.compile("[A-HJ-NP-Z2-9]{5}");
    private static final Pattern ALNUM_CODE_PATTERN = Pattern.compile("[A-Za-z0-9]{4,12}");
    private static final Set<String> CLIPBOARD_STOPWORDS = Set.of(
        "ROOM", "CODE", "JOIN", "SYNC", "MUSICSYNC", "MUSIC", "PASS", "PASSWORD", "HTTP", "HTTPS", "HOST", "FROM", "OPEN", "PLAY"
    );
    private static final Map<Character, Character> RU_TO_EN_KEYMAP = buildRuToEnMap();
    private static final Set<UUID> MOD_USERS = Collections.synchronizedSet(new HashSet<UUID>());
    private static final HttpClient RELAY_HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(5)).build();
    private static volatile List<String> cachedModUserNames = Collections.emptyList();
    private static volatile long lastModNamesRefreshTime = 0L;
    private static volatile int lastModUsersCount = -1;

    private static Map<Character, Character> buildRuToEnMap() {
        Map<Character, Character> m = new HashMap<>();
        String ru = "ЙЦУКЕНГШЩЗФЫВАПРОЛДЯЧСМИТЬ";
        String en = "QWERTYUIOPASDFGHJKLZXCVBNM";
        for (int i = 0; i < ru.length(); i++) {
            m.put(ru.charAt(i), en.charAt(i));
        }
        return Collections.unmodifiableMap(m);
    }

    public enum SyncTransportMode {
        NONE,
        PLUGIN,
        RUST_RELAY
    }

    public enum RoomTransport {
        NONE,
        PLUGIN,
        RELAY
    }

    public enum UiFeedbackLevel {
        NONE,
        INFO,
        SUCCESS,
        WARN,
        ERROR
    }

    public static record RoomMember(String name, String uuid, boolean isHost, int pingMs, int driftMs) {}

    public static record PublicRoomInfo(String code, String hostName, int membersCount, boolean hasPassword, boolean isRadio, String trackTitle, String trackArtist, boolean fromPlugin) {
        public PublicRoomInfo(String code, String hostName, int membersCount, boolean hasPassword, boolean isRadio, String trackTitle, String trackArtist) {
            this(code, hostName, membersCount, hasPassword, isRadio, trackTitle, trackArtist, false);
        }
    }

    private final List<RoomMember> roomMembers = new java.util.concurrent.CopyOnWriteArrayList<>();
    private final List<PublicRoomInfo> publicRooms = new java.util.concurrent.CopyOnWriteArrayList<>();
    private volatile List<PublicRoomInfo> pluginPublicRooms = Collections.emptyList();
    private volatile List<PublicRoomInfo> relayPublicRooms = Collections.emptyList();
    private final Set<UUID> pluginModUsers = ConcurrentHashMap.newKeySet();
    private final Set<UUID> relayModUsers = ConcurrentHashMap.newKeySet();
    private final SyncClockEstimator pluginClockEstimator = new SyncClockEstimator();
    private final SyncClockEstimator relayClockEstimator = new SyncClockEstimator();

    private volatile boolean pluginAvailable = false;
    private volatile boolean pluginHelloSent = false;
    private volatile long serverJoinedAtMs = 0L;
    private volatile boolean serverProximityEnabled = false;
    private volatile float serverProximityRadius = 32.0f;
    private volatile boolean pluginRadioAllowed = false;

    private volatile RoomTransport activeRoomTransport = RoomTransport.NONE;
    private volatile boolean preferRelayForCreate = true;

    private volatile boolean isConnectingRelay = false;
    private long lastTickUpdate = 0L;
    private long lastRelayAttempt = 0L;
    private long lastPluginClockPingTime = 0L;
    private long lastRelayClockPingTime = 0L;
    private int clockPingSeq = 0;
    private int pluginNtpBurstRemaining = 0;
    private long nextPluginNtpBurstAtMs = 0L;
    private int relayNtpBurstRemaining = 0;
    private long nextRelayNtpBurstAtMs = 0L;
    private long lastStatsReportTime = 0L;
    private final Map<Integer, Long> pendingRustClockPings = new ConcurrentHashMap<>();
    private final Map<Integer, Long> pendingPluginClockPings = new ConcurrentHashMap<>();

    private volatile int pluginPingMs = 0;
    private volatile int relayPingMs = 0;
    private volatile WebSocket relayWs = null;
    private volatile boolean handshakeSentForConnection = false;
    private volatile String lastSentHandshakeAddress = "";
    private volatile String lastServerAddress = "";

    private volatile String currentRoom = null;
    private volatile boolean isHost = false;
    private volatile boolean roomIsRadio = false;
    private volatile String roomHostName = "";
    private volatile boolean roomHasPassword = false;
    private volatile String currentRoomPassword = null;
    private volatile String pendingRoomAction = null;
    private volatile String pendingJoinCode = null;
    private volatile String pendingJoinPassword = null;
    private volatile boolean pendingRoomIsRadio = false;

    private volatile String fallbackRelayJoinCode = null;
    private volatile String fallbackRelayJoinPassword = null;
    private volatile long fallbackRelayJoinDeadlineMs = 0L;

    private volatile String uiFeedbackMessage = "";
    private volatile UiFeedbackLevel uiFeedbackLevel = UiFeedbackLevel.NONE;
    private volatile long uiFeedbackTimeMs = 0L;
    private volatile String lastAttemptedJoinCode = null;
    private volatile String passwordPromptRoomCode = null;
    private volatile boolean hostReconnecting = false;
    private volatile long hostReconnectGraceSec = 0L;

    private volatile TrackState syncedTrack = null;
    private volatile long syncedAnchorPosMs = 0L;
    private volatile long syncedAnchorServerMs = 0L;
    private volatile int syncedLyricsOffsetMs = 0;
    private volatile long lastSyncedSeq = 0L;
    private volatile String lastSyncedSeqTrackKey = "";

    private volatile boolean proximityBroadcastEnabled = false;
    private volatile boolean proximityListenEnabled = false;
    private volatile boolean proximityListeningActive = false;
    private volatile float proximityVolumeMultiplier = 1.0f;
    private volatile String proximityHostName = "";
    private volatile float proximityDistanceBlocks = 0.0f;
    private volatile boolean hadActiveProximityTrackSent = false;

    private final java.util.concurrent.atomic.AtomicLong roomSessionGen = new java.util.concurrent.atomic.AtomicLong(0L);
    private long lastTrackUpdateSent = 0L;
    private String lastSentTrackKey = "";
    private String lastSentStatus = "";
    private long lastSentExpectedPosMs = 0L;
    private String lastSentDirectUrl = "";
    private float lastSentSpeed = 1.0f;
    private int lastSentLyricsOffsetMs = 0;
    private volatile boolean forceImmediateUrlBroadcast = false;
    private volatile boolean pendingManualResync = false;

    private volatile String lastResolvedTrackKey = "";
    private volatile String resolvingTrackKey = "";
    private volatile String lastFailedResolveTrackKey = "";
    private volatile long lastFailedResolveTime = 0L;
    private volatile String cachedResolvedDirectUrl = "";
    private volatile String cachedResolvedCoverUrl = "";
    private volatile boolean isResolvingDirectUrl = false;

    public static String normalizeRoomCodeInput(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String stripped = SECTION_CODE_PATTERN.matcher(raw).replaceAll("").trim();
        String upper = stripped.toUpperCase(Locale.ROOT);
        if ("\u0420\u0410\u0414\u0418\u041e".equals(upper) || "RADIO".equals(upper)) {
            return "RADIO";
        }
        StringBuilder sb = new StringBuilder(upper.length());
        for (int i = 0; i < upper.length(); i++) {
            char c = upper.charAt(i);
            if ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_') {
                sb.append(c);
            } else {
                Character mapped = RU_TO_EN_KEYMAP.get(c);
                if (mapped != null) {
                    sb.append(mapped.charValue());
                }
            }
            if (sb.length() >= 16) {
                break;
            }
        }
        return sb.toString();
    }

    public static String[] extractJoinFromClipboard(String clipboard) {
        if (clipboard == null || clipboard.isBlank()) {
            return null;
        }
        String cleaned = SECTION_CODE_PATTERN.matcher(clipboard).replaceAll(" ").trim();
        Matcher cmdMatcher = JOIN_CMD_PATTERN.matcher(cleaned);
        if (cmdMatcher.find()) {
            String cmdCode = normalizeRoomCodeInput(cmdMatcher.group(1));
            if (!cmdCode.isEmpty()) {
                String cmdPass = cmdMatcher.group(2) != null ? cmdMatcher.group(2).trim() : "";
                return new String[]{cmdCode, cmdPass};
            }
        }
        String noUrls = URL_STRIP_PATTERN.matcher(cleaned).replaceAll(" ");
        if (noUrls.toUpperCase(Locale.ROOT).matches(".*(?:^|\\s)\\u0420\\u0410\\u0414\\u0418\\u041e(?:\\s|$).*")) {
            return new String[]{"RADIO", ""};
        }
        Matcher strictMatcher = STRICT_CODE_PATTERN.matcher(noUrls.toUpperCase(Locale.ROOT));
        String bestStrict = null;
        while (strictMatcher.find()) {
            String cand = strictMatcher.group();
            if (!CLIPBOARD_STOPWORDS.contains(cand)) {
                bestStrict = cand;
                if (hasDigit(cand)) {
                    break;
                }
            }
        }
        if (bestStrict != null) {
            return new String[]{bestStrict, ""};
        }
        Matcher generalMatcher = ALNUM_CODE_PATTERN.matcher(noUrls);
        while (generalMatcher.find()) {
            String cand = generalMatcher.group().toUpperCase(Locale.ROOT);
            if ("RADIO".equals(cand)) {
                return new String[]{"RADIO", ""};
            }
            if (!CLIPBOARD_STOPWORDS.contains(cand) && (cand.length() == 5 || hasDigit(cand))) {
                return new String[]{cand, ""};
            }
        }
        return null;
    }

    private static boolean hasDigit(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                return true;
            }
        }
        return false;
    }

    public static String normalizeServerAddress(String raw) {
        if (raw == null || raw.isBlank()) {
            return "singleplayer";
        }
        String s = raw.trim().toLowerCase(Locale.ROOT);
        while (s.endsWith(".")) {
            s = s.substring(0, s.length() - 1);
        }
        if (s.endsWith(":25565") && !s.startsWith("[")) {
            s = s.substring(0, s.length() - 6);
        }
        while (s.endsWith(".")) {
            s = s.substring(0, s.length() - 1);
        }
        return s.isEmpty() ? "singleplayer" : s;
    }

    private String resolveLocalPlayerUuidString(class_310 mc) {
        if (mc != null && mc.field_1724 != null && mc.field_1724.method_5667() != null) {
            return mc.field_1724.method_5667().toString();
        }
        if (mc != null) {
            try {
                class_320 session = mc.method_1548();
                if (session != null) {
                    if (session.method_44717() != null) {
                        return session.method_44717().toString();
                    }
                    String uname = session.method_1676();
                    if (uname != null && !uname.isBlank()) {
                        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + uname).getBytes(StandardCharsets.UTF_8)).toString();
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private String resolveLocalPlayerName(class_310 mc) {
        if (mc != null && mc.field_1724 != null && mc.field_1724.method_5477() != null) {
            return mc.field_1724.method_5477().getString();
        }
        if (mc != null) {
            try {
                class_320 session = mc.method_1548();
                if (session != null && session.method_1676() != null && !session.method_1676().isBlank()) {
                    return session.method_1676();
                }
            } catch (Throwable ignored) {
            }
        }
        return "Player";
    }

    public SyncTransportMode getTransportMode() {
        if (this.activeRoomTransport == RoomTransport.RELAY && this.relayWs != null) {
            return SyncTransportMode.RUST_RELAY;
        }
        if (this.pluginAvailable) {
            return SyncTransportMode.PLUGIN;
        }
        if (this.relayWs != null && HudConfig.INSTANCE.relayServerEnabled) {
            return SyncTransportMode.RUST_RELAY;
        }
        return SyncTransportMode.NONE;
    }

    public String getTransportDisplayName() {
        if (this.pluginAvailable && this.relayWs != null) {
            return "Сервер и облако";
        }
        return switch (this.getTransportMode()) {
            case PLUGIN -> "Сервер";
            case RUST_RELAY -> "Облако";
            case NONE -> "Нет связи";
        };
    }

    public boolean isPluginAvailable() {
        return this.pluginAvailable;
    }

    public boolean isRelayConnected() {
        return this.relayWs != null && this.handshakeSentForConnection;
    }

    public boolean isRelayConnecting() {
        return this.isConnectingRelay;
    }

    public RoomTransport getActiveRoomTransport() {
        return this.activeRoomTransport;
    }

    public boolean isPreferRelayForCreate() {
        return this.preferRelayForCreate;
    }

    public void setPreferRelayForCreate(boolean preferRelay) {
        this.preferRelayForCreate = preferRelay;
    }

    public SyncClockEstimator getClockEstimator() {
        if (this.activeRoomTransport == RoomTransport.RELAY) {
            return this.relayClockEstimator;
        }
        if (this.pluginAvailable) {
            return this.pluginClockEstimator;
        }
        return this.relayClockEstimator;
    }

    public List<RoomMember> getRoomMembers() {
        return Collections.unmodifiableList(this.roomMembers);
    }

    public List<PublicRoomInfo> getPublicRooms() {
        return Collections.unmodifiableList(this.publicRooms);
    }

    public boolean roomHasPassword() {
        return this.roomHasPassword;
    }

    public boolean isRoomRadio() {
        return this.roomIsRadio;
    }

    public int getRelayPingMs() {
        if (this.activeRoomTransport == RoomTransport.RELAY) {
            return this.relayPingMs;
        }
        if (this.activeRoomTransport == RoomTransport.PLUGIN) {
            return this.pluginPingMs;
        }
        if (this.pluginAvailable && this.pluginPingMs > 0) {
            return this.pluginPingMs;
        }
        return this.relayPingMs > 0 ? this.relayPingMs : this.pluginPingMs;
    }

    public int getPluginPingMs() {
        return this.pluginPingMs;
    }

    public int getCloudPingMs() {
        return this.relayPingMs;
    }

    public int getModUsersCount() {
        return MOD_USERS.size();
    }

    public String getUiFeedbackMessage() {
        return this.uiFeedbackMessage;
    }

    public UiFeedbackLevel getUiFeedbackLevel() {
        return this.uiFeedbackLevel;
    }

    public long getUiFeedbackTimeMs() {
        return this.uiFeedbackTimeMs;
    }

    public void setUiFeedback(UiFeedbackLevel level, String message) {
        this.uiFeedbackLevel = level != null ? level : UiFeedbackLevel.INFO;
        this.uiFeedbackMessage = message != null ? message : "";
        this.uiFeedbackTimeMs = System.currentTimeMillis();
    }

    public void clearUiFeedback() {
        this.uiFeedbackLevel = UiFeedbackLevel.NONE;
        this.uiFeedbackMessage = "";
        this.uiFeedbackTimeMs = 0L;
    }

    public String consumePasswordPromptRoomCode() {
        String code = this.passwordPromptRoomCode;
        this.passwordPromptRoomCode = null;
        return code;
    }

    public boolean isHostReconnecting() {
        return this.hostReconnecting;
    }

    public long getHostReconnectGraceSec() {
        return this.hostReconnectGraceSec;
    }

    public int getSyncedLyricsOffsetMs() {
        return (!this.isHost && this.hasSyncedTrack()) ? this.syncedLyricsOffsetMs : 0;
    }

    public boolean isServerProximityEnabled() {
        return this.pluginAvailable && this.serverProximityEnabled;
    }

    public float getServerProximityRadius() {
        return this.serverProximityRadius;
    }

    public boolean isPluginRadioAllowed() {
        return this.pluginAvailable && this.pluginRadioAllowed;
    }

    public boolean isProximityBroadcast() {
        return this.proximityBroadcastEnabled;
    }

    public boolean isProximityListen() {
        return this.proximityListenEnabled;
    }

    public boolean isProximityListeningActive() {
        return this.pluginAvailable && this.proximityListeningActive && !this.isInRoom();
    }

    public float getProximityVolumeMultiplier() {
        if (!this.isProximityListeningActive()) {
            return 1.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, this.proximityVolumeMultiplier));
    }

    public String getProximityHostName() {
        return this.proximityHostName;
    }

    public float getProximityDistanceBlocks() {
        return this.proximityDistanceBlocks;
    }

    public void init() {
        WorldRenderEvents.AFTER_ENTITIES.register(this::renderWorldBadges);
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        this.lastRelayAttempt = System.currentTimeMillis();
    }

    private void rebuildActiveModUsers() {
        Set<UUID> merged = new HashSet<>();
        merged.addAll(this.pluginModUsers);
        merged.addAll(this.relayModUsers);
        class_310 mc = class_310.method_1551();
        if (mc != null && mc.field_1724 != null && mc.field_1724.method_5667() != null) {
            merged.add(mc.field_1724.method_5667());
        }
        synchronized (MOD_USERS) {
            MOD_USERS.clear();
            MOD_USERS.addAll(merged);
        }
    }

    public void rebuildMergedPublicRoomsForTest(List<PublicRoomInfo> pluginList, List<PublicRoomInfo> relayList) {
        this.pluginPublicRooms = pluginList != null ? new ArrayList<>(pluginList) : Collections.emptyList();
        this.relayPublicRooms = relayList != null ? new ArrayList<>(relayList) : Collections.emptyList();
        this.rebuildMergedPublicRooms();
    }

    private void rebuildMergedPublicRooms() {
        Map<String, PublicRoomInfo> byCode = new LinkedHashMap<>();
        for (PublicRoomInfo r : this.pluginPublicRooms) {
            if (r != null && r.code() != null && !r.code().isBlank()) {
                byCode.put(r.code().trim().toUpperCase(Locale.ROOT), r);
            }
        }
        for (PublicRoomInfo r : this.relayPublicRooms) {
            if (r != null && r.code() != null && !r.code().isBlank()) {
                byCode.putIfAbsent(r.code().trim().toUpperCase(Locale.ROOT), r);
            }
        }
        List<PublicRoomInfo> merged = new ArrayList<>(byCode.values());
        merged.sort((a, b) -> {
            if (a.isRadio() != b.isRadio()) {
                return a.isRadio() ? -1 : 1;
            }
            int cmp = Integer.compare(b.membersCount(), a.membersCount());
            if (cmp != 0) {
                return cmp;
            }
            return a.code().compareToIgnoreCase(b.code());
        });
        this.publicRooms.clear();
        this.publicRooms.addAll(merged);
    }

    public static void registerModUser(UUID uuid) {
        if (uuid != null) {
            MOD_USERS.add(uuid);
        }
    }

    public static void unregisterModUser(UUID uuid) {
        if (uuid != null) {
            MOD_USERS.remove(uuid);
        }
    }

    public static boolean hasMod(UUID uuid) {
        return uuid != null && MOD_USERS.contains(uuid);
    }

    private void renderWorldBadges(WorldRenderContext context) {
        if (!HudConfig.INSTANCE.playerNametagBadge) {
            return;
        }
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 == null || mc.field_1724 == null || mc.field_1773 == null) {
            return;
        }
        if (MOD_USERS.isEmpty() && !mc.method_1496() && !HudConfig.INSTANCE.showOwnNametagBadge) {
            return;
        }
        class_4587 matrices = context.matrices();
        class_4597 consumers = context.consumers();
        if (matrices == null || consumers == null) {
            return;
        }
        class_4184 camera = mc.field_1773.method_19418();
        class_243 cameraPos = camera.method_71156();
        class_327 textRenderer = mc.field_1772;
        if (textRenderer == null) {
            return;
        }

        for (class_1657 player : mc.field_1687.method_18456()) {
            if (player == null || !player.method_5805()) {
                continue;
            }
            boolean isSelf = player == mc.field_1724;
            if (isSelf) {
                if (!HudConfig.INSTANCE.showOwnNametagBadge) {
                    continue;
                }
                if (mc.field_1690.method_31044().method_31034()) {
                    continue;
                }
            } else {
                UUID uuid = player.method_5667();
                if (!MOD_USERS.contains(uuid) && !mc.method_1496()) {
                    continue;
                }
            }

            double dx = player.method_23317() - cameraPos.field_1352;
            double dy = player.method_23318() - cameraPos.field_1351;
            double dz = player.method_23321() - cameraPos.field_1350;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > 48.0 * 48.0 || distSq < 0.25) {
                continue;
            }

            float heightOffset = player.method_17682() + (isSelf ? 0.34f : 0.46f);
            class_2561 playerText = player.method_5477();
            int nameW = textRenderer.method_27525(playerText);
            float iconSize = 6.5f;
            float padLeft = 2.6f;
            float gap = 2.0f;
            float padRight = 3.0f;
            float badgeW = padLeft + iconSize + gap + (float)nameW + padRight;
            float badgeH = 9.0f;
            float x = -badgeW / 2.0f;
            float y = -badgeH / 2.0f;
            float scale = 0.0195f;

            matrices.method_22903();
            matrices.method_46416((float)dx, (float)dy + heightOffset, (float)dz);
            matrices.method_22907(camera.method_23767());
            matrices.method_22905(-scale, -scale, scale);
            Matrix4f matrix4f = matrices.method_23760().method_23761();

            drawColorQuad(matrix4f, consumers, x, y, badgeW, badgeH, 0x0E, 0x11, 0x1D, 0xC8);
            drawColorQuad(matrix4f, consumers, x, y, 1.1f, badgeH, 0x00, 0xE5, 0xCC, 0xF0);
            drawColorQuad(matrix4f, consumers, x, y, badgeW, 0.4f, 0x38, 0xBD, 0xF8, 0x66);
            drawColorQuad(matrix4f, consumers, x, y + badgeH - 0.4f, badgeW, 0.4f, 0x38, 0xBD, 0xF8, 0x44);

            float iconX = x + padLeft;
            float iconY = y + (badgeH - iconSize) / 2.0f;
            drawTexturedQuad(matrix4f, consumers, iconX, iconY, iconSize, iconSize, MOD_ICON);

            float textX = iconX + iconSize + gap;
            float textY = y + 0.5f;
            textRenderer.method_27522(playerText, textX, textY, 0xFFFFFFFF, true, matrix4f, consumers, class_327.class_6415.field_33994, 0, 0xF000F0);

            if (consumers instanceof class_4597.class_4598 immediate) {
                immediate.method_22994(class_12249.method_76001());
                immediate.method_22994(class_12249.method_76028(MOD_ICON));
            }

            matrices.method_22909();
        }
    }

    private static void refreshModUserNames(class_310 mc, long now) {
        if (mc == null || mc.method_1562() == null) {
            return;
        }
        int curCount = MOD_USERS.size();
        if (curCount == 0) {
            if (!cachedModUserNames.isEmpty()) {
                cachedModUserNames = Collections.emptyList();
            }
            lastModUsersCount = 0;
            return;
        }
        if (curCount == lastModUsersCount && now - lastModNamesRefreshTime < 500L) {
            return;
        }
        lastModNamesRefreshTime = now;
        lastModUsersCount = curCount;
        List<String> names = new ArrayList<>();
        for (class_640 entry : mc.method_1562().method_2880()) {
            if (entry == null || entry.method_2966() == null) {
                continue;
            }
            UUID uuid = entry.method_2966().id();
            if (uuid != null && MOD_USERS.contains(uuid)) {
                String name = entry.method_2966().name();
                if (name != null && !name.isEmpty()) {
                    names.add(name);
                }
            }
        }
        cachedModUserNames = Collections.unmodifiableList(names);
    }

    public static boolean isModTabText(class_2561 text) {
        if (text == null || !HudConfig.INSTANCE.tabBadgeEnabled) {
            return false;
        }
        class_310 mc = class_310.method_1551();
        if (mc.method_1562() == null || mc.field_1705 == null) {
            return false;
        }
        boolean isSingle = mc.method_1496();
        if (MOD_USERS.isEmpty() && !isSingle && !HudConfig.INSTANCE.showOwnNametagBadge) {
            return false;
        }
        String s = SECTION_CODE_PATTERN.matcher(text.getString()).replaceAll("");
        if (mc.field_1724 != null && (isSingle || HudConfig.INSTANCE.showOwnNametagBadge)) {
            class_2561 myText = mc.field_1724.method_5477();
            if (myText != null) {
                String myName = SECTION_CODE_PATTERN.matcher(myText.getString()).replaceAll("");
                if (containsPlayerNameToken(s, myName)) {
                    return true;
                }
            }
        }
        if (MOD_USERS.isEmpty()) {
            return false;
        }
        refreshModUserNames(mc, System.currentTimeMillis());
        for (String name : cachedModUserNames) {
            String cleanName = SECTION_CODE_PATTERN.matcher(name).replaceAll("");
            if (containsPlayerNameToken(s, cleanName)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsPlayerNameToken(String cleanText, String name) {
        if (cleanText == null || cleanText.isEmpty() || name == null || name.isEmpty()) {
            return false;
        }
        int idx = 0;
        while ((idx = cleanText.indexOf(name, idx)) >= 0) {
            boolean leftOk = idx == 0 || !isNameIdentChar(cleanText.charAt(idx - 1));
            int end = idx + name.length();
            boolean rightOk = end >= cleanText.length() || !isNameIdentChar(cleanText.charAt(end));
            if (leftOk && rightOk) {
                return true;
            }
            idx = idx + 1;
        }
        return false;
    }

    private static boolean isNameIdentChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    public static int tabBadgeExtraWidth(class_327 renderer) {
        return 3 + 8 + renderer.method_1727(" ") + 4;
    }

    public static void drawTabBadge(class_332 context, class_327 renderer, class_2561 text, int x, int y, int color) {
        int spaceW = renderer.method_1727(" ");
        int nameW = renderer.method_27525(text);
        int cardX = x - 1;
        int cardW = 1 + 3 + 8 + spaceW + nameW + 3;
        int cardH = 12;
        int cardY = y - 2;
        context.method_25294(cardX, cardY, cardX + cardW, cardY + cardH, 0xFF131124);
        context.method_25294(cardX, cardY, cardX + cardW, cardY + 1, 0xFF00F5D4);
        context.method_25294(cardX, cardY + cardH - 1, cardX + cardW, cardY + cardH, 0xFF00F5D4);
        context.method_25294(cardX, cardY + 1, cardX + 1, cardY + cardH - 1, 0xFF00F5D4);
        context.method_25294(cardX + cardW - 1, cardY + 1, cardX + cardW, cardY + cardH - 1, 0xFF00F5D4);
        int iconX = x + 3;
        try {
            context.method_25291(class_10799.field_56883, MOD_ICON, iconX, y, 0.0f, 0.0f, 8, 8, 8, 8, -1);
        } catch (Throwable ignored) {
        }
        context.method_27535(renderer, text, iconX + 8 + spaceW, y, color);
    }

    private static void drawColorQuad(Matrix4f matrix, class_4597 consumers, float x, float y, float w, float h, int r, int g, int b, int a) {
        class_1921 layer = class_12249.method_76001();
        class_4588 buffer = consumers.method_73477(layer);
        buffer.method_22918((Matrix4fc)matrix, x, y, 0.0f).method_1336(r, g, b, a).method_60803(0xF000F0);
        buffer.method_22918((Matrix4fc)matrix, x, y + h, 0.0f).method_1336(r, g, b, a).method_60803(0xF000F0);
        buffer.method_22918((Matrix4fc)matrix, x + w, y + h, 0.0f).method_1336(r, g, b, a).method_60803(0xF000F0);
        buffer.method_22918((Matrix4fc)matrix, x + w, y, 0.0f).method_1336(r, g, b, a).method_60803(0xF000F0);
    }

    private static void drawTexturedQuad(Matrix4f matrix, class_4597 consumers, float x, float y, float w, float h, class_2960 texture) {
        class_1921 layer = class_12249.method_76028(texture);
        class_4588 buffer = consumers.method_73477(layer);
        buffer.method_22918((Matrix4fc)matrix, x, y, 0.0f).method_1336(255, 255, 255, 255).method_22913(0.0f, 0.0f).method_60803(0xF000F0);
        buffer.method_22918((Matrix4fc)matrix, x, y + h, 0.0f).method_1336(255, 255, 255, 255).method_22913(0.0f, 1.0f).method_60803(0xF000F0);
        buffer.method_22918((Matrix4fc)matrix, x + w, y + h, 0.0f).method_1336(255, 255, 255, 255).method_22913(1.0f, 1.0f).method_60803(0xF000F0);
        buffer.method_22918((Matrix4fc)matrix, x + w, y, 0.0f).method_1336(255, 255, 255, 255).method_22913(1.0f, 0.0f).method_60803(0xF000F0);
    }

    public void onServerJoined(class_310 mc) {
        boolean wasUsingRelayRoom = this.activeRoomTransport == RoomTransport.RELAY && this.isInRoom();
        this.pluginAvailable = false;
        this.pluginHelloSent = false;
        this.serverProximityEnabled = false;
        this.pluginRadioAllowed = false;
        this.serverJoinedAtMs = System.currentTimeMillis();
        this.pluginClockEstimator.reset();
        this.pendingPluginClockPings.clear();
        this.pendingRustClockPings.clear();
        this.pluginModUsers.clear();
        this.pluginPublicRooms = Collections.emptyList();
        this.rebuildMergedPublicRooms();
        this.rebuildActiveModUsers();
        if (!wasUsingRelayRoom) {
            this.clearSyncedPlaybackState(false);
        }
        this.trySendPluginHello();
        if (this.relayWs != null && this.isRelayConnected()) {
            this.sendHandshake(mc);
            if (wasUsingRelayRoom && this.currentRoom != null && !this.currentRoom.isEmpty()) {
                if (this.isHost) {
                    this.sendResumeRoomJson(this.relayWs, this.currentRoom, this.currentRoomPassword);
                } else {
                    this.sendJoinRoomJson(this.relayWs, this.currentRoom, this.currentRoomPassword);
                }
            }
            this.requestServerRooms();
        }
    }

    public void onServerDisconnected() {
        boolean wasUsingPlugin = this.pluginAvailable && this.activeRoomTransport == RoomTransport.PLUGIN;
        boolean wasRoomHost = this.isHost;
        this.pluginAvailable = false;
        this.pluginHelloSent = false;
        this.serverProximityEnabled = false;
        this.pluginRadioAllowed = false;
        this.serverJoinedAtMs = 0L;
        this.pendingPluginClockPings.clear();
        this.pluginModUsers.clear();
        this.pluginPublicRooms = Collections.emptyList();
        this.rebuildMergedPublicRooms();
        this.rebuildActiveModUsers();
        this.proximityListeningActive = false;
        this.proximityVolumeMultiplier = 1.0f;
        this.proximityHostName = "";
        this.proximityDistanceBlocks = 0.0f;
        if (wasUsingPlugin) {
            this.activeRoomTransport = RoomTransport.NONE;
            this.currentRoom = null;
            this.isHost = false;
            this.roomIsRadio = false;
            this.roomHostName = "";
            this.roomHasPassword = false;
            this.currentRoomPassword = null;
            this.hostReconnecting = false;
            this.hostReconnectGraceSec = 0L;
            this.roomMembers.clear();
            this.clearSyncedPlaybackState(!wasRoomHost);
            com.example.yandexmusichud.compat.VoiceChatCompat.onRoomLeft();
        }
        this.pluginClockEstimator.reset();
    }

    public void forceReconnect() {
        this.setUiFeedback(UiFeedbackLevel.INFO, "Переподключение к сети…");
        this.trySendPluginHello();
        if (HudConfig.INSTANCE.relayServerEnabled) {
            WebSocket prev = this.relayWs;
            if (prev != null) {
                this.clearRelayWsIfMatch(prev);
            }
            this.lastRelayAttempt = 0L;
            this.tryConnectRelay();
        }
        if (this.pluginAvailable) {
            this.sendPluginPacket(MusicSyncPacketCodec.encodeListRooms());
        }
    }

    private void trySendPluginHello() {
        try {
            if (ClientPlayNetworking.canSend(MusicSyncPayload.TYPE)) {
                ClientPlayNetworking.send(new MusicSyncPayload(MusicSyncPacketCodec.encodeHello("2.8.1")));
                this.pluginHelloSent = true;
            }
        } catch (Throwable ignored) {
        }
    }

    private void sendPluginPacket(byte[] payload) {
        try {
            if (this.pluginAvailable && ClientPlayNetworking.canSend(MusicSyncPayload.TYPE)) {
                ClientPlayNetworking.send(new MusicSyncPayload(payload));
            }
        } catch (Throwable ignored) {
        }
    }

    private void clearSyncedPlaybackState(boolean stopPlayer) {
        this.syncedTrack = null;
        this.syncedAnchorPosMs = 0L;
        this.syncedAnchorServerMs = 0L;
        this.syncedLyricsOffsetMs = 0;
        this.lastSyncedSeq = 0L;
        this.lastSyncedSeqTrackKey = "";
        this.lastResolvedTrackKey = "";
        this.resolvingTrackKey = "";
        this.lastFailedResolveTrackKey = "";
        this.lastFailedResolveTime = 0L;
        this.cachedResolvedDirectUrl = "";
        this.cachedResolvedCoverUrl = "";
        this.isResolvingDirectUrl = false;
        if (stopPlayer) {
            LocalMusicPlayer.getInstance().stop();
        }
    }

    private void onClientTick(class_310 mc) {
        if (mc.field_1724 != null) {
            MOD_USERS.add(mc.field_1724.method_5667());
        }
        long now = System.currentTimeMillis();

        if (!this.pluginAvailable && mc.method_1562() != null && this.serverJoinedAtMs > 0L && (now - this.serverJoinedAtMs) < 8000L) {
            if (!this.pluginHelloSent || (now - this.serverJoinedAtMs >= 1000L && now - this.serverJoinedAtMs < 1150L)) {
                this.trySendPluginHello();
            }
        }

        if (this.pluginAvailable && this.pluginNtpBurstRemaining > 0 && now >= this.nextPluginNtpBurstAtMs) {
            this.pluginNtpBurstRemaining--;
            this.nextPluginNtpBurstAtMs = now + 250L;
            this.sendPluginClockPing(now);
        }

        if (this.relayWs != null && this.relayNtpBurstRemaining > 0 && now >= this.nextRelayNtpBurstAtMs) {
            this.relayNtpBurstRemaining--;
            this.nextRelayNtpBurstAtMs = now + 250L;
            this.sendRelayClockPing(now);
        }

        if (now - this.lastTickUpdate >= 250L) {
            this.lastTickUpdate = now;
            refreshModUserNames(mc, now);
            this.checkConnectionsAndKeepalive(mc, now);
        }

        if (this.isRoomHost() || (this.pluginAvailable && this.proximityBroadcastEnabled && !this.isInRoom())) {
            TrackState hostState = NowPlayingClient.INSTANCE != null ? NowPlayingClient.INSTANCE.getState() : null;
            this.sendTrackUpdateIfHost(hostState);
        }

        if ((this.isInRoom() || this.isProximityListeningActive()) && !this.isHost && now - this.lastStatsReportTime >= 2000L) {
            this.lastStatsReportTime = now;
            this.sendStatsReport();
        }
    }

    private void checkConnectionsAndKeepalive(class_310 mc, long now) {
        if (this.pluginAvailable) {
            long pluginInterval = this.activeRoomTransport == RoomTransport.PLUGIN ? 4000L : 15000L;
            if (now - this.lastPluginClockPingTime >= pluginInterval) {
                this.lastPluginClockPingTime = now;
                this.sendPluginClockPing(now);
            }
        }

        if (!HudConfig.INSTANCE.relayServerEnabled) {
            if (this.relayWs != null || this.isConnectingRelay) {
                this.shutdown();
            }
            return;
        }

        String currentAddress = "singleplayer";
        if (mc.method_1558() != null && mc.method_1558().field_3761 != null) {
            currentAddress = mc.method_1558().field_3761;
        }
        String normAddr = normalizeServerAddress(currentAddress);
        this.lastServerAddress = normAddr;
        WebSocket ws = this.relayWs;
        if (ws != null && (!this.handshakeSentForConnection || !normAddr.equalsIgnoreCase(this.lastSentHandshakeAddress))) {
            this.sendHandshake(mc);
        }
        if (this.relayWs == null && !this.isConnectingRelay) {
            if (now - this.lastRelayAttempt > 5000L) {
                this.lastRelayAttempt = now;
                this.tryConnectRelay();
            }
        } else if (ws != null) {
            long relayInterval = this.activeRoomTransport == RoomTransport.RELAY ? 4000L : 18000L;
            if (now - this.lastRelayClockPingTime >= relayInterval) {
                this.lastRelayClockPingTime = now;
                this.sendRelayClockPing(now);
            }
        }
    }

    private void sendPluginClockPing(long now) {
        if (!this.pluginAvailable) {
            return;
        }
        int seq = ++this.clockPingSeq;
        this.pendingPluginClockPings.put(seq, now);
        if (this.pendingPluginClockPings.size() > 32) {
            this.pendingPluginClockPings.clear();
        }
        this.sendPluginPacket(MusicSyncPacketCodec.encodeClockPing(now, seq));
    }

    private void sendRelayClockPing(long now) {
        WebSocket ws = this.relayWs;
        if (ws == null) {
            return;
        }
        int seq = ++this.clockPingSeq;
        this.pendingRustClockPings.put(seq, now);
        if (this.pendingRustClockPings.size() > 32) {
            this.pendingRustClockPings.clear();
        }
        JsonObject msg = new JsonObject();
        msg.addProperty("event", "clock_ping");
        msg.addProperty("client_time_ms", now);
        msg.addProperty("seq", seq);
        try {
            ws.sendText(msg.toString(), true);
        } catch (Throwable ignored) {
            this.clearRelayWsIfMatch(ws);
        }
    }

    private void startPluginNtpBurst(long now) {
        this.pluginNtpBurstRemaining = 4;
        this.nextPluginNtpBurstAtMs = now + 40L;
        this.lastPluginClockPingTime = now;
    }

    private void startRelayNtpBurst(long now) {
        this.relayNtpBurstRemaining = 4;
        this.nextRelayNtpBurstAtMs = now + 40L;
        this.lastRelayClockPingTime = now;
    }

    private void sendStatsReport() {
        int drift = (int) Math.max(-60000L, Math.min(60000L, LocalMusicPlayer.getInstance().getLastCalculatedDriftMs()));
        if (this.activeRoomTransport == RoomTransport.PLUGIN || (!this.isInRoom() && this.isProximityListeningActive() && this.pluginAvailable)) {
            int ping = Math.max(0, this.pluginPingMs);
            this.sendPluginPacket(MusicSyncPacketCodec.encodeReportStats(ping, drift));
            return;
        }
        WebSocket ws = this.relayWs;
        if (ws != null && this.isInRoom() && this.activeRoomTransport == RoomTransport.RELAY) {
            int ping = Math.max(0, this.relayPingMs);
            JsonObject msg = new JsonObject();
            msg.addProperty("event", "report_sync_stats");
            msg.addProperty("ping_ms", ping);
            msg.addProperty("drift_ms", drift);
            try {
                ws.sendText(msg.toString(), true);
            } catch (Throwable ignored) {
            }
        }
    }

    private synchronized void clearRelayWsIfMatch(WebSocket ws) {
        if (ws != null && this.relayWs == ws) {
            this.relayWs = null;
            this.handshakeSentForConnection = false;
            this.lastSentHandshakeAddress = "";
            this.relayModUsers.clear();
            this.relayPublicRooms = Collections.emptyList();
            this.rebuildMergedPublicRooms();
            this.rebuildActiveModUsers();
        }
        if (ws != null) {
            try {
                ws.abort();
            } catch (Throwable ignored) {
            }
        }
    }

    private synchronized void tryConnectRelay() {
        if (!HudConfig.INSTANCE.relayServerEnabled || this.isConnectingRelay) {
            return;
        }
        if (this.relayWs != null) {
            return;
        }
        String url = HudConfig.INSTANCE.relayServerUrl;
        if (url == null || url.trim().isEmpty()) {
            return;
        }
        this.isConnectingRelay = true;
        try {
            RELAY_HTTP_CLIENT.newWebSocketBuilder().connectTimeout(java.time.Duration.ofSeconds(5)).buildAsync(URI.create(url.trim()), new WebSocket.Listener() {
                private final StringBuilder buffer = new StringBuilder();

                @Override
                public void onOpen(WebSocket webSocket) {
                    WebSocket prev;
                    synchronized (PlayerBadgeManager.this) {
                        isConnectingRelay = false;
                        if (!HudConfig.INSTANCE.relayServerEnabled) {
                            try {
                                webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "unused");
                            } catch (Throwable ignored) {
                                try {
                                    webSocket.abort();
                                } catch (Throwable ignored2) {
                                }
                            }
                            return;
                        }
                        prev = relayWs;
                        relayWs = webSocket;
                        handshakeSentForConnection = false;
                        lastSentHandshakeAddress = "";
                    }
                    if (prev != null && prev != webSocket) {
                        try {
                            prev.abort();
                        } catch (Throwable ignored) {
                        }
                    }
                    class_310 mc = class_310.method_1551();
                    relayClockEstimator.reset();
                    sendHandshake(mc);
                    startRelayNtpBurst(System.currentTimeMillis());

                    String action = pendingRoomAction;
                    String joinCode = pendingJoinCode;
                    String joinPass = pendingJoinPassword;
                    pendingRoomAction = null;
                    pendingJoinCode = null;
                    pendingJoinPassword = null;
                    if ("CREATE".equals(action)) {
                        sendCreateRoomJson(webSocket, joinPass);
                    } else if ("JOIN".equals(action) && joinCode != null && !joinCode.isEmpty()) {
                        sendJoinRoomJson(webSocket, joinCode, joinPass);
                    } else if (activeRoomTransport == RoomTransport.RELAY && currentRoom != null && !currentRoom.isEmpty()) {
                        if (isHost) {
                            sendResumeRoomJson(webSocket, currentRoom, currentRoomPassword);
                        } else {
                            sendJoinRoomJson(webSocket, currentRoom, currentRoomPassword);
                        }
                    }
                    WebSocket.Listener.super.onOpen(webSocket);
                }

                @Override
                public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                    buffer.append(data);
                    if (last) {
                        String full = buffer.toString();
                        buffer.setLength(0);
                        handleIncomingRelayJson(full);
                    }
                    return WebSocket.Listener.super.onText(webSocket, data, last);
                }

                @Override
                public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                    synchronized (PlayerBadgeManager.this) {
                        isConnectingRelay = false;
                        if (relayWs == webSocket) {
                            relayWs = null;
                            handshakeSentForConnection = false;
                            lastSentHandshakeAddress = "";
                            relayModUsers.clear();
                            relayPublicRooms = Collections.emptyList();
                            rebuildMergedPublicRooms();
                            rebuildActiveModUsers();
                        }
                    }
                    refreshSyncScreenAsync();
                    return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
                }

                @Override
                public void onError(WebSocket webSocket, Throwable error) {
                    synchronized (PlayerBadgeManager.this) {
                        isConnectingRelay = false;
                        if (relayWs == webSocket) {
                            relayWs = null;
                            handshakeSentForConnection = false;
                            lastSentHandshakeAddress = "";
                            relayModUsers.clear();
                            relayPublicRooms = Collections.emptyList();
                            rebuildMergedPublicRooms();
                            rebuildActiveModUsers();
                        }
                    }
                    refreshSyncScreenAsync();
                }
            }).exceptionally(ex -> {
                synchronized (PlayerBadgeManager.this) {
                    isConnectingRelay = false;
                }
                return null;
            });
        } catch (Throwable ignored) {
            this.isConnectingRelay = false;
        }
    }

    private void sendCreateRoomJson(WebSocket ws, String password) {
        if (ws == null) {
            return;
        }
        JsonObject msg = new JsonObject();
        msg.addProperty("event", "create_room");
        if (password != null && !password.isEmpty()) {
            msg.addProperty("password", password);
        }
        try {
            ws.sendText(msg.toString(), true);
        } catch (Throwable ignored) {
        }
    }

    private void sendJoinRoomJson(WebSocket ws, String roomCode, String password) {
        if (ws == null || roomCode == null || roomCode.isEmpty()) {
            return;
        }
        JsonObject msg = new JsonObject();
        msg.addProperty("event", "join_room");
        msg.addProperty("room", roomCode);
        if (password != null && !password.isEmpty()) {
            msg.addProperty("password", password);
        }
        try {
            ws.sendText(msg.toString(), true);
        } catch (Throwable ignored) {
        }
    }

    private void sendResumeRoomJson(WebSocket ws, String roomCode, String password) {
        if (ws == null || roomCode == null || roomCode.isEmpty()) {
            return;
        }
        JsonObject msg = new JsonObject();
        msg.addProperty("event", "resume_room");
        msg.addProperty("room", roomCode);
        if (password != null && !password.isEmpty()) {
            msg.addProperty("password", password);
        }
        try {
            ws.sendText(msg.toString(), true);
        } catch (Throwable ignored) {
        }
    }

    public void sendHandshake(class_310 mc) {
        WebSocket ws = this.relayWs;
        if (ws == null) {
            return;
        }
        String uuidStr = this.resolveLocalPlayerUuidString(mc);
        String nameStr = this.resolveLocalPlayerName(mc);
        if (uuidStr == null || uuidStr.isEmpty()) {
            uuidStr = UUID.nameUUIDFromBytes(("OfflinePlayer:" + nameStr).getBytes(StandardCharsets.UTF_8)).toString();
        }
        String rawIp = "singleplayer";
        if (mc != null && mc.method_1558() != null && mc.method_1558().field_3761 != null) {
            rawIp = mc.method_1558().field_3761;
        }
        String sIp = normalizeServerAddress(rawIp);
        if (mc != null && mc.field_1724 != null) {
            this.lastServerAddress = sIp;
        }
        JsonObject msg = new JsonObject();
        msg.addProperty("event", "handshake");
        msg.addProperty("uuid", uuidStr);
        msg.addProperty("name", nameStr);
        msg.addProperty("server", sIp);
        msg.addProperty("version", "2.8.1");
        try {
            ws.sendText(msg.toString(), true);
            this.handshakeSentForConnection = true;
            this.lastSentHandshakeAddress = sIp;
        } catch (Throwable ignored) {
            this.clearRelayWsIfMatch(ws);
        }
    }

    public String getCurrentRoom() {
        return this.currentRoom;
    }

    public boolean isInRoom() {
        return this.currentRoom != null && !this.currentRoom.isEmpty();
    }

    public boolean isRoomHost() {
        return this.isInRoom() && this.isHost;
    }

    public String getRoomHostName() {
        return this.roomHostName;
    }

    public TrackState getSyncedTrack() {
        return this.syncedTrack;
    }

    public boolean hasSyncedTrack() {
        return !this.isHost && this.syncedTrack != null && this.syncedTrack.isActive() && (this.isInRoom() || this.isProximityListeningActive());
    }

    public long computeSyncedTargetPosMs(TrackState state) {
        if (state == null || !state.isActive()) {
            return 0L;
        }
        long now = System.currentTimeMillis();
        SyncClockEstimator clk = this.getClockEstimator();
        if (this.syncedAnchorServerMs > 0L && clk.isLocked() && this.syncedTrack != null
                && state.title().equals(this.syncedTrack.title()) && state.artist().equals(this.syncedTrack.artist())) {
            float speed = state.playbackSpeed() > 0.05f ? state.playbackSpeed() : 1.0f;
            return clk.computeTargetTrackPosMs(this.syncedAnchorPosMs, this.syncedAnchorServerMs, state.isPlaying(), speed, state.durationMs(), now);
        }
        long basePos = state.getInterpolatedPositionMs();
        int ping = this.getRelayPingMs();
        if (state.isPlaying() && ping > 0) {
            basePos += (long) (ping / 2);
        }
        if (state.durationMs() > 0L) {
            return Math.max(0L, Math.min(state.durationMs(), basePos));
        }
        return Math.max(0L, basePos);
    }

    private void leavePluginRoomOnly() {
        if (this.activeRoomTransport == RoomTransport.PLUGIN && this.isInRoom() && this.pluginAvailable) {
            this.sendPluginPacket(MusicSyncPacketCodec.encodeLeaveRoom());
        }
    }

    private void leaveRelayRoomOnly() {
        if (this.activeRoomTransport == RoomTransport.RELAY && this.isInRoom()) {
            WebSocket ws = this.relayWs;
            if (ws != null) {
                try {
                    ws.sendText("{\"event\":\"leave_room\"}", true);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public void createRoom() {
        this.createRoom(null, false);
    }

    public void createRoom(String password) {
        this.createRoom(password, false);
    }

    public void createRoom(String password, boolean isRadio) {
        String cleanPassword = (password != null && !password.trim().isEmpty()) ? password.trim() : null;
        this.currentRoomPassword = cleanPassword;
        this.pendingRoomIsRadio = isRadio;
        this.fallbackRelayJoinCode = null;
        this.resetHostSendSnapshot();

        if (isRadio) {
            if (!this.pluginAvailable) {
                this.setUiFeedback(UiFeedbackLevel.ERROR, "Радио работает только на сервере с плагином");
                this.refreshSyncScreenAsync();
                return;
            }
            this.leaveRelayRoomOnly();
            this.setUiFeedback(UiFeedbackLevel.INFO, "Запуск радио…");
            this.sendPluginPacket(MusicSyncPacketCodec.encodeCreateRoom(cleanPassword != null ? cleanPassword : "", true));
            this.refreshSyncScreenAsync();
            return;
        }

        if (this.pluginAvailable && (!this.preferRelayForCreate || !HudConfig.INSTANCE.relayServerEnabled)) {
            this.leaveRelayRoomOnly();
            this.setUiFeedback(UiFeedbackLevel.INFO, "Создание комнаты на сервере…");
            this.sendPluginPacket(MusicSyncPacketCodec.encodeCreateRoom(cleanPassword != null ? cleanPassword : "", false));
            this.refreshSyncScreenAsync();
            return;
        }

        if (HudConfig.INSTANCE.relayServerEnabled) {
            this.leavePluginRoomOnly();
            this.createViaRelay(cleanPassword);
            return;
        }

        if (this.pluginAvailable) {
            this.leaveRelayRoomOnly();
            this.setUiFeedback(UiFeedbackLevel.INFO, "Создание комнаты на сервере…");
            this.sendPluginPacket(MusicSyncPacketCodec.encodeCreateRoom(cleanPassword != null ? cleanPassword : "", false));
            this.refreshSyncScreenAsync();
            return;
        }

        this.setUiFeedback(UiFeedbackLevel.ERROR, "Нет подключения к сети");
        this.refreshSyncScreenAsync();
    }

    private void createViaRelay(String cleanPassword) {
        this.setUiFeedback(UiFeedbackLevel.INFO, "Создание комнаты…");
        WebSocket ws = this.relayWs;
        if (ws == null) {
            this.pendingRoomAction = "CREATE";
            this.pendingJoinCode = null;
            this.pendingJoinPassword = cleanPassword;
            this.tryConnectRelay();
            this.refreshSyncScreenAsync();
            return;
        }
        this.pendingRoomAction = null;
        this.sendCreateRoomJson(ws, cleanPassword);
        this.refreshSyncScreenAsync();
    }

    private void joinViaRelay(String cleanCode, String cleanPassword) {
        if (!HudConfig.INSTANCE.relayServerEnabled) {
            this.setUiFeedback(UiFeedbackLevel.ERROR, "Облачный релей отключен в настройках");
            this.refreshSyncScreenAsync();
            return;
        }
        WebSocket ws = this.relayWs;
        if (this.relayWs == null) {
            this.pendingRoomAction = "JOIN";
            this.pendingJoinCode = cleanCode;
            this.pendingJoinPassword = cleanPassword;
            this.tryConnectRelay();
            this.refreshSyncScreenAsync();
            return;
        }
        this.pendingRoomAction = null;
        this.sendJoinRoomJson(ws, cleanCode, cleanPassword);
        this.refreshSyncScreenAsync();
    }

    private static boolean listContainsRoomCode(List<PublicRoomInfo> list, String cleanCode) {
        if (list == null || cleanCode == null) {
            return false;
        }
        for (PublicRoomInfo r : list) {
            if (r != null && cleanCode.equalsIgnoreCase(r.code())) {
                return true;
            }
        }
        return false;
    }

    public void joinRoom(String code) {
        this.joinRoom(code, null);
    }

    public void joinRoom(String code, String password) {
        this.joinRoomOnTransport(code, password, RoomTransport.NONE);
    }

    public void joinRoomOnTransport(String code, String password, RoomTransport preferredTransport) {
        String cleanCode = normalizeRoomCodeInput(code);
        if (cleanCode.isEmpty()) {
            this.setUiFeedback(UiFeedbackLevel.WARN, "Введите код комнаты");
            this.refreshSyncScreenAsync();
            return;
        }
        if (this.isInRoom() && cleanCode.equalsIgnoreCase(this.currentRoom)) {
            if (this.isHost) {
                this.setUiFeedback(UiFeedbackLevel.INFO, "Вы уже ведёте комнату " + this.currentRoom);
            } else {
                this.requestResync();
                this.setUiFeedback(UiFeedbackLevel.INFO, "Синхронизация обновлена");
            }
            this.refreshSyncScreenAsync();
            return;
        }
        String cleanPassword = (password != null && !password.trim().isEmpty()) ? password.trim() : null;
        this.currentRoomPassword = cleanPassword;
        this.lastAttemptedJoinCode = cleanCode;
        this.fallbackRelayJoinCode = null;
        this.fallbackRelayJoinPassword = null;
        this.fallbackRelayJoinDeadlineMs = 0L;
        this.setUiFeedback(UiFeedbackLevel.INFO, "Вход в " + cleanCode + "…");

        RoomTransport resolved = preferredTransport != null ? preferredTransport : RoomTransport.NONE;
        if (resolved == RoomTransport.NONE) {
            if ("RADIO".equals(cleanCode) || listContainsRoomCode(this.pluginPublicRooms, cleanCode)) {
                resolved = RoomTransport.PLUGIN;
            } else if (listContainsRoomCode(this.relayPublicRooms, cleanCode)) {
                resolved = RoomTransport.RELAY;
            }
        }

        if (resolved == RoomTransport.PLUGIN) {
            if (!this.pluginAvailable) {
                if ("RADIO".equals(cleanCode)) {
                    this.setUiFeedback(UiFeedbackLevel.ERROR, "Радио доступно на серверах с плагином");
                    this.refreshSyncScreenAsync();
                    return;
                }
                this.joinViaRelay(cleanCode, cleanPassword);
                return;
            }
            this.leaveRelayRoomOnly();
            this.sendPluginPacket(MusicSyncPacketCodec.encodeJoinRoom(cleanCode, cleanPassword != null ? cleanPassword : ""));
            this.refreshSyncScreenAsync();
            return;
        }

        if (resolved == RoomTransport.RELAY) {
            this.leavePluginRoomOnly();
            this.joinViaRelay(cleanCode, cleanPassword);
            return;
        }

        if (this.pluginAvailable) {
            if (HudConfig.INSTANCE.relayServerEnabled) {
                this.fallbackRelayJoinCode = cleanCode;
                this.fallbackRelayJoinPassword = cleanPassword;
                this.fallbackRelayJoinDeadlineMs = System.currentTimeMillis() + 4000L;
            }
            this.sendPluginPacket(MusicSyncPacketCodec.encodeJoinRoom(cleanCode, cleanPassword != null ? cleanPassword : ""));
            this.refreshSyncScreenAsync();
            return;
        }

        this.joinViaRelay(cleanCode, cleanPassword);
    }

    public void requestResync() {
        this.pendingManualResync = true;
        if (this.activeRoomTransport == RoomTransport.PLUGIN || (!this.isInRoom() && this.isProximityListeningActive() && this.pluginAvailable)) {
            if (this.isInRoom() || this.isProximityListeningActive()) {
                this.sendPluginPacket(MusicSyncPacketCodec.encodeRequestResync());
            }
            return;
        }
        WebSocket ws = this.relayWs;
        if (ws != null && this.isInRoom() && this.activeRoomTransport == RoomTransport.RELAY && !this.isHost) {
            try {
                ws.sendText("{\"event\":\"request_resync\"}", true);
            } catch (Throwable ignored) {
            }
        }
    }

    public void requestServerRooms() {
        if (this.pluginAvailable) {
            this.sendPluginPacket(MusicSyncPacketCodec.encodeListRooms());
        }
        if (HudConfig.INSTANCE.relayServerEnabled) {
            WebSocket ws = this.relayWs;
            if (ws != null) {
                if (!this.handshakeSentForConnection) {
                    this.sendHandshake(class_310.method_1551());
                }
                try {
                    ws.sendText("{\"event\":\"list_server_rooms\"}", true);
                } catch (Throwable ignored) {
                }
            } else {
                this.tryConnectRelay();
            }
        }
    }

    public void transferHost(String uuidOrName) {
        if (uuidOrName == null || uuidOrName.trim().isEmpty() || !this.isRoomHost()) {
            return;
        }
        String target = uuidOrName.trim();
        if (this.activeRoomTransport == RoomTransport.PLUGIN && this.pluginAvailable) {
            this.sendPluginPacket(MusicSyncPacketCodec.encodeTransferHost(target));
            return;
        }
        WebSocket ws = this.relayWs;
        if (ws != null && this.activeRoomTransport == RoomTransport.RELAY) {
            JsonObject msg = new JsonObject();
            msg.addProperty("event", "transfer_host");
            msg.addProperty("uuid", target);
            try {
                ws.sendText(msg.toString(), true);
            } catch (Throwable ignored) {
            }
        }
    }

    public void setProximityMode(boolean broadcast, boolean listen) {
        this.proximityBroadcastEnabled = broadcast;
        this.proximityListenEnabled = listen;
        if (!listen) {
            this.proximityListeningActive = false;
            this.proximityVolumeMultiplier = 1.0f;
            if (!this.isInRoom()) {
                this.clearSyncedPlaybackState(true);
            }
            LocalMusicPlayer.getInstance().applyLiveVolume();
        }
        if (this.pluginAvailable) {
            this.sendPluginPacket(MusicSyncPacketCodec.encodeSetProximity(broadcast, listen));
        }
    }

    public void kickPlayer(String uuidOrName) {
        if (!this.isRoomHost() || uuidOrName == null || uuidOrName.trim().isEmpty()) {
            return;
        }
        if (this.activeRoomTransport == RoomTransport.PLUGIN && this.pluginAvailable) {
            this.sendPluginPacket(MusicSyncPacketCodec.encodeKickPlayer(uuidOrName.trim()));
            return;
        }
        WebSocket ws = this.relayWs;
        if (ws != null && this.activeRoomTransport == RoomTransport.RELAY) {
            JsonObject msg = new JsonObject();
            msg.addProperty("event", "kick_player");
            msg.addProperty("uuid", uuidOrName.trim());
            try {
                ws.sendText(msg.toString(), true);
            } catch (Throwable ignored) {
            }
        }
    }

    public void banPlayer(String uuidOrName) {
        if (!this.isRoomHost() || uuidOrName == null || uuidOrName.trim().isEmpty()) {
            return;
        }
        if (this.activeRoomTransport == RoomTransport.PLUGIN && this.pluginAvailable) {
            this.sendPluginPacket(MusicSyncPacketCodec.encodeBanPlayer(uuidOrName.trim()));
            return;
        }
        WebSocket ws = this.relayWs;
        if (ws != null && this.activeRoomTransport == RoomTransport.RELAY) {
            JsonObject msg = new JsonObject();
            msg.addProperty("event", "ban_player");
            msg.addProperty("uuid", uuidOrName.trim());
            try {
                ws.sendText(msg.toString(), true);
            } catch (Throwable ignored) {
            }
        }
    }

    public void leaveRoom() {
        this.roomSessionGen.incrementAndGet();
        boolean wasHost = this.isHost;
        if (this.activeRoomTransport == RoomTransport.PLUGIN && this.pluginAvailable) {
            this.sendPluginPacket(MusicSyncPacketCodec.encodeLeaveRoom());
        } else if (this.activeRoomTransport == RoomTransport.RELAY && this.relayWs != null) {
            try {
                this.relayWs.sendText("{\"event\":\"leave_room\"}", true);
            } catch (Throwable ignored) {
            }
        }
        this.activeRoomTransport = RoomTransport.NONE;
        this.pendingRoomAction = null;
        this.pendingJoinCode = null;
        this.pendingJoinPassword = null;
        this.lastAttemptedJoinCode = null;
        this.fallbackRelayJoinCode = null;
        this.fallbackRelayJoinPassword = null;
        this.fallbackRelayJoinDeadlineMs = 0L;
        this.currentRoom = null;
        this.isHost = false;
        this.roomIsRadio = false;
        this.roomHostName = "";
        this.roomHasPassword = false;
        this.currentRoomPassword = null;
        this.hostReconnecting = false;
        this.hostReconnectGraceSec = 0L;
        this.roomMembers.clear();
        this.resetHostSendSnapshot();
        this.clearSyncedPlaybackState(!wasHost);
        this.setUiFeedback(UiFeedbackLevel.INFO, "Вы вышли из комнаты");
        com.example.yandexmusichud.compat.VoiceChatCompat.onRoomLeft();
        this.refreshSyncScreenAsync();
    }

    public synchronized void shutdown() {
        WebSocket ws = this.relayWs;
        this.relayWs = null;
        this.isConnectingRelay = false;
        this.handshakeSentForConnection = false;
        this.lastSentHandshakeAddress = "";
        this.relayModUsers.clear();
        this.relayPublicRooms = Collections.emptyList();
        this.rebuildMergedPublicRooms();
        this.rebuildActiveModUsers();
        if (ws != null) {
            try {
                ws.sendClose(WebSocket.NORMAL_CLOSURE, "shutdown");
            } catch (Throwable ignored) {
                try {
                    ws.abort();
                } catch (Throwable ignored2) {
                }
            }
        }
    }

    private void resetHostSendSnapshot() {
        this.lastTrackUpdateSent = 0L;
        this.lastSentTrackKey = "";
        this.lastSentStatus = "";
        this.lastSentExpectedPosMs = 0L;
        this.lastSentDirectUrl = "";
        this.lastSentSpeed = 1.0f;
        this.lastSentLyricsOffsetMs = 0;
        this.forceImmediateUrlBroadcast = false;
    }

    public void sendTrackUpdateIfHost(TrackState state) {
        boolean asRoomHost = this.isRoomHost();
        boolean asProxHost = this.pluginAvailable && this.proximityBroadcastEnabled && !this.isInRoom();
        if (!asRoomHost && !asProxHost) {
            return;
        }
        boolean usePluginForRoom = asRoomHost && this.activeRoomTransport == RoomTransport.PLUGIN && this.pluginAvailable;
        boolean useRelayForRoom = asRoomHost && this.activeRoomTransport == RoomTransport.RELAY && this.relayWs != null;
        if (!usePluginForRoom && !useRelayForRoom && !asProxHost) {
            return;
        }
        if (state == null || !state.isActive()) {
            if (this.hadActiveProximityTrackSent && asProxHost) {
                this.hadActiveProximityTrackSent = false;
                this.resetHostSendSnapshot();
                SyncedTrackData clear = new SyncedTrackData("", "", "", 0L, 0L, "stopped", "", "", 1.0f, 0L, 0L, "stop", 0);
                this.sendPluginPacket(MusicSyncPacketCodec.encodeUpdateTrack(clear));
            }
            return;
        }

        long now = System.currentTimeMillis();
        String directMp3Url = state.directUrl();
        String coverUrl = state.coverUrl() != null ? state.coverUrl() : "";
        String resolveKey = (state.artist() + " - " + state.title()).toLowerCase(Locale.ROOT);
        if ((directMp3Url == null || directMp3Url.isEmpty()) && !state.artist().isEmpty()) {
            if (resolveKey.equals(this.lastResolvedTrackKey)) {
                directMp3Url = this.cachedResolvedDirectUrl;
                if (coverUrl.isEmpty()) {
                    coverUrl = this.cachedResolvedCoverUrl;
                }
            } else if (!resolveKey.equals(this.resolvingTrackKey) && !(resolveKey.equals(this.lastFailedResolveTrackKey) && now - this.lastFailedResolveTime < 15000L)) {
                this.resolvingTrackKey = resolveKey;
                this.isResolvingDirectUrl = true;
                final String fTrackKey = resolveKey;
                final String fArtist = state.artist();
                final String fTitle = state.title();
                CompletableFuture.runAsync(() -> {
                    try {
                        String[] res = com.example.yandexmusichud.local.SafeModeStreamer.INSTANCE.resolveDirectMp3Url(fArtist, fTitle);
                        if (res != null && res.length > 0 && res[0] != null && !res[0].isEmpty()) {
                            this.cachedResolvedDirectUrl = res[0];
                            this.cachedResolvedCoverUrl = (res.length > 1 && res[1] != null) ? res[1] : "";
                            this.lastResolvedTrackKey = fTrackKey;
                            this.lastFailedResolveTrackKey = "";
                            this.forceImmediateUrlBroadcast = true;
                        } else {
                            this.lastFailedResolveTrackKey = fTrackKey;
                            this.lastFailedResolveTime = System.currentTimeMillis();
                        }
                    } catch (Throwable ignored) {
                        this.lastFailedResolveTrackKey = fTrackKey;
                        this.lastFailedResolveTime = System.currentTimeMillis();
                    } finally {
                        if (fTrackKey.equals(this.resolvingTrackKey)) {
                            this.resolvingTrackKey = "";
                        }
                        this.isResolvingDirectUrl = false;
                    }
                });
            }
        }
        if (directMp3Url == null) {
            directMp3Url = "";
        }

        long livePosMs = state.getInterpolatedPositionMs();
        float speed = state.playbackSpeed() > 0.05f ? state.playbackSpeed() : 1.0f;
        int hostLyricsOffset = HudConfig.INSTANCE.getTrackSyncOffset(state.artist(), state.title());
        if (YandexMusicHudMod.INSTANCE != null && YandexMusicHudMod.INSTANCE.getLyricsManager() != null) {
            hostLyricsOffset += YandexMusicHudMod.INSTANCE.getLyricsManager().getLiveAcousticOffsetMs();
        }
        hostLyricsOffset = Math.max(-15000, Math.min(15000, hostLyricsOffset));

        String trackKey = (state.artist() + "\n" + state.title()).toLowerCase(Locale.ROOT);
        long expectedPos = this.lastSentExpectedPosMs;
        if ("playing".equalsIgnoreCase(this.lastSentStatus) && this.lastTrackUpdateSent > 0L) {
            long dt = Math.max(0L, now - this.lastTrackUpdateSent);
            float prevSpeed = this.lastSentSpeed > 0.05f ? this.lastSentSpeed : 1.0f;
            expectedPos += Math.round((double) dt * (double) prevSpeed);
        }

        String eventKind = null;
        if (!trackKey.equals(this.lastSentTrackKey)) {
            eventKind = "track_change";
        } else if (!state.status().equalsIgnoreCase(this.lastSentStatus)) {
            eventKind = state.isPlaying() ? "play" : "pause";
        } else if (Math.abs(livePosMs - expectedPos) > 350L) {
            eventKind = "seek";
        } else if (this.forceImmediateUrlBroadcast || (!directMp3Url.isEmpty() && !directMp3Url.equals(this.lastSentDirectUrl))) {
            eventKind = "url_resolved";
        } else if (Math.abs(speed - this.lastSentSpeed) > 0.01f) {
            eventKind = "speed_change";
        } else if (hostLyricsOffset != this.lastSentLyricsOffsetMs) {
            eventKind = "offset_change";
        }

        long heartbeatMs = usePluginForRoom ? 350L : 500L;
        if (eventKind == null && (now - this.lastTrackUpdateSent < heartbeatMs)) {
            return;
        }
        if (eventKind == null) {
            eventKind = "heartbeat";
        }

        this.lastTrackUpdateSent = now;
        this.lastSentTrackKey = trackKey;
        this.lastSentStatus = state.status();
        this.lastSentExpectedPosMs = livePosMs;
        this.lastSentDirectUrl = directMp3Url;
        this.lastSentSpeed = speed;
        this.lastSentLyricsOffsetMs = hostLyricsOffset;
        this.forceImmediateUrlBroadcast = false;
        if (asProxHost) {
            this.hadActiveProximityTrackSent = true;
        }

        if (usePluginForRoom || asProxHost) {
            long anchorServerMs = this.pluginClockEstimator.isLocked() ? this.pluginClockEstimator.toServerTimeMs(now) : 0L;
            SyncedTrackData pktTrack = new SyncedTrackData(
                    state.artist(),
                    state.title(),
                    state.album() != null ? state.album() : "",
                    livePosMs,
                    state.durationMs(),
                    state.status(),
                    directMp3Url,
                    coverUrl,
                    speed,
                    anchorServerMs,
                    0L,
                    eventKind,
                    hostLyricsOffset
            );
            this.sendPluginPacket(MusicSyncPacketCodec.encodeUpdateTrack(pktTrack));
            if (!useRelayForRoom) {
                return;
            }
        }

        WebSocket ws = this.relayWs;
        if (ws == null || !useRelayForRoom) {
            return;
        }
        long relayAnchorMs = this.relayClockEstimator.isLocked() ? this.relayClockEstimator.toServerTimeMs(now) : 0L;
        String combinedCover = !directMp3Url.isEmpty() ? (coverUrl + "|" + directMp3Url) : coverUrl;
        JsonObject trackJson = new JsonObject();
        trackJson.addProperty("artist", state.artist());
        trackJson.addProperty("title", state.title());
        trackJson.addProperty("album", state.album() != null ? state.album() : "");
        trackJson.addProperty("position_ms", livePosMs);
        trackJson.addProperty("duration_ms", state.durationMs());
        trackJson.addProperty("state", state.status());
        trackJson.addProperty("direct_url", directMp3Url);
        trackJson.addProperty("cover_url", combinedCover);
        trackJson.addProperty("playback_speed", speed);
        trackJson.addProperty("anchor_server_time_ms", relayAnchorMs);
        trackJson.addProperty("event_kind", eventKind);
        trackJson.addProperty("lyrics_offset_ms", hostLyricsOffset);

        JsonObject payload = new JsonObject();
        payload.addProperty("event", "update_track");
        payload.add("track", trackJson);
        try {
            ws.sendText(payload.toString(), true);
        } catch (Throwable ignored) {
        }
    }

    private static String getJsonString(JsonObject obj, String key, String def) {
        if (obj == null) {
            return def;
        }
        JsonElement el = obj.get(key);
        return el != null && el.isJsonPrimitive() ? el.getAsString() : def;
    }

    private static long getJsonLong(JsonObject obj, String key, long def) {
        if (obj == null) {
            return def;
        }
        JsonElement el = obj.get(key);
        if (el != null && el.isJsonPrimitive()) {
            try {
                return el.getAsLong();
            } catch (Throwable ignored) {
            }
        }
        return def;
    }

    private static float getJsonFloat(JsonObject obj, String key, float def) {
        if (obj == null) {
            return def;
        }
        JsonElement el = obj.get(key);
        if (el != null && el.isJsonPrimitive()) {
            try {
                return el.getAsFloat();
            } catch (Throwable ignored) {
            }
        }
        return def;
    }

    private static int getJsonInt(JsonObject obj, String key, int def) {
        if (obj == null) {
            return def;
        }
        JsonElement el = obj.get(key);
        if (el != null && el.isJsonPrimitive()) {
            try {
                return el.getAsInt();
            } catch (Throwable ignored) {
            }
        }
        return def;
    }

    private static boolean getJsonBoolean(JsonObject obj, String key, boolean def) {
        if (obj == null) {
            return def;
        }
        JsonElement el = obj.get(key);
        if (el != null && el.isJsonPrimitive()) {
            try {
                return el.getAsBoolean();
            } catch (Throwable ignored) {
            }
        }
        return def;
    }

    private static void sendChatAsync(class_310 mc, String msg) {
        if (mc != null) {
            mc.execute(() -> {
                if (mc.field_1724 != null) {
                    mc.field_1724.method_7353((class_2561)class_2561.method_43470(msg), false);
                }
            });
        }
    }

    private void refreshSyncScreenAsync() {
        class_310 mc = class_310.method_1551();
        if (mc != null) {
            mc.execute(() -> {
                if (mc.field_1755 instanceof MusicSyncScreen s) {
                    s.refreshUI();
                }
            });
        }
    }

    private void applyIncomingSyncedTrack(
            String artist,
            String title,
            String album,
            long posMs,
            long durMs,
            String st,
            String directUrl,
            String coverUrl,
            float playbackSpeed,
            long anchorServerMs,
            long seq,
            String eventKind,
            int lyricsOffsetMs,
            boolean isProximityTrack
    ) {
        if (this.isHost && !isProximityTrack) {
            return;
        }
        if (isProximityTrack && this.isInRoom()) {
            return;
        }
        boolean active = (title != null && !title.isEmpty()) || (artist != null && !artist.isEmpty());
        if (!active) {
            if (isProximityTrack) {
                this.proximityListeningActive = false;
                this.clearSyncedPlaybackState(true);
            }
            return;
        }

        String trackKey = ((artist != null ? artist : "") + "|" + (title != null ? title : "")).toLowerCase(Locale.ROOT);
        boolean urgent = "track_change".equals(eventKind) || "seek".equals(eventKind) || "play".equals(eventKind) || "pause".equals(eventKind) || "url_resolved".equals(eventKind);
        if (!urgent && trackKey.equals(this.lastSyncedSeqTrackKey) && seq > 0L && seq < this.lastSyncedSeq) {
            return;
        }
        this.lastSyncedSeqTrackKey = trackKey;
        if (seq > 0L) {
            this.lastSyncedSeq = seq;
        }

        float cleanSpeed = (Float.isFinite(playbackSpeed) && playbackSpeed >= 0.05f && playbackSpeed <= 4.0f) ? playbackSpeed : 1.0f;
        long nowLocal = System.currentTimeMillis();
        SyncClockEstimator clk = this.getClockEstimator();
        long localAnchorMs = (anchorServerMs > 0L && clk.isLocked()) ? clk.toLocalTimeMs(anchorServerMs) : nowLocal;

        this.syncedAnchorPosMs = posMs;
        this.syncedAnchorServerMs = anchorServerMs;
        this.syncedLyricsOffsetMs = lyricsOffsetMs;

        String cleanDirect = (directUrl != null && !directUrl.isEmpty()) ? directUrl : null;
        String cleanCover = (coverUrl != null && !coverUrl.isEmpty()) ? coverUrl : null;
        String platform = TrackState.detectPlatform(title, artist, album);
        String platformName = TrackState.platformDisplayName(platform);
        String playUrl = TrackState.generatePlayUrlForPlatform(platform, title, artist);
        TrackState nextTrack = new TrackState(true, title, artist, album, st, posMs, durMs, null, localAnchorMs, platform, platformName, playUrl, cleanSpeed, cleanDirect, cleanCover);

        final long gen = this.roomSessionGen.get();
        boolean manualSnap = this.pendingManualResync;
        if (manualSnap) {
            this.pendingManualResync = false;
        }
        final boolean forceImmediateSync = "seek".equals(eventKind) || manualSnap;
        this.syncedTrack = nextTrack;
        if (!this.isHost) {
            CompletableFuture.runAsync(() -> {
                if (this.roomSessionGen.get() != gen || this.isHost) {
                    return;
                }
                if (!this.isInRoom() && !this.isProximityListeningActive()) {
                    return;
                }
                LocalMusicPlayer.getInstance().syncToTrack(nextTrack, forceImmediateSync);
            });
        }
    }

    public void handleIncomingPluginPayload(byte[] data) {
        if (data == null || data.length == 0) {
            return;
        }
        long nowRecv = System.currentTimeMillis();
        try {
            S2CPacket pkt = MusicSyncPacketCodec.decodeS2C(data);
            switch (pkt) {
                case HelloAck ack -> {
                    boolean newlyConnected = !this.pluginAvailable;
                    this.pluginAvailable = true;
                    this.serverProximityEnabled = ack.proximityEnabled();
                    this.serverProximityRadius = ack.proximityRadius();
                    this.pluginRadioAllowed = ack.radioAllowed();
                    if (newlyConnected) {
                        this.pluginClockEstimator.reset();
                        this.startPluginNtpBurst(nowRecv);
                        this.sendPluginPacket(MusicSyncPacketCodec.encodeListRooms());
                        if (this.proximityBroadcastEnabled || this.proximityListenEnabled) {
                            this.sendPluginPacket(MusicSyncPacketCodec.encodeSetProximity(this.proximityBroadcastEnabled, this.proximityListenEnabled));
                        }
                    }
                    this.refreshSyncScreenAsync();
                }
                case ClockPong pong -> {
                    this.pendingPluginClockPings.remove(pong.seq());
                    this.pluginClockEstimator.recordSample(pong.clientTimeMs(), pong.serverRecvMs(), pong.serverSendMs(), nowRecv);
                    this.pluginPingMs = (int) Math.max(0L, Math.min(9999L, this.pluginClockEstimator.getBestRttMs()));
                }
                case ModUsers users -> {
                    this.pluginModUsers.clear();
                    for (UUID u : users.uuids()) {
                        if (u != null) {
                            this.pluginModUsers.add(u);
                        }
                    }
                    this.rebuildActiveModUsers();
                }
                case RoomState rs -> {
                    class_310 mc = class_310.method_1551();
                    String localUuid = this.resolveLocalPlayerUuidString(mc);
                    switch (rs.mode()) {
                        case MusicSyncPacketCodec.ROOM_MODE_CREATED -> {
                            this.roomSessionGen.incrementAndGet();
                            this.activeRoomTransport = RoomTransport.PLUGIN;
                            this.lastAttemptedJoinCode = null;
                            this.fallbackRelayJoinCode = null;
                            this.currentRoom = rs.roomCode();
                            this.isHost = true;
                            this.roomIsRadio = rs.isRadio();
                            this.roomHasPassword = rs.hasPassword();
                            this.roomHostName = rs.hostName();
                            this.hostReconnecting = false;
                            this.hostReconnectGraceSec = 0L;
                            this.proximityListeningActive = false;
                            this.resetHostSendSnapshot();
                            this.setUiFeedback(UiFeedbackLevel.SUCCESS, rs.isRadio() ? "Радио запущено" : ("Комната " + this.currentRoom + " создана"));
                            com.example.yandexmusichud.compat.VoiceChatCompat.onRoomJoined(this.currentRoom, "");
                            sendChatAsync(mc, "§b♫ [Music Sync] §aКомната §e" + this.currentRoom + " §aсоздана на сервере!" + (rs.isRadio() ? " §6[Радио]" : "") + (rs.hasPassword() ? " §6[С паролем]" : ""));
                            this.refreshSyncScreenAsync();
                        }
                        case MusicSyncPacketCodec.ROOM_MODE_JOINED -> {
                            this.roomSessionGen.incrementAndGet();
                            this.activeRoomTransport = RoomTransport.PLUGIN;
                            this.lastAttemptedJoinCode = null;
                            this.fallbackRelayJoinCode = null;
                            this.currentRoom = rs.roomCode();
                            this.isHost = localUuid != null && rs.hostUuid() != null && localUuid.equalsIgnoreCase(rs.hostUuid());
                            this.roomIsRadio = rs.isRadio();
                            this.roomHasPassword = rs.hasPassword();
                            this.roomHostName = rs.hostName();
                            this.hostReconnecting = false;
                            this.hostReconnectGraceSec = 0L;
                            this.proximityListeningActive = false;
                            if (this.isHost) {
                                this.resetHostSendSnapshot();
                            }
                            this.setUiFeedback(UiFeedbackLevel.SUCCESS, "Вы в комнате " + this.currentRoom);
                            com.example.yandexmusichud.compat.VoiceChatCompat.onRoomJoined(this.currentRoom, this.roomHostName);
                            sendChatAsync(mc, "§b♫ [Music Sync] §aВы вошли в комнату §e" + this.currentRoom + " §7(Хост: §f" + this.roomHostName + "§7)");
                            this.refreshSyncScreenAsync();
                        }
                        case MusicSyncPacketCodec.ROOM_MODE_CLOSED, MusicSyncPacketCodec.ROOM_MODE_KICKED -> {
                            if (this.activeRoomTransport == RoomTransport.PLUGIN || this.activeRoomTransport == RoomTransport.NONE) {
                                String reason = rs.reason().isEmpty() ? "Сессия завершена." : rs.reason();
                                sendChatAsync(mc, "§b♫ [Music Sync] §c" + reason);
                                this.leaveRoomLocalOnly();
                                this.setUiFeedback(UiFeedbackLevel.WARN, reason);
                                this.refreshSyncScreenAsync();
                            }
                        }
                        case MusicSyncPacketCodec.ROOM_MODE_HOST_RECONNECTING -> {
                            long sec = Math.max(1L, rs.extraMs() / 1000L);
                            this.hostReconnecting = true;
                            this.hostReconnectGraceSec = sec;
                            this.setUiFeedback(UiFeedbackLevel.WARN, "Ждём переподключения хоста (" + sec + " с)");
                            sendChatAsync(mc, "§b♫ [Music Sync] §eХост §f" + rs.hostName() + " §eпереподключается (ожидание " + sec + " сек)...");
                            this.refreshSyncScreenAsync();
                        }
                        case MusicSyncPacketCodec.ROOM_MODE_HOST_RESUMED -> {
                            this.hostReconnecting = false;
                            this.hostReconnectGraceSec = 0L;
                            this.setUiFeedback(UiFeedbackLevel.SUCCESS, "Хост " + rs.hostName() + " вернулся");
                            sendChatAsync(mc, "§b♫ [Music Sync] §aХост §f" + rs.hostName() + " §aвернулся в сессию!");
                            this.refreshSyncScreenAsync();
                        }
                        case MusicSyncPacketCodec.ROOM_MODE_HOST_TRANSFERRED -> {
                            this.roomHostName = rs.hostName();
                            boolean amINewHost = localUuid != null && rs.hostUuid() != null && localUuid.equalsIgnoreCase(rs.hostUuid());
                            this.isHost = amINewHost;
                            this.hostReconnecting = false;
                            this.hostReconnectGraceSec = 0L;
                            if (amINewHost) {
                                this.resetHostSendSnapshot();
                            }
                            this.setUiFeedback(UiFeedbackLevel.INFO, "Новый хост: " + rs.hostName());
                            sendChatAsync(mc, "§b♫ [Music Sync] §eНовый организатор комнаты: §b" + rs.hostName());
                            this.refreshSyncScreenAsync();
                        }
                        default -> {
                        }
                    }
                }
                case SyncTrack st -> {
                    boolean prox = st.sourceType() == MusicSyncPacketCodec.SOURCE_PROXIMITY;
                    if (prox) {
                        if (this.isInRoom()) {
                            return;
                        }
                        this.proximityListeningActive = true;
                        this.proximityHostName = st.hostName();
                        this.proximityVolumeMultiplier = Math.max(0.0f, Math.min(1.0f, st.proximityVolume()));
                        LocalMusicPlayer.getInstance().applyLiveVolume();
                    } else if (this.activeRoomTransport != RoomTransport.PLUGIN) {
                        return;
                    }
                    SyncedTrackData t = st.track();
                    this.applyIncomingSyncedTrack(
                            t.artist(),
                            t.title(),
                            t.album(),
                            t.positionMs(),
                            t.durationMs(),
                            t.status(),
                            t.directUrl(),
                            t.coverUrl(),
                            t.playbackSpeed(),
                            t.anchorServerTimeMs() > 0L ? t.anchorServerTimeMs() : st.serverTimeMs(),
                            t.seq(),
                            t.eventKind(),
                            t.lyricsOffsetMs(),
                            prox
                    );
                }
                case RoomMembers rm -> {
                    if (this.activeRoomTransport == RoomTransport.PLUGIN && rm.roomCode().equals(this.currentRoom)) {
                        this.roomMembers.clear();
                        for (RoomMemberEntry e : rm.members()) {
                            this.roomMembers.add(new RoomMember(e.name(), e.uuid(), e.isHost(), e.pingMs(), e.driftMs()));
                        }
                        this.refreshSyncScreenAsync();
                    }
                }
                case ServerRooms sr -> {
                    List<PublicRoomInfo> next = new ArrayList<>();
                    for (PublicRoomEntry e : sr.rooms()) {
                        next.add(new PublicRoomInfo(e.code(), e.hostName(), e.membersCount(), e.hasPassword(), e.isRadio(), e.trackTitle(), e.trackArtist(), true));
                    }
                    this.pluginPublicRooms = next;
                    this.rebuildMergedPublicRooms();
                    this.refreshSyncScreenAsync();
                }
                case ProximityUpdate pu -> {
                    if (!pu.active()) {
                        this.proximityListeningActive = false;
                        this.proximityVolumeMultiplier = 1.0f;
                        this.proximityHostName = "";
                        this.proximityDistanceBlocks = 0.0f;
                        if (!this.isInRoom()) {
                            this.clearSyncedPlaybackState(true);
                        }
                        LocalMusicPlayer.getInstance().applyLiveVolume();
                    } else if (!this.isInRoom()) {
                        this.proximityListeningActive = true;
                        this.proximityHostName = pu.hostName();
                        this.proximityDistanceBlocks = pu.distanceBlocks();
                        this.proximityVolumeMultiplier = Math.max(0.0f, Math.min(1.0f, pu.volumeMultiplier()));
                        LocalMusicPlayer.getInstance().applyLiveVolume();
                    }
                    this.refreshSyncScreenAsync();
                }
                case ErrorNotice err -> {
                    String errText = err.message() != null ? err.message() : "Ошибка";
                    String fbCode = this.fallbackRelayJoinCode;
                    String fbPass = this.fallbackRelayJoinPassword;
                    long fbDeadline = this.fallbackRelayJoinDeadlineMs;
                    String lowErr = errText.toLowerCase(Locale.ROOT);
                    if (fbCode != null && !fbCode.isEmpty() && nowRecv <= fbDeadline && (lowErr.contains("не найдена") || lowErr.contains("not found"))) {
                        this.fallbackRelayJoinCode = null;
                        this.fallbackRelayJoinPassword = null;
                        this.fallbackRelayJoinDeadlineMs = 0L;
                        this.joinViaRelay(fbCode, fbPass);
                        return;
                    }
                    this.fallbackRelayJoinCode = null;
                    this.handleSyncErrorFeedback(errText, this.lastAttemptedJoinCode);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void handleSyncErrorFeedback(String rawError, String attemptedCode) {
        String errText = rawError != null ? rawError : "Ошибка";
        String lowErr = errText.toLowerCase(Locale.ROOT);
        if (lowErr.contains("replaced by newer connection")) {
            return;
        }
        if (lowErr.contains("защищена паролем") && attemptedCode != null && !attemptedCode.isEmpty()) {
            this.passwordPromptRoomCode = attemptedCode;
        }
        this.setUiFeedback(UiFeedbackLevel.ERROR, errText);
        class_310 mc = class_310.method_1551();
        sendChatAsync(mc, "§b♫ [Music Sync] §c" + errText);
        this.refreshSyncScreenAsync();
    }

    private void leaveRoomLocalOnly() {
        this.roomSessionGen.incrementAndGet();
        boolean wasHost = this.isHost;
        this.activeRoomTransport = RoomTransport.NONE;
        this.pendingRoomAction = null;
        this.pendingJoinCode = null;
        this.pendingJoinPassword = null;
        this.lastAttemptedJoinCode = null;
        this.fallbackRelayJoinCode = null;
        this.fallbackRelayJoinPassword = null;
        this.fallbackRelayJoinDeadlineMs = 0L;
        this.currentRoom = null;
        this.isHost = false;
        this.roomIsRadio = false;
        this.roomHostName = "";
        this.roomHasPassword = false;
        this.currentRoomPassword = null;
        this.hostReconnecting = false;
        this.hostReconnectGraceSec = 0L;
        this.roomMembers.clear();
        this.resetHostSendSnapshot();
        this.clearSyncedPlaybackState(!wasHost);
        com.example.yandexmusichud.compat.VoiceChatCompat.onRoomLeft();
    }

    private void parseTrackPayload(JsonObject tObj, long packetServerTimeMs) {
        if (tObj == null) {
            return;
        }
        String artist = getJsonString(tObj, "artist", "");
        String title = getJsonString(tObj, "title", "");
        String album = getJsonString(tObj, "album", "");
        long pos = getJsonLong(tObj, "position_ms", 0L);
        long dur = getJsonLong(tObj, "duration_ms", 0L);
        String st = getJsonString(tObj, "state", "playing");
        String directUrl = getJsonString(tObj, "direct_url", null);
        String coverUrl = getJsonString(tObj, "cover_url", null);
        int sep = coverUrl != null ? coverUrl.indexOf('|') : -1;
        if (sep >= 0) {
            if (directUrl == null || directUrl.isEmpty()) {
                directUrl = coverUrl.substring(sep + 1);
            }
            coverUrl = coverUrl.substring(0, sep);
        }
        float speed = getJsonFloat(tObj, "playback_speed", 1.0f);
        long anchorServerMs = getJsonLong(tObj, "anchor_server_time_ms", packetServerTimeMs);
        if (anchorServerMs <= 0L) {
            anchorServerMs = packetServerTimeMs;
        }
        long seq = getJsonLong(tObj, "seq", 0L);
        String eventKind = getJsonString(tObj, "event_kind", "heartbeat");
        int lyricsOffset = getJsonInt(tObj, "lyrics_offset_ms", 0);
        this.applyIncomingSyncedTrack(artist, title, album, pos, dur, st, directUrl, coverUrl, speed, anchorServerMs, seq, eventKind, lyricsOffset, false);
    }

    private void applyMembersArray(JsonArray arr) {
        if (arr == null) {
            return;
        }
        this.roomMembers.clear();
        for (int i = 0; i < arr.size(); i++) {
            JsonElement el = arr.get(i);
            if (el == null || !el.isJsonObject()) {
                continue;
            }
            JsonObject m = el.getAsJsonObject();
            String name = getJsonString(m, "name", "Игрок");
            String uuid = getJsonString(m, "uuid", "");
            boolean hostFlag = getJsonBoolean(m, "is_host", false);
            int ping = getJsonInt(m, "ping_ms", 0);
            int drift = getJsonInt(m, "drift_ms", 0);
            this.roomMembers.add(new RoomMember(name, uuid, hostFlag, ping, drift));
        }
    }

    private void handleIncomingRelayJson(String json) {
        if (json == null || json.isEmpty()) {
            return;
        }
        long nowRecv = System.currentTimeMillis();
        try {
            JsonElement parsed = JsonParser.parseString(json);
            if (!parsed.isJsonObject()) {
                return;
            }
            JsonObject obj = parsed.getAsJsonObject();
            String event = getJsonString(obj, "event", "");
            if ("clock_pong".equals(event)) {
                long t0 = getJsonLong(obj, "client_time_ms", 0L);
                long t1 = getJsonLong(obj, "server_recv_ms", 0L);
                long t2 = getJsonLong(obj, "server_send_ms", 0L);
                int seq = getJsonInt(obj, "seq", 0);
                this.pendingRustClockPings.remove(seq);
                this.relayClockEstimator.recordSample(t0, t1, t2, nowRecv);
                this.relayPingMs = (int) Math.max(0L, Math.min(9999L, this.relayClockEstimator.getBestRttMs()));
            } else if ("pong".equals(event)) {
                long srvTime = getJsonLong(obj, "server_time_ms", 0L);
                if (this.lastRelayClockPingTime > 0L && srvTime > 0L) {
                    this.relayClockEstimator.recordSample(this.lastRelayClockPingTime, srvTime, srvTime, nowRecv);
                    this.relayPingMs = (int) Math.max(0L, Math.min(9999L, this.relayClockEstimator.getBestRttMs()));
                }
            } else if ("active_mod_users".equals(event) || "welcome".equals(event)) {
                JsonArray arr = obj.has("users") && obj.get("users").isJsonArray()
                        ? obj.getAsJsonArray("users")
                        : (obj.has("server_players") && obj.get("server_players").isJsonArray() ? obj.getAsJsonArray("server_players") : null);
                if (arr != null) {
                    this.relayModUsers.clear();
                    for (int i = 0; i < arr.size(); i++) {
                        try {
                            JsonElement elem = arr.get(i);
                            if (elem != null && elem.isJsonPrimitive()) {
                                this.relayModUsers.add(UUID.fromString(elem.getAsString()));
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    this.rebuildActiveModUsers();
                }
                if ("welcome".equals(event)) {
                    WebSocket ws = this.relayWs;
                    if (ws != null) {
                        try {
                            ws.sendText("{\"event\":\"list_server_rooms\"}", true);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            } else if ("room_created".equals(event)) {
                long gen = this.roomSessionGen.incrementAndGet();
                this.activeRoomTransport = RoomTransport.RELAY;
                this.lastAttemptedJoinCode = null;
                this.currentRoom = getJsonString(obj, "room", "");
                this.isHost = true;
                this.roomIsRadio = false;
                this.roomHasPassword = getJsonBoolean(obj, "has_password", false);
                this.hostReconnecting = false;
                this.hostReconnectGraceSec = 0L;
                this.resetHostSendSnapshot();
                if (obj.has("members") && obj.get("members").isJsonArray()) {
                    this.applyMembersArray(obj.getAsJsonArray("members"));
                } else {
                    this.roomMembers.clear();
                    this.roomMembers.add(new RoomMember("Хост", "", true, this.relayPingMs, 0));
                }
                this.setUiFeedback(UiFeedbackLevel.SUCCESS, "Комната " + this.currentRoom + " создана");
                class_310 mc = class_310.method_1551();
                com.example.yandexmusichud.compat.VoiceChatCompat.onRoomJoined(this.currentRoom, "");
                sendChatAsync(mc, "§b♫ [Music Sync] §aКомната создана! Код: §e" + this.currentRoom + (this.roomHasPassword ? " §6[С паролем]" : "") + " §7(Вход: §f/musicsync join " + this.currentRoom + "§7)");
                if (mc != null) {
                    mc.execute(() -> {
                        if (this.roomSessionGen.get() == gen && this.roomMembers.size() == 1 && this.roomMembers.get(0).uuid().isEmpty()) {
                            String realName = this.resolveLocalPlayerName(mc);
                            String realUuid = this.resolveLocalPlayerUuidString(mc);
                            this.roomMembers.set(0, new RoomMember(realName, realUuid != null ? realUuid : "", true, this.relayPingMs, 0));
                        }
                        if (mc.field_1755 instanceof MusicSyncScreen s) {
                            s.refreshUI();
                        }
                    });
                }
                this.requestServerRooms();
            } else if ("joined_room".equals(event)) {
                this.roomSessionGen.incrementAndGet();
                this.activeRoomTransport = RoomTransport.RELAY;
                this.lastAttemptedJoinCode = null;
                this.currentRoom = getJsonString(obj, "room", "");
                class_310 mc = class_310.method_1551();
                String localUuid = this.resolveLocalPlayerUuidString(mc);
                String hostUuid = getJsonString(obj, "host_uuid", "");
                this.isHost = localUuid != null && !hostUuid.isEmpty() && localUuid.equalsIgnoreCase(hostUuid);
                this.roomIsRadio = false;
                this.roomHasPassword = getJsonBoolean(obj, "has_password", false);
                this.roomHostName = getJsonString(obj, "host_name", "Хост");
                this.hostReconnecting = false;
                this.hostReconnectGraceSec = 0L;
                if (this.isHost) {
                    this.resetHostSendSnapshot();
                }
                if (obj.has("members") && obj.get("members").isJsonArray()) {
                    this.applyMembersArray(obj.getAsJsonArray("members"));
                } else {
                    this.roomMembers.clear();
                    this.roomMembers.add(new RoomMember(this.roomHostName, hostUuid, true, 0, 0));
                    this.roomMembers.add(new RoomMember(this.resolveLocalPlayerName(mc), localUuid != null ? localUuid : "", false, this.relayPingMs, 0));
                }
                this.setUiFeedback(UiFeedbackLevel.SUCCESS, "Вы в комнате " + this.currentRoom);
                com.example.yandexmusichud.compat.VoiceChatCompat.onRoomJoined(this.currentRoom, this.roomHostName);
                sendChatAsync(mc, "§b♫ [Music Sync] §aВы вошли в комнату §e" + this.currentRoom + " §7(Хост: §f" + this.roomHostName + "§7)");
                long srvTime = getJsonLong(obj, "server_time_ms", 0L);
                if (!this.isHost && obj.has("track") && obj.get("track").isJsonObject()) {
                    this.parseTrackPayload(obj.getAsJsonObject("track"), srvTime);
                }
                this.refreshSyncScreenAsync();
            } else if ("kicked".equals(event)) {
                if (this.activeRoomTransport == RoomTransport.RELAY || this.activeRoomTransport == RoomTransport.NONE) {
                    String reason = getJsonString(obj, "reason", "Вы были исключены из комнаты.");
                    class_310 mc = class_310.method_1551();
                    sendChatAsync(mc, "§b♫ [Music Sync] §c" + reason);
                    this.leaveRoomLocalOnly();
                    this.setUiFeedback(UiFeedbackLevel.ERROR, reason);
                    this.refreshSyncScreenAsync();
                }
            } else if ("sync_track".equals(event)) {
                if (this.activeRoomTransport != RoomTransport.RELAY) {
                    return;
                }
                long srvTime = getJsonLong(obj, "server_time_ms", 0L);
                if (!this.isHost && obj.has("track") && obj.get("track").isJsonObject()) {
                    this.parseTrackPayload(obj.getAsJsonObject("track"), srvTime);
                }
            } else if ("room_members".equals(event)) {
                if (this.activeRoomTransport != RoomTransport.RELAY) {
                    return;
                }
                String rCode = getJsonString(obj, "room", "");
                if (rCode.equals(this.currentRoom) && obj.has("members") && obj.get("members").isJsonArray()) {
                    this.applyMembersArray(obj.getAsJsonArray("members"));
                    this.refreshSyncScreenAsync();
                }
            } else if ("server_rooms".equals(event)) {
                List<PublicRoomInfo> next = new ArrayList<>();
                if (obj.has("rooms") && obj.get("rooms").isJsonArray()) {
                    JsonArray arr = obj.getAsJsonArray("rooms");
                    for (int i = 0; i < arr.size(); i++) {
                        JsonElement el = arr.get(i);
                        if (el == null || !el.isJsonObject()) {
                            continue;
                        }
                        JsonObject r = el.getAsJsonObject();
                        next.add(new PublicRoomInfo(
                                getJsonString(r, "code", ""),
                                getJsonString(r, "host_name", ""),
                                getJsonInt(r, "members_count", 1),
                                getJsonBoolean(r, "has_password", false),
                                false,
                                getJsonString(r, "track_title", ""),
                                getJsonString(r, "track_artist", ""),
                                false
                        ));
                    }
                }
                this.relayPublicRooms = next;
                this.rebuildMergedPublicRooms();
                this.refreshSyncScreenAsync();
            } else if ("player_joined".equals(event)) {
                if (this.activeRoomTransport != RoomTransport.RELAY) {
                    return;
                }
                String pName = getJsonString(obj, "name", "Игрок");
                String pUuid = getJsonString(obj, "uuid", "");
                if (obj.has("members") && obj.get("members").isJsonArray()) {
                    this.applyMembersArray(obj.getAsJsonArray("members"));
                } else {
                    boolean exists = false;
                    for (RoomMember m : this.roomMembers) {
                        if (m.name().equalsIgnoreCase(pName) || (!pUuid.isEmpty() && m.uuid().equalsIgnoreCase(pUuid))) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        this.roomMembers.add(new RoomMember(pName, pUuid, false, 0, 0));
                    }
                }
                this.setUiFeedback(UiFeedbackLevel.INFO, pName + " вошёл в комнату");
                class_310 mc = class_310.method_1551();
                sendChatAsync(mc, "§b♫ [Music Sync] §f" + pName + " §aприсоединился к вашей сессии!");
                this.refreshSyncScreenAsync();
            } else if ("player_left".equals(event)) {
                if (this.activeRoomTransport != RoomTransport.RELAY) {
                    return;
                }
                String pName = getJsonString(obj, "name", "");
                String pUuid = getJsonString(obj, "uuid", "");
                if (obj.has("members") && obj.get("members").isJsonArray()) {
                    this.applyMembersArray(obj.getAsJsonArray("members"));
                } else {
                    this.roomMembers.removeIf(m -> m.name().equalsIgnoreCase(pName) || (!pUuid.isEmpty() && m.uuid().equalsIgnoreCase(pUuid)));
                }
                String shownName = pName.isEmpty() ? "Игрок" : pName;
                this.setUiFeedback(UiFeedbackLevel.INFO, shownName + " вышел");
                class_310 mc = class_310.method_1551();
                sendChatAsync(mc, "§b♫ [Music Sync] §7" + shownName + " покинул комнату.");
                this.refreshSyncScreenAsync();
            } else if ("host_reconnecting".equals(event)) {
                if (this.activeRoomTransport != RoomTransport.RELAY) {
                    return;
                }
                long graceMs = getJsonLong(obj, "grace_ms", 15000L);
                long sec = Math.max(1L, graceMs / 1000L);
                this.hostReconnecting = true;
                this.hostReconnectGraceSec = sec;
                this.setUiFeedback(UiFeedbackLevel.WARN, "Ждём переподключения хоста (" + sec + " с)");
                class_310 mc = class_310.method_1551();
                sendChatAsync(mc, "§b♫ [Music Sync] §eХост переподключается (ожидание " + sec + " сек)...");
                this.refreshSyncScreenAsync();
            } else if ("host_resumed".equals(event)) {
                if (this.activeRoomTransport != RoomTransport.RELAY) {
                    return;
                }
                String hName = getJsonString(obj, "host_name", "Хост");
                this.hostReconnecting = false;
                this.hostReconnectGraceSec = 0L;
                this.setUiFeedback(UiFeedbackLevel.SUCCESS, "Хост " + hName + " вернулся");
                class_310 mc = class_310.method_1551();
                sendChatAsync(mc, "§b♫ [Music Sync] §aХост §f" + hName + " §aвернулся в сессию!");
                this.refreshSyncScreenAsync();
            } else if ("host_transferred".equals(event)) {
                if (this.activeRoomTransport != RoomTransport.RELAY) {
                    return;
                }
                String hName = getJsonString(obj, "host_name", "Хост");
                String hUuid = getJsonString(obj, "host_uuid", "");
                this.roomHostName = hName;
                class_310 mc = class_310.method_1551();
                String localUuid = this.resolveLocalPlayerUuidString(mc);
                boolean amINewHost = localUuid != null && !hUuid.isEmpty() && localUuid.equalsIgnoreCase(hUuid);
                this.isHost = amINewHost;
                this.hostReconnecting = false;
                this.hostReconnectGraceSec = 0L;
                if (amINewHost) {
                    this.resetHostSendSnapshot();
                }
                this.setUiFeedback(UiFeedbackLevel.INFO, "Новый хост: " + hName);
                sendChatAsync(mc, "§b♫ [Music Sync] §eНовый организатор комнаты: §b" + hName);
                this.refreshSyncScreenAsync();
            } else if ("room_closed".equals(event)) {
                if (this.activeRoomTransport == RoomTransport.RELAY || this.activeRoomTransport == RoomTransport.NONE) {
                    String reason = getJsonString(obj, "reason", "Комната закрыта");
                    class_310 mc = class_310.method_1551();
                    sendChatAsync(mc, "§b♫ [Music Sync] §cКомната закрыта: " + reason);
                    this.leaveRoomLocalOnly();
                    this.setUiFeedback(UiFeedbackLevel.WARN, reason);
                    this.refreshSyncScreenAsync();
                }
            } else if ("error".equals(event)) {
                String msg = getJsonString(obj, "message", "Ошибка");
                this.handleSyncErrorFeedback(msg, this.lastAttemptedJoinCode);
            }
        } catch (Throwable ignored) {
        }
    }
}
