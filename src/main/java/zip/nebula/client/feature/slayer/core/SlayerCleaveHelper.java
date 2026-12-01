package zip.nebula.client.feature.slayer.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Map;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class SlayerCleaveHelper {
   public static final SlayerCleaveHelper INSTANCE = new SlayerCleaveHelper();

   public final Double getAmount() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         ItemStack mainHandItem = player.getMainHandItem();
         if (mainHandItem != null) {
            ItemStack stack = mainHandItem;
            Map map = SkyBlockItemUtils.resolveEntriesSecondary(stack);
            if (map != null) {
               Integer intVal = (Integer)map.get("cleave");
               if (intVal != null) {
                  int idx = intVal;

                  return switch (idx) {
                     case 1 -> 3.5;
                     case 2 -> 4.0;
                     case 3 -> 4.5;
                     case 4 -> 5.0;
                     case 5 -> 5.5;
                     case 6 -> 6.0;
                     default -> 0.0;
                  };
               }
            }

            return null;
         }
      }

      return null;
   }
}
