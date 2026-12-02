package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneBlockEntry;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;

public final class ParkourSimulator {
   private static final double PLAYER_HALF_WIDTH = 0.3;
   private static final double PLAYER_HEIGHT = 1.8;
   private static final int MAX_AIR_TICKS = 22;

   private static final int[][] CANDIDATE_OFFSETS = buildCandidateOffsets();

   private ParkourSimulator() {
   }

   public record EvaluatedJump(
      BlockPos landingBlock,
      SurfaceInfo landingSurface,
      ParkourJump jump,
      float totalCost
   ) {
   }

   private static int[][] buildCandidateOffsets() {
      List<int[]> list = new ArrayList<>(80);
      for (int dx = -5; dx <= 5; dx++) {
         for (int dz = -5; dz <= 5; dz++) {
            int distSq = dx * dx + dz * dz;
            if (distSq < 4 || distSq > 29) {
               continue;
            }
            list.add(new int[]{dx, dz});
         }
      }
      list.sort((a, b) -> Integer.compare(a[0] * a[0] + a[1] * a[1], b[0] * b[0] + b[1] * b[1]));
      return list.toArray(new int[0][]);
   }

   public static List<EvaluatedJump> expandParkourJumps(
      BlockPos fromBlock,
      Vec3 fromFeet,
      Vec3 approachDir,
      WalkCosts costs,
      List<SpatialRegion> avoidRegions,
      HyperlaneWorldState world
   ) {
      if (!costs.isParkour() || world.getTuningFloat("parkour.enabled", 1.0F) <= 0.5F) {
         return List.of();
      }
      HyperlaneBlockEntry fromEntry = world.getBlockEntryAt(fromBlock);
      if (fromEntry.isLiquid() || fromEntry.isClimbable()) {
         return List.of();
      }
      // Need headroom to jump off the takeoff block (unless edge takeoff clears ceiling)
      boolean ceilingRightAbove = !world.isPassableBody(fromFeet.x, fromFeet.y + 0.42, fromFeet.z, 0.6, PLAYER_HEIGHT);

      float vSprint = resolveSprintSpeed(costs);
      float jumpVel = costs.getJumpVelocity() > 0.05F ? costs.getJumpVelocity() : 0.42F;
      float gravity = costs.gravity > 0.005F ? costs.gravity : 0.08F;

      List<EvaluatedJump> results = new ArrayList<>(8);

      for (int[] off : CANDIDATE_OFFSETS) {
         int dx = off[0];
         int dz = off[1];
         double horizCenterDist = Math.hypot(dx, dz);

         // Quick check that there is an actual gap (air, drop, liquid, or hazard) at step 1 toward target
         int stepX = fromBlock.getX() + Integer.signum(dx);
         int stepZ = fromBlock.getZ() + Integer.signum(dz);
         if (!hasGapBetween(fromBlock, fromFeet.y, stepX, stepZ, dx, dz, world)) {
            continue;
         }

         // Search target landing surface in dy = +2 down to -4
         SurfaceInfo targetSurface = findLandingSurface(
            fromBlock.getX() + dx,
            (int) Math.floor(fromFeet.y),
            fromBlock.getZ() + dz,
            world
         );
         if (targetSurface == null) {
            continue;
         }

         BlockPos toBlock = targetSurface.getBlock();
         Vec3 toFeet = targetSurface.getFeet();
         double rise = toFeet.y - fromFeet.y;
         if (rise > Math.max(1.35, costs.getJumpHeight() + 0.15) || rise < -4.5) {
            continue;
         }

         HyperlaneBlockEntry landEntry = world.getBlockEntryAt(toBlock);
         if (landEntry.isLiquid() || landEntry.isHazard() || landEntry.isDamageHazard()) {
            continue;
         }
         if (SearchModels.isExcludedPoint(avoidRegions, toFeet)) {
            continue;
         }
         if (!world.isPassableBody(toFeet.x, toFeet.y + 0.02, toFeet.z, 0.6, PLAYER_HEIGHT)) {
            continue;
         }

         // Max physically reachable horizontal range check before tick simulation
         double maxReach = vSprint * 16.0 + 1.8 - rise * 0.65;
         if (horizCenterDist > maxReach) {
            continue;
         }

         EvaluatedJump sim = simulateBestJump(
            fromBlock,
            fromFeet,
            toBlock,
            targetSurface,
            landEntry,
            approachDir,
            ceilingRightAbove,
            vSprint,
            jumpVel,
            gravity,
            avoidRegions,
            world
         );
         if (sim != null) {
            results.add(sim);
         }
      }

      return results;
   }

