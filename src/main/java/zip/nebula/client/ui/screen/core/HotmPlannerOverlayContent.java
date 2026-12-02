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
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.reflect.KFunction;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.hotm.HotmPlannerScreen;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.screen.ClientGuiScreen;
public final class HotmPlannerOverlayContent {
   public static final HotmPlannerOverlayContent INSTANCE = new HotmPlannerOverlayContent();
   public static Function2 overlayContentLambda = ComposableLambdaKt.composableLambdaInstance(1880101287, false, ((kotlin.jvm.functions.Function2) (composer, number) -> HotmPlannerOverlayContent.renderOverlayRoot((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

   public final Function2 getOverlayContentLambda() {
      return overlayContentLambda;
   }

   private static final MutableTransitionState readTransitionState(androidx.compose.runtime.State state) {
      return (MutableTransitionState)state.getValue();
   }

   private static final HotmPlannerConfig readCustomPlan(androidx.compose.runtime.State state) {
      return (HotmPlannerConfig)state.getValue();
   }

   public static final int computeSlideOffset(int idx) {
      return idx / 12;
   }

   public static final Unit returnToClientGui() {
      MinecraftAccessor.getInstance().gui.setScreen(ClientGuiScreen.INSTANCE);
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderAnimatedPlanEditor(HotmPlanSettingState hotmPlanSettingState, androidx.compose.runtime.State state, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         composer.startMovableGroup(1096267364, HotmPlannerScreen.getCounterState().getIntValue());
         HotmPlannerConfig hotmPlannerConfig = readCustomPlan(state);
         boolean flag = composer.changedInstance(hotmPlanSettingState);
         Object obj = composer.rememberedValue();
         Object item;
         if (!flag && obj != Composer.Companion.getEmpty()) {
            item = obj;
         } else {
            HotmPlannerConfig hotmPlannerConfig2 = hotmPlannerConfig;
            item = ((kotlin.jvm.functions.Function1) (_a0) -> { ((HotmPlanSettingState)(hotmPlanSettingState)).updateValue(((zip.nebula.client.feature.mining.hotm.HotmPlannerConfig) _a0)); return kotlin.Unit.INSTANCE; });
            hotmPlannerConfig = hotmPlannerConfig2;
            Object kFunction = item;
            composer.updateRememberedValue(kFunction);
            item = kFunction;
         }

         item = (Function1)item;
         flag = composer.changedInstance(hotmPlanSettingState);
         Object remembered = ComposeStateUtils.remember(composer, flag, () -> ((kotlin.jvm.functions.Function1) objVal -> { ((HotmPlanSettingState)hotmPlanSettingState).updateValue(((HotmPlannerConfig)objVal)); return kotlin.Unit.INSTANCE; }));

         remembered = (Function1)remembered;
         flag = false;
         Object remembered2 = ComposeStateUtils.remember(composer, () -> (Function0) (HotmPlannerOverlayContent::returnToClientGui));

         HotmTreePlannerView.renderSectionEntry(hotmPlannerConfig, (Function1)item, (Function1)remembered, (Function0)remembered2, composer, 3072 | HotmPlannerConfig.COMPOSE_STABILITY);
         composer.endMovableGroup();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderOverlayRoot(Composer composer2, int idx) {
      if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
         androidx.compose.runtime.State transitionState = HotmPlannerScreen.INSTANCE.getTransitionState();
         HotmPlanSettingState value = (HotmPlanSettingState)HotmPlannerScreen.getUiState().getValue();
         if (value == null) {
            return Unit.INSTANCE;
         }

         HotmPlanSettingState hotmPlanSettingState = value;
         androidx.compose.runtime.State state = hotmPlanSettingState.observeAsState(composer2, HotmPlanSettingState.COMPOSE_STABILITY);
         Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
         Alignment center = Alignment.Companion.getCenter();
         byte sizeDp = 54;
         boolean flag = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
         MutableTransitionState mutableTransitionState = readTransitionState(transitionState);
         EnterTransition enterTransition = ComposeInteraction.fadeIn(ComposeInteraction.tween(220, 90, null, 4), 0.0F, 2);
         FiniteAnimationSpec finiteAnimationSpec = ComposeInteraction.tween(220, 90, null, 4);
         Object remembered = ComposeStateUtils.remember(composer2, () -> (Function1) (number -> HotmPlannerOverlayContent.computeSlideOffset(KotlinReflectBridge.unboxInt(number))));

         EnterTransition enterTransition3 = enterTransition.plus(EnterExitTransitionKt.slideInVertically(finiteAnimationSpec, (Function1)remembered));
         ExitTransition none = ExitTransition.Companion.getNone();
         AnimatedVisibilityKt.AnimatedVisibility(
            mutableTransitionState,
            modifier3,
            enterTransition3,
            none,
            null,
            ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-910590075, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> HotmPlannerOverlayContent.renderAnimatedPlanEditor(hotmPlanSettingState, state, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            196656 | MutableTransitionState.$stable,
            16
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }


}
