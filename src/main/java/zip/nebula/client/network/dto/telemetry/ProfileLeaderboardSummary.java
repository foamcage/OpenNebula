package zip.nebula.client.network.dto.telemetry;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Map;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class ProfileLeaderboardSummary {
   public final int rank;
   public final int totalUsers;
   public final long totalTimeMacroed;
   public final Map topMacros;
   public final boolean isPublic;
   @JvmField
   public static final int STABILITY_FLAGS = 8;

   public ProfileLeaderboardSummary(int rank2, int totalUsers2, long totalTimeMacroed2, Map topMacros2, boolean isPublic2) {
      this.rank = rank2;
      this.totalUsers = totalUsers2;
      this.totalTimeMacroed = totalTimeMacroed2;
      this.topMacros = topMacros2;
      this.isPublic = isPublic2;
   }

   public final int getRank() {
      return this.rank;
   }

   public final int getTotalUsers() {
      return this.totalUsers;
   }

   public final long getTotalTimeMacroed() {
      return this.totalTimeMacroed;
   }

   public final Map getTopMacros() {
      return this.topMacros;
   }

   public final boolean isPublic() {
      return this.isPublic;
   }

   @Override
   public String toString() {
      boolean isPublic2 = this.isPublic;
      Map topMacros2 = this.topMacros;
      long totalTimeMacroed2 = this.totalTimeMacroed;
      int totalUsers2 = this.totalUsers;
      int rank2 = this.rank;
      return "ProfileLeaderboardSummary(rank="
         + rank2
         + ", totalUsers="
         + totalUsers2
         + ", totalTimeMacroed="
         + totalTimeMacroed2
         + ", topMacros="
         + topMacros2
         + ", isPublic="
         + isPublic2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.rank);
      idx = idx * 31 + Integer.hashCode(this.totalUsers);
      idx = idx * 31 + Long.hashCode(this.totalTimeMacroed);
      idx = idx * 31 + this.topMacros.hashCode();
      return idx * 31 + Boolean.hashCode(this.isPublic);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProfileLeaderboardSummary)) {
         return false;
      } else {
         ProfileLeaderboardSummary profileLeaderboardSummary = (ProfileLeaderboardSummary)other;
         if (this.rank != profileLeaderboardSummary.rank) {
            return false;
         } else if (this.totalUsers != profileLeaderboardSummary.totalUsers) {
            return false;
         } else if (this.totalTimeMacroed != profileLeaderboardSummary.totalTimeMacroed) {
            return false;
         } else {
            return (Objects.equals(this.topMacros, profileLeaderboardSummary.topMacros)) && (this.isPublic == profileLeaderboardSummary.isPublic);
         }
      }
   }
}
