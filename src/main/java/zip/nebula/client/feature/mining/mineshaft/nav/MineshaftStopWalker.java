package zip.nebula.client.feature.mining.mineshaft.nav;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.pathfinding.grid.BlockPassabilityGrid;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PackedBlockPos;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.block.ClearStandingSpaceTask;
import zip.nebula.client.feature.mining.core.MiningPositionHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftDrillHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftNavigationHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.step.AbstractMineshaftStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftCrystalCollectStep;
import zip.nebula.client.feature.mining.vein.route.TunnelOpeningPlanner;
public final class MineshaftStopWalker {
   public final String text;
   public final MineshaftRunState entry;
   public final MineshaftNavigationHelper noLeaps;
   public final MineshaftWalkPlanner mineshaftWalkPlanner;
   public final MineshaftDrillHelper noDrillOn;
   public final HashSet trackedSet;
   public final BlockPassabilityGrid secondaryEntry;
   public MineshaftStopWalker.LeapKind altEntry;
   public Vec3 position;
   public int count;
   public int secondaryCount;
   public Long timestamp;
   public Long secondaryTimestamp;
   public int altCount;
   public Vec3 secondaryPosition;
   public long altTimestamp;
   public Vec3 altPosition;

   public MineshaftStopWalker(AbstractMineshaftStep abstractMineshaftStep, String text2) {
      this.text = text2;
      this.entry = abstractMineshaftStep.getMineshaftContext();
      this.noLeaps = new MineshaftNavigationHelper(new MineshaftLeapPlanner(abstractMineshaftStep, this.text));
      this.mineshaftWalkPlanner = new MineshaftWalkPlanner();
      this.noDrillOn = new MineshaftDrillHelper(this.text);
      this.trackedSet = new HashSet();
      this.secondaryEntry = MiningPositionHelper.createBlockExclusionPredicate(((kotlin.jvm.functions.Function0) () -> MineshaftStopWalker.resolveTrackedSet(this)));
   }

   public final boolean isAltEntry() {
      return this.altEntry != null;
   }

   public final boolean isAltPosition() {
      boolean flag;
      if (this.altPosition != null) {
         Vec3 altPosition2 = this.altPosition;
         flag = altPosition2.distanceTo(MinecraftAccessor.getPlayer().position()) < 8.0;
      } else {
         flag = false;
      }

      return flag;
   }

   public final Boolean resolveNoDrill(HitResult hitResult) {
      return this.noDrillOn.resolveFlagForHitResult(hitResult);
   }

   public final MineshaftStopWalker.Outcome resolveEntry(List list) {
      if (this.isAltPosition()) {
         return MineshaftStopWalker.Outcome.FAILED;
      } else {
         long tick = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick();
         if (this.altEntry == null) {
            this.updateItems(list);
         }
         return switch (MineshaftStopWalker.StateSnapshot.stateIndices[this.altEntry.ordinal()]) {
            case 1 -> this.resolveComposeStability(list, tick);
            case 2 -> this.resolveNoDrill(list, tick);
            case 3 -> this.resolveEntry(list, tick);
            default -> throw new NoWhenBranchMatchedException();
         };
      }
   }

   public final void updateNoLeaps() {
      this.noLeaps.updateStatePrimary();
      this.mineshaftWalkPlanner.updateActiveJob();
      this.noDrillOn.updateState();
      this.altEntry = null;
   }

