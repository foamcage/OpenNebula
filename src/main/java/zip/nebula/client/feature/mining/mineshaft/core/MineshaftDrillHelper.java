package zip.nebula.client.feature.mining.mineshaft.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.pathfinding.grid.BlockPassabilityGrid;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PackedBlockPos;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.block.ClearStandingSpaceTask;
import zip.nebula.client.feature.mining.core.MiningPositionHelper;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftCoordinatorFeature;
import zip.nebula.client.feature.mining.vein.route.TunnelOpeningPlanner;
public final class MineshaftDrillHelper {
   public final String label;
   public final HashSet seenSet;
   public final BlockPassabilityGrid context;
   public BlockPos blockPos;
   public Long elapsedMs;
   public Long elapsedMsPrimary;
   public int tickCounter;
   public int count;
   public boolean enabled;
   public boolean enabledPrimary;
   public int tickCounterPrimary;
   public int tickCounterSecondary;
   public int tickCounterFallback;
   public long timestamp;
   public long lastTimestampMs;
   public Long elapsedMsSecondary;
   @JvmField
   public static final int COUNT;

   public MineshaftDrillHelper(String label2) {
      this.label = label2;
      this.seenSet = new HashSet();
      this.context = MiningPositionHelper.createBlockExclusionPredicate(((kotlin.jvm.functions.Function0) () -> MineshaftDrillHelper.computeItemSet(this)));
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final boolean hasBlockPos() {
      return this.blockPos != null;
   }

   public final boolean isReady() {
      return MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick() < this.timestamp || System.currentTimeMillis() < this.lastTimestampMs;
   }

   public final Boolean resolveFlagForHitResult(HitResult hitResult) {
      if (this.blockPos == null) {
         return null;
      } else {
         BlockPos blockPos2 = this.blockPos;
         return hitResult instanceof BlockHitResult
            && ((BlockHitResult)hitResult).getType() == HitResult.Type.BLOCK
            && Objects.equals(((BlockHitResult)hitResult).getBlockPos(), blockPos2);
      }
   }

   public final MineshaftDrillHelper.Stuck getStuck() {
      BlockPos blockPos2 = this.blockPos;
      if (blockPos2 != null) {
         return this.resolveStuckForBlockPos(blockPos2, this.getWorkingOption());
      } else if (!ClearStandingSpaceTask.isReady()) {
         this.elapsedMsSecondary = null;
         return MineshaftDrillHelper.Stuck.FreeEntry.INSTANCE;
      } else {
         long tick = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick();
         long val;
         if (this.elapsedMsSecondary != null) {
            val = this.elapsedMsSecondary;
         } else {
            this.elapsedMsSecondary = tick;
            val = tick;
         }

         long val2 = val;
         if (!ClearStandingSpaceTask.isReadyPrimary() && tick - val2 < 20L) {
            return MineshaftDrillHelper.Stuck.WorkingEntry.INSTANCE;
         } else if (this.tickCounter >= 32) {
            return new MineshaftDrillHelper.Stuck.StuckPrimary("32 blocks broken and still no walk surface");
         } else if (this.isReady()) {
            return MineshaftDrillHelper.Stuck.WorkingEntry.INSTANCE;
         } else {
            BlockPos pos = ClearStandingSpaceTask.resolveBlockPosForContext(MiningPositionHelper.getWORLD_BLOCK_SAMPLER(), this.context);
            if (pos == null) {
               return new MineshaftDrillHelper.Stuck.StuckPrimary("no walk surface where I stand and nothing to break");
            } else {
               BlockPos pos2 = pos;
               Iterable iterable = ClearStandingSpaceTask.resolveItemSetForBounds(null, 1, null);
               int idx = 0;
               Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

               for (Object item : iterable) {
                  BlockPos pos3 = (BlockPos)item;
                  list.add(new PackedBlockPos(pos3.getX(), pos3.getY(), pos3.getZ()));
               }

               List list2 = (List)list;
               if (TunnelOpeningPlanner.INSTANCE
                  .isSafeToBreakStep(MiningPositionHelper.getWORLD_BLOCK_SAMPLER(), this.context, new PackedBlockPos(pos2.getX(), pos2.getY(), pos2.getZ()), list2)) {
                  return this.resolveStuckForBlockPos(pos2);
               } else {
                  Integer preferredMineSlot = MineshaftCoordinatorFeature.INSTANCE.getSecondaryEntry().getMineshaftTracker().getPreferredMineSlot();
                  if (preferredMineSlot == null) {
                     return new MineshaftDrillHelper.Stuck.StuckPrimary("no drill on the hotbar");
                  } else {
                     int index = preferredMineSlot;
                     if (this.elapsedMs == null || pos2.asLong() != this.elapsedMs) {
                        idx = this.tickCounter++;
                     }

                     this.elapsedMs = pos2.asLong();
                     this.applyBlockPos(pos2, index);
                     NebulaChatLogger.logText("Mineshaft", ClearStandingSpaceTask.transformLabel(this.label, pos2));
                     return this.resolveStuckForBlockPos(pos2, this.getWorkingOption());
                  }
               }
            }
         }
      }
   }

   public final void applyBlockPos(BlockPos blockPos2, int count2) {
      this.blockPos = blockPos2;
      this.count = count2;
      this.enabled = false;
      this.enabledPrimary = false;
      this.tickCounterPrimary = 0;
      this.tickCounterSecondary = 0;
      HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, count2, "MineshaftDrill", null, 4, null);
   }

