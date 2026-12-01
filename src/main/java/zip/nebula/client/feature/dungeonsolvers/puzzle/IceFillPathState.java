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

public final class IceFillPathState {
      public final List items;
      public final int counter;
      public final int activeCounter;
      public final int currentCounter;
      public final boolean active;
      public final boolean currentActive;
      public final float threshold;
      public final BlockPos targetPos;
      public List activeItems;

      public IceFillPathState(List items2, int counter2, int activeCounter2, int currentCounter2, boolean active2, boolean currentActive2) {
         super();
         this.items = items2;
         this.counter = counter2;
         this.activeCounter = activeCounter2;
         this.currentCounter = currentCounter2;
         this.active = active2;
         this.currentActive = currentActive2;
         this.threshold = this.activeCounter > 0 ? -90.0F : (this.activeCounter < 0 ? 90.0F : (this.currentCounter < 0 ? 180.0F : 0.0F));
         this.targetPos = (BlockPos)this.items.get(this.counter);
         this.activeItems = CollectionsKt.emptyList();
      }

      public IceFillPathState(List list, int idx, int index, int offset, boolean flag, boolean flag2, int step, DefaultConstructorMarker defaultMarker) {
         if ((step & 32) != 0) {
            flag2 = false;
         }

         this(list, idx, index, offset, flag, flag2);
      }

      public final float getThreshold() {
         return this.threshold;
      }

      public final boolean shouldPathState() {
         return this.counter < CollectionsKt.getLastIndex(this.items)
            && (
               ((BlockPos)this.items.get(this.counter + 1)).getX() - this.targetPos.getX() != this.activeCounter
                  || ((BlockPos)this.items.get(this.counter + 1)).getZ() - this.targetPos.getZ() != this.currentCounter
            );
      }

      public final boolean shouldPathStateNow() {
         return !this.active
            && !WorldUtils.getLoadedBlockState(this.targetPos.offset(this.activeCounter, 1, this.currentCounter))
               .getCollisionShape(MinecraftAccessor.getLevel(), this.targetPos.offset(this.activeCounter, 1, this.currentCounter))
               .isEmpty();
      }

