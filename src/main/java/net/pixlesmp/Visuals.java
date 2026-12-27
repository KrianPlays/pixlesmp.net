package net.pixlesmp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.pixlesmp.mixin.GameRendererAccessor;

public final class Visuals {
    // Built-in Minecraft screen shaders
    static final String[] SHADERS = {"Off", "Creeper", "Spider", "Invert"};
    static final String[] FILTERS = {"Off", "Purple", "Midnight", "Sunset", "Ice", "Toxic", "Rose", "Dark"};
    private static final int[] COLORS = {0, 0x309333EA, 0x40101050, 0x30FF7A1A, 0x2840C8FF, 0x2840FF40, 0x28FF4F9A, 0x50000000};

    private static boolean applied;

    static void tick(MinecraftClient client) {
        if (client.world == null) {
            applied = false;
            return;
        }
        int i = Math.floorMod(PixleClient.config.shader, SHADERS.length);
        if (i == 0) {
            if (applied) client.gameRenderer.clearPostProcessor();
            applied = false;
            return;
        }
        Identifier wanted = Identifier.ofVanilla(SHADERS[i].toLowerCase(java.util.Locale.ROOT));
        if (!wanted.equals(client.gameRenderer.getPostProcessorId())) {
            ((GameRendererAccessor) client.gameRenderer).pixlesmp$setPostProcessor(wanted);
        }
        applied = true;
    }

    static void filter(DrawContext context) {
        int color = COLORS[Math.floorMod(PixleClient.config.filter, COLORS.length)];
        if (color != 0) {
            context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), color);
        }
    }
}
