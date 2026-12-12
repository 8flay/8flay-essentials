package dev.eightflay.mixin;

import dev.eightflay.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.player.LocalPlayer;

@Mixin(LocalPlayer.class)
public class PlayerDropMixin {
    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void eightflay$block(boolean all, CallbackInfoReturnable<Boolean> ci) {
        if (Config.isLocked(((LocalPlayer) (Object) this).getMainHandItem())) ci.setReturnValue(false);
    }
}
