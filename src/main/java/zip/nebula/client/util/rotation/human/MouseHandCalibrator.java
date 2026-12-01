package zip.nebula.client.util.rotation.human;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.random.RandomKt;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import zip.nebula.client.util.math.SplitMixRandom;

import zip.nebula.client.util.rotation.core.Angles;
import zip.nebula.client.util.rotation.core.MotorGoal;
import zip.nebula.client.util.rotation.core.Movement;
import zip.nebula.client.util.rotation.core.StrokeTimeBin;
public final class MouseHandCalibrator {
   public static final MouseHandCalibrator INSTANCE = new MouseHandCalibrator();

   public final double resolveHandCalibrator(int idx) {
      return RangesKt.coerceIn((double)idx / (double)300, 0.0, 1.0);
   }

   public final MeasuredHand resolveMeasuredHand(MouseTrajectoryProfile mouseTrajectoryProfile, HandTraits handTraits) {
      MeasuredHand measuredHand = MeasuredHand.COMPANION.resolveMeasuredHand(HandTraits.copyWithDefaults(handTraits, 0.0, 1, null)).getMeasuredHand();
      if (mouseTrajectoryProfile.getTurns().isEmpty()) {
         return measuredHand;
      } else {
         HandMetrics entry = mouseTrajectoryProfile.getEntry();
         ArrayList list = new ArrayList();

         while (list.size() < 600) {
            CollectionsKt.addAll(list, mouseTrajectoryProfile.getTurns());
         }

         double value = RangesKt.coerceIn(mouseTrajectoryProfile.getAmount(), 0.004166666666666667, 0.05);
         Object obj = null;
         obj = measuredHand;
         byte sizeDp = 6;

         for (int i = 0; i < sizeDp; i++) {
            obj = INSTANCE.resolveMeasuredHand((MeasuredHand)obj, entry, resolveHandMetrics(handTraits, list, value, mouseTrajectoryProfile, (MeasuredHand)obj)).getMeasuredHand();
         }

         HandMetrics handMetrics = resolveHandMetrics(handTraits, list, value, mouseTrajectoryProfile, (MeasuredHand)obj);
         return this.computeMeasuredHand((MeasuredHand)obj, entry, handMetrics).getMeasuredHand().resolveMeasuredHand(measuredHand, this.resolveHandCalibrator(mouseTrajectoryProfile.getMovements())).getMeasuredHand();
      }
   }

