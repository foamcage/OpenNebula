package zip.nebula.client.util.pathfinding.walk;

import java.util.Objects;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;

public final class WalkPathPlanStep {
      public final WalkPathExecutor.Controls controls;
      public final MovementInputDriver rotation;
      public final PathLookController attention;
      public final Vec3 start;
      public final Vec3 velocity;
      public final Vec3 end;
      public final Vec3 endVelocity;
      public final PlayerPhysicsSimulator after;
      public final WalkPathModels.StepInputs inputs;
      public final int index;
      public final boolean swimCapture;

      public WalkPathPlanStep(
         WalkPathExecutor.Controls controls2,
         MovementInputDriver rotation2,
         PathLookController attention2,
         Vec3 start2,
         Vec3 velocity2,
         Vec3 end2,
         Vec3 endVelocity2,
         PlayerPhysicsSimulator after2,
         WalkPathModels.StepInputs inputs2,
         int index2,
         boolean swimCapture2
      ) {
         this.controls = controls2;
         this.rotation = rotation2;
         this.attention = attention2;
         this.start = start2;
         this.velocity = velocity2;
         this.end = end2;
         this.endVelocity = endVelocity2;
         this.after = after2;
         this.inputs = inputs2;
         this.index = index2;
         this.swimCapture = swimCapture2;
      }

      public final WalkPathExecutor.Controls getControls() {
         return this.controls;
      }

      public final MovementInputDriver getRotation() {
         return this.rotation;
      }

      public final PathLookController getAttention() {
         return this.attention;
      }

      public final Vec3 getStart() {
         return this.start;
      }

      public final Vec3 getVelocity() {
         return this.velocity;
      }

      public final Vec3 getEnd() {
         return this.end;
      }

      public final Vec3 getEndVelocity() {
         return this.endVelocity;
      }

      public final PlayerPhysicsSimulator getAfter() {
         return this.after;
      }

      public final WalkPathModels.StepInputs getInputs() {
         return this.inputs;
      }

      public final int getIndex() {
         return this.index;
      }

      public final boolean isSwimCapture() {
         return this.swimCapture;
      }

      @Override
      public String toString() {
         boolean swimCapture2 = this.swimCapture;
         int index2 = this.index;
         WalkPathModels.StepInputs inputs2 = this.inputs;
         PlayerPhysicsSimulator after2 = this.after;
         Vec3 endVelocity2 = this.endVelocity;
         Vec3 end2 = this.end;
         Vec3 velocity2 = this.velocity;
         Vec3 start2 = this.start;
         PathLookController attention2 = this.attention;
         MovementInputDriver rotation2 = this.rotation;
         WalkPathExecutor.Controls controls2 = this.controls;
         return "PlanStep(controls="
            + controls2
            + ", rotation="
            + rotation2
            + ", attention="
            + attention2
            + ", start="
            + start2
            + ", velocity="
            + velocity2
            + ", end="
            + end2
            + ", endVelocity="
            + endVelocity2
            + ", after="
            + after2
            + ", inputs="
            + inputs2
            + ", index="
            + index2
            + ", swimCapture="
            + swimCapture2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.controls.hashCode();
         idx = idx * 31 + this.rotation.hashCode();
         idx = idx * 31 + this.attention.hashCode();
         idx = idx * 31 + this.start.hashCode();
         idx = idx * 31 + this.velocity.hashCode();
         idx = idx * 31 + this.end.hashCode();
         idx = idx * 31 + this.endVelocity.hashCode();
         idx = idx * 31 + (this.after == null ? 0 : this.after.hashCode());
         idx = idx * 31 + (this.inputs == null ? 0 : this.inputs.hashCode());
         idx = idx * 31 + Integer.hashCode(this.index);
         return idx * 31 + Boolean.hashCode(this.swimCapture);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WalkPathPlanStep)) {
            return false;
         } else {
            WalkPathPlanStep planStep = (WalkPathPlanStep)other;
            if (!Objects.equals(this.controls, planStep.controls)) {
               return false;
            } else if (!Objects.equals(this.rotation, planStep.rotation)) {
               return false;
            } else if (!Objects.equals(this.attention, planStep.attention)) {
               return false;
            } else if (!Objects.equals(this.start, planStep.start)) {
               return false;
            } else if (!Objects.equals(this.velocity, planStep.velocity)) {
               return false;
            } else if (!Objects.equals(this.end, planStep.end)) {
               return false;
            } else if (!Objects.equals(this.endVelocity, planStep.endVelocity)) {
               return false;
            } else if (!Objects.equals(this.after, planStep.after)) {
               return false;
            } else if (!Objects.equals(this.inputs, planStep.inputs)) {
               return false;
            } else {
               return !(this.index != planStep.index) && (this.swimCapture == planStep.swimCapture);
            }
         }
      }
   }
