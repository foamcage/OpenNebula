package zip.nebula.client.feature.dojo;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.pet.PetMenuParser;
import zip.nebula.client.skyblock.pet.SkyBlockPet;
import zip.nebula.client.skyblock.wardrobe.StashedKit;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionMenuTask;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
public final class DojoPetDespawnStep extends CrimsonFactionMenuTask {
   public final boolean active;
   public boolean currentActive;
   public static final IntRange INT_RANGE = new IntRange(10, 43);
   public static final Regex FRACTION_REGEX = new Regex("^\\((\\d+)/(\\d+)\\)");

   public DojoPetDespawnStep(boolean active2) {
      super("/pets");
      this.active = active2;
   }

   @Override
   public TaskStepResult consumePendingFollowUp() {
      return this.currentActive ? this.resolveStepResult() : null;
   }

   @Override
   public TaskStepResult processMenuContents(String str, List list) {
      if (!str.endsWith("Pets")) {
         return this.waitForMenuTransition(str);
      } else {
         StashedKit statePrimary = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
         Iterable iterable = INT_RANGE;
         int idx = 0;
         Iterator it = iterable.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               int index = ((Number)item).intValue();
               if (!this.hasItemStack((ItemStack)CollectionsKt.getOrNull(list, index))) {
                  continue;
               }

               obj = (StateLogger)item;
               break;
            }

         Integer intVal = (Integer)obj;
         obj = this.getActionLogger();
         String text = str;
         String text2;
         if (intVal != null) {
            idx = intVal.intValue();
            StateLogger stateLogger = ((StateLogger)(obj));
            String text3 = this.formatText((ItemStack)list.get(idx));
            obj = stateLogger;
            text = str;
            text2 = text3;
         } else {
            text2 = null;
         }

         String text4 = statePrimary != null ? statePrimary.getPet() : null;
         String text5 = statePrimary != null ? statePrimary.getPetId() : null;
         boolean currentActive2 = this.currentActive;
         String text6 = text5;
         String text7 = text4;
         boolean active2 = this.active;
         String text8 = text2;
         String text9 = text;
         ((StateLogger)(obj)).log(
            "'"
               + text9
               + "': the pet out is "
               + text8
               + " in slot "
               + intVal
               + ", summoning "
               + active2
               + ", the kit's pet is "
               + text7
               + " ("
               + text6
               + "), clicked "
               + currentActive2
         );
         if (this.currentActive) {
            boolean flag = intVal != null && (!this.active || this.hasItemStack((ItemStack)list.get(intVal), statePrimary));
            return flag == this.active
               ? this.resolveStepResult()
               : new TaskStepResult.Failed(this.active ? (statePrimary != null ? statePrimary.getPet() : null) + " didn't come out" : "The pet stayed out");
         } else {
            Integer intVal2;
            if (this.active) {
               Iterable iterable2 = INT_RANGE;
               Iterator it2 = iterable2.iterator();

               obj = null;
               while (it2.hasNext()) {

                  Object item2 = it2.next();
                  int index2 = ((Number)item2).intValue();
                  if (this.hasItemStack((ItemStack)CollectionsKt.getOrNull(list, index2), statePrimary)) {
                     obj = (StateLogger)item2;
                     break;
                  }
               }

               intVal2 = (Integer)obj;
            } else {
               intVal2 = intVal;
            }

            Integer intVal3 = intVal2;
            if (intVal3 != null) {
               ItemStack stack = (ItemStack)list.get(intVal3);
               if (this.active && this.hasItemStack(stack)) {
                  return this.resolveStepResult();
               } else {
                  if (!this.active) {
                     CrimsonFactionProgressStore.INSTANCE.applyTransformCallback(((kotlin.jvm.functions.Function1) stashedKit -> DojoPetDespawnStep.resolveBackpackState(this, stack, (StashedKit) stashedKit)));
                  }

                  this.currentActive = true;
                  this.clickContainerSlot(intVal3, true);
                  return TaskStepResult.Running.INSTANCE;
               }
            } else {
               MatchResult match = KotlinStringUtils.regexFind(FRACTION_REGEX, str);
               if (match != null) {
                  TaskStepResult taskStepResult = this.selectNextUnvisitedPage(
                     Integer.parseInt((String)match.getGroupValues().get(1)), Integer.parseInt((String)match.getGroupValues().get(2)), list, "/pets"
                  );
                  if (taskStepResult != null) {
                     return taskStepResult;
                  }
               }

               return this.active ? new TaskStepResult.Failed((statePrimary != null ? statePrimary.getPet() : null) + " isn't in /pets") : this.finishMenuTask();
            }
         }
      }
   }

   private TaskStepResult resolveStepResult() {
      String str;
      if (this.active) {
         StashedKit statePrimary = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
         str = "Summoned " + (statePrimary != null ? statePrimary.getPet() : null) + " again";
      } else {
         StashedKit statePrimary2 = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
         str = "Put " + (statePrimary2 != null ? statePrimary2.getPet() : null) + " away";
      }

      NebulaChatLogger.logText("Faction Dojo Kit", str);
      if (this.active) {
         CrimsonFactionProgressStore.INSTANCE.applyTransformCallback(((kotlin.jvm.functions.Function1) stashedKit -> DojoPetDespawnStep.resolveBackpackState((StashedKit) stashedKit)));
      }

      return this.finishMenuTask();
   }

   private boolean hasItemStack(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         SkyBlockPet skyBlockPet = PetMenuParser.INSTANCE.parsePetItem(stack);
         if (!(skyBlockPet != null) || (!skyBlockPet.isActive())) {
            Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  String str = (String)obj;
                  if (NebulaRuntime.parseTextSecondary(str).contains("Click to despawn!")) {
                     flag = true;
                     break;
                  }
               }
            }

            if (!flag) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean hasItemStack(ItemStack stack, StashedKit stashedKit) {
      if (stack != null && !stack.isEmpty() && (stashedKit != null ? stashedKit.getPet() : null) != null) {
         String petId = stashedKit.getPetId();
         boolean flag;
         if (petId != null) {
            SkyBlockPet skyBlockPet = PetMenuParser.INSTANCE.parsePetItem(stack);
            flag = Objects.equals(skyBlockPet != null ? skyBlockPet.getUniqueId() : null, petId);
         } else {
            flag = Objects.equals(this.formatText(stack), stashedKit.getPet());
         }

         return flag;
      } else {
         return false;
      }
   }

   private String formatText(ItemStack stack) {
      return StringsKt.trim(
            StringsKt.removeSuffix(
               KotlinStdlib.substringAfter(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), "] ", null, 2),
               " \u2726"
            )
         )
         .toString();
   }

   public static final StashedKit resolveBackpackState(DojoPetDespawnStep dojoPetDespawnStep, ItemStack stack, StashedKit stashedKit) {
      String str = dojoPetDespawnStep.formatText(stack);
      SkyBlockPet skyBlockPet = PetMenuParser.INSTANCE.parsePetItem(stack);
      return StashedKit.copyWithDefaults(stashedKit, null, null, str, skyBlockPet != null ? skyBlockPet.getUniqueId() : null, null, null, 51, null);
   }

   public static final StashedKit resolveBackpackState(StashedKit stashedKit) {
      return StashedKit.copyWithDefaults(stashedKit, null, null, null, null, null, null, 51, null);
   }

}
