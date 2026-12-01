package zip.nebula.restoration;

public final class NativeStartupProbe {
   /**
    * Restoration startup IAT probe exported by {@code native-startup-probe.dll}.
    * DLL: {@code native-startup-probe.dll}
    * RVA: {@code 0x13b0}
    * JNI Export: {@code Java_zip_nebula_restoration_NativeStartupProbe_install}
    */
   public static native int install(String str);

   /**
    * Restoration startup IAT probe exported by {@code native-startup-probe.dll}.
    * DLL: {@code native-startup-probe.dll}
    * RVA: {@code 0x1f50}
    * JNI Export: {@code Java_zip_nebula_restoration_NativeStartupProbe_fixture}
    */
   public static native int fixture(boolean flag);

   /**
    * Restoration startup IAT probe exported by {@code native-startup-probe.dll}.
    * DLL: {@code native-startup-probe.dll}
    * RVA: {@code 0x2070}
    * JNI Export: {@code Java_zip_nebula_restoration_NativeStartupProbe_abortFixture}
    */
   public static native void abortFixture();

   public static void main(String[] strs) {
      System.load(strs[0]);
      if (strs.length > 1 && strs[1].equals("baseline-abort")) {
         abortFixture();
         throw new AssertionError("Baseline CRT abort unexpectedly returned");
      } else {
         int idx = install(strs[0]);
         if ((idx & 15) != 15) {
            throw new AssertionError("Required diagnostic imports missing: " + idx);
         } else if (strs.length > 1 && strs[1].equals("abort")) {
            if ((idx & 32) == 0) {
               throw new AssertionError("CRT abort observer missing");
            } else {
               abortFixture();
               throw new AssertionError("CRT abort unexpectedly returned");
            }
         } else {
            int length = fixture(strs.length > 1 && strs[1].equals("exit"));
            if (length != 3) {
               throw new AssertionError("Native guard fixture failed: " + length);
            } else {
               System.out.println("{\"status\":\"native-startup-guard-selftest-passed\",\"blocked_apis\":3}");
            }
         }
      }
   }
}
