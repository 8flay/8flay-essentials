package dev.eightflay.mixin;

import dev.eightflay.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.item.ItemEntity;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityMixin {
    @Inject(method = "submit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/ItemEntityRenderer;submitMultipleFromCount"))
    private void eightflay$style(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector nodes,
                                 CameraRenderState camera, CallbackInfo ci) {
        Config c = Config.c;
        if (!c.enabled) return;
        pose.scale(c.dropScale, c.dropScale, c.dropScale);
        if (c.flatLoot) {
            pose.mulPose(Axis.YP.rotation(-ItemEntity.getSpin(state.ageInTicks, state.bobOffset)));
            pose.mulPose(camera.orientation);
            pose.scale(1, 1, 0.01f);
        }
    }
}
