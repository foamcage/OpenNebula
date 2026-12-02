package zip.nebula.client.feature.foraging.hud;

import com.github.benmanes.caffeine.cache.Cache;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvent;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.foraging.AbstractTreeChopper;
import zip.nebula.client.feature.foraging.ForagingBlock;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.foraging.ForagingTreeCluster;
import zip.nebula.client.feature.foraging.ForagingTreeScanner;
import zip.nebula.client.feature.foraging.ForagingTreeStrategy;
import zip.nebula.client.feature.foraging.HubParkForagingStrategy;
import zip.nebula.client.model.Role;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class ForagingEventSupport {
    private static final String SWEEP_SOUND_ID = "minecraft:entity.player.attack.sweep";

    private ForagingEventSupport() {
    }

    public static void handleSoundPacket(PacketEvent.Receive receive) {
        Packet<?> packet = receive.getPacket();
        if (!(packet instanceof ClientboundSoundPacket soundPacket)) {
            return;
        }
        SoundEvent sound = soundPacket.getSound().value();
        if (!Objects.equals(sound.location().toString(), SWEEP_SOUND_ID)) {
            return;
        }
        double x = soundPacket.getX();
        double y = soundPacket.getY();
        double z = soundPacket.getZ();
        NebulaRuntime.processCompletionCallbackSecondary(() -> ForagingMacroFeature.processDistance(x, y, z));
    }

    public static void handleScrapeParticlePacket(PacketEvent.Receive receive) {
        Packet<?> packet = receive.getPacket();
        if (!(packet instanceof ClientboundLevelParticlesPacket particlePacket)) {
            return;
        }
        if (!Objects.equals(particlePacket.getParticle().getType(), ParticleTypes.SCRAPE.getType())) {
            return;
        }
        double x = particlePacket.getX();
        double y = particlePacket.getY();
        double z = particlePacket.getZ();
        NebulaRuntime.processCompletionCallbackSecondary(() -> ForagingMacroFeature.processDistancePrimary(x, y, z));
    }

    public static void processSweepSound(ForagingMacroFeature macro, double x, double y, double z) {
        ForagingTreeStrategy strategy = macro.getForagingTreeStrategy();
        if (strategy == null) {
            return;
        }
        ForagingTreeCluster cluster = strategy.getActiveTreeTarget();
        if (cluster == null || cluster.getBlockPos() == null) {
            return;
        }
        BlockPos activePos = cluster.getBlockPos();
        if (!isSweepNearActiveBlock(strategy, cluster, activePos, x, y, z)) {
            return;
        }
        if (isCurrentlyMiningIntactLog(macro, activePos)) {
            return;
        }
        markClusterPrimaryBroken(macro, strategy, cluster, activePos);
        strategy.resetTreeState();
    }

    private static boolean isSweepNearActiveBlock(
        ForagingTreeStrategy strategy,
        ForagingTreeCluster cluster,
        BlockPos activePos,
        double x,
        double y,
        double z
    ) {
        if (!cluster.getItemSet().contains(activePos)) {
            return false;
        }
        if (WorldUtils.centerOf(activePos).distanceToSqr(x, y, z) <= 64.0) {
            return true;
        }
        if (!(strategy instanceof AbstractTreeChopper chopper)) {
            return false;
        }
        return chopper.getBlacklistCache().getIfPresent(activePos) != null
            && MinecraftAccessor.getPlayer().position().distanceToSqr(x, y, z) <= 4.0;
    }

    private static boolean isCurrentlyMiningIntactLog(ForagingMacroFeature macro, BlockPos activePos) {
        return zip.nebula.client.feature.mining.BlockMiningController.INSTANCE.isRunning()
            && Objects.equals(zip.nebula.client.feature.mining.BlockMiningController.INSTANCE.getBlockPos(), activePos)
            && macro.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(activePos));
    }

    public static void markClusterPrimaryBroken(
        ForagingMacroFeature macro,
        ForagingTreeStrategy strategy,
        ForagingTreeCluster cluster,
        BlockPos brokenPos
    ) {
        macro.getCache().put(brokenPos, Unit.INSTANCE);
        if (strategy instanceof HubParkForagingStrategy) {
            macro.applyIterablePrimary(cluster.getPrimaryItemSet());
        } else {
            macro.applyCollection(cluster.getPrimaryItemSet());
        }
    }

    public static void processScrapeParticle(ForagingMacroFeature macro, double x, double y, double z) {
        ForagingTreeStrategy strategy = macro.getForagingTreeStrategy();
        if (strategy == null) {
            return;
        }
        ForagingTreeCluster cluster = strategy.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        boolean nearActiveSet = containsBlockWithinDistSqr(cluster.getItemSet(), x, y, z, 25.0);
        boolean nearMappedTree = isNearChopperMappedTree(strategy, x, y, z, 25.0);
        if (!nearActiveSet && !nearMappedTree) {
            return;
        }
        BlockPos particlePos = BlockPos.containing(x, y, z);
        NebulaChatLogger.logText("Scrape particles near tree at " + particlePos + ", regenerating");
        NebulaChatLogger.processTextPrimary(macro.getMacroName(), "Skipping this tree because it is still regenerating.");
        strategy.tickTreeChopping();
    }

    private static boolean isNearChopperMappedTree(
        ForagingTreeStrategy strategy,
        double x,
        double y,
        double z,
        double maxDistSqr
    ) {
        if (!(strategy instanceof AbstractTreeChopper chopper)) {
            return false;
        }
        ForagingTreeScanner.MappedTree targetCluster = chopper.getTargetCluster();
        if (targetCluster == null || targetCluster.getBlocks() == null) {
            return false;
        }
        return containsBlockWithinDistSqr(targetCluster.getBlocks(), x, y, z, maxDistSqr);
    }

    private static boolean containsBlockWithinDistSqr(
        Iterable<?> blocks,
        double x,
        double y,
        double z,
        double maxDistSqr
    ) {
        for (Object item : blocks) {
            BlockPos pos = (BlockPos) item;
            if (WorldUtils.centerOf(pos).distanceToSqr(x, y, z) <= maxDistSqr) {
                return true;
            }
        }
        return false;
    }

    public static void handleBlockUpdatePre(ForagingMacroFeature macro, PacketProcessEvent.Pre pre) {
        Packet<?> packet = pre.getPacket();
        if (!(packet instanceof ClientboundBlockUpdatePacket updatePacket)) {
            return;
        }
        ForagingTreeStrategy strategy = macro.getForagingTreeStrategy();
        if (strategy == null) {
            return;
        }
        ForagingTreeCluster cluster = strategy.getActiveTreeTarget();
        BlockPos updatedPos = updatePacket.getPos();
        if (cluster == null || !cluster.getItemSet().contains(updatedPos)) {
            return;
        }
        ForagingBlock foragingBlock = macro.getForagingBlock();
        boolean newStateIsLog = foragingBlock.matchesState(updatePacket.getBlockState());
        if (!newStateIsLog && foragingBlock.matchesState(WorldUtils.getLoadedBlockState(updatedPos))) {
            if (handlePredictedLogBroken(macro, strategy, cluster, updatedPos)) {
                return;
            }
        }
        if (WorldUtils.getLoadedBlockState(updatedPos).isAir() && newStateIsLog) {
            NebulaChatLogger.processTextPrimary(
                macro.getMacroName(),
                "Skipping this tree because the server keeps restoring its logs."
            );
            strategy.tickTreeChopping();
        }
    }

    private static boolean handlePredictedLogBroken(
        ForagingMacroFeature macro,
        ForagingTreeStrategy strategy,
        ForagingTreeCluster cluster,
        BlockPos updatedPos
    ) {
        if (Objects.equals(updatedPos, cluster.getBlockPos())) {
            markClusterPrimaryBroken(macro, strategy, cluster, updatedPos);
            return true;
        }
        List<?> sweptLogs = (List<?>) cluster.getLookupMap().remove(updatedPos);
        if (sweptLogs == null) {
            return false;
        }
        macro.getCache().put(updatedPos, Unit.INSTANCE);
        macro.applyCollection(sweptLogs);
        return true;
    }

    public static void handleChatMessage(ForagingMacroFeature macro, ChatEvent.Receive receive) {
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (message.toLowerCase(Locale.ROOT).startsWith("not enough soulflow")) {
            String alert = "Not enough Soulflow! Disabling the macro...";
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), alert);
            DesktopNotificationService.INSTANCE.processText(macro.getMacroName(), alert);
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        ForagingTreeStrategy strategy = macro.getForagingTreeStrategy();
        if (strategy == null) {
            return;
        }
        ForagingTreeCluster cluster = strategy.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        if (isTreeFullyFelledMessage(message)) {
            NebulaChatLogger.logText(macro.getMacroName(), "Tree fully felled, moving on...");
            macro.getTreesChopped().applyDistance(1.0);
            advanceActiveStrategy(macro);
            return;
        }
        if (cluster.getBlockPos() != null && isProtectedOrRegeneratingMessage(message)) {
            NebulaChatLogger.logText(macro.getMacroName(), "Tree is protected or regenerating, ignoring...");
            advanceActiveStrategy(macro);
        }
    }

    private static boolean isTreeFullyFelledMessage(String message) {
        return message.startsWith("PETALFALL! You felled the entire")
            || message.startsWith("WOODPECKER! You felled the entire")
            || message.startsWith("TIMBER! You felled the entire");
    }

    private static boolean isProtectedOrRegeneratingMessage(String message) {
        return message.startsWith("You cannot damage a tree while it is regenerating!")
            || message.startsWith("You tried to cut the protected Tree");
    }

    private static void advanceActiveStrategy(ForagingMacroFeature macro) {
        ForagingTreeStrategy current = macro.getForagingTreeStrategy();
        if (current != null) {
            current.tickTreeChopping();
        }
    }

    public static List<BlockPos> collectNeighborCube(BlockPos center) {
        Iterable<BlockPos> cube = BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1));
        List<BlockPos> result = new ArrayList<>(27);
        for (BlockPos pos : cube) {
            result.add(pos.immutable());
        }
        return result;
    }

    public static void scheduleAlphaSweepAudit(
        List<?> predictedLogs,
        List<?> lastAuditedLogs,
        Function1<List<?>, Unit> updateLastAudited
    ) {
        if (!NebulaClient.INSTANCE.hasRole(Role.Alpha) || predictedLogs.isEmpty() || Objects.equals(predictedLogs, lastAuditedLogs)) {
            return;
        }
        updateLastAudited.invoke(predictedLogs);
        HashSet<?> seen = CollectionsKt.toHashSet((Iterable<?>) predictedLogs);
        Set<?> neighbors = SequencesKt.toSet(
            SequencesKt.filter(
                SequencesKt.flatMapIterable(
                    CollectionsKt.asSequence((Iterable<?>) predictedLogs),
                    pos -> ForagingMacroFeature.resolveIterableForBlockPos((BlockPos) pos)
                ),
                pos -> ForagingMacroFeature.matchesSeenSet((HashSet) seen, (BlockPos) pos)
            )
        );
        TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(
            40,
            (Function0<Unit>) () -> ForagingMacroFeature.onItems(predictedLogs, neighbors)
        );
    }

    public static Unit reportSweepAudit(ForagingMacroFeature macro, List<?> predictedLogs, Set<?> adjacentLogs) {
        int brokenPredicted = countBrokenLogs(macro.getForagingBlock(), predictedLogs);
        int brokenAdjacent = countBrokenLogs(macro.getForagingBlock(), adjacentLogs);
        double sweepStat = zip.nebula.client.feature.foraging.ForagingStatsFetcher.INSTANCE.getDistance();
        macro.applyLabel(
            "Sweep check (Sweep " + sweepStat + "): "
                + brokenPredicted + "/" + predictedLogs.size() + " predicted logs broke, "
                + brokenAdjacent + "/" + adjacentLogs.size() + " next to them broke too"
        );
        return Unit.INSTANCE;
    }

    private static int countBrokenLogs(ForagingBlock foragingBlock, Collection<?> positions) {
        int broken = 0;
        for (Object item : positions) {
            BlockPos pos = (BlockPos) item;
            if (!foragingBlock.matchesState(WorldUtils.getLoadedBlockState(pos))) {
                broken++;
            }
        }
        return broken;
    }
}
