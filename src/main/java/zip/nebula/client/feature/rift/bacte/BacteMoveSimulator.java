package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

import net.minecraft.core.BlockPos;
public final class BacteMoveSimulator {
   public static final BacteMoveSimulator INSTANCE = new BacteMoveSimulator();
   public static final float SCALE_FACTOR = 1.0F - (float)Math.exp((double)-0.125F);
   public static final BacteClearance bacteClearance = new BacteClearance(-1.0, BacteHazardEvaluator.HazardType.FLUID);

   public final BacteMoveSimulator.MoveRollout resolveMoveRollout(BacteMoveSimulator.SimulationSnapshot simulationSnapshot, BacteMove bacteMove, int idx, float floatVal) {
      PlayerPhysicsSimulator positionPrimary = simulationSnapshot.getSimPlayerState().getPositionPrimary();
      BacteMoveSimulator.MoveRollout moveRollout = new BacteMoveSimulator.MoveRollout(bacteMove, idx);
      float amount = positionPrimary.getFactorAlt() + floatVal;
      Iterator it = simulationSnapshot.getItems().iterator();
      int index = 0;

      while (it.hasNext()) {
         int index2 = index++;
         WalkPathExecutor.Controls controls = (WalkPathExecutor.Controls)it.next();
         Float amount2 = this.resolveSimulationSnapshot(simulationSnapshot, positionPrimary, controls, amount, index2 + 1, moveRollout);
         if (amount2 == null) {
            return moveRollout;
         }

         amount = amount2;
      }

      Vec3 position = positionPrimary.getPosition();
      WalkPathExecutor.Controls controls2 = (WalkPathExecutor.Controls)CollectionsKt.lastOrNull(simulationSnapshot.getItems());
      if (controls2 == null) {
         controls2 = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
      }

      WalkPathExecutor.Controls controls3 = controls2;

      for (int i = 0; i < idx; i++) {
         WalkPathExecutor.Controls controls4 = bacteMove.resolveComponent(i);
         if (controls4.getForward() != controls3.getForward() || controls4.getStrafe() != controls3.getStrafe()) {
            int activeCounter = moveRollout.getActiveCounter();
            moveRollout.setActiveCounter(activeCounter + 1);
         }

         controls3 = controls4;
         int index3 = simulationSnapshot.getItems().size() + i + 1;
         float amount3 = amount;
         Float amount4 = this.resolveSimulationSnapshot(simulationSnapshot, positionPrimary, controls4, amount, index3, moveRollout);
         if (amount4 == null) {
            return moveRollout;
         }

         amount = amount4;
         double activeThreshold = moveRollout.getActiveThreshold();
         float amount5 = (amount - amount3) / 15.0F;
         double value = activeThreshold;
         float amount6 = amount5 * amount5;
         moveRollout.setActiveThreshold(value + (double)amount6);
         moveRollout.setThreshold(
            moveRollout.getThreshold()
               + (positionPrimary.getDistanceSecondary() - position.x) * (positionPrimary.getDistanceSecondary() - position.x)
               + (positionPrimary.getDistanceInternal() - position.z) * (positionPrimary.getDistanceInternal() - position.z)
         );
         position = positionPrimary.getPosition();
         moveRollout.getPositionArray()[i] = positionPrimary.getPosition();
         moveRollout.getFactorArray()[i] = positionPrimary.getDistanceAlternate() + (double)positionPrimary.getFactor();
         moveRollout.getActiveFactorArray()[i] = moveRollout.getPrimaryThreshold();
         if (index3 == 10) {
            if (moveRollout.getLabel() != null) {
               return moveRollout;
            }

            moveRollout.setSimPlayerState(positionPrimary.getPositionPrimary());
         }
      }

      moveRollout.setActiveSimPlayerState(positionPrimary);
      return moveRollout;
   }

