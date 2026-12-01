package zip.nebula.client.feature.failsafes;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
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
import zip.nebula.client.util.math.CooldownTimer;

import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
public final class UpcomingStaffCheckFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final UpcomingStaffCheckFailsafeFeature INSTANCE = new UpcomingStaffCheckFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String UPCOMING_STAFF_CHECK_LABEL = "Upcoming Staff Check";
   public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));

   @Override
   public String getFailsafeName() {
      return UPCOMING_STAFF_CHECK_LABEL;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return failsafeSetting;
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Override
   public void resetDetector() {
   }

   @Override
   public void triggerFailsafe(Object obj) {
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc0a70} ({@code Java_zip_nebula_client_lIllIIllIIIlIllllIllIIIlIIIIlIllllIlIllllIllIllIIllllllIllIllllI__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIllIIllIIIlIllllIllIIIlIIIIlIllllIlIllllIllIllIIllllllIllIllllI}
    * @jniSymbol {@code IIIIlllIllIIIIIIIllllIllIIIIllIIlIlIIlIllIIIllllIllIIlIlllllIIlI}
    */
   public final native boolean isStaffCheckTeleportPacket(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket);



















   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(UpcomingStaffCheckFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfc0a70}
    * JNI Export: {@code Java_zip_nebula_client_lIllIIllIIIlIllllIllIIIlIIIIlIllllIlIllllIllIllIIllllllIllIllllI__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIllIIllIIIlIllllIllIIIlIIIIlIllllIlIllllIllIllIIllllllIllIllllI}
    */
   private static native void $obliqa();
}
