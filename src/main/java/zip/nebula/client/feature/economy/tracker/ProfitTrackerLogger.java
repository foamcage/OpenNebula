package zip.nebula.client.feature.economy.tracker;

import java.util.Arrays;
import java.util.Locale;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class ProfitTrackerLogger {
   public static final ProfitTrackerLogger INSTANCE = new ProfitTrackerLogger();

   public final String formatText(double doubleVal) {
      Locale ROOT = Locale.ROOT;
      String str = "%,.0f";
      Object[] objs = new Object[]{doubleVal};
      return String.format(ROOT, str, objs);
   }


   public final void logProfit(String str) {
      NebulaChatLogger.logText("profit", "WARNING " + str);
   }

   public final String formatTextPrimary(double doubleVal) {
      Locale ROOT = Locale.ROOT;
      String str = "%,.2f";
      Object[] objs = new Object[]{doubleVal};
      return String.format(ROOT, str, objs);
   }

   public final void logProfitPrimary(String str) {
      NebulaChatLogger.logText("profit", str);
   }


   static {
   }

   public final String resolveText(double doubleVal) {
      return doubleVal >= 0.0 ? "+" + this.formatText(doubleVal) : this.formatText(doubleVal);
   }
}
