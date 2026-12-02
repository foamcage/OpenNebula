package zip.nebula.client.feature.mining.hotm;

import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.unit.Density;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.feature.mining.hotm.ui.HotmBuildTabComponentsUi;
import zip.nebula.client.feature.mining.hotm.ui.HotmBuildTabLayoutUi;
import zip.nebula.client.feature.mining.hotm.ui.HotmPlanLibraryUi;
import zip.nebula.client.feature.mining.hotm.ui.HotmTreeCanvasUi;
import zip.nebula.client.feature.mining.hotm.ui.HotmTreeViewportUi;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;

/** Extracted helper routines for {@link HotmTreePlannerView}. */
public final class HotmTreePlannerViewComponents {
    private HotmTreePlannerViewComponents() {
    }

    @Composable
    public static Unit composeContent(
        Set set,
        long longVal,
        long longVal2,
        HotmPerkId hotmPerkId,
        Function1 callback,
        BoxWithConstraintsScope boxWithConstraintsScope,
        Composer composer,
        int idx
    ) {
        return HotmTreeCanvasUi.composeTreeGrid(set, longVal, longVal2, hotmPerkId, callback, boxWithConstraintsScope, composer, idx);
    }

    @Composable
    public static void renderSection(
        HotmPerkId hotmPerkId,
        boolean flag,
        boolean flag2,
        Modifier modifier,
        Function0 action,
        Composer composer,
        int idx
    ) {
        HotmTreeCanvasUi.renderPerkNode(hotmPerkId, flag, flag2, modifier, action, composer, idx);
    }

    @Composable
    public static void renderSection(
        HotmSummaryCategory hotmSummaryCategory,
        int idx,
        boolean flag,
        Function0 action,
        Composer composer,
        int changed
    ) {
        HotmBuildTabComponentsUi.renderSummaryCategoryItem(hotmSummaryCategory, idx, flag, action, composer, changed);
    }

    @Composable
    public static void renderSection(
        String str,
        String str2,
        String str3,
        Function0 action,
        Function2 block,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        HotmBuildTabComponentsUi.renderOptionRow(str, str2, str3, action, block, composer, idx, defaultFlags);
    }

    @Composable
    public static void renderSection(
        HotmPlannerConfig hotmPlannerConfig,
        Function1 callback,
        Function1 callback2,
        Function1 callback3,
        Function1 callback4,
        Function0 action,
        Modifier modifier,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        HotmPlanLibraryUi.renderPlanLibraryList(hotmPlannerConfig, callback, callback2, callback3, callback4, action, modifier, composer, idx, defaultFlags);
    }

    @Composable
    public static Unit composeContentPrimary(
        HotmPlannerConfig hotmPlannerConfig,
        Function0 action,
        Function1 callback,
        Function1 callback2,
        Composer composer,
        int idx
    ) {
        return HotmPlanLibraryUi.composeCustomPlanCards(hotmPlannerConfig, action, callback, callback2, composer, idx);
    }

    @Composable
    public static void renderSection(Function0 action, Composer composer, int idx) {
        HotmPlanLibraryUi.renderCreatePlanCard(action, composer, idx);
    }

    @Composable
    public static Unit composeContent(
        HotmPerkId hotmPerkId,
        HotmPlan hotmPlan,
        float floatVal,
        Function1 callback,
        Function1 callback2,
        boolean flag,
        String str,
        Function0 action,
        Function1 callback3,
        Function1 callback4,
        Function2 block,
        BoxWithConstraintsScope boxWithConstraintsScope,
        Composer composer,
        int idx
    ) {
        return HotmBuildTabLayoutUi.composeResponsiveBuildBody(
            hotmPerkId,
            hotmPlan,
            floatVal,
            callback,
            callback2,
            flag,
            str,
            action,
            callback3,
            callback4,
            block,
            boxWithConstraintsScope,
            composer,
            idx
        );
    }

    @Composable
    public static Unit composeContent(
        HotmPerkId hotmPerkId,
        float floatVal,
        Function1 callback,
        Function0 action,
        int idx,
        HotmPlan hotmPlan,
        Function1 callback2,
        boolean flag,
        String str,
        Function1 callback3,
        Function1 callback4,
        Function2 block,
        BoxWithConstraintsScope boxWithConstraintsScope,
        Composer composer,
        int changed
    ) {
        return HotmBuildTabLayoutUi.composeBuildTabLayout(
            hotmPerkId,
            floatVal,
            callback,
            action,
            idx,
            hotmPlan,
            callback2,
            flag,
            str,
            callback3,
            callback4,
            block,
            boxWithConstraintsScope,
            composer,
            changed
        );
    }

