package pl.pnnq.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;

public final class Freelook {
    public static boolean active;
    public static float yaw;
    public static float pitch;
    private static Perspective previous;

    private Freelook() {}

    public static void tick(MinecraftClient client) {
        boolean wanted = PnnqClient.config.freelook && client.player != null
                && client.currentScreen == null && PnnqClient.freelookKey.isPressed();
        if (wanted && !active) {
            previous = client.options.getPerspective();
            yaw = client.player.getYaw();
            pitch = client.player.getPitch();
            client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            active = true;
        } else if (!wanted && active) {
            client.options.setPerspective(previous);
            active = false;
        }
    }

    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }
}
