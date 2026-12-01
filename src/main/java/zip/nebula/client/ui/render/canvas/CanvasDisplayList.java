package zip.nebula.client.ui.render.canvas;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.graphics.BlendMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import kotlin.jvm.functions.Function1;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.render.world.NebulaGraphicsLayer;
public final class CanvasDisplayList {
   public final ArrayList commands = new ArrayList();
   public final ArrayList childLayers = new ArrayList();
   public boolean requiresOffscreen;

   public final void replay(NebulaCanvasBase nebulaCanvasBase) {
      for (Function1 callback : ((Iterable<kotlin.jvm.functions.Function1>)(this.commands))) {
         callback.invoke(nebulaCanvasBase);
      }
   }

   public final void addChildLayer(NebulaGraphicsLayer nebulaGraphicsLayer) {
      this.childLayers.add(nebulaGraphicsLayer);
   }

   public final void markRequiresOffscreen() {
      this.requiresOffscreen = true;
   }

   public final void addCommand(Function1 callback) {
      this.commands.add(callback);
   }

   public final boolean needsOffscreenLayer() {
      if (!this.requiresOffscreen) {
         Iterable childLayers2 = this.childLayers;
         boolean flag;
         if (childLayers2 instanceof Collection && ((Collection)childLayers2).isEmpty()) {
            flag = false;
         } else {
            Iterator it = childLayers2.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               NebulaGraphicsLayer nebulaGraphicsLayer = (NebulaGraphicsLayer)obj;
               if (nebulaGraphicsLayer.isGraphicsLayer()) {
                  flag = true;
                  break;
               }
            }
         }

         if (!flag) {
            return false;
         }
      }

      return true;
   }

   public final void recordBlendMode(int idx) {
      if (!ComposeGraphicsReflectBridge.BlendMode_equals_impl0(idx, ComposeGraphics.blendModeSrcOver())) {
         this.requiresOffscreen = true;
      }
   }
}
