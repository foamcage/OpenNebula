package zip.nebula.client.feature.dungeonutils.route;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.feature.dungeonutils.secret.EtherwarpDungeonNode;
public final class RoutesFeature implements FeatureBase {
   public static final RoutesFeature INSTANCE = new RoutesFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory routesCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Routes", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Routes", null, null, null, 28, null);
   public static final SliderSetting actionDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0, "Action Delay", null, 0, 60, 0, null, ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadyAlt), null, 356, null
   );
   public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadyExtra), null, 324, null
   );
   public static final ToggleSetting zpewSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Use ZPEW", "May become bannable in the future", ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadyAuxiliary), null, 16, null
   );
   public static final ToggleSetting zpewNoRotateSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "ZPEW No Rotate", "Keeps your camera rotation unchanged", ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadyPending), null, 16, null
   );
   public static final ToggleSetting legitDungeonBreakerSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Legit Dungeon Breaker",
      "Break Dungeon Breaker node blocks smoothly instead of nuking them",
      ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadyNext),
      null,
      16,
      null
   );
   public static final ToggleSetting requireStartNodeSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Require Start Node",
      "In a room with start nodes, other nodes wait until a start node has run there",
      ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadyPrevious),
      null,
      16,
      null
   );
   public static final KeybindSetting distractKeybindSetting;
   public static final ColorSetting nodesColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(85, 85, 85, 85), "Nodes Render Color", null, ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReady), null, 20, null
   );
   public static final ToggleSetting nodesColorPulseSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Nodes Color Opacity Pulse", null, ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadyFallback), null, 20, null
   );
   public static final ToggleSetting highlightStartNodesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Highlight Start Nodes", null, ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadyCached), null, 20, null
   );
   public static final ColorSetting startNodesColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 215, 0), "Start Nodes Color", null, ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadyExtended), null, 20, null
   );
   public static final ToggleSetting highlightEndNodesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Highlight End Nodes", null, ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadyDeferred), null, 20, null
   );
   public static final ColorSetting endNodesColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 85, 85), "End Nodes Color", null, ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadySecondary), null, 20, null
   );
   public static final LinkedHashMap entriesMap = new LinkedHashMap();

   private boolean getHighlightEndNodes() {
      return (Boolean)highlightEndNodesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   private Color getEndNodesColor() {
      return (Color)endNodesColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   private void updateEntry(Render3DEvent render3DEvent) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.UNKNOWN) {
         this.updateText(SkyBlockProfileTracker.INSTANCE.getEntry().getText(), render3DEvent);
      }
   }

   public static final boolean shouldRoutesReady() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldRoutesReadySecondary() {
      return !INSTANCE.getEnabled() || !INSTANCE.getHighlightEndNodes();
   }

   public final Number getActionDelay() {
      return (Number)actionDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private void updateText(String str, Render3DEvent render3DEvent) {
      ArrayList list = (ArrayList)DungeonRouteStorage.INSTANCE.getEntriesMap().get(str);
      if (list != null) {
         ArrayList list2 = list;
         INSTANCE.updateItems(list2, render3DEvent);
      }
   }

   private Color getNodesColor() {
      return (Color)nodesColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public static final boolean shouldRoutesReadyAlt() {
      return !INSTANCE.getEnabled();
   }


   public final void pruneEntriesMap(DungeonRoomNameUtil dungeonRoomNameUtil) {
      entriesMap.remove(dungeonRoomNameUtil.getUnknown());
      RoomTransform roomTransform = dungeonRoomNameUtil.getRoomTransform();
      if (roomTransform != null) {
         RoomTransform roomTransform2 = roomTransform;
         ArrayList list = (ArrayList)DungeonRouteStorage.INSTANCE.getSecondaryEntriesMap().get(dungeonRoomNameUtil.getUnknown());
         if (list != null) {
            ArrayList list2 = list;
            Map map = entriesMap;
            String unknown = dungeonRoomNameUtil.getUnknown();
            Iterable iterable = list2;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               DungeonNode dungeonNode = (DungeonNode)item;
               list3.add(DungeonNodeTransformer.resolveDungeonNode(dungeonNode, ((kotlin.jvm.functions.Function1) (_a0) -> ((RoomTransform)(roomTransform2)).localToWorldPos(((BlockPos) _a0))), ((kotlin.jvm.functions.Function1) (_a0) -> ((RoomTransform)(roomTransform2)).localToWorldRotation(((zip.nebula.client.util.rotation.core.Rotation) _a0)))));
            }

            List list4 = (List)list3;
            map.put(unknown, list4);
         }
      }
   }

   public static final boolean shouldRoutesReadyFallback() {
      return !INSTANCE.getEnabled();
   }

   private boolean getHighlightStartNodes() {
      return (Boolean)highlightStartNodesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      entriesMap.clear();
   }




   public final boolean getZpew() {
      return (Boolean)zpewSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final boolean shouldRoutesReadyExtra() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldRoutesReadyAuxiliary() {
      return !INSTANCE.getEnabled();
   }

   public final boolean getLegitDungeonBreaker() {
      return (Boolean)legitDungeonBreakerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled() && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
         if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
            this.updateEntry(render3DEvent);
         } else if (DungeonBossPhaseTracker.INSTANCE.getText() != null) {
            DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
            if (dungeonRoom == null) {
               this.updateText(String.valueOf(DungeonBossPhaseTracker.INSTANCE.getSecondaryUi().intValue()), render3DEvent);
            } else {
               DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
               if (unknown == null) {
                  return;
               }

               DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
               if (DungeonRouteEditorManager.INSTANCE.isActive()) {
                  this.pruneEntriesMap(dungeonRoomNameUtil);
               }

               List list = (List)entriesMap.get(dungeonRoomNameUtil.getUnknown());
               if (list != null) {
                  List list2 = list;
                  INSTANCE.updateItems(list2, render3DEvent);
               }
            }
         }
      }
   }


   public static final boolean shouldRoutesReadyExtended() {
      return !INSTANCE.getEnabled() || !INSTANCE.getHighlightStartNodes();
   }

   public final void clearState() {
      entriesMap.clear();
      Iterable printDungeon = DungeonScannerFeature.CannotRenameState.INSTANCE.getPrintDungeon();

      for (Object item : printDungeon) {
         DungeonRoomNameUtil dungeonRoomNameUtil = (DungeonRoomNameUtil)item;
         this.pruneEntriesMap(dungeonRoomNameUtil);
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return routesCategory;
   }











   public static final boolean shouldRoutesReadyDeferred() {
      return !INSTANCE.getEnabled();
   }

   public final RoutesFeature.RoutesContext resolveEntry(BlockPos pos) {
      RoutesFeature.RoutesContext routesContext;
      if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
         if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive() || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.UNKNOWN) {
            return null;
         }

         String text = SkyBlockProfileTracker.INSTANCE.getEntry().getText();
         Map entriesMap2 = DungeonRouteStorage.INSTANCE.getEntriesMap();
         Object obj = entriesMap2.get(text);
         Object item;
         if (obj == null) {
            ArrayList list = new ArrayList();
            entriesMap2.put(text, list);
            item = list;
         } else {
            item = obj;
         }

         ArrayList list2 = (ArrayList)item;
         routesContext = new RoutesFeature.RoutesContext(list2, list2, text, null);
      } else {
         DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos);
         if (dungeonRoom == null) {
            if (DungeonBossPhaseTracker.INSTANCE.getSecondaryUi() == null) {
               return null;
            }

            String str = String.valueOf(DungeonBossPhaseTracker.INSTANCE.getSecondaryUi().intValue());
            Map entriesMap3 = DungeonRouteStorage.INSTANCE.getEntriesMap();
            Object item2 = entriesMap3.get(str);
            Object item3;
            if (item2 == null) {
               ArrayList list3 = new ArrayList();
               entriesMap3.put(str, list3);
               item3 = list3;
            } else {
               item3 = item2;
            }

            ArrayList list4 = (ArrayList)item3;
            routesContext = new RoutesFeature.RoutesContext(list4, list4, str, null);
         } else {
            DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
            if (unknown == null) {
               return null;
            }

            DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
            RoomTransform roomTransform = dungeonRoomNameUtil.getRoomTransform();
            if (roomTransform == null) {
               return null;
            }

            RoomTransform roomTransform2 = roomTransform;
            Map secondaryEntriesMap = DungeonRouteStorage.INSTANCE.getSecondaryEntriesMap();
            String unknown2 = dungeonRoomNameUtil.getUnknown();
            Object item4 = secondaryEntriesMap.get(unknown2);
            Object item5;
            if (item4 == null) {
               ArrayList list5 = new ArrayList();
               secondaryEntriesMap.put(unknown2, list5);
               item5 = list5;
            } else {
               item5 = item4;
            }

            item5 = (ArrayList)item5;
            List list6 = (List)entriesMap.get(dungeonRoomNameUtil.getUnknown());
            if (list6 == null) {
               list6 = CollectionsKt.emptyList();
            }

            String unknown3 = dungeonRoomNameUtil.getUnknown();
            List list7 = list6;
            ArrayList list8 = (ArrayList)item5;
            routesContext = new RoutesFeature.RoutesContext(list8, list7, unknown3, roomTransform2);
         }
      }

      return routesContext;
   }

   public static final boolean shouldRoutesReadyPending() {
      return !INSTANCE.getEnabled() || !INSTANCE.getZpew();
   }

   public static final boolean shouldRoutesReadyCached() {
      return !INSTANCE.getEnabled();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(RoutesFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(RoutesFeature.class, "actionDelay", "getActionDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(RoutesFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(RoutesFeature.class, "zpew", "getZpew()Z", 0),
         new PropertyReference1Impl(RoutesFeature.class, "zpewNoRotate", "getZpewNoRotate()Z", 0),
         new PropertyReference1Impl(RoutesFeature.class, "legitDungeonBreaker", "getLegitDungeonBreaker()Z", 0),
         new PropertyReference1Impl(RoutesFeature.class, "requireStartNode", "getRequireStartNode()Z", 0),
         new PropertyReference1Impl(
            RoutesFeature.class,
            "distractKeybind",
            "getDistractKeybind()Lzip/nebula/client/config/setting/Keybind;",
            0
         ),
         new PropertyReference1Impl(RoutesFeature.class, "nodesColor", "getNodesColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(RoutesFeature.class, "nodesColorPulse", "getNodesColorPulse()Z", 0),
         new PropertyReference1Impl(RoutesFeature.class, "highlightStartNodes", "getHighlightStartNodes()Z", 0),
         new PropertyReference1Impl(RoutesFeature.class, "startNodesColor", "getStartNodesColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(RoutesFeature.class, "highlightEndNodes", "getHighlightEndNodes()Z", 0),
         new PropertyReference1Impl(RoutesFeature.class, "endNodesColor", "getEndNodesColor()Ljava/awt/Color;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Key keyFromCode = InputController.INSTANCE.getKeyFromCode(-1);
      distractKeybindSetting = FeatureBase.keybindSettingWithDefaults(
         INSTANCE, keyFromCode, "Distract Keybind", null, ((kotlin.jvm.functions.Function1) boolVal -> RoutesFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), ((kotlin.jvm.functions.Function0) RoutesFeature::shouldRoutesReadyLatest), null, 36, null
      );
   }

   private boolean getNodesColorPulse() {
      return (Boolean)nodesColorPulseSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         if (DungeonRouteExecutor.INSTANCE.isActive()) {
            DungeonRouteExecutor.INSTANCE.setActive(false);
         } else {
            DungeonRouteExecutor.INSTANCE.updateActive();
         }
      }

      return Unit.INSTANCE;
   }

   public final LinkedHashMap getEntriesMap() {
      return entriesMap;
   }

   public static final boolean shouldRoutesReadyLatest() {
      return !INSTANCE.getEnabled();
   }

   public final boolean getZpewNoRotate() {
      return (Boolean)zpewNoRotateSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public final Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private void updateItems(Collection collection, Render3DEvent render3DEvent) {
      Iterable iterable = collection;
      Map map = new LinkedHashMap();

      for (Object item : iterable) {
         DungeonNode dungeonNode = (DungeonNode)item;
         BlockPos pos = dungeonNode.getPos();
         Object obj = map.get(pos);
         Object item3;
         if (obj == null) {
            List list = new ArrayList();
            map.put(pos, list);
            item3 = list;
         } else {
            item3 = obj;
         }

         List list2 = (List)item3;
         list2.add(item);
      }


      for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
         BlockPos pos2;
         List list3;
         Color color;
         label109: {
            pos2 = (BlockPos)entry.getKey();
            list3 = (List)entry.getValue();
            if (INSTANCE.getHighlightEndNodes()) {
               Iterable iterable2 = list3;
               boolean matched;
               if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                  matched = false;
               } else {
                  Iterator it = iterable2.iterator();

                  matched = false;
                  while (it.hasNext()) {

                     Object item4 = it.next();
                     DungeonNode dungeonNode2 = (DungeonNode)item4;
                     if (dungeonNode2.isEnd()) {
                        matched = true;
                        break;
                     }
                  }
               }

               if (matched) {
                  color = INSTANCE.getEndNodesColor();
                  break label109;
               }
            }

            if (INSTANCE.getHighlightStartNodes()) {
               Iterable iterable3 = list3;
               boolean matched2;
               if (iterable3 instanceof Collection && ((Collection)iterable3).isEmpty()) {
                  matched2 = false;
               } else {
                  Iterator it2 = iterable3.iterator();

                  matched2 = false;
                  while (it2.hasNext()) {

                     Object item5 = it2.next();
                     DungeonNode dungeonNode3 = (DungeonNode)item5;
                     if (dungeonNode3.isStart()) {
                        matched2 = true;
                        break;
                     }
                  }
               }

               if (matched2) {
                  color = INSTANCE.getStartNodesColor();
                  break label109;
               }
            }

            color = null;
         }

         Color color2 = color;
         if (color2 != null) {
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE, render3DEvent, new AABB(pos2.below()), ColorUtil.withAlpha(color2, 110), color2, 0.0, false, false, 8, null
            );
         }

         WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            render3DEvent,
            new AABB(
               (double)pos2.getX() + 0.2,
               (double)pos2.getY() + 0.1,
               (double)pos2.getZ() + 0.2,
               (double)pos2.getX() + 0.8,
               (double)pos2.getY() + 0.1,
               (double)pos2.getZ() + 0.8
            ),
            INSTANCE.computeColor(INSTANCE.getNodesColor()),
            INSTANCE.getNodesColor(),
            0.0,
            false,
            false,
            56,
            null
         );
         Iterable iterable4 = list3;
         Collection list4 = new ArrayList();

         for (Object item2 : iterable4) {
            if (item2 instanceof EtherwarpDungeonNode) {
               list4.add(item2);
            }
         }

         EtherwarpDungeonNode etherwarpDungeonNode = (EtherwarpDungeonNode)CollectionsKt.firstOrNull((List)list4);
         if (etherwarpDungeonNode != null) {
            WorldRender3D.handleWorldRenderAlt(
               WorldRender3D.INSTANCE,
               render3DEvent,
               new Vec3((double)pos2.getX() + 0.5, (double)pos2.getY() + 0.1, (double)pos2.getZ() + 0.5),
               new Vec3((double)etherwarpDungeonNode.getTargetPos().getX() + 0.5, (double)etherwarpDungeonNode.getTargetPos().getY() + 1.1, (double)etherwarpDungeonNode.getTargetPos().getZ() + 0.5),
               INSTANCE.getNodesColor(),
               0.0,
               false,
               24,
               null
            );
         }
      }
   }

   public static final boolean shouldRoutesReadyPrevious() {
      return !INSTANCE.getEnabled();
   }

   private Color getStartNodesColor() {
      return (Color)startNodesColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   public static final boolean shouldRoutesReadyNext() {
      return !INSTANCE.getEnabled();
   }

   private Color computeColor(Color color) {
      if (!this.getNodesColorPulse()) {
         return color;
      } else {
         double value = (double)(System.currentTimeMillis() % (long)1000) / 1000.0;
         double value2 = Math.pow(Math.sin(value * Math.PI), (double)2) * 0.8 + 0.2;
         return ColorUtil.withAlpha(color, (int)((double)color.getAlpha() * value2));
      }
   }

   public final boolean getRequireStartNode() {
      return (Boolean)requireStartNodeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }


   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   public static final class RoutesContext {
      public final ArrayList nodesList;
      public final List worldNodesList;
      public final String name;
      public final RoomTransform transform;

      public final RoomTransform getTransform() {
         return this.transform;
      }

      public final List getWorldNodesList() {
         return this.worldNodesList;
      }

      public final BlockPos resolveTransform(BlockPos pos) {
         if (this.transform != null) {
            BlockPos pos2 = this.transform.worldToLocalPos(pos);
            if (pos2 != null) {
               return pos2;
            }
         }

         return pos;
      }

      public final Rotation resolveTransformAlt(Rotation rotation) {
         if (this.transform != null) {
            Rotation rotation2 = this.transform.worldToLocalRotation(rotation);
            if (rotation2 != null) {
               return rotation2;
            }
         }

         return rotation;
      }

      public final String getName() {
         return this.name;
      }

      public RoutesContext(ArrayList nodesList2, List worldNodesList2, String name2, RoomTransform transform2) {
         this.nodesList = nodesList2;
         this.worldNodesList = worldNodesList2;
         this.name = name2;
         this.transform = transform2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RoutesFeature.RoutesContext)) {
            return false;
         } else {
            RoutesFeature.RoutesContext routesContext = (RoutesFeature.RoutesContext)other;
            if (!Objects.equals(this.nodesList, routesContext.nodesList)) {
               return false;
            } else if (!Objects.equals(this.worldNodesList, routesContext.worldNodesList)) {
               return false;
            } else {
               return (Objects.equals(this.name, routesContext.name)) && (Objects.equals(this.transform, routesContext.transform));
            }
         }
      }

      @Override
      public String toString() {
         RoomTransform transform2 = this.transform;
         String name2 = this.name;
         List worldNodesList2 = this.worldNodesList;
         ArrayList nodesList2 = this.nodesList;
         return "RoutesContext(nodesList=" + nodesList2 + ", worldNodesList=" + worldNodesList2 + ", name=" + name2 + ", transform=" + transform2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.nodesList.hashCode();
         idx = idx * 31 + this.worldNodesList.hashCode();
         idx = idx * 31 + this.name.hashCode();
         return idx * 31 + (this.transform == null ? 0 : this.transform.hashCode());
      }

      public final ArrayList getNodesList() {
         return this.nodesList;
      }
   }

}
