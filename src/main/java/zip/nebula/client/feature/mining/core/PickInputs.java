package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
public final class PickInputs {
   public final MineshaftCode code;
   public final List types;
   @JvmField
   public static final int count = MineshaftCode.COMPOSE_STABILITY;

   public PickInputs(MineshaftCode code2, List types2) {
      this.code = code2;
      this.types = types2;
   }

   @Override
   public String toString() {
      return "PickInputs(code=" + this.code + ", types=" + this.types + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.code == null ? 0 : this.code.hashCode();
      return idx * 31 + this.types.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PickInputs)) {
         return false;
      } else {
         PickInputs pickInputs = (PickInputs)other;
         return (Objects.equals(this.code, pickInputs.code)) && (Objects.equals(this.types, pickInputs.types));
      }
   }
}
