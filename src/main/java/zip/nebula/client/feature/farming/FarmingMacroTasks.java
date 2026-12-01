package zip.nebula.client.feature.farming;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.painter.Painter;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Stream;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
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
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.GridIntArraySetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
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
import zip.nebula.client.core.InputInterceptor;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.detector.LowBpsFailsafe;
import zip.nebula.client.feature.failsafes.RotationFailsafeFeature;
import zip.nebula.client.feature.failsafes.TeleportFailsafeFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.RunRouteAction;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.farming.FarmingModule;
import zip.nebula.client.module.farming.PestsModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.PersonalCompactorManager;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.macro.BlocksPerSecondTracker;
import zip.nebula.client.feature.farming.macro.CropFeverTracker;
import zip.nebula.client.feature.farming.macro.FarmSegmentType;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.macro.FarmingToolCatalog;
import zip.nebula.client.feature.farming.macro.JacobSContestFeature;
import zip.nebula.client.feature.farming.macro.JacobsContestTracker;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.feature.farming.macro.SqueakyMousematController;
import zip.nebula.client.feature.farming.pest.AutoPestRepellentFeature;
import zip.nebula.client.feature.farming.pest.AutoPestTrapsFeature;
import zip.nebula.client.feature.farming.pest.AutoSprayonatorFeature;
import zip.nebula.client.feature.farming.pest.LassoPestsFeature;
import zip.nebula.client.feature.farming.pest.PestExchangeTask;
import zip.nebula.client.feature.farming.pest.PestSwapSettings;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingNode;
import zip.nebula.client.feature.farming.route.FarmingPosition;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
import zip.nebula.client.feature.farming.visitor.GuestVisitFailsafeFeature;

/** Extracted helper routines for {@link FarmingMacroFeature}. */
final class FarmingMacroTasks {
    private FarmingMacroTasks() {}

