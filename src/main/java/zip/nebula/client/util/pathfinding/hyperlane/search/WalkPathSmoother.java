package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneBlockEntry;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;

public final class WalkPathSmoother {
   private WalkPathSmoother() {
   }

   /**
    * Computes cumulative estimated tick times along {@code rawNodes}, matching Hyperlane's {@code FUN_1802577f0}.
    * {@code times.length == rawNodes.size()} is strictly preserved so {@code PathSearchDiagnostics.resolveItems}
    * maps every smoothed node to its exact cumulative tick timestamp.
    */
   public static float[] computeCumulativeTimes(
      List<PathPoint> rawNodes,
      List<ParkourJump> jumps,
      WalkCosts costs,
      HyperlaneWorldState world
   ) {
      if (rawNodes == null || rawNodes.isEmpty()) {
         return new float[0];
      }
      int n = rawNodes.size();
      float[] times = new float[n];
      times[0] = 0.0F;

      float sprintSpeed = ParkourSimulator.resolveSprintSpeed(costs);
      float sneakSpeedCfg = world != null ? world.getTuningFloat("walk.sneak_speed", 0.23F) : 0.23F;
      float sneakSpeed = Math.max(0.06F, sprintSpeed * Math.min(1.0F, sneakSpeedCfg / 0.39F));
      float liquidStep = costs != null && costs.getLiquidStep() > 0.02F ? costs.getLiquidStep() : 0.14F;

      int jumpCursor = 0;
      int jumpCount = jumps != null ? jumps.size() : 0;

      for (int i = 1; i < n; i++) {
         PathPoint prev = rawNodes.get(i - 1);
         PathPoint cur = rawNodes.get(i);

         ParkourJump matchedJump = null;
         while (jumpCursor < jumpCount && jumps.get(jumpCursor).getLanding() < i) {
            jumpCursor++;
         }
         if (jumpCursor < jumpCount && jumps.get(jumpCursor).getLanding() == i) {
            matchedJump = jumps.get(jumpCursor);
         }

         float deltaTicks;
         if (matchedJump != null) {
            deltaTicks = Math.max(1, matchedJump.getAirTicks()) + (matchedJump.isStops() ? 3.0F : 1.0F);
         } else {
            Vec3 a = prev.getFeet();
            Vec3 b = cur.getFeet();
            double dx = b.x - a.x;
            double dy = b.y - a.y;
            double dz = b.z - a.z;
            double horiz = Math.hypot(dx, dz);

            float effSpeed = sprintSpeed;
            if (cur.isStateAlternate() || (cur.features & 0x10) != 0) {
               effSpeed = sneakSpeed;
            } else if (cur.isState() || cur.isStatePrimary()) {
               effSpeed = Math.max(0.08F, sprintSpeed * Math.min(1.0F, liquidStep));
            } else if (cur.isStateSecondary()) {
               effSpeed = 0.15F;
            }

            float horizTicks = (float) (horiz / Math.max(0.05F, effSpeed));
            float vertTicks = 0.0F;
            if (cur.isStateSecondary()) {
               vertTicks = (float) (Math.abs(dy) / 0.15);
            } else if (dy > (costs != null ? costs.stepHeight : 0.6F) + 0.05) {
               vertTicks = 5.5F + (float) Math.max(0.0, (dy - 1.0) * 3.0);
            } else if (dy < -0.65) {
               double fallDist = -dy;
               vertTicks = (float) Math.sqrt(fallDist * 2.0 / 0.08) * 0.65F;
            }
            deltaTicks = Math.max(0.25F, Math.max(horizTicks, vertTicks));
         }

         times[i] = times[i - 1] + deltaTicks;
      }

      return times;
   }

