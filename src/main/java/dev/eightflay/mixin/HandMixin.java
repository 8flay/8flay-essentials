package dev.eightflay.mixin;

import dev.eightflay.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

@Mixin(ItemInHandRenderer.class)
public class HandMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void eightflay$push(AbstractClientPlayer player, float partial, float pitch, InteractionHand hand, float swing,
                                ItemStack stack, float equip, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
        pose.pushPose();
        Config c = Config.c;
        if (!c.enabled) return;
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == HumanoidArm.RIGHT ? 1 : -1;
        // um die Hand herum skalieren, sonst ändert sich die sichtbare Größe nicht
        pose.translate(side * 0.56f + c.handX, -0.52f + c.handY, -0.72f - c.handZ);
        pose.scale(c.handScale, c.handScale, c.handScale);
        pose.translate(-side * 0.56f, 0.52f, 0.72f);
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void eightflay$pop(AbstractClientPlayer player, float partial, float pitch, InteractionHand hand, float swing,
                               ItemStack stack, float equip, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