   private static boolean hasGapBetween(
      BlockPos fromBlock,
      double fromY,
      int firstX,
      int firstZ,
      int totalDx,
      int totalDz,
      HyperlaneWorldState world
   ) {
      int steps = Math.max(Math.abs(totalDx), Math.abs(totalDz));
      for (int s = 1; s < steps; s++) {
         int cx = fromBlock.getX() + (int) Math.round((double) (totalDx * s) / steps);
         int cz = fromBlock.getZ() + (int) Math.round((double) (totalDz * s) / steps);
         SurfaceInfo mid = world.querySurfaceAtBlock(cx, (int) Math.floor(fromY), cz);
         if (mid == null) {
            return true;
         }
         HyperlaneBlockEntry e = world.getBlockEntryAt(mid.getBlock());
         if (e.isLiquid() || e.isHazard() || e.isDamageHazard()) {
            return true;
         }
         if (mid.getTop() < fromY - 0.65) {
            return true;
         }
      }
      // Also allow 1-block pillar / wall jump if firstX, firstZ has no flat walkable top
      SurfaceInfo adj = world.querySurfaceAtBlock(firstX, (int) Math.floor(fromY), firstZ);
      return adj == null || adj.getTop() < fromY - 0.65;
   }

   private static SurfaceInfo findLandingSurface(int x, int baseY, int z, HyperlaneWorldState world) {
      int[] dyOrder = new int[]{0, 1, -1, -2, 2, -3, -4};
      for (int dy : dyOrder) {
         SurfaceInfo s = world.querySurfaceAtBlock(x, baseY + dy, z);
         if (s != null && s.getBlock().getX() == x && s.getBlock().getZ() == z) {
            double actualDy = s.getFeet().y - baseY;
            if (actualDy >= -4.5 && actualDy <= 2.25) {
               return s;
            }
         }
      }
      return null;
   }

