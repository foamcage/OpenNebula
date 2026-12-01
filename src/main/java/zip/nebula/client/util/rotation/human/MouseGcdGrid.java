package zip.nebula.client.util.rotation.human;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.internal.ProgressionUtilKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.util.rotation.core.Rotation;
public final class MouseGcdGrid {
   public static final MouseGcdGrid.Companion COMPANION = new MouseGcdGrid.Companion(null);
   public final Rotation originRotation;
   public final double sensitivityFactor;
   public final double degreesPerStep;
   @JvmField
   public static final int STABILITY = Rotation.COMPOSE_STABILITY;

   public MouseGcdGrid(Rotation originRotation2, double sensitivityFactor2) {
      this.originRotation = originRotation2;
      this.sensitivityFactor = sensitivityFactor2;
      this.degreesPerStep = this.sensitivityFactor * 0.15;
   }

   public final Rotation getOriginRotation() {
      return this.originRotation;
   }

   public final double getSensitivityFactor() {
      return this.sensitivityFactor;
   }

   public final double getDegreesPerStep() {
      return this.degreesPerStep;
   }

   public final double yawToStep(float floatVal) {
      return (double)Rotation.COMPANION.resolveFactorAlt(floatVal - this.originRotation.getYaw()) / this.degreesPerStep;
   }

   public final double pitchToStep(float floatVal) {
      return (double)(floatVal - this.originRotation.getPitch()) / this.degreesPerStep;
   }

   public final IntRange getPitchStepRange() {
      return new IntRange(
         (int)Math.ceil((-90.0 - (double)this.originRotation.getPitch()) / this.degreesPerStep),
         (int)Math.floor((90.0 - (double)this.originRotation.getPitch()) / this.degreesPerStep)
      );
   }

   public final Rotation rotationAtStep(int idx, int index) {
      return new Rotation(
         this.originRotation.getYaw() + COMPANION.stepToDegrees(idx, this.sensitivityFactor),
         RangesKt.coerceIn(this.originRotation.getPitch() + COMPANION.stepToDegrees(index, this.sensitivityFactor), -90.0F, 90.0F)
      );
   }

   public final Rotation snapRotation(Rotation rotation) {
      return this.rotationAtStep(MathKt.roundToInt(this.yawToStep(rotation.getYaw())), MathKt.roundToInt(this.pitchToStep(rotation.getPitch())));
   }

