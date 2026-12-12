package pl.pnnq.client.gui;

import net.minecraft.client.gui.DrawContext;
import pl.pnnq.client.PnnqClient;

import java.util.Random;

/** Animowane tła rysowane kodem (bez obrazków). */
public final class Backgrounds {
    public static final String[] NAMES = {
            "Galaktyka", "Zachód słońca", "Zorza polarna", "Matrix", "Ocean",
            "Lawa", "Zimowa noc", "Czarne złoto", "Brak"
    };

    private Backgrounds() {}

    private static int index() {
        return Math.floorMod(PnnqClient.config.background, NAMES.length);
    }

    public static boolean isNone() {
        return index() == NAMES.length - 1;
    }

    public static void draw(DrawContext c, int w, int h) {
        double t = (System.currentTimeMillis() % 1_000_000L) / 1000.0;
        switch (index()) {
            case 0 -> { // Galaktyka: migające gwiazdy
                c.fillGradient(0, 0, w, h, 0xFF090521, 0xFF2A0F4A);
                Random r = new Random(7);
                for (int i = 0; i < 160; i++) {
                    int x = r.nextInt(w), y = r.nextInt(h);
                    int a = 90 + (int) (165 * Math.abs(Math.sin(t + i)));
                    c.fill(x, y, x + 1 + (i % 11 == 0 ? 1 : 0), y + 1 + (i % 11 == 0 ? 1 : 0), a << 24 | 0xFFFFFF);
                }
            }
            case 1 -> { // Zachód słońca: słońce i paski
                c.fillGradient(0, 0, w, h, 0xFF2B1055, 0xFFFF7A45);
                int cx = w / 2, cy = h * 2 / 3, radius = h / 4;
                for (int y = -radius; y < radius; y += 2) {
                    int half = (int) Math.sqrt(radius * radius - y * y);
                    if (y < 0 || Math.floorMod(y + (int) (t * 6), 10) > 3) {
                        c.fill(cx - half, cy + y, cx + half, cy + y + 2, 0xFFFFD166);
                    }
                }
                c.fill(0, cy + radius, w, h, 0xFF180A2E);
            }
            case 2 -> { // Zorza polarna
                c.fillGradient(0, 0, w, h, 0xFF020B1F, 0xFF06263A);
                for (int x = 0; x < w; x += 4) {
                    int top = (int) (h * 0.2 + Math.sin(x * 0.02 + t) * 25 + Math.sin(x * 0.051 - t * 0.7) * 12);
                    c.fillGradient(x, top, x + 4, top + h / 4, 0x0022FFAA, 0x8822FFAA);
                    c.fillGradient(x, top + h / 4, x + 4, top + h / 2, 0x8822FFAA, 0x008855FF);
                }
            }
            case 3 -> { // Matrix: spadające zielone smugi
                c.fill(0, 0, w, h, 0xFF000800);
                Random r = new Random(3);
                for (int x = 0; x < w; x += 8) {
                    int speed = 30 + r.nextInt(70);
                    int y = (int) ((t * speed + r.nextInt(h + 80)) % (h + 80));
                    c.fillGradient(x, y - 70, x + 2, y, 0x0000FF41, 0xFF00FF41);
                    c.fill(x, y, x + 2, y + 2, 0xFFCCFFCC);
                }
            }
            case 4 -> waves(c, w, h, t, 0xFF8FD3F4, 0xFF1B6CA8, new int[]{0xFF1F7FB8, 0xFF155E8E, 0xFF0D3F63});
            case 5 -> waves(c, w, h, t * 0.4, 0xFF1A0500, 0xFF5A1200, new int[]{0xFFB83000, 0xFFE35A00, 0xFFFF9A1F});
            case 6 -> { // Zimowa noc: padający śnieg
                c.fillGradient(0, 0, w, h, 0xFF0C1B36, 0xFF466A94);
                Random r = new Random(11);
                for (int i = 0; i < 130; i++) {
                    int speed = 12 + r.nextInt(30);
                    int x = Math.floorMod(r.nextInt(w) + (int) (Math.sin(t + i) * 6), w);
                    int y = (int) ((t * speed + r.nextInt(h)) % h);
                    c.fill(x, y, x + 2, y + 2, 0xDDFFFFFF);
                }
                c.fill(0, h - 14, w, h, 0xFFE8F1FA);
            }
            case 7 -> { // Czarne złoto: przesuwające się linie
                c.fillGradient(0, 0, w, h, 0xFF050505, 0xFF17120A);
                for (int y = 0; y < h; y += 3) {
                    int x = (int) ((y * 3 + t * 40) % (w + h)) - h / 2;
                    c.fill(x, y, x + 60, y + 1, 0x88FFBE14);
                    c.fill(w - x, y + 1, w - x + 30, y + 2, 0x55FFD966);
                }
            }
            default -> c.fill(0, 0, w, h, 0x90000000);
        }
    }

    private static void waves(DrawContext c, int w, int h, double t, int top, int bottom, int[] colors) {
        c.fillGradient(0, 0, w, h, top, bottom);
        for (int layer = 0; layer < colors.length; layer++) {
            int base = h * (55 + layer * 13) / 100;
            for (int x = 0; x < w; x += 3) {
                int y = base + (int) (Math.sin(x * 0.03 + t * (1.5 + layer * 0.5) + layer * 2) * 8);
                c.fill(x, y, x + 3, h, colors[layer]);
            }
        }
    }
}
