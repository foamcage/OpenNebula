package zip.nebula.client.config.sharing;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class SharingEntry {
   public final String key;
   public final Object data;
   public final boolean enabled;
   @JvmField
   public static final int STABLE_MASK = 0;

   public SharingEntry(String key2, Object data2, boolean enabled2) {
      this.key = key2;
      this.data = data2;
      this.enabled = enabled2;
   }

   public SharingEntry(String str, Object obj, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         flag = true;
      }

      this(str, obj, flag);
   }

   public final String getKey() {
      return this.key;
   }

   public final Object getData() {
      return this.data;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   @Override
   public String toString() {
      boolean enabled2 = this.enabled;
      Object data2 = this.data;
      String key2 = this.key;
      return "SharingEntry(key=" + key2 + ", data=" + data2 + ", enabled=" + enabled2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.key.hashCode();
      idx = idx * 31 + (this.data == null ? 0 : this.data.hashCode());
      return idx * 31 + Boolean.hashCode(this.enabled);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SharingEntry)) {
         return false;
      } else {
         SharingEntry sharingEntry = (SharingEntry)other;
         if (!Objects.equals(this.key, sharingEntry.key)) {
            return false;
         } else {
            return (Objects.equals(this.data, sharingEntry.data)) && (this.enabled == sharingEntry.enabled);
         }
      }
   }

   public SharingEntry(String str, Object obj) {
      this(str, obj, false, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
