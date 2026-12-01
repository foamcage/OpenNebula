package zip.nebula.client.feature.dungeonsolvers.puzzle;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum PuzzleCompletionState {
   UNSOLVED,
   SOLVED,
   FAILED;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
