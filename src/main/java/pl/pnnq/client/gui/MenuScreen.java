package pl.pnnq.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import pl.pnnq.client.Config;
import pl.pnnq.client.FpsBoost;
import pl.pnnq.client.PnnqClient;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"HUD", "Widok", "Itemy", "Wygląd"};
    private static int tab = 0;

    private final Screen parent;
    private int slot;

    public MenuScreen(Screen parent) {
        super(Text.literal(PnnqClient.NAME));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = PnnqClient.config;
        slot = 0;
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            ButtonWidget button = ButtonWidget.builder(Text.literal(TABS[i]), b -> {
                tab = index;
                clearAndInit();
            }).dimensions(width / 2 - 160 + i * 80, 40, 78, 20).build();
            button.active = i != tab;
            addDrawableChild(button);
        }

        switch (tab) {
            case 0 -> {
                toggle("Status zbroi", () -> c.armorHud, v -> c.armorHud = v);
                toggle("Licznik FPS", () -> c.fps.enabled, v -> c.fps.enabled = v);
                toggle("Hełm", () -> c.helmet.enabled, v -> c.helmet.enabled = v);
                toggle("Klata", () -> c.chest.enabled, v -> c.chest.enabled = v);
                toggle("Spodnie", () -> c.legs.enabled, v -> c.legs.enabled = v);
                toggle("Buty", () -> c.boots.enabled, v -> c.boots.enabled = v);
                toggle("Czas potek", () -> c.potions.enabled, v -> c.potions.enabled = v);
                toggle("Koordynaty", () -> c.coords.enabled, v -> c.coords.enabled = v);
                toggle("Ping", () -> c.ping.enabled, v -> c.ping.enabled = v);
                place(ButtonWidget.builder(Text.literal("Przesuń i powiększ HUD"),
                        b -> client.setScreen(new HudEditorScreen(this))).build());
            }
            case 1 -> {
                toggle("Fullbright", () -> c.fullbright, v -> c.fullbright = v);
                toggle("FPS Boost", () -> c.fpsBoost, FpsBoost::set);
                toggle("Perspektywa (trzymaj)", () -> c.freelook, v -> c.freelook = v);
                toggle("Zoom (trzymaj)", () -> c.zoom, v -> c.zoom = v);
                toggle("Mój nametag", () -> c.ownNametag, v -> c.ownNametag = v);
                toggle("Low fire", () -> c.lowFire, v -> c.lowFire = v);
                slider("Wysokość ognia", 0, 100, c.fireHeight, v -> c.fireHeight = v);
            }
            case 2 -> {
                toggle("Mini itemy", () -> c.miniItems, v -> c.miniItems = v);
                slider("Rozmiar itemów", 20, 100, c.itemSize, v -> c.itemSize = v);
                toggle("Mała tarcza", () -> c.miniShield, v -> c.miniShield = v);
                slider("Rozmiar tarczy", 20, 100, c.shieldSize, v -> c.shieldSize = v);
                toggle("Mały totem", () -> c.miniTotem, v -> c.miniTotem = v);
                slider("Rozmiar totemu", 10, 100, c.totemSize, v -> c.totemSize = v);
                toggle("Bez cząsteczek totemu", () -> c.noTotemParticles, v -> c.noTotemParticles = v);
                toggle("Kolor tarczy", () -> c.shieldColor, v -> c.shieldColor = v);
            }
            default -> {
                place(ButtonWidget.builder(Text.literal("Tło: " + Backgrounds.NAMES[
                        Math.floorMod(c.background, Backgrounds.NAMES.length)]), b -> {
                    c.background = Math.floorMod(c.background + 1, Backgrounds.NAMES.length);
                    b.setMessage(Text.literal("Tło: " + Backgrounds.NAMES[c.background]));
                }).build());
                toggle("Tło też w menu gry", () -> c.backgroundInGameMenus, v -> c.backgroundInGameMenus = v);
                toggle("Napis w rogu", () -> c.watermark, v -> c.watermark = v);
                toggle("Korony", () -> c.crowns, v -> c.crowns = v);
                toggle("Głowa na ekranie", () -> c.head.enabled, v -> c.head.enabled = v);

                TextFieldWidget nick = new TextFieldWidget(textRenderer, 150, 20, Text.literal("Nick"));
                nick.setMaxLength(16);
                nick.setPlaceholder(Text.literal("nick gracza z modem"));
                place(nick);
                place(ButtonWidget.builder(Text.literal("Dodaj / usuń koronę"), b -> {
                    String name = nick.getText().trim();
                    if (name.isEmpty()) return;
                    if (!c.crownNicks.removeIf(name::equalsIgnoreCase)) c.crownNicks.add(name);
                    nick.setText("");
                }).build());
            }
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(width / 2 - 50, height - 26, 100, 20).build());
    }

    /** Układa widgety w dwóch kolumnach. */
    private void place(ClickableWidget widget) {
        widget.setDimensionsAndPosition(150, 20, width / 2 - 154 + (slot % 2) * 158, 68 + (slot / 2) * 24);
        addDrawableChild(widget);
        slot++;
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "§aWŁ" : "§cWYŁ"));
    }

    private void toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        place(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label(name, get.getAsBoolean()));
        }).build());
    }

    private void slider(String name, int min, int max, int current, IntConsumer set) {
        double start = (current - min) / (double) (max - min);
        place(new SliderWidget(0, 0, 150, 20, Text.literal(name + ": " + current + "%"), start) {
            private int number() {
                return min + (int) Math.round(value * (max - min));
            }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal(name + ": " + number() + "%"));
            }

            @Override
            protected void applyValue() {
                set.accept(number());
            }
        });
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        Backgrounds.draw(context, width, height);
        context.fill(width / 2 - 168, 34, width / 2 + 168, height - 30, 0x90000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(textRenderer, PnnqClient.NAME, 8, 8, 0xFFFFBE14);
        context.drawCenteredTextWithShadow(textRenderer, "pN__Nq client", width / 2, 20, 0xFFFFFFFF);
        HeadIcon.draw(context, width - 30, 6, 24);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (PnnqClient.menuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        PnnqClient.config.save();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
