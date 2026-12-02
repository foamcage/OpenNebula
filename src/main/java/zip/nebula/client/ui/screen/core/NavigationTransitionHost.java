package zip.nebula.client.ui.screen.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.AnimationSpecKt;
import androidx.compose.animation.core.CubicBezierEasing;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.compose.runtime.NavGraph;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
public final class NavigationTransitionHost {
   public static final CubicBezierEasing TRANSITION_EASING = new CubicBezierEasing(0.4F, 0.0F, 0.2F, 1.0F);

   public static final Unit renderContent(
      NavController navController,
      Modifier modifier,
      Function0 action,
      EnterTransition enterTransition,
      ExitTransition exitTransition,
      EnterTransition enterTransition2,
      ExitTransition exitTransition2,
      Function1 callback,
      int idx,
      int index,
      Composer composer,
      int changed
   ) {
      renderSection(navController, modifier, action, enterTransition, exitTransition, enterTransition2, exitTransition2, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   private static final String getText(androidx.compose.runtime.State state) {
      return (String)state.getValue();
   }

   public static final Unit renderContent(
      Modifier modifier,
      EnterTransition enterTransition,
      ExitTransition exitTransition,
      EnterTransition enterTransition2,
      ExitTransition exitTransition2,
      androidx.compose.runtime.State state,
      NavGraph navGraph,
      Composer composer2,
      int idx
   ) {
      if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
         byte sizeDp = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         boolean flag = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         String text = getText(state);
         Object obj = null;
         boolean matched = composer2.changed(enterTransition) | composer2.changed(exitTransition) | composer2.changed(enterTransition2) | composer2.changed(exitTransition2);
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (!matched && cachedValue != Composer.Companion.getEmpty()) {
            item = cachedValue;
         } else {
            Object item2 = null;
            String text2 = text;
            Function1 callback = animatedContentTransitionScope -> NavigationTransitionHost.resolveContentTransform(enterTransition, exitTransition, enterTransition2, exitTransition2, (androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
            text = text2;
            obj = item2;
            composer2.updateRememberedValue(callback);
            item = callback;
         }

         AnimatedContentKt.AnimatedContent(
            text,
            (Modifier)obj,
            (Function1)item,
            null,
            "navigation_animation",
            null,
            ((kotlin.jvm.functions.Function4)(ComposableLambdaKt.rememberComposableLambda(-1517478485, true, ((kotlin.jvm.functions.Function4) (animatedContentScope, str, composer, number) -> NavigationTransitionHost.renderContent(navGraph, (androidx.compose.animation.AnimatedContentScope) animatedContentScope, (java.lang.String) str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            1597440,
            42
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final String resolveText() {
      return "";
   }

   public static final ContentTransform resolveContentTransform(
      EnterTransition enterTransition, ExitTransition exitTransition, EnterTransition enterTransition2, ExitTransition exitTransition2, AnimatedContentTransitionScope animatedContentTransitionScope
   ) {
      return Objects.equals(animatedContentTransitionScope.getTargetState(), animatedContentTransitionScope.getInitialState())
         ? AnimatedContentKt.togetherWith(enterTransition, exitTransition)
         : AnimatedContentKt.togetherWith(enterTransition2, exitTransition2);
   }

   public static final void renderSection(
      NavController navController,
      Modifier modifier,
      Function0 action,
      EnterTransition enterTransition,
      ExitTransition exitTransition,
      EnterTransition enterTransition2,
      ExitTransition exitTransition2,
      Function1 callback,
      Composer composer2,
      int idx,
      int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(-298001125);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(navController) : composer2.changedInstance(navController)) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(modifier) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changedInstance(action) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= (defaultFlags & 8) == 0 && composer2.changed(enterTransition) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= (defaultFlags & 16) == 0 && composer2.changed(exitTransition) ? 16384 : 8192;
      }

      if ((idx & 196608) == 0) {
         index |= (defaultFlags & 32) == 0 && composer2.changed(enterTransition2) ? 131072 : 65536;
      }

      if ((idx & 1572864) == 0) {
         index |= (defaultFlags & 64) == 0 && composer2.changed(exitTransition2) ? 1048576 : 524288;
      }

      if ((idx & 12582912) == 0) {
         index |= composer2.changedInstance(callback) ? 8388608 : 4194304;
      }

      if (composer2.shouldExecute((index & 4793491) != 4793490, index & 1)) {
         composer2.startDefaults();
         if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
            composer2.skipToGroupEnd();
            if ((defaultFlags & 8) != 0) {
               index &= -7169;
            }

            if ((defaultFlags & 16) != 0) {
               index &= -57345;
            }

            if ((defaultFlags & 32) != 0) {
               index &= -458753;
            }

            if ((defaultFlags & 64) != 0) {
               index &= -3670017;
            }
         } else {
            if ((defaultFlags & 2) != 0) {
               modifier = Modifier.Companion;
            }

            if ((defaultFlags & 4) != 0) {
               Object remembered = ComposeStateUtils.remember(composer2, () -> (Function0) (NavigationTransitionHost::resolveText));

               action = (Function0)remembered;
            }

            if ((defaultFlags & 8) != 0) {
               enterTransition = ComposeInteraction.fadeIn(AnimationSpecKt.tween(400, 100, TRANSITION_EASING), 0.0F, 2)
                  .plus(ComposeUiReflectBridge.EnterExitTransitionKt_scaleIn_L8ZKh_E$default(AnimationSpecKt.tween(400, 100, TRANSITION_EASING), 0.95F, 0L, 4, null));
               index &= -7169;
            }

            if ((defaultFlags & 16) != 0) {
               exitTransition = ComposeInteraction.fadeOut(ComposeInteraction.tween(250, 0, TRANSITION_EASING, 2), 0.0F, 2)
                  .plus(
                     ComposeUiReflectBridge.EnterExitTransitionKt_scaleOut_L8ZKh_E$default(
                        ComposeInteraction.tween(250, 0, TRANSITION_EASING, 2), 0.98F, 0L, 4, null
                     )
                  );
               index &= -57345;
            }

            if ((defaultFlags & 32) != 0) {
               enterTransition2 = ComposeInteraction.fadeIn(AnimationSpecKt.tween(400, 100, TRANSITION_EASING), 0.0F, 2)
                  .plus(ComposeUiReflectBridge.EnterExitTransitionKt_scaleIn_L8ZKh_E$default(AnimationSpecKt.tween(400, 100, TRANSITION_EASING), 0.95F, 0L, 4, null));
               index &= -458753;
            }

            if ((defaultFlags & 64) != 0) {
               exitTransition2 = ComposeInteraction.fadeOut(ComposeInteraction.tween(250, 0, TRANSITION_EASING, 2), 0.0F, 2)
                  .plus(
                     ComposeUiReflectBridge.EnterExitTransitionKt_scaleOut_L8ZKh_E$default(
                        ComposeInteraction.tween(250, 0, TRANSITION_EASING, 2), 0.98F, 0L, 4, null
                     )
                  );
               index &= -3670017;
            }
         }

         composer2.endDefaults();
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (cachedValue == Composer.Companion.getEmpty()) {
            NavigationRouteBuilder navigationRouteBuilder = new NavigationRouteBuilder();
            callback.invoke(navigationRouteBuilder);
            NavGraph navGraph = navigationRouteBuilder.buildGraph();
            composer2.updateRememberedValue(navGraph);
            item = navGraph;
         } else {
            item = cachedValue;
         }

         NavGraph navGraph2 = (NavGraph)item;
         androidx.compose.runtime.State currentRoute = navController.getCurrentRoute();
         ProvidedValue[] providedValues = new ProvidedValue[]{
            LocalNavController.getCOMPOSITION_LOCAL().provides(navController), GuiNavigationLocals.getLOCAL_SEARCH_QUERY().provides(action.invoke())
         };
         final androidx.compose.ui.Modifier captured1 = modifier;
         final androidx.compose.animation.EnterTransition captured2 = enterTransition2;
         final androidx.compose.animation.ExitTransition captured3 = exitTransition2;
         final androidx.compose.animation.EnterTransition captured4 = enterTransition;
         final androidx.compose.animation.ExitTransition captured5 = exitTransition;
         CompositionLocalKt.CompositionLocalProvider(
            providedValues,
            ((kotlin.jvm.functions.Function2)(ComposableLambdaKt.rememberComposableLambda(
               705998939, true, ((kotlin.jvm.functions.Function2) (composer, number) -> NavigationTransitionHost.renderContent(captured1, captured2, captured3, captured4, captured5, currentRoute, navGraph2, (androidx.compose.runtime.Composer) composer, KotlinReflectBridge.unboxInt(number))), composer2, 54
            ))),
            composer2,
            48
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured6 = modifier;
         final kotlin.jvm.functions.Function0 captured7 = action;
         final androidx.compose.animation.EnterTransition captured8 = enterTransition;
         final androidx.compose.animation.ExitTransition captured9 = exitTransition;
         final androidx.compose.animation.EnterTransition captured10 = enterTransition2;
         final androidx.compose.animation.ExitTransition captured11 = exitTransition2;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NavigationTransitionHost.renderContent(navController, captured6, captured7, captured8, captured9, captured10, captured11, callback, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderContent(NavGraph navGraph, AnimatedContentScope animatedContentScope, String str, Composer composer, int idx) {
      int index = idx;
      if ((idx & 48) == 0) {
         index = idx | (composer.changed(str) ? 32 : 16);
      }

      if (composer.shouldExecute((index & 145) != 144, index & 1)) {
         Function2 destination = navGraph.getDestination(str);
         Unit unit;
         if (destination == null) {
            composer.startReplaceGroup(1624261902);
            composer.endReplaceGroup();
            unit = null;
         } else {
            composer.startReplaceGroup(1992058195);
            destination.invoke(composer, 0);
            composer.endReplaceGroup();
            unit = Unit.INSTANCE;
         }

         if (unit == null) {
            composer.startReplaceGroup(1992058577);
            byte sizeDp = 0;
            Modifier Companion = Modifier.Companion;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            composer.endNode();
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(1992057461);
            composer.endReplaceGroup();
         }
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }
}
