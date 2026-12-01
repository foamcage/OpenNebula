package zip.nebula.client.feature.mining.mineshaft.corpse;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
public final class SeenCorpse {
   public final FrozenCorpseTier type;
   public final ShaftPoint spot;
   public final boolean looted;

   public SeenCorpse(FrozenCorpseTier type2, ShaftPoint spot2, boolean looted2) {
      this.type = type2;
      this.spot = spot2;
      this.looted = looted2;
   }

   public final FrozenCorpseTier getType() {
      return this.type;
   }

   public final ShaftPoint getSpot() {
      return this.spot;
   }

   public final boolean isLooted() {
      return this.looted;
   }

   @Override
   public String toString() {
      boolean looted2 = this.looted;
      ShaftPoint spot2 = this.spot;
      FrozenCorpseTier type2 = this.type;
      return "SeenCorpse(type=" + type2 + ", spot=" + spot2 + ", looted=" + looted2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.type.hashCode();
      idx = idx * 31 + this.spot.hashCode();
      return idx * 31 + Boolean.hashCode(this.looted);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SeenCorpse)) {
         return false;
      } else {
         SeenCorpse seenCorpse = (SeenCorpse)other;
         if (this.type != seenCorpse.type) {
            return false;
         } else {
            return (Objects.equals(this.spot, seenCorpse.spot)) && (this.looted == seenCorpse.looted);
         }
      }
   }
}
