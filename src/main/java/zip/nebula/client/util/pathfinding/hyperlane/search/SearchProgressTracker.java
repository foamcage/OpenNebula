package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import zip.nebula.client.util.pathfinding.search.SearchBudget;

public final class SearchProgressTracker {
   private static final int DEFAULT_MAX_EXPANSIONS = 500_000;
   private static final int MAX_PRE_CANCELLED_IDS = 512;

   private static final ConcurrentHashMap<Integer, SearchSession> ACTIVE_SESSIONS = new ConcurrentHashMap<>();
   private static final Object PRE_CANCELLED_LOCK = new Object();
   private static final Map<Integer, Long> PRE_CANCELLED_IDS = new LinkedHashMap<>(128, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Map.Entry<Integer, Long> eldest) {
         return this.size() > MAX_PRE_CANCELLED_IDS;
      }
   };

   private SearchProgressTracker() {
   }

   public static SearchSession startSession(SearchBudget budget, String initialStage) {
      int requestId = budget != null ? budget.requestId : 0;
      int maxExpansions = budget != null && budget.maxExpansions > 0
         ? budget.maxExpansions
         : DEFAULT_MAX_EXPANSIONS;
      int timeoutMs = budget != null && budget.getTimeoutMs() > 0 ? budget.getTimeoutMs() : 0;

      SearchSession session = new SearchSession(requestId, maxExpansions, timeoutMs, initialStage);
      if (requestId != 0) {
         boolean alreadyCancelled;
         synchronized (PRE_CANCELLED_LOCK) {
            alreadyCancelled = PRE_CANCELLED_IDS.remove(requestId) != null;
         }
         if (alreadyCancelled) {
            session.cancel();
         }
         ACTIVE_SESSIONS.put(requestId, session);
      }
      return session;
   }

   public static void finishSession(SearchSession session) {
      if (session != null && session.requestId != 0) {
         ACTIVE_SESSIONS.remove(session.requestId, session);
      }
   }

   public static void cancelRequest(int requestId) {
      if (requestId == 0) {
         return;
      }
      SearchSession active = ACTIVE_SESSIONS.get(requestId);
      if (active != null) {
         active.cancel();
      } else {
         synchronized (PRE_CANCELLED_LOCK) {
            PRE_CANCELLED_IDS.put(requestId, System.nanoTime());
         }
      }
   }

   public static byte[] executeOpcode17(byte[] payload) {
      if (payload != null && payload.length >= 4) {
         int requestId = SearchBinaryCodec.readIntLE(payload, 0);
         cancelRequest(requestId);
      }
      return new byte[0];
   }

   public static byte[] executeOpcode40(byte[] payload) {
      if (payload == null || payload.length < 4) {
         return new byte[]{0};
      }
      int requestId = SearchBinaryCodec.readIntLE(payload, 0);
      SearchSession session = requestId != 0 ? ACTIVE_SESSIONS.get(requestId) : null;
      if (session == null) {
         return new byte[]{0};
      }
      int elapsedMs = session.getElapsedMs();
      String stageSummary = session.formatStageSummary();
      return SearchBinaryCodec.writePollProgressHit(elapsedMs, stageSummary);
   }

   public static final class SearchSession {
      public final int requestId;
      public final int maxExpansions;
      private final long startNanos;
      private final long deadlineNanos;
      private final AtomicBoolean cancelled = new AtomicBoolean(false);
      private volatile int expandedCount = 0;
      private volatile String currentStage;
      private volatile long stageStartedNanos;
      private final List<String> completedStages = new ArrayList<>(6);

      SearchSession(int requestId, int maxExpansions, int timeoutMs, String initialStage) {
         this.requestId = requestId;
         this.maxExpansions = Math.max(1, maxExpansions);
         this.startNanos = System.nanoTime();
         this.deadlineNanos = timeoutMs > 0
            ? this.startNanos + (long) timeoutMs * 1_000_000L
            : Long.MAX_VALUE;
         this.currentStage = initialStage != null ? initialStage : "search";
         this.stageStartedNanos = this.startNanos;
      }

      public void cancel() {
         this.cancelled.set(true);
      }

      public boolean isCancelled() {
         return this.cancelled.get() || Thread.currentThread().isInterrupted();
      }

      public boolean isTimedOut() {
         if (this.deadlineNanos == Long.MAX_VALUE) {
            return false;
         }
         return System.nanoTime() >= this.deadlineNanos;
      }

      public boolean isBudgetExceeded() {
         return this.expandedCount >= this.maxExpansions || this.isTimedOut();
      }

      /**
       * Increments expanded counter and checks cancellation / budget.
       *
       * @return 0 if allowed to continue, STATUS_CANCELLED (3) if cancelled, STATUS_BUDGET (2) if budget/timeout hit.
       */
      public int stepExpansion() {
         if (this.cancelled.get()) {
            return SearchModels.STATUS_CANCELLED;
         }
         int next = this.expandedCount + 1;
         this.expandedCount = next;
         if (next > this.maxExpansions) {
            return SearchModels.STATUS_BUDGET;
         }
         if ((next & 63) == 0) {
            if (Thread.currentThread().isInterrupted()) {
               this.cancelled.set(true);
               return SearchModels.STATUS_CANCELLED;
            }
            if (this.isTimedOut()) {
               return SearchModels.STATUS_BUDGET;
            }
         }
         return SearchModels.STATUS_FOUND;
      }

      public int checkAbortStatus() {
         if (this.isCancelled()) {
            return SearchModels.STATUS_CANCELLED;
         }
         if (this.isBudgetExceeded()) {
            return SearchModels.STATUS_BUDGET;
         }
         return SearchModels.STATUS_FOUND;
      }

      public int getExpandedCount() {
         return this.expandedCount;
      }

      public void addExpanded(int delta) {
         if (delta > 0) {
            this.expandedCount += delta;
         }
      }

      public int getElapsedMs() {
         long nanos = Math.max(0L, System.nanoTime() - this.startNanos);
         return (int) Math.min(Integer.MAX_VALUE, nanos / 1_000_000L);
      }

      public synchronized void enterStage(String nextStage) {
         long now = System.nanoTime();
         if (this.currentStage != null && !this.currentStage.isEmpty()) {
            double stageMs = Math.max(0.0, (now - this.stageStartedNanos) / 1_000_000.0);
            if (this.completedStages.size() < 8) {
               this.completedStages.add(String.format(Locale.ROOT, "%s (%.1fms)", this.currentStage, stageMs));
            }
         }
         this.currentStage = nextStage != null ? nextStage : "search";
         this.stageStartedNanos = now;
      }

      public synchronized String formatStageSummary() {
         long now = System.nanoTime();
         double currentMs = Math.max(0.0, (now - this.stageStartedNanos) / 1_000_000.0);
         String activePart = String.format(Locale.ROOT, "%s (%.1fms)", this.currentStage, currentMs);
         if (this.completedStages.isEmpty()) {
            return activePart;
         }
         StringBuilder sb = new StringBuilder(64);
         for (int i = 0, n = this.completedStages.size(); i < n; i++) {
            if (i > 0) {
               sb.append(", ");
            }
            sb.append(this.completedStages.get(i));
         }
         sb.append(", ").append(activePart);
         return sb.toString();
      }
   }
}
