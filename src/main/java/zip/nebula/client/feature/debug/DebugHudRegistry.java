package zip.nebula.client.feature.debug;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import java.util.Locale;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.player.MovementController;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.rotation.core.RotationDebugTracker;

public final class DebugHudRegistry {
   public static final HudPanelEntry hudPanel = new HudPanelEntry("Debug Logs", true, ((kotlin.jvm.functions.Function0) DebugHudRegistry::isStateSecondary), DebugHudRegistry.DebugTabContent.INSTANCE.getLogsTabLambda());
   public static final HudPanelEntry primaryHudPanel = new HudPanelEntry("Rotation Debug", ((kotlin.jvm.functions.Function0) DebugHudRegistry::isState), ((kotlin.jvm.functions.Function0) DebugHudRegistry::isStateFallback), DebugHudRegistry.DebugTabContent.INSTANCE.getPathfinderTabLambda());
   public static final HudPanelEntry secondaryHudPanel = new HudPanelEntry("Pathfinder Debug", ((kotlin.jvm.functions.Function0) DebugHudRegistry::isStateAlternate), ((kotlin.jvm.functions.Function0) DebugHudRegistry::isStatePrimary), DebugHudRegistry.DebugTabContent.INSTANCE.getRotationTabLambda());

   public static final HudPanelEntry getHudPanel() {
      return hudPanel;
   }

   public static final boolean isState() {
      return NebulaClient.INSTANCE.isAlphaUser() && ClientGeneralSettings.INSTANCE.getShowRotationDebugHud();
   }

   public static final boolean isStatePrimary() {
      return MovementPathExecutor.INSTANCE.isActive();
   }

   public static final boolean isStateSecondary() {
      return NebulaClient.INSTANCE.isAlphaUser() && ClientGeneralSettings.INSTANCE.getShowDebugLogHud();
   }

   public static final List resolveItems() {
      HudPanelEntry[] hudPanelEntrys = new HudPanelEntry[]{hudPanel, primaryHudPanel, secondaryHudPanel};
      return CollectionsKt.listOf(hudPanelEntrys);
   }

   public static final boolean isStateAlternate() {
      return NebulaClient.INSTANCE.isAlphaUser() && ClientGeneralSettings.INSTANCE.getShowPathfinderDebugHud();
   }

   public static final boolean isStateFallback() {
      return RotationDebugTracker.INSTANCE.isActive();
   }

   public final static class DebugTabContent {
      public static final DebugHudRegistry.DebugTabContent INSTANCE = new DebugHudRegistry.DebugTabContent();
      public static Function2 logsTabLambda = ComposableLambdaKt.composableLambdaInstance(-1229084422, false, ((kotlin.jvm.functions.Function2) (composer, number) -> DebugHudRegistry.DebugTabContent.renderLogsTab((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 pathfinderTabLambda = ComposableLambdaKt.composableLambdaInstance(593301924, false, ((kotlin.jvm.functions.Function2) (composer, number) -> DebugHudRegistry.DebugTabContent.renderRotationTab((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 rotationTabLambda = ComposableLambdaKt.composableLambdaInstance(-929453647, false, ((kotlin.jvm.functions.Function2) (composer, number) -> DebugHudRegistry.DebugTabContent.renderPathfinderTab((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderLogsTab(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            DebugLogsHudWidget.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getLogsTabLambda() {
         return logsTabLambda;
      }

      public static final Unit renderPathfinderTab(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            PathfinderDebugHud.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getPathfinderTabLambda() {
         return pathfinderTabLambda;
      }

      public static final Unit renderRotationTab(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            RotationDebugHud.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getRotationTabLambda() {
         return rotationTabLambda;
      }
   }

    public static final class PathfinderDebugHud {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderSection(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(-1971595053);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             MacroHudComponents.renderSection(
                "Pathfinder Debug", null, null, null, 0L, null, null, 0.0F, false, false, PathfinderDebugHud.PathfinderDebugContent.INSTANCE.getComposableLambda(), composer2, 805306422, 6, 508
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PathfinderDebugHud.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final Unit renderContent(int idx, Composer composer, int changed) {
          renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public final static class PathfinderDebugContent {
          public static final PathfinderDebugHud.PathfinderDebugContent INSTANCE = new PathfinderDebugHud.PathfinderDebugContent();
          public static Function3 composableLambda = ComposableLambdaKt.composableLambdaInstance(111290482, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> PathfinderDebugHud.PathfinderDebugContent.renderCurrentTick((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

          public final Function3 getComposableLambda() {
             return composableLambda;
          }

          @Composable
          @ComposableTarget(
             applier = "androidx.compose.ui.UiComposable"
          )
          public static final Unit renderCurrentTick(ColumnScope columnScope, Composer composer, int idx) {
             if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                MacroHudComponents.renderSectionPrimary("Current tick", String.valueOf(PathfinderSessionLogger.INSTANCE.getCount()), 0L, composer, 6, 4);
                MacroHudComponents.renderSectionPrimary("Current ID", PathfinderSessionLogger.INSTANCE.getTextPrimary(), 0L, composer, 6, 4);
                MacroHudComponents.renderSectionPrimary("Jumping", String.valueOf(MovementController.OverrideClientInput.Overrides.INSTANCE.isJump()), 0L, composer, 6, 4);
                MacroHudComponents.renderSectionPrimary("Sneaking", String.valueOf(MovementController.OverrideClientInput.Overrides.INSTANCE.isSneak()), 0L, composer, 6, 4);
             } else {
                composer.skipToGroupEnd();
             }

             return Unit.INSTANCE;
          }
       }
    }

    public static final class RotationDebugHud {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderSection(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(-641860627);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             MacroHudComponents.renderSection(
                "Rotation Debug", null, null, null, 0L, null, null, 0.0F, false, false, RotationDebugHud.RotationSpeedOverlay.INSTANCE.getFunction(), composer2, 805306422, 6, 508
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RotationDebugHud.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final Unit renderContent(int idx, Composer composer, int changed) {
          renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public final static class RotationSpeedOverlay {
          public static final RotationDebugHud.RotationSpeedOverlay INSTANCE = new RotationDebugHud.RotationSpeedOverlay();
          public static Function3 function = ComposableLambdaKt.composableLambdaInstance(1031992076, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RotationDebugHud.RotationSpeedOverlay.composeContent((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

          public final Function3 getFunction() {
             return function;
          }

          @Composable
          @ComposableTarget(
             applier = "androidx.compose.ui.UiComposable"
          )
          public static final Unit composeContent(ColumnScope columnScope, Composer composer, int idx) {
             if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                MacroHudComponents.renderSectionPrimary("Speed", RotationDebugTracker.INSTANCE.getState().getSpeedMultiplier() + "x", 0L, composer, 6, 4);
                MacroHudComponents.renderSectionPrimary("Target", RotationDebugTracker.INSTANCE.getState().getTargetType().name().toLowerCase(Locale.ROOT), 0L, composer, 6, 4);
                if (NebulaClient.INSTANCE.isDevUser()) {
                   composer.startReplaceGroup(-393054098);
                   String caller = RotationDebugTracker.INSTANCE.getState().getCaller();
                   if (caller == null) {
                      caller = "unknown";
                   }

                   MacroHudComponents.renderSectionPrimary("Caller", caller, 0L, composer, 6, 4);
                   composer.endReplaceGroup();
                } else {
                   composer.startReplaceGroup(700288278);
                   composer.endReplaceGroup();
                }
             } else {
                composer.skipToGroupEnd();
             }

             return Unit.INSTANCE;
          }
       }
    }
}
