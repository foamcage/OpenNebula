package zip.nebula.client.feature.economy.auction;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.network.dto.feature.AuctionInfo;
import zip.nebula.client.network.packet.SkyBlockSyncPackets.AuctionInfoHintPacket;
import zip.nebula.client.network.packet.SkyBlockSyncPackets.AuctionInfoPacket;
import zip.nebula.client.network.ws.BackendConnectionManager;
import zip.nebula.client.skyblock.item.HypixelItemNbtParser;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BinAuctionChatTracker {
   public static final BinAuctionChatTracker INSTANCE = new BinAuctionChatTracker();
   public static ItemStack lastListedItem;
   public static Double lastListedPrice;
   public static Set reportedAuctionIds = new LinkedHashSet();

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (receive.getMessage().getString().startsWith("BIN Auction started for")) {
         if (lastListedItem == null) {
            return;
         }

         AuctionInfo auctionInfo = BinAuctionChatTracker.AuctionItemParser.parseAuctionInfo(
            lastListedItem, MinecraftAccessor.getPlayer().getName().getString(), lastListedPrice, true
         );
         if (auctionInfo == null) {
            return;
         }

         this.reportActiveAuctions(CollectionsKt.listOf(auctionInfo));
      }

      MatchResult match = KotlinStringUtils.regexFind(new Regex("^(.+) created a BIN auction for (.+) at (.+) coins!$"), receive.getMessage().getString());
      if (match != null) {
         String str = KotlinStdlib.substringAfter(StringsKt.trim((String)match.getGroupValues().get(1)).toString(), " ", null, 2);
         if (!Objects.equals(str, MinecraftAccessor.getPlayer().getName().getString())) {
            this.reportListedItemName(str);
         }
      }
   }

   @Subscribe
   public final void onInventoryUpdated(InventoryEvent.InventoryUpdated inventoryUpdated) {
      ScreenSyncTracker.NamedEntry inventory = inventoryUpdated.getInventory();
      if (inventory.isEnabled()) {
         this.scanManageAuctionsScreen(inventory);
      }
   }

   private void reportActiveAuctions(List list) {
      if (!list.isEmpty()) {
         BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new AuctionInfoPacket(list));
      }
   }

   private void scanManageAuctionsScreen(ScreenSyncTracker.NamedEntry namedEntry) {
      if (Objects.equals(namedEntry.getText(), "Manage Auctions")) {
         List list = new ArrayList();
         int idx = 10;

         for (int i = namedEntry.getPrimaryCount() - 10; idx < i; idx++) {
            ItemStack stack = (ItemStack)namedEntry.getLookupMap().get(idx);
            if (stack == null) {
               break;
            }

            ItemStack stack2 = stack;
            AuctionInfo auctionInfo = BinAuctionChatTracker.AuctionItemParser.parseAuctionInfoDefault(stack2, null, null, false, 7, null);
            if (auctionInfo != null) {
               AuctionInfo auctionInfo2 = auctionInfo;
               if (!reportedAuctionIds.contains(idx)) {
                  reportedAuctionIds.add(idx);
                  list.add(auctionInfo2);
               }
            }
         }

         this.reportActiveAuctions(list);
      } else if (Objects.equals(namedEntry.getText(), "Auctions Browser")
         || namedEntry.getText().startsWith("Auctions:")) {
         List list2 = new ArrayList();

         for (int j = 1; j < 5; j++) {
            for (int k = 2; k < 8; k++) {
               int index = j * 9 + k;
               ItemStack stack3 = (ItemStack)namedEntry.getLookupMap().get(index);
               if (stack3 == null) {
                  break;
               }

               ItemStack stack4 = stack3;
               AuctionInfo auctionInfo3 = BinAuctionChatTracker.AuctionItemParser.parseAuctionInfoDefault(stack4, null, null, false, 7, null);
               if (auctionInfo3 != null) {
                  AuctionInfo auctionInfo4 = auctionInfo3;
                  if (!reportedAuctionIds.contains(index)) {
                     reportedAuctionIds.add(index);
                     list2.add(auctionInfo4);
                  }
               }
            }
         }

         this.reportActiveAuctions(list2);
      }
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      ScreenSyncTracker.NamedEntry inventory = inventoryOpened.getInventory();
      reportedAuctionIds = new LinkedHashSet();
      if (Objects.equals(inventory.getText(), "Create BIN Auction")) {
         ItemStack stack = (ItemStack)inventory.getLookupMap().get(13);
         if (stack == null) {
            return;
         }

         ItemStack stack2 = stack;
         if (!Objects.equals(stack2.getDisplayName().getString(), "[Click an item in your inventory!]")) {
            lastListedItem = stack2;
         }

         stack = (ItemStack)inventory.getLookupMap().get(31);
         if (stack == null) {
            return;
         }

         ItemStack stack3 = stack;
         CharSequence text = stack3.getDisplayName().getString();
         String[] strs = new String[]{" "};
         lastListedPrice = StringsKt.toDoubleOrNull(
            ((String)KotlinStdlib.splitStrings(text, strs, false, 0, 6).get(2)).replace(",", "")
         );
      }

      this.scanManageAuctionsScreen(inventory);
   }

   private void reportListedItemName(String str) {
      if (str.length() != 0) {
         BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new AuctionInfoHintPacket(str));
      }
   }

   public final static class AuctionItemParser {
      public static final AuctionInfo parseAuctionInfo(ItemStack stack, String str, Double doubleVal, boolean flag) {
         String text = str;
         if (str == null) {
            Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
            Iterator it = iterable.iterator();

            text = null;
            while (it.hasNext()) {

               Object obj = it.next();
               String text2 = (String)obj;
               if (text2.startsWith("Seller: ")) {
                  text = (String)obj;
                  break;
               }
            }

            if (text == null) {
               return null;
            }

            String text3 = text;
            text = KotlinStringUtils.substringAfterLast(text3, " ");
         }

         String text4 = text;
         if (Objects.equals(text4, "Refreshing...")) {
            return null;
         } else {
            double value;
            if (doubleVal != null) {
               value = doubleVal;
            } else {
               Iterable iterable2 = SkyBlockItemUtils.resolveItems(stack);
               Iterator it2 = iterable2.iterator();

               text = null;
               while (it2.hasNext()) {

                  Object item = it2.next();
                  String text5 = (String)item;
                  if (text5.startsWith("Buy it now: ")) {
                     text = (String)item;
                     break;
                  }
               }

               if (text == null) {
                  return null;
               }

               String text6 = text;
               CharSequence text7 = text6;
               String[] strs = new String[]{" "};
               Double parsedDouble = StringsKt.toDoubleOrNull(
                  ((String)KotlinStdlib.splitStrings(text7, strs, false, 0, 6).get(3)).replace(",", "")
               );
               if (parsedDouble == null) {
                  return null;
               }

               value = parsedDouble;
            }

            double value2 = value;
            int count = stack.getCount();
            if (Objects.equals(stack.getDisplayName().getString(), "[AUCTION FOR ITEM:]")) {
               List list = SkyBlockItemUtils.resolveItems(stack);
               byte sizeDp = 1;
               if (sizeDp < list.size()) {
                  text = (String)list.get(sizeDp);
               } else {
                  text = "NO NAME FOUND!";
               }

               text = NebulaRuntime.parseTextSecondary(text);
            } else {
               text = StringsKt.removeSuffix(StringsKt.removePrefix(stack.getDisplayName().getString(), "["), "]");
            }

            String text8 = text;
            CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
            if (compoundTag != null) {
               CompoundTag compoundTag2 = compoundTag.copy();
               if (compoundTag2 != null) {
                  CompoundTag compoundTag3 = compoundTag2;
                  return new AuctionInfo(text4, value2, HypixelItemNbtParser.resolveCount(compoundTag3, count, text8), flag);
               }
            }

            return null;
         }
      }

      public static AuctionInfo parseAuctionInfoDefault(ItemStack stack, String str, Double doubleVal, boolean flag, int idx, Object obj) {
         if ((idx & 1) != 0) {
            str = null;
         }

         if ((idx & 2) != 0) {
            doubleVal = null;
         }

         if ((idx & 4) != 0) {
            flag = false;
         }

         return parseAuctionInfo(stack, str, doubleVal, flag);
      }
   }
}
