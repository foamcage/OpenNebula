package zip.nebula.client.feature.dungeonsolvers.puzzle;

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

public final class IceFillMovementController {
      public int counter;
      public final boolean active;
      public final boolean currentActive;
      public final boolean primaryActive;
      public final int activeCounter;
      public boolean secondaryActive;
      public List items;
      public int currentCounter;
      public int primaryCounter;
      public boolean cachedActive;
      public boolean nextActive;
      public boolean pendingActive;
      public IceFillPathState iceFillPathState;
      public Rotation rotation;
      public boolean targetActive;
      public boolean latestActive;
      public final IceStepHistory iceStepHistory;
      public final Set trackedSet;
      public boolean previousActive;
      public PlayerPhysicsSimulator simPlayerState;
      public Vec3 targetPosition;
      public long lastTimestamp;
      public double threshold;

      private void updateFillMovement() {
         int idx = this.cachedActive ? CollectionsKt.getLastIndex(this.items) : CollectionsKt.getLastIndex(this.items) - 1;
         if (this.active && !this.cachedActive) {
            this.primaryCounter = idx;
            this.iceFillPathState = null;
            this.targetPosition = MinecraftAccessor.getPlayer().position();
            this.lastTimestamp = System.nanoTime();
            this.previousActive = false;
         } else {
            this.primaryCounter = Math.min(this.currentCounter + 1, idx);
            BlockPos pos = (BlockPos)this.items.get(this.currentCounter + 1);
            int index = pos.getX() - ((BlockPos)this.items.get(this.currentCounter)).getX();
            int index2 = pos.getZ() - ((BlockPos)this.items.get(this.currentCounter)).getZ();
            IceFillPathState iceFillPathState2 = this.nextActive
               ? new IceFillPathState(CollectionsKt.listOf(CollectionsKt.first(this.items)), 0, Math.abs(index2), Math.abs(index), true, true)
               : null;
            if (iceFillPathState2 == null
               || MinecraftAccessor.getPlayer().getDeltaMovement().horizontalDistance() < 0.025
                  && Math.abs(iceFillPathState2.resolvePosition(MinecraftAccessor.getPlayer().position())) <= 0.18
                  && IceFillPathState.canIceFillPathState(iceFillPathState2, IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE), 0, false, 4, null)) {
               this.nextActive = false;

               while (
                  this.primaryCounter < idx
                     && ((BlockPos)this.items.get(this.primaryCounter + 1)).getX() - ((BlockPos)this.items.get(this.primaryCounter)).getX() == index
                     && ((BlockPos)this.items.get(this.primaryCounter + 1)).getZ() - ((BlockPos)this.items.get(this.primaryCounter)).getZ() == index2
               ) {
                  int index3 = this.primaryCounter++;
               }

               this.iceFillPathState = new IceFillPathState(this.items, this.primaryCounter, index, index2, this.cachedActive);
            } else {
               this.primaryCounter = 0;
               this.iceFillPathState = iceFillPathState2;
            }

            this.targetPosition = MinecraftAccessor.getPlayer().position();
            this.lastTimestamp = System.nanoTime();
            this.threshold = Double.POSITIVE_INFINITY;
            this.previousActive = false;
         }
      }

      private void updateFillMovementNow() {
         this.previousActive = false;
         this.updateFillMovementSafe();
         if (this.nextActive) {
            this.nextActive = false;
            this.updateFillMovement();
         } else {
            int idx = this.cachedActive ? CollectionsKt.getLastIndex(this.items) : CollectionsKt.getLastIndex(this.items) - 1;
            if (this.primaryCounter < idx) {
               this.updateFillMovement();
            } else if (this.cachedActive) {
               if (this.pendingActive) {
                  IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, false, 1, null);
               } else {
                  this.items = CollectionsKt.emptyList();
                  this.iceFillPathState = null;
                  this.lastTimestamp = System.nanoTime();
                  this.shouldFillMovement();
               }
            } else {
               BlockPos pos = (BlockPos)this.items.get(idx);
               this.pendingActive = this.counter == CollectionsKt.getLastIndex(IceFillSolverFeature.getITEMS());
               BlockPos pos2;
               if (this.pendingActive) {
                  pos2 = (BlockPos)CollectionsKt.last(this.items);
               } else {
                  List items2 = IceFillSolverFeature.getITEMS();
                  this.counter++;
                  IceFillSolverFeature.IceGridCoord iceGridCoord = (IceFillSolverFeature.IceGridCoord)items2.get(this.counter);
                  pos2 = IceFillSolverFeature.getRoomTransform().localToWorldPos(new BlockPos(15, iceGridCoord.getCounter(), iceGridCoord.getPrimaryCounter()));
               }

               BlockPos pos3 = pos2;
               int index = Math.abs(pos3.getX() - pos.getX()) + Math.abs(pos3.getZ() - pos.getZ());
               int index2 = RangesKt.coerceIn(pos3.getX() - pos.getX(), -1, 1);
               int index3 = RangesKt.coerceIn(pos3.getZ() - pos.getZ(), -1, 1);
               Iterable intRange = new IntRange(0, index);
               Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
               Iterator it = intRange.iterator();

               while (it.hasNext()) {
                  int index4 = ((IntIterator)it).nextInt();
                  list.add(new BlockPos(pos.getX() + index2 * index4, index4 == index ? pos3.getY() : pos.getY(), pos.getZ() + index3 * index4));
               }

               this.items = (List)list;
               this.currentCounter = 0;
               this.cachedActive = true;
               this.nextActive = true;
               this.updateFillMovement();
            }
         }
      }

      private void updateFillMovementSafe() {
         if (this.secondaryActive && MinecraftAccessor.getPlayer() != null) {
            DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, this.activeCounter, null, 2, null);
         }

         this.secondaryActive = false;
      }

      public static final void handleIceFillMovementController(IceFillMovementController iceFillMovementController2, Rotation rotation2) {
         if (Objects.equals(iceFillMovementController2.rotation, rotation2)) {
            iceFillMovementController2.targetActive = true;
         }
      }

      public final void setFillMovement(boolean flag) {
         this.simPlayerState = null;
         this.previousActive = false;
         this.iceStepHistory.resetStepHistory();

         try {
            if (this.latestActive) {
               RotationController.INSTANCE.stopTask();
            }
         } finally {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         }

         if (flag) {
            this.updateFillMovementSafe();
         }
      }

      public final void updateFillMovementDirect() {
         Integer intVal = this.iceStepHistory.findBestStepHistory();
         if (intVal != null) {
            int idx = intVal;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (this.canPosition(player.position(), idx) && !(player.getDeltaMovement().horizontalDistance() >= 0.025)) {
               this.iceStepHistory.updateStepHistory();
               this.currentCounter = idx;
               this.simPlayerState = null;
               this.targetPosition = player.position();
               this.lastTimestamp = System.nanoTime();
               IceFillSolverFeature.MovementGait.COAST.updateMovementGait();
            } else {
               IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "AOTV landed off target or kept momentum");
            }
         } else {
            IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "Unexpected server teleport");
         }
      }

      private void updateFillMovementFast() {
         this.previousActive = false;
         IceFillSolverFeature.MovementGait.COAST.updateMovementGait();
         LocalPlayer player = MinecraftAccessor.getPlayer();
         IceFillSolverFeature.Board board = ((IceFillSolverFeature.IceGridCoord)IceFillSolverFeature.getITEMS().get(this.counter)).getBoard();
         if (board == null) {
            IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "The ice board changed");
         } else {
            IceFillSolverFeature.Board board2 = board;
            Iterable trackedSet2 = this.trackedSet;
            boolean matched;
            if (trackedSet2 instanceof Collection && ((Collection)trackedSet2).isEmpty()) {
               matched = false;
            } else {
               label162: {
                  for (Object item : trackedSet2) {
                     BlockPos pos = (BlockPos)item;
                     if (!board2.getFilled().contains(pos)) {
                        matched = true;
                        break label162;
                     }
                  }

                  matched = false;
               }
            }

            if (!matched) {
               trackedSet2 = CollectionsKt.drop(this.items, this.iceStepHistory.getSentAt() + 1);
               boolean matched2;
               if (trackedSet2 instanceof Collection && ((Collection)trackedSet2).isEmpty()) {
                  matched2 = false;
               } else {
                  Iterator it = trackedSet2.iterator();

                  matched2 = false;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     BlockPos pos2 = (BlockPos)obj;
                     if (board2.getFilled().contains(pos2) || !board2.getSpaces().contains(pos2)) {
                        matched2 = true;
                        break;
                     }
                  }
               }

               if (!matched2) {
                  this.trackedSet.addAll(board2.getFilled());
                  if (this.iceStepHistory.findBestStepHistory(System.nanoTime())) {
                     IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "AOTV teleport not confirmed within three seconds");
                     return;
                  }

                  if (Objects.equals(player.blockPosition().below(), this.items.get(this.currentCounter))
                     && !(Math.abs(player.getY() - (double)((BlockPos)this.items.get(this.currentCounter)).getY() - 1.0) > 0.12)) {
                     IceFillPathState iceFillPathState2 = new IceFillPathState(CollectionsKt.listOf(this.items.get(this.currentCounter)), 0, 0, 1, false);
                     if ((this.iceStepHistory.getSentAt() != 0 || player.onGround())
                        && !(player.getDeltaMovement().horizontalDistance() >= 0.025)
                        && IceFillPathState.canIceFillPathState(
                           iceFillPathState2, IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE), 0, true, false, 8, null
                        )) {
                        this.simPlayerState = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
                        if (this.currentCounter == this.primaryCounter) {
                           if (board2.getFilled().containsAll(CollectionsKt.dropLast(this.items, 1))) {
                              this.updateFillMovementNow();
                           }

                           return;
                        }

                        if (!this.iceStepHistory
                           .hasStepHistory(this.primaryCounter, player.tickCount, this.primaryActive, IceFillSolverFeature.resolveAmountNow(IceFillSolverFeature.INSTANCE).intValue())
                           )
                         {
                           return;
                        }

                        Rotation rotation2 = this.resolveRotation();
                        if (!this.currentActive) {
                           this.handleFillMovement(rotation2.getYaw(), rotation2.getPitch());
                           if (RotationController.INSTANCE.isRunning() || !this.canRotation(rotation2)) {
                              return;
                           }
                        }

                        this.previousActive = true;
                        return;
                     }

                     if (this.iceStepHistory.getSentAt() != 0) {
                        IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "Unexpected movement during AOTV hops");
                        return;
                     }

                     IceFillSolverFeature.MovementGait movementGait = iceFillPathState2.resolveMovementGaitNow(0);
                     if (movementGait == null) {
                        IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "Cannot safely stop on the first ice tile");
                        return;
                     }

                     IceFillSolverFeature.MovementGait movementGait2 = movementGait;
                     movementGait2.updateMovementGait();
                     this.simPlayerState = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
                     return;
                  }

                  IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "You left the expected Ice Fill tile");
                  return;
               }
            }

            IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "The ice board reset or the remaining route changed");
         }
      }

      private boolean canRotation(Rotation rotation2) {
         return this.targetActive && Objects.equals(this.rotation, rotation2);
      }

      public IceFillMovementController(int counter2) {
         super();
         this.counter = counter2;
         this.active = IceFillSolverFeature.resolveIceFillSolverFeatureNow(IceFillSolverFeature.INSTANCE) == 1;
         this.currentActive = IceFillSolverFeature.resolveIceFillSolverFeature(IceFillSolverFeature.INSTANCE) == 1;
         this.primaryActive = IceFillSolverFeature.canIceFillSolverFeatureNow(IceFillSolverFeature.INSTANCE);
         this.activeCounter = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
         this.items = CollectionsKt.emptyList();
         this.iceStepHistory = new IceStepHistory();
         this.trackedSet = new LinkedHashSet();
         this.targetPosition = MinecraftAccessor.getPlayer().position();
         this.lastTimestamp = System.nanoTime();
         this.threshold = Double.POSITIVE_INFINITY;
      }

      private boolean shouldFillMovement() {
         IceFillSolverFeature.IceGridCoord iceGridCoord = (IceFillSolverFeature.IceGridCoord)IceFillSolverFeature.getITEMS().get(this.counter);
         IceFillSolverFeature.Board board = iceGridCoord.getBoard();
         if (board == null) {
            return false;
         } else {
            IceFillSolverFeature.Board board2 = board;
            List items2 = iceGridCoord.getItems();
            if (items2.size() >= 2 && Objects.equals(CollectionsKt.first(items2), board2.getStart())) {
               this.items = CollectionsKt.toList(items2);
               this.currentCounter = 0;
               this.cachedActive = false;
               this.nextActive = false;
               this.iceStepHistory.resetStepHistory();
               this.trackedSet.clear();
               this.updateFillMovement();
               return true;
            } else {
               return false;
            }
         }
      }

      public static final Packet resolvePacket(Rotation rotation2, int idx) {
         return new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, idx, rotation2.getYaw(), rotation2.getPitch());
      }

      public final void updateFillMovementCached() {
      boolean flag = false;
         MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (!player.getAbilities().flying && !player.isPassenger() && !player.isInWater() && !player.isInLava() && !player.isUsingItem()) {
            if (System.nanoTime() - this.lastTimestamp > 5000000000L) {
               IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "Could not make progress");
            } else if (this.items.isEmpty() && !this.shouldFillMovement()) {
               IceFillSolverFeature.Board board = ((IceFillSolverFeature.IceGridCoord)IceFillSolverFeature.getITEMS().get(this.counter)).getBoard();
               if (board != null) {
                  BlockPos start = board.getStart();
                  if (start != null) {
                     BlockPos pos = start;
                     if (!Objects.equals(player.blockPosition().below(), pos)) {
                        IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "You left the first tile before a route was ready");
                        return;
                     }

                     IceFillPathState iceFillPathState2 = new IceFillPathState(CollectionsKt.listOf(pos), 0, 0, 1, false);
                     IceFillSolverFeature.MovementGait movementGait;
                     if (IceFillPathState.canIceFillPathState(
                        iceFillPathState2, IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE), 0, true, false, 8, null
                     )) {
                        movementGait = IceFillSolverFeature.MovementGait.COAST;
                     } else {
                        movementGait = iceFillPathState2.resolveMovementGaitNow(0);
                        if (movementGait == null) {
                           IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "Cannot wait safely for the ice route");
                           return;
                        }
                     }

                     IceFillSolverFeature.MovementGait movementGait2 = movementGait;
                     movementGait2.updateMovementGait();
                     this.simPlayerState = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
                     return;
                  }
               }

               IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "The ice board changed");
            } else if (this.active && !this.cachedActive) {
               this.updateFillMovementFast();
            } else if (this.iceFillPathState != null) {
               IceFillPathState iceFillPathState3 = this.iceFillPathState;
               Integer intVal = iceFillPathState3.resolvePosition(this.targetPosition, player.position(), this.currentCounter);
               if (intVal != null) {
                  int idx = intVal;
                  if (idx > this.currentCounter) {
                     this.currentCounter = idx;
                     this.lastTimestamp = System.nanoTime();
                  }

                  this.targetPosition = player.position();
                  if (!this.cachedActive) {
                     IceFillSolverFeature.Board board2 = ((IceFillSolverFeature.IceGridCoord)IceFillSolverFeature.getITEMS().get(this.counter)).getBoard();
                     if (board2 == null) {
                        IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "The ice board changed");
                        return;
                     }

                     IceFillSolverFeature.Board board3 = board2;
                     Iterable iterable = CollectionsKt.drop(this.items, this.currentCounter + 1);
                     boolean matched;
                     if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                        matched = false;
                     } else {
                        Iterator it = iterable.iterator();

                        matched = false;
                        while (it.hasNext()) {

                           Object obj = it.next();
                           BlockPos pos2 = (BlockPos)obj;
                           if (board3.getFilled().contains(pos2) || !board3.getSpaces().contains(pos2)) {
                              matched = true;
                              break;
                           }
                        }
                     }

                     if (matched) {
                        IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "The remaining ice route changed");
                        return;
                     }
                  }

                  Rotation rotation2 = new Rotation(iceFillPathState3.getThreshold(), 90.0F);
                  if (!RotationController.INSTANCE.isRunning() && this.canRotation(rotation2)) {
                     double value = Math.abs(iceFillPathState3.resolvePosition(player.position()));
                     if (value + 0.02 < this.threshold) {
                        this.threshold = value;
                        this.lastTimestamp = System.nanoTime();
                     }

                     boolean matched2 = iceFillPathState3.canPlayerPhysicsSimulator(IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE));
                     boolean matched3 = iceFillPathState3.shouldPathStateNow() && matched2;
                     boolean matched4 = this.currentCounter == this.primaryCounter
                        && player.onGround()
                        && player.getY() >= (double)((BlockPos)this.items.get(this.primaryCounter)).getY() + 0.95;
                     if (matched4
                        && (matched3 || value <= 0.18)
                        && player.getDeltaMovement().horizontalDistance() < 0.025
                        && IceFillPathState.canIceFillPathState(
                           iceFillPathState3, IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE), this.currentCounter, false, 4, null
                        )
                        && matched2) {
                        if (!this.cachedActive && this.primaryCounter == CollectionsKt.getLastIndex(this.items) - 1) {
                           label197: {
                              IceFillSolverFeature.Board board4 = ((IceFillSolverFeature.IceGridCoord)IceFillSolverFeature.getITEMS().get(this.counter))
                                 .getBoard();
                              if (board4 != null) {
                                 Set filled = board4.getFilled();
                                 if (filled != null) {
                                    flag = filled.containsAll(CollectionsKt.dropLast(this.items, 1));
                                    break label197;
                                 }
                              }

                              flag = false;
                           }

                           if (!flag) {
                              IceFillSolverFeature.MovementGait.COAST.updateMovementGait();
                              this.simPlayerState = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
                              return;
                           }
                        }

                        this.updateFillMovementNow();
                        if (IceFillSolverFeature.getIceFillMovementController() == this) {
                           IceFillSolverFeature.MovementGait.COAST.updateMovementGait();
                        }

                        this.simPlayerState = IceFillSolverFeature.getIceFillMovementController() == this ? IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE) : null;
                     } else {
                        this.previousActive = false;
                        IceFillSolverFeature.MovementGait movementGait3 = iceFillPathState3.resolveMovementGaitAlt(this.currentCounter);
                        if (movementGait3 == null) {
                           IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "No safe movement along the ice route");
                        } else {
                           IceFillSolverFeature.MovementGait movementGait4 = movementGait3;
                           movementGait4.updateMovementGait();
                           this.simPlayerState = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
                        }
                     }
                  } else if (IceFillPathState.canIceFillPathState(
                     iceFillPathState3, IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE), this.currentCounter, false, false, 8, null
                  )) {
                     handleIceFillMovementController(this, iceFillPathState3.getThreshold(), 0.0F, 2, null);
                     IceFillSolverFeature.MovementGait.COAST.updateMovementGait();
                     this.simPlayerState = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
                  } else if (RotationController.INSTANCE.isRunning()) {
                     IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "Too much momentum to turn safely");
                  } else {
                     IceFillSolverFeature.MovementGait movementGait5 = iceFillPathState3.resolveMovementGaitNow(this.currentCounter);
                     if (movementGait5 == null) {
                        IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "Cannot safely brake before the turn");
                     } else {
                        IceFillSolverFeature.MovementGait movementGait6 = movementGait5;
                        movementGait6.updateMovementGait();
                        this.simPlayerState = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
                     }
                  }
               } else {
                  IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "You left the Ice Fill route");
               }
            }
         } else {
            IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "Your movement was interrupted");
         }
      }

      private Rotation resolveRotation() {
         BlockPos pos = (BlockPos)this.items.get(this.iceStepHistory.getSentAt());
         BlockPos pos2 = (BlockPos)this.items.get(this.iceStepHistory.getSentAt() + 1);
         return new Rotation(
            pos2.getX() > pos.getX() ? -90.0F : (pos2.getX() < pos.getX() ? 90.0F : (pos2.getZ() < pos.getZ() ? 180.0F : 0.0F)), 55.0F
         );
      }

      public static void handleIceFillMovementController(IceFillMovementController iceFillMovementController2, float floatVal, float floatVal2, int idx, Object obj) {
         if ((idx & 2) != 0) {
            floatVal2 = 90.0F;
         }

         iceFillMovementController2.handleFillMovement(floatVal, floatVal2);
      }

      public final void updateFillMovementActive() {
         if (this.active
            && !this.cachedActive
            && this.previousActive
            && this.iceStepHistory
               .hasStepHistory(
                  this.primaryCounter,
                  MinecraftAccessor.getPlayer().tickCount,
                  this.primaryActive,
                  IceFillSolverFeature.resolveAmountNow(IceFillSolverFeature.INSTANCE).intValue()
               )) {
            if (!DungeonSwapQueue.INSTANCE.isEntry()
               && !HotbarSwapManager.INSTANCE.isState()
               && !MinecraftAccessor.getInstance().gameMode.isDestroying()
               && !MinecraftAccessor.getPlayer().isHandsBusy()) {
               String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
               Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
               if (intVal != null) {
                  int idx = intVal;
                  if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
                     this.secondaryActive = true;
                     DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, idx, null, 2, null);
                  } else if (!MovementController.INSTANCE.isMovementLocked() && !MinecraftAccessor.getPlayer().isShiftKeyDown()) {
                     Rotation rotation2 = this.resolveRotation();
                     if (this.currentActive || !RotationController.INSTANCE.isRunning() && this.canRotation(rotation2)) {
                        Integer intVal2 = SkyBlockItemUtils.resolveCount(MinecraftAccessor.getPlayer().getInventory().getItem(idx), true);
                        if (intVal2 != null) {
                           int index = intVal2;
                           if (ActionBarStatsParser.INSTANCE.getCountPrimary() >= index + this.iceStepHistory.getStepHistory()) {
                              IceFillSolverFeature.MovementGait.COAST.updateMovementGait();
                              this.previousActive = false;
                              this.iceStepHistory.handleStepHistory(MinecraftAccessor.getPlayer().tickCount, System.nanoTime(), index);
                              if (this.currentActive) {
                                 ((MixinMultiPlayerGameMode)MinecraftAccessor.getInstance().gameMode).invokeEnsureHasSentCarriedItem();
                                 BlockPredictionHelper.sendPredictedAction(MinecraftAccessor.getLevel(), ((PredictiveAction) arg -> IceFillMovementController.resolvePacket(rotation2, arg)));
                              } else {
                                 InputController.INSTANCE.rightClick();
                              }
                           } else if (this.iceStepHistory.findBestStepHistory() == null) {
                              IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "Not enough mana for the next AOTV hop");
                           }
                        } else {
                           IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "Could not read AOTV mana cost");
                        }
                     }
                  }
               } else {
                  IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "No AOTV or AOTE in your hotbar");
               }
            }
         }
      }

      private boolean canPosition(Vec3 vec, int idx) {
         BlockPos pos = (BlockPos)this.items.get(idx);
         return Math.abs(vec.x - (double)pos.getX() - 0.5) <= 0.12
            && Math.abs(vec.z - (double)pos.getZ() - 0.5) <= 0.12
            && Math.abs(vec.y - (double)pos.getY() - 1.0) <= 0.12;
      }

      private void handleFillMovement(float floatVal, float floatVal2) {
         Rotation rotation2 = new Rotation(floatVal, floatVal2);
         if (!Objects.equals(this.rotation, rotation2) || !RotationController.INSTANCE.isRunning() && !this.targetActive) {
            if (RotationController.INSTANCE.isRunning() && !this.latestActive) {
               return;
            }

            this.latestActive = true;
            this.rotation = rotation2;
            this.targetActive = false;
            RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               new ExactAim(rotation2),
               new AimSettings(0.2, false, false, null, null, ((Runnable) () -> IceFillMovementController.handleIceFillMovementController(this, rotation2)), 26, null),
               false,
               4,
               null
            );
         }
      }

      public final void updateFillMovementNext() {
         if (this.simPlayerState != null) {
            PlayerPhysicsSimulator simPlayerState2 = this.simPlayerState;
            this.simPlayerState = null;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            simPlayerState2.setFactor(player.getYRot());
            simPlayerState2.setPrimaryFactor(player.getXRot());
            simPlayerState2.setSecondaryFactor(player.input.getMoveVector().y);
            simPlayerState2.setAlternateFactor(player.input.getMoveVector().x);
            simPlayerState2.setInternalEnabled(player.isSprinting());
            simPlayerState2.setExtendedEnabled(player.input.keyPresses.jump());
            simPlayerState2.setDirectEnabled(player.input.keyPresses.shift());
            simPlayerState2.processTargetExtended();
            if (simPlayerState2.getPosition().distanceTo(player.position()) > 0.12 || simPlayerState2.getSecondaryPosition().subtract(player.getDeltaMovement()).length() > 0.08) {
               IceFillSolverFeature.handleIceFillSolverFeature(IceFillSolverFeature.INSTANCE, "You were moved unexpectedly");
            }
         }
      }
   }
