package zip.nebula.client.skyblock.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.HoverEvent.ShowText;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
public final class SacksChatTracker {
   public static final SacksChatTracker INSTANCE = new SacksChatTracker();
   public static final Regex MATCH_PATTERN = new Regex("^\\[Sacks].+\\(Last (\\d+)s\\.\\)$");
   public static final Regex PRIMARY_MATCH_PATTERN = new Regex("^([+-])(\\d[\\d,]*)\\s+(.+?)(?:\\s*\\(.*\\))?$");

   public final SacksChatTracker.Update resolveDisplayComponent(Component component) {
      MatchResult match = MATCH_PATTERN.matchEntire(NebulaRuntime.parseTextSecondary(component.getString()));
      if (match == null) {
         return null;
      } else {
         MatchResult match2 = match;
         Integer parsedInt = StringsKt.toIntOrNull((String)match2.getGroupValues().get(1));
         if (parsedInt == null) {
            return null;
         } else {
            int idx = parsedInt;
            Set set = new LinkedHashSet();
            processItemSet(set, component);
            Iterable iterable = set;
            Collection list = new ArrayList();

            for (Object item : iterable) {
               String str = (String)item;
               Iterable iterable2 = StringsKt.lines(str);
               Collection list2 = new ArrayList();

               for (Object item2 : iterable2) {
                  String text = (String)item2;
                  match = PRIMARY_MATCH_PATTERN.matchEntire(StringsKt.trim(text).toString());
                  SacksChatTracker.ItemDelta itemDelta;
                  if (match == null) {
                     itemDelta = null;
                  } else {
                     MatchResult match3 = match;
                     Integer parsedInt2 = StringsKt.toIntOrNull(
                        ((String)match3.getGroupValues().get(2)).replace(",", "")
                     );
                     if (parsedInt2 != null) {
                        int index = parsedInt2;
                        itemDelta = new SacksChatTracker.ItemDelta(
                           StringsKt.trim((String)match3.getGroupValues().get(3)).toString(),
                           Objects.equals(match3.getGroupValues().get(1), "+") ? index : -index
                        );
                     } else {
                        itemDelta = null;
                     }
                  }

                  if (itemDelta != null) {
                     SacksChatTracker.ItemDelta itemDelta2 = itemDelta;
                     list2.add(itemDelta2);
                  }
               }

               Iterable iterable3 = (List)list2;
               CollectionsKt.addAll(list, iterable3);
            }

            List list3 = (List)list;
            return new SacksChatTracker.Update(idx, list3);
         }
      }
   }

   private static final void processItemSet(Set set, Component component) {
      HoverEvent hoverEvent = component.getStyle().getHoverEvent();
      if (hoverEvent instanceof ShowText) {
         ShowText showText = (hoverEvent instanceof ShowText ? (ShowText)hoverEvent : null);
         Collection collection = set;
         collection.add(NebulaRuntime.parseTextSecondary(showText.value().getString()));
      }

      Iterable siblings = component.getSiblings();

      for (Object item : siblings) {
         Component component2 = (Component)item;
         processItemSet(set, component2);
      }
   }

   public static final class ItemDelta {
      public final String name;
      public final int amount;

      public final int getAmount() {
         return this.amount;
      }

      public ItemDelta(String name2, int amount2) {
         this.name = name2;
         this.amount = amount2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SacksChatTracker.ItemDelta)) {
            return false;
         } else {
            SacksChatTracker.ItemDelta itemDelta = (SacksChatTracker.ItemDelta)other;
            return (Objects.equals(this.name, itemDelta.name)) && (this.amount == itemDelta.amount);
         }
      }

      @Override
      public String toString() {
         return "ItemDelta(name=" + this.name + ", amount=" + this.amount + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         return idx * 31 + Integer.hashCode(this.amount);
      }

      public final String getName() {
         return this.name;
      }
   }

   public static final class Update {
      public final int seconds;
      public final List items;

      public Update(int seconds2, List items2) {
         this.seconds = seconds2;
         this.items = items2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SacksChatTracker.Update)) {
            return false;
         } else {
            SacksChatTracker.Update update = (SacksChatTracker.Update)other;
            return !(this.seconds != update.seconds) && (Objects.equals(this.items, update.items));
         }
      }

      @Override
      public String toString() {
         return "Update(seconds=" + this.seconds + ", items=" + this.items + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.seconds);
         return idx * 31 + this.items.hashCode();
      }

      public final List getItems() {
         return this.items;
      }
   }
}
