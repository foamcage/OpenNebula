package zip.nebula.client.ui.render.world;

import kotlin.jvm.functions.Function0;
import net.minecraft.client.renderer.SubmitNodeCollector;

public final class OutlineSubmitScope implements AutoCloseable {
   public final SubmitNodeCollector collector;
   public final Function0 onClose;

   public final SubmitNodeCollector getCollector() {
      return this.collector;
   }

   public OutlineSubmitScope(SubmitNodeCollector collector2, Function0 onClose2) {
      this.collector = collector2;
      this.onClose = onClose2;
   }

   @Override
   public void close() {
      this.onClose.invoke();
   }
}
