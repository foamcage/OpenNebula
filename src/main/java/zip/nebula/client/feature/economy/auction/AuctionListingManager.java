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
public final class AuctionListingManager extends SubTaskBase {
   public static final AuctionListingManager INSTANCE = new AuctionListingManager();
   public static final Regex COINS_PATTERN = new Regex("([\\d,]+) coins", RegexOption.IGNORE_CASE);
   public static final Regex DAY_HOUR_PATTERN = new Regex("(\\d+) (day|hour|minute)s?", RegexOption.IGNORE_CASE);
   public static AuctionListingManager.Phase entry = AuctionListingManager.Phase.Idle;
   public static AuctionListingManager.AuctionEntry secondaryEntry;
   public static AuctionListingManager.SecondaryContract altEntry;
   public static AuctionListingManager.ListingSettings fallbackEntry;
   public static final List entriesList = new ArrayList();
   public static final List secondaryEntriesList = new ArrayList();
   public static final List altEntriesList = new ArrayList();
   public static boolean active;
   public static boolean secondaryActive;
   public static boolean altActive;
   public static AuctionListingManager.ListingItem extraEntry;
   public static int count;
   public static String text;
   public static AuctionListingManager.StateSnapshot auxEntry;
   public static long timestamp;
   public static long secondaryTimestamp;
   public static int secondaryCount;
   public static Job activeJob;
   public static int altCount = -1;
   public static boolean fallbackActive;

   public static final void setActiveJob(Job job) {
      activeJob = job;
   }

   void updateItemSelected() {
        AuctionListingTasks.updateItemSelected(this);
    }

   boolean matchesItemStack(ItemStack stack, ItemStack stack2) {
      return stack != null
         && !stack.isEmpty()
         && stack.getCount() == stack2.getCount()
         && !StringsKt.isBlank(SkyBlockItemUtils.resolveText(stack))
         && Objects.equals(SkyBlockItemUtils.resolveCompoundTag(stack), SkyBlockItemUtils.resolveCompoundTag(stack2));
   }

   public static final Unit resolveAuctionListing() {
      return Unit.INSTANCE;
   }


   List resolveItems() {
      List items = SkyBlockMenuHelper.INSTANCE.getItems();
      if (items == null) {
         items = CollectionsKt.emptyList();
      }

      return items;
   }


   @Override
   public void stopTask() {
      int idx = secondaryCount++;
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      activeJob = null;
      this.setRunning(false);
      entry = AuctionListingManager.Phase.Idle;
      altEntry = null;
      fallbackEntry = null;
      entriesList.clear();
      secondaryEntriesList.clear();
      altEntriesList.clear();
      secondaryEntry = null;
      extraEntry = null;
      active = false;
      secondaryActive = false;
      altActive = false;
      text = null;
      fallbackActive = false;
      auxEntry = null;
      timestamp = 0L;
      altCount = -1;
      super.stopTask();
   }

   boolean shouldManageAuctions() {
      return this.resolveText().startsWith("Manage Auctions")
         || this.resolveText().startsWith("My Auctions");
   }

   AuctionListingManager.SecondaryContract.AltContract resolveAltEntry() {
      AuctionListingManager.SecondaryContract secondaryContract = altEntry;
      if (secondaryContract instanceof AuctionListingManager.SecondaryContract.Manage) {
         AuctionListingManager.SecondaryContract.AltContract delisting = (secondaryContract instanceof AuctionListingManager.SecondaryContract.Manage ? (AuctionListingManager.SecondaryContract.Manage)secondaryContract : null).getDelisting();
         if (delisting != null) {
            return delisting;
         }
      }

      AuctionListingManager.SecondaryContract secondaryContract2 = altEntry;
      return secondaryContract2 instanceof AuctionListingManager.SecondaryContract.AltContract ? (AuctionListingManager.SecondaryContract.AltContract)secondaryContract2 : null;
   }

