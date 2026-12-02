package zip.nebula.client.ui.image;

import kotlin.ranges.RangesKt;
import kotlin.text.CharsKt;
import kotlin.text.StringsKt;
import zip.nebula.client.ui.render.canvas.NebulaPath;

public final class SvgPathDataParser {
    public static final SvgPathDataParser INSTANCE = new SvgPathDataParser();

    private static final double FULL_CIRCLE_RADIANS = Math.PI * 2.0;
    private static final double QUARTER_CIRCLE_RADIANS = Math.PI / 2.0;
    private static final double ARC_SEGMENT_EPSILON = 1.0E-6;
    private static final double CUBIC_BEZIER_ARC_FACTOR = 4.0 / 3.0;

    private SvgPathDataParser() {
    }

    public NebulaPath parsePathData(String rawData) {
        NebulaPath path = new NebulaPath();
        PathTokenizer tokenizer = new PathTokenizer(rawData);
        PathCursor cursor = new PathCursor();

        while (!tokenizer.isAtEnd()) {
            Character explicitCommand = tokenizer.readCommandOrNull();
            if (explicitCommand != null) {
                cursor.command = explicitCommand;
            } else {
                if (cursor.command == ' ') {
                    return null;
                }
                if (cursor.command == 'Z' || cursor.command == 'z') {
                    return path;
                }
                if (cursor.command == 'M') {
                    cursor.command = 'L';
                } else if (cursor.command == 'm') {
                    cursor.command = 'l';
                }
            }

            if (!this.applyCommand(path, tokenizer, cursor)) {
                return path;
            }
            cursor.previousCommand = cursor.command;
        }

        return path;
    }

    public float[] parseFloatList(String rawList) {
        PathTokenizer tokenizer = new PathTokenizer(rawList);
        float[] buffer = new float[16];
        int size = 0;

        while (true) {
            Float nextValue = tokenizer.readFloatOrNull();
            if (nextValue == null) {
                float[] result = new float[size];
                System.arraycopy(buffer, 0, result, 0, size);
                return result;
            }
            if (size == buffer.length) {
                float[] expanded = new float[buffer.length * 2];
                System.arraycopy(buffer, 0, expanded, 0, size);
                buffer = expanded;
            }
            buffer[size++] = nextValue;
        }
    }

    private boolean applyCommand(NebulaPath path, PathTokenizer tokenizer, PathCursor cursor) {
        boolean relative = Character.isLowerCase(cursor.command);
        float baseX = relative ? cursor.currentX : 0.0F;
        float baseY = relative ? cursor.currentY : 0.0F;

        switch (Character.toUpperCase(cursor.command)) {
            case 'A':
                this.applyArcCommand(path, tokenizer, cursor, baseX, baseY);
                return true;
            case 'C':
                this.applyCubicCommand(path, tokenizer, cursor, baseX, baseY);
                return true;
            case 'H':
                cursor.currentX = baseX + tokenizer.readFloat();
                path.lineTo(cursor.currentX, cursor.currentY);
                return true;
            case 'L':
                cursor.currentX = baseX + tokenizer.readFloat();
                cursor.currentY = baseY + tokenizer.readFloat();
                path.lineTo(cursor.currentX, cursor.currentY);
                return true;
            case 'M':
                cursor.currentX = baseX + tokenizer.readFloat();
                cursor.currentY = baseY + tokenizer.readFloat();
                path.moveTo(cursor.currentX, cursor.currentY);
                cursor.subpathStartX = cursor.currentX;
                cursor.subpathStartY = cursor.currentY;
                return true;
            case 'Q':
                cursor.controlX = baseX + tokenizer.readFloat();
                cursor.controlY = baseY + tokenizer.readFloat();
                cursor.currentX = baseX + tokenizer.readFloat();
                cursor.currentY = baseY + tokenizer.readFloat();
                path.quadraticTo(cursor.controlX, cursor.controlY, cursor.currentX, cursor.currentY);
                return true;
            case 'S':
                this.applySmoothCubicCommand(path, tokenizer, cursor, baseX, baseY);
                return true;
            case 'T':
                this.applySmoothQuadraticCommand(path, tokenizer, cursor, baseX, baseY);
                return true;
            case 'V':
                cursor.currentY = baseY + tokenizer.readFloat();
                path.lineTo(cursor.currentX, cursor.currentY);
                return true;
            case 'Z':
                path.close();
                cursor.currentX = cursor.subpathStartX;
                cursor.currentY = cursor.subpathStartY;
                return true;
            default:
                return false;
        }
    }

