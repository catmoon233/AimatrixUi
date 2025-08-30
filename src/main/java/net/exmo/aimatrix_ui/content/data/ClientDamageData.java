package net.exmo.aimatrix_ui.content.data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClientDamageData {

    public static final Map<UUID, DamageDisplayData> DAMAGE_MAP = new HashMap<>();
    public static void addDamage(UUID uuid, float damage, long timestamp, boolean kill)
    {
        if (DAMAGE_MAP.containsKey(uuid))
        {
            DAMAGE_MAP.put(uuid, new DamageDisplayData(uuid).setDamage(DAMAGE_MAP.get(uuid).getDamage() + damage).setTimestamp(timestamp).setKill(kill));
         }
        else {
            DAMAGE_MAP.put(uuid, new DamageDisplayData(uuid).setDamage(damage).setTimestamp(timestamp).setKill(kill).setFirst(true));

        }
        }
}