   private static EvaluatedJump simulateBestJump(
      BlockPos fromBlock,
      Vec3 fromFeet,
      BlockPos toBlock,
      SurfaceInfo toSurface,
      HyperlaneBlockEntry landEntry,
      Vec3 approachDir,
      boolean ceilingAboveTakeoff,
      float vSprint,
      float jumpVel,
      float gravity,
      List<SpatialRegion> avoidRegions,
      HyperlaneWorldState world
   ) {
      Vec3 toCenter = toSurface.getFeet();
      double dirX = toCenter.x - fromFeet.x;
      double dirZ = toCenter.z - fromFeet.z;
      double horizLen = Math.hypot(dirX, dirZ);
      if (horizLen < 1.1) {
         return null;
      }
      double ux = dirX / horizLen;
      double uz = dirZ / horizLen;
      float baseYaw = SearchModels.wrapDegrees((float) (-Math.toDegrees(Math.atan2(ux, uz))));

      // Measure runway behind takeoff along (-ux, -uz)
      float runway = measureRunway(fromFeet, ux, uz, world);
      float launchSpeed = computeLaunchSpeed(vSprint, runway, approachDir, ux, uz);

      // Takeoff point near the front edge of the takeoff block (+0.26 along jump direction)
      double edgeShift = ceilingAboveTakeoff ? 0.34 : 0.24;
      Vec3 takeoffFeet = new Vec3(
         clampToBlock(fromBlock.getX(), fromFeet.x + ux * edgeShift),
         fromFeet.y,
         clampToBlock(fromBlock.getZ(), fromFeet.z + uz * edgeShift)
      );
      if (!world.isPassableBody(takeoffFeet.x, takeoffFeet.y + 0.02, takeoffFeet.z, 0.6, PLAYER_HEIGHT)) {
         takeoffFeet = fromFeet;
      }

      boolean narrowLanding = landEntry.isFenceOrWall() || !landEntry.hasFullTopFace();
      boolean backBlocked = !world.isPassableBody(
         toCenter.x + ux * 0.85,
         toCenter.y + 0.05,
         toCenter.z + uz * 0.85,
         0.6,
         PLAYER_HEIGHT
      ) || world.querySurfaceAtBlock(
         toBlock.getX() + (int) Math.round(ux),
         toBlock.getY(),
         toBlock.getZ() + (int) Math.round(uz)
      ) == null;

      GapHazard gapHazard = inspectGapFloor(fromFeet, toCenter, world);

      // Try standard straight jump configurations: full sprint hold vs braking hold
      int[] liftOptions = ceilingAboveTakeoff ? new int[]{0} : new int[]{0, 1};
      int[] holdModes = backBlocked ? new int[]{0xFFFF, 6, 4} : new int[]{0xFFFF, 8};

      SimOutcome best = null;
      for (int lift : liftOptions) {
         Vec3 actualTakeoff = lift == 0
            ? takeoffFeet
            : new Vec3(fromFeet.x + ux * 0.05, fromFeet.y, fromFeet.z + uz * 0.05);
         for (int holdCap : holdModes) {
            SimOutcome out = runAirSimulation(
               actualTakeoff,
               toBlock,
               toCenter.y,
               baseYaw,
               launchSpeed,
               vSprint,
               jumpVel,
               gravity,
               lift,
               holdCap,
               -1,
               0.0F,
               avoidRegions,
               world
            );
            if (out != null && (best == null || out.margin > best.margin)) {
               best = out;
            }
         }
      }

      // If straight jump collided with an obstacle pillar, test neo / corner-wrap mid-air turn
      if (best == null && horizLen <= 4.5) {
         float[] neoOffsets = new float[]{28.0F, -28.0F};
         for (float offsetDeg : neoOffsets) {
            float startYaw = SearchModels.wrapDegrees(baseYaw + offsetDeg);
            float turnBack = -offsetDeg * 1.45F;
            SimOutcome neo = runAirSimulation(
               takeoffFeet,
               toBlock,
               toCenter.y,
               startYaw,
               launchSpeed,
               vSprint,
               jumpVel,
               gravity,
               0,
               0xFFFF,
               3,
               turnBack,
               avoidRegions,
               world
            );
            if (neo != null && (best == null || neo.margin > best.margin)) {
               best = neo;
            }
         }
      }

      if (best == null) {
         return null;
      }

      boolean stops = backBlocked || best.hold < 0xFFFF;
      boolean tight = best.hitHead || ceilingAboveTakeoff || best.minClearance < 0.08F;
      int resolvedHold = best.hold >= MAX_AIR_TICKS ? Integer.MAX_VALUE : best.hold;

      ParkourJump jump = new ParkourJump(
         0, // landing index in raw is patched when constructing WalkSearchResult
         best.takeoffPos,
         best.landingPos,
         best.initialYaw,
         runway,
         launchSpeed,
         resolvedHold,
         best.lift,
         best.airTicks,
         best.margin,
         tight,
         narrowLanding,
         stops,
         gapHazard.lava,
         gapHazard.drop,
         best.turnAt,
         best.turnDeg,
         1
      );

      float cost = priceParkourJump(jump, fromFeet.y, toCenter.y, approachDir, ux, uz, world);
      return new EvaluatedJump(toBlock, toSurface, jump, cost);
   }

   private static final class SimOutcome {
      final Vec3 takeoffPos;
      final Vec3 landingPos;
      final float initialYaw;
      final int lift;
      final int hold;
      final int airTicks;
      final float margin;
      final boolean hitHead;
      final float minClearance;
      final int turnAt;
      final float turnDeg;

