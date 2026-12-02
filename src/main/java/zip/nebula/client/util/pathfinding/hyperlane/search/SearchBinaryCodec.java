package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.aotv.AotvTeleport;
import zip.nebula.client.util.pathfinding.engine.ModeWeights;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathTimingProfile;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.search.PlanMix;
import zip.nebula.client.util.pathfinding.search.SearchBudget;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
import zip.nebula.client.util.rotation.core.Rotation;

public final class SearchBinaryCodec {
   public static final byte[] NOT_READY_BYTES = new byte[]{-1};

   private SearchBinaryCodec() {
   }

   public static int readIntLE(byte[] payload, int offset) {
      return (payload[offset] & 0xFF)
         | ((payload[offset + 1] & 0xFF) << 8)
         | ((payload[offset + 2] & 0xFF) << 16)
         | ((payload[offset + 3] & 0xFF) << 24);
   }

   public static SearchModels.WalkSearchRequest decodeWalkSearchRequest(byte[] payload) {
      ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
      SearchBudget budget = readSearchBudget(buf);
      Vec3 start = readVec3(buf);
      int goalCount = readU16(buf);
      List<Vec3> goals = new ArrayList<>(goalCount);
      for (int i = 0; i < goalCount; i++) {
         goals.add(readVec3(buf));
      }
      float radius = buf.getFloat();
      WalkCosts costs = readWalkCosts(buf);
      boolean smooth = readBool(buf);
      SmoothRules smoothRules = readSmoothRules(buf);
      int avoidCount = readU16(buf);
      List<SpatialRegion> avoid = avoidCount == 0 ? Collections.emptyList() : new ArrayList<>(avoidCount);
      for (int i = 0; i < avoidCount; i++) {
         avoid.add(readSpatialRegion(buf));
      }
      return new SearchModels.WalkSearchRequest(budget, start, goals, radius, costs, smooth, smoothRules, avoid);
   }

   public static SearchModels.HybridPlanRequest decodeHybridPlanRequest(byte[] payload) {
      ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
      SearchBudget budget = readSearchBudget(buf);
      int planId = buf.getInt();
      Vec3 start = readVec3(buf);
      boolean startFlying = readBool(buf);
      Vec3 goal = readVec3(buf);
      float radius = buf.getFloat();
      int modesMask = readU8(buf);
      PathTimingProfile timing = readTimingProfile(buf);
      WalkCosts walkCosts = readWalkCosts(buf);
      double etherwarpRange = buf.getDouble();
      double etherwarpEyeHeight = buf.getDouble();
      boolean zpew = readBool(buf);
      int etherwarpSuccessors = readU16(buf);
      int aotvDistance = buf.getInt();
      double aotvEyeHeight = buf.getDouble();
      Rotation gcdOrigin = readRotation(buf);
      double degreesPerStep = buf.getDouble();
      SearchModels.MouseGridSpec gcdGrid = new SearchModels.MouseGridSpec(gcdOrigin, degreesPerStep);
      boolean smooth = readBool(buf);
      SmoothRules smoothRules = readSmoothRules(buf);
      double flyMargin = buf.getDouble();
      int maxAnchors = buf.getInt();

      int avoidCount = readU16(buf);
      List<BlockPos> avoidBlocks = avoidCount == 0 ? Collections.emptyList() : new ArrayList<>(avoidCount);
      for (int i = 0; i < avoidCount; i++) {
         avoidBlocks.add(readBlockPos(buf));
      }

      int stagesCount = readU16(buf);
      List<EtherwarpTarget> stages = stagesCount == 0 ? Collections.emptyList() : new ArrayList<>(stagesCount);
      for (int i = 0; i < stagesCount; i++) {
         stages.add(readEtherwarpTarget(buf));
      }

      int noTeleportCount = readU16(buf);
      List<AABB> noTeleport = noTeleportCount == 0 ? Collections.emptyList() : new ArrayList<>(noTeleportCount);
      for (int i = 0; i < noTeleportCount; i++) {
         noTeleport.add(readAabb(buf));
      }

      int blacklistedCount = readU16(buf);
      List<SpatialRegion> blacklisted = blacklistedCount == 0 ? Collections.emptyList() : new ArrayList<>(blacklistedCount);
      for (int i = 0; i < blacklistedCount; i++) {
         blacklisted.add(readSpatialRegion(buf));
      }

      float takeoffRise = buf.getFloat();
      ModeWeights weights = new ModeWeights(
         buf.getFloat(),
         buf.getFloat(),
         buf.getFloat(),
         buf.getFloat(),
         buf.getFloat()
      );

      return new SearchModels.HybridPlanRequest(
         budget,
         planId,
         start,
         startFlying,
         goal,
         radius,
         modesMask,
         timing,
         walkCosts,
         etherwarpRange,
         etherwarpEyeHeight,
         zpew,
         etherwarpSuccessors,
         aotvDistance,
         aotvEyeHeight,
         gcdGrid,
         smooth,
         smoothRules,
         flyMargin,
         maxAnchors,
         avoidBlocks,
         stages,
         noTeleport,
         blacklisted,
         takeoffRise,
         weights
      );
   }

