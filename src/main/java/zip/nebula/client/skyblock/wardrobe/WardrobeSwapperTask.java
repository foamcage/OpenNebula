package zip.nebula.client.skyblock.wardrobe;

import java.util.List;
import java.util.Objects;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class WardrobeSwapperTask extends SubTaskBase {
   public static final WardrobeSwapperTask INSTANCE = new WardrobeSwapperTask();
   public static int count = -1;
   public static WardrobeSwapperTask.WardrobeSettings wardrobeSettings;
   public static final Regex ARMOR_SETS_PATTERN = new Regex("\\((\\d+)/(\\d+)\\) Armor Sets");
   public static final CooldownTimer context = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
   public static boolean enabled;
   public static final CooldownTimer contextPrimary = new CooldownTimer(
      DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
      null
   );
   public static final CooldownTimer contextSecondary = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
   public static int countPrimary = -1;

   private void handleWardrobeSwapper(String str) {
      NebulaChatLogger.processTextSecondary("Wardrobe Swapper", str);
      Function0 action = wardrobeSettings != null ? wardrobeSettings.getFailCallback() : null;
      this.stopTask();
      if (action != null) {
         action.invoke();
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         NebulaRuntime.processCompletionCallbackSecondary(((Runnable) WardrobeSwapperTask::updateState));
         count = -1;
         wardrobeSettings = null;
         countPrimary = -1;
         enabled = false;
         super.stopTask();
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning() && CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
         if (MinecraftAccessor.getInstance().gui.screen() != null) {
            String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            if (textAlt != null) {
               String str = textAlt;
               if (MinecraftAccessor.getPlayer().containerMenu.containerId != countPrimary) {
                  countPrimary = MinecraftAccessor.getPlayer().containerMenu.containerId;
                  contextPrimary.reset();
               } else {
                  MatchResult match = KotlinStringUtils.regexFind(ARMOR_SETS_PATTERN, str);
                  if (match != null) {
                     List groups = match.getGroupValues();
                     if (groups != null) {
                        textAlt = (String)groups.get(1);
                        if (textAlt != null) {
                           int idx = Integer.parseInt(textAlt);
                           int index = Integer.parseInt((String)match.getGroupValues().get(2));
                           int index2 = (count - 1) / 9 + 1;
                           if (idx == index2) {
                              String[] strs = new String[]{"Slot " + count + ":"};
                              Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
                              if (intVal == null) {
                                 this.handleWardrobeSwapper("Could not find wardrobe slot");
                                 return;
                              }

                              ItemStack stack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(intVal);
                              if (stack == null) {
                                 return;
                              }

                              ItemStack stack2 = stack;
                              if (stack2.isEmpty()) {
                                 return;
                              }

                              Item itemStack = stack2.getItem();
                              if (!(itemStack instanceof DyeItem)) {
                                 return;
                              }

                              DyeColor dyeColor = SkyBlockItemUtils.resolveDyeColor(stack2);
                              switch (dyeColor) {
                                 case LIME:
                                    if (enabled) {
                                       this.handleWardrobeSwapperPrimary("Equipped wardrobe " + count);
                                    } else {
                                       this.handleWardrobeSwapperPrimary("This armor is already equipped");
                                    }
                                    break;
                                 case RED:
                                    this.handleWardrobeSwapper("This slot is locked!");
                                    break;
                                 case GRAY:
                                    if (enabled && !CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)) {
                                       return;
                                    }

                                    SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, intVal, ClickAction.PRIMARY, null, 4, null);
                                    enabled = true;
                                    contextPrimary.reset();
                                    contextSecondary.reset();
                                    break;
                                 case null:
            default:
                                    this.handleWardrobeSwapper("Could not determine slot status");
                              }

                              return;
                           }

                           if (idx == index) {
                              this.handleWardrobeSwapper("Could not find wardrobe " + count);
                              return;
                           }

                           String[] strs2 = new String[]{"Next Page"};
                           Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs2);
                           if (intVal2 == null) {
                              this.handleWardrobeSwapper("Could not find next page button");
                              return;
                           }

                           SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, intVal2, ClickAction.PRIMARY, null, 4, null);
                           contextPrimary.reset();
                           return;
                        }
                     }
                  }
               }
            }
         } else if (context.hasElapsed(true)) {
            NebulaChatLogger.valueWithDefaults("/wd", false, 2, null);
         }
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.applyCount(((Number)obj).intValue(), (WardrobeSwapperTask.WardrobeSettings)obj2);
   }

   public void applyCount(int idx, WardrobeSwapperTask.WardrobeSettings wardrobeSettings2) {
      this.stopIfRunning();
      wardrobeSettings = wardrobeSettings2;
      this.setRunning(true);
      if (idx < 1) {
         this.handleWardrobeSwapper("Invalid wardrobe number");
      } else {
         count = idx;
         enabled = false;
         countPrimary = -1;
         context.shiftMarkForward(DurationKt.toDuration(-1500, DurationUnit.MILLISECONDS));
         NebulaChatLogger.logText("Wardrobe Swapper", "Swapping to wardrobe " + count);
      }
   }

   private void handleWardrobeSwapperPrimary(String str) {
      NebulaChatLogger.logText("Wardrobe Swapper", str);
      Function0 action = wardrobeSettings != null ? wardrobeSettings.getCallback() : null;
      this.stopTask();
      if (action != null) {
         action.invoke();
      }
   }

   public void applyCountPrimary(int idx, WardrobeSwapperTask.WardrobeSettings wardrobeSettings2) {
      if (!this.isRunning()) {
         this.applyCount(idx, wardrobeSettings2);
      } else {
         wardrobeSettings = wardrobeSettings2;
      }
   }

   public static final void updateState() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         player.closeContainer();
      }
   }

   

   public static final class WardrobeSettings {
      public final Function0 callback;
      public final Function0 failCallback;

      public final Function0 getCallback() {
         return this.callback;
      }

      public final Function0 getFailCallback() {
         return this.failCallback;
      }

      public WardrobeSettings() {
         this(null, null, 3, null);
      }

      public WardrobeSettings(Function0 action, Function0 action2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            action = null;
         }

         if ((idx & 2) != 0) {
            action2 = null;
         }

         this(action, action2);
      }

      public WardrobeSettings(Function0 callback2, Function0 failCallback2) {
         super();
         this.callback = callback2;
         this.failCallback = failCallback2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WardrobeSwapperTask.WardrobeSettings)) {
            return false;
         } else {
            WardrobeSwapperTask.WardrobeSettings wardrobeSettings2 = (WardrobeSwapperTask.WardrobeSettings)other;
            return (Objects.equals(this.callback, wardrobeSettings2.callback)) && (Objects.equals(this.failCallback, wardrobeSettings2.failCallback));
         }
      }

      @Override
      public String toString() {
         return "WardrobeSettings(callback=" + this.callback + ", failCallback=" + this.failCallback + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.callback == null ? 0 : this.callback.hashCode();
         return idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
      }
   }
}
