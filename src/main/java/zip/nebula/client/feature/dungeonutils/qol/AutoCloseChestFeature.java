package zip.nebula.client.feature.dungeonutils.qol;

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
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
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
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;

import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
public final class AutoCloseChestFeature implements FeatureBase {
   public static final AutoCloseChestFeature INSTANCE = new AutoCloseChestFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory autoCloseChestCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Auto Close Chest", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Auto Close Chest", null, null, null, 28, null);


   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      if (this.getEnabled() && pre.getPacket() instanceof ClientboundOpenScreenPacket && DungeonBossPhaseTracker.INSTANCE.isActive()) {
         String str = NebulaRuntime.parseTextSecondary(((ClientboundOpenScreenPacket)pre.getPacket()).getTitle().getString());
         String[] strs = new String[]{"Chest", "Large Chest"};
         if (NebulaRuntime.isPayloadAlt(str, strs)) {
            pre.cancel();
            pre.getConnection().send(new ServerboundContainerClosePacket(((ClientboundOpenScreenPacket)pre.getPacket()).getContainerId()));
         }
      }
   }





   @Override
   public SettingCategory getSettingCategory() {
      return autoCloseChestCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(AutoCloseChestFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

}
