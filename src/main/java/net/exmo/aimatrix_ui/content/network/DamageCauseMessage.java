package net.exmo.aimatrix_ui.content.network;

import net.exmo.aimatrix_ui.content.data.ClientDamageData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record DamageCauseMessage(UUID uuid, float damage, boolean kill) {
    public static void encode(DamageCauseMessage msg, FriendlyByteBuf buffer) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putUUID("uuid", msg.uuid);
        compoundTag.putFloat("damage", msg.damage);
        compoundTag.putBoolean("kill", msg.kill);
        buffer.writeNbt(compoundTag);
    }
    public static void handle(DamageCauseMessage msg, Supplier<NetworkEvent.Context> ctx) {

        ctx.get().enqueueWork(()->
                ClientDamageData.addDamage(msg.uuid, msg.damage, System.currentTimeMillis(), msg.kill)
        );
        ctx.get().setPacketHandled(true);
    }
    public static DamageCauseMessage decode(FriendlyByteBuf buffer) {
        CompoundTag compoundTag = buffer.readNbt();
        return new DamageCauseMessage(
                compoundTag.getUUID("uuid"),
                compoundTag.getFloat("damage"),
                compoundTag.getBoolean("kill")
        );
    }

}
