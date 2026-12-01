package zip.nebula.client.ui.render.world;

import androidx.compose.ui.graphics.platform.PlatformColorFilter;
import kotlin.jvm.internal.DefaultConstructorMarker;

public abstract class NebulaColorFilter extends PlatformColorFilter {

   public NebulaColorFilter() {
   }

   public NebulaColorFilter(DefaultConstructorMarker defaultMarker) {
      this();
   }

   public static final class TintFilter extends NebulaColorFilter {
      public final long color;
      public final int blendMode;

      public final int getBlendMode() {
         return this.blendMode;
      }

      public final long getColor() {
         return this.color;
      }

      public TintFilter(long longVal, int idx, DefaultConstructorMarker defaultMarker) {
         this(longVal, idx);
      }

      public TintFilter(long color2, int blendMode2) {
         super(null);
         this.color = color2;
         this.blendMode = blendMode2;
      }
   }

   public static final class ColorMatrixFilter extends NebulaColorFilter {
      public final float[] normalizedMatrix;
      public final float[] rawMatrix;

      public final float[] getRawMatrix() {
         return this.rawMatrix;
      }

      public ColorMatrixFilter(float[] floatVals, float[] floatVals2, DefaultConstructorMarker defaultMarker) {
         this(floatVals, floatVals2);
      }

      public ColorMatrixFilter(float[] normalizedMatrix2, float[] rawMatrix2) {
         super(null);
         this.normalizedMatrix = normalizedMatrix2;
         this.rawMatrix = rawMatrix2;
      }

      public final float[] getNormalizedMatrix() {
         return this.normalizedMatrix;
      }
   }

   public static final class LightingFilter extends NebulaColorFilter {
      public final long multiplyColor;
      public final long addColor;

      public final long getMultiplyColor() {
         return this.multiplyColor;
      }

      public LightingFilter(long multiplyColor2, long addColor2) {
         super(null);
         this.multiplyColor = multiplyColor2;
         this.addColor = addColor2;
      }

      public LightingFilter(long longVal, long longVal2, DefaultConstructorMarker defaultMarker) {
         this(longVal, longVal2);
      }

      public final long getAddColor() {
         return this.addColor;
      }
   }
}
