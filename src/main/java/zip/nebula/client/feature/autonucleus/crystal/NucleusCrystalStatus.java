package zip.nebula.client.feature.autonucleus.crystal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
public interface NucleusCrystalStatus {
   public static final class NotFound implements NucleusCrystalStatus {
      public static final NucleusCrystalStatus.NotFound INSTANCE = new NucleusCrystalStatus.NotFound();

      @Override
      public String toString() {
         return "NotFound";
      }

      @Override
      public int hashCode() {
         return -2111146614;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof NucleusCrystalStatus.NotFound);
      }
   }

   public static final class Approximate implements NucleusCrystalStatus {
      public final String text;

      public Approximate(String text2) {
         this.text = text2;
      }

      public final String getText() {
         return this.text;
      }

      @Override
      public String toString() {
         return "Approximate(text=" + this.text + ")";
      }

      @Override
      public int hashCode() {
         return this.text.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof NucleusCrystalStatus.Approximate)) {
            return false;
         } else {
            NucleusCrystalStatus.Approximate approximate = (NucleusCrystalStatus.Approximate)other;
            return Objects.equals(this.text, approximate.text);
         }
      }
   }

   public static final class Ready implements NucleusCrystalStatus {
      public static final NucleusCrystalStatus.Ready INSTANCE = new NucleusCrystalStatus.Ready();

      @Override
      public String toString() {
         return "Ready";
      }

      @Override
      public int hashCode() {
         return -1072776600;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof NucleusCrystalStatus.Ready);
      }
   }
}
