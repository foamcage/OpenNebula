package zip.nebula.client.feature.economy;

import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.economy.auction.AuctionListingSummary;
import zip.nebula.client.feature.economy.tracker.MuseumProgressSnapshot;
import zip.nebula.client.network.dto.telemetry.SessionMetricsPayload;
import zip.nebula.client.network.ws.BackendRpcClient;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class MuseumAuctionCatalog {
    public static final MuseumAuctionCatalog INSTANCE = new MuseumAuctionCatalog();
    public static boolean ENABLED;

    public final boolean isENABLED() {
        return ENABLED;
    }

    public final void executeNativeItemSet(Set set, long longVal, long longVal2, long longVal3, Function1 callback) {
        ENABLED = true;
        byte[] encoded = new SessionMetricsPayload(CollectionsKt.toList(set), longVal, longVal2, longVal3).encodeToBytes();
        BackendRpcClient.INSTANCE.sendRpcRequest(
            (short) 9,
            encoded,
            (Function2) ((statusCode, payload) -> MuseumAuctionCatalog.onFunction(callback, ((Number) statusCode).byteValue(), (byte[]) payload))
        );
    }

    public final MuseumAuctionCatalog.SkyblockItem computeSkyblockItem(AuctionListingSummary auctionListingSummary) {
        return new MuseumAuctionCatalog.SkyblockItem(
            auctionListingSummary.getLabel(),
            auctionListingSummary.getLabelPrimary(),
            auctionListingSummary.getLabelSecondary(),
            auctionListingSummary.getTimestamp()
        );
    }

    private static final Unit onFunction(Function1 callback, byte statusCode, byte[] payload) {
        ENABLED = false;
        MuseumProgressSnapshot snapshot = decodeSnapshotOrNull(statusCode, payload);
        callback.invoke(snapshot);
        return Unit.INSTANCE;
    }

    private static MuseumProgressSnapshot decodeSnapshotOrNull(byte statusCode, byte[] payload) {
        if (statusCode != 0) {
            return null;
        }
        Object result;
        try {
            result = KotlinResultUtils.of(MuseumProgressSnapshot.COMPANION.computeMuseumProgressSnapshot(payload));
        } catch (Throwable throwable) {
            result = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        return KotlinResultUtils.isFailure(result) ? null : (MuseumProgressSnapshot) result;
    }

    public static final class SkyblockItem {
        public static final int COUNT = 8;
        public final String id;
        public final String name;
        public final String tier;
        public Long price;

        public SkyblockItem(String id, String name, String tier, Long price) {
            this.id = id;
            this.name = name;
            this.tier = tier;
            this.price = price;
        }

        public SkyblockItem(String id, String name, String tier, Long price, int mask, DefaultConstructorMarker defaultMarker) {
            this(
                id,
                name,
                (mask & 4) != 0 ? null : tier,
                (mask & 8) != 0 ? null : price
            );
        }

        public SkyblockItem(String id, String name) {
            this(id, name, null, null, 12, null);
        }

        public final String getId() {
            return this.id;
        }

        public final String getName() {
            return this.name;
        }

        public final String getTier() {
            return this.tier;
        }

        public final Long getPrice() {
            return this.price;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MuseumAuctionCatalog.SkyblockItem that)) {
                return false;
            }
            return Objects.equals(this.id, that.id)
                && Objects.equals(this.name, that.name)
                && Objects.equals(this.tier, that.tier)
                && Objects.equals(this.price, that.price);
        }

        @Override
        public int hashCode() {
            int result = this.id.hashCode();
            result = result * 31 + this.name.hashCode();
            result = result * 31 + (this.tier == null ? 0 : this.tier.hashCode());
            return result * 31 + (this.price == null ? 0 : this.price.hashCode());
        }

        @Override
        public String toString() {
            return "SkyblockItem(id=" + this.id + ", name=" + this.name + ", tier=" + this.tier + ", price=" + this.price + ")";
        }
    }
}
