package zip.nebula.client.feature.failsafes.detector;

import java.util.Iterator;
import java.util.Objects;
import kotlin.collections.ArrayDeque;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.fishing.tasks.FishingEntityHelper;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.visuals.hud.LagDetectorFeature;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
public final class FailedRodCastFailsafe implements FailsafeDetector {

    public static final FailedRodCastFailsafe INSTANCE = new FailedRodCastFailsafe();

    public static final String FAILED_ROD_CAST = "Failed Rod Cast";

    public static final boolean ENABLED = true;

    public static final ArrayDeque queue = new ArrayDeque();


    public final boolean shouldCastFailsafe() {
        while (!queue.isEmpty() && KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(KotlinStdlib.valueTimeMarkUnbox((ValueTimeMark) queue.first())), DurationKt.toDuration(10, DurationUnit.SECONDS)) >= 0) {
            queue.removeFirst();
        }
        if (queue.size() >= 4) {
            float averageTps = ServerTickTracker.INSTANCE.getAverageTps();
            if (!(2.0F <= averageTps) || (!(averageTps <= 16.0F))) {
                if (this.isCastFailsafe()) {
                    return true;
                }
                if (!ServerTickTracker.INSTANCE.isLaggingOverMs(300L)) {
                    this.triggerFailsafe(queue.size());
                }
                this.resetDetector();
                return false;
            }
        }
        return true;
    }


    public final void updateCastFailsafe() {
        if (!LagDetectorFeature.INSTANCE.isUiState() && !ServerTickTracker.INSTANCE.isLaggingOverMs(200L) && !(ServerPingTracker.INSTANCE.getDistancePrimary() > 500.0)) {
            queue.addLast(KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
        }
    }

    @Override
    public String getFailsafeName() {
        return FAILED_ROD_CAST;
    }


    @Override
    public void triggerFailsafe(Object obj) {
        if (MinecraftAccessor.getInstance().hitResult instanceof EntityHitResult) {
            NebulaChatLogger.processTextPrimary(FishingMacroFeature.INSTANCE.getMacroName(), "Failed to cast a fishing rod multiple times. An entity is blocking item usage.");
            FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 30, obj);
        } else {
            NebulaChatLogger.processTextPrimary(FishingMacroFeature.INSTANCE.getMacroName(), "Failed to cast a fishing rod multiple times. This is most likely an actual staff check.");
            FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 50, obj);
        }
    }

    @Override
    public void resetDetector() {
        queue.clear();
    }

    @Override
    public boolean getEnabled() {
        return ENABLED;
    }



    static {
    }

    private boolean isCastFailsafe() {
        boolean flag = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            Vec3 vec = player2.position();
            double value = 4.0;
            AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, FailedRodCastFailsafe.ArmorStandFilter.INSTANCE), new FailedRodCastFailsafe.ConditionPredicate(vec, value));
            Iterator it = sequence2.iterator();
            flag = false;
            while (it.hasNext()) {
                    Object obj = it.next();
                    ArmorStand armorStand = (ArmorStand) obj;
                    if (!FishingEntityHelper.INSTANCE.isGoldenFishStand(armorStand)) {
                        continue;
                    }
                    flag = true;
                    break;
                }
            return flag;
        }
    }

    @Subscribe
    private void onPost(PacketProcessEvent.Post post) {
        Packet packet = post.getPacket();
        if (packet instanceof ClientboundAddEntityPacket) {
            ClientboundAddEntityPacket clientboundAddEntityPacket = (packet instanceof ClientboundAddEntityPacket ? (ClientboundAddEntityPacket) packet : null);
            if (Objects.equals(clientboundAddEntityPacket.getType(), EntityTypes.FISHING_BOBBER)) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if ((player != null) && (clientboundAddEntityPacket.getData() == player.getId())) {
                    this.resetDetector();
                }
            }
        }
    }

    public static final class ArmorStandFilter implements Function1 {

        public static final FailedRodCastFailsafe.ArmorStandFilter INSTANCE = new FailedRodCastFailsafe.ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }

    public static final class ConditionPredicate implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public ConditionPredicate(Vec3 targetPosition2, double threshold2) {
            this.targetPosition = targetPosition2;
            this.threshold = threshold2;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }
}
