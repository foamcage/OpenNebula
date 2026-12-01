package zip.nebula.client.feature.combat.weapons;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import net.minecraft.world.entity.LivingEntity;
public final class EntityCombatTarget extends CombatTarget {
   public final LivingEntity entity;

   public EntityCombatTarget(LivingEntity entity2) {
      this.entity = entity2;
   }

   @Override
   public LivingEntity getTargetEntity() {
      return this.entity;
   }

   @Override
   public String toString() {
      return "EntityCombatTarget(entity=" + this.entity + ")";
   }

   @Override
   public int hashCode() {
      return this.entity.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EntityCombatTarget)) {
         return false;
      } else {
         EntityCombatTarget entityCombatTarget = (EntityCombatTarget)other;
         return Objects.equals(this.entity, entityCombatTarget.entity);
      }
   }
}
