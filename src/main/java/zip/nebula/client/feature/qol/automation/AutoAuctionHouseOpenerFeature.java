package zip.nebula.client.feature.qol.automation;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.npc.SkyBlockWikiNpcLookup;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AutoAuctionHouseOpenerFeature implements FeatureBase {
   public static final AutoAuctionHouseOpenerFeature INSTANCE = new AutoAuctionHouseOpenerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory autoAuctionHouseOpenerCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Auto Auction House Opener", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto AH Opener", "Auto reopen ah when you purchase an expired/sold item from the auction house.", null, null, 24, null
   );
   public static String TEXT = "";

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.getEnabled() && MinecraftAccessor.getPlayer() != null && TEXT.length() != 0) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         if (str.contains("There was an error with the auction house!")
            && str.contains("AUCTION_EXPIRED_OR_NOT_FOUND")) {
            NebulaChatLogger.logText("Auction expired or not found, reopening AH for item: " + TEXT);
            TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) AutoAuctionHouseOpenerFeature::resolveAhs));
         }
      }
   }






   @Subscribe
   private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      String str = NebulaRuntime.parseTextSecondary(inventoryOpened.getInventory().getText());
      CharSequence text = str;
      String[] strs = new String[]{"BIN Auction View", "Confirm Purchase"};
      if (!NebulaRuntime.valueWithDefaults(text, strs, false, 2, null)) {
         TEXT = str.startsWith("Auctions: \"")
            ? StringsKt.removeSuffix(StringsKt.removePrefix(str, "Auctions: \""), "\"")
            : "";
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return autoAuctionHouseOpenerCategory;
   }











   public static final Unit resolveAhs() {
      NebulaChatLogger.valueWithDefaults("/ahs " + TEXT, false, 2, null);
      return Unit.INSTANCE;
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(AutoAuctionHouseOpenerFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

}
