package zip.nebula.client.feature.visuals.hud;

import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public enum ChatChannelTab {
   All("All", CollectionsKt.emptyList()),
   Public(
      "Public",
      CollectionsKt.listOf(
         "(?:\\[\\d+] (?:[^\\w\\s\\[\\]]+ ){0,2}(?:\\[(?:VIP|MVP|YOUTUBE|STAFF|ADMIN|GM|MOD|HELPER|OWNER|PIG|INNIT|MOJANG|EVENTS)\\+{0,3}] )?|\\[(?:VIP|MVP|YOUTUBE|STAFF|ADMIN|GM|MOD|HELPER|OWNER|PIG|INNIT|MOJANG|EVENTS)\\+{0,3}] )\\w{1,16}(?: \\[[^\\]]+])?: "
      )
   ),
   Party("Party", CollectionsKt.listOf(new String[]{ "(?:Party|P|Party Finder) > ", "(?:\\[[^\\]]+] )?\\w{1,16} invited (?:\\[[^\\]]+] )?\\w{1,16} to the party!", "(?:\\[[^\\]]+] )?\\w{1,16} has invited you to join (?:their|(?:\\[[^\\]]+] )?\\w{1,16}'s) party!", "(?:\\[[^\\]]+] )?\\w{1,16} (?:joined|has left|has been removed from|has disbanded) the party", "(?:\\[[^\\]]+] )?\\w{1,16} has (?:promoted|demoted) (?:\\[[^\\]]+] )?\\w{1,16} to Party", "(?:\\[[^\\]]+] )?\\w{1,16} is now a Party Moderator", "(?:\\[[^\\]]+] )?\\w{1,16} has disconnected, they have \\d+ minutes to rejoin", "(?:\\[[^\\]]+] )?\\w{1,16} (?:enabled|disabled) (?:Private Game|All Invite)", "(?:. )?(?:\\[[^\\]]+] )?\\w{1,16} warped to your server", "The party (?:was|is|leader|invite)\\b", "Party (?:Members|Leader|Moderators)\\b", "You (?:left the party|have joined (?:\\[[^\\]]+] )?\\w{1,16}'s party|have been kicked from the party|are not (?:currently )?in a party)", "You (?:cannot|are not allowed to) invite", "You summoned (?:\\[[^\\]]+] )?\\w{1,16} to your server", "SkyBlock Party Warp", "This party is currently muted", "There are no offline players to remove" })),
   Guild("Guild", CollectionsKt.listOf(new String[]{ "(?:Guild|G|Officer) > ", "(?:\\[[^\\]]+] )?\\w{1,16} (?:joined|left) the guild!", "(?:\\[[^\\]]+] )?\\w{1,16} has invited you to join their guild", "(?:\\[[^\\]]+] )?\\w{1,16} was (?:kicked from the guild|promoted from|demoted from)", "You (?:left|have been kicked from) the guild", "Guild Name: " })),
   Coop("Co-op", CollectionsKt.listOf("Co-op > ")),
   Messages("Messages", CollectionsKt.listOf("(?:To|From) (?:\\[[^\\]]+] )?\\w{1,16}: "));

   public static final ChatChannelTab.CompanionHandler Companion = new ChatChannelTab.CompanionHandler(null);
   public final String label;
   public final Regex pattern;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final boolean canHandleChatMessageEntry(ChatMessageEntry chatMessageEntry) {
      return this == All || chatMessageEntry.getChatChannelTab() == this;
   }


   public static final Regex computePattern(ChatChannelTab chatChannelTab) {
      return chatChannelTab.pattern;
   }

   public final String getLabel() {
      return this.label;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   private ChatChannelTab(String label2, List list) {
      this.label = label2;
      this.pattern = list.isEmpty()
         ? null
         : new Regex(KotlinStdlib.joinToString(list, "|", "^(?:", ")", 0, null, null, 56), RegexOption.MULTILINE);
   }


   public static final class CompanionHandler {
      public final ChatChannelTab computeChatChannelTab(Component component) {
         Object str = ChatFormatting.stripFormatting(component.getString());
         if (str == null) {
            return ChatChannelTab.All;
         } else {
            String text = ((String) str);
            Iterable entries = ChatChannelTab.getEntries();
            Iterator it = entries.iterator();

            str = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  ChatChannelTab chatChannelTab = (ChatChannelTab)obj;
                  Regex regex = ChatChannelTab.computePattern(chatChannelTab);
                  if (!(regex != null) || (!regex.containsMatchIn(text))) {
                     continue;
                  }

                  str = obj;
                  break;
               }

            Object chatChannelTab2 = (str);
            if ((ChatChannelTab)(str) == null) {
               chatChannelTab2 = ChatChannelTab.All;
            }

            return ((ChatChannelTab) chatChannelTab2);
         }
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }
   }
}
