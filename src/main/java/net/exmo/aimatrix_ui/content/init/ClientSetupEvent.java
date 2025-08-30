package net.exmo.aimatrix_ui.content.init;

import com.tacz.guns.client.gui.overlay.HeatBarOverlay;
import com.tacz.guns.client.gui.overlay.InteractKeyTextOverlay;
import com.tacz.guns.client.gui.overlay.KillAmountOverlay;
import net.exmo.aimatrix_ui.Aimatrix_ui;
import net.exmo.aimatrix_ui.content.screens.GunHudOverlay;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT, modid = Aimatrix_ui.MODID)
public class ClientSetupEvent {
    @SubscribeEvent
    public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        // 注册 HUD
        event.registerAboveAll("tac_gun_hud_overlay", new GunHudOverlay());


    }

}