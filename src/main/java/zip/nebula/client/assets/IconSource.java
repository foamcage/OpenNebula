package zip.nebula.client.assets;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class IconSource {
   public final String folder;
   public final boolean isSkin;

   public final boolean isSkin() {
      return this.isSkin;
   }

   public final String getFolder() {
      return this.folder;
   }

   public IconSource(String folder2, boolean isSkin2) {
      this.folder = folder2;
      this.isSkin = isSkin2;
   }

   public IconSource(String str, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      this(str, flag);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof IconSource)) {
         return false;
      } else {
         IconSource iconSource = (IconSource)other;
         return (Objects.equals(this.folder, iconSource.folder)) && (this.isSkin == iconSource.isSkin);
      }
   }

   @Override
   public String toString() {
      return "IconSource(folder=" + this.folder + ", isSkin=" + this.isSkin + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.folder.hashCode();
      return idx * 31 + Boolean.hashCode(this.isSkin);
   }

   public IconSource(String str) {
      this(str, false, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
