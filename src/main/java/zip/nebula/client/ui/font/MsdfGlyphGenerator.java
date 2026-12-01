package zip.nebula.client.ui.font;

import java.awt.Shape;
import java.awt.geom.PathIterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;

public final class MsdfGlyphGenerator {
   public static final MsdfGlyphGenerator INSTANCE = new MsdfGlyphGenerator();

   private void distanceToQuadratic(MsdfGlyphGenerator.EdgeSegment edgeSegment, double doubleVal, double doubleVal2, MsdfGlyphGenerator.SignedDistance signedDistance) {
      double value = edgeSegment.getXCoords()[0] - doubleVal;
      double value2 = edgeSegment.getYCoords()[0] - doubleVal2;
      double value3 = edgeSegment.getXCoords()[1] - edgeSegment.getXCoords()[0];
      double value4 = edgeSegment.getYCoords()[1] - edgeSegment.getYCoords()[0];
      double value5 = edgeSegment.getXCoords()[2] - edgeSegment.getXCoords()[1] - value3;
      double value6 = edgeSegment.getYCoords()[2] - edgeSegment.getYCoords()[1] - value4;
      double value7 = value5 * value5 + value6 * value6;
      double value8 = (double)3 * (value3 * value5 + value4 * value6);
      double value9 = (double)2 * (value3 * value3 + value4 * value4) + value * value5 + value2 * value6;
      double value10 = value * value3 + value2 * value4;
      double[] doubleVals = new double[3];
      int idx = this.solveCubic(doubleVals, value7, value8, value9, value10);
      double[] endpointTangent = edgeSegment.getEndpointTangent(false);
      double value11 = this.nonZeroSign(this.crossProduct(endpointTangent[0], endpointTangent[1], value, value2)) * this.vectorLength(value, value2);
      double value12 = -(value * endpointTangent[0] + value2 * endpointTangent[1]) / (endpointTangent[0] * endpointTangent[0] + endpointTangent[1] * endpointTangent[1]);
      endpointTangent = edgeSegment.getEndpointTangent(true);
      double value13 = edgeSegment.getXCoords()[2] - doubleVal;
      double value14 = edgeSegment.getYCoords()[2] - doubleVal2;
      double value15 = this.vectorLength(value13, value14);
      if (value15 < Math.abs(value11)) {
         value11 = this.nonZeroSign(this.crossProduct(endpointTangent[0], endpointTangent[1], value13, value14)) * value15;
         value12 = ((doubleVal - edgeSegment.getXCoords()[1]) * endpointTangent[0] + (doubleVal2 - edgeSegment.getYCoords()[1]) * endpointTangent[1]) / (endpointTangent[0] * endpointTangent[0] + endpointTangent[1] * endpointTangent[1]);
      }

      for (int i = 0; i < idx; i++) {
         double value16 = doubleVals[i];
         if (value16 > 0.0 && value16 < 1.0) {
            double value17 = value + (double)2 * value16 * value3 + value16 * value16 * value5;
            double value18 = value2 + (double)2 * value16 * value4 + value16 * value16 * value6;
            double value19 = this.vectorLength(value17, value18);
            if (value19 <= Math.abs(value11)) {
               value11 = this.nonZeroSign(this.crossProduct(value3 + value16 * value5, value4 + value16 * value6, value17, value18)) * value19;
               value12 = value16;
            }
         }
      }

      this.populateSignedDistance(edgeSegment, value11, value12, doubleVal, doubleVal2, signedDistance);
   }

