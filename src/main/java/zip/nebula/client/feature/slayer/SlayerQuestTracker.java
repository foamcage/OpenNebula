package zip.nebula.client.feature.slayer;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.area.SkyblockRealm;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.hud.overlay.NotificationSeverity;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.slayer.core.RevenantBoss;
import zip.nebula.client.feature.slayer.core.SlayerBossMatcher;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerCocoonWatcher;
import zip.nebula.client.feature.slayer.core.SlayerFireVeilHelper;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.core.TarantulaBoss;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.hud.SlayerMinibossTracker;
import zip.nebula.client.feature.slayer.inferno.BlazeDemonTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomBoss;
public final class SlayerQuestTracker {
   public static final SlayerQuestTracker INSTANCE = new SlayerQuestTracker();
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(SlayerQuestStage.None);
   public static final SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
   public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(0L);
   public static final MutableState altUiState = ComposeStateUtils.mutableStateOf(0L);
   public static long timestamp;
   public static boolean active;
   public static boolean secondaryActive;
   public static boolean altActive;
   public static final Regex MATCH_PATTERN = new Regex("\u00bb Slay (\\d{1,3}(?:,\\d{3})*) Combat XP worth of (\\w+).");
   public static final Regex IV_PATTERN = new Regex("(I{1,3}|IV|V)$");
   public static final Regex ALT_MATCH_PATTERN = new Regex("\\(?([\\d,.]+k?)/([\\d,.]+k?)\\)?\\s+(?:C\\w+|K\\w+)", RegexOption.IGNORE_CASE);
   public static Instant instant = System.INSTANCE.now();
   public static boolean fallbackActive;
   public static boolean extraActive;
   public static Instant secondaryInstant;
   public static Instant altInstant;
   public static SlayerQuestTracker.SlayerSection entry;
   public static SlayerQuestTracker.SlayerSection secondaryEntry;
   public static boolean enabled = true;
   public static final Map entries;

   private void updateAltUi(long longVal) {
      MutableState state = altUiState;
      Long val = longVal;
      state.setValue(val);
   }


   private long resolveTimestamp(String str) {
      String text = StringsKt.trim(str).toString();
      long val;
      if (StringsKt.endsWith(text, "k", true)) {
         String text2 = (KotlinStdlib.replaceString(StringsKt.dropLast(text, 1), ",", ".", false, 4)).replace(" ", "");
         Double parsedDouble = StringsKt.toDoubleOrNull(text2);
         val = parsedDouble != null ? (long)(parsedDouble * (double)1000) : 0L;
      } else {
         Long parsedLong = StringsKt.toLongOrNull(
            (KotlinStdlib.replaceString(text, ",", "", false, 4)).replace(".", "")
         );
         val = parsedLong != null ? parsedLong : 0L;
      }

      return val;
   }

   public final void clearState() {
      snapshotStateMap.clear();
      this.updateEnabled();
   }

   public final boolean isSecondaryActive() {
      return secondaryActive;
   }

