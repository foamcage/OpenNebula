package zip.nebula.client.ui.text;

public final class DynamicTextContext {
   public final long timeMillis;

   public final long getTimeMillis() {
      return this.timeMillis;
   }

   public DynamicTextContext(long timeMillis2) {
      this.timeMillis = timeMillis2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof DynamicTextContext)) {
         return false;
      } else {
         DynamicTextContext dynamicTextContext = (DynamicTextContext)other;
         return this.timeMillis == dynamicTextContext.timeMillis;
      }
   }

   @Override
   public String toString() {
      return "DynamicTextContext(timeMillis=" + this.timeMillis + ")";
   }

   @Override
   public int hashCode() {
      return Long.hashCode(this.timeMillis);
   }
}
