package zip.nebula.client.config.setting;

import java.util.List;
import java.util.Objects;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;
public final class ConflictInfo {
   public final HotmValidationSeverity severity;
   public final List entries;
   public static final int COMPOSE_STABILITY = 8;

   public final List getEntries() {
      return this.entries;
   }

   public final HotmValidationSeverity getSeverity() {
      return this.severity;
   }

   public ConflictInfo(HotmValidationSeverity severity2, List entries2) {
      this.severity = severity2;
      this.entries = entries2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ConflictInfo)) {
         return false;
      } else {
         ConflictInfo conflictInfo = (ConflictInfo)other;
         return !(this.severity != conflictInfo.severity) && (Objects.equals(this.entries, conflictInfo.entries));
      }
   }

   @Override
   public String toString() {
      return "ConflictInfo(severity=" + this.severity + ", entries=" + this.entries + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.severity.hashCode();
      return idx * 31 + this.entries.hashCode();
   }
}