   public final MineshaftDrillHelper.WorkingOption getWorkingOption() {
      BlockPos blockPos2 = this.blockPos;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (MinecraftAccessor.getLevel().getBlockState(blockPos2).isAir()) {
         this.updateStatePrimary();
         return MineshaftDrillHelper.WorkingOption.BROKEN;
      } else {
         if (!this.enabled) {
            if (player.getInventory().getSelectedSlot() == this.count) {
               this.enabled = true;
               this.tickCounterFallback++;
               int tickCounterFallback2 = this.tickCounterFallback;
               BlockMiningController.INSTANCE
                  .executeNativeBlockPos(
                     blockPos2,
                     new BlockMiningController.MiningSettings(player.blockInteractionRange(), MineshaftVectorUtil.getRotationSpeedModifier(), ((Runnable) () -> MineshaftDrillHelper.processCount(tickCounterFallback2, this)), ((Runnable) () -> MineshaftDrillHelper.processCountPrimary(tickCounterFallback2, this)))
                  );
               return MineshaftDrillHelper.WorkingOption.WORKING;
            }

            if (!InteractionChecks.isNoScreenOpen()) {
               return MineshaftDrillHelper.WorkingOption.WORKING;
            }

            this.tickCounterSecondary++;
            if (this.tickCounterSecondary < 20) {
               return MineshaftDrillHelper.WorkingOption.WORKING;
            }
         } else if (!this.enabledPrimary
            && BlockMiningController.INSTANCE.isRunning()
            && Vec3.atCenterOf(blockPos2).distanceTo(player.getEyePosition()) <= player.blockInteractionRange()) {
            if (InteractionChecks.isNoScreenOpen()) {
               int idx = this.tickCounterPrimary++;
            }

            if (this.tickCounterPrimary < 60) {
               return MineshaftDrillHelper.WorkingOption.WORKING;
            }

            this.updateStatePrimary();
            this.updateStateSecondary();
            return MineshaftDrillHelper.WorkingOption.CAPPED;
         }

         boolean flag = this.tickCounterPrimary > 0;
         this.updateStatePrimary();
         if (flag) {
            this.updateStateSecondary();
         }

         return MineshaftDrillHelper.WorkingOption.MISSED;
      }
   }

   public final void updateState() {
      if (this.blockPos != null) {
         this.updateStatePrimary();
      }
   }

