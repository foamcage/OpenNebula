package zip.nebula.client.event;

import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;

/** Consolidated SkyBlockEvents family. */
public final class SkyBlockEvents {
    private SkyBlockEvents() {}

    public static final class HypixelMobSpawnEvent extends ClientEvent implements DispatchableEvent {
       public final LivingEntity entity;
       public final ArmorStand nametagEntity;
       public final Vec3 spawnPosition;
       public final String mobName;
       public final int level;
       public final double maxHealth;
       public final List mobTypes;

       public final Vec3 getSpawnPosition() {
          return this.spawnPosition;
       }

       public final LivingEntity getEntity() {
          return this.entity;
       }

       public final String getMobName() {
          return this.mobName;
       }

       public final ArmorStand getNametagEntity() {
          return this.nametagEntity;
       }

       public HypixelMobSpawnEvent(LivingEntity entity2, ArmorStand nametagEntity2, Vec3 spawnPosition2, String mobName2, int level2, double maxHealth2, List mobTypes2) {
          this.entity = entity2;
          this.nametagEntity = nametagEntity2;
          this.spawnPosition = spawnPosition2;
          this.mobName = mobName2;
          this.level = level2;
          this.maxHealth = maxHealth2;
          this.mobTypes = mobTypes2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof HypixelMobSpawnEvent)) {
             return false;
          } else {
             HypixelMobSpawnEvent hypixelMobSpawnEvent = (HypixelMobSpawnEvent)other;
             if (!Objects.equals(this.entity, hypixelMobSpawnEvent.entity)) {
                return false;
             } else if (!Objects.equals(this.nametagEntity, hypixelMobSpawnEvent.nametagEntity)) {
                return false;
             } else if (!Objects.equals(this.spawnPosition, hypixelMobSpawnEvent.spawnPosition)) {
                return false;
             } else if (!Objects.equals(this.mobName, hypixelMobSpawnEvent.mobName)) {
                return false;
             } else if (this.level != hypixelMobSpawnEvent.level) {
                return false;
             } else {
                return !(Double.compare(this.maxHealth, hypixelMobSpawnEvent.maxHealth) != 0) && (Objects.equals(this.mobTypes, hypixelMobSpawnEvent.mobTypes));
             }
          }
       }

       @Override
       public String toString() {
          List mobTypes2 = this.mobTypes;
          double maxHealth2 = this.maxHealth;
          int level2 = this.level;
          String mobName2 = this.mobName;
          Vec3 spawnPosition2 = this.spawnPosition;
          ArmorStand nametagEntity2 = this.nametagEntity;
          LivingEntity entity2 = this.entity;
          return "HypixelMobSpawnEvent(entity="
             + entity2
             + ", nametagEntity="
             + nametagEntity2
             + ", spawnPosition="
             + spawnPosition2
             + ", mobName="
             + mobName2
             + ", level="
             + level2
             + ", maxHealth="
             + maxHealth2
             + ", mobTypes="
             + mobTypes2
             + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.entity.hashCode();
          idx = idx * 31 + (this.nametagEntity == null ? 0 : this.nametagEntity.hashCode());
          idx = idx * 31 + this.spawnPosition.hashCode();
          idx = idx * 31 + this.mobName.hashCode();
          idx = idx * 31 + Integer.hashCode(this.level);
          idx = idx * 31 + Double.hashCode(this.maxHealth);
          return idx * 31 + this.mobTypes.hashCode();
       }

       public final double getMaxHealth() {
          return this.maxHealth;
       }

       public final List getMobTypes() {
          return this.mobTypes;
       }

       public final int getLevel() {
          return this.level;
       }
    }

    public static abstract class MineshaftEnteredEvent extends ClientEvent implements DispatchableEvent {
       @JvmField
       public static final int count = ClientEvent.COUNT;

       public static final class Entry extends MineshaftEnteredEvent {
          @JvmField
          public static final int count = ClientEvent.COUNT;
       }
    }

    public static abstract class PickaxeAbilityEvent extends ClientEvent {
       public final PickaxeAbilityManager.Mode countHolder;
       public static final int COUNT = ClientEvent.COUNT;

       public final PickaxeAbilityManager.Mode getMiningAbilityKind() {
          return this.countHolder;
       }

       public PickaxeAbilityEvent(PickaxeAbilityManager.Mode countHolder2) {
          this.countHolder = countHolder2;
       }

       public static final class CountHolder extends PickaxeAbilityEvent {
          public static final int COUNT = ClientEvent.COUNT;

          public CountHolder(PickaxeAbilityManager.Mode mode) {
             super(mode);
          }
       }

       public static final class CountHolderPrimary extends PickaxeAbilityEvent {
          public static final int COUNT = ClientEvent.COUNT;

          public CountHolderPrimary(PickaxeAbilityManager.Mode mode) {
             super(mode);
          }
       }

       public static final class CountHolderSecondary extends PickaxeAbilityEvent {
          @JvmField
          public static final int COUNT = ClientEvent.COUNT;

          public CountHolderSecondary(PickaxeAbilityManager.Mode mode) {
             super(mode);
          }
       }

       public static final class CountHolderFallback extends PickaxeAbilityEvent {
          @JvmField
          public static final int COUNT = ClientEvent.COUNT;

          public CountHolderFallback(PickaxeAbilityManager.Mode mode) {
             super(mode);
          }
       }
    }

    public static final class PurseUpdateEvent extends ClientEvent implements DispatchableEvent {
       public final double newPurse;
       public final double oldPurse;
       public static final int count = ClientEvent.COUNT;

       public final double getOldPurse() {
          return this.oldPurse;
       }

       public PurseUpdateEvent(double newPurse2, double oldPurse2) {
          this.newPurse = newPurse2;
          this.oldPurse = oldPurse2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof PurseUpdateEvent)) {
             return false;
          } else {
             PurseUpdateEvent purseUpdateEvent = (PurseUpdateEvent)other;
             return !(Double.compare(this.newPurse, purseUpdateEvent.newPurse) != 0) && (Double.compare(this.oldPurse, purseUpdateEvent.oldPurse) == 0);
          }
       }

       @Override
       public String toString() {
          double oldPurse2 = this.oldPurse;
          double newPurse2 = this.newPurse;
          return "PurseUpdateEvent(newPurse=" + newPurse2 + ", oldPurse=" + oldPurse2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = Double.hashCode(this.newPurse);
          return idx * 31 + Double.hashCode(this.oldPurse);
       }

       public final double getNewPurse() {
          return this.newPurse;
       }
    }
}
