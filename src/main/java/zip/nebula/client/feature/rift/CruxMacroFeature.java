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
public final class CruxMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final CruxMacroFeature INSTANCE = new CruxMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final Role role = Role.Alpha;
   public static final KeybindSetting toggleCruxMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Crux Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> CruxMacroFeature.handleCruxMacro(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final DropdownSetting targetModeDelegate;
   public static final OrderableMultiSelectSetting mobSelectionDelegate;
   public static final ToggleSetting autoUpgradeDelegate;
   public static final SliderSetting rotationSpeedDelegate;
   public static final ToggleSetting showHudDelegate;
   public static final List ITEMS;
   public static final MacroStatsTracker.NamedEntry kills;
   public static final MacroStatsTracker.NamedEntry cruxes;
   public static final MacroStatsTracker.NamedEntry upgrades;
   public static final List ACTIVE_ITEMS;
   public static final long LAST_TIMESTAMP;
   public static final long ACTIVE_LAST_TIMESTAMP;
   public static final long CURRENT_LAST_TIMESTAMP;
   public static final List CURRENT_ITEMS;
   public static final Set TRACKED_SET;
   public static final long PRIMARY_LAST_TIMESTAMP;
   public static final long SECONDARY_LAST_TIMESTAMP;
   public static final long CACHED_LAST_TIMESTAMP;
   public static final long NEXT_LAST_TIMESTAMP;
   public static final long PENDING_LAST_TIMESTAMP;
   public static final AreaRequirement theRift;
   public static CruxMacroFeature.MacroState macroState;
   public static RiftCruxMobType cruxMob;
   public static CruxTalismanState cruxTalismanState;
   public static int counter;
   public static Integer count;
   public static CruxBehaviorContext component;
   public static LivingEntity livingEntity;
   public static TimeMark lastMarkedAt;
   public static int activeCounter;
   public static CruxBehaviorContext activeComponent;
   public static CruxBehaviorContext currentComponent;
   public static int currentCounter;
   public static boolean active;
   public static int primaryCounter;
   public static TimeMark activeLastMarkedAt;
   public static BlockPos targetPos;
   public static Pair pairValue;
   public static final Set ACTIVE_TRACKED_SET;
   public static CruxAccessoryTier cruxTalismanTier;
   public static boolean currentActive;
   public static int secondaryCounter;
   public static boolean primaryActive;
   public static int cachedCounter;
   public static final CooldownTimer cooldownTimer;
   public static int nextCounter;
   public static int pendingCounter;
   public static TimeMark currentLastMarkedAt;
   public static RiftCruxMobType activeCruxMob;
   public static int targetCounter;
   public static final CooldownTimer activeCooldownTimer;
   public static final HashMap cacheMap;
   public static BlockPos activeTargetPos;
   public static final HashMap activeCacheMap;
   public static final Cache lookupCache;
   public static final Cache activeLookupCache;
   public static final Cache currentLookupCache;
   public static final Cache primaryLookupCache;
   public static final Set CURRENT_TRACKED_SET;
   public static final CruxStrafeController cruxStrafeController;
   public static boolean secondaryActive;
   public static final MeleeCombatStrategy combatHelper;
   public static final Runnable callback;
   public static final Runnable activeCallback;
   public static final Runnable currentCallback;
   public static final Runnable primaryCallback;
   public static final List PRIMARY_ITEMS;

   void updateCruxMacro() {
      if (primaryActive) {
         this.handleTextSafe("Rift Time is still 30s or less after coming back to the Rift.");
      } else {
         this.updateCruxMacroDirect();
      }
   }

   void handleText(String str) {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() == this) {
         boolean flag = str.startsWith("You do not have enough time");
         CruxBehaviorContext cruxBehaviorContext = component;
         BlockPos pos = activeTargetPos;
         if (this.isTravelling()) {
            if (cruxMob == null) {
               return;
            }

            RiftCruxMobType riftCruxMobType = cruxMob;
            if (flag) {
               NebulaChatLogger.processTextPrimary(
                  this.getMacroName(),
                  "Too little Rift Time to get into " + riftCruxMobType.getRiftZone().getLabel() + ", back for " + riftCruxMobType.getLabel() + " with a full timer."
               );
               CURRENT_TRACKED_SET.add(riftCruxMobType);
            } else {
               NebulaChatLogger.processTextPrimary(
                  this.getMacroName(), "Can't get into " + riftCruxMobType.getRiftZone().getLabel() + ", skipping " + riftCruxMobType.getLabel() + "."
               );
               ACTIVE_TRACKED_SET.add(riftCruxMobType);
            }

            this.cancelTravel();
            this.unpause(MacroInterruptType.TRAVEL);
         } else if (cruxBehaviorContext != null) {
            NebulaChatLogger.logText(
               this.getMacroName(),
               "The " + cruxBehaviorContext.getCruxType().getLabel() + " at " + cruxBehaviorContext.getTargetEntity().blockPosition() + " is behind a locked way, leaving it"
            );
            activeLookupCache.put(cruxBehaviorContext.getTargetEntity(), Unit.INSTANCE);
         } else {
            if (pos == null || !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
               return;
            }

            NebulaChatLogger.logText(this.getMacroName(), "The way to " + pos + " is locked, looking elsewhere");
            cacheMap.put(
               pos,
               KotlinStdlib.valueTimeMarkBox(KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(
                     KotlinStdlib.monotonicMarkNow(), CACHED_LAST_TIMESTAMP
                  ))
            );
         }

         this.clearRuntimeState();
      }
   }

   void updateCruxMacroNow() {
        CruxMacroTasks.updateCruxMacroNow(this);
    }

   public static final void updateCruxMacroSafe() {
      INSTANCE.handleTextDirect("No path to the vampire that attacked, leaving it");
   }

   boolean isCruxMacro() {
      if (livingEntity == null) {
         return false;
      } else {
         LivingEntity livingEntity2 = livingEntity;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return false;
         } else {
            LocalPlayer player2 = player;
            boolean flag;
            if (lastMarkedAt != null) {
               TimeMark timeMark = lastMarkedAt;
               flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), PRIMARY_LAST_TIMESTAMP) > 0;
            } else {
               flag = false;
            }

            boolean matched = flag;
            if (!livingEntity2.isAlive() || !MobHeadTextureUtil.matchesEntityAlt(livingEntity2) || (double)livingEntity2.distanceTo(player2) > 8.0 || matched) {
               this.handleTextDirect(
                  livingEntity2.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity2) ? "Leaving the vampire that attacked, it got away" : "Killed the vampire that attacked"
               );
               return false;
            } else if (activeCounter <= 0) {
               this.handleTextDirect("Hit the vampire back, carrying on");
               return false;
            } else {
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, counter, "crux-macro", null, 4, null);
               if (player2.getInventory().getSelectedSlot() != counter) {
                  return true;
               } else {
                  CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(livingEntity2);
                  MeleeCombatStrategy meleeCombatStrategy = combatHelper;
                  List list = this.collectItemsSafe();
                  RotationSettings rotationSettings = new RotationSettings(this.getRotationSpeed().doubleValue(), true);
                  PathfindingEngine.Settings settings = new PathfindingEngine.Settings(new WalkSettings(null, false, null, false, true, false, null, null, false, 0.0, null, 2031, null));
                  Runnable task = CruxMacroFeature::updateCruxMacroPass;
                  Runnable task2 = CruxMacroFeature::updateCruxMacroFast;
                  Runnable task3 = CruxMacroFeature::updateCruxMacroSafe;
                  FireVeilController.INSTANCE.updateFB(
                     combatTarget,
                     new FireVeilController.CombatSettings(meleeCombatStrategy, rotationSettings, settings, list, task, task2, task3)
                  );
                  return true;
               }
            }
         }
      }
   }

   public final RiftCruxMobType getCruxMob() {
      if (component != null) {
         RiftCruxMobType cruxType = component.getCruxType();
         if (cruxType != null) {
            return cruxType;
         }
      }

      return cruxMob;
   }

   void sendCommandCruxMacro() {
      int idx = cachedCounter++;
      cooldownTimer.reset();
      NebulaChatLogger.valueWithDefaults("/warp wizard", false, 2, null);
   }

   void updateCruxMacroDirect() {
      primaryActive = true;
      this.handleTextNow("Rift Time is low, leaving the Rift to refill it.");
   }

   public final CruxTalismanState getCruxTalismanState() {
      return cruxTalismanState;
   }

   public final CruxPlanInput getCruxPlanInput() {
      CruxPlanInput cruxPlanInput = null;
      boolean isCruxMacroDirect = this.isCruxMacroDirect();
      Set trackedSet = this.getTrackedSet();
      Set set = CollectionsKt.toSet(ACTIVE_TRACKED_SET);
      CruxTalismanState cruxTalismanState2 = cruxTalismanState;
      if (cruxTalismanState == null) {
         cruxTalismanState2 = CruxTalismanParser.INSTANCE.getCruxTalismanState();
      }

      cruxPlanInput = new CruxPlanInput(
         isCruxMacroDirect,
         trackedSet,
         set,
         cruxTalismanState2,
         this.getCruxMacro(),
         !primaryActive,
         cruxMob,
         pairValue,
         this.getAutoUpgrade() && !currentActive,
         ((kotlin.jvm.functions.Function1) riftCruxMobType -> CruxMacroFeature.canRiftCruxMobTypeNow((RiftCruxMobType) riftCruxMobType)),
         ((kotlin.jvm.functions.Function1) (_a0) -> ((CruxTalismanParser)(CruxTalismanParser.INSTANCE)).resolveRiftCruxMobType(((zip.nebula.client.feature.rift.crux.RiftCruxMobType) _a0))),
         CollectionsKt.toSet(CURRENT_TRACKED_SET)
      );
      return cruxPlanInput;
   }

   public final void setCruxMacro(int idx) {
      HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "crux-macro", null, 4, null);
   }

   public static final boolean shouldCruxMacro() {
      return INSTANCE.getShowHud();
   }

   public static final List getACTIVE_ITEMS() {
      return ACTIVE_ITEMS;
   }

   @Override
   public List getEventSubscribers() {
      return PRIMARY_ITEMS;
   }

   @Override
   public void onFullPause() {
      this.clearRuntimeState();
   }

   public static final void updateCruxMacroFast() {
      INSTANCE.handleTextDirect("Can't get to the vampire that attacked, leaving it");
   }

   @Override
   public boolean onFailsafeResume() {
      this.clearRuntimeState();
      cachedCounter = 0;
      return true;
   }

   @Override
   public void resetTransientState() {
      this.clearRuntimeState();
      cruxMob = null;
      cruxTalismanState = null;
      pairValue = null;
      ACTIVE_TRACKED_SET.clear();
      CURRENT_TRACKED_SET.clear();
      activeLookupCache.invalidateAll();
      cruxTalismanTier = null;
      currentActive = false;
      secondaryCounter = 0;
      primaryActive = false;
      cachedCounter = 0;
      nextCounter = 0;
      pendingCounter = 0;
      cacheMap.clear();
      lookupCache.invalidateAll();
      currentLookupCache.invalidateAll();
      primaryLookupCache.invalidateAll();
      activeLastMarkedAt = null;
      targetPos = null;
      this.handleMacroState(CruxMacroFeature.MacroState.SELECT);
   }

   @Override
   public MacroTravelTask createReturnRoute() {
      MacroTravelTask macroTravelTask;
      if (cruxMob != null) {
         RiftCruxMobType riftCruxMobType = cruxMob;
         macroTravelTask = new CruxAreaTravelHandler(riftCruxMobType);
      } else {
         macroTravelTask = new RiftReturnAction(RiftWarpDestination.THE_INTRUDER, "The Rift", ((kotlin.jvm.functions.Function0) () -> CruxMacroFeature.canCruxMacroFeature((CruxMacroFeature)(this))));
      }

      return macroTravelTask;
   }

   public final String getText() {
        return CruxMacroTasks.getText(this);
    }

   int[] getMobSelection() {
      return (int[])mobSelectionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   boolean shouldCruxMacroNow() {
      return cachedCounter > 0 && this.isCruxMacroSafe();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      AreaRequirement areaRequirement;
      if (cruxMob != null) {
         RiftCruxMobType riftCruxMobType = cruxMob;
         areaRequirement = new AreaRequirement(riftCruxMobType.getRiftZone().getLabel(), ((kotlin.jvm.functions.Function0) () -> CruxMacroFeature.canRiftCruxMobType(riftCruxMobType)));
      } else {
         areaRequirement = theRift;
      }

      return areaRequirement;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd45c0} ({@code Java_zip_nebula_client_lllIIlIlllIIllIIlllIIIlIlIIIllllIIlllllIIllIIIIllllIIIllIllIlIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIIlIlllIIllIIlllIIIlIlIIIllllIIlllllIIllIIIIllllIIIllIllIlIIl}
    * @jniSymbol {@code llllllllIllIIIIIIIlIIllIIIIIIllIlllIlllIlIllllIllIllIIlIIIIllIlI}
    */
   @Override
   public native boolean isBusy();

   void updateCruxMacroCached() {
      if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
         if (cachedCounter >= 4) {
            this.handleTextSafe("Couldn't leave the Rift with /warp wizard.");
         } else {
            this.sendCommandCruxMacro();
         }
      }
   }

   public static final Unit collectBlockPos(BlockPos pos, String str) {
      cacheMap.put(
         pos,
         KotlinStdlib.valueTimeMarkBox(KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(
               KotlinStdlib.monotonicMarkNow(), CURRENT_LAST_TIMESTAMP
            ))
      );
      return Unit.INSTANCE;
   }

   void updateCruxMacroActive() {
        CruxMacroTasks.updateCruxMacroActive(this);
    }

   boolean hasComponent(CruxMobCandidate cruxMobCandidate) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Vec3 eyePosition = player.getEyePosition();
         if (eyePosition != null) {
            Vec3 vec = eyePosition;
            AABB boundingBox = cruxMobCandidate.getEntity().getBoundingBox();
            Vec3[] vecs = new Vec3[]{
               boundingBox.getCenter(), new Vec3(boundingBox.getCenter().x, boundingBox.maxY - 0.1, boundingBox.getCenter().z), cruxMobCandidate.getNametagStand().getBoundingBox().getCenter()
            };
            List list = CollectionsKt.listOf(vecs);
            Iterable iterable = list;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  Vec3 vec2 = (Vec3)obj;
                  if (RaycastUtil.INSTANCE
                     .isMiss(
                        RaycastUtil.raycastBlockDefault(
                           RaycastUtil.INSTANCE, vec, vec2, true, false, false, false, CruxTeleportValidator.INSTANCE.getComposeContent(), 56, null
                        )
                     )) {
                     flag = true;
                     break;
                  }
               }
            }

            return flag;
         }
      }

      return false;
   }

   void updateCruxMacroNext() {
        CruxMacroTasks.updateCruxMacroNext(this);
    }

   List collectItems() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return CollectionsKt.emptyList();
      } else {
         LocalPlayer player2 = player;
         Vec3 vec = player2.position();
         double value = 48.0;
         AABB bounds = new AABB(
            vec.x - value - (double)1,
            vec.y - value - (double)1,
            vec.z - value - (double)1,
            vec.x + value + (double)1,
            vec.y + value + (double)1,
            vec.z + value + (double)1
         );
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         return SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(sequence, CruxMacroFeature.EnderManFilter.INSTANCE), new CruxMacroFeature.CollectionFilter(vec, value)));
      }
   }

   public final void setCruxMacroNow(int idx) {
      kills.applyDistance((double)idx);
   }

   public static final void updateCruxMacroFallback() {
      if (component != null) {
         CruxBehaviorContext cruxBehaviorContext = component;
         INSTANCE.handleComponentAlt(cruxBehaviorContext);
      }
   }

   public static final boolean canRiftCruxMobType(RiftCruxMobType riftCruxMobType) {
      return riftCruxMobType.isReadyPrimary();
   }

   public final int getCruxMacro() {
      int idx;
      if (this.isCruxMacroSafe()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         idx = player != null ? player.experienceLevel : 0;
      } else {
         idx = 0;
      }

      return idx;
   }


   public static final Unit handleCruxAccessoryTier(CruxAccessoryTier cruxAccessoryTier) {
      INSTANCE.handleCraftedThe(cruxAccessoryTier);
      return Unit.INSTANCE;
   }

   public static final boolean dispatchHandlerCallback(Function1 callback2, Object obj) {
      return (Boolean)callback2.invoke(obj);
   }

   void updateCruxMacroInternal() {
      this.updateCruxMacroLocal();
      CruxMilestoneGoal cruxMilestoneGoal = CruxTalismanPlanner.INSTANCE.resolveCruxMilestoneGoal(this.getCruxPlanInput());
      NebulaChatLogger.logText(this.getMacroName(), "Plan: " + cruxMilestoneGoal);
      if (cruxMilestoneGoal instanceof CruxMilestoneGoal.Hunt) {
         this.handleHunt((CruxMilestoneGoal.Hunt)cruxMilestoneGoal);
      } else if (cruxMilestoneGoal instanceof CruxMilestoneGoal.Upgrade) {
         this.handleCruxAccessoryTierNow(((CruxMilestoneGoal.Upgrade)cruxMilestoneGoal).getTo());
      } else if (Objects.equals(cruxMilestoneGoal, CruxMilestoneGoal.Refill.INSTANCE)) {
         this.updateCruxMacroDirect();
      } else {
         if (!(cruxMilestoneGoal instanceof CruxMilestoneGoal.Stop)) {
            throw new NoWhenBranchMatchedException();
         }

         this.handleTextSafe(((CruxMilestoneGoal.Stop)cruxMilestoneGoal).getReason());
      }
   }

   boolean hasRiftCruxMobType(RiftCruxMobType riftCruxMobType) {
      if (!riftCruxMobType.isReadyPrimary()) {
         boolean flag;
         if (activeLastMarkedAt != null) {
            TimeMark timeMark = activeLastMarkedAt;
            flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), NEXT_LAST_TIMESTAMP) < 0;
         } else {
            flag = false;
         }

         if (!flag) {
            return true;
         }
      }

      return false;
   }

   void handleCraftedThe(CruxAccessoryTier cruxAccessoryTier) {
      upgrades.applyDistance(1.0);
      NebulaChatLogger.processTextAlternate(this.getMacroName(), "Crafted the " + cruxAccessoryTier.getLabel());
      pairValue = null;
      cruxTalismanTier = null;
      pendingCounter = this.resolveCruxMacro();
      this.updateCruxMacroLocal();
      this.handleMacroState(CruxMacroFeature.MacroState.SELECT);
   }

   boolean canComponent(CruxBehaviorContext cruxBehaviorContext) {
        return CruxMacroTasks.canComponent(this, cruxBehaviorContext);
    }


   void handleComponent(CruxMobCandidate cruxMobCandidate) {
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      FireVeilController.INSTANCE.stopIfRunning();
      CruxMobBehavior cruxMobBehavior = CruxMobBehavior.REGISTRY.forCruxType(cruxMobCandidate.getCruxType());
      Iterable all_behaviors = CruxMobBehavior.REGISTRY.getALL_BEHAVIORS();

      for (Object item : all_behaviors) {
         CruxMobBehavior cruxMobBehavior2 = (CruxMobBehavior)item;
         if (cruxMobBehavior2 != cruxMobBehavior) {
            cruxMobBehavior2.resetBehavior();
         }
      }

      component = new CruxBehaviorContext(cruxMobCandidate);
      currentCounter = 0;
      active = false;
      primaryCounter = 5;
      NebulaChatLogger.logText(this.getMacroName(), "Fighting " + cruxMobCandidate.getCruxType().getLabel() + " at " + cruxMobCandidate.getEntity().blockPosition());
      this.handleMacroState(CruxMacroFeature.MacroState.FIGHT);
   }

   void resetCruxMacro() {
      CURRENT_TRACKED_SET.clear();
      int cruxMacro = this.getCruxMacro();

      for (RiftCruxMobType riftCruxMobType : ((Iterable<RiftCruxMobType>)(this.getTrackedSet()))) {
         if (!ACTIVE_TRACKED_SET.contains(riftCruxMobType) && riftCruxMobType.getCountPrimary() != 0 && cruxMacro < riftCruxMobType.getCountPrimary() + 30) {
            String macroName2 = this.getMacroName();
            String label = riftCruxMobType.getRiftZone().getLabel();
            String label2 = riftCruxMobType.getLabel();
            String str = label;
            NebulaChatLogger.processTextPrimary(macroName2, "A full timer of " + cruxMacro + "s isn't enough to get into " + str + ", skipping " + label2 + ".");
            ACTIVE_TRACKED_SET.add(riftCruxMobType);
         }
      }

      primaryActive = cruxMacro <= 30;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd45c0} ({@code Java_zip_nebula_client_lllIIlIlllIIllIIlllIIIlIlIIIllllIIlllllIIllIIIIllllIIIllIllIlIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIIlIlllIIllIIlllIIIlIlIIIllllIIlllllIIllIIIIllllIIIllIllIlIIl}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   @Override
   public void clearRuntimeState() {
      component = null;
      livingEntity = null;
      lastMarkedAt = null;
      activeComponent = null;
      currentComponent = null;
      currentCounter = 0;
      active = false;
      cruxStrafeController.updateCruxStrafe();
      secondaryActive = false;
      currentLastMarkedAt = null;
      activeCruxMob = null;
      Iterable all_behaviors = CruxMobBehavior.REGISTRY.getALL_BEHAVIORS();

      for (Object item : all_behaviors) {
         CruxMobBehavior cruxMobBehavior = (CruxMobBehavior)item;
         cruxMobBehavior.resetBehavior();
      }

      FireVeilController.INSTANCE.stopIfRunning();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      InputController.INSTANCE.releaseAllInputs();
      HotbarSlotStack.INSTANCE.applyText("crux-macro");
      if (macroState != CruxMacroFeature.MacroState.CRAFT) {
         this.handleMacroState(CruxMacroFeature.MacroState.SELECT);
      }
   }

   public static final boolean shouldCruxMacroSafe() {
      return INSTANCE.getTargetMode() != 0;
   }

   public final MacroStatsTracker.NamedEntry getCruxes() {
      return cruxes;
   }

   List collectItemsNow() {
        return CruxMacroTasks.collectItemsNow(this);
    }

   public static final Unit handleCruxMacro(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   void handleRiftCruxMobType(RiftCruxMobType riftCruxMobType) {
      if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         Vec3 vec = this.resolvePosition(riftCruxMobType.getBlockPos());
         if (vec != null) {
            Vec3 vec2 = vec;
            activeTargetPos = BlockPos.containing(vec2);
            PathfindingEngine.handlePathfindingEngineAlt(
               PathfindingEngine.INSTANCE,
               SpatialTargetFactory.fromVec3(vec2),
               null,
               new PathfindingEngine.Settings(new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2047, null), this.collectItemsSafe(), false),
               null,
               10,
               null
            );
         }
      }
   }

   @Override
   public boolean shouldReturnBack() {
      Iterable all_behaviors = CruxMobBehavior.REGISTRY.getALL_BEHAVIORS();
      boolean flag;
      if (all_behaviors instanceof Collection && ((Collection)all_behaviors).isEmpty()) {
         flag = true;
      } else {
         for (Object item : all_behaviors) {
            CruxMobBehavior cruxMobBehavior = (CruxMobBehavior)item;
            if (cruxMobBehavior.getStatusLabel() != null) {
               return false;
            }
         }

         flag = true;
      }

      return flag;
   }

   void handleTextNow(String str) {
      NebulaChatLogger.processText(this.getMacroName(), str);
      this.clearRuntimeState();
      this.sendCommandCruxMacro();
   }

   public final Integer getCount() {
      return count;
   }

   void handleRiftCruxMobType(RiftCruxMobType riftCruxMobType, LivingEntity livingEntity2) {
        CruxMacroTasks.handleRiftCruxMobType(this, riftCruxMobType, livingEntity2);
    }

   @Override
   public void onReturned() {
      if (primaryActive) {
         this.resetCruxMacro();
      }

      this.handleMacroState(CruxMacroFeature.MacroState.SELECT);
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleCruxMacroSetting;
   }

   void updateCruxMacroLocal() {
      CruxTalismanState cruxTalismanState2 = CruxTalismanParser.INSTANCE.getCruxTalismanState();
      if (cruxTalismanState2 != null) {
         CruxTalismanState cruxTalismanState3 = cruxTalismanState2;
         cruxTalismanState = cruxTalismanState3;
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd45c0} ({@code Java_zip_nebula_client_lllIIlIlllIIllIIlllIIIlIlIIIllllIIlllllIIllIIIIllllIIIllIllIlIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIIlIlllIIllIIlllIIIlIlIIIllllIIlllllIIllIIIIllllIIIllIllIlIIl}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   void handleMacroState(CruxMacroFeature.MacroState macroState2) {
      if (macroState != macroState2) {
         NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
      }

      macroState = macroState2;
   }

   boolean isCruxMacroNow() {
        return CruxMacroTasks.isCruxMacroNow(this);
    }

   boolean isCruxMacroSafe() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT;
   }

   public static final void updateCruxMacroHelper() {
      if (component != null) {
         component.recordHit();
      }

      currentCounter = 0;
   }

   public static final boolean canRiftCruxMobTypeNow(RiftCruxMobType riftCruxMobType) {
      return riftCruxMobType.isReadyPrimary();
   }


   Vec3 resolvePosition(BlockPos pos) {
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
            byte sizeDp = 24;

            for (int i = 0; i < sizeDp; i++) {
               double value = Random.Default.nextDouble(0.0, Math.PI * 2);
               double value2 = Random.Default.nextDouble(6.0, 16.0);
               int idx = (int)Math.floor((double)pos.getX() + 0.5 + Math.cos(value) * value2);
               int index = (int)Math.floor((double)pos.getZ() + 0.5 + Math.sin(value) * value2);
               int index2 = pos.getY() + 6;
               int index3 = pos.getY() - 6;
               for (; index2 >= index3; index2--) {
                     BlockPos pos2 = new BlockPos(idx, index2 - 1, index);
                     VoxelShape collisionShape = level2.getBlockState(pos2).getCollisionShape(level2, pos2);
                     if (!collisionShape.isEmpty()) {
                        Vec3 vec = new Vec3((double)idx + 0.5, (double)pos2.getY() + collisionShape.max(Axis.Y), (double)index + 0.5);
                        if (PathGeometryHelper.INSTANCE.hasStandingClearance(vec)) {
                           if (vec.distanceTo(player2.position()) >= 6.0) {
                              return vec;
                           }
                           break;
                        }
                     }

                                    }
            }

            return null;
         }
      }
   }

   boolean isComponent(CruxMobCandidate cruxMobCandidate) {
      return cruxMobCandidate.getCruxType() == RiftCruxMobType.PUFF
         ? this.hasComponent(cruxMobCandidate)
         : (Boolean)primaryLookupCache.get(cruxMobCandidate.getEntity(), ((java.util.function.Function) arg -> CruxMacroFeature.dispatchHandlerCallbackNow(((kotlin.jvm.functions.Function1) livingEntity -> CruxMacroFeature.hasLivingEntity((LivingEntity) livingEntity)), arg)));
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd45c0} ({@code Java_zip_nebula_client_lllIIlIlllIIllIIlllIIIlIlIIIllllIIlllllIIllIIIIllllIIIllIllIlIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIIlIlllIIllIIlllIIIlIlIIIllllIIlllllIIllIIIIllllIIIllIllIlIIl}
    * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
   @Override
   public native void onSchedulerBreakStart();

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }


   void handleHunt(CruxMilestoneGoal.Hunt hunt) {
      RiftCruxMobType mob = hunt.getMob();
      Integer goal = hunt.getGoal();
      Pair pair;
      if (goal != null) {
         int idx = goal.intValue();
         pair = TuplesKt.to(mob, idx);
      } else {
         pair = null;
      }

      pairValue = pair;
      if (mob != cruxMob) {
         NebulaChatLogger.processText(this.getMacroName(), "Hunting cruxes in " + mob.getRiftZone().getLabel() + " (" + hunt.getReason() + ")");
         cruxMob = mob;
         activeLastMarkedAt = null;
         targetPos = null;
      }

      this.handleMacroState(CruxMacroFeature.MacroState.HUNT);
      if (this.hasRiftCruxMobType(mob)) {
         this.handleRiftCruxMobTypeSafe(mob);
      }
   }



   @Subscribe
   void onPost(PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      if (packet instanceof ClientboundHurtAnimationPacket) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if ((player != null) && (((ClientboundHurtAnimationPacket)packet).id() == player.getId())) {
            this.updateCruxMacroNow();
         }
      }

      Iterable all_behaviors = CruxMobBehavior.REGISTRY.getALL_BEHAVIORS();

      for (Object item : all_behaviors) {
         CruxMobBehavior cruxMobBehavior = (CruxMobBehavior)item;
         cruxMobBehavior.onPacketReceived(packet);
      }
   }


   void handleLeavingThe(CruxBehaviorContext cruxBehaviorContext) {
      NebulaChatLogger.logText(
         this.getMacroName(), "Leaving the " + cruxBehaviorContext.getCruxType().getLabel() + " at " + cruxBehaviorContext.getTargetEntity().blockPosition() + " alone for now"
      );
      component = null;
      FireVeilController.INSTANCE.stopIfRunning();
      this.handleMacroState(CruxMacroFeature.MacroState.HUNT);
   }

   @Override
   public Role getRequiredRole() {
      return role;
   }





   void handleTextSafe(String str) {
      NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
      DesktopNotificationService.INSTANCE.processText(this.getMacroName(), str);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
   }


   public static final Unit handleRiftCruxMobTypeAlt(RiftCruxMobType riftCruxMobType, String str) {
      INSTANCE.unpause(MacroInterruptType.TRAVEL);
      String macroName2 = INSTANCE.getMacroName();
      String label = riftCruxMobType.getRiftZone().getLabel();
      String label2 = riftCruxMobType.getLabel();
      String text = label;
      NebulaChatLogger.processTextPrimary(macroName2, "Couldn't get to " + text + ", skipping " + label2 + ": " + str);
      ACTIVE_TRACKED_SET.add(riftCruxMobType);
      INSTANCE.handleMacroState(CruxMacroFeature.MacroState.SELECT);
      return Unit.INSTANCE;
   }

   public static final boolean canCruxMacroFeature(CruxMacroFeature cruxMacroFeature) {
      return cruxMacroFeature.isCruxMacroSafe();
   }

   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public static AimSettings resolveRotationOptions(CruxMacroFeature cruxMacroFeature, double doubleVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = 1.0;
      }

      return cruxMacroFeature.resolveRotationOptions(doubleVal);
   }

   public final MacroStatsTracker.NamedEntry getKills() {
      return kills;
   }

   public static final Boolean hasLivingEntity(LivingEntity livingEntity2) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Inventory inventory = player.getInventory();
         if (inventory != null) {
            ItemStack itemStack = inventory.getItem(counter);
            if (itemStack != null) {
               double value = SkyBlockItemUtils.resolveEntries(itemStack);
               MeleeCombatStrategy meleeCombatStrategy = combatHelper;
               return meleeCombatStrategy.resolvePosition(livingEntity2, meleeCombatStrategy.getNestedState().getOptimalRange(), value, CombatTargetExtensions.asCombatTarget(livingEntity2)) != null;
            }
         }
      }

      return false;
   }

   public static final Unit updateCruxMacroStep() {
      INSTANCE.handleMacroState(CruxMacroFeature.MacroState.HUNT);
      return Unit.INSTANCE;
   }

   public final Set getTrackedSet() {
      Iterable iterable = ArraysKt.asList(this.getMobSelection());
      Collection list = new ArrayList();

      for (Object item : iterable) {
         int idx = ((Number)item).intValue();
         RiftCruxMobType orNull = (RiftCruxMobType)CollectionsKt.getOrNull(RiftCruxMobType.getEntries(), idx);
         if (orNull != null) {
            RiftCruxMobType riftCruxMobType = orNull;
            list.add(riftCruxMobType);
         }
      }

      return CollectionsKt.toSet((List)list);
   }

   boolean canComponentAlt(CruxMobCandidate cruxMobCandidate) {
        return CruxMacroTasks.canComponentAlt(this, cruxMobCandidate);
    }

   public CruxMacroFeature() {
      super("Crux Macro", RiftModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CruxMacroFeature.class, "targetMode", "getTargetMode()I", 0),
         new PropertyReference1Impl(CruxMacroFeature.class, "mobSelection", "getMobSelection()[I", 0),
         new PropertyReference1Impl(CruxMacroFeature.class, "autoUpgrade", "getAutoUpgrade()Z", 0),
         new PropertyReference1Impl(CruxMacroFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CruxMacroFeature.class, "showHud", "getShowHud()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Talisman Progress", "Checked Mobs"};
      targetModeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase,
         0,
         "Target Mode",
         "Where to hunt. Talisman Progress reads the Crux Talisman in your Rift inventory and goes where the mob closest to its next kill milestone lives, then where the next tier's crux drops. Checked Mobs stays where a checked mob lives. Either way it kills every checked crux around, picking each one by distance, height and other players nearby.",
         strs,
         null,
         null,
         48,
         null
      );
      featureBase = INSTANCE;
      Iterable entries = RiftCruxMobType.getEntries();
      FeatureBase featureBase2 = featureBase;
      Collection list = new ArrayList();

      for (Object item : entries) {
         RiftCruxMobType riftCruxMobType = (RiftCruxMobType)item;
         if (riftCruxMobType != RiftCruxMobType.FROZILLE) {
            list.add(item);
         }
      }

      Iterable iterable = (List)list;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         RiftCruxMobType riftCruxMobType2 = (RiftCruxMobType)item2;
         list.add(riftCruxMobType2.ordinal());
      }

      mobSelectionDelegate = FeatureBase.multiSelectorSettingWithDefaults(
         featureBase2,
         CollectionsKt.toIntArray((List)list),
         "Crux Mobs",
         "Mobs the macro may hunt, in both modes. Shadow needs the Supreme Timecharm, Scribe the mrahcemiT esrevrorriM and the Chicken N Egg Timecharm, Puff the Vampiric Timecharm and a Berberis Blowgun in the hotbar. Living Stillness drains Rift Time without full Living Metal armor, so Frozille is off by default.",
         RiftCruxMobType.Companion.getLabelArray(),
         CollectionsKt.listOf(new IconSource("hypixel_heads")),
         null,
         null,
         96,
         null
      );
      autoUpgradeDelegate = FeatureBase.booleanSettingWithDefaults(
         INSTANCE,
         true,
         "Auto Upgrade Talisman",
         "Once every mob of the talisman's tier is maxed, hunts the cruxes the next tier needs and crafts it.",
         ((kotlin.jvm.functions.Function0) CruxMacroFeature::shouldCruxMacroSafe),
         null,
         16,
         null
      );
      rotationSpeedDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null, null, null, 452, null);
      showHudDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
      ITEMS = CollectionsKt.listOf(
         HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE, "Crux Stats", null, ((kotlin.jvm.functions.Function0) CruxMacroFeature::shouldCruxMacro), null, CruxMacroFeature.CruxHudSingletons.INSTANCE.getComposableContent(), 10, null
         )
      );
      kills = INSTANCE.getSessionStats().getText("Kills");
      cruxes = INSTANCE.getSessionStats().getText("Cruxes");
      upgrades = INSTANCE.getSessionStats().getText("Upgrades");
      String[] strs2 = new String[]{"You need to secure ", "You do not have enough time", "Help out Inverted Sirius before crossing"};
      ACTIVE_ITEMS = CollectionsKt.listOf(strs2);
      LAST_TIMESTAMP = DurationKt.toDuration(3, DurationUnit.SECONDS);
      ACTIVE_LAST_TIMESTAMP = DurationKt.toDuration(1500, DurationUnit.MILLISECONDS);
      CURRENT_LAST_TIMESTAMP = DurationKt.toDuration(60, DurationUnit.SECONDS);
      SpatialRegion[] spatialRegions = new SpatialRegion[]{
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(3, 67, -147), new BlockPos(21, 74, -93)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-56, 76, -106), new BlockPos(-75, 71, -123)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-92, 64, -126), new BlockPos(-82, 76, -114)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-96, 70, -80), new BlockPos(-88, 74, -92)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-31, 69, -87), new BlockPos(-45, 80, -95)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-103, 72, -97), new BlockPos(-111, 80, -109)),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-58, 69, 135), 2.0),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-137, 65, -155), new BlockPos(-138, 67, -156))
      };
      CURRENT_ITEMS = CollectionsKt.listOf(spatialRegions);
      RiftZone[] riftZones = new RiftZone[]{RiftZone.VillagePlaza, RiftZone.WestVillage, RiftZone.LivingStillness};
      TRACKED_SET = SetsKt.setOf(riftZones);
      PRIMARY_LAST_TIMESTAMP = DurationKt.toDuration(30, DurationUnit.SECONDS);
      SECONDARY_LAST_TIMESTAMP = DurationKt.toDuration(60, DurationUnit.SECONDS);
      CACHED_LAST_TIMESTAMP = DurationKt.toDuration(5, DurationUnit.MINUTES);
      NEXT_LAST_TIMESTAMP = DurationKt.toDuration(2, DurationUnit.SECONDS);
      PENDING_LAST_TIMESTAMP = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
      theRift = new AreaRequirement("The Rift", ((kotlin.jvm.functions.Function0) () -> CruxMacroFeature.canCruxMacroFeature((CruxMacroFeature)(INSTANCE))));
      macroState = CruxMacroFeature.MacroState.SELECT;
      ACTIVE_TRACKED_SET = new LinkedHashSet();
      cooldownTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
      activeCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
      cacheMap = new HashMap();
      activeCacheMap = new HashMap();
      lookupCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
      activeLookupCache = Caffeine.newBuilder().expireAfterWrite(KotlinStdlib.durationInWholeSeconds(CACHED_LAST_TIMESTAMP), TimeUnit.SECONDS).build();
      currentLookupCache = Caffeine.newBuilder().expireAfterWrite(KotlinStdlib.durationInWholeSeconds(SECONDARY_LAST_TIMESTAMP), TimeUnit.SECONDS).build();
      primaryLookupCache = Caffeine.newBuilder()
         .expireAfterWrite(KotlinStdlib.durationInWholeMillis(PENDING_LAST_TIMESTAMP), TimeUnit.MILLISECONDS)
         .build();
      CURRENT_TRACKED_SET = new LinkedHashSet();
      cruxStrafeController = new CruxStrafeController();
      combatHelper = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(2.5));
      callback = ((Runnable) CruxMacroFeature::updateCruxMacroHelper);
      activeCallback = ((Runnable) CruxMacroFeature::updateCruxMacroFallback);
      currentCallback = ((Runnable) CruxMacroFeature::updateCruxMacroPrimary);
      primaryCallback = ((Runnable) CruxMacroFeature::updateCruxMacroSecondary);
      PRIMARY_ITEMS = CollectionsKt.plus(INSTANCE.getEventSubscribers(), CruxMacroFeature.LootDropHelper.INSTANCE);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfd45c0}
    * JNI Export: {@code Java_zip_nebula_client_lllIIlIlllIIllIIlllIIIlIlIIIllllIIlllllIIllIIIIllllIIIllIllIlIIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/lllIIlIlllIIllIIlllIIIlIlIIIllllIIlllllIIllIIIIllllIIIllIllIlIIl}
    */
   private static native void $obliqa();

   @Subscribe
   void onPre(HandleKeybindsEvent.Pre pre) {
      if (component != null) {
         CruxBehaviorContext cruxBehaviorContext = component;
         if (macroState == CruxMacroFeature.MacroState.FIGHT) {
            CruxMobBehavior.REGISTRY.forCruxType(cruxBehaviorContext.getCruxType()).onRenderOverlay(cruxBehaviorContext);
         }
      }
   }

   public static final void updateCruxMacroPass() {
      int idx = activeCounter;
      activeCounter = idx + -1;
   }

   @Subscribe(
      priority = 169
   )
   void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
      if (cachedCounter > 0) {
         warpOutFailsafeEvent.cancel();
      }
   }

   @Subscribe
   void onChanged(BlockUpdateEvent.Changed changed) {
      Iterable all_behaviors = CruxMobBehavior.REGISTRY.getALL_BEHAVIORS();

      for (Object item : all_behaviors) {
         CruxMobBehavior cruxMobBehavior = (CruxMobBehavior)item;
         cruxMobBehavior.onBlockChanged(changed);
      }
   }

   public final AimSettings resolveRotationOptions(double doubleVal) {
      return new AimSettings(this.getRotationSpeed().doubleValue() * doubleVal);
   }

   void handleComponentAlt(CruxBehaviorContext cruxBehaviorContext) {
      if (component == cruxBehaviorContext) {
         component = null;
         FireVeilController.INSTANCE.stopIfRunning();
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            TimeMark lastHitMark = cruxBehaviorContext.getLastHitMark();
            boolean flag;
            if (lastHitMark != null) {
               TimeMark timeMark = lastHitMark;
               flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), LAST_TIMESTAMP) < 0;
            } else {
               flag = false;
            }

            boolean matched = flag;
            if (matched && !(player2.position().distanceTo(cruxBehaviorContext.getLastKnownPos()) > 16.0)) {
               kills.applyDistance(1.0);
               primaryActive = false;
               CruxMobBehavior.REGISTRY.forCruxType(cruxBehaviorContext.getCruxType()).onUpdateContext(cruxBehaviorContext);
               nextCounter = 20;
               if (!this.canRiftCruxMobTypeSafe(cruxBehaviorContext.getCruxType())) {
                  this.handleMacroState(CruxMacroFeature.MacroState.SELECT);
               } else {
                  NebulaChatLogger.logText(
                     this.getMacroName(),
                     "Waiting for the " + cruxBehaviorContext.getCruxType().getLabel() + "'s drop, it might be the last crux the talisman upgrade needs"
                  );
                  activeCruxMob = cruxBehaviorContext.getCruxType();
                  targetCounter = CruxTalismanParser.INSTANCE.resolveRiftCruxMobType(cruxBehaviorContext.getCruxType());
                  currentLastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                  this.handleMacroState(CruxMacroFeature.MacroState.LOOT);
               }
            } else {
               NebulaChatLogger.logText(this.getMacroName(), "Lost " + cruxBehaviorContext.getCruxType().getLabel() + " at " + cruxBehaviorContext.getLastKnownPos());
               this.handleMacroState(CruxMacroFeature.MacroState.HUNT);
            }
         }
      }
   }

   void updateCruxMacroDetail() {
      int idx = this.resolveCruxMacro();
      if (idx > pendingCounter) {
         cruxes.applyDistance((double)(idx - pendingCounter));
      }

      pendingCounter = idx;
   }

   public final int getCounter() {
      return counter;
   }

   void updateCruxMacroCore() {
      if (activeCruxMob == null) {
         this.handleMacroState(CruxMacroFeature.MacroState.SELECT);
      } else {
         RiftCruxMobType riftCruxMobType = activeCruxMob;
         boolean flag = CruxTalismanParser.INSTANCE.resolveRiftCruxMobType(riftCruxMobType) > targetCounter;
         if (!flag) {
            boolean matched;
            if (currentLastMarkedAt != null) {
               TimeMark timeMark = currentLastMarkedAt;
               matched = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), ACTIVE_LAST_TIMESTAMP) <= 0;
            } else {
               matched = false;
            }

            if (matched) {
               return;
            }
         }

         activeCruxMob = null;
         this.handleMacroState(CruxMacroFeature.MacroState.SELECT);
      }
   }

   @Subscribe
   void onStart(ClientTickEvent.Start start) {
        CruxMacroTasks.onStart(this, start);
    }

   void updateCruxMacroMain() {
      if (cruxMob != null) {
         RiftCruxMobType riftCruxMobType = cruxMob;
         if (riftCruxMobType.isReadyPrimary()) {
            activeLastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
            targetPos = null;
         } else if (targetPos == null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            targetPos = player != null ? player.blockPosition() : null;
         }
      }
   }

   public static final boolean canEntry(Entry entry) {
      return ((TimeMark)entry.getValue()).hasPassedNow();
   }

   boolean canRiftCruxMobTypeSafe(RiftCruxMobType riftCruxMobType2) {
      if (!this.isCruxMacroDirect()) {
         return false;
      } else {
         CruxPlanInput cruxPlanInput = this.getCruxPlanInput();
         if (CruxTalismanPlanner.INSTANCE.resolveCruxMilestoneGoal(cruxPlanInput) instanceof CruxMilestoneGoal.Upgrade) {
            return false;
         } else {
            CruxPlanInput cruxPlanInput2 = CruxPlanInput.copyWithDefaults(
               cruxPlanInput, false, null, null, null, 0, false, null, null, false, null, ((kotlin.jvm.functions.Function1) riftCruxMobType -> CruxMacroFeature.dispatchRiftCruxMobType(riftCruxMobType2, cruxPlanInput, (RiftCruxMobType) riftCruxMobType)), null, 3071, null
            );
            return CruxTalismanPlanner.INSTANCE.resolveCruxMilestoneGoal(cruxPlanInput2) instanceof CruxMilestoneGoal.Upgrade;
         }
      }
   }

   public static final void updateCruxMacroPrimary() {
      activeComponent = component;
   }

   void handleSkipping(CruxBehaviorContext cruxBehaviorContext, String str) {
      if (component == cruxBehaviorContext) {
         NebulaChatLogger.logText(this.getMacroName(), "Skipping " + cruxBehaviorContext.getCruxType().getLabel() + ": " + str);
         lookupCache.put(cruxBehaviorContext.getTargetEntity(), Unit.INSTANCE);
         component = null;
         FireVeilController.INSTANCE.stopIfRunning();
         CruxMobBehavior.REGISTRY.forCruxType(cruxBehaviorContext.getCruxType()).resetBehavior();
         this.handleMacroState(CruxMacroFeature.MacroState.HUNT);
      }
   }

   int resolveCruxMacro() {
      Iterable entries = RiftCruxMobType.getEntries();
      int idx = 0;

      for (Object item : entries) {
         RiftCruxMobType riftCruxMobType = (RiftCruxMobType)item;
         int index = CruxTalismanParser.INSTANCE.resolveRiftCruxMobType(riftCruxMobType);
         idx += index;
      }

      return idx;
   }

   void handleRiftCruxMobTypeNow(RiftCruxMobType riftCruxMobType) {
        CruxMacroTasks.handleRiftCruxMobTypeNow(this, riftCruxMobType);
    }

   Number getRotationSpeed() {
      return (Number)rotationSpeedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   boolean getAutoUpgrade() {
      return (Boolean)autoUpgradeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final void updateCruxMacroSecondary() {
      currentComponent = component;
   }

   List collectItemsSafe() {
      Collection collection = CURRENT_ITEMS;
      Iterable iterable = this.collectItems();
      Collection collection2 = collection;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         EnderMan enderMan = (EnderMan)item;
         list.add(new SpatialRegion.Sphere(enderMan.position(), 8.0));
      }

      Collection collection3 = CollectionsKt.plus(collection2, (List)list);
      iterable = CruxMobBehavior.REGISTRY.getALL_BEHAVIORS();
      collection2 = collection3;
      list = new ArrayList();

      for (Object item2 : iterable) {
         CruxMobBehavior cruxMobBehavior = (CruxMobBehavior)item2;
         Iterable avoidanceZones = cruxMobBehavior.getAvoidanceZones();
         CollectionsKt.addAll(list, avoidanceZones);
      }

      return CollectionsKt.plus(collection2, (List)list);
   }

   void handleRiftCruxMobTypeSafe(RiftCruxMobType riftCruxMobType) {
      String macroName2 = this.getMacroName();
      String label = riftCruxMobType.getRiftZone().getLabel();
      String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
      Comparable comparable = targetPos != null ? targetPos : "-";
      String text = deferred_text;
      String text2 = label;
      NebulaChatLogger.logText(macroName2, "Out of " + text2 + " (scoreboard area \"" + text + "\", stepped out at " + comparable + "), going there");
      this.returnBackAndContinue(new CruxAreaTravelHandler(riftCruxMobType), ((kotlin.jvm.functions.Function0) CruxMacroFeature::updateCruxMacroStep), ((kotlin.jvm.functions.Function1) str -> CruxMacroFeature.handleRiftCruxMobTypeAlt(riftCruxMobType, (java.lang.String) str)));
   }

   int getTargetMode() {
      return ((Number)targetModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   public static final Boolean dispatchHandlerCallbackNow(Function1 callback2, Object obj) {
      return (Boolean)callback2.invoke(obj);
   }

   double resolveComponent(CruxMobCandidate cruxMobCandidate) {
      return CruxMobScanner.INSTANCE.scoreCandidate(cruxMobCandidate) + CruxMobBehavior.REGISTRY.forCruxType(cruxMobCandidate.getCruxType()).scoreTarget(cruxMobCandidate);
   }

   void handleCruxAccessoryTier(CruxAccessoryTier cruxAccessoryTier, String str) {
      int idx = secondaryCounter++;
      NebulaChatLogger.processTextPrimary(this.getMacroName(), "Couldn't craft the " + cruxAccessoryTier.getLabel() + ": " + str);
      if (secondaryCounter >= 2) {
         NebulaChatLogger.processTextPrimary(this.getMacroName(), "Auto upgrade is off until the macro restarts.");
         currentActive = true;
      }

      cruxTalismanTier = null;
      this.handleMacroState(CruxMacroFeature.MacroState.SELECT);
   }

   public static final void handleCruxMacroFeature(CruxMacroFeature cruxMacroFeature, String str) {
      cruxMacroFeature.handleText(str);
   }

   boolean getShowHud() {
      return (Boolean)showHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   @Subscribe
   void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (str.startsWith("[Important] This server will restart soon")) {
         this.handleTextNow("The server is restarting, moving to another one.");
      } else if (str.startsWith("You haven't unlocked this fast travel destination!")
         && cachedCounter > 0) {
         this.handleTextSafe("Can't leave the Rift, /warp wizard isn't unlocked.");
      }
   }

   boolean isCruxMacroDirect() {
      return this.getTargetMode() == 0;
   }

   public static final Unit handleCruxAccessoryTierNow(CruxAccessoryTier cruxAccessoryTier, String str) {
      INSTANCE.handleCruxAccessoryTier(cruxAccessoryTier, str);
      return Unit.INSTANCE;
   }

   void handleTextDirect(String str) {
      NebulaChatLogger.logText(this.getMacroName(), str);
      livingEntity = null;
      lastMarkedAt = null;
      FireVeilController.INSTANCE.stopIfRunning();
   }

   void handleCruxAccessoryTierNow(CruxAccessoryTier cruxAccessoryTier) {
      if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
         NebulaChatLogger.processTextPrimary(
            this.getMacroName(), "No free inventory slot to craft the " + cruxAccessoryTier.getLabel() + ", auto upgrade is off until the macro restarts."
         );
         currentActive = true;
      } else {
         NebulaChatLogger.processText(this.getMacroName(), "Crafting the " + cruxAccessoryTier.getLabel());
         this.clearRuntimeState();
         cruxTalismanTier = cruxAccessoryTier;
         this.handleMacroState(CruxMacroFeature.MacroState.CRAFT);
         AutoCrafter.INSTANCE
            .startSupercraft(
               cruxAccessoryTier.getLabel(), new AutoCrafterSettings(1, ((kotlin.jvm.functions.Function0) () -> CruxMacroFeature.handleCruxAccessoryTier(cruxAccessoryTier)), ((kotlin.jvm.functions.Function1) str -> CruxMacroFeature.handleCruxAccessoryTierNow(cruxAccessoryTier, (java.lang.String) str)))
            );
      }
   }

   public static final int dispatchRiftCruxMobType(RiftCruxMobType riftCruxMobType, CruxPlanInput cruxPlanInput, RiftCruxMobType riftCruxMobType2) {
      return riftCruxMobType2 == riftCruxMobType ? ((Number)cruxPlanInput.getCruxCount().invoke(riftCruxMobType2)).intValue() + 3 : ((Number)cruxPlanInput.getCruxCount().invoke(riftCruxMobType2)).intValue();
   }



   public static enum MacroState {
      SELECT,
      HUNT,
      FIGHT,
      LOOT,
      CRAFT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class CollectionFilter implements Function1 {
      public final Vec3 targetPosition;
      public final double threshold;

      public CollectionFilter(Vec3 targetPosition2, double threshold2) {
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


   public static final class LootDropHelper {
      public static final CruxMacroFeature.LootDropHelper INSTANCE = new CruxMacroFeature.LootDropHelper();

      @Subscribe
      private void onReceive(ChatEvent.Receive receive) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         Iterable active_items = CruxMacroFeature.getACTIVE_ITEMS();
         boolean flag;
         if (active_items instanceof Collection && ((Collection)active_items).isEmpty()) {
            flag = false;
         } else {
            Iterator it = active_items.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String text = (String)obj;
               if (str.startsWith(text)) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            CruxMacroFeature.handleCruxMacroFeature(CruxMacroFeature.INSTANCE, str);
         }
      }
   }

   


   public static final class EnderManFilter implements Function1 {
      public static final CruxMacroFeature.EnderManFilter INSTANCE = new CruxMacroFeature.EnderManFilter();

      public final Boolean canManFilter(Object obj) {
         return obj instanceof EnderMan;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canManFilter(obj);
      }
   }


   public final static class CruxHudSingletons {
      public static final CruxMacroFeature.CruxHudSingletons INSTANCE = new CruxMacroFeature.CruxHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-1833063103, false, ((kotlin.jvm.functions.Function2) (composer, number) -> CruxMacroFeature.CruxHudSingletons.renderCruxHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderCruxHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            CruxMacroHudOverlay.renderCruxMacro(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }
}
