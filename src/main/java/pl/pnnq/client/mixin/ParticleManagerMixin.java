package pl.pnnq.client.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pnnq.client.PnnqClient;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;I)V",
            at = @At("HEAD"), cancellable = true)
    private void pnnq$noTotem(Entity entity, ParticleEffect effect, int maxAge, CallbackInfo ci) {
        if (PnnqClient.config.noTotemParticles && effect.getType() == ParticleTypes.TOTEM_OF_UNDYING) ci.cancel();
    }

    @Inject(method = "addBlockBreakParticles", at = @At("HEAD"), cancellable = true)
    private void pnnq$noBreakParticles(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (PnnqClient.config.fpsBoost) ci.cancel();
    }
}
