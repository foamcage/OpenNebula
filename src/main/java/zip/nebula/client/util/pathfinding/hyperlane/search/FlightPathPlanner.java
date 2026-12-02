package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathTimingProfile;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;

public final class FlightPathPlanner {
   private static final int[][] NEIGHBORS_26 = build26Neighbors();

   private FlightPathPlanner() {
   }

   public record FlightPlanLeg(PathSegment.Fly segment, float tickCost) {
   }

   private static int[][] build26Neighbors() {
      List<int[]> dirs = new ArrayList<>(26);
      for (int dx = -1; dx <= 1; dx++) {
         for (int dy = -1; dy <= 1; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (dx != 0 || dy != 0 || dz != 0) {
                  dirs.add(new int[]{dx, dy, dz});
               }
            }
         }
      }
      return dirs.toArray(new int[0][]);
   }

   public static FlightPlanLeg planFlight(
      Vec3 startFeet,
      Vec3 goalFeet,
      boolean takeoff,
      boolean land,
      double flyMargin,
      float reqTakeoffRise,
      PathTimingProfile timing,
      float flyWeight,
      List<SpatialRegion> blacklisted,
      Set<Long> avoidBlocks,
      SearchProgressTracker.SearchSession session,
      HyperlaneWorldState world
   ) {
      if (session.checkAbortStatus() != SearchModels.STATUS_FOUND) {
         return null;
      }

      double margin = Math.max(0.05, flyMargin);
      float flySpeed = timing != null && timing.getFlySpeed() > 0.05F ? timing.getFlySpeed() : 1.09F;
      float takeoffTicks = timing != null ? Math.max(0.0F, timing.getTakeoff()) : 14.0F;
      float landingTicks = timing != null ? Math.max(0.0F, timing.getLanding()) : 12.0F;
      float weight = flyWeight > 0.01F ? flyWeight : world.getTuningFloat("fly.weight", 1.3F);

      float defaultRise = world.getTuningFloat("fly.takeoff_rise", 2.0F);
      float desiredRise = Math.max(0.6F, reqTakeoffRise > 0.05F ? reqTakeoffRise : defaultRise);

      Vec3 cruiseStart = startFeet;
      float extraCoverPenalty = 0.0F;

      if (takeoff) {
         // Probe vertical takeoff clearance up to desiredRise while keeping horizDist < 0.3 && dy >= 0.5 for FlightSplineRoute
         Vec3 risen = findSafeTakeoffPoint(startFeet, desiredRise, margin, world);
         if (risen == null) {
            return null;
         }
         cruiseStart = risen;
         float coverHeight = world.getTuningFloat("plan.cover_height", 6.0F);
         float coveredPenalty = world.getTuningFloat("plan.covered_takeoff", 20.0F);
         double headClear = probeCeilingClearance(startFeet, coverHeight, world);
         if (headClear < coverHeight) {
            extraCoverPenalty = (float) ((coverHeight - headClear) / Math.max(1.0F, coverHeight)) * coveredPenalty;
         }
      }

      Vec3 cruiseEnd = goalFeet;
      if (land) {
         double hoverRise = Math.max(1.0, margin + 0.25);
         Vec3 aboveGoal = new Vec3(goalFeet.x, goalFeet.y + hoverRise, goalFeet.z);
         Vec3 goalClear = new Vec3(goalFeet.x, goalFeet.y + 0.02, goalFeet.z);
         if (world.isPassableBody(aboveGoal.x, aboveGoal.y, aboveGoal.z, 0.6 + margin, 1.8)
            && world.hasClearFlightCorridor(aboveGoal, goalClear, 0.0)) {
            cruiseEnd = aboveGoal;
         }
      }

      List<Vec3> rawWaypoints = findAirCorridorWaypoints(
         cruiseStart,
         cruiseEnd,
         margin,
         blacklisted,
         avoidBlocks,
         session,
         world
      );
      if (rawWaypoints == null || rawWaypoints.isEmpty()) {
         return null;
      }

      List<Vec3> assembled = new ArrayList<>(rawWaypoints.size() + 3);
      if (takeoff) {
         assembled.add(startFeet);
      }
      for (Vec3 pt : rawWaypoints) {
         appendDistinct(assembled, pt);
      }
      if (land) {
         appendDistinct(assembled, goalFeet);
      }
      if (assembled.isEmpty()) {
         assembled.add(goalFeet);
      }

      // Apply Catmull-Rom curve corner rounding controlled by fly.round and spacing controlled by fly.spacing
      float roundStrength = world.getTuningFloat("fly.round", 1.0F);
      float spacing = Math.max(0.5F, world.getTuningFloat("fly.spacing", 1.0F));
      List<Vec3> finalPoints = roundStrength > 0.05F && assembled.size() >= 3
         ? smoothFlightPolyline(assembled, takeoff, land, roundStrength, spacing, margin, blacklisted, world)
         : assembled;

      if (finalPoints.isEmpty()) {
         finalPoints = Collections.singletonList(goalFeet);
      }

      float rawDist = 0.0F;
      float clearanceCost = 0.0F;
      float near1 = world.getTuningFloat("fly.near1", 6.0F);
      float near2 = world.getTuningFloat("fly.near2", 2.0F);
      float near3 = world.getTuningFloat("fly.near3", 0.5F);
      float reach = Math.max(3.0F, world.getTuningFloat("fly.reach", 8.0F));
      float comfort = world.getTuningFloat("fly.plan_comfort", 0.25F);

      Vec3 prev = startFeet;
      for (int i = 0, n = finalPoints.size(); i < n; i++) {
         Vec3 cur = finalPoints.get(i);
         double segLen = prev.distanceTo(cur);
         rawDist += (float) segLen;

         Vec3 mid = prev.lerp(cur, 0.5);
         double clr = world.minObstacleClearance(mid, Math.min(4.0, reach));
         if (clr < 1.0) {
            clearanceCost += near1 * (float) (1.0 - clr) * comfort;
         } else if (clr < 2.0) {
            clearanceCost += near2 * (float) (2.0 - clr) * comfort;
         } else if (clr < 3.0) {
            clearanceCost += near3 * (float) (3.0 - clr) * comfort;
         }
         prev = cur;
      }

      float travelTicks = (rawDist / flySpeed) * weight;
      if (takeoff) {
         travelTicks += takeoffTicks + extraCoverPenalty;
      }
      if (land) {
         travelTicks += landingTicks;
      }
      travelTicks += clearanceCost;

      PathSegment.Fly flySeg = new PathSegment.Fly(finalPoints, takeoff, land);
      return new FlightPlanLeg(flySeg, Math.max(1.0F, travelTicks));
   }

   private static Vec3 findSafeTakeoffPoint(Vec3 startFeet, float desiredRise, double margin, HyperlaneWorldState world) {
      float minSafeRise = (float) Math.max(0.65, margin + 0.1);
      float[] candidates = new float[]{
         Math.max(minSafeRise, desiredRise),
         Math.max(minSafeRise, desiredRise * 0.65F),
         minSafeRise
      };
      Vec3 groundClear = new Vec3(startFeet.x, startFeet.y + 0.02, startFeet.z);
      for (float rise : candidates) {
         Vec3 candidate = new Vec3(startFeet.x, startFeet.y + rise, startFeet.z);
         if (world.isPassableBody(candidate.x, candidate.y, candidate.z, 0.6 + Math.min(0.25, margin), 1.8)
            && world.hasClearFlightCorridor(groundClear, candidate, 0.0)) {
            return candidate;
         }
      }
      return null;
   }

   private static double probeCeilingClearance(Vec3 feet, float maxProbe, HyperlaneWorldState world) {
      int x = (int) Math.floor(feet.x);
      int z = (int) Math.floor(feet.z);
      int baseY = (int) Math.floor(feet.y + 1.8);
      int topY = baseY + Math.max(1, (int) Math.ceil(maxProbe));
      for (int y = baseY; y <= topY; y++) {
         if (!world.getBlockEntryAt(x, y, z).isAir()) {
            return Math.max(0.0, y - (feet.y + 1.8));
         }
      }
      return maxProbe;
   }

   private static List<Vec3> findAirCorridorWaypoints(
      Vec3 start,
      Vec3 end,
      double margin,
      List<SpatialRegion> blacklisted,
      Set<Long> avoidBlocks,
      SearchProgressTracker.SearchSession session,
      HyperlaneWorldState world
   ) {
      if (start.distanceToSqr(end) < 0.04) {
         return Collections.singletonList(end);
      }

      if (!SearchModels.segmentHitsRegions(blacklisted, start, end)
         && world.hasClearFlightCorridor(start, end, margin)) {
         return Arrays.asList(start, end);
      }

      // Coarse-to-fine 3D Theta* voxel search (step = 2 blocks if far, 1 block if local)
      double totalDist = start.distanceTo(end);
      int step = totalDist > 48.0 ? 2 : 1;
      int sx = quantize(start.x, step);
      int sy = quantize(start.y, step);
      int sz = quantize(start.z, step);
      int gx = quantize(end.x, step);
      int gy = quantize(end.y, step);
      int gz = quantize(end.z, step);

      long goalPacked = BlockPos.asLong(gx, gy, gz);
      int maxVoxelExpansions = Math.min(8_000, Math.max(512, session.maxExpansions / 8));

      Map<Long, AirNode> nodes = new HashMap<>(512);
      PriorityQueue<AirNode> open = new PriorityQueue<>((a, b) -> Float.compare(a.f, b.f));

      long startPacked = BlockPos.asLong(sx, sy, sz);
      AirNode root = new AirNode(startPacked, sx, sy, sz, start, 0.0F, (float) totalDist, null);
      nodes.put(startPacked, root);
      open.add(root);

      int localExpanded = 0;
      while (!open.isEmpty() && localExpanded < maxVoxelExpansions) {
         AirNode cur = open.poll();
         if (cur.closed) {
            continue;
         }
         cur.closed = true;
         localExpanded++;

         if (session.stepExpansion() != SearchModels.STATUS_FOUND) {
            return null;
         }

         if (cur.packed == goalPacked || cur.pos.distanceToSqr(end) <= (step * step + 1.5)) {
            if (world.hasClearFlightCorridor(cur.pos, end, Math.min(0.15, margin))) {
               return extractAndStringPullAirNodes(cur, end, margin, blacklisted, world);
            }
         }

         for (int[] d : NEIGHBORS_26) {
            int nx = cur.x + d[0] * step;
            int ny = cur.y + d[1] * step;
            int nz = cur.z + d[2] * step;
            if (ny < -62 || ny > 318) {
               continue;
            }
            long nKey = BlockPos.asLong(nx, ny, nz);
            if (avoidBlocks != null && avoidBlocks.contains(nKey)) {
               continue;
            }
            AirNode existing = nodes.get(nKey);
            if (existing != null && existing.closed) {
               continue;
            }

            Vec3 candPos = nKey == goalPacked ? end : new Vec3(nx + 0.5, ny + 0.2, nz + 0.5);
            if (SearchModels.isExcludedPoint(blacklisted, candPos)) {
               continue;
            }
            if (!world.isPassableBody(candPos.x, candPos.y, candPos.z, 0.6 + margin * 2.0, 1.8 + margin)) {
               continue;
            }
            if (!world.hasClearFlightCorridor(cur.pos, candPos, margin)) {
               continue;
            }

            // Theta* line-of-sight parent shortcut
            AirNode bestParent = cur;
            float baseG = cur.g + (float) cur.pos.distanceTo(candPos);
            if (cur.parent != null
               && !SearchModels.segmentHitsRegions(blacklisted, cur.parent.pos, candPos)
               && world.hasClearFlightCorridor(cur.parent.pos, candPos, margin)) {
               float shortcutG = cur.parent.g + (float) cur.parent.pos.distanceTo(candPos);
               if (shortcutG <= baseG + 0.01F) {
                  bestParent = cur.parent;
                  baseG = shortcutG;
               }
            }

            double clr = world.minObstacleClearance(candPos, 2.5);
            float clrPenalty = clr < 1.0 ? (float) ((1.0 - clr) * 2.5) : 0.0F;
            float tentativeG = baseG + clrPenalty;

            if (existing == null) {
               float h = (float) candPos.distanceTo(end);
               AirNode next = new AirNode(nKey, nx, ny, nz, candPos, tentativeG, tentativeG + h, bestParent);
               nodes.put(nKey, next);
               open.add(next);
            } else if (tentativeG + 1.0E-4F < existing.g) {
               float h = existing.f - existing.g;
               existing.g = tentativeG;
               existing.f = tentativeG + h;
               existing.parent = bestParent;
               open.add(existing);
            }
         }
      }

      return null;
   }

   private static List<Vec3> extractAndStringPullAirNodes(
      AirNode goalNode,
      Vec3 exactEnd,
      double margin,
      List<SpatialRegion> blacklisted,
      HyperlaneWorldState world
   ) {
      List<Vec3> rev = new ArrayList<>();
      rev.add(exactEnd);
      for (AirNode c = goalNode; c != null; c = c.parent) {
         rev.add(c.pos);
      }
      Collections.reverse(rev);

      List<Vec3> pulled = new ArrayList<>(rev.size());
      int i = 0;
      pulled.add(rev.get(0));
      while (i < rev.size() - 1) {
         int next = i + 1;
         for (int j = rev.size() - 1; j > i + 1; j--) {
            if (!SearchModels.segmentHitsRegions(blacklisted, rev.get(i), rev.get(j))
               && world.hasClearFlightCorridor(rev.get(i), rev.get(j), margin)) {
               next = j;
               break;
            }
         }
         i = next;
         appendDistinct(pulled, rev.get(i));
      }
      return pulled;
   }

   private static List<Vec3> smoothFlightPolyline(
      List<Vec3> controlPts,
      boolean preserveVerticalTakeoffShaft,
      boolean preserveLandingDescent,
      float roundStrength,
      float spacing,
      double margin,
      List<SpatialRegion> blacklisted,
      HyperlaneWorldState world
   ) {
      int startSmoothIdx = preserveVerticalTakeoffShaft && controlPts.size() >= 3 ? 1 : 0;
      int endSmoothExclusive = preserveLandingDescent && controlPts.size() - startSmoothIdx >= 3
         ? controlPts.size() - 2
         : controlPts.size() - 1;

      List<Vec3> result = new ArrayList<>(controlPts.size() * 2);
      if (startSmoothIdx == 1) {
         result.add(controlPts.get(0));
      }
      appendDistinct(result, controlPts.get(startSmoothIdx));

      float tension = Math.min(1.0F, Math.max(0.15F, roundStrength * 0.5F));

      for (int i = startSmoothIdx; i < endSmoothExclusive; i++) {
         Vec3 p1 = controlPts.get(i);
         Vec3 p2 = controlPts.get(i + 1);
         Vec3 p0 = i > startSmoothIdx ? controlPts.get(i - 1) : p1;
         Vec3 p3 = i + 2 <= endSmoothExclusive ? controlPts.get(i + 2) : p2;

         double segLen = p1.distanceTo(p2);
         int subdivisions = segLen > spacing * 1.6 && (p0 != p1 || p3 != p2)
            ? Math.min(6, Math.max(2, (int) Math.round(segLen / Math.max(1.5, spacing * 2.0))))
            : 1;

         if (subdivisions <= 1) {
            appendDistinct(result, p2);
            continue;
         }

         List<Vec3> subCandidates = new ArrayList<>(subdivisions);
         boolean allClear = true;
         Vec3 prev = p1;
         for (int s = 1; s <= subdivisions; s++) {
            double t = (double) s / (double) subdivisions;
            Vec3 cr = s == subdivisions ? p2 : catmullRom(p0, p1, p2, p3, t, tension);
            if (SearchModels.segmentHitsRegions(blacklisted, prev, cr)
               || !world.hasClearFlightCorridor(prev, cr, margin * 0.85)) {
               allClear = false;
               break;
            }
            subCandidates.add(cr);
            prev = cr;
         }

         if (allClear) {
            for (Vec3 c : subCandidates) {
               appendDistinct(result, c);
            }
         } else {
            appendDistinct(result, p2);
         }
      }

      for (int tail = endSmoothExclusive + 1; tail < controlPts.size(); tail++) {
         appendDistinct(result, controlPts.get(tail));
      }

      return result;
   }

   private static Vec3 catmullRom(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, double t, float tau) {
      double t2 = t * t;
      double t3 = t2 * t;
      double m1x = tau * (p2.x - p0.x);
      double m1y = tau * (p2.y - p0.y);
      double m1z = tau * (p2.z - p0.z);
      double m2x = tau * (p3.x - p1.x);
      double m2y = tau * (p3.y - p1.y);
      double m2z = tau * (p3.z - p1.z);

      double h00 = 2.0 * t3 - 3.0 * t2 + 1.0;
      double h10 = t3 - 2.0 * t2 + t;
      double h01 = -2.0 * t3 + 3.0 * t2;
      double h11 = t3 - t2;

      return new Vec3(
         h00 * p1.x + h10 * m1x + h01 * p2.x + h11 * m2x,
         h00 * p1.y + h10 * m1y + h01 * p2.y + h11 * m2y,
         h00 * p1.z + h10 * m1z + h01 * p2.z + h11 * m2z
      );
   }

   private static void appendDistinct(List<Vec3> list, Vec3 pt) {
      if (pt == null) {
         return;
      }
      if (list.isEmpty() || list.get(list.size() - 1).distanceToSqr(pt) > 1.0E-4) {
         list.add(pt);
      }
   }

   private static int quantize(double v, int step) {
      return Math.floorDiv((int) Math.floor(v), step) * step;
   }

   private static final class AirNode {
      final long packed;
      final int x;
      final int y;
      final int z;
      final Vec3 pos;
      float g;
      float f;
      AirNode parent;
      boolean closed;

      AirNode(long packed, int x, int y, int z, Vec3 pos, float g, float f, AirNode parent) {
         this.packed = packed;
         this.x = x;
         this.y = y;
         this.z = z;
         this.pos = pos;
         this.g = g;
         this.f = f;
         this.parent = parent;
      }
   }
}
