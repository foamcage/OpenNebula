package zip.nebula.client.ui.render.canvas;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.graphics.PathEffect;
import androidx.compose.ui.graphics.StampedPathEffectStyle;
import kotlin.collections.ArraysKt;
import kotlin.jvm.JvmField;
import kotlin.ranges.RangesKt;

public final class ComposePathEffectProcessor {

    public static final ComposePathEffectProcessor INSTANCE = new ComposePathEffectProcessor();

    // $VF: Could not properly define all variable types!
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public final ComposePathEffectProcessor.StateData resolvePathEffect(PathEffect pathEffect, NebulaPath nebulaPath, boolean flag, float floatVal) {
        return switch ((Object) (pathEffect)) {
         case zip.nebula.client.ui.render.canvas.NebulaPathEffect.CornerPathEffect _ -> {
                    NebulaPath nebulaPath2 = this.resolveComposePath(nebulaPath, ((NebulaPathEffect.CornerPathEffect) pathEffect).getThreshold());
                    if (nebulaPath2 != null) {
                        NebulaPath nebulaPath3 = nebulaPath2;
                        yield new ComposePathEffectProcessor.StateData(nebulaPath3, !flag);
                    } else {
                        yield null;
                    }
                }
         case zip.nebula.client.ui.render.canvas.NebulaPathEffect.DashPathEffect _ -> {
                    if (flag) {
                        NebulaPath nebulaPath4 = this.resolveComposePath(nebulaPath, (NebulaPathEffect.DashPathEffect) pathEffect, floatVal);
                        if (nebulaPath4 != null) {
                            NebulaPath nebulaPath5 = nebulaPath4;
                            yield new ComposePathEffectProcessor.StateData(nebulaPath5, false);
                        } else {
                            yield null;
                        }
                    } else {
                        yield null;
                    }
                }
         case zip.nebula.client.ui.render.canvas.NebulaPathEffect.StampedPathEffect _ -> {
                    NebulaPath nebulaPath6 = this.resolveComposePathAlt(nebulaPath, (NebulaPathEffect.StampedPathEffect) pathEffect, floatVal);
                    if (nebulaPath6 != null) {
                        NebulaPath nebulaPath7 = nebulaPath6;
                        yield new ComposePathEffectProcessor.StateData(nebulaPath7, true);
                    } else {
                        yield null;
                    }
                }
         case zip.nebula.client.ui.render.canvas.NebulaPathEffect.ChainedPathEffect _ -> {
                    ComposePathEffectProcessor.StateData stateData;
                    NebulaPath nebulaPath8;
                    label44: {
                        stateData = this.resolvePathEffect(((NebulaPathEffect.ChainedPathEffect) pathEffect).getActivePathEffect(), nebulaPath, flag, floatVal);
                        if (stateData != null) {
                            nebulaPath8 = stateData.getComposePath();
                            if (nebulaPath8 != null) {
                                break label44;
                            }
                        }
                        nebulaPath8 = nebulaPath;
                    }
                    NebulaPath nebulaPath9 = nebulaPath8;
                    boolean matched = stateData != null ? !stateData.isEnabled() : flag;
                    ComposePathEffectProcessor.StateData _res = this.resolvePathEffect(((NebulaPathEffect.ChainedPathEffect) pathEffect).getPathEffect(), nebulaPath9, matched, floatVal);
                    yield _res != null ? _res : stateData;
                }
         case null, default -> null;
      };
    }

