package ru.topvisual.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import ru.topvisual.manager.ClientManagers;
import ru.topvisual.render.RenderEngine;
import ru.topvisual.render.WorldRenderEngine;
import ru.topvisual.theme.ThemeManager;

import java.util.*;

public class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<>();
    private static boolean wasDead = false;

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
        targetEsp.settings.add(new Module.Setting("Режим", List.of("Кольца", "Души", "Сфера", "Молнии"), 0));
        targetEsp.settings.add(new Module.Setting("Размер", 1.0f, 0.5f, 2.5f, 0.1f));
        MODULES.add(targetEsp);

        String[] combatMods = {
            "HitParticles", "HitBubbles", "CritParticles", "HitSound", "DamageNumbers",
            "KillEffect", "JumpCircle", "ReachCircles", "TotemPop", "Trajectories"
        };
        for (String name : combatMods) {
            MODULES.add(new Module(name, Module.Category.COMBAT, name.equals("HitParticles") || name.equals("JumpCircle") || name.equals("DamageNumbers")));
        }

        // ==================== MISC ====================
        Module autoSprint = new Module("AutoSprint", Module.Category.MISC, true) {
            @Override
            public void onTick(MinecraftClient mc) {
                if (mc.player != null && mc.player.forwardSpeed > 0 && !mc.player.isSneaking() && !mc.player.horizontalCollision) {
                    mc.player.setSprinting(true);
                }
            }
        };
        MODULES.add(autoSprint);

        Module macros = new Module("Macros", Module.Category.MISC, true);
        macros.settings.add(new Module.Setting("Команда", List.of("/spawn", "/hub", "/home", "/rtp", "/ec", "/warp pvp"), 0));
        MODULES.add(macros);

        Module menuScale = new Module("MenuScale", Module.Category.MISC, true);
        menuScale.settings.add(new Module.Setting("Масштаб %", 100f, 65f, 145f, 5f));
        MODULES.add(menuScale);

        Module zoom = new Module("Zoom", Module.Category.MISC, true);
        zoom.settings.add(new Module.Setting("Кратность", 3.5f, 1.5f, 10.0f, 0.5f));
        MODULES.add(zoom);

        Module noWeather = new Module("NoWeather", Module.Category.MISC, true) {
            @Override
            public void onTick(MinecraftClient mc) {
                if (mc.world != null) mc.world.setRainGradient(0f);
            }
        };
        MODULES.add(noWeather);

        Module noBad = new Module("NoBadEffects", Module.Category.MISC, true) {
            @Override
            public void onTick(MinecraftClient mc) {
                if (mc.player != null) {
                    mc.player.removeStatusEffect(StatusEffects.BLINDNESS);
                    mc.player.removeStatusEffect(StatusEffects.NAUSEA);
                }
            }
        };
        MODULES.add(noBad);

        Module deathCoords = new Module("DeathCoords", Module.Category.MISC, true) {
            @Override
            public void onTick(MinecraftClient mc) {
                if (mc.player == null) return;
                boolean dead = mc.player.isDead() || mc.player.getHealth() <= 0f;
                if (dead && !wasDead) {
                    mc.player.sendMessage(Text.literal(String.format("§7[§bTopVisual§7] Смерть на: §f%.0f, %.0f, %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ())), false);
                }
                wasDead = dead;
            }
        };
        MODULES.add(deathCoords);

        MODULES.add(new Module("NoHurtCam", Module.Category.MISC, true));
        MODULES.add(new Module("NameProtect", Module.Category.MISC));
        MODULES.add(new Module("BetterChat", Module.Category.MISC, true));

        // ==================== GRAPHICS ====================
        MODULES.add(new Module("Fullbright", Module.Category.GRAPHICS, true));

        Module swing = new Module("SwingAnimation", Module.Category.GRAPHICS, true);
        swing.settings.add(new Module.Setting("Режим", List.of("Smooth", "Block", "Spin", "Bonk"), 0));
        swing.settings.add(new Module.Setting("Скорость", 1.0f, 0.2f, 3.0f, 0.1f));
        MODULES.add(swing);

        String[] graphicsMods = {
            "ESP", "Chams", "NameTags", "Tracers", "Arrows", "ChinaHat", "Halo",
            "Trails", "Breadcrumbs", "StorageESP", "HoleESP", "ItemPhysics", "NoFire", "ViewModel"
        };
        for (String name : graphicsMods) {
            MODULES.add(new Module(name, Module.Category.GRAPHICS, name.equals("ESP") || name.equals("NameTags") || name.equals("Trails")));
        }
        // ==================== DISPLAY (Умный HUD) ====================
        Module watermark = new Module("Watermark", Module.Category.DISPLAY, true) {
            { isHudWidget = true; hudX = 8; hudY = 8; }
            @Override
            public void onHudRender(DrawContext ctx, float scale) {
                MinecraftClient mc = MinecraftClient.getInstance();
                String txt = "Top Visual  |  " + mc.getSession().getUsername() + "  |  " + mc.getCurrentFps() + " FPS";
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

        Module comboHud = new Module("ComboCounter", Module.Category.DISPLAY, true) {
            { isHudWidget = true; hudX = 8; hudY = 76; }
            @Override
            public void onHudRender(DrawContext ctx, float scale) {
                MinecraftClient mc = MinecraftClient.getInstance();
                String txt = "Combo: " + WorldRenderEngine.currentCombo + "x";
                hudW = mc.textRenderer.getWidth(txt) + 14;
                hudH = 18;
                RenderEngine.drawRoundedRect(ctx, 0, 0, hudW, hudH, 5, 0xE0141418);
                ctx.drawTextWithShadow(mc.textRenderer, txt, 7, 5, ThemeManager.getColor(1));
            }
        };
        MODULES.add(comboHud);

        Module bpsHud = new Module("BPS", Module.Category.DISPLAY, true) {
            { isHudWidget = true; hudX = 8; hudY = 98; }
            @Override
            public void onHudRender(DrawContext ctx, float scale) {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player == null) return;
                double dx = mc.player.getX() - mc.player.lastRenderX;
                double dz = mc.player.getZ() - mc.player.lastRenderZ;
                double bps = Math.hypot(dx, dz) * 20.0;
                String txt = String.format("Speed: %.1f b/s", bps);
                hudW = mc.textRenderer.getWidth(txt) + 14;
                hudH = 18;
                RenderEngine.drawRoundedRect(ctx, 0, 0, hudW, hudH, 5, 0xE0141418);
                ctx.drawTextWithShadow(mc.textRenderer, txt, 7, 5, ThemeManager.getColor(3));
            }
        };
        MODULES.add(bpsHud);
        Module totemHud = new Module("TotemCounter", Module.Category.DISPLAY, true) {
            { isHudWidget = true; hudX = 8; hudY = 120; }
            @Override
            public void onHudRender(DrawContext ctx, float scale) {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player == null) return;
                int count = 0;
                for (int i = 0; i < mc.player.getInventory().size(); i++) {
                    ItemStack st = mc.player.getInventory().getStack(i);
                    if (st.isOf(Items.TOTEM_OF_UNDYING)) count += st.getCount();
                }
                String txt = "Totems: " + count;
                hudW = mc.textRenderer.getWidth(txt) + 14;
                hudH = 18;
                RenderEngine.drawRoundedRect(ctx, 0, 0, hudW, hudH, 5, 0xE0141418);
                ctx.drawTextWithShadow(mc.textRenderer, txt, 7, 5, count > 0 ? 0xFFFFD54F : 0xFFFF5555);
            }
        };
        MODULES.add(totemHud);

        Module potions = new Module("Potions", Module.Category.DISPLAY, true) {
            { isHudWidget = true; hudX = 8; hudY = 144; }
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
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                int x = 4;
                for (EquipmentSlot slot : slots) {
                    ItemStack stack = mc.player.getEquippedStack(slot);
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
            { isHudWidget = true; hudX = 8; hudY = 200; }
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
        int prevSlot = mc.player.getInventory().getSelectedSlot();
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(targetItem)) {
                mc.player.getInventory().setSelectedSlot(i);
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                if (returnSlot) {
                    mc.player.getInventory().setSelectedSlot(prevSlot);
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
