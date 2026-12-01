package zip.nebula.client.util.player;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.random.Random;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.ChatScreen;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.core.InputInterceptor;
import zip.nebula.client.mixins.input.MixinKeyMapping;

public final class InputController {
   public static final InputController INSTANCE = new InputController();
   public static boolean guardFlag;

   public final boolean isKeyPhysicallyDown(Key key) {
      return switch (key.getType()) {
         case KEYSYM -> GLFW.glfwGetKey(MinecraftAccessor.getInstance().getWindow().handle(), key.getValue()) != 0;
         case MOUSE -> GLFW.glfwGetMouseButton(MinecraftAccessor.getInstance().getWindow().handle(), key.getValue()) != 0;
         case SCANCODE -> false;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final boolean isMappingPhysicallyDown(KeyMapping keyMapping) {
      return this.isKeyPhysicallyDown(this.getBoundKey(keyMapping));
   }


   public final Key getKeyFromCode(int idx) {
      return com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(idx);
   }

   public static boolean isGuardFlag() {
      return guardFlag;
   }

   public static void setGuardFlag(boolean flag) {
      guardFlag = flag;
   }

   public final void releaseAllInputs() {
      this.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
      this.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
      this.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
      this.releaseKey(MinecraftAccessor.getInstance().options.keyShift);
      this.releaseMovementKeys();
   }

   public final MixinKeyMapping pressKey(KeyMapping keyMapping) {
      MixinKeyMapping mixinKeyMapping = (MixinKeyMapping)keyMapping;
      if (!keyMapping.isDown()) {
         int clickCount = mixinKeyMapping.getClickCount();
         mixinKeyMapping.setClickCount(clickCount + 1);
      }

      keyMapping.setDown(true);
      return mixinKeyMapping;
   }

   public final Key getBoundKey(KeyMapping keyMapping) {
      return ((MixinKeyMapping)keyMapping).getKey();
   }

   public final MixinKeyMapping releaseKey(KeyMapping keyMapping) {
      MixinKeyMapping mixinKeyMapping = (MixinKeyMapping)keyMapping;
      keyMapping.setDown(false);
      return mixinKeyMapping;
   }

   public final void rightClick() {
      if (MinecraftAccessor.getInstance().gui.overlay() == null
         && (MinecraftAccessor.getInstance().gui.screen() == null || MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen)) {
         this.clickKey(MinecraftAccessor.getInstance().options.keyUse);
      }
   }

   public final MixinKeyMapping clickKey(KeyMapping keyMapping) {
      MixinKeyMapping mixinKeyMapping = (MixinKeyMapping)keyMapping;
      int clickCount = mixinKeyMapping.getClickCount();
      mixinKeyMapping.setClickCount(clickCount + 1);
      return mixinKeyMapping;
   }

   public final MixinKeyMapping resetKey(KeyMapping keyMapping) {
      MixinKeyMapping mixinKeyMapping = (MixinKeyMapping)keyMapping;
      InputInterceptor.onVirtualKeyReset(keyMapping);
      mixinKeyMapping.setClickCount(0);
      keyMapping.setDown(false);
      return mixinKeyMapping;
   }

   public final List getMappingsForKey(Key key) {
      List list = (List)MixinKeyMapping.getKeysMap().get(key);
      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      return list;
   }

   public final void setClickCount(KeyMapping keyMapping, int idx) {
      InputInterceptor.onVirtualKeyReset(keyMapping);
      ((MixinKeyMapping)keyMapping).setClickCount(idx);
   }

   public final int getClickCount(KeyMapping keyMapping) {
      return ((MixinKeyMapping)keyMapping).getClickCount();
   }

   public final void leftClick() {
      if (MinecraftAccessor.getInstance().gui.overlay() == null
         && (MinecraftAccessor.getInstance().gui.screen() == null || MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen)) {
         this.clickKey(MinecraftAccessor.getInstance().options.keyAttack);
      }
   }

   public final void releaseMovementKeys() {
      this.releaseKey(MinecraftAccessor.getInstance().options.keyUp);
      this.releaseKey(MinecraftAccessor.getInstance().options.keyDown);
      this.releaseKey(MinecraftAccessor.getInstance().options.keyLeft);
      this.releaseKey(MinecraftAccessor.getInstance().options.keyRight);
   }

   static {
      setGuardFlag(false);
   }

   public static final class CpsClicker {
      public int minCps;
      public int maxCps;
      public double clickAccumulator;
      public boolean isFirstClick;

      public final void setMinCps(int minCps2) {
         this.minCps = minCps2;
      }

      public final void chargeAccumulator() {
         if (!this.isFirstClick) {
            this.clickAccumulator = Math.min(this.clickAccumulator + ((double)this.minCps + Random.Default.nextDouble() * (double)(this.maxCps - this.minCps)) / 20.0, 1.0);
         }
      }

      public final void reset() {
         this.clickAccumulator = 0.0;
         this.isFirstClick = true;
      }

      public final boolean tickRightClick() {
         int idx = this.pollClickCount();

         for (int i = 0; i < idx; i++) {
            InputController.INSTANCE.rightClick();
         }

         return idx > 0;
      }

      public final void setMaxCps(int maxCps2) {
         this.maxCps = maxCps2;
      }

      public final boolean tickLeftClick() {
         int idx = this.pollClickCount();

         for (int i = 0; i < idx; i++) {
            InputController.INSTANCE.leftClick();
         }

         return idx > 0;
      }

      public final int pollClickCount() {
         if (this.isFirstClick) {
            this.isFirstClick = false;
            this.clickAccumulator = 1.0;
         } else {
            double value = (double)this.minCps + Random.Default.nextDouble() * (double)(this.maxCps - this.minCps);
            this.clickAccumulator += value / 20.0;
         }

         int clickAccumulator2 = (int)this.clickAccumulator;
         this.clickAccumulator -= (double)clickAccumulator2;
         return clickAccumulator2;
      }

      public CpsClicker(int minCps2, int maxCps2) {
         this.minCps = minCps2;
         this.maxCps = maxCps2;
         this.isFirstClick = true;
      }
   }

   
}
