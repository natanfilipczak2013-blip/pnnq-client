package pl.pnnq.client.mixin;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pnnq.client.PnnqClient;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void pnnq$fireStart(MatrixStack matrices, VertexConsumerProvider consumers, CallbackInfo ci) {
        boolean low = PnnqClient.config.lowFire;
        if (low && PnnqClient.config.fireHeight <= 0) {
            ci.cancel();
            return;
        }
        matrices.push();
        if (low) matrices.translate(0f, -(1f - PnnqClient.config.fireHeight / 100f) * 0.6f, 0f);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void pnnq$fireEnd(MatrixStack matrices, VertexConsumerProvider consumers, CallbackInfo ci) {
        matrices.pop();
    }
}