   public final byte[] generateMsdfBitmap(Shape shape, int idx, int offset, double doubleVal, double doubleVal2, double doubleVal3) {
      List list = CollectionsKt.toMutableList(this.extractContours(shape));
      this.assignEdgeColors(list, 3.0);
      List list2 = CollectionsKt.flatten(list);
      byte[] byteVals = new byte[idx * offset * 4];
      MsdfGlyphGenerator.SignedDistance signedDistance = new MsdfGlyphGenerator.SignedDistance(0.0, 0.0, 0.0, 7, null);
      MsdfGlyphGenerator.SignedDistance signedDistance2 = new MsdfGlyphGenerator.SignedDistance(0.0, 0.0, 0.0, 7, null);
      MsdfGlyphGenerator.SignedDistance signedDistance3 = new MsdfGlyphGenerator.SignedDistance(0.0, 0.0, 0.0, 7, null);
      MsdfGlyphGenerator.SignedDistance signedDistance4 = new MsdfGlyphGenerator.SignedDistance(0.0, 0.0, 0.0, 7, null);
      MsdfGlyphGenerator.SignedDistance signedDistance5 = new MsdfGlyphGenerator.SignedDistance(0.0, 0.0, 0.0, 7, null);
      MsdfGlyphGenerator.EdgeSegment edgeSegment = null;
      MsdfGlyphGenerator.EdgeSegment edgeSegment2 = null;
      MsdfGlyphGenerator.EdgeSegment edgeSegment3 = null;
      double[] doubleVals = new double[idx * offset * 3];
      double[] doubleVals2 = new double[idx * offset];
      int index = 0;
      int index2 = 0;

      for (int i = 0; i < offset; i++) {
         for (int j = 0; j < idx; j++) {
            double value = doubleVal + (double)j + 0.5;
            double value2 = doubleVal2 + (double)i + 0.5;
            signedDistance2.setDistance(-Double.MAX_VALUE);
            signedDistance3.setDistance(-Double.MAX_VALUE);
            signedDistance4.setDistance(-Double.MAX_VALUE);
            signedDistance5.setDistance(-Double.MAX_VALUE);
            signedDistance2.setOrthogonality(1.0);
            signedDistance3.setOrthogonality(1.0);
            signedDistance4.setOrthogonality(1.0);
            signedDistance5.setOrthogonality(1.0);

            for (MsdfGlyphGenerator.EdgeSegment edgeSegment4 : ((Iterable<MsdfGlyphGenerator.EdgeSegment>)(list2))) {
               this.distanceToEdge(edgeSegment4, value, value2, signedDistance);
               if (signedDistance.isCloserThan(signedDistance5)) {
                  signedDistance5.copyFrom(signedDistance);
               }

               if ((edgeSegment4.getColorMask() & 1) != 0 && signedDistance.isCloserThan(signedDistance2)) {
                  signedDistance2.copyFrom(signedDistance);
                  edgeSegment = edgeSegment4;
               }

               if ((edgeSegment4.getColorMask() & 2) != 0 && signedDistance.isCloserThan(signedDistance3)) {
                  signedDistance3.copyFrom(signedDistance);
                  edgeSegment2 = edgeSegment4;
               }

               if ((edgeSegment4.getColorMask() & 4) != 0 && signedDistance.isCloserThan(signedDistance4)) {
                  signedDistance4.copyFrom(signedDistance);
                  edgeSegment3 = edgeSegment4;
               }
            }

            if (edgeSegment != null) {
               INSTANCE.convertToPseudoDistance(edgeSegment, signedDistance2, value, value2);
            }

            if (edgeSegment2 != null) {
               INSTANCE.convertToPseudoDistance(edgeSegment2, signedDistance3, value, value2);
            }

            if (edgeSegment3 != null) {
               INSTANCE.convertToPseudoDistance(edgeSegment3, signedDistance4, value, value2);
            }

            int index3 = i * idx + j;
            doubleVals[index3 * 3] = signedDistance2.getDistance();
            doubleVals[index3 * 3 + 1] = signedDistance3.getDistance();
            doubleVals[index3 * 3 + 2] = signedDistance4.getDistance();
            boolean flag = shape.contains(value, value2);
            double value3 = Math.abs(signedDistance5.getDistance()) * (double)(flag ? 1 : -1);
            doubleVals2[index3] = value3;
            double value4 = this.medianOfThree(signedDistance2.getDistance(), signedDistance3.getDistance(), signedDistance4.getDistance());
            if (value4 != 0.0 && value3 != 0.0) {
               if (Math.signum(value4) == Math.signum(value3)) {
                  index++;
               } else {
                  index2++;
               }
            }
         }
      }

      boolean matched = index2 > index;
      int index4 = 0;

      for (int k = idx * offset; index4 < k; index4++) {
         double value5 = doubleVals[index4 * 3];
         double value6 = doubleVals[index4 * 3 + 1];
         double value7 = doubleVals[index4 * 3 + 2];
         if (matched) {
            value5 = -value5;
            value6 = -value6;
            value7 = -value7;
         }

         double value8 = doubleVals2[index4];
         double value9 = this.medianOfThree(value5, value6, value7);
         if (Math.signum(value9) != Math.signum(value8) && Math.abs(value8) > 1.0E-9) {
            value5 = value8;
            value6 = value8;
            value7 = value8;
         }

         byteVals[index4 * 4] = this.encodeDistanceByte(value5, doubleVal3);
         byteVals[index4 * 4 + 1] = this.encodeDistanceByte(value6, doubleVal3);
         byteVals[index4 * 4 + 2] = this.encodeDistanceByte(value7, doubleVal3);
         byteVals[index4 * 4 + 3] = this.encodeDistanceByte(value8, doubleVal3);
      }

      return byteVals;
   }

   private static final void closeContour(ObjectRef objectRef, DoubleRef doubleRef, DoubleRef doubleRef2, DoubleRef doubleRef3, DoubleRef doubleRef4, ArrayList list) {
      if ((List)objectRef.element != null) {
         List element = ((List)objectRef.element);
         if (doubleRef.element != doubleRef2.element || doubleRef3.element != doubleRef4.element) {
            Collection collection = element;
            double[] doubleVals = new double[]{doubleRef.element, doubleRef2.element};
            double[] doubleVals2 = new double[]{doubleRef3.element, doubleRef4.element};
            collection.add(new MsdfGlyphGenerator.EdgeSegment(doubleVals, doubleVals2));
         }

         if (!element.isEmpty()) {
            list.add(element);
         }

         objectRef.element = null;
         doubleRef.element = doubleRef2.element;
         doubleRef3.element = doubleRef4.element;
      }
   }

   private int solveCubic(double[] doubleVals, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      if (doubleVal != 0.0) {
         double value = doubleVal2 / doubleVal;
         if (Math.abs(value) < 1000000.0) {
            return this.solveCubicNormed(doubleVals, value, doubleVal3 / doubleVal, doubleVal4 / doubleVal);
         }
      }

      return this.solveQuadratic(doubleVals, doubleVal2, doubleVal3, doubleVal4);
   }

   private double crossProduct(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      return doubleVal * doubleVal4 - doubleVal2 * doubleVal3;
   }

