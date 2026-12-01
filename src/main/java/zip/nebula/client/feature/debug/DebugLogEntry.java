package zip.nebula.client.feature.debug;

import java.util.Objects;
public final class DebugLogEntry {
   public final long id;
   public final String timestamp;
   public final String source;
   public final String message;
   public static final int COUNT = 0;

   public final String getSource() {
      return this.source;
   }

   public final String getTimestamp() {
      return this.timestamp;
   }

   public final String getMessage() {
      return this.message;
   }

   public DebugLogEntry(long id2, String timestamp2, String source2, String message2) {
      this.id = id2;
      this.timestamp = timestamp2;
      this.source = source2;
      this.message = message2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof DebugLogEntry)) {
         return false;
      } else {
         DebugLogEntry debugLogEntry = (DebugLogEntry)other;
         if (this.id != debugLogEntry.id) {
            return false;
         } else if (!Objects.equals(this.timestamp, debugLogEntry.timestamp)) {
            return false;
         } else {
            return (Objects.equals(this.source, debugLogEntry.source)) && (Objects.equals(this.message, debugLogEntry.message));
         }
      }
   }

   @Override
   public String toString() {
      String message2 = this.message;
      String source2 = this.source;
      String timestamp2 = this.timestamp;
      long id2 = this.id;
      return "DebugLogEntry(id=" + id2 + ", timestamp=" + timestamp2 + ", source=" + source2 + ", message=" + message2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Long.hashCode(this.id);
      idx = idx * 31 + this.timestamp.hashCode();
      idx = idx * 31 + (this.source == null ? 0 : this.source.hashCode());
      return idx * 31 + this.message.hashCode();
   }

   public final long getId() {
      return this.id;
   }
}
