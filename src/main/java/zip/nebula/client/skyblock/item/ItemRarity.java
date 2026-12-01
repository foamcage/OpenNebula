package zip.nebula.client.skyblock.item;

import java.util.Locale;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

public enum ItemRarity {
   COMMON,
   UNCOMMON,
   RARE,
   EPIC,
   LEGENDARY,
   MYTHIC,
   DIVINE,
   SUPREME,
   SPECIAL,
   VERY_SPECIAL,
   ULTIMATE,
   UNKNOWN;

   public static final ItemRarity.CompanionHandler Companion = new ItemRarity.CompanionHandler(null);
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   public static final class CompanionHandler {
      public final ItemRarity resolveItemRarityForLabel(String str) {
         String text = str.toUpperCase(Locale.ROOT);
         switch (text.hashCode()) {
            case -2005755334:
               if (text.equals("MYTHIC")) {
                  return ItemRarity.MYTHIC;
               }
               break;
            case -1290482535:
               if (text.equals("SPECIAL")) {
                  return ItemRarity.SPECIAL;
               }
               break;
            case -1136734663:
               if (text.equals("SUPREME")) {
                  return ItemRarity.SUPREME;
               }
               break;
            case -979549103:
               if (text.equals("ULTIMATE")) {
                  return ItemRarity.ULTIMATE;
               }
               break;
            case 2134789:
               if (text.equals("EPIC")) {
                  return ItemRarity.EPIC;
               }
               break;
            case 2507938:
               if (text.equals("RARE")) {
                  return ItemRarity.RARE;
               }
               break;
            case 314315204:
               if (text.equals("UNCOMMON")) {
                  return ItemRarity.UNCOMMON;
               }
               break;
            case 705031963:
               if (text.equals("LEGENDARY")) {
                  return ItemRarity.LEGENDARY;
               }
               break;
            case 836564911:
               if (text.equals("VERY SPECIAL")) {
                  return ItemRarity.VERY_SPECIAL;
               }
               break;
            case 1993481707:
               if (text.equals("COMMON")) {
                  return ItemRarity.COMMON;
               }
               break;
            case 2016833967:
               if (text.equals("DIVINE")) {
                  return ItemRarity.DIVINE;
               }
         }

         return ItemRarity.UNKNOWN;
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }
   }
}
