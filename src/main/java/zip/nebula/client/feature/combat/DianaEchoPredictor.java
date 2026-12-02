package zip.nebula.client.feature.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.IntRange;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.math.TrajectoryPolynomialFitter;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class DianaEchoPredictor {
    public static final DianaEchoPredictor INSTANCE = new DianaEchoPredictor();
    public static final BurrowChainEstimator burrowChainEstimator = new BurrowChainEstimator(3);
    public static Instant lastTriggeredAt = System.INSTANCE.now();
    public static Instant activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
    public static final List<Vec3> ITEMS = new ArrayList<>();
    private static final int[] SEARCH_OFFSETS = new int[] { 0, 1, -1, 2, -2 };

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        if (!(receive.getPacket() instanceof ClientboundLevelParticlesPacket packet)) {
            return;
        }
        if (Objects.equals(packet.getParticle().getType(), ParticleTypes.DRIPPING_LAVA.getType())
            && packet.getMaxSpeed() == -0.5F
            && packet.getCount() == 2) {
            Instant now = System.INSTANCE.now();
            Vec3 pos = new Vec3(packet.getX(), packet.getY(), packet.getZ());
            NebulaRuntime.processCompletionCallbackSecondary(() -> handlePosition(pos, now));
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (ITEMS.isEmpty()) {
            return;
        }
        long elapsed = KotlinStdlib.instantMinus(System.INSTANCE.now(), activeLastTriggeredAt);
        if (KotlinStdlib.durationCompare(elapsed, DurationKt.toDuration(1000, DurationUnit.MILLISECONDS)) > 0) {
            ITEMS.clear();
            burrowChainEstimator.updateChainEstimator();
        }
    }

    @Subscribe
    public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Inventory inventory = player != null ? player.getInventory() : null;
        ItemStack selected = inventory != null ? inventory.getSelectedItem() : null;
        if (selected == null) {
            return;
        }
        if (!DianaMacroFeature.INSTANCE.getACTIVE_ITEMS().contains(SkyBlockItemUtils.resolveText(selected))) {
            return;
        }
        Instant now = System.INSTANCE.now();
        long sinceActive = KotlinStdlib.instantMinus(now, activeLastTriggeredAt);
        long sinceReset = KotlinStdlib.instantMinus(now, lastTriggeredAt);
        if (KotlinStdlib.durationCompare(sinceActive, DurationKt.toDuration(200, DurationUnit.MILLISECONDS)) >= 0
            && KotlinStdlib.durationCompare(sinceReset, DianaMacroFeature.INSTANCE.getDianaMacroNow()) >= 0) {
            this.resetEchoPredictor();
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        ITEMS.clear();
        burrowChainEstimator.updateChainEstimator();
    }

    public final void resetEchoPredictor() {
        ITEMS.clear();
        burrowChainEstimator.updateChainEstimator();
        lastTriggeredAt = System.INSTANCE.now();
    }

    private BlockPos resolveBlockPos(BlockPos origin) {
        List<Integer> sortedY = buildSortedYCandidates(origin.getY());
        for (int dx : SEARCH_OFFSETS) {
            for (int dz : SEARCH_OFFSETS) {
                BlockPos match = findValidGrassColumn(origin.getX() + dx, origin.getZ() + dz, sortedY);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    private static List<Integer> buildSortedYCandidates(int targetY) {
        Comparator<Integer> byClosestY = (left, right) -> ComparisonsKt.compareValues(
            Math.abs(left - targetY), Math.abs(right - targetY)
        );
        return CollectionsKt.sortedWith(new IntRange(65, 140), byClosestY);
    }

    private static BlockPos findValidGrassColumn(int x, int z, List<Integer> sortedY) {
        for (int y : sortedY) {
            BlockPos candidate = new BlockPos(x, y, z);
            if (Objects.equals(WorldUtils.getBlockStateOrCached(candidate).getBlock(), Blocks.GRASS_BLOCK)
                && Objects.equals(WorldUtils.getBlockStateOrCached(candidate.above()).getBlock(), Blocks.AIR)
                && Objects.equals(WorldUtils.getBlockStateOrCached(candidate.above(2)).getBlock(), Blocks.AIR)) {
                return candidate;
            }
        }
        return null;
    }

    public static final void handlePosition(Vec3 vec, Instant instant) {
        INSTANCE.executeEchoPredictorNative(vec, instant);
    }

    private void executeEchoPredictorNative(Vec3 vec, Instant instant) {
        if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), DianaMacroFeature.INSTANCE)) {
            return;
        }
        activeLastTriggeredAt = instant;
        if (instant.compareTo(lastTriggeredAt) < 0) {
            return;
        }
        long elapsed = KotlinStdlib.instantMinus(instant, lastTriggeredAt);
        if (KotlinStdlib.durationCompare(elapsed, DianaMacroFeature.INSTANCE.getDianaMacroNow()) > 0) {
            return;
        }
        Vec3 lastPos = burrowChainEstimator.getPosition();
        if (lastPos != null && lastPos.distanceTo(vec) > 3.0) {
            return;
        }
        ITEMS.add(vec);
        burrowChainEstimator.setPosition(vec);
        Vec3 predicted = burrowChainEstimator.computePositionNative();
        if (predicted == null) {
            return;
        }
        BlockPos snapped = this.resolveBlockPos(WorldUtils.toBlockPos(predicted));
        if (snapped == null) {
            return;
        }
        if (DianaMacroFeature.INSTANCE.canBlockPos(snapped)) {
            NebulaChatLogger.logText(
                DianaMacroFeature.INSTANCE.getMacroName(),
                "Burrow guess at " + snapped + " is a burrow already dug out, ignoring it"
            );
            return;
        }
        NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Found burrow guess at " + snapped);
        DianaMacroFeature.INSTANCE.setTargetPos(snapped);
    }

    public final Instant getActiveLastTriggeredAt() {
        return activeLastTriggeredAt;
    }

    public final List<Vec3> getITEMS() {
        return ITEMS;
    }

    public static final class BurrowChainEstimator {
        public static final int COUNTER = TrajectoryPolynomialFitter.COUNT;
        public static String label;
        public final TrajectoryPolynomialFitter particleFilter;

        static {
            setLabel(null);
        }

        public BurrowChainEstimator(int order) {
            this.particleFilter = new TrajectoryPolynomialFitter(order);
        }

        public final Vec3 computePositionNative() {
            if (this.particleFilter.items.size() < 4) {
                return null;
            }
            Vec3 landing = this.particleFilter.predictLandingPosition();
            if (landing == null) {
                return null;
            }
            Vec3 shifted = new Vec3(landing.x, landing.y - 0.5, landing.z);
            hasNearbyCollision(WorldUtils.toBlockPos(shifted));
            return shifted;
        }

        private static boolean hasNearbyCollision(BlockPos base) {
            for (int offset = 0; offset < 27; offset++) {
                int dx = (offset / 9) - 1;
                int dy = ((offset / 3) % 3) - 1;
                int dz = (offset % 3) - 1;
                BlockPos check = base.offset(dx, dy, dz);
                if (!MinecraftAccessor.getLevel().getBlockState(check).getCollisionShape(MinecraftAccessor.getLevel(), check).isEmpty()) {
                    return true;
                }
            }
            return false;
        }

        public final Vec3 getPosition() {
            return this.particleFilter.getPosition();
        }

        public final void setPosition(Vec3 vec) {
            this.particleFilter.applyPosition(vec);
        }

        public final void updateChainEstimator() {
            this.particleFilter.resetState();
        }

        public static void setLabel(String str) {
            label = str;
        }

        public static String getLabel() {
            return label;
        }
    }
}
