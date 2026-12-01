package zip.nebula.client.feature.combat.weapons;
import java.util.Objects;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.skyblock.npc.SkyblockNpcTarget;
public interface CombatTargetProvider {
   default CombatTarget getCombatTarget() {
      LivingEntity targetEntity = this.getTargetEntity();
      EntityCombatTarget entityCombatTarget;
      if (targetEntity != null) {
         LivingEntity livingEntity = targetEntity;
         entityCombatTarget = new EntityCombatTarget(livingEntity);
      } else {
         entityCombatTarget = null;
      }

      return entityCombatTarget;
   }

   LivingEntity getTargetEntity();

   public static final class FromNpcTarget implements CombatTargetProvider {
      public final SkyblockNpcTarget target;
      public final double searchRadius;


      @Override
      public LivingEntity getTargetEntity() {
         return this.target.findNearbyNpcEntity(this.searchRadius);
      }

      public FromNpcTarget(SkyblockNpcTarget target2, double searchRadius2) {
         this.target = target2;
         this.searchRadius = searchRadius2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CombatTargetProvider.FromNpcTarget)) {
            return false;
         } else {
            CombatTargetProvider.FromNpcTarget fromNpcTarget = (CombatTargetProvider.FromNpcTarget)other;
            return (Objects.equals(this.target, fromNpcTarget.target)) && (Double.compare(this.searchRadius, fromNpcTarget.searchRadius) == 0);
         }
      }

      @Override
      public String toString() {
         double searchRadius2 = this.searchRadius;
         SkyblockNpcTarget target2 = this.target;
         return "FromNpcTarget(target=" + target2 + ", searchRadius=" + searchRadius2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.target.hashCode();
         return idx * 31 + Double.hashCode(this.searchRadius);
      }
   }
}
