package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoor;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoorType;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCategory;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
public final class WitherDoorEspFeature implements FeatureBase {
   public static final WitherDoorEspFeature INSTANCE = new WitherDoorEspFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory witherDoorEspCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Wither Door ESP", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Wither Door ESP", null, null, null, 28, null);
   public static final DropdownSetting renderTypeDelegate;



   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }



   private boolean canHandleEntry(DungeonDoor dungeonDoor) {
      Pair[] pairs = new Pair[]{TuplesKt.to(1, 0), TuplesKt.to(0, 1), TuplesKt.to(-1, 0), TuplesKt.to(0, -1)};
      List list = CollectionsKt.listOf(pairs);
      int idx = (dungeonDoor.getGridX() - -185) / 16;
      int index = 0;
      index = (dungeonDoor.getGridZ() - -185) / 16;
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         int index2 = ((Number)pair.component1()).intValue();
         int index3 = ((Number)pair.component2()).intValue();
         DungeonGridCell orNull = (DungeonGridCell)ArraysKt.getOrNull(
            DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray(), 11 * (index + index3) + idx + index2
         );
         if (orNull != null) {
            DungeonGridCell dungeonGridCell = orNull;
            list2.add(dungeonGridCell);
         }
      }

      Iterable iterable2 = (List)list2;
      Iterator it = iterable2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item3 = it.next();
         DungeonGridCell dungeonGridCell2 = (DungeonGridCell)item3;
         if (dungeonGridCell2 instanceof DungeonRoom && ((DungeonRoom)dungeonGridCell2).getData().getType() == DungeonRoomCategory.FAIRY) {
            obj = item3;
            break;
         }
      }

      obj = (DungeonGridCell)obj;
      if ((DungeonGridCell)obj == null) {
         return false;
      } else {
         DungeonGridCell dungeonGridCell3 = (DungeonGridCell)obj;
         int index4 = (dungeonGridCell3.getGridX() - -185) / 16;
         index = (dungeonGridCell3.getGridZ() - -185) / 16;
         iterable = list;
         list2 = new ArrayList();

         for (Object item2 : iterable) {
            Pair pair2 = (Pair)item2;
            int index5 = ((Number)pair2.component1()).intValue();
            int index6 = ((Number)pair2.component2()).intValue();
            obj = (DungeonGridCell)ArraysKt.getOrNull(DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray(), 11 * (index + index6) + index4 + index5);
            if (obj != null) {
               DungeonGridCell dungeonGridCell4 = (DungeonGridCell)obj;
               list2.add(dungeonGridCell4);
            }
         }

         Iterable iterable3 = (List)list2;
         it = iterable3.iterator();

         obj = null;
         while (it.hasNext()) {

            Object item4 = it.next();
            DungeonGridCell dungeonGridCell5 = (DungeonGridCell)item4;
            if (dungeonGridCell5 instanceof DungeonDoor && !Objects.equals(dungeonGridCell5, dungeonDoor) && ((DungeonDoor)dungeonGridCell5).getCheckmark() != DungeonRoomCheckmark.UNDISCOVERED) {
               obj = item4;
               break;
            }
         }

         return (DungeonGridCell)obj != null;
      }
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (DungeonBossPhaseTracker.INSTANCE.isActive() && this.getEnabled()) {
         Iterable entriesList = DungeonScannerFeature.INSTANCE.getEntriesList();

         for (Object item : entriesList) {
            DungeonDoor dungeonDoor = (DungeonDoor)item;
            if (INSTANCE.getRenderType() != 0 || dungeonDoor.getCheckmark() != DungeonRoomCheckmark.UNDISCOVERED || INSTANCE.canHandleEntry(dungeonDoor)) {
               Color color = DungeonScannerFeature.CannotRenameState.INSTANCE.getExtraCount() != 0 && dungeonDoor.getCheckmark() != DungeonRoomCheckmark.UNDISCOVERED
                  ? new Color(0, 255, 30)
                  : (
                     INSTANCE.getRenderType() != 1
                           || dungeonDoor.getCheckmark() == DungeonRoomCheckmark.UNDISCOVERED
                              && (DungeonScannerFeature.CannotRenameState.INSTANCE.getExtraCount() == 0 || !INSTANCE.canHandleEntrySecondary(dungeonDoor))
                        ? new Color(255, 30, 0)
                        : new Color(255, 255, 30)
                  );
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  new AABB(
                     (double)dungeonDoor.getGridX() - 1.0,
                     69.0,
                     (double)dungeonDoor.getGridZ() - 1.0,
                     (double)dungeonDoor.getGridX() + 2.0,
                     73.0,
                     (double)dungeonDoor.getGridZ() + 2.0
                  ),
                  ColorUtil.withAlpha(color, 85),
                  color,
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

   private int getRenderType() {
      return ((Number)renderTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }


   @Override
   public SettingCategory getSettingCategory() {
      return witherDoorEspCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(WitherDoorEspFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(WitherDoorEspFeature.class, "renderType", "getRenderType()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Next", "All"};
      renderTypeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Render Type", null, strs, ((kotlin.jvm.functions.Function0) WitherDoorEspFeature::shouldEspReady), null, 36, null);
   }

   private boolean canHandleEntrySecondary(DungeonDoor dungeonDoor) {
      Pair[] pairs = new Pair[]{TuplesKt.to(1, 0), TuplesKt.to(0, 1), TuplesKt.to(-1, 0), TuplesKt.to(0, -1)};
      List list = CollectionsKt.listOf(pairs);
      int idx = (dungeonDoor.getGridX() - -185) / 16;
      int index = 0;
      index = (dungeonDoor.getGridZ() - -185) / 16;
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         int index2 = ((Number)pair.component1()).intValue();
         int index3 = ((Number)pair.component2()).intValue();
         DungeonGridCell orNull = (DungeonGridCell)ArraysKt.getOrNull(
            DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray(), 11 * (index + index3) + idx + index2
         );
         if (orNull != null) {
            DungeonGridCell dungeonGridCell = orNull;
            list2.add(dungeonGridCell);
         }
      }

      iterable = (List)list2;
      list2 = new ArrayList();

      for (Object item2 : iterable) {
         if (item2 instanceof DungeonRoom) {
            list2.add(item2);
         }
      }

      iterable = (List)list2;
      list2 = new ArrayList();

      for (Object item3 : iterable) {
         DungeonRoom dungeonRoom = (DungeonRoom)item3;
         DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
         if (unknown != null) {
            DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
            list2.add(dungeonRoomNameUtil);
         }
      }

      List list3 = (List)list2;
      if (list3.isEmpty()) {
         return false;
      } else {
         iterable = list3;

         for (Object item4 : iterable) {
            DungeonRoomNameUtil dungeonRoomNameUtil2 = (DungeonRoomNameUtil)item4;
            Iterable items = dungeonRoomNameUtil2.getItems();

            for (Object item5 : items) {
               Pair pair2 = (Pair)item5;
               Pair pair3 = (Pair)pair2.component2();
               int index4 = ((Number)pair3.getFirst()).intValue();
               index = ((Number)pair3.getSecond()).intValue();
               Iterable iterable2 = list;
               Collection list4 = new ArrayList();

               for (Object item6 : iterable2) {
                  Pair pair4 = (Pair)item6;
                  int index5 = ((Number)pair4.component1()).intValue();
                  int index6 = ((Number)pair4.component2()).intValue();
                  DungeonGridCell orNull2 = (DungeonGridCell)ArraysKt.getOrNull(
                     DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray(), 11 * (index + index6) + index4 + index5
                  );
                  if (orNull2 != null) {
                     DungeonGridCell dungeonGridCell2 = orNull2;
                     list4.add(dungeonGridCell2);
                  }
               }

               Iterable iterable3 = (List)list4;
               Iterator it = iterable3.iterator();

               Object obj;
               obj = null;
               while (it.hasNext()) {

                  Object item7 = it.next();
                  DungeonGridCell dungeonGridCell3 = (DungeonGridCell)item7;
                  if (dungeonGridCell3 instanceof DungeonDoor
                     && !Objects.equals(dungeonGridCell3, dungeonDoor)
                     && ((DungeonDoor)dungeonGridCell3).getType() == DungeonDoorType.WITHER
                     && ((DungeonDoor)dungeonGridCell3).getCheckmark() != DungeonRoomCheckmark.UNDISCOVERED) {
                     obj = item7;
                     break;
                  }
               }

               DungeonGridCell dungeonGridCell4 = (DungeonGridCell)obj;
               if (dungeonGridCell4 != null) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static final boolean shouldEspReady() {
      return !INSTANCE.getEnabled();
   }

}
