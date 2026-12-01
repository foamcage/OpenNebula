package zip.nebula.client.api;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
public interface TaskStepResult {
   public static final class Done implements TaskStepResult {
      public static final TaskStepResult.Done INSTANCE = new TaskStepResult.Done();

      @Override
      public String toString() {
         return "Done";
      }

      @Override
      public int hashCode() {
         return 559537002;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof TaskStepResult.Done);
      }
   }

   public static final class Failed implements TaskStepResult {
      public final String reason;

      public Failed(String reason2) {
         this.reason = reason2;
      }

      public final String getReason() {
         return this.reason;
      }

      @Override
      public String toString() {
         return "Failed(reason=" + this.reason + ")";
      }

      @Override
      public int hashCode() {
         return this.reason.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TaskStepResult.Failed)) {
            return false;
         } else {
            TaskStepResult.Failed failed = (TaskStepResult.Failed)other;
            return Objects.equals(this.reason, failed.reason);
         }
      }
   }

   public static final class Running implements TaskStepResult {
      public static final TaskStepResult.Running INSTANCE = new TaskStepResult.Running();

      @Override
      public String toString() {
         return "Running";
      }

      @Override
      public int hashCode() {
         return 111047895;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof TaskStepResult.Running);
      }

      static {
      }


   }
}
