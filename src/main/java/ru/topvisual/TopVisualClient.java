package ru.topvisual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import ru.topvisual.config.ConfigManager;
import ru.topvisual.gui.ClickGuiScreen;
import ru.topvisual.gui.HudEditor;
import ru.topvisual.manager.ClientManagers;
import ru.topvisual.module.Module;
import ru.topvisual.module.ModuleManager;
import ru.topvisual.render.WorldRenderEngine;
import ru.topvisual.theme.ThemeManager;

public class TopVisualClient implements ClientModInitializer {
    public static boolean useOriginalMenu = false;
    public static boolean isZooming = false;
    private static KeyBinding menuKey;
    private static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        ThemeManager.init();
        ModuleManager.init();
        ConfigManager.load("default");

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.topvisual.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Top Visual"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.topvisual.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "Top Visual"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (menuKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }
            isZooming = zoomKey.isPressed() && ModuleManager.isEnabled("Zoom");
            if (ModuleManager.isEnabled("Fullbright")) {
                client.options.getGamma().setValue(16.0);
            }
            for (Module m : ModuleManager.MODULES) {
                if (m.enabled) m.onTick(client);
            }
            WorldRenderEngine.onTick(client);
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> HudEditor.render(context));
        WorldRenderEvents.AFTER_ENTITIES.register(WorldRenderEngine::render);
    }

    public static void handleBindInput(int code) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.currentScreen != null) return;

        ClientManagers.onInput(code);
        for (Module m : ModuleManager.MODULES) {
            if (m.keyBind == code) {
                if (m.name.equals("ClickPearl") || m.name.equals("ClickFirework") || m.name.equals("ClickFriend")) {
                    m.onTrigger(mc);
                } else if (m.name.equals("Macros")) {
                    String cmd = m.settings.get(0).getCurrentMode();
                    if (cmd.startsWith("/")) mc.player.networkHandler.sendChatCommand(cmd.substring(1));
                } else {
                    m.toggle();
                }
            }
        }
    }
}
