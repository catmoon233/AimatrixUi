package net.exmo.aimatrix_ui.mixin;

import com.tacz.guns.client.gui.overlay.GunHudOverlay;
import com.tacz.guns.client.init.ClientSetupEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientSetupEvent.class)
public class CancleHudInit {
    @Redirect(remap = false,method ="onRegisterGuiOverlays",at = @At(value = "INVOKE", target = "Lnet/minecraftforge/client/event/RegisterGuiOverlaysEvent;registerAboveAll(Ljava/lang/String;Lnet/minecraftforge/client/gui/overlay/IGuiOverlay;)V"))
    private static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent instance, String name, IGuiOverlay overlay) {
        if (overlay instanceof GunHudOverlay) {

        } else {
            instance.registerAboveAll(name, overlay);
        }
    }
}
