package zip.nebula.client.feature.combat.core;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.CombatModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.combat.LushlilacBuffTask;
public final class AutoSaltFeature implements FeatureBase {
   public static final AutoSaltFeature INSTANCE = new AutoSaltFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory autoSaltCategory = ConfigManager.getOrCreateCategoryWithDefaults(CombatModule.INSTANCE.getConfigManager(), "Auto Salt", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Enable Auto Salt",
      "Keeps a Lushlilac salt active for its Charm Chance while a combat macro runs (Combat, Slayer, Diana, Pelt Hunter). When the macro starts and whenever the salt runs out, it reads the active salt from the Salts widget of the tab list or from /effects. With none active it buys the picked salt on the Bazaar and eats it. Buying needs a Booster Cookie. Macros in the Rift are skipped.",
      null,
      null,
      24,
      null
   );
   public static final DropdownSetting saltDelegate;
   public static final SliderSetting maxPriceDelegate;


   private int getSalt() {
      return ((Number)saltDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }




   private Number getMaxPrice() {
      return (Number)maxPriceDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled() && LushlilacBuffTask.INSTANCE.isItemStack()) {
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            MacroBase macroBase = activeMacro;
            if (Objects.equals(macroBase.getParentModule().getCategoryName(), "Combat") && !macroBase.isPaused() && macroBase.shouldReturnBack()) {
               if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
                  macroBase.pause(MacroInterruptType.SALT);
                  LushlilacBuffTask.INSTANCE
                     .executeLushlilacPurchase(
                        (LushlilacItemType)LushlilacItemType.getEntries().get(this.getSalt()),
                        new LushlilacBuffTask.StateSnapshot(
                           this.getMaxPrice().doubleValue(), ((Runnable) AutoSaltFeature::updateAutoSalt), ((kotlin.jvm.functions.Function1) str -> AutoSaltFeature.resolveAutoSalt(macroBase, (java.lang.String) str))
                        )
                     );
               }
            }
         }
      }
   }

   public static final boolean shouldSaltReady() {
      return !INSTANCE.getEnabled();
   }


   @Override
   public SettingCategory getSettingCategory() {
      return autoSaltCategory;
   }











   public static final Unit resolveAutoSalt() {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         activeMacro.unpause(MacroInterruptType.SALT);
      }

      return Unit.INSTANCE;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(AutoSaltFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(AutoSaltFeature.class, "salt", "getSalt()I", 0),
         new PropertyReference1Impl(AutoSaltFeature.class, "maxPrice", "getMaxPrice()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      Iterable entries = LushlilacItemType.getEntries();
      String str = "Lushlilac gives +0.5 Charm Chance for 8h, Lushlilac Bonbon +0.625 for 12h, Prime +0.75 for 18h and Exalted +1 for 24h. The tiers don't stack, so an active salt of another tier is kept until it runs out.";
      String str2 = "Salt";
      byte byteVal = 0;
      FeatureBase featureBase2 = featureBase;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item : entries) {
         LushlilacItemType lushlilacItemType = (LushlilacItemType)item;
         list.add(lushlilacItemType.getText());
      }

      List list2 = (List)list;
      Collection collection = list2;
      saltDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase2, byteVal, str2, str, (String[])collection.toArray(new String[0]), ((kotlin.jvm.functions.Function0) AutoSaltFeature::shouldSaltReadySecondary), null, 32, null
      );
      maxPriceDelegate = FeatureBase.numberSettingWithDefaults(
         INSTANCE,
         500000,
         "Max Price",
         "Above this price no salt is bought, and the macro runs without one until the price drops.",
         1000,
         1000000,
         -3,
         null,
         ((kotlin.jvm.functions.Function0) AutoSaltFeature::shouldSaltReady),
         null,
         320,
         null
      );
   }

   public static final Unit resolveAutoSalt(MacroBase macroBase, String str) {
      NebulaChatLogger.processTextSecondary("Auto Salt", str);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.AUTOMATION);
      return Unit.INSTANCE;
   }

   public static final void updateAutoSalt() {
      TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) AutoSaltFeature::resolveAutoSalt));
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean shouldSaltReadySecondary() {
      return !INSTANCE.getEnabled();
   }

}
