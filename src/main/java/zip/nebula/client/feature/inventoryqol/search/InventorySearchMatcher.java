package zip.nebula.client.feature.inventoryqol.search;

import androidx.compose.runtime.Composer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.text.StringsKt;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class InventorySearchMatcher {
   public static final InventorySearchMatcher INSTANCE = new InventorySearchMatcher();
   public static final WeakHashMap weakHashMap = new WeakHashMap();

   public final long resolveTimestampForComposer(Composer composer, int idx) {
      return ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer, 6), 0.6F);
   }

   private String resolveLabelForItemStack(ItemStack stack) {
      StringBuilder sb = new StringBuilder();
      StringBuilder stringBuilder = sb;
      sb.append(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()));
      ItemLore itemLore = (ItemLore)stack.get(DataComponents.LORE);
      if (itemLore != null) {
         List list = itemLore.lines();
         if (list != null) {
            Iterable iterable = list;

            for (Object item : iterable) {
               Component component = (Component)item;
               stringBuilder.append('\n').append(NebulaRuntime.parseTextSecondary(component.getString()));
            }
         }
      }

      stringBuilder.append('\n').append(KotlinStdlib.replaceChar(SkyBlockItemUtils.resolveText(stack), '_', ' ', false, 4));
      CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
      if (compoundTag != null) {
         Optional compound = compoundTag.getCompound("enchantments");
         if (compound != null) {
            CompoundTag orNull = (CompoundTag)OptionalsKt.getOrNull(compound);
            if (orNull != null) {
               Set keys = orNull.keySet();
               if (keys != null) {
                  Iterable iterable2 = keys;

                  for (Object item2 : iterable2) {
                     String str = (String)item2;
                     stringBuilder.append('\n').append(KotlinStdlib.replaceChar(str, '_', ' ', false, 4));
                  }
               }
            }
         }
      }

      return sb.toString().toLowerCase(Locale.ROOT);
   }

   public final boolean canHandleItemStack(ItemStack stack, String str) {
      if (str.length() == 0) {
         return true;
      } else if (stack.isEmpty()) {
         return false;
      } else {
         Map map = weakHashMap;
         Object obj = map.get(stack);
         Object item;
         if (obj == null) {
            String text = INSTANCE.resolveLabelForItemStack(stack);
            map.put(stack, text);
            item = text;
         } else {
            item = obj;
         }

         return KotlinStringUtils.contains((CharSequence)item, str, false);
      }
   }

   public final String transformLabel(String str) {
      return StringsKt.trim(str).toString().toLowerCase(Locale.ROOT);
   }

   static {
   }


}
