package zip.nebula.client.feature.misc.general;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;

public final class HardRestartRequest {
   public final RestartTriggerSource restartTriggerSource;
   public final boolean active;
   public final Function0 actionCallback;
   public final Function1 handlerCallback;

   public HardRestartRequest(RestartTriggerSource restartTriggerSource2, boolean active2, Function0 actionCallback2, Function1 handlerCallback2) {
      this.restartTriggerSource = restartTriggerSource2;
      this.active = active2;
      this.actionCallback = actionCallback2;
      this.handlerCallback = handlerCallback2;
   }

   public HardRestartRequest(RestartTriggerSource restartTriggerSource2, boolean flag, Function0 action, Function1 callback, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      if ((idx & 4) != 0) {
         action = null;
      }

      if ((idx & 8) != 0) {
         callback = null;
      }

      this(restartTriggerSource2, flag, action, callback);
   }

   public final RestartTriggerSource getRestartTriggerSource() {
      return this.restartTriggerSource;
   }

   public final boolean isActive() {
      return this.active;
   }

   public final Function0 getActionCallback() {
      return this.actionCallback;
   }

   public final Function1 getHandlerCallback() {
      return this.handlerCallback;
   }
}
