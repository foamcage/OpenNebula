package zip.nebula.client.feature.dungeonsolvers.puzzle;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.world.MixinMultiPlayerGameMode;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockPredictionHelper;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class IceFillSolverFeature implements FeatureBase {
   public static final IceFillSolverFeature INSTANCE = new IceFillSolverFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(IceFillSolverFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "auto", "getAuto()Z", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "mode", "getMode()I", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "aotvMode", "getAotvMode()I", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "waitForConfirmation", "getWaitForConfirmation()Z", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "aotvTickDelay", "getAotvTickDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "forbidSprinting", "getForbidSprinting()Z", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "maxTickDistance", "getMaxTickDistance()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "pathColor", "getPathColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "startColor", "getStartColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "endColor", "getEndColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "lineWidth", "getLineWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(IceFillSolverFeature.class, "throughWalls", "getThroughWalls()Z", 0)
      };
   public static final SettingCategory iceFillSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Ice Fill Solver", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Ice Fill Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> IceFillSolverFeature.handleFillSolverNowAlt(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Ice Fill", null, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolverFallback), ((kotlin.jvm.functions.Function1) boolVal -> IceFillSolverFeature.handleFillSolver(((java.lang.Boolean) boolVal).booleanValue())), 4, null
   );
   public static final DropdownSetting modeDelegate;
   public static final DropdownSetting aotvModeDelegate;
   public static final ToggleSetting waitForConfirmationSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Wait for server confirmation", null, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolverFast), ((kotlin.jvm.functions.Function1) boolVal -> IceFillSolverFeature.handleFillSolverSafe(((java.lang.Boolean) boolVal).booleanValue())), 4, null
   );
   public static final SliderSetting aotvTickDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 3, "AOTV Tick Delay", null, 1, 20, 0, null, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolverLocal), null, 324, null
   );
   public static final ToggleSetting forbidSprintingSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Forbid Sprinting", null, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolverHelper), null, 20, null
   );
   public static final SliderSetting maxTickDistanceSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.95, "Max Distance per Tick", null, 0.1, 0.95, 2, null, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolverSafe), null, 324, null
   );
   public static final ColorSetting pathColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.GREEN, "Path Color", null, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolver), null, 20, null
   );
   public static final ColorSetting startColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.BLUE, "Start Color", null, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolverNext), null, 20, null
   );
   public static final ColorSetting endColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.RED, "End Color", null, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolverCached), null, 20, null
   );
   public static final SliderSetting lineWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 3.0, "Line Width", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolverActive), null, 324, null
   );
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolverDirect), null, 20, null
   );
   public static final List ITEMS;
   public static DungeonRoom aimState;
   public static RoomTransform roomTransform;
   public static IceFillMovementController iceFillMovementController;
   public static BlockPos targetPos;
   public static Pair pairValue;

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      if (post.getPacket() instanceof ClientboundPlayerPositionPacket) {
         pairValue = null;
         if (iceFillMovementController != null) {
            iceFillMovementController.updateFillMovementDirect();
         }
      }
   }

   private Color getEndColor() {
      return (Color)endColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static void handleIceFillSolverFeature(IceFillSolverFeature iceFillSolverFeature, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      iceFillSolverFeature.handleFillSolverDirect(flag);
   }

   public static final boolean shouldFillSolver() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean canIceFillSolverFeature(IceFillSolverFeature iceFillSolverFeature) {
      return iceFillSolverFeature.getForbidSprinting();
   }

   public static final int resolveIceFillSolverFeature(IceFillSolverFeature iceFillSolverFeature) {
      return iceFillSolverFeature.getAotvMode();
   }

   public static final Unit handleFillSolver(boolean flag) {
      handleIceFillSolverFeature(INSTANCE, false, 1, null);
      targetPos = null;
      return Unit.INSTANCE;
   }

   private boolean getWaitForConfirmation() {
      return (Boolean)waitForConfirmationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private Color getPathColor() {
      return (Color)pathColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private IceFillSolverFeature.Board resolveBoard(IceFillSolverFeature.IceGridCoord iceGridCoord, RoomTransform roomTransform2) {
      HashSet set = new HashSet();
      HashSet set2 = new HashSet();
      int activeCounter = iceGridCoord.getActiveCounter();
      int currentCounter = iceGridCoord.getCurrentCounter();
      for (; activeCounter <= currentCounter; activeCounter++) {
            int primaryCounter = iceGridCoord.getPrimaryCounter();
            int secondaryCounter = iceGridCoord.getSecondaryCounter();
            for (; primaryCounter <= secondaryCounter; primaryCounter++) {
                  BlockPos pos = roomTransform2.localToWorldPos(new BlockPos(activeCounter, iceGridCoord.getCounter(), primaryCounter));
                  if (WorldUtils.getLoadedBlockState(pos.above()).isAir()) {
                     Block block = WorldUtils.getLoadedBlockState(pos).getBlock();
                     if (!Objects.equals(block, Blocks.ICE) && !Objects.equals(block, Blocks.PACKED_ICE)) {
                        return null;
                     }

                     set.add(pos);
                     if (Objects.equals(block, Blocks.PACKED_ICE)) {
                        set2.add(pos);
                     }
                  }

            }

      }

      BlockPos pos2 = roomTransform2.localToWorldPos(new BlockPos(15, iceGridCoord.getCounter(), iceGridCoord.getPrimaryCounter()));
      BlockPos pos3 = roomTransform2.localToWorldPos(new BlockPos(15, iceGridCoord.getCounter(), iceGridCoord.getSecondaryCounter() + 1));
      if (set.contains(pos2) && !WorldUtils.getLoadedBlockState(pos3).isAir() && WorldUtils.getLoadedBlockState(pos3.above()).isAir()) {
         set.add(pos3);
         return new IceFillSolverFeature.Board(set, set2, pos2, pos3);
      } else {
         return null;
      }
   }

   public static final int resolveIceFillSolverFeatureNow(IceFillSolverFeature iceFillSolverFeature) {
      return iceFillSolverFeature.getMode();
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   private Color getStartColor() {
      return (Color)startColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public static final boolean shouldFillSolverNow() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 1;
   }

   public static final boolean shouldFillSolverSafe() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 0;
   }


   public static final Number resolveAmount(IceFillSolverFeature iceFillSolverFeature) {
      return iceFillSolverFeature.getMaxTickDistance();
   }

   public static final boolean shouldFillSolverDirect() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldFillSolverFast() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 1;
   }

   private boolean canDungeonRoom(DungeonRoom dungeonRoom) {
      return DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() - 12, dungeonRoom.getGridZ() - 12)
         && DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() - 12, dungeonRoom.getGridZ() + 12)
         && DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() + 12, dungeonRoom.getGridZ() - 12)
         && DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() + 12, dungeonRoom.getGridZ() + 12);
   }


   private int getAotvMode() {
      return ((Number)aotvModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
   }



   public static final void handleIceFillSolverFeature(IceFillSolverFeature iceFillSolverFeature, String str) {
      iceFillSolverFeature.handleText(str);
   }

   public static final IceFillMovementController getIceFillMovementController() {
      return iceFillMovementController;
   }

   public static final PlayerPhysicsSimulator resolveSimPlayerState(IceFillSolverFeature iceFillSolverFeature) {
      return iceFillSolverFeature.resolveSimPlayerState();
   }

   private void updateFillSolver() {
      int idx = 0;
      boolean flag = false;
      if (this.getAuto()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            BlockPos pos = player2.blockPosition().below();
            if (targetPos != null) {
               if (Objects.equals(pos, targetPos)) {
                  return;
               }

               targetPos = null;
            }

            if (MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
               if (iceFillMovementController == null) {
                  if (!player2.onGround() || player2.getAbilities().flying) {
                     pairValue = null;
                     return;
                  }

                  List list = ITEMS;
                  int index = 0;
                  Iterator it = list.iterator();

                  idx = -1;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     IceFillSolverFeature.IceGridCoord iceGridCoord = (IceFillSolverFeature.IceGridCoord)obj;
                     IceFillSolverFeature.Board board = iceGridCoord.getBoard();
                     boolean matched;
                     if (board == null) {
                        matched = false;
                     } else {
                        label126: {
                           IceFillSolverFeature.Board board2 = board;
                           if (Objects.equals(pos, board2.getStart())) {
                              Iterable spaces = board2.getSpaces();
                              boolean matched2;
                              if (spaces instanceof Collection && ((Collection)spaces).isEmpty()) {
                                 matched2 = false;
                              } else {
                                 Iterator it2 = spaces.iterator();

                                 matched2 = false;
                                 while (it2.hasNext()) {

                                    Object item = it2.next();
                                    BlockPos pos2 = (BlockPos)item;
                                    if (!Objects.equals(pos2, board2.getEnd()) && !board2.getFilled().contains(pos2)) {
                                       matched2 = true;
                                       break;
                                    }
                                 }
                              }

                              if (matched2) {
                                 flag = true;
                                 break label126;
                              }
                           }

                           flag = false;
                        }

                        matched = flag;
                     }

                     if (matched) {
                        idx = index;
                        break;
                     }

                     index++;
                  }

                  int index2 = idx;
                  if (index2 < 0) {
                     pairValue = null;
                     return;
                  }

                  Pair pair = pairValue;
                  if (!Objects.equals(pair != null ? (BlockPos)pair.getFirst() : null, pos)) {
                     pairValue = TuplesKt.to(pos, player2.tickCount);
                     return;
                  }

                  if (player2.tickCount - ((Number)pair.getSecond()).intValue() < 3) {
                     return;
                  }

                  pairValue = null;
                  iceFillMovementController = new IceFillMovementController(index2);
               }

               if (iceFillMovementController != null) {
                  iceFillMovementController.updateFillMovementCached();
               }
            } else {
               pairValue = null;
               if (iceFillMovementController != null) {
                  this.handleText("A screen was opened");
               }
            }
         }
      }
   }

   public static final boolean canIceFillSolverFeatureNow(IceFillSolverFeature iceFillSolverFeature) {
      return iceFillSolverFeature.getWaitForConfirmation();
   }

   private boolean getForbidSprinting() {
      return (Boolean)forbidSprintingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public static final Unit handleFillSolverAlt(int idx) {
      handleIceFillSolverFeature(INSTANCE, false, 1, null);
      targetPos = null;
      return Unit.INSTANCE;
   }

   private Number getAotvTickDelay() {
      return (Number)aotvTickDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final boolean shouldFillSolverCached() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (aimState != null) {
         DungeonRoom dungeonRoom = aimState;
         if (this.resolveAimState() == dungeonRoom) {
            DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
            if (Objects.equals(unknown != null ? unknown.getRoomTransform() : null, roomTransform) && this.canDungeonRoom(dungeonRoom)) {
               for (IceFillSolverFeature.IceGridCoord iceGridCoord : ((Iterable<IceFillSolverFeature.IceGridCoord>)(ITEMS))) {
                  List items = iceGridCoord.getItems();
                  if (!items.isEmpty()) {
                     Iterable iterable = items;
                     Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

                     for (Object item : iterable) {
                        BlockPos pos = (BlockPos)item;
                        list.add(new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + 1.15, (double)pos.getZ() + 0.5));
                     }

                     List list2 = (List)list;
                     WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, list2, this.getPathColor(), this.getLineWidth().doubleValue(), !this.getThroughWalls());
                     WorldRender3D.INSTANCE
                        .handleRenderDEvent(
                           render3DEvent,
                           new AABB((BlockPos)CollectionsKt.first(items)),
                           ColorUtil.withAlpha(this.getStartColor(), 110),
                           this.getStartColor(),
                           this.getLineWidth().doubleValue(),
                           !this.getThroughWalls(),
                           !this.getThroughWalls()
                        );
                     if (items.size() > 1) {
                        WorldRender3D.INSTANCE
                           .handleRenderDEvent(
                              render3DEvent,
                              new AABB((BlockPos)CollectionsKt.last(items)),
                              ColorUtil.withAlpha(this.getEndColor(), 110),
                              this.getEndColor(),
                              this.getLineWidth().doubleValue(),
                              !this.getThroughWalls(),
                              !this.getThroughWalls()
                           );
                     }
                  }
               }

               return;
            }
         }
      }
   }

   private Number getLineWidth() {
      return (Number)lineWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }


   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      DungeonRoom dungeonRoom = this.resolveAimState();
      if (dungeonRoom == null) {
         if (aimState != null) {
            this.updateFillSolverNow();
         }
      } else {
         DungeonRoom dungeonRoom2 = dungeonRoom;
         DungeonRoomNameUtil unknown = dungeonRoom2.getUnknown();
         if (unknown != null) {
            RoomTransform roomTransform2 = unknown.getRoomTransform();
            if (roomTransform2 != null) {
               RoomTransform roomTransform3 = roomTransform2;
               if (aimState != dungeonRoom2 || !Objects.equals(roomTransform, roomTransform3)) {
                  this.updateFillSolverNow();
                  aimState = dungeonRoom2;
                  roomTransform = roomTransform3;
               }

               if (this.canDungeonRoom(dungeonRoom2)) {
                  for (IceFillSolverFeature.IceGridCoord iceGridCoord : ((Iterable<IceFillSolverFeature.IceGridCoord>)(ITEMS))) {
                     IceFillSolverFeature.Board board = this.resolveBoard(iceGridCoord, roomTransform3);
                     if (board == null) {
                        iceGridCoord.updateGridCoord();
                     } else {
                        IceFillSolverFeature.Board board2 = board;
                        this.handleIceGridCoord(iceGridCoord, board2);
                     }
                  }

                  this.updateFillSolver();
                  return;
               }

               pairValue = null;
               if (iceFillMovementController != null) {
                  this.handleText("The board is no longer loaded");
               }

               Iterable iterable = ITEMS;

               for (Object item : iterable) {
                  IceFillSolverFeature.IceGridCoord iceGridCoord2 = (IceFillSolverFeature.IceGridCoord)item;
                  iceGridCoord2.updateGridCoord();
               }

               return;
            }
         }

         this.updateFillSolverNow();
      }
   }

   @Subscribe
   public final void onPre(HandleKeybindsEvent.Pre pre) {
      if (this.getAuto()
         && this.getEnabled()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && MinecraftAccessor.getInstance().gui.overlay() == null) {
         if (iceFillMovementController != null) {
            iceFillMovementController.updateFillMovementActive();
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return iceFillSolverCategory;
   }











   public static final Unit handleFillSolverNow(int idx) {
      handleIceFillSolverFeature(INSTANCE, false, 1, null);
      targetPos = null;
      return Unit.INSTANCE;
   }

   public static final Unit handleFillSolverNowAlt(boolean flag) {
      if (!flag) {
         INSTANCE.updateFillSolverNow();
      }

      return Unit.INSTANCE;
   }

   public static final boolean shouldFillSolverActive() {
      return !INSTANCE.getEnabled();
   }

   static {
FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Walking", "AOTV"};
      modeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Mode", null, strs, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolverInternal), ((kotlin.jvm.functions.Function1) number -> IceFillSolverFeature.handleFillSolverNow(KotlinReflectBridge.unboxInt(number))), 4, null
      );
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Legit", "Silent"};
      aotvModeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "AOTV Mode", null, strs2, ((kotlin.jvm.functions.Function0) IceFillSolverFeature::shouldFillSolverNow), ((kotlin.jvm.functions.Function1) number -> IceFillSolverFeature.handleFillSolverAlt(KotlinReflectBridge.unboxInt(number))), 4, null
      );
      IceFillSolverFeature.IceGridCoord[] iceGridCoords = new IceFillSolverFeature.IceGridCoord[]{
         new IceFillSolverFeature.IceGridCoord(69, 14, 16, 7, 9), new IceFillSolverFeature.IceGridCoord(70, 13, 17, 12, 16), new IceFillSolverFeature.IceGridCoord(71, 12, 18, 19, 25)
      };
      ITEMS = CollectionsKt.listOf(iceGridCoords);
   }

   public static final Unit handleFillSolverSafe(boolean flag) {
      handleIceFillSolverFeature(INSTANCE, false, 1, null);
      targetPos = null;
      return Unit.INSTANCE;
   }

   public static final boolean shouldFillSolverNext() {
      return !INSTANCE.getEnabled();
   }

   private boolean getAuto() {
      return (Boolean)autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private void handleIceGridCoord(IceFillSolverFeature.IceGridCoord iceGridCoord, IceFillSolverFeature.Board board) {
      boolean flag = false;
      Set set = SetsKt.minus(board.getSpaces(), board.getFilled());
      if (Objects.equals(set, SetsKt.setOf(board.getEnd()))) {
         iceGridCoord.updateGridCoord();
         iceGridCoord.setBoard(board);
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            BlockPos pos;
            label130: {
               LocalPlayer player2 = player;
               pos = player2.blockPosition().below();
               if (board.getSpaces().contains(pos) && !Objects.equals(pos, board.getEnd())) {
                  double value = player2.getY() - (double)(iceGridCoord.getCounter() + 1);
                  if ((0.0 <= value) && (value <= 0.1)) {
                     flag = true;
                     break label130;
                  }
               }

               flag = false;
            }

            BlockPos pos2 = flag ? pos : null;
            pos = board.getFilled().isEmpty() ? board.getStart() : pos2;
            Set set2 = pos == null ? set : SetsKt.plus(set, pos);
            Iterable items = iceGridCoord.getItems();
            boolean matched = false;
            ArrayList list = new ArrayList();

            for (Object item : items) {
               if (matched) {
                  list.add(item);
               } else {
                  BlockPos pos3 = (BlockPos)item;
                  if (!board.getFilled().contains(pos3) || Objects.equals(pos3, pos)) {
                     list.add(item);
                     matched = true;
                  }
               }
            }

            List list2 = list;
            boolean matched2 = !list2.isEmpty()
               && Objects.equals(CollectionsKt.toSet(list2), set2)
               && (pos == null || Objects.equals(CollectionsKt.first(list2), pos))
               && Objects.equals(CollectionsKt.last(list2), board.getEnd());
            if (matched2) {
               iceGridCoord.setItems(list2);
               iceGridCoord.setBoard(board);
            } else if (!Objects.equals(iceGridCoord.getBoard(), board) || !Objects.equals(iceGridCoord.getTargetPos(), pos)) {
               iceGridCoord.updateGridCoord();
               iceGridCoord.setBoard(board);
               iceGridCoord.setTargetPos(pos);
               if (pos != null) {
                  long lastTimestamp = iceGridCoord.getLastTimestamp();
                  ClientLevel level = MinecraftAccessor.getLevel();
                  DungeonRoom dungeonRoom = aimState;
                  RoomTransform roomTransform2 = roomTransform;
                  iceGridCoord.setJob(
                     CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), Dispatchers.getDefault(), new IceFillSolverFeature.AsyncFetchCoroutine(board, set2, pos, iceGridCoord, lastTimestamp, level, dungeonRoom, roomTransform2, null))
                  );
               }
            }
         }
      }
   }

   private PlayerPhysicsSimulator resolveSimPlayerState() {
      PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
      return playerPhysicsSimulator;
   }

   @Subscribe
   public final void onEnd(ClientTickEvent.End end) {
      if (iceFillMovementController != null) {
         iceFillMovementController.updateFillMovementNext();
      }
   }

   private Number getMaxTickDistance() {
      return (Number)maxTickDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private int getMode() {
      return ((Number)modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   public static final Number resolveAmountNow(IceFillSolverFeature iceFillSolverFeature) {
      return iceFillSolverFeature.getAotvTickDelay();
   }

   private void handleFillSolverDirect(boolean flag) {
      pairValue = null;
      if (iceFillMovementController != null) {
         IceFillMovementController iceFillMovementController2 = iceFillMovementController;
         iceFillMovementController = null;
         iceFillMovementController2.setFillMovement(flag);
      }
   }

   public static final DungeonRoom resolveAimState(IceFillSolverFeature iceFillSolverFeature) {
      return iceFillSolverFeature.resolveAimState();
   }

   public static final List getITEMS() {
      return ITEMS;
   }

   public static final boolean shouldFillSolverFallback() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldFillSolverInternal() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   public static final boolean shouldFillSolverLocal() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 1 || INSTANCE.getWaitForConfirmation();
   }

   private void updateFillSolverNow() {
      handleIceFillSolverFeature(this, false, 1, null);
      targetPos = null;
      Iterable iterable = ITEMS;

      for (Object item : iterable) {
         IceFillSolverFeature.IceGridCoord iceGridCoord = (IceFillSolverFeature.IceGridCoord)item;
         iceGridCoord.updateGridCoord();
      }

      aimState = null;
      roomTransform = null;
   }


   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.handleFillSolverDirect(false);
      this.updateFillSolverNow();
   }

   public static final boolean shouldFillSolverHelper() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 0;
   }

   public static final RoomTransform getRoomTransform() {
      return roomTransform;
   }

   private DungeonRoom resolveAimState() {
      if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive() && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && MinecraftAccessor.getLevel() != null) {
         if (Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.ICE_FILL), true)) {
            return null;
         } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               BlockPos pos = player.blockPosition();
               if (pos != null) {
                  DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos);
                  if (dungeonRoom == null) {
                     return null;
                  }

                  DungeonRoom dungeonRoom2 = dungeonRoom;
                  if (!Objects.equals(dungeonRoom2.getData().getName(), DungeonPuzzleType.ICE_FILL.getLabel())) {
                     return null;
                  }

                  if (dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.GREEN && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.CLEARED && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.FAILED) {
                     return dungeonRoom2;
                  }

                  return null;
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private void handleText(String str) {
      BlockPos pos;
      label17: {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            pos = player.blockPosition();
            if (pos != null) {
               pos = pos.below();
               break label17;
            }
         }

         pos = null;
      }

      targetPos = pos;
      handleIceFillSolverFeature(this, false, 1, null);
      NebulaChatLogger.processTextSecondary("Auto Ice Fill", str + ". Step off and back onto the first ice block to restart.");
   }

   public static final class IceGridCoord {
      public final int counter;
      public final int activeCounter;
      public final int currentCounter;
      public final int primaryCounter;
      public final int secondaryCounter;
      public IceFillSolverFeature.Board board;
      public BlockPos targetPos;
      public List items;
      public Job job;
      public long lastTimestamp;

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public final BlockPos getTargetPos() {
         return this.targetPos;
      }

      public final List getItems() {
         return this.items;
      }

      public final int getCurrentCounter() {
         return this.currentCounter;
      }

      public final int getSecondaryCounter() {
         return this.secondaryCounter;
      }

      public final int getPrimaryCounter() {
         return this.primaryCounter;
      }

      public final void setJob(Job job2) {
         this.job = job2;
      }

      public IceGridCoord(int counter2, int activeCounter2, int currentCounter2, int primaryCounter2, int secondaryCounter2) {
         this.counter = counter2;
         this.activeCounter = activeCounter2;
         this.currentCounter = currentCounter2;
         this.primaryCounter = primaryCounter2;
         this.secondaryCounter = secondaryCounter2;
         this.items = CollectionsKt.emptyList();
      }

      public final void setItems(List items2) {
         this.items = items2;
      }

      public final void setBoard(IceFillSolverFeature.Board board2) {
         this.board = board2;
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public final void setTargetPos(BlockPos targetPos2) {
         this.targetPos = targetPos2;
      }

      public final IceFillSolverFeature.Board getBoard() {
         return this.board;
      }

      public final int getCounter() {
         return this.counter;
      }

      public final void updateGridCoord() {
         int idx = ((int)(this.lastTimestamp++));
         if (this.job != null) {
            KotlinStdlib.cancelJob(this.job, null, 1);
         }

         this.job = null;
         this.board = null;
         this.targetPos = null;
         this.items = CollectionsKt.emptyList();
      }
   }


   public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;
      public final IceFillSolverFeature.Board board;
      public final Set trackedSet;
      public final BlockPos targetPos;
      public final IceFillSolverFeature.IceGridCoord iceGridCoord;
      public final long lastTimestamp;
      public final ClientLevel clientLevel;
      public final DungeonRoom aimState;
      public final RoomTransform roomTransform;

      public AsyncFetchCoroutine(
         IceFillSolverFeature.Board board2,
         Set trackedSet2,
         BlockPos targetPos2,
         IceFillSolverFeature.IceGridCoord iceGridCoord2,
         long lastTimestamp2,
         ClientLevel clientLevel2,
         DungeonRoom aimState2,
         RoomTransform roomTransform2,
         Continuation continuation
      ) {
         super(2, continuation);
         this.board = board2;
         this.trackedSet = trackedSet2;
         this.targetPos = targetPos2;
         this.iceGridCoord = iceGridCoord2;
         this.lastTimestamp = lastTimestamp2;
         this.clientLevel = clientLevel2;
         this.aimState = aimState2;
         this.roomTransform = roomTransform2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               List list = new IceBoardGraph(this.board.getSpaces(), this.trackedSet, this.targetPos, this.board.getEnd())
                  .collectItems(((kotlin.jvm.functions.Function0) () -> IceFillSolverFeature.AsyncFetchCoroutine.handleCoroutineScope(receiver2)));
               NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> IceFillSolverFeature.AsyncFetchCoroutine.handleIceGridCoord(this.iceGridCoord, this.lastTimestamp, this.clientLevel, this.aimState, this.roomTransform, list)));
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         IceFillSolverFeature.AsyncFetchCoroutine asyncFetchCoroutine = new IceFillSolverFeature.AsyncFetchCoroutine(
            this.board, this.trackedSet, this.targetPos, this.iceGridCoord, this.lastTimestamp, this.clientLevel, this.aimState, this.roomTransform, continuation
         );
         asyncFetchCoroutine.receiver = obj;
         return asyncFetchCoroutine;
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((IceFillSolverFeature.AsyncFetchCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final Unit handleCoroutineScope(CoroutineScope scope) {
         CoroutineScopeKt.ensureActive(scope);
         return Unit.INSTANCE;
      }

      public static final void handleIceGridCoord(
         IceFillSolverFeature.IceGridCoord iceGridCoord2, long longVal, ClientLevel level, DungeonRoom dungeonRoom, RoomTransform roomTransform2, List list
      ) {
         if (iceGridCoord2.getLastTimestamp() == longVal
            && MinecraftAccessor.getLevel() == level
            && IceFillSolverFeature.resolveAimState(IceFillSolverFeature.INSTANCE) == dungeonRoom) {
            RoomTransform roomTransform3;
            label23: {
               if (dungeonRoom != null) {
                  DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
                  if (unknown != null) {
                     roomTransform3 = unknown.getRoomTransform();
                     break label23;
                  }
               }

               roomTransform3 = null;
            }

            if (Objects.equals(roomTransform3, roomTransform2)) {
               iceGridCoord2.setItems(list);
            }
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class Board {
      public final Set spaces;
      public final Set filled;
      public final BlockPos start;
      public final BlockPos end;

      public final Set getFilled() {
         return this.filled;
      }

      public final Set getSpaces() {
         return this.spaces;
      }

      public final BlockPos getStart() {
         return this.start;
      }

      public final BlockPos getEnd() {
         return this.end;
      }

      public Board(Set spaces2, Set filled2, BlockPos start2, BlockPos end2) {
         this.spaces = spaces2;
         this.filled = filled2;
         this.start = start2;
         this.end = end2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof IceFillSolverFeature.Board)) {
            return false;
         } else {
            IceFillSolverFeature.Board board = (IceFillSolverFeature.Board)other;
            if (!Objects.equals(this.spaces, board.spaces)) {
               return false;
            } else if (!Objects.equals(this.filled, board.filled)) {
               return false;
            } else {
               return (Objects.equals(this.start, board.start)) && (Objects.equals(this.end, board.end));
            }
         }
      }

      @Override
      public String toString() {
         BlockPos end2 = this.end;
         BlockPos start2 = this.start;
         Set filled2 = this.filled;
         Set spaces2 = this.spaces;
         return "Board(spaces=" + spaces2 + ", filled=" + filled2 + ", start=" + start2 + ", end=" + end2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.spaces.hashCode();
         idx = idx * 31 + this.filled.hashCode();
         idx = idx * 31 + this.start.hashCode();
         return idx * 31 + this.end.hashCode();
      }
   }


   public static enum MovementGait {
      SPRINT(1.0F, true, false, 4, null),
      WALK(1.0F, false, false, 6, null),
      COAST(0.0F, false, false, 6, null),
      BACK(-1.0F, false, false, 6, null),
      SNEAK_WALK(1.0F, false, true, 2, null),
      SNEAK_COAST(0.0F, false, true, 2, null),
      SNEAK_BACK(-1.0F, false, true, 2, null);

      public final float threshold;
      public final boolean active;
      public final boolean currentActive;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private MovementGait(float threshold2, boolean active2, boolean currentActive2) {
         this.threshold = threshold2;
         this.active = active2;
         this.currentActive = currentActive2;
      }

      MovementGait(float floatVal, boolean flag, boolean flag2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            flag = false;
         }

         if ((idx & 4) != 0) {
            flag2 = false;
         }

         this(floatVal, flag, flag2);
      }

      public final float getThreshold() {
         return this.threshold;
      }

      public final boolean isActive() {
         return this.active;
      }

      public final boolean isCurrentActive() {
         return this.currentActive;
      }

      public final IceFillSolverFeature.MovementGait getMovementGait() {
         return this.threshold > 0.0F ? SNEAK_WALK : (this.threshold < 0.0F ? SNEAK_BACK : SNEAK_COAST);
      }

      public final void setPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
         playerPhysicsSimulator.setSecondaryFactor(this.threshold);
         playerPhysicsSimulator.setAlternateFactor(0.0F);
         playerPhysicsSimulator.setInternalEnabled(this.active);
         playerPhysicsSimulator.setDirectEnabled(this.currentActive);
         playerPhysicsSimulator.setExtendedEnabled(false);
         playerPhysicsSimulator.processTargetExtended();
      }

      public final void updateMovementGait() {
         boolean flag = this.threshold > 0.0F;
         boolean matched = this.threshold < 0.0F;
         boolean active2 = this.active;
         boolean currentActive2 = this.currentActive;
         MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, flag, matched, false, false, false, currentActive2, active2, 28, null);
         if (!this.active) {
            MinecraftAccessor.getPlayer().setSprinting(false);
         }
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

   }


}
