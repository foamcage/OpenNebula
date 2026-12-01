package zip.nebula.client.feature.autonucleus.temple;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.failsafes.reaction.BlocksNotBreakingFailsafeFeature;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.routes.engine.ObstacleRenderingFeature;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.setup.LobbySetupFeature;
import zip.nebula.client.feature.autonucleus.setup.NucleusItemHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusNpcTalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusPathWalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRetrieveItemStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskQueue;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusTravelFallback;
import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointRole;

/** Extracted helper routines for {@link DiggingState}. */
final class DiggingStateTasks {
    private DiggingStateTasks() {}

    static void tickStep(DiggingState self) {
      Object obj = null;
         Object player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = ((LocalPlayer) player);
            if (!self.auxEnabled) {
               if (self.extraEnabled) {
                  if (EtherwarpExecutorTask.INSTANCE.isRunning()) {
                     return;
                  }

                  self.extraEnabled = false;
                  self.secondaryPosition = null;
               }

               Vec3 vec;
               if (self.altPosition != null) {
                  Vec3 altPosition2 = self.altPosition;
                  vec = player2.position().subtract(altPosition2);
               } else {
                  vec = null;
               }

               Vec3 vec2 = vec;
               if (self.nucleusTravelFallback.getBlockPos() != null
                  && vec2 != null
                  && !(vec2.horizontalDistanceSqr() > 1.0)
                  && (!player2.onGround() && !player2.onClimbable() || !(Math.abs(vec2.y) > 1.0))) {
                  if (CooldownTimer.hasElapsedWithDefaults(self.cooldownTimer, false, 1, null)) {
                     BlockPos pos2 = player2.blockPosition();
                     self.nucleusTravelFallback.updateBlockPos();
                     self.altPosition = null;
                     if (self.secondaryPosition != null) {
                        NebulaChatLogger.logText(
                           self.getStepName(),
                           "The walk to "
                              + (self.secondaryPosition != null ? PowderMacroLogger.INSTANCE.resolveText(self.secondaryPosition) : null)
                              + " for the etherwarp got stuck at "
                              + PowderMacroLogger.INSTANCE.resolveVarGetY(pos2)
                              + ", taking the way"
                        );
                        self.secondaryPosition = null;
                        return;
                     }

                     self.auxCount++;
                     if (self.auxCount > 3) {
                        BlockPos pos3 = (BlockPos)CollectionsKt.lastOrNull(self.items);
                        NebulaChatLogger.logText(
                           self.getStepName(),
                           "The walk to "
                              + (pos3 != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(pos3) : null)
                              + " keeps getting stuck, now at "
                              + PowderMacroLogger.INSTANCE.resolveVarGetY(pos2)
                        );
                        if (self.enabled) {
                           self.completeStep();
                        } else {
                           self.failStep(
                              "Couldn't get to " + self.text + ", the walk there got stuck at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos2) + "."
                           );
                        }

                        return;
                     }

                     label429: {
                        BlockPos orNull = (BlockPos)CollectionsKt.getOrNull(self.items, self.count + 1);
                        if (orNull != null) {
                           BlockPos pos4 = orNull;
                           BlockPos pos5 = Objects.equals(self.items.get(self.count), pos2) ? pos4 : null;
                           if (pos5 != null) {
                              pos4 = pos5;
                              HashSet secondaryTrackedSet2 = self.secondaryTrackedSet;
                              Boolean.valueOf(secondaryTrackedSet2.add(pos4));
                              break label429;
                           }
                        }

                        player = null;
                     }

                     self.secondaryText = "the walk got stuck at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos2);
                     return;
                  }
               } else {
                  Vec3 vec3 = player2.position();
                  boolean flag = self.nucleusTravelFallback.getBlockPos() != null;
                  self.altPosition = flag ? vec3 : null;
                  self.cooldownTimer.reset();
               }

               Vec3 secondaryPosition2 = self.secondaryPosition;
               BlockPos blockPos2 = self.blockPos;
               if (secondaryPosition2 != null && blockPos2 != null) {
                  if (self.nucleusTravelFallback.getBlockPos() == null) {
                     if (player2.position().distanceToSqr(secondaryPosition2) > 0.16000000000000003) {
                        self.secondaryCount++;
                        if (self.secondaryCount > 3) {
                           NebulaChatLogger.logText(
                              self.getStepName(),
                              "The walk to "
                                 + PowderMacroLogger.INSTANCE.resolveText(secondaryPosition2)
                                 + " for the etherwarp ends short of it at "
                                 + PowderMacroLogger.INSTANCE.resolveText(player2.position())
                                 + ", taking the way"
                           );
                           self.secondaryPosition = null;
                        } else {
                           NucleusTravelFallback.invokeWithDefaults(self.nucleusTravelFallback, BlockPos.containing(secondaryPosition2).below(), 0.3, null, false, 12, null);
                        }
                     } else if (player2.onGround() && !(player2.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4)) {
                        if (RaycastUtil.INSTANCE.getEtherwarpRange() != null
                           && Rotation.Companion.applyWithDefaults(
                                 Rotation.COMPANION,
                                 blockPos2,
                                 player2.position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player2, null, 1, null), 0.0),
                                 false,
                                 0.0,
                                 0.0F,
                                 28,
                                 null
                              )
                              != null) {
                           NebulaChatLogger.logText(
                              self.getStepName(),
                              "Etherwarping onto " + PowderMacroLogger.INSTANCE.resolveVarGetY(blockPos2) + " from " + PowderMacroLogger.INSTANCE.resolveText(player2.position())
                           );
                           self.extraEnabled = true;
                           EtherwarpExecutorTask.INSTANCE
                              .handleBlockPos(
                                 blockPos2,
                                 new EtherwarpExecutorTask.EtherwarpSettings(((Runnable) () -> DiggingState.updateExtraEnabled(self)), ((Runnable) () -> DiggingState.updateEtherwarpOnto(self, blockPos2)))
                              );
                        } else {
                           NebulaChatLogger.logText(
                              self.getStepName(),
                              "No view onto "
                                 + PowderMacroLogger.INSTANCE.resolveVarGetY(blockPos2)
                                 + " from "
                                 + PowderMacroLogger.INSTANCE.resolveText(player2.position())
                                 + ", taking the way"
                           );
                           self.secondaryPosition = null;
                        }
                     }
                  }
               } else if (self.items.isEmpty()) {
                  self.shouldStateReady();
               } else {
                  BlockPos pos6;
                  label588: {
                     pos6 = (BlockPos)CollectionsKt.last(self.items);
                     if (self.extraBlockPos != null) {
                        BlockPos extraBlockPos2 = self.extraBlockPos;
                        BlockPos pos7 = self.extendedEnabled || CooldownTimer.hasElapsedWithDefaults(self.fallbackCooldownTimer, false, 1, null) ? extraBlockPos2 : null;
                        if (pos7 != null) {
                           BlockPos pos8 = pos7;
                           Block block = DiggingState.COMPANION.resolveBlockState(pos8).getBlock();
                           if (!self.extendedEnabled && TempleSkipController.getEntries().contains(block)) {
                              NebulaChatLogger.logText(
                                 self.getStepName(), block.getName().getString() + " doesn't break, the ways from now on leave it alone"
                              );
                              TempleSkipController.getSecondaryTrackedSet().add(block);
                              self.secondaryText = "couldn't break " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos8);
                           } else {
                              self.recordSecondaryText(pos8, self.extendedEnabled ? "Hypixel refused" : "couldn't break", self.extendedEnabled);
                           }
                           break label588;
                        }
                     }

                     player = null;
                  }

