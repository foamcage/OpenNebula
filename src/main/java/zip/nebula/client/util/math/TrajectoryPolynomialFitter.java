package zip.nebula.client.util.math;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import net.minecraft.world.phys.Vec3;

public final class TrajectoryPolynomialFitter {
    public static final int COUNT = 8;
    public final int count;
    public final List items;
    public final PolynomialRegression[] clientClassArray;
    public PolynomialCurve clientClass;

    public TrajectoryPolynomialFitter(int degree) {
        this.count = degree;
        this.items = new ArrayList();
        PolynomialRegression[] regressions = new PolynomialRegression[3];
        for (int axis = 0; axis < 3; axis++) {
            regressions[axis] = new PolynomialRegression(this.count);
        }
        this.clientClassArray = regressions;
    }

    public final Vec3 predictLandingPosition() {
        PolynomialCurve curve = this.resolveTarget();
        if (curve == null) {
            return null;
        }
        Vec3 derivative = curve.createPosition(0.0);
        double speed = derivative.length();
        if (speed == 0.0) {
            return null;
        }
        double pitchWeight = this.computeTrajectoryError(derivative);
        double endT = 3.0 * pitchWeight / speed;
        return curve.createPositionPrimary(endT);
    }

    public final void resetState() {
        this.items.clear();
        for (PolynomialRegression regression : this.clientClassArray) {
            regression.clear();
        }
        this.clientClass = null;
    }

    public final void applyPosition(Vec3 sample) {
        if (!Double.isFinite(sample.x) || !Double.isFinite(sample.y) || !Double.isFinite(sample.z)) {
            throw new IllegalArgumentException("Failed requirement.");
        }
        double stepIndex = this.items.size();
        this.clientClassArray[0].addSample(stepIndex, sample.x);
        this.clientClassArray[1].addSample(stepIndex, sample.y);
        this.clientClassArray[2].addSample(stepIndex, sample.z);
        this.items.add(sample);
        this.clientClass = null;
    }

    private double computeTrajectoryError(Vec3 velocity) {
        double horizontalSpeed = Math.hypot(velocity.x, velocity.z);
        double targetPitch = -Math.atan2(velocity.y, horizontalSpeed);
        double low = -Math.PI / 2.0;
        double high = Math.PI / 2.0;
        double mid = targetPitch;

        for (int iter = 0; iter < 64; iter++) {
            double estimatedPitch = Math.atan2(Math.sin(mid) - 0.75, Math.cos(mid));
            if (Math.abs(estimatedPitch - targetPitch) < 1.0E-5) {
                break;
            }
            if (estimatedPitch > targetPitch) {
                high = mid;
            } else {
                low = mid;
            }
            mid = (low + high) / 2.0;
        }

        double finalSin = Math.sin(mid);
        double finalCos = Math.cos(mid);
        return 8.0 * Math.hypot(finalCos, finalSin - 0.75);
    }

    private PolynomialCurve resolveTarget() {
        if (this.items.size() <= this.count) {
            return null;
        }
        if (this.clientClass != null) {
            return this.clientClass;
        }
        List<double[]> coefficientsByAxis = new ArrayList<>(this.clientClassArray.length);
        for (PolynomialRegression regression : this.clientClassArray) {
            coefficientsByAxis.add(regression.fitCoefficients());
        }
        PolynomialCurve fitted = new PolynomialCurve(coefficientsByAxis);
        this.clientClass = fitted;
        return fitted;
    }

    public final int getCount() {
        return this.items.size();
    }

    public final Vec3 getPosition() {
        return (Vec3) CollectionsKt.lastOrNull(this.items);
    }

    public static final class PolynomialRegression {
        public final int degree;
        public final ArrayList vandermondeRows;
        public final ArrayList targetRows;

        public PolynomialRegression(int degree) {
            this.degree = degree;
            this.vandermondeRows = new ArrayList();
            this.targetRows = new ArrayList();
        }

        public final double[] fitCoefficients() {
            LinearSystemSolver design = new LinearSystemSolver(
                    (double[][]) this.vandermondeRows.toArray(new double[0][])
            );
            LinearSystemSolver targets = new LinearSystemSolver(
                    (double[][]) this.targetRows.toArray(new double[0][])
            );
            LinearSystemSolver transpose = design.getMatrixIsSingular();
            LinearSystemSolver normalInverse = transpose.resolveMatrixIsSingular(design).getMatrixIsSingularPrimary();
            return normalInverse
                    .resolveMatrixIsSingular(transpose)
                    .resolveMatrixIsSingular(targets)
                    .getMatrixIsSingular()
                    .resolveDistance(0);
        }

        public final void clear() {
            this.vandermondeRows.clear();
            this.targetRows.clear();
        }

        public final void addSample(double x, double y) {
            this.targetRows.add(new double[]{y});
            int termCount = this.degree + 1;
            double[] powers = new double[termCount];
            for (int exp = 0; exp < termCount; exp++) {
                powers[exp] = Math.pow(x, exp);
            }
            this.vandermondeRows.add(powers);
        }
    }

    public static final class PolynomialCurve {
        public final List items;

        public PolynomialCurve(List items) {
            this.items = items;
        }

        public final Vec3 createPosition(double t) {
            return new Vec3(
                    this.evaluateAxis(t, 0, true),
                    this.evaluateAxis(t, 1, true),
                    this.evaluateAxis(t, 2, true)
            );
        }

        public final Vec3 createPositionPrimary(double t) {
            return new Vec3(
                    this.evaluateAxis(t, 0, false),
                    this.evaluateAxis(t, 1, false),
                    this.evaluateAxis(t, 2, false)
            );
        }

