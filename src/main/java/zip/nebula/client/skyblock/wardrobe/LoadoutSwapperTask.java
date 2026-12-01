package zip.nebula.client.skyblock.wardrobe;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.MatchGroup;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class LoadoutSwapperTask extends SubTaskBase {
   public static final LoadoutSwapperTask INSTANCE = new LoadoutSwapperTask();
   public static int count = -1;
   public static LoadoutSwapperTask.LoadoutSettings loadoutSettings;
   public static final Regex LOADOUTS_PATTERN = new Regex("\\((\\d+)/(\\d+)\\) Loadouts");
   public static final Regex MATCH_PATTERN = new Regex("^Pet: \\[Lvl \\d+\\] (?<name>[A-Za-z ]+?)(?: \u2726)?$");
   public static final CooldownTimer context = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
   public static boolean enabled;
   public static final CooldownTimer contextPrimary = new CooldownTimer(
      DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
      null
   );
   public static final CooldownTimer contextSecondary = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
   public static boolean enabledPrimary = true;

   private void handleWardrobeSwapper(String str) {
      NebulaChatLogger.processTextSecondary("Wardrobe Swapper", str);
      Function0 action = loadoutSettings != null ? loadoutSettings.getFailCallback() : null;
      this.stopTask();
      if (action != null) {
         action.invoke();
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         NebulaRuntime.processCompletionCallbackSecondary(((Runnable) LoadoutSwapperTask::updateState));
         count = -1;
         loadoutSettings = null;
         enabledPrimary = true;
         enabled = false;
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.applyCountPrimary(((Number)obj).intValue(), (LoadoutSwapperTask.LoadoutSettings)obj2);
   }

   private void handleWardrobeSwapperPrimary(String str) {
      NebulaChatLogger.logText("Wardrobe Swapper", str);
      Function0 action = loadoutSettings != null ? loadoutSettings.getCallback() : null;
      this.stopTask();
      if (action != null) {
         action.invoke();
      }
   }

   public static final void updateState() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         player.closeContainer();
      }
   }

   public void applyCount(int idx, LoadoutSwapperTask.LoadoutSettings loadoutSettings2) {
      if (!this.isRunning()) {
         this.applyCountPrimary(idx, loadoutSettings2);
      } else {
         loadoutSettings = loadoutSettings2;
      }
   }

   public final int transformCount(int idx) {
      int index = (idx - 1) % 12;
      int index2 = index / 3 + 1;
      int index3 = index % 3 + 5;
      return index2 * 9 + index3;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning() && enabled) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         if (str.startsWith("You equipped")) {
            this.handleWardrobeSwapperPrimary("Swapped to loadout " + count);
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      MatchResult match = null;
      if (this.isRunning() && CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
         if (MinecraftAccessor.getInstance().gui.screen() != null) {
            String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            if (textAlt != null) {
               String str = textAlt;
               if (enabledPrimary) {
                  contextPrimary.reset();
                  enabledPrimary = false;
               } else {
                  MatchResult match2 = KotlinStringUtils.regexFind(LOADOUTS_PATTERN, str);
                  if (match2 != null) {
                     List groups = match2.getGroupValues();
                     if (groups != null) {
                        textAlt = (String)groups.get(1);
                        if (textAlt != null) {
                           int idx = Integer.parseInt(textAlt);
                           int index = Integer.parseInt((String)match2.getGroupValues().get(2));
                           int index2 = (count - 1) / 12 + 1;
                           if (idx != index2) {
                              if (idx == index) {
                                 this.handleWardrobeSwapper("Could not find loadout " + count);
                                 return;
                              }

                              String[] strs = new String[]{"Next Page"};
                              Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
                              if (intVal == null) {
                                 this.handleWardrobeSwapper("Could not find next page button");
                                 return;
                              }

                              SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, intVal, ClickAction.PRIMARY, null, 4, null);
                              contextPrimary.reset();
                              return;
                           }

                           int index3 = this.transformCount(count);
                           ItemStack stack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(index3);
                           if (stack == null) {
                              return;
                           }

                           ItemStack stack2 = stack;
                           if (stack2.isEmpty()) {
                              return;
                           }

                           Iterable iterable = SkyBlockItemUtils.resolveItems(stack2);
                           boolean matched;
                           if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                              matched = false;
                           } else {
                              Iterator it = iterable.iterator();

                              matched = false;
                              while (it.hasNext()) {

                                 Object obj = it.next();
                                 String text = (String)obj;
                                 if (NebulaRuntime.parseTextSecondary(text).contains("You must customize this")) {
                                    matched = true;
                                    break;
                                 }
                              }
                           }

                           if (matched) {
                              this.handleWardrobeSwapper("This loadout isn't set up yet!");
                              return;
                           }

                           iterable = SkyBlockItemUtils.resolveItems(stack2);
                           boolean matched2;
                           if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                              matched2 = false;
                           } else {
                              Iterator it2 = iterable.iterator();

                              matched2 = false;
                              while (it2.hasNext()) {

                                 Object item = it2.next();
                                 String text2 = (String)item;
                                 if (NebulaRuntime.parseTextSecondary(text2).contains("Unlock more slots from")) {
                                    matched2 = true;
                                    break;
                                 }
                              }
                           }

                           if (matched2) {
                              this.handleWardrobeSwapper("This loadout is locked!");
                              return;
                           }

                           Item itemStack = stack2.getItem();
                           if (itemStack instanceof DyeItem) {
                              this.handleWardrobeSwapper("This loadout isn't set up yet!");
                              return;
                           }

                           Iterable iterable2 = SkyBlockItemUtils.resolveItems(stack2);
                           boolean matched3;
                           if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                              matched3 = false;
                           } else {
                              Iterator it3 = iterable2.iterator();

                              matched3 = false;
                              while (it3.hasNext()) {

                                 Object item2 = it3.next();
                                 String text3 = (String)item2;
                                 if (NebulaRuntime.parseTextSecondary(text3).contains("Left-click to equip!")
                                    )
                                  {
                                    matched3 = true;
                                    break;
                                 }
                              }
                           }

                           if (!matched3) {
                              this.handleWardrobeSwapperPrimary("Swapped to loadout " + count);
                              return;
                           }

                           if (enabled && !CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)) {
                              return;
                           }

                           Iterator it4 = SkyBlockItemUtils.resolveItems(stack2).iterator();

                           match = null;
                           while (it4.hasNext()) {
                                 String text4 = (String)it4.next();
                                 MatchResult match3 = MATCH_PATTERN.matchEntire(StringsKt.trim(NebulaRuntime.parseTextSecondary(text4)).toString());
                                 if (match3 == null) {
                                    continue;
                                 }

                                 match = match3;
                                 break;
                              }

                           if (match != null) {
                              MatchResult match4 = match;
                              MatchGroup matchGroup = RegexExtensionsJDK8Kt.get(match4.getGroups(), "name");
                              SkyBlockProfileTracker.INSTANCE.setText(matchGroup != null ? matchGroup.getValue() : null);
                           }

                           SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index3, ClickAction.PRIMARY, null, 4, null);
                           enabled = true;
                           contextPrimary.reset();
                           contextSecondary.reset();
                           return;
                        }
                     }
                  }
               }
            }
         } else if (context.hasElapsed(true)) {
            NebulaChatLogger.valueWithDefaults("/loadout", false, 2, null);
         }
      }
   }

   public void applyCountPrimary(int idx, LoadoutSwapperTask.LoadoutSettings loadoutSettings2) {
      this.stopIfRunning();
      loadoutSettings = loadoutSettings2;
      this.setRunning(true);
      if (idx < 1) {
         this.handleWardrobeSwapper("Invalid loadout number");
      } else {
         count = idx;
         enabled = false;
         enabledPrimary = true;
         context.shiftMarkForward(DurationKt.toDuration(-1500, DurationUnit.MILLISECONDS));
         NebulaChatLogger.logText("Loadout Swapper", "Swapping to loadout " + count);
      }
   }

   public static final class LoadoutSettings {
      public final Function0 callback;
      public final Function0 failCallback;

      public final Function0 getFailCallback() {
         return this.failCallback;
      }

      public final Function0 getCallback() {
         return this.callback;
      }

      public LoadoutSettings() {
         this(null, null, 3, null);
      }

      public LoadoutSettings(Function0 action, Function0 action2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            action = null;
         }

         if ((idx & 2) != 0) {
            action2 = null;
         }

         this(action, action2);
      }

      public LoadoutSettings(Function0 callback2, Function0 failCallback2) {
         super();
         this.callback = callback2;
         this.failCallback = failCallback2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof LoadoutSwapperTask.LoadoutSettings)) {
            return false;
         } else {
            LoadoutSwapperTask.LoadoutSettings loadoutSettings2 = (LoadoutSwapperTask.LoadoutSettings)other;
            return (Objects.equals(this.callback, loadoutSettings2.callback)) && (Objects.equals(this.failCallback, loadoutSettings2.failCallback));
         }
      }

      @Override
      public String toString() {
         return "LoadoutSettings(callback=" + this.callback + ", failCallback=" + this.failCallback + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.callback == null ? 0 : this.callback.hashCode();
         return idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
      }
   }
}
