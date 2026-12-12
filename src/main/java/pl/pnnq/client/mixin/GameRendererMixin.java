package pl.pnnq.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pnnq.client.PnnqClient;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void pnnq$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (changingFov && PnnqClient.config.zoom && PnnqClient.zoomKey.isPressed()) {
            cir.setReturnValue(cir.getReturnValueF() / 4f);
        }
    }

    // Mniejsza animacja totemu po "popnięciu": skalujemy względem środka ekranu
    @Inject(method = "renderFloatingItem", at = @At("HEAD"))
    private void pnnq$totemStart(DrawContext context, float tickDelta, CallbackInfo ci) {
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        if (PnnqClient.config.miniTotem) {
            float s = PnnqClient.config.totemSize / 100f;
            float cx = context.getScaledWindowWidth() / 2f;
            float cy = context.getScaledWindowHeight() / 2f;
            matrices.translate(cx, cy, 0f);
            matrices.scale(s, s, 1f);
            matrices.translate(-cx, -cy, 0f);
        }
    }

    @Inject(method = "renderFloatingItem", at = @At("RETURN"))
    private void pnnq$totemEnd(DrawContext context, float tickDelta, CallbackInfo ci) {
        context.getMatrices().pop();
    }
}
