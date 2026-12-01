package zip.nebula.client.ui.render.canvas;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.PathFillType;
import androidx.compose.ui.graphics.PathOperation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;

import zip.nebula.client.ui.render.world.PolygonContour;
public final class PathBooleanOps {

    public static final PathBooleanOps INSTANCE = new PathBooleanOps();

    private boolean isConvexPolygon(PolygonContour polygonContour) {
        int idx = 0;
        double value = 0.0;
        int index = 0;
        for (int i = polygonContour.getCount(); index < i; index++) {
            int index2 = (index + 1) % polygonContour.getCount();
            int index3 = (index + 2) % polygonContour.getCount();
            double value2 = (double) (polygonContour.getFactorArray()[index2] - polygonContour.getFactorArray()[index]);
            double value3 = (double) (polygonContour.getPrimaryFactorArray()[index2] - polygonContour.getPrimaryFactorArray()[index]);
            double value4 = (double) (polygonContour.getFactorArray()[index3] - polygonContour.getFactorArray()[index2]);
            double value5 = (double) (polygonContour.getPrimaryFactorArray()[index3] - polygonContour.getPrimaryFactorArray()[index2]);
            double value6 = value2 * value5 - value3 * value4;
            double value7 = value2 * value4 + value3 * value5;
            if (value6 == 0.0) {
                if (value7 < 0.0) {
                    return false;
                }
            } else {
                int index4 = value6 > 0.0 ? 1 : -1;
                if (idx == 0) {
                    idx = index4;
                } else if (index4 != idx) {
                    return false;
                }
                value += Math.atan2(value6, value7);
            }
        }
        return Math.abs(Math.abs(value) - (Math.PI * 2)) < 0.01;
    }

    private Pair tryConvexClipFastPath(NebulaPath nebulaPath, List list, NebulaPath nebulaPath2, List list2) {
        if (this.hasNonDegenerateBounds(nebulaPath2)) {
            PolygonContour polygonContour = this.extractSingleConvexPolygon(nebulaPath2, list2);
            if (polygonContour != null) {
                return TuplesKt.to(INSTANCE.clipAllToConvex(list, polygonContour), ComposeGraphicsReflectBridge.PathFillType_box_impl(nebulaPath.getFillType_Rg_k1Os()));
            }
        }
        if (this.hasNonDegenerateBounds(nebulaPath)) {
            PolygonContour polygonContour2 = this.extractSingleConvexPolygon(nebulaPath, list);
            if (polygonContour2 != null) {
                return TuplesKt.to(INSTANCE.clipAllToConvex(list2, polygonContour2), ComposeGraphicsReflectBridge.PathFillType_box_impl(nebulaPath2.getFillType_Rg_k1Os()));
            }
        }
        return null;
    }

    private boolean hasNonDegenerateBounds(NebulaPath nebulaPath) {
        Rect bounds = nebulaPath.getBounds();
        if (bounds.getRight() - bounds.getLeft() < 1.0F) {
            if (bounds.getBottom() - bounds.getTop() < 1.0F) {
                return true;
            }
        }
        return false;
    }

    public static final boolean opDifference(boolean flag, boolean flag2) {
        return flag && !flag2;
    }

    private PolygonContour copyPolygon(PolygonContour polygonContour) {
        float[] floatVals = new float[polygonContour.getCount()];
        float[] floatVals2 = new float[polygonContour.getCount()];
        int idx = 0;
        int index = 0;
        for (int i = polygonContour.getCount(); index < i; index++) {
            if (idx <= 0 || !(Math.abs(polygonContour.getFactorArray()[index] - floatVals[idx - 1]) < 0.001F) || !(Math.abs(polygonContour.getPrimaryFactorArray()[index] - floatVals2[idx - 1]) < 0.001F)) {
                floatVals[idx] = polygonContour.getFactorArray()[index];
                floatVals2[idx] = polygonContour.getPrimaryFactorArray()[index];
                idx++;
            }
        }
        while (idx > 1 && Math.abs(floatVals[idx - 1] - floatVals[0]) < 0.001F && Math.abs(floatVals2[idx - 1] - floatVals2[0]) < 0.001F) {
            idx--;
        }
        return idx < 3 ? null : new PolygonContour(floatVals, floatVals2, idx, true);
    }

    private PolygonContour reversePolygon(PolygonContour polygonContour) {
        return new PolygonContour(ArraysKt.reversedArray(polygonContour.getFactorArray()), ArraysKt.reversedArray(polygonContour.getPrimaryFactorArray()), polygonContour.getCount(), true);
    }

    public static final boolean opReverseDifference(boolean flag, boolean flag2) {
        return flag2 && !flag;
    }

