package zip.nebula.client.nativebridge;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.PointerType;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.LRESULT;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

@KeepNative
public interface WinDwmApi extends Library {
   WinDwmApi.Dwmapi Companion = WinDwmApi.Dwmapi.INSTANCE;

   LRESULT DwmSetWindowAttribute(HWND hwnd, int idx, PointerType pointerType, int index);

   public static final class Dwmapi {
      public static final WinDwmApi.Dwmapi INSTANCE = new WinDwmApi.Dwmapi();
      public static final WinDwmApi NATIVE_INSTANCE = (WinDwmApi)Native.load("dwmapi", WinDwmApi.class);

      public final WinDwmApi getNATIVE_INSTANCE() {
         return NATIVE_INSTANCE;
      }

      public static enum Mode {
         DWMSBT_AUTO("auto"),
         DWMSBT_NONE("none"),
         DWMSBT_MAINWINDOW("mica"),
         DWMSBT_TRANSIENTWINDOW("acrylic"),
         DWMSBT_TABBEDWINDOW("tabbed");

         public final String text;
         public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

         private Mode(String text2) {
            this.text = text2;
         }

      }

      public static enum PrimaryMode {
         DWMWCP_DEFAULT("default"),
         DWMWCP_DONOTROUND("do_not_round"),
         DWMWCP_ROUND("round"),
         DWMWCP_ROUNDSMALL("round_small");

         public final String text;
         public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

         private PrimaryMode(String text2) {
            this.text = text2;
         }

      }
   }
}
