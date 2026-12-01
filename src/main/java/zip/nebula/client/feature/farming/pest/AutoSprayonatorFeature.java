package zip.nebula.client.feature.farming.pest;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.nbt.CompoundTag;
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
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
public final class AutoSprayonatorFeature extends SubTaskBase implements FeatureBase {
   public static final AutoSprayonatorFeature INSTANCE = new AutoSprayonatorFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory execute = FarmingMacroFeature.INSTANCE.getPestsCategory();
   public static final SliderSetting buyAmountSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      64,
      "Bazaar Buy Amount",
      "Material bought when you run out. Needs an active Booster Cookie.",
      1,
      640,
      0,
      null,
      ((kotlin.jvm.functions.Function0) AutoSprayonatorFeature::isInactive),
      null,
      352,
      null
   );
   public static final List items = CollectionsKt.listOf(BazaarAutomationManager.INSTANCE);
   public static Function0 function;
   public static int count = -1;
   public static Instant startedAt = Instant.Companion.getDISTANT_PAST();
   public static boolean enabled;
   public static final CooldownTimer context = new CooldownTimer(KotlinStdlib.durationZero());
   public static AutoSprayonatorFeature.HoldOption currentHoldOption = AutoSprayonatorFeature.HoldOption.HOLD;

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         switch (currentHoldOption) {
            case HOLD:
               if (MinecraftAccessor.getInstance().gui.screen() != null && !(MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen)) {
                  return;
               }

               Integer intVal = this.resolveSprayonator();
               if (intVal == null) {
                  this.updateStatePrimary();
                  return;
               }

               int idx = intVal;
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "farming-sprayonator", null, 4, null);
               if (HotbarSwapManager.INSTANCE.isState() || MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
                  return;
               }

               InputController.INSTANCE.rightClick();
               this.handleAutoSprayonatorAlt(AutoSprayonatorFeature.HoldOption.WAIT_CHAT);
               break;
            case WAIT_CHAT:
               if (KotlinStdlib.durationCompare(context.getElapsedDuration(), DurationKt.toDuration(5, DurationUnit.SECONDS)) > 0) {
                  NebulaChatLogger.logText("Auto Sprayonator", "No spray message, retrying in a minute");
                  startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(1, DurationUnit.MINUTES));
                  this.updateStatePrimary();
               }
            case BUY:
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         function = null;
         HotbarSlotStack.INSTANCE.applyText("farming-sprayonator");
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.applyUnit((Unit)obj, (Function0)obj2);
   }

   @Override
   public List getActiveListeners() {
      return items;
   }

   public static final void updateState() {
      if (INSTANCE.isRunning()) {
         INSTANCE.handleAutoSprayonatorAlt(AutoSprayonatorFeature.HoldOption.HOLD);
      }
   }

   private void updateStatePrimary() {
      Function0 action = function;
      this.stopTask();
      if (action != null) {
         action.invoke();
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.stopIfRunning();
   }

   private void handleAutoSprayonator(String str) {
      NebulaChatLogger.processTextPrimary("Auto Sprayonator", str + " Disabled until the macro restarts.");
      startedAt = Instant.Companion.getDISTANT_FUTURE();
      this.updateStatePrimary();
   }


   public final String getLabel() {
      return !this.isReady()
         ? null
         : (
            this.resolveSprayonator() == null
               ? "Put your Sprayonator in the hotbar for Auto Sprayonator."
               : (
                  this.getPestTrapBaitType() == null
                     ? "Select a spray material in your Sprayonator for Auto Sprayonator."
                     : (
                        GardenPestTracker.resolveEntry(TabListManager.INSTANCE.getStrippedLines()).getSpray() == null
                           ? "Auto Sprayonator needs the Pests widget with its Spray line in your tab list (/tab)."
                           : null
                     )
               )
         );
   }




   private boolean isReady() {
      return FarmingMacroFeature.INSTANCE.getPestSpawns() == 1;
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning() && currentHoldOption == AutoSprayonatorFeature.HoldOption.WAIT_CHAT) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (str.startsWith("SPRAYONATOR! You sprayed Plot")) {
            int count2 = PestVacuumController.INSTANCE.getCount();
            PestTrapBaitType pestTrapBaitType = this.getPestTrapBaitType();
            NebulaChatLogger.processTextAlternate("Auto Sprayonator", "Sprayed Plot " + count2 + " with " + (pestTrapBaitType != null ? pestTrapBaitType.getLabelPrimary() : null));
            startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(30, DurationUnit.SECONDS));
            enabled = false;
            this.updateStatePrimary();
         } else if (Objects.equals(str, "This plot was sprayed with that item recently! Try again soon!")) {
            startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(5, DurationUnit.MINUTES));
            this.updateStatePrimary();
         } else if (str.startsWith("You cannot spray")) {
            startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(60, DurationUnit.MINUTES));
            this.updateStatePrimary();
         } else if (str.startsWith("You don't have enough ")) {
            this.updateStateSecondary();
         }
      }
   }

   public final boolean isReadyPrimary() {
      if (!this.isReady()) {
         return false;
      } else {
         int count2 = PestVacuumController.INSTANCE.getCount();
         if (count2 != count && !Objects.equals(startedAt, Instant.Companion.getDISTANT_FUTURE())) {
            startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(3, DurationUnit.SECONDS));
         }

         count = count2;
         return count2 > 0
            && System.INSTANCE.now().compareTo(startedAt) >= 0
            && Objects.equals(GardenPestTracker.resolveEntry(TabListManager.INSTANCE.getStrippedLines()).getSpray(), "None")
            && this.resolveSprayonator() != null;
      }
   }

   private PestTrapBaitType getPestTrapBaitType() {
      Integer intVal = this.resolveSprayonator();
      if (intVal != null) {
         Object str;
         label38: {
            int idx = intVal.intValue();
            CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
            if (compoundTag != null) {
               Optional text = compoundTag.getString("spray_item");
               if (text != null) {
                  str = OptionalsKt.getOrNull(text);
                  break label38;
               }
            }

            str = null;
         }

         String text2 = ((String) str);
         if (text2 != null) {
            String text3 = text2;
            Iterable entries = PestTrapBaitType.getEntries();
            Iterator it = entries.iterator();

            str = null;
            while (it.hasNext()) {

               Object obj = it.next();
               PestTrapBaitType pestTrapBaitType = (PestTrapBaitType)obj;
               if (Objects.equals(pestTrapBaitType.getLabel(), text3)) {
                  str = obj;
                  break;
               }
            }

            return (PestTrapBaitType)(str);
         }
      }

      return null;
   }


   @Override
   public SettingCategory getSettingCategory() {
      return execute;
   }





   public static final Unit onLabel(String str, BazaarFailureReason bazaarFailureReason) {
      if (INSTANCE.isRunning()) {
         INSTANCE.handleAutoSprayonator("Couldn't buy " + str + " from the Bazaar (" + bazaarFailureReason + ").");
      }

      return Unit.INSTANCE;
   }







   private Integer resolveSprayonator() {
      String[] strs = new String[]{"SPRAYONATOR"};
      return SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
   }

   private void updateStateSecondary() {
      PestTrapBaitType pestTrapBaitType = this.getPestTrapBaitType();
      if (pestTrapBaitType != null) {
         String labelPrimary = pestTrapBaitType.getLabelPrimary();
         if (labelPrimary != null) {
            String str = labelPrimary;
            if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
               this.handleAutoSprayonator("Out of " + str + " and no Booster Cookie to buy more.");
               return;
            }

            if (enabled) {
               this.handleAutoSprayonator("Still out of " + str + " after buying it.");
               return;
            }

            enabled = true;
            this.handleAutoSprayonatorAlt(AutoSprayonatorFeature.HoldOption.BUY);
            NebulaChatLogger.processText("Auto Sprayonator", "Out of " + str + ", buying " + this.getBuyAmount().intValue() + " from the Bazaar");
            BazaarAutomationManager.INSTANCE
               .start(
                  new BazaarTarget(str, BazaarOrderSide.BUY, this.getBuyAmount().intValue()),
                  new BazaarSettings(((Runnable) AutoSprayonatorFeature::updateState), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> AutoSprayonatorFeature.onLabel(str, (BazaarFailureReason) bazaarFailureReason)))
               );
            return;
         }
      }

      this.handleAutoSprayonator("No spray material selected in your Sprayonator.");
   }

   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(AutoSprayonatorFeature.class, "buyAmount", "getBuyAmount()Ljava/lang/Number;", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   private void handleAutoSprayonatorAlt(AutoSprayonatorFeature.HoldOption holdOption) {
      if (currentHoldOption != holdOption) {
         NebulaChatLogger.logText("Auto Sprayonator", currentHoldOption + " -> " + holdOption);
      }

      currentHoldOption = holdOption;
      context.reset();
   }

   private Number getBuyAmount() {
      return (Number)buyAmountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      if (Objects.equals(stopped.getMacro(), FarmingMacroFeature.INSTANCE)) {
         startedAt = Instant.Companion.getDISTANT_PAST();
         enabled = false;
      }
   }

   public static final boolean isInactive() {
      return !INSTANCE.isReady();
   }


   public void applyUnit(Unit unit, Function0 action) {
      this.stopIfRunning();
      function = action;
      this.setRunning(true);
      this.handleAutoSprayonatorAlt(AutoSprayonatorFeature.HoldOption.HOLD);
      int count2 = PestVacuumController.INSTANCE.getCount();
      PestTrapBaitType pestTrapBaitType = this.getPestTrapBaitType();
      NebulaChatLogger.logText("Auto Sprayonator", "Spraying Plot " + count2 + " with " + (pestTrapBaitType != null ? pestTrapBaitType.getLabelPrimary() : null));
   }

   public static enum HoldOption {
      HOLD,
      WAIT_CHAT,
      BUY;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   
}
