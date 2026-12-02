package zip.nebula.client.feature.foraging;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.foraging.beacon.BeaconTunerSession;

public final class BeaconTunerSolver {
    public static final BeaconTunerSolver INSTANCE = new BeaconTunerSolver();
    public static final long TIMESTAMP = DurationKt.toDuration(8, DurationUnit.SECONDS);
    public static final long TIMESTAMP_PRIMARY = DurationKt.toDuration(1, DurationUnit.SECONDS);
    public static final Regex PATTERN = new Regex("Current (color|speed|pitch): (.+)");
    public static final List items = CollectionsKt.listOf(
        "white", "orange", "magenta", "light_blue", "yellow", "lime",
        "pink", "cyan", "purple", "blue", "brown", "green", "red"
    );
    public static final List itemsPrimary = CollectionsKt.listOf("Low", "Normal", "High");
    public static final List itemsSecondary = CollectionsKt.listOf(0.0952381F, 0.7936508F, 1.4920635F);

    private static final BeaconTunerSession SESSION = new BeaconTunerSession(TIMESTAMP);

    public static final long getTIMESTAMP_PRIMARY() {
        return TIMESTAMP_PRIMARY;
    }

    public static final List getItems() {
        return items;
    }

    public static final List getItemsPrimary() {
        return itemsPrimary;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        SESSION.handleTick();
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        if (!SESSION.isActive()) {
            return;
        }
        Packet<?> packet = post.getPacket();
        switch (packet) {
            case ClientboundContainerSetSlotPacket slotPacket -> {
                if (slotPacket.getContainerId() == SESSION.getContainerId()) {
                    SESSION.pollMenuSlots(false);
                }
            }
            case ClientboundContainerSetContentPacket contentPacket -> {
                if (contentPacket.containerId() == SESSION.getContainerId()) {
                    SESSION.pollMenuSlots(false);
                }
            }
            case ClientboundSoundPacket soundPacket -> SESSION.recordSoundPacket(soundPacket, itemsSecondary);
            case null, default -> {
            }
        }
    }

    public final boolean canHandleLabel(String title, int containerId, FunctionHolder functionHolder) {
        return SESSION.startForMenu(title, containerId, functionHolder);
    }

    public final void updateState() {
        SESSION.resetSession();
    }

    public final void updateStatePrimary() {
        SESSION.closeAndReset();
    }

    public final boolean isEnabled() {
        return SESSION.isActive();
    }

    public final boolean isReadyPrimary() {
        return SESSION.areAllChannelsLocked();
    }

    public final long computeTimestamp(MinMaxValue minMaxValue) {
        long min = (long) minMaxValue.getMin();
        long max = RangesKt.coerceAtLeast((long) minMaxValue.getMax(), min);
        return DurationKt.toDuration(Random.Default.nextLong(min, max + 1L), DurationUnit.MILLISECONDS);
    }

    public static final class FunctionHolder {
        public final Function0 function;
        public final Function1 functionPrimary;
        public final Function1 functionSecondary;

        public FunctionHolder(Function0 function, Function1 functionPrimary, Function1 functionSecondary) {
            this.function = function;
            this.functionPrimary = functionPrimary;
            this.functionSecondary = functionSecondary;
        }

        public final Function0 getFunction() {
            return this.function;
        }

        public final Function1 getFunctionPrimary() {
            return this.functionPrimary;
        }

        public final Function1 getFunctionSecondary() {
            return this.functionSecondary;
        }
    }
}
