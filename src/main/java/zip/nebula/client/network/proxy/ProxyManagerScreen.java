package zip.nebula.client.network.proxy;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.EasingFunctionsKt;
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
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.screen.settings.NebulaMenuBackground;
import zip.nebula.client.ui.screen.settings.ProxyManagerPanel;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
public final class ProxyManagerScreen extends ComposeScreen {
   public static final ProxyManagerScreen INSTANCE = new ProxyManagerScreen();
   public static Screen parentScreen;

   public ProxyManagerScreen() {
      super("Proxy Manager", false);
   }

   public final void openParentScreen(Screen screen) {
      parentScreen = screen;
      MinecraftAccessor.getInstance().gui.setScreen(this);
   }

   public static void invokeWithDefaults(ProxyManagerScreen proxyManagerScreen, Screen screen, int idx, Object obj) {
      if ((idx & 1) != 0) {
         screen = null;
      }

      proxyManagerScreen.openParentScreen(screen);
   }

   @Override
   public void renderBackground(GuiGraphicsExtractor graphics) {
      NebulaMenuBackground.invokeWithDefaults(NebulaMenuBackground.INSTANCE, graphics, false, 2, null);
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(807688918);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         NebulaTheme.provideTheme(null, null, null, ProxyManagerScreen.OverlayContent.INSTANCE.getRootContentLambda(), composer2, 3072, 7);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerScreen.renderContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Override
   public void onClose() {
      ProxyStore.INSTANCE.updateStateSecondary();
      Screen screen = parentScreen;
      parentScreen = null;
      if (screen != null) {
         MinecraftAccessor.getInstance().gui.setScreen(screen);
      } else {
         super.onClose();
      }
   }

   public static final Unit renderContent(ProxyManagerScreen proxyManagerScreen, int idx, Composer composer, int changed) {
      proxyManagerScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public final static class OverlayContent {
      public static final ProxyManagerScreen.OverlayContent INSTANCE = new ProxyManagerScreen.OverlayContent();
      public static Function2 rootContentLambda = ComposableLambdaKt.composableLambdaInstance(-1815546278, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerScreen.OverlayContent.renderRootOverlay((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getRootContentLambda() {
         return rootContentLambda;
      }

      private static final MutableTransitionState readVisibilityState(androidx.compose.runtime.State state) {
         return (MutableTransitionState)state.getValue();
      }

      public static final int computeSlideInOffset(int idx) {
         return idx / 21;
      }

      public static final Unit closeProxyManager() {
         ProxyManagerScreen.INSTANCE.onClose();
         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderAnimatedModal(androidx.compose.runtime.State state, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            composer.startMovableGroup(-203241082, readVisibilityState(state));
            Object remembered = ComposeStateUtils.remember(composer, () -> (Function0) (ProxyManagerScreen.OverlayContent::closeProxyManager));

            ProxyManagerPanel.renderPanelSecondary((Function0)remembered, composer, 6);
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
      public static final Unit renderRootOverlay(Composer composer2, int idx) {
         if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
            androidx.compose.runtime.State transitionState = ProxyManagerScreen.INSTANCE.getTransitionState();
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp = 54;
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            MutableTransitionState mutableTransitionState = readVisibilityState(transitionState);
            Object obj = null;
            EnterTransition enterTransition = ComposeInteraction.fadeIn(ComposeInteraction.tween(250, 0, EasingFunctionsKt.getEaseOut(), 2), 0.0F, 2);
            Object item = null;
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (cachedValue == Composer.Companion.getEmpty()) {
               Object item3 = null;
               EnterTransition enterTransition2 = enterTransition;
               Object item4 = null;
               MutableTransitionState mutableTransitionState2 = mutableTransitionState;
               Function1 callback = number -> ProxyManagerScreen.OverlayContent.computeSlideInOffset(KotlinReflectBridge.unboxInt(number));
               mutableTransitionState = mutableTransitionState2;
               obj = item4;
               enterTransition = enterTransition2;
               item = item3;
               composer2.updateRememberedValue(callback);
               item2 = callback;
            } else {
               item2 = cachedValue;
            }

            AnimatedVisibilityKt.AnimatedVisibility(
               mutableTransitionState,
               (Modifier)obj,
               enterTransition.plus(ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default((FiniteAnimationSpec)item, (Function1)item2, 1, null)),
               ExitTransition.Companion.getNone(),
               null,
               ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-1439316040, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> ProxyManagerScreen.OverlayContent.renderAnimatedModal(transitionState, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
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