   public static SearchModels.ReplanFullRequest decodeReplanFullRequest(byte[] payload) {
      ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
      SearchBudget budget = readSearchBudget(buf);
      int planId = buf.getInt();
      Vec3 from = readVec3(buf);
      int motionCode = readU8(buf);
      int segRaw = readU16(buf);
      int segmentIndex = segRaw == 0xFFFF ? -1 : segRaw;
      Rotation view = readRotation(buf);

      int avoidCount = readU16(buf);
      List<BlockPos> avoidBlocks = avoidCount == 0 ? Collections.emptyList() : new ArrayList<>(avoidCount);
      for (int i = 0; i < avoidCount; i++) {
         avoidBlocks.add(readBlockPos(buf));
      }

      int refusedCount = readU16(buf);
      List<SearchModels.BlockPair> refused = refusedCount == 0 ? Collections.emptyList() : new ArrayList<>(refusedCount);
      for (int i = 0; i < refusedCount; i++) {
         refused.add(new SearchModels.BlockPair(readBlockPos(buf), readBlockPos(buf)));
      }

      boolean fresh = readBool(buf);
      return new SearchModels.ReplanFullRequest(
         budget,
         planId,
         from,
         motionCode,
         segmentIndex,
         view,
         avoidBlocks,
         refused,
         fresh
      );
   }

   public static SearchModels.RetargetPosRequest decodeRetargetPosRequest(byte[] payload) {
      ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
      SearchBudget budget = readSearchBudget(buf);
      int planId = buf.getInt();
      Vec3 newGoal = readVec3(buf);
      Vec3 from = readVec3(buf);
      int motionCode = readU8(buf);
      return new SearchModels.RetargetPosRequest(budget, planId, newGoal, from, motionCode);
   }

   public static byte[] encodeWalkSearchResult(SearchModels.WalkSearchResult result) {
      if (result == null) {
         return NOT_READY_BYTES;
      }
      int smoothCount = result.smoothNodes() != null ? result.smoothNodes().size() : 0;
      int rawCount = result.rawNodes() != null ? result.rawNodes().size() : 0;
      int jumpCount = result.jumps() != null ? Math.min(0xFFFF, result.jumps().size()) : 0;
      int timesCount = result.cumulativeTimes() != null ? result.cumulativeTimes().length : 0;

      int approxBytes = 1 + 4 + 4 + 4 + smoothCount * 40 + 4 + rawCount * 40 + 2 + jumpCount * 78 + 4 + timesCount * 4;
      ByteWriter out = new ByteWriter(approxBytes);
      out.writeU8(result.statusCode());
      out.writeF32(result.cost());
      out.writeI32(result.expanded());

      out.writeI32(smoothCount);
      for (int i = 0; i < smoothCount; i++) {
         out.writePathPoint(result.smoothNodes().get(i));
      }

      out.writeI32(rawCount);
      for (int i = 0; i < rawCount; i++) {
         out.writePathPoint(result.rawNodes().get(i));
      }

      out.writeU16(jumpCount);
      for (int i = 0; i < jumpCount; i++) {
         out.writeParkourJump(result.jumps().get(i));
      }

      out.writeI32(timesCount);
      for (int i = 0; i < timesCount; i++) {
         out.writeF32(result.cumulativeTimes()[i]);
      }

      return out.toByteArray();
   }

