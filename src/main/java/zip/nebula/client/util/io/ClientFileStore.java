package zip.nebula.client.util.io;

import java.io.File;
import kotlin.io.FilesKt;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class ClientFileStore {
   public static final ClientFileStore INSTANCE = new ClientFileStore();

   public final ManagedFile resolveFile(File file, String str) {
      try {
      if (!file.exists()) {
         file.mkdirs();
      }

      File file2 = FilesKt.resolve(file, str);
      if (!file2.exists()) {
         file2.createNewFile();
      }

      return new ManagedFile(file2.getAbsolutePath());
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public final ManagedFile resolveChildFile(ManagedDirectory managedDirectory, String str) {
      return this.resolveFile(managedDirectory, str);
   }

   public final ManagedDirectory resolveDirectory(File file, String str) {
      File file2 = FilesKt.resolve(file, str);
      if (!file2.exists()) {
         file2.mkdirs();
      }

      return new ManagedDirectory(file2.getAbsolutePath());
   }
}
