package zip.nebula.client.network.dto.telemetry;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class ProfileDashboardData {
   public final Statistics statistics;
   public final ProfileLeaderboardSummary leaderboard;
   public final List changelogs;
   public final List errors;

   public ProfileDashboardData(Statistics statistics2, ProfileLeaderboardSummary leaderboard2, List changelogs2, List errors2) {
      this.statistics = statistics2;
      this.leaderboard = leaderboard2;
      this.changelogs = changelogs2;
      this.errors = errors2;
   }

   public final Statistics getStatistics() {
      return this.statistics;
   }

   public final ProfileLeaderboardSummary getLeaderboard() {
      return this.leaderboard;
   }

   public final List getChangelogs() {
      return this.changelogs;
   }

   public final List getErrors() {
      return this.errors;
   }

   public final boolean hasAnyData() {
      return this.statistics != null || this.leaderboard != null || !this.changelogs.isEmpty();
   }

   @Override
   public String toString() {
      List errors2 = this.errors;
      List changelogs2 = this.changelogs;
      ProfileLeaderboardSummary leaderboard2 = this.leaderboard;
      Statistics statistics2 = this.statistics;
      return "ProfileDashboardData(statistics=" + statistics2 + ", leaderboard=" + leaderboard2 + ", changelogs=" + changelogs2 + ", errors=" + errors2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.statistics == null ? 0 : this.statistics.hashCode();
      idx = idx * 31 + (this.leaderboard == null ? 0 : this.leaderboard.hashCode());
      idx = idx * 31 + this.changelogs.hashCode();
      return idx * 31 + this.errors.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProfileDashboardData)) {
         return false;
      } else {
         ProfileDashboardData profileDashboardData = (ProfileDashboardData)other;
         if (!Objects.equals(this.statistics, profileDashboardData.statistics)) {
            return false;
         } else if (!Objects.equals(this.leaderboard, profileDashboardData.leaderboard)) {
            return false;
         } else {
            return (Objects.equals(this.changelogs, profileDashboardData.changelogs)) && (Objects.equals(this.errors, profileDashboardData.errors));
         }
      }
   }
}