                  self.extendedEnabled = false;
                  Integer intVal = self.items.indexOf(player2.blockPosition());
                  int idx = intVal.intValue();
                  boolean matched = false;
                  Integer intVal2 = idx > self.count ? intVal : null;
                  if ((idx > self.count ? intVal : null) != null) {
                     idx = intVal2.intValue();
                     matched = false;
                     self.count = idx;
                  } else {
                     player = null;
                  }

                  if (Objects.equals(self.altBlockPos, player2.blockPosition())) {
                     MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                     self.altBlockPos = null;
                  }

                  List list = self.resolveCount();
                  if (self.secondaryText == null) {
                     Iterable iterable = list;
                     matched = false;
                     Iterator it = iterable.iterator();

                     player = null;
                     while (it.hasNext()) {

                        Object item4 = it.next();
                        DiggingState.SecondaryPositionState secondaryPositionState = (DiggingState.SecondaryPositionState)item4;
                        if (secondaryPositionState.isEnabled() && !self.entries.contains(secondaryPositionState.getBlockPos())) {
                           player = item4;
                           break;
                        }
                     }

                     Object secondaryPositionState2 = (player);
                     if ((DiggingState.SecondaryPositionState)(player) != null) {
                        DiggingState.SecondaryPositionState secondaryPositionState3 = ((DiggingState.SecondaryPositionState) secondaryPositionState2);
                        self.secondaryText = "the ground at " + PowderMacroLogger.INSTANCE.resolveVarGetY(secondaryPositionState3.getBlockPos()) + " broke";
                     } else {
                        player = null;
                     }
                  }

                  if (self.secondaryText != null) {
                     self.updateDiggingState();
                     self.nucleusTravelFallback.updateBlockPos();
                     if ((player2.onGround() || player2.isInWater() || player2.isInLava()) && CooldownTimer.hasElapsedWithDefaults(self.auxCooldownTimer, false, 1, null)) {
                        NebulaChatLogger.logText(
                           self.getStepName(), "Planning again at " + PowderMacroLogger.INSTANCE.resolveVarGetY(player2.blockPosition()) + ": " + self.secondaryText
                        );
                        self.shouldStateReady();
                     }
                  } else {
                     Iterable iterable2 = list;
                     matched = false;
                     Iterator it2 = iterable2.iterator();

                     player = null;
                     while (it2.hasNext()) {
                           Object item5 = it2.next();
                           DiggingState.SecondaryPositionState secondaryPositionState4 = (DiggingState.SecondaryPositionState)item5;
                           if (!secondaryPositionState4.isSecondaryEnabled()) {
                              continue;
                           }

                           player = item5;
                           break;
                        }

                     Object secondaryPositionState5 = (player);
                     boolean matched2 = secondaryPositionState5 == null && !Objects.equals(player2.blockPosition(), pos6) && !self.altEnabled;
                     matched = player2.onGround() || player2.isInWater() || player2.isInLava();

                     for (DiggingState.SecondaryPositionState secondaryPositionState6 : ((Iterable<DiggingState.SecondaryPositionState>)(list))) {
                        if (matched2 || !matched && self.extraBlockPos == null) {
                           break;
                        }

                        if (!secondaryPositionState6.isEnabled()) {
                           if (Rotation.Companion.applyWithDefaults(
                                 Rotation.COMPANION,
                                 secondaryPositionState6.getBlockPos(),
                                 4.5,
                                 null,
                                 false,
                                 false,
                                 false,
                                 false,
                                 false,
                                 false,
                                 false,
                                 null,
                                 2044,
                                 null
                              )
                              != null) {
                              self.updateNucleusTravel(secondaryPositionState6, list.size());
                              return;
                           }
                        } else {
                           DiggingState.PositionState positionState = self.resolveEntry(secondaryPositionState6.getBlockPos());
                           if (positionState != null) {
                              DiggingState.PositionState positionState2 = positionState;
                              self.updateNucleusTravelAlt(secondaryPositionState6, positionState2);
                              return;
                           }
                        }
                     }

                     self.updateExtraBlock();
                     if (secondaryPositionState5 == null) {
                        label626: {
                           self.updateDiggingState();
                           if (!Objects.equals(player2.blockPosition(), pos6)) {
                              if (self.nucleusTravelFallback.getBlockPos() != null) {
                                 break label626;
                              }

                              self.extraCount++;
                              if (self.extraCount <= 3) {
                                 break label626;
                              }

                              String str;
                              String text;
                              String text2;
                              String text3;
                              label496: {
                                 obj = self.getStepName();
                                 text = PowderMacroLogger.INSTANCE.resolveVarGetY(pos6);
                                 text2 = PowderMacroLogger.INSTANCE.resolveVarGetY(player2.blockPosition());
                                 BlockPos[] posArr = new BlockPos[]{pos6.below(), pos6, pos6.above()};
                                 text3 = KotlinStdlib.joinToString(CollectionsKt.listOf(posArr), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) pos -> DiggingState.resolveTextSecondary((BlockPos) pos)), 31);
                                 SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(Vec3.atBottomCenterOf(pos6));
                                 if (surfaceInfo != null) {
                                    BlockPos block2 = surfaceInfo.getBlock();
                                    if (block2 != null) {
                                       str = PowderMacroLogger.INSTANCE.resolveVarGetY(block2);
                                       break label496;
                                    }
                                 }

                                 str = null;
                              }

                              String text4 = str;
                              String text5 = text3;
                              String text6 = text2;
                              String text7 = text;
                              NebulaChatLogger.logText(
                                 ((java.lang.String)(obj)),
                                 "The way to "
                                    + text7
                                    + " ends short of it at "
                                    + text6
                                    + ". There: "
                                    + text5
                                    + " from the ground up, the pathfinder stands on "
                                    + text4
                              );
                              if (!self.altEnabled) {
                                 if (self.enabled) {
                                    self.completeStep();
                                 } else {
                                    self.failStep(
                                       "Couldn't get onto " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos6) + ", the way there ends a block short of it."
                                    );
                                 }

                                 return;
                              }
                           }

