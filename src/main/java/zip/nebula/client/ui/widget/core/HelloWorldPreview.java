package zip.nebula.client.ui.widget.core;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;

public final class HelloWorldPreview {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderPreview(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1617717993);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         HudResizeLayout.hudResizeContainer(null, null, HelloWorldPreview.HelloWorldPreviewSlot.INSTANCE.getContentLambda(), composer2, 384, 3);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HelloWorldPreview.recomposePreview(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit recomposePreview(int idx, Composer composer, int changed) {
      renderPreview(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public final static class HelloWorldPreviewSlot {
      public static final HelloWorldPreview.HelloWorldPreviewSlot INSTANCE = new HelloWorldPreview.HelloWorldPreviewSlot();
      public static Function3 contentLambda = ComposableLambdaKt.composableLambdaInstance(1742251135, false, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> HelloWorldPreview.HelloWorldPreviewSlot.renderHelloWorldText((androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getContentLambda() {
         return contentLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderHelloWorldText(BoxScope boxScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ComposeUiReflectBridge.TextKt_Text__4IGK_g(
               "Hello World!", null, 0L, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, null, composer, 6, 0, 131070
            );
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
