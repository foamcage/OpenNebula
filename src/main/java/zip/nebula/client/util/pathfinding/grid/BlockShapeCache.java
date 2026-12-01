package zip.nebula.client.util.pathfinding.grid;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.HashMap;
import java.util.Map;
import kotlin.jvm.JvmField;
import zip.nebula.client.feature.mining.block.MiningBlockShapeParser;

public final class BlockShapeCache {
   public final HashMap shapeCache = new HashMap();

   public final PathBlockInfo getOrParseShape(Object obj) {
      Map shapeCache2 = this.shapeCache;
      Object item = shapeCache2.get(obj);
      Object item2;
      if (item == null) {
         PathBlockInfo pathBlockInfo = MiningBlockShapeParser.INSTANCE.parseBlockState(obj.toString());
         shapeCache2.put(obj, pathBlockInfo);
         item2 = pathBlockInfo;
      } else {
         item2 = item;
      }

      return (PathBlockInfo)item2;
   }
}
