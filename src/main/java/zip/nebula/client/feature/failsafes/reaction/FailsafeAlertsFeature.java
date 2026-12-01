package zip.nebula.client.feature.failsafes.reaction;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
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
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.nativebridge.WindowFocusBridge;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.feature.failsafes.detector.FailsafeAudioChannel;
import zip.nebula.client.feature.failsafes.detector.FailsafeFlashOverlay;
import zip.nebula.client.feature.failsafes.detector.FailsafeSoundManager;
public final class FailsafeAlertsFeature implements FeatureBase {
   public static final FailsafeAlertsFeature INSTANCE = new FailsafeAlertsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory alertsCategory = ConfigManager.getOrCreateCategoryWithDefaults(FailsafesModule.INSTANCE.getConfigManager(), "Alerts", null, 2, null);
   public static final ToggleSetting altTabWhenAlertedSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Alt-Tab", null, null, null, 28, null);
   public static final ToggleSetting sendNotificationWhenAlertedSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Send system notification", null, null, null, 28, null);
   public static final BannerSetting entry = FeatureBase.decoratorSettingWithDefaults(
      INSTANCE,
      "This feature is not recommended for people with epilepsy or similar conditions!",
      null,
      BannerSetting.BannerLevel.WARNING,
      null,
      ((kotlin.jvm.functions.Function0) FailsafeAlertsFeature::shouldAlertsReadySecondary),
      null,
      42,
      null
   );
   public static final ToggleSetting flashWhenAlertedSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Flash the screen", "Flashes the game window with red and yellow tint when a failsafe is triggered.", null, null, 24, null
   );
   public static final SliderSetting flashWhenAlertedDurationSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 5, "Flash duration", null, 1, 10, 0, DurationUnit.SECONDS, ((kotlin.jvm.functions.Function0) FailsafeAlertsFeature::shouldAlertsReadyAlt), null, 292, null
   );
   public static final DropdownSetting soundAlertDelegate;
   public static final DropdownSetting builtInSoundDelegate;
   public static final TextSetting customSoundFileNameSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE,
      "alert.wav",
      "Custom sound file name",
      "The sound must be a WAV file! Make sure to put its extension in the field too! Directory: .minecraft/Nebula/Failsafes/sounds",
      0,
      ((kotlin.jvm.functions.Function0) FailsafeAlertsFeature::shouldAlertsReady),
      null,
      40,
      null
   );
   public static final SliderSetting soundVolumeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      50,
      "Sound volume",
      "Volume percentage for sound alert. Temporarily overrides Minecraft sounds if needed.",
      1,
      200,
      0,
      null,
      ((kotlin.jvm.functions.Function0) FailsafeAlertsFeature::shouldAlertsReadyAuxiliary),
      null,
      352,
      null
   );
   public static final ActionSetting testSoundSetting = FeatureBase.buttonSettingWithDefaults(
      INSTANCE,
      ((kotlin.jvm.functions.Function0) FailsafeAlertsFeature::resolveFailsafeAlerts),
      "Test sound",
      "Plays or stops the selected sound alert without triggering other failsafe alerts.",
      ((kotlin.jvm.functions.Function0) FailsafeAlertsFeature::resolveStop),
      ((kotlin.jvm.functions.Function0) FailsafeAlertsFeature::shouldAlertsReadyExtended),
      null,
      32,
      null
   );

   public final boolean getFlashWhenAlerted() {
      return (Boolean)flashWhenAlertedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final boolean getSendNotificationWhenAlerted() {
      return (Boolean)sendNotificationWhenAlertedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final void setSoundAlert(int idx) {
      soundAlertDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[5], Integer.valueOf(idx));
   }

   public final int getBuiltInSound() {
      return ((Number)builtInSoundDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
   }

   public final void updateFailsafeAlerts() {
      switch (this.getSoundAlert()) {
         case 1:
            FailsafeAudioChannel.INSTANCE.updateActive();
            break;
         case 2:
         case 3:
            FailsafeSoundManager.INSTANCE.updateActive();
      }
   }

   public final Number getSoundVolume() {
      return (Number)soundVolumeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }



   public static final boolean shouldAlertsReady() {
      return INSTANCE.getSoundAlert() != 3;
   }



   public final void updateFailsafeAlertsSecondary() {
      FailsafeAudioChannel.INSTANCE.updateActiveSecondary();
      FailsafeSoundManager.INSTANCE.updateActiveSecondary();
      FailsafeFlashOverlay.INSTANCE.stopFlash();
   }

   public final Number getFlashWhenAlertedDuration() {
      return (Number)flashWhenAlertedDurationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public final boolean getAltTabWhenAlerted() {
      return (Boolean)altTabWhenAlertedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   public static final String resolveStop() {
      return INSTANCE.shouldAlertsReadyExtra() ? "Stop" : "Play";
   }

   public static final boolean shouldAlertsReadySecondary() {
      return !INSTANCE.getFlashWhenAlerted();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return alertsCategory;
   }

   public static final Unit resolveFailsafeAlerts() {
      if (INSTANCE.shouldAlertsReadyExtra()) {
         INSTANCE.updateFailsafeAlertsAlt();
      } else {
         INSTANCE.updateFailsafeAlerts();
      }

      return Unit.INSTANCE;
   }











   private void updateFailsafeAlertsAlt() {
      FailsafeAudioChannel.INSTANCE.updateActiveSecondary();
      FailsafeSoundManager.INSTANCE.updateActiveSecondary();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(FailsafeAlertsFeature.class, "altTabWhenAlerted", "getAltTabWhenAlerted()Z", 0),
         new PropertyReference1Impl(FailsafeAlertsFeature.class, "sendNotificationWhenAlerted", "getSendNotificationWhenAlerted()Z", 0),
         new PropertyReference1Impl(FailsafeAlertsFeature.class, "flashWhenAlertedWarning", "getFlashWhenAlertedWarning()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(FailsafeAlertsFeature.class, "flashWhenAlerted", "getFlashWhenAlerted()Z", 0),
         new PropertyReference1Impl(FailsafeAlertsFeature.class, "flashWhenAlertedDuration", "getFlashWhenAlertedDuration()Ljava/lang/Number;", 0),
         new MutablePropertyReference1Impl(FailsafeAlertsFeature.class, "soundAlert", "getSoundAlert()I", 0),
         new PropertyReference1Impl(FailsafeAlertsFeature.class, "builtInSound", "getBuiltInSound()I", 0),
         new PropertyReference1Impl(FailsafeAlertsFeature.class, "customSoundFileName", "getCustomSoundFileName()Ljava/lang/String;", 0),
         new PropertyReference1Impl(FailsafeAlertsFeature.class, "soundVolume", "getSoundVolume()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(FailsafeAlertsFeature.class, "testSoundButton", "getTestSoundButton()Lkotlin/jvm/functions/Function0;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"None", "Minecraft", "Built-in", "Custom"};
      soundAlertDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Sound alert", null, strs, null, null, 52, null);
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"AAAAAAAAAA", "Metal pipe"};
      builtInSoundDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Sound", null, strs2, ((kotlin.jvm.functions.Function0) FailsafeAlertsFeature::shouldAlertsReadyFallback), null, 36, null);
   }

   public static final boolean shouldAlertsReadyAlt() {
      return !INSTANCE.getFlashWhenAlerted();
   }

   public static final boolean shouldAlertsReadyFallback() {
      return INSTANCE.getSoundAlert() != 2;
   }

   public final String getCustomSoundFileName() {
      return (String)customSoundFileNameSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private boolean shouldAlertsReadyExtra() {
      return FailsafeAudioChannel.INSTANCE.isActive() || FailsafeSoundManager.INSTANCE.isActive();
   }

   public final void setText(String str) {
      switch (this.getSoundAlert()) {
         case 0:
         default:
            break;
         case 1:
            FailsafeAudioChannel.INSTANCE.updateActive();
            break;
         case 2:
         case 3:
            FailsafeSoundManager.INSTANCE.updateActive();
      }

      if (this.getFlashWhenAlerted()) {
         FailsafeFlashOverlay.INSTANCE.startFlash();
      }

      if (this.getAltTabWhenAlerted()) {
         WindowFocusBridge.INSTANCE.bringWindowToFront();
      }

      if (this.getSendNotificationWhenAlerted()) {
         DesktopNotificationService.INSTANCE.processText("Failsafe - " + MinecraftAccessor.getInstance().getUser().getName(), str);
      }
   }

   public final int getSoundAlert() {
      return ((Number)soundAlertDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5])).intValue();
   }

   public static final boolean shouldAlertsReadyAuxiliary() {
      return INSTANCE.getSoundAlert() == 0;
   }

   public static final boolean shouldAlertsReadyExtended() {
      return INSTANCE.getSoundAlert() == 0;
   }

}
