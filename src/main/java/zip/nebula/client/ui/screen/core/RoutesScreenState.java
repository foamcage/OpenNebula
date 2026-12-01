package zip.nebula.client.ui.screen.core;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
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
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.RouteSharingCodec;
import zip.nebula.client.feature.routes.editor.RouteSharingScreen;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

public final class RoutesScreenState {
      public final MutableState routesState = ComposeStateUtils.mutableStateOf(RouteRegistry.INSTANCE.getItems());
      public final MutableState selectedRouteState = ComposeStateUtils.mutableStateOf(null);
      public final MutableState previewRouteState = ComposeStateUtils.mutableStateOf(RouteRenderingFeature.INSTANCE.getRouteData());
      public final MutableState executingState = ComposeStateUtils.mutableStateOf(RouteExecutor.INSTANCE.isRunning());
      public final MutableState runningRouteState = ComposeStateUtils.mutableStateOf(RouteExecutor.INSTANCE.isRunning() ? RouteExecutor.INSTANCE.getRouteData() : null);
      public final MutableState activeNodeIndexState = ComposeStateUtils.mutableStateOf(-1);

      public final void stopExecution() {
         RouteExecutor.INSTANCE.stopTask();
         this.refresh();
      }

      public final void setRunningRoute(RouteBase routeBase) {
         MutableState runningRouteState2 = this.runningRouteState;
         runningRouteState2.setValue(routeBase);
      }

      public final List getRoutes() {
         androidx.compose.runtime.State routesState2 = this.routesState;
         return (List)routesState2.getValue();
      }

      public final void duplicateRoute(NamedSettingOption namedSettingOption) {
         String str = namedSettingOption.getDisplayName() + " (Copy)";
         String text = str;

         for (int i = 2; RouteRegistry.INSTANCE.getText(text) != null; i++) {
            text = namedSettingOption.getDisplayName() + " (Copy " + i + ")";
         }
         NamedSettingOption namedSettingOption2 = switch ((Object) (namedSettingOption)) {
         case zip.nebula.client.feature.routes.engine.SimpleRoute _ -> (NamedSettingOption)SimpleRoute.copyWithDefaults((SimpleRoute)namedSettingOption, text, null, 2, null);
         case zip.nebula.client.feature.routes.engine.WarpRoute _ -> (NamedSettingOption)WarpRoute.copyWithDefaults((WarpRoute)namedSettingOption, text, null, null, null, 14, null);
         case zip.nebula.client.feature.routes.engine.IslandRoute _ -> (NamedSettingOption)IslandRoute.copyWithDefaults((IslandRoute)namedSettingOption, text, null, null, 6, null);
         case zip.nebula.client.feature.routes.engine.MiningRoute _ -> (NamedSettingOption)MiningRoute.copyWithDefaults((MiningRoute)namedSettingOption, text, null, null, null, 14, null);
         case zip.nebula.client.feature.routes.engine.ForagingRoute _ -> (NamedSettingOption)ForagingRoute.copyWithDefaults((ForagingRoute)namedSettingOption, text, null, null, null, 14, null);
         case zip.nebula.client.feature.routes.engine.MultiRoute _ -> (NamedSettingOption)MultiRoute.copyWithDefaults((MultiRoute)namedSettingOption, text, null, 2, null);
         case null, default -> throw new NoWhenBranchMatchedException();
      };
         RouteRegistry.INSTANCE.saveRouteDefinition(namedSettingOption2);
         RouteRegistry.INSTANCE.initializeDefaultRoutes();
         this.refresh();
         this.setSelectedRoute(namedSettingOption2);
      }

      public final void refresh() {
         this.setRoutes(RouteRegistry.INSTANCE.getItems());
         this.setExecuting(RouteExecutor.INSTANCE.isRunning());
         this.setRunningRoute(RouteExecutor.INSTANCE.isRunning() ? RouteExecutor.INSTANCE.getRouteData() : null);
         this.setPreviewRoute(RouteRenderingFeature.INSTANCE.getRouteData());
         this.setActiveNodeIndex(
            RouteExecutor.INSTANCE.isRunning()
               ? CollectionsKt.indexOf(RouteExecutor.INSTANCE.getRouteData().getWaypoints(), RouteExecutor.INSTANCE.getWaypointNodePrimary())
               : -1
         );
      }

      public final int getActiveNodeIndex() {
         androidx.compose.runtime.State activeNodeIndexState2 = this.activeNodeIndexState;
         return ((Number)activeNodeIndexState2.getValue()).intValue();
      }

      public final RouteBase getPreviewRoute() {
         androidx.compose.runtime.State previewRouteState2 = this.previewRouteState;
         return (RouteBase)previewRouteState2.getValue();
      }

      public final void setSelectedRoute(NamedSettingOption namedSettingOption) {
         MutableState selectedRouteState2 = this.selectedRouteState;
         selectedRouteState2.setValue(namedSettingOption);
      }

      public final void togglePreviewRoute(RouteBase routeBase) {
         RouteRenderingFeature.INSTANCE.setRouteData(Objects.equals(RouteRenderingFeature.INSTANCE.getRouteData(), routeBase) ? null : routeBase);
         this.setPreviewRoute(RouteRenderingFeature.INSTANCE.getRouteData());
      }

      public final void reloadRoutesFromDisk() {
         RouteRegistry.INSTANCE.reloadAllRoutes();
         this.refresh();
      }

      public final void deleteRoute(NamedSettingOption namedSettingOption) {
         RouteRegistry.INSTANCE.deleteRouteDefinition(namedSettingOption);
         if (Objects.equals(this.getSelectedRoute(), namedSettingOption)) {
            this.setSelectedRoute(null);
         }

         this.refresh();
      }

      public final void setActiveNodeIndex(int idx) {
         MutableState activeNodeIndexState2 = this.activeNodeIndexState;
         Integer intVal = idx;
         activeNodeIndexState2.setValue(intVal);
      }

      public final void setPreviewRoute(RouteBase routeBase) {
         MutableState previewRouteState2 = this.previewRouteState;
         previewRouteState2.setValue(routeBase);
      }

      public final void startRoute(NamedSettingOption namedSettingOption, RouteExecutor.RouteExecutorSettings routeExecutorSettings) {
         MinecraftAccessor.getInstance().gui.setScreen(null);
         RouteExecutor.INSTANCE.processTarget(namedSettingOption, routeExecutorSettings);
         this.refresh();
      }

      public final boolean isExecuting() {
         androidx.compose.runtime.State executingState2 = this.executingState;
         return (Boolean)executingState2.getValue();
      }

      private void setRoutes(List list) {
         MutableState routesState2 = this.routesState;
         routesState2.setValue(list);
      }

      public final RouteBase getRunningRoute() {
         androidx.compose.runtime.State runningRouteState2 = this.runningRouteState;
         return (RouteBase)runningRouteState2.getValue();
      }

      public final NamedSettingOption getSelectedRoute() {
         androidx.compose.runtime.State selectedRouteState2 = this.selectedRouteState;
         return (NamedSettingOption)selectedRouteState2.getValue();
      }

      public final void setExecuting(boolean flag) {
         MutableState executingState2 = this.executingState;
         Boolean boolVal = flag;
         executingState2.setValue(boolVal);
      }
   }
