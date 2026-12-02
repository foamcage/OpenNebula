package zip.nebula.client.feature.foraging;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BeaconTunerSolver {
   public static final BeaconTunerSolver INSTANCE;
   public static final long TIMESTAMP;
   public static final long TIMESTAMP_PRIMARY;
   public static final Regex PATTERN;
   public static final List items;
   public static final List itemsPrimary;
   public static final List itemsSecondary;
   public static boolean enabled;
   public static BeaconTunerSolver.FunctionHolder functionHolder;
   public static int count;
   public static List itemsFallback;
   public static final ArrayDeque queue;
   public static final ArrayDeque queuePrimary;
   public static long timestamp;
   public static BeaconTunerSolver.EnchantedEntryHolderPrimary enchantedEntryHolderPrimary;
   public static final CooldownTimer context;
   public static String tuneFrequency;
   public static final CooldownTimer contextPrimary;
   public static boolean enabledPrimary;
   public static int tickCounter;
   public static final HashMap cacheMap;
   public static final HashMap cacheMapPrimary;
   public static int countPrimary;

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (enabled) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null && MinecraftAccessor.getInstance().gui.screen() != null && player.containerMenu.containerId == count) {
            this.applyEnabled(true);
            long totalServerTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
            this.applyTimestampPrimary(totalServerTicks);

            for (BeaconTunerSolver.EnchantedEntry enchantedEntry : ((Iterable<BeaconTunerSolver.EnchantedEntry>)(itemsFallback))) {
               this.applyEnchantedEntryPrimary(enchantedEntry, totalServerTicks);
            }

            if (!this.isReady()) {
               this.applyTimestamp(totalServerTicks);
            }
         } else {
            this.updateStateSecondary();
         }
      }
   }

   public static final long getTIMESTAMP_PRIMARY() {
      return TIMESTAMP_PRIMARY;
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      if (enabled) {
         Packet packet = post.getPacket();
         switch ((Object) (packet)) {
            case ClientboundContainerSetSlotPacket _ -> {
      if (((ClientboundContainerSetSlotPacket)packet).getContainerId() == count) {
                  this.applyEnabled(false);
               }
            }
            case ClientboundContainerSetContentPacket _ -> {
      if (((ClientboundContainerSetContentPacket)packet).containerId() == count) {
                  this.applyEnabled(false);
               }
            }
            case ClientboundSoundPacket _ -> {
      this.applyClientboundSoundPacket((ClientboundSoundPacket)packet);
            }
            case null, default -> {}
         }
      }
   }


   private void handleBeaconTuner(BeaconTunerSolver.EnchantedEntry enchantedEntry, BeaconTunerSolver.MatchOption matchOption) {
      if (enchantedEntry.getMatchOption() != matchOption) {
         NebulaChatLogger.logText("Beacon Tuner", enchantedEntry.getEnchanted() + ": " + enchantedEntry.getMatchOption() + " -> " + matchOption);
         enchantedEntry.setMatchOption(matchOption);
      }
   }

   private boolean canHandleEnchantedEntry(BeaconTunerSolver.EnchantedEntry enchantedEntry, long longVal) {
      BeaconTunerSolver.TimestampHolder timestampHolderPrimary = enchantedEntry.getTimestampHolderPrimary();
      return enchantedEntryHolderPrimary == null && Objects.equals(enchantedEntry.isFlag(), false) && timestampHolderPrimary.getTimestamp() >= 0L && longVal - timestampHolderPrimary.getTimestamp() <= 2L;
   }

   private Long computeElapsedMs(BeaconTunerSolver.EnchantedEntry enchantedEntry) {
      BeaconTunerSolver.TimestampHolder timestampHolder = enchantedEntry.getTimestampHolder();
      Long elapsedMsPrimary = timestampHolder.getElapsedMsPrimary();
      if (elapsedMsPrimary != null) {
         long val = elapsedMsPrimary;
         return timestampHolder.getTimestamp() >= 0L
               && enchantedEntry.getTimestampHolderPrimary().getCount() >= 0
               && this.transformCount(timestampHolder.getCount(), enchantedEntry.getTimestampHolderPrimary().getCount()) == 1
            ? timestampHolder.getTimestamp() + val
            : null;
      } else {
         return null;
      }
   }

   private void handleBeaconTuner(BeaconTunerSolver.EnchantedEntry enchantedEntry) {
      NebulaChatLogger.logText("Beacon Tuner", enchantedEntry.getEnchanted() + " pausing, " + this.resolveLabelForEnchantedEntry(enchantedEntry));
      this.applyEnchantedEntryHolderPrimary(new BeaconTunerSolver.EnchantedEntryHolderPrimary(enchantedEntry, null, enchantedEntry.getCount(), 0, 1), 0);
   }

   private void applyColorOption(BeaconTunerSolver.ColorOption colorOption, String str) {
      cacheMapPrimary.put(colorOption, 0);
      Integer intVal = (Integer)cacheMap.get(colorOption);
      int idx = 1 - (intVal != null ? intVal : 0);
      cacheMap.put(colorOption, idx);
      String label = colorOption.getLabel();
      String text = idx == 0 ? "left" : "right";
      String text2 = label;
      NebulaChatLogger.logText("Beacon Tuner", "The " + text2 + " click " + str + ", " + text + " clicks turn it forward now");
   }

   private void applyEnchantedEntryHolderPrimary(BeaconTunerSolver.EnchantedEntryHolderPrimary enchantedEntryHolderPrimary2, int idx) {
      long val;
      CooldownTimer cooldownTimer;
      label20: {
         SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, enchantedEntryHolderPrimary2.getCount(), idx == 0 ? ClickAction.PRIMARY : ClickAction.SECONDARY, null, 4, null);
         enchantedEntryHolderPrimary = enchantedEntryHolderPrimary2;
         cooldownTimer = context;
         if (functionHolder != null) {
            Function0 function = functionHolder.getFunction();
            if (function != null) {
               val = KotlinStdlib.durationUnbox((Duration)function.invoke());
               break label20;
            }
         }

         val = KotlinStdlib.durationZero();
      }

      cooldownTimer.setBaseDuration(val);
      context.reset();
   }

   private Boolean resolveFlagForItemStack(ItemStack stack) {
      if (stack.isEmpty()) {
         return null;
      } else {
         Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            String str = (String)item;
            list.add(NebulaRuntime.parseTextSecondary(str));
         }

         iterable = (List)list;
         Iterator it = iterable.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item2 = it.next();
               String text = (String)item2;
               if (!text.contains("Currently")) {
                  continue;
               }

               obj = item2;
               break;
            }

         String text2 = (String)obj;
         return text2 != null
            ? !text2.toUpperCase(Locale.ROOT).contains("UNPAUSED")
            : Objects.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath(), "red_terracotta");
      }
   }

   private Pair resolvePairForTimestampHolder(BeaconTunerSolver.TimestampHolder timestampHolder, List list) {
      if (timestampHolder.getCount() < 0) {
         return null;
      } else {
         int idx = this.transformCount(timestampHolder.getCount());
         Iterable iterable = CollectionsKt.filterNotNull(list);
         Iterator it = iterable.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item = it.next();
            Pair pair = (Pair)item;
            int index = ((Number)pair.component1()).intValue();
            if (index == timestampHolder.getCount() || index == idx) {
               obj = item;
               break;
            }
         }

         if (obj != null) {
            Pair pair2 = (Pair)obj;
            int index2 = ((Number)pair2.component1()).intValue();
            obj = TuplesKt.to(index2, timestampHolder.getCountPrimary());
         } else {
            obj = null;
         }

         return ((kotlin.Pair)(obj));
      }
   }

   private final void executeNativeEnchantedEntryHolder(BeaconTunerSolver.EnchantedEntryHolder enchantedEntryHolder) {
      LongRange window = new LongRange(enchantedEntryHolder.getTimestamp() - 1L, enchantedEntryHolder.getTimestamp() + 1L);
      List<Integer> candidatePitches = new ArrayList<>();
      for (Object item : queuePrimary) {
         BeaconTunerSolver.TimestampHolderPrimary note = (BeaconTunerSolver.TimestampHolderPrimary)item;
         long noteTick = note.getTimestamp();
         if (window.getFirst() <= noteTick && noteTick <= window.getLast()) {
            candidatePitches.add(note.getCount());
         }
      }

      List<BeaconTunerSolver.EnchantedEntryHolder> simultaneousRefSteps = new ArrayList<>();
      for (Object item : queue) {
         BeaconTunerSolver.EnchantedEntryHolder step = (BeaconTunerSolver.EnchantedEntryHolder)item;
         long stepTick = step.getTimestamp();
         if (window.getFirst() <= stepTick && stepTick <= window.getLast()) {
            if (step == enchantedEntryHolder) {
               simultaneousRefSteps.add(step);
            } else if (step.isEnabled()) {
               Integer knownPitch = step.getEnchantedEntry().getIndex();
               if (knownPitch != null) {
                  candidatePitches.remove(knownPitch);
               } else {
                  simultaneousRefSteps.add(step);
               }
            } else {
               Integer ownPitch = step.getEnchantedEntry().resolveIndexForColorOptionPrimary(BeaconTunerSolver.ColorOption.PITCH);
               if (ownPitch == null) {
                  return;
               }
               candidatePitches.remove(ownPitch);
            }
         }
      }

      BeaconTunerSolver.EnchantedEntry entry = enchantedEntryHolder.getEnchantedEntry();
      Integer unambiguous = (Integer)CollectionsKt.singleOrNull(CollectionsKt.distinct(candidatePitches));
      Integer resolved = unambiguous;
      if (resolved == null && candidatePitches.size() == simultaneousRefSteps.size()) {
         int orderIndex = simultaneousRefSteps.indexOf(enchantedEntryHolder);
         if (orderIndex >= 0 && orderIndex < candidatePitches.size()) {
            resolved = candidatePitches.get(orderIndex);
         }
      }

      if (resolved == null) {
         String leftNotes = KotlinStringUtils.joinToString(
            candidatePitches,
            ", ",
            ((kotlin.jvm.functions.Function1) idx -> BeaconTunerSolver.resolveTextForCount(((Number)idx).intValue()))
         );
         NebulaChatLogger.logText(
            "Beacon Tuner",
            entry.getEnchanted()
               + " reference step at tick "
               + enchantedEntryHolder.getTimestamp()
               + " left notes "
               + leftNotes
               + " to "
               + simultaneousRefSteps.size()
               + " steps"
         );
         return;
      }

      entry.getQueue().addLast(resolved);
      if (entry.getQueue().size() > 3) {
         entry.getQueue().removeFirst();
      }

      String heardNotes = KotlinStringUtils.joinToString(
         candidatePitches,
         ", ",
         ((kotlin.jvm.functions.Function1) idx -> BeaconTunerSolver.resolveTextForCountPrimary(((Number)idx).intValue()))
      );
      NebulaChatLogger.logText(
         "Beacon Tuner",
         entry.getEnchanted()
            + " reference played "
            + itemsPrimary.get(resolved)
            + (unambiguous == null ? " (told apart by order)" : "")
            + ", heard "
            + heardNotes
      );
   }

   public static final List getItems() {
      return items;
   }


   private void applyEnabled(boolean flag) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null && player.containerMenu != null) {
         AbstractContainerMenu containerMenu = player.containerMenu;
         AbstractContainerMenu abstractContainerMenu = containerMenu.containerId == count && containerMenu.slots.size() >= 54 ? containerMenu : null;
         if (abstractContainerMenu != null) {
            AbstractContainerMenu abstractContainerMenu2 = abstractContainerMenu;
            long totalServerTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
            boolean matched = itemsFallback.size() > 1;
            Iterable iterable = itemsFallback;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               BeaconTunerSolver.EnchantedEntry enchantedEntry = (BeaconTunerSolver.EnchantedEntry)item;
               Boolean isEnabled = enchantedEntry.isEnabled();
               byte sizeDp = 10;
               list.add(INSTANCE.computePair(abstractContainerMenu2, sizeDp, matched ? isEnabled : null));
            }

            List list2 = (List)list;
            Iterable iterable2 = itemsFallback;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

            for (Object item2 : iterable2) {
               BeaconTunerSolver.EnchantedEntry enchantedEntry2 = (BeaconTunerSolver.EnchantedEntry)item2;
               Boolean isEnabled2 = enchantedEntry2.isEnabled();
               byte sizeDp2 = 28;
               list3.add(INSTANCE.computePair(abstractContainerMenu2, sizeDp2, matched ? isEnabled2 : null));
            }

            List list4 = (List)list3;
            Iterable iterable3 = itemsFallback;
            int idx = 0;

            for (Object item3 : iterable3) {
               int index = idx++;
               if (index < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               BeaconTunerSolver.EnchantedEntry enchantedEntry3 = (BeaconTunerSolver.EnchantedEntry)item3;
               int index2 = index;
               BeaconTunerSolver beaconTunerSolver = INSTANCE;
               BeaconTunerSolver.EnchantedEntry enchantedEntry4 = enchantedEntry3;
               boolean matched2 = true;
               Pair pair = (Pair)list2.get(index);
               if (pair == null) {
                  BeaconTunerSolver.TimestampHolder timestampHolder = enchantedEntry3.getTimestampHolder();
                  Iterable iterable4 = list2;
                  BeaconTunerSolver.TimestampHolder timestampHolder2 = timestampHolder;
                  boolean matched3 = true;
                  BeaconTunerSolver beaconTunerSolver2 = beaconTunerSolver;
                  Collection list5 = new ArrayList();
                  int index3 = 0;

                  for (Object item4 : iterable4) {
                     int index4 = index3++;
                     if (index4 < 0) {
                        CollectionsKt.throwIndexOverflow();
                     }

                     if (index4 != index2) {
                        list5.add(item4);
                     }
                  }

                  List list6 = (List)list5;
                  beaconTunerSolver = beaconTunerSolver2;
                  enchantedEntry4 = enchantedEntry3;
                  matched2 = matched3;
                  pair = INSTANCE.resolvePairForTimestampHolder(timestampHolder2, list6);
               }

               beaconTunerSolver.applyEnchantedEntry(enchantedEntry4, matched2, pair, totalServerTicks, flag);
               BeaconTunerSolver beaconTunerSolver3 = INSTANCE;
               enchantedEntry4 = enchantedEntry3;
               matched2 = false;
               pair = (Pair)list4.get(index2);
               if (pair == null) {
                  BeaconTunerSolver.TimestampHolder timestampHolderPrimary = enchantedEntry3.getTimestampHolderPrimary();
                  Iterable iterable5 = list4;
                  BeaconTunerSolver.TimestampHolder timestampHolder3 = timestampHolderPrimary;
                  boolean matched4 = false;
                  BeaconTunerSolver beaconTunerSolver4 = beaconTunerSolver3;
                  Collection list7 = new ArrayList();
                  int index5 = 0;

                  for (Object item5 : iterable5) {
                     int index6 = index5++;
                     if (index6 < 0) {
                        CollectionsKt.throwIndexOverflow();
                     }

                     if (index6 != index2) {
                        list7.add(item5);
                     }
                  }

                  List list8 = (List)list7;
                  beaconTunerSolver3 = beaconTunerSolver4;
                  enchantedEntry4 = enchantedEntry3;
                  matched2 = matched4;
                  pair = INSTANCE.resolvePairForTimestampHolder(timestampHolder3, list8);
               }

               beaconTunerSolver3.applyEnchantedEntry(enchantedEntry4, matched2, pair, totalServerTicks, flag);

               for (Entry entry : ((Iterable<java.util.Map.Entry>)(enchantedEntry3.getLookupMap().entrySet()))) {
                  BeaconTunerSolver.ColorOption key = (BeaconTunerSolver.ColorOption)entry.getKey();
                  int index7 = ((Number)entry.getValue()).intValue();
                  Map cacheMap2 = enchantedEntry3.getCacheMap();
                  Integer intVal = INSTANCE.resolveIndexForItemStack(((Slot)abstractContainerMenu2.slots.get(index7)).getItem(), key);
                  cacheMap2.put(key, intVal);
               }

               enchantedEntry3.setFlag(INSTANCE.resolveFlagForItemStack(((Slot)abstractContainerMenu2.slots.get(enchantedEntry3.getCount())).getItem()));
            }

            return;
         }
      }
   }

   private boolean canHandleEnchantedEntryPrimary(BeaconTunerSolver.EnchantedEntry enchantedEntry, long longVal) {
      if (enchantedEntryHolderPrimary == null && Objects.equals(enchantedEntry.isFlag(), true) && enchantedEntry.getTimestampHolderPrimary().getCount() >= 0) {
         BeaconTunerSolver.TimestampHolder timestampHolder = enchantedEntry.getTimestampHolder();
         Long elapsedMsPrimary = timestampHolder.getElapsedMsPrimary();
         if (elapsedMsPrimary == null) {
            return false;
         } else {
            long val = elapsedMsPrimary;
            return timestampHolder.getCount() == enchantedEntry.getTimestampHolderPrimary().getCount()
               && timestampHolder.getTimestamp() >= 0L
               && longVal - timestampHolder.getTimestamp() <= Math.max(2L, val / (long)4);
         }
      } else {
         return false;
      }
   }

   public final boolean canHandleLabel(String str, int idx, BeaconTunerSolver.FunctionHolder functionHolder2) {
      String text = StringsKt.trim(str).toString();
      boolean flag;
      if (Objects.equals(text, "Tune Frequency")) {
         flag = false;
      } else {
         if (!Objects.equals(text, "Upgrade Signal Strength")) {
            return false;
         }

         flag = true;
      }

      boolean matched = flag;
      this.updateState();
      functionHolder = functionHolder2;
      count = idx;
      tuneFrequency = StringsKt.trim(str).toString();
      List list;
      if (matched) {
         BeaconTunerSolver.EnchantedEntry[] enchantedEntrys = new BeaconTunerSolver.EnchantedEntry[]{new BeaconTunerSolver.EnchantedEntry(false, 37), new BeaconTunerSolver.EnchantedEntry(true, 46)};
         list = CollectionsKt.listOf(enchantedEntrys);
      } else {
         list = CollectionsKt.listOf(new BeaconTunerSolver.EnchantedEntry(false, 46));
      }

      itemsFallback = list;
      context.setBaseDuration(KotlinStdlib.durationUnbox((Duration)functionHolder2.getFunction().invoke()));
      context.reset();
      enabled = true;
      NebulaChatLogger.logText("Beacon Tuner", "Playing " + tuneFrequency);
      return true;
   }

   private void applyColorOption(BeaconTunerSolver.ColorOption colorOption, int idx, int offset, int step) {
      cacheMapPrimary.put(colorOption, 0);
      Integer intVal = colorOption.resolveIndexForCount(idx, offset);
      if (intVal != null) {
         int index = intVal;
         if (index != step) {
            this.applyColorOption(colorOption, "moved the value the other way");
         }
      }
   }

   private Integer resolveIndexForItemStack(ItemStack stack, BeaconTunerSolver.ColorOption colorOption) {
      Iterator it = SkyBlockItemUtils.resolveItems(stack).iterator();

      Integer intVal;
      while (true) {
         if (!it.hasNext()) {
            intVal = null;
            break;
         }

         label28: {
            String str = (String)it.next();
            MatchResult match = KotlinStringUtils.regexFind(PATTERN, NebulaRuntime.parseTextSecondary(str));
            if (match != null) {
               MatchResult match2 = match;
               MatchResult match3 = Objects.equals(match2.getGroupValues().get(1), colorOption.getLabel()) ? match2 : null;
               if (match3 != null) {
                  MatchResult match4 = match3;
                  intVal = colorOption.resolveIndexForLabel((String)match4.getGroupValues().get(2));
                  break label28;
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

      return intVal;
   }

   public final void updateState() {
      if (enabled) {
         enabled = false;
         functionHolder = null;
         count = -1;
         itemsFallback = CollectionsKt.emptyList();
         queue.clear();
         queuePrimary.clear();
         timestamp = -1L;
         enchantedEntryHolderPrimary = null;
         enabledPrimary = false;
         cacheMapPrimary.clear();
      }
   }

   private void applyEnchantedEntry(BeaconTunerSolver.EnchantedEntry enchantedEntry, long longVal) {
      String enchanted = enchantedEntry.getEnchanted();
      String str = this.resolveLabelForEnchantedEntry(enchantedEntry);
      NebulaChatLogger.logText("Beacon Tuner", enchanted + " resuming at tick " + longVal + ", " + str);
      this.applyEnchantedEntryHolderPrimary(new BeaconTunerSolver.EnchantedEntryHolderPrimary(enchantedEntry, null, enchantedEntry.getCount(), 1, -1), 0);
      enchantedEntry.setTimestamp(longVal);
      this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.RESUMED);
   }

   public final void updateStatePrimary() {
      if (enabled) {
         this.updateState();
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      }
   }

   private Pair computePair(AbstractContainerMenu abstractContainerMenu, int idx, Boolean boolVal) {
      Pair pair = null;

      for (int i = 0; i < 7; i++) {
         ItemStack itemStack = ((Slot)abstractContainerMenu.slots.get(idx + i)).getItem();
         Integer intVal = this.resolveIndexForItemStack(itemStack);
         if (intVal != null) {
            int index = intVal;
            if (boolVal == null || Objects.equals(itemStack.hasFoil(), boolVal)) {
               if (pair != null) {
                  return null;
               }

               pair = TuplesKt.to(i, index);
            }
         }
      }

      return pair;
   }

   private int transformCount(int idx) {
      return Math.floorMod(idx + countPrimary, 7);
   }

   private void applyTimestamp(long longVal) {
      if (enchantedEntryHolderPrimary != null) {
         BeaconTunerSolver.EnchantedEntryHolderPrimary enchantedEntryHolderPrimary2 = enchantedEntryHolderPrimary;
         if (!INSTANCE.canHandleEnchantedEntryHolderPrimary(enchantedEntryHolderPrimary2)) {
            return;
         }
      }

      Iterable iterable = itemsFallback;
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         BeaconTunerSolver.EnchantedEntry enchantedEntry = (BeaconTunerSolver.EnchantedEntry)item;
         if (enchantedEntry.getMatchOption() == BeaconTunerSolver.MatchOption.WAIT && INSTANCE.canHandleEnchantedEntryPrimary(enchantedEntry, longVal)) {
            obj = item;
            break;
         }
      }

      BeaconTunerSolver.EnchantedEntry enchantedEntry2 = (BeaconTunerSolver.EnchantedEntry)obj;
      if (enchantedEntry2 != null) {
         INSTANCE.applyEnchantedEntry(enchantedEntry2, longVal);
      } else {
         Iterable iterable2 = itemsFallback;
         boolean matched;
         if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
            matched = false;
         } else {
            Iterator it2 = iterable2.iterator();

            matched = false;
            while (it2.hasNext()) {

               Object item2 = it2.next();
               BeaconTunerSolver.EnchantedEntry enchantedEntry3 = (BeaconTunerSolver.EnchantedEntry)item2;
               if (INSTANCE.canHandleEnchantedEntrySecondary(enchantedEntry3, longVal)) {
                  matched = true;
                  break;
               }
            }
         }

         if (!matched) {
            iterable = itemsFallback;
            it = iterable.iterator();

            obj = null;
            while (it.hasNext()) {

               Object item3 = it.next();
               BeaconTunerSolver.EnchantedEntry enchantedEntry4 = (BeaconTunerSolver.EnchantedEntry)item3;
               if (enchantedEntry4.getMatchOption() == BeaconTunerSolver.MatchOption.PAUSE && INSTANCE.canHandleEnchantedEntry(enchantedEntry4, longVal)) {
                  obj = item3;
                  break;
               }
            }

            enchantedEntry2 = (BeaconTunerSolver.EnchantedEntry)obj;
            if (enchantedEntry2 != null) {
               INSTANCE.handleBeaconTuner(enchantedEntry2);
            } else if (CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
               for (BeaconTunerSolver.EnchantedEntry enchantedEntry5 : ((Iterable<BeaconTunerSolver.EnchantedEntry>)(itemsFallback))) {
                  if (this.canHandleEnchantedEntryPrimary(enchantedEntry5)) {
                     return;
                  }
               }
            }
         }
      }
   }

   static {
      INSTANCE = new BeaconTunerSolver();
      TIMESTAMP = DurationKt.toDuration(8, DurationUnit.SECONDS);
      TIMESTAMP_PRIMARY = DurationKt.toDuration(1, DurationUnit.SECONDS);
      PATTERN = new Regex("Current (color|speed|pitch): (.+)");
      String[] strs = new String[]{"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "cyan", "purple", "blue", "brown", "green", "red"};
      items = CollectionsKt.listOf(strs);
      strs = new String[]{"Low", "Normal", "High"};
      itemsPrimary = CollectionsKt.listOf(strs);
      Float[] floatVals = new Float[]{0.0952381F, 0.7936508F, 1.4920635F};
      itemsSecondary = CollectionsKt.listOf(floatVals);
      count = -1;
      itemsFallback = CollectionsKt.emptyList();
      queue = new ArrayDeque();
      queuePrimary = new ArrayDeque();
      timestamp = -1L;
      context = new CooldownTimer(KotlinStdlib.durationZero());
      tuneFrequency = "Tune Frequency";
      contextPrimary = new CooldownTimer(TIMESTAMP);
      cacheMap = new HashMap();
      cacheMapPrimary = new HashMap();
      countPrimary = 1;
   }

   private void applyColorOption(BeaconTunerSolver.ColorOption colorOption) {
      if (!colorOption.isEnabled()) {
         Integer intVal = (Integer)cacheMapPrimary.get(colorOption);
         int idx = (intVal != null ? intVal : 0) + 1;
         cacheMapPrimary.put(colorOption, idx);
         if (idx >= 2) {
            this.applyColorOption(colorOption, "changed nothing twice");
         }
      }
   }

private void applyEnchantedEntry(BeaconTunerSolver.EnchantedEntry enchantedEntry) {
      enchantedEntry.setTimestampSecondary(enchantedEntry.getTimestampHolderPrimary().getTimestamp() - enchantedEntry.getTimestampHolder().getTimestamp());
      enchantedEntry.setTimestampPrimary(enchantedEntry.getTimestampHolderPrimary().getTimestamp());
      this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.LOCKED);
      NebulaChatLogger.logText("Beacon Tuner", enchantedEntry.getEnchanted() + " steps in time, " + enchantedEntry.getTimestampSecondary() + " ticks after the reference");
   }

   private String resolveLabelForEnchantedEntry(BeaconTunerSolver.EnchantedEntry enchantedEntry) {
      int count2 = enchantedEntry.getTimestampHolderPrimary().getCount();
      long timestamp2 = enchantedEntry.getTimestampHolderPrimary().getTimestamp();
      long timestamp3 = enchantedEntry.getTimestampHolder().getTimestamp();
      int count3 = enchantedEntry.getTimestampHolder().getCount();
      long val = timestamp2;
      int idx = count2;
      return "own on " + idx + " since tick " + val + ", reference on " + count3 + " since tick " + timestamp3;
   }

   private boolean canHandleEnchantedEntrySecondary(BeaconTunerSolver.EnchantedEntry enchantedEntry, long longVal) {
      if (enchantedEntry.getMatchOption() != BeaconTunerSolver.MatchOption.WAIT) {
         return false;
      } else {
         Long val = this.computeElapsedMs(enchantedEntry);
         if (val != null) {
            long val2 = val;
            return longVal >= val2 - 10L;
         } else {
            return false;
         }
      }
   }

   private void applyCount(int idx, int index) {
      byte sizeDp;
      switch (Math.floorMod(index - idx, 7)) {
         case 1:
            sizeDp = 1;
            break;
         case 6:
            sizeDp = -1;
            break;
         default:
            return;
      }

      byte sizeDp2 = sizeDp;
      if (sizeDp2 != countPrimary) {
         countPrimary = sizeDp2;
         NebulaChatLogger.logText("Beacon Tuner", "Markers loop " + (sizeDp2 == 1 ? "left to right" : "right to left"));
      }
   }

   private boolean isReady() {
      boolean isReadyPrimary = this.isReadyPrimary();
      if (isReadyPrimary && !enabledPrimary) {
         contextPrimary.reset();
      }

      enabledPrimary = isReadyPrimary;
      if (isReadyPrimary && CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
         Function1 callback = functionHolder != null ? functionHolder.getFunctionSecondary() : null;
         String str = tuneFrequency;
         this.updateStatePrimary();
         tickCounter++;
         if (tickCounter > 5) {
            tickCounter = 0;
            NebulaChatLogger.processTextPrimary("Beacon Tuner", str + " stayed unwon with every signal in time 5 games in a row, giving up");
            return true;
         } else {
            NebulaChatLogger.processTextPrimary("Beacon Tuner", "Every signal is in time and " + str + " isn't won, opening it anew");
            if (callback != null) {
               callback.invoke(str);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private boolean canHandleEnchantedEntry(BeaconTunerSolver.EnchantedEntry enchantedEntry, long longVal, long longVal2) {
      BeaconTunerSolver.TimestampHolder timestampHolderPrimary = enchantedEntry.getTimestampHolderPrimary();
      return !(longVal <= timestampHolderPrimary.getTimestamp() + 1L) && (enchantedEntry.getTimestampHolder().getTimestamp() >= timestampHolderPrimary.getTimestamp() - longVal2 / (long)2 || longVal > timestampHolderPrimary.getTimestamp() + longVal2 / (long)2);
   }

   private Integer resolveIndexForItemStack(ItemStack stack) {
      String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
      if (!path.endsWith("_stained_glass_pane")) {
         return null;
      } else {
         Integer intVal = items.indexOf(StringsKt.removeSuffix(path, "_stained_glass_pane"));
         int idx = intVal.intValue();
         return idx >= 0 ? intVal : null;
      }
   }

   public final boolean isReadyPrimary() {
      if (!itemsFallback.isEmpty()) {
         Iterable iterable = itemsFallback;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            label53: {
               for (Object item : iterable) {
                  BeaconTunerSolver.EnchantedEntry enchantedEntry = (BeaconTunerSolver.EnchantedEntry)item;
                  if (enchantedEntry.getMatchOption() != BeaconTunerSolver.MatchOption.LOCKED) {
                     flag = false;
                     break label53;
                  }
               }

               flag = true;
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   private void applyTimestampPrimary(long longVal) {
      long val = longVal - 1L - 1L;
      if (val > timestamp) {
         for (BeaconTunerSolver.EnchantedEntryHolder enchantedEntryHolder : ((Iterable<BeaconTunerSolver.EnchantedEntryHolder>)(queue))) {
            if (enchantedEntryHolder.isEnabled() && enchantedEntryHolder.getTimestamp() > timestamp && enchantedEntryHolder.getTimestamp() <= val) {
               this.executeNativeEnchantedEntryHolder(enchantedEntryHolder);
            }
         }

         timestamp = val;
      }
   }

   private void applyEnchantedEntryPrimary(BeaconTunerSolver.EnchantedEntry enchantedEntry, long longVal) {
      if (!enchantedEntry.isReady()) {
         this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.MATCH);
      } else {
         Long elapsedMsPrimary = enchantedEntry.getTimestampHolder().getElapsedMsPrimary();
         if (elapsedMsPrimary != null) {
            long val = elapsedMsPrimary;
            switch (enchantedEntry.getMatchOption()) {
               case MATCH:
                  if (Objects.equals(enchantedEntry.isFlag(), true)) {
                     this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.WAIT);
                  } else if (Objects.equals(enchantedEntry.isFlag(), false) && this.canHandleEnchantedEntry(enchantedEntry)) {
                     this.applyEnchantedEntry(enchantedEntry);
                  } else {
                     this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.PAUSE);
                  }
                  break;
               case PAUSE:
                  if (Objects.equals(enchantedEntry.isFlag(), true)) {
                     this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.WAIT);
                  }
                  break;
               case WAIT:
                  if (Objects.equals(enchantedEntry.isFlag(), false) && enchantedEntryHolderPrimary == null) {
                     this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.PAUSE);
                  }
                  break;
               case RESUMED:
                  this.applyEnchantedEntryPrimary(enchantedEntry, longVal, val);
                  break;
               case LOCKED:
                  this.applyEnchantedEntry(enchantedEntry, longVal, val);
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   private void applyClientboundSoundPacket(ClientboundSoundPacket clientboundSoundPacket) {
      int idx = 0;
      if (Objects.equals(((SoundEvent)clientboundSoundPacket.getSound().value()).location().toString(), "minecraft:block.note_block.bass")) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            List list = itemsSecondary;
            int index = 0;
            Iterator it = list.iterator();

            idx = -1;
            while (it.hasNext()) {

               Object obj = it.next();
               float amount = ((Number)obj).floatValue();
               if (Math.abs(amount - clientboundSoundPacket.getPitch()) < 0.01F) {
                  idx = index;
                  break;
               }

               index++;
            }

            int index2 = idx;
            double distance = player2.position().distanceTo(new Vec3(clientboundSoundPacket.getX(), clientboundSoundPacket.getY(), clientboundSoundPacket.getZ()));
            if (index2 != -1 && !(distance > 16.0)) {
               long totalServerTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
               queuePrimary.addLast(new BeaconTunerSolver.TimestampHolderPrimary(index2, totalServerTicks));
               if (queuePrimary.size() > 40) {
                  queuePrimary.removeFirst();
               }

               Object item = itemsPrimary.get(index2);
               String str = NebulaRuntime.formatTextAlt(clientboundSoundPacket.getVolume());
               String text = NebulaRuntime.formatText(distance);
               String text2 = str;
               NebulaChatLogger.logText("Beacon Tuner", item + " note at tick " + totalServerTicks + ", volume " + text2 + ", " + text + " blocks away");
            } else {
               NebulaChatLogger.logText(
                  "Beacon Tuner",
                  "Bass note of pitch " + NebulaRuntime.formatTextAlt(clientboundSoundPacket.getPitch()) + " " + NebulaRuntime.formatText(distance) + " blocks away left out"
               );
            }
         }
      }
   }

   private int transformCount(int idx, int index) {
      return Math.floorMod((index - idx) * countPrimary, 7);
   }

   private boolean canHandleEnchantedEntry(BeaconTunerSolver.EnchantedEntry enchantedEntry) {
      BeaconTunerSolver.TimestampHolder timestampHolderPrimary = enchantedEntry.getTimestampHolderPrimary();
      BeaconTunerSolver.TimestampHolder timestampHolder = enchantedEntry.getTimestampHolder();
      return timestampHolderPrimary.getTimestamp() >= 0L
         && timestampHolder.getTimestamp() >= 0L
         && timestampHolderPrimary.getCount() == timestampHolder.getCount()
         && Math.abs(timestampHolderPrimary.getTimestamp() - timestampHolder.getTimestamp()) <= 2L;
   }

   private boolean canHandleEnchantedEntryHolderPrimary(BeaconTunerSolver.EnchantedEntryHolderPrimary enchantedEntryHolderPrimary2) {
      Integer intVal;
      if (enchantedEntryHolderPrimary2.getColorOption() == null) {
         Boolean isFlag = enchantedEntryHolderPrimary2.getEnchantedEntry().isFlag();
         if (isFlag != null) {
            boolean flag = isFlag;
            intVal = flag ? 1 : 0;
         } else {
            intVal = null;
         }
      } else {
         intVal = (Integer)enchantedEntryHolderPrimary2.getEnchantedEntry().getCacheMap().get(enchantedEntryHolderPrimary2.getColorOption());
      }

      Integer intVal2 = intVal;
      if (intVal2 != null) {
         int countPrimary2 = enchantedEntryHolderPrimary2.getCountPrimary();
         if (intVal2 != countPrimary2) {
            BeaconTunerSolver.ColorOption colorOption = enchantedEntryHolderPrimary2.getColorOption();
            if (colorOption != null) {
               BeaconTunerSolver.ColorOption colorOption2 = colorOption;
               INSTANCE.applyColorOption(colorOption2, enchantedEntryHolderPrimary2.getCountPrimary(), intVal2, enchantedEntryHolderPrimary2.getCountSecondary());
            }

            enchantedEntryHolderPrimary = null;
            return true;
         }
      }

      if (!CooldownTimer.hasElapsedWithDefaults(enchantedEntryHolderPrimary2.getContext(), false, 1, null)) {
         return false;
      } else {
         NebulaChatLogger.logText("Beacon Tuner", enchantedEntryHolderPrimary2.getEnchantedEntry().getEnchanted() + " click on slot " + enchantedEntryHolderPrimary2.getCount() + " changed nothing");
         BeaconTunerSolver.ColorOption colorOption3 = enchantedEntryHolderPrimary2.getColorOption();
         if (colorOption3 != null) {
            BeaconTunerSolver.ColorOption colorOption4 = colorOption3;
            this.applyColorOption(colorOption4);
         }

         enchantedEntryHolderPrimary = null;
         return true;
      }
   }

   private static final CharSequence resolveTextForCount(int idx) {
      return (CharSequence)itemsPrimary.get(idx);
   }

   public static final List getItemsPrimary() {
      return itemsPrimary;
   }

   private boolean canHandleEnchantedEntryPrimary(BeaconTunerSolver.EnchantedEntry enchantedEntry) {

      for (BeaconTunerSolver.ColorOption colorOption : ((Iterable<BeaconTunerSolver.ColorOption>)(BeaconTunerSolver.ColorOption.getEntries()))) {
         Integer intVal = enchantedEntry.resolveIndexForColorOptionPrimary(colorOption);
         if (intVal != null) {
            int idx = intVal;
            intVal = enchantedEntry.resolveIndexForColorOption(colorOption);
            if (intVal != null) {
               int index = intVal;
               if (idx != index) {
                  int index2 = colorOption.transformCount(idx, index);
                  Map map = cacheMap;
                  Object obj = map.get(colorOption);
                  Object item;
                  if (obj == null) {
                     Integer intVal2 = 0;
                     map.put(colorOption, intVal2);
                     item = intVal2;
                  } else {
                     item = obj;
                  }

                  int index3 = ((Number)item).intValue();
                  int index4 = index2 > 0 ? index3 : 1 - index3;
                  String enchanted = enchantedEntry.getEnchanted();
                  String label = colorOption.getLabel();
                  String str = colorOption.resolveLabelForIndex(idx);
                  String text = colorOption.resolveLabelForIndex(index);
                  String text2 = index4 == 0 ? "left" : "right";
                  String text3 = text;
                  String text4 = str;
                  String text5 = label;
                  NebulaChatLogger.logText("Beacon Tuner", enchanted + " " + text5 + " " + text4 + " to " + text3 + ", " + text2 + " click");
                  this.applyEnchantedEntryHolderPrimary(new BeaconTunerSolver.EnchantedEntryHolderPrimary(enchantedEntry, colorOption, ((Number)MapsKt.getValue(enchantedEntry.getLookupMap(), colorOption)).intValue(), idx, index2), index4);
                  return true;
               }
            }
         }
      }

      return false;
   }

   private void applyEnchantedEntry(BeaconTunerSolver.EnchantedEntry enchantedEntry, long longVal, long longVal2) {
      BeaconTunerSolver.TimestampHolder timestampHolderPrimary = enchantedEntry.getTimestampHolderPrimary();
      BeaconTunerSolver.TimestampHolder timestampHolder = enchantedEntry.getTimestampHolder();
      if (timestampHolderPrimary.getTimestamp() >= 0L && timestampHolder.getTimestamp() >= 0L) {
         if (timestampHolderPrimary.getTimestamp() <= enchantedEntry.getTimestampPrimary()) {
            if (timestampHolder.getTimestamp() > timestampHolderPrimary.getTimestamp() + longVal2 / (long)2 && longVal - timestampHolder.getTimestamp() > longVal2 / (long)2 + 1L) {
               NebulaChatLogger.logText("Beacon Tuner", enchantedEntry.getEnchanted() + " didn't follow the reference, " + this.resolveLabelForEnchantedEntry(enchantedEntry));
               this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.PAUSE);
            }
         } else if (this.canHandleEnchantedEntry(enchantedEntry, longVal, longVal2)) {
            enchantedEntry.setTimestampPrimary(timestampHolderPrimary.getTimestamp());
            if (!this.canHandleEnchantedEntry(enchantedEntry)) {
               NebulaChatLogger.logText("Beacon Tuner", enchantedEntry.getEnchanted() + " fell out of step, " + this.resolveLabelForEnchantedEntry(enchantedEntry));
               this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.PAUSE);
            } else {
               enchantedEntry.setTimestampSecondary(timestampHolderPrimary.getTimestamp() - timestampHolder.getTimestamp());
            }
         }
      }
   }

   private void updateStateSecondary() {
      boolean isReadyPrimary = this.isReadyPrimary();
      Function1 callback = functionHolder != null ? functionHolder.getFunctionPrimary() : null;
      NebulaChatLogger.logText("Beacon Tuner", "The menu closed" + (isReadyPrimary ? " with every signal in time" : ""));
      tickCounter = 0;
      this.updateState();
      if (callback != null) {
         callback.invoke(isReadyPrimary);
      }
   }

   private void applyEnchantedEntry(BeaconTunerSolver.EnchantedEntry enchantedEntry, boolean flag, Pair pair, long longVal, boolean flag2) {
      BeaconTunerSolver.TimestampHolder timestampHolder = flag ? enchantedEntry.getTimestampHolder() : enchantedEntry.getTimestampHolderPrimary();
      int count2 = timestampHolder.getCount();
      if (timestampHolder.canHandleIndex(
         pair != null ? (Integer)pair.getFirst() : null,
         pair != null ? ((Number)pair.getSecond()).intValue() : -1,
         longVal,
         flag2,
         count2 < 0 ? -1 : this.transformCount(count2)
      )) {
         this.applyCount(count2, timestampHolder.getCount());
         queue.addLast(new BeaconTunerSolver.EnchantedEntryHolder(enchantedEntry, flag, longVal));
         if (queue.size() > 40) {
            queue.removeFirst();
         }

         String str;
         String text;
         String text2;
         String text3;
         int idx;
         int index;
         long val;
         label49: {
            String text4 = flag ? "reference" : "own";
            text = "Beacon Tuner";
            text2 = enchantedEntry.getEnchanted();
            text3 = text4;
            idx = count2;
            index = timestampHolder.getCount();
            val = longVal;
            Long elapsedMs = timestampHolder.getElapsedMs();
            if (elapsedMs != null) {
               long val2 = elapsedMs.longValue();
               int index2 = index;
               String text5 = text2;
               String text6 = "Beacon Tuner";
               String text7 = ", " + val2 + " ticks after its last step";
               text = text6;
               text2 = text5;
               text3 = text4;
               idx = count2;
               index = index2;
               val = longVal;
               str = text7;
               if (text7 != null) {
                  break label49;
               }
            }

            str = "";
         }

         String text8 = str;
         long val3 = val;
         int index3 = index;
         int index4 = idx;
         String text9 = text3;
         NebulaChatLogger.logText(text, text2 + " " + text9 + " " + index4 + " -> " + index3 + " at tick " + val3 + text8);
      }
   }

   public final boolean isEnabled() {
      return enabled;
   }

   public final long computeTimestamp(MinMaxValue minMaxValue) {
      return DurationKt.toDuration(
         Random.Default.nextLong((long)minMaxValue.getMin(), RangesKt.coerceAtLeast((long)minMaxValue.getMax(), (long)minMaxValue.getMin()) + 1L),
         DurationUnit.MILLISECONDS
      );
   }

   private void applyEnchantedEntryPrimary(BeaconTunerSolver.EnchantedEntry enchantedEntry, long longVal, long longVal2) {
      BeaconTunerSolver.TimestampHolder timestampHolderPrimary = enchantedEntry.getTimestampHolderPrimary();
      if (timestampHolderPrimary.getTimestamp() > enchantedEntry.getTimestamp()) {
         if (this.canHandleEnchantedEntry(enchantedEntry, longVal, longVal2)) {
            if (!this.canHandleEnchantedEntry(enchantedEntry)) {
               NebulaChatLogger.logText("Beacon Tuner", enchantedEntry.getEnchanted() + " isn't in step after its resume, " + this.resolveLabelForEnchantedEntry(enchantedEntry));
               this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.PAUSE);
            } else {
               this.applyEnchantedEntry(enchantedEntry);
            }
         }
      } else {
         if (Objects.equals(enchantedEntry.isFlag(), true) && enchantedEntryHolderPrimary == null) {
            this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.WAIT);
         } else if (longVal - enchantedEntry.getTimestamp() > longVal2 * (long)2) {
            this.handleBeaconTuner(enchantedEntry, BeaconTunerSolver.MatchOption.PAUSE);
         }
      }
   }

   private static final CharSequence resolveTextForCountPrimary(int idx) {
      return (CharSequence)itemsPrimary.get(idx);
   }

   public static final class FunctionHolder {
      public final Function0 function;
      public final Function1 functionPrimary;
      public final Function1 functionSecondary;

      public final Function1 getFunctionPrimary() {
         return this.functionPrimary;
      }

      public FunctionHolder(Function0 function2, Function1 functionPrimary2, Function1 functionSecondary2) {
         this.function = function2;
         this.functionPrimary = functionPrimary2;
         this.functionSecondary = functionSecondary2;
      }

      public final Function1 getFunctionSecondary() {
         return this.functionSecondary;
      }

      public final Function0 getFunction() {
         return this.function;
      }
   }

   public static final class TimestampHolder {
      public int count = -1;
      public long timestamp = -1L;
      public int countPrimary = -1;
      public int countSecondary = -1;
      public final ArrayDeque queue = new ArrayDeque();
      public boolean enabled;

      public final Integer getIndex() {
         Long elapsedMsPrimary = this.getElapsedMsPrimary();
         if (elapsedMsPrimary != null) {
            Long val = elapsedMsPrimary;
            long val2 = val.longValue();
            elapsedMsPrimary = ((10L <= val2) && (val2 < 65L)) ? val : null;
            if ((((10L <= val2) && (val2 < 65L)) ? val : null) != null) {
               val2 = elapsedMsPrimary.longValue();
               return RangesKt.coerceAtLeast((int)((long)6 - val2 / (long)10), 1);
            }
         }

         return null;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      private void applyCount(int idx, boolean flag) {
         if (this.countPrimary < 0 || idx == this.countPrimary) {
            this.countPrimary = idx;
            this.countSecondary = -1;
         } else if (flag) {
            if (this.countSecondary == idx) {
               this.countPrimary = idx;
               this.countSecondary = -1;
            } else {
               this.countSecondary = idx;
            }
         }
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final Long getElapsedMs() {
         return (Long)this.queue.lastOrNull();
      }

      public final int getCount() {
         return this.count;
      }

      public final boolean canHandleIndex(Integer intVal, int idx, long longVal, boolean flag, int index) {
         if (intVal == null) {
            if (flag) {
               this.enabled = true;
            }

            return false;
         } else {
            this.applyCount(idx, flag);
            Long elapsedMsPrimary = this.getElapsedMsPrimary();
            boolean matched = this.enabled && intVal == index && this.timestamp >= 0L && elapsedMsPrimary != null && longVal - this.timestamp <= elapsedMsPrimary * (long)3 / (long)2;
            boolean matched2 = this.count >= 0 && (!this.enabled || matched);
            this.enabled = false;
            int count2 = this.count;
            if (intVal == count2) {
               return false;
            } else {
               if (matched2 && this.timestamp >= 0L && !matched) {
                  this.queue.addLast(longVal - this.timestamp);
                  if (this.queue.size() > 5) {
                     this.queue.removeFirst();
                  }
               }

               this.count = intVal;
               this.timestamp = matched2 ? longVal : -1L;
               return matched2;
            }
         }
      }

      public final Long getElapsedMsPrimary() {
         List list = CollectionsKt.sorted(CollectionsKt.takeLast(this.queue, 3));
         return (Long)CollectionsKt.getOrNull(list, list.size() / 2);
      }
   }

   

   public static final class EnchantedEntry {
      public final boolean enabled;
      public final String enchanted;
      public final Map lookupMap;
      public final int count;
      public final BeaconTunerSolver.TimestampHolder timestampHolder;
      public final BeaconTunerSolver.TimestampHolder timestampHolderPrimary;
      public final HashMap cacheMap;
      public Boolean flag;
      public final ArrayDeque queue;
      public BeaconTunerSolver.MatchOption matchOption;
      public long timestamp;
      public long timestampPrimary;
      public long timestampSecondary;

      public final HashMap getCacheMap() {
         return this.cacheMap;
      }

      public final Integer resolveIndexForColorOption(BeaconTunerSolver.ColorOption colorOption) {
         return switch (colorOption) {
            case COLOR -> {
               Integer countPrimary2 = this.timestampHolder.getCountPrimary();
               int idx = countPrimary2.intValue();
               yield idx >= 0 ? countPrimary2 : null;
            }
            case SPEED -> {
               Integer index = this.timestampHolder.getIndex();
               yield index != null ? index - 1 : null;
            }
            case PITCH -> this.getIndex();
            default -> throw new NoWhenBranchMatchedException();
         };
      }

      public final void setTimestamp(long timestamp2) {
         this.timestamp = timestamp2;
      }

      public final long getTimestampPrimary() {
         return this.timestampPrimary;
      }

      public final Map getLookupMap() {
         return this.lookupMap;
      }

      public final Integer getIndex() {
         Iterable iterable = CollectionsKt.reversed(this.queue);
         Iterable entries = GroupingKt.eachCount(new BeaconTunerSolver.EnchantedEntry.IterableHolder(iterable)).entrySet();
         Iterator it = entries.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item = it.next();
            if (!it.hasNext()) {
               obj = item;
            } else {
               Entry entry = (Entry)item;
               int idx = ((Number)entry.getValue()).intValue();

               do {
                  Object item2 = it.next();
                  Entry entry2 = (Entry)item2;
                  int index = ((Number)entry2.getValue()).intValue();
                  if (idx < index) {
                     item = item2;
                     idx = index;
                  }
               } while (it.hasNext());

               obj = item;
            }
         }

         return (Entry)obj != null ? (Integer)((Entry)obj).getKey() : null;
      }

      public final BeaconTunerSolver.TimestampHolder getTimestampHolderPrimary() {
         return this.timestampHolderPrimary;
      }

      public final String getEnchanted() {
         return this.enchanted;
      }

      public final void setMatchOption(BeaconTunerSolver.MatchOption matchOption2) {
         this.matchOption = matchOption2;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final void setTimestampSecondary(long timestampSecondary2) {
         this.timestampSecondary = timestampSecondary2;
      }

      public final int getCount() {
         return this.count;
      }

      public final Boolean isFlag() {
         return this.flag;
      }

      public final BeaconTunerSolver.TimestampHolder getTimestampHolder() {
         return this.timestampHolder;
      }

      public final void setFlag(Boolean flag2) {
         this.flag = flag2;
      }

      public final ArrayDeque getQueue() {
         return this.queue;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public EnchantedEntry(boolean enabled2, int idx) {
         super();
         this.enabled = enabled2;
         this.enchanted = this.enabled ? "Enchanted" : "Normal";
         Pair[] pairs = new Pair[]{
            TuplesKt.to(BeaconTunerSolver.ColorOption.COLOR, idx), TuplesKt.to(BeaconTunerSolver.ColorOption.SPEED, idx + 2), TuplesKt.to(BeaconTunerSolver.ColorOption.PITCH, idx + 4)
         };
         this.lookupMap = MapsKt.mapOf(pairs);
         this.count = idx + 6;
         this.timestampHolder = new BeaconTunerSolver.TimestampHolder();
         this.timestampHolderPrimary = new BeaconTunerSolver.TimestampHolder();
         this.cacheMap = new HashMap();
         this.queue = new ArrayDeque();
         this.matchOption = BeaconTunerSolver.MatchOption.MATCH;
         this.timestamp = -1L;
         this.timestampPrimary = -1L;
      }

      public final boolean isReady() {
         Iterable entries = BeaconTunerSolver.ColorOption.getEntries();
         boolean matched;
         if (entries instanceof Collection && ((Collection)entries).isEmpty()) {
            matched = true;
         } else {
            Iterator it = entries.iterator();

            while (true) {
               if (!it.hasNext()) {
                  matched = true;
                  break;
               }

               Object obj = it.next();
               BeaconTunerSolver.ColorOption colorOption = (BeaconTunerSolver.ColorOption)obj;
               Integer intVal = this.resolveIndexForColorOptionPrimary(colorOption);
               if (intVal != null) {
                  int idx = intVal.intValue();
                  Integer intVal2 = this.resolveIndexForColorOption(colorOption);
                  matched = intVal2 != null && idx == intVal2;
               } else {
                  matched = false;
               }

               if (!matched) {
                  matched = false;
                  break;
               }
            }
         }

         return matched;
      }

      public final Integer resolveIndexForColorOptionPrimary(BeaconTunerSolver.ColorOption colorOption) {
         Integer intVal = (Integer)this.cacheMap.get(colorOption);
         if (intVal == null) {
            if (colorOption == BeaconTunerSolver.ColorOption.COLOR) {
               Integer countPrimary2 = this.timestampHolderPrimary.getCountPrimary();
               int idx = countPrimary2.intValue();
               intVal = idx >= 0 ? countPrimary2 : null;
            } else {
               intVal = null;
            }
         }

         return intVal;
      }

      public final void setTimestampPrimary(long timestampPrimary2) {
         this.timestampPrimary = timestampPrimary2;
      }

      public final BeaconTunerSolver.MatchOption getMatchOption() {
         return this.matchOption;
      }

      public final long getTimestampSecondary() {
         return this.timestampSecondary;
      }

      public static final class IterableHolder implements Grouping {
         public final Iterable iterable;

         public IterableHolder(Iterable iterable2) {
            this.iterable = iterable2;
         }

         @Override
         public Iterator sourceIterator() {
            return this.iterable.iterator();
         }

         @Override
         public Object keyOf(Object obj) {
            int idx = ((Number)obj).intValue();
            return idx;
         }
      }

      
   }

   public static final class EnchantedEntryHolder {
      public final BeaconTunerSolver.EnchantedEntry enchantedEntry;
      public final boolean enabled;
      public final long timestamp;

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final BeaconTunerSolver.EnchantedEntry getEnchantedEntry() {
         return this.enchantedEntry;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public EnchantedEntryHolder(BeaconTunerSolver.EnchantedEntry enchantedEntry2, boolean enabled2, long timestamp2) {
         this.enchantedEntry = enchantedEntry2;
         this.enabled = enabled2;
         this.timestamp = timestamp2;
      }
   }

   public static final class TimestampHolderPrimary {
      public final int count;
      public final long timestamp;

      public TimestampHolderPrimary(int count2, long timestamp2) {
         this.count = count2;
         this.timestamp = timestamp2;
      }

      public final int getCount() {
         return this.count;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }
   }

   public static enum ColorOption {
      COLOR("color", 13, true),
      SPEED("speed", 5, false),
      PITCH("pitch", 3, false);

      public final String label;
      public final int count;
      public final boolean enabled;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public final String resolveLabelForIndex(Integer intVal) {
         return intVal == null
            ? "?"
            : (
               this == COLOR
                  ? (String)BeaconTunerSolver.getItems().get(intVal)
                  : (this == SPEED ? String.valueOf(intVal + 1) : (String)BeaconTunerSolver.getItemsPrimary().get(intVal))
            );
      }

      public final int transformCount(int idx, int index) {
         return !this.enabled ? MathKt.getSign(index - idx) : (Math.floorMod(index - idx, this.count) <= this.count / 2 ? 1 : -1);
      }


      public final String getLabel() {
         return this.label;
      }

      public final Integer resolveIndexForLabel(String str) {
         Integer intVal = switch (this) {
            case COLOR -> BeaconTunerSolver.getItems()
            .indexOf(KotlinStdlib.replaceChar(StringsKt.trim(str).toString().toLowerCase(Locale.ROOT), ' ', '_', false, 4));
            case SPEED -> {
               Integer parsedInt = StringsKt.toIntOrNull(StringsKt.trim(str).toString());
               yield parsedInt != null ? parsedInt - 1 : null;
            }
            case PITCH -> {
               List itemsPrimary2 = BeaconTunerSolver.getItemsPrimary();
               int idx = 0;
               Iterator it = itemsPrimary2.iterator();

               int index;
               index = -1;
               while (it.hasNext()) {

                  Object obj = it.next();
                  String text = (String)obj;
                  if (StringsKt.equals(text, StringsKt.trim(str).toString(), true)) {
                     index = idx;
                     break;
                  }

                  idx++;
               }

               yield index;
            }
            default -> throw new NoWhenBranchMatchedException();
         };
         Integer intVal2;
         if (intVal != null) {
            int index2 = intVal.intValue();
            intVal2 = ((0 <= index2) && (index2 < this.count)) ? intVal : null;
         } else {
            intVal2 = null;
         }

         return intVal2;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final Integer resolveIndexForCount(int idx, int offset) {
         int index = Math.floorMod(offset - idx, this.count);
         return index == 1 ? 1 : (index == this.count - 1 ? -1 : null);
      }

      private ColorOption(String label2, int count2, boolean enabled2) {
         this.label = label2;
         this.count = count2;
         this.enabled = enabled2;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

      
   }

   public static enum MatchOption {
      MATCH,
      PAUSE,
      WAIT,
      RESUMED,
      LOCKED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class EnchantedEntryHolderPrimary {
      public final BeaconTunerSolver.EnchantedEntry enchantedEntry;
      public final BeaconTunerSolver.ColorOption colorOption;
      public final int count;
      public final int countPrimary;
      public final int countSecondary;
      public final CooldownTimer context;

      public final BeaconTunerSolver.ColorOption getColorOption() {
         return this.colorOption;
      }

      public final int getCountSecondary() {
         return this.countSecondary;
      }

      public final BeaconTunerSolver.EnchantedEntry getEnchantedEntry() {
         return this.enchantedEntry;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      public EnchantedEntryHolderPrimary(BeaconTunerSolver.EnchantedEntry enchantedEntry2, BeaconTunerSolver.ColorOption colorOption2, int count2, int countPrimary2, int countSecondary2) {
         this.enchantedEntry = enchantedEntry2;
         this.colorOption = colorOption2;
         this.count = count2;
         this.countPrimary = countPrimary2;
         this.countSecondary = countSecondary2;
         this.context = new CooldownTimer(BeaconTunerSolver.getTIMESTAMP_PRIMARY());
      }

      public final int getCount() {
         return this.count;
      }

      public final CooldownTimer getContext() {
         return this.context;
      }
   }
}
