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
import kotlin.text.Regex;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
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
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.duck.DragonRenderStateAccess;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;

public final class HideDamageTextFeature implements FeatureBase {
   public static final HideDamageTextFeature INSTANCE = new HideDamageTextFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory hideDamageTextCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Hide Damage Text", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Hide Damage Text", "Hides the damage numbers that pop up when mobs are hit.", null, null, 24, null
   );
   public static final Regex MATCH_PATTERN = new Regex("[\u2727\u272f]?\\d+[\u2694+\u2727\u2764\u265e\u2604\u2737\ufb17\u272f]*");





   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return hideDamageTextCategory;
   }











   @Subscribe
   private void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
      if (this.getEnabled()) {
         Entity entity = entityRenderStateEvent.getEntity();
         if (entity instanceof ArmorStand) {
            ArmorStand armorStand = (entity instanceof ArmorStand ? (ArmorStand)entity : null);
            Component customName = armorStand.getCustomName();
            if (customName != null) {
               String text = customName.getString();
               if (text != null) {
                  String str = text;
                  if (MATCH_PATTERN.matches(NebulaRuntime.parseTextSecondary(str).replace(",", ""))) {
                     ((DragonRenderStateAccess)entityRenderStateEvent.getRenderState()).setNebulaDungeonHidden(true);
                  }

                  return;
               }
            }
         }
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(HideDamageTextFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

}
