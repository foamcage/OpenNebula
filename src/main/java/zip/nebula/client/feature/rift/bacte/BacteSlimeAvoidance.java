package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.ListIterator;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.BacteMacroFeature;
public final class BacteSlimeAvoidance {

    public static final BacteSlimeAvoidance INSTANCE = new BacteSlimeAvoidance();

    public static final double SCALE_FACTOR = Math.sqrt(2.0);

    public static final int COUNTER = 57;

    public static final int ACTIVE_COUNTER = COUNTER * COUNTER;

    public static final int[] COUNT_ARRAY;

    public static final int[] ACTIVE_COUNT_ARRAY;

    public static BacteSlimeAvoidance.SlimeAvoidanceGrid slimeAvoidanceGrid;

    public static final ArrayList entries = new ArrayList();

    public static long lastTimestamp = -40L;

    public final void resetPosition(Vec3 vec, boolean flag, boolean flag2) {
        entries.clear();
        double value = 14.0 * SCALE_FACTOR + 1.5 + 0.3;
        for (Object slimeObj : (flag2 ? CollectionsKt.emptyList() : BacteFightTracker.INSTANCE.getMinionSlimes())) {
            BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime) slimeObj;
            Slime entity = minionSlime.getEntity();
            if (!minionSlime.isLaunched() && !(Math.hypot(entity.getX() - vec.x, entity.getZ() - vec.z) > value + BacteHazardEvaluator.INSTANCE.getMinionAvoidanceRadius(entity))) {
                Collection collection = entries;
                double[] doubleVals = new double[] { entity.getX(), entity.getZ(), BacteHazardEvaluator.INSTANCE.getMinionAvoidanceRadius(entity) };
                collection.add(doubleVals);
            }
        }
        BacteSlimeAvoidance.SlimeAvoidanceGrid slimeAvoidanceGrid2 = slimeAvoidanceGrid;
        if (slimeAvoidanceGrid == null) {
            BacteSlimeAvoidance.SlimeAvoidanceGrid slimeAvoidanceGrid3 = new BacteSlimeAvoidance.SlimeAvoidanceGrid();
            slimeAvoidanceGrid = slimeAvoidanceGrid3;
            slimeAvoidanceGrid2 = slimeAvoidanceGrid3;
        }
        slimeAvoidanceGrid2.handlePosition(vec, flag);
    }

    public static void handleBacteSlimeAvoidance(BacteSlimeAvoidance bacteSlimeAvoidance, Vec3 vec, boolean flag, boolean flag2, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = true;
        }
        if ((idx & 4) != 0) {
            flag2 = false;
        }
        bacteSlimeAvoidance.resetPosition(vec, flag, flag2);
    }

    public final List collectItems(Vec3 vec) {
        return slimeAvoidanceGrid != null ? slimeAvoidanceGrid.collectItems(vec) : null;
    }

    public final Double resolvePosition(Vec3 vec) {
        return slimeAvoidanceGrid != null ? slimeAvoidanceGrid.resolvePosition(vec) : null;
    }

    public final double resolvePositionNow(Vec3 vec) {
        if (slimeAvoidanceGrid != null) {
            Vec3 targetPosition = slimeAvoidanceGrid.getTargetPosition();
            if (targetPosition != null) {
                Vec3 vec2 = targetPosition;
                Double value = this.resolvePosition(vec);
                return value != null ? value : Math.hypot(vec.x - vec2.x, vec.z - vec2.z) * 1.3;
            }
        }
        return 0.0;
    }

    public final Vec3 resolvePositionSafe(Vec3 vec) {
        if (slimeAvoidanceGrid != null) {
            Vec3 targetPosition = slimeAvoidanceGrid.getTargetPosition();
            if (targetPosition != null) {
                Vec3 vec2 = targetPosition;
                double value = vec.x - vec2.x;
                double value2 = vec.z - vec2.z;
                double value3 = Math.hypot(value, value2);
                if (value3 <= 13.0) {
                    return vec;
                }
                double value4 = 13.0 / value3;
                return new Vec3(vec2.x + value * value4, vec.y, vec2.z + value2 * value4);
            }
        }
        return vec;
    }

    public final Vec3 resolvePositionDirect(Vec3 vec) {
        if (slimeAvoidanceGrid == null) {
            return vec;
        } else {
            BacteSlimeAvoidance.SlimeAvoidanceGrid slimeAvoidanceGrid2 = slimeAvoidanceGrid;
            Vec3 vec2 = slimeAvoidanceGrid2.resolvePositionNow(vec);
            if (vec2 == null) {
                return vec;
            } else {
                Vec3 vec3 = vec2;
                long lastTimestamp2 = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
                if (lastTimestamp2 - lastTimestamp >= 40L) {
                    lastTimestamp = lastTimestamp2;
                    String macroName = BacteMacroFeature.INSTANCE.getMacroName();
                    String str = "%.1f";
                    Object[] objs = new Object[] { vec3.x };
                    String formatted = String.format(str, objs);
                    str = "%.1f";
                    objs = new Object[] { vec3.z };
                    NebulaChatLogger.logText(macroName, "Walking around the slimes, by " + formatted + ", " + String.format(str, objs));
                }
                return vec3;
            }
        }
    }

    private boolean computeSlimeAvoidance(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, boolean flag) {
        int idx = RangesKt.coerceAtLeast((int) (Math.hypot(doubleVal3 - doubleVal, doubleVal4 - doubleVal2) / 0.25), 1);
        int index = 0;
        for (; index <= idx; index++) {
                double value = (double) index / (double) idx;
                if (this.canSlimeAvoidance(doubleVal + (doubleVal3 - doubleVal) * value, doubleVal2 + (doubleVal4 - doubleVal2) * value, flag)) {
                    return false;
                }
                        }
        return true;
    }

    private boolean canSlimeAvoidance(double doubleVal, double doubleVal2, boolean flag) {
        return BacteHazardEvaluator.INSTANCE.isPointHazardous(doubleVal, doubleVal2, 0.3, flag) || this.resolveSlimeAvoidance(doubleVal, doubleVal2) < 0.3;
    }

    private double resolveSlimeAvoidance(double doubleVal, double doubleVal2) {
        double MAX_VALUE = Double.MAX_VALUE;
        for (double[] doubleVals : ((Iterable<double[]>)(entries))) {
            double value = Math.hypot(doubleVal - doubleVals[0], doubleVal2 - doubleVals[1]) - doubleVals[2];
            if (value < MAX_VALUE) {
                MAX_VALUE = value;
            }
        }
        return MAX_VALUE;
    }

    public static final int getACTIVE_COUNTER() {
        return ACTIVE_COUNTER;
    }

    public static final int getCOUNTER() {
        return COUNTER;
    }

    public static final int[] getCOUNT_ARRAY() {
        return COUNT_ARRAY;
    }

    public static final int[] getACTIVE_COUNT_ARRAY() {
        return ACTIVE_COUNT_ARRAY;
    }

    public static final double getSCALE_FACTOR() {
        return SCALE_FACTOR;
    }

    public static final boolean canBacteSlimeAvoidance(BacteSlimeAvoidance bacteSlimeAvoidance, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, boolean flag) {
        return bacteSlimeAvoidance.computeSlimeAvoidance(doubleVal, doubleVal2, doubleVal3, doubleVal4, flag);
    }

    public static final boolean canBacteSlimeAvoidance(BacteSlimeAvoidance bacteSlimeAvoidance, double doubleVal, double doubleVal2, boolean flag) {
        return bacteSlimeAvoidance.canSlimeAvoidance(doubleVal, doubleVal2, flag);
    }

    public static final double resolveBacteSlimeAvoidance(BacteSlimeAvoidance bacteSlimeAvoidance, double doubleVal, double doubleVal2) {
        return bacteSlimeAvoidance.resolveSlimeAvoidance(doubleVal, doubleVal2);
    }

    static {
        int[] idxs = new int[] { 1, -1, 0, 0, 1, 1, -1, -1 };
        COUNT_ARRAY = idxs;
        idxs = new int[] { 0, 0, 1, -1, 1, -1, 1, -1 };
        ACTIVE_COUNT_ARRAY = idxs;
    }

    public static final class SlimeAvoidanceGrid {


        public Vec3 targetPosition = Vec3.ZERO;

        public boolean enabled = true;

        public double threshold;

        public double activeThreshold;

        public final byte[] byteValArray = new byte[BacteSlimeAvoidance.getACTIVE_COUNTER()];

        public final byte[] activeByteValArray = new byte[BacteSlimeAvoidance.getACTIVE_COUNTER()];

        public final double[] factorArray = new double[BacteSlimeAvoidance.getACTIVE_COUNTER()];

        public final double[] activeFactorArray = new double[BacteSlimeAvoidance.getACTIVE_COUNTER()];

        public final int[] countArray = new int[BacteSlimeAvoidance.getACTIVE_COUNTER()];

        public final boolean[] flagArray = new boolean[BacteSlimeAvoidance.getACTIVE_COUNTER()];

        public final BacteSlimeAvoidance.GridMinHeap gridMinHeap = new BacteSlimeAvoidance.GridMinHeap();

        public final Vec3 getTargetPosition() {
            return this.targetPosition;
        }

        public final void handlePosition(Vec3 targetPosition2, boolean enabled2) {
            this.targetPosition = targetPosition2;
            this.enabled = enabled2;
            this.threshold = targetPosition2.x - 14.0;
            this.activeThreshold = targetPosition2.z - 14.0;
            KotlinStdlib.fillBytes(this.byteValArray, (byte) 0, 0, 0, 6);
            KotlinStdlib.fillBytes(this.activeByteValArray, (byte) 0, 0, 0, 6);
            KotlinReflectBridge.ArraysKt_fill$default_5(this.factorArray, Double.NaN, 0, 0, 6, null);
            KotlinReflectBridge.ArraysKt_fill$default_5(this.activeFactorArray, Double.MAX_VALUE, 0, 0, 6, null);
            KotlinReflectBridge.ArraysKt_fill$default_2(this.countArray, -1, 0, 0, 6, null);
            KotlinReflectBridge.ArraysKt_fill$default_6(this.flagArray, false, 0, 0, 6, null);
            this.gridMinHeap.updateMinHeap();
            int idx = this.resolveAvoidanceGrid(targetPosition2.x, targetPosition2.z);
            this.activeFactorArray[idx] = 0.0;
            this.gridMinHeap.handleMinHeap(idx, 0.0);
            while (this.gridMinHeap.getCounter() > 0) {
                int minHeap = this.gridMinHeap.getMinHeap();
                if (!this.flagArray[minHeap]) {
                    this.flagArray[minHeap] = true;
                    int index = minHeap % BacteSlimeAvoidance.getCOUNTER();
                    int index2 = minHeap / BacteSlimeAvoidance.getCOUNTER();
                    int index3 = 0;
                    for (int i = BacteSlimeAvoidance.getCOUNT_ARRAY().length; index3 < i; index3++) {
                        int index4 = BacteSlimeAvoidance.getCOUNT_ARRAY()[index3];
                        int index5 = BacteSlimeAvoidance.getACTIVE_COUNT_ARRAY()[index3];
                        int index6 = index + index4;
                        int index7 = index2 + index5;
                        if (index6 >= 0 && index7 >= 0 && index6 < BacteSlimeAvoidance.getCOUNTER() && index7 < BacteSlimeAvoidance.getCOUNTER()) {
                            int index8 = index7 * BacteSlimeAvoidance.getCOUNTER() + index6;
                            if (!this.flagArray[index8]) {
                                boolean flag = index4 != 0 && index5 != 0;
                                boolean matched = this.isAvoidanceGrid(index8) || flag && (this.isAvoidanceGrid(index2 * BacteSlimeAvoidance.getCOUNTER() + index6) || this.isAvoidanceGrid(index7 * BacteSlimeAvoidance.getCOUNTER() + index));
                                double value = matched ? 12.0 : (this.isAvoidanceGridNow(index8) ? 2.5 : 1.0) + this.resolveAvoidanceGridSafe(index8);
                                double value2 = this.activeFactorArray[minHeap] + 0.5 * (flag ? BacteSlimeAvoidance.getSCALE_FACTOR() : 1.0) * value;
                                if (!(value2 >= this.activeFactorArray[index8])) {
                                    this.activeFactorArray[index8] = value2;
                                    this.countArray[index8] = minHeap;
                                    this.gridMinHeap.handleMinHeap(index8, value2);
                                }
                            }
                        }
                    }
                }
            }
        }

        public final Double resolvePosition(Vec3 vec) {
            Integer intVal = this.resolveAvoidanceGridNow(vec.x, vec.z);
            if (intVal != null) {
                int idx = intVal;
                Double value = this.activeFactorArray[idx];
                double value2 = value.doubleValue();
                return value2 < Double.MAX_VALUE ? value : null;
            } else {
                return null;
            }
        }

        public final Vec3 resolvePositionNow(Vec3 vec) {
            int idx = 0;
            Object obj = null;
            if (BacteSlimeAvoidance.canBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, this.targetPosition.x, this.targetPosition.z, vec.x, vec.z, this.enabled)) {
                return null;
            } else {
                Integer intVal = this.resolveAvoidanceGridNow(vec.x, vec.z);
                if (intVal == null) {
                    return null;
                } else {
                    int index = intVal;
                    if (this.activeFactorArray[index] == Double.MAX_VALUE) {
                        return null;
                    } else {
                        List list = this.collectItemsAlt(index);
                        ListIterator listIterator = list.listIterator(list.size());
                        while (true) {
                            if (listIterator.hasPrevious()) {
                                int index2 = ((Number) listIterator.previous()).intValue();
                                if (!BacteSlimeAvoidance.canBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, this.targetPosition.x, this.targetPosition.z, this.resolveAvoidanceGrid(index2), this.resolveAvoidanceGridNow(index2), this.enabled)) {
                                    continue;
                                }
                                idx = listIterator.nextIndex();
                                break;
                            }
                            idx = -1;
                            break;
                        }
                        int index3 = idx;
                        if (index3 == CollectionsKt.getLastIndex(list)) {
                            return null;
                        } else {
                            int index4;
                            if (index3 > 0) {
                                index4 = ((Number) list.get(index3)).intValue();
                            } else {
                                Iterable iterable = CollectionsKt.drop(list, 1);
                                label58: {
                                    for (Object item : iterable) {
                                        int index5 = ((Number) item).intValue();
                                        if (!this.isAvoidanceGrid(index5)) {
                                            obj = item;
                                            break label58;
                                        }
                                    }
                                    obj = null;
                                }
                                Integer intVal2 = (Integer) obj;
                                if ((Integer) obj == null) {
                                    return null;
                                }
                                index4 = intVal2;
                            }
                            int index6 = index4;
                            return new Vec3(this.resolveAvoidanceGrid(index6), 68.0, this.resolveAvoidanceGridNow(index6));
                        }
                    }
                }
            }
        }

        public final List collectItems(Vec3 vec) {
            Integer intVal = this.resolveAvoidanceGridNow(vec.x, vec.z);
            if (intVal == null) {
                return null;
            } else {
                int idx = intVal;
                if (this.activeFactorArray[idx] == Double.MAX_VALUE) {
                    return null;
                } else {
                    List list = this.collectItemsAlt(idx);
                    Vec3[] vecs = new Vec3[] { new Vec3(this.targetPosition.x, 68.0, this.targetPosition.z) };
                    ArrayList list2 = CollectionsKt.arrayListOf(vecs);
                    double x = this.targetPosition.x;
                    double z = this.targetPosition.z;
                    int index = 0;
                    while (index < CollectionsKt.getLastIndex(list)) {
                        int index2 = index + 1;
                        while (index2 < CollectionsKt.getLastIndex(list) && BacteSlimeAvoidance.canBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, x, z, this.resolveAvoidanceGrid(((Number) list.get(index2 + 1)).intValue()), this.resolveAvoidanceGridNow(((Number) list.get(index2 + 1)).intValue()), this.enabled)) {
                            index2++;
                        }
                        index = index2;
                        x = this.resolveAvoidanceGrid(((Number) list.get(index2)).intValue());
                        z = this.resolveAvoidanceGridNow(((Number) list.get(index2)).intValue());
                        list2.add(new Vec3(x, 68.0, z));
                    }
                    list2.set(CollectionsKt.getLastIndex(list2), new Vec3(vec.x, 68.0, vec.z));
                    return list2;
                }
            }
        }

        private int resolveAvoidanceGrid(double doubleVal, double doubleVal2) {
            int idx = RangesKt.coerceIn((int) ((doubleVal - this.threshold) / 0.5), 0, BacteSlimeAvoidance.getCOUNTER() - 1);
            int index = RangesKt.coerceIn((int) ((doubleVal2 - this.activeThreshold) / 0.5), 0, BacteSlimeAvoidance.getCOUNTER() - 1);
            return index * BacteSlimeAvoidance.getCOUNTER() + idx;
        }

        private Integer resolveAvoidanceGridNow(double doubleVal, double doubleVal2) {
            int idx = (int) ((doubleVal - this.threshold) / 0.5);
            int index = (int) ((doubleVal2 - this.activeThreshold) / 0.5);
            return idx >= 0 && index >= 0 && idx < BacteSlimeAvoidance.getCOUNTER() && index < BacteSlimeAvoidance.getCOUNTER() ? index * BacteSlimeAvoidance.getCOUNTER() + idx : null;
        }

        private double resolveAvoidanceGrid(int idx) {
            return this.threshold + ((double) (idx % BacteSlimeAvoidance.getCOUNTER()) + 0.5) * 0.5;
        }

        private double resolveAvoidanceGridNow(int idx) {
            return this.activeThreshold + ((double) (idx / BacteSlimeAvoidance.getCOUNTER()) + 0.5) * 0.5;
        }

        private boolean isAvoidanceGrid(int idx) {
            if (this.byteValArray[idx] == 0) {
                this.byteValArray[idx] = (byte) (BacteSlimeAvoidance.canBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, this.resolveAvoidanceGrid(idx), this.resolveAvoidanceGridNow(idx), this.enabled) ? 2 : 1);
            }
            return this.byteValArray[idx] == 2;
        }

        private double resolveAvoidanceGridSafe(int idx) {
            if (Double.isNaN(this.factorArray[idx])) {
                double value = BacteSlimeAvoidance.resolveBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, this.resolveAvoidanceGrid(idx), this.resolveAvoidanceGridNow(idx)) - 0.3;
                this.factorArray[idx] = value >= 1.5 ? 0.0 : 1.5 * (1.0 - RangesKt.coerceAtLeast(value, 0.0) / 1.5);
            }
            return this.factorArray[idx];
        }

        private boolean isAvoidanceGridNow(int idx) {
            if (this.activeByteValArray[idx] == 0) {
                this.activeByteValArray[idx] = (byte) (BacteHazardEvaluator.INSTANCE.isInsideBossFootprint(this.resolveAvoidanceGrid(idx), this.resolveAvoidanceGridNow(idx), 2.5) ? 2 : 1);
            }
            return this.activeByteValArray[idx] == 2;
        }

        private List collectItemsAlt(int idx) {
            ArrayList list = new ArrayList();
            int index = idx;
            while (index != -1) {
                list.add(index);
                index = this.countArray[index];
            }
            CollectionsKt.reverse(list);
            return list;
        }

    }

    public static final class GridMinHeap {

        public int[] countArray = new int[BacteSlimeAvoidance.getACTIVE_COUNTER()];

        public double[] factorArray = new double[BacteSlimeAvoidance.getACTIVE_COUNTER()];

        public int counter;

        public final int getCounter() {
            return this.counter;
        }

        public final void updateMinHeap() {
            this.counter = 0;
        }

        public final void handleMinHeap(int idx, double doubleVal) {
            if (this.counter == this.countArray.length) {
                this.countArray = Arrays.copyOf(this.countArray, this.counter * 2);
                this.factorArray = Arrays.copyOf(this.factorArray, this.counter * 2);
            }
            int counter2 = this.counter;
            int index = this.counter++;
            while (counter2 > 0) {
                index = (counter2 - 1) / 2;
                if (this.factorArray[index] <= doubleVal) {
                    break;
                }
                this.countArray[counter2] = this.countArray[index];
                this.factorArray[counter2] = this.factorArray[index];
                counter2 = index;
            }
            this.countArray[counter2] = idx;
            this.factorArray[counter2] = doubleVal;
        }

        public final int getMinHeap() {
            int idx = this.countArray[0];
            int counter2 = this.counter;
            this.counter = counter2 + -1;
            counter2 = this.countArray[this.counter];
            double value = this.factorArray[this.counter];
            int index = 0;
            while (true) {
                int index2 = 2 * index + 1;
                if (index2 >= this.counter) {
                    break;
                }
                if (index2 + 1 < this.counter && this.factorArray[index2 + 1] < this.factorArray[index2]) {
                    index2++;
                }
                if (this.factorArray[index2] >= value) {
                    break;
                }
                this.countArray[index] = this.countArray[index2];
                this.factorArray[index] = this.factorArray[index2];
                index = index2;
            }
            this.countArray[index] = counter2;
            this.factorArray[index] = value;
            return idx;
        }
    }
}
