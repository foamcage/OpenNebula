package zip.nebula.client.ui.font;

import zip.nebula.client.ui.image.TextureAtlasAllocator;


public final class GlyphAtlasEntry {
   public final TextureAtlasAllocator.GpuTextureHolderHolder atlasRegion;
   public final float planeLeft;
   public final float planeTop;
   public final float planeRight;
   public final float planeBottom;
   public final float sdfSpread;

   public final float getPlaneTop() {
      return this.planeTop;
   }

   public final float getSdfSpread() {
      return this.sdfSpread;
   }

   public final float getPlaneRight() {
      return this.planeRight;
   }

   public GlyphAtlasEntry(TextureAtlasAllocator.GpuTextureHolderHolder atlasRegion2, float planeLeft2, float planeTop2, float planeRight2, float planeBottom2, float sdfSpread2) {
      this.atlasRegion = atlasRegion2;
      this.planeLeft = planeLeft2;
      this.planeTop = planeTop2;
      this.planeRight = planeRight2;
      this.planeBottom = planeBottom2;
      this.sdfSpread = sdfSpread2;
   }

   public final float getPlaneLeft() {
      return this.planeLeft;
   }

   public final TextureAtlasAllocator.GpuTextureHolderHolder getAtlasRegion() {
      return this.atlasRegion;
   }

   public final float getPlaneBottom() {
      return this.planeBottom;
   }
}
