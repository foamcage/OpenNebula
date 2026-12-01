package zip.nebula.client.feature.dojo;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.wardrobe.StashedKit;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import zip.nebula.client.feature.combat.core.BackpackSlotResolver;
import zip.nebula.client.feature.combat.core.StashedItem;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionMenuTask;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
public final class DojoKitManager {
   public static final DojoKitManager.Companion COMPANION = new DojoKitManager.Companion(null);
   public final ArrayDeque queue;
   public final Function0 actionCallback;
   public CrimsonFactionMenuTask dojoKitStep;
   public static final List ITEMS;

   public DojoKitManager(ArrayDeque queue2, Function0 actionCallback2) {
      this.queue = queue2;
      this.actionCallback = actionCallback2;
   }

   public final TaskStepResult getStepResult() {
      CrimsonFactionMenuTask dojoKitStep2 = this.dojoKitStep;
      if (this.dojoKitStep == null) {
         dojoKitStep2 = (CrimsonFactionMenuTask)this.queue.removeFirstOrNull();
         if (dojoKitStep2 != null) {
            CrimsonFactionMenuTask crimsonFactionMenuTask = dojoKitStep2;
            this.dojoKitStep = crimsonFactionMenuTask;
            crimsonFactionMenuTask.reopenCurrentMenu();
            dojoKitStep2 = crimsonFactionMenuTask;
         } else {
            dojoKitStep2 = null;
         }

         if (dojoKitStep2 == null) {
            String str = (String)this.actionCallback.invoke();
            TaskStepResult taskStepResult;
            if (str != null) {
               String text = str;
               taskStepResult = new TaskStepResult.Failed(text);
            } else {
               taskStepResult = TaskStepResult.Done.INSTANCE;
            }

            return taskStepResult;
         }
      }

      CrimsonFactionMenuTask crimsonFactionMenuTask2 = dojoKitStep2;
      TaskStepResult taskStepResult2 = crimsonFactionMenuTask2.tickMenuTask();
      TaskStepResult taskStepResult3;
      if (Objects.equals(taskStepResult2, TaskStepResult.Running.INSTANCE)) {
         taskStepResult3 = taskStepResult2;
      } else if (Objects.equals(taskStepResult2, TaskStepResult.Done.INSTANCE)) {
         this.dojoKitStep = null;
         taskStepResult3 = TaskStepResult.Running.INSTANCE;
      } else {
         if (!(taskStepResult2 instanceof TaskStepResult.Failed)) {
            throw new NoWhenBranchMatchedException();
         }

         taskStepResult3 = taskStepResult2;
      }

      return taskStepResult3;
   }

   public final void updateDojoKit() {
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
   }

   public DojoKitManager(ArrayDeque arrayDeque, Function0 action, DefaultConstructorMarker defaultMarker) {
      this(arrayDeque, action);
   }

   public static final List getITEMS() {
      return ITEMS;
   }

   static {
      EquipmentSlot[] equipmentSlots = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
      ITEMS = CollectionsKt.listOf(equipmentSlots);
   }

   public static final class Companion {
      public Companion() {
      }

      public final DojoKitManager getDojoKitManager() {
         List listBuilder = CollectionsKt.createListBuilder();
         if (DojoKitManager.COMPANION.shouldCompanion()) {
            listBuilder.add(new DojoWardrobeKitStep(true, null));
         }

         Integer intVal;
         List list;
         label28: {
            listBuilder.add(new DojoWardrobeKitStep(false, null));
            listBuilder.add(new DojoPetDespawnStep(false));
            list = listBuilder;
            StashedKit statePrimary = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
            if (statePrimary != null) {
               StashedKit stashedKit = statePrimary;
               boolean flag = !stashedKit.getItems().isEmpty();
               list = listBuilder;
               StashedKit stashedKit2 = flag ? stashedKit : null;
               if ((flag ? stashedKit : null) != null) {
                  intVal = stashedKit2.getBackpack();
                  break label28;
               }
            }

            intVal = null;
         }

         Integer intVal2 = intVal;
         list.add(new DojoBackpackStashStep(intVal2));
         List list2 = CollectionsKt.build(listBuilder);
         int count = list2.size();
         boolean matched = this.shouldCompanion();
         StashedKit statePrimary2 = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
         boolean matched2 = matched;
         int idx = count;
         NebulaChatLogger.logText("Faction Dojo Kit", "Taking the kit off in " + idx + " menus, armor on " + matched2 + ", already away: " + statePrimary2);
         return new DojoKitManager(new ArrayDeque(list2), ((kotlin.jvm.functions.Function0) DojoKitManager.Companion::formatText), null);
      }

