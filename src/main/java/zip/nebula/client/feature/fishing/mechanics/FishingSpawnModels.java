package zip.nebula.client.feature.fishing.mechanics;

import java.util.List;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

public final class FishingSpawnModels {

    private FishingSpawnModels() {}

    public static final class PendingSpawn {
        public final LivingEntity entity;
        public final Vec3 position;
        public final boolean fromLocalReel;
        public final Instant createdAt;
        public int attributePackets;

        public PendingSpawn(LivingEntity entity, Vec3 position, boolean fromLocalReel, Instant createdAt, int attributePackets) {
            this.entity = entity;
            this.position = position;
            this.fromLocalReel = fromLocalReel;
            this.createdAt = createdAt;
            this.attributePackets = attributePackets;
        }

        public PendingSpawn(
            LivingEntity entity,
            Vec3 position,
            boolean fromLocalReel,
            Instant createdAt,
            int attributePackets,
            int mask,
            DefaultConstructorMarker marker
        ) {
            this(
                entity,
                position,
                fromLocalReel,
                (mask & 8) != 0 ? System.INSTANCE.now() : createdAt,
                (mask & 16) != 0 ? 0 : attributePackets
            );
        }

        public PendingSpawn(LivingEntity entity, Vec3 position, boolean fromLocalReel) {
            this(entity, position, fromLocalReel, System.INSTANCE.now(), 0);
        }

        public LivingEntity getEntity() {
            return this.entity;
        }

        public Vec3 getPosition() {
            return this.position;
        }

        public boolean isFromLocalReel() {
            return this.fromLocalReel;
        }

        public Instant getCreatedAt() {
            return this.createdAt;
        }

        public int getAttributePackets() {
            return this.attributePackets;
        }

        public void setAttributePackets(int attributePackets) {
            this.attributePackets = attributePackets;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PendingSpawn that)) {
                return false;
            }
            return this.fromLocalReel == that.fromLocalReel
                && this.attributePackets == that.attributePackets
                && Objects.equals(this.entity, that.entity)
                && Objects.equals(this.position, that.position)
                && Objects.equals(this.createdAt, that.createdAt);
        }

        @Override
        public int hashCode() {
            int result = this.entity.hashCode();
            result = result * 31 + this.position.hashCode();
            result = result * 31 + Boolean.hashCode(this.fromLocalReel);
            result = result * 31 + this.createdAt.hashCode();
            return result * 31 + Integer.hashCode(this.attributePackets);
        }

        @Override
        public String toString() {
            return "PendingSpawn(entity=" + this.entity
                + ", position=" + this.position
                + ", fromLocalReel=" + this.fromLocalReel
                + ", createdAt=" + this.createdAt
                + ", attributePackets=" + this.attributePackets + ")";
        }
    }

    public static final class PendingCocoon {
        public final String mobName;
        public final List<Vec3> targetPositions;
        public final Instant createdAt;
        public Vec3 position;

        public PendingCocoon(String mobName, List<Vec3> targetPositions, Instant createdAt, Vec3 position) {
            this.mobName = mobName;
            this.targetPositions = targetPositions;
            this.createdAt = createdAt;
            this.position = position;
        }

        public PendingCocoon(
            String mobName,
            List<Vec3> targetPositions,
            Instant createdAt,
            Vec3 position,
            int mask,
            DefaultConstructorMarker marker
        ) {
            this(mobName, targetPositions, createdAt, (mask & 8) != 0 ? null : position);
        }

        public PendingCocoon(String mobName, List<Vec3> targetPositions, Instant createdAt) {
            this(mobName, targetPositions, createdAt, null);
        }

        public String getMobName() {
            return this.mobName;
        }

        public List<Vec3> getTargetPositions() {
            return this.targetPositions;
        }

        public Instant getCreatedAt() {
            return this.createdAt;
        }

        public Vec3 getPosition() {
            return this.position;
        }

        public void setPosition(Vec3 position) {
            this.position = position;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PendingCocoon that)) {
                return false;
            }
            return Objects.equals(this.mobName, that.mobName)
                && Objects.equals(this.targetPositions, that.targetPositions)
                && Objects.equals(this.createdAt, that.createdAt)
                && Objects.equals(this.position, that.position);
        }

        @Override
        public int hashCode() {
            int result = this.mobName.hashCode();
            result = result * 31 + this.targetPositions.hashCode();
            result = result * 31 + this.createdAt.hashCode();
            return result * 31 + (this.position == null ? 0 : this.position.hashCode());
        }

        @Override
        public String toString() {
            return "PendingCocoon(mobName=" + this.mobName
                + ", targetPositions=" + this.targetPositions
                + ", createdAt=" + this.createdAt
                + ", position=" + this.position + ")";
        }
    }

    @SuppressWarnings("rawtypes")
    public record SplitParent(Class type, int size, Vec3 position, Instant diedAt) {
        public Instant getDiedAt() {
            return this.diedAt;
        }

        public boolean computeClass(Class candidateType, int candidateSize, Vec3 candidatePos, Instant spawnedAt) {
            if (!Objects.equals(this.type, candidateType)
                || candidateSize >= this.size
                || this.position.distanceTo(candidatePos) >= 4.0
                || spawnedAt.compareTo(this.diedAt) < 0) {
                return false;
            }
            long window = DurationKt.toDuration(1, DurationUnit.SECONDS);
            return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(spawnedAt, this.diedAt), window) <= 0;
        }
    }
}
