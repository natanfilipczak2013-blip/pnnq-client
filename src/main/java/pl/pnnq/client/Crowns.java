package pl.pnnq.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Korony przy nicku: złota dla właściciela, zielona dla reszty.
 * Widzisz ją u siebie, u pN__Nq oraz u nicków z listy (menu lub plik pod crownListUrl).
 */
public final class Crowns {
    private static final Set<String> REMOTE = ConcurrentHashMap.newKeySet();
    private static final Identifier FONT = Identifier.of("pnnqclient", "crown");

    private Crowns() {}

    public static void loadRemoteList() {
        String url = PnnqClient.config.crownListUrl;
        if (url == null || url.isBlank()) return;
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).build();
            HttpClient.newHttpClient()
                    .sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        if (response.statusCode() != 200) return;
                        response.body().lines().map(String::trim).filter(l -> !l.isEmpty())
                                .forEach(l -> REMOTE.add(l.toLowerCase()));
                    });
        } catch (IllegalArgumentException e) {
            PnnqClient.LOGGER.warn("Zły link do listy koron: {}", url);
        }
    }

    private static boolean has(String name) {
        if (name.equalsIgnoreCase(PnnqClient.OWNER)) return true;
        if (name.equalsIgnoreCase(MinecraftClient.getInstance().getSession().getUsername())) return true;
        if (REMOTE.contains(name.toLowerCase())) return true;
        return PnnqClient.config.crownNicks.stream().anyMatch(name::equalsIgnoreCase);
    }

    public static Text decorate(String name, Text display) {
        if (!PnnqClient.config.crowns || !has(name)) return display;
        String glyph = name.equalsIgnoreCase(PnnqClient.OWNER) ? "" : "";
        MutableText crown = Text.literal(glyph).setStyle(Style.EMPTY.withFont(FONT).withColor(0xFFFFFF));
        return Text.empty().append(crown).append(" ").append(display);
    }
}
