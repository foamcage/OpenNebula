package zip.nebula.client.feature.slayer.tarantula;

import net.minecraft.world.entity.decoration.ArmorStand;

public record EntitySnapshot(ArmorStand armorStand, long timestamp) {
    public ArmorStand getArmorStand() {
        return this.armorStand;
    }

    public long getTimestamp() {
        return this.timestamp;
    }
}
