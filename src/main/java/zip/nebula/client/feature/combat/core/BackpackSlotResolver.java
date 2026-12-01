package zip.nebula.client.feature.combat.core;

import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class BackpackSlotResolver {
   private static final Integer resolveSlotResolver(int idx) {
      List slots = MinecraftAccessor.getPlayer().containerMenu.slots;
      int index = 0;
      int index2 = 0;
      Iterator it = slots.iterator();

      int index3;
      index3 = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         Slot slot = (Slot)obj;
         if (slot.container instanceof Inventory && slot.getContainerSlot() == idx) {
            index3 = index2;
            break;
         }

         index2++;
      }

      Integer intVal = index3;
      index = intVal.intValue();
      return index >= 0 ? intVal : null;
   }

   public static final Integer resolveSlotResolverNow(int idx) {
      return resolveSlotResolver(idx);
   }
}