    private NebulaPath resolveComposePath(NebulaPath nebulaPath, float floatVal) {
        if (!(floatVal > 0.0F)) {
            return null;
        } else {
            NebulaPath nebulaPath2 = new NebulaPath();
            byte sizeDp = 0;
            sizeDp = -1;
            float amount = 0.0F;
            float amount2 = 0.0F;
            float amount3 = 0.0F;
            float amount4 = 0.0F;
            float amount5 = 0.0F;
            float amount6 = 0.0F;
            float amount7 = 0.0F;
            float amount8 = 0.0F;
            boolean flag = false;
            flag = true;
            NebulaPath nebulaPath3 = nebulaPath;
            byte[] rect = nebulaPath.getRect();
            float[] scaleArray = nebulaPath.getScaleArray();
            float[] floatVals = new float[8];
            int idx = 0;
            float amount9 = 0.0F;
            float amount10 = 0.0F;
            float amount11 = 0.0F;
            float amount12 = 0.0F;
            int index = 0;
            for (int i = nebulaPath.getCounter(); index < i; index++) {
                byte sizeDp2 = rect[index];
                if (sizeDp2 == 0) {
                    amount11 = scaleArray[idx * 2];
                    amount12 = scaleArray[idx * 2 + 1];
                    idx++;
                    amount9 = amount11;
                    amount10 = amount12;
                    boolean matched = false;
                    for (int j = index + 1; j < nebulaPath3.getCounter() && rect[j] != 0; j++) {
                        if (rect[j] == 4) {
                            matched = true;
                        }
                    }
                    floatVals[0] = amount11;
                    floatVals[1] = amount12;
                    if (sizeDp2 == 0) {
                        if (sizeDp == 1) {
                            nebulaPath2.lineTo(amount3, amount4);
                        }
                        if (matched) {
                            amount = floatVals[0];
                            amount2 = floatVals[1];
                            flag = false;
                        } else {
                            nebulaPath2.moveTo(floatVals[0], floatVals[1]);
                            flag = true;
                        }
                    } else if (sizeDp2 == 1) {
                        float amount13 = floatVals[2] - floatVals[0];
                        float amount14 = floatVals[3] - floatVals[1];
                        float amount15 = (float) Math.sqrt((double) (amount13 * amount13 + amount14 * amount14));
                        boolean matched2 = amount15 > floatVal * (float) 2;
                        float amount16 = matched2 ? floatVal / amount15 : 0.5F;
                        amount7 = amount13 * amount16;
                        amount8 = amount14 * amount16;
                        if (!flag) {
                            nebulaPath2.moveTo(amount + amount7, amount2 + amount8);
                        } else {
                            nebulaPath2.quadraticTo(floatVals[0], floatVals[1], floatVals[0] + amount7, floatVals[1] + amount8);
                        }
                        if (matched2) {
                            nebulaPath2.lineTo(floatVals[2] - amount7, floatVals[3] - amount8);
                        }
                        amount3 = floatVals[2];
                        amount4 = floatVals[3];
                        flag = true;
                        if (sizeDp == 0) {
                            amount5 = amount7;
                            amount6 = amount8;
                        }
                    } else if (sizeDp2 != 2 && sizeDp2 != 3) {
                        if (sizeDp2 == 4) {
                            if (amount5 != 0.0F || amount6 != 0.0F) {
                                nebulaPath2.quadraticTo(amount3, amount4, amount3 + amount5, amount4 + amount6);
                            }
                            nebulaPath2.close();
                            flag = false;
                        }
                    } else {
                        if (!flag) {
                            nebulaPath2.moveTo(floatVals[0], floatVals[1]);
                            flag = true;
                        }
                        if (sizeDp2 == 2) {
                            nebulaPath2.quadraticTo(floatVals[2], floatVals[3], floatVals[4], floatVals[5]);
                            amount3 = floatVals[4];
                            amount4 = floatVals[5];
                        } else {
                            nebulaPath2.cubicTo(floatVals[2], floatVals[3], floatVals[4], floatVals[5], floatVals[6], floatVals[7]);
                            amount3 = floatVals[6];
                            amount4 = floatVals[7];
                        }
                        if (sizeDp == 0) {
                            amount5 = 0.0F;
                            amount6 = 0.0F;
                        }
                    }
                    sizeDp = sizeDp2;
                } else if (sizeDp2 == 4) {
                    if (amount9 != amount11 || amount10 != amount12) {
                        floatVals[0] = amount9;
                        floatVals[1] = amount10;
                        floatVals[2] = amount11;
                        floatVals[3] = amount12;
                        boolean matched3 = false;
                        byte sizeDp3 = 1;
                        if (sizeDp3 == 0) {
                            if (sizeDp == 1) {
                                nebulaPath2.lineTo(amount3, amount4);
                            }
                            if (matched3) {
                                amount = floatVals[0];
                                amount2 = floatVals[1];
                                flag = false;
                            } else {
                                nebulaPath2.moveTo(floatVals[0], floatVals[1]);
                                flag = true;
                            }
                        } else if (sizeDp3 == 1) {
                            float amount17 = floatVals[2] - floatVals[0];
                            float amount18 = floatVals[3] - floatVals[1];
                            float amount19 = (float) Math.sqrt((double) (amount17 * amount17 + amount18 * amount18));
                            boolean matched4 = amount19 > floatVal * (float) 2;
                            float amount20 = matched4 ? floatVal / amount19 : 0.5F;
                            amount7 = amount17 * amount20;
                            amount8 = amount18 * amount20;
                            if (!flag) {
                                nebulaPath2.moveTo(amount + amount7, amount2 + amount8);
                            } else {
                                nebulaPath2.quadraticTo(floatVals[0], floatVals[1], floatVals[0] + amount7, floatVals[1] + amount8);
                            }
                            if (matched4) {
                                nebulaPath2.lineTo(floatVals[2] - amount7, floatVals[3] - amount8);
                            }
                            amount3 = floatVals[2];
                            amount4 = floatVals[3];
                            flag = true;
                            if (sizeDp == 0) {
                                amount5 = amount7;
                                amount6 = amount8;
                            }
                        } else if (sizeDp3 != 2 && sizeDp3 != 3) {
                            if (sizeDp3 == 4) {
                                if (amount5 != 0.0F || amount6 != 0.0F) {
                                    nebulaPath2.quadraticTo(amount3, amount4, amount3 + amount5, amount4 + amount6);
                                }
                                nebulaPath2.close();
                                flag = false;
                            }
                        } else {
                            if (!flag) {
                                nebulaPath2.moveTo(floatVals[0], floatVals[1]);
                                flag = true;
                            }
                            if (sizeDp3 == 2) {
                                nebulaPath2.quadraticTo(floatVals[2], floatVals[3], floatVals[4], floatVals[5]);
                                amount3 = floatVals[4];
                                amount4 = floatVals[5];
                            } else {
                                nebulaPath2.cubicTo(floatVals[2], floatVals[3], floatVals[4], floatVals[5], floatVals[6], floatVals[7]);
                                amount3 = floatVals[6];
                                amount4 = floatVals[7];
                            }
                            if (sizeDp == 0) {
                                amount5 = 0.0F;
                                amount6 = 0.0F;
                            }
                        }
                        sizeDp = sizeDp3;
                    }
                    amount9 = amount11;
                    amount10 = amount12;
                    boolean matched5 = false;
                    if (sizeDp2 == 0) {
                        if (sizeDp == 1) {
                            nebulaPath2.lineTo(amount3, amount4);
                        }
                        if (matched5) {
                            amount = floatVals[0];
                            amount2 = floatVals[1];
                            flag = false;
                        } else {
                            nebulaPath2.moveTo(floatVals[0], floatVals[1]);
                            flag = true;
                        }
                    } else if (sizeDp2 == 1) {
                        float amount21 = floatVals[2] - floatVals[0];
                        float amount22 = floatVals[3] - floatVals[1];
                        float amount23 = (float) Math.sqrt((double) (amount21 * amount21 + amount22 * amount22));
                        boolean matched6 = amount23 > floatVal * (float) 2;
                        float amount24 = matched6 ? floatVal / amount23 : 0.5F;
                        amount7 = amount21 * amount24;
                        amount8 = amount22 * amount24;
                        if (!flag) {
                            nebulaPath2.moveTo(amount + amount7, amount2 + amount8);
                        } else {
                            nebulaPath2.quadraticTo(floatVals[0], floatVals[1], floatVals[0] + amount7, floatVals[1] + amount8);
                        }
                        if (matched6) {
                            nebulaPath2.lineTo(floatVals[2] - amount7, floatVals[3] - amount8);
                        }
                        amount3 = floatVals[2];
                        amount4 = floatVals[3];
                        flag = true;
                        if (sizeDp == 0) {
                            amount5 = amount7;
                            amount6 = amount8;
                        }
                    } else if (sizeDp2 != 2 && sizeDp2 != 3) {
                        if (sizeDp2 == 4) {
                            if (amount5 != 0.0F || amount6 != 0.0F) {
                                nebulaPath2.quadraticTo(amount3, amount4, amount3 + amount5, amount4 + amount6);
                            }
                            nebulaPath2.close();
                            flag = false;
                        }
                    } else {
                        if (!flag) {
                            nebulaPath2.moveTo(floatVals[0], floatVals[1]);
                            flag = true;
                        }
                        if (sizeDp2 == 2) {
                            nebulaPath2.quadraticTo(floatVals[2], floatVals[3], floatVals[4], floatVals[5]);
                            amount3 = floatVals[4];
                            amount4 = floatVals[5];
                        } else {
                            nebulaPath2.cubicTo(floatVals[2], floatVals[3], floatVals[4], floatVals[5], floatVals[6], floatVals[7]);
                            amount3 = floatVals[6];
                            amount4 = floatVals[7];
                        }
                        if (sizeDp == 0) {
                            amount5 = 0.0F;
                            amount6 = 0.0F;
                        }
                    }
                    sizeDp = sizeDp2;
                } else {
                    int index2 = sizeDp2 == 1 ? 1 : (sizeDp2 == 2 ? 2 : 3);
                    floatVals[0] = amount9;
                    floatVals[1] = amount10;
                    for (int k = 0; k < index2; k++) {
                        floatVals[2 + k * 2] = scaleArray[(idx + k) * 2];
                        floatVals[3 + k * 2] = scaleArray[(idx + k) * 2 + 1];
                    }
                    idx += index2;
                    amount9 = floatVals[index2 * 2];
                    amount10 = floatVals[index2 * 2 + 1];
                    boolean matched7 = false;
                    if (sizeDp2 == 0) {
                        if (sizeDp == 1) {
                            nebulaPath2.lineTo(amount3, amount4);
                        }
                        if (matched7) {
                            amount = floatVals[0];
                            amount2 = floatVals[1];
                            flag = false;
                        } else {
                            nebulaPath2.moveTo(floatVals[0], floatVals[1]);
                            flag = true;
                        }
                    } else if (sizeDp2 == 1) {
                        float amount25 = floatVals[2] - floatVals[0];
                        float amount26 = floatVals[3] - floatVals[1];
                        float amount27 = (float) Math.sqrt((double) (amount25 * amount25 + amount26 * amount26));
                        boolean matched8 = amount27 > floatVal * (float) 2;
                        float amount28 = matched8 ? floatVal / amount27 : 0.5F;
                        amount7 = amount25 * amount28;
                        amount8 = amount26 * amount28;
                        if (!flag) {
                            nebulaPath2.moveTo(amount + amount7, amount2 + amount8);
                        } else {
                            nebulaPath2.quadraticTo(floatVals[0], floatVals[1], floatVals[0] + amount7, floatVals[1] + amount8);
                        }
                        if (matched8) {
                            nebulaPath2.lineTo(floatVals[2] - amount7, floatVals[3] - amount8);
                        }
                        amount3 = floatVals[2];
                        amount4 = floatVals[3];
                        flag = true;
                        if (sizeDp == 0) {
                            amount5 = amount7;
                            amount6 = amount8;
                        }
                    } else if (sizeDp2 != 2 && sizeDp2 != 3) {
                        if (sizeDp2 == 4) {
                            if (amount5 != 0.0F || amount6 != 0.0F) {
                                nebulaPath2.quadraticTo(amount3, amount4, amount3 + amount5, amount4 + amount6);
                            }
                            nebulaPath2.close();
                            flag = false;
                        }
                    } else {
                        if (!flag) {
                            nebulaPath2.moveTo(floatVals[0], floatVals[1]);
                            flag = true;
                        }
                        if (sizeDp2 == 2) {
                            nebulaPath2.quadraticTo(floatVals[2], floatVals[3], floatVals[4], floatVals[5]);
                            amount3 = floatVals[4];
                            amount4 = floatVals[5];
                        } else {
                            nebulaPath2.cubicTo(floatVals[2], floatVals[3], floatVals[4], floatVals[5], floatVals[6], floatVals[7]);
                            amount3 = floatVals[6];
                            amount4 = floatVals[7];
                        }
                        if (sizeDp == 0) {
                            amount5 = 0.0F;
                            amount6 = 0.0F;
                        }
                    }
                    sizeDp = sizeDp2;
                }
            }
            if (flag && sizeDp != -1) {
                nebulaPath2.lineTo(amount3, amount4);
            }
            return nebulaPath2;
        }
    }

