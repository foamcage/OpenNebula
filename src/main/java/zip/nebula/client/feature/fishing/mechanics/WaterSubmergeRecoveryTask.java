package zip.nebula.client.feature.fishing.mechanics;

import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
public final class WaterSubmergeRecoveryTask extends SubTaskBase {
   public static final WaterSubmergeRecoveryTask INSTANCE = new WaterSubmergeRecoveryTask();
   public static WaterSubmergeRecoveryTask.RecoveryState recoveryState = WaterSubmergeRecoveryTask.RecoveryState.IDLE;

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      }

      this.setRunning(false);
      recoveryState = WaterSubmergeRecoveryTask.RecoveryState.IDLE;
      super.stopTask();
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleResultNow((Unit)obj, (Unit)obj2);
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (MacroLifecycleManager.INSTANCE.hasState()
         && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
         && !FishingMacroFeature.INSTANCE.isPaused()
         && FishingMacroFeature.INSTANCE.getSwimUpForAir()
         && !FishingMacroFeature.INSTANCE.shouldFishingMacroSafe()
         && FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.RETURNING_TO_SOUTH_REACHES_SPOT) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            this.stopIfRunning();
         } else {
            LocalPlayer player2 = player;
            switch (recoveryState) {
               case IDLE:
                  if (player2.getAirSupply() <= 30 && this.isSubmergeRecovery()) {
                     this.handleResult(Unit.INSTANCE, Unit.INSTANCE);
                  }
                  break;
               case SWIMMING_UP:
                  if (!player2.isEyeInFluid(FluidTags.WATER)) {
                     recoveryState = WaterSubmergeRecoveryTask.RecoveryState.REFILLING_AIR;
                  } else if (!this.isSubmergeRecovery()) {
                     this.stopTask();
                     return;
                  }

                  MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, true, false, false, 111, null);
                  break;
               case REFILLING_AIR:
                  if (player2.getAirSupply() < player2.getMaxAirSupply()) {
                     MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, true, false, false, 111, null);
                     return;
                  }

                  FishingMacroFeature.INSTANCE
                     .executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 250L);
                  this.stopTask();
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      } else {
         this.stopIfRunning();
      }
   }

   private boolean isSubmergeRecovery() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         return player2.isEyeInFluid(FluidTags.WATER) && this.isBlockPos(BlockPos.containing(player2.getEyePosition()));
      }
   }

   public void handleResult(Unit unit, Unit unit2) {
      if (!this.isRunning()) {
         this.handleResultNow(unit, unit2);
      }
   }

   public void handleResultNow(Unit unit, Unit unit2) {
      if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
         FireVeilController.INSTANCE.stopTask();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         EtherwarpExecutorTask.INSTANCE.stopIfRunning();
         this.setRunning(true);
         recoveryState = WaterSubmergeRecoveryTask.RecoveryState.SWIMMING_UP;
         MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, true, false, false, 111, null);
      }
   }

   public final boolean isBlockPos(BlockPos pos) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return false;
      } else {
         ClientLevel level2 = level;
         MutableBlockPos mutableBlockPos = pos.mutable();

         while (mutableBlockPos.getY() < level2.getMaxY()) {
            mutableBlockPos.move(Direction.UP);
            BlockState blockState = level2.getBlockState(mutableBlockPos);
            if (!blockState.getFluidState().is(FluidTags.WATER)) {
               return blockState.getFluidState().isEmpty() && blockState.getCollisionShape(level2, mutableBlockPos).isEmpty();
            }

            if (!blockState.getCollisionShape(level2, mutableBlockPos).isEmpty()) {
               return false;
            }
         }

         return false;
      }
   }

   public static enum RecoveryState {
      IDLE,
      SWIMMING_UP,
      REFILLING_AIR;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   
}