      public final DojoKitManager getDojoKitManagerNow() {
         StashedKit statePrimary = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
         if (statePrimary == null) {
            statePrimary = new StashedKit(null, null, null, null, null, null, 63, null);
         }

         StashedKit stashedKit = statePrimary;
         List listBuilder = CollectionsKt.createListBuilder();
         Integer backpack = stashedKit.getBackpack();
         if (backpack != null) {
            Integer intVal = backpack;
            int idx = intVal.intValue();
            Integer intVal2 = !stashedKit.getItems().isEmpty() ? intVal : null;
            if (intVal2 != null) {
               idx = intVal2.intValue();
               listBuilder.add(new DojoKitManager.DojoBackpackRestoreStep(idx));
            }
         }

         if (stashedKit.getPet() != null) {
            listBuilder.add(new DojoPetDespawnStep(true));
         }

         Integer equipmentSet = stashedKit.getEquipmentSet();
         if (equipmentSet != null) {
            int index = equipmentSet.intValue();
            listBuilder.add(new DojoWardrobeKitStep(false, index));
         }

         Integer armorSet = stashedKit.getArmorSet();
         if (armorSet != null) {
            int index2 = armorSet.intValue();
            listBuilder.add(new DojoWardrobeKitStep(true, index2));
         }

         List list = CollectionsKt.build(listBuilder);
         NebulaChatLogger.logText("Faction Dojo Kit", "Putting the kit back in " + list.size() + " menus: " + stashedKit);
         return new DojoKitManager(new ArrayDeque(list), ((kotlin.jvm.functions.Function0) DojoKitManager.Companion::formatTextNow), null);
      }

      private boolean shouldCompanion() {
         Iterable items = DojoKitManager.getITEMS();
         boolean flag;
         if (items instanceof Collection && ((Collection)items).isEmpty()) {
            flag = false;
         } else {
            for (Object item : items) {
               EquipmentSlot equipmentSlot = (EquipmentSlot)item;
               if (!MinecraftAccessor.getPlayer().getItemBySlot(equipmentSlot).isEmpty()) {
                  return true;
               }
            }

            flag = false;
         }

         return flag;
      }

      public static final String formatText() {
         String str = "Armor that isn't a wardrobe set is on, take it off";
         return DojoKitManager.COMPANION.shouldCompanion() ? str : null;
      }

      public static final String formatTextNow() {
         return null;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public final static class DojoBackpackRestoreStep extends CrimsonFactionMenuTask {

       public final int counter;

       public StashedItem stashedItem;

       public DojoBackpackRestoreStep(int counter2) {
           super("/bp " + counter2);
           this.counter = counter2;
       }

       @Override
       public boolean hasPendingFollowUp() {
           return this.stashedItem != null;
       }

       @Override
       public TaskStepResult consumePendingFollowUp() {
           this.stashedItem = null;
           return null;
       }

       @Override
       public TaskStepResult processMenuContents(String str, List list) {
           Object obj = null;
           if (!str.endsWith("(Slot #" + this.counter + ")")) {
               return new TaskStepResult.Failed("/bp " + this.counter + " opened " + str);
           } else {
               StashedItem stashedItem2 = this.stashedItem;
               if (stashedItem2 != null) {
                   return this.resolveStepResult(stashedItem2);
               } else {
                   StashedKit statePrimary = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
                   if (statePrimary != null) {
                       List items = statePrimary.getItems();
                       if (items != null) {
                           StashedItem stashedItem3 = (StashedItem) CollectionsKt.firstOrNull(items);
                           if (stashedItem3 != null) {
                               ItemStack stack;
                               String text;
                               label63: {
                                   stashedItem2 = stashedItem3;
                                   stack = (ItemStack) CollectionsKt.getOrNull(list, stashedItem2.getBackpackSlot());
                                   obj = this.getActionLogger();
                                   if (stack != null) {
                                       Component hoverName = stack.getHoverName();
                                       if (hoverName != null) {
                                           text = hoverName.getString();
                                           if (text != null) {
                                               text = NebulaRuntime.parseTextSecondary(text);
                                               break label63;
                                           }
                                       }
                                   }
                                   text = null;
                               }
                               Integer intVal;
                               label57: {
                                   StashedKit statePrimary2 = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
                                   if (statePrimary2 != null) {
                                       List items2 = statePrimary2.getItems();
                                       if (items2 != null) {
                                           intVal = items2.size();
                                           break label57;
                                       }
                                   }
                                   intVal = null;
                               }
                               Integer intVal2 = intVal;
                               String text2 = text;
                               ((StateLogger)(obj)).log("Taking out " + stashedItem2 + ", its backpack slot holds " + text2 + ", " + intVal2 + " items left");
                               if (stack != null && !stack.isEmpty() && Objects.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), stashedItem2.getName())) {
                                   if (this.resolveStashedItem(stashedItem2) == null) {
                                       return new TaskStepResult.Failed("No room in the inventory for the " + stashedItem2.getName());
                                   }
                                   this.stashedItem = stashedItem2;
                                   CrimsonFactionMenuTask.processCrimsonFactionMenuTask(this, stashedItem2.getBackpackSlot(), false, 2, null);
                                   return TaskStepResult.Running.INSTANCE;
                               }
                               NebulaChatLogger.logText("Faction Dojo Kit", "The " + stashedItem2.getName() + " isn't in backpack slot " + stashedItem2.getBackpackSlot() + " any more, leaving it");
                               final StashedItem captured1 = stashedItem2;
                               CrimsonFactionProgressStore.INSTANCE.applyTransformCallback(((kotlin.jvm.functions.Function1) stashedKit -> DojoKitManager.DojoBackpackRestoreStep.resolveBackpackState(captured1, (StashedKit) stashedKit)));
                               return TaskStepResult.Running.INSTANCE;
                           }
                       }
                   }
                   return this.resolveStepResult();
               }
           }
       }