   private MineshaftDrillHelper.Stuck resolveStuckForBlockPos(BlockPos pos, MineshaftDrillHelper.WorkingOption workingOption) {
      switch (workingOption) {
         case WORKING:
            break;
         case BROKEN:
            this.elapsedMs = null;
            this.elapsedMsPrimary = null;
            break;
         case CAPPED:
            this.seenSet.add(pos.asLong());
            this.elapsedMs = null;
            this.elapsedMsPrimary = null;
            break;
         case MISSED:
            return this.resolveStuckForBlockPos(pos);
         default:
            throw new NoWhenBranchMatchedException();
      }

      return MineshaftDrillHelper.Stuck.WorkingEntry.INSTANCE;
   }

   private void updateStatePrimary() {
      int idx = this.tickCounterFallback++;
      this.blockPos = null;
      this.enabled = false;
      BlockMiningController.INSTANCE.updateState();
      BlockMiningController.INSTANCE.stopTask();
      HotbarSlotStack.INSTANCE.applyText("MineshaftDrill");
   }

   private MineshaftDrillHelper.Stuck resolveStuckForBlockPos(BlockPos pos) {
      Long elapsedMsPrimary2 = this.elapsedMsPrimary;
      long val = pos.asLong();
      if (elapsedMsPrimary2 != null && elapsedMsPrimary2 == val) {
         this.elapsedMsPrimary = null;
         this.elapsedMs = null;
         this.seenSet.add(pos.asLong());
         return MineshaftDrillHelper.Stuck.WorkingEntry.INSTANCE;
      } else {
         this.elapsedMsPrimary = pos.asLong();
         return MineshaftDrillHelper.Stuck.WorkingEntry.INSTANCE;
      }
   }

   private void updateStateSecondary() {
      this.timestamp = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick() + 60L;
      this.lastTimestampMs = System.currentTimeMillis() + 3000L;
   }

   public static final Set computeItemSet(MineshaftDrillHelper mineshaftDrillHelper) {
      return mineshaftDrillHelper.seenSet;
   }

   public static final void processCount(int idx, MineshaftDrillHelper mineshaftDrillHelper) {
      if (idx == mineshaftDrillHelper.tickCounterFallback) {
         mineshaftDrillHelper.enabledPrimary = true;
      }
   }

   public static final void processCountPrimary(int idx, MineshaftDrillHelper mineshaftDrillHelper) {
      if (idx == mineshaftDrillHelper.tickCounterFallback) {
         mineshaftDrillHelper.enabledPrimary = true;
      }
   }

   static {

      COUNT = 8;
   }



   public interface Stuck {
      public static final class WorkingEntry implements MineshaftDrillHelper.Stuck {
         public static final MineshaftDrillHelper.Stuck.WorkingEntry INSTANCE = new MineshaftDrillHelper.Stuck.WorkingEntry();

         @Override
         public String toString() {
            return "Working";
         }

         @Override
         public int hashCode() {
            return -1905064836;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof MineshaftDrillHelper.Stuck.WorkingEntry);
         }
      }

      public static final class StuckPrimary implements MineshaftDrillHelper.Stuck {
         public final String why;

         public StuckPrimary(String why2) {
            this.why = why2;
         }

         public final String getWhy() {
            return this.why;
         }

         @Override
         public String toString() {
            return "Stuck(why=" + this.why + ")";
         }

         @Override
         public int hashCode() {
            return this.why.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof MineshaftDrillHelper.Stuck.StuckPrimary)) {
               return false;
            } else {
               MineshaftDrillHelper.Stuck.StuckPrimary stuckPrimary = (MineshaftDrillHelper.Stuck.StuckPrimary)other;
               return Objects.equals(this.why, stuckPrimary.why);
            }
         }
      }

      public static final class FreeEntry implements MineshaftDrillHelper.Stuck {
         public static final MineshaftDrillHelper.Stuck.FreeEntry INSTANCE = new MineshaftDrillHelper.Stuck.FreeEntry();

         @Override
         public String toString() {
            return "Free";
         }

         @Override
         public int hashCode() {
            return 829274369;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof MineshaftDrillHelper.Stuck.FreeEntry);
         }
      }
   }


   public static enum WorkingOption {
      WORKING,
      BROKEN,
      CAPPED,
      MISSED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   
}
