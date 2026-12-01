package zip.nebula.client.feature.economy.auction;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SignInputHelper;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

/** Extracted helper routines for {@link AuctionListingManager}. */
final class AuctionListingTasks {
    private AuctionListingTasks() {}

    static void updateAuctionSelected(AuctionListingManager self) {
      if (AuctionListingManager.secondaryEntry == null) {
         self.updateFallbackEntry("No auction selected for delisting.");
      } else {
         AuctionListingManager.AuctionEntry auctionEntry = AuctionListingManager.secondaryEntry;
         if (self.shouldManageAuctions()) {
            if (!AuctionListingManager.altActive) {
               String[] strs = new String[]{"Previous Page"};
               Integer intVal = self.resolveCount(45, strs);
               if (intVal != null) {
                  int idx = intVal.intValue();
                  AuctionListingManager.applyWithDefaults(AuctionListingManager.INSTANCE, idx, null, null, 6, null);
                  return;
               }

               AuctionListingManager.altActive = true;
            }

            List list = self.resolveItems();
            int index = 0;
            int index2 = 0;
            Iterator it = list.iterator();

            int index3;
            index3 = -1;
            while (it.hasNext()) {

               Object obj = it.next();
               ItemStack stack = (ItemStack)obj;
               if (AuctionListingManager.INSTANCE.matchesItemStackAlt(stack, auctionEntry)) {
                  index3 = index2;
                  break;
               }

               index2++;
            }

            Integer intVal2 = index3;
            index = intVal2.intValue();
            Integer intVal3 = index >= 0 ? intVal2 : null;
            if (intVal3 != null) {
               index = intVal3.intValue();
               AuctionListingManager.applyWithDefaults(AuctionListingManager.INSTANCE, index, null, null, 6, null);
               return;
            }

            String[] strs2 = new String[]{"Next Page"};
            intVal3 = self.resolveCount(53, strs2);
            if (intVal3 != null) {
               index = intVal3.intValue();
               AuctionListingManager.applyWithDefaults(AuctionListingManager.INSTANCE, index, null, null, 6, null);
               return;
            }

            self.updateFallbackEntry("The selected auction is no longer in the auction manager.");
         } else if (!Objects.equals(self.resolveText(), "BIN Auction View") && !Objects.equals(self.resolveText(), "Auction View")) {
            if (self.resolveText().contains("Confirm")
               && !Objects.equals(self.resolveText(), "Confirm BIN Auction")
               && !Objects.equals(self.resolveText(), "Confirm Purchase")) {
               if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
                  self.updateFallbackEntry("Inventory filled up before confirming the cancellation.");
                  return;
               }

               String[] strs3 = new String[]{"Confirm", "Confirm Cancellation"};
               if (!self.canHandleCount(11, strs3)) {
                  return;
               }

               self.updateCount(11, ((kotlin.jvm.functions.Function0) () -> AuctionListingManager.shouldCount(auctionEntry)), ((kotlin.jvm.functions.Function0) () -> AuctionListingManager.resolveCount(auctionEntry)));
            } else {
               self.updateAuctionHouse();
            }
         } else {
            ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(self.resolveItems(), 13);
            if (orNull == null) {
               return;
            }

            ItemStack stack2 = orNull;
            if (!self.matchesItemStack(stack2, auctionEntry.getReturnedStack())) {
               self.updateFallbackEntry("The opened auction contains a different item.");
               return;
            }

            if (self.matchesItemStackAuxiliary((ItemStack)CollectionsKt.getOrNull(self.resolveItems(), 31))) {
               boolean matched = auctionEntry.isSold() || self.matchesItemStackAlt(stack2);
               if (!matched && SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
                  self.updateFallbackEntry("Inventory filled up before claiming the auction.");
                  return;
               }

               self.updateCount(31, ((kotlin.jvm.functions.Function0) () -> AuctionListingManager.shouldFallbackActive(matched, auctionEntry)), ((kotlin.jvm.functions.Function0) () -> AuctionListingManager.resolveEnabled(matched)));
            } else {
               String[] strs4 = new String[]{"Cancel Auction", "Cancel BIN Auction"};
               if (!self.canHandleCount(33, strs4)) {
                  return;
               }

               if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
                  self.updateFallbackEntry("Inventory filled up before cancelling the auction.");
                  return;
               }

               self.updateCount(33, ((kotlin.jvm.functions.Function0) () -> AuctionListingManager.shouldConfirm(auctionEntry)), ((kotlin.jvm.functions.Function0) () -> AuctionListingManager.resolveCountSecondary(auctionEntry)));
            }
         }
      }
   }

    static void updateItemSelected(AuctionListingManager self) {
      if (AuctionListingManager.extraEntry == null) {
         self.updateFallbackEntry("No item selected for listing.");
      } else {
         AuctionListingManager.ListingItem listingItem = AuctionListingManager.extraEntry;
         Long price = listingItem.getPrice();
         if (price != null) {
            long val = price;
            if (!Objects.equals(self.resolveAltEntrySecondary(), AuctionListingManager.SecondaryContract.HandSpec.INSTANCE) && val < AuctionListingManager.fallbackEntry.getMinimumListingPrice()) {
               NebulaChatLogger.logText(
                  "Auction Listing", "Skipping " + listingItem.getStack().getHoverName().getString() + ", its BIN price is below the minimum listing price."
               );
               AuctionListingManager.entriesList.remove(0);
               AuctionListingManager.extraEntry = null;
               AuctionListingManager.entry = AuctionListingManager.Phase.Inspecting;
            } else {
               label106: {
                  label105: {
                     if (self.shouldManageAuctions()) {
                        String[] strs = new String[]{"Create Auction", "Create BIN Auction"};
                        Integer intVal = self.resolveCount(48, strs);
                        if (intVal == null) {
                           return;
                        }

                        int idx = intVal;
                        if (self.matchesItemStackExtra((ItemStack)self.resolveItems().get(idx))) {
                           AuctionListingManager.extraEntry = null;
                           AuctionListingManager.entry = AuctionListingManager.Phase.Inspecting;
                        } else {
                           AuctionListingManager.applyWithDefaults(self, idx, null, null, 6, null);
                        }
                     } else if (Objects.equals(self.resolveText(), "Create Auction")) {
                        AuctionListingManager.applyWithDefaults(self, 48, null, null, 6, null);
                     } else if (Objects.equals(self.resolveText(), "Create BIN Auction")) {
                        ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(self.resolveItems(), 13);
                        if (orNull == null) {
                           return;
                        }

                        ItemStack stack = orNull;
                        if (!self.matchesItemStack(stack, listingItem.getStack())) {
                           if (self.matchesItemStack(stack)) {
                              if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
                                 self.updateFallbackEntry("Inventory is full, cannot remove the previous auction item.");
                                 return;
                              }

                              AuctionListingManager.applyWithDefaults(self, 13, ((kotlin.jvm.functions.Function0) () -> AuctionListingManager.matchesItemStackSecondary(stack)), null, 4, null);
                              return;
                           }

                           Integer intVal2 = self.resolveCountSecondaryAlt(listingItem.getStack());
                           if (intVal2 != null) {
                              int index = intVal2;
                              AuctionListingManager.applyWithDefaults(self, index, ((kotlin.jvm.functions.Function0) () -> AuctionListingManager.canHandleEntry(listingItem)), null, 4, null);
                              return;
                           }

                           self.updateFallbackEntry("The selected item is no longer in your inventory.");
                           return;
                        }

                        price = self.extractTimestamp((ItemStack)CollectionsKt.getOrNull(self.resolveItems(), 31));
                        if (price == null) {
                           break label106;
                        }

                        if (price != val) {
                           break label106;
                        }

                        Integer intVal3 = self.resolveCountAltAlt((ItemStack)CollectionsKt.getOrNull(self.resolveItems(), 33));
                        int durationHours = AuctionListingManager.fallbackEntry.getDurationHours();
                        if (intVal3 == null) {
                           break label105;
                        }

                        if (intVal3 != durationHours) {
                           break label105;
                        }

                        AuctionListingManager.applyWithDefaults(self, 29, null, null, 6, null);
                     } else if (Objects.equals(self.resolveText(), "Auction Duration")) {
                        self.updateText(16, String.valueOf(AuctionListingManager.fallbackEntry.getDurationHours()));
                     } else if (Objects.equals(self.resolveText(), "Confirm BIN Auction")) {
                        self.updateCount(11, ((kotlin.jvm.functions.Function0) () -> AuctionListingManager.shouldBinAuction(listingItem, val)), ((kotlin.jvm.functions.Function0) AuctionListingManager::removeEntriesList));
                     } else {
                        self.updateAuctionHouse();
                     }

                     return;
                  }

                  AuctionListingManager.applyWithDefaults(self, 33, null, null, 6, null);
                  return;
               }

               self.updateText(31, String.valueOf(val));
            }
         }
      }
   }

    static void updateEntriesList(AuctionListingManager self, boolean flag) {
      Object obj = null;
      if (AuctionListingManager.entriesList.isEmpty() && AuctionListingManager.secondaryEntriesList.isEmpty()) {
         self.updateFallbackEntry();
      } else {
         Iterable intRange = new IntRange(0, 35);
         boolean matched;
         if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
            matched = true;
         } else {
            Iterator it = intRange.iterator();

            matched = true;
            while (it.hasNext()) {

               int idx = ((IntIterator)it).nextInt();
               if (MinecraftAccessor.getPlayer().getInventory().getItem(idx).isEmpty()) {
                  matched = false;
                  break;
               }
            }
         }

         boolean matched2 = matched;
         if (matched2 && flag) {
            self.updateFallbackEntry("Inventory and auction house are both full.");
         } else {
            ItemStack stack;
            if (self.shouldManageAuctions()) {
               Iterable iterable = self.resolveItems();
               Iterator it2 = iterable.iterator();

               obj = null;
               while (it2.hasNext()) {

                  Object item = it2.next();
                  ItemStack stack2 = (ItemStack)item;
                  if (AuctionListingManager.INSTANCE.matchesItemStackFallback(stack2) && AuctionListingManager.INSTANCE.matchesItemStackAlt(stack2)) {
                     obj = item;
                     break;
                  }
               }

               stack = (ItemStack)obj;
            } else {
               stack = null;
            }

            ItemStack stack3 = stack;
            if (stack3 != null) {
               self.updateSecondaryEntry(self.resolveEntryAlt(stack3));
            } else {
               if (matched2 && !AuctionListingManager.entriesList.isEmpty() && !flag) {
                  self.updateEntry();
               } else if (!matched2 && !AuctionListingManager.secondaryEntriesList.isEmpty()) {
                  self.updateSecondaryEntry((AuctionListingManager.AuctionEntry)CollectionsKt.first(AuctionListingManager.secondaryEntriesList));
               } else if (!AuctionListingManager.entriesList.isEmpty() && !flag) {
                  self.updateEntry();
               } else if (matched2) {
                  self.updateFallbackEntry("Inventory is full and there are no selected items to list.");
               } else {
                  self.updateFallbackEntry("Auction house is full and there are no selected auctions to delist.");
               }
            }
         }
      }
   }

    static void updateActive(AuctionListingManager self) {
      if (AuctionListingManager.active && AuctionListingManager.entriesList.isEmpty() && AuctionListingManager.secondaryEntriesList.isEmpty()) {
         self.updateFallbackEntry();
      } else if (AuctionListingManager.active && self.shouldBinAuction()) {
         self.updateEntriesList(true);
      } else if (self.shouldCreateAuction()) {
         if (!AuctionListingManager.active) {
            self.updateActiveSecondary();
         }

         if (AuctionListingManager.activeJob == null) {
            self.updateEntriesList(false);
         }
      } else if (!self.shouldManageAuctions()) {
         self.updateAuctionHouse();
      } else {
         String[] strs = new String[]{"Create Auction", "Create BIN Auction"};
         Integer intVal = self.resolveCount(48, strs);
         if (intVal != null) {
            int idx = intVal;
            if (!AuctionListingManager.active) {
               if (!AuctionListingManager.secondaryActive) {
                  strs = new String[]{"Previous Page"};
                  Integer intVal2 = self.resolveCount(45, strs);
                  if (intVal2 != null) {
                     int index = intVal2.intValue();
                     AuctionListingManager.applyWithDefaults(AuctionListingManager.INSTANCE, index, null, null, 6, null);
                     return;
                  }

                  AuctionListingManager.secondaryActive = true;
               }

               List list = AuctionListingManager.secondaryEntriesList;
               Iterable iterable = self.resolveItems();
               List list2 = list;
               Collection list3 = new ArrayList();

               for (Object item : iterable) {
                  ItemStack stack = (ItemStack)item;
                  if (AuctionListingManager.INSTANCE.matchesItemStackFallback(stack)) {
                     list3.add(item);
                  }
               }

               iterable = (List)list3;
               list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

               for (Object item2 : iterable) {
                  ItemStack stack2 = (ItemStack)item2;
                  list3.add(self.resolveEntryAlt(stack2));
               }

               list2.addAll((List)list3);
               strs = new String[]{"Next Page"};
               Integer intVal3 = self.resolveCount(53, strs);
               if (intVal3 != null) {
                  int index2 = intVal3.intValue();
                  AuctionListingManager.applyWithDefaults(AuctionListingManager.INSTANCE, index2, null, null, 6, null);
                  return;
               }

               self.updateActiveSecondary();
               if (AuctionListingManager.activeJob != null) {
                  return;
               }
            }

            self.updateEntriesList(self.matchesItemStackExtra((ItemStack)self.resolveItems().get(idx)));
         }
      }
   }

    static void updateActiveSecondary(AuctionListingManager self) {
      AuctionListingManager.active = true;
      AuctionListingManager.SecondaryContract.AltContract altContract = self.resolveAltEntry();
      if (altContract == null) {
         AuctionListingManager.secondaryEntriesList.clear();
      } else if (!Objects.equals(altContract, AuctionListingManager.SecondaryContract.DelistSpec.INSTANCE)) {
         if (altContract instanceof AuctionListingManager.SecondaryContract.Delist) {
            CollectionsKt.removeAll(AuctionListingManager.secondaryEntriesList, ((kotlin.jvm.functions.Function1) auctionEntry -> AuctionListingManager.canHandleEntry(altContract, (AuctionListingManager.AuctionEntry) auctionEntry)));
         } else if (!Objects.equals(altContract, AuctionListingManager.SecondaryContract.DelistOverpricedSpec.INSTANCE)) {
            throw new NoWhenBranchMatchedException();
         }
      }

      List list2 = new ArrayList();
      if (Objects.equals(AuctionListingManager.fallbackEntry.getPricing(), AuctionListingManager.Contract.AutomaticPricingSpec.INSTANCE)) {
         Iterable iterable = AuctionListingManager.entriesList;
         Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            AuctionListingManager.ListingItem listingItem = (AuctionListingManager.ListingItem)item;
            list3.add(listingItem.getStack());
         }

         list2.addAll((List)list3);
         if (self.shouldAltEntry()) {
            iterable = AuctionListingManager.secondaryEntriesList;
            list3 = new ArrayList();

            for (Object item2 : iterable) {
               AuctionListingManager.AuctionEntry auctionEntry2 = (AuctionListingManager.AuctionEntry)item2;
               if (!auctionEntry2.isSold()) {
                  list3.add(item2);
               }
            }

            iterable = (List)list3;
            list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item3 : iterable) {
               AuctionListingManager.AuctionEntry auctionEntry3 = (AuctionListingManager.AuctionEntry)item3;
               list3.add(auctionEntry3.getReturnedStack());
            }

            list2.addAll((List)list3);
         }
      }

      if (Objects.equals(self.resolveAltEntry(), AuctionListingManager.SecondaryContract.DelistOverpricedSpec.INSTANCE)) {
         Iterable iterable2 = AuctionListingManager.secondaryEntriesList;
         Collection list4 = new ArrayList();

         for (Object item4 : iterable2) {
            AuctionListingManager.AuctionEntry auctionEntry4 = (AuctionListingManager.AuctionEntry)item4;
            if (!auctionEntry4.isSold() && auctionEntry4.getPrice() != null) {
               list4.add(item4);
            }
         }

         iterable2 = (List)list4;
         list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item5 : iterable2) {
            AuctionListingManager.AuctionEntry auctionEntry5 = (AuctionListingManager.AuctionEntry)item5;
            list4.add(auctionEntry5.getReturnedStack());
         }

         list2.addAll((List)list4);
      }

      self.updateSecondaryCount(list2, ((kotlin.jvm.functions.Function1) list -> AuctionListingManager.resolveItems((java.util.List) list)));
   }

    static void onStart(AuctionListingManager self, ClientTickEvent.Start start) {
      if (self.isRunning()) {
         long nowMs = System.currentTimeMillis();
         if (nowMs - AuctionListingManager.secondaryTimestamp <= (AuctionListingManager.activeJob != null ? 30000L : 15000L)) {
            if (nowMs >= AuctionListingManager.timestamp && AuctionListingManager.activeJob == null) {
               AuctionListingManager.StateSnapshot stateSnapshot = AuctionListingManager.auxEntry;
               if (stateSnapshot != null) {
                  if ((Boolean)stateSnapshot.getCallback().invoke()) {
                     AuctionListingManager.auxEntry = null;
                     AuctionListingManager.secondaryTimestamp = nowMs;
                     stateSnapshot.getSecondaryCallback().invoke();
                  }
               } else if (MinecraftAccessor.getInstance().gui.screen() instanceof AbstractSignEditScreen) {
                  if (AuctionListingManager.text == null) {
                     self.updateFallbackEntry("An unexpected sign editor opened.");
                  } else {
                     String str = AuctionListingManager.text;
                     AuctionListingManager.text = null;
                     String[] strs = new String[]{str};
                     SignInputHelper.INSTANCE.setTextArray(strs);
                     MinecraftAccessor.getInstance().gui.screen().onClose();
                     AuctionListingManager.invokeWithDefaults(self, "waiting for the BIN settings", ((kotlin.jvm.functions.Function0) AuctionListingManager::shouldCreateBin), null, 4, null);
                  }
               } else if (!(MinecraftAccessor.getPlayer().containerMenu instanceof ChestMenu)
                  || AuctionListingManager.altCount == MinecraftAccessor.getPlayer().containerMenu.containerId) {
                  switch (AuctionListingManager.entry) {
                     case Idle:
                        self.updateFallbackEntry();
                        break;
                     case Inspecting:
                        self.updateActive();
                        break;
                     case Delisting:
                        self.updateAuctionSelected();
                        break;
                     case Listing:
                        self.updateItemSelected();
                        break;
                     default:
                        throw new NoWhenBranchMatchedException();
                  }
               }
            }
         } else {
            String text;
            label73: {
               if (AuctionListingManager.auxEntry != null) {
                  text = AuctionListingManager.auxEntry.getText();
                  if (text != null) {
                     break label73;
                  }
               }

               text = "while " + AuctionListingManager.entry.name().toLowerCase(Locale.ROOT);
            }

            self.updateFallbackEntry("Timed out " + text + ".");
         }
      }
   }

    static Integer resolveCount(AuctionListingManager self, int idx, String... strs) {
      int index = 0;
      boolean flag = false;
      Integer intVal;
      if (self.canHandleCount(idx, (String[])Arrays.copyOf((Object[])strs, strs.length))) {
         intVal = idx;
      } else {
         List list = self.resolveItems();
         int index2 = 0;
         int index3 = 0;
         Iterator it = list.iterator();

         index = -1;
         while (it.hasNext()) {

            Object obj = it.next();
            ItemStack stack = (ItemStack)obj;
            String[] strs2 = strs;
            int index4 = 0;
            int length = strs.length;

            flag = false;
            for (; index4 < length; index4++) {

               String str = strs2[index4];
               if (StringsKt.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), str, true)) {
                  flag = true;
                  break;
               }

               }

            if (flag) {
               index = index3;
               break;
            }

            index3++;
         }

         Integer intVal2 = index;
         index2 = intVal2.intValue();
         intVal = index2 >= 0 ? intVal2 : null;
      }

      return intVal;
   }

    static void updateSecondaryCount(AuctionListingManager self, List list, Function1 callback) {
      int idx = AuctionListingManager.secondaryCount;
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         ItemStack stack = (ItemStack)item;
         list2.add(stack.copy());
      }

      List list3 = (List)list2;
      AuctionListingManager.secondaryTimestamp = System.currentTimeMillis();
      CollectionsKt.removeAll(AuctionListingManager.altEntriesList, ((kotlin.jvm.functions.Function1) itemEntry -> AuctionListingManager.shouldSecondaryTimestamp((AuctionListingManager.ItemEntry) itemEntry)));
      Iterable iterable2 = list3;
      Collection list4 = new ArrayList();

      for (Object item2 : iterable2) {
         ItemStack stack2 = (ItemStack)item2;
         if (AuctionListingManager.INSTANCE.resolveAltEntries(stack2) == null) {
            list4.add(item2);
         }
      }

      Iterable iterable3 = (List)list4;
      HashSet set = new HashSet();
      ArrayList list5 = new ArrayList();

      for (Object item3 : iterable3) {
         ItemStack stack3 = (ItemStack)item3;
         Pair pair = TuplesKt.to(SkyBlockItemUtils.resolveCompoundTag(stack3), stack3.getCount());
         if (set.add(pair)) {
            list5.add(item3);
         }
      }

      List list6 = list5;
      if (list6.isEmpty()) {
         Iterable iterable4 = list3;
         Collection list7 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable4, 10));

         for (Object item4 : iterable4) {
            ItemStack stack4 = (ItemStack)item4;
            AuctionListingManager.ItemEntry itemEntry2 = AuctionListingManager.INSTANCE.resolveAltEntries(stack4);
            list7.add(itemEntry2 != null ? itemEntry2.getEntry() : null);
         }

         callback.invoke((List)list7);
      } else {
         AuctionListingManager.activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new FetchNovaTask(list6, idx, callback, list3, null));
      }
   }
}
