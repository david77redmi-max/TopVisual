package ru.topvisual.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.topvisual.TopVisualClient;
import ru.topvisual.module.Module;
import ru.topvisual.module.ModuleManager;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void onHurt(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (ModuleManager.isEnabled("NoHurtCam")) ci.cancel();
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void onFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (TopVisualClient.isZooming) {
            Module z = ModuleManager.getByName("Zoom");
            float mult = (z != null && !z.settings.isEmpty()) ? z.settings.get(0).floatVal : 3.5f;
            cir.setReturnValue(cir.getReturnValue() / mult);
        }
    }
}

