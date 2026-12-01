package zip.nebula.client.feature.combat.healing;

import kotlin.jvm.internal.DefaultConstructorMarker;

public final class HealingPolicy {
   public final double healBelow;
   public final double emergencyBelow;
   public final int vitalityReserve;
   public final AutoHealPolicy witherShield;

   public static HealingPolicy copyWithDefaults(HealingPolicy healingPolicy, double doubleVal, double doubleVal2, int idx, AutoHealPolicy autoHealPolicy, int index, Object obj) {
      if ((index & 1) != 0) {
         doubleVal = healingPolicy.healBelow;
      }

      if ((index & 2) != 0) {
         doubleVal2 = healingPolicy.emergencyBelow;
      }

      if ((index & 4) != 0) {
         idx = healingPolicy.vitalityReserve;
      }

      if ((index & 8) != 0) {
         autoHealPolicy = healingPolicy.witherShield;
      }

      return healingPolicy.copy(doubleVal, doubleVal2, idx, autoHealPolicy);
   }

   public final int getVitalityReserve() {
      return this.vitalityReserve;
   }

   public final HealingPolicy copy(double doubleVal, double doubleVal2, int idx, AutoHealPolicy autoHealPolicy) {
      return new HealingPolicy(doubleVal, doubleVal2, idx, autoHealPolicy);
   }

   public HealingPolicy(double healBelow2, double emergencyBelow2, int vitalityReserve2, AutoHealPolicy witherShield2) {
      this.healBelow = healBelow2;
      this.emergencyBelow = emergencyBelow2;
      this.vitalityReserve = vitalityReserve2;
      this.witherShield = witherShield2;
   }

   public HealingPolicy(double doubleVal, double doubleVal2, int idx, AutoHealPolicy autoHealPolicy, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 4) != 0) {
         idx = 0;
      }

      if ((index & 8) != 0) {
         autoHealPolicy = AutoHealPolicy.OFF;
      }

      this(doubleVal, doubleVal2, idx, autoHealPolicy);
   }

   static {
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HealingPolicy)) {
         return false;
      } else {
         HealingPolicy healingPolicy = (HealingPolicy)other;
         if (Double.compare(this.healBelow, healingPolicy.healBelow) != 0) {
            return false;
         } else if (Double.compare(this.emergencyBelow, healingPolicy.emergencyBelow) != 0) {
            return false;
         } else {
            return !(this.vitalityReserve != healingPolicy.vitalityReserve) && (this.witherShield == healingPolicy.witherShield);
         }
      }
   }

   @Override
   public String toString() {
      AutoHealPolicy witherShield2 = this.witherShield;
      int vitalityReserve2 = this.vitalityReserve;
      double emergencyBelow2 = this.emergencyBelow;
      double healBelow2 = this.healBelow;
      return "HealingPolicy(healBelow=" + healBelow2 + ", emergencyBelow=" + emergencyBelow2 + ", vitalityReserve=" + vitalityReserve2 + ", witherShield=" + witherShield2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.healBelow);
      idx = idx * 31 + Double.hashCode(this.emergencyBelow);
      idx = idx * 31 + Integer.hashCode(this.vitalityReserve);
      return idx * 31 + this.witherShield.hashCode();
   }



   public final double getEmergencyBelow() {
      return this.emergencyBelow;
   }

   public final AutoHealPolicy getWitherShield() {
      return this.witherShield;
   }

   public final double getHealBelow() {
      return this.healBelow;
   }

   public HealingPolicy(double doubleVal, double doubleVal2, AutoHealPolicy autoHealPolicy) {
      this(doubleVal, doubleVal2, 0, autoHealPolicy, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HealingPolicy(double doubleVal, double doubleVal2) {
      this(doubleVal, doubleVal2, 0, (AutoHealPolicy) null, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
