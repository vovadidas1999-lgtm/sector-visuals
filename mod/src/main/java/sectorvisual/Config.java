package sectorvisual;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Config {
    public static class Data {
        public Map<String, Boolean> enabled = new HashMap<>();
        public Map<String, String> values = new HashMap<>();
        public Map<String, int[]> positions = new HashMap<>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("sectorvisual.json");
    public static Data data = new Data();

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Data.class);
                if (d != null && d.enabled != null && d.values != null && d.positions != null) data = d;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[SectorVisual] Не удалось прочитать настройки: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[SectorVisual] Не удалось сохранить настройки: " + e);
        }
    }

    public static boolean on(String id) { return data.enabled.getOrDefault(id, false); }
    public static void toggle(String id) { data.enabled.put(id, !on(id)); save(); SectorVisual.dirty = true; }
    public static String get(Option o) { return data.values.getOrDefault(o.key(), o.ids()[0]); }
    public static String get(String key, String def) { return data.values.getOrDefault(key, def); }
    public static void set(String key, String v) { data.values.put(key, v); save(); SectorVisual.dirty = true; }
    public static int[] pos(String id, int x, int y) { return data.positions.computeIfAbsent(id, k -> new int[]{x, y}); }
}
