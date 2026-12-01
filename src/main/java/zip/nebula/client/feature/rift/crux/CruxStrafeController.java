package zip.nebula.client.feature.rift.crux;

import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.random.Random;
import kotlin.ranges.ClosedFloatingPointRange;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class CruxStrafeController {
   public final KeyMovementController strafeTimer = new KeyMovementController();
   public int counter = Random.Default.nextBoolean() ? 1 : -1;
   public int activeCounter;
   public boolean active;

   public static void handleCruxStrafeController(CruxStrafeController cruxStrafeController, float floatVal, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = true;
      }

      cruxStrafeController.handleCruxStrafe(floatVal, flag);
   }

   public final boolean isPosition(Vec3 vec, ClosedFloatingPointRange closedFloatingPointRange, float floatVal, float floatVal2) {
      Object player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = ((LocalPlayer) player);
         float yaw = Rotation.COMPANION.resolveRotationSecondary(player2.position(), vec).getYaw();
         double horizDist = WorldUtils.horizontalDistance(player2.position(), vec);
         float amount = Rotation.COMPANION.resolveFactorAlt(floatVal - yaw);
         boolean flag = Math.abs(amount) <= floatVal2;
         if (flag && closedFloatingPointRange.contains(horizDist)) {
            this.updateCruxStrafe();
            return true;
         } else {
            float amount2 = flag && horizDist < ((Number)closedFloatingPointRange.getStart()).doubleValue()
               ? yaw
               : (
                  flag
                     ? yaw + 180.0F
                     : yaw
                        + (horizDist < ((Number)closedFloatingPointRange.getStart()).doubleValue() ? 45.0F : (horizDist > ((Number)closedFloatingPointRange.getEndInclusive()).doubleValue() ? 135.0F : 90.0F))
                           * (amount > 0.0F ? 1.0F : -1.0F)
               );
            Float[] floatVals = new Float[]{amount2, yaw + 180.0F, yaw};
            Iterable iterable = CollectionsKt.listOf(floatVals);
            Iterator it = iterable.iterator();

            player = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  float amount3 = ((Number)obj).floatValue();
                  if (!JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, amount3, 0.0, false, 0, 0.0, 0, null, 126, null)) {
                     continue;
                  }

                  player = obj;
                  break;
               }

            Object amount4 = (player);
            if (amount4 == null) {
               this.updateCruxStrafe();
               return false;
            } else {
               this.handleCruxStrafe(((Float) amount4), horizDist > ((Number)closedFloatingPointRange.getEndInclusive()).doubleValue() + 2.0);
               return false;
            }
         }
      }
   }

   public final boolean isPosition(Vec3 vec, double doubleVal) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         double horizDist = WorldUtils.horizontalDistance(player2.position(), vec);
         if (horizDist <= doubleVal) {
            this.updateCruxStrafe();
            return true;
         } else {
            this.handleCruxStrafe(Rotation.COMPANION.resolveRotationSecondary(vec, player2.position()).getYaw(), horizDist > 2.0);
            return false;
         }
      }
   }

   private void handleCruxStrafe(float floatVal, boolean flag) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         KeyMovementController.moveAlongYawDefault(this.strafeTimer, floatVal, player2.getYRot(), player2.horizontalCollision, false, flag, 8, null);
         this.active = true;
      }
   }

   public final void handlePosition(Vec3 vec, ClosedFloatingPointRange closedFloatingPointRange) {
      Object player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = ((LocalPlayer) player);
         this.activeCounter += -1;
         if (this.activeCounter <= 0) {
            this.counter = -this.counter;
            this.activeCounter = Random.Default.nextInt(12, 31);
         }

         float yaw = Rotation.COMPANION.resolveRotationSecondary(player2.position(), vec).getYaw();
         double horizDist = WorldUtils.horizontalDistance(player2.position(), vec);
         float amount = horizDist < ((Number)closedFloatingPointRange.getStart()).doubleValue() ? 45.0F : (horizDist > ((Number)closedFloatingPointRange.getEndInclusive()).doubleValue() ? 135.0F : 90.0F);
         Float[] floatVals = new Float[]{yaw + amount * (float)this.counter, yaw - amount * (float)this.counter, yaw, yaw + 180.0F};
         List list = CollectionsKt.listOf(floatVals);
         Iterable iterable = list;
         Iterator it = iterable.iterator();

         player = null;
         while (it.hasNext()) {
               Object obj = it.next();
               float amount2 = ((Number)obj).floatValue();
               if (!JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, amount2, 0.0, false, 0, 0.0, 0, null, 126, null)) {
                  continue;
               }

               player = obj;
               break;
            }

         Object amount3 = (player);
         if (amount3 == null) {
            this.updateCruxStrafe();
         } else {
            if (!Intrinsics.areEqual(((Float) amount3), ((Number)CollectionsKt.first(list)).floatValue())) {
               this.counter = -this.counter;
               this.activeCounter = Random.Default.nextInt(12, 31);
            }

            handleCruxStrafeController(this, ((Float) amount3), false, 2, null);
         }
      }
   }

   public final boolean isPositionNow(Vec3 vec, double doubleVal) {
      Object player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = ((LocalPlayer) player);
         if (WorldUtils.horizontalDistance(player2.position(), vec) >= doubleVal) {
            this.updateCruxStrafe();
            return true;
         } else {
            float yaw = Rotation.COMPANION.resolveRotationSecondary(player2.position(), vec).getYaw();
            Float[] floatVals = new Float[]{yaw, yaw + 45.0F, yaw - 45.0F, yaw + 90.0F, yaw - 90.0F};
            Iterable iterable = CollectionsKt.listOf(floatVals);
            Iterator it = iterable.iterator();

            player = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  float amount = ((Number)obj).floatValue();
                  if (!JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, amount, 0.0, false, 0, 0.0, 0, null, 126, null)) {
                     continue;
                  }

                  player = obj;
                  break;
               }

            float amount2 = (java.lang.Float)(player) != null ? (java.lang.Float)(player) : yaw;
            handleCruxStrafeController(this, amount2, false, 2, null);
            return false;
         }
      }
   }

   public static boolean canCruxStrafeController(CruxStrafeController cruxStrafeController, Vec3 vec, ClosedFloatingPointRange closedFloatingPointRange, float floatVal, float floatVal2, int idx, Object obj) {
      if ((idx & 8) != 0) {
         floatVal2 = 25.0F;
      }

      return cruxStrafeController.isPosition(vec, closedFloatingPointRange, floatVal, floatVal2);
   }

   public final void updateCruxStrafe() {
      if (this.active) {
         KeyMovementController.releaseMovementKeysDefault(this.strafeTimer, false, 1, null);
         this.active = false;
      }
   }

}
