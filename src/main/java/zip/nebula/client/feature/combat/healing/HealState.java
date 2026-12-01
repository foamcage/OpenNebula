package zip.nebula.client.feature.combat.healing;

import java.util.List;
import java.util.Objects;
import zip.nebula.client.feature.slayer.core.HotbarHeal;
public final class HealState {
   public final double health;
   public final int maxHealth;
   public final Integer vitality;
   public final boolean healing;
   public final List heals;

   public static HealState copyWithDefaults(HealState healState, double doubleVal, int idx, Integer intVal, boolean flag, List list, int index, Object obj) {
      if ((index & 1) != 0) {
         doubleVal = healState.health;
      }

      if ((index & 2) != 0) {
         idx = healState.maxHealth;
      }

      if ((index & 4) != 0) {
         intVal = healState.vitality;
      }

      if ((index & 8) != 0) {
         flag = healState.healing;
      }

      if ((index & 16) != 0) {
         list = healState.heals;
      }

      return healState.copy(doubleVal, idx, intVal, flag, list);
   }

   public final int getMaxHealth() {
      return this.maxHealth;
   }

   public final double getHealth() {
      return this.health;
   }

   public final boolean isHealing() {
      return this.healing;
   }

   public final HealState copy(double doubleVal, int idx, Integer intVal, boolean flag, List list) {
      return new HealState(doubleVal, idx, intVal, flag, list);
   }

   public final List getHeals() {
      return this.heals;
   }

   public final HealState applyHealAction(HotbarHeal hotbarHeal) {
      return this.vitality != null && this.maxHealth > 0
         ? copyWithDefaults(
            this,
            hotbarHeal.isInstant() ? Math.min(1.0, this.health + (double)hotbarHeal.getTotal() / (double)this.maxHealth) : this.health,
            0,
            this.vitality - hotbarHeal.getCost(),
            this.healing || !hotbarHeal.isInstant(),
            null,
            18,
            null
         )
         : null;
   }

   public HealState(double health2, int maxHealth2, Integer vitality2, boolean healing2, List heals2) {
      this.health = health2;
      this.maxHealth = maxHealth2;
      this.vitality = vitality2;
      this.healing = healing2;
      this.heals = heals2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HealState)) {
         return false;
      } else {
         HealState healState = (HealState)other;
         if (Double.compare(this.health, healState.health) != 0) {
            return false;
         } else if (this.maxHealth != healState.maxHealth) {
            return false;
         } else if (!Objects.equals(this.vitality, healState.vitality)) {
            return false;
         } else {
            return !(this.healing != healState.healing) && (Objects.equals(this.heals, healState.heals));
         }
      }
   }

   @Override
   public String toString() {
      List heals2 = this.heals;
      boolean healing2 = this.healing;
      Integer vitality2 = this.vitality;
      int maxHealth2 = this.maxHealth;
      double health2 = this.health;
      return "HealState(health=" + health2 + ", maxHealth=" + maxHealth2 + ", vitality=" + vitality2 + ", healing=" + healing2 + ", heals=" + heals2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.health);
      idx = idx * 31 + Integer.hashCode(this.maxHealth);
      idx = idx * 31 + (this.vitality == null ? 0 : this.vitality.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.healing);
      return idx * 31 + this.heals.hashCode();
   }

   public final Integer getVitality() {
      return this.vitality;
   }
}