   private int switchEdgeColor(int idx, MsdfGlyphGenerator.ColorSeed colorSeed, int offset) {
      int index = idx & offset;
      switch (index) {
         case 1:
         case 2:
         case 4:
            return index ^ 7;
         case 3:
         default:
            switch (idx) {
               case 0:
               case 7:
                  int[] idxs = new int[]{6, 5, 3};
                  int index2 = idxs[(int)(colorSeed.getSeed() % (long)3)];
                  colorSeed.setSeed(colorSeed.getSeed() / (long)3);
                  return index2;
               default:
                  int index3 = idx << 1 + (int)(colorSeed.getSeed() & 1L);
                  colorSeed.setSeed(colorSeed.getSeed() >> 1);
                  return (index3 | index3 >> 3) & 7;
            }
      }
   }

   private int solveQuadratic(double[] doubleVals, double doubleVal, double doubleVal2, double doubleVal3) {
      if (doubleVal != 0.0 && !(Math.abs(doubleVal2) > 1.0E12 * Math.abs(doubleVal))) {
         double value = doubleVal2 * doubleVal2 - (double)4 * doubleVal * doubleVal3;
         if (value > 0.0) {
            value = Math.sqrt(value);
            doubleVals[0] = (-doubleVal2 + value) / ((double)2 * doubleVal);
            doubleVals[1] = (-doubleVal2 - value) / ((double)2 * doubleVal);
            return 2;
         } else if (value == 0.0) {
            doubleVals[0] = -doubleVal2 / ((double)2 * doubleVal);
            return 1;
         } else {
            return 0;
         }
      } else if (doubleVal2 == 0.0) {
         return doubleVal3 == 0.0 ? -1 : 0;
      } else {
         doubleVals[0] = -doubleVal3 / doubleVal2;
         return 1;
      }
   }

   private void distanceToLinear(MsdfGlyphGenerator.EdgeSegment edgeSegment, double doubleVal, double doubleVal2, MsdfGlyphGenerator.SignedDistance signedDistance) {
      double value = doubleVal - edgeSegment.getXCoords()[0];
      double value2 = doubleVal2 - edgeSegment.getYCoords()[0];
      double value3 = edgeSegment.getXCoords()[1] - edgeSegment.getXCoords()[0];
      double value4 = edgeSegment.getYCoords()[1] - edgeSegment.getYCoords()[0];
      double value5 = (value * value3 + value2 * value4) / (value3 * value3 + value4 * value4);
      int idx = value5 > 0.5 ? 1 : 0;
      double value6 = edgeSegment.getXCoords()[idx] - doubleVal;
      double value7 = edgeSegment.getYCoords()[idx] - doubleVal2;
      double value8 = this.vectorLength(value6, value7);
      signedDistance.setParameterT(value5);
      if (value5 > 0.0 && value5 < 1.0) {
         double value9 = this.vectorLength(value3, value4);
         double value10 = value4 / value9 * value + -value3 / value9 * value2;
         if (Math.abs(value10) < value8) {
            signedDistance.setDistance(value10);
            signedDistance.setOrthogonality(0.0);
            return;
         }
      }

      signedDistance.setDistance(this.nonZeroSign(this.crossProduct(value, value2, value3, value4)) * value8);
      double value11 = this.vectorLength(value3, value4);
      signedDistance.setOrthogonality(value8 == 0.0 ? 0.0 : Math.abs((value3 * value6 + value4 * value7) / (value11 * value8)));
   }

   private void distanceToEdge(MsdfGlyphGenerator.EdgeSegment edgeSegment, double doubleVal, double doubleVal2, MsdfGlyphGenerator.SignedDistance signedDistance) {
      switch (edgeSegment.getDegree()) {
         case 1:
            this.distanceToLinear(edgeSegment, doubleVal, doubleVal2, signedDistance);
            break;
         case 2:
            this.distanceToQuadratic(edgeSegment, doubleVal, doubleVal2, signedDistance);
            break;
         default:
            this.distanceToCubic(edgeSegment, doubleVal, doubleVal2, signedDistance);
      }
   }

   private byte encodeDistanceByte(double doubleVal, double doubleVal2) {
      double value = RangesKt.coerceIn(doubleVal / doubleVal2 + 0.5, 0.0, 1.0);
      return (byte)((int)(value * (double)255 + 0.5));
   }

