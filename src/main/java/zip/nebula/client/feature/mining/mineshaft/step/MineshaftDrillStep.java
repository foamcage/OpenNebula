package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.pathfinding.grid.BlockShapeCache;
import zip.nebula.client.util.pathfinding.grid.PathBlockInfo;
import zip.nebula.client.util.pathfinding.grid.PathNodeGrid;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockPosCodec;
import zip.nebula.client.util.world.PackedBlockPos;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.commissions.GlaciteLanternPlacer;
import zip.nebula.client.feature.mining.core.AbstractHeldItemAction;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftWardrobeGuard;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCrystalType;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftLeapGeometry;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftLootCounter;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionState;
import zip.nebula.client.feature.mining.vein.solver.MiningVeinController;
public final class MineshaftDrillStep extends AbstractMineshaftStep {
   public final Set entries;
   public final MineshaftLootCounter fossils;
   public final MineshaftLootCounter secondaryFossils;
   public MiningBlock entry;
   public final boolean enabled;
   public final BoundingBox boundingBox;
   public final MiningVeinController theVeinAt;
   public MineshaftWardrobeGuard mineshaftWardrobeGuard;
   public GlaciteLanternPlacer.MiningDeployableEntry secondaryEntry;
   public final MutableBlockPos mutablePos;
   public final BlockShapeCache altEntry;
   public final PathNodeGrid fallbackEntry;
   public boolean secondaryEnabled;
   public final HashSet trackedSet;
   public long timestamp;

   public MineshaftDrillStep(MineshaftRunState mineshaftRunState, Set entries2) {
      super(mineshaftRunState);
      Object obj = null;
      Object item = null;
      Object item2 = null;
      this.entries = entries2;
      this.fossils = mineshaftRunState.getFossilTracker();
      this.secondaryFossils = this.entries == null ? this.fossils : new MineshaftLootCounter();
      MineshaftDrillStep mineshaftDrillStep = this;
      MiningBlock miningBlock;
      if (this.entries == null) {
         Iterable itemSet = MiningBlockPresets.Ruby.INSTANCE.getItemSet();
         Iterator it = itemSet.iterator();

         obj = null;
         while (it.hasNext()) {

            Object item3;
            label53: {
               item3 = it.next();
               MiningBlock miningBlock2 = (MiningBlock)item3;
               item = miningBlock2.getName();
               MineshaftCode code = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getCode();
               if (code != null) {
                  MineshaftCrystalType shaftType = code.getShaftType();
                  if (shaftType != null) {
                     item2 = shaftType.getLabelSecondary();
                     break label53;
                  }
               }

               item2 = null;
            }

            if (Objects.equals(item, item2)) {
               obj = item3;
               break;
            }
         }

         mineshaftDrillStep = this;
         miningBlock = (MiningBlock)obj;
      } else {
         miningBlock = MiningBlockPresets.Glacite.INSTANCE.getPureEmeraldPreset();
      }

      mineshaftDrillStep.entry = miningBlock;
      this.enabled = this.entries == null;
      BoundingBox boundingBox2 = MineshaftCrystalCollectStep.COMPANION.getBoundingBox();
      MineshaftCode code2 = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getCode();
      boolean flag = (code2 != null) && (code2.isCrystalVariant());
      this.boundingBox = flag ? boundingBox2 : null;
      this.theVeinAt = new MiningVeinController(
         "Mineshaft",
         null,
         null,
         DurationKt.toDuration(10, DurationUnit.MINUTES),
         ((kotlin.jvm.functions.Function2) (pos, blockState) -> MineshaftDrillStep.shouldEntry(this, (BlockPos) pos, (BlockState) blockState)),
         ((kotlin.jvm.functions.Function2) (pos, blockState) -> MineshaftDrillStep.matchesBlockPos((BlockPos) pos, (BlockState) blockState)),
         ((kotlin.jvm.functions.Function1) blockState -> MineshaftDrillStep.resolveAmount((BlockState) blockState)),
         ((kotlin.jvm.functions.Function0) MineshaftDrillStep::resolveEntry),
         ((kotlin.jvm.functions.Function2) (pos, blockState) -> MineshaftDrillStep.shouldEntrySecondary(this, (BlockPos) pos, (BlockState) blockState)),
         null
      );
      this.mineshaftWardrobeGuard = new MineshaftWardrobeGuard();
      this.mutablePos = new MutableBlockPos();
      this.altEntry = new BlockShapeCache();
      this.fallbackEntry = ((PathNodeGrid) (arg, idx, index) -> MineshaftDrillStep.resolveFossils(this, arg, idx, index));
      this.trackedSet = new HashSet();
   }