   boolean matchesItemStack(ItemStack stack) {
      if (!stack.isEmpty() && !StringsKt.isBlank(SkyBlockItemUtils.resolveText(stack)) && !Objects.equals(SkyBlockItemUtils.resolveText(stack), "SKYBLOCK_MENU")) {
         Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               String str = (String)obj;
               if (StringsKt.contains(NebulaRuntime.parseTextSecondary(str), "soulbound", true)) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   void updateFallbackEntry() {
      Function0 action = fallbackEntry != null ? fallbackEntry.getCallback() : null;
      this.stopTask();
      if (action != null) {
         action.invoke();
      }
   }

   AuctionListingManager.SecondaryContract.Contract resolveAltEntrySecondary() {
      AuctionListingManager.SecondaryContract secondaryContract = altEntry;
      if (secondaryContract instanceof AuctionListingManager.SecondaryContract.Manage) {
         AuctionListingManager.SecondaryContract.Contract listing = (secondaryContract instanceof AuctionListingManager.SecondaryContract.Manage ? (AuctionListingManager.SecondaryContract.Manage)secondaryContract : null).getListing();
         if (listing != null) {
            return listing;
         }
      }

      AuctionListingManager.SecondaryContract secondaryContract2 = altEntry;
      return secondaryContract2 instanceof AuctionListingManager.SecondaryContract.Contract ? (AuctionListingManager.SecondaryContract.Contract)secondaryContract2 : null;
   }

   String resolveText() {
      String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
      if (textAlt == null) {
         textAlt = "";
      }

      return NebulaRuntime.parseTextSecondary(textAlt);
   }

   public static final List getAltEntriesList() {
      return altEntriesList;
   }

   public static final boolean canHandleScreen(Screen screen) {
      return MinecraftAccessor.getInstance().gui.screen() != screen;
   }

   void updateSecondaryEntry(AuctionListingManager.AuctionEntry auctionEntry) {
      secondaryEntry = auctionEntry;
      count = this.resolveCountAlt(auctionEntry.getReturnedStack());
      altActive = false;
      entry = AuctionListingManager.Phase.Delisting;
      if (this.shouldBinAuction()) {
         this.updateAuctionHouse();
      }
   }

   boolean matchesItemStackAlt(ItemStack stack, AuctionListingManager.AuctionEntry auctionEntry) {
      return this.matchesItemStackFallback(stack) && this.matchesItemStack(stack, auctionEntry.getReturnedStack()) && Objects.equals(this.resolveTimestamp(stack), auctionEntry.getPrice());
   }

   public static final boolean isSupported() {
      return true;
   }

   public static final Unit resolveEntry(AuctionListingManager.StateSnapshot stateSnapshot) {
      if (stateSnapshot != null ? (Boolean)stateSnapshot.getCallback().invoke() : false) {
         stateSnapshot.getSecondaryCallback().invoke();
      }

      return Unit.INSTANCE;
   }

   public static final boolean canHandleEntry(AuctionListingManager.ListingItem listingItem) {
      return INSTANCE.matchesItemStack((ItemStack)CollectionsKt.getOrNull(INSTANCE.resolveItems(), 13), listingItem.getStack());
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.updateAltEntry((AuctionListingManager.SecondaryContract)obj, (AuctionListingManager.ListingSettings)obj2);
   }

   public static final Unit resolveEntry(AuctionListingManager.ListingItem listingItem, List list) {
      BazaarPriceService.SecondaryStateSnapshot secondaryStateSnapshot = (BazaarPriceService.SecondaryStateSnapshot)CollectionsKt.first(list);
      Long val = secondaryStateSnapshot != null ? secondaryStateSnapshot.getSecondaryTimestamp() : null;
      if (val != null && val >= 500L) {
         extraEntry = AuctionListingManager.ListingItem.copyWithDefaults(listingItem, 0, null, val, 3, null);
      } else if (Objects.equals(INSTANCE.resolveAltEntrySecondary(), AuctionListingManager.SecondaryContract.HandSpec.INSTANCE)) {
         INSTANCE.updateFallbackEntry("Nova could not provide a valid BIN price for the held item.");
      } else {
         NebulaChatLogger.logText("Auction Listing", "Skipping " + listingItem.getStack().getHoverName().getString() + ", Nova has no valid BIN price.");
         entriesList.remove(listingItem);
         extraEntry = null;
         entry = AuctionListingManager.Phase.Inspecting;
      }

      return Unit.INSTANCE;
   }

   public static final boolean matchesItemStackSecondary(ItemStack stack) {
      return !INSTANCE.matchesItemStack((ItemStack)CollectionsKt.getOrNull(INSTANCE.resolveItems(), 13), stack);
   }

   public static final boolean shouldSecondaryTimestamp(AuctionListingManager.ItemEntry itemEntry) {
      return secondaryTimestamp - itemEntry.getTimestamp() >= 60000L;
   }

   public static final Unit resolveItems(List list) {
      if (Objects.equals(INSTANCE.resolveAltEntry(), AuctionListingManager.SecondaryContract.DelistOverpricedSpec.INSTANCE)) {
         CollectionsKt.removeAll(secondaryEntriesList, ((kotlin.jvm.functions.Function1) auctionEntry -> AuctionListingManager.canHandleEntryAlt((AuctionListingManager.AuctionEntry) auctionEntry)));
      }

      return Unit.INSTANCE;
   }

   Integer resolveCount(int idx, String... strs) {
        return AuctionListingTasks.resolveCount(this, idx, strs);
    }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      if (this.isRunning() && pre.getPacket() instanceof ClientboundOpenScreenPacket) {
         altCount = -1;
      }
   }

   boolean matchesItemStackAlt(ItemStack stack) {
      Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            String str = (String)obj;
            if (StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString().startsWith("Buyer:")) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   void updateEntriesList(boolean flag) {
        AuctionListingTasks.updateEntriesList(this, flag);
    }

   void updateCount(int idx, Function0 action, Function0 action2) {
      AbstractContainerMenu containerMenu = MinecraftAccessor.getPlayer().containerMenu;
      if (containerMenu instanceof ChestMenu) {
         ChestMenu chestMenu = (containerMenu instanceof ChestMenu ? (ChestMenu)containerMenu : null);
         if (((0 <= idx) && (idx < chestMenu.slots.size())) && !chestMenu.getSlot(idx).getItem().isEmpty()) {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            fallbackActive = false;
            SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, 0, null, 4, null);
            String str = "waiting for the auction menu after clicking slot " + idx;
            Function0 action3 = action;
            if (action == null) {
               action3 = ((kotlin.jvm.functions.Function0) () -> AuctionListingManager.canHandleScreen(screen));
            }

            this.updateSecondaryTimestamp(str, action3, action2);
         }
      }
   }

   void updateSecondaryEntryAlt(boolean flag) {
      AuctionListingManager.AuctionEntry auctionEntry = secondaryEntry;
      List list = secondaryEntriesList;
      int idx = 0;
      int index = 0;
      Iterator it = list.iterator();

      int index2;
      index2 = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         AuctionListingManager.AuctionEntry auctionEntry2 = (AuctionListingManager.AuctionEntry)obj;
         if (INSTANCE.matchesItemStack(auctionEntry2.getReturnedStack(), auctionEntry.getReturnedStack()) && Objects.equals(auctionEntry2.getPrice(), auctionEntry.getPrice())) {
            index2 = index;
            break;
         }

         index++;
      }

      int index3 = index2;
      if (index3 >= 0) {
         secondaryEntriesList.remove(index3);
      }

      if (!flag && this.shouldAltEntry()) {
         CollectionsKt.removeAll(entriesList, ((kotlin.jvm.functions.Function1) listingItem -> AuctionListingManager.canHandleEntryAlt(auctionEntry, (AuctionListingManager.ListingItem) listingItem)));
         IntRange intRange = fallbackEntry.isPreserveHotbar() ? new IntRange(9, 35) : new IntRange(0, 35);
         idx = intRange.getFirst();
         index = intRange.getLast();
         for (; idx <= index; idx++) {
               ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(idx);
               if (!itemStack.isEmpty() && Objects.equals(SkyBlockItemUtils.resolveCompoundTag(itemStack), SkyBlockItemUtils.resolveCompoundTag(auctionEntry.getReturnedStack()))) {
                  entriesList.add(new AuctionListingManager.ListingItem(idx, itemStack.copy()));
               }

         }
      }

      secondaryEntry = null;
      fallbackActive = false;
      entry = AuctionListingManager.Phase.Inspecting;
   }