   public final SkyblockRealm getOverworld() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT ? SkyblockRealm.RIFT : SkyblockRealm.OVERWORLD;
   }

   private List resolveItems() {
      List list = new ArrayList();
      boolean flag = false;
      Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(strippedLines, 10));

      for (Object item : strippedLines) {
         String str = (String)item;
         list2.add(StringsKt.trim(str).toString());
      }

      for (String text : ((Iterable<java.lang.String>)((List)list2))) {
         if (flag) {
            if (text.length() == 0) {
               break;
            }

            list.add(text);
         } else if (text.contains("Slayer:")) {
            flag = true;
            list.add(text);
         }
      }

      return list;
   }

   public final boolean matchesSlayerQuestLine(SlayerQuestStage slayerQuestStage, String str) {
      SlayerQuestStage current = this.getUiState();
      Set allowed = (Set)entries.get(current);
      if (allowed != null && !allowed.contains(slayerQuestStage)) {
         NebulaChatLogger.logText(
            "Quest Tracker",
            "Rejected quest transition: " + current + " -> " + slayerQuestStage + " (from " + str + "; allowed=" + allowed + ")"
         );
         return false;
      }
      NebulaChatLogger.logText("Quest Tracker", "Quest transition: " + current + " -> " + slayerQuestStage + " (from " + str + ")");
      this.updateUiState(slayerQuestStage);
      return true;
   }

   public final SlayerQuestStage resolveNone(SkyblockRealm skyblockRealm) {
      return skyblockRealm == this.getOverworldSecondary() && skyblockRealm == this.getOverworld() ? this.getUiState() : SlayerQuestStage.None;
   }

   public final void updateEnabled() {
      enabled = true;
      this.setSecondaryUi(0L);
      this.updateAltUi(0L);
      secondaryActive = true;
      altActive = false;
      fallbackActive = false;
      extraActive = false;
      secondaryInstant = null;
      altInstant = null;
      this.updateUiState(SlayerQuestStage.None);
      SlayerBossEntityTracker.INSTANCE.updateLivingEntity();
      SlayerFireVeilHelper.INSTANCE.updateEntryCache();
      SlayerMinibossTracker.INSTANCE.clearState();
      SlayerCocoonWatcher.INSTANCE.updateActive();
      SlayerSpawnSoundWatcher.INSTANCE.updateEntryCache();
   }

   public final long getAltUi() {
      androidx.compose.runtime.State state = altUiState;
      return ((Number)state.getValue()).longValue();
   }

   public final void updateExtraActive() {
      this.updateAltInstant();
      extraActive = fallbackActive && !SlayerCocoonWatcher.INSTANCE.isActive();
      SlayerBossEntityTracker.INSTANCE.updateLivingEntity();
      SlayerMinibossTracker.INSTANCE.clearStateSecondary();
   }

   public final int resolveSnapshotState(SkyblockRealm skyblockRealm) {
      SlayerQuestTracker.QuestBoss questBoss = (SlayerQuestTracker.QuestBoss)snapshotStateMap.get(skyblockRealm);
      return questBoss != null ? questBoss.getTier() : 0;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (!str.contains(":")) {
         if (str.contains("SLAYER QUEST FAILED!")) {
            NebulaChatLogger.logText("Quest Tracker", "Boss failed");
            this.updateExtraActive();
            this.matchesSlayerQuestLine(SlayerQuestStage.None, "chat-quest-failed");
            secondaryInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(1.5, DurationUnit.SECONDS));
            new PlayerInteractionEvent.SecondaryVariant().postEvent();
         } else if (str.contains("Your Slayer Quest has been cancelled!")) {
            NebulaChatLogger.logText("Quest Tracker", "Boss quest cancelled");
            snapshotStateMap.remove(this.getOverworld());
            this.updateEnabled();
            secondaryInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(1.5, DurationUnit.SECONDS));
         } else if (this.getOverworldSecondary() == this.getOverworld()) {
            if (str.startsWith("SLAYER QUEST COMPLETE!")) {
               if (SlayerCocoonWatcher.INSTANCE.isActive()) {
                  NebulaChatLogger.logText("Quest Tracker", "Suppressed quest finish during cocoon, only marking receivedQuestCompletionMessage");
                  active = true;
               } else {
                  this.onSlayerChatMessage("chat-quest-complete");
                  this.updateExtraActive();
                  if (!altActive && !SlayerMaddoxNavigator.INSTANCE.isRunning()) {
                     secondaryActive = true;
                     altActive = true;
                  }

                  NebulaChatLogger.logText("Quest Tracker", "Boss quest finished (auto slayer: " + secondaryActive + ")");
                  this.matchesSlayerQuestLine(SlayerQuestStage.None, "chat-quest-complete");
                  active = true;
                  new PlayerInteractionEvent.InternalVariant().postEvent();
               }
            } else if (!str.startsWith("NICE! SLAYER BOSS SLAIN!")
               && !(StringsKt.removePrefix(str, "\u00bb ")).startsWith("Talk to Maddox to claim your")) {
               CharSequence text = str;
               if (MATCH_PATTERN.matches(text) || Objects.equals(str, "SLAYER QUEST STARTED!")) {
                  NebulaChatLogger.logText("Quest Tracker", "Boss quest started");
                  if (this.matchesSlayerQuestLine(SlayerQuestStage.Started, "chat-quest-start")) {
                     this.updateExtraActive();
                     this.setSecondaryUi(0L);
                     this.updateAltUi(0L);
                     new PlayerInteractionEvent.ExtendedVariant().postEvent();
                  }
               }
            } else if (SlayerCocoonWatcher.INSTANCE.isActive()) {
               NebulaChatLogger.logText("Quest Tracker", "Suppressed quest finish (no auto) during cocoon, only marking receivedQuestCompletionMessage");
               active = true;
            } else {
               this.onSlayerChatMessage("chat-quest-complete-no-auto");
               this.updateExtraActive();
               secondaryActive = false;
               altActive = true;
               NebulaChatLogger.logText("Quest Tracker", "Boss quest finished (auto slayer: " + secondaryActive + ")");
               active = true;
               this.matchesSlayerQuestLine(SlayerQuestStage.None, "chat-quest-complete-no-auto");
               new PlayerInteractionEvent.InternalVariant().postEvent();
            }
         }
      }
   }

   @Subscribe
   public final void onDirectVariant(PlayerInteractionEvent.DirectVariant directVariant) {
      if (directVariant.isEnabled()) {
         active = false;
      }
   }

   public final void updateAltInstant() {
      altInstant = null;
   }

   private final boolean matchesQuestState(SlayerQuestTracker.SlayerSection slayerSection, String str) {
      if (slayerSection == null) {
         return false;
      }
      this.updateEntry(slayerSection);
      SlayerBossType boss = slayerSection.getBoss();
      if ((boss != null ? boss.getSkyblockRealm() : null) != this.getOverworldSecondary()) {
         return true;
      }
      for (Object item : slayerSection.getLines()) {
         SlayerQuestTracker.SlayerLine line = (SlayerQuestTracker.SlayerLine)item;
         Pair progress = line.getProgress();
         if (progress != null) {
            this.setSecondaryUi(((Number)progress.getFirst()).longValue());
            this.updateAltUi(((Number)progress.getSecond()).longValue());
            if (this.getUiState() == SlayerQuestStage.None && this.matchesSlayerQuestLine(SlayerQuestStage.Started, str)) {
               active = false;
               new PlayerInteractionEvent.ExtendedVariant().postEvent();
            }
            fallbackActive = false;
            extraActive = false;
         } else if (line.isSlayBoss()) {
            if (!SlayerCocoonWatcher.INSTANCE.isActive()) {
               if (extraActive) {
                  NebulaChatLogger.logText(
                     "Quest Tracker",
                     "Suppressed BossSpawning from " + str + " \u2014 waiting for 'Slay the boss!' to clear after previous kill"
                  );
               } else if (this.matchesSlayerQuestLine(SlayerQuestStage.BossSpawned, str)) {
                  new PlayerInteractionEvent.DirectVariant(true, false, 2, null).postEvent();
                  NebulaChatLogger.logText("Quest Tracker", "Boss spawning from " + str);
               }
               fallbackActive = true;
            }
         } else if (line.isBossSlain()) {
            if (this.getUiState() == SlayerQuestStage.BossSpawned) {
               LivingEntity bossEntity = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
               if (bossEntity == null || MobHeadTextureUtil.matchesEntityPrimary(bossEntity)) {
                  if (this.matchesSlayerQuestLine(SlayerQuestStage.BossSlain, str)) {
                     new PlayerInteractionEvent.EntityAttack(null, null, 3, null).postEvent();
                     this.updateExtraActive();
                     NebulaChatLogger.logText("Quest Tracker", "Boss slain from " + str);
                  }
               }
            }
            fallbackActive = false;
            extraActive = false;
         }
      }
      return true;
   }

   public final SkyblockRealm getOverworldSecondary() {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro instanceof AbstractSlayerMacro) {
         SkyblockRealm slayerDimension = (activeMacro instanceof AbstractSlayerMacro ? (AbstractSlayerMacro)activeMacro : null).getSlayerDimension();
         if (slayerDimension != null) {
            return slayerDimension;
         }
      }

      return this.getOverworld();
   }

   public final void setActive(boolean flag) {
      active = flag;
   }

   public final long getTimestamp() {
      return timestamp;
   }

   public final SlayerBossType resolveSnapshotStateSecondary(SkyblockRealm skyblockRealm) {
      SlayerQuestTracker.QuestBoss questBoss = (SlayerQuestTracker.QuestBoss)snapshotStateMap.get(skyblockRealm);
      return questBoss != null ? questBoss.getName() : null;
   }

   public final int getCount() {
      return this.resolveSnapshotState(this.getOverworldSecondary());
   }

   @Subscribe
   public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
      enabled = true;
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public final SlayerBossMatcher getEntry() {
      return switch (this.getRevenantHorror()) {
         case RevenantHorror -> (SlayerBossMatcher)SlayerQuestTracker.AtonedHorrorBoss.INSTANCE;
         case TarantulaBroodfather -> (SlayerBossMatcher)TarantulaBoss.INSTANCE;
         case SvenPackmaster -> (SlayerBossMatcher)RevenantBoss.INSTANCE;
         case VoidgloomSeraph -> (SlayerBossMatcher)VoidgloomBoss.INSTANCE;
         case RiftstalkerBloodfiend -> (SlayerBossMatcher)SlayerQuestTracker.BloodfiendBoss.INSTANCE;
         case InfernoDemonlord -> (SlayerBossMatcher)BlazeDemonTracker.INSTANCE;
         case null, default -> null;
      };
   }

   public final long getSecondaryUi() {
      androidx.compose.runtime.State state = secondaryUiState;
      return ((Number)state.getValue()).longValue();
   }

   public final void setTimestamp(long longVal) {
      timestamp = longVal;
   }

   static {
      Pair[] pairs = new Pair[5];
      pairs[0] = TuplesKt.to(SlayerQuestStage.None, SetsKt.setOf(SlayerQuestStage.Started));
      SlayerQuestStage Started = SlayerQuestStage.Started;
      SlayerQuestStage[] slayerQuestStages = new SlayerQuestStage[]{SlayerQuestStage.BossSpawning, SlayerQuestStage.BossSpawned, SlayerQuestStage.None};
      pairs[1] = TuplesKt.to(Started, SetsKt.setOf(slayerQuestStages));
      Started = SlayerQuestStage.BossSpawning;
      slayerQuestStages = new SlayerQuestStage[]{SlayerQuestStage.BossSpawned, SlayerQuestStage.Started, SlayerQuestStage.None};
      pairs[2] = TuplesKt.to(Started, SetsKt.setOf(slayerQuestStages));
      Started = SlayerQuestStage.BossSpawned;
      slayerQuestStages = new SlayerQuestStage[]{SlayerQuestStage.BossSlain, SlayerQuestStage.None};
      pairs[3] = TuplesKt.to(Started, SetsKt.setOf(slayerQuestStages));
      Started = SlayerQuestStage.BossSlain;
      slayerQuestStages = new SlayerQuestStage[]{SlayerQuestStage.None, SlayerQuestStage.Started};
      pairs[4] = TuplesKt.to(Started, SetsKt.setOf(slayerQuestStages));
      entries = MapsKt.mapOf(pairs);
   }

