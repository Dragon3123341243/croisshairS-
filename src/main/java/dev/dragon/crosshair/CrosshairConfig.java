package dev.dragon.crosshair;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CrosshairConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("custom_crosshair.json");
    public static Data data = new Data();
    private CrosshairConfig() {}

    public static class Data {
        public boolean modEnabled = true, customCrosshair = true, uniqueCrosshair = false, glintAnimation = true;
        public String preset = "Crosshair";
        public int size = 24, offsetX = 0, offsetY = 0, color = 0xFF38BDF8;
        public float glintSpeed = 1.0f;
        public int glintIntensity = 80, glintWidth = 35, removeBgTolerance = 24;
        public String pngBase64 = "";
        public int[][] canvas = new int[32][32];
        public int brushSize = 1;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) data = GSON.fromJson(Files.readString(FILE), Data.class);
            if (data == null) data = new Data();
            if (data.canvas == null || data.canvas.length != 32) data.canvas = new int[32][32];
        } catch (Exception e) { data = new Data(); }
    }
    public static void save() {
        try { Files.createDirectories(FILE.getParent()); Files.writeString(FILE, GSON.toJson(data)); }
        catch (Exception e) { System.err.println("[CustomCrosshair] Save failed: " + e.getMessage()); }
    }
    public static void reset() { data = new Data(); save(); }
}
