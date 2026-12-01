package zip.nebula.client.feature.dungeonutils.secret;

import zip.nebula.client.util.pathfinding.settings.WarpSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.waypoint.EtherwarpPlanResult;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpPathConfig;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpWaypoint;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoor;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.map.RoomDoorBoundsHelper;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomPathfinder;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomSelectorScreen;
import zip.nebula.client.feature.dungeonutils.room.RestrictedDungeonRooms;
import zip.nebula.client.feature.dungeonutils.route.DungeonNode;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteExecutor;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteSegmentProvider;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteStorage;
import zip.nebula.client.feature.dungeonutils.route.RoutesFeature;
public final class RoomEtherwarpFeature implements FeatureBase {
   public static final RoomEtherwarpFeature INSTANCE = new RoomEtherwarpFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory roomEtherwarpCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Room Etherwarp", null, 2, null);
   public static final KeybindSetting openRoomSelectorSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputController.INSTANCE.getKeyFromCode(-1),
      "Open Room Selector",
      "Select a room or door to etherwarp to while inside a dungeon.",
      ((kotlin.jvm.functions.Function1) boolVal -> RoomEtherwarpFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      48,
      null
   );
   public static final ToggleSetting useZpewSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Use ZPEW", "Etherwarps without rotating your camera. Faster, but less legit.", null, null, 24, null
   );
   public static final ToggleSetting targetStartNodesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Target Start Nodes", "Warps to any reachable route start node in the selected room.", null, null, 24, null
   );
   public static final ToggleSetting roomsQueueSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Rooms Queue",
      "Left-click rooms in order, then click a selected room to run. Right-click removes a room.",
      ((kotlin.jvm.functions.Function0) RoomEtherwarpFeature::shouldEtherwarpReady),
      null,
      16,
      null
   );
   public static final ToggleSetting showQueueProgressSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Room Queue Progress",
      "Shows queue progress above the crosshair for manual and automatic room queues.",
      ((kotlin.jvm.functions.Function0) RoomEtherwarpFeature::shouldEtherwarpReadyAlt),
      null,
      16,
      null
   );
   public static long timestamp;
   public static WarpSettings entry;
   public static Set entries = SetsKt.emptySet();
   public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      1.0,
      "Rotation Duration Multiplier",
      "Controls rotation speed when ZPEW is disabled. Lower values rotate faster.",
      0.0,
      3.0,
      1,
      null,
      ((kotlin.jvm.functions.Function0) RoomEtherwarpFeature::shouldEtherwarpReadySecondary),
      null,
      320,
      null
   );

   public final void updateTimestamp() {
      int idx = ((int)(timestamp++));
      if (entry != null && PathfindingEngine.INSTANCE.getWarpSettings() == entry) {
         if (EtherwarpExecutorTask.INSTANCE.isRunning()) {
            RotationController.INSTANCE.stopTask();
         }

         PathfindingEngine.INSTANCE.updatePathfindingEngineSafe();
      }

      entry = null;
      this.updateEntries();
   }

   public final void updateRoomEtherwarp() {
      if (!this.isEtherwarpReady()) {
         NebulaChatLogger.processTextSecondary("Room Etherwarp", "Only available during dungeon clear");
      } else {
         NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, DungeonRoomSelectorScreen.INSTANCE);
      }
   }

   public final boolean getShowQueueProgress() {
      return (Boolean)showQueueProgressSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }


   public static final boolean shouldEtherwarpReady() {
      return !INSTANCE.getTargetStartNodes();
   }

   public static final boolean shouldEtherwarpReadySecondary() {
      return INSTANCE.getUseZpew();
   }

   public static final Unit resolveRoomEtherwarp(DungeonRoomNameUtil dungeonRoomNameUtil) {
      NebulaChatLogger.processText("Room Etherwarp", "Can't reach a start node in " + dungeonRoomNameUtil.getUnknown() + ", warping into the room instead");
      return Unit.INSTANCE;
   }

   public static final boolean shouldEtherwarpReadyAlt() {
      return !INSTANCE.getTargetStartNodes();
   }




   public final boolean isEntries() {
      Iterable iterable = entries;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      return CollectionsKt.contains(iterable, player != null ? player.blockPosition() : null);
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateTimestamp();
   }

   public final boolean getTargetStartNodes() {
      return (Boolean)targetStartNodesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private void updateEntry(
      DungeonRouteSegmentProvider dungeonRouteSegmentProvider, String str2, String str3, DungeonRouteSegmentProvider dungeonRouteSegmentProvider2, String str4, Function0 action, Function0 action2, Function1 callback
   ) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(player);
         if (pos != null) {
            BlockPos pos2 = pos;
            this.updateTimestamp();
            DungeonRouteExecutor.INSTANCE.updateLatestActive();
            long val = timestamp;
            EtherwarpPathConfig etherwarpPathConfig = new EtherwarpPathConfig(pos2);
            Instant instant = System.INSTANCE.now();
            ObjectRef objectRef = new ObjectRef();
            objectRef.element = str3;
            NebulaChatLogger.processText("Room Etherwarp", "Finding a path to " + str3 + "...");
            boolean useZpew = this.getUseZpew();
            RotationSettings rotationSettings = new RotationSettings(this.getRotationDurationMultiplier().doubleValue() * 0.15);
            Runnable task = () -> RoomEtherwarpFeature.updateRoomEtherwarp(val, objectRef, action2);
            WarpSettings warpSettings = new WarpSettings(rotationSettings, task, ((kotlin.jvm.functions.Function1) str -> RoomEtherwarpFeature.resolveFailedReach(val, objectRef, callback, (java.lang.String) str)), ((kotlin.jvm.functions.Function1) etherwarpPlanResult -> RoomEtherwarpFeature.resolveTimestamp(val, instant, str2, (EtherwarpPlanResult) etherwarpPlanResult)), useZpew, ((kotlin.jvm.functions.Function1) etherwarpPlanResult -> RoomEtherwarpFeature.resolveTimestamp(val, action, objectRef, str4, (EtherwarpPlanResult) etherwarpPlanResult)));
            entry = warpSettings;
            PathfindingEngine.INSTANCE.handleComponent(dungeonRouteSegmentProvider, etherwarpPathConfig, warpSettings, dungeonRouteSegmentProvider2);
            return;
         }
      }
   }

   public static final Unit resolveFailedReach(long longVal, ObjectRef objectRef, Function1 callback, String str) {
      if (longVal == timestamp) {
         entry = null;
         String text = "Failed to reach " + objectRef.element;
         NebulaChatLogger.processTextSecondary("Room Etherwarp", text);
         callback.invoke(text);
      }

      return Unit.INSTANCE;
   }

   public final void updateRoomEtherwarp(DungeonRoomNameUtil dungeonRoomNameUtil, boolean flag) {
      if (!this.isEtherwarpReady()) {
         NebulaChatLogger.processTextSecondary("Room Etherwarp", "Only available during dungeon clear");
      } else if (StringsKt.startsWith(dungeonRoomNameUtil.getUnknown(), "Unknown", true)) {
         NebulaChatLogger.processTextSecondary("Room Etherwarp", "Can't select unknown rooms");
      } else {
         boolean matched;
         boolean matched2;
         label192: {
            matched = RestrictedDungeonRooms.INSTANCE.isRestrictedRoom(dungeonRoomNameUtil.getRoom().getData());
            if (flag && this.getTargetStartNodes() && !matched) {
               List list = (List)DungeonRouteStorage.INSTANCE.getSecondaryEntriesMap().get(dungeonRoomNameUtil.getUnknown());
               if (list == null) {
                  list = CollectionsKt.emptyList();
               }

               Iterable iterable = list;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  matched2 = false;
               } else {
                  Iterator it = iterable.iterator();

                  matched2 = false;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     DungeonNode dungeonNode = (DungeonNode)obj;
                     if (dungeonNode.isStart()) {
                        matched2 = true;
                        break;
                     }
                  }
               }

               if (matched2) {
                  matched2 = true;
                  break label192;
               }
            }

            matched2 = false;
         }

         boolean matched3 = matched2;
         DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
         DungeonRoomNameUtil dungeonRoomNameUtil2 = dungeonRoom != null ? dungeonRoom.getUnknown() : null;
         if (dungeonRoomNameUtil2 == dungeonRoomNameUtil) {
            if (!matched3) {
               NebulaChatLogger.processTextSecondary("Room Etherwarp", "You're already in " + dungeonRoomNameUtil.getUnknown());
            } else {
               RoutesFeature.INSTANCE.pruneEntriesMap(dungeonRoomNameUtil);
               List list2 = (List)RoutesFeature.INSTANCE.getEntriesMap().get(dungeonRoomNameUtil.getUnknown());
               if (list2 == null) {
                  list2 = CollectionsKt.emptyList();
               }

               Iterable iterable2 = list2;
               Collection list3 = new ArrayList();

               for (Object item : iterable2) {
                  DungeonNode dungeonNode2 = (DungeonNode)item;
                  if (dungeonNode2.isStart()) {
                     list3.add(item);
                  }
               }

               iterable2 = (List)list3;
               list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

               for (Object item2 : iterable2) {
                  DungeonNode dungeonNode3 = (DungeonNode)item2;
                  list3.add(dungeonNode3.getPos().below());
               }

               List list4 = (List)list3;
               RoomEtherwarpFeature.DoorEtherwarpGoal doorEtherwarpGoal = RoomEtherwarpFeature.DoorEtherwarpGoal.COMPANION.resolveDoorEtherwarp(list4);
               if (doorEtherwarpGoal == null) {
                  NebulaChatLogger.processTextSecondary("Room Etherwarp", "Can't reach a start node in " + dungeonRoomNameUtil.getUnknown());
               } else {
                  RoomEtherwarpFeature.DoorEtherwarpGoal doorEtherwarpGoal2 = doorEtherwarpGoal;
                  applyWithDefaults(this, doorEtherwarpGoal2, dungeonRoomNameUtil.getUnknown(), "a start node in " + dungeonRoomNameUtil.getUnknown(), null, null, null, null, null, 248, null);
               }
            }
         } else {
            DungeonRouteSegmentProvider dungeonRouteSegmentProvider;
            if (matched) {
               dungeonRouteSegmentProvider = BloodRoomEtherwarpGoal.Companion.invokeWithDefaults(BloodRoomEtherwarpGoal.COMPANION, dungeonRoomNameUtil, false, 2, null);
            } else {
               RoomEtherwarpFeature.RoomEtherwarpGoal roomEtherwarpGoal = RoomEtherwarpFeature.RoomEtherwarpGoal.COMPANION.resolveRoomEtherwarp(dungeonRoomNameUtil);
               dungeonRouteSegmentProvider = roomEtherwarpGoal != null ? roomEtherwarpGoal : BloodRoomEtherwarpGoal.COMPANION.resolveBloodRoom(dungeonRoomNameUtil, true);
            }

            if (dungeonRouteSegmentProvider == null) {
               NebulaChatLogger.processTextSecondary("Room Etherwarp", "No path to " + dungeonRoomNameUtil.getUnknown() + " (room not loaded or unreachable)");
            } else {
               DungeonRouteSegmentProvider dungeonRouteSegmentProvider2 = dungeonRouteSegmentProvider;
               boolean matched4 = dungeonRouteSegmentProvider2 instanceof BloodRoomEtherwarpGoal;
               boolean matched5 = matched3 && !matched4;
               RoomEtherwarpFeature.DoorEtherwarpGoal doorEtherwarpGoal3;
               if (matched5) {
                  RoutesFeature.INSTANCE.pruneEntriesMap(dungeonRoomNameUtil);
                  List list5 = (List)RoutesFeature.INSTANCE.getEntriesMap().get(dungeonRoomNameUtil.getUnknown());
                  if (list5 == null) {
                     list5 = CollectionsKt.emptyList();
                  }

                  Iterable iterable3 = list5;
                  Collection list6 = new ArrayList();

                  for (Object item3 : iterable3) {
                     DungeonNode dungeonNode4 = (DungeonNode)item3;
                     if (dungeonNode4.isStart()) {
                        list6.add(item3);
                     }
                  }

                  iterable3 = (List)list6;
                  list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));

                  for (Object item4 : iterable3) {
                     DungeonNode dungeonNode5 = (DungeonNode)item4;
                     list6.add(dungeonNode5.getPos().below());
                  }

                  List list7 = (List)list6;
                  doorEtherwarpGoal3 = RoomEtherwarpFeature.DoorEtherwarpGoal.COMPANION.resolveDoorEtherwarp(list7);
               } else {
                  doorEtherwarpGoal3 = null;
               }

               RoomEtherwarpFeature.DoorEtherwarpGoal doorEtherwarpGoal4 = doorEtherwarpGoal3;
               if (matched5 && doorEtherwarpGoal4 == null) {
                  NebulaChatLogger.processText("Room Etherwarp", "Can't reach a start node in " + dungeonRoomNameUtil.getUnknown() + ", warping into the room instead");
               }

               String str = matched4 ? "the entrance to " + dungeonRoomNameUtil.getUnknown() : (doorEtherwarpGoal4 != null ? "a start node in " + dungeonRoomNameUtil.getUnknown() : dungeonRoomNameUtil.getUnknown());
               DungeonRouteSegmentProvider dungeonRouteSegmentProvider3 = doorEtherwarpGoal4 != null ? doorEtherwarpGoal4 : dungeonRouteSegmentProvider2;
               String unknown = dungeonRoomNameUtil.getUnknown();
               DungeonRouteSegmentProvider dungeonRouteSegmentProvider4 = dungeonRouteSegmentProvider3;
               boolean matched6 = doorEtherwarpGoal4 != null;
               applyWithDefaults(
                  this, dungeonRouteSegmentProvider4, unknown, str, matched6 ? dungeonRouteSegmentProvider2 : null, dungeonRoomNameUtil.getUnknown(), ((kotlin.jvm.functions.Function0) () -> RoomEtherwarpFeature.resolveRoomEtherwarp(dungeonRoomNameUtil)), null, null, 192, null
               );
            }
         }
      }
   }

   public static final Unit resolveText(String str) {
      return Unit.INSTANCE;
   }

   public final boolean isEtherwarpReady() {
      if (DungeonBossPhaseTracker.INSTANCE.isActive() && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && !DungeonScannerFeature.CannotRenameState.INSTANCE.isDungeonScanner()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         boolean flag;
         if (player == null) {
            flag = false;
         } else {
            LocalPlayer player2 = player;
            flag = !player2.isDeadOrDying() && !player2.isSpectator();
         }

         if (flag) {
            Iterable values = DungeonScannerFeature.INSTANCE.getEntriesMap().values();
            boolean matched;
            if (values instanceof Collection && ((Collection)values).isEmpty()) {
               matched = true;
            } else {
               Iterator it = values.iterator();

               matched = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  DungeonPlayer dungeonPlayer = (DungeonPlayer)obj;
                  if (dungeonPlayer.isExtraEnabled() && dungeonPlayer.isFallbackEnabled()) {
                     matched = false;
                     break;
                  }
               }
            }

            if (matched) {
               return true;
            }
         }
      }

      return false;
   }


   public static void invokeWithDefaults(RoomEtherwarpFeature roomEtherwarpFeature, DungeonRoomNameUtil dungeonRoomNameUtil, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = true;
      }

      roomEtherwarpFeature.updateRoomEtherwarp(dungeonRoomNameUtil, flag);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return roomEtherwarpCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(
            RoomEtherwarpFeature.class,
            "selectorKeybind",
            "getSelectorKeybind()Lzip/nebula/client/config/setting/Keybind;",
            0
         ),
         new PropertyReference1Impl(RoomEtherwarpFeature.class, "useZpew", "getUseZpew()Z", 0),
         new PropertyReference1Impl(RoomEtherwarpFeature.class, "targetStartNodes", "getTargetStartNodes()Z", 0),
         new PropertyReference1Impl(RoomEtherwarpFeature.class, "roomsQueue", "getRoomsQueue()Z", 0),
         new PropertyReference1Impl(RoomEtherwarpFeature.class, "showQueueProgress", "getShowQueueProgress()Z", 0),
         new PropertyReference1Impl(RoomEtherwarpFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (flag && MinecraftAccessor.getInstance().gui.screen() == null) {
         INSTANCE.updateRoomEtherwarp();
      }

      return Unit.INSTANCE;
   }

   public final void setRoomEtherwarp(DungeonDoor dungeonDoor) {
      if (!this.isEtherwarpReady()) {
         NebulaChatLogger.processTextSecondary("Room Etherwarp", "Only available during dungeon clear");
      } else {
         BloodRoomEtherwarpGoal bloodRoomEtherwarpGoal = BloodRoomEtherwarpGoal.COMPANION.resolveBloodRoom(dungeonDoor);
         if (bloodRoomEtherwarpGoal == null) {
            NebulaChatLogger.processTextSecondary("Room Etherwarp", "No path to that door (door not loaded or unreachable)");
         } else {
            BloodRoomEtherwarpGoal bloodRoomEtherwarpGoal2 = bloodRoomEtherwarpGoal;
            String str = "the door at " + dungeonDoor.getGridX() + ", " + dungeonDoor.getGridZ();
            applyWithDefaults(this, bloodRoomEtherwarpGoal2, str, str, null, null, null, null, null, 248, null);
         }
      }
   }

   public static void applyWithDefaults(
      RoomEtherwarpFeature roomEtherwarpFeature,
      DungeonRouteSegmentProvider dungeonRouteSegmentProvider,
      String str2,
      String str3,
      DungeonRouteSegmentProvider dungeonRouteSegmentProvider2,
      String str4,
      Function0 action,
      Function0 action2,
      Function1 callback,
      int idx,
      Object obj
   ) {
      if ((idx & 8) != 0) {
         dungeonRouteSegmentProvider2 = null;
      }

      if ((idx & 16) != 0) {
         str4 = str3;
      }

      if ((idx & 32) != 0) {
         action = ((kotlin.jvm.functions.Function0) RoomEtherwarpFeature::resolveRoomEtherwarpSecondary);
      }

      if ((idx & 64) != 0) {
         action2 = ((kotlin.jvm.functions.Function0) RoomEtherwarpFeature::resolveRoomEtherwarp);
      }

      if ((idx & 128) != 0) {
         callback = ((kotlin.jvm.functions.Function1) str -> RoomEtherwarpFeature.resolveText((java.lang.String) str));
      }

      roomEtherwarpFeature.updateEntry(dungeonRouteSegmentProvider, str2, str3, dungeonRouteSegmentProvider2, str4, action, action2, callback);
   }

   public final boolean getUseZpew() {
      return (Boolean)useZpewSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   private void onStart(ClientTickEvent.Start start) {
      if (this.isEntry() && (!this.isEtherwarpReady() || PathfindingEngine.INSTANCE.getWarpSettings() != entry)) {
         this.updateTimestamp();
      }
   }

   public static final Unit resolveRoomEtherwarp() {
      return Unit.INSTANCE;
   }

   public final boolean isEtherwarpReadySecondary() {
      return this.getRoomsQueue() && this.getTargetStartNodes();
   }

   public final boolean getRoomsQueue() {
      return (Boolean)roomsQueueSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final void updateEntries() {
      entries = SetsKt.emptySet();
   }

   public final boolean isEntry() {
      return entry != null;
   }

   public final Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final Unit resolveRoomEtherwarpSecondary() {
      return Unit.INSTANCE;
   }

   public static final void updateRoomEtherwarp(long longVal, ObjectRef objectRef, Function0 action) {
      if (longVal == timestamp) {
         entry = null;
         NebulaChatLogger.processTextAlternate("Room Etherwarp", "Reached " + objectRef.element + "!");
         action.invoke();
      }
   }

   public final void updateEntry(DungeonRoomNameUtil dungeonRoomNameUtil, Function0 action, Function1 callback) {
      if (this.isEtherwarpReady() && this.getTargetStartNodes()) {
         RoutesFeature.INSTANCE.pruneEntriesMap(dungeonRoomNameUtil);
         List list = (List)RoutesFeature.INSTANCE.getEntriesMap().get(dungeonRoomNameUtil.getUnknown());
         if (list == null) {
            list = CollectionsKt.emptyList();
         }

         Iterable iterable = list;
         Collection list2 = new ArrayList();

         for (Object item : iterable) {
            DungeonNode dungeonNode = (DungeonNode)item;
            if (dungeonNode.isStart()) {
               list2.add(item);
            }
         }

         iterable = (List)list2;
         list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item2 : iterable) {
            DungeonNode dungeonNode2 = (DungeonNode)item2;
            list2.add(dungeonNode2.getPos().below());
         }

         List list3 = (List)list2;
         RoomEtherwarpFeature.DoorEtherwarpGoal doorEtherwarpGoal = RoomEtherwarpFeature.DoorEtherwarpGoal.COMPANION.resolveDoorEtherwarp(list3);
         if (doorEtherwarpGoal == null) {
            callback.invoke("Can't reach a start node in " + dungeonRoomNameUtil.getUnknown() + " (room not loaded or path blocked)");
         } else {
            RoomEtherwarpFeature.DoorEtherwarpGoal doorEtherwarpGoal2 = doorEtherwarpGoal;
            applyWithDefaults(this, doorEtherwarpGoal2, dungeonRoomNameUtil.getUnknown(), "a start node in " + dungeonRoomNameUtil.getUnknown(), null, null, null, action, callback, 56, null);
         }
      } else {
         callback.invoke("Room travel is no longer available");
      }
   }

   public static final Unit resolveTimestamp(long longVal, Function0 action, ObjectRef objectRef, String str, EtherwarpPlanResult etherwarpPlanResult) {
      if (longVal != timestamp) {
         return Unit.INSTANCE;
      } else {
         action.invoke();
         objectRef.element = str;
         return Unit.INSTANCE;
      }
   }


   public static final Unit resolveTimestamp(long longVal, Instant instant, String str, EtherwarpPlanResult etherwarpPlanResult) {
      if (longVal != timestamp) {
         return Unit.INSTANCE;
      } else {
         if (etherwarpPlanResult instanceof EtherwarpPlanResult.Success) {
            Iterable waypoints = ((EtherwarpPlanResult.Success)etherwarpPlanResult).getWaypoints();
            Collection set = new LinkedHashSet();

            for (Object item : waypoints) {
               EtherwarpWaypoint etherwarpWaypoint = (EtherwarpWaypoint)item;
               set.add(etherwarpWaypoint.getTarget().above());
            }

            entries = (Set)set;
         }

         long val = KotlinStdlib.instantMinus(System.INSTANCE.now(), instant);
         switch ((Object) (etherwarpPlanResult)) {
            case zip.nebula.client.feature.routes.waypoint.EtherwarpPlanResult.Success _ -> {
      int count = ((EtherwarpPlanResult.Success)etherwarpPlanResult).getWaypoints().size();
      long val2 = KotlinReflectBridge.Duration_toLong_impl(val, DurationUnit.MILLISECONDS);
      int idx = count;
      NebulaChatLogger.processTextAlternate("Room Etherwarp", "Path to " + str + ": " + idx + " hops in " + val2 + "ms");
            }
            case zip.nebula.client.feature.routes.waypoint.EtherwarpPlanResult.Partial _ -> {
      int count2 = ((EtherwarpPlanResult.Partial)etherwarpPlanResult).getWaypoints().size();
      String reason = ((EtherwarpPlanResult.Partial)etherwarpPlanResult).getReason();
      long val3 = KotlinReflectBridge.Duration_toLong_impl(val, DurationUnit.MILLISECONDS);
      String text = reason;
      int index = count2;
      NebulaChatLogger.processText("Room Etherwarp", "Partial path to " + str + ": " + index + " hops (" + text + ") in " + val3 + "ms");
            }
            case zip.nebula.client.feature.routes.waypoint.EtherwarpPlanResult.Impossible _ -> {
      NebulaChatLogger.processTextSecondary("Room Etherwarp", "Can't etherwarp to " + str);
            }
            case zip.nebula.client.feature.routes.waypoint.EtherwarpPlanResult.Failed _ -> {
      NebulaChatLogger.processTextSecondary("Room Etherwarp", "Pathfinding failed: " + ((EtherwarpPlanResult.Failed)etherwarpPlanResult).getReason());
            }
            case null, default -> {
      throw new NoWhenBranchMatchedException();
            }
         }

         return Unit.INSTANCE;
      }
   }

   public final static class RoomEtherwarpGoal implements DungeonRouteSegmentProvider {
      public static final RoomEtherwarpFeature.RoomEtherwarpGoal.Companion COMPANION = new RoomEtherwarpFeature.RoomEtherwarpGoal.Companion(null);
      public final DungeonRoomNameUtil entry;
      public final List items;
      @JvmField
      public static final int count = DungeonRoomNameUtil.COUNT;

      public RoomEtherwarpGoal(DungeonRoomNameUtil entry2, List items2) {
         this.entry = entry2;
         this.items = items2;
      }

      @Override
      public List buildPathSegments() {
         Iterable items2 = this.entry.getItems();
         Collection list = new ArrayList();

         for (Object item : items2) {
            Pair pair = (Pair)item;
            DungeonRoom dungeonRoom = (DungeonRoom)pair.component1();
            AABB bounds = RoomDoorBoundsHelper.INSTANCE.resolveBounds(dungeonRoom);
            if (bounds != null) {
               AABB bounds2 = bounds;
               list.add(bounds2);
            }
         }

         List list2 = (List)list;
         Vec3 vec = new Vec3(
            (double)-185 + ((Number)this.entry.getPairPrimary().getFirst()).doubleValue() * 16.0,
            0.0,
            (double)-185 + ((Number)this.entry.getPairPrimary().getSecond()).doubleValue() * 16.0
         );
         return CollectionsKt.plus(RoomDoorBoundsHelper.INSTANCE.resolveItems(this.items), new EtherwarpTarget(list2, 1.0F, vec, 0.25F));
      }

      @Override
      public boolean isPathAvailable() {
         return true;
      }

      public RoomEtherwarpGoal(DungeonRoomNameUtil dungeonRoomNameUtil, List list, DefaultConstructorMarker defaultMarker) {
         this(dungeonRoomNameUtil, list);
      }

      public static final class Companion {
         public Companion() {
         }

         public final RoomEtherwarpFeature.RoomEtherwarpGoal resolveRoomEtherwarp(DungeonRoomNameUtil dungeonRoomNameUtil) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
               return null;
            } else {
               LocalPlayer player2 = player;
               DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(player2.blockPosition());
               if (dungeonRoom == null) {
                  return null;
               } else {
                  DungeonRoom dungeonRoom2 = dungeonRoom;
                  Pair pair = (Pair)CollectionsKt.firstOrNull(dungeonRoomNameUtil.getItems());
                  if (pair != null) {
                     DungeonRoom first = (DungeonRoom)pair.getFirst();
                     if (first != null) {
                        DungeonRoom dungeonRoom3 = first;
                        List list = DungeonRoomPathfinder.INSTANCE.resolveItems(dungeonRoom2, dungeonRoom3);
                        if (list.isEmpty()) {
                           return null;
                        }

                        return new RoomEtherwarpFeature.RoomEtherwarpGoal(dungeonRoomNameUtil, list, null);
                     }
                  }

                  return null;
               }
            }
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public final static class DoorEtherwarpGoal implements DungeonRouteSegmentProvider {
      public static final RoomEtherwarpFeature.DoorEtherwarpGoal.Companion COMPANION = new RoomEtherwarpFeature.DoorEtherwarpGoal.Companion(null);
      public final List items;

      public DoorEtherwarpGoal(List items2) {
         this.items = items2;
      }

      @Override
      public List buildPathSegments() {
         Iterable items2 = this.items;
         Iterator it = items2.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Object collection = it.next();
            Object obj;
            if (!it.hasNext()) {
               obj = collection;
            } else {
               Object doorBlockEtherwarpGoal = (collection);
               int count = ((DoorBlockEtherwarpGoal) doorBlockEtherwarpGoal).getItems().size();

               do {
                  Object item2 = it.next();
                  DoorBlockEtherwarpGoal doorBlockEtherwarpGoal2 = (DoorBlockEtherwarpGoal)item2;
                  int count2 = doorBlockEtherwarpGoal2.getItems().size();
                  if (count > count2) {
                     collection = item2;
                     count = count2;
                  }
               } while (it.hasNext());

               obj = collection;
            }

            DoorBlockEtherwarpGoal doorBlockEtherwarpGoal3 = (DoorBlockEtherwarpGoal)obj;
            obj = RoomDoorBoundsHelper.INSTANCE.resolveItems(doorBlockEtherwarpGoal3.getItems());
            items2 = this.items;
            Collection collection2 = (Collection)obj;
            collection = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));

            for (Object item : items2) {
               DoorBlockEtherwarpGoal doorBlockEtherwarpGoal4 = (DoorBlockEtherwarpGoal)item;
               ((Collection) collection).add(doorBlockEtherwarpGoal4.getBlockPos());
            }

            List list = (List)collection;
            Object item3 = null;
            byte sizeDp = 30;
            float amount = 0.0F;
            Object item4 = null;
            float amount2 = 0.0F;
            Object item5 = null;
            List list2 = list;
            return CollectionsKt.plus(collection2, new EtherwarpTarget(list2, (List)item5, amount2, (Vec3)item4, amount, sizeDp, (DefaultConstructorMarker)item3));
         }
      }

      @Override
      public boolean isPathAvailable() {
         Iterable items2 = this.items;
         boolean flag;
         if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
            flag = false;
         } else {
            Iterator it = items2.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               DoorBlockEtherwarpGoal doorBlockEtherwarpGoal = (DoorBlockEtherwarpGoal)obj;
               if (doorBlockEtherwarpGoal.isPathAvailable()) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }

      public DoorEtherwarpGoal(List list, DefaultConstructorMarker defaultMarker) {
         this(list);
      }

      public static final class Companion {
         public Companion() {
         }

         public final RoomEtherwarpFeature.DoorEtherwarpGoal resolveDoorEtherwarp(Collection collection) {
            Iterable iterable = CollectionsKt.distinct(collection);
            Collection list = new ArrayList();

            for (Object item : iterable) {
               BlockPos pos = (BlockPos)item;
               if (!RestrictedDungeonRooms.INSTANCE.isInRestrictedRoom(pos) && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos)) {
                  list.add(item);
               }
            }

            iterable = (List)list;
            DoorBlockEtherwarpGoal.Companion COMPANION2 = DoorBlockEtherwarpGoal.COMPANION;
            Collection list2 = new ArrayList();

            for (Object item2 : iterable) {
               BlockPos pos2 = (BlockPos)item2;
               DoorBlockEtherwarpGoal doorBlockEtherwarpGoal = COMPANION2.resolveDoorBlock(pos2);
               if (doorBlockEtherwarpGoal != null) {
                  DoorBlockEtherwarpGoal doorBlockEtherwarpGoal2 = doorBlockEtherwarpGoal;
                  list2.add(doorBlockEtherwarpGoal2);
               }
            }

            List list3 = (List)list2;
            List list4 = !list3.isEmpty() ? list3 : null;
            RoomEtherwarpFeature.DoorEtherwarpGoal doorEtherwarpGoal;
            if (list4 != null) {
               List list5 = list4;
               doorEtherwarpGoal = new RoomEtherwarpFeature.DoorEtherwarpGoal(list5, null);
            } else {
               doorEtherwarpGoal = null;
            }

            return doorEtherwarpGoal;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

    public static final class DoorBlockEtherwarpGoal implements DungeonRouteSegmentProvider {
       public static final DoorBlockEtherwarpGoal.Companion COMPANION = new DoorBlockEtherwarpGoal.Companion(null);
       public final BlockPos blockPos;
       public final List items;

       public DoorBlockEtherwarpGoal(BlockPos blockPos2, List items2) {
          this.blockPos = blockPos2;
          this.items = items2;
       }

       public final BlockPos getBlockPos() {
          return this.blockPos;
       }

       public final List getItems() {
          return this.items;
       }

       @Override
       public List buildPathSegments() {
          return CollectionsKt.plus(
             RoomDoorBoundsHelper.INSTANCE.resolveItems(this.items), new EtherwarpTarget(CollectionsKt.listOf(this.blockPos))
          );
       }

       @Override
       public boolean isPathAvailable() {
          return RaycastUtil.INSTANCE.isValidEtherwarpTarget(this.blockPos);
       }

       public DoorBlockEtherwarpGoal(BlockPos pos, List list, DefaultConstructorMarker defaultMarker) {
          this(pos, list);
       }

       public static final class Companion {
          public Companion() {
          }

          public final DoorBlockEtherwarpGoal resolveDoorBlock(BlockPos pos) {
             LocalPlayer player = MinecraftAccessor.getPlayer();
             if (player == null) {
                return null;
             } else {
                LocalPlayer player2 = player;
                DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(player2.blockPosition());
                if (dungeonRoom == null) {
                   return null;
                } else {
                   DungeonRoom dungeonRoom2 = dungeonRoom;
                   DungeonRoom dungeonRoom3 = DungeonRoomCatalog.INSTANCE.resolveEntry(pos);
                   if (dungeonRoom3 == null) {
                      return null;
                   } else {
                      DungeonRoom dungeonRoom4 = dungeonRoom3;
                      List list = DungeonRoomPathfinder.INSTANCE.resolveItems(dungeonRoom2, dungeonRoom4);
                      return list.isEmpty() ? null : new DoorBlockEtherwarpGoal(pos, list, null);
                   }
                }
             }
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }
}
