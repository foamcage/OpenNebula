package zip.nebula.client.util.pathfinding.flight;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.human.RotationSampler;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.RotationTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import zip.nebula.client.util.pathfinding.engine.PathExecutorProfiler;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PathSearchExecutor;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
public final class FlightSegmentExecutor extends SubTaskBase {
   public static final FlightSegmentExecutor INSTANCE = new FlightSegmentExecutor();
   public static FlightSegmentExecutor.Settings settings;
   public static PathSegment.Fly isJoinClearRef;
   public static List items = CollectionsKt.emptyList();
   public static FlightObstructionChecker flightObstructionChecker;
   public static FlightRouteController flightController;
   public static long lastTimestamp;
   public static boolean active;
   public static boolean currentActive;
   public static int selectedIndex = -1;
   public static MovementInputDriver.TickRotation component;
   public static double threshold = 1.75;
   public static long activeLastTimestamp;
   public static int counter;
   public static int activeCounter;
   public static int currentCounter;
   public static double activeThreshold = Double.NEGATIVE_INFINITY;
   public static Integer count;
   public static int primaryCounter;
   public static Vec3 targetPosition;
   public static FlightSegmentExecutor.Stopping stopping;
   public static int secondaryCounter;
   public static final ArrayDeque queue = new ArrayDeque();
   public static final ArrayDeque activeQueue = new ArrayDeque();
   public static Vec3 activeTargetPosition;
   public static boolean primaryActive;
   public static Boolean flag;
   public static boolean secondaryActive;
   public static MovementInputDriver walkConfig;
   public static long currentLastTimestamp = -1L;
   public static final RotationSampler activeComponent = FlightSegmentExecutor::resolveRotationNow;

   private void handleText(String str) {
      if (this.isRunning()) {
         PathfinderSessionLogger.INSTANCE.applyText("fly failed: " + str);
         this.handleText(str, settings != null ? settings.getFailCallback() : null);
      }
   }

