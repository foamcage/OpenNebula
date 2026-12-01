package zip.nebula.client.util.kotlin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.CollectionToArray;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.markers.KMutableIterator;
import kotlin.jvm.internal.markers.KMutableList;
import kotlin.jvm.internal.markers.KMutableListIterator;
import zip.nebula.client.util.math.CooldownTimer;
public final class CircularList implements List, KMutableList {
   public static final CircularList.Companion COMPANION = new CircularList.Companion(null);
   public final Object[] elements;
   public int currentSize;
   public int writeIndex;

   private void shiftRightFrom(int idx) {
      this.copyBufferRange(idx, idx + 1, this.size() - idx);
   }

   public Object removeAt(int idx) {
      this.checkElementIndex(idx);
      return this.removeAtUnchecked(idx);
   }

   private void copyBufferRange(int idx, int index, int offset) {
      System.arraycopy(this.elements, idx, this.elements, index, offset);
   }

   private Object removeAtUnchecked(int idx) {
      Object obj = this.get(idx);
      int index = this.size() - idx - 1;
      if (index > 0) {
         this.copyBufferRange(idx + 1, idx, index);
      }

      this.elements[this.size() - 1] = null;
      int count = this.size();
      this.currentSize = count + -1;
      return obj;
   }

   public static final boolean testPredicateBridge(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   private void writeAtAndAdvance(int idx, Object obj) {
      this.elements[idx] = obj;
      this.writeIndex = (this.writeIndex + 1) % this.elements.length;
      if (this.size() < this.elements.length) {
         int count = this.size();
         this.currentSize = count + 1;
      }
   }

   public int getCurrentSize() {
      return this.currentSize;
   }

   public static final boolean retainPredicate(Collection collection, BooleanRef booleanRef, Object obj) {
      boolean flag = collection.contains(obj);
      booleanRef.element = booleanRef.element || flag;
      return !flag;
   }

   private void checkElementIndex(int idx) {
      if (this.isEmpty() || idx < 0 || idx >= this.size()) {
         throw new IndexOutOfBoundsException(String.valueOf(idx));
      }
   }

   public CircularList(Object[] elements2, boolean flag) {
      this.elements = elements2;
      this.currentSize = flag ? this.elements.length : 0;
   }

   public CircularList(int idx, Object obj) {
      int index = 0;

      Object[] objs;
      for (objs = new Object[idx]; index < idx; index++) {
         objs[index] = obj;
      }

      this(objs, true);
   }

   public CircularList(int idx) {
      this(new Object[idx], false);
   }

   @Override
   public final Object remove(int idx) {
      return this.removeAt(idx);
   }

   @Override
   public boolean remove(Object obj) {
      byte sizeDp = 0;
      int count = this.size();
      if (sizeDp < count) {
         if (Objects.equals(this.elements[sizeDp], obj)) {
            this.removeAtUnchecked(sizeDp);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public final int size() {
      return this.getCurrentSize();
   }

   @Override
   public Object get(int idx) {
      this.checkElementIndex(idx);
      return this.elements[idx];
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder();
      int idx = this.size() - 1;
      sb.append('[');
      int index = 0;
      for (; index <= idx; index++) {
            sb.append(this.elements[index]);
            if (index != idx) {
               sb.append(", ");
            }

                  }

      sb.append(']');
      return sb.toString();
   }

   @Override
   public int indexOf(Object obj) {
      int idx = 0;

      for (int i = this.size(); idx < i; idx++) {
         if (Objects.equals(this.elements[idx], obj)) {
            return idx;
         }
      }

      return -1;
   }

   @Override
   public void clear() {
      this.currentSize = 0;
      this.writeIndex = 0;
   }

   @Override
   public int lastIndexOf(Object obj) {

      for (int i = this.size() - 1; -1 < i; i--) {
         if (Objects.equals(this.elements[i], obj)) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public boolean isEmpty() {
      return this.size() == 0;
   }

   @Override
   public void add(int idx, Object obj) {
      this.checkInsertIndex(idx);
      if (this.size() < this.elements.length) {
         if (idx == 0) {
            if (this.isEmpty()) {
               this.add(obj);
            } else {
               this.shiftRightFrom(idx);
               this.writeAtAndAdvance(idx, obj);
            }
         } else if (idx == this.size()) {
            this.writeAtAndAdvance(idx, obj);
         } else {
            this.shiftRightFrom(idx);
            this.writeAtAndAdvance(idx, obj);
         }
      } else {
         if (idx > 0) {
            this.copyBufferRange(0, 1, idx - 1);
         }

         int index = this.size() - 1;
         int index2 = index - idx;
         if (index2 > 0) {
            this.elements[0] = this.elements[index];
            this.copyBufferRange(idx, idx + 1, index2);
         }

         this.elements[idx] = obj;
      }
   }

   @Override
   public boolean add(Object obj) {
      this.writeAtAndAdvance(this.writeIndex, obj);
      return true;
   }

   @Override
   public List subList(int idx, int index) {
      this.checkElementIndex(idx);
      this.checkElementIndex(index);
      ArrayList list = new ArrayList(index - idx);
      ArrayList list2 = list;

      for (int i = idx; i < index; i++) {
         list2.add(this.elements[i]);
      }

      return list;
   }

   @Override
   public Object[] toArray() {
      return CollectionToArray.toArray(this);
   }

   @Override
   public Object[] toArray(Object[] objs) {
      return CollectionToArray.toArray(this, objs);
   }

   @Override
   public Iterator iterator() {
      return new CircularList.CircularIterator(this);
   }

   @Override
   public boolean contains(Object obj) {
      return ArraysKt.contains(this.elements, obj);
   }

   @Override
   public boolean addAll(int idx, Collection collection) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean addAll(Collection collection) {
      for (Object item : collection) {
         this.add(item);
      }

      return true;
   }

   @Override
   public Object set(int idx, Object obj) {
      this.checkElementIndex(idx);
      Object item = this.elements[idx];
      this.elements[idx] = obj;
      return item;
   }

   @Override
   public boolean removeAll(Collection collection) {
      boolean flag = false;

      for (Object item : collection) {
         flag = this.remove(item) || flag;
      }

      return flag;
   }

   @Override
   public boolean retainAll(Collection collection) {
      BooleanRef booleanRef = new BooleanRef();
      final kotlin.jvm.functions.Function1 captured1 = obj -> CircularList.retainPredicate(collection, booleanRef, obj);
      this.removeIf(((java.util.function.Predicate) arg -> CircularList.testPredicateBridge(captured1, arg)));
      return booleanRef.element;
   }

   @Override
   public ListIterator listIterator(int idx) {
      return new CircularList.CircularListIterator(idx, this);
   }

   @Override
   public ListIterator listIterator() {
      return this.listIterator(0);
   }

   @Override
   public boolean containsAll(Collection collection) {
      Iterable iterable = collection;
      Object[] elements2 = this.elements;
      boolean flag;
      if (((Collection)iterable).isEmpty()) {
         flag = true;
      } else {
         Iterator it = iterable.iterator();

         flag = true;
         while (it.hasNext()) {

            Object obj = it.next();
            if (!ArraysKt.contains(elements2, obj)) {
               flag = false;
               break;
            }
         }
      }

      return flag;
   }

   private void checkInsertIndex(int idx) {
      if (idx >= this.elements.length || idx > this.size()) {
         throw new IndexOutOfBoundsException(String.valueOf(idx));
      }
   }

   public static final class CircularIterator implements Iterator, KMutableIterator {
      public int cursor;
      public final CircularList this$0;

      public CircularIterator(CircularList this0) {
         this.this$0 = this0;
      }

      @Override
      public void remove() {
         CircularList this0 = this.this$0;
         int cursor2 = this.cursor;
         this.cursor = cursor2 + -1;
         this0.remove(cursor2 - 1);
      }

      @Override
      public boolean hasNext() {
         int count = this.this$0.size();
         int cursor2 = this.cursor;
         return (0 <= cursor2) && (cursor2 < count);
      }

      @Override
      public Object next() {
         if (this.cursor >= this.this$0.size()) {
            throw new NoSuchElementException("Index: " + this.cursor);
         } else {
            CircularList this0 = this.this$0;
            int idx = this.cursor++;
            return this0.get(idx);
         }
      }
   }

   public static final class CircularListIterator implements ListIterator, KMutableListIterator {
      public int cursor;
      public final int initialIndex;
      public final CircularList this$0;

      public CircularListIterator(int initialIndex2, CircularList this0) {
         this.initialIndex = initialIndex2;
         this.this$0 = this0;
         this.cursor = initialIndex2;
      }

      @Override
      public boolean hasPrevious() {
         int count = this.this$0.size();
         int cursor2 = this.cursor;
         return (0 <= cursor2) && (cursor2 < count);
      }

      @Override
      public boolean hasNext() {
         int count = this.this$0.size();
         int cursor2 = this.cursor;
         return (0 <= cursor2) && (cursor2 < count);
      }

      @Override
      public int previousIndex() {
         return this.cursor;
      }

      @Override
      public int nextIndex() {
         return this.cursor;
      }

      @Override
      public Object previous() {
         int count = this.this$0.size();
         int cursor2 = this.cursor;
         if (!(0 <= cursor2) || (cursor2 >= count)) {
            throw new NoSuchElementException("Index: " + this.cursor);
         } else {
            CircularList this0 = this.this$0;
            count = this.cursor;
            this.cursor = count + -1;
            return this0.get(count);
         }
      }

      @Override
      public Object next() {
         int count = this.this$0.size();
         int cursor2 = this.cursor;
         if (!(0 <= cursor2) || (cursor2 >= count)) {
            throw new NoSuchElementException("Index: " + this.cursor);
         } else {
            CircularList this0 = this.this$0;
            count = this.cursor++;
            return this0.get(count);
         }
      }

      @Override
      public void add(Object obj) {
         this.this$0.add(this.cursor, obj);
      }

      @Override
      public void remove() {
         CircularList this0 = this.this$0;
         int cursor2 = this.cursor;
         this.cursor = cursor2 + -1;
         this0.remove(cursor2 - 1);
      }

      @Override
      public void set(Object obj) {
         this.this$0.set(this.initialIndex, obj);
      }
   }

   public static final class Companion {
      public final float averageOfFloats(Iterable iterable) {
         float amount = 0.0F;
         int idx = 0;
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            float amount2 = ((Number)it.next()).floatValue();
            amount += amount2;
            if (++idx < 0) {
               throw new ArithmeticException("Count overflow has happened.");
            }
         }

         return idx == 0 ? Float.NaN : amount / (float)idx;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }
}
