package zip.nebula.client.util.pathfinding.aotv;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.core.RotationTargetKind;
import zip.nebula.client.util.rotation.core.RotationTimingCalculator;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpAimHelper;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTarget;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;
import zip.nebula.client.util.pathfinding.search.PathSearchExecutor;
public final class AotvChainExecutor extends SubTaskBase {
   public static final AotvChainExecutor INSTANCE = new AotvChainExecutor();
   public static final double[] factorArray;
   public static final double THRESHOLD = Math.cos(Math.toRadians(90.0));
   public static List items = CollectionsKt.emptyList();
   public static AotvChainExecutor.Settings settings;
   public static int selectedIndex = -1;
   public static int counter;
   public static final ArrayDeque queue = new ArrayDeque();
   public static List activeItems = CollectionsKt.emptyList();
   public static double[] activeFactorArray = new double[0];
   public static double threshold;
   public static int activeCounter;
   public static RotationHandle rotationHandle;
   public static Rotation rotation;
   public static Vec3 targetPosition;
   public static boolean active;
   public static Vec3 activeTargetPosition;
   public static boolean currentActive;
   public static boolean primaryActive;
   public static boolean secondaryActive;
   public static String flightToTurnOn = "";
   public static int currentCounter;
   public static Vec3 currentTargetPosition;
   public static Double factor;
   public static int primaryCounter;
   public static int secondaryCounter;
   public static int cachedCounter;
   public static int nextCounter;
   public static long lastTimestamp;
   public static boolean cachedActive;
   public static long activeLastTimestamp = -1L;
   public static EtherwarpTarget etherwarpTarget;
   public static Vec3 primaryTargetPosition;
   public static boolean nextActive;
   public static boolean pendingActive;
   public static Pair pairValue;
   public static AotvChainExecutor.SimulatedChainStep simulatedChainStep;
   public static Rotation activeRotation;
   public static Rotation currentRotation;
   public static int activeSelectedIndex = -1;
   public static Vec3 secondaryTargetPosition;
   public static String label = "";
   public static final Function1 handlerCallback = rotation -> AotvChainExecutor.hasRotation((Rotation) rotation);

   private boolean canPosition(Vec3 vec, Rotation rotation2, int idx) {
      Vec3 position = rotation2.getPosition();
      Vec3 vec2 = Math.abs(position.x) + Math.abs(position.z) < 1.0E-6 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(-position.z, 0.0, position.x).normalize();
      Vec3 vec3 = new Vec3(vec2.z * position.y, vec2.x * position.z - vec2.z * position.x, -vec2.x * position.y).normalize();
      Vec3[] vecs = new Vec3[]{vec2, vec2.scale(-1.0), vec3, vec3.scale(-1.0)};
      Iterable iterable = CollectionsKt.listOf(vecs);
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = true;
      } else {
         for (Object item : iterable) {
            Vec3 vec4 = (Vec3)item;
            AotvLanding aotvLanding = NativePathfinderBridge.INSTANCE.raycastTeleport(vec.add(vec4.scale(0.3)), 1.62, rotation2, idx);
            if (!(aotvLanding != null) || (!aotvLanding.isFull())) {
               return false;
            }
         }

         flag = true;
      }