    private void applyArcCommand(NebulaPath path, PathTokenizer tokenizer, PathCursor cursor, float baseX, float baseY) {
        float rx = Math.abs(tokenizer.readFloat());
        float ry = Math.abs(tokenizer.readFloat());
        float xAxisRotation = tokenizer.readFloat();
        boolean largeArcFlag = tokenizer.readArcFlag();
        boolean sweepFlag = tokenizer.readArcFlag();
        float targetX = baseX + tokenizer.readFloat();
        float targetY = baseY + tokenizer.readFloat();
        this.appendEllipticalArc(
            path,
            cursor.currentX,
            cursor.currentY,
            rx,
            ry,
            xAxisRotation,
            largeArcFlag,
            sweepFlag,
            targetX,
            targetY
        );
        cursor.currentX = targetX;
        cursor.currentY = targetY;
    }

    private void applyCubicCommand(NebulaPath path, PathTokenizer tokenizer, PathCursor cursor, float baseX, float baseY) {
        float control1X = baseX + tokenizer.readFloat();
        float control1Y = baseY + tokenizer.readFloat();
        cursor.controlX = baseX + tokenizer.readFloat();
        cursor.controlY = baseY + tokenizer.readFloat();
        cursor.currentX = baseX + tokenizer.readFloat();
        cursor.currentY = baseY + tokenizer.readFloat();
        path.cubicTo(control1X, control1Y, cursor.controlX, cursor.controlY, cursor.currentX, cursor.currentY);
    }

    private void applySmoothCubicCommand(NebulaPath path, PathTokenizer tokenizer, PathCursor cursor, float baseX, float baseY) {
        char prevUpper = Character.toUpperCase(cursor.previousCommand);
        boolean reflect = prevUpper == 'C' || prevUpper == 'S';
        float control1X = reflect ? 2.0F * cursor.currentX - cursor.controlX : cursor.currentX;
        float control1Y = reflect ? 2.0F * cursor.currentY - cursor.controlY : cursor.currentY;
        cursor.controlX = baseX + tokenizer.readFloat();
        cursor.controlY = baseY + tokenizer.readFloat();
        cursor.currentX = baseX + tokenizer.readFloat();
        cursor.currentY = baseY + tokenizer.readFloat();
        path.cubicTo(control1X, control1Y, cursor.controlX, cursor.controlY, cursor.currentX, cursor.currentY);
    }

    private void applySmoothQuadraticCommand(NebulaPath path, PathTokenizer tokenizer, PathCursor cursor, float baseX, float baseY) {
        char prevUpper = Character.toUpperCase(cursor.previousCommand);
        boolean reflect = prevUpper == 'Q' || prevUpper == 'T';
        cursor.controlX = reflect ? 2.0F * cursor.currentX - cursor.controlX : cursor.currentX;
        cursor.controlY = reflect ? 2.0F * cursor.currentY - cursor.controlY : cursor.currentY;
        cursor.currentX = baseX + tokenizer.readFloat();
        cursor.currentY = baseY + tokenizer.readFloat();
        path.quadraticTo(cursor.controlX, cursor.controlY, cursor.currentX, cursor.currentY);
    }

