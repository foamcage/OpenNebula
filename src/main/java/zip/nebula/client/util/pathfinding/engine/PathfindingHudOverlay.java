package zip.nebula.client.util.pathfinding.engine;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
public final class PathfindingHudOverlay {
   private static final String formatFinishingWalk(NativePathfinderBridge.WalkIndexStatus walkIndexStatus) {
      String str = walkIndexStatus.hasWalkIndex() && walkIndexStatus.isWalkIndexMatchesPlayer() ? (!walkIndexStatus.isComponentsReady() ? "Finishing walk index" : "Walk index ready") : "Building walk index";
      String text = walkIndexStatus.isRoadmapBuilt()
         ? ", roadmap ready"
         : (walkIndexStatus.getRoadmapTotalRows() > 0 ? ", roadmap " + walkIndexStatus.getRoadmapRowsBuilt() * 100 / walkIndexStatus.getRoadmapTotalRows() + "%" : "");
      return str + text;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderPathfinding(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-981063021);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
         Object obj = composer2.consume(local_hud_edit_mode);
         boolean flag = (Boolean)obj;
         HudResizeLayout.hudResizeContainer(
            null, null, ComposableLambdaKt.rememberComposableLambda(-689077765, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> PathfindingHudOverlay.renderPathfinding(flag, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PathfindingHudOverlay.renderPathfinding(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final float resolveUiState(androidx.compose.runtime.State state) {
      return ((Number)state.getValue()).floatValue();
   }

   public static final int resolvePathfindingHud(int idx) {
      return -idx / 3;
   }

   public static final int resolvePathfindingHudNow(int idx) {
      return -idx / 3;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderPathfinding(boolean flag, androidx.compose.runtime.State state, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 12;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         sizeDp = 8;
         Modifier modifier = ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float)sizeDp));
         Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp2 = 10;
         HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
         Horizontal horizontal = horizontalOrVertical;
         short mask = 438;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         Painter painter = ComposeImageResources.rememberIconPainter("earth", composer, 6);
         long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
         Companion = Modifier.Companion;
         byte sizeDp3 = 20;
         Modifier modifier3 = ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp3));
         ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "World Caching", modifier3, color, composer, 432 | Painter.$stable, 0);
         byte sizeDp4 = 4;
         androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp4));
         sizeDp3 = 48;
         Modifier Companion2 = Modifier.Companion;
         androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, Companion2);
         String str = "Caching " + (flag ? "Hub" : WorldCachingHudFeature.INSTANCE.getText());
         TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
         long sp = TextUnitKt.getSp(11);
         long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudTextPrimary(composer, 6), 0.7F);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str, null, color2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050
         );
         Companion = Modifier.Companion;
         byte sizeDp5 = 120;
         Companion = ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp5));
         byte sizeDp6 = 4;
         Companion = ComposeLayout.height(Companion, ComposeUnits.dp((float)sizeDp6));
         byte sizeDp7 = 8;
         Modifier modifier5 = ComposeGraphics.backgroundDefault(ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp7))), ThemeColors.INSTANCE.progressTrack(composer, 6), null, 2);
         byte sizeDp8 = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         boolean matched = false;
         MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier5);
         Companion = ComposeLayout.fillMaxHeight(Modifier.Companion, 0.0F, 1);
         byte sizeDp9 = 120;
         float dpSize2 = ComposeUnits.dp((float)sizeDp9);
         float amount = resolveUiState(state);
         Companion = ComposeLayout.width(Companion, ComposeUnits.dp(dpSize2 * amount + 0.0F));
         sizeDp9 = 8;
         BoxKt.Box(
            ComposeGraphics.backgroundDefault(ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp9))), ThemeColors.INSTANCE.primary(composer, 6), null, 2),
            composer,
            0
         );
         composer.endNode();
         String text;
         if (flag) {
            text = "Walk index ready";
         } else {
            NativePathfinderBridge.WalkIndexStatus component = WorldCachingHudFeature.INSTANCE.getComponent();
            if (component != null) {
               NativePathfinderBridge.WalkIndexStatus walkIndexStatus = component;
               text = formatFinishingWalk(walkIndexStatus);
            } else {
               text = null;
            }
         }

         str = text;
         if (str != null) {
            composer.startReplaceGroup(973993775);
            TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp2 = TextUnitKt.getSp(9);
            long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudTextPrimary(composer, 6), 0.5F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               str, null, color3, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style2, composer, 24576, 0, 131050
            );
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(974290569);
            composer.endReplaceGroup();
         }

         composer.endNode();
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
   public static final Unit renderPathfinding(
      MutableTransitionState mutableTransitionState, boolean flag, androidx.compose.runtime.State state, BoxScope boxScope, Composer composer2, int idx
   ) {
      if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
         MutableTransitionState mutableTransitionState2 = mutableTransitionState;
         Object obj = null;
         EnterTransition enterTransition = ComposeInteraction.fadeIn(ComposeInteraction.tween(300, 0, null, 6), 0.0F, 2);
         FiniteAnimationSpec finiteAnimationSpec = ComposeInteraction.tween(400, 0, EasingKt.getFastOutSlowInEasing(), 2);
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (cachedValue == Composer.Companion.getEmpty()) {
            FiniteAnimationSpec finiteAnimationSpec2 = finiteAnimationSpec;
            EnterTransition enterTransition2 = enterTransition;
            Object item2 = null;
            Function1 callback = number -> PathfindingHudOverlay.resolvePathfindingHud(KotlinReflectBridge.unboxInt(number));
            mutableTransitionState2 = mutableTransitionState;
            obj = item2;
            enterTransition = enterTransition2;
            finiteAnimationSpec = finiteAnimationSpec2;
            composer2.updateRememberedValue(callback);
            item = callback;
         } else {
            item = cachedValue;
         }

         enterTransition = enterTransition.plus(EnterExitTransitionKt.slideInHorizontally(finiteAnimationSpec, (Function1)item));
         ExitTransition exitTransition = ComposeInteraction.fadeOut(ComposeInteraction.tween(300, 0, null, 6), 0.0F, 2);
         item = ComposeInteraction.tween(400, 0, EasingKt.getFastOutSlowInEasing(), 2);
         Object remembered = ComposeStateUtils.remember(composer2, () -> (Function1) (number -> PathfindingHudOverlay.resolvePathfindingHudNow(KotlinReflectBridge.unboxInt(number))));

         AnimatedVisibilityKt.AnimatedVisibility(
            mutableTransitionState2,
            (Modifier)obj,
            enterTransition,
            exitTransition.plus(EnterExitTransitionKt.slideOutHorizontally((FiniteAnimationSpec)item, (Function1)remembered)),
            null,
            ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-325012833, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> PathfindingHudOverlay.renderPathfinding(flag, state, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            196608 | MutableTransitionState.$stable,
            18
         );
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderPathfinding(boolean flag, BoxScope boxScope2, Composer composer2, int idx) {
      if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
         androidx.compose.runtime.State state = AnimateAsStateKt.animateFloatAsState(
            flag ? 0.6F : WorldCachingHudFeature.INSTANCE.getShowHudNow(),
            ComposeInteraction.tween(400, 0, EasingKt.getFastOutSlowInEasing(), 2),
            0.0F,
            "caching_progress",
            null,
            composer2,
            3072,
            20
         );
         Object remembered = ComposeStateUtils.remember(composer2, () -> new MutableTransitionState(false));

         MutableTransitionState mutableTransitionState2 = (MutableTransitionState)remembered;
         mutableTransitionState2.setTargetState(WorldCachingHudFeature.INSTANCE.shouldShowHud() || flag);
         MacroHudComponents.renderSection(
            null,
            0.0F,
            0.0F,
            ComposableLambdaKt.rememberComposableLambda(-594303033, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> PathfindingHudOverlay.renderPathfinding(mutableTransitionState2, flag, state, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            3072,
            7
         );
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderPathfinding(int idx, Composer composer, int changed) {
      renderPathfinding(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }
}
