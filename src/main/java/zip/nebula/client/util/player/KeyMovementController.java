package zip.nebula.client.util.player;
import java.util.Objects;
import net.minecraft.client.KeyMapping;
import zip.nebula.client.util.rotation.core.Rotation;
public final class KeyMovementController {
   public static void releaseMovementKeysDefault(KeyMovementController keyMovementController, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      keyMovementController.releaseMovementKeys(flag);
   }

   public final void applyKeyStates(Boolean boolVal, Boolean boolVal2, Boolean boolVal3, Boolean boolVal4, Boolean boolVal5, Boolean boolVal6, Boolean boolVal7) {
      if (!this.isBlockedByGui()) {
         this.setKeyPressed(MinecraftAccessor.getInstance().options.keyUp, boolVal);
         this.setKeyPressed(MinecraftAccessor.getInstance().options.keyDown, boolVal2);
         this.setKeyPressed(MinecraftAccessor.getInstance().options.keyLeft, boolVal3);
         this.setKeyPressed(MinecraftAccessor.getInstance().options.keyRight, boolVal4);
         this.setKeyPressed(MinecraftAccessor.getInstance().options.keyJump, boolVal5);
         this.setKeyPressed(MinecraftAccessor.getInstance().options.keyShift, boolVal6);
         this.setKeyPressed(MinecraftAccessor.getInstance().options.keySprint, boolVal7);
      }
   }

   public static void moveAlongYawDefault(KeyMovementController keyMovementController, float floatVal, float floatVal2, boolean flag, boolean flag2, boolean flag3, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      if ((idx & 8) != 0) {
         flag2 = false;
      }

      if ((idx & 16) != 0) {
         flag3 = true;
      }

      keyMovementController.moveAlongYaw(floatVal, floatVal2, flag, flag2, flag3);
   }

   private void setKeyPressed(KeyMapping keyMapping, Boolean boolVal) {
      if (Objects.equals(boolVal, true)) {
         InputController.INSTANCE.pressKey(keyMapping);
      } else {
         InputController.INSTANCE.releaseKey(keyMapping);
      }
   }

   public static void applyKeyStatesDefault(
      KeyMovementController keyMovementController, Boolean boolVal, Boolean boolVal2, Boolean boolVal3, Boolean boolVal4, Boolean boolVal5, Boolean boolVal6, Boolean boolVal7, int idx, Object obj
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

      keyMovementController.applyKeyStates(boolVal, boolVal2, boolVal3, boolVal4, boolVal5, boolVal6, boolVal7);
   }

   public final void moveAlongYaw(float floatVal, float floatVal2, boolean flag, boolean flag2, boolean flag3) {
      if (!this.isBlockedByGui()) {
         float amount = Rotation.COMPANION.resolveFactorAlt(floatVal - floatVal2);
         double value = Math.toRadians((double)amount);
         float amount2 = (float)Math.cos(value);
         float amount3 = -((float)Math.sin(value));
         boolean matched = amount2 > 0.4F;
         boolean matched2 = amount2 < -0.3F;
         boolean matched3 = amount3 > 0.3F;
         boolean matched4 = amount3 < -0.3F;
         this.applyKeyStates(matched, matched2, matched3, matched4, flag, flag2, flag3 && matched);
      }
   }

   private boolean isBlockedByGui() {
      if (MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
         return false;
      } else {
         this.releaseMovementKeys(true);
         return true;
      }
   }

   public final void releaseMovementKeys(boolean flag) {
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUp);
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyDown);
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyLeft);
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyRight);
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keySprint);
      if (flag) {
         InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyShift);
      }
   }
}
