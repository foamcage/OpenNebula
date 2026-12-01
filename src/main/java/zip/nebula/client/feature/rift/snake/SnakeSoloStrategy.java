package zip.nebula.client.feature.rift.snake;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.TimeMark;
import zip.nebula.client.util.pathfinding.walk.WalkTaskRunner;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
import zip.nebula.client.feature.rift.bacte.AutonullCombatHandler;
public final class SnakeSoloStrategy implements LivingSnakeStrategy {
   public final String label = LivingMetalSnakeMacroFeature.INSTANCE.getMacroName();
   public SnakeSoloStrategy.SoloState soloState;
   public LivingMetalSnakeTracker livingSnake;
   public int counter;
   public int activeCounter;
   public final Set trackedSet;
   public int currentCounter;
   public int primaryCounter;
   public int secondaryCounter;
   public int cachedCounter;
   public int nextCounter;
   public boolean active;
   public boolean currentActive;
   public int pendingCounter;
   public boolean primaryActive;
   public final SnakeCalmController snakeCalmController;
   public final SnakeBlockBreaker snakeBlockBreaker;
   public final WalkTaskRunner walkGoalTracker;
   public final SnakeWalkController snakeWalkController;
   public final LivingCaveFloorNavigator livingCaveHelper;
   public final WalkTaskRunner activeWalkGoalTracker;
   public final com.github.benmanes.caffeine.cache.Cache lookupCache;

   public SnakeSoloStrategy(LivingMetalSnakeTracker livingSnake2) {
      this.soloState = livingSnake2 != null ? SnakeSoloStrategy.SoloState.Approach : SnakeSoloStrategy.SoloState.Pick;
      this.livingSnake = livingSnake2;
      this.trackedSet = new LinkedHashSet();
      this.snakeCalmController = new SnakeCalmController();
      this.snakeBlockBreaker = new SnakeBlockBreaker(this.label);
      this.walkGoalTracker = new WalkTaskRunner(this.label);
      this.snakeWalkController = new SnakeWalkController(this.label);
      this.livingCaveHelper = new LivingCaveFloorNavigator(this.label);
      this.activeWalkGoalTracker = new WalkTaskRunner(this.label);
      this.lookupCache = Caffeine.newBuilder().expireAfterWrite(30L, TimeUnit.SECONDS).build();
   }

   public SnakeSoloStrategy(LivingMetalSnakeTracker livingMetalSnakeTracker, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         livingMetalSnakeTracker = null;
      }

