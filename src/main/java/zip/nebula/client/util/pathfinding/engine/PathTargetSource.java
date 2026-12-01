package zip.nebula.client.util.pathfinding.engine;
import java.util.Objects;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.feature.qol.misc.BehaviorTreeZoneActions;
import zip.nebula.client.skyblock.npc.SkyblockNpcTarget;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
public interface PathTargetSource {
   SpatialTarget resolveNavigationTarget();

   public static final class FromPathTarget implements PathTargetSource {
      public final SpatialTarget target;

      public FromPathTarget(SpatialTarget target2) {
         this.target = target2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathTargetSource.FromPathTarget)) {
            return false;
         } else {
            PathTargetSource.FromPathTarget fromPathTarget = (PathTargetSource.FromPathTarget)other;
            return Objects.equals(this.target, fromPathTarget.target);
         }
      }

      @Override
      public String toString() {
         return "FromPathTarget(target=" + this.target + ")";
      }

      @Override
      public int hashCode() {
         return this.target.hashCode();
      }

      @Override
      public SpatialTarget resolveNavigationTarget() {
         return this.target;
      }
   }

   public static final class FromNpcTarget implements PathTargetSource {
      public final SkyblockNpcTarget target;
      public final double searchRadius;

      public FromNpcTarget(SkyblockNpcTarget target2, double searchRadius2) {
         this.target = target2;
         this.searchRadius = searchRadius2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathTargetSource.FromNpcTarget)) {
            return false;
         } else {
            PathTargetSource.FromNpcTarget fromNpcTarget = (PathTargetSource.FromNpcTarget)other;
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

      @Override
      public SpatialTarget resolveNavigationTarget() {
         LivingEntity livingEntity = this.target.findNearbyNpcEntity(this.searchRadius);
         SpatialTarget spatialTarget;
         if (livingEntity != null) {
            spatialTarget = new EntityFollowGoal(livingEntity);
         } else {
            spatialTarget = SpatialTargetFactory.fromBlockPos(this.target.getNpcPos());
         }

         return spatialTarget;
      }
   }
}
