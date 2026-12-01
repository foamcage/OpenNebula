package zip.nebula.client.util.rotation.human;



import zip.nebula.client.util.rotation.core.Angles;
public interface RotationCurve {
   Angles getTargetDelta();

   double getDuration();

   double evaluateProgress(double doubleVal);

   double evaluateVelocity(double doubleVal);

   default Angles sampleOffset(double doubleVal) {
      return this.getTargetDelta().times(this.evaluateProgress(doubleVal));
   }

   default Angles sampleVelocity(double doubleVal) {
      return this.getTargetDelta().times(this.evaluateVelocity(doubleVal));
   }

   default boolean isFinished(double doubleVal) {
      return doubleVal >= this.getDuration();
   }

   default boolean isComplete() {
      return true;
   }
}
