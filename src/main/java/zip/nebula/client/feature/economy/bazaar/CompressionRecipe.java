package zip.nebula.client.feature.economy.bazaar;

import java.util.Objects;
public final class CompressionRecipe {
   public final String product;
   public final String ingredient;
   public final int amount;

   public CompressionRecipe(String product2, String ingredient2, int amount2) {
      this.product = product2;
      this.ingredient = ingredient2;
      this.amount = amount2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CompressionRecipe)) {
         return false;
      } else {
         CompressionRecipe compressionRecipe = (CompressionRecipe)other;
         if (!Objects.equals(this.product, compressionRecipe.product)) {
            return false;
         } else {
            return (Objects.equals(this.ingredient, compressionRecipe.ingredient)) && (this.amount == compressionRecipe.amount);
         }
      }
   }

   @Override
   public String toString() {
      int amount2 = this.amount;
      String ingredient2 = this.ingredient;
      String product2 = this.product;
      return "Recipe(product=" + product2 + ", ingredient=" + ingredient2 + ", amount=" + amount2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.product.hashCode();
      idx = idx * 31 + this.ingredient.hashCode();
      return idx * 31 + Integer.hashCode(this.amount);
   }

   public final String getProduct() {
      return this.product;
   }

   public final String getIngredient() {
      return this.ingredient;
   }

   public final int getAmount() {
      return this.amount;
   }
}
