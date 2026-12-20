package ru.topvisual.manager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import java.util.*;

public class ClientManagers {
    // --- Система друзей ---
    public static final Set<String> FRIENDS = new HashSet<>();

    public static void toggleFriend(String name) {
        if (name == null || name.isEmpty()) return;
        String lower = name.toLowerCase();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (FRIENDS.contains(lower)) {
            FRIENDS.remove(lower);
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal("§7[§bTopVisual§7] Игрок §c" + name + " §7удалён из друзей."), true);
            }
        } else {
            FRIENDS.add(lower);
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal("§7[§bTopVisual§7] Игрок §a" + name + " §7добавлен в друзья!"), true);
            }
        }
    }

    public static boolean isFriend(String name) {
        return name != null && FRIENDS.contains(name.toLowerCase());
    }

    // --- Система макросов ---
    public record Macro(String name, String command, int keyCode) {}
    public static final List<Macro> MACROS = new ArrayList<>();

    public static void addMacro(String name, String command, int keyCode) {
        MACROS.removeIf(m -> m.name.equalsIgnoreCase(name));
        MACROS.add(new Macro(name, command, keyCode));
    }

    public static void onInput(int keyCode) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.currentScreen != null) return;
        for (Macro m : MACROS) {
            if (m.keyCode == keyCode && !m.command.isEmpty()) {
                if (m.command.startsWith("/")) {
                    mc.player.networkHandler.sendChatCommand(m.command.substring(1));
                } else {
                    mc.player.networkHandler.sendChatMessage(m.command);
                }
            }
        }
    }
}
