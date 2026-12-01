package zip.nebula.client.core;

import java.util.Collection;
import java.util.HashMap;
import java.util.Set;

public final class BehaviorTreeBlackboard extends HashMap {
   public static final int COUNT;
   public static String label;

   public static String getLabel() {
      return label;
   }

   public Object resolvePayloadForLabel(String str) {
      return super.remove(str);
   }

   public Object resolvePayloadForLabelPrimary(String str) {
      return super.get(str);
   }

   public Object resolvePayloadForLabel(String str, Object obj) {
      return super.getOrDefault(str, obj);
   }

   public static void setLabel(String str) {
      label = str;
   }

   public Set getItemSet() {
      return super.keySet();
   }

   public Collection getCollection() {
      return super.values();
   }

   static {
      if (getLabel() == null) {
         setLabel("ypakoc");
      }

      COUNT = 8;
   }

   @Override
   public final boolean remove(Object obj, Object obj2) {
      if (!(obj instanceof String)) {
         return false;
      } else {
         return !(obj2 == null) && (this.canHandleLabel((String)obj, obj2));
      }
   }

   @Override
   public final Object remove(Object obj) {
      return !(obj instanceof String) ? null : this.resolvePayloadForLabel((String)obj);
   }

   @Override
   public final int size() {
      return this.getCount();
   }

   @Override
   public final Object get(Object obj) {
      return !(obj instanceof String) ? null : this.resolvePayloadForLabelPrimary((String)obj);
   }

   @Override
   public final Collection values() {
      return this.getCollection();
   }

   @Override
   public final Set entrySet() {
      return this.getItemSetPrimary();
   }

   @Override
   public final Set keySet() {
      return this.getItemSet();
   }

   @Override
   public final boolean containsKey(Object obj) {
      return ((obj instanceof String)) && (this.canHandleLabel((String)obj));
   }

   @Override
   public final Object getOrDefault(Object obj, Object obj2) {
      return !(obj instanceof String) ? obj2 : this.resolvePayloadForLabel((String)obj, obj2);
   }

   public Set getItemSetPrimary() {
      return super.entrySet();
   }

   public int getCount() {
      return super.size();
   }

   public boolean canHandleLabel(String str, Object obj) {
      return super.remove(str, obj);
   }

   public boolean canHandleLabel(String str) {
      return super.containsKey(str);
   }
}
