package zip.nebula.client.network.telemetry;

import androidx.compose.runtime.internal.StabilityInferred;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.HelloPacketEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.mixins.network.MixinClientCommonPacketListenerImpl;
import zip.nebula.client.model.HypixelRank;
import zip.nebula.client.network.proxy.ProxyEntry;
import zip.nebula.client.network.proxy.ProxyProtocol;
import zip.nebula.client.network.proxy.ProxyStore;
import zip.nebula.client.skyblock.area.HypixelServerDetector;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.chat.FormattedText;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class PlaytimeStatsTracker {
   public static final PlaytimeStatsTracker INSTANCE;
   public static final Regex PATTERN;
   public static final Regex ALT_PATTERN;
   public static PlaytimeStatsTracker.AccountStatistics entry;
   public static final Map entries;
   public static String text;
   public static int count;
   public static long timestamp;
   public static List items;
   public static String secondaryText;

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      if (packet instanceof ClientboundSetExperiencePacket) {
         ClientboundSetExperiencePacket clientboundSetExperiencePacket = (packet instanceof ClientboundSetExperiencePacket ? (ClientboundSetExperiencePacket)packet : null);
         if (SkyBlockProfileTracker.INSTANCE.isActive() && !SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && entry.getNetworkLevel() == null) {
            if (clientboundSetExperiencePacket.getExperienceLevel() > 0 || count >= 20) {
               this.updateNetworkLevel(clientboundSetExperiencePacket.getExperienceLevel());
            }
         }
      }
   }

   public final boolean shouldText(Screen screen) {
      if (text != null) {
         String str;
         label26: {
            if (screen != null) {
               Component title = screen.getTitle();
               if (title != null) {
                  str = title.getString();
                  if (str != null) {
                     str = NebulaRuntime.parseTextSecondary(str);
                     break label26;
                  }
               }
            }

            str = null;
         }

         if (Objects.equals(str, "Detailed /playtime")) {
            return true;
         }
      }

      return false;
   }


   private PlaytimeStatsTracker.NoneKind resolveEntry(Component component, String str) {
      ObjectRef objectRef = new ObjectRef();
      component.visit(new FormattedText.StyledContentConsumer() {
         @Override
         public java.util.Optional accept(Style style, java.lang.String str2) {
            try {
               return PlaytimeStatsTracker.extractOptional(str, objectRef, style, str2);
            } catch (Throwable _t) {
               throw KotlinResultUtils.sneakyThrow(_t);
            }
         }
      }, Style.EMPTY);
      Integer element = (Integer)objectRef.element;
      int value = TextColor.GREEN.getValue();
      PlaytimeStatsTracker.NoneKind noneKind;
      if (element != null && element == value) {
         noneKind = PlaytimeStatsTracker.NoneKind.VIP;
      } else {
         value = TextColor.AQUA.getValue();
         if (element == null || element != value) {
            value = TextColor.BLUE.getValue();
            if (element == null || element != value) {
               value = TextColor.GOLD.getValue();
               if (element != null && element == value) {
                  return PlaytimeStatsTracker.NoneKind.MVP_PLUS_PLUS;
               }

               return PlaytimeStatsTracker.NoneKind.NONE;
            }
         }

         noneKind = PlaytimeStatsTracker.NoneKind.MVP;
      }

      return noneKind;
   }

   private void updateText(String str) {
      if (!SkillXpTracker.INSTANCE.getSnapshotStateMap().isEmpty()) {
         Map skills = this.resolveEntries(str).getSkills();
         Map snapshotStateMap = SkillXpTracker.INSTANCE.getSnapshotStateMap();

         for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(snapshotStateMap.entrySet()))) {
            SkillXpTracker.CombatOption key = (SkillXpTracker.CombatOption)entry2.getKey();
            SkillXpTracker.DataHolder value = (SkillXpTracker.DataHolder)entry2.getValue();
            PlaytimeStatsTracker.SkillStatistics skillStatistics = new PlaytimeStatsTracker.SkillStatistics(value.getCountPrimary(), value.getUiStatePrimary());
            if (!Objects.equals(skills.get(key), skillStatistics)) {
               skills.put(key, skillStatistics);
               INSTANCE.updateStatistics("skill[" + str + "][" + key + "] = " + skillStatistics);
            }
         }
      }
   }

   private Pair resolvePattern(String str) {
      MatchResult match = PATTERN.matchEntire(StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString());
      if (match == null) {
         return null;
      } else {
         MatchResult match2 = match;
         Double parsedDouble = StringsKt.toDoubleOrNull(((String)match2.getGroupValues().get(1)).replace(",", ""));
         if (parsedDouble == null) {
            return null;
         } else {
            double value = parsedDouble;
            String text2 = ((String)match2.getGroupValues().get(2)).toLowerCase(Locale.ROOT);
            DurationUnit durationUnit;
            switch (text2.hashCode()) {
               case -1074026988:
                  if (!text2.equals("minute")) {
                     return null;
                  }

                  durationUnit = DurationUnit.MINUTES;
                  break;
               case -906279820:
                  if (!text2.equals("second")) {
                     return null;
                  }

                  durationUnit = DurationUnit.SECONDS;
                  break;
               case 99228:
                  if (!text2.equals("day")) {
                     return null;
                  }

                  durationUnit = DurationUnit.DAYS;
                  break;
               case 3208676:
                  if (text2.equals("hour")) {
                     durationUnit = DurationUnit.HOURS;
                     break;
                  }

                  return null;
               default:
                  return null;
            }

            DurationUnit durationUnit2 = durationUnit;
            return TuplesKt.to(match2.getGroupValues().get(3), KotlinStdlib.durationBox(DurationKt.toDuration(value, durationUnit2)));
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      this.updateTimestamp();
      if (SkyBlockProfileTracker.INSTANCE.isActive()) {
         int idx = count++;
         if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && entry.getNetworkLevel() == null && count >= 20) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               int experienceLevel = player.experienceLevel;
               this.updateNetworkLevel(experienceLevel);
            }
         }

         if (count % 20 == 0) {
            String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
            String str = SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && extended_text.length() > 0 ? extended_text : null;
            this.updateTextSecondary(str);
            if (str != null) {
               this.updateText(str);
            }

            if (str != null) {
               this.updateTextAlt(str);
            }
         }
      }
   }

   public final zip.nebula.client.network.dto.telemetry.AccountStatistics getEntry() {
      Integer networkLevel = entry.getNetworkLevel();
      PlaytimeStatsTracker.NoneKind rank = entry.getRank();
      HypixelRank hypixelRank;
      if (rank != null) {
         PlaytimeStatsTracker.NoneKind noneKind = rank;
         Integer intVal = networkLevel;
         hypixelRank = HypixelRank.valueOf(noneKind.name());
         networkLevel = intVal;
      } else {
         hypixelRank = null;
      }

      PlaytimeStatsTracker.ConnectionStatistics connection = entry.getConnection();
      zip.nebula.client.network.dto.telemetry.ConnectionStatistics connectionStatistics;
      if (connection != null) {
         PlaytimeStatsTracker.ConnectionStatistics connectionStatistics2 = connection;
         HypixelRank hypixelRank2 = hypixelRank;
         Integer intVal2 = networkLevel;
         String serverAddress = connectionStatistics2.getServerAddress();
         String remoteAddress = connectionStatistics2.getRemoteAddress();
         PlaytimeStatsTracker.ProxyStatistics nebulaProxy = connectionStatistics2.getNebulaProxy();
         zip.nebula.client.network.dto.telemetry.ProxyStatistics proxyStatistics;
         if (nebulaProxy != null) {
            PlaytimeStatsTracker.ProxyStatistics proxyStatistics2 = nebulaProxy;
            String str = remoteAddress;
            String text2 = serverAddress;
            zip.nebula.client.network.dto.telemetry.ProxyStatistics proxyStatistics3 = new zip.nebula.client.network.dto.telemetry.ProxyStatistics(proxyStatistics2.getName(), proxyStatistics2.getHost(), proxyStatistics2.getPort(), proxyStatistics2.getType().name());
            serverAddress = text2;
            remoteAddress = str;
            proxyStatistics = proxyStatistics3;
         } else {
            proxyStatistics = null;
         }

         zip.nebula.client.network.dto.telemetry.ProxyStatistics proxyStatistics4 = proxyStatistics;
         String text3 = remoteAddress;
         String text4 = serverAddress;
         zip.nebula.client.network.dto.telemetry.ConnectionStatistics connectionStatistics3 = new zip.nebula.client.network.dto.telemetry.ConnectionStatistics(text4, text3, proxyStatistics4);
         networkLevel = intVal2;
         hypixelRank = hypixelRank2;
         connectionStatistics = connectionStatistics3;
      } else {
         connectionStatistics = null;
      }

      zip.nebula.client.network.dto.telemetry.ConnectionStatistics connectionStatistics4 = connectionStatistics;
      HypixelRank hypixelRank3 = hypixelRank;
      Integer intVal3 = networkLevel;
      return new zip.nebula.client.network.dto.telemetry.AccountStatistics(intVal3, hypixelRank3, connectionStatistics4);
   }

   public static final Optional extractOptional(String str, ObjectRef objectRef, Style style, String str2) {
      Optional optional;
      if (StringsKt.contains(str2, str, true)) {
         TextColor color = style.getColor();
         objectRef.element = color != null ? color.getValue() : null;
         optional = Optional.of(Unit.INSTANCE);
      } else {
         optional = Optional.empty();
      }

      return optional;
   }

   public final void updateText(String str, String str2, int idx, String str3) {
      Map collections = this.resolveEntries(str).getCollections();
      Long val = (Long)collections.get(str2);
      long val2 = (val != null ? val : 0L) + (long)idx;
      collections.put(str2, val2);
      this.updateStatistics("collection[" + str + "][" + str2 + "] += " + idx + " (" + str3 + ", total=" + val2 + ")");
   }

   private void updateNetworkLevel(int idx) {
      entry.setNetworkLevel(idx);
      this.updateStatistics("network level = " + idx);
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (SkyBlockProfileTracker.INSTANCE.isActive()) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (str.startsWith("Switching to profile")) {
            text = null;
            SkillXpTracker.INSTANCE.resetState();
         } else if (str.startsWith("Profile ID: ")) {
            String text2 = StringsKt.trim(StringsKt.removePrefix(str, "Profile ID: ")).toString();
            if (text2.length() == 0) {
               return;
            }

            this.updateStatistics("profile ID = " + text2);
            PlaytimeStatsTracker.ProfileStatistics profileStatistics = this.resolveEntries(text2);
            String text3 = StringsKt.trim(StringsKt.removeSuffix(SkyBlockProfileTracker.INSTANCE.getAUX_TEXT(), "(Co-op)")).toString();
            String text4 = text3.length() > 0 ? text3 : null;
            if (text4 != null) {
               String text5 = text4;
               profileStatistics.setProfileName(text5);
            }

            this.updateTextSecondary(text2);
            if (profileStatistics.getPlaytime() == null && !Objects.equals(text, text2) && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
               text = text2;
               NebulaChatLogger.valueWithDefaults("/playtimedetailed", false, 2, null);
            }
         }
      }
   }

   private void updateStatistics(String str) {
      NebulaChatLogger.logText("Statistics", str);
   }

   @Subscribe
   public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
      if (SkyBlockProfileTracker.INSTANCE.isActive() && tabListUpdateEvent.isState()) {
         String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
         String str = SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && extended_text.length() > 0 ? extended_text : null;
         this.updateTextSecondary(str);
      }
   }

   private void updateTimestamp() {
      long nowNanos = System.nanoTime();
      long val = RangesKt.coerceIn(nowNanos - timestamp, 0L, 1000000000L);
      timestamp = nowNanos;
      String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
      Object str = SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.isAltActive() && extended_text.length() > 0 ? extended_text : null;
      if (str != null) {
         String text2 = ((String) str);
         SkyBlockProfileTracker.Stage entry2 = SkyBlockProfileTracker.INSTANCE.getEntry();
         SkyBlockProfileTracker.Stage stage = entry2 != SkyBlockProfileTracker.Stage.UNKNOWN ? entry2 : null;
         if ((entry2 != SkyBlockProfileTracker.Stage.UNKNOWN ? entry2 : null) != null) {
            SkyBlockProfileTracker.Stage stage2 = stage;
            extended_text = this.resolveFarmingIslands(stage2);
            long val2 = DurationKt.toDuration(val, DurationUnit.NANOSECONDS);
            PlaytimeStatsTracker.ProfileStatistics profileStatistics = this.resolveEntries(text2);
            Map playtime = profileStatistics.getPlaytime();
            if (playtime != null) {
               this.recordEntries(playtime, extended_text, val2);
            }

            this.recordEntries(profileStatistics.getTrackedPlaytime(), extended_text, val2);
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro != null) {
               str = activeMacro.getMacroName();
               if (str != null) {
                  String text3 = ((String) str);
                  Iterable macroPlaytime = profileStatistics.getMacroPlaytime();
                  Iterator it = macroPlaytime.iterator();

                  str = null;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     PlaytimeStatsTracker.MacroPlaytime macroPlaytime2 = (PlaytimeStatsTracker.MacroPlaytime)obj;
                     if (Objects.equals(macroPlaytime2.getText(), extended_text) && Objects.equals(macroPlaytime2.getSecondaryText(), text3)) {
                        str = obj;
                        break;
                     }
                  }

                  Object macroPlaytime3 = (str);
                  if ((PlaytimeStatsTracker.MacroPlaytime)(str) != null) {
                     PlaytimeStatsTracker.MacroPlaytime macroPlaytime4 = ((PlaytimeStatsTracker.MacroPlaytime) macroPlaytime3);
                     macroPlaytime4.setTimestamp(KotlinStdlib.durationPlus(macroPlaytime4.getTimestamp(), val2));
                  } else {
                     profileStatistics.getMacroPlaytime().add(new PlaytimeStatsTracker.MacroPlaytime(extended_text, text3, val2, null));
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
      if (Objects.equals(NebulaRuntime.parseTextSecondary(inventoryClosed.getOldInventory().getText()), "Detailed /playtime")) {
         text = null;
      }
   }

   static {

      INSTANCE = new PlaytimeStatsTracker();
      PATTERN = new Regex("^([\\d,.]+) (second|minute|hour|day)s? on (.+)$", RegexOption.IGNORE_CASE);
      ALT_PATTERN = new Regex("\\[(\\d+)]");
      entry = new PlaytimeStatsTracker.AccountStatistics(null, null, null, 7, null);
      entries = new LinkedHashMap();
      timestamp = System.nanoTime();
   }

   private void updateTextSecondary(String str) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         List currentDisplayComponents = TabListManager.INSTANCE.getCurrentDisplayComponents();
         if (items != currentDisplayComponents || !Objects.equals(secondaryText, str)) {
            items = currentDisplayComponents;
            secondaryText = str;
            String text2 = player2.getGameProfile().name();
            Iterable iterable = currentDisplayComponents;
            Iterator it = iterable.iterator();

            player = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  Component component = (Component)obj;
                  if (!StringsKt.contains(component.getString(), text2, true)) {
                     continue;
                  }

                  player = (LocalPlayer)obj;
                  break;
               }

            Component component2 = (Component)player;
            if ((Component)player != null) {
               Component component3 = component2;
               this.updateEntry(component3, text2);
               if (str != null) {
                  INSTANCE.extractAltPattern(str, component3);
               }
            }
         }
      }
   }

   private PlaytimeStatsTracker.ProfileStatistics resolveEntries(String str) {
      Map map = entries;
      Object obj = map.get(str);
      Object item;
      if (obj == null) {
         PlaytimeStatsTracker.ProfileStatistics profileStatistics = new PlaytimeStatsTracker.ProfileStatistics(null, null, null, null, null, null, null, null, null, 511, null);
         map.put(str, profileStatistics);
         item = profileStatistics;
      } else {
         item = obj;
      }

      return (PlaytimeStatsTracker.ProfileStatistics)item;
   }

   private void updateTextAlt(String str) {
      Iterable entries2 = PlaytimeStatsTracker.IronmanKind.getEntries();
      Iterator it = entries2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         PlaytimeStatsTracker.IronmanKind ironmanKind = (PlaytimeStatsTracker.IronmanKind)item;
         Iterable secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
         boolean flag;
         if (secondaryItems instanceof Collection && ((Collection)secondaryItems).isEmpty()) {
            flag = false;
         } else {
            Iterator it2 = secondaryItems.iterator();

            flag = false;
            while (it2.hasNext()) {

               Object item2 = it2.next();
               String text2 = (String)item2;
               if (text2.contains(ironmanKind.getText())
                  && text2.contains(ironmanKind.getSecondaryText())) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            obj = item;
            break;
         }
      }

      obj = (PlaytimeStatsTracker.IronmanKind)obj;
      if ((PlaytimeStatsTracker.IronmanKind)obj != null) {
         PlaytimeStatsTracker.IronmanKind ironmanKind2 = (PlaytimeStatsTracker.IronmanKind)obj;
         PlaytimeStatsTracker.ProfileStatistics profileStatistics = this.resolveEntries(str);
         if (profileStatistics.getGameMode() != ironmanKind2) {
            profileStatistics.setGameMode(ironmanKind2);
            this.updateStatistics("game mode[" + str + "] = " + ironmanKind2);
         }
      }
   }

   private void extractAltPattern(String str, Component component) {
      MatchResult match = KotlinStringUtils.regexFind(ALT_PATTERN, NebulaRuntime.parseTextSecondary(component.getString()));
      if (match != null) {
         List groups = match.getGroupValues();
         if (groups != null) {
            String text2 = (String)groups.get(1);
            if (text2 != null) {
               Integer parsedInt = StringsKt.toIntOrNull(text2);
               if (parsedInt != null) {
                  int idx = parsedInt;
                  PlaytimeStatsTracker.ProfileStatistics profileStatistics = this.resolveEntries(str);
                  Integer skyblockLevel = profileStatistics.getSkyblockLevel();
                  if (skyblockLevel != null && skyblockLevel == idx) {
                     return;
                  }

                  profileStatistics.setSkyblockLevel(idx);
                  this.updateStatistics("skyblock level[" + str + "] = " + idx);
                  return;
               }
            }
         }
      }
   }

   @Subscribe
   public final void onHelloPacketEvent(HelloPacketEvent helloPacketEvent) {
      ProxyEntry proxyEntry;
      String str;
      label52: {
         proxyEntry = ProxyStore.INSTANCE.getProxyEntry();
         ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
         Connection connection2 = connection instanceof MixinClientCommonPacketListenerImpl
            ? (connection instanceof MixinClientCommonPacketListenerImpl ? (MixinClientCommonPacketListenerImpl)connection : null).getConnection()
            : null;
         if (connection2 != null) {
            SocketAddress remoteAddress = connection2.getRemoteAddress();
            if (remoteAddress != null) {
               String text3 = remoteAddress.toString();
               if (text3 != null) {
                  str = StringsKt.removePrefix(text3, "/");
                  break label52;
               }
            }
         }

         str = null;
      }

      String text4 = str;
      str = null;
      Object obj = null;
      String text2 = HypixelServerDetector.INSTANCE.getText();
      String text5 = text4;
      PlaytimeStatsTracker.ProxyStatistics proxyStatistics;
      if (proxyEntry != null) {
         String text6 = text2;
         Object item = null;
         Object item2 = null;
         PlaytimeStatsTracker.ProxyStatistics proxyStatistics2 = new PlaytimeStatsTracker.ProxyStatistics(proxyEntry.getName(), proxyEntry.getHost(), proxyEntry.getPort(), proxyEntry.getType());
         str = (String)item2;
         obj = item;
         text2 = text6;
         text5 = text4;
         proxyStatistics = proxyStatistics2;
      } else {
         proxyStatistics = null;
      }

      PlaytimeStatsTracker.ProxyStatistics proxyStatistics3 = proxyStatistics;
      String text7 = text5;
      String text8 = text2;
      PlaytimeStatsTracker.ConnectionStatistics connectionStatistics = new PlaytimeStatsTracker.ConnectionStatistics(text8, text7, proxyStatistics3);
      Object item3 = null;
      byte sizeDp = 3;
      PlaytimeStatsTracker.ConnectionStatistics connectionStatistics2 = connectionStatistics;
      Object item4 = obj;
      Object item5 = str;
      entry = new PlaytimeStatsTracker.AccountStatistics((Integer)item5, (PlaytimeStatsTracker.NoneKind)item4, connectionStatistics2, sizeDp, (DefaultConstructorMarker)item3);
      obj = entry.getConnection();
      this.updateStatistics("server address = " + (obj != null ? ((PlaytimeStatsTracker.ConnectionStatistics)obj).getServerAddress() : null));
      obj = entry.getConnection();
      this.updateStatistics("remote address = " + (obj != null ? ((PlaytimeStatsTracker.ConnectionStatistics)obj).getRemoteAddress() : null));
      obj = entry.getConnection();
      this.updateStatistics("Nebula proxy = " + (obj != null ? ((PlaytimeStatsTracker.ConnectionStatistics)obj).getNebulaProxy() : null));
      text = null;
      count = 0;
      items = null;
      secondaryText = null;
      SkillXpTracker.INSTANCE.resetState();
   }


   public final Map getEntries() {
      Map map = entries;
      Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
      Iterable entries2 = map.entrySet();
      Map map3 = map2;

      for (Object item : entries2) {
         PlaytimeStatsTracker.ProfileStatistics profileStatistics;
         Object obj;
         String str;
         String text2;
         label39: {
            Entry entry2 = (Entry)item;
            str = (String)entry2.getKey();
            Entry entry3 = (Entry)item;
            obj = str;
            profileStatistics = (PlaytimeStatsTracker.ProfileStatistics)entry3.getValue();
            text2 = profileStatistics.getProfileName();
            PlaytimeStatsTracker.IronmanKind gameMode = profileStatistics.getGameMode();
            if (gameMode != null) {
               str = gameMode.name();
               if (str != null) {
                  str = str.toLowerCase(Locale.ROOT);
                  break label39;
               }
            }

            str = null;
         }

         Integer skyblockLevel = profileStatistics.getSkyblockLevel();
         Map playtime = profileStatistics.getPlaytime();
         if (playtime == null) {
            playtime = MapsKt.emptyMap();
         }

         Map map4 = playtime;
         Integer intVal = skyblockLevel;
         String text3 = str;
         String text4 = text2;
         Map map5 = new LinkedHashMap(MapsKt.mapCapacity(map4.size()));
         Iterable entries3 = map4.entrySet();
         Map map6 = map5;

         for (Object item2 : entries3) {
            Entry entry4 = (Entry)item2;
            str = (String)entry4.getKey();
            Entry entry5 = (Entry)item2;
            Object item6 = str;
            long val = KotlinStdlib.durationUnbox((Duration)entry5.getValue());
            Long val2 = KotlinStdlib.durationInWholeMillis(val);
            map6.put(item6, val2);
         }

         map4 = profileStatistics.getTrackedPlaytime();
         Long playtimeReadAt = profileStatistics.getPlaytimeReadAt();
         map5 = new LinkedHashMap(MapsKt.mapCapacity(map4.size()));
         entries3 = map4.entrySet();
         map6 = map5;

         for (Object item3 : entries3) {
            Entry entry6 = (Entry)item3;
            str = (String)entry6.getKey();
            Entry entry7 = (Entry)item3;
            Object item7 = str;
            long val3 = KotlinStdlib.durationUnbox((Duration)entry7.getValue());
            Long val4 = KotlinStdlib.durationInWholeMillis(val3);
            map6.put(item7, val4);
         }

         Iterable macroPlaytime = profileStatistics.getMacroPlaytime();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(macroPlaytime, 10));

         for (Object item4 : macroPlaytime) {
            PlaytimeStatsTracker.MacroPlaytime macroPlaytime2 = (PlaytimeStatsTracker.MacroPlaytime)item4;
            list.add(new zip.nebula.client.network.dto.telemetry.MacroPlaytime(macroPlaytime2.getText(), macroPlaytime2.getSecondaryText(), KotlinStdlib.durationInWholeMillis(macroPlaytime2.getTimestamp())));
         }

         List list2 = (List)list;
         Iterable entries4 = profileStatistics.getSkills().entrySet();
         int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries4, 10)), 16);
         Map map7 = new LinkedHashMap(idx);

         for (Object item5 : entries4) {
            Entry entry8 = (Entry)item5;
            SkillXpTracker.CombatOption key = (SkillXpTracker.CombatOption)entry8.getKey();
            PlaytimeStatsTracker.SkillStatistics value = (PlaytimeStatsTracker.SkillStatistics)entry8.getValue();
            Pair pair = TuplesKt.to(key.name(), new zip.nebula.client.network.dto.telemetry.SkillStatistics(value.getLevel(), value.getCurrentLevelXp()));
            map7.put(pair.getFirst(), pair.getSecond());
         }

         Map map8 = MapsKt.toMap(profileStatistics.getCollections());
         zip.nebula.client.network.dto.telemetry.ProfileStatistics profileStatistics2 = new zip.nebula.client.network.dto.telemetry.ProfileStatistics(text4, text3, intVal, map6, playtimeReadAt, map6, list2, map7, map8);
         map3.put(obj, profileStatistics2);
      }

      return map3;
   }

   private String resolveFarmingIslands(SkyBlockProfileTracker.Stage stage) {
      return switch (stage) {
         case THE_FARMING_ISLAND -> "The Farming Islands";
         case GALATEA -> "Moonglade Marsh";
         case DUNGEON -> "Dungeon";
         case KUUDRAS_HOLLOW -> "Kuudra";
         case GLACITE_MINESHAFT -> "Mineshaft";
         default -> stage.getSecondaryText();
      };
   }

   private void recordEntries(Map map, String str, long longVal) {
      map.put(
         str,
         KotlinStdlib.durationBox(KotlinStdlib.durationPlus(KotlinStdlib.durationUnbox((Duration)map.getOrDefault(
                     str, KotlinStdlib.durationBox(KotlinStdlib.durationZero())
                  )), longVal))
      );
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (Objects.equals(NebulaRuntime.parseTextSecondary(inventoryOpened.getInventory().getText()), "Detailed /playtime")) {
         if (text != null) {
            String str = text;

            try {
               ItemStack stack = (ItemStack)inventoryOpened.getInventory().getLookupMap().get(4);
               List list = stack != null ? SkyBlockItemUtils.resolveItems(stack) : null;
               if (list != null) {
                  Iterable iterable = list;
                  boolean flag;
                  if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                     flag = true;
                  } else {
                     Iterator it = iterable.iterator();

                     flag = true;
                     while (it.hasNext()) {

                        Object obj = it.next();
                        String text2 = (String)obj;
                        if (StringsKt.contains(NebulaRuntime.parseTextSecondary(text2), "on this profile", true)) {
                           flag = false;
                           break;
                        }
                     }
                  }

                  if (!flag) {
                     Iterable iterable2 = list;
                     Collection list2 = new ArrayList();

                     for (Object item : iterable2) {
                        String text3 = (String)item;
                        Pair pair = this.resolvePattern(text3);
                        if (pair != null) {
                           Pair pair2 = pair;
                           list2.add(pair2);
                        }
                     }

                     Map map = MapsKt.toMutableMap(MapsKt.toMap((List)list2));
                     PlaytimeStatsTracker.ProfileStatistics profileStatistics = this.resolveEntries(str);
                     profileStatistics.setPlaytime(map);
                     profileStatistics.setPlaytimeReadAt(System.currentTimeMillis());
                     this.updateStatistics("playtime[" + str + "] = " + map);
                     return;
                  }
               }

               this.updateStatistics("failed to read playtime slot: " + list);
            } finally {
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
               text = null;
            }
         }
      }
   }

   private void updateEntry(Component component, String str) {
      PlaytimeStatsTracker.NoneKind noneKind = this.resolveEntry(component, str);
      if (entry.getRank() != noneKind) {
         entry.setRank(noneKind);
         this.updateStatistics("rank = " + noneKind);
      }
   }

   public static final class ProfileStatistics {
      public String profileName;
      public PlaytimeStatsTracker.IronmanKind gameMode;
      public Integer skyblockLevel;
      public Map playtime;
      public Long playtimeReadAt;
      public final Map trackedPlaytime;
      public final Set macroPlaytime;
      public final Map skills;
      public final Map collections;

      public final void setSkyblockLevel(Integer skyblockLevel2) {
         this.skyblockLevel = skyblockLevel2;
      }

      public final PlaytimeStatsTracker.IronmanKind getGameMode() {
         return this.gameMode;
      }

      public final Map getSkills() {
         return this.skills;
      }

      public final void setPlaytime(Map playtime2) {
         this.playtime = playtime2;
      }

      public final Map getCollections() {
         return this.collections;
      }

      public final Long getPlaytimeReadAt() {
         return this.playtimeReadAt;
      }

      public final Map getTrackedPlaytime() {
         return this.trackedPlaytime;
      }

      public final Set getMacroPlaytime() {
         return this.macroPlaytime;
      }

      public final Map getPlaytime() {
         return this.playtime;
      }

      public ProfileStatistics(String profileName2, PlaytimeStatsTracker.IronmanKind gameMode2, Integer skyblockLevel2, Map playtime2, Long playtimeReadAt2, Map trackedPlaytime2, Set macroPlaytime2, Map skills2, Map collections2) {
         this.profileName = profileName2;
         this.gameMode = gameMode2;
         this.skyblockLevel = skyblockLevel2;
         this.playtime = playtime2;
         this.playtimeReadAt = playtimeReadAt2;
         this.trackedPlaytime = trackedPlaytime2;
         this.macroPlaytime = macroPlaytime2;
         this.skills = skills2;
         this.collections = collections2;
      }

      public ProfileStatistics() {
         this(null, null, null, null, null, null, null, null, null, 511, null);
      }

      public ProfileStatistics(
         String str, PlaytimeStatsTracker.IronmanKind ironmanKind, Integer intVal, Map map, Long longVal, Map map2, Set set, Map map3, Map map4, int idx, DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            str = null;
         }

         if ((idx & 2) != 0) {
            ironmanKind = null;
         }

         if ((idx & 4) != 0) {
            intVal = null;
         }

         if ((idx & 8) != 0) {
            map = null;
         }

         if ((idx & 16) != 0) {
            longVal = null;
         }

         if ((idx & 32) != 0) {
            map2 = new LinkedHashMap();
         }

         if ((idx & 64) != 0) {
            set = new LinkedHashSet();
         }

         if ((idx & 128) != 0) {
            map3 = new LinkedHashMap();
         }

         if ((idx & 256) != 0) {
            map4 = new LinkedHashMap();
         }

         this(str, ironmanKind, intVal, map, longVal, map2, set, map3, map4);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PlaytimeStatsTracker.ProfileStatistics)) {
            return false;
         } else {
            PlaytimeStatsTracker.ProfileStatistics profileStatistics = (PlaytimeStatsTracker.ProfileStatistics)other;
            if (!Objects.equals(this.profileName, profileStatistics.profileName)) {
               return false;
            } else if (this.gameMode != profileStatistics.gameMode) {
               return false;
            } else if (!Objects.equals(this.skyblockLevel, profileStatistics.skyblockLevel)) {
               return false;
            } else if (!Objects.equals(this.playtime, profileStatistics.playtime)) {
               return false;
            } else if (!Objects.equals(this.playtimeReadAt, profileStatistics.playtimeReadAt)) {
               return false;
            } else if (!Objects.equals(this.trackedPlaytime, profileStatistics.trackedPlaytime)) {
               return false;
            } else if (!Objects.equals(this.macroPlaytime, profileStatistics.macroPlaytime)) {
               return false;
            } else {
               return (Objects.equals(this.skills, profileStatistics.skills)) && (Objects.equals(this.collections, profileStatistics.collections));
            }
         }
      }

      @Override
      public String toString() {
         Map collections2 = this.collections;
         Map skills2 = this.skills;
         Set macroPlaytime2 = this.macroPlaytime;
         Map trackedPlaytime2 = this.trackedPlaytime;
         Long playtimeReadAt2 = this.playtimeReadAt;
         Map playtime2 = this.playtime;
         Integer skyblockLevel2 = this.skyblockLevel;
         PlaytimeStatsTracker.IronmanKind gameMode2 = this.gameMode;
         String profileName2 = this.profileName;
         return "ProfileStatistics(profileName="
            + profileName2
            + ", gameMode="
            + gameMode2
            + ", skyblockLevel="
            + skyblockLevel2
            + ", playtime="
            + playtime2
            + ", playtimeReadAt="
            + playtimeReadAt2
            + ", trackedPlaytime="
            + trackedPlaytime2
            + ", macroPlaytime="
            + macroPlaytime2
            + ", skills="
            + skills2
            + ", collections="
            + collections2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.profileName == null ? 0 : this.profileName.hashCode();
         idx = idx * 31 + (this.gameMode == null ? 0 : this.gameMode.hashCode());
         idx = idx * 31 + (this.skyblockLevel == null ? 0 : this.skyblockLevel.hashCode());
         idx = idx * 31 + (this.playtime == null ? 0 : this.playtime.hashCode());
         idx = idx * 31 + (this.playtimeReadAt == null ? 0 : this.playtimeReadAt.hashCode());
         idx = idx * 31 + this.trackedPlaytime.hashCode();
         idx = idx * 31 + this.macroPlaytime.hashCode();
         idx = idx * 31 + this.skills.hashCode();
         return idx * 31 + this.collections.hashCode();
      }

      public final void setPlaytimeReadAt(Long playtimeReadAt2) {
         this.playtimeReadAt = playtimeReadAt2;
      }

      public final Integer getSkyblockLevel() {
         return this.skyblockLevel;
      }

      public final void setProfileName(String profileName2) {
         this.profileName = profileName2;
      }

      public final String getProfileName() {
         return this.profileName;
      }

      public final void setGameMode(PlaytimeStatsTracker.IronmanKind gameMode2) {
         this.gameMode = gameMode2;
      }
   }

   public static final class MacroPlaytime {
      public final String text;
      public final String secondaryText;
      public long timestamp;

      public MacroPlaytime(String text2, String secondaryText2, long timestamp2) {
         this.text = text2;
         this.secondaryText = secondaryText2;
         this.timestamp = timestamp2;
      }

      public final String getText() {
         return this.text;
      }

      public final String getSecondaryText() {
         return this.secondaryText;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final void setTimestamp(long timestamp2) {
         this.timestamp = timestamp2;
      }

      @Override
      public String toString() {
         String text2 = this.text;
         String secondaryText2 = this.secondaryText;
         String str = KotlinStdlib.durationToString(this.timestamp);
         String text3 = secondaryText2;
         String text4 = text2;
         return "MacroPlaytime(location=" + text4 + ", macro=" + text3 + ", duration=" + str + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.text.hashCode();
         idx = idx * 31 + this.secondaryText.hashCode();
         return idx * 31 + KotlinReflectBridge.Duration_hashCode_impl(this.timestamp);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PlaytimeStatsTracker.MacroPlaytime)) {
            return false;
         } else {
            PlaytimeStatsTracker.MacroPlaytime macroPlaytime = (PlaytimeStatsTracker.MacroPlaytime)other;
            if (!Objects.equals(this.text, macroPlaytime.text)) {
               return false;
            } else {
               return (Objects.equals(this.secondaryText, macroPlaytime.secondaryText)) && (KotlinStdlib.durationEquals(this.timestamp, macroPlaytime.timestamp));
            }
         }
      }

      public MacroPlaytime(String str, String str2, long longVal, DefaultConstructorMarker defaultMarker) {
         this(str, str2, longVal);
      }
   }

   public static final class ConnectionStatistics {
      public final String serverAddress;
      public final String remoteAddress;
      public final PlaytimeStatsTracker.ProxyStatistics nebulaProxy;

      public ConnectionStatistics(String serverAddress2, String remoteAddress2, PlaytimeStatsTracker.ProxyStatistics nebulaProxy2) {
         this.serverAddress = serverAddress2;
         this.remoteAddress = remoteAddress2;
         this.nebulaProxy = nebulaProxy2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PlaytimeStatsTracker.ConnectionStatistics)) {
            return false;
         } else {
            PlaytimeStatsTracker.ConnectionStatistics connectionStatistics = (PlaytimeStatsTracker.ConnectionStatistics)other;
            if (!Objects.equals(this.serverAddress, connectionStatistics.serverAddress)) {
               return false;
            } else {
               return (Objects.equals(this.remoteAddress, connectionStatistics.remoteAddress)) && (Objects.equals(this.nebulaProxy, connectionStatistics.nebulaProxy));
            }
         }
      }

      @Override
      public String toString() {
         PlaytimeStatsTracker.ProxyStatistics nebulaProxy2 = this.nebulaProxy;
         String remoteAddress2 = this.remoteAddress;
         String serverAddress2 = this.serverAddress;
         return "ConnectionStatistics(serverAddress=" + serverAddress2 + ", remoteAddress=" + remoteAddress2 + ", nebulaProxy=" + nebulaProxy2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.serverAddress == null ? 0 : this.serverAddress.hashCode();
         idx = idx * 31 + (this.remoteAddress == null ? 0 : this.remoteAddress.hashCode());
         return idx * 31 + (this.nebulaProxy == null ? 0 : this.nebulaProxy.hashCode());
      }

      public final PlaytimeStatsTracker.ProxyStatistics getNebulaProxy() {
         return this.nebulaProxy;
      }

      public final String getRemoteAddress() {
         return this.remoteAddress;
      }

      public final String getServerAddress() {
         return this.serverAddress;
      }
   }

   public static final class SkillStatistics {
      public final int level;
      public final double currentLevelXp;

      public SkillStatistics(int level2, double currentLevelXp2) {
         this.level = level2;
         this.currentLevelXp = currentLevelXp2;
      }

      public final int getLevel() {
         return this.level;
      }

      public final double getCurrentLevelXp() {
         return this.currentLevelXp;
      }

      @Override
      public String toString() {
         double currentLevelXp2 = this.currentLevelXp;
         int level2 = this.level;
         return "SkillStatistics(level=" + level2 + ", currentLevelXp=" + currentLevelXp2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.level);
         return idx * 31 + Double.hashCode(this.currentLevelXp);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PlaytimeStatsTracker.SkillStatistics)) {
            return false;
         } else {
            PlaytimeStatsTracker.SkillStatistics skillStatistics = (PlaytimeStatsTracker.SkillStatistics)other;
            return !(this.level != skillStatistics.level) && (Double.compare(this.currentLevelXp, skillStatistics.currentLevelXp) == 0);
         }
      }
   }

   public static enum IronmanKind {
      IRONMAN("\u2672", "Ironman"),
      STRANDED("\u2600", "Stranded"),
      BINGO("\u24b7", "Bingo");

      public final String text;
      public final String secondaryText;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


      public final String getSecondaryText() {
         return this.secondaryText;
      }

      public final String getText() {
         return this.text;
      }

      private IronmanKind(String text2, String secondaryText2) {
         this.text = text2;
         this.secondaryText = secondaryText2;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }
   }

   public static final class AccountStatistics {
      public Integer networkLevel;
      public PlaytimeStatsTracker.NoneKind rank;
      public final PlaytimeStatsTracker.ConnectionStatistics connection;

      public final void setNetworkLevel(Integer networkLevel2) {
         this.networkLevel = networkLevel2;
      }

      public final void setRank(PlaytimeStatsTracker.NoneKind rank2) {
         this.rank = rank2;
      }

      public final Integer getNetworkLevel() {
         return this.networkLevel;
      }

      public final PlaytimeStatsTracker.NoneKind getRank() {
         return this.rank;
      }

      public AccountStatistics() {
         this(null, null, null, 7, null);
      }

      public AccountStatistics(Integer networkLevel2, PlaytimeStatsTracker.NoneKind rank2, PlaytimeStatsTracker.ConnectionStatistics connection2) {
         this.networkLevel = networkLevel2;
         this.rank = rank2;
         this.connection = connection2;
      }

      public AccountStatistics(Integer intVal, PlaytimeStatsTracker.NoneKind noneKind, PlaytimeStatsTracker.ConnectionStatistics connectionStatistics, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            intVal = null;
         }

         if ((idx & 2) != 0) {
            noneKind = null;
         }

         if ((idx & 4) != 0) {
            connectionStatistics = null;
         }

         this(intVal, noneKind, connectionStatistics);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PlaytimeStatsTracker.AccountStatistics)) {
            return false;
         } else {
            PlaytimeStatsTracker.AccountStatistics accountStatistics = (PlaytimeStatsTracker.AccountStatistics)other;
            if (!Objects.equals(this.networkLevel, accountStatistics.networkLevel)) {
               return false;
            } else {
               return !(this.rank != accountStatistics.rank) && (Objects.equals(this.connection, accountStatistics.connection));
            }
         }
      }

      @Override
      public String toString() {
         PlaytimeStatsTracker.ConnectionStatistics connection2 = this.connection;
         PlaytimeStatsTracker.NoneKind rank2 = this.rank;
         Integer networkLevel2 = this.networkLevel;
         return "AccountStatistics(networkLevel=" + networkLevel2 + ", rank=" + rank2 + ", connection=" + connection2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.networkLevel == null ? 0 : this.networkLevel.hashCode();
         idx = idx * 31 + (this.rank == null ? 0 : this.rank.hashCode());
         return idx * 31 + (this.connection == null ? 0 : this.connection.hashCode());
      }

      public final PlaytimeStatsTracker.ConnectionStatistics getConnection() {
         return this.connection;
      }
   }

   public static enum NoneKind {
      NONE,
      VIP,
      MVP,
      MVP_PLUS_PLUS;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   

   public static final class ProxyStatistics {
      public final String name;
      public final String host;
      public final int port;
      public final ProxyProtocol type;

      public final ProxyProtocol getType() {
         return this.type;
      }

      public final String getName() {
         return this.name;
      }

      public ProxyStatistics(String name2, String host2, int port2, ProxyProtocol type2) {
         this.name = name2;
         this.host = host2;
         this.port = port2;
         this.type = type2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PlaytimeStatsTracker.ProxyStatistics)) {
            return false;
         } else {
            PlaytimeStatsTracker.ProxyStatistics proxyStatistics = (PlaytimeStatsTracker.ProxyStatistics)other;
            if (!Objects.equals(this.name, proxyStatistics.name)) {
               return false;
            } else if (!Objects.equals(this.host, proxyStatistics.host)) {
               return false;
            } else {
               return !(this.port != proxyStatistics.port) && (this.type == proxyStatistics.type);
            }
         }
      }

      @Override
      public String toString() {
         ProxyProtocol type2 = this.type;
         int port2 = this.port;
         String host2 = this.host;
         String name2 = this.name;
         return "ProxyStatistics(name=" + name2 + ", host=" + host2 + ", port=" + port2 + ", type=" + type2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         idx = idx * 31 + this.host.hashCode();
         idx = idx * 31 + Integer.hashCode(this.port);
         return idx * 31 + this.type.hashCode();
      }

      public final String getHost() {
         return this.host;
      }

      public final int getPort() {
         return this.port;
      }
   }
}
