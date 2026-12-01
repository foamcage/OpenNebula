package zip.nebula.client.util.pathfinding.grid;


public interface PathNodeGrid {
   PathBlockInfo getNodeState(int idx, int index, int offset);
}
