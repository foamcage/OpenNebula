package zip.nebula.client.ui.hud.overlay;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.graphics.Color;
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
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.math.MathKt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import zip.nebula.client.feature.visuals.hud.ChatLook;
import zip.nebula.client.feature.visuals.hud.ChatSuggestionPopupState;
import zip.nebula.client.feature.visuals.hud.ChatSuggestionsBridge;
import zip.nebula.client.feature.visuals.hud.ChatUsageHintState;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.TextRun;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class ChatCommandSuggestionsOverlay {

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSuggestionsOverlay(ChatLook chatLook, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(678533742);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(chatLook) : composer2.changedInstance(chatLook)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            ChatSuggestionPopupState uiState = ChatSuggestionsBridge.INSTANCE.getUiState();
            ChatUsageHintState uiStatePrimary = ChatSuggestionsBridge.INSTANCE.getUiStatePrimary();
            if (uiState != null) {
                composer2.startReplaceGroup(-764098065);
                renderSuggestionsPopup(chatLook, uiState, composer2, ChatLook.COUNT | 14 & index);
                composer2.endReplaceGroup();
            } else if (uiStatePrimary != null) {
                composer2.startReplaceGroup(-764096093);
                renderUsagePopup(chatLook, uiStatePrimary, composer2, ChatLook.COUNT | 14 & index);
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
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ChatCommandSuggestionsOverlay.recomposeSuggestionsOverlay(chatLook, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSuggestionsPopup(ChatLook chatLook, ChatSuggestionPopupState chatSuggestionPopupState, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1600537462);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(chatLook) : composer2.changedInstance(chatLook)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(chatSuggestionPopupState) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            float amount = 1.0F / chatLook.getScale();
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            boolean flag = false;
            Object obj = composer2.consume(localDensity);
            float amount2 = ((Density) obj).getDensity() * amount;
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
            Modifier modifier = positionAtChatCoords(Modifier.Companion, chatSuggestionPopupState.getCountExtra(), chatSuggestionPopupState.getCountAux(), chatLook.getScale());
            flag = composer2.changed(amount2);
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Modifier modifier2 = modifier;
                item = ((kotlin.jvm.functions.Function1) intSize -> ChatCommandSuggestionsOverlay.updateSuggestionsPopupWidth(amount2, (androidx.compose.ui.unit.IntSize) intSize));
                modifier = modifier2;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            modifier = CustomChatOverlayUi.rememberUiValue(OnRemeasuredModifierKt.onSizeChanged(modifier, (Function1) item), chatLook, composer2, ChatLook.COUNT << 3 | 112 & index << 3);
            flag = composer2.changedInstance(chatSuggestionPopupState) | composer2.changed(amount2) | composer2.changed(color);
            cachedValue = composer2.rememberedValue();
            sizeDp = 0;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Modifier modifier3 = modifier;
                item = ((kotlin.jvm.functions.Function1) drawScope -> ChatCommandSuggestionsOverlay.drawSuggestionsScrollbar(chatSuggestionPopupState, amount2, color, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                modifier = modifier3;
                Function1 callback2 = (Function1) item;
                composer2.updateRememberedValue(callback2);
                item = callback2;
            }
            modifier = ClipKt.clip(DrawModifierKt.drawBehind(modifier, (Function1) item), CustomChatOverlayUi.getCORNER_SHAPE());
            float amount3 = (float) 2 * amount;
            flag = false;
            modifier = IntrinsicKt.width(ComposeLayout.paddingAll(modifier, ComposeUnits.dp(amount3 + 0.0F)), IntrinsicSize.Max);
            float amount4 = (float) chatSuggestionPopupState.getCountFallback() * amount;
            flag = false;
            Modifier modifier4 = ComposeLayout.widthIn(modifier, ComposeUnits.dp(amount4 + 0.0F), 0.0F, 2);
            sizeDp = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            obj = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, (Horizontal) obj, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier4);
            Composer composer4 = composer2;
            composer2.startReplaceGroup(-533194321);
            Iterator it = chatSuggestionPopupState.getItems().iterator();
            int index2 = 0;
            while (it.hasNext()) {
                int index3 = index2++;
                String str = (String) it.next();
                renderSuggestionRow(chatLook, str, index3 == chatSuggestionPopupState.getCount(), amount, composer4, ChatLook.COUNT | 14 & index);
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ChatCommandSuggestionsOverlay.recomposeSuggestionsPopup(chatLook, chatSuggestionPopupState, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSuggestionRow(ChatLook chatLook, String str, boolean flag, float floatVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1425027871);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(chatLook) : composer2.changedInstance(chatLook)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(floatVal) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            long val;
            if (flag) {
                composer2.startReplaceGroup(-642779252);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-642778260);
                long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            float amount = (float) 12 * floatVal;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp(amount + 0.0F));
            long val3;
            if (flag) {
                composer2.startReplaceGroup(-642773422);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.14F);
                composer2.endReplaceGroup();
                val3 = color3;
            } else {
                composer2.startReplaceGroup(-642772438);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorTransparent();
            }
            Modifier modifier3 = ComposeGraphics.background(modifier2, val3, CustomChatOverlayUi.getPRIMARY_CORNER_SHAPE());
            amount = (float) 3 * floatVal;
            Modifier modifier4 = ComposeLayout.paddingHVDefault(modifier3, ComposeUnits.dp(amount + 0.0F), 0.0F, 2);
            switch(chatLook.getFont()) {
                case Nebula:
                    composer2.startReplaceGroup(1549026622);
                    long sp = TextUnitKt.getSp((float) 9 * floatVal);
                    boolean changed = composer2.changed(sp);
                    boolean matched = false;
                    Object obj = composer2.rememberedValue();
                    boolean matched2 = false;
                    Object item;
                    if (!changed && obj != Composer.Companion.getEmpty()) {
                        item = obj;
                    } else {
                        TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, sp, FontWeight.Companion.getMedium(), null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777209, null);
                        composer2.updateRememberedValue(textStyle);
                        item = textStyle;
                    }
                    TextStyle textStyle2 = (TextStyle) item;
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, CustomChatOverlayUi.resolveModifierAlt(modifier4, sp), val2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer2, 14 & index >> 3, 27648, 106488);
                    composer2.endReplaceGroup();
                    break;
                case Minecraft:
                    composer2.startReplaceGroup(1549343535);
                    int index2 = ComposeGraphicsReflectBridge.ColorKt_toArgb_8_81llA(val2);
                    Modifier modifier5 = modifier4;
                    boolean matched3 = (index & 112) == 32 | composer2.changed(index2);
                    boolean matched4 = false;
                    Object cachedValue = composer2.rememberedValue();
                    boolean matched5 = false;
                    Object item2;
                    if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                        item2 = cachedValue;
                    } else {
                        Function3 content = (graphics, number, number2) -> ChatCommandSuggestionsOverlay.drawMinecraftSuggestionText(str, index2, (GuiGraphicsExtractor) graphics, KotlinReflectBridge.unboxFloat(number), KotlinReflectBridge.unboxFloat(number2));
                        modifier5 = modifier4;
                        Function3 content2 = content;
                        composer2.updateRememberedValue(content2);
                        item2 = content2;
                    }
                    SpacerKt.Spacer(ComposeGuiBridge.resolveModifierAlt(modifier5, (Function3) item2), composer2, 0);
                    composer2.endReplaceGroup();
                    break;
                default:
                    composer2.startReplaceGroup(-642769301);
                    composer2.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ChatCommandSuggestionsOverlay.recomposeSuggestionRow(chatLook, str, flag, floatVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderUsagePopup(ChatLook chatLook, ChatUsageHintState chatUsageHintState, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1376256850);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(chatLook) : composer2.changedInstance(chatLook)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(chatUsageHintState) : composer2.changedInstance(chatUsageHintState)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            float amount = 1.0F / chatLook.getScale();
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object obj = composer2.consume(localDensity);
            float amount2 = ((Density) obj).getDensity() * amount;
            Modifier modifier = positionAtChatCoords(Modifier.Companion, chatUsageHintState.getCount(), chatUsageHintState.getCountPrimary(), chatLook.getScale());
            boolean changed = composer2.changed(amount2);
            Object remembered = ComposeStateUtils.remember(composer2, changed, () -> ((kotlin.jvm.functions.Function1) intSize -> ChatCommandSuggestionsOverlay.updateUsagePopupWidth(amount2, (androidx.compose.ui.unit.IntSize) intSize)));
            modifier = ClipKt.clip(CustomChatOverlayUi.rememberUiValue(OnRemeasuredModifierKt.onSizeChanged(modifier, (Function1) remembered), chatLook, composer2, ChatLook.COUNT << 3 | 112 & index << 3), CustomChatOverlayUi.getCORNER_SHAPE());
            float amount3 = (float) 2 * amount;
            changed = false;
            Modifier modifier3 = IntrinsicKt.width(ComposeLayout.paddingAll(modifier, ComposeUnits.dp(amount3 + 0.0F)), IntrinsicSize.Max);
            byte sizeDp = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            Composer composer4 = composer2;
            composer2.startReplaceGroup(1888461207);
            for (FormattedCharSequence formattedCharSequence : ((Iterable<FormattedCharSequence>)(chatUsageHintState.getItems()))) {
                renderUsageLine(chatLook, formattedCharSequence, amount, composer4, ChatLook.COUNT | 14 & index);
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ChatCommandSuggestionsOverlay.recomposeUsagePopup(chatLook, chatUsageHintState, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderUsageLine(ChatLook chatLook, FormattedCharSequence formattedCharSequence, float floatVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(99187996);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(chatLook) : composer2.changedInstance(chatLook)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(formattedCharSequence) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(floatVal) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object Companion = Modifier.Companion;
            float amount = (float) 12 * floatVal;
            Companion = ComposeLayout.height(((Modifier) Companion), ComposeUnits.dp(amount + 0.0F));
            amount = (float) 3 * floatVal;
            Modifier modifier = ComposeLayout.paddingHVDefault(((Modifier) Companion), ComposeUnits.dp(amount + 0.0F), 0.0F, 2);
            switch(chatLook.getFont()) {
                case Nebula:
                    composer2.startReplaceGroup(-27675024);
                    long sp = TextUnitKt.getSp((float) 9 * floatVal);
                    boolean changed = composer2.changed(sp);
                    boolean matched = false;
                    Object obj = composer2.rememberedValue();
                    boolean matched2 = false;
                    if (!changed && obj != Composer.Companion.getEmpty()) {
                        Companion = obj;
                    } else {
                        Object textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, sp, FontWeight.Companion.getMedium(), null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777209, null);
                        composer2.updateRememberedValue(textStyle);
                        Companion = ((textStyle));
                    }
                    Object textStyle2 = (Companion);
                    long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
                    matched2 = composer2.changed(formattedCharSequence) | composer2.changed(color);
                    boolean matched3 = false;
                    Object cachedValue = composer2.rememberedValue();
                    boolean matched4 = false;
                    if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                        Companion = cachedValue;
                    } else {
                        Object annotatedString = MinecraftTextRenderer.toAnnotatedStringDefault(MinecraftTextRenderer.parseFormattedCharSequence(formattedCharSequence), FontWeight.Companion.getSemiBold(), null, new ChatCommandSuggestionsOverlay.SpanColorResolver(color), 2, null);
                        composer2.updateRememberedValue(annotatedString);
                        Companion = ((annotatedString));
                    }
                    Object annotatedString2 = (Companion);
                    ComposeUiReflectBridge.TextKt_Text_Z58ophY(((AnnotatedString) annotatedString2), CustomChatOverlayUi.resolveModifierAlt(modifier, sp), 0L, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, null, ((TextStyle) textStyle2), composer2, 0, 27648, 237564);
                    composer2.endReplaceGroup();
                    break;
                case Minecraft:
                    composer2.startReplaceGroup(-27125239);
                    boolean changed2 = composer2.changed(formattedCharSequence);
                    boolean matched5 = false;
                    Object cachedValue2 = composer2.rememberedValue();
                    boolean matched6 = false;
                    if (!changed2 && cachedValue2 != Composer.Companion.getEmpty()) {
                        Companion = cachedValue2;
                    } else {
                        Object intVal = MinecraftAccessor.getInstance().font.width(formattedCharSequence);
                        composer2.updateRememberedValue(intVal);
                        Companion = ((intVal));
                    }
                    int index2 = ((Number) Companion).intValue();
                    float amount2 = (float) index2 * floatVal;
                    changed2 = false;
                    Companion = ComposeLayout.width(modifier, ComposeUnits.dp(amount2 + 0.0F));
                    changed2 = composer2.changedInstance(formattedCharSequence);
                    matched5 = false;
                    cachedValue2 = composer2.rememberedValue();
                    matched6 = false;
                    Object item;
                    if (!changed2 && cachedValue2 != Composer.Companion.getEmpty()) {
                        item = cachedValue2;
                    } else {
                        Modifier modifier2 = ((Modifier) Companion);
                        item = ((kotlin.jvm.functions.Function3) (graphics, number, number2) -> ChatCommandSuggestionsOverlay.drawMinecraftUsageLine(formattedCharSequence, (GuiGraphicsExtractor) graphics, KotlinReflectBridge.unboxFloat(number), KotlinReflectBridge.unboxFloat(number2)));
                        Companion = modifier2;
                        Function3 content = (Function3) item;
                        composer2.updateRememberedValue(content);
                        item = content;
                    }
                    SpacerKt.Spacer(ComposeGuiBridge.resolveModifierAlt(((Modifier) Companion), (Function3) item), composer2, 0);
                    composer2.endReplaceGroup();
                    break;
                default:
                    composer2.startReplaceGroup(830390050);
                    composer2.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ChatCommandSuggestionsOverlay.recomposeUsageLine(chatLook, formattedCharSequence, floatVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final Modifier positionAtChatCoords(Modifier modifier, int idx, int index, float floatVal) {
        return LayoutModifierKt.layout(modifier, ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> ChatCommandSuggestionsOverlay.measurePopupLayout(floatVal, idx, index, (androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints)));
    }

    public static final Unit recomposeSuggestionsOverlay(ChatLook chatLook, int idx, Composer composer, int changed) {
        renderSuggestionsOverlay(chatLook, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit updateSuggestionsPopupWidth(float floatVal, IntSize intSize) {
        long val = ComposeUnits.intSizeUnbox(intSize);
        ChatSuggestionsBridge.INSTANCE.setCount((int) ((float) Math.ceil((double) ((float) ((int) (val >> 32)) / floatVal))));
        return Unit.INSTANCE;
    }

    public static final Unit drawSuggestionsScrollbar(ChatSuggestionPopupState chatSuggestionPopupState, float floatVal, long longVal, DrawScope drawScope) {
        if (chatSuggestionPopupState.getCountSecondary() <= chatSuggestionPopupState.getItems().size()) {
            return Unit.INSTANCE;
        } else {
            float amount = (float) 2 * floatVal;
            float amount2 = (float) 1 * floatVal;
            long val = ComposeGraphics.drawScopeSize(drawScope);
            int idx = (int) (val & 4294967295L);
            float amount3 = Float.intBitsToFloat(idx) - (float) 2 * amount;
            float amount4 = amount3 * (float) chatSuggestionPopupState.getItems().size() / (float) chatSuggestionPopupState.getCountSecondary();
            float amount5 = amount + amount3 * (float) chatSuggestionPopupState.getCountPrimary() / (float) chatSuggestionPopupState.getCountSecondary();
            long val2 = ComposeGraphics.drawScopeSize(drawScope);
            int index = (int) (val2 >> 32);
            float amount6 = Float.intBitsToFloat(index) - (amount + amount2) / (float) 2;
            long val3 = (long) Float.floatToRawIntBits(amount6);
            long val4 = (long) Float.floatToRawIntBits(amount5);
            long val5 = ComposeUnits.offset(val3 << 32 | val4 & 4294967295L);
            long val6 = (long) Float.floatToRawIntBits(amount2);
            val4 = (long) Float.floatToRawIntBits(amount4);
            long val7 = ComposeUnits.sizeRaw(val6 << 32 | val4 & 4294967295L);
            float amount7 = amount2 / (float) 2;
            long val8 = (long) Float.floatToRawIntBits(amount7);
            val4 = (long) Float.floatToRawIntBits(amount7);
            ComposeGraphics.drawRoundRect(drawScope, longVal, val5, val7, ComposeUnits.cornerRadius(val8 << 32 | val4 & 4294967295L), null, 0.0F, null, 0, 240);
            return Unit.INSTANCE;
        }
    }

    public static final Unit recomposeSuggestionsPopup(ChatLook chatLook, ChatSuggestionPopupState chatSuggestionPopupState, int idx, Composer composer, int changed) {
        renderSuggestionsPopup(chatLook, chatSuggestionPopupState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit drawMinecraftSuggestionText(String str, int idx, GuiGraphicsExtractor graphics, float floatVal, float floatVal2) {
        graphics.text(MinecraftAccessor.getInstance().font, str, 0, 2, idx);
        return Unit.INSTANCE;
    }

    public static final Unit recomposeSuggestionRow(ChatLook chatLook, String str, boolean flag, float floatVal, int idx, Composer composer, int changed) {
        renderSuggestionRow(chatLook, str, flag, floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit updateUsagePopupWidth(float floatVal, IntSize intSize) {
        long val = ComposeUnits.intSizeUnbox(intSize);
        ChatSuggestionsBridge.INSTANCE.setCountPrimary((int) ((float) Math.ceil((double) ((float) ((int) (val >> 32)) / floatVal))));
        return Unit.INSTANCE;
    }

    public static final Unit recomposeUsagePopup(ChatLook chatLook, ChatUsageHintState chatUsageHintState, int idx, Composer composer, int changed) {
        renderUsagePopup(chatLook, chatUsageHintState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit drawMinecraftUsageLine(FormattedCharSequence formattedCharSequence, GuiGraphicsExtractor graphics, float floatVal, float floatVal2) {
        graphics.text(MinecraftAccessor.getInstance().font, formattedCharSequence, 0, 2, -1);
        return Unit.INSTANCE;
    }

    public static final Unit recomposeUsageLine(ChatLook chatLook, FormattedCharSequence formattedCharSequence, float floatVal, int idx, Composer composer, int changed) {
        renderUsageLine(chatLook, formattedCharSequence, floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit placePopupAtScaledOffset(Placeable placeable, int idx, float floatVal, int index, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, MathKt.roundToInt((float) (idx - 2) * floatVal), MathKt.roundToInt((float) index * floatVal), 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult measurePopupLayout(float floatVal, int idx, int index, MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(ComposeUnits.constraintsUnbox(constraints), 0, 0, 0, 0, 10, null));
        float amount = measureScope.getDensity() / floatVal;
        return ComposeLayout.layout(measureScope, ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints)), ComposeUnits.constraintsMaxHeight(ComposeUnits.constraintsUnbox(constraints)), null, ((kotlin.jvm.functions.Function1) placementScope -> ChatCommandSuggestionsOverlay.placePopupAtScaledOffset(placeable, idx, amount, index, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    

    public static final class SpanColorResolver implements Function1 {

        public final long defaultColor;

        public SpanColorResolver(long defaultColor2) {
            this.defaultColor = defaultColor2;
        }

        public final long resolveColor(TextRun textRun) {
            Integer color = textRun.getColor();
            long val;
            if (color != null) {
                int idx = color.intValue();
                val = ColorKt.Color(4278190080L | (long) idx);
            } else {
                val = this.defaultColor;
            }
            return val;
        }

        @Override
        public Object invoke(Object obj) {
            return ComposeGraphics.colorBox(this.resolveColor((TextRun) obj));
        }
    }
}
