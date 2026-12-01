package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.MinecraftAccessor;

public abstract class NucleusBlockMineStep extends NucleusTaskStep {
   public final boolean enabled;
   public final NucleusBlockMiner nucleusBlockMiner;

   public NucleusBlockMineStep(String str2, String str3, boolean flag, MacroTravelSettings macroTravelSettings, Boolean boolVal, boolean flag2, boolean enabled2, MacroTravelSettings macroTravelSettings2) {
      super(str2);
      this.enabled = enabled2;
      this.nucleusBlockMiner = new NucleusBlockMiner(str2, str3, flag, macroTravelSettings, boolVal, flag2, this.enabled, macroTravelSettings2, ((kotlin.jvm.functions.Function1) str -> NucleusBlockMineStep.resolveCouldnReach(this, str3, (java.lang.String) str)));
   }

   public NucleusBlockMineStep(
      String str,
      String str2,
      boolean flag,
      MacroTravelSettings macroTravelSettings,
      Boolean boolVal,
      boolean flag2,
      boolean flag3,
      MacroTravelSettings macroTravelSettings2,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      if ((idx & 8) != 0) {
         macroTravelSettings = null;
      }

      if ((idx & 16) != 0) {
         boolVal = null;
      }

      if ((idx & 32) != 0) {
         flag2 = false;
      }

      if ((idx & 64) != 0) {
         flag3 = false;
      }

      if ((idx & 128) != 0) {
         macroTravelSettings2 = null;
      }

      this(str, str2, flag, macroTravelSettings, boolVal, flag2, flag3, macroTravelSettings2);
   }

   public final NucleusBlockMiner getBlockMiner() {
      return this.nucleusBlockMiner;
   }

   @Override
   public void onStepStart() {
      if (!this.enabled || NucleusItemHelper.INSTANCE.matchesItemStackSecondary(MinecraftAccessor.getPlayer().getMainHandItem())) {
         NucleusInteractionHelper.pushNucleusHandSlotBridge();
      }
   }

   @Override
   public void onStepStop() {
      this.nucleusBlockMiner.updateEntry();
      NucleusInteractionHelper.popNucleusHandSlotBridge();
   }

   public static final Unit resolveCouldnReach(NucleusBlockMineStep nucleusBlockMineStep, String str, String str2) {
      nucleusBlockMineStep.failStep("Couldn't reach " + str + ": " + str2);
      return Unit.INSTANCE;
   }
}