   public final Rotation findNearestValidStep(Rotation rotation, int idx, Function1 callback) {
      double value = this.yawToStep(rotation.getYaw());
      double value2 = this.pitchToStep(rotation.getPitch());
      int index = MathKt.roundToInt(value);
      int index2 = MathKt.roundToInt(value2);
      ArrayList list = new ArrayList((2 * idx + 1) * (2 * idx + 1));
      int index3 = index - idx;
      int index4 = index + idx;
      for (; index3 <= index4; index3++) {
            int index5 = index2 - idx;
            int index6 = index2 + idx;
            for (; index5 <= index6; index5++) {
                  IntRange pitchStepRange = this.getPitchStepRange();
                  int first = pitchStepRange.getFirst();
                  if ((index5 <= pitchStepRange.getLast()) && (first <= index5)) {
                     list.add(COMPANION.packStep(index3, index5));
                  }

            }

      }

      List list2 = list;
      if (list2.size() > 1) {
         CollectionsKt.sortWith(list2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         long cmpLongVal = ((Number)_cmpA1).longValue();
         Comparable cmpComparable = Math.pow((double)MouseGcdGrid.COMPANION.unpackYawStep(cmpLongVal) - (value), (double)2)
            + Math.pow((double)MouseGcdGrid.COMPANION.unpackPitchStep(cmpLongVal) - (value2), (double)2);
         cmpLongVal = ((Number)_cmpB1).longValue();
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(
            cmpComparable2,
            Math.pow((double)MouseGcdGrid.COMPANION.unpackYawStep(cmpLongVal) - (value), (double)2)
               + Math.pow((double)MouseGcdGrid.COMPANION.unpackPitchStep(cmpLongVal) - (value2), (double)2)
         );
      }));
      }

      Iterator it = list.iterator();

      while (it.hasNext()) {
         long val = ((Number)it.next()).longValue();
         Rotation rotation2 = this.rotationAtStep(COMPANION.unpackYawStep(val), COMPANION.unpackPitchStep(val));
         if ((Boolean)callback.invoke(rotation2)) {
            return rotation2;
         }
      }

      return null;
   }

   public static Rotation findNearestValidStepDefault(MouseGcdGrid mouseGcdGrid, Rotation rotation, int idx, Function1 callback, int index, Object obj) {
      if ((index & 2) != 0) {
         idx = 2;
      }

      return mouseGcdGrid.findNearestValidStep(rotation, idx, callback);
   }

   public final Rotation searchBoxGrid(AABB bounds, Vec3 vec, Rotation rotation, Set set, int idx, Function1 callback) {
      MouseGcdGrid.StepBounds stepBounds = this.computeBoxStepBounds(bounds, vec);
      if (stepBounds == null) {
         return null;
      } else {
         MouseGcdGrid.StepBounds stepBounds2 = stepBounds;
         Rotation rotation2 = rotation;
         if (rotation == null) {
            rotation2 = Rotation.COMPANION.resolveRotationSecondary(bounds.getCenter(), vec);
         }

         Rotation rotation3 = rotation2;
         int index = RangesKt.coerceIn(MathKt.roundToInt(this.yawToStep(rotation3.getYaw())), stepBounds2.getYawSteps());
         int index2 = RangesKt.coerceIn(MathKt.roundToInt(this.pitchToStep(rotation3.getPitch())), stepBounds2.getPitchSteps());
         int index3 = stepBounds2.getYawSteps().getLast() - stepBounds2.getYawSteps().getFirst();
         int index4 = stepBounds2.getPitchSteps().getLast() - stepBounds2.getPitchSteps().getFirst();
         int index5 = 1;

         while ((long)(index3 / index5 + 1) * (long)(index4 / index5 + 1) > 16L) {
            index5 *= 2;
         }

         for (int i = idx; index5 >= 1 && i > 0; index5 /= 2) {
            int index6 = index - Math.floorDiv(index - stepBounds2.getYawSteps().getFirst(), index5) * index5;
            int index7 = index2 - Math.floorDiv(index2 - stepBounds2.getPitchSteps().getFirst(), index5) * index5;
            ArrayList list = new ArrayList();
            int last = stepBounds2.getYawSteps().getLast();
            if (index5 <= 0) {
               throw new IllegalArgumentException("Step must be positive, was: " + index5 + ".");
            }

            int index8 = index6;
            int progressionLastElement = ProgressionUtilKt.getProgressionLastElement(index6, last, index5);
            int index9 = index5;
            if (index6 <= progressionLastElement) {
               while (true) {
                  int last2 = stepBounds2.getPitchSteps().getLast();
                  if (index5 <= 0) {
                     throw new IllegalArgumentException("Step must be positive, was: " + index5 + ".");
                  }

                  int index10 = index7;
                  int progressionLastElement2 = ProgressionUtilKt.getProgressionLastElement(index7, last2, index5);
                  int index11 = index5;
                  if (index7 <= progressionLastElement2) {
                     while (true) {
                        long val = COMPANION.packStep(index8, index10);
                        if (!set.contains(val)) {
                           list.add(val);
                        }

                        if (index10 == progressionLastElement2) {
                           break;
                        }

                        index10 += index11;
                     }
                  }

                  if (index8 == progressionLastElement) {
                     break;
                  }

                  index8 += index9;
               }
            }

            List list2 = list;
            if (list2.size() > 1) {
               CollectionsKt.sortWith(list2, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         long cmpLongVal = ((Number)_cmpA2).longValue();
         long cmpLongVal2 = (long)(MouseGcdGrid.COMPANION.unpackYawStep(cmpLongVal) - (index));
         long cmpLongVal3 = (long)(MouseGcdGrid.COMPANION.unpackPitchStep(cmpLongVal) - (index2));
         Comparable cmpComparable = cmpLongVal2 * cmpLongVal2 + cmpLongVal3 * cmpLongVal3;
         cmpLongVal = ((Number)_cmpB2).longValue();
         Comparable cmpComparable2 = cmpComparable;
         cmpLongVal2 = (long)(MouseGcdGrid.COMPANION.unpackYawStep(cmpLongVal) - (index));
         cmpLongVal3 = (long)(MouseGcdGrid.COMPANION.unpackPitchStep(cmpLongVal) - (index2));
         return ComparisonsKt.compareValues(cmpComparable2, cmpLongVal2 * cmpLongVal2 + cmpLongVal3 * cmpLongVal3);
      }));
            }

            Iterator it = list.iterator();

            while (it.hasNext()) {
               long val2 = ((Number)it.next()).longValue();
               if (i-- <= 0) {
                  return null;
               }

               set.add(val2);
               Rotation rotation4 = this.rotationAtStep(COMPANION.unpackYawStep(val2), COMPANION.unpackPitchStep(val2));
               if ((Boolean)callback.invoke(rotation4)) {
                  return rotation4;
               }
            }
         }

         return null;
      }
   }

   public static Rotation searchBoxGridDefault(
      MouseGcdGrid mouseGcdGrid, AABB bounds, Vec3 vec, Rotation rotation, Set set, int idx, Function1 callback, int index, Object obj
   ) {
      if ((index & 16) != 0) {
         idx = 64;
      }

      return mouseGcdGrid.searchBoxGrid(bounds, vec, rotation, set, idx, callback);
   }

   public final Rotation sampleInteriorRotation(AABB bounds, Vec3 vec, Function1 callback) {
      MouseGcdGrid.GridSampleResult gridSampleResult = this.sampleInteriorWithMargin(bounds, vec, callback);
      return gridSampleResult != null ? gridSampleResult.getRotation() : null;
   }

   public final MouseGcdGrid.GridSampleResult sampleInteriorWithMargin(AABB bounds, Vec3 vec, Function1 callback) {
      MouseGcdGrid.StepBounds stepBounds = this.computeBoxStepBounds(bounds, vec);
      if (stepBounds == null) {
         return null;
      } else {
         MouseGcdGrid.StepBounds stepBounds2 = stepBounds;
         int idx = stepBounds2.getYawSteps().getLast() - stepBounds2.getYawSteps().getFirst();
         int index = stepBounds2.getPitchSteps().getLast() - stepBounds2.getPitchSteps().getFirst();
         int index2 = 1;

         while ((long)(idx / index2 + 1) * (long)(index / index2 + 1) > 196L) {
            index2++;
         }

         int index3 = idx / index2 + 1;
         int index4 = index / index2 + 1;
         int[] idxs = new int[index3 * index4];

         for (int i = 0; i < index3; i++) {
            for (int j = 0; j < index4; j++) {
               Rotation rotation = this.rotationAtStep(stepBounds2.getYawSteps().getFirst() + i * index2, stepBounds2.getPitchSteps().getFirst() + j * index2);
               idxs[i * index4 + j] = ((Boolean)(callback.invoke(rotation))).booleanValue() ? Integer.MAX_VALUE : 0;
            }
         }

         for (int k = 0; k < index3; k++) {
            for (int m = 0; m < index4; m++) {
               relaxDistanceCell(index4, idxs, index3, k, m, k - 1, m);
               relaxDistanceCell(index4, idxs, index3, k, m, k, m - 1);
               relaxDistanceCell(index4, idxs, index3, k, m, k - 1, m - 1);
               relaxDistanceCell(index4, idxs, index3, k, m, k - 1, m + 1);
            }
         }

         for (int n = index3 - 1; -1 < n; n--) {
            for (int i2 = index4 - 1; -1 < i2; i2--) {
               relaxDistanceCell(index4, idxs, index3, n, i2, n + 1, i2);
               relaxDistanceCell(index4, idxs, index3, n, i2, n, i2 + 1);
               relaxDistanceCell(index4, idxs, index3, n, i2, n + 1, i2 + 1);
               relaxDistanceCell(index4, idxs, index3, n, i2, n + 1, i2 - 1);
            }
         }

         int index5 = ArraysKt.maxOrThrow(idxs);
         if (index5 == 0) {
            return null;
         } else {
            int index6 = Math.max(1, (int)Math.ceil((double)index5 * 0.7));
            Iterable indices = ArraysKt.getIndices(idxs);
            Collection list = new ArrayList();

            for (Object item : indices) {
               int index7 = ((Number)item).intValue();
               if (idxs[index7] >= index6) {
                  list.add(item);
               }
            }

            List list2 = (List)list;
            int index8 = ((Number)CollectionsKt.random(list2, Random.Default)).intValue();
            Rotation rotation2 = this.rotationAtStep(
               stepBounds2.getYawSteps().getFirst() + index8 / index4 * index2, stepBounds2.getPitchSteps().getFirst() + index8 % index4 * index2
            );
            return new MouseGcdGrid.GridSampleResult(rotation2, (double)((idxs[index8] - 1) * index2) * this.degreesPerStep);
         }
      }
   }

   private MouseGcdGrid.StepBounds computeBoxStepBounds(AABB bounds, Vec3 vec) {
      if (vec.x > bounds.minX && vec.x < bounds.maxX && vec.z > bounds.minZ && vec.z < bounds.maxZ) {
         return null;
      } else {
         float yaw = Rotation.COMPANION.resolveRotationSecondary(bounds.getCenter(), vec).getYaw();
         double value = (double)Rotation.COMPANION.resolveFactorAlt(yaw - this.originRotation.getYaw());
         double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
         double NEGATIVE_INFINITY = Double.NEGATIVE_INFINITY;
         double value2 = 0.0;
         double[] doubleVals = new double[]{bounds.minX, bounds.maxX};
         double[] doubleVals2 = doubleVals;
         int idx = 0;

         for (int i = doubleVals.length; idx < i; idx++) {
            double value3 = doubleVals2[idx];
            double[] doubleVals3 = new double[]{bounds.minZ, bounds.maxZ};
            double[] doubleVals4 = doubleVals3;
            int index = 0;

            for (int j = doubleVals3.length; index < j; index++) {
               double value4 = doubleVals4[index];
               float amount = (float)(Math.atan2(value4 - vec.z, value3 - vec.x) * 180.0 / Math.PI) - 90.0F;
               double value5 = value + (double)Rotation.COMPANION.resolveFactorAlt(amount - yaw);
               POSITIVE_INFINITY = Math.min(POSITIVE_INFINITY, value5);
               NEGATIVE_INFINITY = Math.max(NEGATIVE_INFINITY, value5);
               value2 = Math.max(value2, Math.hypot(value3 - vec.x, value4 - vec.z));
            }
         }

         POSITIVE_INFINITY = Math.max(POSITIVE_INFINITY, -180.0);
         NEGATIVE_INFINITY = Math.min(NEGATIVE_INFINITY, 180.0);
         double value6 = Math.hypot(RangesKt.coerceIn(vec.x, bounds.minX, bounds.maxX) - vec.x, RangesKt.coerceIn(vec.z, bounds.minZ, bounds.maxZ) - vec.z);
         double POSITIVE_INFINITY2 = Double.POSITIVE_INFINITY;
         double NEGATIVE_INFINITY2 = Double.NEGATIVE_INFINITY;
         double[] doubleVals5 = new double[]{bounds.minY, bounds.maxY};
         double[] doubleVals6 = doubleVals5;
         int index2 = 0;

         for (int k = doubleVals5.length; index2 < k; index2++) {
            double value7 = doubleVals6[index2];
            double[] doubleVals7 = new double[]{value6, value2};
            double[] doubleVals8 = doubleVals7;
            int index3 = 0;

            for (int m = doubleVals7.length; index3 < m; index3++) {
               double value8 = doubleVals8[index3];
               double value9 = -Math.atan2(value7 - vec.y, value8) * 180.0 / Math.PI;
               POSITIVE_INFINITY2 = Math.min(POSITIVE_INFINITY2, value9);
               NEGATIVE_INFINITY2 = Math.max(NEGATIVE_INFINITY2, value9);
            }
         }

         IntRange intRange = new IntRange((int)Math.ceil(POSITIVE_INFINITY / this.degreesPerStep), (int)Math.floor(NEGATIVE_INFINITY / this.degreesPerStep));
         IntRange intRange2 = new IntRange(
            Math.max((int)Math.ceil((POSITIVE_INFINITY2 - (double)this.originRotation.getPitch()) / this.degreesPerStep), this.getPitchStepRange().getFirst()),
            Math.min((int)Math.floor((NEGATIVE_INFINITY2 - (double)this.originRotation.getPitch()) / this.degreesPerStep), this.getPitchStepRange().getLast())
         );
         return !intRange.isEmpty() && !intRange2.isEmpty() ? new MouseGcdGrid.StepBounds(intRange, intRange2) : null;
      }
   }

   private static final void relaxDistanceCell(int idx, int[] idxs, int offset, int step, int cursor, int count, int limit) {
      int index = step * idx + cursor;
      if (idxs[index] != 0) {
         int index2 = ((0 <= count) && (count < offset)) && ((0 <= limit) && (limit < idx)) ? idxs[count * idx + limit] : 0;
         if (index2 != Integer.MAX_VALUE && index2 + 1 < idxs[index]) {
            idxs[index] = index2 + 1;
         }
      }
   }

   public static final class StepBounds {
      public final IntRange yawSteps;
      public final IntRange pitchSteps;

      public StepBounds(IntRange yawSteps2, IntRange pitchSteps2) {
         this.yawSteps = yawSteps2;
         this.pitchSteps = pitchSteps2;
      }

      public final IntRange getYawSteps() {
         return this.yawSteps;
      }

      public final IntRange getPitchSteps() {
         return this.pitchSteps;
      }
   }



   public static final class GridSampleResult {
      public final Rotation rotation;
      public final double marginDegrees;
      @JvmField
      public static final int STABILITY = Rotation.COMPOSE_STABILITY;

      public GridSampleResult(Rotation rotation2, double marginDegrees2) {
         this.rotation = rotation2;
         this.marginDegrees = marginDegrees2;
      }

      public final Rotation getRotation() {
         return this.rotation;
      }

      public final double getMarginDegrees() {
         return this.marginDegrees;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final double getSensitivityFactor() {
         double value;
         boolean flag;
         label28: {
            double value2 = ((Number)MinecraftAccessor.getInstance().options.sensitivity().get()).doubleValue() * 0.6F + 0.2F;
            value = value2 * value2 * value2;
            if (MinecraftAccessor.getInstance().options.getCameraType().isFirstPerson()) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if ((player != null) && (player.isScoping())) {
                  flag = true;
                  break label28;
               }
            }

            flag = false;
         }

         boolean matched = flag;
         return matched ? value : value * 8.0;
      }

      public final double getDegreesPerStep() {
         return this.getSensitivityFactor() * 0.15;
      }

      public final float stepToDegrees(int idx, double doubleVal) {
         return (float)((double)idx * doubleVal) * 0.15F;
      }

      public final MouseGcdGrid forRotation(Rotation rotation) {
         double sensitivityFactor2 = this.getSensitivityFactor();
         return rotation.isRotationReady() && Math.abs(sensitivityFactor2) <= Double.MAX_VALUE && !(sensitivityFactor2 <= 0.0) ? new MouseGcdGrid(rotation, sensitivityFactor2) : null;
      }

      public static MouseGcdGrid forRotationDefault(MouseGcdGrid.Companion companion, Rotation rotation, int idx, Object obj) {
         if ((idx & 1) != 0) {
            rotation = Rotation.COMPANION.getRotationSecondary();
         }

         return companion.forRotation(rotation);
      }

      public final long packStep(int idx, int index) {
         return (long)idx << 32 | (long)index & 4294967295L;
      }

      public final int unpackYawStep(long longVal) {
         return (int)(longVal >> 32);
      }

      public final int unpackPitchStep(long longVal) {
         return (int)longVal;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
