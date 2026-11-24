package com.example.yandexmusichud.local;

import com.example.yandexmusichud.audio.AudioDropDetector;
import com.example.yandexmusichud.config.HudConfig;
import com.example.yandexmusichud.ducking.SmartDuckingManager;
import com.example.yandexmusichud.network.TrackState;
import com.example.yandexmusichud.texture.CoverTextureManager;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.stb.STBVorbisInfo;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public class LocalMusicPlayer {
    public static final long SYNC_DEADBAND_MS = 350L;
    public static final long SYNC_HARD_SEEK_MS = 1000L;
    public static final long SYNC_SUSTAINED_MS = 450L;
    public static final long SYNC_SEEK_COOLDOWN_MS = 1500L;
    public static final long SYNC_HARD_COOLDOWN_MS = 400L;
    public static final long MANUAL_RESYNC_THRESHOLD_MS = 60L;

    private static final LocalMusicPlayer INSTANCE = new LocalMusicPlayer();

    private final List<LocalMusicTrack> playlist = new ArrayList<>();
    private int currentIndex = -1;
    private volatile boolean isPlaying = false;
    private volatile boolean isPaused = false;
    private volatile boolean shouldStop = false;
    private volatile long playbackSessionId = 0L;
    private volatile float volume = 0.8f;
    private volatile boolean shuffle = false;
    private volatile boolean repeat = false;
    private volatile long currentPositionOffsetMs = 0L;
    private volatile long pausedPositionMs = 0L;
    private Thread playbackThread = null;
    private volatile VolumeAudioDevice currentAudioDevice = null;
    private volatile SourceDataLine currentLine = null;
    private volatile Bitstream currentBitstream = null;
    private final Random random = new Random();
    private LocalMusicTrack lastReportedTrack = null;
    private String lastSyncedMissingKey = "";
    private long lastMissingScanTime = 0L;
    private int consecutivePlaybackErrors = 0;
    private boolean initialized = false;
    private volatile int activeStreamSampleRate = 44100;
    private volatile long lastSeekOrStartWallMs = 0L;
    private long sustainedDriftStartMs = 0L;
    private int sustainedDriftSign = 0;
    private volatile long lastCalculatedDriftMs = 0L;
    private volatile long lastSyncTimestamp = 0L;
    private volatile String lastSyncStatusText = "ОЖИДАНИЕ";
    private volatile int lastSyncStatusColor = 0xFFAAAAAA;

    private LocalMusicPlayer() {}

    public static LocalMusicPlayer getInstance() {
        return INSTANCE;
    }

    public static boolean shouldSeekForDrift(long driftMs, boolean forceImmediate, long nowMs, long lastSeekOrStartWallMs, long sustainedDriftStartMs) {
        long absDrift = Math.abs(driftMs);
        if (forceImmediate) {
            return absDrift > MANUAL_RESYNC_THRESHOLD_MS;
        }
        if (absDrift > SYNC_HARD_SEEK_MS) {
            return (nowMs - lastSeekOrStartWallMs) >= SYNC_HARD_COOLDOWN_MS;
        }
        if (absDrift > SYNC_DEADBAND_MS) {
            return (nowMs - lastSeekOrStartWallMs) >= SYNC_SEEK_COOLDOWN_MS
                    && sustainedDriftStartMs > 0L
                    && (nowMs - sustainedDriftStartMs) >= SYNC_SUSTAINED_MS;
        }
        return false;
    }

    public static void applySoftwareVolumeLe16(byte[] buf, int len, float vol) {
        if (buf == null || len < 2 || vol == 1.0f) {
            return;
        }
        int safeLen = Math.min(len, buf.length);
        for (int i = 0; i + 1 < safeLen; i += 2) {
            int sample = (short) ((buf[i] & 0xFF) | ((buf[i + 1] & 0xFF) << 8));
            int adjusted = Math.round((float) sample * vol);
            if (adjusted > 32767) {
                adjusted = 32767;
            } else if (adjusted < -32768) {
                adjusted = -32768;
            }
            buf[i] = (byte) (adjusted & 0xFF);
            buf[i + 1] = (byte) ((adjusted >> 8) & 0xFF);
        }
    }

    public long getLastCalculatedDriftMs() {
        return this.lastCalculatedDriftMs;
    }

    public double getPlaybackRate() {
        return 1.0;
    }

    public void applyLiveVolume() {
        VolumeAudioDevice dev = this.currentAudioDevice;
        if (dev != null) {
            dev.setVolume(this.getEffectiveVolume());
        }
    }

    public long getLastSyncTimestamp() {
        return this.lastSyncTimestamp;
    }

    public String getSyncStatusText() {
        return this.lastSyncStatusText;
    }

    public int getSyncStatusColor() {
        return this.lastSyncStatusColor;
    }

    public String getStreamSourceInfo() {
        TrackState st = com.example.yandexmusichud.hud.PlayerBadgeManager.INSTANCE.getSyncedTrack();
        if (st != null && st.directUrl() != null && !st.directUrl().isEmpty()) {
            return "Прямой поток CDN (Zero-Token)";
        }
        LocalMusicTrack cur = this.getCurrentTrack();
        if (cur != null && cur.getPath() != null) {
            String p = cur.getPath().toString();
            if (p.contains("cache")) {
                return "Сетевой кэш (Host-Shared)";
            }
            return "Локальная музыка (" + cur.getFormat() + ")";
        }
        return "В ожидании";
    }

    public synchronized void init() {
        if (this.initialized) {
            return;
        }
        this.initialized = true;
        this.volume = Math.max(0.0f, Math.min(1.0f, HudConfig.INSTANCE.localMusicVolume));
        this.shuffle = HudConfig.INSTANCE.localMusicShuffle;
        this.repeat = HudConfig.INSTANCE.localMusicRepeat;
        this.reloadPlaylist();
    }

    public synchronized void reloadPlaylist() {
        LocalMusicTrack current = this.getCurrentTrack();
        List<LocalMusicTrack> scanned = LocalMusicScanner.INSTANCE.scanTracks();
        this.playlist.clear();
        this.playlist.addAll(scanned);
        if (current != null) {
            int foundIdx = -1;
            for (int i = 0; i < this.playlist.size(); i++) {
                if (this.playlist.get(i).getPath().equals(current.getPath())) {
                    foundIdx = i;
                    break;
                }
            }
            this.currentIndex = foundIdx;
        } else if (this.currentIndex >= this.playlist.size()) {
            this.currentIndex = this.playlist.isEmpty() ? -1 : 0;
        }
    }

    public synchronized List<LocalMusicTrack> getPlaylist() {
        return Collections.unmodifiableList(new ArrayList<>(this.playlist));
    }

    public synchronized LocalMusicTrack getCurrentTrack() {
        if (this.currentIndex >= 0 && this.currentIndex < this.playlist.size()) {
            return this.playlist.get(this.currentIndex);
        }
        return null;
    }

    public synchronized int getCurrentIndex() {
        return this.currentIndex;
    }

    public boolean isPlaying() {
        return this.isPlaying;
    }

    public boolean isPaused() {
        return this.isPaused;
    }

    public float getVolume() {
        return this.volume;
    }

    public float getEffectiveVolume() {
        float vcMult = com.example.yandexmusichud.compat.VoiceChatCompat.getCategoryVolumeMultiplier();
        float proxMult = com.example.yandexmusichud.hud.PlayerBadgeManager.INSTANCE.getProximityVolumeMultiplier();
        return Math.max(0.0f, Math.min(1.0f, this.volume * vcMult * proxMult * SmartDuckingManager.INSTANCE.getCurrentDuckingFactor()));
    }

    public void setVolume(float vol) {
        this.volume = Math.max(0.0f, Math.min(1.0f, vol));
        VolumeAudioDevice dev = this.currentAudioDevice;
        if (dev != null) {
            dev.setVolume(this.getEffectiveVolume());
        }
        HudConfig.INSTANCE.localMusicVolume = this.volume;
        HudConfig.save();
    }

    public boolean isShuffle() {
        return this.shuffle;
    }

    public void setShuffle(boolean shuf) {
        this.shuffle = shuf;
        HudConfig.INSTANCE.localMusicShuffle = shuf;
        HudConfig.save();
    }

    public boolean isRepeat() {
        return this.repeat;
    }

    public void setRepeat(boolean rep) {
        this.repeat = rep;
        HudConfig.INSTANCE.localMusicRepeat = rep;
        HudConfig.save();
    }

    private int ensureTrackIndex(LocalMusicTrack track) {
        int idx = -1;
        for (int i = 0; i < this.playlist.size(); i++) {
            if (this.playlist.get(i).getPath().equals(track.getPath())) {
                idx = i;
                break;
            }
        }
        if (idx == -1) {
            this.playlist.add(track);
            idx = this.playlist.size() - 1;
        }
        return idx;
    }

    public synchronized void playTrack(LocalMusicTrack track) {
        if (track == null) {
            return;
        }
        this.playIndex(this.ensureTrackIndex(track));
    }

    public synchronized void playTrack(LocalMusicTrack track, long startOffsetMs) {
        this.playTrack(track, startOffsetMs, false);
    }

    public synchronized void playTrack(LocalMusicTrack track, long startOffsetMs, boolean startPaused) {
        if (track == null) {
            return;
        }
        this.currentIndex = this.ensureTrackIndex(track);
        this.startPlayback(track, startOffsetMs, startPaused, !startPaused);
    }

    public synchronized void syncToTrack(TrackState state) {
        this.syncToTrack(state, false);
    }

    public synchronized void syncToTrack(TrackState state, boolean forceImmediate) {
        if (state == null || !state.isActive()) {
            if (this.isPlaying) {
                this.stop();
            }
            this.lastSyncStatusText = "ОСТАНОВЛЕНО";
            this.lastSyncStatusColor = 0xFF888888;
            return;
        }
        String targetTitle = state.title().trim();
        String targetArtist = state.artist().trim();
        boolean shouldPlay = state.isPlaying();
        long now = System.currentTimeMillis();
        this.lastSyncTimestamp = now;

        long targetPos = com.example.yandexmusichud.hud.PlayerBadgeManager.INSTANCE.computeSyncedTargetPosMs(state);

        LocalMusicTrack cur = this.getCurrentTrack();
        boolean sameTrack = cur != null && this.matchesTrack(cur, targetTitle, targetArtist);

        if (sameTrack) {
            if (shouldPlay && this.isPaused) {
                this.resume();
            } else if (!shouldPlay && this.isPlaying && !this.isPaused) {
                this.pause();
            }
            long curPos = this.getPositionMs();
            long drift = curPos - targetPos;
            this.lastCalculatedDriftMs = drift;

            long absDrift = Math.abs(drift);
            if (!shouldPlay) {
                this.sustainedDriftSign = 0;
                this.sustainedDriftStartMs = 0L;
                if (forceImmediate && absDrift > MANUAL_RESYNC_THRESHOLD_MS) {
                    this.seekTo(targetPos, false);
                }
                this.lastSyncStatusText = "ПАУЗА (±" + absDrift + " мс)";
                this.lastSyncStatusColor = 0xFFAAAAAA;
            } else {
                if (absDrift > SYNC_DEADBAND_MS) {
                    int sign = drift > 0L ? 1 : -1;
                    if (this.sustainedDriftSign != sign || this.sustainedDriftStartMs <= 0L) {
                        this.sustainedDriftSign = sign;
                        this.sustainedDriftStartMs = now;
                    }
                } else {
                    this.sustainedDriftSign = 0;
                    this.sustainedDriftStartMs = 0L;
                }

                if (shouldSeekForDrift(drift, forceImmediate, now, this.lastSeekOrStartWallMs, this.sustainedDriftStartMs)) {
                    this.sustainedDriftSign = 0;
                    this.sustainedDriftStartMs = 0L;
                    this.lastSyncStatusText = "ПЕРЕМОТКА (" + (drift > 0L ? "+" : "") + drift + " мс)";
                    this.lastSyncStatusColor = 0xFFFFAA00;
                    this.seekTo(targetPos, true);
                } else if (absDrift <= 60L) {
                    this.lastSyncStatusText = "ИДЕАЛЬНО (±" + absDrift + " мс)";
                    this.lastSyncStatusColor = 0xFF00F5D4;
                } else if (absDrift <= SYNC_DEADBAND_MS) {
                    this.lastSyncStatusText = "СИНХРОНИЗИРОВАНО (" + (drift > 0L ? "+" : "") + drift + " мс)";
                    this.lastSyncStatusColor = 0xFF38BDF8;
                } else {
                    this.lastSyncStatusText = "ОЖИДАНИЕ ВЫРАВН. (" + (drift > 0L ? "+" : "") + drift + " мс)";
                    this.lastSyncStatusColor = 0xFFFFAA00;
                }
            }
            return;
        }

        this.sustainedDriftSign = 0;
        this.sustainedDriftStartMs = 0L;
        LocalMusicTrack found = this.findMatchingTrack(targetTitle, targetArtist);
        if (found != null) {
            this.lastSyncedMissingKey = "";
            this.playTrack(found, targetPos, !shouldPlay);
            this.lastSyncStatusText = "ТРЕК ЗАГРУЖЕН";
            this.lastSyncStatusColor = 0xFF00F5D4;
        } else {
            String key = (targetArtist + " - " + targetTitle).toLowerCase(Locale.ROOT);
            if (!key.equals(this.lastSyncedMissingKey)) {
                this.lastSyncedMissingKey = key;
                this.lastSyncStatusText = "ПОИСК ПОТОКА...";
                this.lastSyncStatusColor = 0xFFFFAA00;
                SafeModeStreamer.INSTANCE.handleMissingSyncedTrack(state);
            }
        }
    }

    private boolean matchesTrack(LocalMusicTrack track, String title, String artist) {
        if (track == null || title == null || title.isBlank()) {
            return false;
        }
        String t = track.getTitle().trim();
        String a = track.getArtist().trim();
        String safeArtist = artist != null ? artist.trim() : "";
        boolean trackArtistUnspecified = a.isEmpty() || "\u041c\u043e\u044f \u043c\u0443\u0437\u044b\u043a\u0430".equalsIgnoreCase(a);
        if (t.equalsIgnoreCase(title.trim()) && (safeArtist.isEmpty() || trackArtistUnspecified || a.equalsIgnoreCase(safeArtist))) {
            return true;
        }
        String fn = track.getPath().getFileName().toString();
        int dot = fn.lastIndexOf('.');
        if (dot > 0) {
            fn = fn.substring(0, dot);
        }
        String normFn = fn.trim().toLowerCase(Locale.ROOT);
        String normT = title.trim().toLowerCase(Locale.ROOT);
        String normA = safeArtist.toLowerCase(Locale.ROOT);
        if (!normA.isEmpty() && (normFn.equals(normA + " - " + normT) || normFn.equals(normT + " - " + normA) || normFn.equals(normA + "-" + normT))) {
            return true;
        }
        if ((normA.isEmpty() || trackArtistUnspecified) && normFn.equals(normT)) {
            return true;
        }
        return false;
    }

    private LocalMusicTrack findMatchingTrack(String title, String artist) {
        for (LocalMusicTrack t : this.playlist) {
            if (this.matchesTrack(t, title, artist)) {
                return t;
            }
        }
        long now = System.currentTimeMillis();
        if (now - this.lastMissingScanTime < 5000L) {
            return null;
        }
        this.lastMissingScanTime = now;
        List<LocalMusicTrack> scanned = LocalMusicScanner.INSTANCE.scanTracks();
        for (LocalMusicTrack t : scanned) {
            if (!this.playlist.contains(t)) {
                this.playlist.add(t);
            }
        }
        for (LocalMusicTrack t : this.playlist) {
            if (this.matchesTrack(t, title, artist)) {
                return t;
            }
        }
        return null;
    }

    public synchronized void playIndex(int index) {
        if (this.playlist.isEmpty()) {
            return;
        }
        if (index < 0 || index >= this.playlist.size()) {
            index = 0;
        }
        this.currentIndex = index;
        LocalMusicTrack track = this.playlist.get(index);
        this.startPlayback(track, 0L);
    }

    public synchronized void togglePlayPause() {
        if (this.isPlaying) {
            if (this.isPaused) {
                this.resume();
            } else {
                this.pause();
            }
        } else if (!this.playlist.isEmpty()) {
            this.playIndex(this.currentIndex >= 0 ? this.currentIndex : 0);
        }
    }

    public synchronized void pause() {
        if (this.isPlaying && !this.isPaused) {
            if (this.currentAudioDevice != null) {
                this.currentAudioDevice.pauseLine();
            }
            if (this.currentLine != null) {
                try {
                    this.currentLine.stop();
                } catch (Exception ignored) {}
            }
            this.pausedPositionMs = this.getPositionMs();
            this.isPaused = true;
        }
    }

    public synchronized void resume() {
        if (this.isPlaying && this.isPaused) {
            if (this.currentAudioDevice != null) {
                this.currentAudioDevice.resumeLine();
            }
            if (this.currentLine != null) {
                try {
                    this.currentLine.start();
                } catch (Exception ignored) {}
            }
            this.isPaused = false;
        }
    }

    public synchronized void stop() {
        this.playbackSessionId++;
        this.stopCurrentThread();
        this.isPlaying = false;
        this.isPaused = false;
        this.currentPositionOffsetMs = 0L;
        this.pausedPositionMs = 0L;
        this.lastReportedTrack = null;
        this.lastSeekOrStartWallMs = 0L;
        this.sustainedDriftStartMs = 0L;
        this.sustainedDriftSign = 0;
        this.lastCalculatedDriftMs = 0L;
        this.lastSyncTimestamp = 0L;
        this.lastSyncedMissingKey = "";
        this.consecutivePlaybackErrors = 0;
    }

    public synchronized void next() {
        if (this.playlist.isEmpty()) {
            return;
        }
        if (this.shuffle && this.playlist.size() > 1) {
            int nextIdx = this.random.nextInt(this.playlist.size());
            if (nextIdx == this.currentIndex) {
                nextIdx = (nextIdx + 1) % this.playlist.size();
            }
            this.playIndex(nextIdx);
        } else {
            int nextIdx = (this.currentIndex + 1) % this.playlist.size();
            this.playIndex(nextIdx);
        }
    }

    public synchronized void previous() {
        if (this.playlist.isEmpty()) {
            return;
        }
        if (this.getPositionMs() > 3000L) {
            this.seekTo(0L);
        } else {
            int prevIdx = (this.currentIndex - 1 + this.playlist.size()) % this.playlist.size();
            this.playIndex(prevIdx);
        }
    }

    public synchronized void seekTo(long targetMs) {
        this.seekTo(targetMs, false);
    }

    public synchronized void seekTo(long targetMs, boolean compensateLatency) {
        LocalMusicTrack track = this.getCurrentTrack();
        if (track == null) {
            return;
        }
        boolean wasPaused = this.isPaused;
        long dur = track.getDurationMs();
        if (dur > 0L) {
            targetMs = Math.max(0L, Math.min(dur - 200L, targetMs));
        } else {
            targetMs = Math.max(0L, targetMs);
        }
        this.startPlayback(track, targetMs, wasPaused, compensateLatency && !wasPaused);
    }

    public long getPositionMs() {
        if (this.isPaused) {
            return this.pausedPositionMs;
        }
        VolumeAudioDevice dev = this.currentAudioDevice;
        if (dev != null) {
            return dev.getAcousticPositionMs(this.currentPositionOffsetMs);
        }
        SourceDataLine line = this.currentLine;
        if (line != null) {
            long hwFrames = 0L;
            try {
                hwFrames = Math.max(0L, line.getLongFramePosition());
            } catch (Throwable ignored) {
            }
            int sr = Math.max(1, this.activeStreamSampleRate);
            return this.currentPositionOffsetMs + Math.round((double) hwFrames * 1000.0 / (double) sr);
        }
        return this.currentPositionOffsetMs;
    }

    public long getDurationMs() {
        LocalMusicTrack track = this.getCurrentTrack();
        return track != null ? track.getDurationMs() : 0L;
    }

    private synchronized void stopCurrentThread() {
        this.shouldStop = true;
        Thread targetThread = this.playbackThread;
        if (targetThread != null) {
            boolean isSelf = Thread.currentThread() == targetThread;
            if (!isSelf) {
                targetThread.interrupt();
            }
            if (this.currentAudioDevice != null) {
                try {
                    this.currentAudioDevice.close();
                } catch (Exception ignored) {}
            }
            if (this.currentBitstream != null) {
                try {
                    this.currentBitstream.close();
                } catch (Exception ignored) {}
            }
            if (this.currentLine != null) {
                try {
                    this.currentLine.stop();
                    this.currentLine.close();
                } catch (Exception ignored) {}
            }
            if (!isSelf) {
                try {
                    targetThread.join(250);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
            this.playbackThread = null;
        }
        this.currentBitstream = null;
        this.currentAudioDevice = null;
        this.currentLine = null;
    }

    private synchronized void startPlayback(LocalMusicTrack track, long startOffsetMs) {
        this.startPlayback(track, startOffsetMs, false, false);
    }

    private synchronized void startPlayback(LocalMusicTrack track, long startOffsetMs, boolean startPaused) {
        this.startPlayback(track, startOffsetMs, startPaused, false);
    }

    private synchronized void startPlayback(LocalMusicTrack track, long startOffsetMs, boolean startPaused, boolean compensateLatency) {
        long requestWallMs = System.currentTimeMillis();
        long sessionId = ++this.playbackSessionId;
        this.stopCurrentThread();
        this.lastSeekOrStartWallMs = requestWallMs;
        this.isPlaying = true;
        this.isPaused = startPaused;
        this.shouldStop = false;
        this.currentPositionOffsetMs = startOffsetMs;
        this.pausedPositionMs = startOffsetMs;

        Thread t = new Thread(() -> this.runPlaybackLoop(track, startOffsetMs, sessionId, requestWallMs, compensateLatency), "MusicSubtitles-LocalPlayer");
        t.setDaemon(true);
        this.playbackThread = t;
        t.start();
    }

    private void runPlaybackLoop(LocalMusicTrack track, long startOffsetMs, long sessionId, long requestWallMs, boolean compensateLatency) {
        String fmt = track.getFormat();
        boolean hadError = false;
        long startNs = System.nanoTime();
        try {
            if ("MP3".equalsIgnoreCase(fmt)) {
                this.playMp3Stream(track, startOffsetMs, sessionId, requestWallMs, compensateLatency);
            } else if ("WAV".equalsIgnoreCase(fmt)) {
                this.playWavStream(track, startOffsetMs, sessionId, requestWallMs, compensateLatency);
            } else if ("OGG".equalsIgnoreCase(fmt)) {
                this.playOggStream(track, startOffsetMs, sessionId, requestWallMs, compensateLatency);
            }
        } catch (Exception e) {
            hadError = true;
        }

        if (sessionId == this.playbackSessionId && this.isPlaying && !this.shouldStop && !Thread.currentThread().isInterrupted()) {
            long elapsedNs = System.nanoTime() - startNs;
            boolean rapidExit = hadError ? (elapsedNs < 1_000_000_000L) : (startOffsetMs <= 0L && elapsedNs < 300_000_000L);
            if (rapidExit) {
                ++this.consecutivePlaybackErrors;
                if (this.consecutivePlaybackErrors >= 2 || (hadError && this.repeat)) {
                    CompletableFuture.runAsync(() -> {
                        if (sessionId == this.playbackSessionId) {
                            this.stop();
                        }
                    });
                    return;
                }
            } else {
                this.consecutivePlaybackErrors = 0;
            }
            CompletableFuture.runAsync(() -> {
                if (sessionId == this.playbackSessionId && this.isPlaying && !this.shouldStop) {
                    this.onTrackEnded();
                }
            });
        }
    }

    private void playMp3Stream(LocalMusicTrack track, long startOffsetMs, long sessionId, long requestWallMs, boolean compensateLatency) throws Exception {
        Bitstream bitstream = null;
        VolumeAudioDevice device = null;
        try (InputStream is = new BufferedInputStream(Files.newInputStream(track.getPath()), 65536)) {
            bitstream = new Bitstream(is);
            Decoder decoder = new Decoder();
            device = new VolumeAudioDevice();
            device.setVolume(this.getEffectiveVolume());
            device.open(decoder);
            this.currentBitstream = bitstream;
            this.currentAudioDevice = device;
            if (this.isPaused) {
                device.pauseLine();
            }

            if (startOffsetMs > 0L || (compensateLatency && !this.isPaused)) {
                double skippedMs = 0.0;
                while (sessionId == this.playbackSessionId && !this.shouldStop) {
                    long latencyBoost = (compensateLatency && !this.isPaused)
                            ? Math.min(2000L, Math.max(0L, System.currentTimeMillis() - requestWallMs))
                            : 0L;
                    long liveTargetMs = startOffsetMs + latencyBoost;
                    if (skippedMs >= (double)liveTargetMs) {
                        break;
                    }
                    Header h = bitstream.readFrame();
                    if (h == null) {
                        return;
                    }
                    float frameMs = h.ms_per_frame();
                    skippedMs += frameMs > 0.0f ? (double)frameMs : 26.12245;
                    bitstream.closeFrame();
                }
                this.currentPositionOffsetMs = Math.round(skippedMs);
            }

            while (sessionId == this.playbackSessionId && this.isPlaying && !this.shouldStop && !Thread.currentThread().isInterrupted()) {
                if (this.isPaused) {
                    try {
                        Thread.sleep(25);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    continue;
                }
                Header h = bitstream.readFrame();
                if (h == null) {
                    break;
                }
                SampleBuffer output = (SampleBuffer)decoder.decodeFrame(h, bitstream);
                if (output != null && sessionId == this.playbackSessionId && !this.shouldStop) {
                    device.setVolume(this.getEffectiveVolume());
                    device.write(output.getBuffer(), 0, output.getBufferLength());
                }
                bitstream.closeFrame();
            }
            if (sessionId == this.playbackSessionId && this.isPlaying && !this.shouldStop) {
                device.flush();
            }
        } finally {
            if (device != null) {
                try {
                    device.close();
                } catch (Exception ignored) {}
            }
            if (bitstream != null) {
                try {
                    bitstream.close();
                } catch (Exception ignored) {}
            }
            if (sessionId == this.playbackSessionId) {
                this.currentBitstream = null;
                this.currentAudioDevice = null;
            }
        }
    }

    private void playWavStream(LocalMusicTrack track, long startOffsetMs, long sessionId, long requestWallMs, boolean compensateLatency) throws Exception {
        SourceDataLine line = null;
        try (InputStream rawIn = new BufferedInputStream(Files.newInputStream(track.getPath()), 65536);
             AudioInputStream rawAis = AudioSystem.getAudioInputStream(rawIn)) {
            AudioFormat baseFmt = rawAis.getFormat();
            AudioFormat pcmFmt = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    baseFmt.getSampleRate(),
                    16,
                    baseFmt.getChannels(),
                    baseFmt.getChannels() * 2,
                    baseFmt.getSampleRate(),
                    false
            );
            try (AudioInputStream pcmAis = AudioSystem.getAudioInputStream(pcmFmt, rawAis)) {
                int frameSize = Math.max(1, pcmFmt.getFrameSize());
                int sr = Math.max(8000, Math.round(pcmFmt.getSampleRate()));
                this.activeStreamSampleRate = sr;
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, pcmFmt);
                line = (SourceDataLine)AudioSystem.getLine(info);
                int targetFrames = Math.max(512, Math.round(pcmFmt.getFrameRate() * 0.09f));
                int bufBytes = Math.max(8192, targetFrames * frameSize);
                line.open(pcmFmt, bufBytes);
                this.currentLine = line;
                if (!this.isPaused) {
                    line.start();
                }

                long effectiveStartMs = startOffsetMs + (compensateLatency && !this.isPaused
                        ? Math.min(2000L, Math.max(0L, System.currentTimeMillis() - requestWallMs))
                        : 0L);
                double bytesPerMs = (pcmFmt.getFrameRate() * (double)frameSize) / 1000.0;
                if (effectiveStartMs > 0L) {
                    long framesToSkip = (long)((effectiveStartMs / 1000.0) * pcmFmt.getFrameRate());
                    long bytesRemaining = framesToSkip * (long)frameSize;
                    long totalSkipped = 0L;
                    byte[] skipBuf = new byte[frameSize * 2048];
                    while (bytesRemaining > 0L && sessionId == this.playbackSessionId && !this.shouldStop) {
                        int toRead = (int)Math.min((long)skipBuf.length, bytesRemaining);
                        toRead = (toRead / frameSize) * frameSize;
                        if (toRead <= 0) {
                            break;
                        }
                        int r = pcmAis.read(skipBuf, 0, toRead);
                        if (r <= 0) {
                            break;
                        }
                        totalSkipped += r;
                        bytesRemaining -= r;
                    }
                    if (bytesPerMs > 0.0) {
                        this.currentPositionOffsetMs = Math.round((double)totalSkipped / bytesPerMs);
                    }
                }

                int readBufBytes = Math.max(frameSize * 256, (4096 / frameSize) * frameSize);
                byte[] buffer = new byte[readBufBytes];
                int read;
                while (sessionId == this.playbackSessionId && this.isPlaying && !this.shouldStop && !Thread.currentThread().isInterrupted()) {
                    if (this.isPaused) {
                        try {
                            Thread.sleep(25);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                        continue;
                    }
                    read = pcmAis.read(buffer, 0, buffer.length);
                    if (read == -1) {
                        break;
                    }
                    int validBytes = (read / frameSize) * frameSize;
                    if (validBytes > 0) {
                        float effVol = this.getEffectiveVolume();
                        if (effVol > 0.01f && HudConfig.INSTANCE != null && HudConfig.INSTANCE.subtitlesEnabled && HudConfig.INSTANCE.subtitlesDropReactionEnabled) {
                            AudioDropDetector.INSTANCE.feedPcmLe16Bytes(buffer, validBytes, sr, pcmFmt.getChannels());
                        }
                        applySoftwareVolumeLe16(buffer, validBytes, effVol);
                        line.write(buffer, 0, validBytes);
                    }
                }
                if (sessionId == this.playbackSessionId && this.isPlaying && !this.shouldStop) {
                    line.drain();
                }
            }
        } finally {
            if (line != null) {
                try {
                    line.close();
                } catch (Exception ignored) {}
            }
            if (sessionId == this.playbackSessionId) {
                this.currentLine = null;
            }
        }
    }

    private void playOggStream(LocalMusicTrack track, long startOffsetMs, long sessionId, long requestWallMs, boolean compensateLatency) throws Exception {
        ByteBuffer nativeOggData = null;
        long dec = 0L;
        SourceDataLine line = null;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            try (SeekableByteChannel ch = Files.newByteChannel(track.getPath(), StandardOpenOption.READ)) {
                long fileSize = ch.size();
                if (fileSize <= 0L || fileSize > Integer.MAX_VALUE) {
                    return;
                }
                nativeOggData = MemoryUtil.memAlloc((int)fileSize);
                while (nativeOggData.hasRemaining()) {
                    if (ch.read(nativeOggData) <= 0) {
                        break;
                    }
                }
                nativeOggData.flip();
            }
            if (!nativeOggData.hasRemaining()) {
                return;
            }
            IntBuffer err = stack.mallocInt(1);
            dec = STBVorbis.stb_vorbis_open_memory(nativeOggData, err, null);
            if (dec == 0L) {
                return;
            }
            STBVorbisInfo info = STBVorbisInfo.malloc(stack);
            STBVorbis.nstb_vorbis_get_info(dec, info.address());
            int channels = Math.max(1, info.channels());
            int sampleRate = Math.max(8000, info.sample_rate());
            this.activeStreamSampleRate = sampleRate;

            AudioFormat pcmFmt = new AudioFormat((float)sampleRate, 16, channels, true, false);
            DataLine.Info lineInfo = new DataLine.Info(SourceDataLine.class, pcmFmt);
            line = (SourceDataLine)AudioSystem.getLine(lineInfo);
            int targetFrames = Math.max(512, Math.round((float)sampleRate * 0.09f));
            int bufBytes = Math.max(8192, targetFrames * channels * 2);
            line.open(pcmFmt, bufBytes);
            this.currentLine = line;
            if (!this.isPaused) {
                line.start();
            }

            long effectiveStartMs = startOffsetMs + (compensateLatency && !this.isPaused
                    ? Math.min(2000L, Math.max(0L, System.currentTimeMillis() - requestWallMs))
                    : 0L);
            if (effectiveStartMs > 0L) {
                int targetSample = (int)((effectiveStartMs / 1000.0) * sampleRate);
                if (STBVorbis.stb_vorbis_seek_frame(dec, targetSample)) {
                    this.currentPositionOffsetMs = Math.round((double)targetSample * 1000.0 / (double)sampleRate);
                } else {
                    short[] skipScratch = new short[2048 * channels];
                    long skippedSamples = 0L;
                    while (skippedSamples < (long)targetSample && sessionId == this.playbackSessionId && !this.shouldStop) {
                        int got = STBVorbis.stb_vorbis_get_samples_short_interleaved(dec, channels, skipScratch);
                        if (got <= 0) {
                            break;
                        }
                        skippedSamples += got;
                    }
                    this.currentPositionOffsetMs = Math.round((double)skippedSamples * 1000.0 / (double)sampleRate);
                }
            }

            short[] pcmBuffer = new short[2048 * channels];
            byte[] byteBuffer = new byte[pcmBuffer.length * 2];

            while (sessionId == this.playbackSessionId && this.isPlaying && !this.shouldStop && !Thread.currentThread().isInterrupted()) {
                if (this.isPaused) {
                    try {
                        Thread.sleep(25);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    continue;
                }
                int samples = STBVorbis.stb_vorbis_get_samples_short_interleaved(dec, channels, pcmBuffer);
                if (samples <= 0) {
                    break;
                }
                int totalShorts = samples * channels;
                float effVol = this.getEffectiveVolume();
                if (effVol > 0.01f && HudConfig.INSTANCE != null && HudConfig.INSTANCE.subtitlesEnabled && HudConfig.INSTANCE.subtitlesDropReactionEnabled) {
                    AudioDropDetector.INSTANCE.feedPcm16(pcmBuffer, 0, totalShorts, sampleRate, channels);
                }
                int outLen = VolumeAudioDevice.encodeShortsToLe16Pcm(pcmBuffer, 0, totalShorts, effVol, byteBuffer);
                if (outLen > 0) {
                    line.write(byteBuffer, 0, outLen);
                }
            }
            if (sessionId == this.playbackSessionId && this.isPlaying && !this.shouldStop) {
                line.drain();
            }
        } finally {
            if (dec != 0L) {
                try {
                    STBVorbis.stb_vorbis_close(dec);
                } catch (Exception ignored) {}
            }
            if (nativeOggData != null) {
                MemoryUtil.memFree(nativeOggData);
            }
            if (line != null) {
                try {
                    line.close();
                } catch (Exception ignored) {}
            }
            if (sessionId == this.playbackSessionId) {
                this.currentLine = null;
            }
        }
    }

    private synchronized void onTrackEnded() {
        if (this.repeat) {
            this.playIndex(this.currentIndex);
        } else if (this.shuffle && this.playlist.size() > 1) {
            int nextIdx = this.random.nextInt(this.playlist.size());
            if (nextIdx == this.currentIndex) {
                nextIdx = (nextIdx + 1) % this.playlist.size();
            }
            this.playIndex(nextIdx);
        } else if (this.currentIndex + 1 < this.playlist.size()) {
            this.playIndex(this.currentIndex + 1);
        } else {
            this.stop();
        }
    }

    public synchronized TrackState pollState(CoverTextureManager coverManager) {
        if ((this.isPlaying || this.isPaused) && this.getCurrentTrack() != null) {
            LocalMusicTrack tr = this.getCurrentTrack();
            if (tr != this.lastReportedTrack) {
                this.lastReportedTrack = tr;
                if (coverManager != null) {
                    if (tr.getCoverArt() != null && tr.getCoverArt().length > 0) {
                        try {
                            coverManager.updateCover(Base64.getEncoder().encodeToString(tr.getCoverArt()));
                        } catch (Exception ignored) {
                            coverManager.resetToDefault();
                        }
                    } else if (!com.example.yandexmusichud.hud.PlayerBadgeManager.INSTANCE.hasSyncedTrack()) {
                        coverManager.resetToDefault();
                    }
                }
            }
            long pos = this.getPositionMs();
            long dur = this.getDurationMs();
            String status = (this.isPlaying && !this.isPaused) ? "playing" : "paused";
            return new TrackState(true, tr.getTitle(), tr.getArtist(), tr.getAlbum(), status, pos, dur, null, System.currentTimeMillis(), "local", "Моя музыка", "");
        }
        return null;
    }
}
