package zip.nebula.client.feature.mining;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequenceScope;
import kotlin.sequences.SequencesKt;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.block.MiningBlock;
public final class VeinTargetSelector {
   public final Function0 actionCallback;
   public final Function0 primaryActionCallback;
   public final ConcurrentHashMap concurrentMap;
   public long timestamp;
   public List items;

   public VeinTargetSelector(Function0 actionCallback2, Function0 primaryActionCallback2) {
      this.actionCallback = actionCallback2;
      this.primaryActionCallback = primaryActionCallback2;
      this.concurrentMap = new ConcurrentHashMap();
      this.timestamp = Long.MIN_VALUE;
      this.items = CollectionsKt.emptyList();
   }

   public final boolean isState() {
      return (Boolean)this.actionCallback.invoke() && ((Number)this.primaryActionCallback.invoke()).intValue() > 0;
   }

   public final VeinTargetSelector.Evaluation resolveBlockPos(BlockPos pos, MiningBlock miningBlock, Function1 callback) {
      Sequence sequence = this.resolveSequence(pos);
      int idx = 0;

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         BlockPos pos2 = (BlockPos)item;
         if (!this.isBlockPos(pos2, callback) && Objects.equals(callback.invoke(pos2), miningBlock)) {
            if (++idx < 0) {
               CollectionsKt.throwCountOverflow();
            }
         }
      }

