package pl.pnnq.client.mixin;

import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pnnq.client.Crowns;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void pnnq$crown(Entity entity, CallbackInfoReturnable<Text> cir) {
        if (entity instanceof PlayerEntity player) {
            cir.setReturnValue(Crowns.decorate(player.getGameProfile().getName(), cir.getReturnValue()));
        }
    }
}
