package zip.nebula.client.ui.render.gpu;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Shader;
import androidx.compose.ui.graphics.colorspace.ColorSpaces;
import java.awt.Font;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import kotlin.Unit;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import org.lwjgl.system.MemoryUtil;
import zip.nebula.client.ui.compose.runtime.NebulaComposeCanvas;
import zip.nebula.client.ui.font.FontFace;
import zip.nebula.client.ui.font.GlyphAtlasEntry;
import zip.nebula.client.ui.font.GlyphRun;
import zip.nebula.client.ui.font.MsdfGlyphGenerator;
import zip.nebula.client.ui.font.TrueTypeHintingCache;
import zip.nebula.client.ui.image.TextureAtlasAllocator;
import zip.nebula.client.ui.shader.NebulaPlatformShader;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.render.canvas.CanvasTransformState;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.render.world.ComposeGraphicsConversions;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
public final class CanvasGlyphRenderer {

    public final NebulaComposeCanvas canvas;

    public final CanvasTransformState matrixStack;

    public final ComposePaintPipeline paintPreparer;


    public static final Unit drawGlyphRunCallback(CanvasGlyphRenderer canvasGlyphRenderer, GlyphRun glyphRun, float floatVal, float floatVal2, NebulaPaint nebulaPaint) {
        canvasGlyphRenderer.drawGlyphRun(glyphRun, floatVal, floatVal2, nebulaPaint);
        return Unit.INSTANCE;
    }

    private float computeQuantizedLuminance(NebulaPaint nebulaPaint) {
        long val = nebulaPaint.getShader() != null ? ComposeGraphicsReflectBridge.ColorKt_Color$default(0.5F, 0.5F, 0.5F, 0.0F, null, 24, null) : ComposeGraphicsReflectBridge.Color_convert_vNxB06k(nebulaPaint.getColor_0d7_KjU(), ColorSpaces.INSTANCE.getSrgb());
        int idx = MathKt.roundToInt(ComposeGraphics.colorRed(val) * 255.0F);
        int index = MathKt.roundToInt(ComposeGraphics.colorGreen(val) * 255.0F);
        int index2 = MathKt.roundToInt(ComposeGraphics.colorBlue(val) * 255.0F);
        int index3 = idx * 54 + index * 183 + index2 * 19 >> 8;
        int index4 = index3 >> 5 << 5;
        return (float) (index4 | index4 >> 3 | index4 >> 6) / 255.0F;
    }

