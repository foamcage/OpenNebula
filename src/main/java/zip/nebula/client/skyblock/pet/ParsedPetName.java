package zip.nebula.client.skyblock.pet;

import androidx.compose.runtime.internal.StabilityInferred;

public final class ParsedPetName {
   public final boolean favorite;
   public final int level;
   public final String name;

   public ParsedPetName(boolean favorite2, int level2, String name2) {
      this.favorite = favorite2;
      this.level = level2;
      this.name = name2;
   }

   public final boolean isFavorite() {
      return this.favorite;
   }

   public final int getLevel() {
      return this.level;
   }

   public final String getName() {
      return this.name;
   }
}
