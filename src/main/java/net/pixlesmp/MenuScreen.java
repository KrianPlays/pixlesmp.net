package net.pixlesmp;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
    private static final String[] SECTIONS = {"HUD", "PvP", "Crystal", "Totem", "Crosshair", "Game"};
    private static final int W = 310, H = 200, SIDE = 72;
    private static int section; // remembered while the game is open

    private record Option(String name, Supplier<String> value, BooleanSupplier on, IntConsumer click) {}

    private final List<Option> options = new ArrayList<>();
    private final long opened = System.currentTimeMillis();
    private long lastFrame = System.currentTimeMillis();
    private long changed = System.currentTimeMillis();
    private float tabY = -1;
    private final float[] hoverAnim = new float[16];
    private final float[] knobAnim = new float[16];

    public MenuScreen() {
        super(Text.literal("PixleSMP"));
    }

    @Override
    protected void init() {
        build();
    }

    private void toggle(String name, BooleanSupplier get, Runnable flip) {
        options.add(new Option(name, null, get, dir -> flip.run()));
    }

    private void cycle(String name, Supplier<String> value, IntConsumer change) {
        options.add(new Option(name, value, null, change));
    }

    private static int step(int value, int dir, int by, int min, int max) {
        int next = value + dir * by;
        return next > max ? min : next < min ? max : next;
    }

    private void build() {
        Config c = PixleClient.config;
        options.clear();
        changed = System.currentTimeMillis();
        for (int i = 0; i < 16; i++) { hoverAnim[i] = 0; knobAnim[i] = -1; }
        switch (section) {
            case 0 -> {
                toggle("FPS", () -> c.fps, () -> c.fps = !c.fps);
                toggle("Ping", () -> c.ping, () -> c.ping = !c.ping);
                toggle("Keystrokes", () -> c.keystrokes, () -> c.keystrokes = !c.keystrokes);
                toggle("CPS", () -> c.cps, () -> c.cps = !c.cps);
                toggle("Coords", () -> c.coords, () -> c.coords = !c.coords);
                toggle("Armor", () -> c.armor, () -> c.armor = !c.armor);
                toggle("Clock", () -> c.clock, () -> c.clock = !c.clock);
                toggle("Right side", () -> c.rightSide, () -> c.rightSide = !c.rightSide);
                cycle("HUD size", () -> c.hudScale + "%", d -> c.hudScale = step(c.hudScale, d, 5, 50, 100));
            }
            case 1 -> {
                toggle("Crystal Optimizer", () -> c.crystalOptimizer, () -> c.crystalOptimizer = !c.crystalOptimizer);
                toggle("Anchor Optimizer", () -> c.anchorOptimizer, () -> c.anchorOptimizer = !c.anchorOptimizer);
                toggle("Item counts", () -> c.pvpCounts, () -> c.pvpCounts = !c.pvpCounts);
            }
            case 2 -> {
                cycle("Crystal size", () -> c.crystalSize + "%", d -> c.crystalSize = step(c.crystalSize, d, 25, 50, 150));
                cycle("Spin speed", () -> c.crystalSpin + "%", d -> c.crystalSpin = step(c.crystalSpin, d, 50, 0, 300));
            }
            case 3 -> {
                cycle("Totem size", () -> c.totemSize + "%", d -> c.totemSize = step(c.totemSize, d, 25, 25, 150));
                cycle("Totem height", () -> String.valueOf(c.totemHeight), d -> c.totemHeight = step(c.totemHeight, d, 1, -6, 6));
            }
            case 4 -> {
                toggle("Custom", () -> c.crosshair, () -> c.crosshair = !c.crosshair);
                cycle("Color", () -> Crosshair.COLOR_NAMES[Math.floorMod(c.crosshairColor, Crosshair.COLORS.length)],
                        d -> c.crosshairColor = Math.floorMod(c.crosshairColor + d, Crosshair.COLORS.length));
                cycle("Size", () -> c.crosshairSize + "x", d -> c.crosshairSize = step(c.crosshairSize, d, 1, 1, 3));
                cycle("Preset", () -> preset(), d -> {
                    int i = java.util.Arrays.asList(Crosshair.PRESET_NAMES).indexOf(preset());
                    int next = i < 0 ? 0 : Math.floorMod(i + d, Crosshair.PRESETS.length);
                    c.crosshairPixels = Crosshair.PRESETS[next];
                });
            }
            default -> {
                toggle("FPS boost", () -> c.fpsBoost, FpsBoost::toggle);
                toggle("Custom FOV", () -> c.customFov, () -> c.customFov = !c.customFov);
                cycle("FOV", () -> String.valueOf(c.fov), d -> c.fov = step(c.fov, d, 10, 30, 150));
                cycle("Chunks", () -> String.valueOf(client.options.getViewDistance().getValue()), d -> {
                    client.options.getViewDistance().setValue(
                            step(client.options.getViewDistance().getValue(), d, 2, 2, 32));
                    client.options.write();
                });
            }
        }
    }

    private static String preset() {
        for (int i = 0; i < Crosshair.PRESETS.length; i++) {
            if (Crosshair.PRESETS[i].equals(Crosshair.pixels())) return Crosshair.PRESET_NAMES[i];
        }
        return "Yours";
    }

    // Position of option i: the crosshair page uses one column to leave room for the grid.
    private int optionX(int i) { return px() + SIDE + 8 + (section == 4 ? 0 : (i % 2) * 114); }
    private int optionY(int i) { return py() + 28 + (section == 4 ? i : i / 2) * 21; }
    private int gridX() { return px() + SIDE + 127; }
    private int gridY() { return py() + 28; }

    private int px() { return (width - W) / 2; }
    private int py() { return (height - H) / 2; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        float t = Math.min(1f, (System.currentTimeMillis() - opened) / 250f);
        context.fillGradient(0, 0, width, height, Ui.mix(0x002E0A4F, 0x702E0A4F, t), Ui.mix(0x00000000, 0xA0000000, t));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float k = 1f - (float) Math.exp(-(now - lastFrame) / 60.0); // smooth follow speed
        lastFrame = now;
        int x = px(), y = py();

        // Pop-in: grow from 85% with a small overshoot
        float t = Math.min(1f, (now - opened) / 260f) - 1f;
        float pop = 0.85f + 0.15f * (1f + 2.7f * t * t * t + 1.7f * t * t);
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(width / 2f, height / 2f);
        context.getMatrices().scale(pop, pop);
        context.getMatrices().translate(-width / 2f, -height / 2f);

        float pulse = (float) (Math.sin(now / 600.0) + 1) / 2f;
        int glow = Ui.mix(0xFFA855F7, 0xFFE879F9, pulse);
        Ui.round(context, x - 3, y - 3, W + 6, H + 6, 13, 0x30A855F7);
        Ui.round(context, x - 1, y - 1, W + 2, H + 2, 11, glow, 0xFF3B0764);
        Ui.round(context, x, y, W, H, 10, 0xFF24103D, 0xFF06030A);
        Ui.round(context, x + 4, y + 4, SIDE - 6, H - 8, 8, 0x70000000);
        context.drawTextWithShadow(textRenderer, "§lPixleSMP", x + 10, y + 11, glow);

        float targetTab = y + 28 + section * 19;
        tabY = tabY < 0 ? targetTab : tabY + (targetTab - tabY) * k;
        Ui.round(context, x + 7, Math.round(tabY), SIDE - 12, 16, 6, 0xFF9333EA, 0xFF581C87);
        for (int i = 0; i < SECTIONS.length; i++) {
            context.drawTextWithShadow(textRenderer, SECTIONS[i], x + 12, y + 32 + i * 19, 0xFFFFFFFF);
        }

        float in = Math.min(1f, (now - changed) / 200f);
        int slide = Math.round((1 - in) * (1 - in) * 24);
        context.drawTextWithShadow(textRenderer, SECTIONS[section], x + SIDE + 10, y + 11, 0xFFFFFFFF);
        for (int i = 0; i < options.size(); i++) {
            Option o = options.get(i);
            int bx = optionX(i) + slide, by = optionY(i);
            boolean hover = inside(mouseX, mouseY, optionX(i), by, 110, 18);
            hoverAnim[i] += ((hover ? 1f : 0f) - hoverAnim[i]) * k;
            Ui.round(context, bx, by, 110, 18, 7, Ui.mix(0x603B1A66, 0xD09333EA, hoverAnim[i]));
            context.drawTextWithShadow(textRenderer, o.name().replace("Crystal Optimizer", "Crystal Opt.")
                    .replace("Anchor Optimizer", "Anchor Opt."), bx + 6, by + 5, 0xFFF3E8FF);
            if (o.on() != null) {
                float target = o.on().getAsBoolean() ? 1f : 0f;
                knobAnim[i] = knobAnim[i] < 0 ? target : knobAnim[i] + (target - knobAnim[i]) * k;
                Ui.round(context, bx + 88, by + 4, 18, 10, 5, Ui.mix(0xFF2A2433, 0xFFC084FC, knobAnim[i]));
                Ui.round(context, bx + 89 + Math.round(8 * knobAnim[i]), by + 5, 8, 8, 4, 0xFFFFFFFF);
            } else {
                String value = o.value().get();
                context.drawTextWithShadow(textRenderer, value, bx + 104 - textRenderer.getWidth(value), by + 5, 0xFFD8B4FE);
            }
        }

        if (section == 4) {
            String pixels = Crosshair.pixels();
            Ui.round(context, gridX() - 4 + slide, gridY() - 4, 107, 107, 8, 0xA0000000);
            for (int i = 0; i < pixels.length(); i++) {
                int cx = gridX() + (i % Crosshair.N) * 9, cy = gridY() + (i / Crosshair.N) * 9;
                int color = pixels.charAt(i) == '1' ? Crosshair.color()
                        : inside(mouseX, mouseY, cx, cy, 9, 9) ? 0x80A855F7 : 0x30FFFFFF;
                context.fill(cx + slide, cy, cx + slide + 8, cy + 8, color);
            }
        }

        String hint = switch (section) {
            case 1 -> "Check server rules first";
            case 2, 3 -> "Left click: up  Right click: down";
            case 4 -> "Click squares to draw";
            case 5 -> "Server limits how far you see";
            default -> "";
        };
        context.drawTextWithShadow(textRenderer, hint, x + SIDE + 10, y + H - 14, 0xFF9A7FBF);

        if (client.world == null) {
            boolean hover = inside(mouseX, mouseY, x + 7, y + H - 24, SIDE - 12, 16);
            Ui.round(context, x + 7, y + H - 24, SIDE - 12, 16, 6, hover ? 0xFFA855F7 : 0xFF581C87);
            context.drawCenteredTextWithShadow(textRenderer, "Join", x + SIDE / 2 + 1, y + H - 20, 0xFFFFFFFF);
        }
        context.getMatrices().popMatrix();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int x = px(), y = py();
        for (int i = 0; i < SECTIONS.length; i++) {
            if (inside(mx, my, x + 7, y + 28 + i * 19, SIDE - 12, 16)) {
                section = i;
                build();
                return true;
            }
        }
        for (int i = 0; i < options.size(); i++) {
            if (inside(mx, my, optionX(i), optionY(i), 110, 18)) {
                options.get(i).click().accept(click.button() == 1 ? -1 : 1);
                PixleClient.config.save();
                return true;
            }
        }
        if (section == 4 && inside(mx, my, gridX(), gridY(), Crosshair.N * 9, Crosshair.N * 9)) {
            int i = (int) (my - gridY()) / 9 * Crosshair.N + (int) (mx - gridX()) / 9;
            char[] pixels = Crosshair.pixels().toCharArray();
            pixels[i] = pixels[i] == '1' ? '0' : '1';
            PixleClient.config.crosshairPixels = new String(pixels);
            PixleClient.config.crosshair = true;
            PixleClient.config.save();
            return true;
        }
        if (client.world == null && inside(mx, my, x + 7, y + H - 24, SIDE - 12, 16)) {
            ConnectScreen.connect(new TitleScreen(), client, ServerAddress.parse("Pixlesmp.net"),
                    new ServerInfo("PixleSMP", "Pixlesmp.net", ServerInfo.ServerType.OTHER), false, null);
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