    private void appendEllipticalArc(
        NebulaPath path,
        float startX,
        float startY,
        float rawRx,
        float rawRy,
        float rotationDegrees,
        boolean largeArcFlag,
        boolean sweepFlag,
        float endX,
        float endY
    ) {
        if (startX == endX && startY == endY) {
            return;
        }
        if (rawRx == 0.0F || rawRy == 0.0F) {
            path.lineTo(endX, endY);
            return;
        }

        double phi = Math.toRadians((double) rotationDegrees);
        double cosPhi = Math.cos(phi);
        double sinPhi = Math.sin(phi);
        double dxHalf = (double) (startX - endX) / 2.0;
        double dyHalf = (double) (startY - endY) / 2.0;
        double x1Prime = cosPhi * dxHalf + sinPhi * dyHalf;
        double y1Prime = -sinPhi * dxHalf + cosPhi * dyHalf;

        double rx = (double) rawRx;
        double ry = (double) rawRy;
        double radiiCheck = x1Prime * x1Prime / (rx * rx) + y1Prime * y1Prime / (ry * ry);
        if (radiiCheck > 1.0) {
            rx = rx * Math.sqrt(radiiCheck);
            ry = ry * Math.sqrt(radiiCheck);
        }

        double rxSq = rx * rx;
        double rySq = ry * ry;
        double numerator = rxSq * rySq - rxSq * y1Prime * y1Prime - rySq * x1Prime * x1Prime;
        double denominator = rxSq * y1Prime * y1Prime + rySq * x1Prime * x1Prime;
        double centerFactor = Math.sqrt(Math.max(0.0, numerator / denominator));
        if (largeArcFlag == sweepFlag) {
            centerFactor = -centerFactor;
        }

        double cxPrime = centerFactor * rx * y1Prime / ry;
        double cyPrime = -centerFactor * ry * x1Prime / rx;
        double centerX = cosPhi * cxPrime - sinPhi * cyPrime + (double) (startX + endX) / 2.0;
        double centerY = sinPhi * cxPrime + cosPhi * cyPrime + (double) (startY + endY) / 2.0;

        double startVecX = (x1Prime - cxPrime) / rx;
        double startVecY = (y1Prime - cyPrime) / ry;
        double endVecX = (-x1Prime - cxPrime) / rx;
        double endVecY = (-y1Prime - cyPrime) / ry;
        double startAngle = this.signedVectorAngle(1.0, 0.0, startVecX, startVecY);
        double sweepAngle = this.signedVectorAngle(startVecX, startVecY, endVecX, endVecY);
        if (!sweepFlag && sweepAngle > 0.0) {
            sweepAngle -= FULL_CIRCLE_RADIANS;
        }
        if (sweepFlag && sweepAngle < 0.0) {
            sweepAngle += FULL_CIRCLE_RADIANS;
        }

        this.appendArcCubicSegments(path, centerX, centerY, rx, ry, cosPhi, sinPhi, startAngle, sweepAngle, endX, endY);
    }

    private void appendArcCubicSegments(
        NebulaPath path,
        double centerX,
        double centerY,
        double rx,
        double ry,
        double cosPhi,
        double sinPhi,
        double startAngle,
        double sweepAngle,
        float endX,
        float endY
    ) {
        int segmentCount = RangesKt.coerceAtLeast((int) Math.ceil(Math.abs(sweepAngle) / QUARTER_CIRCLE_RADIANS - ARC_SEGMENT_EPSILON), 1);
        double deltaAngle = sweepAngle / (double) segmentCount;
        double handleScale = CUBIC_BEZIER_ARC_FACTOR * Math.tan(deltaAngle / 4.0);
        double angle = startAngle;

        for (int i = 0; i < segmentCount; i++) {
            double nextAngle = angle + deltaAngle;
            double cosStart = Math.cos(angle);
            double sinStart = Math.sin(angle);
            double cosEnd = Math.cos(nextAngle);
            double sinEnd = Math.sin(nextAngle);
            double ctrl1UnitX = cosStart - handleScale * sinStart;
            double ctrl1UnitY = sinStart + handleScale * cosStart;
            double ctrl2UnitX = cosEnd + handleScale * sinEnd;
            double ctrl2UnitY = sinEnd - handleScale * cosEnd;

            float c1x = transformArcPointX(centerX, rx, cosPhi, ry, sinPhi, ctrl1UnitX, ctrl1UnitY);
            float c1y = transformArcPointY(centerY, rx, sinPhi, ry, cosPhi, ctrl1UnitX, ctrl1UnitY);
            float c2x = transformArcPointX(centerX, rx, cosPhi, ry, sinPhi, ctrl2UnitX, ctrl2UnitY);
            float c2y = transformArcPointY(centerY, rx, sinPhi, ry, cosPhi, ctrl2UnitX, ctrl2UnitY);
            float segEndX = i == segmentCount - 1 ? endX : transformArcPointX(centerX, rx, cosPhi, ry, sinPhi, cosEnd, sinEnd);
            float segEndY = i == segmentCount - 1 ? endY : transformArcPointY(centerY, rx, sinPhi, ry, cosPhi, cosEnd, sinEnd);

            path.cubicTo(c1x, c1y, c2x, c2y, segEndX, segEndY);
            angle = nextAngle;
        }
    }

