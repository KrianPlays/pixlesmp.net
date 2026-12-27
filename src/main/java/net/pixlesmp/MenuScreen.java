package net.pixlesmp;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    private int index;

    public MenuScreen() {
        super(Text.literal("PixleSMP Client"));
    }

    @Override
    protected void init() {
        Config c = PixleClient.config;
        index = 0;
        toggle("FPS", () -> c.fps, () -> c.fps = !c.fps);
        toggle("Ping", () -> c.ping, () -> c.ping = !c.ping);
        toggle("Keystrokes", () -> c.keystrokes, () -> c.keystrokes = !c.keystrokes);
        toggle("CPS counter", () -> c.cps, () -> c.cps = !c.cps);
        toggle("Coordinates", () -> c.coords, () -> c.coords = !c.coords);
        toggle("Armor status", () -> c.armor, () -> c.armor = !c.armor);
        toggle("PvP item counts", () -> c.pvpCounts, () -> c.pvpCounts = !c.pvpCounts);
        toggle("Clock", () -> c.clock, () -> c.clock = !c.clock);
        toggle("Crystal Optimizer", () -> c.crystalOptimizer, () -> c.crystalOptimizer = !c.crystalOptimizer);
        toggle("HUD on right side", () -> c.rightSide, () -> c.rightSide = !c.rightSide);

        // Only shown when you're not already in a world.
        if (client.world == null) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Join Pixlesmp.net"), b ->
                    ConnectScreen.connect(new TitleScreen(), client, ServerAddress.parse("Pixlesmp.net"),
                            new ServerInfo("PixleSMP", "Pixlesmp.net", ServerInfo.ServerType.OTHER),
                            false, null))
                    .dimensions(width / 2 - 100, 170, 200, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 100, 194, 200, 20).build());
    }

    private void toggle(String name, BooleanSupplier get, Runnable flip) {
        int x = width / 2 - 154 + (index % 2) * 158;
        int y = 40 + (index / 2) * 24;
        index++;
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), button -> {
            flip.run();
            PixleClient.config.save();
            button.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(x, y, 150, 20).build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "§aON" : "§cOFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 16, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Check server rules before using Crystal Optimizer",
                width / 2, 28, 0xFFFFAA00);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
