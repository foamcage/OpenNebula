package zip.nebula.client.mixins.compose;

import androidx.compose.ui.graphics.ColorFilter;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.shadow.InnerShadowPainter;
import androidx.compose.ui.unit.LayoutDirection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.ui.render.canvas.ShadowPathPainter;

@Mixin(
   value = {InnerShadowPainter.class},
   remap = false
)
public class MixinInnerShadowPainter {
   @Shadow
   @Final
   private Shape shape;
   @Shadow
   @Final
   private androidx.compose.ui.graphics.shadow.Shadow shadow;
   @Shadow
   private float alpha;
   @Shadow
   private LayoutDirection layoutDirection;
   @Shadow
   private ColorFilter colorFilter;

   @Inject(
      method = {"onDraw"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processDrawScope(DrawScope drawScope, CallbackInfo callbackInfo) {
      if (ShadowPathPainter.drawInnerShadow(drawScope, this.shape, this.shadow, this.alpha, this.colorFilter, this.layoutDirection)) {
         callbackInfo.cancel();
      }
   }
}
