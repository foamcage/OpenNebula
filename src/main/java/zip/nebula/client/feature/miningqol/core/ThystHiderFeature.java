package zip.nebula.client.feature.miningqol.core;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.EntityTypes;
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
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
public final class ThystHiderFeature implements FeatureBase {
   public static final ThystHiderFeature INSTANCE = new ThystHiderFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory thystHiderCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiningQolModule.INSTANCE.getConfigManager(), "Thyst Hider", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Thyst Hider", null, null, null, 28, null);
   public static final KeySetView keySetView = ConcurrentHashMap.newKeySet();

   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      if (this.getEnabled()) {
         Packet packet = receive.getPacket();
         if (packet instanceof ClientboundAddEntityPacket) {
            ClientboundAddEntityPacket clientboundAddEntityPacket = (packet instanceof ClientboundAddEntityPacket ? (ClientboundAddEntityPacket)packet : null);
            if (keySetView.remove(clientboundAddEntityPacket.getId()) && Objects.equals(clientboundAddEntityPacket.getType(), EntityTypes.ARMOR_STAND)) {
               receive.cancel();
            } else if (Objects.equals(clientboundAddEntityPacket.getType(), EntityTypes.ENDERMITE)) {
               keySetView.add(clientboundAddEntityPacket.getId() + 1);
               receive.cancel();
            }
         }
      }
   }


   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }




   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      keySetView.clear();
   }


   @Override
   public SettingCategory getSettingCategory() {
      return thystHiderCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(ThystHiderFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

}
