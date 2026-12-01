package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.combat.core.CombatStrategy;
public final class CruxCombat {
   public final Integer slot;
   public final CombatStrategy weapon;
   public final boolean noWalking;
   public final List blacklistedAreas;

   public CruxCombat(Integer slot2, CombatStrategy weapon2, boolean noWalking2, List blacklistedAreas2) {
      this.slot = slot2;
      this.weapon = weapon2;
      this.noWalking = noWalking2;
      this.blacklistedAreas = blacklistedAreas2;
   }

   public CruxCombat(Integer intVal, CombatStrategy combatStrategy, boolean flag, List list, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         intVal = null;
      }

      if ((idx & 2) != 0) {
         combatStrategy = null;
      }

      if ((idx & 4) != 0) {
         flag = false;
      }

      if ((idx & 8) != 0) {
         list = CollectionsKt.emptyList();
      }

      this(intVal, combatStrategy, flag, list);
   }

   public final Integer getSlot() {
      return this.slot;
   }

   public final CombatStrategy getWeapon() {
      return this.weapon;
   }

   public final boolean isNoWalking() {
      return this.noWalking;
   }

   public final List getBlacklistedAreas() {
      return this.blacklistedAreas;
   }

   @Override
   public String toString() {
      List blacklistedAreas2 = this.blacklistedAreas;
      boolean noWalking2 = this.noWalking;
      CombatStrategy weapon2 = this.weapon;
      Integer slot2 = this.slot;
      return "CruxCombat(slot=" + slot2 + ", weapon=" + weapon2 + ", noWalking=" + noWalking2 + ", blacklistedAreas=" + blacklistedAreas2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.slot == null ? 0 : this.slot.hashCode();
      idx = idx * 31 + (this.weapon == null ? 0 : this.weapon.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.noWalking);
      return idx * 31 + this.blacklistedAreas.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CruxCombat)) {
         return false;
      } else {
         CruxCombat cruxCombat = (CruxCombat)other;
         if (!Objects.equals(this.slot, cruxCombat.slot)) {
            return false;
         } else if (!Objects.equals(this.weapon, cruxCombat.weapon)) {
            return false;
         } else {
            return !(this.noWalking != cruxCombat.noWalking) && (Objects.equals(this.blacklistedAreas, cruxCombat.blacklistedAreas));
         }
      }
   }

   public CruxCombat() {
      this(null, null, false, null, 15, null);
   }

   public CruxCombat(Integer intVal, CombatStrategy combatStrategy) {
      this(intVal, combatStrategy, false, (java.util.List) null, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
