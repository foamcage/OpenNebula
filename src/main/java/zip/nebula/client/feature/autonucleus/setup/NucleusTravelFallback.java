package zip.nebula.client.feature.autonucleus.setup;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import net.minecraft.core.BlockPos;
public final class NucleusTravelFallback {
   public final MacroTravelSettings travelMode;
   public final Boolean flag;
   public final MacroTravelSettings secondaryTravelMode;
   public final Function1 handler;
   public BlockPos blockPos;
   public boolean enabled;

   public NucleusTravelFallback(MacroTravelSettings travelMode2, Boolean flag2, MacroTravelSettings secondaryTravelMode2, Function1 handler2) {
      this.travelMode = travelMode2;
      this.flag = flag2;
      this.secondaryTravelMode = secondaryTravelMode2;
      this.handler = handler2;
   }

   public NucleusTravelFallback(MacroTravelSettings macroTravelSettings, Boolean boolVal, MacroTravelSettings macroTravelSettings2, Function1 callback, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         macroTravelSettings = null;
      }

      if ((idx & 2) != 0) {
         boolVal = null;
      }

      if ((idx & 4) != 0) {
         macroTravelSettings2 = null;
      }

      this(macroTravelSettings, boolVal, macroTravelSettings2, callback);
   }

   public final BlockPos getBlockPos() {
      BlockPos blockPos2 = this.blockPos;
      return PathfindingEngine.INSTANCE.hasPathfindingEngine() ? blockPos2 : null;
   }

   public final MacroTravelSettings getEnabled() {
      return this.enabled ? this.secondaryTravelMode : this.travelMode;
   }

   public final boolean isSecondaryTravel() {
      if (this.secondaryTravelMode != null && !this.enabled) {
         this.enabled = true;
         return true;
      } else {
         return false;
      }
   }

   public final void updateBlockPos(BlockPos pos, double doubleVal, Vec3 vec, boolean flag2) {
      if (!Objects.equals(this.getBlockPos(), pos)) {
         this.blockPos = pos;
         WalkSettings walkSettings = new WalkSettings(flag2 ? false : this.flag);
         PathfindingEngine.Settings settings = new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> NucleusTravelFallback.resolveBlockPos(this, (java.lang.String) str)), doubleVal, vec, false, walkSettings);
         MacroTravelSettings enabled2 = this.getEnabled();
         if (enabled2 != null) {
            PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), enabled2, settings, null, 8, null);
         } else {
            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), null, settings, null, 10, null);
         }
      }
   }

   public static void invokeWithDefaults(NucleusTravelFallback nucleusTravelFallback, BlockPos pos, double doubleVal, Vec3 vec, boolean flag2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         vec = null;
      }

      if ((idx & 8) != 0) {
         flag2 = false;
      }

      nucleusTravelFallback.updateBlockPos(pos, doubleVal, vec, flag2);
   }

   public final void updateBlockPos() {
      if (this.getBlockPos() != null) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      this.blockPos = null;
   }

   public static final Unit resolveBlockPos(NucleusTravelFallback nucleusTravelFallback, String str) {
      nucleusTravelFallback.blockPos = null;
      nucleusTravelFallback.handler.invoke(str);
      return Unit.INSTANCE;
   }

   public NucleusTravelFallback(kotlin.jvm.functions.Function1 callback) {
      this((MacroTravelSettings) null, (Boolean) null, (MacroTravelSettings) null, callback, 7, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
