package zip.nebula.client.feature.dungeonsolvers.puzzle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonAttempt;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonLifecycleState;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonType;

public final class M7DragonDeathTracker {
   public final Function1 transformCallback;
   public boolean enabled;
   public boolean primaryEnabled;
   public long timestamp;
   public Long primaryTimestamp;
   public final LinkedHashMap orderedMap;
   public final Set itemSet;
   public final LinkedHashMap primaryOrderedMap;

   public final void applyTimestamp(long longVal) {
      if (this.enabled) {
         this.enabled = false;
         this.primaryEnabled = true;
         this.primaryTimestamp = longVal;
         long val = longVal - this.timestamp;
         this.transformCallback.invoke("P5 completed tick=" + longVal + " duration=" + val + "t");
      }
   }

   public final void processCount(int idx, long longVal) {
      Iterable values = this.orderedMap.values();
      Iterator it = values.iterator();

      Object obj;
      while (true) {
         if (!it.hasNext()) {
            obj = null;
            break;
         }

         Object item = it.next();
         M7DragonAttempt m7DragonAttempt = (M7DragonAttempt)item;
         obj = m7DragonAttempt.getEntityId();
         if (obj != null && ((Number)(obj)).intValue() == idx && m7DragonAttempt.getState() == M7DragonLifecycleState.ALIVE) {
            obj = item;
            break;
         }
      }

      obj = (M7DragonAttempt)obj;
      if ((M7DragonAttempt)obj != null) {
         M7DragonAttempt m7DragonAttempt2 = (M7DragonAttempt)obj;
         m7DragonAttempt2.setState(M7DragonLifecycleState.UNLOADED);
         m7DragonAttempt2.setMissingSinceTick(null);
         this.transformCallback.invoke(m7DragonAttempt2.getColor().getLabel() + " entity=" + idx + " unloaded tick=" + longVal + "; death unconfirmed");
      }
   }

   public final void processTarget(M7DragonAttempt m7DragonAttempt, long longVal, String str) {
      if (m7DragonAttempt.getState() != M7DragonLifecycleState.DEAD) {
         m7DragonAttempt.setState(M7DragonLifecycleState.DEAD);
         m7DragonAttempt.setDeathTick(longVal);
         Function1 transformCallback2 = this.transformCallback;
         String label = m7DragonAttempt.getColor().getLabel();
         int attemptNumber = m7DragonAttempt.getAttemptNumber();
         transformCallback2.invoke(label + " attempt=" + attemptNumber + " died tick=" + longVal + " source=" + str);
      }
   }

   public final void processTarget() {
      Function1 transformCallback2 = this.transformCallback;
      boolean enabled2 = this.enabled;
      boolean primaryEnabled2 = this.primaryEnabled;
      int count = this.orderedMap.size();
      int count2 = this.primaryOrderedMap.size();
      int idx = count;
      boolean flag = primaryEnabled2;
      boolean matched = enabled2;
      transformCallback2.invoke("Reset active=" + matched + " completed=" + flag + " attempts=" + idx + " pickups=" + count2);
      this.enabled = false;
      this.primaryEnabled = false;
      this.timestamp = 0L;
      this.primaryTimestamp = null;
      this.orderedMap.clear();
      this.itemSet.clear();
      this.primaryOrderedMap.clear();
   }

   public final Set getItemSet() {
      return this.itemSet;
   }

   public final M7DragonAttempt resolveREDEnum(M7DragonType m7DragonType, boolean flag, long longVal) {
      if (this.enabled && !this.itemSet.contains(m7DragonType)) {
         M7DragonAttempt m7DragonAttempt = (M7DragonAttempt)this.orderedMap.get(m7DragonType);
         if (m7DragonAttempt != null && longVal - m7DragonAttempt.getWarningTick() < 100L) {
            return null;
         } else {
            M7DragonAttempt m7DragonAttempt2 = new M7DragonAttempt(m7DragonType, (m7DragonAttempt != null ? m7DragonAttempt.getAttemptNumber() : 0) + 1, longVal, flag);
            this.orderedMap.put(m7DragonType, m7DragonAttempt2);
            Function1 transformCallback2 = this.transformCallback;
            String label = m7DragonType.getLabel();
            int attemptNumber = m7DragonAttempt2.getAttemptNumber();
            transformCallback2.invoke(label + " attempt=" + attemptNumber + " warning tick=" + longVal + " high=" + flag);
            return m7DragonAttempt2;
         }
      } else {
         return null;
      }
   }

