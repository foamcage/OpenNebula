package zip.nebula.client.feature.dungeonutils.route.ui;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.foundation.interaction.FocusInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class RouteEditorPickerFooterRow {
    private RouteEditorPickerFooterRow() {
    }

    public static void renderAddItemFooterRow(
        List<String> items,
        int maxEntries,
        int maxEntryLength,
        boolean autoFocusOnEmpty,
        Function1 onAddItem,
        Composer composer,
        int changedFlags
    ) {
        composer = composer.startRestartGroup(-808714822);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= RouteEditorPickerPrimitives.computeObjDirtyBit(composer, items, changedFlags, 8, 4, 2);
        }
        if ((changedFlags & 48) == 0) {
            dirty |= composer.changed(maxEntries) ? 32 : 16;
        }
        if ((changedFlags & 384) == 0) {
            dirty |= composer.changed(maxEntryLength) ? 256 : 128;
        }
        if ((changedFlags & 3072) == 0) {
            dirty |= composer.changed(autoFocusOnEmpty) ? 2048 : 1024;
        }
        if ((changedFlags & 24576) == 0) {
            dirty |= composer.changedInstance(onAddItem) ? 16384 : 8192;
        }
        if (composer.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            Object rememberedFocusReq = composer.rememberedValue();
            if (rememberedFocusReq == Composer.Companion.getEmpty()) {
                rememberedFocusReq = new FocusRequester();
                composer.updateRememberedValue(rememberedFocusReq);
            }
            FocusRequester focusRequester = (FocusRequester) rememberedFocusReq;

            Object rememberedInteraction = composer.rememberedValue();
            if (rememberedInteraction == Composer.Companion.getEmpty()) {
                rememberedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedInteraction;
            State focusedState = FocusInteractionKt.collectIsFocusedAsState(interactionSource, composer, 6);

            MutableState draftState = (MutableState) ComposeStateUtils.remember(
                composer, () -> ComposeStateUtils.mutableStateOf("")
            );
            String trimmed = StringsKt.trim((String) draftState.getValue()).toString();
            boolean isFull = items.size() >= maxEntries;
            boolean isDuplicate = !trimmed.isEmpty() && items.contains(trimmed);
            boolean canSubmit = !trimmed.isEmpty() && !isFull && !isDuplicate;

            boolean submitInvalid = composer.changed(canSubmit) | ((dirty & 57344) == 16384) | composer.changed(trimmed);
            Object rememberedSubmit = composer.rememberedValue();
            if (submitInvalid || rememberedSubmit == Composer.Companion.getEmpty()) {
                Function0 submitAction = () -> {
                    if (canSubmit) {
                        onAddItem.invoke(trimmed);
                        draftState.setValue("");
                    }
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(submitAction);
                rememberedSubmit = submitAction;
            }
            Function0 submitAction = (Function0) rememberedSubmit;

            long targetBg;
            if ((Boolean) focusedState.getValue()) {
                composer.startReplaceGroup(214161133);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.06F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(214162117);
                composer.endReplaceGroup();
                targetBg = ComposeGraphics.colorTransparent();
            }
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetBg, null, null, null, composer, 0, 14
            );

            boolean autoFocusInvalid = (dirty & 7168) == 2048;
            Object rememberedFocusTask = composer.rememberedValue();
            if (autoFocusInvalid || rememberedFocusTask == Composer.Companion.getEmpty()) {
                rememberedFocusTask = new AutoFocusTask(autoFocusOnEmpty, focusRequester, null);
                composer.updateRememberedValue(rememberedFocusTask);
            }
            EffectsKt.LaunchedEffect(Unit.INSTANCE, (Function2) rememberedFocusTask, composer, 6);

            Modifier footerRowMod = ComposeGraphics.backgroundDefault(
                ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    RouteEditorPickerPrimitives.ROW_HEIGHT_DP
                ),
                ComposeGraphics.colorUnbox((Color) animatedBg.getValue()),
                null,
                2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, footerRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            MeasurePolicy plusBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterEnd(), false);
            ComposeLayoutHelpers.beginLayoutNode(
                composer, plusBoxPolicy, ComposeLayout.width(Modifier.Companion, RouteEditorPickerPrimitives.INDEX_WIDTH_DP)
            );
            RouteEditorPickerPrimitives.renderIconButton(
                "plus", "Add item", canSubmit, null, false, canSubmit, submitAction, composer, 54, 24
            );
            composer.endNode();

            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(12.0F)), composer, 6);

            TextStyle fieldStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onBackground(composer, 6),
                TextUnitKt.getSp(13),
                null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L,
                null, null, null, 0, 0, null, 16777212, null
            );
            SolidColor cursorBrush = KotlinReflectBridge.newSynthetic(
                SolidColor.class,
                "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ThemeColors.INSTANCE.primary(composer, 6),
                null
            );
            Modifier inputMod = RouteEditorPickerPrimitives.onPreviewEnterKey(
                FocusRequesterModifierKt.focusRequester(
                    ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1),
                    focusRequester
                ),
                submitAction
            );
            boolean maxLenInvalid = (dirty & 896) == 256;
            Object rememberedOnChange = composer.rememberedValue();
            if (maxLenInvalid || rememberedOnChange == Composer.Companion.getEmpty()) {
                Function1 onChange = str -> {
                    String candidate = (String) str;
                    if (candidate.length() <= maxEntryLength) {
                        draftState.setValue(candidate);
                    }
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(onChange);
                rememberedOnChange = onChange;
            }
            BasicTextFieldKt.BasicTextField(
                (String) draftState.getValue(),
                (Function1) rememberedOnChange,
                inputMod,
                !isFull,
                false,
                fieldStyle,
                null,
                null,
                true,
                0,
                0,
                null,
                null,
                interactionSource,
                cursorBrush,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    -1703928583,
                    true,
                    (Function3) (innerField, innerComposer, flags) -> renderAddItemDecorationBox(
                        isFull, maxEntries, draftState, (Function2) innerField, (Composer) innerComposer, ((Number) flags).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                100663296,
                199680,
                7888
            );
            AnimatedVisibilityKt.AnimatedVisibility(
                rowScope,
                isDuplicate,
                null,
                ComposeInteraction.fadeIn(null, 0.0F, 3),
                ComposeInteraction.fadeOut(null, 0.0F, 3),
                null,
                RouteEditorPickerPrimitives.AddItemDialog.INSTANCE.getSecondaryComposableContent(),
                composer,
                1600518,
                18
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeAddItemFooterRow(
                    items,
                    maxEntries,
                    maxEntryLength,
                    autoFocusOnEmpty,
                    onAddItem,
                    changedFlags,
                    (Composer) recomposeComposer,
                    ((Number) flags).intValue()
                )
            );
        }
    }

    private static Unit renderAddItemDecorationBox(
        boolean isFull,
        int maxEntries,
        MutableState draftState,
        Function2 innerField,
        Composer composer,
        int changedFlags
    ) {
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= composer.changedInstance(innerField) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(
                composer, boxPolicy, ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            if (((String) draftState.getValue()).isEmpty()) {
                composer.startReplaceGroup(1768220078);
                String placeholder = isFull ? ("List is full (" + maxEntries + " items)") : "Add an item...";
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    placeholder,
                    null,
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.5F),
                    null,
                    TextUnitKt.getSp(13),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer,
                    24576,
                    0,
                    131050
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1768550383);
                composer.endReplaceGroup();
            }
            innerField.invoke(composer, 14 & dirty);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static Unit recomposeAddItemFooterRow(
        List<String> items,
        int maxEntries,
        int maxEntryLength,
        boolean autoFocusOnEmpty,
        Function1 onAddItem,
        int changedFlags,
        Composer composer,
        int flags
    ) {
        renderAddItemFooterRow(
            items,
            maxEntries,
            maxEntryLength,
            autoFocusOnEmpty,
            onAddItem,
            composer,
            RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1)
        );
        return Unit.INSTANCE;
    }

    public static final class AutoFocusTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final boolean enabled;
        public final FocusRequester focusRequester;

        public AutoFocusTask(boolean enabled, FocusRequester focusRequester, Continuation continuation) {
            super(2, continuation);
            this.enabled = enabled;
            this.focusRequester = focusRequester;
        }

        @Override
        public final Object invokeSuspend(Object resultObj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(resultObj);
            if (this.enabled) {
                ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object receiver, Continuation continuation) {
            return new AutoFocusTask(this.enabled, this.focusRequester, continuation);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return ((AutoFocusTask) this.create(scope, (Continuation) continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }
}
