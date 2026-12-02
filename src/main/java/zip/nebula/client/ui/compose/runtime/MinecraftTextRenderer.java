package zip.nebula.client.ui.compose.runtime;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.text.InlineTextContentKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.text.AnnotatedString.Builder;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.text.SpanStyle;
import androidx.compose.ui.text.font.FontStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextDecoration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.text.StringsKt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.font.MinecraftLine;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.DynamicTextStyleHelper;
import zip.nebula.client.util.text.LegacyColorTextParser;
import zip.nebula.client.util.text.TextRun;

public final class MinecraftTextRenderer {
    private static final char LEGACY_SECTION_SIGN = '\u00A7';
    private static final int PRIVATE_USE_CHAR_TYPE = 18;
    private static final String SPAN_STYLE_SYNTHETIC_DESC =
        "(Landroidx/compose/ui/text/style/TextForegroundStyle;J"
            + "Landroidx/compose/ui/text/font/FontWeight;"
            + "Landroidx/compose/ui/text/font/FontStyle;"
            + "Landroidx/compose/ui/text/font/FontSynthesis;"
            + "Landroidx/compose/ui/text/font/FontFamily;"
            + "Ljava/lang/String;J"
            + "Landroidx/compose/ui/text/style/BaselineShift;"
            + "Landroidx/compose/ui/text/style/TextGeometricTransform;"
            + "Landroidx/compose/ui/text/intl/LocaleList;J"
            + "Landroidx/compose/ui/text/style/TextDecoration;"
            + "Landroidx/compose/ui/graphics/Shadow;"
            + "Landroidx/compose/ui/text/PlatformSpanStyle;"
            + "Landroidx/compose/ui/graphics/drawscope/DrawStyle;"
            + "ILkotlin/jvm/internal/DefaultConstructorMarker;)V";

    private MinecraftTextRenderer() {
    }

