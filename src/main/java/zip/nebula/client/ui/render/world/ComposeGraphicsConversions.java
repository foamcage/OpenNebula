package zip.nebula.client.ui.render.world;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.graphics.Paint;
import androidx.compose.ui.graphics.Shader;
import zip.nebula.client.ui.shader.NebulaPlatformShader;

import zip.nebula.client.ui.render.canvas.NebulaPaint;
public final class ComposeGraphicsConversions {
   public static final NebulaPlatformShader asNebulaShader(Shader shader) {
      return (NebulaPlatformShader)shader.getPlatformShader();
   }

   public static final NebulaPaint asNebulaPaint(Paint paint) {
      NebulaPaint nebulaPaint = paint instanceof NebulaPaint ? (NebulaPaint)paint : null;
      if (!(paint instanceof NebulaPaint)) {
         NebulaPaint nebulaPaint2 = new NebulaPaint();
         nebulaPaint2.setColor_8_81llA(ComposeGraphicsReflectBridge.Paint_getColor_0d7_KjU(paint));
         nebulaPaint2.setBlendMode_s9anfk8(ComposeGraphicsReflectBridge.Paint_getBlendMode_0nO6VwU(paint));
         nebulaPaint2.setStyle_k9PVt8s(ComposeGraphicsReflectBridge.Paint_getStyle_TiuSbCo(paint));
         nebulaPaint2.setStrokeWidth(paint.getStrokeWidth());
         nebulaPaint2.setStrokeCap_BeK7IIE(ComposeGraphicsReflectBridge.Paint_getStrokeCap_KaPHkGw(paint));
         nebulaPaint2.setStrokeJoin_Ww9F2mQ(ComposeGraphicsReflectBridge.Paint_getStrokeJoin_LxFBmk8(paint));
         nebulaPaint2.setStrokeMiterLimit(paint.getStrokeMiterLimit());
         nebulaPaint2.setFilterQuality_vDHp3xo(ComposeGraphicsReflectBridge.Paint_getFilterQuality_f_v9h1I(paint));
         nebulaPaint2.setAntiAlias(paint.isAntiAlias());
         nebulaPaint2.setShader(paint.getShader());
         nebulaPaint2.setColorFilter(paint.getColorFilter());
         nebulaPaint2.setPathEffect(paint.getPathEffect());
         nebulaPaint = nebulaPaint2;
      }

      return nebulaPaint;
   }
}
