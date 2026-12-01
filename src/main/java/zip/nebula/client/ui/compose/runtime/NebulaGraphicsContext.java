package zip.nebula.client.ui.compose.runtime;

import androidx.compose.ui.graphics.platform.PlatformGraphicsContext;
import androidx.compose.ui.graphics.platform.PlatformGraphicsLayer;
import zip.nebula.client.ui.render.world.NebulaGraphicsLayer;

public final class NebulaGraphicsContext extends PlatformGraphicsContext {
   public float lightCenterX;
   public float lightCenterY;
   public float lightCenterZ;
   public float lightRadius;
   public float ambientShadowAlpha;
   public float spotShadowAlpha;

   public final float getAmbientShadowAlpha() {
      return this.ambientShadowAlpha;
   }

   public final float getLightCenterX() {
      return this.lightCenterX;
   }

   public final float getLightCenterZ() {
      return this.lightCenterZ;
   }

   public final float getSpotShadowAlpha() {
      return this.spotShadowAlpha;
   }

   public final float getLightCenterY() {
      return this.lightCenterY;
   }

   public final float getLightRadius() {
      return this.lightRadius;
   }

   @Override
   public void setLightingInfo(float lightCenterX2, float lightCenterY2, float lightCenterZ2, float lightRadius2, float ambientShadowAlpha2, float spotShadowAlpha2) {
      super.setLightingInfo(lightCenterX2, lightCenterY2, lightCenterZ2, lightRadius2, ambientShadowAlpha2, spotShadowAlpha2);
      this.lightCenterX = lightCenterX2;
      this.lightCenterY = lightCenterY2;
      this.lightCenterZ = lightCenterZ2;
      this.lightRadius = lightRadius2;
      this.ambientShadowAlpha = ambientShadowAlpha2;
      this.spotShadowAlpha = spotShadowAlpha2;
   }

   @Override
   public PlatformGraphicsLayer createPlatformGraphicsLayer() {
      return new NebulaGraphicsLayer(this);
   }
}
