package zip.nebula.client.skyblock.menu;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import kotlin.collections.ArraysKt;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import zip.nebula.client.mixins.gui.MixinAbstractSignEditScreen;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class SignInputHelper {
   public static final SignInputHelper INSTANCE = new SignInputHelper();

   public final void setTextArray(String... strs) {
      if (MinecraftAccessor.getInstance().gui.screen() instanceof AbstractSignEditScreen) {
         MixinAbstractSignEditScreen mixinAbstractSignEditScreen = (MixinAbstractSignEditScreen)MinecraftAccessor.getInstance().gui.screen();
         Iterator it = ArraysKt.take(strs, 4).iterator();
         int idx = 0;

         while (it.hasNext()) {
            int index = idx++;
            String str = (String)it.next();
            mixinAbstractSignEditScreen.setLine(index);
            mixinAbstractSignEditScreen.invokeSetMessage(str);
         }
      }
   }
}
