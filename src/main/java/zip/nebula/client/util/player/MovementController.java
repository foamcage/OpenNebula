package zip.nebula.client.util.player;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.ClientInput;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.failsafes.FailsafeReactionPlayer;
public final class MovementController {
   public static final MovementController INSTANCE = new MovementController();
   public static boolean isMovementLocked;
   public static long movementLockStartNanos;
   public static int guardToken;

   public final void setMovementLocked(boolean flag) {
      if (flag && !isMovementLocked) {
         movementLockStartNanos = System.nanoTime();
      }

      isMovementLocked = flag;
   }

   public static int getGuardSeed() {
      return 0;
   }

   public final void moveAlongYaw(float floatVal, float floatVal2, boolean flag, boolean flag2, boolean flag3) {
      float amount = Mth.wrapDegrees(floatVal - floatVal2);
      double value = Math.toRadians((double)amount);
      float amount2 = (float)Math.cos(value);
      float amount3 = -((float)Math.sin(value));
      boolean matched = amount2 > 0.4F;
      boolean matched2 = amount2 < -0.3F;
      boolean matched3 = amount3 > 0.3F;
      boolean matched4 = amount3 < -0.3F;
      boolean matched5 = flag3 && matched;
      MovementController.OverrideClientInput.INSTANCE.setOverrides(matched, matched2, matched3, matched4, flag, flag2, matched5);
   }

   public static void moveAlongYawDefault(MovementController movementController, float floatVal, float floatVal2, boolean flag, boolean flag2, boolean flag3, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      if ((idx & 8) != 0) {
         flag2 = false;
      }

      if ((idx & 16) != 0) {
         flag3 = true;
      }

      movementController.moveAlongYaw(floatVal, floatVal2, flag, flag2, flag3);
   }

   public static int getGuardToken() {
      return guardToken;
   }

   public static void setGuardToken(int idx) {
      guardToken = idx;
   }

   public final boolean isMovementLocked() {
      return isMovementLocked;
   }

   public final long getMovementLockStartNanos() {
      return movementLockStartNanos;
   }

   static {
      setGuardToken(37);
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (!(MinecraftAccessor.getPlayer().input instanceof MovementController.OverrideClientInput)) {
         MinecraftAccessor.getPlayer().input = MovementController.OverrideClientInput.INSTANCE;
      }
   }

   public static final class OverrideClientInput extends ClientInput {
      public static final MovementController.OverrideClientInput INSTANCE = new MovementController.OverrideClientInput();
      public static int[] guardTable;

      public static int[] getGuardTable() {
         return guardTable;
      }

      public static void setOverridesDefault(
         MovementController.OverrideClientInput overrideClientInput, Boolean boolVal, Boolean boolVal2, Boolean boolVal3, Boolean boolVal4, Boolean boolVal5, Boolean boolVal6, Boolean boolVal7, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            boolVal = MovementController.OverrideClientInput.Overrides.INSTANCE.isForward();
         }

         if ((idx & 2) != 0) {
            boolVal2 = MovementController.OverrideClientInput.Overrides.INSTANCE.isBackward();
         }

         if ((idx & 4) != 0) {
            boolVal3 = MovementController.OverrideClientInput.Overrides.INSTANCE.isLeft();
         }

         if ((idx & 8) != 0) {
            boolVal4 = MovementController.OverrideClientInput.Overrides.INSTANCE.isRight();
         }

         if ((idx & 16) != 0) {
            boolVal5 = MovementController.OverrideClientInput.Overrides.INSTANCE.isJump();
         }

         if ((idx & 32) != 0) {
            boolVal6 = MovementController.OverrideClientInput.Overrides.INSTANCE.isSneak();
         }

         if ((idx & 64) != 0) {
            boolVal7 = MovementController.OverrideClientInput.Overrides.INSTANCE.isSprint();
         }

         overrideClientInput.setOverrides(boolVal, boolVal2, boolVal3, boolVal4, boolVal5, boolVal6, boolVal7);
      }

      public final void setInputStates(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7) {
         this.setOverrides(flag, flag2, flag3, flag4, flag5, flag6, flag7);
      }

      public static void setGuardTable(int[] idxs) {
         guardTable = idxs;
      }

