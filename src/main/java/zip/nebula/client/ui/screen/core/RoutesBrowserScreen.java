package zip.nebula.client.ui.screen.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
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
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.waypoint.AotvWaypoint;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.engine.ForagingRoute;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.feature.routes.RouteSharingCodec;
import zip.nebula.client.feature.routes.editor.RouteSharingScreen;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class RoutesBrowserScreen {

    public static final float FACTOR;

    public static final long TIMESTAMP = ColorKt.Color(4283215696L);

    public static final long PRIMARY_TIMESTAMP = ColorKt.Color(4283215696L);

    public static final long SECONDARY_TIMESTAMP = ColorKt.Color(4293870660L);

    static final boolean isUiState(MutableState state) {
        return (Boolean) state.getValue();
    }

    static final boolean isUiStatePrimary(MutableState state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderContent(NamedSettingOption namedSettingOption, RoutesScreenState routesScreenState, Function0 action, Function0 primaryAction, int changed, Composer composer, int primaryChanged) {
        renderSectionExtra(namedSettingOption, routesScreenState, action, primaryAction, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    static final float getFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    static final void renderSection(String label, long colorValue, boolean enabled, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSection(label, colorValue, enabled, composer, changed);
    }

    static final void renderSection(List list, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1879113539);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(list) : primaryComposer.changedInstance(list)) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(549974762, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RoutesBrowserScreen.renderContentItem(list, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 48, 1);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentState(list, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final int resolveCount(int changed) {
        return changed;
    }

    public static final Unit resolveUiState(MutableState state) {
        resetUiStateFallback(state, true);
        return Unit.INSTANCE;
    }

    static final void renderSectionAlt(BlockPos pos, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(887660288);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changedInstance(pos) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            int x = pos.getX();
            int z = pos.getZ();
            int y = pos.getY();
            int count = x;
            String label = "x: " + count + ", y: " + y + ", z: " + z;
            TextStyle mono_style = NebulaTypography.INSTANCE.getMONO_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.5F);
            long sp = TextUnitKt.getSp(11);
            long fontSizeSp = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, color, null, sp, null, null, null, 0L, null, null, fontSizeSp, 0, false, 0, 0, null, mono_style, primaryComposer, 24576, 48, 129002);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentAlt(pos, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(List list, boolean enabled, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionState(list, enabled, changed, composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1));
        return Unit.INSTANCE;
    }

    static final void renderSection(Function0 action, Function0 primaryAction, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1933537889);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changedInstance(action) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changedInstance(primaryAction) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            NebulaUiPrimitives.renderSectionAlt("milestone", "No routes found", "Create a new route or reload existing ones.", null, ComposableLambdaKt.rememberComposableLambda(-1490020168, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RoutesBrowserScreen.renderContentPrimary(primaryAction, action, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 25014, 8);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentExtra(action, primaryAction, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveRouteName(Function2 block, MutableState state, MutableState primaryState, MutableState secondaryState) {
        if (StringsKt.isBlank(resolveTextPrimary(state))) {
            resetUiStateAlt(primaryState, "Route name is required");
            return Unit.INSTANCE;
        } else if (RouteRegistry.INSTANCE.getText(resolveTextPrimary(state)) != null) {
            resetUiStateAlt(primaryState, "A route named '" + resolveTextPrimary(state) + "' already exists");
            return Unit.INSTANCE;
        } else {
            block.invoke(resolveUiStateInternal(secondaryState), resolveTextPrimary(state));
            return Unit.INSTANCE;
        }
    }

    static final boolean isUiStateSecondary(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    public static final Unit renderContent(String label, int changed, Composer composer, int primaryChanged) {
        renderSectionExtra(label, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, boolean enabled) {
        resetUiStateSecondary(state, enabled);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(RoutesScreenState routesScreenState, NamedSettingOption namedSettingOption, MutableState state) {
        routesScreenState.deleteRoute(namedSettingOption);
        resetUiState(state, false);
        return Unit.INSTANCE;
    }

    static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContent(String label, boolean enabled, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(label, enabled, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(RouteBase routeBase, boolean enabled, int changed, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int primaryChanged) {
        return RoutesBrowserScreenComponents.renderContentAlt(routeBase, enabled, changed, animatedVisibilityScope, composer, primaryChanged);
    }

    static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final String resolveMulti(NamedSettingOption namedSettingOption) {
        return switch ((Object) (namedSettingOption)) {
         case zip.nebula.client.feature.routes.engine.MultiRoute _ -> "Multi";
         case zip.nebula.client.feature.routes.engine.ForagingRoute _ -> "Foraging";
         case zip.nebula.client.feature.routes.engine.MiningRoute _ -> "Mining";
         case zip.nebula.client.feature.routes.engine.WarpRoute _ -> "Warp";
         case zip.nebula.client.feature.routes.engine.IslandRoute _ -> "Island";
         case zip.nebula.client.feature.routes.engine.SimpleRoute _ -> "Simple";
         case null, default -> throw new NoWhenBranchMatchedException();
      };
    }

    public static final Unit resolveItems(List list, RoutesScreenState routesScreenState, LazyListScope lazyListScope) {
        Function1 callback = namedSettingOption -> RoutesBrowserScreen.resolveTargetAlt((NamedSettingOption) namedSettingOption);
        Function1 primaryCallback = RoutesBrowserScreen.Holder.INSTANCE;
        lazyListScope.items(list.size(), callback != null ? new RoutesBrowserScreen.ActionEntry(callback, list) : null, new RoutesBrowserScreen.PrimaryActionEntry(primaryCallback, list), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new RoutesBrowserScreen.AndroidxCompose(list, routesScreenState)))));
        return Unit.INSTANCE;
    }

    static final void renderSectionAlt(RouteWaypoint routeWaypoint, boolean enabled, Composer composer, int changed, int defaultFlags) {
        RoutesBrowserScreenSections.renderSectionAlt(routeWaypoint, enabled, composer, changed, defaultFlags);
    }

    static final void renderSectionExtra(String label, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1821073061);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(label) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(1941428628, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RoutesBrowserScreen.renderContentEntry(label, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 48, 1);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContent(label, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContentExtra(MultiRoute multiRoute, RouteBase routeBase, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionData(multiRoute, routeBase, changed, composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(Function0 action, Function2 block, MutableState state, MutableState primaryState, MutableState secondaryState, RowScope rowScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
            NebulaUiPrimitives.renderSection("Cancel", action, null, null, Ghost, false, composer, 24582, 44);
            Function0 onCreate = ComposeStateUtils.remember(composer, composer.changed(block),
                    () -> (Function0) () -> RoutesBrowserScreen.resolveRouteName(block, state, primaryState, secondaryState));
            NebulaUiPrimitives.renderSection("Create", onCreate, null, "plus", ButtonStyleVariant.Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit resolveUiStatePrimary(MutableState state) {
        resetUiStateFallback(state, true);
        return Unit.INSTANCE;
    }

    static final void resetUiState(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    public static final Unit resolveUiStateSecondary(MutableState state) {
        resetUiState(state, true);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(RoutesScreenState routesScreenState) {
        routesScreenState.stopExecution();
        return Unit.INSTANCE;
    }

    static final boolean isUiStateAlternate(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    static final void renderSection(String label, long colorValue, boolean enabled, Function0 action, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSection(label, colorValue, enabled, action, composer, changed);
    }

    public static final Unit resolveUiStateAlt(MutableState state, String label) {
        resetUiStatePrimaryAlt(state, label);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(String label, long colorValue, boolean enabled, Function0 action, int changed, Composer composer, int primaryChanged) {
        renderSection(label, colorValue, enabled, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(BlockPos pos, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(pos, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String label, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            TextStyle mono_style = NebulaTypography.INSTANCE.getMONO_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, mono_style, composer, 24576, 0, 131050);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(String label, boolean enabled, Function1 callback, int changed, Composer composer, int primaryChanged) {
        renderSectionImpl(label, enabled, callback, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    static final void renderSection(int changed, String label, Function1 callback, Function0 action, Function0 primaryAction, Function0 secondaryAction, Function0 activeAction, Composer composer, int primaryChanged) {
        RoutesBrowserScreenComponents.renderSection(changed, label, callback, action, primaryAction, secondaryAction, activeAction, composer, primaryChanged);
    }

    static final void renderSectionAlt(String label, String primaryLabel, long colorValue, Function0 action, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSectionAlt(label, primaryLabel, colorValue, action, composer, changed);
    }

    public static final Unit renderContentEntry(String label, Function2 block, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionValue(label, block, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(Function0 action, Function0 primaryAction, RowScope rowScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
            NebulaUiPrimitives.renderSection("Cancel", action, null, null, Ghost, false, composer, 24582, 44);
            Ghost = ButtonStyleVariant.Danger;
            NebulaUiPrimitives.renderSection("Delete", primaryAction, null, "delete", Ghost, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContentAlt(int changed, Composer composer, int primaryChanged) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    static final void resetUiStateAlt(MutableState state, String label) {
        state.setValue(label);
    }

    public static final Unit resolveTarget(RoutesScreenState routesScreenState, NamedSettingOption namedSettingOption, MutableState state, RouteExecutor.RouteExecutorSettings routeExecutorSettings) {
        routesScreenState.startRoute(namedSettingOption, routeExecutorSettings);
        resetUiStateCached(state, false);
        return Unit.INSTANCE;
    }

    static final boolean isUiStateFallback(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    static final void resetUiStatePrimary(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    public static final Unit renderContentItem(RouteWaypoint routeWaypoint, boolean enabled, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionAlt(routeWaypoint, enabled, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(RoutesScreenState routesScreenState, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int changed) {
        return RoutesBrowserScreenComponents.renderContentExtra(routesScreenState, animatedVisibilityScope, composer, changed);
    }

    public static final Unit renderContentData(int changed, String label, Function1 callback, RowScope rowScope, Composer composer, int primaryChanged) {
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            NebulaUiPrimitives.renderSectionAlt(changed, "route", null, composer, 48, 4);
            CustomScrollbarContainer.renderSection(resolveAll(), label, callback, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 0, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final boolean isUiStateExtended(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    public static final Object resolveTargetAlt(NamedSettingOption namedSettingOption) {
        return namedSettingOption.getDisplayName();
    }

    static final long resolveTimestampAlt(RouteBuilderCommand.PrimaryMode primaryMode) {
        return switch(primaryMode) {
            case Simple ->
                ColorKt.Color(4283215696L);
            case Warp ->
                ColorKt.Color(4290479868L);
            case Island ->
                ColorKt.Color(4294940672L);
            case Mining ->
                ColorKt.Color(4282557941L);
            case Foraging ->
                ColorKt.Color(4283678328L);
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    static final void renderSectionExtra(RouteBase routeBase, boolean enabled, int changed, Composer composer, int primaryChanged) {
        RoutesBrowserScreenSections.renderSectionExtra(routeBase, enabled, changed, composer, primaryChanged);
    }

    static final List resolveAll() {
        ChipItem[] chipItems = new ChipItem[] { new ChipItem("all", "All"), new ChipItem("simple", "Simple"), new ChipItem("warp", "Warp"), new ChipItem("island", "Island"), new ChipItem("mining", "Mining"), new ChipItem("foraging", "Foraging"), new ChipItem("multi", "Multi") };
        return CollectionsKt.listOf(chipItems);
    }

    public static final Unit renderContent(Function0 action, Function1 callback, MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, MutableState targetState, RowScope rowScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
            NebulaUiPrimitives.renderSection("Cancel", action, null, null, Ghost, false, composer, 24582, 44);
            Function0 onTest = ComposeStateUtils.remember(composer, composer.changed(callback),
                    () -> (Function0) () -> RoutesBrowserScreen.resolveTransformCallback(callback, state, primaryState, secondaryState, activeState, currentState, targetState));
            NebulaUiPrimitives.renderSection("Test", onTest, null, "power", ButtonStyleVariant.Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionEntry(changed, composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentState(String label, Function0 action, Function0 primaryAction, int changed, Composer composer, int primaryChanged) {
        renderSectionVariant(label, action, primaryAction, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCountPrimary(int changed) {
        return changed;
    }

    static final void renderSectionSecondary(String label, long colorValue, Composer composer, int changed, int defaultFlags) {
        RoutesBrowserScreenComponents.renderSectionSecondary(label, colorValue, composer, changed, defaultFlags);
    }

    static final void renderSectionAlt(String label, boolean enabled, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(2001124766);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(label) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(enabled) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            renderSectionSecondary(label + ":" + (enabled ? "on" : "off"), ComposeGraphics.colorWithAlpha(enabled ? PRIMARY_TIMESTAMP : SECONDARY_TIMESTAMP, 0.7F), primaryComposer, 0, 0);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContent(label, enabled, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContentExtra(String label, String primaryLabel, long colorValue, Function0 action, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(label, primaryLabel, colorValue, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStatePrimary(MutableState state, boolean enabled) {
        resetUiStateResolved(state, enabled);
        return Unit.INSTANCE;
    }

    static final void resetUiStateSecondary(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    static final void renderSectionEntry(RoutesScreenState routesScreenState, Function0 action, Function2 block, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1524520643);
        int index = changed;
        if ((changed & 48) == 0) {
            index = changed | (primaryComposer.changedInstance(action) ? 32 : 16);
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changedInstance(block) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 145) != 144, index & 1)) {
            short mask = 0;
            Object remembered = ComposeStateUtils.remember(primaryComposer, () -> ComposeStateUtils.mutableStateOf(RouteBuilderCommand.PrimaryMode.Simple));
            MutableState state = (MutableState) remembered;
            mask = 0;
            remembered = ComposeStateUtils.remember(primaryComposer, () -> ComposeStateUtils.mutableStateOf(""));
            MutableState primaryState = (MutableState) remembered;
            remembered = ComposeStateUtils.remember(primaryComposer, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState secondaryState = (MutableState) remembered;
            mask = 420;
            NebulaUiPrimitives.renderSection("Create Route", action, null, null, ComposeUnits.dp((float) mask), false, ComposableLambdaKt.rememberComposableLambda(-1786197281, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RoutesBrowserScreen.renderContent(action, block, primaryState, secondaryState, state, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), ComposableLambdaKt.rememberComposableLambda(538080200, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RoutesBrowserScreen.renderType(state, primaryState, secondaryState, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 14180358 | 112 & index, 44);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentHelper(routesScreenState, action, block, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderType(MutableState state, MutableState primaryState, MutableState secondaryState, ColumnScope columnScope, Composer primaryComposer, int changed) {
        if (primaryComposer.shouldExecute((changed & 17) != 16, changed & 1)) {
            renderSectionPrimary("Type", ComposableLambdaKt.rememberComposableLambda(-390635203, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentExtra(state, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 54);
            renderSectionPrimary("Name", ComposableLambdaKt.rememberComposableLambda(-2029785228, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentHelper(primaryState, secondaryState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 54);
            String label = resolveText(secondaryState);
            if (label == null) {
                primaryComposer.startReplaceGroup(1130257380);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(1130257381);
                renderSectionSecondary(label, primaryComposer, 0);
                primaryComposer.endReplaceGroup();
            }
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentHelper(RoutesScreenState routesScreenState, Function0 action, Function2 block, int changed, Composer composer, int primaryChanged) {
        renderSectionEntry(routesScreenState, action, block, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    static final void renderSectionItem(NamedSettingOption namedSettingOption, RoutesScreenState routesScreenState, Function0 action, Composer composer, int changed) {
        RoutesBrowserScreenSections.renderSectionItem(namedSettingOption, routesScreenState, action, composer, changed);
    }

    public static final Unit renderPermanentlyDelete(String label, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            String text = "This will permanently delete '" + label + "' and cannot be undone.";
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            long sp = TextUnitKt.getSp(13);
            long fontSizeSp = TextUnitKt.getSp(18);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp, null, null, null, 0L, null, null, fontSizeSp, 0, false, 0, 0, null, body_style, composer, 24576, 48, 129002);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final void renderSection(NamedSettingOption namedSettingOption, boolean enabled, boolean primaryEnabled, boolean secondaryEnabled, Function0 action, Composer composer, int changed) {
        RoutesBrowserScreenSections.renderSection(namedSettingOption, enabled, primaryEnabled, secondaryEnabled, action, composer, changed);
    }

    public static final Unit resolveTarget(RoutesScreenState routesScreenState, NamedSettingOption namedSettingOption) {
        routesScreenState.duplicateRoute(namedSettingOption);
        return Unit.INSTANCE;
    }

    static final void resetUiStatePrimaryAlt(MutableState state, String label) {
        state.setValue(label);
    }

    static final long resolveTimestampExtra(RouteWaypoint routeWaypoint) {
        return switch ((Object) (routeWaypoint)) {
         case zip.nebula.client.feature.routes.waypoint.WalkWaypoint _ -> ColorKt.Color(4278250240L);
         case zip.nebula.client.feature.routes.waypoint.AotvWaypoint _ -> ColorKt.Color(4282163455L);
         case zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint _ -> ColorKt.Color(4289994495L);
         case zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint _ -> ColorKt.Color(4280221670L);
         case zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint _ -> ColorKt.Color(4294940160L);
         case zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint _ -> ColorKt.Color(4294922320L);
         case null, default -> throw new NoWhenBranchMatchedException();
      };
    }

    public static final Unit resolveUiStateSecondary(MutableState state, boolean enabled) {
        resetUiStatePrimary(state, enabled);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateAlternate(MutableState state) {
        resetUiState(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget() {
        String clipboard = MinecraftAccessor.getInstance().keyboardHandler.getClipboard();
        if (StringsKt.isBlank(clipboard)) {
            NebulaChatLogger.processTextSecondary("Routes", "Clipboard is empty. Copy a route string first.");
        } else {
            List list = RouteSharingCodec.decodeRouteShareString(clipboard);
            if (list != null) {
                RouteSharingScreen.INSTANCE.applyItems(list);
                NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, RouteSharingScreen.INSTANCE);
            }
        }
        return Unit.INSTANCE;
    }

    static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long resolveTimestampAlternate(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveUiStateFallback(MutableState state) {
        resetUiStateCached(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentImpl(NamedSettingOption namedSettingOption, RoutesScreenState routesScreenState, Function0 action, int changed, Composer composer, int primaryChanged) {
        renderSectionItem(namedSettingOption, routesScreenState, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    static final String resolveText(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (String) primaryState.getValue();
    }

    static final void resetUiStateAlternate(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    public static final void renderSection(Composer composer, int changed) {
        RoutesBrowserScreenSections.renderSection(composer, changed);
    }

    static final boolean isUiStateInternal(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    static final void renderSectionExtra(String label, String primaryLabel, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSectionExtra(label, primaryLabel, composer, changed);
    }

    public static final Unit resolveUiStateAlternate(MutableState state, boolean enabled) {
        resetUiStateAlternate(state, enabled);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(MutableState state, Composer primaryComposer, int changed) {
        if (primaryComposer.shouldExecute((changed & 3) != 2, changed & 1)) {
            byte sizeDp = 6;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            sizeDp = 6;
            FlowLayoutKt.FlowRow(null, horizontal, ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp)), null, 0, 0, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(524054178, true, ((kotlin.jvm.functions.Function3) (flowRowScope, composer, number) -> RoutesBrowserScreen.renderContentData(state, (androidx.compose.foundation.layout.FlowRowScope) flowRowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54))), primaryComposer, 1573296, 57);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentEntry(String label, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Modifier sizeDp = ComposeLayout.height(modifier, ComposeUnits.dp(48.0F));
            Alignment center = Alignment.Companion.getCenter();
            boolean enabled = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, enabled);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, sizeDp);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final float getFactorPrimary(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    static final void renderSectionData(MultiRoute multiRoute, RouteBase routeBase, int changed, Composer primaryComposer, int primaryChanged) {
        primaryComposer = primaryComposer.startRestartGroup(1918039352);
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (((primaryChanged & 8) == 0 ? primaryComposer.changed(multiRoute) : primaryComposer.changedInstance(multiRoute)) ? 4 : 2);
        }
        if ((primaryChanged & 48) == 0) {
            index |= ((primaryChanged & 64) == 0 ? primaryComposer.changed(routeBase) : primaryComposer.changedInstance(routeBase)) ? 32 : 16;
        }
        if ((primaryChanged & 384) == 0) {
            index |= primaryComposer.changed(changed) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 147) != 146, index & 1)) {
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            byte sizeDp = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, primaryComposer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Companion);
            renderSectionValue("Sub-Routes (" + multiRoute.getRoutes().size() + ")", null, primaryComposer, 0, 2);
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(-1729892267, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RoutesBrowserScreen.renderContentVariant(multiRoute, routeBase, changed, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 48, 1);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentExtra(multiRoute, routeBase, changed, primaryChanged, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final void resetUiStateFallback(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    public static final Unit renderContentVariant(MultiRoute multiRoute, RouteBase routeBase, int changed, ColumnScope columnScope, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 17) != 16, primaryChanged & 1)) {
            Iterable routes = multiRoute.getRoutes();
            int index = 0;
            for (Object item : routes) {
                int count = index++;
                if (count < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                RouteBase primaryRouteBase = (RouteBase) item;
                if (count > 0) {
                    composer.startReplaceGroup(1040756966);
                    byte sizeDp = 0;
                    float dpSize = ComposeUnits.dp((float) sizeDp);
                    sizeDp = 0;
                    NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) sizeDp), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-2096227253);
                    composer.endReplaceGroup();
                }
                renderSectionExtra(primaryRouteBase, Objects.equals(routeBase, primaryRouteBase), changed, composer, RouteBase.count);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final float getFactorSecondary(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    static final boolean hasIsland(NamedSettingOption namedSettingOption, String label) {
        return RoutesBrowserScreenComponents.hasIsland(namedSettingOption, label);
    }

    static final void renderSectionPrimary(String label, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1273338298);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(label) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(primaryComposer, 6);
            long sp = TextUnitKt.getSp(12);
            long fontSizeSp = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, color, null, sp, null, null, null, 0L, null, null, fontSizeSp, 0, false, 0, 0, null, body_medium_style, primaryComposer, 24576 | 14 & index, 48, 129002);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentSecondaryAlt(label, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final String resolveTextPrimary(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (String) primaryState.getValue();
    }

    public static final Unit renderContentPrimary(Function0 action, Function0 primaryAction, RowScope rowScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            NebulaUiPrimitives.renderSection("Create Route", action, null, "plus", Primary, false, composer, 27654, 36);
            NebulaUiPrimitives.renderSection("Reload", primaryAction, null, "refresh-cw", null, false, composer, 3078, 52);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentValue(NamedSettingOption namedSettingOption, Function0 action, Function1 callback, int changed, Composer composer, int primaryChanged) {
        renderSectionHelper(namedSettingOption, action, callback, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateExtended(MutableState state) {
        resetUiStateFallback(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit renderLoop(boolean enabled, MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, MutableState targetState, ColumnScope columnScope, Composer composer, int changed) {
        return RoutesBrowserScreenSections.renderLoop(enabled, state, primaryState, secondaryState, activeState, currentState, targetState, columnScope, composer, changed);
    }

    public static final Unit renderContentPrimary(String label, int changed, Composer composer, int primaryChanged) {
        renderSectionSecondary(label, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentRef(String label, long colorValue, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionSecondary(label, colorValue, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary(RoutesScreenState routesScreenState) {
        routesScreenState.setSelectedRoute(null);
        return Unit.INSTANCE;
    }

    static final void renderSectionState(List list, boolean enabled, int changed, Composer composer, int primaryChanged) {
        RoutesBrowserScreenComponents.renderSectionState(list, enabled, changed, composer, primaryChanged);
    }

    static final void renderSectionSecondary(String label, Function2 block, Composer composer, int changed) {
        RoutesBrowserScreenComponents.renderSectionSecondary(label, block, composer, changed);
    }

    static final void renderSectionHelper(NamedSettingOption namedSettingOption, Function0 action, Function1 callback, Composer composer, int changed) {
        RoutesBrowserScreenSections.renderSectionHelper(namedSettingOption, action, callback, composer, changed);
    }

    static {
        short shortVal = 480;
        FACTOR = ComposeUnits.dp((float) shortVal);
    }

    static final RoutesScreenState rememberUiValue(Composer composer, int changed) {
        Object remembered = ComposeStateUtils.remember(composer, () -> new RoutesScreenState());
        RoutesScreenState routesScreenState = (RoutesScreenState) remembered;
        remembered = Unit.INSTANCE;
        Object primaryRemembered = ComposeStateUtils.remember(composer, () -> new RoutesBrowserScreen.AsyncTask(routesScreenState, null));
        EffectsKt.LaunchedEffect(remembered, (Function2) primaryRemembered, composer, 6);
        return routesScreenState;
    }

    static final void renderSectionExtra(NamedSettingOption namedSettingOption, RoutesScreenState routesScreenState, Function0 action, Function0 primaryAction, Composer composer, int changed) {
        RoutesBrowserScreenSections.renderSectionExtra(namedSettingOption, routesScreenState, action, primaryAction, composer, changed);
    }

    static final void renderSectionImpl(String label, boolean enabled, Function1 callback, Composer composer, int changed) {
        RoutesBrowserScreenSections.renderSectionImpl(label, enabled, callback, composer, changed);
    }

    public static final Unit resolveTransformCallback(Function1 callback, MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, MutableState targetState) {
        callback.invoke(new RouteExecutor.RouteExecutorSettings(isUiState(state), isUiStateResolved(primaryState), isUiStateExtended(secondaryState), isUiStateDirect(activeState), isUiStateAlternate(currentState), isUiStateCached(targetState)));
        return Unit.INSTANCE;
    }

    public static final Unit resolveStateHolder(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setRotationZ(getFactorPrimary(state));
        return Unit.INSTANCE;
    }

    static final void renderSectionPrimary(String label, Function2 block, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(401296652);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(label) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changedInstance(block) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
            byte sizeDp = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, primaryComposer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Companion);
            renderSectionPrimary(label, primaryComposer, 14 & index);
            block.invoke(primaryComposer, 14 & index >> 3);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentPrimaryAlt(label, block, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final void renderSectionSecondary(String label, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1978208645);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(label) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.error(primaryComposer, 6);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, primaryComposer, 24576 | 14 & index, 0, 131050);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentPrimary(label, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final boolean isStateHolderSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long resolveTimestampFallback(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveTargetSecondary(RoutesScreenState routesScreenState) {
        routesScreenState.reloadRoutesFromDisk();
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(Function0 action, Function0 primaryAction, int changed, Composer composer, int primaryChanged) {
        renderSection(action, primaryAction, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, MutableState primaryState, String label) {
        resetUiStateSecondaryAlt(state, label);
        resetUiStateAlt(primaryState, null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallback(Function1 callback, boolean enabled) {
        callback.invoke(!enabled);
        return Unit.INSTANCE;
    }

    static final boolean isUiStateDirect(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    static final void resetUiStateExtended(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    public static final Unit resolveUiStateAlt(MutableState state, RouteBuilderCommand.PrimaryMode primaryMode, String label) {
        resetUiStateFallback(state, false);
        MinecraftAccessor.getInstance().gui.setScreen(null);
        RouteEditorFeature.INSTANCE.logRouteEditor(primaryMode, label);
        return Unit.INSTANCE;
    }

    static final void renderSectionVariant(String label, Function0 action, Function0 primaryAction, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1478542379);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(label) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changedInstance(action) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changedInstance(primaryAction) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 147) != 146, index & 1)) {
            NebulaUiPrimitives.renderSection("Delete route?", action, null, null, ComposeUnits.dp(380.0F), false, ComposableLambdaKt.rememberComposableLambda(964224073, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RoutesBrowserScreen.renderContentAlt(action, primaryAction, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), ComposableLambdaKt.rememberComposableLambda(-205070016, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RoutesBrowserScreen.renderPermanentlyDelete(label, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 14180358 | 112 & index, 44);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentState(label, action, primaryAction, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void renderSectionPrimary(NamedSettingOption namedSettingOption, boolean enabled, boolean primaryEnabled, boolean secondaryEnabled, Function0 action, Composer composer, int changed) {
        renderSection(namedSettingOption, enabled, primaryEnabled, secondaryEnabled, action, composer, changed);
    }

    static final boolean isUiStateCached(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    public static final Unit renderContentExtraA(RouteBase routeBase, boolean enabled, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionExtra(routeBase, enabled, changed, composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary(RoutesScreenState routesScreenState, NamedSettingOption namedSettingOption) {
        routesScreenState.togglePreviewRoute((RouteBase) namedSettingOption);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(int changed, String label, Function1 callback, Function0 action, Function0 primaryAction, Function0 secondaryAction, Function0 activeAction, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSection(changed, label, callback, action, primaryAction, secondaryAction, activeAction, composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1));
        return Unit.INSTANCE;
    }

    static final long resolveTimestampExtended(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContentItem(List list, ColumnScope columnScope, Composer primaryComposer, int changed) {
        if (primaryComposer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Iterable iterable = list;
            int index = 0;
            for (Object item : iterable) {
                int count = index++;
                if (count < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                Pair pair = (Pair) item;
                String label = (String) pair.component1();
                String text = (String) pair.component2();
                if (count > 0) {
                    primaryComposer.startReplaceGroup(587229950);
                    byte sizeDp = 16;
                    float dpSize = ComposeUnits.dp((float) sizeDp);
                    sizeDp = 16;
                    NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) sizeDp), primaryComposer, 54, 0);
                    primaryComposer.endReplaceGroup();
                } else {
                    primaryComposer.startReplaceGroup(1024306357);
                    primaryComposer.endReplaceGroup();
                }
                renderSectionSecondary(label, ComposableLambdaKt.rememberComposableLambda(831344269, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContent(text, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 48);
            }
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final RouteBuilderCommand.PrimaryMode resolveUiStateInternal(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (RouteBuilderCommand.PrimaryMode) primaryState.getValue();
    }

    public static final Unit renderContentAlt(NamedSettingOption namedSettingOption, boolean enabled, boolean primaryEnabled, boolean secondaryEnabled, Function0 action, int changed, Composer composer, int primaryChanged) {
        renderSection(namedSettingOption, enabled, primaryEnabled, secondaryEnabled, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    static final void renderSectionValue(String label, Function2 block, Composer composer, int changed, int defaultFlags) {
        RoutesBrowserScreenSections.renderSectionValue(label, block, composer, changed, defaultFlags);
    }

    public static final Unit renderContentExtraB(List list, boolean enabled, int changed, ColumnScope columnScope, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 17) != 16, primaryChanged & 1)) {
            Iterable iterable = list;
            int index = 0;
            for (Object item : iterable) {
                int count = index++;
                if (count < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                RouteWaypoint routeWaypoint = (RouteWaypoint) item;
                if (count > 0) {
                    composer.startReplaceGroup(40170889);
                    byte sizeDp = 16;
                    float dpSize = ComposeUnits.dp((float) sizeDp);
                    sizeDp = 16;
                    NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) sizeDp), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1245344650);
                    composer.endReplaceGroup();
                }
                renderSectionRef(count, routeWaypoint, enabled && count == changed, composer, RouteWaypoint.count << 3);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final void resetUiStateInternal(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    static final void renderSectionEntry(int changed, Composer primaryComposer, int primaryChanged) {
        primaryComposer = primaryComposer.startRestartGroup(686863091);
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (primaryComposer.changed(changed) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            String label = "#" + (changed + 1);
            TextStyle mono_style = NebulaTypography.INSTANCE.getMONO_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.5F);
            long sp = TextUnitKt.getSp(12);
            Modifier Companion = Modifier.Companion;
            Modifier modifier = ComposeLayout.width(Companion, ComposeUnits.dp(28.0F));
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, modifier, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, mono_style, primaryComposer, 24624, 0, 131048);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentSecondary(changed, primaryChanged, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContentAlt(boolean enabled, MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, MutableState targetState, ColumnScope primaryColumnScope, Composer primaryComposer, int changed) {
        if (primaryComposer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(-2068903694, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RoutesBrowserScreen.renderLoop(enabled, state, primaryState, secondaryState, activeState, currentState, targetState, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 48, 1);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final void resetUiStateSecondaryAlt(MutableState state, String label) {
        state.setValue(label);
    }

    public static final Unit renderContentData(MutableState state, FlowRowScope flowRowScope, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 17) != 16, primaryChanged & 1)) {
            Iterable entries = RouteBuilderCommand.PrimaryMode.getEntries();
            for (Object item : entries) {
                RouteBuilderCommand.PrimaryMode primaryMode = (RouteBuilderCommand.PrimaryMode) item;
                String label = primaryMode.name();
                long colorValue = resolveTimestampAlt(primaryMode);
                boolean enabled = resolveUiStateInternal(state) == primaryMode;
                boolean changed = composer.changed(primaryMode.ordinal());
                Object remembered = ComposeStateUtils.remember(composer, changed, () -> (Function0) (() -> RoutesBrowserScreen.resolveTargetAlt(primaryMode, state)));
                renderSection(label, colorValue, enabled, (Function0) remembered, composer, 0);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetAlt(RouteBuilderCommand.PrimaryMode primaryMode, MutableState state) {
        resetUiStateExtra(state, primaryMode);
        return Unit.INSTANCE;
    }

    static final void resetUiStateDirect(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    public static final Unit resolveTargetPrimary() {
        RouteSharingScreen.INSTANCE.processTarget();
        NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, RouteSharingScreen.INSTANCE);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateFallback(MutableState state, boolean enabled) {
        resetUiStateInternal(state, enabled);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateExtended(MutableState state, boolean enabled) {
        resetUiStateExtended(state, enabled);
        return Unit.INSTANCE;
    }

    static final String resolveTextSecondary(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (String) primaryState.getValue();
    }

    public static final Unit renderContentSecondary(String label, Function2 block, int changed, Composer composer, int primaryChanged) {
        renderSectionSecondary(label, block, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondaryAlt(String label, int changed, Composer composer, int primaryChanged) {
        renderSectionPrimary(label, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateDirect(MutableState state) {
        resetUiStateCached(state, true);
        return Unit.INSTANCE;
    }

    static final void resetUiStateCached(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    public static final Unit renderContentState(List list, int changed, Composer composer, int primaryChanged) {
        renderSection(list, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateCached(MutableState state) {
        resetUiStateDirect(state, !isUiStateInternal(state));
        return Unit.INSTANCE;
    }

    static final boolean isUiStateResolved(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    public static final Unit renderArrowUp(Function0 action, Function0 primaryAction, Function0 secondaryAction, Function0 activeAction, RowScope rowScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSectionAlt("arrow-up", "Export routes", action, null, false, false, false, 0.0F, 0.0F, composer, 54, 504);
            NebulaUiPrimitives.renderSectionAlt("arrow-down", "Import routes", primaryAction, null, false, false, false, 0.0F, 0.0F, composer, 54, 504);
            NebulaUiPrimitives.renderSectionAlt("refresh-cw", "Reload routes", secondaryAction, null, false, false, false, 0.0F, 0.0F, composer, 54, 504);
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            NebulaUiPrimitives.renderSection("New Route", activeAction, null, "plus", Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetAlternate(RoutesScreenState routesScreenState) {
        routesScreenState.reloadRoutesFromDisk();
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimaryAlt(NamedSettingOption namedSettingOption) {
        MinecraftAccessor.getInstance().gui.setScreen(null);
        RouteEditorFeature.INSTANCE.logRouteEditor(namedSettingOption);
        return Unit.INSTANCE;
    }

    static final boolean isStateHolderAlternate(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long resolveTimestampInternal(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContentEntry(String label, String primaryLabel, int changed, Composer composer, int primaryChanged) {
        renderSectionExtra(label, primaryLabel, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimaryAlt(String label, Function2 block, int changed, Composer composer, int primaryChanged) {
        renderSectionPrimary(label, block, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    static final long resolveTimestampEntry(NamedSettingOption namedSettingOption) {
        return switch ((Object) (namedSettingOption)) {
         case zip.nebula.client.feature.routes.engine.MultiRoute _ -> ColorKt.Color(4293673082L);
         case zip.nebula.client.feature.routes.engine.ForagingRoute _ -> ColorKt.Color(4283678328L);
         case zip.nebula.client.feature.routes.engine.MiningRoute _ -> ColorKt.Color(4282557941L);
         case zip.nebula.client.feature.routes.engine.WarpRoute _ -> ColorKt.Color(4290479868L);
         case zip.nebula.client.feature.routes.engine.IslandRoute _ -> ColorKt.Color(4294940672L);
         case zip.nebula.client.feature.routes.engine.SimpleRoute _ -> ColorKt.Color(4283215696L);
         case null, default -> throw new NoWhenBranchMatchedException();
      };
    }

    static final void resetUiStateExtra(MutableState state, RouteBuilderCommand.PrimaryMode primaryMode) {
        state.setValue(primaryMode);
    }

    public static final Unit renderContentExtraC(String label, long colorValue, boolean enabled, int changed, Composer composer, int primaryChanged) {
        renderSection(label, colorValue, enabled, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    static final void resetUiStateResolved(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    public static final Unit renderContentHelper(MutableState state, MutableState primaryState, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String text = resolveTextPrimary(state);
            boolean hasError = resolveText(primaryState) != null;
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Function1 onNameChange = ComposeStateUtils.remember(composer,
                    () -> (Function1) value -> RoutesBrowserScreen.resolveUiState(state, primaryState, (String) value));
            NebulaUiPrimitives.renderSection(text, onNameChange, modifier, "Enter route name...", null, false, hasError, null, 0, null, null, null, null, null, composer, 3504, 0, 16304);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtraD(int changed, RouteWaypoint routeWaypoint, boolean enabled, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionRef(changed, routeWaypoint, enabled, composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1));
        return Unit.INSTANCE;
    }

    static final void renderSectionRef(int changed, RouteWaypoint routeWaypoint, boolean enabled, Composer composer, int primaryChanged) {
        RoutesBrowserScreenComponents.renderSectionRef(changed, routeWaypoint, enabled, composer, primaryChanged);
    }

    public static final class ActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public ActionEntry(Function1 primaryTransformCallback, List primaryItems) {
            this.transformCallback = primaryTransformCallback;
            this.items = primaryItems;
        }

        public final Object getCount(int changed) {
            return this.transformCallback.invoke(this.items.get(changed));
        }

        @Override
        public Object invoke(Object entry) {
            return this.getCount(((Number) entry).intValue());
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final RoutesScreenState clientClass;

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object entry) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(entry);
                    break;
                case 1:
                    ResultKt.throwOnFailure(entry);
                    this.clientClass.refresh();
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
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
            return ((RoutesBrowserScreen.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry) {
            return this.invokeSuspendBody((CoroutineScope) entry, (Continuation) primaryEntry);
        }

        public AsyncTask(RoutesScreenState screenState, Continuation continuation) {
            super(2, continuation);
            this.clientClass = screenState;
        }

        @Override
        public final Continuation create(Object entry, Continuation continuation) {
            return new RoutesBrowserScreen.AsyncTask(this.clientClass, continuation);
        }
    }

    public static final class AndroidxCompose implements Function4 {

        public final List items;

        public final RoutesScreenState clientClass;

        public AndroidxCompose(List primaryItems, RoutesScreenState screenState) {
            this.items = primaryItems;
            this.clientClass = screenState;
        }

        @Composable
        public final void renderSection(LazyItemScope lazyItemScope, int itemIndex, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(itemIndex) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                NamedSettingOption option = (NamedSettingOption) this.items.get(itemIndex);
                int itemDirty = 14 & index;
                composer.startReplaceGroup(-1842661480);
                boolean isSelected = Objects.equals(this.clientClass.getSelectedRoute(), option);
                boolean isPreview = option instanceof RouteBase && Objects.equals(this.clientClass.getPreviewRoute(), option);
                boolean isRunning = this.clientClass.isExecuting() && option instanceof RouteBase && Objects.equals(this.clientClass.getRunningRoute(), option);
                boolean selectChanged = composer.changed(this.clientClass) | ((itemDirty & 112 ^ 48) > 32 && composer.changedInstance(option) || (itemDirty & 48) == 32);
                Function0 onSelect = ComposeStateUtils.remember(composer, selectChanged,
                        () -> new RoutesBrowserScreen.StateData(this.clientClass, option));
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
        public Object invoke(Object entry, Object primaryEntry, Object secondaryEntry, Object activeEntry) {
            this.renderSection((LazyItemScope) entry, ((Number) primaryEntry).intValue(), (Composer) secondaryEntry, ((Number) activeEntry).intValue());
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

        public static final RoutesBrowserScreen.Holder INSTANCE = new RoutesBrowserScreen.Holder();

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

        public PrimaryActionEntry(Function1 primaryTransformCallback, List primaryItems) {
            this.transformCallback = primaryTransformCallback;
            this.items = primaryItems;
        }

        public final Object getCount(int changed) {
            return this.transformCallback.invoke(this.items.get(changed));
        }

        @Override
        public Object invoke(Object entry) {
            return this.getCount(((Number) entry).intValue());
        }
    }

    

}
