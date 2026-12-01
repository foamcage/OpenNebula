package zip.nebula.client.ui.theme;

public final class ShaderColor {
   public final float red;
   public final float green;
   public final float blue;

   public final float getBlue() {
      return this.blue;
   }

   public final float getRed() {
      return this.red;
   }

   public ShaderColor(float red2, float green2, float blue2) {
      this.red = red2;
      this.green = green2;
      this.blue = blue2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ShaderColor)) {
         return false;
      } else {
         ShaderColor shaderColor = (ShaderColor)other;
         if (Float.compare(this.red, shaderColor.red) != 0) {
            return false;
         } else {
            return !(Float.compare(this.green, shaderColor.green) != 0) && (Float.compare(this.blue, shaderColor.blue) == 0);
         }
      }
   }

   @Override
   public String toString() {
      float blue2 = this.blue;
      float green2 = this.green;
      float red2 = this.red;
      return "ShaderColor(red=" + red2 + ", green=" + green2 + ", blue=" + blue2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.red);
      idx = idx * 31 + Float.hashCode(this.green);
      return idx * 31 + Float.hashCode(this.blue);
   }

   public final float getGreen() {
      return this.green;
   }
}