   public static BacteMoveSimulator.MoveRollout resolveMoveRollout(BacteMoveSimulator bacteMoveSimulator, BacteMoveSimulator.SimulationSnapshot simulationSnapshot, BacteMove bacteMove, int idx, float floatVal, int index, Object obj) {
      if ((index & 8) != 0) {
         floatVal = 0.0F;
      }

      return bacteMoveSimulator.resolveMoveRollout(simulationSnapshot, bacteMove, idx, floatVal);
   }

   public final boolean hasSimulationSnapshot(BacteMoveSimulator.SimulationSnapshot simulationSnapshot, BacteMoveSimulator.MoveRollout moveRollout) {
      PlayerPhysicsSimulator simPlayerState = moveRollout.getSimPlayerState();
      if (simPlayerState != null) {
         simPlayerState = simPlayerState.getPositionPrimary();
         if (simPlayerState != null) {
            PlayerPhysicsSimulator playerPhysicsSimulator = simPlayerState;

            for (int i = 11; i < 21; i++) {
               AABB boundingBox = playerPhysicsSimulator.getBoundingBox();
               new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null).applyPlayerPhysicsSimulator(playerPhysicsSimulator);
               playerPhysicsSimulator.processTargetExtended();
               if (this.formatText(simulationSnapshot, playerPhysicsSimulator) != null) {
                  return false;
               }

               if (this.resolveBacteClearance(boundingBox, playerPhysicsSimulator, simulationSnapshot.getLastTimestamp() + (long)i).getValue() < 0.0) {
                  return false;
               }
            }

            return playerPhysicsSimulator.isEnabled();
         }
      }

