package zip.nebula.client.skyblock.area;

import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class AreaRequirement {
   public static final AreaRequirement.Companion COMPANION = new AreaRequirement.Companion(null);
   public final String displayName;
   public final Function0 predicate;

   public AreaRequirement(String displayName2, Function0 predicate2) {
      this.displayName = displayName2;
      this.predicate = predicate2;
   }

   public final String getDisplayName() {
      return this.displayName;
   }

   public final Function0 getPredicate() {
      return this.predicate;
   }

   public static final class Companion {
      public final AreaRequirement anyOf(SkyBlockProfileTracker.Stage... stages) {
         return new AreaRequirement(
            KotlinReflectBridge.ArraysKt_joinToString$default_2(stages, " or ", null, null, 0, null, ((kotlin.jvm.functions.Function1) stage -> AreaRequirement.Companion.formatIslandName((SkyBlockProfileTracker.Stage) stage)), 30, null),
            ((kotlin.jvm.functions.Function0) () -> AreaRequirement.Companion.matchesAnyIsland(stages))
         );
      }

      public static final boolean matchesIsland(SkyBlockProfileTracker.Stage stage) {
         return SkyBlockProfileTracker.INSTANCE.getEntry() == stage;
      }

      public final AreaRequirement ofIsland(SkyBlockProfileTracker.Stage stage) {
         return new AreaRequirement(stage.getSecondaryText(), ((kotlin.jvm.functions.Function0) () -> AreaRequirement.Companion.matchesIsland(stage)));
      }

      public static final CharSequence formatIslandName(SkyBlockProfileTracker.Stage stage) {
         return stage.getSecondaryText();
      }

      public static final boolean matchesAnyIsland(SkyBlockProfileTracker.Stage[] stages) {
         return ArraysKt.contains(stages, SkyBlockProfileTracker.INSTANCE.getEntry());
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }
}