      public final boolean canPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
         if (this.shouldPathState() && !this.active) {
            BlockPos pos = (BlockPos)this.items.get(this.counter + 1);
            int idx = pos.getX() - this.targetPos.getX();
            int index = pos.getZ() - this.targetPos.getZ();
            AABB bounds = MinecraftAccessor.getPlayer().getDimensions(Pose.STANDING).makeBoundingBox(playerPhysicsSimulator.getPosition());
            if (this.counter + 1 == CollectionsKt.getLastIndex(this.items)) {
               return this.activeCounter > 0
                  ? bounds.maxX <= (double)this.targetPos.getX() + 1.0 + 1.0E-7
                  : (
                     this.activeCounter < 0
                        ? bounds.minX >= (double)this.targetPos.getX() - 1.0E-7
                        : (this.currentCounter > 0 ? bounds.maxZ <= (double)this.targetPos.getZ() + 1.0 + 1.0E-7 : bounds.minZ >= (double)this.targetPos.getZ() - 1.0E-7)
                  );
            } else {
               int index2 = this.counter + 1;

               while (
                  index2 < CollectionsKt.getLastIndex(this.items) - 1
                     && ((BlockPos)this.items.get(index2 + 1)).getX() - ((BlockPos)this.items.get(index2)).getX() == idx
                     && ((BlockPos)this.items.get(index2 + 1)).getZ() - ((BlockPos)this.items.get(index2)).getZ() == index
               ) {
                  index2++;
               }

               BlockPos pos2 = (BlockPos)this.items.get(index2);
               AABB bounds2 = bounds.expandTowards(
                     idx == 0 ? 0.0 : (double)pos2.getX() + 0.5 - playerPhysicsSimulator.getPosition().x,
                     0.0,
                     index == 0 ? 0.0 : (double)pos2.getZ() + 0.5 - playerPhysicsSimulator.getPosition().z
                  )
                  .deflate(1.0E-7);
               return MinecraftAccessor.getLevel().noCollision(MinecraftAccessor.getPlayer(), bounds2);
            }
         } else {
            return true;
         }
      }

      public final double resolvePosition(Vec3 vec) {
         return ((double)this.targetPos.getX() + 0.5 - vec.x) * (double)this.activeCounter + ((double)this.targetPos.getZ() + 0.5 - vec.z) * (double)this.currentCounter;
      }

      private double resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
         return playerPhysicsSimulator.getSecondaryPosition().x * (double)this.activeCounter + playerPhysicsSimulator.getSecondaryPosition().z * (double)this.currentCounter;
      }

      private boolean isPosition(Vec3 vec, BlockPos pos) {
         return (int)Math.floor(vec.x) == pos.getX() && (int)Math.floor(vec.z) == pos.getZ();
      }

      public final Integer resolvePosition(Vec3 vec, Vec3 vec2, int idx) {
         if (!this.active && Math.abs(vec2.y - (double)this.targetPos.getY() - 1.0) > 0.1) {
            return null;
         } else if (!this.active
            || !(vec2.y < (double)((BlockPos)CollectionsKt.first(this.items)).getY() + 0.95) && !(vec2.y > (double)this.targetPos.getY() + 1.1)) {
            int index = idx;
            int index2 = RangesKt.coerceAtLeast((int)Math.ceil(vec.distanceTo(vec2) / 0.08), 1);
            if (index2 > 100) {
               return null;
            } else {
               int index3 = 1;
               for (; index3 <= index2; index3++) {
                     Vec3 vec3 = vec.lerp(vec2, (double)index3 / (double)index2);
                     if (!this.isPosition(vec3, (BlockPos)this.items.get(index))) {
                        if (index >= this.counter || !this.isPosition(vec3, (BlockPos)this.items.get(index + 1))) {
                           return null;
                        }

                        index++;
                     }

                                    }

               Integer intVal = index;
               int index4 = intVal.intValue();
               return index4 - idx <= 1 ? intVal : null;
            }
         } else {
            return null;
         }
      }

      private Integer resolvePositionNow(Vec3 vec, Vec3 vec2, int idx) {
         return !this.canPosition(vec, vec2) ? null : this.resolvePosition(vec, vec2, idx);
      }

      private boolean canPosition(Vec3 vec, Vec3 vec2) {
         double value = vec2.x - vec.x;
         double value2 = vec2.z - vec.z;
         double value3 = IceFillSolverFeature.resolveAmount(IceFillSolverFeature.INSTANCE).doubleValue();
         return value * value + value2 * value2 <= value3 * value3;
      }

      private IceFillSolverFeature.MovementGait resolveMovementGait(PlayerPhysicsSimulator playerPhysicsSimulator) {
         IceFillSolverFeature.MovementGait[] movementGaits = new IceFillSolverFeature.MovementGait[]{
            IceFillSolverFeature.MovementGait.SPRINT, IceFillSolverFeature.MovementGait.WALK, IceFillSolverFeature.MovementGait.SNEAK_WALK, IceFillSolverFeature.MovementGait.COAST, null
         };
         movementGaits[4] = IceFillSolverFeature.MovementGait.BACK;

         for (IceFillSolverFeature.MovementGait movementGait : CollectionsKt.listOf(movementGaits)) {
            if (!IceFillSolverFeature.canIceFillSolverFeature(IceFillSolverFeature.INSTANCE) || !movementGait.isActive()) {
               PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
               movementGait.setPlayerPhysicsSimulator(positionPrimary);
               if (this.canPosition(playerPhysicsSimulator.getPosition(), positionPrimary.getPosition())) {
                  return movementGait;
               }
            }
         }

         return null;
      }

      public final boolean canPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, boolean flag, boolean flag2) {
         int index = 0;
         index = idx;
         byte sizeDp = 60;

         for (int i = 0; i < sizeDp; i++) {
            Vec3 position = playerPhysicsSimulator.getPosition();
            (flag2 ? IceFillSolverFeature.MovementGait.SNEAK_COAST : IceFillSolverFeature.MovementGait.COAST).setPlayerPhysicsSimulator(playerPhysicsSimulator);
            Integer intVal = this.resolvePositionNow(position, playerPhysicsSimulator.getPosition(), index);
            if (intVal == null) {
               return false;
            }

            index = intVal;
            if (flag && index != idx) {
               return false;
            }
         }

         return true;
      }

      public static boolean canIceFillPathState(IceFillPathState iceFillPathState, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, boolean flag, boolean flag2, int index, Object obj) {
         if ((index & 8) != 0) {
            flag2 = false;
         }

         return iceFillPathState.canPlayerPhysicsSimulator(playerPhysicsSimulator, idx, flag, flag2);
      }

      public final boolean canPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, boolean flag) {
         return this.canPlayerPhysicsSimulator(playerPhysicsSimulator, idx, true, flag) && (!this.currentActive || Math.abs(this.resolvePosition(playerPhysicsSimulator.getPosition())) <= 0.18);
      }

      public static boolean canIceFillPathState(IceFillPathState iceFillPathState, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, boolean flag, int index, Object obj) {
         if ((index & 4) != 0) {
            flag = false;
         }

         return iceFillPathState.canPlayerPhysicsSimulator(playerPhysicsSimulator, idx, flag);
      }

      public final IceFillSolverFeature.MovementGait resolveMovementGaitAlt(int idx) {
         if (idx == this.counter
            && Math.abs(this.resolvePosition(MinecraftAccessor.getPlayer().position())) <= 0.18
            && MinecraftAccessor.getPlayer().getDeltaMovement().horizontalDistance() < 0.035
            && canIceFillPathState(this, IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE), idx, false, 4, null)
            && this.canPlayerPhysicsSimulator(IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE))) {
            return IceFillSolverFeature.MovementGait.COAST;
         } else {
            if (this.shouldPathStateNow()) {
               PlayerPhysicsSimulator playerPhysicsSimulator = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
               playerPhysicsSimulator.setFactor(this.threshold);
               PlayerPhysicsSimulator playerPhysicsSimulator2 = playerPhysicsSimulator;
               int index = idx;
               IceFillSolverFeature.MovementGait movementGait = null;

               for (int i = 0; i < 60; i++) {
                  Vec3 position = playerPhysicsSimulator2.getPosition();
                  IceFillSolverFeature.MovementGait movementGait2 = this.resolveMovementGait(playerPhysicsSimulator2);
                  if (movementGait2 == null) {
                     break;
                  }

                  IceFillSolverFeature.MovementGait movementGait3 = movementGait2;
                  if (movementGait == null) {
                     movementGait = movementGait3;
                  }

                  movementGait3.setPlayerPhysicsSimulator(playerPhysicsSimulator2);
                  Integer intVal = this.resolvePositionNow(position, playerPhysicsSimulator2.getPosition(), index);
                  if (intVal == null) {
                     break;
                  }

                  index = intVal;
                  if (index == this.counter && playerPhysicsSimulator2.isPrimaryEnabled() && Math.abs(this.resolvePlayerPhysicsSimulator(playerPhysicsSimulator2)) < 0.003) {
                     PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator2.getPositionPrimary();
                     if (this.canPlayerPhysicsSimulator(playerPhysicsSimulator2) && canIceFillPathState(this, positionPrimary, index, true, false, 8, null) && this.canPlayerPhysicsSimulator(positionPrimary)) {
                        return movementGait;
                     }
                     break;
                  }
               }
            }

            ObjectRef objectRef;
            DoubleRef doubleRef;
            objectRef = new ObjectRef();
            objectRef.element = CollectionsKt.emptyList();
            doubleRef = new DoubleRef();
            doubleRef.element = Double.POSITIVE_INFINITY;
            label237:
            if (!this.activeItems.isEmpty()) {
               if (IceFillSolverFeature.canIceFillSolverFeature(IceFillSolverFeature.INSTANCE)) {
                  Iterable activeItems2 = this.activeItems;
                  boolean flag;
                  if (activeItems2 instanceof Collection && ((Collection)activeItems2).isEmpty()) {
                     flag = true;
                  } else {
                     Iterator it = activeItems2.iterator();

                     flag = true;
                     while (it.hasNext()) {

                        Object obj = it.next();
                        IceFillSolverFeature.MovementGait movementGait4 = (IceFillSolverFeature.MovementGait)obj;
                        if (movementGait4.isActive()) {
                           flag = false;
                           break;
                        }
                     }
                  }

                  if (!flag) {
                     break label237;
                  }
               }

               PlayerPhysicsSimulator playerPhysicsSimulator3 = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
               playerPhysicsSimulator3.setFactor(this.threshold);
               PlayerPhysicsSimulator playerPhysicsSimulator4 = playerPhysicsSimulator3;
               int index2 = idx;
               boolean matched = true;

               for (IceFillSolverFeature.MovementGait movementGait5 : ((Iterable<IceFillSolverFeature.MovementGait>)(this.activeItems))) {
                  Vec3 position2 = playerPhysicsSimulator4.getPosition();
                  movementGait5.setPlayerPhysicsSimulator(playerPhysicsSimulator4);
                  Integer intVal2 = this.resolvePositionNow(position2, playerPhysicsSimulator4.getPosition(), index2);
                  if (intVal2 == null) {
                     matched = false;
                     break;
                  }

                  index2 = intVal2;
               }

               if (matched) {
                  handleIceFillPathState(this, doubleRef, objectRef, playerPhysicsSimulator4, index2, CollectionsKt.toMutableList(this.activeItems));
               }
            }

            PlayerPhysicsSimulator playerPhysicsSimulator5 = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
            int index3 = 0;
            playerPhysicsSimulator5.setFactor(this.threshold);
            PlayerPhysicsSimulator playerPhysicsSimulator6 = playerPhysicsSimulator5;

            for (IceFillSolverFeature.MovementGait movementGait6 : ((Iterable<IceFillSolverFeature.MovementGait>)(IceFillSolverFeature.MovementGait.getEntries()))) {
               if (!IceFillSolverFeature.canIceFillSolverFeature(IceFillSolverFeature.INSTANCE) || !movementGait6.isActive()) {
                  index3 = movementGait6.getThreshold() < 0.0F ? 8 : 32;
                  PlayerPhysicsSimulator positionPrimary2 = playerPhysicsSimulator6.getPositionPrimary();
                  int index4 = idx;
                  List list = new ArrayList();
                  int index5 = 1;
                  for (; index5 <= index3; index5++) {
                        Vec3 position3 = positionPrimary2.getPosition();
                        IceFillSolverFeature.MovementGait movementGait7;
                        if (movementGait6 == IceFillSolverFeature.MovementGait.SPRINT
                           || IceFillSolverFeature.canIceFillSolverFeature(IceFillSolverFeature.INSTANCE) && movementGait6 == IceFillSolverFeature.MovementGait.WALK) {
                           movementGait7 = this.resolveMovementGait(positionPrimary2);
                           if (movementGait7 == null) {
                              break;
                           }
                        } else {
                           movementGait7 = movementGait6;
                        }

                        IceFillSolverFeature.MovementGait movementGait8 = movementGait7;
                        movementGait8.setPlayerPhysicsSimulator(positionPrimary2);
                        Integer intVal3 = this.resolvePositionNow(position3, positionPrimary2.getPosition(), index4);
                        if (intVal3 == null) {
                           break;
                        }

                        index4 = intVal3;
                        list.add(movementGait8);
                        handleIceFillPathState(this, doubleRef, objectRef, positionPrimary2.getPositionPrimary(), index4, CollectionsKt.toMutableList(list));

                        for (int j = 0; j < 3; j++) {
                           PlayerPhysicsSimulator positionPrimary3 = positionPrimary2.getPositionPrimary();
                           int index6 = index4;
                           boolean matched2 = false;
                           matched2 = true;
                           List list2 = CollectionsKt.toMutableList(list);

                           for (int k = 0; k < 60; k++) {
                              double value = this.resolvePlayerPhysicsSimulator(positionPrimary3);
                              if (Math.abs(value) < 0.003) {
                                 break;
                              }

                              IceFillSolverFeature.MovementGait movementGait9 = value > 0.0 ? IceFillSolverFeature.MovementGait.BACK : IceFillSolverFeature.MovementGait.WALK;

                              IceFillSolverFeature.MovementGait movementGait10 = switch (j) {
                                 case 0 -> movementGait9;
                                 case 1 -> movementGait9.getMovementGait();
                                 default -> {
                                    PlayerPhysicsSimulator positionPrimary4 = positionPrimary3.getPositionPrimary();
                                    movementGait9.setPlayerPhysicsSimulator(positionPrimary4);
                                    yield !(value * this.resolvePlayerPhysicsSimulator(positionPrimary4) <= 0.0) && !(Math.abs(this.resolvePlayerPhysicsSimulator(positionPrimary4)) < 0.035)
                                       ? movementGait9
                                       : movementGait9.getMovementGait();
                                 }
                              };
                              Vec3 position4 = positionPrimary3.getPosition();
                              movementGait10.setPlayerPhysicsSimulator(positionPrimary3);
                              list2.add(movementGait10);
                              Integer intVal4 = this.resolvePositionNow(position4, positionPrimary3.getPosition(), index6);
                              if (intVal4 == null) {
                                 matched2 = false;
                                 break;
                              }

                              index6 = intVal4;
                              if (value * this.resolvePlayerPhysicsSimulator(positionPrimary3) <= 0.0) {
                                 break;
                              }
                           }

                           if (matched2) {
                              handleIceFillPathState(this, doubleRef, objectRef, positionPrimary3, index6, list2);
                           }
                        }

                                          }
               }
            }

            this.activeItems = CollectionsKt.drop((Iterable)objectRef.element, 1);
            return (IceFillSolverFeature.MovementGait)CollectionsKt.firstOrNull((List)objectRef.element);
         }
      }

      public final IceFillSolverFeature.MovementGait resolveMovementGaitNow(int idx) {
         IceFillSolverFeature.MovementGait movementGait = null;
         double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
         IceFillSolverFeature.MovementGait[] movementGaits = new IceFillSolverFeature.MovementGait[]{
            IceFillSolverFeature.MovementGait.BACK, IceFillSolverFeature.MovementGait.WALK, IceFillSolverFeature.MovementGait.SNEAK_BACK, IceFillSolverFeature.MovementGait.SNEAK_WALK
         };

         for (IceFillSolverFeature.MovementGait movementGait2 : CollectionsKt.listOf(movementGaits)) {
            PlayerPhysicsSimulator playerPhysicsSimulator = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
            int index = idx;
            Vec3 secondaryPosition = playerPhysicsSimulator.getSecondaryPosition();

            for (int i = 0; i < 60; i++) {
               Vec3 position = playerPhysicsSimulator.getPosition();
               movementGait2.setPlayerPhysicsSimulator(playerPhysicsSimulator);
               Integer intVal = this.resolvePositionNow(position, playerPhysicsSimulator.getPosition(), index);
               if (intVal == null) {
                  break;
               }

               index = intVal;
               double horizDist = playerPhysicsSimulator.getSecondaryPosition().horizontalDistance();
               if (horizDist < 0.035 && horizDist < POSITIVE_INFINITY) {
                  PlayerPhysicsSimulator playerPhysicsSimulator2 = IceFillSolverFeature.resolveSimPlayerState(IceFillSolverFeature.INSTANCE);
                  int index2 = i + 1;

                  for (int j = 0; j < index2; j++) {
                     movementGait2.setPlayerPhysicsSimulator(playerPhysicsSimulator2);
                  }

                  if (this.canPlayerPhysicsSimulator(playerPhysicsSimulator2, index, true, movementGait2.isCurrentActive())) {
                     movementGait = movementGait2;
                     POSITIVE_INFINITY = horizDist;
                  }
               }

               if (playerPhysicsSimulator.getSecondaryPosition().x * secondaryPosition.x + playerPhysicsSimulator.getSecondaryPosition().z * secondaryPosition.z <= 0.0) {
                  break;
               }
            }
         }

         return movementGait;
      }

      private static final void handleIceFillPathState(IceFillPathState iceFillPathState, DoubleRef doubleRef, ObjectRef objectRef, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, List list) {
         int index = idx;
         IceFillSolverFeature.MovementGait movementGait = ((IceFillSolverFeature.MovementGait)CollectionsKt.last(list)).isCurrentActive()
            ? IceFillSolverFeature.MovementGait.SNEAK_COAST
            : IceFillSolverFeature.MovementGait.COAST;

         for (int i = 0; i < 60 && !(playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() < 0.025); i++) {
            Vec3 position = playerPhysicsSimulator.getPosition();
            movementGait.setPlayerPhysicsSimulator(playerPhysicsSimulator);
            Integer intVal = iceFillPathState.resolvePositionNow(position, playerPhysicsSimulator.getPosition(), index);
            if (intVal == null) {
               return;
            }

            index = intVal;
            list.add(movementGait);
         }

         if (!(playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() >= 0.025)) {
            if (index != iceFillPathState.counter || iceFillPathState.canPlayerPhysicsSimulator(playerPhysicsSimulator)) {
               double value = Math.abs(iceFillPathState.resolvePosition(playerPhysicsSimulator.getPosition()));
               double value2 = index == iceFillPathState.counter && value <= 0.18
                  ? (double)list.size() * 0.02 + value * 0.5 + playerPhysicsSimulator.getSecondaryPosition().horizontalDistance()
                  : (double)10 + value * (double)4 + (double)list.size() * 0.002;
               if (!(value2 >= doubleRef.element) && iceFillPathState.canPlayerPhysicsSimulator(playerPhysicsSimulator, index, movementGait.isCurrentActive()) && (index != iceFillPathState.counter || iceFillPathState.canPlayerPhysicsSimulator(playerPhysicsSimulator))) {
                  doubleRef.element = value2;
                  objectRef.element = CollectionsKt.toList(list);
               }
            }
         }
      }
   
      public IceFillPathState(java.util.List list, int idx, int index, int offset, boolean flag) {
         this(list, idx, index, offset, flag, false, 32, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
