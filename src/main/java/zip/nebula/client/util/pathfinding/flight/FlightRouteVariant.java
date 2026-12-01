package zip.nebula.client.util.pathfinding.flight;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;

public final class FlightRouteVariant {
      public final int caution;
      public final double from;
      public final FlightRouteController.SecondaryMode vertical;
      public final double lane;
      public final double margin;
      public final boolean precise;
      public final boolean stillTakeoff;
      public final boolean hold;

      public final boolean isStillTakeoff() {
         return this.stillTakeoff;
      }

      public final boolean isHold() {
         return this.hold;
      }

      public final int getCaution() {
         return this.caution;
      }

      public static FlightRouteVariant copyWithDefaults(
         FlightRouteVariant variant,
         int idx,
         double doubleVal,
         FlightRouteController.SecondaryMode secondaryMode,
         double doubleVal2,
         double doubleVal3,
         boolean flag,
         boolean flag2,
         boolean flag3,
         int index,
         Object obj
      ) {
         if ((index & 1) != 0) {
            idx = variant.caution;
         }

         if ((index & 2) != 0) {
            doubleVal = variant.from;
         }

         if ((index & 4) != 0) {
            secondaryMode = variant.vertical;
         }

         if ((index & 8) != 0) {
            doubleVal2 = variant.lane;
         }

         if ((index & 16) != 0) {
            doubleVal3 = variant.margin;
         }

         if ((index & 32) != 0) {
            flag = variant.precise;
         }

         if ((index & 64) != 0) {
            flag2 = variant.stillTakeoff;
         }

         if ((index & 128) != 0) {
            flag3 = variant.hold;
         }

         return variant.createCount(idx, doubleVal, secondaryMode, doubleVal2, doubleVal3, flag, flag2, flag3);
      }

      public final boolean isPrecise() {
         return this.precise;
      }

      public final FlightRouteVariant createCount(int idx, double doubleVal, FlightRouteController.SecondaryMode secondaryMode, double doubleVal2, double doubleVal3, boolean flag, boolean flag2, boolean flag3) {
         return new FlightRouteVariant(idx, doubleVal, secondaryMode, doubleVal2, doubleVal3, flag, flag2, flag3);
      }

      public final double getFrom() {
         return this.from;
      }

      public FlightRouteVariant(int caution2, double from2, FlightRouteController.SecondaryMode vertical2, double lane2, double margin2, boolean precise2, boolean stillTakeoff2, boolean hold2) {
         this.caution = caution2;
         this.from = from2;
         this.vertical = vertical2;
         this.lane = lane2;
         this.margin = margin2;
         this.precise = precise2;
         this.stillTakeoff = stillTakeoff2;
         this.hold = hold2;
      }

      public FlightRouteVariant() {
         this(0, 0.0, null, 0.0, 0.0, false, false, false, 255, null);
      }

      public FlightRouteVariant(
         int idx,
         double doubleVal,
         FlightRouteController.SecondaryMode secondaryMode,
         double doubleVal2,
         double doubleVal3,
         boolean flag,
         boolean flag2,
         boolean flag3,
         int index,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((index & 1) != 0) {
            idx = 0;
         }

         if ((index & 2) != 0) {
            doubleVal = 0.0;
         }

         if ((index & 4) != 0) {
            secondaryMode = FlightRouteController.SecondaryMode.STANDARD;
         }

         if ((index & 8) != 0) {
            doubleVal2 = 0.0;
         }

         if ((index & 16) != 0) {
            doubleVal3 = 0.12;
         }

         if ((index & 32) != 0) {
            flag = false;
         }

         if ((index & 64) != 0) {
            flag2 = false;
         }

         if ((index & 128) != 0) {
            flag3 = false;
         }

         this(idx, doubleVal, secondaryMode, doubleVal2, doubleVal3, flag, flag2, flag3);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FlightRouteVariant)) {
            return false;
         } else {
            FlightRouteVariant variant = (FlightRouteVariant)other;
            if (this.caution != variant.caution) {
               return false;
            } else if (Double.compare(this.from, variant.from) != 0) {
               return false;
            } else if (this.vertical != variant.vertical) {
               return false;
            } else if (Double.compare(this.lane, variant.lane) != 0) {
               return false;
            } else if (Double.compare(this.margin, variant.margin) != 0) {
               return false;
            } else if (this.precise != variant.precise) {
               return false;
            } else {
               return !(this.stillTakeoff != variant.stillTakeoff) && (this.hold == variant.hold);
            }
         }
      }

      @Override
      public String toString() {
         boolean hold2 = this.hold;
         boolean stillTakeoff2 = this.stillTakeoff;
         boolean precise2 = this.precise;
         double margin2 = this.margin;
         double lane2 = this.lane;
         FlightRouteController.SecondaryMode vertical2 = this.vertical;
         double from2 = this.from;
         int caution2 = this.caution;
         return "Variant(caution="
            + caution2
            + ", from="
            + from2
            + ", vertical="
            + vertical2
            + ", lane="
            + lane2
            + ", margin="
            + margin2
            + ", precise="
            + precise2
            + ", stillTakeoff="
            + stillTakeoff2
            + ", hold="
            + hold2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.caution);
         idx = idx * 31 + Double.hashCode(this.from);
         idx = idx * 31 + this.vertical.hashCode();
         idx = idx * 31 + Double.hashCode(this.lane);
         idx = idx * 31 + Double.hashCode(this.margin);
         idx = idx * 31 + Boolean.hashCode(this.precise);
         idx = idx * 31 + Boolean.hashCode(this.stillTakeoff);
         return idx * 31 + Boolean.hashCode(this.hold);
      }

      public final FlightRouteController.SecondaryMode getVertical() {
         return this.vertical;
      }

      public final double getLane() {
         return this.lane;
      }

      public final double getMargin() {
         return this.margin;
      }
   
      public FlightRouteVariant(double doubleVal, boolean flag) {
         this(0, 0.0, (FlightRouteController.SecondaryMode) null, 0.0, doubleVal, false, false, flag, 111, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
