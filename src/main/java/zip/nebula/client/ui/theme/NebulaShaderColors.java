package zip.nebula.client.ui.theme;

import java.util.Objects;
public final class NebulaShaderColors {
   public final ShaderColor light;
   public final ShaderColor dark;

   public final ShaderColor getDark() {
      return this.dark;
   }

   public NebulaShaderColors(ShaderColor light2, ShaderColor dark2) {
      this.light = light2;
      this.dark = dark2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof NebulaShaderColors)) {
         return false;
      } else {
         NebulaShaderColors nebulaShaderColors = (NebulaShaderColors)other;
         return (Objects.equals(this.light, nebulaShaderColors.light)) && (Objects.equals(this.dark, nebulaShaderColors.dark));
      }
   }

   @Override
   public String toString() {
      return "NebulaShaderColors(light=" + this.light + ", dark=" + this.dark + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.light.hashCode();
      return idx * 31 + this.dark.hashCode();
   }

   public final ShaderColor getLight() {
      return this.light;
   }
}
