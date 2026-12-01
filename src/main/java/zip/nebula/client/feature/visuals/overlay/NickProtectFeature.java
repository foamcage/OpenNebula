package zip.nebula.client.feature.visuals.overlay;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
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
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.feature.visuals.NickProtectFormatter;
public final class NickProtectFeature implements FeatureBase {
   public static final NickProtectFeature INSTANCE = new NickProtectFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory nickProtectCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Nick Protect", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Nick Protect", "Spoofs your rendered username client-side", null, ((kotlin.jvm.functions.Function1) (_a0) -> { NickProtectFeature.processNickProtectFeature((NickProtectFeature)(INSTANCE), ((Boolean) _a0).booleanValue()); return kotlin.Unit.INSTANCE; }), 8, null
   );
   public static final TextSetting nicknameSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE, "Nebula User", "Nickname", null, 16, ((kotlin.jvm.functions.Function0) NickProtectFeature::isInactive), ((kotlin.jvm.functions.Function1) (_a0) -> { NickProtectFeature.processNickProtectFeatureAlt((NickProtectFeature)(INSTANCE), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; }), 4, null
   );


   public static void processNickProtectFeature(NickProtectFeature nickProtectFeature, String str, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = nickProtectFeature.getNickname();
      }

      nickProtectFeature.applyLabelPrimary(str);
   }




   private void applyLabel(String str) {
      if (this.getEnabled()) {
         this.updateState();
         this.applyLabelPrimary(str);
      }
   }

   private void updateState() {
      NickProtectFormatter.INSTANCE.applyLabel(MinecraftAccessor.getInstance().getUser().getName());
   }

   public static final void processNickProtectFeature(NickProtectFeature nickProtectFeature, boolean flag) {
      nickProtectFeature.applyEnabled(flag);
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (this.getEnabled()) {
         processNickProtectFeature(this, null, 1, null);
      }
   }

   public static final void processNickProtectFeatureAlt(NickProtectFeature nickProtectFeature, String str) {
      nickProtectFeature.applyLabel(str);
   }

   private void applyLabelPrimary(String str) {
      String text = StringsKt.trim(str).toString();
      if (!StringsKt.isBlank(text)) {
         NickProtectFormatter.INSTANCE.applyLabel(MinecraftAccessor.getInstance().getUser().getName(), text);
      }
   }

   private void applyEnabled(boolean flag) {
      if (flag) {
         processNickProtectFeature(this, null, 1, null);
      } else {
         this.updateState();
      }
   }


   private String getNickname() {
      return (String)nicknameSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return nickProtectCategory;
   }











   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(NickProtectFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(NickProtectFeature.class, "nickname", "getNickname()Ljava/lang/String;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }



}
