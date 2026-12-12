package dev.eightflay.mixin;

import dev.eightflay.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;

@Mixin(CreativeModeInventoryScreen.class)
public class CreativeDropMixin {
    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void eightflay$block(Slot slot, int id, int button, ClickType type, CallbackInfo ci) {
        if (type == ClickType.THROW && slot != null && Config.isLocked(slot.getItem())) ci.cancel();
    }
}