    private void drawSubpixelGlyphRun(GlyphRun glyphRun, float floatVal, float floatVal2, NebulaPaint nebulaPaint, float floatVal3) {
        float[] floatVals;
        NebulaPaint nebulaPaint2;
        label101: {
            floatVals = this.matrixStack.getMatrix();
            Shader shader = nebulaPaint.getShader();
            if (shader != null) {
                Shader shader2 = shader;
                NebulaPaint nebulaPaint3 = nebulaPaint.getNebulaPaint();
                nebulaPaint3.setShader(new Shader(new NebulaPlatformShader.TransformedShader(ComposeGraphicsConversions.asNebulaShader(shader2), ComposeGraphicsReflectBridge.Matrix_constructor_impl(Arrays.copyOf(floatVals, floatVals.length)), null)));
                nebulaPaint2 = nebulaPaint3;
                if (nebulaPaint3 != null) {
                    break label101;
                }
            }
            nebulaPaint2 = nebulaPaint;
        }
        NebulaPaint nebulaPaint4 = nebulaPaint2;
        if (this.paintPreparer.isComposePaint(nebulaPaint4)) {
            NebulaBlurFilter strokeStyle = nebulaPaint.getStrokeStyle();
            float amount = (strokeStyle != null ? strokeStyle.getRadius() : 0.0F) * floatVals[0];
            float amount2 = this.computeQuantizedLuminance(nebulaPaint4);
            int idx = TrueTypeHintingCache.INSTANCE.resolveCount(floatVal3);
            boolean flag = glyphRun.getEmboldenStrength() > 0.0F;
            byte sizeDp = 4;
            float[] floatVals2 = new float[glyphRun.getGlyphCount()];
            float[] floatVals3 = new float[glyphRun.getGlyphCount()];
            int index = 0;
            for (int i = glyphRun.getGlyphCount(); index < i; index++) {
                floatVals2[index] = this.matrixStack.mapX(floatVal + glyphRun.getXPositions()[index], floatVal2 + glyphRun.getYPositions()[index]);
                floatVals3[index] = this.matrixStack.mapY(floatVal + glyphRun.getXPositions()[index], floatVal2 + glyphRun.getYPositions()[index]);
            }
            CanvasTransformState matrixStack2 = this.matrixStack;
            float[] matrix = matrixStack2.getMatrix();
            float[] floatVals4 = new float[16];
            CanvasTransformState.COMPANION.setIdentity(floatVals4);
            matrixStack2.setMatrix(floatVals4);
            try {
                int index2 = 0;
                for (int j = glyphRun.getGlyphCount(); index2 < j; index2++) {
                    float amount3 = (float) Math.floor((double) floatVals2[index2]);
                    int index3 = MathKt.roundToInt((floatVals2[index2] - amount3) * (float) sizeDp);
                    if (index3 == sizeDp) {
                        amount3++;
                        index3 = 0;
                    }
                    float amount4 = (float) MathKt.roundToInt(floatVals3[index2]);
                    TrueTypeHintingCache.SecondaryStateData secondaryStateData = amount > 0.0F ? TrueTypeHintingCache.INSTANCE.resolveFontFace(glyphRun.getFont(), glyphRun.getGlyphIds()[index2], idx, index3, flag, amount) : TrueTypeHintingCache.INSTANCE.resolveFontFaceAlt(glyphRun.getFont(), glyphRun.getGlyphIds()[index2], idx, index3, flag);
                    if (secondaryStateData != null) {
                        TrueTypeHintingCache.SecondaryStateData secondaryStateData2 = secondaryStateData;
                        TextureAtlasAllocator.GpuTextureHolderHolder nestedState = secondaryStateData2.getNestedState();
                        float amount5 = amount3 + (float) secondaryStateData2.getCount();
                        float amount6 = amount4 - (float) secondaryStateData2.getPrimaryCount();
                        this.paintPreparer.processCount(3, 4, amount5, amount6, amount5 + (float) secondaryStateData2.getSecondaryCount(), amount6 + (float) secondaryStateData2.getAlternateCount(), 0.0F, nestedState.getRatio(), nestedState.getRatioPrimary(), nestedState.getRatioSecondary(), nestedState.getRatioFallback(), 3.0F, amount2, 0.0F, 0.0F, 0.0F, new TextureBindingContent(nestedState.getGpuTextureHolder().getTextureView(), ComposeGpuResources.INSTANCE.getGpuSamplerPrimary()));
                    }
                }
            } finally {
                matrixStack2.setMatrix(matrix);
            }
        }
    }

