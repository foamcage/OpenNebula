package zip.nebula.client.feature.failsafes;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.List;
import java.util.Objects;
public final class FailsafeReactionDecoder {
   public static final FailsafeReactionDecoder INSTANCE = new FailsafeReactionDecoder();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa14e0} ({@code Java_zip_nebula_client_IllIIIIIlIIIIlIIIllIIIIlIIIllIllIIIlIllIlIlIlIIIlIlIlllIIlIlllII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIIIIIlIIIIlIIIllIIIIlIIIllIllIIIlIllIlIlIlIIIlIlIlllIIlIlllII}
    * @jniSymbol {@code IllIllIllllIIIIIlIIIlllIIlIIlIIIlIlllIlIllIIIIIIlIlIlIIlIlIIIIIl}
    */
   public final native FailsafeReactionDecoder.Recording decodeReactionRecording(byte[] byteVals);

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfa14e0}
    * JNI Export: {@code Java_zip_nebula_client_IllIIIIIlIIIIlIIIllIIIIlIIIllIllIIIlIllIlIlIlIIIlIlIlllIIlIlllII__00024obliqa}
    * Original Class: {@code zip/nebula/client/IllIIIIIlIIIIlIIIllIIIIlIIIllIllIIIlIllIlIlIlIIIlIlIlllIIlIlllII}
    */
   private static native void $obliqa();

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
