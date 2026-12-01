package zip.nebula.client.feature.dungeonutils.room;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.Dp;
import kotlin.Unit;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoor;
import zip.nebula.client.feature.dungeonutils.map.DungeonMapHudRenderer;
import zip.nebula.client.feature.dungeonutils.secret.RoomEtherwarpFeature;
public final class DungeonRoomSelectorScreen extends ComposeScreen {
   public static final DungeonRoomSelectorScreen INSTANCE = new DungeonRoomSelectorScreen();

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1073971229);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         NebulaTheme.provideTheme(null, null, null, DungeonRoomSelectorScreen.SelectorContent.INSTANCE.getSecondaryComposableContent(), composer2, 3072, 7);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonRoomSelectorScreen.renderPanel(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public DungeonRoomSelectorScreen() {
      super("dungeon-room-selector", false);
   }

   public static final Unit renderPanel(DungeonRoomSelectorScreen dungeonRoomSelectorScreen, int idx, Composer composer, int changed) {
      dungeonRoomSelectorScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public final static class SelectorContent {
      public static final DungeonRoomSelectorScreen.SelectorContent INSTANCE = new DungeonRoomSelectorScreen.SelectorContent();
      public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(-91540547, false, ((kotlin.jvm.functions.Function3) (boxWithConstraintsScope, composer, number) -> DungeonRoomSelectorScreen.SelectorContent.renderPanel((androidx.compose.foundation.layout.BoxWithConstraintsScope) boxWithConstraintsScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 secondaryComposableContent = ComposableLambdaKt.composableLambdaInstance(-857191833, false, ((kotlin.jvm.functions.Function2) (composer, number) -> DungeonRoomSelectorScreen.SelectorContent.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getSecondaryComposableContent() {
         return secondaryComposableContent;
      }

      public static final Unit resolveEntry(DungeonRoomNameUtil dungeonRoomNameUtil, boolean flag) {
         if (RoomEtherwarpFeature.INSTANCE.isEtherwarpReadySecondary()) {
            DungeonRoomTravelController.INSTANCE.updateSecondaryActive(dungeonRoomNameUtil, flag);
         } else {
            NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, null);
            RoomEtherwarpFeature.INSTANCE.updateRoomEtherwarp(dungeonRoomNameUtil, flag);
         }

         return Unit.INSTANCE;
      }

      public static final Unit resolveEntry(DungeonDoor dungeonDoor) {
         NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, null);
         RoomEtherwarpFeature.INSTANCE.setRoomEtherwarp(dungeonDoor);
         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderPanel(BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int idx) {
         int index = idx;
         if ((idx & 6) == 0) {
            index = idx | (composer.changed(boxWithConstraintsScope) ? 4 : 2);
         }

         if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            float amount = ComposeUnits.dpUnbox((Dp)ComparisonsKt.minOf(
                  ComposeUnits.dpBox(ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxWithConstraintsScope)),
                  ComposeUnits.dpBox(ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(boxWithConstraintsScope))
               ));
            float amount2 = 0.65F;
            boolean flag = false;
            float dpSize = ComposeUnits.dp(amount * amount2 + 0.0F);
            Modifier modifier = ComposeLayout.size(Modifier.Companion, dpSize);
            byte sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            int index2 = 112 & sizeDp << 3;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            composer.startMovableGroup(773534523, DungeonRoomSelectorScreen.INSTANCE.getTransitionState().getValue());
            Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function2) (dungeonRoomNameUtil, boolVal) -> DungeonRoomSelectorScreen.SelectorContent.resolveEntry((DungeonRoomNameUtil) dungeonRoomNameUtil, ((java.lang.Boolean) boolVal).booleanValue())));

            remembered = (Function2)remembered;
            Object remembered2 = ComposeStateUtils.remember(composer, () -> (Function1) (dungeonDoor -> DungeonRoomSelectorScreen.SelectorContent.resolveEntry((DungeonDoor) dungeonDoor)));

            DungeonMapHudRenderer.renderPanel(modifier3, (Function2)remembered, (Function1)remembered2, composer, 438, 0);
            composer.endMovableGroup();
            composer.endNode();
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            BoxWithConstraintsKt.BoxWithConstraints(
               ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
               Alignment.Companion.getCenter(),
               false,
               composableContent,
               composer,
               3126,
               4
            );
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