    @Composable
    public static Unit composeContent(
        boolean flag,
        HotmPerkId hotmPerkId,
        boolean flag2,
        Function1 callback,
        boolean flag3,
        boolean flag4,
        boolean flag5,
        int idx,
        boolean flag6,
        List list,
        Integer intVal,
        String str,
        Function1 callback2,
        ColumnScope columnScope,
        Composer composer,
        int changed
    ) {
        return HotmBuildTabComponentsUi.composePerkConfigOptions(
            flag,
            hotmPerkId,
            flag2,
            callback,
            flag3,
            flag4,
            flag5,
            idx,
            flag6,
            list,
            intVal,
            str,
            callback2,
            columnScope,
            composer,
            changed
        );
    }

    @Composable
    public static Unit composeContent(
        Density density,
        Function1 callback,
        State state,
        State state2,
        MutableFloatState floatState,
        MutableFloatState floatState2,
        HotmPlan hotmPlan,
        HotmPerkId hotmPerkId,
        Function1 callback2,
        BoxWithConstraintsScope boxWithConstraintsScope,
        Composer composer,
        int idx
    ) {
        return HotmTreeViewportUi.composeZoomableViewport(
            density,
            callback,
            state,
            state2,
            floatState,
            floatState2,
            hotmPlan,
            hotmPerkId,
            callback2,
            boxWithConstraintsScope,
            composer,
            idx
        );
    }

    @Composable
    public static void renderSectionAlt(String str, String str2, long longVal, Composer composer, int idx, int defaultFlags) {
        HotmBuildTabComponentsUi.renderInfoBanner(str, str2, longVal, composer, idx, defaultFlags);
    }

    @Composable
    public static Unit composeContentPrimary(
        HotmPlannerConfig hotmPlannerConfig,
        Function1 callback,
        Function1 callback2,
        Composer composer,
        int idx
    ) {
        return HotmPlanLibraryUi.composePresetCards(hotmPlannerConfig, callback, callback2, composer, idx);
    }

    @Composable
    public static void renderSection(float floatVal, Function0 action, Composer composer, int idx) {
        HotmTreeViewportUi.renderZoomPercentButton(floatVal, action, composer, idx);
    }

    @Composable
    public static void renderSection(
        HotmPlan hotmPlan,
        HotmPerkId hotmPerkId,
        boolean flag,
        String str,
        float floatVal,
        Function1 callback,
        Function1 callback2,
        Function0 action,
        Function1 callback3,
        Function1 callback4,
        Function2 block,
        Modifier modifier,
        Composer composer,
        int idx,
        int changed,
        int defaultFlags
    ) {
        HotmBuildTabLayoutUi.renderBuildTabRoot(
            hotmPlan,
            hotmPerkId,
            flag,
            str,
            floatVal,
            callback,
            callback2,
            action,
            callback3,
            callback4,
            block,
            modifier,
            composer,
            idx,
            changed,
            defaultFlags
        );
    }

    @Composable
    public static void renderSectionAlt(
        HotmPlan hotmPlan,
        HotmPerkId hotmPerkId,
        Modifier modifier,
        Function1 callback,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        HotmTreeCanvasUi.renderTreeGraphBox(hotmPlan, hotmPerkId, modifier, callback, composer, idx, defaultFlags);
    }

    @Composable
    public static void renderSection(
        HotmPlan hotmPlan,
        HotmPerkId hotmPerkId,
        float floatVal,
        Function1 callback,
        Modifier modifier,
        Function1 callback2,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        HotmTreeViewportUi.renderAnimatedTreeContainer(hotmPlan, hotmPerkId, floatVal, callback, modifier, callback2, composer, idx, defaultFlags);
    }

    @Composable
    public static void renderSectionSecondary(
        float floatVal,
        Function0 action,
        Function0 action2,
        Function0 action3,
        Composer composer,
        int idx
    ) {
        HotmTreeViewportUi.renderZoomControlsBar(floatVal, action, action2, action3, composer, idx);
    }

