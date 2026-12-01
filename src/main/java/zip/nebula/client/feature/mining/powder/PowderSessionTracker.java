package zip.nebula.client.feature.mining.powder;

import androidx.compose.runtime.MutableState;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.PacketEvents.HelloPacketEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
public final class PowderSessionTracker {
   public static final PowderSessionTracker INSTANCE = new PowderSessionTracker();
   public static final Regex MITHRIL_GEMSTONE_PATTERN = new Regex("^(Mithril|Gemstone|Glacite): ([\\d,]+)$");
   public static final Regex MITHRIL_GEMSTONE_PATTERN_PRIMARY = new Regex("^(Mithril|Gemstone|Glacite): ([\\d,]+)");
   public static final EnumMap enumMap = new EnumMap(HotmPowderType.class);
   public static final EnumMap enumMapPrimary = new EnumMap(HotmPowderType.class);
   public static final EnumSet enumSet = EnumSet.noneOf(HotmPowderType.class);
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(null);

   private void setUiStatePrimary(HotmPowderType hotmPowderType) {
      MutableState state = uiStatePrimary;
      state.setValue(hotmPowderType);
   }

   @Subscribe
   public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
      if (tabListUpdateEvent.isState()) {
         this.updateState();
      }
   }

   private HotmPowderType getUiStatePrimary() {
      androidx.compose.runtime.State state = uiStatePrimary;
      return (HotmPowderType)state.getValue();
   }

   public final HotmPowderType getHotmPowderType() {
      HotmPowderType uiState2 = this.getUiState();
      if (uiState2 == null) {
         uiState2 = this.getUiStatePrimary();
         if (uiState2 == null) {
            uiState2 = HotmPowderType.MITHRIL;
         }
      }

      return uiState2;
   }

   private void updateState() {
      if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
         Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(strippedLines, 10));

         for (Object item : strippedLines) {
            String str = (String)item;
            list.add(StringsKt.trim(str).toString());
         }

         Map map = this.resolveLookupMapForItems((List)list, MITHRIL_GEMSTONE_PATTERN);
         Iterable secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(secondaryItems, 10));

         for (Object item2 : secondaryItems) {
            String text = (String)item2;
            list2.add(StringsKt.trim(NebulaRuntime.parseTextPrimary(text)).toString());
         }

         Map map2 = this.resolveLookupMapForItems((List)list2, MITHRIL_GEMSTONE_PATTERN_PRIMARY);
         HotmPowderType hotmPowderType = (HotmPowderType)CollectionsKt.firstOrNull(map2.keySet());
         if (hotmPowderType != this.getUiStatePrimary()) {
            this.setUiStatePrimary(hotmPowderType);
         }

         for (HotmPowderType hotmPowderType2 : ((Iterable<HotmPowderType>)(HotmPowderType.getEntries()))) {
            Long val = (Long)map.get(hotmPowderType2);
            if (val != null) {
               this.applyHotmPowderType(hotmPowderType2, val, PowderSessionTracker.TabOption.TAB);
            } else {
               Long val2 = (Long)map2.get(hotmPowderType2);
               if (val2 != null) {
                  long val3 = val2.longValue();
                  INSTANCE.applyHotmPowderType(hotmPowderType2, val3, PowderSessionTracker.TabOption.SCOREBOARD);
               }
            }
         }
      }
   }

   @Subscribe
   public final void onHelloPacketEvent(HelloPacketEvent helloPacketEvent) {
      this.resetState();
   }

   private void applyHotmPowderType(HotmPowderType hotmPowderType, long longVal, long longVal2, PowderSessionTracker.TabOption tabOption) {
      this.setUiState(hotmPowderType);
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      MacroStatsTracker macroStatsTracker = activeMacro != null ? activeMacro.getSessionStats() : null;
      boolean flag = (macroStatsTracker != null) && (macroStatsTracker.isState());
      long val = longVal2 - longVal;
      String label = hotmPowderType.getLabel();
      String str = flag ? "" : ", not counted";
      String text = label;
      long val2 = val;
      NebulaChatLogger.logText("Powder Tracker", "+" + val2 + " " + text + " from " + tabOption + " (" + longVal + " -> " + longVal2 + ")" + str);
      if (flag) {
         macroStatsTracker.getText(this.resolveLabelForHotmPowderType(hotmPowderType)).applyDistance((double)(longVal2 - longVal));
      }
   }

   private void resetState() {
      enumMap.clear();
      enumMapPrimary.clear();
      enumSet.clear();
      this.setUiState(null);
      this.setUiStatePrimary(null);
   }

   public final String resolveLabelForHotmPowderType(HotmPowderType hotmPowderType) {
      return hotmPowderType.getLabel() + " Powder";
   }

   static {
      ClientPlayConnectionEvents.DISCONNECT.register(((net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect) PowderSessionTracker::processClientPacketListener));
   }

   private void applyHotmPowderType(HotmPowderType hotmPowderType, long longVal, PowderSessionTracker.TabOption tabOption) {
      Long val = (Long)enumMap.get(hotmPowderType);
      if (enumMapPrimary.get(hotmPowderType) != tabOption) {
         NebulaChatLogger.logText("Powder Tracker", hotmPowderType.getLabel() + " read from " + tabOption + ", balance " + longVal);
      } else if (enumSet.contains(hotmPowderType) && val != null && longVal > val) {
         this.applyHotmPowderType(hotmPowderType, val, longVal, tabOption);
      }

      enumMap.put(hotmPowderType, longVal);
      enumMapPrimary.put(hotmPowderType, tabOption);
      enumSet.add(hotmPowderType);
   }

   private HotmPowderType getUiState() {
      androidx.compose.runtime.State state = uiState;
      return (HotmPowderType)state.getValue();
   }

   private void setUiState(HotmPowderType hotmPowderType) {
      MutableState state = uiState;
      state.setValue(hotmPowderType);
   }

   public static final void processClientPacketListener(ClientPacketListener clientPacketListener, Minecraft mc) {
      INSTANCE.resetState();
   }

   @Subscribe
   public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
      this.updateState();
   }

   private Map resolveLookupMapForItems(List list, Regex regex) {
      EnumMap enumMap2 = new EnumMap(HotmPowderType.class);

      label34:
      for (String str : ((Iterable<java.lang.String>)(list))) {
         MatchResult match = KotlinStringUtils.regexFind(regex, str);
         if (match != null) {
            MatchResult match2 = match;
            Iterable entries = HotmPowderType.getEntries();

            for (Object item : entries) {
               HotmPowderType hotmPowderType = (HotmPowderType)item;
               if (Objects.equals(hotmPowderType.getLabel(), match2.getGroupValues().get(1))) {
                  HotmPowderType hotmPowderType2 = (HotmPowderType)item;
                  Map map = enumMap2;
                  Long parsedLong = StringsKt.toLongOrNull(
                     ((String)match2.getGroupValues().get(2)).replace(",", "")
                  );
                  if (parsedLong != null) {
                     Long val = parsedLong;
                     map.put(hotmPowderType2, val);
                  }
                  continue label34;
               }
            }

            throw new NoSuchElementException("Collection contains no element matching the predicate.");
         }
      }

      return enumMap2;
   }

   public final Map getEnumMap() {
      return enumMap;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      enumSet.clear();
   }

   public static enum TabOption {
      TAB,
      SCOREBOARD;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
