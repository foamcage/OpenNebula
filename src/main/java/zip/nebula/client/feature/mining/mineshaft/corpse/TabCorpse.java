package zip.nebula.client.feature.mining.mineshaft.corpse;

import androidx.compose.runtime.internal.StabilityInferred;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;

public final class TabCorpse {
   public final FrozenCorpseTier type;
   public final boolean looted;

   public TabCorpse(FrozenCorpseTier type2, boolean looted2) {
      this.type = type2;
      this.looted = looted2;
   }

   public final FrozenCorpseTier getType() {
      return this.type;
   }

   public final boolean isLooted() {
      return this.looted;
   }

   @Override
   public String toString() {
      return "TabCorpse(type=" + this.type + ", looted=" + this.looted + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.type.hashCode();
      return idx * 31 + Boolean.hashCode(this.looted);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TabCorpse)) {
         return false;
      } else {
         TabCorpse tabCorpse = (TabCorpse)other;
         return !(this.type != tabCorpse.type) && (this.looted == tabCorpse.looted);
      }
   }
}
