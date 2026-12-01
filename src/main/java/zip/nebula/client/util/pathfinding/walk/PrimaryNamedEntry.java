package zip.nebula.client.util.pathfinding.walk;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;

public final class PrimaryNamedEntry {
      public final PathResult clientClass;
      public PredictiveRoute primaryClientClass;
      public final WalkPathModels.PlanKey nestedState;
      public final boolean enabled;
      public final MovementInputDriver.Intent primaryNestedState;
      public long timestamp;
      public final long primaryTimestamp;
      public final ReentrantLock reentrantLock;
      public final Condition condition;
      public final ArrayDeque pendingQueue;
      public int count;
      public long secondaryTimestamp;
      public volatile boolean primaryEnabled;
      public volatile boolean secondaryEnabled;
      public volatile WalkPathExecutor none;
      public volatile long alternateTimestamp;
      public volatile String text;
      public final ArrayList entries;

      public PrimaryNamedEntry(PathResult clientClass2, PredictiveRoute primaryClientClass2, WalkPathModels.PlanKey nestedState2, boolean enabled2, MovementInputDriver.Intent primaryNestedState2, long timestamp2, long primaryTimestamp2) {
         this.clientClass = clientClass2;
         this.primaryClientClass = primaryClientClass2;
         this.nestedState = nestedState2;
         this.enabled = enabled2;
         this.primaryNestedState = primaryNestedState2;
         this.timestamp = timestamp2;
         this.primaryTimestamp = primaryTimestamp2;
         this.reentrantLock = new ReentrantLock();
         this.condition = this.reentrantLock.newCondition();
         this.pendingQueue = new ArrayDeque();
         this.secondaryTimestamp = System.nanoTime();
         this.entries = new ArrayList();
      }

      public final PathResult getClientClass() {
         return this.clientClass;
      }

      public final PredictiveRoute getPrimaryClientClass() {
         return this.primaryClientClass;
      }

      public final void setPrimaryClientClass(PredictiveRoute primaryClientClass2) {
         this.primaryClientClass = primaryClientClass2;
      }

