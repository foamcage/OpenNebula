package zip.nebula.client.feature.rift;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.assets.IconSource;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafter;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafterSettings;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.entity.SkullTextureResolver;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.crux.CruxAccessoryTier;
import zip.nebula.client.feature.rift.crux.CruxAreaTravelHandler;
import zip.nebula.client.feature.rift.crux.CruxBehaviorContext;
import zip.nebula.client.feature.rift.crux.CruxCombat;
import zip.nebula.client.feature.rift.crux.CruxMacroHudOverlay;
import zip.nebula.client.feature.rift.crux.CruxMilestoneGoal;
import zip.nebula.client.feature.rift.crux.CruxMobBehavior;
import zip.nebula.client.feature.rift.crux.CruxMobCandidate;
import zip.nebula.client.feature.rift.crux.CruxMobScanner;
import zip.nebula.client.feature.rift.crux.CruxPlanInput;
import zip.nebula.client.feature.rift.crux.CruxProgress;
import zip.nebula.client.feature.rift.crux.CruxStrafeController;
import zip.nebula.client.feature.rift.crux.CruxTalismanPlanner;
import zip.nebula.client.feature.rift.crux.CruxTalismanState;
import zip.nebula.client.feature.rift.crux.CruxTeleportValidator;
import zip.nebula.client.feature.rift.crux.RiftCruxMobType;
import zip.nebula.client.feature.rift.crux.ScribeCruxHandler;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;

/** Extracted helper routines for {@link CruxMacroFeature}. */
final class CruxMacroTasks {
    private CruxMacroTasks() {}

