package zip.nebula.client.feature.rift.snake;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class LivingMetalSnake {
   public final int snakeId;
   public final ArrayDeque blocks;
   public LivingMetalSnake.State state;
   public Instant lastHeadAdvanceTime;
   public Instant lastSegmentRemovedTime;
   public Instant lastInteractionTime;
   public Instant lastSecondaryTime;
   public Instant headMissingSince;
   public BlockPos lastRemovedBlock;
   public Instant emptiedAt;
   public final ArrayDeque stepIntervals;
   public static final int COMPOSE_STABILITY;
   public static final long EMPTY_GRACE_DURATION;
   public static final long MIN_STEP_INTERVAL;
   public static final long MAX_STEP_INTERVAL;

   public final void appendTailBlock(BlockPos pos) {
      BlockPos pos2 = pos.immutable();
      if (!this.blocks.contains(pos2)) {
         this.blocks.addLast(pos2);
      }
   }

   private int squaredBlockDistance(BlockPos pos, BlockPos pos2) {
      int idx = pos.getX() - pos2.getX();
      int index = pos.getY() - pos2.getY();
      int index2 = pos.getZ() - pos2.getZ();
      return idx * idx + index * index + index2 * index2;
   }

   public final LivingMetalSnake.State getState() {
      return this.state;
   }

   public final void updateState(Function1 callback) {
      BlockPos head = this.getHead();
      if (head != null) {
         BlockPos pos = head;
         if (Objects.equals(callback.invoke(pos), Blocks.LAPIS_BLOCK)) {
            this.headMissingSince = null;
         } else if (this.headMissingSince == null) {
            this.headMissingSince = System.INSTANCE.now();
         }

         if (this.state != LivingMetalSnake.State.SPAWNING) {
            this.state = this.hasBuriedSegment(callback)
               ? LivingMetalSnake.State.NOT_TOUCHING_AIR
               : (
                  KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), this.lastHeadAdvanceTime), DurationKt.toDuration(200, DurationUnit.MILLISECONDS))
                        > 0
                     ? LivingMetalSnake.State.CALM
                     : LivingMetalSnake.State.ACTIVE
               );
         }
      }
   }

   public final boolean isExpiredOrBroken() {
      if (this.blocks.isEmpty()) {
         boolean flag;
         if (this.emptiedAt != null) {
            Instant emptiedAt2 = this.emptiedAt;
            flag = KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), emptiedAt2), EMPTY_GRACE_DURATION) > 0;
         } else {
            flag = true;
         }

         return flag;
      } else {
         Iterable iterable = CollectionsKt.zipWithNext(this.blocks);
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            for (Object item : iterable) {
               Pair pair = (Pair)item;
               BlockPos pos = (BlockPos)pair.component1();
               BlockPos pos2 = (BlockPos)pair.component2();
               if (this.squaredBlockDistance(pos, pos2) > 9) {
                  return true;
               }
            }

            matched = false;
         }

         return matched;
      }
   }

   public final void removeSegment(BlockPos pos, BlockPos pos2) {
      BlockPos pos3 = pos.immutable();
      if (!Objects.equals(this.getHead(), pos3) || !Objects.equals(pos3, pos2) || this.blocks.size() <= 1) {
         if (this.blocks.remove(pos3)) {
            this.lastSegmentRemovedTime = System.INSTANCE.now();
            if (this.blocks.isEmpty()) {
               this.lastRemovedBlock = pos3;
               this.emptiedAt = this.lastSegmentRemovedTime;
            } else {
               if (this.state == LivingMetalSnake.State.SPAWNING) {
                  this.state = LivingMetalSnake.State.ACTIVE;
               }
            }
         }
      }
   }

   private boolean hasBuriedSegment(Function1 callback) {
      Iterable blocks2 = this.blocks;
      boolean flag;
      if (blocks2 instanceof Collection && ((Collection)blocks2).isEmpty()) {
         flag = false;
      } else {
         Iterator it = blocks2.iterator();

         while (true) {
            if (!it.hasNext()) {
               flag = false;
               break;
            }

            Object obj = it.next();
            BlockPos pos = (BlockPos)obj;
            Iterable ALL_DIRECTIONS = LivingMetalSnake.DirectionEntries.ALL_DIRECTIONS;
            if (ALL_DIRECTIONS instanceof Collection && ((Collection)ALL_DIRECTIONS).isEmpty()) {
               flag = true;
            } else {
               Iterator it2 = ALL_DIRECTIONS.iterator();

               flag = true;
               while (it2.hasNext()) {

                  Object item = it2.next();
                  Direction direction = (Direction)item;
                  if (Objects.equals(callback.invoke(pos.relative(direction)), Blocks.AIR)) {
                     flag = false;
                     break;
                  }
               }
            }

            if (flag) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public final List getBlocks() {
      return CollectionsKt.toList(this.blocks);
   }

   public final boolean isHeadStale() {
      boolean flag;
      if (this.headMissingSince != null) {
         Instant headMissingSince2 = this.headMissingSince;
         flag = KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), headMissingSince2), DurationKt.toDuration(1, DurationUnit.SECONDS))
            > 0;
      } else {
         flag = false;
      }

      return flag;
   }

   public final BlockPos getHead() {
      return (BlockPos)this.blocks.firstOrNull();
   }

   public final void trimSegment(BlockPos pos) {
      if (this.blocks.size() > 1) {
         this.blocks.remove(pos);
      }
   }

   public LivingMetalSnake(int snakeId2, BlockPos pos) {
      this.snakeId = snakeId2;
      ArrayDeque arrayDeque = new ArrayDeque();
      arrayDeque.add(pos.immutable());
      this.blocks = arrayDeque;
      this.state = LivingMetalSnake.State.SPAWNING;
      this.lastHeadAdvanceTime = System.INSTANCE.now();
      this.lastSegmentRemovedTime = Instant.Companion.getDISTANT_PAST();
      this.lastInteractionTime = Instant.Companion.getDISTANT_PAST();
      this.lastSecondaryTime = Instant.Companion.getDISTANT_PAST();
      this.stepIntervals = new ArrayDeque();
   }

   static {

      COMPOSE_STABILITY = 8;
      EMPTY_GRACE_DURATION = DurationKt.toDuration(150, DurationUnit.MILLISECONDS);
      MIN_STEP_INTERVAL = DurationKt.toDuration(20, DurationUnit.MILLISECONDS);
      MAX_STEP_INTERVAL = DurationKt.toDuration(3, DurationUnit.SECONDS);
   }


   public final BlockPos getTail() {
      return (BlockPos)this.blocks.lastOrNull();
   }

   public final BlockPos getLastRemovedBlock() {
      return this.lastRemovedBlock;
   }

   public final Duration getMedianStepInterval() {
      return (Duration)CollectionsKt.getOrNull(CollectionsKt.sorted(this.stepIntervals), this.stepIntervals.size() / 2);
   }

   public final void setLastInteractionTime(Instant lastInteractionTime2) {
      this.lastInteractionTime = lastInteractionTime2;
   }

   public final int getLength() {
      return this.blocks.size();
   }


   public final Instant getLastHeadAdvanceTime() {
      return this.lastHeadAdvanceTime;
   }

   public final void prependHeadBlock(BlockPos pos) {
      BlockPos pos2 = pos.immutable();
      if (!this.blocks.contains(pos2)) {
         this.blocks.addFirst(pos2);
         Instant instant = System.INSTANCE.now();
         long val = KotlinStdlib.instantMinus(instant, this.lastHeadAdvanceTime);
         long val2 = MIN_STEP_INTERVAL;
         if ((KotlinStdlib.durationCompare(val, MAX_STEP_INTERVAL) <= 0) && (0 <= KotlinStdlib.durationCompare(val, val2))) {
            this.stepIntervals.addLast(KotlinStdlib.durationBox(val));
            if (this.stepIntervals.size() > 9) {
               this.stepIntervals.removeFirst();
            }
         }

         this.lastHeadAdvanceTime = instant;
         this.headMissingSince = null;
         this.lastRemovedBlock = null;
         this.emptiedAt = null;
         if (this.state == LivingMetalSnake.State.SPAWNING && this.blocks.size() > 1) {
            this.state = LivingMetalSnake.State.ACTIVE;
         }
      }
   }

   public static enum State {
      SPAWNING,
      ACTIVE,
      NOT_TOUCHING_AIR,
      CALM;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


   public static final class DirectionEntries {
      public static final EnumEntries ALL_DIRECTIONS = EnumEntriesKt.enumEntries(Direction.values());
   }
}
