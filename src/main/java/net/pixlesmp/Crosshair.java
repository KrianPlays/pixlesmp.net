package net.pixlesmp;

import net.minecraft.client.gui.DrawContext;

final class Crosshair {
    static final int N = 11;
    static final String[] PRESET_NAMES = {"Plus", "Dot", "Circle", "X", "Empty"};
    static final String PLUS = make((x, y) -> (x == 5 && y >= 2 && y <= 8) || (y == 5 && x >= 2 && x <= 8));
    static final String[] PRESETS = {
            PLUS,
            make((x, y) -> Math.abs(x - 5) <= 1 && Math.abs(y - 5) <= 1),
            make((x, y) -> Math.round(Math.hypot(x - 5, y - 5)) == 4),
            make((x, y) -> Math.abs(x - 5) == Math.abs(y - 5) && Math.abs(x - 5) <= 3),
            make((x, y) -> false)
    };
    static final String[] COLOR_NAMES = {"White", "Purple", "Red", "Green", "Cyan", "Yellow", "Pink"};
    static final int[] COLORS = {0xFFFFFFFF, 0xFFA855F7, 0xFFFF4040, 0xFF40FF60, 0xFF40E0FF, 0xFFFFE040, 0xFFFF60C0};

    private interface Shape { boolean at(int x, int y); }

    private static String make(Shape shape) {
        StringBuilder out = new StringBuilder();
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) out.append(shape.at(x, y) ? '1' : '0');
        }
        return out.toString();
    }

    static String pixels() {
        String p = PixleClient.config.crosshairPixels;
        return p != null && p.length() == N * N ? p : PLUS;
    }

    static int color() {
        return COLORS[Math.floorMod(PixleClient.config.crosshairColor, COLORS.length)];
    }

    static void render(DrawContext context) {
        String p = pixels();
        int s = Math.max(1, Math.min(3, PixleClient.config.crosshairSize));
        int left = context.getScaledWindowWidth() / 2 - N * s / 2;
        int top = context.getScaledWindowHeight() / 2 - N * s / 2;
        for (int i = 0; i < N * N; i++) {
            if (p.charAt(i) != '1') continue;
            int x = left + (i % N) * s, y = top + (i / N) * s;
            context.fill(x, y, x + s, y + s, color());
        }
    }
}
