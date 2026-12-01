package zip.nebula.client.feature.rift;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.Custom;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.accessor.MinecraftAccessor;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.farming.DreadfarmReturnRoute;
import zip.nebula.client.feature.rift.navigation.RiftReturnSettings;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZoneRoute;
import zip.nebula.client.feature.rift.navigation.StillgoreChateauReturnRoute;
import zip.nebula.client.feature.rift.navigation.VillagePlazaReturnRoute;
public final class RiftReturnFeature extends SubTaskBase implements FeatureBase {
   public static final RiftReturnFeature INSTANCE = new RiftReturnFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory riftReturnCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Rift Return", null, 2, null);
   public static final List ITEMS = CollectionsKt.listOf(BazaarAutomationManager.INSTANCE);
   public static final DropdownSetting hasWarpDelegate;
   public static final DropdownSetting purchaseTypeDelegate;
   public static final BlockPos ANCHOR_POS = new BlockPos(48, 118, 97);
   public static final List ACTIVE_ITEMS;
   public static final BlockPos ACTIVE_ANCHOR_POS = new BlockPos(44, 118, 96);
   public static Instant lastTriggeredAt = System.INSTANCE.now();
   public static RiftReturnFeature.TravelState travelState = RiftReturnFeature.TravelState.NONE;
   public static RiftWarpDestination riftArea;
   public static RiftReturnSettings riftReturnSettings;
   public static int counter;
   public static RiftZoneRoute riftReturnRoute;
   public static Instant activeLastTriggeredAt = System.INSTANCE.now();
   public static final CooldownTimer timeoutTimer = new CooldownTimer(
      DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
      null
   );

   public static final void updateHasWarp() {
      if (INSTANCE.isRunning() && travelState == RiftReturnFeature.TravelState.TELEPORTING) {
         NebulaChatLogger.logText("Entered portal.");
         INSTANCE.handleRiftReturn(RiftReturnFeature.TravelState.PATHFINDING);
         timeoutTimer.reset();
      }
   }

   private void handleRiftReturn(RiftReturnFeature.TravelState travelState2) {
      if (travelState != travelState2) {
         NebulaChatLogger.logText("Rift Return", travelState + " -> " + travelState2);
         travelState = travelState2;
         lastTriggeredAt = System.INSTANCE.now();
      }
   }

   private int getHasWarp() {
      return ((Number)hasWarpDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   private void updateHasWarpNow() {
      Function1 callback = riftReturnSettings != null ? riftReturnSettings.getCallback() : null;
      this.stopTask();
      if (callback != null) {
         callback.invoke("Auto return complete");
      }
   }

   @Override
   public void stopTask() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      if (riftReturnRoute != null) {
         riftReturnRoute.resetTransition();
      }

      riftReturnRoute = null;
      if (this.isRunning()) {
         String str;
         label25: {
            if (riftArea != null) {
               str = riftArea.getLabel();
               if (str != null) {
                  break label25;
               }
            }

            str = "nothing";
         }

         NebulaChatLogger.logText("Rift Return", "Resetting (was targeting " + str + ")");
         this.setRunning(false);
         this.handleRiftReturn(RiftReturnFeature.TravelState.NONE);
         riftArea = null;
         riftReturnSettings = null;
         counter = 0;
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleRiftReturn((RiftWarpDestination)obj, (RiftReturnSettings)obj2);
   }

   @Override
   public List getActiveListeners() {
      return ITEMS;
   }

   public void handleRiftReturn(RiftWarpDestination riftWarpDestination, RiftReturnSettings riftReturnSettings2) {
      NebulaChatLogger.logText("Rift Return", "Starting: " + riftWarpDestination.getLabel() + " " + riftWarpDestination.getRiftZone());
      this.stopIfRunning();
      riftReturnSettings = riftReturnSettings2;
      riftArea = riftWarpDestination;
      counter = 0;
      riftReturnRoute = RiftReturnFeature.RiftReturnRouteFactory.resolveRiftReturnRoute(riftWarpDestination, riftReturnSettings2.isReturnToLivingCave());
      activeLastTriggeredAt = System.INSTANCE.now();
      this.setRunning(true);
      lastTriggeredAt = System.INSTANCE.now();
      NebulaChatLogger.logText("Rift Return", "Started successfully");
   }

   public static final Unit handleText(String str) {
      if (INSTANCE.isRunning() && travelState == RiftReturnFeature.TravelState.TELEPORTING) {
         NebulaChatLogger.logText("Teleported to rift.");
         INSTANCE.handleRiftReturn(RiftReturnFeature.TravelState.PATHFINDING);
         timeoutTimer.reset();
         return Unit.INSTANCE;
      } else {
         return Unit.INSTANCE;
      }
   }

   public static final boolean hasArmorStand(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            return Objects.equals(NebulaRuntime.parseTextSecondary(text), RiftWarpDestination.THE_INTRUDER.getLabel());
         }
      }

      return Objects.equals(null, RiftWarpDestination.THE_INTRUDER.getLabel());
   }

