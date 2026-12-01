package zip.nebula.client.util.rotation.human;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.collections.ArrayDeque;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.util.rotation.core.Movement;
import zip.nebula.client.util.rotation.core.RotationController;
public final class MouseMovementSimulator {
   public final boolean enabled;
   public final MouseTrajectoryProfile splineGenerator;
   public final MouseSampleWindow pathFollower;
   public RotationSample currentTarget;
   public boolean resetRequested;
   public double lastUpdateTimeSec;
   public int idleTicks;
   public MouseMovementSimulator.SimulationMode simulationMode;
   public final ArrayDeque recentSamples;
   public static final int STABILITY_FLAGS = 8;

   public final void updateSimulation() {
      double value = (double)System.nanoTime() * 1.0E-9;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null && MinecraftAccessor.getInstance().gui.screen() == null) {
         boolean flag = RotationController.INSTANCE.isRunning() || RotationController.INSTANCE.isStateAlternate();
         this.simulationMode = flag ? MouseMovementSimulator.SimulationMode.MACRO : null;
         RotationSample rotationSample = new RotationSample(value, (double)player.getYRot(), (double)player.getXRot(), flag);
         RotationSample currentTarget2 = this.currentTarget;
         if (currentTarget2 != null && (this.resetRequested || this.isTargetSignificantlyDifferent(currentTarget2, rotationSample))) {
            this.resetPathFollower();
         }

         this.resetRequested = false;
         boolean matched = this.currentTarget == null;
         if (!matched && !flag && !currentTarget2.isSynthetic()) {
            double value2 = rotationSample.getTimestamp() - currentTarget2.getTimestamp();
            this.splineGenerator.setAmount(value2);
            this.lastUpdateTimeSec = this.lastUpdateTimeSec + RangesKt.coerceAtMost(value2, 0.25);
         }

         this.currentTarget = rotationSample;
         Movement movement = this.pathFollower.resolveMouseSample(rotationSample);
         if (movement != null) {
            Movement movement2 = movement;
            if (!MouseTrajectoryProfile.invokeWithDefaults(this.splineGenerator, movement2, null, 2, null) && !movement2.isDriven() && movement2.getAmplitude() >= 2.0) {
               int idx = this.idleTicks++;
            }
         }

         this.recentSamples.addLast(new MouseMovementSimulator.CursorSample(value, this.pathFollower.getActiveThreshold(), flag, matched));

         while (value - ((MouseMovementSimulator.CursorSample)this.recentSamples.first()).getDeltaX() > 3.0) {
            this.recentSamples.removeFirst();
         }
      } else {
         this.simulationMode = MouseMovementSimulator.SimulationMode.MENU;
         this.resetPathFollower();
      }
   }

   private void resetPathFollower() {
      this.pathFollower.resetSampleWindow();
      this.currentTarget = null;
   }

   public final int getIdleTicks() {
      return this.idleTicks;
   }

   public final MouseTrajectoryProfile getSplineGenerator() {
      return this.splineGenerator;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final void setTargetCoords(float floatVal, float floatVal2) {
      if (this.currentTarget != null) {
         RotationSample currentTarget2 = this.currentTarget;
         if (Math.abs(currentTarget2.getYaw() - (double)floatVal) > 0.05 || Math.abs(currentTarget2.getPitch() - (double)floatVal2) > 0.05) {
            this.resetRequested = true;
         }
      }
   }

   public final ArrayDeque getRecentSamples() {
      return this.recentSamples;
   }

   public final MouseMovementSimulator.SimulationMode getSimulationMode() {
      return this.simulationMode;
   }



   public MouseMovementSimulator(boolean enabled2) {
      this.enabled = enabled2;
      this.splineGenerator = new MouseTrajectoryProfile(MouseGcdGrid.COMPANION.getDegreesPerStep());
      this.pathFollower = new MouseSampleWindow();
      this.recentSamples = new ArrayDeque();
   }

   static {
   }

   private boolean isTargetSignificantlyDifferent(RotationSample rotationSample, RotationSample rotationSample2) {
      double value = Math.hypot(rotationSample2.getYaw() - rotationSample.getYaw(), rotationSample2.getPitch() - rotationSample.getPitch());
      double value2 = rotationSample2.getTimestamp() - rotationSample.getTimestamp();
      return value > 10.0 && (value2 <= 0.0 || value / value2 > 5000.0);
   }

   public final double getLastUpdateTimeSec() {
      return this.lastUpdateTimeSec;
   }

   public final void requestReset() {
      this.resetRequested = true;
   }


   public static final class CursorSample {
      public final double deltaX;
      public final double deltaY;
      public final boolean clicked;
      public final boolean released;

      public CursorSample(double deltaX2, double deltaY2, boolean clicked2, boolean released2) {
         this.deltaX = deltaX2;
         this.deltaY = deltaY2;
         this.clicked = clicked2;
         this.released = released2;
      }

      public final double getDeltaX() {
         return this.deltaX;
      }

      public final double getDeltaY() {
         return this.deltaY;
      }

      public final boolean isClicked() {
         return this.clicked;
      }

      public final boolean isReleased() {
         return this.released;
      }
   }


   public static enum SimulationMode {
      MENU,
      MACRO;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
