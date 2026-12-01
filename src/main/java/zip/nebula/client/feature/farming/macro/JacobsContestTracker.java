package zip.nebula.client.feature.farming.macro;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
public final class JacobsContestTracker {
   public static final JacobsContestTracker INSTANCE = new JacobsContestTracker();
   public static List items;
   public static List primaryItems;
   public static JacobsContestTracker.Snapshot nestedState = new JacobsContestTracker.Snapshot(SetsKt.emptySet(), SetsKt.emptySet(), null, null);

   public final boolean hasState() {
      SkyblockCropType skyblockCropType = FarmingMacroFeature.INSTANCE.getSkyblockCropType();
      boolean flag;
      if (skyblockCropType != null) {
         SkyblockCropType skyblockCropType2 = skyblockCropType;
         flag = INSTANCE.getItemSet().contains(skyblockCropType2);
      } else {
         flag = false;
      }

      return flag;
   }

   public final boolean isCount(int idx, boolean flag) {
      return idx == 1 || idx == 0 && flag;
   }

   private boolean hasStatePrimary() {
      return MinecraftAccessor.getPlayer() != null && SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN;
   }

   private JacobsContestTracker.Snapshot resolveTarget() {
      List strippedLines = TabListManager.INSTANCE.getStrippedLines();
      List secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
      if (strippedLines != items || secondaryItems != primaryItems) {
         items = strippedLines;
         primaryItems = secondaryItems;
         nestedState = new JacobsContestTracker.Snapshot(SetsKt.plus(this.resolveItemSet(strippedLines), this.resolveItemSet(secondaryItems)), this.resolveItemSetPrimary(strippedLines), this.resolveCooldownDuration(strippedLines), null);
      }

      return nestedState;
   }

   public final Set getItemSet() {
      return this.hasStatePrimary() ? this.resolveTarget().getCrops() : SetsKt.emptySet();
   }

   public final Set getItemSetPrimary() {
      return this.hasStatePrimary() ? this.resolveTarget().getUpcomingCrops() : SetsKt.emptySet();
   }

   public final Duration getCooldownDuration() {
      return this.hasStatePrimary() ? this.resolveTarget().getStartsIn() : null;
   }

