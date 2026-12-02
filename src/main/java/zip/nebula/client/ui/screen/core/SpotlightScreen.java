package zip.nebula.client.ui.screen.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Unit;
import zip.nebula.client.ui.theme.NebulaTheme;

import zip.nebula.client.ui.screen.dashboard.MacroDashboardPanel;
public final class SpotlightScreen extends ComposeScreen {
   public static final SpotlightScreen INSTANCE = new SpotlightScreen();

   public SpotlightScreen() {
      super("spotlight", false);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1100729699);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         NebulaTheme.provideTheme(null, null, null, SpotlightScreenContent.INSTANCE.getSpotlightScreenLambda(), composer2, 3072, 7);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SpotlightScreen.composeContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit composeContent(SpotlightScreen spotlightScreen, int idx, Composer composer, int changed) {
      spotlightScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

    public static final class SpotlightScreenContent {
       public static final SpotlightScreenContent INSTANCE = new SpotlightScreenContent();
       public static Function2 spotlightScreenLambda = ComposableLambdaKt.composableLambdaInstance(1800077799, false, ((kotlin.jvm.functions.Function2) (composer, number) -> SpotlightScreenContent.renderSpotlightOverlay((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

       public final Function2 getSpotlightScreenLambda() {
          return spotlightScreenLambda;
       }

       private static final MutableTransitionState readTransitionState(androidx.compose.runtime.State state) {
          return (MutableTransitionState)state.getValue();
       }

       public static final int computeSlideInOffset(int idx) {
          return idx / 10;
       }

       public static final Unit dismissSpotlightScreen() {
          MinecraftAccessor.getInstance().gui.setScreen(null);
          return Unit.INSTANCE;
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderSpotlightBody(androidx.compose.runtime.State state, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
             Alignment center = Alignment.Companion.getCenter();
             byte sizeDp = 54;
             boolean flag = false;
             MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
             ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
             composer.startMovableGroup(2056072786, readTransitionState(state));
             Object remembered = ComposeStateUtils.remember(composer, () -> (Function0) (SpotlightScreenContent::dismissSpotlightScreen));

             MacroDashboardPanel.renderPanel((Function0)remembered, composer, 6, 0);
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
       public static final Unit renderSpotlightOverlay(Composer composer2, int idx) {
          if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
             androidx.compose.runtime.State transitionState = SpotlightScreen.INSTANCE.getTransitionState();
             Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorTransparent(), null, 2);
             Alignment center = Alignment.Companion.getCenter();
             byte sizeDp = 54;
             boolean flag = false;
             MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
             ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
             MutableTransitionState mutableTransitionState = readTransitionState(transitionState);
             Object obj = null;
             EnterTransition enterTransition = ComposeInteraction.fadeIn(ComposeInteraction.tween(220, 90, null, 4), 0.0F, 2);
             FiniteAnimationSpec finiteAnimationSpec = ComposeInteraction.tween(220, 90, null, 4);
             Object cachedValue = composer2.rememberedValue();
             Object item;
             if (cachedValue == Composer.Companion.getEmpty()) {
                FiniteAnimationSpec finiteAnimationSpec2 = finiteAnimationSpec;
                EnterTransition enterTransition2 = enterTransition;
                Object item2 = null;
                MutableTransitionState mutableTransitionState2 = mutableTransitionState;
                Function1 callback = number -> SpotlightScreenContent.computeSlideInOffset(KotlinReflectBridge.unboxInt(number));
                mutableTransitionState = mutableTransitionState2;
                obj = item2;
                enterTransition = enterTransition2;
                finiteAnimationSpec = finiteAnimationSpec2;
                composer2.updateRememberedValue(callback);
                item = callback;
             } else {
                item = cachedValue;
             }

             AnimatedVisibilityKt.AnimatedVisibility(
                mutableTransitionState,
                (Modifier)obj,
                enterTransition.plus(EnterExitTransitionKt.slideInVertically(finiteAnimationSpec, (Function1)item)),
                ExitTransition.Companion.getNone(),
                null,
                ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-752742715, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> SpotlightScreenContent.renderSpotlightBody(transitionState, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
                composer2,
                196608 | MutableTransitionState.$stable,
                18
             );
             composer2.endNode();
          } else {
             composer2.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }
    }
}
