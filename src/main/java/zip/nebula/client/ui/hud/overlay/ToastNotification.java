package zip.nebula.client.ui.hud.overlay;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class ToastNotification {
   public final String id;
   public final String title;
   public final String message;
   public final NotificationSeverity type;
   public final long duration;
   @JvmField
   public static final int STABILITY_FLAGS = 0;

   public ToastNotification(String id2, String title2, String message2, NotificationSeverity type2, long duration2) {
      this.id = id2;
      this.title = title2;
      this.message = message2;
      this.type = type2;
      this.duration = duration2;
   }

   public final String getId() {
      return this.id;
   }

   public final String getTitle() {
      return this.title;
   }

   public final String getMessage() {
      return this.message;
   }

   public final NotificationSeverity getType() {
      return this.type;
   }

   public final long getDuration() {
      return this.duration;
   }

   @Override
   public String toString() {
      long duration2 = this.duration;
      NotificationSeverity type2 = this.type;
      String message2 = this.message;
      String title2 = this.title;
      String id2 = this.id;
      return "Notification(id=" + id2 + ", title=" + title2 + ", message=" + message2 + ", type=" + type2 + ", duration=" + duration2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + this.title.hashCode();
      idx = idx * 31 + this.message.hashCode();
      idx = idx * 31 + this.type.hashCode();
      return idx * 31 + Long.hashCode(this.duration);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ToastNotification)) {
         return false;
      } else {
         ToastNotification toastNotification = (ToastNotification)other;
         if (!Objects.equals(this.id, toastNotification.id)) {
            return false;
         } else if (!Objects.equals(this.title, toastNotification.title)) {
            return false;
         } else if (!Objects.equals(this.message, toastNotification.message)) {
            return false;
         } else {
            return !(this.type != toastNotification.type) && (this.duration == toastNotification.duration);
         }
      }
   }
}
