package zip.nebula.client.core;

import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.feature.combat.weapons.CombatTarget;

public final class ActionLockRegistry {
   public static final ActionLockRegistry INSTANCE = new ActionLockRegistry();
   public static final LinkedHashMap registeredLocks = new LinkedHashMap();

   public final boolean isAnyLockActive() {
      return this.getActiveLockName() != null;
   }

   public final boolean isRotationBlocked() {
      Iterable values = registeredLocks.values();
      boolean flag;
      if (((Collection)values).isEmpty()) {
         flag = false;
      } else {
         Iterator it = values.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            ActionLockRegistry.LockEntry lockEntry = (ActionLockRegistry.LockEntry)obj;
            if ((Boolean)lockEntry.getBlocksRotationSupplier().invoke()) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public final String getActiveLockName() {
      Iterable entries = registeredLocks.entrySet();
      Iterator it = entries.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            Entry entry = (Entry)item;
            if (!(Boolean)((ActionLockRegistry.LockEntry)entry.getValue()).getActiveSupplier().invoke()) {
               continue;
            }

            obj = item;
            break;
         }

      return (Entry)obj != null ? (String)((Entry)obj).getKey() : null;
   }

   public final void register(String str, Function0 action, Function0 action2) {
      registeredLocks.put(str, new ActionLockRegistry.LockEntry(action, action2));
   }

   public static final class LockEntry {
      public final Function0 activeSupplier;
      public final Function0 blocksRotationSupplier;

      public final Function0 getBlocksRotationSupplier() {
         return this.blocksRotationSupplier;
      }

      public final Function0 getActiveSupplier() {
         return this.activeSupplier;
      }

      public LockEntry(Function0 activeSupplier2, Function0 blocksRotationSupplier2) {
         this.activeSupplier = activeSupplier2;
         this.blocksRotationSupplier = blocksRotationSupplier2;
      }
   }
}
