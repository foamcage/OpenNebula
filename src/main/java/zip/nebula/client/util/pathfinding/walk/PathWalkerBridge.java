package zip.nebula.client.util.pathfinding.walk;

import java.util.List;
import kotlin.jvm.functions.Function1;

import zip.nebula.client.util.pathfinding.engine.StaticSpatialTarget;
public interface PathWalkerBridge {
   void followPath(List list, Function1 callback);

   void cancelPath();

   StaticSpatialTarget getGoal();
}
