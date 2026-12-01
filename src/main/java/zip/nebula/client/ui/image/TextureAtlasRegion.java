package zip.nebula.client.ui.image;

import zip.nebula.client.ui.render.gpu.TextureBindingContent;


public final class TextureAtlasRegion {
   public final TextureBindingContent textureBinding;
   public final float factor;
   public final float primaryFactor;
   public final float secondaryFactor;
   public final float alternateFactor;

   public final float getFactor() {
      return this.factor;
   }

   public final float getAlternateFactor() {
      return this.alternateFactor;
   }

   public final TextureBindingContent getTextureBinding() {
      return this.textureBinding;
   }

   public TextureAtlasRegion(TextureBindingContent textureBinding2, float factor2, float primaryFactor2, float secondaryFactor2, float alternateFactor2) {
      this.textureBinding = textureBinding2;
      this.factor = factor2;
      this.primaryFactor = primaryFactor2;
      this.secondaryFactor = secondaryFactor2;
      this.alternateFactor = alternateFactor2;
   }

   public final float getSecondaryFactor() {
      return this.secondaryFactor;
   }

   public final float getPrimaryFactor() {
      return this.primaryFactor;
   }
}
