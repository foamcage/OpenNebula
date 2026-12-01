package zip.nebula.client.feature.economy.bazaar;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
public final class BazaarCompactorMode {
   public String targetItemName;
   public int targetAmount;
   public String targetItemId;
   public String sourceItemName;
   public String sourceItemId;
   public int sourceItemsPerTarget;

   public final String getTargetItemName() {
      return this.targetItemName;
   }

   public final int getTargetAmount() {
      return this.targetAmount;
   }

   public final String getTargetItemId() {
      return this.targetItemId;
   }

   public final String getSourceItemName() {
      return this.sourceItemName;
   }

   public final String getSourceItemId() {
      return this.sourceItemId;
   }

   public final int getSourceItemsPerTarget() {
      return this.sourceItemsPerTarget;
   }

   @Override
   public String toString() {
      int sourceItemsPerTarget2 = this.sourceItemsPerTarget;
      String sourceItemId2 = this.sourceItemId;
      String sourceItemName2 = this.sourceItemName;
      String targetItemId2 = this.targetItemId;
      int targetAmount2 = this.targetAmount;
      String targetItemName2 = this.targetItemName;
      return "BazaarCompactorMode(targetItemName="
         + targetItemName2
         + ", targetAmount="
         + targetAmount2
         + ", targetItemId="
         + targetItemId2
         + ", sourceItemName="
         + sourceItemName2
         + ", sourceItemId="
         + sourceItemId2
         + ", sourceItemsPerTarget="
         + sourceItemsPerTarget2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.targetItemName.hashCode();
      idx = idx * 31 + Integer.hashCode(this.targetAmount);
      idx = idx * 31 + (this.targetItemId == null ? 0 : this.targetItemId.hashCode());
      idx = idx * 31 + (this.sourceItemName == null ? 0 : this.sourceItemName.hashCode());
      idx = idx * 31 + (this.sourceItemId == null ? 0 : this.sourceItemId.hashCode());
      return idx * 31 + Integer.hashCode(this.sourceItemsPerTarget);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BazaarCompactorMode)) {
         return false;
      } else {
         BazaarCompactorMode bazaarCompactorMode = (BazaarCompactorMode)other;
         if (!Objects.equals(this.targetItemName, bazaarCompactorMode.targetItemName)) {
            return false;
         } else if (this.targetAmount != bazaarCompactorMode.targetAmount) {
            return false;
         } else if (!Objects.equals(this.targetItemId, bazaarCompactorMode.targetItemId)) {
            return false;
         } else if (!Objects.equals(this.sourceItemName, bazaarCompactorMode.sourceItemName)) {
            return false;
         } else {
            return (Objects.equals(this.sourceItemId, bazaarCompactorMode.sourceItemId)) && (this.sourceItemsPerTarget == bazaarCompactorMode.sourceItemsPerTarget);
         }
      }
   }
}
