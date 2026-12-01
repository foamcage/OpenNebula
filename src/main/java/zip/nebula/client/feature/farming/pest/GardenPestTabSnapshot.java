package zip.nebula.client.feature.farming.pest;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import java.util.Set;
import kotlin.jvm.JvmField;
public final class GardenPestTabSnapshot {
   public final Integer alive;
   public final Set plots;
   public final Boolean bonusActive;
   public final String spray;
   public final Boolean repellentActive;
   @JvmField
   public static final int COMPOSE_STABILITY;
   public static int guardToken;

   public GardenPestTabSnapshot(Integer alive2, Set plots2, Boolean bonusActive2, String spray2, Boolean repellentActive2) {
      this.alive = alive2;
      this.plots = plots2;
      this.bonusActive = bonusActive2;
      this.spray = spray2;
      this.repellentActive = repellentActive2;
   }

   public final Integer getAlive() {
      return this.alive;
   }

   public final Set getPlots() {
      return this.plots;
   }

   public final Boolean isBonusActive() {
      return this.bonusActive;
   }

   public final String getSpray() {
      return this.spray;
   }

   public final Boolean isRepellentActive() {
      return this.repellentActive;
   }

   @Override
   public String toString() {
      Boolean repellentActive2 = this.repellentActive;
      String spray2 = this.spray;
      Boolean bonusActive2 = this.bonusActive;
      Set plots2 = this.plots;
      Integer alive2 = this.alive;
      return "TabSnapshot(alive=" + alive2 + ", plots=" + plots2 + ", bonusActive=" + bonusActive2 + ", spray=" + spray2 + ", repellentActive=" + repellentActive2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.alive == null ? 0 : this.alive.hashCode();
      idx = idx * 31 + this.plots.hashCode();
      idx = idx * 31 + (this.bonusActive == null ? 0 : this.bonusActive.hashCode());
      idx = idx * 31 + (this.spray == null ? 0 : this.spray.hashCode());
      return idx * 31 + (this.repellentActive == null ? 0 : this.repellentActive.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof GardenPestTabSnapshot)) {
         return false;
      } else {
         GardenPestTabSnapshot gardenPestTabSnapshot = (GardenPestTabSnapshot)other;
         if (!Objects.equals(this.alive, gardenPestTabSnapshot.alive)) {
            return false;
         } else if (!Objects.equals(this.plots, gardenPestTabSnapshot.plots)) {
            return false;
         } else if (!Objects.equals(this.bonusActive, gardenPestTabSnapshot.bonusActive)) {
            return false;
         } else {
            return (Objects.equals(this.spray, gardenPestTabSnapshot.spray)) && (Objects.equals(this.repellentActive, gardenPestTabSnapshot.repellentActive));
         }
      }
   }

   static {
      if (getGuardToken() != 0) {
         setGuardToken(114);
      }

      COMPOSE_STABILITY = 8;
   }

   public static void setGuardToken(int idx) {
      guardToken = idx;
   }

   public static int getGuardToken() {
      return guardToken;
   }

}
