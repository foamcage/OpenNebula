package zip.nebula.client.ui.screen.settings;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.TransformOriginKt;
import androidx.compose.ui.layout.MeasurePolicy;
import java.io.File;
import java.io.IOException;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.util.Util;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.BooleanSettingState;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.screen.ClientGuiScreen;
import zip.nebula.client.ui.screen.core.MainMenuOverlayUi;
import zip.nebula.client.ui.screen.settings.module.CustomBackgroundPanelSections;
import zip.nebula.client.ui.screen.settings.module.CustomBackgroundStatusUi;
import zip.nebula.client.ui.widget.core.DurationSettingDescriptor;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.StringSettingState;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class CustomBackgroundSettingsUi {

    public static final RoundedCornerShape CORNER_SHAPE =
            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(12.0F));

    private CustomBackgroundSettingsUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1774159561);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            Object rememberedOpenState = composer2.rememberedValue();
            if (rememberedOpenState == Composer.Companion.getEmpty()) {
                rememberedOpenState = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(rememberedOpenState);
            }
            MutableState openState = (MutableState) rememberedOpenState;

            Object rememberedDispose = composer2.rememberedValue();
            if (rememberedDispose == Composer.Companion.getEmpty()) {
                rememberedDispose = (Function1) (scope -> createDisposableEffectResult(
                        openState, (DisposableEffectScope) scope
                ));
                composer2.updateRememberedValue(rememberedDispose);
            }
            EffectsKt.DisposableEffect(Unit.INSTANCE, (Function1) rememberedDispose, composer2, 54);

            Modifier rootModifier = ComposeLayout.fillMaxSize(modifier, 0.0F, 1);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, rootModifier);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            if (isUiState(openState)) {
                composer2.startReplaceGroup(1132002750);
                Modifier scrimModifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                Object rememberedInteraction = composer2.rememberedValue();
                if (rememberedInteraction == Composer.Companion.getEmpty()) {
                    rememberedInteraction = InteractionSourceKt.MutableInteractionSource();
                    composer2.updateRememberedValue(rememberedInteraction);
                }
                Object rememberedDismiss = composer2.rememberedValue();
                if (rememberedDismiss == Composer.Companion.getEmpty()) {
                    rememberedDismiss = (Function0) () -> resolveUiStatePrimary(openState);
                    composer2.updateRememberedValue(rememberedDismiss);
                }
                BoxKt.Box(
                        ComposeInteraction.clickable(
                                scrimModifier,
                                (MutableInteractionSource) rememberedInteraction,
                                null,
                                false,
                                null,
                                null,
                                (Function0) rememberedDismiss,
                                28
                        ),
                        composer2,
                        0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1132390033);
                composer2.endReplaceGroup();
            }

            Modifier topEndColModifier = ComposeLayout.paddingAll(
                    boxScope.align(Modifier.Companion, Alignment.Companion.getTopEnd()),
                    ComposeUnits.dp(16.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                    Alignment.Companion.getEnd(),
                    composer2,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, topEndColModifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            MeasurePolicy topBtnRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                    Alignment.Companion.getCenterVertically(),
                    composer2,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, topBtnRowPolicy, Modifier.Companion);
            Alignment topEnd = Alignment.Companion.getTopEnd();
            float iconDp = ComposeUnits.dp(20.0F);
            Object rememberedOpenSettings = composer2.rememberedValue();
            if (rememberedOpenSettings == Composer.Companion.getEmpty()) {
                rememberedOpenSettings = (Function0) () -> openNebulaSettings(openState);
                composer2.updateRememberedValue(rememberedOpenSettings);
            }
            MainMenuOverlayUi.renderSection(
                    "layout-grid",
                    "Open Nebula settings",
                    (Function0) rememberedOpenSettings,
                    null,
                    "Nebula Settings",
                    topEnd,
                    false,
                    iconDp,
                    0.0F,
                    composer2,
                    12779958,
                    328
            );

            String toggleIcon = isUiState(openState) ? "x" : "image";
            String toggleDesc = isUiState(openState)
                    ? "Close custom background settings"
                    : "Open custom background settings";
            String toggleLabel = isUiState(openState) ? null : "Custom Background";
            Object rememberedToggle = composer2.rememberedValue();
            if (rememberedToggle == Composer.Companion.getEmpty()) {
                rememberedToggle = (Function0) () -> resolveUiStateSecondary(openState);
                composer2.updateRememberedValue(rememberedToggle);
            }
            MainMenuOverlayUi.renderSection(
                    toggleIcon,
                    toggleDesc,
                    (Function0) rememberedToggle,
                    null,
                    toggleLabel,
                    topEnd,
                    false,
                    iconDp,
                    0.0F,
                    composer2,
                    12779904,
                    328
            );
            composer2.endNode();

            AnimatedVisibilityKt.AnimatedVisibility(
                    columnScope,
                    isUiState(openState),
                    null,
                    ComposeInteraction.fadeIn(ComposeInteraction.tween(160, 0, null, 6), 0.0F, 2).plus(
                            ComposeUiReflectBridge.EnterExitTransitionKt_scaleIn_L8ZKh_E(
                                    ComposeInteraction.tween(200, 0, EasingKt.getFastOutSlowInEasing(), 2),
                                    0.92F,
                                    TransformOriginKt.TransformOrigin(1.0F, 0.0F)
                            )
                    ),
                    ComposeInteraction.fadeOut(ComposeInteraction.tween(120, 0, null, 6), 0.0F, 2).plus(
                            ComposeUiReflectBridge.EnterExitTransitionKt_scaleOut_L8ZKh_E(
                                    ComposeInteraction.tween(120, 0, null, 6),
                                    0.95F,
                                    TransformOriginKt.TransformOrigin(1.0F, 0.0F)
                            )
                    ),
                    null,
                    OverlayComposableSlot.INSTANCE.getOverlayContentSlot(),
                    composer2,
                    1572870,
                    18
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope(
                    (composer, number) -> renderContent(
                            capturedModifier, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    private static boolean isUiState(MutableState state) {
        return (Boolean) state.getValue();
    }

    private static void resetUiState(MutableState state, boolean flag) {
        state.setValue(flag);
    }

    private static String getText(State state) {
        return (String) state.getValue();
    }

    private static void resetUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    private static void processTarget(
            StringSettingState stringSettingState,
            FocusManager focusManager,
            MutableState state,
            State state2
    ) {
        String trimmed = StringsKt.trim((String) state.getValue()).toString();
        if (!Objects.equals(trimmed, getText(state2))) {
            stringSettingState.updateValue(trimmed);
        } else {
            ClientGeneralSettings.INSTANCE.updateState();
        }
        ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
    }

    public static final DisposableEffectResult createDisposableEffectResult(
            MutableState state,
            DisposableEffectScope disposableEffectScope
    ) {
        return new Holder(state);
    }

    public static final Unit resolveUiStatePrimary(MutableState state) {
        resetUiState(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateSecondary(MutableState state) {
        resetUiState(state, !isUiState(state));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget() {
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(BooleanSettingState booleanSettingState, boolean flag) {
        booleanSettingState.updateValue(Boolean.valueOf(flag));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        int maxLength = ClientGeneralSettings.INSTANCE.getCustomBackgroundSource2().getMaxLength();
        resetUiStateAlt(state, StringsKt.take(str, maxLength));
        return Unit.INSTANCE;
    }

    public static final Unit openNebulaSettings(MutableState state) {
        resetUiState(state, false);
        MinecraftAccessor.getInstance().gui.setScreen(ClientGuiScreen.INSTANCE);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary() {
        File dir = NebulaClient.INSTANCE.getConfigDir();
        if (dir != null && !dir.exists()) {
            dir.mkdirs();
        }
        try {
            if (Util.getPlatform() == Util.OS.LINUX && dir != null) {
                new ProcessBuilder("xdg-open", dir.getAbsolutePath()).start();
            } else {
                Util.getPlatform().openFile(dir);
            }
        } catch (IOException | RuntimeException primaryEx) {
            NebulaClient.INSTANCE.getLOGGER().debug("Primary open-folder command failed for {}", dir, primaryEx);
            try {
                Util.getPlatform().openFile(dir);
            } catch (RuntimeException fallbackEx) {
                NebulaClient.INSTANCE.getLOGGER().warn("Failed to open Nebula config directory {}", dir, fallbackEx);
            }
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary(BooleanSettingState booleanSettingState, boolean flag) {
        booleanSettingState.updateValue(Boolean.valueOf(flag));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(
            BooleanSettingState booleanSettingState,
            State state,
            Composer composer,
            int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean checked = (Boolean) state.getValue();
            boolean changed = composer.changedInstance(booleanSettingState);
            Function1 onToggle = (Function1) ComposeStateUtils.remember(
                    composer,
                    changed,
                    () -> (Function1) (boolVal -> resolveTargetPrimary(
                            booleanSettingState, ((Boolean) boolVal).booleanValue()
                    ))
            );
            NebulaUiPrimitives.renderSection(checked, onToggle, null, false, composer, 0, 12);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(
            State state,
            StringSettingState stringSettingState,
            FocusManager focusManager,
            boolean flag,
            MutableState state2,
            BooleanSettingState booleanSettingState,
            State state3,
            DurationSettingDescriptor durationSettingDescriptor,
            AnimatedVisibilityScope animatedVisibilityScope,
            Composer composer2,
            int idx
    ) {
        return CustomBackgroundPanelSections.renderExpandedControls(
                state,
                stringSettingState,
                focusManager,
                flag,
                state2,
                booleanSettingState,
                state3,
                durationSettingDescriptor,
                animatedVisibilityScope,
                composer2,
                idx
        );
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        CustomBackgroundPanelSections.renderOverlayPanel(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveFactor(float floatVal, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(floatVal);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(
            CustomBackgroundManager.Contract contract,
            AnimatedVisibilityScope animatedVisibilityScope,
            Composer composer,
            int idx
    ) {
        return CustomBackgroundStatusUi.renderStatusRowContent(contract, animatedVisibilityScope, composer, idx);
    }

    public static final Unit renderContentExtra(
            CustomBackgroundManager.Contract contract,
            int idx,
            Composer composer,
            int changed
    ) {
        CustomBackgroundStatusUi.renderStatusSection(
                contract, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            String str,
            String str2,
            Function2 block,
            int idx,
            Composer composer,
            int changed
    ) {
        CustomBackgroundStatusUi.renderSettingRow(
                str, str2, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            String str,
            String str2,
            Modifier modifier,
            int idx,
            int index,
            Composer composer,
            int changed
    ) {
        CustomBackgroundStatusUi.renderSettingTextColumn(
                str, str2, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final void renderSectionPrimary(Composer composer, int idx) {
        CustomBackgroundPanelSections.renderOverlayPanel(composer, idx);
    }

    public static final void processUiState(MutableState state, String str) {
        resetUiStateAlt(state, str);
    }

    public static final String resolveTextAlt(State state) {
        return getText(state);
    }

    public static final void processUiStateAlt(MutableState state, boolean flag) {
        resetUiState(state, flag);
    }

    public static final void processTargetPrimary(
            StringSettingState stringSettingState,
            FocusManager focusManager,
            MutableState state,
            State state2
    ) {
        processTarget(stringSettingState, focusManager, state, state2);
    }

    public static final class ApplySourceRef extends FunctionReferenceImpl implements Function0 {

        public final StringSettingState clientClass;
        public final FocusManager focusManager;
        public final MutableState uiState;
        public final State stateHolder;

        public ApplySourceRef(
                StringSettingState clientClass2,
                FocusManager focusManager2,
                MutableState uiState2,
                State stateHolder2
        ) {
            super(
                    0,
                    Kotlin.class,
                    "applySource",
                    "CustomBackgroundPanel$applySource(Lzip/nebula/client/ui/widget/StringSettingState;Landroidx/compose/ui/focus/FocusManager;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/State;)V",
                    0
            );
            this.clientClass = clientClass2;
            this.focusManager = focusManager2;
            this.uiState = uiState2;
            this.stateHolder = stateHolder2;
        }

        public final void processTarget() {
            CustomBackgroundSettingsUi.processTargetPrimary(
                    this.clientClass, this.focusManager, this.uiState, this.stateHolder
            );
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final State stateHolder;
        public final MutableState uiState;

        public AsyncTask(State stateHolder2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.stateHolder = stateHolder2;
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            CustomBackgroundSettingsUi.processUiState(
                    this.uiState, CustomBackgroundSettingsUi.resolveTextAlt(this.stateHolder)
            );
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(this.stateHolder, this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ApplySourceRef2 extends FunctionReferenceImpl implements Function0 {

        public final StringSettingState clientClass;
        public final FocusManager focusManager;
        public final MutableState uiState;
        public final State stateHolder;

        public ApplySourceRef2(
                StringSettingState clientClass2,
                FocusManager focusManager2,
                MutableState uiState2,
                State stateHolder2
        ) {
            super(
                    0,
                    Kotlin.class,
                    "applySource",
                    "CustomBackgroundPanel$applySource(Lzip/nebula/client/ui/widget/StringSettingState;Landroidx/compose/ui/focus/FocusManager;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/State;)V",
                    0
            );
            this.clientClass = clientClass2;
            this.focusManager = focusManager2;
            this.uiState = uiState2;
            this.stateHolder = stateHolder2;
        }

        public final void processTarget() {
            CustomBackgroundSettingsUi.processTargetPrimary(
                    this.clientClass, this.focusManager, this.uiState, this.stateHolder
            );
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class Holder implements DisposableEffectResult {

        public final MutableState uiState;

        public Holder(MutableState uiState2) {
            this.uiState = uiState2;
        }

        @Override
        public void dispose() {
            CustomBackgroundSettingsUi.processUiStateAlt(this.uiState, false);
        }
    }

    public static final class OverlayComposableSlot {
        public static final OverlayComposableSlot INSTANCE = new OverlayComposableSlot();
        public static Function3 overlayContentSlot = ComposableLambdaKt.composableLambdaInstance(
                964270563,
                false,
                (Function3) (scope, composer, number) -> renderOverlayContent(
                        (AnimatedVisibilityScope) scope, (Composer) composer, ((Number) number).intValue()
                )
        );

        public final Function3 getOverlayContentSlot() {
            return overlayContentSlot;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderOverlayContent(
                AnimatedVisibilityScope animatedVisibilityScope,
                Composer composer,
                int idx
        ) {
            if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                CustomBackgroundSettingsUi.renderSectionPrimary(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
