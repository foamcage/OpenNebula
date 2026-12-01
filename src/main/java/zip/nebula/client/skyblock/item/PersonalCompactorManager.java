package zip.nebula.client.skyblock.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;

import net.minecraft.world.phys.HitResult;
public final class PersonalCompactorManager extends SubTaskBase {
   public static final PersonalCompactorManager INSTANCE = new PersonalCompactorManager();
   public static boolean enabled = true;
   public static PersonalCompactorManager.ActionEntry nestedState;
   public static PersonalCompactorManager.Mode primaryNestedState = PersonalCompactorManager.Mode.SELECT;
   public static final ArrayDeque pendingQueue = new ArrayDeque();
   public static final CooldownTimer timeoutDuration = new CooldownTimer(DurationKt.toDuration(450, DurationUnit.MILLISECONDS));
   public static final CooldownTimer primaryTimeoutDuration = new CooldownTimer(DurationKt.toDuration(600, DurationUnit.MILLISECONDS));
   public static final CooldownTimer secondaryTimeoutDuration = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));

   private void processTarget() {
      if (CooldownTimer.hasElapsedWithDefaults(secondaryTimeoutDuration, false, 1, null)) {
         this.processText("The compactor menu didn't open");
      } else if (!RotationController.INSTANCE.isRunning()
         && CooldownTimer.hasElapsedWithDefaults(primaryTimeoutDuration, false, 1, null)
         && MinecraftAccessor.getPlayer().containerMenu.getCarried().getCount() <= 0) {
         if (MinecraftAccessor.getInstance().gui.screen() == null) {
            InputController.INSTANCE.rightClick();
            primaryTimeoutDuration.reset();
         } else {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            if (screen instanceof ContainerScreen) {
               ChestMenu menu = (ChestMenu)(screen instanceof ContainerScreen ? (ContainerScreen)screen : null).getMenu();
               if (menu != null) {
                  Slot slot = menu.getSlot(31);
                  if (slot != null) {
                     Slot slot2 = slot;
                     Slot slot3 = slot2.hasItem() ? slot2 : null;
                     if (slot3 != null) {
                        Slot slot4 = slot3;
                        if (slot4.getItem().getHoverName().getString().contains(enabled ? "Currently ON!" : "Currently OFF!")) {
                           HotbarSlotStack.INSTANCE.processCount(((Number)pendingQueue.removeFirst()).intValue(), "personal-compactor");
                           SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                           timeoutDuration.reset();
                           this.logPersonalCompactors(PersonalCompactorManager.Mode.SELECT);
                           return;
                        }

                        SkyBlockMenuHelper.INSTANCE.updateCountAlt(31, ClickAction.PRIMARY, ContainerInput.PICKUP);
                        primaryTimeoutDuration.reset();
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         if (primaryNestedState == PersonalCompactorManager.Mode.TOGGLE) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         }

         nestedState = null;
         pendingQueue.clear();
         HotbarSlotStack.INSTANCE.applyText("personal-compactor");
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.processEnabled((Boolean)obj, (PersonalCompactorManager.ActionEntry)obj2);
   }

   private boolean hasItemStack(ItemStack stack) {
      CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
      if (compoundTag != null) {
         Optional sizeDp = compoundTag.getByte("PERSONAL_DELETOR_ACTIVE");
         if (sizeDp != null) {
            Byte orNull = (Byte)OptionalsKt.getOrNull(sizeDp);
            if (orNull != null) {
               return orNull != 0;
            }
         }
      }

      return true;
   }

   private void processText(String str) {
      PersonalCompactorManager.ActionEntry actionEntry = nestedState;
      this.stopTask();
      if (actionEntry != null) {
         actionEntry.getTransformCallback().invoke(str);
      }
   }

   public void processEnabled(boolean flag, PersonalCompactorManager.ActionEntry actionEntry) {
      this.stopIfRunning();
      enabled = flag;
      nestedState = actionEntry;
      pendingQueue.clear();
      CollectionsKt.addAll(pendingQueue, this.resolveItems(!flag));
      this.logPersonalCompactors(PersonalCompactorManager.Mode.SELECT);
      this.setRunning(true);
   }

   public final List resolveItems(boolean flag) {
      Iterable intRange = new IntRange(0, 7);
      Collection list = new ArrayList();

      for (Object item : intRange) {
         int idx = ((Number)item).intValue();
         ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(idx);
         if (SkyBlockItemUtils.resolveText(itemStack).startsWith("PERSONAL_COMPACTOR")
            && INSTANCE.hasItemStack(itemStack) == flag) {
            list.add(item);
         }
      }

      return (List)list;
   }

   private void logPersonalCompactors(PersonalCompactorManager.Mode mode) {
      if (primaryNestedState != mode) {
         NebulaChatLogger.logText("Personal Compactors", primaryNestedState + " -> " + mode);
      }

      primaryNestedState = mode;
      secondaryTimeoutDuration.reset();
   }

   private void processTargetPrimary() {
      PersonalCompactorManager.ActionEntry actionEntry = nestedState;
      this.stopTask();
      if (actionEntry != null) {
         actionEntry.getActionCallback().invoke();
      }
   }

   private void processTargetSecondary() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (HotbarSlotStack.INSTANCE.isTextPrimary("personal-compactor") && HotbarSlotStack.INSTANCE.isCount(player.getInventory().getSelectedSlot())) {
         Iterable iterable = RangesKt.step(new IntRange(0, 180), 15);
         Object list = new ArrayList();
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            Rotation[] rotations = new Rotation[]{
               new Rotation(player.getYRot() - (float)idx, player.getXRot()), new Rotation(player.getYRot() + (float)idx, player.getXRot())
            };
            Iterable iterable2 = CollectionsKt.listOf(rotations);
            CollectionsKt.addAll(((Collection) list), iterable2);
         }

         iterable = (List)list;
         Iterator it2 = iterable.iterator();

         Object obj;
         obj = null;
         while (it2.hasNext()) {
               list = it2.next();
               Object rotation = (list);
               if (RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, player.getEyePosition(), ((Rotation) rotation), 5.0, 0.0, null, false, false, null, 248, null)
                     .getType()
                  == HitResult.Type.ENTITY) {
                  continue;
               }

               obj = list;
               break;
            }

         obj = (Rotation)obj;
         if ((Rotation)obj == null) {
            this.processText("Can't find a way to open the compactor");
         } else {
            Rotation rotation2 = (Rotation)obj;
            RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               new ViewAim(rotation2),
               new AimSettings(false),
               false,
               4,
               null
            );
            timeoutDuration.reset();
            this.logPersonalCompactors(PersonalCompactorManager.Mode.TOGGLE);
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning() && CooldownTimer.hasElapsedWithDefaults(timeoutDuration, false, 1, null)) {
         switch (primaryNestedState) {
            case SELECT:
               if (MinecraftAccessor.getInstance().gui.screen() != null) {
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                  timeoutDuration.reset();
                  return;
               }

               Integer intVal = (Integer)pendingQueue.firstOrNull();
               if (intVal == null) {
                  this.processTargetPrimary();
                  return;
               }

               int idx = intVal;
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "personal-compactor", null, 4, null);
               this.logPersonalCompactors(PersonalCompactorManager.Mode.TURN);
               break;
            case TURN:
               this.processTargetSecondary();
               break;
            case TOGGLE:
               this.processTarget();
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   public static enum Mode {
      SELECT,
      TURN,
      TOGGLE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   

   public static final class ActionEntry {
      public final Function0 actionCallback;
      public final Function1 transformCallback;

      public final Function0 getActionCallback() {
         return this.actionCallback;
      }

      public final Function1 getTransformCallback() {
         return this.transformCallback;
      }

      public ActionEntry(Function0 actionCallback2, Function1 transformCallback2) {
         this.actionCallback = actionCallback2;
         this.transformCallback = transformCallback2;
      }
   }
}