   public static byte[] encodeHybridPlanResult(SearchModels.HybridPlanResult result) {
      if (result == null) {
         return NOT_READY_BYTES;
      }
      List<PathSegment> segments = result.segments() != null ? result.segments() : Collections.emptyList();
      int segCount = Math.min(0xFFFF, segments.size());

      ByteWriter out = new ByteWriter(256 + segCount * 128);
      out.writeU8(result.statusCode());
      out.writeF32(result.cost());
      out.writeI32(result.expanded());
      out.writeU16(segCount);

      for (int i = 0; i < segCount; i++) {
         PathSegment seg = segments.get(i);
         if (seg instanceof PathSegment.Walk walkSeg) {
            out.writeU8(0);
            List<?> points = walkSeg.getPoints();
            List<?> raw = walkSeg.getRaw();
            List<?> jumps = walkSeg.getJumps();
            List<?> times = walkSeg.times;

            out.writeI32(points.size());
            for (Object o : points) {
               out.writePathPoint((PathPoint) o);
            }
            out.writeI32(raw.size());
            for (Object o : raw) {
               out.writePathPoint((PathPoint) o);
            }
            int jc = Math.min(0xFFFF, jumps.size());
            out.writeU16(jc);
            for (int j = 0; j < jc; j++) {
               out.writeParkourJump((ParkourJump) jumps.get(j));
            }
            out.writeI32(times.size());
            for (Object o : times) {
               out.writeF32(((Number) o).floatValue());
            }
         } else if (seg instanceof PathSegment.Fly flySeg) {
            out.writeU8(1);
            out.writeBool(flySeg.isTakeoff());
            out.writeBool(flySeg.isLand());
            List<?> pts = flySeg.getPoints();
            out.writeI32(pts.size());
            for (Object o : pts) {
               out.writeVec3((Vec3) o);
            }
         } else if (seg instanceof PathSegment.Etherwarp ewSeg) {
            out.writeU8(2);
            List<?> teleports = ewSeg.getTeleports();
            int count = Math.min(0xFFFF, teleports.size());
            out.writeU16(count);
            for (int j = 0; j < count; j++) {
               EtherwarpTeleport tp = (EtherwarpTeleport) teleports.get(j);
               out.writeBlockPos(tp.getTarget());
               out.writeRotation(tp.getRotation());
               out.writeF32(tp.margin);
               out.writeVec3(tp.getFeet());
               out.writeVec3(tp.getEye());
            }
         } else if (seg instanceof PathSegment.Aotv aotvSeg) {
            out.writeU8(3);
            List<?> teleports = aotvSeg.getTeleports();
            int count = Math.min(0xFFFF, teleports.size());
            out.writeU16(count);
            for (int j = 0; j < count; j++) {
               AotvTeleport tp = (AotvTeleport) teleports.get(j);
               out.writeRotation(tp.getRotation());
               out.writeVec3(tp.getFeet());
            }
         }
      }

      PlanMix mix = result.mix() != null ? result.mix() : new PlanMix(0.0F, 0.0F, 0.0F, 0.0F);
      out.writeF32(mix.getWalk());
      out.writeF32(mix.getFly());
      out.writeF32(mix.getEtherwarp());
      out.writeF32(mix.getAotv());
      return out.toByteArray();
   }