   private void distanceToCubic(MsdfGlyphGenerator.EdgeSegment edgeSegment, double doubleVal, double doubleVal2, MsdfGlyphGenerator.SignedDistance signedDistance) {
      double value = edgeSegment.getXCoords()[0] - doubleVal;
      double value2 = edgeSegment.getYCoords()[0] - doubleVal2;
      double value3 = edgeSegment.getXCoords()[1] - edgeSegment.getXCoords()[0];
      double value4 = edgeSegment.getYCoords()[1] - edgeSegment.getYCoords()[0];
      double value5 = edgeSegment.getXCoords()[2] - edgeSegment.getXCoords()[1] - value3;
      double value6 = edgeSegment.getYCoords()[2] - edgeSegment.getYCoords()[1] - value4;
      double value7 = edgeSegment.getXCoords()[3] - edgeSegment.getXCoords()[2] - (edgeSegment.getXCoords()[2] - edgeSegment.getXCoords()[1]) - value5;
      double value8 = edgeSegment.getYCoords()[3] - edgeSegment.getYCoords()[2] - (edgeSegment.getYCoords()[2] - edgeSegment.getYCoords()[1]) - value6;
      double[] endpointTangent = edgeSegment.getEndpointTangent(false);
      double value9 = this.nonZeroSign(this.crossProduct(endpointTangent[0], endpointTangent[1], value, value2)) * this.vectorLength(value, value2);
      double value10 = -(value * endpointTangent[0] + value2 * endpointTangent[1]) / (endpointTangent[0] * endpointTangent[0] + endpointTangent[1] * endpointTangent[1]);
      endpointTangent = edgeSegment.getEndpointTangent(true);
      double value11 = edgeSegment.getXCoords()[3] - doubleVal;
      double value12 = edgeSegment.getYCoords()[3] - doubleVal2;
      double value13 = this.vectorLength(value11, value12);
      if (value13 < Math.abs(value9)) {
         value9 = this.nonZeroSign(this.crossProduct(endpointTangent[0], endpointTangent[1], value11, value12)) * value13;
         value10 = ((endpointTangent[0] - value11) * endpointTangent[0] + (endpointTangent[1] - value12) * endpointTangent[1]) / (endpointTangent[0] * endpointTangent[0] + endpointTangent[1] * endpointTangent[1]);
      }

      for (int i = 0; i < 5; i++) {
         double value14 = (double)i / (double)4;
         double value15 = value + (double)3 * value14 * value3 + (double)3 * value14 * value14 * value5 + value14 * value14 * value14 * value7;
         double value16 = value2 + (double)3 * value14 * value4 + (double)3 * value14 * value14 * value6 + value14 * value14 * value14 * value8;
         double value17 = (double)3 * value3 + (double)6 * value14 * value5 + (double)3 * value14 * value14 * value7;
         double value18 = (double)3 * value4 + (double)6 * value14 * value6 + (double)3 * value14 * value14 * value8;
         double value19 = (double)6 * value5 + (double)6 * value14 * value7;
         double value20 = (double)6 * value6 + (double)6 * value14 * value8;
         double value21 = value14 - (value15 * value17 + value16 * value18) / (value17 * value17 + value18 * value18 + value15 * value19 + value16 * value20);
         if (value21 > 0.0 && value21 < 1.0) {
            int idx = 4;

            do {
               value14 = value21;
               value15 = value + (double)3 * value21 * value3 + (double)3 * value21 * value21 * value5 + value21 * value21 * value21 * value7;
               value16 = value2 + (double)3 * value21 * value4 + (double)3 * value21 * value21 * value6 + value21 * value21 * value21 * value8;
               value17 = (double)3 * value3 + (double)6 * value21 * value5 + (double)3 * value21 * value21 * value7;
               value18 = (double)3 * value4 + (double)6 * value21 * value6 + (double)3 * value21 * value21 * value8;
               if (--idx == 0) {
                  break;
               }

               value19 = (double)6 * value5 + (double)6 * value21 * value7;
               value20 = (double)6 * value6 + (double)6 * value21 * value8;
               value21 -= (value15 * value17 + value16 * value18) / (value17 * value17 + value18 * value18 + value15 * value19 + value16 * value20);
            } while (value21 > 0.0 && value21 < 1.0);

            double value22 = this.vectorLength(value15, value16);
            if (value22 < Math.abs(value9)) {
               value9 = this.nonZeroSign(this.crossProduct(value17, value18, value15, value16)) * value22;
               value10 = value14;
            }
         }
      }

      this.populateSignedDistance(edgeSegment, value9, value10, doubleVal, doubleVal2, signedDistance);
   }

   public static int switchEdgeColorDefault(MsdfGlyphGenerator msdfGlyphGenerator, int idx, MsdfGlyphGenerator.ColorSeed colorSeed, int index, int offset, Object obj) {
      if ((offset & 4) != 0) {
         index = 0;
      }

      return msdfGlyphGenerator.switchEdgeColor(idx, colorSeed, index);
   }

   private void convertToPseudoDistance(MsdfGlyphGenerator.EdgeSegment edgeSegment, MsdfGlyphGenerator.SignedDistance signedDistance, double doubleVal, double doubleVal2) {
      if (signedDistance.getParameterT() < 0.0) {
         double[] endpointTangent = edgeSegment.getEndpointTangent(false);
         double value = this.vectorLength(endpointTangent[0], endpointTangent[1]);
         double value2 = endpointTangent[0] / value;
         double value3 = endpointTangent[1] / value;
         double value4 = doubleVal - edgeSegment.getXCoords()[0];
         double value5 = doubleVal2 - edgeSegment.getYCoords()[0];
         if (value4 * value2 + value5 * value3 < 0.0) {
            double value6 = this.crossProduct(value4, value5, value2, value3);
            if (Math.abs(value6) <= Math.abs(signedDistance.getDistance())) {
               signedDistance.setDistance(value6);
               signedDistance.setOrthogonality(0.0);
            }
         }
      } else if (signedDistance.getParameterT() > 1.0) {
         double[] endpointTangent2 = edgeSegment.getEndpointTangent(true);
         double value7 = this.vectorLength(endpointTangent2[0], endpointTangent2[1]);
         double value8 = endpointTangent2[0] / value7;
         double value9 = endpointTangent2[1] / value7;
         int idx = edgeSegment.getXCoords().length - 1;
         double value10 = doubleVal - edgeSegment.getXCoords()[idx];
         double value11 = doubleVal2 - edgeSegment.getYCoords()[idx];
         if (value10 * value8 + value11 * value9 > 0.0) {
            double value12 = this.crossProduct(value10, value11, value8, value9);
            if (Math.abs(value12) <= Math.abs(signedDistance.getDistance())) {
               signedDistance.setDistance(value12);
               signedDistance.setOrthogonality(0.0);
            }
         }
      }
   }