    static void updateCruxMacroNext(CruxMacroFeature self) {
      if (CruxMacroFeature.component == null) {
         self.handleMacroState(CruxMacroFeature.MacroState.HUNT);
      } else {
         CruxBehaviorContext cruxBehaviorContext = CruxMacroFeature.component;
         cruxBehaviorContext.refreshLastPosition();
         if (MobHeadTextureUtil.matchesEntityAlt(cruxBehaviorContext.getTargetEntity()) && cruxBehaviorContext.getTargetEntity().isAlive()) {
            if (CruxMobBehavior.REGISTRY.forCruxType(cruxBehaviorContext.getCruxType()).isValidTarget(cruxBehaviorContext.getCandidate())) {
               self.handleLeavingThe(cruxBehaviorContext);
            } else if (self.canComponentAlt(cruxBehaviorContext.getCandidate())) {
               NebulaChatLogger.logText(
                  self.getMacroName(), "The " + cruxBehaviorContext.getCruxType().getLabel() + " at " + cruxBehaviorContext.getTargetEntity().blockPosition() + " is falling into the void"
               );
               CruxMacroFeature.lookupCache.put(cruxBehaviorContext.getTargetEntity(), Unit.INSTANCE);
               if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               }

               self.handleLeavingThe(cruxBehaviorContext);
            } else {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null) {
                  LocalPlayer player2 = player;
                  CruxMobBehavior cruxMobBehavior = CruxMobBehavior.REGISTRY.forCruxType(cruxBehaviorContext.getCruxType());
                  if (cruxMobBehavior.getStatusLabel() == null && player2.position().distanceTo(cruxBehaviorContext.getLastKnownPos()) > 112.0) {
                     self.handleSkipping(cruxBehaviorContext, "Too far away");
                  } else {
                     if (cruxMobBehavior.getStatusLabel() == null) {
                        Iterable iterable = self.collectItems();
                        boolean flag;
                        if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                           flag = false;
                        } else {
                           label178: {
                              for (Object item : iterable) {
                                 EnderMan enderMan = (EnderMan)item;
                                 if ((double)enderMan.distanceTo(cruxBehaviorContext.getTargetEntity()) < 8.0) {
                                    flag = true;
                                    break label178;
                                 }
                              }

                              flag = false;
                           }
                        }

                        if (flag) {
                           NebulaChatLogger.logText(self.getMacroName(), "An Enderman came up to the " + cruxBehaviorContext.getCruxType().getLabel());
                           self.handleLeavingThe(cruxBehaviorContext);
                           return;
                        }
                     }

                     boolean matched;
                     if (CruxMacroFeature.cruxMob != null) {
                        RiftCruxMobType riftCruxMobType = CruxMacroFeature.cruxMob;
                        matched = self.hasRiftCruxMobType(riftCruxMobType);
                     } else {
                        matched = false;
                     }

                     boolean matched2 = matched;
                     RiftZone riftZone = RiftModule.INSTANCE.getRiftZone();
                     if (cruxMobBehavior.getStatusLabel() == null && matched2 && CruxMacroFeature.TRACKED_SET.contains(riftZone)) {
                        CruxMacroFeature.currentLookupCache.put(cruxBehaviorContext.getTargetEntity(), Unit.INSTANCE);
                        self.handleSkipping(cruxBehaviorContext, "Going after it led into " + riftZone.getLabel());
                     } else if (cruxMobBehavior.getStatusLabel() != null || cruxBehaviorContext.getHitCount() != 0 || CruxMacroFeature.active || matched2 || !self.canComponent(cruxBehaviorContext)) {
                        if (cruxMobBehavior.tickBehavior(cruxBehaviorContext)) {
                           CruxMacroFeature.activeComponent = null;
                           CruxMacroFeature.currentComponent = null;
                           CruxMacroFeature.currentCounter = 0;
                           FireVeilController.INSTANCE.stopIfRunning();
                           if (!CruxMacroFeature.active && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                              PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                           }

                           CruxMacroFeature.active = true;
                        } else {
                           CruxMacroFeature.active = false;
                           if (CruxMacroFeature.currentComponent == cruxBehaviorContext) {
                              CruxMacroFeature.currentComponent = null;
                              CruxMacroFeature.currentLookupCache.put(cruxBehaviorContext.getTargetEntity(), Unit.INSTANCE);
                              self.handleSkipping(cruxBehaviorContext, "No path to it");
                           } else {
                              if (CruxMacroFeature.activeComponent == cruxBehaviorContext) {
                                 CruxMacroFeature.activeComponent = null;
                                 CruxMacroFeature.currentCounter++;
                                 if (CruxMacroFeature.currentCounter >= 10) {
                                    self.handleSkipping(cruxBehaviorContext, "Can't get to it");
                                    return;
                                 }
                              }

                              CruxCombat combatOverride = cruxMobBehavior.getCombatOverride(cruxBehaviorContext);
                              Integer slot = combatOverride.getSlot();
                              int idx = slot != null ? slot : CruxMacroFeature.counter;
                              HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "crux-macro", null, 4, null);
                              if (player2.getInventory().getSelectedSlot() == idx) {
                                 CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(cruxBehaviorContext.getTargetEntity());
                                 CombatStrategy weapon = combatOverride.getWeapon();
                                 if (weapon == null) {
                                    weapon = CruxMacroFeature.combatHelper;
                                 }

                                 CombatStrategy combatStrategy = weapon;
                                 boolean isNoWalking = combatOverride.isNoWalking();
                                 List list = CollectionsKt.plus(combatOverride.getBlacklistedAreas(), self.collectItemsSafe());
                                 RotationSettings rotationSettings = new RotationSettings(self.getRotationSpeed().doubleValue(), true);
                                 PathfindingEngine.Settings settings = new PathfindingEngine.Settings(new WalkSettings(null, false, null, false, true, false, null, null, false, 0.0, null, 2031, null));
                                 Runnable task = CruxMacroFeature.callback;
                                 Runnable task2 = CruxMacroFeature.activeCallback;
                                 Runnable task3 = CruxMacroFeature.currentCallback;
                                 Runnable task4 = CruxMacroFeature.primaryCallback;
                                 FireVeilController.INSTANCE.updateFB(
                                    combatTarget,
                                    new FireVeilController.CombatSettings(combatStrategy, isNoWalking, rotationSettings, settings, list, task, task2, task3, task4)
                                 );
                              }
                           }
                        }
                     }
                  }
               }
            }
         } else {
            self.handleComponentAlt(cruxBehaviorContext);
         }
      }
   }

    static List collectItemsNow(CruxMacroFeature self) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return CollectionsKt.emptyList();
      } else {
         LocalPlayer player2 = player;
         List list = self.collectItems();
         Iterable iterable = CruxMobScanner.INSTANCE.findCandidatesInRange(96.0, SetsKt.minus(self.getTrackedSet(), CruxMacroFeature.ACTIVE_TRACKED_SET));
         Collection list2 = new ArrayList();

         for (Object item : iterable) {
            CruxMobCandidate cruxMobCandidate = (CruxMobCandidate)item;
            if (CruxMacroFeature.lookupCache.getIfPresent(cruxMobCandidate.getEntity()) == null
               && CruxMacroFeature.activeLookupCache.getIfPresent(cruxMobCandidate.getEntity()) == null
               && CruxMacroFeature.currentLookupCache.getIfPresent(cruxMobCandidate.getEntity()) == null) {
               list2.add(item);
            }
         }

         iterable = (List)list2;
         list2 = new ArrayList();

         for (Object item2 : iterable) {
            CruxMobCandidate cruxMobCandidate2 = (CruxMobCandidate)item2;
            CruxMobBehavior cruxMobBehavior = CruxMobBehavior.REGISTRY.forCruxType(cruxMobCandidate2.getCruxType());
            if (!cruxMobBehavior.isValidTarget(cruxMobCandidate2) && !cruxMobBehavior.shouldPrioritizeTarget(cruxMobCandidate2)) {
               list2.add(item2);
            }
         }

         iterable = (List)list2;
         list2 = new ArrayList();

         for (Object item3 : iterable) {
            CruxMobCandidate cruxMobCandidate3 = (CruxMobCandidate)item3;
            if (Math.abs(cruxMobCandidate3.getEntity().getY() - player2.getY()) <= 24.0) {
               list2.add(item3);
            }
         }

         iterable = (List)list2;
         list2 = new ArrayList();

         for (Object item4 : iterable) {
            CruxMobCandidate cruxMobCandidate4 = (CruxMobCandidate)item4;
            if (!cruxMobCandidate4.getEntity().isInWater()) {
               list2.add(item4);
            }
         }

         iterable = (List)list2;
         list2 = new ArrayList();

         for (Object item5 : iterable) {
            CruxMobCandidate cruxMobCandidate5 = (CruxMobCandidate)item5;
            Iterable iterable2 = list;
            boolean matched;
            if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
               matched = true;
            } else {
               label176: {
                  for (Object item6 : iterable2) {
                     EnderMan enderMan = (EnderMan)item6;
                     if ((double)enderMan.distanceTo(cruxMobCandidate5.getEntity()) < 10.0) {
                        matched = false;
                        break label176;
                     }
                  }

                  matched = true;
               }
            }

            if (matched) {
               list2.add(item5);
            }
         }

         iterable = (List)list2;
         list2 = new ArrayList();

         for (Object item7 : iterable) {
            CruxMobCandidate cruxMobCandidate6 = (CruxMobCandidate)item7;
            if (!CruxMacroFeature.INSTANCE.canComponentAlt(cruxMobCandidate6)) {
               list2.add(item7);
            }
         }

         iterable = (List)list2;
         list2 = new ArrayList();

         for (Object item8 : iterable) {
            CruxMobCandidate cruxMobCandidate7 = (CruxMobCandidate)item8;
            if (self.isComponent(cruxMobCandidate7)) {
               list2.add(item8);
            }
         }

         return (List)list2;
      }
   }

    static void onStart(CruxMacroFeature self, ClientTickEvent.Start start) {
      if (self.shouldCruxMacroNow()) {
         self.updateCruxMacroCached();
      } else if (!self.isCruxMacroSafe()) {
         self.returnOrStop("Not in the Rift.");
      } else if (SkyBlockProfileTracker.INSTANCE.isAltActive()) {
         self.updateCruxMacroMain();
         if (RiftModule.INSTANCE.getRiftZone() == RiftZone.Oubliette) {
            self.handleTextNow("Sent to the Oubliette, leaving the Rift to get out.");
         } else if (!AutoCrafter.INSTANCE.isRunning() && !InventoryTaskManager.INSTANCE.isRunning()) {
            int cruxMacro = self.getCruxMacro();
            if ((1 <= cruxMacro) && (cruxMacro < 31)) {
               self.updateCruxMacro();
            } else {
               self.updateCruxMacroDetail();
               if (CruxMacroFeature.nextCounter > 0) {
                  CruxMacroFeature.nextCounter += -1;
                  if (CruxMacroFeature.nextCounter == 0) {
                     self.updateCruxMacroLocal();
                  }
               }

               Iterable all_behaviors = CruxMobBehavior.REGISTRY.getALL_BEHAVIORS();

               for (Object item : all_behaviors) {
                  CruxMobBehavior cruxMobBehavior = (CruxMobBehavior)item;
                  cruxMobBehavior.onPostTick();
               }

               if ((CruxMacroFeature.macroState == CruxMacroFeature.MacroState.HUNT || CruxMacroFeature.macroState == CruxMacroFeature.MacroState.FIGHT) && self.isCruxMacroNow()) {
                  FireVeilController.INSTANCE.stopIfRunning();
                  if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                     PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  }
               } else if (!self.isCruxMacro()) {
                  if (CruxMacroFeature.macroState != CruxMacroFeature.MacroState.FIGHT && CruxMacroFeature.macroState != CruxMacroFeature.MacroState.CRAFT) {
                     Iterable all_behaviors2 = CruxMobBehavior.REGISTRY.getALL_BEHAVIORS();
                     boolean matched;
                     if (all_behaviors2 instanceof Collection && ((Collection)all_behaviors2).isEmpty()) {
                        matched = false;
                     } else {
                        Iterator it = all_behaviors2.iterator();

                        matched = false;
                        while (it.hasNext()) {

                           Object obj = it.next();
                           CruxMobBehavior cruxMobBehavior2 = (CruxMobBehavior)obj;
                           if (cruxMobBehavior2.shouldSuppressAttack()) {
                              matched = true;
                              break;
                           }
                        }
                     }

                     if (matched) {
                        return;
                     }
                  }

                  switch (CruxMacroFeature.macroState) {
                     case SELECT:
                        self.updateCruxMacroInternal();
                        break;
                     case HUNT:
                        self.updateCruxMacroActive();
                        break;
                     case FIGHT:
                        self.updateCruxMacroNext();
                        break;
                     case LOOT:
                        self.updateCruxMacroCore();
                        break;
                     case CRAFT:
                        self.handleMacroState(CruxMacroFeature.MacroState.SELECT);
                        break;
                     default:
                        throw new NoWhenBranchMatchedException();
                  }
               }
            }
         }
      }
   }

    static boolean canComponent(CruxMacroFeature self, CruxBehaviorContext cruxBehaviorContext) {
      CruxMacroFeature.primaryCounter += -1;
      if (CruxMacroFeature.primaryCounter > 0) {
         return false;
      } else {
         CruxMacroFeature.primaryCounter = 5;
         Iterable iterable = self.collectItemsNow();
         Collection list = new ArrayList();

         for (Object item : iterable) {
            CruxMobCandidate cruxMobCandidate = (CruxMobCandidate)item;
            if (cruxMobCandidate.getEntity() != cruxBehaviorContext.getTargetEntity()) {
               list.add(item);
            }
         }

         iterable = (List)list;
         Iterator it = iterable.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
               obj = item2;
            } else {
               CruxMobCandidate cruxMobCandidate2 = (CruxMobCandidate)item2;
               double value = self.resolveComponent(cruxMobCandidate2);

               do {
                  Object item3 = it.next();
                  CruxMobCandidate cruxMobCandidate3 = (CruxMobCandidate)item3;
                  double value2 = self.resolveComponent(cruxMobCandidate3);
                  if (Double.compare(value, value2) > 0) {
                     item2 = item3;
                     value = value2;
                  }
               } while (it.hasNext());

               obj = item2;
            }
         }

         obj = (CruxMobCandidate)obj;
         if ((CruxMobCandidate)obj == null) {
            return false;
         } else {
            CruxMobCandidate cruxMobCandidate4 = (CruxMobCandidate)obj;
            double value3 = self.resolveComponent(cruxBehaviorContext.getCandidate());
            double value4 = self.resolveComponent(cruxMobCandidate4);
            if (value4 + 8.0 >= value3) {
               return false;
            } else {
               obj = self.getMacroName();
               String label = cruxBehaviorContext.getCruxType().getLabel();
               BlockPos pos = cruxBehaviorContext.getTargetEntity().blockPosition();
               BlockPos pos2 = cruxMobCandidate4.getEntity().blockPosition();
               String label2 = cruxMobCandidate4.getCruxType().getLabel();
               BlockPos pos3 = pos;
               String str = label;
               String text = "Switching from the " + str + " at " + pos3 + " (cost %.1f) to the " + label2 + " at " + pos2 + " (cost %.1f)";
               Object[] objs = new Object[]{value3, value4};
               NebulaChatLogger.logText((String)obj, String.format(text, objs));
               self.handleComponent(cruxMobCandidate4);
               return true;
            }
         }
      }
   }

    static boolean canComponentAlt(CruxMacroFeature self, CruxMobCandidate cruxMobCandidate) {
      LivingEntity entity = cruxMobCandidate.getEntity();
      if (cruxMobCandidate.getCruxType() != RiftCruxMobType.PUFF && !entity.onGround()) {
         if (cruxMobCandidate.getCruxType() == RiftCruxMobType.SCRIBE && ScribeCruxHandler.INSTANCE.getStatusLabel() != null) {
            return false;
         } else {
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level == null) {
               return false;
            } else {
               ClientLevel level2 = level;
               AABB boundingBox = entity.getBoundingBox();
               MutableBlockPos mutableBlockPos = new MutableBlockPos();
               Pair[] pairs = new Pair[]{
                  TuplesKt.to(boundingBox.minX, boundingBox.minZ), TuplesKt.to(boundingBox.minX, boundingBox.maxZ), TuplesKt.to(boundingBox.maxX, boundingBox.minZ), TuplesKt.to(boundingBox.maxX, boundingBox.maxZ)
               };
               List list = CollectionsKt.listOf(pairs);
               Iterable iterable = list;
               boolean flag;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  flag = true;
               } else {
                  Iterator it = iterable.iterator();

                  flag = true;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     Pair pair = (Pair)obj;
                     double value = ((Number)pair.component1()).doubleValue();
                     double value2 = ((Number)pair.component2()).doubleValue();
                     Iterable iterable2 = RangesKt.downTo((int)Math.floor(entity.getY()), level2.getMinY());
                     boolean matched;
                     if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                        matched = true;
                     } else {
                        label79: {
                           Iterator it2 = iterable2.iterator();

                           while (it2.hasNext()) {
                              int idx = ((IntIterator)it2).nextInt();
                              mutableBlockPos.set((int)Math.floor(value), idx, (int)Math.floor(value2));
                              if (!level2.getBlockState(mutableBlockPos).getCollisionShape(level2, mutableBlockPos).isEmpty()) {
                                 matched = false;
                                 break label79;
                              }
                           }

                           matched = true;
                        }
                     }

                     if (!matched) {
                        flag = false;
                        break;
                     }
                  }
               }

               return flag;
            }
         }
      } else {
         return false;
      }
   }

    static void handleRiftCruxMobType(CruxMacroFeature self, RiftCruxMobType riftCruxMobType, LivingEntity livingEntity2) {
      if (riftCruxMobType != RiftCruxMobType.PUFF) {
         Map map = CruxMacroFeature.activeCacheMap;
         Iterator it = (Iterator)map.get(riftCruxMobType);
         Object obj;
         if (it == null) {
            List list = new ArrayList();
            map.put(riftCruxMobType, list);
            obj = list;
         } else {
            obj = it;
         }

         List list2 = (List)obj;
         if (list2.size() < 30) {
            BlockPos pos = BlockPos.containing(MobHeadTextureUtil.resolveVecForEntity(livingEntity2));
            Iterable iterable = list2;
            boolean matched;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched = true;
            } else {
               it = iterable.iterator();

               matched = true;
               while (it.hasNext()) {

                  Object item = it.next();
                  BlockPos pos2 = (BlockPos)item;
                  if (pos2.closerThan(pos, 4.0)) {
                     matched = false;
                     break;
                  }
               }
            }

            if (matched) {
               iterable = riftCruxMobType.getItems();
               boolean matched2;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  matched2 = true;
               } else {
                  it = iterable.iterator();

                  matched2 = true;
                  while (it.hasNext()) {

                     Object item2 = it.next();
                     BlockPos pos3 = (BlockPos)item2;
                     if (pos3.closerThan(pos, 4.0)) {
                        matched2 = false;
                        break;
                     }
                  }
               }

               if (matched2) {
                  list2.add(pos);
               }
            }
         }
      }
   }

    static void updateCruxMacroNow(CruxMacroFeature self) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (player2.isAlive()
            && CruxMacroFeature.macroState != CruxMacroFeature.MacroState.CRAFT
            && MinecraftAccessor.getInstance().gui.screen() == null
            && MinecraftAccessor.getInstance().gui.overlay() == null) {
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
               ClientLevel level2 = level;
               CombatTarget fb = FireVeilController.INSTANCE.getFB();
               CombatTarget combatTarget;
               if (fb != null) {
                  CombatTarget combatTarget2 = fb;
                  combatTarget = FireVeilController.INSTANCE.isRunning() ? combatTarget2 : null;
               } else {
                  combatTarget = null;
               }

               CombatTarget combatTarget3 = combatTarget;
               LivingEntity livingEntity2 = null;
               double value = 9.0;

               for (LivingEntity livingEntity3 : level2.getEntitiesOfClass(LivingEntity.class, player2.getBoundingBox().inflate(3.0))) {
                  if (livingEntity3.isAlive() && !livingEntity3.isInvisible() && (!(combatTarget3 != null) || (!combatTarget3.matchesEntity(livingEntity3)))) {
                     double distSq = player2.distanceToSqr(livingEntity3);
                     if (!(distSq > value) && SkullTextureResolver.INSTANCE.canHandleEntityPrimary(livingEntity3) && !SkullTextureResolver.INSTANCE.canHandleEntityFallback(livingEntity3)) {
                        Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(player2.getEyePosition(), livingEntity3.getEyePosition());
                        if (!(Math.abs(Rotation.COMPANION.resolveFactorAlt(livingEntity3.yHeadRot - rotation.getYaw())) >= 45.0F)
                           && RaycastUtil.raycastBlockDefault(
                                    RaycastUtil.INSTANCE, player2.getEyePosition(), livingEntity3.getEyePosition(), false, false, false, false, null, 124, null
                                 )
                                 .getType()
                              == Type.MISS) {
                           value = distSq;
                           livingEntity2 = livingEntity3;
                        }
                     }
                  }
               }

               if (livingEntity2 != null) {
                  if (livingEntity2 != CruxMacroFeature.livingEntity) {
                     NebulaChatLogger.logText(self.getMacroName(), "Attacked by " + livingEntity2.getName().getString() + ", hitting it back");
                     if (CruxMacroFeature.livingEntity == null) {
                        Iterable all_behaviors = CruxMobBehavior.REGISTRY.getALL_BEHAVIORS();

                        for (Object item : all_behaviors) {
                           CruxMobBehavior cruxMobBehavior = (CruxMobBehavior)item;
                           cruxMobBehavior.onMobKilled();
                        }

                        FireVeilController.INSTANCE.stopIfRunning();
                     }

                     CruxMacroFeature.livingEntity = livingEntity2;
                     CruxMacroFeature.lastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                     CruxMacroFeature.activeCounter = RangesKt.random(new IntRange(1, 2), Random.Default);
                  }
               }
            }
         }
      }
   }

    static String getText(CruxMacroFeature self) {
      RiftCruxMobType riftCruxMobType = CruxMacroFeature.cruxMob;
      Iterator it = CruxMobBehavior.REGISTRY.getALL_BEHAVIORS().iterator();

      String str;
      str = null;
      while (it.hasNext()) {
            CruxMobBehavior cruxMobBehavior = (CruxMobBehavior)it.next();
            String statusLabel = cruxMobBehavior.getStatusLabel();
            if (statusLabel == null) {
               continue;
            }

            str = statusLabel;
            break;
         }

      String text = str;
      RiftCruxMobType riftCruxMobType2 = CruxMacroFeature.component != null ? CruxMacroFeature.component.getCruxType() : null;
      if (self.shouldCruxMacroNow()) {
         str = "Leaving the Rift";
      } else if (self.isTravelling()) {
         if (riftCruxMobType != null) {
            str = "Travelling to " + riftCruxMobType.getRiftZone().getLabel();
            if (str != null) {
               return str;
            }
         }

         str = "Entering the Rift";
      } else if (CruxMacroFeature.macroState == CruxMacroFeature.MacroState.CRAFT) {
         label54: {
            if (CruxMacroFeature.cruxTalismanTier != null) {
               str = CruxMacroFeature.cruxTalismanTier.getLabel();
               if (str != null) {
                  break label54;
               }
            }

            str = "upgrade";
         }

         str = "Crafting the " + str;
      } else if (CruxMacroFeature.livingEntity != null) {
         str = "Hitting back a vampire";
      } else {
         str = text;
         if (text == null) {
            str = riftCruxMobType2 != null
               ? "Fighting " + riftCruxMobType2.getLabel()
               : (
                  CruxMacroFeature.macroState == CruxMacroFeature.MacroState.LOOT
                     ? "Waiting for the crux drop"
                     : (riftCruxMobType == null ? "Picking where to hunt" : "Looking for cruxes in " + riftCruxMobType.getRiftZone().getLabel())
               );
         }
      }

      return str;
   }

    static void handleRiftCruxMobTypeNow(CruxMacroFeature self, RiftCruxMobType riftCruxMobType) {
      if (riftCruxMobType == RiftCruxMobType.PUFF) {
         self.handleRiftCruxMobType(riftCruxMobType);
      } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine() && CooldownTimer.hasElapsedWithDefaults(CruxMacroFeature.activeCooldownTimer, false, 1, null)) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            final kotlin.jvm.functions.Function1 captured1 = entry -> CruxMacroFeature.canEntry((java.util.Map.Entry) entry);
            CruxMacroFeature.cacheMap.entrySet().removeIf(((java.util.function.Predicate) arg -> CruxMacroFeature.dispatchHandlerCallback(captured1, arg)));
            Collection items = riftCruxMobType.getItems();
            List list = (List)CruxMacroFeature.activeCacheMap.get(riftCruxMobType);
            if (list == null) {
               list = CollectionsKt.emptyList();
            }

            Iterable iterable = CollectionsKt.plus(items, list);
            Collection list2 = new ArrayList();

            for (Object item : iterable) {
               BlockPos pos = (BlockPos)item;
               if (!CruxMacroFeature.cacheMap.containsKey(pos)) {
                  list2.add(item);
               }
            }

            List list3 = (List)list2;
            Iterable iterable2 = list3;
            Collection list4 = new ArrayList();

            for (Object item2 : iterable2) {
               BlockPos pos2 = (BlockPos)item2;
               if (WorldUtils.centerOf(pos2).distanceTo(player2.position()) > 20.0) {
                  list4.add(item2);
               }
            }

            List list5 = (List)list4;
            BlockPos pos3 = (BlockPos)CollectionsKt.randomOrNull(list5, Random.Default);
            if (pos3 == null) {
               pos3 = (BlockPos)CollectionsKt.randomOrNull(list3, Random.Default);
               if (pos3 == null) {
                  return;
               }
            }

            BlockPos pos4 = pos3;
            CruxMacroFeature.activeCooldownTimer.reset();
            CruxMacroFeature.activeTargetPos = pos4;
            NebulaChatLogger.logText(self.getMacroName(), "Looking for cruxes around " + pos4);
            SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos4);
            WalkSettings walkSettings = new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2047, null);
            List list6 = self.collectItemsSafe();
            PathfindingEngine.handlePathfindingEngineAlt(
               PathfindingEngine.INSTANCE,
               spatialTarget,
               null,
               new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> CruxMacroFeature.collectBlockPos(pos4, (java.lang.String) str)), walkSettings, list6, false),
               null,
               10,
               null
            );
         }
      }
   }

    static void updateCruxMacroActive(CruxMacroFeature self) {
      if (CruxMacroFeature.cruxMob == null) {
         self.handleMacroState(CruxMacroFeature.MacroState.SELECT);
      } else {
         RiftCruxMobType riftCruxMobType = CruxMacroFeature.cruxMob;
         if (MinecraftAccessor.getPlayer() != null) {
            if (self.hasRiftCruxMobType(riftCruxMobType)) {
               self.handleRiftCruxMobTypeSafe(riftCruxMobType);
            } else {
               List list = self.collectItemsNow();
               Iterable iterable = list;

               for (Object item : iterable) {
                  CruxMobCandidate cruxMobCandidate = (CruxMobCandidate)item;
                  CruxMacroFeature.INSTANCE.handleRiftCruxMobType(cruxMobCandidate.getCruxType(), cruxMobCandidate.getEntity());
               }

               Iterable iterable2 = list;
               Iterator it = iterable2.iterator();
               Object obj;
               if (!it.hasNext()) {
                  obj = null;
               } else {
                  Object item2 = it.next();
                  if (!it.hasNext()) {
                     obj = item2;
                  } else {
                     CruxMobCandidate cruxMobCandidate2 = (CruxMobCandidate)item2;
                     double value = self.resolveComponent(cruxMobCandidate2);

                     do {
                        Object item3 = it.next();
                        CruxMobCandidate cruxMobCandidate3 = (CruxMobCandidate)item3;
                        double value2 = self.resolveComponent(cruxMobCandidate3);
                        if (Double.compare(value, value2) > 0) {
                           item2 = item3;
                           value = value2;
                        }
                     } while (it.hasNext());

                     obj = item2;
                  }
               }

               obj = (CruxMobCandidate)obj;
               if ((CruxMobCandidate)obj == null) {
                  if (riftCruxMobType.isReadyPrimary()) {
                     self.handleRiftCruxMobTypeNow(riftCruxMobType);
                  }
               } else {
                  CruxMobCandidate cruxMobCandidate4 = (CruxMobCandidate)obj;
                  self.handleComponent(cruxMobCandidate4);
               }
            }
         }
      }
   }

    static boolean isCruxMacroNow(CruxMacroFeature self) {
      Object player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = ((LocalPlayer) player);
         Iterable iterable = self.collectItems();
         Iterator it = iterable.iterator();
         if (!it.hasNext()) {
            player = null;
         } else {
            Object obj = it.next();
            if (!it.hasNext()) {
               player = obj;
            } else {
               EnderMan enderMan = (EnderMan)obj;
               float distance = enderMan.distanceTo(player2);

               do {
                  Object item = it.next();
                  EnderMan enderMan2 = (EnderMan)item;
                  float distance2 = enderMan2.distanceTo(player2);
                  if (Float.compare(distance, distance2) > 0) {
                     obj = item;
                     distance = distance2;
                  }
               } while (it.hasNext());

               player = obj;
            }
         }

         Object enderMan3 = (player);
         Double value = enderMan3 != null ? (double)((EnderMan) enderMan3).distanceTo(player2) : null;
         if (enderMan3 == null || value == null || value >= 8.0 || !CruxMacroFeature.secondaryActive && value >= 5.0) {
            if (CruxMacroFeature.secondaryActive) {
               CruxMacroFeature.cruxStrafeController.updateCruxStrafe();
            }

            CruxMacroFeature.secondaryActive = false;
            return false;
         } else {
            if (!CruxMacroFeature.secondaryActive) {
               NebulaChatLogger.logText(self.getMacroName(), "Walking away from an Enderman");
            }

            CruxMacroFeature.secondaryActive = true;
            CruxMacroFeature.cruxStrafeController.isPositionNow(((EnderMan) enderMan3).position(), 8.0);
            return true;
         }
      }
   }
}