    @Composable
    public static Unit composeContentExtra(
        List list,
        HotmPlanSettingState hotmPlanSettingState,
        State state,
        MutableState state2,
        ColumnScope columnScope,
        Composer composer,
        int idx
    ) {
        return HotmPlanLibraryUi.composePlanDropdownItems(list, hotmPlanSettingState, state, state2, columnScope, composer, idx);
    }

    @Composable
    public static void renderSectionAlt(String str, String str2, Function2 block, Composer composer, int idx) {
        HotmPlanLibraryUi.renderTitledSectionGroup(str, str2, block, composer, idx);
    }

    public static Unit onUiStateAlt(
        MutableState state,
        HotmPlan hotmPlan,
        MutableState state2,
        MutableState state3,
        MutableState state4,
        Integer intVal,
        boolean flag
    ) {
        return HotmBuildTabComponentsUi.applyAddPerkToPlan(state, hotmPlan, state2, state3, state4, intVal, flag);
    }

    public static boolean bridgeIsHovered(State state) {
        return HotmTreePlannerView.matchesSnakeMessage(state);
    }

    public static long bridgeUnboxColor(State state) {
        return HotmTreePlannerView.computeTimestamp(state);
    }

    public static float bridgeReadAnimatedFloat(State state) {
        return HotmTreePlannerView.resolveRatioForSnakeMessagePrimary(state);
    }

    public static float bridgeReadFloat(MutableFloatState state) {
        return HotmTreePlannerView.resolveRatioForProgressState(state);
    }

    public static Modifier bridgeTransformWheelZoom(Modifier modifier, Function1 callback) {
        return HotmTreePlannerView.transformModifier(modifier, callback);
    }

    @Composable
    public static Modifier bridgeTransformClickableRow(
        Modifier modifier,
        boolean enabled,
        Function0 action,
        Composer composer,
        int changed,
        int defaultFlags
    ) {
        return HotmTreePlannerView.transformModifier(modifier, enabled, action, composer, changed, defaultFlags);
    }

    public static String bridgeResolvePlanLabel(HotmPlan plan) {
        return HotmTreePlannerView.resolveLabelForHotmPlan(plan);
    }

    @Composable
    public static void bridgeRenderVerticalDivider(Composer composer, int changed) {
        HotmTreePlannerView.renderSection(composer, changed);
    }

    @Composable
    public static void bridgeRenderPlanSummary(HotmPlan plan, Composer composer, int changed) {
        HotmTreePlannerView.renderSectionAlt(plan, composer, changed);
    }

    public static void bridgeApplyPerkAction(
        HotmPlan plan,
        MutableState draftState,
        MutableState levelInputState,
        HotmPerkId perkId,
        Integer targetLevel,
        boolean includeUnlock
    ) {
        HotmTreePlannerView.processHotmPlan(plan, draftState, levelInputState, perkId, targetLevel, includeUnlock);
    }

    public static void bridgeSetSelectedPerk(MutableState state, HotmPerkId perkId) {
        HotmTreePlannerView.processUiStateEntry(state, perkId);
    }

    public static void bridgeSetSummaryCategory(MutableState state, HotmSummaryCategory category) {
        HotmTreePlannerView.processUiStateHelper(state, category);
    }

    public static HotmPerkId bridgeReadSelectedPerk(MutableState state) {
        return HotmTreePlannerView.resolveHotmPerkIdForUiState(state);
    }

    public static HotmPlannerConfig bridgeReadObservedConfig(State state) {
        return HotmTreePlannerView.computeHotmPlannerConfigAlt(state);
    }

    public static HotmPlannerConfig bridgeReadDraftConfig(MutableState state) {
        return HotmTreePlannerView.computeHotmPlannerConfigPrimary(state);
    }

    public static HotmPlannerTab bridgeReadTab(MutableState state) {
        return HotmTreePlannerView.computeHotmPlannerTab(state);
    }

    public static HotmSummaryCategory bridgeReadCategory(MutableState state) {
        return HotmTreePlannerView.computeHotmSummaryCategory(state);
    }

    public static HotmTransferMode bridgeReadTransferMode(MutableState state) {
        return HotmTreePlannerView.computeHotmTransferMode(state);
    }

    public static List bridgeReadImportedPlans(MutableState state) {
        return HotmTreePlannerView.resolveItemsForUiState(state);
    }

    public static boolean bridgeReadBoolean(MutableState state) {
        return HotmTreePlannerView.matchesUiState(state);
    }

    public static String bridgeReadString(MutableState state) {
        return HotmTreePlannerView.resolveLabelForUiState(state);
    }
}
