package pl.pnnq.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ModelTransformationMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pnnq.client.Config;
import pl.pnnq.client.PnnqClient;
import pl.pnnq.client.TintedConsumers;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    private static final String RENDER_ITEM = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    @Inject(method = RENDER_ITEM, at = @At("HEAD"))
    private void pnnq$scaleStart(LivingEntity entity, ItemStack stack, ModelTransformationMode mode, boolean leftHanded,
                                 MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.push();
        if (!mode.isFirstPerson()) return;
        Config c = PnnqClient.config;
        float s = 1f;
        if (stack.isOf(Items.SHIELD)) {
            if (c.miniShield) s = c.shieldSize / 100f;
        } else if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
            if (c.miniTotem) s = c.totemSize / 100f;
        } else if (c.miniItems) {
            s = c.itemSize / 100f;
        }
        matrices.scale(s, s, s);
    }

    @Inject(method = RENDER_ITEM, at = @At("RETURN"))
    private void pnnq$scaleEnd(LivingEntity entity, ItemStack stack, ModelTransformationMode mode, boolean leftHanded,
                               MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.pop();
    }

    // Zielona tarcza = gotowa, czerwona = zbita (cooldown po toporze)
    @ModifyVariable(method = RENDER_ITEM, at = @At("HEAD"), argsOnly = true)
    private VertexConsumerProvider pnnq$shieldColor(VertexConsumerProvider consumers, LivingEntity entity, ItemStack stack) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!PnnqClient.config.shieldColor || !stack.isOf(Items.SHIELD) || entity != client.player) return consumers;
        boolean broken = client.player.getItemCooldownManager().isCoolingDown(stack);
        return broken ? new TintedConsumers(consumers, 1f, 0.2f, 0.2f) : new TintedConsumers(consumers, 0.3f, 1f, 0.3f);
    }
}
