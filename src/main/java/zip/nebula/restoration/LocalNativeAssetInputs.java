package zip.nebula.restoration;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import kotlin.Pair;

public final class LocalNativeAssetInputs {
   private static String hash(byte[] byteVals) throws Exception {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(byteVals));
   }

   private static void publish(Path path, String str, byte[] byteVals, String str2) throws Exception {
      if (hash(byteVals).equals(str2) && Path.of(str).getFileName().toString().equals(str)) {
         Path path2 = path.resolve(str);
         if (!Files.exists(path2)) {
            Path path3 = Files.createTempFile(path, ".local-input-", ".tmp");

            try {
               Files.write(path3, byteVals);
               Files.move(path3, path2, StandardCopyOption.ATOMIC_MOVE);
            } finally {
               Files.deleteIfExists(path3);
            }
         } else if (Files.isSymbolicLink(path2) || !Files.isRegularFile(path2) || !hash(Files.readAllBytes(path2)).equals(str2)) {
            throw new IOException("Existing native cache member differs");
         }
      } else {
         throw new IOException("Native cache member identity differs");
      }
   }

   private static void materialize(String str, String str2, byte[] byteVals) throws Exception {
      String property = System.getProperty("nebula.offline.materializedNativeRoot");
      if (property != null) {
         Path path = Path.of(property).toRealPath();
         String str3 = str.substring(0, str.lastIndexOf(46));
         Path path2 = path.resolve(str3).resolve(str2).normalize();
         if (path2.startsWith(path) && str2.matches("[0-9a-f]{64}")) {
            Path path3 = path;

            for (Path path4 : path.relativize(path2)) {
               path3 = path3.resolve(path4);
               if (Files.isSymbolicLink(path3)) {
                  throw new IOException("Native cache path is a symbolic link");
               }

               Files.createDirectories(path3);
            }

            if (str.endsWith(".dll")) {
               publish(path2, str, byteVals, "6ea4d2d1a8ec5a19e28d321d777be9268e57576f5cfb36a56f1457c70e68c55f");
            } else {
               HashSet set = new HashSet();
               ZipInputStream zipInputStream = new ZipInputStream(new ByteArrayInputStream(byteVals));

               ZipEntry zipEntry;
               try {
                  while ((zipEntry = zipInputStream.getNextEntry()) != null) {
                     String str4 = (String)LocalNativeAssetManifest.CINEWIRE_MEMBERS.get(zipEntry.getName());
                     if (zipEntry.isDirectory() || str4 == null || !set.add(zipEntry.getName())) {
                        throw new IOException("Unexpected native ZIP member");
                     }

                     byte[] byteVals2 = zipInputStream.readAllBytes();
                     publish(path2, zipEntry.getName(), byteVals2, str4);
                  }
               } catch (Throwable throwable) {
                  try {
                     zipInputStream.close();
                  } catch (Throwable throwable2) {
                     throwable.addSuppressed(throwable2);
                  }

                  throw throwable;
               }

               zipInputStream.close();
               if (set.size() != LocalNativeAssetManifest.CINEWIRE_MEMBERS.size()) {
                  throw new IOException("Native ZIP member is missing");
               }
            }

            System.err.println("NEBULA_LOCAL_NATIVE_CACHE_MATERIALIZED: " + str + "; original-file-bytes; no-readiness-marker");
         } else {
            throw new IOException("Native cache path differs");
         }
      }
   }

   public static Object tryComponent(String str) throws Exception {
      String str2;
      String str3;
      String str4;
      if ("native/hyperlane-windows-x86_64.dll".equals(str)) {
         str2 = "hyperlane-windows-x86_64.dll";
         str3 = "6ea4d2d1a8ec5a19e28d321d777be9268e57576f5cfb36a56f1457c70e68c55f";
         str4 = "4807d804e7194ca4f4c7757777d3f24f683c39ecb54405395ef0bf2e2cb5e0f5";
      } else {
         if (!"native/cinewire-windows-x86_64.zip".equals(str)) {
            return null;
         }

         str2 = "cinewire-windows-x86_64.zip";
         str3 = "f424d0b6c5cd471d2801ae49974e5681c56ef8ed8c3fb4c743a31b0dba1447bc";
         str4 = "22f1213c60fdcc683e76bdef33b279ed530f18db4edafd51a1b95bff7dcab1f4";
      }

      String property = System.getProperty("nebula.offline.nativeAssetInputs");
      if (property == null) {
         throw new IOException("Local native asset input directory is not configured");
      } else {
         Path path = Path.of(property).toRealPath();
         Path path2 = path.resolve(str2).toRealPath();
         if (path2.getParent().equals(path) && Files.isRegularFile(path2)) {
            byte[] byteVals = Files.readAllBytes(path2);
            if (!hash(byteVals).equals(str3)) {
               throw new IOException("Local native asset content identity differs");
            } else {
               materialize(str2, str4, byteVals);
               System.err.println("NEBULA_LOCAL_NATIVE_COMPONENT_INPUT: " + str2 + "; verified-bytes; original-consumer-retained");
               return new Pair(str4, byteVals);
            }
         } else {
            throw new IOException("Local native asset path differs from declared input");
         }
      }
   }
}