   private void assignEdgeColors(List list, double doubleVal) {
      double value = Math.sin(doubleVal);
      MsdfGlyphGenerator.ColorSeed colorSeed = new MsdfGlyphGenerator.ColorSeed(0L);
      int idx = 0;
      int index = 0;

      for (int i = list.size(); index < i; index++) {
         List list2 = (List)list.get(index);
         if (!list2.isEmpty()) {
            ArrayList list3 = new ArrayList();
            double[] endpointTangent = ((MsdfGlyphGenerator.EdgeSegment)CollectionsKt.last(list2)).getEndpointTangent(true);
            int index2 = 0;

            for (int j = list2.size(); index2 < j; index2++) {
               if (this.isSharpCorner(endpointTangent, ((MsdfGlyphGenerator.EdgeSegment)list2.get(index2)).getEndpointTangent(false), value)) {
                  list3.add(index2);
               }

               endpointTangent = ((MsdfGlyphGenerator.EdgeSegment)list2.get(index2)).getEndpointTangent(true);
            }

            if (list3.isEmpty()) {
               idx = switchEdgeColorDefault(this, idx, colorSeed, 0, 4, null);
               Iterable iterable = list2;

               for (Object item : iterable) {
                  MsdfGlyphGenerator.EdgeSegment edgeSegment = (MsdfGlyphGenerator.EdgeSegment)item;
                  edgeSegment.setColorMask(idx);
               }
            } else if (list3.size() != 1) {
               index2 = list3.size();
               int index3 = 0;
               int index4 = ((Number)list3.get(0)).intValue();
               int count = list2.size();
               idx = switchEdgeColorDefault(this, idx, colorSeed, 0, 4, null);
               int index5 = idx;

               for (int k = 0; k < count; k++) {
                  int index6 = (index4 + k) % count;
                  if (index3 + 1 < index2) {
                     Integer intVal = (Integer)list3.get(index3 + 1);
                     if (intVal != null && intVal == index6) {
                        index3++;
                        idx = this.switchEdgeColor(idx, colorSeed, index3 == index2 - 1 ? index5 : 0);
                     }
                  }

                  ((MsdfGlyphGenerator.EdgeSegment)list2.get(index6)).setColorMask(idx);
               }
            } else {
               int[] idxs = new int[]{7, 7, 7};
               int[] idxs2 = idxs;
               idxs[0] = switchEdgeColorDefault(this, idxs[0], colorSeed, 0, 4, null);
               idxs[2] = switchEdgeColorDefault(this, idxs[0], colorSeed, 0, 4, null);
               int index7 = ((Number)list3.get(0)).intValue();
               if (list2.size() < 3) {
                  ArrayList list4 = new ArrayList();
                  int index8 = 0;

                  for (int m = list2.size(); index8 < m; index8++) {
                     CollectionsKt.addAll(list4, ((MsdfGlyphGenerator.EdgeSegment)list2.get((index7 + index8) % list2.size())).splitIntoThirds());
                  }

                  list2 = list4;
                  list.set(index, list4);
                  index7 = 0;
               }

               int count2 = list2.size();

               for (int n = 0; n < count2; n++) {
                  int index9 = (int)((double)3 + 2.875 * (double)n / (double)(count2 - 1) - 1.4375 + 0.5) - 2;
                  ((MsdfGlyphGenerator.EdgeSegment)list2.get((index7 + n) % count2)).setColorMask(idxs2[RangesKt.coerceIn(index9, 0, 2)]);
               }
            }
         }
      }
   }

   private double vectorLength(double doubleVal, double doubleVal2) {
      return Math.sqrt(doubleVal * doubleVal + doubleVal2 * doubleVal2);
   }

