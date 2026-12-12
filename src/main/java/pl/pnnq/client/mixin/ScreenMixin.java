package pl.pnnq.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pnnq.client.PnnqClient;
import pl.pnnq.client.gui.Backgrounds;

@Mixin(Screen.class)
public class ScreenMixin {
    @Shadow public int width;
    @Shadow public int height;

    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true)
    private void pnnq$background(DrawContext context, float delta, CallbackInfo ci) {
        if (PnnqClient.config.backgroundInGameMenus && !Backgrounds.isNone()) {
            Backgrounds.draw(context, width, height);
            ci.cancel();
        }
    }
}
