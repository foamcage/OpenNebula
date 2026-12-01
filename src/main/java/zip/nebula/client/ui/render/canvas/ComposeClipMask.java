package zip.nebula.client.ui.render.canvas;

import com.mojang.blaze3d.textures.GpuTextureView;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.runtime.ComposePrimitiveBuffer;
import zip.nebula.client.ui.image.TextureAtlasAllocator;

import zip.nebula.client.ui.render.world.AtlasTileUpload;
public final class ComposeClipMask {
   public static final ComposeClipMask.Companion COMPANION = new ComposeClipMask.Companion(null);
   public final float factor;
   public final float primaryFactor;
   public final float secondaryFactor;
   public final float alternateFactor;
   public final RoundedRectClipBounds clipLayer;
   public final AtlasTileUpload atlasUpload;
   public final RoundedRectClipBounds primaryClipLayer;
   public int count;
   public long timestamp;
   public GpuTextureView gpuTextureView;

   public final RoundedRectClipBounds getPrimaryClipLayer() {
      return this.primaryClipLayer;
   }

   public final GpuTextureView getGpuTextureView() {
      return this.gpuTextureView;
   }

   public final int resolveCount(ComposePrimitiveBuffer composePrimitiveBuffer, long longVal) {
      if (this.timestamp == longVal) {
         return this.count;
      } else {
         AtlasTileUpload atlasUpload2 = this.atlasUpload;
         RoundedRectClipBounds primaryClipLayer2 = this.primaryClipLayer;
         int idx = composePrimitiveBuffer.transformCount(primaryClipLayer2 != null ? 10 : (atlasUpload2 != null ? 7 : 5));
         composePrimitiveBuffer.applyCount(idx, this.factor, this.primaryFactor, this.secondaryFactor, this.alternateFactor);
         RoundedRectClipBounds clipLayer2 = this.clipLayer;
         if (clipLayer2 != null) {
            composePrimitiveBuffer.applyCount(idx + 1, clipLayer2.getLeft(), clipLayer2.getTop(), clipLayer2.getRight(), clipLayer2.getBottom());
            composePrimitiveBuffer.applyCount(idx + 2, clipLayer2.getCornerRadiiX()[0], clipLayer2.getCornerRadiiX()[1], clipLayer2.getCornerRadiiX()[2], clipLayer2.getCornerRadiiX()[3]);
            composePrimitiveBuffer.applyCount(idx + 3, clipLayer2.getCornerRadiiY()[0], clipLayer2.getCornerRadiiY()[1], clipLayer2.getCornerRadiiY()[2], clipLayer2.getCornerRadiiY()[3]);
         }

         composePrimitiveBuffer.applyCount(
            idx + 4,
            clipLayer2 != null ? 1.0F : 0.0F,
            atlasUpload2 != null ? 1.0F : 0.0F,
            ((atlasUpload2 != null) && (atlasUpload2.isEnabled())) ? 1.0F : 0.0F,
            primaryClipLayer2 != null ? 1.0F : 0.0F
         );
         if (primaryClipLayer2 != null) {
            composePrimitiveBuffer.applyCount(idx + 7, primaryClipLayer2.getLeft(), primaryClipLayer2.getTop(), primaryClipLayer2.getRight(), primaryClipLayer2.getBottom());
            composePrimitiveBuffer.applyCount(idx + 8, primaryClipLayer2.getCornerRadiiX()[0], primaryClipLayer2.getCornerRadiiX()[1], primaryClipLayer2.getCornerRadiiX()[2], primaryClipLayer2.getCornerRadiiX()[3]);
            composePrimitiveBuffer.applyCount(idx + 9, primaryClipLayer2.getCornerRadiiY()[0], primaryClipLayer2.getCornerRadiiY()[1], primaryClipLayer2.getCornerRadiiY()[2], primaryClipLayer2.getCornerRadiiY()[3]);
         }

         this.gpuTextureView = null;
         if (atlasUpload2 != null) {
            TextureAtlasAllocator.GpuTextureHolderHolder state = atlasUpload2.getState();
            composePrimitiveBuffer.applyCount(idx + 5, (float)atlasUpload2.getCountAlt(), (float)atlasUpload2.getPrimaryCount(), (float)atlasUpload2.getCount(), (float)atlasUpload2.getCountPrimary());
            composePrimitiveBuffer.applyCount(idx + 6, (float)state.getCount(), (float)state.getCountPrimary(), 0.0F, 0.0F);
            this.gpuTextureView = state.getGpuTextureHolder().getTextureView();
         }

         this.count = idx;
         this.timestamp = longVal;
         return idx;
      }
   }

   public final boolean isState() {
      return this.secondaryFactor <= this.factor || this.alternateFactor <= this.primaryFactor;
   }

