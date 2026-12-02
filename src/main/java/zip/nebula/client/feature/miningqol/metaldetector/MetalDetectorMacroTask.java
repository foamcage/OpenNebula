package zip.nebula.client.feature.miningqol.metaldetector;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.random.Random;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.feature.mining.core.MetalDetectorSample;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class MetalDetectorMacroTask extends SubTaskBase {
   public static final MetalDetectorMacroTask INSTANCE = new MetalDetectorMacroTask();
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(60, DurationUnit.SECONDS);
   public static final Regex DETECTOR_FOUND_REGEX = new Regex("^You found (.+) with your Metal Detector!$");
   public static MetalDetectorMacroTask.Settings settings;
   public static MetalDetectorMacroTask.DetectorPhase stashingTools = MetalDetectorMacroTask.DetectorPhase.SCAN;
   public static final CooldownTimer timeoutTimer = new CooldownTimer(
      DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(80, DurationUnit.MILLISECONDS),
      null
   );
   public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(0, DurationUnit.SECONDS));
   public static final CooldownTimer cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
   public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(
      DurationKt.toDuration(900, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
      null
   );
   public static final CooldownTimer primaryTimeoutTimer = new CooldownTimer(
      DurationKt.toDuration(150, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
      null
   );
   public static final CooldownTimer secondaryTimeoutTimer = new CooldownTimer(
      DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
      null
   );
   public static final CooldownTimer cachedTimeoutTimer = new CooldownTimer(
      DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
      null
   );
   public static final CooldownTimer nextTimeoutTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
   public static final CooldownTimer pendingTimeoutTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
   public static final CooldownTimer targetTimeoutTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
   public static int selectedIndex = -1;
   public static MetalDetectorSample detectorReading;
   public static int counter;
   public static boolean active;
   public static int activeCounter;
   public static BlockPos targetPos;
   public static RotationHandle rotationHandle;
   public static String label;
   public static String activeLabel;
   public static boolean currentActive;

   public static final Unit updateDetectorMacro() {
      currentActive = true;
      return Unit.INSTANCE;
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         settings = null;
         DivanTreasureNavigator.INSTANCE.updateTreasureNavigatorSafe();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         RotationController.INSTANCE.stopIfRunning();
         this.updateDetectorMacroActive();
         BackpackStorageTask.INSTANCE.stopIfRunning();
         HotbarSlotStack.INSTANCE.applyText("metal-detector-macro");
         targetPos = null;
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleResult((Unit)obj, (MetalDetectorMacroTask.Settings)obj2);
   }

   private void handleBlockPos(BlockPos pos) {
      if (CooldownTimer.hasElapsedWithDefaults(currentTimeoutTimer, false, 1, null) && CooldownTimer.hasElapsedWithDefaults(primaryTimeoutTimer, false, 1, null)) {
         if (!this.shouldDetectorMacro() && this.isDetectorMacro() && MinecraftAccessor.getPlayer().onGround()) {
            int idx = activeCounter++;
            currentTimeoutTimer.reset();
            targetPos = pos;
         }
      }
   }

   public static final void updateDetectorMacroNow() {
      if (stashingTools == MetalDetectorMacroTask.DetectorPhase.CLAIM) {
         INSTANCE.updateDetectorMacroNext();
      }
   }

   private Vec3 resolvePosition() {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      byte sizeDp = 8;

      for (int i = 0; i < sizeDp; i++) {
         double value = Random.Default.nextDouble(Math.PI * 2);
         double value2 = Random.Default.nextDouble(4.0, 7.0);
         Vec3 vec2 = MetalDetectorSolver.INSTANCE
            .resolvePosition((int)Math.floor(vec.x + Math.cos(value) * value2), (int)Math.floor(vec.y), (int)Math.floor(vec.z + Math.sin(value) * value2));
         if (vec2 != null) {
            return vec2;
         }
      }

      return null;
   }

   private boolean shouldDetectorMacro() {
      return PathfindingEngine.INSTANCE.hasPathfindingEngine() || EtherwarpExecutorTask.INSTANCE.isRunning();
   }

   private boolean shouldDetectorMacroNow() {
      if (active) {
         if (!CooldownTimer.hasElapsedWithDefaults(secondaryTimeoutTimer, false, 1, null)) {
            return false;
         } else {
            active = false;
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, selectedIndex, "metal-detector-macro", null, 4, null);
            pendingTimeoutTimer.reset();
            return false;
         }
      } else if (!CooldownTimer.hasElapsedWithDefaults(pendingTimeoutTimer, false, 1, null)) {
         return true;
      } else {
         int idx = counter++;
         if (idx >= 3) {
            return this.hasText("The Metal Detector isn't giving any readings");
         } else {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, (selectedIndex + 1) % 8, "metal-detector-macro", null, 4, null);
            active = true;
            secondaryTimeoutTimer.reset();
            return false;
         }
      }
   }

   private boolean canBlockPos(BlockPos pos) {
      return WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof ChestBlock
         && Rotation.Companion.applyWithDefaults(
               Rotation.COMPANION,
               pos,
               MinecraftAccessor.getPlayer().blockInteractionRange(),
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
            != null;
   }

   private void updateDetectorMacroSafe() {
      BlockPos pos = this.resolveBlockPos();
      if (pos == null) {
         this.updateDetectorMacroActive();
         DivanTreasureNavigator.INSTANCE.updateTreasureNavigatorNow();
         this.handleDetectorPhase(MetalDetectorMacroTask.DetectorPhase.SCAN);
      } else {
         BlockPos pos2 = pos;
         if (this.canBlockPos(pos2) && !DivanTreasureNavigator.INSTANCE.getTRACKED_SET().contains(MinecraftAccessor.getPlayer().blockPosition())) {
            DivanTreasureNavigator.INSTANCE.updateTreasureNavigatorNow();
            activeCounter = 0;
            this.handleDetectorPhase(MetalDetectorMacroTask.DetectorPhase.CLAIM);
         } else {
            switch (DivanTreasureNavigator.INSTANCE.resolveStepOutcome(pos2, this.resolveDetectorPhase())) {
               case MOVING:
                  this.updateDetectorMacroActive();
                  activeTimeoutTimer.reset();
                  break;
               case ARRIVED:
                  rotationHandle = RotationController.invokeWithDefaults(
                     RotationController.INSTANCE,
                     new BlockAim(pos2, MinecraftAccessor.getPlayer().blockInteractionRange()),
                     new AimSettings(settings.getRotationSpeed()),
                     false,
                     4,
                     null
                  );
                  if (WorldUtils.getBlockStateOrCached(pos2).getBlock() instanceof ChestBlock
                     || KotlinStdlib.durationCompare(activeTimeoutTimer.getElapsedDuration(), DurationKt.toDuration(4, DurationUnit.SECONDS)) > 0) {
                     DivanTreasureNavigator.INSTANCE.updateTreasureNavigator();
                  }
                  break;
               case FAILED:
                  this.updateDetectorMacroActive();
                  this.hasText("Couldn't reach the treasure at " + pos2.toShortString());
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   private boolean hasDetectorMacro() {
      List list = settings != null ? settings.getStash() : null;
      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      List list2 = list;
      if (list2.isEmpty()) {
         return false;
      } else {
         List itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
         Iterable iterable = list2;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               Pair pair = (Pair)obj;
               ScavengedToolSpec scavengedToolSpec = (ScavengedToolSpec)pair.component1();
               Iterable iterable2 = itemsFallback;
               boolean matched;
               if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                  matched = false;
               } else {
                  Iterator it2 = iterable2.iterator();

                  matched = false;
                  while (it2.hasNext()) {

                     Object item = it2.next();
                     ItemStack stack = (ItemStack)item;
                     if (scavengedToolSpec.canItemStack(stack)) {
                        matched = true;
                        break;
                     }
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

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         targetPos = null;
         if ((stashingTools == MetalDetectorMacroTask.DetectorPhase.CLAIM || timeoutTimer.hasElapsed(true))
            && MinecraftAccessor.getInstance().gui.screen() == null) {
            String str = label;
            if (str != null) {
               INSTANCE.handleText(str);
            } else if (this.shouldDetectorMacroDirect()) {
               switch (stashingTools) {
                  case SCAN:
                     this.updateDetectorMacroFast();
                     break;
                  case TRAVEL:
                     this.updateDetectorMacroSafe();
                     break;
                  case CLAIM:
                     this.updateDetectorMacroCached();
                     break;
                  case CLAIMED:
                     if (CooldownTimer.hasElapsedWithDefaults(cachedTimeoutTimer, false, 1, null)) {
                        if (this.hasDetectorMacro()) {
                           this.updateDetectorMacroDirect();
                        } else {
                           this.handleDetectorPhase(MetalDetectorMacroTask.DetectorPhase.SCAN);
                        }
                     }
                     break;
                  case STASH:
                     this.updateDetectorMacroFallback();
                     break;
                  default:
                     throw new NoWhenBranchMatchedException();
               }
            }
         }
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning()) {
         MatchResult match = DETECTOR_FOUND_REGEX.matchEntire(StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString());
         if (match != null) {
            MatchResult match2 = match;
            label = (String)match2.getGroupValues().get(1);
         }
      }
   }

   private void updateDetectorMacroDirect() {
      DivanTreasureNavigator.INSTANCE.updateTreasureNavigatorNow();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      currentActive = false;
      activeLabel = null;
      this.handleDetectorPhase(MetalDetectorMacroTask.DetectorPhase.STASH);
      Iterable stash = settings.getStash();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(stash, 10));

      for (Object item : stash) {
         Pair pair = (Pair)item;
         ScavengedToolSpec scavengedToolSpec = (ScavengedToolSpec)pair.component1();
         List list2 = (List)pair.component2();
         list.add(new BackpackStorageTask.SecondaryActionEntry(scavengedToolSpec.getActiveLabel(), list2, ((kotlin.jvm.functions.Function1) (_a0) -> ((ScavengedToolSpec)(scavengedToolSpec)).canItemStack(((ItemStack) _a0)))));
      }

      List list3 = (List)list;
      BackpackStorageTask.INSTANCE.processItems(list3, new BackpackStorageTask.PrimaryActionEntry(((kotlin.jvm.functions.Function0) MetalDetectorMacroTask::updateDetectorMacro), ((kotlin.jvm.functions.Function1) str -> MetalDetectorMacroTask.handleTextNow((java.lang.String) str))));
   }

   private boolean shouldDetectorMacroSafe() {
      String[] strs = new String[]{"DWARVEN_METAL_DETECTOR"};
      Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
      if (intVal == null) {
         return this.hasText("Metal Detector is no longer in the hotbar");
      } else {
         int idx = intVal;
         if (idx != selectedIndex
            || !HotbarSlotStack.INSTANCE.isText("metal-detector-macro")
            || !this.shouldDetectorMacro() && !HotbarSlotStack.INSTANCE.isTextPrimary("metal-detector-macro")) {
            selectedIndex = idx;
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "metal-detector-macro", null, 4, null);
         }

         return true;
      }
   }

   private BlockPos resolveBlockPos() {
      MetalDetectorSolver.TriangulationEstimate triangulationEstimate = MetalDetectorSolver.INSTANCE.getTriangulationEstimate();
      MetalDetectorSolver.TriangulationEstimate triangulationEstimate2 = triangulationEstimate.isTriangulationEstimate() ? triangulationEstimate : null;
      return triangulationEstimate2 != null ? triangulationEstimate2.getTargetPos() : null;
   }

   @Subscribe
   public final void onPre(HandleKeybindsEvent.Pre pre) {
      if (targetPos != null) {
         BlockPos pos = targetPos;
         targetPos = null;
         double value = MinecraftAccessor.getPlayer().blockInteractionRange();
         HitResult hitResult = MinecraftAccessor.getPlayer().pick(Math.max(value, MinecraftAccessor.getPlayer().entityInteractionRange()), 1.0F, false);
         if (hitResult instanceof BlockHitResult) {
            BlockHitResult blockHitResult = (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null);
            if (blockHitResult.getType() == HitResult.Type.BLOCK
               && Objects.equals(blockHitResult.getBlockPos(), pos)
               && blockHitResult.getLocation().closerThan(MinecraftAccessor.getPlayer().getEyePosition(), value)) {
               PlayerInteractionUtil.startDestroyBlock(blockHitResult);
            }
         }
      }
   }

   public final String getText() {
      return stashingTools == MetalDetectorMacroTask.DetectorPhase.SCAN && MetalDetectorSolver.INSTANCE.getTriangulationEstimate().getEstimateConfidence() == MetalDetectorSolver.EstimateConfidence.AMBIGUOUS
         ? "Narrowing down (" + MetalDetectorSolver.INSTANCE.getTriangulationEstimate().getCounter() + " spots)"
         : (
            stashingTools == MetalDetectorMacroTask.DetectorPhase.SCAN
               ? "Scanning"
               : (
                  stashingTools == MetalDetectorMacroTask.DetectorPhase.TRAVEL
                     ? (DivanTreasureNavigator.INSTANCE.isTreasureNavigator() ? "Etherwarping" : "Going to chest")
                     : (
                        stashingTools == MetalDetectorMacroTask.DetectorPhase.CLAIM
                           ? "Claiming"
                           : (stashingTools == MetalDetectorMacroTask.DetectorPhase.STASH ? "Stashing tools" : "Claimed")
                     )
               )
         );
   }

   private void updateDetectorMacroFast() {
      MetalDetectorSolver.TriangulationEstimate triangulationEstimate = MetalDetectorSolver.INSTANCE.getTriangulationEstimate();
      if (triangulationEstimate.isTriangulationEstimate()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         this.handleDetectorPhase(MetalDetectorMacroTask.DetectorPhase.TRAVEL);
      } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         if (targetTimeoutTimer.hasElapsed(true) && this.hasDetectorMacro()) {
            this.updateDetectorMacroDirect();
         } else {
            Vec3 vec;
            label73:
            if (!Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Mines of Divan")) {
               if (detectorReading != null) {
                  List samplePositions = detectorReading.getSamplePositions();
                  if (samplePositions != null) {
                     vec = (Vec3)CollectionsKt.last(samplePositions);
                     if (vec != null) {
                        break label73;
                     }
                  }
               }

               vec = this.resolvePosition();
               if (vec == null) {
                  return;
               }
            } else {
               if (!this.shouldDetectorMacroNow()) {
                  return;
               }

               MetalDetectorSample detectorReading2 = MetalDetectorSolver.INSTANCE.getDetectorReading();
               if (detectorReading2 == null) {
                  return;
               }

               MetalDetectorSample metalDetectorSample = detectorReading2;
               if (triangulationEstimate.getEstimateConfidence() != MetalDetectorSolver.EstimateConfidence.AMBIGUOUS
                  || !metalDetectorSample.isSingleSample()
                  || ((Vec3)metalDetectorSample.getSamplePositions().get(0)).distanceTo(MinecraftAccessor.getPlayer().position()) > 0.3) {
                  return;
               }

               vec = MetalDetectorSolver.INSTANCE.getTARGET_POSITION();
               if (vec == null) {
                  vec = this.resolvePosition();
                  if (vec == null) {
                     return;
                  }
               }
            }

            Vec3 vec2 = vec;
            PathfindingEngine.handlePathfindingEngineAlt(
               PathfindingEngine.INSTANCE,
               SpatialTargetFactory.fromVec3(vec2),
               null,
               new PathfindingEngine.Settings(new WalkSettings(
                     new PathRotationSettings(0.0, 0.0, 0.0, 0.0, settings.getRotationSpeed(), 0.0, false, 111, null),
                     false,
                     null,
                     false,
                     false,
                     false,
                     null,
                     null,
                     false,
                     0.0,
                     null,
                     2046,
                     null
                  )),
               null,
               10,
               null
            );
         }
      }
   }

   private void updateDetectorMacroCached() {
      BlockPos pos = this.resolveBlockPos();
      if (pos == null || !this.canBlockPos(pos)) {
         RotationController.INSTANCE.stopIfRunning();
         this.updateDetectorMacroActive();
         this.handleDetectorPhase(pos == null ? MetalDetectorMacroTask.DetectorPhase.SCAN : MetalDetectorMacroTask.DetectorPhase.TRAVEL);
      } else if (activeCounter >= 4) {
         this.updateDetectorMacroNext();
      } else {
         RotationHandle rotationHandle2 = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(pos, MinecraftAccessor.getPlayer().blockInteractionRange()),
            new AimSettings(settings.getRotationSpeed(), true, false, null, ((Runnable) MetalDetectorMacroTask::updateDetectorMacroNow), null, 44, null),
            false,
            4,
            null
         );
         rotationHandle = rotationHandle2;
         if (rotationHandle2.isState()) {
            this.handleBlockPos(pos);
         }
      }
   }

   private boolean shouldDetectorMacroDirect() {
      if (MetalDetectorSolver.INSTANCE.isMetalDetector()) {
         nextTimeoutTimer.reset();
      } else if (CooldownTimer.hasElapsedWithDefaults(nextTimeoutTimer, false, 1, null)) {
         return this.hasText("Left the Mines of Divan");
      }

      if (stashingTools == MetalDetectorMacroTask.DetectorPhase.STASH) {
         cooldownTimer.reset();
      }

      if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
         return this.hasText("No chest claimed in " + KotlinStdlib.durationInWholeSeconds(TIMEOUT_DURATION) + "s");
      } else if (!PathfindingMapCache.INSTANCE.isActive()) {
         return false;
      } else {
         if (!this.isDetectorMacro() || !Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Mines of Divan")) {
            pendingTimeoutTimer.reset();
         }

         MetalDetectorSample detectorReading2 = MetalDetectorSolver.INSTANCE.getDetectorReading();
         if (detectorReading2 != null) {
            MetalDetectorSample metalDetectorSample = detectorReading2;
            detectorReading2 = metalDetectorSample != detectorReading ? metalDetectorSample : null;
            if ((metalDetectorSample != detectorReading ? metalDetectorSample : null) != null) {
               MetalDetectorSample metalDetectorSample2 = detectorReading2;
               detectorReading = metalDetectorSample2;
               pendingTimeoutTimer.reset();
               counter = 0;
            }
         }

         return this.shouldDetectorMacroSafe();
      }
   }

   private DivanTreasureNavigator.NavigationOptions resolveDetectorPhase() {
      return new DivanTreasureNavigator.NavigationOptions(settings.getTravel(), settings.getRotationSpeed());
   }

   public void handleResult(Unit unit, MetalDetectorMacroTask.Settings settings2) {
      this.stopIfRunning();
      settings = settings2;
      this.setRunning(true);
      selectedIndex = -1;
      active = false;
      activeCounter = 0;
      targetPos = null;
      label = null;
      counter = 0;
      this.handleDetectorPhase(MetalDetectorMacroTask.DetectorPhase.SCAN);
      cooldownTimer.reset();
      pendingTimeoutTimer.reset();
      nextTimeoutTimer.reset();
   }

   private void updateDetectorMacroActive() {
      if (rotationHandle != null) {
         rotationHandle.processTarget();
      }

      rotationHandle = null;
   }

   private void handleDetectorPhase(MetalDetectorMacroTask.DetectorPhase detectorPhase) {
      if (detectorPhase == MetalDetectorMacroTask.DetectorPhase.SCAN && stashingTools != MetalDetectorMacroTask.DetectorPhase.SCAN) {
         pendingTimeoutTimer.reset();
      }

      if (detectorPhase == MetalDetectorMacroTask.DetectorPhase.CLAIM && stashingTools != MetalDetectorMacroTask.DetectorPhase.CLAIM) {
         primaryTimeoutTimer.reset();
      }

      stashingTools = detectorPhase;
      activeTimeoutTimer.reset();
   }

   public void handleResultNow(Unit unit, MetalDetectorMacroTask.Settings settings2) {
      if (!this.isRunning()) {
         this.handleResult(unit, settings2);
      } else {
         settings = settings2;
      }
   }

   private void handleText(String str) {
      label = null;
      if (settings != null) {
         Function2 onClaimCallback = settings.getOnClaimCallback();
         if (onClaimCallback != null) {
            onClaimCallback.invoke(str, (double)KotlinStdlib.durationInWholeMillis(cooldownTimer.getElapsedDuration()) / 1000.0);
         }
      }

      DivanTreasureNavigator.INSTANCE.updateTreasureNavigatorSafe();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      activeCounter = 0;
      cooldownTimer.reset();
      cachedTimeoutTimer.reset();
      this.handleDetectorPhase(MetalDetectorMacroTask.DetectorPhase.CLAIMED);
   }

   private boolean hasText(String str) {
      Function1 callback = settings != null ? settings.getFailCallback() : null;
      this.stopTask();
      if (callback != null) {
         callback.invoke(str);
      }

      return false;
   }

   private boolean isDetectorMacro() {
      return selectedIndex >= 0
         && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == selectedIndex
         && !HotbarSwapManager.INSTANCE.isState();
   }

   private void updateDetectorMacroNext() {
      RotationController.INSTANCE.stopIfRunning();
      this.updateDetectorMacroActive();
      DivanTreasureNavigator.INSTANCE.updateTreasureNavigator();
      this.handleDetectorPhase(MetalDetectorMacroTask.DetectorPhase.TRAVEL);
   }

   public static final Unit handleTextNow(String str) {
      activeLabel = str;
      return Unit.INSTANCE;
   }

   private void updateDetectorMacroFallback() {
      String str = activeLabel;
      if (str != null) {
         INSTANCE.hasText("Couldn't stash tools: " + str);
      } else {
         if (currentActive
            || !BackpackStorageTask.INSTANCE.isRunning()
               && KotlinStdlib.durationCompare(activeTimeoutTimer.getElapsedDuration(), DurationKt.toDuration(2, DurationUnit.SECONDS)) > 0) {
            this.handleDetectorPhase(MetalDetectorMacroTask.DetectorPhase.SCAN);
         }
      }
   }

   public static final class Settings {
      public final MacroTravelSettings travel;
      public final double rotationSpeed;
      public final List stash;
      public final Function2 onClaimCallback;
      public final Function1 failCallback;
      public static final int COUNTER = MacroTravelSettings.COUNT;

      public final double getRotationSpeed() {
         return this.rotationSpeed;
      }

      public final Function2 getOnClaimCallback() {
         return this.onClaimCallback;
      }

      public final MacroTravelSettings getTravel() {
         return this.travel;
      }

      public Settings(MacroTravelSettings macroTravelSettings, double doubleVal, List list, Function2 block, Function1 callback, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 4) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((idx & 8) != 0) {
            block = ((kotlin.jvm.functions.Function2) (str, number) -> MetalDetectorMacroTask.Settings.handleText((java.lang.String) str, KotlinReflectBridge.unboxDouble(number)));
         }

         this(macroTravelSettings, doubleVal, list, block, callback);
      }

      public Settings(MacroTravelSettings travel2, double rotationSpeed2, List stash2, Function2 onClaimCallback2, Function1 failCallback2) {
         super();
         this.travel = travel2;
         this.rotationSpeed = rotationSpeed2;
         this.stash = stash2;
         this.onClaimCallback = onClaimCallback2;
         this.failCallback = failCallback2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MetalDetectorMacroTask.Settings)) {
            return false;
         } else {
            MetalDetectorMacroTask.Settings settings2 = (MetalDetectorMacroTask.Settings)other;
            if (!Objects.equals(this.travel, settings2.travel)) {
               return false;
            } else if (Double.compare(this.rotationSpeed, settings2.rotationSpeed) != 0) {
               return false;
            } else if (!Objects.equals(this.stash, settings2.stash)) {
               return false;
            } else {
               return (Objects.equals(this.onClaimCallback, settings2.onClaimCallback)) && (Objects.equals(this.failCallback, settings2.failCallback));
            }
         }
      }

      @Override
      public String toString() {
         Function1 failCallback2 = this.failCallback;
         Function2 onClaimCallback2 = this.onClaimCallback;
         List stash2 = this.stash;
         double rotationSpeed2 = this.rotationSpeed;
         MacroTravelSettings travel2 = this.travel;
         return "Settings(travel=" + travel2 + ", rotationSpeed=" + rotationSpeed2 + ", stash=" + stash2 + ", onClaimCallback=" + onClaimCallback2 + ", failCallback=" + failCallback2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.travel.hashCode();
         idx = idx * 31 + Double.hashCode(this.rotationSpeed);
         idx = idx * 31 + this.stash.hashCode();
         idx = idx * 31 + this.onClaimCallback.hashCode();
         return idx * 31 + this.failCallback.hashCode();
      }

      public final Function1 getFailCallback() {
         return this.failCallback;
      }

      public static final Unit handleText(String str, double doubleVal) {
         return Unit.INSTANCE;
      }

      public final List getStash() {
         return this.stash;
      }
   
      public Settings(MacroTravelSettings macroTravelSettings, double doubleVal, kotlin.jvm.functions.Function1 callback) {
         this(macroTravelSettings, doubleVal, (java.util.List) null, (kotlin.jvm.functions.Function2) null, callback, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}



   public static enum DetectorPhase {
      SCAN,
      TRAVEL,
      CLAIM,
      CLAIMED,
      STASH;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