   private MeasuredHand resolveMeasuredHand(MeasuredHand measuredHand, HandMetrics handMetrics, HandMetrics handMetrics2) {
      MeasuredHand measuredHand2 = measuredHand;
      Iterable strokeTimes = handMetrics2.getStrokeTimes();
      int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(strokeTimes, 10)), 16);
      Map map = new LinkedHashMap(idx);

      for (Object item : strokeTimes) {
         StrokeTimeBin strokeTimeBin = (StrokeTimeBin)item;
         map.put(strokeTimeBin.getBin(), item);
      }

      Map map2 = map;
      DoubleRef doubleRef = new DoubleRef();
      double value = 0.0;
      DoubleRef doubleRef2 = new DoubleRef();

      for (StrokeTimeBin strokeTimeBin2 : ((Iterable<StrokeTimeBin>)(handMetrics.getStrokeTimes()))) {
         StrokeTimeBin strokeTimeBin3 = (StrokeTimeBin)map2.get(strokeTimeBin2.getBin());
         if (strokeTimeBin3 != null) {
            StrokeTimeBin strokeTimeBin4 = strokeTimeBin3;
            doubleRef.element = doubleRef.element + (double)strokeTimeBin2.getCount();
            value += (double)strokeTimeBin2.getCount() * Math.log(strokeTimeBin2.getMedian() / strokeTimeBin4.getMedian());
            doubleRef2.element = doubleRef2.element + (double)strokeTimeBin2.getCount() * strokeTimeBin2.getDifficulty();
         }
      }

      if (doubleRef.element > 0.0) {
         double value2 = resolveDoubleRef(doubleRef2, doubleRef, measuredHand.getSpeed()) * RangesKt.coerceIn(Math.exp(value / doubleRef.element), 0.7, 1.4);
         measuredHand2 = MeasuredHand.copyWithDefaults(
            measuredHand,
            (value2 - resolveDoubleRef(doubleRef2, doubleRef, 0.0)) / (resolveDoubleRef(doubleRef2, doubleRef, 100.0) - resolveDoubleRef(doubleRef2, doubleRef, 0.0)) * 100.0,
            0.0,
            0.0,
            0.0,
            0.0,
            false,
            62,
            null
         );
      }

      if (handMetrics.getTargetLong() > 0 && handMetrics2.getTargetLong() > 0) {
         double value3 = HandTraits.COMPANION.resolveCompanionSafe(measuredHand.getCurve())
            * Math.pow(RangesKt.coerceIn((handMetrics.getBow() + 0.002) / (handMetrics2.getBow() + 0.002), 0.6, 1.6), 1.5);
         measuredHand2 = MeasuredHand.copyWithDefaults(measuredHand2, 0.0, 0.0, 0.0, (value3 - 0.03) / 0.08 * 100.0, 0.0, false, 55, null);
      }

      return measuredHand2;
   }

   private MeasuredHand computeMeasuredHand(MeasuredHand measuredHand, HandMetrics handMetrics, HandMetrics handMetrics2) {
      double value = Math.hypot(handMetrics.getDetourError(), handMetrics2.getDetourError());
      double value2 = Math.abs(value) <= Double.MAX_VALUE && value > 0.0 ? (handMetrics.getDetour() - handMetrics2.getDetour()) / value : 0.0;
      return MeasuredHand.copyWithDefaults(
         measuredHand,
         0.0,
         this.resolveDoubleRange(
            measuredHand.getOvershoot(),
            resolveHandCalibrator(handMetrics.getOvershoots(), handMetrics2.getOvershoots(), handMetrics.getMovements(), handMetrics2.getMovements()),
            MeasuredHand.COMPANION.getDoubleRange()
         ),
         this.resolveDoubleRange(
            measuredHand.getCorrections(),
            resolveHandCalibrator(handMetrics.getCorrected(), handMetrics2.getCorrected(), handMetrics.getMovements(), handMetrics2.getMovements()),
            MeasuredHand.COMPANION.getDoubleRangeNow()
         ),
         0.0,
         this.resolveDoubleRange(measuredHand.getSteadiness(), -value2, MeasuredHand.COMPANION.getDoubleRangeSafe()),
         this.canHandMetrics(handMetrics, handMetrics2, measuredHand.isLeftHanded()),
         9,
         null
      );
   }

   private double resolveDoubleRange(double doubleVal, double doubleVal2, ClosedFloatingPointRange closedFloatingPointRange) {
      double value = RangesKt.coerceIn((Math.abs(doubleVal2) - 2.0) / 2.0, 0.0, 1.0);
      double value2 = doubleVal2 > 0.0 ? ((Number)closedFloatingPointRange.getEndInclusive()).doubleValue() : ((Number)closedFloatingPointRange.getStart()).doubleValue();
      return doubleVal + (value2 - doubleVal) * value;
   }

   private boolean canHandMetrics(HandMetrics handMetrics, HandMetrics handMetrics2, boolean flag) {
      if (!(Math.abs(handMetrics.getSide()) < 2.0 * handMetrics.getSideError()) && !(Math.abs(handMetrics2.getSide()) < 2.0 * handMetrics2.getSideError())) {
         boolean matched = handMetrics.getSide() > 0.0 == handMetrics2.getSide() > 0.0;
         return matched ? flag : !flag;
      } else {
         return flag;
      }
   }

   public final MouseTrajectoryProfile resolveCalibrationData(HandProfile handProfile, List list, double doubleVal, double doubleVal2, long longVal) {
      HumanizedRotationPlanner humanizedRotationPlanner = new HumanizedRotationPlanner(handProfile, longVal);
      humanizedRotationPlanner.setFilteredThreshold(doubleVal2);
      SplitMixRandom splitMixRandom = new SplitMixRandom(longVal ^ 25214903917L);
      Random random = RandomKt.Random(longVal);
      MouseTrajectoryProfile mouseTrajectoryProfile = new MouseTrajectoryProfile(doubleVal2);
      MouseSampleWindow mouseSampleWindow = new MouseSampleWindow();
      DoubleRef doubleRef = new DoubleRef();

      for (RecordedTurn recordedTurn : ((Iterable<RecordedTurn>)(list))) {
         mouseSampleWindow.resetSampleWindow();
         Angles angles = new Angles(0.0, (double)recordedTurn.getStartPitch());
         humanizedRotationPlanner.resetAngles(angles, doubleRef.element);
         int idx = (int)(0.1 / doubleVal) + 1;

         for (int i = 0; i < idx; i++) {
            handleMotorNoise(doubleVal, splitMixRandom, doubleRef, mouseTrajectoryProfile, humanizedRotationPlanner, angles, doubleVal2, mouseSampleWindow, random);
         }

         Angles angles2 = angles.plus(new Angles((double)recordedTurn.getYaw(), (double)recordedTurn.getPitch()));
         humanizedRotationPlanner.handleMotorGoalAlt(new MotorGoal(angles2, 4.0, 0.75, false, false), true);
         double element = doubleRef.element;
         double element2 = doubleRef.element;

         while (doubleRef.element - element < 4.0) {
            handleMotorNoise(doubleVal, splitMixRandom, doubleRef, mouseTrajectoryProfile, humanizedRotationPlanner, angles, doubleVal2, mouseSampleWindow, random);
            if (humanizedRotationPlanner.shouldRotationPlanner() || doubleRef.element - element < 0.5) {
               element2 = doubleRef.element;
            }

            if (doubleRef.element - element2 > 0.24) {
               break;
            }
         }
      }

      return mouseTrajectoryProfile;
   }

   private static final HandMetrics resolveHandMetrics(HandTraits handTraits, ArrayList list, double doubleVal, MouseTrajectoryProfile mouseTrajectoryProfile, MeasuredHand measuredHand) {
      return INSTANCE.resolveCalibrationData(handTraits.resolveMotorProfile(measuredHand), list, doubleVal, mouseTrajectoryProfile.getCountSize(), 474147353964L).getEntry();
   }

   private static final double resolveDoubleRef(DoubleRef doubleRef, DoubleRef doubleRef2, double doubleVal) {
      return HandTraits.COMPANION.resolveCompanionActive(doubleVal) + HandTraits.COMPANION.resolveCompanionDirect(doubleVal) * (doubleRef.element / doubleRef2.element);
   }

   private static final double resolveHandCalibrator(double doubleVal, double doubleVal2, int idx, int index) {
      double value = Math.sqrt(doubleVal * (1.0 - doubleVal) / (double)RangesKt.coerceAtLeast(idx, 1) + doubleVal2 * (1.0 - doubleVal2) / (double)RangesKt.coerceAtLeast(index, 1));
      return value <= 0.0 ? 0.0 : (doubleVal - doubleVal2) / value;
   }

   private static final void handleMotorNoise(
      double doubleVal,
      SplitMixRandom splitMixRandom,
      DoubleRef doubleRef,
      MouseTrajectoryProfile mouseTrajectoryProfile,
      HumanizedRotationPlanner humanizedRotationPlanner,
      Angles angles,
      double doubleVal2,
      MouseSampleWindow mouseSampleWindow,
      Random random
   ) {
      double value = doubleVal * splitMixRandom.nextRange(0.85, 1.15);
      doubleRef.element += value;
      mouseTrajectoryProfile.setAmount(value);
      humanizedRotationPlanner.setRotationPlanner(doubleRef.element);
      Angles angles2 = humanizedRotationPlanner.getAngleDeltaNow().minus(angles);
      double value2 = angles.getYaw() + (double)MathKt.roundToInt(angles2.getYaw() / doubleVal2) * doubleVal2;
      double value3 = angles.getPitch() + (double)MathKt.roundToInt(angles2.getPitch() / doubleVal2) * doubleVal2;
      Movement movement = mouseSampleWindow.resolveMouseSample(new RotationSample(doubleRef.element, value2, value3, false));
      if (movement != null) {
         Movement movement2 = movement;
         mouseTrajectoryProfile.canHandleEntry(movement2, random);
      }
   }
}
