package zip.nebula.client.feature.routes.editor.ui;

import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnit;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.editor.RouteEditorOverlayUi;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.KeybindDisplayFormatter;

public final class RouteEditorTextFieldUi {

    private RouteEditorTextFieldUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderInlineTextField(
        String value,
        Modifier modifier,
        String placeholder,
        boolean hasError,
        String suffix,
        TextStyle textStyle,
        FocusRequester focusRequester,
        Function1 onScrollDelta,
        Function0 onBlurAction,
        Function1 onCommitValue,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(583779925);
        int dirty = computeBaseDirtyFlags(
            composer2, value, modifier, placeholder, hasError, suffix, textStyle, idx, defaultFlags
        );
        dirty = computeCallbackDirtyFlags(
            composer2, dirty, focusRequester, onScrollDelta, onBlurAction, onCommitValue, idx, defaultFlags
        );
        if (composer2.shouldExecute((dirty & 306783379) != 306783378, dirty & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 32) != 0) {
                    dirty &= -458753;
                }
            } else {
                if ((defaultFlags & 2) != 0) {
                    modifier = Modifier.Companion;
                }
                if ((defaultFlags & 4) != 0) {
                    placeholder = "";
                }
                if ((defaultFlags & 8) != 0) {
                    hasError = false;
                }
                if ((defaultFlags & 16) != 0) {
                    suffix = null;
                }
                if ((defaultFlags & 32) != 0) {
                    textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                        NebulaTypography.INSTANCE.getBODY_STYLE(),
                        0L, TextUnitKt.getSp(11), null, null, null, null, null, 0L, null, null, null, 0L,
                        null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null
                    );
                    dirty &= -458753;
                }
                if ((defaultFlags & 64) != 0) {
                    focusRequester = null;
                }
                if ((defaultFlags & 128) != 0) {
                    onScrollDelta = null;
                }
                if ((defaultFlags & 256) != 0) {
                    onBlurAction = (Function0) ComposeStateUtils.remember(
                        composer2,
                        () -> (Function0) RouteEditorTextFieldUi::noopAction
                    );
                }
            }
            composer2.endDefaults();

            boolean valueChanged = (dirty & 14) == 4;
            Object rememberedDraftText = composer2.rememberedValue();
            if (valueChanged || rememberedDraftText == Composer.Companion.getEmpty()) {
                MutableState draftState = ComposeStateUtils.mutableStateOf(value);
                composer2.updateRememberedValue(draftState);
                rememberedDraftText = draftState;
            }
            MutableState draftTextState = (MutableState) rememberedDraftText;

            Object rememberedCommittedText = composer2.rememberedValue();
            if (valueChanged || rememberedCommittedText == Composer.Companion.getEmpty()) {
                MutableState committedState = ComposeStateUtils.mutableStateOf(value);
                composer2.updateRememberedValue(committedState);
                rememberedCommittedText = committedState;
            }
            MutableState committedTextState = (MutableState) rememberedCommittedText;

            MutableState focusedState = (MutableState) ComposeStateUtils.remember(
                composer2,
                () -> ComposeStateUtils.mutableStateOf(false)
            );
            long accentColor = ComposeGraphics.colorUnbox(
                (Color) composer2.consume(MacroHudComponents.getCOMPOSITION_LOCAL())
            );
            RoundedCornerShape shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(5.0F));
            boolean isFocused = Boolean.TRUE.equals(focusedState.getValue());
            Modifier baseModifier = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.height(modifier, RouteEditorOverlayUi.ALTERNATE_FACTOR), shape),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), isFocused ? 0.1F : 0.05F),
                null,
                2
            );
            long borderColor = resolveFieldBorderColor(isFocused, hasError, accentColor);
            Modifier borderedModifier = ComposeGraphics.border(baseModifier, ComposeUnits.dp(1.0F), borderColor, shape);
            Modifier scrollModifier;
            if (onScrollDelta == null) {
                composer2.startReplaceGroup(-1628168067);
                composer2.endReplaceGroup();
                scrollModifier = Modifier.Companion;
            } else {
                composer2.startReplaceGroup(-1628167249);
                int scrollType = ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(
                    PointerEventType.Companion
                );
                boolean scrollCallbackChanged = (dirty & 29360128) == 8388608;
                Object rememberedScroll = composer2.rememberedValue();
                if (scrollCallbackChanged || rememberedScroll == Composer.Companion.getEmpty()) {
                    Function1 capturedScroll = onScrollDelta;
                    Function2 scrollBlock = (scope, event) -> handlePointerScroll(
                        capturedScroll,
                        (AwaitPointerEventScope) scope,
                        (PointerEvent) event
                    );
                    composer2.updateRememberedValue(scrollBlock);
                    rememberedScroll = scrollBlock;
                }
                scrollModifier = ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(
                    Modifier.Companion, scrollType, null, (Function2) rememberedScroll, 2, null
                );
                composer2.endReplaceGroup();
            }

            Modifier containerModifier = ComposeLayout.paddingHVDefault(
                borderedModifier.then(scrollModifier), ComposeUnits.dp(7.0F), 0.0F, 2
            );
            HorizontalOrVertical rowArrangement = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                rowArrangement, Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, containerModifier);

            Modifier boxModifier = ComposeLayout.rowWeight(RowScopeInstance.INSTANCE, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, boxModifier);

            String currentDraftText = (String) draftTextState.getValue();
            if (currentDraftText.isEmpty()) {
                composer2.startReplaceGroup(757102857);
                RouteEditorOverlayUi.renderSection(
                    placeholder,
                    ComposeTextUnitReflectBridge.TextStyle_getFontSize_XSAIIZE(textStyle),
                    ThemeColors.INSTANCE.hudTextMuted(composer2, 6),
                    textStyle,
                    null,
                    composer2,
                    (14 & (dirty >> 6)) | (7168 & (dirty >> 6)),
                    16
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1995423203);
                composer2.endReplaceGroup();
            }

            TextStyle inputStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                textStyle,
                ThemeColors.INSTANCE.hudTextPrimary(composer2, 6),
                0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0,
                ComposeTextUnitReflectBridge.TextUnit$Companion_getUnspecified_XSAIIZE(TextUnit.Companion),
                null, null, null, 0, 0, null, 16646142, null
            );
            SolidColor cursorBrush = KotlinReflectBridge.newSynthetic(
                SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", accentColor, null
            );
            float verticalOffsetDp = RouteEditorControlsUi.rememberFontOffsetDp(
                ComposeTextUnitReflectBridge.TextStyle_getFontSize_XSAIIZE(textStyle), composer2
            );
            Modifier focusModifier = focusRequester == null
                ? Modifier.Companion
                : FocusRequesterModifierKt.focusRequester(Modifier.Companion, focusRequester);
            Modifier fieldModifier = ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 0.0F, verticalOffsetDp, 1, null
            ).then(focusModifier);

            boolean focusCallbackChanged = composer2.changed(draftTextState)
                | composer2.changed(committedTextState)
                | ((dirty & 1879048192) == 536870912)
                | valueChanged
                | ((dirty & 234881024) == 67108864);
            Object rememberedFocusCallback = composer2.rememberedValue();
            if (focusCallbackChanged || rememberedFocusCallback == Composer.Companion.getEmpty()) {
                Function0 capturedBlur = onBlurAction;
                Function1 onFocusChanged = focusState -> handleTextFieldFocusChange(
                    capturedBlur, focusedState, onCommitValue, value, draftTextState, committedTextState, (FocusState) focusState
                );
                composer2.updateRememberedValue(onFocusChanged);
                rememberedFocusCallback = onFocusChanged;
            }
            fieldModifier = FocusChangedModifierKt.onFocusChanged(fieldModifier, (Function1) rememberedFocusCallback);

            boolean keyCallbackChanged = composer2.changed(draftTextState)
                | composer2.changed(committedTextState)
                | ((dirty & 1879048192) == 536870912)
                | valueChanged;
            Object rememberedKeyCallback = composer2.rememberedValue();
            if (keyCallbackChanged || rememberedKeyCallback == Composer.Companion.getEmpty()) {
                Function1 actionEntry = new RouteEditorOverlayUi.ActionEntry(
                    onCommitValue, value, draftTextState, committedTextState
                );
                composer2.updateRememberedValue(actionEntry);
                rememberedKeyCallback = actionEntry;
            }
            Modifier previewKeyModifier = KeyInputModifierKt.onPreviewKeyEvent(
                fieldModifier, (Function1) rememberedKeyCallback
            );

            boolean textSetterChanged = composer2.changed(draftTextState);
            Object rememberedTextSetter = composer2.rememberedValue();
            if (textSetterChanged || rememberedTextSetter == Composer.Companion.getEmpty()) {
                Function1 onValueChange = newText -> {
                    draftTextState.setValue(newText);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(onValueChange);
                rememberedTextSetter = onValueChange;
            }
            BasicTextFieldKt.BasicTextField(
                currentDraftText, (Function1) rememberedTextSetter, previewKeyModifier,
                false, false, inputStyle, null, null, true, 0, 0, null, null, null, cursorBrush, null,
                composer2, 100663296, 0, 48856
            );
            composer2.endNode();

            if (suffix != null) {
                composer2.startReplaceGroup(1411055880);
                RouteEditorOverlayUi.renderSection(
                    suffix,
                    TextUnitKt.getSp(10.5),
                    ThemeColors.INSTANCE.hudTextMuted(composer2, 6),
                    null,
                    null,
                    composer2,
                    48 | (14 & (dirty >> 12)),
                    24
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(793104489);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            Modifier capturedModifier = modifier;
            String capturedPlaceholder = placeholder;
            boolean capturedHasError = hasError;
            String capturedSuffix = suffix;
            TextStyle capturedStyle = textStyle;
            FocusRequester capturedFocus = focusRequester;
            Function1 capturedScroll = onScrollDelta;
            Function0 capturedBlur = onBlurAction;
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderInlineTextField(
                        value, capturedModifier, capturedPlaceholder, capturedHasError, capturedSuffix,
                        capturedStyle, capturedFocus, capturedScroll, capturedBlur, onCommitValue,
                        (Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                    );
                    return Unit.INSTANCE;
                }
            );
        }
    }

    public static Boolean handleEnterKeyEvent(
        Object unboxedKeyEvent,
        Function1 onCommit,
        String fallbackText,
        MutableState draftState,
        MutableState committedState
    ) {
        int type = ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(unboxedKeyEvent);
        int keyDown = ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion);
        if (ComposeUiReflectBridge.KeyEventType_equals_impl0(type, keyDown)
            && ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(unboxedKeyEvent), ComposeKeys.Enter)) {
            commitTextFieldValue(onCommit, fallbackText, draftState, committedState);
            RouteEditorFeature.INSTANCE.processTargetFallback();
            return true;
        }
        return false;
    }

    public static void commitTextFieldValue(
        Function1 onCommit,
        String fallbackText,
        MutableState draftState,
        MutableState committedState
    ) {
        String draft = (String) draftState.getValue();
        String committed = (String) committedState.getValue();
        if (!Objects.equals(draft, committed)) {
            if (Boolean.TRUE.equals(onCommit.invoke(draft))) {
                committedState.setValue(draft);
            } else {
                draftState.setValue(fallbackText);
            }
        }
    }

    public static Unit stepDoubleValue(
        double currentVal,
        double normalStep,
        double shiftStep,
        Function1 callback,
        double minVal,
        boolean increment
    ) {
        double step = ((KeybindDisplayFormatter.INSTANCE.getCount() & 1) != 0) ? shiftStep : normalStep;
        applyClampedDouble(callback, minVal, currentVal + (increment ? step : -step));
        return Unit.INSTANCE;
    }

    public static boolean parseAndApplyDouble(Function1 callback, double minVal, String text) {
        Double parsed = StringsKt.toDoubleOrNull(text);
        if (parsed == null || Math.abs(parsed) > Double.MAX_VALUE) {
            return false;
        }
        applyClampedDouble(callback, minVal, parsed);
        return true;
    }

    public static Unit stepDurationMillis(
        long currentMillis,
        long normalStep,
        long shiftStep,
        Function1 callback,
        boolean increment
    ) {
        long step = ((KeybindDisplayFormatter.INSTANCE.getCount() & 1) != 0) ? shiftStep : normalStep;
        applyDurationMillis(callback, currentMillis + (increment ? step : -step));
        return Unit.INSTANCE;
    }

    public static boolean parseAndApplyDuration(Function1 callback, String text) {
        Long parsed = StringsKt.toLongOrNull(text);
        if (parsed == null) {
            return false;
        }
        applyDurationMillis(callback, parsed);
        return true;
    }

    private static void applyClampedDouble(Function1 callback, double minVal, double rawVal) {
        double rounded = (double) MathKt.roundToLong(RangesKt.coerceAtLeast(rawVal, minVal) * 100.0) / 100.0;
        callback.invoke(rounded);
    }

    private static void applyDurationMillis(Function1 callback, long millis) {
        long clamped = RangesKt.coerceAtLeast(millis, 0L);
        callback.invoke(KotlinStdlib.durationBox(DurationKt.toDuration(clamped, DurationUnit.MILLISECONDS)));
    }

    private static Unit handlePointerScroll(
        Function1 callback,
        AwaitPointerEventScope scope,
        PointerEvent pointerEvent
    ) {
        PointerInputChange firstChange = (PointerInputChange) CollectionsKt.first(pointerEvent.getChanges());
        long scrollDelta = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0(firstChange);
        float verticalScroll = Float.intBitsToFloat((int) (scrollDelta & 4294967295L));
        callback.invoke(verticalScroll < 0.0F);
        return Unit.INSTANCE;
    }

    private static Unit handleTextFieldFocusChange(
        Function0 onBlurAction,
        MutableState focusedState,
        Function1 onCommit,
        String fallbackText,
        MutableState draftState,
        MutableState committedState,
        FocusState focusState
    ) {
        boolean wasFocused = Boolean.TRUE.equals(focusedState.getValue());
        if (wasFocused && !focusState.isFocused()) {
            commitTextFieldValue(onCommit, fallbackText, draftState, committedState);
            RouteEditorFeature.INSTANCE.setEnabled(false);
            onBlurAction.invoke();
        }
        if (focusState.isFocused()) {
            RouteEditorFeature.INSTANCE.setEnabled(true);
        }
        focusedState.setValue(focusState.isFocused());
        return Unit.INSTANCE;
    }

    private static long resolveFieldBorderColor(boolean isFocused, boolean hasError, long accentColor) {
        if (isFocused) {
            return accentColor;
        }
        if (hasError) {
            return ComposeGraphics.colorWithAlpha(RouteEditorOverlayUi.TIMESTAMP, 0.6F);
        }
        return ComposeGraphics.colorTransparent();
    }

    private static Unit noopAction() {
        return Unit.INSTANCE;
    }

    private static int computeBaseDirtyFlags(
        Composer composer,
        String value,
        Modifier modifier,
        String placeholder,
        boolean hasError,
        String suffix,
        TextStyle textStyle,
        int idx,
        int defaultFlags
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(value) ? 4 : 2;
        }
        if ((defaultFlags & 2) != 0) {
            dirty |= 48;
        } else if ((idx & 48) == 0) {
            dirty |= composer.changed(modifier) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            dirty |= 384;
        } else if ((idx & 384) == 0) {
            dirty |= composer.changed(placeholder) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            dirty |= 3072;
        } else if ((idx & 3072) == 0) {
            dirty |= composer.changed(hasError) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((idx & 24576) == 0) {
            dirty |= composer.changed(suffix) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            dirty |= ((defaultFlags & 32) == 0 && composer.changed(textStyle)) ? 131072 : 65536;
        }
        return dirty;
    }

    private static int computeCallbackDirtyFlags(
        Composer composer,
        int baseDirty,
        FocusRequester focusRequester,
        Function1 onScrollDelta,
        Function0 onBlurAction,
        Function1 onCommitValue,
        int idx,
        int defaultFlags
    ) {
        int dirty = baseDirty;
        if ((defaultFlags & 64) != 0) {
            dirty |= 1572864;
        } else if ((idx & 1572864) == 0) {
            dirty |= composer.changed(focusRequester) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            dirty |= 12582912;
        } else if ((idx & 12582912) == 0) {
            dirty |= composer.changedInstance(onScrollDelta) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            dirty |= 100663296;
        } else if ((idx & 100663296) == 0) {
            dirty |= composer.changedInstance(onBlurAction) ? 67108864 : 33554432;
        }
        if ((idx & 805306368) == 0) {
            dirty |= composer.changedInstance(onCommitValue) ? 536870912 : 268435456;
        }
        return dirty;
    }
}
