package zip.nebula.client.feature.fishing.tasks;
import java.util.Objects;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
public final class FishingCatchParser {
   public static final FishingCatchParser INSTANCE = new FishingCatchParser();
   public static final Regex TROPHY_CATCH_REGEX = new Regex("(?:\u26c3 .+ CATCH|.*TROPHY (FISH|FROG))! You caught (?:an? )?(.+?)(?:\\s+x(\\d+))?[!.]$");
   public static final Regex CATCH_CHAT_REGEX = new Regex("\u26c3 .+ CATCH! You caught ([\\d,]+) Coins!");

   @Subscribe
   public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
      this.updateCatchParser();
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateCatchParser();
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE) && !FishingMacroFeature.INSTANCE.isPaused()) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (!CATCH_CHAT_REGEX.matches(str)) {
            MatchResult match = TROPHY_CATCH_REGEX.matchEntire(str);
            if (match != null) {
               MatchResult match2 = match;
               Integer parsedInt = StringsKt.toIntOrNull((String)match2.getGroupValues().get(3));
               int idx = parsedInt != null ? parsedInt : 1;
               FishingMacroFeature.INSTANCE.setText("Chat catch: " + idx + "x " + match2.getGroupValues().get(2));
               if (match2.getGroups().get(1) != null) {
                  FishingMacroFeature.INSTANCE.setFishingMacro(idx);
               }
            }
         }
      }
   }

   public final void updateCatchParser() {
      MacroStatsTracker.NamedEntry namedEntry = (MacroStatsTracker.NamedEntry)FishingMacroFeature.INSTANCE
         .getSessionStats()
         .getObservableMap()
         .get(SkillXpTracker.INSTANCE.resolveLabelForCombatOption(SkillXpTracker.CombatOption.Fishing));
      if (namedEntry != null) {
         namedEntry.processTarget();
      }
   }
}
