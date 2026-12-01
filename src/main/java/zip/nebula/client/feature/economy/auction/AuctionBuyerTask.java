package zip.nebula.client.feature.economy.auction;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.economy.MuseumAuctionCatalog;
public final class AuctionBuyerTask extends SubTaskBase {
   public static final AuctionBuyerTask INSTANCE;
   public static AuctionBuyerTask.NoneOption noneOption;
   public static MuseumAuctionCatalog.SkyblockItem noneOptionPrimary;
   public static AuctionSettings auctionSettings;
   public static final CooldownTimer context;
   public static final Regex PATTERN;
   public static final Regex PATTERN_PRIMARY;
   public static int tickCounter;
   public static long timestamp;
   public static String label;
   public static int tickCounterPrimary;

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         String str;
         label18: {
            if (noneOptionPrimary != null) {
               str = noneOptionPrimary.getName();
               if (str != null) {
                  break label18;
               }
            }

            str = "nothing";
         }

         NebulaChatLogger.logText("Auction Buyer", "Resetting (was targeting " + str + ")");
         this.setRunning(false);
         this.handleAuctionBuyer(AuctionBuyerTask.NoneOption.NONE);
         noneOptionPrimary = null;
         auctionSettings = null;
         tickCounter = -1;
         timestamp = -1L;
         tickCounterPrimary = 0;
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleAuctionBuyer((MuseumAuctionCatalog.SkyblockItem)obj, (AuctionSettings)obj2);
   }

   public final void handleAuctionBuyer(String str, String str2, boolean flag) {
      int idx = tickCounterPrimary++;
      NebulaChatLogger.logText("Auction Buyer", "Small error: " + str + " (reason=" + str2 + ", closeInventory=" + flag + ")");
      NebulaChatLogger.processTextSecondary("Auction Buyer", str);
      if (tickCounterPrimary > 3) {
         if (flag) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         }

         if (auctionSettings != null) {
            Function1 failCallback = auctionSettings.getFailCallback();
            if (failCallback != null) {
               failCallback.invoke(str2);
            }
         }

         this.stopTask();
      }
   }

   private void handleAuctionBuyer(AuctionBuyerTask.NoneOption noneOption2) {
      NebulaChatLogger.logText("Auction Buyer", noneOption + " -> " + noneOption2);
      noneOption = noneOption2;
   }

   public final String parseText(String str) {
      CharSequence text = str;
      Regex regex = new Regex("(?i)\\u00A7.");
      String text2 = "";
      return regex.replace(text, text2);
   }

   public void handleAuctionBuyer(MuseumAuctionCatalog.SkyblockItem skyblockItem, AuctionSettings auctionSettings2) {
      NebulaChatLogger.logText("Auction Buyer", "Starting: " + skyblockItem.getName() + " (" + skyblockItem.getTier() + ")");
      this.stopIfRunning();
      if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
         processAuctionBuyerTask(this, "Booster Cookie is not active.", "No Cookie", false, 4, null);
      } else {
         auctionSettings = auctionSettings2;
         noneOptionPrimary = skyblockItem;
         this.setRunning(true);
         NebulaChatLogger.logText("Auction Buyer", "Started successfully");
      }
   }

   public void applyNoneOption(MuseumAuctionCatalog.SkyblockItem skyblockItem, AuctionSettings auctionSettings2) {
      if (!this.isRunning()) {
         this.handleAuctionBuyer(skyblockItem, auctionSettings2);
      } else {
         auctionSettings = auctionSettings2;
      }
   }

   public final void handleAuctionBuyerPrimary(String str, String str2, boolean flag) {
      NebulaChatLogger.logText("Auction Buyer", "Failing: " + str + " (reason=" + str2 + ", closeInventory=" + flag + ")");
      Function1 callback = auctionSettings != null ? auctionSettings.getFailCallback() : null;
      this.stopTask();
      NebulaChatLogger.processTextSecondary("Auction Buyer", str);
      if (flag) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      }

      if (callback != null) {
         callback.invoke(str2);
      }
   }

   public final long resolveTimestampForItems(List list) {

      for (String str : ((Iterable<java.lang.String>)(list))) {
         if (StringsKt.startsWith(StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString(), "Buy it now:", true)) {
            CharSequence text = StringsKt.trim(NebulaRuntime.parseTextSecondary(str).substring(12)).toString().replace(",", "");
            String[] strs = new String[]{" "};
            return Long.parseLong((String)KotlinStdlib.splitStrings(text, strs, false, 0, 6).get(0));
         }
      }

      return 0L;
   }

   public static void processAuctionBuyerTask(AuctionBuyerTask auctionBuyerTask, String str, String str2, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         str2 = noneOption.toString();
      }

      if ((idx & 4) != 0) {
         flag = true;
      }

      auctionBuyerTask.handleAuctionBuyerPrimary(str, str2, flag);
   }

   public final void updateState() {
      if (!this.isReady()) {
         context.reset();
      } else {
         List items = SkyBlockMenuHelper.INSTANCE.getItems();
         if (items != null) {
            List list = items;
            if (tickCounter == -1) {
               tickCounter = 11;
            }

            ItemStack stack = (ItemStack)list.get(tickCounter);
            if (!stack.isEmpty() && StringsKt.equals(SkyBlockItemUtils.resolveText(stack), noneOptionPrimary.getId(), true)) {
               long val = this.resolveTimestampForItems(SkyBlockItemUtils.resolveItems(stack));
               if (!((double)val >= SkyBlockProfileTracker.INSTANCE.getAmount())) {
                  Long price = noneOptionPrimary.getPrice();
                  if (val <= (price != null ? price + auctionSettings.getOverpay() : (long)auctionSettings.getMaxPrice())) {
                     timestamp = val;
                     NebulaChatLogger.logText("Auction Buyer", "Attempting to buy item for " + val + " coins.");
                     SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, tickCounter, 0, null, 4, null);
                     this.handleAuctionBuyer(AuctionBuyerTask.NoneOption.BUYING);
                     context.reset();
                     return;
                  }
               }

               NebulaChatLogger.logText("Auction Buyer", "Item is too expensive (" + val + " coins), skipping.");
               processAuctionBuyerTask(this, "Too expensive", null, false, 6, null);
            } else {
               NebulaChatLogger.logText("Auction Buyer", "Couldn't find item in inventory.");
               processAuctionBuyerTask(this, "Cannot find item", null, false, 6, null);
            }
         }
      }
   }

   public final String getLabel() {
      return label;
   }

   public final void updateStatePrimary() {
      String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
      if (textAlt == null) {
         if (auctionSettings.getAuctionId() != null) {
            NebulaChatLogger.valueWithDefaults("/viewauction " + auctionSettings.getAuctionId(), false, 2, null);
         } else {
            NebulaChatLogger.valueWithDefaults("/ah", false, 2, null);
         }

         context.reset();
      } else if (textAlt.contains("Auction House")) {
         SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 13, ClickAction.PRIMARY, null, 4, null);
         context.reset();
      } else if (textAlt.contains("Auction View")) {
         ItemStack stack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(31);
         if (!Objects.equals(stack != null ? stack.getItem() : null, Items.GOLD_BLOCK)
            && !Objects.equals(stack != null ? stack.getItem() : null, Items.FEATHER)) {
            processAuctionBuyerTask(this, "Weird item (" + stack + ") found when claiming", null, true, 2, null);
            return;
         }

         SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 31, ClickAction.PRIMARY, null, 4, null);
         context.reset();
      } else if (Objects.equals(textAlt, "Your Bids")) {
         Object items = SkyBlockMenuHelper.INSTANCE.getItems();
         if (items == null) {
            return;
         }

         List list = ((List) items);

         for (IndexedValue indexed : ((Iterable<kotlin.collections.IndexedValue>)(CollectionsKt.withIndex(list)))) {
            ItemStack value = (ItemStack)indexed.getValue();
            int index = indexed.getIndex();
            Object str = SkyBlockItemUtils.resolveTextSecondary(value);
            if (((CharSequence) str).length() == 0) {
               items = ((SkyBlockItemUtils.resolveText(value)));
            } else {
               items = ((str));
            }

            Object text = (items);
            if (Objects.equals(text, label)) {
               SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, index, 0, null, 4, null);
               context.reset();
               return;
            }
         }

         processAuctionBuyerTaskPrimary(this, "Item not found in bids?", null, false, 6, null);
      }
   }


   static {

      INSTANCE = new AuctionBuyerTask();
      noneOption = AuctionBuyerTask.NoneOption.NONE;
      context = new CooldownTimer(
         DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
         null
      );
      PATTERN = new Regex("^You purchased (.+?) for ([0-9,]+) coins!?$");
      PATTERN_PRIMARY = new Regex("^You claimed (.+?) from (.+?)'s auction!$");
      tickCounter = -1;
      timestamp = -1L;
      label = "";
   }

   public final void updateStateSecondary() {
      Object textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
      if (textAlt == null) {
         processAuctionBuyerTaskPrimary(this, "Not in a container?", null, false, 6, null);
      } else {
         String str = ((String) textAlt);
         List items = SkyBlockMenuHelper.INSTANCE.getItems();
         if (items != null) {
            List list = items;
            switch (str.hashCode()) {
               case -2112078175:
                  if (str.equals("Confirm Purchase")) {
                     SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, 11, 0, null, 4, null);
                     context.reset();
                  }
                  break;
               case -254179678:
                  if (str.equals("Auction View")) {
                     this.handleAuctionBuyerPrimary("Opened a non BIN gui", "not-bin", true);
                  }
                  break;
               case 1509573947:
                  if (str.equals("BIN Auction View")) {
                     ItemStack stack = (ItemStack)list.get(13);
                     long val = this.resolveTimestampForItems(SkyBlockItemUtils.resolveItems(stack));
                     if (val != timestamp && auctionSettings.getAuctionId() == null) {
                        long val2 = timestamp;
                        NebulaChatLogger.processTextPrimary("New input price (" + val + ") doesn't match expected price (" + val2 + "), skipping purchase.");
                        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                        this.handleAuctionBuyer(AuctionBuyerTask.NoneOption.NONE);
                        context.reset();
                        return;
                     }

                     ItemStack stack2 = (ItemStack)list.get(31);
                     if (Objects.equals(stack2.getItem(), Items.FEATHER)) {
                        return;
                     }

                     if (!Objects.equals(stack2.getItem(), Items.GOLD_NUGGET)) {
                        NebulaChatLogger.logText("Item isn't purchasable (" + stack2.getItem().getClass().getSimpleName() + ")");
                        if (auctionSettings.getAuctionId() != null) {
                           this.handleAuctionBuyerPrimary("Item isn't purchasable", "not purchasable", true);
                           return;
                        }

                        int idx = tickCounter++;
                        timestamp = -1L;
                        SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, 49, 0, null, 4, null);
                        this.handleAuctionBuyer(AuctionBuyerTask.NoneOption.SEARCHING);
                        context.reset();
                        return;
                     }

                     Object text = SkyBlockItemUtils.resolveTextSecondary(stack);
                     if (((CharSequence) text).length() == 0) {
                        textAlt = SkyBlockItemUtils.resolveText(stack);
                     } else {
                        textAlt = ((text));
                     }

                     label = ((String) textAlt);
                     SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, 31, 0, null, 4, null);
                     context.reset();
                  }
            }
         }
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning()) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (PATTERN.containsMatchIn(str)) {
            if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.HUB) {
               this.handleAuctionBuyer(AuctionBuyerTask.NoneOption.CLAIMING);
               context.reset();
               return;
            }

            MatchResult match = KotlinStringUtils.regexFind(PATTERN, str);
            if (match != null) {
               String text = (String)match.getGroupValues().get(1);
               String text2 = (String)match.getGroupValues().get(2);
               NebulaChatLogger.logText("Auction Buyer", "Successfully bought " + text + " for " + text2 + " coins!");
            }
         }

         if (!PATTERN_PRIMARY.containsMatchIn(str)) {
            if (str.startsWith("There was an error with the auction house!")) {
               NebulaChatLogger.logText("Auction Buyer", "Auction house error, likely due to escrow. Retrying.");
               int idx = tickCounter++;
               this.handleAuctionBuyer(AuctionBuyerTask.NoneOption.NONE);
               context.reset();
            }

            if (Objects.equals(str, "Invalid auction ID!")) {
               this.handleAuctionBuyerPrimary("Invalid auction ID", "Invalid Auction ID", true);
            } else if (Objects.equals(str, "This auction wasn't found!")) {
               this.handleAuctionBuyerPrimary("Auction ID expired", "Auction ID expired", true);
            } else if (Objects.equals(str, "You can't use this when the server is about to restart!")) {
               this.handleAuctionBuyerPrimary("Server restart", "Server restart", true);
            }
         } else {
            MatchResult match2 = KotlinStringUtils.regexFind(PATTERN_PRIMARY, str);
            if (match2 != null) {
               String text3 = (String)match2.getGroupValues().get(1);
               NebulaChatLogger.logText("Auction Buyer", "Successfully claimed " + text3 + "!");
               if (auctionSettings != null) {
                  Function1 callback = auctionSettings.getCallback();
                  if (callback != null) {
                     callback.invoke(text3);
                  }
               }
            } else if (auctionSettings != null) {
               Function1 callback2 = auctionSettings.getCallback();
               if (callback2 != null) {
                  callback2.invoke("");
               }
            }

            this.stopTask();
         }
      }
   }


   public final boolean isReady() {
      List items = SkyBlockMenuHelper.INSTANCE.getItems();
      if (items == null) {
         return false;
      } else {
         List list = items;
         String[] strs = new String[]{"BIN Filter"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
         if (intVal == null) {
            NebulaChatLogger.logText("Cannot find bin filter slot");
            return false;
         } else {
            int idx = intVal;
            ItemStack stack = (ItemStack)list.get(idx);
            if (!Objects.equals(stack.getItem(), Items.GOLD_INGOT)) {
               SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, 0, null, 4, null);
               return false;
            } else {
               String[] strs2 = new String[]{"Sort"};
               Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs2);
               if (intVal2 == null) {
                  NebulaChatLogger.logText("Cannot find sort slot");
                  return false;
               } else {
                  int index = intVal2;
                  ItemStack stack2 = (ItemStack)list.get(index);
                  String str = null;

                  for (String text : ((Iterable<java.lang.String>)(SkyBlockItemUtils.resolveItems(stack2)))) {
                     if (NebulaRuntime.parseTextSecondary(text).startsWith("\u25b6")) {
                        str = this.parseText(text.substring(1));
                        break;
                     }
                  }

                  if (!KotlinReflectBridge.StringsKt_equals$default(str != null ? StringsKt.trim(str).toString() : null, "Lowest Price", false, 2, null)) {
                     SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, index, 0, null, 4, null);
                     return false;
                  } else {
                     String[] strs3 = new String[]{"Item Tier"};
                     Integer intVal3 = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs3);
                     if (intVal3 != null) {
                        int index2 = intVal3;
                        ItemStack stack3 = (ItemStack)list.get(index2);

                        for (String text2 : ((Iterable<java.lang.String>)(SkyBlockItemUtils.resolveItems(stack3)))) {
                           if (NebulaRuntime.parseTextSecondary(text2).startsWith("\u25b6")) {
                              String text3 = StringsKt.trim(NebulaRuntime.parseTextSecondary(text2).substring(1)).toString().toUpperCase(Locale.ROOT).replace(" ", "_");
                              String tier = noneOptionPrimary.getTier();
                              NebulaChatLogger.logText("Auction Buyer", "Rarity filter is " + text3 + ", item tier is " + tier);
                              if (tier == null && !Objects.equals(text3, "NO_FILTER")) {
                                 SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, index2, 0, null, 4, null);
                                 return false;
                              }

                              if (tier != null && !Objects.equals(text3, tier)) {
                                 SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, index2, 0, null, 4, null);
                                 return false;
                              }
                           }
                        }

                        return true;
                     } else {
                        NebulaChatLogger.logText("Cannot find rarity filter slot");
                        return false;
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning() && CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
         switch (noneOption) {
            case NONE:
               if (MinecraftAccessor.getInstance().gui.screen() == null) {
                  context.reset();
                  if (auctionSettings.getAuctionId() != null) {
                     NebulaChatLogger.valueWithDefaults("/viewauction " + auctionSettings.getAuctionId(), false, 2, null);
                     return;
                  }

                  NebulaChatLogger.valueWithDefaults("/ahs " + (noneOptionPrimary != null ? noneOptionPrimary.getName() : null), false, 2, null);
                  return;
               }

               String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
               if (auctionSettings.getAuctionId() != null) {
                  if (textAlt.contains("Auction View")) {
                     this.handleAuctionBuyer(AuctionBuyerTask.NoneOption.BUYING);
                     return;
                  }

                  this.handleAuctionBuyer("In auctionID mode but gui open?", "GUI open", true);
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                  context.reset();
                  return;
               }

               if (!StringsKt.startsWith("Auctions: \"" + noneOptionPrimary.getName() + "\"", NebulaRuntime.parseTextSecondary(textAlt), true)) {
                  NebulaChatLogger.logText("Different screen open, closing and retrying.");
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                  context.reset();
                  return;
               }

               NebulaChatLogger.logText("Moving onto search segment");
               this.handleAuctionBuyer(AuctionBuyerTask.NoneOption.SEARCHING);
               break;
            case SEARCHING:
               this.updateState();
               break;
            case BUYING:
               this.updateStateSecondary();
               break;
            case CLAIMING:
               this.updateStatePrimary();
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   public static void processAuctionBuyerTaskPrimary(AuctionBuyerTask auctionBuyerTask, String str, String str2, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         str2 = noneOption.toString();
      }

      if ((idx & 4) != 0) {
         flag = true;
      }

      auctionBuyerTask.handleAuctionBuyer(str, str2, flag);
   }

   public static enum NoneOption {
      NONE,
      SEARCHING,
      BUYING,
      CLAIMING;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   
}