   private List extractContours(Shape shape) {
      ArrayList list = new ArrayList();
      ObjectRef objectRef = new ObjectRef();
      double[] doubleVals = new double[6];
      DoubleRef doubleRef = new DoubleRef();
      DoubleRef doubleRef2 = new DoubleRef();
      DoubleRef doubleRef3 = new DoubleRef();
      DoubleRef doubleRef4 = new DoubleRef();

      for (PathIterator pathIterator = shape.getPathIterator(null); !pathIterator.isDone(); pathIterator.next()) {
         switch (pathIterator.currentSegment(doubleVals)) {
            case 0:
               closeContour(objectRef, doubleRef3, doubleRef, doubleRef4, doubleRef2, list);
               objectRef.element = new ArrayList();
               doubleRef.element = doubleVals[0];
               doubleRef2.element = doubleVals[1];
               doubleRef3.element = doubleRef.element;
               doubleRef4.element = doubleRef2.element;
               break;
            case 1:
               if (doubleVals[0] != doubleRef3.element || doubleVals[1] != doubleRef4.element) {
                  List element = (List)objectRef.element;
                  if ((List)objectRef.element != null) {
                     double[] doubleVals2 = new double[]{doubleRef3.element, doubleVals[0]};
                     double[] doubleVals3 = new double[]{doubleRef4.element, doubleVals[1]};
                     element.add(new MsdfGlyphGenerator.EdgeSegment(doubleVals2, doubleVals3));
                  }
               }

               doubleRef3.element = doubleVals[0];
               doubleRef4.element = doubleVals[1];
               break;
            case 2:
               List element2 = (List)objectRef.element;
               if ((List)objectRef.element != null) {
                  double[] doubleVals4 = new double[]{doubleRef3.element, doubleVals[0], doubleVals[2]};
                  double[] doubleVals5 = new double[]{doubleRef4.element, doubleVals[1], doubleVals[3]};
                  element2.add(new MsdfGlyphGenerator.EdgeSegment(doubleVals4, doubleVals5));
               }

               doubleRef3.element = doubleVals[2];
               doubleRef4.element = doubleVals[3];
               break;
            case 3:
               List element3 = (List)objectRef.element;
               if ((List)objectRef.element != null) {
                  double[] doubleVals6 = new double[]{doubleRef3.element, doubleVals[0], doubleVals[2], doubleVals[4]};
                  double[] doubleVals7 = new double[]{doubleRef4.element, doubleVals[1], doubleVals[3], doubleVals[5]};
                  element3.add(new MsdfGlyphGenerator.EdgeSegment(doubleVals6, doubleVals7));
               }

               doubleRef3.element = doubleVals[4];
               doubleRef4.element = doubleVals[5];
               break;
            case 4:
               closeContour(objectRef, doubleRef3, doubleRef, doubleRef4, doubleRef2, list);
         }
      }

      closeContour(objectRef, doubleRef3, doubleRef, doubleRef4, doubleRef2, list);
      return list;
   }

   private double medianOfThree(double doubleVal, double doubleVal2, double doubleVal3) {
      return Math.max(Math.min(doubleVal, doubleVal2), Math.min(Math.max(doubleVal, doubleVal2), doubleVal3));
   }

   private int solveCubicNormed(double[] doubleVals, double doubleVal, double doubleVal2, double doubleVal3) {
      double value = doubleVal * doubleVal;
      double value2 = (value - (double)3 * doubleVal2) / (double)9;
      double value3 = (doubleVal * ((double)2 * value - (double)9 * doubleVal2) + (double)27 * doubleVal3) / (double)54;
      double value4 = value3 * value3;
      double value5 = value2 * value2 * value2;
      double value6 = doubleVal / (double)3;
      if (value4 < value5) {
         double value7 = value3 / Math.sqrt(value5);
         if (value7 < -1.0) {
            value7 = -1.0;
         }

         if (value7 > 1.0) {
            value7 = 1.0;
         }

         value7 = Math.acos(value7);
         value2 = (double)-2 * Math.sqrt(value2);
         doubleVals[0] = value2 * Math.cos(value7 / (double)3) - value6;
         doubleVals[1] = value2 * Math.cos((value7 + (Math.PI * 2)) / (double)3) - value6;
         doubleVals[2] = value2 * Math.cos((value7 - (Math.PI * 2)) / (double)3) - value6;
         return 3;
      } else {
         double value8 = (double)(value3 < 0.0 ? 1 : -1) * Math.cbrt(Math.abs(value3) + Math.sqrt(value4 - value5));
         double value9 = value8 == 0.0 ? 0.0 : value2 / value8;
         doubleVals[0] = value8 + value9 - value6;
         if (value8 != value9 && !(Math.abs(value8 - value9) < 1.0E-12 * Math.abs(value8 + value9))) {
            return 1;
         } else {
            doubleVals[1] = -0.5 * (value8 + value9) - value6;
            return 2;
         }
      }
   }

   private double nonZeroSign(double doubleVal) {
      return doubleVal > 0.0 ? 1.0 : -1.0;
   }

   private boolean isSharpCorner(double[] doubleVals, double[] doubleVals2, double doubleVal) {
      double value = this.vectorLength(doubleVals[0], doubleVals[1]);
      double value2 = this.vectorLength(doubleVals2[0], doubleVals2[1]);
      if (value != 0.0 && value2 != 0.0) {
         double value3 = doubleVals[0] / value;
         double value4 = doubleVals[1] / value;
         double value5 = doubleVals2[0] / value2;
         double value6 = doubleVals2[1] / value2;
         return value3 * value5 + value4 * value6 <= 0.0 || Math.abs(this.crossProduct(value3, value4, value5, value6)) > doubleVal;
      } else {
         return false;
      }
   }

   private void populateSignedDistance(MsdfGlyphGenerator.EdgeSegment edgeSegment, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, MsdfGlyphGenerator.SignedDistance signedDistance) {
      signedDistance.setDistance(doubleVal);
      signedDistance.setParameterT(doubleVal2);
      if ((0.0 <= doubleVal2) && (doubleVal2 <= 1.0)) {
         signedDistance.setOrthogonality(0.0);
      } else {
         boolean flag = doubleVal2 >= 0.5;
         double[] endpointTangent = edgeSegment.getEndpointTangent(flag);
         int idx = edgeSegment.getXCoords().length - 1;
         double value = (flag ? edgeSegment.getXCoords()[idx] : edgeSegment.getXCoords()[0]) - doubleVal3;
         double value2 = (flag ? edgeSegment.getYCoords()[idx] : edgeSegment.getYCoords()[0]) - doubleVal4;
         double value3 = this.vectorLength(endpointTangent[0], endpointTangent[1]);
         double value4 = this.vectorLength(value, value2);
         signedDistance.setOrthogonality(value3 != 0.0 && value4 != 0.0 ? Math.abs((endpointTangent[0] * value + endpointTangent[1] * value2) / (value3 * value4)) : 0.0);
      }
   }

