package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
public final class CruxPlanInput {
   public final boolean talismanMode;
   public final Set checked;
   public final Set unavailable;
   public final CruxTalismanState talisman;
   public final int riftTime;
   public final boolean canRefill;
   public final RiftCruxMobType current;
   public final Pair sticky;
   public final boolean autoUpgrade;
   public final Function1 inArea;
   public final Function1 cruxCount;
   public final Set timeLocked;
   @JvmField
   public static final int COUNTER = CruxTalismanState.STABILITY_FLAGS;

   public CruxPlanInput(
      boolean talismanMode2,
      Set checked2,
      Set unavailable2,
      CruxTalismanState talisman2,
      int riftTime2,
      boolean canRefill2,
      RiftCruxMobType current2,
      Pair sticky2,
      boolean autoUpgrade2,
      Function1 inArea2,
      Function1 cruxCount2,
      Set timeLocked2
   ) {
      this.talismanMode = talismanMode2;
      this.checked = checked2;
      this.unavailable = unavailable2;
      this.talisman = talisman2;
      this.riftTime = riftTime2;
      this.canRefill = canRefill2;
      this.current = current2;
      this.sticky = sticky2;
      this.autoUpgrade = autoUpgrade2;
      this.inArea = inArea2;
      this.cruxCount = cruxCount2;
      this.timeLocked = timeLocked2;
   }

   public final boolean isTalismanMode() {
      return this.talismanMode;
   }

   public final Set getChecked() {
      return this.checked;
   }

   public final Set getUnavailable() {
      return this.unavailable;
   }

   public final CruxTalismanState getTalisman() {
      return this.talisman;
   }

   public final int getRiftTime() {
      return this.riftTime;
   }

   public final boolean canRefill() {
      return this.canRefill;
   }

   public final RiftCruxMobType getCurrent() {
      return this.current;
   }

   public final Pair getSticky() {
      return this.sticky;
   }

   public final boolean isAutoUpgrade() {
      return this.autoUpgrade;
   }

   public final Function1 getInArea() {
      return this.inArea;
   }

   public final Function1 getCruxCount() {
      return this.cruxCount;
   }

   public final Set getTimeLocked() {
      return this.timeLocked;
   }

   public final CruxPlanInput copy(
      boolean flag,
      Set set,
      Set set2,
      CruxTalismanState cruxTalismanState,
      int idx,
      boolean flag2,
      RiftCruxMobType riftCruxMobType,
      Pair pair,
      boolean flag3,
      Function1 callback,
      Function1 callback2,
      Set set3
   ) {
      return new CruxPlanInput(flag, set, set2, cruxTalismanState, idx, flag2, riftCruxMobType, pair, flag3, callback, callback2, set3);
   }

   public static CruxPlanInput copyWithDefaults(
      CruxPlanInput cruxPlanInput,
      boolean flag,
      Set set,
      Set set2,
      CruxTalismanState cruxTalismanState,
      int idx,
      boolean flag2,
      RiftCruxMobType riftCruxMobType,
      Pair pair,
      boolean flag3,
      Function1 callback,
      Function1 callback2,
      Set set3,
      int index,
      Object obj
   ) {
      if ((index & 1) != 0) {
         flag = cruxPlanInput.talismanMode;
      }

      if ((index & 2) != 0) {
         set = cruxPlanInput.checked;
      }

      if ((index & 4) != 0) {
         set2 = cruxPlanInput.unavailable;
      }

      if ((index & 8) != 0) {
         cruxTalismanState = cruxPlanInput.talisman;
      }

      if ((index & 16) != 0) {
         idx = cruxPlanInput.riftTime;
      }

      if ((index & 32) != 0) {
         flag2 = cruxPlanInput.canRefill;
      }

      if ((index & 64) != 0) {
         riftCruxMobType = cruxPlanInput.current;
      }

      if ((index & 128) != 0) {
         pair = cruxPlanInput.sticky;
      }

      if ((index & 256) != 0) {
         flag3 = cruxPlanInput.autoUpgrade;
      }

      if ((index & 512) != 0) {
         callback = cruxPlanInput.inArea;
      }

      if ((index & 1024) != 0) {
         callback2 = cruxPlanInput.cruxCount;
      }

      if ((index & 2048) != 0) {
         set3 = cruxPlanInput.timeLocked;
      }

      return cruxPlanInput.copy(flag, set, set2, cruxTalismanState, idx, flag2, riftCruxMobType, pair, flag3, callback, callback2, set3);
   }

   @Override
   public String toString() {
      Set timeLocked2 = this.timeLocked;
      Function1 cruxCount2 = this.cruxCount;
      Function1 inArea2 = this.inArea;
      boolean autoUpgrade2 = this.autoUpgrade;
      Pair sticky2 = this.sticky;
      RiftCruxMobType current2 = this.current;
      boolean canRefill2 = this.canRefill;
      int riftTime2 = this.riftTime;
      CruxTalismanState talisman2 = this.talisman;
      Set unavailable2 = this.unavailable;
      Set checked2 = this.checked;
      boolean talismanMode2 = this.talismanMode;
      return "CruxPlanInput(talismanMode="
         + talismanMode2
         + ", checked="
         + checked2
         + ", unavailable="
         + unavailable2
         + ", talisman="
         + talisman2
         + ", riftTime="
         + riftTime2
         + ", canRefill="
         + canRefill2
         + ", current="
         + current2
         + ", sticky="
         + sticky2
         + ", autoUpgrade="
         + autoUpgrade2
         + ", inArea="
         + inArea2
         + ", cruxCount="
         + cruxCount2
         + ", timeLocked="
         + timeLocked2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Boolean.hashCode(this.talismanMode);
      idx = idx * 31 + this.checked.hashCode();
      idx = idx * 31 + this.unavailable.hashCode();
      idx = idx * 31 + (this.talisman == null ? 0 : this.talisman.hashCode());
      idx = idx * 31 + Integer.hashCode(this.riftTime);
      idx = idx * 31 + Boolean.hashCode(this.canRefill);
      idx = idx * 31 + (this.current == null ? 0 : this.current.hashCode());
      idx = idx * 31 + (this.sticky == null ? 0 : this.sticky.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.autoUpgrade);
      idx = idx * 31 + this.inArea.hashCode();
      idx = idx * 31 + this.cruxCount.hashCode();
      return idx * 31 + this.timeLocked.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CruxPlanInput)) {
         return false;
      } else {
         CruxPlanInput cruxPlanInput = (CruxPlanInput)other;
         if (this.talismanMode != cruxPlanInput.talismanMode) {
            return false;
         } else if (!Objects.equals(this.checked, cruxPlanInput.checked)) {
            return false;
         } else if (!Objects.equals(this.unavailable, cruxPlanInput.unavailable)) {
            return false;
         } else if (!Objects.equals(this.talisman, cruxPlanInput.talisman)) {
            return false;
         } else if (this.riftTime != cruxPlanInput.riftTime) {
            return false;
         } else if (this.canRefill != cruxPlanInput.canRefill) {
            return false;
         } else if (this.current != cruxPlanInput.current) {
            return false;
         } else if (!Objects.equals(this.sticky, cruxPlanInput.sticky)) {
            return false;
         } else if (this.autoUpgrade != cruxPlanInput.autoUpgrade) {
            return false;
         } else if (!Objects.equals(this.inArea, cruxPlanInput.inArea)) {
            return false;
         } else {
            return (Objects.equals(this.cruxCount, cruxPlanInput.cruxCount)) && (Objects.equals(this.timeLocked, cruxPlanInput.timeLocked));
         }
      }
   }
}
