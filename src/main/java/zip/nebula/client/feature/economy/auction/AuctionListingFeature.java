package zip.nebula.client.feature.economy.auction;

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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AuctionListingFeature extends MacroBase implements FeatureBase {
   public static final AuctionListingFeature INSTANCE = new AuctionListingFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final Role requiredRole = Role.Beta;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final boolean enabled = false;
   public static final boolean secondaryEnabled = false;
   public static final KeybindSetting toggleAuctionManagementSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Auction Management", null, ((kotlin.jvm.functions.Function1) boolVal -> AuctionListingFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final DropdownSetting actionDelegate;
   public static final ToggleSetting relistDelistedItemsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Relist Delisted Items", "Relist items returned by delisting using Nova pricing.", ((kotlin.jvm.functions.Function0) AuctionListingFeature::shouldListingReady), null, 16, null
   );
   public static final ToggleSetting preserveHotbarSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Preserve Hotbar", "Exclude the hotbar when listing the inventory.", ((kotlin.jvm.functions.Function0) AuctionListingFeature::shouldListingReadyFallback), null, 16, null
   );
   public static final ToggleSetting dontListLowValueItemsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Don't List Low Value Items",
      "Skip inventory stacks below the minimum BIN price. Ignored by List Hand.",
      ((kotlin.jvm.functions.Function0) AuctionListingFeature::shouldListingReadyAuxiliary),
      null,
      16,
      null
   );
   public static final SliderSetting minimumListingPriceMillionsSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      1.0,
      "Minimum Listing Price (Millions)",
      "Minimum total BIN price per stack, in millions of coins.",
      0.1,
      1000.0,
      1,
      null,
      ((kotlin.jvm.functions.Function0) AuctionListingFeature::shouldListingReadyAlt),
      null,
      320,
      null
   );
   public static final DropdownSetting delistingDelegate;
   public static final SliderSetting durationHoursSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 48, "Duration (Hours)", "How long to list each BIN.", 1, 336, 0, null, ((kotlin.jvm.functions.Function0) AuctionListingFeature::shouldListingReadyExtended), null, 352, null
   );

   private int getDelisting() {
      return ((Number)delistingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5])).intValue();
   }

   @Override
   public boolean shouldAllowMovementKeys() {
      return secondaryEnabled;
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   public static final boolean shouldListingReady() {
      return INSTANCE.getAction() < 2;
   }

   public static final boolean shouldListingReadySecondary() {
      return INSTANCE.getAction() >= 2;
   }

   public static final boolean shouldListingReadyAlt() {
      return !INSTANCE.shouldListingReadyExtra() || !INSTANCE.getDontListLowValueItems();
   }

   public static final boolean shouldListingReadyFallback() {
      return INSTANCE.getAction() != 1;
   }

   private boolean getPreserveHotbar() {
      return (Boolean)preserveHotbarSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }


   private boolean shouldListingReadyExtra() {
      return this.getAction() == 1 || this.getAction() >= 2 && this.getRelistDelistedItems();
   }

   public static final Unit resolveAuctionListing() {
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
      return Unit.INSTANCE;
   }


   @Override
   public void onDisable() {
      AuctionListingManager.INSTANCE.stopTask();
   }



   private boolean getRelistDelistedItems() {
      return (Boolean)relistDelistedItemsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean shouldListingReadyAuxiliary() {
      return !INSTANCE.shouldListingReadyExtra();
   }

   @Override
   public boolean shouldReturnBack() {
      return enabled;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleAuctionManagementSetting;
   }

   @Override
   public boolean onEnable() {
      if (AuctionMacroFeature.INSTANCE.getCurrentState() == AuctionMacroFeature.AuctionMacroState.Buying) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Wait for the current auction purchase to finish.");
         return false;
      } else {
         if (MinecraftAccessor.getInstance().gui.screen() != null && SkyBlockMenuHelper.INSTANCE.getCount() < 0) {
            MinecraftAccessor.getInstance().gui.setScreen(null);
         }

         AuctionListingManager.SecondaryContract.Contract contract = this.getAction() == 0 ? AuctionListingManager.SecondaryContract.HandSpec.INSTANCE : AuctionListingManager.SecondaryContract.InventorySpec.INSTANCE;

         AuctionListingManager.SecondaryContract secondaryContract = switch (this.getAction()) {
            case 2 -> (AuctionListingManager.SecondaryContract)AuctionListingManager.SecondaryContract.DelistSpec.INSTANCE;
            case 3 -> (AuctionListingManager.SecondaryContract)AuctionListingManager.SecondaryContract.DelistOverpricedSpec.INSTANCE;
            default -> switch (this.getDelisting()) {
               case 1 -> new AuctionListingManager.SecondaryContract.Manage(contract, AuctionListingManager.SecondaryContract.DelistOverpricedSpec.INSTANCE);
               case 2 -> new AuctionListingManager.SecondaryContract.Manage(contract, AuctionListingManager.SecondaryContract.DelistSpec.INSTANCE);
               default -> contract;
            };
         };
         boolean flag = this.getAction() == 1 && this.getPreserveHotbar();
         long val = this.shouldListingReadyExtra() && this.getDontListLowValueItems() ? (long)(this.getMinimumListingPriceMillions().doubleValue() * (double)1000000) : 0L;
         boolean matched = this.getAction() >= 2 && this.getRelistDelistedItems();
         int idx = this.getDurationHours().intValue();
         AuctionListingManager.INSTANCE.updateAltEntry(
            secondaryContract, new AuctionListingManager.ListingSettings(AuctionListingManager.Contract.AutomaticPricingSpec.INSTANCE, flag, idx, val, matched, ((kotlin.jvm.functions.Function0) AuctionListingFeature::resolveAuctionListing), ((kotlin.jvm.functions.Function1) str -> AuctionListingFeature.resolveText((java.lang.String) str)))
         );
         return AuctionListingManager.INSTANCE.isRunning();
      }
   }

   public static final Unit resolveText(String str) {
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }

   private int getAction() {
      return ((Number)actionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   private Number getDurationHours() {
      return (Number)durationHoursSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public static final boolean shouldListingReadyExtended() {
      return INSTANCE.getAction() >= 2 && !INSTANCE.getRelistDelistedItems();
   }


   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }





   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }


   private Number getMinimumListingPriceMillions() {
      return (Number)minimumListingPriceMillionsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }





   public AuctionListingFeature() {
      super("Auction Listing", QolModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(AuctionListingFeature.class, "action", "getAction()I", 0),
         new PropertyReference1Impl(AuctionListingFeature.class, "relistDelistedItems", "getRelistDelistedItems()Z", 0),
         new PropertyReference1Impl(AuctionListingFeature.class, "preserveHotbar", "getPreserveHotbar()Z", 0),
         new PropertyReference1Impl(AuctionListingFeature.class, "dontListLowValueItems", "getDontListLowValueItems()Z", 0),
         new PropertyReference1Impl(AuctionListingFeature.class, "minimumListingPriceMillions", "getMinimumListingPriceMillions()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(AuctionListingFeature.class, "delisting", "getDelisting()I", 0),
         new PropertyReference1Impl(AuctionListingFeature.class, "durationHours", "getDurationHours()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"List Hand", "List Inventory", "Delist All", "Delist Overpriced"};
      actionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Action", null, strs, null, null, 52, null);
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"None", "Overpriced", "All"};
      delistingDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase,
         0,
         "Also Delist",
         "Delist before listing when space permits. Inventory listing also relists returned items.",
         strs2,
         ((kotlin.jvm.functions.Function0) AuctionListingFeature::shouldListingReadySecondary),
         null,
         32,
         null
      );
   }

   private boolean getDontListLowValueItems() {
      return (Boolean)dontListLowValueItemsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

}
