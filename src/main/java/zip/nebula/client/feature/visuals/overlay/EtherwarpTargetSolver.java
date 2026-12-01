package zip.nebula.client.feature.visuals.overlay;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequenceScope;
import kotlin.sequences.SequencesKt;
import kotlinx.coroutines.JobKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.WallBlock;
public final class EtherwarpTargetSolver {
   public final HashMap hit = new HashMap();
   public final HashMap target = new HashMap();
   public final HashMap box = new HashMap();
   public long timestamp;
   public Vec3 vec;
   public long timestampPrimary = -1L;
   public double distance = -1.0;

   public static final boolean matchesFunction(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   private static final boolean matchesVecHolder(EtherwarpTargetSolver.VecHolder vecHolder, Vec3 vec2, EtherwarpTargetSolver.Candidate candidate, Vec3 vec3) {
      if (MinecraftAccessor.getLevel() != vecHolder.getClientLevel()) {
         return false;
      } else {
         Pair pair = RaycastUtil.INSTANCE.traceEtherwarpTarget(Rotation.COMPANION.resolveRotationSecondary(vec3, vec2), vecHolder.getDistance(), true, vec2);
         return (pair != null ? (Boolean)pair.getSecond() : false) && Objects.equals(pair.getFirst(), candidate.getTarget());
      }
   }

   public final Object executeAsync(EtherwarpTargetSolver.VecHolder vecHolder, Function1 callback, Continuation continuation) {
      CoroutineContext context = continuation.getContext();
      if (MinecraftAccessor.getLevel() != vecHolder.getClientLevel()) {
         return Unit.INSTANCE;
      } else {
         Vec3 vec2 = this.vec;
         boolean flag = vec2 == null || vec2.distanceToSqr(vecHolder.getVec()) > 0.01;
         if (flag || this.timestampPrimary != vecHolder.getTimestamp() || this.distance != vecHolder.getDistance()) {
            int idx = ((int)(this.timestamp++));
            if (flag) {
               this.vec = vecHolder.getVec();
            }

            this.timestampPrimary = vecHolder.getTimestamp();
            this.distance = vecHolder.getDistance();
         }

         Vec3 vec3 = this.vec;
         if (this.vec == null) {
            vec3 = vecHolder.getVec();
         }

         Vec3 vec4 = vec3;
         final kotlin.jvm.functions.Function1 captured1 = pos -> EtherwarpTargetSolver.matchesVecHolderPrimary(vecHolder, (BlockPos) pos);
         this.hit.keySet().removeIf(((java.util.function.Predicate) arg -> EtherwarpTargetSolver.matchesFunction(captured1, arg)));
         final kotlin.jvm.functions.Function1 captured2 = pos -> EtherwarpTargetSolver.matchesVecHolder(vecHolder, (BlockPos) pos);
         this.target.keySet().removeIf(((java.util.function.Predicate) arg -> EtherwarpTargetSolver.matchesFunctionPrimary(captured2, arg)));
         HashSet set = new HashSet();
         HashSet set2 = new HashSet();
         boolean matched = false;
         long nowNanos = System.nanoTime();

         for (BlockPos pos2 : ((Iterable<BlockPos>)(KotlinResultUtils.iterable(vecHolder.getSequence())))) {
            JobKt.ensureActive(context);
            if (MinecraftAccessor.getLevel() != vecHolder.getClientLevel()) {
               return Unit.INSTANCE;
            }

            AABB bounds = new AABB(
               (double)(pos2.getX() << 4),
               (double)(pos2.getY() << 4),
               (double)(pos2.getZ() << 4),
               (double)((pos2.getX() << 4) + 16),
               (double)((pos2.getY() << 4) + 17),
               (double)((pos2.getZ() << 4) + 16)
            );
            if (vecHolder.getFrustum().isVisible(bounds)) {
               List list = (List)this.hit.get(pos2);
               if (list == null) {
                  ArrayList list2 = new ArrayList();
                  if (!vecHolder.getClientLevel()
                     .getChunk(pos2.getX(), pos2.getZ())
                     .getSection(vecHolder.getClientLevel().getSectionIndexFromSectionY(pos2.getY()))
                     .hasOnlyAir()) {
                     MutableBlockPos mutableBlockPos = new MutableBlockPos();

                     for (int i = 0; i < 16; i++) {
                        JobKt.ensureActive(context);
                        if (MinecraftAccessor.getLevel() != vecHolder.getClientLevel()) {
                           return Unit.INSTANCE;
                        }

                        for (int j = 0; j < 16; j++) {
                           for (int k = 0; k < 16; k++) {
                              mutableBlockPos.set((pos2.getX() << 4) + k, (pos2.getY() << 4) + i, (pos2.getZ() << 4) + j);
                              if (RaycastUtil.INSTANCE.isValidEtherwarpTarget(mutableBlockPos)) {
                                 Block block = vecHolder.getClientLevel().getBlockState(mutableBlockPos).getBlock();

                                 byte sizeDp = switch ((Object) (block)) {
         case FenceBlock _ -> 1;
         case FenceGateBlock _ -> 1;
         case WallBlock _ -> 1;
         case null, default -> 0;
      };
                                 BlockPos pos3 = mutableBlockPos.immutable();
                                 BlockPos pos4 = pos3.above(sizeDp);
                                 list2.add(new EtherwarpTargetSolver.Candidate(pos3, pos4, new AABB(pos4)));
                              }
                           }
                        }
                     }
                  }

                  list = list2;
                  Map hit2 = this.hit;
                  hit2.put(pos2, list);
               }

               for (EtherwarpTargetSolver.Candidate candidate : ((Iterable<EtherwarpTargetSolver.Candidate>)(list))) {
                  JobKt.ensureActive(context);
                  if (vecHolder.getFrustum().isVisible(candidate.getBox())
                     && !(this.resolveDistanceForVec(vec4, new AABB(candidate.getHit())) > this.distance * this.distance)) {
                     set.add(candidate.getTarget());
                     EtherwarpTargetSolver.Visibility visibility = (EtherwarpTargetSolver.Visibility)this.target.get(candidate.getHit());
                     EtherwarpTargetSolver.Visibility visibility2;
                     if ((visibility != null) && (visibility.getEpoch() == this.timestamp)) {
                        visibility2 = visibility;
                     } else {
                        EtherwarpTargetSolver.Visibility visibility3 = new EtherwarpTargetSolver.Visibility(
                           this.timestamp, this.resolveVecForVecHolder(vecHolder, vec4, candidate, visibility != null ? visibility.getAim() : null)
                        );
                        this.target.put(candidate.getHit(), visibility3);
                        visibility2 = visibility3;
                     }

                     EtherwarpTargetSolver.Visibility visibility4 = visibility2;
                     if (visibility4.getAim() != null) {
                        set2.add(candidate.getTarget());
                        if (this.box.put(candidate.getTarget(), candidate.getBox()) == null) {
                           matched = true;
                        }
                     } else if (!set2.contains(candidate.getTarget()) && this.box.remove(candidate.getTarget()) != null) {
                        matched = true;
                     }

                     if (matched && System.nanoTime() - nowNanos >= 20000000L) {
                        callback.invoke(CollectionsKt.toList(this.box.values()));
                        matched = false;
                        nowNanos = System.nanoTime();
                     }
                  }
               }
            }
         }

         if (this.box.keySet().retainAll(set)) {
            matched = true;
         }

         if (matched) {
            callback.invoke(CollectionsKt.toList(this.box.values()));
         }

         return Unit.INSTANCE;
      }
   }

   public static final boolean matchesVecHolder(EtherwarpTargetSolver.VecHolder vecHolder, BlockPos pos) {
      return !vecHolder.canHandleBlockPos(new BlockPos(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4));
   }

   private Vec3 resolveVecForVecHolder(EtherwarpTargetSolver.VecHolder vecHolder, Vec3 vec2, EtherwarpTargetSolver.Candidate candidate, Vec3 vec3) {
      BlockPos hit2 = candidate.getHit();
      if (vec3 != null && matchesVecHolder(vecHolder, vec2, candidate, vec3)) {
         return vec3;
      } else {
         Vec3 vec4 = new Vec3((double)hit2.getX() + 0.5, (double)hit2.getY() + 0.5, (double)hit2.getZ() + 0.5);
         if (matchesVecHolder(vecHolder, vec2, candidate, vec4)) {
            return vec4;
         } else {
            double[] doubleVals = new double[]{0.01, 0.5, 0.99};
            double[] doubleVals2 = doubleVals;
            int idx = 0;

            for (int i = doubleVals.length; idx < i; idx++) {
               double value = doubleVals2[idx];
               int index = 0;

               for (int j = doubleVals2.length; index < j; index++) {
                  double value2 = doubleVals2[index];
                  Vec3[] vecs = new Vec3[]{
                     vec2.x < (double)hit2.getX() ? new Vec3((double)hit2.getX() + 0.001, (double)hit2.getY() + value, (double)hit2.getZ() + value2) : null,
                     vec2.x > (double)(hit2.getX() + 1)
                        ? new Vec3((double)hit2.getX() + 0.999, (double)hit2.getY() + value, (double)hit2.getZ() + value2)
                        : null,
                     vec2.y < (double)hit2.getY() ? new Vec3((double)hit2.getX() + value, (double)hit2.getY() + 0.001, (double)hit2.getZ() + value2) : null,
                     vec2.y > (double)(hit2.getY() + 1)
                        ? new Vec3((double)hit2.getX() + value, (double)hit2.getY() + 0.999, (double)hit2.getZ() + value2)
                        : null,
                     vec2.z < (double)hit2.getZ() ? new Vec3((double)hit2.getX() + value, (double)hit2.getY() + value2, (double)hit2.getZ() + 0.001) : null,
                     vec2.z > (double)(hit2.getZ() + 1)
                        ? new Vec3((double)hit2.getX() + value, (double)hit2.getY() + value2, (double)hit2.getZ() + 0.999)
                        : null
                  };
                  Vec3[] vecs2 = vecs;
                  int index2 = 0;

                  for (int k = vecs.length; index2 < k; index2++) {
                     Vec3 vec5 = vecs2[index2];
                     if (vec5 != null && matchesVecHolder(vecHolder, vec2, candidate, vec5)) {
                        return vec5;
                     }
                  }
               }
            }

            return null;
         }
      }
   }

   public static final boolean matchesVecHolderPrimary(EtherwarpTargetSolver.VecHolder vecHolder, BlockPos pos) {
      return !vecHolder.canHandleBlockPos(pos) || vecHolder.getItemSet().contains(pos) || vecHolder.getItemSet().contains(pos.above());
   }

   public static final boolean matchesFunctionPrimary(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   private double resolveDistanceForVec(Vec3 vec2, AABB bounds) {
      double value = vec2.x - RangesKt.coerceIn(vec2.x, bounds.minX, bounds.maxX);
      double value2 = vec2.y - RangesKt.coerceIn(vec2.y, bounds.minY, bounds.maxY);
      double value3 = vec2.z - RangesKt.coerceIn(vec2.z, bounds.minZ, bounds.maxZ);
      return value * value + value2 * value2 + value3 * value3;
   }

   public static final class Candidate {
      public final BlockPos hit;
      public final BlockPos target;
      public final AABB box;

      public Candidate(BlockPos hit2, BlockPos target2, AABB box2) {
         this.hit = hit2;
         this.target = target2;
         this.box = box2;
      }

      public final BlockPos getHit() {
         return this.hit;
      }

      public final BlockPos getTarget() {
         return this.target;
      }

      public final AABB getBox() {
         return this.box;
      }

      @Override
      public String toString() {
         AABB box2 = this.box;
         BlockPos target2 = this.target;
         BlockPos hit2 = this.hit;
         return "Candidate(hit=" + hit2 + ", target=" + target2 + ", box=" + box2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.hit.hashCode();
         idx = idx * 31 + this.target.hashCode();
         return idx * 31 + this.box.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EtherwarpTargetSolver.Candidate)) {
            return false;
         } else {
            EtherwarpTargetSolver.Candidate candidate = (EtherwarpTargetSolver.Candidate)other;
            if (!Objects.equals(this.hit, candidate.hit)) {
               return false;
            } else {
               return (Objects.equals(this.target, candidate.target)) && (Objects.equals(this.box, candidate.box));
            }
         }
      }
   }

