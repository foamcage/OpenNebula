package zip.nebula.restoration;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * Restoration JVMTI/JNI bridge backed by {@code native-literal-table.dll} (Agent_OnLoad RVA {@code 0x4a10}).
 * Native-binding compatibility note: {@code bindVerifiedStartupHelper()} targets {@code zip.nebula.client.nativebridge.NativeBridge}
 * (originally obfuscated as {@code zip.nebula.client.IlllIIIIIIlllIIIllIlIIllllIllllllIlllIllIlllIIllIIIIlllllIlIllIl}) for {@code RegisterNatives} binding of the 22 provider methods.
 */
public final class NativeLiteralTable {
   /**
    * Restoration JVMTI/JNI helper exported by {@code native-literal-table.dll}.
    * DLL: {@code native-literal-table.dll}
    * RVA: {@code 0x13a0}
    * JNI Export: {@code Java_zip_nebula_restoration_NativeLiteralTable_install}
    */
   public static native int install(String str, byte[] byteVals);

   /**
    * Restoration JVMTI/JNI helper exported by {@code native-literal-table.dll}.
    * DLL: {@code native-literal-table.dll}
    * RVA: {@code 0x24f0}
    * JNI Export: {@code Java_zip_nebula_restoration_NativeLiteralTable_bindStartupHelper}
    */
   private static native int bindStartupHelper(String str, Class classVal);

   /**
    * Restoration JVMTI/JNI helper exported by {@code native-literal-table.dll}.
    * DLL: {@code native-literal-table.dll}
    * RVA: {@code 0x31b0}
    * JNI Export: {@code Java_zip_nebula_restoration_NativeLiteralTable_startReferenceTrace}
    */
   public static native int startReferenceTrace(String str);

   /**
    * Restoration JVMTI/JNI helper exported by {@code native-literal-table.dll}.
    * DLL: {@code native-literal-table.dll}
    * RVA: {@code 0x4a70}
    * JNI Export: {@code Java_zip_nebula_restoration_NativeLiteralTable_referenceTraceSelftest}
    */
   public static native Throwable referenceTraceSelftest();

   /**
    * Restoration JVMTI/JNI helper exported by {@code native-literal-table.dll}.
    * DLL: {@code native-literal-table.dll}
    * RVA: {@code 0x4bb0}
    * JNI Export: {@code Java_zip_nebula_restoration_NativeLiteralTable_faultTraceSelftest}
    */
   public static native int faultTraceSelftest();

   /**
    * Restoration JVMTI/JNI helper exported by {@code native-literal-table.dll}.
    * DLL: {@code native-literal-table.dll}
    * RVA: {@code 0x2d10}
    * JNI Export: {@code Java_zip_nebula_restoration_NativeLiteralTable_installAdditionalTables}
    */
   private static native int installAdditionalTables(String str, byte[] byteVals);

   private static String checked(String str, String str2) throws Exception {
      if (str2 != null && str2.matches("[a-f0-9]{64}")) {
         Path path = Path.of(System.getProperty(str)).toRealPath();
         MessageDigest instance = MessageDigest.getInstance("SHA-256");

         try (InputStream inputStream = Files.newInputStream(path)) {
            byte[] byteVals = new byte[65536];

            int idx;
            while ((idx = inputStream.read(byteVals)) != -1) {
               instance.update(byteVals, 0, idx);
            }
         }

         if (!HexFormat.of().formatHex(instance.digest()).equals(str2)) {
            throw new IllegalStateException("Literal-table input identity differs");
         } else {
            return path.toString();
         }
      } else {
         throw new IllegalStateException("Input identity missing");
      }
   }

   public static void installFromProperties() throws Exception {
      String str = checked("nebula.offline.primary", "0e7d3c6a74a4fbb057ee58595fee7dda2b413cf42c6dde9390208345afa171f8");
      String str2 = checked("nebula.diagnostic.literalTable", "d1f1f7867e8968d8db654939eea24492a705cf0e47956e612855b8f0d35b4c77");
      System.load(checked("nebula.diagnostic.literalTableProbe", System.getProperty("nebula.diagnostic.literalTableProbeSha256")));
      int idx = install(str, Files.readAllBytes(Path.of(str2)));
      if (idx != 1 && idx != 2) {
         throw new IllegalStateException("Original code-literal table installation failed: " + idx);
      } else {
         System.err.println("NEBULA_MIXIN_STAGE_FIXTURE: original-code-literal-table-installed; application-state-not-supplied");
      }
   }

   public static void bindVerifiedStartupHelper() throws Exception {
      String str = checked("nebula.offline.provider", "abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354");
      Class classVal = Class.forName("zip.nebula.client.nativebridge.NativeBridge", true, NativeLiteralTable.class.getClassLoader());
      if (bindStartupHelper(str, classVal) != 1) {
         throw new IllegalStateException("Original provider helper registration failed");
      } else {
         System.err.println("NEBULA_MIXIN_STAGE_FIXTURE: original-provider-helper-bound; original-call-arguments-retained");
      }
   }

   public static void observeStartupReferences() throws Exception {
      String str = checked("nebula.offline.primary", "0e7d3c6a74a4fbb057ee58595fee7dda2b413cf42c6dde9390208345afa171f8");
      if (startReferenceTrace(str) != 0) {
         throw new IllegalStateException("Class reference observer unavailable");
      } else {
         System.err.println("NEBULA_MIXIN_STAGE_FIXTURE: startup-class-reference-observer-installed; metadata-only");
      }
   }

   public static void installAdditionalCodeTables() throws Exception {
      String str = checked("nebula.offline.primary", "0e7d3c6a74a4fbb057ee58595fee7dda2b413cf42c6dde9390208345afa171f8");
      String property = System.getProperty("nebula.diagnostic.additionalCodeTablesSha256", "3d9ec44d16f9bd419100205ebf58c9668bc7643ec64953d2672daab9594483db");
      byte byteVal;
      if (property.equals("3d9ec44d16f9bd419100205ebf58c9668bc7643ec64953d2672daab9594483db")) {
         byteVal = 2;
      } else if (property.equals("ec4d66810da8586b70e78678a1644a3967ae965aac0b854d571c2d0529dda322")) {
         byteVal = 3;
      } else {
         if (!property.equals("5057bff6d4aead9260cd628dd5b3b822e7cc20fb96c8e09ff083b60d1ab809e8")) {
            throw new IllegalStateException("Additional code-table contract differs");
         }

         byteVal = 32;
      }

      String str2 = checked("nebula.diagnostic.additionalCodeTables", property);
      int idx = installAdditionalTables(str, Files.readAllBytes(Path.of(str2)));
      if (idx != byteVal) {
         throw new IllegalStateException("Additional code-table installation failed: " + idx);
      } else {
         System.err
            .println(
               "NEBULA_MIXIN_STAGE_FIXTURE: "
                  + (byteVal == 2 ? "two" : (byteVal == 3 ? "three" : "thirty-two"))
                  + "-original-additional-code-tables-installed; application-state-not-supplied"
            );
      }
   }
}
