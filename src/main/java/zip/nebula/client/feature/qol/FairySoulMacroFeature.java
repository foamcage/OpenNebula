package zip.nebula.client.feature.qol;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.FilesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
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
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import kotlinx.serialization.internal.HashMapSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.LinkedHashSetSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.api.MacroTravelTask;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.FairySoulStep;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.RunRouteAction;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.network.http.NativeHttpCacheClient;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.qol.fairysoul.FairySoulAuraFeature;
import zip.nebula.client.feature.qol.fairysoul.FairySoulDataset;
import zip.nebula.client.feature.qol.fairysoul.FairySoulHudRenderer;
import zip.nebula.client.feature.qol.fairysoul.FairySoulNodeCatalog;
import zip.nebula.client.feature.qol.fairysoul.FairySoulSkipReason;
import zip.nebula.client.feature.qol.fairysoul.FairySoulWaypoint;
public final class FairySoulMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final FairySoulMacroFeature INSTANCE = new FairySoulMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(FairySoulMacroFeature.class, "showHud", "getShowHud()Z", 0),
         new PropertyReference1Impl(FairySoulMacroFeature.class, "manaAction", "getManaAction()I", 0),
         new PropertyReference1Impl(FairySoulMacroFeature.class, "manaWait", "getManaWait()Ljava/lang/Number;", 0)
      };
   public static final Role requiredRole = Role.Beta;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleFairySoulMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Fairy Soul Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> FairySoulMacroFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final DropdownSetting manaActionDelegate;
   public static final SliderSetting manaWaitSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 10, "Mana Wait Time", "How long to wait or walk before trying the teleports again.", 1, 60, 0, DurationUnit.SECONDS, null, null, 416, null
   );
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Fairy Soul Stats", null, ((kotlin.jvm.functions.Function0) FairySoulMacroFeature::shouldMacroReadySecondary), null, FairySoulMacroFeature.HudContentHolder.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final MacroTravelSettings travelMode;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);
   public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(90, DurationUnit.SECONDS);
   public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
   public static final long FALLBACK_TIMEOUT_DURATION = DurationKt.toDuration(6, DurationUnit.SECONDS);
   public static final long EXTRA_TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);
   public static final long AUX_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
   public static final long EXTENDED_TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);
   public static final long DEFERRED_TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);
   public static final long PENDING_TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);
   public static final long CACHED_TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);
   public static final long LATEST_TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);
   public static final Map entries;
   public static final Regex FAIRY_SOULS_PATTERN = new Regex("Fairy Souls: (\\d+)/(\\d+)");
   public static final Map secondaryEntries;
   public static FairySoulMacroFeature.Phase entry = FairySoulMacroFeature.Phase.REQUEST;
   public static long timestamp = KotlinStdlib.monotonicMarkNow();
   public static SkyBlockProfileTracker.Stage secondaryEntry;
   public static final ArrayDeque pendingQueue = new ArrayDeque();
   public static FairySoulWaypoint fairySoulWaypoint;
   public static FairySoulMacroFeature.ApproachKind altEntry = FairySoulMacroFeature.ApproachKind.APPROACH;
   public static FairySoulStep fallbackEntry;
   public static int count;
   public static RotationHandle extraEntry;
   public static final HashMap entriesMap = new HashMap();
   public static final HashMap secondaryEntriesMap = new HashMap();
   public static Integer secondaryCount;
   public static int altCount;
   public static boolean active;
   public static final LinkedHashMap altEntriesMap = new LinkedHashMap();
   public static FairySoulDataset fairySoulDataset;
   public static final HashSet trackedSet = new HashSet();
   public static boolean secondaryActive;
   public static final HashSet secondaryTrackedSet = new HashSet();
   public static ValueTimeMark valueTimeMark;
   public static long TIMESTAMP = DEFERRED_TIMEOUT_DURATION;
   public static boolean altActive;
   public static ScreenSyncTracker.NamedEntry auxEntry;
   public static final CooldownTimer PREVIOUS_TIMEOUT_DURATION = new CooldownTimer(
      DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
      null
   );
   public static int fallbackCount;

   public final String getFairySoul() {
      FairySoulWaypoint fairySoulWaypoint2 = fairySoulWaypoint;
      String str;
      if (this.isTravelling()) {
         label54: {
            if (secondaryEntry != null) {
               str = secondaryEntry.getSecondaryText();
               if (str != null) {
                  break label54;
               }
            }

            str = "the next island";
         }

         str = "Warping to " + str;
      } else {
         str = entry == FairySoulMacroFeature.Phase.GUIDE
            ? "Reading the Fairy Souls Guide"
            : (
               entry == FairySoulMacroFeature.Phase.REQUEST
                     || entry == FairySoulMacroFeature.Phase.WAITING
                     || entry == FairySoulMacroFeature.Phase.LIMITED
                  ? "Planning the route"
                  : (
                     entry == FairySoulMacroFeature.Phase.MANA
                        ? "Waiting for mana"
                        : (
                           fairySoulWaypoint2 == null
                              ? "Picking the next soul"
                              : (
                                 entry == FairySoulMacroFeature.Phase.STAGE
                                    ? "Getting to soul #" + fairySoulWaypoint2.getId()
                                    : (
                                       entry != FairySoulMacroFeature.Phase.CLICK && entry != FairySoulMacroFeature.Phase.CONFIRM
                                          ? "Travelling to soul #" + fairySoulWaypoint2.getId()
                                          : "Clicking soul #" + fairySoulWaypoint2.getId()
                                    )
                              )
                        )
                  )
            );
      }

      return str;
   }

   private static final Comparable resolveSecondaryEntries(FairySoulWaypoint fairySoulWaypoint2) {
      return secondaryEntriesMap.containsKey(fairySoulWaypoint2.getId());
   }

   private final void selectIslandSouls(SkyBlockProfileTracker.Stage stage) {
      secondaryEntry = stage;
      entriesMap.clear();
      secondaryEntriesMap.clear();
      secondaryCount = null;
      NebulaChatLogger.processText(this.getMacroName(), "Going to " + stage.getSecondaryText());
      this.updateEntry(invokeWithDefaults(this, stage, null, 2, null), ((Function1) str -> FairySoulMacroFeature.resolveSkipping(stage, (String) str)));
   }

   private final void markSoulCollectedById(int idx) {
      FairySoulWaypoint wp = fairySoulWaypoint;
      FairySoulNodeCatalog stage = (FairySoulNodeCatalog) wp.getStages().get(idx);
      count = idx;
      fallbackEntry = FairySoulStep.COMPANION.createFromConfig(wp, stage);
      if (fallbackEntry == null) {
         NebulaChatLogger.logText(this.getMacroName(), "Soul " + wp.getId() + " has an unknown stage \"" + stage.getName() + "\" or arguments " + stage.getArgs());
         this.equipTravelTool(FairySoulSkipReason.UNREACHABLE);
      } else {
         NebulaChatLogger.logText(this.getMacroName(), "Stage " + (idx + 1) + "/" + wp.getStages().size() + " " + stage.getName() + " started");
         this.updateEntry(FairySoulMacroFeature.Phase.STAGE);
         timestamp = KotlinStdlib.monotonicMarkNow();
      }
   }

   private final void advanceToNextSoul() {
      String island = SkyBlockProfileTracker.INSTANCE.getEntry().getText();
      int speed = ActionBarStatsParser.INSTANCE.getCount();
      int maxMana = ActionBarStatsParser.INSTANCE.getExtendedCount();
      int aotvCost = this.resolveCount(this.shouldTravelMode(), true);
      int etherwarpCost = this.resolveCount(this.shouldTravelModeSecondary(), false);
      boolean hasSuperboom = this.shouldMacroReady();
      int breakingPower = this.resolveCount();
      List completedIslands = CollectionsKt.toList(secondaryTrackedSet);
      Map foundEntries = FairySoulMacroFeature.FoundSoulsStore.INSTANCE.getEntries();
      Map collectedMap = new LinkedHashMap(MapsKt.mapCapacity(foundEntries.size()));
      for (Object item : foundEntries.entrySet()) {
         Entry e = (Entry) item;
         collectedMap.put(e.getKey(), CollectionsKt.toList((Iterable) e.getValue()));
      }
      NativeHttpCacheClient.FairySoulRouteRequest req = new NativeHttpCacheClient.FairySoulRouteRequest(
         island, speed, maxMana, aotvCost, etherwarpCost, hasSuperboom, breakingPower, completedIslands, collectedMap
      );
      if (valueTimeMark == null) {
         valueTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
      }
      this.updateEntry(FairySoulMacroFeature.Phase.WAITING);
      NativeHttpCacheClient.INSTANCE.executeRequestAsync(
         req,
         ((Function2) (status, dataset) -> {
            FairySoulMacroFeature.updateFairySoul(this, ((Number) status).byteValue(), (FairySoulDataset) dataset);
            return Unit.INSTANCE;
         })
      );
   }

   private final void handleNavigationResult(ScreenSyncTracker.NamedEntry namedEntry) {
      List skippedIslands = new ArrayList();
      boolean anyFound = false;
      for (Object item : namedEntry.getLookupMap().values()) {
         ItemStack stack = (ItemStack) item;
         MatchResult matched = null;
         for (Object loreObj : SkyBlockItemUtils.resolveItems(stack)) {
            String line = StringsKt.trim(NebulaRuntime.parseTextSecondary((String) loreObj)).toString();
            MatchResult mr = FAIRY_SOULS_PATTERN.matchEntire(line);
            if (mr != null) {
               matched = mr;
               break;
            }
         }
         if (matched != null) {
            String displayName = StringsKt.trim(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).toString();
            String islandId = (String) secondaryEntries.get(displayName);
            if (islandId != null) {
               anyFound = true;
               if (Objects.equals(matched.getGroupValues().get(1), matched.getGroupValues().get(2))) {
                  secondaryTrackedSet.add(islandId);
                  skippedIslands.add(displayName);
               }
            }
         }
      }
      if (!anyFound) {
         this.updateTextSecondary("no island in the guide");
      } else {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         secondaryActive = true;
         if (!skippedIslands.isEmpty()) {
            String joined = CollectionsKt.joinToString(skippedIslands, ", ", "", "", -1, "...", null);
            NebulaChatLogger.processText(this.getMacroName(), "Skipping " + joined + ", all their fairy souls are found.");
         }
         this.updateEntry(FairySoulMacroFeature.Phase.REQUEST);
      }
   }

   private static final Comparable resolveSecondaryCount(FairySoulWaypoint fairySoulWaypoint2) {
      return secondaryCount == null || fairySoulWaypoint2.getId() != secondaryCount;
   }

   private void updateAltCount() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      altCount = CollectionsKt.any(player.level().getBlockCollisions(player, player.getBoundingBox().deflate(1.0E-7))) ? altCount + 1 : 0;
      if (altCount >= 20) {
         altCount = 0;
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         NebulaChatLogger.logText(this.getMacroName(), "Stuck in a block at " + player.blockPosition().toShortString());
         this.updateEntry(FairySoulMacroFeature.Phase.SPAWN);
      } else if (active
         && KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(timestamp), DurationKt.toDuration(this.getManaWait().doubleValue(), DurationUnit.SECONDS))
            > 0) {
         active = false;
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         this.updateEntry(FairySoulMacroFeature.Phase.GO);
      } else {
         FairySoulWaypoint fairySoulWaypoint2 = fairySoulWaypoint;
         if ((fairySoulWaypoint2.getStages().isEmpty() || altEntry != FairySoulMacroFeature.ApproachKind.APPROACH) && (player.onGround() || player.isInLiquid())) {
            ArmorStand armorStand = this.resolveArmorStand(fairySoulWaypoint2);
            boolean flag;
            if (armorStand == null) {
               flag = false;
            } else {
               ArmorStand armorStand2 = armorStand;
               flag = player.isWithinEntityInteractionRange(armorStand2, 0.0) && player.hasLineOfSight(armorStand2);
            }

            if (flag) {
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               this.updateEntry(FairySoulMacroFeature.Phase.ARRIVED);
               return;
            }
         }

         if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(timestamp), ALT_TIMEOUT_DURATION)
            >= 0) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            if (applyWithDefaults(this, "the travel took over " + KotlinStdlib.durationToString(ALT_TIMEOUT_DURATION), null, 2, null)) {
               this.updateEntry(FairySoulMacroFeature.Phase.GO);
            }
         }
      }
   }

   private boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private final boolean canReachSoulWaypoint(FairySoulWaypoint fairySoulWaypoint2) {
      String req = fairySoulWaypoint2.getRequires();
      if (Objects.equals(req, "aotv")) {
         return this.shouldTravelMode();
      } else if (Objects.equals(req, "etherwarp")) {
         return this.shouldTravelModeSecondary();
      } else {
         return true;
      }
   }

   private boolean canHandleFairySoul(FairySoulWaypoint fairySoulWaypoint2) {
      return !Objects.equals(fairySoulWaypoint2.getRequires(), "none") && !Objects.equals(fairySoulWaypoint2.getRequires(), "parkour") && !this.shouldParkour(fairySoulWaypoint2);
   }

   private final void tickSoulTravel() {
      FairySoulWaypoint next = (FairySoulWaypoint) pendingQueue.removeFirstOrNull();
      if (next == null) {
         this.updateEntry(FairySoulMacroFeature.Phase.REQUEST);
      } else {
         fairySoulWaypoint = next;
         altEntry = FairySoulMacroFeature.ApproachKind.APPROACH;
         this.resetSoulNavigation();
      }
   }

   private boolean shouldParkour(FairySoulWaypoint fairySoulWaypoint2) {
      return Objects.equals(fairySoulWaypoint2.getRequires(), "parkour")
         || fairySoulWaypoint2.isParkourAlso() && !this.canReachSoulWaypoint(fairySoulWaypoint2);
   }

   @Override
   public void onFullPause() {
      if (fallbackEntry != null) {
         fallbackEntry.cancelStep();
      }
      fallbackEntry = null;
      if (extraEntry != null) {
         extraEntry.processTarget();
      }
      extraEntry = null;
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      if (entry == FairySoulMacroFeature.Phase.GUIDE) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      }
      valueTimeMark = null;
      FairySoulMacroFeature.Phase nextPhase;
      switch (FairySoulMacroFeature.EntryAlt.stateIndices[entry.ordinal()]) {
         case 1:
         case 2:
         case 3:
            nextPhase = FairySoulMacroFeature.Phase.REQUEST;
            break;
         case 4:
            nextPhase = FairySoulMacroFeature.Phase.GO;
            break;
         case 5:
         case 6:
            if (altEntry == FairySoulMacroFeature.ApproachKind.APPROACH && fairySoulWaypoint != null && !fairySoulWaypoint.getStages().isEmpty()) {
               nextPhase = FairySoulMacroFeature.Phase.STAGE;
            } else {
               nextPhase = FairySoulMacroFeature.Phase.ARRIVED;
            }
            break;
         default:
            nextPhase = entry;
            break;
      }
      this.updateEntry(nextPhase);
   }

   private void updateSoulMacro() {
      if (!SkyBlockProfileTracker.INSTANCE.isFallbackActive() || !FairySoulMacroFeature.FoundSoulsStore.INSTANCE.isStoreReady()) {
         if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(timestamp), EXTENDED_TIMEOUT_DURATION)
            > 0) {
            this.updateText("Couldn't tell the SkyBlock profile, which the found souls are kept for.");
         }
      } else if (!secondaryActive && !altActive) {
         auxEntry = null;
         this.updateEntry(FairySoulMacroFeature.Phase.GUIDE);
         NebulaChatLogger.valueWithDefaults("/sbmenu", false, 2, null);
      } else {
         FairySoulDataset fairySoulDataset2 = fairySoulDataset;
         if (fairySoulDataset2 != null) {
            FairySoulDataset fairySoulDataset3 = Objects.equals(fairySoulDataset2.getIsland(), SkyBlockProfileTracker.INSTANCE.getEntry().getText()) ? fairySoulDataset2 : null;
            if (fairySoulDataset3 != null) {
               INSTANCE.loadSoulDataset(fairySoulDataset3);
               return;
            }
         }

         this.advanceToNextSoul();
      }
   }

   @Override
   public boolean onFailsafeResume() {
      this.resetTransientState();
      return true;
   }

   @Override
   public void resetTransientState() {
      if (entry == FairySoulMacroFeature.Phase.GUIDE) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      }

      this.updateActive();
      pendingQueue.clear();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      valueTimeMark = null;
      this.updateEntry(FairySoulMacroFeature.Phase.REQUEST);
   }

   @Override
   public MacroTravelTask createReturnRoute() {
      RunRouteAction runRouteAction;
      if (secondaryEntry != null) {
         SkyBlockProfileTracker.Stage stage = secondaryEntry;
         runRouteAction = invokeWithDefaults(INSTANCE, stage, null, 2, null);
      } else {
         runRouteAction = null;
      }

      return runRouteAction;
   }

   @Override
   public AreaRequirement getOverlayHud() {
      AreaRequirement areaRequirement;
      if (secondaryEntry != null) {
         SkyBlockProfileTracker.Stage stage = secondaryEntry;
         areaRequirement = AreaRequirement.COMPANION.ofIsland(stage);
      } else {
         areaRequirement = null;
      }

      return areaRequirement;
   }

   private void updateText(String str) {
      NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
   }

   private void updateEntry(MacroTravelTask macroTravelTask, Function1 callback) {
      MacroBase.returnBackAndContinueWithDefaults(this, macroTravelTask, null, ((kotlin.jvm.functions.Function1) str -> FairySoulMacroFeature.resolveHandler(callback, (java.lang.String) str)), 2, null);
   }

   private final void tickSoulInteraction() {
      List missing = CollectionsKt.listOfNotNull(new String[]{
         this.shouldTravelMode() ? null : "an AOTV",
         this.shouldTravelModeSecondary() ? null : "an etherwarp item",
         this.shouldMacroReady() ? null : "Superboom TNT",
         this.resolveCount() >= 9 ? null : "a Breaking Power 9 tool"
      });
      if (!missing.isEmpty()) {
         String joined = CollectionsKt.joinToString(missing, ", ", "", "", -1, "...", null);
         NebulaChatLogger.processTextPrimary(this.getMacroName(), "Some fairy souls need " + joined + ", and are skipped without them.");
      }
   }

   private final void resetSoulNavigation() {
      FairySoulWaypoint wp = fairySoulWaypoint;
      if (wp.isSneak()) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null);
      }
      List approach = altEntry == FairySoulMacroFeature.ApproachKind.APPROACH ? wp.getApproach() : null;
      Vec3 targetVec;
      double radius;
      if (approach != null) {
         BlockPos bp = new BlockPos(
            ((Number) approach.get(0)).intValue(),
            ((Number) approach.get(1)).intValue(),
            ((Number) approach.get(2)).intValue()
         );
         targetVec = (Vec3) PathGeometryHelper.INSTANCE.snapToWalkableSurface(Vec3.atBottomCenterOf(bp)).getFirst();
         radius = 0.5;
      } else {
         targetVec = wp.getPosition().add(0.0, 0.99, 0.0);
         radius = 2.5;
      }
      this.updateEntry(FairySoulMacroFeature.Phase.TRAVEL);
      SpatialTarget target = new VecPathTarget(targetVec);
      PathTravelModes travelModes = this.resolveEntry(wp);
      PathfindingEngine.FallbackAction fallbackAction;
      if (!this.canHandleFairySoul(wp)) {
         Integer manaRetries = (Integer) secondaryEntriesMap.get(wp.getId());
         fallbackAction = (manaRetries != null && manaRetries >= 2)
            ? PathfindingEngine.FallbackAction.WALK
            : PathfindingEngine.FallbackAction.FAIL;
      } else {
         fallbackAction = PathfindingEngine.FallbackAction.FAIL;
      }
      WalkSettings walkSettings = new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, this.shouldParkour(wp), 1023, null);
      PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
         () -> FairySoulMacroFeature.updateFairySoul(wp),
         ((Function1) reason -> FairySoulMacroFeature.resolveFairySoul(wp, (String) reason)),
         null,
         radius,
         wp.getSecondaryPosition(),
         null,
         0.0,
         false,
         TIMEOUT_DURATION,
         walkSettings,
         null,
         null,
         null,
         null,
         fallbackAction,
         null,
         false,
         48356,
         null
      );
      PathfindingEngine.handlePathfindingEngineAlt(
         PathfindingEngine.INSTANCE,
         target,
         travelModes,
         travelMode.resolveTarget(settings),
         null,
         8,
         null
      );
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (!this.isExternallyPaused()) {
         this.resetTransientState();
      }
   }

   private boolean shouldEntry(FairySoulWaypoint fairySoulWaypoint2) {
      return Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), this)
         && entry == FairySoulMacroFeature.Phase.TRAVEL
         && fairySoulWaypoint == fairySoulWaypoint2
         && !this.isPaused();
   }

   private final void startTravelToSoul(FairySoulWaypoint fairySoulWaypoint2) {
      Integer prev = (Integer) secondaryEntriesMap.get(fairySoulWaypoint2.getId());
      int next = (prev != null ? prev : 0) + 1;
      secondaryEntriesMap.put(fairySoulWaypoint2.getId(), next);
      if (this.canHandleFairySoul(fairySoulWaypoint2)) {
         if (next >= 3) {
            this.equipTravelTool(FairySoulSkipReason.MANA);
         } else {
            this.updateEntry(FairySoulMacroFeature.Phase.MANA);
         }
      } else if (this.getManaAction() == 1) {
         active = true;
         this.updateEntry(FairySoulMacroFeature.Phase.GO);
      } else {
         this.updateEntry(FairySoulMacroFeature.Phase.MANA);
      }
   }

   private final void skipSoulWithReason(FairySoulWaypoint fairySoulWaypoint2, String str) {
      if (Objects.equals(str, "Not enough mana")) {
         this.startTravelToSoul(fairySoulWaypoint2);
      } else if (StringsKt.startsWith(str, "No plan", false)) {
         if (secondaryCount == null || secondaryCount != fairySoulWaypoint2.getId()) {
            secondaryCount = fairySoulWaypoint2.getId();
            this.updateEntry(FairySoulMacroFeature.Phase.SPAWN);
         } else {
            this.equipTravelTool(FairySoulSkipReason.UNREACHABLE);
         }
      } else if (applyWithDefaults(this, "travel failed: " + str, null, 2, null)) {
         this.updateEntry(FairySoulMacroFeature.Phase.GO);
      }
   }

   public final ArmorStand resolveArmorStand(FairySoulWaypoint fairySoulWaypoint2) {
      Sequence sequence = MobHeadTextureUtil.getSequence();
      sequence = SequencesKt.filter(SequencesKt.filter(sequence, FairySoulMacroFeature.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> FairySoulMacroFeature.canHandleFairySoul(fairySoulWaypoint2, (ArmorStand) armorStand)));
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            ArmorStand armorStand2 = (ArmorStand)item;
            double distSq = armorStand2.position().distanceToSqr(fairySoulWaypoint2.getPosition());

            do {
               Object item2 = it.next();
               ArmorStand armorStand3 = (ArmorStand)item2;
               double distSq2 = armorStand3.position().distanceToSqr(fairySoulWaypoint2.getPosition());
               if (Double.compare(distSq, distSq2) > 0) {
                  item = item2;
                  distSq = distSq2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (ArmorStand)obj;
   }

   private static final CharSequence resolveText(Entry entry2) {
      FairySoulSkipReason key = (FairySoulSkipReason)entry2.getKey();
      List value = (List)entry2.getValue();
      Iterable iterable = value;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         FairySoulMacroFeature.SoulKey soulKey2 = (FairySoulMacroFeature.SoulKey)item;
         if (altEntriesMap.containsKey(soulKey2)) {
            list.add(item);
         }
      }

      String str = KotlinStdlib.joinToString((List)list, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) soulKey -> FairySoulMacroFeature.resolveTextExtra((FairySoulMacroFeature.SoulKey) soulKey)), 31);
      return value.size() + " " + key.getLabel() + (str.length() == 0 ? "" : " (" + str + ")");
   }

   public static boolean applyWithDefaults(FairySoulMacroFeature fairySoulMacroFeature, String str, FairySoulSkipReason fairySoulSkipReason, int idx, Object obj) {
      if ((idx & 2) != 0) {
         fairySoulSkipReason = FairySoulSkipReason.UNREACHABLE;
      }

      return fairySoulMacroFeature.hasRequiredTravelItem(str, fairySoulSkipReason);
   }

   private void updateSoulMacroSecondary() {
      if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(timestamp), AUX_TIMEOUT_DURATION)
            >= 0
         && this.hasRequiredTravelItem("no chat line after the click", FairySoulSkipReason.UNCONFIRMED)) {
         this.updateEntry(fairySoulWaypoint.getStages().isEmpty() ? FairySoulMacroFeature.Phase.CLICK : FairySoulMacroFeature.Phase.GO);
      }
   }

   private final void applyIslandDataset(byte byteVal, FairySoulDataset fairySoulDataset2) {
      if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), this) && entry == FairySoulMacroFeature.Phase.WAITING && !this.isPaused()) {
         if (byteVal == 2) {
            TIMESTAMP = DEFERRED_TIMEOUT_DURATION;
            valueTimeMark = null;
            this.updateEntry(FairySoulMacroFeature.Phase.LIMITED);
         } else if (byteVal == 5 && valueTimeMark != null && KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(KotlinStdlib.valueTimeMarkUnbox(valueTimeMark)), CACHED_TIMEOUT_DURATION) < 0) {
            TIMESTAMP = PENDING_TIMEOUT_DURATION;
            this.updateEntry(FairySoulMacroFeature.Phase.LIMITED);
         } else {
            valueTimeMark = null;
            if (fairySoulDataset2 == null) {
               this.updateText("The fairy soul routes are unavailable right now.");
            } else if (!Objects.equals(fairySoulDataset2.getIsland(), SkyBlockProfileTracker.INSTANCE.getEntry().getText())) {
               this.updateEntry(FairySoulMacroFeature.Phase.REQUEST);
            } else {
               fairySoulDataset = fairySoulDataset2;
               this.loadSoulDataset(fairySoulDataset2);
            }
         }
      }
   }

   private final boolean hasRequiredTravelItem(String str, FairySoulSkipReason fairySoulSkipReason) {
      FairySoulWaypoint wp = fairySoulWaypoint;
      Integer prev = (Integer) entriesMap.get(wp.getId());
      int tries = (prev != null ? prev : 0) + 1;
      entriesMap.put(wp.getId(), tries);
      List oneTry = fairySoulDataset != null ? fairySoulDataset.getOneTry() : CollectionsKt.emptyList();
      int maxTries = oneTry.contains(wp.getId()) ? 1 : 3;
      NebulaChatLogger.logText(this.getMacroName(), "Soul " + wp.getId() + ": " + str + " (" + tries + "/" + maxTries + ")");
      if (extraEntry != null) {
         extraEntry.processTarget();
      }
      extraEntry = null;
      altEntry = FairySoulMacroFeature.ApproachKind.APPROACH;
      if (tries >= maxTries) {
         this.equipTravelTool(fairySoulSkipReason);
         return false;
      } else {
         return true;
      }
   }

   private static final void updateFairySoul(FairySoulWaypoint fairySoulWaypoint2) {
      if (INSTANCE.shouldEntry(fairySoulWaypoint2)) {
         INSTANCE.updateEntry(FairySoulMacroFeature.Phase.ARRIVED);
      }
   }

   private void updateFairySoul() {
      FairySoulWaypoint fairySoulWaypoint2 = fairySoulWaypoint;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      ArmorStand armorStand = this.resolveArmorStand(fairySoulWaypoint2);
      if (armorStand == null) {
         if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(timestamp), SECONDARY_TIMEOUT_DURATION)
            > 0) {
            this.equipTravelTool(FairySoulSkipReason.UNCONFIRMED);
         }
      } else if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(timestamp), FALLBACK_TIMEOUT_DURATION)
         > 0) {
         if (applyWithDefaults(this, "couldn't click the stand in time", null, 2, null)) {
            this.updateEntry(FairySoulMacroFeature.Phase.GO);
         }
      } else if (player.onGround() || player.isInLiquid()) {
         if (!player.isWithinEntityInteractionRange(armorStand, 0.0)) {
            if (altEntry == FairySoulMacroFeature.ApproachKind.SPOT && this.canHandleFairySoulSecondary(fairySoulWaypoint2)) {
               altEntry = FairySoulMacroFeature.ApproachKind.SOUL;
               this.updateEntry(FairySoulMacroFeature.Phase.GO);
            } else if (applyWithDefaults(this, "out of reach of the stand", null, 2, null)) {
               this.updateEntry(FairySoulMacroFeature.Phase.GO);
            }
         } else {
            if (extraEntry == null) {
               extraEntry = RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new EntityAim(armorStand, player.entityInteractionRange()),
                  new AimSettings(0.0, true, false, null, null, null, 61, null),
                  false,
                  4,
                  null
               );
            }

            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if (Objects.equals(
               hitResult instanceof EntityHitResult
                  ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
                  : null,
               armorStand
            )) {
               InputController.INSTANCE.leftClick();
            } else if (player.hasLineOfSight(armorStand)
                  && KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(timestamp), EXTRA_TIMEOUT_DURATION)
                     < 0
               || !FairySoulAuraFeature.INSTANCE.canHandleArmorStand(armorStand, true)) {
               return;
            }

            this.updateEntry(FairySoulMacroFeature.Phase.CONFIRM);
         }
      }
   }

   private int getManaAction() {
      return ((Number)manaActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   private final void loadSoulDataset(FairySoulDataset fairySoulDataset2) {
      pendingQueue.clear();
      if (!trackedSet.contains(fairySoulDataset2.getIsland())) {
         Set found = (Set) FairySoulMacroFeature.FoundSoulsStore.INSTANCE.getEntries().get(fairySoulDataset2.getIsland());
         if (found == null) {
            found = SetsKt.emptySet();
         }
         List filtered = new ArrayList();
         for (Object item : fairySoulDataset2.getSouls()) {
            FairySoulWaypoint wp = (FairySoulWaypoint) item;
            if (!found.contains(wp.getId()) && !altEntriesMap.containsKey(new FairySoulMacroFeature.SoulKey(fairySoulDataset2.getIsland(), wp.getId()))) {
               filtered.add(wp);
            }
         }
         pendingQueue.addAll(CollectionsKt.sortedWith(
            filtered,
            ComparisonsKt.compareBy(new Function1[]{
               ((Function1) wp -> FairySoulMacroFeature.resolveSecondaryCount((FairySoulWaypoint) wp)),
               ((Function1) wp -> FairySoulMacroFeature.resolveSecondaryEntries((FairySoulWaypoint) wp))
            })
         ));
      }
      if (!pendingQueue.isEmpty()) {
         secondaryEntry = SkyBlockProfileTracker.INSTANCE.getEntry();
         this.updateEntry(FairySoulMacroFeature.Phase.NEXT);
      } else {
         trackedSet.add(fairySoulDataset2.getIsland());
         SkyBlockProfileTracker.Stage nextStage = null;
         for (Object item : fairySoulDataset2.getIslands()) {
            SkyBlockProfileTracker.Stage st = SkyBlockProfileTracker.Stage.Companion.findEntry((String) item);
            if (st != null && !trackedSet.contains(st.getText()) && st.getAltText().length() > 0) {
               nextStage = st;
               break;
            }
         }
         if (nextStage != null) {
            this.selectIslandSouls(nextStage);
         } else {
            this.verifyCurrentIsland();
         }
      }
   }

   private boolean shouldTravelMode() {
      return travelMode.isStateInternal() && PathfindingEngine.INSTANCE.shouldPathfindingEngineNow();
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (entry == FairySoulMacroFeature.Phase.GUIDE) {
         auxEntry = inventoryOpened.getInventory();
         PREVIOUS_TIMEOUT_DURATION.reset();
      }
   }

   public static final void updateHandler(Function1 callback) {
      callback.invoke(true);
   }

   private boolean checkSoulMacro() {
      return System.currentTimeMillis() - ActionBarStatsParser.INSTANCE.getPrimaryTimestamp() <= 3000L
         && (double)ActionBarStatsParser.INSTANCE.getFallbackCount() >= (double)ActionBarStatsParser.INSTANCE.getExtendedCount() * 0.6;
   }

   private boolean shouldMacroReady() {
      return SkyBlockMenuHelper.INSTANCE.findCount(FairySoulMacroFeature.SuperboomTntAction.COMPANION.getItems()) != null;
   }

   private static final Unit resolveTextAlt(String str) {
      NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), str);
      return Unit.INSTANCE;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (entry == FairySoulMacroFeature.Phase.STAGE) {
         if (fallbackEntry != null) {
            fallbackEntry.onChatComponent(receive.getMessage());
         }
      }

      if (entry == FairySoulMacroFeature.Phase.CLICK || entry == FairySoulMacroFeature.Phase.CONFIRM) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         boolean flag = Objects.equals(str, "SOUL! You found a Fairy Soul!");
         if (flag || Objects.equals(str, "You have already found that Fairy Soul!")) {
            if (fairySoulWaypoint != null) {
               FairySoulWaypoint fairySoulWaypoint2 = fairySoulWaypoint;
               FairySoulMacroFeature.FoundSoulsStore.INSTANCE.updateText(secondaryEntry.getText(), CollectionsKt.listOf(Integer.valueOf(fairySoulWaypoint2.getId())));
               if (flag) {
                  int idx = fallbackCount++;
               }

               NebulaChatLogger.logText(this.getMacroName(), "Soul " + fairySoulWaypoint2.getId() + " " + (flag ? "found" : "was found already"));
               this.updateActive();
               this.updateEntry(FairySoulMacroFeature.Phase.NEXT);
            }
         }
      }
   }

   public final int getFairySoulSecondary() {
      return fairySoulDataset != null ? fairySoulDataset.getTotal() : 0;
   }

   public static final Unit resolveTripFailed(Function1 callback, String str) {
      NebulaChatLogger.logText(INSTANCE.getMacroName(), "The trip failed: " + str);
      callback.invoke(false);
      return Unit.INSTANCE;
   }


   private final void verifyCurrentIsland() {
      List unreachable = fairySoulDataset != null ? fairySoulDataset.getUnreachable() : CollectionsKt.emptyList();
      Map unreachableMap = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(unreachable, 10)), 16));
      for (Object item : unreachable) {
         FairySoulDataset.IslandSoulGroup group = (FairySoulDataset.IslandSoulGroup) item;
         FairySoulMacroFeature.SoulKey key = new FairySoulMacroFeature.SoulKey(group.getIsland(), group.getId());
         FairySoulSkipReason matchedReason = null;
         for (Object rObj : FairySoulSkipReason.getEntries()) {
            FairySoulSkipReason r = (FairySoulSkipReason) rObj;
            if (Objects.equals(r.name(), group.getReason())) {
               matchedReason = r;
               break;
            }
         }
         unreachableMap.put(key, matchedReason != null ? matchedReason : FairySoulSkipReason.UNREACHABLE);
      }
      Map combined = MapsKt.plus(unreachableMap, altEntriesMap);
      Map byReason = new LinkedHashMap();
      for (Object item : combined.entrySet()) {
         Entry e = (Entry) item;
         FairySoulSkipReason reason = (FairySoulSkipReason) e.getValue();
         List list = (List) byReason.get(reason);
         if (list == null) {
            list = new ArrayList();
            byReason.put(reason, list);
         }
         list.add((FairySoulMacroFeature.SoulKey) e.getKey());
      }
      String summary = "Found " + fallbackCount + " fairy souls this run, " + this.getCount() + " of " + this.getFairySoulSecondary() + " in all.";
      if (!combined.isEmpty()) {
         String skipped = CollectionsKt.joinToString(
            byReason.entrySet(),
            ", ",
            "",
            "",
            -1,
            "...",
            ((Function1) e -> FairySoulMacroFeature.resolveText((Entry) e))
         );
         summary = summary + " Skipped " + combined.size() + ": " + skipped + ".";
      }
      NebulaChatLogger.processTextAlternate(this.getMacroName(), summary);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
   }

   private void updateAltEntry() {
      if (altEntry == FairySoulMacroFeature.ApproachKind.APPROACH) {
         altEntry = FairySoulMacroFeature.ApproachKind.SPOT;
      }

      if (fairySoulWaypoint.isSneak()) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
      }

      this.updateEntry(FairySoulMacroFeature.Phase.CLICK);
   }

   private Number getManaWait() {
      return (Number)manaWaitSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private PathTravelModes resolveEntry(FairySoulWaypoint fairySoulWaypoint2) {
      PathTravelModes pathTravelModes = PathTravelModes.copyWithDefaults(
         PathfindingEngine.INSTANCE.resolveTravelModes(travelMode.createTarget()), true, false, false, false, false, false, 62, null
      );
      if (active) {
         return PathTravelModes.copyWithDefaults(pathTravelModes, false, false, false, false, false, false, 19, null);
      } else {
         PathTravelModes pathTravelModes2 = ((fairySoulWaypoint2 != null) && (fairySoulWaypoint2.isNoAotv()))
            ? PathTravelModes.copyWithDefaults(pathTravelModes, false, false, false, false, false, false, 55, null)
            : pathTravelModes;
         if (fairySoulWaypoint2 != null) {
            List list = fairySoulDataset != null ? fairySoulDataset.getNoEtherwarp() : null;
            if (list == null) {
               list = CollectionsKt.emptyList();
            }

            if (list.contains(fairySoulWaypoint2.getId())) {
               return PathTravelModes.copyWithDefaults(pathTravelModes2, false, false, false, false, false, false, 27, null);
            }
         }

         return pathTravelModes2;
      }
   }


   public static final CharSequence resolveTextExtra(FairySoulMacroFeature.SoulKey soulKey) {
      return SkyBlockProfileTracker.Stage.Companion.findEntry(soulKey.getIsland()).getSecondaryText() + " #" + soulKey.getId();
   }

   @Override
   public void onDisable() {
      this.resetTransientState();
      secondaryEntry = null;
   }

   public static RunRouteAction invokeWithDefaults(FairySoulMacroFeature fairySoulMacroFeature, SkyBlockProfileTracker.Stage stage, String str, int idx, Object obj) {
      if ((idx & 2) != 0) {
         str = null;
      }

      return fairySoulMacroFeature.resolveFailedTo(stage, str);
   }



   public static final Unit resolveHandler(Function1 callback, String str) {
      INSTANCE.unpause(MacroInterruptType.TRAVEL);
      callback.invoke(str);
      INSTANCE.updateEntry(FairySoulMacroFeature.Phase.REQUEST);
      return Unit.INSTANCE;
   }

   private void updateActive() {
      active = false;
      if ((fairySoulWaypoint != null) && (fairySoulWaypoint.isSneak())) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null);
      }

      if (fallbackEntry != null) {
         fallbackEntry.cancelStep();
      }

      fallbackEntry = null;
      if (extraEntry != null) {
         extraEntry.processTarget();
      }

      extraEntry = null;
      fairySoulWaypoint = null;
   }

   private static final Unit resolveSkipping(SkyBlockProfileTracker.Stage stage, String str) {
      NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Skipping " + stage.getSecondaryText() + ": " + str);
      trackedSet.add(stage.getText());
      secondaryEntry = null;
      return Unit.INSTANCE;
   }

   public final void updatePosition(Vec3 vec, double doubleVal, Function1 callback) {
      SpatialTarget vecPathTarget = new VecPathTarget((Vec3)PathGeometryHelper.INSTANCE.snapToWalkableSurface(vec).getFirst());
      PathTravelModes pathTravelModes = this.resolveEntry(fairySoulWaypoint);
      MacroTravelSettings macroTravelSettings = travelMode;
      long val = TIMEOUT_DURATION;
      Runnable task = () -> FairySoulMacroFeature.updateHandler(callback);
      PathfindingEngine.handlePathfindingEngineAlt(
         PathfindingEngine.INSTANCE,
         vecPathTarget,
         pathTravelModes,
         macroTravelSettings.resolveTarget(
            new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> FairySoulMacroFeature.resolveTripFailed(callback, (java.lang.String) str)), doubleVal, val, false)
         ),
         null,
         8,
         null
      );
   }

   private int resolveCount() {
      Iterator it = (new IntRange(0, 8)).iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         int idx = ((IntIterator)it).nextInt();
         int index = 0;
         idx = SkyBlockItemUtils.resolveCount(MinecraftAccessor.getPlayer().getInventory().getItem(idx));

         while (it.hasNext()) {
            index = ((IntIterator)it).nextInt();
            index = SkyBlockItemUtils.resolveCount(MinecraftAccessor.getPlayer().getInventory().getItem(index));
            if (idx < index) {
               idx = index;
            }
         }

         return idx;
      }
   }

   public static final boolean shouldMacroReadySecondary() {
      return INSTANCE.getShowHud();
   }

   public static final void updateFairySoul(FairySoulMacroFeature fairySoulMacroFeature, byte byteVal, FairySoulDataset fairySoulDataset2) {
      fairySoulMacroFeature.applyIslandDataset(byteVal, fairySoulDataset2);
   }

   @Override
   public void onReturned() {
      this.updateEntry(FairySoulMacroFeature.Phase.REQUEST);
   }

   public final String getSecondaryEntry() {
      SkyBlockProfileTracker.Stage stage = secondaryEntry;
      if (secondaryEntry == null) {
         stage = SkyBlockProfileTracker.INSTANCE.getEntry();
      }

      return stage.getSecondaryText();
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleFairySoulMacroSetting;
   }

   private final void clickTargetSoul() {
      SkyBlockProfileTracker.Stage stage = secondaryEntry;
      NebulaChatLogger.processText(this.getMacroName(), "No way on from here, warping to the " + stage.getSecondaryText() + " spawn");
      this.updateEntry(this.resolveFailedTo(stage, stage.getAltText()), ((Function1) str -> FairySoulMacroFeature.resolveTextAlt((String) str)));
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      switch (FairySoulMacroFeature.EntryAlt.stateIndices[entry.ordinal()]) {
         case 1:
            this.updateSoulMacroAlt();
         case 2:
            break;
         case 3:
            if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(timestamp), TIMESTAMP)
               > 0) {
               this.updateEntry(FairySoulMacroFeature.Phase.REQUEST);
            }
            break;
         case 4:
            this.updateAltCount();
            break;
         case 5:
            this.updateFairySoul();
            break;
         case 6:
            this.updateSoulMacroSecondary();
            break;
         case 7:
            this.updateSoulMacro();
            break;
         case 8:
            this.tickSoulTravel();
            break;
         case 9:
            this.resetSoulNavigation();
            break;
         case 10:
            if (!fairySoulWaypoint.getStages().isEmpty() && altEntry == FairySoulMacroFeature.ApproachKind.APPROACH) {
               this.markSoulCollectedById(0);
            } else {
               this.updateAltEntry();
            }
            break;
         case 11:
            this.updateFairySoulSecondary();
            break;
         case 12:
            this.clickTargetSoul();
            break;
         case 13:
            if (this.checkSoulMacro()
               || KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(timestamp), DurationKt.toDuration(this.getManaWait().doubleValue(), DurationUnit.SECONDS))
                  > 0) {
               this.resetSoulNavigation();
            }
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   @Override
   public boolean onEnable() {
      secondaryEntry = null;
      entriesMap.clear();
      secondaryEntriesMap.clear();
      secondaryCount = null;
      altEntriesMap.clear();
      fairySoulDataset = null;
      trackedSet.clear();
      fallbackCount = 0;
      altActive = false;
      this.resetTransientState();
      this.tickSoulInteraction();
      return true;
   }

   public static final boolean canHandleFairySoul(FairySoulWaypoint fairySoulWaypoint2, ArmorStand armorStand) {
      return Objects.equals(
            MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null),
            "eyJ0aW1lc3RhbXAiOjE1ODY2NjcxNjgzNzksInByb2ZpbGVJZCI6ImJlY2RkYjI4YTJjODQ5YjRhOWIwOTIyYTU4MDUxNDIwIiwicHJvZmlsZU5hbWUiOiJTdFR2Iiwic2lnbmF0dXJlUmVxdWlyZWQiOnRydWUsInRleHR1cmVzIjp7IlNLSU4iOnsidXJsIjoiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS8yOTllYTEyMGJkODNkMGM4MWEzYzQ2MjdmNWJjZTFiMTJmYjAzYmNiNTc3NzljNjNkY2M3N2UzZjRhZThhNzkzIn19fQ=="
         )
         && armorStand.position().distanceTo(fairySoulWaypoint2.getPosition()) < 3.0;
   }

   public final int getFallbackCount() {
      return fallbackCount;
   }

   private final void equipTravelTool(FairySoulSkipReason fairySoulSkipReason) {
      FairySoulWaypoint wp = fairySoulWaypoint;
      altEntriesMap.put(new FairySoulMacroFeature.SoulKey(secondaryEntry.getText(), wp.getId()), fairySoulSkipReason);
      NebulaChatLogger.logText(this.getMacroName(), "Skipping soul " + wp.getId() + " at " + wp.getPos() + ": " + fairySoulSkipReason.getLabel());
      this.updateActive();
      this.updateEntry(FairySoulMacroFeature.Phase.NEXT);
   }

   private boolean canHandleFairySoulSecondary(FairySoulWaypoint fairySoulWaypoint2) {
      return fairySoulWaypoint2.getApproach() != null || !fairySoulWaypoint2.getStages().isEmpty();
   }


   private void updateSoulMacroAlt() {
      if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(timestamp), LATEST_TIMEOUT_DURATION)
         > 0) {
         this.updateTextSecondary("timed out in \"" + SkyBlockMenuHelper.INSTANCE.getTextAlt() + "\"");
      } else if (auxEntry != null) {
         ScreenSyncTracker.NamedEntry namedEntry = auxEntry;
         if (CooldownTimer.hasElapsedWithDefaults(PREVIOUS_TIMEOUT_DURATION, false, 1, null)) {
            auxEntry = null;
            if (MinecraftAccessor.getPlayer().containerMenu.containerId == namedEntry.getCount()) {
               if (Objects.equals(namedEntry.getText(), "Fairy Souls Guide")) {
                  this.handleNavigationResult(namedEntry);
               } else {
                  Object str = entries.get(namedEntry.getText());
                  if (str != null) {
                     String text = ((String) str);
                     Iterable entries2 = namedEntry.getLookupMap().entrySet();
                     Iterator it = entries2.iterator();

                     str = null;
                     while (it.hasNext()) {
                           Object obj = it.next();
                           Entry entry2 = (Entry)obj;
                           if (!Objects.equals(
                              StringsKt.trim(NebulaRuntime.parseTextSecondary(((ItemStack)entry2.getValue()).getHoverName().getString())).toString(), text
                           )) {
                              continue;
                           }

                           str = obj;
                           break;
                        }

                     Object entry3 = (str);
                     if ((java.util.Map.Entry)(str) != null) {
                        int idx = ((Number)((Entry) entry3).getKey()).intValue();
                        SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, 0, null, 4, null);
                     } else {
                        this.updateTextSecondary("no \"" + text + "\" in \"" + namedEntry.getText() + "\"");
                     }
                  }
               }
            }
         }
      }
   }

   public final int getAltEntries() {
      int count2 = altEntriesMap.size();
      if (fairySoulDataset != null) {
         List unreachable = fairySoulDataset.getUnreachable();
         if (unreachable != null) {
            return count2 + unreachable.size();
         }
      }

      return count2 + 0;
   }

   @Override
   public void onSchedulerBreakStart() {
      this.resetTransientState();
   }

   public final RunRouteAction resolveFailedTo(SkyBlockProfileTracker.Stage stage, String str) {
      return new RunRouteAction(new IslandRoute(stage.getSecondaryText(), stage, CollectionsKt.emptyList()), str);
   }

   private boolean shouldTravelModeSecondary() {
      return travelMode.isState() && PathfindingEngine.INSTANCE.hasPathfindingEngineDirect();
   }

   public final int getCount() {
      Iterable values = FairySoulMacroFeature.FoundSoulsStore.INSTANCE.getEntries().values();
      int idx = 0;

      for (Object item : values) {
         Set set = (Set)item;
         int count2 = set.size();
         idx += count2;
      }

      return idx;
   }

   private int resolveCount(boolean flag, boolean flag2) {
      if (!flag) {
         return 0;
      } else {
         String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
         if (intVal != null) {
            int idx = intVal;
            Integer intVal2 = SkyBlockItemUtils.resolveCount(MinecraftAccessor.getPlayer().getInventory().getItem(idx), flag2);
            return RangesKt.coerceAtLeast(intVal2 != null ? intVal2 : 0, 1);
         } else {
            return 1;
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }





   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }






   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   private void updateTextSecondary(String str) {
      NebulaChatLogger.logText(this.getMacroName(), "Couldn't read the Fairy Souls Guide: " + str);
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      altActive = true;
      this.updateEntry(FairySoulMacroFeature.Phase.REQUEST);
   }

   public FairySoulMacroFeature() {
      super("Fairy Soul Macro", QolModule.INSTANCE, null, 0L, 12, null);
   }

   static {
FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Wait", "Walk"};
      manaActionDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase,
         0,
         "Out of Mana",
         "What to do when the next teleports cost more mana than you have: stand still until it refills, or walk on and teleport again later.",
         strs,
         null,
         null,
         48,
         null
      );
      FeatureBase featureBase2 = INSTANCE;
      SettingCategory settingCategory = INSTANCE.getSettingCategory().resolveSettingCategory(INSTANCE.getMacroName() + " Travel");
      MacroTravelSettings.Mode[] modes = new MacroTravelSettings.Mode[]{MacroTravelSettings.Mode.AOTV, MacroTravelSettings.Mode.ETHERWARP};
      Set set = SetsKt.setOf(modes);
      MacroTravelSettings.Mode[] modes2 = new MacroTravelSettings.Mode[]{MacroTravelSettings.Mode.WALK, MacroTravelSettings.Mode.FLY};
      travelMode = new MacroTravelSettings(featureBase2, settingCategory, set, SetsKt.setOf(modes2));
      Pair[] pairs = new Pair[]{
         TuplesKt.to("SkyBlock Menu", "Quests & Chapters"), TuplesKt.to("Quests & Chapters", "Quest Log"), TuplesKt.to("Quest Log", "Find all Fairy Souls")
      };
      entries = MapsKt.mapOf(pairs);
      Pair[] pairs2 = new Pair[]{
         TuplesKt.to("The Farming Islands", "farming_1"),
         TuplesKt.to("Deep Caverns", "mining_2"),
         TuplesKt.to("Safari", "safari"),
         TuplesKt.to("Backwater Bayou", "fishing_1"),
         TuplesKt.to("The End", "combat_3"),
         TuplesKt.to("Gold Mine", "mining_1"),
         TuplesKt.to("Spider's Den", "combat_1"),
         TuplesKt.to("Dungeon Hub", "dungeon_hub"),
         TuplesKt.to("Hub", "hub"),
         TuplesKt.to("Jerry's Workshop", "winter"),
         TuplesKt.to("The Park", "foraging_1"),
         TuplesKt.to("Dwarven Mines", "mining_3"),
         TuplesKt.to("Lotus Atoll", "lotus_atoll"),
         TuplesKt.to("Moonglade Marsh", "foraging_2"),
         TuplesKt.to("Crimson Isle", "crimson_isle"),
         TuplesKt.to("Torrhus Canyon", "foraging_3")
      };
      secondaryEntries = MapsKt.mapOf(pairs2);
   }

