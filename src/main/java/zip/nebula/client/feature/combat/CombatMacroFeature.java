package zip.nebula.client.feature.combat;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.graphics.painter.Painter;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.AssetImageLoader;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.function.Predicate;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.random.Random;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.RunRouteAction;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.model.HypixelEntityData;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.CombatModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.core.CombatEntityPredicate;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.healing.HealingSettings;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetClassifier;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.CombatTargetFinder;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.util.inventory.HotbarSlotStack;
public final class CombatMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final CombatMacroFeature INSTANCE = new CombatMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(CombatMacroFeature.class, "showHud", "getShowHud()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "presetSelector", "getPresetSelector()I", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "targetsList", "getTargetsList()[I", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "targetSeers", "getTargetSeers()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "targetObsidianDefenders", "getTargetObsidianDefenders()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "targetSilverfish", "getTargetSilverfish()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "oneTapMode", "getOneTapMode()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "useAotvAbility", "getUseAotvAbility()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "fireVeilUsage", "getFireVeilUsage()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "fireVeilNearMobs", "getFireVeilNearMobs()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "weaponType", "getWeaponType()I", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "useGemstoneGauntletAbility", "getUseGemstoneGauntletAbility()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "bowAbilityWeaponRange", "getBowAbilityWeaponRange()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "bowAbilityMinRange", "getBowAbilityMinRange()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "bowAbilityUseRightClick", "getBowAbilityUseRightClick()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "bowAbilityUseLeftClick", "getBowAbilityUseLeftClick()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "showFlayBeam", "getShowFlayBeam()Z", 0),
         new PropertyReference1Impl(CombatMacroFeature.class, "voidSepultureWarpUnlocked", "getVoidSepultureWarpUnlocked()Z", 0),
         new PropertyReference1Impl(
            CombatMacroFeature.class,
            "configuredReturnBackRoute",
            "getConfiguredReturnBackRoute()Lzip/nebula/client/config/setting/NamedSettingOption;",
            0
         )
      };
   public static boolean enabled = true;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final SettingCategory weaponsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Weapons", null, 2, null);
   public static final SettingCategory returnBackCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Return Back", null, 2, null);
   public static final MacroStatsTracker.NamedEntry entry = INSTANCE.getSessionStats().getText("Killed Mobs");
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Combat Stats", null, ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldMacroReadyDeferred), null, CombatMacroFeature.HudContentHolder.INSTANCE.getBiHandler(), 10, null
      )
   );
   public static final KeybindSetting toggleCombatMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputController.INSTANCE.getKeyFromCode(-1),
      "Toggle Combat Macro",
      "Assign a key to toggle the Combat Macro",
      ((kotlin.jvm.functions.Function1) boolVal -> CombatMacroFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      48,
      null
   );
   public static final String[] stateTokens;
   public static final DropdownSetting presetSelectorDelegate;
   public static final String[] secondaryStateTokens;
   public static final OrderableMultiSelectSetting targetsListDelegate;
   public static final ToggleSetting targetSeersDelegate;
   public static final ToggleSetting targetObsidianDefendersDelegate;
   public static final ToggleSetting targetSilverfishDelegate;
   public static final ToggleSetting oneTapModeDelegate;
   public static final SliderSetting rotationDurationMultiplierDelegate;
   public static final MacroTravelSettings travelMode;
   public static final ToggleSetting useAotvAbilityDelegate;
   public static final ToggleSetting fireVeilUsageDelegate;
   public static final ToggleSetting fireVeilNearMobsDelegate;
   public static final HealingSettings healingSettings;
   public static final DropdownSetting weaponTypeDelegate;
   public static final ToggleSetting useGemstoneGauntletAbilityDelegate;
   public static final SliderSetting bowAbilityWeaponRangeDelegate;
   public static final SliderSetting bowAbilityMinRangeDelegate;
   public static final ToggleSetting bowAbilityUseRightClickDelegate;
   public static final ToggleSetting bowAbilityUseLeftClickDelegate;
   public static final ToggleSetting showFlayBeamDelegate;
   public static final ToggleSetting voidSepultureWarpUnlockedDelegate;
   public static final RouteOptionSetting configuredReturnBackRouteDelegate;
   public static final String text;
   public static CombatPreset secondaryEntry;
   public static CombatTargetFinder altEntry;
   public static CombatStrategy gbErSb;
   public static int count;
   public static final CooldownTimer cooldownTimer;
   public static final BlockPos blockPos;
   public static LivingEntity livingEntity;
   public static CombatTarget fB;
   public static final HashMap lookupMap;
   public static final HashMap secondaryLookupMap;
   public static final ArrayDeque deque;
   public static int secondaryCount;

   public static final boolean canHandleEntry(Entry entry2) {
      LivingEntity key = (LivingEntity)entry2.getKey();
      CooldownTimer value = (CooldownTimer)entry2.getValue();
      return !MobHeadTextureUtil.matchesEntityAlt(key) || CooldownTimer.hasElapsedWithDefaults(value, false, 1, null);
   }

   public static void invokeWithDefaults(CombatMacroFeature combatMacroFeature, int idx, int[] idxs, int index, Object obj) {
      if ((index & 1) != 0) {
         idx = combatMacroFeature.getPresetSelector();
      }

      if ((index & 2) != 0) {
         idxs = combatMacroFeature.getTargetsList();
      }

      combatMacroFeature.updateSecondaryEntry(idx, idxs);
   }

   private boolean getBowAbilityUseRightClick() {
      return (Boolean)bowAbilityUseRightClickDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
   }

   public static final boolean shouldMacroReady() {
      return INSTANCE.getPresetSelector() != 0;
   }

   private CombatEntityPredicate resolveCombatEntity() {
      return new CombatEntityPredicate(Creeper.class, 0.0, ((java.util.function.Predicate) creeper -> CombatMacroFeature.isDisabled((Creeper) creeper)), ((kotlin.jvm.functions.Function1) creeper -> CombatMacroFeature.resolveAmount((Creeper) creeper)));
   }

   public static final double resolveAmount(Creeper creeper) {
      return 0.0;
   }

   public static final boolean isDisabled(Creeper creeper) {
      return false;
   }

   private NamedSettingOption getConfiguredReturnBackRoute() {
      return (NamedSettingOption)configuredReturnBackRouteDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
   }

   public static final double resolveAmountAlt(LivingEntity livingEntity2) {
      return 0.0;
   }

   private static final boolean shouldMacroReadySecondary() {
      return INSTANCE.getBowAbilityUseLeftClick();
   }

   @Override
   public void onFullPause() {
      this.clearRuntimeState();
   }

   @Override
   public void resetTransientState() {
      this.clearRuntimeState();
      lookupMap.clear();
      secondaryLookupMap.clear();
      deque.clear();
      secondaryCount = 0;
   }

   @Override
   public MacroTravelTask createReturnRoute() {
      NamedSettingOption targetLocation2 = this.getTargetLocation();
      CombatMacroFeature.ArrivedPresetState arrivedPresetState;
      if (targetLocation2 != null) {
         NamedSettingOption namedSettingOption = targetLocation2;
         arrivedPresetState = new CombatMacroFeature.ArrivedPresetState(namedSettingOption);
      } else {
         arrivedPresetState = null;
      }

      return arrivedPresetState;
   }

   public static final boolean canHandleEntryAlt(CombatPreset combatPreset) {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == combatPreset.getLocation() && (Boolean)combatPreset.getIsAtLocation().invoke();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      CombatPreset combatPreset = this.resolveEntry();
      AreaRequirement areaRequirement;
      if (combatPreset != null) {
         CombatPreset combatPreset2 = combatPreset;
         areaRequirement = new AreaRequirement(combatPreset2.getName(), ((kotlin.jvm.functions.Function0) () -> CombatMacroFeature.canHandleEntryAlt(combatPreset2)));
      } else {
         areaRequirement = null;
      }

      return areaRequirement;
   }

   private int getPresetSelector() {
      return ((Number)presetSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   private void updateSecondaryCount() {
      String str = null;
      if (secondaryCount >= 30) {
         if (this.canReturnBack()) {
            NamedSettingOption targetLocation2 = this.getTargetLocation();
            if (targetLocation2 != null) {
               NamedSettingOption namedSettingOption;
               label40: {
                  namedSettingOption = targetLocation2;
                  IslandRoute islandRoute = namedSettingOption instanceof IslandRoute ? (IslandRoute)namedSettingOption : null;
                  if (namedSettingOption instanceof IslandRoute) {
                     SkyBlockProfileTracker.Stage island = islandRoute.getIsland();
                     if (island != null) {
                        String altText = island.getAltText();
                        if (altText != null) {
                           String text2 = altText;
                           str = text2.length() > 0 ? text2 : null;
                           break label40;
                        }
                     }
                  }

                  str = null;
               }

               String text3 = str;
               NebulaChatLogger.processTextPrimary(this.getMacroName(), "Failed to pathfind to 30 targets, running return route");
               MacroBase.returnBackAndContinueWithDefaults(
                  this, new CombatMacroFeature.ArrivedPresetState(namedSettingOption, text3, true), ((kotlin.jvm.functions.Function0) CombatMacroFeature::resolveSecondaryLookup), null, 4, null
               );
            }
         }
      }
   }

   private boolean getBowAbilityUseLeftClick() {
      return (Boolean)bowAbilityUseLeftClickDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
   }

   public static final boolean canHandleHandler(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean shouldMacroReadyAlt() {
      int weaponType = INSTANCE.getWeaponType();
      return !(1 <= weaponType) || (weaponType >= 3);
   }


   public final boolean getTargetSilverfish() {
      return (Boolean)targetSilverfishDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private Number getBowAbilityMinRange() {
      return (Number)bowAbilityMinRangeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }

   public static final boolean canHandleEntrySecondary(Entry entry2) {
      LivingEntity key = (LivingEntity)entry2.getKey();
      Vec3 value = (Vec3)entry2.getValue();
      return !MobHeadTextureUtil.matchesEntityAlt(key) || key.position().distanceTo(value) > 5.0;
   }

   public static final boolean shouldMacroReadyFallback() {
      return INSTANCE.getWeaponType() != 0;
   }

   public static final boolean shouldLookupMap(List list, LivingEntity livingEntity2) {
      if (!lookupMap.containsKey(livingEntity2) && !secondaryLookupMap.containsKey(livingEntity2)) {
         Iterable iterable = list;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               HypixelEntityData hypixelEntityData = (HypixelEntityData)obj;
               if (CombatTargetClassifier.isTargetEntity(livingEntity2, hypixelEntityData)) {
                  flag = true;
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

   public static final boolean shouldSecondaryEntry() {
      return !Objects.equals(secondaryEntry != null ? secondaryEntry.getName() : null, "Zealot (Dragon's Nest)");
   }

   public static final void updateSecondaryCountSecondary() {
      int idx = secondaryCount++;
      INSTANCE.updateSecondaryCount();
   }


   private void updateSecondaryEntry(int idx, int[] idxs) {
      if (idx == 0) {
         secondaryEntry = null;
         int[] idxs2 = idxs;
         Collection list = new ArrayList(idxs.length);
         int index = 0;

         for (int i = idxs.length; index < i; index++) {
            int index2 = idxs2[index];
            list.add(secondaryStateTokens[index2]);
         }

         List list2 = (List)list;
         Iterable iterable = list2;
         Collection list3 = new ArrayList();

         for (Object item : iterable) {
            String str = (String)item;
            HypixelEntityData hypixelEntityData = (HypixelEntityData)HypixelEntityData.COMPANION.getPresetsById().get(str);
            if (hypixelEntityData != null) {
               HypixelEntityData hypixelEntityData2 = hypixelEntityData;
               list3.add(hypixelEntityData2);
            }
         }

         List list4 = (List)list3;
         altEntry = list4.isEmpty()
            ? this.resolveCombatEntity()
            : new CombatEntityPredicate(LivingEntity.class, 64.0, ((java.util.function.Predicate) livingEntity -> CombatMacroFeature.shouldLookupMap(list4, (LivingEntity) livingEntity)), ((kotlin.jvm.functions.Function1) livingEntity -> CombatMacroFeature.resolveAmountAlt((LivingEntity) livingEntity)));
      } else {
         secondaryEntry = SlayerAreaRegistry.INSTANCE.resolveCombatPresetForCount(idx - 1);
         altEntry = new CombatMacroFeature.UnclaimedTargetFilter(secondaryEntry, lookupMap, secondaryLookupMap);
      }
   }

   @Override
   public void onDisable() {
      this.clearRuntimeState();
      HotbarSlotStack.INSTANCE.resetState();
   }



   @Override
   public String getNoReturnReason() {
      return text;
   }

   @Override
   public void clearRuntimeState() {
      this.updateLivingEntity(null);
      FireVeilController.INSTANCE.stopTask();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RouteExecutor.INSTANCE.stopTask();
   }

   private void updateTargetFound() {
      if (deque.isEmpty()) {
         NebulaChatLogger.logText(this.getMacroName(), "No target found");
      } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Vec3 vec = player.position();
            if (vec != null) {
               Vec3 vec2 = vec;
               Iterable iterable = deque;
               Collection list = new ArrayList();

               for (Object item : iterable) {
                  Vec3 vec3 = (Vec3)item;
                  if (vec2.distanceTo(vec3) > 20.0) {
                     list.add(item);
                  }
               }

               List list2 = (List)list;
               Vec3 vec4 = (Vec3)CollectionsKt.randomOrNull(list2, Random.Default);
               if (vec4 == null) {
                  vec4 = (Vec3)CollectionsKt.random(deque, Random.Default);
               }

               Vec3 vec5 = vec4;
               NebulaChatLogger.logText(this.getMacroName(), "Wandering to " + vec5);
               SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec5);
               MacroTravelSettings travelConfig2 = this.getTravelConfig();
               PathfindingEngine.Settings settings = null;
               List list3 = secondaryEntry != null ? secondaryEntry.getBlacklistedAreas() : null;
               if (list3 == null) {
                  list3 = CollectionsKt.emptyList();
               }

               settings = new PathfindingEngine.Settings(2.0, list3);
               PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, spatialTarget, travelConfig2, settings, null, 8, null);
               return;
            }
         }
      }
   }

   private static final boolean shouldMacroReadyExtra() {
      return INSTANCE.getBowAbilityUseRightClick();
   }

   public final MacroStatsTracker.NamedEntry getEntry() {
      return entry;
   }

   public static final boolean canHandleHandlerSecondary(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   @Override
   public boolean shouldReturnBack() {
      return enabled;
   }

   public static final Unit resolveSecondaryLookup() {
      secondaryLookupMap.clear();
      secondaryCount = 0;
      return Unit.INSTANCE;
   }

   public final String getSecondaryEntry() {
      if (secondaryEntry != null) {
         String name = secondaryEntry.getName();
         if (name != null) {
            return name;
         }
      }

      return this.getTargetsList().length == 0 ? "No Target" : "Custom";
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleCombatMacroSetting;
   }

   @Override
   public boolean onEnable() {
      this.clearRuntimeState();
      invokeWithDefaults(this, 0, null, 3, null);
      CombatStrategy strategy;
      switch (this.getWeaponType()) {
         case 0 -> strategy = new MeleeCombatStrategy(
            new MeleeCombatStrategy.MeleeWeaponSettings(
               this.getUseGemstoneGauntletAbility(), 0, null, null, null, false, false, null, false, 510, null
            )
         );
         case 1 -> strategy = new BowWeaponHandler(
            new BowWeaponHandler.BowWeaponSettings(
               this.getBowAbilityWeaponRange().doubleValue(),
               this.getBowAbilityMinRange().doubleValue(),
               CombatMacroFeature::shouldMacroReadyExtra,
               false,
               CombatMacroFeature::shouldMacroReadySecondary,
               null,
               false,
               false,
               false,
               false,
               null,
               false,
               4072,
               null
            )
         );
         case 2 -> strategy = new StraightLineWeaponHandler(
            new StraightLineWeaponHandler.StraightLineWeaponSettings(
               this.getBowAbilityWeaponRange().doubleValue(),
               this.getBowAbilityMinRange().doubleValue(),
               this.getBowAbilityUseRightClick(),
               this.getBowAbilityUseLeftClick(),
               null,
               false,
               0,
               null,
               false,
               496,
               null
            )
         );
         case 3 -> strategy = new StrafeCombatStrategy(null, 1, null);
         default -> {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Unknown weapon type " + this.getWeaponType());
            return false;
         }
      }
      gbErSb = strategy;
      count = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
      HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, count, "combat-weapon", null, 4, null);
      return true;
   }

   public static final boolean shouldMacroReadyAuxiliary() {
      int weaponType = INSTANCE.getWeaponType();
      return !(1 <= weaponType) || (weaponType >= 3);
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   @Override
   public NamedSettingOption getTargetLocation() {
      NamedSettingOption namedSettingOption;
      if (this.getVoidSepultureWarpUnlocked() && Objects.equals(secondaryEntry != null ? secondaryEntry.getName() : null, "Zealot (Void Sepulture)")) {
         namedSettingOption = new WarpRoute(
            "Zealot_VoidSepulture",
            "sepulture",
            secondaryEntry.getLocation(),
            CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-570, 6, -318), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS)))
         );
      } else {
         namedSettingOption = this.getConfiguredReturnBackRoute();
         if (namedSettingOption == null) {
            namedSettingOption = secondaryEntry != null ? secondaryEntry.getRoute() : null;
         }
      }

      return namedSettingOption;
   }


   public final boolean getShowFlayBeam() {
      return (Boolean)showFlayBeamDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
   }

   private boolean getUseAotvAbility() {
      return (Boolean)useAotvAbilityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public static final Unit resolveCount(int idx) {
      invokeWithDefaults(INSTANCE, idx, null, 2, null);
      return Unit.INSTANCE;
   }

   private Number getBowAbilityWeaponRange() {
      return (Number)bowAbilityWeaponRangeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   public static final void updateSecondaryCount(LivingEntity livingEntity2) {
      secondaryCount = 0;
      entry.applyDistance(1.0);
      Vec3 vec = livingEntity2.position();
      Iterable iterable = deque;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = true;
      } else {
         label48: {
            for (Object item : iterable) {
               Vec3 vec2 = (Vec3)item;
               if (vec2.distanceTo(vec) <= 3.0) {
                  flag = false;
                  break label48;
               }
            }

            flag = true;
         }
      }

      if (flag) {
         if (deque.size() >= 50) {
            deque.removeFirst();
         }

         deque.add(vec);
      }

      Map map = lookupMap;
      CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
      map.put(livingEntity2, cooldownTimer2);
      INSTANCE.clearRuntimeState();
   }

   private boolean getFireVeilNearMobs() {
      return (Boolean)fireVeilNearMobsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   @Override
   public void onSchedulerBreakStart() {
      this.clearRuntimeState();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }





   public static final boolean shouldSpiderSpider() {
      String[] strs = new String[]{"Spider (Spider Mound)", "Spider (Arachne's Burrow)"};
      Iterable iterable = SetsKt.setOf(strs);
      CombatPreset combatPreset = INSTANCE.resolveEntry();
      return !CollectionsKt.contains(iterable, combatPreset != null ? combatPreset.getName() : null);
   }





   public static final boolean shouldMacroReadyExtended() {
      int weaponType = INSTANCE.getWeaponType();
      return !(1 <= weaponType) || (weaponType >= 3);
   }



   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public static final void updateSecondaryCountAlt() {
      secondaryCount = 0;
   }

   public static final boolean shouldMacroReadyDeferred() {
      return INSTANCE.getShowHud();
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (secondaryEntry == null || (Boolean)secondaryEntry.getIsAtLocation().invoke()) {
         final kotlin.jvm.functions.Function1 captured1 = entry -> CombatMacroFeature.canHandleEntry((java.util.Map.Entry) entry);
         lookupMap.entrySet().removeIf(((java.util.function.Predicate) arg -> CombatMacroFeature.canHandleHandlerSecondary(captured1, arg)));
         final kotlin.jvm.functions.Function1 captured2 = entry -> CombatMacroFeature.canHandleEntrySecondary((java.util.Map.Entry) entry);
         secondaryLookupMap.entrySet().removeIf(((java.util.function.Predicate) arg -> CombatMacroFeature.canHandleHandler(captured2, arg)));
         if (livingEntity == null) {
            if (PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
               PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
               return;
            }

            if (JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
               JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
               return;
            }

            this.updateLivingEntity(altEntry.findBestEntity(gbErSb));
            if (livingEntity == null) {
               if (!FireVeilController.INSTANCE.isRunning()) {
                  this.updateTargetFound();
               }

               this.setEnabled(true);
               return;
            }

            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            NebulaChatLogger.logText(this.getMacroName(), "Found target " + livingEntity.getName().getString() + " " + livingEntity.position());
         } else {
            LivingEntity livingEntity2 = altEntry.resolveAttackEntity(livingEntity, gbErSb);
            if (livingEntity2 != null) {
               LivingEntity livingEntity3 = livingEntity2;
               NebulaChatLogger.logText(INSTANCE.getMacroName(), "New target changed");
               INSTANCE.updateLivingEntity(livingEntity3);
               FireVeilController.INSTANCE.stopTask();
            }
         }

         LivingEntity livingEntity4;
         CombatStrategy combatStrategy;
         boolean flag;
         boolean matched;
         RotationSettings rotationSettings;
         Runnable task;
         Runnable task2;
         boolean matched2;
         boolean matched3;
         FireVeilController fireVeilController;
         CombatTarget combatTarget;
         List list;
         label67: {
            this.setEnabled(livingEntity.distanceTo(MinecraftAccessor.getPlayer()) > 4.0F || MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) < 1000000.0);
            livingEntity4 = livingEntity;
            fireVeilController = FireVeilController.INSTANCE;
            combatTarget = fB;
            combatStrategy = gbErSb;
            matched2 = this.getOneTapMode();
            matched3 = this.getUseAotvAbility();
            flag = this.getFireVeilUsage();
            matched = this.getFireVeilNearMobs();
            rotationSettings = new RotationSettings(this.getRotationDurationMultiplier().doubleValue());
            task = ((Runnable) CombatMacroFeature::updateSecondaryCountAlt);
            final LivingEntity captured3 = livingEntity4;
            task2 = ((Runnable) () -> CombatMacroFeature.updateSecondaryCount(captured3));
            if (secondaryEntry != null) {
               list = secondaryEntry.getBlacklistedAreas();
               if (list != null) {
                  break label67;
               }
            }

            list = CollectionsKt.emptyList();
         }

         List list2 = list;
         final LivingEntity captured4 = livingEntity4;
         Runnable task3 = () -> CombatMacroFeature.recordFailedPathfind(captured4);
         Runnable task4 = CombatMacroFeature::updateSecondaryCountSecondary;
         fireVeilController.updateFB(
            combatTarget,
            new FireVeilController.CombatSettings(combatStrategy, matched2, matched3, flag, matched, rotationSettings, list2, task, task2, task3, task4)
         );
      } else if (MinecraftAccessor.getPlayer().onGround() || MinecraftAccessor.getPlayer().isInLiquid()) {
         NebulaChatLogger.logText(this.getMacroName(), "Returning to preset location");
         this.returnOrStop("Left the preset location.");
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (!this.getOneTapMode()) {
         boolean flag;
         label31: {
            if (secondaryEntry != null) {
               String name = secondaryEntry.getName();
               if (name != null) {
                  flag = name.startsWith("Zealot (");
                  break label31;
               }
            }

            flag = false;
         }

         if (flag
            && NebulaRuntime.parseTextSecondary(receive.getMessage().getString()).startsWith("You need to kill Voidgloom Seraph")) {
            if (livingEntity != null) {
               LivingEntity livingEntity2 = livingEntity;
               NebulaChatLogger.logText(INSTANCE.getMacroName(), "Ignoring Voidgloom Seraph target");
               Map map = lookupMap;
               CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.SECONDS));
               map.put(livingEntity2, cooldownTimer2);
               INSTANCE.clearRuntimeState();
            }

            return;
         }
      }
   }

   private boolean getVoidSepultureWarpUnlocked() {
      return (Boolean)voidSepultureWarpUnlockedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
   }

   public static final boolean shouldMacroReadyPending() {
      return !INSTANCE.getFireVeilUsage();
   }

   public final boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public CombatMacroFeature() {
      super("Combat Macro", CombatModule.INSTANCE, null, 0L, 12, null);
   }

   static {
String[] strs = new String[]{"Custom"};
      Collection items = SlayerAreaRegistry.INSTANCE.getItems();
      stateTokens = (String[])ArraysKt.plus(strs, items.toArray(new String[0]));
      presetSelectorDelegate = FeatureBase.selectorSettingWithDefaults(
         INSTANCE, 0, "Preset", "Select a combat preset or use custom settings", stateTokens, null, ((kotlin.jvm.functions.Function1) number -> CombatMacroFeature.resolveCount(KotlinReflectBridge.unboxInt(number))), 16, null
      );
      Map presetsById = HypixelEntityData.COMPANION.getPresetsById();
      LinkedHashMap map = new LinkedHashMap();

      for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(presetsById.entrySet()))) {
         HypixelEntityData value = (HypixelEntityData)entry2.getValue();
         if (!Objects.equals(value.getEntity(), ArmorStand.class)) {
            map.put(entry2.getKey(), entry2.getValue());
         }
      }

      Collection keys = map.keySet();
      secondaryStateTokens = (String[])keys.toArray(new String[0]);
      int[] idxs = new int[0];
      String[] strs2 = secondaryStateTokens;
      IconSource[] iconSources = new IconSource[]{
         new IconSource("vanilla_mobs"),
         new IconSource("hypixel_heads"),
         new IconSource("player_skins", true)
      };
      targetsListDelegate = INSTANCE.orderableMultiSelectSetting(
         idxs,
         "Custom Targets",
         "Select mob targets for the macro",
         strs2,
         CollectionsKt.listOf(iconSources),
         ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldMacroReady),
         ((kotlin.jvm.functions.Function1) arg -> CombatMacroFeature.resolveCountArray(((int[]) arg)))
      );
      targetSeersDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Target Seers", null, ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldSecondaryEntry), null, 20, null);
      targetObsidianDefendersDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Target Obsidian Defenders", null, ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldSecondaryEntrySecondary), null, 20, null);
      targetSilverfishDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Target Silverfish", null, ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldSpiderSpider), null, 20, null);
      oneTapModeDelegate = FeatureBase.booleanSettingWithDefaults(
         INSTANCE, false, "One Tap Mode", "Move to the next target after a single hit, without waiting to kill the current one", null, null, 24, null
      );
      rotationDurationMultiplierDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);
      travelMode = new MacroTravelSettings(INSTANCE);
      useAotvAbilityDelegate = FeatureBase.booleanSettingWithDefaults(
         INSTANCE, true, "Use Teleport Ability", "Teleport to targets using Aspect of the End or Aspect of the Void", null, null, 24, null
      );
      fireVeilUsageDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Use Fire Veil Ability", null, null, null, 28, null);
      fireVeilNearMobsDelegate = FeatureBase.booleanSettingWithDefaults(
         INSTANCE, false, "Use Fire Veil Only Near Mobs", null, ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldMacroReadyPending), null, 20, null
      );
      healingSettings = new HealingSettings(INSTANCE.getSettingCategory(), false, false, ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldMacroReadyCached));
      SettingCategory settingCategory = weaponsCategory;
      String[] strs3 = new String[]{"Melee", "Bow", "Straight Ability", "Flay", "Wither Impact"};
      weaponTypeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Weapon Type", "Select the weapon type for combat", strs3, null, null, 48, null);
      useGemstoneGauntletAbilityDelegate = SettingCategory.invokeWithDefaults(
         weaponsCategory, true, "Use Gemstone Gauntlet Ability", "Use the Gemstone Gauntlet abilities", ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldMacroReadyFallback), null, 16, null
      );
      bowAbilityWeaponRangeDelegate = SettingCategory.invokeWithDefaults(
         weaponsCategory, 15.0, "Bow/Ability Range", "Maximum range to attack", 5.0, 30.0, 0, null, ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldMacroReadyAlt), null, 320, null
      );
      bowAbilityMinRangeDelegate = SettingCategory.invokeWithDefaults(
         weaponsCategory,
         5.0,
         "Bow/Ability Min Range",
         "Minimum distance to maintain from target",
         2.0,
         15.0,
         0,
         null,
         ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldMacroReadyLatest),
         null,
         320,
         null
      );
      bowAbilityUseRightClickDelegate = SettingCategory.invokeWithDefaults(
         weaponsCategory, true, "Bow/Ability Use Right Click", "Use right click to attack", ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldMacroReadyAuxiliary), null, 16, null
      );
      bowAbilityUseLeftClickDelegate = SettingCategory.invokeWithDefaults(
         weaponsCategory, false, "Bow/Ability Use Left Click", "Use left click to attack", ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldMacroReadyExtended), null, 16, null
      );
      showFlayBeamDelegate = SettingCategory.invokeWithDefaults(weaponsCategory, false, "Show Flay's Beam", null, null, null, 28, null);
      voidSepultureWarpUnlockedDelegate = SettingCategory.invokeWithDefaults(
         returnBackCategory, false, "Void Sepulture Warp Unlocked", null, ((kotlin.jvm.functions.Function0) CombatMacroFeature::shouldZealotVoid), null, 20, null
      );
      configuredReturnBackRouteDelegate = SettingCategory.invokeWithDefaultsSecondary(
         returnBackCategory,
         null,
         "Custom Return Route",
         "Route to follow when returning back. Leave empty to use the selected preset's route.",
         Reflection.getOrCreateKotlinClass(NamedSettingOption.class),
         null,
         null,
         48,
         null
      );
      text = "Select a Preset or a Custom Return Route in the " + INSTANCE.getMacroName() + " settings.";
      altEntry = INSTANCE.resolveCombatEntity();
      gbErSb = new MeleeCombatStrategy(null, 1, null);
      cooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
      blockPos = new BlockPos(-597, 23, -276);
      lookupMap = new HashMap();
      secondaryLookupMap = new HashMap();
      deque = new ArrayDeque();
   }

