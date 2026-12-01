package zip.nebula.client.ui.render.world;

import kotlin.jvm.functions.Function1;

public final class ComposeBlurCommand {
   public final float[] factorArray;
   public final float factor;
   public final float primaryFactor;
   public final float secondaryFactor;
   public final float alternateFactor;
   public final float[] primaryFactorArray;
   public final Function1 transformCallback;

   public final Function1 getTransformCallback() {
      return this.transformCallback;
   }

   public final float getPrimaryFactor() {
      return this.primaryFactor;
   }

   public final float getSecondaryFactor() {
      return this.secondaryFactor;
   }

   public final float[] getFactorArray() {
      return this.factorArray;
   }

   public final float[] getPrimaryFactorArray() {
      return this.primaryFactorArray;
   }

   public final float getFactor() {
      return this.factor;
   }

   public ComposeBlurCommand(float[] factorArray2, float factor2, float primaryFactor2, float secondaryFactor2, float alternateFactor2, float[] primaryFactorArray2, Function1 transformCallback2) {
      this.factorArray = factorArray2;
      this.factor = factor2;
      this.primaryFactor = primaryFactor2;
      this.secondaryFactor = secondaryFactor2;
      this.alternateFactor = alternateFactor2;
      this.primaryFactorArray = primaryFactorArray2;
      this.transformCallback = transformCallback2;
   }

   public final boolean isFactor(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      if (this.primaryFactorArray == null) {
         return true;
      } else {
         float[] primaryFactorArray2 = this.primaryFactorArray;
         return floatVal < primaryFactorArray2[2] && primaryFactorArray2[0] < floatVal3 && floatVal2 < primaryFactorArray2[3] && primaryFactorArray2[1] < floatVal4;
      }
   }

   public final float getAlternateFactor() {
      return this.alternateFactor;
   }
}
