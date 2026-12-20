package ru.topvisual.render;

import net.minecraft.block.Blocks;
import net.minecraft.block.entity.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.topvisual.manager.ClientManagers;
import ru.topvisual.module.Module;
import ru.topvisual.module.ModuleManager;
import ru.topvisual.theme.ThemeManager;

import java.util.ArrayList;
import java.util.List;

public class WorldRenderEngine {
    private record JumpWave(Vec3d pos, long time) {}
    private record HitDot(Vec3d pos, Vec3d vel, long time, boolean isKill) {}
    private record HitBubble(Vec3d pos, long time) {}
    private record DmgText(Vec3d pos, String text, long time) {}
    private record TrailNode(Vec3d pos, long time) {}

    private static final List<JumpWave> JUMPS = new ArrayList<>();
    private static final List<HitDot> DOTS = new ArrayList<>();
    private static final List<HitBubble> BUBBLES = new ArrayList<>();
    private static final List<DmgText> DAMAGES = new ArrayList<>();
    private static final List<TrailNode> TRAIL = new ArrayList<>();

    private static boolean wasOnGround = true;
    private static LivingEntity lastTarget = null;
    private static float lastTargetHp = 20f;
    private static int lastHurtTime = 0;
    public static int currentCombo = 0;

    public static void onTick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        long now = System.currentTimeMillis();

        // Прыжок для JumpCircle
        if (wasOnGround && !mc.player.isOnGround() && mc.player.getVelocity().y > 0.1) {
            JUMPS.add(new JumpWave(mc.player.getEntityPos(), now));
        }
        wasOnGround = mc.player.isOnGround();

        // Шлейф для Trails / Breadcrumbs
        if (ModuleManager.isEnabled("Trails") || ModuleManager.isEnabled("Breadcrumbs")) {
            TRAIL.add(new TrailNode(mc.player.getEntityPos().add(0, 0.2, 0), now));
        }

