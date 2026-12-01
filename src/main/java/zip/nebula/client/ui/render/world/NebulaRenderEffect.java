package zip.nebula.client.ui.render.world;

import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.graphics.RenderEffect;
import androidx.compose.ui.graphics.platform.PlatformRenderEffect;
import kotlin.jvm.internal.DefaultConstructorMarker;

public abstract class NebulaRenderEffect implements PlatformRenderEffect {
   public static final NebulaRenderEffect.Companion COMPANION = new NebulaRenderEffect.Companion(null);

   public NebulaRenderEffect() {
   }

   public NebulaRenderEffect(DefaultConstructorMarker defaultMarker) {
      this();
   }

   public static final class Companion {
      public final float resolveCompanion(float floatVal) {
         return floatVal > 0.0F ? 0.57735F * floatVal + 0.5F : 0.0F;
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public static final class OffsetRenderEffect extends NebulaRenderEffect {
      public final RenderEffect renderEffect;
      public final long lastTimestamp;

      public OffsetRenderEffect(RenderEffect renderEffect2, long lastTimestamp2) {
         super(null);
         this.renderEffect = renderEffect2;
         this.lastTimestamp = lastTimestamp2;
      }

      public final RenderEffect getRenderEffect() {
         return this.renderEffect;
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public OffsetRenderEffect(RenderEffect renderEffect2, long longVal, DefaultConstructorMarker defaultMarker) {
         this(renderEffect2, longVal);
      }
   }

   public static final class BlurRenderEffect extends NebulaRenderEffect {
      public final RenderEffect renderEffect;
      public final float threshold;
      public final float activeThreshold;
      public final int counter;

      public BlurRenderEffect(RenderEffect renderEffect2, float threshold2, float activeThreshold2, int counter2) {
         super(null);
         this.renderEffect = renderEffect2;
         this.threshold = threshold2;
         this.activeThreshold = activeThreshold2;
         this.counter = counter2;
      }

      public final RenderEffect getRenderEffect() {
         return this.renderEffect;
      }

      public final float getThreshold() {
         return this.threshold;
      }

      public final float getActiveThreshold() {
         return this.activeThreshold;
      }

      public final int getCounter() {
         return this.counter;
      }

      public BlurRenderEffect(RenderEffect renderEffect2, float floatVal, float floatVal2, int idx, DefaultConstructorMarker defaultMarker) {
         this(renderEffect2, floatVal, floatVal2, idx);
      }
   }
}
