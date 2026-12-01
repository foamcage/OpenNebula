package zip.nebula.client.ui.render.world;

import androidx.compose.runtime.internal.StabilityInferred;

public final class ResolvedRenderEffect {
   public final float blurRadiusX;
   public final float blurRadiusY;
   public final boolean useDecalTileMode;
   public final float offsetX;
   public final float offsetY;

   public ResolvedRenderEffect(float blurRadiusX2, float blurRadiusY2, boolean useDecalTileMode2, float offsetX2, float offsetY2) {
      this.blurRadiusX = blurRadiusX2;
      this.blurRadiusY = blurRadiusY2;
      this.useDecalTileMode = useDecalTileMode2;
      this.offsetX = offsetX2;
      this.offsetY = offsetY2;
   }

   public final float getBlurRadiusX() {
      return this.blurRadiusX;
   }

   public final float getBlurRadiusY() {
      return this.blurRadiusY;
   }

   public final boolean isUseDecalTileMode() {
      return this.useDecalTileMode;
   }

   public final float getOffsetX() {
      return this.offsetX;
   }

   public final float getOffsetY() {
      return this.offsetY;
   }
}
