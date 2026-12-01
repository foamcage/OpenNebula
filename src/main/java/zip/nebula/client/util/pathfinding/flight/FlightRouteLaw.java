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

public final class FlightRouteLaw {
      public final int segment;
      public final double distance;
      public final FlightRouteController.PrimaryMode mode;
      public final WalkPathExecutor.Controls held;
      public final WalkPathExecutor.Controls before;
      public final int vertical;
      public final double verticalTarget;
      public final int takeoffTick;
      public final Float frozenYaw;
      public final long maneuver;
      public final boolean turning;
      public final boolean settle;
      public final boolean rising;

      public FlightRouteLaw(
         int segment2,
         double distance2,
         FlightRouteController.PrimaryMode mode2,
         WalkPathExecutor.Controls held2,
         WalkPathExecutor.Controls before2,
         int vertical2,
         double verticalTarget2,
         int takeoffTick2,
         Float frozenYaw2,
         long maneuver2,
         boolean turning2,
         boolean settle2,
         boolean rising2
      ) {
         this.segment = segment2;
         this.distance = distance2;
         this.mode = mode2;
         this.held = held2;
         this.before = before2;
         this.vertical = vertical2;
         this.verticalTarget = verticalTarget2;
         this.takeoffTick = takeoffTick2;
         this.frozenYaw = frozenYaw2;
         this.maneuver = maneuver2;
         this.turning = turning2;
         this.settle = settle2;
         this.rising = rising2;
      }

      public FlightRouteLaw(
         int idx,
         double doubleVal,
         FlightRouteController.PrimaryMode primaryMode,
         WalkPathExecutor.Controls controls,
         WalkPathExecutor.Controls controls2,
         int index,
         double doubleVal2,
         int offset,
         Float floatVal,
         long longVal,
         boolean flag,
         boolean flag2,
         boolean flag3,
         int step,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((step & 1) != 0) {
            idx = 0;
         }

         if ((step & 2) != 0) {
            doubleVal = 0.0;
         }

         if ((step & 4) != 0) {
            primaryMode = FlightRouteController.PrimaryMode.CRUISE;
         }

         if ((step & 8) != 0) {
            controls = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
         }

         if ((step & 16) != 0) {
            controls2 = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
         }

         if ((step & 32) != 0) {
            index = 0;
         }

         if ((step & 64) != 0) {
            doubleVal2 = 0.0;
         }

         if ((step & 128) != 0) {
            offset = -1;
         }

         if ((step & 256) != 0) {
            floatVal = null;
         }

         if ((step & 512) != 0) {
            longVal = 0L;
         }

         if ((step & 1024) != 0) {
            flag = false;
         }

         if ((step & 2048) != 0) {
            flag2 = false;
         }

         if ((step & 4096) != 0) {
            flag3 = false;
         }

         this(idx, doubleVal, primaryMode, controls, controls2, index, doubleVal2, offset, floatVal, longVal, flag, flag2, flag3);
      }

