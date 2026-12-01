package zip.nebula.client.util.math;

import java.util.Arrays;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import net.minecraft.world.phys.Vec3;

public final class TrajectoryPolynomialFitter {
   public final int count;
   public final List items;
   public final TrajectoryPolynomialFitter.PolynomialRegression[] clientClassArray;
   public TrajectoryPolynomialFitter.PolynomialCurve clientClass;
   public static final int COUNT;


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfcac10} ({@code Java_zip_nebula_client_llIlIIIlIIIIIIlIIlIlIlIlIllIlIlIIIIIIIIIlllllllIIIIIIlllIlIIIIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIlIIIlIIIIIIlIIlIlIlIlIllIlIlIIIIIIIIIlllllllIIIIIIlllIlIIIIIl}
    * @jniSymbol {@code lIlIllIllIlllllIIIllIIIIIlIlIllIlllIllIIlIllIIllIIllIIIIlIIIlIII}
    */
   public final native Vec3 predictLandingPosition();

   public final void resetState() {
      this.items.clear();
      TrajectoryPolynomialFitter.PolynomialRegression[] clientClassArray2 = this.clientClassArray;
      int idx = 0;

      for (int i = clientClassArray2.length; idx < i; idx++) {
         TrajectoryPolynomialFitter.PolynomialRegression polynomialRegression = clientClassArray2[idx];
         polynomialRegression.clear();
      }

      this.clientClass = null;
   }


   public TrajectoryPolynomialFitter(int count2) {
      this.count = count2;
      this.items = new ArrayList();
      int idx = 0;

      TrajectoryPolynomialFitter.PolynomialRegression[] polynomialRegressions;
      for (polynomialRegressions = new TrajectoryPolynomialFitter.PolynomialRegression[3]; idx < 3; idx++) {
         polynomialRegressions[idx] = new TrajectoryPolynomialFitter.PolynomialRegression(this.count);
      }

      this.clientClassArray = polynomialRegressions;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();

      COUNT = 8;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfcac10}
    * JNI Export: {@code Java_zip_nebula_client_llIlIIIlIIIIIIlIIlIlIlIlIllIlIlIIIIIIIIIlllllllIIIIIIlllIlIIIIIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/llIlIIIlIIIIIIlIIlIlIlIlIllIlIlIIIIIIIIIlllllllIIIIIIlllIlIIIIIl}
    */
   private static native void $obliqa();

   public final void applyPosition(Vec3 vec) {
      if (!(Math.abs(vec.x) <= Double.MAX_VALUE) || !(Math.abs(vec.y) <= Double.MAX_VALUE) || !(Math.abs(vec.z) <= Double.MAX_VALUE)) {
         String str = "Failed requirement.";
         throw new IllegalArgumentException(str.toString());
      } else {
         this.clientClassArray[0].addSample((double)this.items.size(), vec.x);
         this.clientClassArray[1].addSample((double)this.items.size(), vec.y);
         this.clientClassArray[2].addSample((double)this.items.size(), vec.z);
         this.items.add(vec);
         this.clientClass = null;
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfcac10} ({@code Java_zip_nebula_client_llIlIIIlIIIIIIlIIlIlIlIlIllIlIlIIIIIIIIIlllllllIIIIIIlllIlIIIIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIlIIIlIIIIIIlIIlIlIlIlIllIlIlIIIIIIIIIlllllllIIIIIIlllIlIIIIIl}
    * @jniSymbol {@code lIlIIllIlIllIIlIIIllllIIllIIlIIlllIIllIIllllIIllllIIIllIIIIIIIll}
    */
   private final native double computeTrajectoryError(Vec3 vec);

   private TrajectoryPolynomialFitter.PolynomialCurve resolveTarget() {
      if (this.items.size() <= this.count) {
         return null;
      } else {
         TrajectoryPolynomialFitter.PolynomialCurve clientClass2 = this.clientClass;
         if (clientClass2 != null) {
            return clientClass2;
         } else {
            TrajectoryPolynomialFitter.PolynomialRegression[] clientClassArray2 = this.clientClassArray;
            TrajectoryPolynomialFitter.PolynomialRegression[] polynomialRegressions = clientClassArray2;
            Collection list = new ArrayList(clientClassArray2.length);
            int idx = 0;

            for (int i = clientClassArray2.length; idx < i; idx++) {
               TrajectoryPolynomialFitter.PolynomialRegression polynomialRegression = polynomialRegressions[idx];
               list.add(polynomialRegression.fitCoefficients());
            }

            List list2 = (List)list;
            clientClass2 = new TrajectoryPolynomialFitter.PolynomialCurve(list2);
            this.clientClass = clientClass2;
            return clientClass2;
         }
      }
   }

   public final int getCount() {
      return this.items.size();
   }

   public final Vec3 getPosition() {
      return (Vec3)CollectionsKt.lastOrNull(this.items);
   }

   public final static class PolynomialRegression {
      public final int degree;
      public final ArrayList vandermondeRows;
      public final ArrayList targetRows;

      public final double[] fitCoefficients() {
         Collection vandermondeRows2 = this.vandermondeRows;
         LinearSystemSolver linearSystemSolver = new LinearSystemSolver((double[][])vandermondeRows2.toArray(new double[0][]));
         Collection targetRows2 = this.targetRows;
         LinearSystemSolver linearSystemSolver2 = new LinearSystemSolver((double[][])targetRows2.toArray(new double[0][]));
         return linearSystemSolver.getMatrixIsSingular().resolveMatrixIsSingular(linearSystemSolver).getMatrixIsSingularPrimary().resolveMatrixIsSingular(linearSystemSolver.getMatrixIsSingular()).resolveMatrixIsSingular(linearSystemSolver2).getMatrixIsSingular().resolveDistance(0);
      }

      public final void clear() {
         this.vandermondeRows.clear();
         this.targetRows.clear();
      }

      public PolynomialRegression(int degree2) {
         this.degree = degree2;
         this.vandermondeRows = new ArrayList();
         this.targetRows = new ArrayList();
      }

      public final void addSample(double doubleVal, double doubleVal2) {
         double[] doubleVals = new double[]{doubleVal2};
         this.targetRows.add(doubleVals);
         int idx = 0;
         int index = this.degree + 1;
         double[] doubleVals2 = new double[index];

         ArrayList list;
         for (list = this.vandermondeRows; idx < index; idx++) {
            doubleVals2[idx] = Math.pow(doubleVal, (double)idx);
         }

         list.add(doubleVals2);
      }
   }

   public final static class PolynomialCurve {
      public final List items;

      public PolynomialCurve(List items2) {
         this.items = items2;
      }

      public final Vec3 createPosition(double doubleVal) {
         return new Vec3(this.getDistance(doubleVal, 0, true), this.getDistance(doubleVal, 1, true), this.getDistance(doubleVal, 2, true));
      }

      public final Vec3 createPositionPrimary(double doubleVal) {
         return new Vec3(this.getDistance(doubleVal, 0, false), this.getDistance(doubleVal, 1, false), this.getDistance(doubleVal, 2, false));
      }

      private double getDistance(double doubleVal, int idx, boolean flag) {
         double value = 0.0;
         double[] doubleVals = ArraysKt.reversedArray((double[])this.items.get(idx));
         int index = 0;
         List list = flag ? ArraysKt.dropLast(doubleVals, 1) : ArraysKt.asList(doubleVals);
         Iterator it = list.iterator();
         int index2 = 0;

         while (it.hasNext()) {
            index = index2++;
            double value2 = ((Number)it.next()).doubleValue();
            value = value * doubleVal + (flag ? value2 * (double)(list.size() - index) : value2);
         }

         return value;
      }
   }

    public static final class LinearSystemSolver {
       public final double[][] distanceArray;
       public final int count;
       public final int primaryCount;

       public LinearSystemSolver(double[][] distanceArray2) {
          super();
          this.distanceArray = distanceArray2;
          this.count = ((Object[])this.distanceArray).length;
          this.primaryCount = this.count == 0 ? 0 : this.distanceArray[0].length;
       }

       public final LinearSystemSolver resolveMatrixIsSingular(LinearSystemSolver linearSystemSolver) {
          if (this.primaryCount != linearSystemSolver.count) {
             String str = "Failed requirement.";
             throw new IllegalArgumentException(str.toString());
          } else {
             int idx = 0;
             int count2 = this.count;

             double[][] doubleValsArr;
             for (doubleValsArr = new double[count2][]; idx < count2; idx++) {
                doubleValsArr[idx] = new double[linearSystemSolver.primaryCount];
             }

             double[][] doubleValsArr2 = doubleValsArr;
             idx = 0;

             for (int i = this.count; idx < i; idx++) {
                int index = 0;

                for (int j = linearSystemSolver.primaryCount; index < j; index++) {
                   int index2 = 0;

                   for (int k = this.primaryCount; index2 < k; index2++) {
                      double[] doubleVals = doubleValsArr2[idx];
                      doubleVals[index] += this.distanceArray[idx][index2] * linearSystemSolver.distanceArray[index2][index];
                   }
                }
             }

             return new LinearSystemSolver(doubleValsArr2);
          }
       }

       public final LinearSystemSolver getMatrixIsSingular() {
          int idx = 0;
          int primaryCount2 = this.primaryCount;

          double[][] doubleValsArr;
          for (doubleValsArr = new double[primaryCount2][]; idx < primaryCount2; idx++) {
             doubleValsArr[idx] = new double[this.count];
          }

          double[][] doubleValsArr2 = doubleValsArr;
          idx = 0;

          for (int i = this.count; idx < i; idx++) {
             int index = 0;

             for (int j = this.primaryCount; index < j; index++) {
                doubleValsArr2[index][idx] = this.distanceArray[idx][index];
             }
          }

          return new LinearSystemSolver(doubleValsArr2);
       }

       public final LinearSystemSolver getMatrixIsSingularPrimary() {
          if (this.count != this.primaryCount) {
             String str = "Failed requirement.";
             throw new IllegalArgumentException(str.toString());
          } else {
             int idx = 0;
             int count2 = this.count;

             double[][] doubleValsArr;
             for (doubleValsArr = new double[count2][]; idx < count2; idx++) {
                doubleValsArr[idx] = new double[this.count];
             }

             double[][] doubleValsArr2 = doubleValsArr;
             count2 = 0;
             int count3 = this.count;

             double[][] doubleValsArr3;
             for (doubleValsArr3 = new double[count3][]; count2 < count3; count2++) {
                doubleValsArr3[count2] = Arrays.copyOf(this.distanceArray[count2], this.distanceArray[count2].length);
             }

             double[][] doubleValsArr4 = doubleValsArr3;
             count2 = 0;

             for (int i = this.count; count2 < i; count2++) {
                doubleValsArr2[count2][count2] = 1.0;
             }

             count2 = 0;

             for (int j = this.count; count2 < j; count2++) {
                int index = count2;
                int index2 = count2 + 1;

                for (int k = this.count; index2 < k; index2++) {
                   if (Math.abs(doubleValsArr4[index2][count2]) > Math.abs(doubleValsArr4[index][count2])) {
                      index = index2;
                   }
                }

                if (index != count2) {
                   double[] doubleVals = doubleValsArr4[count2];
                   doubleValsArr4[count2] = doubleValsArr4[index];
                   doubleValsArr4[index] = doubleVals;
                   double[] doubleVals2 = doubleValsArr2[count2];
                   doubleValsArr2[count2] = doubleValsArr2[index];
                   doubleValsArr2[index] = doubleVals2;
                }

                double value = doubleValsArr4[count2][count2];
                if (Math.abs(value) < 1.0E-10) {
                   throw new ArithmeticException("Matrix is singular");
                }

                int index3 = 0;

                for (int m = this.count; index3 < m; index3++) {
                   double[] doubleVals3 = doubleValsArr4[count2];
                   doubleVals3[index3] /= value;
                   doubleVals3 = doubleValsArr2[count2];
                   doubleVals3[index3] /= value;
                }

                index3 = 0;

                for (int n = this.count; index3 < n; index3++) {
                   if (index3 != count2) {
                      double value2 = doubleValsArr4[index3][count2];
                      int index4 = 0;

                      for (int i2 = this.count; index4 < i2; index4++) {
                         double[] doubleVals4 = doubleValsArr4[index3];
                         doubleVals4[index4] -= value2 * doubleValsArr4[count2][index4];
                         doubleVals4 = doubleValsArr2[index3];
                         doubleVals4[index4] -= value2 * doubleValsArr2[count2][index4];
                      }
                   }
                }
             }

             return new LinearSystemSolver(doubleValsArr2);
          }
       }

       public final double[] resolveDistance(int idx) {
          return this.distanceArray[idx];
       }
    }
}