    private List buildGlyphQuads(GlyphRun glyphRun, float floatVal, float floatVal2, NebulaPaint nebulaPaint) {
        ArrayList list = new ArrayList();
        float[] matrix = this.matrixStack.getMatrix();
        float amount = (float) Math.sqrt((double) Math.abs(matrix[0] * matrix[5] - matrix[1] * matrix[4]));
        float amount2 = glyphRun.getFontSize() * amount;
        boolean flag = this.matrixStack.isAxisAligned() && matrix[0] > 0.0F && Math.abs(matrix[0] - matrix[5]) < 1.0E-4F;
        if (flag && amount2 <= 256.0F) {
            int idx = TrueTypeHintingCache.INSTANCE.resolveCount(amount2);
            int index = 0;
            int glyphCount = glyphRun.getGlyphCount();
            float[] floatVals;
            for (floatVals = new float[glyphCount]; index < glyphCount; index++) {
                floatVals[index] = this.matrixStack.mapX(floatVal + glyphRun.getXPositions()[index], floatVal2 + glyphRun.getYPositions()[index]);
            }
            float[] floatVals2 = floatVals;
            glyphCount = 0;
            int glyphCount2 = glyphRun.getGlyphCount();
            float[] floatVals3;
            for (floatVals3 = new float[glyphCount2]; glyphCount < glyphCount2; glyphCount++) {
                floatVals3[glyphCount] = this.matrixStack.mapY(floatVal + glyphRun.getXPositions()[glyphCount], floatVal2 + glyphRun.getYPositions()[glyphCount]);
            }
            float[] floatVals4 = floatVals3;
            CanvasTransformState matrixStack2 = this.matrixStack;
            floatVals3 = matrixStack2.getMatrix();
            float[] floatVals5 = new float[16];
            CanvasTransformState.COMPANION.setIdentity(floatVals5);
            matrixStack2.setMatrix(floatVals5);
            try {
                int index2 = 0;
                for (int i = glyphRun.getGlyphCount(); index2 < i; index2++) {
                    TrueTypeHintingCache.SecondaryStateData secondaryStateData = TrueTypeHintingCache.INSTANCE.resolveFontFaceAlt(glyphRun.getFont(), glyphRun.getGlyphIds()[index2], idx, 0, false);
                    if (secondaryStateData != null) {
                        TrueTypeHintingCache.SecondaryStateData secondaryStateData2 = secondaryStateData;
                        if (!secondaryStateData2.isEnabled()) {
                            list.add(index2);
                        } else {
                            float amount3 = (float) MathKt.roundToInt(floatVals2[index2]) + (float) secondaryStateData2.getCount();
                            float amount4 = (float) MathKt.roundToInt(floatVals4[index2]) - (float) secondaryStateData2.getPrimaryCount();
                            TextureAtlasAllocator.GpuTextureHolderHolder nestedState = secondaryStateData2.getNestedState();
                            this.paintPreparer.processTextureBinding(new TextureBindingContent(nestedState.getGpuTextureHolder().getTextureView(), ComposeGpuResources.INSTANCE.getGpuSamplerPrimary()), nestedState.getRatio(), nestedState.getRatioPrimary(), nestedState.getRatioSecondary(), nestedState.getRatioFallback(), amount3, amount4, amount3 + (float) secondaryStateData2.getSecondaryCount(), amount4 + (float) secondaryStateData2.getAlternateCount(), nebulaPaint, 0, 0.0F);
                        }
                    }
                }
            } finally {
                matrixStack2.setMatrix(floatVals3);
            }
            return list;
        } else {
            float amount5 = RangesKt.coerceAtLeast(Math.min(amount2, 256.0F), 1.0F);
            int index3 = TrueTypeHintingCache.INSTANCE.resolveCount(amount5);
            float amount6 = glyphRun.getFontSize() / ((float) index3 / 4.0F);
            int index4 = 0;
            for (int j = glyphRun.getGlyphCount(); index4 < j; index4++) {
                TrueTypeHintingCache.SecondaryStateData secondaryStateData3 = TrueTypeHintingCache.INSTANCE.resolveFontFaceAlt(glyphRun.getFont(), glyphRun.getGlyphIds()[index4], index3, 0, false);
                if (secondaryStateData3 != null) {
                    TrueTypeHintingCache.SecondaryStateData secondaryStateData4 = secondaryStateData3;
                    if (!secondaryStateData4.isEnabled()) {
                        list.add(index4);
                    } else {
                        float amount7 = floatVal + glyphRun.getXPositions()[index4] + (float) secondaryStateData4.getCount() * amount6;
                        float amount8 = floatVal2 + glyphRun.getYPositions()[index4] - (float) secondaryStateData4.getPrimaryCount() * amount6;
                        TextureAtlasAllocator.GpuTextureHolderHolder nestedState2 = secondaryStateData4.getNestedState();
                        this.paintPreparer.processTextureBinding(new TextureBindingContent(nestedState2.getGpuTextureHolder().getTextureView(), ComposeGpuResources.INSTANCE.getGpuSamplerPrimary()), nestedState2.getRatio(), nestedState2.getRatioPrimary(), nestedState2.getRatioSecondary(), nestedState2.getRatioFallback(), amount7, amount8, amount7 + (float) secondaryStateData4.getSecondaryCount() * amount6, amount8 + (float) secondaryStateData4.getAlternateCount() * amount6, nebulaPaint, 0, 0.0F);
                    }
                }
            }
            return list;
        }
    }

    private boolean canUseAxisAlignedSubpixel(GlyphRun glyphRun) {
        float amount = this.matrixStack.getMatrix()[0];
        boolean flag = this.matrixStack.isAxisAligned() && amount > 0.0F && Math.abs(amount - this.matrixStack.getMatrix()[5]) < 1.0E-4F;
        return flag && !glyphRun.getFont().isPrimaryEnabled() && glyphRun.getSkewX() == 0.0F && glyphRun.getFontSize() * amount <= 64.0F;
    }

