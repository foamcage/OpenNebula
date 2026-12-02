package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.DelayKt;
import net.minecraft.core.BlockPos;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.RouteSharingCodec;
import zip.nebula.client.feature.routes.editor.RouteSharingScreen;
import zip.nebula.client.feature.routes.engine.ForagingRoute;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.routes.waypoint.AotvWaypoint;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.screen.routes.RoutesCardItemUi;
import zip.nebula.client.ui.screen.routes.RoutesDetailPanelUi;
import zip.nebula.client.ui.screen.routes.RoutesWaypointBadgesUi;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class RoutesBrowserScreen {
    public static final float FACTOR = ComposeUnits.dp(480.0F);
    public static final long TIMESTAMP = ColorKt.Color(4283215696L);
    public static final long PRIMARY_TIMESTAMP = ColorKt.Color(4283215696L);
    public static final long SECONDARY_TIMESTAMP = ColorKt.Color(4293870660L);

    private RoutesBrowserScreen() {
    }

    public static final void renderSection(Composer composer, int changed) {
        RoutesBrowserScreenSections.renderSection(composer, changed);
    }

    public static final Unit renderContentAlt(int changed, Composer composer, int primaryChanged) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    static final RoutesScreenState rememberUiValue(Composer composer, int changed) {
        RoutesScreenState state = (RoutesScreenState) ComposeStateUtils.remember(composer, RoutesScreenState::new);
        Object refreshTask = ComposeStateUtils.remember(composer, () -> new AsyncTask(state, null));
        EffectsKt.LaunchedEffect(Unit.INSTANCE, (Function2) refreshTask, composer, 6);
        return state;
    }

    public static String resolveRouteTypeLabel(NamedSettingOption option) {
        return resolveMulti(option);
    }

    public static long resolveRouteAccentColor(NamedSettingOption option) {
        return resolveTimestampEntry(option);
    }

    public static long resolveModeColor(RouteBuilderCommand.PrimaryMode mode) {
        return resolveTimestampAlt(mode);
    }

    public static void bridgeRenderModeChip(
            String label,
            long colorValue,
            boolean selected,
            Function0 onClick,
            Composer composer,
            int changed
    ) {
        RoutesBrowserScreenComponents.renderSection(label, colorValue, selected, onClick, composer, changed);
    }

    public static void bridgeRenderSecondaryBadge(
            String label,
            long colorValue,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        RoutesBrowserScreenComponents.renderSectionSecondary(label, colorValue, composer, changed, defaultFlags);
    }

    public static void bridgeRenderDetailHeader(
            String title,
            String typeLabel,
            long accentColor,
            Function0 onClose,
            Composer composer,
            int changed
    ) {
        RoutesBrowserScreenComponents.renderSectionAlt(title, typeLabel, accentColor, onClose, composer, changed);
    }

    public static void bridgeRenderWaypointsList(
            List waypoints,
            boolean isRunning,
            int activeNodeIndex,
            Composer composer,
            int changed
    ) {
        RoutesBrowserScreenComponents.renderSectionState(waypoints, isRunning, activeNodeIndex, composer, changed);
    }

    public static void bridgeRenderKeyValueRow(String key, Function2 valueSlot, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSectionSecondary(key, valueSlot, composer, changed);
    }

    public static void bridgeRenderStatusPill(String label, long colorValue, boolean animated, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSection(label, colorValue, animated, composer, changed);
    }

    public static void bridgeRenderIconLabel(String icon, String label, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSectionExtra(icon, label, composer, changed);
    }

    public static void bridgeRenderWaypointItem(int index, RouteWaypoint waypoint, boolean isActive, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSectionRef(index, waypoint, isActive, composer, changed);
    }

    static final String resolveMulti(NamedSettingOption option) {
        return switch ((Object) option) {
            case MultiRoute _ -> "Multi";
            case ForagingRoute _ -> "Foraging";
            case MiningRoute _ -> "Mining";
            case WarpRoute _ -> "Warp";
            case IslandRoute _ -> "Island";
            case SimpleRoute _ -> "Simple";
            case null, default -> throw new NoWhenBranchMatchedException();
        };
    }

    static final long resolveTimestampAlt(RouteBuilderCommand.PrimaryMode primaryMode) {
        return switch (primaryMode) {
            case Simple -> ColorKt.Color(4283215696L);
            case Warp -> ColorKt.Color(4290479868L);
            case Island -> ColorKt.Color(4294940672L);
            case Mining -> ColorKt.Color(4282557941L);
            case Foraging -> ColorKt.Color(4283678328L);
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    static final long resolveTimestampExtra(RouteWaypoint waypoint) {
        return switch ((Object) waypoint) {
            case WalkWaypoint _ -> ColorKt.Color(4278250240L);
            case AotvWaypoint _ -> ColorKt.Color(4282163455L);
            case EtherwarpWaypoint _ -> ColorKt.Color(4289994495L);
            case WaitTimeWaypoint _ -> ColorKt.Color(4280221670L);
            case WaitForPositionWaypoint _ -> ColorKt.Color(4294940160L);
            case ItemPlaceWaypoint _ -> ColorKt.Color(4294922320L);
            case null, default -> throw new NoWhenBranchMatchedException();
        };
    }

    static final long resolveTimestampEntry(NamedSettingOption option) {
        return switch ((Object) option) {
            case MultiRoute _ -> ColorKt.Color(4293673082L);
            case ForagingRoute _ -> ColorKt.Color(4283678328L);
            case MiningRoute _ -> ColorKt.Color(4282557941L);
            case WarpRoute _ -> ColorKt.Color(4290479868L);
            case IslandRoute _ -> ColorKt.Color(4294940672L);
            case SimpleRoute _ -> ColorKt.Color(4283215696L);
            case null, default -> throw new NoWhenBranchMatchedException();
        };
    }

    static final List resolveAll() {
        return CollectionsKt.listOf(new ChipItem[]{
                new ChipItem("all", "All"),
                new ChipItem("simple", "Simple"),
                new ChipItem("warp", "Warp"),
                new ChipItem("island", "Island"),
                new ChipItem("mining", "Mining"),
                new ChipItem("foraging", "Foraging"),
                new ChipItem("multi", "Multi")
        });
    }

    static final boolean hasIsland(NamedSettingOption option, String filter) {
        return RoutesBrowserScreenComponents.hasIsland(option, filter);
    }

    static final float getFactor(State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    static final float getFactorSecondary(State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    static final boolean isStateHolder(State state) {
        return Boolean.TRUE.equals(state.getValue());
    }

    static final boolean isStateHolderSecondary(State state) {
        return Boolean.TRUE.equals(state.getValue());
    }

    static final boolean isUiStateSecondary(MutableState state) {
        return Boolean.TRUE.equals(state.getValue());
    }

    static final String resolveTextSecondary(MutableState state) {
        return (String) state.getValue();
    }

    static final long resolveTimestampPrimary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long resolveTimestampSecondary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long resolveTimestampFallback(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long resolveTimestampExtended(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long resolveTimestampInternal(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final int resolveCount(int width) {
        return width;
    }

    public static final int resolveCountPrimary(int width) {
        return width;
    }

    public static final Object resolveTargetAlt(NamedSettingOption option) {
        return option.getDisplayName();
    }

    public static final Unit resolveUiState(MutableState state) {
        state.setValue(true);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStatePrimary(MutableState state) {
        state.setValue(true);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateExtended(MutableState state) {
        state.setValue(false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateAlt(MutableState state, String value) {
        state.setValue(value);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary(RoutesScreenState state) {
        state.setSelectedRoute(null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetSecondary(RoutesScreenState state) {
        state.reloadRoutesFromDisk();
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetAlternate(RoutesScreenState state) {
        state.reloadRoutesFromDisk();
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget() {
        String clipboard = MinecraftAccessor.getInstance().keyboardHandler.getClipboard();
        if (StringsKt.isBlank(clipboard)) {
            NebulaChatLogger.processTextSecondary("Routes", "Clipboard is empty. Copy a route string first.");
        } else {
            List decoded = RouteSharingCodec.decodeRouteShareString(clipboard);
            if (decoded != null) {
                RouteSharingScreen.INSTANCE.applyItems(decoded);
                NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, RouteSharingScreen.INSTANCE);
            }
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary() {
        RouteSharingScreen.INSTANCE.processTarget();
        NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, RouteSharingScreen.INSTANCE);
        return Unit.INSTANCE;
    }

    public static final Unit resolveItems(List items, RoutesScreenState state, LazyListScope scope) {
        Function1 keyFn = option -> resolveTargetAlt((NamedSettingOption) option);
        scope.items(
                items.size(),
                new ActionEntry(keyFn, items),
                new PrimaryActionEntry(Holder.INSTANCE, items),
                (Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new AndroidxCompose(items, state))
        );
        return Unit.INSTANCE;
    }

    static final void renderSection(Function0 onReload, Function0 onCreate, Composer composer, int changed) {
        RoutesCardItemUi.renderEmptyBrowserState(onReload, onCreate, composer, changed);
    }

    public static final Unit renderContentPrimary(
            Function0 onCreate,
            Function0 onReload,
            RowScope rowScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSection("Create Route", onCreate, null, "plus", ButtonStyleVariant.Primary, false, composer, 27654, 36);
            NebulaUiPrimitives.renderSection("Reload", onReload, null, "refresh-cw", null, false, composer, 3078, 52);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(
            Function0 onReload,
            Function0 onCreate,
            int changed,
            Composer composer,
            int primaryChanged
    ) {
        renderSection(onReload, onCreate, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentData(
            int count,
            String selectedFilter,
            Function1 onFilterSelect,
            RowScope rowScope,
            Composer composer,
            int changed
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            NebulaUiPrimitives.renderSectionAlt(count, "route", null, composer, 48, 4);
            CustomScrollbarContainer.renderSection(
                    resolveAll(),
                    selectedFilter,
                    onFilterSelect,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    composer,
                    0,
                    0
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderArrowUp(
            Function0 onExport,
            Function0 onImport,
            Function0 onReload,
            Function0 onCreate,
            RowScope rowScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSectionAlt("arrow-up", "Export routes", onExport, null, false, false, false, 0.0F, 0.0F, composer, 54, 504);
            NebulaUiPrimitives.renderSectionAlt("arrow-down", "Import routes", onImport, null, false, false, false, 0.0F, 0.0F, composer, 54, 504);
            NebulaUiPrimitives.renderSectionAlt("refresh-cw", "Reload routes", onReload, null, false, false, false, 0.0F, 0.0F, composer, 54, 504);
            NebulaUiPrimitives.renderSection("New Route", onCreate, null, "plus", ButtonStyleVariant.Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtraB(
            List waypoints,
            boolean isRunning,
            int activeNodeIndex,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        return RoutesCardItemUi.renderWaypointsLoop(waypoints, isRunning, activeNodeIndex, columnScope, composer, changed);
    }

    static final void renderSection(String label, long colorValue, boolean animated, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSection(label, colorValue, animated, composer, changed);
    }

    static final void renderSection(String label, long colorValue, boolean selected, Function0 onClick, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSection(label, colorValue, selected, onClick, composer, changed);
    }

    static final void renderSection(
            int count,
            String filter,
            Function1 onFilterSelect,
            Function0 onReload,
            Function0 onCreate,
            Function0 onExport,
            Function0 onImport,
            Composer composer,
            int changed
    ) {
        RoutesBrowserScreenComponents.renderSection(count, filter, onFilterSelect, onReload, onCreate, onExport, onImport, composer, changed);
    }

    public static final void renderSectionPrimary(
            NamedSettingOption option,
            boolean isSelected,
            boolean isPreviewed,
            boolean isRunning,
            Function0 onClick,
            Composer composer,
            int changed
    ) {
        RoutesBrowserScreenSections.renderSection(option, isSelected, isPreviewed, isRunning, onClick, composer, changed);
    }

    static final void renderSectionAlt(BlockPos pos, Composer composer, int changed) {
        RoutesWaypointBadgesUi.renderBlockPosText(pos, composer, changed);
    }

    static final void renderSectionAlt(RouteWaypoint waypoint, boolean includeCooldown, Composer composer, int changed, int defaultFlags) {
        RoutesWaypointBadgesUi.renderWaypointBadges(waypoint, includeCooldown, composer, changed, defaultFlags);
    }

    static final void renderSectionAlt(String title, String subtitle, long colorValue, Function0 onClose, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSectionAlt(title, subtitle, colorValue, onClose, composer, changed);
    }

    static final void renderSectionEntry(int indexZeroBased, Composer composer, int changed) {
        RoutesWaypointBadgesUi.renderWaypointIndexLabel(indexZeroBased, composer, changed);
    }

    static final void renderSectionExtra(String message, Composer composer, int changed) {
        RoutesWaypointBadgesUi.renderEmptyPlaceholderCard(message, composer, changed);
    }

    static final void renderSectionExtra(String icon, String label, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSectionExtra(icon, label, composer, changed);
    }

    static final void renderSectionItem(NamedSettingOption option, RoutesScreenState state, Function0 onClose, Composer composer, int changed) {
        RoutesDetailPanelUi.renderRouteDetailPanel(option, state, onClose, composer, changed);
    }

    static final void renderSectionRef(int index, RouteWaypoint waypoint, boolean isActive, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSectionRef(index, waypoint, isActive, composer, changed);
    }

    static final void renderSectionValue(String title, Function2 trailingSlot, Composer composer, int changed, int defaultFlags) {
        RoutesWaypointBadgesUi.renderSectionHeaderRow(title, trailingSlot, composer, changed, defaultFlags);
    }

    public static final Unit renderContent(List waypoints, boolean isRunning, int activeIdx, int changed, Composer composer, int recompose) {
        RoutesBrowserScreenComponents.renderSectionState(waypoints, isRunning, activeIdx, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            int count,
            String filter,
            Function1 onFilterSelect,
            Function0 onReload,
            Function0 onCreate,
            Function0 onExport,
            Function0 onImport,
            int changed,
            Composer composer,
            int recompose
    ) {
        renderSection(count, filter, onFilterSelect, onReload, onCreate, onExport, onImport, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(String label, long colorValue, boolean selected, Function0 onClick, int changed, Composer composer, int recompose) {
        renderSection(label, colorValue, selected, onClick, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
            NamedSettingOption option,
            boolean isSelected,
            boolean isPreviewed,
            boolean isRunning,
            Function0 onClick,
            int changed,
            Composer composer,
            int recompose
    ) {
        RoutesBrowserScreenSections.renderSection(option, isSelected, isPreviewed, isRunning, onClick, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(RouteBase routeBase, boolean isRunning, int activeIdx, AnimatedVisibilityScope scope, Composer composer, int changed) {
        return RoutesBrowserScreenComponents.renderContentAlt(routeBase, isRunning, activeIdx, scope, composer, changed);
    }

    public static final Unit renderContentEntry(String icon, String label, int changed, Composer composer, int recompose) {
        renderSectionExtra(icon, label, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(RoutesScreenState state, AnimatedVisibilityScope scope, Composer composer, int changed) {
        return RoutesBrowserScreenComponents.renderContentExtra(state, scope, composer, changed);
    }

    public static final Unit renderContentExtra(String title, String subtitle, long colorValue, Function0 onClose, int changed, Composer composer, int recompose) {
        renderSectionAlt(title, subtitle, colorValue, onClose, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtraC(String label, long colorValue, boolean animated, int changed, Composer composer, int recompose) {
        renderSection(label, colorValue, animated, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtraD(int index, RouteWaypoint waypoint, boolean isActive, int changed, Composer composer, int recompose) {
        renderSectionRef(index, waypoint, isActive, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentRef(String label, long colorValue, int changed, int defaultFlags, Composer composer, int recompose) {
        RoutesBrowserScreenComponents.renderSectionSecondary(label, colorValue, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), defaultFlags);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(String key, Function2 valueSlot, int changed, Composer composer, int recompose) {
        RoutesBrowserScreenComponents.renderSectionSecondary(key, valueSlot, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final class ActionEntry implements Function1 {
        public final Function1 transformCallback;
        public final List items;

        public ActionEntry(Function1 transformCallback, List items) {
            this.transformCallback = transformCallback;
            this.items = items;
        }

        public final Object getCount(int index) {
            return this.transformCallback.invoke(this.items.get(index));
        }

        @Override
        public Object invoke(Object entry) {
            return this.getCount(((Number) entry).intValue());
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final RoutesScreenState clientClass;

        public AsyncTask(RoutesScreenState screenState, Continuation continuation) {
            super(2, continuation);
            this.clientClass = screenState;
        }

        @Override
        public final Object invokeSuspend(Object entry) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> ResultKt.throwOnFailure(entry);
                case 1 -> {
                    ResultKt.throwOnFailure(entry);
                    this.clientClass.refresh();
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (true) {
                this.label = 1;
                if (DelayKt.delay(500L, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                this.clientClass.refresh();
            }
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return this.invokeSuspendBody((CoroutineScope) scope, (Continuation) continuation);
        }

        @Override
        public final Continuation create(Object value, Continuation continuation) {
            return new AsyncTask(this.clientClass, continuation);
        }
    }

    public static final class AndroidxCompose implements Function4 {
        public final List items;
        public final RoutesScreenState clientClass;

        public AndroidxCompose(List items, RoutesScreenState screenState) {
            this.items = items;
            this.clientClass = screenState;
        }

        @Composable
        public final void renderSection(LazyItemScope itemScope, int itemIndex, Composer composer, int changed) {
            int dirty = changed;
            if ((changed & 6) == 0) {
                dirty = changed | (composer.changed(itemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                dirty |= composer.changed(itemIndex) ? 32 : 16;
            }
            if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, dirty, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                NamedSettingOption option = (NamedSettingOption) this.items.get(itemIndex);
                int itemDirty = 14 & dirty;
                composer.startReplaceGroup(-1842661480);
                boolean isSelected = Objects.equals(this.clientClass.getSelectedRoute(), option);
                boolean isPreview = option instanceof RouteBase && Objects.equals(this.clientClass.getPreviewRoute(), option);
                boolean isRunning = this.clientClass.isExecuting()
                        && option instanceof RouteBase
                        && Objects.equals(this.clientClass.getRunningRoute(), option);
                boolean selectChanged = composer.changed(this.clientClass)
                        | ((itemDirty & 112 ^ 48) > 32 && composer.changedInstance(option) || (itemDirty & 48) == 32);
                Function0 onSelect = (Function0) ComposeStateUtils.remember(
                        composer,
                        selectChanged,
                        () -> new StateData(this.clientClass, option)
                );
                RoutesBrowserScreen.renderSectionPrimary(option, isSelected, isPreview, isRunning, onSelect, composer, 14 & itemDirty >> 3);
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object scope, Object index, Object composer, Object changed) {
            this.renderSection((LazyItemScope) scope, ((Number) index).intValue(), (Composer) composer, ((Number) changed).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class StateData implements Function0 {
        public final RoutesScreenState clientClass;
        public final NamedSettingOption clientInterface;

        public StateData(RoutesScreenState screenState, NamedSettingOption routeOption) {
            this.clientClass = screenState;
            this.clientInterface = routeOption;
        }

        public final void processTarget() {
            this.clientClass.setSelectedRoute(this.clientInterface);
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class Holder implements Function1 {
        public static final Holder INSTANCE = new Holder();

        public final Void resolveVoid(Object entry) {
            return null;
        }

        @Override
        public Object invoke(Object entry) {
            return this.resolveVoid(entry);
        }
    }

    public static final class PrimaryActionEntry implements Function1 {
        public final Function1 transformCallback;
        public final List items;

        public PrimaryActionEntry(Function1 transformCallback, List items) {
            this.transformCallback = transformCallback;
            this.items = items;
        }

        public final Object getCount(int index) {
            return this.transformCallback.invoke(this.items.get(index));
        }

        @Override
        public Object invoke(Object entry) {
            return this.getCount(((Number) entry).intValue());
        }
    }
}
