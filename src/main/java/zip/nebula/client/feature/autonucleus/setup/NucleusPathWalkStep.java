package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
public final class NucleusPathWalkStep extends NucleusTaskStep implements NucleusWalkController {
   public final Function0 callback;
   public final Function0 secondaryCallback;
   public final MacroTravelSettings travelMode;
   public final Function0 altCallback;
   public final Function0 fallbackCallback;
   public final Function0 extraCallback;
   public BlockPos blockPos;
   public CooldownTimer cooldownTimer;
   public boolean enabled;
   public PathfindingEngine.PrefetchedTrip entry;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(1500, DurationUnit.MILLISECONDS);
   public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
   public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);

   public NucleusPathWalkStep(String str, Function0 callback2, Function0 secondaryCallback2, MacroTravelSettings travelMode2, Function0 altCallback2, Function0 fallbackCallback2, Function0 extraCallback2) {
      super(str);
      this.callback = callback2;
      this.secondaryCallback = secondaryCallback2;
      this.travelMode = travelMode2;
      this.altCallback = altCallback2;
      this.fallbackCallback = fallbackCallback2;
      this.extraCallback = extraCallback2;
   }

   public NucleusPathWalkStep(
      String str, Function0 action, Function0 action2, MacroTravelSettings macroTravelSettings, Function0 action3, Function0 action4, Function0 action5, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 8) != 0) {
         macroTravelSettings = null;
      }

      if ((idx & 16) != 0) {
         action3 = ((kotlin.jvm.functions.Function0) NucleusPathWalkStep::isDisabled);
      }

      if ((idx & 32) != 0) {
         action4 = ((kotlin.jvm.functions.Function0) NucleusPathWalkStep::isDisabledSecondary);
      }

      if ((idx & 64) != 0) {
         action5 = ((kotlin.jvm.functions.Function0) NucleusPathWalkStep::resolvePosition);
      }

      this(str, action, action2, macroTravelSettings, action3, action4, action5);
   }

   public NucleusPathWalkStep(String str, Function0 action, double doubleVal, MacroTravelSettings macroTravelSettings) {
      this(str, action, ((kotlin.jvm.functions.Function0) () -> NucleusPathWalkStep.resolveAmount(doubleVal)), macroTravelSettings, null, null, null, 112, null);
   }

   public NucleusPathWalkStep(String str, Function0 action, double doubleVal, MacroTravelSettings macroTravelSettings, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 8) != 0) {
         macroTravelSettings = null;
      }

      this(str, action, doubleVal, macroTravelSettings);
   }

   private MacroTravelSettings resolveTravelMode() {
      MacroTravelSettings travelMode2 = this.travelMode;
      return !this.enabled && (!((Boolean)(this.altCallback.invoke())).booleanValue()) ? travelMode2 : null;
   }

   @Override
   public boolean canWalkToTarget() {
      Vec3 vec = (Vec3)this.extraCallback.invoke();
      if (vec == null) {
         return false;
      } else {
         Vec3 vec2 = vec;
         BlockPos pos = (BlockPos)this.callback.invoke();
         if (pos == null) {
            return false;
         } else {
            BlockPos pos2 = pos;
            BlockPathTarget blockPathTarget = SpatialTargetFactory.fromBlockPos(pos2);
            PathfindingEngine.PrefetchedTrip entry2 = this.entry;
            if (entry2 != null && entry2.getActiveTargetPosition().distanceTo(blockPathTarget.getTargetPosition()) < 1.0) {
               return true;
            } else {
               if (entry2 != null) {
                  entry2.updatePrefetchedTrip();
               }

               MacroTravelSettings macroTravelSettings = this.resolveTravelMode();
               PathfindingEngine.Settings settings = this.resolveTravelMode(((Number)this.secondaryCallback.invoke()).doubleValue());
               this.entry = macroTravelSettings != null
                  ? PathfindingEngine.INSTANCE.resolvePrefetchedTripAlt(vec2, blockPathTarget, macroTravelSettings, settings)
                  : PathfindingEngine.resolvePrefetchedTrip(PathfindingEngine.INSTANCE, vec2, blockPathTarget, null, settings, 4, null);
               NebulaChatLogger.logText(
                  this.getStepName(),
                  "Planning the trip ahead, from " + PowderMacroLogger.INSTANCE.resolveText(vec2) + " to " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos2)
               );
               return this.entry != null;
            }
         }
      }
   }

   @Override
   public void stopWalking() {
      if (this.entry != null) {
         this.entry.updatePrefetchedTrip();
      }

      this.entry = null;
   }

   @Override
   public void onStepStart() {
      this.updateCallback();
   }

   private PathfindingEngine.Settings resolveTravelMode(double doubleVal) {
      return new PathfindingEngine.Settings(doubleVal, this.travelMode != null ? SECONDARY_TIMEOUT_DURATION : ALT_TIMEOUT_DURATION);
   }

   private void updateCallback() {
      BlockPos pos = (BlockPos)this.callback.invoke();
      if (pos == null) {
         this.failStep("Where " + this.getStepName() + " is isn't known.");
      } else {
         BlockPos pos2 = pos;
         double value = ((Number)this.secondaryCallback.invoke()).doubleValue();
         if (!(Boolean)this.fallbackCallback.invoke() && !(NucleusInteractionHelper.distanceToPlayerBridge(Vec3.atBottomCenterOf(pos2)) <= value)) {
            this.blockPos = pos2;
            MacroTravelSettings macroTravelSettings = this.resolveTravelMode();
            PathfindingEngine.PrefetchedTrip entry2 = this.entry;
            this.entry = null;
            if (entry2 != null) {
               NebulaChatLogger.logText(
                  this.getStepName(),
                  "Taking the trip planned ahead, " + (!entry2.isActive() ? "still searched" : (entry2.isCurrentActive() ? "found" : "not found"))
               );
            }

            PathfindingEngine.Settings settings = PathfindingEngine.Settings.copyWithDefaults(
               this.resolveTravelMode(value),
               ((Runnable) () -> NucleusPathWalkStep.updateBlockPos(this)),
               ((kotlin.jvm.functions.Function1) str -> NucleusPathWalkStep.resolveCouldnReach(this, macroTravelSettings, (java.lang.String) str)),
               null,
               0.0,
               null,
               null,
               0.0,
               false,
               0L,
               null,
               null,
               null,
               null,
               null,
               null,
               null,
               false,
               131068,
               null
            );
            if (macroTravelSettings != null) {
               PathfindingEngine.INSTANCE.handlePathOptionsAlt(SpatialTargetFactory.fromBlockPos(pos2), macroTravelSettings, settings, entry2);
            } else {
               PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos2), null, settings, entry2, 2, null);
            }
         } else {
            this.completeStep();
         }
      }
   }

   @Override
   public void onChatMessage(String str) {
      if (Objects.equals(str, "You are entering the jungle temple, your speed is reduced and your jump boost will not work!")) {
         this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
      }
   }

   @Override
   public void tickStep() {
      if ((Boolean)this.fallbackCallback.invoke()) {
         NebulaChatLogger.logText(this.getStepName(), "There already, " + this.describeProgress());
         this.completeStep();
      } else if (this.enabled && this.blockPos == null) {
         this.updateCallback();
      } else if (this.blockPos != null) {
         BlockPos blockPos2 = this.blockPos;
         if ((this.cooldownTimer != null) && (CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null))) {
            this.cooldownTimer = null;
            NebulaChatLogger.logText(this.getStepName(), "The temple took the speed and jump boost the path was built on, planning it again");
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.updateCallback();
         } else {
            BlockPos pos = (BlockPos)this.callback.invoke();
            if (pos != null) {
               BlockPos pos2 = pos;
               pos = pos2.distManhattan(blockPos2) > 3 ? pos2 : null;
               if (pos != null) {
                  BlockPos pos3 = pos;
                  NebulaChatLogger.logText(
                     this.getStepName(),
                     "The target moved from " + PowderMacroLogger.INSTANCE.resolveVarGetY(blockPos2) + " to " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos3) + ", heading there"
                  );
                  this.updateCallback();
                  return;
               }
            }
         }
      }
   }

   @Override
   public String describeProgress() {
      BlockPos pos;
      String str;
      label41: {
         pos = (BlockPos)this.callback.invoke();
         if (pos != null) {
            str = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, NucleusInteractionHelper.distanceToPlayerBridge(Vec3.atBottomCenterOf(pos)), 0, 1, null);
            if (str != null) {
               break label41;
            }
         }

         str = "?";
      }

      String text;
      label36: {
         text = str;
         if (pos != null) {
            str = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
            if (str != null) {
               break label36;
            }
         }

         str = "unknown";
      }

      String text2;
      String text3;
      String text4;
      label31: {
         text3 = text;
         text4 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, ((Number)this.secondaryCallback.invoke()).doubleValue(), 0, 1, null);
         MacroTravelSettings macroTravelSettings = this.resolveTravelMode();
         if (macroTravelSettings != null) {
            MacroTravelSettings macroTravelSettings2 = macroTravelSettings;
            String text5 = text4;
            String text6 = str;
            String text7 = NucleusSlotQueue.INSTANCE.resolveWalk(macroTravelSettings2);
            str = text6;
            text3 = text;
            text4 = text5;
            text2 = text7;
            if (text7 != null) {
               break label31;
            }
         }

         text2 = "walk";
      }

      String text8 = this.blockPos != null ? "pathing" : "not pathing";
      String text9 = text2;
      String text10 = text4;
      String text11 = text3;
      String text12 = str;
      return "to " + text12 + ", " + text11 + " away, reach " + text10 + ", " + text9 + ", " + text8;
   }

   @Override
   public void onStepStop() {
      this.stopWalking();
      if (this.blockPos != null && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      this.blockPos = null;
   }

   public static final boolean isDisabled() {
      return false;
   }

   public static final boolean isDisabledSecondary() {
      return false;
   }

   public static final Vec3 resolvePosition() {
      return null;
   }

   public static final double resolveAmount(double doubleVal) {
      return doubleVal;
   }

   public static final void updateBlockPos(NucleusPathWalkStep nucleusPathWalkStep) {
      nucleusPathWalkStep.blockPos = null;
      nucleusPathWalkStep.completeStep();
   }

   public static final Unit resolveCouldnReach(NucleusPathWalkStep nucleusPathWalkStep, MacroTravelSettings macroTravelSettings, String str) {
      nucleusPathWalkStep.blockPos = null;
      if (macroTravelSettings == null) {
         nucleusPathWalkStep.failStep("Couldn't reach " + nucleusPathWalkStep.getStepName() + ": " + str);
      } else {
         NebulaChatLogger.logText(nucleusPathWalkStep.getStepName(), "The trip failed (" + str + "), walking there instead");
         nucleusPathWalkStep.enabled = true;
      }

      return Unit.INSTANCE;
   }

}
