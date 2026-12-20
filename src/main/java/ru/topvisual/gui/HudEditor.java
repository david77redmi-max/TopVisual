package ru.topvisual.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import ru.topvisual.module.Module;
import ru.topvisual.module.ModuleManager;
import ru.topvisual.render.RenderEngine;
import ru.topvisual.theme.ThemeManager;

public class HudEditor {
    private static Module dragging = null;
    private static float dragOffsetX = 0f, dragOffsetY = 0f;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        boolean inChat = mc.currentScreen instanceof ChatScreen;
        double mX = mc.mouse.getX() * mc.getWindow().getScaledWidth() / (double) mc.getWindow().getWidth();
        double mY = mc.mouse.getY() * mc.getWindow().getScaledHeight() / (double) mc.getWindow().getHeight();

        if (dragging != null && inChat) {
            dragging.hudX = Math.max(2, Math.min(mc.getWindow().getScaledWidth() - dragging.hudW * dragging.hudScale - 2, (float) mX - dragOffsetX));
            dragging.hudY = Math.max(2, Math.min(mc.getWindow().getScaledHeight() - dragging.hudH * dragging.hudScale - 2, (float) mY - dragOffsetY));
        } else {
            dragging = null;
        }

        for (Module m : ModuleManager.MODULES) {
            if (!m.enabled || !m.isHudWidget) continue;

            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(m.hudX, m.hudY);
            ctx.getMatrices().scale(m.hudScale, m.hudScale);

            m.onHudRender(ctx, m.hudScale);

            if (inChat) {
                boolean hov = isHovered(m, mX, mY);
                int borderCol = hov ? ThemeManager.getColor(0) : 0x55FFFFFF;
                RenderEngine.drawRoundedOutline(ctx, -1, -1, m.hudW + 2, m.hudH + 2, 5, borderCol);
                if (hov) {
                    String pct = Math.round(m.hudScale * 100f) + "%";
                    ctx.drawTextWithShadow(mc.textRenderer, pct, 0, -10, ThemeManager.getColor(0));
                }
            }
            ctx.getMatrices().popMatrix();
        }
    }

    public static boolean onMouseClick(double mouseX, double mouseY, int button, boolean pressed) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!(mc.currentScreen instanceof ChatScreen)) return false;

        if (!pressed) {
            dragging = null;
            return false;
        }

        if (button == 0) {
            for (int i = ModuleManager.MODULES.size() - 1; i >= 0; i--) {
                Module m = ModuleManager.MODULES.get(i);
                if (m.enabled && m.isHudWidget && isHovered(m, mouseX, mouseY)) {
                    dragging = m;
                    dragOffsetX = (float) mouseX - m.hudX;
                    dragOffsetY = (float) mouseY - m.hudY;
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean onMouseScroll(double mouseX, double mouseY, double vertical) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!(mc.currentScreen instanceof ChatScreen) || vertical == 0) return false;

        for (Module m : ModuleManager.MODULES) {
            if (m.enabled && m.isHudWidget && isHovered(m, mouseX, mouseY)) {
                float delta = vertical > 0 ? 0.05f : -0.05f;
                m.hudScale = Math.max(0.50f, Math.min(2.50f, m.hudScale + delta));
                return true;
            }
        }
        return false;
    }

    private static boolean isHovered(Module m, double mx, double my) {
        return mx >= m.hudX && mx <= m.hudX + m.hudW * m.hudScale
            && my >= m.hudY && my <= m.hudY + m.hudH * m.hudScale;
    }
}