    private NebulaPath resolveComposePath(NebulaPath nebulaPath, NebulaPathEffect.DashPathEffect dashPathEffect, float floatVal) {
        float[] scaleArray = dashPathEffect.getScaleArray();
        if (scaleArray.length >= 2 && scaleArray.length % 2 == 0) {
            float[] floatVals = scaleArray;
            int idx = 0;
            int length = scaleArray.length;
            boolean flag;
            flag = false;
            for (; idx < length; idx++) {
                float amount = floatVals[idx];
                if (!(amount >= 0.0F) || !(Math.abs(amount) <= Float.MAX_VALUE)) {
                    flag = true;
                    break;
                }
                }
            if (flag) {
                return null;
            } else {
                float amount2 = ArraysKt.sum(scaleArray);
                if (amount2 > 0.0F && Math.abs(amount2) <= Float.MAX_VALUE) {
                    float threshold = dashPathEffect.getThreshold();
                    if (threshold < 0.0F) {
                        float amount3 = -threshold;
                        if (amount3 > amount2) {
                            amount3 %= amount2;
                        }
                        threshold = amount2 - amount3;
                        if (threshold == amount2) {
                            threshold = 0.0F;
                        }
                    } else if (threshold >= amount2) {
                        threshold %= amount2;
                    }
                    idx = 0;
                    float amount4 = scaleArray[0];
                    float amount5 = threshold;
                    int index = 0;
                    for (int i = scaleArray.length; index < i; index++) {
                        float amount6 = scaleArray[index];
                        if (!(amount5 > amount6) && (amount5 != amount6 || amount6 == 0.0F)) {
                            idx = index;
                            amount4 = amount6 - amount5;
                            break;
                        }
                        amount5 -= amount6;
                    }
                    NebulaPath nebulaPath2 = new NebulaPath();
                    PathContourMeasure.ContourBuilder contourBuilder = new PathContourMeasure.ContourBuilder(nebulaPath, false, 0.05F / RangesKt.coerceAtLeast(floatVal, 0.001F));
                    double value = 0.0;
                    while (true) {
                        PathContourMeasure pathContourMeasure = contourBuilder.nextContour();
                        if (pathContourMeasure == null) {
                            return nebulaPath2;
                        }
                        PathContourMeasure pathContourMeasure2 = pathContourMeasure;
                        float totalLength = pathContourMeasure2.getTotalLength();
                        value += (double) totalLength * (double) (scaleArray.length / 2) / (double) amount2;
                        if (value > 1000000.0) {
                            return null;
                        }
                        boolean isClosed = pathContourMeasure2.isClosed();
                        boolean matched = false;
                        int index2 = idx;
                        double value2 = 0.0;
                        for (double value3 = (double) amount4; value2 < (double) totalLength; value3 = (double) scaleArray[index2]) {
                            matched = false;
                            if (index2 % 2 == 0 && !isClosed) {
                                matched = true;
                                pathContourMeasure2.extractSegment((float) value2, (float) (value2 + value3), nebulaPath2, true);
                            }
                            value2 += value3;
                            isClosed = false;
                            if (++index2 == scaleArray.length) {
                                index2 = 0;
                            }
                        }
                        if (pathContourMeasure2.isClosed() && idx % 2 == 0 && amount4 >= 0.0F) {
                            pathContourMeasure2.extractSegment(0.0F, amount4, nebulaPath2, !matched);
                        }
                    }
                } else {
                    return null;
                }
            }
        } else {
            return null;
        }
    }

