package zip.nebula.client.skyblock.scoreboard;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SkillXpTracker {
   public static final SkillXpTracker INSTANCE = new SkillXpTracker();
   public static final SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
   public static final Regex MATCH_PATTERN = new Regex(".*\u00a73\\+(?<xp>[\\d.,]+) (?<skill>\\w+) \\((?<current>[\\d.,]+)/(?<needed>[\\d.,kKmMbB]+)\\).*");
   public static final Regex MATCH_PATTERN_PRIMARY = new Regex(".*\u00a73\\+(?<xp>[\\d.,]+) (?<skill>\\w+) \\((?<percentage>[\\d.,]+)%\\).*");
   public static final Regex MATCH_PATTERN_SECONDARY = new Regex(".*SKILL LEVEL UP (\\w+)\\s(?:[\\d]+|[IVXLCDM]+)\u279c([\\d]+|[IVXLCDM]+).*");
   public static final Regex MATCH_PATTERN_FALLBACK = new Regex(" (\\w+)(?: (\\d+))?: ([0-9.]+)%");
   public static final Regex MAX_PATTERN = new Regex(" (\\w+) (\\d+): MAX");
   public static final Regex MATCH_PATTERN_EXTRA = new Regex(" (\\w+)(?: (\\d+))?: ([0-9,.]+)/([\\d,.kKmMbB]+)");
   public static boolean enabled;
   public static int tickCounter;
   public static boolean ENABLED;
   public static boolean enabledPrimary;
   public static double distance;
   public static List items;
   public static final Map lookupMap = new LinkedHashMap();
   public static final Integer[] indexArray;

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      String str = NebulaRuntime.parseTextSecondary(inventoryOpened.getInventory().getText());
      if (!Objects.equals(str, "Your Skills")) {
         enabledPrimary = false;
      } else if (!enabledPrimary) {
         Integer[] intVals = new Integer[]{19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 33};
         Iterable iterable = CollectionsKt.listOf(intVals);

         for (Object item : iterable) {
            int idx = ((Number)item).intValue();
            INSTANCE.applyItemStack((ItemStack)inventoryOpened.getInventory().getLookupMap().get(idx));
         }

         enabledPrimary = true;
         if (ENABLED) {
            NebulaChatLogger.processTextAlternate("Skill Tracker", "Finished.");
            ENABLED = false;
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) SkillXpTracker::runCallback));
         }
      }
   }

   public static final Unit resolveSkillTracker() {
      NebulaChatLogger.processTextPrimary("Skill Tracker", "Failed to open /skills menu.");
      ENABLED = false;
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         activeMacro.unpause(MacroInterruptType.SKILL_CHECK);
      }

      return Unit.INSTANCE;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      enabled = false;
      tickCounter = 0;
      ENABLED = false;
   }

   public static final boolean isReady() {
      return MinecraftAccessor.getInstance().gui.screen() == null;
   }

   public static final Unit runCallback() {
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro == null) {
         return Unit.INSTANCE;
      } else {
         MacroBase macroBase = activeMacro;
         TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            ((kotlin.jvm.functions.Function0) SkillXpTracker::isReady),
            DurationKt.toDuration(3, DurationUnit.SECONDS),
            ((kotlin.jvm.functions.Function0) () -> SkillXpTracker.onContext(macroBase)),
            ((kotlin.jvm.functions.Function0) () -> SkillXpTracker.onContextPrimary(macroBase))
         );
         return Unit.INSTANCE;
      }
   }

   private void parseText(MatchResult match) {
      Object combatOption = SkillXpTracker.CombatOption.Companion.resolveCombatOptionForLabel(RegexExtensionsJDK8Kt.get(match.getGroups(), "skill").getValue());
      if (combatOption != null) {
         SkillXpTracker.CombatOption combatOption2 = ((SkillXpTracker.CombatOption) combatOption);
         Map map = snapshotStateMap;
         Object obj = map.get(combatOption2);
         if (obj == null) {
            Object dataHolder = new SkillXpTracker.DataHolder(combatOption2);
            map.put(combatOption2, ((SkillXpTracker.DataHolder) dataHolder));
            combatOption = ((dataHolder));
         } else {
            combatOption = obj;
         }

         Object dataHolder2 = (combatOption);
         Double parsedDouble = StringsKt.toDoubleOrNull(
            (RegexExtensionsJDK8Kt.get(match.getGroups(), "percentage").getValue()).replace(",", "")
         );
         if (parsedDouble != null) {
            double value = parsedDouble;
            Double parsedDouble2 = StringsKt.toDoubleOrNull(
               (RegexExtensionsJDK8Kt.get(match.getGroups(), "xp").getValue()).replace(",", "")
            );
            double value2 = parsedDouble2 != null ? parsedDouble2 : 0.0;
            if (!((SkillXpTracker.DataHolder) dataHolder2).isEnabled()) {
               Integer intVal = this.resolveIndexForCombatOption(combatOption2);
               if (intVal == null) {
                  this.applyCombatOption(combatOption2);
                  return;
               }

               ((SkillXpTracker.DataHolder) dataHolder2).applyCount(intVal);
               ((SkillXpTracker.DataHolder) dataHolder2).setEnabled(true);
               tickCounter = 0;
            }

            Integer[] intVals = indexArray;
            int idx = ((SkillXpTracker.DataHolder) dataHolder2).getCountPrimary() + 1;
            Integer intVal2;
            if ((0 <= idx) && (idx < intVals.length)) {
               intVal2 = intVals[idx];
            } else {
               intVal2 = ((Number)ArraysKt.last(indexArray)).intValue();
            }

            double value3 = (double)intVal2.intValue();
            this.applyDataHolder(((SkillXpTracker.DataHolder) dataHolder2), value3 * (value / 100.0), value2);
         }
      }
   }

   public final String resolveLabelForCombatOption(SkillXpTracker.CombatOption combatOption) {
      return combatOption.name() + " XP";
   }

   @Subscribe
   public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
      enabledPrimary = false;
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   public final void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
      String text = actionBarTitle.getText().getString();
      MatchResult match = MATCH_PATTERN.matchEntire(text);
      if (match != null) {
         MatchResult match2 = match;
         INSTANCE.parseTextPrimary(match2);
      } else {
         match = MATCH_PATTERN_PRIMARY.matchEntire(text);
         if (match != null) {
            MatchResult match3 = match;
            INSTANCE.parseText(match3);
         }
      }
   }

   private void applyCombatOption(SkillXpTracker.CombatOption combatOption) {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (!enabled && activeMacro != null && !activeMacro.isPaused() && activeMacro.shouldReturnBack() && !ENABLED) {
         int idx = tickCounter++;
         if (tickCounter >= 5 && MinecraftAccessor.getInstance().gui.screen() == null) {
            NebulaChatLogger.processTextPrimary("Skill Tracker", "Unable to find " + combatOption.name() + " skill level. Checking manually.");
            enabled = true;
            ENABLED = true;
            activeMacro.pause(MacroInterruptType.SKILL_CHECK);
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(MacroLifecycleManager.INSTANCE.hasState() ? 20 : 0, ((kotlin.jvm.functions.Function0) SkillXpTracker::runCallbackSecondary));
         }
      }
   }

   private void applyDataHolder(SkillXpTracker.DataHolder dataHolder, double doubleVal, double doubleVal2) {
      if (dataHolder.getUiStatePrimary() == 0.0) {
         dataHolder.setUiStatePrimary(doubleVal);
      } else {
         if (doubleVal > dataHolder.getUiStatePrimary()) {
            dataHolder.applyDistance(doubleVal - dataHolder.getUiStatePrimary());
            distance += doubleVal2;
         } else if (doubleVal < dataHolder.getUiStatePrimary()) {
            dataHolder.setUiStatePrimary(doubleVal);
         }
      }
   }

   private int resolveCountForLabel(String str) {
      int idx = 0;
      short mask = 0;
      String text = StringsKt.reversed(str.toUpperCase(Locale.ROOT)).toString();
      int index = 0;

      for (int i = text.length(); index < i; index++) {
         char ch = text.charAt(index);
         short mask2;
         switch (ch) {
            case 'C':
               mask2 = 100;
               break;
            case 'D':
               mask2 = 500;
               break;
            case 'I':
               mask2 = 1;
               break;
            case 'L':
               mask2 = 50;
               break;
            case 'M':
               mask2 = 1000;
               break;
            case 'V':
               mask2 = 5;
               break;
            case 'X':
               mask2 = 10;
               break;
            default:
               continue;
         }

         short mask3 = mask2;
         idx = mask3 < mask ? idx - mask3 : idx + mask3;
         mask = mask3;
      }

      return idx;
   }

   public static final Unit runCallbackPrimary() {
      return Unit.INSTANCE;
   }

   private int resolveCountForLabelPrimary(String str) {
      String text = str.replace(",", "").toLowerCase(Locale.ROOT);
      Character character = StringsKt.lastOrNull(text);
      byte sizeDp = 98;
      int idx;
      if (character != null && character == sizeDp) {
         idx = 1000000000;
      } else {
         sizeDp = 109;
         if (character != null && character == sizeDp) {
            idx = 1000000;
         } else {
            sizeDp = 107;
            idx = character != null && character == sizeDp ? 1000 : 1;
         }
      }

      int index = idx;
      String text2 = index == 1 ? text : StringsKt.dropLast(text, 1);
      Double parsedDouble = StringsKt.toDoubleOrNull(text2);
      return parsedDouble != null ? (int)(parsedDouble * (double)index) : 0;
   }

   public final Integer[] getIndexArray() {
      return indexArray;
   }

   private void parseTextPrimary(MatchResult match) {
      Object combatOption = SkillXpTracker.CombatOption.Companion.resolveCombatOptionForLabel(RegexExtensionsJDK8Kt.get(match.getGroups(), "skill").getValue());
      if (combatOption != null) {
         SkillXpTracker.CombatOption combatOption2 = ((SkillXpTracker.CombatOption) combatOption);
         Map map = snapshotStateMap;
         Object obj = map.get(combatOption2);
         if (obj == null) {
            Object dataHolder = new SkillXpTracker.DataHolder(combatOption2);
            map.put(combatOption2, ((SkillXpTracker.DataHolder) dataHolder));
            combatOption = ((dataHolder));
         } else {
            combatOption = obj;
         }

         Object dataHolder2 = (combatOption);
         int idx = this.resolveCountForLabelPrimary(RegexExtensionsJDK8Kt.get(match.getGroups(), "needed").getValue());
         Double parsedDouble = StringsKt.toDoubleOrNull(
            (RegexExtensionsJDK8Kt.get(match.getGroups(), "current").getValue()).replace(",", "")
         );
         if (parsedDouble != null) {
            double value = parsedDouble;
            Double parsedDouble2 = StringsKt.toDoubleOrNull(
               (RegexExtensionsJDK8Kt.get(match.getGroups(), "xp").getValue()).replace(",", "")
            );
            double value2 = parsedDouble2 != null ? parsedDouble2 : 0.0;
            if (!((SkillXpTracker.DataHolder) dataHolder2).isEnabled()) {
               ((SkillXpTracker.DataHolder) dataHolder2).applyCount(idx > 0 ? Math.max(0, ArraysKt.indexOf(indexArray, Integer.valueOf(idx)) - 1) : combatOption2.getCount());
               ((SkillXpTracker.DataHolder) dataHolder2).setEnabled(true);
            }

            this.applyDataHolder(((SkillXpTracker.DataHolder) dataHolder2), value, value2);
         }
      }
   }

   public static final boolean isReadyPrimary() {
      return MinecraftAccessor.getInstance().gui.screen() != null;
   }

   public final double getDistance() {
      double value = distance;
      distance = 0.0;
      return value;
   }

   private Integer resolveIndexForCombatOption(SkillXpTracker.CombatOption combatOption, List list) {
      boolean flag = false;

      for (String str : ((Iterable<java.lang.String>)(list))) {
         if (str.contains("Skills:")) {
            flag = true;
         } else if (flag) {
            MatchResult match = KotlinStringUtils.regexFind(MAX_PATTERN, str);
            if (match != null) {
               MatchResult match2 = StringsKt.equals((String)match.getGroupValues().get(1), combatOption.name(), true) ? match : null;
               if (match2 != null) {
                  return StringsKt.toIntOrNull((String)match2.getGroupValues().get(2));
               }
            }

            match = KotlinStringUtils.regexFind(MATCH_PATTERN_FALLBACK, str);
            if (match != null) {
               MatchResult match3 = StringsKt.equals((String)match.getGroupValues().get(1), combatOption.name(), true) ? match : null;
               if (match3 != null) {
                  return StringsKt.toIntOrNull((String)match3.getGroupValues().get(2));
               }
            }

            match = KotlinStringUtils.regexFind(MATCH_PATTERN_EXTRA, str);
            if (match != null) {
               MatchResult match4 = StringsKt.equals((String)match.getGroupValues().get(1), combatOption.name(), true) ? match : null;
               if (match4 != null) {
                  return StringsKt.toIntOrNull((String)match4.getGroupValues().get(2));
               }
            }
         }
      }

      return null;
   }

   public static final Unit onContext(MacroBase macroBase) {
      macroBase.unpause(MacroInterruptType.SKILL_CHECK);
      return Unit.INSTANCE;
   }

   static {
      Integer[] intVals = new Integer[]{
         0,
         50,
         125,
         200,
         300,
         500,
         750,
         1000,
         1500,
         2000,
         3500,
         5000,
         7500,
         10000,
         15000,
         20000,
         30000,
         50000,
         75000,
         100000,
         200000,
         300000,
         400000,
         500000,
         600000,
         700000,
         800000,
         900000,
         1000000,
         1100000,
         1200000,
         1300000,
         1400000,
         1500000,
         1600000,
         1700000,
         1800000,
         1900000,
         2000000,
         2100000,
         2200000,
         2300000,
         2400000,
         2500000,
         2600000,
         2750000,
         2900000,
         3100000,
         3400000,
         3700000,
         4000000,
         4300000,
         4600000,
         4900000,
         5200000,
         5500000,
         5800000,
         6100000,
         6400000,
         6700000,
         7000000
      };
      indexArray = intVals;
   }

   public static final Unit onContextPrimary(MacroBase macroBase) {
      macroBase.unpause(MacroInterruptType.SKILL_CHECK);
      return Unit.INSTANCE;
   }

   public static final Unit runCallbackSecondary() {
      if (!ENABLED) {
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.valueWithDefaults("/skills", false, 2, null);
         TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            ((kotlin.jvm.functions.Function0) SkillXpTracker::isReadyPrimary),
            DurationKt.toDuration(5, DurationUnit.SECONDS),
            ((kotlin.jvm.functions.Function0) SkillXpTracker::resolveSkillTracker),
            ((kotlin.jvm.functions.Function0) SkillXpTracker::runCallbackPrimary)
         );
         return Unit.INSTANCE;
      }
   }

   private void applyItemStack(ItemStack stack) {
      if (stack != null) {
         Object str = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
         String[] strs = new String[]{" "};
         List list = KotlinStdlib.splitStrings(((CharSequence) str), strs, false, 0, 6);
         SkillXpTracker.CombatOption combatOption = SkillXpTracker.CombatOption.Companion.resolveCombatOptionForLabel((String)list.get(0));
         if (combatOption != null) {
            SkillXpTracker.CombatOption combatOption2 = combatOption;
            Map map = snapshotStateMap;
            int idx = 0;
            Object obj = map.get(combatOption2);
            if (obj == null) {
               Object dataHolder = new SkillXpTracker.DataHolder(combatOption2);
               map.put(combatOption2, ((SkillXpTracker.DataHolder) dataHolder));
               str = ((dataHolder));
            } else {
               str = obj;
            }

            Object dataHolder2 = (str);
            idx = list.size() - 1;
            if ((0 <= idx) && (idx < list.size())) {
               str = list.get(idx);
            } else {
               str = "0";
            }

            String text = (String)str;
            Integer parsedInt = StringsKt.toIntOrNull(text);
            ((SkillXpTracker.DataHolder) dataHolder2).applyCount(parsedInt != null ? parsedInt : this.resolveCountForLabel(text));
            ((SkillXpTracker.DataHolder) dataHolder2).setEnabled(true);
            boolean flag = false;

            for (String text2 : ((Iterable<java.lang.String>)(SkyBlockItemUtils.resolveItems(stack)))) {
               String text3 = NebulaRuntime.parseTextSecondary(text2);
               if (!text3.contains("Max Skill level")
                  && !text3.contains("Progress to")) {
                  if (flag) {
                     SkillXpTracker.DataHolder dataHolder3 = ((SkillXpTracker.DataHolder) dataHolder2);
                     double value;
                     if (text3.contains("/")) {
                        CharSequence text4 = text3;
                        String[] strs2 = new String[]{"/"};
                        Double parsedDouble = StringsKt.toDoubleOrNull(
                           ((String)KotlinStdlib.splitStrings(text4, strs2, false, 0, 6).get(0)).replace(",", "")
                        );
                        value = parsedDouble != null ? parsedDouble : 0.0;
                     } else {
                        Double parsedDouble2 = StringsKt.toDoubleOrNull(text3.replace(",", ""));
                        double value2 = parsedDouble2 != null ? parsedDouble2 : 0.0;
                        Integer[] intVals = indexArray;
                        int count = combatOption2.getCount();
                        Integer intVal;
                        if ((0 <= count) && (count < intVals.length)) {
                           intVal = intVals[count];
                        } else {
                           double value3 = value2;
                           Integer intVal2 = 0;
                           dataHolder3 = ((SkillXpTracker.DataHolder) dataHolder2);
                           value2 = value3;
                           intVal = intVal2;
                        }

                        value = value2 - intVal.doubleValue();
                     }

                     dataHolder3.setUiStatePrimary(value);
                     break;
                  }
               } else {
                  flag = true;
               }
            }
         }
      }
   }

   private Integer resolveIndexForCombatOption(SkillXpTracker.CombatOption combatOption) {
      List strippedLines = TabListManager.INSTANCE.getStrippedLines();
      if (items != strippedLines) {
         items = strippedLines;
         lookupMap.clear();
      }

      if (lookupMap.containsKey(combatOption)) {
         return (Integer)lookupMap.get(combatOption);
      } else {
         Integer intVal = this.resolveIndexForCombatOption(combatOption, strippedLines);
         lookupMap.put(combatOption, intVal);
         return intVal;
      }
   }

   public final SnapshotStateMap getSnapshotStateMap() {
      return snapshotStateMap;
   }

   public final void resetState() {
      snapshotStateMap.clear();
      distance = 0.0;
      enabled = false;
      tickCounter = 0;
      ENABLED = false;
      enabledPrimary = false;
   }

   @Subscribe
   public final void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.SKILL_CHECK) {
         ENABLED = false;
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (str.startsWith("SKILL LEVEL UP")) {
         Object match = MATCH_PATTERN_SECONDARY.matchEntire(str);
         if (match != null) {
            MatchResult match2 = ((MatchResult) match);
            SkillXpTracker.CombatOption combatOption = SkillXpTracker.CombatOption.Companion.resolveCombatOptionForLabel((String)match2.getGroupValues().get(1));
            if (combatOption != null) {
               SkillXpTracker.CombatOption combatOption2 = combatOption;
               String text = (String)match2.getGroupValues().get(2);
               Map map = snapshotStateMap;
               Object obj = map.get(combatOption2);
               if (obj == null) {
                  Object dataHolder = new SkillXpTracker.DataHolder(combatOption2);
                  map.put(combatOption2, ((SkillXpTracker.DataHolder) dataHolder));
                  match = ((dataHolder));
               } else {
                  match = obj;
               }

               Object dataHolder2 = (match);
               Integer parsedInt = StringsKt.toIntOrNull(text);
               ((SkillXpTracker.DataHolder) dataHolder2).applyCount(parsedInt != null ? parsedInt : this.resolveCountForLabel(text));
               ((SkillXpTracker.DataHolder) dataHolder2).setEnabled(true);
               ((SkillXpTracker.DataHolder) dataHolder2).setUiStatePrimary(1.0);
            }
         }
      }
   }

   public static final class DataHolder {
      public final SkillXpTracker.CombatOption combatOption;
      public boolean enabled;
      public final MutableState uiState;
      public final MutableState uiStatePrimary;
      public static final int COUNT = 8;

      public final int getCount() {
         MacroStatsTracker.NamedEntry dataHolder = this.getDataHolder();
         return dataHolder != null ? MathKt.roundToInt(dataHolder.getDistancePrimary()) : 0;
      }

      public final double getDistance() {
         MacroStatsTracker.NamedEntry dataHolder = this.getDataHolder();
         return dataHolder != null ? dataHolder.getDistance() : 0.0;
      }

      private MacroStatsTracker.NamedEntry getDataHolder() {
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            MacroStatsTracker sessionStats = activeMacro.getSessionStats();
            if (sessionStats != null) {
               Map observableMap = sessionStats.getObservableMap();
               if (observableMap != null) {
                  return (MacroStatsTracker.NamedEntry)observableMap.get(SkillXpTracker.INSTANCE.resolveLabelForCombatOption(this.combatOption));
               }
            }
         }

         return null;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final void applyCount(int idx) {
         this.setUiState(idx);
      }

      public final double getUiStatePrimary() {
         androidx.compose.runtime.State uiStatePrimary2 = this.uiStatePrimary;
         return ((Number)uiStatePrimary2.getValue()).doubleValue();
      }

      private int getUiState() {
         androidx.compose.runtime.State uiState2 = this.uiState;
         return ((Number)uiState2.getValue()).intValue();
      }

      public final void setUiStatePrimary(double doubleVal) {
         MutableState uiStatePrimary2 = this.uiStatePrimary;
         Double value = doubleVal;
         uiStatePrimary2.setValue(value);
      }

      public final SkillXpTracker.CombatOption getCombatOption() {
         return this.combatOption;
      }

      private void setUiState(int idx) {
         MutableState uiState2 = this.uiState;
         Integer intVal = idx;
         uiState2.setValue(intVal);
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final String resolveMax() {
         double distancePrimary = this.getDistancePrimary();
         if (distancePrimary == -1.0) {
            return "MAX";
         } else {
            MacroStatsTracker.NamedEntry dataHolder = this.getDataHolder();
            if (dataHolder != null) {
               Duration duration = dataHolder.resolveCooldownDuration(distancePrimary);
               if (duration != null) {
                  String str = NebulaRuntime.resolveTextExtra(KotlinStdlib.durationUnbox(duration));
                  if (str != null) {
                     return str;
                  }
               }
            }

            return "N/A";
         }
      }

      public final int getCountPrimary() {
         return RangesKt.coerceIn(this.getUiState(), 0, this.combatOption.getCount());
      }

      public final void applyDistance(double doubleVal) {
         this.setUiStatePrimary(this.getUiStatePrimary() + doubleVal);
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            MacroStatsTracker sessionStats = activeMacro.getSessionStats();
            if (sessionStats != null) {
               MacroStatsTracker macroStatsTracker = sessionStats;
               if (macroStatsTracker.isState()) {
                  macroStatsTracker.getText(SkillXpTracker.INSTANCE.resolveLabelForCombatOption(this.combatOption)).applyDistance(doubleVal);
               }

               return;
            }
         }
      }

      public final double getDistancePrimary() {
         return this.getCountPrimary() >= this.combatOption.getCount()
            ? -1.0
            : (double)SkillXpTracker.INSTANCE.getIndexArray()[this.getCountPrimary() + 1].intValue() - this.getUiStatePrimary();
      }

      public DataHolder(SkillXpTracker.CombatOption combatOption2, int idx, boolean flag, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 2) != 0) {
            idx = 0;
         }

         if ((index & 4) != 0) {
            flag = false;
         }

         this(combatOption2, idx, flag);
      }

      public DataHolder(SkillXpTracker.CombatOption combatOption2, int idx, boolean enabled2) {
         super();
         this.combatOption = combatOption2;
         this.enabled = enabled2;
         this.uiState = ComposeStateUtils.mutableStateOf(idx);
         this.uiStatePrimary = ComposeStateUtils.mutableStateOf(0.0);
      }

      public final double getDistanceSecondary() {
         return this.getDistance();
      }

      public final String resolveMaxPrimary() {
         double distancePrimary = this.getDistancePrimary();
         String str = distancePrimary == -1.0 ? "MAX" : NebulaRuntime.formatText(this.getUiStatePrimary() / (this.getUiStatePrimary() + distancePrimary) * (double)100) + "%";
         return this.combatOption.name() + " " + this.getCountPrimary() + " (" + str + ")";
      }
   
      public DataHolder(SkillXpTracker.CombatOption combatOption2) {
         this(combatOption2, 0, false, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static enum CombatOption {
      Combat(60),
      Mining(60),
      Farming(60),
      Fishing(0, 1, null),
      Foraging(57),
      Enchanting(60),
      Alchemy(0, 1, null),
      Taming(60),
      Carpentry(0, 1, null),
      Runecrafting(25),
      Hunting(58),
      Social(25);

      public static final SkillXpTracker.CombatOption.CompanionHandler Companion = new SkillXpTracker.CombatOption.CompanionHandler(null);
      public final int count;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private CombatOption(int count2) {
         this.count = count2;
      }

      CombatOption(int idx, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 1) != 0) {
            idx = 50;
         }

         this(idx);
      }

      public final int getCount() {
         return this.count;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }


      public static final class CompanionHandler {
         public CompanionHandler(DefaultConstructorMarker defaultMarker) {
            this();
         }

         public CompanionHandler() {
         }

         public final SkillXpTracker.CombatOption resolveCombatOptionForLabel(String str) {
            Iterable entries = SkillXpTracker.CombatOption.getEntries();
            Iterator it = entries.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {
                  Object item = it.next();
                  SkillXpTracker.CombatOption combatOption = (SkillXpTracker.CombatOption)item;
                  if (!StringsKt.equals(combatOption.name(), str, true)) {
                     continue;
                  }

                  obj = item;
                  break;
               }

            return (SkillXpTracker.CombatOption)obj;
         }
      }
   }
}
