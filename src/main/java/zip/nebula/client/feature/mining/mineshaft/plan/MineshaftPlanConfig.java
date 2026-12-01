package zip.nebula.client.feature.mining.mineshaft.plan;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
public final class MineshaftPlanConfig {
   public final Map mineAtLapis;
   public final boolean clearWhenNotMining;
   public final int killsBeforeMining;
   public final boolean killLittlefoot;
   public final Set keyCorpseFamilies;
   public final int leaveAtCold;
   public final boolean emergencyWarp;
   public final boolean runVanguard;
   public final boolean mineFossils;
   public final List buffs;

   public MineshaftPlanConfig(Map mineAtLapis2, boolean clearWhenNotMining2, int killsBeforeMining2, boolean killLittlefoot2, Set keyCorpseFamilies2, int leaveAtCold2, boolean emergencyWarp2, boolean runVanguard2, boolean mineFossils2, List buffs2) {
      this.mineAtLapis = mineAtLapis2;
      this.clearWhenNotMining = clearWhenNotMining2;
      this.killsBeforeMining = killsBeforeMining2;
      this.killLittlefoot = killLittlefoot2;
      this.keyCorpseFamilies = keyCorpseFamilies2;
      this.leaveAtCold = leaveAtCold2;
      this.emergencyWarp = emergencyWarp2;
      this.runVanguard = runVanguard2;
      this.mineFossils = mineFossils2;
      this.buffs = buffs2;
   }

   public final Map getMineAtLapis() {
      return this.mineAtLapis;
   }

   public final boolean isClearWhenNotMining() {
      return this.clearWhenNotMining;
   }

   public final int getKillsBeforeMining() {
      return this.killsBeforeMining;
   }

   public final boolean isKillLittlefoot() {
      return this.killLittlefoot;
   }

   public final Set getKeyCorpseFamilies() {
      return this.keyCorpseFamilies;
   }

   public final int getLeaveAtCold() {
      return this.leaveAtCold;
   }

   public final boolean isEmergencyWarp() {
      return this.emergencyWarp;
   }

   public final boolean isRunVanguard() {
      return this.runVanguard;
   }

   public final boolean isMineFossils() {
      return this.mineFossils;
   }

   public final List getBuffs() {
      return this.buffs;
   }

   @Override
   public String toString() {
      List buffs2 = this.buffs;
      boolean mineFossils2 = this.mineFossils;
      boolean runVanguard2 = this.runVanguard;
      boolean emergencyWarp2 = this.emergencyWarp;
      int leaveAtCold2 = this.leaveAtCold;
      Set keyCorpseFamilies2 = this.keyCorpseFamilies;
      boolean killLittlefoot2 = this.killLittlefoot;
      int killsBeforeMining2 = this.killsBeforeMining;
      boolean clearWhenNotMining2 = this.clearWhenNotMining;
      Map mineAtLapis2 = this.mineAtLapis;
      return "PlanConfig(mineAtLapis="
         + mineAtLapis2
         + ", clearWhenNotMining="
         + clearWhenNotMining2
         + ", killsBeforeMining="
         + killsBeforeMining2
         + ", killLittlefoot="
         + killLittlefoot2
         + ", keyCorpseFamilies="
         + keyCorpseFamilies2
         + ", leaveAtCold="
         + leaveAtCold2
         + ", emergencyWarp="
         + emergencyWarp2
         + ", runVanguard="
         + runVanguard2
         + ", mineFossils="
         + mineFossils2
         + ", buffs="
         + buffs2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.mineAtLapis.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.clearWhenNotMining);
      idx = idx * 31 + Integer.hashCode(this.killsBeforeMining);
      idx = idx * 31 + Boolean.hashCode(this.killLittlefoot);
      idx = idx * 31 + this.keyCorpseFamilies.hashCode();
      idx = idx * 31 + Integer.hashCode(this.leaveAtCold);
      idx = idx * 31 + Boolean.hashCode(this.emergencyWarp);
      idx = idx * 31 + Boolean.hashCode(this.runVanguard);
      idx = idx * 31 + Boolean.hashCode(this.mineFossils);
      return idx * 31 + this.buffs.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MineshaftPlanConfig)) {
         return false;
      } else {
         MineshaftPlanConfig mineshaftPlanConfig = (MineshaftPlanConfig)other;
         if (!Objects.equals(this.mineAtLapis, mineshaftPlanConfig.mineAtLapis)) {
            return false;
         } else if (this.clearWhenNotMining != mineshaftPlanConfig.clearWhenNotMining) {
            return false;
         } else if (this.killsBeforeMining != mineshaftPlanConfig.killsBeforeMining) {
            return false;
         } else if (this.killLittlefoot != mineshaftPlanConfig.killLittlefoot) {
            return false;
         } else if (!Objects.equals(this.keyCorpseFamilies, mineshaftPlanConfig.keyCorpseFamilies)) {
            return false;
         } else if (this.leaveAtCold != mineshaftPlanConfig.leaveAtCold) {
            return false;
         } else if (this.emergencyWarp != mineshaftPlanConfig.emergencyWarp) {
            return false;
         } else if (this.runVanguard != mineshaftPlanConfig.runVanguard) {
            return false;
         } else {
            return !(this.mineFossils != mineshaftPlanConfig.mineFossils) && (Objects.equals(this.buffs, mineshaftPlanConfig.buffs));
         }
      }
   }
}