      SimOutcome(
         Vec3 takeoffPos,
         Vec3 landingPos,
         float initialYaw,
         int lift,
         int hold,
         int airTicks,
         float margin,
         boolean hitHead,
         float minClearance,
         int turnAt,
         float turnDeg
      ) {
         this.takeoffPos = takeoffPos;
         this.landingPos = landingPos;
         this.initialYaw = initialYaw;
         this.lift = lift;
         this.hold = hold;
         this.airTicks = airTicks;
         this.margin = margin;
         this.hitHead = hitHead;
         this.minClearance = minClearance;
         this.turnAt = turnAt;
         this.turnDeg = turnDeg;
      }
   }

   private static SimOutcome runAirSimulation(
      Vec3 takeoff,
      BlockPos targetBlock,
      double targetTopY,
      float initialYaw,
      float launchSpeed,
      float vSprint,
      float jumpVel,
      float gravity,
      int lift,
      int holdTicks,
      int turnAt,
      float turnDeg,
      List<SpatialRegion> avoidRegions,
      HyperlaneWorldState world
   ) {
      double x = takeoff.x;
      double y = takeoff.y;
      double z = takeoff.z;

      double yawRad = Math.toRadians(initialYaw);
      double sinYaw = -Math.sin(yawRad);
      double cosYaw = Math.cos(yawRad);

      // Initial jump tick velocity: ground velocity + 0.2 sprint-jump impulse
      double speedScale = Math.max(0.5, vSprint / 0.28061674);
      double jumpBoostHoriz = 0.2 * Math.min(1.35, speedScale);
      double vx = sinYaw * (launchSpeed * 0.78 + jumpBoostHoriz);
      double vz = cosYaw * (launchSpeed * 0.78 + jumpBoostHoriz);
      double vy = jumpVel;

      double airAccelBase = 0.026 * speedScale;
      boolean hitHead = false;
      float minClearance = 0.35F;

      double minTargetX = targetBlock.getX() + 0.06;
      double maxTargetX = targetBlock.getX() + 0.94;
      double minTargetZ = targetBlock.getZ() + 0.06;
      double maxTargetZ = targetBlock.getZ() + 0.94;

      for (int tick = 1; tick <= MAX_AIR_TICKS; tick++) {
         // Vertical step first
         double nextY = y + vy;
         AABB vertBox = playerBox(x, nextY, z);
         if (world.intersectsCollision(vertBox)) {
            if (vy > 0.0) {
               hitHead = true;
               vy = 0.0;
               nextY = y;
            } else {
               // Landed on a surface
               if (Math.abs(y - targetTopY) <= 0.65 && isOverLandingFootprint(x, z, targetBlock)) {
                  Vec3 landPos = new Vec3(
                     clamp(x, minTargetX, maxTargetX),
                     targetTopY,
                     clamp(z, minTargetZ, maxTargetZ)
                  );
                  if (world.isPassableBody(landPos.x, landPos.y + 0.02, landPos.z, 0.6, PLAYER_HEIGHT)
                     && !SearchModels.isExcludedPoint(avoidRegions, landPos)) {
                     float margin = computeLandingMargin(landPos.x, landPos.z, targetBlock);
                     return new SimOutcome(
                        takeoff,
                        landPos,
                        initialYaw,
                        lift,
                        holdTicks,
                        tick,
                        margin,
                        hitHead,
                        minClearance,
                        turnAt,
                        turnDeg
                     );
                  }
               }
               return null;
            }
         }
         y = nextY;

         // Horizontal X/Z step
         double nextX = x + vx;
         if (world.intersectsCollision(playerBox(nextX, y + 0.01, z))) {
            vx = 0.0;
            minClearance = 0.02F;
         } else {
            x = nextX;
         }

         double nextZ = z + vz;
         if (world.intersectsCollision(playerBox(x, y + 0.01, nextZ))) {
            vz = 0.0;
            minClearance = 0.02F;
         } else {
            z = nextZ;
         }

         if (SearchModels.isExcludedPoint(avoidRegions, new Vec3(x, y, z))) {
            return null;
         }

         // Check landing touchdown when descending onto targetTopY
         if (vy <= 0.0 && y <= targetTopY + 0.22 && y >= targetTopY - 0.45 && isOverLandingFootprint(x, z, targetBlock)) {
            Vec3 landPos = new Vec3(
               clamp(x, minTargetX, maxTargetX),
               targetTopY,
               clamp(z, minTargetZ, maxTargetZ)
            );
            if (world.isPassableBody(landPos.x, landPos.y + 0.02, landPos.z, 0.6, PLAYER_HEIGHT)) {
               float margin = computeLandingMargin(landPos.x, landPos.z, targetBlock);
               return new SimOutcome(
                  takeoff,
                  landPos,
                  initialYaw,
                  lift,
                  holdTicks,
                  tick,
                  margin,
                  hitHead,
                  minClearance,
                  turnAt,
                  turnDeg
               );
            }
         }

         if (y < targetTopY - 1.25) {
            return null;
         }

         // End-of-tick Minecraft drag & gravity, then next-tick air input
         vy = (vy - gravity) * 0.98;
         vx *= 0.91;
         vz *= 0.91;

         if (tick < holdTicks) {
            float activeYaw = turnAt >= 0 && tick >= turnAt ? initialYaw + turnDeg : initialYaw;
            double rad = Math.toRadians(activeYaw);
            vx += -Math.sin(rad) * airAccelBase * 0.98;
            vz += Math.cos(rad) * airAccelBase * 0.98;
         }
      }

      return null;
   }

