package zip.nebula.client.skyblock.tab;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.PacketEvents.PostPacketProcessEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.util.kotlin.MultisetDiff;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.network.protocol.game.ClientboundResetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
public final class TabListStateTracker {
   public static final TabListStateTracker INSTANCE = new TabListStateTracker();
   public static boolean ENABLED = true;
   public static boolean enabled;
   public static boolean primaryEnabled;
   public static List items = CollectionsKt.emptyList();
   public static List primaryItems = CollectionsKt.emptyList();
   public static List secondaryItems = CollectionsKt.emptyList();
   public static TabListStateTracker.Sidebar nestedState;
   public static final Comparator ENTRY_COMPARATOR = Comparator.comparing(((java.util.function.Function) playerScoreEntry -> TabListStateTracker.resolveIndex((PlayerScoreEntry) playerScoreEntry)))
      .reversed()
      .thenComparing(((java.util.function.Function) playerScoreEntry -> TabListStateTracker.resolveText((PlayerScoreEntry) playerScoreEntry)), StringsKt.getCASE_INSENSITIVE_ORDER(StringCompanionObject.INSTANCE));

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   public final void onPostPacketProcessEvent(PostPacketProcessEvent postPacketProcessEvent) {
      if (ENABLED) {
         ENABLED = false;
         TabListStateTracker.Sidebar sidebar = this.resolveTarget();
         if (!Objects.equals(sidebar, nestedState)) {
            nestedState = sidebar;
         }

         List list = sidebar != null ? sidebar.getLines() : null;
         if (list == null) {
            list = CollectionsKt.emptyList();
         }

         Iterable iterable = list;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            TabListStateTracker.SidebarLine sidebarLine = (TabListStateTracker.SidebarLine)item;
            list2.add(sidebarLine.getName().getString());
         }

         List list3 = (List)list2;
         if (!Objects.equals(list3, items)) {
            items = list3;
            Iterable iterable2 = list3;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

            for (Object item2 : iterable2) {
               String str = (String)item2;
               list4.add(NebulaRuntime.parseTextSecondary(str));
            }

            List list5 = (List)list4;
            if (!Objects.equals(list5, secondaryItems)) {
               secondaryItems = list5;
            }

            enabled = true;
         }
      }
   }

   public final List getItems() {
      return items;
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      {
         Object _swTarget = post.getPacket();
         if (_swTarget instanceof ClientboundSetObjectivePacket || _swTarget instanceof ClientboundSetDisplayObjectivePacket || _swTarget instanceof ClientboundSetScorePacket || _swTarget instanceof ClientboundResetScorePacket || _swTarget instanceof ClientboundSetPlayerTeamPacket) {
      ENABLED = true;
      }
      }
   }

   public static final Integer resolveIndex(PlayerScoreEntry playerScoreEntry) {
      return playerScoreEntry.value();
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      primaryEnabled = true;
      enabled = enabled || !items.isEmpty();
      items = CollectionsKt.emptyList();
      secondaryItems = CollectionsKt.emptyList();
      nestedState = null;
      ENABLED = true;
   }

   @Subscribe(
      priority = 2147483646
   )
   public final void onPostPacketProcessEventAlt(PostPacketProcessEvent postPacketProcessEvent) {
      if (enabled) {
         enabled = false;
         List list = primaryItems;
         primaryItems = items;
         TabListLineChanges tabListLineChanges = MultisetDiff.diffLists(list, items, primaryEnabled);
         primaryEnabled = false;
         if (!tabListLineChanges.getChanged().isEmpty() || !tabListLineChanges.getRemoved().isEmpty() || tabListLineChanges.isOrderChanged()) {
            new ScoreboardUpdateEvent(tabListLineChanges.getChanged(), tabListLineChanges.getRemoved(), tabListLineChanges.isOrderChanged()).postEvent();
         }
      }
   }

   private TabListStateTracker.Sidebar resolveTarget() {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         Scoreboard scoreboard = level.getScoreboard();
         if (scoreboard != null) {
            Scoreboard scoreboard2 = scoreboard;
            Objective objective = null;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               String scoreboardName = player.getScoreboardName();
               if (scoreboardName != null) {
                  PlayerTeam playersTeam = scoreboard2.getPlayersTeam(scoreboardName);
                  if (playersTeam != null) {
                     TeamColor teamColor = (TeamColor)playersTeam.getColor().orElse(null);
                     DisplaySlot displaySlot = teamColor != null ? teamColor.displaySlot() : null;
                     if (displaySlot != null) {
                        objective = scoreboard2.getDisplayObjective(displaySlot);
                     }
                  }

                  if (objective == null) {
                     objective = scoreboard2.getDisplayObjective(DisplaySlot.SIDEBAR);
                  }

                  if (objective == null) {
                     return null;
                  }

                  NumberFormat numberFormat = objective.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
                  Iterable iterable = scoreboard2.listPlayerScores(objective);
                  Collection list = new ArrayList();

                  for (Object item : iterable) {
                     PlayerScoreEntry playerScoreEntry = (PlayerScoreEntry)item;
                     if (!playerScoreEntry.isHidden()) {
                        list.add(item);
                     }
                  }

                  iterable = CollectionsKt.take(CollectionsKt.sortedWith((List)list, ENTRY_COMPARATOR), 15);
                  list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

                  for (Object item2 : iterable) {
                     PlayerScoreEntry playerScoreEntry2 = (PlayerScoreEntry)item2;
                     PlayerTeam playersTeam2 = scoreboard2.getPlayersTeam(playerScoreEntry2.owner());
                     Component component = playerScoreEntry2.ownerName();
                     list.add(new TabListStateTracker.SidebarLine(PlayerTeam.formatNameForTeam(playersTeam2, component), playerScoreEntry2.formatValue(numberFormat)));
                  }

                  List list2 = (List)list;
                  return new TabListStateTracker.Sidebar(objective.getDisplayName(), list2);
               }
            }

            return null;
         }
      }

      return null;
   }

   public final List getSecondaryItems() {
      return secondaryItems;
   }

   public final TabListStateTracker.Sidebar getNestedState() {
      return nestedState;
   }

   public static final String resolveText(PlayerScoreEntry playerScoreEntry) {
      return playerScoreEntry.owner();
   }

   public static final class SidebarLine {
      public final Component name;
      public final Component score;

      public SidebarLine(Component name2, Component score2) {
         this.name = name2;
         this.score = score2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TabListStateTracker.SidebarLine)) {
            return false;
         } else {
            TabListStateTracker.SidebarLine sidebarLine = (TabListStateTracker.SidebarLine)other;
            return (Objects.equals(this.name, sidebarLine.name)) && (Objects.equals(this.score, sidebarLine.score));
         }
      }

      @Override
      public String toString() {
         return "SidebarLine(name=" + this.name + ", score=" + this.score + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         return idx * 31 + this.score.hashCode();
      }

      public final Component getName() {
         return this.name;
      }

      public final Component getScore() {
         return this.score;
      }
   }

   public static final class Sidebar {
      public final Component title;
      public final List lines;

      public final Component getTitle() {
         return this.title;
      }

      public final List getLines() {
         return this.lines;
      }

      public Sidebar(Component title2, List lines2) {
         this.title = title2;
         this.lines = lines2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TabListStateTracker.Sidebar)) {
            return false;
         } else {
            TabListStateTracker.Sidebar sidebar = (TabListStateTracker.Sidebar)other;
            return (Objects.equals(this.title, sidebar.title)) && (Objects.equals(this.lines, sidebar.lines));
         }
      }

      @Override
      public String toString() {
         return "Sidebar(title=" + this.title + ", lines=" + this.lines + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.title.hashCode();
         return idx * 31 + this.lines.hashCode();
      }
   }
}
