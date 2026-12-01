package zip.nebula.client.feature.combat.crimson;

import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;

public interface FactionNpcQuestTask extends CrimsonQuestTask {
   FactionNpcQuestTask.Defaults defaults = FactionNpcQuestTask.Defaults.INSTANCE;

   CrimsonFetchNpc getQuestNpc();

   long getCooldownDuration();

   public static final class Defaults {
      public static final FactionNpcQuestTask.Defaults INSTANCE = new FactionNpcQuestTask.Defaults();
      public static final long DURATION = DurationKt.toDuration(4, DurationUnit.HOURS);

      public final long getDURATION() {
         return DURATION;
      }
   }
}
