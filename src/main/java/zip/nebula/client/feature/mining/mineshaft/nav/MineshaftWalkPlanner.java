package zip.nebula.client.feature.mining.mineshaft.nav;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.pathfinding.grid.BlockPassabilityGrid;
import zip.nebula.client.util.pathfinding.grid.BlockShapeCache;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.BlockArea;
import zip.nebula.client.util.world.BlockPosCodec;
import zip.nebula.client.util.world.PackedBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.core.MiningPositionHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftGridWorldView;
import zip.nebula.client.feature.mining.vein.route.TunnelOpeningPlanner;
public final class MineshaftWalkPlanner {
   public final BlockShapeCache entry = new BlockShapeCache();
   public MineshaftGridWorldView mineshaftGridWorld;
   public final HashSet trackedSet = new HashSet();
   public final HashMap entriesMap = new HashMap();
   public final MutableBlockPos scratchPos = new MutableBlockPos();
   public final ArrayList entriesList = new ArrayList();
   public BlockArea secondaryEntry;
   public int count;
   public boolean enabled;
   public MineshaftWalkPlanner.StateSnapshot altEntry;
   public Job activeJob;
   public int secondaryCount;
   public int altCount;
   public volatile MineshaftWalkPlanner.SecondaryStateSnapshot fallbackEntry;
   public TunnelOpeningPlanner.Opening extraEntry;

   public final boolean isAltEntry() {
      return this.altEntry != null || this.extraEntry != null;
   }

   public final void updateActiveJob() {
      if (this.activeJob != null) {
         KotlinStdlib.cancelJob(this.activeJob, null, 1);
      }

      this.activeJob = null;
      int idx = this.secondaryCount++;
      this.fallbackEntry = null;
      this.altEntry = null;
      this.extraEntry = null;
      this.secondaryEntry = null;
      this.altCount = 0;
   }

   public final void updateBlockPos(BlockPos pos, List list, int idx, Set set) {
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         Vec3 vec = (Vec3)item;
         list2.add(BlockPos.containing(vec.x, vec.y - 0.001, vec.z).above());
      }