   public static byte[] writePollProgressHit(int elapsedMs, String stageText) {
      byte[] utf8 = (stageText != null ? stageText : "").getBytes(StandardCharsets.UTF_8);
      int len = Math.min(0xFFFF, utf8.length);
      ByteWriter out = new ByteWriter(1 + 4 + 2 + len);
      out.writeU8(1);
      out.writeI32(elapsedMs);
      out.writeU16(len);
      out.writeRaw(utf8, 0, len);
      return out.toByteArray();
   }

   private static int readU8(ByteBuffer buf) {
      return buf.get() & 0xFF;
   }

   private static int readU16(ByteBuffer buf) {
      return buf.getShort() & 0xFFFF;
   }

   private static boolean readBool(ByteBuffer buf) {
      return buf.get() != 0;
   }

   private static Vec3 readVec3(ByteBuffer buf) {
      return new Vec3(buf.getDouble(), buf.getDouble(), buf.getDouble());
   }

   private static BlockPos readBlockPos(ByteBuffer buf) {
      return new BlockPos(buf.getInt(), buf.getInt(), buf.getInt());
   }

   private static Rotation readRotation(ByteBuffer buf) {
      return new Rotation(buf.getFloat(), buf.getFloat());
   }

   private static AABB readAabb(ByteBuffer buf) {
      return new AABB(
         buf.getDouble(),
         buf.getDouble(),
         buf.getDouble(),
         buf.getDouble(),
         buf.getDouble(),
         buf.getDouble()
      );
   }

   private static SearchBudget readSearchBudget(ByteBuffer buf) {
      int requestId = buf.getInt();
      int maxExpansions = buf.getInt();
      int timeoutMs = buf.getInt();
      return new SearchBudget(requestId, maxExpansions, timeoutMs);
   }

   private static WalkCosts readWalkCosts(ByteBuffer buf) {
      float leap = buf.getFloat();
      float liquidStep = buf.getFloat();
      float liquidTransition = buf.getFloat();
      float jumpHeight = buf.getFloat();
      float jumpVelocity = buf.getFloat();
      float sprintSpeed = buf.getFloat();
      float jumpStrength = buf.getFloat();
      float gravity = buf.getFloat();
      float stepHeight = buf.getFloat();
      boolean parkour = readBool(buf);
      return new WalkCosts(
         leap,
         liquidStep,
         liquidTransition,
         jumpHeight,
         jumpVelocity,
         sprintSpeed,
         jumpStrength,
         gravity,
         stepHeight,
         parkour
      );
   }

   private static PathTimingProfile readTimingProfile(ByteBuffer buf) {
      return new PathTimingProfile(
         buf.getFloat(),
         buf.getFloat(),
         buf.getFloat(),
         buf.getFloat(),
         buf.getFloat(),
         buf.getFloat(),
         buf.getFloat(),
         buf.getFloat(),
         buf.getFloat(),
         buf.getFloat()
      );
   }

   private static SmoothRules readSmoothRules(ByteBuffer buf) {
      boolean slimeGuard = readBool(buf);
      int boxCount = readU16(buf);
      List<AABB> noShortcut = boxCount == 0 ? Collections.emptyList() : new ArrayList<>(boxCount);
      for (int i = 0; i < boxCount; i++) {
         noShortcut.add(readAabb(buf));
      }
      return new SmoothRules(slimeGuard, noShortcut);
   }

   private static SpatialRegion readSpatialRegion(ByteBuffer buf) {
      int kind = readU8(buf);
      if (kind == 0) {
         return new SpatialRegion.Box(readAabb(buf));
      }
      Vec3 center = readVec3(buf);
      double radius = buf.getDouble();
      return new SpatialRegion.Sphere(center, radius);
   }

