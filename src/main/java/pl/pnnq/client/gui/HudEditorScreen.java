package pl.pnnq.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import pl.pnnq.client.PnnqClient;

/** Przeciągaj myszką, żeby przesunąć. Żółty róg lub kółko myszy zmienia rozmiar. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private Hud.Widget dragged;
    private boolean resizing;
    private double offsetX, offsetY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("Edytor HUD"));
        this.parent = parent;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "Przeciągnij = przesuń. Żółty róg lub kółko = rozmiar. ESC = zapisz.",
                width / 2, height / 2, 0xFFFFFFFF);
        for (Hud.Widget w : Hud.widgets()) {
            int right = w.pos().x + (int) (w.width() * w.pos().scale);
            int bottom = w.pos().y + (int) (w.height() * w.pos().scale);
            context.fill(w.pos().x, w.pos().y, right, bottom, w.contains(mouseX, mouseY) ? 0x60FFBE14 : 0x30FFFFFF);
            Hud.draw(context, w, true);
            context.fill(right - 3, bottom - 3, right + 3, bottom + 3, 0xFFFFBE14);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Najpierw żółte rogi (zmiana rozmiaru), potem przesuwanie
        for (Hud.Widget w : Hud.widgets()) {
            double right = w.pos().x + w.width() * w.pos().scale;
            double bottom = w.pos().y + w.height() * w.pos().scale;
            if (Math.abs(mouseX - right) <= 4 && Math.abs(mouseY - bottom) <= 4) {
                dragged = w;
                resizing = true;
                return true;
            }
        }
        for (Hud.Widget w : Hud.widgets()) {
            if (w.contains(mouseX, mouseY)) {
                dragged = w;
                resizing = false;
                offsetX = mouseX - w.pos().x;
                offsetY = mouseY - w.pos().y;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragged == null) return false;
        if (resizing) {
            float scale = (float) ((mouseX - dragged.pos().x) / dragged.width());
            dragged.pos().scale = MathHelper.clamp(scale, 0.5f, 3f);
            return true;
        }
        dragged.pos().x = MathHelper.clamp((int) (mouseX - offsetX), 0, width - 10);
        dragged.pos().y = MathHelper.clamp((int) (mouseY - offsetY), 0, height - 10);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragged = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        for (Hud.Widget w : Hud.widgets()) {
            if (w.contains(mouseX, mouseY)) {
                w.pos().scale = MathHelper.clamp(w.pos().scale + (float) vertical * 0.1f, 0.5f, 3f);
                return true;
            }
        }
        return false;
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
