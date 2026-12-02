package zip.nebula.client.ui.font;

import androidx.compose.ui.text.ParagraphIntrinsics;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontFamily.Resolver;
import androidx.compose.ui.text.font.FontStyle;
import androidx.compose.ui.text.font.FontSynthesis;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.Density;
import com.ibm.icu.text.BreakIterator;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.jvm.functions.Function0;
import kotlin.text.CharsKt;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NebulaParagraphIntrinsics implements ParagraphIntrinsics {
    public static final int COUNTER = FontFace.STABILITY_FLAGS | ShapedTextLayout.STABLE_MASK;

    public final String label;
    public final TextStyle textStyle;
    public final List items;
    public final Density density;
    public final Resolver resolver;
    public final ShapedTextLayout fontMetrics;
    public final FontFace fontFace;
    public float threshold;
    public final Lazy lazyValue;
    public final Lazy activeLazyValue;

    public NebulaParagraphIntrinsics(
            String label,
            TextStyle textStyle,
            List items,
            Density density,
            Resolver resolver,
            List spanStyles
    ) {
        this.label = label;
        this.textStyle = textStyle;
        this.items = items;
        this.density = density;
        this.resolver = resolver;
        this.fontMetrics = GlyphShaper.INSTANCE.resolveText(
                this.label,
                this.textStyle,
                spanStyles,
                this.items,
                this.density,
                this.resolver
        );
        this.fontFace = resolvePrimaryFontFace(this.resolver, this.textStyle);
        this.threshold = resolveBaseFontSizePx(this.textStyle, this.density);
        this.lazyValue = LazyKt.lazy((Function0) () -> resolveNebulaParagraphIntrinsics(this));
        this.activeLazyValue = LazyKt.lazy((Function0) () -> resolveNebulaParagraphIntrinsicsNow(this));
    }

    private static FontFace resolvePrimaryFontFace(Resolver resolver, TextStyle style) {
        FontFamily fontFamily = style.getFontFamily();
        FontWeight fontWeight = style.getFontWeight();
        if (fontWeight == null) {
            fontWeight = FontWeight.Companion.getNormal();
        }
        FontStyle fontStyle = ComposeTextUnitReflectBridge.TextStyle_getFontStyle_4Lr2A7w(style);
        int styleValue = fontStyle != null
                ? ComposeTextUnitReflectBridge.FontStyle_unbox_impl(fontStyle)
                : ComposeTextUnitReflectBridge.FontStyle$Companion_getNormal___LCdwA(FontStyle.Companion);
        FontSynthesis fontSynthesis = ComposeTextUnitReflectBridge.TextStyle_getFontSynthesis_ZQGJjVo(style);
        int synthesisValue = fontSynthesis != null
                ? ComposeTextUnitReflectBridge.FontSynthesis_unbox_impl(fontSynthesis)
                : ComposeTextUnitReflectBridge.FontSynthesis$Companion_getAll_GVVA2EU(FontSynthesis.Companion);
        Object resolved = ComposeTextUnitReflectBridge.FontFamily$Resolver_resolve_DPcqOEQ(
                resolver,
                fontFamily,
                fontWeight,
                styleValue,
                synthesisValue
        ).getValue();
        return (FontFace) resolved;
    }

    private static float resolveBaseFontSizePx(TextStyle style, Density density) {
        long fontSize = ComposeTextUnitReflectBridge.TextStyle_getFontSize_XSAIIZE(style);
        if (ComposeTextUnitReflectBridge.TextUnit_isSp_impl(fontSize)) {
            return ComposeTextUnitReflectBridge.Density_toPx__R2X_6o(density, fontSize);
        }
        return 14.0F * density.getDensity() * density.getFontScale();
    }

    public static final float resolveNebulaParagraphIntrinsics(NebulaParagraphIntrinsics intrinsics) {
        float maxWidth = 0.0F;
        int start = 0;
        while (start <= intrinsics.label.length()) {
            int newlineIdx = KotlinReflectBridge.StringsKt_indexOf$default(
                    intrinsics.label,
                    '\n',
                    start,
                    false,
                    4,
                    null
            );
            int end = newlineIdx < 0 ? intrinsics.label.length() : newlineIdx;
            maxWidth = Math.max(maxWidth, intrinsics.resolveParagraphIntrinsicsNow(start, end));
            start = end + 1;
        }
        return maxWidth;
    }

    public static final float resolveNebulaParagraphIntrinsicsNow(NebulaParagraphIntrinsics intrinsics) {
        BreakIterator lineInstance = BreakIterator.getLineInstance();
        lineInstance.setText(intrinsics.label);
        float maxWidth = 0.0F;
        int start = lineInstance.first();
        for (int end = lineInstance.next(); end != -1; end = lineInstance.next()) {
            maxWidth = Math.max(maxWidth, intrinsics.resolveParagraphIntrinsicsSafe(start, end));
            start = end;
        }
        return maxWidth;
    }

    public final int resolveParagraphIntrinsics(int start, int end) {
        int trimmedEnd = end;
        while (trimmedEnd > start && CharsKt.isWhitespace(this.label.charAt(trimmedEnd - 1))) {
            trimmedEnd--;
        }
        return trimmedEnd;
    }

    public final float resolveParagraphIntrinsicsNow(int start, int end) {
        float width = 0.0F;
        float[] advances = this.fontMetrics.getCharAdvances();
        for (int i = start; i < end; i++) {
            width += advances[i];
        }
        return width;
    }

    public final float resolveParagraphIntrinsicsSafe(int start, int end) {
        return this.resolveParagraphIntrinsicsNow(start, this.resolveParagraphIntrinsics(start, end));
    }

    @Override
    public float getMaxIntrinsicWidth() {
        return KotlinReflectBridge.unboxFloat(this.lazyValue.getValue());
    }

    @Override
    public float getMinIntrinsicWidth() {
        return KotlinReflectBridge.unboxFloat(this.activeLazyValue.getValue());
    }

    public final float getThreshold() {
        return this.threshold;
    }

    public final String getLabel() {
        return this.label;
    }

    public final TextStyle getTextStyle() {
        return this.textStyle;
    }

    public final ShapedTextLayout getFontMetrics() {
        return this.fontMetrics;
    }

    public final Density getDensity() {
        return this.density;
    }

    public final FontFace getFontFace() {
        return this.fontFace;
    }

    public final List getItems() {
        return this.items;
    }
}
