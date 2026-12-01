package zip.nebula.client.feature.economy.auction;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.economy.MuseumAuctionCatalog;
public final class AuctionValidatorTask extends SubTaskBase {
   public static final AuctionValidatorTask INSTANCE = new AuctionValidatorTask();
   public static AuctionValidatorTask.NoneOption currentNoneOption = AuctionValidatorTask.NoneOption.NONE;
   public static List items;
   public static AuctionSettings auctionSettings;
   public static final CooldownTimer context = new CooldownTimer(
      DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
      null
   );
   public static int count = -1;
   public static long timestamp = -1L;
   public static int tickCounter = -1;

   public void applyItems(List list, AuctionSettings auctionSettings2) {
      if (!this.isRunning()) {
         this.handleAuctionValidator(list, auctionSettings2);
      } else {
         auctionSettings = auctionSettings2;
      }
   }

   private void handleAuctionValidator(AuctionValidatorTask.NoneOption noneOption) {
      NebulaChatLogger.logText("Auction Validator", currentNoneOption + " -> " + noneOption);
      currentNoneOption = noneOption;
   }

   public final void handleAuctionValidator(String str, String str2, boolean flag) {
      NebulaChatLogger.logText("Auction Validator", "Failing: " + str + " (reason=" + str2 + ", closeInventory=" + flag + ")");
      Function1 callback = auctionSettings != null ? auctionSettings.getFailCallback() : null;
      this.stopTask();
      NebulaChatLogger.processTextSecondary("Auction Validator", str);
      if (flag) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      }