   private Rotation resolveRotation(float floatVal) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = player;
         if (this.isRunning() && selectedIndex == activeCounter) {
            if (flightController != null) {
               MovementInputDriver movementDriver = flightController.getMovementDriver();
               if (movementDriver != null) {
                  MovementInputDriver.TickRotation secondaryNestedState = movementDriver.getSecondaryNestedState();
                  if (secondaryNestedState != null) {
                     MovementInputDriver.TickRotation tickRotation = secondaryNestedState;
                     if (!tickRotation.isActive()) {
                        return null;
                     }

                     if (!tickRotation.isFactor(player2.getYRot(), player2.getXRot(), MovementInputDriver.COMPANION.getFactorPrimary())) {
                        return null;
                     }

                     MovementInputDriver.Angles angles = tickRotation.resolveFactor(floatVal);
                     float amount = player2.getYRot() - (tickRotation.getStartYaw() + Mth.wrapDegrees(player2.getYRot() - tickRotation.getStartYaw()));
                     return new Rotation(angles.getYaw() + amount, angles.getPitch());
                  }
               }
            }

            return null;
         } else {
            return null;
         }
      }
   }

   private void handleLocalPlayer(LocalPlayer player, Vec3 vec, boolean flag2) {
      boolean matched = !flag2 || !player.isShiftKeyDown() || player.getDeltaMovement().horizontalDistance() > 0.01;
      double value = Math.toRadians((double)player.getYRot());
      double value2 = vec.x * -Math.sin(value) + vec.z * Math.cos(value);
      double value3 = vec.x * Math.cos(value) + vec.z * Math.sin(value);
      double value4 = vec.horizontalDistance() * 0.38;
      MovementController.OverrideClientInput.INSTANCE
         .setOverrides(!matched && value2 > value4, !matched && value2 < -value4, !matched && value3 > value4, !matched && value3 < -value4, false, true, false);
      PathfinderSessionLogger.INSTANCE.applyText("fly: centring over the takeoff column, offset=" + vec + ", moving=" + matched);
   }

   @Override
   public void stopTask() {
      boolean isRunning = this.isRunning();
      if (isRunning) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         PathExecutorProfiler.INSTANCE.updateExecutorProfilerSafe();
      }

      if (flightController != null) {
         MovementInputDriver movementDriver = flightController.getMovementDriver();
         if (movementDriver != null) {
            MovementInputDriver movementInputDriver = movementDriver;
            walkConfig = INSTANCE.resolveWalkConfig(movementInputDriver);
            currentLastTimestamp = PathSearchExecutor.INSTANCE.getLastTimestamp();
         }
      }

      RotationController.INSTANCE.resetState(activeComponent);
      flightController = null;
      flightObstructionChecker = null;
      isJoinClearRef = null;
      active = false;
      settings = null;
      items = CollectionsKt.emptyList();
      currentCounter = 0;
      activeThreshold = Double.NEGATIVE_INFINITY;
      count = null;
      primaryCounter = 0;
      targetPosition = null;
      stopping = null;
      secondaryCounter = 0;
      queue.clear();
      activeQueue.clear();
      activeTargetPosition = null;
      primaryActive = false;
      secondaryActive = false;
      this.setRunning(false);
      if (isRunning) {
         PathfinderSessionLogger.INSTANCE.processTargetPrimary();
      }

      super.stopTask();
   }

   private boolean isLocalPlayer(LocalPlayer player, Vec3 vec, Vec3 vec2) {
      if (flightObstructionChecker == null) {
         return false;
      } else {
         FlightObstructionChecker flightObstructionChecker2 = flightObstructionChecker;
         if (!this.hasPosition(vec, vec2)) {
            return false;
         } else {
            int idx = RangesKt.coerceAtLeast((int)Math.ceil(vec.distanceTo(vec2) / 0.2), 1);
            Iterable intRange = new IntRange(1, idx);
            boolean matched;
            if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
               matched = true;
            } else {
               Iterator it = intRange.iterator();

               matched = true;
               while (it.hasNext()) {

                  int index = ((IntIterator)it).nextInt();
                  Vec3 vec3 = vec.add(vec2.subtract(vec).scale((double)index / (double)idx));
                  if (flightObstructionChecker2.canBounds(player.getBoundingBox().move(vec3.subtract(player.position())).inflate(0.02, -0.001, 0.02))) {
                     matched = false;
                     break;
                  }
               }
            }

            return matched;
         }
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleFly((PathSegment.Fly)obj, (FlightSegmentExecutor.Settings)obj2);
   }

   public final List getItems() {
      return items;
   }

   private void updateSegmentExecutor() {
      if (this.isRunning()) {
         Runnable task = settings != null ? settings.getCallback() : null;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         PathfinderSessionLogger.INSTANCE.applyText("fly segment done at " + (player != null ? player.position() : null));
         this.stopTask();
         if (task != null) {
            task.run();
         }
      }
   }

   private void updateSegmentExecutorNow() {
      Object obj = null;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         this.handleText("player unavailable");
      } else {
         LocalPlayer player2 = player;
         if (flightController == null) {
            this.handleText("controller unavailable");
         } else {
            FlightRouteController flightRouteController = flightController;
            PathfinderSessionLogger.INSTANCE.processTarget();
            if (player2.getAbilities().mayfly && !player2.isSpectator() && !player2.noPhysics) {
               queue.addLast(player2.position());
               if (queue.size() > 10) {
                  queue.removeFirst();
               }

               if (PathfindingEngine.INSTANCE.shouldPathfindingEngineActive()) {
                  MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
               } else if (!PathfindingEngine.INSTANCE.shouldPathfindingEngineCached()) {
                  if (secondaryCounter > 0) {
                     int idx = secondaryCounter;
                     secondaryCounter = idx + -1;
                     MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                  } else if (MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen) {
                     MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                  } else if ((flightObstructionChecker != null) && (!flightObstructionChecker.canPositionNow(player2.position()))) {
                     MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                  } else {
                     FlightSegmentExecutor.Stopping stopping2;
                     label363: {
                        if (stopping != null) {
                           stopping2 = stopping;
                           if (INSTANCE.canLocalPlayerNow(player2)) {
                              break label363;
                           }

                           stopping2.setTicks(stopping2.getTicks() + 1);
                           if (stopping2.getTicks() > 60) {
                              break label363;
                           }
                        }

                        if (secondaryActive && this.canLocalPlayerNow(player2)) {
                           secondaryActive = false;
                           if (!canFlightSegmentExecutor(this, "repeated corrections", null, 2, null)) {
                              return;
                           }
                        }

                        if (count != null) {
                           int index = count.intValue();
                           if (activeCounter - index >= 100 && stopping == null) {
                              INSTANCE.handleText("no way on came after asking");
                              return;
                           }
                        }

                        if (this.isLocalPlayer(player2)) {
                           return;
                        }

                        currentActive = this.shouldSegmentExecutor() && stopping == null;
                        if (player2.getAbilities().flying) {
                           active = true;
                        }

                        PathSegment.Fly fly = isJoinClearRef;
                        if (stopping == null && fly != null && fly.isLand() && active && !player2.getAbilities().flying && player2.onGround()) {
                           Vec3 vec = (Vec3)CollectionsKt.last(fly.getPoints());
                           if (Math.hypot(player2.getX() - vec.x, player2.getZ() - vec.z) <= 1.5 && Math.abs(player2.getY() - vec.y) <= 0.65) {
                              this.updateSegmentExecutor();
                              return;
                           }
                        }

                        PlayerPhysicsSimulator playerPhysicsSimulator = this.resolveSimPlayerState(player2);
                        double value = PathfindingSettingsFeature.INSTANCE.getPredictionBudget().doubleValue();
                        if (flightController != null) {
                           FlightRouteController flightRouteController2 = flightController;
                           PathExecutorProfiler.ExecutionStage PLANNING = PathExecutorProfiler.ExecutionStage.PLANNING;
                           long executorProfiler = PathExecutorProfiler.INSTANCE.getExecutorProfiler();
                           if (executorProfiler == Long.MIN_VALUE) {
                              flightRouteController.processPlayerPhysicsSimulator(playerPhysicsSimulator, value, currentActive);
                           } else {
                              try {
                                 flightRouteController.processPlayerPhysicsSimulator(playerPhysicsSimulator, value, currentActive);
                              } finally {
                                 PathExecutorProfiler.INSTANCE.handleExecutionStage(PLANNING, executorProfiler);
                              }
                           }

                           activeLastTimestamp = activeLastTimestamp + flightRouteController2.getTimestamp();
                           counter = counter + flightRouteController2.getCountAlt();
                        }

                        if (flightRouteController.isAlternateEnabled() && stopping == null && count == null) {
                           this.updateSegmentExecutor();
                           return;
                        }

                        String text = flightRouteController.getText();
                        if (text != null) {
                           String str = text;
                           if (stopping == null && count == null && !canFlightSegmentExecutor(INSTANCE, str, null, 2, null)) {
                              return;
                           }
                        }

                        if (this.isRunning() && flightController == flightRouteController) {
                           flightRouteController.getStateValue().processTarget();
                           this.handleMovementInputDriver(flightRouteController.getMovementDriver());
                           if (flightRouteController.getDistance() > activeThreshold + 3.0) {
                              currentCounter = 0;
                              activeThreshold = flightRouteController.getDistance();
                           }

                           String text2;
                           int index2;
                           int index3;
                           Vec3 vec2;
                           Vec3 vec3;
                           double value2;
                           Vec3 vec4;
                           WalkPathExecutor.Controls controls;
                           boolean matched;
                           boolean matched2;
                           FlightRouteController.PrimaryMode primaryMode;
                           double value3;
                           double value4;
                           double value5;
                           int index4;
                           double value6;
                           boolean matched3;
                           float amount;
                           float amount2;
                           float amount3;
                           float amount4;
                           MovementInputDriver.SecondaryMode secondaryMode;
                           float amount5;
                           float amount6;
                           label300: {
                              MovementInputDriver movementDriver = flightRouteController.getMovementDriver();
                              obj = PathfinderSessionLogger.INSTANCE;
                              index2 = flightRouteController.getCountPrimary();
                              index3 = flightRouteController.getFlightState().getSplineRouteNow();
                              vec2 = player2.position();
                              vec3 = flightRouteController.getSecondaryPosition();
                              value2 = player2.position().distanceTo(flightRouteController.getPosition());
                              vec4 = player2.getDeltaMovement();
                              controls = flightRouteController.getStateValue();
                              matched = player2.getAbilities().flying;
                              matched2 = flightRouteController.getState() == FlightRouteController.PrimaryMode.STOP;
                              primaryMode = flightRouteController.getState();
                              value3 = flightRouteController.getDistance();
                              value4 = flightRouteController.getPrimaryDistance();
                              value5 = flightRouteController.getSecondaryDistance();
                              index4 = flightRouteController.getCount();
                              value6 = FlightRouteController.COMPANION.resolveDistancePrimary(playerPhysicsSimulator);
                              matched3 = player2.isSprinting();
                              amount = movementDriver.getFallbackFactor();
                              amount2 = movementDriver.getExtendedFactor();
                              amount3 = movementDriver.getNestedState().getYaw();
                              amount4 = movementDriver.getNestedState().getPitch();
                              secondaryMode = movementDriver.getState();
                              amount5 = player2.getYRot();
                              amount6 = player2.getXRot();
                              RotationHandle rotationHandle = RotationController.INSTANCE.getRotationHandle();
                              if (rotationHandle != null) {
                                 RotationTarget clientInterface = rotationHandle.getClientInterface();
                                 if (clientInterface != null) {
                                    Class classVal = clientInterface.getClass();
                                    if (classVal != null) {
                                       text2 = classVal.getSimpleName();
                                       break label300;
                                    }
                                 }
                              }

                              text2 = null;
                           }

                           boolean matched4 = RotationController.INSTANCE.getClientInterface() == activeComponent && RotationController.INSTANCE.getRotationHandle() == null;
                           Vec3 primaryPosition = flightRouteController.getPrimaryPosition();
                           double distanceAlt = flightRouteController.getDistanceAlt();
                           int countAlt = flightRouteController.getCountAlt();
                           String primaryText = flightRouteController.getPrimaryText();
                           long timestamp = flightRouteController.getTimestamp();
                           int index5 = countAlt;
                           double value7 = distanceAlt;
                           Vec3 vec5 = primaryPosition;
                           boolean matched5 = matched4;
                           String text3 = text2;
                           float amount7 = amount6;
                           float amount8 = amount5;
                           MovementInputDriver.SecondaryMode secondaryMode2 = secondaryMode;
                           float amount9 = amount4;
                           float amount10 = amount3;
                           float amount11 = amount2;
                           float amount12 = amount;
                           boolean matched6 = matched3;
                           double value8 = value6;
                           int index6 = index4;
                           double value9 = value5;
                           double value10 = value4;
                           double value11 = value3;
                           FlightRouteController.PrimaryMode primaryMode2 = primaryMode;
                           boolean matched7 = matched2;
                           boolean matched8 = matched;
                           WalkPathExecutor.Controls controls2 = controls;
                           Vec3 vec6 = vec4;
                           double value12 = value2;
                           Vec3 vec7 = vec3;
                           Vec3 vec8 = vec2;
                           int index7 = index3;
                           int index8 = index2;
                           ((PathfinderSessionLogger)(obj)).applyText(
                              "fly predictive: index="
                                 + index8
                                 + "/"
                                 + index7
                                 + ", player="
                                 + vec8
                                 + ", target="
                                 + vec7
                                 + ", goalDistance="
                                 + value12
                                 + ", velocity="
                                 + vec6
                                 + ", input="
                                 + controls2
                                 + ", flight="
                                 + matched8
                                 + ", settling="
                                 + matched7
                                 + ", mode="
                                 + primaryMode2
                                 + ", s="
                                 + value11
                                 + ", lateral="
                                 + value10
                                 + ", limit="
                                 + value9
                                 + ", vertical="
                                 + index6
                                 + ", rest="
                                 + value8
                                 + ", sprinting="
                                 + matched6
                                 + ", yaw="
                                 + amount12
                                 + ", pitch="
                                 + amount11
                                 + ", intent="
                                 + amount10
                                 + "/"
                                 + amount9
                                 + ", view="
                                 + secondaryMode2
                                 + ", actualView="
                                 + amount8
                                 + "/"
                                 + amount7
                                 + ", aim="
                                 + text3
                                 + ", ownsView="
                                 + matched5
                                 + ", expected="
                                 + vec5
                                 + ", error="
                                 + value7
                                 + ", ticks="
                                 + index5
                                 + ", planningNanos="
                                 + timestamp
                                 + ", decision="
                                 + primaryText
                           );
                           return;
                        }

                        return;
                     }

                     INSTANCE.handleStopping(stopping2);
                  }
               }
            } else {
               this.handleTextNow("collision-enabled flight is unavailable");
            }
         }
      }
   }

   private void handleMovementInputDriver(MovementInputDriver movementInputDriver) {
      MovementInputDriver.TickRotation secondaryNestedState = movementInputDriver.getSecondaryNestedState();
      if (secondaryNestedState.isActive() && currentActive && !(MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen)) {
         selectedIndex = activeCounter;
         component = secondaryNestedState;
         RotationController.INSTANCE
            .processTargetAlt(
               new Rotation(secondaryNestedState.getFactor(), secondaryNestedState.getFactorPrimary()),
               new RotationSettings(activeComponent)
            );
      }
   }

   public final MovementInputDriver getWalkConfig() {
      MovementInputDriver movementInputDriver = walkConfig;
      movementInputDriver = currentLastTimestamp == PathSearchExecutor.INSTANCE.getLastTimestamp() ? movementInputDriver : null;
      walkConfig = null;
      return movementInputDriver;
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      boolean matched = false;
      if (this.isRunning()) {
         Packet packet = pre.getPacket();
         if (packet instanceof ClientboundPlayerPositionPacket) {
            ClientboundPlayerPositionPacket clientboundPlayerPositionPacket = (packet instanceof ClientboundPlayerPositionPacket ? (ClientboundPlayerPositionPacket)packet : null);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               label62: {
                  LocalPlayer player2 = player;
                  PositionMoveRotation positionMoveRotation = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(player2), clientboundPlayerPositionPacket.change(), clientboundPlayerPositionPacket.relatives());
                  activeTargetPosition = positionMoveRotation.position();
                  boolean matched2 = Math.abs(Mth.wrapDegrees(positionMoveRotation.yRot() - player2.getYRot())) < 0.01F && Math.abs(positionMoveRotation.xRot() - player2.getXRot()) < 0.01F;
                  if (matched2) {
                     Iterable iterable = queue;
                     boolean matched3;
                     if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                        matched3 = false;
                     } else {
                        label83: {
                           for (Object item : iterable) {
                              Vec3 vec = (Vec3)item;
                              if (vec.distanceToSqr(positionMoveRotation.position()) <= 0.010000000000000002) {
                                 matched3 = true;
                                 break label83;
                              }
                           }

                           matched3 = false;
                        }
                     }

                     if (matched3) {
                        matched = true;
                        break label62;
                     }
                  }

                  matched = false;
               }

               primaryActive = matched;
            }
         }
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.stopIfRunning();
   }

   private MovementInputDriver resolveWalkConfig(MovementInputDriver movementInputDriver) {
      MovementInputDriver movementInputDriver2;
      if (this.isMovementInputDriver(movementInputDriver)) {
         movementInputDriver2 = movementInputDriver;
      } else {
         MovementInputDriver movementDriver = movementInputDriver.getMovementDriver();
         movementDriver.processTarget();
         movementInputDriver2 = movementDriver;
      }

      return movementInputDriver2;
   }

   private Vec3 resolvePosition(LocalPlayer player, Vec3 vec) {
      Level level = player.level();
      BlockPos pos = BlockPos.containing(vec.x, vec.y - 0.01, vec.z);
      if (level.getFluidState(pos).isEmpty()) {
         return vec;
      } else {
         BlockPos[] posArr = new BlockPos[]{pos, pos.below()};
         Iterator it = CollectionsKt.listOf(posArr).iterator();

         Vec3 vec2;
         vec2 = null;
         while (it.hasNext()) {
               BlockPos pos2 = (BlockPos)it.next();
               VoxelShape collisionShape = level.getBlockState(pos2).getCollisionShape(level, pos2);
               Vec3 vec3 = collisionShape.isEmpty() ? null : vec.with(Axis.Y, (double)pos2.getY() + collisionShape.max(Axis.Y));
               if (vec3 == null) {
                  continue;
               }

               vec2 = vec3;
               break;
            }

         if (vec2 == null) {
            vec2 = vec;
         }

         return vec2;
      }
   }

   private boolean canText(String str, List list) {
      if (secondaryActive) {
         return true;
      } else {
         FlightRouteController flightRouteController = flightController;
         currentCounter++;
         if (currentCounter <= 3) {
            if (flightRouteController != null) {
               activeThreshold = flightRouteController.getDistance();
            }

            if (flightRouteController != null && this.isFlightRouteController(flightRouteController)) {
               return true;
            } else {
               PathfinderSessionLogger.INSTANCE.applyText("fly replan: " + str);
               if (settings != null) {
                  Function2 replan = settings.getReplan();
                  if (replan != null) {
                     Function2 block = replan;
                     count = activeCounter;
                     block.invoke(str, list);
                     return this.isRunning();
                  }
               }

               boolean matched = false;
               INSTANCE.handleText(str);
               return matched;
            }
         } else {
            this.handleText("replan limit exceeded after " + str);
            return this.isRunning() && flightController == flightRouteController && stopping != null;
         }
      }
   }

   public static boolean canFlightSegmentExecutor(FlightSegmentExecutor flightSegmentExecutor, String str, List list, int idx, Object obj) {
      if ((idx & 2) != 0) {
         list = CollectionsKt.emptyList();
      }

      return flightSegmentExecutor.canText(str, list);
   }

   @Subscribe
   public final void onPreAlt(PacketProcessEvent.Pre pre) {
      if (this.isRunning()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (this.canPacket(pre.getPacket(), player2.getId())) {
               flag = player2.isSprinting();
            }
         }
      }
   }

   private void handleLocalPlayerAlt(LocalPlayer player, PathSegment.Fly fly, FlightSegmentExecutor.Settings settings2) {
      settings = settings2;
      count = null;
      if (stopping != null) {
         stopping = null;
         currentCounter = 0;
         activeThreshold = Double.NEGATIVE_INFINITY;
         activeQueue.clear();
         secondaryActive = false;
      }

      this.handleLocalPlayerExtra(player, fly, null);
   }

   private boolean shouldSegmentExecutor() {
      return !RotationController.INSTANCE.hasState() && !RotationController.INSTANCE.isStateSecondary();
   }

   public static List collectItems(FlightSegmentExecutor flightSegmentExecutor, Vec3 vec, Vec3 vec2, List list, Function2 block, int idx, Object obj) {
      if ((idx & 8) != 0) {
         block = ((kotlin.jvm.functions.Function2) (_a0, _a1) -> FlightSegmentExecutor.canFlightSegmentExecutor((FlightSegmentExecutor)(flightSegmentExecutor), ((Vec3) _a0), ((Vec3) _a1)));
      }

      return flightSegmentExecutor.collectItems(vec, vec2, list, block);
   }

   private boolean isFlightRouteController(FlightRouteController flightRouteController) {
      Object player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = ((LocalPlayer) player);
         if (((settings != null) && (settings.isLast())) && player2.getAbilities().flying) {
            FlightSplineRoute flightState = flightRouteController.getFlightState();
            Vec3 vec = player2.position();
            int idx = flightRouteController.getCountPrimary() + 1;
            Iterable intRange = new IntRange(idx, Math.min(CollectionsKt.getLastIndex(flightState.getDistance()), idx + 3));
            ArrayList list = new ArrayList();

            for (Object item : intRange) {
               int index = ((Number)item).intValue();
               if (index != idx && flightState.resolveSlopeProfile(index - 1) == FlightSplineRoute.SlopeProfile.VERTICAL) {
                  break;
               }

               list.add(item);
            }

            List list2 = list;
            ListIterator listIterator = list2.listIterator(list2.size());

            while (true) {
               if (listIterator.hasPrevious()) {
                  Object obj = listIterator.previous();
                  int index2 = ((Number)obj).intValue();
                  if (!INSTANCE.isLocalPlayer(player2, vec, (Vec3)flightState.getDistance().get(index2))) {
                     continue;
                  }

                  player = obj;
                  break;
               }

               player = null;
               break;
            }

            Object intVal = (player);
            if ((java.lang.Integer)(player) != null) {
               int index3 = ((Integer) intVal);
               if (index3 == idx && flightRouteController.getPrimaryDistance() <= 0.3) {
                  return false;
               } else {
                  PathfinderSessionLogger.INSTANCE.applyText("fly shortcut from " + vec + " to " + flightState.getDistance().get(index3));
                  List list3 = CollectionsKt.plus(CollectionsKt.listOf(vec), CollectionsKt.drop(flightState.getDistance(), index3));
                  FlightSplineRoute flightSplineRoute = new FlightSplineRoute(list3);
                  Vec3 vec2 = (Vec3)CollectionsKt.last(list3);
                  boolean isEnabled = flightRouteController.isEnabled();
                  PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(player2.level(), player2);
                  boolean matched = isEnabled;
                  Vec3 vec3 = vec2;
                  FlightSplineRoute flightSplineRoute2 = flightSplineRoute;
                  playerPhysicsSimulator.applyPlayer(player2);
                  FlightRouteController.invokeWithDefaultsAlt(flightRouteController, flightSplineRoute2, vec3, matched, playerPhysicsSimulator, false, 16, null);
                  items = list3;
                  activeThreshold = flightRouteController.getDistance();
                  return true;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public final PathSegment.Fly resolveIsJoinClearRef(LocalPlayer player, PathSegment.Fly fly) {
      if (fly.isTakeoff() && fly.getPoints().size() >= 2 && !player.getAbilities().flying) {
         Vec3 vec3 = (Vec3)CollectionsKt.first(fly.getPoints());
         if (Math.hypot(vec3.x - player.getX(), vec3.z - player.getZ()) > 2.5) {
            return null;
         } else {
            Vec3 vec4 = player.position();
            Vec3 vec5 = (Vec3)fly.getPoints().get(1);
            Vec3 vec6 = vec5.subtract(vec4).multiply(1.0, 0.0, 1.0);
            Vec3 vec7 = player.getDeltaMovement().multiply(1.0, 0.0, 1.0);
            if (vec7.horizontalDistance() > 0.05 && vec7.dot(vec6) <= 0.0) {
               return null;
            } else {
               FlightObstructionChecker flightObstructionChecker2 = new FlightObstructionChecker(player.level(), player);
               Function2 block = (vec, vec2) -> FlightSegmentExecutor.canFlightObstructionChecker(flightObstructionChecker2, (Vec3) vec, (Vec3) vec2);
               Vec3 vec8 = vec4.add(0.0, flightObstructionChecker2.resolvePosition(vec4, FlightRouteController.COMPANION.resolveDistanceAlt(player)), 0.0);
               if ((Boolean)block.invoke(vec4, vec8) && (Boolean)block.invoke(vec4, vec5) && (Boolean)block.invoke(vec8, vec5)) {
                  List list = this.collectItems(vec4, player.getDeltaMovement(), CollectionsKt.drop(fly.getPoints(), 1), block);
                  if (list == null) {
                     list = CollectionsKt.plus(CollectionsKt.listOf(vec4), CollectionsKt.drop(fly.getPoints(), 1));
                  }

                  List list2 = list;
                  return PathSegment.Fly.copyWithDefaults(fly, list2, false, false, 6, null);
               } else {
                  return null;
               }
            }
         }
      } else {
         return null;
      }
   }

   private boolean isLocalPlayer(LocalPlayer player) {
      if (targetPosition == null) {
         return false;
      } else {
         Vec3 vec = targetPosition;
         if (!player.getAbilities().flying && player.onGround() && stopping == null) {
            Vec3 vec2 = new Vec3(vec.x - player.getX(), 0.0, vec.z - player.getZ());
            boolean matched = Math.abs(vec2.x) > 0.2 || Math.abs(vec2.z) > 0.2;
            boolean matched2 = primaryCounter > 0 && player.getDeltaMovement().horizontalDistance() > 0.01;
            if (matched || matched2) {
               int idx = primaryCounter++;
               if (idx < 40) {
                  this.handleLocalPlayer(player, vec2, matched);
                  return true;
               }
            }

            targetPosition = null;
            return false;
         } else {
            targetPosition = null;
            return false;
         }
      }
   }

   private List collectItems(Vec3 vec, Vec3 vec2, List list, Function2 block) {
      FlightSplineRoute flightSplineRoute = new FlightSplineRoute(list);
      if (flightSplineRoute.getDistance().size() == 1) {
         List list2;
         if ((Boolean)block.invoke(vec, flightSplineRoute.getDistance().get(0))) {
            Vec3[] vecs = new Vec3[]{vec, (Vec3)flightSplineRoute.getDistance().get(0)};
            list2 = CollectionsKt.listOf(vecs);
         } else {
            list2 = null;
         }

         return list2;
      } else {
         FlightSplineRoute.Projection projection = flightSplineRoute.resolveProjection(vec);
         Vec3 vec3 = ((Vec3)flightSplineRoute.getDistance().get(0)).subtract(vec).multiply(1.0, 0.0, 1.0);
         boolean matched = vec3.horizontalDistance() > 0.3
            && vec3.dot(vec2.multiply(1.0, 0.0, 1.0)) > 0.0
            && flightSplineRoute.resolveSlopeProfile(1) != FlightSplineRoute.SlopeProfile.VERTICAL;
         int idx = (projection.getSegment() != 0 || !(projection.getDistance() < 1.0E-6) || !(vec.distanceTo((Vec3)flightSplineRoute.getDistance().get(0)) > 0.3)) && !matched
            ? projection.getSegment() + 1
            : 0;
         if (idx == projection.getSegment() + 1
            && flightSplineRoute.resolveSlopeProfile(projection.getSegment()) == FlightSplineRoute.SlopeProfile.VERTICAL
            && projection.getDistance() - flightSplineRoute.resolveSplineRouteNowAlt(projection.getSegment()) < 1.0) {
            Vec3 vec4 = flightSplineRoute.resolvePosition(projection.getSegment());
            if (Math.hypot(vec.x - vec4.x, vec.z - vec4.z) > 0.2) {
               idx = projection.getSegment();
            }
         }

         while (
            ((1 <= idx) && (idx < CollectionsKt.getLastIndex(flightSplineRoute.getDistance())))
               && flightSplineRoute.resolveSlopeProfile(idx) != FlightSplineRoute.SlopeProfile.VERTICAL
               && flightSplineRoute.resolveSplineRouteNowAlt(idx) <= projection.getDistance() + 0.3
         ) {
            idx++;
         }

         List list3 = CollectionsKt.drop(flightSplineRoute.getDistance(), idx);
         if ((Boolean)block.invoke(vec, CollectionsKt.first(list3))) {
            return CollectionsKt.plus(CollectionsKt.listOf(vec), list3);
         } else if (idx > projection.getSegment() + 1 && (Boolean)block.invoke(vec, flightSplineRoute.getDistance().get(idx - 1))) {
            return CollectionsKt.plus(CollectionsKt.listOf(vec), CollectionsKt.drop(flightSplineRoute.getDistance(), idx - 1));
         } else if (projection.getPoint().distanceTo(vec) > 0.3
            && (Boolean)block.invoke(vec, projection.getPoint())
            && (Boolean)block.invoke(projection.getPoint(), CollectionsKt.first(list3))) {
            Vec3[] vecs2 = new Vec3[]{vec, projection.getPoint()};
            return CollectionsKt.plus(CollectionsKt.listOf(vecs2), list3);
         } else {
            return null;
         }
      }
   }

   private boolean canLocalPlayer(LocalPlayer player) {
      return player.onGround() || player.isInWater() || player.onClimbable();
   }

   private boolean canPacket(Packet packet, int idx) {
      return switch ((Object) (packet)) {
         case ClientboundSetEntityDataPacket _ -> ((ClientboundSetEntityDataPacket)packet).id() == idx;
         case ClientboundBundlePacket _ -> {
            Iterable iterable = ((ClientboundBundlePacket)packet).subPackets();
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               yield false;
            } else {
               for (Object item : iterable) {
                  Packet packet2 = (Packet)item;
                  if (packet2 instanceof ClientboundSetEntityDataPacket && ((ClientboundSetEntityDataPacket)packet2).id() == idx) {
                     yield true;
                  }
               }

               yield false;
            }
         }
         case null, default -> false;
      };
   }

   public static final boolean canFlightSegmentExecutor(FlightSegmentExecutor flightSegmentExecutor, Vec3 vec, Vec3 vec2) {
      return flightSegmentExecutor.hasPosition(vec, vec2);
   }

   public static final boolean canFlightObstructionChecker(FlightObstructionChecker flightObstructionChecker2, Vec3 vec, Vec3 vec2) {
      return flightObstructionChecker2.computePosition(vec, vec2, false, true);
   }

   private boolean hasPosition(Vec3 vec, Vec3 vec2) {
      return (flightObstructionChecker != null) && (flightObstructionChecker.computePosition(vec, vec2, false, true));
   }

   private boolean canLocalPlayerNow(LocalPlayer player) {
      return player.getDeltaMovement().horizontalDistance() < 0.05
         && (player.onGround() && !player.getAbilities().flying || Math.abs(player.getDeltaMovement().y) < 0.05);
   }

   private PlayerPhysicsSimulator resolveSimPlayerState(LocalPlayer player) {
      PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(player.level(), player);
      playerPhysicsSimulator.applyPlayer(player);
      playerPhysicsSimulator.setCachedEnabled(true);
      return playerPhysicsSimulator;
   }

   public final void updateSegmentExecutorSafe() {
      if (this.isRunning()) {
         FlightSegmentExecutor.Stopping stopping2 = stopping;
         if (stopping2 != null) {
            stopping = FlightSegmentExecutor.Stopping.copyWithDefaults(stopping2, null, null, 0, 5, null);
         } else {
            this.handleText("caller stop", null);
         }
      }
   }

   private void handleStopping(FlightSegmentExecutor.Stopping stopping2) {
      String reason = stopping2.getReason();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      PathfinderSessionLogger.INSTANCE.applyText("fly stopped: " + reason + " at " + (player != null ? player.position() : null));
      this.stopTask();
      Function1 callback = stopping2.getCallback();
      if (callback != null) {
         callback.invoke(stopping2.getReason());
      }
   }

   private void handleLocalPlayerExtra(LocalPlayer player, PathSegment.Fly fly, MovementInputDriver movementInputDriver) {
      if (flightController != null) {
         FlightRouteController flightRouteController = flightController;
         if (settings != null) {
            FlightSegmentExecutor.Settings settings2 = settings;
            isJoinClearRef = fly;
            int count2 = fly.getPoints().size();
            String str = fly.isTakeoff() ? "takeoff, " : "";
            String text = fly.isLand() ? "lands" : "hovers";
            Object obj = CollectionsKt.last(fly.getPoints());
            String text2 = text;
            String text3 = str;
            int idx = count2;
            PathfinderSessionLogger.INSTANCE.applyText("fly segment: " + idx + " points, " + text3 + text2 + " at " + obj);
            boolean matched = !player.getAbilities().flying && this.canLocalPlayer(player);
            if (matched) {
               threshold = FlightRouteController.COMPANION.resolveDistanceAlt(player);
            }

            List list;
            if (settings2.isRolling()) {
               list = fly.getPoints();
            } else if (matched) {
               Vec3 vec = (Vec3)CollectionsKt.first(fly.getPoints());
               targetPosition = player.onGround() && fly.isTakeoff() ? vec : null;
               primaryCounter = 0;
               Vec3 vec2 = player.position();
               double value = flightObstructionChecker != null ? flightObstructionChecker.resolvePosition(vec2, threshold) : 0.0;
               boolean hasPosition = this.hasPosition(vec2, vec2.add(0.0, value, 0.0));
               List list2 = fly.getPoints().size() > 2 ? CollectionsKt.drop(fly.getPoints(), 1) : fly.getPoints();
               list = hasPosition ? collectItems(this, vec2, player.getDeltaMovement(), list2, null, 8, null) : null;
               if (list == null) {
                  list = this.collectItems(vec2, value, fly.getPoints());
                  if (list == null) {
                     BlockPos pos = new BlockPos(Mth.floor(vec.x), Mth.ceil(vec.y - 0.01) - 1, Mth.floor(vec.z));
                     this.canText("takeoff blocked at " + vec2, CollectionsKt.listOf(pos));
                     return;
                  }
               }
            } else {
               targetPosition = null;
               double value2 = FlightRouteController.COMPANION.resolveDistancePrimary(this.resolveSimPlayerState(player));
               double value3 = value2 > player.getY()
                  ? player.getY() + (flightObstructionChecker != null ? flightObstructionChecker.resolvePosition(player.position(), value2 - player.getY()) : 0.0)
                  : value2;
               Vec3 vec3 = player.position().with(Axis.Y, value3);
               list = collectItems(this, vec3, player.getDeltaMovement(), fly.getPoints(), null, 8, null);
               if (list == null) {
                  canFlightSegmentExecutor(this, "the segment could not be joined at " + player.position(), null, 2, null);
                  return;
               }
            }

            List list3 = list;
            List list4 = fly.isLand()
               ? CollectionsKt.plus(CollectionsKt.dropLast(list3, 1), this.resolvePosition(player, (Vec3)CollectionsKt.last(list3)))
               : list3;
            FlightSplineRoute flightSplineRoute = new FlightSplineRoute(list4, settings2.isRolling());
            Vec3 vec4 = (Vec3)CollectionsKt.last(list4);
            boolean isLand = fly.isLand();
            PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(player.level(), player);
            boolean matched2 = isLand;
            Vec3 vec5 = vec4;
            FlightSplineRoute flightSplineRoute2 = flightSplineRoute;
            playerPhysicsSimulator.applyPlayer(player);
            flightRouteController.processFlightState(flightSplineRoute2, vec5, matched2, playerPhysicsSimulator, settings2.isRolling());
            if (movementInputDriver != null) {
               flightRouteController.applyMovementDriver(movementInputDriver);
            }

            items = list4;
            active = player.getAbilities().flying;
            secondaryActive = false;
            activeThreshold = flightRouteController.getDistance();
         }
      }
   }

   private void handleTextNow(String str) {
      if (this.isRunning()) {
         FlightSegmentExecutor.Stopping stopping2 = stopping;
         Function1 callback = stopping2 != null ? stopping2.getCallback() : (settings != null ? settings.getFailCallback() : null);
         PathfinderSessionLogger.INSTANCE.applyText("fly failed: " + str);
         this.stopTask();
         if (callback != null) {
            callback.invoke(str);
         }
      }
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      if (flag != null) {
         boolean matched = flag;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (this.canPacket(post.getPacket(), player2.getId())) {
               flag = null;
               if (player2.isSprinting() != matched) {
                  player2.setSprinting(matched);
               }
            }
         }
      }
   }

   @Subscribe(
      priority = -20
   )
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         int idx = activeCounter++;
         long nowNanos = System.nanoTime();
         activeLastTimestamp = 0L;
         counter = 0;
         PathExecutorProfiler.INSTANCE.updateExecutorProfiler();

         try {
            this.updateSegmentExecutorNow();
         } finally {
            if (selectedIndex != activeCounter) {
               RotationController.INSTANCE.resetState(activeComponent);
            }

            PathExecutorProfiler.INSTANCE.handleExecutorProfiler(nowNanos, activeLastTimestamp, counter, PathfindingSettingsFeature.INSTANCE.getPredictionBudget().doubleValue());
         }
      }
   }

   private void handleText(String str, Function1 callback) {
      if (stopping == null) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         FlightRouteController flightRouteController = flightController;
         if (player != null && flightRouteController != null && !this.canLocalPlayerNow(player)) {
            PathfinderSessionLogger.INSTANCE.applyText("fly stopping: " + str);
            count = null;
            stopping = new FlightSegmentExecutor.Stopping(str, callback);
            flightRouteController.processTarget();
         } else {
            PathfinderSessionLogger.INSTANCE.applyText("fly stop: " + str);
            this.stopTask();
            if (callback != null) {
               callback.invoke(str);
            }
         }
      }
   }

   private List collectItems(Vec3 vec, double doubleVal, List list) {
      if (list.size() < 2) {
         return null;
      } else {
         List list2 = CollectionsKt.drop(list, 1);
         Vec3 vec2 = vec.add(0.0, doubleVal, 0.0);
         if (!this.hasPosition(vec, vec2)) {
            return null;
         } else {
            return !this.hasPosition(vec2, (Vec3)CollectionsKt.first(list2)) && !this.hasPosition(vec, (Vec3)CollectionsKt.first(list2))
               ? null
               : CollectionsKt.plus(CollectionsKt.listOf(vec), list2);
         }
      }
   }

   public static final Rotation resolveRotationNow(float floatVal) {
      return INSTANCE.resolveRotation(floatVal);
   }

   public void handleFly(PathSegment.Fly fly, FlightSegmentExecutor.Settings settings2) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         Function1 failCallback = settings2.getFailCallback();
         if (failCallback != null) {
            failCallback.invoke("No player");
         }
      } else {
         LocalPlayer player2 = player;
         if (this.isRunning() && flightController != null) {
            this.handleLocalPlayerAlt(player2, fly, settings2);
         } else {
            this.stopIfRunning();
            if (player2.getAbilities().mayfly && !player2.isSpectator() && !player2.noPhysics) {
               PathfinderSessionLogger.INSTANCE.processTargetPrimary();
               flightObstructionChecker = new FlightObstructionChecker(player2.level(), player2);
               settings = settings2;
               this.setRunning(true);
               currentCounter = 0;
               lastTimestamp = System.nanoTime();
               FlightRouteController flightRouteController = new FlightRouteController(
                  new FlightSplineRoute(CollectionsKt.listOf(player2.position())),
                  (Vec3)CollectionsKt.last(fly.getPoints()),
                  false,
                  flightObstructionChecker,
                  new MovementInputDriver(player2.getYRot(), player2.getXRot(), lastTimestamp),
                  !player2.getAbilities().flying && !this.canLocalPlayer(player2)
               );
               flightRouteController.processTarget();
               flightController = flightRouteController;
               this.handleLocalPlayerExtra(player2, fly, settings2.getMotor());
            } else {
               Function1 failCallback2 = settings2.getFailCallback();
               if (failCallback2 != null) {
                  failCallback2.invoke("Can't fly here");
               }
            }
         }
      }
   }

   private boolean isMovementInputDriver(MovementInputDriver movementInputDriver) {
      return !movementInputDriver.getSecondaryNestedState().isActive() || movementInputDriver.getSecondaryNestedState() == component && selectedIndex >= activeCounter - 1;
   }

   @Subscribe
   public final void onPostAlt(PacketProcessEvent.Post post) {
      if (this.isRunning() && post.getPacket() instanceof ClientboundPlayerPositionPacket) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (flightController != null) {
               FlightRouteController flightRouteController = flightController;
               activeQueue.addLast(activeCounter);

               while (!activeQueue.isEmpty() && activeCounter - ((Number)activeQueue.first()).intValue() > 40) {
                  activeQueue.removeFirst();
               }

               if (!PathfindingEngine.INSTANCE.shouldPathfindingEngineCached()) {
                  MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                  secondaryCounter = 1;
               }

               PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(player2.level(), player2);
               playerPhysicsSimulator.applyPlayer(player2);
               flightRouteController.applyPlayerPhysicsSimulator(playerPhysicsSimulator);
               double distance = flightRouteController.getFlightState().resolveProjection(player2.position()).getPoint().distanceTo(player2.position());
               Vec3 vec = player2.position();
               boolean matched = primaryActive;
               int count2 = activeQueue.size();
               boolean matched2 = matched;
               Vec3 vec2 = vec;
               PathfinderSessionLogger.INSTANCE.applyText("fly correction to " + vec2 + ": minor=" + matched2 + " offRoute=" + distance + " streak=" + count2);
               if (stopping != null) {
                  flightRouteController.processTarget();
               } else if (activeQueue.size() > 3) {
                  activeQueue.clear();
                  flightRouteController.processTarget();
                  secondaryActive = true;
               } else if (!primaryActive && distance > 3.0) {
                  canFlightSegmentExecutor(this, "teleported off the segment", null, 2, null);
               }

               activeTargetPosition = null;
               primaryActive = false;
            }
         }
      }
   }


   public static final class Settings {
      public final Runnable callback;
      public final Function1 failCallback;
      public final Function2 replan;
      public final boolean last;
      public final MovementInputDriver motor;
      public final boolean rolling;

      public final boolean isLast() {
         return this.last;
      }

      public final MovementInputDriver getMotor() {
         return this.motor;
      }

      public Settings(Runnable callback2, Function1 failCallback2, Function2 replan2, boolean last2, MovementInputDriver motor2, boolean rolling2) {
         this.callback = callback2;
         this.failCallback = failCallback2;
         this.replan = replan2;
         this.last = last2;
         this.motor = motor2;
         this.rolling = rolling2;
      }

      public Settings() {
         this(null, null, null, false, null, false, 63, null);
      }

      public Settings(Runnable task, Function1 callback2, Function2 block, boolean flag2, MovementInputDriver movementInputDriver, boolean flag3, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            task = null;
         }

         if ((idx & 2) != 0) {
            callback2 = null;
         }

         if ((idx & 4) != 0) {
            block = null;
         }

         if ((idx & 8) != 0) {
            flag2 = false;
         }

         if ((idx & 16) != 0) {
            movementInputDriver = null;
         }

         if ((idx & 32) != 0) {
            flag3 = false;
         }

         this(task, callback2, block, flag2, movementInputDriver, flag3);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FlightSegmentExecutor.Settings)) {
            return false;
         } else {
            FlightSegmentExecutor.Settings settings2 = (FlightSegmentExecutor.Settings)other;
            if (!Objects.equals(this.callback, settings2.callback)) {
               return false;
            } else if (!Objects.equals(this.failCallback, settings2.failCallback)) {
               return false;
            } else if (!Objects.equals(this.replan, settings2.replan)) {
               return false;
            } else if (this.last != settings2.last) {
               return false;
            } else {
               return (Objects.equals(this.motor, settings2.motor)) && (this.rolling == settings2.rolling);
            }
         }
      }

      @Override
      public String toString() {
         boolean rolling2 = this.rolling;
         MovementInputDriver motor2 = this.motor;
         boolean last2 = this.last;
         Function2 replan2 = this.replan;
         Function1 failCallback2 = this.failCallback;
         Runnable callback2 = this.callback;
         return "Settings(callback=" + callback2 + ", failCallback=" + failCallback2 + ", replan=" + replan2 + ", last=" + last2 + ", motor=" + motor2 + ", rolling=" + rolling2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.callback == null ? 0 : this.callback.hashCode();
         idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
         idx = idx * 31 + (this.replan == null ? 0 : this.replan.hashCode());
         idx = idx * 31 + Boolean.hashCode(this.last);
         idx = idx * 31 + (this.motor == null ? 0 : this.motor.hashCode());
         return idx * 31 + Boolean.hashCode(this.rolling);
      }

      public final boolean isRolling() {
         return this.rolling;
      }

      public final Function2 getReplan() {
         return this.replan;
      }

      public final Function1 getFailCallback() {
         return this.failCallback;
      }

      public final Runnable getCallback() {
         return this.callback;
      }
   }

   public static final class Stopping {
      public final String reason;
      public final Function1 callback;
      public int ticks;

      public final void setTicks(int ticks2) {
         this.ticks = ticks2;
      }

      public final Function1 getCallback() {
         return this.callback;
      }

      public final int getTicks() {
         return this.ticks;
      }

      public Stopping(String reason2, Function1 callback2, int ticks2) {
         this.reason = reason2;
         this.callback = callback2;
         this.ticks = ticks2;
      }

      public Stopping(String str, Function1 callback2, int idx, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 4) != 0) {
            idx = 0;
         }

         this(str, callback2, idx);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FlightSegmentExecutor.Stopping)) {
            return false;
         } else {
            FlightSegmentExecutor.Stopping stopping2 = (FlightSegmentExecutor.Stopping)other;
            if (!Objects.equals(this.reason, stopping2.reason)) {
               return false;
            } else {
               return (Objects.equals(this.callback, stopping2.callback)) && (this.ticks == stopping2.ticks);
            }
         }
      }

      @Override
      public String toString() {
         int ticks2 = this.ticks;
         Function1 callback2 = this.callback;
         String reason2 = this.reason;
         return "Stopping(reason=" + reason2 + ", callback=" + callback2 + ", ticks=" + ticks2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.reason.hashCode();
         idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
         return idx * 31 + Integer.hashCode(this.ticks);
      }

      public final String getReason() {
         return this.reason;
      }

      public static FlightSegmentExecutor.Stopping copyWithDefaults(FlightSegmentExecutor.Stopping stopping2, String str, Function1 callback2, int idx, int index, Object obj) {
         if ((index & 1) != 0) {
            str = stopping2.reason;
         }

         if ((index & 2) != 0) {
            callback2 = stopping2.callback;
         }

         if ((index & 4) != 0) {
            idx = stopping2.ticks;
         }

         return stopping2.resolveStopping(str, callback2, idx);
      }

      public final FlightSegmentExecutor.Stopping resolveStopping(String str, Function1 callback2, int idx) {
         return new FlightSegmentExecutor.Stopping(str, callback2, idx);
      }
   
      public Stopping(String str, kotlin.jvm.functions.Function1 callback2) {
         this(str, callback2, 0, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
