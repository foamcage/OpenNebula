package zip.nebula.client.util.pathfinding.search;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.internal.DefaultConstructorMarker;

public final class PlanMix {
   public static final PlanMix.Companion COMPANION = new PlanMix.Companion(null);
   public final float walk;
   public final float fly;
   public final float etherwarp;
   public final float aotv;
   public static final PlanMix INSTANCE = new PlanMix(0.0F, 0.0F, 0.0F, 0.0F);

   public PlanMix(float walk2, float fly2, float etherwarp2, float aotv2) {
      this.walk = walk2;
      this.fly = fly2;
      this.etherwarp = etherwarp2;
      this.aotv = aotv2;
   }

   public final float getWalk() {
      return this.walk;
   }

   public final float getFly() {
      return this.fly;
   }

   public final float getEtherwarp() {
      return this.etherwarp;
   }

   public final float getAotv() {
      return this.aotv;
   }

   @Override
   public String toString() {
      float aotv2 = this.aotv;
      float etherwarp2 = this.etherwarp;
      float fly2 = this.fly;
      float walk2 = this.walk;
      return "PlanMix(walk=" + walk2 + ", fly=" + fly2 + ", etherwarp=" + etherwarp2 + ", aotv=" + aotv2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.walk);
      idx = idx * 31 + Float.hashCode(this.fly);
      idx = idx * 31 + Float.hashCode(this.etherwarp);
      return idx * 31 + Float.hashCode(this.aotv);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PlanMix)) {
         return false;
      } else {
         PlanMix planMix = (PlanMix)other;
         if (Float.compare(this.walk, planMix.walk) != 0) {
            return false;
         } else if (Float.compare(this.fly, planMix.fly) != 0) {
            return false;
         } else {
            return !(Float.compare(this.etherwarp, planMix.etherwarp) != 0) && (Float.compare(this.aotv, planMix.aotv) == 0);
         }
      }
   }

   public static final PlanMix getINSTANCE() {
      return INSTANCE;
   }

   public static final class Companion {
      public Companion() {
      }

      public final PlanMix getPlanMix() {
         return PlanMix.getINSTANCE();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
