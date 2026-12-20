package ru.topvisual.render;

import net.minecraft.client.gui.DrawContext;
import java.awt.Color;

public class RenderEngine {

    public static float lerp(float current, float target, float speed) {
        return current + (target - current) * Math.min(1.0f, Math.max(0.0f, speed));
    }

    public static int applyAlpha(int color, float alpha) {
        int a = Math.min(255, Math.max(0, (int) (((color >> 24) & 0xFF) * alpha)));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    public static int interpolateColor(int color1, int color2, float factor) {
        factor = Math.min(1.0f, Math.max(0.0f, factor));
        Color c1 = new Color(color1, true);
        Color c2 = new Color(color2, true);
        int a = (int) (c1.getAlpha() + (c2.getAlpha() - c1.getAlpha()) * factor);
        int r = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * factor);
        int g = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * factor);
        int b = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * factor);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void drawRoundedRect(DrawContext ctx, float x, float y, float w, float h, float r, int color) {
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(w);
        int ih = Math.round(h);
        int ir = Math.min(Math.round(r), Math.min(iw / 2, ih / 2));

        if (ir <= 0) {
            ctx.fill(ix, iy, ix + iw, iy + ih, color);
            return;
        }

        ctx.fill(ix + ir, iy, ix + iw - ir, iy + ih, color);
        ctx.fill(ix, iy + ir, ix + ir, iy + ih - ir, color);
        ctx.fill(ix + iw - ir, iy + ir, ix + iw, iy + ih - ir, color);

        for (int i = 0; i < ir; i++) {
            double dy = ir - i - 0.5;
            int dx = (int) Math.round(ir - Math.sqrt(Math.max(0, ir * ir - dy * dy)));
            ctx.fill(ix + dx, iy + i, ix + iw - dx, iy + i + 1, color);
            ctx.fill(ix + dx, iy + ih - i - 1, ix + iw - dx, iy + ih - i, color);
        }
    }

    public static void drawGlow(DrawContext ctx, float x, float y, float w, float h, float r, int color, int spread) {
        for (int i = spread; i >= 1; i--) {
            float alpha = (1.0f - (float) i / (spread + 1)) * 0.14f;
            int glowCol = applyAlpha(color, alpha);
            drawRoundedRect(ctx, x - i, y - i, w + i * 2, h + i * 2, r + i, glowCol);
        }
    }

    public static void drawRoundedOutline(DrawContext ctx, float x, float y, float w, float h, float r, int color) {
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(w);
        int ih = Math.round(h);
        int ir = Math.min(Math.round(r), Math.min(iw / 2, ih / 2));

        ctx.fill(ix + ir, iy, ix + iw - ir, iy + 1, color);
        ctx.fill(ix + ir, iy + ih - 1, ix + iw - ir, iy + ih, color);
        ctx.fill(ix, iy + ir, ix + 1, iy + ih - ir, color);
        ctx.fill(ix + iw - 1, iy + ir, ix + iw, iy + ih - ir, color);
    }

    public static void drawCircle(DrawContext ctx, float cx, float cy, float radius, int color) {
        int r = Math.round(radius);
        int icx = Math.round(cx);
        int icy = Math.round(cy);
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.round(Math.sqrt(r * r - dy * dy));
            ctx.fill(icx - dx, icy + dy, icx + dx, icy + dy + 1, color);
        }
    }
}
