package net.exmo.aimatrix_ui.mixin;

import com.atsuishio.superbwarfare.event.LivingEventHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEventHandler.class)
public class PlayerKillerHandleMixin {
    @Inject(method = "handlePlayerKillEntity", at = @At("HEAD"), cancellable = true,remap = false)
    private static void handlePlayerKillEntity(LivingDeathEvent event, CallbackInfo ci) {
        if (!(event.getEntity() instanceof Player)){
            ci.cancel();
        }
    }
}
