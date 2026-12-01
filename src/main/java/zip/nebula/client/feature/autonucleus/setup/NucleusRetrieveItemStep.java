package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NucleusRetrieveItemStep extends NucleusTaskStep {
   public final String text;
   public final Integer count;
   public final Function1 handler;
   public final Function1 secondaryHandler;
   public boolean enabled;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);

   public NucleusRetrieveItemStep(String text2, Integer count2, Function1 handler2, Function1 secondaryHandler2) {
      super("Getting the " + text2 + " out");
      this.text = text2;
      this.count = count2;
      this.handler = handler2;
      this.secondaryHandler = secondaryHandler2;
   }

   public NucleusRetrieveItemStep(String str, Integer intVal, Function1 callback, Function1 callback2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         intVal = null;
      }

      if ((idx & 4) != 0) {
         callback = ((kotlin.jvm.functions.Function1) stack -> NucleusRetrieveItemStep.isDisabled((ItemStack) stack));
      }

      this(str, intVal, callback, callback2);
   }

   public NucleusRetrieveItemStep(String str, String str2) {
      this(str2, null, null, ((kotlin.jvm.functions.Function1) stack -> NucleusRetrieveItemStep.matchesText(str, (ItemStack) stack)), 6, null);
   }

   @Override
   public void tickStep() {
      Object list = null;
      if (KotlinStdlib.durationCompare(this.getElapsedDuration(), TIMEOUT_DURATION) > 0) {
         this.failStep("Couldn't get the " + this.text + " into the hotbar in time.");
      } else if (!this.enabled) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Inventory inventory = player.getInventory();
            if (inventory != null) {
               Inventory inventory2;
               label96: {
                  inventory2 = inventory;
                  if (this.count != null) {
                     int idx = this.count.intValue();
                     List list2 = CollectionsKt.listOf(Integer.valueOf(idx));
                     if (list2 != null) {
                        list = list2;
                        break label96;
                     }
                  }

                  list = ((new IntRange(0, 8)));
               }

               Iterable iterable = ((List) list);
               boolean flag;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  flag = false;
               } else {
                  Iterator it = iterable.iterator();

                  flag = false;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     int index = ((Number)obj).intValue();
                     if ((Boolean)this.secondaryHandler.invoke(inventory2.getItem(index))) {
                        flag = true;
                        break;
                     }
                  }
               }

               if (flag) {
                  this.completeStep();
                  return;
               }

               iterable = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
               Function1 secondaryHandler2 = this.secondaryHandler;
               boolean matched;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  matched = true;
               } else {
                  Iterator it2 = iterable.iterator();

                  matched = true;
                  while (it2.hasNext()) {

                     Object item = it2.next();
                     if ((Boolean)secondaryHandler2.invoke(item)) {
                        matched = false;
                        break;
                     }
                  }
               }

               if (matched) {
                  this.abortStepWithReset("Missing a " + this.text + ".");
                  return;
               }

               if (this.count != null && NucleusItemHelper.INSTANCE.matchesItems(inventory2.getItem(this.count))) {
                  this.abortStepWithReset(
                     "Hotbar slot "
                        + (this.count + 1)
                        + " is the "
                        + this.text
                        + "'s, but holds what the run teleports with. Pick another slot for one of them."
                  );
                  return;
               }

               int index2;
               if (this.count != null) {
                  index2 = this.count;
               } else {
                  Integer intVal = NucleusItemHelper.INSTANCE.resolveCount(this.handler);
                  if (intVal == null) {
                     this.abortStepWithReset("No hotbar slot for the " + this.text + ", every one holds something the run needs.");
                     return;
                  }

                  index2 = intVal;
               }

               int index3 = index2;
               this.enabled = true;
               String stepName2 = this.getStepName();
               String text2 = this.text;
               int index4 = index3 + 1;
               String str = NucleusSlotQueue.INSTANCE.resolveEmpty(inventory2.getItem(index3));
               int index5 = index4;
               String text3 = text2;
               NebulaChatLogger.logText(stepName2, "Moving the " + text3 + " to hotbar slot " + index5 + ", holding " + str);
               InventoryTaskManager.invokeWithDefaults(
                  InventoryTaskManager.INSTANCE,
                  new InventoryTaskManager.Contract.ActionEntry(this.secondaryHandler),
                  index3,
                  0,
                  false,
                  ((kotlin.jvm.functions.Function1) boolVal -> NucleusRetrieveItemStep.resolveCouldnMove(this, ((java.lang.Boolean) boolVal).booleanValue())),
                  12,
                  null
               );
               return;
            }
         }
      }
   }

   @Override
   public String describeProgress() {
      Boolean boolVal;
      boolean flag;
      label57: {
         flag = this.enabled;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Inventory inventory = player.getInventory();
            if (inventory != null) {
               Inventory inventory2 = inventory;
               boolean matched = flag;
               Iterable intRange = new IntRange(0, 8);
               if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
                  flag = false;
               } else {
                  Iterator it = intRange.iterator();

                  flag = false;
                  while (it.hasNext()) {

                     int idx = ((IntIterator)it).nextInt();
                     if ((Boolean)this.secondaryHandler.invoke(inventory2.getItem(idx))) {
                        flag = true;
                        break;
                     }
                  }
               }

               Boolean boolVal2 = flag;
               flag = matched;
               boolVal = boolVal2;
               break label57;
            }
         }

         boolVal = null;
      }

      Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
      Function1 secondaryHandler2 = this.secondaryHandler;
      Boolean boolVal3 = boolVal;
      boolean matched2 = flag;
      if (itemsFallback instanceof Collection && ((Collection)itemsFallback).isEmpty()) {
         flag = false;
      } else {
         Iterator it2 = itemsFallback.iterator();

         flag = false;
         while (it2.hasNext()) {

            Object obj = it2.next();
            if ((Boolean)secondaryHandler2.invoke(obj)) {
               flag = true;
               break;
            }
         }
      }

      boolean matched3 = flag;
      return "moving " + matched2 + ", in the hotbar " + boolVal3 + ", carried " + matched3;
   }

   @Override
   public void onStepStop() {
      this.enabled = false;
      InventoryTaskManager.INSTANCE.stopIfRunning();
   }

   public static final boolean isDisabled(ItemStack stack) {
      return false;
   }

   public static final boolean matchesText(String str, ItemStack stack) {
      return SkyBlockItemUtils.resolveText(stack).contains(str);
   }

   public static final Unit resolveCouldnMove(NucleusRetrieveItemStep nucleusRetrieveItemStep, boolean flag) {
      if (nucleusRetrieveItemStep.enabled) {
         nucleusRetrieveItemStep.enabled = false;
         if (!flag) {
            nucleusRetrieveItemStep.failStep("Couldn't move the " + nucleusRetrieveItemStep.text + " to the hotbar.");
         }
      }

      return Unit.INSTANCE;
   }


   public NucleusRetrieveItemStep(String str, Integer intVal, kotlin.jvm.functions.Function1 callback) {
      this(str, intVal, (kotlin.jvm.functions.Function1) null, callback, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NucleusRetrieveItemStep(String str, kotlin.jvm.functions.Function1 callback, kotlin.jvm.functions.Function1 callback2) {
      this(str, (Integer) null, callback, callback2, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
