package com.example.yandexmusichud.audio;

import com.example.yandexmusichud.config.HudConfig;

public class AudioDropDetector {
    public static final AudioDropDetector INSTANCE = new AudioDropDetector();
    private static final int RING_CAPACITY = 200;

    private final float[] rmsHistory = new float[RING_CAPACITY];
    private final float[] bassHistory = new float[RING_CAPACITY];
    private final long[] timeHistory = new long[RING_CAPACITY];
    private int ringWriteIdx = 0;
    private int ringCount = 0;

    private float fastBass = 0.0f;
    private float fastRms = 0.0f;
    private float fastHigh = 0.0f;
    private float slowBass = 0.0f;
    private float slowRms = 0.0f;
    private float trackPeakBass = 0.0f;
    private float prevBassRms = 0.0f;

    private volatile boolean dropActive = false;
    private volatile float dropIntensity = 0.0f;
    private volatile float impactFlash = 0.0f;
    private volatile float beatPulse = 0.0f;
    private volatile float liveBassLevel = 0.0f;

    private long dropHoldUntilMs = 0L;
    private long dropMaxUntilMs = 0L;
    private long cooldownUntilMs = 0L;
    private volatile long lastFrameMs = 0L;
    private volatile long lastDirectPcmMs = 0L;
    private volatile long testDropStartMs = 0L;
    private volatile long testDropUntilMs = 0L;

    private int dspSampleRate = 44100;
    private double alpha140 = 1.0 - Math.exp(-2.0 * Math.PI * 140.0 / 44100.0);
    private double alpha400 = 1.0 - Math.exp(-2.0 * Math.PI * 400.0 / 44100.0);
    private double lp140a = 0.0;
    private double lp140b = 0.0;
    private double lp400 = 0.0;
    private double sumSqTotal = 0.0;
    private double sumSqBass = 0.0;
    private double sumSqHigh = 0.0;
    private int winFrames = 0;

    private AudioDropDetector() {
    }

    public boolean isDropActive() {
        return this.getDropIntensity() > 0.05f;
    }

    public float getDropIntensity() {
        return this.getDropIntensityAt(System.currentTimeMillis());
    }

    public float getImpactFlash() {
        return this.getImpactFlashAt(System.currentTimeMillis());
    }

    public float getBeatPulse() {
        return this.getBeatPulseAt(System.currentTimeMillis());
    }

    public float getLiveBassLevel() {
        long now = System.currentTimeMillis();
        float real = this.applyStaleDecay(this.liveBassLevel, now);
        long until = this.testDropUntilMs;
        if (now < until) {
            return Math.max(real, 0.85f);
        }
        return real;
    }

    public float getDropIntensityAt(long nowMs) {
        float real = this.applyStaleDecay(this.dropIntensity, nowMs);
        long start = this.testDropStartMs;
        long until = this.testDropUntilMs;
        if (nowMs >= start && nowMs < until) {
            long rem = until - nowMs;
            float testEnv = rem < 380L ? (float)rem / 380.0f : 1.0f;
            return Math.max(real, Math.max(0.0f, Math.min(1.0f, testEnv)));
        }
        return real;
    }

    public float getImpactFlashAt(long nowMs) {
        float real = this.applyStaleDecay(this.impactFlash, nowMs);
        long start = this.testDropStartMs;
        long until = this.testDropUntilMs;
        if (nowMs >= start && nowMs < until) {
            long elapsed = nowMs - start;
            float testFlash = elapsed < 280L ? 1.0f - (float)elapsed / 280.0f : 0.0f;
            return Math.max(real, testFlash);
        }
        return real;
    }

    public float getBeatPulseAt(long nowMs) {
        float real = this.applyStaleDecay(this.beatPulse, nowMs);
        long start = this.testDropStartMs;
        long until = this.testDropUntilMs;
        if (nowMs >= start && nowMs < until) {
            long phase = (nowMs - start) % 480L;
            float pulse = phase < 180L ? (1.0f - (float)phase / 180.0f) : 0.0f;
            return Math.max(real, pulse);
        }
        return real;
    }

