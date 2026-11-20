package com.example.yandexmusichud.lyrics;

import com.example.yandexmusichud.config.HudConfig;
import com.example.yandexmusichud.lyrics.LyricLine;
import net.minecraft.class_243;
import org.joml.Quaternionf;

public class SubtitleBubble {
    public final LyricLine line;
    public final long spawnSystemTimeMs;
    public float screenX;
    public float screenY;
    public class_243 worldPos;
    public Quaternionf worldRot;
    public boolean isSurfaceAttached = false;
    public boolean isFastPaced = false;
    public boolean isLiveCaption = false;
    public boolean followPlayer = false;
    public float followVerticalOffset = 0.0f;
    public float followYawOffsetDeg = 0.0f;
    public float followPitchOffsetDeg = 0.0f;
    public float followDistOffset = 0.0f;
    public boolean followAnglesInit = false;
    public float followSmoothedYawDeg = 0.0f;
    public float followSmoothedPitchDeg = 0.0f;
    public float followYawVel = 0.0f;
    public float followPitchVel = 0.0f;
    public float followCurrentVertOffset = 0.0f;
    public long liveDurationMs = 3500L;
    public float[] charGroundTargetY = null;
    public CharPhysics[] charPhysics = null;
    public long lastInteractionTimeMs = 0L;
    public boolean hasAdaptedToScreen = false;
    public long fadeOutStartSystemTimeMs = -1L;
    public long fadeOutDurationMs = 1600L;
    public final long spawnNanoTime;
    public long fadeOutStartNanoTime = -1L;
    public boolean centered2D = false;
    public boolean isKaraokeSlot = false;
    public boolean karaokeInitDone = false;
    public boolean promotedFromKaraokeNext = false;
    public long karaokeAnimStartNanoTime = 0L;
    public float karaokePromoteStartTopY = 0.0f;
    public float karaokePromoteStartScale = 0.80f;
    public float karaokePromoteStartAlpha = 0.72f;
    public float karaokeExitTravelY = 18.0f;
    public float karaokeFadeStartAlpha = 1.0f;

    public static class CharPhysics {
        public float extraX = 0.0f;
        public float extraY = 0.0f;
        public float velX = 0.0f;
        public float velY = 0.0f;
        public float rot = 0.0f;
        public float rotVel = 0.0f;
        public boolean touched = false;
        public boolean fellOff = false;
        public boolean isDragging = false;
    }

    public void startFadeOut(long nowMs) {
        if (this.fadeOutStartSystemTimeMs < 0L) {
            this.fadeOutStartSystemTimeMs = nowMs;
            this.fadeOutStartNanoTime = System.nanoTime();
            this.fadeOutDurationMs = 1600L;
        }
    }

    public void startFadeOutFast(long nowMs) {
        if (this.fadeOutStartSystemTimeMs < 0L) {
            this.fadeOutStartSystemTimeMs = nowMs;
            this.fadeOutStartNanoTime = System.nanoTime();
            this.fadeOutDurationMs = 750L;
        }
    }

    public void startFadeOutPause(long nowMs) {
        if (this.fadeOutStartSystemTimeMs < 0L || this.fadeOutDurationMs > 320L) {
            this.fadeOutStartSystemTimeMs = nowMs;
            this.fadeOutStartNanoTime = System.nanoTime();
            this.fadeOutDurationMs = 320L;
        }
    }

    public void startFadeOutKaraoke(long nowMs) {
        if (this.fadeOutStartSystemTimeMs < 0L) {
            this.fadeOutStartSystemTimeMs = nowMs;
            this.fadeOutStartNanoTime = System.nanoTime();
            this.fadeOutDurationMs = this.isFastPaced ? 180L : 300L;
        }
    }

    public void startFadeOutWord(long nowMs) {
        if (this.fadeOutStartSystemTimeMs < 0L || this.fadeOutDurationMs > 220L) {
            this.fadeOutStartSystemTimeMs = nowMs;
            this.fadeOutStartNanoTime = System.nanoTime();
            this.fadeOutDurationMs = 220L;
        }
    }

    public void startFadeOutExplosion(long nowMs) {
        if (this.fadeOutStartSystemTimeMs < 0L) {
            this.fadeOutStartSystemTimeMs = nowMs;
            this.fadeOutStartNanoTime = System.nanoTime();
            this.fadeOutDurationMs = this.isFastPaced ? 560L : 920L;
        }
    }