    private PolygonContour extractSingleConvexPolygon(NebulaPath nebulaPath, List list) {
        if (list.size() != 1) {
            return null;
        } else {
            PolygonContour polygonContour = (PolygonContour) list.get(0);
            if (polygonContour.getCount() < 3) {
                return null;
            } else if (nebulaPath.getPathOpConstants() == null && !this.isConvexPolygon(polygonContour)) {
                return null;
            } else {
                PolygonContour polygonContour2 = this.copyPolygon(polygonContour);
                if (polygonContour2 == null) {
                    return null;
                } else {
                    PolygonContour polygonContour3 = polygonContour2;
                    return this.signedPolygonArea(polygonContour3) < 0.0F ? this.reversePolygon(polygonContour3) : polygonContour3;
                }
            }
        }
    }

    public static final boolean opUnion(boolean flag, boolean flag2) {
        return flag || flag2;
    }

    private float signedPolygonArea(PolygonContour polygonContour) {
        double value = (double) polygonContour.getFactorArray()[0];
        double value2 = (double) polygonContour.getPrimaryFactorArray()[0];
        double value3 = 0.0;
        int idx = 0;
        for (int i = polygonContour.getCount(); idx < i; idx++) {
            int index = (idx + 1) % polygonContour.getCount();
            value3 += ((double) polygonContour.getFactorArray()[idx] - value) * ((double) polygonContour.getPrimaryFactorArray()[index] - value2) - ((double) polygonContour.getFactorArray()[index] - value) * ((double) polygonContour.getPrimaryFactorArray()[idx] - value2);
        }
        return (float) (value3 / 2.0);
    }

    private PolygonContour clipSubjectToConvex(PolygonContour polygonContour, PolygonContour polygonContour2) {
        float[] floatVals = null;
        float[] floatVals2 = null;
        int idx = 0;
        int count = polygonContour.getCount();
        double[] doubleVals;
        for (doubleVals = new double[count]; idx < count; idx++) {
            doubleVals[idx] = (double) polygonContour.getFactorArray()[idx];
        }
        double[] doubleVals2 = doubleVals;
        count = 0;
        int count2 = polygonContour.getCount();
        double[] doubleVals3;
        for (doubleVals3 = new double[count2]; count < count2; count++) {
            doubleVals3[count] = (double) polygonContour.getPrimaryFactorArray()[count];
        }
        double[] doubleVals4 = doubleVals3;
        count = 0;
        for (int i = polygonContour2.getCount(); count < i; count++) {
            if (doubleVals2.length == 0) {
                return null;
            }
            double value = (double) polygonContour2.getFactorArray()[count];
            double value2 = (double) polygonContour2.getPrimaryFactorArray()[count];
            double value3 = (double) polygonContour2.getFactorArray()[(count + 1) % polygonContour2.getCount()];
            double value4 = (double) polygonContour2.getPrimaryFactorArray()[(count + 1) % polygonContour2.getCount()];
            ArrayList list = new ArrayList(doubleVals2.length + 4);
            ArrayList list2 = new ArrayList(doubleVals4.length + 4);
            int index = 0;
            for (int j = doubleVals2.length; index < j; index++) {
                double value5 = doubleVals2[index];
                double value6 = doubleVals4[index];
                double value7 = doubleVals2[(index + 1) % doubleVals2.length];
                double value8 = doubleVals4[(index + 1) % doubleVals4.length];
                double value9 = (value3 - value) * (value6 - value2) - (value4 - value2) * (value5 - value);
                double value10 = (value3 - value) * (value8 - value2) - (value4 - value2) * (value7 - value);
                boolean flag = value9 >= 0.0;
                boolean matched = value10 >= 0.0;
                if (flag) {
                    list.add(value5);
                    list2.add(value6);
                }
                if (flag != matched) {
                    double value11 = value9 / (value9 - value10);
                    list.add(value5 + (value7 - value5) * value11);
                    list2.add(value6 + (value8 - value6) * value11);
                }
            }
            doubleVals2 = CollectionsKt.toDoubleArray(list);
            doubleVals4 = CollectionsKt.toDoubleArray(list2);
        }
        if (doubleVals2.length < 3) {
            return null;
        } else {
            count = 0;
            int length = doubleVals2.length;
            for (floatVals = new float[length]; count < length; count++) {
                floatVals[count] = (float) doubleVals2[count];
            }
            count = 0;
            int length2 = doubleVals4.length;
            for (floatVals2 = new float[length2]; count < length2; count++) {
                floatVals2[count] = (float) doubleVals4[count];
            }
            int length3 = doubleVals2.length;
            boolean matched2 = true;
            int index2 = length3;
            return new PolygonContour(floatVals, floatVals2, index2, matched2);
        }
    }

    public static final boolean opXor(boolean flag, boolean flag2) {
        return flag != flag2;
    }

