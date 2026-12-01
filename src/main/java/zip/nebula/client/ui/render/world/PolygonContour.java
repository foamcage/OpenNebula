package zip.nebula.client.ui.render.world;

public final class PolygonContour {
   public final float[] factorArray;
   public final float[] primaryFactorArray;
   public final int count;
   public final boolean enabled;

   public final int getCount() {
      return this.count;
   }

   public final float[] getPrimaryFactorArray() {
      return this.primaryFactorArray;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public PolygonContour(float[] factorArray2, float[] primaryFactorArray2, int count2, boolean enabled2) {
      this.factorArray = factorArray2;
      this.primaryFactorArray = primaryFactorArray2;
      this.count = count2;
      this.enabled = enabled2;
   }

   public final float[] getFactorArray() {
      return this.factorArray;
   }
}
