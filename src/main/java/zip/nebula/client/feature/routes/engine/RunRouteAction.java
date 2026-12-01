package zip.nebula.client.feature.routes.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.setting.NamedSettingOption;

public final class RunRouteAction implements MacroTravelTask {
   public final NamedSettingOption clientInterface;
   public final boolean enabled;
   public final String text;

   public RunRouteAction(NamedSettingOption clientInterface2, boolean enabled2, String text2) {
      this.clientInterface = clientInterface2;
      this.enabled = enabled2;
      this.text = text2;
   }

   public RunRouteAction(NamedSettingOption namedSettingOption, boolean flag, String str, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         flag = true;
      }

      if ((idx & 4) != 0) {
         str = null;
      }

      this(namedSettingOption, flag, str);
   }

   @Override
   public void start(Function0 action, Function1 callback) {
      NamedSettingOption clientInterface2 = this.clientInterface;
      boolean flag = !this.enabled;
      String text2 = this.text;
      Runnable task = () -> RunRouteAction.processActionCallback(action);
      Runnable task2 = () -> RunRouteAction.processFailedTo(callback, this);
      RouteExecutor.INSTANCE.processTarget(
         clientInterface2, new RouteExecutor.RouteExecutorSettings(false, flag, true, true, true, text2, task, task2)
      );
   }

   @Override
   public void cancel() {
      RouteExecutor.INSTANCE.stopTask();
   }

   public static final void processActionCallback(Function0 action) {
      action.invoke();
   }

   public static final void processFailedTo(Function1 callback, RunRouteAction runRouteAction) {
      callback.invoke("Failed to run route " + runRouteAction.clientInterface.getDisplayName());
   }

   public RunRouteAction(NamedSettingOption namedSettingOption) {
      this(namedSettingOption, false, (String) null, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public RunRouteAction(NamedSettingOption namedSettingOption, String str) {
      this(namedSettingOption, false, str, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
