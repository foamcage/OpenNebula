package zip.nebula.client.feature.fishing.mechanics;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.fishing.tasks.FishingEntityHelper;
public final class FishingCastSimulator {
   public static final FishingCastSimulator INSTANCE = new FishingCastSimulator();

   public final Rotation findRotationToPond(BlockPos pos) {
      if (RotationController.INSTANCE.isRunning()) {
         return null;
      } else {
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            return null;
         } else {
            ClientLevel level2 = level;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
               return null;
            } else {
               LocalPlayer player2 = player;
               double height = (double)level2.getFluidState(pos).getHeight(level2, pos);
               double value = height > 0.0 ? height : 1.0;
               Vec3 vec = new Vec3(
                  (double)pos.getX() + Random.Default.nextDouble(0.3, 0.7),
                  (double)pos.getY() + value,
                  (double)pos.getZ() + Random.Default.nextDouble(0.3, 0.7)
               );

               for (Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null);
                  rotation.getPitch() < 90.0F && rotation.getPitch() > -90.0F;
                  rotation = new Rotation(rotation.getYaw(), rotation.getPitch() - (float)2)
               ) {
                  BobberTrajectorySimulator bobberTrajectorySimulator = new BobberTrajectorySimulator(level2, player2, rotation.getYaw(), rotation.getPitch());

                  for (int i = 0; i < 31; i++) {
                     bobberTrajectorySimulator.updateTrajectorySimulatorSafe();
                     if (this.intersectsAnyFluid(bobberTrajectorySimulator.getRegionBounds()) && i > 5) {
                        return rotation;
                     }

                     if ((bobberTrajectorySimulator.isCachedActive() || bobberTrajectorySimulator.isCurrentActive()) && i > 5) {
                        break;
                     }
                  }
               }

               FishingMacroFeature.INSTANCE.setText("[SIMULATION] Failed to find rotation to pond");
               return null;
            }
         }
      }
   }

   public final Rotation findRotationToHotspot(Vec3 vec, float floatVal) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return null;
      } else {
         ClientLevel level2 = level;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return null;
         } else {
            LocalPlayer player2 = player;
            Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null);
            float amount = rotation.getPitch() - 10.0F;

            Pair pair;
            for (pair = null; amount < 90.0F; amount += 0.5F) {
               Rotation rotation2 = new Rotation(rotation.getYaw(), amount);
               BobberTrajectorySimulator bobberTrajectorySimulator = new BobberTrajectorySimulator(level2, player2, rotation2.getYaw(), rotation2.getPitch());

               for (int i = 0; i < 51; i++) {
                  bobberTrajectorySimulator.updateTrajectorySimulatorSafe();
                  if (i > 5) {
                     if (Math.abs(bobberTrajectorySimulator.getNextThreshold()) < 0.05
                        && Math.abs(bobberTrajectorySimulator.getPendingThreshold()) < 0.1
                        && Math.abs(bobberTrajectorySimulator.getTargetThreshold()) < 0.05
                        && this.intersectsAnyFluid(bobberTrajectorySimulator.getRegionBounds())) {
                        Vec3 vec2 = new Vec3(bobberTrajectorySimulator.getThreshold(), bobberTrajectorySimulator.getCurrentThreshold(), bobberTrajectorySimulator.getSecondaryThreshold());
                        double horizDist = WorldUtils.horizontalDistance(vec2, vec);
                        if (horizDist < (double)floatVal - 0.4
                           && horizDist < (pair != null ? ((Number)pair.getSecond()).doubleValue() : Double.MAX_VALUE)
                           && Math.abs(vec2.y - vec.y) < 5.0
                           && !RaycastUtil.INSTANCE
                              .isMiss(
                                 RaycastUtil.raycastBlockByRotationDefault(
                                    RaycastUtil.INSTANCE, vec2, new Rotation(0.0F, 90.0F), 5.0, false, true, false, false, null, 232, null
                                 )
                              )) {
                           pair = TuplesKt.to(rotation2, horizDist);
                        }
                        break;
                     }

                     if (bobberTrajectorySimulator.isCachedActive() || bobberTrajectorySimulator.isCurrentActive()) {
                        break;
                     }
                  }
               }
            }

            if (pair != null) {
               return (Rotation)pair.getFirst();
            } else {
               FishingMacroFeature.INSTANCE.setText("[SIMULATION] Failed to find rotation to hotspot");
               return null;
            }
         }
      }
   }

   public final Rotation findRotationToEntity(Vec3 vec, LivingEntity livingEntity) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return null;
      } else {
         ClientLevel level2 = level;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return null;
         } else {
            LocalPlayer player2 = player;
            Vec3 vec2 = vec;
            if (vec == null) {
               vec2 = livingEntity.getEyePosition();
            }

            Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec2, null, 2, null);
            AABB boundingBox = livingEntity.getBoundingBox();
            vec2 = vec;
            if (vec == null) {
               vec2 = livingEntity.getEyePosition();
            }

            AABB bounds = boundingBox.move(vec2.subtract(livingEntity.getEyePosition())).inflate(0.3);
            IntRange[] intRanges = new IntRange[]{new IntRange(-20, 20), new IntRange(-60, 60), new IntRange(-90, 90)};

            for (IntRange intRange : CollectionsKt.listOf(intRanges)) {
               int first = intRange.getFirst();
               int last = intRange.getLast();
               for (; first <= last; first++) {
                     if (!Objects.equals(intRange, new IntRange(-60, 60)) && !Objects.equals(intRange, new IntRange(-90, 90))
                        || (!(-20 <= first) || (first >= 21))) {
                        Rotation rotation2 = new Rotation(rotation.getYaw(), (float)first);
                        if (RaycastUtil.INSTANCE
                              .raycastEntityByRotation(player2.getEyePosition(), rotation2, player2.entityInteractionRange(), ((java.util.function.Predicate) entity -> FishingCastSimulator.isGoldenFishEntityPredicate((Entity) entity)))
                           == null) {
                           BobberTrajectorySimulator bobberTrajectorySimulator = new BobberTrajectorySimulator(level2, player2, rotation2.getYaw(), rotation2.getPitch());

                           for (int i = 0; i < 31; i++) {
                              bobberTrajectorySimulator.updateTrajectorySimulatorSafe();
                              if (this.intersectsAnyFluid(bobberTrajectorySimulator.getRegionBounds()) && bounds.intersects(bobberTrajectorySimulator.getRegionBounds()) && i > 5) {
                                 return rotation2;
                              }

                              if (bobberTrajectorySimulator.getActiveEntity() != null && Objects.equals(bobberTrajectorySimulator.getActiveEntity(), livingEntity) && i > 5) {
                                 return rotation2;
                              }

                              if ((bobberTrajectorySimulator.isCachedActive() || bobberTrajectorySimulator.isCurrentActive()) && i > 5) {
                                 break;
                              }
                           }
                        }
                     }

               }
            }

            return null;
         }
      }
   }

   public final boolean isCastBlockedBeforeFluid(Rotation rotation) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return true;
      } else {
         ClientLevel level2 = level;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return true;
         } else {
            LocalPlayer player2 = player;
            BobberTrajectorySimulator bobberTrajectorySimulator = new BobberTrajectorySimulator(level2, player2, rotation.getYaw(), rotation.getPitch());

            for (int i = 0; i < 31; i++) {
               bobberTrajectorySimulator.updateTrajectorySimulatorSafe();
               if (this.intersectsAnyFluid(bobberTrajectorySimulator.getRegionBounds()) && i > 5) {
                  return false;
               }

               if ((bobberTrajectorySimulator.isCachedActive() || bobberTrajectorySimulator.isCurrentActive()) && i > 5) {
                  return true;
               }
            }

            return true;
         }
      }
   }

   public final boolean intersectsAnyFluid(AABB bounds) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return false;
      } else {
         ClientLevel level2 = level;
         MutableBlockPos mutableBlockPos = new MutableBlockPos();
         int idx = Mth.floor(bounds.minX);

         for (int i = Mth.ceil(bounds.maxX); idx < i; idx++) {
            int index = Mth.floor(bounds.minY);

            for (int j = Mth.ceil(bounds.maxY); index < j; index++) {
               int index2 = Mth.floor(bounds.minZ);

               for (int k = Mth.ceil(bounds.maxZ); index2 < k; index2++) {
                  if (!level2.getFluidState(mutableBlockPos.set(idx, index, index2)).isEmpty()) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public static final boolean isGoldenFishEntityPredicate(Entity entity) {
      return entity instanceof ArmorStand && FishingEntityHelper.INSTANCE.isGoldenFishStand((ArmorStand)entity);
   }
}
