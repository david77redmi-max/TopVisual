package ru.topvisual.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import ru.topvisual.manager.ClientManagers;
import ru.topvisual.render.RenderEngine;
import ru.topvisual.theme.ThemeManager;

import java.util.*;

public class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<>();

    public static void init() {
        MODULES.clear();

        // ==================== COMBAT ====================
        Module clickPearl = new Module("ClickPearl", Module.Category.COMBAT, true) {
            @Override
            public void onTrigger(MinecraftClient mc) {
                if (enabled) useHotbarItem(mc, Items.ENDER_PEARL);
            }
        };
        clickPearl.settings.add(new Module.Setting("Возврат слота", true));
        MODULES.add(clickPearl);

        Module clickFirework = new Module("ClickFirework", Module.Category.COMBAT, true) {
            @Override
            public void onTrigger(MinecraftClient mc) {
                if (enabled) useHotbarItem(mc, Items.FIREWORK_ROCKET);
            }
        };
        clickFirework.settings.add(new Module.Setting("Возврат слота", true));
        MODULES.add(clickFirework);

        Module clickFriend = new Module("ClickFriend", Module.Category.COMBAT, true) {
            @Override
            public void onTrigger(MinecraftClient mc) {
                if (!enabled || mc.crosshairTarget == null) return;
                if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof PlayerEntity p) {
                    ClientManagers.toggleFriend(p.getName().getString());
                }
            }
        };
        MODULES.add(clickFriend);

        Module targetEsp = new Module("TargetESP", Module.Category.COMBAT, true);
        targetEsp.settings.add(new Module.Setting("Режим", List.of("Кольца", "Призраки", "Сфера"), 0));
        targetEsp.settings.add(new Module.Setting("Скорость", 1.2f, 0.3f, 3.0f, 0.1f));
        targetEsp.settings.add(new Module.Setting("Радиус", 0.85f, 0.4f, 1.8f, 0.05f));
        MODULES.add(targetEsp);

        Module hitParticles = new Module("HitParticles", Module.Category.COMBAT, true);
        hitParticles.settings.add(new Module.Setting("Форма", List.of("Звёзды", "Сферы", "Сердца", "Молнии"), 0));
        hitParticles.settings.add(new Module.Setting("Количество", 16f, 5f, 40f, 1f));
        MODULES.add(hitParticles);

        Module hitBubbles = new Module("HitBubbles", Module.Category.COMBAT);
        hitBubbles.settings.add(new Module.Setting("Размер", 1.0f, 0.4f, 2.5f, 0.1f));
        MODULES.add(hitBubbles);

        Module critParticles = new Module("CritParticles", Module.Category.COMBAT, true);
        critParticles.settings.add(new Module.Setting("Множитель", 1.5f, 0.5f, 3.0f, 0.1f));
        MODULES.add(critParticles);

        Module jumpCircle = new Module("JumpCircle", Module.Category.COMBAT, true);
        jumpCircle.settings.add(new Module.Setting("Стиль", List.of("Волна", "Двойной", "Неон"), 0));
        jumpCircle.settings.add(new Module.Setting("Радиус", 1.2f, 0.5f, 2.5f, 0.1f));
        jumpCircle.settings.add(new Module.Setting("Длительность", 1.2f, 0.5f, 3.0f, 0.1f));
        MODULES.add(jumpCircle);

        MODULES.add(new Module("KillEffect", Module.Category.COMBAT));
        MODULES.add(new Module("DamageNumbers", Module.Category.COMBAT, true));
        MODULES.add(new Module("TotemPop", Module.Category.COMBAT, true));
        MODULES.add(new Module("Trajectories", Module.Category.COMBAT));

        // ==================== MISC ====================
        Module autoSprint = new Module("AutoSprint", Module.Category.MISC, true) {
            @Override
            public void onTick(MinecraftClient mc) {
                if (mc.player != null && mc.player.forwardSpeed > 0 && !mc.player.isSneaking() && !mc.player.horizontalCollision) {
                    mc.player.setSprinting(true);
                }
            }
        };
        autoSprint.settings.add(new Module.Setting("Все стороны", false));
        MODULES.add(autoSprint);

        Module macros = new Module("Macros", Module.Category.MISC, true);
        macros.settings.add(new Module.Setting("Пресет", List.of("/spawn", "/hub", "/home", "/rtp", "/ec"), 0));
        MODULES.add(macros);

        Module menuScale = new Module("MenuScale", Module.Category.MISC, true);
        menuScale.settings.add(new Module.Setting("Масштаб %", 100f, 65f, 145f, 5f));
        MODULES.add(menuScale);

        Module zoom = new Module("Zoom", Module.Category.MISC, true);
        zoom.settings.add(new Module.Setting("Кратность", 3.5f, 1.5f, 10.0f, 0.5f));
        zoom.settings.add(new Module.Setting("Плавность", true));
        MODULES.add(zoom);

        MODULES.add(new Module("NoHurtCam", Module.Category.MISC, true));
        MODULES.add(new Module("NameProtect", Module.Category.MISC));
        MODULES.add(new Module("FreeLook", Module.Category.MISC));
        MODULES.add(new Module("BetterChat", Module.Category.MISC, true));

        // ==================== GRAPHICS ====================
        MODULES.add(new Module("Fullbright", Module.Category.GRAPHICS, true));

        Module swing = new Module("SwingAnimation", Module.Category.GRAPHICS, true);
        swing.settings.add(new Module.Setting("Режим", List.of("Smooth", "Block", "Spin", "Bonk", "Push"), 0));
        swing.settings.add(new Module.Setting("Скорость", 1.0f, 0.2f, 3.0f, 0.1f));
        swing.settings.add(new Module.Setting("Сила", 1.0f, 0.3f, 2.0f, 0.1f));
        MODULES.add(swing);

        Module chinaHat = new Module("ChinaHat", Module.Category.GRAPHICS);
        chinaHat.settings.add(new Module.Setting("Ширина", 0.65f, 0.3f, 1.2f, 0.05f));
        chinaHat.settings.add(new Module.Setting("Высота", 0.35f, 0.15f, 0.7f, 0.05f));
        chinaHat.settings.add(new Module.Setting("Показывать в 1-м лице", false));
        MODULES.add(chinaHat);

        Module halo = new Module("Halo", Module.Category.GRAPHICS);
        halo.settings.add(new Module.Setting("Высота", 0.35f, 0.1f, 0.8f, 0.05f));
        MODULES.add(halo);

        Module trails = new Module("Trails", Module.Category.GRAPHICS, true);
        trails.settings.add(new Module.Setting("Длина", 25f, 10f, 60f, 5f));
        MODULES.add(trails);

        Module esp = new Module("ESP", Module.Category.GRAPHICS, true);
        esp.settings.add(new Module.Setting("Игроки", true));
        esp.settings.add(new Module.Setting("Друзья зелёным", true));
        esp.settings.add(new Module.Setting("Свечение", true));
        MODULES.add(esp);

        Module viewModel = new Module("ViewModel", Module.Category.GRAPHICS);
        viewModel.settings.add(new Module.Setting("X смещение", 0.0f, -1.0f, 1.0f, 0.05f));
        viewModel.settings.add(new Module.Setting("Y смещение", 0.0f, -1.0f, 1.0f, 0.05f));
        viewModel.settings.add(new Module.Setting("Z смещение", 0.0f, -1.0f, 1.0f, 0.05f));
        MODULES.add(viewModel);

        MODULES.add(new Module("Wings", Module.Category.GRAPHICS));
        MODULES.add(new Module("Capes", Module.Category.GRAPHICS, true));
        MODULES.add(new Module("ItemPhysics", Module.Category.GRAPHICS, true));
        MODULES.add(new Module("EnchantGlint", Module.Category.GRAPHICS, true));
        MODULES.add(new Module("CustomWorld", Module.Category.GRAPHICS));
        // ==================== DISPLAY (Умный HUD) ====================
        Module watermark = new Module("Watermark", Module.Category.DISPLAY, true) {
            { isHudWidget = true; hudX = 8; hudY = 8; }
            @Override
            public void onHudRender(DrawContext ctx, float scale) {
                MinecraftClient mc = MinecraftClient.getInstance();
                String user = mc.getSession().getUsername();
                String txt = "Top Visual  |  " + user + "  |  " + mc.getCurrentFps() + " FPS";
                hudW = mc.textRenderer.getWidth(txt) + 16;
                hudH = 20;
                int col = ThemeManager.getColor(0);
                RenderEngine.drawGlow(ctx, 0, 0, hudW, hudH, 6, col, 4);
                RenderEngine.drawRoundedRect(ctx, 0, 0, hudW, hudH, 6, 0xE0141418);
                RenderEngine.drawRoundedRect(ctx, 4, 0, hudW - 8, 2, 1, col);
                ctx.drawTextWithShadow(mc.textRenderer, txt, 8, 6, 0xFFFFFFFF);
            }
        };
        MODULES.add(watermark);

        Module arrayList = new Module("ArrayList", Module.Category.DISPLAY, true) {
            { isHudWidget = true; hudX = 340; hudY = 8; }
            @Override
            public void onHudRender(DrawContext ctx, float scale) {
                MinecraftClient mc = MinecraftClient.getInstance();
                List<Module> active = MODULES.stream()
                        .filter(m -> m.enabled && !m.isHudWidget)
                        .sorted(Comparator.comparingInt((Module m) -> mc.textRenderer.getWidth(m.name)).reversed())
                        .toList();
                int y = 0, idx = 0, maxW = 65;
                for (Module m : active) {
                    int tw = mc.textRenderer.getWidth(m.name) + 12;
                    if (tw > maxW) maxW = tw;
                    int col = ThemeManager.getColor(idx++);
                    RenderEngine.drawRoundedRect(ctx, 0, y, tw, 13, 4, 0xCC141418);
                    RenderEngine.drawRoundedRect(ctx, 0, y + 2, 2, 9, 1, col);
                    ctx.drawTextWithShadow(mc.textRenderer, m.name, 6, y + 3, col);
                    y += 14;
                }
                hudW = maxW;
                hudH = Math.max(18, y);
            }
        };
        MODULES.add(arrayList);

        Module keyBinds = new Module("KeyBinds", Module.Category.DISPLAY, true) {
            { isHudWidget = true; hudX = 8; hudY = 36; }
            @Override
            public void onHudRender(DrawContext ctx, float scale) {
                MinecraftClient mc = MinecraftClient.getInstance();
                List<Module> bound = MODULES.stream().filter(m -> m.keyBind != 0).toList();
                hudW = 112;
                hudH = 20 + Math.max(1, bound.size()) * 12;
                int col = ThemeManager.getColor(2);
                RenderEngine.drawGlow(ctx, 0, 0, hudW, hudH, 6, col, 3);
                RenderEngine.drawRoundedRect(ctx, 0, 0, hudW, hudH, 6, 0xE0141418);
                RenderEngine.drawRoundedRect(ctx, 4, 0, hudW - 8, 2, 1, col);
                ctx.drawTextWithShadow(mc.textRenderer, "KeyBinds", 7, 5, 0xFFFFFFFF);
                if (bound.isEmpty()) {
                    ctx.drawTextWithShadow(mc.textRenderer, "Нет биндов", 7, 18, 0xFF777777);
                } else {
                    int y = 18;
                    for (Module m : bound) {
                        ctx.drawTextWithShadow(mc.textRenderer, m.name, 7, y, m.enabled ? col : 0xFFBBBBBB);
                        String b = "[" + m.getBindName() + "]";
                        ctx.drawTextWithShadow(mc.textRenderer, b, (int) hudW - mc.textRenderer.getWidth(b) - 6, y, 0xFF888888);
                        y += 12;
                    }
                }
            }
        };
        MODULES.add(keyBinds);
        Module potions = new Module("Potions", Module.Category.DISPLAY, true) {
            { isHudWidget = true; hudX = 8; hudY = 100; }
            @Override
            public void onHudRender(DrawContext ctx, float scale) {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player == null) return;
                Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
                if (effects.isEmpty() && mc.currentScreen == null) return;
                hudW = 110;
                hudH = 20 + Math.max(1, effects.size()) * 12;
                int col = ThemeManager.getColor(3);
                RenderEngine.drawRoundedRect(ctx, 0, 0, hudW, hudH, 6, 0xE0141418);
                RenderEngine.drawRoundedRect(ctx, 4, 0, hudW - 8, 2, 1, col);
                ctx.drawTextWithShadow(mc.textRenderer, "Potions", 7, 5, 0xFFFFFFFF);
                if (effects.isEmpty()) {
                    ctx.drawTextWithShadow(mc.textRenderer, "Пусто", 7, 18, 0xFF777777);
                } else {
                    int y = 18;
                    for (StatusEffectInstance eff : effects) {
                        String name = eff.getEffectType().value().getName().getString();
                        int sec = eff.getDuration() / 20;
                        String time = String.format("%d:%02d", sec / 60, sec % 60);
                        ctx.drawTextWithShadow(mc.textRenderer, name, 7, y, 0xFFDDDDDD);
                        ctx.drawTextWithShadow(mc.textRenderer, time, (int) hudW - mc.textRenderer.getWidth(time) - 6, y, col);
                        y += 12;
                    }
                }
            }
        };
        MODULES.add(potions);

        Module targetHud = new Module("TargetHUD", Module.Category.DISPLAY, true) {
            private float smoothHp = 1.0f;
            { isHudWidget = true; hudX = 190; hudY = 150; }
            @Override
            public void onHudRender(DrawContext ctx, float scale) {
                MinecraftClient mc = MinecraftClient.getInstance();
                PlayerEntity target = null;
                if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof PlayerEntity p) {
                    target = p;
                } else if (mc.currentScreen != null) {
                    target = mc.player;
                }
                if (target == null) return;
                hudW = 128;
                hudH = 36;
                int col = ThemeManager.getColor(1);
                String name = target.getName().getString();
                boolean friend = ClientManagers.isFriend(name);
                float targetHp = Math.min(1f, target.getHealth() / Math.max(1f, target.getMaxHealth()));
                smoothHp = RenderEngine.lerp(smoothHp, targetHp, 0.15f);

                RenderEngine.drawGlow(ctx, 0, 0, hudW, hudH, 7, friend ? 0xFF55FF55 : col, 4);
                RenderEngine.drawRoundedRect(ctx, 0, 0, hudW, hudH, 7, 0xE6141418);
                ctx.drawTextWithShadow(mc.textRenderer, name, 8, 6, friend ? 0xFF55FF55 : 0xFFFFFFFF);
                String hpTxt = String.format("%.1f HP", target.getHealth());
                ctx.drawTextWithShadow(mc.textRenderer, hpTxt, (int) hudW - mc.textRenderer.getWidth(hpTxt) - 8, 6, 0xFFBBBBBB);

                RenderEngine.drawRoundedRect(ctx, 8, 22, 112, 7, 3, 0xFF25252D);
                RenderEngine.drawRoundedRect(ctx, 8, 22, Math.max(6, 112 * smoothHp), 7, 3, friend ? 0xFF55FF55 : col);
            }
        };
        MODULES.add(targetHud);

        Module armorHud = new Module("ArmorHUD", Module.Category.DISPLAY, true) {
            { isHudWidget = true; hudX = 190; hudY = 200; }
            @Override
            public void onHudRender(DrawContext ctx, float scale) {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player == null) return;
                hudW = 76;
                hudH = 22;
                RenderEngine.drawRoundedRect(ctx, 0, 0, hudW, hudH, 6, 0xCC141418);
                int x = 4;
                for (ItemStack stack : mc.player.getArmorItems()) {
                    if (!stack.isEmpty()) {
                        ctx.drawItem(stack, x, 3);
                        ctx.drawStackOverlay(mc.textRenderer, stack, x, 3);
                    }
                    x += 17;
                }
            }
        };
        MODULES.add(armorHud);

        Module coords = new Module("Coords", Module.Category.DISPLAY, true) {
            { isHudWidget = true; hudX = 8; hudY = 185; }
            @Override
            public void onHudRender(DrawContext ctx, float scale) {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player == null) return;
                String txt = String.format("XYZ: %.0f, %.0f, %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
                hudW = mc.textRenderer.getWidth(txt) + 14;
                hudH = 18;
                RenderEngine.drawRoundedRect(ctx, 0, 0, hudW, hudH, 5, 0xE0141418);
                ctx.drawTextWithShadow(mc.textRenderer, txt, 7, 5, ThemeManager.getColor(4));
            }
        };
        MODULES.add(coords);
    }

    private static void useHotbarItem(MinecraftClient mc, Item targetItem) {
        if (mc.player == null || mc.interactionManager == null) return;
        Module mod = getByName(targetItem == Items.ENDER_PEARL ? "ClickPearl" : "ClickFirework");
        boolean returnSlot = mod == null || mod.settings.isEmpty() || mod.settings.get(0).boolVal;
        int prevSlot = mc.player.getInventory().selectedSlot;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(targetItem)) {
                mc.player.getInventory().selectedSlot = i;
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                if (returnSlot) {
                    mc.player.getInventory().selectedSlot = prevSlot;
                }
                return;
            }
        }
    }

    public static Module getByName(String name) {
        return MODULES.stream().filter(m -> m.name.equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public static boolean isEnabled(String name) {
        Module m = getByName(name);
        return m != null && m.enabled;
    }

    public static float getMenuScale() {
        Module m = getByName("MenuScale");
        if (m != null && !m.settings.isEmpty()) return m.settings.get(0).floatVal / 100f;
        return 1.0f;
    }
}
