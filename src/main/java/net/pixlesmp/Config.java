package net.pixlesmp;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean fps = true;
    public boolean ping = true;
    public boolean keystrokes = true;
    public boolean cps = true;
    public boolean coords = true;
    public boolean armor = true;
    public boolean pvpCounts = true;
    public boolean clock = false;
    public boolean crystalOptimizer = false; // off until the player checks server rules
    public boolean rightSide = false;
    public int hudScale = 75;      // percent
    public int crystalSize = 100;  // percent
    public int crystalSpin = 100;  // percent
    public int totemSize = 100;    // percent
    public int totemHeight = 0;
    public boolean anchorOptimizer = false;
    public boolean crosshair = false;
    public String crosshairPixels = Crosshair.PLUS; // 11x11 grid of 0 and 1
    public int crosshairColor = 0;
    public int crosshairSize = 1;
    public boolean customFov = false;
    public int fov = 90;
    public boolean fpsBoost = false;
    public int[] savedVideo; // video settings from before the FPS boost

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pixlesmp.json");

    static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[PixleSMP] Could not read config: " + e);
        }
        return new Config();
    }

    void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (IOException e) {
            System.err.println("[PixleSMP] Could not save config: " + e);
        }
    }
}