   public static final Unit resolveCount(AuctionListingManager.AuctionEntry auctionEntry) {
      if (INSTANCE.resolveCountAlt(auctionEntry.getReturnedStack()) > count) {
         INSTANCE.updateSecondaryEntryAlt(false);
      }

      return Unit.INSTANCE;
   }

   boolean canHandleCount(int idx, String... strs) {
      boolean flag = false;
      ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(this.resolveItems(), idx);
      if (orNull != null) {
         Component hoverName = orNull.getHoverName();
         if (hoverName != null) {
            String text2 = hoverName.getString();
            if (text2 != null) {
               String str = NebulaRuntime.parseTextSecondary(text2);
               if (str != null) {
                  String text3 = str;
                  String[] strs2 = strs;
                  int index = 0;
                  int length = strs.length;

                  flag = false;
                  for (; index < length; index++) {

                     String text4 = strs2[index];
                     if (StringsKt.equals(text3, text4, true)) {
                        flag = true;
                        break;
                     }

                     }

                  return flag;
               }
            }
         }
      }

      return false;
   }

   public static final Unit resolveEnabled(boolean flag) {
      INSTANCE.updateSecondaryEntryAlt(flag);
      return Unit.INSTANCE;
   }

   int resolveCountAlt(ItemStack stack) {
      Iterable intRange = new IntRange(0, 35);
      int idx = 0;
      Iterator it = intRange.iterator();

      while (it.hasNext()) {
         int index = ((IntIterator)it).nextInt();
         ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(index);
         int index2 = !itemStack.isEmpty() && Objects.equals(SkyBlockItemUtils.resolveCompoundTag(itemStack), SkyBlockItemUtils.resolveCompoundTag(stack)) ? itemStack.getCount() : 0;
         idx += index2;
      }

      return idx;
   }

   public static final Unit resolveCountSecondary(AuctionListingManager.AuctionEntry auctionEntry) {
      if (INSTANCE.resolveCountAlt(auctionEntry.getReturnedStack()) > count) {
         INSTANCE.updateSecondaryEntryAlt(false);
      }

      return Unit.INSTANCE;
   }

   Integer resolveCountSecondaryAlt(ItemStack stack) {
      List slots = MinecraftAccessor.getPlayer().containerMenu.slots;
      int idx = 0;
      int index = 0;
      Iterator it = slots.iterator();

      int index2;
      index2 = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         Slot slot = (Slot)obj;
         if (slot.container == MinecraftAccessor.getPlayer().getInventory()
            && (!fallbackEntry.isPreserveHotbar() || slot.getContainerSlot() >= 9)
            && INSTANCE.matchesItemStack(slot.getItem(), stack)) {
            index2 = index;
            break;
         }

         index++;
      }

