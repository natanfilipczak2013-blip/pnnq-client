package pl.pnnq.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    public static class Element {
        public boolean enabled = true;
        public int x, y;
        public float scale = 1f;

        public Element() {}

        public Element(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public boolean armorHud = true;
    public Element helmet = new Element(4, 40);
    public Element chest = new Element(4, 60);
    public Element legs = new Element(4, 80);
    public Element boots = new Element(4, 100);
    public Element fps = new Element(4, 16);
    public Element potions = new Element(4, 125);
    public Element coords = new Element(4, 28);
    public Element ping = new Element(60, 16);

    public boolean watermark = true;
    public Element watermarkPos = new Element(4, 4);
    public Element head = new Element(-1, 4); // -1 = prawy górny róg
    public boolean freelook = true;
    public boolean zoom = true;
    public boolean ownNametag = false;
    public boolean crowns = true;
    public boolean fullbright = false;
    public boolean fpsBoost = false;

    public boolean miniItems = false;
    public int itemSize = 60;
    public boolean miniShield = false;
    public int shieldSize = 60;
    public boolean miniTotem = false;
    public int totemSize = 50;
    public boolean noTotemParticles = true;
    public boolean shieldColor = true;
    public boolean lowFire = true;
    public int fireHeight = 40;

    public int background = 0;
    public boolean backgroundInGameMenus = true;

    public List<String> crownNicks = new ArrayList<>();
    /** Opcjonalny link do pliku .txt z nickami (jeden nick w linii). */
    public String crownListUrl = "";

    // Zapamiętane ustawienia gry, żeby po wyłączeniu funkcji wróciły
    public double oldGamma = 0.5;
    public FpsBoost.Saved saved;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("pnnqclient.json");
    }

    public static Config load() {
        try {
            if (Files.exists(path())) {
                Config c = GSON.fromJson(Files.readString(path(), StandardCharsets.UTF_8), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            PnnqClient.LOGGER.warn("Nie udało się wczytać configu", e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(path(), GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            PnnqClient.LOGGER.warn("Nie udało się zapisać configu", e);
        }
    }
}
