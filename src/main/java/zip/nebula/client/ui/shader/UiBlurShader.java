package zip.nebula.client.ui.shader;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.BlendMode;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.ArrayList;
import java.util.Iterator;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import zip.nebula.client.ui.compose.runtime.NebulaComposeCanvas;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.gpu.ComposeOffscreenBuffer;
import zip.nebula.client.ui.render.gpu.GpuTextureResource;
import zip.nebula.client.ui.render.world.OffscreenComposeSink;
import zip.nebula.client.ui.render.gpu.TextureBindingContent;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class UiBlurShader {
   public static final UiBlurShader INSTANCE = new UiBlurShader();
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) UiBlurShader::resolveUiBlur));

   private int resolveCountForRatio(float floatVal, boolean flag) {
      return flag ? (int)((float)Math.ceil((double)(3.0F * floatVal))) : 0;
   }

   public final Pair resolvePairForCount(int idx, int offset, float floatVal, boolean flag) {
      int index = this.resolveCountForRatio(floatVal);
      int index2 = this.resolveCountForRatio(floatVal, flag);
      return TuplesKt.to(
         Math.max(1, (int)((float)Math.ceil((double)(((float)idx + 2.0F * (float)index2) / (float)index)))),
         Math.max(1, (int)((float)Math.ceil((double)(((float)offset + 2.0F * (float)index2) / (float)index))))
      );
   }

   public static UiBlurShader.DataHolder computeDataHolder(
      UiBlurShader uiBlurShader,
      GpuTextureResource gpuTextureResource,
      int idx,
      int index,
      float floatVal,
      float floatVal2,
      boolean flag,
      int[] idxs,
      GpuTextureResource gpuTextureResource2,
      boolean flag2,
      Function1 callback,
      int offset,
      Object obj
   ) {
      if ((offset & 64) != 0) {
         idxs = null;
      }

      if ((offset & 128) != 0) {
         gpuTextureResource2 = null;
      }

      if ((offset & 256) != 0) {
         flag2 = false;
      }

      if ((offset & 512) != 0) {
         callback = ((kotlin.jvm.functions.Function1) (_a0) -> { ((ComposeGpuResources)(ComposeGpuResources.INSTANCE)).registerOffscreenBuffer(((zip.nebula.client.ui.render.gpu.ComposeOffscreenBuffer) _a0)); return kotlin.Unit.INSTANCE; });
      }

      return uiBlurShader.resolveDataHolderForContext(gpuTextureResource, idx, index, floatVal, floatVal2, flag, idxs, gpuTextureResource2, flag2, callback);
   }

   public static final RenderPipeline resolveUiBlur() {
      return ComposeUiPipelines.INSTANCE.getRenderPipeline("ui_blur", "compose/ui_blur", ComposeGraphics.blendModeSrc());
   }

   public final int resolveCountForRatio(float floatVal) {
      byte sizeDp = 1;

      while (sizeDp < 16 && floatVal / (float)sizeDp > 8.0F) {
         sizeDp *= 2;
      }

      return sizeDp;
   }

   public final UiBlurShader.DataHolder resolveDataHolderForContext(
      GpuTextureResource gpuTextureResource, int idx, int offset, float floatVal, float floatVal2, boolean flag, int[] idxs, GpuTextureResource gpuTextureResource2, boolean flag2, Function1 callback
   ) {
      float amount = Math.max(floatVal, floatVal2);
      int index = this.resolveCountForRatio(amount);
      int index2 = this.resolveCountForRatio(amount, flag);
      Pair pair = this.resolvePairForCount(idx, offset, amount, flag);
      int index3 = ((Number)pair.component1()).intValue();
      int index4 = ((Number)pair.component2()).intValue();
      float amount2 = flag ? 1.0F : (flag2 ? 2.0F : 0.0F);
      ArrayList list = new ArrayList();
      if (index > 1) {
         list.add(new UiBlurShader.RatioHolder(1.0F, 0.0F, 0.0F, (float)index, 0));
      }

      Pair[] pairs = new Pair[]{TuplesKt.to(floatVal, true), TuplesKt.to(floatVal2, false)};

      for (Pair pair2 : CollectionsKt.listOf(pairs)) {
         float amount3 = KotlinReflectBridge.unboxFloat(pair2.component1());
         boolean matched = (Boolean)pair2.component2();
         float amount4 = amount3 / (float)index;
         if (!(amount4 <= 0.05F)) {
            list.add(new UiBlurShader.RatioHolder(0.0F, matched ? 1.0F : 0.0F, matched ? 0.0F : 1.0F, amount4, Math.min((int)((float)Math.ceil((double)(3.0F * amount4))), 24)));
         }
      }

      if (list.isEmpty()) {
         list.add(new UiBlurShader.RatioHolder(0.0F, 1.0F, 0.0F, 1.0F, 0));
      }

      int[] idxs2 = new int[]{0, 0, index3, index4};
      int[] idxs3 = idxs2;
      if (idxs != null) {
         int[] idxs4 = new int[]{
            Math.max(0, (int)((float)Math.floor((double)((float)(idxs[0] + index2) / (float)index))) - 1),
            Math.max(0, (int)((float)Math.floor((double)((float)(idxs[1] + index2) / (float)index))) - 1),
            Math.min(index3, (int)((float)Math.ceil((double)((float)(idxs[2] + index2) / (float)index))) + 1),
            Math.min(index4, (int)((float)Math.ceil((double)((float)(idxs[3] + index2) / (float)index))) + 1)
         };
         idxs3 = idxs4;
      }

      int[][] idxsArr = new int[list.size()][];
      int index5 = list.size() + -1;
      if (0 <= index5) {
         do {
            int index6 = index5--;
            UiBlurShader.RatioHolder ratioHolder = (UiBlurShader.RatioHolder)list.get(index6);
            idxsArr[index6] = idxs3;
            int index7 = ratioHolder.getRatioPrimary() > 0.0F ? ratioHolder.getCount() : 0;
            int index8 = ratioHolder.getRatioSecondary() > 0.0F ? ratioHolder.getCount() : 0;
            int[] idxs5 = new int[]{
               Math.max(0, idxs3[0] - index7), Math.max(0, idxs3[1] - index8), Math.min(index3, idxs3[2] + index7), Math.min(index4, idxs3[3] + index8)
            };
            idxs3 = idxs5;
         } while (0 <= index5);
      }

      GpuTextureResource gpuTextureResource3 = gpuTextureResource;
      int index9 = idx;
      int index10 = offset;
      Iterator it = list.iterator();

      for (int i = 0; it.hasNext(); index10 = index4) {
         int index11 = i++;
         UiBlurShader.RatioHolder ratioHolder2 = (UiBlurShader.RatioHolder)it.next();
         int[] idxs6 = idxsArr[index11];
         boolean matched2 = index11 == 0;
         GpuTextureResource gpuTextureResource4 = index11 == CollectionsKt.getLastIndex(list) && gpuTextureResource2 != null
            ? gpuTextureResource2
            : ComposeGpuResources.INSTANCE.getDynamicTransforms().resolveNebulaComposeLayer(index3, index4);
         ComposeOffscreenBuffer composeOffscreenBuffer = new ComposeOffscreenBuffer(gpuTextureResource4, index3, index4, ComposeGpuResources.INSTANCE.getVertexBatch());
         composeOffscreenBuffer.setEnabled(false);
         NebulaComposeCanvas nebulaComposeCanvas = new NebulaComposeCanvas(new OffscreenComposeSink(composeOffscreenBuffer), index3, index4);
         float amount5 = matched2 ? (float)index : 1.0F;
         float amount6 = matched2 ? -((float)index2) : 0.0F;
         RenderPipeline renderPipeline = this.getRenderPipeline();
         TextureBindingContent textureBindingContent = new TextureBindingContent(gpuTextureResource3.getTextureView(), ComposeGpuResources.INSTANCE.getGpuSamplerPrimary());
         Rect rect = new Rect((float)idxs6[0], (float)idxs6[1], (float)idxs6[2], (float)idxs6[3]);
         float[] floatVals = new float[]{ratioHolder2.getRatio(), amount2, (float)index9, (float)index10};
         float[] floatVals2 = new float[]{amount5, amount5, amount6, amount6};
         float[] floatVals3 = new float[]{ratioHolder2.getRatioPrimary(), ratioHolder2.getRatioSecondary(), ratioHolder2.getRatioFallback(), (float)ratioHolder2.getCount()};
         nebulaComposeCanvas.drawCustomPipelineQuad(renderPipeline, textureBindingContent, rect, floatVals, floatVals2, floatVals3);
         nebulaComposeCanvas.flushAndRestoreAll();
         callback.invoke(composeOffscreenBuffer);
         gpuTextureResource3 = gpuTextureResource4;
         index9 = index3;
      }

      return new UiBlurShader.DataHolder(gpuTextureResource3, index3, index4, index, index2);
   }

   private RenderPipeline getRenderPipeline() {
      Lazy lazy = lazyValue;
      return (RenderPipeline)lazy.getValue();
   }

   public static final class RatioHolder {
      public final float ratio;
      public final float ratioPrimary;
      public final float ratioSecondary;
      public final float ratioFallback;
      public final int count;

      public final int getCount() {
         return this.count;
      }

      public final float getRatio() {
         return this.ratio;
      }

      public final float getRatioPrimary() {
         return this.ratioPrimary;
      }

      public RatioHolder(float ratio2, float ratioPrimary2, float ratioSecondary2, float ratioFallback2, int count2) {
         this.ratio = ratio2;
         this.ratioPrimary = ratioPrimary2;
         this.ratioSecondary = ratioSecondary2;
         this.ratioFallback = ratioFallback2;
         this.count = count2;
      }

      public final float getRatioFallback() {
         return this.ratioFallback;
      }

      public final float getRatioSecondary() {
         return this.ratioSecondary;
      }
   }


   public static final class DataHolder {
      public final GpuTextureResource context;
      public final int count;
      public final int countPrimary;
      public final int countSecondary;
      public final int countFallback;
      public static final int COUNT = 8;

      public final int getCountFallback() {
         return this.countFallback;
      }

      public final int getCount() {
         return this.count;
      }

      public final GpuTextureResource getContext() {
         return this.context;
      }

      public DataHolder(GpuTextureResource context2, int count2, int countPrimary2, int countSecondary2, int countFallback2) {
         this.context = context2;
         this.count = count2;
         this.countPrimary = countPrimary2;
         this.countSecondary = countSecondary2;
         this.countFallback = countFallback2;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      public final int getCountSecondary() {
         return this.countSecondary;
      }
   }
}