   public final Set resolveItemSet(List list) {
      return this.resolveItemSetAlt(
         SequencesKt.drop(
            SequencesKt.dropWhile(SequencesKt.map(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) str -> JacobsContestTracker.resolveText((java.lang.String) str))), ((kotlin.jvm.functions.Function1) str -> JacobsContestTracker.isJacobContest((java.lang.String) str))),
            1
         )
      );
   }

   public final Set resolveItemSetPrimary(List list) {
      return this.resolveItemSetAlt(
         SequencesKt.dropWhile(
            SequencesKt.drop(
               SequencesKt.dropWhile(
                  SequencesKt.map(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) str -> JacobsContestTracker.resolveTextPrimary((java.lang.String) str))), ((kotlin.jvm.functions.Function1) str -> JacobsContestTracker.isJacobContestPrimary((java.lang.String) str))
               ),
               1
            ),
            ((kotlin.jvm.functions.Function1) str -> JacobsContestTracker.isStartsIn((java.lang.String) str))
         )
      );
   }

   public final Duration resolveCooldownDuration(List list) {
      String text = (String)SequencesKt.elementAtOrNull(
         SequencesKt.dropWhile(SequencesKt.map(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) str -> JacobsContestTracker.resolveTextSecondary((java.lang.String) str))), ((kotlin.jvm.functions.Function1) str -> JacobsContestTracker.isJacobContestSecondary((java.lang.String) str))), 1
      );
      if (text != null) {
         String text2 = text.startsWith("Starts In:") ? text : null;
         if (text2 != null) {
            return KotlinReflectBridge.Duration$Companion_parseOrNull_FghU774(
               Duration.Companion, StringsKt.trim(KotlinStringUtils.substringAfter(text2, ':')).toString()
            );
         }
      }

      return null;
   }

   private Set resolveItemSetAlt(Sequence sequence) {
      return SequencesKt.toSet(
         SequencesKt.mapNotNull(
            SequencesKt.map(SequencesKt.takeWhile(sequence, ((kotlin.jvm.functions.Function1) str -> JacobsContestTracker.matchesText((java.lang.String) str))), ((kotlin.jvm.functions.Function1) str -> JacobsContestTracker.resolveTextAlternate((java.lang.String) str))),
            ((kotlin.jvm.functions.Function1) str -> JacobsContestTracker.resolveWHEATEnum((java.lang.String) str))
         )
      );
   }

   public static final String resolveText(String str) {
      return StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString();
   }

   public static final boolean isJacobContest(String str) {
      return !Objects.equals(str, "Jacob's Contest")
         && (
            !str.startsWith("Jacob's Contest: ")
               || !str.endsWith(" left")
         );
   }

   public static final String resolveTextPrimary(String str) {
      return StringsKt.trim(str).toString();
   }

   public static final boolean isJacobContestPrimary(String str) {
      return !Objects.equals(str, "Jacob's Contest:");
   }

   public static final boolean isStartsIn(String str) {
      return str.startsWith("Starts In:");
   }

   public static final String resolveTextSecondary(String str) {
      return StringsKt.trim(str).toString();
   }

   public static final boolean isJacobContestSecondary(String str) {
      return !Objects.equals(str, "Jacob's Contest:");
   }

   public static final boolean matchesText(String str) {
      return str.length() > 0 && !KotlinStdlib.containsChar(str, ':', false, 2);
   }

   public static final String resolveTextAlternate(String str) {
      String text = str;
      int idx = 0;
      int count = str.length();

      String text2;
      text2 = "";
      for (; idx < count; idx++) {

         char ch = text.charAt(idx);
         if (Character.isLetter(ch)) {
            text2 = text.substring(idx);
            break;
         }

         }

      return text2;
   }

   public static final SkyblockCropType resolveWHEATEnum(String str) {
      Iterable entries = SkyblockCropType.getEntries();
      Iterator it = entries.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         SkyblockCropType skyblockCropType = (SkyblockCropType)item;
         if (Objects.equals(str, skyblockCropType.getLabel()) || str.startsWith(skyblockCropType.getLabel() + " ")) {
            obj = item;
            break;
         }
      }

      return (SkyblockCropType)obj;
   }

   public static final class Snapshot {
      public final Set crops;
      public final Set upcomingCrops;
      public final Duration startsIn;

      public Snapshot(Set crops2, Set upcomingCrops2, Duration startsIn2) {
         this.crops = crops2;
         this.upcomingCrops = upcomingCrops2;
         this.startsIn = startsIn2;
      }

      public final Set getCrops() {
         return this.crops;
      }

      public final Set getUpcomingCrops() {
         return this.upcomingCrops;
      }

      public final Duration getStartsIn() {
         return this.startsIn;
      }

      @Override
      public String toString() {
         Duration startsIn2 = this.startsIn;
         Set upcomingCrops2 = this.upcomingCrops;
         Set crops2 = this.crops;
         return "Snapshot(crops=" + crops2 + ", upcomingCrops=" + upcomingCrops2 + ", startsIn=" + startsIn2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.crops.hashCode();
         idx = idx * 31 + this.upcomingCrops.hashCode();
         return idx * 31 + (this.startsIn == null ? 0 : KotlinReflectBridge.Duration_hashCode_impl(KotlinStdlib.durationUnbox(this.startsIn)));
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof JacobsContestTracker.Snapshot)) {
            return false;
         } else {
            JacobsContestTracker.Snapshot snapshot = (JacobsContestTracker.Snapshot)other;
            if (!Objects.equals(this.crops, snapshot.crops)) {
               return false;
            } else {
               return (Objects.equals(this.upcomingCrops, snapshot.upcomingCrops)) && (Objects.equals(this.startsIn, snapshot.startsIn));
            }
         }
      }

      public Snapshot(Set set, Set set2, Duration duration, DefaultConstructorMarker defaultMarker) {
         this(set, set2, duration);
      }
   }
}