      if (callback != null) {
         callback.invoke(str2);
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         String str;
         label21: {
            if (items != null) {
               MuseumAuctionCatalog.SkyblockItem orNull = (MuseumAuctionCatalog.SkyblockItem)CollectionsKt.getOrNull(items, tickCounter);
               if (orNull != null) {
                  str = orNull.getName();
                  if (str != null) {
                     break label21;
                  }
               }
            }

            str = "nothing";
         }

         NebulaChatLogger.logText("Auction Validator", "Resetting (was targeting " + str + ")");
         this.setRunning(false);
         this.handleAuctionValidator(AuctionValidatorTask.NoneOption.NONE);
         items = null;
         auctionSettings = null;
         count = -1;
         timestamp = -1L;
         tickCounter = -1;
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleAuctionValidator((List)obj, (AuctionSettings)obj2);
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning() && CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
         switch (currentNoneOption) {
            case NONE:
               if (tickCounter == -1) {
                  int idx = tickCounter++;
               }

               if (tickCounter >= items.size()) {
                  NebulaChatLogger.logText("Auction Validator", "All items are valid for purchase!");
                  if (auctionSettings != null) {
                     Function1 callback = auctionSettings.getCallback();
                     if (callback != null) {
                        callback.invoke("");
                     }
                  }

                  this.stopTask();
                  return;
               }

               if (MinecraftAccessor.getInstance().gui.screen() == null) {
                  String str;
                  label55: {
                     context.reset();
                     if (items != null) {
                        MuseumAuctionCatalog.SkyblockItem skyblockItem = (MuseumAuctionCatalog.SkyblockItem)items.get(tickCounter);
                        if (skyblockItem != null) {
                           str = skyblockItem.getName();
                           break label55;
                        }
                     }

                     str = null;
                  }

                  NebulaChatLogger.valueWithDefaults("/ahs " + str, false, 2, null);
                  return;
               }

               if (!StringsKt.startsWith(
                  "Auctions: \"" + ((MuseumAuctionCatalog.SkyblockItem)items.get(tickCounter)).getName() + "\"",
                  NebulaRuntime.parseTextSecondary(SkyBlockMenuHelper.INSTANCE.getTextAlt()),
                  true
               )) {
                  NebulaChatLogger.logText("Different screen open, closing and retrying.");
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                  context.reset();
                  return;
               }

               NebulaChatLogger.logText("Moving onto search segment");
               this.handleAuctionValidator(AuctionValidatorTask.NoneOption.SEARCHING);
               break;
            case SEARCHING:
               this.updateState();
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   public void handleAuctionValidator(List list, AuctionSettings auctionSettings2) {
      NebulaChatLogger.logText("Auction Validator", "Starting for " + list.size() + " items");
      this.stopIfRunning();
      if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
         handleNoReason(this, "Booster Cookie is not active.", "No Cookie", false, 4, null);
      } else {
         auctionSettings = auctionSettings2;
         items = list;
         this.setRunning(true);
         NebulaChatLogger.logText("Auction Validator", "Started successfully");
      }
   }

   public static void handleNoReason(AuctionValidatorTask auctionValidatorTask, String str, String str2, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         str2 = "No Reason";
      }

      if ((idx & 4) != 0) {
         flag = true;
      }

      auctionValidatorTask.handleAuctionValidator(str, str2, flag);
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

   public final String parseText(String str) {
      CharSequence text = str;
      Regex regex = new Regex("(?i)\\u00A7.");
      String text2 = "";
      return regex.replace(text, text2);
   }

   public final void updateState() {
      if (!this.isReady()) {
         context.reset();
      } else {
         List items2 = SkyBlockMenuHelper.INSTANCE.getItems();
         if (items2 != null) {
            List list = items2;
            if (count == -1) {
               count = 11;
            }

            ItemStack stack = (ItemStack)list.get(count);
            MuseumAuctionCatalog.SkyblockItem skyblockItem = (MuseumAuctionCatalog.SkyblockItem)items.get(tickCounter);
            if (!stack.isEmpty() && StringsKt.equals(SkyBlockItemUtils.resolveText(stack), skyblockItem.getId(), true)) {
               long val = this.resolveTimestampForItems(SkyBlockItemUtils.resolveItems(stack));
               if (!((double)val >= SkyBlockProfileTracker.INSTANCE.getAmount())) {
                  Long price = skyblockItem.getPrice();
                  if (val <= (price != null ? price + auctionSettings.getOverpay() : (long)auctionSettings.getMaxPrice())
                     && val <= (long)auctionSettings.getMaxPrice()) {
                     NebulaChatLogger.logText(val + " coins is a good price, passed check.");
                     int idx = tickCounter++;
                     this.handleAuctionValidator(AuctionValidatorTask.NoneOption.NONE);
                     if (tickCounter < items.size()) {
                        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                     }

                     context.reset();
                     return;
                  }
               }

               NebulaChatLogger.logText("Auction Validator", "Item is too expensive (" + val + " coins), skipping.");
               handleNoReason(this, "Too expensive", null, false, 6, null);
            } else {
               NebulaChatLogger.logText("Auction Validator", "Couldn't find item in inventory.");
               handleNoReason(this, "Cannot find item", null, false, 6, null);
            }
         }
      }
   }

   public final boolean isReady() {
      List items2 = SkyBlockMenuHelper.INSTANCE.getItems();
      if (items2 == null) {
         return false;
      } else {
         List list = items2;
         String[] strs = new String[]{"BIN Filter"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
         if (intVal != null) {
            int idx = intVal;
            ItemStack stack = (ItemStack)list.get(idx);
            if (!Objects.equals(stack.getItem(), Items.GOLD_INGOT)) {
               SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, 0, null, 4, null);
               return false;
            } else {
               String[] strs2 = new String[]{"Sort"};
               Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs2);
               if (intVal2 != null) {
                  int index = intVal2;
                  ItemStack stack2 = (ItemStack)list.get(index);
                  String str = null;

                  for (String text : ((Iterable<java.lang.String>)(SkyBlockItemUtils.resolveItems(stack2)))) {
                     if (NebulaRuntime.parseTextSecondary(text).startsWith("\u25b6")) {
                        str = this.parseText(text.substring(1));
                     }
                  }

                  if (!KotlinReflectBridge.StringsKt_equals$default(str != null ? StringsKt.trim(str).toString() : null, "Lowest Price", false, 2, null)) {
                     SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, index, 0, null, 4, null);
                  }

                  String[] strs3 = new String[]{"Item Tier"};
                  Integer intVal3 = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs3);
                  if (intVal3 != null) {
                     int index2 = intVal3;
                     ItemStack stack3 = (ItemStack)list.get(index2);

                     for (String text2 : ((Iterable<java.lang.String>)(SkyBlockItemUtils.resolveItems(stack3)))) {
                        if (NebulaRuntime.parseTextSecondary(text2).startsWith("\u25b6")) {
                           String text3 = StringsKt.trim(NebulaRuntime.parseTextSecondary(text2).substring(1)).toString().toUpperCase(Locale.ROOT).replace(" ", "_");
                           String tier = ((MuseumAuctionCatalog.SkyblockItem)items.get(tickCounter)).getTier();
                           NebulaChatLogger.logText("Auction Validator", "Rarity filter is " + text3 + ", item tier is " + tier);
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
               } else {
                  NebulaChatLogger.logText("Cannot find sort slot");
                  return false;
               }
            }
         } else {
            NebulaChatLogger.logText("Cannot find bin filter slot");
            return false;
         }
      }
   }

   public static enum NoneOption {
      NONE,
      SEARCHING;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   
}