   private static float priceParkourJump(
      ParkourJump jump,
      double fromY,
      double toY,
      Vec3 approachDir,
      double ux,
      double uz,
      HyperlaneWorldState world
   ) {
      float base = world.getTuningFloat("parkour.base", 1.5F);
      float marginWeight = world.getTuningFloat("parkour.margin", 8.0F);
      float marginRoom = world.getTuningFloat("parkour.margin_room", 0.3F);
      float tightPenalty = world.getTuningFloat("parkour.tight", 6.0F);
      float narrowPenalty = world.getTuningFloat("parkour.narrow", 12.0F);
      float neoPenalty = world.getTuningFloat("parkour.neo", 30.0F);
      float momentumPenalty = world.getTuningFloat("parkour.momentum", 30.0F);
      float settlePenalty = world.getTuningFloat("parkour.settle", 4.0F);
      float fallWeight = world.getTuningFloat("parkour.fall", 1.0F);
      float voidPenalty = world.getTuningFloat("parkour.void", 60.0F);
      float lavaPenalty = world.getTuningFloat("parkour.lava", 60.0F);
      float missShare = world.getTuningFloat("parkour.miss_share", 0.15F);

      float cost = base + jump.getAirTicks() * 0.32F;

      if (marginRoom > 1.0E-4F && jump.getMargin() < marginRoom) {
         float deficit = (marginRoom - jump.getMargin()) / marginRoom;
         cost += marginWeight * deficit * deficit;
      }
      if (jump.isTight()) {
         cost += tightPenalty;
      }
      if (jump.isNarrow()) {
         cost += narrowPenalty;
      }
      if (jump.getTurnAt() >= 0) {
         cost += neoPenalty;
      }
      if (jump.isStops()) {
         cost += settlePenalty;
      }

      if (approachDir != null && jump.getRunway() < 1.1F) {
         double dot = approachDir.x * ux + approachDir.z * uz;
         if (dot < 0.5) {
            cost += (float) ((0.5 - dot) * 0.5 * momentumPenalty);
         }
      }

      double fall = Math.max(0.0, fromY - toY);
      if (fall > 0.5) {
         cost += (float) (fall * fallWeight);
      }

      float hazardCost = 0.0F;
      if (Float.isInfinite(jump.drop)) {
         hazardCost = voidPenalty;
      } else if (jump.lava) {
         hazardCost = lavaPenalty;
      } else if (jump.drop > 3.5F) {
         hazardCost = Math.min(24.0F, (jump.drop - 3.0F) * 1.5F);
      }
      cost += missShare * hazardCost;

      return Math.max(1.0F, cost);
   }

   private record GapHazard(float drop, boolean lava) {
   }