        // Отслеживание ударов, урона, комбо и убийств
        if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity liv) {
            if (lastTarget != liv) {
                lastTarget = liv;
                lastTargetHp = liv.getHealth();
                currentCombo = 0;
            }
            if (liv.hurtTime > 0 && liv.hurtTime != lastHurtTime) {
                currentCombo++;
                float dmg = Math.max(0.5f, lastTargetHp - liv.getHealth());
                lastTargetHp = liv.getHealth();
                Vec3d center = liv.getEntityPos().add(0, liv.getHeight() * 0.6, 0);

                if (ModuleManager.isEnabled("HitSound")) {
                    mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.3f);
                }
                if (ModuleManager.isEnabled("DamageNumbers")) {
                    DAMAGES.add(new DmgText(center.add(0, 0.4, 0), String.format("-%.1f", dmg), now));
                }
                if (ModuleManager.isEnabled("HitBubbles")) {
                    BUBBLES.add(new HitBubble(center, now));
                }
                if (ModuleManager.isEnabled("HitParticles") || ModuleManager.isEnabled("CritParticles")) {
                    int count = ModuleManager.isEnabled("CritParticles") ? 22 : 12;
                    for (int i = 0; i < count; i++) {
                        double ang = (Math.PI * 2 * i) / count;
                        Vec3d vel = new Vec3d(Math.cos(ang) * 0.09, 0.04 + Math.random() * 0.09, Math.sin(ang) * 0.09);
                        DOTS.add(new HitDot(center, vel, now, false));
                    }
                }
                if (liv.getHealth() <= 0 && ModuleManager.isEnabled("KillEffect")) {
                    for (int i = 0; i < 36; i++) {
                        double ang = (Math.PI * 2 * i) / 36.0;
                        Vec3d vel = new Vec3d(Math.cos(ang) * 0.16, 0.08 + Math.random() * 0.18, Math.sin(ang) * 0.16);
                        DOTS.add(new HitDot(center, vel, now, true));
                    }
                }
            }
            lastHurtTime = liv.hurtTime;
        }

        JUMPS.removeIf(j -> now - j.time > 1300);
        DOTS.removeIf(d -> now - d.time > 950);
        BUBBLES.removeIf(b -> now - b.time > 700);
        DAMAGES.removeIf(t -> now - t.time > 1100);
        int maxTrail = ModuleManager.isEnabled("Breadcrumbs") ? 4500 : 1100;
        TRAIL.removeIf(t -> now - t.time > maxTrail);
    }
    public static void renderOverlay(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        long now = System.currentTimeMillis();

        // 1. TargetESP (3 режима: Кольца, Призраки, Сфера)
        if (ModuleManager.isEnabled("TargetESP") && lastTarget instanceof PlayerEntity target && target.isAlive() && mc.player.distanceTo(target) < 8f) {
            float[] p = worldToScreen(mc, target.getEntityPos().add(0, target.getHeight() * 0.55, 0), sw, sh);
            if (p != null) {
                boolean friend = ClientManagers.isFriend(target.getName().getString());
                int col = friend ? 0xFF55FF55 : ThemeManager.getColor(0);
                Module tMod = ModuleManager.getByName("TargetESP");
                int mode = (tMod != null && !tMod.settings.isEmpty()) ? tMod.settings.get(0).modeIndex % 3 : 0;
                float pulse = 15f + (float) Math.sin(now / 180.0) * 4f;

                if (mode == 0) {
                    RenderEngine.drawGlow(ctx, p[0] - pulse, p[1] - pulse, pulse * 2, pulse * 2, pulse, col, 4);
                    RenderEngine.drawRoundedOutline(ctx, p[0] - pulse, p[1] - pulse, pulse * 2, pulse * 2, pulse, col);
                } else if (mode == 1) {
                    for (int i = 0; i < 4; i++) {
                        double a = (now / 260.0) + i * (Math.PI / 2.0);
                        RenderEngine.drawCircle(ctx, p[0] + (float) Math.cos(a) * 18f, p[1] + (float) Math.sin(a) * 10f, 3.8f, col);
                    }
                } else {
                    RenderEngine.drawCircle(ctx, p[0], p[1], pulse, RenderEngine.applyAlpha(col, 0.28f));
                    RenderEngine.drawRoundedOutline(ctx, p[0] - pulse, p[1] - pulse, pulse * 2, pulse * 2, pulse, col);
                }
            }
        }

        // 2. JumpCircle & ReachCircles
        if (ModuleManager.isEnabled("JumpCircle")) {
            for (JumpWave j : JUMPS) {
                float pr = (now - j.time) / 1300f;
                float[] p = worldToScreen(mc, j.pos, sw, sh);
                if (p != null) {
                    float r = 10f + pr * 34f;
                    int col = RenderEngine.applyAlpha(ThemeManager.getColor(1), 1f - pr);
                    RenderEngine.drawRoundedOutline(ctx, p[0] - r, p[1] - r * 0.45f, r * 2, r * 0.9f, r * 0.45f, col);
                }
            }
        }
        if (ModuleManager.isEnabled("ReachCircles")) {
            float[] feet = worldToScreen(mc, mc.player.getEntityPos(), sw, sh);
            if (feet != null) {
                RenderEngine.drawRoundedOutline(ctx, feet[0] - 42, feet[1] - 18, 84, 36, 18, RenderEngine.applyAlpha(ThemeManager.getColor(2), 0.45f));
            }
        }

        // 3. HitParticles, HitBubbles, KillEffect & DamageNumbers
        for (HitDot d : DOTS) {
            float life = (now - d.time) / 950f;
            float[] p = worldToScreen(mc, d.pos.add(d.vel.multiply(life * 14.0)), sw, sh);
            if (p != null) {
                int col = RenderEngine.applyAlpha(d.isKill ? 0xFFFF5555 : ThemeManager.getColor(2), 1f - life);
                RenderEngine.drawCircle(ctx, p[0], p[1], (d.isKill ? 4.2f : 3.2f) * (1f - life), col);
            }
        }
        for (HitBubble b : BUBBLES) {
            float life = (now - b.time) / 700f;
            float[] p = worldToScreen(mc, b.pos, sw, sh);
            if (p != null) {
                float r = 4f + life * 16f;
                RenderEngine.drawRoundedOutline(ctx, p[0] - r, p[1] - r, r * 2, r * 2, r, RenderEngine.applyAlpha(ThemeManager.getColor(3), 1f - life));
            }
        }
        for (DmgText dt : DAMAGES) {
            float life = (now - dt.time) / 1100f;
            float[] p = worldToScreen(mc, dt.pos.add(0, life * 0.6, 0), sw, sh);
            if (p != null) {
                int col = RenderEngine.applyAlpha(ThemeManager.getColor(0), 1f - life);
                ctx.drawTextWithShadow(mc.textRenderer, dt.text, (int) p[0] - 8, (int) p[1], col);
            }
        }

        // 4. Trails & Breadcrumbs + ChinaHat / Halo (в 3-м лице)
        if ((ModuleManager.isEnabled("Trails") || ModuleManager.isEnabled("Breadcrumbs")) && TRAIL.size() > 1) {
            for (int i = 1; i < TRAIL.size(); i++) {
                float[] a = worldToScreen(mc, TRAIL.get(i - 1).pos, sw, sh);
                float[] b = worldToScreen(mc, TRAIL.get(i).pos, sw, sh);
                if (a != null && b != null) drawLine(ctx, a[0], a[1], b[0], b[1], ThemeManager.getColor(i));
            }
        }
        if ((ModuleManager.isEnabled("ChinaHat") || ModuleManager.isEnabled("Halo")) && !mc.options.getPerspective().isFirstPerson()) {
            float[] head = worldToScreen(mc, mc.player.getEntityPos().add(0, mc.player.getHeight() + 0.15, 0), sw, sh);
            if (head != null) {
                int col = ThemeManager.getColor(0);
                RenderEngine.drawRoundedOutline(ctx, head[0] - 16, head[1] - 6, 32, 12, 6, col);
                if (ModuleManager.isEnabled("ChinaHat")) {
                    RenderEngine.drawCircle(ctx, head[0], head[1] - 5, 6f, RenderEngine.applyAlpha(col, 0.55f));
                }
            }
        }
        // 5. ESP, Chams, NameTags, Tracers и Arrows (друзья зелёным)
        boolean esp = ModuleManager.isEnabled("ESP");
        boolean chams = ModuleManager.isEnabled("Chams");
        boolean tags = ModuleManager.isEnabled("NameTags");
        boolean tracers = ModuleManager.isEnabled("Tracers");
        boolean arrows = ModuleManager.isEnabled("Arrows");

        if (esp || chams || tags || tracers || arrows) {
            for (PlayerEntity pl : mc.world.getPlayers()) {
                if (pl == mc.player) continue;
                String name = pl.getName().getString();
                boolean friend = ClientManagers.isFriend(name);
                int col = friend ? 0xFF55FF55 : ThemeManager.getColor(0);

                float[] top = worldToScreen(mc, pl.getEntityPos().add(0, pl.getHeight() + 0.25, 0), sw, sh);
                float[] bot = worldToScreen(mc, pl.getEntityPos(), sw, sh);
                if (top != null && bot != null) {
                    float h = Math.max(12f, bot[1] - top[1]);
                    float w = h * 0.52f;
                    if (chams) {
                        RenderEngine.drawRoundedRect(ctx, bot[0] - w / 2f, top[1], w, h, 3, RenderEngine.applyAlpha(col, 0.25f));
                    }
                    if (esp) {
                        RenderEngine.drawRoundedOutline(ctx, bot[0] - w / 2f, top[1], w, h, 3, col);
                    }
                    if (tags) {
                        String tag = String.format("%s [%.0f HP] %.0fm", name, pl.getHealth(), mc.player.distanceTo(pl));
                        int tw = mc.textRenderer.getWidth(tag) + 6;
                        RenderEngine.drawRoundedRect(ctx, bot[0] - tw / 2f, top[1] - 13, tw, 11, 3, 0xCC141418);
                        ctx.drawTextWithShadow(mc.textRenderer, tag, (int) (bot[0] - tw / 2f + 3), (int) top[1] - 11, col);
                    }
                    if (tracers) {
                        drawLine(ctx, sw / 2f, sh / 2f, bot[0], bot[1], col);
                    }
                } else if (arrows) {
                    double angle = Math.atan2(pl.getZ() - mc.player.getZ(), pl.getX() - mc.player.getX()) - Math.toRadians(mc.player.getYaw()) - Math.PI / 2.0;
                    RenderEngine.drawCircle(ctx, sw / 2f + (float) Math.cos(angle) * 48f, sh / 2f + (float) Math.sin(angle) * 48f, 3.8f, col);
                }
            }
        }

        // 6. StorageESP (сундуки/эндер-сундуки/бочки) и HoleESP (безопасные холки)
        boolean storage = ModuleManager.isEnabled("StorageESP");
        boolean holes = ModuleManager.isEnabled("HoleESP");
        if (storage || holes) {
            BlockPos base = mc.player.getBlockPos();
            for (int dx = -8; dx <= 8; dx++) {
                for (int dy = -3; dy <= 3; dy++) {
                    for (int dz = -8; dz <= 8; dz++) {
                        BlockPos pos = base.add(dx, dy, dz);
                        var state = mc.world.getBlockState(pos);
                        if (storage && (state.isOf(Blocks.CHEST) || state.isOf(Blocks.TRAPPED_CHEST) || state.isOf(Blocks.ENDER_CHEST) || state.isOf(Blocks.BARREL))) {
                            float[] sp = worldToScreen(mc, Vec3d.ofCenter(pos), sw, sh);
                            if (sp != null) {
                                int bCol = state.isOf(Blocks.ENDER_CHEST) ? 0xFFBB66FF : 0xFFFFAA33;
                                RenderEngine.drawRoundedOutline(ctx, sp[0] - 6, sp[1] - 6, 12, 12, 3, bCol);
                            }
                        } else if (holes && state.isAir() && mc.world.getBlockState(pos.up()).isAir()) {
                            var floor = mc.world.getBlockState(pos.down());
                            if (floor.isOf(Blocks.OBSIDIAN) || floor.isOf(Blocks.BEDROCK)) {
                                float[] hp = worldToScreen(mc, Vec3d.ofBottomCenter(pos), sw, sh);
                                if (hp != null) RenderEngine.drawCircle(ctx, hp[0], hp[1], 4f, 0x9955FF55);
                            }
                        }
                    }
                }
            }
        }
    }

    private static float[] worldToScreen(MinecraftClient mc, Vec3d pos, int sw, int sh) {
        Camera cam = mc.gameRenderer.getCamera();
        Vec3d rel = pos.subtract(cam.getCameraPos());
        Vector3f v = new Vector3f((float) rel.x, (float) rel.y, (float) rel.z);
        new Quaternionf(cam.getRotation()).conjugate().transform(v);
        if (v.z >= -0.05f) return null;
        float f = (float) (1.0 / Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2.0));
        float sx = (sw / 2f) * (1f + (v.x * f / ((float) sw / sh)) / -v.z);
        float sy = (sh / 2f) * (1f - (v.y * f) / -v.z);
        return new float[]{sx, sy};
    }

    private static void drawLine(DrawContext ctx, float x1, float y1, float x2, float y2, int color) {
        int steps = (int) Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        for (int i = 0; i <= steps; i += 2) {
            float t = i / (float) Math.max(1, steps);
            int px = Math.round(MathHelper.lerp(t, x1, x2));
            int py = Math.round(MathHelper.lerp(t, y1, y2));
            ctx.fill(px, py, px + 1, py + 1, color);
        }
    }
}
