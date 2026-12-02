package zip.nebula.client.ui.screen.routes;

import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.core.RoutesBrowserScreen;
import zip.nebula.client.ui.screen.core.RoutesScreenState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class RoutesDialogsUi {
    private RoutesDialogsUi() {
    }

    private static void submitNewRoute(
            Function2 onConfirm,
            MutableState nameState,
            MutableState errorState,
            MutableState modeState
    ) {
        String name = (String) nameState.getValue();
        if (StringsKt.isBlank(name)) {
            errorState.setValue("Route name is required");
            return;
        }
        if (RouteRegistry.INSTANCE.getText(name) != null) {
            errorState.setValue("A route named '" + name + "' already exists");
            return;
        }
        onConfirm.invoke((RouteBuilderCommand.PrimaryMode) modeState.getValue(), name);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderCreateRouteDialog(
            RoutesScreenState screenState,
            Function0 onCancel,
            Function2 onConfirm,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(-1524520643);
        int dirty = changed;
        if ((changed & 48) == 0) {
            dirty = changed | (composer.changedInstance(onCancel) ? 32 : 16);
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onConfirm) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 145) != 144, dirty & 1)) {
            MutableState modeState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(RouteBuilderCommand.PrimaryMode.Simple)
            );
            MutableState nameState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf("")
            );
            MutableState errorState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(null)
            );
            NebulaUiPrimitives.renderSection(
                    "Create Route",
                    onCancel,
                    null,
                    null,
                    ComposeUnits.dp(420.0F),
                    false,
                    ComposableLambdaKt.rememberComposableLambda(
                            -1786197281,
                            true,
                            (Function3) (rowScope, innerComposer, innerChanged) -> composeCreateActions(
                                    onCancel,
                                    onConfirm,
                                    nameState,
                                    errorState,
                                    modeState,
                                    (RowScope) rowScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    ComposableLambdaKt.rememberComposableLambda(
                            538080200,
                            true,
                            (Function3) (columnScope, innerComposer, innerChanged) -> composeCreateBody(
                                    modeState,
                                    nameState,
                                    errorState,
                                    (ColumnScope) columnScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    14180358 | 112 & dirty,
                    44
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderCreateRouteDialog(
                        screenState,
                        onCancel,
                        onConfirm,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeCreateActions(
            Function0 onCancel,
            Function2 onConfirm,
            MutableState nameState,
            MutableState errorState,
            MutableState modeState,
            RowScope rowScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSection(
                    "Cancel",
                    onCancel,
                    null,
                    null,
                    ButtonStyleVariant.Ghost,
                    false,
                    composer,
                    24582,
                    44
            );
            Function0 onCreate = (Function0) ComposeStateUtils.remember(
                    composer,
                    composer.changed(onConfirm),
                    () -> (Function0) (() -> {
                        submitNewRoute(onConfirm, nameState, errorState, modeState);
                        return Unit.INSTANCE;
                    })
            );
            NebulaUiPrimitives.renderSection(
                    "Create",
                    onCreate,
                    null,
                    "plus",
                    ButtonStyleVariant.Primary,
                    false,
                    composer,
                    27654,
                    36
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeCreateBody(
            MutableState modeState,
            MutableState nameState,
            MutableState errorState,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            renderLabeledFieldGroup(
                    "Type",
                    ComposableLambdaKt.rememberComposableLambda(
                            -390635203,
                            true,
                            (Function2) (innerComposer, innerChanged) -> composeModeFlowRow(
                                    modeState,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    54
            );
            renderLabeledFieldGroup(
                    "Name",
                    ComposableLambdaKt.rememberComposableLambda(
                            -2029785228,
                            true,
                            (Function2) (innerComposer, innerChanged) -> composeNameInput(
                                    nameState,
                                    errorState,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    54
            );
            String errorText = (String) errorState.getValue();
            if (errorText == null) {
                composer.startReplaceGroup(1130257380);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1130257381);
                renderErrorMessage(errorText, composer, 0);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeModeFlowRow(MutableState modeState, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            FlowLayoutKt.FlowRow(
                    null,
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                    null,
                    0,
                    0,
                    (Function3) ComposableLambdaKt.rememberComposableLambda(
                            524054178,
                            true,
                            (Function3) (flowScope, innerComposer, innerChanged) -> composeModeChips(
                                    modeState,
                                    (FlowRowScope) flowScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    1573296,
                    57
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeModeChips(
            MutableState modeState,
            FlowRowScope flowScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            for (Object item : RouteBuilderCommand.PrimaryMode.getEntries()) {
                RouteBuilderCommand.PrimaryMode mode = (RouteBuilderCommand.PrimaryMode) item;
                boolean selected = modeState.getValue() == mode;
                boolean modeDirty = composer.changed(mode.ordinal());
                Object onClick = ComposeStateUtils.remember(
                        composer,
                        modeDirty,
                        () -> (Function0) (() -> {
                            modeState.setValue(mode);
                            return Unit.INSTANCE;
                        })
                );
                RoutesBrowserScreen.bridgeRenderModeChip(
                        mode.name(),
                        RoutesBrowserScreen.resolveModeColor(mode),
                        selected,
                        (Function0) onClick,
                        composer,
                        0
                );
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeNameInput(
            MutableState nameState,
            MutableState errorState,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String currentName = (String) nameState.getValue();
            boolean hasError = errorState.getValue() != null;
            Function1 onNameChange = (Function1) ComposeStateUtils.remember(
                    composer,
                    () -> (Function1) (val -> {
                        nameState.setValue((String) val);
                        errorState.setValue(null);
                        return Unit.INSTANCE;
                    })
            );
            NebulaUiPrimitives.renderSection(
                    currentName,
                    onNameChange,
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    "Enter route name...",
                    null,
                    false,
                    hasError,
                    null,
                    0,
                    null,
                    null,
                    null,
                    null,
                    null,
                    composer,
                    3504,
                    0,
                    16304
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderLabeledFieldGroup(String label, Function2 content, Composer composer, int changed) {
        composer = composer.startRestartGroup(401296652);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(label) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(content) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                    Alignment.Companion.getStart(),
                    composer,
                    6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, Modifier.Companion);
            renderFieldLabel(label, composer, 14 & dirty);
            content.invoke(composer, 14 & dirty >> 3);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderLabeledFieldGroup(label, content, (Composer) c, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderFieldLabel(String label, Composer composer, int changed) {
        composer = composer.startRestartGroup(1273338298);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(label) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    label,
                    null,
                    ThemeColors.INSTANCE.onSurface(composer, 6),
                    null,
                    TextUnitKt.getSp(12),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    TextUnitKt.getSp(15),
                    0,
                    false,
                    0,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer,
                    24576 | 14 & dirty,
                    48,
                    129002
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderFieldLabel(label, (Composer) c, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderErrorMessage(String errorText, Composer composer, int changed) {
        composer = composer.startRestartGroup(-1978208645);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(errorText) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    errorText,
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
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer,
                    24576 | 14 & dirty,
                    0,
                    131050
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderErrorMessage(errorText, (Composer) c, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderDeleteRouteDialog(
            String routeDisplayName,
            Function0 onCancel,
            Function0 onConfirmDelete,
            Composer composer,
            int changed
    ) {
        RoutesTestDialogUi.renderDeleteRouteDialog(routeDisplayName, onCancel, onConfirmDelete, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderTestRouteDialog(
            NamedSettingOption option,
            Function0 onCancel,
            Function1 onConfirmTest,
            Composer composer,
            int changed
    ) {
        RoutesTestDialogUi.renderTestRouteDialog(option, onCancel, onConfirmTest, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeTestToggleList(
            boolean showWarpToggle,
            MutableState loopState,
            MutableState oneWaypointState,
            MutableState detectIndexState,
            MutableState tryAnyVisibleState,
            MutableState tryLastPointState,
            MutableState shouldWarpState,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        return RoutesTestDialogUi.composeTestToggleList(
                showWarpToggle,
                loopState,
                oneWaypointState,
                detectIndexState,
                tryAnyVisibleState,
                tryLastPointState,
                shouldWarpState,
                columnScope,
                composer,
                changed
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderTestToggleRow(
            String label,
            boolean checked,
            Function1 onCheckedChange,
            Composer composer,
            int changed
    ) {
        RoutesTestDialogUi.renderTestToggleRow(label, checked, onCheckedChange, composer, changed);
    }
}