    private NebulaPath resolveComposePathAlt(NebulaPath nebulaPath, NebulaPathEffect.StampedPathEffect stampedPathEffect, float floatVal) {
        NebulaPath path = (NebulaPath) stampedPathEffect.getPath();
        float threshold = stampedPathEffect.getThreshold();
        if (threshold > 0.0F && Math.abs(threshold) <= Float.MAX_VALUE && !path.isEmpty()) {
            float activeThreshold = stampedPathEffect.getActiveThreshold();
            if (activeThreshold < 0.0F) {
                activeThreshold = -activeThreshold;
                if (activeThreshold > threshold) {
                    activeThreshold %= threshold;
                }
            } else {
                if (activeThreshold > threshold) {
                    activeThreshold %= threshold;
                }
                activeThreshold = threshold - activeThreshold;
            }
            if (activeThreshold >= threshold) {
                activeThreshold = 0.0F;
            }
            NebulaPath nebulaPath2 = new NebulaPath();
            float[] floatVals = new float[4];
            PathContourMeasure.ContourBuilder contourBuilder = new PathContourMeasure.ContourBuilder(nebulaPath, false, 0.05F / RangesKt.coerceAtLeast(floatVal, 0.001F));
            int idx;
            do {
                PathContourMeasure pathContourMeasure = contourBuilder.nextContour();
                if (pathContourMeasure == null) {
                    return nebulaPath2;
                }
                PathContourMeasure pathContourMeasure2 = pathContourMeasure;
                float totalLength = pathContourMeasure2.getTotalLength();
                float amount = activeThreshold;
                for (idx = 100000; amount < totalLength; amount += threshold) {
                    if (--idx < 0) {
                        break;
                    }
                    int counter = stampedPathEffect.getCounter();
                    if (ComposeGraphicsReflectBridge.StampedPathEffectStyle_equals_impl0(counter, ComposeGraphicsReflectBridge.StampedPathEffectStyle$Companion_getTranslate_Ypspkwk(StampedPathEffectStyle.Companion))) {
                        if (pathContourMeasure2.samplePositionAndTangent(amount, floatVals)) {
                            this.processComposePath(nebulaPath2, path, 1.0F, 0.0F, 0.0F, 1.0F, floatVals[0], floatVals[1]);
                        }
                    } else if (ComposeGraphicsReflectBridge.StampedPathEffectStyle_equals_impl0(counter, ComposeGraphicsReflectBridge.StampedPathEffectStyle$Companion_getRotate_Ypspkwk(StampedPathEffectStyle.Companion))) {
                        if (pathContourMeasure2.samplePositionAndTangent(amount, floatVals)) {
                            this.processComposePath(nebulaPath2, path, floatVals[2], floatVals[3], -floatVals[3], floatVals[2], floatVals[0], floatVals[1]);
                        }
                    } else {
                        this.processComposePath(nebulaPath2, path, pathContourMeasure2, amount);
                    }
                }
            } while (idx >= 0);
            return null;
        } else {
            return null;
        }
    }

