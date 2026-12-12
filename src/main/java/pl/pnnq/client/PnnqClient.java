package pl.pnnq.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.pnnq.client.gui.HeadIcon;
import pl.pnnq.client.gui.Hud;
import pl.pnnq.client.gui.MenuScreen;
import pl.pnnq.client.mixin.SimpleOptionAccessor;

public class PnnqClient implements ClientModInitializer {
    public static final String NAME = "pN__Nq client";
    public static final String OWNER = "pN__Nq";
    public static final Logger LOGGER = LoggerFactory.getLogger("pnnqclient");
    public static Config config = new Config();

    public static KeyBinding menuKey;
    public static KeyBinding freelookKey;
    public static KeyBinding zoomKey;

    private static boolean fullbrightApplied;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        menuKey = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        freelookKey = key("freelook", GLFW.GLFW_KEY_LEFT_ALT);
        zoomKey = key("zoom", GLFW.GLFW_KEY_C);
        Crowns.loadRemoteList();

        ClientTickEvents.END_CLIENT_TICK.register(PnnqClient::tick);
        HudRenderCallback.EVENT.register((context, tickCounter) -> Hud.render(context));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            if (fullbrightApplied) setGamma(client, config.oldGamma);
            config.save();
        });

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof TitleScreen || screen instanceof GameMenuScreen)) return;
            Screens.getButtons(screen).add(ButtonWidget
                    .builder(Text.literal(NAME), b -> client.setScreen(new MenuScreen(screen)))
                    .dimensions(4, 4, 90, 20)
                    .build());
            ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, delta) ->
                    HeadIcon.draw(context, s.width - 28, 4, 24));
        });
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pnnqclient." + name, InputUtil.Type.KEYSYM, code, "key.categories.pnnqclient"));
    }

    private static void tick(MinecraftClient client) {
        while (menuKey.wasPressed()) {
            if (client.currentScreen == null) client.setScreen(new MenuScreen(null));
        }
        Freelook.tick(client);
        updateFullbright(client);
    }

    private static void updateFullbright(MinecraftClient client) {
        double current = client.options.getGamma().getValue();
        if (config.fullbright) {
            if (current < 15.0) {
                if (current <= 1.0) config.oldGamma = current;
                setGamma(client, 16.0);
            }
            fullbrightApplied = true;
        } else if (fullbrightApplied || current > 1.0) {
            setGamma(client, config.oldGamma);
            fullbrightApplied = false;
        }
    }

    /** setValue() obcina gamma do 100%, dlatego zapisujemy pole bezpośrednio. */
    @SuppressWarnings("unchecked")
    private static void setGamma(MinecraftClient client, double value) {
        ((SimpleOptionAccessor<Double>) (Object) client.options.getGamma()).pnnq$setRawValue(value);
    }
}
