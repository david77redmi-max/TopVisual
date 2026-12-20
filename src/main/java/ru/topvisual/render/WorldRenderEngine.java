package ru.topvisual.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.topvisual.manager.ClientManagers;
import ru.topvisual.module.ModuleManager;
import ru.topvisual.theme.ThemeManager;

import java.util.ArrayList;
import java.util.List;

public class WorldRenderEngine {
    private record JumpWave(Vec3d pos, long time) {}
    private record HitDot(Vec3d pos, Vec3d vel, long time) {}

    private static final List<JumpWave> JUMPS = new ArrayList<>();
    private static final List<HitDot> DOTS = new ArrayList<>();
    private static boolean wasOnGround = true;
    private static Entity lastTarget = null;
    private static int lastHurtTime = 0;

    public static void onTick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;

        if (wasOnGround && !mc.player.isOnGround() && mc.player.getVelocity().y > 0.1) {
            JUMPS.add(new JumpWave(mc.player.getEntityPos(), System.currentTimeMillis()));
        }
        wasOnGround = mc.player.isOnGround();

        if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity liv) {
            lastTarget = liv;
            if (liv.hurtTime > 0 && liv.hurtTime != lastHurtTime && (ModuleManager.isEnabled("HitParticles") || ModuleManager.isEnabled("CritParticles"))) {
                for (int i = 0; i < 14; i++) {
                    double ang = (Math.PI * 2 * i) / 14.0;
                    Vec3d vel = new Vec3d(Math.cos(ang) * 0.08, 0.05 + Math.random() * 0.08, Math.sin(ang) * 0.08);
                    DOTS.add(new HitDot(liv.getEntityPos().add(0, liv.getHeight() * 0.6, 0), vel, System.currentTimeMillis()));
                }
            }
            lastHurtTime = liv.hurtTime;
        }

        long now = System.currentTimeMillis();
        JUMPS.removeIf(j -> now - j.time > 1300);
        DOTS.removeIf(d -> now - d.time > 900);
    }

    public static void renderOverlay(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();

        // 1. TargetESP + индикатор цели
        if (ModuleManager.isEnabled("TargetESP") && lastTarget instanceof PlayerEntity target && target.isAlive() && mc.player.distanceTo(target) < 8f) {
            float[] p = worldToScreen(mc, target.getEntityPos().add(0, target.getHeight() * 0.55, 0), sw, sh);
            if (p != null) {
                boolean friend = ClientManagers.isFriend(target.getName().getString());
                int col = friend ? 0xFF55FF55 : ThemeManager.getColor(0);
                float pulse = 14f + (float) Math.sin(System.currentTimeMillis() / 180.0) * 4f;
                RenderEngine.drawGlow(ctx, p[0] - pulse, p[1] - pulse, pulse * 2, pulse * 2, pulse, col, 4);
                RenderEngine.drawRoundedOutline(ctx, p[0] - pulse, p[1] - pulse, pulse * 2, pulse * 2, pulse, col);
            }
        }

        // 2. JumpCircle (кастомные неоновые волны под ногами)
        if (ModuleManager.isEnabled("JumpCircle")) {
            for (JumpWave j : JUMPS) {
                float progress = (System.currentTimeMillis() - j.time) / 1300f;
                float[] p = worldToScreen(mc, j.pos, sw, sh);
                if (p != null) {
                    float r = 10f + progress * 34f;
                    int col = RenderEngine.applyAlpha(ThemeManager.getColor(1), 1f - progress);
                    RenderEngine.drawRoundedOutline(ctx, p[0] - r, p[1] - r * 0.45f, r * 2, r * 0.9f, r * 0.45f, col);
                }
            }
        }

        // 3. HitParticles & HitBubbles (кастомные светящиеся частицы при ударе)
        for (HitDot d : DOTS) {
            float life = (System.currentTimeMillis() - d.time) / 900f;
            Vec3d pos = d.pos.add(d.vel.multiply(life * 14.0));
            float[] p = worldToScreen(mc, pos, sw, sh);
            if (p != null) {
                int col = RenderEngine.applyAlpha(ThemeManager.getColor(2), 1f - life);
                RenderEngine.drawCircle(ctx, p[0], p[1], 3.2f * (1f - life), col);
            }
        }

        // 4. ESP, Tracers, NameTags и Arrows (друзья светится зелёным!)
        boolean esp = ModuleManager.isEnabled("ESP");
        boolean tracers = ModuleManager.isEnabled("Tracers");
        boolean arrows = ModuleManager.isEnabled("Arrows");
        if (esp || tracers || arrows) {
            for (PlayerEntity pl : mc.world.getPlayers()) {
                if (pl == mc.player) continue;
                String name = pl.getName().getString();
                boolean friend = ClientManagers.isFriend(name);
                int col = friend ? 0xFF55FF55 : ThemeManager.getColor(0);

                float[] top = worldToScreen(mc, pl.getEntityPos().add(0, pl.getHeight() + 0.2, 0), sw, sh);
                float[] bot = worldToScreen(mc, pl.getEntityPos(), sw, sh);
                if (top != null && bot != null) {
                    float h = Math.max(12f, bot[1] - top[1]);
                    float w = h * 0.52f;
                    if (esp) {
                        RenderEngine.drawRoundedOutline(ctx, bot[0] - w / 2f, top[1], w, h, 3, col);
                        ctx.drawTextWithShadow(mc.textRenderer, name, (int) (bot[0] - mc.textRenderer.getWidth(name) / 2f), (int) top[1] - 10, col);
                    }
                    if (tracers) {
                        drawLine(ctx, sw / 2f, sh / 2f, bot[0], bot[1], col);
                    }
                } else if (arrows) {
                    double angle = Math.atan2(pl.getZ() - mc.player.getZ(), pl.getX() - mc.player.getX()) - Math.toRadians(mc.player.getYaw()) - Math.PI / 2.0;
                    float ax = sw / 2f + (float) Math.cos(angle) * 48f;
                    float ay = sh / 2f + (float) Math.sin(angle) * 48f;
                    RenderEngine.drawCircle(ctx, ax, ay, 3.5f, col);
                }
            }
        }
    }

    private static float[] worldToScreen(MinecraftClient mc, Vec3d pos, int sw, int sh) {
        Camera cam = mc.gameRenderer.getCamera();
        Vec3d rel = pos.subtract(cam.getCameraPos());
        Vector3f v = new Vector3f((float) rel.x, (float) rel.y, (float) rel.z);
        Quaternionf rot = new Quaternionf(cam.getRotation()).conjugate();
        rot.transform(v);
        if (v.z >= -0.05f) return null;
        double fov = Math.toRadians(mc.options.getFov().getValue());
        float f = (float) (1.0 / Math.tan(fov / 2.0));
        float aspect = (float) sw / (float) sh;
        float sx = (sw / 2f) * (1f + (v.x * f / aspect) / -v.z);
        float sy = (sh / 2f) * (1f - (v.y * f) / -v.z);
        return new float[]{sx, sy};
    }

    private static void drawLine(DrawContext ctx, float x1, float y1, float x2, float y2, int color) {
        int steps = (int) Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (steps <= 0) return;
        for (int i = 0; i <= steps; i += 2) {
            float t = i / (float) steps;
            ctx.fill(Math.round(MathHelper.lerp(t, x1, x2)), Math.round(MathHelper.lerp(t, y1, y2)),
                     Math.round(MathHelper.lerp(t, x1, x2)) + 1, Math.round(MathHelper.lerp(t, y1, y2)) + 1, color);
        }
    }
}