    private void processComposePath(NebulaPath nebulaPath, NebulaPath nebulaPath2, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6) {
        byte[] rect = nebulaPath2.getRect();
        float[] scaleArray = nebulaPath2.getScaleArray();
        int idx = 0;
        int index = 0;
        for (int i = nebulaPath2.getCounter(); index < i; index++) {
            byte sizeDp = rect[index];
            if (sizeDp == 0) {
                nebulaPath.moveTo(resolveFactor(floatVal, scaleArray, floatVal3, floatVal5, idx), resolveFactorPrimary(floatVal2, scaleArray, floatVal4, floatVal6, idx));
                idx++;
            } else if (sizeDp == 1) {
                nebulaPath.lineTo(resolveFactor(floatVal, scaleArray, floatVal3, floatVal5, idx), resolveFactorPrimary(floatVal2, scaleArray, floatVal4, floatVal6, idx));
                idx++;
            } else if (sizeDp == 2) {
                nebulaPath.quadraticTo(resolveFactor(floatVal, scaleArray, floatVal3, floatVal5, idx), resolveFactorPrimary(floatVal2, scaleArray, floatVal4, floatVal6, idx), resolveFactor(floatVal, scaleArray, floatVal3, floatVal5, idx + 1), resolveFactorPrimary(floatVal2, scaleArray, floatVal4, floatVal6, idx + 1));
                idx += 2;
            } else if (sizeDp == 3) {
                nebulaPath.cubicTo(resolveFactor(floatVal, scaleArray, floatVal3, floatVal5, idx), resolveFactorPrimary(floatVal2, scaleArray, floatVal4, floatVal6, idx), resolveFactor(floatVal, scaleArray, floatVal3, floatVal5, idx + 1), resolveFactorPrimary(floatVal2, scaleArray, floatVal4, floatVal6, idx + 1), resolveFactor(floatVal, scaleArray, floatVal3, floatVal5, idx + 2), resolveFactorPrimary(floatVal2, scaleArray, floatVal4, floatVal6, idx + 2));
                idx += 3;
            } else {
                nebulaPath.close();
            }
        }
    }