   public static final class SignedDistance {
      public double distance;
      public double orthogonality;
      public double parameterT;

      public final void setParameterT(double parameterT2) {
         this.parameterT = parameterT2;
      }

      public final void copyFrom(MsdfGlyphGenerator.SignedDistance signedDistance) {
         this.distance = signedDistance.distance;
         this.orthogonality = signedDistance.orthogonality;
         this.parameterT = signedDistance.parameterT;
      }

      public final void setDistance(double distance2) {
         this.distance = distance2;
      }

      public SignedDistance() {
         this(0.0, 0.0, 0.0, 7, null);
      }

      public SignedDistance(double doubleVal, double doubleVal2, double doubleVal3, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            doubleVal = -Double.MAX_VALUE;
         }

         if ((idx & 2) != 0) {
            doubleVal2 = 0.0;
         }

         if ((idx & 4) != 0) {
            doubleVal3 = 0.0;
         }

         this(doubleVal, doubleVal2, doubleVal3);
      }

      public SignedDistance(double distance2, double orthogonality2, double parameterT2) {
         super();
         this.distance = distance2;
         this.orthogonality = orthogonality2;
         this.parameterT = parameterT2;
      }

      public final double getParameterT() {
         return this.parameterT;
      }

      public final void setOrthogonality(double orthogonality2) {
         this.orthogonality = orthogonality2;
      }

      public final boolean isCloserThan(MsdfGlyphGenerator.SignedDistance signedDistance) {
         return Math.abs(this.distance) < Math.abs(signedDistance.distance) || Math.abs(this.distance) == Math.abs(signedDistance.distance) && this.orthogonality < signedDistance.orthogonality;
      }

