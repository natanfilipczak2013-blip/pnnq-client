package pl.pnnq.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.particle.ParticlesMode;

/** Ustawia grę pod maksymalne FPS. Nie rusza zasięgu renderowania ani symulacji. */
public final class FpsBoost {
    public static class Saved {
        GraphicsMode graphics;
        CloudRenderMode clouds;
        ParticlesMode particles;
        boolean shadows, ao, vsync;
        int biomeBlend, maxFps;
        double entityDistance, distortion;
    }

    private FpsBoost() {}

    public static void set(boolean on) {
        Config config = PnnqClient.config;
        MinecraftClient client = MinecraftClient.getInstance();
        GameOptions o = client.options;
        config.fpsBoost = on;

        if (on && config.saved == null) {
            Saved s = new Saved();
            s.graphics = o.getGraphicsMode().getValue();
            s.clouds = o.getCloudRenderMode().getValue();
            s.particles = o.getParticles().getValue();
            s.shadows = o.getEntityShadows().getValue();
            s.ao = o.getAo().getValue();
            s.vsync = o.getEnableVsync().getValue();
            s.biomeBlend = o.getBiomeBlendRadius().getValue();
            s.maxFps = o.getMaxFps().getValue();
            s.entityDistance = o.getEntityDistanceScaling().getValue();
            s.distortion = o.getDistortionEffectScale().getValue();
            config.saved = s;

            o.getGraphicsMode().setValue(GraphicsMode.FAST);
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getParticles().setValue(ParticlesMode.MINIMAL);
            o.getEntityShadows().setValue(false);
            o.getAo().setValue(false);
            o.getEnableVsync().setValue(false);
            o.getBiomeBlendRadius().setValue(0);
            o.getMaxFps().setValue(260); // 260 = bez limitu
            o.getEntityDistanceScaling().setValue(0.75);
            o.getDistortionEffectScale().setValue(0.0);
        } else if (!on && config.saved != null) {
            Saved s = config.saved;
            o.getGraphicsMode().setValue(s.graphics);
            o.getCloudRenderMode().setValue(s.clouds);
            o.getParticles().setValue(s.particles);
            o.getEntityShadows().setValue(s.shadows);
            o.getAo().setValue(s.ao);
            o.getEnableVsync().setValue(s.vsync);
            o.getBiomeBlendRadius().setValue(s.biomeBlend);
            o.getMaxFps().setValue(s.maxFps);
            o.getEntityDistanceScaling().setValue(s.entityDistance);
            o.getDistortionEffectScale().setValue(s.distortion);
            config.saved = null;
        }
        o.write();
        if (client.world != null) client.worldRenderer.reload();
        config.save();
    }
}
