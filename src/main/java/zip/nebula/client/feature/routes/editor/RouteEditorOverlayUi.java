package zip.nebula.client.feature.routes.editor;

import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.LayoutDirection;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function5;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.routes.editor.ui.RouteEditorControlsUi;
import zip.nebula.client.feature.routes.editor.ui.RouteEditorHeaderUi;
import zip.nebula.client.feature.routes.editor.ui.RouteEditorInspectorUi;
import zip.nebula.client.feature.routes.editor.ui.RouteEditorTextFieldUi;
import zip.nebula.client.feature.routes.editor.ui.RouteEditorWaypointListUi;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.ui.compose.adapter.PopupPositionProviderAdapter;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.hud.layout.HudLayout;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class RouteEditorOverlayUi {
    public static final float FACTOR = ComposeUnits.dp(300.0F);
    public static final float PRIMARY_FACTOR = ComposeUnits.dp(220.0F);
    public static final long TIMESTAMP = ColorKt.Color(4293240139L);
    public static final long PRIMARY_TIMESTAMP = ColorKt.Color(4294923605L);
    public static final long SECONDARY_TIMESTAMP = ColorKt.Color(4283215696L);
    public static final long ALTERNATE_TIMESTAMP = ColorKt.Color(4293870660L);
    public static final float SECONDARY_FACTOR = ComposeUnits.dp(22.0F);
    public static final float ALTERNATE_FACTOR = ComposeUnits.dp(24.0F);
    public static final float FALLBACK_FACTOR = ComposeUnits.dp(26.0F);
    public static final float EXTENDED_FACTOR = ComposeUnits.dp(64.0F);
    public static final RouteDraft builderSession = new RouteDraft(
        "mining/Upper Mines",
        RouteBuilderCommand.PrimaryMode.Mining,
        CollectionsKt.listOf(
            new EtherwarpWaypoint(new BlockPos(12, 120, -40)),
            new EtherwarpWaypoint(new BlockPos(30, 124, -52)),
            new WalkWaypoint(new BlockPos(34, 124, -55))
        ),
        "forge",
        MapsKt.mapOf(TuplesKt.to(1, CollectionsKt.listOf(new BlockPos(31, 126, -54))))
    );
    public static final List<Pair<List<String>, String>> items = CollectionsKt.listOf(
        TuplesKt.to(CollectionsKt.listOf("LMB"), "Add or select"),
        TuplesKt.to(CollectionsKt.listOf("RMB"), "Remove"),
        TuplesKt.to(CollectionsKt.listOf("Shift", "LMB"), "Add on top"),
        TuplesKt.to(CollectionsKt.listOf("MMB"), "Next tool"),
        TuplesKt.to(CollectionsKt.listOf("Esc"), "Close editor")
    );
    public static final List<Pair<List<String>, String>> primaryItems = CollectionsKt.listOf(
        TuplesKt.to(CollectionsKt.listOf("Del"), "Remove selected"),
        TuplesKt.to(CollectionsKt.listOf("[", "]"), "Select"),
        TuplesKt.to(CollectionsKt.listOf("Ctrl", "Z"), "Undo"),
        TuplesKt.to(CollectionsKt.listOf("Ctrl", "Y"), "Redo"),
        TuplesKt.to(CollectionsKt.listOf("Ctrl", "S"), "Save")
    );
    public static final List<Pair<List<String>, String>> secondaryItems = CollectionsKt.listOf(
        TuplesKt.to(CollectionsKt.listOf("Scroll"), "Change tool"),
        TuplesKt.to(CollectionsKt.listOf("Esc"), "Close panel")
    );

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(Composer composer, int idx) {
        RouteEditorOverlayUiComponents.renderSection(composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(RouteDraft routeDraft, Map map, boolean flag, Composer composer, int idx) {
        RouteEditorOverlayUiComponents.renderSection(routeDraft, map, flag, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(RouteDraft routeDraft, boolean flag, Composer composer, int idx) {
        RouteEditorOverlayUiSections.renderSection(routeDraft, flag, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionAlt(String str, Modifier modifier, Composer composer, int idx) {
        RouteEditorOverlayUiSections.renderSectionAlt(str, modifier, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(RouteDraft routeDraft, Composer composer, int idx) {
        RouteEditorOverlayUiComponents.renderSection(routeDraft, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionExtra(RouteDraft routeDraft, RouteEditorFeature.Mode mode, Composer composer, int idx) {
        RouteEditorHeaderUi.renderModeToolbar(routeDraft, mode, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionAlt(RouteDraft routeDraft, int idx, Map map, Composer composer, int changed) {
        RouteEditorOverlayUiSections.renderSectionAlt(routeDraft, idx, map, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionPrimary(RouteDraft routeDraft, int idx, Map map, Composer composer, int changed) {
        RouteEditorOverlayUiSections.renderSectionPrimary(routeDraft, idx, map, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionExtra(RouteDraft routeDraft, boolean flag, int idx, Composer composer, int changed) {
        RouteEditorOverlayUiComponents.renderSectionExtra(routeDraft, flag, idx, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionPrimary(Composer composer, int idx) {
        RouteEditorWaypointListUi.renderShortcutsHelpSection(composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionSecondary(String str, List list, Composer composer, int idx) {
        RouteEditorWaypointListUi.renderShortcutCategory(str, list, composer, idx);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static void renderSectionSecondary(List list, int idx, Function5 fn5, Composer composer, int changed) {
        RouteEditorOverlayUiComponents.renderSectionSecondary(list, idx, fn5, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(int idx, RouteWaypoint wp, Boolean jump, Function3 content, Composer composer, int changed) {
        RouteEditorOverlayUiComponents.renderSection(idx, wp, jump, content, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionAlt(String str, Boolean boolVal, Modifier mod, Function1 cb, Composer composer, int idx) {
        RouteEditorOverlayUiComponents.renderSectionAlt(str, boolVal, mod, cb, composer, idx);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static void renderSectionEntry(String str, Function3 content, Composer composer, int idx) {
        RouteEditorOverlayUiComponents.renderSectionEntry(str, content, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(String str, double val, String unit, double step, double shift, double min, Function1 cb, Composer composer, int idx) {
        RouteEditorOverlayUiComponents.renderSection(str, val, unit, step, shift, min, cb, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(String str, long val, long step, long shift, Function1 cb, Composer composer, int idx) {
        RouteEditorOverlayUiComponents.renderSection(str, val, step, shift, cb, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(String val, Modifier mod, String ph, boolean err, String suffix, TextStyle style, FocusRequester focus, Function1 scroll, Function0 blur, Function1 commit, Composer composer, int idx, int defaults) {
        RouteEditorOverlayUiSections.renderSection(val, mod, ph, err, suffix, style, focus, scroll, blur, commit, composer, idx, defaults);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(String str, long fontSize, long color, TextStyle style, Modifier mod, Composer composer, int idx, int defaults) {
        RouteEditorOverlayUiComponents.renderSection(str, fontSize, color, style, mod, composer, idx, defaults);
    }

    @Composable
    public static float rememberUiValue(long fontSize, Composer composer, int idx) {
        return RouteEditorControlsUi.rememberFontOffsetDp(fontSize, composer);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionItem(long color, float sizeDp, Composer composer, int idx) {
        RouteEditorControlsUi.renderColorDot(color, sizeDp, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionAlt(String str, boolean active, long fontSize, long color, Function0 action, Composer composer, int idx) {
        RouteEditorOverlayUiComponents.renderSectionAlt(str, active, fontSize, color, action, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionAlt(String str, Composer composer, int idx) {
        RouteEditorOverlayUiComponents.renderSectionAlt(str, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(String icon, String tip, Modifier mod, boolean active, boolean danger, boolean hi, Function0 action, Composer composer, int idx, int defaults) {
        RouteEditorOverlayUiComponents.renderSection(icon, tip, mod, active, danger, hi, action, composer, idx, defaults);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionAlt(String str, boolean sel, long color, Modifier mod, Function0 action, Composer composer, int idx, int defaults) {
        RouteEditorOverlayUiSections.renderSectionAlt(str, sel, color, mod, action, composer, idx, defaults);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionAlt(String str, Modifier mod, String icon, boolean pri, boolean danger, boolean en, Function0 action, Composer composer, int idx, int defaults) {
        RouteEditorOverlayUiSections.renderSectionAlt(str, mod, icon, pri, danger, en, action, composer, idx, defaults);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static void renderSectionEntry(boolean sel, Function0 action, Function3 content, Composer composer, int idx) {
        RouteEditorOverlayUiComponents.renderSectionEntry(sel, action, content, composer, idx);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static void renderSectionExtra(String tip, Modifier mod, Function2 block, Composer composer, int idx, int defaults) {
        RouteEditorOverlayUiComponents.renderSectionExtra(tip, mod, block, composer, idx, defaults);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionPrimary(String str, Composer composer, int idx) {
        renderSectionAlt(str, composer, idx);
    }

    @Composable
    public static void renderSectionPrimaryAlt(boolean sel, Function0 action, Function3 content, Composer composer, int idx) {
        renderSectionEntry(sel, action, content, composer, idx);
    }
    public static String resolveText(BlockPos pos) {
        return RouteEditorWaypointListUi.formatBlockPos(pos);
    }
    public static String formatWarpTo(Map map) {
        return RouteEditorWaypointListUi.formatUnreachableWarning(map);
    }
    public static String resolveDefault(Boolean boolVal) {
        return RouteEditorControlsUi.formatTriStateBoolean(boolVal);
    }
    public static boolean isStateHolder(State state) {
        return (Boolean) state.getValue();
    }
    public static boolean isStateHolderAlternate(State state) {
        return (Boolean) state.getValue();
    }
    public static boolean isStateHolderFallback(State state) {
        return (Boolean) state.getValue();
    }
    public static long resolveTimestamp(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static Unit renderContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContent(boolean compact, RouteDraft draft, Map map, boolean dirty, RouteEditorFeature.Mode mode, int idx, BoxScope scope, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContent(compact, draft, map, dirty, mode, idx, scope, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentPrimary(boolean compact, RouteDraft draft, Map map, boolean dirty, RouteEditorFeature.Mode mode, int idx, BoxScope scope, Composer composer, int changed) {
        return RouteEditorHeaderUi.renderPanelFrameContent(compact, draft, map, dirty, mode, idx, scope, composer, changed);
    }

    public static Unit renderContentPrimary(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit renderContent(RouteDraft draft, Map map, boolean flag, int idx, Composer composer, int changed) {
        renderSection(draft, map, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }
    public static Unit resolveTarget(RouteBuilderCommand.PrimaryMode primaryMode, MutableState state) {
        return RouteEditorHeaderUi.selectRouteType(primaryMode, state);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContent(RouteDraft draft, MutableState state, RowScope scope, RouteBuilderCommand.PrimaryMode mode, Modifier mod, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderContent(draft, state, scope, mode, mod, composer, idx);
    }
    public static boolean isText(String str) {
        return RouteEditorHeaderUi.commitWarpCommand(str);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentExtra(RouteDraft draft, boolean flag, RowScope scope, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderContentExtra(draft, flag, scope, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContent(RouteDraft draft, RowScope scope, Composer composer, int idx) {
        return RouteEditorOverlayUiSections.renderContent(draft, scope, composer, idx);
    }

    public static Unit renderContentAlt(RouteDraft draft, int idx, Composer composer, int changed) {
        renderSection(draft, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }
    public static Unit resolveMode(RouteEditorFeature.Mode mode) {
        return RouteEditorHeaderUi.selectEditorMode(mode);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentAlt(RouteEditorFeature.Mode selected, RowScope scope, RouteEditorFeature.Mode item, Modifier mod, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderContentAlt(selected, scope, item, mod, composer, idx);
    }
    public static Unit resolveCount(int idx, RouteWaypoint wp, RouteBuilderCommand.Mode mode, MutableState state) {
        return RouteEditorInspectorUi.changeWaypointMode(idx, wp, mode, state);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContent(RouteWaypoint wp, int idx, MutableState state, RowScope scope, RouteBuilderCommand.Mode mode, Modifier mod, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContent(wp, idx, state, scope, mode, mod, composer, changed);
    }
    public static boolean isCount(int idx, RouteWaypoint wp, String str) {
        return RouteEditorInspectorUi.commitItemPlaceId(idx, wp, str);
    }
    public static Unit resolveCount(int idx, RouteWaypoint wp) {
        return RouteEditorInspectorUi.useMainHandItemId(idx, wp);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentEntry(RouteWaypoint wp, int idx, RowScope scope, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContentEntry(wp, idx, scope, composer, changed);
    }

    public static Unit resolveCountAlternate(int idx) {
        RouteEditorFeature.INSTANCE.applyCountInternal(idx);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentItem(List list, int idx, RowScope scope, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContentItem(list, idx, scope, composer, changed);
    }

    public static Unit resolveCountFallback(int idx) {
        RouteEditorFeature.INSTANCE.processCountSecondary(idx, null);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentData(BlockPos pos, int idx, RowScope scope, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContentData(pos, idx, scope, composer, changed);
    }
    public static Unit resolveTargetAlternate() {
        return RouteEditorHeaderUi.togglePreviewFromStart();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderStop(boolean flag, RouteDraft draft, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderStop(flag, draft, composer, idx);
    }
    public static Unit resolveCountExtended(int idx) {
        return RouteEditorHeaderUi.startPreviewFromIndex(idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentState(boolean flag, RouteDraft draft, int idx, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContentState(flag, draft, idx, composer, changed);
    }

    public static Unit renderContentEntry(RouteDraft draft, boolean flag, int idx, int index, Composer composer, int changed) {
        renderSectionExtra(draft, flag, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static Unit renderContentItem(List list, int idx, Function5 fn5, int index, Composer composer, int changed) {
        renderSectionSecondary(list, idx, fn5, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }
    public static Unit resolveCount(int idx, Function3 content, RouteWaypoint wp, Boolean jump, Boolean sneak) {
        return RouteEditorInspectorUi.updateSneakFlag(idx, content, wp, jump, sneak);
    }
    public static Unit resolveCountPrimary(int idx, Function3 content, RouteWaypoint wp, Boolean jump, Boolean move) {
        return RouteEditorInspectorUi.updateMovementFlag(idx, content, wp, jump, move);
    }
    public static Unit resolveCountAlt(int idx, Function3 content, RouteWaypoint wp, Boolean jump) {
        return RouteEditorInspectorUi.updateJumpFlag(idx, content, wp, jump);
    }

    public static Unit renderContentAlt(int idx, RouteWaypoint wp, Boolean jump, Function3 fn3, int index, Composer composer, int changed) {
        renderSection(idx, wp, jump, fn3, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentData(Boolean val, String label, Function1 cb, Boolean next, Composer composer, int idx) {
        return RouteEditorControlsUi.renderTriStateOptionContent(val, label, cb, next, composer, idx);
    }

    public static Unit renderContentExtra(String str, Boolean val, Modifier mod, Function1 cb, int idx, Composer composer, int changed) {
        renderSectionAlt(str, val, mod, cb, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit renderContentImpl(String str, Function3 content, int idx, Composer composer, int changed) {
        renderSectionEntry(str, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }
    public static Unit resolveDistance(double val, double step, double shift, Function1 cb, double min, boolean inc) {
        return RouteEditorTextFieldUi.stepDoubleValue(val, step, shift, cb, min, inc);
    }
    public static boolean hasTransformCallback(Function1 cb, double min, String str) {
        return RouteEditorTextFieldUi.parseAndApplyDouble(cb, min, str);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentAlt(double val, String unit, Function1 cb, double min, double step, double shift, RowScope scope, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderContentAlt(val, unit, cb, min, step, shift, scope, composer, idx);
    }

    public static Unit renderContent(String str, double val, String unit, double step, double shift, double min, Function1 cb, int idx, Composer composer, int changed) {
        renderSection(str, val, unit, step, shift, min, cb, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }
    public static Unit resolveTimestamp(long val, long step, long shift, Function1 cb, boolean inc) {
        return RouteEditorTextFieldUi.stepDurationMillis(val, step, shift, cb, inc);
    }
    public static boolean hasTransformCallback(Function1 cb, String str) {
        return RouteEditorTextFieldUi.parseAndApplyDuration(cb, str);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentSecondary(long val, Function1 cb, long step, long shift, RowScope scope, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderContentSecondary(val, cb, step, shift, scope, composer, idx);
    }

    public static Unit renderContentAlt(String str, long val, long step, long shift, Function1 cb, int idx, Composer composer, int changed) {
        renderSection(str, val, step, shift, cb, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit renderContentExtra(String str, long fontSize, long color, TextStyle style, Modifier mod, int idx, int defaults, Composer composer, int changed) {
        renderSection(str, fontSize, color, style, mod, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaults);
        return Unit.INSTANCE;
    }

    public static Unit renderContentExtra(String str, boolean active, long fontSize, long color, Function0 action, int idx, Composer composer, int changed) {
        renderSectionAlt(str, active, fontSize, color, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit renderContentExtra(String str, int idx, Composer composer, int changed) {
        renderSectionAlt(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentSecondary(String icon, String tip, Function0 action, Modifier mod, boolean active, boolean danger, boolean hi, Composer composer, int idx) {
        return RouteEditorControlsUi.renderIconButtonContent(icon, tip, action, mod, active, danger, hi, composer, idx);
    }

    public static Unit renderContent(String icon, String tip, Modifier mod, boolean active, boolean danger, boolean hi, Function0 action, int idx, int defaults, Composer composer, int changed) {
        renderSection(icon, tip, mod, active, danger, hi, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaults);
        return Unit.INSTANCE;
    }

    public static Unit renderContentState(boolean sel, Function0 action, Function3 content, int idx, Composer composer, int changed) {
        renderSectionEntry(sel, action, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContentAlt(String str, Composer composer, int idx) {
        return RouteEditorControlsUi.renderTooltipBubbleContent(str, composer, idx);
    }

    public static Unit renderContentEntry(String tip, Modifier mod, Function2 block, int idx, int defaults, Composer composer, int changed) {
        renderSectionExtra(tip, mod, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaults);
        return Unit.INSTANCE;
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final FocusRequester focusRequester;

        public AsyncTask(FocusRequester focusRequester, Continuation continuation) {
            super(2, continuation);
            this.focusRequester = focusRequester;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(this.focusRequester, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class SaveRef extends FunctionReferenceImpl implements Function0 {
        public SaveRef(Object receiver) {
            super(0, receiver, RouteEditorFeature.class, "save", "save()V", 0);
        }

        public final void processTarget() {
            ((RouteEditorFeature) this.receiver).processTargetAlternate();
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class RenameRef extends FunctionReferenceImpl implements Function1 {
        public RenameRef(Object receiver) {
            super(1, receiver, RouteEditorFeature.class, "rename", "rename(Ljava/lang/String;)Z", 0);
        }

        public final Boolean resolveActive(String str) {
            return ((RouteEditorFeature) this.receiver).isText(str);
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive((String) obj);
        }
    }

    public static final class UndoRef extends FunctionReferenceImpl implements Function0 {
        public UndoRef(Object receiver) {
            super(0, receiver, RouteEditorFeature.class, "undo", "undo()V", 0);
        }

        public final void processTarget() {
            ((RouteEditorFeature) this.receiver).processUndo();
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final HudLayout clientClass;

        public PrimaryAsyncTask(HudLayout clientClass, Continuation continuation) {
            super(2, continuation);
            this.clientClass = clientClass;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    RouteEditorControlsUi.applyInitialHudAnchor(this.clientClass);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new PrimaryAsyncTask(this.clientClass, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final FocusManager focusManager;

        public SecondaryAsyncTask(FocusManager focusManager, Continuation continuation) {
            super(2, continuation);
            this.focusManager = focusManager;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ComposeUiReflectBridge.FocusManager_clearFocus$default(this.focusManager, false, 1, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new SecondaryAsyncTask(this.focusManager, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ActionEntry implements Function1 {
        public final Function1 transformCallback;
        public final String text;
        public final MutableState uiState;
        public final MutableState primaryUiState;

        public ActionEntry(Function1 transformCallback, String text, MutableState uiState, MutableState primaryUiState) {
            this.transformCallback = transformCallback;
            this.text = text;
            this.uiState = uiState;
            this.primaryUiState = primaryUiState;
        }

        public final Boolean resolveActive(Object unboxedKeyEvent) {
            return RouteEditorTextFieldUi.handleEnterKeyEvent(
                unboxedKeyEvent, this.transformCallback, this.text, this.uiState, this.primaryUiState
            );
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent) obj));
        }
    }

    public static final class AlternateAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final LazyListState lazyListState;
        public final int count;

        public AlternateAsyncTask(LazyListState lazyListState, int count, Continuation continuation) {
            super(2, continuation);
            this.lazyListState = lazyListState;
            this.count = count;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    int targetIndex = RangesKt.coerceAtLeast(this.count, 0);
                    this.label = 1;
                    if (ComposeUiReflectBridge.LazyListState_animateScrollToItem$default(
                        this.lazyListState, targetIndex, 0, this, 2, null
                    ) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AlternateAsyncTask(this.lazyListState, this.count, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AlternateAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ToolbarTooltipPositioner extends PopupPositionProviderAdapter {
        public static final ToolbarTooltipPositioner INSTANCE = new ToolbarTooltipPositioner();

        public long calculatePosition_llwVHH4(IntRect anchorBounds, long windowSize, LayoutDirection dir, long popupSize) {
            return RouteEditorControlsUi.calculateTooltipPosition(anchorBounds, windowSize, popupSize);
        }
    }
}
