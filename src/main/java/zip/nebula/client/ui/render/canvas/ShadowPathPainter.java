package zip.nebula.client.ui.render.canvas;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.geometry.RoundRect;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.ColorFilter;
import androidx.compose.ui.graphics.Outline;
import androidx.compose.ui.graphics.Outline.Generic;
import androidx.compose.ui.graphics.Outline.Rectangle;
import androidx.compose.ui.graphics.Outline.Rounded;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PathFillType;
import androidx.compose.ui.graphics.PathOperation;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.StrokeJoin;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.unit.LayoutDirection;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.JvmStatic;
import kotlin.ranges.RangesKt;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
import zip.nebula.client.ui.render.world.NebulaRenderEffect;
import zip.nebula.client.ui.render.world.PolygonContour;
public final class ShadowPathPainter {

    public static final ShadowPathPainter INSTANCE = new ShadowPathPainter();

    private NebulaPath dilatePath(NebulaPath nebulaPath, float floatVal) {
        if (floatVal <= 0.0F) {
            return nebulaPath;
        } else {
            NebulaPath nebulaPath2 = new NebulaPath();
            for (PolygonContour polygonContour : ((Iterable<PolygonContour>)(PathStrokeTessellator.INSTANCE.tessellateStroke(PathFlattener.flattenWithDefaults(PathFlattener.INSTANCE, nebulaPath, 0.1F, null, 4, null), floatVal * 2.0F, ComposeGraphics.strokeCapButt(), ComposeGraphics.strokeJoinRound(), 4.0F, 0.1F)))) {
                nebulaPath2.moveTo(polygonContour.getFactorArray()[0], polygonContour.getPrimaryFactorArray()[0]);
                int idx = 1;
                for (int i = polygonContour.getCount(); idx < i; idx++) {
                    nebulaPath2.lineTo(polygonContour.getFactorArray()[idx], polygonContour.getPrimaryFactorArray()[idx]);
                }
                nebulaPath2.close();
            }
            NebulaPath nebulaPath3 = new NebulaPath();
            nebulaPath3.op_N5in7k0(nebulaPath, nebulaPath2, ComposeGraphicsReflectBridge.PathOperation$Companion_getUnion_b3I0S0c(PathOperation.Companion));
            return nebulaPath3;
        }
    }