    private void processComposePath(NebulaPath nebulaPath, NebulaPath nebulaPath2, PathContourMeasure pathContourMeasure, float floatVal) {
        float[] floatVals = new float[4];
        float[] floatVals2 = new float[6];
        NebulaPath nebulaPath3 = nebulaPath2;
        byte[] rect = nebulaPath2.getRect();
        float[] scaleArray = nebulaPath2.getScaleArray();
        float[] floatVals3 = new float[8];
        int idx = 0;
        float amount = 0.0F;
        float amount2 = 0.0F;
        float amount3 = 0.0F;
        float amount4 = 0.0F;
        int index = 0;
        for (int i = nebulaPath2.getCounter(); index < i; index++) {
            byte sizeDp = rect[index];
            if (sizeDp == 0) {
                amount3 = scaleArray[idx * 2];
                amount4 = scaleArray[idx * 2 + 1];
                idx++;
                amount = amount3;
                amount2 = amount4;
                for (int j = index + 1; j < nebulaPath3.getCounter() && rect[j] != 0; j++) {
                    if (rect[j] == 4) {
                    }
                }
                floatVals3[0] = amount3;
                floatVals3[1] = amount4;
                if (sizeDp == 0) {
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 1, 0)) {
                        nebulaPath.moveTo(floatVals2[0], floatVals2[1]);
                    }
                } else if (sizeDp == 1) {
                    float[] floatVals4 = new float[] { (floatVals3[0] + floatVals3[2]) / 2.0F, (floatVals3[1] + floatVals3[3]) / 2.0F, floatVals3[2], floatVals3[3] };
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals4, 2, 0)) {
                        nebulaPath.quadraticTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3]);
                    }
                } else if (sizeDp == 2) {
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 2, 2)) {
                        nebulaPath.quadraticTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3]);
                    }
                } else if (sizeDp == 3) {
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 3, 2)) {
                        nebulaPath.cubicTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3], floatVals2[4], floatVals2[5]);
                    }
                } else if (sizeDp == 4) {
                    nebulaPath.close();
                }
            } else if (sizeDp == 4) {
                if (amount != amount3 || amount2 != amount4) {
                    floatVals3[0] = amount;
                    floatVals3[1] = amount2;
                    floatVals3[2] = amount3;
                    floatVals3[3] = amount4;
                    byte sizeDp2 = 1;
                    if (sizeDp2 == 0) {
                        if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 1, 0)) {
                            nebulaPath.moveTo(floatVals2[0], floatVals2[1]);
                        }
                    } else if (sizeDp2 == 1) {
                        float[] floatVals5 = new float[] { (floatVals3[0] + floatVals3[2]) / 2.0F, (floatVals3[1] + floatVals3[3]) / 2.0F, floatVals3[2], floatVals3[3] };
                        if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals5, 2, 0)) {
                            nebulaPath.quadraticTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3]);
                        }
                    } else if (sizeDp2 == 2) {
                        if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 2, 2)) {
                            nebulaPath.quadraticTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3]);
                        }
                    } else if (sizeDp2 == 3) {
                        if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 3, 2)) {
                            nebulaPath.cubicTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3], floatVals2[4], floatVals2[5]);
                        }
                    } else if (sizeDp2 == 4) {
                        nebulaPath.close();
                    }
                }
                amount = amount3;
                amount2 = amount4;
                if (sizeDp == 0) {
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 1, 0)) {
                        nebulaPath.moveTo(floatVals2[0], floatVals2[1]);
                    }
                } else if (sizeDp == 1) {
                    float[] floatVals6 = new float[] { (floatVals3[0] + floatVals3[2]) / 2.0F, (floatVals3[1] + floatVals3[3]) / 2.0F, floatVals3[2], floatVals3[3] };
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals6, 2, 0)) {
                        nebulaPath.quadraticTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3]);
                    }
                } else if (sizeDp == 2) {
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 2, 2)) {
                        nebulaPath.quadraticTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3]);
                    }
                } else if (sizeDp == 3) {
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 3, 2)) {
                        nebulaPath.cubicTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3], floatVals2[4], floatVals2[5]);
                    }
                } else if (sizeDp == 4) {
                    nebulaPath.close();
                }
            } else {
                int index2 = sizeDp == 1 ? 1 : (sizeDp == 2 ? 2 : 3);
                floatVals3[0] = amount;
                floatVals3[1] = amount2;
                for (int k = 0; k < index2; k++) {
                    floatVals3[2 + k * 2] = scaleArray[(idx + k) * 2];
                    floatVals3[3 + k * 2] = scaleArray[(idx + k) * 2 + 1];
                }
                idx += index2;
                amount = floatVals3[index2 * 2];
                amount2 = floatVals3[index2 * 2 + 1];
                if (sizeDp == 0) {
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 1, 0)) {
                        nebulaPath.moveTo(floatVals2[0], floatVals2[1]);
                    }
                } else if (sizeDp == 1) {
                    float[] floatVals7 = new float[] { (floatVals3[0] + floatVals3[2]) / 2.0F, (floatVals3[1] + floatVals3[3]) / 2.0F, floatVals3[2], floatVals3[3] };
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals7, 2, 0)) {
                        nebulaPath.quadraticTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3]);
                    }
                } else if (sizeDp == 2) {
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 2, 2)) {
                        nebulaPath.quadraticTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3]);
                    }
                } else if (sizeDp == 3) {
                    if (isState(pathContourMeasure, floatVal, floatVals, floatVals2, floatVals3, 3, 2)) {
                        nebulaPath.cubicTo(floatVals2[0], floatVals2[1], floatVals2[2], floatVals2[3], floatVals2[4], floatVals2[5]);
                    }
                } else if (sizeDp == 4) {
                    nebulaPath.close();
                }
            }
        }
    }

    private static final float resolveFactor(float floatVal, float[] floatVals, float floatVal2, float floatVal3, int idx) {
        return floatVal * floatVals[idx * 2] + floatVal2 * floatVals[idx * 2 + 1] + floatVal3;
    }

    private static final float resolveFactorPrimary(float floatVal, float[] floatVals, float floatVal2, float floatVal3, int idx) {
        return floatVal * floatVals[idx * 2] + floatVal2 * floatVals[idx * 2 + 1] + floatVal3;
    }

    private static final boolean isState(PathContourMeasure pathContourMeasure, float floatVal, float[] floatVals, float[] floatVals2, float[] floatVals3, int idx, int index) {
        for (int i = 0; i < idx; i++) {
            float amount = floatVals3[index + i * 2];
            float amount2 = floatVals3[index + i * 2 + 1];
            if (!pathContourMeasure.samplePositionAndTangent(floatVal + amount, floatVals)) {
                return false;
            }
            floatVals2[i * 2] = floatVals[0] - amount2 * floatVals[3];
            floatVals2[i * 2 + 1] = floatVals[1] + amount2 * floatVals[2];
        }
        return true;
    }

    public static final class StateData {

        public final NebulaPath composePath;

        public final boolean enabled;


        public StateData(NebulaPath composePath2, boolean enabled2) {
            this.composePath = composePath2;
            this.enabled = enabled2;
        }

        public final NebulaPath getComposePath() {
            return this.composePath;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }
    }
}
