package zip.nebula.client.feature.inventoryqol.presets;

import java.util.Iterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;

public final class StoragePageKey implements NamedStorageEntry, Comparable {
   public static final StoragePageKey.Companion COMPANION = new StoragePageKey.Companion(null);
   public final StorageContainerKind type;
   public final int number;
   public final String shortCode;
   public final String displayName;
   public final String command;
   public static final int COMPOSE_STABILITY = 0;

   public final String getShortCode() {
      return this.shortCode;
   }

   public int compareToPage(StoragePageKey storagePageKey2) {
      Function1[] callbacks = new Function1[]{((kotlin.jvm.functions.Function1) storagePageKey -> StoragePageKey.extractTypeOrdinal((StoragePageKey) storagePageKey)), ((kotlin.jvm.functions.Function1) storagePageKey -> StoragePageKey.extractPageNumber((StoragePageKey) storagePageKey))};
      return ComparisonsKt.compareValuesBy(this, storagePageKey2, callbacks);
   }




   public final String getDisplayName() {
      return this.displayName;
   }

   public StoragePageKey(StorageContainerKind type2, int number2) {
      this.type = type2;
      this.number = number2;
      this.shortCode = this.type.getLabelSecondary() + this.number;
      this.displayName = this.type.getLabel() + " " + this.number;
      this.command = this.type.getLabelPrimary() + " " + this.number;
   }

   static {
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof StoragePageKey)) {
         return false;
      } else {
         StoragePageKey storagePageKey = (StoragePageKey)other;
         return !(this.type != storagePageKey.type) && (this.number == storagePageKey.number);
      }
   }

   @Override
   public String toString() {
      return "PageKey(type=" + this.type + ", number=" + this.number + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.type.hashCode();
      return idx * 31 + Integer.hashCode(this.number);
   }

   @Override
   public int compareTo(Object obj) {
      return this.compareToPage((StoragePageKey)obj);
   }

   public static final Comparable extractTypeOrdinal(StoragePageKey storagePageKey) {
      return storagePageKey.type.ordinal();
   }

   public static final Comparable extractPageNumber(StoragePageKey storagePageKey) {
      return storagePageKey.number;
   }

   public final int getNumber() {
      return this.number;
   }

   public final StorageContainerKind getType() {
      return this.type;
   }

   @Override
   public String getDisplayTitle() {
      return this.command;
   }

   public static final class Companion {
      public final StoragePageKey parse(String str) {
         Iterable entries = StorageContainerKind.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               StorageContainerKind storageContainerKind = (StorageContainerKind)item;
               if (!str.startsWith(storageContainerKind.getLabelSecondary())) {
                  continue;
               }

               obj = (Integer)item;
               break;
            }

         obj = (StorageContainerKind)obj;
         if ((StorageContainerKind)obj == null) {
            return null;
         } else {
            StorageContainerKind storageContainerKind2 = (StorageContainerKind)obj;
            obj = StringsKt.toIntOrNull(StringsKt.removePrefix(str, storageContainerKind2.getLabelSecondary()));
            if (obj != null) {
               int idx = ((Number)(obj)).intValue();
               return new StoragePageKey(storageContainerKind2, idx);
            } else {
               return null;
            }
         }
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }
}
