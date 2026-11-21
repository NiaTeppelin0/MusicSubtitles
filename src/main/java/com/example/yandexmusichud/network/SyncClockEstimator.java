package com.example.yandexmusichud.network;

public class SyncClockEstimator {
    private static final int WINDOW_SIZE = 8;
    private static final long MAX_SAMPLE_AGE_MS = 60000L;
    private static final long MAX_ACCEPTED_RTT_MS = 4000L;

    private static final class Sample {
        long rttMs;
        long offsetMs;
        long recordedAtMs;
    }

    private final Sample[] ring = new Sample[WINDOW_SIZE];
    private int head = 0;
    private int count = 0;
    private long clockOffsetMs = 0L;
    private long bestRttMs = 0L;
    private long jitterMs = 0L;
    private boolean locked = false;
    private long lastSampleAtMs = 0L;

    public SyncClockEstimator() {
        for (int i = 0; i < WINDOW_SIZE; i++) {
            this.ring[i] = new Sample();
        }
    }

    public synchronized void reset() {
        this.head = 0;
        this.count = 0;
        this.clockOffsetMs = 0L;
        this.bestRttMs = 0L;
        this.jitterMs = 0L;
        this.locked = false;
        this.lastSampleAtMs = 0L;
    }

    public synchronized void recordSample(long t0ClientSendMs, long t1ServerRecvMs, long t2ServerSendMs, long t3ClientRecvMs) {
        if (t0ClientSendMs <= 0L || t1ServerRecvMs <= 0L || t2ServerSendMs <= 0L || t3ClientRecvMs < t0ClientSendMs) {
            return;
        }
        long serverProcMs = Math.max(0L, t2ServerSendMs - t1ServerRecvMs);
        long rttMs = Math.max(0L, (t3ClientRecvMs - t0ClientSendMs) - serverProcMs);
        if (rttMs > MAX_ACCEPTED_RTT_MS) {
            return;
        }
        long rawOffset = ((t1ServerRecvMs - t0ClientSendMs) + (t2ServerSendMs - t3ClientRecvMs)) / 2L;

        Sample slot = this.ring[this.head];
        slot.rttMs = rttMs;
        slot.offsetMs = rawOffset;
        slot.recordedAtMs = t3ClientRecvMs;
        this.head = (this.head + 1) % WINDOW_SIZE;
        if (this.count < WINDOW_SIZE) {
            this.count++;
        }
        this.lastSampleAtMs = t3ClientRecvMs;

        long minRtt = Long.MAX_VALUE;
        long anchorOffset = rawOffset;
        int validCount = 0;
        long sumRtt = 0L;
        for (int i = 0; i < this.count; i++) {
            Sample s = this.ring[i];
            if (t3ClientRecvMs - s.recordedAtMs <= MAX_SAMPLE_AGE_MS) {
                validCount++;
                sumRtt += s.rttMs;
                if (s.rttMs < minRtt) {
                    minRtt = s.rttMs;
                    anchorOffset = s.offsetMs;
                }
            }
        }
        if (validCount <= 0) {
            minRtt = rttMs;
            anchorOffset = rawOffset;
            validCount = 1;
            sumRtt = rttMs;
        }

        if (!this.locked || validCount <= 2 || Math.abs(anchorOffset - this.clockOffsetMs) > 250L) {
            this.clockOffsetMs = anchorOffset;
        } else {
            this.clockOffsetMs = Math.round((double) this.clockOffsetMs * 0.65 + (double) anchorOffset * 0.35);
        }
        this.bestRttMs = minRtt;

        double meanRtt = (double) sumRtt / (double) validCount;
        double absDevSum = 0.0;
        for (int i = 0; i < this.count; i++) {
            Sample s = this.ring[i];
            if (t3ClientRecvMs - s.recordedAtMs <= MAX_SAMPLE_AGE_MS) {
                absDevSum += Math.abs((double) s.rttMs - meanRtt);
            }
        }
        this.jitterMs = Math.round(absDevSum / (double) validCount);
        this.locked = true;
    }

    public synchronized long toServerTimeMs(long localTimeMs) {
        return localTimeMs + this.clockOffsetMs;
    }

    public synchronized long toLocalTimeMs(long serverTimeMs) {
        return serverTimeMs - this.clockOffsetMs;
    }

    public synchronized long computeTargetTrackPosMs(
            long anchorPosMs,
            long anchorServerMs,
            boolean playing,
            float playbackSpeed,
            long durationMs,
            long nowLocalMs
    ) {
        long clampedAnchor = Math.max(0L, anchorPosMs);
        if (!playing || anchorServerMs <= 0L) {
            return durationMs > 0L ? Math.min(durationMs, clampedAnchor) : clampedAnchor;
        }
        long nowServerMs = this.toServerTimeMs(nowLocalMs);
        long elapsedMs = Math.max(0L, nowServerMs - anchorServerMs);
        float speed = (Float.isFinite(playbackSpeed) && playbackSpeed >= 0.05f && playbackSpeed <= 4.0f) ? playbackSpeed : 1.0f;
        long target = clampedAnchor + Math.round((double) elapsedMs * (double) speed);
        return durationMs > 0L ? Math.max(0L, Math.min(durationMs, target)) : Math.max(0L, target);
    }

    public synchronized long getClockOffsetMs() {
        return this.clockOffsetMs;
    }

    public synchronized long getBestRttMs() {
        return this.bestRttMs;
    }

    public synchronized long getJitterMs() {
        return this.jitterMs;
    }

    public synchronized boolean isLocked() {
        if (!this.locked) {
            return false;
        }
        return (System.currentTimeMillis() - this.lastSampleAtMs) <= MAX_SAMPLE_AGE_MS;
    }

    public synchronized int getSampleCount() {
        return this.count;
    }
}
