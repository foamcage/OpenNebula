package zip.nebula.loader;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import zip.nebula.restoration.NativeStartupProbe;
import zip.nebula.restoration.ProviderJniTrace;

public final class Loader implements PreLaunchEntrypoint {
   public static int a;

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code native.original.dll}
    * RVA: {@code 0x524a0}
    * JNI Export: {@code Java_zip_nebula_loader_Loader__00024obliqa}
    * Original Class: {@code zip/nebula/loader/Loader}
    */
   private static native void $obliqa();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code native.original.dll}
    * Bootstrap RVA: {@code 0x524a0} ({@code Java_zip_nebula_loader_Loader__00024obliqa})
    * Original Class: {@code zip/nebula/loader/Loader}
    */
   private static native void $clinit();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code native.original.dll}
    * Bootstrap RVA: {@code 0x524a0} ({@code Java_zip_nebula_loader_Loader__00024obliqa})
    * Original Class: {@code zip/nebula/loader/Loader}
    */
   public static native void load();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code native.original.dll}
    * Bootstrap RVA: {@code 0x524a0} ({@code Java_zip_nebula_loader_Loader__00024obliqa})
    * Original Class: {@code zip/nebula/loader/Loader}
    */
   @Override
   public native void onPreLaunch();

   private static String checkedInput(String str, String str2) throws Exception {
      String property = System.getProperty(str);
      if (property != null && !property.isBlank()) {
         Path path = Path.of(property).toRealPath();
         MessageDigest instance = MessageDigest.getInstance("SHA-256");

         try (InputStream inputStream = Files.newInputStream(path)) {
            byte[] byteVals = new byte[65536];

            int idx;
            while ((idx = inputStream.read(byteVals)) != -1) {
               instance.update(byteVals, 0, idx);
            }
         }

         if (!HexFormat.of().formatHex(instance.digest()).equals(str2)) {
            throw new IllegalStateException("Local native input identity differs: " + str);
         } else {
            return path.toString();
         }
      } else {
         throw new IllegalStateException("Required local native input not configured: " + str);
      }
   }

   static {
      try {
         System.load(checkedInput("nebula.offline.smallLoader", "d0c3f76c3e4e2f5f011d1370e5ecbb84d2183ca68cd4e300dd62204fbba95148"));
         $obliqa();
         System.err.println("NEBULA_LOCAL_BOOTSTRAP: small-loader-and-registration-ready");
         String str = checkedInput("nebula.offline.provider", "abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354");
         System.load(str);
         System.err.println("NEBULA_LOCAL_BOOTSTRAP: provider-library-initialized");
         if (System.getProperty("nebula.diagnostic.nativeProbe") != null) {
            String property = System.getProperty("nebula.diagnostic.nativeProbeSha256", "");
            if (!property.matches("[a-fA-F0-9]{64}")) {
               throw new IllegalStateException("Diagnostic native probe identity missing");
            }

            System.load(checkedInput("nebula.diagnostic.nativeProbe", property.toLowerCase(Locale.ROOT)));
            int idx = NativeStartupProbe.install(str);
            if ((idx & 15) != 15) {
               throw new IllegalStateException("Required native diagnostic imports unavailable: " + idx);
            }

            System.err.println("NEBULA_NATIVE_DIAGNOSTIC: selected-import-guards-ready mask=" + idx);
         }

         if (System.getProperty("nebula.diagnostic.jniTrace") != null) {
            String property2 = System.getProperty("nebula.diagnostic.jniTraceSha256", "");
            if (!property2.matches("[a-fA-F0-9]{64}")) {
               throw new IllegalStateException("Diagnostic JNI observer identity missing");
            }

            System.load(checkedInput("nebula.diagnostic.jniTrace", property2.toLowerCase(Locale.ROOT)));
            int index = ProviderJniTrace.install(str);
            if (index != 0) {
               throw new IllegalStateException("Live JNI observer unavailable: " + index);
            }

            System.err.println("NEBULA_NATIVE_DIAGNOSTIC: provider-jni-observer-ready");
            ProviderJniTrace.startCallingThreadSnapshot(10000L);
         }

         System.load(checkedInput("nebula.offline.primary", "0e7d3c6a74a4fbb057ee58595fee7dda2b413cf42c6dde9390208345afa171f8"));
         System.err.println("NEBULA_LOCAL_BOOTSTRAP: primary-candidate-library-initialized");
         String str2 = checkedInput("nebula.offline.resourcePack", "d4642de65b94269ed067735b970920f163053cc239bdaa17af890fd8de4e0b57");
         System.setProperty("nebula.resourcePackPath", str2);
         System.err.println("NEBULA_LOCAL_BOOTSTRAP: local-resource-pack-ready");
      } catch (Throwable throwable) {
         System.err.println("NEBULA_LOCAL_BOOTSTRAP_FAILED: " + throwable.getClass().getName());
         throw new ExceptionInInitializerError(throwable);
      }
   }
}
