package zip.nebula.client.skyblock.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchGroup;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.mixins.world.MixinCustomData;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.network.chat.FormattedText;
public final class SkyBlockItemUtils {
   public static final Regex PATTERN;
   public static final Regex ALT_PATTERN;
   public static final Map entries;
   public static final List items;
   public static final Regex SECONDARY_PATTERN;
   public static String text;

   private static final double resolveAmount() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return 0.0;
      } else {
         LocalPlayer player2 = player;
         Iterable intRange = new IntRange(36, 39);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
         Iterator it = intRange.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            list.add(player2.getInventory().getItem(idx));
         }

         intRange = (List)list;
         list = new ArrayList();

         for (Object item : intRange) {
            ItemStack stack = (ItemStack)item;
            if (!stack.isEmpty() && resolveText(stack).contains("CRIMSON")) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         if (list2.size() < 2) {
            return 0.0;
         } else {
            Iterable iterable = list2;
            boolean matched;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched = false;
            } else {
               Iterator it2 = iterable.iterator();

               matched = false;
               while (it2.hasNext()) {

                  Object obj = it2.next();
                  ItemStack stack2 = (ItemStack)obj;
                  Iterable iterable2 = items;
                  boolean matched2;
                  if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                     matched2 = true;
                  } else {
                     Iterator it3 = iterable2.iterator();

                     matched2 = true;
                     while (it3.hasNext()) {

                        Object item2 = it3.next();
                        String str = (String)item2;
                        if (resolveText(stack2).startsWith(str)) {
                           matched2 = false;
                           break;
                        }
                     }
                  }

                  if (matched2) {
                     matched = true;
                     break;
                  }
               }
            }

            boolean matched3 = matched;
            return (matched3 ? 0.05 : 0.1) * (double)ActionBarStatsParser.INSTANCE.getCheckedCount();
         }
      }
   }

   public static final Optional resolveOptional(StringBuilder stringBuilder, Style style, String str) {
      if (!style.isObfuscated()) {
         stringBuilder.append(str);
      }

      return Optional.empty();
   }

   public static final List resolveItems(ItemStack stack) {
      List list;
      label31: {
         ItemLore itemLore = (ItemLore)stack.get(DataComponents.LORE);
         if (itemLore != null) {
            list = itemLore.lines();
            if (list != null) {
               Iterable iterable = list;
               Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

               for (Object item : iterable) {
                  Component component = (Component)item;
                  list2.add(component.getString());
               }

               list = (List)list2;
               break label31;
            }
         }

         list = null;
      }

      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      return list;
   }

   public static String getText() {
      return text;
   }

   public static final ItemRarity resolveCommon(ItemStack stack) {
      ItemLore itemLore = (ItemLore)stack.get(DataComponents.LORE);
      if (itemLore != null) {
         List list = itemLore.lines();
         if (list != null) {
            List list2 = list;

            for (Component component : ((Iterable<Component>)(CollectionsKt.asReversedMutable(list2)))) {
               StringBuilder sb = new StringBuilder();
               component.visit(new FormattedText.StyledContentConsumer() {
         @Override
         public java.util.Optional accept(Style style, java.lang.String str) {
            try {
               return SkyBlockItemUtils.resolveOptional(sb, style, str);
            } catch (Throwable _t) {
               throw KotlinResultUtils.sneakyThrow(_t);
            }
         }
      }, Style.EMPTY);
               MatchResult match = KotlinStringUtils.regexFind(ALT_PATTERN, StringsKt.trim(NebulaRuntime.parseTextSecondary(sb.toString())).toString());
               if (match != null) {
                  ItemRarity.CompanionHandler Companion = ItemRarity.Companion;
                  MatchGroup matchGroup = RegexExtensionsJDK8Kt.get(match.getGroups(), "rarity");
                  if (matchGroup != null) {
                     String value = matchGroup.getValue();
                     if (value != null) {
                        return Companion.resolveItemRarityForLabel(value);
                     }
                  }

                  return Companion.resolveItemRarityForLabel("");
               }
            }

            return ItemRarity.UNKNOWN;
         }
      }

      return ItemRarity.UNKNOWN;
   }

   public static final int resolveCount(ItemStack stack) {
      Iterator it = resolveItems(stack).iterator();

      Integer intVal;
      while (true) {
         if (!it.hasNext()) {
            intVal = null;
            break;
         }

         label32: {
            String str = (String)it.next();
            MatchResult match = PATTERN.matchEntire(StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString());
            if (match != null) {
               List groups = match.getGroupValues();
               if (groups != null) {
                  String text2 = (String)groups.get(1);
                  if (text2 != null) {
                     intVal = StringsKt.toIntOrNull(text2);
                     break label32;
                  }
               }
            }

            intVal = null;
         }

         Integer intVal2 = intVal;
         if (intVal2 != null) {
            intVal = intVal2;
            break;
         }
      }

      return intVal != null ? intVal : 0;
   }

   public static final Integer resolveCount(ItemStack stack, boolean flag) {
      Iterable iterable = resolveItems(stack);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         String str = (String)item;
         list.add(NebulaRuntime.parseTextSecondary(str));
      }

      iterable = (List)list;
      list = new ArrayList();

      for (Object item2 : iterable) {
         String text2 = (String)item2;
         if (text2.startsWith("Mana Cost: ")) {
            list.add(item2);
         }
      }

      iterable = (List)list;
      list = new ArrayList();

      for (Object item3 : iterable) {
         String text3 = (String)item3;
         Integer parsedInt = StringsKt.toIntOrNull(
            StringsKt.trim((StringsKt.removePrefix(text3, "Mana Cost: ")).replace("\ue003", "")).toString()
         );
         if (parsedInt != null) {
            Integer intVal = parsedInt;
            list.add(intVal);
         }
      }

      List list2 = (List)list;
      return flag ? (Integer)CollectionsKt.firstOrNull(list2) : (Integer)CollectionsKt.lastOrNull(list2);
   }

   public static Integer applyWithDefaults(ItemStack stack, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      return resolveCount(stack, flag);
   }

   public static final int findCount(ItemStack stack) {
      Iterator it = resolveItems(stack).iterator();

      Integer intVal;
      while (true) {
         if (!it.hasNext()) {
            intVal = null;
            break;
         }

         label39: {
            String str = (String)it.next();
            MatchResult match = KotlinStringUtils.regexFind(SECONDARY_PATTERN, NebulaRuntime.parseTextSecondary(str));
            if (match != null) {
               List groups = match.getGroupValues();
               if (groups != null) {
                  String orNull = (String)CollectionsKt.getOrNull(groups, 1);
                  if (orNull != null) {
                     intVal = StringsKt.toIntOrNull(orNull);
                     break label39;
                  }
               }
            }

            intVal = null;
         }

         Integer intVal2 = intVal;
         if (intVal2 != null) {
            intVal = intVal2;
            break;
         }
      }

      Integer intVal3 = intVal;
      if (intVal3 != null) {
         int idx = intVal3.intValue();
         return idx;
      } else {
         CompoundTag compoundTag = resolveCompoundTag(stack);
         return 8 + (compoundTag != null ? compoundTag.getIntOr("tuned_transmission", 0) : 0);
      }
   }

   public static void setText(String str) {
      text = str;
   }

   public static final DyeColor resolveDyeColor(ItemStack stack) {
      return (DyeColor)stack.get(DataComponents.DYE);
   }

   public static final CompoundTag resolveCompoundTag(ItemStack stack) {
      MixinCustomData mixinCustomData = (MixinCustomData)(Object)(stack.get(DataComponents.CUSTOM_DATA));
      return mixinCustomData != null ? mixinCustomData.getTag() : null;
   }

   public static final String resolveText(ItemStack stack) {
      CompoundTag compoundTag = resolveCompoundTag(stack);
      if (compoundTag != null) {
         Optional text2 = compoundTag.getString("id");
         if (text2 != null) {
            String orNull = (String)OptionalsKt.getOrNull(text2);
            if (orNull != null) {
               return orNull;
            }
         }
      }

      return "";
   }

   public static final String resolveTextSecondary(ItemStack stack) {
      CompoundTag compoundTag = resolveCompoundTag(stack);
      if (compoundTag != null) {
         Optional text2 = compoundTag.getString("uuid");
         if (text2 != null) {
            String orNull = (String)OptionalsKt.getOrNull(text2);
            if (orNull != null) {
               return orNull;
            }
         }
      }

      return "";
   }

   public static final CharSequence resolveTextAlt(ItemRarity itemRarity) {
      return itemRarity.name().replace("_", " ");
   }

   static {
      if (getText() != null) {
         setText("Iakmc");
      }

      PATTERN = new Regex("Breaking Power (\\d+)");
      Function1 callback = itemRarity -> SkyBlockItemUtils.resolveTextAlt((ItemRarity) itemRarity);
      String str = "^(?:Rarity: )?(?:SHINY )?(?<rarity>"
         + KotlinReflectBridge.ArraysKt_joinToString$default_2(ItemRarity.values(), "|", null, null, 0, null, callback, 30, null)
         + ") ?(?:DUNGEON )?(?<itemCategory>[^\\(]*)?(?: \\(ID \\w\\d+\\))?$";
      ALT_PATTERN = new Regex(str);
      Pair[] pairs = new Pair[]{
         TuplesKt.to("BONE_REAVER", 0.5),
         TuplesKt.to("FELTHORN_REAPER", 1.0),
         TuplesKt.to("STARRED_FELTHORN_REAPER", 1.5),
         TuplesKt.to("GIANTS_SWORD", 1.0),
         TuplesKt.to("DARK_CLAYMORE", 2.0)
      };
      entries = MapsKt.mapOf(pairs);
      String[] strs = new String[]{"HOT_", "BURNING_", "FIERY_", "INFERNAL_"};
      items = CollectionsKt.listOf(strs);
      SECONDARY_PATTERN = new Regex("Teleport\\s+(\\d+)\\s+blocks");
   }

   public static final double resolveEntries(ItemStack stack) {
      Double value = (Double)entries.get(resolveText(stack));
      double value2 = 3.0 + (value != null ? value : 0.0) + resolveAmount();
      return Math.floor(value2 * 10.0 + 1.0E-6) / 10.0;
   }

   public static final Map resolveEntriesSecondary(ItemStack stack) {
      CompoundTag compoundTag = resolveCompoundTag(stack);
      if (compoundTag != null) {
         CompoundTag compoundTag2 = compoundTag.contains("enchantments") ? compoundTag : null;
         if (compoundTag2 != null) {
            Iterable entries2 = ((CompoundTag)compoundTag2.getCompound("enchantments").get()).entrySet();
            int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries2, 10)), 16);
            Map map = new LinkedHashMap(idx);

            for (Object item : entries2) {
               Entry entry = (Entry)item;
               Pair pair = TuplesKt.to(entry.getKey(), ((Tag)entry.getValue()).asInt().get());
               map.put(pair.getFirst(), pair.getSecond());
            }

            return map;
         }
      }

      return null;
   }
}