   private void updateItems(List list) {
      ShaftPoint player = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getPlayer();
      Iterable iterable = list;
      Iterator it = iterable.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Object obj = it.next();
         Object item2;
         if (!it.hasNext()) {
            item2 = obj;
         } else {
            ShaftPoint shaftPoint = (ShaftPoint)obj;
            double distance = shaftPoint.distanceTo(player);

            do {
               Object item3 = it.next();
               ShaftPoint shaftPoint2 = (ShaftPoint)item3;
               double distance2 = shaftPoint2.distanceTo(player);
               if (Double.compare(distance, distance2) > 0) {
                  obj = item3;
                  distance = distance2;
               }
            } while (it.hasNext());

            item2 = obj;
         }

         this.position = MineshaftVectorUtil.toVec3((ShaftPoint)item2);
         this.altPosition = null;
         this.count = 0;
         this.secondaryCount = 0;
         this.timestamp = null;
         this.secondaryTimestamp = null;
         this.secondaryPosition = null;
         this.trackedSet.clear();
         item2 = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getCode();
         if ((item2 != null) && (((MineshaftCode)item2).isCrystalVariant())) {
            BoundingBox boundingBox = MineshaftCrystalCollectStep.COMPANION.getBoundingBox();
            Iterable iterable2 = BlockPos.betweenClosed(boundingBox.minX(), boundingBox.minY(), boundingBox.minZ(), boundingBox.maxX(), boundingBox.maxY(), boundingBox.maxZ());

            for (Object item : iterable2) {
               BlockPos pos = (BlockPos)item;
               this.trackedSet.add(pos.asLong());
            }
         }

         this.altEntry = MineshaftStopWalker.LeapKind.LEAP;
         NebulaChatLogger.logText(
            "Mineshaft",
            this.text + ": no walk reaches a stop from " + MinecraftAccessor.getPlayer().blockPosition().toShortString() + ", getting out"
         );
      }
   }

   private MineshaftStopWalker.Outcome resolveComposeStability(List list, long longVal) {
      return switch (MineshaftStopWalker.StateSnapshot.secondaryStateIndices[this.noLeaps.resolveNoLeaps(this.position, 3.0, longVal).ordinal()]) {
         case 1 -> MineshaftStopWalker.Outcome.WORKING;
         case 2 -> this.resolveMineshaft("out by a leap");
         case 3 -> {
            NebulaChatLogger.logText("Mineshaft", this.text + ": no leap out (" + this.noLeaps.getLabel() + "), planning a way out");
            this.noLeaps.updateStatePrimary();
            this.altEntry = MineshaftStopWalker.LeapKind.WAY;
            yield this.resolveNoDrill(list, longVal);
         }
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private MineshaftStopWalker.Outcome resolveNoDrill(List list, long longVal) {
      if (this.noDrillOn.hasBlockPos()) {
         return this.resolveNoDrill();
      } else {
         if (!this.mineshaftWalkPlanner.isAltEntry()) {
            if (this.count >= 12) {
               return this.resolveMineshaftSecondary("12 blocks broken and still no way");
            }

            if (this.secondaryCount >= 4) {
               return this.resolveMineshaftSecondary("4 plans and still no way");
            }

            int idx = this.secondaryCount++;
            MineshaftWalkPlanner mineshaftWalkPlanner2 = this.mineshaftWalkPlanner;
            BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
            Iterable iterable = list;
            BlockPos pos2 = pos;
            MineshaftWalkPlanner mineshaftWalkPlanner3 = mineshaftWalkPlanner2;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               ShaftPoint shaftPoint = (ShaftPoint)item;
               list2.add(
                  new PackedBlockPos((int)Math.floor(shaftPoint.getX()), (int)Math.floor(shaftPoint.getY()), (int)Math.floor(shaftPoint.getZ()))
               );
            }

            List list3 = (List)list2;
            mineshaftWalkPlanner3.updateBlockPosSecondary(pos2, list3, 12 - this.count, this.trackedSet);
            this.secondaryPosition = null;
         }

         MineshaftWalkPlanner.Contract contract = this.mineshaftWalkPlanner.resolveExtraEntry(this.secondaryTimestamp);
         MineshaftStopWalker.Outcome outcome;
         if (Objects.equals(contract, MineshaftWalkPlanner.Contract.WaitSpec.INSTANCE)) {
            outcome = MineshaftStopWalker.Outcome.WORKING;
         } else if (contract instanceof MineshaftWalkPlanner.Contract.Mine) {
            outcome = this.resolveNoDrillAlt(((MineshaftWalkPlanner.Contract.Mine)contract).getBlock());
         } else if (contract instanceof MineshaftWalkPlanner.Contract.Walk) {
            outcome = this.resolveComposeStabilityAlt(((MineshaftWalkPlanner.Contract.Walk)contract).getFeet(), longVal);
         } else if (Objects.equals(contract, MineshaftWalkPlanner.Contract.UsedSpec.INSTANCE)) {
            this.mineshaftWalkPlanner.updateActiveJob();
            this.altEntry = MineshaftStopWalker.LeapKind.CHECK;
            this.altTimestamp = longVal;
            outcome = this.resolveEntry(list, longVal);
         } else {
            if (!(contract instanceof MineshaftWalkPlanner.Contract.Stop)) {
               throw new NoWhenBranchMatchedException();
            }

            outcome = this.resolveMineshaftSecondary(((MineshaftWalkPlanner.Contract.Stop)contract).getWhy());
         }

         return outcome;
      }
   }

   private MineshaftStopWalker.Outcome resolveNoDrillAlt(BlockPos pos) {
      if (this.noDrillOn.isReady()) {
         return MineshaftStopWalker.Outcome.WORKING;
      } else {
         Iterable iterable = ClearStandingSpaceTask.resolveItemSetForBounds(null, 1, null);
         int idx = 0;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            BlockPos pos2 = (BlockPos)item;
            list.add(new PackedBlockPos(pos2.getX(), pos2.getY(), pos2.getZ()));
         }

         List list2 = (List)list;
         if (TunnelOpeningPlanner.INSTANCE
            .isSafeToBreakStep(MiningPositionHelper.getWORLD_BLOCK_SAMPLER(), this.secondaryEntry, new PackedBlockPos(pos.getX(), pos.getY(), pos.getZ()), list2)) {
            return this.resolveSecondaryTimestamp(pos);
         } else {
            Integer preferredMineSlot = this.entry.getPreferredMineSlot();
            if (preferredMineSlot == null) {
               return this.resolveMineshaftSecondary("no drill on the hotbar");
            } else {
               int index = preferredMineSlot;
               this.noLeaps.updateStatePrimary();
               if (this.timestamp == null || pos.asLong() != this.timestamp) {
                  idx = this.count++;
               }

               this.timestamp = pos.asLong();
               this.altCount = MinecraftAccessor.getPlayer().getBlockY();
               this.noDrillOn.applyBlockPos(pos, index);
               NebulaChatLogger.logText(
                  "Mineshaft",
                  this.text
                     + ": breaking "
                     + MinecraftAccessor.getLevel().getBlockState(pos).getBlock().getName().getString()
                     + " at "
                     + pos.toShortString()
                     + " to get out"
               );
               return this.resolveNoDrill();
            }
         }
      }
   }

   private MineshaftStopWalker.Outcome resolveNoDrill() {
      BlockPos blockPos = this.noDrillOn.getBlockPos();
      switch (MineshaftStopWalker.StateSnapshot.altStateIndices[this.noDrillOn.getWorkingOption().ordinal()]) {
         case 1:
            break;
         case 2:
            this.timestamp = null;
            this.secondaryTimestamp = null;
            this.mineshaftWalkPlanner.setMineshaftGrid(blockPos);
            if (MinecraftAccessor.getPlayer().getBlockY() != this.altCount) {
               this.mineshaftWalkPlanner.updateActiveJob();
            }
            break;
         case 3:
            this.trackedSet.add(blockPos.asLong());
            this.timestamp = null;
            this.secondaryTimestamp = null;
            this.mineshaftWalkPlanner.updateActiveJob();
            break;
         case 4:
            return this.resolveSecondaryTimestamp(blockPos);
         default:
            throw new NoWhenBranchMatchedException();
      }

      return MineshaftStopWalker.Outcome.WORKING;
   }

   private MineshaftStopWalker.Outcome resolveSecondaryTimestamp(BlockPos pos) {
      Long secondaryTimestamp2 = this.secondaryTimestamp;
      long val = pos.asLong();
      if (secondaryTimestamp2 != null && secondaryTimestamp2 == val) {
         this.secondaryTimestamp = null;
         this.timestamp = null;
         this.trackedSet.add(pos.asLong());
         this.mineshaftWalkPlanner.updateActiveJob();
         return MineshaftStopWalker.Outcome.WORKING;
      } else {
         this.secondaryTimestamp = pos.asLong();
         return MineshaftStopWalker.Outcome.WORKING;
      }
   }

   private MineshaftStopWalker.Outcome resolveComposeStabilityAlt(Vec3 vec, long longVal) {
      switch (MineshaftStopWalker.StateSnapshot.secondaryStateIndices[this.noLeaps.resolvePhaseForVec(vec, 0.4, null, longVal).ordinal()]) {
         case 1:
            break;
         case 2:
            if (Objects.equals(this.secondaryPosition, vec)) {
               this.noLeaps.updateStatePrimary();
               this.mineshaftWalkPlanner.updateActiveJob();
            } else {
               this.secondaryPosition = vec;
            }
            break;
         case 3:
            this.noLeaps.updateStatePrimary();
            this.mineshaftWalkPlanner.updateActiveJob();
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }

      return MineshaftStopWalker.Outcome.WORKING;
   }

   private MineshaftStopWalker.Outcome resolveEntry(List list, long longVal) {
      Iterable iterable = list;
      MineshaftCombatHelper.Companion COMPANION2 = MineshaftCombatHelper.COMPANION;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         ShaftPoint shaftPoint = (ShaftPoint)item;
         list2.add(MineshaftVectorUtil.toVec3(shaftPoint));
      }

      WalkPath walkPath = MineshaftCombatHelper.Companion.resolveWalkPathForContext(COMPANION2, (List)list2, 3.0F, 0, 4, null);
      if ((walkPath != null) && (walkPath.isEnabled())) {
         return this.resolveMineshaft("the way out is open, " + this.count + " blocks broken");
      } else {
         return longVal - this.altTimestamp >= 40L ? this.resolveMineshaftSecondary("the pathfinder doesn't walk the opened way") : MineshaftStopWalker.Outcome.WORKING;
      }
   }

   private MineshaftStopWalker.Outcome resolveMineshaft(String str) {
      NebulaChatLogger.logText("Mineshaft", this.text + ": " + str);
      this.updateNoLeaps();
      return MineshaftStopWalker.Outcome.OUT;
   }

   private MineshaftStopWalker.Outcome resolveMineshaftSecondary(String str) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      NebulaChatLogger.logText("Mineshaft", this.text + ": no way out from " + player.blockPosition().toShortString() + ", " + str);
      this.altPosition = player.position();
      this.updateNoLeaps();
      return MineshaftStopWalker.Outcome.FAILED;
   }

   public static final Set resolveTrackedSet(MineshaftStopWalker mineshaftStopWalker) {
      return mineshaftStopWalker.trackedSet;
   }

   public static enum LeapKind {
      LEAP,
      WAY,
      CHECK;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static enum Outcome {
      WORKING,
      OUT,
      FAILED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


   public static final class StateSnapshot {
      public static final int[] stateIndices;
      public static final int[] secondaryStateIndices;
      public static final int[] altStateIndices;

      static {
         int[] idxs = new int[MineshaftStopWalker.LeapKind.values().length];

         try {
            idxs[MineshaftStopWalker.LeapKind.LEAP.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[MineshaftStopWalker.LeapKind.WAY.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         try {
            idxs[MineshaftStopWalker.LeapKind.CHECK.ordinal()] = 3;
         } catch (NoSuchFieldError ex3) {
         }

         stateIndices = idxs;
         idxs = new int[MineshaftNavigationHelper.Phase.values().length];

         try {
            idxs[MineshaftNavigationHelper.Phase.WALKING.ordinal()] = 1;
         } catch (NoSuchFieldError ex4) {
         }

         try {
            idxs[MineshaftNavigationHelper.Phase.ARRIVED.ordinal()] = 2;
         } catch (NoSuchFieldError ex5) {
         }

         try {
            idxs[MineshaftNavigationHelper.Phase.FAILED.ordinal()] = 3;
         } catch (NoSuchFieldError ex6) {
         }

         secondaryStateIndices = idxs;
         idxs = new int[MineshaftDrillHelper.WorkingOption.values().length];

         try {
            idxs[MineshaftDrillHelper.WorkingOption.WORKING.ordinal()] = 1;
         } catch (NoSuchFieldError ex7) {
         }

         try {
            idxs[MineshaftDrillHelper.WorkingOption.BROKEN.ordinal()] = 2;
         } catch (NoSuchFieldError ex8) {
         }

         try {
            idxs[MineshaftDrillHelper.WorkingOption.CAPPED.ordinal()] = 3;
         } catch (NoSuchFieldError ex9) {
         }

         try {
            idxs[MineshaftDrillHelper.WorkingOption.MISSED.ordinal()] = 4;
         } catch (NoSuchFieldError ex10) {
         }

         altStateIndices = idxs;
      }
   }
}
