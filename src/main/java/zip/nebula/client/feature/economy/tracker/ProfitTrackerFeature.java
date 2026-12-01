package zip.nebula.client.feature.economy.tracker;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.MiscModule;

import zip.nebula.client.feature.economy.bazaar.PriceBasisMode;
public final class ProfitTrackerFeature implements FeatureBase {
   public static final ProfitTrackerFeature INSTANCE = new ProfitTrackerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory profitTrackerCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiscModule.INSTANCE.getConfigManager(), "Profit Tracker", null, 2, null);
   public static final DropdownSetting priceBasisIndexDelegate;
   public static final DropdownSetting bazaarPriceIndexDelegate;

   private int getBazaarPriceIndex() {
      return ((Number)bazaarPriceIndexDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }





   public final PriceBasisMode getPriceBasisMode() {
      return (PriceBasisMode)PriceBasisMode.getEntries().get(this.getPriceBasisIndex());
   }

   public final boolean isBasisIndex() {
      return this.getBazaarPriceIndex() == 1;
   }


   @Override
   public SettingCategory getSettingCategory() {
      return profitTrackerCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(ProfitTrackerFeature.class, "priceBasisIndex", "getPriceBasisIndex()I", 0),
         new PropertyReference1Impl(ProfitTrackerFeature.class, "bazaarPriceIndex", "getBazaarPriceIndex()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Item", "Best Tier", "Top Tier"};
      priceBasisIndexDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase,
         1,
         "Price Basis",
         "How sack, inventory and drop items are priced. Item uses the item's own price. Best Tier uses the most valuable tier of its compaction chain per item. Top Tier uses the most compacted tier.",
         strs,
         null,
         null,
         48,
         null
      );
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Insta Sell", "Sell Offer"};
      bazaarPriceIndexDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Bazaar Price", "Which bazaar price items are worth.", strs2, null, null, 48, null);
   }

   private int getPriceBasisIndex() {
      return ((Number)priceBasisIndexDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

}
