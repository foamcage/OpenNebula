package zip.nebula.client.skyblock.pet;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class PetSwapperTask extends SubTaskBase {
   public static final PetSwapperTask INSTANCE = new PetSwapperTask();
   public static String text = "";
   public static PetSwapperTask.PetSettings nestedState;
   public static final Regex MATCH_PATTERN = new Regex("\\((\\d+)/(\\d+)\\) Pets");
   public static final CooldownTimer timeoutDuration = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
   public static final CooldownTimer primaryTimeoutDuration = new CooldownTimer(
      DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
      null
   );
   public static final CooldownTimer secondaryTimeoutDuration = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
   public static final CooldownTimer alternateTimeoutDuration = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
   public static boolean enabled;
   public static boolean primaryEnabled;
   public static boolean secondaryEnabled;

   public static final void processTarget() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         player.closeContainer();
      }
   }

   private void logPetSwapper(String str) {
      NebulaChatLogger.logText("Pet Swapper", str);
      if (nestedState != null) {
         Function0 callback = nestedState.getCallback();
         if (callback != null) {
            callback.invoke();
         }
      }

      this.stopTask();
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         NebulaRuntime.processCompletionCallbackSecondary(((Runnable) PetSwapperTask::processTarget));
         text = "";
         nestedState = null;
         enabled = false;
         primaryEnabled = false;
         secondaryEnabled = false;
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.processText((String)obj, (PetSwapperTask.PetSettings)obj2);
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      int idx = 0;
      int index = 0;
      Object indexed = null;
      if (this.isRunning()) {
         if (CooldownTimer.hasElapsedWithDefaults(alternateTimeoutDuration, false, 1, null)) {
            this.logPetSwapperPrimary("Timed out swapping to " + text);
         } else if (CooldownTimer.hasElapsedWithDefaults(primaryTimeoutDuration, false, 1, null)) {
            if (enabled) {
               if (StringsKt.equals(SkyBlockProfileTracker.INSTANCE.getText(), text, true)) {
                  this.logPetSwapper("Equipped " + text);
                  return;
               }

               if (!CooldownTimer.hasElapsedWithDefaults(secondaryTimeoutDuration, false, 1, null)) {
                  return;
               }

               enabled = false;
            }

            if (MinecraftAccessor.getInstance().gui.screen() == null) {
               primaryEnabled = false;
               if (timeoutDuration.hasElapsed(true)) {
                  NebulaChatLogger.valueWithDefaults("/pets", false, 2, null);
               }
            } else {
               Object textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
               if (textAlt != null) {
                  String str = ((String) textAlt);
                  MatchResult match = MATCH_PATTERN.matchEntire(str);
                  if (primaryEnabled && (Objects.equals(str, "Pets") || match != null)) {
                     label175: {
                        if (match != null) {
                           List groups = match.getGroupValues();
                           if (groups != null) {
                              textAlt = groups.get(1);
                              if (textAlt != null) {
                                 idx = Integer.parseInt(((String) textAlt));
                                 break label175;
                              }
                           }
                        }

                        idx = 1;
                     }

                     int index2;
                     label169: {
                        index2 = idx;
                        if (match != null) {
                           List groups2 = match.getGroupValues();
                           if (groups2 != null) {
                              textAlt = groups2.get(2);
                              if (textAlt != null) {
                                 index = Integer.parseInt(((String) textAlt));
                                 break label169;
                              }
                           }
                        }

                        index = 1;
                     }

                     int index3 = index;
                     if (!secondaryEnabled && index2 > 1) {
                        String[] strs = new String[]{"Previous Page"};
                        Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
                        if (intVal != null) {
                           int index4 = intVal;
                           SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index4, ClickAction.PRIMARY, null, 4, null);
                           primaryEnabled = false;
                           primaryTimeoutDuration.reset();
                        } else {
                           this.logPetSwapperPrimary("Could not find previous page button");
                        }
                     } else {
                        label162: {
                           secondaryEnabled = true;
                           List items = SkyBlockMenuHelper.INSTANCE.getItems();
                           if (items != null) {
                              Iterable iterable = CollectionsKt.withIndex(items);
                              if (iterable != null) {
                                 Iterable iterable2 = iterable;

                                 label156: {
                                    for (Object item : iterable2) {
                                       IndexedValue indexed2 = (IndexedValue)item;
                                       int index5 = indexed2.component1();
                                       ItemStack stack = (ItemStack)indexed2.component2();
                                       if (((10 <= index5) && (index5 < 44))
                                          && StringsKt.equals(
                                             StringsKt.removeSuffix(
                                                KotlinStdlib.substringAfter(stack.getHoverName().getString(), "] ", null, 2),
                                                " \u2726"
                                             ),
                                             text,
                                             true
                                          )) {
                                          textAlt = item;
                                          break label156;
                                       }
                                    }

                                    textAlt = null;
                                 }

                                 indexed = (textAlt);
                                 break label162;
                              }
                           }

                           indexed = null;
                        }

                        IndexedValue indexed3 = ((IndexedValue) indexed);
                        if (indexed3 != null) {
                           Iterable iterable3 = SkyBlockItemUtils.resolveItems((ItemStack)indexed3.getValue());
                           boolean flag;
                           if (iterable3 instanceof Collection && ((Collection)iterable3).isEmpty()) {
                              flag = false;
                           } else {
                              Iterator it = iterable3.iterator();

                              flag = false;
                              while (it.hasNext()) {

                                 Object obj = it.next();
                                 String text2 = (String)obj;
                                 if (NebulaRuntime.parseTextSecondary(text2).contains("Click to despawn!")) {
                                    flag = true;
                                    break;
                                 }
                              }
                           }

                           if (flag) {
                              SkyBlockProfileTracker.INSTANCE.setText(text);
                              this.logPetSwapper(text + " is already equipped");
                           } else {
                              SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, indexed3.getIndex(), ClickAction.PRIMARY, null, 4, null);
                              enabled = true;
                              primaryEnabled = false;
                              secondaryTimeoutDuration.reset();
                              primaryTimeoutDuration.reset();
                           }
                        } else if (index2 >= index3) {
                           this.logPetSwapperPrimary("Could not find pet " + text);
                        } else {
                           String[] strs2 = new String[]{"Next Page"};
                           Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs2);
                           if (intVal2 != null) {
                              int index6 = intVal2;
                              SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index6, ClickAction.PRIMARY, null, 4, null);
                              primaryEnabled = false;
                              primaryTimeoutDuration.reset();
                           } else {
                              this.logPetSwapperPrimary("Could not find next page button");
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void logPetSwapperPrimary(String str) {
      NebulaChatLogger.processTextSecondary("Pet Swapper", str);
      if (nestedState != null) {
         Function0 failCallback = nestedState.getFailCallback();
         if (failCallback != null) {
            failCallback.invoke();
         }
      }

      this.stopTask();
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.isRunning()) {
         primaryEnabled = Objects.equals(inventoryOpened.getInventory().getText(), "Pets") || MATCH_PATTERN.matches(inventoryOpened.getInventory().getText());
         if (primaryEnabled) {
            primaryTimeoutDuration.reset();
         }
      }
   }

   public void processText(String str, PetSwapperTask.PetSettings petSettings) {
      this.stopIfRunning();
      if (StringsKt.isBlank(str)) {
         this.logPetSwapperPrimary("Pet name cannot be empty");
      } else {
         CharSequence text2 = StringsKt.trim(str).toString();
         Regex regex = new Regex("\\s+");
         String text3 = " ";
         text = regex.replace(text2, text3);
         nestedState = petSettings;
         this.setRunning(true);
         enabled = false;
         primaryEnabled = false;
         secondaryEnabled = false;
         timeoutDuration.shiftMarkForward(DurationKt.toDuration(-1500, DurationUnit.MILLISECONDS));
         alternateTimeoutDuration.reset();
         NebulaChatLogger.logText("Pet Swapper", "Swapping to " + text);
      }
   }

   @Subscribe
   public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
      primaryEnabled = false;
   }

   public void processTextPrimary(String str, PetSwapperTask.PetSettings petSettings) {
      if (!this.isRunning()) {
         this.processText(str, petSettings);
      } else {
         nestedState = petSettings;
      }
   }

   public static final class PetSettings {
      public final Function0 callback;
      public final Function0 failCallback;

      public final Function0 getCallback() {
         return this.callback;
      }

      public PetSettings() {
         this(null, null, 3, null);
      }

      public PetSettings(Function0 callback2, Function0 failCallback2) {
         this.callback = callback2;
         this.failCallback = failCallback2;
      }

      public PetSettings(Function0 action, Function0 action2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            action = null;
         }

         if ((idx & 2) != 0) {
            action2 = null;
         }

         this(action, action2);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PetSwapperTask.PetSettings)) {
            return false;
         } else {
            PetSwapperTask.PetSettings petSettings = (PetSwapperTask.PetSettings)other;
            return (Objects.equals(this.callback, petSettings.callback)) && (Objects.equals(this.failCallback, petSettings.failCallback));
         }
      }

      @Override
      public String toString() {
         return "PetSettings(callback=" + this.callback + ", failCallback=" + this.failCallback + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.callback == null ? 0 : this.callback.hashCode();
         return idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
      }

      public final Function0 getFailCallback() {
         return this.failCallback;
      }
   
      public PetSettings(kotlin.jvm.functions.Function0 action) {
         this((kotlin.jvm.functions.Function0) null, action, 1, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
