package dev.eightflay.mixin;

import dev.eightflay.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;

@Mixin(ScreenEffectRenderer.class)
public class TotemMixin {
    @ModifyArg(method = "renderItemActivationAnimation", index = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private PoseStack eightflay$scale(PoseStack pose) {
        float s = Config.c.enabled ? Config.c.totemScale : 1;
        pose.scale(s, s, s);
        return pose;
    }
}
