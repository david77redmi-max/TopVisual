package ru.topvisual.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public class Module {
    public enum Category {
        COMBAT("Combat"),
        MISC("Misc"),
        GRAPHICS("Graphics"),
        DISPLAY("Display");

        public final String title;
        Category(String title) { this.title = title; }
    }

    public final String name;
    public final Category category;
    public boolean enabled;
    public boolean expanded;
    public int keyBind = 0; // >0 клавиша, <= -100 кнопка мыши, -201/-202 колёсико
    public float animProgress = 0f;

    // Параметры для перетаскиваемого HUD (когда открыт чат)
    public boolean isHudWidget = false;
    public float hudX = 10f, hudY = 10f;
    public float hudW = 80f, hudH = 20f;
    public float hudScale = 1.0f; // 1.0 = 100%

    public final List<Setting> settings = new ArrayList<>();

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    public Module(String name, Category category, boolean defaultEnabled) {
        this.name = name;
        this.category = category;
        this.enabled = defaultEnabled;
    }

    public void toggle() {
        this.enabled = !this.enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient client) {}
    public void onTrigger(MinecraftClient client) {} // Срабатывает при нажатии бинда (для ClickAction / ClickFriend)
    public void onHudRender(DrawContext context, float scale) {}

    public String getBindName() {
        if (keyBind == 0) return "Нет";
        if (keyBind == -201) return "Колесо Вверх";
        if (keyBind == -202) return "Колесо Вниз";
        if (keyBind <= -100) {
            int btn = -100 - keyBind;
            return switch (btn) {
                case 0 -> "ЛКМ";
                case 1 -> "ПКМ";
                case 2 -> "СКМ (Колесо)";
                default -> "Мышь " + (btn + 1);
            };
        }
        String kn = GLFW.glfwGetKeyName(keyBind, 0);
        if (kn != null) return kn.toUpperCase();
        return switch (keyBind) {
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCTRL";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LALT";
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            default -> "KEY " + keyBind;
        };
    }

    public static class Setting {
        public final String name;
        public final int type; // 0 = bool, 1 = slider, 2 = mode
        public boolean boolVal;
        public float floatVal, min, max, step;
        public List<String> modes;
        public int modeIndex;

        public Setting(String name, boolean defaultVal) {
            this.name = name;
            this.type = 0;
            this.boolVal = defaultVal;
        }

        public Setting(String name, float val, float min, float max, float step) {
            this.name = name;
            this.type = 1;
            this.floatVal = val;
            this.min = min;
            this.max = max;
            this.step = step;
        }

        public Setting(String name, List<String> modes, int defaultIdx) {
            this.name = name;
            this.type = 2;
            this.modes = modes;
            this.modeIndex = defaultIdx;
        }

        public String getCurrentMode() {
            return (modes != null && !modes.isEmpty()) ? modes.get(modeIndex % modes.size()) : "";
        }
    }
}
