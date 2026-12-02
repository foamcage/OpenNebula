package zip.nebula.client.feature.dojo;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.wardrobe.StashedKit;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.core.BackpackSlotResolver;
import zip.nebula.client.feature.combat.core.StashedItem;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionMenuTask;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
public final class DojoBackpackStashStep extends CrimsonFactionMenuTask {
   public final Integer count;
   public int counter;
   public final HashMap cacheMap;
   public int activeCounter;
   public StashedItem stashedItem;
   public final HashMap activeCacheMap;

   public DojoBackpackStashStep(Integer count2) {
      super("/bp " + (count2 != null ? count2 : 1));
      this.count = count2;
      this.counter = this.count != null ? this.count : 1;
      this.cacheMap = new HashMap();
      this.activeCounter = -1;
      this.activeCacheMap = new HashMap();
   }

   @Override
   public boolean hasPendingFollowUp() {
      return this.activeCounter >= 0;
   }

   @Override
   public TaskStepResult consumePendingFollowUp() {
      this.activeCounter = -1;
      this.stashedItem = null;
      return null;
   }

   @Override
   public TaskStepResult onMenuOpenFailed() {
      return this.resolveStepResult();
   }

   @Override
   public TaskStepResult processMenuContents(String str, List list) {
      if (!str.endsWith("(Slot #" + this.counter + ")")) {
         return this.resolveStepResult();
      } else {
         Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
         if (this.stashedItem != null) {
            StashedItem stashedItem2 = this.stashedItem;
            this.stashedItem = null;
            ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(list, stashedItem2.getBackpackSlot());
            if (!(orNull != null) || (orNull.isEmpty())) {
               return this.resolveStepResultAlt(stashedItem2);
            }
         }

         if (this.activeCounter >= 0) {
            return this.resolveStepResult(list);
         } else {
            Iterable intRange = new IntRange(0, 35);
            Collection list2 = new ArrayList();

            for (Object item : intRange) {
               int idx = ((Number)item).intValue();
               if (idx != 8 && !this.activeCacheMap.containsKey(idx) && !inventory.getItem(idx).isEmpty()) {
                  list2.add(item);
               }
            }

            List list3 = (List)list2;
            if (!list3.isEmpty()) {
               Iterable iterable = RangesKt.until(9, list.size());
               int index;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  index = 0;
               } else {
                  int index2 = 0;
                  Iterator it = iterable.iterator();

                  while (it.hasNext()) {
                     int index3 = ((IntIterator)it).nextInt();
                     if (((ItemStack)list.get(index3)).isEmpty()) {
                        if (++index2 < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  index = index2;
               }

               int index4 = index;
               StateLogger actionLogger = this.getActionLogger();
               int counter2 = this.counter;
               int count2 = list3.size();
               HashMap activeCacheMap2 = this.activeCacheMap;
               int index5 = count2;
               int index6 = counter2;
               actionLogger.log("Backpack " + index6 + " has " + index4 + " free slots for the " + index5 + " items left, refused " + activeCacheMap2);
               if (index4 >= list3.size()) {
                  this.activeCounter = ((Number)CollectionsKt.first(list3)).intValue();
                  if (KotlinReflectBridge.unboxInt(this.cacheMap.merge(this.activeCounter, 1, ((java.util.function.BiFunction) (arg, obj) -> DojoBackpackStashStep.dispatchComposeContent(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)))) > 2) {
                     Map activeCacheMap3 = this.activeCacheMap;
                     Integer activeCounter2 = this.activeCounter;
                     String text = NebulaRuntime.parseTextSecondary(inventory.getItem(this.activeCounter).getHoverName().getString());
                     activeCacheMap3.put(activeCounter2, text);
                     this.activeCounter = -1;
                     return TaskStepResult.Running.INSTANCE;
                  } else {
                     CrimsonFactionMenuTask crimsonFactionMenuTask = this;
                     Integer intVal = BackpackSlotResolver.resolveSlotResolverNow(this.activeCounter);
                     if (intVal != null) {
                        CrimsonFactionMenuTask.processCrimsonFactionMenuTask(crimsonFactionMenuTask, intVal, false, 2, null);
                        return TaskStepResult.Running.INSTANCE;
                     } else {
                        return new TaskStepResult.Failed("No menu slot for inventory slot " + this.activeCounter);
                     }
                  }
               } else if (this.count != null) {
                  return new TaskStepResult.Failed("Backpack " + this.count + " holds part of the kit and has no room for the rest");
               } else {
                  StashedKit statePrimary = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
                  Collection collection = statePrimary != null ? statePrimary.getItems() : null;
                  return collection == null || collection.isEmpty() ? this.resolveStepResult() : new TaskStepResult.Failed("Backpack " + this.counter + " filled up");
               }
            } else if (!this.activeCacheMap.isEmpty()) {
               return new TaskStepResult.Failed(
                  "Backpacks won't take "
                     + KotlinStdlib.joinToString(this.activeCacheMap.values(), null, null, null, 0, null, null, 63)
                     + ", take it out before the Dojo"
               );
            } else {
               NebulaChatLogger.logText("Faction Dojo Kit", "Everything is in backpack " + this.counter);
               return this.finishMenuTask();
            }
         }
      }
   }

   private TaskStepResult resolveStepResult(List list) {
      ItemStack carried = MinecraftAccessor.getPlayer().containerMenu.getCarried();
      int activeCounter2 = this.activeCounter;
      this.activeCounter = -1;
      if (carried.isEmpty()) {
         return TaskStepResult.Running.INSTANCE;
      } else {
         Iterable iterable = RangesKt.until(9, list.size());
         Iterator it = iterable.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               int idx = ((Number)item).intValue();
               if (!((ItemStack)list.get(idx)).isEmpty()) {
                  continue;
               }

               obj = (Integer)item;
               break;
            }

         if (obj != null) {
            int index = ((Number)(obj)).intValue();
            StashedItem stashedItem2 = new StashedItem(activeCounter2, index, NebulaRuntime.parseTextSecondary(carried.getHoverName().getString()));
            CrimsonFactionProgressStore.INSTANCE.applyTransformCallback(((kotlin.jvm.functions.Function1) stashedKit -> DojoBackpackStashStep.resolveBackpackState(this, stashedItem2, (StashedKit) stashedKit)));
            this.stashedItem = stashedItem2;
            CrimsonFactionMenuTask.processCrimsonFactionMenuTask(this, index, false, 2, null);
            return TaskStepResult.Running.INSTANCE;
         } else {
            return new TaskStepResult.Failed("Backpack " + this.counter + " filled up");
         }
      }
   }

   private TaskStepResult resolveStepResultAlt(StashedItem stashedItem2) {
      CrimsonFactionProgressStore.INSTANCE.applyTransformCallback(((kotlin.jvm.functions.Function1) stashedKit -> DojoBackpackStashStep.resolveBackpackState(stashedItem2, (StashedKit) stashedKit)));
      this.activeCacheMap.put(stashedItem2.getSlot(), stashedItem2.getName());
      NebulaChatLogger.logText("Faction Dojo Kit", "Backpack " + this.counter + " wouldn't take the " + stashedItem2.getName());
      if (!MinecraftAccessor.getPlayer().containerMenu.getCarried().isEmpty()) {
         CrimsonFactionMenuTask crimsonFactionMenuTask = this;
         Integer intVal = BackpackSlotResolver.resolveSlotResolverNow(stashedItem2.getSlot());
         if (intVal == null) {
            return new TaskStepResult.Failed("The " + stashedItem2.getName() + " is stuck on the cursor");
         }

         CrimsonFactionMenuTask.processCrimsonFactionMenuTask(crimsonFactionMenuTask, intVal, false, 2, null);
      }

      return TaskStepResult.Running.INSTANCE;
   }

   private TaskStepResult resolveStepResult() {
      int counter2 = this.counter;
      String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
      Integer count2 = this.count;
      String str = textAlt;
      int idx = counter2;
      NebulaChatLogger.logText("Faction Dojo Kit", "Backpack " + idx + " won't do, the menu up is '" + str + "', resumed " + count2);
      if (this.count != null) {
         return new TaskStepResult.Failed("Backpack " + this.count + " holds part of the kit and didn't open");
      } else {
         this.counter++;
         if (this.counter > 18) {
            return new TaskStepResult.Failed("No backpack has an empty slot for each item");
         } else {
            this.openMenuByName("/bp " + this.counter);
            return TaskStepResult.Running.INSTANCE;
         }
      }
   }

   public static final Integer dispatchComposeContent(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   public static final StashedKit resolveBackpackState(DojoBackpackStashStep dojoBackpackStashStep, StashedItem stashedItem2, StashedKit stashedKit) {
      return StashedKit.copyWithDefaults(stashedKit, null, null, null, null, dojoBackpackStashStep.counter, CollectionsKt.plus(stashedKit.getItems(), stashedItem2), 15, null);
   }

   public static final StashedKit resolveBackpackState(StashedItem stashedItem2, StashedKit stashedKit) {
      return StashedKit.copyWithDefaults(stashedKit, null, null, null, null, null, CollectionsKt.minus(stashedKit.getItems(), stashedItem2), 31, null);
   }


}
