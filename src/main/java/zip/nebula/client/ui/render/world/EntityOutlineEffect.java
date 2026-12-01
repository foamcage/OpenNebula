package zip.nebula.client.ui.render.world;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.internal.DefaultConstructorMarker;

public interface EntityOutlineEffect {
   public static final class Glow implements EntityOutlineEffect {
      public final float radius;
      public final float intensity;
      public final float falloff;

      public Glow(float radius2, float intensity2, float falloff2) {
         this.radius = radius2;
         this.intensity = intensity2;
         this.falloff = falloff2;
      }

      public final float getRadius() {
         return this.radius;
      }

      public final float getIntensity() {
         return this.intensity;
      }

      public final float getFalloff() {
         return this.falloff;
      }

      public final EntityOutlineEffect.Glow copy(float floatVal, float floatVal2, float floatVal3) {
         return new EntityOutlineEffect.Glow(floatVal, floatVal2, floatVal3);
      }

      @Override
      public String toString() {
         float falloff2 = this.falloff;
         float intensity2 = this.intensity;
         float radius2 = this.radius;
         return "Glow(radius=" + radius2 + ", intensity=" + intensity2 + ", falloff=" + falloff2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Float.hashCode(this.radius);
         idx = idx * 31 + Float.hashCode(this.intensity);
         return idx * 31 + Float.hashCode(this.falloff);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EntityOutlineEffect.Glow)) {
            return false;
         } else {
            EntityOutlineEffect.Glow glow = (EntityOutlineEffect.Glow)other;
            if (Float.compare(this.radius, glow.radius) != 0) {
               return false;
            } else {
               return !(Float.compare(this.intensity, glow.intensity) != 0) && (Float.compare(this.falloff, glow.falloff) == 0);
            }
         }
      }
   }

   public static final class Stroke implements EntityOutlineEffect {
      public final float outerThickness;
      public final float innerThickness;

      public Stroke(float outerThickness2, float innerThickness2) {
         this.outerThickness = outerThickness2;
         this.innerThickness = innerThickness2;
      }

      public Stroke(float floatVal, float floatVal2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            floatVal2 = 0.0F;
         }

         this(floatVal, floatVal2);
      }

      public final float getOuterThickness() {
         return this.outerThickness;
      }

      public final float getInnerThickness() {
         return this.innerThickness;
      }

      public final EntityOutlineEffect.Stroke copy(float floatVal, float floatVal2) {
         return new EntityOutlineEffect.Stroke(floatVal, floatVal2);
      }

      @Override
      public String toString() {
         return "Stroke(outerThickness=" + this.outerThickness + ", innerThickness=" + this.innerThickness + ")";
      }

      @Override
      public int hashCode() {
         int idx = Float.hashCode(this.outerThickness);
         return idx * 31 + Float.hashCode(this.innerThickness);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EntityOutlineEffect.Stroke)) {
            return false;
         } else {
            EntityOutlineEffect.Stroke stroke = (EntityOutlineEffect.Stroke)other;
            return !(Float.compare(this.outerThickness, stroke.outerThickness) != 0) && (Float.compare(this.innerThickness, stroke.innerThickness) == 0);
         }
      }
   
      public Stroke(float floatVal) {
         this(floatVal, 0.0F, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
