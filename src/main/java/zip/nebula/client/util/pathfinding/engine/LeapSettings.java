package zip.nebula.client.util.pathfinding.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
public final class LeapSettings {
   public final double pace;
   public final boolean walking;
   public final double yawStep;
   public final double yawSpread;
   public final List verticals;
   public final List nearVerticals;
   public final boolean nearStanding;
   public final boolean jumpFirst;
   public final int pathCells;
   public final double minAhead;
   public final int near;
   public final boolean second;
   public final double maxFall;
   public final boolean robust;
   public final int robustTries;
   public final int shortcutMisses;
   public final int leapOnlyMisses;
   public final double minSaving;
   public final double minShare;
   public final long cooldownTicks;
   public final List seedPaces;

   public LeapSettings(
      double pace2,
      boolean walking2,
      double yawStep2,
      double yawSpread2,
      List verticals2,
      List nearVerticals2,
      boolean nearStanding2,
      boolean jumpFirst2,
      int pathCells2,
      double minAhead2,
      int near2,
      boolean second2,
      double maxFall2,
      boolean robust2,
      int robustTries2,
      int shortcutMisses2,
      int leapOnlyMisses2,
      double minSaving2,
      double minShare2,
      long cooldownTicks2,
      List seedPaces2
   ) {
      this.pace = pace2;
      this.walking = walking2;
      this.yawStep = yawStep2;
      this.yawSpread = yawSpread2;
      this.verticals = verticals2;
      this.nearVerticals = nearVerticals2;
      this.nearStanding = nearStanding2;
      this.jumpFirst = jumpFirst2;
      this.pathCells = pathCells2;
      this.minAhead = minAhead2;
      this.near = near2;
      this.second = second2;
      this.maxFall = maxFall2;
      this.robust = robust2;
      this.robustTries = robustTries2;
      this.shortcutMisses = shortcutMisses2;
      this.leapOnlyMisses = leapOnlyMisses2;
      this.minSaving = minSaving2;
      this.minShare = minShare2;
      this.cooldownTicks = cooldownTicks2;
      this.seedPaces = seedPaces2;
   }

   public LeapSettings(
      double doubleVal,
      boolean flag,
      double doubleVal2,
      double doubleVal3,
      List list,
      List list2,
      boolean flag2,
      boolean flag3,
      int idx,
      double doubleVal4,
      int index,
      boolean flag4,
      double doubleVal5,
      boolean flag5,
      int offset,
      int step,
      int cursor,
      double doubleVal6,
      double doubleVal7,
      long longVal,
      List list3,
      int count,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((count & 2) != 0) {
         flag = false;
      }

      if ((count & 4) != 0) {
         doubleVal2 = 10.0;
      }

      if ((count & 8) != 0) {
         doubleVal3 = 180.0;
      }

      if ((count & 16) != 0) {
         Double[] doubleVals = new Double[]{0.78, 2.0};
         list = CollectionsKt.listOf(doubleVals);
      }

      if ((count & 32) != 0) {
         Double[] doubleVals2 = new Double[]{0.78, 1.41, 2.0};
         list2 = CollectionsKt.listOf(doubleVals2);
      }

      if ((count & 64) != 0) {
         flag2 = false;
      }

      if ((count & 128) != 0) {
         flag3 = true;
      }

      if ((count & 256) != 0) {
         idx = 6;
      }

      if ((count & 512) != 0) {
         doubleVal4 = 0.0;
      }

      if ((count & 1024) != 0) {
         index = 3;
      }

      if ((count & 2048) != 0) {
         flag4 = true;
      }

      if ((count & 4096) != 0) {
         doubleVal5 = 16.0;
      }

      if ((count & 8192) != 0) {
         flag5 = true;
      }

      if ((count & 16384) != 0) {
         offset = 12;
      }

      if ((count & 32768) != 0) {
         step = 0;
      }

      if ((count & 65536) != 0) {
         cursor = 2;
      }

      if ((count & 131072) != 0) {
         doubleVal6 = 1.5;
      }

      if ((count & 262144) != 0) {
         doubleVal7 = 0.2;
      }

      if ((count & 524288) != 0) {
         longVal = 24L;
      }

      if ((count & 1048576) != 0) {
         list3 = CollectionsKt.emptyList();
      }

      this(doubleVal, flag, doubleVal2, doubleVal3, list, list2, flag2, flag3, idx, doubleVal4, index, flag4, doubleVal5, flag5, offset, step, cursor, doubleVal6, doubleVal7, longVal, list3);
   }

   public final double getPace() {
      return this.pace;
   }

   public final boolean isWalking() {
      return this.walking;
   }

   public final double getYawStep() {
      return this.yawStep;
   }

   public final double getYawSpread() {
      return this.yawSpread;
   }

   public final List getVerticals() {
      return this.verticals;
   }

   public final List getNearVerticals() {
      return this.nearVerticals;
   }

   public final boolean isNearStanding() {
      return this.nearStanding;
   }

   public final boolean isJumpFirst() {
      return this.jumpFirst;
   }

   public final int getPathCells() {
      return this.pathCells;
   }

   public final double getMinAhead() {
      return this.minAhead;
   }

   public final int getNear() {
      return this.near;
   }

   public final boolean isSecond() {
      return this.second;
   }

   public final double getMaxFall() {
      return this.maxFall;
   }

   public final boolean isRobust() {
      return this.robust;
   }

   public final int getRobustTries() {
      return this.robustTries;
   }

   public final int getShortcutMisses() {
      return this.shortcutMisses;
   }

   public final int getLeapOnlyMisses() {
      return this.leapOnlyMisses;
   }

   public final double getMinSaving() {
      return this.minSaving;
   }