      Integer intVal = index2;
      idx = intVal.intValue();
      return idx >= 0 ? intVal : null;
   }

   void updateSecondaryCount(List list, Function1 callback) {
        AuctionListingTasks.updateSecondaryCount(this, list, callback);
    }

   boolean matchesItemStackFallback(ItemStack stack) {
      if (!StringsKt.isBlank(SkyBlockItemUtils.resolveText(stack))) {
         Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String str = (String)obj;
               String text2 = StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString();
               if (text2.startsWith("Seller:")
                  || text2.startsWith("Buyer:")
                  || StringsKt.contains(text2, "Expired", true)) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final boolean canHandleEntry(AuctionListingManager.SecondaryContract.AltContract altContract, AuctionListingManager.AuctionEntry auctionEntry) {
      return !((AuctionListingManager.SecondaryContract.Delist)altContract).matchesItemStack(auctionEntry.getReturnedStack());
   }

   public static void applyWithDefaults(AuctionListingManager auctionListingManager, int idx, Function0 action, Function0 action2, int index, Object obj) {
      if ((index & 2) != 0) {
         action = null;
      }

      if ((index & 4) != 0) {
         action2 = ((kotlin.jvm.functions.Function0) AuctionListingManager::resolveAuctionListingSecondary);
      }

      auctionListingManager.updateCount(idx, action, action2);
   }

   public static final boolean shouldFallbackActive(boolean flag, AuctionListingManager.AuctionEntry auctionEntry) {
      return flag ? fallbackActive : INSTANCE.resolveCountAlt(auctionEntry.getReturnedStack()) > count;
   }

   public static final boolean canHandleEntryAlt(AuctionListingManager.AuctionEntry auctionEntry) {
      Long val;
      label37: {
         AuctionListingManager.ItemEntry itemEntry = INSTANCE.resolveAltEntries(auctionEntry.getReturnedStack());
         if (itemEntry != null) {
            BazaarPriceService.SecondaryStateSnapshot entry2 = itemEntry.getEntry();
            if (entry2 != null) {
               val = entry2.getAltTimestamp();
               break label37;
            }
         }

         val = null;
      }

      Long val2 = val;
      return auctionEntry.isSold() || auctionEntry.getPrice() == null || val2 == null || val2 <= 0L || auctionEntry.getPrice() <= val2;
   }

   public static final AuctionListingManager.ItemEntry resolveEntryAlt(AuctionListingManager auctionListingManager, ItemStack stack) {
      return auctionListingManager.resolveAltEntries(stack);
   }

   void updateEntry() {
      entry = AuctionListingManager.Phase.Listing;
      extraEntry = (AuctionListingManager.ListingItem)CollectionsKt.first(entriesList);
      AuctionListingManager.ListingItem listingItem = extraEntry;
      AuctionListingManager.Contract pricing = fallbackEntry.getPricing();
      if (pricing instanceof AuctionListingManager.Contract.Price) {
         extraEntry = AuctionListingManager.ListingItem.copyWithDefaults(listingItem, 0, null, ((AuctionListingManager.Contract.Price)pricing).getCoins(), 3, null);
      } else {
         if (!Objects.equals(pricing, AuctionListingManager.Contract.AutomaticPricingSpec.INSTANCE)) {
            throw new NoWhenBranchMatchedException();
         }

         Iterable iterable = entriesList;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            AuctionListingManager.ListingItem listingItem2 = (AuctionListingManager.ListingItem)item;
            list2.add(listingItem2.getStack());
         }

         this.updateSecondaryCount((List)list2, ((kotlin.jvm.functions.Function1) list -> AuctionListingManager.resolveEntry(listingItem, (java.util.List) list)));
      }
   }

   boolean matchesItemStackExtra(ItemStack stack) {
      String str = this.resolveText(stack).toLowerCase(Locale.ROOT);
      if (!stack.getHoverName().getString().contains("\u00a7c")) {
         TextColor color = stack.getHoverName().getStyle().getColor();
         if ((!(color != null) || (color.getValue() != 16733525))
            && !str.contains("maximum")
            && !str.contains("limit reached")
            && !str.contains("no auction slots")) {
            return false;
         }
      }

      return true;
   }

   AuctionListingManager.AuctionEntry resolveEntryAlt(ItemStack stack) {
      return new AuctionListingManager.AuctionEntry(stack.copy(), this.resolveTimestamp(stack), this.matchesItemStackAlt(stack));
   }

   public static final int getSecondaryCount() {
      return secondaryCount;
   }

   public static final void updateAuctionListing(AuctionListingManager auctionListingManager, String str) {
      auctionListingManager.updateFallbackEntry(str);
   }

   void updateAuctionHouse() {
      if (Objects.equals(this.resolveText(), "Auction House") || Objects.equals(this.resolveText(), "Co-op Auction House")) {
         applyWithDefaults(this, 15, null, null, 6, null);
      } else if (!this.shouldBinAuction()
         && (
            MinecraftAccessor.getPlayer().containerMenu != MinecraftAccessor.getPlayer().inventoryMenu
               || MinecraftAccessor.getInstance().gui.screen() != null
         )) {
         String[] strs = new String[]{"Go Back", "Back"};
         Integer intVal = this.resolveCount(49, strs);
         if (intVal != null) {
            int idx = intVal.intValue();
            applyWithDefaults(INSTANCE, idx, null, null, 6, null);
         }
      } else {
         NebulaChatLogger.valueWithDefaults("/ah", false, 2, null);
         invokeWithDefaults(this, "opening the auction house", ((kotlin.jvm.functions.Function0) AuctionListingManager::shouldAuctionHouse), null, 4, null);
      }
   }

   String resolveText(ItemStack stack) {
      return NebulaRuntime.parseTextSecondary(
         KotlinStringUtils.joinToString(CollectionsKt.plus(CollectionsKt.listOf(stack.getHoverName().getString()), SkyBlockItemUtils.resolveItems(stack)), "\n")
      );
   }

   public static final Unit resolveAuctionListingSecondary() {
      return Unit.INSTANCE;
   }

   void updateFallbackEntry(String str) {
      Function1 callback = fallbackEntry != null ? fallbackEntry.getFailCallback() : null;
      this.stopTask();
      NebulaChatLogger.processTextSecondary("Auction Listing", str);
      if (callback != null) {
         callback.invoke(str);
      }
   }

   public void updateAltEntry(AuctionListingManager.SecondaryContract secondaryContract, AuctionListingManager.ListingSettings listingSettings) {
      this.stopTask();
      altEntry = secondaryContract;
      fallbackEntry = listingSettings;
      this.setRunning(true);
      entry = AuctionListingManager.Phase.Inspecting;
      secondaryTimestamp = System.currentTimeMillis();
      if (AuctionMacroFeature.INSTANCE.getCurrentState() == AuctionMacroFeature.AuctionMacroState.Buying) {
         this.updateFallbackEntry("An auction purchase is still running.");
      } else if (MinecraftAccessor.getPlayer() == null) {
         this.updateFallbackEntry("No player is available.");
      } else if (!MinecraftAccessor.getPlayer().containerMenu.getCarried().isEmpty()) {
         this.updateFallbackEntry("Put away the item on your cursor first.");
      } else {
         altCount = MinecraftAccessor.getPlayer().containerMenu.containerId;
         AuctionListingManager.SecondaryContract.Contract contract = this.resolveAltEntrySecondary();
         List list = Objects.equals(contract, AuctionListingManager.SecondaryContract.HandSpec.INSTANCE)
            ? CollectionsKt.listOf(Integer.valueOf(MinecraftAccessor.getPlayer().getInventory().getSelectedSlot()))
            : (
               Objects.equals(contract, AuctionListingManager.SecondaryContract.InventorySpec.INSTANCE)
                  ? CollectionsKt.toList(listingSettings.isPreserveHotbar() ? new IntRange(9, 35) : new IntRange(0, 35))
                  : CollectionsKt.emptyList()
            );
         Iterable iterable = list;

         for (Object item : iterable) {
            int idx = ((Number)item).intValue();
            ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(idx);
            if (INSTANCE.matchesItemStack(itemStack)) {
               entriesList.add(new AuctionListingManager.ListingItem(idx, itemStack.copy()));
            }
         }

         if (Objects.equals(this.resolveAltEntrySecondary(), AuctionListingManager.SecondaryContract.HandSpec.INSTANCE) && entriesList.isEmpty()) {
            this.updateFallbackEntry("The held item cannot be auctioned.");
         }
      }
   }

   void updateText(int idx, String str) {
      text = str;
      applyWithDefaults(this, idx, ((kotlin.jvm.functions.Function0) AuctionListingManager::shouldListingReady), null, 4, null);
   }

   public static final void setSecondaryTimestamp(long longVal) {
      secondaryTimestamp = longVal;
   }

   void updateAuctionSelected() {
        AuctionListingTasks.updateAuctionSelected(this);
    }

   public static final boolean shouldConfirm(AuctionListingManager.AuctionEntry auctionEntry) {
      return INSTANCE.resolveText().contains("Confirm")
         || INSTANCE.resolveCountAlt(auctionEntry.getReturnedStack()) > count
         || INSTANCE.matchesItemStackAuxiliary((ItemStack)CollectionsKt.getOrNull(INSTANCE.resolveItems(), 31));
   }

   public static final boolean shouldCount(AuctionListingManager.AuctionEntry auctionEntry) {
      return INSTANCE.resolveCountAlt(auctionEntry.getReturnedStack()) > count
         || Objects.equals(INSTANCE.resolveText(), "BIN Auction View")
         || Objects.equals(INSTANCE.resolveText(), "Auction View");
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
        AuctionListingTasks.onStart(this, start);
    }

   Long extractTimestamp(ItemStack stack) {
      Object obj;
      if (stack != null) {
         MatchResult match = KotlinStringUtils.regexFind(COINS_PATTERN, INSTANCE.resolveText(stack));
         if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
               String str = (String)groups.get(1);
               if (str != null) {
                  String text2 = str.replace(",", "");
                  if (text2 != null) {
                     return StringsKt.toLongOrNull(text2);
                  }
               }
            }
         }

         obj = null;
      } else {
         obj = null;
      }

      return (Long)obj;
   }

   public static void invokeWithDefaults(AuctionListingManager auctionListingManager, String str, Function0 action, Function0 action2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         action2 = ((kotlin.jvm.functions.Function0) AuctionListingManager::resolveAuctionListing);
      }

      auctionListingManager.updateSecondaryTimestamp(str, action, action2);
   }

   Integer resolveCountAltAlt(ItemStack stack) {
      if (stack != null) {
         Component hoverName = stack.getHoverName();
         if (hoverName != null) {
            String text2 = hoverName.getString();
            if (text2 != null) {
               String str = NebulaRuntime.parseTextSecondary(text2);
               if (str != null) {
                  String text3 = str;
                  List list = SequencesKt.toList(KotlinReflectBridge.Regex_findAll$default(DAY_HOUR_PATTERN, text3, 0, 2, null));
                  if (list.isEmpty()) {
                     return null;
                  }

                  Iterable iterable = list;
                  int idx = 0;

                  for (Object item : iterable) {
                     MatchResult match = (MatchResult)item;
                     int index = Integer.parseInt((String)match.getGroupValues().get(1));
                     String text4 = ((String)match.getGroupValues().get(2)).toLowerCase(Locale.ROOT);
                     int index2 = index * (Objects.equals(text4, "day") ? 1440 : (Objects.equals(text4, "hour") ? 60 : 1));
                     idx += index2;
                  }

                  return idx % 60 == 0 ? idx / 60 : null;
               }
            }
         }
      }

      return null;
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.isRunning()) {
         altCount = inventoryOpened.getInventory().getCount();
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (this.isRunning()) {
         this.updateFallbackEntry("World changed while managing auctions.");
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning()) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (str.startsWith("This menu has been throttled!")) {
            AuctionListingManager.StateSnapshot stateSnapshot = auxEntry;
            auxEntry = new AuctionListingManager.StateSnapshot(
               "recovering from auction menu throttling", ((kotlin.jvm.functions.Function0) AuctionListingManager::isSupported), ((kotlin.jvm.functions.Function0) () -> AuctionListingManager.resolveEntry(stateSnapshot))
            );
            text = null;
            altActive = false;
            if (!active) {
               secondaryEntriesList.clear();
               secondaryActive = false;
            }

            timestamp = System.currentTimeMillis() + 7000L;
            secondaryTimestamp = timestamp;
            NebulaChatLogger.logText("Auction Listing", "Auction menu throttled, waiting 7 seconds before retrying.");
         } else {
            if (entry == AuctionListingManager.Phase.Delisting
               && (
                  str.startsWith("You claimed ")
                     || str.startsWith("You collected ")
               )
               && str.contains("auction")) {
               fallbackActive = true;
            }

            if (str.startsWith("You don't have enough coins")
               || str.startsWith("You cannot afford")
               || str.startsWith("This item cannot be auctioned")
               || str.startsWith("You can't auction this item")
               || str.startsWith("The auction house is temporarily unavailable")
               || str.startsWith("There was an error with the auction house")
               || Objects.equals(str, "You need the Cookie Buff to use this command!")
               || Objects.equals(str, "You can't use this when the server is about to restart!")) {
               this.updateFallbackEntry(str);
            }
         }
      }
   }

   boolean shouldBinAuction() {
      if (Objects.equals(this.resolveText(), "BIN Auction View")) {
         ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(this.resolveItems(), 49);
         if (Objects.equals(orNull != null ? orNull.getItem() : null, Items.BARRIER)) {
            return true;
         }
      }

      return false;
   }

   public static final boolean shouldBinAuction(AuctionListingManager.ListingItem listingItem, long longVal) {
      if (Objects.equals(INSTANCE.resolveText(), "BIN Auction View")
         && INSTANCE.matchesItemStack((ItemStack)CollectionsKt.getOrNull(INSTANCE.resolveItems(), 13), listingItem.getStack())) {
         ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(INSTANCE.resolveItems(), 13);
         boolean flag;
         if (orNull != null) {
            ItemStack stack = orNull;
            Long val = INSTANCE.resolveTimestamp(stack);
            flag = val != null && val == longVal;
         } else {
            flag = false;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final boolean shouldCreateBin() {
      return Objects.equals(INSTANCE.resolveText(), "Create BIN Auction");
   }

   public static final boolean canHandleEntryAlt(AuctionListingManager.AuctionEntry auctionEntry, AuctionListingManager.ListingItem listingItem) {
      return Objects.equals(SkyBlockItemUtils.resolveCompoundTag(listingItem.getStack()), SkyBlockItemUtils.resolveCompoundTag(auctionEntry.getReturnedStack()));
   }

   public static final boolean shouldListingReady() {
      return MinecraftAccessor.getInstance().gui.screen() instanceof AbstractSignEditScreen;
   }

   void updateActive() {
        AuctionListingTasks.updateActive(this);
    }

   void updateActiveSecondary() {
        AuctionListingTasks.updateActiveSecondary(this);
    }

   public static final boolean shouldAuctionHouse() {
      return Objects.equals(INSTANCE.resolveText(), "Auction House") || Objects.equals(INSTANCE.resolveText(), "Co-op Auction House");
   }

   boolean matchesItemStackAuxiliary(ItemStack stack) {
      if (stack != null) {
         Component hoverName = stack.getHoverName();
         if (hoverName != null) {
            String text2 = hoverName.getString();
            if (text2 != null) {
               String str = NebulaRuntime.parseTextSecondary(text2);
               if (str != null) {
                  String text3 = str;
                  return StringsKt.startsWith(text3, "Claim", true) || StringsKt.startsWith(text3, "Collect", true);
               }
            }
         }
      }

      return false;
   }


   boolean shouldCreateAuction() {
      return Objects.equals(this.resolveText(), "Create Auction") || Objects.equals(this.resolveText(), "Create BIN Auction");
   }

   boolean shouldAltEntry() {
      return altEntry instanceof AuctionListingManager.SecondaryContract.AltContract && fallbackEntry.isRelistDelistedItems()
         || altEntry instanceof AuctionListingManager.SecondaryContract.Manage && Objects.equals(this.resolveAltEntrySecondary(), AuctionListingManager.SecondaryContract.InventorySpec.INSTANCE);
   }

   AuctionListingManager.ItemEntry resolveAltEntries(ItemStack stack) {
      Iterable iterable = altEntriesList;
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            AuctionListingManager.ItemEntry itemEntry = (AuctionListingManager.ItemEntry)item;
            if (!INSTANCE.matchesItemStack(itemEntry.getItemStack(), stack)) {
               continue;
            }

            obj = item;
            break;
         }

      return (AuctionListingManager.ItemEntry)obj;
   }

   void updateSecondaryTimestamp(String str, Function0 action, Function0 action2) {
      secondaryTimestamp = System.currentTimeMillis();
      timestamp = secondaryTimestamp + 300L;
      auxEntry = new AuctionListingManager.StateSnapshot(str, action, action2);
   }

   public static final Unit removeEntriesList() {
      entriesList.remove(0);
      extraEntry = null;
      entry = AuctionListingManager.Phase.Inspecting;
      return Unit.INSTANCE;
   }

   public static final long getSecondaryTimestamp() {
      return secondaryTimestamp;
   }

   Long resolveTimestamp(ItemStack stack) {
      Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            String str = (String)item;
            if (!StringsKt.startsWith(StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString(), "Buy it now:", true)) {
               continue;
            }

            obj = (MatchResult)item;
            break;
         }

      String text2 = (String)obj;
      if (text2 != null) {
         obj = KotlinStringUtils.regexFind(COINS_PATTERN, NebulaRuntime.parseTextSecondary(text2));
         if (obj != null) {
            List groups = ((kotlin.text.MatchResult)obj).getGroupValues();
            if (groups != null) {
               String text3 = (String)groups.get(1);
               if (text3 != null) {
                  String text4 = text3.replace(",", "");
                  if (text4 != null) {
                     return StringsKt.toLongOrNull(text4);
                  }
               }
            }
         }

         obj = null;
      } else {
         obj = null;
      }

      return (Long)obj;
   }

   public static final class ListingSettings {
      public final AuctionListingManager.Contract pricing;
      public final boolean preserveHotbar;
      public final int durationHours;
      public final long minimumListingPrice;
      public final boolean relistDelistedItems;
      public final Function0 callback;
      public final Function1 failCallback;

      public final boolean isRelistDelistedItems() {
         return this.relistDelistedItems;
      }

      public final long getMinimumListingPrice() {
         return this.minimumListingPrice;
      }

      public final Function1 getFailCallback() {
         return this.failCallback;
      }

      public static final Unit resolveListingSettings() {
         return Unit.INSTANCE;
      }

      public static final Unit resolveText(String str) {
         return Unit.INSTANCE;
      }

      public final Function0 getCallback() {
         return this.callback;
      }

      public final int getDurationHours() {
         return this.durationHours;
      }

      public final AuctionListingManager.Contract getPricing() {
         return this.pricing;
      }

      public final boolean isPreserveHotbar() {
         return this.preserveHotbar;
      }

      public ListingSettings(
         AuctionListingManager.Contract contract, boolean flag, int idx, long longVal, boolean flag2, Function0 action, Function1 callback2, int index, DefaultConstructorMarker defaultMarker
      ) {
         if ((index & 1) != 0) {
            contract = AuctionListingManager.Contract.AutomaticPricingSpec.INSTANCE;
         }

         if ((index & 2) != 0) {
            flag = false;
         }

         if ((index & 4) != 0) {
            idx = 48;
         }

         if ((index & 8) != 0) {
            longVal = 0L;
         }

         if ((index & 16) != 0) {
            flag2 = false;
         }

         if ((index & 32) != 0) {
            action = ((kotlin.jvm.functions.Function0) AuctionListingManager.ListingSettings::resolveListingSettings);
         }

         if ((index & 64) != 0) {
            callback2 = ((kotlin.jvm.functions.Function1) str -> AuctionListingManager.ListingSettings.resolveText((java.lang.String) str));
         }

         this(contract, flag, idx, longVal, flag2, action, callback2);
      }

      public ListingSettings() {
         this(null, false, 0, 0L, false, null, null, 127, null);
      }

      public ListingSettings(AuctionListingManager.Contract pricing2, boolean preserveHotbar2, int durationHours2, long minimumListingPrice2, boolean relistDelistedItems2, Function0 callback2, Function1 failCallback2) {
         super();
         this.pricing = pricing2;
         this.preserveHotbar = preserveHotbar2;
         this.durationHours = durationHours2;
         this.minimumListingPrice = minimumListingPrice2;
         this.relistDelistedItems = relistDelistedItems2;
         this.callback = callback2;
         this.failCallback = failCallback2;
         int durationHours3 = this.durationHours;
         if (!(1 <= durationHours3) || (durationHours3 >= 337)) {
            String str = "Auction duration must be between 1 and 336 hours.";
            throw new IllegalArgumentException(str.toString());
         } else if (this.minimumListingPrice < 0L) {
            String text2 = "Minimum listing price cannot be negative.";
            throw new IllegalArgumentException(text2.toString());
         }
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AuctionListingManager.ListingSettings)) {
            return false;
         } else {
            AuctionListingManager.ListingSettings listingSettings = (AuctionListingManager.ListingSettings)other;
            if (!Objects.equals(this.pricing, listingSettings.pricing)) {
               return false;
            } else if (this.preserveHotbar != listingSettings.preserveHotbar) {
               return false;
            } else if (this.durationHours != listingSettings.durationHours) {
               return false;
            } else if (this.minimumListingPrice != listingSettings.minimumListingPrice) {
               return false;
            } else if (this.relistDelistedItems != listingSettings.relistDelistedItems) {
               return false;
            } else {
               return (Objects.equals(this.callback, listingSettings.callback)) && (Objects.equals(this.failCallback, listingSettings.failCallback));
            }
         }
      }

      @Override
      public String toString() {
         Function1 failCallback2 = this.failCallback;
         Function0 callback2 = this.callback;
         boolean relistDelistedItems2 = this.relistDelistedItems;
         long minimumListingPrice2 = this.minimumListingPrice;
         int durationHours2 = this.durationHours;
         boolean preserveHotbar2 = this.preserveHotbar;
         AuctionListingManager.Contract pricing2 = this.pricing;
         return "ListingSettings(pricing="
            + pricing2
            + ", preserveHotbar="
            + preserveHotbar2
            + ", durationHours="
            + durationHours2
            + ", minimumListingPrice="
            + minimumListingPrice2
            + ", relistDelistedItems="
            + relistDelistedItems2
            + ", callback="
            + callback2
            + ", failCallback="
            + failCallback2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.pricing.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.preserveHotbar);
         idx = idx * 31 + Integer.hashCode(this.durationHours);
         idx = idx * 31 + Long.hashCode(this.minimumListingPrice);
         idx = idx * 31 + Boolean.hashCode(this.relistDelistedItems);
         idx = idx * 31 + this.callback.hashCode();
         return idx * 31 + this.failCallback.hashCode();
      }
   }

   public static final class ListingItem {
      public final int inventorySlot;
      public final ItemStack stack;
      public final Long price;

      public final Long getPrice() {
         return this.price;
      }

      public static AuctionListingManager.ListingItem copyWithDefaults(AuctionListingManager.ListingItem listingItem, int idx, ItemStack stack2, Long longVal, int index, Object obj) {
         if ((index & 1) != 0) {
            idx = listingItem.inventorySlot;
         }

         if ((index & 2) != 0) {
            stack2 = listingItem.stack;
         }

         if ((index & 4) != 0) {
            longVal = listingItem.price;
         }

         return listingItem.resolveEntry(idx, stack2, longVal);
      }

      public final ItemStack getStack() {
         return this.stack;
      }

      public ListingItem(int idx, ItemStack stack2, Long longVal, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 4) != 0) {
            longVal = null;
         }

         this(idx, stack2, longVal);
      }

      public ListingItem(int inventorySlot2, ItemStack stack2, Long price2) {
         super();
         this.inventorySlot = inventorySlot2;
         this.stack = stack2;
         this.price = price2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AuctionListingManager.ListingItem)) {
            return false;
         } else {
            AuctionListingManager.ListingItem listingItem = (AuctionListingManager.ListingItem)other;
            if (this.inventorySlot != listingItem.inventorySlot) {
               return false;
            } else {
               return (Objects.equals(this.stack, listingItem.stack)) && (Objects.equals(this.price, listingItem.price));
            }
         }
      }

      @Override
      public String toString() {
         Long price2 = this.price;
         ItemStack stack2 = this.stack;
         int inventorySlot2 = this.inventorySlot;
         return "ListingItem(inventorySlot=" + inventorySlot2 + ", stack=" + stack2 + ", price=" + price2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.inventorySlot);
         idx = idx * 31 + this.stack.hashCode();
         return idx * 31 + (this.price == null ? 0 : this.price.hashCode());
      }

      public final AuctionListingManager.ListingItem resolveEntry(int idx, ItemStack stack2, Long longVal) {
         return new AuctionListingManager.ListingItem(idx, stack2, longVal);
      }
   
      public ListingItem(int idx, ItemStack stack2) {
         this(idx, stack2, (Long) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   

   public static final class AuctionEntry {
      public final ItemStack returnedStack;
      public final Long price;
      public final boolean sold;

      public final boolean isSold() {
         return this.sold;
      }

      public final ItemStack getReturnedStack() {
         return this.returnedStack;
      }

      public final Long getPrice() {
         return this.price;
      }

      public AuctionEntry(ItemStack returnedStack2, Long price2, boolean sold2) {
         this.returnedStack = returnedStack2;
         this.price = price2;
         this.sold = sold2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AuctionListingManager.AuctionEntry)) {
            return false;
         } else {
            AuctionListingManager.AuctionEntry auctionEntry = (AuctionListingManager.AuctionEntry)other;
            if (!Objects.equals(this.returnedStack, auctionEntry.returnedStack)) {
               return false;
            } else {
               return (Objects.equals(this.price, auctionEntry.price)) && (this.sold == auctionEntry.sold);
            }
         }
      }

      @Override
      public String toString() {
         boolean sold2 = this.sold;
         Long price2 = this.price;
         ItemStack returnedStack2 = this.returnedStack;
         return "AuctionEntry(returnedStack=" + returnedStack2 + ", price=" + price2 + ", sold=" + sold2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.returnedStack.hashCode();
         idx = idx * 31 + (this.price == null ? 0 : this.price.hashCode());
         return idx * 31 + Boolean.hashCode(this.sold);
      }
   }

   public interface Contract {
      public static final class Price implements AuctionListingManager.Contract {
         public long coins;

         public final long getCoins() {
            return this.coins;
         }

         @Override
         public String toString() {
            return "Price(coins=" + this.coins + ")";
         }

         @Override
         public int hashCode() {
            return Long.hashCode(this.coins);
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof AuctionListingManager.Contract.Price)) {
               return false;
            } else {
               AuctionListingManager.Contract.Price price = (AuctionListingManager.Contract.Price)other;
               return this.coins == price.coins;
            }
         }
      }

      public static final class AutomaticPricingSpec implements AuctionListingManager.Contract {
         public static final AuctionListingManager.Contract.AutomaticPricingSpec INSTANCE = new AuctionListingManager.Contract.AutomaticPricingSpec();

         @Override
         public String toString() {
            return "AutomaticPricing";
         }

         @Override
         public int hashCode() {
            return -1991481841;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof AuctionListingManager.Contract.AutomaticPricingSpec);
         }
      }
   }


   public interface SecondaryContract {
      public sealed interface Contract extends AuctionListingManager.SecondaryContract permits AuctionListingManager.SecondaryContract.HandSpec, AuctionListingManager.SecondaryContract.InventorySpec {
      }

      public static final class Delist implements AuctionListingManager.SecondaryContract.AltContract {
         public Set itemIds;

         public final boolean matchesItemStack(ItemStack stack) {
            String str = AuctionListingManager.AuctionItemKeyHelper.resolveText(stack);
            boolean flag;
            if (str != null) {
               String text2 = str;
               Set itemIds2 = this.itemIds;
               flag = itemIds2.contains(text2);
            } else {
               flag = false;
            }

            return flag;
         }

         @Override
         public String toString() {
            return "Delist(itemIds=" + this.itemIds + ")";
         }

         @Override
         public int hashCode() {
            return this.itemIds.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof AuctionListingManager.SecondaryContract.Delist)) {
               return false;
            } else {
               AuctionListingManager.SecondaryContract.Delist delist = (AuctionListingManager.SecondaryContract.Delist)other;
               return Objects.equals(this.itemIds, delist.itemIds);
            }
         }
      }

      public sealed interface AltContract
         extends AuctionListingManager.SecondaryContract
         permits AuctionListingManager.SecondaryContract.Delist,
         AuctionListingManager.SecondaryContract.DelistSpec,
         AuctionListingManager.SecondaryContract.DelistOverpricedSpec {
      }

      public static final class DelistOverpricedSpec implements AuctionListingManager.SecondaryContract.AltContract {
         public static final AuctionListingManager.SecondaryContract.DelistOverpricedSpec INSTANCE = new AuctionListingManager.SecondaryContract.DelistOverpricedSpec();

         @Override
         public String toString() {
            return "DelistOverpriced";
         }

         @Override
         public int hashCode() {
            return -224229261;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof AuctionListingManager.SecondaryContract.DelistOverpricedSpec);
         }
      }

      public static final class Manage implements AuctionListingManager.SecondaryContract {
         public final AuctionListingManager.SecondaryContract.Contract listing;
         public final AuctionListingManager.SecondaryContract.AltContract delisting;

         public Manage(AuctionListingManager.SecondaryContract.Contract listing2, AuctionListingManager.SecondaryContract.AltContract delisting2) {
            this.listing = listing2;
            this.delisting = delisting2;
         }

         public final AuctionListingManager.SecondaryContract.Contract getListing() {
            return this.listing;
         }

         public final AuctionListingManager.SecondaryContract.AltContract getDelisting() {
            return this.delisting;
         }

         @Override
         public String toString() {
            return "Manage(listing=" + this.listing + ", delisting=" + this.delisting + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.listing.hashCode();
            return idx * 31 + this.delisting.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof AuctionListingManager.SecondaryContract.Manage)) {
               return false;
            } else {
               AuctionListingManager.SecondaryContract.Manage manage = (AuctionListingManager.SecondaryContract.Manage)other;
               return (Objects.equals(this.listing, manage.listing)) && (Objects.equals(this.delisting, manage.delisting));
            }
         }
      }

      public static final class DelistSpec implements AuctionListingManager.SecondaryContract.AltContract {
         public static final AuctionListingManager.SecondaryContract.DelistSpec INSTANCE = new AuctionListingManager.SecondaryContract.DelistSpec();

         @Override
         public String toString() {
            return "DelistAll";
         }

         @Override
         public int hashCode() {
            return -461905987;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof AuctionListingManager.SecondaryContract.DelistSpec);
         }
      }

      public static final class HandSpec implements AuctionListingManager.SecondaryContract.Contract {
         public static final AuctionListingManager.SecondaryContract.HandSpec INSTANCE = new AuctionListingManager.SecondaryContract.HandSpec();

         @Override
         public String toString() {
            return "Hand";
         }

         @Override
         public int hashCode() {
            return 97369172;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof AuctionListingManager.SecondaryContract.HandSpec);
         }
      }

      public static final class InventorySpec implements AuctionListingManager.SecondaryContract.Contract {
         public static final AuctionListingManager.SecondaryContract.InventorySpec INSTANCE = new AuctionListingManager.SecondaryContract.InventorySpec();

         @Override
         public String toString() {
            return "Inventory";
         }

         @Override
         public int hashCode() {
            return 2057159831;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof AuctionListingManager.SecondaryContract.InventorySpec);
         }
      }
   }

   public static final class StateSnapshot {
      public final String text;
      public final Function0 callback;
      public final Function0 secondaryCallback;

      public final Function0 getSecondaryCallback() {
         return this.secondaryCallback;
      }

      public final String getText() {
         return this.text;
      }

      public StateSnapshot(String text2, Function0 callback2, Function0 secondaryCallback2) {
         this.text = text2;
         this.callback = callback2;
         this.secondaryCallback = secondaryCallback2;
      }

      public final Function0 getCallback() {
         return this.callback;
      }
   }

   public static final class ItemEntry {
      public final ItemStack itemStack;
      public final BazaarPriceService.SecondaryStateSnapshot entry;
      public final long timestamp;

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final ItemStack getItemStack() {
         return this.itemStack;
      }

      public final BazaarPriceService.SecondaryStateSnapshot getEntry() {
         return this.entry;
      }

      public ItemEntry(ItemStack itemStack2, BazaarPriceService.SecondaryStateSnapshot entry2, long timestamp2) {
         this.itemStack = itemStack2;
         this.entry = entry2;
         this.timestamp = timestamp2;
      }
   }

   public static enum Phase {
      Idle,
      Inspecting,
      Delisting,
      Listing;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public final static class AuctionItemKeyHelper {
      public static final String resolveText(ItemStack stack) {
         if (stack.isEmpty()) {
            return null;
         } else {
            String str = SkyBlockItemUtils.resolveTextSecondary(stack);
            if (!StringsKt.isBlank(str)) {
               return str;
            } else {
               String text2 = SkyBlockItemUtils.resolveText(stack);
               return StringsKt.isBlank(text2) ? null : text2 + ":" + stack.getCount();
            }
         }
      }
   }
}
