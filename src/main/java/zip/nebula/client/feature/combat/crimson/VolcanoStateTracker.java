package zip.nebula.client.feature.combat.crimson;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
public final class VolcanoStateTracker {
   public static final VolcanoStateTracker INSTANCE = new VolcanoStateTracker();
   public static final Regex VOLCANO_STATUS_REGEX = new Regex("Volcano: (.+)");
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);
   public static final AABB REGION_BOUNDS = new AABB(-420.0, 115.0, -835.0, -320.0, 125.5, -735.0);
   public static final BlockPos ANCHOR_POS = new BlockPos(-374, 125, -756);
   public static final PathTravelModes travelModes = new PathTravelModes(true, true);
   public static final CooldownTimer cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
   public static String label;

   public final PathTravelModes getTravelModes() {
      return travelModes;
   }

   public final boolean hasVolcanoState() {
      return label != null || CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null);
   }

   public final String getLabel() {
      return label;
   }

   public final boolean hasVolcanoStateNow() {
      boolean flag;
      if (label != null) {
         String str = label;
         flag = !Objects.equals(str, "INACTIVE");
      } else {
         flag = false;
      }

      return flag;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      label = null;
      cooldownTimer.reset();
   }

   @Subscribe
   public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
      if (tabListUpdateEvent.isState() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE) {
         Iterator it = TabListManager.INSTANCE.getStrippedLines().iterator();

         MatchResult match;
         match = null;
         while (it.hasNext()) {
               String str = (String)it.next();
               MatchResult match2 = VOLCANO_STATUS_REGEX.matchEntire(StringsKt.trim(str).toString());
               if (match2 == null) {
                  continue;
               }

               match = match2;
               break;
            }

         if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
               String text = (String)groups.get(1);
               if (text != null) {
                  String text2 = text;
                  if (!Objects.equals(text2, label)) {
                     NebulaChatLogger.logText("Blazing Volcano", "Volcano: " + text2);
                  }

                  label = text2;
                  return;
               }
            }
         }
      }
   }

   public final BlockPos getANCHOR_POS() {
      return ANCHOR_POS;
   }

   public final AABB getREGION_BOUNDS() {
      return REGION_BOUNDS;
   }
}