    public CanvasGlyphRenderer(NebulaComposeCanvas canvas2, CanvasTransformState matrixStack2, ComposePaintPipeline paintPreparer2) {
        this.canvas = canvas2;
        this.matrixStack = matrixStack2;
        this.paintPreparer = paintPreparer2;
    }

    public final void drawGlyphRun(GlyphRun glyphRun, float floatVal, float floatVal2, NebulaPaint nebulaPaint2) {
        float[] floatVals = null;
        float[] floatVals2 = null;
        if (nebulaPaint2.getStrokeStyle() != null && glyphRun.getGlyphCount() > 0 && !this.canUseAxisAlignedSubpixel(glyphRun)) {
            float fontSize = glyphRun.getFontSize();
            float POSITIVE_INFINITY = Float.POSITIVE_INFINITY;
            float NEGATIVE_INFINITY = Float.NEGATIVE_INFINITY;
            int idx = 0;
            for (int i = glyphRun.getGlyphCount(); idx < i; idx++) {
                POSITIVE_INFINITY = Math.min(POSITIVE_INFINITY, glyphRun.getXPositions()[idx]);
                NEGATIVE_INFINITY = Math.max(NEGATIVE_INFINITY, glyphRun.getXPositions()[idx]);
            }
            Rect rect = new Rect(floatVal + POSITIVE_INFINITY - fontSize, floatVal2 - fontSize * 1.5F, floatVal + NEGATIVE_INFINITY + fontSize * 2.0F, floatVal2 + fontSize);
            if (this.canvas.drawWithBlurFilter(nebulaPaint2, rect, ((kotlin.jvm.functions.Function1) nebulaPaint -> CanvasGlyphRenderer.drawGlyphRunCallback(this, glyphRun, floatVal, floatVal2, (NebulaPaint) nebulaPaint)))) {
                return;
            }
        }
        if (!glyphRun.getFont().isPrimaryEnabled()) {
            this.drawOutlineGlyphRun(glyphRun, floatVal, floatVal2, nebulaPaint2);
        } else {
            List list = this.buildGlyphQuads(glyphRun, floatVal, floatVal2, nebulaPaint2);
            if (!list.isEmpty()) {
                FontFace font = glyphRun.getFont();
                float fontSize2 = glyphRun.getFontSize();
                int index = 0;
                int count = list.size();
                int[] idxs = new int[count];
                float amount = fontSize2;
                FontFace fontFace;
                for (fontFace = font; index < count; index++) {
                    idxs[index] = glyphRun.getGlyphIds()[((Number) list.get(index)).intValue()];
                }
                index = 0;
                count = list.size();
                for (floatVals = new float[count]; index < count; index++) {
                    floatVals[index] = glyphRun.getXPositions()[((Number) list.get(index)).intValue()];
                }
                index = 0;
                count = list.size();
                for (floatVals2 = new float[count]; index < count; index++) {
                    floatVals2[index] = glyphRun.getYPositions()[((Number) list.get(index)).intValue()];
                }
                int count2 = list.size();
                float skewX = glyphRun.getSkewX();
                float emboldenStrength = glyphRun.getEmboldenStrength();
                int index2 = count2;
                this.drawOutlineGlyphRun(new GlyphRun(fontFace, amount, idxs, floatVals, floatVals2, index2, emboldenStrength, skewX), floatVal, floatVal2, nebulaPaint2);
            }
        }
    }

