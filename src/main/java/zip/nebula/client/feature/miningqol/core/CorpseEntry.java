package zip.nebula.client.feature.miningqol.core;

import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;

public final class CorpseEntry {
   public final FrozenCorpseTier corpseType;
   public final Vec3 position;
   public ArmorStand armorStand;
   public final ShaftPoint gridCell;
   public boolean looted;
   public boolean keyRefused;

   public final void setArmorStand(ArmorStand armorStand2) {
      this.armorStand = armorStand2;
   }

   public final ArmorStand getArmorStand() {
      return this.armorStand;
   }

   public final FrozenCorpseTier getCorpseType() {
      return this.corpseType;
   }

   public final boolean isLooted() {
      return this.looted;
   }

   public final boolean isKeyRefused() {
      return this.keyRefused;
   }

   public final Vec3 getPosition() {
      return this.position;
   }

   public final void setKeyRefused(boolean keyRefused2) {
      this.keyRefused = keyRefused2;
   }

   public CorpseEntry(FrozenCorpseTier corpseType2, Vec3 position2, ArmorStand armorStand2) {
      this.corpseType = corpseType2;
      this.position = position2;
      this.armorStand = armorStand2;
      this.gridCell = MineshaftVectorUtil.toPointDto(this.position);
   }

   public final ShaftPoint getGridCell() {
      return this.gridCell;
   }

   public final void setLooted(boolean looted2) {
      this.looted = looted2;
   }
}
