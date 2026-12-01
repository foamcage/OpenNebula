package zip.nebula.client.feature.mining.mineshaft.combat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.rotation.human.AimPointSampler;

public final class MineshaftEntityPredicates {
   public static final boolean canHandleEntity(Entity entity) {
      if (!(entity instanceof LivingEntity)) {
         return false;
      } else {
         LivingEntity livingEntity = (entity instanceof LivingEntity ? (LivingEntity)entity : null);
         MineshaftEntityMatcher mineshaftEntityMatcher = MineshaftCorpseDetector.INSTANCE.resolveContextForCount(livingEntity.getId());
         if (mineshaftEntityMatcher == null) {
            return false;
         } else {
            MineshaftEntityMatcher mineshaftEntityMatcher2 = mineshaftEntityMatcher;
            return !mineshaftEntityMatcher2.isSecondaryEnabled() && MineshaftMobThreatEvaluator.INSTANCE.isDefendableMobType(mineshaftEntityMatcher2.getBowman()) && !livingEntity.isRemoved() && livingEntity.getHealth() > 0.0F;
         }
      }
   }

   public static final boolean canHandleEntitySecondary(Entity entity) {
      if (!(entity instanceof LivingEntity)) {
         return false;
      } else {
         LivingEntity livingEntity = (entity instanceof LivingEntity ? (LivingEntity)entity : null);
         MineshaftEntityMatcher mineshaftEntityMatcher = MineshaftCorpseDetector.INSTANCE.resolveContextForCount(livingEntity.getId());
         if (mineshaftEntityMatcher == null) {
            return false;
         } else {
            MineshaftEntityMatcher mineshaftEntityMatcher2 = mineshaftEntityMatcher;
            return !mineshaftEntityMatcher2.isSecondaryEnabled() && mineshaftEntityMatcher2.isAuxEnabled() && mineshaftEntityMatcher2.getBowman() == MineshaftMobType.LITTLEFOOT && !livingEntity.isRemoved() && livingEntity.getHealth() > 0.0F;
         }
      }
   }

   public static final boolean canHandleEntity(Entity entity, Vec3 vec) {
      if (entity != null) {
         AABB boundingBox = entity.getBoundingBox();
         if (boundingBox != null) {
            AABB bounds = boundingBox;
            return AimPointSampler.findBestVisiblePointDefault(bounds, vec, 3.0, bounds.getCenter().subtract(vec).normalize(), entity, null, 32, null) != null;
         }
      }

      return false;
   }
}
