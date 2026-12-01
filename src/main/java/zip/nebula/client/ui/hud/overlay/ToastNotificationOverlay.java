package zip.nebula.client.ui.hud.overlay;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.event.RenderEvents.HudRenderEvent;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.theme.NebulaTheme;

public final class ToastNotificationOverlay {
   public static final ToastNotificationOverlay INSTANCE = new ToastNotificationOverlay();

   @Subscribe
   public final void onHudRenderEvent(HudRenderEvent hudRenderEvent) {
      if (!ToastNotificationManager.INSTANCE.isEmpty()) {
         ComposeGuiBridge.valueWithDefaults(hudRenderEvent.getGraphics(), INSTANCE, null, true, ToastNotificationOverlay.ComposableSingletons.INSTANCE.getThemedRootLambda(), 2, null);
      }
   }

   public final static class ComposableSingletons {
      public static final ToastNotificationOverlay.ComposableSingletons INSTANCE = new ToastNotificationOverlay.ComposableSingletons();
      public static Function2 innerContentLambda = ComposableLambdaKt.composableLambdaInstance(1227888977, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ToastNotificationOverlay.ComposableSingletons.renderInnerContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 themedRootLambda = ComposableLambdaKt.composableLambdaInstance(-1205730731, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ToastNotificationOverlay.ComposableSingletons.renderThemedRoot((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getThemedRootLambda() {
         return themedRootLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderInnerContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NotificationOverlayKt.renderNotificationOverlay(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderThemedRoot(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NebulaTheme.provideTheme(null, null, null, innerContentLambda, composer, 3072, 7);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
