package zip.nebula.client.feature.inventoryqol.presets;

import java.util.Iterator;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
public final class PresetItemMatcher {
   public static final PresetItemMatcher.Companion COMPANION = new PresetItemMatcher.Companion(null);
   public final ItemIdentifierType matchMode;
   public final String matchValue;
   public final ItemStack previewStack;
   public static final int COMPOSE_STABILITY = 8;

   public final ItemIdentifierType getMatchMode() {
      return this.matchMode;
   }

   public final String getMatchValue() {
      return this.matchValue;
   }

   public final ItemStack getPreviewStack() {
      return this.previewStack;
   }

   public PresetItemMatcher(ItemIdentifierType matchMode2, String matchValue2, ItemStack previewStack2) {
      this.matchMode = matchMode2;
      this.matchValue = matchValue2;
      this.previewStack = previewStack2;
   }

   public final boolean matches(ItemStack stack) {
      if (!stack.isEmpty()) {
         if (switch (this.matchMode) {
            case UUID -> Objects.equals(SkyBlockItemUtils.resolveTextSecondary(stack), this.matchValue);
            case ID -> Objects.equals(SkyBlockItemUtils.resolveText(stack), this.matchValue);
            case NAME -> Objects.equals(COMPANION.extractCleanName(stack), this.matchValue);
            default -> throw new NoWhenBranchMatchedException();
         }) {
            return true;
         }
      }

      return false;
   }

   public static final class Companion {
      public Companion() {
      }

      public final PresetItemMatcher fromBestKey(ItemStack stack) {
         Iterator it = ItemIdentifierType.getEntries().iterator();

         PresetItemMatcher presetItemMatcher;
         presetItemMatcher = null;
         while (it.hasNext()) {
               ItemIdentifierType itemIdentifierType = (ItemIdentifierType)it.next();
               PresetItemMatcher presetItemMatcher2 = PresetItemMatcher.COMPANION.fromMode(stack, itemIdentifierType);
               if (presetItemMatcher2 == null) {
                  continue;
               }

               presetItemMatcher = presetItemMatcher2;
               break;
            }

         return presetItemMatcher;
      }

      public final PresetItemMatcher fromMode(ItemStack stack, ItemIdentifierType itemIdentifierType) {
         if (stack.isEmpty()) {
            return null;
         } else {
            String str = switch (itemIdentifierType) {
               case UUID -> SkyBlockItemUtils.resolveTextSecondary(stack);
               case ID -> SkyBlockItemUtils.resolveText(stack);
               case NAME -> this.extractCleanName(stack);
               default -> throw new NoWhenBranchMatchedException();
            };
            return str.length() == 0 ? null : new PresetItemMatcher(itemIdentifierType, str, stack.copyWithCount(1));
         }
      }

      public final String extractCleanName(ItemStack stack) {
         return StringsKt.trim(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).toString();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      
   }

   
}
