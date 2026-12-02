package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.Arrays;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;

final class WalkSearchStructures {
    private WalkSearchStructures() {
    }

    record GoalSpec(long snappedPacked, Vec3 rawGoal, Vec3 snappedFeet, double acceptRadiusSq) {
    }

    record WalkTuning(
        float stepHeight,
        float liquidStep,
        float liquidTransition,
        boolean parkourEnabled,
        float wall,
        float step,
        float ledge,
        float jump,
        float leapChain,
        float drop,
        float fall,
        float area,
        float areaReach,
        float lava,
        float hazard
    ) {
        static WalkTuning fromWorld(HyperlaneWorldState w, WalkCosts c) {
            return new WalkTuning(
                c.stepHeight > 0.05F ? c.stepHeight : 0.6F,
                c.getLiquidStep() > 0.01F ? c.getLiquidStep() : 0.5F,
                c.getLiquidTransition() >= 0.0F ? c.getLiquidTransition() : 2.0F,
                c.isParkour() && w.getTuningFloat("parkour.enabled", 1.0F) > 0.5F,
                w.getTuningFloat("walk.wall", 1.5F),
                w.getTuningFloat("walk.step", 0.4F),
                w.getTuningFloat("walk.ledge", 1.0F),
                w.getTuningFloat("walk.jump", 6.0F),
                w.getTuningFloat("walk.leap_chain", 1.0F),
                w.getTuningFloat("walk.drop", 2.0F),
                w.getTuningFloat("walk.fall", 4.0F),
                w.getTuningFloat("walk.area", 4.0F),
                w.getTuningFloat("walk.area_reach", 1.5F),
                w.getTuningFloat("walk.lava", 1.0F),
                w.getTuningFloat("walk.hazard", 20.0F)
            );
        }
    }

    static final class NodeArena {
        long[] packedPos;
        int[] bx;
        int[] by;
        int[] bz;
        double[] feetX;
        double[] feetY;
        double[] feetZ;
        float[] gScore;
        float[] fScore;
        int[] parent;
        int[] arrive;
        int[] flags;
        int[] features;
        int[] jumpIdx;
        boolean[] closed;
        int size;

        NodeArena(int cap) {
            this.packedPos = new long[cap];
            this.bx = new int[cap];
            this.by = new int[cap];
            this.bz = new int[cap];
            this.feetX = new double[cap];
            this.feetY = new double[cap];
            this.feetZ = new double[cap];
            this.gScore = new float[cap];
            this.fScore = new float[cap];
            this.parent = new int[cap];
            this.arrive = new int[cap];
            this.flags = new int[cap];
            this.features = new int[cap];
            this.jumpIdx = new int[cap];
            this.closed = new boolean[cap];
        }

        int allocate(
            long packed,
            int x,
            int y,
            int z,
            Vec3 feet,
            float g,
            float f,
            int parentIdx,
            int arriveKind,
            int ptFlags,
            int ptFeatures,
            int jumpRecIdx
        ) {
            int idx = this.size;
            if (idx == this.packedPos.length) {
                this.growCapacity(idx * 2);
            }
            this.packedPos[idx] = packed;
            this.bx[idx] = x;
            this.by[idx] = y;
            this.bz[idx] = z;
            this.feetX[idx] = feet.x;
            this.feetY[idx] = feet.y;
            this.feetZ[idx] = feet.z;
            this.gScore[idx] = g;
            this.fScore[idx] = f;
            this.parent[idx] = parentIdx;
            this.arrive[idx] = arriveKind;
            this.flags[idx] = ptFlags;
            this.features[idx] = ptFeatures;
            this.jumpIdx[idx] = jumpRecIdx;
            this.closed[idx] = false;
            this.size = idx + 1;
            return idx;
        }

        private void growCapacity(int nextCap) {
            this.packedPos = Arrays.copyOf(this.packedPos, nextCap);
            this.bx = Arrays.copyOf(this.bx, nextCap);
            this.by = Arrays.copyOf(this.by, nextCap);
            this.bz = Arrays.copyOf(this.bz, nextCap);
            this.feetX = Arrays.copyOf(this.feetX, nextCap);
            this.feetY = Arrays.copyOf(this.feetY, nextCap);
            this.feetZ = Arrays.copyOf(this.feetZ, nextCap);
            this.gScore = Arrays.copyOf(this.gScore, nextCap);
            this.fScore = Arrays.copyOf(this.fScore, nextCap);
            this.parent = Arrays.copyOf(this.parent, nextCap);
            this.arrive = Arrays.copyOf(this.arrive, nextCap);
            this.flags = Arrays.copyOf(this.flags, nextCap);
            this.features = Arrays.copyOf(this.features, nextCap);
            this.jumpIdx = Arrays.copyOf(this.jumpIdx, nextCap);
            this.closed = Arrays.copyOf(this.closed, nextCap);
        }
    }

