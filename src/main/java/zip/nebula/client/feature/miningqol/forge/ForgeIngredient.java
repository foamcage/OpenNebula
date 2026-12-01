package zip.nebula.client.feature.miningqol.forge;

public final class ForgeIngredient {
   public final String label;
   public final int counter;

   public final int getCounter() {
      return this.counter;
   }

   public final String getLabel() {
      return this.label;
   }

   public ForgeIngredient(String label2, int counter2) {
      this.label = label2;
      this.counter = counter2;
   }
}
