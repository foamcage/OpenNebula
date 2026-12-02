package zip.nebula.client.feature.dungeonutils.route;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.StringSettingState;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class RouteEditorFieldWidgets {
    private static final float COUNTER_END_PADDING_DP = 8.0F;
    private static final float INPUT_WIDTH_DP = 180.0F;

    private RouteEditorFieldWidgets() {
    }

    public static final Unit renderContent(
        int maxLength,
        MutableState textState,
        AnimatedVisibilityScope visibilityScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            String counterText = resolveTextSecondary(textState).length() + "/" + maxLength;
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            long fontSize = TextUnitKt.getSp(12);
            Modifier padded = ComposeLayout.paddingLTRB(
                Modifier.Companion, 0.0F, 0.0F, ComposeUnits.dp(COUNTER_END_PADDING_DP), 0.0F, 11
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                counterText, padded, color, null, fontSize, null, null, null, 0L,
                null, null, 0L, 0, false, 0, 0, null, bodyStyle, composer, 24624, 0, 131048
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final String resolveText(MutableState state) {
        return resolveTextSecondary(state);
    }

    private static void updateFocusState(MutableState state, boolean focused) {
        state.setValue(focused);
    }

    private static int computeSettingDirtyFlag(Composer composer, StringSettingState settingState, int flags) {
        boolean changed = (flags & 8) == 0 ? composer.changed(settingState) : composer.changedInstance(settingState);
        return changed ? 4 : 2;
    }

    public static final void renderPanel(
        StringSettingState stringSettingState,
        Modifier modifier,
        Composer composer,
        int changedFlags,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(-1096371226);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= computeSettingDirtyFlag(composer, stringSettingState, changedFlags);
        }
        if ((defaultFlags & 2) != 0) {
            dirty |= 48;
        } else if ((changedFlags & 48) == 0) {
            dirty |= composer.changed(modifier) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            State observedState = stringSettingState.observeAsState(composer, StringSettingState.COMPOSE_STABILITY | (14 & dirty));
            int maxLength = stringSettingState.getMaxLength();
            FocusManager focusManager = (FocusManager) composer.consume(CompositionLocalsKt.getLocalFocusManager());

            Object rememberedFocused = composer.rememberedValue();
            if (rememberedFocused == Composer.Companion.getEmpty()) {
                rememberedFocused = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(rememberedFocused);
            }
            MutableState focusedState = (MutableState) rememberedFocused;

            Object rememberedDraft = composer.rememberedValue();
            if (rememberedDraft == Composer.Companion.getEmpty()) {
                rememberedDraft = ComposeStateUtils.mutableStateOf(resolveTextSecondaryAlt(observedState));
                composer.updateRememberedValue(rememberedDraft);
            }
            MutableState draftState = (MutableState) rememberedDraft;

            String externalValue = resolveTextSecondaryAlt(observedState);
            boolean stateChanged = composer.changed(observedState);
            Object rememberedSyncTask = composer.rememberedValue();
            if (stateChanged || rememberedSyncTask == Composer.Companion.getEmpty()) {
                rememberedSyncTask = new AsyncTask(draftState, observedState, null);
                composer.updateRememberedValue(rememberedSyncTask);
            }
            EffectsKt.LaunchedEffect(externalValue, (Function2) rememberedSyncTask, composer, 0);

            int rowFlags = 384 | (14 & (dirty >> 3));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(),
                Alignment.Companion.getCenterVertically(),
                composer,
                (14 & (rowFlags >> 3)) | (112 & (rowFlags >> 3))
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, modifier);
            int rowScopeFlags = 6 | (112 & (rowFlags >> 6));
            RowScope rowScope = RowScopeInstance.INSTANCE;

            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterEnd(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, ClipKt.clipToBounds(Modifier.Companion));

            Object rememberedSlideIn = composer.rememberedValue();
            if (rememberedSlideIn == Composer.Companion.getEmpty()) {
                Function1 slideInOffset = n -> resolveCount(KotlinReflectBridge.unboxInt(n));
                composer.updateRememberedValue(slideInOffset);
                rememberedSlideIn = slideInOffset;
            }
            EnterTransition enterTransition = ComposeUiReflectBridge
                .EnterExitTransitionKt_slideInHorizontally$default(null, (Function1) rememberedSlideIn, 1, null)
                .plus(ComposeInteraction.fadeIn(null, 0.0F, 3));

            Object rememberedSlideOut = composer.rememberedValue();
            if (rememberedSlideOut == Composer.Companion.getEmpty()) {
                Function1 slideOutOffset = n -> resolveCountSecondary(KotlinReflectBridge.unboxInt(n));
                composer.updateRememberedValue(slideOutOffset);
                rememberedSlideOut = slideOutOffset;
            }
            ExitTransition exitTransition = ComposeUiReflectBridge
                .EnterExitTransitionKt_slideOutHorizontally$default(null, (Function1) rememberedSlideOut, 1, null)
                .plus(ComposeInteraction.fadeOut(null, 0.0F, 3));

            AnimatedVisibilityKt.AnimatedVisibility(
                rowScope,
                isFocused(focusedState),
                null,
                enterTransition,
                exitTransition,
                null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    801934820,
                    true,
                    (Function3) (animScope, innerComposer, flags) -> renderContent(
                        maxLength,
                        draftState,
                        (AnimatedVisibilityScope) animScope,
                        (Composer) innerComposer,
                        ((Number) flags).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                1600512 | (14 & rowScopeFlags),
                18
            );
            composer.endNode();

            String currentDraft = resolveTextSecondary(draftState);
            boolean settingChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer.changedInstance(stringSettingState));
            Object rememberedOnValueChange = composer.rememberedValue();
            if (settingChanged || rememberedOnValueChange == Composer.Companion.getEmpty()) {
                Function1 onValueChange = text -> resolveEntry(stringSettingState, draftState, (String) text);
                composer.updateRememberedValue(onValueChange);
                rememberedOnValueChange = onValueChange;
            }

            Object rememberedOnFocus = composer.rememberedValue();
            if (rememberedOnFocus == Composer.Companion.getEmpty()) {
                Function1 onFocus = focus -> resolveUiState(focusedState, (FocusState) focus);
                composer.updateRememberedValue(onFocus);
                rememberedOnFocus = onFocus;
            }
            Modifier inputModifier = FocusChangedModifierKt.onFocusChanged(
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(INPUT_WIDTH_DP)),
                (Function1) rememberedOnFocus
            );

            boolean focusMgrChanged = composer.changedInstance(focusManager);
            Object rememberedOnDone = composer.rememberedValue();
            if (focusMgrChanged || rememberedOnDone == Composer.Companion.getEmpty()) {
                Function0 onDone = () -> resolveFocusManager(focusManager);
                composer.updateRememberedValue(onDone);
                rememberedOnDone = onDone;
            }

            NebulaUiPrimitives.renderSection(
                currentDraft,
                (Function1) rememberedOnValueChange,
                inputModifier,
                null,
                null,
                false,
                false,
                null,
                0,
                null,
                null,
                null,
                null,
                (Function0) rememberedOnDone,
                composer,
                0,
                0,
                8184
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> renderPanel(
                    stringSettingState,
                    capturedModifier,
                    changedFlags,
                    defaultFlags,
                    (Composer) recomposeComposer,
                    ((Number) flags).intValue()
                )
            );
        }
    }

    public static final Unit renderPanel(
        StringSettingState stringSettingState,
        Modifier modifier,
        int changedFlags,
        int defaultFlags,
        Composer composer,
        int recomposeFlags
    ) {
        renderPanel(stringSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1), defaultFlags);
        return Unit.INSTANCE;
    }

    public static final Unit resolveEntry(StringSettingState stringSettingState, MutableState state, String rawText) {
        String truncated = StringsKt.take(rawText, stringSettingState.getMaxLength());
        updateUiStateAlt(state, truncated);
        stringSettingState.updateValue(truncated);
        return Unit.INSTANCE;
    }

    private static String resolveTextSecondary(MutableState state) {
        return (String) state.getValue();
    }

    public static final int resolveCount(int widthPx) {
        return widthPx;
    }

    private static void updateUiStateAlt(MutableState state, String text) {
        state.setValue(text);
    }

    public static final void updateUiStateSecondary(MutableState state, String text) {
        updateUiStateAlt(state, text);
    }

    public static final String resolveTextAlt(State state) {
        return resolveTextSecondaryAlt(state);
    }

    public static final Unit resolveFocusManager(FocusManager focusManager) {
        ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, FocusState focusState) {
        updateFocusState(state, focusState.getHasFocus());
        return Unit.INSTANCE;
    }

    public static final int resolveCountSecondary(int widthPx) {
        return widthPx;
    }

    private static String resolveTextSecondaryAlt(State state) {
        return (String) state.getValue();
    }

    private static boolean isFocused(MutableState state) {
        return (Boolean) state.getValue();
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final MutableState uiState;
        public final State snakeMessage;

        public AsyncTask(MutableState uiState, State snakeMessage, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState;
            this.snakeMessage = snakeMessage;
        }

        @Override
        public final Object invokeSuspend(Object resultObj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(resultObj);
            String latestExternal = resolveTextAlt(this.snakeMessage);
            if (!Objects.equals(resolveText(this.uiState), latestExternal)) {
                updateUiStateSecondary(this.uiState, latestExternal);
            }
            return Unit.INSTANCE;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return this.invokeCoroutine((CoroutineScope) scope, (Continuation) continuation);
        }

        @Override
        public final Continuation create(Object receiver, Continuation continuation) {
            return new AsyncTask(this.uiState, this.snakeMessage, continuation);
        }
    }
}
