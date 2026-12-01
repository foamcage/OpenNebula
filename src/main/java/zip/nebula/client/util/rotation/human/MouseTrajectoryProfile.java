package zip.nebula.client.util.rotation.human;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.DoubleArraySerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntArraySerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.util.rotation.core.Angles;
import zip.nebula.client.util.rotation.core.FittsLawModel;
import zip.nebula.client.util.rotation.core.Movement;
import zip.nebula.client.util.rotation.core.StrokeTimeBin;
@Serializable
public final class MouseTrajectoryProfile {
   public static final MouseTrajectoryProfile.Companion COMPANION = new MouseTrajectoryProfile.Companion(null);
   public int movements;
   public int single;
   public int overshoots;
   public double overshot;
   public int corrected;
   public int count;
   public double bow;
   public double detour;
   public double detourSquares;
   public int sided;
   public double side;
   public double sideSquares;
   public int[] durations;
   public double[] difficulty;
   public List turns;
   public int offered;
   public double frameTimes;
   public int frames;
   public double countSize;
   @JvmField
   public static final Lazy[] childSerializers;
   public static final double amount = Math.log(1.12);
   public static final ClosedFloatingPointRange closedFloatingPoint = RangesKt.rangeTo(0.7, 1.25);

   public MouseTrajectoryProfile(
      int movements2,
      int single2,
      int overshoots2,
      double overshot2,
      int corrected2,
      int count2,
      double bow2,
      double detour2,
      double detourSquares2,
      int sided2,
      double side2,
      double sideSquares2,
      int[] durations2,
      double[] difficulty2,
      List turns2,
      int offered2,
      double frameTimes2,
      int frames2,
      double countSize2
   ) {
      this.movements = movements2;
      this.single = single2;
      this.overshoots = overshoots2;
      this.overshot = overshot2;
      this.corrected = corrected2;
      this.count = count2;
      this.bow = bow2;
      this.detour = detour2;
      this.detourSquares = detourSquares2;
      this.sided = sided2;
      this.side = side2;
      this.sideSquares = sideSquares2;
      this.durations = durations2;
      this.difficulty = difficulty2;
      this.turns = turns2;
      this.offered = offered2;
      this.frameTimes = frameTimes2;
      this.frames = frames2;
      this.countSize = countSize2;
   }

   public MouseTrajectoryProfile(
      int idx,
      int index,
      int offset,
      double doubleVal,
      int step,
      int cursor,
      double doubleVal2,
      double doubleVal3,
      double doubleVal4,
      int limit,
      double doubleVal5,
      double doubleVal6,
      int[] idxs,
      double[] doubleVals,
      List list,
      int bound,
      double doubleVal7,
      int slot,
      double doubleVal8,
      int pos,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((pos & 1) != 0) {
         idx = 0;
      }

      if ((pos & 2) != 0) {
         index = 0;
      }

      if ((pos & 4) != 0) {
         offset = 0;
      }

      if ((pos & 8) != 0) {
         doubleVal = 0.0;
      }

      if ((pos & 16) != 0) {
         step = 0;
      }

      if ((pos & 32) != 0) {
         cursor = 0;
      }

      if ((pos & 64) != 0) {
         doubleVal2 = 0.0;
      }

      if ((pos & 128) != 0) {
         doubleVal3 = 0.0;
      }

      if ((pos & 256) != 0) {
         doubleVal4 = 0.0;
      }

      if ((pos & 512) != 0) {
         limit = 0;
      }

      if ((pos & 1024) != 0) {
         doubleVal5 = 0.0;
      }

      if ((pos & 2048) != 0) {
         doubleVal6 = 0.0;
      }

      if ((pos & 4096) != 0) {
         idxs = new int[240];
      }

      if ((pos & 8192) != 0) {
         doubleVals = new double[6];
      }

      if ((pos & 16384) != 0) {
         list = new ArrayList();
      }

      if ((pos & 32768) != 0) {
         bound = 0;
      }

      if ((pos & 65536) != 0) {
         doubleVal7 = 0.0;
      }

      if ((pos & 131072) != 0) {
         slot = 0;
      }

      if ((pos & 262144) != 0) {
         doubleVal8 = 0.15;
      }

      this(idx, index, offset, doubleVal, step, cursor, doubleVal2, doubleVal3, doubleVal4, limit, doubleVal5, doubleVal6, idxs, doubleVals, list, bound, doubleVal7, slot, doubleVal8);
   }

