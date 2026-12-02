package zip.nebula.client.ui.render.world;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.geometry.RoundRect;
import androidx.compose.ui.graphics.BlendMode;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorFilter;
import androidx.compose.ui.graphics.Outline;
import androidx.compose.ui.graphics.Outline.Generic;
import androidx.compose.ui.graphics.Outline.Rectangle;
import androidx.compose.ui.graphics.Outline.Rounded;
import androidx.compose.ui.graphics.Paint;
import androidx.compose.ui.graphics.RenderEffect;
import androidx.compose.ui.graphics.TileMode;
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawContext;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.layer.GraphicsLayer;
import androidx.compose.ui.graphics.platform.PlatformGraphicsLayer;
import androidx.compose.ui.graphics.platform.PlatformRenderEffect;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntOffset;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.LayoutDirection;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.properties.ReadWriteProperty;
import kotlin.reflect.KProperty;
import zip.nebula.client.ui.compose.bridge.LayerRenderCache;
import zip.nebula.client.ui.compose.runtime.NebulaComposeCanvas;
import zip.nebula.client.ui.compose.runtime.NebulaGraphicsContext;
import zip.nebula.client.ui.compose.adapter.PlatformGraphicsLayerAdapter;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.render.canvas.CanvasDisplayList;
import zip.nebula.client.ui.render.canvas.NebulaCanvasBase;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.render.canvas.RecordingCanvas;
public final class NebulaGraphicsLayer extends PlatformGraphicsLayerAdapter {
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "compositingStrategy", "getCompositingStrategy-ke2Ky5w()I", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "pivotOffset", "getPivotOffset-F1C5BW0()J", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "alpha", "getAlpha()F", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "scaleX", "getScaleX()F", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "scaleY", "getScaleY()F", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "translationX", "getTranslationX()F", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "translationY", "getTranslationY()F", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "shadowElevation", "getShadowElevation()F", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "ambientShadowColor", "getAmbientShadowColor-0d7_KjU()J", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "spotShadowColor", "getSpotShadowColor-0d7_KjU()J", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "blendMode", "getBlendMode-0nO6VwU()I", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "colorFilter", "getColorFilter()Landroidx/compose/ui/graphics/ColorFilter;", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "rotationX", "getRotationX()F", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "rotationY", "getRotationY()F", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "rotationZ", "getRotationZ()F", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "cameraDistance", "getCameraDistance()F", 0),
         new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "renderEffect", "getRenderEffect()Landroidx/compose/ui/graphics/RenderEffect;", 0)
      };
   public final NebulaGraphicsContext layerSurface;
   public CanvasDisplayList renderTexture;
   public int counter;
   public LayerRenderCache.CachedLayerEntry component;
   public LayerRenderCache.CacheProbeState activeComponent;
   public final CanvasDrawScope canvasDrawScope;
   public long lastTimestamp;
   public long activeLastTimestamp;
   public Outline outline;
   public boolean active;
   public int activeCounter;
   public int currentCounter;
   public int primaryCounter;
   public int secondaryCounter;
   public final NebulaGraphicsLayer.InvalidatingProperty compositingStrategyDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty pivotOffsetDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty alphaDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty scaleXDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty scaleYDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty translationXDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty translationYDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty shadowElevationDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty ambientShadowColorDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty spotShadowColorDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty blendModeDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty colorFilterDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty rotationXDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty rotationYDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty rotationZDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty cameraDistanceDelegate;
   public final NebulaGraphicsLayer.InvalidatingProperty renderEffectDelegate;

   public long getAmbientShadowColor_0d7_KjU() {
      return ComposeGraphics.colorUnbox((Color)this.ambientShadowColorDelegate.getValue(this, DELEGATED_PROPERTIES[8]));
   }

   public void setAmbientShadowColor_8_81llA(long longVal) {
      this.ambientShadowColorDelegate.setValue(this, DELEGATED_PROPERTIES[8], ComposeGraphics.colorBox(longVal));
   }

   @Override
   public void setOutline(Outline outline2, boolean flag) {
      if (!Objects.equals(outline2, this.outline) || flag != this.active) {
         this.outline = outline2;
         this.active = flag;
         int idx = this.counter++;
      }
   }

   @Override
   public void draw(Canvas canvas) {
      if (canvas instanceof NebulaCanvasBase) {
         (canvas instanceof NebulaCanvasBase ? (NebulaCanvasBase)canvas : null).drawGraphicsLayer(this);
      }
   }

   @Override
   public void setScaleX(float floatVal) {
      this.scaleXDelegate.setValue(this, DELEGATED_PROPERTIES[3], floatVal);
   }

   @Override
   public void setScaleY(float floatVal) {
      this.scaleYDelegate.setValue(this, DELEGATED_PROPERTIES[4], floatVal);
   }

   @Override
   public void setOutsets(int idx, int offset, int step, int cursor) {
      if (idx != this.activeCounter || offset != this.currentCounter || step != this.primaryCounter || cursor != this.secondaryCounter) {
         this.activeCounter = idx;
         this.currentCounter = offset;
         this.primaryCounter = step;
         this.secondaryCounter = cursor;
         int index = this.counter++;
      }
   }

   @Override
   public float getScaleY() {
      return KotlinReflectBridge.unboxFloat(this.scaleYDelegate.getValue(this, DELEGATED_PROPERTIES[4]));
   }

   @Override
   public void setTranslationY(float floatVal) {
      this.translationYDelegate.setValue(this, DELEGATED_PROPERTIES[6], floatVal);
   }

   @Override
   public float getShadowElevation() {
      return KotlinReflectBridge.unboxFloat(this.shadowElevationDelegate.getValue(this, DELEGATED_PROPERTIES[7]));
   }

   @Override
   public void setRotationY(float floatVal) {
      this.rotationYDelegate.setValue(this, DELEGATED_PROPERTIES[13], floatVal);
   }

   @Override
   public float getRotationZ() {
      return KotlinReflectBridge.unboxFloat(this.rotationZDelegate.getValue(this, DELEGATED_PROPERTIES[14]));
   }

   @Override
   public void setShadowElevation(float floatVal) {
      this.shadowElevationDelegate.setValue(this, DELEGATED_PROPERTIES[7], floatVal);
   }

   public long getSpotShadowColor_0d7_KjU() {
      return ComposeGraphics.colorUnbox((Color)this.spotShadowColorDelegate.getValue(this, DELEGATED_PROPERTIES[9]));
   }

   @Override
   public float getRotationY() {
      return KotlinReflectBridge.unboxFloat(this.rotationYDelegate.getValue(this, DELEGATED_PROPERTIES[13]));
   }

   @Override
   public void setRotationZ(float floatVal) {
      this.rotationZDelegate.setValue(this, DELEGATED_PROPERTIES[14], floatVal);
   }

   public void setSpotShadowColor_8_81llA(long longVal) {
      this.spotShadowColorDelegate.setValue(this, DELEGATED_PROPERTIES[9], ComposeGraphics.colorBox(longVal));
   }

   @Override
   public void setTranslationX(float floatVal) {
      this.translationXDelegate.setValue(this, DELEGATED_PROPERTIES[5], floatVal);
   }

   @Override
   public float getTranslationY() {
      return KotlinReflectBridge.unboxFloat(this.translationYDelegate.getValue(this, DELEGATED_PROPERTIES[6]));
   }

   @Override
   public float getRotationX() {
      return KotlinReflectBridge.unboxFloat(this.rotationXDelegate.getValue(this, DELEGATED_PROPERTIES[12]));
   }

   @Override
   public float getTranslationX() {
      return KotlinReflectBridge.unboxFloat(this.translationXDelegate.getValue(this, DELEGATED_PROPERTIES[5]));
   }

   @Override
   public void setRotationX(float floatVal) {
      this.rotationXDelegate.setValue(this, DELEGATED_PROPERTIES[12], floatVal);
   }

   public int getBlendMode_0nO6VwU() {
      return ComposeGraphicsReflectBridge.BlendMode_unbox_impl((BlendMode)this.blendModeDelegate.getValue(this, DELEGATED_PROPERTIES[10]));
   }

   @Override
   public void setCameraDistance(float floatVal) {
      this.cameraDistanceDelegate.setValue(this, DELEGATED_PROPERTIES[15], floatVal);
   }

   public void setBlendMode_s9anfk8(int idx) {
      this.blendModeDelegate.setValue(this, DELEGATED_PROPERTIES[10], ComposeGraphics.blendModeBox(idx));
   }

   @Override
   public ColorFilter getColorFilter() {
      return (ColorFilter)this.colorFilterDelegate.getValue(this, DELEGATED_PROPERTIES[11]);
   }

   @Override
   public void setRenderEffect(RenderEffect renderEffect) {
      this.renderEffectDelegate.setValue(this, DELEGATED_PROPERTIES[16], renderEffect);
   }

   @Override
   public float getCameraDistance() {
      return KotlinReflectBridge.unboxFloat(this.cameraDistanceDelegate.getValue(this, DELEGATED_PROPERTIES[15]));
   }

   @Override
   public RenderEffect getRenderEffect() {
      return (RenderEffect)this.renderEffectDelegate.getValue(this, DELEGATED_PROPERTIES[16]);
   }

   @Override
   public void setColorFilter(ColorFilter colorFilter) {
      this.colorFilterDelegate.setValue(this, DELEGATED_PROPERTIES[11], colorFilter);
   }

   @Override
   public float getScaleX() {
      return KotlinReflectBridge.unboxFloat(this.scaleXDelegate.getValue(this, DELEGATED_PROPERTIES[3]));
   }

   public final Outline getOutline() {
      Outline outline2 = this.outline;
      if (this.outline == null) {
         long activeLastTimestamp2 = this.activeLastTimestamp;
         float amount = (float)((int)(activeLastTimestamp2 >> 32));
         activeLastTimestamp2 = this.activeLastTimestamp;
         outline2 = new Rectangle(new Rect(0.0F, 0.0F, amount, (float)((int)(activeLastTimestamp2 & 4294967295L))));
      }

      return outline2;
   }

   public final LayerRenderCache.CacheProbeState getActiveComponent() {
      return this.activeComponent;
   }

   public final boolean isGraphicsLayer() {
      return this.isGraphicsLayerNow()
         ? !ComposeGraphicsReflectBridge.BlendMode_equals_impl0(
            this.getBlendMode_0nO6VwU(), ComposeGraphics.blendModeSrcOver()
         )
         : ((this.renderTexture != null) && (this.renderTexture.needsOffscreenLayer()));
   }

   public final void setImmediateCanvas(NebulaComposeCanvas nebulaComposeCanvas) {
      if (this.active) {
         Outline outline2 = this.outline;
         switch ((Object) (outline2)) {
            case null -> {
      long activeLastTimestamp2 = this.activeLastTimestamp;
      boolean flag = false;
      boolean matched = false;
      float amount = (float)((int)(activeLastTimestamp2 >> 32));
      activeLastTimestamp2 = this.activeLastTimestamp;
      flag = false;
      matched = false;
      nebulaComposeCanvas.clipRect_N_I0leg(
                  0.0F, 0.0F, amount, (float)((int)(activeLastTimestamp2 & 4294967295L)), ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion)
               );
            }
            case androidx.compose.ui.graphics.Outline.Rectangle _ -> {
      nebulaComposeCanvas.clipRect_N_I0leg(
                  ((Rectangle)outline2).getRect().getLeft(),
                  ((Rectangle)outline2).getRect().getTop(),
                  ((Rectangle)outline2).getRect().getRight(),
                  ((Rectangle)outline2).getRect().getBottom(),
                  ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion)
               );
            }
            case androidx.compose.ui.graphics.Outline.Rounded _ -> {
      RoundRect roundRect = ((Rounded)outline2).getRoundRect();
      float left = roundRect.getLeft();
      float top = roundRect.getTop();
      float right = roundRect.getRight();
      float bottom = roundRect.getBottom();
      float[] floatVals = new float[4];
      long val = ComposeUnits.roundRectTopLeftCornerRadius(roundRect);
      boolean matched2 = false;
      boolean matched3 = false;
      int idx = (int)(val >> 32);
      boolean matched4 = false;
      floatVals[0] = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect);
      matched2 = false;
      matched3 = false;
      idx = (int)(val >> 32);
      matched4 = false;
      floatVals[1] = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect);
      matched2 = false;
      matched3 = false;
      idx = (int)(val >> 32);
      matched4 = false;
      floatVals[2] = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect);
      matched2 = false;
      matched3 = false;
      idx = (int)(val >> 32);
      matched4 = false;
      floatVals[3] = Float.intBitsToFloat(idx);
      float[] floatVals2 = new float[4];
      val = ComposeUnits.roundRectTopLeftCornerRadius(roundRect);
      matched2 = false;
      matched3 = false;
      idx = (int)(val & 4294967295L);
      matched4 = false;
      floatVals2[0] = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect);
      matched2 = false;
      matched3 = false;
      idx = (int)(val & 4294967295L);
      matched4 = false;
      floatVals2[1] = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect);
      matched2 = false;
      matched3 = false;
      idx = (int)(val & 4294967295L);
      matched4 = false;
      floatVals2[2] = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect);
      matched2 = false;
      matched3 = false;
      idx = (int)(val & 4294967295L);
      matched4 = false;
      floatVals2[3] = Float.intBitsToFloat(idx);
      nebulaComposeCanvas.applyRoundedClip(left, top, right, bottom, floatVals, floatVals2);
            }
            case androidx.compose.ui.graphics.Outline.Generic _ -> {
      nebulaComposeCanvas.clipPath_mtrdD_E(((Generic)outline2).getPath(), ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion));
            }
            default -> {
      throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   public void setCompositingStrategy_Wpw9cng(int idx) {
      this.compositingStrategyDelegate.setValue(this, DELEGATED_PROPERTIES[0], ComposeGraphicsReflectBridge.CompositingStrategy_box_impl(idx));
   }

   public final Rect getRect() {
      float amount = -((float)this.activeCounter);
      float amount2 = -((float)this.currentCounter);
      long activeLastTimestamp2 = this.activeLastTimestamp;
      float amount3 = (float)((int)(activeLastTimestamp2 >> 32) + this.primaryCounter);
      activeLastTimestamp2 = this.activeLastTimestamp;
      return new Rect(amount, amount2, amount3, (float)((int)(activeLastTimestamp2 & 4294967295L) + this.secondaryCounter));
   }

   public final float[] getScaleArray() {
      float[] floatVals = ComposeGraphicsReflectBridge.Matrix_constructor_impl$default(null, 1, null);
      long pivotOffset_F1C5BW0 = this.getPivotOffset_F1C5BW0();
      float amount;
      if ((pivotOffset_F1C5BW0 & 9223372034707292159L) == 9205357640488583168L) {
         pivotOffset_F1C5BW0 = this.activeLastTimestamp;
         amount = (float)((int)(pivotOffset_F1C5BW0 >> 32)) / 2.0F;
      } else {
         pivotOffset_F1C5BW0 = this.getPivotOffset_F1C5BW0();
         int idx = (int)(pivotOffset_F1C5BW0 >> 32);
         amount = Float.intBitsToFloat(idx);
      }

      float amount2 = amount;
      long pivotOffset_F1C5BW02 = this.getPivotOffset_F1C5BW0();
      if ((pivotOffset_F1C5BW02 & 9223372034707292159L) == 9205357640488583168L) {
         pivotOffset_F1C5BW02 = this.activeLastTimestamp;
         amount = (float)((int)(pivotOffset_F1C5BW02 & 4294967295L)) / 2.0F;
      } else {
         pivotOffset_F1C5BW02 = this.getPivotOffset_F1C5BW0();
         int index = (int)(pivotOffset_F1C5BW02 & 4294967295L);
         amount = Float.intBitsToFloat(index);
      }

      float amount3 = amount;
      ComposeGraphicsReflectBridge.Matrix_translate_impl$default(
         floatVals,
         (float)ComposeTextUnitReflectBridge.IntOffset_getX_impl(this.lastTimestamp) + this.getTranslationX() + amount2,
         (float)ComposeTextUnitReflectBridge.IntOffset_getY_impl(this.lastTimestamp) + this.getTranslationY() + amount3,
         0.0F,
         4,
         null
      );
      if (this.getRotationX() != 0.0F || this.getRotationY() != 0.0F) {
         ComposeGraphicsReflectBridge.Matrix_timesAssign_58bKbWc(floatVals, this.resolveScaleArray());
      }

      if (this.getRotationZ() != 0.0F) {
         ComposeGraphicsReflectBridge.Matrix_rotateZ_impl(floatVals, this.getRotationZ());
      }

      ComposeGraphicsReflectBridge.Matrix_scale_impl$default(floatVals, this.getScaleX(), this.getScaleY(), 0.0F, 4, null);
      ComposeGraphicsReflectBridge.Matrix_translate_impl$default(floatVals, -amount2, -amount3, 0.0F, 4, null);
      return floatVals;
   }

   public static final void handleNebulaGraphicsLayer(NebulaGraphicsLayer nebulaGraphicsLayer, int idx) {
      nebulaGraphicsLayer.counter = idx;
   }

   @Override
   public void setAlpha(float floatVal) {
      this.alphaDelegate.setValue(this, DELEGATED_PROPERTIES[2], floatVal);
   }

   @Override
   public float getAlpha() {
      return KotlinReflectBridge.unboxFloat(this.alphaDelegate.getValue(this, DELEGATED_PROPERTIES[2]));
   }

   public final ResolvedRenderEffect getComponent() {
      if (this.getRenderEffect() == null) {
         return null;
      } else {
         float amount = 0.0F;
         float amount2 = 0.0F;
         boolean flag = false;
         float amount3 = 0.0F;
         float amount4 = 0.0F;
         RenderEffect renderEffect = this.getRenderEffect();

         while (renderEffect != null) {
            PlatformRenderEffect platformRenderEffect = renderEffect.getPlatformRenderEffect();

            renderEffect = switch ((Object) (platformRenderEffect)) {
         case zip.nebula.client.ui.render.world.NebulaRenderEffect.BlurRenderEffect _ -> {
                  amount += ((NebulaRenderEffect.BlurRenderEffect)platformRenderEffect).getThreshold() * ((NebulaRenderEffect.BlurRenderEffect)platformRenderEffect).getThreshold();
                  amount2 += ((NebulaRenderEffect.BlurRenderEffect)platformRenderEffect).getActiveThreshold() * ((NebulaRenderEffect.BlurRenderEffect)platformRenderEffect).getActiveThreshold();
                  if (ComposeGraphicsReflectBridge.TileMode_equals_impl0(
                     ((NebulaRenderEffect.BlurRenderEffect)platformRenderEffect).getCounter(), ComposeGraphicsReflectBridge.TileMode$Companion_getDecal_3opZhB0(TileMode.Companion)
                  )) {
                     flag = true;
                  }

                  yield ((NebulaRenderEffect.BlurRenderEffect)platformRenderEffect).getRenderEffect();
               }
         case zip.nebula.client.ui.render.world.NebulaRenderEffect.OffsetRenderEffect _ -> {
                  long lastTimestamp2 = ((NebulaRenderEffect.OffsetRenderEffect)platformRenderEffect).getLastTimestamp();
                  int idx = (int)(lastTimestamp2 >> 32);
                  amount3 += Float.intBitsToFloat(idx);
                  lastTimestamp2 = ((NebulaRenderEffect.OffsetRenderEffect)platformRenderEffect).getLastTimestamp();
                  idx = (int)(lastTimestamp2 & 4294967295L);
                  amount4 += Float.intBitsToFloat(idx);
                  yield ((NebulaRenderEffect.OffsetRenderEffect)platformRenderEffect).getRenderEffect();
               }
         case null, default -> null;
      };
         }

         return new ResolvedRenderEffect((float)Math.sqrt((double)amount), (float)Math.sqrt((double)amount2), flag, amount3, amount4);
      }
   }

   public final void setComponent(LayerRenderCache.CachedLayerEntry component2) {
      this.component = component2;
   }

   public final void setActiveComponent(LayerRenderCache.CacheProbeState activeComponent2) {
      this.activeComponent = activeComponent2;
   }

   public final LayerRenderCache.CachedLayerEntry getComponentAlt() {
      return this.component;
   }

   public final int getCounter() {
      return this.counter;
   }

   private NebulaGraphicsLayer.InvalidatingProperty resolveInvalidatingProperty(Object obj) {
      return new NebulaGraphicsLayer.InvalidatingProperty(obj, this);
   }

   public void setBounds_VbeCjmY(long longVal, long longVal2) {
      if (!ComposeTextUnitReflectBridge.IntOffset_equals_impl0(longVal, this.lastTimestamp) || !ComposeTextUnitReflectBridge.IntSize_equals_impl0(longVal2, this.activeLastTimestamp)) {
         this.lastTimestamp = longVal;
         this.activeLastTimestamp = longVal2;
         int idx = this.counter++;
      }
   }

   @Override
   public void discardDisplayList() {
      this.renderTexture = null;
      this.component = null;
      this.activeComponent = null;
      int idx = this.counter++;
   }

   public void setPivotOffset_k_4lQ0M(long longVal) {
      this.pivotOffsetDelegate.setValue(this, DELEGATED_PROPERTIES[1], ComposeUnits.offsetBox(longVal));
   }

   public long getPivotOffset_F1C5BW0() {
      return ComposeUnits.offsetUnbox((Offset)this.pivotOffsetDelegate.getValue(this, DELEGATED_PROPERTIES[1]));
   }

   public int getCompositingStrategy_ke2Ky5w() {
      return ComposeGraphicsReflectBridge.CompositingStrategy_unbox_impl(
         (androidx.compose.ui.graphics.layer.CompositingStrategy)this.compositingStrategyDelegate.getValue(this, DELEGATED_PROPERTIES[0])
      );
   }

   public NebulaGraphicsLayer(NebulaGraphicsContext layerSurface2) {
      this.layerSurface = layerSurface2;
      this.canvasDrawScope = new CanvasDrawScope();
      this.lastTimestamp = ComposeUnits.intOffsetZero();
      this.activeLastTimestamp = ComposeUnits.intSizeZero();
      this.compositingStrategyDelegate = this.resolveInvalidatingProperty(
         ComposeGraphicsReflectBridge.CompositingStrategy_box_impl(
            ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getAuto_ke2Ky5w(androidx.compose.ui.graphics.layer.CompositingStrategy.Companion)
         )
      );
      this.pivotOffsetDelegate = this.resolveInvalidatingProperty(ComposeUnits.offsetBox(ComposeUnits.offsetUnspecified()));
      this.alphaDelegate = this.resolveInvalidatingProperty(1.0F);
      this.scaleXDelegate = this.resolveInvalidatingProperty(1.0F);
      this.scaleYDelegate = this.resolveInvalidatingProperty(1.0F);
      this.translationXDelegate = this.resolveInvalidatingProperty(0.0F);
      this.translationYDelegate = this.resolveInvalidatingProperty(0.0F);
      this.shadowElevationDelegate = this.resolveInvalidatingProperty(0.0F);
      this.ambientShadowColorDelegate = this.resolveInvalidatingProperty(ComposeGraphics.colorBox(ComposeGraphics.colorBlack()));
      this.spotShadowColorDelegate = this.resolveInvalidatingProperty(ComposeGraphics.colorBox(ComposeGraphics.colorBlack()));
      this.blendModeDelegate = this.resolveInvalidatingProperty(ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcOver()));
      this.colorFilterDelegate = this.resolveInvalidatingProperty(null);
      this.rotationXDelegate = this.resolveInvalidatingProperty(0.0F);
      this.rotationYDelegate = this.resolveInvalidatingProperty(0.0F);
      this.rotationZDelegate = this.resolveInvalidatingProperty(0.0F);
      this.cameraDistanceDelegate = this.resolveInvalidatingProperty(8.0F);
      this.renderEffectDelegate = this.resolveInvalidatingProperty(null);
   }

   @Override
   public void record(Density density, LayoutDirection layoutDirection, GraphicsLayer graphicsLayer, Function1 callback) {
      CanvasDisplayList canvasDisplayList = new CanvasDisplayList();
      DrawScope canvasDrawScope2 = this.canvasDrawScope;
      Canvas recordingCanvas = new RecordingCanvas(canvasDisplayList);
      long val = ComposeTextUnitReflectBridge.IntSizeKt_toSize_ozmzZPI(ComposeGraphicsReflectBridge.GraphicsLayer_getSize_YbymL2g(graphicsLayer));
      Density density2 = canvasDrawScope2.getDrawContext().getDensity();
      LayoutDirection layoutDirection2 = canvasDrawScope2.getDrawContext().getLayoutDirection();
      Canvas canvas = canvasDrawScope2.getDrawContext().getCanvas();
      long val2 = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(canvasDrawScope2.getDrawContext());
      GraphicsLayer graphicsLayer2 = canvasDrawScope2.getDrawContext().getGraphicsLayer();
      DrawContext drawContext = canvasDrawScope2.getDrawContext();
      drawContext.setDensity(density);
      drawContext.setLayoutDirection(layoutDirection);
      drawContext.setCanvas(recordingCanvas);
      ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext, val);
      drawContext.setGraphicsLayer(graphicsLayer);
      recordingCanvas.save();

      try {
         callback.invoke(canvasDrawScope2);
      } finally {
         recordingCanvas.restore();
         DrawContext drawContext2 = canvasDrawScope2.getDrawContext();
         drawContext2.setDensity(density2);
         drawContext2.setLayoutDirection(layoutDirection2);
         drawContext2.setCanvas(canvas);
         ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext2, val2);
         drawContext2.setGraphicsLayer(graphicsLayer2);
      }

      this.renderTexture = canvasDisplayList;
      int idx = this.counter++;
   }

   private float[] resolveScaleArray() {
      float amount = this.getCameraDistance() * 72.0F;
      float[] floatVals = ComposeGraphicsReflectBridge.Matrix_constructor_impl$default(null, 1, null);
      ComposeGraphicsReflectBridge.Matrix_rotateX_impl(floatVals, this.getRotationX());
      ComposeGraphicsReflectBridge.Matrix_rotateY_impl(floatVals, this.getRotationY());
      floatVals[3] = -floatVals[2] / amount;
      floatVals[7] = -floatVals[6] / amount;
      floatVals[2] = 0.0F;
      floatVals[6] = 0.0F;
      floatVals[10] = 1.0F;
      return floatVals;
   }

   public final CanvasDisplayList getRenderTexture() {
      return this.renderTexture;
   }

   public final boolean isGraphicsLayerNow() {
      boolean flag = this.getAlpha() < 1.0F
         && !ComposeGraphicsReflectBridge.CompositingStrategy_equals_impl0(
            this.getCompositingStrategy_ke2Ky5w(),
            ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getModulateAlpha_ke2Ky5w(androidx.compose.ui.graphics.layer.CompositingStrategy.Companion)
         );
      return !(!flag
            && this.getColorFilter() == null
            && ComposeGraphicsReflectBridge.BlendMode_equals_impl0(
               this.getBlendMode_0nO6VwU(), ComposeGraphics.blendModeSrcOver()
            )
            && this.getRenderEffect() == null) || (ComposeGraphicsReflectBridge.CompositingStrategy_equals_impl0(
               this.getCompositingStrategy_ke2Ky5w(),
               ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getOffscreen_ke2Ky5w(androidx.compose.ui.graphics.layer.CompositingStrategy.Companion)
            )
            && ((this.renderTexture != null) && (this.renderTexture.needsOffscreenLayer())));
   }

   public final Paint getPaint() {
      NebulaPaint nebulaPaint = new NebulaPaint();
      nebulaPaint.setAlpha(this.getAlpha());
      nebulaPaint.setColorFilter(this.getColorFilter());
      nebulaPaint.setBlendMode_s9anfk8(this.getBlendMode_0nO6VwU());
      return nebulaPaint;
   }

   public static final class InvalidatingProperty implements ReadWriteProperty {
      public Object value;
      public final NebulaGraphicsLayer this$0;

      public InvalidatingProperty(Object value2, NebulaGraphicsLayer this0) {
         this.this$0 = this0;
         this.value = value2;
      }

      @Override
      public Object getValue(Object obj, KProperty kProperty) {
         return this.value;
      }

      @Override
      public void setValue(Object obj, KProperty kProperty, Object obj2) {
         if (!Objects.equals(this.value, obj2)) {
            this.value = obj2;
            int counter2 = this.this$0.getCounter();
            NebulaGraphicsLayer.handleNebulaGraphicsLayer(this.this$0, counter2 + 1);
         }
      }
   }
}