      return this.resolveCount(((Number)this.primaryActionCallback.invoke()).intValue(), idx);
   }

   public final boolean isBlockPos(BlockPos pos, Function1 callback) {
      VeinTargetSelector.Pending pending = (VeinTargetSelector.Pending)this.concurrentMap.get(pos);
      if (pending == null) {
         return false;
      } else {
         VeinTargetSelector.Pending pending2 = pending;
         if (System.currentTimeMillis() < pending2.getExpiresAt() && Objects.equals(callback.invoke(pos), pending2.getBlockType())) {
            return true;
         } else {
            this.concurrentMap.remove(pos);
            return false;
         }
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd3fe0} ({@code Java_zip_nebula_client_lllIIlIlIlIllIIlIlIlIIIlIIIllIlIlIIIllIlIIIIllIllIlIIIIIllIIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIIlIlIlIllIIlIlIlIIIlIIIllIlIlIIIllIlIIIIllIllIlIIIIIllIIIlIl}
    * @jniSymbol {@code llIIIllIIIlIIIlIllllIllIIllIllllllIllIlIlIlIlllIIIlIlllllllIlIlI}
    */
   public final native void populateVeinCandidates(
      BlockPos pos, MiningBlock miningBlock, Function1 callback, List list
   );

   public final List resolveItems(boolean flag, Function0 action, Function1 callback) {
      if (flag && this.isState()) {
         long nowMs = System.currentTimeMillis();
         if (this.timestamp != Long.MIN_VALUE && nowMs - this.timestamp < 250L) {
            return this.items;
         } else {
            this.timestamp = nowMs;
            Iterable iterable = (Iterable)action.invoke();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               Pair pair = (Pair)item;
               BlockPos pos = (BlockPos)pair.component1();
               MiningBlock miningBlock = (MiningBlock)pair.component2();
               list.add(TuplesKt.to(pos, this.resolveBlockPos(pos, miningBlock, callback)));
            }

            this.items = (List)list;
            return this.items;
         }
      } else {
         this.items = CollectionsKt.emptyList();
         return this.items;
      }
   }

   public final Set resolveItemSet(Function1 callback) {
      if (!this.isState()) {
         return SetsKt.emptySet();
      } else {
         Iterable iterable = CollectionsKt.toList(this.concurrentMap.keySet());

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            this.isBlockPos(pos, callback);
         }

         return CollectionsKt.toSet(this.concurrentMap.keySet());
      }
   }

   public final void resetState() {
      this.concurrentMap.clear();
      this.timestamp = Long.MIN_VALUE;
      this.items = CollectionsKt.emptyList();
   }

   private VeinTargetSelector.Evaluation resolveCount(int idx, int offset) {
      int index = RangesKt.coerceAtLeast(idx, 0);
      int index2 = RangesKt.coerceAtLeast(offset, 0);
      int index3 = index / 100;
      double value = (double)(index % 100) / 100.0;
      int index4 = index3 + (value > 0.0 ? 1 : 0);
      double value2 = (double)Math.min(index2, index3) + (index2 > index3 ? value : 0.0);
      return new VeinTargetSelector.Evaluation(index2, value2, index2 >= index4);
   }

   private Sequence resolveSequence(BlockPos pos) {
      return SequencesKt.sequence(new VeinTargetSelector.CoroutineTask(pos, null));
   }

   private static final boolean isTransformCallback(Function1 callback, MiningBlock miningBlock, VeinTargetSelector veinTargetSelector, BlockPos pos) {
      return Objects.equals(callback.invoke(pos), miningBlock) && !veinTargetSelector.isBlockPos(pos, callback);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfd3fe0}
    * JNI Export: {@code Java_zip_nebula_client_lllIIlIlIlIllIIlIlIlIIIlIIIllIlIlIIIllIlIIIIllIllIlIIIIIllIIIlIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/lllIIlIlIlIllIIlIlIlIIIlIIIllIlIlIIIllIlIIIIllIllIlIIIIIllIIIlIl}
    */
   private static native void $obliqa();

   public static final class Evaluation {
      public final int neighborCount;
      public final double expectedExtraBlocks;
      public final boolean fullyUtilized;

      public Evaluation(int neighborCount2, double expectedExtraBlocks2, boolean fullyUtilized2) {
         this.neighborCount = neighborCount2;
         this.expectedExtraBlocks = expectedExtraBlocks2;
         this.fullyUtilized = fullyUtilized2;
      }

      public final int getNeighborCount() {
         return this.neighborCount;
      }

      public final double getExpectedExtraBlocks() {
         return this.expectedExtraBlocks;
      }

      public final boolean isFullyUtilized() {
         return this.fullyUtilized;
      }

      @Override
      public String toString() {
         boolean fullyUtilized2 = this.fullyUtilized;
         double expectedExtraBlocks2 = this.expectedExtraBlocks;
         int neighborCount2 = this.neighborCount;
         return "Evaluation(neighborCount=" + neighborCount2 + ", expectedExtraBlocks=" + expectedExtraBlocks2 + ", fullyUtilized=" + fullyUtilized2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.neighborCount);
         idx = idx * 31 + Double.hashCode(this.expectedExtraBlocks);
         return idx * 31 + Boolean.hashCode(this.fullyUtilized);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VeinTargetSelector.Evaluation)) {
            return false;
         } else {
            VeinTargetSelector.Evaluation evaluation = (VeinTargetSelector.Evaluation)other;
            if (this.neighborCount != evaluation.neighborCount) {
               return false;
            } else {
               return !(Double.compare(this.expectedExtraBlocks, evaluation.expectedExtraBlocks) != 0) && (this.fullyUtilized == evaluation.fullyUtilized);
            }
         }
      }
   }

   public static final class Pending {
      public final MiningBlock blockType;
      public final long expiresAt;

      public Pending(MiningBlock blockType2, long expiresAt2) {
         this.blockType = blockType2;
         this.expiresAt = expiresAt2;
      }

      public final MiningBlock getBlockType() {
         return this.blockType;
      }

      public final long getExpiresAt() {
         return this.expiresAt;
      }

      @Override
      public String toString() {
         long expiresAt2 = this.expiresAt;
         MiningBlock blockType2 = this.blockType;
         return "Pending(blockType=" + blockType2 + ", expiresAt=" + expiresAt2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.blockType.hashCode();
         return idx * 31 + Long.hashCode(this.expiresAt);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VeinTargetSelector.Pending)) {
            return false;
         } else {
            VeinTargetSelector.Pending pending = (VeinTargetSelector.Pending)other;
            return (Objects.equals(this.blockType, pending.blockType)) && (this.expiresAt == pending.expiresAt);
         }
      }
   }

   public static final class CoroutineTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {
      public int count;
      public int primaryCount;
      public int secondaryCount;
      public int alternateCount;
      public Object receiver;
      public final BlockPos blockPos;

      public CoroutineTask(BlockPos blockPos2, Continuation continuation) {
         super(2, continuation);
         this.blockPos = blockPos2;
      }

      @Override
      public final Object invokeSuspend(Object param1) {
         SequenceScope scope = (SequenceScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         int dx;
         int dy;
         int dz;
         boolean resuming;
         switch (this.alternateCount) {
            case 0:
               ResultKt.throwOnFailure(param1);
               dx = -1;
               dy = -1;
               dz = -1;
               resuming = false;
               break;
            case 1:
               dz = this.secondaryCount;
               dy = this.primaryCount;
               dx = this.count;
               ResultKt.throwOnFailure(param1);
               resuming = true;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         for (; dx < 2; dx++) {
            for (; dy < 2; dy++) {
               for (; dz < 2; dz++) {
                  if (resuming) {
                     resuming = false;
                     continue;
                  }
                  if (dx == 0 && dy == 0 && dz == 0) {
                     continue;
                  }
                  this.receiver = scope;
                  this.count = dx;
                  this.primaryCount = dy;
                  this.secondaryCount = dz;
                  this.alternateCount = 1;
                  if (scope.yield(this.blockPos.offset(dx, dy, dz), this) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }
               dz = -1;
            }
            dy = -1;
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         VeinTargetSelector.CoroutineTask coroutineTask = new VeinTargetSelector.CoroutineTask(this.blockPos, continuation);
         coroutineTask.receiver = obj;
         return coroutineTask;
      }

      public final Object invokeSuspendBody(SequenceScope sequenceScope, Continuation continuation) {
         return ((VeinTargetSelector.CoroutineTask)this.create(sequenceScope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((SequenceScope)obj, (Continuation)obj2);
      }
   }
}
