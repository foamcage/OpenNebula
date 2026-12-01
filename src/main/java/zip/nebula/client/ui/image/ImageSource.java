package zip.nebula.client.ui.image;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.File;
import java.net.URI;
import java.util.Objects;
import kotlin.jvm.JvmField;
public interface ImageSource {
   public static final class Local implements ImageSource {
      public final File file;

      public Local(File file2) {
         this.file = file2;
      }

      public final File getFile() {
         return this.file;
      }

      @Override
      public String toString() {
         return "Local(file=" + this.file + ")";
      }

      @Override
      public int hashCode() {
         return this.file.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ImageSource.Local)) {
            return false;
         } else {
            ImageSource.Local local = (ImageSource.Local)other;
            return Objects.equals(this.file, local.file);
         }
      }
   }

   public static final class Remote implements ImageSource {
      public final URI uri;

      public Remote(URI uri2) {
         this.uri = uri2;
      }

      public final URI getUri() {
         return this.uri;
      }

      @Override
      public String toString() {
         return "Remote(uri=" + this.uri + ")";
      }

      @Override
      public int hashCode() {
         return this.uri.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ImageSource.Remote)) {
            return false;
         } else {
            ImageSource.Remote remote = (ImageSource.Remote)other;
            return Objects.equals(this.uri, remote.uri);
         }
      }
   }
}