    private void drawOutlineGlyphRun(GlyphRun glyphRun, float floatVal, float floatVal2, NebulaPaint nebulaPaint) {
        float amount = this.matrixStack.getMatrix()[0];
        boolean flag = this.matrixStack.isAxisAligned() && amount > 0.0F && Math.abs(amount - this.matrixStack.getMatrix()[5]) < 1.0E-4F;
        float amount2 = glyphRun.getFontSize() * amount;
        if (flag && glyphRun.getSkewX() == 0.0F && amount2 <= 64.0F) {
            this.drawSubpixelGlyphRun(glyphRun, floatVal, floatVal2, nebulaPaint, amount2);
        } else if (this.paintPreparer.isComposePaint(nebulaPaint)) {
            boolean matched = glyphRun.getSkewX() != 0.0F;
            float amount3 = floatVal;
            float amount4 = floatVal2;
            if (matched) {
                this.canvas.save();
                this.canvas.translate(floatVal, floatVal2);
                this.canvas.skew(glyphRun.getSkewX(), 0.0F);
                amount3 = 0.0F;
                amount4 = 0.0F;
            }
            float fontSize = glyphRun.getFontSize();
            int idx = 0;
            for (int i = glyphRun.getGlyphCount(); idx < i; idx++) {
                GlyphAtlasEntry glyphAtlasEntry = CanvasGlyphRenderer.GlyphWarmupWorker.INSTANCE.resolveFontFace(glyphRun.getFont(), glyphRun.getGlyphIds()[idx]);
                if (glyphAtlasEntry != null) {
                    GlyphAtlasEntry glyphAtlasEntry2 = glyphAtlasEntry;
                    float amount5 = amount3 + glyphRun.getXPositions()[idx];
                    float amount6 = amount4 + glyphRun.getYPositions()[idx];
                    TextureAtlasAllocator.GpuTextureHolderHolder atlasRegion = glyphAtlasEntry2.getAtlasRegion();
                    this.paintPreparer.processCount(3, 4, amount5 + glyphAtlasEntry2.getPlaneLeft() * fontSize, amount6 + glyphAtlasEntry2.getPlaneTop() * fontSize, amount5 + glyphAtlasEntry2.getPlaneRight() * fontSize, amount6 + glyphAtlasEntry2.getPlaneBottom() * fontSize, 0.0F, atlasRegion.getRatio(), atlasRegion.getRatioPrimary(), atlasRegion.getRatioSecondary(), atlasRegion.getRatioFallback(), 2.0F, glyphAtlasEntry2.getSdfSpread(), glyphRun.getEmboldenStrength(), 0.0F, 0.0F, new TextureBindingContent(atlasRegion.getGpuTextureHolder().getTextureView(), ComposeGpuResources.INSTANCE.getGpuSamplerPrimary()));
                }
            }
            if (matched) {
                this.canvas.restore();
            }
        }
    }

   public final static class GlyphWarmupWorker {
      public static final CanvasGlyphRenderer.GlyphWarmupWorker INSTANCE = new CanvasGlyphRenderer.GlyphWarmupWorker();
      public static final ConcurrentHashMap concurrentMap = new ConcurrentHashMap();
      public static final HashMap entryMap = new HashMap();
      public static final ExecutorService workerExecutor = Executors.newSingleThreadExecutor(((java.util.concurrent.ThreadFactory) CanvasGlyphRenderer.GlyphWarmupWorker::resolveNebulaGlyph));

      public static final Thread resolveNebulaGlyph(Runnable task) {
         Thread thread = new Thread(task, "Nebula glyph warmup");
         thread.setDaemon(true);
         thread.setPriority(1);
         return thread;
      }

      public final GlyphAtlasEntry resolveFontFace(FontFace fontFace, int idx) {
         CanvasGlyphRenderer.GlyphWarmupWorker.Key key = new CanvasGlyphRenderer.GlyphWarmupWorker.Key(fontFace.getText(), idx);
         TextureAtlasAllocator transientItem = ComposeGpuResources.INSTANCE.getTransientItem();
         Object glyphAtlasEntry = entryMap.get(key);
         if (glyphAtlasEntry != null) {
            GlyphAtlasEntry glyphAtlasEntry2 = ((GlyphAtlasEntry) glyphAtlasEntry);
            if (transientItem.computeGpuTextureHolderHolder(key) != null) {
               return glyphAtlasEntry2;
            }
         }

         ConcurrentMap concurrentMap2 = concurrentMap;
         glyphAtlasEntry = concurrentMap2.get(key);
         if (glyphAtlasEntry == null) {
            Object stateData = INSTANCE.resolveFontFacePrimary(fontFace, idx);
            glyphAtlasEntry = concurrentMap2.putIfAbsent(key, ((CanvasGlyphRenderer.GlyphWarmupWorker.StateData) stateData));
            if (glyphAtlasEntry == null) {
               glyphAtlasEntry = ((stateData));
            }
         }

         Object stateData2 = (glyphAtlasEntry);
         byte[] flagByteArray = ((CanvasGlyphRenderer.GlyphWarmupWorker.StateData) stateData2).getFlagByteArray();
         if (flagByteArray == null) {
            return null;
         } else {
            byte[] byteVals = flagByteArray;
            ByteBuffer byteBuffer = MemoryUtil.memAlloc(byteVals.length);
            byteBuffer.put(byteVals).flip();
            TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder = transientItem.computeGpuTextureHolderHolderPrimary(key, ((CanvasGlyphRenderer.GlyphWarmupWorker.StateData) stateData2).getCount(), ((CanvasGlyphRenderer.GlyphWarmupWorker.StateData) stateData2).getPrimaryCount(), byteBuffer);
            float amount = 64.0F;
            GlyphAtlasEntry glyphAtlasEntry3 = new GlyphAtlasEntry(
               gpuTextureHolderHolder,
               (float)((CanvasGlyphRenderer.GlyphWarmupWorker.StateData) stateData2).getSecondaryCount() / amount,
               (float)((CanvasGlyphRenderer.GlyphWarmupWorker.StateData) stateData2).getAlternateCount() / amount,
               (float)(((CanvasGlyphRenderer.GlyphWarmupWorker.StateData) stateData2).getSecondaryCount() + ((CanvasGlyphRenderer.GlyphWarmupWorker.StateData) stateData2).getCount()) / amount,
               (float)(((CanvasGlyphRenderer.GlyphWarmupWorker.StateData) stateData2).getAlternateCount() + ((CanvasGlyphRenderer.GlyphWarmupWorker.StateData) stateData2).getPrimaryCount()) / amount,
               4.0F
            );
            entryMap.put(key, glyphAtlasEntry3);
            return glyphAtlasEntry3;
         }
      }

