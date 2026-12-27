package net.pixlesmp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.particle.ParticlesMode;

final class FpsBoost {
    static void toggle() {
        Config c = PixleClient.config;
        GameOptions o = MinecraftClient.getInstance().options;
        if (!c.fpsBoost) {
            c.savedVideo = new int[] {
                    o.getParticles().getValue().ordinal(),
                    o.getCloudRenderMode().getValue().ordinal(),
                    o.getEntityShadows().getValue() ? 1 : 0,
                    o.getViewDistance().getValue(),
                    o.getSimulationDistance().getValue(),
                    o.getBiomeBlendRadius().getValue(),
                    (int) Math.round(o.getEntityDistanceScaling().getValue() * 100),
                    o.getAo().getValue() ? 1 : 0
            };
            o.getParticles().setValue(ParticlesMode.MINIMAL);
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getEntityShadows().setValue(false);
            o.getViewDistance().setValue(Math.min(8, c.savedVideo[3]));
            o.getSimulationDistance().setValue(5);
            o.getBiomeBlendRadius().setValue(0);
            o.getEntityDistanceScaling().setValue(0.75);
            o.getAo().setValue(false);
        } else if (c.savedVideo != null && c.savedVideo.length == 8) {
            int[] s = c.savedVideo;
            o.getParticles().setValue(ParticlesMode.values()[s[0]]);
            o.getCloudRenderMode().setValue(CloudRenderMode.values()[s[1]]);
            o.getEntityShadows().setValue(s[2] == 1);
            o.getViewDistance().setValue(s[3]);
            o.getSimulationDistance().setValue(s[4]);
            o.getBiomeBlendRadius().setValue(s[5]);
            o.getEntityDistanceScaling().setValue(s[6] / 100.0);
            o.getAo().setValue(s[7] == 1);
        }
        c.fpsBoost = !c.fpsBoost;
        o.write();
    }
}
