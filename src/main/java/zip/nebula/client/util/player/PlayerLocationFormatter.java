package zip.nebula.client.util.player;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Arrays;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;

public final class PlayerLocationFormatter {
   public static final PlayerLocationFormatter INSTANCE = new PlayerLocationFormatter();

   public final String getNoPlayer() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return "no player";
      } else {
         LocalPlayer player2 = player;
         String str = "%.1f, %.1f, %.1f in %s";
         Object[] objs = new Object[]{player2.getX(), player2.getY(), player2.getZ(), null};
         Object[] objs2 = objs;
         byte sizeDp = 3;
         CharSequence deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
         Object obj;
         if (deferred_text.length() == 0) {
            byte sizeDp2 = 3;
            String text = "no area";
            objs2 = objs;
            sizeDp = sizeDp2;
            obj = text;
         } else {
            obj = deferred_text;
         }

         objs2[sizeDp] = obj;
         return String.format(str, objs);
      }
   }
}
