package zip.nebula.client.feature.mining.block;

import java.util.List;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class MiningBlockScorer {
   public static final Function2 createPriorityBonusScorer(Function0 action, boolean flag) {
      return ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningBlockScorer.scorePriorityBonus(action, flag, (BlockPos) pos, (BlockState) blockState));
   }

   public static final Function2 createPrimaryCostScorer(double doubleVal, double doubleVal2, Function0 action, boolean flag) {
      return ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningBlockScorer.scorePrimaryCost(action, flag, doubleVal, doubleVal2, (BlockPos) pos, (BlockState) blockState));
   }

   public static Function2 createPrimaryCostScorerDefault(double doubleVal, double doubleVal2, Function0 action, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = 10.0;
      }

      if ((idx & 2) != 0) {
         doubleVal2 = 1.0;
      }

      if ((idx & 4) != 0) {
         action = null;
      }

      if ((idx & 8) != 0) {
         flag = false;
      }

      return createPrimaryCostScorer(doubleVal, doubleVal2, action, flag);
   }

   public static final Function3 createTransitionCostScorer(double doubleVal, double doubleVal2, Function0 action, boolean flag) {
      return ((kotlin.jvm.functions.Function3) (pos, pos2, blockState) -> MiningBlockScorer.scoreTransitionCost(action, flag, doubleVal, doubleVal2, (BlockPos) pos, (BlockPos) pos2, (BlockState) blockState));
   }

   public static Function3 createTransitionCostScorerDefault(double doubleVal, double doubleVal2, Function0 action, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = 10.0;
      }

      if ((idx & 2) != 0) {
         doubleVal2 = 1.0;
      }

      if ((idx & 4) != 0) {
         action = null;
      }

      if ((idx & 8) != 0) {
         flag = false;
      }

      return createTransitionCostScorer(doubleVal, doubleVal2, action, flag);
   }

   public static final boolean isBlockReachableCached(BlockPos pos2, Double doubleVal, com.github.benmanes.caffeine.cache.Cache cache) {
      Vec3 vec = WorldUtils.centerOf(pos2);
      return Rotation.Companion.applyWithDefaults(
               Rotation.COMPANION, pos2, 4.5, null, false, false, false, false, false, false, false, null, 2044, null
            )
            != null
         ? true
         : (Boolean)cache.get(pos2.immutable(), ((java.util.function.Function) arg -> MiningBlockScorer.invokeCacheLoader(((kotlin.jvm.functions.Function1) pos -> MiningBlockScorer.simulateWalkReachable(vec, pos2, doubleVal, (BlockPos) pos)), arg)));
   }

   public static final double scorePriorityBonus(
      Function0 action, boolean flag, BlockPos pos, BlockState blockState
   ) {
      int idx;
      label22: {
         if (action != null) {
            List list = (List)action.invoke();
            if (list != null) {
               idx = list.indexOf(pos);
               break label22;
            }
         }

         idx = -1;
      }

      int index = idx;
      double value;
      if (index < 0) {
         value = 0.0;
      } else {
         double value2 = 1000.0 - (double)index * 50.0;
         value = flag ? value2 : -value2;
      }

      return value;
   }

   public static final double scorePrimaryCost(
      Function0 action, boolean flag, double doubleVal, double doubleVal2, BlockPos pos, BlockState blockState
   ) {
      Vec3 vec = WorldUtils.centerOf(pos);
      return ((Number)createPriorityBonusScorer(action, flag).invoke(pos, blockState)).doubleValue()
         + MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) * doubleVal
         + (double)Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null)
               .computeDistance(Rotation.COMPANION.getRotationSecondary())
            * doubleVal2;
   }

   public static final double scoreTransitionCost(
      Function0 action,
      boolean flag,
      double doubleVal,
      double doubleVal2,
      BlockPos pos,
      BlockPos pos2,
      BlockState blockState
   ) {
      Vec3 vec = WorldUtils.centerOf(pos2);
      return ((Number)createPriorityBonusScorer(action, flag).invoke(pos2, blockState)).doubleValue()
         + MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) * doubleVal
         + (double)Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null)
               .computeDistance(
                  Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null)
               )
            * doubleVal2;
   }

   public static final Boolean simulateWalkReachable(Vec3 vec, BlockPos pos, Double doubleVal, BlockPos pos2) {
      double eyeHeight = (double)MinecraftAccessor.getPlayer().getEyeHeight();
      PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.setFactor(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null).getYaw());
      playerPhysicsSimulator.setInternalEnabled(true);
      playerPhysicsSimulator.setDirectEnabled(true);
      playerPhysicsSimulator.setExtendedEnabled(false);
      float amount = 0.3F;
      byte sizeDp = 20;

      for (int i = 0; i < sizeDp; i++) {
         playerPhysicsSimulator.setSecondaryFactor(amount);
         playerPhysicsSimulator.setAlternateFactor(0.0F);
         playerPhysicsSimulator.processTargetExtended();
         if (playerPhysicsSimulator.getPosition().distanceTo(playerPhysicsSimulator.getPrimaryPosition()) <= 0.01) {
            return false;
         }

         Vec3 vec2 = playerPhysicsSimulator.getPosition().add(0.0, eyeHeight, 0.0);
         if (vec2.distanceTo(vec) <= 4.5
            && Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION, pos, 4.5, vec2, false, false, false, false, false, false, false, null, 2040, null
               )
               != null) {
            return true;
         }

         if (doubleVal != null
            && Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION, pos, doubleVal + 0.1, vec2, false, false, false, false, false, false, false, null, 2040, null
               )
               == null) {
            return false;
         }
      }

      return false;
   }

   public static final Boolean invokeCacheLoader(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }
}
