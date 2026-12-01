package zip.nebula.client.feature.debug;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Comparator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.reflect.KClass;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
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
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dev.DebugModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class PlaytimeFarmerFeature extends SkyblockMacroBase implements FeatureBase {
   public static final PlaytimeFarmerFeature INSTANCE = new PlaytimeFarmerFeature();
   public static final Role role = Role.NoPermDev;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final MacroTravelSettings macroTravel = new MacroTravelSettings(INSTANCE);
   public static final KeybindSetting context = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), INSTANCE.getMacroName() + " Keybind", null, ((kotlin.jvm.functions.Function1) boolVal -> PlaytimeFarmerFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final WarpRoute hub = new WarpRoute(
      INSTANCE.getMacroName() + " Return Back", "hub", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList()
   );
   public static final AreaRequirement contextPrimary = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.HUB);
   public static final List items;

   @Override
   public void resetTransientState() {
      this.clearRuntimeState();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return contextPrimary;
   }



   @Override
   public void onDisable() {
      this.resetTransientState();
   }



   @Override
   public KeybindSetting getToggleKeybind() {
      return context;
   }

   public WarpRoute getHub() {
      return hub;
   }

   @Override
   public boolean onEnable() {
      return true;
   }

   @Override
   public NamedSettingOption getTargetLocation() {
      return this.getHub();
   }


   @Override
   public void onSchedulerBreakStart() {
      this.resetTransientState();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }





   @Override
   public Role getRequiredRole() {
      return role;
   }






   public static final Unit onEnabled(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   public PlaytimeFarmerFeature() {
      super("Playtime Farmer", DebugModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      BlockPos[] posArr = new BlockPos[]{
         new BlockPos(18, 70, -13),
         new BlockPos(13, 70, -46),
         new BlockPos(-23, 70, -30),
         new BlockPos(-134, 72, -33),
         new BlockPos(-236, 92, 99),
         new BlockPos(-133, 69, 76),
         new BlockPos(-76, 83, 100),
         new BlockPos(-8, 83, 142),
         new BlockPos(100, 65, 134),
         new BlockPos(140, 67, 23),
         new BlockPos(120, 68, -56),
         new BlockPos(56, 71, -114),
         new BlockPos(-30, 68, -198),
         new BlockPos(-97, 74, -166),
         new BlockPos(-143, 55, -101),
         new BlockPos(-80, 71, -110)
      };
      items = CollectionsKt.listOf(posArr);
   }

   @Override
   public MacroTravelSettings getTravelConfig() {
      return macroTravel;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
         if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive() || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.HUB) {
            MacroBase.returnBackAndContinueWithDefaults(this, null, null, null, 7, null);
         } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            Iterable iterable = items;
            BlockPos pos = (BlockPos)CollectionsKt.random(
               CollectionsKt.take(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BlockPos cmpPos = (BlockPos)_cmpB1;
         Comparable cmpComparable = WorldUtils.distanceFromCorner(cmpPos, MinecraftAccessor.getPlayer().position());
         cmpPos = (BlockPos)_cmpA1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.distanceFromCorner(cmpPos, MinecraftAccessor.getPlayer().position()));
      })), items.size() / 2 + 1), Random.Default
            );
            PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), this.getTravelConfig(), null, null, 12, null);
         }
      }
   }


}