    public static float easeOutQuart(float t) {
        float clamped = Math.max(0.0f, Math.min(1.0f, t));
        float inv = 1.0f - clamped;
        return 1.0f - inv * inv * inv * inv;
    }

    public float getKaraokePromoteProgress(long nowNs) {
        if (!this.promotedFromKaraokeNext) {
            return 1.0f;
        }
        long startNs = this.karaokeAnimStartNanoTime > 0L ? this.karaokeAnimStartNanoTime : this.spawnNanoTime;
        float durSec = this.isFastPaced ? 0.19f : 0.34f;
        float elapsedSec = Math.max(0.0f, (float)(nowNs - startNs) / 1.0E9f);
        return SubtitleBubble.easeOutQuart(elapsedSec / durSec);
    }

    public float getKaraokeEntryProgress(long nowNs) {
        long startNs = this.karaokeAnimStartNanoTime > 0L ? this.karaokeAnimStartNanoTime : this.spawnNanoTime;
        float durSec = this.isFastPaced ? 0.16f : 0.32f;
        float elapsedSec = Math.max(0.0f, (float)(nowNs - startNs) / 1.0E9f);
        return SubtitleBubble.easeOutQuart(elapsedSec / durSec);
    }

    public float getKaraokeExitProgress(long nowNs) {
        if (this.fadeOutStartSystemTimeMs < 0L || this.fadeOutDurationMs <= 0L) {
            return 0.0f;
        }
        float elapsedMs = this.fadeOutStartNanoTime > 0L
            ? (float)(nowNs - this.fadeOutStartNanoTime) / 1.0E6f
            : (float)(System.currentTimeMillis() - this.fadeOutStartSystemTimeMs);
        float t = Math.max(0.0f, Math.min(1.0f, elapsedMs / (float)this.fadeOutDurationMs));
        return SubtitleBubble.easeOutCubic(t);
    }

    public boolean isExplosionAnim() {
        String anim = HudConfig.INSTANCE.subtitlesAnimation;
        return "EXPLOSION".equalsIgnoreCase(anim) || (this.line != null && this.line.rawText != null && (this.line.rawText.contains("<anim:explosion>") || this.line.rawText.contains("<anim:blast>") || this.line.rawText.contains("<anim:boom>")));
    }

    public SubtitleBubble(LyricLine line, float screenX, float screenY) {
        this(line, screenX, screenY, false);
    }

    public SubtitleBubble(LyricLine line, float screenX, float screenY, boolean isFastPaced) {
        this.line = line;
        this.spawnSystemTimeMs = System.currentTimeMillis();
        this.spawnNanoTime = System.nanoTime();
        this.screenX = screenX;
        this.screenY = screenY;
        this.isFastPaced = isFastPaced;
    }

    public SubtitleBubble(LyricLine line, class_243 worldPos, Quaternionf worldRot) {
        this(line, worldPos, worldRot, false, false);
    }

    public SubtitleBubble(LyricLine line, class_243 worldPos, Quaternionf worldRot, boolean isSurfaceAttached) {
        this(line, worldPos, worldRot, isSurfaceAttached, false);
    }

    public SubtitleBubble(LyricLine line, class_243 worldPos, Quaternionf worldRot, boolean isSurfaceAttached, boolean isFastPaced) {
        this.line = line;
        this.spawnSystemTimeMs = System.currentTimeMillis();
        this.spawnNanoTime = System.nanoTime();
        this.worldPos = worldPos;
        this.worldRot = worldRot;
        this.isSurfaceAttached = isSurfaceAttached;
        this.isFastPaced = isFastPaced;
    }