        private double evaluateAxis(double t, int axis, boolean derivative) {
            double result = 0.0;
            double[] reversed = ArraysKt.reversedArray((double[]) this.items.get(axis));
            List terms = derivative ? ArraysKt.dropLast(reversed, 1) : ArraysKt.asList(reversed);
            Iterator iterator = terms.iterator();
            int index = 0;
            int size = terms.size();
            while (iterator.hasNext()) {
                int currentIndex = index++;
                double coeff = ((Number) iterator.next()).doubleValue();
                double weighted = derivative ? coeff * (double) (size - currentIndex) : coeff;
                result = result * t + weighted;
            }
            return result;
        }
    }

    public static final class LinearSystemSolver {
        public final double[][] distanceArray;
        public final int count;
        public final int primaryCount;

        public LinearSystemSolver(double[][] matrix) {
            this.distanceArray = matrix;
            this.count = this.distanceArray.length;
            this.primaryCount = this.count == 0 ? 0 : this.distanceArray[0].length;
        }

        public final LinearSystemSolver resolveMatrixIsSingular(LinearSystemSolver right) {
            if (this.primaryCount != right.count) {
                throw new IllegalArgumentException("Failed requirement.");
            }
            double[][] product = allocateMatrix(this.count, right.primaryCount);
            for (int row = 0; row < this.count; row++) {
                multiplyRow(product[row], this.distanceArray[row], right.distanceArray, right.primaryCount);
            }
            return new LinearSystemSolver(product);
        }

        private static void multiplyRow(double[] outRow, double[] leftRow, double[][] rightMatrix, int rightCols) {
            for (int col = 0; col < rightCols; col++) {
                outRow[col] = dotColumn(leftRow, rightMatrix, col);
            }
        }

        private static double dotColumn(double[] leftRow, double[][] rightMatrix, int col) {
            double sum = 0.0;
            for (int k = 0; k < leftRow.length; k++) {
                sum += leftRow[k] * rightMatrix[k][col];
            }
            return sum;
        }

        public final LinearSystemSolver getMatrixIsSingular() {
            double[][] transposed = allocateMatrix(this.primaryCount, this.count);
            for (int row = 0; row < this.count; row++) {
                copyRowToTranspose(this.distanceArray[row], transposed, row);
            }
            return new LinearSystemSolver(transposed);
        }

        private static void copyRowToTranspose(double[] sourceRow, double[][] transposed, int sourceRowIndex) {
            for (int col = 0; col < sourceRow.length; col++) {
                transposed[col][sourceRowIndex] = sourceRow[col];
            }
        }

        public final LinearSystemSolver getMatrixIsSingularPrimary() {
            if (this.count != this.primaryCount) {
                throw new IllegalArgumentException("Failed requirement.");
            }
            int n = this.count;
            double[][] inverse = createIdentityMatrix(n);
            double[][] working = copyMatrix(this.distanceArray);

            for (int col = 0; col < n; col++) {
                int pivotRow = findPivotRow(working, col, n);
                if (pivotRow != col) {
                    swapRows(working, col, pivotRow);
                    swapRows(inverse, col, pivotRow);
                }
                double pivot = working[col][col];
                if (Math.abs(pivot) < 1.0E-10) {
                    throw new ArithmeticException("Matrix is singular");
                }
                scalePivotRow(working[col], inverse[col], pivot);
                eliminateColumn(working, inverse, col, n);
            }
            return new LinearSystemSolver(inverse);
        }

        private static double[][] allocateMatrix(int rows, int cols) {
            double[][] matrix = new double[rows][];
            for (int i = 0; i < rows; i++) {
                matrix[i] = new double[cols];
            }
            return matrix;
        }

        private static double[][] createIdentityMatrix(int size) {
            double[][] identity = allocateMatrix(size, size);
            for (int i = 0; i < size; i++) {
                identity[i][i] = 1.0;
            }
            return identity;
        }

        private static double[][] copyMatrix(double[][] source) {
            double[][] copy = new double[source.length][];
            for (int i = 0; i < source.length; i++) {
                copy[i] = Arrays.copyOf(source[i], source[i].length);
            }
            return copy;
        }

        private static int findPivotRow(double[][] working, int col, int size) {
            int pivot = col;
            for (int row = col + 1; row < size; row++) {
                if (Math.abs(working[row][col]) > Math.abs(working[pivot][col])) {
                    pivot = row;
                }
            }
            return pivot;
        }

        private static void swapRows(double[][] matrix, int first, int second) {
            double[] temp = matrix[first];
            matrix[first] = matrix[second];
            matrix[second] = temp;
        }

        private static void scalePivotRow(double[] workingRow, double[] inverseRow, double pivot) {
            for (int col = 0; col < workingRow.length; col++) {
                workingRow[col] /= pivot;
                inverseRow[col] /= pivot;
            }
        }

        private static void eliminateColumn(double[][] working, double[][] inverse, int pivotCol, int size) {
            for (int row = 0; row < size; row++) {
                if (row != pivotCol) {
                    subtractScaledRow(working[row], inverse[row], working[pivotCol], inverse[pivotCol], working[row][pivotCol]);
                }
            }
        }

        private static void subtractScaledRow(
                double[] workTarget,
                double[] invTarget,
                double[] workPivot,
                double[] invPivot,
                double factor
        ) {
            for (int col = 0; col < workTarget.length; col++) {
                workTarget[col] -= factor * workPivot[col];
                invTarget[col] -= factor * invPivot[col];
            }
        }

        public final double[] resolveDistance(int row) {
            return this.distanceArray[row];
        }
    }
}
