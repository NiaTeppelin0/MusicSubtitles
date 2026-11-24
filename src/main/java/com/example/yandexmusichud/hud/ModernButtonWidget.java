package com.example.yandexmusichud.hud;

import com.example.yandexmusichud.config.HudConfig;
import net.minecraft.class_10799;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_6382;

public class ModernButtonWidget
extends class_339 {
    private final PressAction onPress;
    private boolean isPrimary = false;
    private int customBgColor = 0;
    private long lastClickTime = 0L;
    private float hoverProgress = 0.0f;
    private float toggleAnim = -1.0f;
    private long lastRenderTime = 0L;
    private float clickX = -1.0f;
    private float clickY = -1.0f;
    private class_2960 iconTexture = null;
    private int iconSize = 0;
    private boolean flatStyle = false;
    private boolean swatchStyle = false;
    private boolean alignLeft = false;
    private boolean destructiveStyle = false;
    private int sidebarIconId = -1;
    private int accentDotColor = 0;
    private float pressAnim = 0.0f;

    public ModernButtonWidget(int x, int y, int width, int height, class_2561 message, PressAction onPress) {
        super(x, y, width, height, message);
        this.onPress = onPress;
    }

    public ModernButtonWidget setIconTexture(class_2960 texture, int size) {
        this.iconTexture = texture;
        this.iconSize = size;
        return this;
    }

    public ModernButtonWidget setPrimary(boolean primary) {
        this.isPrimary = primary;
        return this;
    }

    public ModernButtonWidget setCustomBgColor(int argb) {
        this.customBgColor = argb;
        return this;
    }

    public ModernButtonWidget setFlatStyle(boolean flat) {
        this.flatStyle = flat;
        return this;
    }

    public ModernButtonWidget setSwatchStyle(boolean swatch) {
        this.swatchStyle = swatch;
        return this;
    }

    public ModernButtonWidget setAlignLeft(boolean alignLeft) {
        this.alignLeft = alignLeft;
        return this;
    }

    public ModernButtonWidget setSidebarIconId(int iconId) {
        this.sidebarIconId = iconId;
        return this;
    }

    public ModernButtonWidget setAccentDotColor(int rgb) {
        this.accentDotColor = rgb;
        return this;
    }

    public ModernButtonWidget setDestructiveStyle(boolean destructive) {
        this.destructiveStyle = destructive;
        return this;
    }

    public static int tameCleanAccentBg(int argb) {
        int r = Math.max(0, Math.min(255, Math.round(20.0f + (float)((argb >> 16 & 0xFF) - 20) * 0.24f)));
        int g = Math.max(0, Math.min(255, Math.round(26.0f + (float)((argb >> 8 & 0xFF) - 26) * 0.24f)));
        int b = Math.max(0, Math.min(255, Math.round(38.0f + (float)((argb & 0xFF) - 38) * 0.24f)));
        return 0xE8000000 | (r << 16) | (g << 8) | b;
    }

    public boolean method_25402(class_11909 click, boolean bl) {
        if (this.field_22763 && this.field_22764 && this.method_49606()) {
            this.lastClickTime = System.currentTimeMillis();
            this.pressAnim = 1.0f;
            this.clickX = (float)click.comp_4798();
            this.clickY = (float)click.comp_4799();
            this.method_25354(class_310.method_1551().method_1483());
            if (this.onPress != null) {
                this.onPress.onPress(this);
            }
            return true;
        }
        return false;
    }

    public void method_48579(class_332 context, int mouseX, int mouseY, float delta) {
        class_310 mc = class_310.method_1551();
        class_327 textRenderer = mc.field_1772;
        long now = System.currentTimeMillis();
        float dt = this.lastRenderTime > 0L ? Math.min(0.1f, (float)(now - this.lastRenderTime) / 1000.0f) : 0.016f;
        this.lastRenderTime = now;
        boolean isTargetHovered = this.method_49606() && this.field_22763;
        float target = isTargetHovered ? 1.0f : 0.0f;
        this.hoverProgress += (target - this.hoverProgress) * Math.min(1.0f, dt * 14.0f);
        if (HudConfig.INSTANCE.cleanSettingsUi) {
            this.renderCleanWidget(context, textRenderer, dt);
            return;
        }
        long timeSinceClick = now - this.lastClickTime;
        float pressCompression = 0.0f;
        if (timeSinceClick < 160L) {
            float p = (float)timeSinceClick / 160.0f;
            pressCompression = 0.035f * (1.0f - p);
        }
        float easedHover = ModernButtonWidget.easeOutCubic(this.hoverProgress);
        float totalScale = 1.0f + 0.018f * easedHover - pressCompression;
        float liftY = -0.8f * easedHover;
        context.method_51448().pushMatrix();
        float cx = (float)this.method_46426() + (float)this.method_25368() * 0.5f;
        float cy = (float)this.method_46427() + (float)this.method_25364() * 0.5f;
        context.method_51448().translate(cx, cy + liftY);
        context.method_51448().scale(totalScale, totalScale);
        context.method_51448().translate(-cx, -cy);
        int r = 5;
        int bx = this.method_46426();
        int by = this.method_46427();
        int bw = this.method_25368();
        int bh = this.method_25364();
        String rawMsg = this.method_25369() != null ? this.method_25369().getString() : "";
        boolean hasOnToken = rawMsg.contains("§aВКЛ") || rawMsg.contains("ВКЛ") || rawMsg.contains("§a●");
        boolean hasOffToken = rawMsg.contains("§cВЫКЛ") || rawMsg.contains("§7ВЫКЛ") || rawMsg.contains("ВЫКЛ") || rawMsg.contains("§c○");
        boolean isDropdown = rawMsg.contains("\u25bc") || rawMsg.contains("\u25b2");
        boolean isPillToggle = !this.flatStyle && !this.swatchStyle && !isDropdown && (hasOnToken || hasOffToken) && rawMsg.contains(":") && bw >= 68 && bh >= 15;
        boolean isToggleOn = hasOnToken || rawMsg.contains("§aВсегда") || rawMsg.contains("§aСкрывать") || rawMsg.contains("§a1-2");
        boolean isToggleOff = hasOffToken;

        if (isPillToggle) {
            float targetToggle = hasOnToken ? 1.0f : 0.0f;
            if (this.toggleAnim < 0.0f) {
                this.toggleAnim = targetToggle;
            } else {
                this.toggleAnim += (targetToggle - this.toggleAnim) * Math.min(1.0f, dt * 16.0f);
            }
            int idleBg = ModernButtonWidget.lerpColor(0xEE0C0F17, 0xEE0E1520, this.toggleAnim);
            int hovBg = ModernButtonWidget.lerpColor(0xF6141B28, 0xF6142230, this.toggleAnim);
            int cardBg = ModernButtonWidget.lerpColor(idleBg, hovBg, this.hoverProgress);
            if (this.field_22763 && this.hoverProgress > 0.04f) {
                int haloAlpha = (int)(this.hoverProgress * 32.0f);
                int haloRgb = ModernButtonWidget.lerpColor(0xFF38BDF8, 0xFF10B981, this.toggleAnim) & 0xFFFFFF;
                MusicHudRenderer.renderRoundedRect(context, bx - 1, by - 1, bw + 2, bh + 2, r + 1, haloAlpha << 24 | haloRgb);
            }
            MusicHudRenderer.renderRoundedRect(context, bx, by, bw, bh, r, cardBg);
            context.method_25294(bx + 4, by + 1, bx + bw - 4, by + 2, 0x18FFFFFF);

            int barH = Math.max(6, bh - 8);
            int barY = by + (bh - barH) / 2;
            int barCol = ModernButtonWidget.lerpColor(0x66475569, 0xFF10B981, this.toggleAnim);
            MusicHudRenderer.renderRoundedRect(context, bx + 3, barY, 2, barH, 1, barCol);

            int idleBorder = ModernButtonWidget.lerpColor(0x38334155, 0x6610B981, this.toggleAnim);
            int hovBorder = ModernButtonWidget.lerpColor(0xAA38BDF8, 0xCC34D399, this.toggleAnim);
            int borderColTop = ModernButtonWidget.lerpColor(idleBorder, hovBorder, this.hoverProgress);
            int borderAlphaBot = ((borderColTop >>> 24) & 0xFF) * 2 / 3;
            int borderColBot = borderAlphaBot << 24 | (borderColTop & 0xFFFFFF);
            MusicHudRenderer.renderRoundedBorder(context, bx, by, bw, bh, r, borderColTop, borderColBot);

            int pillW = 22;
            int pillH = 11;
            int pillX = bx + bw - pillW - 5;
            int pillY = by + (bh - pillH) / 2;
            int pillTrackBg = ModernButtonWidget.lerpColor(0xFF1A202C, 0xFF10B981, this.toggleAnim);
            int pillTrackBorder = ModernButtonWidget.lerpColor(0x55475569, 0xAA34D399, this.toggleAnim);
            MusicHudRenderer.renderRoundedRect(context, pillX, pillY, pillW, pillH, 5, pillTrackBg);
            MusicHudRenderer.renderRoundedBorder(context, pillX, pillY, pillW, pillH, 5, pillTrackBorder, pillTrackBorder);

            int knobSize = 7;
            int knobX = pillX + 2 + Math.round(this.toggleAnim * (float)(pillW - knobSize - 4));
            int knobY = pillY + 2;
            MusicHudRenderer.renderRoundedRect(context, knobX, knobY + 1, knobSize, knobSize, 3, 0x55000000);
            MusicHudRenderer.renderRoundedRect(context, knobX, knobY, knobSize, knobSize, 3, 0xFFFFFFFF);

            int colonIdx = rawMsg.lastIndexOf(':');
            String cleanLabel = colonIdx > 0 ? rawMsg.substring(0, colonIdx).trim() : rawMsg;
            int maxLabelW = Math.max(20, pillX - (bx + 8) - 4);
            if (textRenderer.method_1727(cleanLabel) > maxLabelW) {
                cleanLabel = textRenderer.method_27523(cleanLabel, maxLabelW);
            }
            int baseTextCol = ModernButtonWidget.lerpColor(0xFF94A3B8, 0xFFF1F5F9, this.toggleAnim);
            int finalTextCol = ModernButtonWidget.lerpColor(baseTextCol, 0xFFFFFFFF, this.hoverProgress);
            context.method_51433(textRenderer, cleanLabel, bx + 8, by + (bh - 8) / 2, finalTextCol, false);
            context.method_51448().popMatrix();
            return;
        }

        int normalBg;
        int hoverBg;
        int baseBorderRgb = 0x334155;
        int hoverBorderRgb = 0x38BDF8;
        int accentBarCol = 0;
        if (this.customBgColor != 0) {
            int col = this.customBgColor;
            int a = col >>> 24 & 0xFF;
            if (a <= 0x66) {
                col = (col & 0x00FFFFFF) | 0xDD000000;
            }
            normalBg = col;
            int hr = Math.min(255, (normalBg >> 16 & 0xFF) + 22);
            int hg = Math.min(255, (normalBg >> 8 & 0xFF) + 22);
            int hb = Math.min(255, (normalBg & 0xFF) + 22);
            int ha = Math.min(255, (normalBg >>> 24 & 0xFF) + 20);
            hoverBg = ha << 24 | hr << 16 | hg << 8 | hb;
            if (isToggleOn) {
                baseBorderRgb = 0x10B981;
                hoverBorderRgb = 0x34D399;
            } else if (isToggleOff) {
                baseBorderRgb = 0xEF4444;
                hoverBorderRgb = 0xF87171;
            }
        } else if (!this.field_22763) {
            normalBg = 0x77090C12;
            hoverBg = 0x77090C12;
        } else if (this.isPrimary) {
            normalBg = 0xF2132032;
            hoverBg = 0xFF1A2B42;
            baseBorderRgb = 0x38BDF8;
            hoverBorderRgb = 0x7DD3FC;
        } else if (isToggleOn) {
            normalBg = 0xEE0D221D;
            hoverBg = 0xF413322A;
            baseBorderRgb = 0x10B981;
            hoverBorderRgb = 0x34D399;
            accentBarCol = 0xCC10B981;
        } else if (isToggleOff) {
            normalBg = 0xEE191117;
            hoverBg = 0xF4251822;
            baseBorderRgb = 0x475569;
            hoverBorderRgb = 0xF43F5E;
            accentBarCol = 0x88F43F5E;
        } else {
            normalBg = 0xEE0C0F17;
            hoverBg = 0xF4151C28;
            baseBorderRgb = 0x334155;
            hoverBorderRgb = 0x38BDF8;
            if (bw >= 48) {
                accentBarCol = 0x6638BDF8;
            }
        }
        if (this.field_22763 && (this.hoverProgress > 0.04f || this.isPrimary)) {
            int haloAlpha = (int)((this.isPrimary ? 20.0f : 0.0f) + this.hoverProgress * 34.0f);
            int haloCol = haloAlpha << 24 | hoverBorderRgb;
            MusicHudRenderer.renderRoundedRect(context, bx - 1, by - 1, bw + 2, bh + 2, r + 1, haloCol);
        }
        int bg = ModernButtonWidget.lerpColor(normalBg, hoverBg, this.hoverProgress);
        MusicHudRenderer.renderRoundedRect(context, bx, by, bw, bh, r, bg);
        if (this.field_22763 && bw > 14 && bh >= 14) {
            int topShineAlpha = (int)((this.isPrimary ? 48.0f : 22.0f) + this.hoverProgress * 36.0f);
            context.method_25294(bx + 4, by + 1, bx + bw - 4, by + 2, topShineAlpha << 24 | 0xFFFFFF);
            context.method_25294(bx + 4, by + bh - 2, bx + bw - 4, by + bh - 1, 0x44000000);
        }
        if (accentBarCol != 0 && bw >= 48 && bh >= 16) {
            int barH = Math.max(6, bh - 8);
            int barY = by + (bh - barH) / 2;
            MusicHudRenderer.renderRoundedRect(context, bx + 3, barY, 2, barH, 1, accentBarCol);
        }
        if (this.field_22763) {
            int idleBorderAlpha = this.isPrimary ? 175 : (isToggleOn ? 135 : 78);
            int borderAlpha = Math.min(255, (int)((float)idleBorderAlpha + this.hoverProgress * (235 - idleBorderAlpha)));
            int borderRgb = ModernButtonWidget.lerpColor(0xFF000000 | baseBorderRgb, 0xFF000000 | hoverBorderRgb, this.hoverProgress) & 0xFFFFFF;
            int borderColTop = borderAlpha << 24 | borderRgb;
            int borderColBot = (borderAlpha * 2 / 3) << 24 | borderRgb;
            MusicHudRenderer.renderRoundedBorder(context, bx, by, bw, bh, r, borderColTop, borderColBot);
        } else {
            MusicHudRenderer.renderRoundedBorder(context, bx, by, bw, bh, r, 0x22334155, 0x221E293B);
        }
        if (timeSinceClick < 350L && this.clickX >= 0.0f) {
            float p = (float)timeSinceClick / 350.0f;
            float maxR = (float)Math.max(this.method_25368(), this.method_25364()) * 0.9f;
            float currentR = maxR * ModernButtonWidget.easeOutCubic(p);
            int rippleAlpha = (int)((1.0f - p) * 65.0f);
            if (rippleAlpha > 0) {
                int rippleColor = rippleAlpha << 24 | 0xE5FF;
                context.method_44379(this.method_46426(), this.method_46427(), this.method_46426() + this.method_25368(), this.method_46427() + this.method_25364());
                MusicHudRenderer.renderRoundedRect(context, (int)(this.clickX - currentR), (int)(this.clickY - currentR), (int)(currentR * 2.0f), (int)(currentR * 2.0f), (int)currentR, rippleColor);
                context.method_44380();
            }
        }
        int normalText = !this.field_22763 ? -7829368 : (this.isPrimary ? -1 : -2039584);
        int hoverText = !this.field_22763 ? -7829368 : -1;
        int textColor = ModernButtonWidget.lerpColor(normalText, hoverText, this.hoverProgress);
        if (this.iconTexture != null && this.iconSize > 0) {
            int ix = this.method_46426() + (this.method_25368() - this.iconSize) / 2;
            int iy = this.method_46427() + (this.method_25364() - this.iconSize) / 2;
            try {
                int iconAlpha = !this.field_22763 ? 0x88 : 0xFF;
                context.method_25291(class_10799.field_56883, this.iconTexture, ix, iy, 0.0f, 0.0f, this.iconSize, this.iconSize, this.iconSize, this.iconSize, iconAlpha << 24 | 0xFFFFFF);
            } catch (Throwable t) {
                context.method_27534(textRenderer, this.method_25369(), this.method_46426() + this.method_25368() / 2, this.method_46427() + (this.method_25364() - 8) / 2, textColor);
            }
        } else {
            context.method_27534(textRenderer, this.method_25369(), this.method_46426() + this.method_25368() / 2, this.method_46427() + (this.method_25364() - 8) / 2, textColor);
        }
        context.method_51448().popMatrix();
    }

    private void renderCleanWidget(class_332 context, class_327 textRenderer, float dt) {
        this.pressAnim = Math.max(0.0f, this.pressAnim - dt * 7.5f);
        int r = 5;
        int bx = this.method_46426();
        int by = this.method_46427();
        int bw = this.method_25368();
        int bh = this.method_25364();
        String rawMsg = this.method_25369() != null ? this.method_25369().getString() : "";
        boolean hasOnToken = rawMsg.contains("\u00a7a\u0412\u041a\u041b") || rawMsg.contains("\u0412\u041a\u041b") || rawMsg.contains("\u00a7a\u25cf");
        boolean hasOffToken = rawMsg.contains("\u00a7c\u0412\u042b\u041a\u041b") || rawMsg.contains("\u00a77\u0412\u042b\u041a\u041b") || rawMsg.contains("\u0412\u042b\u041a\u041b") || rawMsg.contains("\u00a7c\u25cb");
        boolean isDropdown = rawMsg.contains("\u25bc") || rawMsg.contains("\u25b2");
        boolean isPillToggle = !this.flatStyle && !this.swatchStyle && !isDropdown && (hasOnToken || hasOffToken) && rawMsg.contains(":") && bw >= 68 && bh >= 16;

        if (this.flatStyle) {
            int idleBg = !this.field_22763 ? 0x00000000 : (this.isPrimary ? 0xCC16263C : (this.accentDotColor != 0 ? 0xC8141B29 : 0x00000000));
            int hovBg = !this.field_22763 ? 0x00000000 : (this.isPrimary ? 0xE61D314C : 0xA81D2638);
            int bg = ModernButtonWidget.lerpColor(idleBg, hovBg, this.hoverProgress);
            if (this.pressAnim > 0.01f) {
                bg = ModernButtonWidget.lerpColor(bg, 0xFF28344B, this.pressAnim * 0.45f);
            }
            if ((bg >>> 24) > 2) {
                MusicHudRenderer.renderRoundedRect(context, bx, by, bw, bh, 5, bg);
            }
            if (this.isPrimary) {
                int rim = ModernButtonWidget.lerpColor(0x4438BDF8, 0x887DD3FC, this.hoverProgress);
                MusicHudRenderer.renderRoundedBorder(context, bx, by, bw, bh, 5, rim, rim);
            } else if (this.accentDotColor != 0) {
                int rim = ModernButtonWidget.lerpColor(0x2894A3B8, 0x7738BDF8, this.hoverProgress);
                MusicHudRenderer.renderRoundedBorder(context, bx, by, bw, bh, 5, rim, rim);
            } else if (this.hoverProgress > 0.08f && this.field_22763) {
                int rimAlpha = Math.round(this.hoverProgress * 38.0f);
                MusicHudRenderer.renderRoundedBorder(context, bx, by, bw, bh, 5, (rimAlpha << 24) | 0x94A3B8, (rimAlpha << 24) | 0x94A3B8);
            }
            int txtColor = !this.field_22763 ? 0xFF64748B : (this.isPrimary ? 0xFFF8FAFC : ModernButtonWidget.lerpColor(0xFF94A3B8, 0xFFF1F5F9, this.hoverProgress));
            int iconColor = !this.field_22763 ? 0xFF475569 : (this.isPrimary ? 0xFF38BDF8 : ModernButtonWidget.lerpColor(0xFF64748B, 0xFFCBD5E1, this.hoverProgress));
            this.drawCleanFlatContent(context, textRenderer, bx, by, bw, bh, rawMsg, txtColor, iconColor);
            return;
        }

        if (this.swatchStyle) {
            int swatchRgb = this.customBgColor & 0xFFFFFF;
            MusicHudRenderer.renderRoundedRect(context, bx, by, bw, bh, 4, 0xFF000000 | swatchRgb);
            int bdr = this.hoverProgress > 0.2f ? 0xEEFFFFFF : 0x5594A3B8;
            MusicHudRenderer.renderRoundedBorder(context, bx, by, bw, bh, 4, bdr, bdr);
            if (!rawMsg.isEmpty()) {
                context.method_27534(textRenderer, this.method_25369(), bx + bw / 2, by + (bh - 8) / 2, -1);
            }
            return;
        }

        if (isPillToggle) {
            float targetToggle = hasOnToken ? 1.0f : 0.0f;
            if (this.toggleAnim < 0.0f) {
                this.toggleAnim = targetToggle;
            } else {
                this.toggleAnim += (targetToggle - this.toggleAnim) * Math.min(1.0f, dt * 18.0f);
            }
            int bg = ModernButtonWidget.lerpColor(0xEE18202E, 0xF6202B3D, this.hoverProgress);
            if (this.pressAnim > 0.01f) {
                bg = ModernButtonWidget.lerpColor(bg, 0xFF28344B, this.pressAnim * 0.4f);
            }
            MusicHudRenderer.renderRoundedRect(context, bx, by, bw, bh, r, bg);
            if (bw > 16 && bh >= 16) {
                context.method_25294(bx + 4, by + 1, bx + bw - 4, by + 2, 0x0CFFFFFF);
            }
            int borderCol = ModernButtonWidget.lerpColor(0x2894A3B8, 0x8838BDF8, this.hoverProgress);
            MusicHudRenderer.renderRoundedBorder(context, bx, by, bw, bh, r, borderCol, borderCol);

            int pillW = bh <= 18 ? 22 : 24;
            int pillH = bh <= 18 ? 10 : 12;
            int pillR = pillH / 2;
            int pillX = bx + bw - pillW - 5;
            int pillY = by + (bh - pillH) / 2;
            int pillTrackBg = ModernButtonWidget.lerpColor(0xFF263042, 0xFF10B981, this.toggleAnim);
            int pillTrackBorder = ModernButtonWidget.lerpColor(0x44475569, 0x8834D399, this.toggleAnim);
            MusicHudRenderer.renderRoundedRect(context, pillX, pillY, pillW, pillH, pillR, pillTrackBg);
            MusicHudRenderer.renderRoundedBorder(context, pillX, pillY, pillW, pillH, pillR, pillTrackBorder, pillTrackBorder);

            int knobSize = pillH - 4;
            int knobR = knobSize / 2;
            int knobX = pillX + 2 + Math.round(this.toggleAnim * (float)(pillW - knobSize - 4));
            int knobY = pillY + 2;
            MusicHudRenderer.renderRoundedRect(context, knobX, knobY, knobSize, knobSize, knobR, 0xFFFFFFFF);

            int colonIdx = rawMsg.lastIndexOf(':');
            String cleanLabel = colonIdx > 0 ? ModernButtonWidget.stripSectionCodes(rawMsg.substring(0, colonIdx)).trim() : ModernButtonWidget.stripSectionCodes(rawMsg);
            int maxLabelW = Math.max(16, pillX - (bx + 6) - 4);
            if (textRenderer.method_1727(cleanLabel) > maxLabelW) {
                cleanLabel = textRenderer.method_27523(cleanLabel, Math.max(8, maxLabelW - 6)) + "\u2026";
            }
            int baseTextCol = ModernButtonWidget.lerpColor(0xFFCBD5E1, 0xFFF1F5F9, this.toggleAnim);
            int finalTextCol = ModernButtonWidget.lerpColor(baseTextCol, 0xFFFFFFFF, this.hoverProgress);
            context.method_51433(textRenderer, cleanLabel, bx + 6, by + (bh - 8) / 2, finalTextCol, false);
            return;
        }

        int normalBg;
        int hoverBg;
        int baseBorder = 0x2894A3B8;
        int hoverBorder = 0x8838BDF8;
        if (!this.field_22763) {
            normalBg = 0x880B0F17;
            hoverBg = 0x880B0F17;
            baseBorder = 0x1E334155;
            hoverBorder = 0x1E334155;
        } else if (this.destructiveStyle) {
            normalBg = 0xE8281720;
            hoverBg = 0xF23A1C28;
            baseBorder = 0x55F43F5E;
            hoverBorder = 0xAAF43F5E;
        } else if (this.customBgColor != 0) {
            normalBg = ModernButtonWidget.tameCleanAccentBg(this.customBgColor);
            int hr = Math.min(255, (normalBg >> 16 & 0xFF) + 12);
            int hg = Math.min(255, (normalBg >> 8 & 0xFF) + 12);
            int hb = Math.min(255, (normalBg & 0xFF) + 12);
            hoverBg = 0xF4000000 | (hr << 16) | (hg << 8) | hb;
            int accentRgb = this.customBgColor & 0xFFFFFF;
            baseBorder = 0x55000000 | accentRgb;
            hoverBorder = 0x99000000 | accentRgb;
        } else if (this.isPrimary) {
            normalBg = 0xF016314F;
            hoverBg = 0xF81D4168;
            baseBorder = 0xAA38BDF8;
            hoverBorder = 0xEE7DD3FC;
        } else {
            normalBg = 0xF01B2231;
            hoverBg = 0xF8232C3F;
        }
        int bg = ModernButtonWidget.lerpColor(normalBg, hoverBg, this.hoverProgress);
        if (this.field_22763 && this.pressAnim > 0.01f) {
            bg = ModernButtonWidget.lerpColor(bg, 0xFF28344B, this.pressAnim * 0.45f);
        }
        MusicHudRenderer.renderRoundedRect(context, bx, by, bw, bh, r, bg);
        if (this.field_22763 && bw > 14 && bh >= 14) {
            context.method_25294(bx + 4, by + 1, bx + bw - 4, by + 2, 0x0CFFFFFF);
        }
        int borderCol = ModernButtonWidget.lerpColor(baseBorder, hoverBorder, this.hoverProgress);
        MusicHudRenderer.renderRoundedBorder(context, bx, by, bw, bh, r, borderCol, borderCol);

        int normalText = !this.field_22763 ? 0xFF64748B : (this.destructiveStyle ? 0xFFFDA4AF : (this.isPrimary ? 0xFFFFFFFF : 0xFFE2E8F0));
        int hoverText = !this.field_22763 ? 0xFF64748B : 0xFFFFFFFF;
        int textColor = ModernButtonWidget.lerpColor(normalText, hoverText, this.hoverProgress);
        this.drawCleanTextOrIcon(context, textRenderer, bx, by, bw, bh, rawMsg, textColor, isDropdown);
    }

    private void drawCleanFlatContent(class_332 context, class_327 textRenderer, int bx, int by, int bw, int bh, String rawMsg, int textColor, int iconColor) {
        int textX = bx + 7;
        if (this.accentDotColor != 0) {
            int dotY = by + (bh - 6) / 2;
            MusicHudRenderer.renderRoundedRect(context, bx + 6, dotY, 6, 6, 3, 0xFF000000 | (this.accentDotColor & 0xFFFFFF));
            MusicHudRenderer.renderRoundedBorder(context, bx + 6, dotY, 6, 6, 3, 0x55FFFFFF, 0x33FFFFFF);
            textX = bx + 16;
        } else if (this.sidebarIconId >= 0) {
            this.drawCleanPrimitiveIcon(context, this.sidebarIconId, bx + 6, by + (bh - 8) / 2, iconColor);
            textX = bx + 17;
        }
        int rightReserve = 4;
        boolean hasArrow = rawMsg.endsWith("\u25bc") || rawMsg.endsWith("\u25b2");
        String display = rawMsg;
        if (hasArrow) {
            boolean isUp = rawMsg.endsWith("\u25b2");
            display = rawMsg.substring(0, rawMsg.length() - 1).trim();
            rightReserve = 13;
            this.drawCleanChevron(context, bx + bw - 10, by + bh / 2 - 1, isUp, isUp ? 0xFF38BDF8 : 0xFF94A3B8);
        }
        int textY = by + (bh - 8) / 2;
        if (this.alignLeft) {
            int maxW = Math.max(12, (bx + bw - rightReserve) - textX);
            if (textRenderer.method_1727(display) > maxW) {
                display = textRenderer.method_27523(display, Math.max(8, maxW - 6)) + "\u2026";
            }
            context.method_51433(textRenderer, display, textX, textY, textColor, false);
        } else {
            context.method_27534(textRenderer, (class_2561)class_2561.method_43470(display), bx + bw / 2, textY, textColor);
        }
    }

    private void drawCleanTextOrIcon(class_332 context, class_327 textRenderer, int bx, int by, int bw, int bh, String rawMsg, int textColor, boolean isDropdown) {
        if (this.iconTexture != null && this.iconSize > 0) {
            int ix = bx + (bw - this.iconSize) / 2;
            int iy = by + (bh - this.iconSize) / 2;
            try {
                int iconAlpha = !this.field_22763 ? 0x88 : 0xFF;
                context.method_25291(class_10799.field_56883, this.iconTexture, ix, iy, 0.0f, 0.0f, this.iconSize, this.iconSize, this.iconSize, this.iconSize, iconAlpha << 24 | 0xFFFFFF);
                return;
            } catch (Throwable ignored) {
            }
        }
        if (this.sidebarIconId >= 10 && rawMsg.isEmpty()) {
            int ix = bx + (bw - 8) / 2;
            int iy = by + (bh - 8) / 2;
            this.drawCleanPrimitiveIcon(context, this.sidebarIconId, ix, iy, textColor);
            return;
        }
        int textY = by + (bh - 8) / 2;
        int colonIdx = rawMsg.indexOf(':');
        boolean splitKeyVal = !this.alignLeft && this.field_22763 && !this.isPrimary && !this.destructiveStyle && colonIdx > 0 && colonIdx < rawMsg.length() - 1 && bw >= 92 && bh >= 18;
        if (splitKeyVal) {
            String keyPart = ModernButtonWidget.stripSectionCodes(rawMsg.substring(0, colonIdx)).trim();
            String valRaw = rawMsg.substring(colonIdx + 1).trim();
            boolean isUp = valRaw.endsWith("\u25b2");
            if (isDropdown) {
                valRaw = valRaw.replace("\u25bc", "").replace("\u25b2", "").trim();
            }
            String valClean = ModernButtonWidget.stripSectionCodes(valRaw);
            int chevronSpace = isDropdown ? 9 : 0;
            int maxValW = Math.max(24, (bw - 16) / 2);
            if (textRenderer.method_1727(valClean) > maxValW) {
                valClean = textRenderer.method_27523(valClean, Math.max(12, maxValW - 6)) + "\u2026";
            }
            int valW = textRenderer.method_1727(valClean);
            int valTextX = bx + bw - 6 - chevronSpace - valW;
            int keyX = bx + 6;
            if (this.sidebarIconId >= 0) {
                this.drawCleanPrimitiveIcon(context, this.sidebarIconId, bx + 6, by + (bh - 8) / 2, ModernButtonWidget.lerpColor(0xFF94A3B8, 0xFF38BDF8, this.hoverProgress));
                keyX = bx + 17;
            }
            int maxKeyW = Math.max(18, valTextX - keyX - 6);
            if (textRenderer.method_1727(keyPart) > maxKeyW) {
                keyPart = textRenderer.method_27523(keyPart, Math.max(8, maxKeyW - 6)) + "\u2026";
            }
            int keyCol = ModernButtonWidget.lerpColor(0xFFCBD5E1, 0xFFF1F5F9, this.hoverProgress);
            context.method_51433(textRenderer, keyPart, keyX, textY, keyCol, false);

            int pillPad = isDropdown ? 0 : 3;
            if (!isDropdown && bh >= 18) {
                MusicHudRenderer.renderRoundedRect(context, valTextX - 3, by + 3, valW + 6, bh - 6, 3, 0x660B0F17);
                MusicHudRenderer.renderRoundedBorder(context, valTextX - 3, by + 3, valW + 6, bh - 6, 3, 0x2294A3B8, 0x2294A3B8);
            }
            int valCol = isDropdown
                ? ModernButtonWidget.lerpColor(0xFF7DD3FC, 0xFFFFFFFF, this.hoverProgress * 0.5f)
                : ModernButtonWidget.lerpColor(0xFF93C5FD, 0xFFFFFFFF, this.hoverProgress * 0.6f);
            if (valRaw.contains("\u00a7c")) {
                valCol = 0xFFFCA5A5;
            } else if (valRaw.contains("\u00a7a")) {
                valCol = 0xFF6EE7B7;
            }
            context.method_51433(textRenderer, valClean, valTextX - (isDropdown ? 0 : pillPad * 0), textY, valCol, false);
            if (isDropdown) {
                this.drawCleanChevron(context, bx + bw - 10, by + bh / 2 - 1, isUp, isUp ? 0xFF38BDF8 : ModernButtonWidget.lerpColor(0xFF64748B, 0xFFCBD5E1, this.hoverProgress));
            }
            return;
        }
        int drawStartX = bx + 7;
        if (this.sidebarIconId >= 10 && !this.alignLeft) {
            int labelW = textRenderer.method_1727(ModernButtonWidget.stripSectionCodes(rawMsg));
            int totalW = Math.min(bw - 12, 11 + labelW);
            int startX = bx + Math.max(5, (bw - totalW) / 2);
            this.drawCleanPrimitiveIcon(context, this.sidebarIconId, startX, by + (bh - 8) / 2, ModernButtonWidget.lerpColor(textColor, 0xFF38BDF8, 0.35f));
            String clipped = rawMsg;
            int maxLblW = Math.max(12, bx + bw - 5 - (startX + 11));
            if (textRenderer.method_1727(clipped) > maxLblW) {
                clipped = textRenderer.method_27523(clipped, Math.max(8, maxLblW - 6)) + "\u2026";
            }
            context.method_51433(textRenderer, clipped, startX + 11, textY, textColor, false);
            return;
        }
        if (this.alignLeft) {
            if (this.accentDotColor != 0) {
                int dotY = by + (bh - 6) / 2;
                MusicHudRenderer.renderRoundedRect(context, bx + 6, dotY, 6, 6, 3, 0xFF000000 | (this.accentDotColor & 0xFFFFFF));
                MusicHudRenderer.renderRoundedBorder(context, bx + 6, dotY, 6, 6, 3, 0x55FFFFFF, 0x33FFFFFF);
                drawStartX = bx + 16;
            } else if (this.sidebarIconId >= 0) {
                this.drawCleanPrimitiveIcon(context, this.sidebarIconId, bx + 6, by + (bh - 8) / 2, ModernButtonWidget.lerpColor(0xFF64748B, 0xFFCBD5E1, this.hoverProgress));
                drawStartX = bx + 17;
            }
            int maxW = Math.max(12, (bx + bw - 5) - drawStartX);
            String drawStr = rawMsg;
            if (textRenderer.method_1727(drawStr) > maxW) {
                drawStr = textRenderer.method_27523(drawStr, Math.max(8, maxW - 6)) + "\u2026";
            }
            context.method_51433(textRenderer, drawStr, drawStartX, textY, textColor, false);
        } else {
            int maxW = Math.max(12, bw - 8);
            if (textRenderer.method_27525(this.method_25369()) > maxW) {
                String trimmed = textRenderer.method_27523(rawMsg, Math.max(8, maxW - 6)) + "\u2026";
                context.method_27534(textRenderer, (class_2561)class_2561.method_43470(trimmed), bx + bw / 2, textY, textColor);
            } else {
                context.method_27534(textRenderer, this.method_25369(), bx + bw / 2, textY, textColor);
            }
        }
    }

    private void drawCleanChevron(class_332 context, int x, int y, boolean up, int col) {
        if (up) {
            context.method_25294(x + 2, y, x + 3, y + 1, col);
            context.method_25294(x + 1, y + 1, x + 4, y + 2, col);
            context.method_25294(x, y + 2, x + 1, y + 3, col);
            context.method_25294(x + 4, y + 2, x + 5, y + 3, col);
        } else {
            context.method_25294(x, y, x + 1, y + 1, col);
            context.method_25294(x + 4, y, x + 5, y + 1, col);
            context.method_25294(x + 1, y + 1, x + 4, y + 2, col);
            context.method_25294(x + 2, y + 2, x + 3, y + 3, col);
        }
    }

    private void drawCleanPrimitiveIcon(class_332 context, int id, int x, int y, int col) {
        switch (id) {
            case 0 -> {
                context.method_25294(x, y + 1, x + 8, y + 2, col);
                context.method_25294(x, y + 6, x + 8, y + 7, col);
                context.method_25294(x, y + 2, x + 1, y + 6, col);
                context.method_25294(x + 7, y + 2, x + 8, y + 6, col);
                context.method_25294(x + 2, y + 3, x + 6, y + 4, col);
            }
            case 1 -> {
                context.method_25294(x + 1, y + 1, x + 7, y + 2, col);
                context.method_25294(x, y + 4, x + 8, y + 5, col);
                context.method_25294(x + 2, y + 6, x + 6, y + 7, col);
            }
            case 2 -> {
                context.method_25294(x + 1, y + 1, x + 4, y + 4, col);
                context.method_25294(x + 5, y + 1, x + 8, y + 4, col);
                context.method_25294(x + 1, y + 5, x + 4, y + 8, col);
                context.method_25294(x + 5, y + 5, x + 8, y + 8, col);
            }
            case 3 -> {
                context.method_25294(x + 1, y + 4, x + 2, y + 7, col);
                context.method_25294(x + 3, y + 1, x + 4, y + 7, col);
                context.method_25294(x + 5, y + 3, x + 6, y + 7, col);
                context.method_25294(x + 7, y + 2, x + 8, y + 7, col);
            }
            case 4 -> {
                context.method_25294(x + 2, y + 1, x + 7, y + 2, col);
                context.method_25294(x + 1, y + 3, x + 6, y + 4, col);
                context.method_25294(x + 1, y + 4, x + 2, y + 7, col);
                context.method_25294(x + 2, y + 6, x + 6, y + 7, col);
                context.method_25294(x + 6, y + 3, x + 7, y + 6, col);
            }
            case 5 -> {
                context.method_25294(x, y + 2, x + 8, y + 3, col);
                context.method_25294(x + 2, y + 1, x + 4, y + 4, col);
                context.method_25294(x, y + 6, x + 8, y + 7, col);
                context.method_25294(x + 5, y + 5, x + 7, y + 8, col);
            }
            case 10 -> {
                context.method_25294(x, y + 1, x + 4, y + 2, col);
                context.method_25294(x, y + 2, x + 8, y + 3, col);
                context.method_25294(x, y + 3, x + 1, y + 7, col);
                context.method_25294(x + 7, y + 3, x + 8, y + 7, col);
                context.method_25294(x, y + 6, x + 8, y + 7, col);
            }
            case 11 -> {
                context.method_25294(x + 3, y, x + 5, y + 2, col);
                context.method_25294(x, y + 3, x + 8, y + 4, col);
                context.method_25294(x + 2, y + 2, x + 6, y + 6, col);
                context.method_25294(x + 1, y + 6, x + 3, y + 8, col);
                context.method_25294(x + 5, y + 6, x + 7, y + 8, col);
            }
            case 12 -> {
                context.method_25294(x, y + 2, x + 8, y + 3, col);
                context.method_25294(x, y + 6, x + 8, y + 7, col);
                context.method_25294(x, y + 3, x + 1, y + 6, col);
                context.method_25294(x + 7, y + 3, x + 8, y + 6, col);
                context.method_25294(x + 2, y + 4, x + 6, y + 5, col);
            }
            case 13 -> {
                context.method_25294(x + 4, y, x + 6, y + 2, col);
                context.method_25294(x + 2, y + 2, x + 5, y + 4, col);
                context.method_25294(x + 3, y + 4, x + 6, y + 6, col);
                context.method_25294(x + 2, y + 6, x + 4, y + 8, col);
            }
            case 14 -> {
                context.method_25294(x + 1, y + 1, x + 7, y + 2, col);
                context.method_25294(x + 6, y + 2, x + 7, y + 4, col);
                context.method_25294(x + 1, y + 4, x + 2, y + 6, col);
                context.method_25294(x + 1, y + 6, x + 7, y + 7, col);
            }
            default -> {
            }
        }
    }

    public static String stripSectionCodes(String s) {
        if (s == null || s.isEmpty()) {
            return "";
        }
        if (s.indexOf('\u00a7') < 0) {
            return s;
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); ++i) {
            char c = s.charAt(i);
            if (c == '\u00a7' && i + 1 < s.length()) {
                ++i;
                continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static float easeOutCubic(float t) {
        float f = t - 1.0f;
        return f * f * f + 1.0f;
    }

    private static int lerpColor(int c1, int c2, float t) {
        if (t <= 0.0f) {
            return c1;
        }
        if (t >= 1.0f) {
            return c2;
        }
        int a1 = c1 >> 24 & 0xFF;
        int r1 = c1 >> 16 & 0xFF;
        int g1 = c1 >> 8 & 0xFF;
        int b1 = c1 & 0xFF;
        int a2 = c2 >> 24 & 0xFF;
        int r2 = c2 >> 16 & 0xFF;
        int g2 = c2 >> 8 & 0xFF;
        int b2 = c2 & 0xFF;
        int a = (int)((float)a1 + (float)(a2 - a1) * t);
        int r = (int)((float)r1 + (float)(r2 - r1) * t);
        int g = (int)((float)g1 + (float)(g2 - g1) * t);
        int b = (int)((float)b1 + (float)(b2 - b1) * t);
        return a << 24 | r << 16 | g << 8 | b;
    }

    protected void method_47399(class_6382 builder) {
        this.method_37021(builder);
    }

    public static interface PressAction {
        public void onPress(ModernButtonWidget var1);
    }
}
