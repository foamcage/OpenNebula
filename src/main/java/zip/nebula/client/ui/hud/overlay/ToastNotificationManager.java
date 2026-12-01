package zip.nebula.client.ui.hud.overlay;

import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.functions.Function1;
public final class ToastNotificationManager {
   public static final ToastNotificationManager INSTANCE = new ToastNotificationManager();
   public static final SnapshotStateList ACTIVE_TOASTS = SnapshotStateKt.mutableStateListOf();

   public final void dismissToast(String str) {
      final kotlin.jvm.functions.Function1 captured1 = toastNotification -> ToastNotificationManager.matchesToastId(str, (ToastNotification) toastNotification);
      ACTIVE_TOASTS.removeIf(((java.util.function.Predicate) arg -> ToastNotificationManager.testToastPredicate(captured1, arg)));
   }

   public static void showToastWithDefaults(ToastNotificationManager toastNotificationManager, String str, String str2, NotificationSeverity notificationSeverity, long longVal, String str3, int idx, Object obj) {
      if ((idx & 4) != 0) {
         notificationSeverity = NotificationSeverity.INFO;
      }

      if ((idx & 8) != 0) {
         longVal = 3000L;
      }

      if ((idx & 16) != 0) {
         str3 = null;
      }

      toastNotificationManager.showToast(str, str2, notificationSeverity, longVal, str3);
   }

   public final boolean isEmpty() {
      return ACTIVE_TOASTS.isEmpty();
   }

   public final List getActiveToasts() {
      return ACTIVE_TOASTS.toList();
   }

   public static final boolean testToastPredicate(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public final void showToast(String str, String str2, NotificationSeverity notificationSeverity, long longVal, String str3) {
      ToastNotification toastNotification = null;
      String text = str3;
      if (str3 == null) {
         text = java.util.UUID.randomUUID().toString();
      }

      toastNotification = new ToastNotification(text, str, str2, notificationSeverity, longVal);
      ToastNotification toastNotification2 = toastNotification;
      ACTIVE_TOASTS.add(toastNotification2);
   }

   public static final boolean matchesToastId(String str, ToastNotification toastNotification) {
      return Objects.equals(toastNotification.getId(), str);
   }
}
