package net.exmo.aimatrix_ui.content.data;

import java.util.UUID;

public class DamageDisplayData {
    private final UUID uuid;
    private long timestamp;
    private boolean first;

    public float getDamage() {
        return damage;
    }

    public DamageDisplayData setDamage(float damage) {
        this.damage = damage;
        return this;
    }

    public UUID getUuid() {
        return uuid;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public DamageDisplayData setTimestamp(long timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public boolean isKill() {
        return isKill;
    }

    public DamageDisplayData setKill(boolean kill) {
        isKill = kill;
        return this;
    }

    private float damage;
    private boolean isKill;

    public DamageDisplayData(UUID uuid) {
        this.uuid = uuid;
    }

    public boolean isFirst() {
        return first;
    }

    public DamageDisplayData setFirst(boolean b) {
        first = b;
        return this;
    }
}
