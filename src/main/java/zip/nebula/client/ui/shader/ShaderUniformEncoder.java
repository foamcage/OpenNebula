package zip.nebula.client.ui.shader;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.graphics.BlendMode;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorFilter;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.TileMode;
import androidx.compose.ui.graphics.colorspace.ColorSpaces;
import androidx.compose.ui.graphics.platform.PlatformColorFilter;
import androidx.compose.ui.graphics.platform.PlatformColorFilter_nonAndroidKt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.runtime.ComposePrimitiveBuffer;
import zip.nebula.client.ui.image.ComposeImageTextureCache;
import zip.nebula.client.ui.image.TextureAtlasRegion;
import zip.nebula.client.ui.render.world.NebulaColorFilter;
import zip.nebula.client.ui.render.gpu.TextureBindingContent;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class ShaderUniformEncoder {

    public static final ShaderUniformEncoder INSTANCE = new ShaderUniformEncoder();

    public static final IdentityHashMap shaderCache = new IdentityHashMap();

    public static final IdentityHashMap colorFilterCache = new IdentityHashMap();

    public static long cachedFrameId = -1L;

    public static final List BLEND_MODES;

    private int encodeMeshGradient(NebulaPlatformShader.RuntimeProgramShader runtimeProgramShader, float[] floatVals, ComposePrimitiveBuffer composePrimitiveBuffer) {
        int idx = composePrimitiveBuffer.transformCount(8);
        composePrimitiveBuffer.applyCount(idx, 5.0F, 0.0F, 0.0F, 0.0F);
        int index = idx + 1;
        long lastTimestamp = runtimeProgramShader.getLastTimestamp();
        int index2 = (int) (lastTimestamp >> 32);
        float amount = Float.intBitsToFloat(index2);
        lastTimestamp = runtimeProgramShader.getLastTimestamp();
        index2 = (int) (lastTimestamp & 4294967295L);
        composePrimitiveBuffer.applyCount(index, amount, Float.intBitsToFloat(index2), 0.0F, 0.0F);
        this.writeInverseAffine2D(composePrimitiveBuffer, idx + 2, floatVals);
        float[] scaleArray = runtimeProgramShader.getScaleArray();
        for (int i = 0; i < 4; i++) {
            composePrimitiveBuffer.applyCount(idx + 4 + i, scaleArray[i * 4], scaleArray[i * 4 + 1], scaleArray[i * 4 + 2], scaleArray[i * 4 + 3]);
        }
        return idx;
    }

    private void writeInverseAffine2D(ComposePrimitiveBuffer composePrimitiveBuffer, int idx, float[] floatVals) {
        if (floatVals == null) {
            composePrimitiveBuffer.applyCount(idx, 1.0F, 0.0F, 0.0F, 0.0F);
            composePrimitiveBuffer.applyCount(idx + 1, 0.0F, 1.0F, 0.0F, 0.0F);
        } else {
            float amount = floatVals[0];
            float amount2 = floatVals[1];
            float amount3 = floatVals[4];
            float amount4 = floatVals[5];
            float amount5 = floatVals[12];
            float amount6 = floatVals[13];
            float amount7 = amount * amount4 - amount2 * amount3;
            if (amount7 == 0.0F) {
                composePrimitiveBuffer.applyCount(idx, 0.0F, 0.0F, 0.0F, 0.0F);
                composePrimitiveBuffer.applyCount(idx + 1, 0.0F, 0.0F, 0.0F, 0.0F);
            } else {
                float amount8 = amount4 / amount7;
                float amount9 = -amount2 / amount7;
                float amount10 = -amount3 / amount7;
                float amount11 = amount / amount7;
                composePrimitiveBuffer.applyCount(idx, amount8, amount10, -(amount8 * amount5 + amount10 * amount6), 0.0F);
                composePrimitiveBuffer.applyCount(idx + 1, amount9, amount11, -(amount9 * amount5 + amount11 * amount6), 0.0F);
            }
        }
    }

    private ShaderUniformEncoder.EncodedShader encodeShaderRecursive(NebulaPlatformShader nebulaPlatformShader, float[] floatVals, ComposePrimitiveBuffer composePrimitiveBuffer) {
        return switch ((Object) (nebulaPlatformShader)) {
         case zip.nebula.client.ui.shader.NebulaPlatformShader.TransformedShader _ -> {
                    float[] floatVals2;
                    if (floatVals == null) {
                        floatVals2 = ((NebulaPlatformShader.TransformedShader) nebulaPlatformShader).getScaleArray();
                    } else {
                        float[] floatVals3 = ComposeGraphicsReflectBridge.Matrix_constructor_impl(Arrays.copyOf(floatVals, floatVals.length));
                        ComposeGraphicsReflectBridge.Matrix_timesAssign_58bKbWc(floatVals3, ((NebulaPlatformShader.TransformedShader) nebulaPlatformShader).getScaleArray());
                        floatVals2 = floatVals3;
                    }
                    float[] floatVals4 = floatVals2;
                    yield this.encodeShaderRecursive(((NebulaPlatformShader.TransformedShader) nebulaPlatformShader).getNebulaPlatformShader(), floatVals4, composePrimitiveBuffer);
                }
         case zip.nebula.client.ui.shader.NebulaPlatformShader.CompositeShader _ -> this.encodeShaderRecursive(((NebulaPlatformShader.CompositeShader) nebulaPlatformShader).getActiveNebulaPlatformShader(), floatVals, composePrimitiveBuffer);
         case zip.nebula.client.ui.shader.NebulaPlatformShader.GradientShader _ -> new ShaderUniformEncoder.EncodedShader(this.encodeGradientShader((NebulaPlatformShader.GradientShader) nebulaPlatformShader, floatVals, composePrimitiveBuffer), null);
         case zip.nebula.client.ui.shader.NebulaPlatformShader.ImageBitmapShader _ -> this.encodeImageShader((NebulaPlatformShader.ImageBitmapShader) nebulaPlatformShader, floatVals, composePrimitiveBuffer);
         case zip.nebula.client.ui.shader.NebulaPlatformShader.RuntimeProgramShader _ -> new ShaderUniformEncoder.EncodedShader(this.encodeMeshGradient((NebulaPlatformShader.RuntimeProgramShader) nebulaPlatformShader, floatVals, composePrimitiveBuffer), null);
         case null, default -> throw new NoWhenBranchMatchedException();
      };
    }

    private int encodeGradientShader(NebulaPlatformShader.GradientShader gradientShader, float[] floatVals, ComposePrimitiveBuffer composePrimitiveBuffer) {
        Pair pair = this.normalizeGradientStops(gradientShader.getItems(), gradientShader.getActiveItems());
        List list = (List) pair.component1();
        float[] floatVals2 = (float[]) pair.component2();
        int count = list.size();
        int idx = composePrimitiveBuffer.transformCount(4 + count + (count + 3) / 4);
        composePrimitiveBuffer.applyCount(idx, (float) gradientShader.getCounter(), (float) this.encodeTileMode(gradientShader.getActiveCounter()), (float) count, 0.0F);
        if (gradientShader.getCounter() == 1) {
            int index = idx + 1;
            long lastTimestamp = gradientShader.getLastTimestamp();
            int index2 = (int) (lastTimestamp >> 32);
            float amount = Float.intBitsToFloat(index2);
            lastTimestamp = gradientShader.getLastTimestamp();
            index2 = (int) (lastTimestamp & 4294967295L);
            float amount2 = Float.intBitsToFloat(index2);
            lastTimestamp = gradientShader.getActiveLastTimestamp();
            index2 = (int) (lastTimestamp >> 32);
            float amount3 = Float.intBitsToFloat(index2);
            lastTimestamp = gradientShader.getActiveLastTimestamp();
            index2 = (int) (lastTimestamp & 4294967295L);
            composePrimitiveBuffer.applyCount(index, amount, amount2, amount3, Float.intBitsToFloat(index2));
        } else {
            int index3 = idx + 1;
            long lastTimestamp2 = gradientShader.getLastTimestamp();
            int index4 = (int) (lastTimestamp2 >> 32);
            float amount4 = Float.intBitsToFloat(index4);
            lastTimestamp2 = gradientShader.getLastTimestamp();
            index4 = (int) (lastTimestamp2 & 4294967295L);
            composePrimitiveBuffer.applyCount(index3, amount4, Float.intBitsToFloat(index4), gradientShader.getThreshold(), 0.0F);
        }
        this.writeInverseAffine2D(composePrimitiveBuffer, idx + 2, floatVals);
        for (int i = 0; i < count; i++) {
            long val = ComposeGraphics.colorUnbox((Color) list.get(i));
            composePrimitiveBuffer.applyCount(idx + 4 + i, ComposeGraphics.colorRed(val), ComposeGraphics.colorGreen(val), ComposeGraphics.colorBlue(val), ComposeGraphics.colorAlpha(val));
        }
        int index5 = idx + 4 + count;
        int index6 = 0;
        for (int j = (count + 3) / 4; index6 < j; index6++) {
            composePrimitiveBuffer.applyCount(index5 + index6, getStopOrOne(count, floatVals2, index6 * 4), getStopOrOne(count, floatVals2, index6 * 4 + 1), getStopOrOne(count, floatVals2, index6 * 4 + 2), getStopOrOne(count, floatVals2, index6 * 4 + 3));
        }
        return idx;
    }

    public final int encodeTileMode(int idx) {
        return ComposeGraphicsReflectBridge.TileMode_equals_impl0(idx, ComposeGraphicsReflectBridge.TileMode$Companion_getRepeated_3opZhB0(TileMode.Companion)) ? 1 : (ComposeGraphicsReflectBridge.TileMode_equals_impl0(idx, ComposeGraphicsReflectBridge.TileMode$Companion_getMirror_3opZhB0(TileMode.Companion)) ? 2 : (ComposeGraphicsReflectBridge.TileMode_equals_impl0(idx, ComposeGraphicsReflectBridge.TileMode$Companion_getDecal_3opZhB0(TileMode.Companion)) ? 3 : 0));
    }

    public final int encodeColorFilter(ColorFilter colorFilter, ComposePrimitiveBuffer composePrimitiveBuffer, long longVal) {
        this.invalidateIfNewFrame(longVal);
        PlatformColorFilter platformColorFilter = PlatformColorFilter_nonAndroidKt.getPlatformColorFilter(colorFilter);
        Object nebulaColorFilter = platformColorFilter instanceof NebulaColorFilter ? platformColorFilter : null;
        if (!(platformColorFilter instanceof NebulaColorFilter)) {
            return -1;
        } else {
            NebulaColorFilter nebulaColorFilter2 = ((NebulaColorFilter) nebulaColorFilter);
            Map map = colorFilterCache;
            Object obj = map.get(nebulaColorFilter2);
            if (obj != null) {
                nebulaColorFilter = obj;
            } else {
                Object intVal = switch ((Object) (nebulaColorFilter2)) {
         case zip.nebula.client.ui.render.world.NebulaColorFilter.TintFilter _ -> {
                            int idx = composePrimitiveBuffer.transformCount(2);
                            long val = ComposeGraphicsReflectBridge.Color_convert_vNxB06k(((NebulaColorFilter.TintFilter) nebulaColorFilter2).getColor(), ColorSpaces.INSTANCE.getSrgb());
                            composePrimitiveBuffer.applyCount(idx, 1.0F, (float) INSTANCE.encodeBlendMode(((NebulaColorFilter.TintFilter) nebulaColorFilter2).getBlendMode()), 0.0F, 0.0F);
                            composePrimitiveBuffer.applyCount(idx + 1, ComposeGraphics.colorRed(val), ComposeGraphics.colorGreen(val), ComposeGraphics.colorBlue(val), ComposeGraphics.colorAlpha(val));
                            yield idx;
                        }
         case zip.nebula.client.ui.render.world.NebulaColorFilter.ColorMatrixFilter _ -> {
                            float[] normalizedMatrix = ((NebulaColorFilter.ColorMatrixFilter) nebulaColorFilter2).getNormalizedMatrix();
                            int index = composePrimitiveBuffer.transformCount(6);
                            composePrimitiveBuffer.applyCount(index, 2.0F, 0.0F, 0.0F, 0.0F);
                            for (int i = 0; i < 4; i++) {
                                composePrimitiveBuffer.applyCount(index + 1 + i, normalizedMatrix[i * 5], normalizedMatrix[i * 5 + 1], normalizedMatrix[i * 5 + 2], normalizedMatrix[i * 5 + 3]);
                            }
                            composePrimitiveBuffer.applyCount(index + 5, normalizedMatrix[4], normalizedMatrix[9], normalizedMatrix[14], normalizedMatrix[19]);
                            yield index;
                        }
         case zip.nebula.client.ui.render.world.NebulaColorFilter.LightingFilter _ -> {
                            int index2 = composePrimitiveBuffer.transformCount(3);
                            long val2 = ComposeGraphicsReflectBridge.Color_convert_vNxB06k(((NebulaColorFilter.LightingFilter) nebulaColorFilter2).getMultiplyColor(), ColorSpaces.INSTANCE.getSrgb());
                            long val3 = ComposeGraphicsReflectBridge.Color_convert_vNxB06k(((NebulaColorFilter.LightingFilter) nebulaColorFilter2).getAddColor(), ColorSpaces.INSTANCE.getSrgb());
                            composePrimitiveBuffer.applyCount(index2, 3.0F, 0.0F, 0.0F, 0.0F);
                            composePrimitiveBuffer.applyCount(index2 + 1, ComposeGraphics.colorRed(val2), ComposeGraphics.colorGreen(val2), ComposeGraphics.colorBlue(val2), 1.0F);
                            composePrimitiveBuffer.applyCount(index2 + 2, ComposeGraphics.colorRed(val3), ComposeGraphics.colorGreen(val3), ComposeGraphics.colorBlue(val3), 0.0F);
                            yield index2;
                        }
         case null, default -> throw new NoWhenBranchMatchedException();
      };
                map.put(nebulaColorFilter2, ((Integer) intVal));
                nebulaColorFilter = ((intVal));
            }
            return ((java.lang.Number)(nebulaColorFilter)).intValue();
        }
    }

    static {
        BlendMode[] blendModes = new BlendMode[] { ComposeGraphics.blendModeBox(ComposeGraphics.blendModeClear()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrc()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDst()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcOver()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDstOver()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcIn()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDstIn()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcOut()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDstOut()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcAtop()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDstAtop()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeXor()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModePlus()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeModulate()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeScreen()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeOverlay()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDarken()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeLighten()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeColorDodge()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeColorBurn()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeHardlight()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSoftlight()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDifference()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeExclusion()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeMultiply()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeHue()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSaturation()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeColor()), ComposeGraphics.blendModeBox(ComposeGraphics.blendModeLuminosity()) };
        BLEND_MODES = CollectionsKt.listOf(blendModes);
    }

    private void invalidateIfNewFrame(long longVal) {
        if (cachedFrameId != longVal) {
            cachedFrameId = longVal;
            shaderCache.clear();
            colorFilterCache.clear();
        }
    }

    private Pair normalizeGradientStops(List list, List list2) {
        float[] floatVals = null;
        Iterable iterable = list;
        int idx = 0;
        Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            long val = ComposeGraphics.colorUnbox((Color) item);
            list3.add(ComposeGraphics.colorBox(Objects.equals(ComposeGraphicsReflectBridge.Color_getColorSpace_impl(val), ColorSpaces.INSTANCE.getSrgb()) ? val : ComposeGraphicsReflectBridge.Color_convert_vNxB06k(val, ColorSpaces.INSTANCE.getSrgb())));
        }
        List list4 = (List) list3;
        idx = 0;
        int count = list4.size();
        for (floatVals = new float[count]; idx < count; idx++) {
            float amount;
            label70: {
                if (list2 != null) {
                    Float orNull = (Float) CollectionsKt.getOrNull(list2, idx);
                    if (orNull != null) {
                        amount = orNull;
                        break label70;
                    }
                }
                amount = list4.size() == 1 ? 0.0F : (float) idx / (float) (list4.size() - 1);
            }
            floatVals[idx] = amount;
        }
        float[] floatVals2 = floatVals;
        if (list4.size() <= 16) {
            return TuplesKt.to(list4, floatVals);
        } else {
            ArrayList list5 = new ArrayList(16);
            float[] floatVals3 = new float[16];
            for (int i = 0; i < 16; i++) {
                float amount2 = (float) i / (float) 15;
                floatVals3[i] = amount2;
                float[] floatVals4 = floatVals2;
                int index = 0;
                int index2 = 0;
                int index3;
                label60: {
                    for (int j = floatVals2.length; index2 < j; index2++) {
                        float amount3 = floatVals4[index2];
                        if (amount3 >= amount2) {
                            index3 = index2;
                            break label60;
                        }
                    }
                    index3 = -1;
                }
                index = index3;
                int index4 = index < 0 ? floatVals2.length - 1 : index;
                int index5 = RangesKt.coerceAtLeast(index4 - 1, 0);
                float amount4 = floatVals2[index4] - floatVals2[index5];
                float amount5 = amount4 > 0.0F ? (amount2 - floatVals2[index5]) / amount4 : 0.0F;
                list5.add(ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.ColorKt_lerp_jxsXWHM(ComposeGraphics.colorUnbox((Color) list4.get(index5)), ComposeGraphics.colorUnbox((Color) list4.get(index4)), RangesKt.coerceIn(amount5, 0.0F, 1.0F))));
            }
            return TuplesKt.to(list5, floatVals3);
        }
    }

    public final ShaderUniformEncoder.EncodedShader encodeShader(NebulaPlatformShader nebulaPlatformShader, ComposePrimitiveBuffer composePrimitiveBuffer, long longVal) {
        this.invalidateIfNewFrame(longVal);
        Map map = shaderCache;
        Object obj = map.get(nebulaPlatformShader);
        Object item;
        if (obj == null) {
            ShaderUniformEncoder.EncodedShader encodedShader = INSTANCE.encodeShaderRecursive(nebulaPlatformShader, null, composePrimitiveBuffer);
            map.put(nebulaPlatformShader, encodedShader);
            item = encodedShader;
        } else {
            item = obj;
        }
        return (ShaderUniformEncoder.EncodedShader) item;
    }

    private ShaderUniformEncoder.EncodedShader encodeImageShader(NebulaPlatformShader.ImageBitmapShader imageBitmapShader, float[] floatVals, ComposePrimitiveBuffer composePrimitiveBuffer) {
        TextureAtlasRegion textureAtlasRegion = ComposeImageTextureCache.INSTANCE.resolveImageBitmap(imageBitmapShader.getNebulaComposeImage(), ComposeGraphicsReflectBridge.FilterQuality$Companion_getMedium_f_v9h1I(FilterQuality.Companion));
        if (textureAtlasRegion == null) {
            return new ShaderUniformEncoder.EncodedShader(-1, null);
        } else {
            TextureAtlasRegion textureAtlasRegion2 = textureAtlasRegion;
            int idx = composePrimitiveBuffer.transformCount(5);
            composePrimitiveBuffer.applyCount(idx, 4.0F, 0.0F, 0.0F, 0.0F);
            composePrimitiveBuffer.applyCount(idx + 1, (float) imageBitmapShader.getNebulaComposeImage().getWidth(), (float) imageBitmapShader.getNebulaComposeImage().getHeight(), (float) this.encodeTileMode(imageBitmapShader.getCounter()), (float) this.encodeTileMode(imageBitmapShader.getActiveCounter()));
            this.writeInverseAffine2D(composePrimitiveBuffer, idx + 2, floatVals);
            composePrimitiveBuffer.applyCount(idx + 4, textureAtlasRegion2.getFactor(), textureAtlasRegion2.getPrimaryFactor(), textureAtlasRegion2.getSecondaryFactor(), textureAtlasRegion2.getAlternateFactor());
            return new ShaderUniformEncoder.EncodedShader(idx, textureAtlasRegion2.getTextureBinding());
        }
    }

    private static final float getStopOrOne(int idx, float[] floatVals, int index) {
        return index < idx ? floatVals[index] : 1.0F;
    }

    public final int encodeBlendMode(int idx) {
        return RangesKt.coerceAtLeast(BLEND_MODES.indexOf(ComposeGraphics.blendModeBox(idx)), 3);
    }

    public static final class EncodedShader {

        public final int texelOffset;

        public final TextureBindingContent textureBinding;


        public EncodedShader(int texelOffset2, TextureBindingContent textureBinding2) {
            this.texelOffset = texelOffset2;
            this.textureBinding = textureBinding2;
        }

        public final TextureBindingContent getTextureBinding() {
            return this.textureBinding;
        }

        public final int getTexelOffset() {
            return this.texelOffset;
        }
    }
}
