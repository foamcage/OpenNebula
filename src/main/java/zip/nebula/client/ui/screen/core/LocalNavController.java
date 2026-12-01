package zip.nebula.client.ui.screen.core;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ProvidableCompositionLocal;
import zip.nebula.client.ui.compose.runtime.NavController;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class LocalNavController {
   public static final ProvidableCompositionLocal COMPOSITION_LOCAL = ComposeUiReflectBridge.CompositionLocalKt_compositionLocalOf$default(
      null, ((kotlin.jvm.functions.Function0) LocalNavController::resolveNoNavController), 1, null
   );

   public static final NavController rememberUiValue(String str, Composer composer, int idx) {
      Object remembered = ComposeStateUtils.remember(composer, () -> new NavController(str));

      return (NavController)remembered;
   }

   public static final ProvidableCompositionLocal getCOMPOSITION_LOCAL() {
      return COMPOSITION_LOCAL;
   }

   public static final NavController resolveNoNavController() {
      throw new IllegalStateException("No NavController provided".toString());
   }
}