    private float applyStaleDecay(float value, long nowMs) {
        long last = this.lastFrameMs;
        if (last <= 0L || nowMs <= last) {
            return Math.max(0.0f, Math.min(1.0f, value));
        }
        long staleMs = nowMs - last;
        if (staleMs > 1200L) {
            float fade = 1.0f - Math.min(1.0f, (float)(staleMs - 1200L) / 400.0f);
            return Math.max(0.0f, Math.min(1.0f, value * fade));
        }
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    public void triggerTestDrop(long durationMs) {
        long now = System.currentTimeMillis();
        long clamped = Math.max(500L, Math.min(6000L, durationMs));
        this.testDropStartMs = now;
        this.testDropUntilMs = now + clamped;
    }

    public synchronized void reset() {
        this.resetAudioStateLocked();
        this.testDropStartMs = 0L;
        this.testDropUntilMs = 0L;
    }

    public synchronized void onTrackChanged(String trackKey) {
        this.resetAudioStateLocked();
    }

    private void resetAudioStateLocked() {
        this.ringWriteIdx = 0;
        this.ringCount = 0;
        this.fastBass = 0.0f;
        this.fastRms = 0.0f;
        this.fastHigh = 0.0f;
        this.slowBass = 0.0f;
        this.slowRms = 0.0f;
        this.trackPeakBass = 0.0f;
        this.prevBassRms = 0.0f;
        this.dropActive = false;
        this.dropIntensity = 0.0f;
        this.impactFlash = 0.0f;
        this.beatPulse = 0.0f;
        this.liveBassLevel = 0.0f;
        this.dropHoldUntilMs = 0L;
        this.dropMaxUntilMs = 0L;
        this.cooldownUntilMs = 0L;
        this.lastFrameMs = 0L;
        this.lp140a = 0.0;
        this.lp140b = 0.0;
        this.lp400 = 0.0;
        this.sumSqTotal = 0.0;
        this.sumSqBass = 0.0;
        this.sumSqHigh = 0.0;
        this.winFrames = 0;
    }

    public void feedLoopbackTelemetry(float rms, float bassRms, float highRms) {
        long now = System.currentTimeMillis();
        if (now - this.lastDirectPcmMs < 600L) {
            return;
        }
        this.processEnergyFrame(rms, bassRms, highRms, now);
    }

    public void feedPcm16(short[] samples, int offs, int len, int sampleRate, int channels) {
        long now = System.currentTimeMillis();
        this.lastDirectPcmMs = now;
        this.feedPcm16At(samples, offs, len, sampleRate, channels, now, false);
    }

    public void feedPcmLe16Bytes(byte[] le16Bytes, int lenBytes, int sampleRate, int channels) {
        if (le16Bytes == null || lenBytes <= 1) {
            return;
        }
        int safeLen = Math.min(lenBytes, le16Bytes.length);
        int shortCount = safeLen / 2;
        if (shortCount <= 0) {
            return;
        }
        short[] tmp = new short[shortCount];
        for (int i = 0; i < shortCount; i++) {
            int b0 = le16Bytes[i * 2] & 0xFF;
            int b1 = le16Bytes[i * 2 + 1];
            tmp[i] = (short)((b1 << 8) | b0);
        }
        this.feedPcm16(tmp, 0, shortCount, sampleRate, channels);
    }

    public void feedPcm16At(short[] samples, int offs, int len, int sampleRate, int channels, long baseTimeMs) {
        this.feedPcm16At(samples, offs, len, sampleRate, channels, baseTimeMs, true);
    }

    private synchronized void feedPcm16At(short[] samples, int offs, int len, int sampleRate, int channels, long baseTimeMs, boolean advanceClock) {
        if (samples == null || len <= 0 || offs < 0 || offs >= samples.length) {
            return;
        }
        int sr = Math.max(8000, Math.min(384000, sampleRate));
        int ch = Math.max(1, Math.min(16, channels));
        int available = Math.min(len, samples.length - offs);
        int frames = available / ch;
        if (frames <= 0) {
            return;
        }
        int windowIdx = 0;
        if (sr != this.dspSampleRate) {
            this.dspSampleRate = sr;
            this.alpha140 = 1.0 - Math.exp(-2.0 * Math.PI * 140.0 / (double)sr);
            this.alpha400 = 1.0 - Math.exp(-2.0 * Math.PI * 400.0 / (double)sr);
        }
        int targetWinFrames = Math.max(1, sr / 50);
        for (int f = 0; f < frames; f++) {
            double mono = 0.0;
            int base = offs + f * ch;
            for (int c = 0; c < ch; c++) {
                mono += (double)samples[base + c] / 32768.0;
            }
            mono /= (double)ch;

            this.lp140a += this.alpha140 * (mono - this.lp140a);
            this.lp140b += this.alpha140 * (this.lp140a - this.lp140b);
            double bass = this.lp140b;

            this.lp400 += this.alpha400 * (mono - this.lp400);
            double high = mono - this.lp400;

            this.sumSqTotal += mono * mono;
            this.sumSqBass += bass * bass;
            this.sumSqHigh += high * high;
            this.winFrames++;

            if (this.winFrames >= targetWinFrames) {
                float rms = (float)Math.sqrt(this.sumSqTotal / (double)this.winFrames);
                float bassRms = (float)Math.sqrt(this.sumSqBass / (double)this.winFrames);
                float highRms = (float)Math.sqrt(this.sumSqHigh / (double)this.winFrames);
                this.sumSqTotal = 0.0;
                this.sumSqBass = 0.0;
                this.sumSqHigh = 0.0;
                this.winFrames = 0;
                long ts = advanceClock ? (baseTimeMs + (long)windowIdx * 20L) : baseTimeMs;
                windowIdx++;
                this.processEnergyFrame(rms, bassRms, highRms, ts);
            }
        }
    }

    public synchronized void processEnergyFrame(float rms, float bassRms, float highRms, long nowMs) {
        if (Float.isNaN(rms) || Float.isInfinite(rms) || rms < 0.0f) rms = 0.0f;
        if (Float.isNaN(bassRms) || Float.isInfinite(bassRms) || bassRms < 0.0f) bassRms = 0.0f;
        if (Float.isNaN(highRms) || Float.isInfinite(highRms) || highRms < 0.0f) highRms = 0.0f;
        rms = Math.min(1.0f, rms);
        bassRms = Math.min(1.0f, bassRms);
        highRms = Math.min(1.0f, highRms);

        this.lastFrameMs = nowMs;

        if (this.ringCount == 0) {
            this.fastBass = bassRms;
            this.fastRms = rms;
            this.fastHigh = highRms;
            this.slowBass = bassRms;
            this.slowRms = rms;
        } else {
            this.fastBass += 0.42f * (bassRms - this.fastBass);
            this.fastRms += 0.42f * (rms - this.fastRms);
            this.fastHigh += 0.42f * (highRms - this.fastHigh);
            this.slowBass += 0.025f * (bassRms - this.slowBass);
            this.slowRms += 0.025f * (rms - this.slowRms);
        }

        this.trackPeakBass = Math.max(this.trackPeakBass * 0.9985f, this.fastBass);
        this.liveBassLevel = Math.max(0.0f, Math.min(1.0f, this.fastBass * 3.2f));

        float bassFlux = Math.max(0.0f, bassRms - this.prevBassRms);
        this.prevBassRms = bassRms;

        float preSumBass = 0.0f;
        float preSumRms = 0.0f;
        int preCount = 0;
        for (int i = 0; i < this.ringCount; i++) {
            int idx = (this.ringWriteIdx - 1 - i + RING_CAPACITY) % RING_CAPACITY;
            long age = nowMs - this.timeHistory[idx];
            if (age >= 300L && age <= 2400L) {
                preSumBass += this.bassHistory[idx];
                preSumRms += this.rmsHistory[idx];
                preCount++;
            } else if (age > 2400L) {
                break;
            }
        }
        float preWindowBass = preCount > 0 ? preSumBass / (float)preCount : this.slowBass;
        float preWindowRms = preCount > 0 ? preSumRms / (float)preCount : this.slowRms;

        float sens = HudConfig.INSTANCE != null ? HudConfig.INSTANCE.subtitlesDropSensitivity : 0.55f;
        if (Float.isNaN(sens) || Float.isInfinite(sens)) sens = 0.55f;
        sens = Math.max(0.10f, Math.min(1.0f, sens));

        float ratioThresh = 2.15f - sens * 0.85f;
        float absBassFloor = 0.016f + (1.0f - sens) * 0.036f;

        if (bassFlux > Math.max(0.010f, this.slowBass * 0.25f) && this.fastBass >= this.fastHigh * 0.40f) {
            this.beatPulse = Math.min(1.0f, Math.max(this.beatPulse, bassFlux * 8.0f));
        }

        boolean bassDominatesNoise = this.fastBass >= this.fastHigh * 0.42f;
        if (!this.dropActive && nowMs >= this.cooldownUntilMs && this.ringCount >= 18 && bassDominatesNoise) {
            boolean ruleA = this.fastBass >= absBassFloor
                && this.fastBass >= Math.max(0.010f, preWindowBass) * ratioThresh
                && this.fastRms >= Math.max(0.012f, preWindowRms) * (1.0f + (ratioThresh - 1.0f) * 0.48f)
                && bassFlux >= Math.max(0.006f, absBassFloor * 0.18f)
                && this.fastBass >= this.trackPeakBass * (0.60f - sens * 0.16f);

            boolean ruleB = preWindowRms < 0.022f
                && this.fastBass >= absBassFloor * 1.20f
                && this.fastRms >= 0.038f
                && this.fastBass >= this.fastHigh * 0.45f;

            if (ruleA || ruleB) {
                this.dropActive = true;
                this.dropHoldUntilMs = nowMs + 1400L;
                this.dropMaxUntilMs = nowMs + 6500L;
                this.impactFlash = 1.0f;
                this.dropIntensity = 1.0f;
                this.beatPulse = 1.0f;
            }
        } else if (this.dropActive) {
            boolean timedOut = nowMs >= this.dropMaxUntilMs;
            boolean fadedAfterHold = nowMs >= this.dropHoldUntilMs
                && (this.fastBass < this.slowBass * 0.80f || this.fastBass < absBassFloor * 0.72f);
            if (timedOut || fadedAfterHold) {
                this.dropActive = false;
                this.cooldownUntilMs = nowMs + 2200L;
            }
        }

        float target = this.dropActive ? 1.0f : 0.0f;
        if (target > this.dropIntensity) {
            this.dropIntensity = Math.min(1.0f, this.dropIntensity + 0.55f * (target - this.dropIntensity));
        } else {
            this.dropIntensity = Math.max(0.0f, this.dropIntensity + 0.09f * (target - this.dropIntensity));
        }
        this.impactFlash *= 0.90f;
        if (this.impactFlash < 0.01f) this.impactFlash = 0.0f;
        this.beatPulse *= 0.76f;
        if (this.beatPulse < 0.01f) this.beatPulse = 0.0f;

        this.rmsHistory[this.ringWriteIdx] = rms;
        this.bassHistory[this.ringWriteIdx] = bassRms;
        this.timeHistory[this.ringWriteIdx] = nowMs;
        this.ringWriteIdx = (this.ringWriteIdx + 1) % RING_CAPACITY;
        if (this.ringCount < RING_CAPACITY) {
            this.ringCount++;
        }
    }
}
