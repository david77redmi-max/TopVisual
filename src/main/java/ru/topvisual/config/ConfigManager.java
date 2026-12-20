package ru.topvisual.config;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import ru.topvisual.manager.ClientManagers;
import ru.topvisual.module.Module;
import ru.topvisual.module.ModuleManager;
import ru.topvisual.theme.ThemeManager;

import java.io.*;
import java.util.*;

public class ConfigManager {
    private static final File DIR = new File(FabricLoader.getInstance().getConfigDir().toFile(), "top-visual");

    public static void save(String name) {
        if (name == null || name.isBlank()) name = "default";
        if (!DIR.exists()) DIR.mkdirs();

        JsonObject root = new JsonObject();
        root.addProperty("theme", ThemeManager.currentTheme.name());

        JsonArray friendsArr = new JsonArray();
        ClientManagers.FRIENDS.forEach(friendsArr::add);
        root.add("friends", friendsArr);

        JsonObject mods = new JsonObject();
        for (Module m : ModuleManager.MODULES) {
            JsonObject obj = new JsonObject();
            obj.addProperty("enabled", m.enabled);
            obj.addProperty("bind", m.keyBind);
            if (m.isHudWidget) {
                obj.addProperty("hudX", m.hudX);
                obj.addProperty("hudY", m.hudY);
                obj.addProperty("hudScale", m.hudScale);
            }
            for (Module.Setting s : m.settings) {
                if (s.type == 0) obj.addProperty(s.name, s.boolVal);
                else if (s.type == 1) obj.addProperty(s.name, s.floatVal);
                else if (s.type == 2) obj.addProperty(s.name, s.modeIndex);
            }
            mods.add(m.name, obj);
        }
        root.add("modules", mods);

        try (FileWriter writer = new FileWriter(new File(DIR, name + ".json"))) {
            new GsonBuilder().setPrettyPrinting().create().toJson(root, writer);
        } catch (Exception ignored) {}
    }

    public static void load(String name) {
        File file = new File(DIR, name + ".json");
        if (!file.exists()) return;
        try (FileReader reader = new FileReader(file)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("theme")) {
                String t = root.get("theme").getAsString();
                ThemeManager.THEMES.stream().filter(th -> th.name().equals(t)).findFirst()
                        .ifPresent(th -> ThemeManager.currentTheme = th);
            }
            if (root.has("friends")) {
                ClientManagers.FRIENDS.clear();
                for (JsonElement el : root.getAsJsonArray("friends")) {
                    ClientManagers.FRIENDS.add(el.getAsString());
                }
            }
            if (root.has("modules")) {
                JsonObject mods = root.getAsJsonObject("modules");
                for (Module m : ModuleManager.MODULES) {
                    if (!mods.has(m.name)) continue;
                    JsonObject obj = mods.getAsJsonObject(m.name);
                    if (obj.has("enabled")) m.enabled = obj.get("enabled").getAsBoolean();
                    if (obj.has("bind")) m.keyBind = obj.get("bind").getAsInt();
                    if (m.isHudWidget) {
                        if (obj.has("hudX")) m.hudX = obj.get("hudX").getAsFloat();
                        if (obj.has("hudY")) m.hudY = obj.get("hudY").getAsFloat();
                        if (obj.has("hudScale")) m.hudScale = obj.get("hudScale").getAsFloat();
                    }
                    for (Module.Setting s : m.settings) {
                        if (!obj.has(s.name)) continue;
                        if (s.type == 0) s.boolVal = obj.get(s.name).getAsBoolean();
                        else if (s.type == 1) s.floatVal = obj.get(s.name).getAsFloat();
                        else if (s.type == 2) s.modeIndex = obj.get(s.name).getAsInt();
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    public static List<String> getConfigs() {
        List<String> list = new ArrayList<>();
        if (DIR.exists() && DIR.listFiles() != null) {
            for (File f : Objects.requireNonNull(DIR.listFiles())) {
                if (f.getName().endsWith(".json")) {
                    list.add(f.getName().replace(".json", ""));
                }
            }
        }
        return list;
    }
}