                           if (self.altEnabled) {
                              if (self.nucleusTravelFallback.getBlockPos() == null && matched) {
                                 HashSet trackedSet2 = TempleSkipController.getTrackedSet();
                                 Iterable iterable3 = DiggingState.COMPANION.resolveItems(pos6);
                                 HashSet set = trackedSet2;
                                 Collection list2 = new ArrayList();

                                 for (Object item : iterable3) {
                                    BlockPos pos9 = (BlockPos)item;
                                    if (self.secondaryEntries.contains(pos9) && DiggingState.COMPANION.matchesBlockPosAlt(pos9)) {
                                       list2.add(item);
                                    }
                                 }

                                 set.addAll((List)list2);
                                 self.altCount++;
                                 if (self.altCount > 60) {
                                    self.altEnabled = false;
                                 }

                                 self.secondaryText = "on along the etherwarp's view";
                                 return;
                              }

                              return;
                           }

                           Vec3 position2 = self.position;
                           if (position2 != null && blockPos2 != null) {
                              boolean matched3 = Rotation.Companion.applyWithDefaults(
                                    Rotation.COMPANION, blockPos2, position2, false, 0.0, 0.0F, 28, null
                                 )
                                 != null;
                              String stepName2 = self.getStepName();
                              String text8 = PowderMacroLogger.INSTANCE.resolveVarGetY(blockPos2);
                              String text9 = PowderMacroLogger.INSTANCE.resolveText(position2);
                              String text10;
                              if (matched3) {
                                 text10 = "open";
                              } else {
                                 Iterable secondaryEntries2 = self.secondaryEntries;
                                 DiggingState.Companion companion = DiggingState.COMPANION;
                                 String text11 = text9;
                                 String text12 = text8;
                                 String text13 = stepName2;
                                 int index = 0;
                                 int index2;
                                 if (secondaryEntries2 instanceof Collection && ((Collection)secondaryEntries2).isEmpty()) {
                                    index2 = 0;
                                 } else {
                                    int index3 = 0;

                                    for (Object item2 : secondaryEntries2) {
                                       BlockPos pos10 = (BlockPos)item2;
                                       if (companion.matchesBlockPosAlt(pos10)) {
                                          if (++index3 < 0) {
                                             CollectionsKt.throwCountOverflow();
                                          }
                                       }
                                    }

                                    index2 = index3;
                                 }

                                 int index4 = index2;
                                 secondaryEntries2 = self.secondaryEntries;
                                 int index5;
                                 if (secondaryEntries2 instanceof Collection && ((Collection)secondaryEntries2).isEmpty()) {
                                    index5 = 0;
                                 } else {
                                    index = 0;

                                    for (Object item3 : secondaryEntries2) {
                                       BlockPos pos11 = (BlockPos)item3;
                                       if (!DiggingState.COMPANION.matchesBlockPos(pos11) && !DiggingState.COMPANION.matchesBlockPosAlt(pos11)) {
                                          if (++index < 0) {
                                             CollectionsKt.throwCountOverflow();
                                          }
                                       }
                                    }

                                    index5 = index;
                                 }

                                 int index6 = index5;
                                 stepName2 = text13;
                                 text8 = text12;
                                 text9 = text11;
                                 text10 = "blocked, " + index4 + " blocks in its way left to mine and " + index6 + " that can't be";
                              }

                              String text14 = text10;
                              String text15 = text9;
                              String text16 = text8;
                              NebulaChatLogger.logText(stepName2, "Etherwarp onto " + text16 + " from " + text15 + ": " + text14);
                           }

