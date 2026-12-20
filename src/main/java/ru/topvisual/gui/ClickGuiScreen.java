package ru.topvisual.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import ru.topvisual.config.ConfigManager;
import ru.topvisual.module.Module;
import ru.topvisual.module.ModuleManager;
import ru.topvisual.render.RenderEngine;
import ru.topvisual.theme.ThemeManager;

public class ClickGuiScreen extends Screen {
    private float openAnim = 0f;
    private String search = "";
    private String cfgName = "topcfg";
    private boolean editingCfg = false;
    private Module bindingModule = null;

    public ClickGuiScreen() {
        super(Text.literal("Top Visual ClickGUI"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        openAnim = RenderEngine.lerp(openAnim, 1f, 0.16f);

        float scale = ModuleManager.getMenuScale();
        int sW = (int) (width / scale);
        int sH = (int) (height / scale);

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(scale, scale);

        int colW = 104, gap = 7, hCol = 216;
        int totalW = colW * 5 + gap * 4;
        int startX = (sW - totalW) / 2;
        int startY = (sH - hCol) / 2 + (int) ((1f - openAnim) * 16);
        int accent = ThemeManager.getColor(0);

        String topHint = (bindingModule != null)
                ? "Бинд [" + bindingModule.name + "]: нажми клавишу или колесо..."
                : "Top Visual | СКМ по модулю = бинд | ПКМ = настройки";
        int hintW = textRenderer.getWidth(topHint) + 18;
        RenderEngine.drawRoundedRect(ctx, sW / 2f - hintW / 2f, startY - 21, hintW, 15, 5, 0xD916161B);
        ctx.drawCenteredTextWithShadow(textRenderer, topHint, sW / 2, startY - 17, bindingModule != null ? accent : 0xCCFFFFFF);

        Module.Category[] cats = Module.Category.values();
        for (int c = 0; c < cats.length; c++) {
            int cx = startX + c * (colW + gap);
            RenderEngine.drawGlow(ctx, cx, startY, colW, hCol, 7, accent, 2);
            RenderEngine.drawRoundedRect(ctx, cx, startY, colW, hCol, 7, 0xE2151519);
            ctx.drawCenteredTextWithShadow(textRenderer, cats[c].title, cx + colW / 2, startY + 7, 0xFFFFFFFF);
            ctx.fill(cx + 8, startY + 19, cx + colW - 8, startY + 20, 0x26FFFFFF);

            int my = startY + 24;
            for (Module m : ModuleManager.MODULES) {
                if (m.category != cats[c]) continue;
                if (!search.isEmpty() && !m.name.toLowerCase().contains(search.toLowerCase())) continue;
                if (my > startY + hCol - 16) break;

                m.animProgress = RenderEngine.lerp(m.animProgress, m.enabled ? 1f : 0f, 0.18f);
                if (m.enabled) {
                    RenderEngine.drawRoundedRect(ctx, cx + 4, my - 1, colW - 8, 13, 4, RenderEngine.applyAlpha(accent, 0.16f));
                }

                String label = (bindingModule == m) ? "Жду кнопку..." : m.name;
                int tCol = (bindingModule == m) ? 0xFFFFD54F : (m.enabled ? ThemeManager.getColor(my) : 0xFFBBBBBB);
                ctx.drawTextWithShadow(textRenderer, label, cx + 8, my + 2, tCol);

                if (!m.settings.isEmpty()) {
                    ctx.drawTextWithShadow(textRenderer, m.expanded ? "v" : ">", cx + colW - 13, my + 2, 0x77FFFFFF);
                }
                my += 15;

                if (m.expanded) {
                    for (Module.Setting s : m.settings) {
                        if (my > startY + hCol - 14) break;
                        String val = switch (s.type) {
                            case 0 -> s.boolVal ? "ВКЛ" : "ВЫКЛ";
                            case 1 -> String.format("%.1f", s.floatVal);
                            default -> s.getCurrentMode();
                        };
                        ctx.drawTextWithShadow(textRenderer, " " + s.name + ": " + val, cx + 9, my + 1, 0xFF9999A5);
                        my += 13;
                    }
                }
            }
        }