      public final WalkPathModels.PlanKey getNestedState() {
         return this.nestedState;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final MovementInputDriver.Intent getPrimaryNestedState() {
         return this.primaryNestedState;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final void setTimestamp(long timestamp2) {
         this.timestamp = timestamp2;
      }

      public final long getPrimaryTimestamp() {
         return this.primaryTimestamp;
      }

      public final boolean isPrimaryEnabled() {
         return this.primaryEnabled;
      }

      public final boolean isSecondaryEnabled() {
         return this.secondaryEnabled;
      }

      public final void setSecondaryEnabled(boolean secondaryEnabled2) {
         this.secondaryEnabled = secondaryEnabled2;
      }

      public final void setNone(WalkPathExecutor none2) {
         this.none = none2;
      }

      public final long getAlternateTimestamp() {
         return this.alternateTimestamp;
      }

      public final void setAlternateTimestamp(long alternateTimestamp2) {
         this.alternateTimestamp = alternateTimestamp2;
      }

      public final String getText() {
         return this.text;
      }

      public final void setText(String text2) {
         this.text = text2;
      }

      public final int getCount() {
         java.util.concurrent.locks.Lock reentrantLock2 = this.reentrantLock;
         reentrantLock2.lock();

         int idx;
         try {
            idx = this.pendingQueue.size();
         } finally {
            reentrantLock2.unlock();
         }

         return idx;
      }

      public final List getItems() {
         java.util.concurrent.locks.Lock reentrantLock2 = this.reentrantLock;
         reentrantLock2.lock();

         List list;
         try {
            list = CollectionsKt.toList((Iterable)this.pendingQueue);
         } finally {
            reentrantLock2.unlock();
         }

         return list;
      }

      public final boolean isStateData(WalkPathModels.StateData stateData) {
         java.util.concurrent.locks.Lock reentrantLock2 = this.reentrantLock;
         reentrantLock2.lock();

         boolean flag;
         try {
            flag = false;
            List pendingQueue2 = (List)this.pendingQueue;
            int idx = 0;
            Iterator it = pendingQueue2.iterator();

            int index = -1;
            while (it.hasNext()) {
               WalkPathModels.StateData stateData2 = (WalkPathModels.StateData)it.next();
               if (stateData2 == stateData) {
                  index = idx;
                  break;
               }

               idx++;
            }

            int index2 = index;
            if (index2 >= 0) {
               while (this.pendingQueue.size() > index2) {
                  this.pendingQueue.removeLast();
               }
            }

            flag = index2 >= 0;
         } finally {
            reentrantLock2.unlock();
         }

         return flag;
      }

      public final boolean isState() {
         if (this.primaryTimestamp != 0L) {
            java.util.concurrent.locks.Lock reentrantLock2 = this.reentrantLock;
            reentrantLock2.lock();

            boolean flag;
            try {
               flag = false;
               flag = this.count == 0;
            } finally {
               reentrantLock2.unlock();
            }

            if (flag) {
               return true;
            }
         }

         return false;
      }

      public final void applyStateData(WalkPathModels.StateData stateData) {
         java.util.concurrent.locks.Lock reentrantLock2 = this.reentrantLock;
         reentrantLock2.lock();

         try {
            this.pendingQueue.addLast(stateData);
            this.condition.signalAll();
         } finally {
            reentrantLock2.unlock();
         }
      }

      public final void applyText(String str) {
         java.util.concurrent.locks.Lock reentrantLock2 = this.reentrantLock;
         reentrantLock2.lock();

         try {
            this.entries.add(str);
         } finally {
            reentrantLock2.unlock();
         }
      }

      public final List getItemsPrimary() {
         java.util.concurrent.locks.Lock reentrantLock2 = this.reentrantLock;
         reentrantLock2.lock();

         List list;
         try {
            List list2 = CollectionsKt.toList(this.entries);
            this.entries.clear();
            list = list2;
         } finally {
            reentrantLock2.unlock();
         }

         return list;
      }

      public final WalkPathModels.StateData resolveTimestamp(long longVal) {
         java.util.concurrent.locks.Lock reentrantLock2 = this.reentrantLock;
         reentrantLock2.lock();

         WalkPathModels.StateData stateData;
         try {
            long val = longVal;

            while (this.pendingQueue.isEmpty() && !this.secondaryEnabled && !this.primaryEnabled && val > 0L) {
               try { val = this.condition.awaitNanos(val); } catch (InterruptedException _e) { throw KotlinResultUtils.sneakyThrow(_e); }
            }

            WalkPathModels.StateData stateData2 = (WalkPathModels.StateData)this.pendingQueue.removeFirstOrNull();
            if (stateData2 != null) {
               WalkPathModels.StateData stateData3 = stateData2;
               int idx = this.count++;
               this.secondaryTimestamp = System.nanoTime();
               this.condition.signalAll();
               stateData2 = stateData3;
            } else {
               stateData2 = null;
            }

            stateData = stateData2;
         } finally {
            reentrantLock2.unlock();
         }

         return stateData;
      }

      public final void applyCount(int idx) {
         java.util.concurrent.locks.Lock reentrantLock2 = this.reentrantLock;
         reentrantLock2.lock();

         try {

            while (this.pendingQueue.size() >= idx && !this.primaryEnabled) {
               if (System.nanoTime() - this.secondaryTimestamp > 1000000000L) {
                  this.primaryEnabled = true;
               } else {
                  try { this.condition.awaitNanos(50000000L); } catch (InterruptedException _e) { throw KotlinResultUtils.sneakyThrow(_e); }
               }
            }

         } finally {
            reentrantLock2.unlock();
         }
      }

      public final void processTarget() {
         java.util.concurrent.locks.Lock reentrantLock2 = this.reentrantLock;
         reentrantLock2.lock();

         try {
            this.primaryEnabled = true;
            if (this.none != null) {
               WalkPathExecutor.assignCheckedEnabled(this.none, true);
            }

            this.condition.signalAll();
         } finally {
            reentrantLock2.unlock();
         }
      }
   }