    private double signedVectorAngle(double ux, double uy, double vx, double vy) {
        double dot = ux * vx + uy * vy;
        double norms = Math.hypot(ux, uy) * Math.hypot(vx, vy);
        double angle = Math.acos(RangesKt.coerceIn(dot / norms, -1.0, 1.0));
        if (ux * vy - uy * vx < 0.0) {
            angle = -angle;
        }
        return angle;
    }

    private static float transformArcPointX(
        double centerX,
        double rx,
        double cosPhi,
        double ry,
        double sinPhi,
        double unitX,
        double unitY
    ) {
        return (float) (centerX + rx * unitX * cosPhi - ry * unitY * sinPhi);
    }

    private static float transformArcPointY(
        double centerY,
        double rx,
        double sinPhi,
        double ry,
        double cosPhi,
        double unitX,
        double unitY
    ) {
        return (float) (centerY + rx * unitX * sinPhi + ry * unitY * cosPhi);
    }

    private static final class PathCursor {
        float currentX;
        float currentY;
        float subpathStartX;
        float subpathStartY;
        float controlX;
        float controlY;
        char previousCommand = ' ';
        char command = ' ';
    }

    public static final class PathTokenizer {
        public final String data;
        public int index;

        public PathTokenizer(String data) {
            this.data = data;
        }

        public void skipSeparators() {
            while (this.index < this.data.length()) {
                char current = this.data.charAt(this.index);
                if (!CharsKt.isWhitespace(current) && current != ',') {
                    break;
                }
                this.index++;
            }
        }

        public boolean isAtEnd() {
            this.skipSeparators();
            return this.index >= this.data.length();
        }

        public boolean hasNextNumber() {
            this.skipSeparators();
            if (this.index >= this.data.length()) {
                return false;
            }
            char ch = this.data.charAt(this.index);
            return Character.isDigit(ch) || ch == '-' || ch == '+' || ch == '.';
        }

        public float readFloat() {
            Float parsed = this.readFloatOrNull();
            if (parsed != null) {
                return parsed;
            }
            throw new IllegalArgumentException("Expected a number at " + this.index + " in path data");
        }

        public boolean readArcFlag() {
            this.skipSeparators();
            Character flagChar = StringsKt.getOrNull(this.data, this.index);
            if (flagChar == null) {
                throw new IllegalArgumentException("Expected a flag at " + this.index + " in path data");
            }
            this.index++;
            return flagChar == '1';
        }

        public Character readCommandOrNull() {
            this.skipSeparators();
            if (this.index >= this.data.length()) {
                return null;
            }
            char ch = this.data.charAt(this.index);
            if (Character.isLetter(ch) && ch != 'e' && ch != 'E') {
                this.index++;
                return ch;
            }
            return null;
        }

        public Float readFloatOrNull() {
            if (!this.hasNextNumber()) {
                return null;
            }
            int start = this.index;
            char first = this.data.charAt(this.index);
            if (first == '-' || first == '+') {
                this.index++;
            }

            boolean seenDecimal = false;
            while (this.index < this.data.length()) {
                char ch = this.data.charAt(this.index);
                if (Character.isDigit(ch)) {
                    this.index++;
                    continue;
                }
                if (ch == '.' && !seenDecimal) {
                    seenDecimal = true;
                    this.index++;
                    continue;
                }
                if (this.hasExponentAtCurrent(ch)) {
                    this.consumeExponentDigits();
                }
                break;
            }

            return StringsKt.toFloatOrNull(this.data.substring(start, this.index));
        }

        private boolean hasExponentAtCurrent(char ch) {
            if ((ch != 'e' && ch != 'E') || this.index + 1 >= this.data.length()) {
                return false;
            }
            char next = this.data.charAt(this.index + 1);
            return Character.isDigit(next) || next == '-' || next == '+';
        }

        private void consumeExponentDigits() {
            this.index += 2;
            while (this.index < this.data.length() && Character.isDigit(this.data.charAt(this.index))) {
                this.index++;
            }
        }
    }
}
