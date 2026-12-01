package zip.nebula.client.feature.mining.vein.solver;

import java.util.List;

import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
public interface VeinDistanceGraph {
   Double getMaxReachableDistance();

   List getCandidateNodes();

   Double getDistanceTo(ShaftPoint shaftPoint);

   List getNearestNodes(int idx);

   boolean isReachable(ShaftPoint shaftPoint);
}
