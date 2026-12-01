package zip.nebula.restoration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class ProviderJniTrace {
   /**
    * Optional diagnostic JNI tracer hook.
    * JNI Export: {@code Java_zip_nebula_restoration_ProviderJniTrace_install} (RVA: {@code optional-probe-dll})
    */
   public static native int install(String str);

   private static String quoted(String str) {
      return "\"" + str.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\"";
   }

   public static Thread startCallingThreadSnapshot(long longVal) {
      if (longVal >= 100L && longVal <= 15000L) {
         Thread thread = Thread.currentThread();
         Thread thread2 = new Thread(((Runnable) () -> ProviderJniTrace.lambda$startCallingThreadSnapshot$0(longVal, thread)), "NebulaDiagnosticThreadSnapshot");
         thread2.setDaemon(true);
         thread2.start();
         return thread2;
      } else {
         throw new IllegalArgumentException("Bounded diagnostic delay required");
      }
   }

   public static void lambda$startCallingThreadSnapshot$0(long longVal, Thread thread) {
      try {
         Thread.sleep(longVal);
         StackTraceElement[] stackTrace = thread.getStackTrace();
         StringBuilder stringBuilder = new StringBuilder("{\"schema\":\"nebula.restoration.launch-thread-snapshot.v1\",\"target_alive\":")
            .append(thread.isAlive())
            .append(",\"thread_state\":")
            .append(quoted(thread.getState().name()))
            .append(",\"frames\":[");

         for (int i = 0; i < stackTrace.length && i < 64; i++) {
            if (i != 0) {
               stringBuilder.append(',');
            }

            stringBuilder.append("{\"owner\":")
               .append(quoted(stackTrace[i].getClassName()))
               .append(",\"method\":")
               .append(quoted(stackTrace[i].getMethodName()))
               .append(",\"native\":")
               .append(stackTrace[i].isNativeMethod())
               .append('}');
         }

         stringBuilder.append("],\"frame_limit\":64,\"truncated\":").append(stackTrace.length > 64).append("}\n");
         Files.writeString(Path.of("jni-launch-thread.json"), stringBuilder.toString(), StandardOpenOption.CREATE_NEW);
         System.err.println("NEBULA_NATIVE_DIAGNOSTIC: launch-thread-snapshot-saved");
      } catch (Throwable throwable) {
         System.err.println("NEBULA_NATIVE_DIAGNOSTIC: launch-thread-snapshot-failed type=" + throwable.getClass().getName());
      }
   }
}
