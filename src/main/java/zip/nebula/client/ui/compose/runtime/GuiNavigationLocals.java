package zip.nebula.client.ui.compose.runtime;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.ProvidableCompositionLocal;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;

public final class GuiNavigationLocals {
   public static final ProvidableCompositionLocal LOCAL_SEARCH_QUERY = ComposeUiReflectBridge.CompositionLocalKt_compositionLocalOf$default(
      null, ((kotlin.jvm.functions.Function0) GuiNavigationLocals::defaultSearchQuery), 1, null
   );
   public static final ProvidableCompositionLocal LOCAL_CLOSE_CALLBACK = CompositionLocalKt.staticCompositionLocalOf(((kotlin.jvm.functions.Function0) GuiNavigationLocals::defaultCloseCallback));

   public static final String defaultSearchQuery() {
      return "";
   }

   public static final Function0 defaultCloseCallback() {
      return ((kotlin.jvm.functions.Function0) GuiNavigationLocals::noopCloseAction);
   }

   public static final ProvidableCompositionLocal getLOCAL_SEARCH_QUERY() {
      return LOCAL_SEARCH_QUERY;
   }

   public static final ProvidableCompositionLocal getLOCAL_CLOSE_CALLBACK() {
      return LOCAL_CLOSE_CALLBACK;
   }

   public static final Unit noopCloseAction() {
      return Unit.INSTANCE;
   }
}
