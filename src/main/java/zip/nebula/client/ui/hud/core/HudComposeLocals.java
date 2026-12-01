package zip.nebula.client.ui.hud.core;

import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.ProvidableCompositionLocal;
import java.util.Objects;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
public final class HudComposeLocals {
   public static final ProvidableCompositionLocal LOCAL_HUD_EDIT_MODE = CompositionLocalKt.staticCompositionLocalOf(((kotlin.jvm.functions.Function0) HudComposeLocals::defaultEditModeValue));

   public static final boolean defaultVisibilityPredicate() {
      return true;
   }

   public static final ProvidableCompositionLocal getLOCAL_HUD_EDIT_MODE() {
      return LOCAL_HUD_EDIT_MODE;
   }

   public static final HudPanelEntry createFeatureHudElement(MacroBase macroBase, String str, String str2, Function0 action, Function0 action2, Function2 block) {
      return new HudPanelEntry(str, str2, action, ((kotlin.jvm.functions.Function0) () -> HudComposeLocals.shouldShowFeatureHud(macroBase, action2)), block);
   }

   public static final boolean shouldShowFeatureHud(MacroBase macroBase, Function0 action) {
      return Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), macroBase) && (Boolean)action.invoke();
   }

   public static final boolean defaultEditModeValue() {
      return false;
   }

   public static HudPanelEntry createFeatureHudElementDefault(MacroBase macroBase, String str, String str2, Function0 action, Function0 action2, Function2 block, int idx, Object obj) {
      if ((idx & 2) != 0) {
         str2 = str;
      }

      if ((idx & 8) != 0) {
         action2 = ((kotlin.jvm.functions.Function0) HudComposeLocals::defaultVisibilityPredicate);
      }

      return createFeatureHudElement(macroBase, str, str2, action, action2, block);
   }
}