      return true;
   }

   public final boolean canControls(WalkPathExecutor.Controls controls) {
      return !controls.isJump() && (controls.getForward() != 0 || controls.getStrafe() != 0);
   }

   private Float resolveSimulationSnapshot(BacteMoveSimulator.SimulationSnapshot simulationSnapshot, PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathExecutor.Controls controls, float floatVal, int idx, BacteMoveSimulator.MoveRollout moveRollout) {
      AABB boundingBox = playerPhysicsSimulator.getBoundingBox();
      boolean isEnabled = playerPhysicsSimulator.isEnabled();
      WalkPathExecutor.Controls controls2 = isEnabled && this.canControls(controls) && BacteHazardEvaluator.INSTANCE.willStepOnSlimeBlock(playerPhysicsSimulator.getPosition(), playerPhysicsSimulator.getSecondaryPosition())
         ? WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, true, false, false, false, 59, null)
         : controls;
      playerPhysicsSimulator.setFactor(floatVal);
      controls2.applyPlayerPhysicsSimulator(playerPhysicsSimulator);
      playerPhysicsSimulator.processTargetExtended();
      int currentCounter = moveRollout.getCurrentCounter();
      moveRollout.setCurrentCounter(currentCounter + 1);
      String str = this.formatText(simulationSnapshot, playerPhysicsSimulator);
      if (str == null) {
         str = isEnabled && playerPhysicsSimulator.getSecondaryPosition().y > 0.5 && !controls2.isJump() ? "jump" : null;
      }

      String text = str;
      if (text != null) {
         moveRollout.setLabel(text);
         return null;
      } else {
         BacteClearance bacteClearance2 = this.resolveBacteClearance(boundingBox, playerPhysicsSimulator, simulationSnapshot.getLastTimestamp() + (long)idx);
         moveRollout.setPrimaryThreshold(bacteClearance2.getValue());
         moveRollout.setCurrentThreshold(Math.min(moveRollout.getCurrentThreshold(), bacteClearance2.getValue()));
         if (bacteClearance2.getValue() < 0.1 && idx > simulationSnapshot.getItems().size()) {
            if (moveRollout.getBacteClearance() == null) {
               moveRollout.setBacteClearance(bacteClearance2);
               moveRollout.setPrimaryCounter(idx);
            }

            if (idx <= 10) {
               int secondaryCounter = moveRollout.getSecondaryCounter();
               moveRollout.setSecondaryCounter(secondaryCounter + 1);
               moveRollout.setLabel("hazard");
            }
         }

         Vec3 targetPosition = simulationSnapshot.getTargetPosition();
         float amount;
         if (targetPosition != null) {
            Vec3 vec = targetPosition;
            amount = INSTANCE.collectPlayerPhysicsSimulator(floatVal, playerPhysicsSimulator, vec);
         } else {
            amount = floatVal;
         }

         return amount;
      }
   }

   private BacteClearance resolveBacteClearance(AABB bounds, PlayerPhysicsSimulator playerPhysicsSimulator, long longVal) {
      BacteClearance bacteClearance2 = BacteHazardEvaluator.INSTANCE.evaluateSweptClearance(bounds, playerPhysicsSimulator.getBoundingBox(), longVal);
      return playerPhysicsSimulator.isStatePrimary() ? bacteClearance2.resolveBacteClearance(bacteClearance) : bacteClearance2;
   }

   public final float collectPlayerPhysicsSimulator(float floatVal, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
      float yaw = Rotation.COMPANION.resolveRotationSecondary(vec, playerPhysicsSimulator.getPosition().add(0.0, (double)playerPhysicsSimulator.getFactor(), 0.0)).getYaw();
      return floatVal + RangesKt.coerceIn(Mth.wrapDegrees(yaw - floatVal) * SCALE_FACTOR, -30.0F, 30.0F);
   }

   private String formatText(BacteMoveSimulator.SimulationSnapshot simulationSnapshot, PlayerPhysicsSimulator playerPhysicsSimulator) {
      return Math.abs(playerPhysicsSimulator.getDistanceSecondary()) <= Double.MAX_VALUE
            && Math.abs(playerPhysicsSimulator.getDistanceAlternate()) <= Double.MAX_VALUE
            && Math.abs(playerPhysicsSimulator.getDistanceInternal()) <= Double.MAX_VALUE
         ? (
            !MinecraftAccessor.getLevel().isLoaded(BlockPos.containing(playerPhysicsSimulator.getPosition()))
               ? "unloaded"
               : (
                  playerPhysicsSimulator.isStatePrimary() && !simulationSnapshot.isActive()
                     ? "fluid"
                     : (
                        playerPhysicsSimulator.getDistanceAlternate() < (double)MinecraftAccessor.getLevel().getMinY()
                           ? "void"
                           : (simulationSnapshot.getThreshold() - playerPhysicsSimulator.getDistanceAlternate() > 2.5 ? "drop" : null)
                     )
               )
         )
         : "non-finite";
   }

   public static final class SimulationSnapshot {
      public final PlayerPhysicsSimulator simPlayerState;
      public final long lastTimestamp;
      public final List items;
      public final Vec3 targetPosition;
      public final double threshold;
      public final boolean active;

      public SimulationSnapshot(PlayerPhysicsSimulator simPlayerState2, long lastTimestamp2, List items2, Vec3 targetPosition2) {
         this.simPlayerState = simPlayerState2;
         this.lastTimestamp = lastTimestamp2;
         this.items = items2;
         this.targetPosition = targetPosition2;
         double value;
         if (this.simPlayerState.isEnabled()) {
            value = this.simPlayerState.getDistanceAlternate();
         } else {
            Vec3 positionAlt = this.simPlayerState.getPositionAlt();
            value = positionAlt != null ? positionAlt.y : this.simPlayerState.getDistanceAlternate();
         }

         this.threshold = value;
         this.active = this.simPlayerState.isStatePrimary();
      }

      public final PlayerPhysicsSimulator getSimPlayerState() {
         return this.simPlayerState;
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public final List getItems() {
         return this.items;
      }

      public final Vec3 getTargetPosition() {
         return this.targetPosition;
      }

      public final double getThreshold() {
         return this.threshold;
      }

      public final boolean isActive() {
         return this.active;
      }
   }

   public static final class MoveRollout {
      public final BacteMove bacteMove;
      public final int counter;
      public final Vec3[] positionArray;
      public final double[] factorArray;
      public final double[] activeFactorArray;
      public double threshold;
      public int activeCounter;
      public double activeThreshold;
      public int currentCounter;
      public String label;
      public BacteClearance bacteClearance;
      public int primaryCounter;
      public int secondaryCounter;
      public double currentThreshold;
      public double primaryThreshold;
      public PlayerPhysicsSimulator simPlayerState;
      public PlayerPhysicsSimulator activeSimPlayerState;

      public MoveRollout(BacteMove bacteMove2, int counter2) {
         this.bacteMove = bacteMove2;
         this.counter = counter2;
         this.positionArray = new Vec3[this.counter];
         this.factorArray = new double[this.counter];
         this.activeFactorArray = new double[this.counter];
         this.primaryCounter = -1;
         this.currentThreshold = Double.POSITIVE_INFINITY;
         this.primaryThreshold = Double.POSITIVE_INFINITY;
      }

      public final BacteMove getBacteMove() {
         return this.bacteMove;
      }

      public final Vec3[] getPositionArray() {
         return this.positionArray;
      }

      public final double[] getFactorArray() {
         return this.factorArray;
      }

      public final double[] getActiveFactorArray() {
         return this.activeFactorArray;
      }

      public final double getThreshold() {
         return this.threshold;
      }

      public final void setThreshold(double threshold2) {
         this.threshold = threshold2;
      }

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public final void setActiveCounter(int activeCounter2) {
         this.activeCounter = activeCounter2;
      }

      public final double getActiveThreshold() {
         return this.activeThreshold;
      }

      public final void setActiveThreshold(double activeThreshold2) {
         this.activeThreshold = activeThreshold2;
      }

      public final int getCurrentCounter() {
         return this.currentCounter;
      }

      public final void setCurrentCounter(int currentCounter2) {
         this.currentCounter = currentCounter2;
      }

      public final String getLabel() {
         return this.label;
      }

      public final void setLabel(String label2) {
         this.label = label2;
      }

      public final BacteClearance getBacteClearance() {
         return this.bacteClearance;
      }

      public final void setBacteClearance(BacteClearance bacteClearance2) {
         this.bacteClearance = bacteClearance2;
      }

      public final int getPrimaryCounter() {
         return this.primaryCounter;
      }

      public final void setPrimaryCounter(int primaryCounter2) {
         this.primaryCounter = primaryCounter2;
      }

      public final int getSecondaryCounter() {
         return this.secondaryCounter;
      }

      public final void setSecondaryCounter(int secondaryCounter2) {
         this.secondaryCounter = secondaryCounter2;
      }

      public final double getCurrentThreshold() {
         return this.currentThreshold;
      }

      public final void setCurrentThreshold(double currentThreshold2) {
         this.currentThreshold = currentThreshold2;
      }

      public final double getPrimaryThreshold() {
         return this.primaryThreshold;
      }

      public final void setPrimaryThreshold(double primaryThreshold2) {
         this.primaryThreshold = primaryThreshold2;
      }

      public final PlayerPhysicsSimulator getSimPlayerState() {
         return this.simPlayerState;
      }

      public final void setSimPlayerState(PlayerPhysicsSimulator simPlayerState2) {
         this.simPlayerState = simPlayerState2;
      }

      public final PlayerPhysicsSimulator getSimPlayerStateAlt() {
         return this.activeSimPlayerState != null ? this.activeSimPlayerState : null;
      }

      public final void setActiveSimPlayerState(PlayerPhysicsSimulator activeSimPlayerState2) {
         this.activeSimPlayerState = activeSimPlayerState2;
      }
   }
}