                           self.completeStep();
                           return;
                        }

                        NucleusTravelFallback.invokeWithDefaults(self.nucleusTravelFallback, pos6.below(), 0.5, null, false, 12, null);
                     } else if (!Objects.equals(player2.blockPosition(), ((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos()) && !Objects.equals(self.secondaryBlockPos, ((DiggingState.SecondaryPositionState) secondaryPositionState5).getBlockPos())) {
                        if (!Objects.equals(self.altBlockPos, ((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos())) {
                           self.updateDiggingState();
                        }

                        self.altCooldownTimer.reset();
                        if (!Objects.equals(self.fallbackBlockPos, ((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos())) {
                           self.fallbackBlockPos = ((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos();
                           self.secondaryCooldownTimer.reset();
                        }

                        int index7 = RangesKt.coerceAtLeast(self.items.indexOf(((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos()) - self.count, 1);
                        if (KotlinStdlib.durationCompare(self.secondaryCooldownTimer.getElapsedDuration(), KotlinStdlib.durationPlus(DiggingState.extraTimestamp, KotlinReflectBridge.Duration_times_UwyO8pc_2(DiggingState.auxTimestamp, index7)))
                           > 0) {
                           self.fallbackBlockPos = null;
                           if (((Number)self.secondaryLookupMap.merge(((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos(), 1, ((java.util.function.BiFunction) (arg, obj4) -> DiggingState.resolveCountSecondary(DiggingState.PlusRef3.INSTANCE, arg, obj4))))
                                 .intValue()
                              > 3) {
                              self.secondaryTrackedSet.add(((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos());
                           }

                           self.secondaryText = "the walk to " + PowderMacroLogger.INSTANCE.resolveVarGetY(((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos()) + " took too long";
                        } else {
                           Vec3 vec4 = Vec3.atBottomCenterOf(((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos());
                           if (self.altBlockPos == null) {
                              NucleusTravelFallback.invokeWithDefaults(self.nucleusTravelFallback, ((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos().below(), 0.5, null, false, 12, null);
                              if (self.nucleusTravelFallback.getBlockPos() != null
                                 || Math.abs(player2.getY() - vec4.y) > 0.6
                                 || player2.position().subtract(vec4).horizontalDistanceSqr() > 2.25) {
                                 return;
                              }

                              NebulaChatLogger.logText(
                                 self.getStepName(),
                                 "The walk onto "
                                    + PowderMacroLogger.INSTANCE.resolveVarGetY(((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos())
                                    + " ended at "
                                    + PowderMacroLogger.INSTANCE.resolveText(player2.position())
                                    + ", stepping onto it"
                              );
                              self.altBlockPos = ((DiggingState.SecondaryPositionState) secondaryPositionState5).getSecondaryBlockPos();
                           }

                           self.entry = RotationController.invokeWithDefaults(
                              RotationController.INSTANCE,
                              new ExactAim(new Rotation(Rotation.COMPANION.resolveRotationSecondary(vec4, player2.getEyePosition()).getYaw(), player2.getXRot())),
                              TempleSkipController.getEntry(),
                              false,
                              4,
                              null
                           );
                           MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, true, null, null, null, null, true, null, 94, null);
                        }
                     } else {
                        self.nucleusTravelFallback.updateBlockPos();
                        if (((DiggingState.SecondaryPositionState) secondaryPositionState5).isEnabled()) {
                           self.secondaryBlockPos = ((DiggingState.SecondaryPositionState) secondaryPositionState5).getBlockPos();
                           self.entry = RotationController.invokeWithDefaults(
                              RotationController.INSTANCE,
                              new ExactAim(new Rotation(
                                    Rotation.COMPANION.resolveRotationSecondary(Vec3.atCenterOf(((DiggingState.SecondaryPositionState) secondaryPositionState5).getBlockPos()), player2.getEyePosition()).getYaw(),
                                    70.0F
                                 )),
                              TempleSkipController.getEntry(),
                              false,
                              4,
                              null
                           );
                           MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, true, null, null, null, null, true, null, 94, null);
                        }

                        if (CooldownTimer.hasElapsedWithDefaults(self.altCooldownTimer, false, 1, null)) {
                           self.altCooldownTimer.reset();
                           if (!((DiggingState.SecondaryPositionState) secondaryPositionState5).isAltEnabled()) {
                              DiggingState.invokeWithDefaults(self, ((DiggingState.SecondaryPositionState) secondaryPositionState5).getBlockPos(), "can't get at", false, 4, null);
                           } else {
                              NebulaChatLogger.logText(
                                 self.getStepName(), "Left out " + PowderMacroLogger.INSTANCE.resolveVarGetY(((DiggingState.SecondaryPositionState) secondaryPositionState5).getBlockPos()) + ", nothing to place it against"
                              );
                              self.trackedSet.add(((DiggingState.SecondaryPositionState) secondaryPositionState5).getBlockPos());
                           }
                        }
                     }
                  }
               }
            }
         }
      }

    static boolean shouldStateReady(DiggingState self) {
      Object positionState = null;
         Object pos2 = self.callback.invoke();
         if (pos2 == null) {
            boolean flag = false;
            self.failStep("Where the Kalhuiki Door Guardian stands isn't known.");
            return flag;
         } else {
            BlockPos pos3 = ((BlockPos) pos2);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               pos2 = player.blockPosition();
               if (pos2 != null) {
                  BlockPos pos4 = ((BlockPos) pos2);
                  if (self.fallbackEnabled) {
                     self.fallbackEnabled = false;
                     for (int idx = self.count + 1, lastIndex = CollectionsKt.getLastIndex(self.items);
                        idx <= lastIndex && !DiggingState.COMPANION.matchesBlockPos(((BlockPos)self.items.get(idx)).below());
                        idx++
                     ) {
                        Iterable iterable = DiggingState.COMPANION.resolveItems(
                           (BlockPos)self.items.get(idx - 1), (BlockPos)self.items.get(idx)
                        );
                        boolean matched;
                        if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                           matched = false;
                        } else {
                           label450: {
                              for (Object item : iterable) {
                                 BlockPos pos5 = (BlockPos)item;
                                 if (!DiggingState.COMPANION.matchesBlockPos(pos5)) {
                                    matched = true;
                                    break label450;
                                 }
                              }

                              matched = false;
                           }
                        }

                        if (matched) {
                           break;
                        }

                        if (!PathfindingEngine.canPathfindingEngine(
                           PathfindingEngine.INSTANCE,
                           MinecraftAccessor.getPlayer().position(),
                           Vec3.atBottomCenterOf((Vec3i)self.items.get(idx)),
                           0,
                           0.0F,
                           false,
                           28,
                           null
                        )) {
                           NebulaChatLogger.logText(
                              self.getStepName(),
                              "No walk onto "
                                 + PowderMacroLogger.INSTANCE.resolveVarGetY((BlockPos)self.items.get(idx))
                                 + ", the ways from now on leave it out"
                           );
                           self.secondaryTrackedSet.add(self.items.get(idx));
                           break;
                        }
                     }
                  }

                  self.secondaryText = null;
                  self.auxCooldownTimer.reset();
                  self.altCooldownTimer.reset();
                  self.extraCount = 0;
                  self.extendedCount++;
                  if (self.extendedCount > 240) {
                     if (self.altEnabled) {
                        NebulaChatLogger.logText(self.getStepName(), "Opening the etherwarp's view took too many ways, on to " + self.text);
                        self.altEnabled = false;
                        self.extendedCount = 0;
                        return self.shouldStateReady();
                     }

                     if (!self.enabled) {
                        boolean matched2 = false;
                        self.abortStepWithReset("Couldn't keep a way open to " + self.text + ", the ground kept breaking.");
                        return matched2;
                     }

                     NebulaChatLogger.logText(self.getStepName(), "The ground kept breaking on the way to " + self.text + ", going on without it");
                     boolean matched3 = false;
                     self.completeStep();
                     return matched3;
                  }

                  TempleSkipController.updateTempleSkip(TempleSkipController.INSTANCE, (BlockPos)self.secondaryCallback.invoke());
                  BlockPos pos6 = self.fallbackCallback != null ? (BlockPos)self.fallbackCallback.invoke() : null;
                  if (pos6 != null && !DiggingState.COMPANION.matchesBlockPos(pos6) && TempleSkipController.getTrackedSet().contains(pos6)) {
                     boolean matched4 = false;
                     self.abortStepWithReset("The gap by the temple wall at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos6) + " can't be mined.");
                     return matched4;
                  }

                  label387: {
                     if (self.extraCallback != null) {
                        List list = (List)self.extraCallback.invoke();
                        if (list != null) {
                           Iterable iterable2 = list;
                           Iterator it = iterable2.iterator();

                           pos2 = null;
                           while (it.hasNext()) {

                              Object obj = it.next();
                              TempleSkipController.PositionState positionState2 = (TempleSkipController.PositionState)obj;
                              if (positionState2.isEnabled()
                                 && DiggingState.COMPANION.matchesBlockPos(positionState2.getBlockPos())
                                 && TempleSkipController.getTrackedSet().contains(positionState2.getBlockPos())) {
                                 pos2 = obj;
                                 break;
                              }
                           }

                           positionState = (pos2);
                           break label387;
                        }
                     }

                     positionState = null;
                  }

                  TempleSkipController.PositionState positionState3 = ((TempleSkipController.PositionState) positionState);
                  if (positionState3 != null) {
                     boolean matched5 = false;
                     self.abortStepWithReset("Couldn't place a block at " + PowderMacroLogger.INSTANCE.resolveVarGetY(positionState3.getBlockPos()) + ", which the temple skip needs.");
                     return matched5;
                  }

                  Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
                  int index = 0;

                  for (Object item2 : itemsFallback) {
                     ItemStack stack = (ItemStack)item2;
                     int index2 = TempleSkipController.canHandleTempleSkipAltAlt(TempleSkipController.INSTANCE, stack) ? stack.getCount() : 0;
                     index += index2;
                  }

                  int index3 = index;
                  int index4 = 0;
                  Boolean[] boolVals = new Boolean[]{true, false};

                  for (boolean matched6 : CollectionsKt.listOf(boolVals)) {
                     boolean matched7 = false;
                     int index5 = ((self.altEnabled) ? 1 : 0);
                     List list2 = self.resolveItems(pos4, ((index5) == 0) ? pos3 : null, matched6 && !self.altEnabled);
                     if (list2 == null && self.altEnabled) {
                        String stepName2 = self.getStepName();
                        Iterable secondaryEntries2 = self.secondaryEntries;
                        DiggingState.Companion companion = DiggingState.COMPANION;
                        String str = stepName2;
                        matched7 = false;
                        int index6;
                        if (secondaryEntries2 instanceof Collection && ((Collection)secondaryEntries2).isEmpty()) {
                           index6 = 0;
                        } else {
                           int index7 = 0;

                           for (Object item3 : secondaryEntries2) {
                              BlockPos pos7 = (BlockPos)item3;
                              if (companion.matchesBlockPosAlt(pos7)) {
                                 if (++index7 < 0) {
                                    CollectionsKt.throwCountOverflow();
                                 }
                              }
                           }

                           index6 = index7;
                        }

                        int index8 = index6;
                        NebulaChatLogger.logText(str, "No way to the " + index8 + " blocks left in the etherwarp's view, on to " + self.text);
                        self.altEnabled = false;
                        return self.shouldStateReady();
                     }

                     if (list2 == null && index4 > 0) {
                        boolean matched8 = false;
                        matched7 = false;
                        String text2 = self.text;
                        self.abortStepWithReset("Put " + index4 + " cobblestone in your inventory to build the way to " + text2 + ", there's " + index3 + ".");
                        return matched8;
                     }

                     if (list2 == null && self.enabled) {
                        String stepName3 = self.getStepName();
                        String text = PowderMacroLogger.INSTANCE.resolveVarGetY(pos4);
                        String text5 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos3);
                        BlockPos[] posArr = new BlockPos[]{pos3.below(), pos3, pos3.above()};
                        String formatted = KotlinStdlib.joinToString(CollectionsKt.listOf(posArr), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) pos -> DiggingState.resolveText((BlockPos) pos)), 31);
                        String text6 = text5;
                        String text7 = text;
                        NebulaChatLogger.logText(
                           stepName3, "No way from " + text7 + " to " + text6 + ", going on without it. There: " + formatted + " from the ground up"
                        );
                        boolean matched9 = false;
                        matched7 = false;
                        self.completeStep();
                        return matched9;
                     }

                     if (list2 == null) {
                        boolean matched10 = false;
                        matched7 = false;
                        String text8 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos4);
                        String text3 = self.text;
                        String text9 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos3);
                        String text10 = text3;
                        String text11 = text8;
                        self.abortStepWithReset("There's no way to dig from " + text11 + " to " + text10 + " at " + text9 + ".");
                        return matched10;
                     }

                     self.items = list2;
                     self.count = 0;
                     List list3 = self.resolveCount();
                     Iterable iterable3 = list3;
                     matched7 = false;
                     Collection list4 = new ArrayList();

                     for (Object item4 : iterable3) {
                        DiggingState.SecondaryPositionState secondaryPositionState = (DiggingState.SecondaryPositionState)item4;
                        if (secondaryPositionState.isEnabled()) {
                           list4.add(item4);
                        }
                     }

                     iterable3 = (List)list4;
                     Collection set = new HashSet();

                     for (Object item5 : iterable3) {
                        DiggingState.SecondaryPositionState secondaryPositionState2 = (DiggingState.SecondaryPositionState)item5;
                        set.add(secondaryPositionState2.getBlockPos());
                     }

                     self.entries = (Set)set;
                     Iterable iterable4 = list3;
                     int index9;
                     if (iterable4 instanceof Collection && ((Collection)iterable4).isEmpty()) {
                        index9 = 0;
                     } else {
                        int index10 = 0;

                        for (Object item6 : iterable4) {
                           DiggingState.SecondaryPositionState secondaryPositionState3 = (DiggingState.SecondaryPositionState)item6;
                           if (secondaryPositionState3.isEnabled() && secondaryPositionState3.isSecondaryEnabled()) {
                              if (++index10 < 0) {
                                 CollectionsKt.throwCountOverflow();
                              }
                           }
                        }

                        index9 = index10;
                     }

                     int index11 = index9;
                     String stepName4 = self.getStepName();
                     int extendedCount2 = self.extendedCount;
                     int count2 = self.items.size();
                     String text12 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos4);
                     String text13 = PowderMacroLogger.INSTANCE.resolveVarGetY((BlockPos)CollectionsKt.last(self.items));
                     String text14 = self.altEnabled ? " in the etherwarp's view" : "";
                     Iterable iterable5 = list3;
                     String text15 = text14;
                     String text16 = text13;
                     String text17 = text12;
                     index5 = count2;
                     int index12 = extendedCount2;
                     String text18 = stepName4;
                     int index13;
                     if (iterable5 instanceof Collection && ((Collection)iterable5).isEmpty()) {
                        index13 = 0;
                     } else {
                        int index14 = 0;

                        for (Object item7 : iterable5) {
                           DiggingState.SecondaryPositionState secondaryPositionState4 = (DiggingState.SecondaryPositionState)item7;
                           if (!secondaryPositionState4.isEnabled()) {
                              if (++index14 < 0) {
                                 CollectionsKt.throwCountOverflow();
                              }
                           }
                        }

                        index13 = index14;
                     }

                     int index15 = index13;
                     int index16 = TempleSkipController.getTrackedSet().size() + TempleSkipController.getEntriesMap().size();
                     NebulaChatLogger.logText(
                        text18,
                        "Plan "
                           + index12
                           + ": "
                           + index5
                           + " steps from "
                           + text17
                           + " to "
                           + text16
                           + text15
                           + ", "
                           + index15
                           + " blocks to mine, "
                           + index11
                           + " to place, "
                           + index3
                           + " cobblestone, "
                           + index16
                           + " refused"
                     );
                     Iterable iterable6 = list3;
                     boolean matched11;
                     if (iterable6 instanceof Collection && ((Collection)iterable6).isEmpty()) {
                        matched11 = false;
                     } else {
                        label458: {
                           for (Object item8 : iterable6) {
                              DiggingState.SecondaryPositionState secondaryPositionState5 = (DiggingState.SecondaryPositionState)item8;
                              if (!secondaryPositionState5.isEnabled()) {
                                 matched11 = true;
                                 break label458;
                              }
                           }

                           matched11 = false;
                        }
                     }

                     if (matched11) {
                        Iterable itemsFallback2 = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
                        boolean matched12;
                        if (itemsFallback2 instanceof Collection && ((Collection)itemsFallback2).isEmpty()) {
                           matched12 = true;
                        } else {
                           Iterator it2 = itemsFallback2.iterator();

                           matched12 = true;
                           while (it2.hasNext()) {

                              Object item9 = it2.next();
                              ItemStack stack2 = (ItemStack)item9;
                              if (TempleSkipController.canHandleTempleSkipAlt(TempleSkipController.INSTANCE, stack2)) {
                                 matched12 = false;
                                 break;
                              }
                           }
                        }

                        if (matched12) {
                           matched7 = false;
                           self.abortStepWithReset("Put a pickaxe or drill in your inventory to dig to " + self.text + ".");
                           return matched7;
                        }
                     }

                     if (index11 <= index3) {
                        return true;
                     }

                     if (!matched6) {
                        matched7 = false;
                        String text4 = self.text;
                        self.abortStepWithReset("Put " + index11 + " cobblestone in your inventory to build the way to " + text4 + ", there's " + index3 + ".");
                        return matched7;
                     }

                     index4 = index11;
                  }

                  return false;
               }
            }

            return false;
         }
      }

    static List resolveItems(DiggingState self, BlockPos pos2, BlockPos pos3, boolean flag) {
      List list = null;
      Object obj = null;
      String str = null;
         Set set;
         if (pos3 == null) {
            Iterable secondaryEntries2 = self.secondaryEntries;
            Collection set2 = new HashSet();
            DiggingState.Companion companion = DiggingState.COMPANION;

            for (Object item : secondaryEntries2) {
               BlockPos pos4 = (BlockPos)item;
               if (companion.matchesBlockPosAlt(pos4)) {
                  set2.add(item);
               }
            }

            set = (Set)set2;
         } else {
            set = SetsKt.emptySet();
         }

         Set set3;
         label418: {
            set3 = set;
            if (pos3 != null) {
               list = CollectionsKt.listOf(pos3);
               if (list != null) {
                  break label418;
               }
            }

            Iterable iterable = set3;
            list = CollectionsKt.take(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
            BlockPos cmpPos = (BlockPos)_cmpA2;
            Comparable cmpComparable = cmpPos.distManhattan((pos2));
            cmpPos = (BlockPos)_cmpB2;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, cmpPos.distManhattan((pos2)));
         })), 16);
         }

         List list2 = list;
         if (list2.isEmpty()) {
            return null;
         } else {
            List list3 = CollectionsKt.plus(list2, pos2);
            Iterator it = list3.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            } else {
               BlockPos pos5 = (BlockPos)it.next();
               int idx = 0;
               int x = pos5.getX();

               while (it.hasNext()) {
                  BlockPos pos6 = (BlockPos)it.next();
                  idx = pos6.getX();
                  if (x > idx) {
                     x = idx;
                  }
               }

               int index = x - 20;
               Iterable iterable2 = list3;
               int index2 = index;
               it = iterable2.iterator();
               if (!it.hasNext()) {
                  throw new NoSuchElementException();
               } else {
                  pos5 = (BlockPos)it.next();
                  int index3 = 0;
                  int y = pos5.getY();

                  while (it.hasNext()) {
                     BlockPos pos7 = (BlockPos)it.next();
                     index3 = pos7.getY();
                     if (y > index3) {
                        y = index3;
                     }
                  }

                  int index4 = y - 20;
                  iterable2 = list3;
                  int index5 = index4;
                  it = iterable2.iterator();
                  if (!it.hasNext()) {
                     throw new NoSuchElementException();
                  } else {
                     pos5 = (BlockPos)it.next();
                     int index6 = 0;
                     int z = pos5.getZ();

                     while (it.hasNext()) {
                        BlockPos pos8 = (BlockPos)it.next();
                        index6 = pos8.getZ();
                        if (z > index6) {
                           z = index6;
                        }
                     }

                     int index7 = z - 20;
                     BlockPos pos9 = new BlockPos(index2, index5, index7);
                     Iterator it2 = list3.iterator();
                     if (!it2.hasNext()) {
                        throw new NoSuchElementException();
                     } else {
                        BlockPos pos10 = (BlockPos)it2.next();
                        int index8 = 0;
                        index6 = pos10.getX();

                        while (it2.hasNext()) {
                           BlockPos pos11 = (BlockPos)it2.next();
                           index8 = pos11.getX();
                           if (index6 < index8) {
                              index6 = index8;
                           }
                        }

                        int index9 = index6 + 20;
                        Iterable iterable3 = list3;
                        index2 = index9;
                        Iterator it3 = iterable3.iterator();
                        if (!it3.hasNext()) {
                           throw new NoSuchElementException();
                        } else {
                           BlockPos pos12 = (BlockPos)it3.next();
                           int index10 = 0;
                           index6 = pos12.getY();

                           while (it3.hasNext()) {
                              BlockPos pos13 = (BlockPos)it3.next();
                              index10 = pos13.getY();
                              if (index6 < index10) {
                                 index6 = index10;
                              }
                           }

                           index4 = index6 + 20;
                           Iterable iterable4 = list3;
                           index5 = index4;
                           Iterator it4 = iterable4.iterator();
                           if (!it4.hasNext()) {
                              throw new NoSuchElementException();
                           } else {
                              BlockPos pos14 = (BlockPos)it4.next();
                              int index11 = 0;
                              index6 = pos14.getZ();

                              while (it4.hasNext()) {
                                 BlockPos pos15 = (BlockPos)it4.next();
                                 index11 = pos15.getZ();
                                 if (index6 < index11) {
                                    index6 = index11;
                                 }
                              }

                              int index12 = index6 + 20;
                              BlockPos pos16 = new BlockPos(index2, index5, index12);
                              double value = self.secondaryEnabled ? 0.5 : 3.0;
                              double value2 = self.secondaryEnabled ? 0.5 : 8.0;
                              int index13 = pos3 == null ? '\uea60' : 400000;
                              HashMap map = new HashMap();
                              HashMap map2 = new HashMap();
                              PriorityQueue priorityQueue = new PriorityQueue(((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         Pair cmpPair = (Pair)_cmpA3;
         Comparable cmpSecond = (Comparable)cmpPair.getSecond();
         cmpPair = (Pair)_cmpB3;
         Comparable cmpComparable3 = cmpSecond;
         return ComparisonsKt.compareValues(cmpComparable3, (Comparable)cmpPair.getSecond());
      }));
                              Function1 callback2 = pos -> DiggingState.resolveCount(list2, (BlockPos) pos);
                              Function1 callback3 = pos -> DiggingState.resolveAmount(callback2, pos3, (BlockPos) pos);
                              map.put(pos2.asLong(), 0.0);
                              priorityQueue.add(TuplesKt.to(pos2, callback3.invoke(pos2)));
                              int index14 = 0;
                              BlockPos pos17 = pos2;

                              while (!priorityQueue.isEmpty() && index14++ < index13) {
                                 Pair pair = (Pair)priorityQueue.poll();
                                 BlockPos pos18 = (BlockPos)pair.component1();
                                 double value3 = ((Number)pair.component2()).doubleValue();
                                 double value4 = ((Number)MapsKt.getValue(map, Long.valueOf(pos18.asLong()))).doubleValue();
                                 if (!(value3 > value4 + ((Number)callback3.invoke(pos18)).doubleValue() + 1.0E-6)) {
                                    if (((Number)callback2.invoke(pos18)).intValue() < ((Number)callback2.invoke(pos17)).intValue()) {
                                       pos17 = pos18;
                                    }

                                    boolean matched;
                                    if (pos3 == null) {
                                       Iterable iterable5 = DiggingState.COMPANION.resolveItems(pos18);
                                       if (iterable5 instanceof Collection && ((Collection)iterable5).isEmpty()) {
                                          matched = false;
                                       } else {
                                          Iterator it5 = iterable5.iterator();

                                          matched = false;
                                          while (it5.hasNext()) {

                                             Object item3 = it5.next();
                                             BlockPos pos19 = (BlockPos)item3;
                                             if (set3.contains(pos19)) {
                                                matched = true;
                                                break;
                                             }
                                          }
                                       }
                                    } else {
                                       matched = Objects.equals(pos18, pos3);
                                    }

                                    if (matched) {
                                       return CollectionsKt.reversed(
                                          SequencesKt.toList(
                                             SequencesKt.map(
                                                SequencesKt.generateSequence(Long.valueOf(pos18.asLong()), ((kotlin.jvm.functions.Function1) number -> DiggingState.resolveTimestamp(map2, ((java.lang.Number) number).longValue()))),
                                                DiggingState.OfRef.INSTANCE
                                             )
                                          )
                                       );
                                    }

                                    for (Vec3i vec3i : ((Iterable<Vec3i>)(DiggingState.altItems))) {
                                       for (int i = 1; -4 < i; i--) {
                                          BlockPos pos20 = pos18.offset(vec3i.getX(), i, vec3i.getZ());
                                          int x2 = pos9.getX();
                                          int x3 = pos16.getX();
                                          int x4 = pos20.getX();
                                          if ((x2 <= x4) && (x4 <= x3)) {
                                             x2 = pos9.getY();
                                             x3 = pos16.getY();
                                             x4 = pos20.getY();
                                             if ((x2 <= x4) && (x4 <= x3)) {
                                                x2 = pos9.getZ();
                                                x3 = pos16.getZ();
                                                x4 = pos20.getZ();
                                                if (((x2 <= x4) && (x4 <= x3))
                                                   && !self.secondaryTrackedSet.contains(pos20)
                                                   && !self.secondaryEntries.contains(pos20.below())) {
                                                   BlockPos pos21 = pos20.below();
                                                   byte sizeDp;
                                                   if (BlockStateTableSerializer.INSTANCE.isSolidStandable(DiggingState.COMPANION.resolveBlockState(pos21))) {
                                                      sizeDp = 0;
                                                   } else {
                                                      if (!flag || i < 0 || !DiggingState.COMPANION.matchesBlockPosFallback(pos21)) {
                                                         continue;
                                                      }

                                                      if (i != 0 && DiggingState.COMPANION.matchesBlockPosExtra(pos21)) {
                                                         if (!DiggingState.COMPANION.matchesBlockPosFallback(pos21.below()) || self.secondaryEntries.contains(pos21.below())) {
                                                            continue;
                                                         }

                                                         sizeDp = 2;
                                                      } else {
                                                         sizeDp = 1;
                                                      }
                                                   }

                                                   byte sizeDp2 = sizeDp;
                                                   List list4 = DiggingState.COMPANION.resolveItems(pos18, pos20);
                                                   Iterable iterable6 = list4;
                                                   boolean matched2;
                                                   if (iterable6 instanceof Collection && ((Collection)iterable6).isEmpty()) {
                                                      matched2 = false;
                                                   } else {
                                                      Iterator it6 = iterable6.iterator();

                                                      matched2 = false;
                                                      while (it6.hasNext()) {

                                                         Object item4 = it6.next();
                                                         BlockPos pos22 = (BlockPos)item4;
                                                         if (!DiggingState.COMPANION.matchesBlockPos(pos22) && !DiggingState.COMPANION.matchesBlockPosAlt(pos22)) {
                                                            matched2 = true;
                                                            break;
                                                         }
                                                      }
                                                   }

                                                   if (!matched2) {
                                                      double value5 = value4 + 1.0 + (double)Math.abs(i) * 0.5;
                                                      Iterable iterable7 = list4;
                                                      double value6 = value5;
                                                      int index15;
                                                      if (iterable7 instanceof Collection && ((Collection)iterable7).isEmpty()) {
                                                         index15 = 0;
                                                      } else {
                                                         int index16 = 0;

                                                         for (Object item2 : iterable7) {
                                                            BlockPos pos23 = (BlockPos)item2;
                                                            if (DiggingState.COMPANION.matchesBlockPosAlt(pos23) && !self.secondaryEntries.contains(pos23)) {
                                                               if (++index16 < 0) {
                                                                  CollectionsKt.throwCountOverflow();
                                                               }
                                                            }
                                                         }

                                                         index15 = index16;
                                                      }

                                                      index2 = index15;
                                                      double value7 = value6 + (double)index2 * value + (double)sizeDp2 * value2;
                                                      Double value8 = (Double)map.get(pos20.asLong());
                                                      if (!(value7 >= (value8 != null ? value8 : Double.MAX_VALUE))) {
                                                         map.put(pos20.asLong(), value7);
                                                         map2.put(pos20.asLong(), pos18.asLong());
                                                         priorityQueue.add(TuplesKt.to(pos20, value7 + ((Number)callback3.invoke(pos20)).doubleValue()));
                                                      }
                                                   }
                                                }
                                             }
                                          }
                                       }
                                    }
                                 }
                              }

                              String text;
                              Object item5;
                              String text2;
                              label276: {
                                 obj = self.getStepName();
                                 str = flag ? "" : " without bridges";
                                 text = PowderMacroLogger.INSTANCE.resolveVarGetY(pos17);
                                 item5 = callback2.invoke(pos17);
                                 if (pos3 != null) {
                                    text2 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos3);
                                    if (text2 != null) {
                                       break label276;
                                    }
                                 }

                                 text2 = "the etherwarp's view";
                              }

                              String text3 = text2;
                              Object item6 = item5;
                              String text4 = text;
                              String text5 = str;
                              NebulaChatLogger.logText(
                                 ((java.lang.String)(obj)),
                                 "No way" + text5 + ": looked at " + index14 + " spots, the closest at " + text4 + ", " + item6 + " blocks short of " + text3
                              );
                              return null;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
}