   public final int getMovements() {
      return this.movements;
   }

   public final List getTurns() {
      return this.turns;
   }

   public final double getCountSize() {
      return this.countSize;
   }

   public final double getAmount() {
      return this.frames == 0 ? 0.016666666666666666 : this.frameTimes / (double)this.frames;
   }

   public final void setAmount(double doubleVal) {
      if (!(doubleVal <= 0.0) && !(doubleVal > 0.25)) {
         this.frameTimes += doubleVal;
         int idx = this.frames++;
      }
   }

   public final boolean canHandleEntry(Movement movement, Random random) {
      if (!COMPANION.canHandleEntry(movement)) {
         return false;
      } else {
         int idx = this.movements++;
         boolean flag = movement.getOvershoot() > 0.25;
         if (flag) {
            int index = this.overshoots++;
            this.overshot = this.overshot + RangesKt.coerceAtMost(movement.getOvershoot(), 10.0);
         }

         if (movement.getSubmovements() == 1) {
            int index2 = this.single++;
            double value = COMPANION.resolveAmount(movement.getAmplitude());
            int index3 = MouseTrajectoryProfile.Companion.resolveCount(COMPANION, value);
            double[] difficulty2 = this.difficulty;
            difficulty2[index3] += value;
            int[] durations2 = this.durations;
            int index4 = index3 * 40 + MouseTrajectoryProfile.Companion.resolveCountSecondary(COMPANION, movement.getDuration());
            int index5 = durations2[index4]++;
            if (movement.getAmplitude() >= 10.0) {
               double value2 = RangesKt.coerceIn(movement.getBow() / movement.getAmplitude(), -0.3, 0.3);
               int index6 = this.count++;
               this.bow = this.bow + Math.abs(value2);
               double value3 = RangesKt.coerceAtMost(1.0 / movement.getEfficiency() - 1.0, 0.5);
               this.detour += value3;
               this.detourSquares += value3 * value3;
               if (Math.abs(movement.getTurn().getYaw()) > 2.0 * Math.abs(movement.getTurn().getPitch())) {
                  double value4 = COMPANION.resolveAmount(movement.getTurn(), value2);
                  int index7 = this.sided++;
                  this.side += value4;
                  this.sideSquares += value4 * value4;
               }
            }
         } else if (!flag) {
            int index8 = this.corrected++;
         }

         int index9 = this.offered++;
         RecordedTurn recordedTurn = new RecordedTurn(
            (float)movement.getTurn().getYaw(), (float)movement.getTurn().getPitch(), (float)movement.getStartPitch()
         );
         if (this.turns.size() < 300) {
            this.turns.add(recordedTurn);
         } else {
            int index10 = random.nextInt(this.offered);
            if (index10 < 300) {
               this.turns.set(index10, recordedTurn);
            }
         }

         return true;
      }
   }

   public static boolean invokeWithDefaults(MouseTrajectoryProfile mouseTrajectoryProfile, Movement movement, Random random, int idx, Object obj) {
      if ((idx & 2) != 0) {
         random = Random.Default;
      }

      return mouseTrajectoryProfile.canHandleEntry(movement, random);
   }

