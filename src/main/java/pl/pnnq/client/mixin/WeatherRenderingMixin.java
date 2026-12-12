package pl.pnnq.client.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pnnq.client.PnnqClient;

@Mixin(WeatherRendering.class)
public class WeatherRenderingMixin {
    @Inject(method = "renderPrecipitation(Lnet/minecraft/world/World;Lnet/minecraft/client/render/VertexConsumerProvider;IFLnet/minecraft/util/math/Vec3d;)V",
            at = @At("HEAD"), cancellable = true)
    private void pnnq$noRain(World world, VertexConsumerProvider consumers, int ticks, float tickDelta, Vec3d pos, CallbackInfo ci) {
        if (PnnqClient.config.fpsBoost) ci.cancel();
    }
}
