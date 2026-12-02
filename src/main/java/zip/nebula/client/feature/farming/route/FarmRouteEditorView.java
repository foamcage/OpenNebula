package zip.nebula.client.feature.farming.route;

import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.LayoutDirection;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.ui.compose.adapter.PopupPositionProviderAdapter;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.rotation.core.Rotation;

public final class FarmRouteEditorView {
    public static final float RATIO;
    public static final FarmSetup farmSetup;

    static {
        RATIO = ComposeUnits.dp(312.0F);
        FarmingNode[] farmingNodes = new FarmingNode[]{
            new FarmingNode(new FarmingPosition(0, 70, 0), new FarmingRotation(90.0F, 0.0F), new FarmingInput(true)),
            new FarmingNode(
                new FarmingPosition(0, 70, 90),
                new FarmingRotation(90.0F, 0.0F),
                new FarmingInput(false, false, true, false, false, false, false, 123, null)
            )
        };
        farmSetup = new FarmSetup("melon", SkyblockCropType.MELON, CollectionsKt.listOf(farmingNodes));
    }

    static int dirtyInstanceBit(Composer composer, Object value, int changed, int stabilityMask, int trueBit, int falseBit) {
        boolean hasChanged = (changed & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return hasChanged ? trueBit : falseBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(710765409);
        if (primaryComposer.shouldExecute(changed != 0, changed & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            Object entry = primaryComposer.consume(HudComposeLocals.getLOCAL_HUD_EDIT_MODE());
            boolean matched = (Boolean) entry;
            FarmSetup primaryFarmSetup;
            if (matched) {
                primaryFarmSetup = farmSetup;
            } else {
                primaryFarmSetup = FarmEditorFeature.INSTANCE.getFarmSetup();
                if (primaryFarmSetup == null) {
                    ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
                    if (scopeUpdateScope != null) {
                        scopeUpdateScope.updateScope(
                            (Function2) (composer, number) -> FarmRouteEditorView.composeContent(changed, (Composer) composer, ((Number) number).intValue())
                        );
                    }
                    return;
                }
            }
            FarmSetup secondaryFarmSetup = primaryFarmSetup;
            FarmEditorFeature.Node node = matched ? FarmEditorFeature.Node.AppendEntry.INSTANCE : FarmEditorFeature.INSTANCE.getUiStateFallback();
            FarmEditorFeature.Guide guide = FarmEditorFeature.INSTANCE.resolveGuideForFarmSetup(secondaryFarmSetup);
            final boolean primaryEnabled = !matched && FarmEditorFeature.INSTANCE.isReadyPrimary();
            HudResizeLayout.hudResizeContainer(
                null,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -438088503,
                    true,
                    (Function3) (boxScope, composer, number) -> FarmRouteEditorView.composeContentPrimary(
                        matched, secondaryFarmSetup, primaryEnabled, guide, node, (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    primaryComposer,
                    54
                ),
                primaryComposer,
                384,
                3
            );
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope recomposeScope = primaryComposer.endRestartGroup();
        if (recomposeScope != null) {
            recomposeScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentPrimary(changed, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(FarmSetup primaryFarmSetup, String label, boolean enabled, Function0 action, Composer primaryComposer, int changed) {
        FarmRouteEditorHeaderFarmListUi.renderHeaderSection(primaryFarmSetup, label, enabled, action, primaryComposer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(FarmSetup primaryFarmSetup, List list, String label, Function0 action, Composer primaryComposer, int changed) {
        FarmRouteEditorHeaderFarmListUi.renderFarmListSection(primaryFarmSetup, list, label, action, primaryComposer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(Composer primaryComposer, int changed) {
        FarmRouteEditorHeaderFarmListUi.renderCopyModeSection(primaryComposer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(List list, Composer composer, int changed) {
        FarmRouteEditorViewSections.renderSection(list, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(FarmSetup primaryFarmSetup, Composer primaryComposer, int changed) {
        FarmRouteEditorWidgetsUi.renderCropSelectorSection(primaryFarmSetup, primaryComposer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(SkyblockCropType skyblockCropType, boolean enabled, Function1 callback, Function0 action, Composer primaryComposer, int changed) {
        FarmRouteEditorWidgetsUi.renderCropTileSection(skyblockCropType, enabled, callback, action, primaryComposer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(FarmSetup primaryFarmSetup, Rotation rotation, Composer composer, int changed) {
        FarmRouteEditorViewSections.renderSection(primaryFarmSetup, rotation, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(
        String label, float dimension, Function1 callback, boolean enabled, Modifier modifier, Composer primaryComposer, int changed, int defaultFlags
    ) {
        FarmRouteEditorWidgetsUi.renderRotationDialSection(label, dimension, callback, enabled, modifier, primaryComposer, changed, defaultFlags);
    }

    static final String resolveLabelForRatio(float dimension) {
        if (dimension % 1.0F == 0.0F) {
            return String.valueOf((int) dimension);
        }
        return String.format("%.1f", dimension);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(FarmEditorFeature.Node node, Composer composer, int changed) {
        FarmRouteEditorViewSections.renderSectionExtra(node, composer, changed);
    }

    static final void processFarmingInput(FarmingInput farmingInput) {
        FarmEditorFeature.INSTANCE.applyFarmingInput(farmingInput);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(String label, boolean enabled, float dimension, Function0 action, Composer composer, int changed, int defaultFlags) {
        FarmRouteEditorViewSections.renderSection(label, enabled, dimension, action, composer, changed, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(FarmEditorFeature.Node node, Composer primaryComposer, int changed) {
        FarmRouteEditorWidgetsUi.renderNodeHintSection(node, primaryComposer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(FarmSetup primaryFarmSetup, FarmEditorFeature.Node node, boolean enabled, Composer composer, int changed) {
        FarmRouteEditorViewSections.renderSection(primaryFarmSetup, node, enabled, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondary(Composer primaryComposer, int changed) {
        FarmRouteEditorWidgetsUi.renderChatHintSection(primaryComposer, changed);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static final void renderSectionAlt(boolean enabled, Function0 action, Function3 content, Composer primaryComposer, int changed) {
        FarmRouteEditorWidgetsUi.renderClickableRow(enabled, action, content, primaryComposer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(SkyblockCropType skyblockCropType, float dimension, Composer primaryComposer, int changed) {
        FarmRouteEditorWidgetsUi.renderCropIcon(skyblockCropType, dimension, primaryComposer, changed);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static final void renderSectionSecondary(String label, Modifier modifier, Function2 block, Composer primaryComposer, int changed, int defaultFlags) {
        FarmRouteEditorWidgetsUi.renderTooltipWrapper(label, modifier, block, primaryComposer, changed, defaultFlags);
    }

    static final boolean matchesUiState(MutableState state) {
        return (Boolean) ((State) state).getValue();
    }

    static final void processUiState(MutableState state, boolean enabled) {
        state.setValue(Boolean.valueOf(enabled));
    }

    static final String resolveLabelForUiState(MutableState state) {
        return (String) ((State) state).getValue();
    }

    static final void processUiStateAlt(MutableState state, String label) {
        state.setValue(label);
    }

    static final SkyblockCropType computeSkyblockCropType(MutableState state) {
        return (SkyblockCropType) ((State) state).getValue();
    }

    static final void processUiStateExtra(MutableState state, SkyblockCropType skyblockCropType) {
        state.setValue(skyblockCropType);
    }

    static final boolean matchesSnakeMessage(State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestamp(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final boolean matchesSnakeMessagePrimary(State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestampPrimary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final boolean matchesSnakeMessageSecondary(State state) {
        return (Boolean) state.getValue();
    }

    static final boolean matchesSnakeMessageFallback(State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit composeContent(int changed, Composer composer, int primaryChanged) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onUiState(MutableState state) {
        processUiState(state, !matchesUiState(state));
        return Unit.INSTANCE;
    }

    public static final Unit onUiStatePrimary(MutableState state) {
        processUiState(state, false);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(
        boolean enabled, FarmSetup primaryFarmSetup, boolean primaryEnabled, FarmEditorFeature.Guide guide, FarmEditorFeature.Node node, BoxScope boxScope, Composer composer, int changed
    ) {
        return FarmRouteEditorViewSections.composeContent(enabled, primaryFarmSetup, primaryEnabled, guide, node, boxScope, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentPrimary(
        boolean enabled, FarmSetup primaryFarmSetup, boolean primaryEnabled, FarmEditorFeature.Guide guide, FarmEditorFeature.Node node, BoxScope primaryBoxScope, Composer primaryComposer, int changed
    ) {
        if (primaryComposer.shouldExecute((changed & 17) != 16, changed & 1)) {
            MacroHudComponents.renderSection(
                ComposeLayout.width(Modifier.Companion, RATIO),
                0.0F,
                0.0F,
                ComposableLambdaKt.rememberComposableLambda(
                    -346845803,
                    true,
                    (Function3) (boxScope, composer, number) -> FarmRouteEditorView.composeContent(
                        enabled, primaryFarmSetup, primaryEnabled, guide, node, (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    primaryComposer,
                    54
                ),
                primaryComposer,
                3078,
                6
            );
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(int changed, Composer composer, int primaryChanged) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(
        FarmSetup primaryFarmSetup, boolean enabled, String label, long colorValue, RowScope rowScope, Composer composer, int changed
    ) {
        return FarmRouteEditorHeaderFarmListUi.composeHeaderRowContent(primaryFarmSetup, enabled, label, colorValue, rowScope, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(
        boolean enabled, Function0 action, FarmSetup primaryFarmSetup, String label, long colorValue, Composer primaryComposer, int changed
    ) {
        return FarmRouteEditorHeaderFarmListUi.composeHeaderDropdownWrapper(enabled, action, primaryFarmSetup, label, colorValue, primaryComposer, changed);
    }

    public static final Unit composeContentExtra(
        FarmSetup primaryFarmSetup, String label, boolean enabled, Function0 action, int changed, Composer composer, int primaryChanged
    ) {
        renderSection(primaryFarmSetup, label, enabled, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmSetup(FarmSetup primaryFarmSetup, Function0 action) {
        FarmEditorFeature.INSTANCE.applyLabel(primaryFarmSetup.getName());
        action.invoke();
        return Unit.INSTANCE;
    }

    public static final Unit onFarmSetupPrimary(FarmSetup primaryFarmSetup, Function0 action) {
        FarmEditorFeature.INSTANCE.handleFarmEditor(primaryFarmSetup);
        action.invoke();
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(FarmSetup primaryFarmSetup, Function0 action, Composer composer, int changed) {
        return FarmRouteEditorHeaderFarmListUi.composeCopyFarmButton(primaryFarmSetup, action, composer, changed);
    }

    public static final Unit onFarmSetupAlt(FarmSetup primaryFarmSetup, MutableState state) {
        processUiStateAlt(state, null);
        FarmEditorFeature.INSTANCE.applyLabelPrimary(primaryFarmSetup.getName());
        return Unit.INSTANCE;
    }

    public static final Unit onFarmSetupPrimaryAlt(FarmSetup primaryFarmSetup, MutableState state) {
        processUiStateAlt(state, primaryFarmSetup.getName());
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(
        FarmSetup primaryFarmSetup, boolean enabled, String label, Function0 action, MutableState state, RowScope rowScope, Composer primaryComposer, int primaryChanged
    ) {
        return FarmRouteEditorHeaderFarmListUi.composeFarmRowContent(primaryFarmSetup, enabled, label, action, state, rowScope, primaryComposer, primaryChanged);
    }

    public static final Unit onFunction(Function0 action) {
        FarmEditorFeature.INSTANCE.updateStateAlt();
        action.invoke();
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondary(
        FarmSetup primaryFarmSetup, List list, String label, Function0 action, int changed, Composer composer, int primaryChanged
    ) {
        renderSectionAlt(primaryFarmSetup, list, label, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondary(int changed, Composer composer, int primaryChanged) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(List list, int changed, Composer composer, int primaryChanged) {
        renderSection(list, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onSkyblockCropType(SkyblockCropType skyblockCropType, MutableState state, boolean enabled) {
        SkyblockCropType nextCrop;
        if (enabled) {
            nextCrop = skyblockCropType;
        } else {
            SkyblockCropType current = computeSkyblockCropType(state);
            nextCrop = current != null && current != skyblockCropType ? current : null;
        }
        processUiStateExtra(state, nextCrop);
        return Unit.INSTANCE;
    }

    public static final Unit onSkyblockCropType(SkyblockCropType skyblockCropType) {
        FarmEditorFeature.INSTANCE.applySkyblockCropType(skyblockCropType);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(
        FarmSetup primaryFarmSetup, MutableState state, FlowRowScope flowRowScope, Composer composer, int primaryChanged
    ) {
        return FarmRouteEditorWidgetsUi.composeCropFlowGrid(primaryFarmSetup, state, flowRowScope, composer, primaryChanged);
    }

    public static final Unit composeContentExtra(FarmSetup primaryFarmSetup, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(primaryFarmSetup, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentEntry(
        SkyblockCropType skyblockCropType, boolean enabled, Function1 callback, Function0 action, int changed, Composer composer, int primaryChanged
    ) {
        renderSectionExtra(skyblockCropType, enabled, callback, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmSetup(FarmSetup primaryFarmSetup) {
        FarmEditorFeature.INSTANCE.applyEnabledSecondary(!primaryFarmSetup.isSameRotation());
        return Unit.INSTANCE;
    }

    public static final Unit onSkyblockCropTypePrimary(SkyblockCropType skyblockCropType) {
        FarmEditorFeature.INSTANCE.applyRatio(skyblockCropType.getRatio());
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(SkyblockCropType skyblockCropType, Composer composer, int changed) {
        return FarmRouteEditorWidgetsUi.composePitchPresetButton(skyblockCropType, composer, changed);
    }

    public static final Unit composeContentAlt(FarmSetup primaryFarmSetup, Rotation rotation, int changed, Composer composer, int primaryChanged) {
        renderSection(primaryFarmSetup, rotation, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFunctionAlt(Function1 callback) {
        callback.invoke(Boolean.FALSE);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(String label, Function1 callback, boolean enabled, Composer composer, int changed) {
        return FarmRouteEditorWidgetsUi.composeDialStepButton("chevron-left", "Previous " + label, callback, false, enabled, composer, changed);
    }

    public static final Unit onFunctionPrimary(Function1 callback) {
        callback.invoke(Boolean.TRUE);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentPrimary(String label, Function1 callback, boolean enabled, Composer composer, int changed) {
        return FarmRouteEditorWidgetsUi.composeDialStepButton("chevron-right", "Next " + label, callback, true, enabled, composer, changed);
    }

    public static final Unit composeContent(
        String label, float dimension, Function1 callback, boolean enabled, Modifier modifier, int changed, int primaryChanged, Composer composer, int secondaryChanged
    ) {
        renderSection(label, dimension, callback, enabled, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInput(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, !farmingInput.isForward(), false, false, false, false, false, false, 124, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputPrimary(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, false, !farmingInput.isLeft(), false, false, false, false, 115, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputSecondary(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, !farmingInput.isBackward(), false, false, false, false, false, 124, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputFallback(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, false, false, !farmingInput.isRight(), false, false, false, 115, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputExtra(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, false, false, false, false, false, !farmingInput.isSprint(), 63, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputAux(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, false, false, false, false, !farmingInput.isSneak(), false, 95, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputNext(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, false, false, false, !farmingInput.isJump(), false, false, 111, null));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondary(FarmEditorFeature.Node node, int changed, Composer composer, int primaryChanged) {
        renderSectionExtra(node, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(
        String label, boolean enabled, float dimension, Function0 action, int changed, int primaryChanged, Composer composer, int secondaryChanged
    ) {
        renderSection(label, enabled, dimension, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(FarmEditorFeature.Node node, int changed, Composer composer, int primaryChanged) {
        renderSectionPrimary(node, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondaryAlt(FarmEditorFeature.Node node, int changed, Composer composer, int primaryChanged) {
        renderSectionPrimary(node, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFunctionTask(FarmEditorFeature.Node node) {
        FarmEditorFeature.INSTANCE.resolveNode(((FarmEditorFeature.Node.NodePrimary) node).getIndex());
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(
        FarmSetup primaryFarmSetup, FarmEditorFeature.Node node, boolean enabled, int changed, Composer composer, int primaryChanged
    ) {
        renderSection(primaryFarmSetup, node, enabled, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentFallback(int changed, Composer composer, int primaryChanged) {
        renderSectionSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(boolean enabled, Function0 action, Function3 content, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(enabled, action, content, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondary(SkyblockCropType skyblockCropType, float dimension, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(skyblockCropType, dimension, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(String label, Composer composer, int changed) {
        return FarmRouteEditorWidgetsUi.composeTooltipPopup(label, composer, changed);
    }

    public static final Unit composeContentItem(String label, Modifier modifier, Function2 block, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionSecondary(label, modifier, block, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final boolean matchesSnakeMessageExtra(State state) {
        return matchesSnakeMessage(state);
    }

    public static final class StartMacroRef extends FunctionReferenceImpl implements Function0 {
        public StartMacroRef(Object entry) {
            super(0, entry, FarmEditorFeature.class, "startMacro", "startMacro()V", 0);
        }

        public final void dispatchTarget() {
            ((FarmEditorFeature) this.receiver).updateStateActive();
        }

        @Override
        public Object invoke() {
            this.dispatchTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class FunctionTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final Function1 function;
        public final State snakeMessage;

        public FunctionTask(Function1 primaryFunction, State primarySnakeMessage, Continuation continuation) {
            super(2, continuation);
            this.function = primaryFunction;
            this.snakeMessage = primarySnakeMessage;
        }

        @Override
        public final Object invokeSuspend(Object entry) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(entry);
            this.function.invoke(Boolean.valueOf(FarmRouteEditorView.matchesSnakeMessageExtra(this.snakeMessage)));
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object entry, Continuation continuation) {
            return new FarmRouteEditorView.FunctionTask(this.function, this.snakeMessage, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((FarmRouteEditorView.FunctionTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry) {
            return this.launchCoroutine((CoroutineScope) entry, (Continuation) primaryEntry);
        }
    }

    public static final class FarmPopupPositioner extends PopupPositionProviderAdapter {
        public static final FarmRouteEditorView.FarmPopupPositioner INSTANCE = new FarmRouteEditorView.FarmPopupPositioner();

        @Override
        public long calculatePosition_llwVHH4(IntRect intRect, long colorValue, LayoutDirection layoutDirection, long primaryColorValue) {
            int changed = ComposeTextUnitReflectBridge.IntOffset_getX_impl(ComposeTextUnitReflectBridge.IntRect_getCenter_nOcc_ac(intRect));
            changed -= (int) (primaryColorValue >> 32) / 2;
            int index = (int) (colorValue >> 32);
            int count = RangesKt.coerceIn(changed, 0, RangesKt.coerceAtLeast(index - (int) (primaryColorValue >> 32), 0));
            int primaryCount = intRect.getBottom() + 4;
            return ComposeUnits.intOffset((long) count << 32 | (long) primaryCount & 0xFFFFFFFFL);
        }
    }
}
