package zip.nebula.client.util.pathfinding.search;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.io.LittleEndianByteWriter;

public final class SearchBudget {
   public final int requestId;
   public final int maxExpansions;
   public final int timeoutMs;

   public SearchBudget(int requestId2, int maxExpansions2, int timeoutMs2) {
      this.requestId = requestId2;
      this.maxExpansions = maxExpansions2;
      this.timeoutMs = timeoutMs2;
   }

   public SearchBudget(int idx, int index, int offset, int step, DefaultConstructorMarker defaultMarker) {
      if ((step & 1) != 0) {
         idx = 0;
      }

      if ((step & 2) != 0) {
         index = 0;
      }

      if ((step & 4) != 0) {
         offset = 0;
      }

      this(idx, index, offset);
   }

   public final int getTimeoutMs() {
      return this.timeoutMs;
   }

   public final LittleEndianByteWriter writeTo(LittleEndianByteWriter littleEndianByteWriter) {
      return littleEndianByteWriter.resolveCount(this.requestId).resolveCount(this.maxExpansions).resolveCount(this.timeoutMs);
   }

   public final SearchBudget copy(int idx, int index, int offset) {
      return new SearchBudget(idx, index, offset);
   }

   public static SearchBudget copyWithDefaults(SearchBudget searchBudget, int idx, int index, int offset, int step, Object obj) {
      if ((step & 1) != 0) {
         idx = searchBudget.requestId;
      }

      if ((step & 2) != 0) {
         index = searchBudget.maxExpansions;
      }

      if ((step & 4) != 0) {
         offset = searchBudget.timeoutMs;
      }

      return searchBudget.copy(idx, index, offset);
   }

   @Override
   public String toString() {
      int timeoutMs2 = this.timeoutMs;
      int maxExpansions2 = this.maxExpansions;
      int requestId2 = this.requestId;
      return "SearchBudget(requestId=" + requestId2 + ", maxExpansions=" + maxExpansions2 + ", timeoutMs=" + timeoutMs2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.requestId);
      idx = idx * 31 + Integer.hashCode(this.maxExpansions);
      return idx * 31 + Integer.hashCode(this.timeoutMs);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SearchBudget)) {
         return false;
      } else {
         SearchBudget searchBudget = (SearchBudget)other;
         if (this.requestId != searchBudget.requestId) {
            return false;
         } else {
            return !(this.maxExpansions != searchBudget.maxExpansions) && (this.timeoutMs == searchBudget.timeoutMs);
         }
      }
   }

   public SearchBudget() {
      this(0, 0, 0, 7, null);
   }

   public SearchBudget(int idx) {
      this(0, 0, idx, 3, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
