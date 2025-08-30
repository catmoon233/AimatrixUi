package net.exmo.aimatrix_ui.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.spectator.PlayerMenuItem;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(PlayerMenuItem.class)
public abstract class SpectatorCantTeleportMixin {


    @Inject(method = "selectItem", at = @At("HEAD"), cancellable = true)
    public void handle(SpectatorMenu spectatorMenu, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player==null)return;
        if (!player.hasPermissions(4)){
            ci.cancel();
        }
    }
}
