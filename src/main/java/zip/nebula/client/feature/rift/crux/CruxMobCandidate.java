package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import net.minecraft.world.entity.LivingEntity;

public final class CruxMobCandidate {
   public final LivingEntity entity;
   public final LivingEntity nametagStand;
   public final RiftCruxMobType cruxType;

   public CruxMobCandidate(LivingEntity entity2, LivingEntity nametagStand2, RiftCruxMobType cruxType2) {
      this.entity = entity2;
      this.nametagStand = nametagStand2;
      this.cruxType = cruxType2;
   }

   public final LivingEntity getEntity() {
      return this.entity;
   }

   public final LivingEntity getNametagStand() {
      return this.nametagStand;
   }

   public final RiftCruxMobType getCruxType() {
      return this.cruxType;
   }
}
