package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
public final class MelodyPlayer {
   public final String name;
   public final String progress;
   public final long expiresAt;

   public MelodyPlayer(String name2, String progress2, long expiresAt2) {
      this.name = name2;
      this.progress = progress2;
      this.expiresAt = expiresAt2;
   }

   public final String getName() {
      return this.name;
   }

   public final String getProgress() {
      return this.progress;
   }

   public final long getExpiresAt() {
      return this.expiresAt;
   }

   public final MelodyPlayer copy(String str, String str2, long longVal) {
      return new MelodyPlayer(str, str2, longVal);
   }

   public static MelodyPlayer copyWithDefaults(MelodyPlayer melodyPlayer, String str, String str2, long longVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = melodyPlayer.name;
      }

      if ((idx & 2) != 0) {
         str2 = melodyPlayer.progress;
      }

      if ((idx & 4) != 0) {
         longVal = melodyPlayer.expiresAt;
      }

      return melodyPlayer.copy(str, str2, longVal);
   }

   @Override
   public String toString() {
      long expiresAt2 = this.expiresAt;
      String progress2 = this.progress;
      String name2 = this.name;
      return "MelodyPlayer(name=" + name2 + ", progress=" + progress2 + ", expiresAt=" + expiresAt2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.progress.hashCode();
      return idx * 31 + Long.hashCode(this.expiresAt);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MelodyPlayer)) {
         return false;
      } else {
         MelodyPlayer melodyPlayer = (MelodyPlayer)other;
         if (!Objects.equals(this.name, melodyPlayer.name)) {
            return false;
         } else {
            return (Objects.equals(this.progress, melodyPlayer.progress)) && (this.expiresAt == melodyPlayer.expiresAt);
         }
      }
   }
}
