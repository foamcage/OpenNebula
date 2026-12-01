package zip.nebula.client.ui.compose.input;

import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.ProvidableCompositionLocal;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;

public final class ScrollHostCompositionLocal {
   public static final ProvidableCompositionLocal LOCAL_SCROLL_HOST = CompositionLocalKt.staticCompositionLocalOf(((kotlin.jvm.functions.Function0) ScrollHostCompositionLocal::createDefaultScrollHost));

   public static final ProvidableCompositionLocal getLOCAL_SCROLL_HOST() {
      return LOCAL_SCROLL_HOST;
   }

   public static final ModuleNavigationState createDefaultScrollHost() {
      return new ModuleNavigationState();
   }
}
