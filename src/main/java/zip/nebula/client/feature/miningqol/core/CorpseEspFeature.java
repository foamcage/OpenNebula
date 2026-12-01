package zip.nebula.client.feature.miningqol.core;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class CorpseEspFeature implements FeatureBase {
   public static final CorpseEspFeature INSTANCE = new CorpseEspFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory corpseEspCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiningQolModule.INSTANCE.getConfigManager(), "Corpse ESP", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Corpse ESP", null, null, null, 28, null);
   public static final ToggleSetting showTracersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Show Tracers", null, ((kotlin.jvm.functions.Function0) CorpseEspFeature::shouldCorpseEsp), null, 20, null
   );
   public static final ToggleSetting sendCoordsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Send Coordinates in Party Chat", null, null, null, 28, null
   );
   public static final Map ENTRIES_BY_KEY;
   public static final HashSet visitedSet = new HashSet();
   public static final LinkedList linkedList = new LinkedList();
   public static int counter;

   public static final boolean shouldCorpseEsp() {
      return !INSTANCE.getEnabled();
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   private boolean getSendCoords() {
      return (Boolean)sendCoordsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }




   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled() && this.getSendCoords() && MineshaftCorpseDetector.INSTANCE.isReady()) {
         int idx = counter;
         counter = idx + -1;
         if (idx <= 0) {
            String str = (String)linkedList.pollFirst();
            if (str != null) {
               String text = str;
               NebulaChatLogger.valueWithDefaults(text, false, 2, null);
               counter = 5;
            }
         }
      }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return corpseEspCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CorpseEspFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(CorpseEspFeature.class, "showTracers", "getShowTracers()Z", 0),
         new PropertyReference1Impl(CorpseEspFeature.class, "sendCoords", "getSendCoords()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Pair[] pairs = new Pair[]{
         TuplesKt.to(FrozenCorpseTier.LAPIS, new Color(30, 200, 255)),
         TuplesKt.to(FrozenCorpseTier.UMBER, new Color(255, 120, 30)),
         TuplesKt.to(FrozenCorpseTier.TUNGSTEN, new Color(120, 120, 120)),
         TuplesKt.to(FrozenCorpseTier.VANGUARD, new Color(30, 30, 255))
      };
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      visitedSet.clear();
      linkedList.clear();
   }

   @Subscribe
   private void onStartAlt(ClientTickEvent.Start start) {
      if (this.getEnabled() && this.getSendCoords() && MineshaftCorpseDetector.INSTANCE.isReady()) {
         Iterable items = MineshaftCorpseDetector.INSTANCE.getItems();
         Collection list = new ArrayList();

         for (Object item : items) {
            CorpseEntry corpseEntry = (CorpseEntry)item;
            if (visitedSet.add(corpseEntry)) {
               list.add(item);
            }
         }

         items = (List)list;

         for (Object item2 : items) {
            CorpseEntry corpseEntry2 = (CorpseEntry)item2;
            BlockPos pos = BlockPos.containing(corpseEntry2.getPosition());
            LinkedList linkedList2 = linkedList;
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();
            String label = corpseEntry2.getCorpseType().getLabel();
            int idx = z;
            int index = y;
            int index2 = x;
            linkedList2.add("/pc x: " + index2 + ", y: " + index + ", z: " + idx + " | (" + label + " Corpse)");
         }
      }
   }

   private boolean getShowTracers() {
      return (Boolean)showTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled() && MineshaftCorpseDetector.INSTANCE.isReady()) {
         Iterable items = MineshaftCorpseDetector.INSTANCE.getItems();

         for (Object item : items) {
            CorpseEntry corpseEntry = (CorpseEntry)item;
            ArmorStand armorStand = corpseEntry.getArmorStand();
            if (armorStand != null) {
               ArmorStand armorStand2 = armorStand;
               Color value = (Color)MapsKt.getValue(ENTRIES_BY_KEY, corpseEntry.getCorpseType());
               if (INSTANCE.getShowTracers()) {
                  WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, armorStand2.getBoundingBox().getCenter(), value, 0.0, false, 12, null);
               }

               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  armorStand2.getBoundingBox(),
                  ColorUtil.withAlpha(value, 80),
                  ColorUtil.withAlpha(value, 150),
                  0.0,
                  false,
                  false,
                  8,
                  null
               );
            }
         }
      }
   }

}