public final boolean isActive() {
      return active;
   }

   public final int getCountSecondary() {
      return this.getAltUi() > 0L ? RangesKt.coerceAtMost((int)((double)this.getSecondaryUi() / (double)this.getAltUi() * (double)100), 100) : 0;
   }

   public final boolean isAltActive() {
      return altActive && secondaryActive;
   }

   public final SlayerBossType getRevenantHorror() {
      return this.resolveSnapshotStateSecondary(this.getOverworldSecondary());
   }

   public final SlayerQuestStage getUiState() {
      androidx.compose.runtime.State state = uiState;
      return (SlayerQuestStage)state.getValue();
   }

   private void updateSlayerQuest() {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (!(activeMacro instanceof AbstractSlayerMacro)) {
         altInstant = null;
      } else {
         AbstractSlayerMacro abstractSlayerMacro = (activeMacro instanceof AbstractSlayerMacro ? (AbstractSlayerMacro)activeMacro : null);
         if (!abstractSlayerMacro.isPaused() && !SlayerMaddoxNavigator.INSTANCE.isRunning()) {
            Instant instant2 = System.INSTANCE.now();
            Instant instant3 = altInstant;
            if (instant3 == null) {
               altInstant = instant2;
            } else if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant2, instant3), DurationKt.toDuration(5, DurationUnit.SECONDS))
               >= 0) {
               altInstant = null;
               abstractSlayerMacro.pause(MacroInterruptType.MISSING_SLAYER_INFO);
               String str = "Slayer info not visible on scoreboard or tab. In Hypixel's tab widget settings enable Slayer Widget or third column, then resume macro.";
               NebulaChatLogger.processTextPrimary(abstractSlayerMacro.getMacroName(), str);
               ToastNotificationManager.showToastWithDefaults(ToastNotificationManager.INSTANCE, abstractSlayerMacro.getMacroName(), str, NotificationSeverity.WARNING, 10000L, null, 16, null);
               DesktopNotificationService.INSTANCE.processText(abstractSlayerMacro.getMacroName(), str);
            }
         } else {
            altInstant = null;
         }
      }
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (inventoryOpened.getInventory().getText().endsWith("Slayer")) {
         ScreenSyncTracker.NamedEntry inventory = inventoryOpened.getInventory();
         String[] strs = new String[]{"Auto-Slayer"};
         Pair pair = SkyBlockMenuHelper.INSTANCE.resolvePair(inventory, strs);
         if (pair == null) {
            ItemStack stack = (ItemStack)inventoryOpened.getInventory().getLookupMap().get(27);
            if (stack != null) {
               ItemStack stack2 = stack;
               if (Objects.equals(stack2.getItem(), Items.STAINED_GLASS_PANE.black())) {
                  secondaryActive = false;
                  altActive = true;
                  NebulaChatLogger.logText("Quest Tracker", "Auto Slayer: false. Found in Maddox menu");
               }
            }
         } else {
            Pair pair2 = pair;
            if (((ItemStack)pair2.getSecond()).getItem() instanceof DyeItem) {
               DyeColor dyeColor = SkyBlockItemUtils.resolveDyeColor((ItemStack)pair2.getSecond());
               secondaryActive = dyeColor == DyeColor.LIME;
               NebulaChatLogger.logText("Quest Tracker", "Auto Slayer: " + secondaryActive + ". Found in Maddox menu");
               altActive = true;
            }
         }
      }
   }

   private void updateEntry(SlayerQuestTracker.SlayerSection slayerSection) {
      if (slayerSection != null) {
         SlayerBossType boss = slayerSection.getBoss();
         if (boss != null) {
            SlayerBossType slayerBossType = boss;
            SlayerQuestTracker.QuestBoss questBoss = new SlayerQuestTracker.QuestBoss(slayerBossType, slayerSection.getTier());
            if (!Objects.equals(snapshotStateMap.get(slayerBossType.getSkyblockRealm()), questBoss)) {
               snapshotStateMap.put(slayerBossType.getSkyblockRealm(), questBoss);
            }

            return;
         }
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateEnabled();
   }

   private void updateUiState(SlayerQuestStage slayerQuestStage) {
      MutableState state = uiState;
      state.setValue(slayerQuestStage);
   }

   @Subscribe
   public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
      if (tabListUpdateEvent.isState()) {
         enabled = true;
      }
   }

   private void updateEnabledSecondary() {
      if (enabled) {
         enabled = false;
         entry = this.parseQuestScoreboard(TabListStateTracker.INSTANCE.getSecondaryItems(), "Slayer Quest");
         secondaryEntry = this.parseQuestScoreboard(this.resolveItems(), "Slayer:");
      }

      Instant instant2 = secondaryInstant;
      if (instant2 != null && System.INSTANCE.now().compareTo(instant2) < 0) {
         altInstant = null;
      } else if (this.getOverworldSecondary() != this.getOverworld()) {
         SlayerQuestTracker.SlayerSection slayerSection = entry;
         if (entry == null) {
            slayerSection = secondaryEntry;
         }

         this.updateEntry(slayerSection);
         if (this.getUiState() != SlayerQuestStage.None) {
            this.updateEnabled();
         }

         altInstant = null;
      } else if (this.matchesQuestState(entry, "scoreboard")) {
         altInstant = null;
      } else if (this.matchesQuestState(secondaryEntry, "tablist")) {
         altInstant = null;
      } else if (ServerTickTracker.INSTANCE.hasReceivedPing() && ServerTickTracker.INSTANCE.isLaggingOverMs(300L)) {
         altInstant = null;
      } else {
         if (this.getUiState() != SlayerQuestStage.None) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            AbstractSlayerMacro abstractSlayerMacro = activeMacro instanceof AbstractSlayerMacro ? (AbstractSlayerMacro)activeMacro : null;
            boolean flag;
            if (altInstant != null) {
               Instant instant3 = altInstant;
               flag = KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), instant3), DurationKt.toDuration(5, DurationUnit.SECONDS))
                  >= 0;
            } else {
               flag = false;
            }

            boolean matched = flag;
            if (abstractSlayerMacro == null || !abstractSlayerMacro.isPaused() && !SlayerMaddoxNavigator.INSTANCE.isRunning() && matched) {
               this.matchesSlayerQuestLine(SlayerQuestStage.None, "scoreboard-fallback");
            }
         }

         this.updateSlayerQuest();
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), instant), DurationKt.toDuration(100, DurationUnit.MILLISECONDS))
         >= 0) {
         instant = System.INSTANCE.now();
         this.updateEnabledSecondary();
      }
   }

   public final void setSecondaryUi(long longVal) {
      MutableState state = secondaryUiState;
      Long val = longVal;
      state.setValue(val);
   }

   private final SlayerQuestTracker.SlayerSection parseQuestScoreboard(List list, String str) {
      List cleaned = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
      for (Object item : list) {
         String raw = (String)item;
         cleaned.add(StringsKt.trim(NebulaRuntime.parseTextPrimary(NebulaRuntime.parseTextSecondary(raw))).toString());
      }
      int headerIdx = -1;
      for (int i = 0; i < cleaned.size(); i++) {
         if (((String)cleaned.get(i)).contains(str)) {
            headerIdx = i;
            break;
         }
      }
      if (headerIdx == -1) {
         return null;
      }
      String bossLine = (String)CollectionsKt.getOrNull(cleaned, headerIdx + 1);
      SlayerBossType boss = null;
      int tier = 0;
      if (bossLine != null) {
         for (Object obj : SlayerBossType.ENTRIES) {
            SlayerBossType candidate = (SlayerBossType)obj;
            if (bossLine.contains(candidate.getLabel())) {
               boss = candidate;
               break;
            }
         }
         MatchResult tierMatch = KotlinStringUtils.regexFind(IV_PATTERN, bossLine);
         if (tierMatch != null) {
            tier = switch (tierMatch.getValue()) {
               case "I" -> 1;
               case "II" -> 2;
               case "III" -> 3;
               case "IV" -> 4;
               case "V" -> 5;
               default -> 0;
            };
         }
      }
      List remaining = CollectionsKt.drop(cleaned, headerIdx + 1);
      List parsedLines = new ArrayList(CollectionsKt.collectionSizeOrDefault(remaining, 10));
      for (Object item : remaining) {
         String lineText = (String)item;
         MatchResult progMatch = KotlinStringUtils.regexFind(ALT_MATCH_PATTERN, lineText);
         Pair progress = null;
         if (progMatch != null) {
            long current = this.resolveTimestamp((String)progMatch.getGroupValues().get(1));
            long required = this.resolveTimestamp((String)progMatch.getGroupValues().get(2));
            progress = TuplesKt.to(current, required);
         }
         boolean slayBoss = lineText.contains("Slay the boss!");
         boolean bossSlain = lineText.contains("Boss slain!");
         parsedLines.add(new SlayerQuestTracker.SlayerLine(progress, slayBoss, bossSlain));
      }
      return new SlayerQuestTracker.SlayerSection(boss, tier, parsedLines);
   }

   private final void onSlayerChatMessage(String str) {
      if (this.getUiState() == SlayerQuestStage.BossSpawned && this.matchesSlayerQuestLine(SlayerQuestStage.BossSlain, str)) {
         LivingEntity boss = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
         NebulaChatLogger.logText("Quest Tracker", "Boss slain from " + str + ", entity death not seen");
         new PlayerInteractionEvent.EntityAttack(boss != null ? boss.position() : null, boss).postEvent();
      }
   }

   public static final class SlayerLine {
      public final Pair progress;
      public final boolean slayBoss;
      public final boolean bossSlain;

      public SlayerLine(Pair progress2, boolean slayBoss2, boolean bossSlain2) {
         this.progress = progress2;
         this.slayBoss = slayBoss2;
         this.bossSlain = bossSlain2;
      }

      public final Pair getProgress() {
         return this.progress;
      }

      public final boolean isSlayBoss() {
         return this.slayBoss;
      }

      public final boolean isBossSlain() {
         return this.bossSlain;
      }

      @Override
      public String toString() {
         boolean bossSlain2 = this.bossSlain;
         boolean slayBoss2 = this.slayBoss;
         Pair progress2 = this.progress;
         return "SlayerLine(progress=" + progress2 + ", slayBoss=" + slayBoss2 + ", bossSlain=" + bossSlain2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.progress == null ? 0 : this.progress.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.slayBoss);
         return idx * 31 + Boolean.hashCode(this.bossSlain);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SlayerQuestTracker.SlayerLine)) {
            return false;
         } else {
            SlayerQuestTracker.SlayerLine slayerLine = (SlayerQuestTracker.SlayerLine)other;
            if (!Objects.equals(this.progress, slayerLine.progress)) {
               return false;
            } else {
               return !(this.slayBoss != slayerLine.slayBoss) && (this.bossSlain == slayerLine.bossSlain);
            }
         }
      }
   }

   public static final class QuestBoss {
      public final SlayerBossType name;
      public final int tier;

      public QuestBoss(SlayerBossType name2, int tier2) {
         this.name = name2;
         this.tier = tier2;
      }

      public final SlayerBossType getName() {
         return this.name;
      }

      public final int getTier() {
         return this.tier;
      }

      @Override
      public String toString() {
         return "QuestBoss(name=" + this.name + ", tier=" + this.tier + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         return idx * 31 + Integer.hashCode(this.tier);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SlayerQuestTracker.QuestBoss)) {
            return false;
         } else {
            SlayerQuestTracker.QuestBoss questBoss = (SlayerQuestTracker.QuestBoss)other;
            return !(this.name != questBoss.name) && (this.tier == questBoss.tier);
         }
      }
   }

   public static final class SlayerSection {
      public final SlayerBossType boss;
      public final int tier;
      public final List lines;

      public final List getLines() {
         return this.lines;
      }

      public final int getTier() {
         return this.tier;
      }

      public SlayerSection(SlayerBossType boss2, int tier2, List lines2) {
         this.boss = boss2;
         this.tier = tier2;
         this.lines = lines2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SlayerQuestTracker.SlayerSection)) {
            return false;
         } else {
            SlayerQuestTracker.SlayerSection slayerSection = (SlayerQuestTracker.SlayerSection)other;
            if (this.boss != slayerSection.boss) {
               return false;
            } else {
               return !(this.tier != slayerSection.tier) && (Objects.equals(this.lines, slayerSection.lines));
            }
         }
      }

      @Override
      public String toString() {
         List lines2 = this.lines;
         int tier2 = this.tier;
         SlayerBossType boss2 = this.boss;
         return "SlayerSection(boss=" + boss2 + ", tier=" + tier2 + ", lines=" + lines2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.boss == null ? 0 : this.boss.hashCode();
         idx = idx * 31 + Integer.hashCode(this.tier);
         return idx * 31 + this.lines.hashCode();
      }

      public final SlayerBossType getBoss() {
         return this.boss;
      }
   }

   

   public final static class AtonedHorrorBoss extends SlayerBossMatcher {
      public static final SlayerQuestTracker.AtonedHorrorBoss INSTANCE = new SlayerQuestTracker.AtonedHorrorBoss();

      @Override
      public boolean isBossEntity(LivingEntity livingEntity) {
         if (livingEntity instanceof Zombie) {
            String str = MobHeadTextureUtil.resolveLabelForEntity(livingEntity, null, 1, null);
            boolean flag;
            if (str != null) {
               String[] strs = new String[]{
                  "ewogICJ0aW1lc3RhbXAiIDogMTYxNDc0MTY0MTc3NiwKICAicHJvZmlsZUlkIiA6ICIzOTg5OGFiODFmMjU0NmQxOGIyY2ExMTE1MDRkZGU1MCIsCiAgInByb2ZpbGVOYW1lIiA6ICJNeVV1aWRJcyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS8xZmMwMTg0NDczZmU4ODJkMjg5NWNlN2NiYzgxOTdiZDQwZmY3MGJmMTBkMzc0NWRlOTdiNmMyYTljNWZjNzhmIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=",
                  "ewogICJ0aW1lc3RhbXAiIDogMTYwODU2NTQ2MzMyMywKICAicHJvZmlsZUlkIiA6ICJmNzg4YzU5ZGY2MzU0M2MxOGMzY2M5YjczMzM4NGZlNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJCd2VlZjY5IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzJiMGFhZDJmNGYwNmQyZTBjYTgzYzU0NjI0NjAwNjVmYzRhMGQzMDkzYWI2N2M1NjRhNWFlNWQ4OWRiZjAyYjQiCiAgICB9CiAgfQp9",
                  "ewogICJ0aW1lc3RhbXAiIDogMTY5OTYzOTM0Mjk1OCwKICAicHJvZmlsZUlkIiA6ICJkMWYxODM4YjRlMTU0NTk0OGQwMjUwNzNkMzhjNWNjNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJadWthWnVrYW1pIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzhhMmE0N2EzODU5NjRiNjQzZjdmM2RhMjhhZGNkMjcxZjZhZjIwMTFiMTRkYjBhYTg5MDYwMjlhMmNmYTdiOTciCiAgICB9CiAgfQp9"
               };
               flag = NebulaRuntime.isPayloadAlt(str, strs);
            } else {
               flag = false;
            }

            if (flag) {
               return true;
            }
         }

         return false;
      }

      @Override
      public boolean isMinibossEntity(LivingEntity livingEntity) {
         if (livingEntity instanceof Zombie
            && !(livingEntity instanceof ZombieVillager)
            && !((Zombie)livingEntity).isDeadOrDying()
            && ((Zombie)livingEntity).getHealth() >= 0.0F
            && !((Zombie)livingEntity).isInvisible()) {
            Item itemStack = ((Zombie)livingEntity).getItemBySlot(EquipmentSlot.CHEST).getItem();
            if (Objects.equals(itemStack, Items.DIAMOND_CHESTPLATE)
               || Objects.equals(itemStack, Items.LEATHER_CHESTPLATE)
               || Objects.equals(itemStack, Items.IRON_CHESTPLATE)) {
               return true;
            }
         }

         return false;
      }

      @Override
      public boolean isBossNametag(ArmorStand armorStand) {
         Component customName = armorStand.getCustomName();
         if (customName != null) {
            String text = customName.getString();
            if (text != null) {
               CharSequence str = text;
               String[] strs = new String[]{SlayerBossType.RevenantHorror.getLabel(), "Atoned Horror"};
               return NebulaRuntime.valueWithDefaults(str, strs, false, 2, null);
            }
         }

         return false;
      }
   }

   public final static class BloodfiendBoss extends SlayerBossMatcher {
      public static final SlayerQuestTracker.BloodfiendBoss INSTANCE = new SlayerQuestTracker.BloodfiendBoss();
      public static final Regex MATCH_PATTERN = new Regex("\\d{1,2}:\\d{1,2}");

      @Override
      public boolean isBossEntity(LivingEntity livingEntity) {
         return livingEntity instanceof RemotePlayer
            && Objects.equals(StringsKt.trim(NebulaRuntime.parseTextSecondary(((RemotePlayer)livingEntity).getName().getString())).toString(), "Bloodfiend");
      }

      @Override
      public boolean isMinibossEntity(LivingEntity livingEntity) {
         return false;
      }

      @Override
      public boolean isBossNametag(ArmorStand armorStand) {
         String str;
         Regex regex;
         label25: {
            regex = MATCH_PATTERN;
            Component customName = armorStand.getCustomName();
            if (customName != null) {
               str = customName.getString();
               if (str != null) {
                  str = NebulaRuntime.parseTextSecondary(str);
                  if (str != null) {
                     str = StringsKt.trim(str).toString();
                     break label25;
                  }
               }
            }

            str = null;
         }

         if (str == null) {
            str = "";
         }

         return regex.containsMatchIn(str);
      }
   }
}