private static final Unit resolveFairySoul(FairySoulWaypoint fairySoulWaypoint2, String str) {
      if (INSTANCE.shouldEntry(fairySoulWaypoint2)) {
         INSTANCE.skipSoulWithReason(fairySoulWaypoint2, str);
      }

      return Unit.INSTANCE;
   }

   private void updateFairySoulSecondary() {
      FairySoulWaypoint fairySoulWaypoint2 = fairySoulWaypoint;
      if (fallbackEntry == null) {
         this.markSoulCollectedById(count);
      } else {
         FairySoulStep fairySoulStep = fallbackEntry;
         FairySoulStep.StepStatus stepStatus = KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(timestamp), ALT_TIMEOUT_DURATION)
               > 0
            ? FairySoulStep.StepStatus.RETRY
            : fairySoulStep.tickStep();
         if (stepStatus != FairySoulStep.StepStatus.RUNNING) {
            fairySoulStep.cancelStep();
            fallbackEntry = null;
            int idx = count + 1;
            int count2 = fairySoulWaypoint2.getStages().size();
            String name = ((FairySoulNodeCatalog)fairySoulWaypoint2.getStages().get(count)).getName();
            int index = count2;
            int index2 = idx;
            String str = "Stage " + index2 + "/" + index + " " + name;
            String macroName2 = this.getMacroName();
            String text = stepStatus == FairySoulStep.StepStatus.SKIP ? " (" + fairySoulStep.getStepType().getLabel() + ")" : "";
            NebulaChatLogger.logText(macroName2, str + ": " + stepStatus + text);
            switch (FairySoulMacroFeature.EntryAlt.secondaryStateIndices[stepStatus.ordinal()]) {
               case 1:
                  if (count + 1 < fairySoulWaypoint2.getStages().size()) {
                     this.markSoulCollectedById(count + 1);
                  } else {
                     this.updateAltEntry();
                  }
                  break;
               case 2:
                  this.updateEntry(FairySoulMacroFeature.Phase.CONFIRM);
                  break;
               case 3:
                  if (applyWithDefaults(this, str + " failed", null, 2, null)) {
                     this.updateEntry(FairySoulMacroFeature.Phase.GO);
                  }
                  break;
               case 4:
                  this.equipTravelTool(fairySoulStep.getStepType());
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   private void updateEntry(FairySoulMacroFeature.Phase phase) {
      if (entry != phase) {
         NebulaChatLogger.logText(this.getMacroName(), entry + " -> " + phase);
         entry = phase;
         timestamp = KotlinStdlib.monotonicMarkNow();
      }
   }


   public static enum ApproachKind {
      APPROACH,
      SPOT,
      SOUL;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class ActionCallback implements Function1 {
      public static final FairySoulMacroFeature.ActionCallback INSTANCE = new FairySoulMacroFeature.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }

   public static final class EntryAlt {
      public static final int[] stateIndices;
      public static final int[] secondaryStateIndices;

      static {
         int[] idxs = new int[FairySoulMacroFeature.Phase.values().length];

         try {
            idxs[FairySoulMacroFeature.Phase.GUIDE.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.WAITING.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.LIMITED.ordinal()] = 3;
         } catch (NoSuchFieldError ex3) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.TRAVEL.ordinal()] = 4;
         } catch (NoSuchFieldError ex4) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.CLICK.ordinal()] = 5;
         } catch (NoSuchFieldError ex5) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.CONFIRM.ordinal()] = 6;
         } catch (NoSuchFieldError ex6) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.REQUEST.ordinal()] = 7;
         } catch (NoSuchFieldError ex7) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.NEXT.ordinal()] = 8;
         } catch (NoSuchFieldError ex8) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.GO.ordinal()] = 9;
         } catch (NoSuchFieldError ex9) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.ARRIVED.ordinal()] = 10;
         } catch (NoSuchFieldError ex10) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.STAGE.ordinal()] = 11;
         } catch (NoSuchFieldError ex11) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.SPAWN.ordinal()] = 12;
         } catch (NoSuchFieldError ex12) {
         }

         try {
            idxs[FairySoulMacroFeature.Phase.MANA.ordinal()] = 13;
         } catch (NoSuchFieldError ex13) {
         }

         stateIndices = idxs;
         idxs = new int[FairySoulStep.StepStatus.values().length];

         try {
            idxs[FairySoulStep.StepStatus.DONE.ordinal()] = 1;
         } catch (NoSuchFieldError ex14) {
         }

         try {
            idxs[FairySoulStep.StepStatus.CLICKED.ordinal()] = 2;
         } catch (NoSuchFieldError ex15) {
         }

         try {
            idxs[FairySoulStep.StepStatus.RETRY.ordinal()] = 3;
         } catch (NoSuchFieldError ex16) {
         }

         try {
            idxs[FairySoulStep.StepStatus.SKIP.ordinal()] = 4;
         } catch (NoSuchFieldError ex17) {
         }

         secondaryStateIndices = idxs;
      }
   }


   public static enum Phase {
      GUIDE,
      REQUEST,
      WAITING,
      LIMITED,
      NEXT,
      GO,
      TRAVEL,
      ARRIVED,
      STAGE,
      CLICK,
      CONFIRM,
      SPAWN,
      MANA;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public final static class HudContentHolder {
      public static final FairySoulMacroFeature.HudContentHolder INSTANCE = new FairySoulMacroFeature.HudContentHolder();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1468325973, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FairySoulMacroFeature.HudContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            FairySoulHudRenderer.renderContent(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }

   public final static class SoulKey {
      public final String island;
      public final int id;

      public SoulKey(String island2, int id2) {
         this.island = island2;
         this.id = id2;
      }

      public final String getIsland() {
         return this.island;
      }

      public final int getId() {
         return this.id;
      }

      @Override
      public String toString() {
         return "SoulKey(island=" + this.island + ", id=" + this.id + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.island.hashCode();
         return idx * 31 + Integer.hashCode(this.id);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FairySoulMacroFeature.SoulKey)) {
            return false;
         } else {
            FairySoulMacroFeature.SoulKey soulKey = (FairySoulMacroFeature.SoulKey)other;
            return (Objects.equals(this.island, soulKey.island)) && (this.id == soulKey.id);
         }
      }
   }

   public final static class FoundSoulsStore {
      public static final FairySoulMacroFeature.FoundSoulsStore INSTANCE = new FairySoulMacroFeature.FoundSoulsStore();
      public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) FairySoulMacroFeature.FoundSoulsStore::resolveFairysoulsFound));
      public static final Lazy secondaryLazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) FairySoulMacroFeature.FoundSoulsStore::resolveLookupMapSecondary));

      private File resolveLazyValue() {
         Lazy lazy = lazyValue;
         return (File)lazy.getValue();
      }

      private HashMap resolveSecondaryLazy() {
         Lazy lazy = secondaryLazyValue;
         return (HashMap)lazy.getValue();
      }

      public final boolean isStoreReady() {
         return SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT().length() > 0;
      }

      public final Map getEntries() {
         Map map;
         if (this.isStoreReady()) {
            map = (Map)this.resolveSecondaryLazy().get(this.resolveText());
            if (map == null) {
               map = MapsKt.emptyMap();
            }
         } else {
            map = MapsKt.emptyMap();
         }

         return map;
      }

      public final void updateText(String str, Collection collection) {
         if (this.isStoreReady()) {
            Map entries2 = this.getEntries();
            Set set = (Set)entries2.get(str);
            if (set == null) {
               set = SetsKt.emptySet();
            }

            Set set2 = set;
            if (!set2.containsAll(collection)) {
               this.resolveSecondaryLazy().put(this.resolveText(), MapsKt.plus(entries2, TuplesKt.to(str, SetsKt.plus(set2, collection))));
               this.updateSoulsStore();
            }
         }
      }

      private String resolveText() {
         return MinecraftAccessor.getInstance().getUser().getProfileId() + "/" + SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
      }

      private HashMap resolveLookupMap() {

         Object obj;
         try {
            obj = this;
            HashMap map;
            if (((FairySoulMacroFeature.FoundSoulsStore)obj).resolveLazyValue().exists()) {
               Json json = NebulaRuntime.getJSON();
               String str = KotlinStdlib.readText(((FairySoulMacroFeature.FoundSoulsStore)obj).resolveLazyValue(), null, 1);
               json.getSerializersModule();
               map = (HashMap)json.decodeFromString(
                  new HashMapSerializer(
                     StringSerializer.INSTANCE, new LinkedHashMapSerializer(StringSerializer.INSTANCE, new LinkedHashSetSerializer(IntSerializer.INSTANCE))
                  ),
                  str
               );
            } else {
               map = new HashMap();
            }

            obj = KotlinResultUtils.of(map);
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex != null) {
            obj = ex;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to load fairysouls/found.json, starting empty", (Throwable)obj);
         }

         HashMap map2 = new HashMap();
         return (HashMap)(KotlinResultUtils.isFailure(obj) ? map2 : obj);
      }

      private void updateSoulsStore() {

         Object foundSoulsStore;
         try {
            foundSoulsStore = this;
            File parentFile = ((FairySoulMacroFeature.FoundSoulsStore) foundSoulsStore).resolveLazyValue().getParentFile();
            if (parentFile != null) {
               parentFile.mkdirs();
            }

            parentFile = ((FairySoulMacroFeature.FoundSoulsStore) foundSoulsStore).resolveLazyValue();
            Json json = NebulaRuntime.getJSON();
            HashMap map = ((FairySoulMacroFeature.FoundSoulsStore) foundSoulsStore).resolveSecondaryLazy();
            json.getSerializersModule();
            KotlinStdlib.writeText(parentFile, json.encodeToString(
                  new HashMapSerializer(
                     StringSerializer.INSTANCE, new LinkedHashMapSerializer(StringSerializer.INSTANCE, new LinkedHashSetSerializer(IntSerializer.INSTANCE))
                  ),
                  map
               ), null, 2);
            foundSoulsStore = KotlinResultUtils.of(Unit.INSTANCE);
         } catch (Throwable throwable) {
            foundSoulsStore = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(foundSoulsStore);
         if (ex != null) {
            Throwable ex2 = ex;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to save fairysouls/found.json", ex2);
         }
      }

      public static final File resolveFairysoulsFound() {
         return FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "fairysouls/found.json");
      }

      public static final HashMap resolveLookupMapSecondary() {
         return INSTANCE.resolveLookupMap();
      }
   }

   public final static class SuperboomTntAction extends FairySoulStep {
      public static final FairySoulMacroFeature.SuperboomTntAction.Companion COMPANION = new FairySoulMacroFeature.SuperboomTntAction.Companion(null);
      public final BlockPos blockPos;
      public final long timestamp;
      public RotationHandle entry;
      public boolean enabled;
      public static final List items;
      public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

      public SuperboomTntAction(BlockPos blockPos2) {
         super(FairySoulSkipReason.ITEM);
         this.blockPos = blockPos2;
         this.timestamp = KotlinStdlib.monotonicMarkNow();
      }

      @Override
      public FairySoulStep.StepStatus tickStep() {
         if (MinecraftAccessor.getLevel().getBlockState(this.blockPos).isAir()) {
            return FairySoulStep.StepStatus.DONE;
         } else if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(this.timestamp), TIMEOUT_DURATION)
            > 0) {
            return FairySoulStep.StepStatus.RETRY;
         } else if (this.enabled) {
            return FairySoulStep.StepStatus.RUNNING;
         } else {
            Integer intVal = SkyBlockMenuHelper.INSTANCE.findCount(items);
            if (intVal != null) {
               int idx = intVal;
               if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
                  HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
                  return FairySoulStep.StepStatus.RUNNING;
               } else {
                  RotationHandle entry2 = this.entry;
                  if (this.entry == null) {
                     RotationHandle rotationHandle = RotationController.invokeWithDefaults(
                        RotationController.INSTANCE,
                        new BlockAim(this.blockPos),
                        new AimSettings(0.0, true, false, null, null, null, 61, null),
                        false,
                        4,
                        null
                     );
                     this.entry = rotationHandle;
                     entry2 = rotationHandle;
                  }

                  RotationHandle rotationHandle2 = entry2;
                  if (!rotationHandle2.isStatePrimary()) {
                     return FairySoulStep.StepStatus.RUNNING;
                  } else {
                     InputController.INSTANCE.rightClick();
                     this.enabled = true;
                     return FairySoulStep.StepStatus.RUNNING;
                  }
               }
            } else {
               FairySoulStep.StepStatus SKIP = FairySoulStep.StepStatus.SKIP;
               NebulaChatLogger.processTextPrimary(
                  FairySoulMacroFeature.INSTANCE.getMacroName(), "Unable to find any Superboom TNT in the hotbar! Skipping this fairy soul..."
               );
               return SKIP;
            }
         }
      }

      @Override
      public void cancelStep() {
         if (this.entry != null) {
            this.entry.processTarget();
         }
      }

      public static final List getItems() {
         return items;
      }

      static {
         String[] strs = new String[]{"SUPERBOOM_TNT", "INFINITE_SUPERBOOM_TNT"};
         items = CollectionsKt.listOf(strs);
      }

      public static final class Companion {
         public Companion() {
         }

         public final List getItems() {
            return FairySoulMacroFeature.SuperboomTntAction.getItems();
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }
}