   /**
    * String-pulls {@code rawNodes} into a subsequence of {@link PathPoint}s while strictly preserving:
    * <ul>
    *   <li>Every {@link ParkourJump} takeoff ({@code landing - 1}) and landing ({@code landing}) pair as adjacent nodes</li>
    *   <li>{@link SmoothRules} ({@code slimeGuard} and {@code noShortcut} AABBs)</li>
    *   <li>{@code avoidRegions} exclusions</li>
    *   <li>Exact {@code BlockPos} correspondence with {@code rawNodes}</li>
    * </ul>
    */
   public static List<PathPoint> smoothPath(
      List<PathPoint> rawNodes,
      List<ParkourJump> jumps,
      boolean smoothEnabled,
      SmoothRules rules,
      WalkCosts costs,
      List<SpatialRegion> avoidRegions,
      HyperlaneWorldState world
   ) {
      if (rawNodes == null || rawNodes.isEmpty()) {
         return List.of();
      }
      int n = rawNodes.size();
      if (!smoothEnabled || n <= 2 || world == null) {
         return new ArrayList<>(rawNodes);
      }

      boolean[] mandatory = new boolean[n];
      mandatory[0] = true;
      mandatory[n - 1] = true;

      if (jumps != null) {
         for (ParkourJump jump : jumps) {
            int landIdx = jump.getLanding();
            if (landIdx >= 1 && landIdx < n) {
               mandatory[landIdx - 1] = true;
               mandatory[landIdx] = true;
            }
         }
      }

      // Mark mode transitions (liquid, climbable, sneak, steep drop/jump) as anchor barriers
      float maxStep = costs != null ? Math.max(0.6F, costs.stepHeight) : 0.6F;
      for (int i = 1; i < n - 1; i++) {
         PathPoint prev = rawNodes.get(i - 1);
         PathPoint cur = rawNodes.get(i);
         PathPoint next = rawNodes.get(i + 1);
         if (cur.isState() != prev.isState()
            || cur.isStateSecondary() != prev.isStateSecondary()
            || cur.isStateAlternate() != prev.isStateAlternate()
            || cur.isStateSecondary()
            || cur.isState()
            || Math.abs(cur.getFeet().y - prev.getFeet().y) > maxStep + 0.05
            || Math.abs(next.getFeet().y - cur.getFeet().y) > maxStep + 0.05) {
            mandatory[i] = true;
         }
      }

      List<PathPoint> smoothed = new ArrayList<>(n);
      int idx = 0;
      smoothed.add(rawNodes.get(0));

      while (idx < n - 1) {
         if (mandatory[idx] && idx + 1 < n && isJumpPair(jumps, idx + 1)) {
            idx++;
            smoothed.add(rawNodes.get(idx));
            continue;
         }

         // Find next mandatory barrier
         int barrier = idx + 1;
         while (barrier < n - 1 && !mandatory[barrier]) {
            barrier++;
         }

         int cur = idx;
         while (cur < barrier) {
            int bestNext = cur + 1;
            int maxLookahead = Math.min(barrier, cur + 32);
            for (int cand = maxLookahead; cand > cur + 1; cand--) {
               if (canShortcut(rawNodes, cur, cand, rules, costs, avoidRegions, maxStep, world)) {
                  bestNext = cand;
                  break;
               }
            }
            cur = bestNext;
            smoothed.add(rawNodes.get(cur));
         }
         idx = barrier;
      }

      return smoothed;
   }

   private static boolean isJumpPair(List<ParkourJump> jumps, int landingIdx) {
      if (jumps == null || jumps.isEmpty()) {
         return false;
      }
      for (int i = 0, n = jumps.size(); i < n; i++) {
         if (jumps.get(i).getLanding() == landingIdx) {
            return true;
         }
      }
      return false;
   }

   private static boolean canShortcut(
      List<PathPoint> rawNodes,
      int i,
      int j,
      SmoothRules rules,
      WalkCosts costs,
      List<SpatialRegion> avoidRegions,
      float maxStep,
      HyperlaneWorldState world
   ) {
      PathPoint a = rawNodes.get(i);
      PathPoint b = rawNodes.get(j);
      Vec3 fa = a.getFeet();
      Vec3 fb = b.getFeet();

      if (Math.abs(fb.y - fa.y) > maxStep + 0.08) {
         return false;
      }
      if (a.isState() || b.isState() || a.isStateSecondary() || b.isStateSecondary() || a.isStateAlternate() || b.isStateAlternate()) {
         return false;
      }

      if (rules != null) {
         List<?> noShortcut = rules.getNoShortcut();
         if (noShortcut != null && !noShortcut.isEmpty()) {
            for (Object boxObj : noShortcut) {
               AABB box = ((AABB) boxObj).inflate(0.32, 0.05, 0.32);
               if (segmentIntersectsBox(fa, fb, box)) {
                  return false;
               }
            }
         }
         if (rules.isSlimeGuard() && segmentCrossesSlime(fa, fb, world)) {
            return false;
         }
      }

      if (SearchModels.segmentHitsRegions(avoidRegions, fa, fb)) {
         return false;
      }

      NativePathfinderBridge.LineCheck check = world.checkDirectLine(fa, fb);
      if (check != null && (!check.isExists() || check.hasBigYChange() || check.hasLiquid())) {
         return false;
      }

      return world.hasDirectLineOfWalk(fa, fb, costs);
   }

   private static boolean segmentIntersectsBox(Vec3 a, Vec3 b, AABB box) {
      if (box.contains(a) || box.contains(b)) {
         return true;
      }
      return box.clip(a, b).isPresent();
   }

   private static boolean segmentCrossesSlime(Vec3 a, Vec3 b, HyperlaneWorldState world) {
      double dist = a.distanceTo(b);
      int samples = Math.max(2, Math.min(48, (int) Math.ceil(dist * 2.0)));
      for (int s = 0; s <= samples; s++) {
         Vec3 p = a.lerp(b, (double) s / (double) samples);
         int bx = (int) Math.floor(p.x);
         int by = (int) Math.floor(p.y - 0.05);
         int bz = (int) Math.floor(p.z);
         HyperlaneBlockEntry entry = world.getBlockEntryAt(bx, by, bz);
         if (entry.isSlime()) {
            return true;
         }
      }
      return false;
   }
}
