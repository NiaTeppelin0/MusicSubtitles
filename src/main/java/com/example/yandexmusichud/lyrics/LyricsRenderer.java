package com.example.yandexmusichud.lyrics;

import com.example.yandexmusichud.audio.AudioDropDetector;
import com.example.yandexmusichud.config.HudConfig;
import com.example.yandexmusichud.hud.MusicHudRenderer;
import com.example.yandexmusichud.lyrics.LyricLine;
import com.example.yandexmusichud.lyrics.LyricsManager;
import com.example.yandexmusichud.lyrics.SubtitleBubble;
import com.example.yandexmusichud.network.NowPlayingClient;
import com.example.yandexmusichud.network.TrackState;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.class_12249;
import net.minecraft.class_1297;
import net.minecraft.class_1921;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_465;
import net.minecraft.class_481;
import net.minecraft.class_9779;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class LyricsRenderer {
    private static final String[] ASCII_CHAR_STRINGS = new String[128];
    private static final java.util.concurrent.ConcurrentHashMap<String, net.minecraft.class_11719.class_11721> FONT_DESC_CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<String, net.minecraft.class_2583> FONT_STYLE_CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<String, net.minecraft.class_5250> STYLED_CHAR_CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    static {
        for (int i = 0; i < 128; ++i) {
            ASCII_CHAR_STRINGS[i] = String.valueOf((char)i);
        }
    }

    private static boolean isEmphasisUnderline(String style) {
        return style == null || style.isEmpty()
            || "UNDERLINE_BOLD".equalsIgnoreCase(style)
            || "UNDERLINE".equalsIgnoreCase(style)
            || "SCALE_POP".equalsIgnoreCase(style);
    }

    private static boolean isEmphasisBold(String style) {
        return "UNDERLINE_BOLD".equalsIgnoreCase(style) || "BOLD_GLOW".equalsIgnoreCase(style);
    }

    private static boolean isEmphasisGlow(String style) {
        return "BOLD_GLOW".equalsIgnoreCase(style);
    }

    private static boolean isEmphasisScalePop(String style) {
        return "SCALE_POP".equalsIgnoreCase(style);
    }

    private static float computeDropBubbleScale(float dropEnv, float dropFlash, float beatPulse, String dropStyle) {
        if (dropEnv <= 0.01f) {
            return 1.0f;
        }
        if ("COLOR_GLOW".equalsIgnoreCase(dropStyle)) {
            return 1.0f + dropEnv * 0.04f + dropFlash * 0.06f + beatPulse * dropEnv * 0.02f;
        }
        return 1.0f + dropEnv * 0.07f + dropFlash * 0.12f + beatPulse * dropEnv * 0.04f;
    }

    private static int applyEmphasisColor(int baseArgb, int empRgb, byte empLevel, boolean isActive, boolean isPronounced) {
        float mix = empLevel >= 2 ? 0.92f : 0.78f;
        if (!isPronounced && !isActive) {
            mix *= 0.85f;
        }
        int colored = LyricLine.blendTo(baseArgb, empRgb, mix);
        if (isActive) {
            colored = LyricLine.blendTo(colored, 0xFFFFFF, 0.24f);
        }
        return colored;
    }

    private static int applyDropColor(int argb, int dropRgb, float dropWeight, float dropFlash) {
        float blend = Math.max(0.0f, Math.min(0.92f, dropWeight * 0.88f));
        int res = LyricLine.blendTo(argb, dropRgb, blend);
        if (dropFlash > 0.02f) {
            res = LyricLine.blendTo(res, 0xFFF5F8, Math.max(0.0f, Math.min(0.45f, dropFlash * 0.42f)));
        }
        return res;
    }

    public static String singleCharString(char c) {
        return c < 128 ? ASCII_CHAR_STRINGS[c] : String.valueOf(c);
    }

    public static net.minecraft.class_11719.class_11721 getCachedFontDesc(String fontName) {
        String key = (fontName == null || fontName.isEmpty()) ? "default" : fontName;
        return FONT_DESC_CACHE.computeIfAbsent(key, name -> {
            class_2960 fontId;
            try {
                fontId = name.contains(":") ? class_2960.method_60654(name) : class_2960.method_60655("minecraft", name);
            } catch (Exception ignored) {
                fontId = class_2960.method_60655("minecraft", "default");
            }
            return new net.minecraft.class_11719.class_11721(fontId);
        });
    }

    public static net.minecraft.class_2583 getCachedFontStyle(String fontName) {
        return FONT_STYLE_CACHE.computeIfAbsent(fontName, name -> net.minecraft.class_2583.field_24360.method_27704(getCachedFontDesc(name)));
    }

    public static net.minecraft.class_5250 getCachedStyledChar(String fontName, String renderStr) {
        String key = fontName + '\u0000' + renderStr;
        net.minecraft.class_5250 cached = STYLED_CHAR_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        net.minecraft.class_5250 comp = net.minecraft.class_2561.method_43470(renderStr);
        comp.method_10862(getCachedFontStyle(fontName));
        if (STYLED_CHAR_CACHE.size() > 2048) {
            STYLED_CHAR_CACHE.clear();
        }
        STYLED_CHAR_CACHE.putIfAbsent(key, comp);
        return comp;
    }

    private final LyricsManager lyricsManager;
    private final NowPlayingClient client;
    private long last3DRenderNanoTime = 0L;
    private long last3DFollowTimeNs = 0L;
    private long last2DFrameTimeNs = 0L;
    private LyricLine lastKaraokeNextLine = null;
    private long karaokeNextLineChangedNs = 0L;
    private LyricLine outgoingKaraokeNextLine = null;
    private long outgoingKaraokeNextStartNs = 0L;
    private float outgoingKaraokeNextStartAlpha = 0.0f;
    private float outgoingKaraokeNextY = 0.0f;
    private float outgoingKaraokeNextScaleRatio = 0.80f;
    private float karaokeNextCurrentY = Float.NaN;
    private float karaokeNextVelY = 0.0f;
    private float karaokeNextSmoothedAnticipation = 0.0f;
    private float karaokeNextRenderedY = Float.NaN;
    private float karaokeNextRenderedScaleRatio = 0.80f;
    private float karaokeNextRenderedAlpha = 0.0f;
    private static Boolean irisAvailable = null;
    private static java.lang.reflect.Method irisIsShadowPassMethod = null;
    private static Object irisApiInstance = null;

    private static boolean isIrisShadowPass() {
        if (irisAvailable == null) {
            try {
                Class<?> irisApiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                java.lang.reflect.Method getInstance = irisApiClass.getMethod("getInstance");
                irisApiInstance = getInstance.invoke(null);
                irisIsShadowPassMethod = irisApiClass.getMethod("isRenderingShadowPass");
                irisAvailable = true;
            } catch (Throwable t) {
                irisAvailable = false;
            }
        }
        if (irisAvailable && irisApiInstance != null && irisIsShadowPassMethod != null) {
            try {
                return (boolean)irisIsShadowPassMethod.invoke(irisApiInstance);
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private static java.lang.reflect.Field handledScreenXField = null;
    private static java.lang.reflect.Field handledScreenYField = null;
    private static java.lang.reflect.Field handledScreenWField = null;
    private static java.lang.reflect.Field handledScreenHField = null;
    private static boolean handledScreenFieldsInit = false;
    private double lastMouseX = -1.0;
    private double lastMouseY = -1.0;
    private long lastMouseTime = 0L;
    private float mouseVelX = 0.0f;
    private float mouseVelY = 0.0f;
    private SubtitleBubble draggedBubble = null;
    private int draggedCharIndex = -1;
    private float dragGrabOffsetX = 0.0f;
    private float dragGrabOffsetY = 0.0f;

    private static void initHandledScreenFields() {
        if (handledScreenFieldsInit) {
            return;
        }
        try {
            handledScreenXField = class_465.class.getDeclaredField("field_2776");
            handledScreenXField.setAccessible(true);
            handledScreenYField = class_465.class.getDeclaredField("field_2800");
            handledScreenYField.setAccessible(true);
            handledScreenWField = class_465.class.getDeclaredField("field_2792");
            handledScreenWField.setAccessible(true);
            handledScreenHField = class_465.class.getDeclaredField("field_2779");
            handledScreenHField.setAccessible(true);
        } catch (Throwable t) {
            try {
                for (java.lang.reflect.Field f : class_465.class.getDeclaredFields()) {
                    if (f.getType() == int.class) {
                        if ("x".equals(f.getName())) {
                            f.setAccessible(true);
                            handledScreenXField = f;
                        } else if ("y".equals(f.getName())) {
                            f.setAccessible(true);
                            handledScreenYField = f;
                        } else if ("backgroundWidth".equals(f.getName())) {
                            f.setAccessible(true);
                            handledScreenWField = f;
                        } else if ("backgroundHeight".equals(f.getName())) {
                            f.setAccessible(true);
                            handledScreenHField = f;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        handledScreenFieldsInit = true;
    }

    public static float[] getScreenObstacleBounds(class_437 screen, int screenW, int screenH) {
        if (screen instanceof class_465) {
            initHandledScreenFields();
            int gx = (screenW - 176) / 2;
            int gy = (screenH - 166) / 2;
            int gw = 176;
            int gh = 166;
            if (handledScreenXField != null && handledScreenYField != null && handledScreenWField != null && handledScreenHField != null) {
                try {
                    gx = handledScreenXField.getInt(screen);
                    gy = handledScreenYField.getInt(screen);
                    gw = handledScreenWField.getInt(screen);
                    gh = handledScreenHField.getInt(screen);
                } catch (Throwable ignored) {
                }
            }
            if (screen instanceof class_481) {
                gy -= 28;
                gh += 28;
            }
            return new float[]{ (float)gx, (float)gy, (float)(gx + gw), (float)(gy + gh) };
        }
        return null;
    }

    public LyricsRenderer(LyricsManager lyricsManager, NowPlayingClient client) {
        this.lyricsManager = lyricsManager;
        this.client = client;
    }

    public void register() {
        HudRenderCallback.EVENT.register(this::render2D);
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!HudConfig.INSTANCE.subtitlesSeeThrough) {
                this.render3D(context);
            }
        });
        WorldRenderEvents.END_MAIN.register(context -> {
            if (HudConfig.INSTANCE.subtitlesSeeThrough) {
                this.render3D(context);
            }
        });
    }

    public static class_243 computeFollowTargetPos(class_243 cameraPos, float yawDeg, float pitchDeg, float baseDistance, float yawOffsetDeg, float pitchOffsetDeg, float distOffset, float verticalOffset) {
        Quaternionf camRot = new Quaternionf()
            .rotationY((float)Math.toRadians(180.0f - yawDeg))
            .rotateX((float)Math.toRadians(-pitchDeg));
        float hRad = (float)Math.toRadians(yawOffsetDeg);
        float vRad = (float)Math.toRadians(pitchOffsetDeg);
        Vector3f localDir = new Vector3f(
            (float)(Math.sin(hRad) * Math.cos(vRad)),
            (float)Math.sin(vRad),
            (float)(-Math.cos(hRad) * Math.cos(vRad))
        );
        camRot.transform(localDir);
        Vector3f camUp = new Vector3f(0.0f, 1.0f, 0.0f);
        camRot.transform(camUp);
        float dist = Math.max(1.8f, Math.min(12.0f, baseDistance + distOffset));
        return cameraPos.method_1031(
            (double)localDir.x * (double)dist + (double)camUp.x * (double)verticalOffset,
            (double)localDir.y * (double)dist + (double)camUp.y * (double)verticalOffset,
            (double)localDir.z * (double)dist + (double)camUp.z * (double)verticalOffset
        );
    }

    public static Quaternionf computeFollowTargetRot(float yawDeg, float pitchDeg, float yawOffsetDeg, float pitchOffsetDeg) {
        float hRad = (float)Math.toRadians(yawOffsetDeg);
        float vRad = (float)Math.toRadians(pitchOffsetDeg);
        return new Quaternionf()
            .rotationY((float)Math.toRadians(180.0f - yawDeg))
            .rotateX((float)Math.toRadians(-pitchDeg))
            .rotateY(-hRad * 0.55f)
            .rotateX(vRad * 0.55f);
    }

    public static float wrapDegrees(float deg) {
        float d = deg % 360.0f;
        if (d >= 180.0f) {
            d -= 360.0f;
        }
        if (d < -180.0f) {
            d += 360.0f;
        }
        return d;
    }

    public static float[] smoothDampAngleStep(float currentDeg, float targetDeg, float velocityDegPerSec, float smoothTimeSec, float maxLagDeg, float dtSec) {
        float st = Math.max(0.001f, smoothTimeSec);
        float dt = Math.max(1.0E-4f, Math.min(0.1f, dtSec));
        float delta = LyricsRenderer.wrapDegrees(targetDeg - currentDeg);
        if (maxLagDeg > 0.0f) {
            if (delta > maxLagDeg) {
                currentDeg = targetDeg - maxLagDeg;
                delta = maxLagDeg;
                if (velocityDegPerSec < 0.0f) {
                    velocityDegPerSec = 0.0f;
                }
            } else if (delta < -maxLagDeg) {
                currentDeg = targetDeg + maxLagDeg;
                delta = -maxLagDeg;
                if (velocityDegPerSec > 0.0f) {
                    velocityDegPerSec = 0.0f;
                }
            }
        }
        float omega = 2.0f / st;
        float x = omega * dt;
        float exp = 1.0f / (1.0f + x + 0.48f * x * x + 0.235f * x * x * x);
        float change = -delta;
        float temp = (velocityDegPerSec + omega * change) * dt;
        float newVel = (velocityDegPerSec - omega * temp) * exp;
        float newAngle = (currentDeg - change) + (change + temp) * exp;
        return new float[]{newAngle, newVel};
    }

    public static float[] smoothDampLinearStep(float current, float target, float velocity, float smoothTimeSec, float maxLag, float dtSec) {
        float st = Math.max(0.001f, smoothTimeSec);
        float dt = Math.max(1.0E-4f, Math.min(0.1f, dtSec));
        float delta = target - current;
        if (maxLag > 0.0f) {
            if (delta > maxLag) {
                current = target - maxLag;
                delta = maxLag;
                if (velocity < 0.0f) {
                    velocity = 0.0f;
                }
            } else if (delta < -maxLag) {
                current = target + maxLag;
                delta = -maxLag;
                if (velocity > 0.0f) {
                    velocity = 0.0f;
                }
            }
        }
        float omega = 2.0f / st;
        float x = omega * dt;
        float exp = 1.0f / (1.0f + x + 0.48f * x * x + 0.235f * x * x * x);
        float change = -delta;
        float temp = (velocity + omega * change) * dt;
        float newVel = (velocity - omega * temp) * exp;
        float newVal = target + (change + temp) * exp;
        return new float[]{newVal, newVel};
    }

    private long computeEffectivePosMs(TrackState state) {
        if (state == null || !state.isActive()) {
            return 0L;
        }
        int trackOffset = this.lyricsManager.resolveEffectiveTrackOffset(state);
        return Math.max(0L, state.getInterpolatedPositionMs() + (long)HudConfig.INSTANCE.subtitlesOffsetMs + (long)trackOffset + this.lyricsManager.getLiveAcousticOffsetMs() + LyricsManager.PERCEPTUAL_LEAD_MS);
    }

    private void render3D(WorldRenderContext context) {
        if (isIrisShadowPass()) {
            return;
        }
        long currentNano = System.nanoTime();
        if (currentNano == this.last3DRenderNanoTime) {
            return;
        }
        this.last3DRenderNanoTime = currentNano;
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null || mc.field_1773 == null) {
            return;
        }
        if (mc.field_1690.field_1842 && !HudConfig.INSTANCE.subtitlesVisibleInF1) {
            return;
        }
        TrackState state = this.client.getState();
        String effectiveMode = this.lyricsManager.resolveEffectiveMode(state);
        if (!HudConfig.INSTANCE.subtitlesEnabled || "CHAT".equalsIgnoreCase(effectiveMode) || (!"WORLD_3D".equalsIgnoreCase(effectiveMode) && !"WORLD_FOLLOW".equalsIgnoreCase(effectiveMode) && !"WORLD_BLOCK".equalsIgnoreCase(effectiveMode) && !"WORLD_SURFACE".equalsIgnoreCase(effectiveMode))) {
            return;
        }
        List<SubtitleBubble> bubbles = this.lyricsManager.getActiveBubbles();
        if (bubbles.isEmpty()) {
            return;
        }
        float dt3D = this.last3DFollowTimeNs == 0L ? (1.0f / 60.0f) : Math.max(0.001f, Math.min(0.08f, (float)(currentNano - this.last3DFollowTimeNs) / 1.0E9f));
        this.last3DFollowTimeNs = currentNano;
        long currentPosMs = this.computeEffectivePosMs(state);
        long now = System.currentTimeMillis();
        class_4587 matrices = context.matrices() != null ? context.matrices() : new class_4587();
        class_4597 consumers = context.consumers() != null ? context.consumers() : mc.method_22940().method_23000();
        if (matrices == null || consumers == null) {
            return;
        }
        class_4184 camera = mc.field_1773.method_19418();
        class_243 cameraPos = camera.method_71156();
        class_327 textRenderer = mc.field_1772;
        for (SubtitleBubble bubble : bubbles) {
            if (bubble.followPlayer) {
                float yawDeg = camera.method_19330();
                float pitchDeg = camera.method_19329();
                if (!bubble.followAnglesInit) {
                    bubble.followAnglesInit = true;
                    bubble.followSmoothedYawDeg = yawDeg;
                    bubble.followSmoothedPitchDeg = pitchDeg;
                    bubble.followYawVel = 0.0f;
                    bubble.followPitchVel = 0.0f;
                    bubble.followCurrentVertOffset = bubble.followVerticalOffset;
                } else {
                    float[] yawStep = LyricsRenderer.smoothDampAngleStep(bubble.followSmoothedYawDeg, yawDeg, bubble.followYawVel, 0.075f, 55.0f, dt3D);
                    bubble.followSmoothedYawDeg = yawStep[0];
                    bubble.followYawVel = yawStep[1];
                    float[] pitchStep = LyricsRenderer.smoothDampLinearStep(bubble.followSmoothedPitchDeg, pitchDeg, bubble.followPitchVel, 0.075f, 35.0f, dt3D);
                    bubble.followSmoothedPitchDeg = Math.max(-89.0f, Math.min(89.0f, pitchStep[0]));
                    bubble.followPitchVel = pitchStep[1];
                    float vertLerp = 1.0f - (float)Math.exp(-10.0 * (double)dt3D);
                    bubble.followCurrentVertOffset += (bubble.followVerticalOffset - bubble.followCurrentVertOffset) * vertLerp;
                }
                bubble.worldPos = LyricsRenderer.computeFollowTargetPos(
                    cameraPos,
                    bubble.followSmoothedYawDeg,
                    bubble.followSmoothedPitchDeg,
                    HudConfig.INSTANCE.subtitlesDistance,
                    bubble.followYawOffsetDeg,
                    bubble.followPitchOffsetDeg,
                    bubble.followDistOffset,
                    bubble.followCurrentVertOffset
                );
                bubble.worldRot = LyricsRenderer.computeFollowTargetRot(
                    bubble.followSmoothedYawDeg,
                    bubble.followSmoothedPitchDeg,
                    bubble.followYawOffsetDeg,
                    bubble.followPitchOffsetDeg
                );
            }
            if (bubble.worldPos == null) continue;
            float overallAlpha = bubble.getOverallAlpha(currentPosMs, now);
            if (overallAlpha <= 0.005f) continue;
            float trackScale = state.isActive() ? HudConfig.INSTANCE.getTrackScale(state.artist(), state.title(), 1.0f) : 1.0f;
            float baseScale = (bubble.isSurfaceAttached ? 0.03f : 0.035f) * HudConfig.INSTANCE.subtitlesScale * trackScale;
            float animScale = bubble.getScale(now);
            matrices.method_22903();
            matrices.method_46416((float)(bubble.worldPos.field_1352 - cameraPos.field_1352), (float)(bubble.worldPos.field_1351 - cameraPos.field_1351) + ((bubble.isSurfaceAttached || bubble.followPlayer) ? 0.0f : bubble.getExitOffsetY(currentPosMs) * 0.02f), (float)(bubble.worldPos.field_1350 - cameraPos.field_1350));
            if (bubble.worldRot != null) {
                matrices.method_22907((Quaternionfc)bubble.worldRot);
            }
            matrices.method_22905(baseScale, -baseScale, baseScale);
            matrices.method_22905(animScale, animScale, animScale);
            double distSq = bubble.worldPos.method_1025(cameraPos);
            float proxFade = distSq < 0.64 ? (float)Math.sqrt(distSq) / 0.8f : 1.0f;
            float finalOverallAlpha = overallAlpha * proxFade;
            this.render3DSubtitleDoubleSided(matrices, consumers, textRenderer, bubble, currentPosMs, finalOverallAlpha);
            matrices.method_22909();
        }
    }

    private void render3DSubtitleDoubleSided(class_4587 matrices, class_4597 consumers, class_327 textRenderer, SubtitleBubble bubble, long currentPosMs, float overallAlpha) {
        Vector4f o = new Vector4f(0.0f, 0.0f, 0.0f, 1.0f).mul((Matrix4fc)matrices.method_23760().method_23761());
        Vector4f f = new Vector4f(0.0f, 0.0f, 1.0f, 1.0f).mul((Matrix4fc)matrices.method_23760().method_23761());
        float dOriginSq = o.x * o.x + o.y * o.y + o.z * o.z;
        float dFrontSq = f.x * f.x + f.y * f.y + f.z * f.z;
        boolean isFront = dFrontSq < dOriginSq;
        if (isFront) {
            this.draw3DFace(matrices, consumers, textRenderer, bubble, currentPosMs, overallAlpha);
        } else {
            matrices.method_22903();
            matrices.method_22907((Quaternionfc)new Quaternionf().rotationY((float)Math.PI));
            this.draw3DFace(matrices, consumers, textRenderer, bubble, currentPosMs, overallAlpha);
            matrices.method_22909();
        }
    }

    private void draw3DFace(class_4587 matrices, class_4597 consumers, class_327 textRenderer, SubtitleBubble bubble, long currentPosMs, float overallAlpha) {
        LyricLine line = bubble.line;
        String text = line.text;
        TrackState state = this.client.getState();
        String trackFont = state.isActive() ? HudConfig.INSTANCE.getTrackFont(state.artist(), state.title(), HudConfig.INSTANCE.subtitlesFont) : HudConfig.INSTANCE.subtitlesFont;
        int max3DWidth = LyricLine.getMaxAllowedWidth3D();
        List<LyricLine.SubLine> subLines = line.getSubLines(textRenderer, max3DWidth, trackFont);
        Objects.requireNonNull(textRenderer);
        int fontHeight = 9;
        int lineHeight = fontHeight + 3;
        int glyphHeight = (subLines.size() - 1) * lineHeight + fontHeight;
        int maxWidth = 0;
        for (LyricLine.SubLine sl : subLines) {
            if (sl.width() <= maxWidth) continue;
            maxWidth = sl.width();
        }
        float padX = 5.0f;
        float padY = 2.5f;
        float startY = -((float)glyphHeight / 2.0f);
        float panelX = (float)(-maxWidth) / 2.0f - padX;
        float panelY = startY - padY;
        float panelW = (float)maxWidth + padX * 2.0f;
        float panelH = (float)glyphHeight + padY * 2.0f;
        String animMode = HudConfig.INSTANCE.subtitlesAnimation;
        long now = System.currentTimeMillis();
        long effectivePosMs = bubble.isLiveCaption ? (now - bubble.spawnSystemTimeMs) : currentPosMs;
        if (bubble.isExplosionAnim() && bubble.fadeOutStartSystemTimeMs > 0L) {
            effectivePosMs = Math.max(effectivePosMs, line.getExplosionTriggerMs() + (now - bubble.fadeOutStartSystemTimeMs));
        }
        float trackScale = state.isActive() ? HudConfig.INSTANCE.getTrackScale(state.artist(), state.title(), 1.0f) : 1.0f;
        float baseScale = (bubble.isSurfaceAttached ? 0.03f : 0.035f) * HudConfig.INSTANCE.subtitlesScale * trackScale;
        class_310 mc = class_310.method_1551();
        if (!bubble.isSurfaceAttached && (bubble.charGroundTargetY == null || bubble.charGroundTargetY.length != text.length())) {
            bubble.charGroundTargetY = new float[text.length()];
            float defaultGroundY = 28.0f;
            if (("MISIDE_FALL".equalsIgnoreCase(animMode) || line.hasMisideAnim()) && bubble.worldPos != null && mc.field_1687 != null && mc.field_1724 != null) {
                for (int lineIdx = 0; lineIdx < subLines.size(); ++lineIdx) {
                    LyricLine.SubLine sl = subLines.get(lineIdx);
                    float y = startY + (float)lineIdx * (float)lineHeight;
                    float estimatedFall = Math.max(10.0f, (defaultGroundY - 1.2f) - (float)fontHeight - y);
                    int charX = -sl.width() / 2;
                    int start = Math.max(0, sl.charStart());
                    int end = Math.min(text.length(), sl.charEnd());
                    for (int i = start; i < end; ++i) {
                        char c = text.charAt(i);
                        String charFont = line.getCharFont(i);
                        if (charFont == null || charFont.isEmpty()) {
                            charFont = trackFont;
                        }
                        int charW = Math.round(LyricLine.measureCharWidth(textRenderer, c, charFont));
                        int charPosInLine = i - start;
                        int lineLength = Math.max(1, end - start);
                        float scatterX = line.getCharScatterX(i, line.endMs, animMode, lineIdx, subLines.size(), charPosInLine, lineLength, estimatedFall);
                        float scatterZ = line.getCharScatterZ(i, line.endMs, animMode, lineIdx, subLines.size(), charPosInLine, lineLength, estimatedFall);
                        float localCharX = (float)charX + (float)charW / 2.0f + scatterX;
                        float localCharZ = scatterZ;

                        Vector3f offset = new Vector3f(localCharX * baseScale, 0.0f, localCharZ * baseScale);
                        if (bubble.worldRot != null) {
                            bubble.worldRot.transform(offset);
                        }
                        double charWorldX = bubble.worldPos.field_1352 + (double)offset.x;
                        double charWorldY = bubble.worldPos.field_1351 + (double)offset.y;
                        double charWorldZ = bubble.worldPos.field_1350 + (double)offset.z;

                        class_243 startVec = new class_243(charWorldX, charWorldY + 0.8, charWorldZ);
                        class_243 downVec = new class_243(charWorldX, charWorldY - 32.0, charWorldZ);
                        class_3959 rayContext = new class_3959(startVec, downVec, class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)mc.field_1724);
                        class_3965 hit = mc.field_1687.method_17742(rayContext);
                        double groundWorldY;
                        if (hit != null && hit.method_17783() == class_239.class_240.field_1332) {
                            groundWorldY = hit.method_17784().field_1351;
                        } else if (mc.field_1724 != null) {
                            class_243 playerStartVec = new class_243(charWorldX, mc.field_1724.method_23318() + 2.0, charWorldZ);
                            class_243 playerDownVec = new class_243(charWorldX, mc.field_1724.method_23318() - 32.0, charWorldZ);
                            class_3965 hit2 = mc.field_1687.method_17742(new class_3959(playerStartVec, playerDownVec, class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)mc.field_1724));
                            if (hit2 != null && hit2.method_17783() == class_239.class_240.field_1332) {
                                groundWorldY = hit2.method_17784().field_1351;
                            } else {
                                groundWorldY = mc.field_1724.method_23318();
                            }
                        } else {
                            groundWorldY = charWorldY - 2.0;
                        }
                        double dropBlocks = Math.max(0.15, charWorldY - groundWorldY);
                        float charTargetGroundY = baseScale > 0.001f ? (float)(dropBlocks / (double)baseScale) : defaultGroundY;
                        int hash = ((i * 197 + 53) ^ (text.length() * 37)) & 0x7FFFFFFF;
                        float pileOffset = (float)(hash % 6) * 0.45f;
                        bubble.charGroundTargetY[i] = charTargetGroundY - pileOffset;
                        charX += charW;
                    }
                }
            } else {
                for (int i = 0; i < text.length(); ++i) {
                    bubble.charGroundTargetY[i] = defaultGroundY;
                }
            }
        }
        float avgTargetGroundY = 28.0f;
        if (!bubble.isSurfaceAttached && bubble.charGroundTargetY != null && bubble.charGroundTargetY.length > 0) {
            float sum = 0.0f;
            for (float g : bubble.charGroundTargetY) {
                sum += g;
            }
            avgTargetGroundY = sum / (float)bubble.charGroundTargetY.length;
        }
        float maxBgFall = bubble.isSurfaceAttached ? 0.0f : Math.max(0.0f, (avgTargetGroundY - 1.2f) - panelH - panelY);
        boolean seeThrough = HudConfig.INSTANCE.subtitlesSeeThrough;
        int bgAlpha = (int)(HudConfig.INSTANCE.subtitlesBgAlpha * overallAlpha * 230.0f);
        class_327.class_6415 layerType = seeThrough ? class_327.class_6415.field_33994 : class_327.class_6415.field_33993;
        int light = 0xF000F0;
        int textRgb = (state.isActive() ? HudConfig.INSTANCE.getTrackColor(state.artist(), state.title(), HudConfig.INSTANCE.subtitlesColor) : HudConfig.INSTANCE.subtitlesColor) & 0xFFFFFF;
        boolean hasShadow = HudConfig.INSTANCE.subtitlesTextShadow;
        int activeColor = state.isActive() ? HudConfig.INSTANCE.getTrackActiveColor(state.artist(), state.title(), HudConfig.INSTANCE.subtitlesActiveColor) : HudConfig.INSTANCE.subtitlesActiveColor;

        boolean dropEnabled = HudConfig.INSTANCE.subtitlesDropReactionEnabled;
        float dropEnv = dropEnabled ? AudioDropDetector.INSTANCE.getDropIntensity() : 0.0f;
        float dropFlash = dropEnabled ? AudioDropDetector.INSTANCE.getImpactFlash() : 0.0f;
        float beatPulse = dropEnabled ? AudioDropDetector.INSTANCE.getBeatPulse() : 0.0f;
        String dropStyle = HudConfig.INSTANCE.subtitlesDropStyle != null ? HudConfig.INSTANCE.subtitlesDropStyle : "PULSE_SHAKE";
        int dropRgb = HudConfig.INSTANCE.subtitlesDropColor & 0xFFFFFF;
        boolean dropActiveVisual = dropEnv > 0.02f;
        boolean empEnabled = HudConfig.INSTANCE.subtitlesEmphasisEnabled && line.hasAnyEmphasis();
        int empRgb = HudConfig.INSTANCE.subtitlesEmphasisColor & 0xFFFFFF;
        String empStyle = HudConfig.INSTANCE.subtitlesEmphasisStyle != null ? HudConfig.INSTANCE.subtitlesEmphasisStyle : "UNDERLINE_BOLD";
        float dropBubbleScale = computeDropBubbleScale(dropEnv, dropFlash, beatPulse, dropStyle);

        matrices.method_22903();
        if (dropActiveVisual && dropBubbleScale > 1.001f) {
            matrices.method_22905(dropBubbleScale, dropBubbleScale, 1.0f);
        }
        matrices.method_46416(0.0f, 0.0f, 0.06f);
        Matrix4f textMatrix = new Matrix4f(matrices.method_23760().method_23761());
        boolean shakeMode = "KARAOKE_SHAKE".equalsIgnoreCase(animMode) || (line.rawText != null && (line.rawText.contains("<anim:shake>") || line.rawText.contains("<anim:karaoke_shake>")));
        boolean lineSweepMode = "KARAOKE_LINE".equalsIgnoreCase(animMode) || (line.rawText != null && (line.rawText.contains("<anim:line>") || line.rawText.contains("<anim:karaoke_line>")));
        boolean blurMode = "BLUR_FOCUS".equalsIgnoreCase(animMode) || (line.rawText != null && (line.rawText.contains("<anim:blur>") || line.rawText.contains("<anim:blur_focus>")));
        boolean needWordSegs = shakeMode || empEnabled || dropActiveVisual;
        boolean drewQuad3D = false;
        if (HudConfig.INSTANCE.subtitlesBgEnabled && bgAlpha > 4 && maxWidth > 0) {
            float bgFade = 1.0f;
            if (bubble.isExplosionAnim()) {
                long trig = line.getExplosionTriggerMs();
                if (effectivePosMs > trig) {
                    bgFade = Math.max(0.0f, 1.0f - (float)(effectivePosMs - trig) / 140.0f);
                }
            } else if ("MISIDE_FALL".equalsIgnoreCase(animMode) || line.hasMisideAnim()) {
                if (effectivePosMs > line.endMs) {
                    bgFade = Math.max(0.0f, 1.0f - (float)(effectivePosMs - line.endMs) / 220.0f);
                }
            }
            int finalBgAlpha = Math.max(0, Math.min(255, Math.round((float)bgAlpha * bgFade)));
            if (finalBgAlpha > 4) {
                int bgRgb = HudConfig.INSTANCE.subtitlesBgColor & 0xFFFFFF;
                float bgOffY = bubble.isSurfaceAttached ? 0.0f : line.getLineAnimationOffsetY(effectivePosMs, animMode, maxBgFall);
                drawQuad3D(textMatrix, consumers, panelX, panelY + bgOffY, -0.02f, panelW, panelH, bgRgb >> 16 & 0xFF, bgRgb >> 8 & 0xFF, bgRgb & 0xFF, finalBgAlpha);
                drewQuad3D = true;
            }
        }
        float glitchEnv = shakeMode ? LyricLine.getGlitchEnvelope(now) : 0.0f;
        int glitchColor = HudConfig.INSTANCE.subtitlesGlitchColor & 0xFFFFFF;
        if (dropActiveVisual && "GLITCH_IMPACT".equalsIgnoreCase(dropStyle)) {
            float dropGlitch = Math.min(1.0f, dropFlash * 0.95f + beatPulse * dropEnv * 0.50f);
            if (dropGlitch > glitchEnv) {
                glitchEnv = dropGlitch;
                glitchColor = dropRgb;
            }
        }
        for (int lineIdx = 0; lineIdx < subLines.size(); ++lineIdx) {
            LyricLine.SubLine sl = subLines.get(lineIdx);
            float y = startY + (float)lineIdx * (float)lineHeight;
            int slStartX = -sl.width() / 2;
            if (lineSweepMode && sl.width() > 0) {
                float sweepFrac = line.getSubLineSweepFraction(sl, effectivePosMs);
                if (sweepFrac > 0.01f) {
                    int barAlpha = Math.max(8, Math.min(255, (int)(overallAlpha * 0.72f * 255.0f)));
                    drawQuad3D(textMatrix, consumers, (float)slStartX, y + (float)fontHeight + 1.0f, 0.01f, (float)sl.width() * sweepFrac, 1.2f, activeColor >> 16 & 0xFF, activeColor >> 8 & 0xFF, activeColor & 0xFF, barAlpha);
                    drewQuad3D = true;
                }
            }
            List<LyricLine.WordSeg> segs = needWordSegs ? line.getWordSegments(sl, textRenderer, trackFont) : List.of();
            if (segs.isEmpty()) {
                segs = List.of(new LyricLine.WordSeg(-1, sl.charStart(), sl.charEnd(), 0, sl.width()));
            }
            for (LyricLine.WordSeg seg : segs) {
                int charX = slStartX + seg.xStart();
                int start = Math.max(0, seg.charStart());
                int end = Math.min(text.length(), seg.charEnd());
                boolean segWordActive = needWordSegs && line.isSegmentActive(start, end, effectivePosMs);
                boolean activeSeg = shakeMode && segWordActive;
                byte segEmp = empEnabled ? line.getMaxEmphasisInRange(start, end) : 0;
                boolean segDropHit = dropActiveVisual && (segWordActive || segs.size() == 1);
                float speedMul = activeSeg ? Math.max(1.0f, HudConfig.INSTANCE.subtitlesActiveShakeMultiplier) : 1.0f;
                float shakeX = shakeMode ? line.getWordShakeX(seg.wordIndex(), now, speedMul) : 0.0f;
                float shakeY = shakeMode ? line.getWordShakeY(seg.wordIndex(), now, speedMul) : 0.0f;
                float rotation = shakeMode ? line.getWordRotation(seg.wordIndex(), now, speedMul) : 0.0f;
                if (segDropHit && "PULSE_SHAKE".equalsIgnoreCase(dropStyle)) {
                    long dBucket = now / 45L;
                    float amp = 1.2f * dropEnv + 1.8f * dropFlash;
                    shakeX += (LyricLine.hash01(dBucket * 131L + (long)seg.wordIndex() * 31L + 5L) * 2.0f - 1.0f) * amp;
                    shakeY += (LyricLine.hash01(dBucket * 197L + (long)seg.wordIndex() * 47L + 11L) * 2.0f - 1.0f) * amp * 0.85f;
                    rotation += (LyricLine.hash01(dBucket * 263L + (long)seg.wordIndex() * 61L + 17L) * 2.0f - 1.0f) * (3.5f * dropFlash + 1.4f * beatPulse * dropEnv);
                }
                float wordScale = 1.0f;
                if (segEmp > 0 && isEmphasisScalePop(empStyle)) {
                    wordScale = (segEmp >= 2 ? 1.14f : 1.09f) + (segWordActive ? 0.04f : 0.0f);
                }
                if (segDropHit) {
                    wordScale = Math.max(wordScale, 1.0f + dropEnv * 0.05f + dropFlash * 0.07f);
                }
                float segCenterX = (float)(slStartX + seg.xStart()) + (float)(seg.xEnd() - seg.xStart()) * 0.5f;
                float segCenterY = y + 4.5f;
                boolean segTransformed = Math.abs(shakeX) > 0.001f || Math.abs(shakeY) > 0.001f || Math.abs(rotation) > 0.001f || Math.abs(wordScale - 1.0f) > 0.002f;
                if (segTransformed) {
                    matrices.method_22903();
                    matrices.method_46416(segCenterX + shakeX, segCenterY + shakeY, 0.0f);
                    if (Math.abs(rotation) > 0.001f) {
                        matrices.method_22907((Quaternionfc)new Quaternionf().rotationZ((float)Math.toRadians(rotation)));
                    }
                    if (Math.abs(wordScale - 1.0f) > 0.002f) {
                        matrices.method_22905(wordScale, wordScale, 1.0f);
                    }
                    matrices.method_46416(-segCenterX, -segCenterY, 0.0f);
                }
                Matrix4f segMatrix = new Matrix4f(matrices.method_23760().method_23761());
                if (seg.xEnd() > seg.xStart()) {
                    if (segDropHit) {
                        int dAlpha = Math.max(8, Math.min(255, (int)(overallAlpha * (0.45f + 0.55f * dropEnv) * 255.0f)));
                        float dThick = 1.6f + dropFlash * 1.0f;
                        drawQuad3D(segMatrix, consumers, (float)(slStartX + seg.xStart()), y + (float)fontHeight + 1.0f, 0.01f, (float)(seg.xEnd() - seg.xStart()), dThick, dropRgb >> 16 & 0xFF, dropRgb >> 8 & 0xFF, dropRgb & 0xFF, dAlpha);
                        drewQuad3D = true;
                    } else if (shakeMode && HudConfig.INSTANCE.subtitlesUnderlineEnabled && activeSeg) {
                        int underAlpha = (int)(line.getCharAlpha(start, effectivePosMs) * overallAlpha * 255.0f);
                        if (underAlpha > 8) {
                            int underRgb = (HudConfig.INSTANCE.subtitlesUnderlineColor == 0x00E5FF ? activeColor : HudConfig.INSTANCE.subtitlesUnderlineColor) & 0xFFFFFF;
                            float thickness = Math.max(1.0f, (float)Math.ceil(HudConfig.INSTANCE.subtitlesUnderlineThickness));
                            drawQuad3D(segMatrix, consumers, (float)(slStartX + seg.xStart()), y + (float)fontHeight + 1.0f, 0.01f, (float)(seg.xEnd() - seg.xStart()), thickness, underRgb >> 16 & 0xFF, underRgb >> 8 & 0xFF, underRgb & 0xFF, Math.min(255, underAlpha));
                            drewQuad3D = true;
                        }
                    } else if (segEmp > 0 && isEmphasisUnderline(empStyle)) {
                        float baseAlpha = (segWordActive || line.isCharPronounced(start, effectivePosMs)) ? 1.0f : 0.72f;
                        int empAlpha = Math.max(8, Math.min(255, (int)(baseAlpha * overallAlpha * 255.0f)));
                        float empThick = segEmp >= 2 ? 1.6f : 1.2f;
                        drawQuad3D(segMatrix, consumers, (float)(slStartX + seg.xStart()), y + (float)fontHeight + 1.0f, 0.01f, (float)(seg.xEnd() - seg.xStart()), empThick, empRgb >> 16 & 0xFF, empRgb >> 8 & 0xFF, empRgb & 0xFF, empAlpha);
                        drewQuad3D = true;
                    }
                }
                for (int i = start; i < end; ++i) {
                    char c = text.charAt(i);
                    String charFont = line.getCharFont(i);
                    if (charFont == null || charFont.isEmpty()) {
                        charFont = trackFont;
                    }
                    boolean isCustom = CustomFontManager.isCustomFont(charFont);
                    boolean isDefaultFont = !isCustom && (charFont == null || charFont.isEmpty() || "default".equalsIgnoreCase(charFont) || "minecraft:default".equalsIgnoreCase(charFont) || "minecraft".equalsIgnoreCase(charFont));
                    boolean isRuneFont = !isCustom && (charFont != null && (charFont.contains("alt") || charFont.contains("illager")));
                    String renderStr = isRuneFont ? transliterateForRune(c) : singleCharString(c);
                    if (renderStr.isEmpty()) {
                        renderStr = " ";
                    }
                    CustomFontManager.CustomGlyph customGlyph = isCustom ? CustomFontManager.getGlyph(charFont, c) : null;
                    net.minecraft.class_5250 charComp = null;
                    int charW;
                    if (isCustom) {
                        charW = customGlyph != null ? Math.max(1, Math.round(customGlyph.advance)) : 6;
                    } else if (isDefaultFont) {
                        charW = textRenderer.method_1727(renderStr);
                    } else {
                        String fontName = charFont.trim();
                        charComp = getCachedStyledChar(fontName, renderStr);
                        charW = textRenderer.method_27525(charComp);
                    }
                    float charAlpha = line.getCharAlpha(i, effectivePosMs);
                    float finalAlpha = charAlpha * overallAlpha;
                    if (finalAlpha > 0.005f) {
                        float charAnimY;
                        float tiltX;
                        float scatterX;
                        float scatterZ;
                        float randomYaw;

                        if (bubble.isSurfaceAttached) {
                            charAnimY = 0.0f;
                            tiltX = 0.0f;
                            scatterX = 0.0f;
                            scatterZ = 0.0f;
                            randomYaw = 0.0f;
                        } else {
                            float charTargetGround = bubble.charGroundTargetY != null && i < bubble.charGroundTargetY.length ? bubble.charGroundTargetY[i] : avgTargetGroundY;
                            float maxCharFall = Math.max(0.0f, (charTargetGround - 1.2f) - (float)fontHeight - y);
                            charAnimY = line.getCharAnimationOffsetY(i, effectivePosMs, now, animMode, maxCharFall);
                            tiltX = line.getCharAnimationTiltX(i, effectivePosMs, now, animMode, maxCharFall);
                            int charPosInLine = i - start;
                            int lineLength = Math.max(1, end - start);
                            scatterX = line.getCharScatterX(i, effectivePosMs, animMode, lineIdx, subLines.size(), charPosInLine, lineLength, maxCharFall);
                            scatterZ = line.getCharScatterZ(i, effectivePosMs, animMode, lineIdx, subLines.size(), charPosInLine, lineLength, maxCharFall);
                            randomYaw = line.getCharRandomYaw(i, effectivePosMs, animMode, lineIdx, subLines.size(), charPosInLine, lineLength, maxCharFall);
                        }

                        int color = line.getCharColor(i, effectivePosMs, now, animMode, textRgb, finalAlpha, activeColor);
                        boolean manualColor = line.getRawCharColor(i) != -1;
                        byte charEmp = empEnabled ? line.getCharEmphasis(i) : 0;
                        if (charEmp > 0 && !manualColor) {
                            boolean charAct = line.isCharActive(i, effectivePosMs);
                            boolean charPron = line.isCharPronounced(i, effectivePosMs);
                            color = applyEmphasisColor(color, empRgb, charEmp, charAct, charPron);
                        }
                        if (dropActiveVisual && !manualColor) {
                            color = applyDropColor(color, dropRgb, segDropHit ? dropEnv : dropEnv * 0.42f, segDropHit ? dropFlash : dropFlash * 0.25f);
                        }
                        float drawY = y + charAnimY;
                        float drawX = (float)charX + scatterX;
                        if (glitchEnv > 0.0f) {
                            drawX += LyricLine.getGlitchJitter(i, now);
                            color = LyricLine.blendTo(color, glitchColor, glitchEnv * 0.55f);
                        }
                        int shadowAlpha = (int)(finalAlpha * 160.0f);
                        int shadowColor = shadowAlpha << 24 | 0x05060A;
                        float blurVal = line.getCharBlur(i, effectivePosMs, now, animMode);
                        if (blurMode && bubble.fadeOutStartSystemTimeMs > 0L) {
                            float fadeBlur = Math.min(1.0f, (float)(now - bubble.fadeOutStartSystemTimeMs) / (float)Math.max(120L, bubble.fadeOutDurationMs));
                            blurVal = Math.max(blurVal, fadeBlur * fadeBlur);
                        }
                        boolean charBold = (charEmp > 0 && isEmphasisBold(empStyle)) || segDropHit;
                        boolean charGlow = (charEmp > 0 && isEmphasisGlow(empStyle)) || (segDropHit && "COLOR_GLOW".equalsIgnoreCase(dropStyle));
                        int cAlpha = color >>> 24 & 0xFF;
                        int boldColor = Math.max(4, Math.round((float)cAlpha * 0.80f)) << 24 | (color & 0xFFFFFF);
                        int glowRgb = segDropHit ? dropRgb : empRgb;
                        int glowColor = Math.max(4, Math.round((float)cAlpha * (segDropHit ? (0.28f + 0.14f * beatPulse) : 0.22f))) << 24 | glowRgb;

                        boolean hasTransform = Math.abs(tiltX) > 0.01f || Math.abs(randomYaw) > 0.01f || Math.abs(scatterZ) > 0.01f;
                        if (hasTransform) {
                            matrices.method_22903();
                            matrices.method_46416(0.0f, 0.0f, scatterZ);
                            float pivotX = drawX + (float)charW / 2.0f;
                            float pivotY = drawY + (float)fontHeight;
                            matrices.method_46416(pivotX, pivotY, 0.0f);
                            if (randomYaw != 0.0f) {
                                matrices.method_22907((Quaternionfc)new Quaternionf().rotationY((float)Math.toRadians(randomYaw)));
                            }
                            if (tiltX != 0.0f) {
                                matrices.method_22907((Quaternionfc)new Quaternionf().rotationX((float)Math.toRadians(tiltX)));
                            }
                            matrices.method_46416(-pivotX, -pivotY, 0.0f);
                            if (hasShadow && shadowAlpha > 0) {
                                matrices.method_22903();
                                matrices.method_46416(0.0f, 0.0f, -0.015f);
                                drawSingleGlyph3D(matrices.method_23760().method_23761(), consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX + 0.8f, drawY + 0.8f, 0.0f, shadowColor, seeThrough, layerType, light);
                                matrices.method_22909();
                            }
                            if (charGlow && !Character.isWhitespace(c)) {
                                Matrix4f tm = matrices.method_23760().method_23761();
                                drawSingleGlyph3D(tm, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX - 0.65f, drawY, -0.004f, glowColor, seeThrough, layerType, light);
                                drawSingleGlyph3D(tm, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX + 0.65f, drawY, -0.004f, glowColor, seeThrough, layerType, light);
                            }
                            drawGlyphBlurred3D(matrices.method_23760().method_23761(), consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX, drawY, 0.0f, color, seeThrough, layerType, light, blurVal);
                            if (charBold && !Character.isWhitespace(c)) {
                                drawGlyphBlurred3D(matrices.method_23760().method_23761(), consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX + 0.55f, drawY, 0.002f, boldColor, seeThrough, layerType, light, blurVal);
                            }
                            matrices.method_46416(pivotX, pivotY, 0.0f);
                            matrices.method_22907((Quaternionfc)new Quaternionf().rotationY((float)Math.PI));
                            matrices.method_46416(-pivotX, -pivotY, 0.0f);
                            if (hasShadow && shadowAlpha > 0) {
                                matrices.method_22903();
                                matrices.method_46416(0.0f, 0.0f, -0.015f);
                                drawSingleGlyph3D(matrices.method_23760().method_23761(), consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX + 0.8f, drawY + 0.8f, 0.0f, shadowColor, seeThrough, layerType, light);
                                matrices.method_22909();
                            }
                            if (charGlow && !Character.isWhitespace(c)) {
                                Matrix4f bm = matrices.method_23760().method_23761();
                                drawSingleGlyph3D(bm, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX - 0.65f, drawY, -0.004f, glowColor, seeThrough, layerType, light);
                                drawSingleGlyph3D(bm, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX + 0.65f, drawY, -0.004f, glowColor, seeThrough, layerType, light);
                            }
                            drawGlyphBlurred3D(matrices.method_23760().method_23761(), consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX, drawY, 0.0f, color, seeThrough, layerType, light, blurVal);
                            if (charBold && !Character.isWhitespace(c)) {
                                drawGlyphBlurred3D(matrices.method_23760().method_23761(), consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX + 0.55f, drawY, 0.002f, boldColor, seeThrough, layerType, light, blurVal);
                            }
                            matrices.method_22909();
                        } else {
                            if (hasShadow && shadowAlpha > 0) {
                                matrices.method_22903();
                                matrices.method_46416(0.0f, 0.0f, -0.015f);
                                drawSingleGlyph3D(matrices.method_23760().method_23761(), consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX + 0.8f, drawY + 0.8f, 0.0f, shadowColor, seeThrough, layerType, light);
                                matrices.method_22909();
                            }
                            if (charGlow && !Character.isWhitespace(c)) {
                                drawSingleGlyph3D(segMatrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX - 0.65f, drawY, -0.004f, glowColor, seeThrough, layerType, light);
                                drawSingleGlyph3D(segMatrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX + 0.65f, drawY, -0.004f, glowColor, seeThrough, layerType, light);
                            }
                            drawGlyphBlurred3D(segMatrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX, drawY, 0.0f, color, seeThrough, layerType, light, blurVal);
                            if (charBold && !Character.isWhitespace(c)) {
                                drawGlyphBlurred3D(segMatrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX + 0.55f, drawY, 0.002f, boldColor, seeThrough, layerType, light, blurVal);
                            }
                            if ((activeSeg && HudConfig.INSTANCE.subtitlesChromaEnabled) || (segDropHit && (dropFlash > 0.22f || "GLITCH_IMPACT".equalsIgnoreCase(dropStyle)))) {
                                float chroma = LyricLine.getChromaOffset(i, now);
                                if (segDropHit && chroma < 0.8f) {
                                    chroma = Math.max(chroma, 1.1f * (0.4f + dropFlash));
                                }
                                if (chroma > 0.1f) {
                                    int chromaAlpha = Math.max(8, Math.min(255, (int)(finalAlpha * 255.0f * 0.9f)));
                                    drawSingleGlyph3D(segMatrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX + chroma, drawY, -0.005f, chromaAlpha << 24 | 0xFF0000, seeThrough, layerType, light);
                                    drawSingleGlyph3D(segMatrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, drawX - chroma, drawY, -0.005f, chromaAlpha << 24 | 0x00A9FF, seeThrough, layerType, light);
                                }
                            }
                            if (glitchEnv > 0.05f) {
                                int ghostAlpha = Math.max(8, Math.min(255, (int)(finalAlpha * 255.0f * 0.45f)));
                                float ghostX = drawX - LyricLine.getGlitchJitter(i, now) * 0.8f + 1.0f;
                                drawSingleGlyph3D(segMatrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, ghostX, drawY, -0.005f, ghostAlpha << 24 | glitchColor, seeThrough, layerType, light);
                            }
                        }
                    }
                    charX += charW;
                }
                if (segTransformed) {
                    matrices.method_22909();
                }
            }
        }
        if (drewQuad3D && consumers instanceof class_4597.class_4598 immediate) {
            immediate.method_22994(class_12249.method_76001());
        }
        matrices.method_22909();
    }

    public void render2D(class_332 context, class_9779 tickCounter) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1755 != null) {
            return;
        }
        this.render2DInternal(context, -1, -1);
    }

    public void render2DOverScreen(class_332 context, int mouseX, int mouseY) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1755 instanceof com.example.yandexmusichud.hud.HudEditScreen || mc.field_1755 instanceof com.example.yandexmusichud.hud.LyricEditorScreen) {
            return;
        }
        this.render2DInternal(context, mouseX, mouseY);
    }

    public static boolean sameKaraokeLine(LyricLine a, LyricLine b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.startMs == b.startMs && Objects.equals(a.text, b.text);
    }

    public static float computeKaraokeNextTargetY(float anchorCenterY, int primaryGlyphHeight, float baseScale) {
        int safeH = Math.max(9, primaryGlyphHeight);
        return anchorCenterY + ((float)safeH * 0.5f + 7.5f) * baseScale;
    }

    private void render2DInternal(class_332 context, int mouseX, int mouseY) {
        class_310 mc = class_310.method_1551();
        List<SubtitleBubble> activeBubbles = this.lyricsManager.getActiveBubbles();
        boolean hasLive2DBubbles = false;
        for (SubtitleBubble b : activeBubbles) {
            if (b.isLiveCaption && b.worldPos == null) {
                hasLive2DBubbles = true;
                break;
            }
        }
        if (mc.field_1724 == null && !hasLive2DBubbles) {
            return;
        }
        if (mc.field_1724 != null && mc.field_1690.field_1842 && !HudConfig.INSTANCE.subtitlesVisibleInF1) {
            return;
        }
        TrackState state = this.client.getState();
        int screenWidth = mc.method_22683().method_4486();
        int screenHeight = mc.method_22683().method_4502();
        String effectiveMode = this.lyricsManager.resolveEffectiveMode(state);
        boolean is2DMode = !"CHAT".equalsIgnoreCase(effectiveMode) && !"WORLD_3D".equalsIgnoreCase(effectiveMode) && !"WORLD_FOLLOW".equalsIgnoreCase(effectiveMode) && !"WORLD_BLOCK".equalsIgnoreCase(effectiveMode) && !"WORLD_SURFACE".equalsIgnoreCase(effectiveMode);
        if (!HudConfig.INSTANCE.subtitlesEnabled || (!is2DMode && !hasLive2DBubbles)) {
            return;
        }
        if ((!state.isActive() || "stopped".equalsIgnoreCase(state.status())) && !hasLive2DBubbles) {
            return;
        }
        long now = System.currentTimeMillis();
        long nowNs = System.nanoTime();
        float dt = this.last2DFrameTimeNs == 0L ? (1.0f / 60.0f) : Math.max(0.001f, Math.min(0.1f, (float)(nowNs - this.last2DFrameTimeNs) / 1.0E9f));
        this.last2DFrameTimeNs = nowNs;
        float dt60 = Math.min(3.0f, dt * 60.0f);

        if (mouseX >= 0 && mouseY >= 0) {
            if (this.lastMouseX >= 0.0 && this.lastMouseY >= 0.0 && (now - this.lastMouseTime) < 200L && (now - this.lastMouseTime) > 0L) {
                float rawVx = (float)(mouseX - this.lastMouseX);
                float rawVy = (float)(mouseY - this.lastMouseY);
                this.mouseVelX = this.mouseVelX * 0.4f + rawVx * 0.6f;
                this.mouseVelY = this.mouseVelY * 0.4f + rawVy * 0.6f;
            } else {
                this.mouseVelX *= (float)Math.pow(0.85, dt60);
                this.mouseVelY *= (float)Math.pow(0.85, dt60);
            }
            this.lastMouseX = mouseX;
            this.lastMouseY = mouseY;
            this.lastMouseTime = now;
        } else {
            this.lastMouseX = -1.0;
            this.lastMouseY = -1.0;
            this.mouseVelX *= (float)Math.pow(0.85, dt60);
            this.mouseVelY *= (float)Math.pow(0.85, dt60);
        }
        long currentPosMs = this.computeEffectivePosMs(state);
        boolean isLmbDown = false;
        if (mc.method_22683() != null) {
            long handle = mc.method_22683().method_4490();
            if (handle != 0L) {
                isLmbDown = org.lwjgl.glfw.GLFW.glfwGetMouseButton(handle, org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
            }
        }
        if (!isLmbDown && this.draggedBubble != null) {
            this.handleMouseRelease();
        }
        if (this.draggedBubble != null && !activeBubbles.contains(this.draggedBubble)) {
            this.handleMouseRelease();
        }
        class_327 textRenderer = mc.field_1772;
        float[] obstacleBounds = getScreenObstacleBounds(mc.field_1755, screenWidth, screenHeight);
        boolean isKaraokeMode = "KARAOKE".equalsIgnoreCase(effectiveMode);
        float trackScale = state.isActive() ? HudConfig.INSTANCE.getTrackScale(state.artist(), state.title(), 1.0f) : 1.0f;
        float baseScale = Math.max(0.25f, HudConfig.INSTANCE.subtitlesScale * trackScale);
        boolean dropEnabled2D = HudConfig.INSTANCE.subtitlesDropReactionEnabled;
        float dropEnv2D = dropEnabled2D ? AudioDropDetector.INSTANCE.getDropIntensity() : 0.0f;
        float dropFlash2D = dropEnabled2D ? AudioDropDetector.INSTANCE.getImpactFlash() : 0.0f;
        float beatPulse2D = dropEnabled2D ? AudioDropDetector.INSTANCE.getBeatPulse() : 0.0f;
        String dropStyle2D = HudConfig.INSTANCE.subtitlesDropStyle != null ? HudConfig.INSTANCE.subtitlesDropStyle : "PULSE_SHAKE";
        float dropBubbleScale2D = computeDropBubbleScale(dropEnv2D, dropFlash2D, beatPulse2D, dropStyle2D);
        String trackFont = state.isActive() ? HudConfig.INSTANCE.getTrackFont(state.artist(), state.title(), HudConfig.INSTANCE.subtitlesFont) : HudConfig.INSTANCE.subtitlesFont;
        int maxAllowedWidth = LyricLine.getMaxAllowedWidth2D(screenWidth);
        float anchorCenterX = (float)((double)screenWidth * HudConfig.INSTANCE.sub2DPositionX);
        float anchorCenterY = (float)((double)screenHeight * HudConfig.INSTANCE.sub2DPositionY);
        SubtitleBubble primaryBubble = null;
        boolean promotedPrevNext = false;
        for (SubtitleBubble bubble : activeBubbles) {
            if (bubble.worldPos != null || bubble.line == null) continue;
            List<LyricLine.SubLine> subLines = bubble.line.getSubLines(textRenderer, maxAllowedWidth, trackFont);
            int maxWidth = 0;
            for (LyricLine.SubLine sl : subLines) {
                if (sl.width() > maxWidth) {
                    maxWidth = sl.width();
                }
            }
            int glyphHeight = (Math.max(1, subLines.size()) - 1) * 12 + 9;
            if (bubble.isKaraokeSlot && !bubble.karaokeInitDone) {
                bubble.karaokeInitDone = true;
                bubble.karaokeAnimStartNanoTime = nowNs;
                bubble.karaokeExitTravelY = Math.max(14.0f, ((float)glyphHeight + 8.0f) * baseScale);
                if (isKaraokeMode && LyricsRenderer.sameKaraokeLine(bubble.line, this.lastKaraokeNextLine) && this.karaokeNextRenderedAlpha > 0.08f && !Float.isNaN(this.karaokeNextRenderedY)) {
                    bubble.promotedFromKaraokeNext = true;
                    bubble.karaokePromoteStartTopY = this.karaokeNextRenderedY;
                    bubble.karaokePromoteStartScale = Math.max(0.55f, Math.min(1.0f, this.karaokeNextRenderedScaleRatio));
                    bubble.karaokePromoteStartAlpha = Math.max(0.35f, Math.min(0.95f, this.karaokeNextRenderedAlpha));
                    promotedPrevNext = true;
                }
            }
            float overallAlpha;
            float scale;
            float drawX;
            float drawY;
            if (bubble.isKaraokeSlot) {
                boolean isMiside = "MISIDE_FALL".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesAnimation) || "MISIDE".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesAnimation) || (bubble.line.rawText != null && bubble.line.rawText.contains("<anim:miside>"));
                boolean isExplosion = bubble.isExplosionAnim();
                float p = bubble.promotedFromKaraokeNext ? bubble.getKaraokePromoteProgress(nowNs) : bubble.getKaraokeEntryProgress(nowNs);
                float animScale = bubble.getScale(now);
                float waveMod = ("WAVE_FLOAT".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesAnimation) || "PULSE_GLOW".equalsIgnoreCase(HudConfig.INSTANCE.subtitlesAnimation)) ? (animScale - 1.0f) * p : 0.0f;
                float startScale = bubble.promotedFromKaraokeNext ? bubble.karaokePromoteStartScale : 0.92f;
                float scaleMul = startScale + (1.0f - startScale) * p + waveMod;
                if (bubble.fadeOutStartSystemTimeMs < 0L) {
                    float baseActiveAlpha = bubble.getOverallAlpha(currentPosMs, now);
                    float entryAlpha = bubble.promotedFromKaraokeNext ? (bubble.karaokePromoteStartAlpha + (1.0f - bubble.karaokePromoteStartAlpha) * p) : p;
                    overallAlpha = (p < 1.0f && currentPosMs <= bubble.line.endMs) ? entryAlpha : (p < 1.0f ? Math.min(entryAlpha, baseActiveAlpha) : baseActiveAlpha);
                    bubble.karaokeFadeStartAlpha = overallAlpha;
                } else if (isExplosion || isMiside) {
                    overallAlpha = bubble.getOverallAlpha(currentPosMs, now);
                } else {
                    float exitP = bubble.getKaraokeExitProgress(nowNs);
                    float inv = 1.0f - exitP;
                    overallAlpha = bubble.karaokeFadeStartAlpha * inv * inv;
                    scaleMul *= (1.0f - 0.08f * exitP);
                }
                if (overallAlpha <= 0.005f) continue;
                scale = Math.max(0.2f, scaleMul * baseScale * dropBubbleScale2D);
                float offX = bubble.getOffsetX(now) * p;
                float breathY = (float)Math.sin((double)(now - bubble.spawnSystemTimeMs) / 520.0) * (bubble.isFastPaced ? 0.6f : 1.2f) * p;
                float targetTopY = anchorCenterY - (float)glyphHeight * 0.5f * scale;
                float entryY = bubble.promotedFromKaraokeNext
                    ? (bubble.karaokePromoteStartTopY + (targetTopY - bubble.karaokePromoteStartTopY) * p)
                    : (targetTopY + (1.0f - p) * (bubble.isFastPaced ? 6.0f : 10.0f) * baseScale);
                float exitY = (bubble.fadeOutStartSystemTimeMs > 0L && !isMiside && !isExplosion) ? (-bubble.karaokeExitTravelY * bubble.getKaraokeExitProgress(nowNs)) : 0.0f;
                drawX = anchorCenterX - (float)maxWidth * 0.5f * scale + offX;
                drawY = entryY + breathY + exitY;
            } else {
                overallAlpha = bubble.getOverallAlpha(currentPosMs, now);
                if (overallAlpha <= 0.005f) continue;
                scale = Math.max(0.2f, bubble.getScale(now) * baseScale * dropBubbleScale2D);
                float offX = bubble.getOffsetX(now);
                float offY = bubble.getOffsetY(now);
                float baseOriginX = bubble.centered2D ? (anchorCenterX - (float)maxWidth * 0.5f * scale) : bubble.screenX;
                float baseOriginY = bubble.centered2D ? (anchorCenterY - (float)glyphHeight * 0.5f * scale) : bubble.screenY;
                drawX = baseOriginX + offX;
                drawY = baseOriginY + offY + bubble.getExitOffsetY(currentPosMs);
            }
            if (primaryBubble == null || (primaryBubble.fadeOutStartSystemTimeMs >= 0L && bubble.fadeOutStartSystemTimeMs < 0L)) {
                primaryBubble = bubble;
            }
            context.method_51448().pushMatrix();
            context.method_51448().translate(drawX, drawY);
            context.method_51448().scale(scale, scale);
            this.render2DBubble(context, textRenderer, bubble, currentPosMs, overallAlpha, screenWidth, screenHeight, now, scale, drawX, drawY, obstacleBounds, mouseX, mouseY, dt60);
            context.method_51448().popMatrix();
        }
        if (!isKaraokeMode || textRenderer == null) {
            this.lastKaraokeNextLine = null;
            this.outgoingKaraokeNextLine = null;
            this.karaokeNextCurrentY = Float.NaN;
            this.karaokeNextVelY = 0.0f;
            this.karaokeNextSmoothedAnticipation = 0.0f;
            this.karaokeNextRenderedY = Float.NaN;
            this.karaokeNextRenderedAlpha = 0.0f;
        } else {
            LyricLine nextLine = this.lyricsManager.getNextLineForKaraoke(state, currentPosMs, primaryBubble != null ? primaryBubble.line : null);
            int primaryGlyphH = 9;
            if (primaryBubble != null && primaryBubble.line != null) {
                List<LyricLine.SubLine> pSub = primaryBubble.line.getSubLines(textRenderer, maxAllowedWidth, trackFont);
                primaryGlyphH = (Math.max(1, pSub.size()) - 1) * 12 + 9;
            }
            float targetNextY = LyricsRenderer.computeKaraokeNextTargetY(anchorCenterY, primaryGlyphH, baseScale);
            if (Float.isNaN(this.karaokeNextCurrentY) || Math.abs(targetNextY - this.karaokeNextCurrentY) > 120.0f) {
                this.karaokeNextCurrentY = targetNextY;
                this.karaokeNextVelY = 0.0f;
            } else {
                float[] yStep = LyricsRenderer.smoothDampLinearStep(this.karaokeNextCurrentY, targetNextY, this.karaokeNextVelY, 0.09f, 80.0f, dt);
                this.karaokeNextCurrentY = yStep[0];
                this.karaokeNextVelY = yStep[1];
            }
            if (!LyricsRenderer.sameKaraokeLine(nextLine, this.lastKaraokeNextLine)) {
                if (this.lastKaraokeNextLine != null && !promotedPrevNext && this.karaokeNextRenderedAlpha > 0.05f && !Float.isNaN(this.karaokeNextRenderedY)) {
                    this.outgoingKaraokeNextLine = this.lastKaraokeNextLine;
                    this.outgoingKaraokeNextStartNs = nowNs;
                    this.outgoingKaraokeNextStartAlpha = this.karaokeNextRenderedAlpha;
                    this.outgoingKaraokeNextY = this.karaokeNextRenderedY;
                    this.outgoingKaraokeNextScaleRatio = this.karaokeNextRenderedScaleRatio;
                } else {
                    this.outgoingKaraokeNextLine = null;
                }
                this.lastKaraokeNextLine = nextLine;
                this.karaokeNextLineChangedNs = nowNs;
                this.karaokeNextSmoothedAnticipation = 0.0f;
                if (nextLine == null) {
                    this.karaokeNextRenderedAlpha = 0.0f;
                    this.karaokeNextRenderedY = Float.NaN;
                }
            }
            if (this.outgoingKaraokeNextLine != null) {
                float outT = Math.max(0.0f, Math.min(1.0f, (float)(nowNs - this.outgoingKaraokeNextStartNs) / 2.4E8f));
                if (outT >= 1.0f) {
                    this.outgoingKaraokeNextLine = null;
                } else {
                    float outY = this.outgoingKaraokeNextY + SubtitleBubble.easeOutCubic(outT) * 5.0f * baseScale;
                    float outAlpha = this.outgoingKaraokeNextStartAlpha * (1.0f - outT) * (1.0f - outT);
                    if (outAlpha > 0.01f) {
                        this.draw2DKaraokePreviewLine(context, textRenderer, state, this.outgoingKaraokeNextLine, anchorCenterX, outY, Math.max(0.2f, baseScale * this.outgoingKaraokeNextScaleRatio), outAlpha, 0.0f, maxAllowedWidth, trackFont);
                    }
                }
            }
            if (nextLine != null && nextLine.text != null && !nextLine.text.isBlank()) {
                long msUntilStart = nextLine.startMs - currentPosMs;
                float rawAnticipation = msUntilStart <= 0L ? 1.0f : (msUntilStart >= 1200L ? 0.0f : 1.0f - (float)msUntilStart / 1200.0f);
                float antLerp = 1.0f - (float)Math.exp(-8.0 * (double)dt);
                this.karaokeNextSmoothedAnticipation += (rawAnticipation - this.karaokeNextSmoothedAnticipation) * antLerp;
                float entryDurSec = HudConfig.INSTANCE.subtitlesOneWordMode ? 0.22f : 0.42f;
                float rawT = Math.max(0.0f, Math.min(1.0f, (float)(nowNs - this.karaokeNextLineChangedNs) / (entryDurSec * 1.0E9f)));
                float easePos = SubtitleBubble.easeOutQuart(rawT);
                float easeAlpha = rawT * rawT * (3.0f - 2.0f * rawT);
                float slidePx = (HudConfig.INSTANCE.subtitlesOneWordMode ? 7.0f : 12.0f) * baseScale;
                float drawY = this.karaokeNextCurrentY + (1.0f - easePos) * slidePx;
                float nextScaleRatio = 0.80f * (0.92f + 0.08f * easePos);
                float finalAlpha = easeAlpha * (0.48f + 0.30f * this.karaokeNextSmoothedAnticipation);
                this.karaokeNextRenderedY = drawY;
                this.karaokeNextRenderedScaleRatio = nextScaleRatio;
                this.karaokeNextRenderedAlpha = finalAlpha;
                if (finalAlpha > 0.01f) {
                    this.draw2DKaraokePreviewLine(context, textRenderer, state, nextLine, anchorCenterX, drawY, Math.max(0.2f, baseScale * nextScaleRatio), finalAlpha, this.karaokeNextSmoothedAnticipation, maxAllowedWidth, trackFont);
                }
            }
        }
    }

    private void render2DBubble(class_332 context, class_327 textRenderer, SubtitleBubble bubble, long currentPosMs, float overallAlpha, int screenWidth, int screenHeight, long now, float scale, float drawOriginX, float drawOriginY, float[] obstacleBounds, int mouseX, int mouseY, float dt60) {
        LyricLine line = bubble.line;
        String text = line.text;
        TrackState state = this.client.getState();
        String trackFont = state.isActive() ? HudConfig.INSTANCE.getTrackFont(state.artist(), state.title(), HudConfig.INSTANCE.subtitlesFont) : HudConfig.INSTANCE.subtitlesFont;
        int maxAllowedWidth = LyricLine.getMaxAllowedWidth2D(screenWidth);
        List<LyricLine.SubLine> subLines = line.getSubLines(textRenderer, maxAllowedWidth, trackFont);
        Objects.requireNonNull(textRenderer);
        int fontHeight = 9;
        int lineHeight = fontHeight + 3;
        int glyphHeight = (subLines.size() - 1) * lineHeight + fontHeight;
        int maxWidth = 0;
        for (LyricLine.SubLine sl : subLines) {
            if (sl.width() <= maxWidth) continue;
            maxWidth = sl.width();
        }
        int padX = 8;
        int padY = 4;
        String animMode = HudConfig.INSTANCE.subtitlesAnimation;
        long effectivePosMs = bubble.isLiveCaption ? (now - bubble.spawnSystemTimeMs) : currentPosMs;
        if (bubble.isExplosionAnim() && bubble.fadeOutStartSystemTimeMs > 0L) {
            effectivePosMs = Math.max(effectivePosMs, line.getExplosionTriggerMs() + (now - bubble.fadeOutStartSystemTimeMs));
        }
        int screenH = screenHeight;
        float defaultFloorScreenY = (float)screenH - 4.0f;
        float defaultTargetGroundY = Math.max(10.0f, (defaultFloorScreenY - drawOriginY) / scale);
        boolean screenPresent = (obstacleBounds != null);
        if (bubble.charGroundTargetY == null || bubble.charGroundTargetY.length != text.length() || bubble.hasAdaptedToScreen != screenPresent) {
            bubble.charGroundTargetY = new float[text.length()];
            bubble.hasAdaptedToScreen = screenPresent;
            for (int l = 0; l < subLines.size(); ++l) {
                LyricLine.SubLine sl = subLines.get(l);
                int slCharX = (maxWidth - sl.width()) / 2;
                int start = Math.max(0, sl.charStart());
                int end = Math.min(text.length(), sl.charEnd());
                for (int k = start; k < end; ++k) {
                    char c = text.charAt(k);
                    String charFont = line.getCharFont(k);
                    if (charFont == null || charFont.isEmpty()) {
                        charFont = trackFont;
                    }
                    int charW = Math.round(LyricLine.measureCharWidth(textRenderer, c, charFont));
                    float approxCharScreenX = drawOriginX + ((float)slCharX + (float)charW / 2.0f) * scale;
                    float charFloorScreenY = defaultFloorScreenY;
                    if (obstacleBounds != null && drawOriginY < obstacleBounds[1] + 24.0f) {
                        if (approxCharScreenX >= obstacleBounds[0] - 2.0f && approxCharScreenX <= obstacleBounds[2] + 2.0f) {
                            charFloorScreenY = obstacleBounds[1] - 2.0f;
                        }
                    }
                    int hash = ((k * 197 + 53) ^ (text.length() * 37)) & 0x7FFFFFFF;
                    float pileOffset = (float)(hash % 5) * 0.6f;
                    float charGroundY = Math.max(10.0f, (charFloorScreenY - drawOriginY) / scale);
                    bubble.charGroundTargetY[k] = charGroundY - pileOffset;
                    slCharX += charW;
                }
            }
        }
        if (bubble.charPhysics == null || bubble.charPhysics.length != text.length()) {
            bubble.charPhysics = new SubtitleBubble.CharPhysics[text.length()];
            for (int k = 0; k < text.length(); ++k) {
                bubble.charPhysics[k] = new SubtitleBubble.CharPhysics();
            }
        }
        float targetGroundY = defaultTargetGroundY;
        if (bubble.charGroundTargetY.length > 0) {
            float sum = 0.0f;
            for (float g : bubble.charGroundTargetY) {
                sum += g;
            }
            targetGroundY = sum / (float)bubble.charGroundTargetY.length;
        }
        float maxBgFall = Math.max(0.0f, targetGroundY - (float)(glyphHeight + padY * 2));
        int textRgb = (state.isActive() ? HudConfig.INSTANCE.getTrackColor(state.artist(), state.title(), HudConfig.INSTANCE.subtitlesColor) : HudConfig.INSTANCE.subtitlesColor) & 0xFFFFFF;
        boolean hasShadow = HudConfig.INSTANCE.subtitlesTextShadow;
        int activeColor = state.isActive() ? HudConfig.INSTANCE.getTrackActiveColor(state.artist(), state.title(), HudConfig.INSTANCE.subtitlesActiveColor) : HudConfig.INSTANCE.subtitlesActiveColor;
        boolean shakeMode = "KARAOKE_SHAKE".equalsIgnoreCase(animMode) || (line.rawText != null && (line.rawText.contains("<anim:shake>") || line.rawText.contains("<anim:karaoke_shake>")));
        boolean lineSweepMode = "KARAOKE_LINE".equalsIgnoreCase(animMode) || (line.rawText != null && (line.rawText.contains("<anim:line>") || line.rawText.contains("<anim:karaoke_line>")));
        boolean blurMode = "BLUR_FOCUS".equalsIgnoreCase(animMode) || (line.rawText != null && (line.rawText.contains("<anim:blur>") || line.rawText.contains("<anim:blur_focus>")));
        boolean explosionMode = bubble.isExplosionAnim();
        boolean dropEnabled = HudConfig.INSTANCE.subtitlesDropReactionEnabled;
        float dropEnv = dropEnabled ? AudioDropDetector.INSTANCE.getDropIntensity() : 0.0f;
        float dropFlash = dropEnabled ? AudioDropDetector.INSTANCE.getImpactFlash() : 0.0f;
        float beatPulse = dropEnabled ? AudioDropDetector.INSTANCE.getBeatPulse() : 0.0f;
        String dropStyle = HudConfig.INSTANCE.subtitlesDropStyle != null ? HudConfig.INSTANCE.subtitlesDropStyle : "PULSE_SHAKE";
        int dropRgb = HudConfig.INSTANCE.subtitlesDropColor & 0xFFFFFF;
        boolean dropActiveVisual = dropEnv > 0.02f;
        boolean empEnabled = HudConfig.INSTANCE.subtitlesEmphasisEnabled && line.hasAnyEmphasis();
        int empRgb = HudConfig.INSTANCE.subtitlesEmphasisColor & 0xFFFFFF;
        String empStyle = HudConfig.INSTANCE.subtitlesEmphasisStyle != null ? HudConfig.INSTANCE.subtitlesEmphasisStyle : "UNDERLINE_BOLD";
        boolean needWordSegs = shakeMode || empEnabled || dropActiveVisual;
        if (HudConfig.INSTANCE.subtitlesBgEnabled && maxWidth > 0) {
            float bgFade = 1.0f;
            if (explosionMode) {
                long trig = line.getExplosionTriggerMs();
                if (effectivePosMs > trig) {
                    bgFade = Math.max(0.0f, 1.0f - (float)(effectivePosMs - trig) / 140.0f);
                }
            } else if ("MISIDE_FALL".equalsIgnoreCase(animMode) || line.hasMisideAnim()) {
                if (effectivePosMs > line.endMs) {
                    bgFade = Math.max(0.0f, 1.0f - (float)(effectivePosMs - line.endMs) / 220.0f);
                }
            }
            int bgA = Math.max(0, Math.min(255, Math.round(HudConfig.INSTANCE.subtitlesBgAlpha * overallAlpha * bgFade * 215.0f)));
            if (bgA > 4) {
                int bgOffY = Math.round(line.getLineAnimationOffsetY(effectivePosMs, animMode, maxBgFall));
                int radius = Math.max(0, Math.min(12, HudConfig.INSTANCE.subtitlesBgRadius));
                MusicHudRenderer.renderRoundedRect(context, -padX, -padY + bgOffY, maxWidth + padX * 2, glyphHeight + padY * 2, radius, bgA << 24 | (HudConfig.INSTANCE.subtitlesBgColor & 0xFFFFFF));
            }
        }
        float glitchEnv = shakeMode ? LyricLine.getGlitchEnvelope(now) : 0.0f;
        int glitchColor = HudConfig.INSTANCE.subtitlesGlitchColor & 0xFFFFFF;
        if (dropActiveVisual && "GLITCH_IMPACT".equalsIgnoreCase(dropStyle)) {
            float dropGlitch = Math.min(1.0f, dropFlash * 0.95f + beatPulse * dropEnv * 0.50f);
            if (dropGlitch > glitchEnv) {
                glitchEnv = dropGlitch;
                glitchColor = dropRgb;
            }
        }
        for (int lineIdx = 0; lineIdx < subLines.size(); ++lineIdx) {
            LyricLine.SubLine sl = subLines.get(lineIdx);
            int yOffset = lineIdx * lineHeight;
            int slStartX = (maxWidth - sl.width()) / 2;
            if (lineSweepMode && sl.width() > 0) {
                float sweepFrac = line.getSubLineSweepFraction(sl, effectivePosMs);
                if (sweepFrac > 0.01f) {
                    int barW = Math.max(1, Math.round((float)sl.width() * sweepFrac));
                    int barA = Math.max(10, Math.min(255, (int)(overallAlpha * 0.72f * 255.0f)));
                    context.method_25294(slStartX, yOffset + fontHeight + 1, slStartX + barW, yOffset + fontHeight + 2, barA << 24 | activeColor & 0xFFFFFF);
                }
            }
            List<LyricLine.WordSeg> segs = needWordSegs ? line.getWordSegments(sl, textRenderer, trackFont) : List.of();
            if (segs.isEmpty()) {
                segs = List.of(new LyricLine.WordSeg(-1, sl.charStart(), sl.charEnd(), 0, sl.width()));
            }
            for (LyricLine.WordSeg seg : segs) {
                int charX = slStartX + seg.xStart();
                int start = Math.max(0, seg.charStart());
                int end = Math.min(text.length(), seg.charEnd());
                boolean segWordActive = needWordSegs && line.isSegmentActive(start, end, effectivePosMs);
                boolean activeSeg = shakeMode && segWordActive;
                byte segEmp = empEnabled ? line.getMaxEmphasisInRange(start, end) : 0;
                boolean segDropHit = dropActiveVisual && (segWordActive || segs.size() == 1);
                float speedMul = activeSeg ? Math.max(1.0f, HudConfig.INSTANCE.subtitlesActiveShakeMultiplier) : 1.0f;
                float shakeX = shakeMode ? line.getWordShakeX(seg.wordIndex(), now, speedMul) : 0.0f;
                float shakeY = shakeMode ? line.getWordShakeY(seg.wordIndex(), now, speedMul) : 0.0f;
                float rotation = shakeMode ? line.getWordRotation(seg.wordIndex(), now, speedMul) : 0.0f;
                if (segDropHit && "PULSE_SHAKE".equalsIgnoreCase(dropStyle)) {
                    long dBucket = now / 45L;
                    float amp = 1.2f * dropEnv + 1.8f * dropFlash;
                    shakeX += (LyricLine.hash01(dBucket * 131L + (long)seg.wordIndex() * 31L + 5L) * 2.0f - 1.0f) * amp;
                    shakeY += (LyricLine.hash01(dBucket * 197L + (long)seg.wordIndex() * 47L + 11L) * 2.0f - 1.0f) * amp * 0.85f;
                    rotation += (LyricLine.hash01(dBucket * 263L + (long)seg.wordIndex() * 61L + 17L) * 2.0f - 1.0f) * (3.5f * dropFlash + 1.4f * beatPulse * dropEnv);
                }
                float wordScale = 1.0f;
                if (segEmp > 0 && isEmphasisScalePop(empStyle)) {
                    wordScale = (segEmp >= 2 ? 1.14f : 1.09f) + (segWordActive ? 0.04f : 0.0f);
                }
                if (segDropHit) {
                    wordScale = Math.max(wordScale, 1.0f + dropEnv * 0.05f + dropFlash * 0.07f);
                }
                float segCenterX = (float)(slStartX + seg.xStart()) + (float)(seg.xEnd() - seg.xStart()) * 0.5f;
                float segCenterY = (float)yOffset + 4.5f;
                boolean segTransformed = Math.abs(shakeX) > 0.005f || Math.abs(shakeY) > 0.005f || Math.abs(rotation) > 0.01f || Math.abs(wordScale - 1.0f) > 0.002f;
                if (segTransformed) {
                    context.method_51448().pushMatrix();
                    context.method_51448().translate(segCenterX + shakeX, segCenterY + shakeY);
                    if (Math.abs(rotation) > 0.01f) {
                        context.method_51448().rotate((float)Math.toRadians(rotation));
                    }
                    if (Math.abs(wordScale - 1.0f) > 0.002f) {
                        context.method_51448().scale(wordScale, wordScale);
                    }
                    context.method_51448().translate(-segCenterX, -segCenterY);
                }
                if (seg.xEnd() > seg.xStart()) {
                    if (segDropHit) {
                        int dAlpha = Math.max(8, Math.min(255, (int)(overallAlpha * (0.45f + 0.55f * dropEnv) * 255.0f)));
                        int thickness = dropFlash > 0.30f ? 2 : 1;
                        int ux0 = slStartX + seg.xStart();
                        int ux1 = slStartX + seg.xEnd();
                        int uy0 = yOffset + fontHeight + 1;
                        context.method_25294(ux0, uy0, ux1, uy0 + thickness, dAlpha << 24 | dropRgb);
                    } else if (shakeMode && HudConfig.INSTANCE.subtitlesUnderlineEnabled && activeSeg) {
                        int underAlpha = (int)(line.getCharAlpha(start, effectivePosMs) * overallAlpha * 255.0f);
                        if (underAlpha > 8) {
                            int underRgb = (HudConfig.INSTANCE.subtitlesUnderlineColor == 0x00E5FF ? activeColor : HudConfig.INSTANCE.subtitlesUnderlineColor) & 0xFFFFFF;
                            int thickness = Math.max(1, (int)Math.ceil(HudConfig.INSTANCE.subtitlesUnderlineThickness));
                            int ux0 = slStartX + seg.xStart();
                            int ux1 = slStartX + seg.xEnd();
                            int uy0 = yOffset + fontHeight + 1;
                            context.method_25294(ux0, uy0, ux1, uy0 + thickness, Math.min(255, underAlpha) << 24 | underRgb);
                        }
                    } else if (segEmp > 0 && isEmphasisUnderline(empStyle)) {
                        float baseAlpha = (segWordActive || line.isCharPronounced(start, effectivePosMs)) ? 1.0f : 0.72f;
                        int empAlpha = Math.max(8, Math.min(255, (int)(baseAlpha * overallAlpha * 255.0f)));
                        int thickness = segEmp >= 2 ? 2 : 1;
                        int ux0 = slStartX + seg.xStart();
                        int ux1 = slStartX + seg.xEnd();
                        int uy0 = yOffset + fontHeight + 1;
                        context.method_25294(ux0, uy0, ux1, uy0 + thickness, empAlpha << 24 | empRgb);
                    }
                }
                for (int i = start; i < end; ++i) {
                    char c = text.charAt(i);
                    String charFont = line.getCharFont(i);
                    if (charFont == null || charFont.isEmpty()) {
                        charFont = trackFont;
                    }
                    boolean isCustom = CustomFontManager.isCustomFont(charFont);
                    boolean isDefaultFont = !isCustom && (charFont == null || charFont.isEmpty() || "default".equalsIgnoreCase(charFont) || "minecraft:default".equalsIgnoreCase(charFont) || "minecraft".equalsIgnoreCase(charFont));
                    boolean isRuneFont = !isCustom && (charFont != null && (charFont.contains("alt") || charFont.contains("illager")));
                    String renderStr = isRuneFont ? transliterateForRune(c) : singleCharString(c);
                    if (renderStr.isEmpty()) {
                        renderStr = " ";
                    }
                    CustomFontManager.CustomGlyph customGlyph = isCustom ? CustomFontManager.getGlyph(charFont, c) : null;
                    net.minecraft.class_5250 charComp = null;
                    int charW;
                    if (isCustom) {
                        charW = customGlyph != null ? Math.max(1, Math.round(customGlyph.advance)) : 6;
                    } else if (isDefaultFont) {
                        charW = textRenderer.method_1727(renderStr);
                    } else {
                        String fontName = charFont.trim();
                        charComp = getCachedStyledChar(fontName, renderStr);
                        charW = textRenderer.method_27525(charComp);
                    }
                    float charAlpha = line.getCharAlpha(i, effectivePosMs);
                    float finalAlpha = charAlpha * overallAlpha;
                    if (finalAlpha > 0.005f) {
                        int charPosInLine = i - start;
                        int lineLength = Math.max(1, end - start);
                        float line2DGroundOffset = (float)(subLines.size() - 1 - lineIdx) * 11.0f;
                        float charTargetGround = (bubble.charGroundTargetY != null && i < bubble.charGroundTargetY.length ? bubble.charGroundTargetY[i] : targetGroundY) - line2DGroundOffset;
                        float maxCharFall = Math.max(0.0f, charTargetGround - (float)fontHeight - (float)yOffset);
                        float charAnimY = line.getCharAnimationOffsetY(i, effectivePosMs, now, animMode, maxCharFall);
                        float scatterX = line.getCharScatterX(i, effectivePosMs, animMode, lineIdx, subLines.size(), charPosInLine, lineLength, maxCharFall);
                        int color = line.getCharColor(i, effectivePosMs, now, animMode, textRgb, finalAlpha, activeColor);
                        boolean manualColor = line.getRawCharColor(i) != -1;
                        byte charEmp = empEnabled ? line.getCharEmphasis(i) : 0;
                        if (charEmp > 0 && !manualColor) {
                            boolean charAct = line.isCharActive(i, effectivePosMs);
                            boolean charPron = line.isCharPronounced(i, effectivePosMs);
                            color = applyEmphasisColor(color, empRgb, charEmp, charAct, charPron);
                        }
                        if (dropActiveVisual && !manualColor) {
                            color = applyDropColor(color, dropRgb, segDropHit ? dropEnv : dropEnv * 0.42f, segDropHit ? dropFlash : dropFlash * 0.25f);
                        }
                        int baseY = (int)((float)yOffset + charAnimY);
                        int drawCharX = charX + (int)scatterX;

                        SubtitleBubble.CharPhysics cp = bubble.charPhysics[i];
                        float baseCharCenterX = drawOriginX + ((float)drawCharX + (float)charW / 2.0f) * scale;
                        float baseCharCenterY = drawOriginY + ((float)baseY + (float)fontHeight / 2.0f) * scale;
                        float curCharScreenX = baseCharCenterX + cp.extraX * scale;
                        float curCharScreenY = baseCharCenterY + cp.extraY * scale;

                        boolean isDraggingThis = (this.draggedBubble == bubble && this.draggedCharIndex == i);
                        if (isDraggingThis) {
                            cp.isDragging = true;
                            cp.touched = true;
                            float targetScreenX = (float)mouseX - this.dragGrabOffsetX;
                            float targetScreenY = (float)mouseY - this.dragGrabOffsetY;
                            cp.extraX = (targetScreenX - baseCharCenterX) / scale;
                            cp.extraY = (targetScreenY - baseCharCenterY) / scale;
                            cp.velX = Math.max(-14.0f, Math.min(14.0f, this.mouseVelX));
                            cp.velY = Math.max(-14.0f, Math.min(14.0f, this.mouseVelY));
                            cp.rot = 0.0f;
                            cp.rotVel = 0.0f;
                            bubble.lastInteractionTimeMs = now;
                            if (obstacleBounds != null) {
                                if (targetScreenY < obstacleBounds[1] + 16.0f && targetScreenX >= obstacleBounds[0] - 2.0f && targetScreenX <= obstacleBounds[2] + 2.0f) {
                                    cp.fellOff = false;
                                } else {
                                    cp.fellOff = true;
                                }
                            }
                        } else if (cp.touched || cp.velX != 0.0f || cp.velY != 0.0f || cp.extraX != 0.0f || cp.extraY != 0.0f) {
                            cp.extraX += (cp.velX / scale) * dt60;
                            cp.extraY += (cp.velY / scale) * dt60;
                            cp.velY += 0.42f * dt60;
                            cp.velX *= (float)Math.pow(0.88, dt60);
                            cp.rot = 0.0f;
                            cp.rotVel = 0.0f;

                            curCharScreenX = baseCharCenterX + cp.extraX * scale;
                            float targetScreenFloor = (float)screenH - 4.0f;
                            if (obstacleBounds != null && drawOriginY < obstacleBounds[1] + 24.0f) {
                                if (!cp.fellOff && curCharScreenX >= obstacleBounds[0] - 2.0f && curCharScreenX <= obstacleBounds[2] + 2.0f) {
                                    targetScreenFloor = obstacleBounds[1] - 2.0f;
                                } else {
                                    cp.fellOff = true;
                                }
                            }

                            float localFloorY = (targetScreenFloor - drawOriginY) / scale - line2DGroundOffset;
                            float maxAllowedLocalY = localFloorY - (float)fontHeight;
                            float currentLocalY = (float)yOffset + charAnimY + cp.extraY;
                            if (currentLocalY >= maxAllowedLocalY) {
                                float pen = currentLocalY - maxAllowedLocalY;
                                cp.extraY -= pen;
                                if (cp.velY > 0.0f) {
                                    if (cp.velY > 1.4f) {
                                        cp.velY = -cp.velY * 0.25f;
                                    } else {
                                        cp.velY = 0.0f;
                                    }
                                }
                                cp.velX *= (float)Math.pow(0.82, dt60);
                                if (Math.abs(cp.velX) < 0.03f) cp.velX = 0.0f;
                                if (Math.abs(cp.velY) < 0.03f) cp.velY = 0.0f;
                            }

                            if (curCharScreenX < 4.0f) {
                                cp.extraX += (4.0f - curCharScreenX) / scale;
                                cp.velX = Math.abs(cp.velX) * 0.5f;
                            } else if (curCharScreenX > (float)screenWidth - 4.0f) {
                                cp.extraX -= (curCharScreenX - ((float)screenWidth - 4.0f)) / scale;
                                cp.velX = -Math.abs(cp.velX) * 0.5f;
                            }
                        }

                        float renderCharX = (float)drawCharX + cp.extraX;
                        float renderCharY = (float)baseY + cp.extraY;
                        if (glitchEnv > 0.0f) {
                            renderCharX += LyricLine.getGlitchJitter(i, now);
                            color = LyricLine.blendTo(color, glitchColor, glitchEnv * 0.55f);
                        }
                        int shadowAlpha = (int)(finalAlpha * 155.0f);
                        int shadowColor = shadowAlpha << 24 | 0x05060A;
                        float blurVal = line.getCharBlur(i, effectivePosMs, now, animMode);
                        if (blurMode && bubble.fadeOutStartSystemTimeMs > 0L) {
                            float fadeBlur = Math.min(1.0f, (float)(now - bubble.fadeOutStartSystemTimeMs) / (float)Math.max(120L, bubble.fadeOutDurationMs));
                            blurVal = Math.max(blurVal, fadeBlur * fadeBlur);
                        }
                        boolean charBold = (charEmp > 0 && isEmphasisBold(empStyle)) || segDropHit;
                        boolean charGlow = (charEmp > 0 && isEmphasisGlow(empStyle)) || (segDropHit && "COLOR_GLOW".equalsIgnoreCase(dropStyle));
                        int cAlpha = color >>> 24 & 0xFF;
                        int boldColor = Math.max(4, Math.round((float)cAlpha * 0.80f)) << 24 | (color & 0xFFFFFF);
                        int glowRgb = segDropHit ? dropRgb : empRgb;
                        int glowColor = Math.max(4, Math.round((float)cAlpha * (segDropHit ? (0.28f + 0.14f * beatPulse) : 0.22f))) << 24 | glowRgb;

                        int rx = Math.round(renderCharX);
                        int ry = Math.round(renderCharY);
                        float spinDeg = explosionMode ? line.getCharRandomYaw(i, effectivePosMs, animMode, lineIdx, subLines.size(), charPosInLine, lineLength, maxCharFall) * 0.55f : 0.0f;
                        boolean charSpin = explosionMode && Math.abs(spinDeg) > 0.5f;
                        if (charSpin) {
                            float cx = renderCharX + (float)charW * 0.5f;
                            float cy = renderCharY + (float)fontHeight * 0.5f;
                            context.method_51448().pushMatrix();
                            context.method_51448().translate(cx, cy);
                            context.method_51448().rotate((float)Math.toRadians(spinDeg));
                            context.method_51448().translate(-cx, -cy);
                        }
                        if (hasShadow && shadowAlpha > 0) {
                            drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, rx + 1, ry + 1, shadowColor);
                        }
                        if (charGlow && !Character.isWhitespace(c)) {
                            drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, rx - 1, ry, glowColor);
                            drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, rx + 1, ry, glowColor);
                        }
                        drawGlyphBlurred2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, rx, ry, color, blurVal);
                        if (charBold && !Character.isWhitespace(c)) {
                            context.method_51448().pushMatrix();
                            context.method_51448().translate(0.55f, 0.0f);
                            drawGlyphBlurred2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, rx, ry, boldColor, blurVal);
                            context.method_51448().popMatrix();
                        }
                        if ((activeSeg && HudConfig.INSTANCE.subtitlesChromaEnabled) || (segDropHit && (dropFlash > 0.22f || "GLITCH_IMPACT".equalsIgnoreCase(dropStyle)))) {
                            float chroma = LyricLine.getChromaOffset(i, now);
                            if (segDropHit && chroma < 0.8f) {
                                chroma = Math.max(chroma, 1.1f * (0.4f + dropFlash));
                            }
                            if (chroma > 0.1f) {
                                int chromaAlpha = Math.max(8, Math.min(255, (int)(finalAlpha * 255.0f * 0.9f)));
                                drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, Math.round(renderCharX + chroma), ry, chromaAlpha << 24 | 0xFF0000);
                                drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, Math.round(renderCharX - chroma), ry, chromaAlpha << 24 | 0x00A9FF);
                            }
                        }
                        if (glitchEnv > 0.05f) {
                            int ghostAlpha = Math.max(8, Math.min(255, (int)(finalAlpha * 255.0f * 0.45f)));
                            int ghostRx = Math.round(renderCharX - LyricLine.getGlitchJitter(i, now) * 0.8f) + 1;
                            drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, ghostRx, ry, ghostAlpha << 24 | glitchColor);
                        }
                        if (charSpin) {
                            context.method_51448().popMatrix();
                        }
                    }
                    charX += charW;
                }
                if (segTransformed) {
                    context.method_51448().popMatrix();
                }
            }
        }
    }

    private void draw2DKaraokePreviewLine(class_332 context, class_327 textRenderer, TrackState state, LyricLine previewLine, float centerX, float drawY, float nextScale, float finalAlpha, float anticipation, int maxAllowedWidth, String trackFont) {
        List<LyricLine.SubLine> nextSubLines = previewLine.getSubLines(textRenderer, maxAllowedWidth, trackFont);
        if (nextSubLines.isEmpty()) {
            return;
        }
        int lineHeight = 12;
        int maxWidth = 0;
        for (LyricLine.SubLine sl : nextSubLines) {
            if (sl.width() > maxWidth) {
                maxWidth = sl.width();
            }
        }
        int textRgb = (state.isActive() ? HudConfig.INSTANCE.getTrackColor(state.artist(), state.title(), HudConfig.INSTANCE.subtitlesColor) : HudConfig.INSTANCE.subtitlesColor) & 0xFFFFFF;
        int nextRgb = LyricLine.blendTo(0xFF000000 | textRgb, 0x94A3B8, 0.30f * (1.0f - anticipation)) & 0xFFFFFF;
        int alphaInt = Math.max(8, Math.min(255, (int)(finalAlpha * 255.0f)));
        int nextColor = alphaInt << 24 | nextRgb;
        int shadowAlpha = Math.max(4, (int)(finalAlpha * 140.0f));
        int shadowColor = shadowAlpha << 24 | 0x05060A;
        boolean hasShadow = HudConfig.INSTANCE.subtitlesTextShadow;

        context.method_51448().pushMatrix();
        context.method_51448().translate(centerX - (float)maxWidth * 0.5f * nextScale, drawY);
        context.method_51448().scale(nextScale, nextScale);
        if (HudConfig.INSTANCE.subtitlesBgEnabled) {
            int bgA = Math.max(6, Math.min(255, (int)(HudConfig.INSTANCE.subtitlesBgAlpha * finalAlpha * 170.0f)));
            int bgH = (nextSubLines.size() - 1) * lineHeight + 9;
            MusicHudRenderer.renderRoundedRect(context, -6, -3, maxWidth + 12, bgH + 6, Math.max(0, Math.min(12, HudConfig.INSTANCE.subtitlesBgRadius)), bgA << 24 | (HudConfig.INSTANCE.subtitlesBgColor & 0xFFFFFF));
        }
        String text = previewLine.text;
        for (int lineIdx = 0; lineIdx < nextSubLines.size(); ++lineIdx) {
            LyricLine.SubLine sl = nextSubLines.get(lineIdx);
            int yOff = lineIdx * lineHeight;
            int charX = (maxWidth - sl.width()) / 2;
            int start = Math.max(0, sl.charStart());
            int end = Math.min(text.length(), sl.charEnd());
            for (int i = start; i < end; ++i) {
                char c = text.charAt(i);
                String charFont = previewLine.getCharFont(i);
                if (charFont == null || charFont.isEmpty()) {
                    charFont = trackFont;
                }
                boolean isCustom = CustomFontManager.isCustomFont(charFont);
                boolean isDefaultFont = !isCustom && (charFont == null || charFont.isEmpty() || "default".equalsIgnoreCase(charFont) || "minecraft:default".equalsIgnoreCase(charFont) || "minecraft".equalsIgnoreCase(charFont));
                boolean isRuneFont = !isCustom && (charFont != null && (charFont.contains("alt") || charFont.contains("illager")));
                String renderStr = isRuneFont ? transliterateForRune(c) : singleCharString(c);
                if (renderStr.isEmpty()) {
                    renderStr = " ";
                }
                CustomFontManager.CustomGlyph customGlyph = isCustom ? CustomFontManager.getGlyph(charFont, c) : null;
                net.minecraft.class_5250 charComp = null;
                int charW;
                if (isCustom) {
                    charW = customGlyph != null ? Math.max(1, Math.round(customGlyph.advance)) : 6;
                } else if (isDefaultFont) {
                    charW = textRenderer.method_1727(renderStr);
                } else {
                    charComp = getCachedStyledChar(charFont.trim(), renderStr);
                    charW = textRenderer.method_27525(charComp);
                }
                int previewColor = nextColor;
                if (HudConfig.INSTANCE.subtitlesEmphasisEnabled && previewLine.getCharEmphasis(i) > 0 && previewLine.getRawCharColor(i) == -1) {
                    previewColor = LyricLine.blendTo(nextColor, HudConfig.INSTANCE.subtitlesEmphasisColor & 0xFFFFFF, 0.42f);
                }
                if (hasShadow) {
                    drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, charX + 1, yOff + 1, shadowColor);
                }
                drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, charX, yOff, previewColor);
                charX += charW;
            }
        }
        context.method_51448().popMatrix();
    }

    private static void drawQuad3D(Matrix4f matrix, class_4597 consumers, float x, float y, float z, float w, float h, int r, int g, int b, int a) {
        class_1921 layer = class_12249.method_76001();
        class_4588 buffer = consumers.method_73477(layer);
        buffer.method_22918((Matrix4fc)matrix, x, y, z).method_1336(r, g, b, a).method_60803(0xF000F0);
        buffer.method_22918((Matrix4fc)matrix, x + w, y, z).method_1336(r, g, b, a).method_60803(0xF000F0);
        buffer.method_22918((Matrix4fc)matrix, x + w, y + h, z).method_1336(r, g, b, a).method_60803(0xF000F0);
        buffer.method_22918((Matrix4fc)matrix, x, y + h, z).method_1336(r, g, b, a).method_60803(0xF000F0);
    }

    private static void drawSingleGlyph3D(Matrix4f matrix, class_4597 consumers, class_327 textRenderer, boolean isCustom, boolean isDefaultFont, CustomFontManager.CustomGlyph customGlyph, net.minecraft.class_5250 charComp, String renderStr, float x, float y, float z, int argb, boolean seeThrough, class_327.class_6415 layerType, int light) {
        if (isCustom) {
            CustomFontManager.drawGlyph3D(matrix, consumers, customGlyph, x, y, z, argb, seeThrough, light);
        } else if (isDefaultFont) {
            textRenderer.method_27521(renderStr, x, y, argb, false, matrix, consumers, layerType, 0, light);
        } else {
            textRenderer.method_27522(charComp, x, y, argb, false, matrix, consumers, layerType, 0, light);
        }
    }

    private static void drawGlyphBlurred3D(Matrix4f matrix, class_4597 consumers, class_327 textRenderer, boolean isCustom, boolean isDefaultFont, CustomFontManager.CustomGlyph customGlyph, net.minecraft.class_5250 charComp, String renderStr, float x, float y, float z, int argb, boolean seeThrough, class_327.class_6415 layerType, int light, float rawBlur) {
        float blur = Math.min(1.0f, Math.max(0.0f, rawBlur) * Math.max(0.0f, HudConfig.INSTANCE.subtitlesBlurStrength));
        if (blur <= 0.05f) {
            drawSingleGlyph3D(matrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, x, y, z, argb, seeThrough, layerType, light);
            return;
        }
        int alpha = argb >>> 24 & 0xFF;
        int rgb = argb & 0xFFFFFF;
        float spread = Math.min(5.0f, blur * 3.2f);
        int blurAlpha = Math.max(2, (int)((float)alpha * 0.38f));
        int blurColor = blurAlpha << 24 | rgb;
        drawSingleGlyph3D(matrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, x, y - spread, z, blurColor, seeThrough, layerType, light);
        drawSingleGlyph3D(matrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, x, y + spread, z, blurColor, seeThrough, layerType, light);
        drawSingleGlyph3D(matrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, x - spread, y, z, blurColor, seeThrough, layerType, light);
        drawSingleGlyph3D(matrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, x + spread, y, z, blurColor, seeThrough, layerType, light);
        int centerAlpha = Math.max(2, (int)((float)alpha * (1.0f - blur * 0.55f)));
        drawSingleGlyph3D(matrix, consumers, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, x, y, z, centerAlpha << 24 | rgb, seeThrough, layerType, light);
    }

    private static void drawSingleGlyph2D(class_332 context, class_327 textRenderer, boolean isCustom, boolean isDefaultFont, CustomFontManager.CustomGlyph customGlyph, net.minecraft.class_5250 charComp, String renderStr, int x, int y, int argb) {
        if (isCustom) {
            CustomFontManager.drawGlyph2D(context, customGlyph, x, y, argb);
        } else if (isDefaultFont) {
            context.method_51433(textRenderer, renderStr, x, y, argb, false);
        } else {
            context.method_51439(textRenderer, charComp, x, y, argb, false);
        }
    }

    private static void drawGlyphBlurred2D(class_332 context, class_327 textRenderer, boolean isCustom, boolean isDefaultFont, CustomFontManager.CustomGlyph customGlyph, net.minecraft.class_5250 charComp, String renderStr, int x, int y, int argb, float rawBlur) {
        float blur = Math.min(1.0f, Math.max(0.0f, rawBlur) * Math.max(0.0f, HudConfig.INSTANCE.subtitlesBlurStrength));
        if (blur <= 0.05f) {
            drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, x, y, argb);
            return;
        }
        int alpha = argb >>> 24 & 0xFF;
        int rgb = argb & 0xFFFFFF;
        float spread = Math.min(5.0f, blur * 3.2f);
        int blurAlpha = Math.max(2, (int)((float)alpha * 0.38f));
        int blurColor = blurAlpha << 24 | rgb;
        drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, x, Math.round((float)y - spread), blurColor);
        drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, x, Math.round((float)y + spread), blurColor);
        drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, Math.round((float)x - spread), y, blurColor);
        drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, Math.round((float)x + spread), y, blurColor);
        int centerAlpha = Math.max(2, (int)((float)alpha * (1.0f - blur * 0.55f)));
        drawSingleGlyph2D(context, textRenderer, isCustom, isDefaultFont, customGlyph, charComp, renderStr, x, y, centerAlpha << 24 | rgb);
    }

    public boolean handleMousePress(double mouseX, double mouseY) {
        long now = System.currentTimeMillis();
        class_310 mc = class_310.method_1551();
        if (mc == null) return false;
        TrackState state = this.client.getState();
        long currentPosMs = this.computeEffectivePosMs(state);
        class_327 textRenderer = mc.field_1772;
        if (textRenderer == null) return false;
        int screenWidth = mc.method_22683().method_4486();
        int screenHeight = mc.method_22683().method_4502();
        float anchorCenterX = (float)((double)screenWidth * HudConfig.INSTANCE.sub2DPositionX);
        float anchorCenterY = (float)((double)screenHeight * HudConfig.INSTANCE.sub2DPositionY);
        String animMode = HudConfig.INSTANCE.subtitlesAnimation;

        SubtitleBubble bestBubble = null;
        int bestCharIndex = -1;
        float bestDistSq = Float.MAX_VALUE;
        float bestGrabOffsetX = 0.0f;
        float bestGrabOffsetY = 0.0f;

        for (SubtitleBubble bubble : this.lyricsManager.getActiveBubbles()) {
            if (bubble.worldPos != null || bubble.charPhysics == null) continue;
            float overallAlpha = bubble.getOverallAlpha(currentPosMs, now);
            if (overallAlpha <= 0.005f) continue;
            float trackScale = state.isActive() ? HudConfig.INSTANCE.getTrackScale(state.artist(), state.title(), 1.0f) : 1.0f;
            float scale = Math.max(0.2f, bubble.getScale(now) * HudConfig.INSTANCE.subtitlesScale * trackScale);
            float offX = bubble.getOffsetX(now);
            float offY = bubble.getOffsetY(now);
            LyricLine line = bubble.line;
            if (line == null || line.text == null) continue;
            String trackFont = state.isActive() ? HudConfig.INSTANCE.getTrackFont(state.artist(), state.title(), HudConfig.INSTANCE.subtitlesFont) : HudConfig.INSTANCE.subtitlesFont;
            int maxAllowedWidth = LyricLine.getMaxAllowedWidth2D(screenWidth);
            List<LyricLine.SubLine> subLines = line.getSubLines(textRenderer, maxAllowedWidth, trackFont);
            int fontHeight = 9;
            int lineHeight = fontHeight + 3;
            int glyphHeight = (Math.max(1, subLines.size()) - 1) * lineHeight + fontHeight;
            int maxWidth = 0;
            for (LyricLine.SubLine sl : subLines) {
                if (sl.width() > maxWidth) maxWidth = sl.width();
            }
            float baseOriginX = bubble.centered2D ? (anchorCenterX - (float)maxWidth * 0.5f * scale) : bubble.screenX;
            float baseOriginY = bubble.centered2D ? (anchorCenterY - (float)glyphHeight * 0.5f * scale) : bubble.screenY;
            float originX = baseOriginX + offX;
            float originY = baseOriginY + offY + bubble.getExitOffsetY(currentPosMs);
            long effectivePosMs = bubble.isLiveCaption ? (now - bubble.spawnSystemTimeMs) : currentPosMs;

            for (int lineIdx = 0; lineIdx < subLines.size(); ++lineIdx) {
                LyricLine.SubLine sl = subLines.get(lineIdx);
                int yOffset = lineIdx * lineHeight;
                int charX = (maxWidth - sl.width()) / 2;
                int start = Math.max(0, sl.charStart());
                int end = Math.min(line.text.length(), sl.charEnd());
                for (int i = start; i < end; ++i) {
                    if (i >= bubble.charPhysics.length) break;
                    char c = line.text.charAt(i);
                    String charFont = line.getCharFont(i);
                    if (charFont == null || charFont.isEmpty()) {
                        charFont = trackFont;
                    }
                    int charW = Math.round(LyricLine.measureCharWidth(textRenderer, c, charFont));
                    SubtitleBubble.CharPhysics cp = bubble.charPhysics[i];
                    int charPosInLine = i - start;
                    int lineLength = Math.max(1, end - start);
                    float line2DGroundOffset = (float)(subLines.size() - 1 - lineIdx) * 11.0f;
                    float charTargetGround = (bubble.charGroundTargetY != null && i < bubble.charGroundTargetY.length ? bubble.charGroundTargetY[i] : 200.0f) - line2DGroundOffset;
                    float maxCharFall = Math.max(0.0f, charTargetGround - (float)fontHeight - (float)yOffset);
                    float charAnimY = line.getCharAnimationOffsetY(i, effectivePosMs, now, animMode, maxCharFall);
                    float scatterX = line.getCharScatterX(i, effectivePosMs, animMode, lineIdx, subLines.size(), charPosInLine, lineLength, maxCharFall);

                    float baseCharCenterX = originX + ((float)charX + scatterX + (float)charW / 2.0f) * scale;
                    float baseCharCenterY = originY + ((float)yOffset + charAnimY + (float)fontHeight / 2.0f) * scale;
                    float curCharScreenX = baseCharCenterX + cp.extraX * scale;
                    float curCharScreenY = baseCharCenterY + cp.extraY * scale;

                    float dx = (float)mouseX - curCharScreenX;
                    float dy = (float)mouseY - curCharScreenY;
                    float distSq = dx * dx + dy * dy;
                    float hitRadius = Math.max(14.0f, ((float)charW + 6.0f) * scale);
                    if (distSq <= hitRadius * hitRadius && distSq < bestDistSq) {
                        if (line.isCharPronounced(i, effectivePosMs)) {
                            bestDistSq = distSq;
                            bestBubble = bubble;
                            bestCharIndex = i;
                            bestGrabOffsetX = dx;
                            bestGrabOffsetY = dy;
                        }
                    }
                    charX += charW;
                }
            }
        }

        if (bestBubble != null && bestCharIndex >= 0) {
            this.draggedBubble = bestBubble;
            this.draggedCharIndex = bestCharIndex;
            this.dragGrabOffsetX = bestGrabOffsetX;
            this.dragGrabOffsetY = bestGrabOffsetY;
            SubtitleBubble.CharPhysics cp = bestBubble.charPhysics[bestCharIndex];
            cp.isDragging = true;
            cp.touched = true;
            cp.velX = 0.0f;
            cp.velY = 0.0f;
            cp.rot = 0.0f;
            cp.rotVel = 0.0f;
            bestBubble.lastInteractionTimeMs = now;
            return true;
        }
        return false;
    }

    public void handleMouseRelease() {
        if (this.draggedBubble != null && this.draggedCharIndex >= 0) {
            if (this.draggedBubble.charPhysics != null && this.draggedCharIndex < this.draggedBubble.charPhysics.length) {
                SubtitleBubble.CharPhysics cp = this.draggedBubble.charPhysics[this.draggedCharIndex];
                if (cp != null) {
                    cp.isDragging = false;
                    cp.velX = Math.max(-14.0f, Math.min(14.0f, this.mouseVelX));
                    cp.velY = Math.max(-14.0f, Math.min(14.0f, this.mouseVelY));
                    cp.rot = 0.0f;
                    cp.rotVel = 0.0f;
                }
            }
        }
        this.draggedBubble = null;
        this.draggedCharIndex = -1;
    }

    public void handleMouseClick(double mouseX, double mouseY) {
        this.handleMousePress(mouseX, mouseY);
    }

    public static String transliterateForRune(char c) {
        return switch (c) {
            case '\u0430', '\u0410' -> "a";
            case '\u0431', '\u0411' -> "b";
            case '\u0432', '\u0412' -> "v";
            case '\u0433', '\u0413' -> "g";
            case '\u0434', '\u0414' -> "d";
            case '\u0435', '\u0415', '\u0451', '\u0401', '\u044d', '\u042d' -> "e";
            case '\u0436', '\u0416' -> "zh";
            case '\u0437', '\u0417' -> "z";
            case '\u0438', '\u0418', '\u0439', '\u0419' -> "i";
            case '\u043a', '\u041a' -> "k";
            case '\u043b', '\u041b' -> "l";
            case '\u043c', '\u041c' -> "m";
            case '\u043d', '\u041d' -> "n";
            case '\u043e', '\u041e' -> "o";
            case '\u043f', '\u041f' -> "p";
            case '\u0440', '\u0420' -> "r";
            case '\u0441', '\u0421' -> "s";
            case '\u0442', '\u0422' -> "t";
            case '\u0443', '\u0423' -> "u";
            case '\u0444', '\u0424' -> "f";
            case '\u0445', '\u0425' -> "kh";
            case '\u0446', '\u0426' -> "ts";
            case '\u0447', '\u0427' -> "ch";
            case '\u0448', '\u0428' -> "sh";
            case '\u0449', '\u0429' -> "sch";
            case '\u044a', '\u042a', '\u044c', '\u042c' -> "";
            case '\u044b', '\u042b' -> "y";
            case '\u044e', '\u042e' -> "yu";
            case '\u044f', '\u042f' -> "ya";
            default -> String.valueOf(c);
        };
    }
}

