package zip.nebula.client.feature.hunting;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.Arrays;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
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
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteSegmentProvider;
import zip.nebula.client.feature.miningqol.metaldetector.DivanTreasureNavigator;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpPathConfig;
import zip.nebula.client.util.pathfinding.settings.WarpSettings;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.RemoteRouteFetcher;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.mixins.world.MixinShulker;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
public final class HideonShardFeature extends SkyblockMacroBase implements FeatureBase {
   public static final HideonShardFeature INSTANCE = new HideonShardFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(HideonShardFeature.class, "shardType", "getShardType()I", 0),
         new PropertyReference1Impl(HideonShardFeature.class, "showHud", "getShowHud()Z", 0),
         new PropertyReference1Impl(HideonShardFeature.class, "fixShulkerHeight", "getFixShulkerHeight()Z", 0),
         new PropertyReference1Impl(HideonShardFeature.class, "waitAction", "getWaitAction()I", 0),
         new PropertyReference1Impl(HideonShardFeature.class, "waitAttempt1", "getWaitAttempt1()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HideonShardFeature.class, "waitAttempt2", "getWaitAttempt2()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HideonShardFeature.class, "waitAttempt3", "getWaitAttempt3()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HideonShardFeature.class, "aimPosition", "getAimPosition()I", 0),
         new PropertyReference1Impl(HideonShardFeature.class, "minBulletDistFromShulker", "getMinBulletDistFromShulker()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HideonShardFeature.class, "swapLobbyOnOutOfMana", "getSwapLobbyOnOutOfMana()Z", 0)
      };
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting component = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle " + INSTANCE.getMacroName(), null, ((kotlin.jvm.functions.Function1) boolVal -> HideonShardFeature.handleHideonShardNow(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final DropdownSetting shardTypeDelegate;
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Hideonleaf Stats", null, ((kotlin.jvm.functions.Function0) HideonShardFeature::shouldHideonShardSafe), null, HideonShardFeature.HideonHudSingletons.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final ToggleSetting fixShulkerHeightSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Fix Shulker Height",
      "Keeps the current shulkerbox at closed block height client-side to reduce server movement corrections.",
      null,
      null,
      24,
      null
   );
   public static final DropdownSetting waitActionDelegate;
   public static final SliderSetting waitAttempt1Setting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      200.0,
      "Attempt #1 Wait Time",
      "Milliseconds to wait before retreating.",
      50,
      2000,
      0,
      null,
      ((kotlin.jvm.functions.Function0) HideonShardFeature::shouldHideonShardDirect),
      null,
      320,
      null
   );
   public static final SliderSetting waitAttempt2Setting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      250.0,
      "Attempt #2 Wait Time",
      "Milliseconds to wait before retreating.",
      50,
      2000,
      0,
      null,
      ((kotlin.jvm.functions.Function0) HideonShardFeature::shouldHideonShardNow),
      null,
      320,
      null
   );
   public static final SliderSetting waitAttempt3Setting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      300.0,
      "Attempt #3 Wait Time",
      "Milliseconds to wait before retreating.",
      50,
      2000,
      0,
      null,
      ((kotlin.jvm.functions.Function0) HideonShardFeature::shouldHideonShardFast),
      null,
      320,
      null
   );
   public static final DropdownSetting aimPositionDelegate;
   public static final SliderSetting minBulletDistFromShulkerSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      1.0,
      "Minimum Bullet Distance from Shulker",
      "Minimum distance the bullet must travel from the shulker before attempting to reflect it.",
      0.0,
      3.0,
      1,
      null,
      null,
      null,
      448,
      null
   );
   public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE, INSTANCE.getSettingCategory());
   public static final ToggleSetting swapLobbyOnOutOfManaSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Swap Lobby When Out of Mana", null, null, null, 28, null
   );
   public static final MacroStatsTracker.NamedEntry shardsStat = INSTANCE.getSessionStats().getText("Shards");
   public static HideonShardFeature.MacroState macroState = HideonShardFeature.MacroState.SEARCHING;
   public static Shulker shulker;
   public static ShulkerBullet shulkerBullet;
   public static RotationHandle rotationHandle;
   public static Entry entry;
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(160, DurationUnit.MILLISECONDS));
   public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
   public static final InputController.CpsClicker activeComponent = new InputController.CpsClicker(5, 7);
   public static final Set TRACKED_SET = new LinkedHashSet();
   public static final Map ENTRIES_BY_KEY = new LinkedHashMap();
   public static BlockPos targetPos;
   public static int selectedIndex = -1;
   public static int counter;
   public static BlockPos activeTargetPos;
   public static String label;
   public static Map entriesByKey = MapsKt.emptyMap();
   public static List items = CollectionsKt.emptyList();

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
      if (!HuntingAntiStuck.INSTANCE.canHandleLabel(str, this)) {
         MatchResult match = KotlinStringUtils.regexFind(this.resolvePattern(), str);
         if (match != null) {
            Integer parsedInt = StringsKt.toIntOrNull((String)match.getGroupValues().get(1));
            int idx = parsedInt != null ? parsedInt : 1;
            shardsStat.applyDistance((double)idx);
            if (entry != null) {
               Entry entry2 = entry;
               parsedInt = (Integer)ENTRIES_BY_KEY.remove(entry2.getKey());
            }
         } else if (str.startsWith(this.getHideonleaf() + " lost the fight")
            && macroState == HideonShardFeature.MacroState.COMBAT) {
            BlockPos pos = entry != null ? (BlockPos)entry.getKey() : null;
            if (pos != null) {
               Integer intVal = (Integer)ENTRIES_BY_KEY.remove(pos);
            }

            shulker = null;
            entry = null;
            RotationController.INSTANCE.stopIfRunning();
            this.updateHideonShard();
            TRACKED_SET.clear();
            if (pos != null) {
               TRACKED_SET.add(pos);
            }

            this.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
         }
      }
   }

   private int getAimPosition() {
      return ((Number)aimPositionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue();
   }

   private void handleHideonShard(boolean flag) {
      activeTargetPos = null;
      if (flag) {
         counter++;
         if (counter >= items.size()) {
            NebulaChatLogger.logText(this.getMacroName(), "No " + this.getHideonleaf() + " found, swapping lobby");
            SkyblockMacroBase.swapLobbyWithDefaults(this, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
            return;
         }
      }

      selectedIndex = (selectedIndex + 1) % items.size();
   }

   private int getWaitAction() {
      return ((Number)waitActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
   }

   private boolean getFixShulkerHeight() {
      return (Boolean)fixShulkerHeightSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final Unit handleText(String str) {
      if (HuntingAntiStuck.INSTANCE.isNotEnough(str, INSTANCE)) {
         return Unit.INSTANCE;
      } else {
         handleHideonShardFeature(INSTANCE, false, 1, null);
         HuntingAntiStuck.INSTANCE.updateState();
         return Unit.INSTANCE;
      }
   }

   public static final boolean computePosition(Vec3 vec, Vec3 vec2, ShulkerBullet shulkerBullet2) {
      return vec.distanceTo(vec2) >= vec.distanceTo(shulkerBullet2.position());
   }

   private void updateHideonShard() {
      if (rotationHandle != null) {
         rotationHandle.processTarget();
      }

      rotationHandle = null;
   }

   @Override
   public void resetTransientState() {
      HuntingAntiStuck.INSTANCE.resetState();
      this.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
      shulker = null;
      shulkerBullet = null;
      entry = null;
      TRACKED_SET.clear();
      ENTRIES_BY_KEY.clear();
      selectedIndex = -1;
      counter = 0;
      activeTargetPos = null;
      targetPos = null;
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      this.updateHideonShard();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return AreaRequirement.COMPANION.ofIsland(this.resolveComponent());
   }

   @Subscribe
   public final void onEnd(ClientTickEvent.End end) {
      this.updateHideonShardDirect();
   }

   private Number getMinBulletDistFromShulker() {
      return (Number)minBulletDistFromShulkerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }


   private boolean shouldHideonShard() {
      String[] strs = new String[]{"FISHING_NET"};
      Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
      Unit unit;
      if (intVal != null) {
         int idx = intVal.intValue();
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "hideonshard-fishingnet", null, 4, null);
         unit = Unit.INSTANCE;
      } else {
         unit = null;
      }

      return unit != null;
   }

   public static final boolean shouldHideonShardNow() {
      return INSTANCE.getWaitAction() != 0;
   }

   public static final Unit handleTextNow(String str) {
      INSTANCE.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
      HuntingAntiStuck.INSTANCE.updateState();
      return Unit.INSTANCE;
   }


   @Override
   public void onDisable() {
      this.resetTransientState();
      RemoteRouteFetcher.INSTANCE.cacheRoutePayload(this.resolveHideonShard(), label);
      label = null;
      entriesByKey = MapsKt.emptyMap();
      items = CollectionsKt.emptyList();
   }

   public static void handleHideonShardFeature(HideonShardFeature hideonShardFeature, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      hideonShardFeature.handleHideonShard(flag);
   }



   @Override
   public void clearRuntimeState() {
      shulker = null;
      entry = null;
   }

   public final String getText() {
      return switch (macroState) {
         case SEARCHING -> "Searching";
         case APPROACHING -> "Approaching";
         case WAITING -> "Waiting";
         case RETREATING -> "Retreating";
         case COMBAT -> "Combat";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final boolean computeLocalPlayer(LocalPlayer player, ShulkerBullet shulkerBullet2) {
      return !shulkerBullet2.isRemoved() && (double)player.distanceTo(shulkerBullet2) < 5.0;
   }

   public static final boolean canShulker(Shulker shulker2) {
      return shulker2.isAlive();
   }

   private Number getWaitAttempt2() {
      return (Number)waitAttempt2Setting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final Unit handleHideonShardNow(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   private final void executeHideonShardNative(String str) {
      Object decoded;
      try {
         decoded = KotlinResultUtils.of(
            NebulaRuntime.getJSON().decodeFromString(HideonShardFeature.SerializedAnchorList.COMPANION.getSerializer(), str)
         );
      } catch (Throwable throwable) {
         decoded = KotlinResultUtils.of(kotlin.ResultKt.createFailure(throwable));
      }
      if (!KotlinResultUtils.isFailure(decoded)) {
         HideonShardFeature.SerializedAnchorList anchorList = (HideonShardFeature.SerializedAnchorList)decoded;
         if (!anchorList.getSearch().isEmpty()) {
            label = str;
            Iterable spots = anchorList.getSpots();
            int mapCap = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(spots, 10)), 16);
            Map spotMap = new LinkedHashMap(mapCap);
            for (Object spotObj : spots) {
               List coords = (List)spotObj;
               BlockPos keyPos = new BlockPos(
                  ((Number)coords.get(0)).intValue(),
                  ((Number)coords.get(1)).intValue(),
                  ((Number)coords.get(2)).intValue()
               );
               BlockPos retreatPos = new BlockPos(
                  ((Number)coords.get(3)).intValue(),
                  ((Number)coords.get(4)).intValue(),
                  ((Number)coords.get(5)).intValue()
               );
               spotMap.put(keyPos, retreatPos);
            }
            entriesByKey = spotMap;
            Iterable searchSpots = anchorList.getSearch();
            List searchList = new ArrayList(CollectionsKt.collectionSizeOrDefault(searchSpots, 10));
            for (Object searchObj : searchSpots) {
               List coords = (List)searchObj;
               searchList.add(
                  new BlockPos(
                     ((Number)coords.get(0)).intValue(),
                     ((Number)coords.get(1)).intValue(),
                     ((Number)coords.get(2)).intValue()
                  )
               );
            }
            items = searchList;
         }
      }
   }

   public final String getHideonleaf() {
      return this.getShardType() == 0 ? "Hideonleaf" : "Hideonsun";
   }

   private int getShardType() {
      return ((Number)shardTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   @Override
   public void onReturned() {
      this.resetTransientState();
   }

   public static final Unit handleTextSafe(String str) {
      INSTANCE.executeHideonShardNative(str);
      if (label == null) {
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      }

      return Unit.INSTANCE;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return component;
   }

   private final void executeHideonShardNative(Entry entry2, boolean flag) {
      NebulaChatLogger.logText(this.getMacroName(), "Approaching");
      if (!flag && this.getTravelConfig().isState() && !Objects.equals(targetPos, entry2.getKey()) && this.checkHideonShardNative((BlockPos)entry2.getKey())) {
         return;
      }
      PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
         null,
         ((kotlin.jvm.functions.Function1) str -> HideonShardFeature.handleNoWalk(flag, entry2, (String)str)),
         null,
         0.0,
         null,
         null,
         0.0,
         false,
         0L,
         null,
         null,
         null,
         null,
         null,
         HuntingAntiStuck.INSTANCE.resolveContextForEnabled(this.getSwapLobbyOnOutOfMana()),
         null,
         !flag,
         49149,
         null
      );
      SpatialTarget target = SpatialTargetFactory.fromBlockPos((BlockPos)entry2.getKey());
      if (flag) {
         PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, target, null, settings, null, 10, null);
      } else {
         PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, target, this.getTravelConfig(), settings, null, 8, null);
      }
   }

   public static final void updateHideonShardNow() {
      INSTANCE.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
   }

   @Override
   public boolean onEnable() {
      this.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
      timeoutTimer.setBaseDuration(DurationKt.toDuration(160, DurationUnit.MILLISECONDS));
      LocalPlayer player = MinecraftAccessor.getPlayer();
      ItemStack headItem = player != null ? player.getItemBySlot(EquipmentSlot.HEAD) : null;
      if (!Objects.equals(headItem != null ? SkyBlockItemUtils.resolveText(headItem) : null, "COW_HEAD")) {
         NebulaChatLogger.processTextPrimary(
            this.getMacroName(), "It's recommended to wear a Cow Head as your helmet to prevent levitation from shulker bullets."
         );
      }
      if (!this.shouldHideonShard()) {
         NebulaChatLogger.processTextPrimary(this.getMacroName(), "It's recommended to use a Fishing Net to catch bullets more easily.");
      }
      String cached = RemoteRouteFetcher.INSTANCE.getCachedRoute(this.resolveHideonShard());
      if (cached != null) {
         this.executeHideonShardNative(cached);
      }
      return true;
   }

   public static final void updateHideonShardSafe() {
      timeoutTimer.setBaseDuration(DurationKt.toDuration(2, DurationUnit.SECONDS));
      timeoutTimer.reset();
      INSTANCE.handleMacroState(HideonShardFeature.MacroState.COMBAT);
   }

   public static final boolean shouldHideonShardSafe() {
      return INSTANCE.getShowHud();
   }

   @Override
   public NamedSettingOption getTargetLocation() {
      return this.getShardType() == 0
         ? new IslandRoute(
            "Default",
            SkyBlockProfileTracker.Stage.GALATEA,
            CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-548, 108, -23), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS)))
         )
         : new IslandRoute(
            "Default",
            SkyBlockProfileTracker.Stage.TORRHUS_CANYON,
            CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-720, 93, 141), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS)))
         );
   }

   public static final boolean shouldHideonShardDirect() {
      return INSTANCE.getWaitAction() != 0;
   }

   private void handleMacroState(HideonShardFeature.MacroState macroState2) {
      NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
      macroState = macroState2;
   }


   @Override
   public void onSchedulerBreakStart() {
      this.resetTransientState();
   }

   public static final Integer dispatchComposeContent(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   private void updateHideonShardDirect() {
      if (this.getFixShulkerHeight()) {
         if (shulker != null) {
            Shulker shulker2 = shulker;
            shulker2.setBoundingBox(new AABB(shulker2.getX() - 0.5, shulker2.getY(), shulker2.getZ() - 0.5, shulker2.getX() + 0.5, shulker2.getY() + 1.0, shulker2.getZ() + 0.5));
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   private Number getWaitAttempt3() {
      return (Number)waitAttempt3Setting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private static final void updateHideonShardFast() {
      INSTANCE.shouldHideonShard();
   }

   private static final Unit handleBlockPos(BlockPos pos, String str) {
      INSTANCE.shouldHideonShard();
      if (INSTANCE.getSwapLobbyOnOutOfMana() && HuntingAntiStuck.INSTANCE.isNotEnough(str, INSTANCE)) {
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.logText(INSTANCE.getMacroName(), "Etherwarp failed to " + pos + " (" + str + "), going on with a trip");
         if (!Objects.equals(str, "Not enough mana")) {
            HuntingAntiStuck.INSTANCE.updateState();
         }

         return Unit.INSTANCE;
      }
   }

   public HideonShardFeature() {
      super("Hideon Shard", HuntingModule.INSTANCE, null, 0L, 12, null);
   }

   static {
FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Hideonleaf (Galatea)", "Hideonsun (Torrhus Canyon)"};
      shardTypeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Shard Type", null, strs, null, null, 52, null);
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Wait Specific Time", "Wait Until Shulker Is Open"};
      waitActionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Wait Action", null, strs2, null, null, 52, null);
      featureBase = INSTANCE;
      String[] strs3 = new String[]{"Aim at bullets", "Aim at shulkerbox", "Aim above shulkerbox"};
      aimPositionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Aim Position", null, strs3, null, null, 52, null);
   }

@Override
   public MacroTravelSettings getTravelConfig() {
      return travelController;
   }

   private static final Unit handleNoWalk(boolean flag, Entry entry2, String str) {
      if (flag) {
         NebulaChatLogger.logText(INSTANCE.getMacroName(), "No walk to " + entry2.getKey() + " (" + str + "), approaching with the Travel Modes");
         INSTANCE.executeHideonShardNative(entry2, false);
         return Unit.INSTANCE;
      } else if (HuntingAntiStuck.INSTANCE.isNotEnough(str, INSTANCE)) {
         return Unit.INSTANCE;
      } else {
         TRACKED_SET.add(entry2.getKey());
         entry = null;
         INSTANCE.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
         HuntingAntiStuck.INSTANCE.updateState();
         return Unit.INSTANCE;
      }
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      Entry entry2 = entry;
      if (entry2 != null) {
         AABB bounds = new AABB((BlockPos)entry2.getKey());
         Color color = ColorUtil.withAlpha(Color.MAGENTA, 50);
         Color color2 = ColorUtil.withAlpha(Color.MAGENTA, 120);
         WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds, color, color2, 0.0, false, false, 8, null);
      }

      if (shulkerBullet != null) {
         ShulkerBullet shulkerBullet2 = shulkerBullet;
         if (!shulkerBullet2.isRemoved()) {
            AABB bounds2 = MobHeadTextureUtil.resolveBoundsForEntity(shulkerBullet2, render3DEvent.getTickDelta());
            Color color3 = ColorUtil.withAlpha(Color.RED, 50);
            Color color4 = ColorUtil.withAlpha(Color.RED, 120);
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds2, color3, color4, 0.0, false, false, 8, null);
         }
      }
   }

   public final MacroStatsTracker.NamedEntry getShardsStat() {
      return shardsStat;
   }

   public static final boolean shouldHideonShardFast() {
      return INSTANCE.getWaitAction() != 0;
   }

   public static void handleHideonShardFeature(HideonShardFeature hideonShardFeature, Entry entry2, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = hideonShardFeature.canEntry(entry2);
      }

      hideonShardFeature.executeHideonShardNative(entry2, flag);
   }

   private Number getWaitAttempt1() {
      return (Number)waitAttempt1Setting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final void updateHideonShardCached() {
      handleHideonShardFeature(INSTANCE, false, 1, null);
   }

   private SkyBlockProfileTracker.Stage resolveComponent() {
      return this.getShardType() == 0 ? SkyBlockProfileTracker.Stage.GALATEA : SkyBlockProfileTracker.Stage.TORRHUS_CANYON;
   }

   public static final Unit collectEntry(Entry entry2, String str) {
      TRACKED_SET.add(entry2.getKey());
      entry = null;
      INSTANCE.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
      HuntingAntiStuck.INSTANCE.updateState();
      return Unit.INSTANCE;
   }

   private Regex resolvePattern() {
      return new Regex("You caught (?:a|x(\\d+)) " + this.getHideonleaf() + " Shards?!");
   }

   @Subscribe(
      priority = -25
   )
   public final void onStart(ClientTickEvent.Start start) {
      boolean flag = false;
      boolean matched = false;
      if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      } else if (SkyBlockProfileTracker.INSTANCE.getEntry() == this.resolveComponent() && SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
         if (label == null) {
            RemoteRouteFetcher.INSTANCE
               .fetchRouteAsync(this.resolveHideonShard(), ((kotlin.jvm.functions.Function1) str -> HideonShardFeature.handleTextSafe((java.lang.String) str)));
         } else {
            this.updateHideonShardDirect();
            Object player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = ((LocalPlayer) player);
               if (!HuntingAntiStuck.INSTANCE.isReady()) {
                  switch (macroState) {
                     case SEARCHING:
                        Sequence sequence = MobHeadTextureUtil.getSequence();
                        int idx = 0;
                        Sequence sequence2 = SequencesKt.filter(
                           SequencesKt.filter(sequence, HideonShardFeature.ShulkerFilter.INSTANCE), ((kotlin.jvm.functions.Function1) shulker -> HideonShardFeature.canShulker((Shulker) shulker))
                        );
                        Iterable entries = entriesByKey.entrySet();
                        int index = 0;
                        Collection list = new ArrayList();
                        int index2 = 0;

                        for (Object item : entries) {
                           label482: {
                              Entry entry2 = (Entry)item;
                              BlockPos key = (BlockPos)entry2.getKey();
                              if (!TRACKED_SET.contains(key)) {

                                 label478: {
                                    for (Object item2 : KotlinResultUtils.iterable(sequence2)) {
                                       Shulker shulker2 = (Shulker)item2;
                                       if (shulker2.blockPosition().distSqr(key) <= 4.0) {
                                          flag = true;
                                          break label478;
                                       }
                                    }

                                    flag = false;
                                 }

                                 if (flag) {
                                    matched = true;
                                    break label482;
                                 }
                              }

                              matched = false;
                           }

                           if (matched) {
                              list.add(item);
                           }
                        }

                        Iterable iterable = (List)list;
                        index = 0;
                        Iterator it = iterable.iterator();
                        if (!it.hasNext()) {
                           player = null;
                        } else {
                           Object obj = it.next();
                           if (!it.hasNext()) {
                              player = obj;
                           } else {
                              Entry entry3 = (Entry)obj;
                              BlockPos key2 = (BlockPos)entry3.getKey();
                              Comparable comparable = player2.distanceToSqr(WorldUtils.centerOf(key2));

                              do {
                                 Object item4 = it.next();
                                 Entry entry4 = (Entry)item4;
                                 BlockPos key3 = (BlockPos)entry4.getKey();
                                 Comparable comparable2 = player2.distanceToSqr(WorldUtils.centerOf(key3));
                                 if (comparable.compareTo(comparable2) > 0) {
                                    obj = item4;
                                    comparable = comparable2;
                                 }
                              } while (it.hasNext());

                              player = obj;
                           }
                        }

                        Entry entry5 = (Entry)player;
                        if (entry5 == null) {
                           if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                              return;
                           }

                           idx = items.size();
                           index = selectedIndex;
                           if (!(0 <= index) || (index >= idx)) {
                              Iterable indices = CollectionsKt.getIndices(items);
                              Iterator it2 = indices.iterator();
                              if (!it2.hasNext()) {
                                 player = null;
                              } else {
                                 Object item5 = it2.next();
                                 if (!it2.hasNext()) {
                                    player = item5;
                                 } else {
                                    int index3 = ((Number)item5).intValue();
                                    double value = ((BlockPos)items.get(index3)).distToCenterSqr(player2.position());

                                    do {
                                       Object item6 = it2.next();
                                       int index4 = ((Number)item6).intValue();
                                       double value2 = ((BlockPos)items.get(index4)).distToCenterSqr(player2.position());
                                       if (Double.compare(value, value2) > 0) {
                                          item5 = item6;
                                          value = value2;
                                       }
                                    } while (it2.hasNext());

                                    player = item5;
                                 }
                              }

                              selectedIndex = (java.lang.Integer)(player) != null ? (java.lang.Integer)(player) : 0;
                              NebulaChatLogger.logText(this.getMacroName(), "Searching for " + this.getHideonleaf());
                           }

                           if (activeTargetPos == null) {
                              BlockPos pos = (BlockPos)items.get(selectedIndex);
                              int index5 = pos.getX() - 10;
                              int index6 = pos.getX() + 10;
                              index2 = pos.getY() - 3;
                              int index7 = pos.getY() + 5;
                              int index8 = pos.getZ() - 10;
                              int index9 = pos.getZ() + 10;
                              List list2 = new ArrayList();
                              int index10 = index5;
                              int index11 = index2;
                              int index12 = index8;
                              int index13 = index6;
                              int index14 = index7;
                              int index15 = index9;
                              CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                              BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index10, index11, index12, index13, index14, index15, mutableBlockEntry -> {
                                  BlockState blockState = mutableBlockEntry.state;
                                  BlockPos pos2 = mutableBlockEntry.pos;
                                  if (blockState.isRedstoneConductor(MinecraftAccessor.getLevel(), pos2)
                                     && blockState.isCollisionShapeFullBlock(MinecraftAccessor.getLevel(), pos2)
                                     && !blockState.is(BlockTags.LEAVES)
                                     && !blockState.is(BlockTags.LOGS)
                                     && WorldUtils.getBlockStateOrCached(pos2.above()).isAir()
                                     && WorldUtils.getBlockStateOrCached(pos2.above(2)).isAir()
                                     && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos2)) {
                                     list2.add(mutableBlockEntry.toImmutablePos());
                                  }
                              });

                              BlockPos pos3 = (BlockPos)CollectionsKt.randomOrNull(list2, Random.Default);
                              if (pos3 == null) {
                                 this.handleHideonShard(false);
                                 return;
                              }

                              activeTargetPos = pos3;
                           }

                           if (activeTargetPos == null) {
                              return;
                           }

                           BlockPos pos4 = activeTargetPos;
                           if (pos4.distToCenterSqr(player2.position()) < 100.0) {
                              handleHideonShardFeature(this, false, 1, null);
                              return;
                           }

                           SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos4);
                           MacroTravelSettings travelConfig2 = this.getTravelConfig();
                           PathfindingEngine.FallbackAction fallbackAction = HuntingAntiStuck.INSTANCE.resolveContextForEnabled(this.getSwapLobbyOnOutOfMana());
                           Runnable task = HideonShardFeature::updateHideonShardCached;
                           PathfindingEngine.handlePathfindingEngineExtra(
                              PathfindingEngine.INSTANCE,
                              spatialTarget,
                              travelConfig2,
                              new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> HideonShardFeature.handleText((java.lang.String) str)), fallbackAction),
                              null,
                              8,
                              null
                           );
                           return;
                        }

                        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                           PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                        }

                        boolean matched2 = false;

                        label454: {
                           for (Object item3 : KotlinResultUtils.iterable(sequence2)) {
                              Shulker shulker3 = (Shulker)item3;
                              if (shulker3.blockPosition().distSqr((Vec3i)entry5.getKey()) <= 4.0) {
                                 player = item3;
                                 break label454;
                              }
                           }

                           player = null;
                        }

                        Object shulker4 = (player);
                        if ((Shulker)(player) == null) {
                           return;
                        }

                        shulker = ((Shulker) shulker4);
                        entry = entry5;
                        selectedIndex = -1;
                        counter = 0;
                        activeTargetPos = null;
                        this.handleMacroState(HideonShardFeature.MacroState.APPROACHING);
                        handleHideonShardFeature(this, entry5, false, 2, null);
                        break;
                     case APPROACHING:
                        if (entry == null) {
                           this.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
                           return;
                        }

                        Entry entry6 = entry;
                        if (PathfindingEngine.INSTANCE.hasPathfindingEngineFast()) {
                           Shulker shulker5 = shulker;
                           if (shulker5 != null && (double)player2.distanceTo(shulker5) < 5.0) {
                              PathfindingEngine.INSTANCE.updatePathfindingEngineSafe();
                              this.shouldHideonShard();
                              NebulaChatLogger.logText(this.getMacroName(), "Shulker within 5 blocks, cancelling etherwarp");
                           }

                           return;
                        }

                        if (player2.blockPosition().getX() == ((BlockPos)entry6.getKey()).getX()
                           && player2.blockPosition().getZ() == ((BlockPos)entry6.getKey()).getZ()
                           && Math.abs(player2.blockPosition().getY() - ((BlockPos)entry6.getKey()).getY()) <= 2) {
                           MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                           timeoutTimer.reset();
                           activeTimeoutTimer.reset();
                           Integer intVal = (Integer)ENTRIES_BY_KEY.get(entry6.getKey());
                           int index16 = intVal != null ? intVal : 0;
                           CooldownTimer cooldownTimer = timeoutTimer;
                           long val;
                           if (this.getWaitAction() == 1) {
                              val = DurationKt.toDuration(0, DurationUnit.MILLISECONDS);
                           } else {
                              val = DurationKt.toDuration((switch (index16) {
                                 case 0 -> this.getWaitAttempt1();
                                 case 1 -> this.getWaitAttempt2();
                                 default -> this.getWaitAttempt3();
                              }).doubleValue(), DurationUnit.MILLISECONDS);
                           }

                           cooldownTimer.setBaseDuration(val);
                           this.handleMacroState(HideonShardFeature.MacroState.WAITING);
                           return;
                        }

                        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                           MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                           handleHideonShardFeature(this, entry6, false, 2, null);
                           return;
                        }
                        break;
                     case WAITING:
                        if (entry == null) {
                           this.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
                           return;
                        }

                        Entry entry7 = entry;
                        Integer intVal2 = (Integer)ENTRIES_BY_KEY.get(entry7.getKey());
                        if ((intVal2 != null ? intVal2 : 0) >= 3) {
                           PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                           NebulaChatLogger.logText(this.getMacroName(), "Too many retreat attempts, ignoring " + entry7.getKey());
                           TRACKED_SET.add(entry7.getKey());
                           entry = null;
                           PathfindingEngine.handlePathfindingEngineAlt(
                              PathfindingEngine.INSTANCE,
                              SpatialTargetFactory.fromVec3(WorldUtils.centerOf((BlockPos)entry7.getValue())),
                              null,
                              new PathfindingEngine.Settings(((Runnable) HideonShardFeature::updateHideonShardNow), ((kotlin.jvm.functions.Function1) str -> HideonShardFeature.handleTextNow((java.lang.String) str))),
                              null,
                              10,
                              null
                           );
                           this.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
                           return;
                        }

                        if (!(shulker != null) || (!shulker.isAlive())) {
                           this.clearRuntimeState();
                           this.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
                           return;
                        }

                        if (player2.getDeltaMovement().distanceTo(Vec3.ZERO) > 0.1
                           && (
                              player2.blockPosition().getX() != ((BlockPos)entry7.getKey()).getX()
                                 || player2.blockPosition().getZ() != ((BlockPos)entry7.getKey()).getZ()
                                 || Math.abs(player2.blockPosition().getY() - ((BlockPos)entry7.getKey()).getY()) > 2
                           )) {
                           timeoutTimer.reset();
                           return;
                        }

                        if (this.getWaitAction() == 1) {
                           Shulker shulker6 = shulker;
                           if ((
                                 (shulker6 instanceof MixinShulker) && ((shulker6 instanceof MixinShulker ? (MixinShulker)shulker6 : null).nebulaClient$isClosed())
                              )
                              && !CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null)) {
                              return;
                           }
                        } else if (!CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                           return;
                        }

                        int index17 = ((Number)ENTRIES_BY_KEY.merge(entry7.getKey(), 1, ((java.util.function.BiFunction) (arg, obj5) -> HideonShardFeature.dispatchComposeContent(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj5))))
                           .intValue();
                        this.handleMacroState(HideonShardFeature.MacroState.RETREATING);
                        NebulaChatLogger.logText(this.getMacroName(), "Retreating (attempt #" + index17 + ")");
                        PathfindingEngine pathfindingEngine = PathfindingEngine.INSTANCE;
                        SpatialTarget spatialTarget2 = SpatialTargetFactory.fromBlockPos((BlockPos)entry7.getValue());
                        Vec3 vec = shulker != null ? shulker.getEyePosition() : null;
                        Runnable task2 = HideonShardFeature::updateHideonShardSafe;
                        PathfindingEngine.handlePathfindingEngineAlt(
                           pathfindingEngine,
                           spatialTarget2,
                           null,
                           new PathfindingEngine.Settings(task2, ((kotlin.jvm.functions.Function1) str -> HideonShardFeature.collectEntry(entry7, (java.lang.String) str)), vec),
                           null,
                           10,
                           null
                        );
                        break;
                     case RETREATING:
                     default:
                        return;
                     case COMBAT:
                        Shulker shulker7 = shulker;
                        if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)
                           && (shulker7 == null || !shulker7.isAlive() || ((MixinShulker)shulker7).nebulaClient$isClosed())) {
                           NebulaChatLogger.logText(this.getMacroName(), "Shulker is dead or closed, searching...");
                           this.updateHideonShard();
                           shulker = null;
                           this.handleMacroState(HideonShardFeature.MacroState.SEARCHING);
                           return;
                        }

                        Vec3 eyePosition = player2.getEyePosition();
                        if (shulker7 != null) {
                           Vec3 eyePosition2 = shulker7.getEyePosition();
                           if (eyePosition2 != null) {
                              Vec3 vec2 = eyePosition2;
                              Sequence sequence3 = MobHeadTextureUtil.getSequence();
                              sequence3 = SequencesKt.filter(
                                 SequencesKt.filter(SequencesKt.filter(sequence3, HideonShardFeature.ShulkerBulletFilter.INSTANCE), ((kotlin.jvm.functions.Function1) shulkerBullet -> HideonShardFeature.computeLocalPlayer(player2, (ShulkerBullet) shulkerBullet))),
                                 ((kotlin.jvm.functions.Function1) shulkerBullet -> HideonShardFeature.computePosition(eyePosition, vec2, (ShulkerBullet) shulkerBullet))
                              );
                              Iterator it3 = sequence3.iterator();
                              if (!it3.hasNext()) {
                                 player = null;
                              } else {
                                 Object item7 = it3.next();
                                 if (!it3.hasNext()) {
                                    player = item7;
                                 } else {
                                    ShulkerBullet shulkerBullet2 = (ShulkerBullet)item7;
                                    float distance = player2.distanceTo(shulkerBullet2);

                                    do {
                                       Object item8 = it3.next();
                                       ShulkerBullet shulkerBullet3 = (ShulkerBullet)item8;
                                       float distance2 = player2.distanceTo(shulkerBullet3);
                                       if (Float.compare(distance, distance2) > 0) {
                                          item7 = item8;
                                          distance = distance2;
                                       }
                                    } while (it3.hasNext());

                                    player = item7;
                                 }
                              }

                              Object shulkerBullet4 = (player);
                              boolean matched3 = shulkerBullet4 != shulkerBullet;
                              shulkerBullet = ((ShulkerBullet) shulkerBullet4);
                              if (shulkerBullet4 == null) {
                                 this.updateHideonShard();
                                 return;
                              }
                              RotationTarget rotationTarget = switch (this.getAimPosition()) {
                                 case 0 -> (RotationTarget)(
                                 new ExactAim(Rotation.Companion.invokeWithDefaultsSecondary(
                                       Rotation.COMPANION,
                                       ((ShulkerBullet) shulkerBullet4).position()
                                          .add(
                                             ((ShulkerBullet) shulkerBullet4).getDeltaMovement().x * (double)2,
                                             ((ShulkerBullet) shulkerBullet4).getDeltaMovement().y * (double)2,
                                             ((ShulkerBullet) shulkerBullet4).getDeltaMovement().z * (double)2
                                          ),
                                       null,
                                       2,
                                       null
                                    ))
                              );
                                 case 1 -> (RotationTarget)(
                                 new EntityAim(shulker7, RangesKt.coerceIn((vec2.y - shulker7.getY()) / (double)shulker7.getBbHeight(), 0.0, 1.0))
                              );
                                 default -> (RotationTarget)(
                                 new ExactAim(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec2.add(0.0, 1.0, 0.0), null, 2, null))
                              );
                              };
                              rotationHandle = RotationController.INSTANCE
                                 .computeRotationHandle(rotationTarget, new AimSettings(0.5), matched3 && this.getAimPosition() == 0);
                              if (vec2.distanceTo(((ShulkerBullet) shulkerBullet4).position()) > this.getMinBulletDistFromShulker().doubleValue()
                                 && MobHeadTextureUtil.matchesEntity(player2, ((ShulkerBullet) shulkerBullet4), 1.0, 5.0, null, 8, null)) {
                                 if (SkyBlockItemUtils.resolveText(player2.getInventory().getSelectedItem()).contains("FISHING_NET")) {
                                    activeComponent.tickRightClick();
                                 } else {
                                    activeComponent.tickLeftClick();
                                 }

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
      }
   }

   private boolean getSwapLobbyOnOutOfMana() {
      return (Boolean)swapLobbyOnOutOfManaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   private boolean canEntry(Entry entry2) {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      return ((BlockPos)entry2.getKey()).distToCenterSqr(vec) < 25.0 || ((BlockPos)entry2.getValue()).distToCenterSqr(vec) < 25.0;
   }

   private long resolveHideonShard() {
      return this.getShardType() == 0 ? 8308119989716223524L : 1083837568800460742L;
   }


   private final boolean checkHideonShardNative(BlockPos pos) {
      BlockPos below = pos.below();
      List<BlockPos> candidates = new ArrayList<>();
      for (Direction dir : Direction.Plane.HORIZONTAL) {
         List<BlockPos> dirPositions = new ArrayList<>(3);
         for (int dy = -1; dy <= 1; dy++) {
            dirPositions.add(below.relative(dir).offset(0, dy, 0));
         }
         CollectionsKt.addAll(candidates, dirPositions);
      }
      List<BlockPos> validTargets = new ArrayList<>();
      for (BlockPos candidate : candidates) {
         if (RaycastUtil.INSTANCE.isValidEtherwarpTarget(candidate)) {
            validTargets.add(candidate);
         }
      }
      if (validTargets.isEmpty()) {
         return false;
      }
      targetPos = pos;
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      DungeonRouteSegmentProvider goal = new DivanTreasureNavigator.DivanChestPathGoal(validTargets);
      EtherwarpPathConfig config = new EtherwarpPathConfig(MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()), 0.0, 0.0, false, 14, null);
      WarpSettings warpSettings = this.getTravelConfig()
         .resolveTargetAlt(
            new WarpSettings(
               null,
               false,
               false,
               ((Runnable) HideonShardFeature::updateHideonShardFast),
               ((kotlin.jvm.functions.Function1) str -> HideonShardFeature.handleBlockPos(below, (String)str)),
               null,
               false,
               0L,
               false,
               null,
               999,
               null
            )
         );
      PathfindingEngine.handlePathfindingEngine(PathfindingEngine.INSTANCE, goal, config, warpSettings, null, 8, null);
      return true;
   }

   

   @Serializable
   public static final class SerializedAnchorList {
      public static final HideonShardFeature.SerializedAnchorList.Companion COMPANION = new HideonShardFeature.SerializedAnchorList.Companion(null);
      public final List spots;
      public final List search;
      @JvmField
      public static final Lazy[] CHILD_SERIALIZERS;

      public final List getSpots() {
         return this.spots;
      }

      public final List getSearch() {
         return this.search;
      }

      @JvmStatic
      public static final void writeSelf(HideonShardFeature.SerializedAnchorList serializedAnchorList, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = CHILD_SERIALIZERS;
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), serializedAnchorList.spots);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), serializedAnchorList.search);
      }

      public SerializedAnchorList(int idx, List spots2, List search2, SerializationConstructorMarker serializationMarker) {
         if (3 != (3 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 3, HideonShardFeature.SerializedAnchorList.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.spots = spots2;
         this.search = search2;
      }

      public static final KSerializer resolveSerializer() {
         return new ArrayListSerializer(new ArrayListSerializer(IntSerializer.INSTANCE));
      }

      public static final KSerializer resolveSerializerNow() {
         return new ArrayListSerializer(new ArrayListSerializer(IntSerializer.INSTANCE));
      }

      public static final Lazy[] getCHILD_SERIALIZERS() {
         return CHILD_SERIALIZERS;
      }

      static {
         Lazy[] lazys = new Lazy[]{
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HideonShardFeature.SerializedAnchorList::resolveSerializer)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HideonShardFeature.SerializedAnchorList::resolveSerializerNow))
         };
         CHILD_SERIALIZERS = lazys;
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer getSerializer() {
            return HideonShardFeature.SerializedAnchorList.Serializer.INSTANCE;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final HideonShardFeature.SerializedAnchorList.Serializer INSTANCE = new HideonShardFeature.SerializedAnchorList.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, HideonShardFeature.SerializedAnchorList serializedAnchorList) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            HideonShardFeature.SerializedAnchorList.writeSelf(serializedAnchorList, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final HideonShardFeature.SerializedAnchorList deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            List list = null;
            List list2 = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] child_serializers = HideonShardFeature.SerializedAnchorList.getCHILD_SERIALIZERS();
            if (compositeDecoder.decodeSequentially()) {
               list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)child_serializers[0].getValue(), list);
               idx |= 1;
               list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)child_serializers[1].getValue(), list2);
               idx |= 2;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)child_serializers[0].getValue(), list);
                        idx |= 1;
                        break;
                     case 1:
                        list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)child_serializers[1].getValue(), list2);
                        idx |= 2;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new HideonShardFeature.SerializedAnchorList(idx, list, list2, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] child_serializers = HideonShardFeature.SerializedAnchorList.getCHILD_SERIALIZERS();
            return new KSerializer[]{(KSerializer)child_serializers[0].getValue(), (KSerializer)child_serializers[1].getValue()};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (HideonShardFeature.SerializedAnchorList)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.hunting.macros.HideonShardMacro.Table", INSTANCE, 2
            );
            pluginGeneratedSerialDescriptor.addElement("spots", false);
            pluginGeneratedSerialDescriptor.addElement("search", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }
   }


   public static enum MacroState {
      SEARCHING,
      APPROACHING,
      WAITING,
      RETREATING,
      COMBAT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class ShulkerFilter implements Function1 {
      public static final HideonShardFeature.ShulkerFilter INSTANCE = new HideonShardFeature.ShulkerFilter();

      public final Boolean canShulkerFilter(Object obj) {
         return obj instanceof Shulker;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canShulkerFilter(obj);
      }
   }

   public static final class ShulkerBulletFilter implements Function1 {
      public static final HideonShardFeature.ShulkerBulletFilter INSTANCE = new HideonShardFeature.ShulkerBulletFilter();

      public final Boolean canBulletFilter(Object obj) {
         return obj instanceof ShulkerBullet;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canBulletFilter(obj);
      }
   }

   public final static class HideonHudSingletons {
      public static final HideonShardFeature.HideonHudSingletons INSTANCE = new HideonShardFeature.HideonHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-126441948, false, ((kotlin.jvm.functions.Function2) (composer, number) -> HideonShardFeature.HideonHudSingletons.renderHideonHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderHideonHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            HideonShardHudOverlay.renderHideonShard(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }

    public static final class HideonShardHudOverlay {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderHideonShard(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(1363817185);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             String str = HideonShardFeature.INSTANCE.getHideonleaf() + " Shard Macro";
             long color = ColorKt.Color(4284270986L);
             String text2 = Objects.equals(HideonShardFeature.INSTANCE.getHideonleaf(), "Hideonleaf") ? "green_shulker_box.png" : "yellow_shulker_box.png";
             String text = HideonShardFeature.INSTANCE.getText();
             String text3 = str;
             String text4 = text2;
             Object obj = null;
             String text5 = text;
             long val = color;
             Object cachedValue = composer2.rememberedValue();
             Object item;
             if (cachedValue == Composer.Companion.getEmpty()) {
                Object item2 = null;
                Function0 action = HideonShardHudOverlay::resolveShardHud;
                text3 = str;
                text4 = text2;
                obj = item2;
                text5 = text;
                val = color;
                composer2.updateRememberedValue(action);
                item = action;
             } else {
                item = cachedValue;
             }

             MacroHudComponents.renderSection(
                text3,
                text4,
                (Painter)obj,
                text5,
                val,
                (Function0)item,
                null,
                0.0F,
                true,
                false,
                HideonShardHudOverlay.HideonShardRateRow.INSTANCE.getComposableContent(),
                composer2,
                100884480,
                6,
                708
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HideonShardHudOverlay.renderHideonShard(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final float resolveShardHud() {
          return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Hunting);
       }

       public static final Unit renderHideonShard(int idx, Composer composer, int changed) {
          renderHideonShard(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public final static class HideonShardRateRow {
          public static final HideonShardHudOverlay.HideonShardRateRow INSTANCE = new HideonShardHudOverlay.HideonShardRateRow();
          public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(-849171136, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> HideonShardHudOverlay.HideonShardRateRow.renderRateRow((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

          public final Function3 getComposableContent() {
             return composableContent;
          }

          @Composable
          @ComposableTarget(
             applier = "androidx.compose.ui.UiComposable"
          )
          public static final Unit renderRateRow(ColumnScope columnScope, Composer composer, int idx) {
             if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                String str = "%,.0f";
                Object[] objs = new Object[]{HideonShardFeature.INSTANCE.getShardsStat().getDistancePrimary()};
                MacroHudComponents.renderSection("Shards / HR", String.format(str, objs), 0L, composer, 6, 4);
                HudStat[] hudStats = new HudStat[3];
                String text = "%,d";
                Object[] objs2 = new Object[]{(int)HideonShardFeature.INSTANCE.getShardsStat().getDistance()};
                hudStats[0] = new HudStat("Shards", String.format(text, objs2));
                hudStats[1] = MacroHudComponents.rememberUiValuePrimary(HideonShardFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
                hudStats[2] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Hunting);
                List list = CollectionsKt.listOf(hudStats);
                HudStat[] hudStats2 = new HudStat[]{
                   MacroHudComponents.createSessionTime(HideonShardFeature.INSTANCE.getSessionStats()),
                   MacroHudComponents.resolveTarget(),
                   MacroHudComponents.getState(SkillXpTracker.CombatOption.Hunting)
                };
                MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
             } else {
                composer.skipToGroupEnd();
             }

             return Unit.INSTANCE;
          }
       }
    }
}
