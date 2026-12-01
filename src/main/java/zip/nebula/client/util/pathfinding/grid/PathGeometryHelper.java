package zip.nebula.client.util.pathfinding.grid;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequenceScope;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.LookPoint;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.search.PathResult;
public final class PathGeometryHelper {
   public static final PathGeometryHelper INSTANCE = new PathGeometryHelper();
   public static Vec3 lastFootPos;

   public final Vec3 getLastFootPos() {
      return lastFootPos;
   }

   public final Vec3 refreshFootPos() {
      lastFootPos = this.computePlayerFootPos();
      return lastFootPos;
   }

   private Vec3 computePlayerFootPos() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec;
      if (player != null) {
         LocalPlayer player2 = player;
         vec = !player2.onClimbable() && !player2.onGround() ? MobHeadTextureUtil.resolveVecForEntityPrimary(player2) : player2.position();
      } else {
         vec = null;
      }

      return vec;
   }

   public final Vec3 resolveStartPos(Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec2 = vec;
      if (vec == null) {
         vec2 = player.isInLiquid() ? player.position() : WorldUtils.topCenterOf(MobHeadTextureUtil.resolveBlockPosForEntity(player));
      }

      return vec2;
   }

   public static Vec3 resolveStartPosDefault(PathGeometryHelper pathGeometryHelper, Vec3 vec, int idx, Object obj) {
      if ((idx & 1) != 0) {
         vec = pathGeometryHelper.computePlayerFootPos();
      }

      return pathGeometryHelper.resolveStartPos(vec);
   }

   public final Vec3 getSnappedStartPos() {
      return (Vec3)this.snapToWalkableSurface(resolveStartPosDefault(this, null, 1, null)).getFirst();
   }

   public final PathResult trimPassedStartNode(PathResult pathResult, Vec3 vec) {
      List keynodes = pathResult.getKeynodes();
      Iterable jumps = pathResult.getJumps();
      boolean flag;
      if (jumps instanceof Collection && ((Collection)jumps).isEmpty()) {
         flag = false;
      } else {
         label88: {
            for (Object item : jumps) {
               RouteJump routeJump = (RouteJump)item;
               if (routeJump.getLaunch() == 0) {
                  flag = true;
                  break label88;
               }
            }

            flag = false;
         }
      }

      if (!flag && this.hasPassedFirstSegment(keynodes, vec)) {
         Iterable lookPoints = pathResult.getLookPoints();
         Collection list = new ArrayList();

         for (Object item2 : lookPoints) {
            LookPoint lookPoint = (LookPoint)item2;
            LookPoint lookPoint2 = lookPoint.getKeynodeIndex() == 0
               ? null
               : (lookPoint.getKeynodeIndex() > 0 ? LookPoint.copyWithDefaults(lookPoint, 0.0, 0.0, 0.0, lookPoint.getKeynodeIndex() - 1, 7, null) : lookPoint);
            if (lookPoint2 != null) {
               LookPoint lookPoint3 = lookPoint2;
               list.add(lookPoint3);
            }
         }

         List list2 = (List)list;
         List list3 = CollectionsKt.drop(keynodes, 1);
         Iterable jumps2 = pathResult.getJumps();
         List list4 = list3;
         Object obj = null;
         list = new ArrayList(CollectionsKt.collectionSizeOrDefault(jumps2, 10));

         for (Object item3 : jumps2) {
            RouteJump routeJump2 = (RouteJump)item3;
            list.add(RouteJump.copyWithDefaults(routeJump2, null, routeJump2.getLaunch() - 1, routeJump2.getLanding() - 1, 1, null));
         }

         List list5 = (List)list;
         return PathResult.copyWithDefaults(
            pathResult,
            (List)obj,
            list4,
            list2,
            list5,
            pathResult.getTimes().size() == keynodes.size() ? CollectionsKt.drop(pathResult.getTimes(), 1) : CollectionsKt.emptyList(),
            1,
            null
         );
      } else {
         return pathResult;
      }
   }

   private boolean hasPassedFirstSegment(List list, Vec3 vec) {
      if (list.size() < 2) {
         return false;
      } else {
         KeyNode keyNode = (KeyNode)list.get(0);
         KeyNode keyNode2 = (KeyNode)list.get(1);
         if (!this.isNearNode(keyNode, vec)) {
            return false;
         } else {
            double value = keyNode2.getX() - keyNode.getX();
            double value2 = keyNode2.getZ() - keyNode.getZ();
            double value3 = value * value + value2 * value2;
            if (value3 <= 1.0E-6) {
               return false;
            } else {
               double value4 = vec.x - keyNode.getX();
               double value5 = vec.z - keyNode.getZ();
               double value6 = value4 * value + value5 * value2;
               double value7 = value6 / value3;
               if (!(value6 <= 1.0E-6) && !(value7 > 1.25)) {
                  double value8 = value4 * value2 - value5 * value;
                  double value9 = Math.abs(value8) / Math.sqrt(value3);
                  return value9 <= 0.85;
               } else {
                  return false;
               }
            }
         }
      }
   }

   private boolean isNearNode(KeyNode keyNode, Vec3 vec) {
      return Math.abs((int)Math.floor(keyNode.getX()) - (int)Math.floor(vec.x)) <= 1
         && Math.abs((int)Math.floor(keyNode.getZ()) - (int)Math.floor(vec.z)) <= 1
         && Math.abs(keyNode.getY() - vec.y) <= 2.0;
   }

   public final NativePathfinderBridge.LineCheck checkSegmentClearance(List list, List list2) {
      return list.size() == 3 && list2.size() == 3
         ? NativePathfinderBridge.INSTANCE
            .checkDirectLine(
               new Vec3(((Number)list.get(0)).doubleValue(), Math.floor(((Number)list.get(1)).doubleValue()) + 1.0, ((Number)list.get(2)).doubleValue()),
               new Vec3(((Number)list2.get(0)).doubleValue(), Math.floor(((Number)list2.get(1)).doubleValue()) + 1.0, ((Number)list2.get(2)).doubleValue())
            )
         : new NativePathfinderBridge.LineCheck(false, true, false);
   }

   public final Pair snapToWalkableSurface(Vec3 vec) {
      SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(vec);
      if (surfaceInfo == null) {
         return new Pair(vec, null);
      } else {
         SurfaceInfo surfaceInfo2 = surfaceInfo;
         BlockPos block = surfaceInfo2.getBlock();
         boolean flag = block.getX() == (int)Math.floor(vec.x) && block.getZ() == (int)Math.floor(vec.z);
         return new Pair(flag ? new Vec3(vec.x, surfaceInfo2.getTop(), vec.z) : surfaceInfo2.getFeet(), null);
      }
   }

   public final boolean isDirectlyOverSurface(Vec3 vec) {
      SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(vec);
      if (surfaceInfo == null) {
         return false;
      } else {
         SurfaceInfo surfaceInfo2 = surfaceInfo;
         return surfaceInfo2.getBlock().getX() == (int)Math.floor(vec.x) && surfaceInfo2.getBlock().getZ() == (int)Math.floor(vec.z);
      }
   }

   public final boolean isStandingOnSurface(Vec3 vec) {
      SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(vec);
      if (surfaceInfo == null) {
         return false;
      } else {
         SurfaceInfo surfaceInfo2 = surfaceInfo;
         double value = surfaceInfo2.getTop() + ((surfaceInfo2.getFlags() & 16) != 0 ? 0.5 : 0.0);
         return Math.abs(surfaceInfo2.getTop() - vec.y) < 0.01 || Math.abs(value - vec.y) < 0.01;
      }
   }

   public final List findAdjacentDropOffs(BlockPos pos) {
      List list = new ArrayList();

      for (int i = -1; i < 2; i++) {
         for (int j = -1; j < 2; j++) {
            if (i != 0 || j != 0) {
               for (int k = 0; -6 < k; k--) {
                  BlockPos pos2 = pos.offset(i, k, j);
                  if (!WorldUtils.getBlockStateOrCached(pos2).getCollisionShape(MinecraftAccessor.getLevel(), pos2).isEmpty()) {
                     break;
                  }

                  if (k == -3) {
                     list.add(pos2);
                     break;
                  }
               }
            }
         }
      }

      return list;
   }

   public final Vec3 findGroundBelow(Vec3 vec, int idx) {
      if (idx < 0) {
         return null;
      } else {
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            return null;
         } else {
            ClientLevel level2 = level;
            BlockPos pos = BlockPos.containing(vec);
            int index = 0;
            for (; index <= idx; index++) {
                  BlockPos pos2 = pos.below(index);
                  if (!level2.isLoaded(pos2)) {
                     return null;
                  }

                  BlockState blockState = level2.getBlockState(pos2);
                  VoxelShape collisionShape = blockState.getCollisionShape(level2, pos2);
                  if (!collisionShape.isEmpty() && blockState.getFluidState().isEmpty()) {
                     double value = (double)pos2.getY() + collisionShape.max(Axis.Y);
                     if (!(vec.y - value > (double)idx + 1.0E-7)) {
                        AABB bounds = new AABB(vec.x - 0.3, value, vec.z - 0.3, vec.x + 0.3, value + 1.5, vec.z + 0.3);
                        Iterable iterable = BlockPos.betweenClosed(
                           BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ),
                           BlockPos.containing(bounds.maxX, bounds.maxY - 1.0E-7, bounds.maxZ)
                        );
                        boolean flag;
                        if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                           flag = true;
                        } else {
                           Iterator it = iterable.iterator();

                           flag = true;
                           while (it.hasNext()) {

                              Object obj = it.next();
                              BlockPos pos3 = (BlockPos)obj;
                              if (!level2.isLoaded(pos3) || !level2.getFluidState(pos3).isEmpty()) {
                                 flag = false;
                                 break;
                              }
                           }
                        }

                        boolean matched = flag;
                        if (matched && this.isAabbCollisionFree(bounds)) {
                           return new Vec3(vec.x, value, vec.z);
                        }
                     }
                  }

                              }

            return null;
         }
      }
   }

   public static Vec3 findGroundBelowDefault(PathGeometryHelper pathGeometryHelper, Vec3 vec, int idx, int index, Object obj) {
      if ((index & 2) != 0) {
         idx = 2;
      }

      return pathGeometryHelper.findGroundBelow(vec, idx);
   }

   public final boolean hasStandingClearance(Vec3 vec) {
      AABB bounds = new AABB(vec.x - 0.3, vec.y + 0.01, vec.z - 0.3, vec.x + 0.3, vec.y + 1.5 - 0.01, vec.z + 0.3);
      return this.isAabbCollisionFree(bounds);
   }

   private boolean isAabbCollisionFree(AABB bounds) {

      for (int i = (int)Math.floor(bounds.minX); (double)i <= Math.floor(bounds.maxX); i++) {
         for (int j = (int)Math.floor(bounds.minY); (double)j <= Math.floor(bounds.maxY); j++) {
            for (int k = (int)Math.floor(bounds.minZ); (double)k <= Math.floor(bounds.maxZ); k++) {
               BlockPos pos = new BlockPos(i, j, k);
               BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos);
               VoxelShape collisionShape = blockStateOrCached.getCollisionShape(MinecraftAccessor.getLevel(), pos);
               if (!collisionShape.isEmpty()) {
                  Iterable iterable = collisionShape.toAabbs();
                  boolean flag;
                  if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                     flag = false;
                  } else {
                     Iterator it = iterable.iterator();

                     flag = false;
                     while (it.hasNext()) {

                        Object obj = it.next();
                        AABB bounds2 = (AABB)obj;
                        if (bounds2.move(pos).intersects(bounds)) {
                           flag = true;
                           break;
                        }
                     }
                  }

                  if (flag) {
                     return false;
                  }
               }
            }
         }
      }

      return true;
   }

   public final List findStepBlockingNeighbors(BlockPos pos, BlockPos pos2) {
      List list = new ArrayList();
      int idx = pos2.getX() - pos.getX();
      int index = pos2.getZ() - pos.getZ();
      boolean flag = idx != 0 && index != 0;

      for (int i = -1; i < 2; i++) {
         for (int j = -1; j < 2; j++) {
            for (int k = -1; k < 2; k++) {
               if (i != 0 || j != 0 || k != 0) {
                  BlockPos pos3 = pos.offset(i, j, k);
                  if (!Objects.equals(pos3, pos2)) {
                     VoxelShape collisionShape = WorldUtils.getBlockStateOrCached(pos3).getCollisionShape(MinecraftAccessor.getLevel(), pos3);
                     if (!collisionShape.isEmpty()
                        && (
                           !flag
                              || (i != idx || k != 0)
                                 && (i != 0 || k != index)
                                 && (i != idx || k != index)
                                 && (i != -idx || k != -index)
                        )) {
                        VoxelShape collisionShape2 = WorldUtils.getBlockStateOrCached(pos).getCollisionShape(MinecraftAccessor.getLevel(), pos3);
                        double value = collisionShape2.isEmpty() ? (double)pos.getY() : (double)pos.getY() + collisionShape2.max(Axis.Y);
                        double value2 = (double)pos3.getY() + collisionShape.max(Axis.Y);
                        if (!(value2 - value <= 0.6125)) {
                           list.add(pos3);
                        }
                     }
                  }
               }
            }
         }
      }

      return list;
   }

   public final Sequence sweepAabbSteps(AABB bounds, AABB bounds2) {
      return SequencesKt.sequence(new PathGeometryHelper.SweptAabbSequence(bounds, bounds2, null));
   }

   public final boolean collidesAlongSweep(AABB bounds, AABB bounds2, CollisionGetter collisionGetter) {
      AABB bounds3 = bounds.deflate(1.0E-5);
      Vec3 vec = bounds2.getMinPosition().subtract(bounds.getMinPosition());
      Iterable blockCollisions = collisionGetter.getBlockCollisions(null, bounds.minmax(bounds2));
      Vec3 vec2 = vec;
      AABB bounds4 = bounds3;
      Collection list = new ArrayList();

      for (Object item : blockCollisions) {
         VoxelShape voxelShape = (VoxelShape)item;
         Iterable iterable = voxelShape.toAabbs();
         CollectionsKt.addAll(list, iterable);
      }

      List list2 = (List)list;
      return bounds4.collidedAlongVector(vec2, list2);
   }

   public static boolean collidesAlongSweepDefault(PathGeometryHelper pathGeometryHelper, AABB bounds, AABB bounds2, CollisionGetter collisionGetter, int idx, Object obj) {
      if ((idx & 4) != 0) {
         collisionGetter = MinecraftAccessor.getLevel();
      }

      return pathGeometryHelper.collidesAlongSweep(bounds, bounds2, collisionGetter);
   }

   public static final class SweptAabbSequence extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {
      public Object cornerPairs;
      public Object previousBox;
      public Object currentBox;
      public int totalSteps;
      public int stepIndex;
      public double progress;
      public int label;
      public Object receiver;
      public final AABB startBox;
      public final AABB endBox;

      public SweptAabbSequence(AABB startBox2, AABB endBox2, Continuation continuation) {
         super(2, continuation);
         this.startBox = startBox2;
         this.endBox = endBox2;
      }

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         SequenceScope receiver2 = (SequenceScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Pair[] pairs;
         int idx;
         int index;
         AABB bounds;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               Pair[] pairs2 = new Pair[]{
                  TuplesKt.to(
                     new Vec3(this.startBox.minX, this.startBox.minY, this.startBox.minZ), new Vec3(this.endBox.minX, this.endBox.minY, this.endBox.minZ)
                  ),
                  TuplesKt.to(
                     new Vec3(this.startBox.minX, this.startBox.minY, this.startBox.maxZ), new Vec3(this.endBox.minX, this.endBox.minY, this.endBox.maxZ)
                  ),
                  TuplesKt.to(
                     new Vec3(this.startBox.maxX, this.startBox.minY, this.startBox.minZ), new Vec3(this.endBox.maxX, this.endBox.minY, this.endBox.minZ)
                  ),
                  TuplesKt.to(
                     new Vec3(this.startBox.maxX, this.startBox.minY, this.startBox.maxZ), new Vec3(this.endBox.maxX, this.endBox.minY, this.endBox.maxZ)
                  ),
                  TuplesKt.to(
                     new Vec3(this.startBox.minX, this.startBox.maxY, this.startBox.minZ), new Vec3(this.endBox.minX, this.endBox.maxY, this.endBox.minZ)
                  ),
                  TuplesKt.to(
                     new Vec3(this.startBox.minX, this.startBox.maxY, this.startBox.maxZ), new Vec3(this.endBox.minX, this.endBox.maxY, this.endBox.maxZ)
                  ),
                  TuplesKt.to(
                     new Vec3(this.startBox.maxX, this.startBox.maxY, this.startBox.minZ), new Vec3(this.endBox.maxX, this.endBox.maxY, this.endBox.minZ)
                  ),
                  TuplesKt.to(
                     new Vec3(this.startBox.maxX, this.startBox.maxY, this.startBox.maxZ), new Vec3(this.endBox.maxX, this.endBox.maxY, this.endBox.maxZ)
                  )
               };
               pairs = pairs2;
               Pair[] pairs3 = pairs2;
               if (pairs2.length == 0) {
                  throw new NoSuchElementException();
               }

               Pair pair = pairs2[0];
               boolean flag = false;
               Vec3 vec = (Vec3)pair.component1();
               Vec3 vec2 = (Vec3)pair.component2();
               double distance = vec.distanceTo(vec2);
               int index2 = 1;
               int lastIndex = ArraysKt.getLastIndex(pairs2);
               for (; index2 <= lastIndex; index2++) {
                     Pair pair2 = pairs3[index2];
                     Vec3 vec3 = (Vec3)pair2.component1();
                     Vec3 vec4 = (Vec3)pair2.component2();
                     double distance2 = vec3.distanceTo(vec4);
                     distance = Math.max(distance, distance2);
                                    }

               idx = RangesKt.coerceAtLeast((int)Math.ceil(distance * (double)10), 1);
               bounds = this.startBox;
               AABB startBox2 = this.startBox;
               Continuation continuation = this;
               this.receiver = receiver2;
               this.cornerPairs = SpillingKt.nullOutSpilledVariable(pairs2);
               this.previousBox = bounds;
               this.totalSteps = idx;
               this.label = 1;
               if (receiver2.yield(startBox2, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }

               index = 1;
               if (index > idx) {
                  return Unit.INSTANCE;
               }
               break;
            case 1:
               idx = this.totalSteps;
               bounds = (AABB)this.previousBox;
               pairs = (Pair[])this.cornerPairs;
               ResultKt.throwOnFailure(obj);
               index = 1;
               if (index > idx) {
                  return Unit.INSTANCE;
               }
               break;
            case 2:
               double progress2 = this.progress;
               index = this.stepIndex;
               idx = this.totalSteps;
               AABB currentBox2 = (AABB)this.currentBox;
               bounds = (AABB)this.previousBox;
               pairs = (Pair[])this.cornerPairs;
               ResultKt.throwOnFailure(obj);
               if (PathGeometryHelper.collidesAlongSweepDefault(PathGeometryHelper.INSTANCE, bounds, currentBox2, null, 4, null)) {
                  return Unit.INSTANCE;
               }

               bounds = currentBox2;
               if (index == idx) {
                  return Unit.INSTANCE;
               }

               index++;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         for (; index <= idx; index++) {
            double value = (double)index / (double)idx;
            AABB bounds2 = new AABB(
               this.startBox.minX + (this.endBox.minX - this.startBox.minX) * value,
               this.startBox.minY + (this.endBox.minY - this.startBox.minY) * value,
               this.startBox.minZ + (this.endBox.minZ - this.startBox.minZ) * value,
               this.startBox.maxX + (this.endBox.maxX - this.startBox.maxX) * value,
               this.startBox.maxY + (this.endBox.maxY - this.startBox.maxY) * value,
               this.startBox.maxZ + (this.endBox.maxZ - this.startBox.maxZ) * value
            );
            Continuation continuation2 = this;
            this.receiver = receiver2;
            this.cornerPairs = SpillingKt.nullOutSpilledVariable(pairs);
            this.previousBox = bounds;
            this.currentBox = bounds2;
            this.totalSteps = idx;
            this.stepIndex = index;
            this.progress = value;
            this.label = 2;
            if (receiver2.yield(bounds2, continuation2) == coroutineSuspended) {
               return coroutineSuspended;
            }

            if (PathGeometryHelper.collidesAlongSweepDefault(PathGeometryHelper.INSTANCE, bounds, bounds2, null, 4, null)) {
               break;
            }

            bounds = bounds2;
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         PathGeometryHelper.SweptAabbSequence sweptAabbSequence = new PathGeometryHelper.SweptAabbSequence(this.startBox, this.endBox, continuation);
         sweptAabbSequence.receiver = obj;
         return sweptAabbSequence;
      }

      public final Object invokeSequence(SequenceScope sequenceScope, Continuation continuation) {
         return ((PathGeometryHelper.SweptAabbSequence)this.create(sequenceScope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSequence((SequenceScope)obj, (Continuation)obj2);
      }
   }
}
