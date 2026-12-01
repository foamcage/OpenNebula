package zip.nebula.client.ui.render.world;

import androidx.compose.ui.graphics.platform.PlatformBlurFilter;

public final class NebulaBlurFilter extends PlatformBlurFilter {
   public final float radius;

   public final float getRadius() {
      return this.radius;
   }

   public NebulaBlurFilter(float radius2) {
      this.radius = radius2;
   }
}
