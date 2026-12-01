package zip.nebula.client.feature.foraging;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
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
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class SignalEnhancerSolverFeature implements FeatureBase {
   public static final SignalEnhancerSolverFeature INSTANCE = new SignalEnhancerSolverFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory execute = ForagingMacroFeature.INSTANCE.getSignalEnhancerSolverCategory();
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Enable Signal Enhancer Solver",
      "Plays Upgrade Signal Strength for you when you open it at the Moonglade or Torrhus Beacon. It matches both signals' color, speed and pitch, then pauses and resumes each one until it steps with its reference. The Signal Enhancer is only used up once the game is won.",
      null,
      null,
      24,
      null
   );
   public static final RangeSliderSetting clickDelaySetting = FeatureBase.minMaxSettingWithDefaults(
      INSTANCE,
      250,
      400,
      "Click Delay",
      "How long to wait between clicks, in milliseconds. Resuming a signal doesn't wait, that click has to land as the reference steps.",
      100,
      1000,
      0,
      ((kotlin.jvm.functions.Function0) SignalEnhancerSolverFeature::isInactive),
      null,
      320,
      null
   );

   public static final Unit onLabel(String str) {
      BeaconMenuOpener.INSTANCE.applyLabel(str, ((kotlin.jvm.functions.Function0) () -> SignalEnhancerSolverFeature.computeTimestamp((SignalEnhancerSolverFeature)(INSTANCE))));
      return Unit.INSTANCE;
   }

   public static final long computeTimestamp(SignalEnhancerSolverFeature signalEnhancerSolverFeature) {
      return signalEnhancerSolverFeature.getTimestamp();
   }


   @Subscribe
   private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.getEnabled()
         && !BeaconSolverFeature.INSTANCE.isRunning()
         && Objects.equals(StringsKt.trim(inventoryOpened.getInventory().getText()).toString(), "Upgrade Signal Strength")) {
         BeaconTunerSolver.FunctionHolder functionHolder = new BeaconTunerSolver.FunctionHolder(
            ((kotlin.jvm.functions.Function0) () -> SignalEnhancerSolverFeature.computeTimestamp((SignalEnhancerSolverFeature)(this))), ((kotlin.jvm.functions.Function1) boolVal -> SignalEnhancerSolverFeature.resolveSignalEnhancer(((java.lang.Boolean) boolVal).booleanValue())), ((kotlin.jvm.functions.Function1) str -> SignalEnhancerSolverFeature.onLabel((java.lang.String) str))
         );
         if (BeaconTunerSolver.INSTANCE.canHandleLabel(inventoryOpened.getInventory().getText(), inventoryOpened.getInventory().getCount(), functionHolder)) {
            NebulaChatLogger.processText("Signal Enhancer Solver", "Playing Upgrade Signal Strength");
         }
      }
   }




   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }


   @Override
   public SettingCategory getSettingCategory() {
      return execute;
   }








   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }




   public static final Unit resolveSignalEnhancer(boolean flag) {
      NebulaChatLogger.logText("Signal Enhancer Solver", "Upgrade Signal Strength closed" + (flag ? " with both signals in time" : ""));
      return Unit.INSTANCE;
   }

   private MinMaxValue getClickDelay() {
      return (MinMaxValue)clickDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(SignalEnhancerSolverFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(
            SignalEnhancerSolverFeature.class, "clickDelay", "getClickDelay()Lzip/nebula/client/config/setting/MinMaxValue;", 0
         )
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private long getTimestamp() {
      return BeaconTunerSolver.INSTANCE.computeTimestamp(this.getClickDelay());
   }



}
