package zip.nebula.client.feature.failsafes;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.io.CloseableKt;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class FailsafeReactionDecoder {
    public static final FailsafeReactionDecoder INSTANCE = new FailsafeReactionDecoder();

    public final FailsafeReactionDecoder.Recording decodeReactionRecording(byte[] byteVals) {
        if (byteVals.length == 0) {
            throw new IllegalArgumentException("Invalid recording size".toString());
        }

        DataInputStream stream = new DataInputStream(new ByteArrayInputStream(byteVals));
        Throwable ex = null;
        try {
            FailsafeReactionPlayer.Metadata metadata = FailsafeReactionPlayer.INSTANCE.readReactionStream(stream);
            if (stream.available() <= 0) {
                throw new IllegalArgumentException("Empty recording".toString());
            }

            List<FailsafeReactionPlayer.Movement> movements = new ArrayList<>();
            while (stream.available() > 0) {
                movements.add(FailsafeReactionPlayer.Movement.COMPANION.resolveEntry(stream));
            }

            return new FailsafeReactionDecoder.Recording(movements, metadata);
        } catch (Throwable throwable) {
            ex = throwable;
            throw KotlinResultUtils.sneakyThrow(throwable);
        } finally {
            CloseableKt.closeFinally(stream, ex);
        }
    }

public static final class Recording {
        public final List movements;
        public final FailsafeReactionPlayer.Metadata metadata;
        public static final int count = FailsafeReactionPlayer.Metadata.COMPOSE_STABILITY;

        public final FailsafeReactionPlayer.Metadata getMetadata() {
            return this.metadata;
        }

        public final List getMovements() {
            return this.movements;
        }

        public Recording(List movements2, FailsafeReactionPlayer.Metadata metadata2) {
            this.movements = movements2;
            this.metadata = metadata2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof FailsafeReactionDecoder.Recording)) {
                return false;
            } else {
                FailsafeReactionDecoder.Recording recording = (FailsafeReactionDecoder.Recording)other;
                return (Objects.equals(this.movements, recording.movements)) && (Objects.equals(this.metadata, recording.metadata));
            }
        }

        @Override
        public String toString() {
            return "Recording(movements=" + this.movements + ", metadata=" + this.metadata + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.movements.hashCode();
            return idx * 31 + this.metadata.hashCode();
        }
    }
}