   public final void processCount(int idx, float floatVal, long longVal) {
      if (Math.abs(floatVal) <= Float.MAX_VALUE && !(floatVal < 0.0F)) {
         Iterable values = this.orderedMap.values();
         Iterator it = values.iterator();

         Object obj;
         while (true) {
            if (!it.hasNext()) {
               obj = null;
               break;
            }

            Object item = it.next();
            M7DragonAttempt m7DragonAttempt = (M7DragonAttempt)item;
            obj = m7DragonAttempt.getEntityId();
            if (obj != null && ((Number)(obj)).intValue() == idx) {
               obj = item;
               break;
            }
         }

         obj = (M7DragonAttempt)obj;
         if ((M7DragonAttempt)obj != null) {
            M7DragonAttempt m7DragonAttempt2 = (M7DragonAttempt)obj;
            if (!Intrinsics.areEqual(m7DragonAttempt2.getLastHealth(), floatVal)) {
               m7DragonAttempt2.setLastHealth(floatVal);
               m7DragonAttempt2.setMaxHealth(Math.max(m7DragonAttempt2.getMaxHealth(), floatVal));
               this.transformCallback.invoke(m7DragonAttempt2.getColor().getLabel() + " entity=" + idx + " health=" + floatVal + " tick=" + longVal);
               if (floatVal == 0.0F) {
                  this.processTarget(m7DragonAttempt2, longVal, "health");
               }
            }
         }
      }
   }

   public final Long getPrimaryTimestamp() {
      return this.primaryTimestamp;
   }

   public final LinkedHashMap getPrimaryOrderedMap() {
      return this.primaryOrderedMap;
   }

   public M7DragonDeathTracker(Function1 transformCallback2) {
      this.transformCallback = transformCallback2;
      this.orderedMap = new LinkedHashMap();
      this.itemSet = new LinkedHashSet();
      this.primaryOrderedMap = new LinkedHashMap();
   }

   public final void registerREDEnum(M7DragonType m7DragonType, boolean flag) {
      if (!flag && this.itemSet.add(m7DragonType)) {
         this.transformCallback.invoke(m7DragonType.getLabel() + " statue destroyed (loaded chin is air)");
      }
   }

   public final List getItems() {
      Iterable values = this.orderedMap.values();
      Collection list = new ArrayList();

      for (Object item : values) {
         M7DragonAttempt m7DragonAttempt = (M7DragonAttempt)item;
         if (m7DragonAttempt.getState() == M7DragonLifecycleState.SPAWNING) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public final M7DragonAttempt getREDEnum(M7DragonType m7DragonType, int idx, long longVal, boolean flag) {
      if (!this.enabled) {
         return null;
      } else {
         M7DragonAttempt m7DragonAttempt = (M7DragonAttempt)this.orderedMap.get(m7DragonType);
         boolean matched;
         if (m7DragonAttempt != null) {
            Integer entityId = m7DragonAttempt.getEntityId();
            matched = entityId != null && entityId == idx;
         } else {
            matched = false;
         }

         if (matched) {
            M7DragonLifecycleState[] m7DragonLifecycleStates = new M7DragonLifecycleState[]{M7DragonLifecycleState.ALIVE, M7DragonLifecycleState.UNLOADED};
            if (SetsKt.setOf(m7DragonLifecycleStates).contains(m7DragonAttempt.getState())) {
               if (m7DragonAttempt.getState() == M7DragonLifecycleState.UNLOADED) {
                  this.transformCallback.invoke(m7DragonType.getLabel() + " entity=" + idx + " loaded again");
               }

               m7DragonAttempt.setState(M7DragonLifecycleState.ALIVE);
               m7DragonAttempt.setMissingSinceTick(null);
               return m7DragonAttempt;
            }
         }

         if (m7DragonAttempt == null || m7DragonAttempt.getState() != M7DragonLifecycleState.SPAWNING) {
            m7DragonAttempt = new M7DragonAttempt(m7DragonType, (m7DragonAttempt != null ? m7DragonAttempt.getAttemptNumber() : 0) + 1, longVal - (long)100, flag);
            this.orderedMap.put(m7DragonType, m7DragonAttempt);
            this.transformCallback.invoke(m7DragonType.getLabel() + " warning missing; recovered from entity=" + idx);
         }

         m7DragonAttempt.setEntityId(idx);
         m7DragonAttempt.setSpawnTick(longVal);
         m7DragonAttempt.setState(M7DragonLifecycleState.ALIVE);
         Function1 transformCallback2 = this.transformCallback;
         String label = m7DragonType.getLabel();
         boolean isHighSpawn = m7DragonAttempt.isHighSpawn();
         int attemptNumber = m7DragonAttempt.getAttemptNumber();
         transformCallback2.invoke(label + " attempt=" + attemptNumber + " alive entity=" + idx + " tick=" + longVal + " high=" + isHighSpawn);
         return m7DragonAttempt;
      }
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final LinkedHashMap getOrderedMap() {
      return this.orderedMap;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final boolean isPrimaryEnabled() {
      return this.primaryEnabled;
   }

   public final void processTimestamp(long longVal, String str) {
      if (!this.enabled && !this.primaryEnabled) {
         this.enabled = true;
         this.timestamp = longVal;
         this.transformCallback.invoke("P5 entered tick=" + longVal + " source=" + str);
      }
   }
}