   public final double getMinShare() {
      return this.minShare;
   }

   public final long getCooldownTicks() {
      return this.cooldownTicks;
   }

   public final List getSeedPaces() {
      return this.seedPaces;
   }

   @Override
   public String toString() {
      List seedPaces2 = this.seedPaces;
      long cooldownTicks2 = this.cooldownTicks;
      double minShare2 = this.minShare;
      double minSaving2 = this.minSaving;
      int leapOnlyMisses2 = this.leapOnlyMisses;
      int shortcutMisses2 = this.shortcutMisses;
      int robustTries2 = this.robustTries;
      boolean robust2 = this.robust;
      double maxFall2 = this.maxFall;
      boolean second2 = this.second;
      int near2 = this.near;
      double minAhead2 = this.minAhead;
      int pathCells2 = this.pathCells;
      boolean jumpFirst2 = this.jumpFirst;
      boolean nearStanding2 = this.nearStanding;
      List nearVerticals2 = this.nearVerticals;
      List verticals2 = this.verticals;
      double yawSpread2 = this.yawSpread;
      double yawStep2 = this.yawStep;
      boolean walking2 = this.walking;
      double pace2 = this.pace;
      return "LeapSettings(pace="
         + pace2
         + ", walking="
         + walking2
         + ", yawStep="
         + yawStep2
         + ", yawSpread="
         + yawSpread2
         + ", verticals="
         + verticals2
         + ", nearVerticals="
         + nearVerticals2
         + ", nearStanding="
         + nearStanding2
         + ", jumpFirst="
         + jumpFirst2
         + ", pathCells="
         + pathCells2
         + ", minAhead="
         + minAhead2
         + ", near="
         + near2
         + ", second="
         + second2
         + ", maxFall="
         + maxFall2
         + ", robust="
         + robust2
         + ", robustTries="
         + robustTries2
         + ", shortcutMisses="
         + shortcutMisses2
         + ", leapOnlyMisses="
         + leapOnlyMisses2
         + ", minSaving="
         + minSaving2
         + ", minShare="
         + minShare2
         + ", cooldownTicks="
         + cooldownTicks2
         + ", seedPaces="
         + seedPaces2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.pace);
      idx = idx * 31 + Boolean.hashCode(this.walking);
      idx = idx * 31 + Double.hashCode(this.yawStep);
      idx = idx * 31 + Double.hashCode(this.yawSpread);
      idx = idx * 31 + this.verticals.hashCode();
      idx = idx * 31 + this.nearVerticals.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.nearStanding);
      idx = idx * 31 + Boolean.hashCode(this.jumpFirst);
      idx = idx * 31 + Integer.hashCode(this.pathCells);
      idx = idx * 31 + Double.hashCode(this.minAhead);
      idx = idx * 31 + Integer.hashCode(this.near);
      idx = idx * 31 + Boolean.hashCode(this.second);
      idx = idx * 31 + Double.hashCode(this.maxFall);
      idx = idx * 31 + Boolean.hashCode(this.robust);
      idx = idx * 31 + Integer.hashCode(this.robustTries);
      idx = idx * 31 + Integer.hashCode(this.shortcutMisses);
      idx = idx * 31 + Integer.hashCode(this.leapOnlyMisses);
      idx = idx * 31 + Double.hashCode(this.minSaving);
      idx = idx * 31 + Double.hashCode(this.minShare);
      idx = idx * 31 + Long.hashCode(this.cooldownTicks);
      return idx * 31 + this.seedPaces.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LeapSettings)) {
         return false;
      } else {
         LeapSettings leapSettings = (LeapSettings)other;
         if (Double.compare(this.pace, leapSettings.pace) != 0) {
            return false;
         } else if (this.walking != leapSettings.walking) {
            return false;
         } else if (Double.compare(this.yawStep, leapSettings.yawStep) != 0) {
            return false;
         } else if (Double.compare(this.yawSpread, leapSettings.yawSpread) != 0) {
            return false;
         } else if (!Objects.equals(this.verticals, leapSettings.verticals)) {
            return false;
         } else if (!Objects.equals(this.nearVerticals, leapSettings.nearVerticals)) {
            return false;
         } else if (this.nearStanding != leapSettings.nearStanding) {
            return false;
         } else if (this.jumpFirst != leapSettings.jumpFirst) {
            return false;
         } else if (this.pathCells != leapSettings.pathCells) {
            return false;
         } else if (Double.compare(this.minAhead, leapSettings.minAhead) != 0) {
            return false;
         } else if (this.near != leapSettings.near) {
            return false;
         } else if (this.second != leapSettings.second) {
            return false;
         } else if (Double.compare(this.maxFall, leapSettings.maxFall) != 0) {
            return false;
         } else if (this.robust != leapSettings.robust) {
            return false;
         } else if (this.robustTries != leapSettings.robustTries) {
            return false;
         } else if (this.shortcutMisses != leapSettings.shortcutMisses) {
            return false;
         } else if (this.leapOnlyMisses != leapSettings.leapOnlyMisses) {
            return false;
         } else if (Double.compare(this.minSaving, leapSettings.minSaving) != 0) {
            return false;
         } else if (Double.compare(this.minShare, leapSettings.minShare) != 0) {
            return false;
         } else {
            return !(this.cooldownTicks != leapSettings.cooldownTicks) && (Objects.equals(this.seedPaces, leapSettings.seedPaces));
         }
      }
   }


   public LeapSettings(double doubleVal, boolean flag) {
      this(doubleVal, flag, 0.0, 0.0, (java.util.List) null, (java.util.List) null, false, false, 0, 0.0, 0, false, 0.0, false, 0, 0, 0, 0.0, 0.0, 0L, (java.util.List) null, 2097148, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
