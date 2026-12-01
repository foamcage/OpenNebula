package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.screen.AltMainMenuScreen;
public final class AltMainMenuContent {
   public static final AltMainMenuContent INSTANCE = new AltMainMenuContent();
   public static Function3 animatedMenuBody = ComposableLambdaKt.composableLambdaInstance(-2110516417, false, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> AltMainMenuContent.renderMenuButtons((androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
   public static Function2 rootContent = ComposableLambdaKt.composableLambdaInstance(1563139687, false, ((kotlin.jvm.functions.Function2) (composer, number) -> AltMainMenuContent.renderRootContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

   public static final Unit renderRootContent(Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         androidx.compose.runtime.State transitionState = AltMainMenuScreen.INSTANCE.getTransitionState();
         AnimatedVisibilityKt.AnimatedVisibility(
            readTransitionState(transitionState),
            null,
            ComposeInteraction.fadeIn(null, 0.0F, 3),
            null,
            null,
            animatedMenuBody,
            composer,
            196992 | MutableTransitionState.$stable,
            26
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public final Function2 getRootContent() {
      return rootContent;
   }

   public static final Unit onOptionsClick() {
      AltMainMenuScreen.invokeOpenOptions(AltMainMenuScreen.INSTANCE);
      return Unit.INSTANCE;
   }

   public static final Unit renderMenuButtons(AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Object obj = composer.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            Function0 action = AltMainMenuContent::onSingleplayerClick;
            composer.updateRememberedValue(action);
            item = action;
         } else {
            item = obj;
         }

         item = (Function0)item;
         obj = composer.rememberedValue();
         Object item2;
         if (obj == Composer.Companion.getEmpty()) {
            Function0 action2 = (Function0)item;
            item2 = ((kotlin.jvm.functions.Function0) AltMainMenuContent::onMultiplayerClick);
            item = action2;
            Function0 action3 = (Function0)item2;
            composer.updateRememberedValue(action3);
            item2 = action3;
         } else {
            item2 = obj;
         }

         item2 = (Function0)item2;
         obj = composer.rememberedValue();
         Object item3;
         if (obj == Composer.Companion.getEmpty()) {
            Function0 action4 = (Function0)item2;
            Function0 action5 = (Function0)item;
            Function0 action6 = AltMainMenuContent::onOptionsClick;
            item = action5;
            item2 = action4;
            composer.updateRememberedValue(action6);
            item3 = action6;
         } else {
            item3 = obj;
         }

         item3 = (Function0)item3;
         obj = composer.rememberedValue();
         Object item4;
         if (obj == Composer.Companion.getEmpty()) {
            Function0 action7 = (Function0)item3;
            Function0 action8 = (Function0)item2;
            Function0 action9 = (Function0)item;
            Function0 action10 = AltMainMenuContent::onQuitClick;
            item = action9;
            item2 = action8;
            item3 = action7;
            composer.updateRememberedValue(action10);
            item4 = action10;
         } else {
            item4 = obj;
         }

         item4 = (Function0)item4;
         obj = composer.rememberedValue();
         Object item5;
         if (obj == Composer.Companion.getEmpty()) {
            Function0 action11 = (Function0)item4;
            Function0 action12 = (Function0)item3;
            Function0 action13 = (Function0)item2;
            Function0 action14 = (Function0)item;
            Function0 action15 = AltMainMenuContent::onRealmsClick;
            item = action14;
            item2 = action13;
            item3 = action12;
            item4 = action11;
            composer.updateRememberedValue(action15);
            item5 = action15;
         } else {
            item5 = obj;
         }

         item5 = (Function0)item5;
         obj = composer.rememberedValue();
         Object item6;
         if (obj == Composer.Companion.getEmpty()) {
            Function0 action16 = (Function0)item5;
            Function0 action17 = (Function0)item4;
            Function0 action18 = (Function0)item3;
            Function0 action19 = (Function0)item2;
            Function0 action20 = (Function0)item;
            Function0 action21 = AltMainMenuContent::onAccessibilityClick;
            item = action20;
            item2 = action19;
            item3 = action18;
            item4 = action17;
            item5 = action16;
            composer.updateRememberedValue(action21);
            item6 = action21;
         } else {
            item6 = obj;
         }

         item6 = (Function0)item6;
         Object remembered = ComposeStateUtils.remember(composer, () -> (Function0) (AltMainMenuContent::onLanguageClick));

         remembered = (Function0)remembered;
         Object remembered2 = ComposeStateUtils.remember(composer, () -> (Function0) (AltMainMenuContent::onModsClick));

         remembered2 = (Function0)remembered2;
         Object remembered3 = ComposeStateUtils.remember(composer, () -> (Function0) (AltMainMenuContent::onProxyManagerClick));

         MainMenuOverlayUi.renderSectionPrimary(
            (Function0)item,
            (Function0)item2,
            (Function0)item3,
            (Function0)item4,
            (Function0)item5,
            (Function0)item6,
            (Function0)remembered,
            (Function0)remembered2,
            (Function0)remembered3,
            null,
            composer,
            115043766,
            512
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit onRealmsClick() {
      AltMainMenuScreen.invokeOpenRealms(AltMainMenuScreen.INSTANCE);
      return Unit.INSTANCE;
   }

   public static final Unit onSingleplayerClick() {
      AltMainMenuScreen.invokeOpenSingleplayer(AltMainMenuScreen.INSTANCE);
      return Unit.INSTANCE;
   }

   public static final Unit onAccessibilityClick() {
      AltMainMenuScreen.invokeOpenAccessibility(AltMainMenuScreen.INSTANCE);
      return Unit.INSTANCE;
   }

   private static final MutableTransitionState readTransitionState(androidx.compose.runtime.State state) {
      return (MutableTransitionState)state.getValue();
   }

   public static final Unit onProxyManagerClick() {
      AltMainMenuScreen.invokeOpenProxyManager(AltMainMenuScreen.INSTANCE);
      return Unit.INSTANCE;
   }

   public static final Unit onLanguageClick() {
      AltMainMenuScreen.invokeOpenLanguage(AltMainMenuScreen.INSTANCE);
      return Unit.INSTANCE;
   }

   public static final Unit onModsClick() {
      AltMainMenuScreen.invokeOpenMods(AltMainMenuScreen.INSTANCE);
      return Unit.INSTANCE;
   }

   public static final Unit onQuitClick() {
      AltMainMenuScreen.getMinecraftClient(AltMainMenuScreen.INSTANCE).stop();
      return Unit.INSTANCE;
   }

   public static final Unit onMultiplayerClick() {
      AltMainMenuScreen.invokeOpenMultiplayer(AltMainMenuScreen.INSTANCE);
      return Unit.INSTANCE;
   }
}