      public final int getSegment() {
         return this.segment;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final FlightRouteController.PrimaryMode getMode() {
         return this.mode;
      }

      public final WalkPathExecutor.Controls getHeld() {
         return this.held;
      }

      public final WalkPathExecutor.Controls getBefore() {
         return this.before;
      }

      public final int getVertical() {
         return this.vertical;
      }

      public final double getVerticalTarget() {
         return this.verticalTarget;
      }

      public final int getTakeoffTick() {
         return this.takeoffTick;
      }

      public final Float getFrozenYaw() {
         return this.frozenYaw;
      }

      public final long getManeuver() {
         return this.maneuver;
      }

      public final boolean isTurning() {
         return this.turning;
      }

      public final boolean isSettle() {
         return this.settle;
      }

      public final boolean isRising() {
         return this.rising;
      }

      public final FlightRouteLaw createCount(
         int idx,
         double doubleVal,
         FlightRouteController.PrimaryMode primaryMode,
         WalkPathExecutor.Controls controls,
         WalkPathExecutor.Controls controls2,
         int index,
         double doubleVal2,
         int offset,
         Float floatVal,
         long longVal,
         boolean flag,
         boolean flag2,
         boolean flag3
      ) {
         return new FlightRouteLaw(idx, doubleVal, primaryMode, controls, controls2, index, doubleVal2, offset, floatVal, longVal, flag, flag2, flag3);
      }

      public static FlightRouteLaw copyWithDefaults(
         FlightRouteLaw law,
         int idx,
         double doubleVal,
         FlightRouteController.PrimaryMode primaryMode,
         WalkPathExecutor.Controls controls,
         WalkPathExecutor.Controls controls2,
         int index,
         double doubleVal2,
         int offset,
         Float floatVal,
         long longVal,
         boolean flag,
         boolean flag2,
         boolean flag3,
         int step,
         Object obj
      ) {
         if ((step & 1) != 0) {
            idx = law.segment;
         }

         if ((step & 2) != 0) {
            doubleVal = law.distance;
         }

         if ((step & 4) != 0) {
            primaryMode = law.mode;
         }

         if ((step & 8) != 0) {
            controls = law.held;
         }

         if ((step & 16) != 0) {
            controls2 = law.before;
         }

         if ((step & 32) != 0) {
            index = law.vertical;
         }

         if ((step & 64) != 0) {
            doubleVal2 = law.verticalTarget;
         }

         if ((step & 128) != 0) {
            offset = law.takeoffTick;
         }

         if ((step & 256) != 0) {
            floatVal = law.frozenYaw;
         }

         if ((step & 512) != 0) {
            longVal = law.maneuver;
         }

         if ((step & 1024) != 0) {
            flag = law.turning;
         }

         if ((step & 2048) != 0) {
            flag2 = law.settle;
         }

         if ((step & 4096) != 0) {
            flag3 = law.rising;
         }

         return law.createCount(idx, doubleVal, primaryMode, controls, controls2, index, doubleVal2, offset, floatVal, longVal, flag, flag2, flag3);
      }

      @Override
      public String toString() {
         boolean rising2 = this.rising;
         boolean settle2 = this.settle;
         boolean turning2 = this.turning;
         long maneuver2 = this.maneuver;
         Float frozenYaw2 = this.frozenYaw;
         int takeoffTick2 = this.takeoffTick;
         double verticalTarget2 = this.verticalTarget;
         int vertical2 = this.vertical;
         WalkPathExecutor.Controls before2 = this.before;
         WalkPathExecutor.Controls held2 = this.held;
         FlightRouteController.PrimaryMode mode2 = this.mode;
         double distance2 = this.distance;
         int segment2 = this.segment;
         return "Law(segment="
            + segment2
            + ", distance="
            + distance2
            + ", mode="
            + mode2
            + ", held="
            + held2
            + ", before="
            + before2
            + ", vertical="
            + vertical2
            + ", verticalTarget="
            + verticalTarget2
            + ", takeoffTick="
            + takeoffTick2
            + ", frozenYaw="
            + frozenYaw2
            + ", maneuver="
            + maneuver2
            + ", turning="
            + turning2
            + ", settle="
            + settle2
            + ", rising="
            + rising2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.segment);
         idx = idx * 31 + Double.hashCode(this.distance);
         idx = idx * 31 + this.mode.hashCode();
         idx = idx * 31 + this.held.hashCode();
         idx = idx * 31 + this.before.hashCode();
         idx = idx * 31 + Integer.hashCode(this.vertical);
         idx = idx * 31 + Double.hashCode(this.verticalTarget);
         idx = idx * 31 + Integer.hashCode(this.takeoffTick);
         idx = idx * 31 + (this.frozenYaw == null ? 0 : this.frozenYaw.hashCode());
         idx = idx * 31 + Long.hashCode(this.maneuver);
         idx = idx * 31 + Boolean.hashCode(this.turning);
         idx = idx * 31 + Boolean.hashCode(this.settle);
         return idx * 31 + Boolean.hashCode(this.rising);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FlightRouteLaw)) {
            return false;
         } else {
            FlightRouteLaw law = (FlightRouteLaw)other;
            if (this.segment != law.segment) {
               return false;
            } else if (Double.compare(this.distance, law.distance) != 0) {
               return false;
            } else if (this.mode != law.mode) {
               return false;
            } else if (!Objects.equals(this.held, law.held)) {
               return false;
            } else if (!Objects.equals(this.before, law.before)) {
               return false;
            } else if (this.vertical != law.vertical) {
               return false;
            } else if (Double.compare(this.verticalTarget, law.verticalTarget) != 0) {
               return false;
            } else if (this.takeoffTick != law.takeoffTick) {
               return false;
            } else if (!Intrinsics.areEqual(this.frozenYaw, law.frozenYaw)) {
               return false;
            } else if (this.maneuver != law.maneuver) {
               return false;
            } else if (this.turning != law.turning) {
               return false;
            } else {
               return !(this.settle != law.settle) && (this.rising == law.rising);
            }
         }
      }

      public FlightRouteLaw() {
         this(0, 0.0, null, null, null, 0, 0.0, 0, null, 0L, false, false, false, 8191, null);
      }
   }
