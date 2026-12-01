package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
public interface CruxMilestoneGoal {
   public static final class Upgrade implements CruxMilestoneGoal {
      public final CruxAccessoryTier to;

      public Upgrade(CruxAccessoryTier to2) {
         this.to = to2;
      }

      public final CruxAccessoryTier getTo() {
         return this.to;
      }

      @Override
      public String toString() {
         return "Upgrade(to=" + this.to + ")";
      }

      @Override
      public int hashCode() {
         return this.to.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CruxMilestoneGoal.Upgrade)) {
            return false;
         } else {
            CruxMilestoneGoal.Upgrade upgrade = (CruxMilestoneGoal.Upgrade)other;
            return this.to == upgrade.to;
         }
      }
   }

   public static final class Refill implements CruxMilestoneGoal {
      public static final CruxMilestoneGoal.Refill INSTANCE = new CruxMilestoneGoal.Refill();

      @Override
      public String toString() {
         return "Refill";
      }

      @Override
      public int hashCode() {
         return 923880720;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof CruxMilestoneGoal.Refill);
      }
   }

   public static final class Hunt implements CruxMilestoneGoal {
      public final RiftCruxMobType mob;
      public final String reason;
      public final Integer goal;

      public Hunt(RiftCruxMobType mob2, String reason2, Integer goal2) {
         this.mob = mob2;
         this.reason = reason2;
         this.goal = goal2;
      }

      public Hunt(RiftCruxMobType riftCruxMobType, String str, Integer intVal, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 4) != 0) {
            intVal = null;
         }

         this(riftCruxMobType, str, intVal);
      }

      public final RiftCruxMobType getMob() {
         return this.mob;
      }

      public final String getReason() {
         return this.reason;
      }

      public final Integer getGoal() {
         return this.goal;
      }

      @Override
      public String toString() {
         Integer goal2 = this.goal;
         String reason2 = this.reason;
         RiftCruxMobType mob2 = this.mob;
         return "Hunt(mob=" + mob2 + ", reason=" + reason2 + ", goal=" + goal2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.mob.hashCode();
         idx = idx * 31 + this.reason.hashCode();
         return idx * 31 + (this.goal == null ? 0 : this.goal.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CruxMilestoneGoal.Hunt)) {
            return false;
         } else {
            CruxMilestoneGoal.Hunt hunt = (CruxMilestoneGoal.Hunt)other;
            if (this.mob != hunt.mob) {
               return false;
            } else {
               return (Objects.equals(this.reason, hunt.reason)) && (Objects.equals(this.goal, hunt.goal));
            }
         }
      }
   
      public Hunt(RiftCruxMobType riftCruxMobType, String str) {
         this(riftCruxMobType, str, (Integer) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class Stop implements CruxMilestoneGoal {
      public final String reason;

      public Stop(String reason2) {
         this.reason = reason2;
      }

      public final String getReason() {
         return this.reason;
      }

      @Override
      public String toString() {
         return "Stop(reason=" + this.reason + ")";
      }

      @Override
      public int hashCode() {
         return this.reason.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CruxMilestoneGoal.Stop)) {
            return false;
         } else {
            CruxMilestoneGoal.Stop stop = (CruxMilestoneGoal.Stop)other;
            return Objects.equals(this.reason, stop.reason);
         }
      }
   }
}