      private CanvasGlyphRenderer.GlyphWarmupWorker.StateData resolveFontFacePrimary(FontFace fontFace, int idx) {
         Font awtFont = fontFace.getAwtFont();
         FontRenderContext fontRenderContext = FontFace.COMPANION.getFontRenderContext();
         int[] idxs = new int[]{idx};
         GlyphVector glyphVector = awtFont.createGlyphVector(fontRenderContext, idxs);
         Shape glyphOutline = glyphVector.getGlyphOutline(0);
         Rectangle2D bounds2D = glyphOutline.getBounds2D();
         if (bounds2D.isEmpty()) {
            return new CanvasGlyphRenderer.GlyphWarmupWorker.StateData(0, 0, 0, 0, null);
         } else {
            int index = (int)Math.floor(bounds2D.getMinX()) - 3;
            int index2 = (int)Math.floor(bounds2D.getMinY()) - 3;
            int index3 = (int)Math.ceil(bounds2D.getMaxX()) + 3 - index;
            int index4 = (int)Math.ceil(bounds2D.getMaxY()) + 3 - index2;
            byte[] byteVals = MsdfGlyphGenerator.INSTANCE.generateMsdfBitmap(glyphOutline, index3, index4, (double)index, (double)index2, 4.0);
            return new CanvasGlyphRenderer.GlyphWarmupWorker.StateData(index3, index4, index, index2, byteVals);
         }
      }

      public static final class StateData {
         public final int count;
         public final int primaryCount;
         public final int secondaryCount;
         public final int alternateCount;
         public final byte[] flagByteArray;

         public final byte[] getFlagByteArray() {
            return this.flagByteArray;
         }

         public final int getCount() {
            return this.count;
         }

         public final int getAlternateCount() {
            return this.alternateCount;
         }

         public final int getPrimaryCount() {
            return this.primaryCount;
         }

         public final int getSecondaryCount() {
            return this.secondaryCount;
         }

         public StateData(int count2, int primaryCount2, int secondaryCount2, int alternateCount2, byte[] flagByteArray2) {
            this.count = count2;
            this.primaryCount = primaryCount2;
            this.secondaryCount = secondaryCount2;
            this.alternateCount = alternateCount2;
            this.flagByteArray = flagByteArray2;
         }
      }

      public static final class Key {
         public final String face;
         public final int glyph;

         public Key(String face2, int glyph2) {
            this.face = face2;
            this.glyph = glyph2;
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof CanvasGlyphRenderer.GlyphWarmupWorker.Key)) {
               return false;
            } else {
               CanvasGlyphRenderer.GlyphWarmupWorker.Key key = (CanvasGlyphRenderer.GlyphWarmupWorker.Key)other;
               return (Objects.equals(this.face, key.face)) && (this.glyph == key.glyph);
            }
         }

         @Override
         public String toString() {
            return "Key(face=" + this.face + ", glyph=" + this.glyph + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.face.hashCode();
            return idx * 31 + Integer.hashCode(this.glyph);
         }
      }
   }
}
