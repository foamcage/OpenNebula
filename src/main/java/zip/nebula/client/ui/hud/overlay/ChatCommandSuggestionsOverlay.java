package zip.nebula.client.ui.hud.overlay;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Iterator;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.math.MathKt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import zip.nebula.client.feature.visuals.hud.ChatLook;
import zip.nebula.client.feature.visuals.hud.ChatSuggestionPopupState;
import zip.nebula.client.feature.visuals.hud.ChatSuggestionsBridge;
import zip.nebula.client.feature.visuals.hud.ChatUsageHintState;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.TextRun;

public final class ChatCommandSuggestionsOverlay {

    private static int dirtyFlag(Composer composer, int flags, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean changed = (flags & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSuggestionsOverlay(ChatLook chatLook, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(678533742);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, chatLook, 4, 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            ChatSuggestionPopupState suggestionsState = ChatSuggestionsBridge.INSTANCE.getUiState();
            ChatUsageHintState usageState = ChatSuggestionsBridge.INSTANCE.getUiStatePrimary();
            if (suggestionsState != null) {
                composer2.startReplaceGroup(-764098065);
                renderSuggestionsPopup(chatLook, suggestionsState, composer2, ChatLook.COUNT | 14 & index);
                composer2.endReplaceGroup();
            } else if (usageState != null) {
                composer2.startReplaceGroup(-764096093);
                renderUsagePopup(chatLook, usageState, composer2, ChatLook.COUNT | 14 & index);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2082845076);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposeSuggestionsOverlay(
                chatLook, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderSuggestionsPopup(
        ChatLook chatLook, ChatSuggestionPopupState popupState, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(-1600537462);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, chatLook, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(popupState) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            float invScale = 1.0F / chatLook.getScale();
            Density density = (Density) composer2.consume(CompositionLocalsKt.getLocalDensity());
            float scaledDensity = density.getDensity() * invScale;
            long scrollbarColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
            Modifier posMod = positionAtChatCoords(
                Modifier.Companion, popupState.getCountExtra(), popupState.getCountAux(), chatLook.getScale()
            );
            boolean scaleDirty = composer2.changed(scaledDensity);
            Object cachedWidthCb = composer2.rememberedValue();
            Function1 widthCb;
            if (!scaleDirty && cachedWidthCb != Composer.Companion.getEmpty()) {
                widthCb = (Function1) cachedWidthCb;
            } else {
                widthCb = intSize -> updateSuggestionsPopupWidth(scaledDensity, (IntSize) intSize);
                composer2.updateRememberedValue(widthCb);
            }
            Modifier styledMod = CustomChatOverlayUi.rememberUiValue(
                OnRemeasuredModifierKt.onSizeChanged(posMod, widthCb),
                chatLook, composer2, ChatLook.COUNT << 3 | 112 & index << 3
            );
            boolean scrollbarDirty = composer2.changedInstance(popupState)
                | composer2.changed(scaledDensity)
                | composer2.changed(scrollbarColor);
            Object cachedScrollbarCb = composer2.rememberedValue();
            Function1 scrollbarCb;
            if (!scrollbarDirty && cachedScrollbarCb != Composer.Companion.getEmpty()) {
                scrollbarCb = (Function1) cachedScrollbarCb;
            } else {
                scrollbarCb = drawScope ->
                    drawSuggestionsScrollbar(popupState, scaledDensity, scrollbarColor, (DrawScope) drawScope);
                composer2.updateRememberedValue(scrollbarCb);
            }
            Modifier colMod = ComposeLayout.widthIn(
                IntrinsicKt.width(
                    ComposeLayout.paddingAll(
                        ClipKt.clip(DrawModifierKt.drawBehind(styledMod, scrollbarCb), CustomChatOverlayUi.getCORNER_SHAPE()),
                        ComposeUnits.dp(2.0F * invScale)
                    ),
                    IntrinsicSize.Max
                ),
                ComposeUnits.dp((float) popupState.getCountFallback() * invScale),
                0.0F,
                2
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, colMod);
            composer2.startReplaceGroup(-533194321);
            Iterator it = popupState.getItems().iterator();
            int rowIdx = 0;
            while (it.hasNext()) {
                int currentIdx = rowIdx++;
                String suggestion = (String) it.next();
                renderSuggestionRow(
                    chatLook, suggestion, currentIdx == popupState.getCount(),
                    invScale, composer2, ChatLook.COUNT | 14 & index
                );
            }
            composer2.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposeSuggestionsPopup(
                chatLook, popupState, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderSuggestionRow(
        ChatLook chatLook, String suggestion, boolean selected, float invScale, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(1425027871);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, chatLook, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(suggestion) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(selected) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(invScale) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            long textColor;
            if (selected) {
                composer2.startReplaceGroup(-642779252);
                textColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-642778260);
                textColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            long rowBg;
            if (selected) {
                composer2.startReplaceGroup(-642773422);
                rowBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.14F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-642772438);
                composer2.endReplaceGroup();
                rowBg = ComposeGraphics.colorTransparent();
            }
            Modifier rowMod = ComposeLayout.paddingHVDefault(
                ComposeGraphics.background(
                    ComposeLayout.height(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                        ComposeUnits.dp(12.0F * invScale)
                    ),
                    rowBg,
                    CustomChatOverlayUi.getPRIMARY_CORNER_SHAPE()
                ),
                ComposeUnits.dp(3.0F * invScale),
                0.0F,
                2
            );
            switch (chatLook.getFont()) {
                case Nebula -> {
                    composer2.startReplaceGroup(1549026622);
                    long sp = TextUnitKt.getSp(9.0F * invScale);
                    boolean spDirty = composer2.changed(sp);
                    Object cachedStyle = composer2.rememberedValue();
                    TextStyle textStyle;
                    if (!spDirty && cachedStyle != Composer.Companion.getEmpty()) {
                        textStyle = (TextStyle) cachedStyle;
                    } else {
                        textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                            NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, sp, FontWeight.Companion.getMedium(),
                            null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L,
                            null, null, null, 0, 0, null, 16777209, null
                        );
                        composer2.updateRememberedValue(textStyle);
                    }
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        suggestion, CustomChatOverlayUi.resolveModifierAlt(rowMod, sp), textColor,
                        null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                        textStyle, composer2, 14 & index >> 3, 27648, 106488
                    );
                    composer2.endReplaceGroup();
                }
                case Minecraft -> {
                    composer2.startReplaceGroup(1549343535);
                    int argbColor = ComposeGraphicsReflectBridge.ColorKt_toArgb_8_81llA(textColor);
                    boolean drawDirty = ((index & 112) == 32) | composer2.changed(argbColor);
                    Object cachedDraw = composer2.rememberedValue();
                    Function3 drawFn;
                    if (!drawDirty && cachedDraw != Composer.Companion.getEmpty()) {
                        drawFn = (Function3) cachedDraw;
                    } else {
                        drawFn = (graphics, w, h) -> drawMinecraftSuggestionText(
                            suggestion, argbColor, (GuiGraphicsExtractor) graphics,
                            KotlinReflectBridge.unboxFloat(w), KotlinReflectBridge.unboxFloat(h)
                        );
                        composer2.updateRememberedValue(drawFn);
                    }
                    SpacerKt.Spacer(ComposeGuiBridge.resolveModifierAlt(rowMod, drawFn), composer2, 0);
                    composer2.endReplaceGroup();
                }
                default -> {
                    composer2.startReplaceGroup(-642769301);
                    composer2.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposeSuggestionRow(
                chatLook, suggestion, selected, invScale, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderUsagePopup(
        ChatLook chatLook, ChatUsageHintState usageState, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(-1376256850);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, chatLook, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyFlag(composer2, idx, 64, usageState, 32, 16);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            float invScale = 1.0F / chatLook.getScale();
            Density density = (Density) composer2.consume(CompositionLocalsKt.getLocalDensity());
            float scaledDensity = density.getDensity() * invScale;
            Modifier posMod = positionAtChatCoords(
                Modifier.Companion, usageState.getCount(), usageState.getCountPrimary(), chatLook.getScale()
            );
            Function1 widthCb = (Function1) ComposeStateUtils.remember(
                composer2, composer2.changed(scaledDensity),
                () -> (Function1) intSize -> updateUsagePopupWidth(scaledDensity, (IntSize) intSize)
            );
            Modifier colMod = IntrinsicKt.width(
                ComposeLayout.paddingAll(
                    ClipKt.clip(
                        CustomChatOverlayUi.rememberUiValue(
                            OnRemeasuredModifierKt.onSizeChanged(posMod, widthCb),
                            chatLook, composer2, ChatLook.COUNT << 3 | 112 & index << 3
                        ),
                        CustomChatOverlayUi.getCORNER_SHAPE()
                    ),
                    ComposeUnits.dp(2.0F * invScale)
                ),
                IntrinsicSize.Max
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, colMod);
            composer2.startReplaceGroup(1888461207);
            for (FormattedCharSequence line : (Iterable<FormattedCharSequence>) usageState.getItems()) {
                renderUsageLine(chatLook, line, invScale, composer2, ChatLook.COUNT | 14 & index);
            }
            composer2.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposeUsagePopup(
                chatLook, usageState, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderUsageLine(
        ChatLook chatLook, FormattedCharSequence line, float invScale, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(99187996);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, chatLook, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(line) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(invScale) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier lineMod = ComposeLayout.paddingHVDefault(
                ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(12.0F * invScale)),
                ComposeUnits.dp(3.0F * invScale),
                0.0F,
                2
            );
            switch (chatLook.getFont()) {
                case Nebula -> {
                    composer2.startReplaceGroup(-27675024);
                    long sp = TextUnitKt.getSp(9.0F * invScale);
                    boolean spDirty = composer2.changed(sp);
                    Object cachedStyle = composer2.rememberedValue();
                    TextStyle textStyle;
                    if (!spDirty && cachedStyle != Composer.Companion.getEmpty()) {
                        textStyle = (TextStyle) cachedStyle;
                    } else {
                        textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                            NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, sp, FontWeight.Companion.getMedium(),
                            null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L,
                            null, null, null, 0, 0, null, 16777209, null
                        );
                        composer2.updateRememberedValue(textStyle);
                    }
                    long defaultColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                    boolean strDirty = composer2.changed(line) | composer2.changed(defaultColor);
                    Object cachedAnnotated = composer2.rememberedValue();
                    AnnotatedString annotated;
                    if (!strDirty && cachedAnnotated != Composer.Companion.getEmpty()) {
                        annotated = (AnnotatedString) cachedAnnotated;
                    } else {
                        annotated = MinecraftTextRenderer.toAnnotatedStringDefault(
                            MinecraftTextRenderer.parseFormattedCharSequence(line),
                            FontWeight.Companion.getSemiBold(),
                            null,
                            new SpanColorResolver(defaultColor),
                            2,
                            null
                        );
                        composer2.updateRememberedValue(annotated);
                    }
                    ComposeUiReflectBridge.TextKt_Text_Z58ophY(
                        annotated, CustomChatOverlayUi.resolveModifierAlt(lineMod, sp), 0L, null, 0L,
                        null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, null,
                        textStyle, composer2, 0, 27648, 237564
                    );
                    composer2.endReplaceGroup();
                }
                case Minecraft -> {
                    composer2.startReplaceGroup(-27125239);
                    boolean widthDirty = composer2.changed(line);
                    Object cachedWidth = composer2.rememberedValue();
                    int mcWidth;
                    if (!widthDirty && cachedWidth != Composer.Companion.getEmpty()) {
                        mcWidth = ((Number) cachedWidth).intValue();
                    } else {
                        mcWidth = MinecraftAccessor.getInstance().font.width(line);
                        composer2.updateRememberedValue(mcWidth);
                    }
                    Modifier sizedMod = ComposeLayout.width(lineMod, ComposeUnits.dp((float) mcWidth * invScale));
                    boolean instDirty = composer2.changedInstance(line);
                    Object cachedDraw = composer2.rememberedValue();
                    Function3 drawFn;
                    if (!instDirty && cachedDraw != Composer.Companion.getEmpty()) {
                        drawFn = (Function3) cachedDraw;
                    } else {
                        drawFn = (graphics, w, h) -> drawMinecraftUsageLine(
                            line, (GuiGraphicsExtractor) graphics,
                            KotlinReflectBridge.unboxFloat(w), KotlinReflectBridge.unboxFloat(h)
                        );
                        composer2.updateRememberedValue(drawFn);
                    }
                    SpacerKt.Spacer(ComposeGuiBridge.resolveModifierAlt(sizedMod, drawFn), composer2, 0);
                    composer2.endReplaceGroup();
                }
                default -> {
                    composer2.startReplaceGroup(830390050);
                    composer2.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposeUsageLine(
                chatLook, line, invScale, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static Modifier positionAtChatCoords(Modifier modifier, int chatX, int chatY, float scale) {
        return LayoutModifierKt.layout(
            modifier,
            (Function3) (measureScope, measurable, constraints) -> measurePopupLayout(
                scale, chatX, chatY, (MeasureScope) measureScope, (Measurable) measurable, (Constraints) constraints
            )
        );
    }

    public static final Unit recomposeSuggestionsOverlay(ChatLook chatLook, int idx, Composer composer, int changed) {
        renderSuggestionsOverlay(chatLook, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit updateSuggestionsPopupWidth(float scaledDensity, IntSize intSize) {
        long rawSize = ComposeUnits.intSizeUnbox(intSize);
        int widthUnits = (int) ((float) Math.ceil((double) ((float) ((int) (rawSize >> 32)) / scaledDensity)));
        ChatSuggestionsBridge.INSTANCE.setCount(widthUnits);
        return Unit.INSTANCE;
    }

    public static final Unit drawSuggestionsScrollbar(
        ChatSuggestionPopupState popupState, float scaledDensity, long color, DrawScope drawScope
    ) {
        if (popupState.getCountSecondary() <= popupState.getItems().size()) {
            return Unit.INSTANCE;
        }
        float margin = 2.0F * scaledDensity;
        float barW = scaledDensity;
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        float scopeW = Float.intBitsToFloat((int) (scopeSize >> 32));
        float scopeH = Float.intBitsToFloat((int) (scopeSize & 0xFFFFFFFFL));
        float trackSpan = scopeH - 2.0F * margin;
        float thumbH = trackSpan * (float) popupState.getItems().size() / (float) popupState.getCountSecondary();
        float thumbY = margin + trackSpan * (float) popupState.getCountPrimary() / (float) popupState.getCountSecondary();
        float thumbX = scopeW - (margin + barW) / 2.0F;
        long rawX = (long) Float.floatToRawIntBits(thumbX);
        long rawY = (long) Float.floatToRawIntBits(thumbY);
        long topLeft = ComposeUnits.offset(rawX << 32 | rawY & 0xFFFFFFFFL);
        long rawW = (long) Float.floatToRawIntBits(barW);
        long rawH = (long) Float.floatToRawIntBits(thumbH);
        long size = ComposeUnits.sizeRaw(rawW << 32 | rawH & 0xFFFFFFFFL);
        long rawR = (long) Float.floatToRawIntBits(barW / 2.0F);
        long radius = ComposeUnits.cornerRadius(rawR << 32 | rawR & 0xFFFFFFFFL);
        ComposeGraphics.drawRoundRect(drawScope, color, topLeft, size, radius, null, 0.0F, null, 0, 240);
        return Unit.INSTANCE;
    }

    public static final Unit recomposeSuggestionsPopup(
        ChatLook chatLook, ChatSuggestionPopupState popupState, int idx, Composer composer, int changed
    ) {
        renderSuggestionsPopup(chatLook, popupState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit drawMinecraftSuggestionText(
        String text, int argbColor, GuiGraphicsExtractor graphics, float w, float h
    ) {
        graphics.text(MinecraftAccessor.getInstance().font, text, 0, 2, argbColor);
        return Unit.INSTANCE;
    }

    public static final Unit recomposeSuggestionRow(
        ChatLook chatLook, String suggestion, boolean selected, float invScale, int idx, Composer composer, int changed
    ) {
        renderSuggestionRow(chatLook, suggestion, selected, invScale, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit updateUsagePopupWidth(float scaledDensity, IntSize intSize) {
        long rawSize = ComposeUnits.intSizeUnbox(intSize);
        int widthUnits = (int) ((float) Math.ceil((double) ((float) ((int) (rawSize >> 32)) / scaledDensity)));
        ChatSuggestionsBridge.INSTANCE.setCountPrimary(widthUnits);
        return Unit.INSTANCE;
    }

    public static final Unit recomposeUsagePopup(
        ChatLook chatLook, ChatUsageHintState usageState, int idx, Composer composer, int changed
    ) {
        renderUsagePopup(chatLook, usageState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit drawMinecraftUsageLine(
        FormattedCharSequence line, GuiGraphicsExtractor graphics, float w, float h
    ) {
        graphics.text(MinecraftAccessor.getInstance().font, line, 0, 2, -1);
        return Unit.INSTANCE;
    }

    public static final Unit recomposeUsageLine(
        ChatLook chatLook, FormattedCharSequence line, float invScale, int idx, Composer composer, int changed
    ) {
        renderUsageLine(chatLook, line, invScale, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit placePopupAtScaledOffset(
        Placeable placeable, int chatX, float pxScale, int chatY, PlacementScope placementScope
    ) {
        ComposeLayout.place(
            placementScope, placeable,
            MathKt.roundToInt((float) (chatX - 2) * pxScale),
            MathKt.roundToInt((float) chatY * pxScale),
            0.0F, 4
        );
        return Unit.INSTANCE;
    }

    public static final MeasureResult measurePopupLayout(
        float chatScale, int chatX, int chatY, MeasureScope measureScope, Measurable measurable, Constraints constraints
    ) {
        long rawConstraints = ComposeUnits.constraintsUnbox(constraints);
        Placeable placeable = ComposeLayout.measure(
            measurable,
            ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(rawConstraints, 0, 0, 0, 0, 10, null)
        );
        float pxScale = measureScope.getDensity() / chatScale;
        return ComposeLayout.layout(
            measureScope,
            ComposeUnits.constraintsMaxWidth(rawConstraints),
            ComposeUnits.constraintsMaxHeight(rawConstraints),
            null,
            (Function1) scope -> placePopupAtScaledOffset(placeable, chatX, pxScale, chatY, (PlacementScope) scope),
            4
        );
    }

    public static final class SpanColorResolver implements Function1 {

        public final long defaultColor;

        public SpanColorResolver(long defaultColor2) {
            this.defaultColor = defaultColor2;
        }

        public final long resolveColor(TextRun textRun) {
            Integer color = textRun.getColor();
            if (color != null) {
                return ColorKt.Color(4278190080L | (long) color.intValue());
            }
            return this.defaultColor;
        }

        @Override
        public Object invoke(Object obj) {
            return ComposeGraphics.colorBox(this.resolveColor((TextRun) obj));
        }
    }
}
