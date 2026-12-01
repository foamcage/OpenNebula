package zip.nebula.client.feature.combat.crimson.rescue;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;

import zip.nebula.client.feature.combat.core.GuardState;
public final class RescueGuardTracker {
   public final int x;
   public final ArrayDeque y;
   public final LinkedHashMap z;
   public final HashSet yaw;
   public double threshold;
   public double activeThreshold;
   public double currentThreshold;
   public double primaryThreshold;
   public int counter;
   public GuardState guardState;
   public Integer count;
   public List items;
   public double secondaryThreshold;
   public final HashSet visitedSet;
   public final HashSet activeVisitedSet;

   public RescueGuardTracker(int x2, GuardState guardState2) {
      this.x = x2;
      this.y = new ArrayDeque();
      this.z = new LinkedHashMap();
      this.yaw = new HashSet();
      this.threshold = guardState2.getX();
      this.activeThreshold = guardState2.getX();
      this.currentThreshold = guardState2.getZ();
      this.primaryThreshold = guardState2.getZ();
      this.guardState = guardState2;
      this.items = CollectionsKt.emptyList();
      this.visitedSet = new HashSet();
      this.activeVisitedSet = new HashSet();
   }

   public final int getX() {
      return this.x;
   }

   public final GuardState getGuardState() {
      return this.guardState;
   }

   public final Integer getCount() {
      return this.count;
   }

   public final List getItems() {
      return this.items;
   }

   public final void setItems(List items2) {
      this.items = items2;
   }

   public final double getSecondaryThreshold() {
      return this.secondaryThreshold;
   }

   public final void setSecondaryThreshold(double secondaryThreshold2) {
      this.secondaryThreshold = secondaryThreshold2;
   }

   public final HashSet getVisitedSet() {
      return this.visitedSet;
   }

   public final HashSet getActiveVisitedSet() {
      return this.activeVisitedSet;
   }

   public final Collection getCollection() {
      return this.z.isEmpty() ? CollectionsKt.listOf(this.guardState) : this.z.values();
   }

   public final boolean shouldRescueGuard() {
      return this.activeThreshold - this.threshold > 0.75 || this.primaryThreshold - this.currentThreshold > 0.75;
   }

   public final boolean shouldRescueGuardNow() {
      return this.yaw.size() > 2;
   }

   public final void setGuardState(GuardState guardState2) {
      if (this.counter > 0) {
         this.updateRescueGuardNow();
      }

      this.guardState = guardState2;
      this.y.addLast(guardState2);
      if (this.y.size() > 3000) {
         this.y.removeFirst();
      }

      GuardState orNull = (GuardState)CollectionsKt.getOrNull(this.y, this.y.size() - 1 - 20);
      if (orNull != null) {
         GuardState guardState3 = orNull;
         this.handleGuardState(guardState3);
      }
   }

   private void handleGuardState(GuardState guardState2) {
      RescueGuardTracker.Pose pose = new RescueGuardTracker.Pose(
         MathKt.roundToInt(guardState2.getX() * (double)2),
         MathKt.roundToInt(guardState2.getY() * (double)2),
         MathKt.roundToInt(guardState2.getZ() * (double)2),
         Math.floorMod(MathKt.roundToInt(guardState2.getYaw() / 10.0F), 36)
      );
      if (this.z.putIfAbsent(pose, guardState2) == null) {
         this.yaw.add(pose.getYaw());
         this.threshold = Math.min(this.threshold, guardState2.getX());
         this.activeThreshold = Math.max(this.activeThreshold, guardState2.getX());
         this.currentThreshold = Math.min(this.currentThreshold, guardState2.getZ());
         this.primaryThreshold = Math.max(this.primaryThreshold, guardState2.getZ());
      }
   }

   public final void updateRescueGuard() {
      int idx = this.counter++;
   }

   private void updateRescueGuardNow() {
      Integer count2 = this.count;
      if (count2 != null && this.counter <= 2000 && this.y.size() >= count2) {
         int counter2 = this.counter;

         for (int i = 0; i < counter2; i++) {
            this.y.addLast(this.y.get(this.y.size() - count2));
         }

         while (this.y.size() > 3000) {
            this.y.removeFirst();
         }
      } else {
         this.y.clear();
         this.count = null;
      }

      this.counter = 0;
   }

   public final void resetRescueGuard() {
      this.y.clear();
      this.count = null;
   }

   public final void updateRescueGuardSafe() {
      if (this.shouldRescueGuard() || this.shouldRescueGuardNow()) {
         Iterable intRange = new IntRange(60, Math.min(700, this.y.size() - 160));
         Iterator it = intRange.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               int idx = ((Number)item).intValue();
               if (!this.canRescueGuard(idx)) {
                  continue;
               }

               obj = item;
               break;
            }

         this.count = (Integer)obj;
      }
   }

   private boolean canRescueGuard(int idx) {
      int index = 0;

      for (int i = 1; i < 161; i++) {
         GuardState guardState2 = (GuardState)this.y.get(this.y.size() - i);
         GuardState guardState3 = (GuardState)this.y.get(this.y.size() - i - idx);
         boolean flag = Math.abs(guardState2.getX() - guardState3.getX()) <= 0.5
            && Math.abs(guardState2.getY() - guardState3.getY()) <= 0.5
            && Math.abs(guardState2.getZ() - guardState3.getZ()) <= 0.5
            && (float)Math.abs(Math.floorMod(MathKt.roundToInt(guardState2.getYaw() - guardState3.getYaw()) + 180, 360) - 180) <= 20.0F;
         if (!flag) {
            if (++index > 16) {
               return false;
            }
         }
      }

      return true;
   }

   public final GuardState resolveGuardState(int idx) {
      if (!this.shouldRescueGuard() && !this.shouldRescueGuardNow()) {
         return this.guardState;
      } else if (this.count != null) {
         int count2 = this.count;
         int index = idx + this.counter;
         if (index <= 0) {
            return this.guardState;
         } else {
            int index2 = (index + count2 - 1) / count2 * count2 - index;
            return (GuardState)CollectionsKt.getOrNull(this.y, this.y.size() - 1 - index2);
         }
      } else {
         return null;
      }
   }

   public static final class Pose {
      public final int x;
      public final int y;
      public final int z;
      public final int yaw;

      public Pose(int x2, int y2, int z2, int yaw2) {
         this.x = x2;
         this.y = y2;
         this.z = z2;
         this.yaw = yaw2;
      }

      public final int getYaw() {
         return this.yaw;
      }

      @Override
      public String toString() {
         int yaw2 = this.yaw;
         int z2 = this.z;
         int y2 = this.y;
         int x2 = this.x;
         return "Pose(x=" + x2 + ", y=" + y2 + ", z=" + z2 + ", yaw=" + yaw2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.x);
         idx = idx * 31 + Integer.hashCode(this.y);
         idx = idx * 31 + Integer.hashCode(this.z);
         return idx * 31 + Integer.hashCode(this.yaw);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RescueGuardTracker.Pose)) {
            return false;
         } else {
            RescueGuardTracker.Pose pose = (RescueGuardTracker.Pose)other;
            if (this.x != pose.x) {
               return false;
            } else if (this.y != pose.y) {
               return false;
            } else {
               return !(this.z != pose.z) && (this.yaw == pose.yaw);
            }
         }
      }
   }

}
