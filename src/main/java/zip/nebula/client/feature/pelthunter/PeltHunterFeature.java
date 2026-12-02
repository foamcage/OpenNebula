package zip.nebula.client.feature.pelthunter;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Arrays;
import java.util.Locale;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonObjectBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.PeltHunterModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
public final class PeltHunterFeature extends SkyblockMacroBase implements FeatureBase {
   public static final PeltHunterFeature INSTANCE = new PeltHunterFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(PeltHunterFeature.class, "showHud", "getShowHud()Z", 0),
         new PropertyReference1Impl(PeltHunterFeature.class, "rangeWeaponsinfo", "getRangeWeaponsinfo()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(PeltHunterFeature.class, "weaponType", "getWeaponType()I", 0),
         new PropertyReference1Impl(PeltHunterFeature.class, "weaponSlot", "getWeaponSlot()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PeltHunterFeature.class, "aimLeadDistance", "getAimLeadDistance()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PeltHunterFeature.class, "etherwarpInfo", "getEtherwarpInfo()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(PeltHunterFeature.class, "maxHuntingAttempts", "getMaxHuntingAttempts()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PeltHunterFeature.class, "targetFailureAction", "getTargetFailureAction()I", 0),
         new PropertyReference1Impl(PeltHunterFeature.class, "sendFailureNotifications", "getSendFailureNotifications()Z", 0),
         new MutablePropertyReference1Impl(PeltHunterFeature.class, "trapperInteraction", "getTrapperInteraction()I", 0),
         new MutablePropertyReference1Impl(PeltHunterFeature.class, "trapperWarpUnlocked", "getTrapperWarpUnlocked()Z", 0),
         new PropertyReference1Impl(PeltHunterFeature.class, "desertWarpUnlocked", "getDesertWarpUnlocked()Z", 0),
         new MutablePropertyReference1Impl(PeltHunterFeature.class, "glowingMushroomCaveWarpUnlocked", "getGlowingMushroomCaveWarpUnlocked()Z", 0),
         new PropertyReference1Impl(PeltHunterFeature.class, "swapLobbyOnTimeout", "getSwapLobbyOnTimeout()Z", 0),
         new PropertyReference1Impl(PeltHunterFeature.class, "swapLobbyTimeout", "getSwapLobbyTimeout()Ljava/lang/Number;", 0)
      };
   public static final AreaRequirement component = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND);
   public static final String LABEL = "No Farming Island warp unlocked! Adjust the settings once you unlock it.";
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final SettingCategory warpsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Warps", null, 2, null);
   public static final MacroStatsTracker.NamedEntry killedStat = INSTANCE.getSessionStats().getText("Killed");
   public static final MacroStatsTracker.NamedEntry peltsStat = INSTANCE.getSessionStats().getText("Pelts");
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Pelt Hunter", null, ((kotlin.jvm.functions.Function0) PeltHunterFeature::shouldPeltHunterDirect), null, PeltHunterFeature.PeltHudSingletons.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final KeybindSetting peltHunterMacroKeySetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Pelt Hunter Macro Key", null, ((kotlin.jvm.functions.Function1) boolVal -> PeltHunterFeature.handlePeltHunter(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final BannerSetting activeComponent = FeatureBase.decoratorSettingWithDefaults(
      INSTANCE,
      "Use Glacial Scythe",
      "Range weapons such as Frozen or Glacial Scythe is recommended as animals knockback you, making melee weapons less effective.",
      null,
      null,
      ((kotlin.jvm.functions.Function0) PeltHunterFeature::shouldPeltHunterCached),
      null,
      44,
      null
   );
   public static final DropdownSetting weaponTypeDelegate;
   public static final SliderSetting weaponSlotSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1, "Weapon Slot", null, 1, 8, 0, null, null, null, 452, null);
   public static final SliderSetting aimLeadDistanceSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.5, "Aim Lead Distance", null, 0.0, 5.0, 1, null, ((kotlin.jvm.functions.Function0) PeltHunterFeature::shouldPeltHunterNow), null, 324, null
   );
   public static final MacroTravelSettings travelController;
   public static final BannerSetting currentComponent = FeatureBase.decoratorSettingWithDefaults(
      INSTANCE,
      "AOTV with Etherwarp",
      "Etherwarp in Travel Modes is highly recommended so the macro can pathfind to found animals in hard-to-reach areas.",
      null,
      null,
      ((kotlin.jvm.functions.Function0) PeltHunterFeature::shouldPeltHunterFast),
      null,
      44,
      null
   );
   public static final SliderSetting maxHuntingAttemptsSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 7, "Max Hunting Attempts", "The maximum number of knockbacks before giving up.", 3, 15, 0, null, null, null, 448, null
   );
   public static final DropdownSetting targetFailureActionDelegate;
   public static final ToggleSetting sendFailureNotificationsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Send Failure Notifications", null, null, null, 28, null
   );
   public static final DropdownSetting trapperInteractionDelegate;
   public static final ToggleSetting trapperWarpUnlockedSetting = SettingCategory.invokeWithDefaults(warpsCategory, true, "Trapper Warp Unlocked", null, null, null, 28, null);
   public static final ToggleSetting desertWarpUnlockedSetting = SettingCategory.invokeWithDefaults(warpsCategory, true, "Desert Warp Unlocked", null, null, null, 28, null);
   public static final ToggleSetting glowingMushroomCaveWarpUnlockedSetting = SettingCategory.invokeWithDefaults(
      warpsCategory, false, "Glowing Mushroom Cave Warp Unlocked", null, null, null, 28, null
   );
   public static final ToggleSetting swapLobbyOnTimeoutSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Swap Lobby on Timeout",
      "Swaps lobby if the animal isn't killed within the set time. Requires /warp trapper, /warp glowing, or /warp desert unlocked.",
      null,
      null,
      24,
      null
   );
   public static final SliderSetting swapLobbyTimeoutSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 5, "Lobby Swap Timeout", null, 1, 8, 0, DurationUnit.MINUTES, ((kotlin.jvm.functions.Function0) PeltHunterFeature::shouldPeltHunterSafe), null, 260, null
   );
   public static final BlockPos ANCHOR_POS = new BlockPos(281, 103, -545);
   public static final Vec3 TARGET_POSITION = new Vec3(281.5, 105.62, -542.5);
   public static PeltHunterFeature.MacroState macroState = PeltHunterFeature.MacroState.IDLE;
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));
   public static int counter;
   public static int activeCounter;
   public static int currentCounter;
   public static int primaryCounter;
   public static EntityFollowGoal entityFollowGoal;
   public static PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion playerFilter;
   public static PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion activePlayerFilter;
   public static boolean active;
   public static int secondaryCounter;
   public static BlockPos targetPos;
   public static final Map ENTRIES_BY_KEY = new LinkedHashMap();
   public static boolean currentActive;
   public static long lastTimestamp;
   public static boolean primaryActive;
   public static CombatStrategy combatNavigator = new MeleeCombatStrategy(null, 1, null);
   public static List items;
   public static List activeItems;
   public static PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion currentPlayerFilter;
   public static PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion primaryPlayerFilter;
   public static List currentItems = CollectionsKt.emptyList();
   public static boolean secondaryActive;

   private static final boolean shouldPeltHunter() {
      return true;
   }

   public static final Unit handleMacroState(PeltHunterFeature.MacroState macroState2, Function1 callback, String str) {
      if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE)
         && macroState == macroState2
         && !INSTANCE.isPaused()
         && !PeltWarpController.INSTANCE.isActive()) {
         callback.invoke(str);
      }

      return Unit.INSTANCE;
   }

   private String formatText(String str) {
      try {
      String text = NebulaRuntime.parseTextSecondary(str);
      CharSequence text2 = text;
      Appendable sb = new StringBuilder();
      int idx = 0;

      for (int i = text2.length(); idx < i; idx++) {
         char ch = text2.charAt(idx);
         if (((' ' <= ch) && (ch < 127)) || ch == 9187) {
            sb.append(ch);
         }
      }

      return ((StringBuilder)sb).toString();
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   private Number getSwapLobbyTimeout() {
      return (Number)swapLobbyTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }

   private void updatePeltHunter() {
      if (this.getDesertWarpUnlocked()) {
         this.handleMacroState(PeltHunterFeature.MacroState.WARP_TO_DESERT);
      } else if (PeltEspFeature.INSTANCE.getAnimal() != null) {
         this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
      } else {
         this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
      }
   }

   public final boolean getTrapperWarpUnlocked() {
      return (Boolean)trapperWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   private void handleMacroState(PeltHunterFeature.MacroState macroState2) {
      if (macroState2 != macroState) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         FireVeilController.INSTANCE.stopIfRunning();
         RotationController.INSTANCE.stopIfRunning();
         currentActive = false;
      }

      NebulaChatLogger.logText(this.getMacroName(), "State: " + macroState + " -> " + macroState2.name());
      macroState = macroState2;
      long val = macroState2 == PeltHunterFeature.MacroState.ATTACKING
         ? DurationKt.toDuration(70, DurationUnit.MILLISECONDS)
         : DurationKt.toDuration(250, DurationUnit.MILLISECONDS);
      timeoutTimer.rewindByDuration(val);
   }

   public static final boolean shouldPeltHunterNow() {
      return INSTANCE.getWeaponType() != 2;
   }

   private final void executePeltHunterNative(String str, String str2) {
      active = false;
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      FireVeilController.INSTANCE.stopTask();
      entityFollowGoal = null;
      targetPos = null;
      secondaryCounter = 0;
      currentActive = false;
      currentCounter = 0;
      counter = 0;
      activeCounter = 0;
      primaryCounter = 0;
      if (this.getSwapLobbyOnTimeout()) {
         lastTimestamp = System.currentTimeMillis();
      }
      for (Object regObj : PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion.getEntries()) {
         PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion region = (PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion) regObj;
         if (str.contains(region.getLabel())) {
            this.handleTrapperRegion(region);
            NebulaChatLogger.logText(this.getMacroName(), "Found location: " + region.getLabel());
            break;
         }
      }
      for (Object rarObj : PeltRarity.getEntries()) {
         PeltRarity rarity = (PeltRarity) rarObj;
         if (str2.contains(rarity.getLabel() + "\u00a7l" + rarity.name())) {
            PeltEspFeature.peltRarity = rarity;
            NebulaChatLogger.logText(this.getMacroName(), "Found " + rarity.name() + " animal");
            break;
         }
      }
      this.executePeltHunterNative();
   }

   private boolean isPeltHunter() {
      Animal animal = PeltEspFeature.INSTANCE.getAnimal();
      if (animal == null) {
         return false;
      } else {
         Animal animal2 = animal;
         if (animal2.isAlive() && !animal2.isRemoved()) {
            if (!Objects.equals(entityFollowGoal != null ? (Animal)entityFollowGoal.getEntity() : null, animal2)) {
               entityFollowGoal = new EntityFollowGoal(animal2);
            }

            entityFollowGoal.getTargetPosition();
            if (macroState == PeltHunterFeature.MacroState.ATTACKING && FireVeilController.INSTANCE.isRunning()) {
               CombatTarget fb = FireVeilController.INSTANCE.getFB();
               if (Objects.equals(fb != null ? fb.getTargetEntity() : null, animal2)) {
                  return true;
               }
            }

            if (!MinecraftAccessor.getPlayer().onGround() && !MinecraftAccessor.getPlayer().isInWater()) {
               return false;
            } else if (macroState == PeltHunterFeature.MacroState.TRAVEL_TO_TARGET && currentCounter > 0 && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
               return false;
            } else {
               CombatStrategy combatStrategy = combatNavigator;

               double value = switch ((Object) (combatStrategy)) {
         case zip.nebula.client.feature.combat.weapons.BowWeaponHandler _ -> ((BowWeaponHandler)combatStrategy).getAimProfile().getWeaponRange();
         case zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler _ -> 40.0;
         case zip.nebula.client.feature.combat.core.StrafeCombatStrategy _ -> 13.0;
         case null, default -> SkyBlockItemUtils.resolveEntries(MinecraftAccessor.getPlayer().getInventory().getItem(this.getWeaponSlot().intValue() - 1));
      };
               if ((double)animal2.distanceTo(MinecraftAccessor.getPlayer()) >= value) {
                  return false;
               } else if (JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, animal2, false, false, true, null, 22, null)
                  || combatStrategy instanceof StraightLineWeaponHandler
                     && !((double)animal2.distanceTo(MinecraftAccessor.getPlayer()) >= ((StraightLineWeaponHandler)combatStrategy).getProjectileConfig().getMinRange())) {
                  if (macroState != PeltHunterFeature.MacroState.ATTACKING) {
                     this.handleMacroState(PeltHunterFeature.MacroState.ATTACKING);
                  }

                  return true;
               } else {
                  return false;
               }
            }
         } else {
            return false;
         }
      }
   }

   public static final boolean shouldPeltHunterSafe() {
      return !INSTANCE.getSwapLobbyOnTimeout();
   }

   private void handlePathOptions(SpatialTarget spatialTarget, Function1 callback, Function0 action) {
      PeltHunterFeature.MacroState macroState2 = macroState;
      MacroTravelSettings travelConfig2 = this.getTravelConfig();
      long val = DurationKt.toDuration(5, DurationUnit.SECONDS);
      Runnable task = () -> PeltHunterFeature.handleMacroState(macroState2, action);
      PathfindingEngine.handlePathfindingEngineExtra(
         PathfindingEngine.INSTANCE,
         spatialTarget,
         travelConfig2,
         new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> PeltHunterFeature.handleMacroState(macroState2, callback, (java.lang.String) str)), val),
         null,
         8,
         null
      );
   }

   public static final boolean shouldPeltHunterDirect() {
      return INSTANCE.getShowHud();
   }

   @Subscribe(
      priority = 169
   )
   public final void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
      if (primaryActive) {
         warpOutFailsafeEvent.cancel();
      }
   }

   public static final void updatePeltHunterNow() {
      FireVeilController.INSTANCE.stopTask();
   }

   @Override
   public void resetTransientState() {
   }

   private void updatePeltHunterSafe() {
      if (this.getGlowingMushroomCaveWarpUnlocked()) {
         this.handleMacroState(PeltHunterFeature.MacroState.WARP_TO_GLOWING_MUSHROOM_CAVE);
      } else if (PeltEspFeature.INSTANCE.getAnimal() != null) {
         this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
      } else {
         this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
      }
   }

   public final boolean getDesertWarpUnlocked() {
      return (Boolean)desertWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return component;
   }

   public final void setTrapperWarpUnlocked(boolean flag) {
      trapperWarpUnlockedSetting.setValueDelegate(this, DELEGATED_PROPERTIES[10], Boolean.valueOf(flag));
   }

   public static final void updatePeltHunterDirect() {
      if (macroState == PeltHunterFeature.MacroState.GET_QUEST) {
         INSTANCE.updatePeltHunterStep();
      }
   }

   public static final Unit handleEntityFollowGoal(EntityFollowGoal entityFollowGoal2) {
      primaryCounter = 0;
      if (PeltEspFeature.INSTANCE.getAnimal() != null && !((Animal)entityFollowGoal2.getEntity()).isRemoved()) {
         INSTANCE.isPeltHunter();
      } else {
         entityFollowGoal = null;
         INSTANCE.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
      }

      return Unit.INSTANCE;
   }

   private void updatePeltHunterFast() {
      if (!this.isPeltHunter()) {
         Animal animal = PeltEspFeature.INSTANCE.getAnimal();
         boolean flag;
         if (animal != null) {
            Animal animal2 = animal;
            flag = animal2.isAlive() && !animal2.isRemoved();
         } else {
            flag = false;
         }

         if (flag) {
            this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
         } else {
            this.executePeltHunterNativeNow();
            if (macroState == PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION
               && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), this)
               && !this.isPaused()) {
               if (playerFilter != null) {
                  PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion trapperRegion = playerFilter;
                  if (currentActive) {
                     PeltWarpController.INSTANCE.executePeltWarpNative();
                  } else {
                     BlockPos pos = trapperRegion.resolveBlockPos(secondaryCounter);
                     if (pos == null) {
                        pos = trapperRegion.getBlockPos();
                     }

                     BlockPos pos2 = pos;
                     if (targetPos == null) {
                        int idx = pos2.getX() - 3;
                        int index = pos2.getX() + 3;
                        int index2 = pos2.getY() - 3;
                        int index3 = pos2.getY() + 3;
                        int index4 = pos2.getZ() - 3;
                        int index5 = pos2.getZ() + 3;
                        List list = new ArrayList();
                        int index6 = idx;
                        int index7 = index2;
                        int index8 = index4;
                        int index9 = index;
                        int index10 = index3;
                        int index11 = index5;
                        CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                        BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index6, index7, index8, index9, index10, index11, mutableBlockEntry -> {
                            BlockState blockState = mutableBlockEntry.state;
                            BlockPos pos3 = mutableBlockEntry.pos;
                            if (pos3.distSqr(pos2) <= 9.0
                               && blockState.isRedstoneConductor(MinecraftAccessor.getLevel(), pos3)
                               && blockState.isCollisionShapeFullBlock(MinecraftAccessor.getLevel(), pos3)
                               && !blockState.is(BlockTags.LEAVES)
                               && !blockState.is(BlockTags.LOGS)
                               && WorldUtils.getBlockStateOrCached(pos3.above()).isAir()
                               && WorldUtils.getBlockStateOrCached(pos3.above(2)).isAir()
                               && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos3)) {
                               list.add(mutableBlockEntry.toImmutablePos());
                            }
                        });

                        Iterable iterable = list;
                        Collection list2 = new ArrayList();

                        for (Object item : iterable) {
                           BlockPos pos4 = (BlockPos)item;
                           if (!Objects.equals(pos4, ENTRIES_BY_KEY.get(pos2))) {
                              list2.add(item);
                           }
                        }

                        BlockPos pos5 = (BlockPos)CollectionsKt.randomOrNull((List)list2, Random.Default);
                        if (pos5 == null) {
                           pos5 = (BlockPos)CollectionsKt.randomOrNull(list, Random.Default);
                           if (pos5 == null) {
                              pos5 = pos2;
                           }
                        }

                        targetPos = pos5;
                     }

                     handlePeltHunterFeature(this, SpatialTargetFactory.fromBlockPos(targetPos), null, ((kotlin.jvm.functions.Function0) () -> PeltHunterFeature.collectBlockPos(pos2, trapperRegion)), 2, null);
                  }
               }
            }
         }
      }
   }

   private void updatePeltHunterCached() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      primaryActive = true;
      NebulaChatLogger.processTextAlt("/warp glowing", true);
      timeoutTimer.rewindByDuration(DurationKt.toDuration(5, DurationUnit.SECONDS));
   }


   public static final Unit collectBlockPos(BlockPos pos, PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion trapperRegion) {
      ENTRIES_BY_KEY.put(pos, targetPos);
      if (trapperRegion.resolveBlockPos(secondaryCounter + 1) != null) {
         int idx = secondaryCounter++;
         targetPos = null;
         String macroName2 = INSTANCE.getMacroName();
         String label = trapperRegion.getLabel();
         int index = secondaryCounter + 1;
         int count = trapperRegion.getItems().size();
         int index2 = index;
         String str = label;
         NebulaChatLogger.logText(macroName2, "Trying next position for " + str + ": " + index2 + "/" + count);
      } else {
         currentActive = true;
         NebulaChatLogger.logText(INSTANCE.getMacroName(), "Reached last position for " + trapperRegion.getLabel() + ", waiting 2 seconds before swapping lobby");
         timeoutTimer.rewindByDuration(DurationKt.toDuration(2, DurationUnit.SECONDS));
      }

      return Unit.INSTANCE;
   }

   private void updatePeltHunterActive() {
      primaryActive = false;
      if (PeltEspFeature.INSTANCE.getAnimal() != null) {
         this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
      } else {
         this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
      }

      timeoutTimer.rewindByDuration(DurationKt.toDuration(1337, DurationUnit.MILLISECONDS));
   }

   private void handleText(String str) {
      NebulaChatLogger.processTextPrimary(this.getMacroName(), str + ", walking to Trevor.");
      this.setTrapperInteraction(0);
      primaryActive = false;
      this.handleMacroState(PeltHunterFeature.MacroState.GO_TO_TRAPPER);
   }


   private void updatePeltHunterNext() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      primaryActive = true;
      NebulaChatLogger.processTextAlt("/warp desert", true);
      timeoutTimer.rewindByDuration(DurationKt.toDuration(5, DurationUnit.SECONDS));
   }

   private void updatePeltHunterFallback() {
      if (counter > 3) {
         String str = "Failed to get the quest, stopping the macro.";
         NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
         if (this.getSendFailureNotifications() && !MinecraftAccessor.getInstance().isWindowActive()) {
            DesktopNotificationService.INSTANCE.processText(this.getMacroName(), str);
            JsonObjectBuilder jsonObjectBuilder = new JsonObjectBuilder();
            String text = "PELT_MACRO_FAILURE";
            JsonElementBuildersKt.put(jsonObjectBuilder, "reason", str);
            NebulaTelemetryClient.INSTANCE.sendTelemetryPayload(text, jsonObjectBuilder.build());
         }

         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
      } else if (!RotationController.INSTANCE.isRunning()) {
         if (MinecraftAccessor.getPlayer().getEyePosition().distanceTo(TARGET_POSITION) < 3.0) {
            Player player = this.resolvePlayer();
            RotationTarget rotationTarget;
            if (player != null) {
               rotationTarget = new EntityAim(player, 0.85, MinecraftAccessor.getPlayer().entityInteractionRange());
            } else {
               rotationTarget = new PositionAim(TARGET_POSITION);
            }

            RotationTarget rotationTarget2 = rotationTarget;
            RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               rotationTarget2,
               new AimSettings(0.5, true, false, ((Runnable) PeltHunterFeature::updatePeltHunterDirect), ((Runnable) PeltHunterFeature::updatePeltHunterInternal)),
               false,
               4,
               null
            );
         } else {
            this.updatePeltHunterStep();
         }
      }
   }

   @Override
   public void onDisable() {
      this.executePeltHunterNativeSafe();
      HotbarSlotStack.INSTANCE.resetState();
   }



   @Override
   public String getNoReturnReason() {
      return LABEL;
   }

   public static final void updatePeltHunterInternal() {
      if (INSTANCE.getPeltHunter() != null) {
         HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
         Entity entity = hitResult instanceof EntityHitResult
            ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
            : null;
         if (entity != null && entity instanceof RemotePlayer && MobHeadTextureUtil.matchesPlayerPrimary((Player)entity)) {
            NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Entity in front while getting quest, swapping lobby.");
            PeltWarpController.INSTANCE.executePeltWarpNative();
            return;
         }
      }

      InputController.INSTANCE.leftClick();
      timeoutTimer.rewindByDuration(DurationKt.toDuration(2500, DurationUnit.MILLISECONDS));
      counter = 0;
   }

   public final String getIdle() {
      return switch (macroState) {
         case IDLE -> "Idle";
         case WARP_TO_DESERT -> "Warping to desert";
         case WARP_TO_GLOWING_MUSHROOM_CAVE -> "Warping to Glowing Mushroom Cave";
         case TRAVEL_TO_TARGET -> "Traveling to target";
         case TRAVEL_TO_LOCATION -> "Traveling to location";
         case ATTACKING -> "Attacking";
         case GOING_BACK -> "Going back";
         case GO_TO_TRAPPER -> "Going to trapper";
         case CALL_TRAPPER -> "Calling trapper";
         case GET_QUEST -> "Getting quest";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private void handleTextNow(String str) {
      int idx = primaryCounter++;
      NebulaChatLogger.logText(this.getMacroName(), "Target path failed (" + primaryCounter + "/40): " + str);
      if (primaryCounter >= 40) {
         this.handleTextSafe("Failed to pathfind to the animal too many times! " + str);
      } else {
         timeoutTimer.rewindByDuration(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));
      }
   }

   private void handleText(String str, boolean flag) {
      try {
         CharSequence text = str;
         Regex regex = new Regex("[^0-9]");
         String text2 = "";
         int idx = RangesKt.coerceAtLeast(Integer.parseInt(regex.replace(text, text2)) - (macroState == PeltHunterFeature.MacroState.CALL_TRAPPER ? 2 : 0), 0);
         this.handleMacroState(PeltHunterFeature.MacroState.GOING_BACK);
         timeoutTimer.rewindByDuration(DurationKt.toDuration(idx, DurationUnit.SECONDS));
         NebulaChatLogger.logText(this.getMacroName(), "Waiting for " + idx + " seconds");
      } catch (NumberFormatException ex) {
         if (flag) {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Failed to parse time, I'll just wait 10 seconds...");
            timeoutTimer.rewindByDuration(DurationKt.toDuration(10, DurationUnit.SECONDS));
         }
      }
   }

   public static final void updatePeltHunterLocal() {
      FireVeilController.INSTANCE.stopTask();
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to kill the entity!");
      INSTANCE.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
      int idx = counter++;
   }

   private void setTrapperInteraction(int idx) {
      trapperInteractionDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[9], Integer.valueOf(idx));
   }

   public static final Unit updatePeltHunterHelper() {
      return Unit.INSTANCE;
   }

   private final void executePeltHunterNative() {
      if (playerFilter == PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion.DESERT_SETTLEMENT
         && activePlayerFilter != PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion.DESERT_SETTLEMENT
         && this.getDesertWarpUnlocked()) {
         this.updatePeltHunter();
      } else if (playerFilter == PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion.GLOWING_MUSHROOM_CAVE
         && activePlayerFilter != PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion.GLOWING_MUSHROOM_CAVE) {
         this.updatePeltHunterSafe();
      } else if (playerFilter == PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion.OASIS
         && activePlayerFilter != PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion.DESERT_SETTLEMENT
         && activePlayerFilter != PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion.OASIS) {
         this.updatePeltHunter();
      } else if (PeltEspFeature.INSTANCE.getAnimal() != null) {
         this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
      } else if (playerFilter != null) {
         this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
      }
   }

   private final void executePeltHunterNativeNow() {
      List sidebarLines = TabListStateTracker.INSTANCE.getItems();
      if (items != sidebarLines) {
         items = sidebarLines;
         currentPlayerFilter = null;
         for (Object lineObj : sidebarLines) {
            String line = this.formatText((String) lineObj);
            if (line.contains("\u23e3")) {
               for (Object regObj : PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion.getEntries()) {
                  PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion region = (PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion) regObj;
                  if (line.contains(region.getLabel())) {
                     currentPlayerFilter = region;
                     break;
                  }
               }
            }
         }
         activePlayerFilter = currentPlayerFilter;
      }
      List tabLines = TabListManager.INSTANCE.getStrippedLines();
      if (activeItems != tabLines) {
         activeItems = tabLines;
         primaryPlayerFilter = null;
         secondaryActive = false;
         List trapperLines = new ArrayList();
         for (Object lineObj : tabLines) {
            String line = this.formatText((String) lineObj);
            if (line.contains("Trapper:")) {
               secondaryActive = true;
            }
            if (secondaryActive) {
               trapperLines.add(line);
               for (Object regObj : PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion.getEntries()) {
                  PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion region = (PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion) regObj;
                  if (line.contains(region.getLabel())) {
                     primaryPlayerFilter = region;
                     break;
                  }
               }
            }
         }
         currentItems = trapperLines;
         if (primaryPlayerFilter != null) {
            this.handleTrapperRegion(primaryPlayerFilter);
         }
      }
   }

   private Number getWeaponSlot() {
      return (Number)weaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private void updatePeltHunterStep() {
      this.handleMacroState(PeltHunterFeature.MacroState.GO_TO_TRAPPER);
      int idx = counter++;
      timeoutTimer.rewindByDuration(DurationKt.toDuration(1337, DurationUnit.MILLISECONDS));
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
         if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
            String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
            if (macroState == PeltHunterFeature.MacroState.CALL_TRAPPER) {
               if (Objects.equals(str, "Unknown Abiphone Contact!") || Objects.equals(str, "You have not added this Contact to your Abiphone!")) {
                  this.handleText("Trevor is not an available Abiphone contact");
                  return;
               }

               if (str.startsWith("\u2706 RING...")
                  || str.startsWith("[NPC] Trevor:")) {
                  timeoutTimer.rewindByDuration(DurationKt.toDuration(10, DurationUnit.SECONDS));
               }
            }

            if (str.startsWith("[NPC] Trevor: You can find your")) {
               this.executePeltHunterNative(str, receive.getMessage().getString());
            }

            if (str.startsWith("[NPC] Trevor: You already have a mob spawned")) {
               this.executePeltHunterNativeNow();
               if (PeltEspFeature.INSTANCE.getAnimal() != null) {
                  this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
               } else if (playerFilter != null) {
                  this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
               }
            } else if (str.startsWith("[NPC] Trevor: Try coming back in")) {
               this.handleText(str, true);
               counter = 0;
            } else {
               if (str.startsWith("The animal sent you flying!")) {
                  int idx = activeCounter++;
                  if (activeCounter > this.getMaxHuntingAttempts().intValue()) {
                     this.handleTextSafe("You were knocked by the animal too many times!");
                     return;
                  }
               }

               if (macroState == PeltHunterFeature.MacroState.GOING_BACK) {
                  if (str.startsWith("Warping...")) {
                     primaryActive = false;
                     this.handleMacroState(PeltHunterFeature.MacroState.GO_TO_TRAPPER);
                     timeoutTimer.rewindByDuration(DurationKt.toDuration(1337, DurationUnit.MILLISECONDS));
                  } else if (str.startsWith("You haven't unlocked this fast travel destination!")) {
                     this.setTrapperWarpUnlocked(false);
                     this.handleText("Trapper warp is not unlocked");
                  }
               }

               if (macroState == PeltHunterFeature.MacroState.WARP_TO_DESERT) {
                  if (str.startsWith("Warping...")) {
                     this.updatePeltHunterActive();
                  } else if (str.startsWith("You haven't unlocked this fast travel destination!")) {
                     this.updatePeltHunter();
                  }
               }

               if (macroState == PeltHunterFeature.MacroState.WARP_TO_GLOWING_MUSHROOM_CAVE) {
                  if (str.startsWith("Warping...")) {
                     this.updatePeltHunterActive();
                  } else if (str.startsWith("You haven't unlocked this fast travel destination!")) {
                     this.setGlowingMushroomCaveWarpUnlocked(false);
                     this.updatePeltHunterSafe();
                  }
               }
            }
         }
      }
   }

   private void handleTrapperRegion(PeltHunterFeature.TrapperRegionWaypoints.TrapperRegion trapperRegion) {
      if (playerFilter != trapperRegion) {
         secondaryCounter = 0;
         targetPos = null;
         currentActive = false;
         if (macroState == PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         }
      }

      playerFilter = trapperRegion;
   }

   private int getWeaponType() {
      return ((Number)weaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return peltHunterMacroKeySetting;
   }

   public static final void handleMacroState(PeltHunterFeature.MacroState macroState2, Function0 action) {
      if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE)
         && macroState == macroState2
         && !INSTANCE.isPaused()
         && !PeltWarpController.INSTANCE.isActive()) {
         action.invoke();
      }
   }

   public static final void handlePeltHunterFeature(PeltHunterFeature peltHunterFeature, String str) {
      peltHunterFeature.handleTextNow(str);
   }

   @Override
   public boolean onEnable() {
      this.executePeltHunterNativeSafe();
      HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, this.getWeaponSlot().intValue() - 1, "pelthunter-weapon", null, 4, null);
      switch (this.getWeaponType()) {
         case 0 -> combatNavigator = new MeleeCombatStrategy(null, 1, null);
         case 1 -> combatNavigator = new BowWeaponHandler(
            new BowWeaponHandler.BowWeaponSettings(
               0.0, 0.0, PeltHunterFeature::shouldPeltHunter, false, null, null, false, false, false, false, null, false, 4091, null
            )
         );
         case 2 -> combatNavigator = new PeltHunterFeature.PeltCombatBehavior(
            new StraightLineWeaponHandler.StraightLineWeaponSettings(
               70.0, 1.3, false, false, null, false, 0.25, entity -> PeltHunterFeature.computePosition((LivingEntity) entity), false, 316, null
            )
         );
         case 3 -> combatNavigator = new StrafeCombatStrategy(null, 1, null);
         default -> combatNavigator = new MeleeCombatStrategy(null, 1, null);
      }
      if (!MinecraftAccessor.getPlayer().hasEffect(MobEffects.JUMP_BOOST)) {
         NebulaChatLogger.processTextPrimary(this.getMacroName(), "You don't have Jump Boost effect! The macro may struggle with reaching some pelts.");
      }
      return true;
   }

   private void updatePeltHunterPass() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Not on Farming Island!");
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
      } else {
         this.executePeltHunterNativeNow();
         if (!this.isPeltHunter()) {
            if (playerFilter != null) {
               this.executePeltHunterNative();
            } else if (active) {
               this.handleMacroState(PeltHunterFeature.MacroState.GOING_BACK);
            }
         }
      }
   }

   public static final Unit handlePeltHunter(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   public WarpRoute getPeltHunter() {
      return this.getTrapperWarpUnlocked()
         ? new WarpRoute("Pelt Hunter Return Back", "trapper", SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, CollectionsKt.emptyList())
         : (
            this.getGlowingMushroomCaveWarpUnlocked()
               ? new WarpRoute("Pelt Hunter Return Back", "glowing", SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, CollectionsKt.emptyList())
               : (
                  this.getDesertWarpUnlocked()
                     ? new WarpRoute("Pelt Hunter Return Back", "desert", SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, CollectionsKt.emptyList())
                     : null
               )
         );
   }

   @Override
   public NamedSettingOption getTargetLocation() {
      return this.getPeltHunter();
   }


   private void handleTextSafe(String str) {
      NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
      if (this.getSendFailureNotifications() && !MinecraftAccessor.getInstance().isWindowActive()) {
         DesktopNotificationService.INSTANCE.processText(this.getMacroName(), str);
      }

      if (this.getTargetFailureAction() == 0) {
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
      } else {
         PeltWarpController.INSTANCE.executePeltWarpNative();
      }
   }

   @Override
   public void onSchedulerBreakStart() {
      this.executePeltHunterNativeSafe();
   }

   public static void handlePeltHunterFeature(PeltHunterFeature peltHunterFeature, SpatialTarget spatialTarget, Function1 callback, Function0 action, int idx, Object obj) {
      if ((idx & 2) != 0) {
         callback = ((kotlin.jvm.functions.Function1) str -> PeltHunterFeature.handleTextDirect((java.lang.String) str));
      }

      if ((idx & 4) != 0) {
         action = ((kotlin.jvm.functions.Function0) PeltHunterFeature::updatePeltHunterHelper);
      }

      peltHunterFeature.handlePathOptions(spatialTarget, callback, action);
   }

   public static final Unit handleTextDirect(String str) {
      INSTANCE.handleTextSafe("Failed to reach the destination: " + str);
      return Unit.INSTANCE;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }


   public final void setGlowingMushroomCaveWarpUnlocked(boolean flag) {
      glowingMushroomCaveWarpUnlockedSetting.setValueDelegate(this, DELEGATED_PROPERTIES[12], Boolean.valueOf(flag));
   }






   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.resetTransientState();
   }





   public final boolean getGlowingMushroomCaveWarpUnlocked() {
      return (Boolean)glowingMushroomCaveWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   private void updatePeltHunterDetail() {
      if (this.getTrapperInteraction() != 2) {
         this.handleMacroState(PeltHunterFeature.MacroState.GOING_BACK);
      } else {
         String[] strs = new String[]{"ABIPHONE"};
         if (SkyBlockMenuHelper.INSTANCE.resolveCount(strs) == null) {
            this.handleText("No Abiphone in the hotbar");
         } else {
            NebulaChatLogger.processTextAlt("/call trevor", true);
            timeoutTimer.rewindByDuration(DurationKt.toDuration(3, DurationUnit.SECONDS));
         }
      }
   }

   public PeltHunterFeature() {
      super("Pelt Hunter", PeltHunterModule.INSTANCE, null, 0L, 12, null);
   }

   static {
FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Melee", "Bow", "Straight Ability", "Flay"};
      weaponTypeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Weapon Type", null, strs, null, null, 52, null);
      FeatureBase featureBase2 = INSTANCE;
      MacroTravelSettings.Mode[] modes = new MacroTravelSettings.Mode[]{MacroTravelSettings.Mode.WALK, MacroTravelSettings.Mode.ETHERWARP};
      travelController = new MacroTravelSettings(featureBase2, SetsKt.setOf(modes));
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Stop Macro", "Swap Lobby"};
      targetFailureActionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Target Failure Action", null, strs2, null, null, 52, null);
      featureBase = INSTANCE;
      String[] strs3 = new String[]{"Walk to NPC", "Warp to Trapper", "Call Trapper"};
      trapperInteractionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Trapper Interaction", null, strs3, null, null, 52, null);
   }

   private static final Vec3 computePosition(LivingEntity livingEntity) {
      double value = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(livingEntity.getEyePosition()) / INSTANCE.getAimLeadDistance().doubleValue();
      return livingEntity.position().subtract(livingEntity.xo, livingEntity.yo, livingEntity.zo).scale(value);
   }

   public final MacroStatsTracker.NamedEntry getKilledStat() {
      return killedStat;
   }

@Override
   public MacroTravelSettings getTravelConfig() {
      return travelController;
   }

   public static final void updatePeltHunterCore() {
      int idx = currentCounter++;
      FireVeilController.INSTANCE.stopTask();
      INSTANCE.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
      NebulaChatLogger.logText(INSTANCE.getMacroName(), "Combat path failed (" + currentCounter + ")");
      if (currentCounter >= 20) {
         currentCounter = 0;
         NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Too many path failures, swapping lobby");
         PeltWarpController.INSTANCE.executePeltWarpNative();
      } else {
         handlePeltHunterFeature(INSTANCE, entityFollowGoal, ((kotlin.jvm.functions.Function1) (_a0) -> { PeltHunterFeature.handlePeltHunterFeature((PeltHunterFeature)(INSTANCE), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; }), null, 4, null);
      }
   }

   private Number getMaxHuntingAttempts() {
      return (Number)maxHuntingAttemptsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public final void setPrimaryActive(boolean flag) {
      primaryActive = flag;
   }

   @Subscribe(
      priority = 200
   )
   public final void onStart(ClientTickEvent.Start start) {
      if (!this.isPaused()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)
         && SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
         String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         if ((textAlt != null) && (textAlt.contains("Moby"))) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         } else if (this.getSwapLobbyOnTimeout()
            && lastTimestamp > 0L
            && !PeltWarpController.INSTANCE.isActive()
            && System.currentTimeMillis() - lastTimestamp > this.getSwapLobbyTimeout().longValue() * (long)'\uea60') {
            PeltWarpController.INSTANCE.executePeltWarpNative();
         } else {
            switch (macroState) {
               case IDLE:
                  this.updatePeltHunterPass();
                  break;
               case WARP_TO_DESERT:
                  this.updatePeltHunterNext();
                  break;
               case WARP_TO_GLOWING_MUSHROOM_CAVE:
                  this.updatePeltHunterCached();
                  break;
               case TRAVEL_TO_TARGET:
                  this.updatePeltHunterSecondary();
                  break;
               case TRAVEL_TO_LOCATION:
                  this.updatePeltHunterFast();
                  break;
               case ATTACKING:
                  this.updatePeltHunterMain();
                  break;
               case GOING_BACK:
                  this.updatePeltHunterPrimary();
                  break;
               case GO_TO_TRAPPER:
                  this.computePeltHunter();
                  break;
               case CALL_TRAPPER:
                  this.updatePeltHunterDetail();
                  break;
               case GET_QUEST:
                  this.updatePeltHunterFallback();
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   public final void executePeltHunterNativeSafe() {
      this.handleTrapperRegion(null);
      entityFollowGoal = null;
      targetPos = null;
      counter = 0;
      activeCounter = 0;
      currentCounter = 0;
      primaryCounter = 0;
      lastTimestamp = 0L;
      secondaryCounter = 0;
      FireVeilController.INSTANCE.stopTask();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopTask();
      PeltEspFeature.INSTANCE.updatePeltEsp();
      currentActive = false;
      if (!SetsKt.setOf(new PeltHunterFeature.MacroState[]{
            PeltHunterFeature.MacroState.GO_TO_TRAPPER,
            PeltHunterFeature.MacroState.GET_QUEST,
            PeltHunterFeature.MacroState.GOING_BACK,
            PeltHunterFeature.MacroState.CALL_TRAPPER
         }).contains(macroState)) {
         macroState = PeltHunterFeature.MacroState.GOING_BACK;
      }
   }

   public final void setLastTimestamp(long longVal) {
      lastTimestamp = longVal;
   }

   public final MacroStatsTracker.NamedEntry getPeltsStat() {
      return peltsStat;
   }

   public static final boolean canPlayer(Player player) {
      return !Objects.equals(player, MinecraftAccessor.getPlayer()) && !MobHeadTextureUtil.matchesPlayerPrimary(player);
   }

   private void updatePeltHunterMain() {
      Animal animal = PeltEspFeature.INSTANCE.getAnimal();
      if (animal != null && (!animal.isRemoved() || animal.getRemovalReason() == RemovalReason.KILLED)) {
         if (animal.isAlive()) {
            if (!this.isPeltHunter()) {
               this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
               return;
            }

            if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != this.getWeaponSlot().intValue() - 1) {
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, this.getWeaponSlot().intValue() - 1, "pelthunter-weapon", null, 4, null);
               timeoutTimer.rewindByDuration(DurationKt.toDuration(100, DurationUnit.MILLISECONDS));
               return;
            }

            FireVeilController.INSTANCE
               .updateFB(
                  CombatTargetExtensions.asCombatTarget(animal),
                  new FireVeilController.CombatSettings(combatNavigator, new RotationSettings(0.0, true, false, null, null, null, null, 125, null), ((Runnable) PeltHunterFeature::updatePeltHunterNow), ((Runnable) PeltHunterFeature::updatePeltHunterLocal), ((Runnable) PeltHunterFeature::updatePeltHunterCore))
               );
         } else if (animal.getRemovalReason() == RemovalReason.KILLED) {
            this.executePeltHunterNativeNow();
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Lost the entity!");
            FireVeilController.INSTANCE.stopIfRunning();
            this.handleMacroState(PeltHunterFeature.MacroState.GOING_BACK);
            timeoutTimer.rewindByDuration(DurationKt.toDuration(1337, DurationUnit.MILLISECONDS));
         }
      } else {
         this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
      }
   }

   private boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private boolean getSwapLobbyOnTimeout() {
      return (Boolean)swapLobbyOnTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   private Player resolvePlayer() {
      AABB bounds = AABB.ofSize(TARGET_POSITION, 1.0, 3.0, 1.0);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, PeltHunterFeature.PlayerFilter.INSTANCE), ((kotlin.jvm.functions.Function1) player -> PeltHunterFeature.canPlayer((Player) player)));
      Iterator it = sequence2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            Player player2 = (Player)item;
            double distSq = player2.getEyePosition().distanceToSqr(TARGET_POSITION);

            do {
               Object item2 = it.next();
               Player player3 = (Player)item2;
               double distSq2 = player3.getEyePosition().distanceToSqr(TARGET_POSITION);
               if (Double.compare(distSq, distSq2) > 0) {
                  item = item2;
                  distSq = distSq2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (Player)obj;
   }

   private void updatePeltHunterPrimary() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      FireVeilController.INSTANCE.stopTask();
      switch (this.getTrapperInteraction()) {
         case 0:
            this.handleMacroState(PeltHunterFeature.MacroState.GO_TO_TRAPPER);
            return;
         case 1:
         default:
            if (!this.getTrapperWarpUnlocked()) {
               this.handleText("Trapper warp is not unlocked");
               return;
            } else {
               if (MinecraftAccessor.getPlayer().position().distanceTo(TARGET_POSITION) < 12.0) {
                  this.handleMacroState(PeltHunterFeature.MacroState.GO_TO_TRAPPER);
                  return;
               }

               primaryActive = true;
               NebulaChatLogger.processTextAlt("/warp trapper", true);
               timeoutTimer.rewindByDuration(DurationKt.toDuration(3, DurationUnit.SECONDS));
               return;
            }
         case 2:
            this.handleMacroState(PeltHunterFeature.MacroState.CALL_TRAPPER);
            this.updatePeltHunterDetail();
      }
   }

   private void computePeltHunter() {
      if (MinecraftAccessor.getPlayer().getEyePosition().distanceTo(TARGET_POSITION) < 3.0) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         this.handleMacroState(PeltHunterFeature.MacroState.GET_QUEST);
      } else {
         handlePeltHunterFeature(this, SpatialTargetFactory.fromBlockPos(ANCHOR_POS), null, null, 6, null);
         NebulaChatLogger.logText(this.getMacroName(), "Going to trapper");
      }
   }

   private int getTrapperInteraction() {
      return ((Number)trapperInteractionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9])).intValue();
   }

   private void updatePeltHunterSecondary() {
      if (!this.isPeltHunter()) {
         this.executePeltHunterNativeNow();
         if (macroState == PeltHunterFeature.MacroState.TRAVEL_TO_TARGET
            && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), this)
            && !this.isPaused()) {
            EntityFollowGoal entityFollowGoal2 = entityFollowGoal;
            if (entityFollowGoal2 == null) {
               this.handleMacroState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
            } else {
               this.handlePathOptions(entityFollowGoal2, ((kotlin.jvm.functions.Function1) (_a0) -> { PeltHunterFeature.handlePeltHunterFeature((PeltHunterFeature)(this), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; }), ((kotlin.jvm.functions.Function0) () -> PeltHunterFeature.handleEntityFollowGoal(entityFollowGoal2)));
            }
         }
      }
   }

   public static final boolean shouldPeltHunterFast() {
      return INSTANCE.getTravelConfig().isState();
   }

   private Number getAimLeadDistance() {
      return (Number)aimLeadDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final boolean shouldPeltHunterCached() {
      int weaponType = INSTANCE.getWeaponType();
      return (1 <= weaponType) && (weaponType < 3);
   }

   private int getTargetFailureAction() {
      return ((Number)targetFailureActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue();
   }

   private boolean getSendFailureNotifications() {
      return (Boolean)sendFailureNotificationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }


   public static final class PlayerFilter implements Function1 {
      public static final PeltHunterFeature.PlayerFilter INSTANCE = new PeltHunterFeature.PlayerFilter();

      public final Boolean canPlayerFilter(Object obj) {
         return obj instanceof Player;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canPlayerFilter(obj);
      }
   }


   public static final class PeltCombatBehavior extends StraightLineWeaponHandler {
      public final MeleeCombatStrategy combatHelper = new MeleeCombatStrategy(null, 1, null);

      public PeltCombatBehavior(StraightLineWeaponHandler.StraightLineWeaponSettings straightLineWeaponSettings) {
         super(straightLineWeaponSettings);
      }

      private boolean computeCombatTarget(CombatTarget combatTarget) {
         return MinecraftAccessor.getPlayer().position().distanceTo(combatTarget.getTargetEntity().position())
            < MinecraftAccessor.getPlayer().entityInteractionRange();
      }

      @Override
      public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
         if (this.computeCombatTarget(combatTarget)) {
            this.combatHelper.beginEngagement(combatTarget, combatSettings);
         } else {
            super.beginEngagement(combatTarget, combatSettings);
         }
      }

      @Override
      public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
         return this.computeCombatTarget(combatTarget) ? this.combatHelper.tickEngagement(combatTarget, combatSettings) : super.tickEngagement(combatTarget, combatSettings);
      }

      @Override
      public void resetStrategy() {
         this.combatHelper.resetStrategy();
         super.resetStrategy();
      }
   }

   public static enum MacroState {
      IDLE,
      WARP_TO_DESERT,
      WARP_TO_GLOWING_MUSHROOM_CAVE,
      TRAVEL_TO_TARGET,
      TRAVEL_TO_LOCATION,
      ATTACKING,
      GOING_BACK,
      GO_TO_TRAPPER,
      CALL_TRAPPER,
      GET_QUEST;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
      public static ClientEvent[] baseEventArray;

      public static ClientEvent[] getBaseEventArray() {
         return baseEventArray;
      }

      static {
         if (getBaseEventArray() != null) {
            setBaseEventArray(new ClientEvent[1]);
         }
      }


      public static void setBaseEventArray(ClientEvent[] clientEvents) {
         baseEventArray = clientEvents;
      }
   }


   

   public final static class TrapperRegionWaypoints {
      public static final PeltHunterFeature.TrapperRegionWaypoints INSTANCE = new PeltHunterFeature.TrapperRegionWaypoints();

      public static enum TrapperRegion {
         MUSHROOM_DESERT("Mushroom Desert", CollectionsKt.listOf(new BlockPos[]{ new BlockPos(316, 101, -461), new BlockPos(331, 81, -379) })),
         MUSHROOM_GORGE("Mushroom Gorge", CollectionsKt.listOf(new BlockPos[]{new BlockPos(295, 52, -468), new BlockPos(250, 64, -554)})),
         OVERGROWN_MUSHROOM_CAVE("Overgrown Mushroom Cave", CollectionsKt.listOf(new BlockPos(270, 54, -434))),
         GLOWING_MUSHROOM_CAVE("Glowing Mushroom Cave", CollectionsKt.listOf(new BlockPos[]{ new BlockPos(192, 41, -503), new BlockPos(225, 40, -561), new BlockPos(260, 54, -379) })),
         SHEPHERDS_KEEP("Shepherd's Keep", CollectionsKt.listOf(new BlockPos(362, 82, -390))),
         OASIS("Oasis", CollectionsKt.listOf(new BlockPos[]{new BlockPos(145, 78, -451), new BlockPos(176, 92, -542)})),
         DESERT_SETTLEMENT("Desert Settlement", CollectionsKt.listOf(new BlockPos(162, 76, -371))),
         DESERT_MOUNTAIN("Desert Mountain", CollectionsKt.listOf(new BlockPos[]{new BlockPos(252, 116, -471), new BlockPos(251, 126, -436)})),
         TRAPPERS_DEN("Trapper's Den", CollectionsKt.listOf(new BlockPos(281, 103, -546))),
         JAKES_HOUSE("Jake's House", CollectionsKt.listOf(new BlockPos(254, 181, -565)));

         public final String label;
         public final List items;
         public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

         private TrapperRegion(String label2, List items2) {
            this.label = label2;
            this.items = items2;
         }

         public final String getLabel() {
            return this.label;
         }

         public final List getItems() {
            return this.items;
         }

         public final BlockPos getBlockPos() {
            return (BlockPos)this.items.get(0);
         }

         public final BlockPos resolveBlockPos(int idx) {
            return (BlockPos)CollectionsKt.getOrNull(this.items, idx);
         }

         public static EnumEntries getEntries() {
            return ENTRIES;
         }


      }
   }

   public final static class PeltHudSingletons {
      public static final PeltHunterFeature.PeltHudSingletons INSTANCE = new PeltHunterFeature.PeltHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1773590259, false, ((kotlin.jvm.functions.Function2) (composer, number) -> PeltHunterFeature.PeltHudSingletons.renderPeltHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderPeltHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            PeltHunterHudOverlay.renderPeltHunter(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }

    public static final class PeltHunterHudOverlay {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderPeltHunter(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(-1353931103);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             PeltRarity peltRarity = PeltEspFeature.INSTANCE.getPeltRarity();
             MacroHudComponents.renderSection(
                "Pelt Hunter Macro",
                "rabbit_hide.png",
                null,
                PeltHunterFeature.INSTANCE.getIdle(),
                0L,
                null,
                null,
                0.0F,
                true,
                false,
                ComposableLambdaKt.rememberComposableLambda(728047872, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> PeltHunterHudOverlay.renderPeltHunterNow(peltRarity, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                composer2,
                100663350,
                6,
                756
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PeltHunterHudOverlay.renderPeltHunter(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final int resolveHunterHud(int idx) {
          return idx;
       }

       public static final int resolveHunterHudNow(int idx) {
          return -idx;
       }

       public static final ContentTransform resolveContentTransform(AnimatedContentTransitionScope animatedContentTransitionScope) {
          return AnimatedContentKt.togetherWith(
             ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(null, ((kotlin.jvm.functions.Function1) number -> PeltHunterHudOverlay.resolveHunterHud(KotlinReflectBridge.unboxInt(number))), 1, null)
                .plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
             ComposeUiReflectBridge.EnterExitTransitionKt_slideOutVertically$default(null, ((kotlin.jvm.functions.Function1) number -> PeltHunterHudOverlay.resolveHunterHudNow(KotlinReflectBridge.unboxInt(number))), 1, null)
                .plus(ComposeInteraction.fadeOut(null, 0.0F, 3))
          );
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderPeltHunter(PeltRarity peltRarity, ColumnScope columnScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             String str = peltRarity != null ? peltRarity.name() : null;
             Object obj = null;
             Object cachedValue = composer.rememberedValue();
             Object item;
             if (cachedValue == Composer.Companion.getEmpty()) {
                Object item2 = null;
                String text = str;
                Function1 callback = animatedContentTransitionScope -> PeltHunterHudOverlay.resolveContentTransform((androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
                str = text;
                obj = item2;
                composer.updateRememberedValue(callback);
                item = callback;
             } else {
                item = cachedValue;
             }

             AnimatedContentKt.AnimatedContent(
                str, (Modifier)obj, (Function1)item, null, "TargetText", null, PeltHunterHudOverlay.PeltTargetTextContent.INSTANCE.getComposableContent(), composer, 1597824, 42
             );
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderPeltHunterNow(PeltRarity peltRarity, ColumnScope columnScope2, Composer composer2, int idx) {
          if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
             String str = "%,.0f";
             Object[] objs = new Object[]{PeltHunterFeature.INSTANCE.getPeltsStat().getDistancePrimary()};
             MacroHudComponents.renderSection("Pelts / HR", String.format(str, objs), 0L, composer2, 6, 4);
             MacroHudComponents.renderSectionSecondary(
                "Current Target", ComposableLambdaKt.rememberComposableLambda(-555958014, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> PeltHunterHudOverlay.renderPeltHunter(peltRarity, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54
             );
             HudStat[] hudStats = new HudStat[2];
             String text = "%,d";
             Object[] objs2 = new Object[]{(int)PeltHunterFeature.INSTANCE.getPeltsStat().getDistance()};
             hudStats[0] = new HudStat("Pelts", String.format(text, objs2));
             hudStats[1] = MacroHudComponents.resolveText("Killed", PeltHunterFeature.INSTANCE.getKilledStat());
             List list = CollectionsKt.listOf(hudStats);
             HudStat[] hudStats2 = new HudStat[]{MacroHudComponents.createSessionTime(PeltHunterFeature.INSTANCE.getSessionStats()), MacroHudComponents.resolveTarget()};
             MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats2), composer2, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
          } else {
             composer2.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       public static final Unit renderPeltHunter(int idx, Composer composer, int changed) {
          renderPeltHunter(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public final static class PeltTargetTextContent {
          public static final PeltHunterHudOverlay.PeltTargetTextContent INSTANCE = new PeltHunterHudOverlay.PeltTargetTextContent();
          public static Function4 composableContent = ComposableLambdaKt.composableLambdaInstance(755778092, false, ((kotlin.jvm.functions.Function4) (animatedContentScope, str, composer, number) -> PeltHunterHudOverlay.PeltTargetTextContent.renderTextContent((androidx.compose.animation.AnimatedContentScope) animatedContentScope, (java.lang.String) str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

          public final Function4 getComposableContent() {
             return composableContent;
          }

          @Composable
          @ComposableTarget(
             applier = "androidx.compose.ui.UiComposable"
          )
          public static final Unit renderTextContent(AnimatedContentScope animatedContentScope, String str, Composer composer, int idx) {
             int index = idx;
             if ((idx & 48) == 0) {
                index = idx | (composer.changed(str) ? 32 : 16);
             }

             if (composer.shouldExecute((index & 145) != 144, index & 1)) {
                String text;
                label37: {
                   if (str != null) {
                      text = str.toLowerCase(Locale.ROOT);
                      if (text != null) {
                         String text2 = text;
                         if (text2.length() > 0) {
                            StringBuilder sb = new StringBuilder();
                            char ch = text2.charAt(0);
                            StringBuilder stringBuilder = sb;
                            byte sizeDp = 0;
                            StringBuilder stringBuilder2 = stringBuilder.append(String.valueOf(ch).toUpperCase(Locale.ROOT));
                            sizeDp = 1;
                            text = stringBuilder2.append(text2.substring(sizeDp)).toString();
                         } else {
                            text = text2;
                         }

                         if (text != null) {
                            break label37;
                         }
                      }
                   }

                   text = "None";
                }

                String text3 = text;
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long sp = TextUnitKt.getSp(12);
                long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                   text3, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer, 24576, 0, 131050
                );
             } else {
                composer.skipToGroupEnd();
             }

             return Unit.INSTANCE;
          }
       }
    }
}