    static final class OpenMinHeap {
        private int[] nodes;
        private float[] priorities;
        private int size;

        OpenMinHeap(int initialCap) {
            this.nodes = new int[initialCap];
            this.priorities = new float[initialCap];
        }

        boolean isEmpty() {
            return this.size == 0;
        }

        void push(int nodeIdx, float fScore) {
            if (this.size == this.nodes.length) {
                int nextCap = this.size * 2;
                this.nodes = Arrays.copyOf(this.nodes, nextCap);
                this.priorities = Arrays.copyOf(this.priorities, nextCap);
            }
            int i = this.size++;
            while (i > 0) {
                int p = (i - 1) >>> 1;
                if (this.priorities[p] <= fScore) {
                    break;
                }
                this.nodes[i] = this.nodes[p];
                this.priorities[i] = this.priorities[p];
                i = p;
            }
            this.nodes[i] = nodeIdx;
            this.priorities[i] = fScore;
        }

        int popMin() {
            int minNode = this.nodes[0];
            int last = --this.size;
            if (last > 0) {
                this.siftDown(0, this.nodes[last], this.priorities[last]);
            }
            return minNode;
        }

        private void siftDown(int startIdx, int movedNode, float movedPrio) {
            int i = startIdx;
            int half = this.size >>> 1;
            while (i < half) {
                int left = (i << 1) + 1;
                int right = left + 1;
                int bestChild = left;
                float bestPrio = this.priorities[left];
                if (right < this.size && this.priorities[right] < bestPrio) {
                    bestChild = right;
                    bestPrio = this.priorities[right];
                }
                if (movedPrio <= bestPrio) {
                    break;
                }
                this.nodes[i] = this.nodes[bestChild];
                this.priorities[i] = bestPrio;
                i = bestChild;
            }
            this.nodes[i] = movedNode;
            this.priorities[i] = movedPrio;
        }
    }

    static final class LongIntMap {
        private long[] keys;
        private int[] vals;
        private boolean[] used;
        private int mask;
        private int count;
        private int resizeAt;

        LongIntMap(int capacityPow2) {
            int cap = Integer.highestOneBit(Math.max(16, capacityPow2 - 1)) << 1;
            this.keys = new long[cap];
            this.vals = new int[cap];
            this.used = new boolean[cap];
            this.mask = cap - 1;
            this.resizeAt = (cap * 3) >>> 2;
        }

        int get(long key) {
            int idx = mix(key) & this.mask;
            while (this.used[idx]) {
                if (this.keys[idx] == key) {
                    return this.vals[idx];
                }
                idx = (idx + 1) & this.mask;
            }
            return -1;
        }

        void put(long key, int val) {
            if (this.count >= this.resizeAt) {
                this.rehash();
            }
            int idx = mix(key) & this.mask;
            while (this.used[idx]) {
                if (this.keys[idx] == key) {
                    this.vals[idx] = val;
                    return;
                }
                idx = (idx + 1) & this.mask;
            }
            this.used[idx] = true;
            this.keys[idx] = key;
            this.vals[idx] = val;
            this.count++;
        }

        private void rehash() {
            int newCap = this.keys.length << 1;
            long[] oldKeys = this.keys;
            int[] oldVals = this.vals;
            boolean[] oldUsed = this.used;
            this.keys = new long[newCap];
            this.vals = new int[newCap];
            this.used = new boolean[newCap];
            this.mask = newCap - 1;
            this.resizeAt = (newCap * 3) >>> 2;
            this.count = 0;
            for (int i = 0; i < oldUsed.length; i++) {
                if (oldUsed[i]) {
                    this.put(oldKeys[i], oldVals[i]);
                }
            }
        }

        private static int mix(long z) {
            z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
            z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
            return (int) (z ^ (z >>> 31));
        }
    }
}