    public float getScale(long currentTimeMs) {
        long age;
        String anim = HudConfig.INSTANCE.subtitlesAnimation;
        if (anim == null) {
            anim = "KARAOKE_BOUNCE";
        }
        if ((age = currentTimeMs - this.spawnSystemTimeMs) < 0L) {
            return 0.0f;
        }
        float timeScale = this.isFastPaced ? 0.55f : 1.0f;
        switch (anim.toUpperCase(java.util.Locale.ROOT)) {
            case "ELASTIC_POP": {
                long dur = Math.max(120L, (long)(450.0f * timeScale));
                if (age < dur) {
                    float t = (float)age / (float)dur;
                    return 0.5f + 0.5f * (1.0f + 0.75f * (float)(Math.sin((double)t * Math.PI * 2.5) * Math.exp((double)(-t) * 3.5)));
                }
                return 1.0f;
            }
            case "WAVE_FLOAT": {
                long dur = Math.max(90L, (long)(300.0f * timeScale));
                float base = age < dur ? 0.7f + 0.3f * SubtitleBubble.easeOutCubic((float)age / (float)dur) : 1.0f;
                return base + 0.035f * (float)Math.sin((double)(currentTimeMs - this.spawnSystemTimeMs) / 380.0);
            }
            case "SLIDE_FADE": {
                long dur = Math.max(85L, (long)(280.0f * timeScale));
                if (age < dur) {
                    return 0.82f + 0.18f * SubtitleBubble.easeOutCubic((float)age / (float)dur);
                }
                return 1.0f;
            }
            case "PULSE_GLOW": {
                long dur = Math.max(75L, (long)(220.0f * timeScale));
                float base = age < dur ? (float)age / (float)dur : 1.0f;
                return base + 0.045f * (float)Math.sin((double)(currentTimeMs - this.spawnSystemTimeMs) / 180.0);
            }
            case "CLASSIC": {
                long dur = Math.max(60L, (long)(180.0f * timeScale));
                if (age < dur) {
                    return (float)age / (float)dur;
                }
                return 1.0f;
            }
            case "EXPLOSION": {
                long dur = Math.max(70L, (long)(180.0f * timeScale));
                if (age < dur) {
                    float t = (float)age / (float)dur;
                    return 0.78f + 0.22f * SubtitleBubble.easeOutBack(t);
                }
                return 1.0f;
            }
            case "KARAOKE_LINE": {
                long dur = Math.max(70L, (long)(180.0f * timeScale));
                if (age < dur) {
                    return 0.94f + 0.06f * SubtitleBubble.easeOutCubic((float)age / (float)dur);
                }
                return 1.0f;
            }
            case "KARAOKE_SHAKE": {
                long dur = Math.max(75L, (long)(200.0f * timeScale));
                if (age < dur) {
                    float t = (float)age / (float)dur;
                    return 0.86f + 0.14f * SubtitleBubble.easeOutBack(t);
                }
                return 1.0f;
            }
            case "BLUR_FOCUS": {
                long dur = Math.max(110L, (long)(380.0f * timeScale));
                if (age < dur) {
                    return 0.92f + 0.08f * SubtitleBubble.easeOutCubic((float)age / (float)dur);
                }
                return 1.0f;
            }
        }
        long defaultDur = this.isFastPaced ? 110L : 320L;
        if (age < defaultDur) {
            float t = (float)age / (float)defaultDur;
            return this.isFastPaced
                ? (0.85f + 0.15f * SubtitleBubble.easeOutBack(t))
                : (0.88f + 0.12f * SubtitleBubble.easeOutCubic(t));
        }
        return 1.0f;
    }

    public float getOffsetX(long currentTimeMs) {
        String anim = HudConfig.INSTANCE.subtitlesAnimation;
        long age = currentTimeMs - this.spawnSystemTimeMs;
        float drift = this.isFastPaced ? 0.0f : (float)Math.cos((double)age / 840.0) * 1.0f;
        if ("SLIDE_FADE".equalsIgnoreCase(anim)) {
            long slideDur = this.isFastPaced ? 150L : 320L;
            if (age < slideDur) {
                float t = (float)age / (float)slideDur;
                float dist = this.isFastPaced ? -18.0f : -28.0f;
                return dist * (1.0f - t * t * t) + drift;
            }
        } else if ("WAVE_FLOAT".equalsIgnoreCase(anim)) {
            return (float)Math.sin((double)age / 600.0) * (this.isFastPaced ? 1.5f : 2.5f) + drift;
        }
        return drift;
    }

    public float getOffsetY(long currentTimeMs) {
        float t;
        String anim = HudConfig.INSTANCE.subtitlesAnimation;
        long age = currentTimeMs - this.spawnSystemTimeMs;
        float breath = (float)Math.sin((double)age / 520.0) * (this.isFastPaced ? 0.9f : 1.8f);
        float kineticEntry = 0.0f;
        long entryDur = this.isFastPaced ? 110L : 320L;
        if (age < entryDur) {
            t = (float)age / (float)entryDur;
            kineticEntry = (this.isFastPaced ? 5.0f : 10.0f) * (1.0f - SubtitleBubble.easeOutCubic(t));
        }
        if ("WAVE_FLOAT".equalsIgnoreCase(anim)) {
            return (float)Math.sin((double)age / 320.0) * (this.isFastPaced ? 2.2f : 3.5f) + breath + kineticEntry;
        }
        if ("SLIDE_FADE".equalsIgnoreCase(anim)) {
            long slideDur = this.isFastPaced ? 140L : 280L;
            if (age < slideDur) {
                t = (float)age / (float)slideDur;
                return (this.isFastPaced ? 6.0f : 10.0f) * (1.0f - t * t) + breath;
            }
        }
        return breath + kineticEntry;
    }

