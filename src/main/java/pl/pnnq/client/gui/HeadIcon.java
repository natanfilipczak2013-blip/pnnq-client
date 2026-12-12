package pl.pnnq.client.gui;

import com.mojang.authlib.GameProfile;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.util.Uuids;
import pl.pnnq.client.PnnqClient;

/** Głowa ze skina pN__Nq, pobierana po nicku. */
public final class HeadIcon {
    private static volatile GameProfile profile;
    private static boolean requested;

    private HeadIcon() {}

    public static void draw(DrawContext context, int x, int y, int size) {
        MinecraftClient client = MinecraftClient.getInstance();
        // Gdy grasz jako pN__Nq, bierzemy skina prosto z Twojego konta
        if (!requested && client.getSession().getUsername().equalsIgnoreCase(PnnqClient.OWNER)
                && !client.getGameProfile().getProperties().isEmpty()) {
            requested = true;
            profile = client.getGameProfile();
        }
        if (!requested) {
            requested = true;
            SkullBlockEntity.fetchProfileByName(PnnqClient.OWNER).thenAccept(found -> profile = found.orElseGet(
                    () -> new GameProfile(Uuids.getOfflinePlayerUuid(PnnqClient.OWNER), PnnqClient.OWNER)));
        }
        if (profile == null) return;
        context.fill(x - 2, y - 2, x + size + 2, y + size + 2, 0xFFFFBE14);
        PlayerSkinDrawer.draw(context, client.getSkinProvider().getSkinTextures(profile), x, y, size);
    }
}
