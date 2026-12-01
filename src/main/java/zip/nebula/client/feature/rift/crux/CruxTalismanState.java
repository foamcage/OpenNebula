package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class CruxTalismanState {
   public final CruxAccessoryTier tier;
   public final List progress;
   public boolean enabled;
   @JvmField
   public static final int STABILITY_FLAGS = 8;

   public CruxTalismanState(CruxAccessoryTier cruxAccessoryTier, List list) {
      CruxTalismanState cruxTalismanState;
      boolean flag;
      label33: {
         /* implicit super(); */
         this.tier = cruxAccessoryTier;
         this.progress = list;
         cruxTalismanState = this;
         if (this.tier == CruxAccessoryTier.STARSTONE && this.progress.size() == RiftCruxMobType.getEntries().size()) {
            Iterable progress2 = this.progress;
            boolean matched;
            if (progress2 instanceof Collection && ((Collection)progress2).isEmpty()) {
               matched = true;
            } else {
               Iterator it = progress2.iterator();

               matched = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  CruxProgress cruxProgress = (CruxProgress)obj;
                  if (!cruxProgress.isMaxed()) {
                     matched = false;
                     break;
                  }
               }
            }

            boolean matched2 = matched;
            cruxTalismanState = this;
            if (matched2) {
               flag = true;
               break label33;
            }
         }

         flag = false;
      }

      cruxTalismanState.enabled = flag;
   }

   public final CruxAccessoryTier getTier() {
      return this.tier;
   }

   public final List getProgress() {
      return this.progress;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final CruxProgress resolveMAXED(RiftCruxMobType riftCruxMobType) {
      Iterable progress2 = this.progress;
      Iterator it = progress2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            CruxProgress cruxProgress = (CruxProgress)item;
            if (cruxProgress.getMob() != riftCruxMobType) {
               continue;
            }

            obj = item;
            break;
         }

      return (CruxProgress)obj;
   }

   @Override
   public String toString() {
      return "TalismanState(tier=" + this.tier + ", progress=" + this.progress + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.tier.hashCode();
      return idx * 31 + this.progress.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CruxTalismanState)) {
         return false;
      } else {
         CruxTalismanState cruxTalismanState = (CruxTalismanState)other;
         return !(this.tier != cruxTalismanState.tier) && (Objects.equals(this.progress, cruxTalismanState.progress));
      }
   }
}
