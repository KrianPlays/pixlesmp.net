package net.pixlesmp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

final class Hud {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int BACK = 0x90000000;
    private static final int PRESSED = 0xE0C084FC;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private static final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private static boolean leftWas, rightWas;

    static void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        Config c = PixleClient.config;
        float scale = c.hudScale / 100f;
        context.getMatrices().pushMatrix();
        context.getMatrices().scale(scale, scale);
        int y = 4;

        if (c.fps) y = line(context, mc, "FPS: " + mc.getCurrentFps(), y);
        if (c.ping && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) y = line(context, mc, "Ping: " + entry.getLatency() + " ms", y);
        }
        if (c.coords) {
            y = line(context, mc, String.format("XYZ: %d %d %d (%s)",
                    mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(),
                    mc.player.getHorizontalFacing().asString()), y);
        }
        if (c.pvpCounts) {
            y = line(context, mc, "Totems: " + count(mc, Items.TOTEM_OF_UNDYING)
                    + "  Crystals: " + count(mc, Items.END_CRYSTAL)
                    + "  Pearls: " + count(mc, Items.ENDER_PEARL)
                    + "  Gaps: " + count(mc, Items.GOLDEN_APPLE), y);
            y = line(context, mc, "Anchors: " + count(mc, Items.RESPAWN_ANCHOR)
                    + "  Glowstone: " + count(mc, Items.GLOWSTONE), y);
        }
        if (c.clock) y = line(context, mc, "Time: " + LocalTime.now().format(TIME), y);
        if (c.keystrokes) y = keystrokes(context, mc, y + 2);
        if (c.armor) armor(context, mc, y + 2);
        context.getMatrices().popMatrix();
    }

    private static int left(DrawContext context, MinecraftClient mc, int width) {
        return PixleClient.config.rightSide
                ? (int) (context.getScaledWindowWidth() * 100f / PixleClient.config.hudScale) - width - 4 : 4;
    }

    private static int line(DrawContext context, MinecraftClient mc, String text, int y) {
        int w = mc.textRenderer.getWidth(text) + 6;
        int x = left(context, mc, w);
        context.fillGradient(x, y, x + w, y + 12, 0xB03A1466, 0xB0000000);
        context.fill(x, y, x + 1, y + 12, 0xFFA855F7);
        context.drawTextWithShadow(mc.textRenderer, text, x + 3, y + 2, WHITE);
        return y + 13;
    }

    private static int count(MinecraftClient mc, Item item) {
        int total = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(item)) total += stack.getCount();
        }
        return total;
    }

    private static void key(DrawContext context, MinecraftClient mc, String label,
                            KeyBinding binding, int x, int y, int w) {
        boolean down = binding.isPressed();
        context.fill(x, y, x + w, y + 20, down ? PRESSED : 0xA01A0B2E);
        int tx = x + (w - mc.textRenderer.getWidth(label)) / 2;
        context.drawText(mc.textRenderer, label, tx, y + 6, down ? 0xFF000000 : WHITE, false);
    }

    private static int keystrokes(DrawContext context, MinecraftClient mc, int y) {
        int x = left(context, mc, 64);
        key(context, mc, "W", mc.options.forwardKey, x + 22, y, 20);
        key(context, mc, "A", mc.options.leftKey, x, y + 22, 20);
        key(context, mc, "S", mc.options.backKey, x + 22, y + 22, 20);
        key(context, mc, "D", mc.options.rightKey, x + 44, y + 22, 20);

        long now = System.currentTimeMillis();
        boolean l = mc.options.attackKey.isPressed();
        boolean r = mc.options.useKey.isPressed();
        if (l && !leftWas) leftClicks.add(now);
        if (r && !rightWas) rightClicks.add(now);
        leftWas = l;
        rightWas = r;
        while (!leftClicks.isEmpty() && now - leftClicks.peek() > 1000) leftClicks.poll();
        while (!rightClicks.isEmpty() && now - rightClicks.peek() > 1000) rightClicks.poll();

        boolean cps = PixleClient.config.cps;
        key(context, mc, cps ? "L " + leftClicks.size() : "LMB", mc.options.attackKey, x, y + 44, 31);
        key(context, mc, cps ? "R " + rightClicks.size() : "RMB", mc.options.useKey, x + 33, y + 44, 31);
        key(context, mc, "SPACE", mc.options.jumpKey, x, y + 66, 64);
        return y + 88;
    }

    private static void armor(DrawContext context, MinecraftClient mc, int y) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            int x = left(context, mc, 50);
            context.drawItem(stack, x, y);
            if (stack.isDamageable()) {
                int percent = 100 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
                context.drawTextWithShadow(mc.textRenderer, percent + "%", x + 20, y + 4,
                        percent <= 20 ? 0xFFFF5555 : WHITE);
            }
            y += 18;
        }
    }
}