   public final ComposeClipMask resolveClipLayer(RoundedRectClipBounds roundedRectClipBounds) {
      ComposeClipMask composeClipMask = this.createFactor(roundedRectClipBounds.getLeft(), roundedRectClipBounds.getTop(), roundedRectClipBounds.getRight(), roundedRectClipBounds.getBottom());
      RoundedRectClipBounds clipLayer2 = this.clipLayer;
      RoundedRectClipBounds roundedRectClipBounds2 = clipLayer2 != null && roundedRectClipBounds.fullyContains(clipLayer2) ? clipLayer2 : roundedRectClipBounds;
      return new ComposeClipMask(composeClipMask.factor, composeClipMask.primaryFactor, composeClipMask.secondaryFactor, composeClipMask.alternateFactor, roundedRectClipBounds2, this.atlasUpload, this.primaryClipLayer);
   }

   public final RoundedRectClipBounds getClipLayer() {
      return this.clipLayer;
   }

   public ComposeClipMask(float factor2, float primaryFactor2, float secondaryFactor2, float alternateFactor2, RoundedRectClipBounds clipLayer2, AtlasTileUpload atlasUpload2, RoundedRectClipBounds primaryClipLayer2) {
      this.factor = factor2;
      this.primaryFactor = primaryFactor2;
      this.secondaryFactor = secondaryFactor2;
      this.alternateFactor = alternateFactor2;
      this.clipLayer = clipLayer2;
      this.atlasUpload = atlasUpload2;
      this.primaryClipLayer = primaryClipLayer2;
      this.count = -1;
      this.timestamp = -1L;
   }

   public ComposeClipMask(
      float floatVal,
      float floatVal2,
      float floatVal3,
      float floatVal4,
      RoundedRectClipBounds roundedRectClipBounds,
      AtlasTileUpload atlasTileUpload,
      RoundedRectClipBounds roundedRectClipBounds2,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 16) != 0) {
         roundedRectClipBounds = null;
      }

      if ((idx & 32) != 0) {
         atlasTileUpload = null;
      }

      if ((idx & 64) != 0) {
         roundedRectClipBounds2 = null;
      }

      this(floatVal, floatVal2, floatVal3, floatVal4, roundedRectClipBounds, atlasTileUpload, roundedRectClipBounds2);
   }

   public final ComposeClipMask createClipLayer(RoundedRectClipBounds roundedRectClipBounds, RoundedRectClipBounds roundedRectClipBounds2) {
      return new ComposeClipMask(this.factor, this.primaryFactor, this.secondaryFactor, this.alternateFactor, roundedRectClipBounds, this.atlasUpload, roundedRectClipBounds2);
   }

   public final ComposeClipMask createAtlasUpload(AtlasTileUpload atlasTileUpload) {
      return new ComposeClipMask(this.factor, this.primaryFactor, this.secondaryFactor, this.alternateFactor, this.clipLayer, atlasTileUpload, this.primaryClipLayer);
   }

   public final ComposeClipMask createFactor(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      return new ComposeClipMask(
         Math.max(this.factor, floatVal),
         Math.max(this.primaryFactor, floatVal2),
         Math.min(this.secondaryFactor, floatVal3),
         Math.min(this.alternateFactor, floatVal4),
         this.clipLayer,
         this.atlasUpload,
         this.primaryClipLayer
      );
   }

   public final ComposeClipMask createCount(int idx, int index) {
      return new ComposeClipMask(
         this.factor + (float)idx,
         this.primaryFactor + (float)index,
         this.secondaryFactor + (float)idx,
         this.alternateFactor + (float)index,
         this.clipLayer != null ? this.clipLayer.translate((float)idx, (float)index) : null,
         this.atlasUpload != null ? this.atlasUpload.createAtlasUpload(idx, index) : null,
         this.primaryClipLayer != null ? this.primaryClipLayer.translate((float)idx, (float)index) : null
      );
   }

   public final AtlasTileUpload getAtlasUpload() {
      return this.atlasUpload;
   }

   public final float getAlternateFactor() {
      return this.alternateFactor;
   }

   public final float getPrimaryFactor() {
      return this.primaryFactor;
   }

   public final float getFactor() {
      return this.factor;
   }

   public final float getSecondaryFactor() {
      return this.secondaryFactor;
   }

   public final boolean isClipLayer(RoundedRectClipBounds roundedRectClipBounds) {
      if (this.clipLayer == null) {
         return false;
      } else {
         RoundedRectClipBounds clipLayer2 = this.clipLayer;
         return !clipLayer2.fullyContains(roundedRectClipBounds) && !roundedRectClipBounds.fullyContains(clipLayer2);
      }
   }

   public final ComposeClipMask createClipLayer(RoundedRectClipBounds roundedRectClipBounds) {
      return new ComposeClipMask(this.factor, this.primaryFactor, this.secondaryFactor, this.alternateFactor, this.clipLayer, this.atlasUpload, roundedRectClipBounds);
   }

   public static final class Companion {
      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final ComposeClipMask createFactor(float floatVal, float floatVal2) {
         return new ComposeClipMask(0.0F, 0.0F, floatVal, floatVal2);
      }
   }

   public ComposeClipMask(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      this(floatVal, floatVal2, floatVal3, floatVal4, (RoundedRectClipBounds) null, (AtlasTileUpload) null, (RoundedRectClipBounds) null, 112, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
