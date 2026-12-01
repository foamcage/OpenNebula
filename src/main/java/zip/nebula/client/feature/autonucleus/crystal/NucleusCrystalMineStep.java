package zip.nebula.client.feature.autonucleus.crystal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.setup.NucleusBlockMineStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusBlockMiner;
import zip.nebula.client.feature.autonucleus.setup.NucleusInteractionHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusTravelFallback;
public final class NucleusCrystalMineStep extends NucleusBlockMineStep {
   public final String text;
   public final Function0 callback;
   public final Function0 secondaryCallback;
   public final int count;
   public final boolean enabled;
   public final CooldownTimer cooldownTimer;
   public boolean secondaryEnabled;
   public final long timestamp;
   public CrystalChamberDetector.ChamberBox entry;
   public BlockPos blockPos;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(25, DurationUnit.SECONDS);
   public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.MINUTES);

   public NucleusCrystalMineStep(String text2, Function0 callback2, Function0 secondaryCallback2, int count2, boolean enabled2, Boolean boolVal) {
      super("the " + text2 + " crystal", "the " + text2 + " crystal", false, null, boolVal, true, false, AutoNucleusFeature.INSTANCE.getTravelConfig(), 76, null);
      this.text = text2;
      this.callback = callback2;
      this.secondaryCallback = secondaryCallback2;
      this.count = count2;
      this.enabled = enabled2;
      this.cooldownTimer = new CooldownTimer(
         DurationKt.toDuration(1500, DurationUnit.MILLISECONDS),
         KotlinStdlib.durationZero(),
         DurationKt.toDuration(1, DurationUnit.SECONDS),
         null
      );
      this.timestamp = Objects.equals(boolVal, true) ? ALT_TIMEOUT_DURATION : TIMEOUT_DURATION;
   }

   public NucleusCrystalMineStep(String str, Function0 action, Function0 action2, int idx, boolean flag, Boolean boolVal, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 4) != 0) {
         action2 = ((kotlin.jvm.functions.Function0) NucleusCrystalMineStep::isSupported);
      }

      if ((index & 8) != 0) {
         idx = 8;
      }

      if ((index & 16) != 0) {
         flag = false;
      }

      if ((index & 32) != 0) {
         boolVal = null;
      }

      this(str, action, action2, idx, flag, boolVal);
   }

   @Override
   public void tickStep() {
      if (CrystalPlacementTracker.INSTANCE.computeSecondaryEntries(this.text) != CrystalAcquisitionState.NOT_FOUND) {
         this.completeStep();
      } else if (KotlinStdlib.durationCompare(this.getElapsedDuration(), this.timestamp) > 0) {
         this.failStep(this.secondaryEnabled ? "The crystal isn't earned yet." : "Couldn't claim the " + this.text + " crystal.");
      } else if (!this.secondaryEnabled || CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         BlockPos pos = (BlockPos)this.callback.invoke();
         if (pos == null) {
            this.failStep("Where the " + this.text + " crystal is isn't known.");
         } else {
            BlockPos pos2 = pos;
            if (this.entry == null && this.blockPos == null) {
               this.entry = CrystalChamberDetector.INSTANCE.findNearestChamber(pos2, this.count);
               if (this.entry != null) {
                  CrystalChamberDetector.ChamberBox entry2 = this.entry;
                  String stepName2 = this.getStepName();
                  String str = PowderMacroLogger.INSTANCE.resolveVarGetY(entry2.getCrystal());
                  int count2 = entry2.getBarriers().size();
                  int idx = entry2.getCrystal().distManhattan(pos2);
                  String text2 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos2);
                  int index = idx;
                  int index2 = count2;
                  String text3 = str;
                  NebulaChatLogger.logText(stepName2, "Pedestal found at " + text3 + ", " + index2 + " barriers, " + index + " blocks from the hint " + text2);
               }

               if (this.entry == null && NucleusInteractionHelper.distanceToPlayerBridge(Vec3.atBottomCenterOf(pos2)) < (double)(this.count + 24)) {
                  if (!(Boolean)this.secondaryCallback.invoke()) {
                     this.abortStepWithReset("Couldn't find " + this.getStepName() + " near the scanner position, set it up by hand.");
                     return;
                  }

                  NebulaChatLogger.logText(
                     this.getStepName(),
                     "No pedestal within " + this.count + " of " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos2) + ", clicking the hint itself"
                  );
                  this.blockPos = pos2;
               }
            }

            CrystalChamberDetector.ChamberBox entry3 = this.entry;
            BlockPos blockPos2 = this.blockPos;
            String text4;
            if (entry3 != null) {
               text4 = NucleusBlockMiner.invokeWithDefaults(this.getBlockMiner(), entry3.getBounds(), entry3.getBarriers(), null, 4, null);
            } else {
               if (blockPos2 == null) {
                  NucleusTravelFallback.invokeWithDefaults(this.getBlockMiner().getNucleusTravelFallback(), pos2, (double)this.count, null, false, 12, null);
                  return;
               }

               text4 = NucleusBlockMiner.invokeWithDefaults(this.getBlockMiner(), new AABB(blockPos2), SetsKt.setOf(blockPos2), null, 4, null);
            }

            String text5 = text4;
            if (text5 != null) {
               this.failStep(text5);
            }
         }
      }
   }

   @Override
   public String describeProgress() {
      String str = null;
      BlockPos pos;
      label53: {
         if (this.entry != null) {
            pos = this.entry.getCrystal();
            if (pos != null) {
               break label53;
            }
         }

         pos = this.blockPos;
         if (this.blockPos == null) {
            pos = (BlockPos)this.callback.invoke();
         }
      }

      BlockPos pos2;
      String text2;
      Object obj;
      label47: {
         pos2 = pos;
         pos = (BlockPos)this.callback.invoke();
         str = pos != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(pos) : null;
         obj = this.secondaryCallback.invoke();
         if (this.entry != null) {
            BlockPos crystal = this.entry.getCrystal();
            if (crystal != null) {
               text2 = PowderMacroLogger.INSTANCE.resolveVarGetY(crystal);
               if (text2 != null) {
                  break label47;
               }
            }
         }

         if (this.blockPos != null) {
            BlockPos blockPos2 = this.blockPos;
            Object item = obj;
            String text3 = str;
            String text4 = "bare " + PowderMacroLogger.INSTANCE.resolveVarGetY(blockPos2);
            str = text3;
            obj = item;
            text2 = text4;
         } else {
            text2 = "not found";
         }
      }

      String text5;
      label41: {
         if (pos2 != null) {
            String text6 = text2;
            Object item2 = obj;
            String text7 = str;
            String text8 = PowderMacroLogger.invokeWithDefaults(
               PowderMacroLogger.INSTANCE, NucleusInteractionHelper.distanceToPlayerBridge(WorldUtils.centerOf(pos2)), 0, 1, null
            );
            str = text7;
            obj = item2;
            text2 = text6;
            text5 = text8;
            if (text8 != null) {
               break label41;
            }
         }

         text5 = "?";
      }

      String blockPos3 = this.getBlockMiner().getBlockPos();
      String text9 = text5;
      String text10 = text2;
      Object item3 = obj;
      String text11 = str;
      return "hint " + text11 + " (exact " + item3 + "), pedestal " + text10 + ", " + text9 + " away, " + blockPos3;
   }

   @Override
   public void onChatMessage(String str) {
      if (Objects.equals(str, "You haven't earned this Crystal! Come back when you have! >:-)")) {
         if (!this.enabled) {
            this.failStep("The crystal isn't earned yet.");
         } else {
            this.secondaryEnabled = true;
            this.cooldownTimer.reset();
            NebulaChatLogger.logText(this.getStepName(), "Not earned yet, clicking again in a moment");
         }
      }
   }

   public static final boolean isSupported() {
      return true;
   }


   public NucleusCrystalMineStep(String str, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2) {
      this(str, action, action2, 0, false, (Boolean) null, 56, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NucleusCrystalMineStep(String str, kotlin.jvm.functions.Function0 action) {
      this(str, action, (kotlin.jvm.functions.Function0) null, 0, false, (Boolean) null, 60, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NucleusCrystalMineStep(String str, kotlin.jvm.functions.Function0 action, int idx) {
      this(str, action, (kotlin.jvm.functions.Function0) null, idx, false, (Boolean) null, 52, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NucleusCrystalMineStep(String str, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, int idx, boolean flag) {
      this(str, action, action2, idx, flag, (Boolean) null, 32, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NucleusCrystalMineStep(String str, kotlin.jvm.functions.Function0 action, Boolean boolVal) {
      this(str, action, (kotlin.jvm.functions.Function0) null, 0, false, boolVal, 28, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
