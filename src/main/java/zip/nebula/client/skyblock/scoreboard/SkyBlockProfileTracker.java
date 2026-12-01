package zip.nebula.client.skyblock.scoreboard;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.MatchGroup;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonArray;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import me.kbrewster.eventbus.Subscribe;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.HelloPacketEvent;
import zip.nebula.client.event.PacketEvents.LocationPacketEvent;
import zip.nebula.client.event.SkyBlockEvents.PurseUpdateEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.economy.tracker.ProfitTrackerLogger;
import zip.nebula.client.network.http.HypixelApiClient;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SkyBlockProfileTracker {
   public static final SkyBlockProfileTracker INSTANCE = new SkyBlockProfileTracker();
   public static final Regex AM_PM_PATTERN = new Regex(".+(am|pm)");
   public static final Regex MATCH_PATTERN = new Regex("(Purse|Piggy): (?<purse>[\\d,.]+)( \\((?<change>[+\\-][0-9,.]+)\\))?");
   public static final Regex ALT_MATCH_PATTERN = new Regex("^Autopet equipped your \\[Lvl \\d+\\] (?<name>[A-Za-z ]+)(?: \u2726)?! VIEW RULE$");
   public static final Regex SECONDARY_MATCH_PATTERN = new Regex("^You summoned your (?:\\[Lvl \\d+\\] )?(?<name>[A-Za-z ]+)(?: \u2726)?!$");
   public static final Regex FALLBACK_MATCH_PATTERN = new Regex("^You despawned your (?:\\[Lvl \\d+\\] )?(?<name>[A-Za-z ]+)(?: \u2726)?!$");
   public static final Regex EXTRA_MATCH_PATTERN = new Regex("(.{8})(.{4})(.{4})(.{4})(.{12})");
   public static String text;
   public static boolean active;
   public static boolean secondaryActive;
   public static SkyBlockProfileTracker.Stage entry = SkyBlockProfileTracker.Stage.UNKNOWN;
   public static boolean altActive;
   public static boolean fallbackActive;
   public static int count;
   public static boolean extraActive;
   public static String TEXT = "";
   public static String ALT_TEXT = "";
   public static String SECONDARY_TEXT = "";
   public static String FALLBACK_TEXT = "";
   public static String EXTRA_TEXT = "";
   public static String AUX_TEXT = "";
   public static String EXTENDED_TEXT = "";
   public static String DEFERRED_TEXT = "";
   public static String PENDING_TEXT = "";
   public static String CACHED_TEXT = "";
   public static Date date;
   public static double amount;
   public static boolean auxActive;
   public static boolean extendedActive;

   public static final Unit resolveCount(int idx) {
      if (count == idx && !fallbackActive) {
         fallbackActive = true;
      }

      return Unit.INSTANCE;
   }

   public static int resolveCount() {
      return 0;
   }

   public final String getFALLBACK_TEXT() {
      return FALLBACK_TEXT;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (active) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (secondaryActive
            || str.startsWith("You are playing on profile: ")
            || str.startsWith("Profile ID: ")) {
            if (str.startsWith("You are playing on profile: ")) {
               secondaryActive = true;
               AUX_TEXT = StringsKt.trim(StringsKt.removePrefix(str, "You are playing on profile: ")).toString();
               fallbackActive = true;
            } else if (str.startsWith("Profile ID: ")) {
               secondaryActive = true;
               EXTENDED_TEXT = StringsKt.trim(StringsKt.removePrefix(str, "Profile ID: ")).toString();
               fallbackActive = true;
            } else {
               CharSequence text2 = str;
               if (ALT_MATCH_PATTERN.matches(text2)) {
                  MatchResult match = KotlinStringUtils.regexFind(ALT_MATCH_PATTERN, str);
                  if (match != null) {
                     MatchGroup matchGroup = RegexExtensionsJDK8Kt.get(match.getGroups(), "name");
                     text = matchGroup != null ? matchGroup.getValue() : null;
                  }
               } else {
                  text2 = str;
                  if (SECONDARY_MATCH_PATTERN.matches(text2)) {
                     MatchResult match2 = KotlinStringUtils.regexFind(SECONDARY_MATCH_PATTERN, str);
                     if (match2 != null) {
                        MatchGroup matchGroup2 = RegexExtensionsJDK8Kt.get(match2.getGroups(), "name");
                        text = matchGroup2 != null ? matchGroup2.getValue() : null;
                     }
                  } else {
                     text2 = str;
                     if (FALLBACK_MATCH_PATTERN.matches(text2)) {
                        MatchResult match3 = KotlinStringUtils.regexFind(FALLBACK_MATCH_PATTERN, str);
                        if (match3 != null) {
                           text = null;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public final boolean isProfileReady() {
      TabListStateTracker.Sidebar nestedState = TabListStateTracker.INSTANCE.getNestedState();
      if (nestedState != null) {
         Component title = nestedState.getTitle();
         if (title != null) {
            String text2 = title.getString();
            if (text2 != null) {
               String str = NebulaRuntime.parseTextSecondary(text2);
               if (str != null) {
                  return str.contains("GUEST");
               }
            }
         }
      }

      return false;
   }

   public final double getAmount() {
      return amount;
   }

   public final boolean isExtendedActive() {
      return extendedActive;
   }

   private void updateEntry() {
      Object obj = null;
      Object item2 = null;
      if (entry == SkyBlockProfileTracker.Stage.UNKNOWN) {
         Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();
         boolean flag;
         if (strippedLines instanceof Collection && ((Collection)strippedLines).isEmpty()) {
            flag = true;
         } else {
            Iterator it = strippedLines.iterator();

            flag = true;
            while (it.hasNext()) {

               Object item3 = it.next();
               String str = (String)item3;
               if (Objects.equals(StringsKt.trim(str).toString(), "Area: Crystal Hollows")) {
                  flag = false;
                  break;
               }
            }
         }

         if (!flag) {
            String text2 = SECONDARY_TEXT;
            String text3 = FALLBACK_TEXT;
            String text4 = ALT_TEXT;
            String text5 = TEXT;
            NebulaChatLogger.logText(
               "Crystal Hollows detected, last location data: server=" + text5 + " type=" + text4 + " mode=" + text3 + " lobby=" + text2
            );
            Iterable strippedLines2 = TabListManager.INSTANCE.getStrippedLines();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(strippedLines2, 10));

            for (Object item : strippedLines2) {
               String text6 = (String)item;
               list.add(StringsKt.trim(text6).toString());
            }

            Iterable iterable = (List)list;
            Iterator it2 = iterable.iterator();

            obj = null;
            while (it2.hasNext()) {
                  Object item4 = it2.next();
                  String text7 = (String)item4;
                  if (!text7.startsWith("Server: ")) {
                     continue;
                  }

                  obj = item4;
                  break;
               }

            label36: {
               String text8 = (String)obj;
               if ((String)obj != null) {
                  item2 = StringsKt.removePrefix(text8, "Server: ");
                  if (item2 != null) {
                     break label36;
                  }
               }

               item2 = TEXT;
            }

            TEXT = ((java.lang.String)(item2));
            ALT_TEXT = "SKYBLOCK";
            SECONDARY_TEXT = "";
            FALLBACK_TEXT = SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS.getText();
            EXTRA_TEXT = SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS.getSecondaryText();
            entry = SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS;
            secondaryActive = true;
            return;
         }
      }
   }

   public final boolean isFallbackActive() {
      return fallbackActive;
   }

   private void updatePendingText(List list) {
      MatchResult match = null;
      String str = null;
      if (list.size() >= 4) {
         PENDING_TEXT = StringsKt.trim((String)list.get(2)).toString();
         MatchResult match2 = KotlinStringUtils.regexFind(AM_PM_PATTERN, (CharSequence)list.get(3));
         if (match2 != null) {
            CACHED_TEXT = StringsKt.trim((String)match2.getGroupValues().get(0)).toString();

            try {
               String text2 = (KotlinStdlib.replaceString(CACHED_TEXT, "am", " am", false, 4)).replace("pm", " pm");
               SimpleDateFormat simpleDateFormat = new SimpleDateFormat("hh:mm a");
               date = simpleDateFormat.parse(text2);
            } catch (ParseException ex) {
            }
         }

         Iterable iterable = list;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            String text3 = (String)item;
            list2.add(NebulaRuntime.parseTextPrimary(text3));
         }

         Iterable iterable2 = (List)list2;
         Iterator it = iterable2.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item2 = it.next();
               String text4 = (String)item2;
               if (!MATCH_PATTERN.containsMatchIn(text4)) {
                  continue;
               }

               obj = (MatchGroup)item2;
               break;
            }

         String text5 = (String)obj;
         if (text5 != null) {
            obj = KotlinStringUtils.regexFind(MATCH_PATTERN, text5);
         } else {
            obj = null;
         }

         label138: {
            match = (MatchResult)obj;
            if (match != null) {
               obj = RegexExtensionsJDK8Kt.get(match.getGroups(), "purse");
               if (obj != null) {
                  String value = ((kotlin.text.MatchGroup) obj).getValue();
                  if (value != null) {
                     String text6 = value.replace(",", "");
                     if (text6 != null) {
                        obj = NebulaRuntime.resolveValue(text6);
                        break label138;
                     }
                  }
               }
            }

            obj = null;
         }

         Double value2 = (Double)obj;
         if (match != null && value2 == null) {
            ProfitTrackerLogger.INSTANCE.logProfit("Unreadable purse line \"" + text5 + "\", skipped. Scoreboard: " + list);
         }

         if (value2 != null) {
            if (!auxActive) {
               ProfitTrackerLogger.INSTANCE.logProfitPrimary("First purse reading " + ProfitTrackerLogger.INSTANCE.formatText(value2) + " from \"" + text5 + "\", not counted");
            }

            if (!Intrinsics.areEqual(value2, amount) && auxActive) {
               Iterable iterable3 = list;
               Iterator it2 = iterable3.iterator();

               obj = null;
               while (it2.hasNext()) {
                     Object item3 = it2.next();
                     String text7 = (String)item3;
                     if (!Objects.equals(NebulaRuntime.parseTextPrimary(text7), text5)) {
                        continue;
                     }

                     obj = (MatchGroup)item3;
                     break;
                  }

               Object item4 = obj;
               ProfitTrackerLogger.INSTANCE.logProfitPrimary("Purse line \"" + text5 + "\", raw \"" + item4 + "\"");
               if (Math.abs(value2 - amount) >= Math.max(1000000.0, amount * 0.1)) {
                  ProfitTrackerLogger.INSTANCE.logProfitPrimary("Large purse jump, scoreboard: " + list);
               }
            }

            if (!Intrinsics.areEqual(value2, amount)) {
               if (auxActive) {
                  new PurseUpdateEvent(value2, amount).postEvent();
               }

               amount = value2;
            }

            auxActive = true;
         }

         Iterable iterable4 = list;
         Iterator it3 = iterable4.iterator();

         obj = null;
         while (it3.hasNext()) {
               Object item5 = it3.next();
               String text8 = (String)item5;
               CharSequence text9 = text8;
               if (!new Regex("[\ue067\ue020]").containsMatchIn(text9)) {
                  continue;
               }

               obj = (MatchGroup)item5;
               break;
            }

         label105: {
            String text10 = (String)obj;
            if ((String)obj != null) {
               String text11 = NebulaRuntime.parseTextPrimary(text10);
               if (text11 != null) {
                  str = StringsKt.trim(text11).toString();
                  if (str != null) {
                     break label105;
                  }
               }
            }

            str = "";
         }

         DEFERRED_TEXT = str;
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      extraActive = false;
      altActive = false;
      fallbackActive = false;
      int idx = count++;
      idx = count;
      final int captured1 = idx;
      TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(120, ((kotlin.jvm.functions.Function0) () -> SkyBlockProfileTracker.resolveCount(captured1)));
      final int captured2 = idx;
      TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(140, ((kotlin.jvm.functions.Function0) () -> SkyBlockProfileTracker.resolveCountSecondary(captured2)));
   }

   public final boolean isActive() {
      return active;
   }

   public final boolean isAltActive() {
      return altActive;
   }

   public final String getText() {
      return text;
   }

   private void updateBlockProfile() {
      boolean flag;
      label68: {
         Component currentFooter = TabListManager.INSTANCE.getCurrentFooter();
         if (currentFooter != null) {
            String text2 = currentFooter.getString();
            if (text2 != null) {
               String str = NebulaRuntime.parseTextSecondary(text2);
               if (str != null) {
                  String text3 = StringsKt.trim(str).toString();
                  if (text3 != null) {
                     String text4 = text3;
                     flag = text4.contains("Cookie Buff")
                        && !text4.contains("Cookie Buff\nNot active!");
                     break label68;
                  }
               }
            }
         }

         flag = false;
      }

      label56: {
         if (!flag) {
            Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();
            if (strippedLines instanceof Collection && ((Collection)strippedLines).isEmpty()) {
               flag = false;
            } else {
               Iterator it = strippedLines.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  String text5 = (String)obj;
                  if (text5.contains("Cookie Buff:")) {
                     flag = true;
                     break;
                  }
               }
            }

            if (!flag) {
               flag = false;
               break label56;
            }
         }

         flag = true;
      }

      extendedActive = flag;
   }

   public final void setMini(SkyBlockProfileTracker.Stage stage) {
      TEXT = "mini12A";
      ALT_TEXT = "SKYBLOCK";
      SECONDARY_TEXT = "";
      FALLBACK_TEXT = stage.getText();
      EXTRA_TEXT = stage.getSecondaryText();
      secondaryActive = true;
      entry = SkyBlockProfileTracker.Stage.Companion.findEntry(FALLBACK_TEXT);
      altActive = true;
   }

   @Subscribe
   public final void onHelloPacketEvent(HelloPacketEvent helloPacketEvent) {
      active = true;
      ProfitTrackerLogger.INSTANCE
         .logProfitPrimary("Hypixel hello, purse reading reset (was " + ProfitTrackerLogger.INSTANCE.formatText(amount) + ", known " + auxActive + ")");
      this.updateExtraActive();
   }

   private Job resolveActiveJob() {
      return CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new SkyBlockProfileTracker.ProfilesTask(null));
   }

   public final boolean isSecondaryActive() {
      return secondaryActive;
   }

   public final String getAUX_TEXT() {
      return AUX_TEXT;
   }

   public final String getTEXT() {
      return TEXT;
   }

   public static final Unit resolveCountSecondary(int idx) {
      if (count == idx && secondaryActive && EXTENDED_TEXT.length() == 0) {
         INSTANCE.resolveActiveJob();
      }

      return Unit.INSTANCE;
   }

   public final String getEXTENDED_TEXT() {
      return EXTENDED_TEXT;
   }

   public final SkyBlockProfileTracker.Stage getEntry() {
      return entry;
   }

   @Subscribe(
      priority = 100
   )
   public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
      if (tabListUpdateEvent.isState()) {
         this.updateEntry();
      }

      if (secondaryActive) {
         if (!tabListUpdateEvent.isSecondaryEnabled()) {
            Iterable items = tabListUpdateEvent.getItems();
            boolean matched;
            if (items instanceof Collection && ((Collection)items).isEmpty()) {
               matched = false;
            } else {
               Iterator it = items.iterator();

               matched = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  Component component = (Component)obj;
                  if (component.getString().contains("Cookie Buff:")) {
                     matched = true;
                     break;
                  }
               }
            }

            if (!matched) {
               items = tabListUpdateEvent.getPrimaryItems();
               if (items instanceof Collection && ((Collection)items).isEmpty()) {
                  matched = false;
               } else {
                  Iterator it2 = items.iterator();

                  matched = false;
                  while (it2.hasNext()) {

                     Object item = it2.next();
                     Component component2 = (Component)item;
                     if (component2.getString().contains("Cookie Buff:")) {
                        matched = true;
                        break;
                     }
                  }
               }

               if (!matched) {
                  return;
               }
            }
         }

         this.updateBlockProfile();
      }
   }

   @Subscribe(
      priority = 100
   )
   public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
      if (secondaryActive) {
         this.updatePendingText(TabListStateTracker.INSTANCE.getSecondaryItems());
      }
   }

   public static final Regex getEXTRA_MATCH_PATTERN() {
      return EXTRA_MATCH_PATTERN;
   }

   static {
      ClientPlayConnectionEvents.DISCONNECT.register(((net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect) SkyBlockProfileTracker::resetState));
   }

   private void updateExtraActive() {
      extraActive = false;
      auxActive = false;
      secondaryActive = false;
      entry = SkyBlockProfileTracker.Stage.UNKNOWN;
      DEFERRED_TEXT = "";
      TEXT = "";
      ALT_TEXT = "";
      SECONDARY_TEXT = "";
      FALLBACK_TEXT = "";
      EXTRA_TEXT = "";
      AUX_TEXT = "";
      EXTENDED_TEXT = "";
   }

   public final void setText(String str) {
      text = str;
   }

   public static final void resetState(ClientPacketListener clientPacketListener, Minecraft mc) {
      active = false;
      ProfitTrackerLogger.INSTANCE.logProfitPrimary("Disconnected, purse reading reset (was " + ProfitTrackerLogger.INSTANCE.formatText(amount) + ", known " + auxActive + ")");
      INSTANCE.updateExtraActive();
   }



   public final String getDEFERRED_TEXT() {
      return DEFERRED_TEXT;
   }

   public static final void setEXTENDED_TEXT(String str) {
      EXTENDED_TEXT = str;
   }

   @Subscribe(
      priority = 100
   )
   public final void onStart(ClientTickEvent.Start start) {
      if (secondaryActive && !extraActive) {
         extraActive = true;
         this.updateBlockProfile();
         this.updatePendingText(TabListStateTracker.INSTANCE.getSecondaryItems());
      }
   }

   @Subscribe
   public final void onLocationPacketEvent(LocationPacketEvent locationPacketEvent) {
      TEXT = locationPacketEvent.getPacket().serverName();
      ALT_TEXT = (String)locationPacketEvent.getPacket().serverType().orElse("");
      SECONDARY_TEXT = (String)locationPacketEvent.getPacket().lobbyName().orElse("");
      FALLBACK_TEXT = (String)locationPacketEvent.getPacket().mode().orElse("");
      EXTRA_TEXT = (String)locationPacketEvent.getPacket().map().orElse("");
      secondaryActive = Objects.equals(ALT_TEXT, "SKYBLOCK");
      entry = SkyBlockProfileTracker.Stage.Companion.findEntry(FALLBACK_TEXT);
      altActive = true;
   }

   public final String getPENDING_TEXT() {
      return PENDING_TEXT;
   }

   public static enum Stage {
      PRIVATE_ISLAND("dynamic", "Private Island", "island"),
      GARDEN("garden", "Garden", "garden"),
      HUB("hub", "Hub", "hub"),
      THE_FARMING_ISLAND("farming_1", "The Farming Island", "desert"),
      THE_PARK("foraging_1", "The Park", "park"),
      GALATEA("foraging_2", "Galatea", "galatea"),
      TORRHUS_CANYON("foraging_3", "Torrhus Canyon", "torrhus"),
      SPIDERS_DEN("combat_1", "Spider's Den", "spiders"),
      BLAZING_FORTRESS("combat_2", "Blazing Fortress", null, 4, null),
      THE_END("combat_3", "The End", "end"),
      CRIMSON_ISLE("crimson_isle", "Crimson Isle", "nether"),
      GOLD_MINE("mining_1", "Gold Mine", "gold"),
      DEEP_CAVERNS("mining_2", "Deep Caverns", "deep"),
      DWARVEN_MINES("mining_3", "Dwarven Mines", "forge"),
      BACKWATER_BAYOU("fishing_1", "Backwater Bayou", "bayou"),
      LOTUS_ATOLL("lotus_atoll", "Lotus Atoll", "lotus"),
      DUNGEON_HUB("dungeon_hub", "Dungeon Hub", "dungeon_hub"),
      WINTER_ISLAND("winter", "Jerry's Workshop", "winter"),
      THE_RIFT("rift", "The Rift", "rift"),
      SAFARI("safari", "Safari", "safari"),
      DARK_AUCTION("dark_auction", "Dark Auction", null, 4, null),
      CRYSTAL_HOLLOWS("crystal_hollows", "Crystal Hollows", "crystals"),
      DUNGEON("dungeon", "Dungeons", null, 4, null),
      KUUDRAS_HOLLOW("kuudra", "Kuudra's Hollow", null, 4, null),
      GLACITE_MINESHAFT("mineshaft", "Glacite Mineshaft", null, 4, null),
      UNKNOWN("unknown", "Unknown", null, 4, null);

      public static final SkyBlockProfileTracker.Stage.CompanionHandler Companion = new SkyBlockProfileTracker.Stage.CompanionHandler(null);
      public final String text;
      public final String secondaryText;
      public final String altText;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
      public static boolean active;

      public static EnumEntries getEntries() {
         return ENTRIES;
      }


      public static void setActive(boolean flag) {
         active = flag;
      }

      public final String getAltText() {
         return this.altText;
      }

      public final String getText() {
         return this.text;
      }


      public static boolean isActive() {
         return active;
      }

      public final String getSecondaryText() {
         return this.secondaryText;
      }

      private Stage(String text2, String secondaryText2, String altText2) {
         this.text = text2;
         this.secondaryText = secondaryText2;
         this.altText = altText2;
      }

      Stage(String str, String str2, String str3, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 4) != 0) {
            str3 = "";
         }

         this(str, str2, str3);
      }

      static {
         if (!isActive()) {
            setActive(true);
         }
      }

      public static final class CompanionHandler {
         public final SkyBlockProfileTracker.Stage findEntry(String str) {
            Iterable entries = SkyBlockProfileTracker.Stage.getEntries();
            Iterator it = entries.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {
                  Object item = it.next();
                  SkyBlockProfileTracker.Stage stage = (SkyBlockProfileTracker.Stage)item;
                  if (!Objects.equals(stage.getText(), str)) {
                     continue;
                  }

                  obj = (SkyBlockProfileTracker.Stage)item;
                  break;
               }

            if (obj == null) {
               obj = SkyBlockProfileTracker.Stage.UNKNOWN;
            }

            return ((SkyBlockProfileTracker.Stage)(obj));
         }

         public CompanionHandler(DefaultConstructorMarker defaultMarker) {
            this();
         }

         public CompanionHandler() {
         }
      }
   }

   public static final class ProfilesTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public Object secondaryState;
      public int label;
      public Object receiver;

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      @Override
      public final Object invokeSuspend(Object obj) {
      Object item = null;
         Object item2;
         label80: {
            Object ex;
            label79: {
               CoroutineScope receiver2 = (CoroutineScope)this.receiver;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               Json json;
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     CoroutineScope scope = receiver2;

                     try {
                        json = NebulaRuntime.getJSON();
                        String str = "https://api.hypixel.net/v2/skyblock/profiles?uuid=" + MinecraftAccessor.getInstance().getUser().getProfileId();
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.state = SpillingKt.nullOutSpilledVariable(scope);
                        this.secondaryState = json;
                        this.label = 1;
                        ex = HypixelApiClient.INSTANCE.executeAsync(str, this);
                     } catch (Throwable throwable) {
                        ex = throwable;
                        break label79;
                     }

                     if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     boolean flag = false;
                     json = (Json)this.secondaryState;
                     item2 = (CoroutineScope)this.state;

                     try {
                        ResultKt.throwOnFailure(obj);
                        ex = obj;
                        break;
                     } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label79;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  label64: {
                     JsonObject jsonObject = JsonElementKt.getJsonObject(json.parseToJsonElement((java.lang.String)(ex)));
                     Object item3 = KotlinStdlib.jsonObjectGet(jsonObject, "profiles");
                     JsonArray jsonArr = item3 instanceof JsonArray ? (JsonArray)item3 : null;
                     if (item3 instanceof JsonArray) {
                        JsonElement jsonElem = (JsonElement)CollectionsKt.singleOrNull(jsonArr);
                        if (jsonElem != null) {
                           JsonObject jsonObject2 = JsonElementKt.getJsonObject(jsonElem);
                           if (jsonObject2 != null) {
                              JsonElement value = (JsonElement)MapsKt.getValue(jsonObject2, "profile_id");
                              if (value != null) {
                                 JsonPrimitive jsonPrimitive = JsonElementKt.getJsonPrimitive(value);
                                 if (jsonPrimitive != null) {
                                    item = jsonPrimitive.getContent();
                                    break label64;
                                 }
                              }
                           }
                        }
                     }

                     item = null;
                  }

                  item2 = KotlinResultUtils.of(item);
                  break label80;
               } catch (Throwable throwable3) {
                  ex = throwable3;
               }
            }

            Throwable ex2 = ((Throwable) ex);
            item2 = KotlinResultUtils.of(ResultKt.createFailure(ex2));
         }

         Throwable ex3 = KotlinResultUtils.exceptionOrNull(item2);
         if (ex3 != null) {
            item2 = ex3;
            NebulaChatLogger.logText("Profile lookup failed: " + item2);
         }

         String text2 = (String)(KotlinResultUtils.isFailure(item2) ? null : item2);
         if (text2 == null) {
            return Unit.INSTANCE;
         } else {
            String text3 = text2;
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> SkyBlockProfileTracker.ProfilesTask.updateText(text3)));
            return Unit.INSTANCE;
         }
      }

      public static final void updateText(String str) {
         if (SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT().length() == 0) {
            CharSequence text2 = str.replace("-", "");
            Regex extra_match_pattern = SkyBlockProfileTracker.getEXTRA_MATCH_PATTERN();
            String text3 = "$1-$2-$3-$4-$5";
            SkyBlockProfileTracker.setEXTENDED_TEXT(extra_match_pattern.replace(text2, text3));
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public ProfilesTask(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         SkyBlockProfileTracker.ProfilesTask profilesTask = new SkyBlockProfileTracker.ProfilesTask(continuation);
         profilesTask.receiver = obj;
         return profilesTask;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((SkyBlockProfileTracker.ProfilesTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }
   }
}