   private static GapHazard inspectGapFloor(Vec3 fromFeet, Vec3 toFeet, HyperlaneWorldState world) {
      Vec3 mid = fromFeet.lerp(toFeet, 0.5);
      int mx = (int) Math.floor(mid.x);
      int mz = (int) Math.floor(mid.z);
      int startY = (int) Math.floor(Math.min(fromFeet.y, toFeet.y));
      int minScanY = Math.max(-64, startY - 40);

      for (int y = startY; y >= minScanY; y--) {
         HyperlaneBlockEntry entry = world.getBlockEntryAt(mx, y, mz);
         if (entry.isLava()) {
            return new GapHazard((float) Math.max(0.0, startY - y), true);
         }
         if (entry.isWater()) {
            return new GapHazard((float) Math.max(0.0, startY - (y + 1)), false);
         }
         if (!entry.isAir() && entry.getTopHeight() > 0.0) {
            double top = y + entry.getTopHeight();
            return new GapHazard((float) Math.max(0.0, Math.min(fromFeet.y, toFeet.y) - top), false);
         }
      }
      return new GapHazard(Float.POSITIVE_INFINITY, false);
   }

   private static float measureRunway(Vec3 fromFeet, double ux, double uz, HyperlaneWorldState world) {
      float runway = 0.55F;
      for (int step = 1; step <= 4; step++) {
         double dist = step * 0.45;
         double rx = fromFeet.x - ux * dist;
         double rz = fromFeet.z - uz * dist;
         SurfaceInfo back = world.querySurfaceAtPoint(rx, fromFeet.y + 0.5, rz);
         if (back == null || Math.abs(back.getFeet().y - fromFeet.y) > 0.55) {
            break;
         }
         if (!world.isPassableBody(rx, back.getFeet().y + 0.02, rz, 0.6, PLAYER_HEIGHT)) {
            break;
         }
         runway = 0.55F + (float) dist;
      }
      return runway;
   }

   private static float computeLaunchSpeed(float vSprint, float runway, Vec3 approachDir, double ux, double uz) {
      float ratio = Math.min(1.0F, 0.58F + runway * 0.24F);
      if (approachDir != null) {
         double dot = approachDir.x * ux + approachDir.z * uz;
         if (dot > 0.7) {
            ratio = Math.min(1.0F, ratio + 0.14F);
         } else if (dot < 0.0) {
            ratio = Math.max(0.52F, ratio - 0.12F);
         }
      }
      return vSprint * ratio;
   }

   public static float resolveSprintSpeed(WalkCosts costs) {
      if (costs != null && costs.getSprintSpeed() > 0.02F && Float.isFinite(costs.getSprintSpeed())) {
         return costs.getSprintSpeed();
      }
      return 0.28061674F;
   }

   private static boolean isOverLandingFootprint(double x, double z, BlockPos block) {
      return x + PLAYER_HALF_WIDTH > block.getX() + 0.08
         && x - PLAYER_HALF_WIDTH < block.getX() + 0.92
         && z + PLAYER_HALF_WIDTH > block.getZ() + 0.08
         && z - PLAYER_HALF_WIDTH < block.getZ() + 0.92;
   }

   private static float computeLandingMargin(double x, double z, BlockPos block) {
      double dxEdge = 0.5 - Math.abs((x - (block.getX() + 0.5)));
      double dzEdge = 0.5 - Math.abs((z - (block.getZ() + 0.5)));
      return (float) Math.max(0.02, Math.min(dxEdge, dzEdge));
   }

   private static AABB playerBox(double feetX, double feetY, double feetZ) {
      return new AABB(
         feetX - PLAYER_HALF_WIDTH,
         feetY,
         feetZ - PLAYER_HALF_WIDTH,
         feetX + PLAYER_HALF_WIDTH,
         feetY + PLAYER_HEIGHT,
         feetZ + PLAYER_HALF_WIDTH
      );
   }

   private static double clampToBlock(int blockCoord, double v) {
      return clamp(v, blockCoord + 0.15, blockCoord + 0.85);
   }

   private static double clamp(double v, double lo, double hi) {
      return v < lo ? lo : (v > hi ? hi : v);
   }
}
