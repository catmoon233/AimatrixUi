package net.exmo.aimatrix_ui.mixin;

import net.exmo.aimatrix_ui.Config;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.main.RenderOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderOverlay.class)
public class RPGHudHideItemMixin {
    @Inject(method = "preventEventType", at = @At("HEAD"), cancellable = true,remap = false)
    private static void preventEventType(HudElementType type, CallbackInfoReturnable<Boolean> cir) {
        if (Config.show_inventory_items && type.equals(HudElementType.HOTBAR)) {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }
}
