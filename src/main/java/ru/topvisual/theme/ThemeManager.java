package ru.topvisual.theme;

import ru.topvisual.render.RenderEngine;
import java.util.ArrayList;
import java.util.List;

public class ThemeManager {
    public record ClientTheme(String name, int primary, int secondary) {}

    public static final List<ClientTheme> THEMES = new ArrayList<>();
    public static ClientTheme currentTheme;

    public static void init() {
        THEMES.clear();
        THEMES.add(new ClientTheme("Черно-белый", 0xFFFFFFFF, 0xFF888888));
        THEMES.add(new ClientTheme("Черный", 0xFF45454A, 0xFF1E1E22));
        THEMES.add(new ClientTheme("Осенний лес", 0xFFFF8C42, 0xFFD94E34));
        THEMES.add(new ClientTheme("Безупречный", 0xFFFF758C, 0xFFFF7EB3));
        THEMES.add(new ClientTheme("Сладкие Мечты", 0xFFA18CD1, 0xFFFBC2EB));
        THEMES.add(new ClientTheme("Космос", 0xFF4FACFE, 0xFF00F2FE));
        THEMES.add(new ClientTheme("Закат", 0xFFFA709A, 0xFFFEE140));
        THEMES.add(new ClientTheme("Молочный шоколад", 0xFFD4A373, 0xFF8D5B4C));
        THEMES.add(new ClientTheme("Арктическ сияние", 0xFF43E97B, 0xFF38F9D7));
        THEMES.add(new ClientTheme("Самурай", 0xFFFF0844, 0xFFFFB199));
        THEMES.add(new ClientTheme("Загадка радуги", 0xFF667EEA, 0xFF764BA2));
        THEMES.add(new ClientTheme("Гармония весны", 0xFF96E6A1, 0xFFD4FC79));
        THEMES.add(new ClientTheme("Тропа зелени", 0xFF11998E, 0xFF38EF7D));
        currentTheme = THEMES.get(0);
    }

    public static int getColor(int offset) {
        if (currentTheme == null) init();
        float wave = (float) ((Math.sin((System.currentTimeMillis() + offset * 140L) / 650.0) + 1.0) / 2.0);
        return RenderEngine.interpolateColor(currentTheme.primary(), currentTheme.secondary(), wave);
    }
}
