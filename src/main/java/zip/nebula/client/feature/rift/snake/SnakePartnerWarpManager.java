package zip.nebula.client.feature.rift.snake;
import java.util.Objects;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.skyblock.party.SkyBlockPartyTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
public final class SnakePartnerWarpManager {
   public static final SnakePartnerWarpManager INSTANCE = new SnakePartnerWarpManager();
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(60, DurationUnit.SECONDS);
   public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);
   public static int counter;
   public static TimeMark lastMarkedAt;
   public static boolean active;
   public static boolean currentActive;

   private void handleText(String str) {
      if (!active) {
         active = true;
         NebulaChatLogger.processTextPrimary(LivingMetalSnakeMacroFeature.INSTANCE.getMacroName(), str);
      }
   }

   public final boolean hasPartnerWarp() {
      boolean flag;
      if (lastMarkedAt != null) {
         TimeMark timeMark = lastMarkedAt;
         flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), ACTIVE_TIMEOUT_DURATION) < 0;
      } else {
         flag = false;
      }

      return flag;
   }

   public final void updatePartnerWarp() {
      counter = 0;
      lastMarkedAt = null;
      active = false;
      currentActive = false;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (LivingMetalSnakeMacroFeature.INSTANCE.isSnakeMacro() && LivingMetalSnakeMacroFeature.INSTANCE.getPartyWarp() && SnakeDuoLinkClient.INSTANCE.hasLinkClient()) {
         SnakeMessage uiState = SnakeDuoLinkClient.INSTANCE.getUiState();
         if (uiState != null) {
            SnakeMessage snakeMessage = uiState;
            String text = SkyBlockProfileTracker.INSTANCE.getTEXT();
            if (snakeMessage.getServer().length() != 0 && text.length() != 0) {
               if (Objects.equals(snakeMessage.getServer(), text)) {
                  if (counter > 0) {
                     NebulaChatLogger.logText(
                        LivingMetalSnakeMacroFeature.INSTANCE.getMacroName(), SnakeDuoLinkClient.INSTANCE.getLabel() + " joined our lobby " + text
                     );
                  }

                  this.updatePartnerWarp();
               } else if (snakeMessage.isInRift() && LivingMetalSnakeMacroFeature.INSTANCE.shouldSnakeMacroCached()) {
                  boolean flag;
                  if (lastMarkedAt != null) {
                     TimeMark timeMark = lastMarkedAt;
                     flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), TIMEOUT_DURATION) < 0;
                  } else {
                     flag = false;
                  }

                  if (!flag) {
                     String label = SnakeDuoLinkClient.INSTANCE.getLabel();
                     if (counter >= 3) {
                        this.handleText("Couldn't bring " + label + " over with a party warp. Join their lobby to go on in Duo.");
                     } else if (!currentActive) {
                        currentActive = true;
                        SkyBlockPartyTracker.INSTANCE.updateSecondaryInstant();
                     } else if (SkyBlockPartyTracker.INSTANCE.isEntry() && SkyBlockPartyTracker.INSTANCE.matchesText(label)) {
                        int idx = counter++;
                        lastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                        String macroName = LivingMetalSnakeMacroFeature.INSTANCE.getMacroName();
                        String server = snakeMessage.getServer();
                        int index = counter;
                        String str = server;
                        NebulaChatLogger.logText(macroName, "Party warping " + label + " from " + str + " to " + text + " (try " + index + ")");
                        SnakeDuoLinkClient.INSTANCE
                           .setSnakeMessage(new SnakeMessage("warp"));
                        NebulaChatLogger.valueWithDefaults("/p warp", false, 2, null);
                     } else {
                        this.handleText(
                           label + " is in another lobby (" + snakeMessage.getServer() + "). Lead a party with them to pull them over, or join their lobby."
                        );
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.hasPartnerWarp()) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         if (StringsKt.contains(str, "warp", true) || StringsKt.contains(str, "summon", true)) {
            NebulaChatLogger.logText(LivingMetalSnakeMacroFeature.INSTANCE.getMacroName(), "Party warp reply: " + str);
         }
      }
   }
}