      iterable = CollectionsKt.distinct((List)list2);
      list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         BlockPos pos2 = (BlockPos)item2;
         list2.add(new PackedBlockPos(pos2.getX(), pos2.getY(), pos2.getZ()));
      }

      List list3 = (List)list2;
      this.updateMineshaftGrid(new MineshaftWalkPlanner.StateSnapshot(new PackedBlockPos(pos.getX(), pos.getY(), pos.getZ()), list3, idx, new HashSet(set), false));
   }

   public final void updateBlockPosSecondary(BlockPos pos, List list, int idx, Set set) {
      this.updateMineshaftGrid(new MineshaftWalkPlanner.StateSnapshot(new PackedBlockPos(pos.getX(), pos.getY(), pos.getZ()), list, idx, new HashSet(set), true));
   }

   private void updateMineshaftGrid(MineshaftWalkPlanner.StateSnapshot altEntry2) {
      this.updateActiveJob();
      if (this.mineshaftGridWorld == null) {
         this.mineshaftGridWorld = MineshaftGridWorldView.COMPANION.resolveMineshaftGrid(MineshaftBounds.INSTANCE.getPADDED_AREA());
      }

      Iterable entriesList2 = this.entriesList;

      for (Object item : entriesList2) {
         BlockPos pos = (BlockPos)item;
         this.setMineshaftGrid(pos);
      }

      this.entriesList.clear();
      this.altEntry = altEntry2;
      PackedBlockPos entry2 = altEntry2.getEntry();
      BlockArea blockArea = new BlockArea(
         entry2.getBlockX() - 18,
         entry2.getBlockY() - 14,
         entry2.getBlockZ() - 18,
         entry2.getBlockX() + 18,
         entry2.getBlockY() + 14 + 1,
         entry2.getBlockZ() + 18
      );
      BlockArea blockArea2 = this.enabled ? blockArea : MineshaftBounds.INSTANCE.getPADDED_AREA();
      this.secondaryEntry = blockArea2;
      this.count = blockArea2.getMinX();
   }

   public final MineshaftWalkPlanner.Contract resolveExtraEntry(Long longVal) {
      TunnelOpeningPlanner.Opening extraEntry2 = this.extraEntry;
      if (extraEntry2 != null) {
         return this.resolveExtraEntrySecondary(longVal);
      } else if (this.altEntry == null) {
         return new MineshaftWalkPlanner.Contract.Stop("nothing planned");
      } else {
         MineshaftWalkPlanner.StateSnapshot altEntry2 = this.altEntry;
         BlockArea secondaryEntry2 = this.secondaryEntry;
         if (secondaryEntry2 != null) {
            this.updateMineshaftGridAlt(secondaryEntry2);
            if (this.count <= secondaryEntry2.getMaxX()) {
               return MineshaftWalkPlanner.Contract.WaitSpec.INSTANCE;
            } else {
               this.secondaryEntry = null;
               if (Objects.equals(secondaryEntry2, MineshaftBounds.INSTANCE.getPADDED_AREA())) {
                  this.enabled = true;
               }

               this.updateTrackedSet(altEntry2);
               return MineshaftWalkPlanner.Contract.WaitSpec.INSTANCE;
            }
         } else {
            MineshaftWalkPlanner.SecondaryStateSnapshot secondaryStateSnapshot;
            if (this.fallbackEntry != null) {
               MineshaftWalkPlanner.SecondaryStateSnapshot fallbackEntry2 = this.fallbackEntry;
               secondaryStateSnapshot = fallbackEntry2.getCount() == this.secondaryCount ? fallbackEntry2 : null;
            } else {
               secondaryStateSnapshot = null;
            }

            MineshaftWalkPlanner.SecondaryStateSnapshot secondaryStateSnapshot2 = secondaryStateSnapshot;
            if (secondaryStateSnapshot2 == null) {
               this.altCount++;
               return this.altCount < 200 ? MineshaftWalkPlanner.Contract.WaitSpec.INSTANCE : new MineshaftWalkPlanner.Contract.Stop("the plan didn't land in 10 s");
            } else {
               this.fallbackEntry = null;
               this.activeJob = null;
               this.altEntry = null;
               Iterable entriesList2 = this.entriesList;

               for (Object item : entriesList2) {
                  BlockPos pos = (BlockPos)item;
                  this.setMineshaftGrid(pos);
               }

               this.entriesList.clear();
               TunnelOpeningPlanner.TunnelResult entry2 = secondaryStateSnapshot2.getEntry();
               MineshaftWalkPlanner.Contract contract;
               if (entry2 == null) {
                  contract = new MineshaftWalkPlanner.Contract.Stop("the way couldn't be planned: " + secondaryStateSnapshot2.getText());
               } else if (Objects.equals(entry2, TunnelOpeningPlanner.NotNeeded.INSTANCE)) {
                  contract = new MineshaftWalkPlanner.Contract.Stop("the walk graph walks to a cell the pathfinder doesn't");
               } else if (Objects.equals(entry2, TunnelOpeningPlanner.NoWay.INSTANCE)) {
                  contract = new MineshaftWalkPlanner.Contract.Stop("no way of at most " + altEntry2.getCount() + " blocks");
               } else {
                  if (!(entry2 instanceof TunnelOpeningPlanner.Opening)) {
                     throw new NoWhenBranchMatchedException();
                  }

                  this.extraEntry = (TunnelOpeningPlanner.Opening)entry2;
                  contract = MineshaftWalkPlanner.Contract.WaitSpec.INSTANCE;
               }

               return contract;
            }
         }
      }
   }

   public final void setMineshaftGrid(BlockPos pos) {
      if (this.mineshaftGridWorld != null) {
         MineshaftGridWorldView mineshaftGridWorld2 = this.mineshaftGridWorld;
         if (this.activeJob != null) {
            this.entriesList.add(pos.immutable());
         } else if (MineshaftBounds.INSTANCE.getPADDED_AREA().contains(pos.getX(), pos.getY(), pos.getZ())) {
            BlockState blockState = MinecraftAccessor.getLevel().getBlockState(pos);
            mineshaftGridWorld2.updateEntry(pos.getX(), pos.getY(), pos.getZ(), this.entry.getOrParseShape(blockState));
            if (this.shouldEntriesMap(blockState, pos)) {
               this.trackedSet.add(BlockPosCodec.INSTANCE.resolveTimestamp(pos.getX(), pos.getY(), pos.getZ()));
            } else {
               this.trackedSet.remove(BlockPosCodec.INSTANCE.resolveTimestamp(pos.getX(), pos.getY(), pos.getZ()));
            }
         }
      }
   }

   private MineshaftWalkPlanner.Contract resolveExtraEntrySecondary(Long longVal) {
      if (this.extraEntry == null) {
         return MineshaftWalkPlanner.Contract.UsedSpec.INSTANCE;
      } else {
         TunnelOpeningPlanner.Opening extraEntry2 = this.extraEntry;
         ClientLevel level = MinecraftAccessor.getLevel();
         LocalPlayer player = MinecraftAccessor.getPlayer();
         PackedBlockPos from = extraEntry2.getFrom();

         for (TunnelOpeningPlanner.Step step : ((Iterable<TunnelOpeningPlanner.Step>)(extraEntry2.getSteps()))) {
            Iterable blocks = step.getBlocks();
            boolean flag = false;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(blocks, 10));

            for (Object item : blocks) {
               PackedBlockPos packedBlockPos = (PackedBlockPos)item;
               list.add(new BlockPos(packedBlockPos.getBlockX(), packedBlockPos.getBlockY(), packedBlockPos.getBlockZ()));
            }

            blocks = (List)list;
            flag = false;

            Object obj;
            label88: {
               for (Object item2 : blocks) {
                  BlockPos pos = (BlockPos)item2;
                  if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
                     obj = item2;
                     break label88;
                  }
               }

               obj = null;
            }

            BlockPos pos2 = (BlockPos)obj;
            if (pos2 != null) {
               BlockPos pos3 = player.blockPosition();
               flag = pos3.getX() == from.getBlockX() && pos3.getY() == from.getBlockY() && pos3.getZ() == from.getBlockZ();
               boolean matched = Vec3.atCenterOf(pos2).distanceTo(player.getEyePosition()) <= player.blockInteractionRange();
               if (!flag) {
                  if (matched) {
                     long val = pos2.asLong();
                     if (longVal == null) {
                        return new MineshaftWalkPlanner.Contract.Mine(pos2);
                     }

                     if (val != longVal) {
                        return new MineshaftWalkPlanner.Contract.Mine(pos2);
                     }
                  }

                  return new MineshaftWalkPlanner.Contract.Walk(
                     new Vec3((double)from.getBlockX() + 0.5, (double)from.getBlockY(), (double)from.getBlockZ() + 0.5)
                  );
               }

               return new MineshaftWalkPlanner.Contract.Mine(pos2);
            }

            from = step.getFeet();
         }

         this.extraEntry = null;
         return MineshaftWalkPlanner.Contract.UsedSpec.INSTANCE;
      }
   }

   private void updateMineshaftGridAlt(BlockArea blockArea) {
      MineshaftGridWorldView mineshaftGridWorld2 = this.mineshaftGridWorld;
      ClientLevel level = MinecraftAccessor.getLevel();
      long nowNanos = System.nanoTime();

      while (this.count <= blockArea.getMaxX() && System.nanoTime() - nowNanos < 2500000L) {
         int idx = this.count++;
         int index = idx;
         if (idx >= MineshaftBounds.INSTANCE.getPADDED_AREA().getMinX() && idx <= MineshaftBounds.INSTANCE.getPADDED_AREA().getMaxX()) {
            idx = Math.max(blockArea.getMinY(), MineshaftBounds.INSTANCE.getPADDED_AREA().getMinY());
            int index2 = Math.min(blockArea.getMaxY(), MineshaftBounds.INSTANCE.getPADDED_AREA().getMaxY());
            for (; idx <= index2; idx++) {
                  int index3 = Math.max(blockArea.getMinZ(), MineshaftBounds.INSTANCE.getPADDED_AREA().getMinZ());
                  int index4 = Math.min(blockArea.getMaxZ(), MineshaftBounds.INSTANCE.getPADDED_AREA().getMaxZ());
                  for (; index3 <= index4; index3++) {
                        BlockState blockState = level.getBlockState(this.scratchPos.set(index, idx, index3));
                        mineshaftGridWorld2.updateEntry(index, idx, index3, this.entry.getOrParseShape(blockState));
                        long val = BlockPosCodec.INSTANCE.resolveTimestamp(index, idx, index3);
                        if (this.shouldEntriesMap(blockState, this.scratchPos)) {
                           this.trackedSet.add(val);
                        } else {
                           this.trackedSet.remove(val);
                        }

                  }

            }
         }
      }
   }

   private boolean shouldEntriesMap(BlockState blockState, BlockPos pos) {
      Map entriesMap2 = this.entriesMap;
      Object obj = entriesMap2.get(blockState);
      Object item;
      if (obj == null) {
         Boolean isUnbreakableOrFluid = MiningPositionHelper.isUnbreakableOrFluid(blockState, pos);
         entriesMap2.put(blockState, isUnbreakableOrFluid);
         item = isUnbreakableOrFluid;
      } else {
         item = obj;
      }

      return (Boolean)item;
   }

   private void updateTrackedSet(MineshaftWalkPlanner.StateSnapshot stateSnapshot) {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      HashSet set = new HashSet(this.trackedSet);
      set.addAll(stateSnapshot.getEntries());
      MineshaftGridWorldView mineshaftGridWorld2 = this.mineshaftGridWorld;
      int secondaryCount2 = this.secondaryCount;
      this.activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new MineshaftWalkPlanner.AsyncTask(this, stateSnapshot, mineshaftGridWorld2, vec, secondaryCount2, set, null));
   }

   public static final void updateFallbackEntry(MineshaftWalkPlanner mineshaftWalkPlanner, MineshaftWalkPlanner.SecondaryStateSnapshot secondaryStateSnapshot) {
      mineshaftWalkPlanner.fallbackEntry = secondaryStateSnapshot;
   }

   public interface Contract {
      public static final class Mine implements MineshaftWalkPlanner.Contract {
         public final BlockPos block;

         public Mine(BlockPos block2) {
            this.block = block2;
         }

         public final BlockPos getBlock() {
            return this.block;
         }

         @Override
         public String toString() {
            return "Mine(block=" + this.block + ")";
         }

         @Override
         public int hashCode() {
            return this.block.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof MineshaftWalkPlanner.Contract.Mine)) {
               return false;
            } else {
               MineshaftWalkPlanner.Contract.Mine mine = (MineshaftWalkPlanner.Contract.Mine)other;
               return Objects.equals(this.block, mine.block);
            }
         }
      }

      public static final class Walk implements MineshaftWalkPlanner.Contract {
         public final Vec3 feet;

         public Walk(Vec3 feet2) {
            this.feet = feet2;
         }

         public final Vec3 getFeet() {
            return this.feet;
         }

         @Override
         public String toString() {
            return "Walk(feet=" + this.feet + ")";
         }

         @Override
         public int hashCode() {
            return this.feet.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof MineshaftWalkPlanner.Contract.Walk)) {
               return false;
            } else {
               MineshaftWalkPlanner.Contract.Walk walk = (MineshaftWalkPlanner.Contract.Walk)other;
               return Objects.equals(this.feet, walk.feet);
            }
         }
      }

      public static final class WaitSpec implements MineshaftWalkPlanner.Contract {
         public static final MineshaftWalkPlanner.Contract.WaitSpec INSTANCE = new MineshaftWalkPlanner.Contract.WaitSpec();

         @Override
         public String toString() {
            return "Wait";
         }

         @Override
         public int hashCode() {
            return -110621579;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof MineshaftWalkPlanner.Contract.WaitSpec);
         }
      }

      public static final class UsedSpec implements MineshaftWalkPlanner.Contract {
         public static final MineshaftWalkPlanner.Contract.UsedSpec INSTANCE = new MineshaftWalkPlanner.Contract.UsedSpec();

         @Override
         public String toString() {
            return "Used";
         }

         @Override
         public int hashCode() {
            return -110664003;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof MineshaftWalkPlanner.Contract.UsedSpec);
         }
      }

      public static final class Stop implements MineshaftWalkPlanner.Contract {
         public final String why;

         public Stop(String why2) {
            this.why = why2;
         }

         public final String getWhy() {
            return this.why;
         }

         @Override
         public String toString() {
            return "Stop(why=" + this.why + ")";
         }

         @Override
         public int hashCode() {
            return this.why.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof MineshaftWalkPlanner.Contract.Stop)) {
               return false;
            } else {
               MineshaftWalkPlanner.Contract.Stop stop = (MineshaftWalkPlanner.Contract.Stop)other;
               return Objects.equals(this.why, stop.why);
            }
         }
      }
   }


   public static final class StateSnapshot {
      public final PackedBlockPos entry;
      public final List items;
      public final int count;
      public final Set entries;
      public final boolean enabled;

      public StateSnapshot(PackedBlockPos entry2, List items2, int count2, Set entries2, boolean enabled2) {
         this.entry = entry2;
         this.items = items2;
         this.count = count2;
         this.entries = entries2;
         this.enabled = enabled2;
      }

      public final PackedBlockPos getEntry() {
         return this.entry;
      }

      public final List getItems() {
         return this.items;
      }

      public final int getCount() {
         return this.count;
      }

      public final Set getEntries() {
         return this.entries;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final MineshaftWalkPlanner this$0;
      public final MineshaftWalkPlanner.StateSnapshot entry;
      public final MineshaftGridWorldView mineshaftGridWorld;
      public final Vec3 position;
      public final int count;
      public final HashSet trackedSet;

      public AsyncTask(MineshaftWalkPlanner this0, MineshaftWalkPlanner.StateSnapshot entry2, MineshaftGridWorldView mineshaftGridWorld2, Vec3 position2, int count2, HashSet trackedSet2, Continuation continuation) {
         super(2, continuation);
         this.this$0 = this0;
         this.entry = entry2;
         this.mineshaftGridWorld = mineshaftGridWorld2;
         this.position = position2;
         this.count = count2;
         this.trackedSet = trackedSet2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               MineshaftWalkPlanner this0 = this.this$0;

               MineshaftWalkPlanner.SecondaryStateSnapshot secondaryStateSnapshot;
               MineshaftWalkPlanner mineshaftWalkPlanner;
               try {
                  mineshaftWalkPlanner = this0;
                  BlockPassabilityGrid blockPassabilityGrid = (arg, idx, index) -> MineshaftWalkPlanner.AsyncTask.matchesTrackedSet(this.trackedSet, arg, idx, index);
                  TunnelOpeningPlanner.TunnelResult tunnelResult = this.entry.isEnabled()
                     ? TunnelOpeningPlanner.INSTANCE
                        .planOpeningNearPoints(
                           this.mineshaftGridWorld, blockPassabilityGrid, this.position.x, this.position.y, this.position.z, this.entry.getItems(), 3, this.entry.getCount()
                        )
                     : TunnelOpeningPlanner.INSTANCE
                        .planOpeningToTargets(
                           this.mineshaftGridWorld,
                           blockPassabilityGrid,
                           this.position.x,
                           this.position.y,
                           this.position.z,
                           this.entry.getEntry(),
                           this.entry.getItems(),
                           this.entry.getCount()
                        );
                  secondaryStateSnapshot = new MineshaftWalkPlanner.SecondaryStateSnapshot(this.count, tunnelResult, null);
               } catch (Exception ex) {
                  mineshaftWalkPlanner = this0;
                  secondaryStateSnapshot = new MineshaftWalkPlanner.SecondaryStateSnapshot(this.count, null, ex.toString());
               }

               MineshaftWalkPlanner.updateFallbackEntry(mineshaftWalkPlanner, secondaryStateSnapshot);
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new MineshaftWalkPlanner.AsyncTask(this.this$0, this.entry, this.mineshaftGridWorld, this.position, this.count, this.trackedSet, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((MineshaftWalkPlanner.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final boolean matchesTrackedSet(HashSet set, int idx, int index, int offset) {
         return set.contains(BlockPosCodec.INSTANCE.resolveTimestamp(idx, index, offset));
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class SecondaryStateSnapshot {
      public final int count;
      public final TunnelOpeningPlanner.TunnelResult entry;
      public final String text;

      public SecondaryStateSnapshot(int count2, TunnelOpeningPlanner.TunnelResult entry2, String text2) {
         this.count = count2;
         this.entry = entry2;
         this.text = text2;
      }

      public final int getCount() {
         return this.count;
      }

      public final TunnelOpeningPlanner.TunnelResult getEntry() {
         return this.entry;
      }

      public final String getText() {
         return this.text;
      }
   }
}