      public final void stopNonSneakMovement() {
         setOverridesDefault(this, false, false, false, false, false, null, false, 32, null);
      }

      public final void stopAllMovement() {
         this.setOverrides(false, false, false, false, false, false, false);
      }

      public static void setInputStatesDefault(
         MovementController.OverrideClientInput overrideClientInput, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            Boolean isForward = MovementController.OverrideClientInput.Overrides.INSTANCE.isForward();
            flag = isForward != null ? isForward : false;
         }

         if ((idx & 2) != 0) {
            Boolean isBackward = MovementController.OverrideClientInput.Overrides.INSTANCE.isBackward();
            flag2 = isBackward != null ? isBackward : false;
         }

         if ((idx & 4) != 0) {
            Boolean isLeft = MovementController.OverrideClientInput.Overrides.INSTANCE.isLeft();
            flag3 = isLeft != null ? isLeft : false;
         }

         if ((idx & 8) != 0) {
            Boolean isRight = MovementController.OverrideClientInput.Overrides.INSTANCE.isRight();
            flag4 = isRight != null ? isRight : false;
         }

         if ((idx & 16) != 0) {
            Boolean isJump = MovementController.OverrideClientInput.Overrides.INSTANCE.isJump();
            flag5 = isJump != null ? isJump : false;
         }

         if ((idx & 32) != 0) {
            Boolean isSneak = MovementController.OverrideClientInput.Overrides.INSTANCE.isSneak();
            flag6 = isSneak != null ? isSneak : false;
         }

         if ((idx & 64) != 0) {
            Boolean isSprint = MovementController.OverrideClientInput.Overrides.INSTANCE.isSprint();
            flag7 = isSprint != null ? isSprint : false;
         }