      return flag;
   }

   @Override
   public void stopTask() {
      if (HotbarSlotStack.INSTANCE.isText("plan-aotv")) {
         HotbarSlotStack.INSTANCE.processCount(selectedIndex, "plan-aotv");
      }

      if (this.isRunning()) {
         this.setRunning(false);
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null);
         if ((settings != null) && (settings.isFly())) {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 111, null);
         }

         if (rotationHandle != null) {
            rotationHandle.processTarget();
         }

         rotationHandle = null;
         items = CollectionsKt.emptyList();
         settings = null;
         queue.clear();
         super.stopTask();
      }
   }

   private boolean hasLocalPlayer(LocalPlayer player) {
      EtherwarpTarget etherwarpTarget2 = null;
      if (settings != null) {
         BlockPos warpAfter = settings.getWarpAfter();
         if (warpAfter != null) {
            BlockPos pos = warpAfter;
            Vec3 vec = EtherwarpAimHelper.INSTANCE.collectPositionNow(player);
            if (primaryTargetPosition != null) {
               Vec3 vec2 = primaryTargetPosition;
               if (vec2.distanceTo(vec) < 0.25) {
                  return nextActive;
               }
            }

            label40: {
               if (etherwarpTarget != null) {
                  EtherwarpTarget etherwarpTarget3 = etherwarpTarget;
                  etherwarpTarget2 = Objects.equals(etherwarpTarget3.getTargetPos(), pos) ? etherwarpTarget3 : null;
                  if (etherwarpTarget2 != null) {
                     break label40;
                  }
               }

               EtherwarpTarget etherwarpTarget4 = new EtherwarpTarget(pos);
               etherwarpTarget = etherwarpTarget4;
               etherwarpTarget2 = etherwarpTarget4;
            }

            EtherwarpTarget etherwarpTarget5 = etherwarpTarget2;
            primaryTargetPosition = vec;
            nextActive = etherwarpTarget5.resolveRotation(vec) != null;
            return nextActive;
         }
      }

      return false;
   }

   private Vec3 resolvePosition(double doubleVal) {
      int idx = 0;

      for (int i = activeItems.size() - 1; idx < i; idx++) {
         if (!(doubleVal > activeFactorArray[idx + 1]) || idx >= activeItems.size() - 2) {
            Vec3 vec = ((Vec3)activeItems.get(idx + 1)).subtract((Vec3)activeItems.get(idx));
            return vec.length() < 0.001 ? null : vec.normalize();
         }
      }

      return null;
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleItems((List)obj, (AotvChainExecutor.Settings)obj2);
   }

   public static final boolean hasRotation(Rotation rotation2) {
      return resolvePosition(INSTANCE, rotation2, null, 2, null) != null;
   }

   public static boolean canAotvChainExecutor(AotvChainExecutor aotvChainExecutor, Vec3 vec, String str, boolean flag, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      return aotvChainExecutor.canPositionAlt(vec, str, flag);
   }

   private Double resolveChainExecutor(int idx) {
      if (settings == null) {
         return null;
      } else {
         AotvChainExecutor.Settings settings2 = settings;
         if (settings2.isLandFirst() && settings2.getWarpAfter() == null && idx == CollectionsKt.getLastIndex(items)) {
            Vec3 feet = ((AotvTeleport)items.get(idx)).getFeet();
            if (pairValue != null) {
               Pair pair = pairValue;
               Vec3 vec = (Vec3)pair.component1();
               Double value = (Double)pair.component2();
               if (Objects.equals(vec, feet)) {
                  return value;
               }
            }

            Double value2 = this.resolvePositionAlt(feet);
            pairValue = TuplesKt.to(feet, value2);
            return value2;
         } else {
            return null;
         }
      }
   }

   private double resolveChainExecutorNow(int idx) {
      if (settings == null) {
         return 1.5;
      } else {
         AotvChainExecutor.Settings settings2 = settings;
         boolean flag = !settings2.isExactEnd() && settings2.getWarpAfter() == null && idx == CollectionsKt.getLastIndex(items);
         return flag ? 3.0 : 1.5;
      }
   }

   public final void updateChainExecutor() {
      if (!this.isRunning()) {
         Integer intVal = this.resolveChainExecutorNow();
         if (intVal != null) {
            int idx = intVal;
            selectedIndex = idx;
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "plan-aotv", null, 4, null);
         }
      }
   }

   private Rotation collectRotation(Vec3 vec, double doubleVal, int idx) {
      Vec3 vec2 = vec.add(0.0, 1.62, 0.0);
      if (rotation != null) {
         Rotation rotation2 = rotation;
         if (canPosition(vec, idx, doubleVal, rotation2)) {
            return rotation2;
         }
      }

      double[] doubleVals = factorArray;
      int index = 0;

      for (int i = doubleVals.length; index < i; index++) {
         double value = doubleVals[index];
         double value2 = RangesKt.coerceAtMost(doubleVal + (double)idx * value, this.resolveChainExecutor());
         if (!(value2 - doubleVal < (double)idx * 0.5)) {
            Vec3 vec3 = this.resolvePositionNow(value2).add(0.0, 1.5, 0.0);
            Rotation rotationAlt = Rotation.COMPANION.resolveRotationSecondary(vec3, vec2).getRotationAlt();
            if ((!(value > 1.0) || this.computePosition(vec2, vec3, rotationAlt)) && canPosition(vec, idx, doubleVal, rotationAlt)) {
               rotation = rotationAlt;
               return rotationAlt;
            }
         }
      }

      return null;
   }

   private double resolveChainExecutor() {
      return activeFactorArray[RangesKt.coerceAtLeast(activeItems.size() - 2, 0)];
   }

   private void handleText(String str) {
      Function1 callback = settings != null ? settings.getFailed() : null;
      PathfinderSessionLogger.INSTANCE.applyText("AOTV chain failed: " + str);
      this.stopTask();
      if (callback != null) {
         callback.invoke(str);
      }
   }

   public final boolean canItems(List list, AotvChainExecutor.Settings settings2, Function0 action) {
      if (!this.isRunning() && !list.isEmpty() && (!settings2.isFly() || !PathfindingEngine.INSTANCE.hasPathfindingEngineSafe())) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return false;
         } else {
            LocalPlayer player2 = player;
            if (this.canLocalPlayer(player2) && !player2.isShiftKeyDown() && !MovementController.INSTANCE.isMovementLocked()) {
               Integer intVal = this.resolveChainExecutorNow();
               if (intVal != null) {
                  int idx = intVal;
                  if (player2.getInventory().getSelectedSlot() == idx && HotbarSlotStack.INSTANCE.isCount(idx, "plan-aotv")) {
                     if (System.nanoTime() - lastTimestamp < (long)settings2.getDelayMillis() * 1000000L) {
                        return false;
                     } else {
                        Integer intVal2 = SkyBlockItemUtils.resolveCount(player2.getInventory().getItem(idx), true);
                        int index = intVal2 != null ? intVal2 : 0;
                        if (ActionBarStatsParser.INSTANCE.isCount(index)) {
                           return false;
                        } else {
                           items = list;
                           settings = settings2;
                           selectedIndex = idx;
                           currentCounter = index;
                           this.handleItemsAlt(list, true);
                           Vec3 vec = this.resolvePosition();
                           AotvChainExecutor.ResolvedAotvHop resolvedAotvHop;
                           if (vec != null) {
                              AotvChainExecutor.ResolvedAotvHop resolvedAotvHop2 = INSTANCE.resolvedAotvHop(vec, settings2.getDistance());
                              if (resolvedAotvHop2 != null) {
                                 AotvChainExecutor.ResolvedAotvHop resolvedAotvHop3 = resolvedAotvHop2;
                                 resolvedAotvHop = !INSTANCE.canResolvedAotvHop(resolvedAotvHop3, vec, settings2.getDistance()) ? resolvedAotvHop3 : null;
                              } else {
                                 resolvedAotvHop = null;
                              }
                           } else {
                              resolvedAotvHop = null;
                           }

                           AotvChainExecutor.ResolvedAotvHop resolvedAotvHop4 = resolvedAotvHop;
                           if (vec != null && resolvedAotvHop4 != null) {
                              simulatedChainStep = new AotvChainExecutor.SimulatedChainStep(
                                 vec,
                                 resolvedAotvHop4.getThreshold(),
                                 resolvedAotvHop4.getAotvTeleport(),
                                 resolvedAotvHop4.getRotation() != null,
                                 this.resolveChainExecutorNow(counter),
                                 settings2.getDistance(),
                                 this.resolveChainExecutor(counter)
                              );
                           }

                           if (resolvedAotvHop4 != null && this.resolvePosition(Rotation.COMPANION.getRotationSecondary(), this.resolveRotation(player2)) != null) {
                              String str = "%.2f";
                              Object[] objs = new Object[]{player2.getDeltaMovement().horizontalDistance()};
                              PathfinderSessionLogger.INSTANCE.applyText(
                                 "AOTV chain launched mid-stride from "
                                    + vec
                                    + " at "
                                    + String.format(str, objs)
                                    + " blocks a tick"
                              );
                              action.invoke();
                              MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, false, null, 95, null);
                              this.setRunning(true);
                              this.handleLocalPlayer(player2);
                              return true;
                           } else {
                              items = CollectionsKt.emptyList();
                              settings = null;
                              simulatedChainStep = null;
                              return false;
                           }
                        }
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private Integer resolveChainExecutorNow() {
      String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
      return SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
   }

   private AotvChainExecutor.ResolvedAotvHop resolvedAotvHop(Vec3 vec, int idx) {
      double value = ((Number)this.resolvePairValue(vec).component1()).doubleValue();
      threshold = Math.max(threshold, value);
      Iterable indices = CollectionsKt.getIndices(items);
      Iterator it = indices.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int index = ((Number)item).intValue();
            if (!(activeFactorArray[index + 1] > value + 1.5)) {
               continue;
            }

            obj = item;
            break;
         }

      counter = (Integer)obj != null ? (Integer)obj : CollectionsKt.getLastIndex(items);
      AotvTeleport aotvTeleport = (AotvTeleport)items.get(counter);
      Rotation rotation2 = counter < CollectionsKt.getLastIndex(items) ? this.collectRotation(vec, value, idx) : null;
      obj = rotation2;
      if (rotation2 == null) {
         obj = this.resolveRotation(aotvTeleport, vec, idx, this.resolveChainExecutorNow(counter), this.resolveChainExecutor(counter));
         if (obj == null) {
            return null;
         }
      }

      Rotation rotation3 = (Rotation)obj;
      return new AotvChainExecutor.ResolvedAotvHop(aotvTeleport, value, rotation2, rotation3);
   }

   private boolean canPositionAlt(Vec3 vec, String str, boolean flag) {
      Vec3 vec2 = this.resolvePosition(((Number)this.resolvePairValue(vec).getFirst()).doubleValue());
      if (!this.hasPosition(vec, str, flag)) {
         return false;
      } else if (((settings != null) && (!settings.isExactEnd())) && vec2 != null) {
         AotvTeleport aotvTeleport = (AotvTeleport)CollectionsKt.firstOrNull(items);
         if (aotvTeleport != null) {
            Vec3 feet = aotvTeleport.getFeet();
            if (feet != null) {
               Vec3 vec3 = feet.subtract(vec);
               if (vec3 != null) {
                  Vec3 vec4 = vec3;
                  Vec3 vec5 = vec4.length() > 0.001 ? vec4 : null;
                  if (vec5 != null) {
                     Vec3 vec6 = vec5;
                     if (vec6.normalize().dot(vec2) >= THRESHOLD) {
                        return true;
                     }

                     PathfinderSessionLogger.INSTANCE.applyText("AOTV chain rerouted from " + vec + " would turn back: coming down");
                     secondaryActive = true;
                     return false;
                  }
               }
            }
         }

         return true;
      } else {
         return true;
      }
   }

   private Vec3 resolvePosition() {
      AotvChainExecutor.ChainLaunchState chainLaunchState = (AotvChainExecutor.ChainLaunchState)queue.lastOrNull();
      if (chainLaunchState != null) {
         Vec3 targetPosition2 = chainLaunchState.getTargetPosition();
         if (targetPosition2 != null) {
            return targetPosition2;
         }
      }

      LocalPlayer player = MinecraftAccessor.getPlayer();
      return player != null ? MobHeadTextureUtil.resolveVecForPlayer(player) : null;
   }

   @Override
   public void stopIfRunning() {
      if (this.isRunning() || HotbarSlotStack.INSTANCE.isText("plan-aotv")) {
         this.stopTask();
      }
   }

   private void handlePosition(Vec3 vec, boolean flag) {
      Function2 block;
      int idx;
      boolean matched;
      label62: {
         block = settings != null ? settings.getLanded() : null;
         idx = activeCounter;
         double value = this.resolveChainExecutorNow(CollectionsKt.getLastIndex(items));
         label50:
         if (!flag) {
            if (!active) {
               if (currentTargetPosition != null) {
                  Vec3 vec2 = currentTargetPosition;
                  matched = vec2.distanceTo(vec) <= value + 1.0;
               } else {
                  matched = false;
               }

               if (matched) {
                  break label50;
               }
            }

            matched = false;
            break label62;
         }

         matched = true;
      }

      boolean matched2 = matched;
      int count = items.size();
      String str = matched2 ? "" : ", off the plan";
      int index = count;
      PathfinderSessionLogger.INSTANCE.applyText("AOTV chain done at " + vec + " after " + idx + " of " + index + " teleports" + str);
      this.stopTask();
      if (block != null) {
         block.invoke(idx, matched2);
      }
   }

   private Vec3 resolvePosition(Rotation rotation2, Rotation rotation3) {
      if (simulatedChainStep == null) {
         return null;
      } else {
         AotvChainExecutor.SimulatedChainStep simulatedChainStep2 = simulatedChainStep;
         if (activeSelectedIndex == primaryCounter && Objects.equals(activeRotation, rotation2) && Objects.equals(currentRotation, rotation3)) {
            return secondaryTargetPosition;
         } else {
            activeSelectedIndex = primaryCounter;
            activeRotation = rotation2;
            currentRotation = rotation3;
            secondaryTargetPosition = null;
            if (this.isRotation(rotation2)) {
               label = "a view whose click doesn't use the block it points at";
               return null;
            } else {
               AotvLanding aotvLanding = this.resolveAotvLanding(simulatedChainStep2.getTargetPosition(), rotation3, simulatedChainStep2.getCounter());
               if (aotvLanding == null) {
                  label = "a view the server teleports along";
                  return null;
               } else if (NoTeleportZoneRegistry.INSTANCE.canPosition(aotvLanding.getFeet())) {
                  label = "a view that doesn't land in an area no teleport goes to";
                  return null;
               } else {
                  List list = settings != null ? settings.getBlacklisted() : null;
                  if (list == null) {
                     list = CollectionsKt.emptyList();
                  }

                  Iterable iterable = list;
                  boolean flag;
                  if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                     flag = false;
                  } else {
                     Iterator it = iterable.iterator();

                     flag = false;
                     while (it.hasNext()) {

                        Object obj = it.next();
                        SpatialRegion spatialRegion = (SpatialRegion)obj;
                        if (spatialRegion.containsPoint(aotvLanding.getFeet())) {
                           flag = true;
                           break;
                        }
                     }
                  }

                  if (flag) {
                     label = "a view that doesn't land in a blacklisted area";
                     return null;
                  } else {
                     boolean matched = simulatedChainStep2.isActive()
                        ? aotvLanding.isFull()
                           && this.canPositionExtra(aotvLanding.getFeet(), simulatedChainStep2.getThreshold(), simulatedChainStep2.getCounter())
                           && this.canPosition(simulatedChainStep2.getTargetPosition(), rotation3, simulatedChainStep2.getCounter())
                        : aotvLanding.getFeet().distanceTo(simulatedChainStep2.getAotvTeleport().getFeet()) <= simulatedChainStep2.getActiveThreshold()
                           && this.hasPosition(aotvLanding.getFeet(), simulatedChainStep2.getFactor())
                           && (!aotvLanding.isFull() || this.canPosition(simulatedChainStep2.getTargetPosition(), rotation3, simulatedChainStep2.getCounter()));
                     if (!matched) {
                        label = simulatedChainStep2.isActive() ? "the view to follow the route" : "the view to land on " + simulatedChainStep2.getAotvTeleport().getFeet();
                        return null;
                     } else {
                        secondaryTargetPosition = aotvLanding.getFeet();
                        return aotvLanding.getFeet();
                     }
                  }
               }
            }
         }
      }
   }

   private static final boolean canPosition(Vec3 vec, int idx, AotvTeleport aotvTeleport, double doubleVal, Double doubleVal2, Rotation rotation2) {
      if (INSTANCE.isRotation(rotation2)) {
         return false;
      } else {
         AotvLanding aotvLanding = INSTANCE.resolveAotvLanding(vec, rotation2, idx);
         if (aotvLanding == null) {
            return false;
         } else {
            AotvLanding aotvLanding2 = aotvLanding;
            return aotvLanding2.getFeet().distanceTo(aotvTeleport.getFeet()) <= doubleVal
               && INSTANCE.hasPosition(aotvLanding2.getFeet(), doubleVal2)
               && (!aotvLanding2.isFull() || INSTANCE.canPosition(vec, rotation2, idx));
         }
      }
   }

   private boolean canPositionExtra(Vec3 vec, double doubleVal, int idx) {
      Pair pair = this.resolvePairValue(vec);
      double value = ((Number)pair.component1()).doubleValue();
      double value2 = ((Number)pair.component2()).doubleValue();
      return value2 <= 3.0 && value - doubleVal >= (double)idx * 0.5 && value <= this.resolveChainExecutor() + 1.5;
   }

   private boolean computePosition(Vec3 vec, Vec3 vec2, Rotation rotation2) {
      return RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec, rotation2, vec.distanceTo(vec2), true, false, false, false, null, 240, null)
            .getType()
         == HitResult.Type.MISS;
   }

   public final List getItems() {
      return CollectionsKt.drop(items, counter);
   }

   private boolean isChainExecutor() {
      if (MinecraftAccessor.getInstance().gui.overlay() == null) {
         Screen screen = MinecraftAccessor.getInstance().gui.screen();
         if (screen == null || screen instanceof ChatScreen) {
            MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
            if ((gameMode != null) && (gameMode.isDestroying())) {
               return false;
            }

            InputController.INSTANCE.rightClick();
            return true;
         }
      }

      return false;
   }

   private Double resolvePositionAlt(Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            return null;
         } else {
            ClientLevel level2 = level;
            AABB bounds = player2.getBoundingBox().move(vec.subtract(player2.position()));

            for (int i = 0; i < 49; i++) {
               if (!level2.noCollision(player2, bounds.move(0.0, (double)(-i) - 0.05, 0.0))) {
                  return vec.y - (double)i;
               }
            }

            return null;
         }
      }
   }

   private Rotation resolveRotation(LocalPlayer player) {
      Rotation rotationSecondary = Rotation.COMPANION.getRotationSecondary();
      HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, player.getEyePosition(), rotationSecondary, 0.0, 0.0, null, false, false, null, 252, null);
      return hitResult.getType() == HitResult.Type.BLOCK ? Rotation.COMPANION.getRotationAlt() : rotationSecondary;
   }

   private boolean shouldChainExecutor() {
      return !ActionBarStatsParser.INSTANCE.isCount(currentCounter);
   }

   public void handleItems(List list, AotvChainExecutor.Settings settings2) {
      Integer intVal = null;
      if (this.isRunning()) {
         this.stopTask();
      }

      items = list;
      settings = settings2;
      Integer intVal2 = this.resolveChainExecutorNow();
      if (intVal2 == null) {
         this.handleText("No Aspect of the Void in the hotbar");
      } else {
         label33: {
            selectedIndex = intVal2;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               Inventory inventory = player.getInventory();
               if (inventory != null) {
                  ItemStack itemStack = inventory.getItem(selectedIndex);
                  if (itemStack != null) {
                     intVal2 = SkyBlockItemUtils.resolveCount(itemStack, true);
                     if (intVal2 != null) {
                        intVal = intVal2;
                        break label33;
                     }
                  }
               }
            }

            intVal = 0;
         }

         currentCounter = intVal;
         if (!this.shouldChainExecutor()) {
            this.handleText("Not enough mana");
         } else {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, selectedIndex, "plan-aotv", null, 4, null);
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, false, null, 95, null);
            this.handleItemsAlt(list, false);
            this.setRunning(true);
         }
      }
   }

   private boolean hasPosition(Vec3 vec, Double doubleVal) {
      if (doubleVal != null) {
         Double value = this.resolvePositionAlt(vec);
         boolean flag;
         if (value != null) {
            double value2 = value.doubleValue();
            flag = value2 >= doubleVal - 2.0;
         } else {
            flag = false;
         }

         if (!flag) {
            return false;
         }
      }

      return true;
   }

   private Vec3 resolvePositionNow(double doubleVal) {
      int idx = 0;

      for (int i = activeItems.size() - 1; idx < i; idx++) {
         double value = activeFactorArray[idx + 1];
         if (!(doubleVal > value)) {
            double value2 = value - activeFactorArray[idx];
            double value3 = value2 < 1.0E-9 ? 0.0 : RangesKt.coerceIn((doubleVal - activeFactorArray[idx]) / value2, 0.0, 1.0);
            return ((Vec3)activeItems.get(idx)).add(((Vec3)activeItems.get(idx + 1)).subtract((Vec3)activeItems.get(idx)).scale(value3));
         }
      }

      return (Vec3)CollectionsKt.last(activeItems);
   }

   private boolean hasPosition(Vec3 vec, String str, boolean flag) {
      if (settings != null) {
         Function3 reroute = settings.getReroute();
         if (reroute != null) {
            Function3 content = reroute;
            if (primaryCounter - secondaryCounter >= 2 && cachedCounter < 40) {
               secondaryCounter = primaryCounter;
               int idx = cachedCounter++;
               List list = (List)content.invoke(vec, str, flag);
               if (list != null) {
                  List list2 = list;
                  List list3 = !list2.isEmpty() ? list2 : null;
                  if (list3 != null) {
                     List list4 = list3;
                     items = list4;
                     counter = 0;
                     this.handlePosition(vec);
                     nextCounter = 0;
                     pendingActive = false;
                     return true;
                  }
               }

               return false;
            }

            return false;
         }
      }

      return false;
   }

   private boolean isPosition(Vec3 vec) {
      if (settings == null) {
         return false;
      } else {
         AotvChainExecutor.Settings settings2 = settings;
         if (currentTargetPosition == null) {
            return false;
         } else {
            Vec3 vec2 = currentTargetPosition;
            if (!settings2.isExactEnd() && settings2.getWarpAfter() == null) {
               double value = Math.hypot(vec.x - vec2.x, vec.z - vec2.z);
               double value2 = vec.y - vec2.y;
               boolean flag = vec.distanceTo(settings2.getGoal()) <= vec2.distanceTo(settings2.getGoal()) + 1.0 || value <= 8.0 && value2 >= 0.0 && value2 <= 8.0;
               if (!flag) {
                  return false;
               } else {
                  Double value3 = this.resolvePositionAlt(vec);
                  if (value3 != null) {
                     double value4 = value3;
                     double value5;
                     if (factor != null) {
                        value5 = factor;
                     } else {
                        Double value6 = this.resolvePositionAlt(vec2);
                        if (value6 != null) {
                           Double value7 = value6;
                           double value8 = value7.doubleValue();
                           factor = value8;
                           value6 = value7;
                        } else {
                           value6 = null;
                        }

                        if (value6 == null) {
                           return false;
                        }

                        value5 = value6;
                     }

                     double value9 = value5;
                     return value4 >= value9 - 2.0;
                  } else {
                     return false;
                  }
               }
            } else {
               return false;
            }
         }
      }
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      if (this.isRunning() && !queue.isEmpty()) {
         Packet packet = pre.getPacket();
         if (packet instanceof ClientboundPlayerPositionPacket) {
            ClientboundPlayerPositionPacket clientboundPlayerPositionPacket = (packet instanceof ClientboundPlayerPositionPacket ? (ClientboundPlayerPositionPacket)packet : null);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               Vec3 vec = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(player2), clientboundPlayerPositionPacket.change(), clientboundPlayerPositionPacket.relatives()).position();
               AotvChainExecutor.ChainLaunchState chainLaunchState = (AotvChainExecutor.ChainLaunchState)queue.removeFirst();
               targetPosition = vec;
               nextCounter = 0;
               if (!active && !(vec.distanceTo(chainLaunchState.getTargetPosition()) <= 3.0)) {
                  if (!chainLaunchState.isActive() || !queue.isEmpty() || !(((Number)this.resolvePairValue(vec).getSecond()).doubleValue() <= 3.0)) {
                     PathfinderSessionLogger.INSTANCE.applyText("AOTV landed at " + vec + ", expected " + chainLaunchState.getTargetPosition());
                     active = true;
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public final void onPreAlt(PacketProcessEvent.Pre pre) {
      if (this.isRunning() && !queue.isEmpty()) {
         Packet packet = pre.getPacket();
         if (packet instanceof ClientboundSystemChatPacket) {
            ClientboundSystemChatPacket clientboundSystemChatPacket = (packet instanceof ClientboundSystemChatPacket ? (ClientboundSystemChatPacket)packet : null);
            String text = clientboundSystemChatPacket.content().getString();
            boolean flag = clientboundSystemChatPacket.overlay() && text.contains("NOT ENOUGH MANA");
            boolean matched = clientboundSystemChatPacket.overlay()
               ? text.contains("There are blocks in the way!")
               : Objects.equals(StringsKt.trim(text).toString(), "There are blocks in the way!");
            if (flag || matched) {
               this.findBestChainExecutor();
               if (!flag) {
                  AotvChainExecutor.ChainLaunchState chainLaunchState = (AotvChainExecutor.ChainLaunchState)queue.firstOrNull();
                  if (chainLaunchState != null) {
                     chainLaunchState.setCurrentActive(true);
                  }
               } else if ((AotvChainExecutor.ChainLaunchState)queue.removeFirstOrNull() != null) {
                  PathfinderSessionLogger.INSTANCE.applyText("AOTV teleport refused for mana, " + queue.size() + " still on their way");
                  currentActive = true;
                  nextCounter = 0;
               }
            }
         }
      }
   }

   private void handleLocalPlayer(LocalPlayer player) {
      activeLastTimestamp = PathSearchExecutor.INSTANCE.getLastTimestamp();
      this.findBestChainExecutor();
      int idx = nextCounter++;
      idx = primaryCounter++;
      if (ServerTickTracker.INSTANCE.isLaggingOverMs(250L)) {
         nextCounter = 0;
      } else {
         for (AotvChainExecutor.ChainLaunchState chainLaunchState : ((Iterable<AotvChainExecutor.ChainLaunchState>)(queue))) {
            int counter2 = chainLaunchState.getCounter();
            chainLaunchState.setCounter(counter2 + 1);
         }
      }

      idx = this.resolveChainExecutorSafe();
      int index = active ? idx : RangesKt.coerceAtMost(idx + 3, 30);
      AotvChainExecutor.ChainLaunchState chainLaunchState2 = (AotvChainExecutor.ChainLaunchState)queue.firstOrNull();
      if ((chainLaunchState2 != null ? chainLaunchState2.getCounter() : 0) > index) {
         Vec3 activeTargetPosition2 = ((AotvChainExecutor.ChainLaunchState)queue.first()).getActiveTargetPosition();
         boolean flag = cachedActive && targetPosition == null;
         if (activeTargetPosition2 != null && (flag || player.position().distanceTo(activeTargetPosition2) < 0.1)) {
            activeTargetPosition = activeTargetPosition2;
         }

         if (targetPosition == null && activeTargetPosition == null) {
            this.handleText("The server never moved the player");
            return;
         }

         PathfinderSessionLogger.INSTANCE.applyText("AOTV gave up on " + queue.size() + " unanswered teleports");
         queue.clear();
      }

      if (queue.isEmpty()) {
         if (currentActive) {
            this.handleText("Not enough mana");
            return;
         }

         Vec3 vec = activeTargetPosition;
         if (vec != null) {
            INSTANCE.handlePositionNow(vec);
            return;
         }

         if (activeCounter > 0 && this.hasLocalPlayer(player)) {
            PathfinderSessionLogger.INSTANCE.applyText("AOTV chain done at " + player.position() + ": the warp's block is in sight");
            this.handlePosition(player.position(), true);
            return;
         }

         if (activeCounter > 0 && this.canLocalPlayer(player) && (active || secondaryActive)) {
            handleAotvChainExecutor(this, player.position(), false, 2, null);
            return;
         }

         if (secondaryActive) {
            if (player.getAbilities().flying || nextCounter > 60) {
               handleAotvChainExecutor(this, player.position(), false, 2, null);
            }

            return;
         }
      }

      if (active
         && !primaryActive
         && queue.isEmpty()
         && canAotvChainExecutor(this, MobHeadTextureUtil.resolveVecForPlayer(player), "landed off target", false, 4, null)) {
         active = false;
      }

      if (!active && !currentActive && !primaryActive && counter < items.size()) {
         if (nextCounter > 20) {
            int index2 = counter + 1;
            int count = items.size();
            Vec3 vec2 = this.resolvePosition();
            Vec3 feet = ((AotvTeleport)items.get(counter)).getFeet();
            String str = flightToTurnOn;
            Vec3 vec3 = feet;
            Vec3 vec4 = vec2;
            int index3 = count;
            int index4 = index2;
            PathfinderSessionLogger.INSTANCE.applyText("AOTV teleport " + index4 + " of " + index3 + " stalled from " + vec4 + ", aiming at " + vec3 + ", waiting for " + str);
            primaryActive = true;
            nextCounter = 0;
         } else {
            if (((settings != null) && (settings.isFly())) && PathfindingEngine.INSTANCE.hasPathfindingEngineSafe()) {
               if (!player.getAbilities().flying) {
                  if (MinecraftAccessor.getInstance().gui.overlay() == null) {
                     Screen screen = MinecraftAccessor.getInstance().gui.screen();
                     if (screen == null || screen instanceof ChatScreen) {
                        MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                        MovementController.OverrideClientInput.setOverridesDefault(
                           MovementController.OverrideClientInput.INSTANCE,
                           null,
                           null,
                           null,
                           null,
                           !MovementController.OverrideClientInput.INSTANCE.keyPresses.jump(),
                           null,
                           null,
                           111,
                           null
                        );
                        flightToTurnOn = "flight to turn on";
                        return;
                     }
                  }

                  return;
               }

               MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, false, null, null, 111, null);
            }

            chainLaunchState2 = (AotvChainExecutor.ChainLaunchState)queue.firstOrNull();
            if ((chainLaunchState2 != null ? chainLaunchState2.getCounter() : 0) > idx) {
               flightToTurnOn = "the answer to a late teleport";
            } else if (settings != null) {
               int distance = settings.getDistance();
               Vec3 vec5 = this.resolvePosition();
               if (vec5 != null) {
                  Vec3 vec6 = vec5;
                  AotvChainExecutor.ResolvedAotvHop resolvedAotvHop = this.resolvedAotvHop(vec6, distance);
                  boolean matched = resolvedAotvHop != null && this.canResolvedAotvHop(resolvedAotvHop, vec6, distance);
                  if (queue.isEmpty()
                     && activeCounter > 0
                     && (resolvedAotvHop == null || matched || counter == CollectionsKt.getLastIndex(items))
                     && this.isPosition(vec6)) {
                     PathfinderSessionLogger.INSTANCE.applyText("AOTV chain past its end at " + vec6 + ": coming down");
                     secondaryActive = true;
                  } else if ((resolvedAotvHop == null || matched) && queue.isEmpty() && this.canLocalPlayer(player)) {
                     if (activeCounter <= 0 || resolvedAotvHop != null || !this.canPositionAlt(vec6, "out of reach on the ground", true)) {
                        PathfinderSessionLogger.INSTANCE
                           .applyText(
                              "AOTV chain can't go on from " + vec6 + ": " + (resolvedAotvHop == null ? "its next spot is out of reach" : "it would turn back")
                           );
                        if (activeCounter == 0) {
                           this.handleText("The teleport's aim was never reached");
                        } else {
                           handleAotvChainExecutor(this, player.position(), false, 2, null);
                        }
                     }
                  } else if (resolvedAotvHop == null) {
                     Vec3 vec7 = queue.isEmpty() && !player.onGround() && !player.getAbilities().flying
                        ? this.resolvePositionAlt(vec6, player.getDeltaMovement().y)
                        : vec6;
                     canAotvChainExecutor(this, vec7, "out of reach", false, 4, null);
                     flightToTurnOn = "a teleport that reaches the planned spot";
                  } else {
                     if (matched) {
                        flightToTurnOn = "a way on that doesn't turn back";
                        if (!canAotvChainExecutor(this, vec6, "would turn back", false, 4, null)) {
                           return;
                        }

                        AotvChainExecutor.ResolvedAotvHop resolvedAotvHop2 = this.resolvedAotvHop(vec6, distance);
                        if (resolvedAotvHop2 == null) {
                           return;
                        }

                        AotvChainExecutor.ResolvedAotvHop resolvedAotvHop3 = resolvedAotvHop2;
                        AotvChainExecutor.ResolvedAotvHop resolvedAotvHop4 = !INSTANCE.canResolvedAotvHop(resolvedAotvHop3, vec6, distance) ? resolvedAotvHop3 : null;
                        if (resolvedAotvHop4 == null) {
                           return;
                        }

                        resolvedAotvHop = resolvedAotvHop4;
                     }

                     AotvTeleport aotvTeleport = resolvedAotvHop.getAotvTeleport();
                     Rotation rotation2 = resolvedAotvHop.getRotation();
                     Rotation activeRotation2 = resolvedAotvHop.getActiveRotation();
                     simulatedChainStep = new AotvChainExecutor.SimulatedChainStep(
                        vec6, resolvedAotvHop.getThreshold(), aotvTeleport, rotation2 != null, this.resolveChainExecutorNow(counter), distance, this.resolveChainExecutor(counter)
                     );
                     activeRotation = null;
                     RotationTarget rotationTarget = rotation2 != null
                        ? new ViewAim(activeRotation2, 2.0F, handlerCallback)
                        : new ExactAim(activeRotation2);
                     AimSettings aimSettings = null;
                     if (settings != null) {
                        aimSettings = new AimSettings(settings.getRotationDurationModifier());
                        rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, rotationTarget, aimSettings, false, 4, null);
                        if (!player.isShiftKeyDown() && !MovementController.INSTANCE.isMovementLocked()) {
                           Vec3 vec8 = this.resolvePosition(Rotation.COMPANION.getRotationSecondary(), this.resolveRotation(player));
                           if (vec8 == null) {
                              flightToTurnOn = label;
                           } else {
                              long val = System.nanoTime() - lastTimestamp;
                              if (settings != null) {
                                 if (val < (long)settings.getDelayMillis() * 1000000L) {
                                    flightToTurnOn = "the delay between teleports";
                                 } else if (player.getInventory().getSelectedSlot() != selectedIndex) {
                                    if (!HotbarSlotStack.INSTANCE.isCount(selectedIndex, "plan-aotv")) {
                                       HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, selectedIndex, "plan-aotv", null, 4, null);
                                    }

                                    flightToTurnOn = "the Aspect of the Void in hand";
                                 } else if (!this.shouldChainExecutor()) {
                                    PathfinderSessionLogger.INSTANCE
                                       .applyText("AOTV chain out of mana after " + counter + " of " + items.size() + " teleports");
                                    currentActive = true;
                                    nextCounter = 0;
                                 } else if (!this.isChainExecutor()) {
                                    flightToTurnOn = "the click to go (a screen open or a block being broken)";
                                 } else {
                                    lastTimestamp = System.nanoTime();
                                    queue.addLast(
                                       new AotvChainExecutor.ChainLaunchState(vec8, rotation2 != null, queue.isEmpty() && this.canLocalPlayer(player) ? vec6 : null)
                                    );
                                    int index5 = activeCounter++;
                                    flightToTurnOn = "";
                                    if (rotation2 == null && counter == CollectionsKt.getLastIndex(items)) {
                                       counter = items.size();
                                    }

                                    nextCounter = 0;
                                 }
                              }
                           }
                        } else {
                           flightToTurnOn = "sneak to be let go";
                        }
                     }
                  }
               }
            }
         }
      } else if (queue.isEmpty() && !active && primaryActive) {
         this.handleText("The teleport's aim was never reached");
      } else if (!queue.isEmpty()) {
         this.handleLocalPlayerNow(player);
      } else if (((settings != null) && (settings.isLandFirst())) && !player.getAbilities().flying && !this.canLocalPlayer(player)) {
         secondaryActive = true;
      } else {
         Vec3 vec9 = targetPosition;
         if (targetPosition == null) {
            vec9 = player.position();
         }

         handleAotvChainExecutor(this, vec9, false, 2, null);
      }
   }

   private Pair resolvePairValue(Vec3 vec) {
      double value = threshold;
      double MAX_VALUE = Double.MAX_VALUE;
      int idx = 0;

      for (int i = activeItems.size() - 1; idx < i; idx++) {
         if (!(activeFactorArray[idx + 1] < threshold - 2.0)) {
            Vec3 vec2 = (Vec3)activeItems.get(idx);
            Vec3 vec3 = ((Vec3)activeItems.get(idx + 1)).subtract(vec2);
            double count = vec3.length();
            double value2 = count < 1.0E-9 ? 0.0 : RangesKt.coerceIn(vec.subtract(vec2).dot(vec3) / (count * count), 0.0, 1.0);
            double distance2 = vec.distanceTo(vec2.add(vec3.scale(value2)));
            if (distance2 < MAX_VALUE) {
               MAX_VALUE = distance2;
               value = activeFactorArray[idx] + value2 * count;
            }
         }
      }

      return TuplesKt.to(value, MAX_VALUE);
   }

   static {
      double[] doubleVals = new double[]{3.0, 2.0, 1.5, 1.0};
      factorArray = doubleVals;
   }

   private int resolveChainExecutorSafe() {
      return RangesKt.coerceAtMost(RotationTimingCalculator.INSTANCE.computeCount(), 30);
   }

   private boolean canResolvedAotvHop(AotvChainExecutor.ResolvedAotvHop resolvedAotvHop, Vec3 vec, int idx) {
      Vec3 vec2 = this.resolvePositionNow(RangesKt.coerceAtMost(resolvedAotvHop.getThreshold() + (double)idx, ArraysKt.last(activeFactorArray))).subtract(vec);
      return !(vec2.length() < 0.001) && (resolvedAotvHop.getActiveRotation().getPosition().dot(vec2.normalize()) < THRESHOLD);
   }

   private boolean isRotation(Rotation rotation2) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            return false;
         } else {
            ClientLevel level2 = level;
            BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
               RaycastUtil.INSTANCE, player2.getEyePosition(), rotation2, player2.blockInteractionRange(), false, false, false, false, null, 248, null
            );
            return blockHitResult.getType() == HitResult.Type.BLOCK
               && BlockStateTableSerializer.INSTANCE.isInteractableBlock(level2.getBlockState(blockHitResult.getBlockPos()));
         }
      }
   }

   private void handleItemsAlt(List list, boolean flag) {
      Vec3 vec;
      label21: {
         cachedActive = flag;
         counter = 0;
         queue.clear();
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            vec = MobHeadTextureUtil.resolveVecForPlayer(player);
            if (vec != null) {
               break label21;
            }
         }

         vec = ((AotvTeleport)CollectionsKt.first(list)).getFeet();
      }

      this.handlePosition(vec);
      activeCounter = 0;
      targetPosition = null;
      active = false;
      activeTargetPosition = null;
      currentActive = false;
      primaryActive = false;
      secondaryActive = false;
      flightToTurnOn = "";
      AotvTeleport aotvTeleport = (AotvTeleport)CollectionsKt.lastOrNull(list);
      currentTargetPosition = aotvTeleport != null ? aotvTeleport.getFeet() : null;
      factor = null;
      primaryCounter = 0;
      secondaryCounter = -2;
      cachedCounter = 0;
      nextCounter = 0;
      simulatedChainStep = null;
      activeRotation = null;
      etherwarpTarget = null;
      primaryTargetPosition = null;
      pendingActive = false;
      pairValue = null;
   }

   public static void handleAotvChainExecutor(AotvChainExecutor aotvChainExecutor, Vec3 vec, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      aotvChainExecutor.handlePosition(vec, flag);
   }

   private static final boolean canPosition(Vec3 vec, int idx, double doubleVal, Rotation rotation2) {
      if (INSTANCE.isRotation(rotation2)) {
         return false;
      } else {
         AotvLanding aotvLanding = INSTANCE.resolveAotvLanding(vec, rotation2, idx);
         if (aotvLanding == null) {
            return false;
         } else {
            AotvLanding aotvLanding2 = aotvLanding;
            return aotvLanding2.isFull() && INSTANCE.canPositionExtra(aotvLanding2.getFeet(), doubleVal, idx) && INSTANCE.canPosition(vec, rotation2, idx);
         }
      }
   }

   private void handleLocalPlayerNow(LocalPlayer player) {
      EtherwarpTarget etherwarpTarget2 = null;
      if (!pendingActive && !active && !currentActive && !primaryActive) {
         if (settings != null) {
            BlockPos warpAfter = settings.getWarpAfter();
            if (warpAfter != null) {
               BlockPos pos = warpAfter;
               AotvChainExecutor.ChainLaunchState chainLaunchState = (AotvChainExecutor.ChainLaunchState)queue.lastOrNull();
               if (chainLaunchState != null) {
                  Vec3 targetPosition2 = chainLaunchState.getTargetPosition();
                  if (targetPosition2 != null) {
                     Vec3 vec;
                     label49: {
                        Vec3 vec2 = targetPosition2;
                        pendingActive = true;
                        vec = vec2.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player, vec2), 0.0);
                        if (etherwarpTarget != null) {
                           EtherwarpTarget etherwarpTarget3 = etherwarpTarget;
                           etherwarpTarget2 = Objects.equals(etherwarpTarget3.getTargetPos(), pos) ? etherwarpTarget3 : null;
                           if (etherwarpTarget2 != null) {
                              break label49;
                           }
                        }

                        EtherwarpTarget etherwarpTarget4 = new EtherwarpTarget(pos);
                        etherwarpTarget = etherwarpTarget4;
                        etherwarpTarget2 = etherwarpTarget4;
                     }

                     EtherwarpTarget etherwarpTarget5 = etherwarpTarget2;
                     Rotation rotation2 = etherwarpTarget5.resolveRotation(vec);
                     if (rotation2 == null) {
                        return;
                     }

                     Rotation rotation3 = rotation2;
                     if (settings != null) {
                        double rotationDurationModifier = settings.getRotationDurationModifier();
                        rotationHandle = RotationController.invokeWithDefaults(
                           RotationController.INSTANCE,
                           new ExactAim(rotation3),
                           new AimSettings(rotationDurationModifier, RotationTargetKind.BLOCK),
                           false,
                           4,
                           null
                        );
                        return;
                     }

                     return;
                  }
               }

               return;
            }
         }
      }
   }

   private Vec3 resolvePositionAlt(Vec3 vec, double doubleVal) {
      double value = 0.0;
      value = vec.y;
      double value2 = 0.0;
      value2 = doubleVal;
      byte sizeDp = 2;

      for (int i = 0; i < sizeDp; i++) {
         value += value2;
         value2 = (value2 - 0.08) * 0.98;
      }

      return new Vec3(vec.x, value, vec.z);
   }

   private boolean canLocalPlayer(LocalPlayer player) {
      if (player.getAbilities().flying) {
         return false;
      } else if (!player.isInWater() && !player.onClimbable()) {
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            return player.onGround();
         } else {
            ClientLevel level2 = level;
            return !level2.noCollision(player, player.getBoundingBox().move(0.0, -0.05, 0.0));
         }
      } else {
         return true;
      }
   }

   private AotvLanding resolveAotvLanding(Vec3 vec, Rotation rotation2, int idx) {
      AotvLanding aotvLanding = NativePathfinderBridge.INSTANCE.raycastTeleport(vec, 1.62, rotation2, idx);
      if (aotvLanding != null) {
         AotvLanding aotvLanding2 = aotvLanding;
         aotvLanding = !Objects.equals(BlockPos.containing(aotvLanding2.getFeet()), BlockPos.containing(vec))
            ? aotvLanding2
            : null;
      } else {
         aotvLanding = null;
      }

      return aotvLanding;
   }

   private Rotation resolveRotation(AotvTeleport aotvTeleport, Vec3 vec, int idx, double doubleVal, Double doubleVal2) {
      if (canPosition(vec, idx, aotvTeleport, doubleVal, doubleVal2, aotvTeleport.getRotation())) {
         return aotvTeleport.getRotation();
      } else {
         Rotation rotation2 = Rotation.COMPANION.resolveRotationSecondary(aotvTeleport.getFeet().add(0.0, 1.5, 0.0), vec.add(0.0, 1.62, 0.0));
         return canPosition(vec, idx, aotvTeleport, doubleVal, doubleVal2, rotation2) ? rotation2 : null;
      }
   }

   private void findBestChainExecutor() {
      while (true) {
         AotvChainExecutor.ChainLaunchState chainLaunchState = (AotvChainExecutor.ChainLaunchState)queue.firstOrNull();
         if (!(chainLaunchState != null) || (!chainLaunchState.isCurrentActive())) {
            return;
         }

         AotvChainExecutor.ChainLaunchState chainLaunchState2 = (AotvChainExecutor.ChainLaunchState)queue.removeFirst();
         PathfinderSessionLogger.INSTANCE.applyText("AOTV teleport refused, " + queue.size() + " still on their way");
         active = true;
         Vec3 activeTargetPosition2 = chainLaunchState2.getActiveTargetPosition();
         if (activeTargetPosition2 != null) {
            Vec3 vec = activeTargetPosition2;
            activeTargetPosition = vec;
         }

         nextCounter = 0;
      }
   }

   private void handlePosition(Vec3 vec) {
      rotation = null;
      Collection collection = CollectionsKt.listOf(vec);
      Iterable iterable = items;
      Collection collection2 = collection;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         AotvTeleport aotvTeleport = (AotvTeleport)item;
         list.add(aotvTeleport.getFeet());
      }

      activeItems = CollectionsKt.plus(collection2, (List)list);
      activeFactorArray = new double[activeItems.size()];
      int idx = 1;

      for (int i = activeItems.size(); idx < i; idx++) {
         activeFactorArray[idx] = activeFactorArray[idx - 1] + ((Vec3)activeItems.get(idx - 1)).distanceTo((Vec3)activeItems.get(idx));
      }

      threshold = 0.0;
   }

   public static Vec3 resolvePosition(AotvChainExecutor aotvChainExecutor, Rotation rotation2, Rotation rotation3, int idx, Object obj) {
      if ((idx & 2) != 0) {
         rotation3 = rotation2;
      }

      return aotvChainExecutor.resolvePosition(rotation2, rotation3);
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning() && activeLastTimestamp != PathSearchExecutor.INSTANCE.getLastTimestamp()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            this.stopTask();
         } else {
            this.handleLocalPlayer(player);
         }
      }
   }

   private void handlePositionNow(Vec3 vec) {
      Function1 callback = settings != null ? settings.getRefused() : null;
      PathfinderSessionLogger.INSTANCE.applyText("AOTV chain refused from " + vec + " after " + activeCounter + " teleports");
      this.stopTask();
      if (callback != null) {
         callback.invoke(vec);
      }
   }

   public static final class Settings {
      public final int distance;
      public final boolean exactEnd;
      public final Vec3 goal;
      public final boolean landFirst;
      public final BlockPos warpAfter;
      public final double rotationDurationModifier;
      public final int delayMillis;
      public final List blacklisted;
      public final boolean fly;
      public final Function2 landed;
      public final Function1 failed;
      public final Function1 refused;
      public final Function3 reroute;

      public final double getRotationDurationModifier() {
         return this.rotationDurationModifier;
      }

      public final Function1 getRefused() {
         return this.refused;
      }

      public final boolean isFly() {
         return this.fly;
      }

      public final int getDelayMillis() {
         return this.delayMillis;
      }

      public final boolean isLandFirst() {
         return this.landFirst;
      }

      public final Function1 getFailed() {
         return this.failed;
      }

      public final List getBlacklisted() {
         return this.blacklisted;
      }

      public final int getDistance() {
         return this.distance;
      }

      public Settings(
         int distance2,
         boolean exactEnd2,
         Vec3 goal2,
         boolean landFirst2,
         BlockPos warpAfter2,
         double rotationDurationModifier2,
         int delayMillis2,
         List blacklisted2,
         boolean fly2,
         Function2 landed2,
         Function1 failed2,
         Function1 refused2,
         Function3 reroute2
      ) {
         super();
         this.distance = distance2;
         this.exactEnd = exactEnd2;
         this.goal = goal2;
         this.landFirst = landFirst2;
         this.warpAfter = warpAfter2;
         this.rotationDurationModifier = rotationDurationModifier2;
         this.delayMillis = delayMillis2;
         this.blacklisted = blacklisted2;
         this.fly = fly2;
         this.landed = landed2;
         this.failed = failed2;
         this.refused = refused2;
         this.reroute = reroute2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AotvChainExecutor.Settings)) {
            return false;
         } else {
            AotvChainExecutor.Settings settings2 = (AotvChainExecutor.Settings)other;
            if (this.distance != settings2.distance) {
               return false;
            } else if (this.exactEnd != settings2.exactEnd) {
               return false;
            } else if (!Objects.equals(this.goal, settings2.goal)) {
               return false;
            } else if (this.landFirst != settings2.landFirst) {
               return false;
            } else if (!Objects.equals(this.warpAfter, settings2.warpAfter)) {
               return false;
            } else if (Double.compare(this.rotationDurationModifier, settings2.rotationDurationModifier) != 0) {
               return false;
            } else if (this.delayMillis != settings2.delayMillis) {
               return false;
            } else if (!Objects.equals(this.blacklisted, settings2.blacklisted)) {
               return false;
            } else if (this.fly != settings2.fly) {
               return false;
            } else if (!Objects.equals(this.landed, settings2.landed)) {
               return false;
            } else if (!Objects.equals(this.failed, settings2.failed)) {
               return false;
            } else {
               return (Objects.equals(this.refused, settings2.refused)) && (Objects.equals(this.reroute, settings2.reroute));
            }
         }
      }

      @Override
      public String toString() {
         Function3 reroute2 = this.reroute;
         Function1 refused2 = this.refused;
         Function1 failed2 = this.failed;
         Function2 landed2 = this.landed;
         boolean fly2 = this.fly;
         List blacklisted2 = this.blacklisted;
         int delayMillis2 = this.delayMillis;
         double rotationDurationModifier2 = this.rotationDurationModifier;
         BlockPos warpAfter2 = this.warpAfter;
         boolean landFirst2 = this.landFirst;
         Vec3 goal2 = this.goal;
         boolean exactEnd2 = this.exactEnd;
         int distance2 = this.distance;
         return "Settings(distance="
            + distance2
            + ", exactEnd="
            + exactEnd2
            + ", goal="
            + goal2
            + ", landFirst="
            + landFirst2
            + ", warpAfter="
            + warpAfter2
            + ", rotationDurationModifier="
            + rotationDurationModifier2
            + ", delayMillis="
            + delayMillis2
            + ", blacklisted="
            + blacklisted2
            + ", fly="
            + fly2
            + ", landed="
            + landed2
            + ", failed="
            + failed2
            + ", refused="
            + refused2
            + ", reroute="
            + reroute2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.distance);
         idx = idx * 31 + Boolean.hashCode(this.exactEnd);
         idx = idx * 31 + this.goal.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.landFirst);
         idx = idx * 31 + (this.warpAfter == null ? 0 : this.warpAfter.hashCode());
         idx = idx * 31 + Double.hashCode(this.rotationDurationModifier);
         idx = idx * 31 + Integer.hashCode(this.delayMillis);
         idx = idx * 31 + this.blacklisted.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.fly);
         idx = idx * 31 + this.landed.hashCode();
         idx = idx * 31 + this.failed.hashCode();
         idx = idx * 31 + this.refused.hashCode();
         return idx * 31 + this.reroute.hashCode();
      }

      public final Function3 getReroute() {
         return this.reroute;
      }

      public final boolean isExactEnd() {
         return this.exactEnd;
      }

      public final Function2 getLanded() {
         return this.landed;
      }

      public final BlockPos getWarpAfter() {
         return this.warpAfter;
      }

      public final Vec3 getGoal() {
         return this.goal;
      }
   }

   public static final class ChainLaunchState {
      public final Vec3 targetPosition;
      public final boolean active;
      public final Vec3 activeTargetPosition;
      public int counter;
      public boolean currentActive;

      public ChainLaunchState(Vec3 targetPosition2, boolean active2, Vec3 activeTargetPosition2) {
         this.targetPosition = targetPosition2;
         this.active = active2;
         this.activeTargetPosition = activeTargetPosition2;
      }

      public final Vec3 getTargetPosition() {
         return this.targetPosition;
      }

      public final boolean isActive() {
         return this.active;
      }

      public final Vec3 getActiveTargetPosition() {
         return this.activeTargetPosition;
      }

      public final int getCounter() {
         return this.counter;
      }

      public final void setCounter(int counter2) {
         this.counter = counter2;
      }

      public final boolean isCurrentActive() {
         return this.currentActive;
      }

      public final void setCurrentActive(boolean currentActive2) {
         this.currentActive = currentActive2;
      }
   }

   public static final class ResolvedAotvHop {
      public final AotvTeleport aotvTeleport;
      public final double threshold;
      public final Rotation rotation;
      public final Rotation activeRotation;

      public final double getThreshold() {
         return this.threshold;
      }

      public final AotvTeleport getAotvTeleport() {
         return this.aotvTeleport;
      }

      public ResolvedAotvHop(AotvTeleport aotvTeleport2, double threshold2, Rotation rotation2, Rotation activeRotation2) {
         this.aotvTeleport = aotvTeleport2;
         this.threshold = threshold2;
         this.rotation = rotation2;
         this.activeRotation = activeRotation2;
      }

      public final Rotation getRotation() {
         return this.rotation;
      }

      public final Rotation getActiveRotation() {
         return this.activeRotation;
      }
   }

   public static final class SimulatedChainStep {
      public final Vec3 targetPosition;
      public final double threshold;
      public final AotvTeleport aotvTeleport;
      public final boolean active;
      public final double activeThreshold;
      public final int counter;
      public final Double factor;

      public SimulatedChainStep(Vec3 targetPosition2, double threshold2, AotvTeleport aotvTeleport2, boolean active2, double activeThreshold2, int counter2, Double factor2) {
         this.targetPosition = targetPosition2;
         this.threshold = threshold2;
         this.aotvTeleport = aotvTeleport2;
         this.active = active2;
         this.activeThreshold = activeThreshold2;
         this.counter = counter2;
         this.factor = factor2;
      }

      public final Vec3 getTargetPosition() {
         return this.targetPosition;
      }

      public final double getThreshold() {
         return this.threshold;
      }

      public final AotvTeleport getAotvTeleport() {
         return this.aotvTeleport;
      }

      public final boolean isActive() {
         return this.active;
      }

      public final double getActiveThreshold() {
         return this.activeThreshold;
      }

      public final int getCounter() {
         return this.counter;
      }

      public final Double getFactor() {
         return this.factor;
      }
   }
}
