package zip.nebula.client.feature.miningqol;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.ObstacleRenderingFeature;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class RouteObstacleMinerFeature extends MacroBase implements FeatureBase {
   public static final RouteObstacleMinerFeature INSTANCE = new RouteObstacleMinerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final Role role = Role.Alpha;
   public static final SettingCategory routeObstacleMinerCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiningQolModule.INSTANCE.getConfigManager(), "Route Obstacle Miner", null, 2, null);
   public static final KeybindSetting routeObstacleMinerSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputConstants.UNKNOWN, "Route Obstacle Miner", null, ((kotlin.jvm.functions.Function1) boolVal -> RouteObstacleMinerFeature.handleObstacleMiner(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final BannerSetting component = FeatureBase.decoratorSettingWithDefaults(
      INSTANCE,
      "How to use",
      "Load your MiningRoute and render it (via the UI or e.g. /nebula routes render <name>), verify that route obstacles are highlighted (enable in routes module), and then toggle the miner on/off with the keybind.",
      null,
      null,
      null,
      null,
      60,
      null
   );
   public static final ToggleSetting onlyCurrentSegmentSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Only Current Segment", null, null, null, 28, null);
   public static final SliderSetting reachSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 4.5, "Reach", null, 2.0, 6.0, 1, null, null, null, 452, null);
   public static final ToggleSetting packetMiningSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Packet Mining", null, null, null, 28, null);
   public static final boolean ACTIVE = false;
   public static final boolean CURRENT_ACTIVE = false;

   private Number getReach() {
      return (Number)reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   @Override
   public boolean shouldAllowMovementKeys() {
      return CURRENT_ACTIVE;
   }


   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS && RouteRenderingFeature.INSTANCE.getRouteData() instanceof MiningRoute) {
         List list = this.getOnlyCurrentSegment() ? ObstacleRenderingFeature.INSTANCE.getPrimaryItems() : ObstacleRenderingFeature.INSTANCE.getItems();
         if (list.isEmpty()) {
            BlockMiningController.INSTANCE.stopIfRunning();
         } else {
            BlockPos pos = this.resolveBlockPos(list);
            if (pos != null) {
               BlockPos pos2 = pos;
               BlockMiningController.INSTANCE
                  .applyBlockPos(
                     pos2,
                     new BlockMiningController.MiningSettings(this.getReach().doubleValue(), this.getPacketMining())
                  );
            }
         }
      } else {
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
      }
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf8a860} ({@code Java_zip_nebula_client_IIIllIllIlllllllIIIIIIIllIIIIllIlIlIllllIIIIIlIIllIlllIIIIlllIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIllIllIlllllllIIIIIIIllIIIIllIlIlIllllIIIIIlIIllIlllIIIIlllIll}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   private boolean getPacketMining() {
      return (Boolean)packetMiningSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   @Override
   public boolean shouldReturnBack() {
      return ACTIVE;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return routeObstacleMinerSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf8a860} ({@code Java_zip_nebula_client_IIIllIllIlllllllIIIIIIIllIIIIllIlIlIllllIIIIIlIIllIlllIIIIlllIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIllIllIlllllllIIIIIIIllIIIIllIlIlIllllIIIIIlIIllIlllIIIIlllIll}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();


   public static final Unit handleObstacleMiner(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return routeObstacleMinerCategory;
   }





   @Override
   public Role getRequiredRole() {
      return role;
   }






   public RouteObstacleMinerFeature() {
      super("Route Obstacle Miner", MiningQolModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(RouteObstacleMinerFeature.class, "info", "getInfo()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(RouteObstacleMinerFeature.class, "onlyCurrentSegment", "getOnlyCurrentSegment()Z", 0),
         new PropertyReference1Impl(RouteObstacleMinerFeature.class, "reach", "getReach()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(RouteObstacleMinerFeature.class, "packetMining", "getPacketMining()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf8a860}
    * JNI Export: {@code Java_zip_nebula_client_IIIllIllIlllllllIIIIIIIllIIIIllIlIlIllllIIIIIlIIllIlllIIIIlllIll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIIllIllIlllllllIIIIIIIllIIIIllIlIlIllllIIIIIlIIllIlllIIIIlllIll}
    */
   private static native void $obliqa();

   private boolean getOnlyCurrentSegment() {
      return (Boolean)onlyCurrentSegmentSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private BlockPos resolveBlockPos(List list) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         if (!WorldUtils.getBlockStateOrCached(pos).isAir()) {
            list2.add(item);
         }
      }

      iterable = (List)list2;
      iterable = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BlockPos cmpPos = (BlockPos)_cmpA1;
         Comparable cmpComparable = WorldUtils.centerOf(cmpPos).distanceToSqr((eyePosition));
         cmpPos = (BlockPos)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.centerOf(cmpPos).distanceToSqr((eyePosition)));
      }));
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item2 = it.next();
            BlockPos pos2 = (BlockPos)item2;
            if (Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION,
                  pos2,
                  INSTANCE.getReach().doubleValue(),
                  null,
                  false,
                  false,
                  false,
                  false,
                  false,
                  false,
                  false,
                  null,
                  2044,
                  null
               )
               == null) {
               continue;
            }

            obj = item2;
            break;
         }

      return (BlockPos)obj;
   }


   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
   }

}
