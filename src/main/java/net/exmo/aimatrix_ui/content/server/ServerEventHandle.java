package net.exmo.aimatrix_ui.content.server;

import net.exmo.aimatrix_ui.Aimatrix_ui;
import net.exmo.aimatrix_ui.content.network.DamageCauseMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber
public class ServerEventHandle {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void CauseDamage(LivingDamageEvent event){
        if (event.getSource().getEntity() instanceof ServerPlayer serverPlayer){
            Aimatrix_ui.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new DamageCauseMessage(event.getEntity().getUUID(), event.getAmount(), false));

        }



    }
    @SubscribeEvent
    public static void Death(LivingDeathEvent event){
        if (event.getSource().getEntity() instanceof ServerPlayer serverPlayer){
            Aimatrix_ui.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new DamageCauseMessage(event.getEntity().getUUID(), 0, true));
        }
    }
}