@Override
   public MacroTravelSettings getTravelConfig() {
      return travelMode;
   }

   @Override
   public HealingPolicy getActiveRoute() {
      return healingSettings.getHealingPolicy();
   }

   private CombatPreset resolveEntry() {
      return this.getPresetSelector() == 0 ? null : SlayerAreaRegistry.INSTANCE.resolveCombatPresetForCount(this.getPresetSelector() - 1);
   }

   public static final CooldownTimer getCooldownTimer() {
      return cooldownTimer;
   }

   private int getWeaponType() {
      return ((Number)weaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11])).intValue();
   }

   public final boolean getTargetObsidianDefenders() {
      return (Boolean)targetObsidianDefendersDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private boolean getFireVeilUsage() {
      return (Boolean)fireVeilUsageDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public void setEnabled(boolean flag) {
      enabled = flag;
   }

   private Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public final String getText() {
      String str;
      if (this.getPresetSelector() == 0) {
         Integer intVal = ArraysKt.firstOrNull(this.getTargetsList());
         if (intVal != null) {
            int idx = intVal.intValue();
            str = secondaryStateTokens[idx];
         } else {
            str = null;
         }
      } else {
         if (secondaryEntry != null) {
            str = secondaryEntry.getName();
            if (str != null) {
               CharSequence text2 = str;
               String[] strs = new String[]{" "};
               List list = KotlinStdlib.splitStrings(text2, strs, false, 0, 6);
               if (list != null) {
                  str = (String)CollectionsKt.first(list);
                  if (str != null) {
                     return str.toLowerCase(Locale.ROOT);
                  }
               }
            }
         }

         str = null;
      }

      return str;
   }

   public static final boolean shouldMacroReadyCached() {
      return INSTANCE.hasRequiredRole();
   }

   private boolean getOneTapMode() {
      return (Boolean)oneTapModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public static final void recordFailedPathfind(LivingEntity livingEntity2) {
      NebulaChatLogger.processTextPrimary("Failed to pathfind to target!");
      secondaryLookupMap.put(livingEntity2, livingEntity2.position());
      INSTANCE.clearRuntimeState();
   }

   public final boolean getTargetSeers() {
      return (Boolean)targetSeersDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final boolean shouldZealotVoid() {
      return !Objects.equals(stateTokens[INSTANCE.getPresetSelector()], "Zealot (Void Sepulture)");
   }

   private boolean getUseGemstoneGauntletAbility() {
      return (Boolean)useGemstoneGauntletAbilityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   public static final boolean shouldSecondaryEntrySecondary() {
      return !Objects.equals(secondaryEntry != null ? secondaryEntry.getName() : null, "Zealot (Dragon's Nest)");
   }

   public static final boolean shouldMacroReadyLatest() {
      int weaponType = INSTANCE.getWeaponType();
      return !(1 <= weaponType) || (weaponType >= 3);
   }

   public static final BlockPos getBlockPos() {
      return blockPos;
   }

   public static final CombatPreset resolveEntry(CombatMacroFeature combatMacroFeature) {
      return combatMacroFeature.resolveEntry();
   }


   private void updateLivingEntity(LivingEntity livingEntity2) {
      livingEntity = livingEntity2;
      fB = livingEntity2 != null ? CombatTargetExtensions.asCombatTarget(livingEntity2) : null;
   }

   public static final Unit resolveCountArray(int[] idxs) {
      invokeWithDefaults(INSTANCE, 0, idxs, 1, null);
      return Unit.INSTANCE;
   }

   private int[] getTargetsList() {
      return (int[])targetsListDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final class ArrivedPresetState implements MacroTravelTask {
      public final NamedSettingOption entry;
      public final boolean enabled;
      public final String text;
      public final boolean secondaryEnabled;
      public Function0 callback;

      public ArrivedPresetState(NamedSettingOption entry2, boolean enabled2, String text2, boolean secondaryEnabled2) {
         this.entry = entry2;
         this.enabled = enabled2;
         this.text = text2;
         this.secondaryEnabled = secondaryEnabled2;
      }

      public ArrivedPresetState(NamedSettingOption namedSettingOption, boolean flag, String str, boolean flag2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            flag = false;
         }

         if ((idx & 4) != 0) {
            str = null;
         }

         if ((idx & 8) != 0) {
            flag2 = false;
         }

         this(namedSettingOption, flag, str, flag2);
      }

      @Override
      public void start(Function0 callback2, Function1 callback3) {
         this.callback = callback2;
         if (this.secondaryEnabled) {
            CombatMacroFeature.getCooldownTimer().reset();
         }

         ClientEventBus.processPayloadPrimary(this);
         new RunRouteAction(this.entry, this.enabled, this.text)
            .start(
               ((kotlin.jvm.functions.Function0) () -> CombatMacroFeature.ArrivedPresetState.resolveEntry(this, callback2)), ((kotlin.jvm.functions.Function1) str -> CombatMacroFeature.ArrivedPresetState.resolveEntry(this, callback3, (java.lang.String) str))
            );
      }

      @Override
      public void cancel() {
         this.updateCallback();
         RouteExecutor.INSTANCE.stopTask();
      }

      private void updateCallback() {
         this.callback = null;
         ClientEventBus.processPayload(this);
      }

      @Subscribe
      public final void onStart(ClientTickEvent.Start start) {
         if (this.callback != null) {
            Function0 callback2 = this.callback;
            CombatPreset combatPreset = CombatMacroFeature.resolveEntry(CombatMacroFeature.INSTANCE);
            if (combatPreset != null) {
               CombatPreset combatPreset2 = combatPreset;
               if ((!this.secondaryEnabled || CooldownTimer.hasElapsedWithDefaults(CombatMacroFeature.getCooldownTimer(), false, 1, null))
                  && SkyBlockProfileTracker.INSTANCE.isAltActive()
                  && SkyBlockProfileTracker.INSTANCE.isFallbackActive()
                  && PathfindingMapCache.INSTANCE.isActive()
                  && (Boolean)combatPreset2.getIsAtLocation().invoke()) {
                  NebulaChatLogger.logText(CombatMacroFeature.INSTANCE.getMacroName(), "Arrived at preset location, cancelling return route");
                  this.cancel();
                  callback2.invoke();
               } else if (Objects.equals(combatPreset2.getName(), "Zealot (Dragon's Nest)")
                  && RouteExecutor.INSTANCE.isRunning()
                  && MinecraftAccessor.getPlayer() != null
                  && WorldUtils.horizontalBlockDistance(MinecraftAccessor.getPlayer().blockPosition(), CombatMacroFeature.getBlockPos()) < 20.0
                  && MinecraftAccessor.getLevel() != null
                  && !MinecraftAccessor.getLevel().getBlockState(CombatMacroFeature.getBlockPos()).isAir()) {
                  NebulaChatLogger.logText(CombatMacroFeature.INSTANCE.getMacroName(), "Dragon's Nest gate is closed, swapping lobbies");
                  this.cancel();
                  SkyblockMacroBase.swapLobbyWithDefaults(CombatMacroFeature.INSTANCE, null, null, null, 7, null);
               }
            }
         }
      }

      public static final Unit resolveEntry(CombatMacroFeature.ArrivedPresetState arrivedPresetState, Function0 action) {
         arrivedPresetState.updateCallback();
         action.invoke();
         return Unit.INSTANCE;
      }

      public static final Unit resolveEntry(CombatMacroFeature.ArrivedPresetState arrivedPresetState, Function1 callback2, String str) {
         arrivedPresetState.updateCallback();
         callback2.invoke(str);
         return Unit.INSTANCE;
      }
   
      public ArrivedPresetState(NamedSettingOption namedSettingOption) {
         this(namedSettingOption, false, (String) null, false, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public ArrivedPresetState(NamedSettingOption namedSettingOption, String str, boolean flag) {
         this(namedSettingOption, false, str, flag, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public final static class UnclaimedTargetFilter extends CombatEntityPredicate {
      public final HashMap lookupMap;
      public final HashMap secondaryLookupMap;
      public final Predicate predicate;

      public static final boolean canHandleLookupMap(HashMap map, HashMap map2, Predicate predicate2, LivingEntity livingEntity2) {
         return !map.containsKey(livingEntity2) && !map2.containsKey(livingEntity2) && predicate2.test(livingEntity2);
      }

      public UnclaimedTargetFilter(CombatPreset combatPreset, HashMap lookupMap2, HashMap secondaryLookupMap2, Predicate predicate2) {
         super(LivingEntity.class, 64.0, ((java.util.function.Predicate) livingEntity -> CombatMacroFeature.UnclaimedTargetFilter.canHandleLookupMap(lookupMap2, secondaryLookupMap2, predicate2, (LivingEntity) livingEntity)), combatPreset.getAdditionalCost());
         this.lookupMap = lookupMap2;
         this.secondaryLookupMap = secondaryLookupMap2;
         this.predicate = predicate2;
      }

      public UnclaimedTargetFilter(CombatPreset combatPreset, HashMap map, HashMap map2, Predicate predicate2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 8) != 0) {
            predicate2 = combatPreset.getEntityFilter();
         }

         this(combatPreset, map, map2, predicate2);
      }
   
      public UnclaimedTargetFilter(CombatPreset combatPreset, java.util.HashMap map, java.util.HashMap map2) {
         this(combatPreset, map, map2, (java.util.function.Predicate) null, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public final static class HudContentHolder {
      public static final CombatMacroFeature.HudContentHolder INSTANCE;
      public static Function2 biHandler;
      public static int count;

      public final Function2 getBiHandler() {
         return biHandler;
      }

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            CombatMacroHudRenderer.renderContent(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      static {
         if (getCount() == 0) {
            setCount(99);
         }

         INSTANCE = new CombatMacroFeature.HudContentHolder();
         biHandler = ComposableLambdaKt.composableLambdaInstance(-1502846198, false, ((kotlin.jvm.functions.Function2) (composer, number) -> CombatMacroFeature.HudContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }


      public static void setCount(int idx) {
         count = idx;
      }

      public static int getCount() {
         return count;
      }
   }

    public static final class CombatMacroHudRenderer {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderContent(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(991709441);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             String text = CombatMacroFeature.INSTANCE.getText();
             Class classVal;
             if (text != null) {
                HypixelEntityData hypixelEntityData = (HypixelEntityData)HypixelEntityData.COMPANION.getPresetsById().get(text);
                classVal = hypixelEntityData != null ? hypixelEntityData.getEntity() : null;
             } else {
                classVal = null;
             }

             Class classVal2 = classVal;
             String str = "Combat Macro";
             String text2 = "diamond_sword.png";
             String text3 = text;
             if (text == null) {
                text3 = "";
             }

             Painter painter = AssetImageLoader.renderPanel(text3, classVal2, 0, composer2, 0, 4);
             String secondaryEntry = CombatMacroFeature.INSTANCE.getSecondaryEntry();
             long val = 0L;
             Object obj = composer2.rememberedValue();
             Object item;
             if (obj == Composer.Companion.getEmpty()) {
                long val2 = 0L;
                String text4 = secondaryEntry;
                Painter painter2 = painter;
                String text5 = "diamond_sword.png";
                String text6 = "Combat Macro";
                Function0 action = CombatMacroHudRenderer::resolveFactor;
                str = text6;
                text2 = text5;
                painter = painter2;
                secondaryEntry = text4;
                val = val2;
                composer2.updateRememberedValue(action);
                item = action;
             } else {
                item = obj;
             }

             MacroHudComponents.renderSection(
                str,
                text2,
                painter,
                secondaryEntry,
                val,
                (Function0)item,
                null,
                0.0F,
                true,
                false,
                CombatMacroHudRenderer.KillStatsPanel.INSTANCE.getComposableContent(),
                composer2,
                100859958 | Painter.$stable << 6,
                6,
                720
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CombatMacroHudRenderer.renderPanel(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final float resolveFactor() {
          return RangesKt.coerceIn((float)((int)CombatMacroFeature.INSTANCE.getEntry().getDistance() % 100) / 100.0F, 0.0F, 1.0F);
       }

       public static final Unit renderPanel(int idx, Composer composer, int changed) {
          renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public final static class KillStatsPanel {
          public static final CombatMacroHudRenderer.KillStatsPanel INSTANCE = new CombatMacroHudRenderer.KillStatsPanel();
          public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(-98004384, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> CombatMacroHudRenderer.KillStatsPanel.renderContent((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

          public final Function3 getComposableContent() {
             return composableContent;
          }

          @Composable
          @ComposableTarget(
             applier = "androidx.compose.ui.UiComposable"
          )
          public static final Unit renderContent(ColumnScope columnScope, Composer composer, int idx) {
             if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                MacroHudComponents.renderSection(CombatMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
                HudStat[] hudStats = new HudStat[]{
                   MacroHudComponents.rememberUiValue(CombatMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT),
                   MacroHudComponents.resolveText("Killed", CombatMacroFeature.INSTANCE.getEntry()),
                   MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Combat)
                };
                List list = CollectionsKt.listOf(hudStats);
                hudStats = new HudStat[]{
                   MacroHudComponents.createSessionTime(CombatMacroFeature.INSTANCE.getSessionStats()),
                   MacroHudComponents.resolveTarget(),
                   MacroHudComponents.getState(SkillXpTracker.CombatOption.Combat)
                };
                MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
             } else {
                composer.skipToGroupEnd();
             }

             return Unit.INSTANCE;
          }
       }
    }
}
