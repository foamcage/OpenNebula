package zip.nebula.client.feature.qol.misc;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
public final class TileKey {
   public static final TileKey.Companion COMPANION = new TileKey.Companion(null);
   public final String item;
   public final int count;
   public final String name;
   public final String enchant;
   public List items;

   public TileKey(String item2, int count2, String name2, String enchant2) {
      this.item = item2;
      this.count = count2;
      this.name = name2;
      this.enchant = enchant2;
      this.items = CollectionsKt.emptyList();
   }

   public final int getCount() {
      return this.count;
   }

   public final String getName() {
      return this.name;
   }

   public final String getEnchant() {
      return this.enchant;
   }

   public final List getItems() {
      return this.items;
   }

   @Override
   public String toString() {
      String enchant2 = this.enchant;
      String name2 = this.name;
      int count2 = this.count;
      String item2 = this.item;
      return "TileKey(item=" + item2 + ", count=" + count2 + ", name=" + name2 + ", enchant=" + enchant2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.item.hashCode();
      idx = idx * 31 + Integer.hashCode(this.count);
      idx = idx * 31 + this.name.hashCode();
      return idx * 31 + (this.enchant == null ? 0 : this.enchant.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TileKey)) {
         return false;
      } else {
         TileKey tileKey = (TileKey)other;
         if (!Objects.equals(this.item, tileKey.item)) {
            return false;
         } else if (this.count != tileKey.count) {
            return false;
         } else {
            return (Objects.equals(this.name, tileKey.name)) && (Objects.equals(this.enchant, tileKey.enchant));
         }
      }
   }

   public static final void updateItems(TileKey tileKey, List list) {
      tileKey.items = list;
   }

   public static final class Companion {
      public Companion() {
      }

      public final TileKey resolveTileKey(ItemStack stack) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).toString();
         Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item2 : iterable) {
            String text = (String)item2;
            list.add(StringsKt.trim(NebulaRuntime.parseTextSecondary(text)).toString());
         }

         List list2 = (List)list;
         String text2 = Objects.equals(str, "Enchanted Book") ? (String)CollectionsKt.getOrNull(list2, 2) : null;
         TileKey tileKey = new TileKey(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath(), stack.getCount(), str, text2);
         TileKey.updateItems(tileKey, list2);
         return tileKey;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
