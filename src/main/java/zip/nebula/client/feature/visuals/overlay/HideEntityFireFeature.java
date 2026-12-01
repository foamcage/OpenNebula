package zip.nebula.client.feature.visuals.overlay;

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
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;

public final class HideEntityFireFeature implements FeatureBase {
   public static final HideEntityFireFeature INSTANCE = new HideEntityFireFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory hideEntityFireCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Hide Entity Fire", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Hide Entity Fire", "Hides the flames drawn on burning mobs and players.", null, null, 24, null
   );





   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
      if (this.getEnabled()) {
         entityRenderStateEvent.getRenderState().displayFireAnimation = false;
      }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return hideEntityFireCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(HideEntityFireFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

}
