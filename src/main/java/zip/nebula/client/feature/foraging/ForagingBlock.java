package zip.nebula.client.feature.foraging;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.world.BlockStateRule;
import net.minecraft.world.level.block.state.BlockState;
public final class ForagingBlock implements BlockStateRule {
   public final String text;
   public final List items;
   public final Set blocks;
   public final List primaryItems;
   public final List secondaryItems;

   public final List getItems() {
      return this.items;
   }

   public final Set getBlocks() {
      return this.blocks;
   }

   @Override
   public boolean matchesState(BlockState blockState) {
      return this.blocks.contains(blockState.getBlock());
   }

   public final List getSecondaryItems() {
      return this.secondaryItems;
   }

   public ForagingBlock(String str, List list, Set set, List list2, List list3, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 8) != 0) {
         list2 = CollectionsKt.emptyList();
      }

      if ((idx & 16) != 0) {
         list3 = CollectionsKt.emptyList();
      }

      this(str, list, set, list2, list3);
   }

   public ForagingBlock(String text2, List items2, Set blocks2, List primaryItems2, List secondaryItems2) {
      super();
      this.text = text2;
      this.items = items2;
      this.blocks = blocks2;
      this.primaryItems = primaryItems2;
      this.secondaryItems = secondaryItems2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else {
         return (Objects.equals(this.getClass(), other != null ? other.getClass() : null)) && (Objects.equals(this.text, ((ForagingBlock)other).text));
      }
   }

   @Override
   public String toString() {
      return "ForagingBlock(name='" + this.text + "', blocks=" + this.blocks + ")";
   }

   @Override
   public int hashCode() {
      return this.text.hashCode();
   }

   public final String getText() {
      return this.text;
   }

   public final List getPrimaryItems() {
      return this.primaryItems;
   }

   public ForagingBlock(String str, java.util.List list, java.util.Set set, java.util.List list2) {
      this(str, list, set, list2, (java.util.List) null, 16, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ForagingBlock(String str, java.util.List list, java.util.Set set) {
      this(str, list, set, (java.util.List) null, (java.util.List) null, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