   public static final void handleHasWarpFeature(RiftReturnFeature hasWarpFeature) {
      if (hasWarpFeature.isRunning() && travelState == RiftReturnFeature.TravelState.WARP) {
         hasWarpFeature.handleRiftReturnAlt("Can't aim at the eye from " + ACTIVE_ITEMS.get(counter));
      }
   }


   private void updateHasWarpSafe() {
      if (BazaarAutomationManager.INSTANCE.isRunning()) {
         timeoutTimer.reset();
      } else {
         Object textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         if (textAlt == null) {
            if (this.getHasWarp() != 2) {
               InputController.INSTANCE.leftClick();
            }

            timeoutTimer.reset();
         } else {
            String str = ((String) textAlt);
            if (!Objects.equals(str, "Dimensional Infusion")) {
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
               timeoutTimer.reset();
            } else {
               NebulaChatLogger.logText("Rift Return", "In Dimensional Infusion menu.");
               List items = SkyBlockMenuHelper.INSTANCE.getItems();
               if (items == null) {
                  NebulaChatLogger.logText("How is this null?");
               } else {
                  List list = items;
                  if (Objects.equals(NebulaRuntime.parseTextSecondary(((ItemStack)list.get(13)).getHoverName().getString()), "Dimensional Infusion")) {
                     NebulaChatLogger.logText("Has Free infusions, using one.");
                     SkyBlockMenuHelper.INSTANCE.updateCount(13, 0, ContainerInput.THROW);
                     timeoutTimer.reset();
                     this.handleRiftReturn(this.getHasWarp() != 2 ? RiftReturnFeature.TravelState.TELEPORTING : RiftReturnFeature.TravelState.NONE);
                  } else {
                     NebulaChatLogger.logText("No free infusions.");
                     switch (this.getPurchaseType()) {
                        case 0:
                           NebulaChatLogger.logText("Purchasing using XP Bottles");
                           Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
                           int idx = 0;
                           Map map = new LinkedHashMap();
                           boolean flag = false;

                           for (Object item : itemsFallback) {
                              ItemStack stack = (ItemStack)item;
                              String text = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
                              Object obj = map.get(text);
                              if (obj == null) {
                                 Object list2 = new ArrayList();
                                 map.put(text, ((List) list2));
                                 textAlt = ((list2));
                              } else {
                                 textAlt = obj;
                              }

                              Object list3 = (textAlt);
                              ((List) list3).add(item);
                           }

                           if (map.containsKey("Grand Experience Bottle")) {
                              itemsFallback = (Iterable)MapsKt.getValue(map, "Grand Experience Bottle");
                              idx = 0;

                              for (Object item2 : itemsFallback) {
                                 ItemStack stack2 = (ItemStack)item2;
                                 int count = stack2.getCount();
                                 idx += count;
                              }

                              if (idx >= 32) {
                                 NebulaChatLogger.logText("Found 32 Grand Experience Bottles, using them.");
                                 SkyBlockMenuHelper.INSTANCE.updateCount(11, 0, ContainerInput.THROW);
                                 this.handleRiftReturn(this.getHasWarp() != 2 ? RiftReturnFeature.TravelState.TELEPORTING : RiftReturnFeature.TravelState.NONE);
                                 timeoutTimer.reset();
                                 return;
                              }
                           }

                           if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
                              NebulaChatLogger.processTextSecondary("Rift Return", "Booster cookie is not active");
                              Function1 callback = riftReturnSettings != null ? riftReturnSettings.getFailCallback() : null;
                              this.stopTask();
                              if (callback != null) {
                                 callback.invoke("Inactive Cookie");
                              }

                              return;
                           } else {
                              SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                              BazaarAutomationManager.INSTANCE
                                 .startOrUpdate(
                                    new BazaarTarget("Grand Experience Bottle", BazaarOrderSide.BUY, 32),
                                    new BazaarSettings(((Runnable) RiftReturnFeature::updateHasWarpDirect), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> RiftReturnFeature.handleBazaarFailureReason((BazaarFailureReason) bazaarFailureReason)))
                                 );
                           }
                        default:
                           return;
                        case 1:
                           NebulaChatLogger.logText("Purchasing using Bits");
                           SkyBlockMenuHelper.INSTANCE.updateCount(15, 0, ContainerInput.THROW);
                           timeoutTimer.reset();
                           this.handleRiftReturn(this.getHasWarp() != 2 ? RiftReturnFeature.TravelState.TELEPORTING : RiftReturnFeature.TravelState.NONE);
                     }
                  }
               }
            }
         }
      }
   }




   public static final void handleBlockPos(BlockPos pos) {
      if (INSTANCE.isRunning() && travelState == RiftReturnFeature.TravelState.PATHFINDING) {
         int idx = counter + 1;
         int count = ACTIVE_ITEMS.size();
         int index = idx;
         NebulaChatLogger.logText("Reached eye position " + index + "/" + count + ": " + pos);
         if (riftArea == RiftWarpDestination.THE_INTRUDER) {
            INSTANCE.updateHasWarpNow();
         } else {
            INSTANCE.handleRiftReturn(RiftReturnFeature.TravelState.WARP);
            timeoutTimer.reset();
         }
      }
   }

   private void handleHasWarp(boolean flag) {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      MacroInterruptType macroInterruptType = activeMacro != null ? activeMacro.getPauseReason() : null;
      boolean matched = macroInterruptType != null && macroInterruptType != MacroInterruptType.TRAVEL;
      RiftZoneRoute.TransitionStatus transitionStatus = riftReturnRoute.tickTransition(matched, flag);
      if (!Objects.equals(transitionStatus, RiftZoneRoute.TransitionStatus.Running.INSTANCE)) {
         if (Objects.equals(transitionStatus, RiftZoneRoute.TransitionStatus.Complete.INSTANCE)) {
            this.updateHasWarpNow();
         } else {
            if (!(transitionStatus instanceof RiftZoneRoute.TransitionStatus.Failed)) {
               throw new NoWhenBranchMatchedException();
            }

            this.handleTextNow(((RiftZoneRoute.TransitionStatus.Failed)transitionStatus).getReason());
         }
      }
   }

   public static final void updateHasWarpDirect() {
      if (INSTANCE.isRunning() && travelState == RiftReturnFeature.TravelState.ENTERING) {
         lastTriggeredAt = System.INSTANCE.now();
         NebulaChatLogger.logText("Purchased 32 Grand Experience Bottles.");
         timeoutTimer.reset();
         if (INSTANCE.getHasWarp() == 2) {
            INSTANCE.handleRiftReturn(RiftReturnFeature.TravelState.NONE);
         }
      }
   }

   public static final void handleHasWarpFeatureNow(RiftReturnFeature hasWarpFeature) {
      if (hasWarpFeature.isRunning() && travelState == RiftReturnFeature.TravelState.WARP) {
         ((MinecraftAccessor)zip.nebula.client.util.player.MinecraftAccessor.getInstance()).invokePick(1.0F);
         HitResult hitResult = zip.nebula.client.util.player.MinecraftAccessor.getInstance().hitResult;
         if ((
            hitResult instanceof EntityHitResult
               ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
               : null
         ) instanceof Player) {
            hasWarpFeature.handleRiftReturnAlt("Eye is blocked from " + ACTIVE_ITEMS.get(counter));
         } else {
            NebulaChatLogger.logText("Rift Return", "Opening eye from position " + (counter + 1) + "/" + ACTIVE_ITEMS.size() + ".");
            InputController.INSTANCE.leftClick();
            timeoutTimer.shiftMarkForward(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
         }
      }
   }


   public static final Unit handleBlockPos(BlockPos pos, String str) {
      if (INSTANCE.isRunning() && travelState == RiftReturnFeature.TravelState.PATHFINDING) {
         INSTANCE.handleRiftReturnAlt("Failed to pathfind to " + pos);
         return Unit.INSTANCE;
      } else {
         return Unit.INSTANCE;
      }
   }

   @Subscribe
   private void onPre(MinecraftTickEvent.Pre pre) {
      if (this.isRunning()) {
         Instant instant = System.INSTANCE.now();
         if (riftReturnRoute != null) {
            String entryWaypointName = riftReturnRoute.getEntryWaypointName();
            if (entryWaypointName != null) {
               String text = entryWaypointName;
               if ((travelState == RiftReturnFeature.TravelState.WAITING || travelState == RiftReturnFeature.TravelState.EXIT)
                  && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, activeLastTriggeredAt), DurationKt.toDuration(15, DurationUnit.SECONDS))
                     >= 0) {
                  INSTANCE.handleTextNow(text);
                  return;
               }
            }
         }

         if (riftReturnRoute != null) {
            String exitWaypointName = riftReturnRoute.getExitWaypointName();
            if (exitWaypointName != null) {
               String text2 = exitWaypointName;
               if (travelState == RiftReturnFeature.TravelState.NONE
                  && ((riftReturnRoute != null) && (riftReturnRoute.isReadyToOperate()))
                  && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, lastTriggeredAt), DurationKt.toDuration(15, DurationUnit.SECONDS))
                     >= 0) {
                  INSTANCE.handleTextNow(text2);
                  return;
               }
            }
         }

         if (!BazaarAutomationManager.INSTANCE.isRunning()) {
            if (switch (travelState) {
                  case ENTERING, TELEPORTING, WARP, WAITING, WAITING_FOR_RIFT, WAITING_FOR_WIZARD, WAITING_FOR_HUB -> true;
                  default -> false;
               }
               && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, lastTriggeredAt), DurationKt.toDuration(15, DurationUnit.SECONDS))
                  >= 0) {
               this.handleTextNow("Timed out waiting for Rift return " + travelState);
               return;
            }
         }

         if (SkyBlockProfileTracker.INSTANCE.isAltActive() && SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
            if (travelState == RiftReturnFeature.TravelState.EXIT) {
               this.handleHasWarp(false);
            } else if (travelState == RiftReturnFeature.TravelState.NONE && ((riftReturnRoute != null) && (riftReturnRoute.isReadyToOperate()))) {
               if ((riftReturnRoute != null) && (riftReturnRoute.needsPortalTransition())) {
                  activeLastTriggeredAt = instant;
                  this.handleRiftReturn(RiftReturnFeature.TravelState.EXIT);
               } else {
                  this.handleHasWarp(true);
               }
            } else if (PathfindingMapCache.INSTANCE.isActive()
               || !SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
               || travelState != RiftReturnFeature.TravelState.PATHFINDING
                  && (
                     travelState != RiftReturnFeature.TravelState.NONE
                        || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT
                           && !Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Wizard Tower")
                           && (this.getHasWarp() != 0 || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.HUB)
                  )) {
               if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                  if ((
                        travelState == RiftReturnFeature.TravelState.NONE
                           || travelState == RiftReturnFeature.TravelState.TELEPORTING
                           || travelState == RiftReturnFeature.TravelState.WAITING_FOR_RIFT
                     )
                     && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
                     && PathfindingMapCache.INSTANCE.isActive()) {
                     this.handleRiftReturn(RiftReturnFeature.TravelState.PATHFINDING);
                  }

                  switch (travelState) {
                     case ENTERING:
                        this.updateHasWarpSafe();
                        break;
                     case TELEPORTING:
                        PathfindingEngine pathfindingEngine = PathfindingEngine.INSTANCE;
                        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(ACTIVE_ANCHOR_POS);
                        WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEVER);
                        Runnable task = RiftReturnFeature::updateHasWarp;
                        PathfindingEngine.handlePathfindingEngineAlt(
                           pathfindingEngine,
                           spatialTarget,
                           null,
                           new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> RiftReturnFeature.handleText((java.lang.String) str)), walkSettings),
                           null,
                           10,
                           null
                        );
                        break;
                     case WARP:
                        this.updateHasWarpCached();
                        break;
                     case WAITING:
                        RiftZoneRoute riftZoneRoute = riftReturnRoute;
                        if (riftZoneRoute != null) {
                           if (riftZoneRoute.isInTargetZone() || riftZoneRoute.isReadyToOperate()) {
                              this.handleRiftReturn(RiftReturnFeature.TravelState.EXIT);
                           }
                        } else if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), riftArea.getRiftZone().getLabel())) {
                           this.updateHasWarpNow();
                        }
                        break;
                     case WAITING_FOR_RIFT:
                        if (Objects.equals(SkyBlockMenuHelper.INSTANCE.getTextAlt(), "Dimensional Infusion")) {
                           this.handleRiftReturn(RiftReturnFeature.TravelState.ENTERING);
                           this.updateHasWarpSafe();
                        }
                        break;
                     case WAITING_FOR_WIZARD:
                        if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Wizard Tower")) {
                           this.handleRiftReturn(RiftReturnFeature.TravelState.NONE);
                        }
                        break;
                     case WAITING_FOR_HUB:
                        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB) {
                           this.handleRiftReturn(RiftReturnFeature.TravelState.NONE);
                        }
                        break;
                     case NONE:
                        if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
                           Function1 callback = riftReturnSettings != null ? riftReturnSettings.getFailCallback() : null;
                           this.stopTask();
                           if (callback != null) {
                              callback.invoke("Not on Skyblock");
                           }

                           return;
                        }

                        if (this.getHasWarp() == 2) {
                           NebulaChatLogger.logText("Using rift warp to go to rift.");
                           NebulaChatLogger.valueWithDefaults("/warp rift", false, 2, null);
                           this.handleRiftReturn(RiftReturnFeature.TravelState.WAITING_FOR_RIFT);
                           timeoutTimer.reset();
                           return;
                        }

                        if (!Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Wizard Tower") && this.getHasWarp() != 0) {
                           NebulaChatLogger.logText("Using wizard warp to get to Wizard Tower.");
                           NebulaChatLogger.valueWithDefaults("/warp wizard", false, 2, null);
                           this.handleRiftReturn(RiftReturnFeature.TravelState.WAITING_FOR_WIZARD);
                           timeoutTimer.reset();
                           return;
                        }

                        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.HUB) {
                           NebulaChatLogger.logText("Traveling to Hub to reach the Wizard.");
                           NebulaChatLogger.valueWithDefaults("/hub", false, 2, null);
                           this.handleRiftReturn(RiftReturnFeature.TravelState.WAITING_FOR_HUB);
                           timeoutTimer.reset();
                           return;
                        }

                        NebulaChatLogger.logText("Pathfinding to Wizard");
                        PathfindingEngine pathfindingEngine2 = PathfindingEngine.INSTANCE;
                        SpatialTarget spatialTarget2 = SpatialTargetFactory.fromBlockPos(ANCHOR_POS);
                        Vec3 vec = new Vec3(48.5, 119.8, 101.5);
                        Runnable task2 = RiftReturnFeature::updateHasWarpFast;
                        PathfindingEngine.handlePathfindingEngineAlt(
                           pathfindingEngine2,
                           spatialTarget2,
                           null,
                           new PathfindingEngine.Settings(task2, ((kotlin.jvm.functions.Function1) str -> RiftReturnFeature.handleTextSafe((java.lang.String) str)), vec),
                           null,
                           10,
                           null
                        );
                        break;
                     case PATHFINDING:
                        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
                           NebulaChatLogger.logText("Rift Return", "Not in rift.");
                           return;
                        }

                        BlockPos pos = (BlockPos)ACTIVE_ITEMS.get(counter);
                        PathfindingEngine pathfindingEngine3 = PathfindingEngine.INSTANCE;
                        SpatialTarget spatialTarget3 = SpatialTargetFactory.fromBlockPos(pos);
                        WalkSettings walkSettings2 = new WalkSettings(PathfindingEngine.SneakPolicy.NEVER);
                        Runnable task3 = () -> RiftReturnFeature.handleBlockPos(pos);
                        PathfindingEngine.handlePathfindingEngineAlt(
                           pathfindingEngine3,
                           spatialTarget3,
                           null,
                           new PathfindingEngine.Settings(task3, ((kotlin.jvm.functions.Function1) str -> RiftReturnFeature.handleBlockPos(pos, (java.lang.String) str)), walkSettings2),
                           null,
                           10,
                           null
                        );
                     case EXIT:
                        break;
                     default:
                        throw new NoWhenBranchMatchedException();
                  }
               }
            } else {
               if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), DurationKt.toDuration(15, DurationUnit.SECONDS))
                  >= 0) {
                  Function1 callback2 = riftReturnSettings != null ? riftReturnSettings.getFailCallback() : null;
                  this.stopTask();
                  if (callback2 != null) {
                     callback2.invoke("Rift return native path cache did not become ready.");
                  }
               }
            }
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return riftReturnCategory;
   }


   private int getPurchaseType() {
      return ((Number)purchaseTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }










   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(RiftReturnFeature.class, "hasWarp", "getHasWarp()I", 0),
         new PropertyReference1Impl(RiftReturnFeature.class, "purchaseType", "getPurchaseType()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"None", "Wizard", "Rift"};
      hasWarpDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Wizard Warp", "Have the rift warps unlocked.", strs, null, null, 48, null);
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"XP Bottles", "Bits"};
      purchaseTypeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Purchase Type", "How to purchase the rift return if you don't have it.", strs2, null, null, 48, null
      );
      BlockPos[] posArr = new BlockPos[]{new BlockPos(-49, 103, 70), new BlockPos(-51, 103, 72), new BlockPos(-51, 103, 69)};
      ACTIVE_ITEMS = CollectionsKt.listOf(posArr);
   }

   private void handleTextNow(String str) {
      Function1 callback = riftReturnSettings != null ? riftReturnSettings.getFailCallback() : null;
      this.stopTask();
      if (callback != null) {
         callback.invoke(str);
      }
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning()) {
         if (NebulaRuntime.parseTextSecondary(receive.getMessage().getString()).startsWith("This server is too laggy")) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            SkyblockMacroBase skyblockMacroBase = activeMacro instanceof SkyblockMacroBase ? (SkyblockMacroBase)activeMacro : null;
            if (activeMacro instanceof SkyblockMacroBase) {
               SkyblockMacroBase skyblockMacroBase2 = skyblockMacroBase;
               NebulaChatLogger.processTextPrimary("Rift Return", "Server is too laggy, swapping lobby.");
               this.stopTask();
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
               SkyblockMacroBase.swapLobbyWithDefaults(skyblockMacroBase2, null, null, null, 7, null);
            }
         } else if (travelState == RiftReturnFeature.TravelState.ENTERING
            && NebulaRuntime.parseTextSecondary(receive.getMessage().getString()).startsWith("Select an option:")) {
            Iterator it = receive.getMessage().getSiblings().iterator();

            ClickEvent clickEvent;
            clickEvent = null;
            while (it.hasNext()) {
                  Component component = (Component)it.next();
                  ClickEvent clickEvent2 = component.getStyle().getClickEvent();
                  if (clickEvent2 == null) {
                     continue;
                  }

                  clickEvent = clickEvent2;
                  break;
               }

            ClickEvent clickEvent3 = clickEvent;
            switch ((Object) (clickEvent3)) {
               case ClickEvent.RunCommand _ -> {
      NebulaChatLogger.processTextAlt(((RunCommand)clickEvent3).command(), true);
               }
               case ClickEvent.Custom _ -> {
      zip.nebula.client.util.player.MinecraftAccessor.getPlayer().connection.send(new ServerboundCustomClickActionPacket(((Custom)clickEvent3).id(), ((Custom)clickEvent3).payload()));
               }
               case null, default -> {}
            }

            this.handleRiftReturn(RiftReturnFeature.TravelState.ENTERING);
         }
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      if (riftReturnRoute != null) {
         riftReturnRoute.resetTransition();
      }

      if (this.isRunning()) {
         if (travelState == RiftReturnFeature.TravelState.EXIT) {
            this.handleTextNow("World changed during Rift return exit");
         } else {
            if (worldChangeEvent.getWorld() == null) {
               timeoutTimer.reset();
            }
         }
      }
   }

   private void handleRiftReturnAlt(String str) {
      if (counter + 1 < ACTIVE_ITEMS.size()) {
         NebulaChatLogger.logText("Rift Return", str + ", trying eye position " + (counter + 2) + "/" + ACTIVE_ITEMS.size() + ".");
         int idx = counter++;
         this.handleRiftReturn(RiftReturnFeature.TravelState.PATHFINDING);
         timeoutTimer.reset();
      } else {
         NebulaChatLogger.logText("Rift Return", str + ", no eye positions remain.");
         Function1 callback = riftReturnSettings != null ? riftReturnSettings.getFailCallback() : null;
         this.stopTask();
         if (callback != null) {
            callback.invoke("Failed to click eye from any position");
         }
      }
   }

   public static final void updateHasWarpFast() {
      if (INSTANCE.isRunning() && travelState == RiftReturnFeature.TravelState.NONE) {
         NebulaChatLogger.logText("Found Wizard.");
         INSTANCE.handleRiftReturn(RiftReturnFeature.TravelState.ENTERING);
         timeoutTimer.reset();
      }
   }

   @Subscribe
   private void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
      if (this.isRunning()
         && (
            travelState == RiftReturnFeature.TravelState.TELEPORTING
               || travelState == RiftReturnFeature.TravelState.WAITING_FOR_RIFT
               || travelState == RiftReturnFeature.TravelState.WAITING_FOR_WIZARD
               || travelState == RiftReturnFeature.TravelState.WAITING_FOR_HUB
               || travelState == RiftReturnFeature.TravelState.PATHFINDING && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT
         )) {
         NebulaChatLogger.logText(
            "Rift Return", "Warp failsafe triggered. location: " + SkyBlockProfileTracker.INSTANCE.getEntry() + ", area: " + SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT()
         );
         warpOutFailsafeEvent.cancel();
      }
   }

   private void updateHasWarpCached() {
      Object textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
      if (textAlt == null) {
         LocalPlayer player = zip.nebula.client.util.player.MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            Vec3 vec = player2.position();
            double value = 4.0;
            AABB bounds = new AABB(
               vec.x - value - (double)1,
               vec.y - value - (double)1,
               vec.z - value - (double)1,
               vec.x + value + (double)1,
               vec.y + value + (double)1,
               vec.z + value + (double)1
            );
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(
               SequencesKt.filter(SequencesKt.filter(sequence, RiftReturnFeature.ArmorStandFilter.INSTANCE), new RiftReturnFeature.ConditionPredicate(vec, value)),
               ((kotlin.jvm.functions.Function1) armorStand -> RiftReturnFeature.hasArmorStand((ArmorStand) armorStand))
            );
            Iterator it = sequence2.iterator();
            if (!it.hasNext()) {
               textAlt = null;
            } else {
               Object obj = it.next();
               if (!it.hasNext()) {
                  textAlt = obj;
               } else {
                  ArmorStand armorStand2 = (ArmorStand)obj;
                  float distance = armorStand2.distanceTo(player2);

                  do {
                     Object item = it.next();
                     ArmorStand armorStand3 = (ArmorStand)item;
                     float distance2 = armorStand3.distanceTo(player2);
                     if (Float.compare(distance, distance2) > 0) {
                        obj = item;
                        distance = distance2;
                     }
                  } while (it.hasNext());

                  textAlt = obj;
               }
            }

            Object armorStand4 = (textAlt);
            if ((ArmorStand)(textAlt) == null) {
               NebulaChatLogger.logText("Rift Return", "Couldn't find " + RiftWarpDestination.THE_INTRUDER.getLabel());
            } else {
               ArmorStand armorStand5 = ((ArmorStand) armorStand4);
               NebulaChatLogger.logText("Rift Return", "Rotating to eye ~ " + armorStand5.position() + ".");
               RotationTarget entityAim = new EntityAim(armorStand5, 4.5);
               Runnable task = () -> RiftReturnFeature.handleHasWarpFeatureNow(this);
               Runnable task2 = () -> RiftReturnFeature.handleHasWarpFeature(this);
               RotationController.invokeWithDefaults(RotationController.INSTANCE, entityAim, new AimSettings(true, false, task2, task), false, 4, null);
               timeoutTimer.reset();
            }
         }
      } else {
         String str = ((String) textAlt);
         RotationController.INSTANCE.stopIfRunning();
         if (!Objects.equals(str, "Porhtal")) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            timeoutTimer.reset();
         } else {
            String[] strs = new String[]{riftArea.getLabel()};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
            if (intVal != null) {
               int idx = intVal.intValue();
               if (INSTANCE.isRunning()
                  && travelState == RiftReturnFeature.TravelState.WARP
                  && Objects.equals(SkyBlockMenuHelper.INSTANCE.getTextAlt(), "Porhtal")) {
                  SkyBlockMenuHelper.INSTANCE.updateCount(idx, 0, ContainerInput.THROW);
                  FailsafeWarpDetector.applyWithDefaults(FailsafeWarpDetector.INSTANCE, 0L, 1, null);
                  timeoutTimer.reset();
                  if ((riftReturnRoute != null ? riftReturnRoute.getEntryWaypointName() : null) != null) {
                     activeLastTriggeredAt = System.INSTANCE.now();
                  }

                  INSTANCE.handleRiftReturn(RiftReturnFeature.TravelState.WAITING);
               }
            }
         }
      }
   }

   public static final Unit handleTextSafe(String str) {
      if (INSTANCE.isRunning() && travelState == RiftReturnFeature.TravelState.NONE) {
         NebulaChatLogger.logText("Failed to find Wizard.");
         Function1 callback = riftReturnSettings != null ? riftReturnSettings.getFailCallback() : null;
         INSTANCE.stopTask();
         if (callback != null) {
            callback.invoke("Failed to find Wizard");
         }

         return Unit.INSTANCE;
      } else {
         return Unit.INSTANCE;
      }
   }

   public void handleRiftWarpDestination(RiftWarpDestination riftWarpDestination, RiftReturnSettings riftReturnSettings2) {
      if (this.isRunning() && riftArea == riftWarpDestination && ((riftReturnSettings != null) && (riftReturnSettings.isReturnToLivingCave() == riftReturnSettings2.isReturnToLivingCave()))) {
         riftReturnSettings = riftReturnSettings2;
      } else {
         this.handleRiftReturn(riftWarpDestination, riftReturnSettings2);
      }
   }


   public static final Unit handleBazaarFailureReason(BazaarFailureReason bazaarFailureReason) {
      if (INSTANCE.isRunning() && travelState == RiftReturnFeature.TravelState.ENTERING) {
         NebulaChatLogger.logText("Failed to purchase 32 Grand Experience Bottles.");
         Function1 callback = riftReturnSettings != null ? riftReturnSettings.getFailCallback() : null;
         INSTANCE.stopTask();
         if (callback != null) {
            callback.invoke("Failed to purchase 32 Grand Experience Bottles");
         }

         return Unit.INSTANCE;
      } else {
         return Unit.INSTANCE;
      }
   }

   public static final class ArmorStandFilter implements Function1 {
      public static final RiftReturnFeature.ArmorStandFilter INSTANCE = new RiftReturnFeature.ArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }

   

   public static enum TravelState {
      NONE,
      ENTERING,
      TELEPORTING,
      WAITING_FOR_RIFT,
      WAITING_FOR_WIZARD,
      WAITING_FOR_HUB,
      PATHFINDING,
      WARP,
      WAITING,
      EXIT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class ConditionPredicate implements Function1 {
      public final Vec3 targetPosition;
      public final double threshold;

      public ConditionPredicate(Vec3 targetPosition2, double threshold2) {
         this.targetPosition = targetPosition2;
         this.threshold = threshold2;
      }

      public final Boolean computeEntity(Entity entity) {
         return entity.position().distanceTo(this.targetPosition) < this.threshold;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeEntity((Entity)obj);
      }
   }

   public final static class RiftReturnRouteFactory {
      public static final RiftZoneRoute resolveRiftReturnRoute(RiftWarpDestination riftWarpDestination, boolean flag) {
         return switch (riftWarpDestination) {
            case THE_BABA_YAGA -> (RiftZoneRoute)(flag ? new DreadfarmReturnRoute() : null);
            case THE_BANKSTER -> (RiftZoneRoute)(new VillagePlazaReturnRoute());
            case THE_PRINCE -> (RiftZoneRoute)(new StillgoreChateauReturnRoute());
            default -> null;
         };
      }

      
   }
}
