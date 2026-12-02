package zip.nebula.client.ui.widget.surface;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.CommandBindsManager;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.PriorityListSettingState;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorFieldWidgets;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorItemPicker;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorNodeTypeSelector;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorToggleRow;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.BooleanSettingState;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;
import zip.nebula.client.ui.compose.runtime.InfoSettingState;
import zip.nebula.client.ui.compose.runtime.MultiSelectSettingState;
import zip.nebula.client.ui.compose.runtime.SelectorSettingState;
import zip.nebula.client.ui.widget.core.DurationSettingDescriptor;
import zip.nebula.client.ui.widget.core.ForgeSetupSettingState;
import zip.nebula.client.ui.widget.core.GridSettingDescriptor;
import zip.nebula.client.ui.widget.core.NumberRangeSettingDescriptor;
import zip.nebula.client.ui.widget.core.PriorityListSettingWidget;
import zip.nebula.client.ui.widget.core.RouteSettingDescriptor;
import zip.nebula.client.ui.widget.core.SlotListSettingState;
import zip.nebula.client.ui.widget.core.StringListSettingState;
import zip.nebula.client.ui.widget.core.StringSettingState;
import zip.nebula.client.ui.widget.input.ColorPickerWidget;
import zip.nebula.client.ui.widget.input.ColorSettingDescriptor;
import zip.nebula.client.ui.widget.input.GridSelectorWidget;
import zip.nebula.client.ui.widget.input.ItemPickerDialogWidget;
import zip.nebula.client.ui.widget.input.KeybindCaptureWidget;
import zip.nebula.client.ui.widget.input.KeybindConflictBanner;
import zip.nebula.client.ui.widget.input.KeybindSettingState;
import zip.nebula.client.ui.widget.input.MultiSelectDropdownWidget;
import zip.nebula.client.ui.widget.input.NumberInputWidget;
import zip.nebula.client.ui.widget.input.NumberRangeInputWidget;
import zip.nebula.client.ui.widget.input.RouteSelectorWidget;
import zip.nebula.client.ui.widget.input.SliderSettingWidget;
import zip.nebula.client.util.kotlin.ComposeStateUtils;

public final class SettingWidgetDispatcher {

    private SettingWidgetDispatcher() {
    }

