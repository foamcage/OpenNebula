package zip.nebula.client.ui.render.canvas;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.graphics.BlendMode;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorFilter;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.Paint;
import androidx.compose.ui.graphics.PaintingStyle;
import androidx.compose.ui.graphics.PathEffect;
import androidx.compose.ui.graphics.Shader;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.StrokeJoin;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import zip.nebula.client.ui.compose.adapter.PaintAdapter;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
public final class NebulaPaint extends PaintAdapter {
   public long color = ComposeGraphics.colorBlack();
   public int counter = ComposeGraphics.blendModeSrcOver();
   public int activeCounter = ComposeGraphicsReflectBridge.PaintingStyle$Companion_getFill_TiuSbCo(PaintingStyle.Companion);
   public float threshold;
   public int currentCounter = ComposeGraphics.strokeCapButt();
   public int primaryCounter = ComposeGraphicsReflectBridge.StrokeJoin$Companion_getMiter_LxFBmk8(StrokeJoin.Companion);
   public float activeThreshold = 4.0F;
   public int secondaryCounter = ComposeGraphicsReflectBridge.FilterQuality$Companion_getMedium_f_v9h1I(FilterQuality.Companion);
   public boolean enabled = true;
   public Shader shader;
   public ColorFilter colorFilter;
   public PathEffect pathEffect;
   public NebulaBlurFilter strokeStyle;

   public int getBlendMode_0nO6VwU() {
      return this.counter;
   }

   public void setBlendMode_s9anfk8(int counter2) {
      this.counter = counter2;
   }

   @Override
   public ColorFilter getColorFilter() {
      return this.colorFilter;
   }

   @Override
   public void setColorFilter(ColorFilter colorFilter2) {
      this.colorFilter = colorFilter2;
   }

   public final NebulaPaint getNebulaPaint() {
      NebulaPaint nebulaPaint = new NebulaPaint();
      nebulaPaint.setColor_8_81llA(this.getColor_0d7_KjU());
      nebulaPaint.setBlendMode_s9anfk8(this.getBlendMode_0nO6VwU());
      nebulaPaint.setStyle_k9PVt8s(this.getStyle_TiuSbCo());
      nebulaPaint.setStrokeWidth(this.getStrokeWidth());
      nebulaPaint.setStrokeCap_BeK7IIE(this.getStrokeCap_KaPHkGw());
      nebulaPaint.setStrokeJoin_Ww9F2mQ(this.getStrokeJoin_LxFBmk8());
      nebulaPaint.setStrokeMiterLimit(this.getStrokeMiterLimit());
      nebulaPaint.setFilterQuality_vDHp3xo(this.getFilterQuality_f_v9h1I());
      nebulaPaint.setAntiAlias(this.isAntiAlias());
      nebulaPaint.setShader(this.getShader());
      nebulaPaint.setColorFilter(this.getColorFilter());
      nebulaPaint.setPathEffect(this.getPathEffect());
      nebulaPaint.strokeStyle = this.strokeStyle;
      return nebulaPaint;
   }

   public void setFilterQuality_vDHp3xo(int secondaryCounter2) {
      this.secondaryCounter = secondaryCounter2;
   }

   @Override
   public boolean isAntiAlias() {
      return this.enabled;
   }

   public int getStrokeJoin_LxFBmk8() {
      return this.primaryCounter;
   }

   public int getStrokeCap_KaPHkGw() {
      return this.currentCounter;
   }

   public void setStrokeCap_BeK7IIE(int currentCounter2) {
      this.currentCounter = currentCounter2;
   }

   public void setStrokeJoin_Ww9F2mQ(int primaryCounter2) {
      this.primaryCounter = primaryCounter2;
   }

   @Override
   public float getStrokeMiterLimit() {
      return this.activeThreshold;
   }

   @Override
   public void setStrokeMiterLimit(float activeThreshold2) {
      this.activeThreshold = activeThreshold2;
   }

   public int getFilterQuality_f_v9h1I() {
      return this.secondaryCounter;
   }

   @Override
   public void setAntiAlias(boolean enabled2) {
      this.enabled = enabled2;
   }

   @Override
   public void setPathEffect(PathEffect pathEffect2) {
      this.pathEffect = pathEffect2;
   }

   @Override
   public PathEffect getPathEffect() {
      return this.pathEffect;
   }

   @Deprecated(
      message = "Use platform-specific extension to get platform reference",
      level = DeprecationLevel.ERROR
   )
   @Override
   public org.jetbrains.skia.Paint asFrameworkPaint() {
      return super.asFrameworkPaint();
   }

   public final void setStrokeStyle(NebulaBlurFilter strokeStyle2) {
      this.strokeStyle = strokeStyle2;
   }

   public void setColor_8_81llA(long color2) {
      this.color = color2;
   }

   public void setStyle_k9PVt8s(int activeCounter2) {
      this.activeCounter = activeCounter2;
   }

   @Override
   public void setStrokeWidth(float threshold2) {
      this.threshold = threshold2;
   }

   @Override
   public void setAlpha(float floatVal) {
      this.setColor_8_81llA(ComposeGraphics.colorWithAlpha(this.getColor_0d7_KjU(), floatVal));
   }

   @Override
   public float getAlpha() {
      return ComposeGraphics.colorAlpha(this.getColor_0d7_KjU());
   }

   @Override
   public Shader getShader() {
      return this.shader;
   }

   public long getColor_0d7_KjU() {
      return this.color;
   }

   @Override
   public void setShader(Shader shader2) {
      this.shader = shader2;
   }

   @Override
   public float getStrokeWidth() {
      return this.threshold;
   }

   public int getStyle_TiuSbCo() {
      return this.activeCounter;
   }

   public final NebulaBlurFilter getStrokeStyle() {
      return this.strokeStyle;
   }
}
