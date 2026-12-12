package dev.eightflay.mixin;

import dev.eightflay.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;

@Mixin(MultiPlayerGameMode.class)
public class ContainerDropMixin {
    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true)
    private void eightflay$block(int containerId, int slot, int button, ClickType type, Player player, CallbackInfo ci) {
        var slots = player.containerMenu.slots;
        if (type == ClickType.THROW && slot >= 0 && slot < slots.size() && Config.isLocked(slots.get(slot).getItem())) ci.cancel();
    }
}