    public static void renderSettingWidget(
        SettingUiState settingUiState,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(1654221073);
        int index = idx;
        if ((idx & 6) == 0) {
            boolean stateChanged = (idx & 8) == 0
                ? composer2.changed(settingUiState)
                : composer2.changedInstance(settingUiState);
            index = idx | (stateChanged ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            switch ((Object) settingUiState) {
                case BannerSettingState bannerState -> {
                    composer2.startReplaceGroup(445394780);
                    NoticeBannerWidget.renderSectionAlt(
                        bannerState,
                        ComposeLayout.paddingHV(modifier, ComposeUnits.dp(16.0F), ComposeUnits.dp(12.0F)),
                        composer2,
                        BannerSettingState.STABILITY_FLAGS | 14 & index,
                        0
                    );
                    composer2.endReplaceGroup();
                }
                case BooleanSettingState booleanState -> {
                    composer2.startReplaceGroup(445706857);
                    SettingRowContainer.renderSection(
                        booleanState.getSetting().getName(),
                        booleanState.getSetting().getDescription(),
                        modifier,
                        settingUiState,
                        ComposableLambdaKt.rememberComposableLambda(
                            869037564,
                            true,
                            (Function2) (composer, number) -> renderToggleWidget(
                                settingUiState, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                        ),
                        composer2,
                        24576 | 896 & index << 3 | BooleanSettingState.COMPOSE_STABILITY << 9 | 7168 & index << 9,
                        0
                    );
                    composer2.endReplaceGroup();
                }
                case DurationSettingDescriptor durationState -> {
                    composer2.startReplaceGroup(446066922);
                    SettingRowContainer.renderSection(
                        durationState.getSetting().getName(),
                        durationState.getSetting().getDescription(),
                        modifier,
                        settingUiState,
                        ComposableLambdaKt.rememberComposableLambda(
                            903861501,
                            true,
                            (Function2) (composer, number) -> renderNumberWidget(
                                settingUiState, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                        ),
                        composer2,
                        24576 | 896 & index << 3 | DurationSettingDescriptor.STABILITY_FLAGS << 9 | 7168 & index << 9,
                        0
                    );
                    composer2.endReplaceGroup();
                }
                case NumberRangeSettingDescriptor rangeState -> {
                    composer2.startReplaceGroup(446426026);
                    SettingRowContainer.renderSection(
                        rangeState.getSetting().getName(),
                        rangeState.getSetting().getDescription(),
                        modifier,
                        settingUiState,
                        ComposableLambdaKt.rememberComposableLambda(
                            938685438,
                            true,
                            (Function2) (composer, number) -> renderMinMaxWidget(
                                settingUiState, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                        ),
                        composer2,
                        24576 | 896 & index << 3 | NumberRangeSettingDescriptor.STABILITY_FLAGS << 9 | 7168 & index << 9,
                        0
                    );
                    composer2.endReplaceGroup();
                }
                case StringSettingState stringState -> {
                    composer2.startReplaceGroup(446783084);
                    SettingRowContainer.renderSection(
                        stringState.getSetting().getName(),
                        stringState.getSetting().getDescription(),
                        modifier,
                        settingUiState,
                        ComposableLambdaKt.rememberComposableLambda(
                            973509375,
                            true,
                            (Function2) (composer, number) -> renderTextInputWidget(
                                settingUiState, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                        ),
                        composer2,
                        24576 | 896 & index << 3 | StringSettingState.COMPOSE_STABILITY << 9 | 7168 & index << 9,
                        0
                    );
                    composer2.endReplaceGroup();
                }
                case RouteSettingDescriptor routeState -> {
                    composer2.startReplaceGroup(447139243);
                    SettingRowContainer.renderSection(
                        routeState.getSetting().getName(),
                        routeState.getSetting().getDescription(),
                        modifier,
                        settingUiState,
                        ComposableLambdaKt.rememberComposableLambda(
                            1008333312,
                            true,
                            (Function2) (composer, number) -> renderRouteSelectorWidget(
                                settingUiState, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                        ),
                        composer2,
                        24576 | 896 & index << 3 | 7168 & index << 9,
                        0
                    );
                    composer2.endReplaceGroup();
                }
                case StringListSettingState stringListState -> {
                    composer2.startReplaceGroup(447489450);
                    RouteEditorItemPicker.renderPanelAlt(
                        stringListState, modifier, composer2,
                        StringListSettingState.STABILITY_FLAGS | 14 & index | 112 & index, 0
                    );
                    composer2.endReplaceGroup();
                }
                case HotmPlanSettingState hotmPlanState -> {
                    composer2.startReplaceGroup(447664321);
                    SettingRowContainer.renderSection(
                        hotmPlanState.getSetting().getName(),
                        hotmPlanState.getSetting().getDescription(),
                        modifier,
                        null,
                        ComposableLambdaKt.rememberComposableLambda(
                            1077981186,
                            true,
                            (Function2) (composer, number) -> renderTokenPathWidget(
                                settingUiState, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                        ),
                        composer2,
                        24576 | 896 & index << 3,
                        8
                    );
                    composer2.endReplaceGroup();
                }
                case ForgeSetupSettingState forgeState -> {
                    composer2.startReplaceGroup(568639838);
                    ItemPickerDialogWidget.renderSection(
                        forgeState, modifier, composer2,
                        ForgeSetupSettingState.STABILITY_FLAGS | 14 & index | 112 & index, 0
                    );
                    composer2.endReplaceGroup();
                }
                case SelectorSettingState selectorState -> {
                    composer2.startReplaceGroup(448055944);
                    SettingRowContainer.renderSection(
                        selectorState.getSetting().getName(),
                        selectorState.getSetting().getDescription(),
                        modifier,
                        settingUiState,
                        ComposableLambdaKt.rememberComposableLambda(
                            1147629060,
                            true,
                            (Function2) (composer, number) -> renderSelectorWidget(
                                settingUiState, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                        ),
                        composer2,
                        24576 | 896 & index << 3 | SelectorSettingState.COMPOSE_STABILITY << 9 | 7168 & index << 9,
                        0
                    );
                    composer2.endReplaceGroup();
                }
                case MultiSelectSettingState multiSelectState -> {
                    composer2.startReplaceGroup(448418241);
                    MultiSelectDropdownWidget.renderSection(
                        multiSelectState, modifier, composer2,
                        MultiSelectSettingState.COMPOSE_STABILITY | 14 & index | 112 & index, 0
                    );
                    composer2.endReplaceGroup();
                }
                case PriorityListSettingState priorityState -> {
                    composer2.startReplaceGroup(448597638);
                    PriorityListSettingWidget.renderPrioritySetting(
                        priorityState, modifier, composer2,
                        PriorityListSettingState.COMPOSE_STABILITY | 14 & index | 112 & index, 0
                    );
                    composer2.endReplaceGroup();
                }
                case GridSettingDescriptor gridState -> {
                    composer2.startReplaceGroup(448771393);
                    SettingRowContainer.renderSection(
                        gridState.getSetting().getName(),
                        gridState.getSetting().getDescription(),
                        modifier,
                        null,
                        ComposableLambdaKt.rememberComposableLambda(
                            -542553404,
                            true,
                            (Function2) (composer, number) -> renderGridScaleWidget(
                                settingUiState, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                        ),
                        composer2,
                        24576 | 896 & index << 3,
                        8
                    );
                    composer2.endReplaceGroup();
                }
                case SlotListSettingState slotListState -> {
                    composer2.startReplaceGroup(568674426);
                    SliderSettingWidget.renderSection(
                        slotListState, modifier, composer2,
                        SlotListSettingState.STABILITY_FLAGS | 14 & index | 112 & index, 0
                    );
                    composer2.endReplaceGroup();
                }
                case KeybindSettingState keybindState -> {
                    composer2.startReplaceGroup(449160350);
                    renderKeybindSettingBranch(keybindState, settingUiState, modifier, composer2, index);
                    composer2.endReplaceGroup();
                }
                case ColorSettingDescriptor colorState -> {
                    composer2.startReplaceGroup(450667787);
                    SettingRowContainer.renderSection(
                        colorState.getSetting().getName(),
                        colorState.getSetting().getDescription(),
                        modifier,
                        settingUiState,
                        ComposableLambdaKt.rememberComposableLambda(
                            -438081593,
                            true,
                            (Function2) (composer, number) -> renderColorPickerWidget(
                                settingUiState, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                        ),
                        composer2,
                        24576 | 896 & index << 3 | ColorSettingDescriptor.STABILITY_FLAGS << 9 | 7168 & index << 9,
                        0
                    );
                    composer2.endReplaceGroup();
                }
                case InfoSettingState infoState -> {
                    composer2.startReplaceGroup(451024597);
                    SettingRowContainer.renderSection(
                        infoState.getSetting().getName(),
                        infoState.getSetting().getDescription(),
                        modifier,
                        null,
                        ComposableLambdaKt.rememberComposableLambda(
                            -403257656,
                            true,
                            (Function2) (composer, number) -> renderInfoBannerWidget(
                                settingUiState, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                        ),
                        composer2,
                        24576 | 896 & index << 3,
                        8
                    );
                    composer2.endReplaceGroup();
                }
                case null, default -> {
                    composer2.startReplaceGroup(568560792);
                    composer2.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSettingWidget(
                    settingUiState, capMod, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static void renderKeybindSettingBranch(
        KeybindSettingState keybindState,
        SettingUiState settingUiState,
        Modifier modifier,
        Composer composer2,
        int index
    ) {
        State observedKeybind = keybindState.observeAsState(
            composer2, KeybindSettingState.COMPOSE_STABILITY | 14 & index
        );
        Keybind currentKeybind = (Keybind) observedKeybind.getValue();
        boolean keybindChanged = composer2.changed(currentKeybind);
        Object cachedStoredConflict = composer2.rememberedValue();
        if (keybindChanged || cachedStoredConflict == Composer.Companion.getEmpty()) {
            cachedStoredConflict = CommandBindsManager.INSTANCE.resolveTarget(
                (KeybindSetting) keybindState.getSetting()
            );
            composer2.updateRememberedValue(cachedStoredConflict);
        }
        ConflictInfo storedConflict = (ConflictInfo) cachedStoredConflict;

        Object cachedPendingConflict = composer2.rememberedValue();
        if (cachedPendingConflict == Composer.Companion.getEmpty()) {
            cachedPendingConflict = ComposeStateUtils.mutableStateOf(null);
            composer2.updateRememberedValue(cachedPendingConflict);
        }
        final MutableState pendingConflictState = (MutableState) cachedPendingConflict;

        Keybind effectKey = (Keybind) observedKeybind.getValue();
        Object cachedClearEffect = composer2.rememberedValue();
        if (cachedClearEffect == Composer.Companion.getEmpty()) {
            cachedClearEffect = new ConflictClearEffect(pendingConflictState, null);
            composer2.updateRememberedValue(cachedClearEffect);
        }
        EffectsKt.LaunchedEffect(effectKey, (Function2) cachedClearEffect, composer2, Keybind.STABILITY_FLAGS);

        final ConflictInfo activeConflict = storedConflict != null
            ? storedConflict
            : (ConflictInfo) pendingConflictState.getValue();

        Modifier colMod = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
        MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
            Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
        );
        ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, colMod);

        SettingRowContainer.renderSection(
            keybindState.getSetting().getName(),
            keybindState.getSetting().getDescription(),
            null,
            null,
            ComposableLambdaKt.rememberComposableLambda(
                1178482236,
                true,
                (Function2) (composer, number) -> renderKeybindWidget(
                    settingUiState, activeConflict, pendingConflictState,
                    (Composer) composer, ((Number) number).intValue()
                ),
                composer2,
                54
            ),
            composer2,
            24576,
            12
        );
        if (activeConflict != null) {
            composer2.startReplaceGroup(344601386);
            KeybindConflictBanner.renderConflictBanner(activeConflict, 0.0F, composer2, ConflictInfo.COMPOSE_STABILITY, 2);
            composer2.endReplaceGroup();
        } else {
            composer2.startReplaceGroup(344678266);
            composer2.endReplaceGroup();
        }
        composer2.endNode();
    }

    public static ConflictInfo findKeybindConflict(SettingUiState settingUiState, Keybind keybind) {
        ConflictInfo conflict = CommandBindsManager.INSTANCE.resolveTarget(
            (KeybindSetting) ((KeybindSettingState) settingUiState).getSetting(), keybind
        );
        if (conflict != null && conflict.getSeverity() == HotmValidationSeverity.BLOCKED) {
            return conflict;
        }
        return null;
    }

    public static Unit renderKeybindWidget(
        SettingUiState settingUiState,
        ConflictInfo conflictInfo,
        MutableState pendingConflictState,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            KeybindSettingState keybindState = (KeybindSettingState) settingUiState;
            boolean stateChanged = composer.changedInstance(settingUiState);
            Object cachedChecker = composer.rememberedValue();
            if (stateChanged || cachedChecker == Composer.Companion.getEmpty()) {
                Function1 checker = keybind -> findKeybindConflict(settingUiState, (Keybind) keybind);
                composer.updateRememberedValue(checker);
                cachedChecker = checker;
            }
            Function1 onConflict = (Function1) ComposeStateUtils.remember(
                composer,
                () -> (Function1) (detected -> {
                    pendingConflictState.setValue((ConflictInfo) detected);
                    return Unit.INSTANCE;
                })
            );
            KeybindCaptureWidget.renderSection(
                keybindState,
                null,
                conflictInfo,
                (Function1) cachedChecker,
                onConflict,
                composer,
                24576 | KeybindSettingState.COMPOSE_STABILITY | ConflictInfo.COMPOSE_STABILITY << 6,
                2
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderToggleWidget(SettingUiState settingUiState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            RouteEditorToggleRow.renderPanel(
                (BooleanSettingState) settingUiState, null, composer, BooleanSettingState.COMPOSE_STABILITY, 2
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderNumberWidget(SettingUiState settingUiState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NumberInputWidget.renderSection(
                (DurationSettingDescriptor) settingUiState, null, composer, DurationSettingDescriptor.STABILITY_FLAGS, 2
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderMinMaxWidget(SettingUiState settingUiState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NumberRangeInputWidget.renderSection(
                (NumberRangeSettingDescriptor) settingUiState,
                null,
                composer,
                NumberRangeSettingDescriptor.STABILITY_FLAGS,
                2
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderTextInputWidget(SettingUiState settingUiState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            RouteEditorFieldWidgets.renderPanel(
                (StringSettingState) settingUiState, null, composer, StringSettingState.COMPOSE_STABILITY, 2
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderRouteSelectorWidget(SettingUiState settingUiState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            RouteSelectorWidget.renderSection((RouteSettingDescriptor) settingUiState, null, composer, 0, 2);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderTokenPathWidget(SettingUiState settingUiState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            HotmTreePlannerView.renderSection(
                (HotmPlanSettingState) settingUiState, null, composer, HotmPlanSettingState.COMPOSE_STABILITY, 2
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderSelectorWidget(SettingUiState settingUiState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            RouteEditorNodeTypeSelector.renderPanel(
                (SelectorSettingState) settingUiState, null, composer, SelectorSettingState.COMPOSE_STABILITY, 2
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderGridScaleWidget(SettingUiState settingUiState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            GridSelectorWidget.renderSection(
                (GridSettingDescriptor) settingUiState, null, composer, GridSettingDescriptor.STABILITY_FLAGS, 2
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderColorPickerWidget(SettingUiState settingUiState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            ColorPickerWidget.renderSection(
                (ColorSettingDescriptor) settingUiState, null, composer, ColorSettingDescriptor.STABILITY_FLAGS, 2
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderInfoBannerWidget(SettingUiState settingUiState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NoticeBannerWidget.renderSection(
                (InfoSettingState) settingUiState, null, composer, InfoSettingState.COMPOSE_STABILITY, 2
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class ConflictClearEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final MutableState conflictState;

        public ConflictClearEffect(MutableState conflictState, Continuation continuation) {
            super(2, continuation);
            this.conflictState = conflictState;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            this.conflictState.setValue(null);
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new ConflictClearEffect(this.conflictState, continuation);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((ConflictClearEffect) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }
}
