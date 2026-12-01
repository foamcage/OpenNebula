package zip.nebula.client.feature.farming.pest;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.CharsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.hunting.AutoLassoFeature;
import zip.nebula.client.mixins.world.MixinEntity;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.flight.FlightSegmentExecutor;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.core.RotationTargetKind;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.PestMacroFeature;

/** Extracted helper routines for {@link PestVacuumController}. */
final class PestVacuumTasks {
    private PestVacuumTasks() {}

    static void onStart(PestVacuumController self, ClientTickEvent.Start start) {
      boolean flag = false;
      Pair pair2 = null;
      Pair pair3 = null;
      boolean matched = false;
      self.processTargetSecondary();
      if (self.isRunning()) {
         self.resolveMACROREOCCURRINGSTATS().processTarget();
         Object player = MinecraftAccessor.getPlayer();
         if (player == null) {
            self.processText("Player unavailable.");
         } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
               self.processText("Left Garden.");
            } else if (PestVacuumController.alternateCount == 0) {
               self.processTarget();
            } else {
               Sequence sequence = MobHeadTextureUtil.getSequence();
               int idx = 0;

               for (Object item : KotlinResultUtils.iterable(sequence)) {
                  label490: {
                     Entity entity = (Entity)item;
                     if (entity.isAlive()) {
                        Integer intVal = (Integer)PestVacuumController.lookupMap.get(entity.getId());
                        if ((intVal != null ? intVal : 0) >= 2) {
                           flag = true;
                           break label490;
                        }
                     }

                     flag = false;
                  }

                  if (flag) {
                     if (++idx < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               if (idx > 0 && idx >= PestVacuumController.alternateCount) {
                  PestVacuumController.extendedLastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(2, DurationUnit.MINUTES));
                  self.processText("Couldn't reach " + idx + " pests, continuing farming.");
               } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
                  MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                  InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
               } else {
                  if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && !HotbarSlotStack.INSTANCE.isTextPrimary("pest-macro")) {
                     if (!self.hasState()) {
                        return;
                     }

                     PathfindingEngine.INSTANCE.updatePathfindingEngine();
                  }

                  int index;
                  if (self.isState() && PestVacuumController.secondaryNestedState == PestVacuumController.Mode.KILLING && PestVacuumController.pair != null) {
                     Integer lasso = LassoPestsFeature.INSTANCE.getLASSO();
                     if (lasso == null) {
                        self.processText("You lost lasso in the hotbar!");
                        return;
                     }

                     index = lasso;
                  } else {
                     index = PestVacuumController.primaryCount;
                  }

                  int index2 = index;
                  if (!HotbarSlotStack.INSTANCE.isCount(index2, "pest-macro")) {
                     HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, index2, "pest-macro", null, 4, null);
                  } else if (PestVacuumController.primaryNestedState.isPathOnly()) {
                     label363: {
                        if (PestVacuumController.pair != null) {
                           Pair pair4 = PestVacuumController.pair;
                           pair2 = ((ArmorStand)pair4.getFirst()).isAlive()
                                 && !((ArmorStand)pair4.getFirst()).isRemoved()
                                 && MobHeadTextureUtil.matchesEntityAlt((Entity)pair4.getFirst())
                                 && PestVacuumController.invokeWithDefaults(PestVacuumController.INSTANCE, (ArmorStand)pair4.getFirst(), PestVacuumController.primaryNestedState.getFov(), 0.0, 4, null)
                              ? pair4
                              : null;
                           if (pair2 != null) {
                              break label363;
                           }
                        }

                        Pair pair5 = self.resolvePair(PestVacuumController.primaryNestedState.getFov(), PestVacuumController.distance);
                        if (pair5 != null) {
                           Pair pair6 = pair5;
                           PestVacuumController.pair = pair6;
                           PestVacuumController.INSTANCE.logPestMacroExtra(PestVacuumController.Mode.KILLING);
                           pair2 = pair6;
                        } else {
                           pair2 = null;
                        }
                     }

                     Pair pair7 = pair2;
                     if (pair7 == null) {
                        self.processTarget();
                     } else {
                        self.registerArmorStand((ArmorStand)pair7.getFirst(), (PestType)pair7.getSecond());
                     }
                  } else if (PestVacuumController.secondaryNestedState == PestVacuumController.Mode.WAITING_FOR_TELEPORT) {
                     MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                     if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), PestVacuumController.secondaryLastUpdateInstant), DurationKt.toDuration(10, DurationUnit.SECONDS))
                        > 0) {
                        PestVacuumController.extendedLastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(30, DurationUnit.SECONDS));
                        self.processText("Unable to leave the obstructed farm via Barn. Retrying in 30 seconds.");
                     }
                  } else if (System.INSTANCE.now().compareTo(PestVacuumController.alternateLastUpdateInstant) < 0 || System.INSTANCE.now().compareTo(PestVacuumController.fallbackLastUpdateInstant) < 0) {
                     MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                  } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine() && self.computeCount(player2.position()) != 0 && self.isStatePrimary() && !self.hasState()) {
                     self.processText("pests beneath the farm ceiling", true);
                  } else if (PathfindingEngine.INSTANCE.hasPathfindingEngine()
                     || self.computeCount(player2.position()) == 0
                     || player2.getPose() != Pose.SLEEPING && player2.getPose() != Pose.FALL_FLYING && (player2.getPose() != Pose.SWIMMING || !player2.isInWater())) {
                     label452: {
                        if (PestVacuumController.pair != null) {
                           Pair pair8 = PestVacuumController.pair;
                           pair3 = ((ArmorStand)pair8.getFirst()).isAlive()
                                 && !((ArmorStand)pair8.getFirst()).isRemoved()
                                 && MobHeadTextureUtil.matchesEntityAlt((Entity)pair8.getFirst())
                              ? pair8
                              : null;
                           if (pair3 != null) {
                              break label452;
                           }
                        }

                        Pair pair9 = PestVacuumController.invokeWithDefaults(self, 0.0, 0.0, 3, null);
                        if (pair9 != null) {
                           Pair pair10 = pair9;
                           PestVacuumController.pair = pair10;
                           PestVacuumController.position = null;
                           PestVacuumController.secondaryCount = 0;
                           PestVacuumController.lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
                           Integer intVal2 = PestVacuumController.INSTANCE.computeCount(((ArmorStand)pair10.getFirst()).position());
                           int index3 = intVal2.intValue();
                           PestVacuumController.index = index3 > 0 ? intVal2 : null;
                           PestVacuumController.secondaryItems.clear();
                           PestVacuumController.primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
                           PestVacuumController.INSTANCE.logPestMacroExtra(PestVacuumController.Mode.KILLING);
                           String displayName = ((PestType)pair10.getSecond()).getDisplayName();
                           int id = ((ArmorStand)pair10.getFirst()).getId();
                           String text = "%.1f";
                           Object[] objs = new Object[]{((ArmorStand)pair10.getFirst()).distanceTo(MinecraftAccessor.getPlayer())};
                           String formatted = String.format(text, objs);
                           int index4 = id;
                           String text2 = displayName;
                           NebulaChatLogger.logText("Pest Macro", "Targeting " + text2 + " #" + index4 + ", distance " + formatted);
                           pair3 = pair10;
                        } else {
                           pair3 = null;
                        }
                     }

                     Pair pair11 = pair3;
                     if (pair11 != null) {
                        self.registerArmorStand((ArmorStand)pair11.getFirst(), (PestType)pair11.getSecond());
                     } else {
                        if (PestVacuumController.secondaryNestedState == PestVacuumController.Mode.FLYING_TO_PLOT && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                           Vec3 vec;
                           if (PestVacuumController.index != null) {
                              int index5 = PestVacuumController.index.intValue();
                              vec = self.createPosition(index5);
                           } else {
                              vec = null;
                           }

                           Vec3 vec2 = vec;
                           if (vec2 == null || WorldUtils.horizontalDistance(player2.position(), vec2) > 10.0) {
                              return;
                           }

                           NebulaChatLogger.logText("Pest Macro", "Near the center of Plot " + PestVacuumController.index + ", looking for pests from here");
                           PathfindingEngine.INSTANCE.updatePathfindingEngine();
                           PestVacuumController.index = null;
                           self.logPestMacroExtra(PestVacuumController.Mode.TRACKING);
                           PestVacuumController.primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
                           PestVacuumController.internalLastUpdateInstant = null;
                        }

                        if (PestVacuumController.secondaryNestedState == PestVacuumController.Mode.KILLING) {
                           RotationController.INSTANCE.stopIfRunning();
                        }

                        if (PestVacuumController.pair != null) {
                           NebulaChatLogger.logText(
                              "Pest Macro", "Lost target #" + ((ArmorStand)PestVacuumController.pair.getFirst()).getId() + ", waiting for plot refresh"
                           );
                           PestVacuumController.secondaryPair = TuplesKt.to(
                              RotationController.invokeWithDefaults(RotationController.INSTANCE, 10.0F, 0.6, 0.0, null, 0.0, 28, null),
                              Rotation.COMPANION.getRotationSecondary()
                           );
                           PestVacuumController.fallbackLastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(2, DurationUnit.SECONDS));
                           MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                           InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
                           PestVacuumController.pair = null;
                           PestVacuumController.position = null;
                        } else {
                           PestVacuumController.pair = null;
                           PestVacuumController.position = null;
                           InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
                           idx = PestVacuumController.index != null ? PestVacuumController.index : self.computeCount(player2.position());
                           Object intVal3;
                           if (PestVacuumController.primaryItemSet.contains(idx)) {
                              intVal3 = idx;
                           } else {
                              Iterable iterable = PestVacuumController.primaryItemSet;
                              Iterator it = iterable.iterator();
                              if (!it.hasNext()) {
                                 player = null;
                              } else {
                                 Object obj = it.next();
                                 if (!it.hasNext()) {
                                    player = obj;
                                 } else {
                                    int index6 = ((Number)obj).intValue();
                                    double distSq = PestVacuumController.INSTANCE.createPosition(index6).distanceToSqr(player2.position());

                                    do {
                                       Object item2 = it.next();
                                       int index7 = ((Number)item2).intValue();
                                       double distSq2 = PestVacuumController.INSTANCE.createPosition(index7).distanceToSqr(player2.position());
                                       if (Double.compare(distSq, distSq2) > 0) {
                                          obj = item2;
                                          distSq = distSq2;
                                       }
                                    } while (it.hasNext());

                                    player = obj;
                                 }
                              }

                              intVal3 = (player);
                           }

                           Integer intVal4 = ((Integer) intVal3);
                           boolean matched2 = KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), PestVacuumController.primaryLastUpdateInstant), PestVacuumController.TIMEOUT_DURATION)
                              >= 0;
                           if (intVal4 != null
                              && matched2
                              && self.resolvePositionPrimary() == null
                              && PestVacuumController.secondaryNestedState != PestVacuumController.Mode.FLYING_TO_GUESS
                              && (self.computeCount(player2.position()) != intVal4 || PestVacuumController.secondaryNestedState == PestVacuumController.Mode.FLYING_TO_PLOT)
                              && player2.position().distanceTo(self.createPosition(intVal4)) > 2.5) {
                              if (PestVacuumController.secondaryNestedState == PestVacuumController.Mode.FLYING_TO_PLOT) {
                                 Integer intVal5 = PestVacuumController.index;
                                 int index8 = intVal4;
                                 if (intVal5 != null && intVal5 == index8) {
                                    return;
                                 }
                              }

                              self.processCount(intVal4);
                           } else {
                              Vec3 vec3 = matched2 ? self.resolvePositionPrimary() : self.resolvePosition();
                              if (vec3 != null) {
                                 Vec3 vec4 = player2.position().distanceTo(vec3) > 4.0 ? vec3 : null;
                                 if (vec4 != null) {
                                    if (PestVacuumController.secondaryNestedState != PestVacuumController.Mode.FLYING_TO_GUESS
                                       || (PestVacuumController.primaryPosition != null ? PestVacuumController.primaryPosition.distanceTo(vec4) : Double.MAX_VALUE) > (matched2 ? 4.0 : 8.0)) {
                                       PestVacuumController.INSTANCE.logPestMacroExtra(PestVacuumController.Mode.FLYING_TO_GUESS);
                                       PestVacuumController.primaryPosition = vec4;
                                       String text3 = matched2 ? "" : " (trail still drawing)";
                                       NebulaChatLogger.logText("Pest Macro", "Following tracker to " + vec4 + text3);
                                       SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec4.add(0.0, 2.0, 0.0));
                                       MacroTravelSettings travelConfig = PestMacroFeature.INSTANCE.getTravelConfig();
                                       PathfindingEngine.FlySettings flySettings = PestVacuumController.nestedState;
                                       Runnable task = PestVacuumController::resetStatePrimary;
                                       PathfindingEngine.INSTANCE.handlePathOptions(
                                          spatialTarget,
                                          travelConfig,
                                          new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> PestVacuumController.resolvePestTracker((java.lang.String) str)), ((kotlin.jvm.functions.Function1) pathPlan -> PestVacuumController.resolvePosition(vec4, (PathPlan) pathPlan)), flySettings)
                                       );
                                    }

                                    return;
                                 }
                              }

                              if (matched2) {
                                 vec3 = self.resolvePositionPrimary();
                                 if (vec3 != null) {
                                    Vec3 vec5 = vec3;
                                    Sequence sequence2 = MobHeadTextureUtil.getSequence();
                                    Iterator it2 = sequence2.iterator();

                                    player = null;
                                    while (it2.hasNext()) {

                                       Object item3;
                                       label394: {
                                          item3 = it2.next();
                                          Entity entity2 = (Entity)item3;
                                          if (entity2.isAlive()) {
                                             Integer intVal6 = (Integer)PestVacuumController.lookupMap.get(entity2.getId());
                                             if ((intVal6 != null ? intVal6 : 0) >= 2 && entity2.position().distanceTo(vec5) < 3.0) {
                                                matched = true;
                                                break label394;
                                             }
                                          }

                                          matched = false;
                                       }

                                       if (matched) {
                                          player = item3;
                                          break;
                                       }
                                    }

                                    Entity entity3 = ((LocalPlayer) player);
                                    if (entity3 != null) {
                                       PestVacuumController.extendedLastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(2, DurationUnit.MINUTES));
                                       PestVacuumController.INSTANCE.processText("The Pest Tracker leads to a pest that couldn't be reached, continuing farming.");
                                       return;
                                    }
                                 }

                                 PathfindingEngine.INSTANCE.updatePathfindingEngine();
                                 PestVacuumController.secondaryItems.clear();
                                 if (intVal4 != null && self.computeCount(player2.position()) != intVal4) {
                                    self.processCount(intVal4);
                                    return;
                                 }

                                 PestVacuumController.primaryLastUpdateInstant = System.INSTANCE.now();
                                 self.logPestMacroExtra(PestVacuumController.Mode.TRACKING);
                                 NebulaChatLogger.logText("Pest Macro", "Using Pest Tracker from " + player2.position());
                                 InputController.INSTANCE.leftClick();
                              }
                           }
                        }
                     }
                  } else {
                     PestVacuumController.invokeWithDefaultsAlt(self, "pests while " + player2.getPose().name().toLowerCase(Locale.ROOT), false, 2, null);
                  }
               }
            }
         }
      }
   }

    static void registerArmorStand(PestVacuumController self, ArmorStand armorStand2, PestType pestType) {
      Vec3 vec = armorStand2.position().add(0.0, (double)armorStand2.getBbHeight() - 0.3, 0.0);
      double distance = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec);
      if (PestVacuumController.primaryNestedState.isPathOnly()) {
         if (PestVacuumController.invokeWithDefaults(self, armorStand2, PestVacuumController.primaryNestedState.getFov(), 0.0, 4, null)) {
            self.processArmorStand(armorStand2, vec);
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
         }
      } else {
         if (self.isState()) {
            LassoPestsFeature.INSTANCE.resetEntity(armorStand2);
         }

         if (self.isState()) {
            ArmorStand armorStand3 = AutoLassoFeature.INSTANCE.getArmorStand();
            if ((armorStand3 != null) && (!armorStand3.isRemoved())) {
               return;
            }
         }

         if (self.isState() && LassoPestsFeature.INSTANCE.isStatePrimary()) {
            if (AutoLassoFeature.INSTANCE.getArmorStandAlt() != null) {
               PathfindingEngine.INSTANCE.updatePathfindingEngine();
               PestVacuumController.secondaryCount = 0;
            }

            if (!LassoPestsFeature.INSTANCE.isPosition(vec)) {
               AutoLassoFeature.INSTANCE.updateAutoLassoNow();
            }
         } else {
            if (self.isState() && distance < 10.0) {
               PestVacuumController.secondaryCount++;
               if ((double)PestVacuumController.secondaryCount > LassoPestsFeature.INSTANCE.getTimeout().doubleValue() * (double)20) {
                  NebulaChatLogger.processText(
                     "Pest Macro",
                     "Couldn't lasso the " + pestType.getDisplayName() + " in " + LassoPestsFeature.INSTANCE.getTimeout().intValue() + "s, using the vacuum on it"
                  );
                  PestVacuumController.itemSet.add(armorStand2.getId());
                  PestVacuumController.position = null;
                  return;
               }

               boolean flag = armorStand2 != PestVacuumController.armorStand;
               PestVacuumController.armorStand = armorStand2;
               if (LassoPestsFeature.INSTANCE.isEntity(armorStand2, vec, pestType, flag)) {
                  String displayName = pestType.getDisplayName();
                  int id = armorStand2.getId();
                  String text = "%.1f";
                  Object[] objs = new Object[]{distance};
                  String formatted = String.format(text, objs);
                  int idx = id;
                  String text2 = displayName;
                  NebulaChatLogger.logText("Pest Macro", "Throwing lasso at " + text2 + " #" + idx + ", distance " + formatted);
                  PestVacuumController.position = null;
                  return;
               }

               if (!LassoPestsFeature.INSTANCE.hasState()) {
                  self.processArmorStand(armorStand2, vec);
               }

               if (distance < 8.5 && LassoPestsFeature.INSTANCE.isPositionPrimary(vec)) {
                  PestVacuumController.position = null;
                  PathfindingEngine.INSTANCE.updatePathfindingEngine();
                  return;
               }
            } else if (distance < self.resolveDistance() + 6.0) {
               self.processArmorStand(armorStand2, vec);
            } else {
               self.resolveTargetPrimary();
            }

            if (!self.isState() && !(distance >= PestVacuumController.distance - (MinecraftAccessor.getInstance().options.keyUse.isDown() ? 0.7 : 1.4))) {
               if (PestVacuumController.position != null || PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                  String displayName2 = pestType.getDisplayName();
                  int id2 = armorStand2.getId();
                  String text3 = "%.1f";
                  Object[] objs2 = new Object[]{distance};
                  String formatted2 = String.format(text3, objs2);
                  int index = id2;
                  String text4 = displayName2;
                  NebulaChatLogger.logText("Pest Macro", "In vacuum range of " + text4 + " #" + index + ", distance " + formatted2);
               }

               self.logPestMacro(false);
               PestVacuumController.position = null;
               PathfindingEngine.INSTANCE.updatePathfindingEngine();
               InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
            } else {
               InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
               Vec3 vec2 = self.isState() ? LassoPestsFeature.INSTANCE.resolvePositionAlt(armorStand2, vec, pestType) : vec;
               boolean matched;
               if (PestVacuumController.secondaryPosition != null) {
                  Vec3 vec3 = PestVacuumController.secondaryPosition;
                  matched = vec3.subtract(MinecraftAccessor.getPlayer().position()).dot(vec2.subtract(MinecraftAccessor.getPlayer().position()))
                     < 0.0;
               } else {
                  matched = false;
               }

               boolean matched2 = matched;
               if (PestVacuumController.position == null
                  || PestVacuumController.position.distanceTo(vec2) > 4.0
                  || matched2
                  || !PathfindingEngine.INSTANCE.hasPathfindingEngine() && System.INSTANCE.now().compareTo(PestVacuumController.lastUpdateInstant) >= 0) {
                  String text5 = PathfindingEngine.INSTANCE.hasPathfindingEngine() ? "Replanning" : "Approaching";
                  String displayName3 = pestType.getDisplayName();
                  int id3 = armorStand2.getId();
                  String text6 = "%.1f";
                  Object[] objs3 = new Object[]{distance};
                  String formatted3 = String.format(text6, objs3);
                  int index2 = id3;
                  String text7 = displayName3;
                  NebulaChatLogger.logText("Pest Macro", text5 + " " + text7 + " #" + index2 + ", distance " + formatted3 + ", position " + vec);
                  PestVacuumController.position = vec2;
                  PestVacuumController.secondaryPosition = null;
                  Vec3 vec4 = self.resolvePosition(vec2);
                  if (vec4 == null) {
                     Vec3 vec5 = self.resolvePosition(vec);
                     vec4 = !Objects.equals(vec2, vec) ? vec5 : null;
                  }

                  Vec3 vec6 = vec4;
                  if (vec6 == null) {
                     PathfindingEngine.INSTANCE.updatePathfindingEngine();
                     PestVacuumController.lastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(1, DurationUnit.SECONDS));
                     NebulaChatLogger.logText(
                        "Pest Macro", "No clear approach position around " + pestType.getDisplayName() + " #" + armorStand2.getId() + ", retrying"
                     );
                     return;
                  }

                  PestVacuumController.secondaryPosition = vec6;
                  SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec6);
                  MacroTravelSettings travelConfig = PestMacroFeature.INSTANCE.getTravelConfig();
                  PathfindingEngine.FlySettings flySettings = PestVacuumController.nestedState;
                  Runnable task = () -> PestVacuumController.logPestMacroAlt(vec6);
                  PathfindingEngine.INSTANCE.handlePathOptions(
                     spatialTarget,
                     travelConfig,
                     new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> PestVacuumController.resolvePestType(pestType, armorStand2, (java.lang.String) str)), ((kotlin.jvm.functions.Function1) pathPlan -> PestVacuumController.resolvePositionPrimary(vec6, (PathPlan) pathPlan)), flySettings)
                  );
               }
            }
         }
      }
   }

    static Vec3 resolvePosition(PestVacuumController self, Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec2 = new Vec3(0.0, (double)player.getEyeHeight(), 0.0);
      double value = self.isState() ? 6.666666666666667 : RangesKt.coerceAtLeast(PestVacuumController.distance - 3.5, 3.0);
      List list = new ArrayList();
      Vec3 vec3 = vec;
      int idx = (int)value + 1;
      int x = (int)vec.x;
      int y = (int)vec.y;
      int z = (int)vec.z;
      double value2 = value * value;
      int index = x - idx;
      int index2 = y - idx;
      int index3 = z - idx;
      int index4 = x + idx;
      int index5 = y + idx;
      int index6 = z + idx;
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
          boolean matched;
          label192: {
             BlockState blockState = mutableBlockEntry.state;

             BlockPos pos = mutableBlockEntry.pos;
             double value3 = (double)pos.getX() + 0.5 - vec3.x;
             double value4 = (double)pos.getY() + 0.5 - vec3.y;
             double value5 = (double)pos.getZ() + 0.5 - vec3.z;
             if (value3 * value3 + value4 * value4 + value5 * value5 <= value2) {
                Vec3 vec4 = WorldUtils.bottomCenterOf(pos);
                int y2 = pos.getY();
                if (((68 <= y2) && (y2 < 91))
                   && vec4.distanceTo(vec) >= 1.5
                   && vec4.add(vec2).distanceTo(vec) < value
                   && MinecraftAccessor.getLevel()
                      .noCollision(player, ((MixinEntity)player).nebulaClient$getDimensions().makeBoundingBox(vec4))) {
                   matched = true;
                   break label192;
                }
             }

             matched = false;
          }
          if (matched) {
             list.add(mutableBlockEntry.toImmutablePos());
          }
      });

      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         BlockPos pos2 = (BlockPos)item;
         double value6 = WorldUtils.getBlockStateOrCached(pos2.below(2)).getCollisionShape(MinecraftAccessor.getLevel(), pos2.below(2)).isEmpty()
            ? 0.0
            : 4.0;
         Vec3 vec5 = WorldUtils.bottomCenterOf(pos2);
         double value7 = WorldUtils.bottomCenterOf(pos2).distanceTo(player.position()) + Math.abs((double)pos2.getY() - player.getY()) + value6;
         Sequence sequence = BlockQueryUtil.boxPositions(pos2.offset(-1, -1, -1), pos2.offset(1, 1, 1));
         double value8 = value7;
         Vec3 vec6 = vec5;
         index2 = 0;

         for (Object item2 : KotlinResultUtils.iterable(sequence)) {
            BlockPos pos3 = (BlockPos)item2;
            if (!WorldUtils.getBlockStateOrCached(pos3).getCollisionShape(MinecraftAccessor.getLevel(), pos3).isEmpty()) {
               if (++index2 < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         list2.add(TuplesKt.to(vec6, value8 + (double)index2 * 2.0));
      }

      iterable = (List)list2;
      iterable = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair2 = (Pair)_cmpA1;
         Comparable cmpSecond = (Double)cmpPair2.getSecond();
         cmpPair2 = (Pair)_cmpB1;
         Comparable cmpComparable = cmpSecond;
         return ComparisonsKt.compareValues(cmpComparable, (Double)cmpPair2.getSecond());
      }));
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item3 : iterable) {
         Pair pair2 = (Pair)item3;
         list3.add((Vec3)pair2.getFirst());
      }

      List list4 = (List)list3;
      Iterable iterable2 = list4;
      Iterator it = iterable2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item4 = it.next();
         Vec3 vec7 = (Vec3)item4;
         if (PestVacuumController.INSTANCE.isPosition(vec7.add(vec2), vec) && PestVacuumController.INSTANCE.isPosition(player.getEyePosition(), vec7.add(vec2))) {
            obj = item4;
            break;
         }
      }

      obj = (Vec3)obj;
      if ((Vec3)obj == null) {
         Iterable iterable3 = list4;
         Iterator it2 = iterable3.iterator();

         obj = null;
         while (it2.hasNext()) {

            Object item5 = it2.next();
            Vec3 vec8 = (Vec3)item5;
            if (PestVacuumController.INSTANCE.isPosition(vec8.add(vec2), vec)) {
               obj = item5;
               break;
            }
         }

         obj = (Vec3)obj;
         if ((Vec3)obj == null) {
            Object item6 = CollectionsKt.firstOrNull(list4);
            Vec3 vec9 = (Vec3)item6;
            obj = (Vec3)(!PestVacuumController.INSTANCE.isState() ? item6 : null);
         }
      }

      Vec3 vec10 = (Vec3)obj;
      int count2 = list4.size();
      NebulaChatLogger.logText("Pest Macro", "Selected approach " + vec10 + " from " + count2 + " candidates around " + vec);
      return vec10;
   }
}
