package zip.nebula.client.ui.render.world;

import kotlin.jvm.functions.Function1;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

public final class ScissorMatrixScope {
   public static final void drawClippedWithMatrix(
      GuiGraphicsExtractor graphics, float floatVal, float[] floatVals, float floatVal2, float floatVal3, float floatVal4, float floatVal5, Function1 callback
   ) {
      if (!(floatVal4 <= floatVal2) && !(floatVal5 <= floatVal3)) {
         Matrix3x2fStack matrix3x2fStack = graphics.pose();
         matrix3x2fStack.pushMatrix();
         matrix3x2fStack.identity();
         graphics.enableScissor(
            (int)((float)Math.floor((double)(floatVal2 / floatVal))),
            (int)((float)Math.floor((double)(floatVal3 / floatVal))),
            (int)((float)Math.ceil((double)(floatVal4 / floatVal))),
            (int)((float)Math.ceil((double)(floatVal5 / floatVal)))
         );

         try {
            matrix3x2fStack.set(floatVals[0], floatVals[1], floatVals[4], floatVals[5], floatVals[12] / floatVal, floatVals[13] / floatVal);
            callback.invoke(graphics);
         } finally {
            graphics.disableScissor();
            matrix3x2fStack.popMatrix();
         }
      }
   }
}