    public float getExitOffsetY(long trackPosMs) {
        if (this.isLiveCaption) {
            long age = System.currentTimeMillis() - this.spawnSystemTimeMs;
            long remaining = this.liveDurationMs - age;
            if (remaining < 250L && remaining > 0L) {
                float t = 1.0f - ((float)remaining / 250.0f);
                return (this.isFastPaced ? -5.0f : -12.0f) * SubtitleBubble.easeOutCubic(t);
            }
            return 0.0f;
        }
        boolean isMiside = "MISIDE_FALL".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesAnimation) || "MISIDE".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesAnimation) || (this.line != null && this.line.rawText != null && this.line.rawText.contains("<anim:miside>"));
        if (isMiside || this.isExplosionAnim()) {
            return 0.0f;
        }
        if (this.fadeOutStartSystemTimeMs > 0L) {
            long elapsed = System.currentTimeMillis() - this.fadeOutStartSystemTimeMs;
            float t = Math.min(1.0f, (float)elapsed / (float)this.fadeOutDurationMs);
            return (this.isFastPaced ? -6.0f : -14.0f) * SubtitleBubble.easeOutCubic(t);
        }
        if (this.isKaraokeSlot) {
            return 0.0f;
        }
        if (this.line != null && trackPosMs > this.line.endMs) {
            long overtime = trackPosMs - this.line.endMs;
            float t = Math.min(1.0f, (float)overtime / (this.isFastPaced ? 140.0f : 400.0f));
            return (this.isFastPaced ? -5.0f : -12.0f) * SubtitleBubble.easeOutCubic(t);
        }
        return 0.0f;
    }

    public float getOverallAlpha(long trackPosMs, long currentTimeMs) {
        long ageSystem = currentTimeMs - this.spawnSystemTimeMs;
        if (ageSystem < 0L) {
            return 0.0f;
        }
        long fadeDur = this.isFastPaced ? 45L : 250L;
        float sysAlpha = 1.0f;
        if (ageSystem < fadeDur) {
            float t = (float)ageSystem / (float)fadeDur;
            sysAlpha = t * t * (3.0f - 2.0f * t);
        }
        if (this.isLiveCaption) {
            long remaining = this.liveDurationMs - ageSystem;
            if (remaining <= 0L) {
                return 0.0f;
            }
            if (remaining < 450L) {
                float t = (float)remaining / 450.0f;
                return sysAlpha * (t * t * (3.0f - 2.0f * t));
            }
            return sysAlpha;
        }
        boolean isExplosion = this.isExplosionAnim();
        if (this.fadeOutStartSystemTimeMs > 0L) {
            long fadeElapsed = currentTimeMs - this.fadeOutStartSystemTimeMs;
            if (fadeElapsed >= this.fadeOutDurationMs) {
                return 0.0f;
            }
            if (isExplosion) {
                float rawFrac = (float)fadeElapsed / (float)Math.max(1L, this.fadeOutDurationMs);
                if (rawFrac <= 0.35f) {
                    return sysAlpha;
                }
                float progress = (rawFrac - 0.35f) / 0.65f;
                float fadeProgress = 1.0f - progress * progress * (3.0f - 2.0f * progress);
                return sysAlpha * Math.max(0.0f, Math.min(1.0f, fadeProgress));
            }
            float progress = (float)fadeElapsed / (float)this.fadeOutDurationMs;
            float fadeProgress = 1.0f - progress * progress * (3.0f - 2.0f * progress);
            return sysAlpha * Math.max(0.0f, Math.min(1.0f, fadeProgress));
        }
        boolean isMiside = "MISIDE_FALL".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesAnimation) || "MISIDE".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesAnimation) || (this.line != null && this.line.rawText != null && this.line.rawText.contains("<anim:miside>"));
        long lineSpan = (this.line != null && this.line.endMs > this.line.startMs) ? (this.line.endMs - this.line.startMs) : 1500L;
        long maxAge = isMiside ? 20000L : (this.isFastPaced ? Math.max(4500L, lineSpan + 2500L) : 12000L);
        long ageRemaining = maxAge - ageSystem;
        if (ageRemaining <= 0L) {
            return 0.0f;
        }
        if (ageRemaining < 1200L) {
            float progress = (float)(1200L - ageRemaining) / 1200.0f;
            float fade = 1.0f - progress * progress * (3.0f - 2.0f * progress);
            sysAlpha *= Math.max(0.0f, Math.min(1.0f, fade));
        }
        if (this.line != null && trackPosMs > this.line.endMs) {
            long overtime = trackPosMs - this.line.endMs;
            if (isExplosion) {
                long holdDur = 300L;
                long fadeOutDur = 920L;
                if (overtime < holdDur) {
                    return sysAlpha;
                }
                if (overtime >= fadeOutDur) {
                    return 0.0f;
                }
                float progress = (float)(overtime - holdDur) / (float)(fadeOutDur - holdDur);
                float fade = 1.0f - progress * progress * (3.0f - 2.0f * progress);
                return sysAlpha * Math.max(0.0f, Math.min(1.0f, fade));
            }
            if (isMiside) {
                if (this.charPhysics != null) {
                    for (CharPhysics cp : this.charPhysics) {
                        if (cp != null && cp.isDragging) {
                            return sysAlpha;
                        }
                    }
                }
                if (this.lastInteractionTimeMs > 0L && (currentTimeMs - this.lastInteractionTimeMs) < 4000L) {
                    return sysAlpha;
                }
                long restDur = 4500L;
                long fadeOutDur = 1600L;
                if (overtime < restDur) {
                    return sysAlpha;
                }
                if (overtime >= restDur + fadeOutDur) {
                    return 0.0f;
                }
                float progress = (float)(overtime - restDur) / (float)fadeOutDur;
                float fade = 1.0f - progress * progress * (3.0f - 2.0f * progress);
                return sysAlpha * Math.max(0.0f, Math.min(1.0f, fade));
            }
            long fadeOutDur = this.isFastPaced ? 200L : 900L;
            if (overtime >= fadeOutDur) {
                return 0.0f;
            }
            float progress = (float)overtime / (float)fadeOutDur;
            float fade = 1.0f - progress * progress * (3.0f - 2.0f * progress);
            return sysAlpha * Math.max(0.0f, Math.min(1.0f, fade));
        }
        return sysAlpha;
    }

    public boolean isExpired(long trackPosMs, long currentTimeMs) {
        if (!this.isLiveCaption && this.line != null && trackPosMs >= 0L && trackPosMs < this.line.startMs - 500L) {
            return true;
        }
        if (this.fadeOutStartSystemTimeMs > 0L) {
            return currentTimeMs - this.fadeOutStartSystemTimeMs >= this.fadeOutDurationMs;
        }
        if (this.isLiveCaption) {
            return currentTimeMs - this.spawnSystemTimeMs > this.liveDurationMs;
        }
        boolean isMiside = "MISIDE_FALL".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesAnimation) || "MISIDE".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesAnimation) || (this.line != null && this.line.rawText != null && this.line.rawText.contains("<anim:miside>"));
        if (isMiside && this.lastInteractionTimeMs > 0L && (currentTimeMs - this.lastInteractionTimeMs) < 4500L) {
            return false;
        }
        boolean isExplosion = this.isExplosionAnim();
        long expireBuffer = isMiside ? 6500L : (isExplosion ? 1050L : (this.isFastPaced ? 350L : 950L));
        if (this.line != null && trackPosMs > this.line.endMs + expireBuffer) {
            return true;
        }
        long lineSpan = (this.line != null && this.line.endMs > this.line.startMs) ? (this.line.endMs - this.line.startMs) : 1500L;
        long maxAge = isMiside ? 20000L : (this.isFastPaced ? Math.max(4500L, lineSpan + 2500L) : 12000L);
        return currentTimeMs - this.spawnSystemTimeMs > maxAge;
    }

    private static float easeOutBack(float t) {
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        return 1.0f + c3 * (float)Math.pow(t - 1.0f, 3.0) + c1 * (float)Math.pow(t - 1.0f, 2.0);
    }

    public static float easeOutCubic(float t) {
        float f = t - 1.0f;
        return f * f * f + 1.0f;
    }
}

