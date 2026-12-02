package zip.nebula.client.config.sharing;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ConfigSharingScreen extends ComposeScreen {
    public static final ConfigSharingScreen INSTANCE = new ConfigSharingScreen();
    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(Mode.EXPORT);
    public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(0);
    public static Job activeJob;

    public ConfigSharingScreen() {
        super("config-sharing", true);
    }

    private Mode resolveTarget() {
        return (Mode) uiState.getValue();
    }

    private void updateState(Mode mode) {
        uiState.setValue(mode);
    }

    private int resolveCount() {
        return ((Number) primaryUiState.getValue()).intValue();
    }

    private void processCount(int count) {
        primaryUiState.setValue(count);
    }

    public final void stopTarget() {
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        this.processCount(this.resolveCount() + 1);
        this.updateState(Mode.EXPORT);
    }

    public final void stopTargetPrimary() {
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        this.processCount(this.resolveCount() + 1);
        this.updateState(Mode.IMPORT);
    }

    @Override
    public void removed() {
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        activeJob = null;
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    @Override
    public void renderContent(Composer composer, int idx) {
        composer = composer.startRestartGroup(1720115235);
        if (composer.shouldExecute((idx & 1) != 0, idx & 1)) {
            NebulaTheme.provideTheme(
                null,
                null,
                null,
                ConfigSharingComposables.INSTANCE.getActiveTabContentLambda(),
                composer,
                3072,
                7
            );
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (recomposer, flags) ->
                renderContent(this, idx, (Composer) recomposer, ((Number) flags).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(Composer composer, int idx) {
        composer = composer.startRestartGroup(812933350);
        if (composer.shouldExecute((idx & 1) != 0, idx & 1)) {
            Object cachedInput = composer.rememberedValue();
            if (cachedInput == Composer.Companion.getEmpty()) {
                cachedInput = ComposeStateUtils.mutableStateOf("");
                composer.updateRememberedValue(cachedInput);
            }
            MutableState inputState = (MutableState) cachedInput;
            MutableState errorState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState validatingState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState payloadState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(null));

            Object cachedScope = composer.rememberedValue();
            if (cachedScope == Composer.Companion.getEmpty()) {
                cachedScope = EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, composer);
                composer.updateRememberedValue(cachedScope);
            }
            CoroutineScope coroutineScope = (CoroutineScope) cachedScope;

            Function0 closeAction = (Function0) ComposeStateUtils.remember(composer, () -> (Function0) ConfigSharingScreen::resolveTargetPrimary);
            ConfigPayload parsedPayload = resolveConfigPayload(payloadState);
            if (parsedPayload != null) {
                composer.startReplaceGroup(-1222770558);
                Object cachedBack = composer.rememberedValue();
                if (cachedBack == Composer.Companion.getEmpty()) {
                    Function0 backAction = () -> resolveUiState(payloadState);
                    composer.updateRememberedValue(backAction);
                    cachedBack = backAction;
                }
                ConfigSharingUi.renderSectionPrimary(parsedPayload, (Function0) cachedBack, closeAction, composer, 432);
                composer.endReplaceGroup();
                ScopeUpdateScope earlyScope = composer.endRestartGroup();
                if (earlyScope != null) {
                    earlyScope.updateScope((Function2) (recomposer, flags) ->
                        renderContentPrimary(this, idx, (Composer) recomposer, ((Number) flags).intValue())
                    );
                }
                return;
            }

            composer.startReplaceGroup(-1222770559);
            composer.endReplaceGroup();

            Object cachedFocus = composer.rememberedValue();
            if (cachedFocus == Composer.Companion.getEmpty()) {
                cachedFocus = new FocusRequester();
                composer.updateRememberedValue(cachedFocus);
            }
            FocusRequester focusRequester = (FocusRequester) cachedFocus;

            Boolean isValidating = isUiState(validatingState);
            Object cachedFocusTask = composer.rememberedValue();
            if (cachedFocusTask == Composer.Companion.getEmpty()) {
                cachedFocusTask = new AsyncTask(focusRequester, validatingState, null);
                composer.updateRememberedValue(cachedFocusTask);
            }
            EffectsKt.LaunchedEffect(isValidating, (Function2) cachedFocusTask, composer, 0);

            boolean scopeChanged = composer.changedInstance(coroutineScope);
            Object cachedSubmit = composer.rememberedValue();
            if (scopeChanged || cachedSubmit == Composer.Companion.getEmpty()) {
                Function0 submitAction = () -> resolveCoroutineScope(coroutineScope, inputState, validatingState, errorState, payloadState);
                composer.updateRememberedValue(submitAction);
                cachedSubmit = submitAction;
            }
            Function0 submitAction = (Function0) cachedSubmit;

            NebulaUiPrimitives.renderSection(
                "Import Config",
                closeAction,
                null,
                "Paste a config share string, then choose which settings to apply.",
                ComposeUnits.dp(560.0F),
                false,
                ComposableLambdaKt.rememberComposableLambda(
                    -1243002616,
                    true,
                    (Function3) (rowScope, innerComposer, innerFlags) ->
                        renderContent(
                            closeAction,
                            submitAction,
                            validatingState,
                            inputState,
                            (RowScope) rowScope,
                            (Composer) innerComposer,
                            ((Number) innerFlags).intValue()
                        ),
                    composer,
                    54
                ),
                ComposableLambdaKt.rememberComposableLambda(
                    -2097429711,
                    true,
                    (Function3) (columnScope, innerComposer, innerFlags) ->
                        renderContent(
                            focusRequester,
                            submitAction,
                            inputState,
                            errorState,
                            validatingState,
                            (ColumnScope) columnScope,
                            (Composer) innerComposer,
                            ((Number) innerFlags).intValue()
                        ),
                    composer,
                    54
                ),
                composer,
                14183478,
                36
            );
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (recomposer, flags) ->
                renderContentSecondary(this, idx, (Composer) recomposer, ((Number) flags).intValue())
            );
        }
    }

    private static String resolveText(MutableState state) {
        return (String) state.getValue();
    }

    private static void resetUiState(MutableState state, String value) {
        state.setValue(value);
    }

    private static String resolveTextPrimary(MutableState state) {
        return (String) state.getValue();
    }

    private static void resetUiStatePrimary(MutableState state, String value) {
        state.setValue(value);
    }

    private static boolean isUiState(MutableState state) {
        return (Boolean) state.getValue();
    }

    private static void resetUiStateAlt(MutableState state, boolean value) {
        state.setValue(value);
    }

    private static ConfigPayload resolveConfigPayload(MutableState state) {
        return (ConfigPayload) state.getValue();
    }

    private static void resetUiStateExtra(MutableState state, ConfigPayload payload) {
        state.setValue(payload);
    }

    public static final Unit renderContent(ConfigSharingScreen screen, int idx, Composer composer, int changed) {
        screen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary() {
        MinecraftAccessor.getInstance().gui.setScreen(null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state) {
        resetUiStateExtra(state, null);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(ConfigSharingScreen screen, int idx, Composer composer, int changed) {
        screen.renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCoroutineScope(
        CoroutineScope scope,
        MutableState inputState,
        MutableState validatingState,
        MutableState errorState,
        MutableState payloadState
    ) {
        String rawInput = resolveText(inputState);
        if (!StringsKt.isBlank(rawInput) && !isUiState(validatingState)) {
            resetUiStateAlt(validatingState, true);
            resetUiStatePrimary(errorState, null);
            activeJob = CoroutineUtils.launch(
                scope,
                new PrimaryAsyncTask(rawInput, payloadState, errorState, validatingState, null)
            );
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(
        Function0 closeAction,
        Function0 submitAction,
        MutableState validatingState,
        MutableState inputState,
        RowScope rowScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            NebulaUiPrimitives.renderSection("Cancel", closeAction, null, null, ButtonStyleVariant.Ghost, false, composer, 24630, 44);
            String label = isUiState(validatingState) ? "Validating..." : "Next";
            boolean canSubmit = !StringsKt.isBlank(resolveText(inputState)) && !isUiState(validatingState);
            NebulaUiPrimitives.renderSection(label, submitAction, null, null, ButtonStyleVariant.Primary, canSubmit, composer, 24576, 12);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState inputState, MutableState errorState, String value) {
        resetUiState(inputState, value);
        resetUiStatePrimary(errorState, null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveColumnScope(
        ColumnScope columnScope,
        FocusRequester focusRequester,
        MutableState errorState,
        MutableState inputState
    ) {
        Object clipboardResult;
        try {
            clipboardResult = KotlinResultUtils.of(MinecraftAccessor.getInstance().keyboardHandler.getClipboard());
        } catch (Throwable ex) {
            clipboardResult = KotlinResultUtils.of(ResultKt.createFailure(ex));
        }

        if (KotlinStdlib.resultIsSuccess(clipboardResult)) {
            String clipboard = (String) clipboardResult;
            if (StringsKt.isBlank(clipboard)) {
                resetUiStatePrimary(errorState, "Clipboard is empty. Copy a config string first.");
            } else {
                resetUiState(inputState, clipboard);
                resetUiStatePrimary(errorState, null);
            }
        }
        if (KotlinResultUtils.exceptionOrNull(clipboardResult) != null) {
            resetUiStatePrimary(errorState, "Could not read the clipboard. Try pasting with Ctrl+V.");
        }

        ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(focusRequester, 0, 1, null);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(
        FocusRequester focusRequester,
        Function0 submitAction,
        MutableState inputState,
        MutableState errorState,
        MutableState validatingState,
        ColumnScope columnScope,
        Composer composer,
        int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(columnScope) ? 4 : 2;
        }

        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Config string",
                null,
                ThemeColors.INSTANCE.onBackground(composer, 6),
                null,
                0L,
                null,
                null,
                null,
                0L,
                null,
                null,
                0L,
                0,
                false,
                0,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer,
                6,
                0,
                131066
            );

            Object onInputChanged = ComposeStateUtils.remember(
                composer,
                () -> (Function1) str -> resolveUiState(inputState, errorState, (String) str)
            );
            NebulaUiPrimitives.renderSection(
                resolveText(inputState),
                (Function1) onInputChanged,
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                "nbcfg:...",
                null,
                !isUiState(validatingState),
                resolveTextPrimary(errorState) != null,
                null,
                0,
                null,
                null,
                focusRequester,
                null,
                submitAction,
                composer,
                3504,
                48,
                6032
            );

            boolean pasteEnabled = !isUiState(validatingState);
            boolean columnChanged = (dirty & 14) == 4;
            Object cachedPaste = composer.rememberedValue();
            if (columnChanged || cachedPaste == Composer.Companion.getEmpty()) {
                Function0 pasteAction = () -> resolveColumnScope(columnScope, focusRequester, errorState, inputState);
                composer.updateRememberedValue(pasteAction);
                cachedPaste = pasteAction;
            }
            NebulaUiPrimitives.renderSection(
                "Paste from Clipboard",
                (Function0) cachedPaste,
                null,
                "clipboard-copy",
                null,
                pasteEnabled,
                composer,
                3078,
                20
            );

            String errorMessage = resolveTextPrimary(errorState);
            if (errorMessage == null) {
                composer.startReplaceGroup(-1342984939);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1342984938);
                TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    errorMessage,
                    null,
                    ThemeColors.INSTANCE.error(composer, 6),
                    null,
                    TextUnitKt.getSp(12),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    0L,
                    0,
                    false,
                    0,
                    0,
                    null,
                    bodyStyle,
                    composer,
                    24576,
                    0,
                    131050
                );
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(ConfigSharingScreen screen, int idx, Composer composer, int changed) {
        screen.renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return isUiState(state);
    }

    public static final void processUiState(MutableState state, ConfigPayload payload) {
        resetUiStateExtra(state, payload);
    }

    public static final void processUiStateAlt(MutableState state, String error) {
        resetUiStatePrimary(state, error);
    }

    public static final void processUiStateExtra(MutableState state, boolean validating) {
        resetUiStateAlt(state, validating);
    }

    public static final int resolveCount(ConfigSharingScreen screen) {
        return screen.resolveCount();
    }

    public static final Mode resolveConfigSharingScreen(ConfigSharingScreen screen) {
        return screen.resolveTarget();
    }

    public static final void renderSection(ConfigSharingScreen screen, Composer composer, int idx) {
        screen.renderSection(composer, idx);
    }

    public enum Mode {
        EXPORT,
        IMPORT;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final FocusRequester focusRequester;
        public final MutableState uiState;

        public AsyncTask(FocusRequester focusRequester, MutableState uiState, Continuation continuation) {
            super(2, continuation);
            this.focusRequester = focusRequester;
            this.uiState = uiState;
        }

        @Override
        public final Object invokeSuspend(Object result) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(result);
            if (!ConfigSharingScreen.isUiStatePrimary(this.uiState)) {
                ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object value, Continuation continuation) {
            return new AsyncTask(this.focusRequester, this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return this.invokeSuspendBody((CoroutineScope) scope, (Continuation) continuation);
        }
    }

    public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final String text;
        public final MutableState uiState;
        public final MutableState primaryUiState;
        public final MutableState secondaryUiState;

        public PrimaryAsyncTask(
            String text,
            MutableState uiState,
            MutableState primaryUiState,
            MutableState secondaryUiState,
            Continuation continuation
        ) {
            super(2, continuation);
            this.text = text;
            this.uiState = uiState;
            this.primaryUiState = primaryUiState;
            this.secondaryUiState = secondaryUiState;
        }

        @Override
        public final Object invokeSuspend(Object result) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object outcome;
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(result);
                    this.label = 1;
                    outcome = BuildersKt.withContext(Dispatchers.getDefault(), new DecodeTask(this.text, null), this);
                    if (outcome == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> {
                    ResultKt.throwOnFailure(result);
                    outcome = result;
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            Object unboxed = KotlinReflectBridge.Result_unbox_impl((Result) outcome);
            if (MinecraftAccessor.getInstance().gui.screen() == ConfigSharingScreen.INSTANCE) {
                ConfigPayload parsed = (ConfigPayload) (KotlinResultUtils.isFailure(unboxed) ? null : unboxed);
                ConfigSharingScreen.processUiState(this.uiState, parsed);
                Throwable error = KotlinResultUtils.exceptionOrNull(unboxed);
                ConfigSharingScreen.processUiStateAlt(this.primaryUiState, error != null ? error.getMessage() : null);
                ConfigSharingScreen.processUiStateExtra(this.secondaryUiState, false);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object value, Continuation continuation) {
            return new PrimaryAsyncTask(this.text, this.uiState, this.primaryUiState, this.secondaryUiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return this.invokeSuspendBody((CoroutineScope) scope, (Continuation) continuation);
        }

        public static final class DecodeTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public int label;
            public final String text;

            public DecodeTask(String text, Continuation continuation) {
                super(2, continuation);
                this.text = text;
            }

            @Override
            public final Object invokeSuspend(Object result) {
                if (this.label != 0) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(result);
                return KotlinStdlib.resultBox(ConfigSharingUi.resolveTextAlt(this.text));
            }

            @Override
            public final Continuation create(Object value, Continuation continuation) {
                return new DecodeTask(this.text, continuation);
            }

            public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
                return ((DecodeTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object scope, Object continuation) {
                return this.invokeSuspendBody((CoroutineScope) scope, (Continuation) continuation);
            }
        }
    }
}
