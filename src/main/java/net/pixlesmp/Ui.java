package net.pixlesmp;

import net.minecraft.client.gui.DrawContext;

/** Drawing helpers for the menu. */
final class Ui {
    static void round(DrawContext context, int x, int y, int w, int h, int r, int top, int bottom) {
        for (int row = 0; row < h; row++) {
            int edge = Math.min(row, h - 1 - row);
            int inset = 0;
            if (edge < r) {
                double d = r - edge - 0.5;
                inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            }
            context.fill(x + inset, y + row, x + w - inset, y + row + 1,
                    mix(top, bottom, h <= 1 ? 0f : row / (float) (h - 1)));
        }
    }

    static void round(DrawContext context, int x, int y, int w, int h, int r, int color) {
        round(context, x, y, w, h, r, color, color);
    }

    static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int from = (a >>> shift) & 255, to = (b >>> shift) & 255;
            out |= (int) (from + (to - from) * t) << shift;
        }
        return out;
    }
}
