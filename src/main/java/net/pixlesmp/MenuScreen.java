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
    private static final String[] SECTIONS = {"HUD", "PvP", "Crystal", "Totem", "Visuals"};
    private static final int W = 300, H = 180, SIDE = 70;
    private static int section; // remembered while the game is open

    private record Option(String name, Supplier<String> value, BooleanSupplier on, IntConsumer click) {}

    private final List<Option> options = new ArrayList<>();
    private final long opened = System.currentTimeMillis();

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
            default -> {
                cycle("Shader", () -> Visuals.SHADERS[Math.floorMod(c.shader, Visuals.SHADERS.length)],
                        d -> c.shader = Math.floorMod(c.shader + d, Visuals.SHADERS.length));
                cycle("Color filter", () -> Visuals.FILTERS[Math.floorMod(c.filter, Visuals.FILTERS.length)],
                        d -> c.filter = Math.floorMod(c.filter + d, Visuals.FILTERS.length));
            }
        }
    }

    private int px() { return (width - W) / 2; }
    private int py() { return (height - H) / 2; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, 0x702E0A4F, 0xA0000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float fade = Math.min(1f, (System.currentTimeMillis() - opened) / 200f);
        int x = px(), y = py() + (int) ((1f - fade) * 10);

        context.fillGradient(x - 1, y - 1, x + W + 1, y + H + 1, 0xFFA855F7, 0xFF2E0A4F);
        context.fillGradient(x, y, x + W, y + H, 0xFF24103D, 0xFF050208);
        context.fill(x, y, x + SIDE, y + H, 0x60000000);
        context.drawTextWithShadow(textRenderer, "§lPixleSMP", x + 9, y + 9, 0xFFC084FC);

        for (int i = 0; i < SECTIONS.length; i++) {
            int ty = y + 28 + i * 18;
            boolean hover = inside(mouseX, mouseY, x + 5, ty, SIDE - 10, 15);
            if (i == section) context.fillGradient(x + 5, ty, x + SIDE - 5, ty + 15, 0xFF9333EA, 0xFF581C87);
            else if (hover) context.fill(x + 5, ty, x + SIDE - 5, ty + 15, 0x409333EA);
            context.drawTextWithShadow(textRenderer, SECTIONS[i], x + 10, ty + 4, 0xFFFFFFFF);
        }

        context.drawTextWithShadow(textRenderer, SECTIONS[section], x + SIDE + 10, y + 9, 0xFFFFFFFF);
        for (int i = 0; i < options.size(); i++) {
            Option o = options.get(i);
            int bx = x + SIDE + 8 + (i % 2) * 108;
            int by = y + 26 + (i / 2) * 20;
            boolean hover = inside(mouseX, mouseY, bx, by, 104, 16);
            context.fill(bx, by, bx + 104, by + 16, hover ? 0x809333EA : 0x503B1A66);
            context.drawTextWithShadow(textRenderer, o.name().equals("Crystal Optimizer") ? "Optimizer" : o.name(),
                    bx + 4, by + 4, 0xFFE9D5FF);
            if (o.on() != null) {
                boolean on = o.on().getAsBoolean();
                context.fill(bx + 86, by + 4, bx + 100, by + 12, on ? 0xFFA855F7 : 0xFF2A2433);
                int knob = on ? bx + 93 : bx + 87;
                context.fill(knob, by + 5, knob + 6, by + 11, 0xFFFFFFFF);
            } else {
                String value = o.value().get();
                context.drawTextWithShadow(textRenderer, value, bx + 100 - textRenderer.getWidth(value), by + 4, 0xFFC084FC);
            }
        }

        String hint = switch (section) {
            case 1 -> "Check server rules first";
            case 2, 3 -> "Left click: up  Right click: down";
            case 4 -> "Click to change";
            default -> "";
        };
        context.drawTextWithShadow(textRenderer, hint, x + SIDE + 10, y + H - 14, 0xFF9A7FBF);

        if (client.world == null) {
            boolean hover = inside(mouseX, mouseY, x + 5, y + H - 20, SIDE - 10, 15);
            context.fill(x + 5, y + H - 20, x + SIDE - 5, y + H - 5, hover ? 0xFF9333EA : 0xFF581C87);
            context.drawCenteredTextWithShadow(textRenderer, "Join", x + SIDE / 2, y + H - 16, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int x = px(), y = py();
        for (int i = 0; i < SECTIONS.length; i++) {
            if (inside(mx, my, x + 5, y + 28 + i * 18, SIDE - 10, 15)) {
                section = i;
                build();
                return true;
            }
        }
        for (int i = 0; i < options.size(); i++) {
            if (inside(mx, my, x + SIDE + 8 + (i % 2) * 108, y + 26 + (i / 2) * 20, 104, 16)) {
                options.get(i).click().accept(click.button() == 1 ? -1 : 1);
                PixleClient.config.save();
                return true;
            }
        }
        if (client.world == null && inside(mx, my, x + 5, y + H - 20, SIDE - 10, 15)) {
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
