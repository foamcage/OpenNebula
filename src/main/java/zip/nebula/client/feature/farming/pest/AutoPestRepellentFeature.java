package zip.nebula.client.feature.farming.pest;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
public final class AutoPestRepellentFeature extends SubTaskBase implements FeatureBase {
   public static final AutoPestRepellentFeature INSTANCE = new AutoPestRepellentFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory execute = FarmingMacroFeature.INSTANCE.getPestsCategory();
   public static final ToggleSetting buyMaxSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Buy MAX",
      "Buys MAX (4x fewer pests, 40 copper) instead of Regular (2x, 15 copper) from SkyMart when you run out",
      ((kotlin.jvm.functions.Function0) AutoPestRepellentFeature::isInactive),
      null,
      16,
      null
   );
   public static Function0 function;
   public static Instant startedAt = Instant.Companion.getDISTANT_PAST();
   public static boolean enabled;
   public static final CooldownTimer context = new CooldownTimer(
      DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
      null
   );
   public static final CooldownTimer contextPrimary = new CooldownTimer(KotlinStdlib.durationZero());
   public static AutoPestRepellentFeature.HoldOption currentHoldOption = AutoPestRepellentFeature.HoldOption.HOLD;

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.stopIfRunning();
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         function = null;
         HotbarSlotStack.INSTANCE.applyText("farming-repellent");
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.applyUnit((Unit)obj, (Function0)obj2);
   }

   public static final boolean matchesLabel(String str, ItemStack stack) {
      return Objects.equals(SkyBlockItemUtils.resolveText(stack), str);
   }

   private String resolvePestRepellent(String str) {
      return Objects.equals(str, "PEST_REPELLENT_MAX") ? "Pest Repellent MAX" : "Pest Repellent";
   }

   public final boolean isReady() {
      return this.isReadyPrimary()
         && System.INSTANCE.now().compareTo(startedAt) >= 0
         && Objects.equals(GardenPestTracker.resolveEntry(TabListManager.INSTANCE.getStrippedLines()).isRepellentActive(), false);
   }





   private String resolvePestRepellent() {
      return this.getBuyMax() && SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "PEST_REPELLENT", false, 2, null) > 0
         ? "PEST_REPELLENT_MAX"
         : "PEST_REPELLENT";
   }

   private void updateState() {
      Function0 action = function;
      this.stopTask();
      if (action != null) {
         action.invoke();
      }
   }

   private void updateStatePrimary() {
      try {
      if (enabled) {
         this.handleAutoRepellent("Still out of Pest Repellent after buying it.");
      } else {
         int idx = Objects.equals(this.resolvePestRepellent(), "PEST_REPELLENT_MAX") ? 25 : (this.getBuyMax() ? 40 : 15);
         Iterable secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
         Iterator it = secondaryItems.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               String str = (String)item;
               if (!str.startsWith("Copper:")) {
                  continue;
               }

               obj = item;
               break;
            }

         label71: {
            String text = (String)obj;
            if (text != null) {
               String trimmed = KotlinStringUtils.substringAfter(text, ':');
               if (trimmed != null) {
                  String text2 = KotlinReflectBridge.StringsKt_substringBefore$default_2(trimmed, '(', null, 2, null);
                  if (text2 != null) {
                     CharSequence text3 = text2;
                     Appendable sb = new StringBuilder();
                     int index = 0;

                     for (int i = text3.length(); index < i; index++) {
                        char ch = text3.charAt(index);
                        if (Character.isDigit(ch)) {
                           sb.append(ch);
                        }
                     }

                     String text4 = ((StringBuilder)sb).toString();
                     if (text4 != null) {
                        obj = StringsKt.toIntOrNull(text4);
                        break label71;
                     }
                  }
               }
            }

            obj = null;
         }

         Integer intVal = (Integer)obj;
         if (intVal != null && intVal < idx) {
            this.handleAutoRepellent("Out of Pest Repellent and " + intVal + " copper isn't enough to buy more (" + idx + ").");
         } else {
            enabled = true;
            this.handleAutoRepellentAlt(AutoPestRepellentFeature.HoldOption.OPEN_MENU);
            NebulaChatLogger.processText(
               "Auto Repellent",
               "Out of Pest Repellent, buying " + this.resolvePestRepellent(this.getBuyMax() ? "PEST_REPELLENT_MAX" : "PEST_REPELLENT") + " from SkyMart"
            );
         }
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   private Integer getIndex() {
      Iterable intRange = new IntRange(0, 7);
      Iterator it = intRange.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int idx = ((Number)item).intValue();
            if (!MinecraftAccessor.getPlayer().getInventory().getItem(idx).isEmpty()) {
               continue;
            }

            obj = item;
            break;
         }

      return (Integer)obj;
   }


   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         switch (currentHoldOption) {
            case HOLD:
               if (MinecraftAccessor.getInstance().gui.screen() != null && !(MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen)) {
                  return;
               }

               String label = this.getLabel();
               if (label == null) {
                  this.updateStatePrimary();
                  return;
               }

               String str = label;
               Integer intVal = this.resolveIndexForLabel(str);
               if (intVal == null) {
                  Integer index = this.getIndex();
                  if (index != null) {
                     int idx = index;
                     this.handleAutoRepellentAlt(AutoPestRepellentFeature.HoldOption.MOVE);
                     InventoryTaskManager.invokeWithDefaults(
                        InventoryTaskManager.INSTANCE,
                        new InventoryTaskManager.Contract.ActionEntry(((kotlin.jvm.functions.Function1) stack -> AutoPestRepellentFeature.matchesLabel(str, (ItemStack) stack))),
                        idx,
                        0,
                        false,
                        ((kotlin.jvm.functions.Function1) boolVal -> AutoPestRepellentFeature.onLabel(str, ((java.lang.Boolean) boolVal).booleanValue())),
                        12,
                        null
                     );
                     return;
                  }

                  this.handleAutoRepellent("No free hotbar slot for your " + this.resolvePestRepellent(str) + ".");
                  return;
               }

               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, intVal, "farming-repellent", null, 4, null);
               if (HotbarSwapManager.INSTANCE.isState() || MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != intVal) {
                  return;
               }

               InputController.INSTANCE.rightClick();
               this.handleAutoRepellentAlt(AutoPestRepellentFeature.HoldOption.WAIT_CHAT);
               break;
            case WAIT_CHAT:
               if (KotlinStdlib.durationCompare(contextPrimary.getElapsedDuration(), DurationKt.toDuration(5, DurationUnit.SECONDS)) > 0) {
                  NebulaChatLogger.logText("Auto Repellent", "No repellent message, retrying in a minute");
                  startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(1, DurationUnit.MINUTES));
                  this.updateState();
               }
               break;
            case OPEN_MENU:
               if (KotlinStdlib.durationCompare(contextPrimary.getElapsedDuration(), DurationKt.toDuration(10, DurationUnit.SECONDS)) > 0) {
                  this.handleAutoRepellent("Couldn't buy Pest Repellent from SkyMart.");
                  return;
               }

               if (MinecraftAccessor.getInstance().gui.screen() == null
                  && KotlinStdlib.durationCompare(context.getElapsedDuration(), DurationKt.toDuration(2, DurationUnit.SECONDS)) > 0) {
                  NebulaChatLogger.valueWithDefaults("/desk", false, 2, null);
                  context.reset();
               }
               break;
            case CLICK_MENU:
               if (!CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
                  return;
               }

               String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
               String text = textAlt != null ? NebulaRuntime.parseTextSecondary(textAlt) : null;
               if (text == null) {
                  this.handleAutoRepellentAlt(AutoPestRepellentFeature.HoldOption.OPEN_MENU);
                  return;
               }

               Integer intVal2;
               if (Objects.equals(text, "Desk")) {
                  String[] strs = new String[]{"SkyMart"};
                  intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(strs);
               } else if (text.startsWith("SkyMart")) {
                  String[] strs2 = new String[]{this.resolvePestRepellent(this.resolvePestRepellent())};
                  intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(strs2);
                  if (intVal2 == null) {
                     strs2 = new String[]{"Pests"};
                     intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(strs2);
                  }
               } else if (Objects.equals(text, "Confirm")) {
                  String[] strs3 = new String[]{"Confirm"};
                  intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(strs3);
               } else {
                  intVal2 = null;
               }

               if (intVal2 == null) {
                  this.handleAutoRepellent("Didn't find what to click in the " + text + " menu.");
                  return;
               }

               int index2 = intVal2;
               SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index2, ClickAction.PRIMARY, null, 4, null);
               this.handleAutoRepellentAlt(AutoPestRepellentFeature.HoldOption.OPEN_MENU);
            case MOVE:
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return execute;
   }


   private void handleAutoRepellent(String str) {
      NebulaChatLogger.processTextPrimary("Auto Repellent", str + " Disabled until the macro restarts.");
      startedAt = Instant.Companion.getDISTANT_FUTURE();
      this.updateState();
   }








   public void applyUnit(Unit unit, Function0 action) {
      this.stopIfRunning();
      function = action;
      this.setRunning(true);
      this.handleAutoRepellentAlt(AutoPestRepellentFeature.HoldOption.HOLD);
   }



   private boolean getBuyMax() {
      return (Boolean)buyMaxSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(AutoPestRepellentFeature.class, "buyMax", "getBuyMax()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean isReadyPrimary() {
      return FarmingMacroFeature.INSTANCE.getPestSpawns() == 2;
   }

   private String getLabel() {
      String[] strs = new String[2];
      strs[0] = "PEST_REPELLENT_MAX";
      strs[1] = "PEST_REPELLENT";
      Iterable iterable = CollectionsKt.listOf(strs);
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            String str = (String)item;
            if (SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, str, false, 2, null) <= 0) {
               continue;
            }

            obj = item;
            break;
         }

      return (String)obj;
   }

   public static final Unit onLabel(String str, boolean flag) {
      if (!INSTANCE.isRunning()) {
         return Unit.INSTANCE;
      } else {
         if (flag) {
            INSTANCE.handleAutoRepellentAlt(AutoPestRepellentFeature.HoldOption.HOLD);
         } else {
            INSTANCE.handleAutoRepellent("Couldn't move your " + INSTANCE.resolvePestRepellent(str) + " to the hotbar.");
         }

         return Unit.INSTANCE;
      }
   }

   private Integer resolveIndexForLabel(String str) {
      Iterable intRange = new IntRange(0, 8);
      Iterator it = intRange.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int idx = ((Number)item).intValue();
            if (!Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx)), str)) {
               continue;
            }

            obj = item;
            break;
         }

      return (Integer)obj;
   }

   public final String getLabelPrimary() {
      String str;
      if (!this.isReadyPrimary()) {
         str = null;
      } else if (GardenPestTracker.resolveEntry(TabListManager.INSTANCE.getStrippedLines()).isRepellentActive() == null) {
         str = "Auto Repellent needs the Pests widget with its Repellent line in your tab list (/tab).";
      } else {
         str = this.getLabel();
         Integer intVal;
         if (str != null) {
            String text = str;
            intVal = this.resolveIndexForLabel(text);
         } else {
            intVal = null;
         }

         str = intVal == null && this.getIndex() == null ? "Free a hotbar slot for Auto Repellent." : null;
      }

      return str;
   }

   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      if (Objects.equals(stopped.getMacro(), FarmingMacroFeature.INSTANCE)) {
         startedAt = Instant.Companion.getDISTANT_PAST();
         enabled = false;
      }
   }

   public static final boolean isInactive() {
      return !INSTANCE.isReadyPrimary();
   }

   private void handleAutoRepellentAlt(AutoPestRepellentFeature.HoldOption holdOption) {
      if (currentHoldOption != holdOption) {
         NebulaChatLogger.logText("Auto Repellent", currentHoldOption + " -> " + holdOption);
      }

      currentHoldOption = holdOption;
      contextPrimary.reset();
   }

   @Subscribe
   private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.isRunning() && currentHoldOption == AutoPestRepellentFeature.HoldOption.OPEN_MENU) {
         this.handleAutoRepellentAlt(AutoPestRepellentFeature.HoldOption.CLICK_MENU);
         context.reset();
      }
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning()) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (currentHoldOption == AutoPestRepellentFeature.HoldOption.WAIT_CHAT
            && str.startsWith("YUM! ")
            && str.contains("Pests will now spawn")) {
            NebulaChatLogger.processTextAlternate("Auto Repellent", "Used a repellent");
            startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(30, DurationUnit.SECONDS));
            enabled = false;
            this.updateState();
         } else if (currentHoldOption == AutoPestRepellentFeature.HoldOption.WAIT_CHAT
            && str.startsWith("You already have this effect active! Try again in ")) {
            Duration duration = KotlinReflectBridge.Duration$Companion_parseOrNull_FghU774(
               Duration.Companion, StringsKt.removeSuffix(KotlinStdlib.substringAfter(str, "Try again in ", null, 2), "!")
            );
            startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), duration != null ? KotlinStdlib.durationUnbox(duration) : DurationKt.toDuration(5, DurationUnit.MINUTES));
            this.updateState();
         } else {
            AutoPestRepellentFeature.HoldOption[] holdOptions = new AutoPestRepellentFeature.HoldOption[]{AutoPestRepellentFeature.HoldOption.OPEN_MENU, AutoPestRepellentFeature.HoldOption.CLICK_MENU};
            if (SetsKt.setOf(holdOptions).contains(currentHoldOption)
               && str.startsWith("You bought Pest Repellent")) {
               if (this.getBuyMax() && !str.contains("MAX")) {
                  contextPrimary.reset();
               } else {
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                  this.handleAutoRepellentAlt(AutoPestRepellentFeature.HoldOption.HOLD);
               }
            }
         }
      }
   }


   

   public static enum HoldOption {
      HOLD,
      MOVE,
      WAIT_CHAT,
      OPEN_MENU,
      CLICK_MENU;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