   public static final class Visibility {
      public final long epoch;
      public final Vec3 aim;

      public Visibility(long epoch2, Vec3 aim2) {
         this.epoch = epoch2;
         this.aim = aim2;
      }

      public final long getEpoch() {
         return this.epoch;
      }

      public final Vec3 getAim() {
         return this.aim;
      }

      @Override
      public String toString() {
         Vec3 aim2 = this.aim;
         long epoch2 = this.epoch;
         return "Visibility(epoch=" + epoch2 + ", aim=" + aim2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Long.hashCode(this.epoch);
         return idx * 31 + (this.aim == null ? 0 : this.aim.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EtherwarpTargetSolver.Visibility)) {
            return false;
         } else {
            EtherwarpTargetSolver.Visibility visibility = (EtherwarpTargetSolver.Visibility)other;
            return !(this.epoch != visibility.epoch) && (Objects.equals(this.aim, visibility.aim));
         }
      }
   }

   public static final class VecHolder {
      public final Vec3 vec;
      public final double distance;
      public final Frustum frustum;
      public final ClientLevel clientLevel;
      public final long timestamp;
      public final Set itemSet;
      public final int count;
      public final int countPrimary;
      public final int countSecondary;
      public final int countFallback;
      public final int countExtra;
      public final int countAux;

      public VecHolder(Vec3 vec2, double distance2, Frustum frustum2, ClientLevel clientLevel2, long timestamp2, Set itemSet2) {
         this.vec = vec2;
         this.distance = distance2;
         this.frustum = frustum2;
         this.clientLevel = clientLevel2;
         this.timestamp = timestamp2;
         this.itemSet = itemSet2;
         this.count = (int)Math.floor(this.vec.x - this.distance) >> 4;
         this.countPrimary = (int)Math.floor(this.vec.x + this.distance) >> 4;
         this.countSecondary = (int)Math.floor(this.vec.z - this.distance) >> 4;
         this.countFallback = (int)Math.floor(this.vec.z + this.distance) >> 4;
         this.countExtra = Math.max((int)Math.floor(this.vec.y - this.distance), this.clientLevel.getMinY()) >> 4;
         this.countAux = Math.min((int)Math.floor(this.vec.y + this.distance) + 3, this.clientLevel.getMaxY()) >> 4;
      }

      public final Vec3 getVec() {
         return this.vec;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final Frustum getFrustum() {
         return this.frustum;
      }

      public final ClientLevel getClientLevel() {
         return this.clientLevel;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final Set getItemSet() {
         return this.itemSet;
      }

      public final boolean canHandleBlockPos(BlockPos pos) {
         int count2 = this.count;
         int countPrimary2 = this.countPrimary;
         int x = pos.getX();
         if ((count2 <= x) && (x <= countPrimary2)) {
            count2 = this.countExtra;
            countPrimary2 = this.countAux;
            x = pos.getY();
            if ((count2 <= x) && (x <= countPrimary2)) {
               count2 = this.countSecondary;
               countPrimary2 = this.countFallback;
               x = pos.getZ();
               if (((count2 <= x) && (x <= countPrimary2)) && this.canHandleCount(pos.getX(), pos.getZ())) {
                  return true;
               }
            }
         }

         return false;
      }

      public final Sequence getSequence() {
         return SequencesKt.sequence(new EtherwarpTargetSolver.VecHolder.AsyncTask(this, null));
      }

      private boolean canHandleCount(int idx, int index) {
         return this.clientLevel.getChunkSource().hasChunk(idx, index);
      }

      public static final int resolveCountForVecHolder(EtherwarpTargetSolver.VecHolder vecHolder) {
         return vecHolder.count;
      }

      public static final int resolveCountForVecHolderPrimary(EtherwarpTargetSolver.VecHolder vecHolder) {
         return vecHolder.countPrimary;
      }

      public static final int resolveCountForVecHolderSecondary(EtherwarpTargetSolver.VecHolder vecHolder) {
         return vecHolder.countSecondary;
      }

      public static final int resolveCountForVecHolderFallback(EtherwarpTargetSolver.VecHolder vecHolder) {
         return vecHolder.countFallback;
      }

      public static final boolean matchesVecHolder(EtherwarpTargetSolver.VecHolder vecHolder, int idx, int index) {
         return vecHolder.canHandleCount(idx, index);
      }

      public static final int resolveCountForVecHolderExtra(EtherwarpTargetSolver.VecHolder vecHolder) {
         return vecHolder.countExtra;
      }

      public static final int resolveCountForVecHolderAux(EtherwarpTargetSolver.VecHolder vecHolder) {
         return vecHolder.countAux;
      }

      public static final class AsyncTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {
         public int coroutineLabel;
         public int coroutineLabelPrimary;
         public int coroutineLabelSecondary;
         public int coroutineLabelFallback;
         public int coroutineLabelExtra;
         public int coroutineLabelAux;
         public int coroutineLabelNext;
         public Object receiver;
         public final EtherwarpTargetSolver.VecHolder this$0;

         public AsyncTask(EtherwarpTargetSolver.VecHolder this0, Continuation continuation) {
            super(2, continuation);
            this.this$0 = this0;
         }

         @Override
         public final Object invokeSuspend(Object param1) {
            SequenceScope scope = (SequenceScope)this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int x;
            int maxX;
            int z;
            int maxZ;
            int y;
            int maxY;
            boolean resuming;
            switch (this.coroutineLabelNext) {
               case 0:
                  ResultKt.throwOnFailure(param1);
                  x = EtherwarpTargetSolver.VecHolder.resolveCountForVecHolder(this.this$0);
                  maxX = EtherwarpTargetSolver.VecHolder.resolveCountForVecHolderPrimary(this.this$0);
                  z = 0;
                  maxZ = -1;
                  y = 0;
                  maxY = -1;
                  resuming = false;
                  break;
               case 1:
                  maxY = this.coroutineLabelAux;
                  y = this.coroutineLabelExtra;
                  maxZ = this.coroutineLabelFallback;
                  z = this.coroutineLabelSecondary;
                  maxX = this.coroutineLabelPrimary;
                  x = this.coroutineLabel;
                  ResultKt.throwOnFailure(param1);
                  resuming = true;
                  break;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            for (; x <= maxX; x++) {
               if (!resuming) {
                  z = EtherwarpTargetSolver.VecHolder.resolveCountForVecHolderSecondary(this.this$0);
                  maxZ = EtherwarpTargetSolver.VecHolder.resolveCountForVecHolderFallback(this.this$0);
               }
               for (; z <= maxZ; z++) {
                  if (!resuming && !EtherwarpTargetSolver.VecHolder.matchesVecHolder(this.this$0, x, z)) {
                     continue;
                  }
                  if (!resuming) {
                     y = EtherwarpTargetSolver.VecHolder.resolveCountForVecHolderExtra(this.this$0);
                     maxY = EtherwarpTargetSolver.VecHolder.resolveCountForVecHolderAux(this.this$0);
                  }
                  for (; y <= maxY; y++) {
                     if (resuming) {
                        resuming = false;
                        continue;
                     }
                     this.receiver = scope;
                     this.coroutineLabel = x;
                     this.coroutineLabelPrimary = maxX;
                     this.coroutineLabelSecondary = z;
                     this.coroutineLabelFallback = maxZ;
                     this.coroutineLabelExtra = y;
                     this.coroutineLabelAux = maxY;
                     this.coroutineLabelNext = 1;
                     if (scope.yield(new BlockPos(x, y, z), this) == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                  }
               }
            }

            return Unit.INSTANCE;
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            EtherwarpTargetSolver.VecHolder.AsyncTask asyncTask = new EtherwarpTargetSolver.VecHolder.AsyncTask(this.this$0, continuation);
            asyncTask.receiver = obj;
            return asyncTask;
         }

         public final Object executeAsync(SequenceScope sequenceScope, Continuation continuation) {
            return ((EtherwarpTargetSolver.VecHolder.AsyncTask)this.create(sequenceScope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.executeAsync((SequenceScope)obj, (Continuation)obj2);
         }
      }
   }
}