    static void onStart(FarmingMacroFeature self, ClientTickEvent.Start start) {
      if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), self)) {
         if (SkyBlockProfileTracker.INSTANCE.isProfileReady()) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "You can't farm in someone else's Garden!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.AUTOMATION);
         } else if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN) {
            Iterable iterable = FarmingMacroFeature.itemsSecondary;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  SubTaskBase subTaskBase = (SubTaskBase)obj;
                  if (subTaskBase.isRunning()) {
                     flag = true;
                     break;
                  }
               }
            }

            if (!flag
               && self.getNoneOption() != FarmingMacroFeature.NoneOption.SWAPPING_SETUP
               && self.getNoneOption() != FarmingMacroFeature.NoneOption.RESTORING_SETUP
               && self.getNoneOption() != FarmingMacroFeature.NoneOption.PREPARING_TOOL) {
               if (self.getNoneOption() == FarmingMacroFeature.NoneOption.SWITCHING_FARM) {
                  self.updateStateNext();
               } else if (self.getNoneOption() != FarmingMacroFeature.NoneOption.RETURNING) {
                  if (self.getNoneOption() != FarmingMacroFeature.NoneOption.MOVING && self.getNoneOption() != FarmingMacroFeature.NoneOption.ROTATE
                     || CropFeverTracker.INSTANCE.isReady()
                     || !self.isReadySecondary()) {
                     if (!SqueakyMousematController.INSTANCE.isText(self.getMacroName())) {
                        if (self.getNoneOption() == FarmingMacroFeature.NoneOption.REWARP
                           || self.getNoneOption() == FarmingMacroFeature.NoneOption.WAIT_REWARP
                           || !self.isReadyPrimary()) {
                           if (MinecraftAccessor.getInstance().gui.screen() != null
                              && !(MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen)) {
                              FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
                              self.applyTimestamp(DurationKt.toDuration(RangesKt.random(new LongRange(300L, 600L), Random.Default), DurationUnit.MILLISECONDS));
                           } else if (!CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextAux, false, 1, null)) {
                              FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
                           } else {
                              if (self.getNoneOption() == FarmingMacroFeature.NoneOption.SUSPENDED) {
                                 FarmingMacroFeature.farmingRouteLane = null;
                                 self.applyNoneOption(FarmingMacroFeature.NoneOption.FIND_LANE);
                              }

                              int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
                              if (selectedSlot != FarmingMacroFeature.count) {
                                 FarmingMacroFeature.count = selectedSlot;
                                 InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
                                 self.applyTimestamp(DurationKt.toDuration(RangesKt.random(new LongRange(50L, 500L), Random.Default), DurationUnit.MILLISECONDS));
                              }

                              if (!CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextExtra, false, 1, null)) {
                                 self.applyEnabled(false, false, false);
                              } else if (!self.getHandleVisitors()
                                 || self.getNoneOption() == FarmingMacroFeature.NoneOption.REWARP
                                 || self.getNoneOption() == FarmingMacroFeature.NoneOption.WAIT_REWARP
                                 || !self.isReady()) {
                                 if (!FarmingMacroFeature.CobwebFailsafe.INSTANCE.isReadyPrimary()) {
                                    if (FarmingMacroFeature.farmingRouteSnapshot != null) {
                                       FarmingRouteSnapshot farmingRouteSnapshot2 = FarmingMacroFeature.farmingRouteSnapshot;
                                       if (FarmingMacroFeature.INSTANCE.getNoneOption() == FarmingMacroFeature.NoneOption.FIND_LANE
                                          || FarmingMacroFeature.INSTANCE.getNoneOption() == FarmingMacroFeature.NoneOption.ROTATE
                                          || FarmingMacroFeature.INSTANCE.getNoneOption() == FarmingMacroFeature.NoneOption.MOVING) {
                                          boolean matched = FarmingMacroFeature.enabledPrimary;
                                          FarmingMacroFeature.enabledPrimary = false;
                                          if (!FarmRouteValidator.matchesFarmRouteValidator(FarmRouteValidator.INSTANCE, farmingRouteSnapshot2, MinecraftAccessor.getPlayer().position(), 0.0, 4, null)) {
                                             String macroName2 = FarmingMacroFeature.INSTANCE.getMacroName();
                                             String str = NebulaRuntime.formatText(
                                                FarmRouteValidator.INSTANCE.computeDistance(farmingRouteSnapshot2, MinecraftAccessor.getPlayer().position())
                                             );
                                             FarmingMacroFeature.NoneOption noneOption = FarmingMacroFeature.INSTANCE.getNoneOption();
                                             String text = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position());
                                             String text2 = matched ? "flying back" : "warping";
                                             String text3 = text;
                                             FarmingMacroFeature.NoneOption noneOption2 = noneOption;
                                             String text4 = str;
                                             NebulaChatLogger.logText(
                                                macroName2, "Off route: distance=" + text4 + " state=" + noneOption2 + " pos=" + text3 + ", " + text2
                                             );
                                             if (matched) {
                                                Iterable lanes = farmingRouteSnapshot2.getLanes();
                                                Collection list = new ArrayList();

                                                for (Object item : lanes) {
                                                   FarmingRouteLane farmingRouteLane2 = (FarmingRouteLane)item;
                                                   Vec3[] vecs = new Vec3[]{farmingRouteLane2.getStart(), farmingRouteLane2.getEnd()};
                                                   Iterable iterable2 = CollectionsKt.listOf(vecs);
                                                   CollectionsKt.addAll(list, iterable2);
                                                }

                                                lanes = (List)list;
                                                Iterator it2 = lanes.iterator();
                                                if (!it2.hasNext()) {
                                                   throw new NoSuchElementException();
                                                }

                                                list = (Collection)it2.next();
                                                Object item2;
                                                if (!it2.hasNext()) {
                                                   item2 = list;
                                                } else {
                                                   Vec3 vec2 = (Vec3)list;
                                                   double distance = vec2.distanceTo(MinecraftAccessor.getPlayer().position());

                                                   do {
                                                      Object item3 = it2.next();
                                                      Vec3 vec3 = (Vec3)item3;
                                                      double distance2 = vec3.distanceTo(MinecraftAccessor.getPlayer().position());
                                                      if (Double.compare(distance, distance2) > 0) {
                                                         list = (Collection)item3;
                                                         distance = distance2;
                                                      }
                                                   } while (it2.hasNext());

                                                   item2 = list;
                                                }

                                                FarmingMacroFeature.INSTANCE.applyVec((Vec3)item2, true);
                                             } else {
                                                FarmingMacroFeature.INSTANCE.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
                                             }

                                             return;
                                          }
                                       }
                                    }

                                    if ((self.getNoneOption() == FarmingMacroFeature.NoneOption.MOVING || self.getNoneOption() == FarmingMacroFeature.NoneOption.DROPDOWN)
                                       && ServerTickTracker.INSTANCE.isLaggingOverMs(300L)) {
                                       FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
                                    } else {
                                       switch (FarmingMacroFeature.CountArrayHolder.countArray[self.getNoneOption().ordinal()]) {
                                          case 1:
                                          case 8:
                                          case 9:
                                          case 10:
                                          case 11:
                                          case 12:
                                             break;
                                          case 2:
                                             self.updateStateInitial();
                                             break;
                                          case 3:
                                             self.updateStateFallback();
                                             break;
                                          case 4:
                                             self.updateStateSecondary();
                                             break;
                                          case 5:
                                             self.updateStateAlt();
                                             break;
                                          case 6:
                                             self.updateStateExtra();
                                             break;
                                          case 7:
                                             self.updateStatePrimary();
                                             break;
                                          case 13:
                                             FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
                                             break;
                                          default:
                                             throw new NoWhenBranchMatchedException();
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         } else {
            if (self.getNoneOption() != FarmingMacroFeature.NoneOption.WAIT_REWARP) {
               self.updateStateExtra();
            }
         }
      }
   }

    static void updateStateSecondary(FarmingMacroFeature self) {
      if (FarmingMacroFeature.farmingRouteLane == null) {
         self.updateStateInitial();
      } else {
         FarmingRouteLane farmingRouteLane2 = FarmingMacroFeature.farmingRouteLane;
         if (RotationController.INSTANCE.isStateSecondary() || RotationController.INSTANCE.isRunning()) {
            self.applyEnabled(false, false, false);
         } else if (FarmingRouteStore.INSTANCE.isReadyPrimary()) {
            NebulaChatLogger.logText(
               self.getMacroName(),
               "Starting rewarp from " + self.computeLabelPrimary(farmingRouteLane2) + " pos=" + NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position())
            );
            self.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
         } else {
            if (FarmingMacroFeature.farmingRouteSnapshot != null) {
               FarmSetup setup = FarmingMacroFeature.farmingRouteSnapshot.getSetup();
               if (setup != null) {
                  SkyblockCropType farmType = setup.getFarmType();
                  if (farmType != null) {
                     SkyblockCropType skyblockCropType = farmType;
                     if (!FarmingToolCatalog.INSTANCE.canHandleWheat(skyblockCropType)) {
                        if (!FarmingToolCatalog.INSTANCE.canHandleWheatSecondary(skyblockCropType)) {
                           self.applyLabelPrimary("You don't have a " + skyblockCropType.getLabel() + " farming tool in your inventory.");
                           return;
                        }

                        FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
                        self.applySkyblockCropType(skyblockCropType);
                        return;
                     }

                     if (HotbarSwapManager.INSTANCE.isState()) {
                        FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
                        return;
                     }

                     self.applyFarmingInput(farmingRouteLane2.getFrom().getInput(), true);
                     if (KotlinStdlib.durationCompare(FarmingMacroFeature.contextFallback.getElapsedDuration(), self.computeTimestamp(farmingRouteLane2)) > 0) {
                        String macroName2 = self.getMacroName();
                        String str = self.computeLabelPrimary(farmingRouteLane2);
                        String text = NebulaRuntime.formatText(farmingRouteLane2.resolveDistanceForVec(MinecraftAccessor.getPlayer().position()));
                        String text2 = NebulaRuntime.formatText(farmingRouteLane2.resolveDistanceForVecSecondary(MinecraftAccessor.getPlayer().position()));
                        int idx = FarmingMacroFeature.tickCounter;
                        String text3 = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position());
                        String text4 = NebulaRuntime.resolveTextEntry(farmingRouteLane2.getEnd());
                        String text5 = text3;
                        int index = idx;
                        String text6 = text2;
                        String text7 = text;
                        String text8 = str;
                        NebulaChatLogger.logText(
                           macroName2,
                           "Lane timeout on "
                              + text8
                              + " progress="
                              + text7
                              + " laneDistance="
                              + text6
                              + " stoppedTicks="
                              + index
                              + " pos="
                              + text5
                              + " end="
                              + text4
                              + ", rewarping"
                        );
                        self.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
                        return;
                     }

                     String text9 = self.computeLabel(farmingRouteLane2);
                     if (text9 != null) {
                        FarmingMacroFeature.INSTANCE.applyLabel(text9);
                        return;
                     }

                     if (FarmingMacroFeature.tickCounter >= 100) {
                        String macroName3 = self.getMacroName();
                        String text10 = self.computeLabelPrimary(farmingRouteLane2);
                        int index2 = FarmingMacroFeature.tickCounter;
                        String text11 = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position());
                        String text12 = NebulaRuntime.resolveTextEntry(farmingRouteLane2.getEnd());
                        String text13 = text11;
                        int index3 = index2;
                        String text14 = text10;
                        NebulaChatLogger.logText(macroName3, "Stuck on " + text14 + " for " + index3 + " ticks pos=" + text13 + " end=" + text12 + ", rewarping");
                        self.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
                     }

                     return;
                  }
               }
            }

            self.applyLabelPrimary("Selected farm has no farm type.");
         }
      }
   }

    static FarmSetup resolveFarmSetupForVec(FarmingMacroFeature self, Vec3 vec2) {
      Iterable items2 = FarmingRouteStore.INSTANCE.getItems();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));

      for (Object item : items2) {
         FarmSetup farmSetup2 = (FarmSetup)item;
         list.add(FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(farmSetup2));
      }

      items2 = (List)list;
      Collection list2 = new ArrayList();

      for (Object item2 : items2) {
         boolean matched;
         label70: {
            FarmingRouteSnapshot farmingRouteSnapshot2 = (FarmingRouteSnapshot)item2;
            if (farmingRouteSnapshot2.isState()) {
               SkyblockCropType farmType = farmingRouteSnapshot2.getSetup().getFarmType();
               if (farmType != null) {
                  SkyblockCropType skyblockCropType = farmType;
                  matched = FarmingToolCatalog.INSTANCE.canHandleWheatSecondary(skyblockCropType);
               } else {
                  matched = false;
               }

               if (matched) {
                  matched = true;
                  break label70;
               }
            }

            matched = false;
         }

         if (matched) {
            list2.add(item2);
         }
      }

      items2 = (List)list2;
      Iterator it = items2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item3 = it.next();
         if (!it.hasNext()) {
            obj = item3;
         } else {
            FarmingRouteSnapshot farmingRouteSnapshot3 = (FarmingRouteSnapshot)item3;
            double value = FarmRouteValidator.INSTANCE.computeDistance(farmingRouteSnapshot3, vec2);

            do {
               Object item4 = it.next();
               FarmingRouteSnapshot farmingRouteSnapshot4 = (FarmingRouteSnapshot)item4;
               double value2 = FarmRouteValidator.INSTANCE.computeDistance(farmingRouteSnapshot4, vec2);
               if (Double.compare(value, value2) > 0) {
                  item3 = item4;
                  value = value2;
               }
            } while (it.hasNext());

            obj = item3;
         }
      }

      FarmingRouteSnapshot farmingRouteSnapshot5 = (FarmingRouteSnapshot)obj;
      if (farmingRouteSnapshot5 != null) {
         FarmingRouteSnapshot farmingRouteSnapshot6 = FarmRouteValidator.INSTANCE.canHandleFarmingRouteSnapshot(farmingRouteSnapshot5, vec2, 10.0) ? farmingRouteSnapshot5 : null;
         if (farmingRouteSnapshot6 != null) {
            return farmingRouteSnapshot6.getSetup();
         }
      }

      return null;
   }

    static boolean isReadySecondary(FarmingMacroFeature self) {
      Object farmingRouteSnapshot2 = FarmingMacroFeature.farmingRouteSnapshot;
      if (farmingRouteSnapshot2 != null) {
         JacobSContestFeature.FarmSwitch farmSwitch = JacobSContestFeature.INSTANCE.resolveFarmSwitchForFarmSetup(((FarmingRouteSnapshot) farmingRouteSnapshot2).getSetup());
         if (farmSwitch != null) {
            FarmingMacroFeature.INSTANCE.applyNoneOption(farmSwitch, "for Jacob's Contest");
            return true;
         }
      }

      if (self.getHandlePests()) {
         boolean hasState = JacobsContestTracker.INSTANCE.hasState();
         boolean matched = FarmingRouteStore.INSTANCE.isReadyPrimary() || FarmingRouteStore.INSTANCE.isReadyFallback();
         if (!hasState || JacobsContestTracker.INSTANCE.isCount(self.getContestPestCleanupTiming(), matched)) {
            PestVacuumController.Settings settings = new PestVacuumController.Settings(self.resolveTaskForFunction(((kotlin.jvm.functions.Function0) FarmingMacroFeature::runCallbackPrimary)));
            boolean matched2 = self.getCleanPestsOnPath()
               && PestVacuumController.INSTANCE
                  .isState(
                     PestVacuumController.Settings.copyWithDefaults(
                        settings, ((Runnable) FarmingMacroFeature::updateStatePending), false, self.getPathPestFov().doubleValue(), 2, null
                     )
                  );
            boolean matched3 = (hasState || self.getPestCleanupTiming() == 1 || matched) && PestVacuumController.INSTANCE.isCount(self.getPestThreshold().intValue());
            if (matched2 || matched3) {
               FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);
               if (!matched2) {
                  self.updateStateCurrent();
                  self.applyContext(settings);
               }

               return true;
            }
         }
      }

      Object obj = AutoSprayonatorFeature.INSTANCE.isReadyPrimary() ? AutoSprayonatorFeature.INSTANCE : null;
      if (obj == null) {
         obj = AutoPestRepellentFeature.INSTANCE.isReady() ? AutoPestRepellentFeature.INSTANCE : null;
      }

      farmingRouteSnapshot2 = obj;
      if (farmingRouteSnapshot2 != null) {
         FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);
         ((SubTaskBase)(farmingRouteSnapshot2)).startTask(Unit.INSTANCE, ((kotlin.jvm.functions.Function0) FarmingMacroFeature::runCallbackSecondary));
         return true;
      } else if (PestExchangeTask.INSTANCE.isReadyPrimary()) {
         FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);
         if (!PestExchangeTask.INSTANCE.isAbiphone()) {
            self.updateStateCurrent();
         }

         PestExchangeTask.INSTANCE.applyUnit(Unit.INSTANCE, ((kotlin.jvm.functions.Function0) FarmingMacroFeature::runCallback));
         return true;
      } else if (CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextCurrent, false, 1, null) && !PersonalCompactorManager.INSTANCE.resolveItems(false).isEmpty()) {
         FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);
         FarmingMacroFeature.contextCurrent.reset();
         NebulaChatLogger.logText(self.getMacroName(), "Turning personal compactors back on");
         PersonalCompactorManager.INSTANCE.processEnabled(true, new PersonalCompactorManager.ActionEntry(((kotlin.jvm.functions.Function0) FarmingMacroFeature::runCallbackNext), ((kotlin.jvm.functions.Function1) str -> FarmingMacroFeature.onLabelPrimary((java.lang.String) str))));
         return true;
      } else if (FarmingMacroFeature.enabled && CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextCached, false, 1, null)) {
         FarmingMacroFeature.enabled = false;
         NebulaChatLogger.processText(self.getMacroName(), "Leaving the restarting server");
         FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);
         self.updateStateCurrent();
         SkyblockMacroBase.swapLobbyWithDefaults(self, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
         return true;
      } else {
         return false;
      }
   }

    static Vec3 computeVec(FarmingMacroFeature self, FarmingRouteSnapshot farmingRouteSnapshot2) {
      Iterator it = farmingRouteSnapshot2.getSetup().getNodes().iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         FarmingNode farmingNode = (FarmingNode)it.next();
         int idx = 0;
         int y = farmingNode.getPos().getY();

         while (it.hasNext()) {
            FarmingNode farmingNode2 = (FarmingNode)it.next();
            idx = farmingNode2.getPos().getY();
            if (y < idx) {
               y = idx;
            }
         }

         int index = y;
         Iterable nodes = farmingRouteSnapshot2.getSetup().getNodes();
         Collection list = new ArrayList();

         for (Object item : nodes) {
            FarmingNode farmingNode3 = (FarmingNode)item;
            if (farmingNode3.getPos().getY() == index) {
               list.add(item);
            }
         }

         nodes = (List)list;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(nodes, 10));

         for (Object item2 : nodes) {
            FarmingNode farmingNode4 = (FarmingNode)item2;
            list2.add(WorldUtils.topCenterOf(farmingNode4.getPos().getBlockPos()));
         }

         nodes = (List)list2;
         Iterator it2 = nodes.iterator();
         if (!it2.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Object obj = it2.next();
            Object item3;
            if (!it2.hasNext()) {
               item3 = obj;
            } else {
               Vec3 vec2 = (Vec3)obj;
               double distance = vec2.distanceTo(MinecraftAccessor.getPlayer().position());

               do {
                  Object item4 = it2.next();
                  Vec3 vec3 = (Vec3)item4;
                  double distance2 = vec3.distanceTo(MinecraftAccessor.getPlayer().position());
                  if (Double.compare(distance, distance2) > 0) {
                     obj = item4;
                     distance = distance2;
                  }
               } while (it2.hasNext());

               item3 = obj;
            }

            return (Vec3)item3;
         }
      }
   }

    static void updateStatePrimary(FarmingMacroFeature self) {
      BlockPos pos;
      label76: {
         FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
         FarmingPosition farmingPosition = FarmingRouteStore.INSTANCE.getFarmingPosition();
         if (farmingPosition != null) {
            pos = farmingPosition.getBlockPos();
            if (pos != null) {
               break label76;
            }
         }

         pos = FarmingRouteStore.INSTANCE.getBlockPos();
         if (pos == null) {
            self.applyLabelPrimary("Selected setup spawn is missing.");
            return;
         }
      }

      BlockPos pos2 = pos;
      if (CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextAlt, false, 1, null)) {
         self.applyLabelPrimary("Timed out waiting for /warp garden.");
      } else if ((MinecraftAccessor.getInstance().gui.screen() == null || MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen)
         && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (!self.isReadyPrimary()) {
            if (player.onGround() && !(WorldUtils.horizontalDistance(player.getDeltaMovement(), Vec3.ZERO) > 0.03)) {
               if (WorldUtils.blockDistance(MobHeadTextureUtil.resolveBlockPosForEntity(player), pos2) > 2.0) {
                  boolean flag;
                  if (FarmingMacroFeature.vec != null) {
                     Vec3 vec2 = FarmingMacroFeature.vec;
                     flag = !(player.position().distanceTo(vec2) <= 2.0);
                  } else {
                     flag = false;
                  }

                  if (flag) {
                     self.applyBlockPos(pos2);
                  }
               } else {
                  self.applyNoneOption(FarmingMacroFeature.NoneOption.RESTORING_SETUP);
                  PestSwapSettings.INSTANCE.applyFunctionPrimary(((kotlin.jvm.functions.Function0) () -> { FarmingMacroFeature.processFarmingMacroFeature((FarmingMacroFeature)(self)); return kotlin.Unit.INSTANCE; }), ((kotlin.jvm.functions.Function1) (_a0) -> { FarmingMacroFeature.processFarmingMacroFeature((FarmingMacroFeature)(self), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; }));
               }
            }
         }
      }
   }

    static void updateStateActive(FarmingMacroFeature self) {
      if (FarmingMacroFeature.farmingRouteSnapshot != null) {
         FarmSetup setup = FarmingMacroFeature.farmingRouteSnapshot.getSetup();
         if (setup != null) {
            FarmingPosition farmingPosition = setup.getFarmingPosition();
            if (farmingPosition != null) {
               FarmingPosition farmingPosition2 = farmingPosition;
               if (!Objects.equals(FarmRouteUtils.toRoutePos(MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer())), farmingPosition2)) {
                  return;
               }

               Float factor = FarmingRouteStore.INSTANCE.getFactor();
               boolean flag;
               if (factor != null) {
                  float amount = factor.floatValue();
                  flag = Math.abs(Rotation.COMPANION.resolveFactorAlt(amount - MinecraftAccessor.getPlayer().getYRot())) <= 20.0F;
               } else {
                  flag = false;
               }

               boolean matched = flag;
               if (Objects.equals(FarmingRouteStore.INSTANCE.getFarmingPosition(), farmingPosition2) && matched) {
                  return;
               }

               if (!CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextActive, false, 1, null)) {
                  return;
               }

               FarmingMacroFeature.contextActive.reset();
               String macroName2 = self.getMacroName();
               FarmingPosition farmingPosition3 = FarmingRouteStore.INSTANCE.getFarmingPosition();
               Float factor2 = FarmingRouteStore.INSTANCE.getFactor();
               float yRot = MinecraftAccessor.getPlayer().getYRot();
               Float amount2 = factor2;
               FarmingPosition farmingPosition4 = farmingPosition3;
               NebulaChatLogger.logText(
                  macroName2, "Garden spawn is at " + farmingPosition4 + " facing " + amount2 + ", moving it to this farm's start " + farmingPosition2 + " facing " + yRot
               );
               NebulaChatLogger.valueWithDefaults("/setspawn", false, 2, null);
               return;
            }
         }
      }
   }

    static void updateStateFallback(FarmingMacroFeature self) {
      if (FarmingMacroFeature.farmingRouteLane == null) {
         self.updateStateInitial();
      } else {
         FarmingRouteLane farmingRouteLane2 = FarmingMacroFeature.farmingRouteLane;
         Rotation rotation = farmingRouteLane2.getFrom().getRotation().getRotation();
         self.applyEnabled(false, false, false);
         if (!RotationController.INSTANCE.isStateSecondary() && !RotationController.INSTANCE.isRunning()) {
            if (Rotation.COMPANION.getRotationSecondary().computeDistance(rotation) > 0.1F && SqueakyMousematController.INSTANCE.isState(rotation, self.getMacroName())) {
               InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            } else if (Math.abs(Rotation.COMPANION.getRotationSecondary().resolveRotationSecondary(rotation).getYaw()) > 1.0F
               || Rotation.COMPANION.getRotationSecondary().computeDistance(rotation) > 3.0F) {
               RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new ViewAim(rotation, 1.0F),
                  new AimSettings(false),
                  false,
                  4,
                  null
               );
            } else if (!SqueakyMousematController.INSTANCE.isSQUEAKYMOUSEMAT()) {
               self.updateStateActive();
               FarmingMacroFeature.tickCounter = 0;
               FarmingMacroFeature.contextFallback.reset();
               String macroName2 = self.getMacroName();
               String str = self.computeLabelPrimary(farmingRouteLane2);
               String text = farmingRouteLane2.getFrom().getInput().getText();
               long val = KotlinStdlib.durationInWholeSeconds(self.computeTimestamp(farmingRouteLane2));
               String text2 = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position());
               long val2 = val;
               String text3 = text;
               String text4 = str;
               NebulaChatLogger.logText(macroName2, "Starting " + text4 + " keys=" + text3 + " timeout=" + val2 + "s pos=" + text2);
               self.applyNoneOption(farmingRouteLane2.getKind() == FarmSegmentType.DROPDOWN ? FarmingMacroFeature.NoneOption.DROPDOWN : FarmingMacroFeature.NoneOption.MOVING);
            }
         }
      }
   }

    static void onReceive(FarmingMacroFeature self, ChatEvent.Receive receive) {
      String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
      if (!FarmingMacroFeature.enabled) {
         Iterable iterable = FarmingMacroFeature.itemsFallback;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               String text = (String)obj;
               if (str.startsWith(text)) {
                  flag = false;
                  break;
               }
            }
         }

         if (!flag) {
            FarmingMacroFeature.enabled = true;
            FarmingMacroFeature.contextCached.reset();
            NebulaChatLogger.processText(self.getMacroName(), "The server is restarting, swapping lobby.");
            return;
         }
      }
   }

    static void applyLabel(FarmingMacroFeature self, String str) {
      self.applyEnabled(false, false, false);
      if (FarmingMacroFeature.farmingRouteSnapshot == null) {
         self.applyLabelPrimary("No validated route snapshot.");
      } else {
         FarmingRouteSnapshot farmingRouteSnapshot2 = FarmingMacroFeature.farmingRouteSnapshot;
         if (FarmingMacroFeature.farmingRouteLane == null) {
            self.updateStateInitial();
         } else {
            FarmingRouteLane farmingRouteLane2 = FarmingMacroFeature.farmingRouteLane;
            int idx = farmingRouteLane2.getIndex() % farmingRouteSnapshot2.getLanes().size();
            String macroName2 = self.getMacroName();
            String text = self.computeLabelPrimary(farmingRouteLane2);
            String text2 = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position());
            int index2 = ((FarmingRouteLane)farmingRouteSnapshot2.getLanes().get(idx)).getIndex();
            String text3 = text2;
            String text4 = text;
            NebulaChatLogger.logText(macroName2, "Completing " + text4 + " completion=" + str + " pos=" + text3 + " nextLane=" + index2);
            FarmingMacroFeature.farmingRouteLane = (FarmingRouteLane)farmingRouteSnapshot2.getLanes().get(idx);
            FarmingMacroFeature.tickCounter = 0;
            self.applyNoneOption(FarmingMacroFeature.NoneOption.ROTATE);
            if (!Objects.equals(FarmingMacroFeature.farmingRouteLane.getFrom().getInput(), farmingRouteLane2.getFrom().getInput())) {
               self.applyTimestamp(self.getTimestamp());
            } else {
               self.updateStateFallback();
               if (self.getNoneOption() == FarmingMacroFeature.NoneOption.MOVING) {
                  self.updateStateSecondary();
               }
            }
         }
      }
   }

    static Vec3 computeVecPrimary(FarmingMacroFeature self, FarmingRouteSnapshot farmingRouteSnapshot2) {
      Vec3 vec2 = MinecraftAccessor.getPlayer().position();
      Iterable lanes = farmingRouteSnapshot2.getLanes();
      Iterator it = lanes.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Object obj = it.next();
         Object item;
         if (!it.hasNext()) {
            item = obj;
         } else {
            FarmingRouteLane farmingRouteLane2 = (FarmingRouteLane)obj;
            double value = farmingRouteLane2.resolveDistanceForVecSecondary(vec2);

            do {
               Object item2 = it.next();
               FarmingRouteLane farmingRouteLane3 = (FarmingRouteLane)item2;
               double value2 = farmingRouteLane3.resolveDistanceForVecSecondary(vec2);
               if (Double.compare(value, value2) > 0) {
                  obj = item2;
                  value = value2;
               }
            } while (it.hasNext());

            item = obj;
         }

         FarmingRouteLane farmingRouteLane4 = (FarmingRouteLane)item;
         return farmingRouteLane4.getStart().lerp(farmingRouteLane4.getEnd(), RangesKt.coerceIn(farmingRouteLane4.resolveDistanceForVec(vec2), 0.0, 1.0));
      }
   }

    static boolean isReadyPending(FarmingMacroFeature self) {
      if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), self) && !self.isPaused() && self.getNoneOption() == FarmingMacroFeature.NoneOption.MOVING) {
         Iterable iterable = FarmingMacroFeature.itemsSecondary;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               SubTaskBase subTaskBase = (SubTaskBase)obj;
               if (subTaskBase.isRunning()) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

    static void applyFarmSetupPrimary(FarmingMacroFeature self, FarmSetup farmSetup2) {
      if (!self.isReadyPending()) {
         NebulaChatLogger.processTextSecondary(self.getMacroName(), "Farming Macro must be farming to switch farms.");
      } else {
         String str;
         String text;
         label28: {
            text = farmSetup2.getName();
            if (FarmingMacroFeature.farmingRouteSnapshot != null) {
               FarmSetup setup = FarmingMacroFeature.farmingRouteSnapshot.getSetup();
               if (setup != null) {
                  str = setup.getName();
                  break label28;
               }
            }

            str = null;
         }

         if (Objects.equals(text, str)) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Already farming '" + farmSetup2.getName() + "'.");
         } else if (!FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(farmSetup2).isState()) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Farm '" + farmSetup2.getName() + "' isn't finished.");
         } else {
            self.applyNoneOption(new JacobSContestFeature.FarmSwitch(farmSetup2, false), "by command");
         }
      }
   }

    static boolean shouldReturnBack(FarmingMacroFeature self) {
      Iterable iterable = FarmingMacroFeature.itemsSecondary;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = true;
      } else {
         Iterator it = iterable.iterator();

         flag = true;
         while (it.hasNext()) {

            Object obj = it.next();
            SubTaskBase subTaskBase = (SubTaskBase)obj;
            if (subTaskBase.isRunning()) {
               flag = false;
               break;
            }
         }
      }

      return flag;
   }

    static boolean isReady(FarmingMacroFeature self) {
      if (!CropFeverTracker.INSTANCE.isReady() && (!JacobsContestTracker.INSTANCE.hasState() || self.getVisitorsDuringContest())) {
         if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive() || !VisitorMenuParser.INSTANCE.isEnabled()) {
            return false;
         } else if (VisitorMenuParser.INSTANCE.getLookupMap().size() < ((Number)VisitorsMacroFeature.INSTANCE.getMinimumVisitorsRequired().getValue()).intValue()) {
            return false;
         } else {
            NebulaChatLogger.processText(self.getMacroName(), "Found some visitors, serving them now");
            if (self.isReadyCached()) {
               self.updateStateCurrent();
            }

            MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
            VisitorServiceTask.INSTANCE
               .executeNativeUnit(
                  Unit.INSTANCE, new VisitorServiceTask.VisitorSettings(true, ((kotlin.jvm.functions.Function0) FarmingMacroFeature::resolveVisitorsServed), ((kotlin.jvm.functions.Function0) FarmingMacroFeature::runCallbackExtra))
               );
            return true;
         }
      } else {
         return false;
      }
   }

    static void updateStateAlt(FarmingMacroFeature self) {
      if (FarmingMacroFeature.farmingRouteLane == null) {
         self.updateStateInitial();
      } else {
         FarmingRouteLane farmingRouteLane2 = FarmingMacroFeature.farmingRouteLane;
         if (!RotationController.INSTANCE.isStateSecondary() && !RotationController.INSTANCE.isRunning()) {
            FarmingMacroFeature.processFarmingMacroFeature(self, farmingRouteLane2.getFrom().getInput(), false, 2, null);
            boolean flag = MinecraftAccessor.getPlayer().position().distanceTo(farmingRouteLane2.getEnd()) <= 1.3;
            if (MinecraftAccessor.getPlayer().onGround() && flag) {
               self.applyLabel("dropdown landed");
            } else if (KotlinStdlib.durationCompare(FarmingMacroFeature.contextFallback.getElapsedDuration(), DurationKt.toDuration(8, DurationUnit.SECONDS)) > 0) {
               String macroName2 = self.getMacroName();
               String str = self.computeLabelPrimary(farmingRouteLane2);
               String text = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position());
               String text2 = NebulaRuntime.resolveTextEntry(farmingRouteLane2.getEnd());
               String text3 = text;
               String text4 = str;
               NebulaChatLogger.logText(macroName2, "Dropdown timeout on " + text4 + " pos=" + text3 + " end=" + text2);
               self.applyLabelPrimary("Dropdown landing timed out.");
            }
         } else {
            FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
         }
      }
   }

    static String computeLabel(FarmingMacroFeature self, FarmingRouteLane farmingRouteLane2) {
      boolean flag = MinecraftAccessor.getPlayer().position().distanceTo(farmingRouteLane2.getEnd()) <= 0.9;
      if (MinecraftAccessor.getPlayer().onGround()
         && WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().getDeltaMovement(), Vec3.ZERO) < 0.01) {
         int idx = FarmingMacroFeature.tickCounter++;
      } else {
         FarmingMacroFeature.tickCounter = 0;
      }
      return switch (FarmingMacroFeature.CountArrayHolder.countArrayPrimary[farmingRouteLane2.getKind().ordinal()]) {
         case 1 -> flag && self.canHandleFarmingRouteLane(farmingRouteLane2, MinecraftAccessor.getPlayer().position())
         ? "target plane crossed"
         : (flag && FarmingMacroFeature.tickCounter >= 3 ? "stopped at target" : null);
         case 2 -> {
            String str = "dropdown landed";
            yield MinecraftAccessor.getPlayer().onGround() && flag ? str : null;
         }
         case 3 -> {
            String text = "standing on rewarp";
            yield FarmingRouteStore.INSTANCE.isReadyPrimary() ? text : null;
         }
         default -> throw new NoWhenBranchMatchedException();
      };
   }

    static void applyEnabled(FarmingMacroFeature self, boolean flag, boolean flag2, boolean flag3) {
      if (flag) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      } else {
         MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
      }

      if (flag3) {
         InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
      }

      InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
      InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyJump);
      InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyShift);
      InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keySprint);
      if (flag) {
         HotbarSlotStack.INSTANCE.resetState();
      }

      if (flag2) {
         RotationController.INSTANCE.stopTask();
      }
   }

    static void updateStateInitial(FarmingMacroFeature self) {
      if (FarmingMacroFeature.farmingRouteSnapshot == null) {
         self.applyLabelPrimary("No validated route snapshot.");
      } else {
         FarmingRouteSnapshot farmingRouteSnapshot2 = FarmingMacroFeature.farmingRouteSnapshot;
         FarmingRouteLane farmingRouteLane2 = FarmRouteValidator.INSTANCE.computeFarmingRouteLane(farmingRouteSnapshot2, MinecraftAccessor.getPlayer().position());
         if (farmingRouteLane2 == null) {
            self.applyLabelPrimary("Unable to reacquire route lane.");
         } else {
            FarmingMacroFeature.farmingRouteLane = farmingRouteLane2;
            String macroName2 = self.getMacroName();
            String str = self.computeLabelPrimary(FarmingMacroFeature.farmingRouteLane);
            String text = NebulaRuntime.formatText(FarmingMacroFeature.farmingRouteLane.resolveDistanceForVecSecondary(MinecraftAccessor.getPlayer().position()));
            String text2 = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position());
            String text3 = text;
            String text4 = str;
            NebulaChatLogger.logText(macroName2, "Found lane " + text4 + " laneDistance=" + text3 + " pos=" + text2);
            self.applyNoneOption(FarmingMacroFeature.NoneOption.ROTATE);
         }
      }
   }

    static void applyFarmingInput(FarmingMacroFeature self, FarmingInput farmingInput, boolean flag) {
      if (MinecraftAccessor.getInstance().missTime > 10) {
         NebulaChatLogger.logText(self.getMacroName(), "Attack cooldown = " + MinecraftAccessor.getInstance().missTime + ", releasing attack");
         InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
      } else {
         MovementController.OverrideClientInput.INSTANCE
            .setOverrides(
               farmingInput.isForward() || flag && self.canHandleFarmingInput(farmingInput),
               farmingInput.isBackward(),
               farmingInput.isLeft(),
               farmingInput.isRight(),
               farmingInput.isJump(),
               farmingInput.isSneak(),
               farmingInput.isSprint()
            );
         InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
         InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
      }
   }

    static String computeLabelPrimary(FarmingMacroFeature self, FarmingRouteLane farmingRouteLane2) {
      int index2 = farmingRouteLane2.getIndex();
      int x = farmingRouteLane2.getFrom().getPos().getX();
      int y = farmingRouteLane2.getFrom().getPos().getY();
      int z = farmingRouteLane2.getFrom().getPos().getZ();
      int x2 = farmingRouteLane2.getTo().getPos().getX();
      int y2 = farmingRouteLane2.getTo().getPos().getY();
      int z2 = farmingRouteLane2.getTo().getPos().getZ();
      FarmSegmentType kind = farmingRouteLane2.getKind();
      int idx = z2;
      int index = y2;
      int index3 = x2;
      int index4 = z;
      int index5 = y;
      int index6 = x;
      int index7 = index2;
      return "lane #" + index7 + " " + index6 + "," + index5 + "," + index4 + "->" + index3 + "," + index + "," + idx + " kind=" + kind;
   }

    static boolean canHandleFarmingInput(FarmingMacroFeature self, FarmingInput farmingInput) {
      return farmingInput.isLeft() != farmingInput.isRight()
         && !farmingInput.isForward()
         && !farmingInput.isBackward()
         && !farmingInput.isJump()
         && !farmingInput.isSneak()
         && !farmingInput.isSprint()
         && Math.abs(
               Rotation.COMPANION
                  .resolveFactorAlt(
                     MinecraftAccessor.getPlayer().getYRot()
                        - Rotation.COMPANION.resolveFactorSecondary(MinecraftAccessor.getPlayer().getYRot())
                  )
            )
            <= 0.4F
         && PlayerSpatialUtil.isForwardClear(MinecraftAccessor.getPlayer().position(), 0.02, MinecraftAccessor.getPlayer().getYRot());
   }

    static Unit onIndex(Integer intVal, FarmSetup farmSetup2, String str) {
      if (FarmingMacroFeature.INSTANCE.getNoneOption() != FarmingMacroFeature.NoneOption.SWITCHING_FARM) {
         return Unit.INSTANCE;
      } else {
         if (intVal != null && intVal == 0) {
            FarmingMacroFeature.INSTANCE.applyLabelPrimary("Couldn't reach '" + farmSetup2.getName() + "' after retrying through the Barn.");
         } else if (intVal != null) {
            FarmingMacroFeature.INSTANCE.handleTeleportingTo(intVal);
         } else {
            NebulaChatLogger.processTextPrimary(FarmingMacroFeature.INSTANCE.getMacroName(), "Couldn't get to '" + farmSetup2.getName() + "', teleporting to the Barn and retrying.");
            FarmingMacroFeature.INSTANCE.handleTeleportingTo(0);
         }

         return Unit.INSTANCE;
      }
   }

    static FarmingMacroFeature.UnknownOption resolveUnknownOptionForCount(FarmingMacroFeature self, int idx) {
      Integer intVal = PestVacuumController.INSTANCE.getItems().indexOf(idx);
      int index = intVal.intValue();
      int index2 = 0;
      if ((index >= 0 ? intVal : null) != null) {
         index2 = (index >= 0 ? intVal : null).intValue();
         EnumEntries entries = FarmingMacroFeature.UnknownOption.getEntries();
         Integer orNull = ArraysKt.getOrNull(FarmingMacroFeature.INSTANCE.getCountArray(), index2);
         FarmingMacroFeature.UnknownOption unknownOption = (FarmingMacroFeature.UnknownOption)entries.get(orNull != null ? RangesKt.coerceIn((int)(orNull), (int)(0), (int)(2)) : 0);
         if (unknownOption != null) {
            return unknownOption;
         }
      }

      return FarmingMacroFeature.UnknownOption.UNKNOWN;
   }

    static void applyBlockPos(FarmingMacroFeature self, BlockPos pos) {
      BlockPos pos2 = MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer());
      NebulaChatLogger.logText(self.getMacroName(), "Warp landed at " + pos2 + " instead of the saved spawn " + pos);
      if (FarmingRouteStore.INSTANCE.getFarmingPosition() != null) {
         Pair[] pairs = new Pair[]{
            TuplesKt.to("position", NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position())),
            TuplesKt.to("expectedSpawn", pos.getX() + "," + pos.getY() + "," + pos.getZ())
         };
         FarmingMacroFeature.InvalidSpawnFailsafe.INSTANCE.triggerFailsafe(MapsKt.mapOf(pairs));
      }

      FarmingRouteStore.INSTANCE.applyFarmingPosition(FarmRouteUtils.toRoutePos(pos2), MinecraftAccessor.getPlayer().getYRot());
      FarmingMacroFeature.farmingRouteLane = null;
      self.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
   }
}
