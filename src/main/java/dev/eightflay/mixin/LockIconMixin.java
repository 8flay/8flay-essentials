package dev.eightflay.mixin;

import dev.eightflay.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

@Mixin(GuiGraphics.class)
public class LockIconMixin {
    @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
    private void eightflay$lock(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        if (!Config.isLocked(stack)) return;
        GuiGraphics g = (GuiGraphics) (Object) this;
        int red = 0xFFE11D48;
        g.fill(x + 11, y, x + 15, y + 1, red);
        g.fill(x + 11, y + 1, x + 12, y + 3, red);
        g.fill(x + 14, y + 1, x + 15, y + 3, red);
        g.fill(x + 10, y + 3, x + 16, y + 7, red);
    }
}
