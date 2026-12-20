package ru.topvisual.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import ru.topvisual.manager.ClientManagers;
import ru.topvisual.module.ModuleManager;
import ru.topvisual.theme.ThemeManager;

import java.util.ArrayList;
import java.util.List;

public class WorldRenderEngine {
    private record JumpWave(Vec3d pos, long time) {}
    private record TrailPoint(Vec3d pos, long time) {}

    private static final List<JumpWave> JUMPS = new ArrayList<>();
    private static final List<TrailPoint> TRAIL = new ArrayList<>();
    private static boolean wasOnGround = true;

    public static void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        if (wasOnGround && !mc.player.isOnGround() && mc.player.getVelocity().y > 0.1) {
            JUMPS.add(new JumpWave(mc.player.getPos(), System.currentTimeMillis()));
        }
        wasOnGround = mc.player.isOnGround();

        if (ModuleManager.isEnabled("Trails")) {
            TRAIL.add(new TrailPoint(mc.player.getPos().add(0, 0.25, 0), System.currentTimeMillis()));
        }
        long now = System.currentTimeMillis();
        JUMPS.removeIf(j -> now - j.time > 1400);
        TRAIL.removeIf(t -> now - t.time > 900);
    }

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        MatrixStack matrices = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        if (ModuleManager.isEnabled("JumpCircle")) {
            for (JumpWave j : JUMPS) {
                float p = (System.currentTimeMillis() - j.time) / 1400f;
                drawRing(buf, mat, j.pos.x, j.pos.y + 0.02, j.pos.z, 0.2f + p * 1.1f, RenderEngine.applyAlpha(ThemeManager.getColor(0), 1f - p));
            }
        }

        if (ModuleManager.isEnabled("TargetESP") && mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof PlayerEntity target) {
            float wave = (float) ((Math.sin(System.currentTimeMillis() / 350.0) + 1.0) / 2.0);
            int col = ClientManagers.isFriend(target.getName().getString()) ? 0xFF55FF55 : ThemeManager.getColor(1);
            drawRing(buf, mat, target.getX(), target.getY() + wave * target.getHeight(), target.getZ(), 0.75f, col);
            drawRing(buf, mat, target.getX(), target.getY() + (1f - wave) * target.getHeight(), target.getZ(), 0.75f, col);
        }

        if ((ModuleManager.isEnabled("ChinaHat") || ModuleManager.isEnabled("Halo")) && !mc.options.getPerspective().isFirstPerson()) {
            double hx = mc.player.getX(), hy = mc.player.getY() + mc.player.getHeight() + 0.12, hz = mc.player.getZ();
            drawRing(buf, mat, hx, hy, hz, 0.55f, ThemeManager.getColor(0));
            if (ModuleManager.isEnabled("ChinaHat")) {
                drawRing(buf, mat, hx, hy + 0.14, hz, 0.28f, ThemeManager.getColor(2));
            }
        }

        if (ModuleManager.isEnabled("Trails") && TRAIL.size() > 1) {
            for (int i = 1; i < TRAIL.size(); i++) {
                Vec3d a = TRAIL.get(i - 1).pos, b = TRAIL.get(i).pos;
                int col = ThemeManager.getColor(i);
                buf.vertex(mat, (float) a.x, (float) a.y, (float) a.z).color(col);
                buf.vertex(mat, (float) b.x, (float) b.y, (float) b.z).color(col);
            }
        }

        if (ModuleManager.isEnabled("ESP")) {
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player) continue;
                int col = ClientManagers.isFriend(p.getName().getString()) ? 0xFF55FF55 : ThemeManager.getColor(0);
                drawRing(buf, mat, p.getX(), p.getY() + 0.05, p.getZ(), 0.55f, col);
                drawRing(buf, mat, p.getX(), p.getY() + p.getHeight(), p.getZ(), 0.55f, col);
            }
        }

        BuiltBuffer built = buf.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);

        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        matrices.pop();
    }

    private static void drawRing(BufferBuilder buf, Matrix4f mat, double cx, double cy, double cz, float r, int color) {
        int segs = 36;
        for (int i = 0; i < segs; i++) {
            double a1 = (Math.PI * 2 * i) / segs;
            double a2 = (Math.PI * 2 * (i + 1)) / segs;
            buf.vertex(mat, (float) (cx + Math.cos(a1) * r), (float) cy, (float) (cz + Math.sin(a1) * r)).color(color);
            buf.vertex(mat, (float) (cx + Math.cos(a2) * r), (float) cy, (float) (cz + Math.sin(a2) * r)).color(color);
        }
    }
}
