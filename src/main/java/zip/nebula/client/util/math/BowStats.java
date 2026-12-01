package zip.nebula.client.util.math;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.combat.BowVelocityLearner;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
public final class BowStats {
   public static final BowStats.Companion COMPANION = new BowStats.Companion(null);
   public final double speed;
   public final double scatter;
   public final BowStats.SideArrows sideArrows;
   public static final int COUNT = 8;
   public static final BowStats INSTANCE = new BowStats(0.0, 0.0, null, 7, null);
   public static final Map lookupMap;

   public final double getSpeed() {
      return this.speed;
   }

   public final BowStats copy(double doubleVal, double doubleVal2, BowStats.SideArrows sideArrows2) {
      return new BowStats(doubleVal, doubleVal2, sideArrows2);
   }

   public final BowStats.SideArrows getSideArrows() {
      return this.sideArrows;
   }

   public BowStats() {
      this(0.0, 0.0, null, 7, null);
   }

   public BowStats(double speed2, double scatter2, BowStats.SideArrows sideArrows2) {
      this.speed = speed2;
      this.scatter = scatter2;
      this.sideArrows = sideArrows2;
   }

   public BowStats(double doubleVal, double doubleVal2, BowStats.SideArrows sideArrows2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         doubleVal = 3.0;
      }

      if ((idx & 2) != 0) {
         doubleVal2 = 0.5;
      }

      if ((idx & 4) != 0) {
         sideArrows2 = null;
      }

      this(doubleVal, doubleVal2, sideArrows2);
   }

   static {
      Pair[] pairs = new Pair[2];
      Float[] floatVals = new Float[]{-5.5F, 5.5F};
      pairs[0] = TuplesKt.to("TERMINATOR", new BowStats(new BowStats.SideArrows(CollectionsKt.listOf(floatVals), 0, 0.0, 0.0, 14, null)));
      pairs[1] = TuplesKt.to("BERBERIS_BLOWGUN", new BowStats(2.7));
      lookupMap = MapsKt.mapOf(pairs);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BowStats)) {
         return false;
      } else {
         BowStats bowStats = (BowStats)other;
         if (Double.compare(this.speed, bowStats.speed) != 0) {
            return false;
         } else {
            return !(Double.compare(this.scatter, bowStats.scatter) != 0) && (Objects.equals(this.sideArrows, bowStats.sideArrows));
         }
      }
   }

   @Override
   public String toString() {
      BowStats.SideArrows sideArrows2 = this.sideArrows;
      double scatter2 = this.scatter;
      double speed2 = this.speed;
      return "BowStats(speed=" + speed2 + ", scatter=" + scatter2 + ", sideArrows=" + sideArrows2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.speed);
      idx = idx * 31 + Double.hashCode(this.scatter);
      return idx * 31 + (this.sideArrows == null ? 0 : this.sideArrows.hashCode());
   }

   public static final BowStats getINSTANCE() {
      return INSTANCE;
   }

   public final double getScatter() {
      return this.scatter;
   }

   public static final Map getLookupMap() {
      return lookupMap;
   }

   public static BowStats copyWithDefaults(BowStats bowStats, double doubleVal, double doubleVal2, BowStats.SideArrows sideArrows2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = bowStats.speed;
      }

      if ((idx & 2) != 0) {
         doubleVal2 = bowStats.scatter;
      }

      if ((idx & 4) != 0) {
         sideArrows2 = bowStats.sideArrows;
      }

      return bowStats.copy(doubleVal, doubleVal2, sideArrows2);
   }

   public static final class Companion {
      public Companion() {
      }

      public final BowStats getBowStats() {
         return BowStats.getINSTANCE();
      }

      public final boolean canHandleLabel(String str) {
         return BowStats.getLookupMap().containsKey(str);
      }

      public final BowStats resolveBowStatsForLabel(String str) {
         BowStats bowStats = (BowStats)BowStats.getLookupMap().get(str);
         BowStats bowStats2 = bowStats;
         if (bowStats == null) {
            bowStats2 = this.getBowStats();
         }

         BowStats bowStats3 = bowStats2;
         Double recentArrowSpeed = BowVelocityLearner.INSTANCE.getRecentArrowSpeed(str);
         BowStats.SideArrows sideArrows2 = bowStats == null ? BowVelocityLearner.INSTANCE.getLearnedProfile(str) : null;
         if (recentArrowSpeed == null && sideArrows2 == null) {
            return bowStats3;
         } else {
            double value = recentArrowSpeed != null ? recentArrowSpeed : bowStats3.getSpeed();
            BowStats.SideArrows sideArrows3 = sideArrows2;
            if (sideArrows2 == null) {
               sideArrows3 = bowStats3.getSideArrows();
            }

            return BowStats.copyWithDefaults(bowStats3, value, 0.0, sideArrows3, 2, null);
         }
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public static final class SideArrows {
      public final List yaws;
      public final int delay;
      public final double drop;
      public final double margin;
      public static final int COUNT = 8;

      public final List getYaws() {
         return this.yaws;
      }

      public final int getDelay() {
         return this.delay;
      }

      public SideArrows(List yaws2, int delay2, double drop2, double margin2) {
         this.yaws = yaws2;
         this.delay = delay2;
         this.drop = drop2;
         this.margin = margin2;
      }

      public SideArrows(List list, int idx, double doubleVal, double doubleVal2, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 2) != 0) {
            idx = 1;
         }

         if ((index & 4) != 0) {
            doubleVal = 0.5;
         }

         if ((index & 8) != 0) {
            doubleVal2 = 0.3;
         }

         this(list, idx, doubleVal, doubleVal2);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BowStats.SideArrows)) {
            return false;
         } else {
            BowStats.SideArrows sideArrows2 = (BowStats.SideArrows)other;
            if (!Objects.equals(this.yaws, sideArrows2.yaws)) {
               return false;
            } else if (this.delay != sideArrows2.delay) {
               return false;
            } else {
               return !(Double.compare(this.drop, sideArrows2.drop) != 0) && (Double.compare(this.margin, sideArrows2.margin) == 0);
            }
         }
      }

      @Override
      public String toString() {
         double margin2 = this.margin;
         double drop2 = this.drop;
         int delay2 = this.delay;
         List yaws2 = this.yaws;
         return "SideArrows(yaws=" + yaws2 + ", delay=" + delay2 + ", drop=" + drop2 + ", margin=" + margin2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.yaws.hashCode();
         idx = idx * 31 + Integer.hashCode(this.delay);
         idx = idx * 31 + Double.hashCode(this.drop);
         return idx * 31 + Double.hashCode(this.margin);
      }

      public final double getMargin() {
         return this.margin;
      }

      public final double getDrop() {
         return this.drop;
      }
   
      public SideArrows(java.util.List list) {
         this(list, 0, 0.0, 0.0, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public BowStats(BowStats.SideArrows sideArrows2) {
      this(0.0, 0.0, sideArrows2, 3, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public BowStats(double doubleVal) {
      this(doubleVal, 0.0, (BowStats.SideArrows) null, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