   private static EtherwarpTarget readEtherwarpTarget(ByteBuffer buf) {
      int blocksCount = readU16(buf);
      List<BlockPos> blocks = blocksCount == 0 ? Collections.emptyList() : new ArrayList<>(blocksCount);
      for (int i = 0; i < blocksCount; i++) {
         blocks.add(readBlockPos(buf));
      }
      int regionsCount = readU16(buf);
      List<AABB> regions = regionsCount == 0 ? Collections.emptyList() : new ArrayList<>(regionsCount);
      for (int i = 0; i < regionsCount; i++) {
         regions.add(readAabb(buf));
      }
      float preferLow = buf.getFloat();
      boolean hasCenter = readBool(buf);
      Vec3 center = hasCenter ? readVec3(buf) : null;
      float preferCenter = buf.getFloat();
      return new EtherwarpTarget(blocks, regions, preferLow, center, preferCenter);
   }

   private static final class ByteWriter {
      private final ByteArrayOutputStream stream;

      ByteWriter(int initialCapacity) {
         this.stream = new ByteArrayOutputStream(Math.max(32, initialCapacity));
      }

      void writeU8(int v) {
         this.stream.write(v & 0xFF);
      }

      void writeBool(boolean b) {
         this.stream.write(b ? 1 : 0);
      }

      void writeU16(int v) {
         this.stream.write(v & 0xFF);
         this.stream.write((v >>> 8) & 0xFF);
      }

      void writeI32(int v) {
         this.stream.write(v & 0xFF);
         this.stream.write((v >>> 8) & 0xFF);
         this.stream.write((v >>> 16) & 0xFF);
         this.stream.write((v >>> 24) & 0xFF);
      }

      void writeI64(long v) {
         this.writeI32((int) v);
         this.writeI32((int) (v >>> 32));
      }

      void writeF32(float v) {
         this.writeI32(Float.floatToRawIntBits(v));
      }

      void writeF64(double v) {
         this.writeI64(Double.doubleToRawLongBits(v));
      }

      void writeVec3(Vec3 v) {
         this.writeF64(v.x);
         this.writeF64(v.y);
         this.writeF64(v.z);
      }

      void writeBlockPos(BlockPos p) {
         this.writeI32(p.getX());
         this.writeI32(p.getY());
         this.writeI32(p.getZ());
      }

      void writeRotation(Rotation r) {
         this.writeF32(r.getYaw());
         this.writeF32(r.getPitch());
      }

      void writePathPoint(PathPoint pt) {
         this.writeBlockPos(pt.getBlock());
         this.writeVec3(pt.getFeet());
         this.writeU16(pt.flags);
         this.writeU8(pt.arrive);
         this.writeU8(pt.features);
      }

      void writeParkourJump(ParkourJump jump) {
         this.writeI32(jump.getLanding());
         this.writeVec3(jump.getTakeoff());
         this.writeVec3(jump.getLandingFeet());
         this.writeF32(jump.getYaw());
         this.writeF32(jump.getRunway());
         this.writeF32(jump.getSpeed());
         int holdWire = jump.getHold() >= 0xFFFF ? 0xFFFF : Math.max(0, jump.getHold());
         this.writeU16(holdWire);
         this.writeU16(Math.max(0, Math.min(0xFFFF, jump.getLift())));
         this.writeU16(Math.max(0, Math.min(0xFFFF, jump.getAirTicks())));
         this.writeF32(jump.getMargin());
         int flags = (jump.isTight() ? 1 : 0)
            | (jump.isStops() ? 2 : 0)
            | (jump.lava ? 4 : 0)
            | (jump.isNarrow() ? 8 : 0);
         this.writeU8(flags);
         float dropWire = Float.isInfinite(jump.drop) ? -1.0F : jump.drop;
         this.writeF32(dropWire);
         int turnAtWire = jump.getTurnAt() < 0 ? 0xFFFF : Math.min(0xFFFE, jump.getTurnAt());
         this.writeU16(turnAtWire);
         this.writeF32(jump.getTurn());
         this.writeU8(Math.max(0, Math.min(255, jump.getHops())));
      }

      void writeRaw(byte[] bytes, int off, int len) {
         this.stream.write(bytes, off, len);
      }

      byte[] toByteArray() {
         return this.stream.toByteArray();
      }
   }
}
