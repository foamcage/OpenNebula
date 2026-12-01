package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.ranges.RangesKt;

public final class CruxProgress {
   public final RiftCruxMobType mob;
   public final int milestone;
   public final int kills;
   public final int goal;
   public final boolean maxed;
   public final int count;
   public final String text;

   public CruxProgress(RiftCruxMobType mob2, int milestone2, int kills2, int goal2, boolean maxed2) {
      this.mob = mob2;
      this.milestone = milestone2;
      this.kills = kills2;
      this.goal = goal2;
      this.maxed = maxed2;
      this.count = this.maxed ? 0 : RangesKt.coerceAtLeast(this.goal - this.kills, 0);
      this.text = this.maxed ? "MAXED" : this.kills + "/" + this.goal;
   }

   public final RiftCruxMobType getMob() {
      return this.mob;
   }

   public final int getKills() {
      return this.kills;
   }

   public final int getGoal() {
      return this.goal;
   }

   public final boolean isMaxed() {
      return this.maxed;
   }

   public final int getCount() {
      return this.count;
   }

   public final String getText() {
      return this.text;
   }

   @Override
   public String toString() {
      boolean maxed2 = this.maxed;
      int goal2 = this.goal;
      int kills2 = this.kills;
      int milestone2 = this.milestone;
      RiftCruxMobType mob2 = this.mob;
      return "CruxProgress(mob=" + mob2 + ", milestone=" + milestone2 + ", kills=" + kills2 + ", goal=" + goal2 + ", maxed=" + maxed2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.mob.hashCode();
      idx = idx * 31 + Integer.hashCode(this.milestone);
      idx = idx * 31 + Integer.hashCode(this.kills);
      idx = idx * 31 + Integer.hashCode(this.goal);
      return idx * 31 + Boolean.hashCode(this.maxed);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CruxProgress)) {
         return false;
      } else {
         CruxProgress cruxProgress = (CruxProgress)other;
         if (this.mob != cruxProgress.mob) {
            return false;
         } else if (this.milestone != cruxProgress.milestone) {
            return false;
         } else if (this.kills != cruxProgress.kills) {
            return false;
         } else {
            return !(this.goal != cruxProgress.goal) && (this.maxed == cruxProgress.maxed);
         }
      }
   }
}
