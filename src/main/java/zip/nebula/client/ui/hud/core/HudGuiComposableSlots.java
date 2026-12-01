package zip.nebula.client.ui.hud.core;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;

import zip.nebula.client.ui.hud.layout.HudEditorOverlayUi;
public final class HudGuiComposableSlots {
   public static final HudGuiComposableSlots INSTANCE = new HudGuiComposableSlots();
   public static Function2 editorRootLambda = ComposableLambdaKt.composableLambdaInstance(-355146361, false, ((kotlin.jvm.functions.Function2) (composer, number) -> HudGuiComposableSlots.renderEditorRoot((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

   public final Function2 getEditorRootLambda() {
      return editorRootLambda;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderEditorRoot(Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         HudEditorOverlayUi.renderSectionSecondary(composer, 0);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }
}
