package net.exmo.aimatrix_ui.mixin;

import net.minecraftforge.client.event.ScreenEvent;
import net.spellcraftgaming.rpghud.event.ClientEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientEventHandler.class)
public class ClientEventHandlerMixin {
    @Inject(method = "onGuiInit", at = @At("HEAD"), cancellable = true,remap = false)
    public void onGuiInit(ScreenEvent.Init event, CallbackInfo ci) {
        ci.cancel();
    }
}
