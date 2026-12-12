package pl.pnnq.client.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import pl.pnnq.client.Config;
import pl.pnnq.client.PnnqClient;

import java.util.ArrayList;
import java.util.List;

public final class Hud {
    /** Jeden przesuwalny element ekranu. */
    public record Widget(String name, Config.Element pos, int width, int height) {
        public boolean contains(double x, double y) {
            return x >= pos.x && y >= pos.y && x <= pos.x + width * pos.scale && y <= pos.y + height * pos.scale;
        }
    }

    private Hud() {}

    public static List<Widget> widgets() {
        Config c = PnnqClient.config;
        List<Widget> list = new ArrayList<>();
        if (c.armorHud) {
            add(list, "helmet", c.helmet, 46, 18);
            add(list, "chest", c.chest, 46, 18);
            add(list, "legs", c.legs, 46, 18);
            add(list, "boots", c.boots, 46, 18);
        }
        if (c.watermark) add(list, "watermark", c.watermarkPos, 80, 10);
        if (c.head.x < 0) c.head.x = MinecraftClient.getInstance().getWindow().getScaledWidth() - 28;
        add(list, "head", c.head, 24, 24);
        add(list, "fps", c.fps, 52, 10);
        add(list, "ping", c.ping, 52, 10);
        add(list, "coords", c.coords, 120, 10);
        add(list, "potions", c.potions, 120, 30);
        return list;
    }

    private static void add(List<Widget> list, String name, Config.Element pos, int w, int h) {
        if (pos.enabled) list.add(new Widget(name, pos, w, h));
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden || client.currentScreen instanceof HudEditorScreen) return;
        for (Widget widget : widgets()) draw(context, widget, false);
    }

    /** preview = tryb edytora: pokazuje przykładowe dane, gdy nie ma czego wyświetlić. */
    public static void draw(DrawContext context, Widget widget, boolean preview) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer text = client.textRenderer;
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.translate(widget.pos().x, widget.pos().y, 0f);
        matrices.scale(widget.pos().scale, widget.pos().scale, 1f);
        switch (widget.name()) {
            case "head" -> HeadIcon.draw(context, 2, 2, 20);
            case "watermark" -> context.drawTextWithShadow(text, PnnqClient.NAME, 0, 0, 0xFFFFBE14);
            case "helmet" -> armor(context, EquipmentSlot.HEAD, Items.DIAMOND_HELMET.getDefaultStack(), preview);
            case "chest" -> armor(context, EquipmentSlot.CHEST, Items.DIAMOND_CHESTPLATE.getDefaultStack(), preview);
            case "legs" -> armor(context, EquipmentSlot.LEGS, Items.DIAMOND_LEGGINGS.getDefaultStack(), preview);
            case "boots" -> armor(context, EquipmentSlot.FEET, Items.DIAMOND_BOOTS.getDefaultStack(), preview);
            case "fps" -> context.drawTextWithShadow(text, "FPS: " + client.getCurrentFps(), 0, 0, 0xFFFFFFFF);
            case "ping" -> {
                PlayerListEntry entry = client.player == null || client.getNetworkHandler() == null ? null
                        : client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                context.drawTextWithShadow(text, "Ping: " + (entry == null ? 0 : entry.getLatency()), 0, 0, 0xFFFFFFFF);
            }
            case "coords" -> {
                String s = client.player == null ? "XYZ: 0 64 0" : String.format("XYZ: %d %d %d",
                        client.player.getBlockX(), client.player.getBlockY(), client.player.getBlockZ());
                context.drawTextWithShadow(text, s, 0, 0, 0xFFFFFFFF);
            }
            case "potions" -> potions(context, preview);
            default -> {
            }
        }
        matrices.pop();
    }

    private static void armor(DrawContext context, EquipmentSlot slot, ItemStack sample, boolean preview) {
        MinecraftClient client = MinecraftClient.getInstance();
        ItemStack stack = client.player == null ? ItemStack.EMPTY : client.player.getEquippedStack(slot);
        if (stack.isEmpty()) {
            if (!preview) return;
            stack = sample;
        }
        context.drawItem(stack, 0, 0);
        context.drawStackOverlay(client.textRenderer, stack, 0, 0);
        if (stack.isDamageable()) {
            int left = stack.getMaxDamage() - stack.getDamage();
            float ratio = left / (float) stack.getMaxDamage();
            int color = ratio > 0.5f ? 0xFF55FF55 : ratio > 0.2f ? 0xFFFFFF55 : 0xFFFF5555;
            context.drawTextWithShadow(client.textRenderer, String.valueOf(left), 20, 5, color);
        }
    }

    private static void potions(DrawContext context, boolean preview) {
        MinecraftClient client = MinecraftClient.getInstance();
        int y = 0;
        if (client.player != null) {
            for (StatusEffectInstance effect : client.player.getStatusEffects()) {
                String name = Text.translatable(effect.getEffectType().value().getTranslationKey()).getString();
                if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
                int seconds = effect.getDuration() / 20;
                String time = effect.isInfinite() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60);
                context.drawTextWithShadow(client.textRenderer, name + "  " + time, 0, y, 0xFFFFFFFF);
                y += 10;
            }
        }
        if (y == 0 && preview) {
            context.drawTextWithShadow(client.textRenderer, "Siła 2  1:30", 0, 0, 0xFFFFFFFF);
            context.drawTextWithShadow(client.textRenderer, "Szybkość  3:00", 0, 10, 0xFFFFFFFF);
        }
    }
}
