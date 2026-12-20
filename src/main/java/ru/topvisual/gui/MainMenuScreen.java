package ru.topvisual.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import ru.topvisual.TopVisualClient;
import ru.topvisual.render.RenderEngine;
import ru.topvisual.theme.ThemeManager;

import java.util.Random;

public class MainMenuScreen extends Screen {
    private static class Drop {
        float x, y, spd, len;
        Drop(int w, int h, Random r) {
            x = r.nextFloat() * (w + 200);
            y = r.nextFloat() * h;
            spd = 7f + r.nextFloat() * 9f;
            len = 10f + r.nextFloat() * 14f;
        }
    }

    private Drop[] drops;
    private float openAnim = 0f;
    private final String[] items = {"Одиночная игра", "Мультиплеер", "Темы и Настройки", "Настройки игры", "Выйти"};
    private final float[] hover = new float[5];

    public MainMenuScreen() {
        super(Text.literal("Top Visual"));
    }

    @Override
    protected void init() {
        Random r = new Random();
        drops = new Drop[150];
        for (int i = 0; i < drops.length; i++) drops[i] = new Drop(width, height, r);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        openAnim = RenderEngine.lerp(openAnim, 1f, 0.08f);
        ctx.fillGradient(0, 0, width, height, 0xFF1A212B, 0xFF0C0F14);

        int topY = (int) (height * 0.34f);
        RenderEngine.drawRoundedRect(ctx, width * 0.18f, topY, width * 0.64f, height - topY + 10, 4, 0xFF141A22);
        for (int y = topY + 18; y < height - 15; y += 26) {
            for (int x = (int) (width * 0.21f); x < width * 0.78f; x += 28) {
                boolean lit = ((x * 11 + y * 7) % 17 == 0);
                ctx.fill(x, y, x + 14, y + 16, lit ? 0x66E0A858 : 0xFF1C242F);
            }
        }

        if (drops != null) {
            for (Drop d : drops) {
                d.x -= d.spd * 0.35f;
                d.y += d.spd;
                if (d.y > height) { d.y = -20; d.x = (float) (Math.random() * (width + 200)); }
                for (int s = 0; s < (int) d.len; s += 2) {
                    ctx.fill((int) (d.x - s * 0.35f), (int) (d.y + s),
                             (int) (d.x - s * 0.35f) + 1, (int) (d.y + s + 2), 0x45A8C4E0);
                }
            }
        }

        ctx.drawTextWithShadow(textRenderer, "Оригинальное меню", 10, 10, 0x99FFFFFF);

        int cx = width / 2;
        int sy = height / 2 - 66 + (int) ((1f - openAnim) * 16);
        int accent = ThemeManager.getColor(0);

        ctx.drawCenteredTextWithShadow(textRenderer, "Top Visual", cx, sy - 34, accent);
        ctx.drawCenteredTextWithShadow(textRenderer, "Спасибо за использование Top Visual", cx, sy - 20, 0x99CCCCCC);

        int bw = 162, bh = 22;
        for (int i = 0; i < items.length; i++) {
            int bx = cx - bw / 2;
            int by = sy + i * 27;
            boolean hov = mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh;
            hover[i] = RenderEngine.lerp(hover[i], hov ? 1f : 0f, 0.18f);

            float expand = hover[i] * 3f;
            if (hov) RenderEngine.drawGlow(ctx, bx - expand, by, bw + expand * 2, bh, 6, i == 4 ? 0xFFFF5555 : accent, 3);
            RenderEngine.drawRoundedRect(ctx, bx - expand, by, bw + expand * 2, bh, 6, hov ? 0xE6242830 : 0xCC181B20);

            int tCol = (i == 4) ? 0xFFFF5E5E : (hov ? accent : 0xFFE5E5E5);
            ctx.drawCenteredTextWithShadow(textRenderer, items[i], cx, by + 7, tCol);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        if (mouseX <= 125 && mouseY <= 24) {
            TopVisualClient.useOriginalMenu = true;
            client.setScreen(new TitleScreen());
            return true;
        }
        int cx = width / 2, sy = height / 2 - 66, bw = 162, bh = 22;
        for (int i = 0; i < items.length; i++) {
            int bx = cx - bw / 2, by = sy + i * 27;
            if (mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh) {
                switch (i) {
                    case 0 -> client.setScreen(new SelectWorldScreen(this));
                    case 1 -> client.setScreen(new MultiplayerScreen(this));
                    case 2 -> client.setScreen(new ClickGuiScreen());
                    case 3 -> client.setScreen(new OptionsScreen(this, client.options));
                    case 4 -> client.scheduleStop();
                }
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }
}
