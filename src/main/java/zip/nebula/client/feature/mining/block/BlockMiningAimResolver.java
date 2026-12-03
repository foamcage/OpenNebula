package zip.nebula.client.feature.mining.block;

import java.util.HashSet;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class BlockMiningAimResolver {

    private static final double[][] CRIT_OFFSETS = new double[][] {
        { 0.0, 0.0 },
        { -0.05, 0.0 },
        { 0.0, -0.05 },
        { 0.05, 0.0 },
        { 0.0, 0.05 },
        { -0.05, -0.05 },
        { -0.05, 0.05 },
        { 0.05, -0.05 },
        { 0.05, 0.05 }
    };

    private BlockMiningAimResolver() {
    }

    public static void handleCritParticle(BlockMiningController owner, PacketProcessEvent.Pre pre) {
        if (!owner.isRunning() || !MiningStatsFetcher.INSTANCE.isEnabledNext()) {
            return;
        }
        if (!(pre.getPacket() instanceof ClientboundLevelParticlesPacket packet)) {
            return;
        }
        if (!Objects.equals(packet.getParticle().getType(), ParticleTypes.CRIT.getType())) {
            return;
        }
        Vec3 particlePos = new Vec3(packet.getX(), packet.getY(), packet.getZ());
        if (WorldUtils.distanceFromBlockCenter(BlockMiningController.blockPos, particlePos) > 0.71) {
            return;
        }
        Vec3 bestHit = selectClosestCritHitPoint(owner, particlePos);
        if (bestHit != null && !BlockMiningController.enabledPrimary) {
            BlockMiningController.vec = bestHit;
            BlockMiningController.enabledPrimary = true;
        }
    }

    private static Vec3 selectClosestCritHitPoint(BlockMiningController owner, Vec3 basePos) {
        Vec3 blockCenter = WorldUtils.centerOf(BlockMiningController.blockPos);
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        Vec3 altEyePos = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
        double reach = BlockMiningController.miningSettings.getReach();
        Vec3 closestHit = null;
        double closestDist = Double.MAX_VALUE;

        for (double[] offset : CRIT_OFFSETS) {
            Vec3 samplePos = basePos.add(offset[0], 0.0, offset[1]);
            Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(samplePos, altEyePos);
            BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
                RaycastUtil.INSTANCE, eyePos, rotation, reach, false, false, false, false, null, 240, null
            );
            if (!RaycastUtil.INSTANCE.didHitBlock(hit, BlockMiningController.blockPos)) {
                continue;
            }
            Vec3 location = hit.getLocation();
            if (!owner.canHandleBlockPos(BlockMiningController.blockPos, location, reach)) {
                continue;
            }
            double dist = location.distanceTo(blockCenter);
            if (dist < closestDist) {
                closestDist = dist;
                closestHit = location;
            }
        }
        return closestHit;
    }

    public static Rotation refreshAndResolveTargetRotation(BlockMiningController owner) {
        double reach = BlockMiningController.miningSettings.getReach();
        if (BlockMiningController.vec == null) {
            Vec3 configuredPoint = BlockMiningController.miningSettings.getPoint();
            BlockMiningController.vec = configuredPoint != null
                && owner.canHandleBlockPos(BlockMiningController.blockPos, configuredPoint, reach)
                ? configuredPoint
                : null;
        } else if (!owner.canHandleBlockPos(BlockMiningController.blockPos, BlockMiningController.vec, reach)) {
            NebulaChatLogger.logText("Changing corner");
            BlockMiningController.vec = null;
            BlockMiningController.enabledPrimary = false;
        }

        if (BlockMiningController.vec != null) {
            Rotation fromVec = Rotation.Companion.invokeWithDefaults(
                Rotation.COMPANION, BlockMiningController.vec, null, 2, null
            ).getRotationAlt();
            if (fromVec != null) {
                return fromVec;
            }
        }
        return computeFallbackAimRotation();
    }

    private static Rotation computeFallbackAimRotation() {
        Rotation candidate = selectPanePostRotation();
        if (candidate == null) {
            candidate = selectInsetRotation();
        }
        if (candidate == null) {
            boolean closest = BlockMiningController.miningSettings.isClosestRotation();
            candidate = Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION,
                BlockMiningController.blockPos,
                BlockMiningController.miningSettings.getReach(),
                null,
                closest,
                false,
                false,
                false,
                false,
                !closest,
                false,
                null,
                1764,
                null
            );
        }
        if (candidate != null) {
            BlockMiningController.vec = RaycastUtil.raycastBlockByRotationDefault(
                RaycastUtil.INSTANCE,
                MinecraftAccessor.getPlayer().getEyePosition(),
                candidate,
                BlockMiningController.miningSettings.getReach(),
                false,
                false,
                false,
                false,
                null,
                240,
                null
            ).getLocation();
            return candidate;
        }
        if (!BlockMiningController.miningSettings.isForceRotation()) {
            return null;
        }
        return Rotation.Companion.invokeWithDefaults(
            Rotation.COMPANION, WorldUtils.centerOf(BlockMiningController.blockPos), null, 2, null
        );
    }

    public static Rotation selectPanePostRotation() {
        if (!BlockMiningController.miningSettings.isPanePost()) {
            return null;
        }
        BlockPos pos = BlockMiningController.blockPos;
        if (!(WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof IronBarsBlock)) {
            return null;
        }
        MouseGcdGrid gcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
        if (gcdGrid == null) {
            return null;
        }
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        AABB postBox = new AABB(
            (double) pos.getX() + 0.4375,
            (double) pos.getY(),
            (double) pos.getZ() + 0.4375,
            (double) pos.getX() + 0.5625,
            (double) pos.getY() + 1.0,
            (double) pos.getZ() + 0.5625
        );
        AABB inflatedBounds = postBox.inflate(1.0E-4);
        Function1 validator = rot -> hitsWithinBounds(eyePos, pos, inflatedBounds, (Rotation) rot);
        if (BlockMiningController.miningSettings.isClosestRotation()) {
            return MouseGcdGrid.searchBoxGridDefault(
                gcdGrid, postBox, eyePos, Rotation.COMPANION.getRotationSecondary(), new HashSet<>(), 0, validator, 16, null
            );
        }
        return gcdGrid.sampleInteriorRotation(postBox, eyePos, validator);
    }

    public static Rotation selectInsetRotation() {
        Double inset = BlockMiningController.miningSettings.getInset();
        if (inset == null) {
            return null;
        }
        MouseGcdGrid gcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
        if (gcdGrid == null) {
            return null;
        }
        BlockPos pos = BlockMiningController.blockPos;
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        double minInset = inset.doubleValue();
        Function1 validator = rot -> hitsFaceWithInset(eyePos, pos, minInset, (Rotation) rot);
        if (BlockMiningController.miningSettings.isClosestRotation()) {
            return MouseGcdGrid.searchBoxGridDefault(
                gcdGrid, new AABB(pos), eyePos, Rotation.COMPANION.getRotationSecondary(), new HashSet<>(), 0, validator, 16, null
            );
        }
        return gcdGrid.sampleInteriorRotation(new AABB(pos), eyePos, validator);
    }

    public static boolean hitsWithinBounds(Vec3 eyePos, BlockPos pos, AABB bounds, Rotation rotation) {
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, eyePos, rotation, BlockMiningController.miningSettings.getReach(),
            false, false, false, false, null, 240, null
        );
        return RaycastUtil.INSTANCE.didHitBlock(hit, pos) && bounds.contains(hit.getLocation());
    }

    public static boolean hitsFaceWithInset(Vec3 eyePos, BlockPos pos, double inset, Rotation rotation) {
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, eyePos, rotation, BlockMiningController.miningSettings.getReach(),
            false, false, false, false, null, 240, null
        );
        if (!RaycastUtil.INSTANCE.didHitBlock(hit, pos)) {
            return false;
        }
        double distToHit = eyePos.distanceTo(hit.getLocation());
        if (RaycastUtil.raycastEntityByRotationDefault(
                RaycastUtil.INSTANCE, eyePos, rotation, distToHit, null, 8, null
            ) != null) {
            return false;
        }
        Vec3 local = hit.getLocation().subtract((double) pos.getX(), (double) pos.getY(), (double) pos.getZ());
        Pair<Double, Double> uv = switch (hit.getDirection().getAxis()) {
            case X -> TuplesKt.to(local.y, local.z);
            case Y -> TuplesKt.to(local.x, local.z);
            default -> TuplesKt.to(local.x, local.y);
        };
        double u = uv.component1();
        double v = uv.component2();
        return ComparisonsKt.minOf(u, new double[] { 1.0 - u, v, 1.0 - v }) >= inset;
    }

    public static boolean isRayBlockedByOutOfReachEntity() {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, eyePos, currentRot, BlockMiningController.miningSettings.getReach(),
            false, false, false, false, null, 240, null
        );
        if (!RaycastUtil.INSTANCE.didHitBlock(hit, BlockMiningController.blockPos)) {
            return false;
        }
        double distToBlock = eyePos.distanceTo(hit.getLocation());
        return RaycastUtil.raycastEntityByRotationDefault(
            RaycastUtil.INSTANCE, eyePos, currentRot, distToBlock, null, 8, null
        ) != null;
    }

    public static boolean tryFindUnblockedCorner() {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        Vec3 currentVec = BlockMiningController.vec;
        if (currentVec != null && RaycastUtil.raycastEntityDefault(RaycastUtil.INSTANCE, eyePos, currentVec, null, 4, null) == null) {
            return true;
        }
        Rotation clearRot = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            BlockMiningController.blockPos,
            BlockMiningController.miningSettings.getReach(),
            null,
            BlockMiningController.miningSettings.isClosestRotation(),
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            1956,
            null
        );
        if (clearRot == null) {
            return false;
        }
        BlockMiningController.vec = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, eyePos, clearRot, BlockMiningController.miningSettings.getReach(),
            false, false, false, false, null, 240, null
        ).getLocation();
        BlockMiningController.enabledPrimary = false;
        return true;
    }
}