    public static CharSequence extractRunText(TextRun textRun) {
        return textRun.getText();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void appendCodePointOrInline(Function2 inlineResolver, TextRun textRun, Builder builder, int codePoint) {
        String inlineId = (String) inlineResolver.invoke(textRun, codePoint);
        String glyphText = new String(Character.toChars(codePoint));
        if (inlineId == null) {
            builder.append(glyphText);
        } else {
            InlineTextContentKt.appendInlineContent(builder, inlineId, glyphText);
        }
    }

    private static void parseLegacyFormattedString(List<TextRun> runs, String rawText, TextRun baseStyle) {
        ObjectRef<TextRun> currentRun = new ObjectRef<>();
        currentRun.element = baseStyle;
        StringBuilder buffer = new StringBuilder();
        int index = 0;

        while (index < rawText.length()) {
            if (rawText.charAt(index) != LEGACY_SECTION_SIGN) {
                buffer.append(rawText.charAt(index++));
                continue;
            }
            Character codeChar = StringsKt.getOrNull(rawText, index + 1);
            ChatFormatting formatting = codeChar != null
                ? ChatFormatting.getByCode(Character.toLowerCase(codeChar))
                : null;
            index += 2;
            if (formatting != null) {
                flushRunBuffer(runs, currentRun, buffer);
                currentRun.element = applyChatFormatting(currentRun.element, baseStyle, formatting);
            }
        }
        flushRunBuffer(runs, currentRun, buffer);
    }

    private static TextRun applyChatFormatting(TextRun active, TextRun baseStyle, ChatFormatting formatting) {
        return switch (formatting) {
            case RESET -> baseStyle;
            case BOLD -> TextRun.copyWithDefaults(active, null, null, true, false, false, false, null, 123, null);
            case ITALIC -> TextRun.copyWithDefaults(active, null, null, false, true, false, false, null, 119, null);
            case UNDERLINE -> TextRun.copyWithDefaults(active, null, null, false, false, true, false, null, 111, null);
            case STRIKETHROUGH -> TextRun.copyWithDefaults(active, null, null, false, false, false, true, null, 95, null);
            case OBFUSCATED -> active;
            default -> {
                TextColor textColor = TextColor.fromLegacyFormat(formatting);
                yield new TextRun("", textColor != null ? textColor.getValue() : null);
            }
        };
    }

    public static List<TextRun> parseFormattedString(String text) {
        return parseFormattedCharSequence(
            LegacyColorTextParser.invokeWithDefaults(LegacyColorTextParser.INSTANCE, text, null, 2, null)
        );
    }

    private static int computeInstanceDirtyBit(Composer composer, int changed, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean modified = (changed & stabilityMask) == 0
            ? composer.changed(value)
            : composer.changedInstance(value);
        return modified ? trueBit : falseBit;
    }

    @SuppressWarnings("rawtypes")
    public static void renderMinecraftLine(
        MinecraftLine minecraftLine,
        float scale,
        Modifier modifier,
        Composer composer,
        int changed,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(-811158652);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty |= computeInstanceDirtyBit(composer, changed, 8, minecraftLine, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(scale) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            dirty |= 384;
        } else if ((changed & 384) == 0) {
            dirty |= composer.changed(modifier) ? 256 : 128;
        }

        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            float widthDp = ComposeUnits.dp(scale * (float) minecraftLine.getCount());
            float heightDp = ComposeUnits.dp(scale * (float) minecraftLine.getCountAlt());
            Modifier sizedModifier = ComposeLayout.sizeWH(modifier, widthDp, heightDp);

            boolean lineChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer.changedInstance(minecraftLine));
            Object remembered = composer.rememberedValue();
            Function3 drawContent;
            if (!lineChanged && remembered != Composer.Companion.getEmpty()) {
                drawContent = (Function3) remembered;
            } else {
                drawContent = (graphics, widthObj, heightObj) -> drawMinecraftLineCanvas(
                    minecraftLine,
                    (GuiGraphicsExtractor) graphics,
                    KotlinReflectBridge.unboxFloat(widthObj),
                    KotlinReflectBridge.unboxFloat(heightObj)
                );
                composer.updateRememberedValue(drawContent);
            }
            BoxKt.Box(ComposeGuiBridge.resolveModifierAlt(sizedModifier, drawContent), composer, 0);
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedModifier = modifier;
            scope.updateScope((recomposer, flags) -> recomposeMinecraftLine(
                minecraftLine,
                scale,
                capturedModifier,
                changed,
                defaultFlags,
                (Composer) recomposer,
                ((Number) flags).intValue()
            ));
        }
    }

    private static void appendOrMergeRun(List<TextRun> runs, TextRun templateRun, CharSequence text) {
        if (text.isEmpty()) {
            return;
        }
        TextRun lastRun = CollectionsKt.lastOrNull(runs);
        if (lastRun != null
            && Objects.equals(TextRun.copyWithDefaults(lastRun, "", null, false, false, false, false, null, 126, null), templateRun)) {
            runs.set(
                CollectionsKt.getLastIndex(runs),
                TextRun.copyWithDefaults(lastRun, lastRun.getText() + text, null, false, false, false, false, null, 126, null)
            );
        } else {
            runs.add(TextRun.copyWithDefaults(templateRun, text.toString(), null, false, false, false, false, null, 126, null));
        }
    }

    private static TextRun styleToTextRun(Style style) {
        TextColor color = style.getColor();
        return new TextRun(
            "",
            color != null ? color.getValue() : null,
            style.isBold(),
            style.isItalic(),
            style.isUnderlined(),
            style.isStrikethrough(),
            DynamicTextStyleHelper.getDynamicTextEffect(style)
        );
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List<TextRun> parseComponent(Component component) {
        ArrayList<TextRun> runs = new ArrayList<>();
        component.visit((FormattedText.StyledContentConsumer) (style, segment) -> {
            try {
                return visitComponentSegment(runs, style, segment);
            } catch (Throwable ex) {
                throw KotlinResultUtils.sneakyThrow(ex);
            }
        }, Style.EMPTY);
        return runs;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Optional<?> visitComponentSegment(ArrayList runs, Style style, String segment) {
        parseLegacyFormattedString(runs, segment, styleToTextRun(style));
        return Optional.empty();
    }

    public static Unit drawMinecraftLineCanvas(
        MinecraftLine minecraftLine,
        GuiGraphicsExtractor graphics,
        float width,
        float height
    ) {
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.scale(width / (float) minecraftLine.getCount());
        graphics.text(
            MinecraftAccessor.getInstance().font,
            minecraftLine.getFormattedCharSequence(),
            0,
            0,
            -1,
            minecraftLine.isShadow()
        );
        pose.popMatrix();
        return Unit.INSTANCE;
    }

    public static List<TextRun> parseFormattedCharSequence(FormattedCharSequence sequence) {
        ArrayList<TextRun> runs = new ArrayList<>();
        sequence.accept((index, style, codePoint) -> acceptFormattedChar(runs, index, style, codePoint));
        return runs;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static String joinRunsToPlainText(List runs) {
        return KotlinStringUtils.joinToString(runs, "", run -> extractRunText((TextRun) run));
    }

    private static void flushRunBuffer(List<TextRun> runs, ObjectRef<TextRun> currentRun, StringBuilder buffer) {
        appendOrMergeRun(runs, currentRun.element, buffer);
        StringsKt.clear(buffer);
    }

    private static TextDecoration resolveTextDecoration(TextRun textRun) {
        if (textRun.isUnderlined() && textRun.isStrikethrough()) {
            TextDecoration[] combined = new TextDecoration[] {
                TextDecoration.Companion.getUnderline(),
                TextDecoration.Companion.getLineThrough()
            };
            return TextDecoration.Companion.combine(CollectionsKt.listOf(combined));
        }
        if (textRun.isUnderlined()) {
            return TextDecoration.Companion.getUnderline();
        }
        if (textRun.isStrikethrough()) {
            return TextDecoration.Companion.getLineThrough();
        }
        return null;
    }

    private static FontStyle resolveFontStyle(TextRun textRun) {
        if (!textRun.isItalic()) {
            return null;
        }
        return ComposeTextUnitReflectBridge.FontStyle_box_impl(
            ComposeTextUnitReflectBridge.FontStyle$Companion_getItalic___LCdwA(FontStyle.Companion)
        );
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static AnnotatedString toAnnotatedString(
        List runs,
        FontWeight boldWeight,
        Function2 inlineResolver,
        Function1 colorResolver
    ) {
        Builder builder = KotlinReflectBridge.newSynthetic(
            Builder.class,
            "(IILkotlin/jvm/internal/DefaultConstructorMarker;)V",
            0,
            1,
            null
        );

        for (Object item : runs) {
            TextRun textRun = (TextRun) item;
            TextDecoration decoration = resolveTextDecoration(textRun);
            FontWeight resolvedWeight = textRun.isBold() ? boldWeight : null;
            FontStyle resolvedStyle = resolveFontStyle(textRun);
            long colorValue = ComposeGraphics.colorUnbox((Color) colorResolver.invoke(textRun));

            SpanStyle spanStyle = KotlinReflectBridge.newSynthetic(
                SpanStyle.class,
                SPAN_STYLE_SYNTHETIC_DESC,
                colorValue,
                0L,
                resolvedWeight,
                resolvedStyle,
                null,
                null,
                null,
                0L,
                null,
                null,
                null,
                0L,
                decoration,
                null,
                null,
                null,
                61426,
                null
            );

            int styleHandle = builder.pushStyle(spanStyle);
            try {
                if (inlineResolver == null) {
                    builder.append(textRun.getText());
                } else {
                    textRun.getText().codePoints().forEach(
                        codePoint -> appendCodePointOrInline(inlineResolver, textRun, builder, codePoint)
                    );
                }
            } finally {
                builder.pop(styleHandle);
            }
        }
        return builder.toAnnotatedString();
    }

    public static Unit recomposeMinecraftLine(
        MinecraftLine minecraftLine,
        float scale,
        Modifier modifier,
        int changed,
        int defaultFlags,
        Composer composer,
        int scopeChanged
    ) {
        renderMinecraftLine(
            minecraftLine,
            scale,
            modifier,
            composer,
            RecomposeScopeImplKt.updateChangedFlags(changed | 1),
            defaultFlags
        );
        return Unit.INSTANCE;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean acceptFormattedChar(ArrayList runs, int index, Style style, int codePoint) {
        appendOrMergeRun(runs, styleToTextRun(style), new String(Character.toChars(codePoint)));
        return true;
    }

    @SuppressWarnings("rawtypes")
    public static AnnotatedString toAnnotatedStringDefault(
        List runs,
        FontWeight boldWeight,
        Function2 inlineResolver,
        Function1 colorResolver,
        int defaultMask,
        Object marker
    ) {
        if ((defaultMask & 1) != 0) {
            boldWeight = FontWeight.Companion.getBold();
        }
        if ((defaultMask & 2) != 0) {
            inlineResolver = null;
        }
        return toAnnotatedString(runs, boldWeight, inlineResolver, colorResolver);
    }

    @SuppressWarnings("rawtypes")
    public static Component toMinecraftComponent(List runs) {
        MutableComponent root = Component.empty();
        for (Object item : runs) {
            TextRun textRun = (TextRun) item;
            Integer rgb = textRun.getColor();
            TextColor textColor = rgb != null ? TextColor.fromRgb(rgb) : null;
            Style baseStyle = Style.EMPTY
                .withColor(textColor)
                .withBold(textRun.isBold())
                .withItalic(textRun.isItalic())
                .withUnderlined(textRun.isUnderlined())
                .withStrikethrough(textRun.isStrikethrough());
            Style styled = DynamicTextStyleHelper.withDynamicTextEffect(baseStyle, textRun.getEffect());
            root.append(Component.literal(textRun.getText()).setStyle(styled));
        }
        return root;
    }

    public static boolean isPrivateUseCodePoint(int codePoint) {
        return Character.getType(codePoint) == PRIVATE_USE_CHAR_TYPE;
    }
}