    private NebulaPath buildPathFromContours(List list, int idx) {
        NebulaPath nebulaPath = new NebulaPath();
        for (float[] floatVals : ((Iterable<float[]>)(list))) {
            if (floatVals.length >= 6) {
                nebulaPath.moveTo(floatVals[0], floatVals[1]);
                int index = 1;
                for (int i = floatVals.length / 2; index < i; index++) {
                    nebulaPath.lineTo(floatVals[index * 2], floatVals[index * 2 + 1]);
                }
                nebulaPath.close();
            }
        }
        nebulaPath.setFillType_oQ8Xj4U(idx);
        return nebulaPath;
    }

    public static final boolean opIntersect(boolean flag, boolean flag2) {
        return flag && flag2;
    }

    private List clipAllToConvex(List list, PolygonContour polygonContour) {
        float amount = Math.abs(this.signedPolygonArea(polygonContour)) * 1.0E-6F;
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            PolygonContour polygonContour2 = (PolygonContour) item;
            PolygonContour polygonContour3 = INSTANCE.clipSubjectToConvex(polygonContour2, polygonContour);
            if (polygonContour3 != null) {
                PolygonContour polygonContour4 = polygonContour3;
                list2.add(polygonContour4);
            }
        }
        iterable = (List) list2;
        list2 = new ArrayList();
        for (Object item2 : iterable) {
            PolygonContour polygonContour5 = (PolygonContour) item2;
            if (Math.abs(INSTANCE.signedPolygonArea(polygonContour5)) > amount) {
                list2.add(item2);
            }
        }
        return (List) list2;
    }

    public final boolean performBooleanOp(NebulaPath nebulaPath, NebulaPath nebulaPath2, NebulaPath nebulaPath3, int idx) {
        List list = PathFlattener.flattenWithDefaults(PathFlattener.INSTANCE, nebulaPath2, 0.05F, null, 4, null);
        List list2 = PathFlattener.flattenWithDefaults(PathFlattener.INSTANCE, nebulaPath3, 0.05F, null, 4, null);
        if (ComposeGraphicsReflectBridge.PathOperation_equals_impl0(idx, ComposeGraphicsReflectBridge.PathOperation$Companion_getIntersect_b3I0S0c(PathOperation.Companion))) {
            Pair pair = this.tryConvexClipFastPath(nebulaPath2, list, nebulaPath3, list2);
            if (pair != null) {
                List list3 = (List) pair.component1();
                int index = ComposeGraphicsReflectBridge.PathFillType_unbox_impl((PathFillType) pair.component2());
                Iterable iterable = list3;
                Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    PolygonContour polygonContour = (PolygonContour) item;
                    int index2 = 0;
                    int index3 = polygonContour.getCount() * 2;
                    float[] floatVals;
                    for (floatVals = new float[index3]; index2 < index3; index2++) {
                        floatVals[index2] = index2 % 2 == 0 ? polygonContour.getFactorArray()[index2 / 2] : polygonContour.getPrimaryFactorArray()[index2 / 2];
                    }
                    list4.add(floatVals);
                }
                List list5 = (List) list4;
                nebulaPath.setNebulaPath(INSTANCE.buildPathFromContours(list5, index));
                return true;
            }
        }
        Function2 block = ComposeGraphicsReflectBridge.PathOperation_equals_impl0(idx, ComposeGraphicsReflectBridge.PathOperation$Companion_getUnion_b3I0S0c(PathOperation.Companion)) ? ((kotlin.jvm.functions.Function2) (boolVal, boolVal2) -> PathBooleanOps.opUnion(((java.lang.Boolean) boolVal).booleanValue(), ((java.lang.Boolean) boolVal2).booleanValue())) : (ComposeGraphicsReflectBridge.PathOperation_equals_impl0(idx, ComposeGraphicsReflectBridge.PathOperation$Companion_getIntersect_b3I0S0c(PathOperation.Companion)) ? ((kotlin.jvm.functions.Function2) (boolVal, boolVal2) -> PathBooleanOps.opIntersect(((java.lang.Boolean) boolVal).booleanValue(), ((java.lang.Boolean) boolVal2).booleanValue())) : (ComposeGraphicsReflectBridge.PathOperation_equals_impl0(idx, ComposeGraphicsReflectBridge.PathOperation$Companion_getXor_b3I0S0c(PathOperation.Companion)) ? ((kotlin.jvm.functions.Function2) (boolVal, boolVal2) -> PathBooleanOps.opXor(((java.lang.Boolean) boolVal).booleanValue(), ((java.lang.Boolean) boolVal2).booleanValue())) : (ComposeGraphicsReflectBridge.PathOperation_equals_impl0(idx, ComposeGraphicsReflectBridge.PathOperation$Companion_getDifference_b3I0S0c(PathOperation.Companion)) ? ((kotlin.jvm.functions.Function2) (boolVal, boolVal2) -> PathBooleanOps.opDifference(((java.lang.Boolean) boolVal).booleanValue(), ((java.lang.Boolean) boolVal2).booleanValue())) : ((kotlin.jvm.functions.Function2) (boolVal, boolVal2) -> PathBooleanOps.opReverseDifference(((java.lang.Boolean) boolVal).booleanValue(), ((java.lang.Boolean) boolVal2).booleanValue())))));
        List list6 = new PathBooleanOps.PlanarArrangement(list, ComposeGraphicsReflectBridge.PathFillType_equals_impl0(nebulaPath2.getFillType_Rg_k1Os(), ComposeGraphicsReflectBridge.PathFillType$Companion_getEvenOdd_Rg_k1Os(PathFillType.Companion)), list2, ComposeGraphicsReflectBridge.PathFillType_equals_impl0(nebulaPath3.getFillType_Rg_k1Os(), ComposeGraphicsReflectBridge.PathFillType$Companion_getEvenOdd_Rg_k1Os(PathFillType.Companion))).extractBooleanContours(block);
        nebulaPath.setNebulaPath(this.buildPathFromContours(list6, ComposeGraphicsReflectBridge.PathFillType$Companion_getNonZero_Rg_k1Os(PathFillType.Companion)));
        return true;
    }

    public static final class PlanarArrangement {

        public final boolean firstEvenOdd;

        public final boolean secondEvenOdd;

        public double[] startXs;

        public double[] startYs;

        public double[] endXs;

        public double[] endYs;

        public int[] pathIds;

        public int segmentCount;

        public final HashMap splitParams;

        private int computeWindingCrossX(PathBooleanOps.PlanarArrangement.DirectedEdge directedEdge, double doubleVal, double doubleVal2) {
            if (directedEdge.getStartX() <= doubleVal == directedEdge.getEndX() <= doubleVal) {
                return 0;
            } else {
                double value = directedEdge.getStartY() + (doubleVal - directedEdge.getStartX()) * (directedEdge.getEndY() - directedEdge.getStartY()) / (directedEdge.getEndX() - directedEdge.getStartX());
                if (value <= doubleVal2) {
                    return 0;
                } else {
                    return directedEdge.getEndX() < directedEdge.getStartX() ? 1 : -1;
                }
            }
        }

        private static final void accumulateDirectedEdge(LinkedHashMap map, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, int idx) {
            if (doubleVal != doubleVal3 || doubleVal2 != doubleVal4) {
                boolean flag = doubleVal < doubleVal3 || doubleVal == doubleVal3 && doubleVal2 < doubleVal4;
                PathBooleanOps.PlanarArrangement.PieceKey pieceKey = flag ? new PathBooleanOps.PlanarArrangement.PieceKey(doubleVal, doubleVal2, doubleVal3, doubleVal4) : new PathBooleanOps.PlanarArrangement.PieceKey(doubleVal3, doubleVal4, doubleVal, doubleVal2);
                Map map2 = map;
                Object obj = map2.get(pieceKey);
                Object item;
                if (obj == null) {
                    PathBooleanOps.PlanarArrangement.DirectedEdge directedEdge = new PathBooleanOps.PlanarArrangement.DirectedEdge(pieceKey.getAx(), pieceKey.getAy(), pieceKey.getBx(), pieceKey.getBy());
                    map2.put(pieceKey, directedEdge);
                    item = directedEdge;
                } else {
                    item = obj;
                }
                PathBooleanOps.PlanarArrangement.DirectedEdge directedEdge2 = (PathBooleanOps.PlanarArrangement.DirectedEdge) item;
                int index = flag ? 1 : -1;
                if (idx == 0) {
                    directedEdge2.setFirstWindingDelta(directedEdge2.getFirstWindingDelta() + index);
                } else {
                    directedEdge2.setSecondWindingDelta(directedEdge2.getSecondWindingDelta() + index);
                }
            }
        }

        public static final double[] getEndYs(PathBooleanOps.PlanarArrangement planarArrangement) {
            return planarArrangement.endYs;
        }

        private List splitSegmentsIntoEdges() {
            LinkedHashMap map = new LinkedHashMap();
            int idx = 0;
            for (int i = this.segmentCount; idx < i; idx++) {
                ArrayList list = (ArrayList) this.splitParams.get(idx);
                if (list == null) {
                    accumulateDirectedEdge(map, this.startXs[idx], this.startYs[idx], this.endXs[idx], this.endYs[idx], this.pathIds[idx]);
                } else {
                    List list2 = list;
                    if (list2.size() > 1) {
                        CollectionsKt.sortWith(list2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         double[] cmpDoubleVals = (double[])_cmpA1;
         Comparable cmpComparable = cmpDoubleVals[0];
         cmpDoubleVals = (double[])_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpDoubleVals[0]);
      }));
                    }
                    double value = this.startXs[idx];
                    double value2 = this.startYs[idx];
                    for (double[] doubleVals : ((Iterable<double[]>)(list))) {
                        accumulateDirectedEdge(map, value, value2, doubleVals[1], doubleVals[2], this.pathIds[idx]);
                        value = doubleVals[1];
                        value2 = doubleVals[2];
                    }
                    accumulateDirectedEdge(map, value, value2, this.endXs[idx], this.endYs[idx], this.pathIds[idx]);
                }
            }
            Iterable values = map.values();
            Collection list3 = new ArrayList();
            for (Object item : values) {
                PathBooleanOps.PlanarArrangement.DirectedEdge directedEdge = (PathBooleanOps.PlanarArrangement.DirectedEdge) item;
                if (directedEdge.getFirstWindingDelta() != 0 || directedEdge.getSecondWindingDelta() != 0) {
                    list3.add(item);
                }
            }
            return (List) list3;
        }

        private void intersectSegmentPair(int idx, int index) {
            double value = this.startXs[idx];
            double value2 = this.startYs[idx];
            double value3 = this.endXs[idx] - value;
            double value4 = this.endYs[idx] - value2;
            double value5 = this.startXs[index];
            double value6 = this.startYs[index];
            double value7 = this.endXs[index] - value5;
            double value8 = this.endYs[index] - value6;
            double value9 = Math.sqrt(value3 * value3 + value4 * value4);
            double value10 = Math.sqrt(value7 * value7 + value8 * value8);
            double value11 = value3 * value8 - value4 * value7;
            double value12 = value5 - value;
            double value13 = value6 - value2;
            double value14 = 0.5;
            if (!(Math.abs(value11) > 1.0E-9 * value9 * value10)) {
                if (!(Math.abs(value12 * value4 - value13 * value3) / value9 > value14)) {
                    for (int i = 0; i < 2; i++) {
                        double value15 = i == 0 ? value5 : this.endXs[index];
                        double value16 = i == 0 ? value6 : this.endYs[index];
                        double value17 = ((value15 - value) * value3 + (value16 - value2) * value4) / (value9 * value9);
                        if (value17 * value9 > value14 && ((double) 1 - value17) * value9 > value14) {
                            this.recordSplitPoint(idx, value17, value15, value16);
                        }
                        double value18 = i == 0 ? value : this.endXs[idx];
                        double value19 = i == 0 ? value2 : this.endYs[idx];
                        double value20 = ((value18 - value5) * value7 + (value19 - value6) * value8) / (value10 * value10);
                        if (value20 * value10 > value14 && ((double) 1 - value20) * value10 > value14) {
                            this.recordSplitPoint(index, value20, value18, value19);
                        }
                    }
                }
            } else {
                double value21 = (value12 * value8 - value13 * value7) / value11;
                double value22 = (value12 * value4 - value13 * value3) / value11;
                double value23 = value14 / value9;
                double value24 = value14 / value10;
                if (!(value21 < -value23) && !(value21 > (double) 1 + value23) && !(value22 < -value24) && !(value22 > (double) 1 + value24)) {
                    boolean flag = value21 <= value23 || value21 >= (double) 1 - value23;
                    boolean matched = value22 <= value24 || value22 >= (double) 1 - value24;
                    double value25 = 0.0;
                    double value26 = 0.0;
                    if (matched) {
                        value25 = value22 < 0.5 ? value5 : this.endXs[index];
                        value26 = value22 < 0.5 ? value6 : this.endYs[index];
                    } else if (flag) {
                        value25 = value21 < 0.5 ? value : this.endXs[idx];
                        value26 = value21 < 0.5 ? value2 : this.endYs[idx];
                    } else {
                        value25 = (double) Math.round(value + value3 * value21);
                        value26 = (double) Math.round(value2 + value4 * value21);
                    }
                    if (!flag) {
                        this.recordSplitPoint(idx, value21, value25, value26);
                    }
                    if (!matched) {
                        this.recordSplitPoint(index, value22, value25, value26);
                    }
                }
            }
        }

        private void recordSplitPoint(int idx, double doubleVal, double doubleVal2, double doubleVal3) {
            Map splitParams2 = this.splitParams;
            Integer intVal = idx;
            Object obj = splitParams2.get(intVal);
            Object item;
            if (obj == null) {
                ArrayList list = new ArrayList();
                splitParams2.put(intVal, list);
                item = list;
            } else {
                item = obj;
            }
            Collection collection = (Collection) item;
            double[] doubleVals = new double[] { doubleVal, doubleVal2, doubleVal3 };
            collection.add(doubleVals);
        }

        public static final double[] getStartYs(PathBooleanOps.PlanarArrangement planarArrangement) {
            return planarArrangement.startYs;
        }

        public final List extractBooleanContours(Function2 block) {
            this.findAllIntersections();
            List list = this.splitSegmentsIntoEdges();
            HashMap map = new HashMap();
            ArrayList list2 = new ArrayList();
            ArrayList list3 = new ArrayList();
            ArrayList list4 = new ArrayList();
            ArrayList list5 = new ArrayList();
            for (PathBooleanOps.PlanarArrangement.DirectedEdge directedEdge : ((Iterable<PathBooleanOps.PlanarArrangement.DirectedEdge>)(list))) {
                double value = directedEdge.getEndX() - directedEdge.getStartX();
                double value2 = directedEdge.getEndY() - directedEdge.getStartY();
                double value3 = (directedEdge.getStartX() + directedEdge.getEndX()) / (double) 2;
                double value4 = (directedEdge.getStartY() + directedEdge.getEndY()) / (double) 2;
                boolean flag = Math.abs(value2) >= Math.abs(value);
                int idx = 0;
                int index = 0;
                for (PathBooleanOps.PlanarArrangement.DirectedEdge directedEdge2 : ((Iterable<PathBooleanOps.PlanarArrangement.DirectedEdge>)(list))) {
                    if (directedEdge2 != directedEdge) {
                        int index2 = flag ? this.computeWindingCrossY(directedEdge2, value3, value4) : this.computeWindingCrossX(directedEdge2, value3, value4);
                        if (index2 != 0) {
                            idx += index2 * directedEdge2.getFirstWindingDelta();
                            index += index2 * directedEdge2.getSecondWindingDelta();
                        }
                    }
                }
                int index3 = flag ? (value2 > 0.0 ? 1 : -1) : (value < 0.0 ? 1 : -1);
                int index4 = idx + index3 * directedEdge.getFirstWindingDelta();
                int index5 = index + index3 * directedEdge.getSecondWindingDelta();
                boolean matched = (Boolean) block.invoke(this.isInsideByFillRule(idx, this.firstEvenOdd), this.isInsideByFillRule(index, this.secondEvenOdd));
                boolean matched2 = (Boolean) block.invoke(this.isInsideByFillRule(index4, this.firstEvenOdd), this.isInsideByFillRule(index5, this.secondEvenOdd));
                if (matched != matched2) {
                    boolean matched3 = flag ? matched == value2 > 0.0 : matched == value < 0.0;
                    int count = list2.size();
                    if (matched3) {
                        list2.add(directedEdge.getEndX());
                        list3.add(directedEdge.getEndY());
                        list4.add(directedEdge.getStartX());
                        list5.add(directedEdge.getStartY());
                    } else {
                        list2.add(directedEdge.getStartX());
                        list3.add(directedEdge.getStartY());
                        list4.add(directedEdge.getEndX());
                        list5.add(directedEdge.getEndY());
                    }
                    Map map2 = map;
                    Long val = this.packVertexKey(((Number) list2.get(count)).doubleValue(), ((Number) list3.get(count)).doubleValue());
                    Object obj = map2.get(val);
                    Object item2;
                    if (obj == null) {
                        ArrayList list6 = new ArrayList();
                        map2.put(val, list6);
                        item2 = list6;
                    } else {
                        item2 = obj;
                    }
                    Collection collection = (Collection) item2;
                    Integer intVal = count;
                    collection.add(intVal);
                }
            }
            boolean[] flags = new boolean[list2.size()];
            ArrayList list7 = new ArrayList();
            int index6 = 0;
            for (int i = list2.size(); index6 < i; index6++) {
                if (!flags[index6]) {
                    ArrayList list8 = new ArrayList();
                    ArrayList list9 = new ArrayList();
                    int index7 = index6;
                    long val2 = this.packVertexKey(((Number) list2.get(index6)).doubleValue(), ((Number) list3.get(index6)).doubleValue());
                    while (true) {
                        flags[index7] = true;
                        list8.add(list2.get(index7));
                        list9.add(list3.get(index7));
                        long val3 = this.packVertexKey(((Number) list4.get(index7)).doubleValue(), ((Number) list5.get(index7)).doubleValue());
                        if (val3 == val2) {
                            break;
                        }
                        Object list10 = map.get(val3);
                        if (list10 != null) {
                            Iterable iterable = ((ArrayList) list10);
                            label108: {
                                for (Object item : iterable) {
                                    int index8 = ((Number) item).intValue();
                                    if (!flags[index8]) {
                                        list10 = item;
                                        break label108;
                                    }
                                }
                                list10 = null;
                            }
                            Object intVal2 = (list10);
                            if ((java.lang.Integer)(list10) != null) {
                                index7 = ((Integer) intVal2);
                                continue;
                            }
                        }
                        break;
                    }
                    float[] floatVals = this.simplifyContourRing(list8, list9);
                    if (floatVals != null) {
                        float[] floatVals2 = floatVals;
                        list7.add(floatVals2);
                    }
                }
            }
            return list7;
        }

        private float[] simplifyContourRing(ArrayList list, ArrayList list2) {
            int count = list.size();
            boolean flag = true;
            while (flag && count >= 3) {
                flag = false;
                int idx = 0;
                while (idx < count && count >= 3) {
                    int index = (idx - 1 + count) % count;
                    int index2 = (idx + 1) % count;
                    double value = ((Number) list.get(idx)).doubleValue() - ((Number) list.get(index)).doubleValue();
                    double value2 = ((Number) list2.get(idx)).doubleValue() - ((Number) list2.get(index)).doubleValue();
                    double value3 = ((Number) list.get(index2)).doubleValue() - ((Number) list.get(idx)).doubleValue();
                    double value4 = ((Number) list2.get(index2)).doubleValue() - ((Number) list2.get(idx)).doubleValue();
                    double value5 = value * value4 - value2 * value3;
                    double value6 = value * value3 + value2 * value4;
                    if (Math.abs(value5) <= 0.5 * Math.sqrt(value * value + value2 * value2 + value3 * value3 + value4 * value4) && value6 > 0.0) {
                        list.remove(idx);
                        list2.remove(idx);
                        count--;
                        flag = true;
                    } else {
                        idx++;
                    }
                }
            }
            if (count < 3) {
                return null;
            } else {
                int index3 = 0;
                int index4 = count * 2;
                float[] floatVals;
                for (floatVals = new float[index4]; index3 < index4; index3++) {
                    floatVals[index3] = (float) (index3 % 2 == 0 ? (Double) list.get(index3 / 2) : (Double) list2.get(index3 / 2) / 65536.0);
                }
                return floatVals;
            }
        }

        private boolean isInsideByFillRule(int idx, boolean flag) {
            return flag ? (idx & 1) != 0 : idx != 0;
        }

        private long packVertexKey(double doubleVal, double doubleVal2) {
            return (long) doubleVal << 32 ^ (long) doubleVal2 & 4294967295L;
        }

        private void addPolygons(List list, int idx) {
            for (PolygonContour polygonContour : ((Iterable<PolygonContour>)(list))) {
                if (polygonContour.getCount() >= 2) {
                    int index = 0;
                    for (int i = polygonContour.getCount(); index < i; index++) {
                        int index2 = (index + 1) % polygonContour.getCount();
                        this.appendSegment(this.snapCoordinate(polygonContour.getFactorArray()[index]), this.snapCoordinate(polygonContour.getPrimaryFactorArray()[index]), this.snapCoordinate(polygonContour.getFactorArray()[index2]), this.snapCoordinate(polygonContour.getPrimaryFactorArray()[index2]), idx);
                    }
                }
            }
        }

        private void appendSegment(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, int idx) {
            if (doubleVal != doubleVal3 || doubleVal2 != doubleVal4) {
                if (this.segmentCount == this.startXs.length) {
                    int index = this.segmentCount * 2;
                    this.startXs = Arrays.copyOf(this.startXs, index);
                    this.startYs = Arrays.copyOf(this.startYs, index);
                    this.endXs = Arrays.copyOf(this.endXs, index);
                    this.endYs = Arrays.copyOf(this.endYs, index);
                    this.pathIds = Arrays.copyOf(this.pathIds, index);
                }
                this.startXs[this.segmentCount] = doubleVal;
                this.startYs[this.segmentCount] = doubleVal2;
                this.endXs[this.segmentCount] = doubleVal3;
                this.endYs[this.segmentCount] = doubleVal4;
                this.pathIds[this.segmentCount] = idx;
                int index2 = this.segmentCount++;
            }
        }

        private void findAllIntersections() {
            Iterable iterable = RangesKt.until(0, this.segmentCount);
            List list = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (first, second) -> PlanarArrangement.compareEdgeAngleEntries(this, first, second)));
            int idx = 0;
            for (int i = list.size(); idx < i; idx++) {
                int index = ((Number) list.get(idx)).intValue();
                double value = Math.max(this.startYs[index], this.endYs[index]);
                double value2 = Math.min(this.startXs[index], this.endXs[index]);
                double value3 = Math.max(this.startXs[index], this.endXs[index]);
                int index2 = idx + 1;
                for (int j = list.size(); index2 < j; index2++) {
                    int index3 = ((Number) list.get(index2)).intValue();
                    if (Math.min(this.startYs[index3], this.endYs[index3]) > value) {
                        break;
                    }
                    if (!(Math.max(this.startXs[index3], this.endXs[index3]) < value2) && !(Math.min(this.startXs[index3], this.endXs[index3]) > value3)) {
                        this.intersectSegmentPair(index, index3);
                    }
                }
            }
        }

        public PlanarArrangement(List list, boolean firstEvenOdd2, List list2, boolean secondEvenOdd2) {
            this.firstEvenOdd = firstEvenOdd2;
            this.secondEvenOdd = secondEvenOdd2;
            this.startXs = new double[64];
            this.startYs = new double[64];
            this.endXs = new double[64];
            this.endYs = new double[64];
            this.pathIds = new int[64];
            this.addPolygons(list, 0);
            this.addPolygons(list2, 1);
            this.splitParams = new HashMap();
        }

        private double snapCoordinate(float floatVal) {
            return (double) MathKt.roundToLong((double) floatVal * 65536.0);
        }

        private int computeWindingCrossY(PathBooleanOps.PlanarArrangement.DirectedEdge directedEdge, double doubleVal, double doubleVal2) {
            if (directedEdge.getStartY() <= doubleVal2 == directedEdge.getEndY() <= doubleVal2) {
                return 0;
            } else {
                double value = directedEdge.getStartX() + (doubleVal2 - directedEdge.getStartY()) * (directedEdge.getEndX() - directedEdge.getStartX()) / (directedEdge.getEndY() - directedEdge.getStartY());
                if (value <= doubleVal) {
                    return 0;
                } else {
                    return directedEdge.getEndY() > directedEdge.getStartY() ? 1 : -1;
                }
            }
        }

        public static final class DirectedEdge {

            public final double startX;

            public final double startY;

            public final double endX;

            public final double endY;

            public int firstWindingDelta;

            public int secondWindingDelta;

            public final double getEndY() {
                return this.endY;
            }

            public final double getEndX() {
                return this.endX;
            }

            public final int getFirstWindingDelta() {
                return this.firstWindingDelta;
            }

            public final int getSecondWindingDelta() {
                return this.secondWindingDelta;
            }

            public final double getStartX() {
                return this.startX;
            }

            public DirectedEdge(double startX2, double startY2, double endX2, double endY2) {
                this.startX = startX2;
                this.startY = startY2;
                this.endX = endX2;
                this.endY = endY2;
            }

            public final void setSecondWindingDelta(int secondWindingDelta2) {
                this.secondWindingDelta = secondWindingDelta2;
            }

            public final double getStartY() {
                return this.startY;
            }

            public final void setFirstWindingDelta(int firstWindingDelta2) {
                this.firstWindingDelta = firstWindingDelta2;
            }
        }

        public static final class PieceKey {

            public final double ax;

            public final double ay;

            public final double bx;

            public final double by;

            public final double getAy() {
                return this.ay;
            }

            public final double getBx() {
                return this.bx;
            }

            public final double getAx() {
                return this.ax;
            }

            public PieceKey(double ax2, double ay2, double bx2, double by2) {
                this.ax = ax2;
                this.ay = ay2;
                this.bx = bx2;
                this.by = by2;
            }

            @Override
            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                } else if (!(other instanceof PathBooleanOps.PlanarArrangement.PieceKey)) {
                    return false;
                } else {
                    PathBooleanOps.PlanarArrangement.PieceKey pieceKey = (PathBooleanOps.PlanarArrangement.PieceKey) other;
                    if (Double.compare(this.ax, pieceKey.ax) != 0) {
                        return false;
                    } else if (Double.compare(this.ay, pieceKey.ay) != 0) {
                        return false;
                    } else {
                        return !(Double.compare(this.bx, pieceKey.bx) != 0) && (Double.compare(this.by, pieceKey.by) == 0);
                    }
                }
            }

            @Override
            public String toString() {
                double by2 = this.by;
                double bx2 = this.bx;
                double ay2 = this.ay;
                double ax2 = this.ax;
                return "PieceKey(ax=" + ax2 + ", ay=" + ay2 + ", bx=" + bx2 + ", by=" + by2 + ")";
            }

            @Override
            public int hashCode() {
                int idx = Double.hashCode(this.ax);
                idx = idx * 31 + Double.hashCode(this.ay);
                idx = idx * 31 + Double.hashCode(this.bx);
                return idx * 31 + Double.hashCode(this.by);
            }

            public final double getBy() {
                return this.by;
            }
        }

   public static int compareEdgeAngleEntries(PathBooleanOps.PlanarArrangement capTarget, Object obj, Object obj2) {
      int idx = ((Number) obj).intValue();
                Comparable comparable = Math.min(PathBooleanOps.PlanarArrangement.getStartYs(capTarget)[idx], PathBooleanOps.PlanarArrangement.getEndYs(capTarget)[idx]);
                idx = ((Number) obj2).intValue();
                Comparable comparable2 = comparable;
                return ComparisonsKt.compareValues(comparable2, Math.min(PathBooleanOps.PlanarArrangement.getStartYs(capTarget)[idx], PathBooleanOps.PlanarArrangement.getEndYs(capTarget)[idx]));
   }
    }

}
