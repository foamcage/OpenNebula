package zip.nebula.client.feature.misc.general;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.ClientWorldEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSellSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.economy.bazaar.NpcSellSettings;
import zip.nebula.client.feature.economy.bazaar.NpcSellTarget;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.miningqol.forge.AutoForgeFeature;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.MiscModule;
import zip.nebula.client.skyblock.item.ItemRarity;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.menu.TradeFailureReason;
import zip.nebula.client.skyblock.menu.TradesMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.rotation.human.MouseMovementSimulator;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AutoSellFeature implements FeatureBase {
   public static final AutoSellFeature INSTANCE = new AutoSellFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory autoSellCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiscModule.INSTANCE.getConfigManager(), "Auto Sell", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Auto Sell", null, null, null, 28, null);
   public static final OrderableMultiSelectSetting sellTypeDelegate;
   public static final StringListSetting tradeItemsSetting = FeatureBase.listSettingWithDefaults(
      INSTANCE,
      CollectionsKt.emptyList(),
      "Trade items",
      "Items to sell in the trade menu. An entry matches every item whose name contains it.",
      0,
      0,
      null,
      null,
      120,
      null
   );
   public static final ToggleSetting sellRunesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Sell Runes", "Sells runes in the trade menu, whatever the Max Rarity.", null, null, 24, null
   );
   public static final ToggleSetting keepLegendaryRunesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Keep Legendary Runes", null, ((kotlin.jvm.functions.Function0) AutoSellFeature::shouldAutoSell), null, 20, null
   );
   public static final DropdownSetting maxRarityDelegate;
   public static final RangeSliderSetting clickDelayDelegate;
   public static boolean active;
   public static int counter;
   public static boolean currentActive;
   public static final Set TRACKED_SET;
   public static final CooldownTimer cooldownTimer;
   public static final CooldownTimer activeCooldownTimer;

   private void updateAutoSell() {
      active = false;
      counter = 0;
      NebulaChatLogger.processTextAlternate("Auto Sell", "Finished, resuming the macro.");
      new ClientWorldEvent.Join().postEvent();
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         activeMacro.unpause(MacroInterruptType.AUTO_SELL);
      }
   }

   public static final boolean canAutoSellFeature(AutoSellFeature autoSellFeature, ItemStack stack) {
      return autoSellFeature.matchesRune(stack);
   }

   private long resolveAutoSell() {
      return DurationKt.toDuration(
         Random.Default
            .nextLong(
               (long)this.getClickDelay().getMin(),
               RangesKt.coerceAtLeast((long)this.getClickDelay().getMax(), (long)this.getClickDelay().getMin()) + 1L
            ),
         DurationUnit.MILLISECONDS
      );
   }

   private boolean getSellRunes() {
      return (Boolean)sellRunesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final boolean hasItems(List list) {
      if (this.canAutoSellNow(true) && this.matchesNPCSellTarget(list) != null) {
         active = true;
         this.handleItems(list);
         return true;
      } else {
         return false;
      }
   }

   private boolean getKeepLegendaryRunes() {
      return (Boolean)keepLegendaryRunesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private MinMaxValue getClickDelay() {
      return (MinMaxValue)clickDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public final void updateAutoSellNow() {
      if (active) {
         BazaarInstantSeller.INSTANCE.stopIfRunning();
         TradesMenuHelper.INSTANCE.stopIfRunning();
      }

      active = false;
      counter = 0;
      currentActive = false;
   }


   public final boolean isActive() {
      return active;
   }

   public static NpcSellTarget resolveNPCSellTarget(AutoSellFeature autoSellFeature, List list, int idx, Object obj) {
      if ((idx & 1) != 0) {
         list = CollectionsKt.emptyList();
      }

      return autoSellFeature.matchesNPCSellTarget(list);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      activeCooldownTimer.reset();
      this.updateAutoSellNow();
   }

   public final boolean canAutoSell(boolean flag) {
      if (!this.canAutoSellNow(true)) {
         return false;
      } else if (new ClientWorldEvent.Leave().postEvent()) {
         return false;
      } else {
         Set set = this.collectTrackedSet();
         if (set.isEmpty() && resolveNPCSellTarget(this, null, 1, null) == null) {
            return false;
         } else {
            NebulaChatLogger.processTextAlternate("Auto Sell", "Starting.");
            if (flag) {
               MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
               if (activeMacro != null) {
                  activeMacro.pause(MacroInterruptType.AUTO_SELL);
               }
            }

            active = true;
            if (set.isEmpty()) {
               handleAutoSellFeature(this, null, 1, null);
            } else {
               this.handleTrackedSet(set);
            }

            return true;
         }
      }
   }




   @Subscribe
   private void onStarting(MacroLifecycleEvent.Starting starting) {
      if (this.getEnabled() && this.getSellType().length == 0) {
         NebulaChatLogger.processTextPrimary("AutoSell sell type is empty! Configure it in the Misc module.");
         starting.cancel();
      }
   }

   @Subscribe
   private void onPre(MinecraftTickEvent.Pre pre) {
      if (!this.getEnabled()) {
         if (active) {
            this.updateAutoSellNow();
            new ClientWorldEvent.Join().postEvent();
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro != null) {
               activeMacro.unpause(MacroInterruptType.AUTO_SELL);
            }
         }
      } else {
         if (!active && MacroLifecycleManager.INSTANCE.hasState()) {
            this.updateAutoSellSafe();
         }
      }
   }

   private int[] getSellType() {
      return (int[])sellTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private void updateAutoSellSafe() {
      if (!SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
         currentActive = false;
      }

      if (!currentActive && this.canAutoSellNow(false)) {
         counter++;
         if (counter >= 10) {
            counter = 0;
            canAutoSellFeature(this, false, 1, null);
            currentActive = true;
         }
      } else {
         counter = 0;
      }
   }

   private NpcSellTarget matchesNPCSellTarget(List list) {
      if (!ArraysKt.contains(this.getSellType(), 2)) {
         return null;
      } else {
         Iterable tradeItems = this.getTradeItems();
         Collection list2 = new ArrayList();

         for (Object item : tradeItems) {
            String str = (String)item;
            if (!StringsKt.isBlank(str)) {
               list2.add(item);
            }
         }

         List list3 = CollectionsKt.plus((List)list2, list);
         if (list3.isEmpty() && !this.getSellRunes()) {
            NebulaChatLogger.processTextPrimary("Auto Sell", "Trade menu selected but no trade items configured. Skipping.");
            return null;
         } else {
            ItemRarity itemRarity = (ItemRarity)ItemRarity.getEntries().get(this.getMaxRarity());
            NpcSellTarget npcSellTarget = new NpcSellTarget(list3, ((kotlin.jvm.functions.Function1) (_a0) -> AutoSellFeature.canAutoSellFeature((AutoSellFeature)(this), ((ItemStack) _a0))));
            boolean flag = false;

            for (ItemStack stack : ((Iterable<ItemStack>)(SkyBlockMenuHelper.INSTANCE.getItemsFallback()))) {
               if (!stack.isEmpty()) {
                  if (this.matchesRune(stack)) {
                     flag = true;
                  } else if (TradesMenuHelper.INSTANCE.canHandleItemStack(stack, list3)) {
                     ItemRarity itemRarity2 = SkyBlockItemUtils.resolveCommon(stack);
                     if (itemRarity2.compareTo(itemRarity) <= 0) {
                        flag = true;
                     } else {
                        String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).toString();
                        if (TRACKED_SET.add(text)) {
                           String text2 = itemRarity2 == ItemRarity.UNKNOWN
                              ? "its rarity is unknown"
                              : "it is "
                                 + NebulaRuntime.resolveTextAlt(itemRarity2.name())
                                 + ", above the Max Rarity ("
                                 + NebulaRuntime.resolveTextAlt(itemRarity.name())
                                 + ")";
                           NebulaChatLogger.processTextPrimary("Auto Sell", "Keeping " + text + " in the trade menu: " + text2 + ".");
                        }
                     }
                  }
               }
            }

            return flag ? npcSellTarget : null;
         }
      }
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onResumed(MacroLifecycleEvent.Resumed resumed) {
      if (!this.getEnabled()) {
         NebulaChatLogger.processTextPrimary(
            "Auto Sell", "Auto Sell is disabled. It is recommended to enable it in the Misc module to automatically sell items when your inventory is full."
         );
      } else {
         this.updateAutoSellNow();
         TRACKED_SET.clear();
      }
   }

   public static void handleAutoSellFeature(AutoSellFeature autoSellFeature, List list, int idx, Object obj) {
      if ((idx & 1) != 0) {
         list = CollectionsKt.emptyList();
      }

      autoSellFeature.handleItems(list);
   }

   private void handleTrackedSet(Set set) {
      BazaarInstantSeller.INSTANCE
         .startInstantSell(
            set, new BazaarInstantSellSettings(((kotlin.jvm.functions.Function0) () -> AutoSellFeature.resolveAutoSellFeature((AutoSellFeature)(this))), ((Runnable) AutoSellFeature::updateAutoSellCached), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> AutoSellFeature.handleBazaarFailureReason((BazaarFailureReason) bazaarFailureReason)))
         );
   }


   public final boolean matchesAutoSell() {
      return this.getEnabled() && ArraysKt.contains(this.getSellType(), 1);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return autoSellCategory;
   }









   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      this.updateAutoSellNow();
   }



   @Subscribe
   private void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.AUTO_SELL) {
         this.updateAutoSellNow();
      }
   }

   private void updateAutoSellDirect() {
      cooldownTimer.reset();
      NebulaChatLogger.processTextPrimary("Auto Sell", "Server error detected, pausing sell attempts for 2 minutes.");
      this.updateAutoSell();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(AutoSellFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(AutoSellFeature.class, "sellType", "getSellType()[I", 0),
         new PropertyReference1Impl(AutoSellFeature.class, "tradeItems", "getTradeItems()Ljava/util/List;", 0),
         new PropertyReference1Impl(AutoSellFeature.class, "sellRunes", "getSellRunes()Z", 0),
         new PropertyReference1Impl(AutoSellFeature.class, "keepLegendaryRunes", "getKeepLegendaryRunes()Z", 0),
         new PropertyReference1Impl(AutoSellFeature.class, "maxRarity", "getMaxRarity()I", 0),
         new PropertyReference1Impl(
            AutoSellFeature.class, "clickDelay", "getClickDelay()Lzip/nebula/client/config/setting/MinMaxValue;", 0
         )
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      int[] idxs = new int[]{0, 1, 2};
      String[] strs = new String[]{"Bazaar Inventory", "Bazaar Sacks", "Trade menu (Inventory)"};
      sellTypeDelegate = FeatureBase.multiSelectorSettingWithDefaults(
         featureBase,
         idxs,
         "Sell Types",
         "The Bazaar sells first, inventory and sacks in one visit, then the trade menu sells what is left.",
         strs,
         CollectionsKt.listOf(new IconSource("autosell")),
         null,
         null,
         96,
         null
      );
      featureBase = INSTANCE;
      Iterable entries = ItemRarity.getEntries();
      String str = "Trade items above this rarity are kept.";
      String str2 = "Max Rarity";
      byte byteVal = 2;
      FeatureBase featureBase2 = featureBase;
      Collection list = new ArrayList();

      for (Object item : entries) {
         ItemRarity itemRarity = (ItemRarity)item;
         if (itemRarity != ItemRarity.UNKNOWN) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Iterable iterable = list2;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         ItemRarity itemRarity2 = (ItemRarity)item2;
         list.add(NebulaRuntime.resolveTextAlt(itemRarity2.name()));
      }

      list2 = (List)list;
      Collection collection = list2;
      maxRarityDelegate = FeatureBase.selectorSettingWithDefaults(featureBase2, byteVal, str2, str, (String[])collection.toArray(new String[0]), null, null, 48, null);
      clickDelayDelegate = FeatureBase.minMaxSettingWithDefaults(
         INSTANCE, 150, 300, "Click Delay", "Random delay before each click in the Bazaar and the trade menu (ms).", 0, 1000, 0, null, null, 448, null
      );
      TRACKED_SET = new LinkedHashSet();
      cooldownTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.MINUTES));
      activeCooldownTimer = new CooldownTimer(DurationKt.toDuration(20, DurationUnit.SECONDS));
   }

   private int getMaxRarity() {
      return ((Number)maxRarityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5])).intValue();
   }

   private List getTradeItems() {
      return (List)tradeItemsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final long resolveAutoSellFeature(AutoSellFeature autoSellFeature) {
      return autoSellFeature.resolveAutoSell();
   }

   private Set collectTrackedSet() {
      Set set = SetsKt.createSetBuilder();
      if (ArraysKt.contains(INSTANCE.getSellType(), 0)) {
         set.add(AutoSellSource.INVENTORY);
      }

      if (ArraysKt.contains(INSTANCE.getSellType(), 1)) {
         set.add(AutoSellSource.SACKS);
      }

      return SetsKt.build(set);
   }

   public static final boolean shouldAutoSell() {
      return !INSTANCE.getSellRunes();
   }

   public static final Unit handleTradeFailureReason(TradeFailureReason tradeFailureReason) {
      switch (tradeFailureReason) {
         case SERVER_ERROR:
            INSTANCE.updateAutoSellDirect();
            return Unit.INSTANCE;
         case NO_ITEMS:
            NebulaChatLogger.logText("Auto Sell", "Nothing to sell in the trade menu.");
            break;
         default:
            NebulaChatLogger.processTextSecondary("Auto Sell", "Trade menu sell failed: " + tradeFailureReason.name() + ".");
      }

      INSTANCE.updateAutoSell();
      return Unit.INSTANCE;
   }

   private void handleItems(List list) {
      if (active) {
         NpcSellTarget npcSellTarget = this.matchesNPCSellTarget(list);
         if (npcSellTarget == null) {
            this.updateAutoSell();
         } else {
            NpcSellTarget npcSellTarget2 = npcSellTarget;
            TradesMenuHelper.INSTANCE
               .applyNPCSellTarget(
                  npcSellTarget2,
                  new NpcSellSettings(
                     (ItemRarity)ItemRarity.getEntries().get(this.getMaxRarity()),
                     ((kotlin.jvm.functions.Function0) () -> AutoSellFeature.resolveAutoSellFeature((AutoSellFeature)(this))),
                     ((Runnable) AutoSellFeature::updateAutoSellFast),
                     ((kotlin.jvm.functions.Function1) tradeFailureReason -> AutoSellFeature.handleTradeFailureReason((TradeFailureReason) tradeFailureReason))
                  )
               );
         }
      }
   }

   public static boolean canAutoSellFeature(AutoSellFeature autoSellFeature, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      return autoSellFeature.canAutoSell(flag);
   }

   private boolean canAutoSellNow(boolean flag) {
      if (this.getEnabled()
         && !active
         && CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)
         && CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null)
         && (flag || KotlinStdlib.durationCompare(MacroLifecycleManager.INSTANCE.getTimestamp(), DurationKt.toDuration(5, DurationUnit.SECONDS)) >= 0)
         && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
         && SkyBlockProfileTracker.INSTANCE.isAltActive()
         && SkyBlockProfileTracker.INSTANCE.isFallbackActive()
         && SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
         if (!flag) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (!(activeMacro != null) || (!activeMacro.shouldReturnBack())) {
               return false;
            }
         }

         if (!flag) {
            MacroBase activeMacro2 = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if ((activeMacro2 != null) && (activeMacro2.isPaused())) {
               return false;
            }
         }

         if (this.getSellType().length != 0
            && (flag || SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary())
            && !BazaarAutomationManager.INSTANCE.isRunning()
            && !BazaarInstantSeller.INSTANCE.isRunning()
            && !TradesMenuHelper.INSTANCE.isRunning()
            && !WardrobeSwapperTask.INSTANCE.isRunning()
            && !LoadoutSwapperTask.INSTANCE.isRunning()
            && !AutoForgeFeature.INSTANCE.isActive()) {
            return true;
         }
      }

      return false;
   }

   private boolean matchesRune(ItemStack stack) {
      return this.getSellRunes()
         && !stack.isEmpty()
         && StringsKt.contains(SkyBlockItemUtils.resolveText(stack), "RUNE", true)
         && (!this.getKeepLegendaryRunes() || SkyBlockItemUtils.resolveCommon(stack).compareTo(ItemRarity.LEGENDARY) < 0);
   }

   public static final void updateAutoSellFast() {
      NebulaChatLogger.processTextAlternate("Auto Sell", "Finished selling to the trade menu.");
      INSTANCE.updateAutoSell();
   }

   public static final void updateAutoSellCached() {
      NebulaChatLogger.processTextAlternate("Auto Sell", "Finished selling to the Bazaar.");
      handleAutoSellFeature(INSTANCE, null, 1, null);
   }


   public static final Unit handleBazaarFailureReason(BazaarFailureReason bazaarFailureReason) {
      if (bazaarFailureReason == BazaarFailureReason.SERVER_ERROR) {
         INSTANCE.updateAutoSellDirect();
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.processTextSecondary("Auto Sell", "Bazaar sell failed: " + bazaarFailureReason.name() + ".");
         handleAutoSellFeature(INSTANCE, null, 1, null);
         return Unit.INSTANCE;
      }
   }


   


}