       private TaskStepResult resolveStepResult(StashedItem stashedItem2) {
           this.stashedItem = null;
           if (MinecraftAccessor.getPlayer().containerMenu.getCarried().isEmpty()) {
               return TaskStepResult.Running.INSTANCE;
           } else {
               Integer intVal = this.resolveStashedItem(stashedItem2);
               if (intVal != null) {
                   int idx = intVal;
                   CrimsonFactionMenuTask crimsonFactionMenuTask = this;
                   Integer intVal2 = BackpackSlotResolver.resolveSlotResolverNow(idx);
                   if (intVal2 != null) {
                       CrimsonFactionMenuTask.processCrimsonFactionMenuTask(crimsonFactionMenuTask, intVal2, false, 2, null);
                       CrimsonFactionProgressStore.INSTANCE.applyTransformCallback(((kotlin.jvm.functions.Function1) stashedKit -> DojoKitManager.DojoBackpackRestoreStep.resolveBackpackStateNow(stashedItem2, (StashedKit) stashedKit)));
                       return TaskStepResult.Running.INSTANCE;
                   } else {
                       return new TaskStepResult.Failed("No menu slot for inventory slot " + idx);
                   }
               } else {
                   return new TaskStepResult.Failed("No room in the inventory for the " + stashedItem2.getName() + ", it's on the cursor");
               }
           }
       }

       private Integer resolveStashedItem(StashedItem stashedItem2) {
           Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
           if (inventory.getItem(stashedItem2.getSlot()).isEmpty()) {
               return stashedItem2.getSlot();
           } else {
               Iterable intRange = new IntRange(0, 35);
               Iterator it = intRange.iterator();
               Object obj;
               obj = null;
               while (it.hasNext()) {
                   Object item = it.next();
                   int idx = ((Number) item).intValue();
                   if (idx != 8 && inventory.getItem(idx).isEmpty()) {
                       obj = item;
                       break;
                   }
               }
               return (Integer) obj;
           }
       }

       private TaskStepResult resolveStepResult() {
           CrimsonFactionProgressStore.INSTANCE.applyTransformCallback(((kotlin.jvm.functions.Function1) stashedKit -> DojoKitManager.DojoBackpackRestoreStep.resolveBackpackState((StashedKit) stashedKit)));
           NebulaChatLogger.logText("Faction Dojo Kit", "The items are back from backpack " + this.counter);
           return this.finishMenuTask();
       }

       public static final StashedKit resolveBackpackState(StashedItem stashedItem2, StashedKit stashedKit) {
           return StashedKit.copyWithDefaults(stashedKit, null, null, null, null, null, CollectionsKt.minus(stashedKit.getItems(), stashedItem2), 31, null);
       }

       public static final StashedKit resolveBackpackStateNow(StashedItem stashedItem2, StashedKit stashedKit) {
           return StashedKit.copyWithDefaults(stashedKit, null, null, null, null, null, CollectionsKt.minus(stashedKit.getItems(), stashedItem2), 31, null);
       }

       public static final StashedKit resolveBackpackState(StashedKit stashedKit) {
           return StashedKit.copyWithDefaults(stashedKit, null, null, null, null, null, null, 47, null);
       }
   }
}