   public final MouseTrajectoryProfile resolveMouseTrajectory(MouseTrajectoryProfile mouseTrajectoryProfile) {
      double[] doubleVals = null;
      int idx = RangesKt.coerceAtLeast(this.offered + mouseTrajectoryProfile.offered, 1);
      int index = RangesKt.coerceAtMost(MathKt.roundToInt((double)300 * (double)this.offered / (double)idx), this.turns.size());
      int index2 = RangesKt.coerceAtMost(300 - index, mouseTrajectoryProfile.turns.size());
      int index3 = this.movements + mouseTrajectoryProfile.movements;
      int index4 = this.single + mouseTrajectoryProfile.single;
      int index5 = this.overshoots + mouseTrajectoryProfile.overshoots;
      double value = this.overshot + mouseTrajectoryProfile.overshot;
      int index6 = this.corrected + mouseTrajectoryProfile.corrected;
      int index7 = this.count + mouseTrajectoryProfile.count;
      double value2 = this.bow + mouseTrajectoryProfile.bow;
      double value3 = this.detour + mouseTrajectoryProfile.detour;
      double value4 = this.detourSquares + mouseTrajectoryProfile.detourSquares;
      int index8 = this.sided + mouseTrajectoryProfile.sided;
      double value5 = this.side + mouseTrajectoryProfile.side;
      double value6 = this.sideSquares + mouseTrajectoryProfile.sideSquares;
      int index9 = 0;
      int length = this.durations.length;
      int[] idxs = new int[length];
      double value7 = value6;
      double value8 = value5;
      int index10 = index8;
      double value9 = value4;
      double value10 = value3;
      double value11 = value2;
      int index11 = index7;
      int index12 = index6;
      double value12 = value;
      int index13 = index5;
      int index14 = index4;

      int index15;
      for (index15 = index3; index9 < length; index9++) {
         idxs[index9] = this.durations[index9] + mouseTrajectoryProfile.durations[index9];
      }

      index9 = 0;
      length = this.difficulty.length;

      for (doubleVals = new double[length]; index9 < length; index9++) {
         doubleVals[index9] = this.difficulty[index9] + mouseTrajectoryProfile.difficulty[index9];
      }

      List list = CollectionsKt.toMutableList(
         CollectionsKt.plus(CollectionsKt.take(CollectionsKt.shuffled(this.turns), index), CollectionsKt.take(CollectionsKt.shuffled(mouseTrajectoryProfile.turns), index2))
      );
      int index16 = this.offered + mouseTrajectoryProfile.offered;
      double value13 = this.frameTimes + mouseTrajectoryProfile.frameTimes;
      int index17 = this.frames + mouseTrajectoryProfile.frames;
      double countSize2 = mouseTrajectoryProfile.countSize;
      int index18 = index17;
      double value14 = value13;
      int index19 = index16;
      List list2 = list;
      return new MouseTrajectoryProfile(
         index15, index14, index13, value12, index12, index11, value11, value10, value9, index10, value8, value7, idxs, doubleVals, list2, index19, value14, index18, countSize2
      );
   }

   public final HandMetrics getEntry() {
      List list = this.resolveItems();
      return new HandMetrics(
         this.movements,
         this.resolveEntry(list),
         list,
         resolveAmount(this.single, this.movements),
         resolveAmount(this.overshoots, this.movements),
         resolveAmountAlt(this.overshot, this.overshoots),
         resolveAmount(this.corrected, this.movements),
         this.count,
         resolveAmountAlt(this.bow, this.count),
         resolveAmountAlt(this.detour, this.count),
         resolveAmount(this.detour, this.detourSquares, this.count),
         resolveAmountAlt(this.side, this.sided),
         resolveAmount(this.side, this.sideSquares, this.sided),
         this.sided
      );
   }

   private List resolveItems() {
      Iterable iterable = RangesKt.until(0, 6);
      Collection list = new ArrayList();
      Iterator it = iterable.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         int[] idxs = ArraysKt.copyOfRange(this.durations, idx * 40, (idx + 1) * 40);
         int index = ArraysKt.sum(idxs);
         StrokeTimeBin strokeTimeBin = index < 5
            ? null
            : new StrokeTimeBin(idx, index, this.difficulty[idx] / (double)index, this.findAmount(idxs, index));
         if (strokeTimeBin != null) {
            StrokeTimeBin strokeTimeBin2 = strokeTimeBin;
            list.add(strokeTimeBin2);
         }
      }

