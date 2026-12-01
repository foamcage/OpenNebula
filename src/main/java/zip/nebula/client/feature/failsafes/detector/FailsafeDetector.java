package zip.nebula.client.feature.failsafes.detector;

public interface FailsafeDetector {
   String getFailsafeName();

   default void onMacroStart() {
      this.resetDetector();
   }

   void triggerFailsafe(Object obj);

   default void resetDetector() {
   }

   boolean getEnabled();

   default void onMacroStop() {
      this.resetDetector();
   }
}
