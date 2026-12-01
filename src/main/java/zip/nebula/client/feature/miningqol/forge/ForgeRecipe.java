package zip.nebula.client.feature.miningqol.forge;

import java.util.List;
import kotlin.jvm.internal.DefaultConstructorMarker;

public final class ForgeRecipe {
   public final String label;
   public final String activeLabel;
   public final ForgeCategory forgeCategory;
   public final long lastTimestamp;
   public final List items;
   public final long activeLastTimestamp;
   public final String currentLabel;

   public final long getLastTimestamp() {
      return this.lastTimestamp;
   }

   public final String getActiveLabel() {
      return this.activeLabel;
   }

   public final long getActiveLastTimestamp() {
      return this.activeLastTimestamp;
   }

   public ForgeRecipe(String label2, String activeLabel2, ForgeCategory forgeCategory2, long lastTimestamp2, List items2, long activeLastTimestamp2, String currentLabel2) {
      this.label = label2;
      this.activeLabel = activeLabel2;
      this.forgeCategory = forgeCategory2;
      this.lastTimestamp = lastTimestamp2;
      this.items = items2;
      this.activeLastTimestamp = activeLastTimestamp2;
      this.currentLabel = currentLabel2;
   }

   public ForgeRecipe(String str, String str2, ForgeCategory forgeCategory2, long longVal, List list, long longVal2, String str3, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 32) != 0) {
         longVal2 = 0L;
      }

      if ((idx & 64) != 0) {
         str3 = null;
      }

      this(str, str2, forgeCategory2, longVal, list, longVal2, str3);
   }

   public final String getCurrentLabel() {
      return this.currentLabel;
   }

   public final String getLabel() {
      return this.label;
   }

   public final ForgeCategory getForgeCategory() {
      return this.forgeCategory;
   }

   public final List getItems() {
      return this.items;
   }

   public ForgeRecipe(String str, String str2, ForgeCategory forgeCategory2, long longVal, java.util.List list) {
      this(str, str2, forgeCategory2, longVal, list, 0L, (String) null, 96, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ForgeRecipe(String str, String str2, ForgeCategory forgeCategory2, long longVal, java.util.List list, long longVal2) {
      this(str, str2, forgeCategory2, longVal, list, longVal2, (String) null, 64, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
