package zip.nebula.client.feature.rift.navigation;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Comparator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;

public final class TurbulatorParkourFeature implements FeatureBase {
   public static final TurbulatorParkourFeature INSTANCE = new TurbulatorParkourFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory turbulatorParkourCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Turbulator Parkour", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Turbulator Parkour Helper", "Renders platform positions for the Turbulator parkour", null, null, 24, null
   );
   public static final ToggleSetting autoParkourSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Parkour", "Press Sneak on any route platform to start or stop automatic parkour.", null, null, 24, null
   );
   public static final List ITEMS;
   public static final RiftParkourNavigator riftParkourNavigator;

   private boolean getAutoParkour() {
      return (Boolean)autoParkourSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getAutoParkour()
         && this.matchesTurbulatorParkour()
         && MinecraftAccessor.getPlayer() != null
         && MinecraftAccessor.getLevel() != null
         && MinecraftAccessor.getInstance().gui.screen() == null) {
         riftParkourNavigator.updateParkourNavigator();
      } else {
         riftParkourNavigator.updateParkourNavigatorSafe();
      }
   }




   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      riftParkourNavigator.updateParkourNavigatorSafe();
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private boolean matchesTurbulatorParkour() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT && StringsKt.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Mirrorverse", true);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return turbulatorParkourCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(TurbulatorParkourFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(TurbulatorParkourFeature.class, "autoParkour", "getAutoParkour()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      BlockPos[] posArr = new BlockPos[]{
         new BlockPos(-304, 2, -107),
         new BlockPos(-306, 4, -103),
         new BlockPos(-308, 6, -105),
         new BlockPos(-304, 8, -109),
         new BlockPos(-300, 10, -111),
         new BlockPos(-304, 12, -107),
         new BlockPos(-308, 14, -103),
         new BlockPos(-306, 16, -107),
         new BlockPos(-302, 18, -111),
         new BlockPos(-300, 20, -107),
         new BlockPos(-304, 22, -111),
         new BlockPos(-306, 24, -109),
         new BlockPos(-302, 26, -111),
         new BlockPos(-300, 28, -107),
         new BlockPos(-304, 30, -103),
         new BlockPos(-306, 32, -105),
         new BlockPos(-302, 34, -107),
         new BlockPos(-300, 36, -109),
         new BlockPos(-302, 38, -105),
         new BlockPos(-304, 40, -107),
         new BlockPos(-306, 42, -111),
         new BlockPos(-302, 44, -107),
         new BlockPos(-300, 46, -103),
         new BlockPos(-304, 48, -107),
         new BlockPos(-308, 50, -105),
         new BlockPos(-304, 52, -109),
         new BlockPos(-306, 54, -111)
      };
      Iterable iterable = CollectionsKt.listOf(posArr);
      ITEMS = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BlockPos _c1_pos = (BlockPos)_cmpA1;
         Comparable _c1_y = _c1_pos.getY();
         _c1_pos = (BlockPos)_cmpB1;
         Comparable _c1_comparable = _c1_y;
         return ComparisonsKt.compareValues(_c1_comparable, _c1_pos.getY());
      }));
      riftParkourNavigator = new RiftParkourNavigator(CollectionsKt.toSet(ITEMS), (BlockPos)CollectionsKt.last(ITEMS));
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled() && this.matchesTurbulatorParkour()) {
         Color color = new Color(255, 165, 0, 60);
         Color color2 = new Color(255, 165, 0);

         for (BlockPos pos : ((Iterable<BlockPos>)(ITEMS))) {
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), color, color2, 0.0, false, false, 56, null);
         }
      }
   }


}
