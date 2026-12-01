package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerData.ServerPackStatus;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import zip.nebula.client.feature.misc.general.SchedulerFeature;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.widget.surface.BreakScreenCardUi;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.screen.AltMainMenuScreen;
public final class ScheduledBreakScreen extends ComposeScreen {
   public static final ScheduledBreakScreen INSTANCE = new ScheduledBreakScreen();

   public ScheduledBreakScreen() {
      super("break-screen", true);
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
      composer2 = composer2.startRestartGroup(-1017617237);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         SchedulerFeature.BreakState breakState = SchedulerFeature.INSTANCE.getBreakState();
         if (breakState == null) {
            composer2.startReplaceGroup(-1955835949);
            Unit unit = Unit.INSTANCE;
            Object remembered = ComposeStateUtils.remember(composer2, () -> new ScheduledBreakScreen.AsyncFetchCoroutine(null));

            EffectsKt.LaunchedEffect(unit, (Function2)remembered, composer2, 6);
            composer2.endReplaceGroup();
            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ScheduledBreakScreen.renderScheduledBreak(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         composer2.startReplaceGroup(-1955739849);
         composer2.endReplaceGroup();
         NebulaTheme.provideTheme(
            null, null, null, ComposableLambdaKt.rememberComposableLambda(-1852642769, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ScheduledBreakScreen.renderScheduledBreak(breakState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3072, 7
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
      if (scopeUpdateScope2 != null) {
         scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ScheduledBreakScreen.renderScheduledBreakNow(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private void updateBreakScreen() {
      ServerData serverData = SchedulerFeature.INSTANCE.getServerData();
      if (serverData == null) {
         ServerData serverData2 = new ServerData("Hypixel", "mc.hypixel.net", ServerData.Type.OTHER);
         serverData2.setResourcePackStatus(ServerPackStatus.ENABLED);
         serverData = serverData2;
      }

      ServerData serverData3 = serverData;
      MinecraftAccessor.getInstance().schedule(((Runnable) () -> ScheduledBreakScreen.handleServerData(serverData3)));
   }

   private void updateBreakScreenNow() {
      SchedulerFeature.INSTANCE.updateScheduler();
      MinecraftAccessor.getInstance().gui.setScreen(AltMainMenuScreen.INSTANCE);
   }

   public static final Unit renderScheduledBreak(ScheduledBreakScreen scheduledBreakScreen, int idx, Composer composer, int changed) {
      scheduledBreakScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit updateBreakScreenSafe() {
      INSTANCE.updateBreakScreen();
      return Unit.INSTANCE;
   }

   public static final Unit updateBreakScreenDirect() {
      INSTANCE.updateBreakScreenNow();
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderScheduledBreak(SchedulerFeature.BreakState breakState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         SchedulerFeature.BreakState breakState2 = breakState;
         Object obj = composer.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            item = ((kotlin.jvm.functions.Function0) ScheduledBreakScreen::updateBreakScreenSafe);
            breakState2 = breakState;
            Function0 action = (Function0)item;
            composer.updateRememberedValue(action);
            item = action;
         } else {
            item = obj;
         }

         item = (Function0)item;
         Object remembered = ComposeStateUtils.remember(composer, () -> (Function0) (ScheduledBreakScreen::updateBreakScreenDirect));

         ScheduledBreakScreen.BreakScreenContent.renderScreenContent(breakState2, (Function0)item, (Function0)remembered, composer, 432 | SchedulerFeature.BreakState.COMPOSE_STABILITY);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderScheduledBreakNow(ScheduledBreakScreen scheduledBreakScreen, int idx, Composer composer, int changed) {
      scheduledBreakScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final void handleServerData(ServerData serverData) {
      if (!(MinecraftAccessor.getInstance().gui.screen() instanceof ConnectScreen)) {
         Screen screen = MinecraftAccessor.getInstance().gui.screen();
         if (screen == null) {
            screen = new TitleScreen();
         }

         ConnectScreen.startConnecting(screen, MinecraftAccessor.getInstance(), ServerAddress.parseString(serverData.ip), serverData, false, null);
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
               MinecraftAccessor.getInstance().gui.setScreen(AltMainMenuScreen.INSTANCE);
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new ScheduledBreakScreen.AsyncFetchCoroutine(continuation);
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((ScheduledBreakScreen.AsyncFetchCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public final static class BreakScreenContent {
      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final void renderScreenContent(SchedulerFeature.BreakState breakState, Function0 action, Function0 action2, Composer composer2, int idx) {
         composer2 = composer2.startRestartGroup(-431869884);
         int index = idx;
         if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(breakState) : composer2.changedInstance(breakState)) ? 4 : 2);
         }

         if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
         }

         if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action2) ? 256 : 128;
         }

         if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            androidx.compose.runtime.State transitionState = ScheduledBreakScreen.INSTANCE.getTransitionState();
            ServerData serverEntry = breakState.getServerEntry();
            BreakScreenCardUi.renderScreenCard(
               "Taking a Break",
               "Macro will resume automatically",
               breakState.getEndTime(),
               breakState.getTotalSeconds(),
               serverEntry != null ? serverEntry.ip : null,
               resolveMutableTransitionState(transitionState),
               "Back to Menu",
               action,
               action2,
               composer2,
               1572918 | MutableTransitionState.$stable << 15 | 29360128 & index << 18 | 234881024 & index << 18
            );
         } else {
            composer2.skipToGroupEnd();
         }

         ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
         if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ScheduledBreakScreen.BreakScreenContent.renderScreenContent(breakState, action, action2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
         }
      }

      private static final MutableTransitionState resolveMutableTransitionState(androidx.compose.runtime.State state) {
         return (MutableTransitionState)state.getValue();
      }

      public static final Unit renderScreenContent(SchedulerFeature.BreakState breakState, Function0 action, Function0 action2, int idx, Composer composer, int changed) {
         renderScreenContent(breakState, action, action2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
         return Unit.INSTANCE;
      }
   }
}