         overrideClientInput.setInputStates(flag, flag2, flag3, flag4, flag5, flag6, flag7);
      }

      public final void releaseNonSneakOverrides() {
         setOverridesDefault(this, null, null, null, null, null, null, null, 32, null);
      }

      public final void setOverrides(Boolean boolVal, Boolean boolVal2, Boolean boolVal3, Boolean boolVal4, Boolean boolVal5, Boolean boolVal6, Boolean boolVal7) {
         MovementController.OverrideClientInput.Overrides.INSTANCE.setForward(boolVal);
         MovementController.OverrideClientInput.Overrides.INSTANCE.setBackward(boolVal2);
         MovementController.OverrideClientInput.Overrides.INSTANCE.setLeft(boolVal3);
         MovementController.OverrideClientInput.Overrides.INSTANCE.setRight(boolVal4);
         MovementController.OverrideClientInput.Overrides.INSTANCE.setJump(boolVal5);
         MovementController.OverrideClientInput.Overrides.INSTANCE.setSneak(boolVal6);
         MovementController.OverrideClientInput.Overrides.INSTANCE.setSprint(boolVal7);
      }

      public final void clearAllOverrides() {
         this.setOverrides(null, null, null, null, null, null, null);
      }

      public static void setExclusiveInputsDefault(
         MovementController.OverrideClientInput overrideClientInput, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            flag = false;
         }

         if ((idx & 2) != 0) {
            flag2 = false;
         }

         if ((idx & 4) != 0) {
            flag3 = false;
         }

         if ((idx & 8) != 0) {
            flag4 = false;
         }

         if ((idx & 16) != 0) {
            flag5 = false;
         }

         if ((idx & 32) != 0) {
            flag6 = false;
         }

         if ((idx & 64) != 0) {
            flag7 = false;
         }

         overrideClientInput.setExclusiveInputs(flag, flag2, flag3, flag4, flag5, flag6, flag7);
      }

      static {
         setGuardTable(new int[4]);
      }

      @Override
      public void tick() {
         Boolean isForward = MovementController.OverrideClientInput.Overrides.INSTANCE.isForward();
         boolean flag = isForward != null ? isForward : MinecraftAccessor.getInstance().options.keyUp.isDown();
         Boolean isBackward = MovementController.OverrideClientInput.Overrides.INSTANCE.isBackward();
         boolean matched = isBackward != null ? isBackward : MinecraftAccessor.getInstance().options.keyDown.isDown();
         Boolean isLeft = MovementController.OverrideClientInput.Overrides.INSTANCE.isLeft();
         boolean matched2 = isLeft != null ? isLeft : MinecraftAccessor.getInstance().options.keyLeft.isDown();
         Boolean isRight = MovementController.OverrideClientInput.Overrides.INSTANCE.isRight();
         boolean matched3 = isRight != null ? isRight : MinecraftAccessor.getInstance().options.keyRight.isDown();
         Boolean isJump = MovementController.OverrideClientInput.Overrides.INSTANCE.isJump();
         boolean matched4 = isJump != null ? isJump : MinecraftAccessor.getInstance().options.keyJump.isDown();
         Boolean isSneak = MovementController.OverrideClientInput.Overrides.INSTANCE.isSneak();
         boolean matched5 = isSneak != null ? isSneak : MinecraftAccessor.getInstance().options.keyShift.isDown();
         Boolean isSprint = MovementController.OverrideClientInput.Overrides.INSTANCE.isSprint();
         this.keyPresses = FailsafeReactionPlayer.INSTANCE.resolveActive(
            new Input(flag, matched, matched2, matched3, matched4, matched5, isSprint != null ? isSprint : MinecraftAccessor.getInstance().options.keySprint.isDown())
         );
         float amount = this.keyPresses.forward() == this.keyPresses.backward() ? 0.0F : (this.keyPresses.forward() ? 1.0F : -1.0F);
         float amount2 = this.keyPresses.left() == this.keyPresses.right() ? 0.0F : (this.keyPresses.left() ? 1.0F : -1.0F);
         this.moveVector = new Vec2(amount2, amount).normalized();
      }

      public final void setExclusiveInputs(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7) {
         this.setOverrides(flag, flag2, flag3, flag4, flag5, flag6, flag7);
      }

      public static final class Overrides {
         public static final MovementController.OverrideClientInput.Overrides INSTANCE = new MovementController.OverrideClientInput.Overrides();
         public static Boolean forward;
         public static Boolean backward;
         public static Boolean left;
         public static Boolean right;
         public static Boolean jump;
         public static Boolean sneak;
         public static Boolean sprint;

         public final void setForward(Boolean boolVal) {
            forward = boolVal;
         }

         public final void setLeft(Boolean boolVal) {
            left = boolVal;
         }

         public final Boolean isSneak() {
            return sneak;
         }

         public final void setRight(Boolean boolVal) {
            right = boolVal;
         }

         public final MovementController.OverrideClientInput.OverridesSnapshot captureSnapshot() {
            return new MovementController.OverrideClientInput.OverridesSnapshot(
               forward, backward, left, right, jump, sneak, sprint
            );
         }

         public final Boolean isJump() {
            return jump;
         }

         public final Boolean isRight() {
            return right;
         }

         public final Boolean isForward() {
            return forward;
         }

         public final Boolean isLeft() {
            return left;
         }

         public final Boolean isSprint() {
            return sprint;
         }

         public final void releaseMatchingSnapshot(MovementController.OverrideClientInput.OverridesSnapshot overridesSnapshot) {
            MovementController.OverrideClientInput.INSTANCE
               .setOverrides(
                  forward != null && overridesSnapshot.isForward() != null ? forward : null,
                  backward != null && overridesSnapshot.isBackward() != null ? backward : null,
                  left != null && overridesSnapshot.isLeft() != null ? left : null,
                  right != null && overridesSnapshot.isRight() != null ? right : null,
                  jump != null && overridesSnapshot.isJump() != null ? jump : null,
                  sneak != null && overridesSnapshot.isSneak() != null ? sneak : null,
                  sprint != null && overridesSnapshot.isSprint() != null ? sprint : null
               );
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof MovementController.OverrideClientInput.Overrides);
         }

         @Override
         public String toString() {
            return "Overrides";
         }

         @Override
         public int hashCode() {
            return 1587872504;
         }

         public final void setBackward(Boolean boolVal) {
            backward = boolVal;
         }

         public final void setSneak(Boolean boolVal) {
            sneak = boolVal;
         }

         public final Boolean isBackward() {
            return backward;
         }

         public final void setJump(Boolean boolVal) {
            jump = boolVal;
         }

         public final void setSprint(Boolean boolVal) {
            sprint = boolVal;
         }
      }

      public static final class OverridesSnapshot {
         public Boolean forward;
         public Boolean backward;
         public Boolean left;
         public Boolean right;
         public Boolean jump;
         public Boolean sneak;
         public Boolean sprint;

         public OverridesSnapshot(Boolean forward2, Boolean backward2, Boolean left2, Boolean right2, Boolean jump2, Boolean sneak2, Boolean sprint2) {
            this.forward = forward2;
            this.backward = backward2;
            this.left = left2;
            this.right = right2;
            this.jump = jump2;
            this.sneak = sneak2;
            this.sprint = sprint2;
         }

         public OverridesSnapshot(
            Boolean boolVal, Boolean boolVal2, Boolean boolVal3, Boolean boolVal4, Boolean boolVal5, Boolean boolVal6, Boolean boolVal7, int idx, DefaultConstructorMarker defaultMarker
         ) {
            if ((idx & 1) != 0) {
               boolVal = null;
            }

            if ((idx & 2) != 0) {
               boolVal2 = null;
            }

            if ((idx & 4) != 0) {
               boolVal3 = null;
            }

            if ((idx & 8) != 0) {
               boolVal4 = null;
            }

            if ((idx & 16) != 0) {
               boolVal5 = null;
            }

            if ((idx & 32) != 0) {
               boolVal6 = null;
            }

            if ((idx & 64) != 0) {
               boolVal7 = null;
            }

            this(boolVal, boolVal2, boolVal3, boolVal4, boolVal5, boolVal6, boolVal7);
         }

         public final Boolean isForward() {
            return this.forward;
         }

         public final Boolean isBackward() {
            return this.backward;
         }

         public final Boolean isLeft() {
            return this.left;
         }

         public final Boolean isRight() {
            return this.right;
         }

         public final Boolean isJump() {
            return this.jump;
         }

         public final Boolean isSneak() {
            return this.sneak;
         }

         public final Boolean isSprint() {
            return this.sprint;
         }

         @Override
         public String toString() {
            Boolean sprint2 = this.sprint;
            Boolean sneak2 = this.sneak;
            Boolean jump2 = this.jump;
            Boolean right2 = this.right;
            Boolean left2 = this.left;
            Boolean backward2 = this.backward;
            Boolean forward2 = this.forward;
            return "OverridesSnapshot(forward="
               + forward2
               + ", backward="
               + backward2
               + ", left="
               + left2
               + ", right="
               + right2
               + ", jump="
               + jump2
               + ", sneak="
               + sneak2
               + ", sprint="
               + sprint2
               + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.forward == null ? 0 : this.forward.hashCode();
            idx = idx * 31 + (this.backward == null ? 0 : this.backward.hashCode());
            idx = idx * 31 + (this.left == null ? 0 : this.left.hashCode());
            idx = idx * 31 + (this.right == null ? 0 : this.right.hashCode());
            idx = idx * 31 + (this.jump == null ? 0 : this.jump.hashCode());
            idx = idx * 31 + (this.sneak == null ? 0 : this.sneak.hashCode());
            return idx * 31 + (this.sprint == null ? 0 : this.sprint.hashCode());
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof MovementController.OverrideClientInput.OverridesSnapshot)) {
               return false;
            } else {
               MovementController.OverrideClientInput.OverridesSnapshot overridesSnapshot = (MovementController.OverrideClientInput.OverridesSnapshot)other;
               if (!Objects.equals(this.forward, overridesSnapshot.forward)) {
                  return false;
               } else if (!Objects.equals(this.backward, overridesSnapshot.backward)) {
                  return false;
               } else if (!Objects.equals(this.left, overridesSnapshot.left)) {
                  return false;
               } else if (!Objects.equals(this.right, overridesSnapshot.right)) {
                  return false;
               } else if (!Objects.equals(this.jump, overridesSnapshot.jump)) {
                  return false;
               } else {
                  return (Objects.equals(this.sneak, overridesSnapshot.sneak)) && (Objects.equals(this.sprint, overridesSnapshot.sprint));
               }
            }
         }

         public OverridesSnapshot() {
            this(null, null, null, null, null, null, null, 127, null);
         }
      }
   }
}
