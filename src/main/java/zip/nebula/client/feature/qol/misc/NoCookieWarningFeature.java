package zip.nebula.client.feature.qol.misc;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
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
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.CombatMacroFeature;
import zip.nebula.client.feature.combat.DianaMacroFeature;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.overlay.NotificationSeverity;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;

public final class NoCookieWarningFeature implements FeatureBase {
   public static final NoCookieWarningFeature INSTANCE = new NoCookieWarningFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory noCookieWarningCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "No Cookie Warning", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "No Cookie Warning", null, null, null, 28, null);
   public static final SliderSetting coinsThresholdSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1000000, "Coins Threshold", null, 1000000, 10000000, 0, null, ((kotlin.jvm.functions.Function0) NoCookieWarningFeature::shouldWarningReady), null, 324, null
   );
   public static final Set entries;
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) NoCookieWarningFeature::resolveEntries));

   private Number getCoinsThreshold() {
      return (Number)coinsThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private Set resolveLazyValue() {
      Lazy lazy = lazyValue;
      return (Set)lazy.getValue();
   }

   @Subscribe
   private void onResumed(MacroLifecycleEvent.Resumed resumed) {
      if (this.getEnabled()
         && (entries.contains(SkyBlockProfileTracker.INSTANCE.getEntry()) || CollectionsKt.contains(this.resolveLazyValue(), MacroLifecycleManager.INSTANCE.getActiveMacro()))) {
         if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive() && SkyBlockProfileTracker.INSTANCE.getAmount() >= this.getCoinsThreshold().doubleValue()) {
            ToastNotificationManager.INSTANCE
               .showToast("No Cookie Active", "You have a lot of coins without having Booster Cookie active!", NotificationSeverity.WARNING, 20000L, "no-cookie-warning");
         }
      }
   }

   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      ToastNotificationManager.INSTANCE.dismissToast("no-cookie-warning");
   }






   @Override
   public SettingCategory getSettingCategory() {
      return noCookieWarningCategory;
   }











   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(NoCookieWarningFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(NoCookieWarningFeature.class, "coinsThreshold", "getCoinsThreshold()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      SkyBlockProfileTracker.Stage[] stages = new SkyBlockProfileTracker.Stage[]{
         SkyBlockProfileTracker.Stage.SPIDERS_DEN,
         SkyBlockProfileTracker.Stage.THE_END,
         SkyBlockProfileTracker.Stage.CRIMSON_ISLE,
         SkyBlockProfileTracker.Stage.DEEP_CAVERNS,
         SkyBlockProfileTracker.Stage.DWARVEN_MINES,
         SkyBlockProfileTracker.Stage.BACKWATER_BAYOU,
         SkyBlockProfileTracker.Stage.LOTUS_ATOLL
      };
      entries = SetsKt.setOf(stages);
   }

   public static final boolean shouldWarningReady() {
      return !INSTANCE.getEnabled();
   }

   public static final Set resolveEntries() {
      MacroBase[] macroBases = new MacroBase[]{CombatMacroFeature.INSTANCE, DianaMacroFeature.INSTANCE, FishingMacroFeature.INSTANCE};
      return SetsKt.setOf(macroBases);
   }

}