   public MineshaftDrillStep(MineshaftRunState mineshaftRunState, Set set, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         set = null;
      }

      this(mineshaftRunState, set);
   }

   @Override
   public boolean isInteractionActive() {
      return this.mineshaftWardrobeGuard.isEnabled();
   }

   @Override
   public Boolean canClickHitResult(HitResult hitResult) {
      if (!this.secondaryEnabled) {
         return null;
      } else {
         if (this.entry != null) {
            String name = this.entry.getName();
            if (name != null) {
               String str = name;
               BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
               if (hitResult instanceof BlockHitResult) {
                  BlockHitResult blockHitResult2 = blockHitResult;
                  BlockHitResult blockHitResult3 = blockHitResult2.getType() == HitResult.Type.BLOCK ? blockHitResult2 : null;
                  if (blockHitResult3 != null) {
                     BlockPos blockPos = blockHitResult3.getBlockPos();
                     if (blockPos != null) {
                        BlockPos pos = blockPos;
                        AABB boundingBox2 = MinecraftAccessor.getPlayer().getBoundingBox();
                        return MineshaftDrillStep.VeinBoundsHelper.INSTANCE
                           .matchesEntry(
                              this.fallbackEntry,
                              pos.getX(),
                              pos.getY(),
                              pos.getZ(),
                              str,
                              MineshaftDrillStep.VeinBoundsHelper.INSTANCE
                                 .resolveEntries(this.fallbackEntry, boundingBox2.minX, boundingBox2.maxX, boundingBox2.minZ, boundingBox2.maxZ, MinecraftAccessor.getPlayer().getY())
                           );
                     }
                  }
               }

               return false;
            }
         }

         return false;
      }
   }

   @Override
   public void resetTask() {
      this.secondaryEnabled = true;
      this.trackedSet.clear();
      this.timestamp = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick();
      ClientEventBus.processPayloadPrimary(this.theVeinAt.getMovementState());
   }

   @Override
   public void stopTask() {
      this.secondaryEnabled = false;
      ClientEventBus.processPayload(this.theVeinAt.getMovementState());
      this.updateTheVein();
      if (this.secondaryEntry != null) {
         this.secondaryEntry.cancelAction();
      }

      this.secondaryEntry = null;
      this.mineshaftWardrobeGuard.updateSecondaryEnabled();
      this.mineshaftWardrobeGuard = new MineshaftWardrobeGuard();
      HotbarSlotStack.INSTANCE.applyText("MineshaftDrill");
   }

   @Override
   public MineshaftStepOutcome tickTask() {
      if (this.entry == null) {
         return this.resolveSecondaryFossils(this.skipWithReason("nothing to mine in this shaft"));
      } else {
         MiningBlock entry2 = this.entry;
         Integer preferredMineSlot = this.getMineshaftContext().getPreferredMineSlot();
         if (preferredMineSlot == null) {
            return this.resolveSecondaryFossils(this.failWithReason("no drill on the hotbar"));
         } else {
            int idx = preferredMineSlot;
            if ((this.mineshaftWardrobeGuard.isEnabled() || !this.theVeinAt.getPlannedBlockPositions().isEmpty()) && this.shouldDrillReady()) {
               return MineshaftStepOutcome.RUNNING;
            } else {
               MineshaftLootCounter secondaryFossils2 = this.secondaryFossils;
               long timestamp2 = secondaryFossils2.getTimestamp();
               secondaryFossils2.setTimestamp(timestamp2 + 1L);
               this.pruneTrackedSet();
               if (this.theVeinAt.isEnabledPrimary()) {
                  return this.resolveFossils("no " + entry2.getName().toLowerCase(Locale.ROOT) + " left in the shaft", true);
               } else if (this.theVeinAt.getCount() >= 2) {
                  return this.resolveFossils("nothing reachable left", true);
               } else {
                  if (this.theVeinAt.getCurrentTargetBlock() == null && !this.theVeinAt.isActivelyMining() && InteractionChecks.isNoScreenOpen()) {
                     secondaryFossils2 = this.secondaryFossils;
                     secondaryFossils2.setPrimaryTimestamp(secondaryFossils2.getPrimaryTimestamp() + 1L);
                     if (secondaryFossils2.getPrimaryTimestamp() >= 600L) {
                        return invokeWithDefaults(this, "stalled, 30 s without a block to mine or a vein to walk to", false, 2, null);
                     }
                  }

                  GlaciteLanternPlacer.MiningDeployableEntry secondaryEntry2 = this.secondaryEntry;
                  if (secondaryEntry2 != null) {
                     return this.resolveTheVein(secondaryEntry2);
                  } else {
                     this.updateCount(idx);
                     if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
                        this.theVeinAt.tickMining();
                        return MineshaftStepOutcome.RUNNING;
                     } else if (this.theVeinAt.getCurrentTargetBlock() == null
                        && this.theVeinAt.getNextPlannedBlock() != null
                        && !this.theVeinAt.isActivelyMining()
                        && PickaxeAbilityManager.INSTANCE.getState() != PickaxeAbilityManager.Mode.Pickobulus
                        && MiningMacroFeature.INSTANCE.canHandleDistance(4.5, ((kotlin.jvm.functions.Function1) blockState -> MineshaftDrillStep.canHandleEntry(entry2, (BlockState) blockState)))) {
                        if (!PickaxeAbilityManager.INSTANCE.isStateSecondary()) {
                           PickaxeAbilityManager.invokeWithDefaults(PickaxeAbilityManager.INSTANCE, MiningMacroFeature.INSTANCE.getBlueCheeseSwap(), null, null, 6, null);
                        }

                        this.theVeinAt.tickMining();
                        return MineshaftStepOutcome.RUNNING;
                     } else if (this.theVeinAt.getCurrentTargetBlock() == null
                        && this.theVeinAt.getNextPlannedBlock() != null
                        && !this.theVeinAt.isActivelyMining()
                        && this.shouldEnabled()) {
                        this.theVeinAt.tickMining();
                        return MineshaftStepOutcome.RUNNING;
                     } else {
                        this.theVeinAt.advanceMiningCycle();
                        CollectionsKt.retainAll(this.trackedSet, ((kotlin.jvm.functions.Function1) pos -> MineshaftDrillStep.matchesTheVein(this, (BlockPos) pos)));
                        BlockPos currentTargetBlock = this.theVeinAt.getCurrentTargetBlock();
                        if (currentTargetBlock != null) {
                           BlockPos pos2 = currentTargetBlock;
                           this.trackedSet.add(pos2);
                        }

                        return MineshaftStepOutcome.RUNNING;
                     }
                  }
               }
            }
         }
      }
   }

   private void pruneTrackedSet() {
      final kotlin.jvm.functions.Function1 captured1 = pos -> MineshaftDrillStep.shouldEntry(this, (BlockPos) pos);
      this.trackedSet.removeIf(((java.util.function.Predicate) arg -> MineshaftDrillStep.canHandleHandler(captured1, arg)));
   }

   private boolean shouldEnabled() {
      if (this.enabled && EnterMineshaftsFeature.INSTANCE.getPlaceDeployable() && GlaciteLanternPlacer.INSTANCE.getLabel() == null) {
         GlaciteLanternPlacer.MiningDeployableEntry miningDeployableEntry = GlaciteLanternPlacer.computeMiningDeployableEntry(GlaciteLanternPlacer.INSTANCE, null, null, 3, null);
         if (miningDeployableEntry == null) {
            return false;
         } else {
            this.secondaryEntry = miningDeployableEntry;
            this.theVeinAt.cancelActiveRotation();
            return true;
         }
      } else {
         return false;
      }
   }

   private MineshaftStepOutcome resolveTheVein(GlaciteLanternPlacer.MiningDeployableEntry miningDeployableEntry) {
      this.theVeinAt.tickMining();
      AbstractHeldItemAction.ActionResult actionResult = miningDeployableEntry.stepAction();
      if (Objects.equals(actionResult, AbstractHeldItemAction.ActionResult.Working.INSTANCE)) {
         return MineshaftStepOutcome.RUNNING;
      } else {
         this.secondaryEntry = null;
         if (actionResult instanceof AbstractHeldItemAction.ActionResult.Failed) {
            NebulaChatLogger.logText("Mineshaft", "Deployable not placed: " + ((AbstractHeldItemAction.ActionResult.Failed)actionResult).getWhy());
         }

         return MineshaftStepOutcome.RUNNING;
      }
   }

   private boolean shouldDrillReady() {
      int idx = EnterMineshaftsFeature.INSTANCE.getMiningLoadout().intValue();
      if (this.enabled && idx > 0 && this.getMineshaftContext().getLastObservedFossilCount() != idx) {
         if (!this.mineshaftWardrobeGuard.isEnabled()) {
            this.updateTheVein();
         }

         if (!this.mineshaftWardrobeGuard.shouldSecondaryEnabled(idx)) {
            return true;
         } else {
            this.getMineshaftContext().setLastObservedFossilCount(idx);
            this.mineshaftWardrobeGuard = new MineshaftWardrobeGuard();
            return false;
         }
      } else {
         return false;
      }
   }

   private void updateCount(int idx) {
      List taskQueue = HotbarSlotStack.INSTANCE.getTaskQueue();
      ListIterator listIterator = taskQueue.listIterator(taskQueue.size());

      Object obj;
      while (true) {
         if (listIterator.hasPrevious()) {
            Object item = listIterator.previous();
            HotbarSlotStack.SlotSwap slotSwap = (HotbarSlotStack.SlotSwap)item;
            if (Objects.equals(slotSwap.getOwner(), "MineshaftDrill")) {
               continue;
            }

            obj = item;
            break;
         }

         obj = null;
         break;
      }

      if ((((HotbarSlotStack.SlotSwap)obj != null) && (((HotbarSlotStack.SlotSwap)obj).getSlot() == idx)) && HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty()
         )
       {
         if (HotbarSlotStack.INSTANCE.isText("MineshaftDrill")) {
            HotbarSlotStack.INSTANCE.applyText("MineshaftDrill");
         }
      } else {
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "MineshaftDrill", null, 4, null);
      }
   }

   private void updateTheVein() {
      if (this.theVeinAt.isActivelyMining()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      this.theVeinAt.onBlockBrokenTick();
      this.trackedSet.clear();
      BlockMiningController.INSTANCE.updateState();
      BlockMiningController.INSTANCE.stopIfRunning();
   }

   private MineshaftStepOutcome resolveFossils(String str, boolean flag) {
      return this.resolveSecondaryFossils(flag ? this.completeWithReason(str + ", " + this.fossils.resolveFossils(this.entries == null)) : this.skipWithReason(str));
   }

   public static MineshaftStepOutcome invokeWithDefaults(MineshaftDrillStep mineshaftDrillStep, String str, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      return mineshaftDrillStep.resolveFossils(str, flag);
   }

   private MineshaftStepOutcome resolveSecondaryFossils(MineshaftStepOutcome mineshaftStepOutcome) {
      this.secondaryFossils.setText(this.getStatusReason());
      this.stopTask();
      return mineshaftStepOutcome;
   }

   public static final boolean shouldEntry(MineshaftDrillStep mineshaftDrillStep, BlockPos pos, BlockState blockState) {
      return ((mineshaftDrillStep.entry != null) && (mineshaftDrillStep.entry.matchesState(blockState)))
         && (!(mineshaftDrillStep.entries != null) || (mineshaftDrillStep.entries.contains(pos)))
         && (!(mineshaftDrillStep.boundingBox != null) || (!mineshaftDrillStep.boundingBox.isInside(pos)));
   }

   public static final boolean matchesBlockPos(BlockPos pos, BlockState blockState) {
      ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
      return !MineshaftLeapGeometry.INSTANCE
         .canHandleAmount((double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5, shaftFactsAlt.getMobs(), shaftFactsAlt.getTick());
   }

   public static final double resolveAmount(BlockState blockState) {
      return 0.0;
   }

   public static final BlockMiningController.MiningSettings resolveEntry() {
      return new BlockMiningController.MiningSettings(4.5, MiningMacroFeature.INSTANCE.getSneak(), MineshaftVectorUtil.getRotationSpeedModifier(), true);
   }

   public static final boolean shouldEntrySecondary(MineshaftDrillStep mineshaftDrillStep, BlockPos pos, BlockState blockState) {
      boolean flag;
      if (mineshaftDrillStep.entry != null) {
         MiningBlock entry2 = mineshaftDrillStep.entry;
         flag = entry2.getStrength() == 0 && entry2.matchesState(blockState);
      } else {
         flag = false;
      }

      return flag;
   }

   public static final PathBlockInfo resolveFossils(MineshaftDrillStep mineshaftDrillStep, int idx, int index, int offset) {
      MineshaftSessionState clientClass = mineshaftDrillStep.fossils.getClientClass();
      if (clientClass != null) {
         BlockShapeCache fossilScanner = clientClass.getFossilScanner();
         if (fossilScanner != null) {
            return fossilScanner.getOrParseShape(MinecraftAccessor.getLevel().getBlockState(mineshaftDrillStep.mutablePos.set(idx, index, offset)));
         }
      }

      return mineshaftDrillStep.altEntry.getOrParseShape(MinecraftAccessor.getLevel().getBlockState(mineshaftDrillStep.mutablePos.set(idx, index, offset)));
   }

   public static final boolean canHandleEntry(MiningBlock miningBlock, BlockState blockState) {
      return miningBlock.matchesState(blockState);
   }

   public static final boolean matchesTheVein(MineshaftDrillStep mineshaftDrillStep, BlockPos pos) {
      return Objects.equals(pos, mineshaftDrillStep.theVeinAt.getCurrentTargetBlock()) || mineshaftDrillStep.theVeinAt.getItemSet().contains(pos);
   }

   public static final boolean shouldEntry(MineshaftDrillStep mineshaftDrillStep, BlockPos pos) {
      if ((mineshaftDrillStep.entry != null) && (mineshaftDrillStep.entry.matchesState(WorldUtils.getBlockStateOrCached(pos)))) {
         return false;
      } else {
         if (mineshaftDrillStep.entries != null) {
            MineshaftLootCounter fossils2 = mineshaftDrillStep.fossils;
            int primaryCount = fossils2.getPrimaryCount();
            fossils2.setPrimaryCount(primaryCount + 1);
         } else {
            MineshaftLootCounter fossils3 = mineshaftDrillStep.fossils;
            int count = fossils3.getCount();
            fossils3.setCount(count + 1);
         }

         mineshaftDrillStep.secondaryFossils.setPrimaryTimestamp(0L);
         long tick = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick();
         mineshaftDrillStep.secondaryFossils.applyCount((int)(tick - mineshaftDrillStep.timestamp));
         mineshaftDrillStep.timestamp = tick;
         return true;
      }
   }

   public static final boolean canHandleHandler(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }


   public final static class VeinBoundsHelper {
      public static final MineshaftDrillStep.VeinBoundsHelper INSTANCE = new MineshaftDrillStep.VeinBoundsHelper();

      public final Set resolveEntries(PathNodeGrid pathNodeGrid, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5) {
         int idx = (int)Math.floor(doubleVal5 - 0.01);
         HashSet set = new HashSet(8);
         int index = (int)Math.floor(doubleVal + 0.001);
         int index2 = (int)Math.floor(doubleVal2 - 0.001);
         for (; index <= index2; index++) {
               int index3 = (int)Math.floor(doubleVal3 + 0.001);
               int index4 = (int)Math.floor(doubleVal4 - 0.001);
               for (; index3 <= index4; index3++) {
                     set.add(BlockPosCodec.INSTANCE.resolveTimestamp(index, idx, index3));
                     if (pathNodeGrid.getNodeState(index, idx, index3).getMinY() < 0.999) {
                        set.add(BlockPosCodec.INSTANCE.resolveTimestamp(index, idx - 1, index3));
                     }

               }

         }

         return set;
      }

      public final boolean matchesEntry(PathNodeGrid pathNodeGrid, int idx, int index, int offset, String str, Set set) {
         return Objects.equals(pathNodeGrid.getNodeState(idx, index, offset).getBlockId(), str)
            && !set.contains(BlockPosCodec.INSTANCE.resolveTimestamp(idx, index, offset));
      }
   }

   public MineshaftDrillStep(MineshaftRunState mineshaftRunState) {
      this(mineshaftRunState, (java.util.Set) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
