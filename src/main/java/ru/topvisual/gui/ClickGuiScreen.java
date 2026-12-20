package ru.topvisual.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import ru.topvisual.config.ConfigManager;
import ru.topvisual.module.Module;
import ru.topvisual.module.ModuleManager;
import ru.topvisual.render.RenderEngine;
import ru.topvisual.theme.ThemeManager;

import java.util.List;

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
        int mX = (int) (mouseX / scale);
        int mY = (int) (mouseY / scale);
        int sW = (int) (width / scale);
        int sH = (int) (height / scale);

        ctx.getMatrices().push();
        ctx.getMatrices().scale(scale, scale, 1.0f);

        int colW = 104, gap = 7, hCol = 216;
        int totalW = colW * 5 + gap * 4;
        int startX = (sW - totalW) / 2;
        int startY = (sH - hCol) / 2 + (int) ((1f - openAnim) * 16);
        int accent = ThemeManager.getColor(0);

        // Верхняя плашка статуса / бинда
        String topHint = (bindingModule != null)
                ? "Бинд [" + bindingModule.name + "]: нажми клавишу или колесо..."
                : "Top Visual | СКМ по модулю = бинд | ПКМ = настройки";
        int hintW = textRenderer.getWidth(topHint) + 18;
        RenderEngine.drawRoundedRect(ctx, sW / 2f - hintW / 2f, startY - 21, hintW, 15, 5, 0xD916161B);
        ctx.drawCenteredTextWithShadow(textRenderer, topHint, sW / 2, startY - 17, bindingModule != null ? accent : 0xCCFFFFFF);

        // 4 колонки модулей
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
        // 5-я колонка: Theme + Config Manager
        int tx = startX + 4 * (colW + gap);
        RenderEngine.drawGlow(ctx, tx, startY, colW, 162, 7, accent, 2);
        RenderEngine.drawRoundedRect(ctx, tx, startY, colW, 162, 7, 0xE2151519);
        ctx.drawCenteredTextWithShadow(textRenderer, "Theme", tx + colW / 2, startY + 6, 0xFFFFFFFF);
        int ty = startY + 20;
        for (ThemeManager.ClientTheme th : ThemeManager.THEMES) {
            RenderEngine.drawRoundedRect(ctx, tx + 6, ty + 1, 12, 7, 3, th.primary());
            int col = (th == ThemeManager.currentTheme) ? accent : 0xFFCCCCCC;
            ctx.drawTextWithShadow(textRenderer, th.name(), tx + 22, ty, col);
            ty += 11;
        }

        // Config Manager
        int cfgY = startY + 167;
        RenderEngine.drawRoundedRect(ctx, tx, cfgY, colW, 49, 7, 0xE2151519);
        ctx.drawCenteredTextWithShadow(textRenderer, "Config Manager", tx + colW / 2, cfgY + 5, 0xFFFFFFFF);
        RenderEngine.drawRoundedRect(ctx, tx + 6, cfgY + 17, 56, 12, 3, editingCfg ? 0xFF2E2E38 : 0xFF1F1F26);
        ctx.drawTextWithShadow(textRenderer, cfgName.isEmpty() ? "имя..." : cfgName, tx + 9, cfgY + 19, 0xFFDDDDDD);

        RenderEngine.drawRoundedRect(ctx, tx + 65, cfgY + 17, 33, 12, 3, accent);
        ctx.drawCenteredTextWithShadow(textRenderer, "Созд.", tx + 81, cfgY + 19, 0xFF111111);

        RenderEngine.drawRoundedRect(ctx, tx + 6, cfgY + 32, colW - 12, 12, 3, 0xFF25252E);
        ctx.drawCenteredTextWithShadow(textRenderer, "Загрузить (" + ConfigManager.getConfigs().size() + ")", tx + colW / 2, cfgY + 34, 0xFFE5E5E5);

        // Поиск внизу
        int searchY = startY + hCol + 6;
        RenderEngine.drawRoundedRect(ctx, sW / 2f - 72, searchY, 144, 16, 5, 0xE2151519);
        String sTxt = search.isEmpty() ? "Поиск..." : search;
        ctx.drawTextWithShadow(textRenderer, sTxt, sW / 2 - 64, searchY + 4, search.isEmpty() ? 0x77FFFFFF : 0xFFFFFFFF);

        ctx.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (bindingModule != null) {
            bindingModule.keyBind = -100 - button;
            bindingModule = null;
            return true;
        }

        float scale = ModuleManager.getMenuScale();
        int mX = (int) (mouseX / scale);
        int mY = (int) (mouseY / scale);
        int sW = (int) (width / scale);
        int sH = (int) (height / scale);
        int colW = 104, gap = 7, hCol = 216;
        int startX = (sW - (colW * 5 + gap * 4)) / 2;
        int startY = (sH - hCol) / 2;

        // Клик по модулям и настройкам
        Module.Category[] cats = Module.Category.values();
        for (int c = 0; c < cats.length; c++) {
            int cx = startX + c * (colW + gap);
            int my = startY + 24;
            for (Module m : ModuleManager.MODULES) {
                if (m.category != cats[c]) continue;
                if (!search.isEmpty() && !m.name.toLowerCase().contains(search.toLowerCase())) continue;
                if (my > startY + hCol - 16) break;

                if (mX >= cx && mX <= cx + colW && mY >= my && mY <= my + 14) {
                    if (button == 0) m.toggle();
                    else if (button == 1 && !m.settings.isEmpty()) m.expanded = !m.expanded;
                    else if (button == 2) bindingModule = m; // СКМ (нажатие на колесо) = бинд!
                    return true;
                }
                my += 15;
                if (m.expanded) {
                    for (Module.Setting s : m.settings) {
                        if (my > startY + hCol - 14) break;
                        if (mX >= cx && mX <= cx + colW && mY >= my && mY <= my + 12) {
                            if (s.type == 0) s.boolVal = !s.boolVal;
                            else if (s.type == 1) {
                                s.floatVal += (button == 1 ? -s.step : s.step);
                                if (s.floatVal > s.max) s.floatVal = s.min;
                                if (s.floatVal < s.min) s.floatVal = s.max;
                            } else if (s.type == 2) s.modeIndex++;
                            return true;
                        }
                        my += 13;
                    }
                }
            }
        }
        // Клик по темам и Config Manager
        int tx = startX + 4 * (colW + gap);
        int ty = startY + 20;
        for (ThemeManager.ClientTheme th : ThemeManager.THEMES) {
            if (mX >= tx && mX <= tx + colW && mY >= ty && mY <= ty + 10) {
                ThemeManager.currentTheme = th;
                return true;
            }
            ty += 11;
        }

        int cfgY = startY + 167;
        editingCfg = (mX >= tx + 6 && mX <= tx + 62 && mY >= cfgY + 17 && mY <= cfgY + 29);
        if (mX >= tx + 65 && mX <= tx + 98 && mY >= cfgY + 17 && mY <= cfgY + 29) {
            ConfigManager.save(cfgName);
            return true;
        }
        if (mX >= tx + 6 && mX <= tx + colW - 6 && mY >= cfgY + 32 && mY <= cfgY + 44) {
            ConfigManager.load(cfgName);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (bindingModule != null && verticalAmount != 0) {
            bindingModule.keyBind = verticalAmount > 0 ? -201 : -202;
            bindingModule = null;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) {
                bindingModule.keyBind = 0;
            } else {
                bindingModule.keyBind = keyCode;
            }
            bindingModule = null;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (editingCfg && !cfgName.isEmpty()) cfgName = cfgName.substring(0, cfgName.length() - 1);
            else if (!editingCfg && !search.isEmpty()) search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (Character.isLetterOrDigit(chr) || chr == '_' || chr == ' ') {
            if (editingCfg && cfgName.length() < 12) cfgName += chr;
            else if (!editingCfg && search.length() < 18) search += chr;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
