package zip.nebula.client.util.text;

import java.util.Objects;
public final class StateLogger {
   public final String tag;
   public String lastMessage;

   public final void reset() {
      this.lastMessage = null;
   }

   public StateLogger(String tag2) {
      this.tag = tag2;
   }

   public final void log(String str) {
      if (!Objects.equals(str, this.lastMessage)) {
         this.lastMessage = str;
         NebulaChatLogger.logText(this.tag, str);
      }
   }
}