      this(livingMetalSnakeTracker);
   }

   private void handleSoloState(SnakeSoloStrategy.SoloState soloState2) {
      if (this.soloState != soloState2) {
         NebulaChatLogger.logText(this.label, "Solo: " + this.soloState + " -> " + soloState2);
      }

      this.soloState = soloState2;
   }

   @Override
   public LivingMetalSnakeTracker getActiveSnake() {
      return this.livingSnake;
   }

   @Override
   public boolean isEngaged() {
      return this.soloState == SnakeSoloStrategy.SoloState.Calm
         || this.soloState == SnakeSoloStrategy.SoloState.Mine
         || this.snakeCalmController.isActive()
         || this.livingCaveHelper.hasState();
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Override
   public String getStatusText() {
      return switch (this.soloState) {
         case Pick -> "Looking for a snake";
         case Approach -> {
            String _s = this.livingCaveHelper.getText();
            yield _s != null ? _s : "Walking to a snake";
         }
         case Calm -> "Calming the snake";
         case Mine -> this.walkGoalTracker.getBlockPos() != null ? "Walking to the next block" : "Mining the snake";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @Override
   public void tick() {
      LivingMetalSnakeTracker activeSnake = this.getActiveSnake();
      if (activeSnake != null) {
         activeSnake.processTarget();
         if (activeSnake.isStateSecondary()) {
            handleIsGone(this, activeSnake, null, 2, null);
            return;
         }
      }

      switch (this.soloState) {
         case Pick:
            this.updateSoloStrategy();
            break;
         case Approach:
            if (activeSnake == null) {
               this.updateSoloStrategy();
               return;
            }

            this.handleLivingMetalSnakeTracker(activeSnake);
            break;
         case Calm:
            if (activeSnake == null) {
               this.updateSoloStrategy();
               return;
            }

            this.handleLivingMetalSnakeTrackerNow(activeSnake);
            break;
         case Mine:
            if (activeSnake == null) {
               this.updateSoloStrategy();
               return;
            }

            this.handleLivingMetalSnakeTrackerSafe(activeSnake);
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   private void updateSoloStrategy() {
      if (this.shouldSoloStrategyNow()) {
         LivingMetalSnake livingMetalSnake2 = SnakePositioningSolver.INSTANCE.selectBestSnake(null, null, ((kotlin.jvm.functions.Function1) livingMetalSnake -> SnakeSoloStrategy.hasSnakeSoloStrategy(this, (LivingMetalSnake) livingMetalSnake)));
         if (livingMetalSnake2 != null) {
            LivingMetalSnake livingMetalSnake3 = livingMetalSnake2;
            LivingMetalSnakeTracker livingMetalSnakeTracker = new LivingMetalSnakeTracker(livingMetalSnake3);
            this.livingSnake = livingMetalSnakeTracker;
            NebulaChatLogger.logText(this.label, "Solo picked " + SnakePositioningSolver.INSTANCE.formatSnakeSummary(livingMetalSnakeTracker.getItems()) + " " + livingMetalSnakeTracker.getText());
            this.handleSoloState(SnakeSoloStrategy.SoloState.Approach);
         }
      }
   }

   private void handleLivingMetalSnakeTracker(LivingMetalSnakeTracker livingMetalSnakeTracker) {
      switch (this.livingCaveHelper.resolveCAVEEnum(livingMetalSnakeTracker.getCAVE())) {
         case THERE:
            AutonullCombatHandler.NearbyPlayerThreat nearbyPlayerThreat = AutonullCombatHandler.INSTANCE.resolveNearbyPlayerThreat(livingMetalSnakeTracker.getItems());
            if (nearbyPlayerThreat != null) {
               this.handleSoloLeaves(livingMetalSnakeTracker, nearbyPlayerThreat.formatText());
               return;
            } else {
               Integer snakeTools = LivingSnakeTools.INSTANCE.getSnakeTools();
               if (snakeTools == null) {
                  LivingMetalSnakeMacroFeature.INSTANCE.setNo("Frozen Water Pungi");
                  return;
               } else {
                  int idx = snakeTools;
                  int index = SnakePositioningSolver.countReachableBlocksDefault(SnakePositioningSolver.INSTANCE, livingMetalSnakeTracker.getItems(), null, 0.0, 6, null);
                  if (index != livingMetalSnakeTracker.getCount() && (!this.walkGoalTracker.isEnabled() || !livingMetalSnakeTracker.isStatePrimary())) {
                     BlockPos pos = (BlockPos)livingMetalSnakeTracker.getItems().get(livingMetalSnakeTracker.getCount() / 2);
                     boolean flag = this.canLivingMetalSnakeTracker(livingMetalSnakeTracker, idx, pos, ((kotlin.jvm.functions.Function1) callback -> SnakeSoloStrategy.resolveBlockPos(livingMetalSnakeTracker, this, (kotlin.jvm.functions.Function1) callback)));
                     this.primaryCounter = flag ? 0 : this.primaryCounter + 1;
                     this.nextCounter = flag && this.cachedCounter < livingMetalSnakeTracker.getCount() ? this.nextCounter + 1 : 0;
                     if (this.primaryCounter >= 20) {
                        this.handleSoloLeaves(livingMetalSnakeTracker, "no spot reaches it");
                     } else if (this.nextCounter >= 300) {
                        this.handleSoloLeaves(livingMetalSnakeTracker, "no spot reaches all of it");
                     }

                     return;
                  } else {
                     this.walkGoalTracker.resetState();
                     NebulaChatLogger.logText(this.label, "Solo: " + index + " of " + livingMetalSnakeTracker.getCount() + " blocks in reach");
                     this.handleSoloState(SnakeSoloStrategy.SoloState.Calm);
                     this.handleLivingMetalSnakeTrackerNow(livingMetalSnakeTracker);
                     return;
                  }
               }
            }
         case GOING:
            this.walkGoalTracker.resetState();
            this.snakeCalmController.updateSnakeCalmNow();
            return;
         case FAILED:
            this.handleSoloLeaves(livingMetalSnakeTracker, "can't get to the " + livingMetalSnakeTracker.getCAVE().getLabel() + " floor");
            return;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   private BlockPos resolveBlockPos(LivingMetalSnakeTracker livingMetalSnakeTracker) {
      List list = CollectionsKt.asReversed(livingMetalSnakeTracker.getItems());
      List list2 = !livingMetalSnakeTracker.isStatePrimary() && livingMetalSnakeTracker.getCount() != 1 ? CollectionsKt.drop(list, 1) : list;
      Iterable iterable = list2;
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            BlockPos pos = (BlockPos)item;
            if (!matchesSnakeSoloStrategy(this, pos)) {
               continue;
            }

            obj = item;
            break;
         }

      return (BlockPos)obj;
   }

   private void handleLivingMetalSnakeTrackerNow(LivingMetalSnakeTracker livingMetalSnakeTracker) {
      Integer snakeTools = LivingSnakeTools.INSTANCE.getSnakeTools();
      if (snakeTools == null) {
         LivingMetalSnakeMacroFeature.INSTANCE.setNo("Frozen Water Pungi");
      } else {
         int idx = snakeTools;
         BlockPos pos = this.resolveBlockPos(livingMetalSnakeTracker);
         if (pos == null) {
            this.snakeCalmController.updateSnakeCalm();
            this.snakeWalkController.updateSnakeWalk();
            this.activeWalkGoalTracker.resetState();
            this.counter = 0;
            this.activeCounter = 0;
            this.currentCounter++;
            if (this.currentCounter >= 10) {
               this.currentCounter = 0;
               this.handleSoloState(SnakeSoloStrategy.SoloState.Approach);
            }
         } else {
            this.currentCounter = 0;
            if (!livingMetalSnakeTracker.isStatePrimary()) {
               this.currentActive = false;
            }

            boolean flag = livingMetalSnakeTracker.isStatePrimary() && this.isLivingMetalSnakeTracker(livingMetalSnakeTracker);
            if (livingMetalSnakeTracker.isStatePrimary() && !flag) {
               this.snakeWalkController.handleLivingMetalSnakeTracker(livingMetalSnakeTracker, pos);
            }

            if (!LivingSnakeTools.INSTANCE.isSnakeTools(idx)) {
               this.snakeCalmController.setBlockPos(pos);
            } else {
               boolean matched = this.canLivingMetalSnakeTracker(livingMetalSnakeTracker, pos);
               this.counter = matched && livingMetalSnakeTracker.isStatePrimary() ? this.counter + 1 : 0;
               if (matched && !livingMetalSnakeTracker.isStatePrimary()) {
                  this.activeCounter++;
                  if (this.activeCounter >= 60) {
                     this.handleLivingMetalSnakeTracker(livingMetalSnakeTracker, pos);
                     return;
                  }
               }

               if (this.counter >= 5 && !flag) {
                  this.snakeCalmController.updateSnakeCalm();
                  this.counter = 0;
                  this.activeCounter = 0;
                  this.handleSoloState(SnakeSoloStrategy.SoloState.Mine);
               }
            }
         }
      }
   }

   private boolean isLivingMetalSnakeTracker(LivingMetalSnakeTracker livingMetalSnakeTracker) {
      if (livingMetalSnakeTracker.getCount() == 2 && !this.currentActive) {
         if (SnakePositioningSolver.countReachableBlocksDefault(SnakePositioningSolver.INSTANCE, livingMetalSnakeTracker.getItems(), null, 0.0, 6, null) == 2) {
            if (this.pendingCounter > 0) {
               NebulaChatLogger.logText(this.label, "Solo: the head and the tail in reach after " + (double)this.pendingCounter / 20.0 + " s");
            }

            return this.shouldSoloStrategy();
         } else {
            this.pendingCounter++;
            if (this.pendingCounter > 60) {
               NebulaChatLogger.logText(this.label, "Solo: no spot with the head and the tail in reach after 3 s, breaking from here");
               return this.shouldSoloStrategy();
            } else {
               this.snakeWalkController.updateSnakeWalk();
               boolean flag = WalkTaskRunner.matchesWalkTaskRunner(this.activeWalkGoalTracker, livingMetalSnakeTracker.getBlockPosPrimary(), null, false, ((kotlin.jvm.functions.Function1) callback -> SnakeSoloStrategy.resolveBlockPos(livingMetalSnakeTracker, (kotlin.jvm.functions.Function1) callback)), 2, null);
               if (!flag) {
                  NebulaChatLogger.logText(this.label, "Solo: no spot reaches both the head and the tail, breaking from here");
                  return this.shouldSoloStrategy();
               } else {
                  if (this.pendingCounter == 1) {
                     NebulaChatLogger.logText(this.label, "Solo: the head and one block left, stepping to where both can be broken");
                  }

                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   private boolean shouldSoloStrategy() {
      this.currentActive = true;
      this.pendingCounter = 0;
      this.activeWalkGoalTracker.resetState();
      return false;
   }

   private boolean canLivingMetalSnakeTracker(LivingMetalSnakeTracker livingMetalSnakeTracker, BlockPos pos2) {
      boolean flag = this.snakeCalmController.canBlockPos(pos2, ((kotlin.jvm.functions.Function1) pos -> SnakeSoloStrategy.matchesLivingMetalSnakeTracker(livingMetalSnakeTracker, (BlockPos) pos)));
      if (flag && !this.primaryActive) {
         this.primaryActive = true;
         String str = Objects.equals(pos2, livingMetalSnakeTracker.getBlockPos()) ? "head" : (Objects.equals(pos2, livingMetalSnakeTracker.getBlockPosPrimary()) ? "tail" : "body");
         String label2 = this.label;
         String text = "%.2f";
         Object[] objs = new Object[]{MinecraftAccessor.getPlayer().getEyePosition().distanceTo(WorldUtils.centerOf(pos2))};
         String formatted = String.format(text, objs);
         SnakeSoloStrategy.SoloState soloState2 = this.soloState;
         String text2 = formatted;
         NebulaChatLogger.logText(label2, "Pungi on the snake's " + str + " from " + text2 + " blocks during " + soloState2);
      }

      return flag;
   }

   private boolean canLivingMetalSnakeTracker(LivingMetalSnakeTracker livingMetalSnakeTracker, int idx, BlockPos pos, Function1 callback) {
      BlockPos pos2 = this.resolveBlockPos(livingMetalSnakeTracker);
      if (pos2 == null) {
         this.snakeCalmController.updateSnakeCalmNow();
      } else if (LivingSnakeTools.INSTANCE.isSnakeTools(idx)) {
         this.canLivingMetalSnakeTracker(livingMetalSnakeTracker, pos2);
      } else {
         this.snakeCalmController.setBlockPos(pos2);
      }

      return WalkTaskRunner.matchesWalkTaskRunner(this.walkGoalTracker, pos, null, pos2 == null, callback, 2, null);
   }

   private void handleLivingMetalSnakeTracker(LivingMetalSnakeTracker livingMetalSnakeTracker, BlockPos pos) {
      this.snakeCalmController.updateSnakeCalm();
      this.counter = 0;
      this.activeCounter = 0;
      this.trackedSet.add(pos);
      if (this.trackedSet.size() > 2) {
         this.handleSoloLeaves(livingMetalSnakeTracker, "it doesn't calm under the Pungi");
      } else {
         NebulaChatLogger.logText(
            this.label, "Solo: the snake didn't calm with the Pungi on " + pos.toShortString() + " for 3 s, trying another block"
         );
      }
   }

   private void handleLivingMetalSnakeTrackerSafe(LivingMetalSnakeTracker livingMetalSnakeTracker) {
      if (!livingMetalSnakeTracker.isStatePrimary()) {
         TimeMark lastMarkedAt = this.snakeCalmController.getLastMarkedAt();
         Long val = lastMarkedAt != null ? KotlinStdlib.durationInWholeMillis(KotlinStdlib.timeMarkElapsedNow(lastMarkedAt)) : null;
         NebulaChatLogger.logText(this.label, "The snake moved again " + val + " ms after the Pungi let go, calming it again");
         this.snakeBlockBreaker.updateBlockBreaker();
         this.walkGoalTracker.resetState();
         this.snakeWalkController.updateSnakeWalk();
         this.handleSoloState(SnakeSoloStrategy.SoloState.Calm);
      } else {
         BlockPos blockPosPrimary = livingMetalSnakeTracker.getBlockPosPrimary();
         boolean flag = this.snakeBlockBreaker.getTargetPos() == null && !this.snakeBlockBreaker.hasBlockBreaker();
         if (flag && !SnakePositioningSolver.canMineBlockFromDefault(SnakePositioningSolver.INSTANCE, blockPosPrimary, null, 0.0, 6, null)) {
            this.snakeWalkController.updateSnakeWalk();
            Integer snakeTools = LivingSnakeTools.INSTANCE.getSnakeTools();
            if (snakeTools != null) {
               int idx = snakeTools;
               List list = CollectionsKt.take(CollectionsKt.asReversed(CollectionsKt.dropLast(livingMetalSnakeTracker.getItems(), 1)), 6);
               boolean matched = this.canLivingMetalSnakeTracker(livingMetalSnakeTracker, idx, blockPosPrimary, ((kotlin.jvm.functions.Function1) callback -> SnakeSoloStrategy.resolveBlockPosAlt(blockPosPrimary, list, (kotlin.jvm.functions.Function1) callback)));
               this.primaryCounter = matched ? 0 : this.primaryCounter + 1;
               if (this.primaryCounter >= 20) {
                  this.handleSoloLeaves(livingMetalSnakeTracker, "no spot reaches its tail " + blockPosPrimary.toShortString());
               }
            } else {
               LivingMetalSnakeMacroFeature.INSTANCE.setNo("Frozen Water Pungi");
            }
         } else if (this.walkGoalTracker.getBlockPos() != null) {
            this.walkGoalTracker.resetState();
            this.handleSoloState(SnakeSoloStrategy.SoloState.Calm);
         } else {
            this.primaryCounter = 0;
            Integer snakeToolsNow = LivingSnakeTools.INSTANCE.getSnakeToolsNow();
            if (snakeToolsNow != null) {
               int index = snakeToolsNow;
               if (!LivingSnakeTools.INSTANCE.isSnakeTools(index)) {
                  this.snakeBlockBreaker.setBlockPos(blockPosPrimary);
               } else {
                  if (this.snakeBlockBreaker.getTargetPos() != null) {
                     this.snakeWalkController.handleLivingMetalSnakeTracker(livingMetalSnakeTracker, blockPosPrimary);
                  } else {
                     this.snakeWalkController.updateSnakeWalk();
                  }

                  switch (this.snakeBlockBreaker.resolveBreakStatus(blockPosPrimary)) {
                     case BROKEN:
                        this.active = true;
                        this.secondaryCounter = 0;
                        String label2 = this.label;
                        int index2 = livingMetalSnakeTracker.getCount() - 1;
                        TimeMark lastMarkedAt2 = this.snakeCalmController.getLastMarkedAt();
                        NebulaChatLogger.logText(
                           label2,
                           "Solo: "
                              + index2
                              + " blocks left, "
                              + (
                                 lastMarkedAt2 != null
                                    ? KotlinStdlib.durationInWholeMillis(KotlinStdlib.timeMarkElapsedNow(lastMarkedAt2))
                                    : null
                              )
                              + " ms after the Pungi let go"
                        );
                        this.handleSoloState(SnakeSoloStrategy.SoloState.Calm);
                        break;
                     case FAILED:
                        this.secondaryCounter++;
                        if (this.secondaryCounter >= 3) {
                           this.handleSoloLeaves(livingMetalSnakeTracker, "mining its tail keeps failing");
                        }
                     case WORKING:
                        break;
                     default:
                        throw new NoWhenBranchMatchedException();
                  }
               }
            } else {
               LivingMetalSnakeMacroFeature.INSTANCE.setNo("Rift pickaxe");
            }
         }
      }
   }

   private boolean shouldSoloStrategyNow() {
      Integer snakeTools = LivingSnakeTools.INSTANCE.getSnakeTools();
      if (snakeTools == null) {
         LivingMetalSnakeMacroFeature.INSTANCE.setNo("Frozen Water Pungi");
         return false;
      } else {
         LivingSnakeTools.INSTANCE.isSnakeTools(snakeTools);
         return true;
      }
   }

   @Override
   public void onBlockBroken() {
      LivingMetalSnakeTracker activeSnake = this.getActiveSnake();
      if (activeSnake != null) {
         LivingMetalSnakeTracker livingMetalSnakeTracker = activeSnake;
         BlockPos blockPos = this.snakeBlockBreaker.getBlockPos();
         if (blockPos != null) {
            BlockPos pos = blockPos;
            this.snakeBlockBreaker.updateBlockBreaker();
            if (!livingMetalSnakeTracker.isBlockPos(pos)) {
               this.handleSoloLeaves(livingMetalSnakeTracker, "can't find its tail");
            } else {
               NebulaChatLogger.logText(this.label, "Solo: " + pos.toShortString() + " isn't the tail, trying " + livingMetalSnakeTracker.getBlockPosPrimary().toShortString());
               this.handleSoloState(SnakeSoloStrategy.SoloState.Mine);
            }
         }
      }
   }

   private void handleSoloLeaves(LivingMetalSnakeTracker livingMetalSnakeTracker, String str) {
      NebulaChatLogger.logText(this.label, "Solo leaves the snake at " + livingMetalSnakeTracker.getBlockPos().toShortString() + ": " + str);
      this.lookupCache.put(livingMetalSnakeTracker.getSnakeHistory(), Unit.INSTANCE);
      this.reset();
   }

   private void handleLivingMetalSnakeTrackerAlt(LivingMetalSnakeTracker livingMetalSnakeTracker, String str) {
      NebulaChatLogger.logText(this.label, "Solo: the snake at " + livingMetalSnakeTracker.getBlockPos().toShortString() + " " + str);
      if (this.active) {
         LivingMetalSnakeMacroFeature.INSTANCE.updateSnakeMacroSafe();
      }

      this.reset();
   }

   public static void handleIsGone(SnakeSoloStrategy snakeSoloStrategy, LivingMetalSnakeTracker livingMetalSnakeTracker, String str, int idx, Object obj) {
      if ((idx & 2) != 0) {
         str = "is gone";
      }

      snakeSoloStrategy.handleLivingMetalSnakeTrackerAlt(livingMetalSnakeTracker, str);
   }

   @Override
   public void onMetalHeartCollected() {
      LivingMetalSnakeTracker activeSnake = this.getActiveSnake();
      if (activeSnake != null) {
         LivingMetalSnakeTracker livingMetalSnakeTracker = activeSnake;
         LivingCaveSnakesFeature.INSTANCE.removeComponent(livingMetalSnakeTracker.getSnakeHistory());
         this.handleLivingMetalSnakeTrackerAlt(livingMetalSnakeTracker, "broke, a heart came in");
      }
   }

   @Override
   public void reset() {
      this.snakeCalmController.updateSnakeCalmNow();
      this.snakeBlockBreaker.updateBlockBreaker();
      this.walkGoalTracker.resetState();
      this.snakeWalkController.updateSnakeWalk();
      this.livingCaveHelper.processTarget();
      this.activeWalkGoalTracker.resetState();
      this.currentActive = false;
      this.pendingCounter = 0;
      this.livingSnake = null;
      this.counter = 0;
      this.activeCounter = 0;
      this.trackedSet.clear();
      this.currentCounter = 0;
      this.primaryCounter = 0;
      this.secondaryCounter = 0;
      this.cachedCounter = 0;
      this.nextCounter = 0;
      this.active = false;
      this.primaryActive = false;
      this.handleSoloState(SnakeSoloStrategy.SoloState.Pick);
   }


   private static final boolean matchesSnakeSoloStrategy(SnakeSoloStrategy snakeSoloStrategy, BlockPos pos) {
      return !snakeSoloStrategy.trackedSet.contains(pos)
         && SnakePositioningSolver.INSTANCE.isSnakeBlock(pos)
         && SnakePositioningSolver.canMineBlockFromDefault(SnakePositioningSolver.INSTANCE, pos, null, 6.0, 2, null);
   }

   public SnakeSoloStrategy() {
      this(null, 1, null);
   }

   public static final boolean hasSnakeSoloStrategy(SnakeSoloStrategy snakeSoloStrategy, LivingMetalSnake livingMetalSnake) {
      return snakeSoloStrategy.lookupCache.getIfPresent(livingMetalSnake) != null;
   }

   public static final BlockPos resolveBlockPos(LivingMetalSnakeTracker livingMetalSnakeTracker, SnakeSoloStrategy snakeSoloStrategy, Function1 callback) {
      SnakePositioningSolver.StandingSpot standingSpot = SnakePositioningSolver.findBestStandingSpotDefault(SnakePositioningSolver.INSTANCE, livingMetalSnakeTracker.getItems(), null, callback, 2, null);
      BlockPos pos;
      if (standingSpot != null) {
         SnakePositioningSolver.StandingSpot standingSpot2 = standingSpot;
         snakeSoloStrategy.cachedCounter = standingSpot2.getReachableCount();
         pos = standingSpot2.getPosition();
      } else {
         pos = null;
      }

      return pos;
   }

   public static final BlockPos resolveBlockPos(LivingMetalSnakeTracker livingMetalSnakeTracker, Function1 callback) {
      SnakePositioningSolver.StandingSpot standingSpot = SnakePositioningSolver.findBestStandingSpotDefault(SnakePositioningSolver.INSTANCE, livingMetalSnakeTracker.getItems(), null, callback, 2, null);
      if (standingSpot != null) {
         SnakePositioningSolver.StandingSpot standingSpot2 = standingSpot;
         standingSpot = standingSpot2.getReachableCount() == 2 ? standingSpot2 : null;
         if (standingSpot != null) {
            return standingSpot.getPosition();
         }
      }

      return null;
   }

   public static final boolean matchesLivingMetalSnakeTracker(LivingMetalSnakeTracker livingMetalSnakeTracker, BlockPos pos) {
      return livingMetalSnakeTracker.getItems().contains(pos) && SnakePositioningSolver.INSTANCE.isSnakeBlock(pos);
   }

   public static final BlockPos resolveBlockPosAlt(BlockPos pos, List list, Function1 callback) {
      return SnakePositioningSolver.findSpotForTargetBlockDefault(SnakePositioningSolver.INSTANCE, pos, list, null, callback, 0.0, 20, null);
   }

   public static enum SoloState {
      Pick,
      Approach,
      Calm,
      Mine;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


}