    @JvmStatic
    public static final boolean drawInnerShadow(DrawScope drawScope, Shape shape, Shadow shadow, float floatVal, ColorFilter colorFilter, LayoutDirection layoutDirection) {
        Rect rect = null;
        Canvas canvas = drawScope.getDrawContext().getCanvas();
        if (!(canvas instanceof NebulaCanvasBase)) {
            return false;
        } else {
            NebulaCanvasBase nebulaCanvasBase = (canvas instanceof NebulaCanvasBase ? (NebulaCanvasBase) canvas : null);
            float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeGraphicsReflectBridge.Shadow_getRadius_D9Ej5fM(shadow));
            float pxValue2 = ComposeGraphics.drawScopeToPx(drawScope, ComposeGraphicsReflectBridge.Shadow_getSpread_D9Ej5fM(shadow));
            float pxValue3 = ComposeGraphics.drawScopeToPx(drawScope, ComposeTextUnitReflectBridge.DpOffset_getX_D9Ej5fM(ComposeGraphicsReflectBridge.Shadow_getOffset_RKDOV3M(shadow)));
            float pxValue4 = ComposeGraphics.drawScopeToPx(drawScope, ComposeTextUnitReflectBridge.DpOffset_getY_D9Ej5fM(ComposeGraphicsReflectBridge.Shadow_getOffset_RKDOV3M(shadow)));
            Outline outline = ComposeGraphicsReflectBridge.Shape_createOutline_Pq9zytI(shape, ComposeGraphics.drawScopeSize(drawScope), layoutDirection, drawScope);
            NebulaPath nebulaPath = new NebulaPath();
            NebulaPath nebulaPath2 = new NebulaPath();
            switch ((Object) (outline)) {
               case androidx.compose.ui.graphics.Outline.Rectangle _ -> {
      label29: {
                        nebulaPath.addRect(((Rectangle) outline).getRect());
                        Rect rect2 = ((Rectangle) outline).getRect().deflate(pxValue2);
                        if (!(rect2.getRight() - rect2.getLeft() < 0.0F)) {
                            if (!(rect2.getBottom() - rect2.getTop() < 0.0F)) {
                                rect = rect2;
                                break label29;
                            }
                        }
                        rect = ComposeTextUnitReflectBridge.RectKt_Rect_0a9Yr6o(ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(rect2), ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(rect2));
                    }
      nebulaPath2.addRect(rect);
               }
               case androidx.compose.ui.graphics.Outline.Rounded _ -> {
      RoundRect roundRect = ((Rounded) outline).getRoundRect();
      nebulaPath.addRoundRect(roundRect);
      float amount = Math.max(roundRect.getLeft() + pxValue2, roundRect.getRight() - pxValue2);
      float amount2 = Math.max(roundRect.getTop() + pxValue2, roundRect.getBottom() - pxValue2);
      nebulaPath2.addRoundRect(KotlinReflectBridge.newSynthetic(RoundRect.class, "(FFFFJJJJLkotlin/jvm/internal/DefaultConstructorMarker;)V", roundRect.getLeft() + pxValue2, roundRect.getTop() + pxValue2, amount, amount2, ComposeUnits.roundRectTopLeftCornerRadius(roundRect), ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect), ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect), ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect), null));
               }
               case androidx.compose.ui.graphics.Outline.Generic _ -> {
      if (pxValue2 > 0.0F) {
                        return false;
                    }
      ComposeGraphicsReflectBridge.Path_addPath_Uv8p0NA$default(nebulaPath, ((Generic) outline).getPath(), 0L, 2, null);
      ComposeGraphicsReflectBridge.Path_addPath_Uv8p0NA$default(nebulaPath2, ((Generic) outline).getPath(), 0L, 2, null);
               }
               case null, default -> {
      throw new NoWhenBranchMatchedException();
               }
            }
            float amount3 = 3.0F * NebulaRenderEffect.COMPANION.resolveCompanion(pxValue) + Math.abs(pxValue3) + Math.abs(pxValue4) + 2.0F;
            NebulaPath nebulaPath3 = new NebulaPath();
            float amount4 = -amount3;
            float amount5 = -amount3;
            long val = ComposeGraphics.drawScopeSize(drawScope);
            int idx = (int) (val >> 32);
            float amount6 = Float.intBitsToFloat(idx) + amount3;
            val = ComposeGraphics.drawScopeSize(drawScope);
            idx = (int) (val & 4294967295L);
            nebulaPath3.addRect(new Rect(amount4, amount5, amount6, Float.intBitsToFloat(idx) + amount3));
            Path path = nebulaPath2;
            long val2 = (long) Float.floatToRawIntBits(pxValue3);
            long val3 = (long) Float.floatToRawIntBits(pxValue4);
            nebulaPath3.addPath_Uv8p0NA(path, ComposeUnits.offset(val2 << 32 | val3 & 4294967295L));
            nebulaPath3.setFillType_oQ8Xj4U(ComposeGraphicsReflectBridge.PathFillType$Companion_getEvenOdd_Rg_k1Os(PathFillType.Companion));
            NebulaPaint nebulaPaint = INSTANCE.createShadowPaint(shadow, floatVal, colorFilter, pxValue, ComposeGraphics.drawScopeSize(drawScope));
            nebulaCanvasBase.save();
            nebulaCanvasBase.clipPath_mtrdD_E(nebulaPath, ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion));
            nebulaCanvasBase.drawPath(nebulaPath3, nebulaPaint);
            nebulaCanvasBase.restore();
            return true;
        }
    }

    @JvmStatic
    public static final boolean drawDropShadow(DrawScope drawScope, Shape shape, Shadow shadow, float floatVal, ColorFilter colorFilter, LayoutDirection layoutDirection) {
        Canvas canvas = drawScope.getDrawContext().getCanvas();
        if (!(canvas instanceof NebulaCanvasBase)) {
            return false;
        } else {
            NebulaCanvasBase nebulaCanvasBase = (canvas instanceof NebulaCanvasBase ? (NebulaCanvasBase) canvas : null);
            float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeGraphicsReflectBridge.Shadow_getRadius_D9Ej5fM(shadow));
            float pxValue2 = ComposeGraphics.drawScopeToPx(drawScope, ComposeGraphicsReflectBridge.Shadow_getSpread_D9Ej5fM(shadow));
            Outline outline = ComposeGraphicsReflectBridge.Shape_createOutline_Pq9zytI(shape, ComposeGraphics.drawScopeSize(drawScope), layoutDirection, drawScope);
            long val = ComposeGraphics.drawScopeSize(drawScope);
            int idx = (int) (val >> 32);
            int index = 0;
            float amount = Float.intBitsToFloat(idx) + (float) 2 * pxValue2;
            long val2 = ComposeGraphics.drawScopeSize(drawScope);
            index = (int) (val2 & 4294967295L);
            float amount2 = Float.intBitsToFloat(index) + (float) 2 * pxValue2;
            long val3 = (long) Float.floatToRawIntBits(amount);
            long val4 = (long) Float.floatToRawIntBits(amount2);
            NebulaPaint nebulaPaint = INSTANCE.createShadowPaint(shadow, floatVal, colorFilter, pxValue, ComposeUnits.sizeRaw(val3 << 32 | val4 & 4294967295L));
            NebulaPath nebulaPath = new NebulaPath();
            switch ((Object) (outline)) {
               case androidx.compose.ui.graphics.Outline.Rectangle _ -> {
      nebulaPath.addRect(((Rectangle) outline).getRect().inflate(pxValue2));
               }
               case androidx.compose.ui.graphics.Outline.Rounded _ -> {
      RoundRect roundRect = ((Rounded) outline).getRoundRect();
      nebulaPath.addRoundRect(KotlinReflectBridge.newSynthetic(RoundRect.class, "(FFFFJJJJLkotlin/jvm/internal/DefaultConstructorMarker;)V", roundRect.getLeft() - pxValue2, roundRect.getTop() - pxValue2, roundRect.getRight() + pxValue2, roundRect.getBottom() + pxValue2, ComposeUnits.roundRectTopLeftCornerRadius(roundRect), ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect), ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect), ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect), null));
               }
               case androidx.compose.ui.graphics.Outline.Generic _ -> {
      nebulaPath.setNebulaPath(INSTANCE.dilatePath((NebulaPath) ((Generic) outline).getPath(), pxValue2));
               }
               case null, default -> {
      throw new NoWhenBranchMatchedException();
               }
            }
            nebulaCanvasBase.save();
            nebulaCanvasBase.translate(ComposeGraphics.drawScopeToPx(drawScope, ComposeTextUnitReflectBridge.DpOffset_getX_D9Ej5fM(ComposeGraphicsReflectBridge.Shadow_getOffset_RKDOV3M(shadow))), ComposeGraphics.drawScopeToPx(drawScope, ComposeTextUnitReflectBridge.DpOffset_getY_D9Ej5fM(ComposeGraphicsReflectBridge.Shadow_getOffset_RKDOV3M(shadow))));
            nebulaCanvasBase.drawPath(nebulaPath, nebulaPaint);
            nebulaCanvasBase.restore();
            return true;
        }
    }

    private NebulaPaint createShadowPaint(Shadow shadow, float floatVal, ColorFilter colorFilter, float floatVal2, long longVal) {
        NebulaPaint nebulaPaint = new NebulaPaint();
        float amount = RangesKt.coerceIn(floatVal * shadow.getAlpha(), 0.0F, 1.0F);
        androidx.compose.ui.graphics.Brush brush = shadow.getBrush();
        if (brush != null) {
            ComposeGraphicsReflectBridge.Brush_applyTo_Pq9zytI(brush, longVal, nebulaPaint, amount);
        } else {
            nebulaPaint.setColor_8_81llA(ComposeGraphics.colorWithAlpha(ComposeGraphicsReflectBridge.Shadow_getColor_0d7_KjU(shadow), ComposeGraphics.colorAlpha(ComposeGraphicsReflectBridge.Shadow_getColor_0d7_KjU(shadow)) * amount));
        }
        nebulaPaint.setColorFilter(colorFilter);
        nebulaPaint.setBlendMode_s9anfk8(ComposeGraphicsReflectBridge.Shadow_getBlendMode_0nO6VwU(shadow));
        if (floatVal2 > 0.0F) {
            nebulaPaint.setStrokeStyle(new NebulaBlurFilter(NebulaRenderEffect.COMPANION.resolveCompanion(floatVal2)));
        }
        return nebulaPaint;
    }
}
