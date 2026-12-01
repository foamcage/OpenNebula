package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.animation.core.TransitionState;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.time.Instant;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import zip.nebula.client.feature.failsafes.reaction.BanwaveHandlerFeature;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.widget.surface.BreakScreenCardUi;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class BanwaveBreakScreen extends ComposeScreen {
   public static final BanwaveBreakScreen INSTANCE = new BanwaveBreakScreen();

   public BanwaveBreakScreen() {
      super("banwave-break-screen", true);
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(290614883);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         BanwaveHandlerFeature.BreakState breakState = BanwaveHandlerFeature.INSTANCE.getBreakState();
         if (breakState == null) {
            composer2.startReplaceGroup(-945985462);
            Unit unit = Unit.INSTANCE;
            Object remembered = ComposeStateUtils.remember(composer2, () -> new BanwaveBreakScreen.AsyncFetchCoroutine(null));

            EffectsKt.LaunchedEffect(unit, (Function2)remembered, composer2, 6);
            composer2.endReplaceGroup();
            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> BanwaveBreakScreen.renderBanwaveBreak(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         composer2.startReplaceGroup(-945811521);
         composer2.endReplaceGroup();
         NebulaTheme.provideTheme(
            null, null, null, ComposableLambdaKt.rememberComposableLambda(-983368473, true, ((kotlin.jvm.functions.Function2) (composer, number) -> BanwaveBreakScreen.renderBanwaveBreak(breakState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3072, 7
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
      if (scopeUpdateScope2 != null) {
         scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> BanwaveBreakScreen.renderBanwaveBreakNow(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private void scheduleBreakScreen() {
      MinecraftAccessor.getInstance().schedule(((Runnable) BanwaveBreakScreen::updateBreakScreenSafe));
   }

   public static final Unit renderBanwaveBreak(BanwaveBreakScreen banwaveBreakScreen, int idx, Composer composer, int changed) {
      banwaveBreakScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit updateBreakScreen() {
      INSTANCE.scheduleBreakScreen();
      return Unit.INSTANCE;
   }

   public static final Unit updateBreakScreenNow() {
      BanwaveHandlerFeature.INSTANCE.updateActionCached();
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderBanwaveBreak(BanwaveHandlerFeature.BreakState breakState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         String str = "Banwave Break";
         String text = breakState.getMacroName() + " will resume automatically";
         Instant endTime = breakState.getEndTime();
         long totalSeconds = breakState.getTotalSeconds();
         ServerData serverEntry = breakState.getServerEntry();
         String text2 = serverEntry != null ? serverEntry.ip : null;
         TransitionState value = (TransitionState)INSTANCE.getTransitionState().getValue();
         String text3 = "Stop Macro";
         Object obj = composer.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            String text4 = "Stop Macro";
            TransitionState transitionState = value;
            String text5 = text2;
            long val = totalSeconds;
            Instant instant = endTime;
            String text6 = text;
            String text7 = "Banwave Break";
            Function0 action = BanwaveBreakScreen::updateBreakScreen;
            str = text7;
            text = text6;
            endTime = instant;
            totalSeconds = val;
            text2 = text5;
            value = transitionState;
            text3 = text4;
            composer.updateRememberedValue(action);
            item = action;
         } else {
            item = obj;
         }

         item = (Function0)item;
         Object remembered = ComposeStateUtils.remember(composer, () -> (Function0) (BanwaveBreakScreen::updateBreakScreenNow));

         BreakScreenCardUi.renderScreenCard(
            str,
            text,
            endTime,
            totalSeconds,
            text2,
            value,
            text3,
            (Function0)item,
            (Function0)remembered,
            composer,
            114819078 | MutableTransitionState.$stable << 15
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderBanwaveBreakNow(BanwaveBreakScreen banwaveBreakScreen, int idx, Composer composer, int changed) {
      banwaveBreakScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final void updateBreakScreenSafe() {
      if (!(MinecraftAccessor.getInstance().gui.screen() instanceof ConnectScreen)) {
         BanwaveHandlerFeature.INSTANCE.setAction(true);
      }
   }

   public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;

      public AsyncFetchCoroutine(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               if (Objects.equals(MinecraftAccessor.getInstance().gui.screen(), BanwaveBreakScreen.INSTANCE)) {
                  MinecraftAccessor.getInstance().gui.setScreen(null);
               }

               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new BanwaveBreakScreen.AsyncFetchCoroutine(continuation);
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((BanwaveBreakScreen.AsyncFetchCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