      return (List)list;
   }

   private FittsLawModel resolveEntry(List list) {
      double value = 0.0;
      double value2 = 0.0;
      double value3 = 0.0;
      double value4 = 0.0;
      double value5 = 0.0;
      double MAX_VALUE = Double.MAX_VALUE;
      double value6 = -Double.MAX_VALUE;

      for (StrokeTimeBin strokeTimeBin : ((Iterable<StrokeTimeBin>)(list))) {
         int countComponent = strokeTimeBin.getCountComponent();
         double difficultyComponent = strokeTimeBin.getDifficultyComponent();
         double medianComponent = strokeTimeBin.getMedianComponent();
         value += (double)countComponent;
         value2 += (double)countComponent * difficultyComponent;
         value3 += (double)countComponent * medianComponent;
         value4 += (double)countComponent * difficultyComponent * difficultyComponent;
         value5 += (double)countComponent * difficultyComponent * medianComponent;
         MAX_VALUE = Math.min(MAX_VALUE, difficultyComponent);
         value6 = Math.max(value6, difficultyComponent);
      }

      if (value6 - MAX_VALUE < 0.8) {
         return null;
      } else {
         double value7 = (value * value5 - value2 * value3) / (value * value4 - value2 * value2);
         return new FittsLawModel((value3 - value7 * value2) / value, value7);
      }
   }

   private double findAmount(int[] idxs, int idx) {
      double value = (double)idx / 2.0;
      int index = 0;
      int index2 = 0;

      for (int i = idxs.length; index2 < i; index2++) {
         int index3 = index + idxs[index2];
         if ((double)index3 >= value) {
            double value2 = (value - (double)index) / (double)idxs[index2];
            return 0.03 * Math.exp(((double)index2 + value2) * amount);
         }

         index = index3;
      }

      return 0.03 * Math.exp((double)40 * amount);
   }

   @JvmStatic
   public static final void writeSelf(MouseTrajectoryProfile mouseTrajectoryProfile, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (mouseTrajectoryProfile.movements != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 0, mouseTrajectoryProfile.movements);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (mouseTrajectoryProfile.single != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 1, mouseTrajectoryProfile.single);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (mouseTrajectoryProfile.overshoots != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 2, mouseTrajectoryProfile.overshoots);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (Double.compare(mouseTrajectoryProfile.overshot, 0.0) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 3, mouseTrajectoryProfile.overshot);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (mouseTrajectoryProfile.corrected != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 4, mouseTrajectoryProfile.corrected);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (mouseTrajectoryProfile.count != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 5, mouseTrajectoryProfile.count);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (Double.compare(mouseTrajectoryProfile.bow, 0.0) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 6, mouseTrajectoryProfile.bow);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (Double.compare(mouseTrajectoryProfile.detour, 0.0) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 7, mouseTrajectoryProfile.detour);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (Double.compare(mouseTrajectoryProfile.detourSquares, 0.0) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 8, mouseTrajectoryProfile.detourSquares);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (mouseTrajectoryProfile.sided != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 9, mouseTrajectoryProfile.sided);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 10)) || (Double.compare(mouseTrajectoryProfile.side, 0.0) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 10, mouseTrajectoryProfile.side);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 11)) || (Double.compare(mouseTrajectoryProfile.sideSquares, 0.0) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 11, mouseTrajectoryProfile.sideSquares);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 12)) || (!Objects.equals(mouseTrajectoryProfile.durations, new int[240]))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 12, IntArraySerializer.INSTANCE, mouseTrajectoryProfile.durations);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 13)) || (!Objects.equals(mouseTrajectoryProfile.difficulty, new double[6]))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 13, DoubleArraySerializer.INSTANCE, mouseTrajectoryProfile.difficulty);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 14)) || (!Objects.equals(mouseTrajectoryProfile.turns, new ArrayList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 14, (SerializationStrategy)lazys[14].getValue(), mouseTrajectoryProfile.turns);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 15)) || (mouseTrajectoryProfile.offered != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 15, mouseTrajectoryProfile.offered);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 16)) || (Double.compare(mouseTrajectoryProfile.frameTimes, 0.0) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 16, mouseTrajectoryProfile.frameTimes);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 17)) || (mouseTrajectoryProfile.frames != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 17, mouseTrajectoryProfile.frames);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 18)) || (Double.compare(mouseTrajectoryProfile.countSize, 0.15) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 18, mouseTrajectoryProfile.countSize);
      }
   }

   public MouseTrajectoryProfile(
      int idx,
      int index,
      int offset,
      int step,
      double doubleVal,
      int cursor,
      int limit,
      double doubleVal2,
      double doubleVal3,
      double doubleVal4,
      int bound,
      double doubleVal5,
      double doubleVal6,
      int[] idxs,
      double[] doubleVals,
      List list,
      int slot,
      double doubleVal7,
      int pos,
      double doubleVal8,
      SerializationConstructorMarker serializationMarker
   ) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, MouseTrajectoryProfile.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.movements = 0;
      } else {
         this.movements = index;
      }

      if ((idx & 2) == 0) {
         this.single = 0;
      } else {
         this.single = offset;
      }

      if ((idx & 4) == 0) {
         this.overshoots = 0;
      } else {
         this.overshoots = step;
      }

      if ((idx & 8) == 0) {
         this.overshot = 0.0;
      } else {
         this.overshot = doubleVal;
      }

      if ((idx & 16) == 0) {
         this.corrected = 0;
      } else {
         this.corrected = cursor;
      }

      if ((idx & 32) == 0) {
         this.count = 0;
      } else {
         this.count = limit;
      }

      if ((idx & 64) == 0) {
         this.bow = 0.0;
      } else {
         this.bow = doubleVal2;
      }

      if ((idx & 128) == 0) {
         this.detour = 0.0;
      } else {
         this.detour = doubleVal3;
      }

      if ((idx & 256) == 0) {
         this.detourSquares = 0.0;
      } else {
         this.detourSquares = doubleVal4;
      }

      if ((idx & 512) == 0) {
         this.sided = 0;
      } else {
         this.sided = bound;
      }

      if ((idx & 1024) == 0) {
         this.side = 0.0;
      } else {
         this.side = doubleVal5;
      }

      if ((idx & 2048) == 0) {
         this.sideSquares = 0.0;
      } else {
         this.sideSquares = doubleVal6;
      }

      if ((idx & 4096) == 0) {
         this.durations = new int[240];
      } else {
         this.durations = idxs;
      }

      if ((idx & 8192) == 0) {
         this.difficulty = new double[6];
      } else {
         this.difficulty = doubleVals;
      }

      if ((idx & 16384) == 0) {
         this.turns = new ArrayList();
      } else {
         this.turns = list;
      }

      if ((idx & 32768) == 0) {
         this.offered = 0;
      } else {
         this.offered = slot;
      }

      if ((idx & 65536) == 0) {
         this.frameTimes = 0.0;
      } else {
         this.frameTimes = doubleVal7;
      }

      if ((idx & 131072) == 0) {
         this.frames = 0;
      } else {
         this.frames = pos;
      }

      if ((idx & 262144) == 0) {
         this.countSize = 0.15;
      } else {
         this.countSize = doubleVal8;
      }
   }

   private static final double resolveAmount(int idx, int index) {
      return index == 0 ? 0.0 : (double)idx / (double)index;
   }

   private static final double resolveAmountAlt(double doubleVal, int idx) {
      return idx == 0 ? 0.0 : doubleVal / (double)idx;
   }

   private static final double resolveAmount(double doubleVal, double doubleVal2, int idx) {
      if (idx < 2) {
         return Double.POSITIVE_INFINITY;
      } else {
         double value = doubleVal / (double)idx;
         return Math.sqrt(Math.max(0.0, doubleVal2 / (double)idx - value * value) / (double)(idx - 1));
      }
   }

   public MouseTrajectoryProfile() {
      this(0, 0, 0, 0.0, 0, 0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, null, null, null, 0, 0.0, 0, 0.0, 524287, null);
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(RecordedTurn.Serializer.INSTANCE);
   }

   public static final ClosedFloatingPointRange getClosedFloatingPoint() {
      return closedFloatingPoint;
   }

   public static final double getAmountAlt() {
      return amount;
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) MouseTrajectoryProfile::createSerializer)),
         null,
         null,
         null,
         null
      };
      childSerializers = lazys;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final MouseTrajectoryProfile.Serializer INSTANCE = new MouseTrajectoryProfile.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, MouseTrajectoryProfile mouseTrajectoryProfile) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         MouseTrajectoryProfile.writeSelf(mouseTrajectoryProfile, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final MouseTrajectoryProfile deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         int index2 = 0;
         int index3 = 0;
         double value = 0.0;
         int index4 = 0;
         int index5 = 0;
         double value2 = 0.0;
         double value3 = 0.0;
         double value4 = 0.0;
         int index6 = 0;
         double value5 = 0.0;
         double value6 = 0.0;
         int[] idxs = null;
         double[] doubleVals = null;
         List list = null;
         int index7 = 0;
         double value7 = 0.0;
         int index8 = 0;
         double value8 = 0.0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = MouseTrajectoryProfile.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 1);
            idx |= 2;
            index3 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
            idx |= 8;
            index4 = compositeDecoder.decodeIntElement(serialDescriptor, 4);
            idx |= 16;
            index5 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
            idx |= 32;
            value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 6);
            idx |= 64;
            value3 = compositeDecoder.decodeDoubleElement(serialDescriptor, 7);
            idx |= 128;
            value4 = compositeDecoder.decodeDoubleElement(serialDescriptor, 8);
            idx |= 256;
            index6 = compositeDecoder.decodeIntElement(serialDescriptor, 9);
            idx |= 512;
            value5 = compositeDecoder.decodeDoubleElement(serialDescriptor, 10);
            idx |= 1024;
            value6 = compositeDecoder.decodeDoubleElement(serialDescriptor, 11);
            idx |= 2048;
            idxs = (int[])compositeDecoder.decodeSerializableElement(serialDescriptor, 12, IntArraySerializer.INSTANCE, idxs);
            idx |= 4096;
            doubleVals = (double[])compositeDecoder.decodeSerializableElement(serialDescriptor, 13, DoubleArraySerializer.INSTANCE, doubleVals);
            idx |= 8192;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 14, (DeserializationStrategy)childSerializers2[14].getValue(), list);
            idx |= 16384;
            index7 = compositeDecoder.decodeIntElement(serialDescriptor, 15);
            idx |= 32768;
            value7 = compositeDecoder.decodeDoubleElement(serialDescriptor, 16);
            idx |= 65536;
            index8 = compositeDecoder.decodeIntElement(serialDescriptor, 17);
            idx |= 131072;
            value8 = compositeDecoder.decodeDoubleElement(serialDescriptor, 18);
            idx |= 262144;
         } else {
            while (flag) {
               int index9 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index9) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     index3 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     index4 = compositeDecoder.decodeIntElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     index5 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  case 7:
                     value3 = compositeDecoder.decodeDoubleElement(serialDescriptor, 7);
                     idx |= 128;
                     break;
                  case 8:
                     value4 = compositeDecoder.decodeDoubleElement(serialDescriptor, 8);
                     idx |= 256;
                     break;
                  case 9:
                     index6 = compositeDecoder.decodeIntElement(serialDescriptor, 9);
                     idx |= 512;
                     break;
                  case 10:
                     value5 = compositeDecoder.decodeDoubleElement(serialDescriptor, 10);
                     idx |= 1024;
                     break;
                  case 11:
                     value6 = compositeDecoder.decodeDoubleElement(serialDescriptor, 11);
                     idx |= 2048;
                     break;
                  case 12:
                     idxs = (int[])compositeDecoder.decodeSerializableElement(serialDescriptor, 12, IntArraySerializer.INSTANCE, idxs);
                     idx |= 4096;
                     break;
                  case 13:
                     doubleVals = (double[])compositeDecoder.decodeSerializableElement(serialDescriptor, 13, DoubleArraySerializer.INSTANCE, doubleVals);
                     idx |= 8192;
                     break;
                  case 14:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 14, (DeserializationStrategy)childSerializers2[14].getValue(), list);
                     idx |= 16384;
                     break;
                  case 15:
                     index7 = compositeDecoder.decodeIntElement(serialDescriptor, 15);
                     idx |= 32768;
                     break;
                  case 16:
                     value7 = compositeDecoder.decodeDoubleElement(serialDescriptor, 16);
                     idx |= 65536;
                     break;
                  case 17:
                     index8 = compositeDecoder.decodeIntElement(serialDescriptor, 17);
                     idx |= 131072;
                     break;
                  case 18:
                     value8 = compositeDecoder.decodeDoubleElement(serialDescriptor, 18);
                     idx |= 262144;
                     break;
                  default:
                     throw new UnknownFieldException(index9);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new MouseTrajectoryProfile(
            idx, index, index2, index3, value, index4, index5, value2, value3, value4, index6, value5, value6, idxs, doubleVals, list, index7, value7, index8, value8, null
         );
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = MouseTrajectoryProfile.getChildSerializers();
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntArraySerializer.INSTANCE,
            DoubleArraySerializer.INSTANCE,
            (KSerializer)childSerializers2[14].getValue(),
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (MouseTrajectoryProfile)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.util.rotation.MouseTrajectoryProfile", INSTANCE, 19
         );
         pluginGeneratedSerialDescriptor.addElement("movements", true);
         pluginGeneratedSerialDescriptor.addElement("single", true);
         pluginGeneratedSerialDescriptor.addElement("overshoots", true);
         pluginGeneratedSerialDescriptor.addElement("overshot", true);
         pluginGeneratedSerialDescriptor.addElement("corrected", true);
         pluginGeneratedSerialDescriptor.addElement("long", true);
         pluginGeneratedSerialDescriptor.addElement("bow", true);
         pluginGeneratedSerialDescriptor.addElement("detour", true);
         pluginGeneratedSerialDescriptor.addElement("detourSquares", true);
         pluginGeneratedSerialDescriptor.addElement("sided", true);
         pluginGeneratedSerialDescriptor.addElement("side", true);
         pluginGeneratedSerialDescriptor.addElement("sideSquares", true);
         pluginGeneratedSerialDescriptor.addElement("durations", true);
         pluginGeneratedSerialDescriptor.addElement("difficulty", true);
         pluginGeneratedSerialDescriptor.addElement("turns", true);
         pluginGeneratedSerialDescriptor.addElement("offered", true);
         pluginGeneratedSerialDescriptor.addElement("frameTimes", true);
         pluginGeneratedSerialDescriptor.addElement("frames", true);
         pluginGeneratedSerialDescriptor.addElement("countSize", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final boolean canHandleEntry(Movement movement) {
         if (!movement.isDriven()) {
            double amplitude = movement.getAmplitude();
            if (((2.0 <= amplitude) && (amplitude <= 200.0))
               && movement.getDuration() <= 1.5
               && movement.getEfficiency() >= 0.6
               && movement.getPeakSpeed() <= 3000.0
               && this.canHandleEntrySecondary(movement)) {
               return true;
            }
         }

         return false;
      }

      public final boolean canHandleEntrySecondary(Movement movement) {
         Angles turn = movement.getTurn();
         double amplitude = movement.getAmplitude();
         if (movement.getStrokes().size() <= 1) {
            return Math.abs(movement.getBow()) <= 0.12 * amplitude;
         } else {
            Iterable strokes = movement.getStrokes();
            Iterator it = strokes.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            } else {
               Object obj = it.next();
               Object item2;
               if (!it.hasNext()) {
                  item2 = obj;
               } else {
                  Angles angles = (Angles)obj;
                  double magnitude = angles.getMagnitude();

                  do {
                     Object item3 = it.next();
                     Angles angles2 = (Angles)item3;
                     double magnitude2 = angles2.getMagnitude();
                     if (Double.compare(magnitude, magnitude2) < 0) {
                        obj = item3;
                        magnitude = magnitude2;
                     }
                  } while (it.hasNext());

                  item2 = obj;
               }

               Angles angles3 = (Angles)item2;
               double value = (angles3.getYaw() * turn.getYaw() + angles3.getPitch() * turn.getPitch()) / amplitude;
               double value2 = Math.abs(angles3.getPitch() * turn.getYaw() - angles3.getYaw() * turn.getPitch()) / amplitude;
               Iterable strokes2 = movement.getStrokes();
               double value3 = 0.0;

               for (Object item : strokes2) {
                  Angles angles4 = (Angles)item;
                  double magnitude3 = angles4.getMagnitude();
                  value3 += magnitude3;
               }

               double value4 = value3 - angles3.getMagnitude();
               return MouseTrajectoryProfile.getClosedFloatingPoint().contains(value / amplitude) && Math.toDegrees(Math.atan2(value2, value)) <= 8.0 && value4 <= 0.4 * amplitude;
            }
         }
      }

      public final double resolveAmount(double doubleVal) {
         return MathKt.log2(doubleVal / 4.0 + 1.0);
      }

      private int resolveCount(double doubleVal) {
         return RangesKt.coerceIn((int)((doubleVal - 0.5) / 0.875), 0, 5);
      }

      private int resolveCountSecondary(double doubleVal) {
         return RangesKt.coerceIn((int)(Math.log(doubleVal / 0.03) / MouseTrajectoryProfile.getAmountAlt()), 0, 39);
      }

      public final double resolveAmount(Angles angles, double doubleVal) {
         return angles.getYaw() >= 0.0 ? doubleVal : -doubleVal;
      }

      public static final int resolveCount(MouseTrajectoryProfile.Companion companion, double doubleVal) {
         return companion.resolveCount(doubleVal);
      }

      public static final int resolveCountSecondary(MouseTrajectoryProfile.Companion companion, double doubleVal) {
         return companion.resolveCountSecondary(doubleVal);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public MouseTrajectoryProfile(double doubleVal) {
      this(0, 0, 0, 0.0, 0, 0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, (int[]) null, (double[]) null, (java.util.List) null, 0, 0.0, 0, doubleVal, 262143, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
