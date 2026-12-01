package zip.nebula.client.skyblock.tab;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.Optionull;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.PacketEvents.PostPacketProcessEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.mixins.hud.MixinPlayerTabOverlay;
import zip.nebula.client.util.kotlin.MultisetDiff;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
public final class TabListManager {
   public static final TabListManager INSTANCE = new TabListManager();
   public static boolean entriesDirty = true;
   public static boolean headerFooterDirty = true;
   public static boolean pendingChangeDispatch;
   public static boolean resetSinceLastDispatch;
   public static List currentEntries = CollectionsKt.emptyList();
   public static List currentDisplayComponents = CollectionsKt.emptyList();
   public static List previousEntries = CollectionsKt.emptyList();
   public static Component previousHeader;
   public static Component previousFooter;
   public static List strippedLines = CollectionsKt.emptyList();
   public static Component currentHeader;
   public static Component currentFooter;
   public static final Set RELEVANT_INFO_ACTIONS;
   public static final Comparator TAB_ENTRY_COMPARATOR = Comparator.comparingInt(((java.util.function.ToIntFunction) playerInfo -> TabListManager.getNegatedTabOrder((PlayerInfo) playerInfo)))
      .thenComparingInt(((java.util.function.ToIntFunction) playerInfo -> TabListManager.getSpectatorSortOrder((PlayerInfo) playerInfo)))
      .thenComparing(((java.util.function.Function) playerInfo -> TabListManager.getTeamSortKey((PlayerInfo) playerInfo)))
      .thenComparing(((java.util.function.Function) playerInfo -> TabListManager.extractProfileName((PlayerInfo) playerInfo)), ((java.util.Comparator) (str, str2) -> TabListManager.compareNamesIgnoreCase((java.lang.String) str, (java.lang.String) str2)));

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      resetSinceLastDispatch = true;
      pendingChangeDispatch = pendingChangeDispatch || !currentEntries.isEmpty() || currentHeader != null || currentFooter != null;
      currentEntries = CollectionsKt.emptyList();
      currentDisplayComponents = CollectionsKt.emptyList();
      strippedLines = CollectionsKt.emptyList();
      currentHeader = null;
      currentFooter = null;
      entriesDirty = true;
      headerFooterDirty = true;
   }

   public final Component getCurrentFooter() {
      return currentFooter;
   }

   public static final String extractProfileName(PlayerInfo playerInfo) {
      return playerInfo.getProfile().name();
   }

   public static final int getSpectatorSortOrder(PlayerInfo playerInfo) {
      return playerInfo.getGameMode() == GameType.SPECTATOR ? 1 : 0;
   }

   public final List getCurrentEntries() {
      return currentEntries;
   }

   public final List getDungeonTabEntries() {
      List currentEntries2 = this.getCurrentEntries();
      return currentEntries2.size() > 18
            && (((Component)((Pair)currentEntries2.get(0)).getSecond()).getString()).contains("Party (")
         ? currentEntries2
         : null;
   }

   public static final String extractTeamName(PlayerTeam playerTeam) {
      return playerTeam.getName();
   }

   public final List getCurrentDisplayComponents() {
      return currentDisplayComponents;
   }

   public static final String getTeamSortKey(PlayerInfo playerInfo) {
      return (String)Optionull.mapOrDefault(playerInfo.getTeam(), ((java.util.function.Function) playerTeam -> TabListManager.extractTeamName((PlayerTeam) playerTeam)), "");
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   public final void onPostPacketProcessEvent(PostPacketProcessEvent postPacketProcessEvent) {
      if (entriesDirty) {
         entriesDirty = false;
         List list;
         if (MinecraftAccessor.getLevel() == null) {
            list = CollectionsKt.emptyList();
         } else {
            ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
            Collection collection = connection != null ? connection.getListedOnlinePlayers() : null;
            if (collection == null) {
               collection = CollectionsKt.emptyList();
            }

            Iterable iterable = CollectionsKt.sortedWith(collection, TAB_ENTRY_COMPARATOR);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               PlayerInfo playerInfo = (PlayerInfo)item;
               list2.add(TuplesKt.to(playerInfo, MinecraftAccessor.getInstance().gui.hud.getTabList().getNameForDisplay(playerInfo).copy()));
            }

            list = (List)list2;
         }

         List list3 = list;
         if (!Objects.equals(list3, currentEntries)) {
            currentEntries = list3;
            Iterable iterable2 = list3;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

            for (Object item2 : iterable2) {
               Pair pair = (Pair)item2;
               list4.add((MutableComponent)pair.getSecond());
            }

            currentDisplayComponents = (List)list4;
            Iterable iterable3 = currentDisplayComponents;
            Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));

            for (Object item3 : iterable3) {
               Component component = (Component)item3;
               list5.add(NebulaRuntime.parseTextSecondary(component.getString()));
            }

            List list6 = (List)list5;
            if (!Objects.equals(list6, strippedLines)) {
               strippedLines = list6;
            }

            pendingChangeDispatch = true;
         }
      }

      if (headerFooterDirty) {
         headerFooterDirty = false;
         MixinPlayerTabOverlay tabList = (MixinPlayerTabOverlay)MinecraftAccessor.getInstance().gui.hud.getTabList();
         MutableComponent mutableComponent;
         if (MinecraftAccessor.getLevel() == null) {
            mutableComponent = null;
         } else {
            Component header = tabList.getHeader();
            mutableComponent = header != null ? header.copy() : null;
         }

         MutableComponent mutableComponent2 = mutableComponent;
         if (MinecraftAccessor.getLevel() == null) {
            mutableComponent = null;
         } else {
            Component footer = tabList.getFooter();
            mutableComponent = footer != null ? footer.copy() : null;
         }

         MutableComponent mutableComponent3 = mutableComponent;
         if (!Objects.equals(mutableComponent2, currentHeader) || !Objects.equals(mutableComponent3, currentFooter)) {
            currentHeader = mutableComponent2;
            currentFooter = mutableComponent3;
            pendingChangeDispatch = true;
         }
      }
   }

   static {
      Action[] actions = new Action[]{Action.ADD_PLAYER, Action.UPDATE_GAME_MODE, Action.UPDATE_LISTED, Action.UPDATE_DISPLAY_NAME, Action.UPDATE_LIST_ORDER};
      RELEVANT_INFO_ACTIONS = SetsKt.setOf(actions);
   }

   public static final int getNegatedTabOrder(PlayerInfo playerInfo) {
      return -playerInfo.getTabListOrder();
   }

   @Subscribe(
      priority = 2147483646
   )
   public final void onPostPacketProcessEventAlt(PostPacketProcessEvent postPacketProcessEvent) {
      if (pendingChangeDispatch) {
         pendingChangeDispatch = false;
         Iterable iterable = previousEntries;
         boolean flag = false;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            Pair pair = (Pair)item;
            list.add((Component)pair.getSecond());
         }

         List list2 = (List)list;
         TabListLineChanges tabListLineChanges = MultisetDiff.diffLists(list2, currentDisplayComponents, resetSinceLastDispatch);
         Iterable iterable2 = previousEntries;
         Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item2 : iterable2) {
            Pair pair2 = (Pair)item2;
            list3.add(((PlayerInfo)pair2.getFirst()).getProfile().id());
         }

         List list4 = (List)list3;
         iterable2 = currentEntries;
         List list5 = list4;
         list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item3 : iterable2) {
            Pair pair3 = (Pair)item3;
            list3.add(((PlayerInfo)pair3.getFirst()).getProfile().id());
         }

         flag = !Objects.equals(list5, (List)list3);
         TabListUpdateEvent tabListUpdateEvent = new TabListUpdateEvent(
            tabListLineChanges.getChanged(),
            tabListLineChanges.getRemoved(),
            flag,
            currentHeader,
            currentFooter,
            !Objects.equals(previousHeader, currentHeader) || resetSinceLastDispatch && currentHeader != null,
            !Objects.equals(previousFooter, currentFooter) || resetSinceLastDispatch && currentFooter != null
         );
         resetSinceLastDispatch = false;
         previousEntries = currentEntries;
         previousHeader = currentHeader;
         previousFooter = currentFooter;
         if (tabListUpdateEvent.isState() || tabListUpdateEvent.isPrimaryEnabled() || tabListUpdateEvent.isSecondaryEnabled()) {
            tabListUpdateEvent.postEvent();
         }
      }
   }

   public static final int compareNamesIgnoreCase(String str, String str2) {
      return StringsKt.compareTo(str, str2, true);
   }

   public final Component getCurrentHeader() {
      return currentHeader;
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      if (packet instanceof ClientboundPlayerInfoUpdatePacket) {
      Iterable iterable = ((ClientboundPlayerInfoUpdatePacket)packet).actions();
      boolean flag = false;
      boolean matched;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched = false;
            } else {
               Iterator it = iterable.iterator();

               matched = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  Action action = (Action)obj;
                  if (RELEVANT_INFO_ACTIONS.contains(action)) {
                     matched = true;
                     break;
                  }
               }
            }
      if (matched) {
               entriesDirty = true;
            }
      } else if (packet instanceof ClientboundPlayerInfoRemovePacket || packet instanceof ClientboundSetPlayerTeamPacket) {
      entriesDirty = true;
      } else if (packet instanceof ClientboundTabListPacket) {
      headerFooterDirty = true;
      }
   }

   public final List getStrippedLines() {
      return strippedLines;
   }
}
