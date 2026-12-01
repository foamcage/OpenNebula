package zip.nebula.client.feature.autonucleus.crystal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class CrystalPlacementTracker {
   public static final CrystalPlacementTracker INSTANCE = new CrystalPlacementTracker();
   public static final List items;
   public static final Regex PATTERN;
   public static final Regex ALT_PATTERN;
   public static final Regex MATCH_PATTERN = new Regex("(?:\u2726 You placed the|You have already placed the) (\\w+) Crystal!");
   public static final Regex ALT_MATCH_PATTERN = new Regex("You haven't placed the (\\w+) Crystal yet!");
   public static final HashMap entriesMap = new HashMap();
   public static final HashMap secondaryEntriesMap = new HashMap();
   public static boolean active;
   public static List entriesList = CollectionsKt.emptyList();
   public static boolean secondaryActive;

   public final boolean isSecondaryActive() {
      return secondaryActive;
   }

   public final List getEntriesList() {
      return entriesList;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      entriesMap.clear();
      secondaryEntriesMap.clear();
      active = false;
      entriesList = CollectionsKt.emptyList();
      secondaryActive = false;
   }

   public final List getItems() {
      return items;
   }

   public final CrystalAcquisitionState computeSecondaryEntries(String str) {
      Pair pair = (Pair)secondaryEntriesMap.get(str);
      if (pair != null && System.currentTimeMillis() - ((Number)pair.getSecond()).longValue() < 10000L) {
         return (CrystalAcquisitionState)pair.getFirst();
      } else {
         CrystalAcquisitionState crystalAcquisitionState = (CrystalAcquisitionState)entriesMap.get(str);
         if (crystalAcquisitionState == null) {
            crystalAcquisitionState = pair != null ? (CrystalAcquisitionState)pair.getFirst() : null;
            if (crystalAcquisitionState == null) {
               crystalAcquisitionState = CrystalAcquisitionState.NOT_FOUND;
            }
         }

         return crystalAcquisitionState;
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (str.startsWith("\u2726 CRYSTAL FOUND")) {
         active = true;
      } else {
         if (active) {
            MatchResult match = KotlinStringUtils.regexFind(ALT_PATTERN, str);
            if (match != null) {
               active = false;
               INSTANCE.extractAutoNucleus((String)match.getGroupValues().get(1), CrystalAcquisitionState.FOUND);
               return;
            }
         }

         MatchResult match2 = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
         if (match2 != null) {
            INSTANCE.extractAutoNucleus((String)match2.getGroupValues().get(1), CrystalAcquisitionState.PLACED);
         } else {
            match2 = KotlinStringUtils.regexFind(ALT_MATCH_PATTERN, str);
            if (match2 != null) {
               INSTANCE.extractAutoNucleus((String)match2.getGroupValues().get(1), CrystalAcquisitionState.FOUND);
            } else {
               if (Objects.equals(str, "CRYSTAL NUCLEUS LOOT BUNDLE")) {
                  Iterable iterable = items;

                  for (Object item : iterable) {
                     String text = (String)item;
                     INSTANCE.extractAutoNucleus(text, CrystalAcquisitionState.NOT_FOUND);
                  }
               }
            }
         }
      }
   }

   static {
      String[] strs = new String[]{"Amber", "Jade", "Amethyst", "Sapphire", "Topaz"};
      items = CollectionsKt.listOf(strs);
      PATTERN = new Regex(
         "("
            + KotlinStringUtils.joinToString(items, "|")
            + ")\\W*(Not Found|Not Placed|Placed|Found)",
         RegexOption.IGNORE_CASE
      );
      ALT_PATTERN = new Regex(
         "^(" + KotlinStringUtils.joinToString(items, "|") + ") Crystal$"
      );
   }

   @Subscribe
   public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
      if (tabListUpdateEvent.isState()) {
         List strippedLines = TabListManager.INSTANCE.getStrippedLines();
         int idx = 0;
         Iterator it = strippedLines.iterator();

         int index;
         index = -1;
         while (it.hasNext()) {

            Object obj = it.next();
            String str = (String)obj;
            if (Objects.equals(StringsKt.trim(str).toString(), "Crystals:")) {
               index = idx;
               break;
            }

            idx++;
         }

         int index2 = index;
         if (index2 != -1) {
            secondaryActive = true;
            Iterable iterable = CollectionsKt.drop(strippedLines, index2 + 1);
            ArrayList list = new ArrayList();

            for (Object item : iterable) {
               String text = (String)item;
               if (StringsKt.isBlank(text) || !text.startsWith(" ")) {
                  break;
               }

               list.add(item);
            }

            List list2 = list;
            if (!Objects.equals(list2, entriesList)) {
               entriesList = list2;
               NebulaChatLogger.logText(
                  "Auto Nucleus", "Crystals widget: " + KotlinStringUtils.joinToString(list2, " | ")
               );
            }

            for (String text2 : ((Iterable<java.lang.String>)(list2))) {
               MatchResult match = KotlinStringUtils.regexFind(PATTERN, text2);
               if (match != null) {
                  MatchResult match2 = match;
                  String text3 = (String)match2.getGroupValues().get(1);
                  String text4;
                  if (text3.length() > 0) {
                     StringBuilder sb = new StringBuilder();
                     char ch = text3.charAt(0);
                     StringBuilder stringBuilder = sb;
                     byte sizeDp = 0;
                     StringBuilder stringBuilder2 = stringBuilder.append(String.valueOf(ch).toUpperCase(Locale.ROOT));
                     sizeDp = 1;
                     text4 = stringBuilder2.append(text3.substring(sizeDp)).toString();
                  } else {
                     text4 = text3;
                  }

                  String text5 = text4;
                  String text6 = ((String)match2.getGroupValues().get(2)).toLowerCase(Locale.ROOT);
                  CrystalAcquisitionState crystalAcquisitionState = Objects.equals(text6, "placed")
                     ? CrystalAcquisitionState.PLACED
                     : (Objects.equals(text6, "not found") ? CrystalAcquisitionState.NOT_FOUND : CrystalAcquisitionState.FOUND);
                  if (entriesMap.put(text5, crystalAcquisitionState) != crystalAcquisitionState) {
                     NebulaChatLogger.logText("Auto Nucleus", text5 + " crystal: " + crystalAcquisitionState + " (tab)");
                  }
               }
            }
         }
      }
   }

   private void extractAutoNucleus(String str, CrystalAcquisitionState crystalAcquisitionState) {
      if (items.contains(str)) {
         NebulaChatLogger.logText("Auto Nucleus", str + " crystal: " + crystalAcquisitionState + " (chat)");
         secondaryEntriesMap.put(str, TuplesKt.to(crystalAcquisitionState, System.currentTimeMillis()));
      }
   }
}
