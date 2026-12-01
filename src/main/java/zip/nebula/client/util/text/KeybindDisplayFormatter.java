package zip.nebula.client.util.text;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.List;
import kotlin.collections.CollectionsKt;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class KeybindDisplayFormatter {
   public static final KeybindDisplayFormatter INSTANCE = new KeybindDisplayFormatter();

   public final String resolveText(int idx, String str) {
      List listBuilder = CollectionsKt.createListBuilder();
      if ((idx & 2) != 0) {
         listBuilder.add("Ctrl");
      }

      if ((idx & 4) != 0) {
         listBuilder.add("Alt");
      }

      if ((idx & 1) != 0) {
         listBuilder.add("Shift");
      }

      if ((idx & 8) != 0) {
         listBuilder.add("Super");
      }

      listBuilder.add(str);
      return KotlinStringUtils.joinToString(CollectionsKt.build(listBuilder), " + ");
   }

   public final int resolveCount(Key key) {
      return key.getType() == com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM ? this.resolveCountAlt(key.getValue()) : 0;
   }

   public final int getCount() {
      long val = MinecraftAccessor.getInstance().getWindow().handle();
      int idx = 0;

      for (int i = 340; i < 348; i++) {
         if (GLFW.glfwGetKey(val, i) == 1) {
            idx |= this.resolveCountAlt(i);
         }
      }

      return idx;
   }

   public final int resolveCountAlt(int idx) {
      return switch (idx) {
         case 340, 344 -> 1;
         case 341, 345 -> 2;
         case 342, 346 -> 4;
         case 343, 347 -> 8;
         default -> 0;
      };
   }
}
