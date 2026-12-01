package zip.nebula.client.util.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import org.lwjgl.glfw.GLFW;

public final class MinecraftAccessor {


   public static final Minecraft getMinecraft() {
      return Minecraft.getInstance();
   }


   public static final float getWindowContentScale() {
      float[] floatVals = new float[1];
      GLFW.glfwGetWindowContentScale(getInstance().getWindow().handle(), floatVals, new float[1]);
      return floatVals[0];
   }

   static {
   }

   public static final LocalPlayer getPlayer() {
      return getInstance().player;
   }

   public static final Minecraft getInstance() {
      return Minecraft.getInstance();
   }

   public static final ClientLevel getLevel() {
      return getInstance().level;
   }
}