      public final double getDistance() {
         return this.distance;
      }
   }

   public static final class EdgeSegment {
      public final double[] xCoords;
      public final double[] yCoords;
      public int colorMask;

      public final double[] getEndpointTangent(boolean flag) {
         double[] doubleVals;
         switch (this.getDegree()) {
            case 1:
               double[] doubleVals2 = new double[]{this.xCoords[1] - this.xCoords[0], this.yCoords[1] - this.yCoords[0]};
               doubleVals = doubleVals2;
               break;
            case 2:
               Pair pair = flag
                  ? TuplesKt.to(this.xCoords[2] - this.xCoords[1], this.yCoords[2] - this.yCoords[1])
                  : TuplesKt.to(this.xCoords[1] - this.xCoords[0], this.yCoords[1] - this.yCoords[0]);
               double value = ((Number)pair.component1()).doubleValue();
               double value2 = ((Number)pair.component2()).doubleValue();
               if (value == 0.0 && value2 == 0.0) {
                  double[] doubleVals3 = new double[]{this.xCoords[2] - this.xCoords[0], this.yCoords[2] - this.yCoords[0]};
                  doubleVals = doubleVals3;
               } else {
                  double[] doubleVals4 = new double[]{value, value2};
                  doubleVals = doubleVals4;
               }
               break;
            default:
               Pair pair2 = flag
                  ? TuplesKt.to(this.xCoords[3] - this.xCoords[2], this.yCoords[3] - this.yCoords[2])
                  : TuplesKt.to(this.xCoords[1] - this.xCoords[0], this.yCoords[1] - this.yCoords[0]);
               double value3 = ((Number)pair2.component1()).doubleValue();
               double value4 = ((Number)pair2.component2()).doubleValue();
               if (value3 != 0.0 || value4 != 0.0) {
                  double[] doubleVals5 = new double[]{value3, value4};
                  doubleVals = doubleVals5;
               } else if (flag) {
                  double[] doubleVals6 = new double[]{this.xCoords[3] - this.xCoords[1], this.yCoords[3] - this.yCoords[1]};
                  doubleVals = doubleVals6;
               } else {
                  double[] doubleVals7 = new double[]{this.xCoords[2] - this.xCoords[0], this.yCoords[2] - this.yCoords[0]};
                  doubleVals = doubleVals7;
               }
         }

         return doubleVals;
      }

      public final int getDegree() {
         return this.xCoords.length - 1;
      }

      public final double evaluateY(double doubleVal) {
         return switch (this.getDegree()) {
            case 1 -> this.yCoords[0] + (this.yCoords[1] - this.yCoords[0]) * doubleVal;
            case 2 -> ((double)1 - doubleVal) * ((double)1 - doubleVal) * this.yCoords[0]
            + (double)2 * ((double)1 - doubleVal) * doubleVal * this.yCoords[1]
            + doubleVal * doubleVal * this.yCoords[2];
            default -> {
               double value = (double)1 - doubleVal;
               yield value * value * value * this.yCoords[0]
                  + (double)3 * value * value * doubleVal * this.yCoords[1]
                  + (double)3 * value * doubleVal * doubleVal * this.yCoords[2]
                  + doubleVal * doubleVal * doubleVal * this.yCoords[3];
            }
         };
      }

      public final double[] getYCoords() {
         return this.yCoords;
      }

      private double[] evaluateCubicDerivative(double doubleVal) {
         double value = (double)1 - doubleVal;
         return new double[]{
            (double)3 * value * value * (this.xCoords[1] - this.xCoords[0])
               + (double)6 * value * doubleVal * (this.xCoords[2] - this.xCoords[1])
               + (double)3 * doubleVal * doubleVal * (this.xCoords[3] - this.xCoords[2]),
            (double)3 * value * value * (this.yCoords[1] - this.yCoords[0])
               + (double)6 * value * doubleVal * (this.yCoords[2] - this.yCoords[1])
               + (double)3 * doubleVal * doubleVal * (this.yCoords[3] - this.yCoords[2])
         };
      }

      public final void setColorMask(int colorMask2) {
         this.colorMask = colorMask2;
      }

      private MsdfGlyphGenerator.EdgeSegment extractSubSegment(double doubleVal, double doubleVal2) {
         int length = this.xCoords.length;
         double[] doubleVals = new double[length];
         double[] doubleVals2 = new double[length];
         switch (this.getDegree()) {
            case 1:
               doubleVals[0] = this.evaluateX(doubleVal);
               doubleVals2[0] = this.evaluateY(doubleVal);
               doubleVals[1] = this.evaluateX(doubleVal2);
               doubleVals2[1] = this.evaluateY(doubleVal2);
               break;
            case 2:
               double value = (doubleVal + doubleVal2) / (double)2;
               doubleVals[0] = this.evaluateX(doubleVal);
               doubleVals2[0] = this.evaluateY(doubleVal);
               doubleVals[2] = this.evaluateX(doubleVal2);
               doubleVals2[2] = this.evaluateY(doubleVal2);
               doubleVals[1] = (double)2 * this.evaluateX(value) - (doubleVals[0] + doubleVals[2]) / (double)2;
               doubleVals2[1] = (double)2 * this.evaluateY(value) - (doubleVals2[0] + doubleVals2[2]) / (double)2;
               break;
            default:
               double value2 = doubleVal2 - doubleVal;
               double[] doubleVals3 = this.evaluateCubicDerivative(doubleVal);
               double[] doubleVals4 = this.evaluateCubicDerivative(doubleVal2);
               doubleVals[0] = this.evaluateX(doubleVal);
               doubleVals2[0] = this.evaluateY(doubleVal);
               doubleVals[3] = this.evaluateX(doubleVal2);
               doubleVals2[3] = this.evaluateY(doubleVal2);
               doubleVals[1] = doubleVals[0] + doubleVals3[0] * value2 / (double)3;
               doubleVals2[1] = doubleVals2[0] + doubleVals3[1] * value2 / (double)3;
               doubleVals[2] = doubleVals[3] - doubleVals4[0] * value2 / (double)3;
               doubleVals2[2] = doubleVals2[3] - doubleVals4[1] * value2 / (double)3;
         }

         return new MsdfGlyphGenerator.EdgeSegment(doubleVals, doubleVals2, this.colorMask);
      }

      public EdgeSegment(double[] doubleVals, double[] doubleVals2, int idx, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 4) != 0) {
            idx = 7;
         }

         this(doubleVals, doubleVals2, idx);
      }

      public EdgeSegment(double[] xCoords2, double[] yCoords2, int colorMask2) {
         super();
         this.xCoords = xCoords2;
         this.yCoords = yCoords2;
         this.colorMask = colorMask2;
      }

      public final double[] getXCoords() {
         return this.xCoords;
      }

      public final List splitIntoThirds() {
         MsdfGlyphGenerator.EdgeSegment[] edgeSegments = new MsdfGlyphGenerator.EdgeSegment[]{
            this.extractSubSegment(0.0, 0.3333333333333333), this.extractSubSegment(0.3333333333333333, 0.6666666666666666), this.extractSubSegment(0.6666666666666666, 1.0)
         };
         return CollectionsKt.listOf(edgeSegments);
      }

      public final int getColorMask() {
         return this.colorMask;
      }

      public final double evaluateX(double doubleVal) {
         return switch (this.getDegree()) {
            case 1 -> this.xCoords[0] + (this.xCoords[1] - this.xCoords[0]) * doubleVal;
            case 2 -> ((double)1 - doubleVal) * ((double)1 - doubleVal) * this.xCoords[0]
            + (double)2 * ((double)1 - doubleVal) * doubleVal * this.xCoords[1]
            + doubleVal * doubleVal * this.xCoords[2];
            default -> {
               double value = (double)1 - doubleVal;
               yield value * value * value * this.xCoords[0]
                  + (double)3 * value * value * doubleVal * this.xCoords[1]
                  + (double)3 * value * doubleVal * doubleVal * this.xCoords[2]
                  + doubleVal * doubleVal * doubleVal * this.xCoords[3];
            }
         };
      }
   
      public EdgeSegment(double[] doubleVals, double[] doubleVals2) {
         this(doubleVals, doubleVals2, 0, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class ColorSeed {
      public long seed;

      public final void setSeed(long seed2) {
         this.seed = seed2;
      }

      public ColorSeed(long seed2) {
         this.seed = seed2;
      }

      public final long getSeed() {
         return this.seed;
      }
   }
}
