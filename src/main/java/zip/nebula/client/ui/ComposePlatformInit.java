package zip.nebula.client.ui;

import androidx.compose.ui.graphics.layer.GraphicsLayer;
import androidx.compose.ui.graphics.platform.PlatformGraphicsRegistry;
import androidx.compose.ui.text.font.Font;
import androidx.compose.ui.text.font.Font.ResourceLoader;
import androidx.compose.ui.text.platform.PlatformTextRegistry;
import androidx.compose.ui.unit.Density;
import kotlin.Deprecated;
import kotlin.ReplaceWith;
import kotlin.jvm.JvmStatic;
import zip.nebula.client.nativebridge.KeepNative;
import zip.nebula.client.ui.compose.runtime.NebulaGraphicsContext;
import zip.nebula.client.ui.font.FontFamilyLoader;
import zip.nebula.client.ui.font.NebulaPlatformText;
import zip.nebula.client.ui.render.world.NebulaPlatformGraphics;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class ComposePlatformInit {

    public static final ComposePlatformInit INSTANCE = new ComposePlatformInit();

    public static final NebulaGraphicsContext layerSurface = new NebulaGraphicsContext();

    public static final ResourceLoader resourceLoader = new ResourceLoader() {

        @Deprecated(message = "Replaced by FontFamily.Resolver", replaceWith = @ReplaceWith(expression = "Fonts.load(font)", imports = { "zip.nebula.client.ui.font.FontFamilyLoader" }))
        @Override
        public Object load(Font font) {
            return FontFamilyLoader.INSTANCE.resolveFontFace(font);
        }
    };

    private long resolvePlatformInit(long longVal) {
        float amount = Float.intBitsToFloat((int) (longVal >>> 32));
        float amount2 = Float.intBitsToFloat((int) (longVal & 4294967295L));
        long val = (long) Float.floatToRawIntBits(amount);
        long val2 = (long) Float.floatToRawIntBits(amount2);
        return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
    }

    private long resolvePlatformInitNow(long longVal) {
        int idx = (int) (longVal >>> 32);
        int index = (int) (longVal & 4294967295L);
        return ComposeUnits.intSize((long) idx << 32 | (long) index & 4294967295L);
    }

    @JvmStatic
    @KeepNative
    public static final GraphicsLayer createGraphicsLayer() {
        return layerSurface.createGraphicsLayer();
    }

    @JvmStatic
    @KeepNative
    public static final void setLightingInfo(Object obj, long longVal, Density density, long longVal2) {
        long val = INSTANCE.resolvePlatformInit(longVal);
        long val2 = INSTANCE.resolvePlatformInitNow(longVal2);
        int idx = 0;
        float amount = (float) ((int) (val2 >> 32)) / 2.0F;
        idx = 0;
        int index = (int) (val >> 32);
        int index2 = 0;
        float amount2 = amount - Float.intBitsToFloat(index);
        int index3 = 0;
        index2 = (int) (val & 4294967295L);
        float amount3 = -Float.intBitsToFloat(index2);
        idx = (int) (val2 >> 32);
        index3 = (int) (val2 & 4294967295L);
        amount = (float) Math.min(idx, index3);
        short mask = 450;
        short mask2 = 0;
        float amount4 = amount / ComposeUnits.densityToPx(density, ComposeUnits.dp((float) mask));
        mask2 = 500;
        float amount5 = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) mask2)) * (amount4 + (float) 2) / 3.0F;
        mask2 = 800;
        layerSurface.setLightingInfo(amount2, amount3, amount5, ComposeUnits.densityToPx(density, ComposeUnits.dp((float) mask2)), 0.039F, 0.19F);
    }

    public static final NebulaGraphicsContext getLayerSurface() {
        return layerSurface;
    }

    public static final ResourceLoader getResourceLoader() {
        return resourceLoader;
    }

    public final void drawPlatformInit() {
        PlatformGraphicsRegistry.INSTANCE.register(NebulaPlatformGraphics.INSTANCE);
        PlatformTextRegistry.INSTANCE.register(NebulaPlatformText.INSTANCE);
    }
}
